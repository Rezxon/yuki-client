package net.minecraft.client.gui;

import java.util.Random;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnchantmentNameParts;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

public class GuiEnchantment extends GuiContainer {
   private static final ResourceLocation field_147078_C = new ResourceLocation("textures/gui/container/enchanting_table.png");
   private static final ResourceLocation field_147070_D = new ResourceLocation("textures/entity/enchanting_table_book.png");
   private static final ModelBook field_147072_E = new ModelBook();
   private Random field_147074_F = new Random();
   private ContainerEnchantment field_147075_G = (ContainerEnchantment)this.inventorySlots;
   public int field_147073_u;
   public float field_147071_v;
   public float field_147069_w;
   public float field_147082_x;
   public float field_147081_y;
   public float field_147080_z;
   public float field_147076_A;
   public ItemStack field_147077_B;
   private String field_147079_H;

   public GuiEnchantment(InventoryPlayer par1, World par2, int par3, int par4, int par5, String par6) {
      super(new ContainerEnchantment(par1, par2, par3, par4, par5));
      this.field_147079_H = par6;
   }

   @Override
   public void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
      this.fontRendererObj.drawString(this.field_147079_H == null ? I18n.format("container.enchant") : this.field_147079_H, 12, 5, 4210752);
      this.fontRendererObj.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.func_147068_g();
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;

