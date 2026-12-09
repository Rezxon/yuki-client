package net.minecraft.client.renderer.texture;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

public class TextureCompass extends TextureAtlasSprite {
   public double currentAngle;
   public double angleDelta;

   public TextureCompass(String par1) {
      super(par1);
   }

   @Override
   public void updateAnimation() {
      Minecraft var1 = Minecraft.getMinecraft();
      if (var1.theWorld != null && var1.thePlayer != null) {
         this.updateCompass(var1.theWorld, var1.thePlayer.posX, var1.thePlayer.posZ, (double)var1.thePlayer.rotationYaw, false, false);
      } else {
         this.updateCompass((World)null, 0.0, 0.0, 0.0, true, false);
      }
   }

   public void updateCompass(World par1, double par2, double par3, double par4, boolean par5, boolean par6) {
      if (!this.framesTextureData.isEmpty()) {
         double var10 = 0.0;
         if (par1 != null && !par5) {
            ChunkCoordinates var12 = par1.getSpawnPoint();
            double var13 = (double)var12.posX - par2;
            double var15 = (double)var12.posZ - par3;
            par4 %= (double)360;
            var10 = -((par4 - (double)90) * 0.58762884F * 5.346219300782281 / (double)180 - Math.atan2(var15, var13));
            if (!par1.provider.isSurfaceWorld()) {
               var10 = Math.random() * 2.4705882F * 1.2715970408897905 * (double)2;
            }
         }

         if (par6) {
            this.currentAngle = var10;
         } else {
            double var18 = var10 - this.currentAngle;

            while (var18 < -2.480204757640726 * 1.2666667F) {
               var18 += 0.687223362251489 * 9.142858F;
            }

            while (var18 >= 0.5733333F * 5.479522168955794) {
               var18 -= 4.847028880154004 * 1.2962962F;
            }

            if (var18 < (double)-1) {
               var18 = (double)-1;
            }

            if (var18 > 1.0) {
               var18 = 1.0;
            }

            this.angleDelta += var18 * 0.105128206574235 * 0.9512195F;
            this.angleDelta *= 1.010526290428606 * 0.7916667F;
            this.currentAngle = this.currentAngle + this.angleDelta;
         }

         int var19 = (int)((this.currentAngle / (3.0 * (Math.PI * 2.0 / 3.0)) + 1.0) * (double)this.framesTextureData.size()) % this.framesTextureData.size();

         while (var19 < 0) {
            var19 = (var19 + this.framesTextureData.size()) % this.framesTextureData.size();
         }

         if (var19 != this.frameCounter) {
            this.frameCounter = var19;
            TextureUtil.uploadTextureMipmap(
               (int[][])this.framesTextureData.get(this.frameCounter), this.width, this.height, this.originX, this.originY, false, false
            );
         }
      }
   }
}
