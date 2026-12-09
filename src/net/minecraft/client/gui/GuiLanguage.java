package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.Language;
import net.minecraft.client.resources.LanguageManager;
import net.minecraft.client.settings.GameSettings;

public class GuiLanguage extends GuiScreen {
   public GuiScreen field_146453_a;
   private GuiLanguage.List field_146450_f;
   private final GameSettings game_settings_3;
   private final LanguageManager field_146454_h;
   private GuiOptionButton field_146455_i;
   private GuiOptionButton field_146452_r;

   public GuiLanguage(GuiScreen par1, GameSettings par2, LanguageManager par3) {
      this.field_146453_a = par1;
      this.game_settings_3 = par2;
      this.field_146454_h = par3;
   }

   @Override
   public void s_() {
      boolean var1 = false;
      if (this.field_146455_i != null) {
      }

      this.buttonList
         .add(
            this.field_146455_i = new GuiOptionButton(
               100,
               this.width / 2 - 155,
               this.height - 38,
               GameSettings.Options.FORCE_UNICODE_FONT,
               this.game_settings_3.getKeyBinding(GameSettings.Options.FORCE_UNICODE_FONT)
            )
         );
      this.buttonList.add(this.field_146452_r = new GuiOptionButton(6, this.width / 2 - 155 + 160, this.height - 38, I18n.format("gui.done")));
      this.field_146450_f = new GuiLanguage.List();
      this.field_146450_f.registerScrollButtons(7, 8);
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.enabled) {
         switch (button.id) {
            case 5:
               break;
            case 6:
               this.mc.displayGuiScreen(this.field_146453_a);
               break;
            case 100:
               if (button instanceof GuiOptionButton) {
                  this.game_settings_3.setOptionValue(((GuiOptionButton)button).returnEnumOptions(), 1);
                  button.displayString = this.game_settings_3.getKeyBinding(GameSettings.Options.FORCE_UNICODE_FONT);
                  ScaledResolution var2 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
                  int var3 = var2.getScaledWidth();
                  int var4 = var2.getScaledHeight();
                  this.setWorldAndResolution(this.mc, var3, var4);
               }
               break;
            default:
               this.field_146450_f.actionPerformed(button);
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.field_146450_f.drawScreen(mouseX, mouseY, partialTicks);
      this.drawCenteredString(this.fontRendererObj, I18n.format("options.language"), this.width / 2, 16, 16777215);
      this.drawCenteredString(this.fontRendererObj, "(" + I18n.format("options.languageWarning") + ")", this.width / 2, this.height - 56, 8421504);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public class List extends GuiSlot {
      private final java.util.List field_148176_l = Lists.newArrayList();
      private final Map field_148177_m = Maps.newHashMap();

      public List() {
         super(GuiLanguage.this.mc, GuiLanguage.this.width, GuiLanguage.this.height, 32, GuiLanguage.this.height - 65 + 4, 18);

         for (Language var3 : (Iterable<Language>)(Iterable)GuiLanguage.this.field_146454_h.getLanguages()) {
            this.field_148177_m.put(var3.getLanguageCode(), var3);
            this.field_148176_l.add(var3.getLanguageCode());
         }
      }

      @Override
      public int getSize() {
         return this.field_148176_l.size();
      }

      @Override
      public void elementClicked(int par1, boolean par2, int par3, int par4) {
         Language var5 = (Language)this.field_148177_m.get(this.field_148176_l.get(par1));
         GuiLanguage.this.field_146454_h.setCurrentLanguage(var5);
         GuiLanguage.this.game_settings_3.language = var5.getLanguageCode();
         GuiLanguage.this.mc.refreshResources();
         GuiLanguage.this.fontRendererObj
            .setBidiFlag(GuiLanguage.this.field_146454_h.isCurrentLocaleUnicode() || GuiLanguage.this.game_settings_3.forceUnicodeFont);
         GuiLanguage.this.fontRendererObj.setUnicodeFlag(GuiLanguage.this.field_146454_h.isCurrentLanguageBidirectional());
         GuiLanguage.this.field_146452_r.displayString = I18n.format("gui.done");
         GuiLanguage.this.field_146455_i.displayString = GuiLanguage.this.game_settings_3.getKeyBinding(GameSettings.Options.FORCE_UNICODE_FONT);
         GuiLanguage.this.game_settings_3.saveOptions();
      }

      @Override
      public boolean isSelected(int par1) {
         return ((String)this.field_148176_l.get(par1)).equals(GuiLanguage.this.field_146454_h.getCurrentLanguage().getLanguageCode());
      }

      @Override
      public int getContentHeight() {
         return this.getSize() * 18;
      }

      @Override
      public void drawBackground() {
         GuiLanguage.this.drawDefaultBackground();
      }

      @Override
      public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
         GuiLanguage.this.fontRendererObj.setUnicodeFlag(true);
         GuiLanguage.this.drawCenteredString(
            GuiLanguage.this.fontRendererObj, ((Language)this.field_148177_m.get(this.field_148176_l.get(par1))).toString(), this.width / 2, par3 + 1, 16777215
         );
         GuiLanguage.this.fontRendererObj.setUnicodeFlag(GuiLanguage.this.field_146454_h.getCurrentLanguage().isBidirectional());
      }
   }
}
