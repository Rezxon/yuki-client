package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.ClickEvent;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * Native re-implementation of KeyMod v1.2 (by reximian9k) for this client.
 * The original jar targets SRG names, so the HUD is reproduced here with the
 * exact geometry, colours and behaviour of KeyMod.
 */
public class KeyModModule extends AbstractModule {
   private static final int DEFAULT_ACCENT = 0xFF4286F4;
   private static final int DEFAULT_PRESSED = 0xFF41F4BE;
   private static final int DEFAULT_CPS = 0xFFFF3642;
   private static final int DEFAULT_BACKGROUND = 0x500F0F0F;
   /** Diagnostic output, enabled with {@code -Dyuki.keymod.debug=true}. */
   private static final boolean DEBUG = Boolean.getBoolean("yuki.keymod.debug");

   private final List<Long> clicks = new ArrayList<>();

   private final Setting textSetting;
   private final Setting textShadow;
   private final Setting showSidebar;
   private final Setting showDivider;
   private final Setting showWasd;
   private final Setting showCps;
   private final Setting showCircle;
   private final Setting textColor;
   private final Setting sidebarColor;
   private final Setting dividerColor;
   private final Setting wasdColor;
   private final Setting wasdPressedColor;
   private final Setting cpsColor;
   private final Setting backgroundColor;
   private final Setting circleColor;
   private final Setting circleHorizontalSensitivity;
   private final Setting circleVerticalSensitivity;
   private final Setting circleHorizontalSmoothing;
   private final Setting circleVerticalSmoothing;

   private float dotX;
   private float dotY;
   private float targetX;
   private float targetY;
   private long lastMouseMove;
   private long lastDebugLog;

   public KeyModModule() {
      super("KeyMod");
      this.setDescription("KeyMod style HUD: text, sidebar, WASD, CPS and a mouse circle.");
      this.setCreators(new String[]{"reximian9k"});
      this.setDefaultAnchor(CBGuiAnchor.LEFT_TOP);
      this.setDefaultTranslations(8.0F, 13.0F);
      this.setPreviewLabel("KeyMod", 1.5F);

      new Setting(this, "label").setValue("Text");
      this.textSetting = new Setting(this, "KeyMod Text").setValue("<('o'<) Updated!");
      this.textShadow = new Setting(this, "Text Shadow").setValue(true);

      new Setting(this, "label").setValue("Elements");
      this.showSidebar = new Setting(this, "Show Sidebar").setValue(true);
      this.showDivider = new Setting(this, "Show Divider").setValue(true);
      this.showWasd = new Setting(this, "Show WASD").setValue(true);
      this.showCps = new Setting(this, "Show CPS").setValue(true);
      this.showCircle = new Setting(this, "Show Mouse Circle").setValue(true);

      new Setting(this, "label").setValue("Colors");
      this.textColor = new Setting(this, "Text Color").setValue(DEFAULT_ACCENT).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.sidebarColor = new Setting(this, "Sidebar Color").setValue(DEFAULT_ACCENT).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.dividerColor = new Setting(this, "Divider Color").setValue(DEFAULT_ACCENT).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.wasdColor = new Setting(this, "WASD Color").setValue(DEFAULT_ACCENT).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.wasdPressedColor = new Setting(this, "WASD Pressed Color").setValue(DEFAULT_PRESSED).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.cpsColor = new Setting(this, "CPS Color").setValue(DEFAULT_CPS).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.backgroundColor = new Setting(this, "Background Color").setValue(DEFAULT_BACKGROUND).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.circleColor = new Setting(this, "Mouse Circle Color").setValue(DEFAULT_ACCENT).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);

      new Setting(this, "label").setValue("Mouse Circle");
      this.circleHorizontalSensitivity = new Setting(this, "Circle Horizontal Sensitivity").setValue(6.0F).method_467(0.0F, 20.0F);
      this.circleVerticalSensitivity = new Setting(this, "Circle Vertical Sensitivity").setValue(2.5F).method_467(0.0F, 20.0F);
      this.circleHorizontalSmoothing = new Setting(this, "Circle Horizontal Smoothing").setValue(1.2F).method_467(0.0F, 10.0F);
      this.circleVerticalSmoothing = new Setting(this, "Circle Vertical Smoothing").setValue(0.9F).method_467(0.0F, 10.0F);

