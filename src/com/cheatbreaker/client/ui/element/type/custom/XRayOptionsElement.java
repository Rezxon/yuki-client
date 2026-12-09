package com.cheatbreaker.client.ui.element.type.custom;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class XRayOptionsElement extends AbstractModulesGuiElement {
   private String string;
   private List list;
   private RenderItem renderItem = new RenderItem();

   public XRayOptionsElement(List list, String string, float f) {
      super(f);
      this.height = 220;
      this.list = list;
      this.string = string;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      CheatBreaker.getInstance().ubuntuMedium16px.drawString(this.string.toUpperCase(), (float)(this.x + 10), (float)(this.width + 2), -1895825408);
      Minecraft var4 = Minecraft.getMinecraft();
      List var5 = CheatBreaker.getInstance().getModuleManager().xray.getBlocks();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(32826);
      RenderHelper.enableStandardItemLighting();
      RenderHelper.enableGUIStandardItemLighting();
      int var6 = 0;
      int var7 = 0;

      for (Block var9 : (Iterable<Block>)(Iterable)Block.blockRegistry) {
         Item var10 = Item.getItemFromBlock(var9);
         if (var10 != null) {
            if (var6 >= 15) {
               var6 = 0;
               var7++;
            }

            int var11 = this.x + 12 + var6 * 20;
            int var12 = this.width + 14 + var7 * 20;
            boolean var13 = (float)mouseX > (float)(var11 - 2) * this.scale
               && (float)mouseX < (float)(var11 + 18) * this.scale
               && (float)mouseY > (float)(var12 - 2 + this.yOffset) * this.scale
               && (float)mouseY < (float)(var12 + 18 + this.yOffset) * this.scale;
            if (var5.contains(Item.getIdFromItem(var10))) {
               Gui.drawRect((float)(var11 - 2), (float)(var12 - 2), (float)(var11 + 18), (float)(var12 + 18), 2130771712);
            } else if (var13) {
               Gui.drawRect((float)(var11 - 2), (float)(var12 - 2), (float)(var11 + 18), (float)(var12 + 18), 1325400319);
            }

            this.renderItem.renderItemAndEffectIntoGUI(var4.fontRendererObj, var4.getTextureManager(), new ItemStack(var10), var11, var12);
            var6++;
         }
      }

      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(32826);
      GL11.glDisable(3042);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      try {
         List var4 = CheatBreaker.getInstance().getModuleManager().xray.getBlocks();
         int var5 = 0;
         int var6 = 0;

         for (Block var8 : (Iterable<Block>)(Iterable)Block.blockRegistry) {
            Item var9 = Item.getItemFromBlock(var8);
            if (var9 != null) {
               if (var5 >= 15) {
                  var5 = 0;
                  var6++;
               }

               int var10 = this.x + 12 + var5 * 20;
               int var11 = this.width + 14 + var6 * 20;
               boolean var12 = (float)mouseX > (float)(var10 - 2) * this.scale
                  && (float)mouseX < (float)(var10 + 18) * this.scale
                  && (float)mouseY > (float)(var11 - 2 + this.yOffset) * this.scale
                  && (float)mouseY < (float)(var11 + 18 + this.yOffset) * this.scale;
               if (var12 && button == 0) {
                  int var13 = Item.getIdFromItem(var9);
                  if (var4.contains(var13)) {
                     CheatBreaker.getInstance().getModuleManager().xray.getBlocks().removeIf(n2 -> n2 == var13);
                  } else {
                     CheatBreaker.getInstance().getModuleManager().xray.getBlocks().add(var13);
                  }

                  if (CheatBreaker.getInstance().getModuleManager().xray.isIsEditable()) {
                     Minecraft.getMinecraft().renderGlobal.loadRenderers();
                  }

                  Minecraft.getMinecraft()
                     .getSoundHandler()
                     .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               }

               var5++;
            }
         }
      } catch (Exception var14) {
         var14.printStackTrace();
      }
   }
}
