package com.cheatbreaker.client.module.type.notifications;

import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.ui.util.font.CBFontRenderer;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class Notification {
   public CBNotificationType type;
   public String string;
   public long field_624;
   public long field_625 = System.currentTimeMillis();
   public int field_626 = 2;
   public int field_627;
   public int field_628 = 20;
   public int field_629 = 0;
   public final CBNotificationsModule notificationsModule;

   public Notification(CBNotificationsModule notificationsModule, ScaledResolution scaledResolution, CBNotificationType notificationType, String string, long l) {
      this.notificationsModule = notificationsModule;
      this.type = notificationType;
      this.string = string;
      this.field_624 = l;
      this.field_628 = notificationType == CBNotificationType.NEUTRAL ? 16 : 20;
      this.field_627 = scaledResolution.getScaledHeight() - 14 - this.field_628;
      this.field_626 = scaledResolution.getScaledHeight() + this.field_628;
   }

   public void method_308() {
      if (this.field_627 != -1) {
         this.field_629++;
         float f = (float)this.field_629 * ((float)this.field_629 / 5.0F) / 7.0F;
         if (this.field_626 > this.field_627) {
            if ((float)this.field_626 - f < (float)this.field_627) {
               this.field_626 = this.field_627;
               this.field_627 = -1;
            } else {
               this.field_626 = (int)((float)this.field_626 - f);
            }
         } else if (this.field_626 < this.field_627) {
            if ((float)this.field_626 + f > (float)this.field_627) {
               this.field_626 = this.field_627;
               this.field_627 = -1;
            } else {
               this.field_626 = (int)((float)this.field_626 + f);
            }
         } else if (this.field_626 == this.field_627) {
            this.field_627 = -1;
         }
      }
   }

   public void method_309(int n) {
      CBFontRenderer var2 = ClientRef.cb.playRegular14px;
      int var3 = this.field_626;
      float var4 = (float)var2.getStringWidth(this.string);
      int var5 = (int)(this.type == CBNotificationType.NEUTRAL ? var4 + 10.0F : var4 + 30.0F);
      Gui.drawRect((float)(n - 5 - var5), (float)var3, (float)(n - 5), (float)(var3 + this.field_628), -1358954496);
      switch (this.type) {
         case ERROR:
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderUtil.drawIcon(new ResourceLocation("client/icons/error-64.png"), 6.0F, (float)(n - 10 - var5 + 9), (float)(var3 + 4));
            Gui.drawRect((float)(n - 10) - var4 - 4.5F, (float)(var3 + 4), (float)(n - 10) - var4 - 4.0F, (float)(var3 + this.field_628 - 4), -1342177281);
            break;
         case INFO:
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.65F);
            RenderUtil.drawIcon(new ResourceLocation("client/icons/info-64.png"), 6.0F, (float)(n - 10 - var5 + 9), (float)(var3 + 4));
            Gui.drawRect((float)(n - 10) - var4 - 4.5F, (float)(var3 + 4), (float)(n - 10) - var4 - 4.0F, (float)(var3 + this.field_628 - 4), -1342177281);
      }

      long var6 = this.field_624 - (this.field_625 + this.field_624 - System.currentTimeMillis());
      if (var6 > this.field_624) {
         var6 = this.field_624;
      }

      if (var6 < 0L) {
         var6 = 0L;
      }

      float var8 = var4 * ((float)var6 / (float)this.field_624 * 100.0F / 100.0F);
      Gui.drawRect((float)(n - 10) - var4, (float)(var3 + this.field_628) - 4.4F, (float)(n - 10) - var4 + var4, (float)(var3 + this.field_628 - 4), 812017254);
      Gui.drawRect(
         (float)(n - 10) - var4, (float)(var3 + this.field_628) - 4.4F, (float)(n - 10) - var4 + var8, (float)(var3 + this.field_628 - 4), -1878982912
      );
      var2.drawString(this.string, (float)(n - 10) - var4, (float)(var3 + (this.type == CBNotificationType.NEUTRAL ? 2 : 4)), -1);
   }
}
