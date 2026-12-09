package com.cheatbreaker.client.cosmetic.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class DragonWingsModel extends ModelBase {
   private ResourceLocation resourceLocation = new ResourceLocation("textures/entity/enderdragon/dragon.png");
   private ModelRenderer modelRenderer;
   private ModelRenderer modelRenderer2;

   public DragonWingsModel(float var1) {
      this.textureWidth = 256;
      this.textureHeight = 256;
      this.setTextureOffset("wing.skin", -56, 88);
      this.setTextureOffset("wingtip.skin", -56, 144);
      this.setTextureOffset("wing.bone", 112, 88);
      this.setTextureOffset("wingtip.bone", 112, 136);
      this.modelRenderer = new ModelRenderer(this, "wing");
      this.modelRenderer.setRotationPoint(-12.0F, 5.0F, 2.0F);
      this.modelRenderer.addBox("bone", -56.0F, -4.0F, -4.0F, 56, 8, 8);
      this.modelRenderer.addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56);
      this.modelRenderer2 = new ModelRenderer(this, "wingtip");
      this.modelRenderer2.setRotationPoint(-56.0F, 0.0F, 0.0F);
      this.modelRenderer2.addBox("bone", -56.0F, -2.0F, -2.0F, 56, 4, 4);
      this.modelRenderer2.addBox("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56);
      this.modelRenderer.addChild(this.modelRenderer2);
   }

   public void method_590(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, ResourceLocation var9) {
      if (var1 instanceof EntityPlayer) {
         EntityPlayer var10 = (EntityPlayer)var1;
         Minecraft.getMinecraft().getTextureManager().bindTexture(var9);
         GL11.glPushMatrix();
         GL11.glScaled((double)var8, (double)var8, (double)var8);
         GL11.glRotatef(15.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.5F, 0.25F);
         float f8 = (float)(System.currentTimeMillis() % 2000L) / 2000.0F * (float) Math.PI * 2.0F;

         for (int var12 = 0; var12 < 2; var12++) {
            GL11.glEnable(2884);
            float var11 = 36.0F + var10.field_189;
            this.modelRenderer.rotateAngleX = -0.125F - (float)Math.cos((double)f8) * 0.175F * 1.1428572F;
            this.modelRenderer.rotateAngleY = 0.75F;
            this.modelRenderer.rotateAngleZ = (float)(Math.sin((double)f8) + 0.125) * 0.8F * 1.0F;
            this.modelRenderer2.rotateAngleZ = (float)(Math.sin((double)(f8 + 2.0F)) + 0.5) * 2.2258065F * 0.33695653F;
            this.modelRenderer.render(var7);
            GL11.glScalef(-1.0F, 1.0F, 1.0F);
            if (var12 == 0) {
               GL11.glCullFace(1028);
            }
         }

         GL11.glPopMatrix();
         GL11.glCullFace(1029);
         GL11.glDisable(2884);
      }
   }
}
