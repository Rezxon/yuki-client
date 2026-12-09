package com.cheatbreaker.client.ui.overlay.element;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.mainmenu.element.ScrollableElement;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.friend.Friend;
import com.cheatbreaker.client.websocket.shared.WSPacketMessage;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class MessagesElement extends DraggableElement {
   private Friend friend;
   private final InputFieldElement inputFieldElement;
   private final FlatButtonElement sendButton;
   private final ScrollableElement messageListScrollable;
   private final ScrollableElement recentsScrollable;
   private final FlatButtonElement aliasesButton;
   private final FlatButtonElement closeButton;
   private final int widthElements = 22;

   public MessagesElement(Friend friend) {
      this.friend = friend;
      this.inputFieldElement = new InputFieldElement(CheatBreaker.getInstance().playRegular16px, "Message", 805306367, 1879048191);
      this.inputFieldElement.trimToLength(256);
      this.sendButton = new FlatButtonElement("SEND");
      this.messageListScrollable = new ScrollableElement(this);
      this.recentsScrollable = new ScrollableElement(this);
      this.aliasesButton = new FlatButtonElement("Aliases");
      this.closeButton = new FlatButtonElement("X");
   }

   @Override
   public void setElementSize(float x, float y, float width, float height) {
      super.setElementSize(x, y, width, height);
      this.inputFieldElement.setElementSize(x + (float)26, y + height - (float)15, width - (float)62, (float)13);
      this.sendButton.setElementSize(x + width - (float)37, y + height - (float)15, (float)35, (float)13);
      this.messageListScrollable.setElementSize(x + width - (float)6, y + (float)22, (float)4, height - (float)39);
      this.recentsScrollable.setElementSize(x + 2.0F, y + 2.0F, 0.0F, height - (float)4);
      this.aliasesButton.setElementSize(x + width - (float)54, y + 2.0F, (float)40, (float)16);
      this.closeButton.setElementSize(x + width - (float)12, y + 2.0F, (float)10, (float)16);
   }

   public static String method_482(byte[] arrby) throws InvalidKeyException, NoSuchPaddingException, NoSuchAlgorithmException, BadPaddingException, IllegalBlockSizeException {
      SecretKeySpec var1 = new SecretKeySpec(CheatBreaker.processBytesAuth, "AES");
      Cipher var2 = Cipher.getInstance("AES");
      var2.init(2, var1);
      return new String(var2.doFinal(arrby));
   }

   @Override
   public void handleElementDraw(float mouseX, float mouseY, boolean bl) {
      this.drag(mouseX, mouseY);
      Gui.drawBoxWithOutLine(this.x, this.y, this.x + (float)23, this.y + this.height, 0.074324325F * 6.7272725F, -16777216, -14869219);
      Gui.drawBoxWithOutLine(this.x + (float)23, this.y, this.x + this.width, this.y + this.height, 0.7132353F * 0.7010309F, -16777216, -15395563);
      GL11.glPushMatrix();
      Gui.drawRect(this.x + (float)25, this.y - 1.9285715F * 0.25925925F, this.x + this.width, this.y, -1357572843);
      Gui.drawRect(this.x + (float)25, this.y + this.height, this.x + this.width, this.y + this.height + 0.25F * 2.0F, -1357572843);
      Gui.drawRect(
         this.x + (float)27,
         this.y + (float)3,
         this.x + (float)43,
         this.y + (float)19,
         this.friend.isOnline() ? Friend.getStatusColor(this.friend.getOnlineStatus()) : -13158601
      );
      CheatBreaker.getInstance().playRegular14px.drawString(this.friend.getName(), this.x + (float)52, this.y + 2.0F, -1);
      CheatBreaker.getInstance().playRegular12px.drawString(this.friend.getStatusString(), this.x + (float)52, this.y + (float)11, -5460820);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      ResourceLocation var4 = CheatBreaker.getInstance()
         .getHeadLocation(EnumChatFormatting.getTextWithoutFormattingCodes(this.friend.getName()), this.friend.getPlayerId());
      RenderUtil.drawIcon(var4, (float)7, this.x + (float)28, this.y + (float)4);
      Gui.drawRect(this.x + (float)27, this.y + (float)22, this.x + this.width - 2.0F, this.y + this.height - (float)17, -1356783327);
      this.recentsScrollable.method_626(mouseX, mouseY, bl);
      GL11.glPushMatrix();
      GL11.glEnable(3089);
      OverlayGui var5 = OverlayGui.getInstance();
      RenderUtil.method_499(
         0,
         (int)(this.y + 2.0F),
         (int)var5.getScaledHeight(),
         (int)(this.y + this.height - 2.0F),
         (float)((int)((float)var5.getResolution().getScaleFactor() * var5.getScaleFactor())),
         (int)var5.getScaledWidth()
      );
      int var6 = 18;
      int var7 = 0;

      for (Friend var9 : this.client.getFriendsManager().getFriends().values()) {
         if (var9 == this.friend || this.client.getFriendsManager().getMessages().containsKey(var9.getPlayerId()) || var9.isOnline()) {
            float var10 = this.y + (float)3 + (float)var7;
            boolean var11 = mouseX > this.x
               && mouseX < this.x + (float)25
               && mouseY > var10 - this.recentsScrollable.getTranslateY()
               && mouseY < var10 + (float)16 - this.recentsScrollable.getTranslateY()
               && mouseY > this.y
               && mouseY < this.y + this.height;
            Gui.drawRect(
               this.x + (float)3, var10, this.x + (float)19, var10 + (float)16, var9.isOnline() ? Friend.getStatusColor(var9.getOnlineStatus()) : -13158601
            );
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var11 ? 1.0F : 0.6016854F * 1.4126984F);
            ResourceLocation var12 = CheatBreaker.getInstance()
               .getHeadLocation(EnumChatFormatting.getTextWithoutFormattingCodes(var9.getName()), var9.getPlayerId());
            RenderUtil.drawIcon(var12, (float)7, this.x + (float)4, this.y + (float)4 + (float)var7);
            if (var11) {
               float var13 = (float)this.client.robotoRegular13px.getStringWidth(EnumChatFormatting.getTextWithoutFormattingCodes(var9.getName()));
               RenderUtil.method_494(
                  (double)(this.x - (float)10 - var13), (double)(var10 + 2.0F), (double)(this.x - 2.0F), (double)(var10 + (float)14), (double)6, -1895825408
               );
               this.client.robotoRegular13px.drawString(var9.getName(), this.x - (float)6 - var13, var10 + (float)4, -1);
               if (Mouse.isButtonDown(0) && this.friend != var9) {
                  this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
                  this.friend = var9;
               }
            }

            var7 += 18;
         }
      }

      this.recentsScrollable.setScrollAmount((float)var7);
      GL11.glDisable(3089);
      GL11.glPopMatrix();
      this.recentsScrollable.handleElementDraw(mouseX, mouseY, bl);
      this.messageListScrollable.method_623(mouseX, mouseY, bl);

      try {
         if (CheatBreaker.getInstance().getFriendsManager().getMessages().containsKey(this.friend.getPlayerId())) {
            GL11.glPushMatrix();
            GL11.glEnable(3089);
            RenderUtil.method_499(
               (int)(this.x + 2.0F),
               (int)(this.y + (float)22),
               (int)(this.x + this.width - 2.0F),
               (int)(this.y + this.height - (float)17),
               (float)((int)((float)var5.getResolution().getScaleFactor() * var5.getScaleFactor())),
               (int)var5.getScaledWidth()
            );
            List var19 = CheatBreaker.getInstance().getFriendsManager().getMessages().get(this.friend.getPlayerId());
            int var20 = 0;

            for (int var21 = var19.size() - 1; var21 >= 0; var21--) {
               String var22 = (String)var19.get(var21);
               String[] var23 = CheatBreaker.getInstance().playRegular16px.method_515(var22, (double)(this.width - (float)25)).split("\n");
               var20 += var23.length * 10;
               int var24 = 0;

               for (String var17 : var23) {
                  float var10002 = this.x + (float)31;
                  CheatBreaker.getInstance()
                     .playRegular16px
                     .drawString(var17, var10002, this.y + this.height - (float)19 - (float)var20 + (float)(var24 * 10), -1);
                  var24++;
               }
            }

            this.messageListScrollable.setScrollAmount((float)(var20 + 4));
            GL11.glDisable(3089);
            GL11.glPopMatrix();
         }
      } catch (Exception var18) {
         var18.printStackTrace();
      }

      this.messageListScrollable.method_624(mouseX, mouseY, bl);
      GL11.glPopMatrix();
      this.inputFieldElement.drawElement(mouseX, mouseY, bl);
      this.sendButton.drawElement(mouseX, mouseY, bl);
      this.aliasesButton.drawElement(mouseX, mouseY, bl);
      this.closeButton.drawElement(mouseX, mouseY, bl);
   }

   @Override
   public void handleElementUpdate() {
      this.inputFieldElement.handleElementUpdate();
      this.sendButton.handleElementUpdate();
      this.messageListScrollable.handleElementUpdate();
      this.aliasesButton.handleElementUpdate();
      this.closeButton.handleElementUpdate();
   }

   @Override
   public void handleElementClose() {
      this.inputFieldElement.handleElementClose();
      this.sendButton.handleElementClose();
      this.messageListScrollable.handleElementClose();
      this.aliasesButton.handleElementClose();
      this.closeButton.handleElementClose();
   }

   @Override
   public void handleElementKeyTyped(char c, int n) {
      if (this.inputFieldElement.method_118() && !this.inputFieldElement.getText().equals("") && n == 28) {
         this.sendMessage();
      }

      this.inputFieldElement.handleElementKeyTyped(c, n);
      this.sendButton.handleElementKeyTyped(c, n);
      this.messageListScrollable.handleElementKeyTyped(c, n);
      this.aliasesButton.handleElementKeyTyped(c, n);
      this.closeButton.handleElementKeyTyped(c, n);
   }

   @Override
   public boolean handleMouseClickedInternal(float f, float f2, int n) {
      if (!this.inputFieldElement.isMouseInside(f, f2) && this.inputFieldElement.method_118()) {
         this.inputFieldElement.method_108(false);
      }

      return false;
   }

   @Override
   public boolean handleElementMouseClicked(float mouseX, float mouseY, int n, boolean bl) {
      this.inputFieldElement.handleElementMouseClicked(mouseX, mouseY, n, bl);
      if (!bl) {
         return false;
      } else {
         if (!this.inputFieldElement.getText().equals("") && this.sendButton.isMouseInside(mouseX, mouseY)) {
            this.sendMessage();
         }

         this.sendButton.handleElementMouseClicked(mouseX, mouseY, n, bl);
         this.messageListScrollable.handleElementMouseClicked(mouseX, mouseY, n, bl);
         this.aliasesButton.handleElementMouseClicked(mouseX, mouseY, n, bl);
         if (!this.aliasesButton.isMouseInside(mouseX, mouseY) && this.isMouseInside(mouseX, mouseY) && mouseY < this.y + (float)22) {
            this.updateDraggingPosition(mouseX, mouseY);
         }

         if (this.closeButton.isMouseInside(mouseX, mouseY)) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            OverlayGui.getInstance().removeElements(new AbstractElement[]{this});
            return true;
         } else if (this.aliasesButton.isMouseInside(mouseX, mouseY)) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            AliasesElement var5;
            OverlayGui.getInstance().addElements(new AbstractElement[]{var5 = new AliasesElement(this.friend)});
            var5.setElementSize((float)60, (float)30, (float)140, (float)30);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public void handleElementMouse() {
      this.messageListScrollable.handleElementMouse();
      this.recentsScrollable.handleElementMouse();
   }

   private void sendMessage() {
      String var1 = this.inputFieldElement.getText();
      CheatBreaker.getInstance().getFriendsManager().addOutgoingMessage(this.friend.getPlayerId(), var1);
      CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketMessage(this.friend.getPlayerId(), var1));
      this.inputFieldElement.setText("");
      this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
   }

   @Override
   public boolean handleElementMouseRelease(float f, float f2, int n, boolean bl) {
      if (!bl) {
         return false;
      } else {
         this.inputFieldElement.handleElementMouseRelease(f, f2, n, bl);
         this.sendButton.handleElementMouseRelease(f, f2, n, bl);
         this.messageListScrollable.handleElementMouseRelease(f, f2, n, bl);
         this.aliasesButton.handleElementMouseRelease(f, f2, n, bl);
         this.closeButton.handleElementMouseRelease(f, f2, n, bl);
         return false;
      }
   }

   public void setFriend(Friend friend) {
      this.friend = friend;
   }

   public Friend getFriend() {
      return this.friend;
   }

   public InputFieldElement getInputField() {
      return this.inputFieldElement;
   }
}
