package net.minecraft.client.entity;

import com.cheatbreaker.client.custom.NameSpoofModule;
import com.cheatbreaker.client.custom.PingSpoofModule;
import com.cheatbreaker.client.custom.StaffBunnyhop;
import com.cheatbreaker.client.util.ClientCredits;
import com.cheatbreaker.client.util.ClientRef;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import jumpscare.Jumpscare;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSoundMinecartRiding;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0CPacketInput;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Session;
import net.minecraft.world.World;

public class EntityClientPlayerMP extends EntityPlayerSP {
   public final NetHandlerPlayClient sendQueue;
   private final StatFileWriter field_146108_bO;
   private double oldPosX;
   private double oldMinY;
   private double oldPosZ;
   private double oldPosY;
   private float oldRotationPitch;
   private float oldRotationYaw;
   private boolean wasSprinting;
   private boolean wasOnGround;
   private boolean wasSneaking;
   private int ticksSinceMovePacket;
   private boolean wasSneaking_2;
   private String clientBrand;
   public List list = new ArrayList();
   private boolean hasSetHealth;

   public EntityClientPlayerMP(Minecraft par1, World par2, Session par3, NetHandlerPlayClient par4, StatFileWriter par5) {
      super(par1, par2, par3, 0);
      this.sendQueue = par4;
      this.field_146108_bO = par5;
   }

   @Override
   public void moveEntityWithHeading(float var1, float var2) {
      if (StaffBunnyhop.method_329()) {
         double var3 = this.posX;
         double var5 = this.posY;
         double var7 = this.posZ;
         if (this.capabilities.isFlying && this.ridingEntity == null) {
            super.moveEntityWithHeading(var1, var2);
         } else {
            this.method_601(var1, var2);
         }

         this.addMovementStat(this.posX - var3, this.posY - var5, this.posZ - var7);
      } else {
         super.moveEntityWithHeading(var1, var2);
      }
   }

   public void method_614() {
      this.isJumping = false;
      if (!this.list.isEmpty()) {
         this.list.clear();
      }
   }

   @Override
   public void i_() {
      if (StaffBunnyhop.method_329()) {
         this.method_614();
      }

      super.i_();
   }

   @Override
   public void moveFlying(float var1, float var2, float var3) {
      if (StaffBunnyhop.method_329()) {
         if (this.capabilities.isFlying && this.ridingEntity == null || this.isInWater()) {
            super.moveFlying(var1, var2, var3);
            return;
         }

         var3 *= 2.15F;
         float[] var4 = this.a_(var1, var2);
         float[] var5 = new float[]{var4[0] * var3, var4[1] * var3};
         this.list.add(var5);
      } else {
         super.moveFlying(var1, var2, var3);
      }
   }

   @Override
   public void k_() {
      if (StaffBunnyhop.method_329()) {
         if (this.isSprinting()) {
            float var1 = this.rotationYaw * 0.016018774F * 1.0895523F;
            this.motionX = this.motionX + (double)(MathHelper.sin(var1) * 0.12380953F * 1.6153846F);
            this.motionZ = this.motionZ - (double)(MathHelper.cos(var1) * 0.23611112F * 0.84705883F);
         }

         this.sendHorseJump();
         this.hasSetHealth = true;
      }

      super.k_();
   }

   public double n_() {
      return (double)MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
   }

