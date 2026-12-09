package net.minecraft.client.gui;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GuiScreenBook extends GuiScreen {
   private static final Logger logger = LogManager.getLogger();
   private static final ResourceLocation bookGuiTextures = new ResourceLocation("textures/gui/book.png");
   private final EntityPlayer editingPlayer;
   private final ItemStack bookObj;
   private final boolean bookIsUnsigned;
   private boolean bookIsModified;
   private boolean bookGettingSigned;
   private int updateCount;
   private int bookImageWidth = 192;
   private int bookImageHeight = 192;
   private int bookTotalPages = 1;
   private int currPage;
   private NBTTagList bookPages;
   private String bookTitle = "";
   private GuiScreenBook.NextPageButton buttonNextPage;
   private GuiScreenBook.NextPageButton buttonPreviousPage;
   private GuiButton buttonDone;
   private GuiButton buttonSign;
   private GuiButton buttonFinalize;
   private GuiButton buttonCancel;

   public GuiScreenBook(EntityPlayer par1, ItemStack par2, boolean par3) {
      this.editingPlayer = par1;
      this.bookObj = par2;
      this.bookIsUnsigned = par3;
      if (par2.hasTagCompound()) {
         NBTTagCompound var4 = par2.getTagCompound();
         this.bookPages = var4.getTagList("pages", 8);
         if (this.bookPages != null) {
            this.bookPages = (NBTTagList)this.bookPages.copy();
            this.bookTotalPages = this.bookPages.tagCount();
            if (this.bookTotalPages < 1) {
               this.bookTotalPages = 1;
            }
         }
      }

      if (this.bookPages == null && par3) {
         this.bookPages = new NBTTagList();
         this.bookPages.appendTag(new NBTTagString(""));
         this.bookTotalPages = 1;
      }
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.updateCount++;
   }

   @Override
   public void s_() {
      this.buttonList.clear();
      Keyboard.enableRepeatEvents(true);
      if (this.bookIsUnsigned) {
         this.buttonList.add(this.buttonSign = new GuiButton(3, this.width / 2 - 100, 4 + this.bookImageHeight, 98, 20, I18n.format("book.signButton")));
         this.buttonList.add(this.buttonDone = new GuiButton(0, this.width / 2 + 2, 4 + this.bookImageHeight, 98, 20, I18n.format("gui.done")));
         this.buttonList
            .add(this.buttonFinalize = new GuiButton(5, this.width / 2 - 100, 4 + this.bookImageHeight, 98, 20, I18n.format("book.finalizeButton")));
         this.buttonList.add(this.buttonCancel = new GuiButton(4, this.width / 2 + 2, 4 + this.bookImageHeight, 98, 20, I18n.format("gui.cancel")));
      } else {
         this.buttonList.add(this.buttonDone = new GuiButton(0, this.width / 2 - 100, 4 + this.bookImageHeight, 200, 20, I18n.format("gui.done")));
      }

      int var1 = (this.width - this.bookImageWidth) / 2;
      byte var2 = 2;
      this.buttonList.add(this.buttonNextPage = new GuiScreenBook.NextPageButton(1, var1 + 120, var2 + 154, true));
      this.buttonList.add(this.buttonPreviousPage = new GuiScreenBook.NextPageButton(2, var1 + 38, var2 + 154, false));
      this.updateButtons();
   }

   @Override
   public void t_() {
      Keyboard.enableRepeatEvents(false);
   }

   private void updateButtons() {
      this.buttonNextPage.visible = !this.bookGettingSigned && (this.currPage < this.bookTotalPages - 1 || this.bookIsUnsigned);
      this.buttonPreviousPage.visible = !this.bookGettingSigned && this.currPage > 0;
      this.buttonDone.visible = !this.bookIsUnsigned || !this.bookGettingSigned;
      if (this.bookIsUnsigned) {
         this.buttonSign.visible = !this.bookGettingSigned;
         this.buttonCancel.visible = this.bookGettingSigned;
         this.buttonFinalize.visible = this.bookGettingSigned;
         this.buttonFinalize.enabled = this.bookTitle.trim().length() > 0;
      }
   }

   private void sendBookToServer(boolean var1) {
      if (this.bookIsUnsigned && this.bookIsModified && this.bookPages != null) {
         while (this.bookPages.tagCount() > 1) {
            String var2 = this.bookPages.getStringTagAt(this.bookPages.tagCount() - 1);
            if (var2.length() != 0) {
               break;
            }

            this.bookPages.removeTag(this.bookPages.tagCount() - 1);
         }

         if (this.bookObj.hasTagCompound()) {
            NBTTagCompound var3 = this.bookObj.getTagCompound();
            var3.setTag("pages", this.bookPages);
         } else {
            this.bookObj.setTagInfo("pages", this.bookPages);
         }

         String var10 = "MC|BEdit";
         if (var1) {
            var10 = "MC|BSign";
            this.bookObj.setTagInfo("author", new NBTTagString(this.editingPlayer.getCommandSenderName()));
            this.bookObj.setTagInfo("title", new NBTTagString(this.bookTitle.trim()));
            this.bookObj.setItem(Items.written_book);
         }

         ByteBuf var11 = Unpooled.buffer();

         try {
            new PacketBuffer(var11).writeItemStackToBuffer(this.bookObj);
            this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload(var10, var11));
         } catch (Exception var8) {
            logger.error("Couldn't send book info", var8);
         } finally {
            var11.release();
         }
      }
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.enabled) {
         if (button.id == 0) {
            this.mc.displayGuiScreen((GuiScreen)null);
            this.sendBookToServer(false);
         } else if (button.id == 3 && this.bookIsUnsigned) {
            this.bookGettingSigned = true;
         } else if (button.id == 1) {
            if (this.currPage < this.bookTotalPages - 1) {
               this.currPage++;
            } else if (this.bookIsUnsigned) {
               this.addNewPage();
               if (this.currPage < this.bookTotalPages - 1) {
                  this.currPage++;
               }
            }
         } else if (button.id == 2) {
            if (this.currPage > 0) {
               this.currPage--;
            }
         } else if (button.id == 5 && this.bookGettingSigned) {
            this.sendBookToServer(true);
            this.mc.displayGuiScreen((GuiScreen)null);
         } else if (button.id == 4 && this.bookGettingSigned) {
            this.bookGettingSigned = false;
         }

         this.updateButtons();
      }
   }

   private void addNewPage() {
      if (this.bookPages != null && this.bookPages.tagCount() < 50) {
         this.bookPages.appendTag(new NBTTagString(""));
         this.bookTotalPages++;
         this.bookIsModified = true;
      }
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      super.keyTyped(typedChar, keyCode);
      if (this.bookIsUnsigned) {
         if (this.bookGettingSigned) {
            this.keyTypedInTitle(typedChar, keyCode);
         } else {
            this.keyTypedInBook(typedChar, keyCode);
         }
      }
   }

   private void keyTypedInBook(char var1, int var2) {
      switch (var1) {
         case '\u0016':
            this.pageInsertIntoCurrent(GuiScreen.getClipboardString());
            return;
         default:
            switch (var2) {
               case 14:
                  String var3 = this.pageGetCurrent();
                  if (var3.length() > 0) {
                     this.pageSetCurrent(var3.substring(0, var3.length() - 1));
                  }

                  return;
               case 28:
               case 156:
                  this.pageInsertIntoCurrent("\n");
                  return;
               default:
                  if (ChatAllowedCharacters.isAllowedCharacter(var1)) {
                     this.pageInsertIntoCurrent(Character.toString(var1));
                  }
            }
      }
   }

   private void keyTypedInTitle(char var1, int var2) {
      switch (var2) {
         case 14:
            if (!this.bookTitle.isEmpty()) {
               this.bookTitle = this.bookTitle.substring(0, this.bookTitle.length() - 1);
               this.updateButtons();
            }

            return;
         case 28:
         case 156:
            if (!this.bookTitle.isEmpty()) {
               this.sendBookToServer(true);
               this.mc.displayGuiScreen((GuiScreen)null);
            }

            return;
         default:
            if (this.bookTitle.length() < 16 && ChatAllowedCharacters.isAllowedCharacter(var1)) {
               this.bookTitle = this.bookTitle + Character.toString(var1);
               this.updateButtons();
               this.bookIsModified = true;
            }
      }
   }

   private String pageGetCurrent() {
      return this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount() ? this.bookPages.getStringTagAt(this.currPage) : "";
   }

   private void pageSetCurrent(String var1) {
      if (this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount()) {
         this.bookPages.setTag(this.currPage, new NBTTagString(var1));
         this.bookIsModified = true;
      }
   }

   private void pageInsertIntoCurrent(String var1) {
      String var2 = this.pageGetCurrent();
      String var3 = var2 + var1;
      int var4 = this.fontRendererObj.splitStringWidth(var3 + "" + EnumChatFormatting.BLACK + "_", 118);
      if (var4 <= 118 && var3.length() < 256) {
         this.pageSetCurrent(var3);
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(bookGuiTextures);
      int var4 = (this.width - this.bookImageWidth) / 2;
      byte var5 = 2;
      method_209(var4, var5, 0, 0, this.bookImageWidth, this.bookImageHeight);
      if (this.bookGettingSigned) {
         String var6 = this.bookTitle;
         if (this.bookIsUnsigned) {
            if (this.updateCount / 6 % 2 == 0) {
               var6 = var6 + "" + EnumChatFormatting.BLACK + "_";
            } else {
               var6 = var6 + "" + EnumChatFormatting.GRAY + "_";
            }
         }

         String var7 = I18n.format("book.editTitle");
         int var8 = this.fontRendererObj.getStringWidth(var7);
         this.fontRendererObj.drawString(var7, var4 + 36 + (116 - var8) / 2, var5 + 16 + 16, 0);
         int var9 = this.fontRendererObj.getStringWidth(var6);
         this.fontRendererObj.drawString(var6, var4 + 36 + (116 - var9) / 2, var5 + 48, 0);
         Object var10 = I18n.format("book.byAuthor", this.editingPlayer.getCommandSenderName());
         int var11 = this.fontRendererObj.getStringWidth((String)var10);
         this.fontRendererObj.drawString(EnumChatFormatting.DARK_GRAY + (String)var10, var4 + 36 + (116 - var11) / 2, var5 + 48 + 10, 0);
         String var12 = I18n.format("book.finalizeWarning");
         this.fontRendererObj.drawSplitString(var12, var4 + 36, var5 + 80, 116, 0);
      } else {
         String var13 = I18n.format("book.pageIndicator", this.currPage + 1, this.bookTotalPages);
         String var14 = "";
         if (this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount()) {
            var14 = this.bookPages.getStringTagAt(this.currPage);
         }

         if (this.bookIsUnsigned) {
            if (this.fontRendererObj.getUnicodeFlag()) {
               var14 = var14 + "_";
            } else if (this.updateCount / 6 % 2 == 0) {
               var14 = var14 + "" + EnumChatFormatting.BLACK + "_";
            } else {
               var14 = var14 + "" + EnumChatFormatting.GRAY + "_";
            }
         }

         int var15 = this.fontRendererObj.getStringWidth(var13);
         this.fontRendererObj.drawString(var13, var4 - var15 + this.bookImageWidth - 44, var5 + 16, 0);
         this.fontRendererObj.drawSplitString(var14, var4 + 36, var5 + 16 + 16, 116, 0);
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public static class NextPageButton extends GuiButton {
      private final boolean field_146151_o;

      public NextPageButton(int par1, int par2, int par3, boolean par4) {
         super(par1, par2, par3, 23, 13, "");
         this.field_146151_o = par4;
      }

      @Override
      public void drawButton(Minecraft mc, int mouseX, int mouseY) {
         if (this.visible) {
            boolean var4 = mouseX >= this.xPosition
               && mouseY >= this.yPosition
               && mouseX < this.xPosition + this.width
               && mouseY < this.yPosition + this.height;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            mc.getTextureManager().bindTexture(GuiScreenBook.bookGuiTextures);
            int var5 = 0;
            int var6 = 192;
            if (var4) {
               var5 += 23;
            }

            if (!this.field_146151_o) {
               var6 += 13;
            }

            method_209(this.xPosition, this.yPosition, var5, var6, 23, 13);
         }
      }
   }
}
