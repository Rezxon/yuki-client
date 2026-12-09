package com.cheatbreaker.client.util.voicechat;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.NameSpoofModule;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.network.messages.Message;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class VoiceChat {
   public Minecraft mc = Minecraft.getMinecraft();
   public CheatBreaker cheatbreaker = CheatBreaker.getInstance();
   private final ResourceLocation microphoneIcon = new ResourceLocation("client/icons/microphone-64.png");
   public static Map<VoiceUser, Long> map = new HashMap<>();
   private boolean isTalking;
   private final CheatBreaker cb;

   public VoiceChat() {
      this.cb = ClientRef.cb;
   }

   public void addUserToSpoken(UUID uuid) {
      VoiceUser var2 = this.cheatbreaker.getNetHandler().getVoiceUser(uuid);
      if (var2 != null) {
         map.put(var2, System.currentTimeMillis() + 250L);
      }
   }

   public void render(Object event) {
      GuiDrawEvent var1x = (GuiDrawEvent)event;
      if (this.cheatbreaker.getNetHandler().isCompetitiveGamemode()
         && this.cheatbreaker.getNetHandler().getAnotherUuidList() != null
         && (!map.isEmpty() || this.isTalking)) {
         float var2 = 20.0F;
         float var3 = (float)var1x.getResolution().getScaledWidth_double() - 120.0F;
         float[] var4 = new float[]{10.0F};
         if (this.isTalking) {
            this.renderHeadAndName(NameSpoofModule.getDisplayName(this.mc.thePlayer.getCommandSenderName()), this.mc.getSession().getPlayerID(), var3, var4[0], true);
            var4[0] += var2;
         }

         map.forEach((var4xx, var5x) -> {
            this.renderHeadAndName(var4xx.getUsername(), var4xx.getUUID().toString(), var3, var4[0], false);
            var4[0] += var2;
         });
      }
   }

   private void renderHeadAndName(String string, String string2, float f, float f2, boolean isSelf) {
      if (isSelf) {
         RenderUtil.method_497(f, f2, f + 110.0F, f2 + 18.0F, -11493284, -10176146, -11164318);
      } else {
         RenderUtil.method_497(f, f2, f + 110.0F, f2 + 18.0F, -1356454362, -1355664846, -1356191190);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      ResourceLocation var6 = this.cb.getHeadLocation(string, string2);
      RenderUtil.drawIcon(var6, 7.0F, f + 2.0F, f2 + 2.0F);
      this.cheatbreaker.playRegular14px.drawString(string, f + 22.0F, f2 + 4.0F, -1);
   }

   public void voiceUpOrDown(Object event) {
      TickEvent var1x = (TickEvent)event;
      if (!map.isEmpty()) {
         ArrayList var2 = new ArrayList();

         for (Entry var4 : map.entrySet()) {
            if (System.currentTimeMillis() - (Long)var4.getValue() >= 0L) {
               var2.add(var4.getKey());
            }
         }

         var2.forEach(var1y -> {
            Long var10000 = map.remove(var1y);
         });
      }

      if (this.cheatbreaker.getNetHandler().isCompetitiveGamemode() || this.cheatbreaker.getNetHandler().getAnotherUuidList() == null) {
         if (this.isTalking && !this.mc.refreshTexturePacksScheduled_2) {
            this.isTalking = false;

            try {
               Message.e(false);
            } catch (UnsatisfiedLinkError var8) {
            }

            this.cb.sendSound("voice_up");
         }

         if (!this.isTalking && this.mc.refreshTexturePacksScheduled_2 && this.isKeyDown(this.cheatbreaker.getGlobalSettings().keyBinding3.getKeyCode())) {
            this.isTalking = true;

            try {
               Message.e(true);
            } catch (UnsatisfiedLinkError var7) {
            }

            this.cb.sendSound("voice_down");
         } else if (this.isTalking && this.mc.refreshTexturePacksScheduled_2 && !this.isKeyDown(this.cheatbreaker.getGlobalSettings().keyBinding3.getKeyCode())
            )
          {
            this.isTalking = false;

            try {
               Message.e(false);
            } catch (UnsatisfiedLinkError var6) {
            }

            this.cb.sendSound("voice_up");
         }
      }
   }

   private boolean isKeyDown(int n) {
      return n != 0 && (n < 0 ? Mouse.isButtonDown(n + 100) : Keyboard.isKeyDown(n));
   }
}
