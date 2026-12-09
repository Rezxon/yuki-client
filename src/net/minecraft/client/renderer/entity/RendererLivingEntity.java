package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.EnchantGlintModule;
import com.cheatbreaker.client.custom.HitColorModule;
import com.cheatbreaker.client.custom.HudCache;
import com.cheatbreaker.client.custom.NameSpoofModule;
import com.cheatbreaker.client.custom.NametagModule;
import com.cheatbreaker.client.util.ClientRef;
import java.awt.Color;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public abstract class RendererLivingEntity extends Render {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation RES_ITEM_GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
   public ModelBase mainModel;
   public ModelBase renderPassModel;
   private Pattern STRIP_COLOR_PATTERN = Pattern.compile("(?i)" + String.valueOf('§') + "[0-689A-E]");

   public RendererLivingEntity(ModelBase par1, float par2) {
      this.mainModel = par1;
      this.shadowSize = par2;
   }

   public void setRenderPassModel(ModelBase par1) {
      this.renderPassModel = par1;
   }

   private float interpolateRotation(float par1, float par2, float par3) {
      float var4 = par2 - par1;

      while (var4 < -180.0F) {
         var4 += 360.0F;
      }

      while (var4 >= 180.0F) {
         var4 -= 360.0F;
      }

      return par1 + par3 * var4;
   }

   public void doRender(EntityLivingBase par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      GL11.glDisable(2884);
      this.mainModel.swingProgress = this.getSwingProgress(par1, par6);
      if (this.renderPassModel != null) {
         this.renderPassModel.swingProgress = this.mainModel.swingProgress;
      }

      this.mainModel.isRiding = par1.isRiding();
      if (this.renderPassModel != null) {
         this.renderPassModel.isRiding = this.mainModel.isRiding;
      }

      this.mainModel.isChild = par1.l_();
      if (this.renderPassModel != null) {
         this.renderPassModel.isChild = this.mainModel.isChild;
      }

      try {
         float var16 = this.interpolateRotation(par1.prevRenderYawOffset, par1.renderYawOffset, par6);
         float var17 = this.interpolateRotation(par1.prevRotationYawHead, par1.rotationYawHead, par6);
         if (par1.isRiding() && par1.ridingEntity instanceof EntityLivingBase) {
            EntityLivingBase var18 = (EntityLivingBase)par1.ridingEntity;
            var16 = this.interpolateRotation(var18.prevRenderYawOffset, var18.renderYawOffset, par6);
            float var15 = MathHelper.wrapAngleTo180_float(var17 - var16);
            if (var15 < -85.0F) {
               var15 = -85.0F;
            }

            if (var15 >= 85.0F) {
               var15 = 85.0F;
            }

            var16 = var17 - var15;
            if (var15 * var15 > 2500.0F) {
               var16 += var15 * 0.2F;
            }
         }

         float var39 = par1.prevRotationPitch + (par1.rotationPitch - par1.prevRotationPitch) * par6;
         this.renderLivingAt(par1, par2, par3, par4);
         float var37 = this.handleRotationFloat(par1, par6);
         this.rotateCorpse(par1, var37, var16, par6);
         float var19 = 0.0625F;
         GL11.glEnable(32826);
         GL11.glScalef(-1.0F, -1.0F, 1.0F);
         this.preRenderCallback(par1, par6);
         GL11.glTranslatef(0.0F, -24.0F * var19 - 0.0078125F, 0.0F);
         float var20 = par1.prevLimbSwingAmount + (par1.limbSwingAmount - par1.prevLimbSwingAmount) * par6;
         float var21 = par1.limbSwing - par1.limbSwingAmount * (1.0F - par6);
         if (par1.l_()) {
            var21 *= 3.0F;
         }

         if (var20 > 1.0F) {
            var20 = 1.0F;
         }

         GL11.glEnable(3008);
         this.mainModel.setLivingAnimations(par1, var21, var20, par6);
         this.renderModel(par1, var21, var20, var37, var17 - var16, var39, var19);

         for (int var22 = 0; var22 < 4; var22++) {
            int var14 = this.shouldRenderPass(par1, var22, par6);
            if (var14 > 0) {
               if (this.renderPassModel instanceof ModelBiped) {
                  ((ModelBiped)this.renderPassModel).aimedBow = true;
               }

               this.renderPassModel.setLivingAnimations(par1, var21, var20, par6);
               this.renderPassModel.render(par1, var21, var20, var37, var17 - var16, var39, var19);
               if ((var14 & 240) == 16) {
                  this.func_82408_c(par1, var22, par6);
                  this.renderPassModel.render(par1, var21, var20, var37, var17 - var16, var39, var19);
               }

               EnchantGlintModule var23 = ClientRef.cb.getModuleManager().enchantGlintModule;
               if ((var14 & 15) == 15 && var23.isIsEditable() && (Boolean)var23.armorGlint.getValue()) {
                  float var13 = (float)par1.ticksExisted + par6;
                  this.bindTexture(RES_ITEM_GLINT);
                  GL11.glEnable(3042);
                  float var12 = 0.5F;
                  GL11.glColor4f(var12, var12, var12, 1.0F);
                  GL11.glDepthFunc(514);
                  GL11.glDepthMask(false);

                  for (int var11 = 0; var11 < 2; var11++) {
                     GL11.glDisable(2896);
                     int var24 = var23.armorGlintColor.getColorValue();
                     float var25 = (float)(var24 >> 24 & 0xFF) / 255.0F;
                     float var26 = (float)(var24 >> 16 & 0xFF) / 255.0F;
                     float var27 = (float)(var24 >> 8 & 0xFF) / 255.0F;
                     float var28 = (float)(var24 & 0xFF) / 255.0F;
                     float var10 = var25 * 0.76F;
                     GL11.glColor4f(var26 * var10, var27 * var10, var28 * var10, 1.0F);
                     HudCache.glBlendFunc(768, 1);
                     GL11.glMatrixMode(5890);
                     GL11.glLoadIdentity();
                     float var29 = var13 * (0.001F + (float)var11 * 0.003F) * 20.0F;
                     float var30 = 0.33333334F;
                     GL11.glScalef(var30, var30, var30);
                     GL11.glRotatef(30.0F - (float)var11 * 60.0F, 0.0F, 0.0F, 1.0F);
                     GL11.glTranslatef(0.0F, var29, 0.0F);
                     GL11.glMatrixMode(5888);
                     this.renderPassModel.render(par1, var21, var20, var37, var17 - var16, var39, var19);
                  }

                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                  GL11.glMatrixMode(5890);
                  GL11.glDepthMask(true);
                  GL11.glLoadIdentity();
                  GL11.glMatrixMode(5888);
                  GL11.glEnable(2896);
                  GL11.glDisable(3042);
                  GL11.glDepthFunc(515);
               }

               GL11.glDisable(3042);
               GL11.glEnable(3008);
            }
         }

         GL11.glDepthMask(true);
         HitColorModule var40 = ClientRef.cb.getModuleManager().hitColor;
         this.renderEquippedItems(par1, par6);
         float var41;
         if (!(Boolean)var40.affectedBrightness.getValue() && var40.isIsEditable()) {
            var41 = 1.0F;
         } else {
            var41 = par1.getBrightness(par6);
         }

         int var36 = this.getColorMultiplier(par1, var41, par6);
         OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
         GL11.glDisable(3553);
         OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
         if ((var36 >> 24 & 0xFF) > 0 || par1.hurtTime > 0 || par1.deathTime > 0) {
            GL11.glDisable(3553);
            GL11.glDisable(3008);
            GL11.glEnable(3042);
            HudCache.glBlendFunc(770, 771);
            GL11.glDepthFunc(514);
            int var42 = var40.hitColor.getColorValue();
            float var43 = (float)(var42 >> 24 & 0xFF) / 255.0F;
            if (!var40.fade.getValue().equals("None")) {
               float var44 = 1.0F - (float)par1.hurtTime / 10.0F;
               if (var40.fade.getValue().equals("Linear In/Out")) {
                  var44 = var44 < 0.5F ? var44 / 0.5F : (1.0F - var44) / 0.5F;
               } else if (var40.fade.getValue().equals("Linear Out")) {
                  var44 = 1.0F - var44;
               }

               var43 *= var44;
            }

            float var45 = (float)(var42 >> 16 & 0xFF) / 255.0F;
            float var46 = (float)(var42 >> 8 & 0xFF) / 255.0F;
            float var47 = (float)(var42 & 0xFF) / 255.0F;
            if (par1.hurtTime > 0 || par1.deathTime > 0) {
               if (var40.isIsEditable()) {
                  GL11.glColor4f(var41 * var45, var41 * var46, var41 * var47, var43);
               } else {
                  GL11.glColor4f(var41, 0.0F, 0.0F, 0.4F);
               }

               this.mainModel.render(par1, var21, var20, var37, var17 - var16, var39, var19);
               if ((Boolean)var40.affectArmor.getValue() || !var40.isIsEditable()) {
                  for (int var33 = 0; var33 < 4; var33++) {
                     if (this.inheritRenderPass(par1, var33, par6) >= 0) {
                        if (var40.isIsEditable()) {
                           GL11.glColor4f(var41 * var45, var41 * var46, var41 * var47, var43);
                        } else {
                           GL11.glColor4f(var41, 0.0F, 0.0F, 0.4F);
                        }

                        this.renderPassModel.render(par1, var21, var20, var37, var17 - var16, var39, var19);
                     }
                  }
               }
            }

            if ((var36 >> 24 & 0xFF) > 0) {
               float var35 = (float)(var36 >> 16 & 0xFF) / 255.0F;
               float var34 = (float)(var36 >> 8 & 0xFF) / 255.0F;
               float var48 = (float)(var36 & 0xFF) / 255.0F;
               float var32 = (float)(var36 >> 24 & 0xFF) / 255.0F;
               GL11.glColor4f(var35, var34, var48, var32);
               this.mainModel.render(par1, var21, var20, var37, var17 - var16, var39, var19);

               for (int var49 = 0; var49 < 4; var49++) {
                  if (this.inheritRenderPass(par1, var49, par6) >= 0) {
                     GL11.glColor4f(var35, var34, var48, var32);
                     this.renderPassModel.render(par1, var21, var20, var37, var17 - var16, var39, var19);
                  }
               }
            }

            GL11.glDepthFunc(515);
            GL11.glDisable(3042);
            GL11.glEnable(3008);
            GL11.glEnable(3553);
         }

         GL11.glDisable(32826);
      } catch (Exception var31) {
         logger.error("Couldn't render entity", var31);
      }

      OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GL11.glEnable(3553);
      OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
      this.passSpecialRender(par1, par2, par3, par4);
   }

   public void renderModel(EntityLivingBase par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.bindEntityTexture(par1);
      if (!par1.isInvisible()) {
         this.mainModel.render(par1, par2, par3, par4, par5, par6, par7);
      } else if (!par1.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer)) {
         GL11.glPushMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.15F);
         GL11.glDepthMask(false);
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 771);
         GL11.glAlphaFunc(516, 0.003921569F);
         this.mainModel.render(par1, par2, par3, par4, par5, par6, par7);
         GL11.glDisable(3042);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glPopMatrix();
         GL11.glDepthMask(true);
      } else {
         this.mainModel.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      }
   }

   public void renderLivingAt(EntityLivingBase par1, double par2, double par3, double par4) {
      GL11.glTranslatef((float)par2, (float)par3, (float)par4);
   }

   public void rotateCorpse(EntityLivingBase par1, float par2, float par3, float par4) {
      GL11.glRotatef(180.0F - par3, 0.0F, 1.0F, 0.0F);
      if (par1.deathTime > 0) {
         float var5 = ((float)par1.deathTime + par4 - 1.0F) / 20.0F * 1.6F;
         if ((var5 = MathHelper.sqrt_float(var5)) > 1.0F) {
            var5 = 1.0F;
         }

         GL11.glRotatef(var5 * this.getDeathMaxRotation(par1), 0.0F, 0.0F, 1.0F);
      } else {
         String var7 = EnumChatFormatting.getTextWithoutFormattingCodes(par1.getCommandSenderName());
         if ((var7.equals("Dinnerbone") || var7.equals("Grumm")) && (!(par1 instanceof EntityPlayer) || !((EntityPlayer)par1).getHideCape())) {
            GL11.glTranslatef(0.0F, par1.height + 0.1F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         }
      }
   }

   public float getSwingProgress(EntityLivingBase iIIlIlllIlIllIIlIIIIIIllI, float f) {
      return iIIlIlllIlIllIIlIIIIIIllI.getSwingProgress(f);
   }

   public float handleRotationFloat(EntityLivingBase par1, float par2) {
      return (float)par1.ticksExisted + par2;
   }

   public void renderEquippedItems(EntityLivingBase iIIlIlllIlIllIIlIIIIIIllI, float f) {
   }

   public void renderArrowsStuckInEntity(EntityLivingBase par1, float par2) {
      int var3 = par1.getArrowCountInEntity();
      if (var3 > 0) {
         EntityArrow var4 = new EntityArrow(par1.worldObj, par1.posX, par1.posY, par1.posZ);
         Random var5 = new Random((long)par1.getEntityId());
         RenderHelper.disableStandardItemLighting();

         for (int var6 = 0; var6 < var3; var6++) {
            GL11.glPushMatrix();
            ModelRenderer var7 = this.mainModel.getRandomModelBox(var5);
            ModelBox var8 = (ModelBox)var7.cubeList.get(var5.nextInt(var7.cubeList.size()));
            var7.postRender(0.0625F);
            float var9 = var5.nextFloat();
            float var10 = var5.nextFloat();
            float var11 = var5.nextFloat();
            float var12 = (var8.posX1 + (var8.posX2 - var8.posX1) * var9) / 16.0F;
            float var13 = (var8.posY1 + (var8.posY2 - var8.posY1) * var10) / 16.0F;
            float var14 = (var8.posZ1 + (var8.posZ2 - var8.posZ1) * var11) / 16.0F;
            GL11.glTranslatef(var12, var13, var14);
            var9 = var9 * 2.0F - 1.0F;
            var10 = var10 * 2.0F - 1.0F;
            var11 = var11 * 2.0F - 1.0F;
            float var24;
            float var28;
            float var15 = MathHelper.sqrt_float((var24 = var9 * -1.0F) * var24 + (var28 = var11 * -1.0F) * var28);
            var4.prevRotationYaw = var4.rotationYaw = (float)(Math.atan2((double)var24, (double)var28) * 180.0 / Math.PI);
            float var26;
            var4.prevRotationPitch = var4.rotationPitch = (float)(Math.atan2((double)(var26 = var10 * -1.0F), (double)var15) * 180.0 / Math.PI);
            double var16 = 0.0;
            double var18 = 0.0;
            double var20 = 0.0;
            float var22 = 0.0F;
            this.renderManager.renderEntityWithPosYaw(var4, var16, var18, var20, var22, par2);
            GL11.glPopMatrix();
         }

         RenderHelper.enableStandardItemLighting();
      }
   }

   public int inheritRenderPass(EntityLivingBase par1, int par2, float par3) {
      return this.shouldRenderPass(par1, par2, par3);
   }

   public int shouldRenderPass(EntityLivingBase par1, int par2, float par3) {
      return -1;
   }

   public void func_82408_c(EntityLivingBase par1, int par2, float par3) {
   }

   public float getDeathMaxRotation(EntityLivingBase par1) {
      return 90.0F;
   }

   public int getColorMultiplier(EntityLivingBase par1, float par2, float par3) {
      return 0;
   }

   public void preRenderCallback(EntityLivingBase iIIlIlllIlIllIIlIIIIIIllI, float f) {
   }

   public void passSpecialRender(EntityLivingBase par1, double par2, double par3, double par4) {
      GL11.glAlphaFunc(516, 0.1F);
      if (this.canRenderName(par1) || (Boolean)NametagModule.thirdPersonNametag.getValue() && par1.equals(Minecraft.getMinecraft().thePlayer)) {
         float var9 = 1.6F;
         float var10 = 0.016666668F * var9;
         double var11 = par1.getDistanceSqToEntity(this.renderManager.livingPlayer);
         float var8 = par1.isSneaking() ? 32.0F : 64.0F;
         if (!Minecraft.getMinecraft().field_748 && var11 < (double)(var8 * var8)) {
            String var14 = NameSpoofModule.hasSpoof(par1.getCommandSenderName())
               ? NameSpoofModule.getDisplayName(par1.getCommandSenderName())
               : par1.getFormattedCommandSenderName().getFormattedText();
            if (par1.isSneaking()) {
               if (ClientRef.cb.getNetHandler().getNametagsMap().containsKey(par1.getUniqueID())) {
                  List var15 = ClientRef.cb.getNetHandler().getNametagsMap().get(par1.getUniqueID());
                  int var16 = 0;

                  for (String var18 : (Iterable<String>)(Iterable)var15) {
                     this.method_437(var10, var18, (float)(-var16), par1, par2, par3, par4);
                     var16++;
                  }
               } else {
                  this.method_437(var10, var14, 0.0F, par1, par2, par3, par4);
               }
            } else {
               this.renderOffsetLivingLabel(par1, par2, par3, par4, var14, var10, var11);
            }
         }
      }
   }

   private void method_437(float f, String string, float f2, EntityLivingBase iIIlIlllIlIllIIlIIIIIIllI, double d, double d2, double d3) {
      FontRenderer lIlIIIIlllIlIIllIIIlllIll2 = this.getFontRendererFromRenderManager();
      GL11.glPushMatrix();
      GL11.glTranslatef((float)d + 0.0F, (float)d2 + iIIlIlllIlIllIIlIIIIIIllI.height + 0.5F - f2 / 3.0F, (float)d3);
      GL11.glNormal3f(0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(-f, -f, f);
      GL11.glDisable(2896);
      GL11.glTranslatef(0.0F, 0.25F / f, 0.0F);
      GL11.glDepthMask(false);
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      Tessellator lIllIIlIIIIlIIllllIllllll2 = Tessellator.instance;
      GL11.glDisable(3553);
      float alpha = (float)(NametagModule.backgroundColor.getColorValue() >> 24 & 0xFF) / 255.0F;
      float red = (float)(NametagModule.backgroundColor.getColorValue() >> 16 & 0xFF) / 255.0F;
      float green = (float)(NametagModule.backgroundColor.getColorValue() >> 8 & 0xFF) / 255.0F;
      float blue = (float)(NametagModule.backgroundColor.getColorValue() & 0xFF) / 255.0F;
      int alphaT = NametagModule.textColor.getColorValue() >> 24 & 0xFF;
      int redT = NametagModule.textColor.getColorValue() >> 16 & 0xFF;
      int greenT = NametagModule.textColor.getColorValue() >> 8 & 0xFF;
      int blueT = NametagModule.textColor.getColorValue() & 0xFF;
      NametagModule nametagModule = ClientRef.cb.getModuleManager().nametagModule;
      boolean modEnabled = nametagModule.isIsEditable();
      int n = lIlIIIIlllIlIIllIIIlllIll2.getStringWidth(string) / 2;
      if ((Boolean)NametagModule.background.getValue() || !modEnabled) {
         lIllIIlIIIIlIIllllIllllll2.startDrawingQuads();
         if (modEnabled) {
            lIllIIlIIIIlIIllllIllllll2.setColorRGBA_F(red, green, blue, alpha);
         } else {
            lIllIIlIIIIlIIllllIllllll2.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.25F);
         }

         lIllIIlIIIIlIIllllIllllll2.addVertex((double)(-n - 1), -1.0, 0.0);
         lIllIIlIIIIlIIllllIllllll2.addVertex((double)(-n - 1), 8.0, 0.0);
         lIllIIlIIIIlIIllllIllllll2.addVertex((double)(n + 1), 8.0, 0.0);
         lIllIIlIIIIlIIllllIllllll2.addVertex((double)(n + 1), -1.0, 0.0);
         lIllIIlIIIIlIIllllIllllll2.draw();
      }

      GL11.glEnable(3553);
      GL11.glDepthMask(true);
      lIlIIIIlllIlIIllIIIlllIll2.drawString(
         (Boolean)NametagModule.customTextColor.getValue() && modEnabled ? this.stripColor(string) : string,
         (float)(-lIlIIIIlllIlIIllIIIlllIll2.getStringWidth(string) / 2),
         0.0F,
         (Boolean)NametagModule.customTextColor.getValue() && modEnabled ? new Color(redT, greenT, blueT, 32).getRGB() : 553648127,
         (Boolean)NametagModule.textShadow.getValue() && modEnabled
      );
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
   }

   private String stripColor(String input) {
      return input == null ? null : this.STRIP_COLOR_PATTERN.matcher(input).replaceAll("§r");
   }

   public boolean canRenderName(EntityLivingBase targetEntity) {
      if (com.cheatbreaker.client.custom.opt.OptHooks.cullNametag(targetEntity.getDistanceSqToEntity(this.renderManager.livingPlayer)) || com.cheatbreaker.client.custom.PerfTweaks.cullNametag(targetEntity.getDistanceSqToEntity(this.renderManager.livingPlayer))) return false;
      return (Minecraft.isGuiEnabled() || (Boolean)NametagModule.showNametagsInF1.getValue())
         && targetEntity != this.renderManager.livingPlayer
         && !targetEntity.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer)
         && targetEntity.riddenByEntity == null;
   }

   public void renderOffsetLivingLabel(EntityLivingBase iIIlIlllIlIllIIlIIIIIIllI, double d, double d2, double d3, String string, float f, double d4) {
      if (iIIlIlllIlIllIIlIIIIIIllI.isPlayerSleeping()) {
         this.renderLivingLabel(iIIlIlllIlIllIIlIIIIIIllI, string, d, d2 - 1.5, d3, 64);
      } else {
         this.renderLivingLabel(iIIlIlllIlIllIIlIIIIIIllI, string, d, d2, d3, 64);
      }
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityLivingBase)par1, par2, par3, par4, par5, par6);
   }
}
