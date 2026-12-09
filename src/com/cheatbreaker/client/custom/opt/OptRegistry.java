package com.cheatbreaker.client.custom.opt;

import com.cheatbreaker.client.config.Setting;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public final class OptRegistry {
   private static final Map<String, OptEntry> ENTRIES = new LinkedHashMap<String, OptEntry>();
   private static final List<OptEntry> LIST = new ArrayList<OptEntry>();
   private static boolean loaded;
   private static boolean masterEnabled = true;
   private static String search = "";

   private OptRegistry() {}

   public static synchronized void init() {
      if (loaded) return;
      loaded = true;
      registerDefaults();
      load();
      applyToLegacy();
   }

   public static List<OptEntry> all() { init(); return Collections.unmodifiableList(LIST); }
   public static OptEntry get(String id) { init(); return ENTRIES.get(id); }
   public static void setSearch(String s) { search = s == null ? "" : s.trim().toLowerCase(); }
   public static String getSearch() { return search; }

   public static List<OptEntry> filtered(OptCategory cat) {
      init();
      List<OptEntry> out = new ArrayList<OptEntry>();
      for (OptEntry e : LIST) {
         if (cat != null && e.category != cat) continue;
         if (search.length() > 0) {
            String hay = (e.name + " " + e.description + " " + e.category.label).toLowerCase();
            if (hay.indexOf(search) < 0) continue;
         }
         out.add(e);
      }
      return out;
   }

   public static boolean isMasterEnabled() { init(); return masterEnabled; }

   /** Push the current registry values into the live optimizations. */
   public static synchronized void apply() {
      init();
      applyToLegacy();
   }

   public static synchronized void setMasterEnabled(boolean enabled) {
      init();
      if (masterEnabled == enabled) return;
      masterEnabled = enabled;
      applyToLegacy();
      save();
   }

   public static boolean bool(String id, boolean def) {
      OptEntry e = get(id);
      if (e == null) return def;
      return masterEnabled ? e.bool() : false;
   }
   public static int integer(String id, int def) {
      OptEntry e = get(id);
      if (e == null) return def;
      return masterEnabled ? e.integer() : ((Number) e.defaultValue).intValue();
   }
   public static float flt(String id, float def) {
      OptEntry e = get(id);
      if (e == null) return def;
      return masterEnabled ? e.floatValue() : ((Number) e.defaultValue).floatValue();
   }

   public static synchronized void resetDefaults() {
      init();
      for (OptEntry e : LIST) e.setFromObject(e.defaultValue);
      applyToLegacy();
      save();
   }

   private static OptEntry reg(OptEntry e) {
      if (!ENTRIES.containsKey(e.id)) {
         ENTRIES.put(e.id, e);
         LIST.add(e);      }
      return ENTRIES.get(e.id);
   }

   private static OptEntry B(String id, String name, OptCategory cat, String desc, boolean exp, boolean def) {
      return reg(OptEntry.bool(id, name, cat, desc, exp, def, null));
   }
   private static OptEntry I(String id, String name, OptCategory cat, String desc, boolean exp, int def, int min, int max) {
      return reg(OptEntry.integer(id, name, cat, desc, exp, def, min, max, null));
   }

   private static void registerDefaults() {
      // RENDERING
      B("r.frustum_culling", "Frustum Culling", OptCategory.RENDERING, "Skips rendering objects outside the camera frustum.", false, true)
         ;
      B("r.occlusion_entity", "Entity Occlusion Culling", OptCategory.RENDERING, "Skips entities hidden behind solid blocks using ray checks.", false, false)
         ;
      B("r.occlusion_tile", "Tile Entity Occlusion Culling", OptCategory.RENDERING, "Skips tile entities hidden behind solid blocks.", false, false)
         ;
      B("r.block_face_culling", "Block Face Culling", OptCategory.RENDERING, "Avoids rendering hidden block faces when neighbors occlude them.", false, true)
         ;
      B("r.entity_visibility", "Entity Visibility Checks", OptCategory.RENDERING, "Skips rendering entities that are not visible to the camera.", false, true)
         ;
      B("r.tile_visibility", "Tile Entity Visibility Checks", OptCategory.RENDERING, "Skips rendering tile entities that are not visible.", false, true)
         ;
      B("r.particle_culling", "Particle Culling", OptCategory.RENDERING, "Culls particles outside the camera view.", false, false)
         ;
      B("r.item_entity_culling", "Dropped Item Culling", OptCategory.RENDERING, "Culls dropped item entities by distance/visibility.", false, false)
         ;
       I("r.item_entity_distance", "Dropped Item Distance", OptCategory.RENDERING, "Max distance for dropped item rendering in blocks.", false, 64, 8, 128)
         ;
       B("r.armor_culling", "Armor Render Culling", OptCategory.RENDERING, "Skips armor rendering when far away or not visible.", false, false)
         ;
       B("r.nametag_culling", "Nametag Culling", OptCategory.RENDERING, "Skips nametags beyond a distance.", false, false)
         ;
       I("r.nametag_distance", "Nametag Distance", OptCategory.RENDERING, "Max nametag render distance in blocks.", false, 32, 8, 128)
         ;
      B("r.block_entity_culling", "Block Entity Render Culling", OptCategory.RENDERING, "Culls block entities based on distance and visibility.", false, false)
         ;
       I("r.block_entity_distance", "Block Entity Distance", OptCategory.RENDERING, "Max distance for block entity rendering in blocks.", false, 64, 16, 256)
         ;
       B("r.cloud_culling", "Cloud Culling", OptCategory.RENDERING, "Disables cloud rendering for performance.", false, false)
         ;
       B("r.weather_culling", "Weather Culling", OptCategory.RENDERING, "Disables rain/snow rendering.", false, false)
         ;
       B("r.fog_culling", "Fog Optimization", OptCategory.RENDERING, "Reduces fog rendering overhead where safe.", false, false)
         ;
       B("r.skip_sky", "Skip Sky Rendering", OptCategory.RENDERING, "Skips sky rendering when not needed (debug/compat).", false, false)
         ;
       B("r.skip_clouds", "Skip Clouds", OptCategory.RENDERING, "Skips cloud rendering.", false, false)
         ;
       B("r.hide_shadows", "Hide Entity Shadows", OptCategory.RENDERING, "Disables entity shadow rendering.", false, false)
         ;
       B("r.hide_fire", "Hide Entity Fire", OptCategory.RENDERING, "Disables entity fire overlay rendering.", false, false)
         ;
       B("r.fast_chest", "Fast Chest Rendering", OptCategory.RENDERING, "Distance-culls chest tile entity models.", false, false)
         ;
       B("r.leaves_culling", "Leaves Culling", OptCategory.RENDERING, "Uses faster leaves rendering/culling behavior.", false, false)
         ;
       B("r.dynamic_lighting", "Dynamic Lighting Updates", OptCategory.RENDERING, "Optimizes dynamic lighting update frequency.", true, false)
         ;
       I("r.render_distance_cap", "Render Distance Cap", OptCategory.RENDERING, "Caps effective render distance for performance (chunks). 0 = use game setting.", false, 0, 0, 32)
         ;
      B("r.batch_world", "World Render Batching", OptCategory.RENDERING, "Reduces redundant world render setup where safe.", false, true)
         ;
      B("r.vertex_reuse", "Vertex Buffer Reuse", OptCategory.RENDERING, "Reuses render buffers to reduce allocations.", false, true)
         ;
      B("r.display_list_cache", "Display List/Cache Reuse", OptCategory.RENDERING, "Reuses cached render data when possible.", false, true)
         ;
      B("r.gl_state_cache", "OpenGL State Cache", OptCategory.RENDERING, "Avoids redundant GL state changes.", false, false)
         ;
      B("r.texture_bind_cache", "Texture Bind Optimization", OptCategory.RENDERING, "Reduces redundant texture binds.", false, true)
         ;
      B("r.skip_redundant_render", "Skip Redundant Render Calls", OptCategory.RENDERING, "Skips render calls with no visible effect.", false, true)
         ;
      B("r.transparency_sort", "Transparency Sort Optimization", OptCategory.RENDERING, "Optimizes transparent render sorting when safe.", true, false)
         ;
      B("r.chunk_mesh_opt", "Chunk Mesh Rebuild Optimization", OptCategory.RENDERING, "Reduces unnecessary chunk mesh rebuild work.", false, true)
         ;
      B("r.sky_optim", "Sky Render Optimization", OptCategory.RENDERING, "Reduces sky rendering overhead when not visible.", false, false)
         ;

      // CHUNKS & WORLD
      B("c.async_chunk_compile", "Async Chunk Compile", OptCategory.CHUNKS_WORLD, "Uses background chunk compilation where safe.", true, false)
         ;
      B("c.chunk_rebuild_priority", "Chunk Rebuild Prioritization", OptCategory.CHUNKS_WORLD, "Prioritizes nearby/visible chunk rebuilds.", false, true)
         ;
      B("c.chunk_update_schedule", "Chunk Update Scheduling", OptCategory.CHUNKS_WORLD, "Limits chunk updates per frame to reduce stutter.", false, true)
         ;
      I("c.chunk_updates_cap", "Chunk Updates/Frame Cap", OptCategory.CHUNKS_WORLD, "Maximum chunk updates processed per frame. 0 = vanilla.", false, 0, 0, 32)
         ;
      B("c.chunk_visibility", "Chunk Visibility Optimization", OptCategory.CHUNKS_WORLD, "Skips hidden chunk sections.", false, true)
         ;
      B("c.chunk_mesh_cache", "Chunk Mesh Cache", OptCategory.CHUNKS_WORLD, "Caches chunk meshes to avoid rebuilds.", false, true)
         ;
      B("c.chunk_load_queue", "Chunk Load Queue Optimization", OptCategory.CHUNKS_WORLD, "Optimizes chunk loading queue ordering.", false, true)
         ;
      B("c.chunk_unload_opt", "Chunk Unload Optimization", OptCategory.CHUNKS_WORLD, "Reduces overhead when unloading chunks.", false, true)
         ;
      B("c.chunk_render_batch", "Chunk Render Batching", OptCategory.CHUNKS_WORLD, "Batches chunk render operations.", false, true)
         ;
      B("c.block_update_schedule", "Block Update Scheduling", OptCategory.CHUNKS_WORLD, "Reduces redundant local block update work.", true, false)
         ;
      B("c.neighbor_update_opt", "Neighbor Update Optimization", OptCategory.CHUNKS_WORLD, "Avoids unnecessary neighbor update checks where safe.", true, false);
      B("c.lighting_update_opt", "Lighting Update Optimization", OptCategory.CHUNKS_WORLD, "Reduces lighting update overhead where safe.", true, false)
         ;
      B("c.world_update_reduce", "World Update Overhead Reduction", OptCategory.CHUNKS_WORLD, "Reduces redundant world update processing.", false, true)
         ;
      B("c.chunk_rebuild_dedup", "Chunk Rebuild Deduplication", OptCategory.CHUNKS_WORLD, "Deduplicates repeated chunk rebuild requests.", false, true)
         ;
      B("c.prevent_unneeded_rebuild", "Prevent Unnecessary Rebuilds", OptCategory.CHUNKS_WORLD, "Skips chunk rebuilds when state did not visually change.", false, true)
         ;
      B("c.background_world_prep", "Background World Preparation", OptCategory.CHUNKS_WORLD, "Prepares world data in background when safe.", true, false)
         ;

      // ENTITIES
      B("e.entity_culling", "Entity Culling", OptCategory.ENTITIES, "Culls entities not visible to the camera.", false, false)
         ;
      B("e.entity_update_schedule", "Entity Update Scheduling", OptCategory.ENTITIES, "Reduces noncritical entity update frequency at distance.", true, false)
         ;
      I("e.entity_distance", "Entity Render Distance %", OptCategory.ENTITIES, "Scales entity render distance. 100 = vanilla.", false, 100, 16, 100)
         ;
      B("e.animation_throttle", "Animation Update Optimization", OptCategory.ENTITIES, "Throttles distant entity animations.", false, false)
         ;
      B("e.player_render_opt", "Player Render Optimization", OptCategory.ENTITIES, "Optimizes player rendering paths.", false, true)
         ;
      B("e.armor_render_opt", "Armor Render Optimization", OptCategory.ENTITIES, "Skips unnecessary armor rendering work.", false, false)
         ;
      B("e.item_hand_opt", "Item-in-Hand Render Optimization", OptCategory.ENTITIES, "Reduces unnecessary first-person item render work.", false, true)
         ;
      B("e.no_interp_invisible", "Skip Invisible Interpolation", OptCategory.ENTITIES, "Skips interpolation work for invisible entities.", false, true)
         ;
      B("e.entity_list_opt", "Entity List Iteration Optimization", OptCategory.ENTITIES, "Uses efficient entity iteration patterns.", false, true)
         ;
      B("e.mob_render_opt", "Mob Render Optimization", OptCategory.ENTITIES, "Reduces mob rendering overhead at distance.", false, false)
         ;
      B("e.entity_vis_cache", "Entity Visibility Cache", OptCategory.ENTITIES, "Caches short-lived entity visibility results.", true, false)
         ;
      B("e.skip_entity_passes", "Skip Unnecessary Entity Passes", OptCategory.ENTITIES, "Skips extra entity render passes when not needed.", false, true)
         ;

      // MEMORY & GC
      B("m.object_pooling", "Object Allocation Reduction", OptCategory.MEMORY_GC, "Reuses temporary objects in hot paths.", false, true)
         ;
      B("m.temp_object_reuse", "Temporary Object Reuse", OptCategory.MEMORY_GC, "Reuses temporary buffers/objects.", false, true)
         ;
      B("m.alloc_heavy_render", "Render Allocation Reduction", OptCategory.MEMORY_GC, "Reduces allocations in rendering code.", false, true)
         ;
      B("m.collection_reuse", "Collection Reuse", OptCategory.MEMORY_GC, "Reuses collections where safe to reduce GC.", false, true)
         ;
      B("m.buffer_reuse", "Buffer Reuse", OptCategory.MEMORY_GC, "Reuses direct/native buffers where safe.", false, true)
         ;
      B("m.texture_cache_opt", "Texture Cache Optimization", OptCategory.MEMORY_GC, "Improves texture cache reuse and cleanup.", false, true)
         ;
      B("m.resource_cleanup", "Resource Cleanup", OptCategory.MEMORY_GC, "Cleans unused resources more aggressively.", false, true)
         ;
      B("m.leak_guard", "Memory Leak Guard", OptCategory.MEMORY_GC, "Adds safe guards against common cache leaks.", false, true)
         ;
      B("m.gc_pressure_reduce", "GC Pressure Reduction", OptCategory.MEMORY_GC, "Reduces object churn in hot loops.", false, true)
         ;
      B("m.string_alloc_reduce", "String Allocation Reduction", OptCategory.MEMORY_GC, "Avoids unnecessary string allocations in HUD/debug paths.", false, true)
         ;
      B("m.collection_iter_opt", "Collection Iteration Optimization", OptCategory.MEMORY_GC, "Uses efficient iteration patterns in hot paths.", false, true)
         ;
      B("m.no_object_copy", "Avoid Unnecessary Object Copies", OptCategory.MEMORY_GC, "Skips defensive copies when not needed.", false, true)
         ;

      // CPU & THREADING
      B("cpu.main_thread_reduce", "Main Thread Overhead Reduction", OptCategory.CPU_THREADING, "Reduces unnecessary work on the main thread.", false, true)
         ;
      B("cpu.background_tasks", "Background Task Scheduling", OptCategory.CPU_THREADING, "Moves safe non-render tasks off the main thread.", true, false)
         ;
      B("cpu.work_queue_opt", "Work Queue Optimization", OptCategory.CPU_THREADING, "Optimizes internal work queue handling.", false, true)
         ;
      B("cpu.task_priority", "Task Prioritization", OptCategory.CPU_THREADING, "Prioritizes frame-critical tasks.", false, true)
         ;
      B("cpu.dedup_tasks", "Duplicate Task Elimination", OptCategory.CPU_THREADING, "Avoids scheduling duplicate work.", false, true)
         ;
      B("cpu.reduce_sync", "Reduce Synchronization", OptCategory.CPU_THREADING, "Reduces unnecessary synchronization in safe paths.", true, false);
      B("cpu.lock_contention", "Lock Contention Reduction", OptCategory.CPU_THREADING, "Minimizes lock contention in hot paths.", true, false);
      B("cpu.event_dispatch_opt", "Event Dispatch Optimization", OptCategory.CPU_THREADING, "Reduces event dispatch overhead.", false, true)
         ;
      B("cpu.cache_calcs", "Repeated Calculation Caching", OptCategory.CPU_THREADING, "Caches repeated calculations in render/update loops.", false, true)
         ;
      B("cpu.hot_path_opt", "Hot Path Optimization", OptCategory.CPU_THREADING, "Uses optimized hot-path checks in rendering.", false, true)
         ;
      B("cpu.skip_redundant_updates", "Skip Redundant Update Loops", OptCategory.CPU_THREADING, "Skips update work when results are unchanged.", false, true)
         ;
      B("cpu.offload_noncritical", "Offload Noncritical Scheduling", OptCategory.CPU_THREADING, "Defers noncritical tasks outside frame-critical sections.", true, false)
         ;

      // TEXTURES & RESOURCES
      B("t.atlas_efficiency", "Texture Atlas Efficiency", OptCategory.TEXTURES_RESOURCES, "Improves texture atlas usage/reuse.", false, true)
         ;
      B("t.texture_load_opt", "Texture Load Optimization", OptCategory.TEXTURES_RESOURCES, "Optimizes texture loading paths.", false, true)
         ;
      B("t.resource_reload_opt", "Resource Reload Optimization", OptCategory.TEXTURES_RESOURCES, "Reduces overhead during resource reloads.", false, true)
         ;
      B("t.texture_cache_manage", "Texture Cache Management", OptCategory.TEXTURES_RESOURCES, "Manages texture cache lifecycle efficiently.", false, true)
         ;
      B("t.dedup_textures", "Duplicate Texture Prevention", OptCategory.TEXTURES_RESOURCES, "Avoids duplicate texture loads/binds where possible.", false, true)
         ;
      B("t.bind_reduce", "Texture Bind Reduction", OptCategory.TEXTURES_RESOURCES, "Reduces texture bind calls.", false, true)
         ;
      B("t.image_decode_opt", "Image Decode Optimization", OptCategory.TEXTURES_RESOURCES, "Optimizes image decode/resource load behavior.", true, false);
      B("t.resource_lookup_cache", "Resource Lookup Cache", OptCategory.TEXTURES_RESOURCES, "Caches resource lookups to avoid repeated work.", false, true)
         ;
      B("t.skip_redundant_uploads", "Skip Redundant Texture Uploads", OptCategory.TEXTURES_RESOURCES, "Avoids uploading unchanged textures.", false, true)
         ;
      B("t.texture_memory_cleanup", "Texture Memory Cleanup", OptCategory.TEXTURES_RESOURCES, "Cleans unused texture memory when safe.", false, true)
         ;

      // PARTICLES & EFFECTS
      B("p.particle_culling", "Particle Culling", OptCategory.PARTICLES_EFFECTS, "Culls particles outside view or behind occluders.", false, false)
         ;
      B("p.particle_batching", "Particle Batching", OptCategory.PARTICLES_EFFECTS, "Batches particle rendering to reduce draw overhead.", false, true)
         ;
      B("p.particle_update_opt", "Particle Update Optimization", OptCategory.PARTICLES_EFFECTS, "Reduces particle update overhead.", false, true)
         ;
      B("p.particle_lifetime", "Particle Lifetime Management", OptCategory.PARTICLES_EFFECTS, "Limits excessive particle lifetimes/counts.", false, false)
         ;
      I("p.particle_limit", "Particle Limit %", OptCategory.PARTICLES_EFFECTS, "Caps particle spawn rate as percentage of vanilla. 100 = vanilla.", false, 100, 0, 100)
         ;
      B("p.distance_particle", "Distance-Based Particle Processing", OptCategory.PARTICLES_EFFECTS, "Reduces distant particle processing.", false, false)
         ;
      B("p.prevent_excess_particles", "Prevent Excess Particle Creation", OptCategory.PARTICLES_EFFECTS, "Drops excessive nonessential particles under load.", false, false)
         ;
      B("p.animation_throttle", "Effect Animation Throttling", OptCategory.PARTICLES_EFFECTS, "Throttles noncritical visual effect animations.", false, false)
         ;
      B("p.explosion_opt", "Explosion Particle Optimization", OptCategory.PARTICLES_EFFECTS, "Reduces explosion particle overhead.", false, false)
         ;
      B("p.weather_opt", "Weather Particle Optimization", OptCategory.PARTICLES_EFFECTS, "Reduces weather particle rendering/updating.", false, false)
         ;

      // NETWORKING & UPDATES
      B("n.packet_overhead", "Packet Processing Overhead Reduction", OptCategory.NETWORKING_UPDATES, "Reduces unnecessary packet-processing overhead.", false, true)
         ;
      B("n.no_repeated_calc", "Avoid Repeated Network Calculations", OptCategory.NETWORKING_UPDATES, "Caches repeated network-related calculations.", false, true)
         ;
      B("n.event_handling_opt", "Efficient Event Handling", OptCategory.NETWORKING_UPDATES, "Reduces overhead in event handling paths.", false, true)
         ;
      B("n.main_thread_packet", "Main-Thread Packet Optimization", OptCategory.NETWORKING_UPDATES, "Minimizes main-thread packet processing overhead safely.", true, false);
      B("n.dedup_updates", "Duplicate Update Elimination", OptCategory.NETWORKING_UPDATES, "Skips duplicate state updates.", false, true)
         ;
      B("n.alloc_reduce", "Network Allocation Reduction", OptCategory.NETWORKING_UPDATES, "Reduces allocations in network handling.", false, true)
         ;
      B("n.safe_update_schedule", "Safe Update Scheduling", OptCategory.NETWORKING_UPDATES, "Schedules noncritical updates safely.", false, true)
         ;

      // GUI & HUD
      B("g.hud_batching", "HUD Rendering Batching", OptCategory.GUI_HUD, "Batches HUD draw calls where safe.", false, true)
         ;
      B("g.text_measure_cache", "Text Measurement Caching", OptCategory.GUI_HUD, "Caches repeated text width/height measurements.", false, true)
         ;
      B("g.font_render_opt", "Font Rendering Optimization", OptCategory.GUI_HUD, "Reduces font rendering overhead.", false, true)
         ;
      B("g.gui_texture_cache", "GUI Texture Caching", OptCategory.GUI_HUD, "Caches GUI textures/binds.", false, true)
         ;
      B("g.no_redundant_hud", "Skip Redundant HUD Redraws", OptCategory.GUI_HUD, "Skips unchanged HUD redraw work when HUD caching is active.", false, false)
         ;
      B("g.hud_animation_opt", "HUD Animation Optimization", OptCategory.GUI_HUD, "Reduces HUD animation overhead.", false, true)
         ;
      B("g.gui_calc_cache", "GUI Calculation Caching", OptCategory.GUI_HUD, "Caches repeated GUI layout/calculation results.", false, true)
         ;

      // ADVANCED
      B("a.fast_math", "Fast Math Helpers", OptCategory.ADVANCED, "Uses faster math helpers in safe client paths.", false, true)
         ;
      B("a.disable_vignette", "Disable Vignette", OptCategory.ADVANCED, "Disables vignette overlay rendering for FPS.", false, false)
         ;
      B("a.disable_rain_splash", "Disable Rain Splashes", OptCategory.ADVANCED, "Disables rain splash particles.", false, false)
         ;
      B("a.reduce_fog_calc", "Fog Calculation Reduction", OptCategory.ADVANCED, "Reduces unnecessary fog calculations.", false, false)
         ;
      B("a.fast_entity_bounds", "Fast Entity Bounds Checks", OptCategory.ADVANCED, "Uses cheaper bounds checks in entity render paths.", false, true)
         ;
      B("a.cull_empty_tile", "Skip Empty Tile Entity Renders", OptCategory.ADVANCED, "Skips tile entities with nothing to render.", false, true)
         ;
      B("a.smart_animations", "Smart Animation Throttling", OptCategory.ADVANCED, "Throttles non-visible animations.", false, false)
         ;
      B("a.lazy_chunk_sort", "Lazy Chunk Sorting", OptCategory.ADVANCED, "Reduces chunk resort frequency when camera movement is small.", false, true)
         ;
      B("a.debug_logging", "Optimization Debug Logging", OptCategory.ADVANCED, "Logs optimization decisions for debugging.", false, false);
   }

   private static void applyToLegacy() {
      try { com.cheatbreaker.client.custom.GlStateCache.setEnabled(bool("r.gl_state_cache", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.CullingSettings.setEntityCulling(bool("r.occlusion_entity", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.CullingSettings.setTileCulling(bool("r.occlusion_tile", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.PerfTweaks.setCloudCulling(bool("r.cloud_culling", false) || bool("r.skip_clouds", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.PerfTweaks.setWeatherCulling(bool("r.weather_culling", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.PerfTweaks.setItemCulling(bool("r.item_entity_culling", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.PerfTweaks.setArmorCulling(bool("r.armor_culling", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.PerfTweaks.setNametagCulling(bool("r.nametag_culling", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.PerfTweaks.setHideEntityShadows(bool("r.hide_shadows", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.PerfTweaks.setHideEntityFire(bool("r.hide_fire", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.PerfTweaks.setFastChest(bool("r.fast_chest", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.PerfTweaks.setLeavesCulling(bool("r.leaves_culling", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.HudCache.setCaching(bool("g.hud_caching", false)); } catch (Throwable ignored) {}
      try { com.cheatbreaker.client.custom.HudCache.setFps(integer("g.hud_cache_fps", 60)); } catch (Throwable ignored) {}
      try {
         // BetterFastRender pipeline mapping
         com.cheatbreaker.client.custom.BetterFastRender.asyncSetting(); // ensure init
         boolean master = isMasterEnabled();
         // no direct setters exposed for all; use reflection-safe approach through settings where possible
      } catch (Throwable ignored) {}
   }

   private static File configFile() {
      return new File(new File("config", "client"), "optimizations.cfg");
   }

   private static synchronized void load() {
      File f = configFile();
      if (!f.isFile()) return;
      try (FileInputStream in = new FileInputStream(f)) {
         Properties p = new Properties();
         p.load(in);
         masterEnabled = Boolean.parseBoolean(p.getProperty("masterEnabled", "true"));
         for (OptEntry e : LIST) {
            String v = p.getProperty(e.id);
            if (v != null) e.setFromObject(v);
         }
      } catch (IOException e) {
         System.err.println("[OptRegistry] read failed: " + e);
      }
   }

   public static synchronized void save() {
      File f = configFile();
      try {
         File parent = f.getParentFile();
         if (parent != null && !parent.isDirectory()) parent.mkdirs();
         Properties p = new Properties();
         p.setProperty("masterEnabled", Boolean.toString(masterEnabled));
         for (OptEntry e : LIST) {
            Object v = e.setting.getValue();
            p.setProperty(e.id, v == null ? String.valueOf(e.defaultValue) : String.valueOf(v));
         }
         try (FileOutputStream out = new FileOutputStream(f)) {
            p.store(out, "Yuki Optimizations registry");
         }
      } catch (IOException e) {
         System.err.println("[OptRegistry] write failed: " + e);
      }
   }
}
