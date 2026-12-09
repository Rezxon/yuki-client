package net.minecraft.client.gui;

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
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class ServerListEntryNormal implements GuiListExtended.IGuiListEntry {
   public static final ResourceLocation resourceLocation = new ResourceLocation("textures/gui/resource_packs.png");
   private static final Logger logger = LogManager.getLogger();
   private static final ThreadPoolExecutor field_148302_b = new ScheduledThreadPoolExecutor(
      5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
   );
   private final GuiMultiplayer field_148303_c;
   private final Minecraft field_148300_d;
   private final ServerData field_148301_e;
   private long field_148298_f;
   private String field_148299_g;
   private DynamicTexture field_148305_h;
   private ResourceLocation field_148306_i;
   private ResourceLocation resourceLocation2 = new ResourceLocation("client/icons/cb.png");
   private boolean test = false;

   public ServerListEntryNormal(GuiMultiplayer par1, ServerData par2) {
      this.field_148303_c = par1;
      this.field_148301_e = par2;
      this.field_148300_d = Minecraft.getMinecraft();
      this.field_148306_i = new ResourceLocation("servers/" + par2.serverIP + "/icon");
      if (par2.serverIP.endsWith("protocol.rip")) {
         this.test = true;
      }

      this.field_148305_h = (DynamicTexture)this.field_148300_d.getTextureManager().getTexture(this.field_148306_i);
   }

   @Override
   public void drawEntry(int n, int n2, int n3, int n4, int n5, Tessellator lIllIIlIIIIlIIllllIllllll2, int n6, int n7, boolean bl) {
      if (!this.field_148301_e.field_78841_f) {
         this.field_148301_e.field_78841_f = true;
         this.field_148301_e.pingToServer = -2L;
         this.field_148301_e.serverMOTD = "";
         this.field_148301_e.populationInfo = "";
         field_148302_b.submit(new Runnable() {
            @Override
            public void run() {
               try {
                  ServerListEntryNormal.this.field_148303_c.getOldServerPinger().ping(ServerListEntryNormal.this.field_148301_e);
               } catch (UnknownHostException var2) {
                  ServerListEntryNormal.this.field_148301_e.pingToServer = -1L;
                  ServerListEntryNormal.this.field_148301_e.serverMOTD = EnumChatFormatting.DARK_RED + "Can't resolve hostname";
               } catch (Exception var3) {
                  ServerListEntryNormal.this.field_148301_e.pingToServer = -1L;
                  ServerListEntryNormal.this.field_148301_e.serverMOTD = EnumChatFormatting.DARK_RED + "Can't connect to server.";
               }
            }
         });
      }

      GL11.glColor4f(0.85F, 0.85F, 0.85F, 1.0F);
      if (this.field_148301_e.isCheatBreaker()) {
         float f = 16.0F;
         float f2 = 8.0F;
         float f3 = 0.0F;
         float f4 = 0.0F;
         float f5 = (float)(n2 - 20);
         float f6 = (float)(n3 + 14);
         GL11.glEnable(3042);
         Minecraft.getMinecraft().renderEngine.bindTexture(this.resourceLocation2);
         GL11.glBegin(7);
         GL11.glTexCoord2d((double)(f3 / 5.0F), (double)(f4 / 5.0F));
         GL11.glVertex2d((double)f5, (double)f6);
         GL11.glTexCoord2d((double)(f3 / 5.0F), (double)((f4 + 5.0F) / 5.0F));
         GL11.glVertex2d((double)f5, (double)(f6 + f2));
         GL11.glTexCoord2d((double)((f3 + 5.0F) / 5.0F), (double)((f4 + 5.0F) / 5.0F));
         GL11.glVertex2d((double)(f5 + f), (double)(f6 + f2));
         GL11.glTexCoord2d((double)((f3 + 5.0F) / 5.0F), (double)(f4 / 5.0F));
         GL11.glVertex2d((double)(f5 + f), (double)f6);
         GL11.glEnd();
         GL11.glDisable(3042);
      }

      boolean bl2 = this.field_148301_e.version > 5;
      boolean bl3 = this.field_148301_e.version < 5;
      boolean bl4 = (bl2 || bl3) && this.field_148301_e.version != -1332;
      this.field_148300_d.fontRendererObj.drawString(this.field_148301_e.serverName, n2 + 32 + 3, n3 + 1, 16777215);
      List list = this.field_148300_d.fontRendererObj.listFormattedStringToWidth(this.field_148301_e.serverMOTD, n4 - 32 - 2);

      for (int i = 0; i < Math.min(list.size(), 2); i++) {
         this.field_148300_d
            .fontRendererObj
            .drawString((String)list.get(i), n2 + 32 + 3, n3 + 12 + this.field_148300_d.fontRendererObj.FONT_HEIGHT * i, 8421504);
      }

      String string2 = bl4 ? EnumChatFormatting.DARK_RED + this.field_148301_e.gameVersion : this.field_148301_e.populationInfo;
      int n9 = this.field_148300_d.fontRendererObj.getStringWidth(string2);
      this.field_148300_d.fontRendererObj.drawString(string2, n2 + n4 - n9 - 15 - 2, n3 + 1, 8421504);
      int n10 = 0;
      String string3 = null;
      String string;
      int n8;
      if (bl4) {
         n8 = 5;
         string = bl2 ? "Client out of date!" : "Server out of date!";
         string3 = this.field_148301_e.playerList;
      } else if (this.field_148301_e.field_78841_f && this.field_148301_e.pingToServer != -2L) {
         n8 = this.field_148301_e.pingToServer < 0L
            ? 5
            : (
               this.field_148301_e.pingToServer < 150L
                  ? 0
                  : (
                     this.field_148301_e.pingToServer < 300L
                        ? 1
                        : (this.field_148301_e.pingToServer < 600L ? 2 : (this.field_148301_e.pingToServer < 1000L ? 3 : 4))
                  )
            );
         if (this.field_148301_e.pingToServer < 0L) {
            string = "(no connection)";
         } else {
            string = this.field_148301_e.pingToServer + "ms";
            string3 = this.field_148301_e.playerList;
         }
      } else {
         n10 = 1;
         n8 = (int)(Minecraft.getSystemTime() / 100L + (long)(n * 2) & 7L);
         if (n8 > 4) {
            n8 = 8 - n8;
         }

         string = "Pinging...";
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.field_148300_d.getTextureManager().bindTexture(Gui.icons);
      Gui.drawModalRectWithCustomSizedTexture(n2 + n4 - 15, n3, (float)(n10 * 10), (float)(176 + n8 * 8), 10, 8, 256.0F, 256.0F);
      if (this.field_148301_e.getBase64EncodedIconData() != null && !this.field_148301_e.getBase64EncodedIconData().equals(this.field_148299_g)) {
         this.field_148299_g = this.field_148301_e.getBase64EncodedIconData();
         this.prepareServerIcon();
         this.field_148303_c.getServerList().saveServerList();
      }

      if (this.field_148305_h != null) {
         this.field_148300_d.getTextureManager().bindTexture(this.field_148306_i);
         Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
      }

      int n11 = n6 - n2;
      int n12 = n7 - n3;
      if (n11 >= n4 - 15 && n11 <= n4 - 5 && n12 >= 0 && n12 <= 8) {
         this.field_148303_c.func_146793_a(string);
      } else if (n11 >= n4 - n9 - 15 - 2 && n11 <= n4 - 15 - 2 && n12 >= 0 && n12 <= 8) {
         this.field_148303_c.func_146793_a(string3);
      }

      Minecraft lIIIllIllIllIlllIlIIlIlII2 = Minecraft.getMinecraft();
      if (lIIIllIllIllIlllIlIIlIlII2.gameSettings.touchscreen || bl) {
         lIIIllIllIllIlllIlIIlIlII2.getTextureManager().bindTexture(resourceLocation);
         Gui.drawRect((float)n2, (float)n3, (float)(n2 + 32), (float)(n3 + 32), -1601138544);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         int n13 = n6 - n2;
         int n14 = n7 - n3;
         boolean bl5 = this.field_148303_c.method_303(this);
         boolean bl6 = this.field_148303_c.method_306(this);
         boolean bl7 = bl5 || bl6;
         if (n13 < (bl7 ? 16 : 32)) {
            Gui.drawModalRectWithCustomSizedTexture(n2 - (bl7 ? 6 : 0), n3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
         } else {
            Gui.drawModalRectWithCustomSizedTexture(n2 - (bl7 ? 6 : 0), n3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
         }

         if (bl5) {
            if (n13 < 32 && n13 > 16 && n14 < 16) {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }

         if (bl6) {
            if (n13 < 32 && n13 > 16 && n14 > 16) {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(n2, n3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }
      }
   }

   private void prepareServerIcon() {
      if (this.field_148301_e.getBase64EncodedIconData() == null) {
         this.field_148300_d.getTextureManager().deleteTexture(this.field_148306_i);
         this.field_148305_h = null;
      } else {
         ByteBuf byteBuf = Unpooled.copiedBuffer(this.field_148301_e.getBase64EncodedIconData(), Charsets.UTF_8);
         ByteBuf byteBuf2 = Base64.decode(byteBuf);

         BufferedImage bufferedImage;
         label63: {
            try {
               bufferedImage = ImageIO.read(new ByteBufInputStream(byteBuf2));
               Validate.validState(bufferedImage.getWidth() == 64, "Must be 64 pixels wide");
               Validate.validState(bufferedImage.getHeight() == 64, "Must be 64 pixels high");
               break label63;
            } catch (Exception var8) {
               logger.error("Invalid icon for server " + this.field_148301_e.serverName + " (" + this.field_148301_e.serverIP + ")", var8);
               this.field_148301_e.setBase64EncodedIconData((String)null);
            } finally {
               byteBuf.release();
               byteBuf2.release();
            }

            return;
         }

         if (this.field_148305_h == null) {
            this.field_148305_h = new DynamicTexture(bufferedImage.getWidth(), bufferedImage.getHeight());
            this.field_148300_d.getTextureManager().loadTexture(this.field_148306_i, this.field_148305_h);
         }

         bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), this.field_148305_h.getTextureData(), 0, bufferedImage.getWidth());
         this.field_148305_h.updateDynamicTexture();
      }
   }

   @Override
   public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
      this.field_148303_c.selectServer(n);
      if (Minecraft.getSystemTime() - this.field_148298_f < 250L) {
         this.field_148303_c.connectToSelected();
      }

      this.field_148298_f = Minecraft.getSystemTime();
      Minecraft lIIIllIllIllIlllIlIIlIlII2 = Minecraft.getMinecraft();
      boolean bl2 = this.field_148303_c.method_303(this);
      boolean bl3 = this.field_148303_c.method_306(this);
      boolean bl = bl2 || bl3;
      if (n5 <= 32) {
         if (n5 < (bl ? 16 : 32)) {
            this.field_148303_c.method_307(this);
            return true;
         }

         if (n5 > 16 && n6 < 16 && bl2) {
            this.field_148303_c.method_305(this);
            return true;
         }

         if (n5 > 16 && n6 > 16 && bl3) {
            this.field_148303_c.method_304(this);
            return true;
         }
      }

      return false;
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   public ServerData getServerData() {
      return this.field_148301_e;
   }
}
