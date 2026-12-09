package net.minecraft.client.gui.inventory;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.potion.Potion;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class GuiBeacon extends GuiContainer {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation beaconGuiTextures = new ResourceLocation("textures/gui/container/beacon.png");
   private TileEntityBeacon tileBeacon;
   private GuiBeacon.ConfirmButton beaconConfirmButton;
   private boolean buttonsNotDrawn;

   public GuiBeacon(InventoryPlayer par1, TileEntityBeacon par2) {
      super(new ContainerBeacon(par1, par2));
      this.tileBeacon = par2;
      this.xSize = 230;
      this.ySize = 219;
   }

   @Override
   public void s_() {
      super.s_();
      this.buttonList.add(this.beaconConfirmButton = new GuiBeacon.ConfirmButton(-1, this.guiLeft + 164, this.guiTop + 107));
      this.buttonList.add(new GuiBeacon.CancelButton(-2, this.guiLeft + 190, this.guiTop + 107));
      this.buttonsNotDrawn = true;
      this.beaconConfirmButton.enabled = false;
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      if (this.buttonsNotDrawn && this.tileBeacon.getLevels() >= 0) {
         this.buttonsNotDrawn = false;

         for (int var6 = 0; var6 <= 2; var6++) {
            int var1 = TileEntityBeacon.effectsList[var6].length;
            int var2 = var1 * 22 + (var1 - 1) * 2;

            for (int var3 = 0; var3 < var1; var3++) {
               int var4 = TileEntityBeacon.effectsList[var6][var3].id;
               GuiBeacon.PowerButton var5 = new GuiBeacon.PowerButton(
                  var6 << 8 | var4, this.guiLeft + 76 + var3 * 24 - var2 / 2, this.guiTop + 22 + var6 * 25, var4, var6
               );
               this.buttonList.add(var5);
               if (var6 >= this.tileBeacon.getLevels()) {
                  var5.enabled = false;
               } else if (var4 == this.tileBeacon.getPrimaryEffect()) {
                  var5.func_146140_b(true);
               }
            }
         }

         byte var13 = 3;
         int var8 = TileEntityBeacon.effectsList[var13].length + 1;
         int var9 = var8 * 22 + (var8 - 1) * 2;

         for (int var10 = 0; var10 < var8 - 1; var10++) {
            int var11 = TileEntityBeacon.effectsList[var13][var10].id;
            GuiBeacon.PowerButton var12 = new GuiBeacon.PowerButton(
               var13 << 8 | var11, this.guiLeft + 167 + var10 * 24 - var9 / 2, this.guiTop + 47, var11, var13
            );
            this.buttonList.add(var12);
            if (var13 >= this.tileBeacon.getLevels()) {
               var12.enabled = false;
            } else if (var11 == this.tileBeacon.getSecondaryEffect()) {
               var12.func_146140_b(true);
            }
         }

         if (this.tileBeacon.getPrimaryEffect() > 0) {
            GuiBeacon.PowerButton var7 = new GuiBeacon.PowerButton(
               var13 << 8 | this.tileBeacon.getPrimaryEffect(),
               this.guiLeft + 167 + (var8 - 1) * 24 - var9 / 2,
               this.guiTop + 47,
               this.tileBeacon.getPrimaryEffect(),
               var13
            );
            this.buttonList.add(var7);
            if (var13 >= this.tileBeacon.getLevels()) {
               var7.enabled = false;
            } else if (this.tileBeacon.getPrimaryEffect() == this.tileBeacon.getSecondaryEffect()) {
               var7.func_146140_b(true);
            }
         }
      }

      this.beaconConfirmButton.enabled = this.tileBeacon.getStackInSlot(0) != null && this.tileBeacon.getPrimaryEffect() > 0;
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.id == -2) {
         this.mc.displayGuiScreen((GuiScreen)null);
      } else if (button.id == -1) {
         String var2 = "MC|Beacon";
         ByteBuf var3 = Unpooled.buffer();

         try {
            var3.writeInt(this.tileBeacon.getPrimaryEffect());
            var3.writeInt(this.tileBeacon.getSecondaryEffect());
            this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload(var2, var3));
         } catch (Exception var8) {
            logger.error("Couldn't send beacon info", var8);
         } finally {
            var3.release();
         }

         this.mc.displayGuiScreen((GuiScreen)null);
      } else if (button instanceof GuiBeacon.PowerButton) {
         if (((GuiBeacon.PowerButton)button).func_146141_c()) {
            return;
         }

         int var10 = button.id;
         int var11 = var10 & 0xFF;
         int var4 = var10 >> 8;
         if (var4 < 3) {
            this.tileBeacon.setPrimaryEffect(var11);
         } else {
            this.tileBeacon.setSecondaryEffect(var11);
         }

         this.buttonList.clear();
         this.s_();
         this.updateScreen();
      }
   }

   @Override
   public void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      RenderHelper.disableStandardItemLighting();
      this.drawCenteredString(this.fontRendererObj, I18n.format("tile.beacon.primary"), 62, 10, 14737632);
      this.drawCenteredString(this.fontRendererObj, I18n.format("tile.beacon.secondary"), 169, 10, 14737632);

      for (GuiButton var4 : this.buttonList) {
         if (var4.isMouseOver()) {
            var4.drawButtonForegroundLayer(mouseX - this.guiLeft, mouseY - this.guiTop);
            break;
         }
      }

      RenderHelper.enableGUIStandardItemLighting();
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(beaconGuiTextures);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      method_209(var4, var5, 0, 0, this.xSize, this.ySize);
      itemRender.zLevel = (float)100;
      itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), new ItemStack(Items.emerald), var4 + 42, var5 + 109);
      itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), new ItemStack(Items.diamond), var4 + 42 + 22, var5 + 109);
      itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), new ItemStack(Items.gold_ingot), var4 + 42 + 44, var5 + 109);
      itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), new ItemStack(Items.iron_ingot), var4 + 42 + 66, var5 + 109);
      itemRender.zLevel = 0.0F;
   }

   public static void method_285(GuiBeacon var0, String var1, int var2, int var3) {
      var0.drawCreativeTabHoveringText(var1, var2, var3);
   }

   public static void method_284(GuiBeacon var0, String var1, int var2, int var3) {
      var0.drawCreativeTabHoveringText(var1, var2, var3);
   }

   public static void method_283(GuiBeacon var0, String var1, int var2, int var3) {
      var0.drawCreativeTabHoveringText(var1, var2, var3);
   }

   public static class Button extends GuiButton {
      private final ResourceLocation field_146145_o;
      private final int field_146144_p;
      private final int field_146143_q;
      private boolean field_146142_r;

      public Button(int par1, int par2, int par3, ResourceLocation par4, int par5, int par6) {
         super(par1, par2, par3, 22, 22, "");
         this.field_146145_o = par4;
         this.field_146144_p = par5;
         this.field_146143_q = par6;
      }

      @Override
      public void drawButton(Minecraft mc, int mouseX, int mouseY) {
         if (this.visible) {
            mc.getTextureManager().bindTexture(GuiBeacon.beaconGuiTextures);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.hovered = mouseX >= this.xPosition
               && mouseY >= this.yPosition
               && mouseX < this.xPosition + this.width
               && mouseY < this.yPosition + this.height;
            short var4 = 219;
            int var5 = 0;
            if (!this.enabled) {
               var5 += this.width * 2;
            } else if (this.field_146142_r) {
               var5 += this.width * 1;
            } else if (this.hovered) {
               var5 += this.width * 3;
            }

            method_209(this.xPosition, this.yPosition, var5, var4, this.width, this.height);
            if (!GuiBeacon.beaconGuiTextures.equals(this.field_146145_o)) {
               mc.getTextureManager().bindTexture(this.field_146145_o);
            }

            method_209(this.xPosition + 2, this.yPosition + 2, this.field_146144_p, this.field_146143_q, 18, 18);
         }
      }

      public boolean func_146141_c() {
         return this.field_146142_r;
      }

      public void func_146140_b(boolean par1) {
         this.field_146142_r = par1;
      }
   }

   public class CancelButton extends GuiBeacon.Button {
      public CancelButton(int par2, int par3, int par4) {
         super(par2, par3, par4, GuiBeacon.beaconGuiTextures, 112, 220);
      }

      @Override
      public void drawButtonForegroundLayer(int mouseX, int mouseY) {
         GuiBeacon.method_285(GuiBeacon.this, I18n.format("gui.cancel"), mouseX, mouseY);
      }
   }

   public class ConfirmButton extends GuiBeacon.Button {
      public ConfirmButton(int par2, int par3, int par4) {
         super(par2, par3, par4, GuiBeacon.beaconGuiTextures, 90, 220);
      }

      @Override
      public void drawButtonForegroundLayer(int mouseX, int mouseY) {
         GuiBeacon.method_284(GuiBeacon.this, I18n.format("gui.done"), mouseX, mouseY);
      }
   }

   public class PowerButton extends GuiBeacon.Button {
      private final int field_146149_p;
      private final int field_146148_q;

      public PowerButton(int par2, int par3, int par4, int par5, int par6) {
         super(
            par2,
            par3,
            par4,
            GuiContainer.inventoryBackground,
            0 + Potion.potionTypes[par5].getStatusIconIndex() % 8 * 18,
            198 + Potion.potionTypes[par5].getStatusIconIndex() / 8 * 18
         );
         this.field_146149_p = par5;
         this.field_146148_q = par6;
      }

      @Override
      public void drawButtonForegroundLayer(int mouseX, int mouseY) {
         String var3 = I18n.format(Potion.potionTypes[this.field_146149_p].getName());
         if (this.field_146148_q >= 3 && this.field_146149_p != Potion.regeneration.id) {
            var3 = var3 + " II";
         }

         GuiBeacon.method_283(GuiBeacon.this, var3, mouseX, mouseY);
      }
   }
}
