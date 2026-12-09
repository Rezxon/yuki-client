package net.minecraft.client.renderer.tileentity;

import java.util.Calendar;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.model.ModelLargeChest;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntityChestRenderer extends TileEntitySpecialRenderer {
   private static final ResourceLocation textureTrappedDouble = new ResourceLocation("textures/entity/chest/trapped_double.png");
   private static final ResourceLocation textureChristmasDouble = new ResourceLocation("textures/entity/chest/christmas_double.png");
   private static final ResourceLocation textureNormalDouble = new ResourceLocation("textures/entity/chest/normal_double.png");
   private static final ResourceLocation textureTrapped = new ResourceLocation("textures/entity/chest/trapped.png");
   private static final ResourceLocation textureChristmas = new ResourceLocation("textures/entity/chest/christmas.png");
   private static final ResourceLocation textureNormal = new ResourceLocation("textures/entity/chest/normal.png");
   private ModelChest simpleChest = new ModelChest();
   private ModelChest largeChest = new ModelLargeChest();
   private boolean isChristams;

   public TileEntityChestRenderer() {
      Calendar var1 = Calendar.getInstance();
      if (var1.get(2) + 1 == 12 && var1.get(5) >= 24 && var1.get(5) <= 26) {
         this.isChristams = true;
      }
   }

   public void renderTileEntityAt(TileEntityChest par1, double par2, double par3, double par4, float par5) {
      int var9;
      if (!par1.hasWorldObj()) {
         var9 = 0;
      } else {
         Block var10 = par1.getBlockType();
         var9 = par1.getBlockMetadata();
         if (var10 instanceof BlockChest && var9 == 0) {
            ((BlockChest)var10).initMetadata(par1.getWorld(), par1.xCoord, par1.yCoord, par1.zCoord);
            var9 = par1.getBlockMetadata();
         }

         par1.checkForAdjacentChests();
      }

      if (par1.adjacentChestZNeg == null && par1.adjacentChestXNeg == null) {
         ModelChest var14;
         if (par1.adjacentChestXPos == null && par1.adjacentChestZPos == null) {
            var14 = this.simpleChest;
            if (par1.getChestType() == 1) {
               this.bindTexture(textureTrapped);
            } else if (this.isChristams) {
               this.bindTexture(textureChristmas);
            } else {
               this.bindTexture(textureNormal);
            }
         } else {
            var14 = this.largeChest;
            if (par1.getChestType() == 1) {
               this.bindTexture(textureTrappedDouble);
            } else if (this.isChristams) {
               this.bindTexture(textureChristmasDouble);
            } else {
               this.bindTexture(textureNormalDouble);
            }
         }

         GL11.glPushMatrix();
         GL11.glEnable(32826);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glTranslatef((float)par2, (float)par3 + 1.0F, (float)par4 + 1.0F);
         GL11.glScalef(1.0F, (float)-1, (float)-1);
         GL11.glTranslatef(0.53571427F * 0.93333334F, 4.117647F * 0.12142857F, 0.5F * 1.0F);
         short var11 = 0;
         if (var9 == 2) {
            var11 = 180;
         }

         if (var9 == 3) {
            var11 = 0;
         }

         if (var9 == 4) {
            var11 = 90;
         }

         if (var9 == 5) {
            var11 = -90;
         }

         if (var9 == 2 && par1.adjacentChestXPos != null) {
            GL11.glTranslatef(1.0F, 0.0F, 0.0F);
         }

         if (var9 == 5 && par1.adjacentChestZPos != null) {
            GL11.glTranslatef(0.0F, 0.0F, (float)-1);
         }

         GL11.glRotatef((float)var11, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.75409836F * -0.6630435F, -0.5104167F * 0.97959185F, 1.0833334F * -0.46153843F);
         float var12 = par1.prevLidAngle + (par1.lidAngle - par1.prevLidAngle) * par5;
         if (par1.adjacentChestZNeg != null) {
            float var13 = par1.adjacentChestZNeg.prevLidAngle + (par1.adjacentChestZNeg.lidAngle - par1.adjacentChestZNeg.prevLidAngle) * par5;
            if (var13 > var12) {
               var12 = var13;
            }
         }

         if (par1.adjacentChestXNeg != null) {
            float var17 = par1.adjacentChestXNeg.prevLidAngle + (par1.adjacentChestXNeg.lidAngle - par1.adjacentChestXNeg.prevLidAngle) * par5;
            if (var17 > var12) {
               var12 = var17;
            }
         }

         var12 = 1.0F - var12;
         var12 = 1.0F - var12 * var12 * var12;
         var14.chestLid.rotateAngleX = -(var12 * 1.7756829F * 1.7692307F / 2.0F);
         var14.renderAll();
         GL11.glDisable(32826);
         GL11.glPopMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @Override
   public void renderTileEntityAt(TileEntity par1, double par2, double par3, double par4, float par5) {
      this.renderTileEntityAt((TileEntityChest)par1, par2, par3, par4, par5);
   }
}
