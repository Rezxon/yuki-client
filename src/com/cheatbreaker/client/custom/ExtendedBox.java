package com.cheatbreaker.client.custom;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.opengl.GL11;

public class ExtendedBox extends Gui {
   private final FontRenderer fontRenderer;
   private final int field_16;
   private final int field_17;
   private final int field_18;
   private final int field_19;
   private String string = "";
   private int field_21 = 180;
   private int field_22;
   private boolean field_23 = true;
   private boolean field_24 = true;
   private boolean field_25;
   private boolean field_26 = true;
   private int field_27;
   private int field_28;
   private int field_29;
   private int field_30 = 14737632;
   private int field_31 = 7368816;
   private boolean field_32 = true;

   public ExtendedBox(FontRenderer var1, int var2, int var3, int var4, int var5) {
      this.fontRenderer = var1;
      this.field_16 = var2;
      this.field_17 = var3;
      this.field_18 = var4;
      this.field_19 = var5;
   }

   public void method_25() {
      this.field_22++;
   }

   public void method_31(String var1) {
      if (var1.length() > this.field_21) {
         this.string = var1.substring(0, this.field_21);
      } else {
         this.string = var1;
      }

      this.method_3();
   }

   public String method_21() {
      return this.string;
   }

   public String method_16() {
      int var1 = this.field_28 < this.field_29 ? this.field_28 : this.field_29;
      int var2 = this.field_28 < this.field_29 ? this.field_29 : this.field_28;
      return this.string.substring(var1, var2);
   }

   public void method_23(String var1) {
      String var2 = "";
      String var3 = ChatAllowedCharacters.filerAllowedCharacters(var1);
      int var4 = this.field_28 < this.field_29 ? this.field_28 : this.field_29;
      int var5 = this.field_28 < this.field_29 ? this.field_29 : this.field_28;
      int var6 = this.field_21 - this.string.length() - (var4 - this.field_29);
      boolean var7 = false;
      if (this.string.length() > 0) {
         var2 = var2 + this.string.substring(0, var4);
      }

      int var8;
      if (var6 < var3.length()) {
         var2 = var2 + var3.substring(0, var6);
         var8 = var6;
      } else {
         var2 = var2 + var3;
         var8 = var3.length();
      }

      if (this.string.length() > 0 && var5 < this.string.length()) {
         var2 = var2 + this.string.substring(var5);
      }

      this.string = var2;
      this.method_7(var4 - this.field_29 + var8);
   }

   public void method_27(int var1) {
      if (this.string.length() != 0) {
         if (this.field_29 != this.field_28) {
            this.method_23("");
         } else {
            this.method_22(this.method_17(var1) - this.field_28);
         }
      }
   }

   public void method_22(int var1) {
      if (this.string.length() != 0) {
         if (this.field_29 != this.field_28) {
            this.method_23("");
         } else {
            boolean var2 = var1 < 0;
            int var3 = var2 ? this.field_28 + var1 : this.field_28;
            int var4 = var2 ? this.field_28 : this.field_28 + var1;
            String var5 = "";
            if (var3 >= 0) {
               var5 = this.string.substring(0, var3);
            }

            if (var4 < this.string.length()) {
               var5 = var5 + this.string.substring(var4);
            }

            this.string = var5;
            if (var2) {
               this.method_7(var1);
            }
         }
      }
   }

   public int method_17(int var1) {
      return this.method_28(var1, this.method_14());
   }

   public int method_28(int var1, int var2) {
      return this.method_30(var1, this.method_14(), true);
   }

   public int method_30(int var1, int var2, boolean var3) {
      int var4 = var2;
      boolean var5 = var1 < 0;
      int var6 = Math.abs(var1);

      for (int var7 = 0; var7 < var6; var7++) {
         if (!var5) {
            int var8 = this.string.length();
            var4 = this.string.indexOf(180, var4);
            if (var4 == -1) {
               var4 = var8;
            } else {
               while (var3 && var4 < var8 && this.string.charAt(var4) == ' ') {
                  var4++;
               }
            }
         } else {
            while (var3 && var4 > 0 && this.string.charAt(var4 - 1) == ' ') {
               var4--;
            }

            while (var4 > 0 && this.string.charAt(var4 - 1) != ' ') {
               var4--;
            }
         }
      }

      return var4;
   }

   public void method_7(int var1) {
      this.method_4(this.field_29 + var1);
   }

   public void method_4(int var1) {
      this.field_28 = var1;
      int var2 = this.string.length();
      if (this.field_28 < 0) {
         this.field_28 = 0;
      }

      if (this.field_28 > var2) {
         this.field_28 = var2;
      }

      this.method_34(this.field_28);
   }

