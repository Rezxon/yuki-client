package com.cheatbreaker.client.ui.overlay.friend;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.mainmenu.element.ScrollableElement;
import com.cheatbreaker.client.ui.overlay.Alert;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.overlay.element.ElementListElement;
import com.cheatbreaker.client.ui.overlay.element.FlatButtonElement;
import com.cheatbreaker.client.ui.overlay.element.InputFieldElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.websocket.client.WSPacketClientRequestsStatus;
import com.cheatbreaker.client.websocket.shared.WSPacketFriendRequest;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class FriendRequestListElement extends ElementListElement<FriendRequestElement> {
   private final InputFieldElement filter;
   private final InputFieldElement username;
   private final FlatButtonElement addButton;
   private final FlatButtonElement toggleRequests;
   private final ScrollableElement scrollableElement;
   private List<FriendRequestElement> friendRequestElements = new ArrayList<>();

   public FriendRequestListElement(List list) {
      super(list);
      this.filter = new InputFieldElement(CheatBreaker.getInstance().playRegular16px, "Filter", 805306367, 1879048191);
      this.username = new InputFieldElement(CheatBreaker.getInstance().playRegular16px, "Username", 805306367, 1879048191);
      this.addButton = new FlatButtonElement("ADD");
      this.toggleRequests = new FlatButtonElement("");
      this.scrollableElement = new ScrollableElement(this);
   }

   public void resetSize() {
      this.setElementSize(this.x, this.y, this.width, this.height);
   }

   @Override
   public void setElementSize(float x, float y, float width, float height) {
      super.setElementSize(x, y, width, height);
      this.scrollableElement.setElementSize(x + width - (float)4, y, (float)4, height);
      byte var5 = 22;
      int var6 = 0;

      for (FriendRequestElement var8 : this.elements) {
         if (this.isFilterMatch(var8)) {
            var8.setElementSize(x, y + (float)14 + (float)(var6 * 22), width, (float)22);
            var6++;
         }
      }

      float var9 = (float)(14 + this.elements.size() * 22 + 30);
      if (var9 < height) {
         var9 = height;
      }

      this.filter.setElementSize(0.0F, y, width, (float)13);
      this.username.setElementSize(0.0F, y + var9 - (float)13, width - (float)35, (float)13);
      this.addButton.setElementSize(width - (float)35, y + var9 - (float)13, (float)35, (float)13);
      this.toggleRequests.setElementSize(0.0F, y + var9 - (float)26, width, (float)13);
      this.scrollableElement.setScrollAmount(var9);
   }

   private boolean isFilterMatch(FriendRequestElement friendRequestElement) {
      return this.filter.getText().equals("")
         || EnumChatFormatting.getTextWithoutFormattingCodes(friendRequestElement.getFriendRequest().getUsername())
            .toLowerCase()
            .startsWith(this.filter.getText().toLowerCase());
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      if (!this.friendRequestElements.isEmpty()) {
         this.elements.removeAll(this.friendRequestElements);
         OverlayGui.getInstance().getFriendRequestsElement().resetSize();
         this.friendRequestElements.clear();
      }

      if (!CheatBreaker.getInstance().getWebsocket().isOpen()) {
         float var10002 = this.x + this.width / 2.0F;
         float var10003 = this.y + (float)10;
         CheatBreaker.getInstance().playBold18px.drawCenteredString("Connection lost", var10002, var10003, -1);
         var10002 = this.x + this.width / 2.0F;
         var10003 = this.y + (float)22;
         CheatBreaker.getInstance().playRegular16px.drawCenteredString("Please try again later.", var10002, var10003, -1);
      } else {
         GL11.glPushMatrix();
         GL11.glEnable(3089);
         OverlayGui var4 = OverlayGui.getInstance();
         this.scrollableElement.method_626(f, f2, bl);
         RenderUtil.method_499(
            (int)this.x,
            (int)this.y,
            (int)(this.x + this.width),
            (int)(this.y + this.height),
            (float)((int)((float)var4.getResolution().getScaleFactor() * var4.getScaleFactor())),
            (int)var4.getScaledWidth()
         );
         ImmutableList var5 = ImmutableList.copyOf(this.elements);

         for (FriendRequestElement var7 : (Iterable<FriendRequestElement>)(Iterable)var5) {
            if (this.isFilterMatch(var7)) {
               var7.drawElement(f, f2 - this.scrollableElement.getTranslateY(), bl);
            }
         }

         if (var5.isEmpty()) {
            float var9 = this.x + this.width / 2.0F;
            float var11 = this.y + (float)30;
            CheatBreaker.getInstance().playBold18px.drawCenteredString("No friend requests", var9, var11, -1);
         }

         this.filter.drawElement(f, f2 - this.scrollableElement.getTranslateY(), true);
         this.username.drawElement(f, f2, true);
         this.addButton.drawElement(f, f2, true);
         this.toggleRequests
            .method_256((CheatBreaker.getInstance().isAcceptingFriendRequests() ? "Disable" : "Enable") + " incoming friend requests", f, f2, true);
         GL11.glDisable(3089);
         GL11.glPopMatrix();
         this.scrollableElement.handleElementDraw(f, f2, bl);
      }
   }

   @Override
   public void handleElementMouse() {
      this.scrollableElement.handleElementMouse();
   }

   @Override
   public void handleElementUpdate() {
      this.filter.handleElementUpdate();
      this.username.handleElementUpdate();
      this.toggleRequests.handleElementUpdate();
      this.addButton.handleElementUpdate();
      this.scrollableElement.handleElementUpdate();
   }

   @Override
   public void handleElementClose() {
      this.filter.handleElementClose();
      this.scrollableElement.handleElementClose();
   }

   @Override
   public void handleElementKeyTyped(char c, int n) {
      super.handleElementKeyTyped(c, n);
      this.filter.handleElementKeyTyped(c, n);
      this.username.handleElementKeyTyped(c, n);
      this.toggleRequests.handleElementKeyTyped(c, n);
      this.addButton.handleElementKeyTyped(c, n);
      this.scrollableElement.handleElementKeyTyped(c, n);
      if (this.username.method_118() && n == 28) {
         this.method_184();
      }

      this.setElementSize(this.x, this.y, this.width, this.height);
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      this.filter.handleElementMouseClicked(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
      this.username.handleElementMouseClicked(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
      if (this.filter.method_118() && n == 1 && this.filter.getText().equals("")) {
         this.resetSize();
      }

      if (!bl) {
         return false;
      } else {
         this.addButton.handleElementMouseClicked(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
         this.toggleRequests.handleElementMouseClicked(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
         this.scrollableElement.handleElementMouseClicked(f, f2, n, bl);
         if (this.addButton.isMouseInside(f, f2 - this.scrollableElement.getTranslateY())) {
            this.method_184();
         }

         if (this.toggleRequests.isMouseInside(f, f2 - this.scrollableElement.getTranslateY())) {
            CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketClientRequestsStatus(!CheatBreaker.getInstance().isAcceptingFriendRequests()));
            CheatBreaker.getInstance().setAcceptingFriendRequests(!CheatBreaker.getInstance().isAcceptingFriendRequests());
            return false;
         } else {
            boolean var5 = false;

            for (FriendRequestElement var7 : this.elements) {
               if (this.isFilterMatch(var7)) {
                  if (var5) {
                     break;
                  }

                  var5 = var7.handleElementMouseClicked(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
               }
            }

            return var5;
         }
      }
   }

   private void method_184() {
      if (!this.username.getText().isEmpty()) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         String var1 = this.username.getText();
         if (var1.matches("([a-zA-Z0-9_]+)") && var1.length() <= 16) {
            CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketFriendRequest("", this.username.getText()));
            this.username.setText("");
         } else {
            Alert.displayMessage(EnumChatFormatting.RED + "Error!", "Incorrect username.");
         }
      }
   }

   @Override
   public boolean handleElementMouseRelease(float f, float f2, int n, boolean bl) {
      if (!bl) {
         return false;
      } else {
         this.filter.handleElementMouseRelease(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
         this.username.handleElementMouseRelease(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
         this.addButton.handleElementMouseRelease(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
         this.scrollableElement.handleElementMouseRelease(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
         boolean var5 = false;

         for (FriendRequestElement var7 : this.elements) {
            if (this.isFilterMatch(var7)) {
               if (var5) {
                  break;
               }

               var5 = var7.handleElementMouseRelease(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
            }
         }

         return var5;
      }
   }

   public FlatButtonElement getAddButton() {
      return this.addButton;
   }

   public FlatButtonElement getToggleRequests() {
      return this.toggleRequests;
   }

   public List<FriendRequestElement> getFrientRequestElementList() {
      return this.friendRequestElements;
   }
}