   public float o_() {
      float var1 = 1.0F;
      if (this.onGround) {
         Block var2 = this.worldObj
            .a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ));
         var1 = 1.0F - var2.slipperiness;
      }

      return var1;
   }

   public float p_() {
      float var1 = 0.91F;
      if (this.onGround) {
         var1 = 0.54600006F;
         Block var2 = this.worldObj
            .a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ));
         if (var2 != null) {
            var1 = var2.slipperiness * 2.142857F * 0.4246667F;
         }
      }

      return var1;
   }

   public float method_618() {
      float var1 = this.p_();
      float var2 = 0.16277136F / (var1 * var1 * var1);
      return this.getAIMoveSpeed() * var2;
   }

   public float[] a_(float var1, float var2) {
      float var3 = var1 * var1 + var2 * var2;
      float[] var4 = new float[]{0.0F, 0.0F};
      if (var3 >= 1.0E-4F) {
         var3 = MathHelper.sqrt_float(var3);
         if (var3 < 1.0F) {
            var3 = 1.0F;
         }

         var3 = 1.0F / var3;
         var1 *= var3;
         var2 *= var3;
         float var5 = MathHelper.sin(this.rotationYaw * 2.1470587F * 1.4632076F / 180.0F);
         float var6 = MathHelper.cos(this.rotationYaw * 9.74977F * 0.32222223F / 180.0F);
         var4[0] = var1 * var6 - var2 * var5;
         var4[1] = var2 * var6 + var1 * var5;
      }

      return var4;
   }

   public float method_602() {
      float var1 = this.getAIMoveSpeed();
      return !this.isSneaking() ? var1 * 1.0F * 2.15F : var1 * 2.1F * 0.5285715F;
   }

   public float method_619() {
      float var1 = this.getAIMoveSpeed();
      return var1 * 13.333333F * 0.16125001F;
   }

   private void method_617(int var1) {
      int var2 = MathHelper.floor_double(this.posX);
      int var3 = MathHelper.floor_double(this.posY - 0.2F - (double)this.yOffset);
      int var4 = MathHelper.floor_double(this.posZ);
      Block var5 = this.worldObj.a_(var2, var3, var4);
      if (var5 != null && var5.getMaterial() != Material.air) {
         for (int var6 = 0; var6 < var1; var6++) {
            this.worldObj
               .spawnParticle(
                  "blockcrack_" + Block.getIdFromBlock(var5) + "_" + this.worldObj.getBlockMetadata(var2, var3, var4),
                  this.posX + ((double)new Random().nextFloat() - 0.5) * (double)this.width,
                  this.boundingBox.minY + 0.1,
                  this.posZ + ((double)new Random().nextFloat() - 0.5) * (double)this.width,
                  -this.motionX * 4.0,
                  1.5,
                  -this.motionZ * 4.0
               );
         }
      }
   }

   private void onUpdate() {
      if (this.worldObj.isRemote
         && (
            !this.worldObj.blockExists((int)this.posX, 0, (int)this.posZ)
               || !this.worldObj.getChunkFromBlockCoords((int)this.posX, (int)this.posZ).isChunkLoaded
         )) {
         if (this.posY > 0.0) {
            this.motionY = -0.1;
         } else {
            this.motionY = 0.0;
         }
      } else {
         this.motionY -= 0.08;
      }

      this.motionY *= 0.98F;
   }

   private void method_607(float var1) {
      this.motionX *= (double)var1;
      this.motionZ *= (double)var1;
   }

   private void method_621() {
      if (this.m_()) {
         float var1 = 0.15F;
         if (this.motionX < (double)(-var1)) {
            this.motionX = (double)(-var1);
         }

         if (this.motionX > (double)var1) {
            this.motionX = (double)var1;
         }

         if (this.motionZ < (double)(-var1)) {
            this.motionZ = (double)(-var1);
         }

         if (this.motionZ > (double)var1) {
            this.motionZ = (double)var1;
         }

         this.fallDistance = 0.0F;
         if (this.motionY < -0.15) {
            this.motionY = -0.15;
         }

         boolean var2 = this.isSneaking();
         if (var2 && this.motionY < 0.0) {
            this.motionY = 0.0;
         }
      }
   }

   private void method_606() {
      if (this.isCollidedHorizontally && this.m_()) {
         this.motionY = 0.2;
      }
   }

   private void method_616() {
      this.prevLimbSwingAmount = this.limbSwingAmount;
      double var1 = this.posX - this.prevPosX;
      double var3 = this.posZ - this.prevPosZ;
      float var5 = MathHelper.sqrt_double(var1 * var1 + var3 * var3) * 4.0F;
      if (var5 > 1.0F) {
         var5 = 1.0F;
      }

      this.limbSwingAmount = this.limbSwingAmount + (var5 - this.limbSwingAmount) * 0.45714286F * 0.875F;
      this.limbSwing = this.limbSwing + this.limbSwingAmount;
   }

   private void method_608(float var1, float var2) {
      double var3 = this.posY;
      this.moveFlying(var1, var2, 0.04F);
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.8F;
      this.motionY *= 0.8F;
      this.motionZ *= 0.8F;
      this.motionY -= 0.02;
      if (this.isCollidedHorizontally && this.isOffsetPositionInLiquid(this.motionX, this.motionY + 0.6F - this.posY + var3, this.motionZ)) {
         this.motionY = 0.3F;
      }
   }

   public void method_609(float var1, float var2) {
      if (this.isInWater() && !this.capabilities.isFlying || this.handleLavaMovement() && !this.capabilities.isFlying) {
         super.moveEntityWithHeading(var1, var2);
      } else {
         float var3 = this.p_();
         this.moveFlying(var1, var2, this.method_618());
         this.method_621();
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.method_606();
         this.onUpdate();
         this.method_607(var3);
         this.method_616();
      }
   }

   public void method_601(float var1, float var2) {
      if (this.handleLavaMovement() && !this.capabilities.isFlying) {
         super.moveEntityWithHeading(var1, var2);
      } else {
         if (this.isInWater() && !this.capabilities.isFlying) {
            if (!(Boolean)StaffBunnyhop.sharking.getValue()) {
               super.moveEntityWithHeading(var1, var2);
               return;
            }

            this.method_615(var1, var2);
         } else {
            float var3 = var1 == 0.0F && var2 == 0.0F ? 0.0F : this.method_602();
            float[] var4 = this.a_(var1, var2);
            boolean var5 = this.onGround && !this.isJumping;
            float var6 = this.p_();
            if (var5) {
               this.method_607(var6);
               double var7 = (Double)StaffBunnyhop.accelerate.getValue();
               if (var3 != 0.0F) {
                  var7 *= (double)(this.method_618() * 1.2989583F * 1.6551725F / var3);
                  this.method_612(var3, (double)var4[0], (double)var4[1], var7);
               }

               if (!this.list.isEmpty()) {
                  float var12 = var3 / this.method_619();

                  for (float[] var11 : (Iterable<float[]>)(Iterable)this.list) {
                     this.motionX = this.motionX + (double)(var11[0] * var12);
                     this.motionZ = this.motionZ + (double)(var11[1] * var12);
                  }
               }
            } else {
               double var7x = (Double)StaffBunnyhop.airAccelerate.getValue();
               this.method_611(var3, (double)var4[0], (double)var4[1], var7x);
               if ((Boolean)StaffBunnyhop.sharking.getValue()
                  && (Double)StaffBunnyhop.sharkingSurfaceTension.getValue() > 0.0
                  && this.isJumping
                  && this.motionY < 0.0) {
                  AxisAlignedBB var9 = this.boundingBox.getOffsetBoundingBox(this.motionX, this.motionY, this.motionZ);
                  boolean var10 = this.worldObj.isAnyLiquid(var9);
                  if (var10) {
                     this.motionY = this.motionY * (Double)StaffBunnyhop.sharkingSurfaceTension.getValue();
                  }
               }
            }

            this.method_621();
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.method_606();
            this.onUpdate();
         }

         this.method_616();
      }
   }

   private void sendHorseJump() {
      this.method_603(this.method_619());
      boolean var1 = this.method_604();
      if (!var1) {
         this.method_620(this.method_619());
      }
   }

   private boolean method_604() {
      if ((Boolean)StaffBunnyhop.trimp.getValue() && this.isSneaking()) {
         double var1 = this.n_();
         float var3 = this.method_619();
         if (var1 > (double)var3) {
            double var4 = var1 / (double)var3 * 0.41666666F * 1.2000000286102301;
            if (var4 > 1.0) {
               var4 = 1.0;
            }

            this.motionY = this.motionY + var4 * var1 * (double)((Float)StaffBunnyhop.trimpMultiplier.getValue()).floatValue();
            if ((Float)StaffBunnyhop.trimpMultiplier.getValue() > 0.0F) {
               float var6 = 1.0F / (Float)StaffBunnyhop.trimpMultiplier.getValue();
               this.motionX *= (double)var6;
               this.motionZ *= (double)var6;
            }

            this.method_617(30);
            return true;
         }
      }

      return false;
   }

   private void method_610(double var1) {
      this.motionX *= var1;
      this.motionY *= var1;
      this.motionZ *= var1;
   }

   private void method_613(float var1, float var2, double var3, double var5, double var7) {
      float var9 = var1 - var2;
      if (var9 > 0.0F) {
         float var10 = (float)(var7 * (double)var1 * 6.071429F * 0.008235293963169974);
         if (var10 > var9) {
            var10 = var9;
         }

         this.motionX += (double)var10 * var3;
         this.motionZ += (double)var10 * var5;
      }
   }

   private void method_615(float var1, float var2) {
      double var3 = this.posY;
      float var5 = var1 == 0.0F && var2 == 0.0F ? 0.0F : this.method_619();
      float[] var6 = this.a_(var1, var2);
      boolean var7 = this.isJumping && this.isOffsetPositionInLiquid(0.0, 1.0, 0.0);
      double var8 = this.n_();
      if (var7 && var8 >= 0.078F) {
         if (var8 > 0.09) {
            this.method_610((Double)StaffBunnyhop.sharkingWaterFriction.getValue());
         }

         if (var8 > 0.098) {
            this.method_611(var5, (double)var6[0], (double)var6[1], (Double)StaffBunnyhop.accelerate.getValue());
         } else {
            this.method_612(0.098F, (double)var6[0], (double)var6[1], (Double)StaffBunnyhop.accelerate.getValue());
         }

         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionY = 0.0;
      } else {
         this.method_608(var1, var2);
      }

      if (this.isCollidedHorizontally && this.isOffsetPositionInLiquid(this.motionX, this.motionY + 0.6F - this.posY + var3, this.motionZ)) {
         this.motionY = 0.3F;
      }

      if (!this.list.isEmpty()) {
         float var10 = var5 / this.method_619();

         for (float[] var12 : (Iterable<float[]>)(Iterable)this.list) {
            this.motionX = this.motionX + (double)(var12[0] * var10);
            this.motionZ = this.motionZ + (double)(var12[1] * var10);
         }
      }
   }

   private void method_612(float var1, double var2, double var4, double var6) {
      double var12 = this.motionX * var2 + this.motionZ * var4;
      double var8 = (double)var1 - var12;
      if (var8 > 0.0) {
         double var10 = var6 * (double)var1 / (double)this.p_() * 1.1212121F * 0.04459459511542773;
         if (var10 > var8) {
            var10 = var8;
         }

         this.motionX += var10 * var2;
         this.motionZ += var10 * var4;
      }
   }

   private void method_611(float var1, double var2, double var4, double var6) {
      float var14 = var1;
      float var15 = (float)((Double)StaffBunnyhop.maxAirAccelPerTick.getValue()).doubleValue();
      if (var1 > var15) {
         var14 = var15;
      }

      double var12 = this.motionX * var2 + this.motionZ * var4;
      double var8 = (double)var14 - var12;
      if (var8 > 0.0) {
         double var10 = var6 * (double)var1 * 0.4054054F * 0.12333333615130851;
         if (var10 > var8) {
            var10 = var8;
         }

         this.motionX += var10 * var2;
         this.motionZ += var10 * var4;
      }
   }

   private void method_622() {
      double var1 = this.n_();
      if (var1 > 0.0) {
         float var8 = 0.0F;
         float var9 = 1.0F;
         float var10 = 0.005F;
         float var11 = this.o_();
         float var7 = var9 * var11;
         double var5 = var1 < (double)var10 ? (double)var10 : var1;
         var8 = (float)((double)var8 + var5 * (double)var7 * 0.0026666667064030964 * 18.75);
         double var3 = var1 - (double)var8;
         if (var3 < 0.0) {
            var3 = 0.0;
         }

         if (var3 != var1) {
            var3 /= var1;
            this.motionX *= var3;
            this.motionZ *= var3;
         }
      }
   }

   private void method_603(float var1) {
      float var2 = (Float)StaffBunnyhop.softCap.getValue();
      float var3 = (Float)StaffBunnyhop.softCapDegen.getValue();
      if ((Boolean)StaffBunnyhop.uncappedBunnyHop.getValue()) {
         var2 = 1.0F;
         var3 = 1.0F;
      }

      float var4 = (float)this.n_();
      float var5 = var1 * var2;
      if (var4 > var5) {
         if (var3 != 1.0F) {
            float var6 = (var4 - var5) * var3 + var5;
            float var7 = var6 / var4;
            this.motionX *= (double)var7;
            this.motionZ *= (double)var7;
         }

         this.method_617(10);
      }
   }

   private void method_620(float var1) {
      if (!(Boolean)StaffBunnyhop.uncappedBunnyHop.getValue()) {
         float var2 = (Float)StaffBunnyhop.hardCap.getValue();
         float var3 = (float)this.n_();
         float var4 = var1 * var2;
         if (var3 > var4 && var4 != 0.0F) {
            float var5 = var4 / var3;
            this.motionX *= (double)var5;
            this.motionZ *= (double)var5;
            this.method_617(30);
         }
      }
   }

   private void method_605() {
      this.hasSetHealth = false;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      return false;
   }

   @Override
   public void heal(float par1) {
   }

   @Override
   public void mountEntity(Entity entityIn) {
      super.mountEntity(entityIn);
      if (entityIn instanceof EntityMinecart) {
         this.mc.getSoundHandler().playSound(new MovingSoundMinecartRiding(this, (EntityMinecart)entityIn));
      }
   }

   @Override
   public void x_() {
      if (this.worldObj.blockExists(MathHelper.floor_double(this.posX), 0, MathHelper.floor_double(this.posZ))) {
         super.x_();
         if (this.isRiding()) {
            this.sendQueue.addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(this.rotationYaw, this.rotationPitch, this.onGround));
            this.sendQueue.addToSendQueue(new C0CPacketInput(this.moveStrafing, this.moveForward, this.movementInput.jump, this.movementInput.sneak));
         } else {
            this.sendMotionUpdates();
         }
      }
   }

   public void sendMotionUpdates() {
      boolean var1 = this.isSprinting();
      if (var1 != this.wasSneaking) {
         if (var1) {
            this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, 4));
         } else {
            this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, 5));
         }

         this.wasSneaking = var1;
      }

      boolean var2 = this.isSneaking();
      if (var2 != this.wasOnGround) {
         if (var2) {
            this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, 1));
         } else {
            this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, 2));
         }

         this.wasOnGround = var2;
      }

      double var3 = this.posX - this.oldPosX;
      double var5 = this.boundingBox.minY - this.oldMinY;
      double var7 = this.posZ - this.oldPosY;
      double var9 = (double)(this.rotationYaw - this.oldRotationPitch);
      double var11 = (double)(this.rotationPitch - this.oldRotationYaw);
      boolean var13 = var3 * var3 + var5 * var5 + var7 * var7 > 9.0E-4 || this.ticksSinceMovePacket >= 20;
      boolean var14 = var9 != 0.0 || var11 != 0.0;
      if (this.ridingEntity != null) {
         this.sendQueue
            .addToSendQueue(
               new C03PacketPlayer.C06PacketPlayerPosLook(this.motionX, -999.0, -999.0, this.motionZ, this.rotationYaw, this.rotationPitch, this.onGround)
            );
         var13 = false;
      } else if (var13 && var14) {
         this.sendQueue
            .addToSendQueue(
               new C03PacketPlayer.C06PacketPlayerPosLook(
                  this.posX, this.boundingBox.minY, this.posY, this.posZ, this.rotationYaw, this.rotationPitch, this.onGround
               )
            );
      } else if (var13) {
         this.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(this.posX, this.boundingBox.minY, this.posY, this.posZ, this.onGround));
      } else if (var14) {
         this.sendQueue.addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(this.rotationYaw, this.rotationPitch, this.onGround));
      } else {
         this.sendQueue.addToSendQueue(new C03PacketPlayer(this.onGround));
      }

      this.ticksSinceMovePacket++;
      this.wasSprinting = this.onGround;
      if (var13) {
         this.oldPosX = this.posX;
         this.oldMinY = this.boundingBox.minY;
         this.oldPosZ = this.posY;
         this.oldPosY = this.posZ;
         this.ticksSinceMovePacket = 0;
      }

      if (var14) {
         this.oldRotationPitch = this.rotationYaw;
         this.oldRotationYaw = this.rotationPitch;
      }
   }

   @Override
   public EntityItem dropOneItem(boolean par1) {
      int var2 = par1 ? 3 : 4;
      this.sendQueue.addToSendQueue(new C07PacketPlayerDigging(var2, 0, 0, 0, 0));
      return null;
   }

   @Override
   public void joinEntityItemWithWorld(EntityItem par1) {
   }

   public void sendChatMessage(String par1) {
      if (!Jumpscare.handleChat(par1)) {
         if (par1.equals("/cb debug")) {
            ClientRef.cb.getGlobalSettings().isDebug = !ClientRef.cb.getGlobalSettings().isDebug;
            ChatComponentText var2 = new ChatComponentText(
               EnumChatFormatting.RED + "[C" + EnumChatFormatting.WHITE + "B" + EnumChatFormatting.RED + "] " + EnumChatFormatting.RESET
            );
            ChatComponentText var3 = new ChatComponentText(EnumChatFormatting.GRAY + "Debug: " + ClientRef.cb.getGlobalSettings().isDebug);
            var2.appendSibling(var3);
            Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var2);
         } else if (par1.equals("/cb credits")) {
            ClientCredits.sendCredits();
         } else if (par1.toLowerCase().equals("/namespoof") || par1.toLowerCase().startsWith("/namespoof ")
               || par1.toLowerCase().equals("/ns") || par1.toLowerCase().startsWith("/ns ")) {
            // /ns is a local alias. Neither form is sent to the server.
            this.handleNameSpoofCommand(par1);
         } else if (par1.toLowerCase().equals("/pingspoof") || par1.toLowerCase().startsWith("/pingspoof ")) {
            this.handlePingSpoofCommand(par1);
         } else {
            this.sendQueue.addToSendQueue(new C01PacketChatMessage(par1));
         }
      }
   }

   private void replyChat(String text) {
      ChatComponentText comp = new ChatComponentText(EnumChatFormatting.YELLOW + "[CB] " + EnumChatFormatting.RESET + text);
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(comp);
   }

   private void handleNameSpoofCommand(String par1) {
      String[] parts = par1.split(" ");
      String sub = parts.length >= 2 ? parts[1] : "";
      String usage = "/ns <player> <name> | /ns reset <player> | /ns resetall | /ns list";
      if (parts.length < 2 || sub.equalsIgnoreCase("help") || sub.equalsIgnoreCase("usage")) {
         replyChat(usage);
      } else if (sub.equalsIgnoreCase("list")) {
         if (NameSpoofModule.SPOOFS.isEmpty()) {
            replyChat("No name spoofs set.");
         } else {
            StringBuilder sb = new StringBuilder();
            for (java.util.Map.Entry<String, String> e : NameSpoofModule.SPOOFS.entrySet()) {
               if (sb.length() > 0) sb.append(", ");
               sb.append(e.getKey()).append(" -> ").append(e.getValue().replace('\u00a7', '&'));
            }
            replyChat("Spoofs: " + sb);
         }
      } else if (sub.equalsIgnoreCase("clear") || sub.equalsIgnoreCase("resetall")) {
         NameSpoofModule.clearAll();
         replyChat("All name spoofs reset.");
      } else if (sub.equalsIgnoreCase("reset")) {
         if (parts.length >= 3 && parts[2].equalsIgnoreCase("all")) {
            NameSpoofModule.clearAll();
            replyChat("All name spoofs reset.");
         } else if (parts.length >= 3) {
            NameSpoofModule.clearSpoof(parts[2]);
            replyChat("Name spoof reset for " + parts[2]);
         } else {
            replyChat("Usage: /ns reset <player> | /ns resetall");
         }
      } else if (parts.length >= 3) {
         if (!NameSpoofModule.isValidPlayerName(parts[1])) {
            replyChat("That doesn't look like a player name (letters, numbers and _ only, max 16).");
         } else if (parts[2].length() > 48) {
            replyChat("The new name must be 1-48 characters.");
         } else {
            NameSpoofModule.setSpoof(parts[1], parts[2]);
            replyChat("Spoofed " + parts[1] + " as " + parts[2]);
         }
      } else {
         replyChat(usage);
      }
   }

   private void handlePingSpoofCommand(String par1) {
      String[] parts = par1.split(" ");
      String sub = parts.length >= 2 ? parts[1] : "";
      if (parts.length < 2 || sub.equalsIgnoreCase("help") || sub.equalsIgnoreCase("usage")) {
         replyChat("/pingspoof <player> <ping|min-max> | /pingspoof reset <player> | /pingspoof reset all");
      } else if (sub.equalsIgnoreCase("reset")) {
         if (parts.length >= 3 && parts[2].equalsIgnoreCase("all")) {
            PingSpoofModule.clearAll();
            replyChat("All ping spoofs cleared.");
         } else if (parts.length >= 3) {
            PingSpoofModule.clearPing(parts[2]);
            replyChat(parts[2] + " is back to their real ping.");
         } else {
            replyChat("Usage: /pingspoof reset <player> | /pingspoof reset all");
         }
      } else if (parts.length >= 3) {
         if (!NameSpoofModule.isValidPlayerName(parts[1])) {
            replyChat("That doesn't look like a player name.");
            return;
         }
         try {
            String[] range = parts[2].split("-");
            int min = Integer.parseInt(range[0]);
            int max = range.length > 1 ? Integer.parseInt(range[1]) : min;
            PingSpoofModule.setPing(parts[1], min, max);
            replyChat(parts[1] + " ping spoofed to " + (min == max ? String.valueOf(min) : min + "-" + max));
         } catch (Exception ex) {
            replyChat("Bad ping value: " + parts[2] + " (e.g. 10 or 10-13)");
         }
      } else {
         replyChat("Usage: /pingspoof <player> <ping|min-max> | /pingspoof reset <player> | /pingspoof reset all");
      }
   }


   @Override
   public void swingItem() {
      super.swingItem();
      this.sendQueue.addToSendQueue(new C0APacketAnimation(this, 1));
   }

   @Override
   public void respawnPlayer() {
      this.sendQueue.addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.PERFORM_RESPAWN));
   }

   @Override
   public void damageEntity(DamageSource par1, float par2) {
      if (!this.isEntityInvulnerable()) {
         this.setHealth(this.getHealth() - par2);
      }
   }

   @Override
   public void closeScreen() {
      this.sendQueue.addToSendQueue(new C0DPacketCloseWindow(this.openContainer.windowId));
      this.closeScreenNoPacket();
   }

   public void closeScreenNoPacket() {
      this.inventory.setItemStack((ItemStack)null);
      super.closeScreen();
   }

   @Override
   public void setPlayerSPHealth(float par1) {
      if (this.wasSneaking_2) {
         super.setPlayerSPHealth(par1);
      } else {
         this.setHealth(par1);
         this.wasSneaking_2 = true;
      }
   }

   @Override
   public void addStat(StatBase par1, int par2) {
      if (par1 != null && par1.isIndependent) {
         super.addStat(par1, par2);
      }
   }

   @Override
   public void sendPlayerAbilities() {
      this.sendQueue.addToSendQueue(new C13PacketPlayerAbilities(this.capabilities));
   }

   @Override
   public void q_() {
      this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, 6, (int)(this.getHorseJumpPower() * 100.0F)));
   }

   public void sendHorseInteraction() {
      this.sendQueue.addToSendQueue(new C0BPacketEntityAction(this, 7));
   }

   public void setClientBrand(String brand) {
      this.clientBrand = brand;
   }

   public String getClientBrand() {
      return this.clientBrand;
   }

   public StatFileWriter getStatFileWriter() {
      return this.field_146108_bO;
   }
}
