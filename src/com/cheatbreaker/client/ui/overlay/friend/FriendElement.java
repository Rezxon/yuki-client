package com.cheatbreaker.client.ui.overlay.friend;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.fading.CosineFade;
import com.cheatbreaker.client.ui.fading.FloatFade;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.friend.Friend;
import com.cheatbreaker.client.util.friend.FriendsManager;
import com.cheatbreaker.client.websocket.client.WSPacketClientFriendRemove;
import java.awt.Color;
import java.util.List;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class FriendElement extends AbstractElement {
   private final Friend friend;
   private final CosineFade cosineFade;
   private final FloatFade floatFade;
   private static final ResourceLocation removeIcon = new ResourceLocation("client/icons/garbage-26.png");
   private static final ResourceLocation cheatBreakerIcon = new ResourceLocation("client/logo_26.png");

   public FriendElement(Friend friend) {
      this.friend = friend;
      this.cosineFade = new CosineFade(1500L);
      this.floatFade = new FloatFade(200L);
      this.cosineFade.method_244();
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      if (bl && this.isMouseInside(f, f2)) {
         Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, -13750738);
      }

      GL11.glPushMatrix();
      FriendsManager var4 = CheatBreaker.getInstance().getFriendsManager();
      if (var4.method_287().containsKey(this.friend.getPlayerId())) {
         List var5 = var4.method_287().get(this.friend.getPlayerId());
         if (var5 != null && var5.size() > 0) {
            if (!this.cosineFade.method_235()) {
               this.cosineFade.method_246();
            }

            Gui.drawRect(
               this.x,
               this.y,
               this.x + this.width,
               this.y + this.height,
               new Color(
                     0.20185566F * 4.409091F,
                     0.45F * 1.2F,
                     0.044696968F * 1.1186441F,
                     0.8933333F * 0.7276119F * (0.315F * 0.4888889F + this.cosineFade.method_242())
                  )
                  .getRGB()
            );
            CheatBreaker.getInstance().playBold18px.drawCenteredString(var5.size() + "", this.x + this.width - (float)15, this.y + (float)6, -1);
         } else if (this.cosineFade.method_235() && this.cosineFade.method_234()) {
            this.cosineFade.method_240();
         }
      }

      Gui.drawRect(this.x, this.y - 0.09090909F * 5.5F, this.x + this.width, this.y, -1357572843);
      Gui.drawRect(this.x, this.y + this.height, this.x + this.width, this.y + this.height + 9.9F * 0.050505053F, -1357572843);
      Gui.drawRect(
         this.x + (float)4,
         this.y + (float)3,
         this.x + (float)20,
         this.y + (float)19,
         this.friend.isOnline() ? Friend.getStatusColor(this.friend.getOnlineStatus()) : -13158601
      );
      if (this.friend.getName().startsWith(EnumChatFormatting.RED.toString())) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderUtil.drawIcon(cheatBreakerIcon, 7.7777777F * 0.8357143F, this.x + (float)24, this.y + (float)4);
         CheatBreaker.getInstance().playRegular14px.drawString(this.friend.getName(), this.x + (float)40, this.y + 2.0F, -1);
         CheatBreaker.getInstance().playRegular12px.drawString(this.friend.getStatusString(), this.x + (float)40, this.y + (float)11, -5460820);
      } else {
         CheatBreaker.getInstance().playRegular14px.drawString(this.friend.getName(), this.x + (float)24, this.y + 2.0F, -1);
         CheatBreaker.getInstance().playRegular12px.drawString(this.friend.getStatusString(), this.x + (float)24, this.y + (float)11, -5460820);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      ResourceLocation var9 = CheatBreaker.getInstance()
         .getHeadLocation(EnumChatFormatting.getTextWithoutFormattingCodes(this.friend.getName()), this.friend.getPlayerId());
      RenderUtil.drawIcon(var9, (float)7, this.x + (float)5, this.y + (float)4);
      boolean var6 = bl && this.isMouseInside(f, f2) && f > this.x + this.width - (float)20;
      float var7 = this.floatFade.inOutFade(var6);
      float var8 = this.x + this.width - 53.8125F * 0.3809524F * var7;
      Gui.drawRect(var8, this.y, this.x + this.width, this.y + this.height, -52429);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.4470588F * 0.6219512F);
      RenderUtil.method_501(removeIcon, var8 + (float)4, this.y + (float)5, (float)12, (float)12);
      GL11.glPopMatrix();
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      if (!bl) {
         return false;
      } else {
         boolean var5 = this.isMouseInside(f, f2) && f > this.x + this.width - (float)20 && bl;
         if (var5 && this.floatFade.method_234()) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketClientFriendRemove(this.friend.getPlayerId()));
            OverlayGui.getInstance().getFriendsListElement().getFriendElements().add(this);
            CheatBreaker.getInstance().getFriendsManager().getFriends().remove(this.friend.getPlayerId());
            return true;
         } else if (!var5 && this.isMouseInside(f, f2)) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            OverlayGui.getInstance().method_323(this.friend);
            CheatBreaker.getInstance().getFriendsManager().readMessages(this.friend.getPlayerId());
            return true;
         } else {
            return super.handleElementMouseClicked(f, f2, n, bl);
         }
      }
   }

   public Friend getFriend() {
      return this.friend;
   }
}
