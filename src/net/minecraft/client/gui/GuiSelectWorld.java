package net.minecraft.client.gui;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiSelectWorld extends GuiScreen implements GuiYesNoCallback {
   private static final Logger logger = LogManager.getLogger();
   private final DateFormat field_146633_h = new SimpleDateFormat();
   public GuiScreen field_146632_a;
   public String field_146628_f = "Select world";
   private boolean field_146634_i;
   private int field_146640_r;
   private java.util.List field_146639_s;
   private GuiSelectWorld.List field_146638_t;
   private String field_146637_u;
   private String field_146636_v;
   private String[] field_146635_w = new String[3];
   private boolean field_146643_x;
   private GuiButton field_146642_y;
   private GuiButton field_146641_z;
   private GuiButton field_146630_A;
   private GuiButton field_146631_B;

   public GuiSelectWorld(GuiScreen par1) {
      this.field_146632_a = par1;
   }

   @Override
   public void s_() {
      this.field_146628_f = I18n.format("selectWorld.title");

      try {
         this.func_146627_h();
      } catch (AnvilConverterException var2) {
         logger.error("Couldn't load level list", var2);
         this.mc.displayGuiScreen(new GuiErrorScreen("Unable to load worlds", var2.getMessage()));
         return;
      }

      this.field_146637_u = I18n.format("selectWorld.world");
      this.field_146636_v = I18n.format("selectWorld.conversion");
      this.field_146635_w[WorldSettings.GameType.SURVIVAL.getID()] = I18n.format("gameMode.survival");
      this.field_146635_w[WorldSettings.GameType.CREATIVE.getID()] = I18n.format("gameMode.creative");
      this.field_146635_w[WorldSettings.GameType.ADVENTURE.getID()] = I18n.format("gameMode.adventure");
      this.field_146638_t = new GuiSelectWorld.List();
      this.field_146638_t.registerScrollButtons(4, 5);
      this.func_146618_g();
   }

   private void func_146627_h() throws AnvilConverterException {
      ISaveFormat var1 = this.mc.getSaveLoader();
      this.field_146639_s = var1.getSaveList();
      Collections.sort(this.field_146639_s);
      this.field_146640_r = -1;
   }

   public String func_146621_a(int par1) {
      return ((SaveFormatComparator)this.field_146639_s.get(par1)).getFileName();
   }

   public String func_146614_d(int par1) {
      String var2 = ((SaveFormatComparator)this.field_146639_s.get(par1)).getDisplayName();
      if (var2 == null || MathHelper.stringNullOrLengthZero(var2)) {
         var2 = I18n.format("selectWorld.world") + " " + (par1 + 1);
      }

      return var2;
   }

   public void func_146618_g() {
      this.buttonList.add(this.field_146641_z = new GuiButton(1, this.width / 2 - 154, this.height - 52, 150, 20, I18n.format("selectWorld.select")));
      this.buttonList.add(new GuiButton(3, this.width / 2 + 4, this.height - 52, 150, 20, I18n.format("selectWorld.create")));
      this.buttonList.add(this.field_146630_A = new GuiButton(6, this.width / 2 - 154, this.height - 28, 72, 20, I18n.format("selectWorld.rename")));
      this.buttonList.add(this.field_146642_y = new GuiButton(2, this.width / 2 - 76, this.height - 28, 72, 20, I18n.format("selectWorld.delete")));
      this.buttonList.add(this.field_146631_B = new GuiButton(7, this.width / 2 + 4, this.height - 28, 72, 20, I18n.format("selectWorld.recreate")));
      this.buttonList.add(new GuiButton(0, this.width / 2 + 82, this.height - 28, 72, 20, I18n.format("gui.cancel")));
      this.field_146641_z.enabled = false;
      this.field_146642_y.enabled = false;
      this.field_146630_A.enabled = false;
      this.field_146631_B.enabled = false;
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.enabled) {
         if (button.id == 2) {
            String var2 = this.func_146614_d(this.field_146640_r);
            if (var2 != null) {
               this.field_146643_x = true;
               GuiYesNo var3 = func_152129_a(this, var2, this.field_146640_r);
               this.mc.displayGuiScreen(var3);
            }
         } else if (button.id == 1) {
            this.func_146615_e(this.field_146640_r);
         } else if (button.id == 3) {
            this.mc.displayGuiScreen(new GuiCreateWorld(this));
         } else if (button.id == 6) {
            this.mc.displayGuiScreen(new GuiRenameWorld(this, this.func_146621_a(this.field_146640_r)));
         } else if (button.id == 0) {
            this.mc.displayGuiScreen(this.field_146632_a);
         } else if (button.id == 7) {
            GuiCreateWorld var5 = new GuiCreateWorld(this);
            ISaveHandler var6 = this.mc.getSaveLoader().getSaveLoader(this.func_146621_a(this.field_146640_r), false);
            WorldInfo var4 = var6.loadWorldInfo();
            var6.flush();
            var5.func_146318_a(var4);
            this.mc.displayGuiScreen(var5);
         } else {
            this.field_146638_t.actionPerformed(button);
         }
      }
   }

   public void func_146615_e(int par1) {
      this.mc.displayGuiScreen((GuiScreen)null);
      if (!this.field_146634_i) {
         this.field_146634_i = true;
         String var2 = this.func_146621_a(par1);
         if (var2 == null) {
            var2 = "World" + par1;
         }

         String var3 = this.func_146614_d(par1);
         if (var3 == null) {
            var3 = "World" + par1;
         }

         if (this.mc.getSaveLoader().canLoadWorld(var2)) {
            this.mc.launchIntegratedServer(var2, var3, (WorldSettings)null);
         }
      }
   }

   @Override
   public void confirmClicked(boolean result, int id) {
      if (this.field_146643_x) {
         this.field_146643_x = false;
         if (result) {
            ISaveFormat var3 = this.mc.getSaveLoader();
            var3.flushCache();
            var3.deleteWorldDirectory(this.func_146621_a(id));

            try {
               this.func_146627_h();
            } catch (AnvilConverterException var5) {
               logger.error("Couldn't load level list", var5);
            }
         }

         this.mc.displayGuiScreen(this);
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.field_146638_t.drawScreen(mouseX, mouseY, partialTicks);
      this.drawCenteredString(this.fontRendererObj, this.field_146628_f, this.width / 2, 20, 16777215);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public static GuiYesNo func_152129_a(GuiYesNoCallback par1, String par2, int par3) {
      String var3 = I18n.format("selectWorld.deleteQuestion");
      String var4 = "'" + par2 + "' " + I18n.format("selectWorld.deleteWarning");
      String var5 = I18n.format("selectWorld.deleteButton");
      String var6 = I18n.format("gui.cancel");
      return new GuiYesNo(par1, var3, var4, var5, var6, par3);
   }

   public class List extends GuiSlot {
      public List() {
         super(GuiSelectWorld.this.mc, GuiSelectWorld.this.width, GuiSelectWorld.this.height, 32, GuiSelectWorld.this.height - 64, 36);
      }

      @Override
      public int getSize() {
         return GuiSelectWorld.this.field_146639_s.size();
      }

      @Override
      public void elementClicked(int par1, boolean par2, int par3, int par4) {
         GuiSelectWorld.this.field_146640_r = par1;
         boolean var5 = GuiSelectWorld.this.field_146640_r >= 0 && GuiSelectWorld.this.field_146640_r < this.getSize();
         GuiSelectWorld.this.field_146641_z.enabled = var5;
         GuiSelectWorld.this.field_146642_y.enabled = var5;
         GuiSelectWorld.this.field_146630_A.enabled = var5;
         GuiSelectWorld.this.field_146631_B.enabled = var5;
         if (par2 && var5) {
            GuiSelectWorld.this.func_146615_e(par1);
         }
      }

      @Override
      public boolean isSelected(int par1) {
         return par1 == GuiSelectWorld.this.field_146640_r;
      }

      @Override
      public int getContentHeight() {
         return GuiSelectWorld.this.field_146639_s.size() * 36;
      }

      @Override
      public void drawBackground() {
         GuiSelectWorld.this.drawDefaultBackground();
      }

      @Override
      public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
         SaveFormatComparator var8 = (SaveFormatComparator)GuiSelectWorld.this.field_146639_s.get(par1);
         String var9 = var8.getDisplayName();
         if (var9 == null || MathHelper.stringNullOrLengthZero(var9)) {
            var9 = GuiSelectWorld.this.field_146637_u + " " + (par1 + 1);
         }

         String var10 = var8.getFileName();
         var10 = var10 + " (" + GuiSelectWorld.this.field_146633_h.format(new Date(var8.getLastTimePlayed()));
         var10 = var10 + ")";
         String var11 = "";
         if (var8.requiresConversion()) {
            var11 = GuiSelectWorld.this.field_146636_v + " " + var11;
         } else {
            var11 = GuiSelectWorld.this.field_146635_w[var8.getEnumGameType().getID()];
            if (var8.isHardcoreModeEnabled()) {
               var11 = EnumChatFormatting.DARK_RED + I18n.format("gameMode.hardcore") + EnumChatFormatting.RESET;
            }

            if (var8.getCheatsEnabled()) {
               var11 = var11 + ", " + I18n.format("selectWorld.cheats");
            }
         }

         GuiSelectWorld.this.drawString(GuiSelectWorld.this.fontRendererObj, var9, par2 + 2, par3 + 1, 16777215);
         GuiSelectWorld.this.drawString(GuiSelectWorld.this.fontRendererObj, var10, par2 + 2, par3 + 12, 8421504);
         GuiSelectWorld.this.drawString(GuiSelectWorld.this.fontRendererObj, var11, par2 + 2, par3 + 12 + 10, 8421504);
      }
   }
}
