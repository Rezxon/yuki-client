package net.minecraft.client.gui.inventory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.gui.achievement.GuiStats;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiContainerCreative extends InventoryEffectRenderer {
   private static final ResourceLocation creativeInventoryTabs = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
   private static InventoryBasic field_147060_v = new InventoryBasic("tmp", true, 45);
   private static int selectedTabIndex = CreativeTabs.tabBlock.getTabIndex();
   private float currentScroll;
   private boolean isScrolling;
   private boolean wasClicking;
   private GuiTextField searchField;
   private List field_147063_B;
   private Slot field_147064_C;
   private boolean field_147057_D;
   private CreativeCrafting field_147059_E;

   public GuiContainerCreative(EntityPlayer par1) {
      super(new GuiContainerCreative.ContainerCreative(par1));
      par1.openContainer = this.inventorySlots;
      this.allowUserInput = true;
      this.ySize = 136;
      this.xSize = 195;
   }

   @Override
   public void updateScreen() {
      if (!this.mc.playerController.method_512()) {
         this.mc.displayGuiScreen(new GuiInventory(this.mc.thePlayer));
      }
   }

   @Override
   public void handleMouseClick(Slot slotIn, int slotId, int clickedButton, int clickType) {
      this.field_147057_D = true;
      boolean var5 = clickType == 1;
      clickType = slotId == -999 && clickType == 0 ? 4 : clickType;
      if (slotIn == null && selectedTabIndex != CreativeTabs.tabInventory.getTabIndex() && clickType != 5) {
         InventoryPlayer var15 = this.mc.thePlayer.inventory;
         if (var15.getItemStack() != null) {
            if (clickedButton == 0) {
               this.mc.thePlayer.dropPlayerItemWithRandomChoice(var15.getItemStack(), true);
               this.mc.playerController.sendPacketDropItem(var15.getItemStack());
               var15.setItemStack((ItemStack)null);
            }

            if (clickedButton == 1) {
               ItemStack var14 = var15.getItemStack().splitStack(1);
               this.mc.thePlayer.dropPlayerItemWithRandomChoice(var14, true);
               this.mc.playerController.sendPacketDropItem(var14);
               if (var15.getItemStack().stackSize == 0) {
                  var15.setItemStack((ItemStack)null);
               }
            }
         }
      } else if (slotIn == this.field_147064_C && var5) {
         for (int var16 = 0; var16 < this.mc.thePlayer.inventoryContainer.getInventory().size(); var16++) {
            this.mc.playerController.sendSlotPacket((ItemStack)null, var16);
         }
      } else if (selectedTabIndex == CreativeTabs.tabInventory.getTabIndex()) {
         if (slotIn == this.field_147064_C) {
            this.mc.thePlayer.inventory.setItemStack((ItemStack)null);
         } else if (clickType == 4 && slotIn != null && slotIn.getHasStack()) {
            ItemStack var9 = slotIn.decrStackSize(clickedButton == 0 ? 1 : slotIn.getStack().getMaxStackSize());
            this.mc.thePlayer.dropPlayerItemWithRandomChoice(var9, true);
            this.mc.playerController.sendPacketDropItem(var9);
         } else if (clickType == 4 && this.mc.thePlayer.inventory.getItemStack() != null) {
            this.mc.thePlayer.dropPlayerItemWithRandomChoice(this.mc.thePlayer.inventory.getItemStack(), true);
            this.mc.playerController.sendPacketDropItem(this.mc.thePlayer.inventory.getItemStack());
            this.mc.thePlayer.inventory.setItemStack((ItemStack)null);
         } else {
            this.mc
               .thePlayer
               .inventoryContainer
               .slotClick(
                  slotIn == null ? slotId : ((GuiContainerCreative.CreativeSlot)slotIn).field_148332_b.slotNumber, clickedButton, clickType, this.mc.thePlayer
               );
            this.mc.thePlayer.inventoryContainer.detectAndSendChanges();
         }
      } else if (clickType != 5 && slotIn.inventory == field_147060_v) {
         InventoryPlayer var7 = this.mc.thePlayer.inventory;
         ItemStack var6 = var7.getItemStack();
         ItemStack var10 = slotIn.getStack();
         if (clickType == 2) {
            if (var10 != null && clickedButton >= 0 && clickedButton < 9) {
               ItemStack var19 = var10.copy();
               var19.stackSize = var19.getMaxStackSize();
               this.mc.thePlayer.inventory.setInventorySlotContents(clickedButton, var19);
               this.mc.thePlayer.inventoryContainer.detectAndSendChanges();
            }

            return;
         }

         if (clickType == 3) {
            if (var7.getItemStack() == null && slotIn.getHasStack()) {
               ItemStack var18 = slotIn.getStack().copy();
               var18.stackSize = var18.getMaxStackSize();
               var7.setItemStack(var18);
            }

            return;
         }

         if (clickType == 4) {
            if (var10 != null) {
               ItemStack var11 = var10.copy();
               var11.stackSize = clickedButton == 0 ? 1 : var11.getMaxStackSize();
               this.mc.thePlayer.dropPlayerItemWithRandomChoice(var11, true);
               this.mc.playerController.sendPacketDropItem(var11);
            }

            return;
         }

         if (var6 != null && var10 != null && var6.isItemEqual(var10)) {
            if (clickedButton == 0) {
               if (var5) {
                  var6.stackSize = var6.getMaxStackSize();
               } else if (var6.stackSize < var6.getMaxStackSize()) {
                  var6.stackSize++;
               }
            } else if (var6.stackSize <= 1) {
               var7.setItemStack((ItemStack)null);
            } else {
               var6.stackSize--;
            }
         } else if (var10 != null && var6 == null) {
            var7.setItemStack(ItemStack.copyItemStack(var10));
            var6 = var7.getItemStack();
            if (var5) {
               var6.stackSize = var6.getMaxStackSize();
            }
         } else {
            var7.setItemStack((ItemStack)null);
         }
      } else {
         this.inventorySlots.slotClick(slotIn == null ? slotId : slotIn.slotNumber, clickedButton, clickType, this.mc.thePlayer);
         if (Container.getDragEvent(clickedButton) == 2) {
            for (int var8 = 0; var8 < 9; var8++) {
               this.mc.playerController.sendSlotPacket(this.inventorySlots.getSlot(45 + var8).getStack(), 36 + var8);
            }
         } else if (slotIn != null) {
            ItemStack var17 = this.inventorySlots.getSlot(slotIn.slotNumber).getStack();
            this.mc.playerController.sendSlotPacket(var17, slotIn.slotNumber - this.inventorySlots.inventorySlots.size() + 9 + 36);
         }
      }
   }

   @Override
   public void s_() {
      if (this.mc.playerController.method_512()) {
         super.s_();
         this.buttonList.clear();
         Keyboard.enableRepeatEvents(true);
         this.searchField = new GuiTextField(this.fontRendererObj, this.guiLeft + 82, this.guiTop + 6, 89, this.fontRendererObj.FONT_HEIGHT);
         this.searchField.setMaxStringLength(15);
         this.searchField.setEnableBackgroundDrawing(false);
         this.searchField.setVisible(false);
         this.searchField.setTextColor(16777215);
         int var1 = selectedTabIndex;
         selectedTabIndex = -1;
         this.setCurrentCreativeTab(CreativeTabs.creativeTabArray[var1]);
         this.field_147059_E = new CreativeCrafting(this.mc);
         this.mc.thePlayer.inventoryContainer.onCraftGuiOpened(this.field_147059_E);
      } else {
         this.mc.displayGuiScreen(new GuiInventory(this.mc.thePlayer));
      }
   }

   @Override
   public void t_() {
      super.t_();
      if (this.mc.thePlayer != null && this.mc.thePlayer.inventory != null) {
         this.mc.thePlayer.inventoryContainer.removeCraftingFromCrafters(this.field_147059_E);
      }

      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      if (selectedTabIndex != CreativeTabs.tabAllSearch.getTabIndex()) {
         if (GameSettings.isKeyDown(this.mc.gameSettings.keyBindChat)) {
            this.setCurrentCreativeTab(CreativeTabs.tabAllSearch);
         } else {
            super.keyTyped(typedChar, keyCode);
         }
      } else {
         if (this.field_147057_D) {
            this.field_147057_D = false;
            this.searchField.setText("");
         }

         if (!this.checkHotbarKeys(keyCode)) {
            if (this.searchField.textboxKeyTyped(typedChar, keyCode)) {
               this.updateCreativeSearch();
            } else {
               super.keyTyped(typedChar, keyCode);
            }
         }
      }
   }

   private void updateCreativeSearch() {
      GuiContainerCreative.ContainerCreative var1 = (GuiContainerCreative.ContainerCreative)this.inventorySlots;
      var1.itemList.clear();

      for (Item var3 : (Iterable<Item>)(Iterable)Item.itemRegistry) {
         if (var3 != null && var3.getCreativeTab() != null) {
            var3.getSubItems(var3, (CreativeTabs)null, var1.itemList);
         }
      }

      for (Enchantment var6 : Enchantment.enchantmentsList) {
         if (var6 != null && var6.type != null) {
            Items.enchanted_book.func_92113_a(var6, var1.itemList);
         }
      }

      Iterator var10 = var1.itemList.iterator();
      String var12 = this.searchField.getText().toLowerCase();

      while (var10.hasNext()) {
         ItemStack var13 = (ItemStack)var10.next();
         boolean var7 = false;

         for (String var9 : (Iterable<String>)(Iterable)var13.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips)) {
            if (var9.toLowerCase().contains(var12)) {
               var7 = true;
               break;
            }
         }

         if (!var7) {
            var10.remove();
         }
      }

      this.currentScroll = 0.0F;
      var1.scrollTo(0.0F);
   }

   @Override
   public void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      CreativeTabs var3 = CreativeTabs.creativeTabArray[selectedTabIndex];
      if (var3.drawInForegroundOfTab()) {
         GL11.glDisable(3042);
         this.fontRendererObj.drawString(I18n.format(var3.getTranslatedTabLabel()), 8, 6, 4210752);
      }
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0) {
         int var4 = mouseX - this.guiLeft;
         int var5 = mouseY - this.guiTop;

         for (CreativeTabs var9 : CreativeTabs.creativeTabArray) {
            if (this.func_147049_a(var9, var4, var5)) {
               return;
            }
         }
      }

      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (state == 0) {
         int var4 = mouseX - this.guiLeft;
         int var5 = mouseY - this.guiTop;

         for (CreativeTabs var9 : CreativeTabs.creativeTabArray) {
            if (this.func_147049_a(var9, var4, var5)) {
               this.setCurrentCreativeTab(var9);
               return;
            }
         }
      }

      super.mouseReleased(mouseX, mouseY, state);
   }

   private boolean needsScrollBars() {
      return selectedTabIndex != CreativeTabs.tabInventory.getTabIndex()
         && CreativeTabs.creativeTabArray[selectedTabIndex].shouldHidePlayerInventory()
         && ((GuiContainerCreative.ContainerCreative)this.inventorySlots).func_148328_e();
   }

   private void setCurrentCreativeTab(CreativeTabs var1) {
      int var2 = selectedTabIndex;
      selectedTabIndex = var1.getTabIndex();
      GuiContainerCreative.ContainerCreative var3 = (GuiContainerCreative.ContainerCreative)this.inventorySlots;
      this.dragSplittingSlots.clear();
      var3.itemList.clear();
      var1.displayAllReleventItems(var3.itemList);
      if (var1 == CreativeTabs.tabInventory) {
         Container var4 = this.mc.thePlayer.inventoryContainer;
         if (this.field_147063_B == null) {
            this.field_147063_B = var3.inventorySlots;
         }

         var3.inventorySlots = new ArrayList();

         for (int var5 = 0; var5 < var4.inventorySlots.size(); var5++) {
            GuiContainerCreative.CreativeSlot var6 = new GuiContainerCreative.CreativeSlot((Slot)var4.inventorySlots.get(var5), var5);
            var3.inventorySlots.add(var6);
            if (var5 >= 5 && var5 < 9) {
               int var10 = var5 - 5;
               int var11 = var10 / 2;
               int var12 = var10 % 2;
               var6.xDisplayPosition = 9 + var11 * 54;
               var6.yDisplayPosition = 6 + var12 * 27;
            } else if (var5 >= 0 && var5 < 5) {
               var6.yDisplayPosition = -2000;
               var6.xDisplayPosition = -2000;
            } else if (var5 < var4.inventorySlots.size()) {
               int var7 = var5 - 9;
               int var8 = var7 % 9;
               int var9 = var7 / 9;
               var6.xDisplayPosition = 9 + var8 * 18;
               if (var5 >= 36) {
                  var6.yDisplayPosition = 112;
               } else {
                  var6.yDisplayPosition = 54 + var9 * 18;
               }
            }
         }

         this.field_147064_C = new Slot(field_147060_v, 0, 173, 112);
         var3.inventorySlots.add(this.field_147064_C);
      } else if (var2 == CreativeTabs.tabInventory.getTabIndex()) {
         var3.inventorySlots = this.field_147063_B;
         this.field_147063_B = null;
      }

      if (this.searchField != null) {
         if (var1 == CreativeTabs.tabAllSearch) {
            this.searchField.setVisible(true);
            this.searchField.setCanLoseFocus(false);
            this.searchField.setFocused(true);
            this.searchField.setText("");
            this.updateCreativeSearch();
         } else {
            this.searchField.setVisible(false);
            this.searchField.setCanLoseFocus(true);
            this.searchField.setFocused(false);
         }
      }

      this.currentScroll = 0.0F;
      var3.scrollTo(0.0F);
   }

   @Override
   public void a_() {
      super.a_();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0 && this.needsScrollBars()) {
         int var2 = ((GuiContainerCreative.ContainerCreative)this.inventorySlots).itemList.size() / 9 - 5 + 1;
         if (var1 > 0) {
            var1 = 1;
         }

         if (var1 < 0) {
            var1 = -1;
         }

         this.currentScroll = (float)((double)this.currentScroll - (double)var1 / (double)var2);
         if (this.currentScroll < 0.0F) {
            this.currentScroll = 0.0F;
         }

         if (this.currentScroll > 1.0F) {
            this.currentScroll = 1.0F;
         }

         ((GuiContainerCreative.ContainerCreative)this.inventorySlots).scrollTo(this.currentScroll);
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      boolean var4 = Mouse.isButtonDown(0);
      int var5 = this.guiLeft;
      int var6 = this.guiTop;
      int var7 = var5 + 175;
      int var8 = var6 + 18;
      int var9 = var7 + 14;
      int var10 = var8 + 112;
      if (!this.wasClicking && var4 && mouseX >= var7 && mouseY >= var8 && mouseX < var9 && mouseY < var10) {
         this.isScrolling = this.needsScrollBars();
      }

      if (!var4) {
         this.isScrolling = false;
      }

      this.wasClicking = var4;
      if (this.isScrolling) {
         this.currentScroll = ((float)(mouseY - var8) - 15.0F * 0.5F) / ((float)(var10 - var8) - (float)15);
         if (this.currentScroll < 0.0F) {
            this.currentScroll = 0.0F;
         }

         if (this.currentScroll > 1.0F) {
            this.currentScroll = 1.0F;
         }

         ((GuiContainerCreative.ContainerCreative)this.inventorySlots).scrollTo(this.currentScroll);
      }

      super.drawScreen(mouseX, mouseY, partialTicks);

      for (CreativeTabs var14 : CreativeTabs.creativeTabArray) {
         if (this.renderCreativeInventoryHoveringText(var14, mouseX, mouseY)) {
            break;
         }
      }

      if (this.field_147064_C != null
         && selectedTabIndex == CreativeTabs.tabInventory.getTabIndex()
         && this.isPointInRegion(this.field_147064_C.xDisplayPosition, this.field_147064_C.yDisplayPosition, 16, 16, mouseX, mouseY)) {
         this.drawCreativeTabHoveringText(I18n.format("inventory.binSlot"), mouseX, mouseY);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
   }

   @Override
   public void renderToolTip(ItemStack itemIn, int x, int y) {
      if (selectedTabIndex == CreativeTabs.tabAllSearch.getTabIndex()) {
         List var4 = itemIn.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips);
         CreativeTabs var5 = itemIn.getItem().getCreativeTab();
         if (var5 == null && itemIn.getItem() == Items.enchanted_book) {
            Map var6 = EnchantmentHelper.getEnchantments(itemIn);
            if (var6.size() == 1) {
               Enchantment var7 = Enchantment.enchantmentsList[(Integer)var6.keySet().iterator().next()];

               for (CreativeTabs var11 : CreativeTabs.creativeTabArray) {
                  if (var11.func_111226_a(var7.type)) {
                     var5 = var11;
                     break;
                  }
               }
            }
         }

         if (var5 != null) {
            var4.add(1, "" + EnumChatFormatting.BOLD + EnumChatFormatting.BLUE + I18n.format(var5.getTranslatedTabLabel()));
         }

         for (int var12 = 0; var12 < var4.size(); var12++) {
            if (var12 == 0) {
               var4.set(var12, itemIn.getRarity().rarityColor + (String)var4.get(var12));
            } else {
               var4.set(var12, EnumChatFormatting.GRAY + (String)var4.get(var12));
            }
         }

         this.drawHoveringText(var4, x, y);
      } else {
         super.renderToolTip(itemIn, x, y);
      }
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.enableGUIStandardItemLighting();
      CreativeTabs var4 = CreativeTabs.creativeTabArray[selectedTabIndex];

      for (CreativeTabs var8 : CreativeTabs.creativeTabArray) {
         this.mc.getTextureManager().bindTexture(creativeInventoryTabs);
         if (var8.getTabIndex() != selectedTabIndex) {
            this.func_147051_a(var8);
         }
      }

      this.mc.getTextureManager().bindTexture(new ResourceLocation("textures/gui/container/creative_inventory/tab_" + var4.getBackgroundImageName()));
      method_209(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      this.searchField.drawTextBox();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      int var11 = this.guiLeft + 175;
      int var9 = this.guiTop + 18;
      int var10 = var9 + 112;
      this.mc.getTextureManager().bindTexture(creativeInventoryTabs);
      if (var4.shouldHidePlayerInventory()) {
         method_209(var11, var9 + (int)((float)(var10 - var9 - 17) * this.currentScroll), 232 + (this.needsScrollBars() ? 0 : 12), 0, 12, 15);
      }

      this.func_147051_a(var4);
      if (var4 == CreativeTabs.tabInventory) {
         GuiInventory.drawEntityOnScreen(
            this.guiLeft + 43, this.guiTop + 45, 20, (float)(this.guiLeft + 43 - mouseX), (float)(this.guiTop + 45 - 30 - mouseY), this.mc.thePlayer
         );
      }
   }

   public boolean func_147049_a(CreativeTabs par1, int par2, int par3) {
      int var4 = par1.getTabColumn();
      int var5 = 28 * var4;
      byte var6 = 0;
      if (var4 == 5) {
         var5 = this.xSize - 28 + 2;
      } else if (var4 > 0) {
         var5 += var4;
      }

      int var7;
      if (par1.isTabInFirstRow()) {
         var7 = var6 - 32;
      } else {
         var7 = var6 + this.ySize;
      }

      return par2 >= var5 && par2 <= var5 + 28 && par3 >= var7 && par3 <= var7 + 32;
   }

   public boolean renderCreativeInventoryHoveringText(CreativeTabs var1, int var2, int var3) {
      int var4 = var1.getTabColumn();
      int var5 = 28 * var4;
      byte var6 = 0;
      if (var4 == 5) {
         var5 = this.xSize - 28 + 2;
      } else if (var4 > 0) {
         var5 += var4;
      }

      int var7;
      if (var1.isTabInFirstRow()) {
         var7 = var6 - 32;
      } else {
         var7 = var6 + this.ySize;
      }

      if (this.isPointInRegion(var5 + 3, var7 + 3, 23, 27, var2, var3)) {
         this.drawCreativeTabHoveringText(I18n.format(var1.getTranslatedTabLabel()), var2, var3);
         return true;
      } else {
         return false;
      }
   }

   public void func_147051_a(CreativeTabs par1) {
      boolean var2 = par1.getTabIndex() == selectedTabIndex;
      boolean var3 = par1.isTabInFirstRow();
      int var4 = par1.getTabColumn();
      int var5 = var4 * 28;
      int var6 = 0;
      int var7 = this.guiLeft + 28 * var4;
      int var8 = this.guiTop;
      int var9 = 32;
      if (var2) {
         var6 += 32;
      }

      if (var4 == 5) {
         var7 = this.guiLeft + this.xSize - 28;
      } else if (var4 > 0) {
         var7 += var4;
      }

      if (var3) {
         var8 -= 28;
      } else {
         var6 += 64;
         var8 += this.ySize - 4;
      }

      GL11.glDisable(2896);
      method_209(var7, var8, var5, var6, 28, var9);
      zLevel = (float)100;
      itemRender.zLevel = (float)100;
      var7 += 6;
      var8 += 8 + (var3 ? 1 : -1);
      GL11.glEnable(2896);
      GL11.glEnable(32826);
      ItemStack var10 = par1.getIconItemStack();
      itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var10, var7, var8);
      itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), var10, var7, var8);
      GL11.glDisable(2896);
      itemRender.zLevel = 0.0F;
      zLevel = 0.0F;
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.id == 0) {
         this.mc.displayGuiScreen(new GuiAchievements(this, this.mc.thePlayer.getStatFileWriter()));
      }

      if (button.id == 1) {
         this.mc.displayGuiScreen(new GuiStats(this, this.mc.thePlayer.getStatFileWriter()));
      }
   }

   public int func_147056_g() {
      return selectedTabIndex;
   }

   public static class ContainerCreative extends Container {
      public List itemList = new ArrayList();

      public ContainerCreative(EntityPlayer par1) {
         InventoryPlayer var2 = par1.inventory;

         for (int var3 = 0; var3 < 5; var3++) {
            for (int var4 = 0; var4 < 9; var4++) {
               this.addSlotToContainer(new Slot(GuiContainerCreative.field_147060_v, var3 * 9 + var4, 9 + var4 * 18, 18 + var3 * 18));
            }
         }

         for (int var5 = 0; var5 < 9; var5++) {
            this.addSlotToContainer(new Slot(var2, var5, 9 + var5 * 18, 112));
         }

         this.scrollTo(0.0F);
      }

      @Override
      public boolean canInteractWith(EntityPlayer player) {
         return true;
      }

      public void scrollTo(float var1) {
         int var2 = this.itemList.size() / 9 - 5 + 1;
         int var3 = (int)((double)(var1 * (float)var2) + 0.676470585863483 * 0.73913044F);
         if (var3 < 0) {
            var3 = 0;
         }

         for (int var4 = 0; var4 < 5; var4++) {
            for (int var5 = 0; var5 < 9; var5++) {
               int var6 = var5 + (var4 + var3) * 9;
               if (var6 >= 0 && var6 < this.itemList.size()) {
                  GuiContainerCreative.field_147060_v.setInventorySlotContents(var5 + var4 * 9, (ItemStack)this.itemList.get(var6));
               } else {
                  GuiContainerCreative.field_147060_v.setInventorySlotContents(var5 + var4 * 9, (ItemStack)null);
               }
            }
         }
      }

      public boolean func_148328_e() {
         return this.itemList.size() > 45;
      }

      @Override
      public void retrySlotClick(int par1, int par2, boolean par3, EntityPlayer par4) {
      }

      @Override
      public ItemStack transferStackInSlot(EntityPlayer player, int index) {
         if (index >= this.inventorySlots.size() - 9 && index < this.inventorySlots.size()) {
            Slot var3 = (Slot)this.inventorySlots.get(index);
            if (var3 != null && var3.getHasStack()) {
               var3.putStack((ItemStack)null);
            }
         }

         return null;
      }

      @Override
      public boolean func_94530_a(ItemStack par1, Slot par2) {
         return par2.yDisplayPosition > 90;
      }

      @Override
      public boolean canDragIntoSlot(Slot par1) {
         return par1.inventory instanceof InventoryPlayer || par1.yDisplayPosition > 90 && par1.xDisplayPosition <= 162;
      }
   }

   public class CreativeSlot extends Slot {
      private final Slot field_148332_b;

      public CreativeSlot(Slot par2, int par3) {
         super(par2.inventory, par3, 0, 0);
         this.field_148332_b = par2;
      }

      @Override
      public void onPickupFromSlot(EntityPlayer par1, ItemStack par2) {
         this.field_148332_b.onPickupFromSlot(par1, par2);
      }

      @Override
      public boolean isItemValid(ItemStack stack) {
         return this.field_148332_b.isItemValid(stack);
      }

      @Override
      public ItemStack getStack() {
         return this.field_148332_b.getStack();
      }

      @Override
      public boolean getHasStack() {
         return this.field_148332_b.getHasStack();
      }

      @Override
      public void putStack(ItemStack par1) {
         this.field_148332_b.putStack(par1);
      }

      @Override
      public void onSlotChanged() {
         this.field_148332_b.onSlotChanged();
      }

      @Override
      public int getSlotStackLimit() {
         return this.field_148332_b.getSlotStackLimit();
      }

      @Override
      public IIcon getBackgroundIconIndex() {
         return this.field_148332_b.getBackgroundIconIndex();
      }

      @Override
      public ItemStack decrStackSize(int par1) {
         return this.field_148332_b.decrStackSize(par1);
      }

      @Override
      public boolean isHere(IInventory var1, int var2) {
         return this.field_148332_b.isHere(var1, var2);
      }
   }
}
