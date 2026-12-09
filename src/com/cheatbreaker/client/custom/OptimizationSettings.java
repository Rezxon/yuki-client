package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class OptimizationSettings {
   private static final String TAG = "[Optimization] ";
   public static final String CPU_SET_NAME = "CPU SET (1 LP PER CORE)";
   public static final String CPU_SETS_HEADER = "CPU SETS";
   public static final String GPU_HEADER = "GPU";
   public static final String GPU_PRIORITY_NAME = "GPU PRIORITY";
   private static volatile boolean cpuSetPerCore;
   private static volatile boolean gpuPriority;
   private static volatile boolean winPriority;
   private static Setting winSetting;
   public static final String WIN_HEADER = "WINDOWS PRIORITY";
   public static final String WIN_PRIORITY_NAME = "WINDOWS PRIORITY BOOST";
   private static Setting gpuSetting;
   private static boolean loaded;
   private static Setting cpuSetSetting;
   private static String linuxOriginalAffinity;
   private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(new ThreadFactory() {
      @Override
      public Thread newThread(Runnable var1) {
         Thread var2 = new Thread(var1, "Optimization worker");
         var2.setDaemon(true);
         return var2;
      }
   });
   private static final String GPU_PREF_KEY = "HKCU\\Software\\Microsoft\\DirectX\\UserGpuPreferences";

   private OptimizationSettings() {
   }

   public static void startup() {
      try {
         try { com.cheatbreaker.client.custom.opt.OptRegistry.init(); } catch (Throwable ignored) {}
         load();
         if (cpuSetPerCore) {
            applyAsync(true);
         }

         if (gpuPriority) {
            applyGpuAsync(true);
         }

         if (winPriority) {
            applyWinPriorityAsync(true);
         }
      } catch (Throwable var1) {
         log("startup failed: " + var1);
      }
   }

   public static boolean isCpuSetPerCore() {
      return cpuSetPerCore;
   }

   public static void setCpuSetPerCore(boolean var0) {
      if (cpuSetPerCore != var0) {
         cpuSetPerCore = var0;
         save();
         applyAsync(var0);
      }
   }

   public static boolean isWinPriority() {
      return winPriority;
   }

   public static void setWinPriority(boolean var0) {
      if (winPriority != var0) {
         winPriority = var0;
         save();
         applyWinPriorityAsync(var0);
      }
   }

   public static synchronized Setting winPrioritySetting() {
      if (winSetting == null) {
         load();
         Setting var0 = new Setting("WINDOWS PRIORITY BOOST");
         setValue(var0, winPriority);
         Consumer var1 = new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               OptimizationSettings.setWinPriority(Boolean.TRUE.equals(var1));
            }
         };
         var0.onChange(var1);
         winSetting = var0;
      }

      return winSetting;
   }

   public static boolean isGpuPriority() {
      return gpuPriority;
   }

   public static void setGpuPriority(boolean var0) {
      if (gpuPriority != var0) {
         gpuPriority = var0;
         save();
         applyGpuAsync(var0);
      }
   }

   public static synchronized Setting gpuPrioritySetting() {
      if (gpuSetting == null) {
         load();
         Setting var0 = new Setting("GPU PRIORITY");
         setValue(var0, gpuPriority);
         Consumer var1 = new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               OptimizationSettings.setGpuPriority(Boolean.TRUE.equals(var1));
            }
         };
         var0.onChange(var1);
         gpuSetting = var0;
      }

      return gpuSetting;
   }

   public static synchronized Setting cpuSetSetting() {
      if (cpuSetSetting == null) {
         load();
         Setting var0 = new Setting("CPU SET (1 LP PER CORE)");
         setValue(var0, cpuSetPerCore);
         Consumer var1 = new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               OptimizationSettings.setCpuSetPerCore(Boolean.TRUE.equals(var1));
            }
         };
         var0.onChange(var1);
         cpuSetSetting = var0;
      }

      return cpuSetSetting;
   }

   public static Setting headerSetting(String var0) {
      Setting var1 = new Setting("label");
      setValue(var1, var0);
      return var1;
   }

   private static void setValue(Setting var0, Object var1) {
      try {
         Field var2 = Setting.class.getDeclaredField("value");
         var2.setAccessible(true);
         var2.set(var0, var1);
      } catch (Throwable var3) {
         throw new RuntimeException(var3);
      }
   }

   private static File configFile() {
      return new File(new File("config", "client"), "optimization.cfg");
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;
         File var0 = configFile();
         if (var0.isFile()) {
            try {
               FileInputStream var1 = new FileInputStream(var0);

               try {
                  Properties var2 = new Properties();
                  var2.load(var1);
                  cpuSetPerCore = Boolean.parseBoolean(var2.getProperty("cpuSetPerCore", "false"));
                  gpuPriority = Boolean.parseBoolean(var2.getProperty("gpuPriority", "false"));
                  winPriority = Boolean.parseBoolean(var2.getProperty("windowsPriorityBoost", "false"));
               } catch (Throwable var5) {
                  try {
                     var1.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }

                  throw var5;
               }

               var1.close();
            } catch (IOException var6) {
               log("could not read " + var0 + ": " + var6);
            }
         }
      }
   }

   private static synchronized void save() {
      File var0 = configFile();

      try {
         File var1 = var0.getParentFile();
         if (var1 != null && !var1.isDirectory()) {
            var1.mkdirs();
         }

         Properties var2 = new Properties();
         var2.setProperty("cpuSetPerCore", Boolean.toString(cpuSetPerCore));
         var2.setProperty("gpuPriority", Boolean.toString(gpuPriority));
         var2.setProperty("windowsPriorityBoost", Boolean.toString(winPriority));
         FileOutputStream var3 = new FileOutputStream(var0);

         try {
            var2.store(var3, "Optimization settings");
         } catch (Throwable var7) {
            try {
               var3.close();
            } catch (Throwable var6) {
               var7.addSuppressed(var6);
            }

            throw var7;
         }

         var3.close();
      } catch (IOException var8) {
         log("could not write " + var0 + ": " + var8);
      }
   }

   private static void applyAsync(final boolean var0) {
      WORKER.execute(new Runnable() {
         @Override
         public void run() {
            try {
               String var1 = System.getProperty("os.name", "").toLowerCase();
               String var2;
               if (var1.contains("win")) {
                  var2 = OptimizationSettings.applyWindows(var0);
               } else if (var1.contains("linux")) {
                  var2 = OptimizationSettings.applyLinux(var0);
               } else {
                  var2 = "CPU sets are not supported on this OS (" + var1 + ")";
               }

               OptimizationSettings.log("CPU SET (1 LP PER CORE) " + (var0 ? "ON" : "OFF") + ": " + var2);
            } catch (Throwable var3) {
               OptimizationSettings.log("CPU SET (1 LP PER CORE) " + (var0 ? "ON" : "OFF") + " failed: " + var3);
            }
         }
      });
   }

   private static void applyWinPriorityAsync(final boolean var0) {
      WORKER.execute(
         new Runnable() {
            @Override
            public void run() {
               String var1 = "WINDOWS PRIORITY BOOST " + (var0 ? "ON" : "OFF") + ": ";

               try {
                  String var2 = System.getProperty("os.name", "").toLowerCase();
                  if (!var2.contains("win")) {
                     OptimizationSettings.log(var1 + "only supported on Windows - nothing changed");
                     return;
                  }

                  OptimizationSettings.log(
                     var1 + OptimizationSettings.runPowerShell(OptimizationSettings.winPriorityScript(OptimizationSettings.currentPid(), var0))
                  );
               } catch (Throwable var3) {
                  OptimizationSettings.log(var1 + "failed: " + var3);
               }
            }
         }
      );
   }

   public static String winPriorityScript(long var0, boolean var2) {
      StringBuilder var3 = new StringBuilder();
      var3.append("$ErrorActionPreference = 'Stop'\n");
      var3.append("Add-Type -Namespace CbPrio -Name Native -MemberDefinition @'\n");
      var3.append("[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern IntPtr OpenProcess(uint access, bool inherit, uint pid);\n");
      var3.append("[DllImport(\"kernel32.dll\")] public static extern bool CloseHandle(IntPtr h);\n");
      var3.append("[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern bool SetPriorityClass(IntPtr h, uint cls);\n");
      var3.append("[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern uint GetPriorityClass(IntPtr h);\n");
      var3.append("[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern bool SetProcessPriorityBoost(IntPtr h, bool disable);\n");
      var3.append("[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern bool GetProcessPriorityBoost(IntPtr h, out bool disabled);\n");
      var3.append("'@\n");
      var3.append("$names = @{0x20='NORMAL';0x40='IDLE';0x4000='BELOW_NORMAL';0x8000='ABOVE_NORMAL';0x80='HIGH';0x100='REALTIME'}\n");
      var3.append("$h = [CbPrio.Native]::OpenProcess(0x1200, $false, [uint32]").append(var0).append(")\n");
      var3.append("if ($h -eq [IntPtr]::Zero) { throw ('OpenProcess failed, error ' + [Runtime.InteropServices.Marshal]::GetLastWin32Error()) }\n");
      var3.append("try {\n");
      if (var2) {
         var3.append(
            "  if (-not [CbPrio.Native]::SetPriorityClass($h, [uint32]0x80)) { throw ('SetPriorityClass failed, error ' + [Runtime.InteropServices.Marshal]::GetLastWin32Error()) }\n"
         );
         var3.append("  [void][CbPrio.Native]::SetProcessPriorityBoost($h, $false)\n");
      } else {
         var3.append(
            "  if (-not [CbPrio.Native]::SetPriorityClass($h, [uint32]0x20)) { throw ('SetPriorityClass failed, error ' + [Runtime.InteropServices.Marshal]::GetLastWin32Error()) }\n"
         );
      }

      var3.append("  $cls = [CbPrio.Native]::GetPriorityClass($h)\n");
      var3.append("  $dis = $false\n");
      var3.append("  [void][CbPrio.Native]::GetProcessPriorityBoost($h, [ref]$dis)\n");
      var3.append("  $want = ").append(var2 ? "0x80" : "0x20").append("\n");
      var3.append("  if ($cls -ne $want) { throw ('priority class is ' + $names[[int]$cls] + ', expected ").append(var2 ? "HIGH" : "NORMAL").append("') }\n");
      var3.append("  Write-Output ('process priority class is now ' + $names[[int]$cls] + ', dynamic boost ' + $(if ($dis) {'disabled'} else {'enabled'}))\n");
      var3.append("} finally { [void][CbPrio.Native]::CloseHandle($h) }\n");
      return var3.toString();
   }

   private static void applyGpuAsync(final boolean var0) {
      WORKER.execute(new Runnable() {
         @Override
         public void run() {
            String var1 = "GPU PRIORITY " + (var0 ? "ON" : "OFF") + ": ";

            try {
               String var2 = System.getProperty("os.name", "").toLowerCase();
               if (!var2.contains("win")) {
                  OptimizationSettings.log(var1 + "only supported on Windows (WDDM GPU scheduler) - nothing changed");
                  return;
               }

               StringBuilder var3 = new StringBuilder();

               try {
                  var3.append(OptimizationSettings.applyGpuPreferenceWindows(var0));
               } catch (Throwable var6) {
                  var3.append("GPU preference failed: ").append(var6);
               }

               var3.append(" | ");

               try {
                  var3.append(OptimizationSettings.runPowerShell(OptimizationSettings.gpuScript(OptimizationSettings.currentPid(), var0)));
               } catch (Throwable var5) {
                  var3.append("scheduler priority failed: ").append(var5);
               }

               OptimizationSettings.log(var1 + var3);
            } catch (Throwable var7) {
               OptimizationSettings.log(var1 + "failed: " + var7);
            }
         }
      });
   }

   public static String gpuScript(long var0, boolean var2) {
      StringBuilder var3 = new StringBuilder();
      var3.append("$ErrorActionPreference = 'Stop'\n");
      var3.append("Add-Type -Namespace CbGpu -Name Native -MemberDefinition @'\n");
      var3.append("[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern IntPtr OpenProcess(uint access, bool inherit, uint pid);\n");
      var3.append("[DllImport(\"kernel32.dll\")] public static extern bool CloseHandle(IntPtr h);\n");
      var3.append("[DllImport(\"gdi32.dll\")] public static extern int D3DKMTSetProcessSchedulingPriorityClass(IntPtr process, int priority);\n");
      var3.append("[DllImport(\"gdi32.dll\")] public static extern int D3DKMTGetProcessSchedulingPriorityClass(IntPtr process, out int priority);\n");
      var3.append("'@\n");
      var3.append("$names = @{0='IDLE';1='BELOW_NORMAL';2='NORMAL';3='ABOVE_NORMAL';4='HIGH';5='REALTIME'}\n");
      var3.append("$h = [CbGpu.Native]::OpenProcess(0x0600, $false, [uint32]").append(var0).append(")\n");
      var3.append("if ($h -eq [IntPtr]::Zero) { throw ('OpenProcess failed, error ' + [Runtime.InteropServices.Marshal]::GetLastWin32Error()) }\n");
      var3.append("try {\n");
      if (var2) {
         var3.append("  $st = [CbGpu.Native]::D3DKMTSetProcessSchedulingPriorityClass($h, 4)\n");
         var3.append("  if ($st -ne 0) { $st2 = [CbGpu.Native]::D3DKMTSetProcessSchedulingPriorityClass($h, 3) }\n");
         var3.append("  else { $st2 = 0 }\n");
         var3.append("  $cur = 0\n");
         var3.append("  $rb = [CbGpu.Native]::D3DKMTGetProcessSchedulingPriorityClass($h, [ref]$cur)\n");
         var3.append("  if ($rb -ne 0) { throw ('could not set GPU scheduling priority (NTSTATUS 0x{0:X8}); run the launcher as administrator' -f $st) }\n");
         var3.append(
            "  if ($cur -le 2) { throw ('GPU scheduling priority stayed ' + $names[$cur] + ' (NTSTATUS 0x{0:X8}); run the launcher as administrator' -f $st) }\n"
         );
         var3.append("  Write-Output ('GPU scheduler priority is now ' + $names[$cur])\n");
      } else {
         var3.append("  $st = [CbGpu.Native]::D3DKMTSetProcessSchedulingPriorityClass($h, 2)\n");
         var3.append("  if ($st -ne 0) { throw ('could not reset GPU scheduling priority (NTSTATUS 0x{0:X8})' -f $st) }\n");
         var3.append("  Write-Output 'GPU scheduler priority reset to NORMAL'\n");
      }

      var3.append("} finally { [void][CbGpu.Native]::CloseHandle($h) }\n");
      return var3.toString();
   }

   private static List<String> javaExecutables() {
      ArrayList var0 = new ArrayList();
      File var1 = new File(System.getProperty("java.home"), "bin");

      for (String var5 : new String[]{"javaw.exe", "java.exe"}) {
         File var6 = new File(var1, var5);
         if (var6.isFile()) {
            var0.add(var6.getAbsolutePath());
         }
      }

      return var0;
   }

   private static String applyGpuPreferenceWindows(boolean var0) throws Exception {
      List var1 = javaExecutables();
      if (var1.isEmpty()) {
         return "java executable not found";
      } else {
         for (String var3 : (Iterable<String>)(Iterable)var1) {
            ArrayList var4 = new ArrayList();
            var4.add("reg");
            if (var0) {
               var4.addAll(
                  Arrays.asList("add", "HKCU\\Software\\Microsoft\\DirectX\\UserGpuPreferences", "/v", var3, "/t", "REG_SZ", "/d", "GpuPreference=2;", "/f")
               );
            } else {
               var4.addAll(Arrays.asList("delete", "HKCU\\Software\\Microsoft\\DirectX\\UserGpuPreferences", "/v", var3, "/f"));
            }

            try {
               run(var4, 20);
            } catch (IOException var6) {
               if (var0) {
                  throw var6;
               }
            }
         }

         return var0
            ? "per-app GPU preference = High performance for " + var1.size() + " java executable(s) (applies on next launch)"
            : "per-app GPU preference removed";
      }
   }

   private static String runPowerShell(String var0) throws Exception {
      String var1 = Base64.getEncoder().encodeToString(var0.getBytes(StandardCharsets.UTF_16LE));
      String var2 = System.getenv("SystemRoot");
      String var3 = "powershell.exe";
      if (var2 != null) {
         File var4 = new File(var2, "System32\\WindowsPowerShell\\v1.0\\powershell.exe");
         if (var4.isFile()) {
            var3 = var4.getAbsolutePath();
         }
      }

      ArrayList var5 = new ArrayList();
      var5.addAll(Arrays.asList(var3, "-NoLogo", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-EncodedCommand", var1));
      return run(var5, 90);
   }

   private static long currentPid() {
      String var0 = ManagementFactory.getRuntimeMXBean().getName();
      return Long.parseLong(var0.substring(0, var0.indexOf(64)));
   }

   public static String windowsScript(long var0, boolean var2) {
      StringBuilder var3 = new StringBuilder();
      var3.append("$ErrorActionPreference = 'Stop'\n");
      var3.append("Add-Type -Namespace CbOpt -Name Native -MemberDefinition @'\n");
      var3.append("[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern IntPtr OpenProcess(uint access, bool inherit, uint pid);\n");
      var3.append("[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern bool CloseHandle(IntPtr h);\n");
      var3.append(
         "[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern bool GetSystemCpuSetInformation(IntPtr info, uint len, out uint retLen, IntPtr proc, uint flags);\n"
      );
      var3.append("[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern bool SetProcessDefaultCpuSets(IntPtr proc, uint[] ids, uint count);\n");
      var3.append(
         "[DllImport(\"kernel32.dll\", SetLastError=true)] public static extern bool GetProcessDefaultCpuSets(IntPtr proc, uint[] ids, uint count, out uint required);\n"
      );
      var3.append("'@\n");
      var3.append("$h = [CbOpt.Native]::OpenProcess(0x3000, $false, [uint32]").append(var0).append(")\n");
      var3.append("if ($h -eq [IntPtr]::Zero) { throw ('OpenProcess failed, error ' + [Runtime.InteropServices.Marshal]::GetLastWin32Error()) }\n");
      var3.append("try {\n");
      if (var2) {
         var3.append("  $len = [uint32]0\n");
         var3.append("  [void][CbOpt.Native]::GetSystemCpuSetInformation([IntPtr]::Zero, 0, [ref]$len, [IntPtr]::Zero, 0)\n");
         var3.append("  if ($len -eq 0) { throw 'GetSystemCpuSetInformation returned no data (Windows 10 or newer is required)' }\n");
         var3.append("  $buf = [Runtime.InteropServices.Marshal]::AllocHGlobal([int]$len)\n");
         var3.append("  try {\n");
         var3.append(
            "    if (-not [CbOpt.Native]::GetSystemCpuSetInformation($buf, $len, [ref]$len, [IntPtr]::Zero, 0)) { throw ('GetSystemCpuSetInformation failed, error ' + [Runtime.InteropServices.Marshal]::GetLastWin32Error()) }\n"
         );
         var3.append("    $seen = @{}\n");
         var3.append("    $ids = New-Object 'System.Collections.Generic.List[uint32]'\n");
         var3.append("    $total = 0\n");
         var3.append("    $off = 0\n");
         var3.append("    while ($off -lt [int]$len) {\n");
         var3.append("      $size = [Runtime.InteropServices.Marshal]::ReadInt32($buf, $off)\n");
         var3.append("      if ($size -le 0) { break }\n");
         var3.append("      $type = [Runtime.InteropServices.Marshal]::ReadInt32($buf, $off + 4)\n");
         var3.append("      if ($type -eq 0) {\n");
         var3.append("        $total++\n");
         var3.append("        $id = [uint32][Runtime.InteropServices.Marshal]::ReadInt32($buf, $off + 8)\n");
         var3.append("        $group = [int][Runtime.InteropServices.Marshal]::ReadInt16($buf, $off + 12)\n");
         var3.append("        $core = [int][Runtime.InteropServices.Marshal]::ReadByte($buf, $off + 15)\n");
         var3.append("        $key = '' + $group + '/' + $core\n");
         var3.append("        if (-not $seen.ContainsKey($key)) { $seen[$key] = $true; $ids.Add($id) }\n");
         var3.append("      }\n");
         var3.append("      $off += $size\n");
         var3.append("    }\n");
         var3.append("    if ($ids.Count -eq 0) { throw 'no CPU sets found' }\n");
         var3.append("    $arr = $ids.ToArray()\n");
         var3.append(
            "    if (-not [CbOpt.Native]::SetProcessDefaultCpuSets($h, $arr, [uint32]$arr.Length)) { throw ('SetProcessDefaultCpuSets failed, error ' + [Runtime.InteropServices.Marshal]::GetLastWin32Error()) }\n"
         );
         var3.append("    $req = [uint32]0\n");
         var3.append("    [void][CbOpt.Native]::GetProcessDefaultCpuSets($h, $null, 0, [ref]$req)\n");
         var3.append("    Write-Output ('CPUSET_OK pinned to ' + $req + ' logical processors (one per core) out of ' + $total)\n");
         var3.append("  } finally { [Runtime.InteropServices.Marshal]::FreeHGlobal($buf) }\n");
      } else {
         var3.append(
            "  if (-not [CbOpt.Native]::SetProcessDefaultCpuSets($h, $null, 0)) { throw ('SetProcessDefaultCpuSets(clear) failed, error ' + [Runtime.InteropServices.Marshal]::GetLastWin32Error()) }\n"
         );
         var3.append("  Write-Output 'CPUSET_OK default CPU sets cleared (all logical processors available)'\n");
      }

      var3.append("} finally { [void][CbOpt.Native]::CloseHandle($h) }\n");
      return var3.toString();
   }

   private static String applyWindows(boolean var0) throws Exception {
      String var1 = windowsScript(currentPid(), var0);
      String var2 = Base64.getEncoder().encodeToString(var1.getBytes(StandardCharsets.UTF_16LE));
      String var3 = System.getenv("SystemRoot");
      String var4 = "powershell.exe";
      if (var3 != null) {
         File var5 = new File(var3, "System32\\WindowsPowerShell\\v1.0\\powershell.exe");
         if (var5.isFile()) {
            var4 = var5.getAbsolutePath();
         }
      }

      ArrayList var6 = new ArrayList();
      var6.add(var4);
      var6.add("-NoLogo");
      var6.add("-NoProfile");
      var6.add("-NonInteractive");
      var6.add("-ExecutionPolicy");
      var6.add("Bypass");
      var6.add("-EncodedCommand");
      var6.add(var2);
      return run(var6, 90);
   }

   public static TreeSet<Integer> pickOnePerCore(Map<Integer, String> var0) {
      TreeSet var1 = new TreeSet();
      HashMap var2 = new HashMap();

      for (Entry var4 : (Iterable<Entry>)(Iterable)new TreeMap(var0).entrySet()) {
         String var5 = ((String)var4.getValue()).trim();
         if (!var2.containsKey(var5)) {
            var2.put(var5, Boolean.TRUE);
            TreeSet var6 = parseCpuList(var5);
            if (var6.isEmpty()) {
               var1.add((Integer)var4.getKey());
            } else {
               var1.add((Integer)var6.first());
            }
         }
      }

      return var1;
   }

   public static TreeSet<Integer> parseCpuList(String var0) {
      TreeSet var1 = new TreeSet();

      for (String var5 : var0.trim().split(",")) {
         var5 = var5.trim();
         if (!var5.isEmpty()) {
            int var6 = var5.indexOf(45);
            if (var6 > 0) {
               int var7 = Integer.parseInt(var5.substring(0, var6).trim());
               int var8 = Integer.parseInt(var5.substring(var6 + 1).trim());

               for (int var9 = var7; var9 <= var8; var9++) {
                  var1.add(var9);
               }
            } else {
               var1.add(Integer.parseInt(var5));
            }
         }
      }

      return var1;
   }

   private static String joinCpus(TreeSet<Integer> var0) {
      StringBuilder var1 = new StringBuilder();

      for (Integer var3 : var0) {
         if (var1.length() > 0) {
            var1.append(',');
         }

         var1.append(var3);
      }

      return var1.toString();
   }

   private static String allowedCpusLinux() throws IOException {
      for (String var1 : Files.readAllLines(new File("/proc/self/status").toPath(), StandardCharsets.UTF_8)) {
         if (var1.startsWith("Cpus_allowed_list:")) {
            return var1.substring("Cpus_allowed_list:".length()).trim();
         }
      }

      throw new IOException("Cpus_allowed_list not found");
   }

   private static String applyLinux(boolean var0) throws Exception {
      long var1 = currentPid();
      if (!var0) {
         if (linuxOriginalAffinity == null) {
            return "nothing to restore";
         } else {
            String var9 = run(Arrays.asList("taskset", "-a", "-c", "-p", linuxOriginalAffinity, Long.toString(var1)), 20);
            String var10 = linuxOriginalAffinity;
            linuxOriginalAffinity = null;
            return "affinity restored to " + var10;
         }
      } else {
         String var3 = allowedCpusLinux();
         TreeSet var4 = parseCpuList(var3);
         LinkedHashMap var5 = new LinkedHashMap();

         for (Integer var7 : (Iterable<Integer>)(Iterable)var4) {
            File var8 = new File("/sys/devices/system/cpu/cpu" + var7 + "/topology/thread_siblings_list");
            if (var8.isFile()) {
               var5.put(var7, new String(Files.readAllBytes(var8.toPath()), StandardCharsets.UTF_8).trim());
            } else {
               var5.put(var7, Integer.toString(var7));
            }
         }

         TreeSet var11 = pickOnePerCore(var5);
         var11.retainAll(var4);
         if (var11.isEmpty()) {
            return "no usable cores found";
         } else {
            if (linuxOriginalAffinity == null) {
               linuxOriginalAffinity = var3;
            }

            run(Arrays.asList("taskset", "-a", "-c", "-p", joinCpus(var11), Long.toString(var1)), 20);
            return "pinned to logical CPUs " + joinCpus(var11) + " (now allowed: " + allowedCpusLinux() + ")";
         }
      }
   }

   private static String run(List<String> var0, int var1) throws Exception {
      ProcessBuilder var2 = new ProcessBuilder(var0);
      var2.redirectErrorStream(true);
      Process var3 = var2.start();
      var3.getOutputStream().close();
      final StringBuilder var4 = new StringBuilder();
      final BufferedReader var5 = new BufferedReader(new InputStreamReader(var3.getInputStream(), StandardCharsets.UTF_8));
      Thread var6 = new Thread(new Runnable() {
         @Override
         public void run() {
            String var1;
            try {
               while ((var1 = var5.readLine()) != null) {
                  synchronized (var4) {
                     var4.append(var1).append('\n');
                  }
               }
            } catch (IOException var5x) {
            }
         }
      }, "Optimization output reader");
      var6.setDaemon(true);
      var6.start();
      if (!var3.waitFor((long)var1, TimeUnit.SECONDS)) {
         var3.destroyForcibly();
         throw new IOException("timed out");
      } else {
         var6.join(2000L);
         String var7;
         synchronized (var4) {
            var7 = var4.toString().trim();
         }

         if (var3.exitValue() != 0) {
            throw new IOException("exit " + var3.exitValue() + ": " + var7);
         } else {
            return var7.replace("CPUSET_OK ", "");
         }
      }
   }

   private static void log(String var0) {
      System.out.println("[Optimization] " + var0);
   }
}
