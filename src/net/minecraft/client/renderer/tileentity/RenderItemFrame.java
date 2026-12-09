package net.minecraft.client.renderer.tileentity;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureCompass;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

public class RenderItemFrame extends Render {
   private static final ResourceLocation mapBackgroundTextures = new ResourceLocation("textures/map/map_background.png");
   private final RenderBlocks field_147916_f = new RenderBlocks();
   private final Minecraft field_147917_g = Minecraft.getMinecraft();
   private IIcon field_94147_f;

   @Override
   public void updateIcons(IIconRegister par1) {
      this.field_94147_f = par1.registerIcon("itemframe_background");
   }

   public void doRender(EntityItemFrame par1, double par2, double par3, double par4, float par5, float par6) {
      GL11.glPushMatrix();
      double var10 = par1.posX - par2 - 12.50000027939678 * 0.04F;
      double var12 = par1.posY - par3 - 0.7580645379923391 * 0.65957445F;
      double var14 = par1.posZ - par4 - 3.812500213040051 * 0.13114753F;
      int var16 = par1.field_146063_b + Direction.offsetX[par1.hangingDirection];
      int var17 = par1.field_146064_c;
      int var18 = par1.field_146062_d + Direction.offsetZ[par1.hangingDirection];
      GL11.glTranslated((double)var16 - var10, (double)var17 - var12, (double)var18 - var14);
      if (par1.getDisplayedItem() != null && par1.getDisplayedItem().getItem() == Items.filled_map) {
         this.func_147915_b(par1);
      } else {
         this.renderFrameItemAsBlock(par1);
      }

      this.func_82402_b(par1);
      GL11.glPopMatrix();
      this.func_147914_a(
         par1,
         par2 + (double)((float)Direction.offsetX[par1.hangingDirection] * 0.8131868F * 0.36891893F),
         par3 - 0.18382352747822306 * 1.36F,
         par4 + (double)((float)Direction.offsetZ[par1.hangingDirection] * 0.58125F * 0.516129F)
      );
   }

   public ResourceLocation getEntityTexture(EntityItemFrame par1) {
      return null;
   }

