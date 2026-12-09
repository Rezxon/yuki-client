package com.cheatbreaker.client.module.type.armourstatus;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.module.CBAnchorHelper;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.module.CBPositionEnum;
import com.cheatbreaker.client.ui.util.HudUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class ArmourStatusItem {
   public final ItemStack itemStack;
   public final int field_415;
   public final int field_416;
   public final int field_417;
   private int field_418;
   private int field_419;
   private String string = "";
   private int field_421;
   private String string2 = "";
   private int field_423;
   private final boolean field_424;
   private Minecraft minecraft = Minecraft.getMinecraft();

   public ArmourStatusItem(ItemStack lIlIlIlIlIllllIlllIIIlIlI2, int n, int n2, int n3, boolean bl) {
      this.itemStack = lIlIlIlIlIllllIlllIIIlIlI2;
      this.field_415 = n;
      this.field_416 = n2;
      this.field_417 = n3;
      this.field_424 = bl;
      this.method_163();
   }

   public int method_165() {
      return this.field_418;
   }

   public int method_164() {
      return this.field_419;
   }

   private void method_163() {
      this.field_419 = (Boolean)ArmourStatusModule.itemName.getValue()
         ? Math.max(Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT * 2, this.field_416)
         : Math.max(this.minecraft.fontRendererObj.FONT_HEIGHT, this.field_416);
      if (this.itemStack != null) {
         int var1 = 1;
         int var2 = 1;
         if ((
               this.field_424 && (Boolean)ArmourStatusModule.showArmourDamage.getValue()
                  || !this.field_424 && (Boolean)ArmourStatusModule.showItemDamage.getValue()
            )
            && this.itemStack.isItemStackDamageable()) {
            var2 = this.itemStack.getMaxDurability() + 1;
            var1 = var2 - this.itemStack.getCurrentDurability();
            if (((String)ArmourStatusModule.damageDisplayType.getValue()).equalsIgnoreCase("value")) {
               this.string2 = "§"
                  + ArmourStatusDamageComparable.getDamageColor(
                     ArmourStatusModule.damageColors,
                     ((String)ArmourStatusModule.damageThreshold.getValue()).equalsIgnoreCase("percent") ? var1 * 100 / var2 : var1
                  )
                  + var1
                  + ((Boolean)ArmourStatusModule.showMaxDamage.getValue() ? "/" + var2 : "");
            } else if (((String)ArmourStatusModule.damageDisplayType.getValue()).equalsIgnoreCase("percent")) {
               this.string2 = "§"
                  + ArmourStatusDamageComparable.getDamageColor(
                     ArmourStatusModule.damageColors,
                     ((String)ArmourStatusModule.damageThreshold.getValue()).equalsIgnoreCase("percent") ? var1 * 100 / var2 : var1
                  )
                  + var1 * 100 / var2
                  + "%";
            }
         }

         this.field_423 = this.minecraft.fontRendererObj.getStringWidth(HudUtil.method_460(this.string2));
         this.field_418 = this.field_417 + this.field_415 + this.field_417 + this.field_423;
         if ((Boolean)ArmourStatusModule.itemName.getValue()) {
            this.string = this.itemStack.getDisplayName();
            this.field_418 = this.field_417
               + this.field_415
               + this.field_417
               + Math.max(this.minecraft.fontRendererObj.getStringWidth(HudUtil.method_460(this.string)), this.field_423);
         }

         this.field_421 = this.minecraft.fontRendererObj.getStringWidth(HudUtil.method_460(this.string));
      }
   }

   public void method_166(float f, float f2) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(32826);
      RenderHelper.enableStandardItemLighting();
      RenderHelper.enableGUIStandardItemLighting();
      ArmourStatusModule.renderItem.zLevel = (float)-10;
      CBGuiAnchor var3 = CheatBreaker.getInstance().getModuleManager().armourStatus.getGuiAnchor();
      boolean var4 = CBAnchorHelper.getHorizontalPositionEnum(var3) == CBPositionEnum.RIGHT;
      if (var4) {
         ArmourStatusModule.renderItem
            .renderItemAndEffectIntoGUI(
               this.minecraft.fontRendererObj, this.minecraft.getTextureManager(), this.itemStack, (int)(f - (float)(this.field_415 + this.field_417)), (int)f2
            );
         HudUtil.renderItemOverlayIntoGUI(
            this.minecraft.fontRendererObj,
            this.itemStack,
            (int)(f - (float)(this.field_415 + this.field_417)),
            (int)f2,
            (Boolean)ArmourStatusModule.damageOverlay.getValue(),
            (Boolean)ArmourStatusModule.itemCount.getValue()
         );
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(32826);
         GL11.glDisable(3042);
         this.minecraft
            .fontRendererObj
            .drawStringWithShadow(this.string + "§r", f - (float)(this.field_417 + this.field_415 + this.field_417) - (float)this.field_421, f2, 16777215);
         this.minecraft
            .fontRendererObj
            .drawStringWithShadow(
               this.string2 + "§r",
               f - (float)(this.field_417 + this.field_415 + this.field_417) - (float)this.field_423,
               f2 + (float)((Boolean)ArmourStatusModule.itemName.getValue() ? this.field_419 / 2 : this.field_419 / 4),
               16777215
            );
      } else {
         ArmourStatusModule.renderItem
            .renderItemAndEffectIntoGUI(this.minecraft.fontRendererObj, this.minecraft.getTextureManager(), this.itemStack, (int)f, (int)f2);
         HudUtil.renderItemOverlayIntoGUI(
            this.minecraft.fontRendererObj,
            this.itemStack,
            (int)f,
            (int)f2,
            (Boolean)ArmourStatusModule.damageOverlay.getValue(),
            (Boolean)ArmourStatusModule.itemCount.getValue()
         );
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(32826);
         GL11.glDisable(3042);
         this.minecraft.fontRendererObj.drawStringWithShadow(this.string + "§r", f + (float)this.field_415 + (float)this.field_417, f2, 16777215);
         this.minecraft
            .fontRendererObj
            .drawStringWithShadow(
               this.string2 + "§r",
               f + (float)this.field_415 + (float)this.field_417,
               f2 + (float)((Boolean)ArmourStatusModule.itemName.getValue() ? this.field_419 / 2 : this.field_419 / 4),
               16777215
            );
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
