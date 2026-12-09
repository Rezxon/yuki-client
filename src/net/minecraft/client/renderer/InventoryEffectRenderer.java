package net.minecraft.client.renderer;

import com.cheatbreaker.client.util.ClientRef;
import java.util.Collection;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.lwjgl.opengl.GL11;

public abstract class InventoryEffectRenderer extends GuiContainer {
   private boolean hasActivePotionEffects;

   public InventoryEffectRenderer(Container par1) {
      super(par1);
   }

   @Override
   public void s_() {
      super.s_();
      boolean var1 = ClientRef.cb.getModuleManager().potionStatus.isIsEditable()
         && (Boolean)ClientRef.cb.getModuleManager().potionStatus.showPotionInfoInInventory.getValue();
      boolean var2 = !ClientRef.cb.getModuleManager().potionStatus.isIsEditable() && (Boolean)ClientRef.cb.getGlobalSettings().showPotionInfo.getValue();
      boolean var3 = (Boolean)ClientRef.cb.getGlobalSettings().shiftEffects.getValue();
      if (!this.mc.thePlayer.getActivePotionEffects().isEmpty() && (var1 || var2)) {
         if (var3) {
            this.guiLeft = 160 + (this.width - this.xSize - 200) / 2;
         }

         this.hasActivePotionEffects = true;
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      super.drawScreen(mouseX, mouseY, partialTicks);
      boolean var4 = ClientRef.cb.getModuleManager().potionStatus.isIsEditable()
         && (Boolean)ClientRef.cb.getModuleManager().potionStatus.showPotionInfoInInventory.getValue();
      boolean var5 = !ClientRef.cb.getModuleManager().potionStatus.isIsEditable() && (Boolean)ClientRef.cb.getGlobalSettings().showPotionInfo.getValue();
      if (this.hasActivePotionEffects && (var4 || var5)) {
         this.drawActivePotionEffects();
      }
   }

   private void drawActivePotionEffects() {
      int var1 = this.guiLeft - 124;
      int var2 = this.guiTop;
      boolean var3 = true;
      Collection var4 = this.mc.thePlayer.getActivePotionEffects();
      if (!var4.isEmpty()) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(2896);
         int var5 = 33;
         if (var4.size() > 5) {
            var5 = 132 / (var4.size() - 1);
         }

         for (PotionEffect var7 : this.mc.thePlayer.getActivePotionEffects()) {
            Potion var8 = Potion.potionTypes[var7.getPotionID()];
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(GuiContainer.inventoryBackground);
            Gui.method_209(var1, var2, 0, 166, 140, 32);
            if (var8.hasStatusIcon()) {
               int var9 = var8.getStatusIconIndex();
               Gui.method_209(var1 + 6, var2 + 7, 0 + var9 % 8 * 18, 198 + var9 / 8 * 18, 18, 18);
            }

            String var11 = I18n.format(var8.getName());
            if (var7.getAmplifier() == 1) {
               var11 = var11 + " " + I18n.format("enchantment.level.2");
            } else if (var7.getAmplifier() == 2) {
               var11 = var11 + " " + I18n.format("enchantment.level.3");
            } else if (var7.getAmplifier() == 3) {
               var11 = var11 + " " + I18n.format("enchantment.level.4");
            }

            this.fontRendererObj.drawStringWithShadow(var11, (float)(var1 + 10 + 18), (float)(var2 + 6), 16777215);
            String var10 = Potion.getDurationString(var7);
            this.fontRendererObj.drawStringWithShadow(var10, (float)(var1 + 10 + 18), (float)(var2 + 6 + 10), 8355711);
            var2 += var5;
         }
      }
   }
}