   public void method_6() {
      this.method_4(0);
   }

   public void method_3() {
      this.method_4(this.string.length());
   }

   public boolean method_26(char var1, int var2) {
      if (!this.field_25) {
         return false;
      } else {
         switch (var1) {
            case '\u0001':
               this.method_3();
               this.method_34(0);
               return true;
            case '\u0003':
               GuiScreen.setClipboardString(this.method_16());
               return true;
            case '\u0016':
               if (this.field_26) {
                  this.method_23(GuiScreen.getClipboardString());
               }

               return true;
            case '\u0018':
               GuiScreen.setClipboardString(this.method_16());
               if (this.field_26) {
                  this.method_23("");
               }

               return true;
            default:
               switch (var2) {
                  case 14:
                     if (GuiScreen.isCtrlKeyDown()) {
                        if (this.field_26) {
                           this.method_27(-1);
                        }
                     } else if (this.field_26) {
                        this.method_22(-1);
                     }

                     return true;
                  case 199:
                     if (GuiScreen.isShiftKeyDown()) {
                        this.method_34(0);
                     } else {
                        this.method_6();
                     }

                     return true;
                  case 203:
                     if (GuiScreen.isShiftKeyDown()) {
                        if (GuiScreen.isCtrlKeyDown()) {
                           this.method_34(this.method_28(-1, this.method_13()));
                        } else {
                           this.method_34(this.method_13() - 1);
                        }
                     } else if (GuiScreen.isCtrlKeyDown()) {
                        this.method_4(this.method_17(-1));
                     } else {
                        this.method_7(-1);
                     }

                     return true;
                  case 205:
                     if (GuiScreen.isShiftKeyDown()) {
                        if (GuiScreen.isCtrlKeyDown()) {
                           this.method_34(this.method_28(1, this.method_13()));
                        } else {
                           this.method_34(this.method_13() + 1);
                        }
                     } else if (GuiScreen.isCtrlKeyDown()) {
                        this.method_4(this.method_17(1));
                     } else {
                        this.method_7(1);
                     }

                     return true;
                  case 207:
                     if (GuiScreen.isShiftKeyDown()) {
                        this.method_34(this.string.length());
                     } else {
                        this.method_3();
                     }

                     return true;
                  case 211:
                     if (GuiScreen.isCtrlKeyDown()) {
                        if (this.field_26) {
                           this.method_27(1);
                        }
                     } else if (this.field_26) {
                        this.method_22(1);
                     }

                     return true;
                  default:
                     if (ChatAllowedCharacters.isAllowedCharacter(var1)) {
                        if (this.field_26) {
                           this.method_23(Character.toString(var1));
                        }

                        return true;
                     } else {
                        return false;
                     }
               }
         }
      }
   }

   public void method_29(int var1, int var2, int var3) {
      boolean var4 = var1 >= this.field_16 && var1 < this.field_16 + this.field_18 && var2 >= this.field_17 && var2 < this.field_17 + this.field_19;
      if (this.field_24) {
         this.method_24(var4);
      }

      if (this.field_25 && var3 == 0) {
         int var5 = var1 - this.field_16;
         if (this.field_23) {
            var5 -= 4;
         }

         String var6 = this.fontRenderer.trimStringToWidth(this.string.substring(this.field_27), this.method_36());
         this.method_4(this.fontRenderer.trimStringToWidth(var6, var5).length() + this.field_27);
      }
   }

