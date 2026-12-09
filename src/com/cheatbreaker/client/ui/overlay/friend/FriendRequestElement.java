package com.cheatbreaker.client.ui.overlay.friend;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.websocket.shared.WSPacketClientFriendRequestUpdate;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class FriendRequestElement extends AbstractElement {
   private final FriendRequest friendRequest;
   public static byte[] byteArray = new byte[]{
      107, -20, -16, 107, 16, 12, 30, 82, -34, -44, -106, 14, 91, -126, 45, -85, -63, 42, 106, -17, 19, 94, -92, -48, 91, 77, 116, -15, -116, 20, 36, -123
   };

   public FriendRequestElement(FriendRequest friendRequest) {
      this.friendRequest = friendRequest;
   }

   @Override
   public void handleElementDraw(float mouseX, float mouseY, boolean bl) {
      if (bl && this.isMouseInside(mouseX, mouseY)) {
         Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, -13750738);
      }

      GL11.glPushMatrix();
      Gui.drawRect(this.x, this.y - 1.2982457F * 0.3851351F, this.x + this.width, this.y, -1357572843);
      Gui.drawRect(this.x, this.y + this.height, this.x + this.width, this.y + this.height + 0.5125F * 0.9756098F, -1357572843);
      Gui.drawRect(this.x + (float)4, this.y + (float)3, this.x + (float)20, this.y + (float)19, -16747106);
      CheatBreaker.getInstance().playRegular14px.drawString(this.friendRequest.getUsername(), this.x + (float)24, this.y + 2.0F, -1);
      if (this.friendRequest.isFriend()) {
         boolean var4 = mouseX > this.x + (float)24 && mouseX < this.x + (float)84 && mouseY < this.y + this.height && mouseY > this.y + (float)10 && bl;
         float var10002 = this.x + (float)24;
         float var10003 = this.y + (float)11;
         CheatBreaker.getInstance().playRegular16px.drawString("CANCEL", var10002, var10003, var4 ? -52429 : 2147431219);
      } else {
         boolean var6 = mouseX > this.x + (float)24 && mouseX < this.x + (float)52 && mouseY < this.y + this.height && mouseY > this.y + (float)10 && bl;
         boolean var5 = mouseX > this.x + (float)52 && mouseX < this.x + (float)84 && mouseY < this.y + this.height && mouseY > this.y + (float)10 && bl;
         float var8 = this.x + (float)24;
         float var10 = this.y + (float)11;
         CheatBreaker.getInstance().playRegular16px.drawString("ACCEPT", var8, var10, var6 ? -13369549 : 2134114099);
         var8 = this.x + (float)56;
         var10 = this.y + (float)11;
         CheatBreaker.getInstance().playRegular16px.drawString("DENY", var8, var10, var5 ? -52429 : 2147431219);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      ResourceLocation var7 = CheatBreaker.getInstance()
         .getHeadLocation(EnumChatFormatting.getTextWithoutFormattingCodes(this.friendRequest.getUsername()), this.friendRequest.getPlayerId());
      RenderUtil.drawIcon(var7, (float)7, this.x + (float)5, this.y + (float)4);
      GL11.glPopMatrix();
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      if (!bl) {
         return false;
      } else {
         if (this.friendRequest.isFriend()) {
            boolean var5 = f > this.x + (float)24 && f < this.x + (float)84 && f2 < this.y + this.height && f2 > this.y + (float)10 && bl;
            if (var5) {
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketClientFriendRequestUpdate(false, this.friendRequest.getPlayerId()));
               OverlayGui.getInstance().getFriendRequestsElement().getFrientRequestElementList().add(this);
            }
         } else {
            boolean var7 = f > this.x + (float)24 && f < this.x + (float)52 && f2 < this.y + this.height && f2 > this.y + (float)10;
            boolean var6 = f > this.x + (float)52 && f < this.x + (float)84 && f2 < this.y + this.height && f2 > this.y + (float)10;
            if (var7) {
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketClientFriendRequestUpdate(true, this.friendRequest.getPlayerId()));
               OverlayGui.getInstance().getFriendRequestsElement().getFrientRequestElementList().add(this);
            } else if (var6) {
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketClientFriendRequestUpdate(false, this.friendRequest.getPlayerId()));
               OverlayGui.getInstance().getFriendRequestsElement().getFrientRequestElementList().add(this);
            }
         }

         return super.handleElementMouseClicked(f, f2, n, bl);
      }
   }

   public FriendRequest getFriendRequest() {
      return this.friendRequest;
   }
}
