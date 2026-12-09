package net.minecraft.village;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class Village {
   private World worldObj;
   private final List villageDoorInfoList = new ArrayList();
   private final ChunkCoordinates centerHelper = new ChunkCoordinates(0, 0, 0);
   private final ChunkCoordinates center = new ChunkCoordinates(0, 0, 0);
   private int villageRadius;
   private int lastAddDoorTimestamp;
   private int tickCounter;
   private int numVillagers;
   private int noBreedTicks;
   private TreeMap playerReputation = new TreeMap();
   private List villageAgressors = new ArrayList();
   private int numIronGolems;

   public Village() {
   }

   public Village(World par1) {
      this.worldObj = par1;
   }

   public void func_82691_a(World par1) {
      this.worldObj = par1;
   }

   public void tick(int par1) {
      this.tickCounter = par1;
      this.removeDeadAndOutOfRangeDoors();
      this.removeDeadAndOldAgressors();
      if (par1 % 20 == 0) {
         this.updateNumVillagers();
      }

      if (par1 % 30 == 0) {
         this.updateNumIronGolems();
      }

      int var2 = this.numVillagers / 10;
      if (this.numIronGolems < var2 && this.villageDoorInfoList.size() > 20 && this.worldObj.rand.nextInt(7000) == 0) {
         Vec3 var3 = this.tryGetIronGolemSpawningLocation(
            MathHelper.floor_float((float)this.center.posX),
            MathHelper.floor_float((float)this.center.posY),
            MathHelper.floor_float((float)this.center.posZ),
            2,
            4,
            2
         );
         if (var3 != null) {
            EntityIronGolem var4 = new EntityIronGolem(this.worldObj);
            var4.setPosition(var3.xCoord, var3.yCoord, var3.zCoord);
            this.worldObj.spawnEntityInWorld(var4);
            this.numIronGolems++;
         }
      }
   }

   private Vec3 tryGetIronGolemSpawningLocation(int par1, int par2, int par3, int par4, int par5, int par6) {
      for (int var7 = 0; var7 < 10; var7++) {
         int var8 = par1 + this.worldObj.rand.nextInt(16) - 8;
         int var9 = par2 + this.worldObj.rand.nextInt(6) - 3;
         int var10 = par3 + this.worldObj.rand.nextInt(16) - 8;
         if (this.isInRange(var8, var9, var10) && this.isValidIronGolemSpawningLocation(var8, var9, var10, par4, par5, par6)) {
            return Vec3.createVectorHelper((double)var8, (double)var9, (double)var10);
         }
      }

      return null;
   }

   private boolean isValidIronGolemSpawningLocation(int par1, int par2, int par3, int par4, int par5, int par6) {
      if (!World.doesBlockHaveSolidTopSurface(this.worldObj, par1, par2 - 1, par3)) {
         return false;
      } else {
         int var7 = par1 - par4 / 2;
         int var8 = par3 - par6 / 2;

         for (int var9 = var7; var9 < var7 + par4; var9++) {
            for (int var10 = par2; var10 < par2 + par5; var10++) {
               for (int var11 = var8; var11 < var8 + par6; var11++) {
                  if (this.worldObj.a_(var9, var10, var11).isNormalCube()) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   private void updateNumIronGolems() {
      List var1 = this.worldObj
         .getEntitiesWithinAABB(
            EntityIronGolem.class,
            AxisAlignedBB.getBoundingBox(
               (double)(this.center.posX - this.villageRadius),
               (double)(this.center.posY - 4),
               (double)(this.center.posZ - this.villageRadius),
               (double)(this.center.posX + this.villageRadius),
               (double)(this.center.posY + 4),
               (double)(this.center.posZ + this.villageRadius)
            )
         );
      this.numIronGolems = var1.size();
   }

   private void updateNumVillagers() {
      List var1 = this.worldObj
         .getEntitiesWithinAABB(
            EntityVillager.class,
            AxisAlignedBB.getBoundingBox(
               (double)(this.center.posX - this.villageRadius),
               (double)(this.center.posY - 4),
               (double)(this.center.posZ - this.villageRadius),
               (double)(this.center.posX + this.villageRadius),
               (double)(this.center.posY + 4),
               (double)(this.center.posZ + this.villageRadius)
            )
         );
      this.numVillagers = var1.size();
      if (this.numVillagers == 0) {
         this.playerReputation.clear();
      }
   }

   public ChunkCoordinates getCenter() {
      return this.center;
   }

   public int getVillageRadius() {
      return this.villageRadius;
   }

   public int getNumVillageDoors() {
      return this.villageDoorInfoList.size();
   }

   public int getTicksSinceLastDoorAdding() {
      return this.tickCounter - this.lastAddDoorTimestamp;
   }

   public int getNumVillagers() {
      return this.numVillagers;
   }

   public boolean isInRange(int par1, int par2, int par3) {
      return this.center.getDistanceSquared(par1, par2, par3) < (float)(this.villageRadius * this.villageRadius);
   }

   public List getVillageDoorInfoList() {
      return this.villageDoorInfoList;
   }

   public VillageDoorInfo findNearestDoor(int par1, int par2, int par3) {
      VillageDoorInfo var4 = null;
      int var5 = Integer.MAX_VALUE;

      for (VillageDoorInfo var7 : (Iterable<VillageDoorInfo>)(Iterable)this.villageDoorInfoList) {
         int var8 = var7.getDistanceSquared(par1, par2, par3);
         if (var8 < var5) {
            var4 = var7;
            var5 = var8;
         }
      }

      return var4;
   }

   public VillageDoorInfo findNearestDoorUnrestricted(int par1, int par2, int par3) {
      VillageDoorInfo var4 = null;
      int var5 = Integer.MAX_VALUE;

      for (VillageDoorInfo var7 : (Iterable<VillageDoorInfo>)(Iterable)this.villageDoorInfoList) {
         int var8 = var7.getDistanceSquared(par1, par2, par3);
         if (var8 > 256) {
            var8 *= 1000;
         } else {
            var8 = var7.getDoorOpeningRestrictionCounter();
         }

         if (var8 < var5) {
            var4 = var7;
            var5 = var8;
         }
      }

      return var4;
   }

   public VillageDoorInfo getVillageDoorAt(int par1, int par2, int par3) {
      if (this.center.getDistanceSquared(par1, par2, par3) > (float)(this.villageRadius * this.villageRadius)) {
         return null;
      } else {
         for (VillageDoorInfo var5 : (Iterable<VillageDoorInfo>)(Iterable)this.villageDoorInfoList) {
            if (var5.posX == par1 && var5.posZ == par3 && Math.abs(var5.posY - par2) <= 1) {
               return var5;
            }
         }

         return null;
      }
   }

   public void addVillageDoorInfo(VillageDoorInfo par1) {
      this.villageDoorInfoList.add(par1);
      this.centerHelper.posX = this.centerHelper.posX + par1.posX;
      this.centerHelper.posY = this.centerHelper.posY + par1.posY;
      this.centerHelper.posZ = this.centerHelper.posZ + par1.posZ;
      this.updateVillageRadiusAndCenter();
      this.lastAddDoorTimestamp = par1.lastActivityTimestamp;
   }

   public boolean isAnnihilated() {
      return this.villageDoorInfoList.isEmpty();
   }

   public void addOrRenewAgressor(EntityLivingBase par1) {
      for (Village.VillageAgressor var3 : (Iterable<Village.VillageAgressor>)(Iterable)this.villageAgressors) {
         if (var3.agressor == par1) {
            var3.agressionTime = this.tickCounter;
            return;
         }
      }

      this.villageAgressors.add(new Village.VillageAgressor(par1, this.tickCounter));
   }

   public EntityLivingBase findNearestVillageAggressor(EntityLivingBase par1) {
      double var2 = 14.142858F * 1.271096119229565E307;
      Village.VillageAgressor var4 = null;

      for (int var5 = 0; var5 < this.villageAgressors.size(); var5++) {
         Village.VillageAgressor var6 = (Village.VillageAgressor)this.villageAgressors.get(var5);
         double var7 = var6.agressor.getDistanceSqToEntity(par1);
         if (var7 <= var2) {
            var4 = var6;
            var2 = var7;
         }
      }

      return var4 != null ? var4.agressor : null;
   }

   public EntityPlayer func_82685_c(EntityLivingBase par1) {
      double var2 = 1.0425532F * 1.7243179132579237E308;
      EntityPlayer var4 = null;

      for (String var6 : (Iterable<String>)(Iterable)this.playerReputation.keySet()) {
         if (this.isPlayerReputationTooLow(var6)) {
            EntityPlayer var7 = this.worldObj.getPlayerEntityByName(var6);
            if (var7 != null) {
               double var8 = var7.getDistanceSqToEntity(par1);
               if (var8 <= var2) {
                  var4 = var7;
                  var2 = var8;
               }
            }
         }
      }

      return var4;
   }

   private void removeDeadAndOldAgressors() {
      Iterator var1 = this.villageAgressors.iterator();

      while (var1.hasNext()) {
         Village.VillageAgressor var2 = (Village.VillageAgressor)var1.next();
         if (!var2.agressor.isEntityAlive() || Math.abs(this.tickCounter - var2.agressionTime) > 300) {
            var1.remove();
         }
      }
   }

   private void removeDeadAndOutOfRangeDoors() {
      boolean var1 = false;
      boolean var2 = this.worldObj.rand.nextInt(50) == 0;
      Iterator var3 = this.villageDoorInfoList.iterator();

      while (var3.hasNext()) {
         VillageDoorInfo var4 = (VillageDoorInfo)var3.next();
         if (var2) {
            var4.resetDoorOpeningRestrictionCounter();
         }

         if (!this.isBlockDoor(var4.posX, var4.posY, var4.posZ) || Math.abs(this.tickCounter - var4.lastActivityTimestamp) > 1200) {
            this.centerHelper.posX = this.centerHelper.posX - var4.posX;
            this.centerHelper.posY = this.centerHelper.posY - var4.posY;
            this.centerHelper.posZ = this.centerHelper.posZ - var4.posZ;
            var1 = true;
            var4.isDetachedFromVillageFlag = true;
            var3.remove();
         }
      }

      if (var1) {
         this.updateVillageRadiusAndCenter();
      }
   }

   private boolean isBlockDoor(int par1, int par2, int par3) {
      return this.worldObj.a_(par1, par2, par3) == Blocks.wooden_door;
   }

   private void updateVillageRadiusAndCenter() {
      int var1 = this.villageDoorInfoList.size();
      if (var1 == 0) {
         this.center.set(0, 0, 0);
         this.villageRadius = 0;
      } else {
         this.center.set(this.centerHelper.posX / var1, this.centerHelper.posY / var1, this.centerHelper.posZ / var1);
         int var2 = 0;

         for (VillageDoorInfo var3 : (Iterable<VillageDoorInfo>)(Iterable)this.villageDoorInfoList) {
            var2 = Math.max(var3.getDistanceSquared(this.center.posX, this.center.posY, this.center.posZ), var2);
         }

         this.villageRadius = Math.max(32, (int)Math.sqrt((double)var2) + 1);
      }
   }

   public int getReputationForPlayer(String par1) {
      Integer var2 = (Integer)this.playerReputation.get(par1);
      return var2 != null ? var2 : 0;
   }

   public int setReputationForPlayer(String par1, int par2) {
      int var3 = this.getReputationForPlayer(par1);
      int var4 = MathHelper.clamp_int(var3 + par2, -30, 10);
      this.playerReputation.put(par1, var4);
      return var4;
   }

   public boolean isPlayerReputationTooLow(String par1) {
      return this.getReputationForPlayer(par1) <= -15;
   }

   public void readVillageDataFromNBT(NBTTagCompound par1) {
      this.numVillagers = par1.getInteger("PopSize");
      this.villageRadius = par1.getInteger("Radius");
      this.numIronGolems = par1.getInteger("Golems");
      this.lastAddDoorTimestamp = par1.getInteger("Stable");
      this.tickCounter = par1.getInteger("Tick");
      this.noBreedTicks = par1.getInteger("MTick");
      this.center.posX = par1.getInteger("CX");
      this.center.posY = par1.getInteger("CY");
      this.center.posZ = par1.getInteger("CZ");
      this.centerHelper.posX = par1.getInteger("ACX");
      this.centerHelper.posY = par1.getInteger("ACY");
      this.centerHelper.posZ = par1.getInteger("ACZ");
      NBTTagList var2 = par1.getTagList("Doors", 10);

      for (int var3 = 0; var3 < var2.tagCount(); var3++) {
         NBTTagCompound var4 = var2.getCompoundTagAt(var3);
         VillageDoorInfo var5 = new VillageDoorInfo(
            var4.getInteger("X"), var4.getInteger("Y"), var4.getInteger("Z"), var4.getInteger("IDX"), var4.getInteger("IDZ"), var4.getInteger("TS")
         );
         this.villageDoorInfoList.add(var5);
      }

      NBTTagList var6 = par1.getTagList("Players", 10);

      for (int var7 = 0; var7 < var6.tagCount(); var7++) {
         NBTTagCompound var8 = var6.getCompoundTagAt(var7);
         this.playerReputation.put(var8.getString("Name"), var8.getInteger("S"));
      }
   }

   public void writeVillageDataToNBT(NBTTagCompound par1) {
      par1.setInteger("PopSize", this.numVillagers);
      par1.setInteger("Radius", this.villageRadius);
      par1.setInteger("Golems", this.numIronGolems);
      par1.setInteger("Stable", this.lastAddDoorTimestamp);
      par1.setInteger("Tick", this.tickCounter);
      par1.setInteger("MTick", this.noBreedTicks);
      par1.setInteger("CX", this.center.posX);
      par1.setInteger("CY", this.center.posY);
      par1.setInteger("CZ", this.center.posZ);
      par1.setInteger("ACX", this.centerHelper.posX);
      par1.setInteger("ACY", this.centerHelper.posY);
      par1.setInteger("ACZ", this.centerHelper.posZ);
      NBTTagList var2 = new NBTTagList();

      for (VillageDoorInfo var4 : (Iterable<VillageDoorInfo>)(Iterable)this.villageDoorInfoList) {
         NBTTagCompound var5 = new NBTTagCompound();
         var5.setInteger("X", var4.posX);
         var5.setInteger("Y", var4.posY);
         var5.setInteger("Z", var4.posZ);
         var5.setInteger("IDX", var4.insideDirectionX);
         var5.setInteger("IDZ", var4.insideDirectionZ);
         var5.setInteger("TS", var4.lastActivityTimestamp);
         var2.appendTag(var5);
      }

      par1.setTag("Doors", var2);
      NBTTagList var8 = new NBTTagList();

      for (String var6 : (Iterable<String>)(Iterable)this.playerReputation.keySet()) {
         NBTTagCompound var7 = new NBTTagCompound();
         var7.setString("Name", var6);
         var7.setInteger("S", (Integer)this.playerReputation.get(var6));
         var8.appendTag(var7);
      }

      par1.setTag("Players", var8);
   }

   public void endMatingSeason() {
      this.noBreedTicks = this.tickCounter;
   }

   public boolean isMatingSeason() {
      return this.noBreedTicks == 0 || this.tickCounter - this.noBreedTicks >= 3600;
   }

   public void setDefaultPlayerReputation(int par1) {
      for (String var3 : (Iterable<String>)(Iterable)this.playerReputation.keySet()) {
         this.setReputationForPlayer(var3, par1);
      }
   }

   public class VillageAgressor {
      public EntityLivingBase agressor;
      public int agressionTime;

      public VillageAgressor(EntityLivingBase par2, int par3) {
         this.agressor = par2;
         this.agressionTime = par3;
      }
   }
}
