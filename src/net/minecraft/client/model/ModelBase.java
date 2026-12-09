package net.minecraft.client.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public abstract class ModelBase {
   public float swingProgress;
   public boolean isRiding;
   public List boxList = new ArrayList();
   public boolean isChild = true;
   private Map modelTextureMap = new HashMap();
   public int textureWidth = 64;
   public int textureHeight = 32;

   public void render(Entity par1, float par2, float par3, float par4, float par5, float par6, float par7) {
   }

   public void setRotationAngles(float par1, float par2, float par3, float par4, float par5, float par6, Entity par7) {
   }

   public void setLivingAnimations(EntityLivingBase par1, float par2, float par3, float par4) {
   }

   public ModelRenderer getRandomModelBox(Random par1) {
      return (ModelRenderer)this.boxList.get(par1.nextInt(this.boxList.size()));
   }

   public void setTextureOffset(String par1, int par2, int par3) {
      this.modelTextureMap.put(par1, new TextureOffset(par2, par3));
   }

   public TextureOffset getTextureOffset(String par1) {
      return (TextureOffset)this.modelTextureMap.get(par1);
   }
}
