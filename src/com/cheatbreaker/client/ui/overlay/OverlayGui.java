package com.cheatbreaker.client.ui.overlay;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.AbstractGui;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.overlay.element.ElementListElement;
import com.cheatbreaker.client.ui.overlay.element.FlatButtonElement;
import com.cheatbreaker.client.ui.overlay.element.MessagesElement;
import com.cheatbreaker.client.ui.overlay.element.RadioElement;
import com.cheatbreaker.client.ui.overlay.friend.FriendElement;
import com.cheatbreaker.client.ui.overlay.friend.FriendRequest;
import com.cheatbreaker.client.ui.overlay.friend.FriendRequestElement;
import com.cheatbreaker.client.ui.overlay.friend.FriendRequestListElement;
import com.cheatbreaker.client.ui.overlay.friend.FriendsListElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.dash.DashUtil;
import com.cheatbreaker.client.util.friend.Friend;
import com.cheatbreaker.client.util.friend.Status;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class OverlayGui extends AbstractGui {
   private static OverlayGui instance;
   private final FriendsListElement friendsListElement;
   private final FriendRequestListElement friendRequestsElement;
   private final int field_652 = 140;
   private final int field_653 = 28;
   private final FlatButtonElement requestsButton;
   private final FlatButtonElement friendsButton;
   private ElementListElement<?> selectedElement;
   private final RadioElement radioElement;
   private MessagesElement messagesElement;
   private long initGuiMillis;
   private Queue<Alert> alertQueue = new LinkedList<>();
   private List<Alert> alertList = new ArrayList<>();
   private GuiScreen context;
   private long revertToContextTime;

   public OverlayGui() {
      ArrayList var1 = new ArrayList();
      CheatBreaker.getInstance().getFriendsManager().getFriends().forEach((string, friend) -> var1.add(new FriendElement(friend)));
      this.setElementsAndUpdateSize(
         new AbstractElement[]{
            this.friendsListElement = new FriendsListElement(var1),
            this.friendRequestsElement = new FriendRequestListElement(new ArrayList()),
            this.friendsButton = new FlatButtonElement("REQUESTS"),
            this.requestsButton = new FlatButtonElement("FRIENDS"),
            this.radioElement = new RadioElement()
         }
      );
      this.setElements(new AbstractElement[]{this.friendsListElement, this.friendRequestsElement, this.friendsButton, this.requestsButton});
      this.selectedElement = this.friendsListElement;
   }

   public void method_323(Friend friend) {
      try {
         MessagesElement var2 = null;

         for (AbstractElement var4 : this.elements2) {
            if (var4 instanceof MessagesElement) {
               var2 = (MessagesElement)var4;
            }
         }

         if (var2 == null) {
            this.elements2.add(this.messagesElement = new MessagesElement(friend));
            this.messagesElement.setElementSize((float)170, (float)30, (float)245, (float)150);
         } else {
            this.elements2.add(this.elements2.remove(this.elements2.indexOf(var2)));
            var2.setFriend(friend);
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   @Override
   public void s_() {
      Keyboard.enableRepeatEvents(true);
      this.initGuiMillis = System.currentTimeMillis();
      if (this.mc.guiScreen != this) {
         this.handleMouseInput();
      }

      this.requestsButton.setElementSize(0.0F, (float)28, 96.976746F * 0.71666664F, (float)20);
      this.friendsButton.setElementSize(55.315384F * 1.2745098F, (float)28, 0.5588235F * 124.36842F, (float)20);
      float var1 = (float)28 + this.requestsButton.getHeight() + 1.0F;
      this.friendsListElement.setElementSize(0.0F, var1, (float)140, this.getScaledWidth() - var1);
      this.friendRequestsElement.setElementSize(0.0F, var1, (float)140, this.getScaledWidth() - var1);
      float var2 = (float)190;
      this.radioElement.setElementSize(this.getScaledHeight() - var2 - (float)20, (float)20, var2, (float)28);
   }

   @Override
   public void a_() {
      super.a_();
      this.method_427();
   }

   @Override
   public void drawMenu(float f, float f2) {
      GL11.glClear(256);
      this.method_559(this.getScaledHeight(), this.getScaledWidth());
      drawRect(0.0F, 0.0F, (float)140, this.getScaledWidth(), -14671840);
      drawRect((float)140, 0.0F, (float)141, this.getScaledWidth(), -15395563);
      drawRect(0.0F, 0.0F, (float)140, (float)28, -15395563);
      drawRect((float)6, (float)6, (float)22, (float)22, Friend.getStatusColor(CheatBreaker.getInstance().getStatusEnum()));
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      ResourceLocation var3 = CheatBreaker.getInstance().getHeadLocation(this.mc.getSession().getUsername(), this.mc.getSession().getPlayerID());
      RenderUtil.drawIcon(var3, (float)7, (float)7, (float)7);
      CheatBreaker.getInstance().playRegular14px.drawString(this.mc.getSession().getUsername(), (float)28, (float)6, -1);
      CheatBreaker.getInstance().playRegular12px.drawString(CheatBreaker.getInstance().getStatusString(), (float)28, (float)15, -5460820);
      boolean var4 = f > (float)6 && f < (float)134 && f2 > (float)6 && f2 < (float)22;
      if (this.isMouseHovered(this.requestsButton, f, f2, new AbstractElement[0]) && var4 && CheatBreaker.getInstance().getWebsocket().isOpen()) {
         drawRect((float)22, 0.0F, (float)140, (float)28, -15395563);
         drawRect((float)24, (float)6, (float)40, (float)22, Friend.getStatusColor(Status.ONLINE));
         drawRect((float)42, (float)6, (float)58, (float)22, Friend.getStatusColor(Status.AWAY));
         drawRect((float)60, (float)6, (float)76, (float)22, Friend.getStatusColor(Status.BUSY));
         drawRect((float)78, (float)6, (float)94, (float)22, Friend.getStatusColor(Status.OFFLINE));
         GL11.glColor4f(1.2553191F * 0.11949153F, 0.30555555F * 0.4909091F, 0.885F * 0.16949153F, 1.0F);
         RenderUtil.drawIcon(var3, (float)7, (float)25, (float)7);
         RenderUtil.drawIcon(var3, (float)7, (float)43, (float)7);
         RenderUtil.drawIcon(var3, (float)7, (float)61, (float)7);
         RenderUtil.drawIcon(var3, (float)7, (float)79, (float)7);
      }

      this.selectedElement.drawElement(f, f2, this.isMouseHovered(this.friendsButton, f, f2, new AbstractElement[0]));
      drawRect(51.369568F * 1.3529412F, (float)28, 0.74025977F * 95.23684F, (float)28 + this.requestsButton.getHeight(), -14869219);
      drawRect(0.0F, (float)28 + this.requestsButton.getHeight(), (float)140, (float)28 + this.requestsButton.getHeight() + 1.0F, -15395563);
      this.drawElements(f, f2, new AbstractElement[]{this.friendsListElement, this.friendRequestsElement});
   }

   @Override
   public void keyTyped(char c, int n) {
      if (n == 15 && Keyboard.isKeyDown(42) && System.currentTimeMillis() - this.initGuiMillis > 200L || n == 1) {
         this.revertToContextTime = System.currentTimeMillis();
         this.mc.displayGuiScreen(this.context);
      }

      this.handleKeyTyped(c, n);
      if (n == 59 && CheatBreaker.getInstance().isConsoleAllowed()) {
         boolean var3 = true;

         for (AbstractElement var5 : this.elements2) {
            if (var5 instanceof ConsoleElement) {
               var3 = false;
            }
         }

         if (var3) {
            ConsoleElement var6;
            this.addElements(new AbstractElement[]{var6 = new ConsoleElement()});
            var6.setElementSize((float)60, (float)30, (float)300, (float)145);
         }
      }
   }

   @Override
   public void onMouseClicked(float f, float f2, int n) {
      this.selectedElement.handleElementMouseClicked(f, f2, n, this.isMouseHovered(this.friendsButton, f, f2, new AbstractElement[0]));
      this.onMouseClicked(f, f2, n, new AbstractElement[]{this.friendsListElement, this.friendRequestsElement});
      boolean var4 = this.isMouseHovered(this.requestsButton, f, f2, new AbstractElement[0]);
      if (var4 && this.requestsButton.isMouseInside(f, f2) && this.selectedElement != this.friendsListElement) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.selectedElement = this.friendsListElement;
      } else if (var4 && this.friendsButton.isMouseInside(f, f2) && this.selectedElement != this.friendRequestsElement) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.selectedElement = this.friendRequestsElement;
      }

      boolean var5 = f > (float)6 && f < (float)134 && f2 > (float)6 && f2 < (float)22;
      if (var4 && var5 && CheatBreaker.getInstance().getWebsocket().isOpen()) {
         boolean var6 = f > (float)24 && f < (float)40;
         boolean var7 = f > (float)42 && f < (float)58;
         boolean var8 = f > (float)60 && f < (float)76;
         boolean var9 = f > (float)78 && f < (float)94;
         if (var6) {
            CheatBreaker.getInstance().setStatus(Status.ONLINE);
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         } else if (var7) {
            CheatBreaker.getInstance().setStatus(Status.AWAY);
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         } else if (var8) {
            CheatBreaker.getInstance().setStatus(Status.BUSY);
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         } else if (var9) {
            CheatBreaker.getInstance().setStatus(Status.OFFLINE);
            this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         }

         CheatBreaker.getInstance().getWebsocket().updateClientStatus();
      }
   }

   @Override
   public void onMouseReleased(float f, float f2, int n) {
      this.handleMouseReleased(f, f2, n);
   }

   @Override
   public void t_() {
      Keyboard.enableRepeatEvents(false);
      this.context = null;
      this.method_426();
      this.mc.entityRenderer.method_142();
   }

   @Override
   public void updateScreen() {
      if (this.context != null) {
         this.context.updateScreen();
      }

      this.requestsButton.method_255("FRIENDS (" + this.friendsListElement.getElements().size() + ")");
      this.friendsButton
         .method_255("REQUESTS (" + this.friendRequestsElement.getElements().stream().filter(par1 -> !par1.getFriendRequest().isFriend()).count() + ")");
      this.method_429();
   }

   public void pollNotifications() {
      this.alertList.removeIf(Alert::method_564);
      if (!this.alertQueue.isEmpty()) {
         boolean var1 = true;

         for (Alert var3 : this.alertList) {
            if (!var3.method_566()) {
               var1 = false;
            }
         }

         if (var1) {
            Alert var4 = this.alertQueue.poll();
            var4.method_567(this.getScaledWidth() - (float)Alert.method_561());
            this.alertList.forEach(alert1 -> alert1.method_567(alert1.getMaxHeight() - (float)Alert.method_561()));
            this.alertList.add(var4);
         }
      }
   }

   public void renderGameOverlay() {
      this.alertList.forEach(Alert::drawAlert);
      if (this.mc != null
         && this.mc.currentScreen == null
         && (Boolean)CheatBreaker.getInstance().getGlobalSettings().pinRadio.getValue()
         && DashUtil.isPlayerNotNull()) {
         this.radioElement.drawElement(0.0F, 0.0F, false);
      }
   }

   @Override
   public void setWorldAndResolution(Minecraft minecraft, int n, int n2) {
      if (this.context != null) {
         this.context.setWorldAndResolution(minecraft, n, n2);
      }

      float var4 = this.getScaledWidth();
      super.setWorldAndResolution(minecraft, n, n2);
      this.alertList.forEach(alert -> this.method_320(var4, (Alert)alert));
      this.alertQueue.forEach(alert -> this.method_322(var4, (Alert)alert));
   }

   private void renderAlert(Alert alert, float f) {
      alert.setX(this.getScaledHeight() - (float)Alert.method_562());
      alert.setLastHeight(alert.getLastHeight() + f);
      alert.setHeight(alert.getMaxHeight() + f);
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      if (this.context != null) {
         this.context.drawScreen(-1, -1, f);
      }

      super.drawScreen(n, n2, f);
   }

   public void setSection(String string) {
      this.queueAlert("", string);
   }

   public void queueAlert(String string, String string2) {
      int var3 = Alert.method_562();
      string2 = CheatBreaker.getInstance().playRegular16px.method_515(string2, (double)(var3 - 10));
      Alert var4 = new Alert(string, string2.split("\n"), this.getScaledHeight() - (float)var3, this.getScaledWidth());
      var4.showTitleBar(string.equals(""));
      this.alertQueue.add(var4);
   }

   public void handleFriend(Friend friend, boolean add) {
      if (add) {
         this.friendsListElement.getElements().add(new FriendElement(friend));
      } else {
         this.friendsListElement.getElements().removeIf(friendElement -> friendElement.getFriend() == friend);
      }

      this.friendsListElement.updateSize();
   }

   public void handleFriendRequest(FriendRequest friendRequest, boolean add) {
      if (add) {
         this.friendRequestsElement.getElements().add(new FriendRequestElement(friendRequest));
      } else {
         this.friendRequestsElement.getElements().removeIf(friendRequestElement -> friendRequestElement.getFriendRequest() == friendRequest);
      }

      this.friendRequestsElement.resetSize();
   }

   public static OverlayGui createInstance(GuiScreen guiScreen) {
      if (guiScreen != instance) {
         getInstance().context = guiScreen;
      }

      return getInstance();
   }

   public static OverlayGui getInstance() {
      return instance;
   }

   public static void setInstance(OverlayGui instance) {
      OverlayGui.instance = instance;
   }

   public FriendsListElement getFriendsListElement() {
      return this.friendsListElement;
   }

   public FriendRequestListElement getFriendRequestsElement() {
      return this.friendRequestsElement;
   }

   public long getRevertToContextTime() {
      return this.revertToContextTime;
   }

   private void method_322(float var1, Alert var2) {
      this.renderAlert(var2, this.getScaledWidth() - var1);
   }

   private void method_320(float var1, Alert var2) {
      this.renderAlert(var2, this.getScaledWidth() - var1);
   }
}