   private void func_147915_b(EntityItemFrame var1) {
      GL11.glPushMatrix();
      GL11.glRotatef(var1.rotationYaw, 0.0F, 1.0F, 0.0F);
      this.renderManager.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
      Block var2 = Blocks.planks;
      float var3 = 0.2173913F * 0.28750002F;
      float var4 = 1.0F;
      float var5 = var4 / 2.0F;
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(0.62903225F * 0.7948718F - var5 + 0.057638887F * 1.0843374F),
            (double)(0.54444444F * 0.9183673F - var5 + 0.0051470585F * 12.142858F),
            (double)var3,
            (double)(0.59322035F * 0.8428571F + var5 - 0.5505618F * 0.11352041F),
            (double)(0.5F * 1.0F + var5 - 2.8235295F * 0.022135416F)
         );
      this.field_147916_f.setOverrideBlockTexture(this.field_94147_f);
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      this.field_147916_f.clearOverrideBlockTexture();
      this.field_147916_f.unlockBlockBounds();
      GL11.glPopMatrix();
      this.field_147916_f.setOverrideBlockTexture(Blocks.planks.getIcon(1, 2));
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(3.6363635F * 0.1375F - var5),
            (double)(0.104166664F * 4.8F - var5),
            (double)(var3 + 19.0F * 5.2631576E-6F),
            (double)(var3 + 1.0344827F * 0.48333335F - var5),
            (double)(0.6666667F * 0.75F + var5)
         );
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(1.3939394F * 0.35869566F + var5 - var3),
            (double)(3.7307694F * 0.13402061F - var5),
            (double)(var3 + 1.7741935E-5F * 5.6363635F),
            (double)(0.87096775F * 0.5740741F + var5),
            (double)(1.4761904F * 0.33870968F + var5)
         );
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(0.045454547F * 11.0F - var5),
            (double)(0.2857143F * 1.7499999F - var5),
            (double)var3,
            (double)(9.875F * 0.050632913F + var5),
            (double)(var3 + 0.4375F * 1.1428572F - var5)
         );
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(0.030303031F * 16.5F - var5),
            (double)(0.7063492F * 0.7078652F + var5 - var3),
            (double)var3,
            (double)(1.2857143F * 0.3888889F + var5),
            (double)(3.0F * 0.16666667F + var5)
         );
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      GL11.glPopMatrix();
      this.field_147916_f.unlockBlockBounds();
      this.field_147916_f.clearOverrideBlockTexture();
      GL11.glPopMatrix();
   }

   private void renderFrameItemAsBlock(EntityItemFrame var1) {
      GL11.glPushMatrix();
      GL11.glRotatef(var1.rotationYaw, 0.0F, 1.0F, 0.0F);
      this.renderManager.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
      Block var2 = Blocks.planks;
      float var3 = 0.7121212F * 0.08776596F;
      float var4 = 0.065789476F * 11.4F;
      float var5 = var4 / 2.0F;
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(6.125F * 0.08163265F - var5 + 0.01F * 6.25F),
            (double)(0.5375F * 0.9302325F - var5 + 0.15178572F * 0.4117647F),
            (double)(var3 * 0.627907F * 0.7962963F),
            (double)(0.56F * 0.89285713F + var5 - 0.5090909F * 0.12276786F),
            (double)(0.08F * 6.25F + var5 - 0.1764706F * 0.35416666F)
         );
      this.field_147916_f.setOverrideBlockTexture(this.field_94147_f);
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      this.field_147916_f.clearOverrideBlockTexture();
      this.field_147916_f.unlockBlockBounds();
      GL11.glPopMatrix();
      this.field_147916_f.setOverrideBlockTexture(Blocks.planks.getIcon(1, 2));
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(1.6122448F * 0.3101266F - var5),
            (double)(0.4761905F * 1.05F - var5),
            (double)(var3 + 0.018518519F * 0.0053999997F),
            (double)(var3 + 3.1071427F * 0.16091955F - var5),
            (double)(7.4615383F * 0.06701031F + var5)
         );
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(0.62025315F * 0.8061225F + var5 - var3),
            (double)(6.9999995F * 0.071428575F - var5),
            (double)(var3 + 1.09523804E-4F * 0.9130435F),
            (double)(1.9375F * 0.2580645F + var5),
            (double)(1.5166667F * 0.32967034F + var5)
         );
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(1.2368422F * 0.4042553F - var5),
            (double)(0.3655914F * 1.367647F - var5),
            (double)var3,
            (double)(1.1129032F * 0.44927534F + var5),
            (double)(var3 + 1.65625F * 0.3018868F - var5)
         );
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.field_147916_f
         .overrideBlockBounds(
            0.0,
            (double)(2.2571428F * 0.221519F - var5),
            (double)(0.6971831F * 0.7171717F + var5 - var3),
            (double)var3,
            (double)(0.8064516F * 0.62F + var5),
            (double)(0.34337348F * 1.4561404F + var5)
         );
      this.field_147916_f.renderBlockAsItem(var2, 0, 1.0F);
      GL11.glPopMatrix();
      this.field_147916_f.unlockBlockBounds();
      this.field_147916_f.clearOverrideBlockTexture();
      GL11.glPopMatrix();
   }

   private void func_82402_b(EntityItemFrame par1) {
      ItemStack var2 = par1.getDisplayedItem();
      if (var2 != null) {
         EntityItem var3 = new EntityItem(par1.worldObj, 0.0, 0.0, 0.0, var2);
         Item var4 = var3.getEntityItem().getItem();
         var3.getEntityItem().stackSize = 1;
         var3.hoverStart = 0.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(
            1.2745098F * -0.35552886F * (float)Direction.offsetX[par1.hangingDirection],
            1.9111111F * -0.09418605F,
            3.6538463F * -0.124013156F * (float)Direction.offsetZ[par1.hangingDirection]
         );
         GL11.glRotatef((float)180 + par1.rotationYaw, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef((float)(-90 * par1.getRotation()), 0.0F, 0.0F, 1.0F);
         switch (par1.getRotation()) {
            case 1:
               GL11.glTranslatef(-0.055999998F * 2.857143F, 0.875F * -0.18285714F, 0.0F);
               break;
            case 2:
               GL11.glTranslatef(0.0F, 0.95F * -0.3368421F, 0.0F);
               break;
            case 3:
               GL11.glTranslatef(0.13131313F * 1.2184615F, 1.2941177F * -0.12363636F, 0.0F);
         }

         if (var4 == Items.filled_map) {
            this.renderManager.renderEngine.bindTexture(mapBackgroundTextures);
            Tessellator var5 = Tessellator.instance;
            GL11.glRotatef((float)180, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef((float)180, 0.0F, 0.0F, 1.0F);
            float var6 = 1.1666666F * 0.0066964286F;
            GL11.glScalef(var6, var6, var6);
            switch (par1.getRotation()) {
               case 0:
                  GL11.glTranslatef((float)-64, (float)-87, -1.3333334F * 1.125F);
                  break;
               case 1:
                  GL11.glTranslatef(3.9130435F * -16.994444F, -85.55625F * 0.9876543F, 3.3888888F * -0.44262296F);
                  break;
               case 2:
                  GL11.glTranslatef((float)-64, (float)-82, -2.1F * 0.71428573F);
                  break;
               case 3:
                  GL11.glTranslatef(-222.9375F * 0.27586207F, -190.125F * 0.44444445F, -0.4090909F * 3.6666667F);
            }

            GL11.glNormal3f(0.0F, 0.0F, (float)-1);
            MapData var7 = Items.filled_map.getMapData(var3.getEntityItem(), par1.worldObj);
            GL11.glTranslatef(0.0F, 0.0F, (float)-1);
            if (var7 != null) {
               this.field_147917_g.entityRenderer.getMapItemRenderer().func_148250_a(var7, true);
            }
         } else {
            if (var4 == Items.compass) {
               TextureManager var12 = Minecraft.getMinecraft().getTextureManager();
               var12.bindTexture(TextureMap.locationItemsTexture);
               TextureAtlasSprite var14 = ((TextureMap)var12.getTexture(TextureMap.locationItemsTexture))
                  .getAtlasSprite(Items.compass.getIconIndex(var3.getEntityItem()).getIconName());
               if (var14 instanceof TextureCompass) {
                  TextureCompass var15 = (TextureCompass)var14;
                  double var8 = var15.currentAngle;
                  double var10 = var15.angleDelta;
                  var15.currentAngle = 0.0;
                  var15.angleDelta = 0.0;
                  var15.updateCompass(
                     par1.worldObj, par1.posX, par1.posZ, (double)MathHelper.wrapAngleTo180_float((float)(180 + par1.hangingDirection * 90)), false, true
                  );
                  var15.currentAngle = var8;
                  var15.angleDelta = var10;
               }
            }

            RenderItem.renderInFrame = true;
            RenderManager.instance.renderEntityWithPosYaw(var3, 0.0, 0.0, 0.0, 0.0F, 0.0F);
            RenderItem.renderInFrame = false;
            if (var4 == Items.compass) {
               TextureAtlasSprite var13 = ((TextureMap)Minecraft.getMinecraft().getTextureManager().getTexture(TextureMap.locationItemsTexture))
                  .getAtlasSprite(Items.compass.getIconIndex(var3.getEntityItem()).getIconName());
               if (var13.getFrameCount() > 0) {
                  var13.updateAnimation();
               }
            }
         }

         GL11.glPopMatrix();
      }
   }

   public void func_147914_a(EntityItemFrame par1, double par2, double par3, double par4) {
      if (Minecraft.isGuiEnabled() && par1.getDisplayedItem() != null && par1.getDisplayedItem().hasDisplayName() && this.renderManager.field_147941_i == par1) {
         float var8 = 5.5652175F * 0.2875F;
         float var9 = 0.0049549555F * 3.3636363F * var8;
         double var10 = par1.getDistanceSqToEntity(this.renderManager.livingPlayer);
         float var12 = par1.isSneaking() ? (float)32 : (float)64;
         if (var10 < (double)(var12 * var12)) {
            String var13 = par1.getDisplayedItem().getDisplayName();
            if (par1.isSneaking()) {
               FontRenderer var14 = this.getFontRendererFromRenderManager();
               GL11.glPushMatrix();
               GL11.glTranslatef((float)par2 + 0.0F, (float)par3 + par1.height + 0.23493977F * 2.128205F, (float)par4);
               GL11.glNormal3f(0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
               GL11.glScalef(-var9, -var9, var9);
               GL11.glDisable(2896);
               GL11.glTranslatef(0.0F, 0.76F * 0.32894737F / var9, 0.0F);
               GL11.glDepthMask(false);
               GL11.glEnable(3042);
               HudCache.glBlendFunc(770, 771);
               Tessellator var15 = Tessellator.instance;
               GL11.glDisable(3553);
               var15.startDrawingQuads();
               int var16 = var14.getStringWidth(var13) / 2;
               var15.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.3872549F * 0.6455696F);
               var15.addVertex((double)(-var16 - 1), (double)-1, 0.0);
               var15.addVertex((double)(-var16 - 1), (double)8, 0.0);
               var15.addVertex((double)(var16 + 1), (double)8, 0.0);
               var15.addVertex((double)(var16 + 1), (double)-1, 0.0);
               var15.draw();
               GL11.glEnable(3553);
               GL11.glDepthMask(true);
               var14.drawString(var13, -var14.getStringWidth(var13) / 2, 0, 553648127);
               GL11.glEnable(2896);
               GL11.glDisable(3042);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glPopMatrix();
            } else {
               this.renderLivingLabel(par1, var13, par2, par3, par4, 64);
            }
         }
      }
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return this.getEntityTexture((EntityItemFrame)par1);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      this.doRender((EntityItemFrame)par1, par2, par3, par4, par5, par6);
   }
}
