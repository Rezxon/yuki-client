package com.cheatbreaker.client.ui.overlay.friend;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.mainmenu.element.ScrollableElement;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.overlay.element.ElementListElement;
import com.cheatbreaker.client.ui.overlay.element.InputFieldElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

public class FriendsListElement extends ElementListElement<FriendElement> {
   private final InputFieldElement filterElement;
   private final ScrollableElement scrollableElement;
   private List<FriendElement> friendElements = new ArrayList<>();

   public FriendsListElement(List list) {
      super(list);
      this.filterElement = new InputFieldElement(CheatBreaker.getInstance().playRegular16px, "Filter", 805306367, 1879048191);
      this.scrollableElement = new ScrollableElement(this);
   }

   public void updateSize() {
      this.setElementSize(this.x, this.y, this.width, this.height);
   }

   @Override
   public void setElementSize(float x, float y, float width, float height) {
      super.setElementSize(x, y, width, height);
      this.filterElement.setElementSize(0.0F, y, width, (float)13);
      this.scrollableElement.setElementSize(x + width - (float)4, y, (float)4, height);
      this.elements.sort((friendElement, friendElement2) -> {
         String var2x = EnumChatFormatting.getTextWithoutFormattingCodes(friendElement.getFriend().getName());
         String var3x = EnumChatFormatting.getTextWithoutFormattingCodes(friendElement2.getFriend().getName());
         if (friendElement.getFriend().isOnline() == friendElement2.getFriend().isOnline()) {
            return var2x.compareTo(var3x);
         } else {
            return friendElement.getFriend().isOnline() ? -1 : 1;
         }
      });
      byte var5 = 22;
      int var6 = 0;

      for (FriendElement var8 : this.elements) {
         if (this.isFilterMatch(var8)) {
            var8.setElementSize(x, y + (float)14 + (float)(var6 * 22), width, (float)22);
            var6++;
         }
      }

      this.scrollableElement.setScrollAmount((float)(14 + this.elements.size() * 22));
   }

   private boolean isFilterMatch(FriendElement friendElement) {
      return this.filterElement.getText().equals("")
         || EnumChatFormatting.getTextWithoutFormattingCodes(friendElement.getFriend().getName())
            .toLowerCase()
            .startsWith(this.filterElement.getText().toLowerCase());
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      if (!this.friendElements.isEmpty()) {
         this.elements.removeAll(this.friendElements);
         OverlayGui.getInstance().getFriendsListElement().updateSize();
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

         for (FriendElement var7 : (Iterable<FriendElement>)(Iterable)var5) {
            if (this.isFilterMatch(var7)) {
               var7.drawElement(f, f2 - this.scrollableElement.getTranslateY(), bl && !this.scrollableElement.isMouseInside(f, f2));
            }
         }

         if (var5.isEmpty()) {
            float var9 = this.x + this.width / 2.0F;
            float var11 = this.y + (float)30;
            CheatBreaker.getInstance().playBold18px.drawCenteredString("No friends", var9, var11, -1);
         }

         this.filterElement.drawElement(f, f2 - this.scrollableElement.getTranslateY(), bl);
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
      this.filterElement.handleElementUpdate();
      this.scrollableElement.handleElementUpdate();
   }

   @Override
   public void handleElementClose() {
      this.filterElement.handleElementClose();
      this.scrollableElement.handleElementClose();
   }

   @Override
   public void handleElementKeyTyped(char c, int n) {
      super.handleElementKeyTyped(c, n);
      this.filterElement.handleElementKeyTyped(c, n);
      this.scrollableElement.handleElementKeyTyped(c, n);
      this.setElementSize(this.x, this.y, this.width, this.height);
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      this.filterElement.handleElementMouseClicked(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
      if (this.filterElement.method_118() && n == 1 && this.filterElement.getText().equals("")) {
         this.updateSize();
      }

      if (!bl) {
         return false;
      } else {
         this.scrollableElement.handleElementMouseClicked(f, f2, n, bl);
         boolean var5 = false;

         for (FriendElement var7 : this.elements) {
            if (this.isFilterMatch(var7)) {
               if (var5) {
                  break;
               }

               var5 = var7.handleElementMouseClicked(f, f2 - this.scrollableElement.getTranslateY(), n, bl && !this.scrollableElement.isMouseInside(f, f2));
            }
         }

         return var5;
      }
   }

   @Override
   public boolean handleElementMouseRelease(float f, float f2, int n, boolean bl) {
      this.filterElement.handleElementMouseRelease(f, f2 - this.scrollableElement.getTranslateY(), n, bl);
      this.scrollableElement.handleElementMouseRelease(f, f2, n, bl);
      if (!bl) {
         return false;
      } else {
         boolean var5 = false;

         for (FriendElement var7 : this.elements) {
            if (this.isFilterMatch(var7)) {
               if (var5) {
                  break;
               }

               var5 = var7.handleElementMouseRelease(f, f2, n, bl);
            }
         }

         return var5;
      }
   }

   public List<FriendElement> getFriendElements() {
      return this.friendElements;
   }
}
