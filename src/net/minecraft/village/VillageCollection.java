package net.minecraft.village;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.BlockDoor;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

public class VillageCollection extends WorldSavedData {
   private World worldObj;
   private final List villagerPositionsList = new ArrayList();
   private final List newDoors = new ArrayList();
   private final List villageList = new ArrayList();
   private int tickCounter;

   public VillageCollection(String par1) {
      super(par1);
   }

   public VillageCollection(World par1) {
      super("villages");
      this.worldObj = par1;
      this.markDirty();
   }

   public void func_82566_a(World par1) {
      this.worldObj = par1;

      for (Village var3 : (Iterable<Village>)(Iterable)this.villageList) {
         var3.func_82691_a(par1);
      }
   }

   public void addVillagerPosition(int par1, int par2, int par3) {
      if (this.villagerPositionsList.size() <= 64 && !this.isVillagerPositionPresent(par1, par2, par3)) {
         this.villagerPositionsList.add(new ChunkCoordinates(par1, par2, par3));
      }
   }

   public void tick() {
      this.tickCounter++;

      for (Village var2 : (Iterable<Village>)(Iterable)this.villageList) {
         var2.tick(this.tickCounter);
      }

      this.removeAnnihilatedVillages();
      this.dropOldestVillagerPosition();
      this.addNewDoorsToVillageOrCreateVillage();
      if (this.tickCounter % 400 == 0) {
         this.markDirty();
      }
   }

   private void removeAnnihilatedVillages() {
      Iterator var1 = this.villageList.iterator();

      while (var1.hasNext()) {
         Village var2 = (Village)var1.next();
         if (var2.isAnnihilated()) {
            var1.remove();
            this.markDirty();
         }
      }
   }

   public List getVillageList() {
      return this.villageList;
   }

   public Village findNearestVillage(int par1, int par2, int par3, int par4) {
      Village var5 = null;
      float var6 = 1.0819672F * 3.1450338E38F;

      for (Village var8 : (Iterable<Village>)(Iterable)this.villageList) {
         float var9 = var8.getCenter().getDistanceSquared(par1, par2, par3);
         if (var9 < var6) {
            float var10 = (float)(par4 + var8.getVillageRadius());
            if (var9 <= var10 * var10) {
               var5 = var8;
               var6 = var9;
            }
         }
      }

      return var5;
   }

   private void dropOldestVillagerPosition() {
      if (!this.villagerPositionsList.isEmpty()) {
         this.addUnassignedWoodenDoorsAroundToNewDoorsList((ChunkCoordinates)this.villagerPositionsList.remove(0));
      }
   }

   private void addNewDoorsToVillageOrCreateVillage() {
      for (int var1 = 0; var1 < this.newDoors.size(); var1++) {
         VillageDoorInfo var2 = (VillageDoorInfo)this.newDoors.get(var1);
         boolean var3 = false;

         for (Village var5 : (Iterable<Village>)(Iterable)this.villageList) {
            int var6 = (int)var5.getCenter().getDistanceSquared(var2.posX, var2.posY, var2.posZ);
            int var7 = 32 + var5.getVillageRadius();
            if (var6 <= var7 * var7) {
               var5.addVillageDoorInfo(var2);
               var3 = true;
               break;
            }
         }

         if (!var3) {
            Village var8 = new Village(this.worldObj);
            var8.addVillageDoorInfo(var2);
            this.villageList.add(var8);
            this.markDirty();
         }
      }

      this.newDoors.clear();
   }

