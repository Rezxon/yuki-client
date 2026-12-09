package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.mainmenu.cosmetics.element.CosmeticListElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.cosmetic.Cosmetic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CosmeticsMenu extends GuiMainMenuBase {
   private final List list = new ArrayList();
   private ResourceLocation resourceLocation = new ResourceLocation("client/icons/left.png");
   private ResourceLocation resourceLocation2 = new ResourceLocation("client/icons/right.png");
   private int field_721 = 0;

   public CosmeticsMenu() {
      for (Cosmetic var2 : (Iterable<Cosmetic>)(Iterable)CheatBreaker.getInstance().method_332()) {
         this.list.add(new CosmeticListElement(var2, 1.0F));
      }
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      if (!CheatBreaker.getInstance().getWebsocket().isOpen()) {
         float var10002 = (float)(this.width / 2);
         CheatBreaker.getInstance()
            .playRegular14px
            .drawCenteredStringWithShadow("Unable to connect to the server.", var10002, (float)(this.height / 2 - 10), -1);
         var10002 = (float)(this.width / 2);
         CheatBreaker.getInstance().playRegular14px.drawCenteredStringWithShadow("Please try again later.", var10002, (float)(this.height / 2 + 4), -1);
      } else {
         RenderUtil.method_494(
            (double)(this.width / 2 - 80),
            (double)(this.height / 2 - 78),
            (double)(this.width / 2 + 80),
            (double)(this.height / 2 + 100),
            (double)14,
            -1342177281
         );
         if (this.list.isEmpty()) {
            float var15 = (float)(this.width / 2);
            CheatBreaker.getInstance().playRegular14px.drawCenteredString("You don't own any cosmetics.", var15, (float)(this.height / 2 + 4), -6381922);
         } else {
            float var4 = (float)(this.height / 2 - 68);
            float var5 = (float)(this.height / 2 + 92);
            float var6 = (float)(this.width / 2 + 68);
            float var7 = (float)(this.width / 2 + 74);
            CheatBreaker.getInstance()
               .playBold18px
               .drawCenteredString("Cosmetics (" + this.list.size() + ")", (float)(this.width / 2), (float)(this.height / 2 - 90), -1);
            int var8 = 0;
            float var9 = 0.0F;

            for (CosmeticListElement var11 : (Iterable<CosmeticListElement>)(Iterable)this.list) {
               var8++;
               if (var8 - 1 >= this.field_721 * 5 && var8 - 1 < (this.field_721 + 1) * 5) {
                  var11.setDimensions(this.width / 2 - 76, (int)((float)(this.height / 2 - 72) + var9), 152, var11.getHeight());
                  var11.handleDrawElement(var1, var2, var3);
                  var9 += (float)var11.getHeight();
               }
            }

            if (this.list.size() > 5) {
               boolean var12 = var1 > this.width / 2 - 40 && var1 < this.width / 2 - 1 && var2 > this.height / 2 + 80 && var2 < this.height / 2 + 100;
               GL11.glColor4f(0.0F, 0.0F, 0.0F, var12 ? 0.20624998F * 2.1818182F : 7.111111F * 0.03515625F);
               RenderUtil.drawIcon(this.resourceLocation, (float)4, (float)(this.width / 2 - 10), (float)(this.height / 2 + 84));
               boolean var13 = var1 > this.width / 2 + 1 && var1 < this.width / 2 + 40 && var2 > this.height / 2 + 80 && var2 < this.height / 2 + 100;
               GL11.glColor4f(0.0F, 0.0F, 0.0F, var13 ? 0.6042857F * 0.7446808F : 0.041666668F * 6.0F);
               RenderUtil.drawIcon(this.resourceLocation2, (float)4, (float)(this.width / 2 + 10), (float)(this.height / 2 + 84));
            }
         }
      }

      this.method_433(var1, var2);
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      super.mouseClicked(var1, var2, var3);
      if (this.list.size() > 5) {
         boolean var4 = var1 > this.width / 2 - 40 && var1 < this.width / 2 - 1 && var2 > this.height / 2 + 80 && var2 < this.height / 2 + 100;
         boolean var5 = var1 > this.width / 2 + 1 && var1 < this.width / 2 + 40 && var2 > this.height / 2 + 80 && var2 < this.height / 2 + 100;
         if (this.field_721 > 0 && var4) {
            this.field_721--;
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         } else if (var5 && (float)(this.field_721 + 1) < (float)this.list.size() / (float)5) {
            this.field_721++;
            Minecraft.getMinecraft()
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         }
      }

      int var7 = 0;

      for (CosmeticListElement var6 : (Iterable<CosmeticListElement>)(Iterable)this.list) {
         var7++;
         if (var7 - 1 >= this.field_721 * 5 && var7 - 1 < (this.field_721 + 1) * 5) {
            var6.handleMouseClick(var1, var2, var3);
         }
      }
   }
}
