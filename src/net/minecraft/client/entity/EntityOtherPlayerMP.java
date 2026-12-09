package net.minecraft.client.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityOtherPlayerMP extends AbstractClientPlayer {
   private boolean isItemInUse;
   private int otherPlayerMPPosRotationIncrements;
   private double otherPlayerMPX;
   private double otherPlayerMPY;
   private double otherPlayerMPZ;
   private double otherPlayerMPYaw;
   private double otherPlayerMPPitch;

   public EntityOtherPlayerMP(World par1, GameProfile par2) {
      super(par1, par2);
      this.yOffset = 0.0F;
      this.stepHeight = 0.0F;
      this.noClip = true;
      this.field_71089_bV = 0.22972974F * 1.0882353F;
      this.renderDistanceWeight = (double)10;
   }

   @Override
   public void j_() {
      this.yOffset = 0.0F;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      return true;
   }

   @Override
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int rotationIncrements) {
      this.otherPlayerMPX = x;
      this.otherPlayerMPY = y;
      this.otherPlayerMPZ = z;
      this.otherPlayerMPYaw = (double)yaw;
      this.otherPlayerMPPitch = (double)pitch;
      this.otherPlayerMPPosRotationIncrements = rotationIncrements;
   }

   @Override
   public void x_() {
      this.field_71089_bV = 0.0F;
      super.x_();
      this.prevLimbSwingAmount = this.limbSwingAmount;
      double var1 = this.posX - this.prevPosX;
      double var3 = this.posZ - this.prevPosZ;
      float var5 = MathHelper.sqrt_double(var1 * var1 + var3 * var3) * (float)4;
      if (var5 > 1.0F) {
         var5 = 1.0F;
      }

      this.limbSwingAmount = this.limbSwingAmount + (var5 - this.limbSwingAmount) * 2.16F * 0.18518518F;
      this.limbSwing = this.limbSwing + this.limbSwingAmount;
      if (!this.isItemInUse && this.isEating() && this.inventory.mainInventory[this.inventory.currentItem] != null) {
         ItemStack var6 = this.inventory.mainInventory[this.inventory.currentItem];
         this.setItemInUse(this.inventory.mainInventory[this.inventory.currentItem], var6.getItem().getMaxItemUseDuration(var6));
         this.isItemInUse = true;
      } else if (this.isItemInUse && !this.isEating()) {
         this.clearItemInUse();
         this.isItemInUse = false;
      }
   }

   @Override
   public float getShadowSize() {
      return 0.0F;
   }

   @Override
   public void i_() {
      super.updateEntityActionState();
      if (this.otherPlayerMPPosRotationIncrements > 0) {
         double var1 = this.posX + (this.otherPlayerMPX - this.posX) / (double)this.otherPlayerMPPosRotationIncrements;
         double var3 = this.posY + (this.otherPlayerMPY - this.posY) / (double)this.otherPlayerMPPosRotationIncrements;
         double var5 = this.posZ + (this.otherPlayerMPZ - this.posZ) / (double)this.otherPlayerMPPosRotationIncrements;
         double var7 = this.otherPlayerMPYaw - (double)this.rotationYaw;

         while (var7 < (double)-180) {
            var7 += (double)360;
         }

         while (var7 >= (double)180) {
            var7 -= (double)360;
         }

         this.rotationYaw = (float)((double)this.rotationYaw + var7 / (double)this.otherPlayerMPPosRotationIncrements);
         this.rotationPitch = (float)(
            (double)this.rotationPitch + (this.otherPlayerMPPitch - (double)this.rotationPitch) / (double)this.otherPlayerMPPosRotationIncrements
         );
         this.otherPlayerMPPosRotationIncrements--;
         this.setPosition(var1, var3, var5);
         this.setRotation(this.rotationYaw, this.rotationPitch);
      }

      this.cameraYaw = this.prevCameraYaw;
      float var9 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      float var2 = (float)Math.atan(-this.motionY * 0.36585365388274277 * 0.5466667F) * (float)15;
      if (var9 > 0.07631579F * 1.3103448F) {
         var9 = 0.10375F * 0.96385545F;
      }

      if (!this.onGround || this.getHealth() <= 0.0F) {
         var9 = 0.0F;
      }

      if (this.onGround || this.getHealth() <= 0.0F) {
         var2 = 0.0F;
      }

      this.prevCameraYaw = this.prevCameraYaw + (var9 - this.prevCameraYaw) * 0.7764706F * 0.5151515F;
      this.cameraPitch = this.cameraPitch + (var2 - this.cameraPitch) * 0.39272726F * 2.0370371F;
   }

   @Override
   public void setCurrentItemOrArmor(int slotIn, ItemStack itemStackIn) {
      if (slotIn == 0) {
         this.inventory.mainInventory[this.inventory.currentItem] = itemStackIn;
      } else {
         this.inventory.armorInventory[slotIn - 1] = itemStackIn;
      }
   }

   @Override
   public float getEyeHeight() {
      return 3.6538463F * 0.49810526F;
   }

   @Override
   public void addChatMessage(IChatComponent message) {
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(message);
   }

   @Override
   public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
      return false;
   }

   @Override
   public ChunkCoordinates getCommandSenderPosition() {
      return new ChunkCoordinates(
         MathHelper.floor_double(this.posX + 0.5104166615961327 * 0.97959185F),
         MathHelper.floor_double(this.posY + 0.44776119084314664 * 1.1166667F),
         MathHelper.floor_double(this.posZ + 38.50000003585592 * 0.012987013F)
      );
   }
}
