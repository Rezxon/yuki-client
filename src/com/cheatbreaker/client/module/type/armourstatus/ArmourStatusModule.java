package com.cheatbreaker.client.module.type.armourstatus;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.RenderPreviewEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBAnchorHelper;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.module.CBModulePlaceGui;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.module.CBPositionEnum;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ArmourStatusModule extends AbstractModule {
   private Setting generalOptionsLabel;
   public static Setting listMode;
   public static Setting itemName;
   public static Setting itemCount;
   public static Setting showWhileTying;
   public static Setting equippedItem;
   private Setting damageOptionsLabel;
   public static Setting damageOverlay;
   public static Setting showItemDamage;
   public static Setting showArmourDamage;
   public static Setting showMaxDamage;
   private Setting damageDisplay;
   public static Setting damageDisplayType;
   public static Setting damageThreshold;
   public static RenderItem renderItem = new RenderItem();
   public static final List<ArmourStatusDamageComparable> damageColors = new ArrayList<>();
   private static List<ArmourStatusItem> items = new ArrayList<>();
   private static ScaledResolution scaledResolution2;

   public ArmourStatusModule() {
      super("Armor Status");
      this.setDefaultAnchor(CBGuiAnchor.RIGHT_BOTTOM);
      this.setDefaultState(false);
      this.generalOptionsLabel = new Setting(this, "label").setValue("General Options");
      listMode = new Setting(this, "List Mode").setValue("vertical").method_468(new String[]{"vertical", "horizontal"});
      itemName = new Setting(this, "Item Name").setValue(false);
      itemCount = new Setting(this, "Item Count").setValue(true);
      equippedItem = new Setting(this, "Equipped Item").setValue(true);
      showWhileTying = new Setting(this, "Show While Typing").setValue(false);
      this.damageOptionsLabel = new Setting(this, "label").setValue("Damage Options");
      damageOverlay = new Setting(this, "Damage Overlay").setValue(true);
      showItemDamage = new Setting(this, "Show Item Damage").setValue(true);
      showArmourDamage = new Setting(this, "Show Armor Damage").setValue(true);
      showMaxDamage = new Setting(this, "Show Max Damage").setValue(false);
      this.damageDisplay = new Setting(this, "label").setValue("Damage Display");
      damageDisplayType = new Setting(this, "Damage Display Type").setValue("value").method_468(new String[]{"value", "percent", "none"});
      damageThreshold = new Setting(this, "Damage Threshold Type").setValue("percent").method_468(new String[]{"percent", "value"});
      damageColors.add(new ArmourStatusDamageComparable(10, "4"));
      damageColors.add(new ArmourStatusDamageComparable(25, "c"));
      damageColors.add(new ArmourStatusDamageComparable(40, "6"));
      damageColors.add(new ArmourStatusDamageComparable(60, "e"));
      damageColors.add(new ArmourStatusDamageComparable(80, "7"));
      damageColors.add(new ArmourStatusDamageComparable(100, "f"));
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/diamond_chestplate.png"), 34, 34);
      this.addEvent(RenderPreviewEvent.class, this::renderPreview);
      this.addEvent(GuiDrawEvent.class, this::renderReal);
   }

   private void renderPreview(RenderPreviewEvent lIllIlIlllIIlIIllIIlIIlII2) {
      if (this.isRenderHud()) {
         ArrayList var2 = new ArrayList();

         for (int var3 = 3; var3 >= 0; var3--) {
            ItemStack var4 = this.minecraft.thePlayer.inventory.armorInventory[var3];
            if (var4 != null) {
               var2.add(new ArmourStatusItem(var4, 16, 16, 2, var3 > -1));
            }
         }

         if (var2.isEmpty()) {
            var2.add(new ArmourStatusItem(new ItemStack(Item.getItemById(310)), 16, 16, 2, true));
            var2.add(new ArmourStatusItem(new ItemStack(Item.getItemById(311)), 16, 16, 2, true));
            var2.add(new ArmourStatusItem(new ItemStack(Item.getItemById(312)), 16, 16, 2, true));
            var2.add(new ArmourStatusItem(new ItemStack(Item.getItemById(313)), 16, 16, 2, true));
         }

         if ((Boolean)equippedItem.getValue() && this.minecraft.thePlayer.getCurrentEquippedItem() != null) {
            var2.add(new ArmourStatusItem(this.minecraft.thePlayer.getCurrentEquippedItem(), 16, 16, 2, false));
         } else if ((Boolean)equippedItem.getValue()) {
            var2.add(new ArmourStatusItem(new ItemStack(Item.getItemById(276)), 16, 16, 2, false));
         }

         GL11.glPushMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         scaledResolution2 = lIllIlIlllIIlIIllIIlIIlII2.method_531();
         this.scaleAndTranslate(scaledResolution2);
         this.method_540(this.minecraft, var2);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }
   }

   private void renderReal(GuiDrawEvent lIllIllIlIIllIllIlIlIIlIl2) {
      if (this.isRenderHud()) {
         if (!(this.minecraft.currentScreen instanceof CBModulesGui)
            && !(this.minecraft.currentScreen instanceof CBModulePlaceGui)
            && (!(this.minecraft.currentScreen instanceof GuiChat) || (Boolean)showWhileTying.getValue())) {
            this.updateItems(this.minecraft);
            if (!items.isEmpty()) {
               GL11.glPushMatrix();
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               scaledResolution2 = lIllIllIlIIllIllIlIlIIlIl2.getResolution();
               this.scaleAndTranslate(scaledResolution2);
               this.method_540(this.minecraft, items);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glPopMatrix();
            }
         }
      }
   }

   private void updateItems(Minecraft minecraft) {
      items.clear();

      for (int var2 = 3; var2 >= -1; var2--) {
         ItemStack var3 = null;
         if (var2 == -1 && (Boolean)equippedItem.getValue()) {
            var3 = minecraft.thePlayer.getCurrentEquippedItem();
         } else if (var2 != -1) {
            var3 = minecraft.thePlayer.inventory.armorInventory[var2];
         }

         if (var3 != null) {
            items.add(new ArmourStatusItem(var3, 16, 16, 2, var2 > -1));
         }
      }
   }

   private void method_540(Minecraft minecraft, List<ArmourStatusItem> list) {
      if (list.size() > 0) {
         int var3 = (Boolean)itemName.getValue() ? 18 : 16;
         if (((String)listMode.getValue()).equalsIgnoreCase("vertical")) {
            int var4 = 0;
            int var5 = 0;
            boolean var6 = CBAnchorHelper.getHorizontalPositionEnum(this.getGuiAnchor()) == CBPositionEnum.RIGHT;

            for (ArmourStatusItem var8 : list) {
               var8.method_166(var6 ? this.width : 0.0F, (float)var4);
               var4 += var3;
               if (var8.method_165() > var5) {
                  var5 = var8.method_165();
               }
            }

            this.field_4 = (float)var4;
            this.width = (float)var5;
         } else if (((String)listMode.getValue()).equalsIgnoreCase("horizontal")) {
            byte var10 = 0;
            int var11 = 0;
            int var12 = 0;
            boolean var13 = CBAnchorHelper.getHorizontalPositionEnum(this.getGuiAnchor()) == CBPositionEnum.RIGHT;

            for (ArmourStatusItem var9 : list) {
               if (var13) {
                  var11 += var9.method_165();
               }

               var9.method_166((float)var11, (float)var10);
               if (!var13) {
                  var11 += var9.method_165();
               }

               if (var9.method_164() > var12) {
                  var12 += var9.method_164();
               }
            }

            this.field_4 = (float)var12;
            this.width = (float)var11;
         }
      }
   }
}
