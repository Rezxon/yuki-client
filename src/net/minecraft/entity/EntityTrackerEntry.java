package net.minecraft.entity;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.attributes.ServersideAttributeMap;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.network.play.server.S0EPacketSpawnObject;
import net.minecraft.network.play.server.S0FPacketSpawnMob;
import net.minecraft.network.play.server.S10PacketSpawnPainting;
import net.minecraft.network.play.server.S11PacketSpawnExperienceOrb;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S20PacketEntityProperties;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.storage.MapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityTrackerEntry {
   private static final Logger logger = LogManager.getLogger();
   public Entity trackedEntity;
   public int trackingDistanceThreshold;
   public int updateFrequency;
   public int encodedPosX;
   public int encodedPosY;
   public int encodedPosZ;
   public int encodedRotationYaw;
   public int encodedRotationPitch;
   public int lastHeadMotion;
   public double lastTrackedEntityMotionX;
   public double lastTrackedEntityMotionY;
   public double motionZ;
   public int updateCounter;
   private double lastTrackedEntityPosX;
   private double lastTrackedEntityPosY;
   private double lastTrackedEntityPosZ;
   private boolean firstUpdateDone;
   private boolean sendVelocityUpdates;
   private int ticksSinceLastForcedTeleport;
   private Entity field_85178_v;
   private boolean ridingEntity;
   public boolean playerEntitiesUpdated;
   public Set trackingPlayers = new HashSet();

   public EntityTrackerEntry(Entity par1, int par2, int par3, boolean par4) {
      this.trackedEntity = par1;
      this.trackingDistanceThreshold = par2;
      this.updateFrequency = par3;
      this.sendVelocityUpdates = par4;
      this.encodedPosX = MathHelper.floor_double(par1.posX * (double)32);
      this.encodedPosY = MathHelper.floor_double(par1.posY * (double)32);
      this.encodedPosZ = MathHelper.floor_double(par1.posZ * (double)32);
      this.encodedRotationYaw = MathHelper.floor_float(par1.rotationYaw * (float)256 / (float)360);
      this.encodedRotationPitch = MathHelper.floor_float(par1.rotationPitch * (float)256 / (float)360);
      this.lastHeadMotion = MathHelper.floor_float(par1.getRotationYawHead() * (float)256 / (float)360);
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      return p_equals_1_ instanceof EntityTrackerEntry
         ? ((EntityTrackerEntry)p_equals_1_).trackedEntity.getEntityId() == this.trackedEntity.getEntityId()
         : false;
   }

   @Override
   public int hashCode() {
      return this.trackedEntity.getEntityId();
   }

   public void updatePlayerList(List var1) {
      this.playerEntitiesUpdated = false;
      if (!this.firstUpdateDone
         || this.trackedEntity.getDistanceSq(this.lastTrackedEntityPosX, this.lastTrackedEntityPosY, this.lastTrackedEntityPosZ) > (double)16) {
         this.lastTrackedEntityPosX = this.trackedEntity.posX;
         this.lastTrackedEntityPosY = this.trackedEntity.posY;
         this.lastTrackedEntityPosZ = this.trackedEntity.posZ;
         this.firstUpdateDone = true;
         this.playerEntitiesUpdated = true;
         this.updatePlayerEntities(var1);
      }

      if (this.field_85178_v != this.trackedEntity.ridingEntity || this.trackedEntity.ridingEntity != null && this.updateCounter % 60 == 0) {
         this.field_85178_v = this.trackedEntity.ridingEntity;
         this.func_151259_a(new S1BPacketEntityAttach(0, this.trackedEntity, this.trackedEntity.ridingEntity));
      }

      if (this.trackedEntity instanceof EntityItemFrame && this.updateCounter % 10 == 0) {
         EntityItemFrame var25 = (EntityItemFrame)this.trackedEntity;
         ItemStack var27 = var25.getDisplayedItem();
         if (var27 != null && var27.getItem() instanceof ItemMap) {
            MapData var29 = Items.filled_map.getMapData(var27, this.trackedEntity.worldObj);

            for (EntityPlayer var31 : (Iterable<EntityPlayer>)(Iterable)var1) {
               EntityPlayerMP var32 = (EntityPlayerMP)var31;
               var29.updateVisiblePlayers(var32, var27);
               Packet var33 = Items.filled_map.createMapDataPacket(var27, this.trackedEntity.worldObj, var32);
               if (var33 != null) {
                  var32.playerNetServerHandler.sendPacket(var33);
               }
            }
         }

         this.sendMetadataToAllAssociatedPlayers();
      } else if (this.updateCounter % this.updateFrequency == 0 || this.trackedEntity.isAirBorne || this.trackedEntity.getDataWatcher().hasObjectChanged()) {
         if (this.trackedEntity.ridingEntity == null) {
            this.ticksSinceLastForcedTeleport++;
            int var23 = this.trackedEntity.myEntitySize.multiplyBy32AndRound(this.trackedEntity.posX);
            int var26 = MathHelper.floor_double(this.trackedEntity.posY * (double)32);
            int var28 = this.trackedEntity.myEntitySize.multiplyBy32AndRound(this.trackedEntity.posZ);
            int var5 = MathHelper.floor_float(this.trackedEntity.rotationYaw * (float)256 / (float)360);
            int var6 = MathHelper.floor_float(this.trackedEntity.rotationPitch * (float)256 / (float)360);
            int var7 = var23 - this.encodedPosX;
            int var8 = var26 - this.encodedPosY;
            int var9 = var28 - this.encodedPosZ;
            Object var10 = null;
            boolean var11 = Math.abs(var7) >= 4 || Math.abs(var8) >= 4 || Math.abs(var9) >= 4 || this.updateCounter % 60 == 0;
            boolean var12 = Math.abs(var5 - this.encodedRotationYaw) >= 4 || Math.abs(var6 - this.encodedRotationPitch) >= 4;
            if (this.updateCounter > 0 || this.trackedEntity instanceof EntityArrow) {
               if (var7 < -128
                  || var7 >= 128
                  || var8 < -128
                  || var8 >= 128
                  || var9 < -128
                  || var9 >= 128
                  || this.ticksSinceLastForcedTeleport > 400
                  || this.ridingEntity) {
                  this.ticksSinceLastForcedTeleport = 0;
                  var10 = new S18PacketEntityTeleport(this.trackedEntity.getEntityId(), var23, var26, var28, (byte)var5, (byte)var6);
               } else if (var11 && var12) {
                  var10 = new S14PacketEntity.S17PacketEntityLookMove(
                     this.trackedEntity.getEntityId(), (byte)var7, (byte)var8, (byte)var9, (byte)var5, (byte)var6
                  );
               } else if (var11) {
                  var10 = new S14PacketEntity.S15PacketEntityRelMove(this.trackedEntity.getEntityId(), (byte)var7, (byte)var8, (byte)var9);
               } else if (var12) {
                  var10 = new S14PacketEntity.S16PacketEntityLook(this.trackedEntity.getEntityId(), (byte)var5, (byte)var6);
               }
            }

            if (this.sendVelocityUpdates) {
               double var13 = this.trackedEntity.motionX - this.lastTrackedEntityMotionX;
               double var15 = this.trackedEntity.motionY - this.lastTrackedEntityMotionY;
               double var17 = this.trackedEntity.motionZ - this.motionZ;
               double var19 = 0.6451613F * 0.031000000923872024;
               double var21 = var13 * var13 + var15 * var15 + var17 * var17;
               if (var21 > var19 * var19
                  || var21 > 0.0 && this.trackedEntity.motionX == 0.0 && this.trackedEntity.motionY == 0.0 && this.trackedEntity.motionZ == 0.0) {
                  this.lastTrackedEntityMotionX = this.trackedEntity.motionX;
                  this.lastTrackedEntityMotionY = this.trackedEntity.motionY;
                  this.motionZ = this.trackedEntity.motionZ;
                  this.func_151259_a(
                     new S12PacketEntityVelocity(this.trackedEntity.getEntityId(), this.lastTrackedEntityMotionX, this.lastTrackedEntityMotionY, this.motionZ)
                  );
               }
            }

            if (var10 != null) {
               this.func_151259_a((Packet)var10);
            }

            this.sendMetadataToAllAssociatedPlayers();
            if (var11) {
               this.encodedPosX = var23;
               this.encodedPosY = var26;
               this.encodedPosZ = var28;
            }

            if (var12) {
               this.encodedRotationYaw = var5;
               this.encodedRotationPitch = var6;
            }

            this.ridingEntity = false;
         } else {
            int var2 = MathHelper.floor_float(this.trackedEntity.rotationYaw * (float)256 / (float)360);
            int var3 = MathHelper.floor_float(this.trackedEntity.rotationPitch * (float)256 / (float)360);
            boolean var4 = Math.abs(var2 - this.encodedRotationYaw) >= 4 || Math.abs(var3 - this.encodedRotationPitch) >= 4;
            if (var4) {
               this.func_151259_a(new S14PacketEntity.S16PacketEntityLook(this.trackedEntity.getEntityId(), (byte)var2, (byte)var3));
               this.encodedRotationYaw = var2;
               this.encodedRotationPitch = var3;
            }

            this.encodedPosX = this.trackedEntity.myEntitySize.multiplyBy32AndRound(this.trackedEntity.posX);
            this.encodedPosY = MathHelper.floor_double(this.trackedEntity.posY * (double)32);
            this.encodedPosZ = this.trackedEntity.myEntitySize.multiplyBy32AndRound(this.trackedEntity.posZ);
            this.sendMetadataToAllAssociatedPlayers();
            this.ridingEntity = true;
         }

         int var24 = MathHelper.floor_float(this.trackedEntity.getRotationYawHead() * (float)256 / (float)360);
         if (Math.abs(var24 - this.lastHeadMotion) >= 4) {
            this.func_151259_a(new S19PacketEntityHeadLook(this.trackedEntity, (byte)var24));
            this.lastHeadMotion = var24;
         }

         this.trackedEntity.isAirBorne = false;
      }

      this.updateCounter++;
      if (this.trackedEntity.velocityChanged) {
         this.func_151261_b(new S12PacketEntityVelocity(this.trackedEntity));
         this.trackedEntity.velocityChanged = false;
      }
   }

   private void sendMetadataToAllAssociatedPlayers() {
      DataWatcher var1 = this.trackedEntity.getDataWatcher();
      if (var1.hasObjectChanged()) {
         this.func_151261_b(new S1CPacketEntityMetadata(this.trackedEntity.getEntityId(), var1, false));
      }

      if (this.trackedEntity instanceof EntityLivingBase) {
         ServersideAttributeMap var2 = (ServersideAttributeMap)((EntityLivingBase)this.trackedEntity).getAttributeMap();
         Set var3 = var2.getAttributeInstanceSet();
         if (!var3.isEmpty()) {
            this.func_151261_b(new S20PacketEntityProperties(this.trackedEntity.getEntityId(), var3));
         }

         var3.clear();
      }
   }

   public void func_151259_a(Packet par1) {
      for (EntityPlayerMP var3 : (Iterable<EntityPlayerMP>)(Iterable)this.trackingPlayers) {
         var3.playerNetServerHandler.sendPacket(par1);
      }
   }

   public void func_151261_b(Packet par1) {
      this.func_151259_a(par1);
      if (this.trackedEntity instanceof EntityPlayerMP) {
         ((EntityPlayerMP)this.trackedEntity).playerNetServerHandler.sendPacket(par1);
      }
   }

   public void sendDestroyEntityPacketToTrackedPlayers() {
      for (EntityPlayerMP var2 : (Iterable<EntityPlayerMP>)(Iterable)this.trackingPlayers) {
         var2.func_152339_d(this.trackedEntity);
      }
   }

   public void removeFromTrackedPlayers(EntityPlayerMP var1) {
      if (this.trackingPlayers.contains(var1)) {
         var1.func_152339_d(this.trackedEntity);
         this.trackingPlayers.remove(var1);
      }
   }

   public void updatePlayerEntity(EntityPlayerMP var1) {
      if (var1 != this.trackedEntity) {
         double var2 = var1.posX - (double)(this.encodedPosX / 32);
         double var4 = var1.posZ - (double)(this.encodedPosZ / 32);
         if (var2 >= (double)(-this.trackingDistanceThreshold)
            && var2 <= (double)this.trackingDistanceThreshold
            && var4 >= (double)(-this.trackingDistanceThreshold)
            && var4 <= (double)this.trackingDistanceThreshold) {
            if (!this.trackingPlayers.contains(var1) && (this.isPlayerWatchingThisChunk(var1) || this.trackedEntity.forceSpawn)) {
               this.trackingPlayers.add(var1);
               Packet var6 = this.func_151260_c();
               var1.playerNetServerHandler.sendPacket(var6);
               if (!this.trackedEntity.getDataWatcher().getIsBlank()) {
                  var1.playerNetServerHandler
                     .sendPacket(new S1CPacketEntityMetadata(this.trackedEntity.getEntityId(), this.trackedEntity.getDataWatcher(), true));
               }

               if (this.trackedEntity instanceof EntityLivingBase) {
                  ServersideAttributeMap var7 = (ServersideAttributeMap)((EntityLivingBase)this.trackedEntity).getAttributeMap();
                  Collection var8 = var7.getWatchedAttributes();
                  if (!var8.isEmpty()) {
                     var1.playerNetServerHandler.sendPacket(new S20PacketEntityProperties(this.trackedEntity.getEntityId(), var8));
                  }
               }

               this.lastTrackedEntityMotionX = this.trackedEntity.motionX;
               this.lastTrackedEntityMotionY = this.trackedEntity.motionY;
               this.motionZ = this.trackedEntity.motionZ;
               if (this.sendVelocityUpdates && !(var6 instanceof S0FPacketSpawnMob)) {
                  var1.playerNetServerHandler
                     .sendPacket(
                        new S12PacketEntityVelocity(
                           this.trackedEntity.getEntityId(), this.trackedEntity.motionX, this.trackedEntity.motionY, this.trackedEntity.motionZ
                        )
                     );
               }

               if (this.trackedEntity.ridingEntity != null) {
                  var1.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, this.trackedEntity, this.trackedEntity.ridingEntity));
               }

               if (this.trackedEntity instanceof EntityLiving && ((EntityLiving)this.trackedEntity).getLeashedToEntity() != null) {
                  var1.playerNetServerHandler
                     .sendPacket(new S1BPacketEntityAttach(1, this.trackedEntity, ((EntityLiving)this.trackedEntity).getLeashedToEntity()));
               }

               if (this.trackedEntity instanceof EntityLivingBase) {
                  for (int var10 = 0; var10 < 5; var10++) {
                     ItemStack var13 = ((EntityLivingBase)this.trackedEntity).getEquipmentInSlot(var10);
                     if (var13 != null) {
                        var1.playerNetServerHandler.sendPacket(new S04PacketEntityEquipment(this.trackedEntity.getEntityId(), var10, var13));
                     }
                  }
               }

               if (this.trackedEntity instanceof EntityPlayer) {
                  EntityPlayer var11 = (EntityPlayer)this.trackedEntity;
                  if (var11.isPlayerSleeping()) {
                     var1.playerNetServerHandler
                        .sendPacket(
                           new S0APacketUseBed(
                              var11,
                              MathHelper.floor_double(this.trackedEntity.posX),
                              MathHelper.floor_double(this.trackedEntity.posY),
                              MathHelper.floor_double(this.trackedEntity.posZ)
                           )
                        );
                  }
               }

               if (this.trackedEntity instanceof EntityLivingBase) {
                  EntityLivingBase var12 = (EntityLivingBase)this.trackedEntity;

                  for (PotionEffect var9 : var12.getActivePotionEffects()) {
                     var1.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.trackedEntity.getEntityId(), var9));
                  }
               }
            }
         } else if (this.trackingPlayers.contains(var1)) {
            this.trackingPlayers.remove(var1);
            var1.func_152339_d(this.trackedEntity);
         }
      }
   }

   private boolean isPlayerWatchingThisChunk(EntityPlayerMP par1) {
      return par1.getServerForPlayer().getPlayerManager().isPlayerWatchingChunk(par1, this.trackedEntity.chunkCoordX, this.trackedEntity.chunkCoordZ);
   }

   public void updatePlayerEntities(List var1) {
      for (int var2 = 0; var2 < var1.size(); var2++) {
         this.updatePlayerEntity((EntityPlayerMP)var1.get(var2));
      }
   }

   private Packet func_151260_c() {
      if (this.trackedEntity.isDead) {
         logger.warn("Fetching addPacket for removed entity");
      }

      if (this.trackedEntity instanceof EntityItem) {
         return new S0EPacketSpawnObject(this.trackedEntity, 2, 1);
      } else if (this.trackedEntity instanceof EntityPlayerMP) {
         return new S0CPacketSpawnPlayer((EntityPlayer)this.trackedEntity);
      } else if (this.trackedEntity instanceof EntityMinecart) {
         EntityMinecart var9 = (EntityMinecart)this.trackedEntity;
         return new S0EPacketSpawnObject(this.trackedEntity, 10, var9.getMinecartType());
      } else if (this.trackedEntity instanceof EntityBoat) {
         return new S0EPacketSpawnObject(this.trackedEntity, 1);
      } else if (this.trackedEntity instanceof IAnimals || this.trackedEntity instanceof EntityDragon) {
         this.lastHeadMotion = MathHelper.floor_float(this.trackedEntity.getRotationYawHead() * (float)256 / (float)360);
         return new S0FPacketSpawnMob((EntityLivingBase)this.trackedEntity);
      } else if (this.trackedEntity instanceof EntityFishHook) {
         EntityPlayer var8 = ((EntityFishHook)this.trackedEntity).angler;
         return new S0EPacketSpawnObject(this.trackedEntity, 90, var8 != null ? var8.getEntityId() : this.trackedEntity.getEntityId());
      } else if (this.trackedEntity instanceof EntityArrow) {
         Entity var7 = ((EntityArrow)this.trackedEntity).shootingEntity;
         return new S0EPacketSpawnObject(this.trackedEntity, 60, var7 != null ? var7.getEntityId() : this.trackedEntity.getEntityId());
      } else if (this.trackedEntity instanceof EntitySnowball) {
         return new S0EPacketSpawnObject(this.trackedEntity, 61);
      } else if (this.trackedEntity instanceof EntityPotion) {
         return new S0EPacketSpawnObject(this.trackedEntity, 73, ((EntityPotion)this.trackedEntity).getPotionDamage());
      } else if (this.trackedEntity instanceof EntityExpBottle) {
         return new S0EPacketSpawnObject(this.trackedEntity, 75);
      } else if (this.trackedEntity instanceof EntityEnderPearl) {
         return new S0EPacketSpawnObject(this.trackedEntity, 65);
      } else if (this.trackedEntity instanceof EntityEnderEye) {
         return new S0EPacketSpawnObject(this.trackedEntity, 72);
      } else if (this.trackedEntity instanceof EntityFireworkRocket) {
         return new S0EPacketSpawnObject(this.trackedEntity, 76);
      } else if (this.trackedEntity instanceof EntityFireball) {
         EntityFireball var12 = (EntityFireball)this.trackedEntity;
         S0EPacketSpawnObject var5 = null;
         byte var3 = 63;
         if (this.trackedEntity instanceof EntitySmallFireball) {
            var3 = 64;
         } else if (this.trackedEntity instanceof EntityWitherSkull) {
            var3 = 66;
         }

         if (var12.shootingEntity != null) {
            var5 = new S0EPacketSpawnObject(this.trackedEntity, var3, ((EntityFireball)this.trackedEntity).shootingEntity.getEntityId());
         } else {
            var5 = new S0EPacketSpawnObject(this.trackedEntity, var3, 0);
         }

         var5.func_149003_d((int)(var12.accelerationX * (double)8000));
         var5.func_149000_e((int)(var12.accelerationY * (double)8000));
         var5.func_149007_f((int)(var12.accelerationZ * (double)8000));
         return var5;
      } else if (this.trackedEntity instanceof EntityEgg) {
         return new S0EPacketSpawnObject(this.trackedEntity, 62);
      } else if (this.trackedEntity instanceof EntityTNTPrimed) {
         return new S0EPacketSpawnObject(this.trackedEntity, 50);
      } else if (this.trackedEntity instanceof EntityEnderCrystal) {
         return new S0EPacketSpawnObject(this.trackedEntity, 51);
      } else if (this.trackedEntity instanceof EntityFallingBlock) {
         EntityFallingBlock var11 = (EntityFallingBlock)this.trackedEntity;
         return new S0EPacketSpawnObject(this.trackedEntity, 70, Block.getIdFromBlock(var11.getBlock()) | var11.metadata << 16);
      } else if (this.trackedEntity instanceof EntityPainting) {
         return new S10PacketSpawnPainting((EntityPainting)this.trackedEntity);
      } else if (this.trackedEntity instanceof EntityItemFrame) {
         EntityItemFrame var10 = (EntityItemFrame)this.trackedEntity;
         S0EPacketSpawnObject var4 = new S0EPacketSpawnObject(this.trackedEntity, 71, var10.hangingDirection);
         var4.func_148996_a(MathHelper.floor_float((float)(var10.field_146063_b * 32)));
         var4.func_148995_b(MathHelper.floor_float((float)(var10.field_146064_c * 32)));
         var4.func_149005_c(MathHelper.floor_float((float)(var10.field_146062_d * 32)));
         return var4;
      } else if (this.trackedEntity instanceof EntityLeashKnot) {
         EntityLeashKnot var2 = (EntityLeashKnot)this.trackedEntity;
         S0EPacketSpawnObject var1 = new S0EPacketSpawnObject(this.trackedEntity, 77);
         var1.func_148996_a(MathHelper.floor_float((float)(var2.field_146063_b * 32)));
         var1.func_148995_b(MathHelper.floor_float((float)(var2.field_146064_c * 32)));
         var1.func_149005_c(MathHelper.floor_float((float)(var2.field_146062_d * 32)));
         return var1;
      } else if (this.trackedEntity instanceof EntityXPOrb) {
         return new S11PacketSpawnExperienceOrb((EntityXPOrb)this.trackedEntity);
      } else {
         throw new IllegalArgumentException("Don't know how to add " + this.trackedEntity.getClass() + "!");
      }
   }

   public void removeTrackedPlayerSymmetric(EntityPlayerMP var1) {
      if (this.trackingPlayers.contains(var1)) {
         this.trackingPlayers.remove(var1);
         var1.func_152339_d(this.trackedEntity);
      }
   }
}
