package com.cheatbreaker.client.ui.element.profile;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Profile;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.element.AbstractScrollableElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.module.CBProfileCreateGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import java.io.File;
import java.util.Collections;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ProfileElement extends AbstractModulesGuiElement {
   private final int field_408;
   public final Profile profile;
   private final AbstractScrollableElement parent;
   private int field_409 = 0;
   private final ResourceLocation resourceLocation = new ResourceLocation("client/icons/delete-64.png");
   private final ResourceLocation deleteIcon = new ResourceLocation("client/icons/checkmark-64.png");
   private ResourceLocation arrowIcon = new ResourceLocation("client/icons/right.png");
   private ResourceLocation pencilIcon = new ResourceLocation("client/icons/pencil-64.png");

   public ProfileElement(AbstractScrollableElement parent, int n, Profile profile, float f) {
      super(f);
      this.parent = parent;
      this.field_408 = n;
      this.profile = profile;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      boolean var4 = mouseX > this.x + 12 && this.isMouseInside(mouseX, mouseY);
      byte var5 = 75;
      Gui.drawRect((float)this.x, (float)(this.width + this.height - 1), (float)(this.x + this.y), (float)(this.width + this.height), 791621423);
      if (var4) {
         if (this.field_409 < var5) {
            float var6 = CBModulesGui.getSmoothFloat((float)790);
            this.field_409 = (int)((float)this.field_409 + var6);
            if (this.field_409 > var5) {
               this.field_409 = var5;
            }
         }
      } else if (this.field_409 > 0) {
         float var12 = CBModulesGui.getSmoothFloat((float)790);
         if ((float)this.field_409 - var12 < 0.0F) {
            this.field_409 = 0;
         } else {
            this.field_409 = (int)((float)this.field_409 - var12);
         }
      }

      if (this.field_409 > 0) {
         float var13 = (float)this.field_409 / (float)var5 * (float)100;
         Gui.drawRect(
            (float)(this.x + 12),
            (float)((int)((float)this.width + ((float)this.height - (float)this.height * var13 / (float)100))),
            (float)(this.x + this.y - (this.profile.isEditable() ? 0 : 30)),
            (float)(this.width + this.height),
            this.field_408
         );
      }

      boolean var14 = (float)mouseX > (float)this.x * this.scale
         && (float)mouseX < (float)(this.x + 12) * this.scale
         && (float)mouseY >= (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY <= (float)(this.width + this.height / 2 + this.yOffset) * this.scale;
      boolean var7 = (float)mouseX > (float)this.x * this.scale
         && (float)mouseX < (float)(this.x + 12) * this.scale
         && (float)mouseY > (float)(this.width + this.height / 2 + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + this.height + this.yOffset) * this.scale;
      GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.1919192F * 1.8236842F);
      float var8 = 6.571429F * 0.38043478F;
      if (!this.profile.isEditable()) {
         boolean var9 = false;
         boolean var10 = false;
         ProfilesListElement var11 = (ProfilesListElement)this.parent;
         if (var11.list.indexOf(this) != 0 && var11.list.indexOf(this) > 1) {
            var9 = true;
            GL11.glPushMatrix();
            if (var14) {
               GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.14444444F * 4.5F);
            }

            GL11.glTranslatef((float)(this.x + 6) - var8, (float)this.width + (float)7, 0.0F);
            GL11.glRotatef((float)-90, 0.0F, 0.0F, 1.0F);
            RenderUtil.drawIcon(this.arrowIcon, var8, (float)-1, 0.0F);
            GL11.glPopMatrix();
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0952381F * 0.3195652F);
         }

         if (var11.list.indexOf(this) != var11.list.size() - 1) {
            var10 = true;
            GL11.glPushMatrix();
            if (var7) {
               GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.2112676F * 0.5366279F);
            }

            GL11.glTranslatef((float)(this.x + 6) + var8, (float)this.width + (float)7, 0.0F);
            GL11.glRotatef((float)90, 0.0F, 0.0F, 1.0F);
            RenderUtil.drawIcon(this.arrowIcon, var8, 2.0F, 0.0F);
            GL11.glPopMatrix();
         }

         if (!var9 && !var10) {
            RenderUtil.drawIcon(this.arrowIcon, 1.173913F * 2.1296296F, (float)(this.x + 4), (float)this.width + (float)6);
         }
      } else {
         RenderUtil.drawIcon(this.arrowIcon, 6.6666665F * 0.375F, (float)(this.x + 4), (float)this.width + (float)6);
      }

      if (CheatBreaker.getInstance().activeProfile == this.profile) {
         CheatBreaker.getInstance()
            .playBold18px
            .drawString(this.profile.getName().toUpperCase(), (float)this.x + (float)16, (float)(this.width + 3), -818991313);
      } else {
         CheatBreaker.getInstance()
            .playRegular14px
            .drawString(this.profile.getName().toUpperCase(), (float)this.x + (float)16, (float)this.width + 3.9545455F * 0.88505745F, -818991313);
      }

      if (CheatBreaker.getInstance().activeProfile == this.profile) {
         CheatBreaker.getInstance()
            .playRegular16px
            .drawString(
               " (Active)",
               (float)this.x + (float)17 + (float)CheatBreaker.getInstance().playBold18px.getStringWidth(this.profile.getName().toUpperCase()),
               (float)this.width + (float)4,
               1865363247
            );
      }

      if (!this.profile.isEditable()) {
         boolean var15 = (float)mouseX > (float)(this.x + this.y - 30) * this.scale
            && (float)mouseX < (float)(this.x + this.y - 13) * this.scale
            && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
            && (float)mouseY < (float)(this.width + this.height + this.yOffset) * this.scale;
         GL11.glColor4f(
            var15 ? 0.0F : 1.1707317F * 0.21354167F,
            var15 ? 0.0F : 0.101648346F * 2.4594595F,
            var15 ? 0.48876402F * 1.0229886F : 0.5647059F * 0.4427083F,
            0.5675676F * 1.145238F
         );
         RenderUtil.drawIcon(this.pencilIcon, (float)5, (float)(this.x + this.y - 26), (float)this.width + 5.1916666F * 0.6741573F);
         boolean var16 = (float)mouseX > (float)(this.x + this.y - 17) * this.scale
            && (float)mouseX < (float)(this.x + this.y - 2) * this.scale
            && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
            && (float)mouseY < (float)(this.width + this.height + this.yOffset) * this.scale;
         GL11.glColor4f(
            var16 ? 1.4181818F * 0.5641026F : 0.96875F * 0.2580645F,
            var16 ? 0.0F : 0.17553192F * 1.4242424F,
            var16 ? 0.0F : 15.250001F * 0.016393442F,
            0.44444445F * 1.4625F
         );
         RenderUtil.drawIcon(this.resourceLocation, (float)5, (float)(this.x + this.y - 13), (float)this.width + 0.7653061F * 4.5733333F);
      }
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      boolean var4 = (float)mouseX > (float)(this.x + this.y - 17) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 2) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + this.height + this.yOffset) * this.scale;
      boolean var5 = (float)mouseX > (float)(this.x + this.y - 30) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 13) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + this.height + this.yOffset) * this.scale;
      boolean var6 = (float)mouseX > (float)this.x * this.scale
         && (float)mouseX < (float)(this.x + 12) * this.scale
         && (float)mouseY >= (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY <= (float)(this.width + this.height / 2 + this.yOffset) * this.scale;
      boolean var7 = (float)mouseX > (float)this.x * this.scale
         && (float)mouseX < (float)(this.x + 12) * this.scale
         && (float)mouseY > (float)(this.width + this.height / 2 + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + this.height + this.yOffset) * this.scale;
      ProfilesListElement var8 = (ProfilesListElement)this.parent;
      if (this.profile.isEditable() || !var6 && !var7) {
         if (!this.profile.isEditable() && var4) {
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            if (CheatBreaker.getInstance().activeProfile == this.profile) {
               CheatBreaker.getInstance().activeProfile = CheatBreaker.getInstance().profiles.get(0);
               CheatBreaker.getInstance().configManager.readProfile(CheatBreaker.getInstance().activeProfile.getName());
               CheatBreaker.getInstance().getModuleManager().keyStrokes.initialize();
            }

            if (!this.profile.isEditable()) {
               File var10 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "config" + File.separator + "client" + File.separator + "profiles");
               File var9;
               if (!var10.exists() && !var10.mkdirs()) {
                  var9 = null;
               } else {
                  var9 = new File(var10 + File.separator + this.profile.getName().toLowerCase() + ".cfg");
               }

               if (var9.exists() && var9.delete()) {
                  CheatBreaker.getInstance().profiles.removeIf(par1 -> par1 == this.profile);
                  var8.list.removeIf(par1 -> par1 == this);
               }
            }
         } else if (!this.profile.isEditable() && var5) {
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            Minecraft.getMinecraft()
               .displayGuiScreen(new CBProfileCreateGui(this.profile, CBModulesGui.instance, (ProfilesListElement)this.parent, this.field_408, this.scale));
         } else if (CheatBreaker.getInstance().activeProfile != this.profile) {
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            CheatBreaker.getInstance().configManager.writeProfile(CheatBreaker.getInstance().activeProfile.getName());
            CheatBreaker.getInstance().activeProfile = this.profile;
            CheatBreaker.getInstance().configManager.readProfile(CheatBreaker.getInstance().activeProfile.getName());
            CheatBreaker.getInstance().getModuleManager().keyStrokes.initialize();
         }
      } else {
         if (var6 && ((ProfilesListElement)this.parent).list.indexOf(this) != 0 && ((ProfilesListElement)this.parent).list.indexOf(this) > 1) {
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            this.profile.index = var8.list.indexOf(this) - 1;
            var8.list.get(var8.list.indexOf(this) - 1).profile.index = var8.list.indexOf(this);
            Collections.swap(var8.list, var8.list.indexOf(this), var8.list.indexOf(this) - 1);
         }

         if (var7 && var8.list.indexOf(this) != var8.list.size() - 1) {
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            this.profile.index = var8.list.indexOf(this) + 1;
            var8.list.get(var8.list.indexOf(this) + 1).profile.index = var8.list.indexOf(this);
            Collections.swap(var8.list, var8.list.indexOf(this), var8.list.indexOf(this) + 1);
         }
      }
   }
}
