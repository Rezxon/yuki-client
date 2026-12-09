package net.minecraft.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerHopper;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiHopper extends GuiContainer {
   private static final ResourceLocation field_147085_u = new ResourceLocation("textures/gui/container/hopper.png");
   private IInventory field_147084_v;
   private IInventory field_147083_w;

   public GuiHopper(InventoryPlayer par1, IInventory par2) {
      super(new ContainerHopper(par1, par2));
      this.field_147084_v = par1;
      this.field_147083_w = par2;
      this.allowUserInput = false;
      this.ySize = 133;
   }

   @Override
   public void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      this.fontRendererObj
         .drawString(
            this.field_147083_w.isCustomInventoryName() ? this.field_147083_w.getInventoryName() : I18n.format(this.field_147083_w.getInventoryName()),
            8,
            6,
            4210752
         );
      this.fontRendererObj
         .drawString(
            this.field_147084_v.isCustomInventoryName() ? this.field_147084_v.getInventoryName() : I18n.format(this.field_147084_v.getInventoryName()),
            8,
            this.ySize - 96 + 2,
            4210752
         );
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(field_147085_u);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      method_209(var4, var5, 0, 0, this.xSize, this.ySize);
   }
}
