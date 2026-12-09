package com.cheatbreaker.client.ui.overlay.element;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.fading.CosineFade;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.mainmenu.element.ScrollableElement;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.util.friend.Friend;
import com.cheatbreaker.client.util.thread.AliasesThread;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

public class AliasesElement extends DraggableElement {
   private final ScrollableElement scrollContainer;
   private final Friend friend;
   private final FlatButtonElement closeButton;
   private final CosineFade cosineFade;
   private List<String> aliases = new ArrayList<>();

   public AliasesElement(Friend friend) {
      this.scrollContainer = new ScrollableElement(this);
      this.friend = friend;
      this.closeButton = new FlatButtonElement("X");
      this.cosineFade = new CosineFade(1500L);
      this.cosineFade.method_246();
      this.cosineFade.method_244();
      new AliasesThread(this).start();
   }

   private float method_546() {
      return this.cosineFade.method_242() * 2.0F - 1.0F;
   }

   @Override
   public void setElementSize(float x, float y, float width, float height) {
      super.setElementSize(x, y, width, height);
      this.scrollContainer.setElementSize(x + width - (float)4, y, (float)4, height);
      this.scrollContainer.setScrollAmount(height);
      this.closeButton.setElementSize(x + width - (float)12, y + 2.0F, (float)10, (float)10);
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      this.drag(f, f2);
      this.scrollContainer.method_626(f, f2, bl);
      Gui.drawBoxWithOutLine(this.x, this.y, this.x + this.width, this.y + this.height, 0.06666667F * 7.5F, -16777216, -14869219);
      CheatBreaker.getInstance().playRegular16px.drawString(this.friend.getName(), this.x + (float)4, this.y + (float)4, -1);
      Gui.drawRect(this.x + (float)3, this.y + (float)15, this.x + this.width - (float)3, this.y + 0.9791667F * 15.829787F, 805306367);
      if (this.aliases.isEmpty()) {
         Gui.drawRect(this.x + (float)4, this.y + this.height - (float)9, this.x + this.width - (float)4, this.y + this.height - (float)5, -13158601);
         float var4 = this.x + this.width / 2.0F - (float)10 + (this.width - (float)28) * this.method_546() / 2.0F;
         Gui.drawRect(var4, this.y + this.height - (float)9, var4 + (float)20, this.y + this.height - (float)5, -4180940);
      }

      int var7 = 0;

      for (String var6 : this.aliases) {
         float var10002 = this.x + (float)4;
         CheatBreaker.getInstance().playRegular16px.drawString(var6, var10002, this.y + (float)18 + (float)(var7 * 10), -1);
         var7++;
      }

      this.scrollContainer.handleElementDraw(f, f2, bl);
      this.closeButton.handleElementDraw(f, f2, bl);
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      if (!bl) {
         return false;
      } else {
         this.scrollContainer.handleElementMouseClicked(f, f2, n, bl);
         this.closeButton.handleElementMouseClicked(f, f2, n, bl);
         if (this.closeButton.isMouseInside(f, f2)) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            OverlayGui.getInstance().removeElements(new AbstractElement[]{this});
            return true;
         } else {
            if (this.isMouseInside(f, f2)) {
               this.updateDraggingPosition(f, f2);
            }

            return false;
         }
      }
   }

   public Friend getFriend() {
      return this.friend;
   }

   public List<String> getAliases() {
      return this.aliases;
   }
}
