# Vulkan rendering (Astatine) and the performance build

This document describes the renderer work on this branch: removing the old
Angelica `SDL_GPU` Vulkan path, running the client on the Astatine Vulkan layer,
and the performance fixes that apply to the default OpenGL client.

## Status

| Path | State | Notes |
| --- | --- | --- |
| OpenGL (LWJGL2) | **Default, supported** | Menu and world verified on the rebuilt client jar |
| Vulkan via Angelica `SDL_GPU` | **Removed** | Device creation failed with `VK_ERROR_OUT_OF_DEVICE_MEMORY`, then an access violation in the driver |
| Vulkan via Astatine (Fabric runtime) | **Works, not shipped in the launcher** | Verified end-to-end; requires the dev/Fabric runtime described below |

The launcher never starts OpenGL and reports it as Vulkan. Selecting the Vulkan
renderer fails with an explicit message that points here, because the removed
backend would otherwise have silently fallen back to OpenGL.

## What Astatine is

Astatine is a standalone GL-on-Vulkan layer: the game keeps issuing OpenGL
(LWJGL2 / GL11) calls and Astatine translates them to Vulkan. It is not the
Angelica `SDL_GPU` renderer and does not share its device code.

- Port: `luka-vulkan` fork of Astatine by Ren Karuizawa, ported to 1.7.10
  (`mc1.7.10`), <https://github.com/lukalul/luka-vulkan>
- Mod: `astatine-0.1.0+mc1.7.10.jar` (5,005,820 bytes)
- Native: `astatine.dll` (3,354,624 bytes, windows-x64)

At runtime the client reports:

```
[YukiRenderer] renderer=Vulkan (Astatine) version=Vulkan 1.3.289 (Astatine)
              gpu=NVIDIA Corporation NVIDIA GeForce RTX 2060
              backend=org.lwjgl.opengl.GL11 astatine=true
```

## How the Vulkan profile runs

The current client jar cannot take the Astatine source as-is: the named runtime
resolves different member names and the remapped client has no `getLimitFramerate`.
The working setup is a genuine Fabric/Loom development runtime:

- `net.fabricmc.devlaunchinjector.Main` with
  `-Dfabric.dli.main=net.fabricmc.loader.impl.launch.knot.KnotClient`,
  `-Dfabric.gameVersion=1.7.10`, `fabric.development=true`
- Astatine, Pylon, OSL (16 modules) and Fabric Language Kotlin are loaded as mods
  next to the client classes
- Runtime: GraalVM 25, `-XX:+UseZGC -XX:+UseCompactObjectHeaders
  -XX:+AlwaysPreTouch`, 4 GB heap
- `-Dyuki.renderer.debug=false` is required; the per-frame `[YukiDbg]` logging
  costs a large fraction of the frame budget
- Working directory: `mc1.7.10/run` (its own saves, options and configs)

`launch-knot.ps1` in `C:\src\yuki-vk` is the local harness for this command.

### Present mode

`choosePresentMode(vsync)` prefers `VK_PRESENT_MODE_IMMEDIATE_KHR` and falls back
to `MAILBOX`; `ASTATINE_FORCE_FIFO=1` forces FIFO for comparison. The world runs
IMMEDIATE (`present mode 0`), the initial window can briefly be MAILBOX (mode 2):

```
(Astatine/Native) Swapchain: 854x480, format 44, present mode 2, 3 images
(Astatine/Native) Swapchain: 854x480, format 44, present mode 0, 3 images
```

## What was removed

- The Angelica `SDL_GPU` Vulkan render backend and its Vulkan device/swapchain
  code. It failed at device creation and could not present a frame.
- The render backend service now registers only `Lwjgl2GLRenderBackend`
  (`build/lib/libs-only.jar` was repaired; the corrupt copy is kept as
  `libs-only.jar.corrupt-backup`).
- The launcher's silent Vulkan option: `rendererBackend === "vulkan"` now aborts
  the launch with an explicit error instead of starting OpenGL.

