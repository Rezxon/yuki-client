package net.minecraft.client.gui;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class GuiMerchant extends GuiContainer {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation field_147038_v = new ResourceLocation("textures/gui/container/villager.png");
   private IMerchant field_147037_w;
   private GuiMerchant.MerchantButton field_147043_x;
   private GuiMerchant.MerchantButton field_147042_y;
   private int field_147041_z;
   private String field_147040_A;

   public GuiMerchant(InventoryPlayer par1, IMerchant par2, World par3, String par4) {
      super(new ContainerMerchant(par1, par2, par3));
      this.field_147037_w = par2;
      this.field_147040_A = par4 != null && par4.length() >= 1 ? par4 : I18n.format("entity.Villager.name");
   }

   @Override
   public void s_() {
      super.s_();
      int var1 = (this.width - this.xSize) / 2;
      int var2 = (this.height - this.ySize) / 2;
      this.buttonList.add(this.field_147043_x = new GuiMerchant.MerchantButton(1, var1 + 120 + 27, var2 + 24 - 1, true));
      this.buttonList.add(this.field_147042_y = new GuiMerchant.MerchantButton(2, var1 + 36 - 19, var2 + 24 - 1, false));
      this.field_147043_x.enabled = false;
      this.field_147042_y.enabled = false;
   }

   @Override
   public void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      this.fontRendererObj.drawString(this.field_147040_A, this.xSize / 2 - this.fontRendererObj.getStringWidth(this.field_147040_A) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      MerchantRecipeList var1 = this.field_147037_w.getRecipes(this.mc.thePlayer);
      if (var1 != null) {
         this.field_147043_x.enabled = this.field_147041_z < var1.size() - 1;
         this.field_147042_y.enabled = this.field_147041_z > 0;
      }
   }

   @Override
   public void actionPerformed(GuiButton button) {
      boolean var2 = false;
      if (button == this.field_147043_x) {
         this.field_147041_z++;
         var2 = true;
      } else if (button == this.field_147042_y) {
         this.field_147041_z--;
         var2 = true;
      }

      if (var2) {
         ((ContainerMerchant)this.inventorySlots).setCurrentRecipeIndex(this.field_147041_z);
         ByteBuf var3 = Unpooled.buffer();

         try {
            var3.writeInt(this.field_147041_z);
            this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload("MC|TrSel", var3));
         } catch (Exception var8) {
            logger.error("Couldn't send trade info", var8);
         } finally {
            var3.release();
         }
      }
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(field_147038_v);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      method_209(var4, var5, 0, 0, this.xSize, this.ySize);
      MerchantRecipeList var6 = this.field_147037_w.getRecipes(this.mc.thePlayer);
      if (var6 != null && !var6.isEmpty()) {
         int var7 = this.field_147041_z;
         MerchantRecipe var8 = (MerchantRecipe)var6.get(var7);
         if (var8.isRecipeDisabled()) {
            this.mc.getTextureManager().bindTexture(field_147038_v);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(2896);
            method_209(this.guiLeft + 83, this.guiTop + 21, 212, 0, 28, 21);
            method_209(this.guiLeft + 83, this.guiTop + 51, 212, 0, 28, 21);
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      super.drawScreen(mouseX, mouseY, partialTicks);
      MerchantRecipeList var4 = this.field_147037_w.getRecipes(this.mc.thePlayer);
      if (var4 != null && !var4.isEmpty()) {
         int var5 = (this.width - this.xSize) / 2;
         int var6 = (this.height - this.ySize) / 2;
         int var7 = this.field_147041_z;
         MerchantRecipe var8 = (MerchantRecipe)var4.get(var7);
         GL11.glPushMatrix();
         ItemStack var9 = var8.getItemToBuy();
         ItemStack var10 = var8.getSecondItemToBuy();
         ItemStack var11 = var8.getItemToSell();
         RenderHelper.enableGUIStandardItemLighting();
         GL11.glDisable(2896);
         GL11.glEnable(32826);
         GL11.glEnable(2903);
         GL11.glEnable(2896);
         itemRender.zLevel = (float)100;
         itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var9, var5 + 36, var6 + 24);
         itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var9, var5 + 36, var6 + 24);
         if (var10 != null) {
            itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var10, var5 + 62, var6 + 24);
            itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var10, var5 + 62, var6 + 24);
         }

         itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var11, var5 + 120, var6 + 24);
         itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var11, var5 + 120, var6 + 24);
         itemRender.zLevel = 0.0F;
         GL11.glDisable(2896);
         if (this.isPointInRegion(36, 24, 16, 16, mouseX, mouseY)) {
            this.renderToolTip(var9, mouseX, mouseY);
         } else if (var10 != null && this.isPointInRegion(62, 24, 16, 16, mouseX, mouseY)) {
            this.renderToolTip(var10, mouseX, mouseY);
         } else if (this.isPointInRegion(120, 24, 16, 16, mouseX, mouseY)) {
            this.renderToolTip(var11, mouseX, mouseY);
         }

         GL11.glPopMatrix();
         GL11.glEnable(2896);
         GL11.glEnable(2929);
         RenderHelper.enableStandardItemLighting();
      }
   }

   public IMerchant getMerchant() {
      return this.field_147037_w;
   }

   public static class MerchantButton extends GuiButton {
      private final boolean field_146157_o;

      public MerchantButton(int par1, int par2, int par3, boolean par4) {
         super(par1, par2, par3, 12, 19, "");
         this.field_146157_o = par4;
      }

      @Override
      public void drawButton(Minecraft mc, int mouseX, int mouseY) {
         if (this.visible) {
            mc.getTextureManager().bindTexture(GuiMerchant.field_147038_v);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            boolean var4 = mouseX >= this.xPosition
               && mouseY >= this.yPosition
               && mouseX < this.xPosition + this.width
               && mouseY < this.yPosition + this.height;
            int var5 = 0;
            int var6 = 176;
            if (!this.enabled) {
               var6 += this.width * 2;
            } else if (var4) {
               var6 += this.width;
            }

            if (!this.field_146157_o) {
               var5 += this.height;
            }

            method_209(this.xPosition, this.yPosition, var6, var5, this.width, this.height);
         }
      }
   }
}
