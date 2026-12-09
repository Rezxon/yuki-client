package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiScreenOptionsSounds extends GuiScreen {
   private final GuiScreen field_146505_f;
   private final GameSettings game_settings_4;
   public String field_146507_a = "Options";
   private String field_146508_h;

   public GuiScreenOptionsSounds(GuiScreen par1, GameSettings par2) {
      this.field_146505_f = par1;
      this.game_settings_4 = par2;
   }

   @Override
   public void s_() {
      byte var1 = 0;
      this.field_146507_a = I18n.format("options.sounds.title");
      this.field_146508_h = I18n.format("options.off");
      this.buttonList
         .add(
            new GuiScreenOptionsSounds.Button(
               SoundCategory.MASTER.getCategoryId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), SoundCategory.MASTER, true
            )
         );
      int var2 = var1 + 2;

      for (SoundCategory var6 : SoundCategory.values()) {
         if (var6 != SoundCategory.MASTER) {
            this.buttonList
               .add(
                  new GuiScreenOptionsSounds.Button(
                     var6.getCategoryId(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 - 12 + 24 * (var2 >> 1), var6, false
                  )
               );
            var2++;
         }
      }

      this.buttonList.add(new GuiButton(200, this.width / 2 - 100, this.height / 6 + 168, I18n.format("gui.done")));
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.enabled && button.id == 200) {
         this.mc.gameSettings.saveOptions();
         this.mc.displayGuiScreen(this.field_146505_f);
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.field_146507_a, this.width / 2, 15, 16777215);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public String getSoundVolume(SoundCategory var1) {
      float var2 = this.game_settings_4.getSoundLevel(var1);
      return var2 == 0.0F ? this.field_146508_h : (int)(var2 * (float)100) + "%";
   }

   public class Button extends GuiButton {
      private final SoundCategory field_146153_r;
      private final String field_146152_s;
      public float field_146156_o = 1.0F;
      public boolean field_146155_p;

      public Button(int par2, int par3, int par4, SoundCategory par5, boolean par6) {
         super(par2, par3, par4, par6 ? 310 : 150, 20, "");
         this.field_146153_r = par5;
         this.field_146152_s = I18n.format("soundCategory." + par5.getCategoryName());
         this.displayString = this.field_146152_s + ": " + GuiScreenOptionsSounds.this.getSoundVolume(par5);
         this.field_146156_o = GuiScreenOptionsSounds.this.game_settings_4.getSoundLevel(par5);
      }

      @Override
      public int getHoverState(boolean mouseOver) {
         return 0;
      }

      @Override
      public void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
         if (this.visible) {
            if (this.field_146155_p) {
               this.field_146156_o = (float)(mouseX - (this.xPosition + 4)) / (float)(this.width - 8);
               if (this.field_146156_o < 0.0F) {
                  this.field_146156_o = 0.0F;
               }

               if (this.field_146156_o > 1.0F) {
                  this.field_146156_o = 1.0F;
               }

               mc.gameSettings.setSoundLevel(this.field_146153_r, this.field_146156_o);
               mc.gameSettings.saveOptions();
               this.displayString = this.field_146152_s + ": " + GuiScreenOptionsSounds.this.getSoundVolume(this.field_146153_r);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            method_209(this.xPosition + (int)(this.field_146156_o * (float)(this.width - 8)), this.yPosition, 0, 66, 4, 20);
            method_209(this.xPosition + (int)(this.field_146156_o * (float)(this.width - 8)) + 4, this.yPosition, 196, 66, 4, 20);
         }
      }

      @Override
      public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
         if (super.mousePressed(mc, mouseX, mouseY)) {
            this.field_146156_o = (float)(mouseX - (this.xPosition + 4)) / (float)(this.width - 8);
            if (this.field_146156_o < 0.0F) {
               this.field_146156_o = 0.0F;
            }

            if (this.field_146156_o > 1.0F) {
               this.field_146156_o = 1.0F;
            }

            mc.gameSettings.setSoundLevel(this.field_146153_r, this.field_146156_o);
            mc.gameSettings.saveOptions();
            this.displayString = this.field_146152_s + ": " + GuiScreenOptionsSounds.this.getSoundVolume(this.field_146153_r);
            this.field_146155_p = true;
            return true;
         } else {
            return false;
         }
      }

      @Override
      public void playPressSound(SoundHandler soundHandlerIn) {
      }

      @Override
      public void mouseReleased(int mouseX, int mouseY) {
         if (this.field_146155_p) {
            if (this.field_146153_r == SoundCategory.MASTER) {
               float var3 = 1.0F;
            } else {
               GuiScreenOptionsSounds.this.game_settings_4.getSoundLevel(this.field_146153_r);
            }

            GuiScreenOptionsSounds.this.mc
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         }

         this.field_146155_p = false;
      }
   }
}