      this.addEvent(GuiDrawEvent.class, this::onGuiDraw);
      this.addEvent(ClickEvent.class, this::onClick);
      this.addEvent(TickEvent.class, this::onTick);
      this.setDefaultState(true);
   }

   public Setting getTextSetting() {
      return this.textSetting;
   }

   public int getCps() {
      return this.clicks.size();
   }

   private void onTick(Object event) {
      long cutoff = System.currentTimeMillis() - 1000L;
      this.clicks.removeIf(click -> click < cutoff);
   }

   private void onClick(Object event) {
      if (((ClickEvent)event).getMouseButton() == 0) {
         this.clicks.add(System.currentTimeMillis());
      }
   }

   private void onGuiDraw(Object event) {
      if (DEBUG) {
         long now = System.currentTimeMillis();
         if (now - this.lastDebugLog > 1000L) {
            this.lastDebugLog = now;
            ScaledResolution resolution = ((GuiDrawEvent)event).getResolution();
            System.out.println(
               "[KeyMod] event renderHud=" + this.isRenderHud()
                  + " editable=" + this.isIsEditable()
                  + " anchor=" + this.guiAnchor
                  + " tx=" + this.method_205()
                  + " ty=" + this.method_204()
                  + " res=" + resolution.getScaledWidth() + "x" + resolution.getScaledHeight()
            );
         }
      }

      if (!this.isRenderHud()) {
         return;
      }

      Minecraft minecraft = this.minecraft;
      FontRenderer fontRenderer = minecraft.fontRendererObj;
      String text = String.valueOf(this.textSetting.getValue());
      int bodyWidth = Math.max(fontRenderer.getStringWidth(text), 60);
      int totalWidth = bodyWidth + 58;

      this.updateMouseCircle(minecraft);

      GL11.glPushMatrix();
      this.setDimensions((float)totalWidth, 48.0F);
      this.scaleAndTranslate(((GuiDrawEvent)event).getResolution());
      GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LINE_BIT | GL11.GL_POINT_BIT | GL11.GL_CURRENT_BIT);
      GL11.glDisable(GL11.GL_TEXTURE_2D);
      GL11.glDisable(GL11.GL_LIGHTING);
      GL11.glEnable(GL11.GL_BLEND);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);

      this.drawQuad(0, 14, bodyWidth, 21, this.backgroundColor.getColorValue());
      this.drawPolygon(
         this.backgroundColor.getColorValue(),
         new int[]{
            bodyWidth,
            14,
            bodyWidth,
            35,
            bodyWidth + 15,
            48,
            bodyWidth + 58,
            48,
            bodyWidth + 58,
            14
         }
      );

      if ((Boolean)this.showSidebar.getValue()) {
         this.drawQuad(-1, 14, 3, 21, this.sidebarColor.getColorValue());
      }

      if ((Boolean)this.showDivider.getValue()) {
         GL11.glLineWidth(3.0F);
         this.setColor(this.dividerColor.getColorValue());
         GL11.glBegin(GL11.GL_LINES);
         GL11.glVertex2f((float)(totalWidth - 42), -6.0F);
         GL11.glVertex2f((float)(totalWidth - 42), 12.0F);
         GL11.glEnd();
      }

      if ((Boolean)this.showCircle.getValue()) {
         int centerX = totalWidth - 24;
         int centerY = 31;
         GL11.glPointSize(4.0F);
         this.setColor(this.circleColor.getColorValue());
         GL11.glBegin(GL11.GL_POINTS);
         GL11.glVertex2f((float)centerX, (float)centerY);
         GL11.glEnd();
         GL11.glLineWidth(5.0F);
         this.setColor(this.circleColor.getColorValue());
         GL11.glBegin(GL11.GL_LINE_LOOP);

         for (int i = 0; i < 360; i++) {
            float angle = (float)(i * Math.PI / 180.0);
            GL11.glVertex2f(
               (float)centerX + this.dotX + MathHelper.cos(angle) * 5.0F,
               (float)centerY + this.dotY + MathHelper.sin(angle) * 5.0F
            );
         }

         GL11.glEnd();
      }

      GL11.glEnable(GL11.GL_TEXTURE_2D);
      GL11.glDisable(GL11.GL_BLEND);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

      fontRenderer.drawString(text, 0.0F, 0.0F, this.textColor.getColorValue(), (Boolean)this.textShadow.getValue());

      if ((Boolean)this.showWasd.getValue()) {
         GameSettings gameSettings = minecraft.gameSettings;
         int wasdX = totalWidth - 26;
         int wasdY = -6;
         int wasd = this.wasdColor.getColorValue();
         int pressed = this.wasdPressedColor.getColorValue();
         fontRenderer.drawString("W", (float)wasdX, (float)wasdY, gameSettings.keyBinding.getIsKeyPressed() ? pressed : wasd, false);
         fontRenderer.drawString("S", (float)wasdX, (float)(wasdY + 10), gameSettings.keyBinding3.getIsKeyPressed() ? pressed : wasd, false);
         fontRenderer.drawString("A", (float)(wasdX - 10), (float)(wasdY + 10), gameSettings.keyBinding2.getIsKeyPressed() ? pressed : wasd, false);
         fontRenderer.drawString("D", (float)(wasdX + 10), (float)(wasdY + 10), gameSettings.keyBinding4.getIsKeyPressed() ? pressed : wasd, false);
      }

      if ((Boolean)this.showCps.getValue()) {
         int cpsX = 32;
         int cpsY = 21;
         int cps = this.cpsColor.getColorValue();
         String label = " CPS";
         fontRenderer.drawString(label, (float)(cpsX - fontRenderer.getStringWidth(label) / 2 + 2), (float)cpsY, cps, false);
         fontRenderer.drawString(String.valueOf(this.getCps()), (float)(cpsX - 20), (float)cpsY, cps, false);
      }

      GL11.glPopAttrib();
      GL11.glPopMatrix();
   }

   private void updateMouseCircle(Minecraft minecraft) {
      long now = System.currentTimeMillis();
      if (minecraft.mouseHelper != null && (minecraft.mouseHelper.deltaX != 0 || minecraft.mouseHelper.deltaY != 0)) {
         this.lastMouseMove = now;
         this.targetX = MathHelper.clamp_float(
            (float)minecraft.mouseHelper.deltaX * (Float)this.circleHorizontalSensitivity.getValue(), -12.0F, 12.0F
         );
         this.targetY = MathHelper.clamp_float(
            (float)(-minecraft.mouseHelper.deltaY) * (Float)this.circleVerticalSensitivity.getValue(), -10.0F, 10.0F
         );
      } else if (now - this.lastMouseMove >= 45L) {
         this.targetX = 0.0F;
         this.targetY = 0.0F;
      }

      float smoothX = (Float)this.circleHorizontalSmoothing.getValue();
      float smoothY = (Float)this.circleVerticalSmoothing.getValue();
      if (this.dotX < this.targetX) {
         this.dotX = Math.min(this.dotX + smoothX, this.targetX);
      } else if (this.dotX > this.targetX) {
         this.dotX = Math.max(this.dotX - smoothX, this.targetX);
      }

      if (this.dotY < this.targetY) {
         this.dotY = Math.min(this.dotY + smoothY, this.targetY);
      } else if (this.dotY > this.targetY) {
         this.dotY = Math.max(this.dotY - smoothY, this.targetY);
      }
   }

   private void drawQuad(int x, int y, int width, int height, int color) {
      this.setColor(color);
      GL11.glBegin(GL11.GL_QUADS);
      GL11.glVertex2f((float)x, (float)y);
      GL11.glVertex2f((float)x, (float)(y + height));
      GL11.glVertex2f((float)(x + width), (float)(y + height));
      GL11.glVertex2f((float)(x + width), (float)y);
      GL11.glEnd();
   }

   private void drawPolygon(int color, int[] points) {
      this.setColor(color);
      GL11.glBegin(GL11.GL_POLYGON);

      for (int i = 0; i < points.length; i += 2) {
         GL11.glVertex2f((float)points[i], (float)points[i + 1]);
      }

      GL11.glEnd();
   }

   private void setColor(int color) {
      GL11.glColor4f(
         (float)(color >> 16 & 0xFF) / 255.0F,
         (float)(color >> 8 & 0xFF) / 255.0F,
         (float)(color & 0xFF) / 255.0F,
         (float)(color >> 24 & 0xFF) / 255.0F
      );
   }
}
