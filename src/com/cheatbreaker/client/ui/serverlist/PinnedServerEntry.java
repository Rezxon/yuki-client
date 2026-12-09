package com.cheatbreaker.client.ui.serverlist;

import com.cheatbreaker.client.ui.util.RenderUtil;
import com.google.common.base.Charsets;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.net.UnknownHostException;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.ServerListEntryNormal;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class PinnedServerEntry implements GuiListExtended.IGuiListEntry {
   private static final Logger logger = LogManager.getLogger();
   private static final ThreadPoolExecutor executor = new ScheduledThreadPoolExecutor(
      5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
   );
   private final GuiMultiplayer guiMultiplayer;
   private final Minecraft mc;
   private final ServerData server;
   private long field_148298_f;
   private String lastIconB64;
   private DynamicTexture icon;
   private ResourceLocation serverIcon;
   private ResourceLocation starIcon = new ResourceLocation("client/icons/star-64.png");
   private ResourceLocation cbIcon = new ResourceLocation("client/icons/cb.png");

   public PinnedServerEntry(GuiMultiplayer par1, ServerData serverIn) {
      this.guiMultiplayer = par1;
      this.server = serverIn;
      this.mc = Minecraft.getMinecraft();
      this.serverIcon = new ResourceLocation("servers/" + serverIn.serverIP + "/icon");
      this.icon = (DynamicTexture)this.mc.getTextureManager().getTexture(this.serverIcon);
   }

   @Override
   public void drawEntry(int n, int n2, int n3, int n4, int n5, Tessellator tessellator, int n6, int n7, boolean bl) {
      if (!this.server.field_78841_f) {
         this.server.field_78841_f = true;
         this.server.pingToServer = -2L;
         this.server.serverMOTD = "";
         this.server.populationInfo = "";
         executor.submit(new Runnable() {
            @Override
            public void run() {
               try {
                  PinnedServerEntry.getGuiMultiplayer(PinnedServerEntry.this).getOldServerPinger().ping(PinnedServerEntry.setServer(PinnedServerEntry.this));
               } catch (UnknownHostException var2) {
                  PinnedServerEntry.setServer(PinnedServerEntry.this).pingToServer = -1L;
                  PinnedServerEntry.setServer(PinnedServerEntry.this).serverMOTD = EnumChatFormatting.DARK_RED + "Can't resolve hostname";
               } catch (Exception var3) {
                  PinnedServerEntry.setServer(PinnedServerEntry.this).pingToServer = -1L;
                  PinnedServerEntry.setServer(PinnedServerEntry.this).serverMOTD = EnumChatFormatting.DARK_RED + "Can't connect to server.";
               }
            }
         });
      }

      GL11.glColor4f(1.0F, 0.9F, 0.0F, 1.0F);
      RenderUtil.drawIcon(this.starIcon, 5.0F, (float)(n2 - 17), (float)(n3 + (this.server.isCheatBreaker() ? 4 : 12)));
      GL11.glColor4f(0.85F, 0.85F, 0.85F, 1.0F);
      if (this.server.isCheatBreaker()) {
         float var10 = 16.0F;
         float var11 = 8.0F;
         float var12 = 0.0F;
         float var13 = 0.0F;
         float var14 = (float)(n2 - 20);
         float var15 = (float)(n3 + 20);
         GL11.glEnable(3042);
         Minecraft.getMinecraft().renderEngine.bindTexture(this.cbIcon);
         GL11.glBegin(7);
         GL11.glTexCoord2d((double)(var12 / 5.0F), (double)(var13 / 5.0F));
         GL11.glVertex2d((double)var14, (double)var15);
         GL11.glTexCoord2d((double)(var12 / 5.0F), (double)((var13 + 5.0F) / 5.0F));
         GL11.glVertex2d((double)var14, (double)(var15 + var11));
         GL11.glTexCoord2d((double)((var12 + 5.0F) / 5.0F), (double)((var13 + 5.0F) / 5.0F));
         GL11.glVertex2d((double)(var14 + var10), (double)(var15 + var11));
         GL11.glTexCoord2d((double)((var12 + 5.0F) / 5.0F), (double)(var13 / 5.0F));
         GL11.glVertex2d((double)(var14 + var10), (double)var15);
         GL11.glEnd();
         GL11.glDisable(3042);
      }

      boolean var24 = this.server.version > 5;
      boolean var25 = this.server.version < 5;
      boolean var26 = (var24 || var25) && this.server.version != -1332;
      this.mc.fontRendererObj.drawString(this.server.serverName, n2 + 32 + 3, n3 + 1, 16777215);
      List var27 = this.mc.fontRendererObj.listFormattedStringToWidth(this.server.serverMOTD, n4 - 32 - 2);

      for (int var28 = 0; var28 < Math.min(var27.size(), 2); var28++) {
         this.mc.fontRendererObj.drawString((String)var27.get(var28), n2 + 32 + 3, n3 + 12 + this.mc.fontRendererObj.FONT_HEIGHT * var28, 8421504);
      }

      String var29 = var26 ? EnumChatFormatting.DARK_RED + this.server.gameVersion : this.server.populationInfo;
      int var30 = this.mc.fontRendererObj.getStringWidth(var29);
      this.mc.fontRendererObj.drawString(var29, n2 + n4 - var30 - 15 - 2, n3 + 1, 8421504);
      byte var16 = 0;
      String var17 = null;
      int var18;
      String var19;
      if (var26) {
         var18 = 5;
         var19 = var24 ? "Client out of date!" : "Server out of date!";
         var17 = this.server.playerList;
      } else if (this.server.field_78841_f && this.server.pingToServer != -2L) {
         if (this.server.pingToServer < 0L) {
            var18 = 5;
         } else if (this.server.pingToServer < 150L) {
            var18 = 0;
         } else if (this.server.pingToServer < 300L) {
            var18 = 1;
         } else if (this.server.pingToServer < 600L) {
            var18 = 2;
         } else if (this.server.pingToServer < 1000L) {
            var18 = 3;
         } else {
            var18 = 4;
         }

         if (this.server.pingToServer < 0L) {
            var19 = "(no connection)";
         } else {
            var19 = this.server.pingToServer + "ms";
            var17 = this.server.playerList;
         }
      } else {
         var16 = 1;
         var18 = (int)(Minecraft.getSystemTime() / 100L + (long)(n * 2) & 7L);
         if (var18 > 4) {
            var18 = 8 - var18;
         }

         var19 = "Pinging...";
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(Gui.icons);
      Gui.drawModalRectWithCustomSizedTexture(n2 + n4 - 15, n3, (float)(var16 * 10), (float)(176 + var18 * 8), 10, 8, 256.0F, 256.0F);
      if (this.server.getBase64EncodedIconData() != null && !this.server.getBase64EncodedIconData().equals(this.lastIconB64)) {
         this.lastIconB64 = this.server.getBase64EncodedIconData();
         this.prepareServerIcon();
         this.guiMultiplayer.getServerList().saveServerList();
      }

      if (this.icon != null) {
         this.mc.getTextureManager().bindTexture(this.serverIcon);
         Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
      }

      int var20 = n6 - n2;
      int var21 = n7 - n3;
      if (var20 >= n4 - 15 && var20 <= n4 - 5 && var21 >= 0 && var21 <= 8) {
         this.guiMultiplayer.func_146793_a(var19);
      } else if (var20 >= n4 - var30 - 15 - 2 && var20 <= n4 - 15 - 2 && var21 >= 0 && var21 <= 8) {
         this.guiMultiplayer.func_146793_a(var17);
      }

      Minecraft var22 = Minecraft.getMinecraft();
      if (var22.gameSettings.touchscreen || bl) {
         var22.getTextureManager().bindTexture(ServerListEntryNormal.resourceLocation);
         Gui.drawRect((float)n2, (float)n3, (float)(n2 + 32), (float)(n3 + 32), -1601138544);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         int var23 = n6 - n2;
         if (var23 < 32) {
            Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
         } else {
            Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
         }
      }
   }

   private void prepareServerIcon() {
      if (this.server.getBase64EncodedIconData() == null) {
         this.mc.getTextureManager().deleteTexture(this.serverIcon);
         this.icon = null;
      } else {
         ByteBuf var1 = Unpooled.copiedBuffer(this.server.getBase64EncodedIconData(), Charsets.UTF_8);
         ByteBuf var2 = Base64.decode(var1);

         BufferedImage var3;
         label63: {
            try {
               var3 = ImageIO.read(new ByteBufInputStream(var2));
               Validate.validState(var3.getWidth() == 64, "Must be 64 pixels wide");
               Validate.validState(var3.getHeight() == 64, "Must be 64 pixels high");
               break label63;
            } catch (Exception var8) {
               logger.error("Invalid icon for server " + this.server.serverName + " (" + this.server.serverIP + ")", var8);
               this.server.setBase64EncodedIconData((String)null);
            } finally {
               var1.release();
               var2.release();
            }

            return;
         }

         if (this.icon == null) {
            this.icon = new DynamicTexture(var3.getWidth(), var3.getHeight());
            this.mc.getTextureManager().loadTexture(this.serverIcon, this.icon);
         }

         var3.getRGB(0, 0, var3.getWidth(), var3.getHeight(), this.icon.getTextureData(), 0, var3.getWidth());
         this.icon.updateDynamicTexture();
      }
   }

   @Override
   public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
      this.guiMultiplayer.selectServer(n);
      if (Minecraft.getSystemTime() - this.field_148298_f < 250L) {
         this.guiMultiplayer.connectToSelected();
      }

      this.field_148298_f = Minecraft.getSystemTime();
      if (n5 <= 32 && n5 < 32) {
         this.mc.setServerData(this.server);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   public ServerData getServer() {
      return this.server;
   }

   public static ServerData setServer(PinnedServerEntry cBServerListEntryNormal) {
      return cBServerListEntryNormal.server;
   }

   public static GuiMultiplayer getGuiMultiplayer(PinnedServerEntry cBServerListEntryNormal) {
      return cBServerListEntryNormal.guiMultiplayer;
   }
}
