package net.minecraft.client.gui;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;
import org.apache.commons.lang3.ArrayUtils;

public class GuiKeyBindingList extends GuiListExtended {
   private final GuiControls field_148191_k;
   private final Minecraft mc_2;
   private final GuiListExtended.IGuiListEntry[] listEntries;
   private int maxListLabelWidth = 0;

   public GuiKeyBindingList(GuiControls par1, Minecraft par2) {
      super(par2, par1.width, par1.height, 63, par1.height - 32, 20);
      this.field_148191_k = par1;
      this.mc_2 = par2;
      KeyBinding[] var3 = ArrayUtils.clone(par2.gameSettings.keyBindings);
      this.listEntries = new GuiListExtended.IGuiListEntry[var3.length + KeyBinding.getKeybinds().size()];
      Arrays.sort((Object[])var3);
      int var4 = 0;
      String var5 = null;

      for (KeyBinding var9 : var3) {
         String var10 = var9.getKeyCategory();
         if (!var10.equals(var5)) {
            var5 = var10;
            this.listEntries[var4++] = new GuiKeyBindingList.CategoryEntry(var10);
         }

         int var11 = par2.fontRendererObj.getStringWidth(I18n.format(var9.getKeyDescription()));
         if (var11 > this.maxListLabelWidth) {
            this.maxListLabelWidth = var11;
         }

         this.listEntries[var4++] = new GuiKeyBindingList.KeyEntry(var9, null);
      }
   }

   @Override
   public int getSize() {
      return this.listEntries.length;
   }

   @Override
   public GuiListExtended.IGuiListEntry getListEntry(int var1) {
      return this.listEntries[var1];
   }

   @Override
   public int getScrollBarX() {
      return super.getScrollBarX() + 15;
   }

   @Override
   public int getListWidth() {
      return super.getListWidth() + 32;
   }

   public class CategoryEntry implements GuiListExtended.IGuiListEntry {
      private final String labelText;
      private final int labelWidth;

      public CategoryEntry(String par2) {
         this.labelText = I18n.format(par2);
         this.labelWidth = GuiKeyBindingList.this.mc_2.fontRendererObj.getStringWidth(this.labelText);
      }

      @Override
      public void drawEntry(int var1, int var2, int var3, int var4, int var5, Tessellator var6, int var7, int var8, boolean var9) {
         GuiKeyBindingList.this.mc_2
            .fontRendererObj
            .drawString(
               this.labelText,
               GuiKeyBindingList.this.mc_2.currentScreen.width / 2 - this.labelWidth / 2,
               var3 + var5 - GuiKeyBindingList.this.mc_2.fontRendererObj.FONT_HEIGHT - 1,
               16777215
            );
      }

      @Override
      public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
         return false;
      }

      @Override
      public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
      }
   }

   public class KeyEntry implements GuiListExtended.IGuiListEntry {
      private final KeyBinding field_148282_b;
      private final String field_148283_c;
      private final GuiButton btnChangeKeyBinding;
      private final GuiButton btnReset;

      private KeyEntry(KeyBinding par2) {
         this.field_148282_b = par2;
         this.field_148283_c = I18n.format(par2.getKeyDescription());
         this.btnChangeKeyBinding = new GuiButton(0, 0, 0, 75, 18, I18n.format(par2.getKeyDescription()));
         this.btnReset = new GuiButton(0, 0, 0, 50, 18, I18n.format("controls.reset"));
      }

      @Override
      public void drawEntry(int var1, int var2, int var3, int var4, int var5, Tessellator var6, int var7, int var8, boolean var9) {
         boolean var10 = GuiKeyBindingList.this.field_148191_k.buttonId == this.field_148282_b;
         GuiKeyBindingList.this.mc_2
            .fontRendererObj
            .drawString(
               this.field_148283_c,
               var2 + 90 - GuiKeyBindingList.this.maxListLabelWidth,
               var3 + var5 / 2 - GuiKeyBindingList.this.mc_2.fontRendererObj.FONT_HEIGHT / 2,
               16777215
            );
         this.btnReset.xPosition = var2 + 190;
         this.btnReset.yPosition = var3;
         this.btnReset.enabled = this.field_148282_b.getKeyCode() != this.field_148282_b.getKeyCodeDefault();
         this.btnReset.drawButton(GuiKeyBindingList.this.mc_2, var7, var8);
         this.btnChangeKeyBinding.xPosition = var2 + 105;
         this.btnChangeKeyBinding.yPosition = var3;
         this.btnChangeKeyBinding.displayString = GameSettings.getKeyDisplayString(this.field_148282_b.getKeyCode());
         boolean var11 = false;
         if (this.field_148282_b.getKeyCode() != 0) {
            for (KeyBinding var15 : GuiKeyBindingList.this.mc_2.gameSettings.keyBindings) {
               if (var15 != this.field_148282_b && var15.getKeyCode() == this.field_148282_b.getKeyCode()) {
                  var11 = true;
                  break;
               }
            }
         }

         if (var10) {
            this.btnChangeKeyBinding.displayString = EnumChatFormatting.WHITE
               + "> "
               + EnumChatFormatting.YELLOW
               + this.btnChangeKeyBinding.displayString
               + EnumChatFormatting.WHITE
               + " <";
         } else if (var11) {
            this.btnChangeKeyBinding.displayString = EnumChatFormatting.RED + this.btnChangeKeyBinding.displayString;
         }

         this.btnChangeKeyBinding.drawButton(GuiKeyBindingList.this.mc_2, var7, var8);
      }

      @Override
      public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
         if (this.btnChangeKeyBinding.mousePressed(GuiKeyBindingList.this.mc_2, var2, var3)) {
            GuiKeyBindingList.this.field_148191_k.buttonId = this.field_148282_b;
            return true;
         } else if (this.btnReset.mousePressed(GuiKeyBindingList.this.mc_2, var2, var3)) {
            GuiKeyBindingList.this.mc_2.gameSettings.setOptionKeyBinding(this.field_148282_b, this.field_148282_b.getKeyCodeDefault());
            KeyBinding.resetKeyBindingArrayAndHash();
            return true;
         } else {
            return false;
         }
      }

      @Override
      public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
         this.btnChangeKeyBinding.mouseReleased(var2, var3);
         this.btnReset.mouseReleased(var2, var3);
      }

      public KeyEntry(KeyBinding par2, Object par3) {
         this(par2);
      }
   }
}
