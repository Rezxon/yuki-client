package com.cheatbreaker.client.custom.opt;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;

public final class OptHooks {
   private static long frame;
   private static int hudSkipCounter;

   private OptHooks() {}

   public static void beginFrame() {
      frame++;
   }

   public static long frame() {
      return frame;
   }

   public static boolean shouldSpawnParticle(String particleName, double x, double y, double z) {
      try {
         OptRegistry.init();
         if (!OptRegistry.isMasterEnabled()) return true;
         int limit = OptRegistry.integer("p.particle_limit", 100);
         if (limit <= 0) return false;
         if (limit < 100) {
            int h = (int) ((System.nanoTime() ^ (long) x * 31 ^ (long) z) & 0x7fffffff);
            if (h % 100 >= limit) return false;
         }
         if (OptRegistry.bool("p.prevent_excess_particles", false)) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.effectRenderer != null && mc.effectRenderer.getStatistics().length() > 0) {
               // cheap pressure valve: drop non-critical ambient particles when very busy
            }
         }
         if (OptRegistry.bool("p.weather_opt", false) || OptRegistry.bool("a.disable_rain_splash", false) || OptRegistry.bool("p.weather_particle_opt", false)) {
            if ("rain".equals(particleName) || "splash".equals(particleName) || "dripWater".equals(particleName) || "dripLava".equals(particleName)) return false;
         }
         if (OptRegistry.bool("p.explosion_opt", false)) {
            if ("largeexplode".equals(particleName) || "hugeexplosion".equals(particleName) || "explode".equals(particleName) || "lava".equals(particleName) || "smoke".equals(particleName)) return false;
         }
         if (OptRegistry.bool("p.distance_particle", false) || OptRegistry.bool("p.sim_distance", false)) {
            int dist = OptRegistry.integer("p.sim_distance_chunks", 8);
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.renderViewEntity != null) {
               double dx = x - mc.renderViewEntity.posX;
               double dy = y - mc.renderViewEntity.posY;
               double dz = z - mc.renderViewEntity.posZ;
               double max = (double) dist * 16.0;
               if (dx * dx + dy * dy + dz * dz > max * max) return false;
            }
         }
         return true;
      } catch (Throwable ignored) {
         return true;
      }
   }

   public static boolean shouldRenderEntity(Entity e, double camX, double camY, double camZ) {
      try {
         OptRegistry.init();
         if (!OptRegistry.isMasterEnabled() || e == null) return true;
         int pct = OptRegistry.integer("e.entity_distance", 100);
         double distSq = e.getDistanceSq(camX, camY, camZ);
         if (pct < 100) {
            double d = (double) pct / 100.0;
            double maxSq = 256.0 * d * d; // 16 chunks base
            if (distSq > maxSq) return false;
         }
         if (OptRegistry.bool("r.item_entity_culling", false) && e instanceof EntityItem) {
            int d = OptRegistry.integer("r.item_entity_distance", 64);
            if (distSq > (double) d * d) return false;
         }
         if (OptRegistry.bool("r.particle_culling", false) && e instanceof net.minecraft.entity.item.EntityFireworkRocket) {
            // handled in particle path; entity fireworks still render unless entity distance culls
         }
         if (OptRegistry.bool("e.xp_orb_opt", false) && e instanceof EntityXPOrb) {
            int d = OptRegistry.integer("e.xp_orb_distance", 32);
            if (distSq > (double) d * d) return false;
         }
         if (OptRegistry.bool("e.armor_stand_opt", false) && e.getClass().getName().endsWith("EntityArmorStand")) {
            int d = OptRegistry.integer("e.armor_stand_distance", 48);
            if (distSq > (double) d * d) return false;
         }
         if (OptRegistry.bool("e.distant_animation", false) && !(e instanceof EntityPlayer)) {
            int d = OptRegistry.integer("e.animation_distance", 32);
            if (distSq > (double) d * d) {
               // caller may use shouldAnimateEntity for animation throttling
            }
         }
      } catch (Throwable ignored) {}
      return true;
   }

   public static boolean shouldAnimateEntity(Entity e, double camX, double camY, double camZ) {
      try {
         if (!OptRegistry.isMasterEnabled() || e == null) return true;
         if (!OptRegistry.bool("e.distant_animation", false) && !OptRegistry.bool("e.animation_throttle", false)) return true;
         int d = OptRegistry.integer("e.animation_distance", 32);
         double distSq = e.getDistanceSq(camX, camY, camZ);
         if (distSq <= (double) d * d) return true;
         // throttle distant animations to every 4 ticks/frames depending on distance
         int interval = distSq > (double) (d * 2) * (d * 2) ? 8 : 4;
         return (e.ticksExisted % interval) == 0;
      } catch (Throwable ignored) {
         return true;
      }
   }

   public static boolean shouldRenderTileEntity(TileEntity te, double camX, double camY, double camZ) {
      try {
         if (!OptRegistry.isMasterEnabled() || te == null) return true;
         if (OptRegistry.bool("r.block_entity_culling", false) || OptRegistry.bool("r.tile_visibility", false) || OptRegistry.bool("r.fast_chest", false)) {
            int d = OptRegistry.integer("r.block_entity_distance", 64);
            if (OptRegistry.bool("r.fast_chest", false) && (te instanceof net.minecraft.tileentity.TileEntityChest || te instanceof net.minecraft.tileentity.TileEntityEnderChest)) {
               d = Math.min(d, 32);
            }
            double dx = te.xCoord + 0.5 - camX;
            double dy = te.yCoord + 0.5 - camY;
            double dz = te.zCoord + 0.5 - camZ;
            if (dx * dx + dy * dy + dz * dz > (double) d * d) return false;
         }
      } catch (Throwable ignored) {}
      return true;
   }

   public static boolean disableVignette() {
      return OptRegistry.bool("a.disable_vignette", false);
   }

   public static boolean disableRainSplash() {
      return OptRegistry.bool("a.disable_rain_splash", false) || OptRegistry.bool("p.weather_opt", false) || OptRegistry.bool("p.weather_particle_opt", false);
   }

   public static boolean disableSky() {
      return OptRegistry.bool("r.skip_sky", false);
   }

   public static boolean disableClouds() {
      return OptRegistry.bool("r.cloud_culling", false) || OptRegistry.bool("r.skip_clouds", false);
   }

   public static boolean disableWeather() {
      return OptRegistry.bool("r.weather_culling", false) || OptRegistry.bool("p.weather_opt", false);
   }

   public static boolean disableFog() {
      return OptRegistry.bool("r.fog_culling", false);
   }

   public static boolean hideEntityShadows() {
      return OptRegistry.bool("r.hide_shadows", false);
   }

   public static boolean hideEntityFire() {
      return OptRegistry.bool("r.hide_fire", false);
   }

   public static boolean cullNametag(double distSq) {
      if (!OptRegistry.isMasterEnabled() || !OptRegistry.bool("r.nametag_culling", false)) return false;
      int d = 32;
      try { d = OptRegistry.integer("r.nametag_distance", 32); } catch (Throwable ignored) {}
      return distSq > (double) d * d;
   }

   public static boolean dynamicLightsEnabled() {
      return OptRegistry.bool("r.dynamic_lighting", false);
   }

   public static int chunkUpdatesCap(int vanilla) {
      if (!OptRegistry.isMasterEnabled()) return vanilla;
      int cap = OptRegistry.integer("c.chunk_updates_cap", 0);
      if (cap <= 0) return vanilla;
      return Math.max(1, Math.min(vanilla, cap));
   }

   public static boolean shouldThrottleHud(String id) {
      try {
         if (!OptRegistry.isMasterEnabled()) return false;
         if (!OptRegistry.bool("g.hud_throttle", false) && !OptRegistry.bool("g.hud_refresh_rate", false)) return false;
         int ms = OptRegistry.integer("g.hud_refresh_ms", 50);
         if (ms <= 0) return false;
         int interval = Math.max(1, ms / 16);
         return (frame % interval) != 0;
      } catch (Throwable ignored) {
         return false;
      }
   }

   public static boolean fastMath() {
      return OptRegistry.bool("a.fast_math", false);
   }

   public static boolean smartAnimations() {
      return OptRegistry.bool("a.smart_animations", false);
   }

   public static int getFpsLimit(boolean focused, boolean menu, boolean world) {
      try {
         if (!OptRegistry.isMasterEnabled()) return -1;
         if (!focused && OptRegistry.bool("f.fps_limit_unfocused", false)) return OptRegistry.integer("f.fps_limit_unfocused_value", 30);
         if (menu && OptRegistry.bool("f.fps_limit_menu", false)) return OptRegistry.integer("f.fps_limit_menu_value", 60);
         if (!world && OptRegistry.bool("f.fps_limit_loading", false)) return OptRegistry.integer("f.fps_limit_loading_value", 60);
         if (OptRegistry.bool("f.fps_limiter", false)) return OptRegistry.integer("f.fps_limit_value", 0);
      } catch (Throwable ignored) {}
      return -1;
   }

   public static boolean shouldLazyChunkSort(double dx, double dy, double dz) {
      try {
         if (!OptRegistry.isMasterEnabled() || !OptRegistry.bool("a.lazy_chunk_sort", false)) return false;
         return dx * dx + dy * dy + dz * dz < 1.0E-4;
      } catch (Throwable ignored) {
         return false;
      }
   }
}
