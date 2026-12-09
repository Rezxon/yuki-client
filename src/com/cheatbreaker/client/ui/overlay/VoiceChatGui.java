package com.cheatbreaker.client.ui.overlay;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.nethandler.client.PacketVoiceChannelSwitch;
import com.cheatbreaker.client.nethandler.client.PacketVoiceMute;
import com.cheatbreaker.client.ui.AbstractGui;
import com.cheatbreaker.client.ui.mainmenu.GradientTextButton;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.voicechat.VoiceChannel;
import com.cheatbreaker.client.util.voicechat.VoiceUser;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class VoiceChatGui extends AbstractGui {
   private static CheatBreaker cheatBreaker = ClientRef.cb;
   private List<GradientTextButton> someRandomAssButtons;
   private GradientTextButton joinChannelButton;
   private GradientTextButton undeafenButton;
   private VoiceChannel voiceChannel = null;
   private ResourceLocation headphonesImage = new ResourceLocation("client/icons/headphones.png");
   private ResourceLocation speakerImage = new ResourceLocation("client/icons/speaker.png");
   private ResourceLocation mutedSpeakerImage = new ResourceLocation("client/icons/speaker-mute.png");
   private ResourceLocation microphoneImage = new ResourceLocation("client/icons/microphone-64.png");

   @Override
   public void s_() {
      this.handleMouseInput();
      if (cheatBreaker.getNetHandler().isCompetitiveGamemode() && cheatBreaker.getNetHandler().getAnotherUuidList() != null) {
         this.voiceChannel = cheatBreaker.getNetHandler().getVoiceChannel();
         boolean var1 = cheatBreaker.getNetHandler().getUuidList().contains(this.mc.thePlayer.getGameProfile().getId());
         this.joinChannelButton = new GradientTextButton("Join Channel");
         this.undeafenButton = new GradientTextButton(var1 ? "Un-deafen" : "Deafen");
         this.someRandomAssButtons = new ArrayList<>();
         float var2 = 16.0F;
         float var3 = this.getScaledHeight() / 8.0F;
         float var4 = this.getScaledWidth() / 2.0F - 8.0F - var2 * (float)cheatBreaker.getNetHandler().getAnotherUuidList().size() / 2.0F;
         int var5 = 0;

         for (VoiceChannel var7 : cheatBreaker.getNetHandler().getAnotherUuidList()) {
            GradientTextButton var8 = new GradientTextButton(var7.getString());
            this.someRandomAssButtons.add(var8);
            var8.setElementSize(var3, var4 + 12.0F + var2 * (float)var5, 110.0F, 12.0F);
            if (this.voiceChannel == var7) {
               var8.method_364();
            }

            var5++;
         }
      }
   }

   @Override
   public void t_() {
      this.mc.entityRenderer.method_142();
   }

   @Override
   public void drawMenu(float f, float f2) {
      this.method_559(this.getScaledHeight(), this.getScaledWidth());
      float var3 = this.getScaledHeight() / 8.0F;
      if (cheatBreaker.getNetHandler().isCompetitiveGamemode() && cheatBreaker.getNetHandler().getAnotherUuidList() != null) {
         float var6 = 16.0F;
         float var5 = this.getScaledWidth() / 2.0F - 8.0F - var6 * (float)cheatBreaker.getNetHandler().getAnotherUuidList().size() / 2.0F;
         cheatBreaker.playBold18px.drawString("VOICE CHAT", var3, var5 - 4.0F, -1);
         this.undeafenButton.setElementSize(var3 + 60.0F, var5 - 4.0F, 50.0F, 12.0F);
         this.undeafenButton.drawElement(f, f2, true);
         this.someRandomAssButtons.forEach(var3x -> {
            if (this.method_293(var3x.method_358()) == cheatBreaker.getNetHandler().getVoiceChannel()) {
               var3x.method_357(f, f2, true);
               RenderUtil.method_501(new ResourceLocation("client/icons/microphone-64.png"), var3x.getX() + 4.0F, var3x.getY() + 2.0F, 8.0F, 8.0F);
            } else if (this.voiceChannel != null && this.voiceChannel.getString().equals(var3x.method_358())) {
               var3x.method_360(f, f2, true);
            } else {
               var3x.drawElement(f, f2, true);
            }
         });
         if (this.voiceChannel != null) {
            this.method_292(f, f2, var3 + 130.0F, this.getScaledWidth() / 2.0F);
         }
      } else {
         float var4 = this.getScaledWidth() / 2.0F - 8.0F;
         cheatBreaker.playBold18px.drawString("VOICE CHAT IS NOT SUPPORTED", var3, var4, -1);
      }
   }

   @Override
   public void onMouseClicked(float f, float f2, int n) {
      if (this.someRandomAssButtons != null) {
         for (GradientTextButton var5 : this.someRandomAssButtons) {
            if (var5.isMouseInside(f, f2)) {
               VoiceChannel var6 = this.method_293(var5.method_358());
               if (this.voiceChannel != var6) {
                  for (GradientTextButton var8 : this.someRandomAssButtons) {
                     if (this.voiceChannel != cheatBreaker.getNetHandler().getVoiceChannel() && var8.method_358().equals(this.voiceChannel.getString())) {
                        var8.method_361();
                     }
                  }

                  this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                  this.voiceChannel = var6;
                  if (this.voiceChannel != cheatBreaker.getNetHandler().getVoiceChannel()) {
                     var5.method_359();
                  }
               }
            }
         }

         if (this.voiceChannel != null) {
            if (this.joinChannelButton.isMouseInside(f, f2)) {
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               cheatBreaker.getNetHandler().sendPacketToQueue(new PacketVoiceChannelSwitch(this.voiceChannel.getUUID()));

               for (GradientTextButton var11 : this.someRandomAssButtons) {
                  var11.method_361();
               }

               for (GradientTextButton var12 : this.someRandomAssButtons) {
                  if (var12.method_358().equals(this.voiceChannel.getString())) {
                     var12.method_364();
                  }
               }
            }

            if (this.undeafenButton.isMouseInside(f, f2)) {
               UUID var13 = this.mc.thePlayer.getGameProfile().getId();
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               cheatBreaker.getNetHandler().sendPacketToQueue(new PacketVoiceMute(var13));
               if (!cheatBreaker.getNetHandler().getUuidList().removeIf(var1x -> var1x.equals(var13))) {
                  cheatBreaker.getNetHandler().getUuidList().add(var13);
               }

               boolean var14 = cheatBreaker.getNetHandler().getUuidList().contains(this.mc.thePlayer.getGameProfile().getId());
               this.undeafenButton.method_362(var14 ? "Un-deafen" : "Deafen");
            }

            this.method_291(f, f2, this.getScaledHeight() / 8.0F + 130.0F, this.getScaledWidth() / 2.0F);
         }
      }
   }

   @Override
   public void onMouseReleased(float f, float f2, int n) {
   }

   private void method_292(float f, float f2, float f3, float f4) {
      float var5 = 14.0F;
      float var6 = (float)this.voiceChannel.getUsers().size() * var5;
      f4 -= var6 / 2.0F;
      cheatBreaker.playBold18px.drawString(this.voiceChannel.getString(), f3, f4 - 14.0F, -1);
      if (!this.method_294()) {
         this.joinChannelButton.setElementSize(f3 + 125.0F, f4 - 14.0F, 50.0F, 12.0F);
         this.joinChannelButton.drawElement(f, f2, true);
      }

      Gui.drawRect(f3, f4, f3 + 175.0F, f4 + var6, -1626337264);
      int var7 = 0;
      ArrayList var8 = Lists.newArrayList(this.voiceChannel.getUsers());
      var8.sort((Object voiceUserA, Object voiceUserB) -> {
         VoiceUser voiceUser = (VoiceUser)voiceUserA, voiceUser2 = (VoiceUser)voiceUserB;
         if (this.voiceChannel.isListening(voiceUser.getUUID()) && !this.voiceChannel.isListening(voiceUser2.getUUID())) {
            return -1;
         } else {
            return !this.voiceChannel.isListening(voiceUser.getUUID()) && this.voiceChannel.isListening(voiceUser2.getUUID()) ? 1 : 0;
         }
      });

      for (VoiceUser var10 : (Iterable<VoiceUser>)(Iterable)var8) {
         boolean var11 = this.voiceChannel.isListening(var10.getUUID());
         boolean var12 = cheatBreaker.getNetHandler().getUuidList().contains(var10.getUUID());
         float var13 = f4 + (float)var7 * var5;
         boolean var14 = f > f3 + 158.0F && f < f3 + 184.0F && f2 > var13 && f2 < var13 + var5;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         if (!var11) {
            RenderUtil.method_501(this.headphonesImage, f3 + 4.0F, var13 + 3.0F, 8.0F, 8.0F);
         } else {
            RenderUtil.method_501(this.microphoneImage, f3 + 4.0F, var13 + 3.0F, 8.0F, 8.0F);
         }

         float var15 = f3 + 10.0F;
         if (!var10.getUUID().equals(this.mc.thePlayer.getUniqueID())) {
            if (var12) {
               GL11.glColor4f(1.0F, 0.1F, 0.1F, var14 ? 1.0F : 0.6F);
               RenderUtil.method_501(this.mutedSpeakerImage, f3 + 162.0F, var13 + 3.0F, 8.0F, 8.0F);
            } else {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, var14 ? 1.0F : 0.6F);
               RenderUtil.method_501(this.speakerImage, f3 + 162.0F, var13 + 3.0F, 8.0F, 8.0F);
            }
         }

         cheatBreaker.ubuntuMedium16px.drawString(var10.getUsername().toUpperCase(), var15 + 6.0F, var13 + 2.0F, var11 ? -1 : 1879048191);
         var7++;
      }
   }

   private void method_291(float f, float f2, float f3, float f4) {
      float var5 = 14.0F;
      float var6 = (float)this.voiceChannel.getUsers().size() * var5;
      f4 -= var6 / 2.0F;
      int var7 = 0;

      for (VoiceUser var9 : this.voiceChannel.getUsers()) {
         float var10 = f4 + (float)var7 * var5;
         boolean var11 = f > f3 + 158.0F && f < f3 + 184.0F && f2 > var10 && f2 < var10 + var5;
         if (!var9.getUUID().equals(this.mc.thePlayer.getUniqueID()) && var11) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            cheatBreaker.getNetHandler().sendPacketToQueue(new PacketVoiceMute(var9.getUUID()));
            if (!cheatBreaker.getNetHandler().getUuidList().removeIf(uUID -> uUID.equals(var9.getUUID()))) {
               cheatBreaker.getNetHandler().getUuidList().add(var9.getUUID());
            }
         }

         var7++;
      }
   }

   @Override
   public void keyTyped(char c, int n) {
      super.keyTyped(c, n);
      if (n == 25 && colorFade.method_234()) {
         if ((Boolean)cheatBreaker.getGlobalSettings().guiBlur.getValue()) {
            this.mc.entityRenderer.method_142();
         }

         this.mc.displayGuiScreen((GuiScreen)null);
         this.mc.setIngameFocus();
      }
   }

   private VoiceChannel method_293(String string) {
      for (VoiceChannel var3 : cheatBreaker.getNetHandler().getAnotherUuidList()) {
         if (var3.getString().equals(string)) {
            return var3;
         }
      }

      return null;
   }

   private boolean method_294() {
      return this.voiceChannel == cheatBreaker.getNetHandler().getVoiceChannel();
   }
}
