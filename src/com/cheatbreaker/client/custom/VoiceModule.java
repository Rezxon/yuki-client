package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.network.messages.Message;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.voicechat.VoiceChat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class VoiceModule extends AbstractModule {
   private Setting guiScale;
   private Setting background;
   private Setting backgroundHeight;
   private Setting backgroundWidth;
   private Setting backgroundSpacing;
   private Setting textShadow;
   private Setting format;
   private Setting listMode;
   public Minecraft mc = Minecraft.getMinecraft();
   public CheatBreaker cheatBreaker = CheatBreaker.getInstance();
   private Map presetMap = new HashMap();
   private boolean voiceIsDown;
   public Setting setting;
   public Setting setting2;
   public Setting setting3;

   public VoiceModule() {
      super("Voice Chat");
      this.setDefaultAnchor(CBGuiAnchor.RIGHT_TOP);
      this.setDefaultTranslations(-8.0F, 8.0F);
      this.setDefaultState(true);
      this.enabled = false;
      new Setting(this, "label").setValue("General Options");
      this.guiScale = new Setting(this, "Gui Scale").setValue("Normal").method_468(new String[]{"Default", "Small", "Normal", "Large", "Auto"});
      this.format = new Setting(this, "Format").setValue("Name & Head").method_468(new String[]{"Name & Head", "Name", "Head"});
      this.listMode = new Setting(this, "List Mode").setValue("vertical").method_468(new String[]{"vertical", "horizontal"});
      this.textShadow = new Setting(this, "Text Shadow").setValue(false);
      new Setting(this, "label").setValue("Background Options");
      this.background = new Setting(this, "Show Background").setValue(true);
      this.backgroundHeight = new Setting(this, "Background Height").setValue(18).method_467(10, 30);
      this.backgroundWidth = new Setting(this, "Background Width").setValue(110).method_467(100, 150);
      this.backgroundSpacing = new Setting(this, "Background Spacing").setValue(2).method_467(0, 10);
      this.setPreviewLabel("Voice", 1.0F);
      this.addEvent(RenderPreviewEvent.class, this::method_330);
      this.addEvent(GuiDrawEvent.class, this::getText);
      this.addEvent(TickEvent.class, this::voiceUpOrDown);
   }

   private void method_330(Object event) {
      if (this.isRenderHud() && VoiceChat.map.isEmpty() && !this.voiceIsDown) {
         GL11.glPushMatrix();
         RenderPreviewEvent var1x = (RenderPreviewEvent)event;
         this.scaleAndTranslate(var1x.method_531());
         this.presetMap.put("C0an", System.currentTimeMillis() + 250L);
         this.presetMap.put("D0an", System.currentTimeMillis() + 250L);
         this.info(true);
         GL11.glPopMatrix();
      }
   }

   public void getText(Object event) {
      if (this.cheatBreaker.getNetHandler().isCompetitiveGamemode()
         && this.cheatBreaker.getNetHandler().getAnotherUuidList() != null
         && (!VoiceChat.map.isEmpty() || this.voiceIsDown)) {
         if (this.isRenderHud()) {
            GL11.glPushMatrix();
            GuiDrawEvent var1x = (GuiDrawEvent)event;
            this.scaleAndTranslate(var1x.getResolution());
         }

         this.info(false);
         GL11.glPopMatrix();
      }
   }

   public void info(boolean showSelf) {
      GL11.glScalef(this.scale(), this.scale(), this.scale());
      int bgWidth = (Integer)this.backgroundWidth.getValue();
      int bgHeight = (Integer)this.backgroundHeight.getValue();
      int bgSpacing = (Integer)this.backgroundSpacing.getValue();
      float var2 = !Boolean.valueOf(this.listMode.getValue().equals("vertical")) ? 0.0F : (float)bgHeight + (float)bgSpacing;
      float var20 = !Boolean.valueOf(this.listMode.getValue().equals("horizontal"))
         ? 0.0F
         : (!Boolean.valueOf(this.format.getValue().equals("Head")) ? (float)bgWidth : (float)bgHeight) + (float)bgSpacing;
      float[] var7 = new float[]{0.0F};
      float[] var4 = new float[]{0.0F};
      if (this.voiceIsDown || showSelf) {
         this.drawBoxes(NameSpoofModule.getDisplayName(this.mc.thePlayer.getCommandSenderName()), this.mc.getSession().getPlayerID(), var7[0], var4[0], true);
         var4[0] += var2;
         var7[0] += var20;
      }

      if (VoiceChat.map.isEmpty()) {
         this.presetMap.forEach((var4xx, var5x) -> {
            if (!Minecraft.getMinecraft().getSession().getUsername().equals(var4xx)) {
               this.drawBoxes(var4xx.toString(), var4xx.toString(), var7[0], var4[0], false);
               var4[0] += var2;
               var7[0] += var20;
            }
         });
      } else {
         VoiceChat.map.forEach((var4xx, var5x) -> {
            this.drawBoxes(var4xx.getUsername(), var4xx.getUUID().toString(), var7[0], var4[0], false);
            var4[0] += var2;
            var7[0] += var20;
         });
      }

      this.setDimensions((var7[0] - (float)bgSpacing) * this.scale(), (var4[0] - (float)bgSpacing) * this.scale());
   }

   public float scale() {
      String var1 = (String)this.guiScale.getValue();
      switch (var1) {
         case "Small":
            return 0.5F / CheatBreaker.method_338();
         case "Normal":
            return 1.0F / CheatBreaker.method_338();
         case "Large":
            return 1.5F / CheatBreaker.method_338();
         case "Auto":
            return 2.0F / CheatBreaker.method_338();
         default:
            return 1.0F;
      }
   }

   private void drawBoxes(String username, String uuid, float x, float y, boolean self) {
      int bgWidth = (Integer)this.backgroundWidth.getValue();
      int bgHeight = (Integer)this.backgroundHeight.getValue();
      float hPos = (float)bgHeight / 2.0F - 5.0F;
      if ((Boolean)this.background.getValue()) {
         if (self) {
            RenderUtil.method_497(
               x,
               y,
               x + (!Boolean.valueOf(this.format.getValue().equals("Head")) ? (float)bgWidth : (float)bgHeight),
               y + (float)bgHeight,
               -11493284,
               -10176146,
               -11164318
            );
         } else {
            RenderUtil.method_497(
               x,
               y,
               x + (!Boolean.valueOf(this.format.getValue().equals("Head")) ? (float)bgWidth : (float)bgHeight),
               y + (float)bgHeight,
               -1356454362,
               -1355664846,
               -1356191190
            );
         }
      }

      ResourceLocation var6 = CheatBreaker.getInstance().getHeadLocation(username, uuid);
      if (!Boolean.valueOf(this.format.getValue().equals("Head"))) {
         if ((Boolean)this.textShadow.getValue()) {
            this.cheatBreaker
               .playRegular14px
               .drawString(
                  username, x + (!Boolean.valueOf(this.format.getValue().equals("Name")) ? (float)bgHeight + 4.0F : 6.0F) + 1.0F, y + hPos + 1.0F, 1711276032
               );
         }

         this.cheatBreaker
            .playRegular14px
            .drawString(username, x + (!Boolean.valueOf(this.format.getValue().equals("Name")) ? (float)bgHeight + 4.0F : 6.0F), y + hPos, -1);
      }

      if (!Boolean.valueOf(this.format.getValue().equals("Name"))) {
         if ((Boolean)this.textShadow.getValue()) {
            GL11.glColor4f(0.4F, 0.4F, 0.4F, 0.4F);
            RenderUtil.drawIcon(var6, ((float)bgHeight - 4.0F) / 2.0F, x + 2.0F + 1.0F, y + 2.0F + 1.0F);
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderUtil.drawIcon(var6, ((float)bgHeight - 4.0F) / 2.0F, x + 2.0F, y + 2.0F);
      }
   }

   public void voiceUpOrDown(Object var1) {
      if (!VoiceChat.map.isEmpty()) {
         ArrayList var2 = new ArrayList();

         for (Entry var4 : VoiceChat.map.entrySet()) {
            if (System.currentTimeMillis() - (Long)var4.getValue() >= 0L) {
               var2.add(var4.getKey());
            }
         }

         var2.forEach(var1x -> {
            Long var10000 = VoiceChat.map.remove(var1x);
         });
      }

      if (this.cheatBreaker.getNetHandler().isCompetitiveGamemode() || this.cheatBreaker.getNetHandler().getAnotherUuidList() == null) {
         if (this.voiceIsDown && !this.mc.refreshTexturePacksScheduled_2) {
            this.voiceIsDown = false;

            try {
               Message.e(false);
            } catch (UnsatisfiedLinkError var7) {
            }

            CheatBreaker.getInstance().sendSound("voice_up");
         }

         if (!this.voiceIsDown
            && this.mc.refreshTexturePacksScheduled_2
            && this.keyboardBoolean(this.cheatBreaker.getGlobalSettings().keyBinding3.getKeyCode())) {
            this.voiceIsDown = true;

            try {
               Message.e(true);
            } catch (UnsatisfiedLinkError var6) {
            }

            CheatBreaker.getInstance().sendSound("voice_down");
         } else if (this.voiceIsDown
            && this.mc.refreshTexturePacksScheduled_2
            && !this.keyboardBoolean(this.cheatBreaker.getGlobalSettings().keyBinding3.getKeyCode())) {
            this.voiceIsDown = false;

            try {
               Message.e(false);
            } catch (UnsatisfiedLinkError var5) {
            }

            CheatBreaker.getInstance().sendSound("voice_up");
         }
      }
   }

   private boolean keyboardBoolean(int n) {
      return n != 0 && (n < 0 ? Mouse.isButtonDown(n + 100) : Keyboard.isKeyDown(n));
   }
}
