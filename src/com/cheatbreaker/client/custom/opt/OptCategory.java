package com.cheatbreaker.client.custom.opt;

public enum OptCategory {
   RENDERING("Rendering"),
   CHUNKS_WORLD("Chunks & World"),
   ENTITIES("Entities & Players"),
   MEMORY_GC("Memory & GC"),
   CPU_THREADING("CPU & Threading"),
   TEXTURES_RESOURCES("Textures & Resources"),
   PARTICLES_EFFECTS("Particles & Effects"),
   NETWORKING_UPDATES("Networking & Updates"),
   GUI_HUD("GUI & HUD"),
   ADVANCED("Advanced");

   public final String label;
   OptCategory(String label) { this.label = label; }
}
