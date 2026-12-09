package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSheep extends RenderLiving {
   private static final ResourceLocation sheepTextures = new ResourceLocation("textures/entity/sheep/sheep_fur.png");
   private static final ResourceLocation shearedSheepTextures = new ResourceLocation("textures/entity/sheep/sheep.png");

   public RenderSheep(ModelBase par1, ModelBase par2, float par3) {
      super(par1, par3);
      this.setRenderPassModel(par2);
   }

   public int shouldRenderPass(EntitySheep par1, int par2, float par3) {
      if (par2 == 0 && !par1.getSheared()) {
         this.bindTexture(sheepTextures);
         if (par1.hasCustomNameTag() && "jeb_".equals(par1.getCustomNameTag())) {
            boolean var9 = true;
            int var5 = par1.ticksExisted / 25 + par1.getEntityId();
            int var6 = var5 % EntitySheep.fleeceColorTable.length;
            int var7 = (var5 + 1) % EntitySheep.fleeceColorTable.length;
            float var8 = ((float)(par1.ticksExisted % 25) + par3) / (float)25;
            GL11.glColor3f(
               EntitySheep.fleeceColorTable[var6][0] * (1.0F - var8) + EntitySheep.fleeceColorTable[var7][0] * var8,
               EntitySheep.fleeceColorTable[var6][1] * (1.0F - var8) + EntitySheep.fleeceColorTable[var7][1] * var8,
               EntitySheep.fleeceColorTable[var6][2] * (1.0F - var8) + EntitySheep.fleeceColorTable[var7][2] * var8
            );
         } else {
            int var4 = par1.getFleeceColor();
            GL11.glColor3f(EntitySheep.fleeceColorTable[var4][0], EntitySheep.fleeceColorTable[var4][1], EntitySheep.fleeceColorTable[var4][2]);
         }

         return 1;
      } else {
         return -1;
      }
   }

   public ResourceLocation getEntityTexture(EntitySheep par1) {
      return shearedSheepTextures;
   }

   @Override
   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass((EntitySheep)par1, par2, par3);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntitySheep)par1);
   }
}
