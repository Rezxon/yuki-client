package net.minecraft.client.renderer.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockDragonEgg;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class RenderFallingBlock extends Render {
   private final RenderBlocks field_147920_a = new RenderBlocks();

   public RenderFallingBlock() {
      this.shadowSize = 0.10526316F * 4.75F;
   }

   public void doRender(EntityFallingBlock par1, double par2, double par3, double par4, float par5, float par6) {
      World var10 = par1.getWorldObj();
      Block var11 = par1.getBlock();
      int var12 = MathHelper.floor_double(par1.posX);
      int var13 = MathHelper.floor_double(par1.posY);
      int var14 = MathHelper.floor_double(par1.posZ);
      if (var11 != null && var11 != var10.a_(var12, var13, var14)) {
         GL11.glPushMatrix();
         GL11.glTranslatef((float)par2, (float)par3, (float)par4);
         this.bindEntityTexture(par1);
         GL11.glDisable(2896);
         if (var11 instanceof BlockAnvil) {
            this.field_147920_a.blockAccess = var10;
            Tessellator var15 = Tessellator.instance;
            var15.startDrawingQuads();
            var15.setTranslation(
               (double)((float)(-var12) - 0.055555556F * 9.0F),
               (double)((float)(-var13) - 3.6470587F * 0.13709678F),
               (double)((float)(-var14) - 0.36842105F * 1.3571429F)
            );
            this.field_147920_a.renderBlockAnvilMetadata((BlockAnvil)var11, var12, var13, var14, par1.metadata);
            var15.setTranslation(0.0, 0.0, 0.0);
            var15.draw();
         } else if (var11 instanceof BlockDragonEgg) {
            this.field_147920_a.blockAccess = var10;
            Tessellator var16 = Tessellator.instance;
            var16.startDrawingQuads();
            var16.setTranslation(
               (double)((float)(-var12) - 2.75F * 0.18181819F),
               (double)((float)(-var13) - 1.1022727F * 0.45360824F),
               (double)((float)(-var14) - 0.55F * 0.90909094F)
            );
            this.field_147920_a.renderBlockDragonEgg((BlockDragonEgg)var11, var12, var13, var14);
            var16.setTranslation(0.0, 0.0, 0.0);
            var16.draw();
         } else {
            this.field_147920_a.setRenderBoundsFromBlock(var11);
            this.field_147920_a.renderBlockSandFalling(var11, var10, var12, var13, var14, par1.metadata);
         }

         GL11.glEnable(2896);
         GL11.glPopMatrix();
      }
   }

   public ResourceLocation getEntityTexture(EntityFallingBlock par1) {
      return TextureMap.locationBlocksTexture;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityFallingBlock)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityFallingBlock)par1, par2, par3, par4, par5, par6);
   }
}