   public void method_11() {
      if (this.method_35()) {
         if (this.method_33()) {
            drawRect(
               (float)(this.field_16 - 1),
               (float)(this.field_17 - 1),
               (float)(this.field_16 + this.field_18 + 1),
               (float)(this.field_17 + this.field_19 + 1),
               -6250336
            );
            drawRect((float)this.field_16, (float)this.field_17, (float)(this.field_16 + this.field_18), (float)(this.field_17 + this.field_19), -16777216);
         }

         int var1 = this.field_26 ? this.field_30 : this.field_31;
         int var2 = this.field_28 - this.field_27;
         int var3 = this.field_29 - this.field_27;
         String var4 = this.fontRenderer.trimStringToWidth(this.string.substring(this.field_27), this.method_36());
         boolean var5 = var2 >= 0 && var2 <= var4.length();
         boolean var6 = this.field_25 && this.field_22 / 6 % 2 == 0 && var5;
         int var7 = this.field_23 ? this.field_16 + 4 : this.field_16;
         int var8 = this.field_23 ? this.field_17 + (this.field_19 - 8) / 2 : this.field_17;
         int var9 = var7;
         if (var3 > var4.length()) {
            var3 = var4.length();
         }

         if (var4.length() > 0) {
            String var10 = var5 ? var4.substring(0, var2) : var4;
            var9 = this.fontRenderer.drawStringWithShadow(var10, (float)var7, (float)var8, var1);
         }

         boolean var13 = this.field_28 < this.string.length() || this.string.length() >= this.method_9();
         int var11 = var9;
         if (!var5) {
            var11 = var2 > 0 ? var7 + this.field_18 : var7;
         } else if (var13) {
            var11 = var9 - 1;
            var9--;
         }

         if (var4.length() > 0 && var5 && var2 < var4.length()) {
            this.fontRenderer.drawStringWithShadow(var4.substring(var2), (float)var9, (float)var8, var1);
         }

         if (var6) {
            if (var13) {
               Gui.drawRect((float)var11, (float)(var8 - 1), (float)(var11 + 1), (float)(var8 + 1 + this.fontRenderer.FONT_HEIGHT), -3092272);
            } else {
               this.fontRenderer.drawStringWithShadow("_", (float)var11, (float)var8, var1);
            }
         }

         if (var3 != var2) {
            int var12 = var7 + this.fontRenderer.getStringWidth(var4.substring(0, var3));
            this.method_18(var11, var8 - 1, var12 - 1, var8 + 1 + this.fontRenderer.FONT_HEIGHT);
         }
      }
   }

   private void method_18(int var1, int var2, int var3, int var4) {
      if (var1 < var3) {
         int var5 = var1;
         var1 = var3;
         var3 = var5;
      }

      if (var2 < var4) {
         int var5 = var2;
         var2 = var4;
         var4 = var5;
      }

      if (var3 > this.field_16 + this.field_18) {
         var3 = this.field_16 + this.field_18;
      }

      if (var1 > this.field_16 + this.field_18) {
         var1 = this.field_16 + this.field_18;
      }

      Tessellator var6 = Tessellator.instance;
      GL11.glColor4f(0.0F, 0.0F, 255.0F, 255.0F);
      GL11.glDisable(3553);
      GL11.glEnable(3058);
      GL11.glLogicOp(5387);
      var6.startDrawingQuads();
      var6.addVertex((double)var1, (double)var4, 0.0);
      var6.addVertex((double)var3, (double)var4, 0.0);
      var6.addVertex((double)var3, (double)var2, 0.0);
      var6.addVertex((double)var1, (double)var2, 0.0);
      var6.draw();
      GL11.glDisable(3058);
      GL11.glEnable(3553);
   }

   public void method_12(int var1) {
      this.field_21 = var1;
      if (this.string.length() > var1) {
         this.string = this.string.substring(0, var1);
      }
   }

   public int method_9() {
      return this.field_21;
   }

   public int method_14() {
      return this.field_28;
   }

   public boolean method_33() {
      return this.field_23;
   }

   public void method_32(boolean var1) {
      this.field_23 = var1;
   }

   public void method_10(int var1) {
      this.field_30 = var1;
   }

   public void method_15(int var1) {
      this.field_31 = var1;
   }

   public void method_24(boolean var1) {
      if (var1 && !this.field_25) {
         this.field_22 = 0;
      }

      this.field_25 = var1;
   }

   public boolean method_20() {
      return this.field_25;
   }

   public void method_19(boolean var1) {
      this.field_26 = var1;
   }

   public int method_13() {
      return this.field_29;
   }

   public int method_36() {
      return this.method_33() ? this.field_18 - 8 : this.field_18;
   }

   public void method_34(int var1) {
      int var2 = this.string.length();
      if (var1 > var2) {
         var1 = var2;
      }

      if (var1 < 0) {
         var1 = 0;
      }

      this.field_29 = var1;
      if (this.fontRenderer != null) {
         if (this.field_27 > var2) {
            this.field_27 = var2;
         }

         int var3 = this.method_36();
         String var4 = this.fontRenderer.trimStringToWidth(this.string.substring(this.field_27), var3);
         int var5 = var4.length() + this.field_27;
         if (var1 == this.field_27) {
            this.field_27 = this.field_27 - this.fontRenderer.trimStringToWidth(this.string, var3, true).length();
         }

         if (var1 > var5) {
            this.field_27 += var1 - var5;
         } else if (var1 <= this.field_27) {
            this.field_27 = this.field_27 - (this.field_27 - var1);
         }

         if (this.field_27 < 0) {
            this.field_27 = 0;
         }

         if (this.field_27 > var2) {
            this.field_27 = var2;
         }
      }
   }

   public void method_8(boolean var1) {
      this.field_24 = var1;
   }

   public boolean method_35() {
      return this.field_32;
   }

   public void method_5(boolean var1) {
      this.field_32 = var1;
   }
}
