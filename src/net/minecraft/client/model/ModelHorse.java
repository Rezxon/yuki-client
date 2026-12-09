package net.minecraft.client.model;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelHorse extends ModelBase {
   private ModelRenderer head;
   private ModelRenderer mouthTop;
   private ModelRenderer mouthBottom;
   private ModelRenderer horseLeftEar;
   private ModelRenderer horseRightEar;
   private ModelRenderer muleLeftEar;
   private ModelRenderer muleRightEar;
   private ModelRenderer neck;
   private ModelRenderer horseFaceRopes;
   private ModelRenderer mane;
   private ModelRenderer body;
   private ModelRenderer tailBase;
   private ModelRenderer tailMiddle;
   private ModelRenderer tailTip;
   private ModelRenderer backLeftLeg;
   private ModelRenderer backLeftShin;
   private ModelRenderer backLeftHoof;
   private ModelRenderer backRightLeg;
   private ModelRenderer backRightShin;
   private ModelRenderer backRightHoof;
   private ModelRenderer frontLeftLeg;
   private ModelRenderer frontLeftShin;
   private ModelRenderer frontLeftHoof;
   private ModelRenderer frontRightLeg;
   private ModelRenderer frontRightShin;
   private ModelRenderer frontRightHoof;
   private ModelRenderer muleLeftChest;
   private ModelRenderer muleRightChest;
   private ModelRenderer horseSaddleBottom;
   private ModelRenderer horseSaddleFront;
   private ModelRenderer horseSaddleBack;
   private ModelRenderer horseLeftSaddleRope;
   private ModelRenderer horseLeftSaddleMetal;
   private ModelRenderer horseRightSaddleRope;
   private ModelRenderer horseRightSaddleMetal;
   private ModelRenderer horseLeftFaceMetal;
   private ModelRenderer horseRightFaceMetal;
   private ModelRenderer horseLeftRein;
   private ModelRenderer horseRightRein;

   public ModelHorse() {
      this.textureWidth = 128;
      this.textureHeight = 128;
      this.body = new ModelRenderer(this, 0, 34);
      this.body.addBox((float)-5, (float)-8, (float)-19, 10, 10, 24);
      this.body.setRotationPoint(0.0F, (float)11, (float)9);
      this.tailBase = new ModelRenderer(this, 44, 0);
      this.tailBase.addBox((float)-1, (float)-1, 0.0F, 2, 2, 3);
      this.tailBase.setRotationPoint(0.0F, (float)3, (float)14);
      this.setBoxRotation(this.tailBase, 1.7068965F * -0.6646355F, 0.0F, 0.0F);
      this.tailMiddle = new ModelRenderer(this, 38, 7);
      this.tailMiddle.addBox(-4.3636365F * 0.34375F, (float)-2, (float)3, 3, 4, 7);
      this.tailMiddle.setRotationPoint(0.0F, (float)3, (float)14);
      this.setBoxRotation(this.tailMiddle, 1.0F * -1.134464F, 0.0F, 0.0F);
      this.tailTip = new ModelRenderer(this, 24, 3);
      this.tailTip.addBox(1.2702702F * -1.1808511F, 0.42696628F * -10.539474F, (float)9, 3, 4, 7);
      this.tailTip.setRotationPoint(0.0F, (float)3, (float)14);
      this.setBoxRotation(this.tailTip, -2.1366096F * 0.65625F, 0.0F, 0.0F);
      this.backLeftLeg = new ModelRenderer(this, 78, 29);
      this.backLeftLeg.addBox(0.8030303F * -3.1132076F, (float)-2, -1.3602941F * 1.8378378F, 4, 9, 5);
      this.backLeftLeg.setRotationPoint((float)4, (float)9, (float)11);
      this.backLeftShin = new ModelRenderer(this, 78, 43);
      this.backLeftShin.addBox((float)-2, 0.0F, 1.6530613F * -0.9074074F, 3, 5, 3);
      this.backLeftShin.setRotationPoint((float)4, (float)16, (float)11);
      this.backLeftHoof = new ModelRenderer(this, 78, 51);
      this.backLeftHoof.addBox(-1.6052631F * 1.5573771F, 0.42028984F * 12.134482F, (float)-2, 4, 3, 4);
      this.backLeftHoof.setRotationPoint((float)4, (float)16, (float)11);
      this.backRightLeg = new ModelRenderer(this, 96, 29);
      this.backRightLeg.addBox(2.3714285F * -0.63253015F, (float)-2, -1.1458333F * 2.1818182F, 4, 9, 5);
      this.backRightLeg.setRotationPoint((float)-4, (float)9, (float)11);
      this.backRightShin = new ModelRenderer(this, 96, 43);
      this.backRightShin.addBox((float)-1, 0.0F, 0.3382353F * -4.4347825F, 3, 5, 3);
      this.backRightShin.setRotationPoint((float)-4, (float)16, (float)11);
      this.backRightHoof = new ModelRenderer(this, 96, 51);
      this.backRightHoof.addBox(-1.0736842F * 1.3970588F, 13.599999F * 0.375F, (float)-2, 4, 3, 4);
      this.backRightHoof.setRotationPoint((float)-4, (float)16, (float)11);
      this.frontLeftLeg = new ModelRenderer(this, 44, 29);
      this.frontLeftLeg.addBox(0.48979592F * -3.8791666F, (float)-1, -3.7961538F * 0.5531915F, 3, 8, 4);
      this.frontLeftLeg.setRotationPoint((float)4, (float)9, (float)-8);
      this.frontLeftShin = new ModelRenderer(this, 44, 41);
      this.frontLeftShin.addBox(-6.6499996F * 0.2857143F, 0.0F, 1.0379747F * -1.5414634F, 3, 5, 3);
      this.frontLeftShin.setRotationPoint((float)4, (float)16, (float)-8);
      this.frontLeftHoof = new ModelRenderer(this, 44, 51);
      this.frontLeftHoof.addBox(0.61728394F * -3.8880002F, 0.93877554F * 5.4326086F, 1.3666667F * -1.5365853F, 4, 3, 4);
      this.frontLeftHoof.setRotationPoint((float)4, (float)16, (float)-8);
      this.frontRightLeg = new ModelRenderer(this, 60, 29);
      this.frontRightLeg.addBox(-1.5F * 0.73333335F, (float)-1, -3.4999998F * 0.6F, 3, 8, 4);
      this.frontRightLeg.setRotationPoint((float)-4, (float)9, (float)-8);
      this.frontRightShin = new ModelRenderer(this, 60, 41);
      this.frontRightShin.addBox(2.7894738F * -0.39433962F, 0.0F, -0.04897959F * 32.666668F, 3, 5, 3);
      this.frontRightShin.setRotationPoint((float)-4, (float)16, (float)-8);
      this.frontRightHoof = new ModelRenderer(this, 60, 51);
      this.frontRightHoof.addBox(2.8275862F * -0.56585366F, 1.5985074F * 3.1904762F, -4.62F * 0.45454547F, 4, 3, 4);
      this.frontRightHoof.setRotationPoint((float)-4, (float)16, (float)-8);
      this.head = new ModelRenderer(this, 0, 0);
      this.head.addBox(-0.29761907F * 8.4F, (float)-10, 0.12195122F * -12.299999F, 5, 5, 7);
      this.head.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.head, 18.333334F * 0.028559932F, 0.0F, 0.0F);
      this.mouthTop = new ModelRenderer(this, 24, 18);
      this.mouthTop.addBox((float)-2, (float)-10, (float)-7, 4, 3, 6);
      this.mouthTop.setRotationPoint(0.0F, 3.717647F * 1.0625F, (float)-10);
      this.setBoxRotation(this.mouthTop, 6.125F * 0.08548552F, 0.0F, 0.0F);
      this.mouthBottom = new ModelRenderer(this, 24, 27);
      this.mouthBottom.addBox((float)-2, (float)-7, 0.3125F * -20.8F, 4, 2, 5);
      this.mouthBottom.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.mouthBottom, (float) (Math.PI * 5.0 / 12.0) * 0.4F, 0.0F, 0.0F);
      this.head.addChild(this.mouthTop);
      this.head.addChild(this.mouthBottom);
      this.horseLeftEar = new ModelRenderer(this, 0, 0);
      this.horseLeftEar.addBox(0.7755319F * 0.5802469F, (float)-12, (float)4, 2, 3, 1);
      this.horseLeftEar.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.horseLeftEar, 0.4199699F * 1.2467532F, 0.0F, 0.0F);
      this.horseRightEar = new ModelRenderer(this, 0, 0);
      this.horseRightEar.addBox(1.0985916F * -2.2301283F, (float)-12, (float)4, 2, 3, 1);
      this.horseRightEar.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.horseRightEar, 0.09397927F * 5.571429F, 0.0F, 0.0F);
      this.muleLeftEar = new ModelRenderer(this, 0, 12);
      this.muleLeftEar.addBox((float)-2, (float)-16, (float)4, 2, 7, 1);
      this.muleLeftEar.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.muleLeftEar, 0.49450994F * 1.0588236F, 0.0F, 0.44594595F * 0.5870653F);
      this.muleRightEar = new ModelRenderer(this, 0, 12);
      this.muleRightEar.addBox(0.0F, (float)-16, (float)4, 2, 7, 1);
      this.muleRightEar.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.muleRightEar, 0.3829305F * 1.3673469F, 0.0F, -4.6251225F * 0.056603774F);
      this.neck = new ModelRenderer(this, 0, 12);
      this.neck.addBox(-1.7289157F * 1.1857142F, -17.966667F * 0.54545456F, (float)-2, 4, 14, 8);
      this.neck.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.neck, 0.68292683F * 0.76669824F, 0.0F, 0.0F);
      this.muleLeftChest = new ModelRenderer(this, 0, 34);
      this.muleLeftChest.addBox((float)-3, 0.0F, 0.0F, 8, 8, 3);
      this.muleLeftChest.setRotationPoint(-1.2313433F * 6.090909F, (float)3, (float)10);
      this.setBoxRotation(this.muleLeftChest, 0.0F, 0.55850536F * 2.8125F, 0.0F);
      this.muleRightChest = new ModelRenderer(this, 0, 47);
      this.muleRightChest.addBox((float)-3, 0.0F, 0.0F, 8, 8, 3);
      this.muleRightChest.setRotationPoint(20.76923F * 0.21666667F, (float)3, (float)10);
      this.setBoxRotation(this.muleRightChest, 0.0F, 0.7910448F * 1.9857237F, 0.0F);
      this.horseSaddleBottom = new ModelRenderer(this, 80, 0);
      this.horseSaddleBottom.addBox((float)-5, 0.0F, (float)-3, 10, 1, 8);
      this.horseSaddleBottom.setRotationPoint(0.0F, 2.0F, 2.0F);
      this.horseSaddleFront = new ModelRenderer(this, 106, 9);
      this.horseSaddleFront.addBox(1.9047619F * -0.7875F, (float)-1, (float)-3, 3, 1, 2);
      this.horseSaddleFront.setRotationPoint(0.0F, 2.0F, 2.0F);
      this.horseSaddleBack = new ModelRenderer(this, 80, 9);
      this.horseSaddleBack.addBox((float)-4, (float)-1, (float)3, 8, 1, 2);
      this.horseSaddleBack.setRotationPoint(0.0F, 2.0F, 2.0F);
      this.horseLeftSaddleMetal = new ModelRenderer(this, 74, 0);
      this.horseLeftSaddleMetal.addBox(-1.0535715F * 0.47457626F, (float)6, (float)-1, 1, 2, 2);
      this.horseLeftSaddleMetal.setRotationPoint((float)5, (float)3, 2.0F);
      this.horseLeftSaddleRope = new ModelRenderer(this, 70, 0);
      this.horseLeftSaddleRope.addBox(0.4878049F * -1.025F, 0.0F, 1.9354838F * -0.25833336F, 1, 6, 1);
      this.horseLeftSaddleRope.setRotationPoint((float)5, (float)3, 2.0F);
      this.horseRightSaddleMetal = new ModelRenderer(this, 74, 4);
      this.horseRightSaddleMetal.addBox(-0.78749996F * 0.63492066F, (float)6, (float)-1, 1, 2, 2);
      this.horseRightSaddleMetal.setRotationPoint((float)-5, (float)3, 2.0F);
      this.horseRightSaddleRope = new ModelRenderer(this, 80, 0);
      this.horseRightSaddleRope.addBox(-3.3636363F * 0.14864865F, 0.0F, -0.2027027F * 2.4666667F, 1, 6, 1);
      this.horseRightSaddleRope.setRotationPoint((float)-5, (float)3, 2.0F);
      this.horseLeftFaceMetal = new ModelRenderer(this, 74, 13);
      this.horseLeftFaceMetal.addBox(2.5135133F * 0.5967742F, (float)-8, (float)-4, 1, 2, 2);
      this.horseLeftFaceMetal.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.horseLeftFaceMetal, 0.8117647F * 0.645013F, 0.0F, 0.0F);
      this.horseRightFaceMetal = new ModelRenderer(this, 74, 13);
      this.horseRightFaceMetal.addBox(0.4915254F * -5.086207F, (float)-8, (float)-4, 1, 2, 2);
      this.horseRightFaceMetal.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.horseRightFaceMetal, 1.4F * 0.37399915F, 0.0F, 0.0F);
      this.horseLeftRein = new ModelRenderer(this, 44, 10);
      this.horseLeftRein.addBox(0.16304348F * 15.946666F, (float)-6, (float)-6, 0, 3, 16);
      this.horseLeftRein.setRotationPoint(0.0F, (float)4, (float)-10);
      this.horseRightRein = new ModelRenderer(this, 44, 5);
      this.horseRightRein.addBox(-1.9499999F * 1.3333334F, (float)-6, (float)-6, 0, 3, 16);
      this.horseRightRein.setRotationPoint(0.0F, (float)4, (float)-10);
      this.mane = new ModelRenderer(this, 58, 0);
      this.mane.addBox((float)-1, 0.8494624F * -13.537974F, (float)5, 2, 16, 4);
      this.mane.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.mane, 0.90697676F * 0.5773012F, 0.0F, 0.0F);
      this.horseFaceRopes = new ModelRenderer(this, 80, 12);
      this.horseFaceRopes.addBox(-1.891892F * 1.3214285F, -22.036364F * 0.45833334F, (float)-7, 5, 5, 12, 0.36190477F * 0.55263156F);
      this.horseFaceRopes.setRotationPoint(0.0F, (float)4, (float)-10);
      this.setBoxRotation(this.horseFaceRopes, 0.425424F * 1.2307693F, 0.0F, 0.0F);
   }

   @Override
   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      EntityHorse var8 = (EntityHorse)par1;
      int var9 = var8.getHorseType();
      float var10 = var8.getGrassEatingAmount(0.0F);
      boolean var11 = var8.isAdultHorse();
      boolean var12 = var11 && var8.isHorseSaddled();
      boolean var13 = var11 && var8.isChested();
      boolean var14 = var9 == 1 || var9 == 2;
      float var15 = var8.getHorseSize();
      boolean var16 = var8.riddenByEntity != null;
      if (var12) {
         this.horseFaceRopes.render(par7);
         this.horseSaddleBottom.render(par7);
         this.horseSaddleFront.render(par7);
         this.horseSaddleBack.render(par7);
         this.horseLeftSaddleRope.render(par7);
         this.horseLeftSaddleMetal.render(par7);
         this.horseRightSaddleRope.render(par7);
         this.horseRightSaddleMetal.render(par7);
         this.horseLeftFaceMetal.render(par7);
         this.horseRightFaceMetal.render(par7);
         if (var16) {
            this.horseLeftRein.render(par7);
            this.horseRightRein.render(par7);
         }
      }

      if (!var11) {
         GL11.glPushMatrix();
         GL11.glScalef(var15, 2.5945945F * 0.19270834F + var15 * 0.0625F * 8.0F, var15);
         GL11.glTranslatef(0.0F, 0.33850574F * 2.8064516F * (1.0F - var15), 0.0F);
      }

      this.backLeftLeg.render(par7);
      this.backLeftShin.render(par7);
      this.backLeftHoof.render(par7);
      this.backRightLeg.render(par7);
      this.backRightShin.render(par7);
      this.backRightHoof.render(par7);
      this.frontLeftLeg.render(par7);
      this.frontLeftShin.render(par7);
      this.frontLeftHoof.render(par7);
      this.frontRightLeg.render(par7);
      this.frontRightShin.render(par7);
      this.frontRightHoof.render(par7);
      if (!var11) {
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glScalef(var15, var15, var15);
         GL11.glTranslatef(0.0F, 1.6200001F * 0.8333333F * (1.0F - var15), 0.0F);
      }

      this.body.render(par7);
      this.tailBase.render(par7);
      this.tailMiddle.render(par7);
      this.tailTip.render(par7);
      this.neck.render(par7);
      this.mane.render(par7);
      if (!var11) {
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         float var17 = 1.0416666F * 0.48000002F + var15 * var15 * 1.0F * 0.5F;
         GL11.glScalef(var17, var17, var17);
         if (var10 <= 0.0F) {
            GL11.glTranslatef(0.0F, 1.1866666F * 1.1376405F * (1.0F - var15), 0.0F);
         } else {
            GL11.glTranslatef(
               0.0F,
               3.137931F * 0.28681317F * (1.0F - var15) * var10 + 0.37968752F * 3.5555556F * (1.0F - var15) * (1.0F - var10),
               0.028571429F * 5.25F * (1.0F - var15) * var10
            );
         }
      }

      if (var14) {
         this.muleLeftEar.render(par7);
         this.muleRightEar.render(par7);
      } else {
         this.horseLeftEar.render(par7);
         this.horseRightEar.render(par7);
      }

      this.head.render(par7);
      if (!var11) {
         GL11.glPopMatrix();
      }

      if (var13) {
         this.muleLeftChest.render(par7);
         this.muleRightChest.render(par7);
      }
   }

   private void setBoxRotation(ModelRenderer par1, float par2, float par3, float par4) {
      par1.rotateAngleX = par2;
      par1.rotateAngleY = par3;
      par1.rotateAngleZ = par4;
   }

   private float updateHorseRotation(float par1, float par2, float par3) {
      float var4 = par2 - par1;

      while (var4 < (float)-180) {
         var4 += (float)360;
      }

      while (var4 >= (float)180) {
         var4 -= (float)360;
      }

      return par1 + par3 * var4;
   }

   @Override
   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
      super.setLivingAnimations(par1, par2, par3, par4);
      float var5 = this.updateHorseRotation(par1.prevRenderYawOffset, par1.renderYawOffset, par4);
      float var6 = this.updateHorseRotation(par1.prevRotationYawHead, par1.rotationYawHead, par4);
      float var7 = par1.prevRotationPitch + (par1.rotationPitch - par1.prevRotationPitch) * par4;
      float var8 = var6 - var5;
      float var9 = var7 / (3.2740443F * 17.5F);
      if (var8 > (float)20) {
         var8 = (float)20;
      }

      if (var8 < (float)-20) {
         var8 = (float)-20;
      }

      if (par3 > 0.45333335F * 0.44117647F) {
         var9 += MathHelper.cos(par2 * 1.7567568F * 0.2276923F) * 0.19615385F * 0.7647059F * par3;
      }

      EntityHorse var10 = (EntityHorse)par1;
      float var11 = var10.getGrassEatingAmount(par4);
      float var12 = var10.getRearingAmount(par4);
      float var13 = 1.0F - var12;
      float var14 = var10.func_110201_q(par4);
      boolean var15 = var10.field_110278_bp != 0;
      boolean var16 = var10.isHorseSaddled();
      boolean var17 = var10.riddenByEntity != null;
      float var18 = (float)par1.ticksExisted + par4;
      float var19 = MathHelper.cos(par2 * 0.679524F * 0.98039216F + (float) Math.PI * 1.0F);
      float var20 = var19 * 1.1172414F * 0.7160494F * par3;
      this.head.rotationPointY = (float)4;
      this.head.rotationPointZ = (float)-10;
      this.tailBase.rotationPointY = (float)3;
      this.tailMiddle.rotationPointZ = (float)14;
      this.muleRightChest.rotationPointY = (float)3;
      this.muleRightChest.rotationPointZ = (float)10;
      this.body.rotateAngleX = 0.0F;
      this.head.rotateAngleX = 0.81732494F * 0.640625F + var9;
      this.head.rotateAngleY = var8 / (8.185111F * 7.0F);
      this.head.rotateAngleX = var12 * (0.24508879F * 1.0681819F + var9)
         + var11 * 0.625F * 3.490656F
         + (1.0F - Math.max(var12, var11)) * this.head.rotateAngleX;
      this.head.rotateAngleY = var12 * (var8 / (2.3333333F * 24.555334F)) + (1.0F - Math.max(var12, var11)) * this.head.rotateAngleY;
      this.head.rotationPointY = var12 * (float)-6 + var11 * (float)11 + (1.0F - Math.max(var12, var11)) * this.head.rotationPointY;
      this.head.rotationPointZ = var12 * (float)-1 + var11 * (float)-10 + (1.0F - Math.max(var12, var11)) * this.head.rotationPointZ;
      this.tailBase.rotationPointY = var12 * (float)9 + var13 * this.tailBase.rotationPointY;
      this.tailMiddle.rotationPointZ = var12 * (float)18 + var13 * this.tailMiddle.rotationPointZ;
      this.muleRightChest.rotationPointY = var12 * 0.90163934F * 6.1F + var13 * this.muleRightChest.rotationPointY;
      this.muleRightChest.rotationPointZ = var12 * (float)15 + var13 * this.muleRightChest.rotationPointZ;
      this.body.rotateAngleX = var12 * (float) (-Math.PI * 7.0 / 12.0) * 0.42857143F + var13 * this.body.rotateAngleX;
      this.horseLeftEar.rotationPointY = this.head.rotationPointY;
      this.horseRightEar.rotationPointY = this.head.rotationPointY;
      this.muleLeftEar.rotationPointY = this.head.rotationPointY;
      this.muleRightEar.rotationPointY = this.head.rotationPointY;
      this.neck.rotationPointY = this.head.rotationPointY;
      this.mouthTop.rotationPointY = 1.7058823F * 0.011724138F;
      this.mouthBottom.rotationPointY = 0.0F;
      this.mane.rotationPointY = this.head.rotationPointY;
      this.horseLeftEar.rotationPointZ = this.head.rotationPointZ;
      this.horseRightEar.rotationPointZ = this.head.rotationPointZ;
      this.muleLeftEar.rotationPointZ = this.head.rotationPointZ;
      this.muleRightEar.rotationPointZ = this.head.rotationPointZ;
      this.neck.rotationPointZ = this.head.rotationPointZ;
      this.mouthTop.rotationPointZ = 0.0022222223F * 9.0F - var14 * 1.0F;
      this.mouthBottom.rotationPointZ = 0.0F + var14 * 1.0F;
      this.mane.rotationPointZ = this.head.rotationPointZ;
      this.horseLeftEar.rotateAngleX = this.head.rotateAngleX;
      this.horseRightEar.rotateAngleX = this.head.rotateAngleX;
      this.muleLeftEar.rotateAngleX = this.head.rotateAngleX;
      this.muleRightEar.rotateAngleX = this.head.rotateAngleX;
      this.neck.rotateAngleX = this.head.rotateAngleX;
      this.mouthTop.rotateAngleX = 0.0F - 0.2144137F * 0.43956044F * var14;
      this.mouthBottom.rotateAngleX = 0.0F + 0.16268963F * 0.9655172F * var14;
      this.mane.rotateAngleX = this.head.rotateAngleX;
      this.horseLeftEar.rotateAngleY = this.head.rotateAngleY;
      this.horseRightEar.rotateAngleY = this.head.rotateAngleY;
      this.muleLeftEar.rotateAngleY = this.head.rotateAngleY;
      this.muleRightEar.rotateAngleY = this.head.rotateAngleY;
      this.neck.rotateAngleY = this.head.rotateAngleY;
      this.mouthTop.rotateAngleY = 0.0F;
      this.mouthBottom.rotateAngleY = 0.0F;
      this.mane.rotateAngleY = this.head.rotateAngleY;
      this.muleLeftChest.rotateAngleX = var20 / (float)5;
      this.muleRightChest.rotateAngleX = -var20 / (float)5;
      float var21 = 0.874648F * 1.7959183F;
      float var22 = 0.7096774F * 6.640185F;
      float var23 = -0.47181427F * 2.2195122F;
      float var24 = 0.16916268F * 1.5476191F * var12;
      float var25 = MathHelper.cos(var18 * 0.78260875F * 0.76666665F + (float) (Math.PI * 4.0 / 7.0) * 1.75F);
      this.frontLeftLeg.rotationPointY = (float)-2 * var12 + (float)9 * var13;
      this.frontLeftLeg.rotationPointZ = (float)-2 * var12 + (float)-8 * var13;
      this.frontRightLeg.rotationPointY = this.frontLeftLeg.rotationPointY;
      this.frontRightLeg.rotationPointZ = this.frontLeftLeg.rotationPointZ;
      this.backLeftShin.rotationPointY = this.backLeftLeg.rotationPointY
         + MathHelper.sin(15.511614F * 0.101265825F + var24 + var13 * -var19 * 0.1919192F * 2.6052632F * par3) * (float)7;
      this.backLeftShin.rotationPointZ = this.backLeftLeg.rotationPointZ
         + MathHelper.cos(3.8949337F * 1.2098765F + var24 + var13 * -var19 * 0.5857143F * 0.85365856F * par3) * (float)7;
      this.backRightShin.rotationPointY = this.backRightLeg.rotationPointY
         + MathHelper.sin(0.7586207F * 2.0705953F + var24 + var13 * var19 * 1.3333334F * 0.375F * par3) * (float)7;
      this.backRightShin.rotationPointZ = this.backRightLeg.rotationPointZ
         + MathHelper.cos(10.733775F * 0.4390244F + var24 + var13 * var19 * 0.7209302F * 0.6935484F * par3) * (float)7;
      float var26 = (0.64102566F * -1.6336281F + var25) * var12 + var20 * var13;
      float var27 = (8.454545F * -0.12386209F + -var25) * var12 + -var20 * var13;
      this.frontLeftShin.rotationPointY = this.frontLeftLeg.rotationPointY + MathHelper.sin(1.155869F * 1.3589743F + var26) * (float)7;
      this.frontLeftShin.rotationPointZ = this.frontLeftLeg.rotationPointZ + MathHelper.cos(2.561081F * 1.84F + var26) * (float)7;
      this.frontRightShin.rotationPointY = this.frontRightLeg.rotationPointY + MathHelper.sin(1.65F * 0.9519978F + var27) * (float)7;
      this.frontRightShin.rotationPointZ = this.frontRightLeg.rotationPointZ + MathHelper.cos((float) (Math.PI * 9.0 / 8.0) * 1.3333334F + var27) * (float)7;
      this.backLeftLeg.rotateAngleX = var24 + -var19 * 0.32323232F * 1.546875F * par3 * var13;
      this.backLeftShin.rotateAngleX = 2.9047618F * -0.030042553F * var12
         + (-var19 * 0.22413793F * 2.2307692F * par3 - Math.max(0.0F, var19 * 0.33333334F * 1.5F * par3)) * var13;
      this.backLeftHoof.rotateAngleX = this.backLeftShin.rotateAngleX;
      this.backRightLeg.rotateAngleX = var24 + var19 * 0.14754099F * 3.3888888F * par3 * var13;
      this.backRightShin.rotateAngleX = 0.73333335F * -0.11899971F * var12
         + (var19 * 0.98717946F * 0.5064935F * par3 - Math.max(0.0F, -var19 * 3.347826F * 0.14935066F * par3)) * var13;
      this.backRightHoof.rotateAngleX = this.backRightShin.rotateAngleX;
      this.frontLeftLeg.rotateAngleX = var26;
      this.frontLeftShin.rotateAngleX = (
               this.frontLeftLeg.rotateAngleX + 1.0634921F * 2.954035F * Math.max(0.0F, 0.26545456F * 0.75342464F + var25 * 0.23636363F * 0.84615386F)
            )
            * var12
         + (var20 + Math.max(0.0F, var19 * 1.5769231F * 0.31707317F * par3)) * var13;
      this.frontLeftHoof.rotateAngleX = this.frontLeftShin.rotateAngleX;
      this.frontRightLeg.rotateAngleX = var27;
      this.frontRightShin.rotateAngleX = (
               this.frontRightLeg.rotateAngleX + 2.1317952F * 1.4736842F * Math.max(0.0F, 0.023255814F * 8.6F - var25 * 1.2727273F * 0.15714286F)
            )
            * var12
         + (-var20 + Math.max(0.0F, -var19 * 0.5810811F * 0.8604651F * par3)) * var13;
      this.frontRightHoof.rotateAngleX = this.frontRightShin.rotateAngleX;
      this.backLeftHoof.rotationPointY = this.backLeftShin.rotationPointY;
      this.backLeftHoof.rotationPointZ = this.backLeftShin.rotationPointZ;
      this.backRightHoof.rotationPointY = this.backRightShin.rotationPointY;
      this.backRightHoof.rotationPointZ = this.backRightShin.rotationPointZ;
      this.frontLeftHoof.rotationPointY = this.frontLeftShin.rotationPointY;
      this.frontLeftHoof.rotationPointZ = this.frontLeftShin.rotationPointZ;
      this.frontRightHoof.rotationPointY = this.frontRightShin.rotationPointY;
      this.frontRightHoof.rotationPointZ = this.frontRightShin.rotationPointZ;
      if (var16) {
         this.horseSaddleBottom.rotationPointY = var12 * 3.8181818F * 0.13095239F + var13 * 2.0F;
         this.horseSaddleBottom.rotationPointZ = var12 * (float)11 + var13 * 2.0F;
         this.horseSaddleFront.rotationPointY = this.horseSaddleBottom.rotationPointY;
         this.horseSaddleBack.rotationPointY = this.horseSaddleBottom.rotationPointY;
         this.horseLeftSaddleRope.rotationPointY = this.horseSaddleBottom.rotationPointY;
         this.horseRightSaddleRope.rotationPointY = this.horseSaddleBottom.rotationPointY;
         this.horseLeftSaddleMetal.rotationPointY = this.horseSaddleBottom.rotationPointY;
         this.horseRightSaddleMetal.rotationPointY = this.horseSaddleBottom.rotationPointY;
         this.muleLeftChest.rotationPointY = this.muleRightChest.rotationPointY;
         this.horseSaddleFront.rotationPointZ = this.horseSaddleBottom.rotationPointZ;
         this.horseSaddleBack.rotationPointZ = this.horseSaddleBottom.rotationPointZ;
         this.horseLeftSaddleRope.rotationPointZ = this.horseSaddleBottom.rotationPointZ;
         this.horseRightSaddleRope.rotationPointZ = this.horseSaddleBottom.rotationPointZ;
         this.horseLeftSaddleMetal.rotationPointZ = this.horseSaddleBottom.rotationPointZ;
         this.horseRightSaddleMetal.rotationPointZ = this.horseSaddleBottom.rotationPointZ;
         this.muleLeftChest.rotationPointZ = this.muleRightChest.rotationPointZ;
         this.horseSaddleBottom.rotateAngleX = this.body.rotateAngleX;
         this.horseSaddleFront.rotateAngleX = this.body.rotateAngleX;
         this.horseSaddleBack.rotateAngleX = this.body.rotateAngleX;
         this.horseLeftRein.rotationPointY = this.head.rotationPointY;
         this.horseRightRein.rotationPointY = this.head.rotationPointY;
         this.horseFaceRopes.rotationPointY = this.head.rotationPointY;
         this.horseLeftFaceMetal.rotationPointY = this.head.rotationPointY;
         this.horseRightFaceMetal.rotationPointY = this.head.rotationPointY;
         this.horseLeftRein.rotationPointZ = this.head.rotationPointZ;
         this.horseRightRein.rotationPointZ = this.head.rotationPointZ;
         this.horseFaceRopes.rotationPointZ = this.head.rotationPointZ;
         this.horseLeftFaceMetal.rotationPointZ = this.head.rotationPointZ;
         this.horseRightFaceMetal.rotationPointZ = this.head.rotationPointZ;
         this.horseLeftRein.rotateAngleX = var9;
         this.horseRightRein.rotateAngleX = var9;
         this.horseFaceRopes.rotateAngleX = this.head.rotateAngleX;
         this.horseLeftFaceMetal.rotateAngleX = this.head.rotateAngleX;
         this.horseRightFaceMetal.rotateAngleX = this.head.rotateAngleX;
         this.horseFaceRopes.rotateAngleY = this.head.rotateAngleY;
         this.horseLeftFaceMetal.rotateAngleY = this.head.rotateAngleY;
         this.horseLeftRein.rotateAngleY = this.head.rotateAngleY;
         this.horseRightFaceMetal.rotateAngleY = this.head.rotateAngleY;
         this.horseRightRein.rotateAngleY = this.head.rotateAngleY;
         if (var17) {
            this.horseLeftSaddleRope.rotateAngleX = -1.1796019F * 0.8877551F;
            this.horseLeftSaddleMetal.rotateAngleX = -2.5353205F * 0.41304347F;
            this.horseRightSaddleRope.rotateAngleX = -2.7816186F * 0.3764706F;
            this.horseRightSaddleMetal.rotateAngleX = -1.1253467F * 0.9305556F;
            this.horseLeftSaddleRope.rotateAngleZ = 0.0F;
            this.horseLeftSaddleMetal.rotateAngleZ = 0.0F;
            this.horseRightSaddleRope.rotateAngleZ = 0.0F;
            this.horseRightSaddleMetal.rotateAngleZ = 0.0F;
         } else {
            this.horseLeftSaddleRope.rotateAngleX = var20 / (float)3;
            this.horseLeftSaddleMetal.rotateAngleX = var20 / (float)3;
            this.horseRightSaddleRope.rotateAngleX = var20 / (float)3;
            this.horseRightSaddleMetal.rotateAngleX = var20 / (float)3;
            this.horseLeftSaddleRope.rotateAngleZ = var20 / (float)5;
            this.horseLeftSaddleMetal.rotateAngleZ = var20 / (float)5;
            this.horseRightSaddleRope.rotateAngleZ = -var20 / (float)5;
            this.horseRightSaddleMetal.rotateAngleZ = -var20 / (float)5;
         }
      }

      var21 = -1.7551159F * 0.7457627F + par3 * 1.2777778F * 1.173913F;
      if (var21 > 0.0F) {
         var21 = 0.0F;
      }

      if (var15) {
         this.tailBase.rotateAngleY = MathHelper.cos(var18 * 5.4F * 0.12962963F);
         var21 = 0.0F;
      } else {
         this.tailBase.rotateAngleY = 0.0F;
      }

      this.tailMiddle.rotateAngleY = this.tailBase.rotateAngleY;
      this.tailTip.rotateAngleY = this.tailBase.rotateAngleY;
      this.tailMiddle.rotationPointY = this.tailBase.rotationPointY;
      this.tailTip.rotationPointY = this.tailBase.rotationPointY;
      this.tailMiddle.rotationPointZ = this.tailBase.rotationPointZ;
      this.tailTip.rotationPointZ = this.tailBase.rotationPointZ;
      this.tailBase.rotateAngleX = var21;
      this.tailMiddle.rotateAngleX = var21;
      this.tailTip.rotateAngleX = -0.28798F * 0.90909094F + var21;
   }
}
