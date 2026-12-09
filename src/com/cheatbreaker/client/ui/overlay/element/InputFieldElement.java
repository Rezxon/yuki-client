package com.cheatbreaker.client.ui.overlay.element;

import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.util.font.CBFontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ChatAllowedCharacters;
import org.lwjgl.opengl.GL11;

public class InputFieldElement extends AbstractElement {
   private final CBFontRenderer fontRenderer;
   private String text2 = "";
   private int field_173 = 32;
   private int field_174;
   private boolean field_175 = true;
   private boolean field_176 = true;
   private boolean field_177;
   private boolean field_178 = true;
   private int field_179;
   private int field_180;
   private int field_181;
   private int field_182 = 14737632;
   private int field_183 = 7368816;
   private boolean field_184 = true;
   private final int field_185;
   private final int field_186;
   private final String text;

   public InputFieldElement(CBFontRenderer fontRenderer, String text, int n, int n2) {
      this.fontRenderer = fontRenderer;
      this.text = text;
      this.field_185 = n;
      this.field_186 = n2;
   }

   public void method_98() {
      this.field_174++;
   }

   public void setText(String string) {
      if (string.length() > this.field_173) {
         this.text2 = string.substring(0, this.field_173);
      } else {
         this.text2 = string;
      }

      this.method_116();
   }

   public String getText() {
      return this.text2;
   }

   public String method_103() {
      int var1 = this.field_180 < this.field_181 ? this.field_180 : this.field_181;
      int var2 = this.field_180 < this.field_181 ? this.field_181 : this.field_180;
      return this.text2.substring(var1, var2);
   }

   public void method_107(String string) {
      String var2 = "";
      String var3 = ChatAllowedCharacters.filerAllowedCharacters(string);
      int var4 = this.field_180 < this.field_181 ? this.field_180 : this.field_181;
      int var5 = this.field_180 < this.field_181 ? this.field_181 : this.field_180;
      int var6 = this.field_173 - this.text2.length() - (var4 - this.field_181);
      boolean var7 = false;
      if (this.text2.length() > 0) {
         var2 = var2 + this.text2.substring(0, var4);
      }

      int var8;
      if (var6 < var3.length()) {
         var2 = var2 + var3.substring(0, var6);
         var8 = var6;
      } else {
         var2 = var2 + var3;
         var8 = var3.length();
      }

      if (this.text2.length() > 0 && var5 < this.text2.length()) {
         var2 = var2 + this.text2.substring(var5);
      }

      this.text2 = var2;
      this.method_92(var4 - this.field_181 + var8);
   }

   public void method_110(int n) {
      if (this.text2.length() != 0) {
         if (this.field_181 != this.field_180) {
            this.method_107("");
         } else {
            this.method_106(this.method_101(n) - this.field_180);
         }
      }
   }

   public void method_106(int n) {
      if (this.text2.length() != 0) {
         if (this.field_181 != this.field_180) {
            this.method_107("");
         } else {
            boolean var2 = n < 0;
            int var3 = var2 ? this.field_180 + n : this.field_180;
            int var4 = var2 ? this.field_180 : this.field_180 + n;
            String var5 = "";
            if (var3 >= 0) {
               var5 = this.text2.substring(0, var3);
            }

            if (var4 < this.text2.length()) {
               var5 = var5 + this.text2.substring(var4);
            }

            this.text2 = var5;
            if (var2) {
               this.method_92(n);
            }
         }
      }
   }

   public int method_101(int n) {
      return this.method_111(n, this.method_117());
   }

   public int method_111(int n, int n2) {
      return this.method_112(n, this.method_117(), true);
   }

   public int method_112(int n, int n2, boolean bl) {
      int var4 = n2;
      boolean var5 = n < 0;
      int var6 = Math.abs(n);

      for (int var7 = 0; var7 < var6; var7++) {
         if (!var5) {
            int var8 = this.text2.length();
            var4 = this.text2.indexOf(32, var4);
            if (var4 == -1) {
               var4 = var8;
            } else {
               while (bl && var4 < var8 && this.text2.charAt(var4) == ' ') {
                  var4++;
               }
            }
         } else {
            while (bl && var4 > 0 && this.text2.charAt(var4 - 1) == ' ') {
               var4--;
            }

            while (var4 > 0 && this.text2.charAt(var4 - 1) != ' ') {
               var4--;
            }
         }
      }

      return var4;
   }

   public void method_92(int n) {
      this.method_90(this.field_181 + n);
   }

   public void method_90(int n) {
      this.field_180 = n;
      int var2 = this.text2.length();
      if (this.field_180 < 0) {
         this.field_180 = 0;
      }

      if (this.field_180 > var2) {
         this.field_180 = var2;
      }

      this.method_114(this.field_180);
   }

