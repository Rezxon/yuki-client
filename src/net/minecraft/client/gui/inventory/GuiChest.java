package net.minecraft.client.gui.inventory;

import com.cheatbreaker.client.custom.NameSpoofModule;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiChest extends GuiContainer {
   private static final ResourceLocation field_147017_u = new ResourceLocation("textures/gui/container/generic_54.png");
   private IInventory upperChestInventory;
   private IInventory lowerChestInventory;
   private int inventoryRows;

   public GuiChest(IInventory par1, IInventory par2) {
      super(new ContainerChest(par1, par2));
      this.upperChestInventory = par1;
      this.lowerChestInventory = par2;
      this.allowUserInput = false;
      short var3 = 222;
      int var4 = var3 - 108;
      this.inventoryRows = par2.getSizeInventory() / 9;
      this.ySize = var4 + this.inventoryRows * 18;
   }

   @Override
   public void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      this.fontRendererObj
         .drawString(
            NameSpoofModule.spoofRenderedText(
               this.lowerChestInventory.isCustomInventoryName()
                  ? this.lowerChestInventory.getInventoryName()
                  : I18n.format(this.lowerChestInventory.getInventoryName())
            ),
            8,
            6,
            4210752
         );
      this.fontRendererObj
         .drawString(
            NameSpoofModule.spoofRenderedText(
               this.upperChestInventory.isCustomInventoryName()
                  ? this.upperChestInventory.getInventoryName()
                  : I18n.format(this.upperChestInventory.getInventoryName())
            ),
            8,
            this.ySize - 96 + 2,
            4210752
         );
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(field_147017_u);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      method_209(var4, var5, 0, 0, this.xSize, this.inventoryRows * 18 + 17);
      method_209(var4, var5 + this.inventoryRows * 18 + 17, 0, 126, this.xSize, 96);
   }
}