The commit that removes the renderer is `29a6aa5` ("Remove Angelica SDL_GPU
renderer; report Astatine status only"). This document and the performance fixes
below are the follow-up commit.

## Performance work

### Root cause of the low FPS

The shipped launcher rewrote `options.txt` on every launch:

- `enableVsync:true` — in 1.7.10 the swap interval is the only hard cap the
  renderer honours in-world, so every frame was pinned to the monitor refresh
  (239 Hz here) regardless of the FPS slider
- `maxFps` clamped to 260
- `cpuSetPerCore=true` in `config/client/optimization.cfg`, which pins the JVM to
  one logical processor per core and removes SMT from the renderer and terrain
  workers

The FPS slider itself was already "uncapped" at its maximum; VSync was the cap.

### Benchmark (Astatine runtime, 60 s windows, 1080p fullscreen, render distance 4)

| JVM configuration | Avg FPS | 1% low |
| --- | --- | --- |
| ZGC + compact headers + PreTouch, no CPU pinning, no `ConcGCThreads` | **3,586.6** | **945.8** |
| ZGC + compact headers + PreTouch, no pinning, `ConcGCThreads=2` | 3,417.1 | 875.3 |
| Parallel GC + compact headers + PreTouch, no pinning | 3,195.1 | 717.1 |
| G1 + compact headers + PreTouch, no pinning | 2,803.2 | 677.7 |
| ZGC, CPU pinned 1 LP/core | 2,429.6 | 546.4 |
| G1, CPU pinned 1 LP/core | 2,479.5 | 546.7 |
| Parallel GC, CPU pinned 1 LP/core | 2,400.8 | 558.6 |

Decisions taken from this:

- Production JVM layout: ZGC + compact object headers + `AlwaysPreTouch`, 4 GB
  heap, **no** `ConcGCThreads` override and **no** CPU pinning
- `cpuSetPerCore` stays available as a toggle but defaults to `false`; the
  launcher migrates a leftover `true` once
- VSync is off unless explicitly requested (`optimization.vsync=true`)
- `maxFps` is written as Minecraft's "unlimited" value before `enableVsync`
  (1.7.10 parses `maxFps` first, and `maxFps <= 0` turns VSync back on)
- Frame pacing defaults to `vanilla` (no pacing); the old `adaptive` + 144 pair is
  migrated to `vanilla` + 1000
- `-Dyuki.renderer.debug=false` in the Astatine dev runtime: the named jar logs
  every frame with `[YukiDbg]` otherwise. The rebuilt OpenGL client does not emit
  that logging, so the launcher does not need the flag

### Launcher changes

`src/electron/main.cjs`:

- `DEFAULT_OPT`: `framePacing:"vanilla"`, `targetFps:1000`,
  `dynamicResolution:false`, `vsync:false`
- `ensureDisplayOptions()` rewritten: VSync off, uncapped `maxFps`, correct key
  order, legacy `limitFramerate`/`displayWidth`/`displayHeight` dropped
- `ensurePerformanceConfig()`: one-time `cpuSetPerCore=false` migration with a
  `.performance-profile-v1` marker
- `writeFastRenderConfig()`: `fastFog`, `fastLighting`, `fastTransparency` on
- `rendererBackend === "vulkan"` fails fast (see above)

The packaged `app.asar` was patched in place (only `electron/main.cjs` replaced,
`.node` natives kept unpacked) in both the installed launcher and
`release/win-unpacked`; the previous archives are kept as `app.asar.bak-perf*`.

## Client build and OpenGL regression

The OpenGL client was rebuilt from source without a JDK 8 install
(`build-client.ps1`, GraalVM `javac --release 8`, class file major 52):

- New jar: 83,169,349 bytes,
  SHA256 `389F815583EFE84575641E08FC669A864EA7AD0D99E00AE620585325AF319B77`
- Installed to `%APPDATA%\.yuki-client\versions\Yuki\Yuki.jar` and protected with
  `client-local.json`/`client-state.json` (version `2026.12.10-perf`) so the
  update feed cannot replace it
- Menu default FPS: 500; `CullingAngelica` falls back to `getInstance()` when the
  named method is absent

Verified with JRE 8 and the real LWJGL2 natives:

```
[YukiRenderer] renderer=OpenGL (LWJGL2) version=4.6.0 NVIDIA 621.47
              gpu=NVIDIA Corporation NVIDIA GeForce RTX 2060/PCIe/SSE2
              backend=org.lwjgl.opengl.GL11 astatine=false
```

- Main menu: stable 500 FPS (`cap=500 vsync=OFF`), screenshot captured
- World (`New World`), 854x480: 1,279-2,078 FPS, 1% lows 262-862
- World, 1920x1009: **2,865-3,871 FPS**, 1% lows 1,257-1,908; the in-game FPS
  module shows `1780 FPS` in the captured screenshot
- VSync off in all runs; `capOwner=unlimited`

The OpenGL path is the default and does not depend on Astatine.

## Licensing

The Astatine tree keeps its upstream licensing untouched:

- `LICENSE.md` (AGPL-3.0-only), `NOTICE.md`, `THIRD-PARTY.txt` and
  `third_party_licenses/*` remain in `luka-vulkan-main` and `mc1.7.10`
- The 1.7.10 notice documents luka's modifications (async terrain, 1.7.10
  retargeting, connected textures, shader packs)
- This repository does not redistribute Astatine; the launcher does not download
  it

## Known limits

- The launcher has no one-click Astatine provisioning. The Vulkan profile needs a
  portable Fabric runtime bundle (loader + Astatine + Pylon + OSL + Kotlin) and a
  matching remapped client; that is not implemented.
- Multiplayer on the Astatine runtime was not verified; only the integrated
  server/singleplayer path was.
- The resource pack (`TerrainTest.zip`) still does not apply; the log reports
  `Resource packs: Default`. Unrelated to the renderer work.
- Non-fatal startup errors remain: `BetterFastRender`
  `NoClassDefFoundError: net/minecraft/launchwrapper/Launch`, MCPatcher Better
  Glass NPE, offline `status.mojang.com`/websocket timeouts.
