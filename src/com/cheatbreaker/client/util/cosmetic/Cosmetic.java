package com.cheatbreaker.client.util.cosmetic;

import net.minecraft.util.ResourceLocation;

public class Cosmetic {
   private long lastUpdate;
   private float scale;
   private String name;
   private ResourceLocation location;
   private ResourceLocation previewLocation;
   private boolean equipped;
   private String playerId2;
   private String playerId = "";

   public Cosmetic(String playerId, String name, float scale, boolean equipped, String location) {
      this.playerId2 = playerId;
      this.name = name;
      this.scale = scale;
      this.equipped = equipped;
      this.location = new ResourceLocation(location);
      this.previewLocation = new ResourceLocation("preview/" + location);
   }

   public Cosmetic(long time, String var1, String name, String var2, float var3, boolean var4, String var5) {
      this.lastUpdate = time;
      this.playerId2 = var1;
      this.playerId = name;
      this.name = var2;
      this.scale = var3;
      this.equipped = var4;
      this.location = new ResourceLocation(var5);
      this.previewLocation = new ResourceLocation("preview/" + var5);
   }

   public Cosmetic(String var1, String name, String var2, float var3, boolean var4, String var5) {
      this.playerId2 = var1;
      this.playerId = name;
      this.name = var2;
      this.scale = var3;
      this.equipped = var4;
      this.location = new ResourceLocation(var5);
      this.previewLocation = new ResourceLocation("preview/" + var5);
   }

   public long getLastUpdate() {
      return this.lastUpdate;
   }

   public String getName_2() {
      return this.name;
   }

   public String getName() {
      return !this.playerId.equals("") ? this.playerId : this.name;
   }

   public ResourceLocation getLocation() {
      return this.location;
   }

   public float getScale() {
      return this.scale;
   }

   public String getPlayerId() {
      return this.playerId2;
   }

   public ResourceLocation getPreviewLocation() {
      return this.previewLocation;
   }

   public boolean isEquipped() {
      return this.equipped;
   }

   public void setEquipped(boolean bl) {
      this.equipped = bl;
   }

   @Override
   public String toString() {
      return "Cosmetic(UUID="
         + this.playerId2
         + "; LastUpdated="
         + this.lastUpdate
         + "; Name="
         + this.getName()
         + "; Type="
         + this.name
         + "; Scale="
         + this.scale
         + "; Active="
         + this.equipped
         + ")";
   }
}
