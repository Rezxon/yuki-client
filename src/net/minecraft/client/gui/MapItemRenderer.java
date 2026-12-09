package net.minecraft.client.gui;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

public class MapItemRenderer {
   private static final ResourceLocation mapIcons = new ResourceLocation("textures/map/map_icons.png");
   private final TextureManager textureManager;
   private final Map loadedMaps = Maps.newHashMap();

   public MapItemRenderer(TextureManager par1) {
      this.textureManager = par1;
   }

   public void func_148246_a(MapData par1) {
      this.func_148248_b(par1).func_148236_a();
   }

   public void func_148250_a(MapData par1, boolean par2) {
      this.func_148248_b(par1).func_148237_a(par2);
   }

   private MapItemRenderer.Instance func_148248_b(MapData par1) {
      MapItemRenderer.Instance var2 = (MapItemRenderer.Instance)this.loadedMaps.get(par1.mapName);
      if (var2 == null) {
         var2 = new MapItemRenderer.Instance(par1, null);
         this.loadedMaps.put(par1.mapName, var2);
      }

      return var2;
   }

   public void func_148249_a() {
      for (MapItemRenderer.Instance var2 : (Iterable<MapItemRenderer.Instance>)(Iterable)this.loadedMaps.values()) {
         this.textureManager.deleteTexture(var2.field_148240_d);
      }

      this.loadedMaps.clear();
   }

   public class Instance {
      private final MapData field_148242_b;
      private final DynamicTexture field_148243_c;
      private final ResourceLocation field_148240_d;
      private final int[] field_148241_e;

      private Instance(MapData par2) {
         this.field_148242_b = par2;
         this.field_148243_c = new DynamicTexture(128, 128);
         this.field_148241_e = this.field_148243_c.getTextureData();
         this.field_148240_d = MapItemRenderer.this.textureManager.getDynamicTextureLocation("map/" + par2.mapName, this.field_148243_c);

         for (int var3 = 0; var3 < this.field_148241_e.length; var3++) {
            this.field_148241_e[var3] = 0;
         }
      }

      private void func_148236_a() {
         for (int var1 = 0; var1 < 16384; var1++) {
            int var2 = this.field_148242_b.colors[var1] & 255;
            if (var2 / 4 == 0) {
               this.field_148241_e[var1] = (var1 + var1 / 128 & 1) * 8 + 16 << 24;
            } else {
               this.field_148241_e[var1] = MapColor.mapColorArray[var2 / 4].func_151643_b(var2 & 3);
            }
         }

         this.field_148243_c.updateDynamicTexture();
      }

      private void func_148237_a(boolean par1) {
         byte var2 = 0;
         byte var3 = 0;
         Tessellator var4 = Tessellator.instance;
         float var5 = 0.0F;
         MapItemRenderer.this.textureManager.bindTexture(this.field_148240_d);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(1, 771, 0, 1);
         GL11.glDisable(3008);
         var4.startDrawingQuads();
         var4.addVertexWithUV((double)((float)(var2 + 0) + var5), (double)((float)(var3 + 128) - var5), -0.008367346385334864 * 1.195122F, 0.0, 1.0);
         var4.addVertexWithUV((double)((float)(var2 + 128) - var5), (double)((float)(var3 + 128) - var5), -0.10555555074947127 * 0.094736844F, 1.0, 1.0);
         var4.addVertexWithUV((double)((float)(var2 + 128) - var5), (double)((float)(var3 + 0) + var5), -0.013802816361141602 * 0.7244898F, 1.0, 0.0);
         var4.addVertexWithUV((double)((float)(var2 + 0) + var5), (double)((float)(var3 + 0) + var5), 1.36F * -0.0073529409347778815, 0.0, 0.0);
         var4.draw();
         GL11.glEnable(3008);
         GL11.glDisable(3042);
         MapItemRenderer.this.textureManager.bindTexture(MapItemRenderer.mapIcons);
         int var6 = 0;

         for (MapData.MapCoord var8 : (Iterable<MapData.MapCoord>)(Iterable)this.field_148242_b.playersVisibleOnMap.values()) {
            if (!par1 || var8.iconSize == 1) {
               GL11.glPushMatrix();
               GL11.glTranslatef(
                  (float)var2 + (float)var8.centerX / 2.0F + (float)64, (float)var3 + (float)var8.centerZ / 2.0F + (float)64, -0.025714284F * 0.7777778F
               );
               GL11.glRotatef((float)(var8.iconRotation * 360) / (float)16, 0.0F, 0.0F, 1.0F);
               GL11.glScalef((float)4, (float)4, (float)3);
               GL11.glTranslatef(0.88297874F * -0.14156626F, 9.4F * 0.013297873F, 0.0F);
               float var9 = (float)(var8.iconSize % 4 + 0) / (float)4;
               float var10 = (float)(var8.iconSize / 4 + 0) / (float)4;
               float var11 = (float)(var8.iconSize % 4 + 1) / (float)4;
               float var12 = (float)(var8.iconSize / 4 + 1) / (float)4;
               var4.startDrawingQuads();
               var4.addVertexWithUV((double)-1, 1.0, (double)((float)var6 * 7.68116E-4F * 1.3018868F), (double)var9, (double)var10);
               var4.addVertexWithUV(1.0, 1.0, (double)((float)var6 * 3.9393944E-4F * 2.5384614F), (double)var11, (double)var10);
               var4.addVertexWithUV(1.0, (double)-1, (double)((float)var6 * 0.08219178F * 0.012166668F), (double)var11, (double)var12);
               var4.addVertexWithUV((double)-1, (double)-1, (double)((float)var6 * 0.0018500001F * 0.5405405F), (double)var9, (double)var12);
               var4.draw();
               GL11.glPopMatrix();
               var6++;
            }
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.0F, -0.055428572F * 0.72164947F);
         GL11.glScalef(1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }

      public Instance(MapData par2, Object par3) {
         this(par2);
      }
   }
}
