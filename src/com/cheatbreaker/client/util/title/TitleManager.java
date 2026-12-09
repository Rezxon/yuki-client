package com.cheatbreaker.client.util.title;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.util.List;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class TitleManager {
   private final Minecraft minecraft = Minecraft.getMinecraft();
   private final CheatBreaker cheatBreaker = CheatBreaker.getInstance();
   private final List<Title> list = Lists.newArrayList();

   public void onGuiDraw(GuiDrawEvent lIllIllIlIIllIllIlIlIIlIl2) {
      GL11.glEnable(3042);

      for (Title var3 : this.list) {
         boolean var4 = Title.getTitleEnum2(var3) == Title.TitleType.TITLE;
         float var5 = var4 ? (float)4 : 1.875F * 0.8F;
         float var6 = var4 ? (float)-30 : (float)10;
         var5 *= Title.getScale2(var3);
         GL11.glScalef(var5, var5, var5);
         float var7 = (float)255;
         if (var3.method_664()) {
            float var8 = (float)(Title.getFadeInTimeMs2(var3) - (System.currentTimeMillis() - var3.currentTimeMillis));
            var7 = 1.0F - var8 / (float)Title.getFadeInTimeMs2(var3);
         } else if (var3.method_662()) {
            float var11 = (float)(Title.getDisplayTimeMs2(var3) - (System.currentTimeMillis() - var3.currentTimeMillis));
            if (var11 <= 0.0F) {
               var7 = 0.0F;
            } else {
               var7 = var11 / (float)Title.getFadeOutTimeMs2(var3);
            }
         }

         var7 = Math.min(1.0F, Math.max(0.0F, var7));
         if ((double)var7 <= 0.8611111F * 0.17419354972680576) {
            var7 = 1.6F * 0.09375F;
         }

         this.minecraft
            .fontRendererObj
            .drawStringWithShadow(
               Title.getMessage2(var3),
               (int)((float)(lIllIllIlIIllIllIlIlIIlIl2.getResolution().getScaledWidth() / 2) / var5),
               (int)(((float)(lIllIllIlIIllIllIlIlIIlIl2.getResolution().getScaledHeight() / 2 - this.minecraft.fontRendererObj.FONT_HEIGHT / 2) + var6) / var5),
               new Color(1.0F, 1.0F, 1.0F, var7).getRGB()
            );
         GL11.glScalef(1.0F / var5, 1.0F / var5, 1.0F / var5);
      }

      GL11.glDisable(3042);
   }

   public void onTick(TickEvent cBTickEvent) {
      if (!this.list.isEmpty()) {
         this.list
            .removeIf(
               llllIlIIIIIllIIlIlllIllll2 -> llllIlIIIIIllIIlIlllIllll2.currentTimeMillis + Title.getDisplayTimeMs2(llllIlIIIIIllIIlIlllIllll2)
                     < System.currentTimeMillis()
            );
      }
   }

   public List<Title> method_39() {
      return this.list;
   }
}
