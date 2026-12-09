package net.minecraft.client.gui;

import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.FlatGeneratorInfo;
import net.minecraft.world.gen.FlatLayerInfo;
import org.lwjgl.opengl.GL11;

public class GuiCreateFlatWorld extends GuiScreen {
   private static RenderItem field_146392_a = new RenderItem();
   private final GuiCreateWorld createWorldGui;
   private FlatGeneratorInfo theFlatGeneratorInfo = FlatGeneratorInfo.getDefaultFlatGenerator();
   private String field_146393_h;
   private String field_146394_i;
   private String field_146391_r;
   private GuiCreateFlatWorld.Details createFlatWorldListSlotGui;
   private GuiButton field_146389_t;
   private GuiButton field_146388_u;
   private GuiButton field_146386_v;

   public GuiCreateFlatWorld(GuiCreateWorld par1, String par2) {
      this.createWorldGui = par1;
      this.func_146383_a(par2);
   }

   public String func_146384_e() {
      return this.theFlatGeneratorInfo.toString();
   }

   public void func_146383_a(String par1) {
      this.theFlatGeneratorInfo = FlatGeneratorInfo.createFlatGeneratorFromString(par1);
   }

   @Override
   public void s_() {
      this.buttonList.clear();
      this.field_146393_h = I18n.format("createWorld.customize.flat.title");
      this.field_146394_i = I18n.format("createWorld.customize.flat.tile");
      this.field_146391_r = I18n.format("createWorld.customize.flat.height");
      this.createFlatWorldListSlotGui = new GuiCreateFlatWorld.Details();
      this.buttonList
         .add(
            this.field_146389_t = new GuiButton(
               2, this.width / 2 - 154, this.height - 52, 100, 20, I18n.format("createWorld.customize.flat.addLayer") + " (NYI)"
            )
         );
      this.buttonList
         .add(
            this.field_146388_u = new GuiButton(
               3, this.width / 2 - 50, this.height - 52, 100, 20, I18n.format("createWorld.customize.flat.editLayer") + " (NYI)"
            )
         );
      this.buttonList
         .add(this.field_146386_v = new GuiButton(4, this.width / 2 - 155, this.height - 52, 150, 20, I18n.format("createWorld.customize.flat.removeLayer")));
      this.buttonList.add(new GuiButton(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.format("gui.done")));
      this.buttonList.add(new GuiButton(5, this.width / 2 + 5, this.height - 52, 150, 20, I18n.format("createWorld.customize.presets")));
      this.buttonList.add(new GuiButton(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.format("gui.cancel")));
      this.field_146389_t.visible = this.field_146388_u.visible = false;
      this.theFlatGeneratorInfo.func_82645_d();
      this.func_146375_g();
   }

   @Override
   public void actionPerformed(GuiButton button) {
      int var2 = this.theFlatGeneratorInfo.getFlatLayers().size() - this.createFlatWorldListSlotGui.field_148228_k - 1;
      if (button.id == 1) {
         this.mc.displayGuiScreen(this.createWorldGui);
      } else if (button.id == 0) {
         this.createWorldGui.field_146334_a = this.func_146384_e();
         this.mc.displayGuiScreen(this.createWorldGui);
      } else if (button.id == 5) {
         this.mc.displayGuiScreen(new GuiFlatPresets(this));
      } else if (button.id == 4 && this.func_146382_i()) {
         this.theFlatGeneratorInfo.getFlatLayers().remove(var2);
         this.createFlatWorldListSlotGui.field_148228_k = Math.min(
            this.createFlatWorldListSlotGui.field_148228_k, this.theFlatGeneratorInfo.getFlatLayers().size() - 1
         );
      }

      this.theFlatGeneratorInfo.func_82645_d();
      this.func_146375_g();
   }

   public void func_146375_g() {
      boolean var1 = this.func_146382_i();
      this.field_146386_v.enabled = var1;
      this.field_146388_u.enabled = var1;
      this.field_146388_u.enabled = false;
      this.field_146389_t.enabled = false;
   }

