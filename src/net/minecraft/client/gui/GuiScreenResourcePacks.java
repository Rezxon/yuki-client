package net.minecraft.client.gui;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.custom.FPNav;
import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.ResourcePackListEntry;
import net.minecraft.client.resources.ResourcePackListEntryDefault;
import net.minecraft.client.resources.ResourcePackListEntryFound;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;

public class GuiScreenResourcePacks extends GuiScreen {
   private static final Logger logger = LogManager.getLogger();
   private GuiScreen field_146965_f;
   private List list;
   private List field_146969_h;
   private List list2;
   private List field_146966_g;
   private GuiResourcePackAvailable field_146970_i;
   private GuiResourcePackSelected field_146967_r;
   private GuiTextField guiTextField;
   private boolean field_941;
   private GuiButton guiButton;
   private GuiButton guiButton2;
   private GuiButton guiButton3;
   private GuiOptionButton guiOptionButton;

   public GuiScreenResourcePacks(GuiScreen par1) {
      this.field_146965_f = par1;
   }

   @Override
   public void s_() {
      this.field_941 = false;
      this.buttonList.add(new GuiOptionButton(2, this.width / 2 - 154, this.height - 48, I18n.format("resourcePack.openFolder")));
      this.buttonList.add(this.guiOptionButton = new GuiOptionButton(1, this.width / 2 + 4, this.height - 48, I18n.format("gui.done")));
      this.list = new ArrayList();
      this.field_146969_h = new ArrayList();
      this.guiOptionButton.enabled = false;
      ResourcePackRepository var2 = this.mc.getResourcePackRepository();
      new GuiScreenResourcePacks.PackListLoaderThread(var2, this).start();

      try {
         this.field_146969_h.add(new ResourcePackListEntryDefault(this));
      } catch (Exception var4) {
         var4.printStackTrace();
      }

      this.field_146970_i = new GuiResourcePackAvailable(this.mc, 200, this.height - 26, this.list);
      this.field_146970_i.setSlotXBoundsFromLeft(this.width / 2 - 4 - 200);
      this.field_146970_i.registerScrollButtons(7, 8);
      this.field_146967_r = new GuiResourcePackSelected(this.mc, 200, this.height - 46, this.field_146969_h);
      this.field_146967_r.setSlotXBoundsFromLeft(this.width / 2 + 4);
      this.field_146967_r.registerScrollButtons(7, 8);
      this.guiTextField = new GuiTextField(this.fontRendererObj, this.width / 2 - 204, this.height - 70, 200, 18);
      this.buttonList
         .add(
            this.guiButton = new GuiOptionButton(
               100,
               this.width / 2 + 4,
               this.height - 71,
               114,
               20,
               "Clear Glass: " + (String)CheatBreaker.getInstance().getGlobalSettings().clearGlass.getValue()
            )
         );
      this.buttonList
         .add(
            this.guiButton2 = new GuiOptionButton(
               101,
               this.width / 2 + 118,
               this.height - 71,
               86,
               20,
               "Red String: " + ((Boolean)CheatBreaker.getInstance().getGlobalSettings().redString.getValue() ? "ON" : "OFF")
            )
         );
      this.buttonList
         .add(
            this.guiButton3 = new GuiOptionButton(
               102,
               this.width / 2 + 4,
               this.height - 91,
               200,
               20,
               "Background: " + ((Boolean)CheatBreaker.getInstance().getGlobalSettings().transparentBackground2.getValue() ? "Transparent" : "Normal")
            )
         );
   }

   @Override
   public void t_() {
      Keyboard.enableRepeatEvents(false);
   }

   public boolean hasResourcePackEntry(ResourcePackListEntry var1) {
      return this.field_146969_h.contains(var1);
   }

   public List func_146962_b(ResourcePackListEntry par1) {
      return this.hasResourcePackEntry(par1) ? this.field_146969_h : this.list;
   }

   @Override
   public void keyTyped(char var1, int var2) {
      super.keyTyped(var1, var2);
      if (this.field_941) {
         this.guiTextField.textboxKeyTyped(var1, var2);
         String var7 = this.guiTextField.getText();
         if (var7 != null && !var7.isEmpty()) {
            ArrayList var3 = new ArrayList();

            for (Object var5 : this.list2) {
               ResourcePackListEntryFound var6 = (ResourcePackListEntryFound)var5;
               if (var6 != null) {
                  String var8 = var6.func_148312_b();
                  String var9 = var6.func_148311_a();
                  boolean var10 = (var8 != null && var8.toLowerCase().contains(var7.toLowerCase()))
                     || (var9 != null && var9.toLowerCase().contains(var7.toLowerCase()));
                  if (var10) {
                     var3.add(var5);
                  }
               }
            }

            this.field_146970_i.field_148204_l = var3;
         } else {
            this.field_146970_i.field_148204_l = this.list2;
         }
      }

      FPNav.markDirty();
   }

