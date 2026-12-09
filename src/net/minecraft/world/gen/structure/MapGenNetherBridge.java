package net.minecraft.world.gen.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class MapGenNetherBridge extends MapGenStructure {
   private List spawnList = new ArrayList();

   public MapGenNetherBridge() {
      this.spawnList.add(new BiomeGenBase.SpawnListEntry(EntityBlaze.class, 10, 2, 3));
      this.spawnList.add(new BiomeGenBase.SpawnListEntry(EntityPigZombie.class, 5, 4, 4));
      this.spawnList.add(new BiomeGenBase.SpawnListEntry(EntitySkeleton.class, 10, 4, 4));
      this.spawnList.add(new BiomeGenBase.SpawnListEntry(EntityMagmaCube.class, 3, 4, 4));
   }

   @Override
   public String getStructureName() {
      return "Fortress";
   }

   public List A_() {
      return this.spawnList;
   }

   @Override
   public boolean canSpawnStructureAtCoords(int par1, int par2) {
      int var3 = par1 >> 4;
      int var4 = par2 >> 4;
      this.rand.setSeed((long)(var3 ^ var4 << 4) ^ this.worldObj.getSeed());
      this.rand.nextInt();
      return this.rand.nextInt(3) != 0 ? false : (par1 != (var3 << 4) + 4 + this.rand.nextInt(8) ? false : par2 == (var4 << 4) + 4 + this.rand.nextInt(8));
   }

   @Override
   public StructureStart getStructureStart(int par1, int par2) {
      return new MapGenNetherBridge.Start(this.worldObj, this.rand, par1, par2);
   }

   public static class Start extends StructureStart {
      public Start() {
      }

      public Start(World par1, Random par2, int par3, int par4) {
         super(par3, par4);
         StructureNetherBridgePieces.Start var5 = new StructureNetherBridgePieces.Start(par2, (par3 << 4) + 2, (par4 << 4) + 2);
         this.components.add(var5);
         var5.buildComponent(var5, this.components, par2);
         ArrayList var6 = var5.field_74967_d;

         while (!var6.isEmpty()) {
            int var7 = par2.nextInt(var6.size());
            StructureComponent var8 = (StructureComponent)var6.remove(var7);
            var8.buildComponent(var5, this.components, par2);
         }

         this.updateBoundingBox();
         this.setRandomHeight(par1, par2, 48, 70);
      }
   }
}