   public void method_97() {
      this.method_90(0);
   }

   public void method_116() {
      this.method_90(this.text2.length());
   }

   public boolean method_104(char c, int n) {
      if (!this.field_177) {
         return false;
      } else {
         switch (c) {
            case '\u0001':
               this.method_116();
               this.method_114(0);
               return true;
            case '\u0003':
               GuiScreen.setClipboardString(this.method_103());
               return true;
            case '\u0016':
               if (this.field_178) {
                  this.method_107(GuiScreen.getClipboardString());
               }

               return true;
            case '\u0018':
               GuiScreen.setClipboardString(this.method_103());
               if (this.field_178) {
                  this.method_107("");
               }

               return true;
            default:
               switch (n) {
                  case 14:
                     if (GuiScreen.isCtrlKeyDown()) {
                        if (this.field_178) {
                           this.method_110(-1);
                        }
                     } else if (this.field_178) {
                        this.method_106(-1);
                     }

                     return true;
                  case 199:
                     if (GuiScreen.isShiftKeyDown()) {
                        this.method_114(0);
                     } else {
                        this.method_97();
                     }

                     return true;
                  case 203:
                     if (GuiScreen.isShiftKeyDown()) {
                        if (GuiScreen.isCtrlKeyDown()) {
                           this.method_114(this.method_111(-1, this.method_109()));
                        } else {
                           this.method_114(this.method_109() - 1);
                        }
                     } else if (GuiScreen.isCtrlKeyDown()) {
                        this.method_90(this.method_101(-1));
                     } else {
                        this.method_92(-1);
                     }

                     return true;
                  case 205:
                     if (GuiScreen.isShiftKeyDown()) {
                        if (GuiScreen.isCtrlKeyDown()) {
                           this.method_114(this.method_111(1, this.method_109()));
                        } else {
                           this.method_114(this.method_109() + 1);
                        }
                     } else if (GuiScreen.isCtrlKeyDown()) {
                        this.method_90(this.method_101(1));
                     } else {
                        this.method_92(1);
                     }

                     return true;
                  case 207:
                     if (GuiScreen.isShiftKeyDown()) {
                        this.method_114(this.text2.length());
                     } else {
                        this.method_116();
                     }

                     return true;
                  case 211:
                     if (GuiScreen.isCtrlKeyDown()) {
                        if (this.field_178) {
                           this.method_110(1);
                        }
                     } else if (this.field_178) {
                        this.method_106(1);
                     }

                     return true;
                  default:
                     if (ChatAllowedCharacters.isAllowedCharacter(c)) {
                        if (this.field_178) {
                           this.method_107(Character.toString(c));
                        }

                        return true;
                     } else {
                        return false;
                     }
               }
         }
      }
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      if (!bl) {
         this.method_108(false);
         return true;
      } else {
         if (n == 1 && this.isMouseInside(f, f2)) {
            this.setText("");
         }

         boolean var5 = f >= this.x && f < this.x + this.width && f2 >= this.y && f2 < this.y + this.height;
         if (this.field_176) {
            this.method_108(var5);
         }

         if (this.field_177 && n == 0) {
            float var6 = f - this.x;
            if (this.field_175) {
               var6 -= (float)4;
            }

            String var7 = this.fontRenderer.method_517(this.text2.substring(this.field_179), (double)this.method_89());
            this.method_90(this.fontRenderer.method_517(var7, (double)var6).length() + this.field_179);
         }

         return false;
      }
   }

