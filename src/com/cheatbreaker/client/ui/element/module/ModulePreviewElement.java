package com.cheatbreaker.client.ui.element.module;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.type.cooldowns.CooldownRenderer;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.element.AbstractScrollableElement;
import com.cheatbreaker.client.ui.module.CBModulePlaceGui;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.ui.util.font.CBFontRenderer;
import com.cheatbreaker.client.util.ClientRef;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ModulePreviewElement extends AbstractModulesGuiElement {
   private AbstractModule module;
   private ModulesGuiButtonElement optionsButton;
   private ModulesGuiButtonElement toggleOrHideFromHud;
   private ModulesGuiButtonElement toggle;
   private AbstractScrollableElement abstractScrollableElement;
   private final CheatBreaker cb;

   public ModulePreviewElement(AbstractScrollableElement parent, AbstractModule module, float f) {
      super(f);
      this.cb = ClientRef.cb;
      this.module = module;
      this.abstractScrollableElement = parent;
      CBFontRenderer var4 = this.cb.playBold18px;
      CBFontRenderer var5 = this.cb.playRegular16px;
      this.optionsButton = new ModulesGuiButtonElement(
         var4,
         (AbstractScrollableElement)null,
         "Options",
         this.x + 4,
         this.width + this.height - 20,
         this.x + this.y - 4,
         this.width + this.height - 6,
         -12418828,
         f
      );
      this.toggleOrHideFromHud = new ModulesGuiButtonElement(
         var5,
         (AbstractScrollableElement)null,
         module.getGuiAnchor() == null ? (module.isRenderHud() ? "Disable" : "Enable") : (module.isRenderHud() ? "Hide from HUD" : "Add to HUD"),
         this.x + 4,
         this.width + this.height - 38,
         this.x + this.y / 2 - 2,
         this.width + this.height - 24,
         module.isRenderHud() ? -5756117 : -13916106,
         f
      );
      this.toggleOrHideFromHud.method_648(module != this.cb.getModuleManager().minmap && module != this.cb.getModuleManager().notifications);
      this.toggle = new ModulesGuiButtonElement(
         var5,
         (AbstractScrollableElement)null,
         module.isIsEditable() ? "Disable" : "Enable",
         this.x + this.y / 2 + 2,
         this.width + this.height - 38,
         this.x + this.y - 4,
         this.width + this.height - 24,
         module.isIsEditable() ? -5756117 : -13916106,
         f
      );
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      if (this.module.isIsEditable()) {
         Gui.drawRect((float)this.x, (float)this.width, (float)(this.x + this.y), (float)(this.width + this.height), -13916106);
      } else {
         Gui.drawRect((float)this.x, (float)this.width, (float)(this.x + this.y), (float)(this.width + this.height), -1347374928);
      }

      CBFontRenderer var4 = this.cb.playBold18px;
      GL11.glPushMatrix();
      byte var5 = 0;
      byte var6 = 0;
      if (this.module == this.cb.getModuleManager().armourStatus) {
         var5 = -10;
         String var7 = "329/329";
         float var8 = (float)Minecraft.getMinecraft().fontRendererObj.getStringWidth(var7);
         float var10 = (float)((int)((float)(this.x + 1 + this.y / 2) - var8 / 2.0F));
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var7, var10, (float)(this.width + this.height / 2 - 18), -1);
      } else if (this.module == this.cb.getModuleManager().potionStatus) {
         var6 = -30;
         float var21 = (float)(this.x + 8 + this.y / 2 - 20);
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("Speed II", var21, (float)(this.width + this.height / 2 - 36), -1);
         var21 = (float)(this.x + 8 + this.y / 2 - 20);
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("0:42", var21, (float)(this.width + this.height / 2 - 26), -1);
      } else if (this.module == this.cb.getModuleManager().scoreboard) {
         Gui.drawRect(
            (float)(this.x + 20),
            (float)(this.width + this.height / 2 - 44),
            (float)(this.x + this.y - 20),
            (float)(this.width + this.height / 2 - 6),
            1862270976
         );
         int var9 = this.x + this.y / 2;
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("Score", var9, this.width + this.height / 2 - 40, -1);
         float var10002 = (float)(this.x + 24);
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("Steve", var10002, (float)(this.width + this.height / 2 - 28), -1);
         var10002 = (float)(this.x + 24);
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("Alex", var10002, (float)(this.width + this.height / 2 - 18), -1);
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawStringWithShadow(EnumChatFormatting.RED + "0", this.x + this.y - 26, this.width + this.height / 2 - 18, -1);
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawStringWithShadow(EnumChatFormatting.RED + "1", this.x + this.y - 26, this.width + this.height / 2 - 28, -1);
      } else if (this.module == this.cb.getModuleManager().tabEditorModule) {
         Gui.drawRect(
            (float)(this.x + 20),
            (float)(this.width + this.height / 2 - 44),
            (float)(this.x + this.y - 20),
            (float)(this.width + this.height / 2 - 7),
            1862270976
         );
         Gui.drawRect(
            (float)(this.x + 21),
            (float)(this.width + this.height / 2 - 43),
            (float)(this.x + this.y - 21),
            (float)(this.width + this.height / 2 - 35),
            553648127
         );
         Gui.drawRect(
            (float)(this.x + 21),
            (float)(this.width + this.height / 2 - 34),
            (float)(this.x + this.y - 21),
            (float)(this.width + this.height / 2 - 26),
            553648127
         );
         Gui.drawRect(
            (float)(this.x + 21),
            (float)(this.width + this.height / 2 - 25),
            (float)(this.x + this.y - 21),
            (float)(this.width + this.height / 2 - 17),
            553648127
         );
         Gui.drawRect(
            (float)(this.x + 21),
            (float)(this.width + this.height / 2 - 16),
            (float)(this.x + this.y - 21),
            (float)(this.width + this.height / 2 - 8),
            553648127
         );
         String var11 = Minecraft.getMinecraft().fontRendererObj.getStringWidth(Minecraft.getMinecraft().getSession().getUsername()) > 61
            ? "Player"
            : Minecraft.getMinecraft().getSession().getUsername();
         float var39 = (float)(this.x + 21);
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var11, var39, (float)(this.width + this.height / 2 - 43), -1);
         var39 = (float)(this.x + 21);
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("Steve", var39, (float)(this.width + this.height / 2 - 34), -1);
         var39 = (float)(this.x + 21);
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("Alex", var39, (float)(this.width + this.height / 2 - 25), -1);
         var39 = (float)(this.x + 21);
         Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow("Notch", var39, (float)(this.width + this.height / 2 - 16), -1);
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawStringWithShadow(
               EnumChatFormatting.GREEN + "15",
               (float)(this.x + this.y - 21 - Minecraft.getMinecraft().fontRendererObj.getStringWidth("15")),
               (float)(this.width + this.height / 2 - 43),
               -1
            );
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawStringWithShadow(
               EnumChatFormatting.GREEN + "75",
               (float)(this.x + this.y - 21 - Minecraft.getMinecraft().fontRendererObj.getStringWidth("75")),
               (float)(this.width + this.height / 2 - 34),
               -1
            );
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawStringWithShadow(
               EnumChatFormatting.YELLOW + "155",
               (float)(this.x + this.y - 21 - Minecraft.getMinecraft().fontRendererObj.getStringWidth("155")),
               (float)(this.width + this.height / 2 - 25),
               -1
            );
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawStringWithShadow(
               EnumChatFormatting.YELLOW + "250",
               (float)(this.x + this.y - 21 - Minecraft.getMinecraft().fontRendererObj.getStringWidth("250")),
               (float)(this.width + this.height / 2 - 16),
               -1
            );
      } else if (this.module == this.cb.getModuleManager().nametagModule) {
         int var25 = Minecraft.getMinecraft().fontRendererObj.getStringWidth(Minecraft.getMinecraft().getSession().getUsername());
         String var12 = var25 > 94 ? "Steve" : Minecraft.getMinecraft().getSession().getUsername();
         var25 = Minecraft.getMinecraft().fontRendererObj.getStringWidth(var12);
         Gui.drawRect(
            (float)(this.x + this.y / 2 - var25 / 2 - 9),
            (float)(this.width + this.height / 2 - 33),
            (float)(this.x + this.y / 2 + var25 / 2 + 9),
            (float)(this.width + this.height / 2 - 24),
            1862270976
         );
         int var19 = this.x + this.y / 2;
         Minecraft.getMinecraft()
            .fontRendererObj
            .drawString(
               var12,
               (float)(var19 - Minecraft.getMinecraft().fontRendererObj.getStringWidth(var12) / 2 + 8),
               (float)(this.width + this.height / 2 - 32),
               -1,
               false
            );
         RenderUtil.method_501(
            new ResourceLocation("client/logo_nametag.png"),
            (float)(this.x + this.y / 2 - var25 / 2 - 8),
            (float)(this.width + this.height / 2 - 32),
            13.0F,
            7.0F
         );
      } else if (this.module == this.cb.getModuleManager().crosshairModule) {
         GL11.glScalef(2.0F, 2.0F, 0.0F);
         float var27 = 6.0F;
         float var32 = 4.0F;
         float var13 = 2.0F;
         float var14 = (float)(this.x + this.y / 2) / 2.0F;
         float var15 = (float)(this.width + this.height / 2 - 27) / 2.0F;
         Gui.drawBoxWithOutLine(var14 - var32 - var27, var15 - var13 / 2.0F, var14 - var32, var15 + var13 / 2.0F, 0.5F, -1358954496, -1);
         Gui.drawBoxWithOutLine(var14 + var32, var15 - var13 / 2.0F, var14 + var32 + var27, var15 + var13 / 2.0F, 0.5F, -1358954496, -1);
         Gui.drawBoxWithOutLine(var14 - var13 / 2.0F, var15 - var32 - var27, var14 + var13 / 2.0F, var15 - var32, 0.5F, -1358954496, -1);
         Gui.drawBoxWithOutLine(var14 - var13 / 2.0F, var15 + var32, var14 + var13 / 2.0F, var15 + var32 + var27, 0.5F, -1358954496, -1);
         GL11.glScalef(1.0F, 1.0F, 0.0F);
      }

      if (this.module == this.cb.getModuleManager().cooldowns) {
         CooldownRenderer var28 = new CooldownRenderer("EnderPearl", 368, 9000L);
         float var23 = (float)(this.x + this.y / 2 - 18);
         var28.method_595(this.cb.getModuleManager().cooldowns.colorTheme, var23, (float)(this.width + this.height / 2 - 26 - 18), -1);
      } else if ((this.module.getPreviewType() == null || this.module.getPreviewType() == AbstractModule.PreviewType.TEXT)
         && this.module != this.cb.getModuleManager().scoreboard
         && this.module != this.cb.getModuleManager().crosshairModule
         && this.module != this.cb.getModuleManager().enchantGlintModule
         && this.module != this.cb.getModuleManager().tabEditorModule
         && this.module != this.cb.getModuleManager().nametagModule) {
         String var16 = "";
         float var18;
         if (this.module.getPreviewType() == null) {
            var18 = 2.0F;

            for (String var36 : this.module.getName().split(" ")) {
               String var37 = var36.substring(0, 1);
               var16 = var16 + (Objects.equals(var16, "") ? var37 : var37.toLowerCase());
            }
         } else {
            var18 = this.module.getPreviewLabelSize();
            var16 = this.module.getPreviewLabel();
         }

         GL11.glScalef(var18, var18, var18);
         float var31 = (float)Minecraft.getMinecraft().fontRendererObj.getStringWidth(var16) * var18;
         if (this.module.getPreviewType() == null) {
            int var20 = (int)(((float)(this.x + 1 + this.y / 2) - var31 / 2.0F) / var18);
            Minecraft.getMinecraft().fontRendererObj.drawString(var16, var20, (int)((float)(this.width + this.height / 2 - 32) / var18), -13750738);
         } else {
            float var24 = (float)((int)(((float)(this.x + 1 + this.y / 2) - var31 / 2.0F) / var18));
            float var34 = (float)((int)((float)(this.width + this.height / 2 - 32) / var18));
            Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(var16, var24, var34, -1);
         }
      } else if (this.module.getPreviewType() == AbstractModule.PreviewType.RESOURCE) {
         float var29 = this.module.getPreviewIconHeight();
         float var17 = this.module.getPreviewIconWidth();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderUtil.method_501(
            this.module.getPreviewIcon(),
            (float)(this.x + this.y / 2) - var29 / 2.0F + (float)var6,
            (float)(this.width + var5 + this.height / 2 - 26) - var17 / 2.0F,
            var29,
            var17
         );
      }

      GL11.glPopMatrix();
      var4.drawCenteredString(this.module.getName(), (float)(this.x + this.y / 2) - 0.5F, (float)(this.width + this.height / 2 - 4 + 1), 1593835520);
      var4.drawCenteredString(this.module.getName(), (float)(this.x + this.y / 2) - 1.5F, (float)(this.width + this.height / 2 - 4), -1);
      this.toggle.displayString = this.module.isIsEditable() ? "Disable" : "Enable";
      this.toggle.yOffset = this.yOffset;
      this.toggle.field_33 = this.module.isIsEditable() ? -5756117 : -13916106;
      this.toggleOrHideFromHud.displayString = this.module.getGuiAnchor() == null
         ? (this.module.isRenderHud() && this.module.isIsEditable() ? "Disable" : "Enable")
         : (this.module.isRenderHud() && this.module.isIsEditable() ? "Hide from HUD" : "Add to HUD");
      this.toggleOrHideFromHud.field_33 = this.module.isRenderHud() && this.module.isIsEditable() ? -5756117 : -13916106;
      this.optionsButton.setDimensions(this.x + 4, this.width + this.height - 20, this.y - 8, 16);
      this.optionsButton.yOffset = this.yOffset;
      this.optionsButton.handleDrawElement(mouseX, mouseY, partialTicks);
      this.toggleOrHideFromHud
         .setDimensions(
            this.x + 4,
            this.width + this.height - 38,
            this.module.enabled ? this.y - 8 : this.y / 2 + 2,
            this.width + this.height - 24 - (this.width + this.height - 38)
         );
      this.toggleOrHideFromHud.yOffset = this.yOffset;
      this.toggleOrHideFromHud.handleDrawElement(mouseX, mouseY, partialTicks);
      if (!this.module.enabled) {
         this.toggle
            .setDimensions(
               this.x + this.y / 2 + 8, this.width + this.height - 38, this.y / 2 - 12, this.width + this.height - 24 - (this.width + this.height - 38)
            );
         this.toggle.handleDrawElement(mouseX, mouseY, partialTicks);
      }
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      if (this.optionsButton.isMouseInside(mouseX, mouseY)) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         ((ModuleListElement)CBModulesGui.instance.abstractScrollableElement3).field_678 = false;
         ((ModuleListElement)CBModulesGui.instance.abstractScrollableElement3).scrollable = this.abstractScrollableElement;
         ((ModuleListElement)CBModulesGui.instance.abstractScrollableElement3).module = this.module;
         CBModulesGui.instance.currentScrollableElement = CBModulesGui.instance.abstractScrollableElement3;
      } else if (!this.module.enabled && this.toggle.isMouseInside(mouseX, mouseY)) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.module.setState(!this.module.isIsEditable());
         this.toggle.displayString = this.module.isIsEditable() ? "Disable" : "Enable";
         this.toggle.field_33 = this.module.isIsEditable() ? -5756117 : -13916106;
         if (this.module.isIsEditable()) {
            this.applyDefaultColor();
            this.module.setState(true);
         }
      } else if (this.toggleOrHideFromHud.field_35 && this.toggleOrHideFromHud.isMouseInside(mouseX, mouseY)) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         if (!this.module.isIsEditable()) {
            this.module.setRenderHud(true);
            this.applyDefaultColor();
            if (this.module.getGuiAnchor() == null) {
               this.module.setState(true);
            } else {
               Minecraft.getMinecraft().displayGuiScreen(new CBModulePlaceGui(CBModulesGui.instance, this.module));
            }
         } else {
            this.module.setRenderHud(!this.module.isRenderHud());
            if (this.module.isRenderHud()) {
               this.applyDefaultColor();
               if (this.module.getGuiAnchor() == null) {
                  this.module.setState(true);
               } else {
                  Minecraft.getMinecraft().displayGuiScreen(new CBModulePlaceGui(CBModulesGui.instance, this.module));
               }
            } else if (this.module.enabled && this.module.isIsEditable()) {
               this.module.setState(false);
            }
         }

         this.toggleOrHideFromHud.displayString = this.module.getGuiAnchor() == null
            ? (this.module.isRenderHud() && this.module.isIsEditable() ? "Disable" : "Enable")
            : (this.module.isRenderHud() && this.module.isIsEditable() ? "Hide from HUD" : "Add to HUD");
         this.toggleOrHideFromHud.field_33 = this.module.isRenderHud() && this.module.isIsEditable() ? -5756117 : -13916106;
      }
   }

   private void applyDefaultColor() {
      if (this.module != this.cb.getModuleManager().directionHud
         && this.module != this.cb.getModuleManager().enchantGlintModule
         && this.module != this.cb.getModuleManager().crosshairModule
         && this.module != this.cb.getModuleManager().tabEditorModule
         && this.module != this.cb.getModuleManager().scoreboard
         && this.module != this.cb.getModuleManager().hitColor
         && this.module != this.cb.getModuleManager().blockOverlayModule
         && this.module != this.cb.getModuleManager().keyModModule
         && this.module != this.cb.getModuleManager().bossBar) {
         for (Setting var2 : this.module.getSettingsList()) {
            if (var2.getType() == Setting.Type.INT
               && var2.getLabel().toLowerCase().contains("color")
               && !var2.getLabel().toLowerCase().contains("background")
               && !var2.getLabel().toLowerCase().contains("border")
               && !var2.getLabel().toLowerCase().contains("pressed")
               && !var2.getLabel().toLowerCase().contains("amount")) {
               Minecraft.getMinecraft()
                  .getSoundHandler()
                  .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               var2.setValue(this.cb.getGlobalSettings().defaultColor.getValue());
            }
         }
      }
   }
}