   private boolean func_146382_i() {
      return this.createFlatWorldListSlotGui.field_148228_k > -1
         && this.createFlatWorldListSlotGui.field_148228_k < this.theFlatGeneratorInfo.getFlatLayers().size();
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.createFlatWorldListSlotGui.drawScreen(mouseX, mouseY, partialTicks);
      this.drawCenteredString(this.fontRendererObj, this.field_146393_h, this.width / 2, 8, 16777215);
      int var4 = this.width / 2 - 92 - 16;
      this.drawString(this.fontRendererObj, this.field_146394_i, var4, 32, 16777215);
      this.drawString(this.fontRendererObj, this.field_146391_r, var4 + 2 + 213 - this.fontRendererObj.getStringWidth(this.field_146391_r), 32, 16777215);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public class Details extends GuiSlot {
      public int field_148228_k = -1;

      public Details() {
         super(GuiCreateFlatWorld.this.mc, GuiCreateFlatWorld.this.width, GuiCreateFlatWorld.this.height, 43, GuiCreateFlatWorld.this.height - 60, 24);
      }

      private void func_148225_a(int par1, int par2, ItemStack par3) {
         this.func_148226_e(par1 + 1, par2 + 1);
         GL11.glEnable(32826);
         if (par3 != null) {
            RenderHelper.enableGUIStandardItemLighting();
            GuiCreateFlatWorld.field_146392_a
               .renderItemIntoGUI(GuiCreateFlatWorld.this.fontRendererObj, GuiCreateFlatWorld.this.mc.getTextureManager(), par3, par1 + 2, par2 + 2);
            RenderHelper.disableStandardItemLighting();
         }

         GL11.glDisable(32826);
      }

      private void func_148226_e(int par1, int par2) {
         this.func_148224_c(par1, par2, 0, 0);
      }

      private void func_148224_c(int par1, int par2, int par3, int par4) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GuiCreateFlatWorld.this.mc.getTextureManager().bindTexture(Gui.statIcons);
         float var5 = 0.011645047F * 0.6708861F;
         float var6 = 4.285714F * 0.0018229167F;
         boolean var7 = true;
         boolean var8 = true;
         Tessellator var9 = Tessellator.instance;
         var9.startDrawingQuads();
         var9.addVertexWithUV(
            (double)(par1 + 0),
            (double)(par2 + 18),
            (double)GuiCreateFlatWorld.zLevel,
            (double)((float)(par3 + 0) * 1.0F * 0.0078125F),
            (double)((float)(par4 + 18) * 0.011376096F * 0.686747F)
         );
         var9.addVertexWithUV(
            (double)(par1 + 18),
            (double)(par2 + 18),
            (double)GuiCreateFlatWorld.zLevel,
            (double)((float)(par3 + 18) * 0.85507244F * 0.009136653F),
            (double)((float)(par4 + 18) * 0.0056818184F * 1.375F)
         );
         var9.addVertexWithUV(
            (double)(par1 + 18),
            (double)(par2 + 0),
            (double)GuiCreateFlatWorld.zLevel,
            (double)((float)(par3 + 18) * 7.5555553F * 0.0010340074F),
            (double)((float)(par4 + 0) * 0.9117647F * 0.008568549F)
         );
         var9.addVertexWithUV(
            (double)(par1 + 0),
            (double)(par2 + 0),
            (double)GuiCreateFlatWorld.zLevel,
            (double)((float)(par3 + 0) * 9.240592E-4F * 8.454545F),
            (double)((float)(par4 + 0) * 0.86734694F * 0.009007353F)
         );
         var9.draw();
      }

      @Override
      public int getSize() {
         return GuiCreateFlatWorld.this.theFlatGeneratorInfo.getFlatLayers().size();
      }

      @Override
      public void elementClicked(int par1, boolean par2, int par3, int par4) {
         this.field_148228_k = par1;
         GuiCreateFlatWorld.this.func_146375_g();
      }

      @Override
      public boolean isSelected(int par1) {
         return par1 == this.field_148228_k;
      }

      @Override
      public void drawBackground() {
      }

      @Override
      public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
         FlatLayerInfo var8 = (FlatLayerInfo)GuiCreateFlatWorld.this.theFlatGeneratorInfo
            .getFlatLayers()
            .get(GuiCreateFlatWorld.this.theFlatGeneratorInfo.getFlatLayers().size() - par1 - 1);
         Item var9 = Item.getItemFromBlock(var8.func_151536_b());
         ItemStack var10 = var8.func_151536_b() == Blocks.air ? null : new ItemStack(var9, 1, var8.getFillBlockMeta());
         String var11 = var10 != null && var9 != null ? var9.getItemStackDisplayName(var10) : "Air";
         this.func_148225_a(par2, par3, var10);
         GuiCreateFlatWorld.this.fontRendererObj.drawString(var11, par2 + 18 + 5, par3 + 3, 16777215);
         String var12;
         if (par1 == 0) {
            var12 = I18n.format("createWorld.customize.flat.layer.top", var8.getLayerCount());
         } else if (par1 == GuiCreateFlatWorld.this.theFlatGeneratorInfo.getFlatLayers().size() - 1) {
            var12 = I18n.format("createWorld.customize.flat.layer.bottom", var8.getLayerCount());
         } else {
            var12 = I18n.format("createWorld.customize.flat.layer", var8.getLayerCount());
         }

         GuiCreateFlatWorld.this.fontRendererObj
            .drawString(var12, par2 + 2 + 213 - GuiCreateFlatWorld.this.fontRendererObj.getStringWidth(var12), par3 + 3, 16777215);
      }

      @Override
      public int getScrollBarX() {
         return this.width - 70;
      }
   }
}
