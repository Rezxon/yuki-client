package net.minecraft.client.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.apache.commons.io.Charsets;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GuiRepair extends GuiContainer implements ICrafting {
   private static final ResourceLocation anvilResource = new ResourceLocation("textures/gui/container/anvil.png");
   private ContainerRepair anvil;
   private GuiTextField nameField;
   private InventoryPlayer playerInventory;

   public GuiRepair(InventoryPlayer par1, World par2, int par3, int par4, int par5) {
      super(new ContainerRepair(par1, par2, par3, par4, par5, Minecraft.getMinecraft().thePlayer));
      this.playerInventory = par1;
      this.anvil = (ContainerRepair)this.inventorySlots;
   }

   @Override
   public void s_() {
      super.s_();
      Keyboard.enableRepeatEvents(true);
      int var1 = (this.width - this.xSize) / 2;
      int var2 = (this.height - this.ySize) / 2;
      this.nameField = new GuiTextField(this.fontRendererObj, var1 + 62, var2 + 24, 103, 12);
      this.nameField.setTextColor(-1);
      this.nameField.setDisabledTextColour(-1);
      this.nameField.setEnableBackgroundDrawing(false);
      this.nameField.setMaxStringLength(40);
      this.inventorySlots.removeCraftingFromCrafters(this);
      this.inventorySlots.onCraftGuiOpened(this);
   }

   @Override
   public void t_() {
      super.t_();
      Keyboard.enableRepeatEvents(false);
      this.inventorySlots.removeCraftingFromCrafters(this);
   }

   @Override
   public void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      GL11.glDisable(2896);
      GL11.glDisable(3042);
      this.fontRendererObj.drawString(I18n.format("container.repair"), 60, 6, 4210752);
      if (this.anvil.maximumCost > 0) {
         int var3 = 8453920;
         boolean var4 = true;
         String var5 = I18n.format("container.repair.cost", this.anvil.maximumCost);
         if (this.anvil.maximumCost >= 40 && !this.mc.thePlayer.capabilities.isCreativeMode) {
            var5 = I18n.format("container.repair.expensive");
            var3 = 16736352;
         } else if (!this.anvil.getSlot(2).getHasStack()) {
            var4 = false;
         } else if (!this.anvil.getSlot(2).canTakeStack(this.playerInventory.player)) {
            var3 = 16736352;
         }

         if (var4) {
            int var6 = 0xFF000000 | (var3 & 16579836) >> 2 | var3 & 0xFF000000;
            int var7 = this.xSize - 8 - this.fontRendererObj.getStringWidth(var5);
            byte var8 = 67;
            if (this.fontRendererObj.getBidiFlag()) {
               drawRect((float)(var7 - 3), (float)(var8 - 2), (float)(this.xSize - 7), (float)(var8 + 10), -16777216);
               drawRect((float)(var7 - 2), (float)(var8 - 1), (float)(this.xSize - 8), (float)(var8 + 9), -12895429);
            } else {
               this.fontRendererObj.drawString(var5, var7, var8 + 1, var6);
               this.fontRendererObj.drawString(var5, var7 + 1, var8, var6);
               this.fontRendererObj.drawString(var5, var7 + 1, var8 + 1, var6);
            }

            this.fontRendererObj.drawString(var5, var7, var8, var3);
         }
      }

      GL11.glEnable(2896);
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      if (this.nameField.textboxKeyTyped(typedChar, keyCode)) {
         this.renameItem();
      } else {
         super.keyTyped(typedChar, keyCode);
      }
   }

   private void renameItem() {
      String var1 = this.nameField.getText();
      Slot var2 = this.anvil.getSlot(0);
      if (var2 != null && var2.getHasStack() && !var2.getStack().hasDisplayName() && var1.equals(var2.getStack().getDisplayName())) {
         var1 = "";
      }

      this.anvil.updateItemName(var1);
      this.mc.thePlayer.sendQueue.addToSendQueue(new C17PacketCustomPayload("MC|ItemName", var1.getBytes(Charsets.UTF_8)));
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      this.nameField.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      super.drawScreen(mouseX, mouseY, partialTicks);
      GL11.glDisable(2896);
      GL11.glDisable(3042);
      this.nameField.drawTextBox();
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(anvilResource);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      method_209(var4, var5, 0, 0, this.xSize, this.ySize);
      method_209(var4 + 59, var5 + 20, 0, this.ySize + (this.anvil.getSlot(0).getHasStack() ? 0 : 16), 110, 16);
      if ((this.anvil.getSlot(0).getHasStack() || this.anvil.getSlot(1).getHasStack()) && !this.anvil.getSlot(2).getHasStack()) {
         method_209(var4 + 99, var5 + 45, this.xSize, 0, 28, 21);
      }
   }

   @Override
   public void updateCraftingInventory(Container var1, List var2) {
      this.sendSlotContents(var1, 0, var1.getSlot(0).getStack());
   }

   @Override
   public void sendSlotContents(Container par1, int par2, ItemStack par3) {
      if (par2 == 0) {
         this.nameField.setText(par3 == null ? "" : par3.getDisplayName());
         this.nameField.setEnabled(par3 != null);
         if (par3 != null) {
            this.renameItem();
         }
      }
   }

   @Override
   public void sendProgressBarUpdate(Container par1, int par2, int par3) {
   }
}
