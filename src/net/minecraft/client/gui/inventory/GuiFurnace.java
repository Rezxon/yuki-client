package net.minecraft.client.gui.inventory;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiFurnace extends GuiContainer {
   private static final ResourceLocation furnaceGuiTextures = new ResourceLocation("textures/gui/container/furnace.png");
   private TileEntityFurnace tileFurnace;

   public GuiFurnace(InventoryPlayer par1, TileEntityFurnace par2) {
      super(new ContainerFurnace(par1, par2));
      this.tileFurnace = par2;
   }

   @Override
   public void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      String var3 = this.tileFurnace.isCustomInventoryName() ? this.tileFurnace.getInventoryName() : I18n.format(this.tileFurnace.getInventoryName());
      this.fontRendererObj.drawString(var3, this.xSize / 2 - this.fontRendererObj.getStringWidth(var3) / 2, 6, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(furnaceGuiTextures);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      method_209(var4, var5, 0, 0, this.xSize, this.ySize);
      if (this.tileFurnace.isBurning()) {
         int var6 = this.tileFurnace.getBurnTimeRemainingScaled(13);
         method_209(var4 + 56, var5 + 36 + 12 - var6, 176, 12 - var6, 14, var6 + 1);
         var6 = this.tileFurnace.getCookProgressScaled(24);
         method_209(var4 + 79, var5 + 34, 176, 14, var6 + 1, 16);
      }
   }
}
