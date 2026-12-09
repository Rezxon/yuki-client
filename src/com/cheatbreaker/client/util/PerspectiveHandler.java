package com.cheatbreaker.client.util;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.event.type.TickEvent;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

public class PerspectiveHandler {
   private Minecraft minecraft = Minecraft.getMinecraft();
   public boolean field_912 = false;
   public float field_913;
   public float field_914;
   public float field_915;
   public float field_916;
   private int field_917;
   public final CheatBreaker cb;
   public long something;

   public PerspectiveHandler() {
      this.cb = ClientRef.cb;
      this.cb.getEventBus().addEvent(TickEvent.class, var1 -> {
         if (this.field_912 && !Keyboard.isKeyDown(this.cb.getGlobalSettings().keyBinding4.getKeyCode())) {
            this.method_649();
         }
      });
   }

   public void method_650() {
      this.field_913 = this.minecraft.thePlayer.rotationYaw;
      this.field_915 = this.minecraft.thePlayer.rotationPitch;
      this.field_914 = this.minecraft.thePlayer.prevRotationYaw;
      this.field_916 = this.minecraft.thePlayer.prevRotationPitch;
      this.field_917 = this.minecraft.gameSettings.thirdPersonView;
      String var1 = (String)this.cb.getGlobalSettings().lookView.getValue();
      switch (var1) {
         case "Third":
            this.minecraft.gameSettings.thirdPersonView = 1;
            break;
         case "Reverse":
            this.minecraft.gameSettings.thirdPersonView = 2;
            break;
         default:
            this.minecraft.gameSettings.thirdPersonView = 0;
      }

      this.field_912 = true;
   }

   public void method_649() {
      this.minecraft.gameSettings.thirdPersonView = this.field_917;
      this.field_912 = false;
   }

   public void method_651(float var1, float var2) {
      float var3 = this.field_915;
      float var4 = this.field_913;
      this.field_913 = (float)((double)this.field_913 + (double)var1 * 0.08166666850558038 * 1.8367347F);
      this.field_915 = (float)((double)this.field_915 - (double)var2 * 1.3611112F * 0.1102040773429062);
      if (this.field_915 < -90.0F) {
         this.field_915 = -90.0F;
      }

      if (this.field_915 > 90.0F) {
         this.field_915 = 90.0F;
      }

      this.field_916 = this.field_916 + (this.field_915 - var3);
      this.field_914 = this.field_914 + (this.field_913 - var4);
   }
}
