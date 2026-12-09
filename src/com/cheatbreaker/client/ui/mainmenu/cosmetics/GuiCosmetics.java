package com.cheatbreaker.client.ui.mainmenu.cosmetics;

import com.cheatbreaker.client.ui.mainmenu.GradientTextButton;
import com.cheatbreaker.client.ui.mainmenu.MainMenu;
import com.cheatbreaker.client.ui.mainmenu.MainMenuBase;
import com.cheatbreaker.client.ui.mainmenu.cosmetics.element.CosmeticListElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.cosmetic.Cosmetic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiCosmetics extends MainMenuBase {
   private final List<CosmeticListElement> list = new ArrayList<>();
   private ResourceLocation leftIcon = new ResourceLocation("client/icons/left.png");
   private ResourceLocation rightIcon = new ResourceLocation("client/icons/right.png");
   private final GradientTextButton backButton = new GradientTextButton("BACK");
   private int field_294 = 0;

   public GuiCosmetics() {
      for (Cosmetic o : (Iterable<Cosmetic>)(Iterable)ClientRef.cb.method_332()) {
         this.list.add(new CosmeticListElement(o, 1.0F));
      }
   }

   @Override
   public void drawMenu(float f, float f2) {
      super.drawMenu(f, f2);
      if (!ClientRef.cb.getWebsocket().isOpen()) {
         ClientRef.cb
            .playRegular14px
            .drawCenteredStringWithShadow("Unable to connect to the server.", this.getScaledHeight() / 2.0F, this.getScaledWidth() / 2.0F - 10.0F, -1);
         ClientRef.cb
            .playRegular14px
            .drawCenteredStringWithShadow("Please try again later.", this.getScaledHeight() / 2.0F, this.getScaledWidth() / 2.0F + 4.0F, -1);
         this.backButton.setElementSize(this.getScaledHeight() / 2.0F - 30.0F, this.getScaledWidth() / 2.0F + 28.0F, 60.0F, 12.0F);
         this.backButton.drawElement(f, f2, true);
      } else {
         Gui.drawRect(
            this.getScaledHeight() / 2.0F - 80.0F,
            this.getScaledWidth() / 2.0F - 78.0F,
            this.getScaledHeight() / 2.0F + 80.0F,
            this.getScaledWidth() / 2.0F + 100.0F,
            788529152
         );
         this.backButton.setElementSize(this.getScaledHeight() / 2.0F - 30.0F, this.getScaledWidth() / 2.0F + 105.0F, 60.0F, 12.0F);
         this.backButton.drawElement(f, f2, true);
         if (this.list.isEmpty()) {
            ClientRef.cb
               .playRegular14px
               .drawCenteredString("You don't own any cosmetics.", this.getScaledHeight() / 2.0F, this.getScaledWidth() / 2.0F + 4.0F, -6381922);
         } else {
            float var3 = this.getScaledWidth() / 2.0F - 68.0F;
            float var4 = this.getScaledWidth() / 2.0F + 92.0F;
            float var5 = this.getScaledHeight() / 2.0F + 68.0F;
            float var6 = this.getScaledHeight() / 2.0F + 74.0F;
            ClientRef.cb
               .playBold18px
               .drawCenteredString("Cosmetics (" + this.list.size() + ")", this.getScaledHeight() / 2.0F, this.getScaledWidth() / 2.0F - 90.0F, -1);
            int var7 = 0;
            float var8 = 0.0F;

            for (CosmeticListElement var10 : this.list) {
               var7++;
               if (var7 - 1 >= this.field_294 * 5 && var7 - 1 < (this.field_294 + 1) * 5) {
                  var10.setDimensions((int)this.getScaledHeight() / 2 - 76, (int)(this.getScaledWidth() / 2.0F - 72.0F + var8), 152, var10.getHeight());
                  var10.handleDrawElement((int)f, (int)f2, 1.0F);
                  var8 += (float)var10.getHeight();
               }
            }

            if (this.list.size() > 5) {
               boolean var11 = f > this.getScaledHeight() / 2.0F - 40.0F
                  && f < this.getScaledHeight() / 2.0F - 1.0F
                  && f2 > this.getScaledWidth() / 2.0F + 80.0F
                  && f2 < this.getScaledWidth() / 2.0F + 100.0F;
               GL11.glColor4f(0.0F, 0.0F, 0.0F, var11 ? 0.45F : 0.25F);
               RenderUtil.drawIcon(this.leftIcon, 4.0F, this.getScaledHeight() / 2.0F - 10.0F, this.getScaledWidth() / 2.0F + 84.0F);
               boolean var12 = f > this.getScaledHeight() / 2.0F + 1.0F
                  && f < this.getScaledHeight() / 2.0F + 40.0F
                  && f2 > this.getScaledWidth() / 2.0F + 80.0F
                  && f2 < this.getScaledWidth() / 2.0F + 100.0F;
               GL11.glColor4f(0.0F, 0.0F, 0.0F, var12 ? 0.45F : 0.25F);
               RenderUtil.drawIcon(this.rightIcon, 4.0F, this.getScaledHeight() / 2.0F + 10.0F, this.getScaledWidth() / 2.0F + 84.0F);
            }
         }
      }
   }

   @Override
   public void onMouseClicked(float f, float f2, int n) {
      super.onMouseClicked(f, f2, n);
      if (this.backButton.isMouseInside(f, f2)) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.displayGuiScreen(new MainMenu());
      } else {
         if (this.list.size() > 5) {
            boolean var4 = f > this.getScaledHeight() / 2.0F - 40.0F
               && f < this.getScaledHeight() / 2.0F - 1.0F
               && f2 > this.getScaledWidth() / 2.0F + 80.0F
               && f2 < this.getScaledWidth() / 2.0F + 100.0F;
            boolean var5 = f > this.getScaledHeight() / 2.0F + 1.0F
               && f < this.getScaledHeight() / 2.0F + 40.0F
               && f2 > this.getScaledWidth() / 2.0F + 80.0F
               && f2 < this.getScaledWidth() / 2.0F + 100.0F;
            if (this.field_294 > 0 && var4) {
               this.field_294--;
               Minecraft.getMinecraft()
                  .getSoundHandler()
                  .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            } else if (var5 && (float)(this.field_294 + 1) < (float)this.list.size() / 5.0F) {
               this.field_294++;
               Minecraft.getMinecraft()
                  .getSoundHandler()
                  .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            }
         }

         int var7 = 0;

         for (CosmeticListElement var6 : this.list) {
            var7++;
            if (var7 - 1 >= this.field_294 * 5 && var7 - 1 < (this.field_294 + 1) * 5) {
               var6.handleMouseClick((int)f, (int)f2, n);
            }
         }
      }
   }
}
