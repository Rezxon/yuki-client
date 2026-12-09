package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import org.lwjgl.opengl.GL11;

public class ModelDragon extends ModelBase {
   private ModelRenderer head;
   private ModelRenderer spine;
   private ModelRenderer jaw;
   private ModelRenderer body;
   private ModelRenderer rearLeg;
   private ModelRenderer frontLeg;
   private ModelRenderer rearLegTip;
   private ModelRenderer frontLegTip;
   private ModelRenderer rearFoot;
   private ModelRenderer frontFoot;
   private ModelRenderer wing;
   private ModelRenderer wingTip;
   private float partialTicks;

   public ModelDragon(float par1) {
      this.textureWidth = 256;
      this.textureHeight = 256;
      this.setTextureOffset("body.body", 0, 0);
      this.setTextureOffset("wing.skin", -56, 88);
      this.setTextureOffset("wingtip.skin", -56, 144);
      this.setTextureOffset("rearleg.main", 0, 0);
      this.setTextureOffset("rearfoot.main", 112, 0);
      this.setTextureOffset("rearlegtip.main", 196, 0);
      this.setTextureOffset("head.upperhead", 112, 30);
      this.setTextureOffset("wing.bone", 112, 88);
      this.setTextureOffset("head.upperlip", 176, 44);
      this.setTextureOffset("jaw.jaw", 176, 65);
      this.setTextureOffset("frontleg.main", 112, 104);
      this.setTextureOffset("wingtip.bone", 112, 136);
      this.setTextureOffset("frontfoot.main", 144, 104);
      this.setTextureOffset("neck.box", 192, 104);
      this.setTextureOffset("frontlegtip.main", 226, 138);
      this.setTextureOffset("body.scale", 220, 53);
      this.setTextureOffset("head.scale", 0, 0);
      this.setTextureOffset("neck.scale", 48, 0);
      this.setTextureOffset("head.nostril", 112, 0);
      float var2 = (float)-16;
      this.head = new ModelRenderer(this, "head");
      this.head.addBox("upperlip", (float)-6, (float)-1, (float)-8 + var2, 12, 5, 16);
      this.head.addBox("upperhead", (float)-8, (float)-8, (float)6 + var2, 16, 16, 16);
      this.head.mirror = true;
      this.head.addBox("scale", (float)-5, (float)-12, (float)12 + var2, 2, 4, 6);
      this.head.addBox("nostril", (float)-5, (float)-3, (float)-6 + var2, 2, 2, 4);
      this.head.mirror = false;
      this.head.addBox("scale", (float)3, (float)-12, (float)12 + var2, 2, 4, 6);
      this.head.addBox("nostril", (float)3, (float)-3, (float)-6 + var2, 2, 2, 4);
      this.jaw = new ModelRenderer(this, "jaw");
      this.jaw.setRotationPoint(0.0F, (float)4, (float)8 + var2);
      this.jaw.addBox("jaw", (float)-6, 0.0F, (float)-16, 12, 4, 16);
      this.head.addChild(this.jaw);
      this.spine = new ModelRenderer(this, "neck");
      this.spine.addBox("box", (float)-5, (float)-5, (float)-5, 10, 10, 10);
      this.spine.addBox("scale", (float)-1, (float)-9, (float)-3, 2, 4, 6);
      this.body = new ModelRenderer(this, "body");
      this.body.setRotationPoint(0.0F, (float)4, (float)8);
      this.body.addBox("body", (float)-12, 0.0F, (float)-16, 24, 24, 64);
      this.body.addBox("scale", (float)-1, (float)-6, (float)-10, 2, 6, 12);
      this.body.addBox("scale", (float)-1, (float)-6, (float)10, 2, 6, 12);
      this.body.addBox("scale", (float)-1, (float)-6, (float)30, 2, 6, 12);
      this.wing = new ModelRenderer(this, "wing");
      this.wing.setRotationPoint((float)-12, (float)5, 2.0F);
      this.wing.addBox("bone", (float)-56, (float)-4, (float)-4, 56, 8, 8);
      this.wing.addBox("skin", (float)-56, 0.0F, 2.0F, 56, 0, 56);
      this.wingTip = new ModelRenderer(this, "wingtip");
      this.wingTip.setRotationPoint((float)-56, 0.0F, 0.0F);
      this.wingTip.addBox("bone", (float)-56, (float)-2, (float)-2, 56, 4, 4);
      this.wingTip.addBox("skin", (float)-56, 0.0F, 2.0F, 56, 0, 56);
      this.wing.addChild(this.wingTip);
      this.frontLeg = new ModelRenderer(this, "frontleg");
      this.frontLeg.setRotationPoint((float)-12, (float)20, 2.0F);
      this.frontLeg.addBox("main", (float)-4, (float)-4, (float)-4, 8, 24, 8);
      this.frontLegTip = new ModelRenderer(this, "frontlegtip");
      this.frontLegTip.setRotationPoint(0.0F, (float)20, (float)-1);
      this.frontLegTip.addBox("main", (float)-3, (float)-1, (float)-3, 6, 24, 6);
      this.frontLeg.addChild(this.frontLegTip);
      this.frontFoot = new ModelRenderer(this, "frontfoot");
      this.frontFoot.setRotationPoint(0.0F, (float)23, 0.0F);
      this.frontFoot.addBox("main", (float)-4, 0.0F, (float)-12, 8, 4, 16);
      this.frontLegTip.addChild(this.frontFoot);
      this.rearLeg = new ModelRenderer(this, "rearleg");
      this.rearLeg.setRotationPoint((float)-16, (float)16, (float)42);
      this.rearLeg.addBox("main", (float)-8, (float)-4, (float)-8, 16, 32, 16);
      this.rearLegTip = new ModelRenderer(this, "rearlegtip");
      this.rearLegTip.setRotationPoint(0.0F, (float)32, (float)-4);
      this.rearLegTip.addBox("main", (float)-6, (float)-2, 0.0F, 12, 32, 12);
      this.rearLeg.addChild(this.rearLegTip);
      this.rearFoot = new ModelRenderer(this, "rearfoot");
      this.rearFoot.setRotationPoint(0.0F, (float)31, (float)4);
      this.rearFoot.addBox("main", (float)-9, 0.0F, (float)-20, 18, 6, 24);
      this.rearLegTip.addChild(this.rearFoot);
   }