   @Override
   public void updateScreen() {
      this.guiTextField.updateCursorCounter();
   }

   public List func_146964_g() {
      return this.list;
   }

   public List func_146963_h() {
      return this.field_146969_h;
   }

   private boolean method_687() {
      if ((!this.field_146966_g.isEmpty() || this.field_146969_h.isEmpty()) && this.field_146969_h.size() >= this.field_146966_g.size()) {
         for (Object var2 : this.field_146969_h) {
            if (!this.field_146966_g.contains(var2) || this.field_146966_g.indexOf(var2) != this.field_146969_h.indexOf(var2)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.enabled) {
         if (button == this.guiButton) {
            Setting var2 = CheatBreaker.getInstance().getGlobalSettings().clearGlass;

            for (int var3 = 0; var3 < ((String[])var2.method_464()).length; var3++) {
               if (((String[])var2.method_464())[var3].toLowerCase().equalsIgnoreCase((String)var2.getValue())) {
                  if (var3 + 1 >= ((String[])var2.method_464()).length) {
                     var2.setValue(((String[])var2.method_464())[0]);
                  } else {
                     var2.setValue(((String[])var2.method_464())[var3 + 1]);
                     var2.setValue(((String[])var2.method_464())[var3 + 1]);
                  }
                  break;
               }
            }

            this.guiButton.displayString = "Clear Glass: " + (String)var2.getValue();
            this.mc.renderGlobal.loadRenderers();
         }

         if (button == this.guiButton2) {
            Setting var10 = CheatBreaker.getInstance().getGlobalSettings().redString;
            var10.setValue(!(Boolean)var10.getValue());
            this.guiButton2.displayString = "Red String: " + ((Boolean)var10.getValue() ? "ON" : "OFF");
            this.mc.renderGlobal.loadRenderers();
         }

         if (button == this.guiButton3) {
            Setting var11 = CheatBreaker.getInstance().getGlobalSettings().transparentBackground2;
            var11.setValue(!(Boolean)var11.getValue());
            this.guiButton3.displayString = "Background: " + ((Boolean)var11.getValue() ? "TRANSPARENT" : "NORMAL");
            this.mc.renderGlobal.loadRenderers();
            CheatBreaker.getInstance().configManager.write();
         }

         if (button.id == 2) {
            File var12 = this.mc.getResourcePackRepository().getDirResourcepacks();
            String var14 = var12.getAbsolutePath();
            if (Util.getOSType() == Util.EnumOS.OSX) {
               try {
                  logger.info(var14);
                  Runtime.getRuntime().exec(new String[]{"/usr/bin/open", var14});
                  return;
               } catch (IOException var9) {
                  logger.error("Couldn't open file", var9);
               }
            } else if (Util.getOSType() == Util.EnumOS.WINDOWS) {
               String var4 = String.format("cmd.exe /C start \"Open file\" \"%s\"", var14);

               try {
                  Runtime.getRuntime().exec(var4);
                  return;
               } catch (IOException var8) {
                  logger.error("Couldn't open file", var8);
               }
            }

            boolean var17 = false;

            try {
               Class var5 = Class.forName("java.awt.Desktop");
               Object var6 = var5.getMethod("getDesktop").invoke(null);
               var5.getMethod("browse", URI.class).invoke(var6, var12.toURI());
            } catch (Throwable var7) {
               logger.error("Couldn't open link", var7);
               var17 = true;
            }

            if (var17) {
               logger.info("Opening via system class!");
               Sys.openURL("file://" + var14);
            }
         } else if (button.id == 1) {
            if (this.method_687()) {
               ArrayList var13 = Lists.newArrayList();

               for (ResourcePackListEntry var18 : (Iterable<ResourcePackListEntry>)(Iterable)this.field_146969_h) {
                  if (var18 instanceof ResourcePackListEntryFound) {
                     var13.add(((ResourcePackListEntryFound)var18).func_148318_i());
                  }
               }

               Collections.reverse(var13);
               this.mc.getResourcePackRepository().func_148527_a(var13);
               this.mc.gameSettings.resourcePacks.clear();

               for (ResourcePackRepository.Entry var19 : (Iterable<ResourcePackRepository.Entry>)(Iterable)var13) {
                  this.mc.gameSettings.resourcePacks.add(var19.getResourcePackName());
               }

               this.mc.gameSettings.saveOptions();
               this.mc.refreshResources();
               this.field_146966_g.clear();
               this.field_146966_g.addAll(this.field_146969_h);
            }

            this.mc.displayGuiScreen(this.field_146965_f);
         }
      }
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      this.field_146970_i.func_148179_a(mouseX, mouseY, mouseButton);
      this.field_146967_r.func_148179_a(mouseX, mouseY, mouseButton);
      this.guiTextField.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      super.mouseReleased(mouseX, mouseY, state);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      FPNav.tick(this);
      if (this.mc.theWorld != null && (Boolean)CheatBreaker.getInstance().getGlobalSettings().transparentBackground2.getValue()) {
         this.drawDefaultBackground();
      } else {
         this.drawBackground(0);
      }

      this.field_146970_i.drawScreen(mouseX, mouseY, partialTicks);
      if (this.field_146970_i.field_148204_l.isEmpty()) {
         String var4 = this.guiTextField.getText().isEmpty() ? "Discovering resource packs..." : "No resource packs found.";
         this.drawCenteredString(this.fontRendererObj, EnumChatFormatting.GRAY + "" + EnumChatFormatting.ITALIC + var4, this.width / 2 - 100, 60, 16777215);
      }

      this.field_146967_r.drawScreen(mouseX, mouseY, partialTicks);
      this.drawCenteredString(this.fontRendererObj, I18n.format("resourcePack.title"), this.width / 2, 16, 16777215);
      this.drawCenteredString(this.fontRendererObj, I18n.format("resourcePack.folderInfo"), this.width / 2 - 77, this.height - 26, 8421504);
      super.drawScreen(mouseX, mouseY, partialTicks);
      this.guiTextField.drawTextBox();
      if (this.guiTextField.getText().isEmpty() && !this.guiTextField.isFocused()) {
         this.drawString(
            this.fontRendererObj, EnumChatFormatting.GRAY + "" + EnumChatFormatting.ITALIC + "Search...", this.width / 2 - 200, this.height - 65, 16777215
         );
      }

      FPNav.overlay();
   }

   public static List method_691(GuiScreenResourcePacks var0) {
      return var0.list;
   }

   public static List method_692(GuiScreenResourcePacks var0, List var1) {
      return var0.list2 = var1;
   }

   public static List method_689(GuiScreenResourcePacks var0) {
      return var0.list2;
   }

   public static List getField_146969_h(GuiScreenResourcePacks var0) {
      return var0.field_146969_h;
   }

   public static List method_690(GuiScreenResourcePacks var0, List var1) {
      return var0.field_146966_g = var1;
   }

   public static List getField_146966_g(GuiScreenResourcePacks var0) {
      return var0.field_146966_g;
   }

   public static GuiOptionButton method_685(GuiScreenResourcePacks var0) {
      return var0.guiOptionButton;
   }

   public static boolean method_693(GuiScreenResourcePacks var0, boolean var1) {
      return var0.field_941 = var1;
   }

   public class PackListLoaderThread extends Thread {
      public final ResourcePackRepository resourcePackRepository;
      public final GuiScreenResourcePacks this$0_2;

      public PackListLoaderThread(ResourcePackRepository var2, GuiScreenResourcePacks var3) {
         this.resourcePackRepository = var2;
         this.this$0_2 = var3;
      }

      @Override
      public void run() {
         this.resourcePackRepository.updateRepositoryEntriesAll();
         ArrayList var1 = Lists.newArrayList(this.resourcePackRepository.getRepositoryEntriesAll());
         var1.removeAll(this.resourcePackRepository.getRepositoryEntries());

         for (ResourcePackRepository.Entry var3 : (Iterable<ResourcePackRepository.Entry>)(Iterable)var1) {
            GuiScreenResourcePacks.method_691(GuiScreenResourcePacks.this).add(new ResourcePackListEntryFound(this.this$0_2, var3));
         }

         GuiScreenResourcePacks.method_692(GuiScreenResourcePacks.this, new ArrayList());
         GuiScreenResourcePacks.method_689(GuiScreenResourcePacks.this).addAll(GuiScreenResourcePacks.method_691(GuiScreenResourcePacks.this));

         for (ResourcePackRepository.Entry var5 : (Iterable<ResourcePackRepository.Entry>)(Iterable)Lists.reverse(this.resourcePackRepository.getRepositoryEntries())) {
            GuiScreenResourcePacks.getField_146969_h(GuiScreenResourcePacks.this)
               .add(
                  Math.max(0, GuiScreenResourcePacks.getField_146969_h(GuiScreenResourcePacks.this).size() - 1),
                  new ResourcePackListEntryFound(this.this$0_2, var5)
               );
         }

         GuiScreenResourcePacks.method_690(GuiScreenResourcePacks.this, new ArrayList());
         GuiScreenResourcePacks.getField_146966_g(GuiScreenResourcePacks.this).addAll(GuiScreenResourcePacks.getField_146969_h(GuiScreenResourcePacks.this));
         GuiScreenResourcePacks.method_685(GuiScreenResourcePacks.this).enabled = true;
         GuiScreenResourcePacks.method_693(GuiScreenResourcePacks.this, true);
         FPNav.markDirty();
      }
   }
}
