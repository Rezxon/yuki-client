package net.minecraft.client.gui;

import com.cheatbreaker.client.util.ClientRef;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.awt.Desktop;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ScreenShotHelper;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiChat extends GuiScreen implements GuiYesNoCallback {
   private static final Set supportedProtocols = Sets.newHashSet("http", "https");
   private static final Logger logger = LogManager.getLogger();
   private String historyBuffer = "";
   private int sentHistoryCursor = -1;
   private boolean playerNamesFound;
   private boolean waitingOnAutocomplete;
   private int autocompleteIndex;
   private List foundPlayerNames = new ArrayList();
   private URI clickedURI;
   public GuiTextField inputField;
   private String defaultInputFieldText = "";

   public GuiChat() {
   }

   public GuiChat(String par1) {
      this.defaultInputFieldText = par1;
   }

   @Override
   public void s_() {
      Keyboard.enableRepeatEvents(true);
      this.sentHistoryCursor = this.mc.ingameGUI.getChatGUI().getSentMessages().size();
      this.inputField = new GuiTextField(this.fontRendererObj, 4, this.height - 12, this.width - 4, 12);
      this.inputField.setMaxStringLength(100);
      this.inputField.setEnableBackgroundDrawing(false);
      this.inputField.setFocused(true);
      this.inputField.setText(this.defaultInputFieldText);
      this.inputField.setCanLoseFocus(false);
   }

   @Override
   public void t_() {
      Keyboard.enableRepeatEvents(false);
      this.mc.ingameGUI.getChatGUI().resetScroll();
   }

   @Override
   public void updateScreen() {
      this.inputField.updateCursorCounter();
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      this.mc.dispatchKeypresses();
      this.waitingOnAutocomplete = false;
      if (keyCode == 15) {
         this.autocompletePlayerNames();
      } else {
         this.playerNamesFound = false;
      }

      if (keyCode == 1) {
         this.mc.displayGuiScreen((GuiScreen)null);
      } else if (keyCode == 28 || keyCode == 156) {
         String var3 = this.inputField.getText().trim();
         if (var3.length() > 0) {
            this.submitChatMessage(var3);
         }

         this.mc.displayGuiScreen((GuiScreen)null);
      } else if (keyCode == 200) {
         this.getSentHistory(-1);
      } else if (keyCode == 208) {
         this.getSentHistory(1);
      } else if (keyCode == 201) {
         this.mc.ingameGUI.getChatGUI().scroll(this.mc.ingameGUI.getChatGUI().getLineCount() - 1);
      } else if (keyCode == 209) {
         this.mc.ingameGUI.getChatGUI().scroll(-this.mc.ingameGUI.getChatGUI().getLineCount() + 1);
      } else {
         this.inputField.textboxKeyTyped(typedChar, keyCode);
      }
   }

   public void submitChatMessage(String var1) {
      this.mc.ingameGUI.getChatGUI().addToSentMessages(var1);
      this.mc.thePlayer.sendChatMessage(var1);
   }

   @Override
   public void a_() {
      super.a_();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         if (var1 > 1) {
            var1 = 1;
         }

         if (var1 < -1) {
            var1 = -1;
         }

         if (!isShiftKeyDown()) {
            var1 *= 7;
         }

         this.mc.ingameGUI.getChatGUI().scroll(var1);
      }
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (mouseButton == 0 && this.mc.gameSettings.field_255) {
         IChatComponent var4 = this.mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY());
         if (var4 != null) {
            ClickEvent var5 = var4.getChatStyle().getChatClickEvent();
            if (var5 != null) {
               if (isShiftKeyDown()) {
                  this.inputField.writeText(var4.getUnformattedTextForChat());
               } else if (var5.getAction() == ClickEvent.Action.OPEN_URL) {
                  try {
                     URI var6 = new URI(var5.getValue());
                     if (!supportedProtocols.contains(var6.getScheme().toLowerCase())) {
                        throw new URISyntaxException(var5.getValue(), "Unsupported protocol: " + var6.getScheme().toLowerCase());
                     }

                     if (this.mc.gameSettings.field_256) {
                        this.clickedURI = var6;
                        this.mc.displayGuiScreen(new GuiConfirmOpenLink(this, var5.getValue(), 0, false));
                     } else {
                        this.openLink(var6);
                     }
                  } catch (URISyntaxException var8) {
                     logger.error("Can't open url for " + var5, var8);
                  }
               } else if (var5.getAction() == ClickEvent.Action.OPEN_FILE) {
                  URI var9 = new File(var5.getValue()).toURI();
                  this.openLink(var9);
               } else if (var5.getAction() == ClickEvent.Action.SUGGEST_COMMAND) {
                  this.inputField.setText(var5.getValue());
               } else if (var5.getAction() == ClickEvent.Action.RUN_COMMAND) {
                  this.submitChatMessage(var5.getValue());
               } else if (var5.getAction() == ClickEvent.Action.TWITCH_USER_INFO_2) {
                  this.method_510(var5.getValue());
               } else if (var5.getAction() == ClickEvent.Action.COPY_SCREENSHOT) {
                  ScreenShotHelper.method_628(var5.getValue());
               } else {
                  logger.error("Don't know how to handle " + var5);
               }

               return;
            }
         }
      }

      this.inputField.mouseClicked(mouseX, mouseY, mouseButton);
      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   private void method_510(String var1) {
      File var2 = new File(this.mc.mcDataDir + File.separator + "screenshots" + File.separator + var1);
      if (var2.exists()) {
         GuiIngame.field_90 = true;
         new Thread(() -> {
            try {
               BufferedImage var2xx = ImageIO.read(var2);
               ByteArrayOutputStream var3 = new ByteArrayOutputStream();
               ImageIO.write(var2xx, "png", var3);
               URL var4 = new URL("https://api.imgur.com/3/image");
               String var5 = URLEncoder.encode("image", "UTF-8") + "=" + URLEncoder.encode(Base64.encodeBase64String(var3.toByteArray()), "UTF-8");
               var5 = var5 + "&" + URLEncoder.encode("key", "UTF-8") + "=" + URLEncoder.encode("7fd132c453b5486", "UTF-8");
               URLConnection var6 = var4.openConnection();
               var6.setDoOutput(true);
               var6.setDoInput(true);
               var6.setRequestProperty("Authorization", "Client-ID 7fd132c453b5486");
               var6.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
               OutputStreamWriter var7 = new OutputStreamWriter(var6.getOutputStream());
               var7.write(var5);
               var7.flush();
               BufferedReader var8 = new BufferedReader(new InputStreamReader(var6.getInputStream()));
               StringBuilder var9 = new StringBuilder();

               String var10;
               while ((var10 = var8.readLine()) != null) {
                  var9.append(var10).append(System.lineSeparator());
               }

               var8.close();
               GuiIngame.field_90 = false;
               Gson var11 = new GsonBuilder().create();
               JsonObject var12 = var11.fromJson(var9.toString(), JsonObject.class);
               String var13 = "https://i.imgur.com/" + var12.get("data").getAsJsonObject().get("id").getAsString() + ".png";
               this.clickedURI = new URI(var13);
               GuiConfirmOpenLink var14 = new GuiConfirmOpenLink(this, var13, 0, false);
               var14.disableSecurityWarning();
               this.mc.displayGuiScreen(var14);
            } catch (Exception var151) {
               GuiIngame.field_90 = false;
               var151.printStackTrace();
            }
         }).start();
      }
   }

   @Override
   public void confirmClicked(boolean result, int id) {
      if (id == 0) {
         if (result) {
            this.openLink(this.clickedURI);
         }

         this.clickedURI = null;
         this.mc.displayGuiScreen(this);
      }
   }

   private void openLink(URI var1) {
      try {
         Desktop.getDesktop().browse(var1);
      } catch (Throwable var3) {
         logger.error("Couldn't open link", var3);
      }
   }

   public void autocompletePlayerNames() {
      if (this.playerNamesFound) {
         this.inputField.deleteFromCursor(this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false) - this.inputField.getCursorPosition());
         if (this.autocompleteIndex >= this.foundPlayerNames.size()) {
            this.autocompleteIndex = 0;
         }
      } else {
         int var2 = this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false);
         this.foundPlayerNames.clear();
         this.autocompleteIndex = 0;
         String var3 = this.inputField.getText().substring(var2).toLowerCase();
         String var1 = this.inputField.getText().substring(0, this.inputField.getCursorPosition());
         this.sendAutocompleteRequest(var1, var3);
         if (this.foundPlayerNames.isEmpty()) {
            return;
         }

         this.playerNamesFound = true;
         this.inputField.deleteFromCursor(var2 - this.inputField.getCursorPosition());
      }

      if (this.foundPlayerNames.size() > 1) {
         StringBuilder var4 = new StringBuilder();

         for (String var1 : (Iterable<String>)(Iterable)this.foundPlayerNames) {
            if (var4.length() > 0) {
               var4.append(", ");
            }

            var4.append(var1);
         }

         this.mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(new ChatComponentText(var4.toString()), 1);
      }

      this.inputField.writeText(EnumChatFormatting.getTextWithoutFormattingCodes((String)this.foundPlayerNames.get(this.autocompleteIndex++)));
   }

   private void sendAutocompleteRequest(String var1, String var2) {
      if (var1.length() >= 1) {
         this.mc.thePlayer.sendQueue.addToSendQueue(new C14PacketTabComplete(var1));
         this.waitingOnAutocomplete = true;
      }
   }

   public void getSentHistory(int var1) {
      int var2 = this.sentHistoryCursor + var1;
      int var3 = this.mc.ingameGUI.getChatGUI().getSentMessages().size();
      if (var2 < 0) {
         var2 = 0;
      }

      if (var2 > var3) {
         var2 = var3;
      }

      if (var2 != this.sentHistoryCursor) {
         if (var2 == var3) {
            this.sentHistoryCursor = var3;
            this.inputField.setText(this.historyBuffer);
         } else {
            if (this.sentHistoryCursor == var3) {
               this.historyBuffer = this.inputField.getText();
            }

            this.inputField.setText((String)this.mc.ingameGUI.getChatGUI().getSentMessages().get(var2));
            this.sentHistoryCursor = var2;
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if ((Boolean)ClientRef.cb.getGlobalSettings().chatInputBackground.getValue()) {
         drawRect(2.0F, (float)(this.height - 14), (float)(this.width - 2), (float)(this.height - 2), Integer.MIN_VALUE);
      }

      this.inputField.drawTextBox();
      IChatComponent var4 = this.mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY());
      if (var4 != null && var4.getChatStyle().getChatHoverEvent() != null) {
         HoverEvent var5 = var4.getChatStyle().getChatHoverEvent();
         if (var5.getAction() == HoverEvent.Action.SHOW_ITEM) {
            ItemStack var6 = null;

            try {
               NBTBase var7 = JsonToNBT.func_150315_a(var5.getValue().getUnformattedText());
               if (var7 != null && var7 instanceof NBTTagCompound) {
                  var6 = ItemStack.loadItemStackFromNBT((NBTTagCompound)var7);
               }
            } catch (Exception var11) {
            }

            if (var6 != null) {
               this.renderToolTip(var6, mouseX, mouseY);
            } else {
               this.drawCreativeTabHoveringText(EnumChatFormatting.RED + "Invalid Item!", mouseX, mouseY);
            }
         } else if (var5.getAction() == HoverEvent.Action.SHOW_TEXT) {
            this.drawHoveringText(Splitter.on("\n").splitToList(var5.getValue().getFormattedText()), mouseX, mouseY);
         } else if (var5.getAction() == HoverEvent.Action.SHOW_ACHIEVEMENT) {
            StatBase var12 = StatList.getOneShotStat(var5.getValue().getUnformattedText());
            if (var12 != null) {
               IChatComponent var13 = var12.getStatName();
               ChatComponentTranslation var8 = new ChatComponentTranslation("stats.tooltip.type." + (var12.isAchievement() ? "achievement" : "statistic"));
               var8.getChatStyle().setItalic(true);
               String var9 = var12 instanceof Achievement ? ((Achievement)var12).getDescription() : null;
               ArrayList var10 = Lists.newArrayList(var13.getFormattedText(), var8.getFormattedText());
               if (var9 != null) {
                  var10.addAll(this.fontRendererObj.listFormattedStringToWidth(var9, 150));
               }

               this.drawHoveringText(var10, mouseX, mouseY);
            } else {
               this.drawCreativeTabHoveringText(EnumChatFormatting.RED + "Invalid statistic/achievement!", mouseX, mouseY);
            }
         }

         GL11.glDisable(2896);
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public void onAutocompleteResponse(String[] var1) {
      if (this.waitingOnAutocomplete) {
         this.playerNamesFound = false;
         this.foundPlayerNames.clear();

         for (String var5 : var1) {
            if (var5.length() > 0) {
               this.foundPlayerNames.add(var5);
            }
         }

         String var7 = this.inputField.getText().substring(this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false));
         String[] var8 = new String[this.foundPlayerNames.size()];

         for (int var6 = 0; var6 < this.foundPlayerNames.size(); var6++) {
            var8[var6] = EnumChatFormatting.getTextWithoutFormattingCodes((String)this.foundPlayerNames.get(var6));
         }

         String var9 = StringUtils.getCommonPrefix(var8);
         if (var9.length() > 0 && !var7.equalsIgnoreCase(var9)) {
            this.inputField
               .deleteFromCursor(this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false) - this.inputField.getCursorPosition());
            this.inputField.writeText(var9);
         } else if (this.foundPlayerNames.size() > 0) {
            this.playerNamesFound = true;
            this.autocompletePlayerNames();
         }
      }
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }
}