   @Override
   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
      this.partialTicks = par4;
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      GL11.glPushMatrix();
      EntityDragon var8 = (EntityDragon)par1;
      float var9 = var8.prevAnimTime + (var8.animTime - var8.prevAnimTime) * this.partialTicks;
      this.jaw.rotateAngleX = (float)(Math.sin((double)(var9 * 3.859671F * 0.81395346F * 2.0F)) + 1.0) * 1.175F * 0.17021278F;
      float var10 = (float)(Math.sin((double)(var9 * 13.522508F * 0.23232323F * 2.0F - 1.0F)) + 1.0);
      var10 = (var10 * var10 * 1.0F + var10 * 2.0F) * 0.12884615F * 0.3880597F;
      GL11.glTranslatef(0.0F, var10 - 2.0F, (float)-3);
      GL11.glRotatef(var10 * 2.0F, 1.0F, 0.0F, 0.0F);
      float var11 = (float)-30;
      float var12 = 0.0F;
      float var13 = 3.5249999F * 0.42553192F;
      double[] var14 = var8.getMovementOffsets(6, this.partialTicks);
      float var15 = this.updateRotations(var8.getMovementOffsets(5, this.partialTicks)[0] - var8.getMovementOffsets(10, this.partialTicks)[0]);
      float var16 = this.updateRotations(var8.getMovementOffsets(5, this.partialTicks)[0] + (double)(var15 / 2.0F));
      var11 += 2.0F;
      float var17 = var9 * (float) Math.PI * 1.0F * 2.0F;
      var11 = (float)20;
      float var18 = (float)-12;

      for (int var20 = 0; var20 < 5; var20++) {
         double[] var21 = var8.getMovementOffsets(5 - var20, this.partialTicks);
         float var19 = (float)Math.cos((double)((float)var20 * 1.2375F * 0.36363637F + var17)) * 0.12531646F * 1.1969697F;
         this.spine.rotateAngleY = this.updateRotations(var21[0] - var14[0]) * 2.2883205F * 1.3728814F / (float)180 * var13;
         this.spine.rotateAngleX = var19 + (float)(var21[1] - var14[1]) * 2.8089535F * 1.1184211F / (float)180 * var13 * (float)5;
         this.spine.rotateAngleZ = -this.updateRotations(var21[0] - (double)var16) * 0.38709676F * 8.115782F / (float)180 * var13;
         this.spine.rotationPointY = var11;
         this.spine.rotationPointZ = var18;
         this.spine.rotationPointX = var12;
         var11 = (float)((double)var11 + Math.sin((double)this.spine.rotateAngleX) * (double)10);
         var18 = (float)((double)var18 - Math.cos((double)this.spine.rotateAngleY) * Math.cos((double)this.spine.rotateAngleX) * (double)10);
         var12 = (float)((double)var12 - Math.sin((double)this.spine.rotateAngleY) * Math.cos((double)this.spine.rotateAngleX) * (double)10);
         this.spine.render(par7);
      }

