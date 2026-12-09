package net.minecraft.src;

import com.cheatbreaker.client.custom.EnchantGlintModule;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ItemRendererOF extends ItemRenderer {
   private Minecraft mc_2 = null;
   private static final ResourceLocation RES_ITEM_GLINT_2 = new ResourceLocation("textures/misc/enchanted_item_glint.png");

   public ItemRendererOF(Minecraft par1Minecraft) {
      super(par1Minecraft);
      this.mc_2 = par1Minecraft;
   }

   @Override
   public void renderItem(EntityLivingBase par1EntityLivingBase, ItemStack par2ItemStack, int par3) {
      GL11.glPushMatrix();
      TextureManager var4 = this.mc_2.getTextureManager();
      Item var5 = par2ItemStack.getItem();
      Block var6 = Block.getBlockFromItem(var5);
      if (par2ItemStack != null && var6 != null && var6.getRenderBlockPass() != 0) {
         GL11.glEnable(3042);
         GL11.glEnable(2884);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      }

      if (par2ItemStack.getItemSpriteNumber() == 0 && var5 instanceof ItemBlock && RenderBlocks.renderItemIn3d(var6.getRenderType())) {
         var4.bindTexture(var4.getResourceLocation(0));
         if (par2ItemStack != null && var6 != null && var6.getRenderBlockPass() != 0) {
            GL11.glDepthMask(false);
            this.mc_2.renderGlobal.renderBlocksRg.renderBlockAsItem(var6, par2ItemStack.getMetadata(), 1.0F);
            GL11.glDepthMask(true);
         } else {
            this.mc_2.renderGlobal.renderBlocksRg.renderBlockAsItem(var6, par2ItemStack.getMetadata(), 1.0F);
         }
      } else {
         IIcon var7 = par1EntityLivingBase.getItemIcon(par2ItemStack, par3);
         if (var7 == null) {
            GL11.glPopMatrix();
            return;
         }

         var4.bindTexture(var4.getResourceLocation(par2ItemStack.getItemSpriteNumber()));
         TextureUtil.func_152777_a(false, false, 1.0F);
         Tessellator var8 = Tessellator.instance;
         float var9 = var7.method_313();
         float var10 = var7.method_311();
         float var11 = var7.method_310();
         float var12 = var7.method_312();
         float var13 = 0.0F;
         float var14 = 0.3F;
         GL11.glEnable(32826);
         GL11.glTranslatef(-var13, -var14, 0.0F);
         float var15 = 1.5F;
         GL11.glScalef(var15, var15, var15);
         GL11.glRotatef(50.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(335.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-0.9375F, -0.0625F, 0.0F);
         ItemRenderer.renderItemIn2D(var8, var10, var11, var9, var12, var7.getIconWidth(), var7.getIconHeight(), 0.0625F);
         boolean var16 = par2ItemStack.hasEffect() && par3 == 0;
         EnchantGlintModule var17 = ClientRef.cb.getModuleManager().enchantGlintModule;
         if (var16 && var17.isIsEditable() && (Boolean)var17.heldItemGlint.getValue()) {
            int var18 = var17.heldItemGlintColor.getColorValue();
            GL11.glDepthFunc(514);
            GL11.glDisable(2896);
            var4.bindTexture(RES_ITEM_GLINT_2);
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(768, 1, 1, 0);
            float var19 = (float)(var18 >> 24 & 0xFF) / 255.0F;
            float var20 = (float)(var18 >> 16 & 0xFF) / 255.0F;
            float var21 = (float)(var18 >> 8 & 0xFF) / 255.0F;
            float var22 = (float)(var18 & 0xFF) / 255.0F;
            float var23 = var19 * 0.76F;
            GL11.glColor4f(var20 * var23, var21 * var23, var22 * var23, 1.0F);
            GL11.glMatrixMode(5890);
            GL11.glPushMatrix();
            float var24 = 0.125F;
            GL11.glScalef(var24, var24, var24);
            float var25 = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0F * 8.0F;
            GL11.glTranslatef(var25, 0.0F, 0.0F);
            GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
            ItemRenderer.renderItemIn2D(var8, 0.0F, 0.0F, 1.0F, 1.0F, 16, 16, 0.0625F);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef(var24, var24, var24);
            var25 = (float)(Minecraft.getSystemTime() % 4873L) / 4873.0F * 8.0F;
            GL11.glTranslatef(-var25, 0.0F, 0.0F);
            GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
            ItemRenderer.renderItemIn2D(var8, 0.0F, 0.0F, 1.0F, 1.0F, 16, 16, 0.0625F);
            GL11.glPopMatrix();
            GL11.glMatrixMode(5888);
            GL11.glDisable(3042);
            GL11.glEnable(2896);
            GL11.glDepthFunc(515);
         }

         GL11.glDisable(32826);
         var4.bindTexture(var4.getResourceLocation(par2ItemStack.getItemSpriteNumber()));
         TextureUtil.func_147945_b();
      }

      if (par2ItemStack != null && var6 != null && var6.getRenderBlockPass() != 0) {
         GL11.glDisable(3042);
      }

      GL11.glPopMatrix();
   }

   @Override
   public void renderItemInFirstPerson(float par1) {
      this.mc_2.theWorld.renderItemInFirstPerson = true;
      super.renderItemInFirstPerson(par1);
      this.mc_2.theWorld.renderItemInFirstPerson = false;
   }
}
