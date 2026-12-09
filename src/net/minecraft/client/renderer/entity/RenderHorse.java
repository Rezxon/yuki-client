package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderHorse extends RenderLiving {
   private static final Map field_110852_a = Maps.newHashMap();
   private static final ResourceLocation whiteHorseTextures = new ResourceLocation("textures/entity/horse/horse_white.png");
   private static final ResourceLocation muleTextures = new ResourceLocation("textures/entity/horse/mule.png");
   private static final ResourceLocation donkeyTextures = new ResourceLocation("textures/entity/horse/donkey.png");
   private static final ResourceLocation zombieHorseTextures = new ResourceLocation("textures/entity/horse/horse_zombie.png");
   private static final ResourceLocation skeletonHorseTextures = new ResourceLocation("textures/entity/horse/horse_skeleton.png");

   public RenderHorse(ModelBase par1, float par2) {
      super(par1, par2);
   }

   public void preRenderCallback(EntityHorse par1, float par2) {
      float var3 = 1.0F;
      int var4 = par1.getHorseType();
      if (var4 == 1) {
         var3 *= 0.8817567F * 0.9866667F;
      } else if (var4 == 2) {
         var3 *= 0.99215686F * 0.92727274F;
      }

      GL11.glScalef(var3, var3, var3);
      super.preRenderCallback(par1, par2);
   }

   public void renderModel(EntityHorse par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      if (par1.isInvisible()) {
         this.mainModel.setRotationAngles(par2, par3, par4, par5, par6, par7, par1);
      } else {
         this.bindEntityTexture(par1);
         this.mainModel.render(par1, par2, par3, par4, par5, par6, par7);
      }
   }

   public ResourceLocation getEntityTexture(EntityHorse par1) {
      if (!par1.func_110239_cn()) {
         switch (par1.getHorseType()) {
            case 0:
            default:
               return whiteHorseTextures;
            case 1:
               return donkeyTextures;
            case 2:
               return muleTextures;
            case 3:
               return zombieHorseTextures;
            case 4:
               return skeletonHorseTextures;
         }
      } else {
         return this.func_110848_b(par1);
      }
   }

   private ResourceLocation func_110848_b(EntityHorse par1) {
      String var2 = par1.getHorseTexture();
      ResourceLocation var3 = (ResourceLocation)field_110852_a.get(var2);
      if (var3 == null) {
         var3 = new ResourceLocation(var2);
         Minecraft.getMinecraft().getTextureManager().loadTexture(var3, new LayeredTexture(par1.getVariantTexturePaths()));
         field_110852_a.put(var2, var3);
      }

      return var3;
   }

   @Override
   public void preRenderCallback(EntityLivingBase par1, float par2) {
      this.preRenderCallback((EntityHorse)par1, par2);
   }

   @Override
   public void renderModel(EntityLivingBase par1, float par2, float par3, float par4, float par5, float par6, float par7) {
      this.renderModel((EntityHorse)par1, par2, par3, par4, par5, par6, par7);
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityHorse)par1);
   }
}
