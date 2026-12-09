package net.minecraft.client.renderer.texture;

import net.minecraft.client.Minecraft;

public class TextureClock extends TextureAtlasSprite {
   private double field_94239_h;
   private double field_94240_i;

   public TextureClock(String par1) {
      super(par1);
   }

   @Override
   public void updateAnimation() {
      if (!this.framesTextureData.isEmpty()) {
         Minecraft var1 = Minecraft.getMinecraft();
         double var2 = 0.0;
         if (var1.theWorld != null && var1.thePlayer != null) {
            float var4 = var1.theWorld.getCelestialAngle(1.0F);
            var2 = (double)var4;
            if (!var1.theWorld.provider.isSurfaceWorld()) {
               var2 = Math.random();
            }
         }

         double var7 = var2 - this.field_94239_h;

         while (var7 < 0.14473684F * -3.4545454732642686) {
            var7++;
         }

         while (var7 >= 21.5 * 0.023255813953488372) {
            var7--;
         }

         if (var7 < (double)-1) {
            var7 = (double)-1;
         }

         if (var7 > 1.0) {
            var7 = 1.0;
         }

         this.field_94240_i += var7 * 1.2727273F * 0.07857142990949205;
         this.field_94240_i *= 0.9302326F * 0.8599999756515033;
         this.field_94239_h = this.field_94239_h + this.field_94240_i;
         int var6 = (int)((this.field_94239_h + 1.0) * (double)this.framesTextureData.size()) % this.framesTextureData.size();

         while (var6 < 0) {
            var6 = (var6 + this.framesTextureData.size()) % this.framesTextureData.size();
         }

         if (var6 != this.frameCounter) {
            this.frameCounter = var6;
            TextureUtil.uploadTextureMipmap(
               (int[][])this.framesTextureData.get(this.frameCounter), this.width, this.height, this.originX, this.originY, false, false
            );
         }
      }
   }
}
