package net.minecraft.world.biome;

import com.google.common.collect.Sets;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.World;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenDoublePlant;
import net.minecraft.world.gen.feature.WorldGenSwamp;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BiomeGenBase {
   private static final Logger logger = LogManager.getLogger();
   public static final BiomeGenBase.Height height_Default = new BiomeGenBase.Height(0.1F, 0.2F);
   public static final BiomeGenBase.Height height = new BiomeGenBase.Height(-0.5F, 0.0F);
   public static final BiomeGenBase.Height height2 = new BiomeGenBase.Height(-1.0F, 0.1F);
   public static final BiomeGenBase.Height height3 = new BiomeGenBase.Height(-1.8F, 0.1F);
   public static final BiomeGenBase.Height height_LowPlains = new BiomeGenBase.Height(0.125F, 0.05F);
   public static final BiomeGenBase.Height height4 = new BiomeGenBase.Height(0.2F, 0.2F);
   public static final BiomeGenBase.Height height_LowHills = new BiomeGenBase.Height(0.45F, 0.3F);
   public static final BiomeGenBase.Height height5 = new BiomeGenBase.Height(1.5F, 0.025F);
   public static final BiomeGenBase.Height height6 = new BiomeGenBase.Height(1.0F, 0.5F);
   public static final BiomeGenBase.Height height7 = new BiomeGenBase.Height(0.0F, 0.025F);
   public static final BiomeGenBase.Height height8 = new BiomeGenBase.Height(0.1F, 0.8F);
   public static final BiomeGenBase.Height height9 = new BiomeGenBase.Height(0.2F, 0.3F);
   public static final BiomeGenBase.Height height10 = new BiomeGenBase.Height(-0.2F, 0.1F);
   private static final BiomeGenBase[] biomeList = new BiomeGenBase[256];
   public static final Set explorationBiomesList = Sets.newHashSet();
   public static final BiomeGenBase ocean = new BiomeGenOcean(0).setColor(112).setBiomeName("Ocean").setHeight(height2);
   public static final BiomeGenBase plains = new BiomeGenPlains(1).setColor(9286496).setBiomeName("Plains");
   public static final BiomeGenBase desert = new BiomeGenDesert(2)
      .setColor(16421912)
      .setBiomeName("Desert")
      .setDisableRain()
      .setTemperatureRainfall(2.0F, 0.0F)
      .setHeight(height_LowPlains);
   public static final BiomeGenBase extremeHills = new BiomeGenHills(3, false)
      .setColor(6316128)
      .setBiomeName("Extreme Hills")
      .setHeight(height6)
      .setTemperatureRainfall(0.2F, 0.3F);
   public static final BiomeGenBase forest = new BiomeGenForest(4, 0).setColor(353825).setBiomeName("Forest");
   public static final BiomeGenBase taiga = new BiomeGenTaiga(5, 0)
      .setColor(747097)
      .setBiomeName("Taiga")
      .func_76733_a(5159473)
      .setTemperatureRainfall(0.25F, 0.8F)
      .setHeight(height4);
   public static final BiomeGenBase swampland = new BiomeGenSwamp(6)
      .setColor(522674)
      .setBiomeName("Swampland")
      .func_76733_a(9154376)
      .setHeight(height10)
      .setTemperatureRainfall(0.8F, 0.9F);
   public static final BiomeGenBase river = new BiomeGenRiver(7).setColor(255).setBiomeName("River").setHeight(height);
   public static final BiomeGenBase hell = new BiomeGenHell(8).setColor(16711680).setBiomeName("Hell").setDisableRain().setTemperatureRainfall(2.0F, 0.0F);
   public static final BiomeGenBase sky = new BiomeGenEnd(9).setColor(8421631).setBiomeName("Sky").setDisableRain();
   public static final BiomeGenBase frozenOcean = new BiomeGenOcean(10)
      .setColor(9474208)
      .setBiomeName("FrozenOcean")
      .setEnableSnow()
      .setHeight(height2)
      .setTemperatureRainfall(0.0F, 0.5F);
   public static final BiomeGenBase frozenRiver = new BiomeGenRiver(11)
      .setColor(10526975)
      .setBiomeName("FrozenRiver")
      .setEnableSnow()
      .setHeight(height)
      .setTemperatureRainfall(0.0F, 0.5F);
   public static final BiomeGenBase icePlains = new BiomeGenSnow(12, false)
      .setColor(16777215)
      .setBiomeName("Ice Plains")
      .setEnableSnow()
      .setTemperatureRainfall(0.0F, 0.5F)
      .setHeight(height_LowPlains);
   public static final BiomeGenBase iceMountains = new BiomeGenSnow(13, false)
      .setColor(10526880)
      .setBiomeName("Ice Mountains")
      .setEnableSnow()
      .setHeight(height_LowHills)
      .setTemperatureRainfall(0.0F, 0.5F);
   public static final BiomeGenBase mushroomIsland = new BiomeGenMushroomIsland(14)
      .setColor(16711935)
      .setBiomeName("MushroomIsland")
      .setTemperatureRainfall(0.9F, 1.0F)
      .setHeight(height9);
   public static final BiomeGenBase mushroomIslandShore = new BiomeGenMushroomIsland(15)
      .setColor(10486015)
      .setBiomeName("MushroomIslandShore")
      .setTemperatureRainfall(0.9F, 1.0F)
      .setHeight(height7);
   public static final BiomeGenBase beach = new BiomeGenBeach(16)
      .setColor(16440917)
      .setBiomeName("Beach")
      .setTemperatureRainfall(0.8F, 0.4F)
      .setHeight(height7);
   public static final BiomeGenBase desertHills = new BiomeGenDesert(17)
      .setColor(13786898)
      .setBiomeName("DesertHills")
      .setDisableRain()
      .setTemperatureRainfall(2.0F, 0.0F)
      .setHeight(height_LowHills);
   public static final BiomeGenBase forestHills = new BiomeGenForest(18, 0).setColor(2250012).setBiomeName("ForestHills").setHeight(height_LowHills);
   public static final BiomeGenBase taigaHills = new BiomeGenTaiga(19, 0)
      .setColor(1456435)
      .setBiomeName("TaigaHills")
      .func_76733_a(5159473)
      .setTemperatureRainfall(0.25F, 0.8F)
      .setHeight(height_LowHills);
   public static final BiomeGenBase extremeHillsEdge = new BiomeGenHills(20, true)
      .setColor(7501978)
      .setBiomeName("Extreme Hills Edge")
      .setHeight(height6.attenuate())
      .setTemperatureRainfall(0.2F, 0.3F);
   public static final BiomeGenBase jungle = new BiomeGenJungle(21, false)
      .setColor(5470985)
      .setBiomeName("Jungle")
      .func_76733_a(5470985)
      .setTemperatureRainfall(0.95F, 0.9F);
   public static final BiomeGenBase jungleHills = new BiomeGenJungle(22, false)
      .setColor(2900485)
      .setBiomeName("JungleHills")
      .func_76733_a(5470985)
      .setTemperatureRainfall(0.95F, 0.9F)
      .setHeight(height_LowHills);
   public static final BiomeGenBase jungleEdge = new BiomeGenJungle(23, true)
      .setColor(6458135)
      .setBiomeName("JungleEdge")
      .func_76733_a(5470985)
      .setTemperatureRainfall(0.95F, 0.8F);
   public static final BiomeGenBase deepOcean = new BiomeGenOcean(24).setColor(48).setBiomeName("Deep Ocean").setHeight(height3);
   public static final BiomeGenBase stoneBeach = new BiomeGenStoneBeach(25)
      .setColor(10658436)
      .setBiomeName("Stone Beach")
      .setTemperatureRainfall(0.2F, 0.3F)
      .setHeight(height8);
   public static final BiomeGenBase coldBeach = new BiomeGenBeach(26)
      .setColor(16445632)
      .setBiomeName("Cold Beach")
      .setTemperatureRainfall(0.05F, 0.3F)
      .setHeight(height7)
      .setEnableSnow();
   public static final BiomeGenBase birchForest = new BiomeGenForest(27, 2).setBiomeName("Birch Forest").setColor(3175492);
   public static final BiomeGenBase birchForestHills = new BiomeGenForest(28, 2)
      .setBiomeName("Birch Forest Hills")
      .setColor(2055986)
      .setHeight(height_LowHills);
   public static final BiomeGenBase roofedForest = new BiomeGenForest(29, 3).setColor(4215066).setBiomeName("Roofed Forest");
   public static final BiomeGenBase coldTaiga = new BiomeGenTaiga(30, 0)
      .setColor(3233098)
      .setBiomeName("Cold Taiga")
      .func_76733_a(5159473)
      .setEnableSnow()
      .setTemperatureRainfall(-0.5F, 0.4F)
      .setHeight(height4)
      .func_150563_c(16777215);
   public static final BiomeGenBase coldTaigaHills = new BiomeGenTaiga(31, 0)
      .setColor(2375478)
      .setBiomeName("Cold Taiga Hills")
      .func_76733_a(5159473)
      .setEnableSnow()
      .setTemperatureRainfall(-0.5F, 0.4F)
      .setHeight(height_LowHills)
      .func_150563_c(16777215);
   public static final BiomeGenBase megaTaiga = new BiomeGenTaiga(32, 1)
      .setColor(5858897)
      .setBiomeName("Mega Taiga")
      .func_76733_a(5159473)
      .setTemperatureRainfall(0.3F, 0.8F)
      .setHeight(height4);
   public static final BiomeGenBase megaTaigaHills = new BiomeGenTaiga(33, 1)
      .setColor(4542270)
      .setBiomeName("Mega Taiga Hills")
      .func_76733_a(5159473)
      .setTemperatureRainfall(0.3F, 0.8F)
      .setHeight(height_LowHills);
   public static final BiomeGenBase extremeHillsPlus = new BiomeGenHills(34, true)
      .setColor(5271632)
      .setBiomeName("Extreme Hills+")
      .setHeight(height6)
      .setTemperatureRainfall(0.2F, 0.3F);
   public static final BiomeGenBase savanna = new BiomeGenSavanna(35)
      .setColor(12431967)
      .setBiomeName("Savanna")
      .setTemperatureRainfall(1.2F, 0.0F)
      .setDisableRain()
      .setHeight(height_LowPlains);
   public static final BiomeGenBase savannaPlateau = new BiomeGenSavanna(36)
      .setColor(10984804)
      .setBiomeName("Savanna Plateau")
      .setTemperatureRainfall(1.0F, 0.0F)
      .setDisableRain()
      .setHeight(height5);
   public static final BiomeGenBase mesa = new BiomeGenMesa(37, false, false).setColor(14238997).setBiomeName("Mesa");
   public static final BiomeGenBase mesaPlateau_F = new BiomeGenMesa(38, false, true).setColor(11573093).setBiomeName("Mesa Plateau F").setHeight(height5);
   public static final BiomeGenBase mesaPlateau = new BiomeGenMesa(39, false, false).setColor(13274213).setBiomeName("Mesa Plateau").setHeight(height5);
   public static final NoiseGeneratorPerlin temperatureNoise;
   public static final NoiseGeneratorPerlin plantNoise;
   public static final WorldGenDoublePlant genTallFlowers;
   public String biomeName;
   public int color;
   public int field_150609_ah;
   public Block topBlock = Blocks.grass;
   public int topBlockMetadata = 0;
   public Block fillerBlock = Blocks.dirt;
   public int fillerBlockMetadata = 5169201;
   public float minHeight = height_Default.rootHeight;
   public float maxHeight = height_Default.variation;
   public float temperature = 0.5F;
   public float rainfall = 0.5F;
   public int waterColorMultiplier = 16777215;
   public BiomeDecorator theBiomeDecorator;
   public List spawnableMonsterList = new ArrayList();
   public List spawnableCreatureList = new ArrayList();
   public List spawnableWaterCreatureList = new ArrayList();
   public List spawnableCaveCreatureList = new ArrayList();
   public boolean enableSnow;
   public boolean enableRain = true;
   public final int biomeID;
   public WorldGenTrees worldGeneratorTrees = new WorldGenTrees(false);
   public WorldGenBigTree worldGeneratorBigTree = new WorldGenBigTree(false);
   public WorldGenSwamp worldGeneratorSwamp = new WorldGenSwamp();

   public BiomeGenBase(int par1) {
      this.biomeID = par1;
      biomeList[par1] = this;
      this.theBiomeDecorator = this.createBiomeDecorator();
      this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntitySheep.class, 12, 4, 4));
      this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityPig.class, 10, 4, 4));
      this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityChicken.class, 10, 4, 4));
      this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityCow.class, 8, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntitySpider.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntityZombie.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntitySkeleton.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntityCreeper.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntitySlime.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntityEnderman.class, 10, 1, 4));
      this.spawnableMonsterList.add(new BiomeGenBase.SpawnListEntry(EntityWitch.class, 5, 1, 1));
      this.spawnableWaterCreatureList.add(new BiomeGenBase.SpawnListEntry(EntitySquid.class, 10, 4, 4));
      this.spawnableCaveCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityBat.class, 10, 8, 8));
   }

   public BiomeDecorator createBiomeDecorator() {
      return new BiomeDecorator();
   }

   public BiomeGenBase setTemperatureRainfall(float par1, float par2) {
      if (par1 > 0.1F && par1 < 0.2F) {
         throw new IllegalArgumentException("Please avoid temperatures in the range 0.1 - 0.2 because of snow");
      } else {
         this.temperature = par1;
         this.rainfall = par2;
         return this;
      }
   }

   public final BiomeGenBase setHeight(BiomeGenBase.Height var1) {
      this.minHeight = var1.rootHeight;
      this.maxHeight = var1.variation;
      return this;
   }

   public BiomeGenBase setDisableRain() {
      this.enableRain = false;
      return this;
   }

   public WorldGenAbstractTree func_150567_a(Random par1) {
      return (WorldGenAbstractTree)(par1.nextInt(10) == 0 ? this.worldGeneratorBigTree : this.worldGeneratorTrees);
   }

   public WorldGenerator getRandomWorldGenForGrass(Random par1) {
      return new WorldGenTallGrass(Blocks.tallgrass, 1);
   }

   public String func_150572_a(Random par1, int par2, int par3, int par4) {
      return par1.nextInt(3) > 0 ? "" : "";
   }

   public BiomeGenBase setEnableSnow() {
      this.enableSnow = true;
      return this;
   }

   public BiomeGenBase setBiomeName(String par1) {
      this.biomeName = par1;
      return this;
   }

   public BiomeGenBase func_76733_a(int par1) {
      this.fillerBlockMetadata = par1;
      return this;
   }

   public BiomeGenBase setColor(int par1) {
      this.func_150557_a(par1, false);
      return this;
   }

   public BiomeGenBase func_150563_c(int par1) {
      this.field_150609_ah = par1;
      return this;
   }

   public BiomeGenBase func_150557_a(int par1, boolean par2) {
      this.color = par1;
      if (par2) {
         this.field_150609_ah = (par1 & 16711422) >> 1;
      } else {
         this.field_150609_ah = par1;
      }

      return this;
   }

   public int getSkyColorByTemp(float par1) {
      par1 /= 3.0F;
      if (par1 < -1.0F) {
         par1 = -1.0F;
      }

      if (par1 > 1.0F) {
         par1 = 1.0F;
      }

      return Color.getHSBColor(0.62222224F - par1 * 0.5483871F * 0.09117647F, 0.5F + par1 * 0.35714287F * 0.28F, 1.0F).getRGB();
   }

   public List getSpawnableList(EnumCreatureType par1) {
      return par1 == EnumCreatureType.monster
         ? this.spawnableMonsterList
         : (
            par1 == EnumCreatureType.creature
               ? this.spawnableCreatureList
               : (
                  par1 == EnumCreatureType.waterCreature
                     ? this.spawnableWaterCreatureList
                     : (par1 == EnumCreatureType.ambient ? this.spawnableCaveCreatureList : null)
               )
         );
   }

   public boolean getEnableSnow() {
      return this.func_150559_j();
   }

   public boolean canSpawnLightningBolt() {
      return this.func_150559_j() ? false : this.enableRain;
   }

   public boolean isHighHumidity() {
      return this.rainfall > 0.85F;
   }

   public float getSpawningChance() {
      return 0.1F;
   }

   public final int getIntRainfall() {
      return (int)(this.rainfall * 65536.0F);
   }

   public final float getFloatRainfall() {
      return this.rainfall;
   }

   public final float getFloatTemperature(int par1, int par2, int par3) {
      if (par2 > 64) {
         float var4 = (float)temperatureNoise.func_151601_a((double)par1 * 1.0 / 8.0, (double)par3 * 1.0 / 8.0) * 4.0F;
         return this.temperature - (var4 + (float)par2 - 64.0F) * 0.05F * 1.0F / 30.0F;
      } else {
         return this.temperature;
      }
   }

   public void decorate(World par1, Random par2, int par3, int par4) {
      this.theBiomeDecorator.decorateChunk(par1, par2, this, par3, par4);
   }

   public int getBiomeGrassColor(int par1, int par2, int par3) {
      double var4 = (double)MathHelper.clamp_float(this.getFloatTemperature(par1, par2, par3), 0.0F, 1.0F);
      double var6 = (double)MathHelper.clamp_float(this.getFloatRainfall(), 0.0F, 1.0F);
      return ColorizerGrass.getGrassColor(var4, var6);
   }

   public int getBiomeFoliageColor(int par1, int par2, int par3) {
      double var4 = (double)MathHelper.clamp_float(this.getFloatTemperature(par1, par2, par3), 0.0F, 1.0F);
      double var6 = (double)MathHelper.clamp_float(this.getFloatRainfall(), 0.0F, 1.0F);
      return ColorizerFoliage.getFoliageColor(var4, var6);
   }

   public boolean func_150559_j() {
      return this.enableSnow;
   }

   public void genTerrainBlocks(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
      this.genBiomeTerrain(var1, var2, var3, var4, var5, var6, var7);
   }

   public final void genBiomeTerrain(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
      boolean var9 = true;
      Block var10 = this.topBlock;
      byte var11 = (byte)(this.topBlockMetadata & 0xFF);
      Block var12 = this.fillerBlock;
      int var13 = -1;
      int var14 = (int)(var7 / 3.0 + 3.0 + var2.nextDouble() * 0.2644927618484043 * 0.94520545F);
      int var15 = var5 & 15;
      int var16 = var6 & 15;
      int var17 = var3.length / 256;

      for (int var18 = 255; var18 >= 0; var18--) {
         int var19 = (var16 * 16 + var15) * var17 + var18;
         if (var18 <= 0 + var2.nextInt(5)) {
            var3[var19] = Blocks.bedrock;
         } else {
            Block var20 = var3[var19];
            if (var20 == null || var20.getMaterial() == Material.air) {
               var13 = -1;
            } else if (var20 == Blocks.stone) {
               if (var13 == -1) {
                  if (var14 <= 0) {
                     var10 = null;
                     var11 = 0;
                     var12 = Blocks.stone;
                  } else if (var18 >= 59 && var18 <= 64) {
                     var10 = this.topBlock;
                     var11 = (byte)(this.topBlockMetadata & 0xFF);
                     var12 = this.fillerBlock;
                  }

                  if (var18 < 63 && (var10 == null || var10.getMaterial() == Material.air)) {
                     if (this.getFloatTemperature(var5, var18, var6) < 0.15F) {
                        var10 = Blocks.ice;
                        var11 = 0;
                     } else {
                        var10 = Blocks.water;
                        var11 = 0;
                     }
                  }

                  var13 = var14;
                  if (var18 >= 62) {
                     var3[var19] = var10;
                     var4[var19] = var11;
                  } else if (var18 < 56 - var14) {
                     var10 = null;
                     var12 = Blocks.stone;
                     var3[var19] = Blocks.gravel;
                  } else {
                     var3[var19] = var12;
                  }
               } else if (var13 > 0) {
                  var13--;
                  var3[var19] = var12;
                  if (var13 == 0 && var12 == Blocks.sand) {
                     var13 = var2.nextInt(4) + Math.max(0, var18 - 63);
                     var12 = Blocks.sandstone;
                  }
               }
            }
         }
      }
   }

   public BiomeGenBase createMutation() {
      return new BiomeGenMutated(this.biomeID + 128, this);
   }

   public Class getBiomeClass() {
      return this.getClass();
   }

   public boolean isEqualTo(BiomeGenBase var1) {
      return var1 == this ? true : (var1 == null ? false : this.getBiomeClass() == var1.getBiomeClass());
   }

   public BiomeGenBase.TempCategory getTempCategory() {
      return (double)this.temperature < 0.2
         ? BiomeGenBase.TempCategory.COLD
         : ((double)this.temperature < 1.0 ? BiomeGenBase.TempCategory.MEDIUM : BiomeGenBase.TempCategory.WARM);
   }

   public static BiomeGenBase[] getBiomeGenArray() {
      return biomeList;
   }

   public static BiomeGenBase getBiome(int var0) {
      if (var0 >= 0 && var0 <= biomeList.length) {
         return biomeList[var0];
      } else {
         logger.warn("Biome ID is out of bounds: " + var0 + ", defaulting to 0 (Ocean)");
         return ocean;
      }
   }

   static {
      plains.createMutation();
      desert.createMutation();
      forest.createMutation();
      taiga.createMutation();
      swampland.createMutation();
      icePlains.createMutation();
      jungle.createMutation();
      jungleEdge.createMutation();
      coldTaiga.createMutation();
      savanna.createMutation();
      savannaPlateau.createMutation();
      mesa.createMutation();
      mesaPlateau_F.createMutation();
      mesaPlateau.createMutation();
      birchForest.createMutation();
      birchForestHills.createMutation();
      roofedForest.createMutation();
      megaTaiga.createMutation();
      extremeHills.createMutation();
      extremeHillsPlus.createMutation();
      biomeList[megaTaigaHills.biomeID + 128] = biomeList[megaTaiga.biomeID + 128];

      for (BiomeGenBase var3 : biomeList) {
         if (var3 != null && var3.biomeID < 128) {
            explorationBiomesList.add(var3);
         }
      }

      explorationBiomesList.remove(hell);
      explorationBiomesList.remove(sky);
      explorationBiomesList.remove(frozenOcean);
      explorationBiomesList.remove(extremeHillsEdge);
      temperatureNoise = new NoiseGeneratorPerlin(new Random(1234L), 1);
      plantNoise = new NoiseGeneratorPerlin(new Random(2345L), 1);
      genTallFlowers = new WorldGenDoublePlant();
   }

   public static class Height {
      public float rootHeight;
      public float variation;

      public Height(float par1, float par2) {
         this.rootHeight = par1;
         this.variation = par2;
      }

      public BiomeGenBase.Height attenuate() {
         return new BiomeGenBase.Height(this.rootHeight * 0.44444445F * 1.8000001F, this.variation * 0.23157896F * 2.590909F);
      }
   }

   public static class SpawnListEntry extends WeightedRandom.Item {
      public Class entityClass;
      public int minGroupCount;
      public int maxGroupCount;

      public SpawnListEntry(Class par1, int par2, int par3, int par4) {
         super(par2);
         this.entityClass = par1;
         this.minGroupCount = par3;
         this.maxGroupCount = par4;
      }

      @Override
      public String toString() {
         return this.entityClass.getSimpleName() + "*(" + this.minGroupCount + "-" + this.maxGroupCount + "):" + this.itemWeight;
      }
   }

   public static enum TempCategory {
      OCEAN("OCEAN", 0),
      COLD("COLD", 1),
      MEDIUM("MEDIUM", 2),
      WARM("WARM", 3);

      private static final BiomeGenBase.TempCategory[] $VALUES = new BiomeGenBase.TempCategory[]{OCEAN, COLD, MEDIUM, WARM};
      private static final BiomeGenBase.TempCategory[] $VALUES_2 = new BiomeGenBase.TempCategory[]{OCEAN, COLD, MEDIUM, WARM};

      private TempCategory(String par3, int par4) {
      }
   }
}
