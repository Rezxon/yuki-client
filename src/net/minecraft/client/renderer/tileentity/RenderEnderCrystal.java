package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelEnderCrystal;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderEnderCrystal extends Render {
   private static final ResourceLocation enderCrystalTextures = new ResourceLocation("textures/entity/endercrystal/endercrystal.png");
   private ModelBase field_76995_b;

   public RenderEnderCrystal() {
      this.shadowSize = 0.6846154F * 0.7303371F;
      this.field_76995_b = new ModelEnderCrystal(0.0F, true);
   }

   public void doRender(EntityEnderCrystal par1, double par2, double par3, double par4, float par5, float par6) {
      float var10 = (float)par1.innerRotation + par6;
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
      this.bindTexture(enderCrystalTextures);
      float var11 = MathHelper.sin(var10 * 0.056818184F * 3.52F) / 2.0F + 0.12727273F * 3.9285715F;
      var11 += var11 * var11;
      this.field_76995_b.render(par1, 0.0F, var10 * (float)3, var11 * 1.1470588F * 0.17435898F, 0.0F, 0.0F, 0.88461536F * 0.07065218F);
      GL11.glPopMatrix();
   }

   public ResourceLocation getEntityTexture(EntityEnderCrystal par1) {
      return enderCrystalTextures;
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityEnderCrystal)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityEnderCrystal)par1, par2, par3, par4, par5, par6);
   }
}