   private void addUnassignedWoodenDoorsAroundToNewDoorsList(ChunkCoordinates par1) {
      byte var2 = 16;
      byte var3 = 4;
      byte var4 = 16;

      for (int var5 = par1.posX - var2; var5 < par1.posX + var2; var5++) {
         for (int var6 = par1.posY - var3; var6 < par1.posY + var3; var6++) {
            for (int var7 = par1.posZ - var4; var7 < par1.posZ + var4; var7++) {
               if (this.isWoodenDoorAt(var5, var6, var7)) {
                  VillageDoorInfo var8 = this.getVillageDoorAt(var5, var6, var7);
                  if (var8 == null) {
                     this.addDoorToNewListIfAppropriate(var5, var6, var7);
                  } else {
                     var8.lastActivityTimestamp = this.tickCounter;
                  }
               }
            }
         }
      }
   }

   private VillageDoorInfo getVillageDoorAt(int par1, int par2, int par3) {
      for (VillageDoorInfo var5 : (Iterable<VillageDoorInfo>)(Iterable)this.newDoors) {
         if (var5.posX == par1 && var5.posZ == par3 && Math.abs(var5.posY - par2) <= 1) {
            return var5;
         }
      }

      for (Village var7 : (Iterable<Village>)(Iterable)this.villageList) {
         VillageDoorInfo var6 = var7.getVillageDoorAt(par1, par2, par3);
         if (var6 != null) {
            return var6;
         }
      }

      return null;
   }

   private void addDoorToNewListIfAppropriate(int par1, int par2, int par3) {
      int var4 = ((BlockDoor)Blocks.wooden_door).func_150013_e(this.worldObj, par1, par2, par3);
      if (var4 != 0 && var4 != 2) {
         int var7 = 0;

         for (int var9 = -5; var9 < 0; var9++) {
            if (this.worldObj.canBlockSeeTheSky(par1, par2, par3 + var9)) {
               var7--;
            }
         }

         for (int var10 = 1; var10 <= 5; var10++) {
            if (this.worldObj.canBlockSeeTheSky(par1, par2, par3 + var10)) {
               var7++;
            }
         }

         if (var7 != 0) {
            this.newDoors.add(new VillageDoorInfo(par1, par2, par3, 0, var7 > 0 ? -2 : 2, this.tickCounter));
         }
      } else {
         int var5 = 0;

         for (int var6 = -5; var6 < 0; var6++) {
            if (this.worldObj.canBlockSeeTheSky(par1 + var6, par2, par3)) {
               var5--;
            }
         }

         for (int var8 = 1; var8 <= 5; var8++) {
            if (this.worldObj.canBlockSeeTheSky(par1 + var8, par2, par3)) {
               var5++;
            }
         }

         if (var5 != 0) {
            this.newDoors.add(new VillageDoorInfo(par1, par2, par3, var5 > 0 ? -2 : 2, 0, this.tickCounter));
         }
      }
   }

   private boolean isVillagerPositionPresent(int par1, int par2, int par3) {
      for (ChunkCoordinates var5 : (Iterable<ChunkCoordinates>)(Iterable)this.villagerPositionsList) {
         if (var5.posX == par1 && var5.posY == par2 && var5.posZ == par3) {
            return true;
         }
      }

      return false;
   }

   private boolean isWoodenDoorAt(int par1, int par2, int par3) {
      return this.worldObj.a_(par1, par2, par3) == Blocks.wooden_door;
   }

   @Override
   public void readFromNBT(NBTTagCompound par1) {
      this.tickCounter = par1.getInteger("Tick");
      NBTTagList var2 = par1.getTagList("Villages", 10);

      for (int var3 = 0; var3 < var2.tagCount(); var3++) {
         NBTTagCompound var4 = var2.getCompoundTagAt(var3);
         Village var5 = new Village();
         var5.readVillageDataFromNBT(var4);
         this.villageList.add(var5);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound par1) {
      par1.setInteger("Tick", this.tickCounter);
      NBTTagList var2 = new NBTTagList();

      for (Village var4 : (Iterable<Village>)(Iterable)this.villageList) {
         NBTTagCompound var5 = new NBTTagCompound();
         var4.writeVillageDataToNBT(var5);
         var2.appendTag(var5);
      }

      par1.setTag("Villages", var2);
   }
}
