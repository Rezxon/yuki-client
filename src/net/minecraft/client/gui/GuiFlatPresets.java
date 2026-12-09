package net.minecraft.client.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.FlatGeneratorInfo;
import net.minecraft.world.gen.FlatLayerInfo;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GuiFlatPresets extends GuiScreen {
   private static RenderItem field_146437_a = new RenderItem();
   private static final List field_146431_f = new ArrayList();
   private final GuiCreateFlatWorld field_146432_g;
   private String field_146438_h;
   private String field_146439_i;
   private String field_146436_r;
   private GuiFlatPresets.ListSlot field_146435_s;
   private GuiButton field_146434_t;
   private GuiTextField field_146433_u;

   public GuiFlatPresets(GuiCreateFlatWorld par1) {
      this.field_146432_g = par1;
   }

   @Override
   public void s_() {
      this.buttonList.clear();
      Keyboard.enableRepeatEvents(true);
      this.field_146438_h = I18n.format("createWorld.customize.presets.title");
      this.field_146439_i = I18n.format("createWorld.customize.presets.share");
      this.field_146436_r = I18n.format("createWorld.customize.presets.list");
      this.field_146433_u = new GuiTextField(this.fontRendererObj, 50, 40, this.width - 100, 20);
      this.field_146435_s = new GuiFlatPresets.ListSlot();
      this.field_146433_u.setMaxStringLength(1230);
      this.field_146433_u.setText(this.field_146432_g.func_146384_e());
      this.buttonList
         .add(this.field_146434_t = new GuiButton(0, this.width / 2 - 155, this.height - 28, 150, 20, I18n.format("createWorld.customize.presets.select")));
      this.buttonList.add(new GuiButton(1, this.width / 2 + 5, this.height - 28, 150, 20, I18n.format("gui.cancel")));
      this.func_146426_g();
   }

   @Override
   public void t_() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      this.field_146433_u.mouseClicked(mouseX, mouseY, mouseButton);
      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      if (!this.field_146433_u.textboxKeyTyped(typedChar, keyCode)) {
         super.keyTyped(typedChar, keyCode);
      }
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.id == 0 && this.func_146430_p()) {
         this.field_146432_g.func_146383_a(this.field_146433_u.getText());
         this.mc.displayGuiScreen(this.field_146432_g);
      } else if (button.id == 1) {
         this.mc.displayGuiScreen(this.field_146432_g);
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.field_146435_s.drawScreen(mouseX, mouseY, partialTicks);
      this.drawCenteredString(this.fontRendererObj, this.field_146438_h, this.width / 2, 8, 16777215);
      this.drawString(this.fontRendererObj, this.field_146439_i, 50, 30, 10526880);
      this.drawString(this.fontRendererObj, this.field_146436_r, 50, 70, 10526880);
      this.field_146433_u.drawTextBox();
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   @Override
   public void updateScreen() {
      this.field_146433_u.updateCursorCounter();
      super.updateScreen();
   }

   public void func_146426_g() {
      boolean var1 = this.func_146430_p();
      this.field_146434_t.enabled = var1;
   }

   private boolean func_146430_p() {
      return this.field_146435_s.field_148175_k > -1 && this.field_146435_s.field_148175_k < field_146431_f.size()
         || this.field_146433_u.getText().length() > 1;
   }

   private static void func_146425_a(String par1, Item par2, BiomeGenBase par3, FlatLayerInfo... par4) {
      func_146421_a(par1, par2, par3, (List)null, par4);
   }

   private static void func_146421_a(String par1, Item par2, BiomeGenBase par3, List par4, FlatLayerInfo... par5) {
      FlatGeneratorInfo var5 = new FlatGeneratorInfo();

      for (int var6 = par5.length - 1; var6 >= 0; var6--) {
         var5.getFlatLayers().add(par5[var6]);
      }

      var5.setBiome(par3.biomeID);
      var5.func_82645_d();
      if (par4 != null) {
         for (String var7 : (Iterable<String>)(Iterable)par4) {
            var5.getWorldFeatures().put(var7, new HashMap());
         }
      }

      field_146431_f.add(new GuiFlatPresets.LayerItem(par2, par1, var5.toString()));
   }

   static {
      func_146421_a(
         "Classic Flat",
         Item.getItemFromBlock(Blocks.grass),
         BiomeGenBase.plains,
         Arrays.asList("village"),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(2, Blocks.dirt),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      func_146421_a(
         "Tunnelers' Dream",
         Item.getItemFromBlock(Blocks.stone),
         BiomeGenBase.extremeHills,
         Arrays.asList("biome_1", "dungeon", "decoration", "stronghold", "mineshaft"),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(5, Blocks.dirt),
         new FlatLayerInfo(230, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      func_146421_a(
         "Water World",
         Item.getItemFromBlock(Blocks.flowing_water),
         BiomeGenBase.plains,
         Arrays.asList("village", "biome_1"),
         new FlatLayerInfo(90, Blocks.water),
         new FlatLayerInfo(5, Blocks.sand),
         new FlatLayerInfo(5, Blocks.dirt),
         new FlatLayerInfo(5, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      func_146421_a(
         "Overworld",
         Item.getItemFromBlock(Blocks.tallgrass),
         BiomeGenBase.plains,
         Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon", "lake", "lava_lake"),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(3, Blocks.dirt),
         new FlatLayerInfo(59, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      func_146421_a(
         "Snowy Kingdom",
         Item.getItemFromBlock(Blocks.snow_layer),
         BiomeGenBase.icePlains,
         Arrays.asList("village", "biome_1"),
         new FlatLayerInfo(1, Blocks.snow_layer),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(3, Blocks.dirt),
         new FlatLayerInfo(59, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      func_146421_a(
         "Bottomless Pit",
         Items.feather,
         BiomeGenBase.plains,
         Arrays.asList("village", "biome_1"),
         new FlatLayerInfo(1, Blocks.grass),
         new FlatLayerInfo(3, Blocks.dirt),
         new FlatLayerInfo(2, Blocks.cobblestone)
      );
      func_146421_a(
         "Desert",
         Item.getItemFromBlock(Blocks.sand),
         BiomeGenBase.desert,
         Arrays.asList("village", "biome_1", "decoration", "stronghold", "mineshaft", "dungeon"),
         new FlatLayerInfo(8, Blocks.sand),
         new FlatLayerInfo(52, Blocks.sandstone),
         new FlatLayerInfo(3, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
      func_146425_a(
         "Redstone Ready",
         Items.redstone,
         BiomeGenBase.desert,
         new FlatLayerInfo(52, Blocks.sandstone),
         new FlatLayerInfo(3, Blocks.stone),
         new FlatLayerInfo(1, Blocks.bedrock)
      );
   }

   public static class LayerItem {
      public Item field_148234_a;
      public String field_148232_b;
      public String field_148233_c;

      public LayerItem(Item par1, String par2, String par3) {
         this.field_148234_a = par1;
         this.field_148232_b = par2;
         this.field_148233_c = par3;
      }
   }

   public class ListSlot extends GuiSlot {
      public int field_148175_k = -1;

      public ListSlot() {
         super(GuiFlatPresets.this.mc, GuiFlatPresets.this.width, GuiFlatPresets.this.height, 80, GuiFlatPresets.this.height - 37, 24);
      }

      private void func_148172_a(int par1, int par2, Item par3) {
         this.func_148173_e(par1 + 1, par2 + 1);
         GL11.glEnable(32826);
         RenderHelper.enableGUIStandardItemLighting();
         GuiFlatPresets.field_146437_a
            .renderItemIntoGUI(GuiFlatPresets.this.fontRendererObj, GuiFlatPresets.this.mc.getTextureManager(), new ItemStack(par3, 1, 0), par1 + 2, par2 + 2);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(32826);
      }

      private void func_148173_e(int par1, int par2) {
         this.func_148171_c(par1, par2, 0, 0);
      }

      private void func_148171_c(int par1, int par2, int par3, int par4) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GuiFlatPresets.this.mc.getTextureManager().bindTexture(Gui.statIcons);
         float var5 = 2.0F * 0.00390625F;
         float var6 = 0.84313726F * 0.009265988F;
         boolean var7 = true;
         boolean var8 = true;
         Tessellator var9 = Tessellator.instance;
         var9.startDrawingQuads();
         var9.addVertexWithUV(
            (double)(par1 + 0),
            (double)(par2 + 18),
            (double)GuiFlatPresets.zLevel,
            (double)((float)(par3 + 0) * 0.006760817F * 1.1555556F),
            (double)((float)(par4 + 18) * 7.2F * 0.0010850695F)
         );
         var9.addVertexWithUV(
            (double)(par1 + 18),
            (double)(par2 + 18),
            (double)GuiFlatPresets.zLevel,
            (double)((float)(par3 + 18) * 0.01875F * 0.41666666F),
            (double)((float)(par4 + 18) * 0.0052083335F * 1.5F)
         );
         var9.addVertexWithUV(
            (double)(par1 + 18),
            (double)(par2 + 0),
            (double)GuiFlatPresets.zLevel,
            (double)((float)(par3 + 18) * 1.9148936F * 0.004079861F),
            (double)((float)(par4 + 0) * 0.0234375F * 0.33333334F)
         );
         var9.addVertexWithUV(
            (double)(par1 + 0),
            (double)(par2 + 0),
            (double)GuiFlatPresets.zLevel,
            (double)((float)(par3 + 0) * 0.1953125F * 0.04F),
            (double)((float)(par4 + 0) * 3.24F * 0.0024112654F)
         );
         var9.draw();
      }

      @Override
      public int getSize() {
         return GuiFlatPresets.field_146431_f.size();
      }

      @Override
      public void elementClicked(int par1, boolean par2, int par3, int par4) {
         this.field_148175_k = par1;
         GuiFlatPresets.this.func_146426_g();
         GuiFlatPresets.this.field_146433_u
            .setText(((GuiFlatPresets.LayerItem)GuiFlatPresets.field_146431_f.get(GuiFlatPresets.this.field_146435_s.field_148175_k)).field_148233_c);
      }

      @Override
      public boolean isSelected(int par1) {
         return par1 == this.field_148175_k;
      }

      @Override
      public void drawBackground() {
      }

      @Override
      public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
         GuiFlatPresets.LayerItem var8 = (GuiFlatPresets.LayerItem)GuiFlatPresets.field_146431_f.get(par1);
         this.func_148172_a(par2, par3, var8.field_148234_a);
         GuiFlatPresets.this.fontRendererObj.drawString(var8.field_148232_b, par2 + 18 + 5, par3 + 6, 16777215);
      }
   }
}