      for (int var6 = 0; var6 < 3; var6++) {
         int var7 = mouseX - (var4 + 60);
         int var8 = mouseY - (var5 + 14 + 19 * var6);
         if (var7 >= 0 && var8 >= 0 && var7 < 108 && var8 < 19 && this.field_147075_G.enchantItem(this.mc.thePlayer, var6)) {
            this.mc.playerController.sendEnchantPacket(this.field_147075_G.windowId, var6);
         }
      }
   }

   @Override
   public void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(field_147078_C);
      int var4 = (this.width - this.xSize) / 2;
      int var5 = (this.height - this.ySize) / 2;
      method_209(var4, var5, 0, 0, this.xSize, this.ySize);
      GL11.glPushMatrix();
      GL11.glMatrixMode(5889);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      ScaledResolution var6 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
      GL11.glViewport(
         (var6.getScaledWidth() - 320) / 2 * var6.getScaleFactor(),
         (var6.getScaledHeight() - 240) / 2 * var6.getScaleFactor(),
         320 * var6.getScaleFactor(),
         240 * var6.getScaleFactor()
      );
      GL11.glTranslatef(0.5217391F * -0.6516667F, 0.69F * 0.33333334F, 0.0F);
      Project.gluPerspective((float)90, 0.021276595F * 62.66667F, (float)9, (float)80);
      float var7 = 1.0F;
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      RenderHelper.enableStandardItemLighting();
      GL11.glTranslatef(0.0F, 0.3030303F * 10.889999F, (float)-16);
      GL11.glScalef(var7, var7, var7);
      float var8 = (float)5;
      GL11.glScalef(var8, var8, var8);
      GL11.glRotatef((float)180, 0.0F, 0.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(field_147070_D);
      GL11.glRotatef((float)20, 1.0F, 0.0F, 0.0F);
      float var9 = this.field_147076_A + (this.field_147080_z - this.field_147076_A) * partialTicks;
      GL11.glTranslatef((1.0F - var9) * 30.0F * 0.006666667F, (1.0F - var9) * 0.47191012F * 0.21190476F, (1.0F - var9) * 3.0625F * 0.08163265F);
      GL11.glRotatef(-(1.0F - var9) * (float)90 - (float)90, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef((float)180, 1.0F, 0.0F, 0.0F);
      float var10 = this.field_147069_w + (this.field_147071_v - this.field_147069_w) * partialTicks + 0.40425533F * 0.618421F;
      float var11 = this.field_147069_w + (this.field_147071_v - this.field_147069_w) * partialTicks + 0.52040815F * 1.4411765F;
      var10 = (var10 - (float)MathHelper.truncateDoubleToInt((double)var10)) * 1.4325581F * 1.1168832F - 0.18095239F * 1.6578947F;
      var11 = (var11 - (float)MathHelper.truncateDoubleToInt((double)var11)) * 1.2444445F * 1.2857143F - 0.18032786F * 1.6636364F;
      if (var10 < 0.0F) {
         var10 = 0.0F;
      }

      if (var11 < 0.0F) {
         var11 = 0.0F;
      }

      if (var10 > 1.0F) {
         var10 = 1.0F;
      }

      if (var11 > 1.0F) {
         var11 = 1.0F;
      }

      GL11.glEnable(32826);
      field_147072_E.render((Entity)null, 0.0F, var10, var11, var9, 0.0F, 0.005859375F * 10.666667F);
      GL11.glDisable(32826);
      RenderHelper.disableStandardItemLighting();
      GL11.glMatrixMode(5889);
      GL11.glViewport(0, 0, this.mc.field_739, this.mc.field_740);
      GL11.glPopMatrix();
      GL11.glMatrixMode(5888);
      GL11.glPopMatrix();
      RenderHelper.disableStandardItemLighting();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      EnchantmentNameParts.instance.reseedRandomGenerator(this.field_147075_G.nameSeed);

      for (int var12 = 0; var12 < 3; var12++) {
         String var13 = EnchantmentNameParts.instance.generateNewRandomName();
         zLevel = 0.0F;
         this.mc.getTextureManager().bindTexture(field_147078_C);
         int var14 = this.field_147075_G.enchantLevels[var12];
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         if (var14 == 0) {
            method_209(var4 + 60, var5 + 14 + 19 * var12, 0, 185, 108, 19);
         } else {
            String var15 = "" + var14;
            FontRenderer var16 = this.mc.standardGalacticFontRenderer;
            int var17 = 6839882;
            if (this.mc.thePlayer.experienceLevel < var14 && !this.mc.thePlayer.capabilities.isCreativeMode) {
               method_209(var4 + 60, var5 + 14 + 19 * var12, 0, 185, 108, 19);
               var16.drawSplitString(var13, var4 + 62, var5 + 16 + 19 * var12, 104, (var17 & 16711422) >> 1);
               var16 = this.mc.fontRendererObj;
               var17 = 4226832;
               var16.drawStringWithShadow(var15, (float)(var4 + 62 + 104 - var16.getStringWidth(var15)), (float)(var5 + 16 + 19 * var12 + 7), var17);
            } else {
               int var18 = mouseX - (var4 + 60);
               int var19 = mouseY - (var5 + 14 + 19 * var12);
               if (var18 >= 0 && var19 >= 0 && var18 < 108 && var19 < 19) {
                  method_209(var4 + 60, var5 + 14 + 19 * var12, 0, 204, 108, 19);
                  var17 = 16777088;
               } else {
                  method_209(var4 + 60, var5 + 14 + 19 * var12, 0, 166, 108, 19);
               }

               var16.drawSplitString(var13, var4 + 62, var5 + 16 + 19 * var12, 104, var17);
               var16 = this.mc.fontRendererObj;
               var17 = 8453920;
               var16.drawStringWithShadow(var15, (float)(var4 + 62 + 104 - var16.getStringWidth(var15)), (float)(var5 + 16 + 19 * var12 + 7), var17);
            }
         }
      }
   }

   public void func_147068_g() {
      ItemStack var1 = this.inventorySlots.getSlot(0).getStack();
      if (!ItemStack.areItemStacksEqual(var1, this.field_147077_B)) {
         this.field_147077_B = var1;

         do {
            this.field_147082_x = this.field_147082_x + (float)(this.field_147074_F.nextInt(4) - this.field_147074_F.nextInt(4));
         } while (this.field_147071_v <= this.field_147082_x + 1.0F && this.field_147071_v >= this.field_147082_x - 1.0F);
      }

      this.field_147073_u++;
      this.field_147069_w = this.field_147071_v;
      this.field_147076_A = this.field_147080_z;
      boolean var2 = false;

      for (int var3 = 0; var3 < 3; var3++) {
         if (this.field_147075_G.enchantLevels[var3] != 0) {
            var2 = true;
         }
      }

      if (var2) {
         this.field_147080_z += 7.6666665F * 0.026086958F;
      } else {
         this.field_147080_z -= 0.40555558F * 0.49315068F;
      }

      if (this.field_147080_z < 0.0F) {
         this.field_147080_z = 0.0F;
      }

      if (this.field_147080_z > 1.0F) {
         this.field_147080_z = 1.0F;
      }

      float var5 = (this.field_147082_x - this.field_147071_v) * 1.4153847F * 0.2826087F;
      float var4 = 0.025F * 8.0F;
      if (var5 < -var4) {
         var5 = -var4;
      }

      if (var5 > var4) {
         var5 = var4;
      }

      this.field_147081_y = this.field_147081_y + (var5 - this.field_147081_y) * 0.49787232F * 1.8076923F;
      this.field_147071_v = this.field_147071_v + this.field_147081_y;
   }
}
