package net.minecraft.client.gui;

import com.cheatbreaker.client.ui.CompetitiveLeaveWarningGui;
import com.cheatbreaker.client.ui.fading.CosineFade;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.SessionServer;
import java.awt.Color;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.gui.achievement.GuiStats;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiIngameMenu extends GuiScreen {
   private int field_146445_a;
   private int field_146444_f;
   private GuiButton guiButton;
   private final ResourceLocation resourceLocation = new ResourceLocation("client/logo_white.png");
   private final ResourceLocation resourceLocation2 = new ResourceLocation("client/logo_255_outer.png");
   private final ResourceLocation resourceLocation3 = new ResourceLocation("client/logo_108_inner.png");
   private final CosineFade cosineFade = new CosineFade(4000L);
   private long field_598;
   private boolean field_599 = false;
   private CosineFade cosineFade2 = new CosineFade(1500L);

   @Override
   public void s_() {
      this.field_146445_a = 0;
      this.buttonList.clear();
      byte var1 = -16;
      boolean var2 = true;
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 120 + var1, I18n.format("menu.returnToMenu")));
      if (!this.mc.isJava64bit()) {
         this.buttonList.get(0).displayString = I18n.format("menu.disconnect");
      }

      this.buttonList.add(new GuiButton(4, this.width / 2 - 100, this.height / 4 + 24 + var1, I18n.format("menu.returnToGame")));
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 96 + var1, 98, 20, I18n.format("menu.options")));
      GuiButton var3 = new GuiButton(7, this.width / 2 + 2, this.height / 4 + 96 + var1, 98, 20, I18n.format("menu.shareToLan"));
      var3.enabled = this.mc.isSingleplayer() && !this.mc.getIntegratedServer().getPublic();
      this.buttonList.add(new GuiButton(5, this.width / 2 - 100, this.height / 4 + 48 + var1, 98, 20, I18n.format("gui.achievements")));
      this.buttonList.add(new GuiButton(6, this.width / 2 + 2, this.height / 4 + 48 + var1, 98, 20, I18n.format("gui.stats")));
      if (!var3.enabled) {
         this.buttonList.add(this.guiButton = new GuiButton(10, this.width / 2 + 2, this.height / 4 + 96 + var1, 98, 20, "Mods"));
         this.buttonList.add(new GuiButton(16, this.width / 2 - 100, this.height / 4 + 72 + var1, 200, 20, "Server List"));
      } else {
         this.buttonList.add(var3);
         this.buttonList.add(new GuiButton(16, this.width / 2 - 100, this.height / 4 + 72 + var1, 98, 20, "Server List"));
         this.buttonList.add(this.guiButton = new GuiButton(10, this.width / 2 + 2, this.height / 4 + 72 + var1, 98, 20, "Mods"));
      }
   }

   private void renderRotatingLogo(double d, double d2) {
      try {
         if (!this.cosineFade.method_235()) {
            this.cosineFade.method_246();
            this.cosineFade.method_244();
         }

         float var5 = 18.0F;
         double var6 = d / 2.0 - (double)var5;
         double var8 = this.buttonList.size() > 2 ? (double)((float)this.buttonList.get(1).yPosition - var5 - 32.0F) : -100.0;
         GL11.glPushMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glTranslatef((float)var6, (float)var8, 1.0F);
         GL11.glTranslatef(var5, var5, var5);
         GL11.glRotatef(180.0F * this.cosineFade.method_242(), 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(-var5, -var5, -var5);
         RenderUtil.method_492(this.resourceLocation2, var5, 0.0F, 0.0F);
         GL11.glPopMatrix();
         RenderUtil.method_492(this.resourceLocation3, var5, (float)var6, (float)var8);
      } catch (Exception var10) {
      }
   }

   @Override
   public void actionPerformed(GuiButton button) {
      this.field_599 = false;
      switch (button.id) {
         case 0:
            this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
            break;
         case 1:
            if (ClientRef.cb.getNetHandler().isServerHandlesWaypoints()) {
               this.mc.displayGuiScreen(new CompetitiveLeaveWarningGui(this));
            } else {
               button.enabled = false;
               this.mc.theWorld.v_();
               this.mc.loadWorld((WorldClient)null);
               this.mc.displayGuiScreen(new GuiMainMenu());
            }
         case 2:
         case 3:
         case 8:
         case 9:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         default:
            break;
         case 4:
            this.mc.displayGuiScreen((GuiScreen)null);
            this.mc.setIngameFocus();
            break;
         case 5:
            this.mc.displayGuiScreen(new GuiAchievements(this, this.mc.thePlayer.getStatFileWriter()));
            break;
         case 6:
            this.mc.displayGuiScreen(new GuiStats(this, this.mc.thePlayer.getStatFileWriter()));
            break;
         case 7:
            this.mc.displayGuiScreen(new GuiShareToLan(this));
            break;
         case 10:
            this.mc.displayGuiScreen(new CBModulesGui());
            break;
         case 16:
            this.mc.displayGuiScreen(new GuiMultiplayer(this));
      }
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.field_146444_f++;
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      short var4 = 600;
      short var5 = 356;
      double var6 = (double)Math.min(this.width, this.height) / ((double)var4 * 9.0);
      int var8 = (int)((double)var4 * var6);
      int var9 = (int)((double)var5 * var6);
      this.renderRotatingLogo((double)this.width, (double)this.height);
      RenderUtil.drawIcon(this.resourceLocation, (float)var6, (float)var8, (float)var9);
      boolean var10 = false;

      for (SessionServer var12 : ClientRef.cb.statusServers) {
         if (var12.getStatus() == SessionServer.Status.DOWN) {
            var10 = true;
         }
      }

      if (var10) {
         if (!this.cosineFade2.method_235()) {
            this.cosineFade2.method_246();
         }

         this.cosineFade2.method_244();
         Gui.drawRect((float)(this.width / 2 - 100), (float)(this.height / 4 + 128), (float)(this.width / 2 + 100), (float)(this.height / 4 + 142), 1862270976);
         Gui.drawRect(
            (float)(this.width / 2 - 100),
            (float)(this.height / 4 + 128),
            (float)(this.width / 2 + 100),
            (float)(this.height / 4 + 142),
            new Color(1.0F, 0.15F, 0.15F, 0.65F * this.cosineFade2.method_242()).getRGB()
         );
         ClientRef.cb
            .ubuntuMedium16px
            .drawCenteredString("Some login services might be offline".toUpperCase(), (float)(this.width / 2), (float)(this.height / 4 + 130), -1);
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }
}
