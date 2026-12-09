package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.util.ClientRef;
import java.util.Collection;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ExcludeEffectsElement extends AbstractModulesGuiElement {
   private String label;
   private Collection<PotionEffect> blockList;
   private RenderItem renderItem = new RenderItem();

   public ExcludeEffectsElement(Collection<PotionEffect> list, String label, float var3) {
      super(var3);
      this.height = 220;
      this.blockList = list;
      this.label = label;
   }

   @Override
   public void handleDrawElement(int var1, int var2, float var3) {
      ClientRef.cb.ubuntuMedium16px.drawString(this.label.toUpperCase(), (float)(this.x + 10), (float)(this.width + 2), -1895825408);
      Minecraft var4 = Minecraft.getMinecraft();
      Collection<PotionEffect> blocksList = Minecraft.getMinecraft().thePlayer.getActivePotionEffects();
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
            boolean var13 = (float)var1 > (float)(var11 - 2) * this.scale
               && (float)var1 < (float)(var11 + 18) * this.scale
               && (float)var2 > (float)(var12 - 2 + this.yOffset) * this.scale
               && (float)var2 < (float)(var12 + 18 + this.yOffset) * this.scale;
            if (this.blockList.contains(Item.getIdFromItem(var10))) {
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
   public void handleMouseClick(int var1, int var2, int var3) {
      try {
         Collection<PotionEffect> blocksList = Minecraft.getMinecraft().thePlayer.getActivePotionEffects();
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
               boolean var12 = (float)var1 > (float)(var10 - 2) * this.scale
                  && (float)var1 < (float)(var10 + 18) * this.scale
                  && (float)var2 > (float)(var11 - 2 + this.yOffset) * this.scale
                  && (float)var2 < (float)(var11 + 18 + this.yOffset) * this.scale;
               if (var12 && var3 == 0) {
                  int item = Item.getIdFromItem(var9);
                  if (blocksList.contains(item)) {
                     ClientRef.cb.getModuleManager().xray.getBlocks().removeIf(var1x -> var1x == item);
                  } else {
                     ClientRef.cb.getModuleManager().xray.getBlocks().add(item);
                  }

                  if (ClientRef.cb.getModuleManager().xray.isIsEditable()) {
                     Minecraft.getMinecraft().renderGlobal.loadRenderers();
                  }

                  Minecraft.getMinecraft()
                     .getSoundHandler()
                     .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
               }

               var5++;
            }
         }
      } catch (Exception var13) {
         var13.printStackTrace();
      }
   }
}
