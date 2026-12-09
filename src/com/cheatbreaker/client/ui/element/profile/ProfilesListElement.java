package com.cheatbreaker.client.ui.element.profile;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Profile;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.element.AbstractScrollableElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.module.CBProfileCreateGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ProfilesListElement extends AbstractScrollableElement {
   private final int field_406;
   public final List<ProfileElement> list;
   private final ResourceLocation plusIcon = new ResourceLocation("client/icons/plus-64.png");

   public ProfilesListElement(float f, int n, int n2, int n3, int n4) {
      super(f, n, n2, n3, n4);
      this.field_406 = -12418828;
      this.list = new ArrayList<>();
      this.method_161();
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      RenderUtil.method_494((double)this.x, (double)this.width, (double)(this.x + this.y), (double)(this.width + this.height + 2), (double)8, -657931);
      this.preDraw(mouseX, mouseY);
      this.field_57 = 15;

      for (int var4 = 0; var4 < this.list.size(); var4++) {
         ProfileElement var5 = this.list.get(var4);
         var5.setDimensions(this.x + 4, this.width + 4 + var4 * 18, this.y - 12, 18);
         var5.yOffset = this.field_56;
         var5.handleDrawElement(mouseX, mouseY, partialTicks);
         this.field_57 = this.field_57 + var5.getHeight();
      }

      boolean var6 = (float)mouseX > (float)(this.x + this.y - 92) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 6) * this.scale
         && (float)mouseY > (float)(this.width + this.field_57 - 10 + this.field_56) * this.scale
         && (float)mouseY < (float)(this.width + this.field_57 + 3 + this.field_56) * this.scale;
      GL11.glColor4f(
         var6 ? 0.0F : 0.22590362F * 1.1066667F,
         var6 ? 1.4117647F * 0.56666666F : 1.3333334F * 0.1875F,
         var6 ? 0.0F : 0.14423077F * 1.7333333F,
         1.7058823F * 0.38103446F
      );
      RenderUtil.drawIcon(this.plusIcon, 3.4435484F * 1.0163934F, (float)(this.x + this.y - 15), (float)(this.width + this.field_57) - 0.6506024F * 9.990741F);
      String var7 = (var6 ? "(COPIES CURRENT PROFILE) " : "") + "ADD NEW PROFILE";
      CheatBreaker.getInstance()
         .ubuntuMedium16px
         .drawString(
            var7,
            (float)(this.x + this.y - 17 - CheatBreaker.getInstance().ubuntuMedium16px.getStringWidth(var7)),
            (float)(this.width + this.field_57) - 64.28571F * 0.11666667F,
            var6 ? 2130738944 : 2130706432
         );
      this.field_57 += 10;
      this.postDraw(mouseX, mouseY);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      for (ProfileElement var5 : this.list) {
         if (var5.isMouseInside(mouseX, mouseY)) {
            var5.handleMouseClick(mouseX, mouseY, button);
            return;
         }
      }

      boolean var6 = (float)mouseX > (float)(this.x + this.y - 92) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 6) * this.scale
         && (float)mouseY > (float)(this.width + this.field_57 - 20 + this.field_56) * this.scale
         && (float)mouseY < (float)(this.width + this.field_57 - 7 + this.field_56) * this.scale;
      if (var6) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         Minecraft.getMinecraft().displayGuiScreen(new CBProfileCreateGui(CBModulesGui.instance, this, this.field_406, this.scale));
      }
   }

   @Override
   public boolean hasSettings(AbstractModule cBModule) {
      return true;
   }

   @Override
   public void handleModuleMouseClick(AbstractModule cBModule) {
   }

   public void method_161() {
      new Thread(() -> {
         this.list.clear();
         File var1 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "config" + File.separator + "client" + File.separator + "profiles");
         if (var1.exists()) {
            for (File var5 : var1.listFiles()) {
               if (var5.getName().endsWith(".cfg")) {
                  Profile var6 = null;

                  for (Profile var8 : CheatBreaker.getInstance().profiles) {
                     if (var5.getName().equals(var8.getName() + ".cfg")) {
                        var6 = var8;
                     }
                  }

                  if (var6 == null) {
                     CheatBreaker.getInstance().profiles.add(new Profile(var5.getName().replace(".cfg", ""), false));
                  }
               }
            }
         }

         for (Profile var10 : CheatBreaker.getInstance().profiles) {
            this.list.add(new ProfileElement(this, this.field_406, var10, this.scale));
         }

         this.list.sort((par1, iIlIlllllIIIlIIllIllIlIlI2) -> {
            if (par1.profile.getName().toLowerCase().equalsIgnoreCase("default")) {
               return 0;
            } else {
               return par1.profile.index < iIlIlllllIIIlIIllIllIlIlI2.profile.index ? -1 : 1;
            }
         });
      }).start();
   }
}