      this.head.rotationPointY = var11;
      this.head.rotationPointZ = var18;
      this.head.rotationPointX = var12;
      double[] var32 = var8.getMovementOffsets(0, this.partialTicks);
      this.head.rotateAngleY = this.updateRotations(var32[0] - var14[0]) * 0.47806844F * 6.571429F / (float)180 * 1.0F;
      this.head.rotateAngleZ = -this.updateRotations(var32[0] - (double)var16) * 3.8091812F * 0.82474226F / (float)180 * 1.0F;
      this.head.render(par7);
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-var15 * var13 * 1.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, (float)-1, 0.0F);
      this.body.rotateAngleZ = 0.0F;
      this.body.render(par7);

      for (int var34 = 0; var34 < 2; var34++) {
         GL11.glEnable(2884);
         float var31 = var9 * 1.0909091F * (float) (Math.PI * 11.0 / 12.0) * 2.0F;
         this.wing.rotateAngleX = 0.51428574F * 0.24305554F - (float)Math.cos((double)var31) * 0.8235294F * 0.24285714F;
         this.wing.rotateAngleY = 0.11071429F * 2.2580645F;
         this.wing.rotateAngleZ = (float)(Math.sin((double)var31) + 7.6666665F * 0.016304348164109524) * 1.2592592F * 0.63529414F;
         this.wingTip.rotateAngleZ = -((float)(Math.sin((double)(var31 + 2.0F)) + 1.3015873F * 0.3841463291772702)) * 0.6F * 1.25F;
         this.rearLeg.rotateAngleX = 1.0F + var10 * 0.048888892F * 2.0454545F;
         this.rearLegTip.rotateAngleX = 0.25531915F * 1.9583334F + var10 * 0.94F * 0.10638298F;
         this.rearFoot.rotateAngleX = 0.7758621F * 0.96666664F + var10 * 0.20357142F * 0.49122807F;
         this.frontLeg.rotateAngleX = 0.509434F * 2.5518517F + var10 * 0.09558823F * 1.0461539F;
         this.frontLegTip.rotateAngleX = -0.10101011F * 4.95F - var10 * 0.5934066F * 0.16851851F;
         this.frontFoot.rotateAngleX = 0.81666666F * 0.9183673F + var10 * 1.05F * 0.095238104F;
         this.wing.render(par7);
         this.frontLeg.render(par7);
         this.rearLeg.render(par7);
         GL11.glScalef((float)-1, 1.0F, 1.0F);
         if (var34 == 0) {
            GL11.glCullFace(1028);
         }
      }

      GL11.glPopMatrix();
      GL11.glCullFace(1029);
      GL11.glDisable(2884);
      float var35 = -((float)Math.sin((double)(var9 * ((float) Math.PI * 5.0F / 2.0F) * 0.4F * 2.0F))) * 0.0F;
      var17 = var9 * 0.6376812F * 4.9265885F * 2.0F;
      var11 = (float)10;
      var18 = (float)60;
      var12 = 0.0F;
      var14 = var8.getMovementOffsets(11, this.partialTicks);

      for (int var22 = 0; var22 < 12; var22++) {
         var32 = var8.getMovementOffsets(12 + var22, this.partialTicks);
         var35 = (float)((double)var35 + Math.sin((double)((float)var22 * 0.5092105F * 0.88372093F + var17)) * 0.93333334F * 0.05357142914162606);
         this.spine.rotateAngleY = (this.updateRotations(var32[0] - var14[0]) * var13 + (float)180) * 0.6129937F * 5.125F / (float)180;
         this.spine.rotateAngleX = var35 + (float)(var32[1] - var14[1]) * 0.90685153F * 3.4642856F / (float)180 * var13 * (float)5;
         this.spine.rotateAngleZ = this.updateRotations(var32[0] - (double)var16) * 0.0625F * (float) (Math.PI * 16) / (float)180 * var13;
         this.spine.rotationPointY = var11;
         this.spine.rotationPointZ = var18;
         this.spine.rotationPointX = var12;
         var11 = (float)((double)var11 + Math.sin((double)this.spine.rotateAngleX) * (double)10);
         var18 = (float)((double)var18 - Math.cos((double)this.spine.rotateAngleY) * Math.cos((double)this.spine.rotateAngleX) * (double)10);
         var12 = (float)((double)var12 - Math.sin((double)this.spine.rotateAngleY) * Math.cos((double)this.spine.rotateAngleX) * (double)10);
         this.spine.render(par7);
      }

      GL11.glPopMatrix();
   }

   private float updateRotations(double par1) {
      while (par1 >= (double)180) {
         par1 -= (double)360;
      }

      while (par1 < (double)-180) {
         par1 += (double)360;
      }

      return (float)par1;
   }
}
