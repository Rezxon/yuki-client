package net.minecraft.client.gui.achievement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatCrafting;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatList;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class GuiStats extends GuiScreen implements IProgressMeter {
   private static RenderItem renderItem = new RenderItem();
   public GuiScreen parentScreen;
   public String screenTitle = "Select world";
   private GuiStats.StatsGeneral generalStats;
   private GuiStats.StatsItem itemStats;
   private GuiStats.StatsBlock blockStats;
   private GuiStats.StatsMobsList mobStats;
   private StatFileWriter field_146546_t;
   private GuiSlot displaySlot;
   private boolean doesGuiPauseGame = true;

   public GuiStats(GuiScreen par1, StatFileWriter par2) {
      this.parentScreen = par1;
      this.field_146546_t = par2;
   }

   @Override
   public void s_() {
      this.screenTitle = I18n.format("gui.stats");
      this.mc.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.REQUEST_STATS));
   }

   public void createButtons() {
      this.buttonList.add(new GuiButton(0, this.width / 2 + 4, this.height - 28, 150, 20, I18n.format("gui.done")));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 160, this.height - 52, 80, 20, I18n.format("stat.generalButton")));
      GuiButton var1;
      this.buttonList.add(var1 = new GuiButton(2, this.width / 2 - 80, this.height - 52, 80, 20, I18n.format("stat.blocksButton")));
      GuiButton var2;
      this.buttonList.add(var2 = new GuiButton(3, this.width / 2, this.height - 52, 80, 20, I18n.format("stat.itemsButton")));
      GuiButton var3;
      this.buttonList.add(var3 = new GuiButton(4, this.width / 2 + 80, this.height - 52, 80, 20, I18n.format("stat.mobsButton")));
      if (this.blockStats.getSize() == 0) {
         var1.enabled = false;
      }

      if (this.itemStats.getSize() == 0) {
         var2.enabled = false;
      }

      if (this.mobStats.getSize() == 0) {
         var3.enabled = false;
      }
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.enabled) {
         if (button.id == 0) {
            this.mc.displayGuiScreen(this.parentScreen);
         } else if (button.id == 1) {
            this.displaySlot = this.generalStats;
         } else if (button.id == 3) {
            this.displaySlot = this.itemStats;
         } else if (button.id == 2) {
            this.displaySlot = this.blockStats;
         } else if (button.id == 4) {
            this.displaySlot = this.mobStats;
         } else {
            this.displaySlot.actionPerformed(button);
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.doesGuiPauseGame) {
         this.drawDefaultBackground();
         this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
         this.drawCenteredString(
            this.fontRendererObj,
            lanSearchStates[(int)(Minecraft.getSystemTime() / 150L % (long)lanSearchStates.length)],
            this.width / 2,
            this.height / 2 + this.fontRendererObj.FONT_HEIGHT * 2,
            16777215
         );
      } else {
         this.displaySlot.drawScreen(mouseX, mouseY, partialTicks);
         this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 20, 16777215);
         super.drawScreen(mouseX, mouseY, partialTicks);
      }
   }

   @Override
   public void doneLoading() {
      if (this.doesGuiPauseGame) {
         this.generalStats = new GuiStats.StatsGeneral();
         this.generalStats.registerScrollButtons(1, 1);
         this.itemStats = new GuiStats.StatsItem();
         this.itemStats.registerScrollButtons(1, 1);
         this.blockStats = new GuiStats.StatsBlock();
         this.blockStats.registerScrollButtons(1, 1);
         this.mobStats = new GuiStats.StatsMobsList();
         this.mobStats.registerScrollButtons(1, 1);
         this.displaySlot = this.generalStats;
         this.createButtons();
         this.doesGuiPauseGame = false;
      }
   }

   @Override
   public boolean doesGuiPauseGame() {
      return !this.doesGuiPauseGame;
   }

   private void drawStatsScreen(int var1, int var2, Item var3) {
      this.drawButtonBackground(var1 + 1, var2 + 1);
      GL11.glEnable(32826);
      RenderHelper.enableGUIStandardItemLighting();
      renderItem.renderItemIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), new ItemStack(var3, 1, 0), var1 + 2, var2 + 2);
      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(32826);
   }

   private void drawButtonBackground(int var1, int var2) {
      this.drawSprite(var1, var2, 0, 0);
   }

   private void drawSprite(int var1, int var2, int var3, int var4) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(statIcons);
      float var5 = 0.902439F * 0.008657095F;
      float var6 = 0.004382622F * 1.7826087F;
      boolean var7 = true;
      boolean var8 = true;
      Tessellator var9 = Tessellator.instance;
      var9.startDrawingQuads();
      var9.addVertexWithUV(
         (double)(var1 + 0),
         (double)(var2 + 18),
         (double)zLevel,
         (double)((float)(var3 + 0) * 0.53061223F * 0.014723558F),
         (double)((float)(var4 + 18) * 3.3333333F * 0.00234375F)
      );
      var9.addVertexWithUV(
         (double)(var1 + 18),
         (double)(var2 + 18),
         (double)zLevel,
         (double)((float)(var3 + 18) * 3.5769231F * 0.0021841398F),
         (double)((float)(var4 + 18) * 0.0052083335F * 1.5F)
      );
      var9.addVertexWithUV(
         (double)(var1 + 18),
         (double)(var2 + 0),
         (double)zLevel,
         (double)((float)(var3 + 18) * 0.96153843F * 0.008125001F),
         (double)((float)(var4 + 0) * 0.0012807377F * 6.1F)
      );
      var9.addVertexWithUV(
         (double)(var1 + 0),
         (double)(var2 + 0),
         (double)zLevel,
         (double)((float)(var3 + 0) * 0.009989754F * 0.78205127F),
         (double)((float)(var4 + 0) * 4.3402778E-4F * 18.0F)
      );
      var9.draw();
   }

   public static Minecraft method_225(GuiStats var0) {
      return var0.mc;
   }

   public static Minecraft method_223(GuiStats var0) {
      return var0.mc;
   }

   public static FontRenderer method_213(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_212(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_218(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_215(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_220(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_226(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_222(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_219(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static Minecraft method_230(GuiStats var0) {
      return var0.mc;
   }

   public static FontRenderer method_228(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_216(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_231(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static Minecraft method_214(GuiStats var0) {
      return var0.mc;
   }

   public static FontRenderer method_232(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_224(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_211(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_221(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_217(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_227(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public static FontRenderer method_229(GuiStats var0) {
      return var0.fontRendererObj;
   }

   public abstract class Stats extends GuiSlot {
      public int field_148218_l = -1;
      public List statsHolder;
      public Comparator statSorter;
      public int field_148217_o = -1;
      public int field_148215_p;

      public Stats() {
         super(GuiStats.method_225(GuiStats.this), GuiStats.this.width, GuiStats.this.height, 32, GuiStats.this.height - 64, 20);
         this.setShowSelectionBox(false);
         this.setHasListHeader(true, 20);
      }

      @Override
      public void elementClicked(int par1, boolean par2, int par3, int par4) {
      }

      @Override
      public boolean isSelected(int par1) {
         return false;
      }

      @Override
      public void drawBackground() {
         GuiStats.this.drawDefaultBackground();
      }

      @Override
      public void drawListHeader(int var1, int var2, Tessellator var3) {
         if (!Mouse.isButtonDown(0)) {
            this.field_148218_l = -1;
         }

         if (this.field_148218_l == 0) {
            GuiStats.this.drawSprite(var1 + 115 - 18, var2 + 1, 0, 0);
         } else {
            GuiStats.this.drawSprite(var1 + 115 - 18, var2 + 1, 0, 18);
         }

         if (this.field_148218_l == 1) {
            GuiStats.this.drawSprite(var1 + 165 - 18, var2 + 1, 0, 0);
         } else {
            GuiStats.this.drawSprite(var1 + 165 - 18, var2 + 1, 0, 18);
         }

         if (this.field_148218_l == 2) {
            GuiStats.this.drawSprite(var1 + 215 - 18, var2 + 1, 0, 0);
         } else {
            GuiStats.this.drawSprite(var1 + 215 - 18, var2 + 1, 0, 18);
         }

         if (this.field_148217_o != -1) {
            short var4 = 79;
            byte var5 = 18;
            if (this.field_148217_o == 1) {
               var4 = 129;
            } else if (this.field_148217_o == 2) {
               var4 = 179;
            }

            if (this.field_148215_p == 1) {
               var5 = 36;
            }

            GuiStats.this.drawSprite(var1 + var4, var2 + 1, var5, 0);
         }
      }

      @Override
      public void func_148132_a(int par1, int par2) {
         this.field_148218_l = -1;
         if (par1 >= 79 && par1 < 115) {
            this.field_148218_l = 0;
         } else if (par1 >= 129 && par1 < 165) {
            this.field_148218_l = 1;
         } else if (par1 >= 179 && par1 < 215) {
            this.field_148218_l = 2;
         }

         if (this.field_148218_l >= 0) {
            this.func_148212_h(this.field_148218_l);
            GuiStats.method_223(GuiStats.this)
               .getSoundHandler()
               .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         }
      }

      @Override
      public final int getSize() {
         return this.statsHolder.size();
      }

      public final StatCrafting func_148211_c(int par1) {
         return (StatCrafting)this.statsHolder.get(par1);
      }

      public abstract String func_148210_b(int p_148210_1_);

      public void func_148209_a(StatBase par1, int par2, int par3, boolean par4) {
         if (par1 != null) {
            String var5 = par1.func_75968_a(GuiStats.this.field_146546_t.writeStat(par1));
            GuiStats.this.drawString(
               GuiStats.method_213(GuiStats.this), var5, par2 - GuiStats.method_212(GuiStats.this).getStringWidth(var5), par3 + 5, par4 ? 16777215 : 9474192
            );
         } else {
            String var6 = "-";
            GuiStats.this.drawString(
               GuiStats.method_218(GuiStats.this), var6, par2 - GuiStats.method_215(GuiStats.this).getStringWidth(var6), par3 + 5, par4 ? 16777215 : 9474192
            );
         }
      }

      @Override
      public void func_148142_b(int par1, int par2) {
         if (par2 >= this.top && par2 <= this.bottom) {
            int var3 = this.getSlotIndexFromScreenCoords(par1, par2);
            int var4 = this.width / 2 - 92 - 16;
            if (var3 >= 0) {
               if (par1 < var4 + 40 || par1 > var4 + 40 + 20) {
                  return;
               }

               StatCrafting var11 = this.func_148211_c(var3);
               this.func_148213_a(var11, par1, par2);
            } else {
               String var5 = "";
               if (par1 >= var4 + 115 - 18 && par1 <= var4 + 115) {
                  var5 = this.func_148210_b(0);
               } else if (par1 >= var4 + 165 - 18 && par1 <= var4 + 165) {
                  var5 = this.func_148210_b(1);
               } else {
                  if (par1 < var4 + 215 - 18 || par1 > var4 + 215) {
                     return;
                  }

                  var5 = this.func_148210_b(2);
               }

               var5 = ("" + I18n.format(var5)).trim();
               if (var5.length() > 0) {
                  int var6 = par1 + 12;
                  int var7 = par2 - 12;
                  int var8 = GuiStats.method_220(GuiStats.this).getStringWidth(var5);
                  GuiStats.drawGradientRect((float)(var6 - 3), (float)(var7 - 3), (float)(var6 + var8 + 3), (float)(var7 + 8 + 3), -1073741824, -1073741824);
                  GuiStats.method_226(GuiStats.this).drawStringWithShadow(var5, (float)var6, (float)var7, -1);
               }
            }
         }
      }

      public void func_148213_a(StatCrafting par1, int par2, int par3) {
         if (par1 != null) {
            Item var4 = par1.func_150959_a();
            String var5 = ("" + I18n.format(var4.getUnlocalizedName() + ".name")).trim();
            if (var5.length() > 0) {
               int var6 = par2 + 12;
               int var7 = par3 - 12;
               int var8 = GuiStats.method_222(GuiStats.this).getStringWidth(var5);
               GuiStats.drawGradientRect((float)(var6 - 3), (float)(var7 - 3), (float)(var6 + var8 + 3), (float)(var7 + 8 + 3), -1073741824, -1073741824);
               GuiStats.method_219(GuiStats.this).drawStringWithShadow(var5, (float)var6, (float)var7, -1);
            }
         }
      }

      public void func_148212_h(int par1) {
         if (par1 != this.field_148217_o) {
            this.field_148217_o = par1;
            this.field_148215_p = -1;
         } else if (this.field_148215_p == -1) {
            this.field_148215_p = 1;
         } else {
            this.field_148217_o = -1;
            this.field_148215_p = 0;
         }

         Collections.sort(this.statsHolder, this.statSorter);
      }
   }

   public class StatsBlock extends GuiStats.Stats {
      public StatsBlock() {
         this.statsHolder = new ArrayList();

         for (StatCrafting var3 : (Iterable<StatCrafting>)(Iterable)StatList.objectMineStats) {
            boolean var4 = false;
            int var5 = Item.getIdFromItem(var3.func_150959_a());
            if (GuiStats.this.field_146546_t.writeStat(var3) > 0) {
               var4 = true;
            } else if (StatList.objectUseStats[var5] != null && GuiStats.this.field_146546_t.writeStat(StatList.objectUseStats[var5]) > 0) {
               var4 = true;
            } else if (StatList.objectCraftStats[var5] != null && GuiStats.this.field_146546_t.writeStat(StatList.objectCraftStats[var5]) > 0) {
               var4 = true;
            }

            if (var4) {
               this.statsHolder.add(var3);
            }
         }

         this.statSorter = new Comparator() {
            public int compare(StatCrafting p_compare_1_, StatCrafting p_compare_2_) {
               int var3 = Item.getIdFromItem(p_compare_1_.func_150959_a());
               int var4 = Item.getIdFromItem(p_compare_2_.func_150959_a());
               StatBase var5 = null;
               StatBase var6 = null;
               if (StatsBlock.this.field_148217_o == 2) {
                  var5 = StatList.mineBlockStatArray[var3];
                  var6 = StatList.mineBlockStatArray[var4];
               } else if (StatsBlock.this.field_148217_o == 0) {
                  var5 = StatList.objectCraftStats[var3];
                  var6 = StatList.objectCraftStats[var4];
               } else if (StatsBlock.this.field_148217_o == 1) {
                  var5 = StatList.objectUseStats[var3];
                  var6 = StatList.objectUseStats[var4];
               }

               if (var5 != null || var6 != null) {
                  if (var5 == null) {
                     return 1;
                  }

                  if (var6 == null) {
                     return -1;
                  }

                  int var7 = GuiStats.this.field_146546_t.writeStat(var5);
                  int var8 = GuiStats.this.field_146546_t.writeStat(var6);
                  if (var7 != var8) {
                     return (var7 - var8) * StatsBlock.this.field_148215_p;
                  }
               }

               return var3 - var4;
            }

            @Override
            public int compare(Object p_compare_1_, Object p_compare_2_) {
               return this.compare((StatCrafting)p_compare_1_, (StatCrafting)p_compare_2_);
            }
         };
      }

      @Override
      public void drawListHeader(int var1, int var2, Tessellator var3) {
         super.drawListHeader(var1, var2, var3);
         if (this.field_148218_l == 0) {
            GuiStats.this.drawSprite(var1 + 115 - 18 + 1, var2 + 1 + 1, 18, 18);
         } else {
            GuiStats.this.drawSprite(var1 + 115 - 18, var2 + 1, 18, 18);
         }

         if (this.field_148218_l == 1) {
            GuiStats.this.drawSprite(var1 + 165 - 18 + 1, var2 + 1 + 1, 36, 18);
         } else {
            GuiStats.this.drawSprite(var1 + 165 - 18, var2 + 1, 36, 18);
         }

         if (this.field_148218_l == 2) {
            GuiStats.this.drawSprite(var1 + 215 - 18 + 1, var2 + 1 + 1, 54, 18);
         } else {
            GuiStats.this.drawSprite(var1 + 215 - 18, var2 + 1, 54, 18);
         }
      }

      @Override
      public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
         StatCrafting var8 = this.func_148211_c(par1);
         Item var9 = var8.func_150959_a();
         GuiStats.this.drawStatsScreen(par2 + 40, par3, var9);
         int var10 = Item.getIdFromItem(var9);
         this.func_148209_a(StatList.objectCraftStats[var10], par2 + 115, par3, par1 % 2 == 0);
         this.func_148209_a(StatList.objectUseStats[var10], par2 + 165, par3, par1 % 2 == 0);
         this.func_148209_a(var8, par2 + 215, par3, par1 % 2 == 0);
      }

      @Override
      public String func_148210_b(int par1) {
         return par1 == 0 ? "stat.crafted" : (par1 == 1 ? "stat.used" : "stat.mined");
      }
   }

   public class StatsGeneral extends GuiSlot {
      public StatsGeneral() {
         super(GuiStats.method_230(GuiStats.this), GuiStats.this.width, GuiStats.this.height, 32, GuiStats.this.height - 64, 10);
         this.setShowSelectionBox(false);
      }

      @Override
      public int getSize() {
         return StatList.generalStats.size();
      }

      @Override
      public void elementClicked(int par1, boolean par2, int par3, int par4) {
      }

      @Override
      public boolean isSelected(int par1) {
         return false;
      }

      @Override
      public int getContentHeight() {
         return this.getSize() * 10;
      }

      @Override
      public void drawBackground() {
         GuiStats.this.drawDefaultBackground();
      }

      @Override
      public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
         StatBase var8 = (StatBase)StatList.generalStats.get(par1);
         GuiStats.this.drawString(
            GuiStats.method_228(GuiStats.this), var8.getStatName().getUnformattedText(), par2 + 2, par3 + 1, par1 % 2 == 0 ? 16777215 : 9474192
         );
         String var9 = var8.func_75968_a(GuiStats.this.field_146546_t.writeStat(var8));
         GuiStats.this.drawString(
            GuiStats.method_216(GuiStats.this),
            var9,
            par2 + 2 + 213 - GuiStats.method_231(GuiStats.this).getStringWidth(var9),
            par3 + 1,
            par1 % 2 == 0 ? 16777215 : 9474192
         );
      }
   }

   public class StatsItem extends GuiStats.Stats {
      public StatsItem() {
         this.statsHolder = new ArrayList();

         for (StatCrafting var3 : (Iterable<StatCrafting>)(Iterable)StatList.itemStats) {
            boolean var4 = false;
            int var5 = Item.getIdFromItem(var3.func_150959_a());
            if (GuiStats.this.field_146546_t.writeStat(var3) > 0) {
               var4 = true;
            } else if (StatList.objectBreakStats[var5] != null && GuiStats.this.field_146546_t.writeStat(StatList.objectBreakStats[var5]) > 0) {
               var4 = true;
            } else if (StatList.objectCraftStats[var5] != null && GuiStats.this.field_146546_t.writeStat(StatList.objectCraftStats[var5]) > 0) {
               var4 = true;
            }

            if (var4) {
               this.statsHolder.add(var3);
            }
         }

         this.statSorter = new Comparator() {
            public int compare(StatCrafting p_compare_1_, StatCrafting p_compare_2_) {
               int var3 = Item.getIdFromItem(p_compare_1_.func_150959_a());
               int var4 = Item.getIdFromItem(p_compare_2_.func_150959_a());
               StatBase var5 = null;
               StatBase var6 = null;
               if (StatsItem.this.field_148217_o == 0) {
                  var5 = StatList.objectBreakStats[var3];
                  var6 = StatList.objectBreakStats[var4];
               } else if (StatsItem.this.field_148217_o == 1) {
                  var5 = StatList.objectCraftStats[var3];
                  var6 = StatList.objectCraftStats[var4];
               } else if (StatsItem.this.field_148217_o == 2) {
                  var5 = StatList.objectUseStats[var3];
                  var6 = StatList.objectUseStats[var4];
               }

               if (var5 != null || var6 != null) {
                  if (var5 == null) {
                     return 1;
                  }

                  if (var6 == null) {
                     return -1;
                  }

                  int var7 = GuiStats.this.field_146546_t.writeStat(var5);
                  int var8 = GuiStats.this.field_146546_t.writeStat(var6);
                  if (var7 != var8) {
                     return (var7 - var8) * StatsItem.this.field_148215_p;
                  }
               }

               return var3 - var4;
            }

            @Override
            public int compare(Object p_compare_1_, Object p_compare_2_) {
               return this.compare((StatCrafting)p_compare_1_, (StatCrafting)p_compare_2_);
            }
         };
      }

      @Override
      public void drawListHeader(int var1, int var2, Tessellator var3) {
         super.drawListHeader(var1, var2, var3);
         if (this.field_148218_l == 0) {
            GuiStats.this.drawSprite(var1 + 115 - 18 + 1, var2 + 1 + 1, 72, 18);
         } else {
            GuiStats.this.drawSprite(var1 + 115 - 18, var2 + 1, 72, 18);
         }

         if (this.field_148218_l == 1) {
            GuiStats.this.drawSprite(var1 + 165 - 18 + 1, var2 + 1 + 1, 18, 18);
         } else {
            GuiStats.this.drawSprite(var1 + 165 - 18, var2 + 1, 18, 18);
         }

         if (this.field_148218_l == 2) {
            GuiStats.this.drawSprite(var1 + 215 - 18 + 1, var2 + 1 + 1, 36, 18);
         } else {
            GuiStats.this.drawSprite(var1 + 215 - 18, var2 + 1, 36, 18);
         }
      }

      @Override
      public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
         StatCrafting var8 = this.func_148211_c(par1);
         Item var9 = var8.func_150959_a();
         GuiStats.this.drawStatsScreen(par2 + 40, par3, var9);
         int var10 = Item.getIdFromItem(var9);
         this.func_148209_a(StatList.objectBreakStats[var10], par2 + 115, par3, par1 % 2 == 0);
         this.func_148209_a(StatList.objectCraftStats[var10], par2 + 165, par3, par1 % 2 == 0);
         this.func_148209_a(var8, par2 + 215, par3, par1 % 2 == 0);
      }

      @Override
      public String func_148210_b(int par1) {
         return par1 == 1 ? "stat.crafted" : (par1 == 2 ? "stat.used" : "stat.depleted");
      }
   }

   public class StatsMobsList extends GuiSlot {
      private final List field_148222_l = new ArrayList();

      public StatsMobsList() {
         super(
            GuiStats.method_214(GuiStats.this),
            GuiStats.this.width,
            GuiStats.this.height,
            32,
            GuiStats.this.height - 64,
            GuiStats.method_232(GuiStats.this).FONT_HEIGHT * 4
         );
         this.setShowSelectionBox(false);

         for (EntityList.EntityEggInfo var3 : (Iterable<EntityList.EntityEggInfo>)(Iterable)EntityList.entityEggs.values()) {
            if (GuiStats.this.field_146546_t.writeStat(var3.field_151512_d) > 0 || GuiStats.this.field_146546_t.writeStat(var3.field_151513_e) > 0) {
               this.field_148222_l.add(var3);
            }
         }
      }

      @Override
      public int getSize() {
         return this.field_148222_l.size();
      }

      @Override
      public void elementClicked(int par1, boolean par2, int par3, int par4) {
      }

      @Override
      public boolean isSelected(int par1) {
         return false;
      }

      @Override
      public int getContentHeight() {
         return this.getSize() * GuiStats.method_224(GuiStats.this).FONT_HEIGHT * 4;
      }

      @Override
      public void drawBackground() {
         GuiStats.this.drawDefaultBackground();
      }

      @Override
      public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
         EntityList.EntityEggInfo var8 = (EntityList.EntityEggInfo)this.field_148222_l.get(par1);
         String var9 = I18n.format("entity." + EntityList.getStringFromID(var8.spawnedID) + ".name");
         int var10 = GuiStats.this.field_146546_t.writeStat(var8.field_151512_d);
         int var11 = GuiStats.this.field_146546_t.writeStat(var8.field_151513_e);
         String var12 = I18n.format("stat.entityKills", var10, var9);
         String var13 = I18n.format("stat.entityKilledBy", var9, var11);
         if (var10 == 0) {
            var12 = I18n.format("stat.entityKills.none", var9);
         }

         if (var11 == 0) {
            var13 = I18n.format("stat.entityKilledBy.none", var9);
         }

         GuiStats.this.drawString(GuiStats.method_211(GuiStats.this), var9, par2 + 2 - 10, par3 + 1, 16777215);
         GuiStats.this.drawString(
            GuiStats.method_221(GuiStats.this), var12, par2 + 2, par3 + 1 + GuiStats.method_217(GuiStats.this).FONT_HEIGHT, var10 == 0 ? 6316128 : 9474192
         );
         GuiStats.this.drawString(
            GuiStats.method_227(GuiStats.this), var13, par2 + 2, par3 + 1 + GuiStats.method_229(GuiStats.this).FONT_HEIGHT * 2, var11 == 0 ? 6316128 : 9474192
         );
      }
   }
}
