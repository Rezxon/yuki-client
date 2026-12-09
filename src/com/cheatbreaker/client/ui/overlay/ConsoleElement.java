package com.cheatbreaker.client.ui.overlay;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.mainmenu.element.ScrollableElement;
import com.cheatbreaker.client.ui.overlay.element.DraggableElement;
import com.cheatbreaker.client.ui.overlay.element.FlatButtonElement;
import com.cheatbreaker.client.ui.overlay.element.InputFieldElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.websocket.shared.WSPacketConsole;
import java.util.List;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ConsoleElement extends DraggableElement {
   private final InputFieldElement textInputElement;
   private final FlatButtonElement sentButton;
   private final ScrollableElement scrollableElement;
   private final FlatButtonElement closeButton;
   private final int field_530 = 12;

   public ConsoleElement() {
      this.textInputElement = new InputFieldElement(CheatBreaker.getInstance().playRegular16px, "", 805306367, 1879048191);
      this.textInputElement.trimToLength(256);
      this.sentButton = new FlatButtonElement("SEND");
      this.scrollableElement = new ScrollableElement(this);
      this.closeButton = new FlatButtonElement("X");
   }

   @Override
   public void setElementSize(float x, float y, float width, float height) {
      super.setElementSize(x, y, width, height);
      this.textInputElement.setElementSize(x + 2.0F, y + height - (float)15, width - (float)40, (float)13);
      this.sentButton.setElementSize(x + width - (float)37, y + height - (float)15, (float)35, (float)13);
      this.scrollableElement.setElementSize(x + width - (float)6, y + (float)12 + (float)3, (float)4, height - (float)32);
      this.closeButton.setElementSize(x + width - (float)12, y + 2.0F, (float)10, (float)10);
   }

   @Override
   public void handleElementDraw(float mouseX, float mouseY, boolean bl) {
      this.drag(mouseX, mouseY);
      Gui.drawBoxWithOutLine(this.x, this.y, this.x + this.width, this.y + this.height, 0.2972973F * 1.6818181F, -16777216, -15395563);
      GL11.glPushMatrix();
      Gui.drawRect(this.x, this.y - 0.25F * 2.0F, this.x + this.width, this.y, -1357572843);
      Gui.drawRect(this.x, this.y + this.height, this.x + this.width, this.y + this.height + 0.8961039F * 0.557971F, -1357572843);
      float var10002 = this.x + (float)4;
      float var10003 = this.y + (float)3;
      CheatBreaker.getInstance().playRegular16px.drawString("Console", var10002, var10003, -1);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Gui.drawRect(this.x + 2.0F, this.y + (float)12 + (float)3, this.x + this.width - 2.0F, this.y + this.height - (float)17, -1356783327);
      this.scrollableElement.method_623(mouseX, mouseY, bl);

      try {
         if (CheatBreaker.getInstance().isConsoleAllowed()) {
            GL11.glPushMatrix();
            GL11.glEnable(3089);
            OverlayGui var4 = OverlayGui.getInstance();
            RenderUtil.method_499(
               (int)(this.x + 2.0F),
               (int)(this.y + (float)12 + (float)3),
               (int)(this.x + this.width - 2.0F),
               (int)(this.y + this.height - (float)17),
               (float)((int)((float)var4.getResolution().getScaleFactor() * var4.getScaleFactor())),
               (int)var4.getScaledWidth()
            );
            List var5 = CheatBreaker.getInstance().getConsoleLines();
            int var6 = 0;

            for (int var7 = var5.size() - 1; var7 >= 0; var7--) {
               String var8 = (String)var5.get(var7);
               String[] var9 = CheatBreaker.getInstance().playRegular16px.method_515(var8, (double)(this.width - (float)10)).split("\n");
               var6 += var9.length * 10;
               int var10 = 0;

               for (String var14 : var9) {
                  var10002 = this.x + (float)6;
                  CheatBreaker.getInstance()
                     .playRegular16px
                     .drawString(var14, var10002, this.y + this.height - (float)19 - (float)var6 + (float)(var10 * 10), -1);
                  var10++;
               }
            }

            this.scrollableElement.setScrollAmount((float)(var6 + 4));
            GL11.glDisable(3089);
            GL11.glPopMatrix();
         }
      } catch (Exception var15) {
         var15.printStackTrace();
      }

      this.scrollableElement.method_624(mouseX, mouseY, bl);
      GL11.glPopMatrix();
      this.textInputElement.drawElement(mouseX, mouseY, bl);
      this.sentButton.drawElement(mouseX, mouseY, bl);
      this.closeButton.drawElement(mouseX, mouseY, bl);
   }

   @Override
   public void handleElementUpdate() {
      this.textInputElement.handleElementUpdate();
      this.sentButton.handleElementUpdate();
      this.scrollableElement.handleElementUpdate();
      this.closeButton.handleElementUpdate();
   }

   @Override
   public void handleElementClose() {
      this.textInputElement.handleElementClose();
      this.sentButton.handleElementClose();
      this.scrollableElement.handleElementClose();
      this.closeButton.handleElementClose();
   }

   @Override
   public void handleElementKeyTyped(char c, int n) {
      if (this.textInputElement.method_118() && !this.textInputElement.getText().equals("") && n == 28) {
         this.sendCommandToServer();
      }

      this.textInputElement.handleElementKeyTyped(c, n);
      this.sentButton.handleElementKeyTyped(c, n);
      this.scrollableElement.handleElementKeyTyped(c, n);
      this.closeButton.handleElementKeyTyped(c, n);
   }

   @Override
   public boolean handleMouseClickedInternal(float f, float f2, int n) {
      if (!this.textInputElement.isMouseInside(f, f2) && this.textInputElement.method_118()) {
         this.textInputElement.method_108(false);
      }

      return false;
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      this.textInputElement.handleElementMouseClicked(f, f2, n, bl);
      this.scrollableElement.handleElementMouseClicked(f, f2, n, bl);
      if (!bl) {
         return false;
      } else {
         if (!this.textInputElement.getText().equals("") && this.sentButton.isMouseInside(f, f2)) {
            this.sendCommandToServer();
         }

         this.sentButton.handleElementMouseClicked(f, f2, n, bl);
         if (this.isMouseInside(f, f2) && f2 < this.y + (float)12) {
            this.updateDraggingPosition(f, f2);
         }

         if (this.closeButton.isMouseInside(f, f2)) {
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            OverlayGui.getInstance().removeElements(new AbstractElement[]{this});
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public void handleElementMouse() {
      this.scrollableElement.handleElementMouse();
   }

   private void sendCommandToServer() {
      String var1 = this.textInputElement.getText();
      if (!var1.equals("clear") && !var1.equals("cls")) {
         CheatBreaker.getInstance().getConsoleLines().add(EnumChatFormatting.GRAY + "> " + var1);
         CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketConsole(var1));
      } else {
         CheatBreaker.getInstance().getConsoleLines().clear();
      }

      this.textInputElement.setText("");
      this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
   }

   @Override
   public boolean handleElementMouseRelease(float f, float f2, int n, boolean bl) {
      if (!bl) {
         return false;
      } else {
         this.textInputElement.handleElementMouseRelease(f, f2, n, bl);
         this.sentButton.handleElementMouseRelease(f, f2, n, bl);
         this.scrollableElement.handleElementMouseRelease(f, f2, n, bl);
         this.closeButton.handleElementMouseRelease(f, f2, n, bl);
         return false;
      }
   }

   public InputFieldElement getTextInputElement() {
      return this.textInputElement;
   }
}
