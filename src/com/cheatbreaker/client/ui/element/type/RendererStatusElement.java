package com.cheatbreaker.client.ui.element.type;

import com.cheatbreaker.client.custom.AngelicaRendererIntegration;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.gui.Gui;

public class RendererStatusElement extends AbstractModulesGuiElement {
   public RendererStatusElement(float scale) {
      super(scale);
      this.height = 64;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      String active = AngelicaRendererIntegration.getActiveRendererName();
      String gpu = AngelicaRendererIntegration.getGpuName();
      String status = AngelicaRendererIntegration.getInitStatus();
      String reason = AngelicaRendererIntegration.getFallbackReason();
      boolean exp = AngelicaRendererIntegration.isExperimentalRendererActive();
      boolean fallback = AngelicaRendererIntegration.isFallbackActivated();

      int x = this.x + 2;
      int y = this.width + 2;
      Gui.drawRect((float)x, (float)y, (float)(this.x + this.y - 2), (float)(this.width + this.height - 2), 0x22000000);
      ClientRef.cb.ubuntuMedium16px.drawString("ACTIVE RENDERER: " + active.toUpperCase(), (float)(x + 4), (float)(y + 4), -1);
      ClientRef.cb.ubuntuMedium16px.drawString("GPU: " + truncate(gpu, 52), (float)(x + 4), (float)(y + 16), -4210753);
      String req = AngelicaRendererIntegration.getRequestedRendererName();
      String extra = "REQUESTED: " + req + " | MANAGED BY LAUNCHER";
      if (exp) extra += " | EXPERIMENTAL";
      if (fallback) extra += " | FALLBACK";
      ClientRef.cb.ubuntuMedium16px.drawString(truncate(extra, 60), (float)(x + 4), (float)(y + 28), fallback ? 0xFFFFAA55 : -4210753);
      ClientRef.cb.ubuntuMedium16px.drawString("STATUS: " + truncate(status, 60), (float)(x + 4), (float)(y + 40), -4210753);
      if (reason != null && reason.trim().length() > 0) {
         ClientRef.cb.ubuntuMedium16px.drawString("REASON: " + truncate(reason, 56), (float)(x + 4), (float)(y + 52), 0xFFFFAA55);
      }
   }

   private static String truncate(String s, int max) {
      if (s == null) return "";
      return s.length() <= max ? s : s.substring(0, Math.max(0, max - 3)) + "...";
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
      // Renderer selection is managed by the launcher before game start.
   }
}
