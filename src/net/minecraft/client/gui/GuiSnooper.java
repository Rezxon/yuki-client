package net.minecraft.client.gui;

import java.util.ArrayList;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

public class GuiSnooper extends GuiScreen {
   private final GuiScreen field_146608_a;
   private final GameSettings game_settings_2;
   private final java.util.List field_146604_g = new ArrayList();
   private final java.util.List field_146609_h = new ArrayList();
   private String field_146610_i;
   private String[] field_146607_r;
   private GuiSnooper.List field_146606_s;
   private GuiButton field_146605_t;

   public GuiSnooper(GuiScreen par1, GameSettings par2) {
      this.field_146608_a = par1;
      this.game_settings_2 = par2;
   }

   @Override
   public void s_() {
      this.field_146610_i = I18n.format("options.snooper.title");
      String var1 = I18n.format("options.snooper.desc");
      ArrayList var2 = new ArrayList();

      for (String var4 : (Iterable<String>)(Iterable)this.fontRendererObj.listFormattedStringToWidth(var1, this.width - 30)) {
         var2.add(var4);
      }

      this.field_146607_r = (String[])var2.toArray(new String[0]);
      this.field_146604_g.clear();
      this.field_146609_h.clear();
      this.buttonList
         .add(
            this.field_146605_t = new GuiButton(
               1, this.width / 2 - 152, this.height - 30, 150, 20, this.game_settings_2.getKeyBinding(GameSettings.Options.SNOOPER_ENABLED)
            )
         );
      this.buttonList.add(new GuiButton(2, this.width / 2 + 2, this.height - 30, 150, 20, I18n.format("gui.done")));
      boolean var7 = this.mc.getIntegratedServer() != null && this.mc.getIntegratedServer().getPlayerUsageSnooper() != null;

      for (Entry var6 : (Iterable<Entry>)(Iterable)new TreeMap(this.mc.getPlayerUsageSnooper().getCurrentStats()).entrySet()) {
         this.field_146604_g.add((var7 ? "C " : "") + (String)var6.getKey());
         this.field_146609_h.add(this.fontRendererObj.trimStringToWidth((String)var6.getValue(), this.width - 220));
      }

      if (var7) {
         for (Entry var9 : (Iterable<Entry>)(Iterable)new TreeMap(this.mc.getIntegratedServer().getPlayerUsageSnooper().getCurrentStats()).entrySet()) {
            this.field_146604_g.add("S " + (String)var9.getKey());
            this.field_146609_h.add(this.fontRendererObj.trimStringToWidth((String)var9.getValue(), this.width - 220));
         }
      }

      this.field_146606_s = new GuiSnooper.List();
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.enabled) {
         if (button.id == 2) {
            this.game_settings_2.saveOptions();
            this.game_settings_2.saveOptions();
            this.mc.displayGuiScreen(this.field_146608_a);
         }

         if (button.id == 1) {
            this.game_settings_2.setOptionValue(GameSettings.Options.SNOOPER_ENABLED, 1);
            this.field_146605_t.displayString = this.game_settings_2.getKeyBinding(GameSettings.Options.SNOOPER_ENABLED);
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.field_146606_s.drawScreen(mouseX, mouseY, partialTicks);
      this.drawCenteredString(this.fontRendererObj, this.field_146610_i, this.width / 2, 8, 16777215);
      int var4 = 22;

      for (String var8 : this.field_146607_r) {
         this.drawCenteredString(this.fontRendererObj, var8, this.width / 2, var4, 8421504);
         var4 += this.fontRendererObj.FONT_HEIGHT;
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public class List extends GuiSlot {
      public List() {
         super(
            GuiSnooper.this.mc, GuiSnooper.this.width, GuiSnooper.this.height, 80, GuiSnooper.this.height - 40, GuiSnooper.this.fontRendererObj.FONT_HEIGHT + 1
         );
      }

      @Override
      public int getSize() {
         return GuiSnooper.this.field_146604_g.size();
      }

      @Override
      public void elementClicked(int par1, boolean par2, int par3, int par4) {
      }

      @Override
      public boolean isSelected(int par1) {
         return false;
      }

      @Override
      public void drawBackground() {
      }

      @Override
      public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
         GuiSnooper.this.fontRendererObj.drawString((String)GuiSnooper.this.field_146604_g.get(par1), 10, par3, 16777215);
         GuiSnooper.this.fontRendererObj.drawString((String)GuiSnooper.this.field_146609_h.get(par1), 230, par3, 16777215);
      }

      @Override
      public int getScrollBarX() {
         return this.width - 10;
      }
   }
}