   public void method_115() {
      if (this.method_100()) {
         if (this.method_94()) {
            Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, this.field_185);
         }

         int var1 = this.field_178 ? this.field_182 : this.field_183;
         int var2 = this.field_180 - this.field_179;
         int var3 = this.field_181 - this.field_179;
         String var4 = this.fontRenderer.method_517(this.text2.substring(this.field_179), (double)this.method_89());
         boolean var5 = var2 >= 0 && var2 <= var4.length();
         boolean var6 = this.field_177 && this.field_174 / 6 % 2 == 0 && var5;
         float var7 = this.field_175 ? this.x + (float)4 : this.x;
         float var8 = this.field_175 ? this.y + (this.height - (float)8) / 2.0F : this.y;
         float var9 = var7;
         if (var3 > var4.length()) {
            var3 = var4.length();
         }

         if (var4.length() > 0) {
            String var10 = var5 ? var4.substring(0, var2) : var4;
            var9 = this.fontRenderer.drawStringWithShadow(var10, (double)var7, (double)var8, var1);
         } else if (!this.method_118()) {
            this.fontRenderer.drawStringWithShadow(this.text, (double)var7, (double)var8, var1);
         }

         boolean var13 = this.field_180 < this.text2.length() || this.text2.length() >= this.method_96();
         float var11 = var9;
         if (!var5) {
            var11 = var2 > 0 ? var7 + this.width : var7;
         } else if (var13) {
            var11 = var9 - 1.0F;
            var9--;
         }

         if (var4.length() > 0 && var5 && var2 < var4.length()) {
            this.fontRenderer.drawStringWithShadow(var4.substring(var2), (double)var9, (double)var8, var1);
         }

         if (var6) {
            if (var13) {
               Gui.drawRect(var11, var8 - 1.0F, var11 + 1.0F, var8 + 1.0F + (float)this.fontRenderer.getHeight(), -3092272);
            } else {
               this.fontRenderer.drawStringWithShadow("_", (double)var11, (double)var8, var1);
            }
         }

         if (var3 != var2) {
            float var12 = var7 + (float)this.fontRenderer.getStringWidth(var4.substring(0, var3));
            this.method_105(var11, var8 - 1.0F + 2.0F, var12 - 1.0F, var8 + 1.0F + (float)this.fontRenderer.getHeight() + 2.0F);
         }
      }
   }

   private void method_105(float f, float f2, float f3, float f4) {
      if (f < f3) {
         float var5 = f;
         f = f3;
         f3 = var5;
      }

      if (f2 < f4) {
         float var7 = f2;
         f2 = f4;
         f4 = var7;
      }

      if (f3 > this.x + this.width) {
         f3 = this.x + this.width;
      }

      if (f > this.x + this.width) {
         f = this.x + this.width;
      }

      Tessellator var6 = Tessellator.instance;
      GL11.glColor4f(0.0F, 0.0F, (float)255, (float)255);
      GL11.glDisable(3553);
      GL11.glEnable(3058);
      GL11.glLogicOp(5387);
      var6.startDrawingQuads();
      var6.addVertex((double)f, (double)f4, 0.0);
      var6.addVertex((double)f3, (double)f4, 0.0);
      var6.addVertex((double)f3, (double)f2, 0.0);
      var6.addVertex((double)f, (double)f2, 0.0);
      var6.draw();
      GL11.glDisable(3058);
      GL11.glEnable(3553);
   }

   public void trimToLength(int n) {
      this.field_173 = n;
      if (this.text2.length() > n) {
         this.text2 = this.text2.substring(0, n);
      }
   }

   public int method_96() {
      return this.field_173;
   }

   public int method_117() {
      return this.field_180;
   }

   public boolean method_94() {
      return this.field_175;
   }

   public void method_113(boolean bl) {
      this.field_175 = bl;
   }

   public void method_95(int n) {
      this.field_182 = n;
   }

   public void method_99(int n) {
      this.field_183 = n;
   }

   public void method_108(boolean bl) {
      if (bl && !this.field_177) {
         this.field_174 = 0;
      }

      this.field_177 = bl;
   }

   public boolean method_118() {
      return this.field_177;
   }

   public void method_102(boolean bl) {
      this.field_178 = bl;
   }

   public int method_109() {
      return this.field_181;
   }

   public float method_89() {
      return this.method_94() ? this.width - (float)8 : this.width;
   }

   public void method_114(int n) {
      int var2 = this.text2.length();
      if (n > var2) {
         n = var2;
      }

      if (n < 0) {
         n = 0;
      }

      this.field_181 = n;
      if (this.fontRenderer != null) {
         if (this.field_179 > var2) {
            this.field_179 = var2;
         }

         float var3 = this.method_89();
         String var4 = this.fontRenderer.method_517(this.text2.substring(this.field_179), (double)var3);
         int var5 = var4.length() + this.field_179;
         if (n == this.field_179) {
            this.field_179 = this.field_179 - this.fontRenderer.method_518(this.text2, (double)var3, true).length();
         }

         if (n > var5) {
            this.field_179 += n - var5;
         } else if (n <= this.field_179) {
            this.field_179 = this.field_179 - (this.field_179 - n);
         }

         if (this.field_179 < 0) {
            this.field_179 = 0;
         }

         if (this.field_179 > var2) {
            this.field_179 = var2;
         }
      }
   }

   public void method_93(boolean bl) {
      this.field_176 = bl;
   }

   public boolean method_100() {
      return this.field_184;
   }

   public void method_91(boolean bl) {
      this.field_184 = bl;
   }

   @Override
   public void handleElementUpdate() {
      this.method_98();
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      this.method_115();
   }

   @Override
   public void handleElementKeyTyped(char c, int n) {
      this.method_104(c, n);
   }
}
