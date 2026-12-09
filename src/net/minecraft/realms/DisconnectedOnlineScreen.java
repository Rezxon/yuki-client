package net.minecraft.realms;

import java.util.List;
import net.minecraft.util.IChatComponent;

public class DisconnectedOnlineScreen extends RealmsScreen {
   private String title;
   private IChatComponent reason;
   private List lines;
   private final RealmsScreen parent;

   public DisconnectedOnlineScreen(RealmsScreen par1, String par2, IChatComponent par3) {
      this.parent = par1;
      this.title = getLocalizedString(par2);
      this.reason = par3;
   }

   @Override
   public void init() {
      this.buttonsClear();
      this.buttonsAdd(newButton(0, this.width() / 2 - 100, this.height() / 4 + 120 + 12, getLocalizedString("gui.back")));
      this.lines = this.fontSplit(this.reason.getFormattedText(), this.width() - 50);
   }

   @Override
   public void keyPressed(char p_keyPressed_1_, int p_keyPressed_2_) {
      if (p_keyPressed_2_ == 1) {
         Realms.setScreen(this.parent);
      }
   }

   @Override
   public void buttonClicked(RealmsButton p_buttonClicked_1_) {
      if (p_buttonClicked_1_.id() == 0) {
         Realms.setScreen(this.parent);
      }
   }

   @Override
   public void render(int p_render_1_, int p_render_2_, float p_render_3_) {
      this.renderBackground();
      this.drawCenteredString(this.title, this.width() / 2, this.height() / 2 - 50, 11184810);
      int var4 = this.height() / 2 - 30;
      if (this.lines != null) {
         for (String var6 : (Iterable<String>)(Iterable)this.lines) {
            this.drawCenteredString(var6, this.width() / 2, var4, 16777215);
            var4 += this.fontLineHeight();
         }
      }

      super.render(p_render_1_, p_render_2_, p_render_3_);
   }
}
