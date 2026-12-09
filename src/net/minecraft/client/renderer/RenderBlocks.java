package net.minecraft.client.renderer;

import com.cheatbreaker.client.CheatBreaker;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockBeacon;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockBrewingStand;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockDragonEgg;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRedstoneComparator;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockRedstoneRepeater;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.block.BlockStainedGlassPane;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockStem;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererChestHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.src.Config;
import net.minecraft.src.ConnectedTextures;
import net.minecraft.src.CustomColorizer;
import net.minecraft.src.NaturalProperties;
import net.minecraft.src.NaturalTextures;
import net.minecraft.src.TextureUtils;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.Direction;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class RenderBlocks {
   public IBlockAccess blockAccess;
   public IIcon overrideBlockTexture;
   public boolean flipTexture;
   public boolean field_152631_f;
   public boolean renderAllFaces;
   public static boolean fancyGrass = true;
   public static boolean cfgGrassFix = true;
   public boolean useInventoryTint = true;
   public boolean renderFromInside = false;
   public double renderMinX;
   public double renderMaxX;
   public double renderMinY;
   public double renderMaxY;
   public double renderMinZ;
   public double renderMaxZ;
   public boolean lockBlockBounds;
   public boolean partialRenderBounds;
   public final Minecraft minecraftRB;
   public int uvRotateEast;
   public int uvRotateWest;
   public int uvRotateSouth;
   public int uvRotateNorth;
   public int uvRotateTop;
   public int uvRotateBottom;
   public boolean enableAO;
   public float aoLightValueScratchXYZNNN;
   public float aoLightValueScratchXYNN;
   public float aoLightValueScratchXYZNNP;
   public float aoLightValueScratchYZNN;
   public float aoLightValueScratchYZNP;
   public float aoLightValueScratchXYZPNN;
   public float aoLightValueScratchXYPN;
   public float aoLightValueScratchXYZPNP;
   public float aoLightValueScratchXYZNPN;
   public float aoLightValueScratchXYNP;
   public float aoLightValueScratchXYZNPP;
   public float aoLightValueScratchYZPN;
   public float aoLightValueScratchXYZPPN;
   public float aoLightValueScratchXYPP;
   public float aoLightValueScratchYZPP;
   public float aoLightValueScratchXYZPPP;
   public float aoLightValueScratchXZNN;
   public float aoLightValueScratchXZPN;
   public float aoLightValueScratchXZNP;
   public float aoLightValueScratchXZPP;
   public int aoBrightnessXYZNNN;
   public int aoBrightnessXYNN;
   public int aoBrightnessXYZNNP;
   public int aoBrightnessYZNN;
   public int aoBrightnessYZNP;
   public int aoBrightnessXYZPNN;
   public int aoBrightnessXYPN;
   public int aoBrightnessXYZPNP;
   public int aoBrightnessXYZNPN;
   public int aoBrightnessXYNP;
   public int aoBrightnessXYZNPP;
   public int aoBrightnessYZPN;
   public int aoBrightnessXYZPPN;
   public int aoBrightnessXYPP;
   public int aoBrightnessYZPP;
   public int aoBrightnessXYZPPP;
   public int aoBrightnessXZNN;
   public int aoBrightnessXZPN;
   public int aoBrightnessXZNP;
   public int aoBrightnessXZPP;
   public int brightnessTopLeft;
   public int brightnessBottomLeft;
   public int brightnessBottomRight;
   public int brightnessTopRight;
   public float colorRedTopLeft;
   public float colorRedBottomLeft;
   public float colorRedBottomRight;
   public float colorRedTopRight;
   public float colorGreenTopLeft;
   public float colorGreenBottomLeft;
   public float colorGreenBottomRight;
   public float colorGreenTopRight;
   public float colorBlueTopLeft;
   public float colorBlueBottomLeft;
   public float colorBlueBottomRight;
   public float colorBlueTopRight;
   public boolean aoLightValuesCalculated;
   public float aoLightValueOpaque;
   public boolean betterSnowEnabled;
   private static RenderBlocks instance;
   private final ResourceLocation resourceLocation;

   public RenderBlocks(IBlockAccess par1IBlockAccess) {
      this.aoLightValueOpaque = 0.031578947F * 6.3333335F;
      this.betterSnowEnabled = true;
      this.resourceLocation = new ResourceLocation("textures/blocks/trip_wire_full.png");
      this.blockAccess = par1IBlockAccess;
      this.field_152631_f = false;
      this.flipTexture = false;
      this.minecraftRB = Minecraft.getMinecraft();
      this.aoLightValueOpaque = 1.0F - Config.getAmbientOcclusionLevel() * 0.9130435F * 0.8761905F;
   }

   public RenderBlocks() {
      this.aoLightValueOpaque = 0.23561645F * 0.8488372F;
      this.betterSnowEnabled = true;
      this.resourceLocation = new ResourceLocation("textures/blocks/trip_wire_full.png");
      this.minecraftRB = Minecraft.getMinecraft();
   }

   public void setOverrideBlockTexture(IIcon par1) {
      this.overrideBlockTexture = par1;
   }

   public void clearOverrideBlockTexture() {
      this.overrideBlockTexture = null;
   }

   public boolean hasOverrideBlockTexture() {
      return this.overrideBlockTexture != null;
   }

   public void setRenderFromInside(boolean par1) {
      this.renderFromInside = par1;
   }

   public void setRenderAllFaces(boolean par1) {
      this.renderAllFaces = par1;
   }

   public void setRenderBounds(double par1, double par2, double par3, double par4, double par5, double par6) {
      if (!this.lockBlockBounds) {
         this.renderMinX = par1;
         this.renderMaxX = par4;
         this.renderMinY = par2;
         this.renderMaxY = par5;
         this.renderMinZ = par3;
         this.renderMaxZ = par6;
         this.partialRenderBounds = this.minecraftRB.gameSettings.ambientOcclusion >= 2
            && (
               this.renderMinX > 0.0
                  || this.renderMaxX < 1.0
                  || this.renderMinY > 0.0
                  || this.renderMaxY < 1.0
                  || this.renderMinZ > 0.0
                  || this.renderMaxZ < 1.0
            );
      }
   }

   public void setRenderBoundsFromBlock(Block par1) {
      if (!this.lockBlockBounds) {
         this.renderMinX = par1.getBlockBoundsMinX();
         this.renderMaxX = par1.getBlockBoundsMinZ();
         this.renderMinY = par1.getBlockBoundsMaxZ();
         this.renderMaxY = par1.getBlockBoundsMaxX();
         this.renderMinZ = par1.getBlockBoundsMinY();
         this.renderMaxZ = par1.getBlockBoundsMaxY();
         this.partialRenderBounds = this.minecraftRB.gameSettings.ambientOcclusion >= 2
            && (
               this.renderMinX > 0.0
                  || this.renderMaxX < 1.0
                  || this.renderMinY > 0.0
                  || this.renderMaxY < 1.0
                  || this.renderMinZ > 0.0
                  || this.renderMaxZ < 1.0
            );
      }
   }

   public void overrideBlockBounds(double par1, double par2, double par3, double par4, double par5, double par6) {
      this.renderMinX = par1;
      this.renderMaxX = par4;
      this.renderMinY = par2;
      this.renderMaxY = par5;
      this.renderMinZ = par3;
      this.renderMaxZ = par6;
      this.lockBlockBounds = true;
      this.partialRenderBounds = this.minecraftRB.gameSettings.ambientOcclusion >= 2
         && (this.renderMinX > 0.0 || this.renderMaxX < 1.0 || this.renderMinY > 0.0 || this.renderMaxY < 1.0 || this.renderMinZ > 0.0 || this.renderMaxZ < 1.0);
   }

   public void unlockBlockBounds() {
      this.lockBlockBounds = false;
   }

   public void renderBlockUsingTexture(Block par1, int par2, int par3, int par4, IIcon par5) {
      this.setOverrideBlockTexture(par5);
      this.renderBlockByRenderType(par1, par2, par3, par4);
      this.clearOverrideBlockTexture();
   }

   public void renderBlockAllFaces(Block par1, int par2, int par3, int par4) {
      this.renderAllFaces = true;
      this.renderBlockByRenderType(par1, par2, par3, par4);
      this.renderAllFaces = false;
   }

   public boolean renderBlockByRenderType(Block par1Block, int par2, int par3, int par4) {
      int var5 = par1Block.getRenderType();
      if (var5 == -1) {
         return false;
      } else {
         this.renderAllFaces = CheatBreaker.getInstance().getModuleManager().xray.method_535(Block.getIdFromBlock(par1Block), this.renderAllFaces);
         String var6 = (String)CheatBreaker.getInstance().getGlobalSettings().clearGlass.getValue();
         if (!Objects.equals(var6, "NO")) {
            if (par1Block instanceof BlockGlass) {
               if (var6.equals("REGULAR") || var6.equals("ALL")) {
                  return true;
               }
            } else if (par1Block instanceof BlockStainedGlass && var6.equals("ALL")) {
               return true;
            }
         }

         par1Block.setBlockBoundsBasedOnState(this.blockAccess, par2, par3, par4);
         if (Config.method_371() && par1Block == Blocks.standing_sign && this.hasSnowNeighbours(par2, par3, par4)) {
            this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
         }

         this.setRenderBoundsFromBlock(par1Block);
         switch (var5) {
            case 0:
               return this.renderStandardBlock(par1Block, par2, par3, par4);
            case 1:
               return this.renderCrossedSquares(par1Block, par2, par3, par4);
            case 2:
               return this.renderBlockTorch(par1Block, par2, par3, par4);
            case 3:
               return this.renderBlockFire((BlockFire)par1Block, par2, par3, par4);
            case 4:
               return this.renderBlockLiquid(par1Block, par2, par3, par4);
            case 5:
               return this.renderBlockRedstoneWire(par1Block, par2, par3, par4);
            case 6:
               return this.renderBlockCrops(par1Block, par2, par3, par4);
            case 7:
               return this.renderBlockDoor(par1Block, par2, par3, par4);
            case 8:
               return this.renderBlockLadder(par1Block, par2, par3, par4);
            case 9:
               return this.renderBlockMinecartTrack((BlockRailBase)par1Block, par2, par3, par4);
            case 10:
               return this.renderBlockStairs((BlockStairs)par1Block, par2, par3, par4);
            case 11:
               return this.renderBlockFence((BlockFence)par1Block, par2, par3, par4);
            case 12:
               return this.renderBlockLever(par1Block, par2, par3, par4);
            case 13:
               return this.renderBlockCactus(par1Block, par2, par3, par4);
            case 14:
               return this.renderBlockBed(par1Block, par2, par3, par4);
            case 15:
               return this.renderBlockRepeater((BlockRedstoneRepeater)par1Block, par2, par3, par4);
            case 16:
               return this.renderPistonBase(par1Block, par2, par3, par4, false);
            case 17:
               return this.renderPistonExtension(par1Block, par2, par3, par4, true);
            case 18:
               return this.renderBlockPane((BlockPane)par1Block, par2, par3, par4);
            case 19:
               return this.renderBlockStem(par1Block, par2, par3, par4);
            case 20:
               return this.renderBlockVine(par1Block, par2, par3, par4);
            case 21:
               return this.renderBlockFenceGate((BlockFenceGate)par1Block, par2, par3, par4);
            case 22:
            default:
               return false;
            case 23:
               return this.renderBlockLilyPad(par1Block, par2, par3, par4);
            case 24:
               return this.renderBlockCauldron((BlockCauldron)par1Block, par2, par3, par4);
            case 25:
               return this.renderBlockBrewingStand((BlockBrewingStand)par1Block, par2, par3, par4);
            case 26:
               return this.renderBlockEndPortalFrame((BlockEndPortalFrame)par1Block, par2, par3, par4);
            case 27:
               return this.renderBlockDragonEgg((BlockDragonEgg)par1Block, par2, par3, par4);
            case 28:
               return this.renderBlockCocoa((BlockCocoa)par1Block, par2, par3, par4);
            case 29:
               return this.renderBlockTripWireSource(par1Block, par2, par3, par4);
            case 30:
               return this.renderBlockTripWire(par1Block, par2, par3, par4);
            case 31:
               return this.renderBlockLog(par1Block, par2, par3, par4);
            case 32:
               return this.renderBlockWall((BlockWall)par1Block, par2, par3, par4);
            case 33:
               return this.renderBlockFlowerpot((BlockFlowerPot)par1Block, par2, par3, par4);
            case 34:
               return this.renderBlockBeacon((BlockBeacon)par1Block, par2, par3, par4);
            case 35:
               return this.renderBlockAnvil((BlockAnvil)par1Block, par2, par3, par4);
            case 36:
               return this.renderBlockRedstoneDiode((BlockRedstoneDiode)par1Block, par2, par3, par4);
            case 37:
               return this.renderBlockRedstoneComparator((BlockRedstoneComparator)par1Block, par2, par3, par4);
            case 38:
               return this.renderBlockHopper((BlockHopper)par1Block, par2, par3, par4);
            case 39:
               return this.renderBlockQuartz(par1Block, par2, par3, par4);
            case 40:
               return this.renderBlockDoublePlant((BlockDoublePlant)par1Block, par2, par3, par4);
            case 41:
               return this.renderBlockStainedGlassPane(par1Block, par2, par3, par4);
         }
      }
   }

   public boolean renderBlockEndPortalFrame(BlockEndPortalFrame par1, int par2, int par3, int par4) {
      int var5 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      int var6 = var5 & 3;
      if (var6 == 0) {
         this.uvRotateTop = 3;
      } else if (var6 == 3) {
         this.uvRotateTop = 1;
      } else if (var6 == 1) {
         this.uvRotateTop = 2;
      }

      if (!BlockEndPortalFrame.isEnderEyeInserted(var5)) {
         this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 24.104167085710092 * 0.033707865F, 1.0);
         this.renderStandardBlock(par1, par2, par3, par4);
         this.uvRotateTop = 0;
         return true;
      } else {
         this.renderAllFaces = true;
         this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.228197636964227 * 0.6615385F, 1.0);
         this.renderStandardBlock(par1, par2, par3, par4);
         this.setOverrideBlockTexture(par1.getIconEndPortalFrameEye());
         this.setRenderBounds(
            1.7428571F * 0.14344262659501666,
            0.7948718F * 1.0221774036318656,
            0.17567568F * 1.4230769263393075,
            0.38513514258027354 * 1.9473684F,
            1.0,
            0.76363635F * 0.9821428738686506
         );
         this.renderStandardBlock(par1, par2, par3, par4);
         this.renderAllFaces = false;
         this.clearOverrideBlockTexture();
         this.uvRotateTop = 0;
         return true;
      }
   }

   public boolean renderBlockBed(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      int var7 = BlockBed.getDirection(var6);
      boolean var8 = BlockBed.isBlockHeadOfBed(var6);
      float var9 = 0.18131869F * 2.7575758F;
      float var10 = 1.0F;
      float var11 = 0.63589746F * 1.2580645F;
      float var12 = 0.45542172F * 1.3174603F;
      int var13 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
      var5.setBrightness(var13);
      var5.setColorOpaque_F(var9, var9, var9);
      IIcon var14 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 0);
      if (this.overrideBlockTexture != null) {
         var14 = this.overrideBlockTexture;
      }

      double var15 = (double)var14.method_313();
      double var17 = (double)var14.method_311();
      double var19 = (double)var14.method_310();
      double var21 = (double)var14.method_312();
      double var23 = (double)par2 + this.renderMinX;
      double var25 = (double)par2 + this.renderMaxX;
      double var27 = (double)par3 + this.renderMinY + 0.16500000157356265 * 1.1363636F;
      double var29 = (double)par4 + this.renderMinZ;
      double var31 = (double)par4 + this.renderMaxZ;
      var5.addVertexWithUV(var23, var27, var31, var15, var21);
      var5.addVertexWithUV(var23, var27, var29, var15, var19);
      var5.addVertexWithUV(var25, var27, var29, var17, var19);
      var5.addVertexWithUV(var25, var27, var31, var17, var21);
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4));
      var5.setColorOpaque_F(var10, var10, var10);
      var14 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 1);
      if (this.overrideBlockTexture != null) {
         var14 = this.overrideBlockTexture;
      }

      var15 = (double)var14.method_313();
      var17 = (double)var14.method_311();
      var19 = (double)var14.method_310();
      var21 = (double)var14.method_312();
      var23 = var15;
      var25 = var17;
      var27 = var19;
      var29 = var19;
      var31 = var15;
      double var33 = var17;
      double var35 = var21;
      double var37 = var21;
      if (var7 == 0) {
         var25 = var15;
         var27 = var21;
         var31 = var17;
         var37 = var19;
      } else if (var7 == 2) {
         var23 = var17;
         var29 = var21;
         var33 = var15;
         var35 = var19;
      } else if (var7 == 3) {
         var23 = var17;
         var29 = var21;
         var33 = var15;
         var35 = var19;
         var25 = var15;
         var27 = var21;
         var31 = var17;
         var37 = var19;
      }

      double var39 = (double)par2 + this.renderMinX;
      double var41 = (double)par2 + this.renderMaxX;
      double var43 = (double)par3 + this.renderMaxY;
      double var45 = (double)par4 + this.renderMinZ;
      double var47 = (double)par4 + this.renderMaxZ;
      var5.addVertexWithUV(var41, var43, var47, var31, var35);
      var5.addVertexWithUV(var41, var43, var45, var23, var27);
      var5.addVertexWithUV(var39, var43, var45, var25, var29);
      var5.addVertexWithUV(var39, var43, var47, var33, var37);
      int var49 = Direction.directionToFacing[var7];
      if (var8) {
         var49 = Direction.directionToFacing[Direction.rotateOpposite[var7]];
      }

      byte var50 = 4;
      switch (var7) {
         case 0:
            var50 = 5;
            break;
         case 1:
            var50 = 3;
         case 2:
         default:
            break;
         case 3:
            var50 = 2;
      }

      if (var49 != 2 && (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3, par4 - 1, 2))) {
         var5.setBrightness(this.renderMinZ > 0.0 ? var13 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1));
         var5.setColorOpaque_F(var11, var11, var11);
         this.flipTexture = var50 == 2;
         this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 2));
      }

      if (var49 != 3 && (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3, par4 + 1, 3))) {
         var5.setBrightness(this.renderMaxZ < 1.0 ? var13 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1));
         var5.setColorOpaque_F(var11, var11, var11);
         this.flipTexture = var50 == 3;
         this.renderFaceZPos(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 3));
      }

      if (var49 != 4 && (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2 - 1, par3, par4, 4))) {
         var5.setBrightness(this.renderMinZ > 0.0 ? var13 : par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4));
         var5.setColorOpaque_F(var12, var12, var12);
         this.flipTexture = var50 == 4;
         this.renderFaceXNeg(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 4));
      }

      if (var49 != 5 && (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2 + 1, par3, par4, 5))) {
         var5.setBrightness(this.renderMaxZ < 1.0 ? var13 : par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4));
         var5.setColorOpaque_F(var12, var12, var12);
         this.flipTexture = var50 == 5;
         this.renderFaceXPos(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 5));
      }

      this.flipTexture = false;
      return true;
   }

   public boolean renderBlockBrewingStand(BlockBrewingStand par1, int par2, int par3, int par4) {
      this.setRenderBounds(
         2.5454545F * 0.17187500292701385,
         0.0,
         0.11111111F * 3.937499970663339,
         0.42032968134224236 * 1.3382353F,
         0.7619048F * 1.148437478608685,
         0.060267859195568194 * 9.333333F
      );
      this.renderStandardBlock(par1, par2, par3, par4);
      this.setOverrideBlockTexture(par1.getIconBrewingStandBase());
      this.renderAllFaces = true;
      this.setRenderBounds(
         0.8035714422561687 * 0.7F,
         0.0,
         1.1136364F * 0.2806122421672175,
         7.0 * 0.13392857142857142,
         0.09126983919741981 * 1.3695652F,
         0.24367088901750214 * 2.8214285F
      );
      this.renderStandardBlock(par1, par2, par3, par4);
      this.setRenderBounds(
         0.011627906976744186 * 10.75,
         0.0,
         0.06552419335940905 * 0.95384616F,
         0.6029411880976191 * 0.8292683F,
         0.29591838F * 0.4224137818168378,
         0.2985294033911816 * 1.4655173F
      );
      this.renderStandardBlock(par1, par2, par3, par4);
      this.setRenderBounds(
         9.5 * 0.013157894736842105,
         0.0,
         0.7395833F * 0.7605634007135149,
         0.9499999660253537 * 0.5263158F,
         0.4044117604520907 * 0.3090909F,
         1.9791666207904075 * 0.47368422F
      );
      this.renderStandardBlock(par1, par2, par3, par4);
      this.renderAllFaces = false;
      this.clearOverrideBlockTexture();
      Tessellator var5 = Tessellator.instance;
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var6 = par1.colorMultiplier(this.blockAccess, par2, par3, par4);
      float var7 = (float)(var6 >> 16 & 0xFF) / (float)255;
      float var8 = (float)(var6 >> 8 & 0xFF) / (float)255;
      float var9 = (float)(var6 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var10 = (var7 * (float)30 + var8 * (float)59 + var9 * (float)11) / (float)100;
         float var11 = (var7 * (float)30 + var8 * (float)70) / (float)100;
         float var12 = (var7 * (float)30 + var9 * (float)70) / (float)100;
         var7 = var10;
         var8 = var11;
         var9 = var12;
      }

      var5.setColorOpaque_F(var7, var8, var9);
      IIcon var31 = this.getBlockIconFromSideAndMetadata(par1, 0, 0);
      if (this.hasOverrideBlockTexture()) {
         var31 = this.overrideBlockTexture;
      }

      if (Config.method_414() && this.overrideBlockTexture == null) {
         var31 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, -1, var31);
      }

      double var32 = (double)var31.method_310();
      double var13 = (double)var31.method_312();
      int var15 = this.blockAccess.getBlockMetadata(par2, par3, par4);

      for (int var16 = 0; var16 < 3; var16++) {
         double var17 = (double)var16 * 2.1086957F * 1.4898273780565465 * (double)2 / (double)3 + 3.0 * (Math.PI / 6);
         double var19 = (double)var31.getInterpolatedU((double)8);
         double var21 = (double)var31.method_311();
         if ((var15 & 1 << var16) != 0) {
            var21 = (double)var31.method_313();
         }

         double var23 = (double)par2 + 2.374999982304871 * 0.21052632F;
         double var25 = (double)par2 + 0.57575756F * 0.8684210717017635 + Math.sin(var17) * (double)8 / (double)16;
         double var27 = (double)par4 + 0.6129032352340334 * 0.81578946F;
         double var29 = (double)par4 + 1.3650794F * 0.3662790596130543 + Math.cos(var17) * (double)8 / (double)16;
         var5.addVertexWithUV(var23, (double)(par3 + 1), var27, var19, var32);
         var5.addVertexWithUV(var23, (double)(par3 + 0), var27, var19, var13);
         var5.addVertexWithUV(var25, (double)(par3 + 0), var29, var21, var13);
         var5.addVertexWithUV(var25, (double)(par3 + 1), var29, var21, var32);
         var5.addVertexWithUV(var25, (double)(par3 + 1), var29, var21, var32);
         var5.addVertexWithUV(var25, (double)(par3 + 0), var29, var21, var13);
         var5.addVertexWithUV(var23, (double)(par3 + 0), var27, var19, var13);
         var5.addVertexWithUV(var23, (double)(par3 + 1), var27, var19, var32);
      }

      par1.setBlockBoundsForItemRender();
      return true;
   }

   public boolean renderBlockCauldron(BlockCauldron par1, int par2, int par3, int par4) {
      this.renderStandardBlock(par1, par2, par3, par4);
      Tessellator var5 = Tessellator.instance;
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var6 = par1.colorMultiplier(this.blockAccess, par2, par3, par4);
      float var7 = (float)(var6 >> 16 & 0xFF) / (float)255;
      float var8 = (float)(var6 >> 8 & 0xFF) / (float)255;
      float var9 = (float)(var6 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var11 = (var7 * (float)30 + var8 * (float)59 + var9 * (float)11) / (float)100;
         float var10 = (var7 * (float)30 + var8 * (float)70) / (float)100;
         float var12 = (var7 * (float)30 + var9 * (float)70) / (float)100;
         var7 = var11;
         var8 = var10;
         var9 = var12;
      }

      var5.setColorOpaque_F(var7, var8, var9);
      IIcon var20 = par1.getBlockTextureFromSide(2);
      float var19 = 0.14333333F * 0.872093F;
      this.renderFaceXPos(par1, (double)((float)par2 - 1.0F + var19), (double)par3, (double)par4, var20);
      this.renderFaceXNeg(par1, (double)((float)par2 + 1.0F - var19), (double)par3, (double)par4, var20);
      this.renderFaceZPos(par1, (double)par2, (double)par3, (double)((float)par4 - 1.0F + var19), var20);
      this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)((float)par4 + 1.0F - var19), var20);
      IIcon var21 = BlockCauldron.getCauldronIcon("inner");
      this.renderFaceYPos(par1, (double)par2, (double)((float)par3 - 1.0F + 0.011363637F * 22.0F), (double)par4, var21);
      this.renderFaceYNeg(par1, (double)par2, (double)((float)par3 + 1.0F - 0.35897437F * 2.0892856F), (double)par4, var21);
      int var13 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      if (var13 > 0) {
         IIcon var14 = BlockLiquid.getLiquidIcon("water_still");
         int var15 = CustomColorizer.getFluidColor(Blocks.water, this.blockAccess, par2, par3, par4);
         float var16 = (float)(var15 >> 16 & 0xFF) / (float)255;
         float var17 = (float)(var15 >> 8 & 0xFF) / (float)255;
         float var18 = (float)(var15 & 0xFF) / (float)255;
         var5.setColorOpaque_F(var16, var17, var18);
         this.renderFaceYPos(par1, (double)par2, (double)((float)par3 - 1.0F + BlockCauldron.getRenderLiquidLevel(var13)), (double)par4, var14);
      }

      return true;
   }

   public boolean renderBlockFlowerpot(BlockFlowerPot par1, int par2, int par3, int par4) {
      this.renderStandardBlock(par1, par2, par3, par4);
      Tessellator var5 = Tessellator.instance;
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var6 = par1.colorMultiplier(this.blockAccess, par2, par3, par4);
      IIcon var7 = this.getBlockIconFromSide(par1, 0);
      float var8 = (float)(var6 >> 16 & 0xFF) / (float)255;
      float var9 = (float)(var6 >> 8 & 0xFF) / (float)255;
      float var10 = (float)(var6 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var11 = (var8 * (float)30 + var9 * (float)59 + var10 * (float)11) / (float)100;
         float var12 = (var8 * (float)30 + var9 * (float)70) / (float)100;
         float var13 = (var8 * (float)30 + var10 * (float)70) / (float)100;
         var8 = var11;
         var9 = var12;
         var10 = var13;
      }

      var5.setColorOpaque_F(var8, var9, var10);
      float var25 = 0.034537036F * 5.4F;
      this.renderFaceXPos(par1, (double)((float)par2 - 0.82894737F * 0.6031746F + var25), (double)par3, (double)par4, var7);
      this.renderFaceXNeg(par1, (double)((float)par2 + 0.60714287F * 0.8235294F - var25), (double)par3, (double)par4, var7);
      this.renderFaceZPos(par1, (double)par2, (double)par3, (double)((float)par4 - 1.9200001F * 0.26041666F + var25), var7);
      this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)((float)par4 + 24.0F * 0.020833334F - var25), var7);
      this.renderFaceYPos(
         par1, (double)par2, (double)((float)par3 - 0.59740263F * 0.8369565F + var25 + 1.1285714F * 0.16613925F), (double)par4, this.getBlockIcon(Blocks.dirt)
      );
      TileEntity var26 = this.blockAccess.getTileEntity(par2, par3, par4);
      if (var26 != null && var26 instanceof TileEntityFlowerPot) {
         Item var27 = ((TileEntityFlowerPot)var26).getFlowerPotItem();
         int var14 = ((TileEntityFlowerPot)var26).getFlowerPotData();
         if (var27 instanceof ItemBlock) {
            Block var15 = Block.getBlockFromItem(var27);
            int var16 = var15.getRenderType();
            float var17 = 0.0F;
            float var18 = (float)4;
            float var19 = 0.0F;
            var5.addTranslation(var17 / (float)16, var18 / (float)16, var19 / (float)16);
            var6 = var15.colorMultiplier(this.blockAccess, par2, par3, par4);
            if (var6 != 16777215) {
               var8 = (float)(var6 >> 16 & 0xFF) / (float)255;
               var9 = (float)(var6 >> 8 & 0xFF) / (float)255;
               var10 = (float)(var6 & 0xFF) / (float)255;
               var5.setColorOpaque_F(var8, var9, var10);
            }

            if (var16 == 1) {
               this.drawCrossedSquares(this.getBlockIconFromSideAndMetadata(var15, 0, var14), (double)par2, (double)par3, (double)par4, 0.23188406F * 3.234375F);
            } else if (var16 == 13) {
               this.renderAllFaces = true;
               float var20 = 0.70886075F * 0.17633928F;
               this.setRenderBounds(
                  (double)(0.462766F * 1.0804597F - var20),
                  0.0,
                  (double)(0.8F * 0.625F - var20),
                  (double)(6.266667F * 0.07978723F + var20),
                  1.031249969266356 * 0.24242425F,
                  (double)(0.8979592F * 0.5568182F + var20)
               );
               this.renderStandardBlock(var15, par2, par3, par4);
               this.setRenderBounds(
                  (double)(1.5769231F * 0.31707317F - var20),
                  1.7941177F * 0.13934425902731867,
                  (double)(7.4999995F * 0.06666667F - var20),
                  (double)(0.16666667F * 3.0F + var20),
                  0.511627895629619 * 0.97727275F,
                  (double)(0.71428573F * 0.7F + var20)
               );
               this.renderStandardBlock(var15, par2, par3, par4);
               this.setRenderBounds(
                  (double)(0.120967746F * 4.133333F - var20),
                  1.2903226203402434 * 0.3875F,
                  (double)(1.8636363F * 0.2682927F - var20),
                  (double)(0.22727272F * 2.2F + var20),
                  1.234375 * 0.6075949367088608,
                  (double)(0.37096775F * 1.3478261F + var20)
               );
               this.renderStandardBlock(var15, par2, par3, par4);
               this.renderAllFaces = false;
               this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            }

            var5.addTranslation(-var17 / (float)16, -var18 / (float)16, -var19 / (float)16);
         }
      }

      if (Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
         this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
      }

      return true;
   }

   public boolean renderBlockAnvil(BlockAnvil par1, int par2, int par3, int par4) {
      return this.renderBlockAnvilMetadata(par1, par2, par3, par4, this.blockAccess.getBlockMetadata(par2, par3, par4));
   }

   public boolean renderBlockAnvilMetadata(BlockAnvil par1, int par2, int par3, int par4, int par5) {
      Tessellator var6 = Tessellator.instance;
      var6.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var7 = par1.colorMultiplier(this.blockAccess, par2, par3, par4);
      float var8 = (float)(var7 >> 16 & 0xFF) / (float)255;
      float var9 = (float)(var7 >> 8 & 0xFF) / (float)255;
      float var10 = (float)(var7 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var11 = (var8 * (float)30 + var9 * (float)59 + var10 * (float)11) / (float)100;
         float var12 = (var8 * (float)30 + var9 * (float)70) / (float)100;
         float var13 = (var8 * (float)30 + var10 * (float)70) / (float)100;
         var8 = var11;
         var9 = var12;
         var10 = var13;
      }

      var6.setColorOpaque_F(var8, var9, var10);
      return this.renderBlockAnvilOrient(par1, par2, par3, par4, par5, false);
   }

   public boolean renderBlockAnvilOrient(BlockAnvil par1, int par2, int par3, int par4, int par5, boolean par6) {
      int var7 = par6 ? 0 : par5 & 3;
      boolean var8 = false;
      float var9 = 0.0F;
      switch (var7) {
         case 0:
            this.uvRotateSouth = 2;
            this.uvRotateNorth = 1;
            this.uvRotateTop = 3;
            this.uvRotateBottom = 3;
            break;
         case 1:
            this.uvRotateEast = 1;
            this.uvRotateWest = 2;
            this.uvRotateTop = 2;
            this.uvRotateBottom = 1;
            var8 = true;
            break;
         case 2:
            this.uvRotateSouth = 1;
            this.uvRotateNorth = 2;
            break;
         case 3:
            this.uvRotateEast = 2;
            this.uvRotateWest = 1;
            this.uvRotateTop = 1;
            this.uvRotateBottom = 2;
            var8 = true;
      }

      var9 = this.renderBlockAnvilRotate(
         par1, par2, par3, par4, 0, var9, 1.3030303F * 0.57558143F, 2.1666667F * 0.11538461F, 0.80232555F * 0.9347826F, var8, par6, par5
      );
      var9 = this.renderBlockAnvilRotate(
         par1, par2, par3, par4, 1, var9, 0.35714287F * 1.4F, 0.086111106F * 0.7258065F, 0.77011496F * 0.8115671F, var8, par6, par5
      );
      var9 = this.renderBlockAnvilRotate(
         par1, par2, par3, par4, 2, var9, 0.57746476F * 0.43292686F, 0.67471594F * 0.4631579F, 1.4772727F * 0.33846155F, var8, par6, par5
      );
      this.renderBlockAnvilRotate(par1, par2, par3, par4, 3, var9, 5.2222223F * 0.11968085F, 1.6041666F * 0.23376624F, 1.0F, var8, par6, par5);
      this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      this.uvRotateEast = 0;
      this.uvRotateWest = 0;
      this.uvRotateSouth = 0;
      this.uvRotateNorth = 0;
      this.uvRotateTop = 0;
      this.uvRotateBottom = 0;
      return true;
   }

   public float renderBlockAnvilRotate(
      BlockAnvil par1, int par2, int par3, int par4, int par5, float par6, float par7, float par8, float par9, boolean par10, boolean par11, int par12
   ) {
      if (par10) {
         float var13 = par7;
         par7 = par9;
         par9 = var13;
      }

      par7 /= 2.0F;
      par9 /= 2.0F;
      par1.anvilRenderSide = par5;
      this.setRenderBounds(
         (double)(0.52816904F * 0.94666666F - par7),
         (double)par6,
         (double)(1.5135136F * 0.33035713F - par9),
         (double)(0.38043478F * 1.3142858F + par7),
         (double)(par6 + par8),
         (double)(0.17391305F * 2.875F + par9)
      );
      if (par11) {
         Tessellator var16 = Tessellator.instance;
         var16.startDrawingQuads();
         var16.setNormal(0.0F, (float)-1, 0.0F);
         this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 0, par12));
         var16.draw();
         var16.startDrawingQuads();
         var16.setNormal(0.0F, 1.0F, 0.0F);
         this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 1, par12));
         var16.draw();
         var16.startDrawingQuads();
         var16.setNormal(0.0F, 0.0F, (float)-1);
         this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 2, par12));
         var16.draw();
         var16.startDrawingQuads();
         var16.setNormal(0.0F, 0.0F, 1.0F);
         this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 3, par12));
         var16.draw();
         var16.startDrawingQuads();
         var16.setNormal((float)-1, 0.0F, 0.0F);
         this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 4, par12));
         var16.draw();
         var16.startDrawingQuads();
         var16.setNormal(1.0F, 0.0F, 0.0F);
         this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 5, par12));
         var16.draw();
      } else {
         this.renderStandardBlock(par1, par2, par3, par4);
      }

      return par6 + par8;
   }

   public boolean renderBlockTorch(Block par1, int par2, int par3, int par4) {
      int var5 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      Tessellator var6 = Tessellator.instance;
      var6.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var6.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      double var7 = 0.1150000054836275 * 3.4782608F;
      double var9 = 1.0999999672174463 * 0.45454547F - var7;
      double var11 = 1.3809524F * 0.14482759074634668;
      if (var5 == 1) {
         this.renderTorchAtAngle(par1, (double)par2 - var9, (double)par3 + var11, (double)par4, -var7, 0.0, 0);
      } else if (var5 == 2) {
         this.renderTorchAtAngle(par1, (double)par2 + var9, (double)par3 + var11, (double)par4, var7, 0.0, 0);
      } else if (var5 == 3) {
         this.renderTorchAtAngle(par1, (double)par2, (double)par3 + var11, (double)par4 - var9, 0.0, -var7, 0);
      } else if (var5 == 4) {
         this.renderTorchAtAngle(par1, (double)par2, (double)par3 + var11, (double)par4 + var9, 0.0, var7, 0);
      } else {
         this.renderTorchAtAngle(par1, (double)par2, (double)par3, (double)par4, 0.0, 0.0, 0);
         if (par1 != Blocks.torch && Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
            this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
         }
      }

      return true;
   }

   public boolean renderBlockRepeater(BlockRedstoneRepeater par1, int par2, int par3, int par4) {
      int var5 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      int var6 = var5 & 3;
      int var7 = (var5 & 12) >> 2;
      Tessellator var8 = Tessellator.instance;
      var8.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var8.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      double var9 = -0.07211538726056126 * 2.6F;
      boolean var11 = par1.func_149910_g(this.blockAccess, par2, par3, par4, var5);
      double var12 = 0.0;
      double var14 = 0.0;
      double var16 = 0.0;
      double var18 = 0.0;
      switch (var6) {
         case 0:
            var18 = -0.20833333333333334 * 1.5;
            var14 = BlockRedstoneRepeater.repeaterTorchOffset[var7];
            break;
         case 1:
            var16 = 0.48F * 0.6510416812185822;
            var12 = -BlockRedstoneRepeater.repeaterTorchOffset[var7];
            break;
         case 2:
            var18 = 0.21794872F * 1.4338235168437439;
            var14 = -BlockRedstoneRepeater.repeaterTorchOffset[var7];
            break;
         case 3:
            var16 = -1.9687499325256819 * 0.15873016F;
            var12 = BlockRedstoneRepeater.repeaterTorchOffset[var7];
      }

      if (!var11) {
         this.renderTorchAtAngle(par1, (double)par2 + var12, (double)par3 + var9, (double)par4 + var14, 0.0, 0.0, 0);
      } else {
         IIcon var20 = this.getBlockIcon(Blocks.bedrock);
         this.setOverrideBlockTexture(var20);
         float var21 = 2.0F;
         float var22 = (float)14;
         float var23 = (float)7;
         float var24 = (float)9;
         switch (var6) {
            case 1:
            case 3:
               var21 = (float)7;
               var22 = (float)9;
               var23 = 2.0F;
               var24 = (float)14;
            case 0:
            case 2:
            default:
               this.setRenderBounds(
                  (double)(var21 / (float)16 + (float)var12),
                  0.25 * 0.5,
                  (double)(var23 / (float)16 + (float)var14),
                  (double)(var22 / (float)16 + (float)var12),
                  2.0 * 0.125,
                  (double)(var24 / (float)16 + (float)var14)
               );
               double var25 = (double)var20.getInterpolatedU((double)var21);
               double var27 = (double)var20.getInterpolatedV((double)var23);
               double var29 = (double)var20.getInterpolatedU((double)var22);
               double var31 = (double)var20.getInterpolatedV((double)var24);
               var8.addVertexWithUV(
                  (double)((float)par2 + var21 / (float)16) + var12,
                  (double)((float)par3 + 1.4333333F * 0.17441861F),
                  (double)((float)par4 + var23 / (float)16) + var14,
                  var25,
                  var27
               );
               var8.addVertexWithUV(
                  (double)((float)par2 + var21 / (float)16) + var12,
                  (double)((float)par3 + 1.4166666F * 0.1764706F),
                  (double)((float)par4 + var24 / (float)16) + var14,
                  var25,
                  var31
               );
               var8.addVertexWithUV(
                  (double)((float)par2 + var22 / (float)16) + var12,
                  (double)((float)par3 + 0.25842696F * 0.9673913F),
                  (double)((float)par4 + var24 / (float)16) + var14,
                  var29,
                  var31
               );
               var8.addVertexWithUV(
                  (double)((float)par2 + var22 / (float)16) + var12,
                  (double)((float)par3 + 1.9210526F * 0.130137F),
                  (double)((float)par4 + var23 / (float)16) + var14,
                  var29,
                  var27
               );
               this.renderStandardBlock(par1, par2, par3, par4);
               this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 0.12195122234882314 * 1.025F, 1.0);
               this.clearOverrideBlockTexture();
         }
      }

      var8.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var8.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      this.renderTorchAtAngle(par1, (double)par2 + var16, (double)par3 + var9, (double)par4 + var18, 0.0, 0.0, 0);
      this.renderBlockRedstoneDiode(par1, par2, par3, par4);
      return true;
   }

   public boolean renderBlockRedstoneComparator(BlockRedstoneComparator par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      int var7 = var6 & 3;
      double var8 = 0.0;
      double var10 = -0.18313952980652715 * 1.0238096F;
      double var12 = 0.0;
      double var14 = 0.0;
      double var16 = 0.0;
      IIcon var18;
      if (par1.func_149969_d(var6)) {
         var18 = Blocks.redstone_torch.getBlockTextureFromSide(0);
      } else {
         var10 -= 0.14035088F * 1.33593749004649;
         var18 = Blocks.unlit_redstone_torch.getBlockTextureFromSide(0);
      }

      switch (var7) {
         case 0:
            var12 = -0.11003521459309797 * 2.84F;
            var16 = 1.0;
            break;
         case 1:
            var8 = 0.4827586F * 0.6473214409732243;
            var14 = (double)-1;
            break;
         case 2:
            var12 = 0.6530612F * 0.4785156348043531;
            var16 = (double)-1;
            break;
         case 3:
            var8 = 0.85714287F * -0.36458332971152335;
            var14 = 1.0;
      }

      this.renderTorchAtAngle(
         par1,
         (double)par2 + 0.16369047897810843 * 1.5272727F * var14 + 0.21366279099384405 * 0.877551F * var16,
         (double)((float)par3 - 0.32250002F * 0.5813953F),
         (double)par4 + 0.20639535141207196 * 1.2112676F * var16 + 0.4891304449232857 * 0.38333333F * var14,
         0.0,
         0.0,
         var6
      );
      this.renderTorchAtAngle(
         par1,
         (double)par2 + 0.15384615384615385 * 1.625 * var14 + 0.069767445F * -2.6874998665104375 * var16,
         (double)((float)par3 - 0.31793478F * 0.5897436F),
         (double)par4 + 0.041666666666666664 * 6.0 * var16 + 0.1F * -1.8749999720603232 * var14,
         0.0,
         0.0,
         var6
      );
      this.setOverrideBlockTexture(var18);
      this.renderTorchAtAngle(par1, (double)par2 + var8, (double)par3 + var10, (double)par4 + var12, 0.0, 0.0, var6);
      this.clearOverrideBlockTexture();
      this.renderBlockRedstoneDiodeMetadata(par1, par2, par3, par4, var7);
      return true;
   }

   public boolean renderBlockRedstoneDiode(BlockRedstoneDiode par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      this.renderBlockRedstoneDiodeMetadata(par1, par2, par3, par4, this.blockAccess.getBlockMetadata(par2, par3, par4) & 3);
      return true;
   }

   public void renderBlockRedstoneDiodeMetadata(BlockRedstoneDiode par1, int par2, int par3, int par4, int par5) {
      this.renderStandardBlock(par1, par2, par3, par4);
      Tessellator var6 = Tessellator.instance;
      var6.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var6.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      int var7 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      IIcon var8 = this.getBlockIconFromSideAndMetadata(par1, 1, var7);
      double var9 = (double)var8.method_313();
      double var11 = (double)var8.method_311();
      double var13 = (double)var8.method_310();
      double var15 = (double)var8.method_312();
      double var17 = 0.006097560975609756 * 20.5;
      double var19 = (double)(par2 + 1);
      double var21 = (double)(par2 + 1);
      double var23 = (double)(par2 + 0);
      double var25 = (double)(par2 + 0);
      double var27 = (double)(par4 + 0);
      double var29 = (double)(par4 + 1);
      double var31 = (double)(par4 + 1);
      double var33 = (double)(par4 + 0);
      double var35 = (double)par3 + var17;
      if (par5 == 2) {
         var19 = var21 = (double)(par2 + 0);
         var23 = var25 = (double)(par2 + 1);
         var27 = var33 = (double)(par4 + 1);
         var29 = var31 = (double)(par4 + 0);
      } else if (par5 == 3) {
         var19 = var25 = (double)(par2 + 0);
         var21 = var23 = (double)(par2 + 1);
         var27 = var29 = (double)(par4 + 0);
         var31 = var33 = (double)(par4 + 1);
      } else if (par5 == 1) {
         var19 = var25 = (double)(par2 + 1);
         var21 = var23 = (double)(par2 + 0);
         var27 = var29 = (double)(par4 + 1);
         var31 = var33 = (double)(par4 + 0);
      }

      var6.addVertexWithUV(var25, var35, var33, var9, var13);
      var6.addVertexWithUV(var23, var35, var31, var9, var15);
      var6.addVertexWithUV(var21, var35, var29, var11, var15);
      var6.addVertexWithUV(var19, var35, var27, var11, var13);
   }

   public void renderPistonBaseAllFaces(Block par1, int par2, int par3, int par4) {
      this.renderAllFaces = true;
      this.renderPistonBase(par1, par2, par3, par4, true);
      this.renderAllFaces = false;
   }

   public boolean renderPistonBase(Block par1, int par2, int par3, int par4, boolean par5) {
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      boolean var7 = par5 || (var6 & 8) != 0;
      int var8 = BlockPistonBase.getPistonOrientation(var6);
      float var9 = 0.25625F * 0.9756098F;
      if (var7) {
         switch (var8) {
            case 0:
               this.uvRotateEast = 3;
               this.uvRotateWest = 3;
               this.uvRotateSouth = 3;
               this.uvRotateNorth = 3;
               this.setRenderBounds(0.0, 4.0666666F * 0.06147541079717247, 0.0, 1.0, 1.0, 1.0);
               break;
            case 1:
               this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 0.6379310589577544 * 1.1756756F, 1.0);
               break;
            case 2:
               this.uvRotateSouth = 1;
               this.uvRotateNorth = 2;
               this.setRenderBounds(0.0, 0.0, 4.1764708F * 0.0598591525174872, 1.0, 1.0, 1.0);
               break;
            case 3:
               this.uvRotateSouth = 2;
               this.uvRotateNorth = 1;
               this.uvRotateTop = 3;
               this.uvRotateBottom = 3;
               this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 0.20604395010580479 * 3.64F);
               break;
            case 4:
               this.uvRotateEast = 1;
               this.uvRotateWest = 2;
               this.uvRotateTop = 2;
               this.uvRotateBottom = 1;
               this.setRenderBounds(0.056451615508215605 * 4.428571F, 0.0, 0.0, 1.0, 1.0, 1.0);
               break;
            case 5:
               this.uvRotateEast = 2;
               this.uvRotateWest = 1;
               this.uvRotateTop = 1;
               this.uvRotateBottom = 2;
               this.setRenderBounds(0.0, 0.0, 0.0, 1.0 * 0.75, 1.0, 1.0);
         }

         ((BlockPistonBase)par1)
            .func_150070_b(
               (float)this.renderMinX, (float)this.renderMinY, (float)this.renderMinZ, (float)this.renderMaxX, (float)this.renderMaxY, (float)this.renderMaxZ
            );
         this.renderStandardBlock(par1, par2, par3, par4);
         this.uvRotateEast = 0;
         this.uvRotateWest = 0;
         this.uvRotateSouth = 0;
         this.uvRotateNorth = 0;
         this.uvRotateTop = 0;
         this.uvRotateBottom = 0;
         this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
         ((BlockPistonBase)par1)
            .func_150070_b(
               (float)this.renderMinX, (float)this.renderMinY, (float)this.renderMinZ, (float)this.renderMaxX, (float)this.renderMaxY, (float)this.renderMaxZ
            );
      } else {
         switch (var8) {
            case 0:
               this.uvRotateEast = 3;
               this.uvRotateWest = 3;
               this.uvRotateSouth = 3;
               this.uvRotateNorth = 3;
            case 1:
            default:
               break;
            case 2:
               this.uvRotateSouth = 1;
               this.uvRotateNorth = 2;
               break;
            case 3:
               this.uvRotateSouth = 2;
               this.uvRotateNorth = 1;
               this.uvRotateTop = 3;
               this.uvRotateBottom = 3;
               break;
            case 4:
               this.uvRotateEast = 1;
               this.uvRotateWest = 2;
               this.uvRotateTop = 2;
               this.uvRotateBottom = 1;
               break;
            case 5:
               this.uvRotateEast = 2;
               this.uvRotateWest = 1;
               this.uvRotateTop = 1;
               this.uvRotateBottom = 2;
         }

         this.renderStandardBlock(par1, par2, par3, par4);
         this.uvRotateEast = 0;
         this.uvRotateWest = 0;
         this.uvRotateSouth = 0;
         this.uvRotateNorth = 0;
         this.uvRotateTop = 0;
         this.uvRotateBottom = 0;
      }

      return true;
   }

   public void renderPistonRodUD(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
      IIcon var16 = BlockPistonBase.getPistonBaseIcon("piston_side");
      if (this.hasOverrideBlockTexture()) {
         var16 = this.overrideBlockTexture;
      }

      Tessellator var17 = Tessellator.instance;
      double var18 = (double)var16.method_313();
      double var20 = (double)var16.method_310();
      double var22 = (double)var16.getInterpolatedU(var14);
      double var24 = (double)var16.getInterpolatedV((double)4);
      var17.setColorOpaque_F(var13, var13, var13);
      var17.addVertexWithUV(var1, var7, var9, var22, var20);
      var17.addVertexWithUV(var1, var5, var9, var18, var20);
      var17.addVertexWithUV(var3, var5, var11, var18, var24);
      var17.addVertexWithUV(var3, var7, var11, var22, var24);
   }

   public void renderPistonRodSN(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
      IIcon var16 = BlockPistonBase.getPistonBaseIcon("piston_side");
      if (this.hasOverrideBlockTexture()) {
         var16 = this.overrideBlockTexture;
      }

      Tessellator var17 = Tessellator.instance;
      double var18 = (double)var16.method_313();
      double var20 = (double)var16.method_310();
      double var22 = (double)var16.getInterpolatedU(var14);
      double var24 = (double)var16.getInterpolatedV((double)4);
      var17.setColorOpaque_F(var13, var13, var13);
      var17.addVertexWithUV(var1, var5, var11, var22, var20);
      var17.addVertexWithUV(var1, var5, var9, var18, var20);
      var17.addVertexWithUV(var3, var7, var9, var18, var24);
      var17.addVertexWithUV(var3, var7, var11, var22, var24);
   }

   public void renderPistonRodEW(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
      IIcon var16 = BlockPistonBase.getPistonBaseIcon("piston_side");
      if (this.hasOverrideBlockTexture()) {
         var16 = this.overrideBlockTexture;
      }

      Tessellator var17 = Tessellator.instance;
      double var18 = (double)var16.method_313();
      double var20 = (double)var16.method_310();
      double var22 = (double)var16.getInterpolatedU(var14);
      double var24 = (double)var16.getInterpolatedV((double)4);
      var17.setColorOpaque_F(var13, var13, var13);
      var17.addVertexWithUV(var3, var5, var9, var22, var20);
      var17.addVertexWithUV(var1, var5, var9, var18, var20);
      var17.addVertexWithUV(var1, var7, var11, var18, var24);
      var17.addVertexWithUV(var3, var7, var11, var22, var24);
   }

   public void renderPistonExtensionAllFaces(Block par1, int par2, int par3, int par4, boolean par5) {
      this.renderAllFaces = true;
      this.renderPistonExtension(par1, par2, par3, par4, par5);
      this.renderAllFaces = false;
   }

   public boolean renderPistonExtension(Block par1, int par2, int par3, int par4, boolean par5) {
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      int var7 = BlockPistonExtension.getDirectionMeta(var6);
      float var8 = 3.2666667F * 0.07653061F;
      float var9 = 0.45535713F * 0.8235294F;
      float var10 = 0.530303F * 1.1785715F;
      float var11 = par5 ? 1.0F : 0.17F * 2.9411764F;
      double var12 = par5 ? (double)16 : (double)8;
      switch (var7) {
         case 0:
            this.uvRotateEast = 3;
            this.uvRotateWest = 3;
            this.uvRotateSouth = 3;
            this.uvRotateNorth = 3;
            this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0 * 0.25, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.renderPistonRodUD(
               (double)((float)par2 + 0.31960228F * 1.1733333F),
               (double)((float)par2 + 0.33333334F * 1.875F),
               (double)((float)par3 + 0.11111111F * 2.25F),
               (double)((float)par3 + 0.17091838F * 1.4626865F + var11),
               (double)((float)par4 + 0.88235295F * 0.7083333F),
               (double)((float)par4 + 0.28273812F * 2.2105262F),
               0.52063495F * 1.5365853F,
               var12
            );
            this.renderPistonRodUD(
               (double)((float)par2 + 6.09375F * 0.102564104F),
               (double)((float)par2 + 0.88392854F * 0.42424244F),
               (double)((float)par3 + 0.35714287F * 0.7F),
               (double)((float)par3 + 0.11890244F * 2.102564F + var11),
               (double)((float)par4 + 2.4375F * 0.15384616F),
               (double)((float)par4 + 0.15384616F * 2.4375F),
               0.46185568F * 1.7321428F,
               var12
            );
            this.renderPistonRodUD(
               (double)((float)par2 + 0.09107143F * 4.117647F),
               (double)((float)par2 + 9.625F * 0.038961038F),
               (double)((float)par3 + 0.39784947F * 0.6283784F),
               (double)((float)par3 + 0.2242268F * 1.1149426F + var11),
               (double)((float)par4 + 0.1875F * 2.0F),
               (double)((float)par4 + 0.5714286F * 1.09375F),
               0.78688526F * 0.7625F,
               var12
            );
            this.renderPistonRodUD(
               (double)((float)par2 + 0.17361112F * 3.6F),
               (double)((float)par2 + 0.2F * 3.125F),
               (double)((float)par3 + 6.0F * 0.041666668F),
               (double)((float)par3 + 0.16666667F * 1.5F + var11),
               (double)((float)par4 + 1.002907F * 0.6231884F),
               (double)((float)par4 + 0.8142857F * 0.46052632F),
               49.800003F * 0.012048192F,
               var12
            );
            break;
         case 1:
            this.setRenderBounds(0.0, 1.5714285F * 0.47727273761733524, 0.0, 1.0, 1.0, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.renderPistonRodUD(
               (double)((float)par2 + 64.0F * 0.005859375F),
               (double)((float)par2 + 1.0685483F * 0.5849057F),
               (double)((float)par3 - 0.16287878F * 1.5348837F + 1.0F - var11),
               (double)((float)par3 - 0.22941177F * 1.0897436F + 1.0F),
               (double)((float)par4 + 0.93670887F * 0.6672297F),
               (double)((float)par4 + 0.08152174F * 7.6666665F),
               2.6399999F * 0.3030303F,
               var12
            );
            this.renderPistonRodUD(
               (double)((float)par2 + 2.5F * 0.25F),
               (double)((float)par2 + 0.15671642F * 2.392857F),
               (double)((float)par3 - 14.2F * 0.017605634F + 1.0F - var11),
               (double)((float)par3 - 0.15068494F * 1.6590909F + 1.0F),
               (double)((float)par4 + 0.1904762F * 1.96875F),
               (double)((float)par4 + 0.9677419F * 0.38750002F),
               0.12987013F * 6.16F,
               var12
            );
            this.renderPistonRodUD(
               (double)((float)par2 + 0.4050633F * 0.92578125F),
               (double)((float)par2 + 0.031914894F * 11.75F),
               (double)((float)par3 - 0.26785713F * 0.93333334F + 1.0F - var11),
               (double)((float)par3 - 2.8181818F * 0.08870968F + 1.0F),
               (double)((float)par4 + 0.34438777F * 1.0888889F),
               (double)((float)par4 + 0.61170214F * 1.0217391F),
               1.2328767F * 0.4866667F,
               var12
            );
            this.renderPistonRodUD(
               (double)((float)par2 + 1.5F * 0.41666666F),
               (double)((float)par2 + 1.3392857F * 0.46666667F),
               (double)((float)par3 - 1.2786885F * 0.19551282F + 1.0F - var11),
               (double)((float)par3 - 3.235294F * 0.07727273F + 1.0F),
               (double)((float)par4 + 1.7727273F * 0.3525641F),
               (double)((float)par4 + 0.32738096F * 1.1454545F),
               0.4928572F * 1.2173913F,
               var12
            );
            break;
         case 2:
            this.uvRotateSouth = 1;
            this.uvRotateNorth = 2;
            this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.5423728F * 0.1620879182455954);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.renderPistonRodSN(
               (double)((float)par2 + 0.16363636F * 2.2916667F),
               (double)((float)par2 + 0.20430107F * 1.8355263F),
               (double)((float)par3 + 3.1538463F * 0.19817072F),
               (double)((float)par3 + 0.027439024F * 13.666667F),
               (double)((float)par4 + 0.1875F * 1.3333334F),
               (double)((float)par4 + 1.5384616F * 0.1625F + var11),
               0.08888889F * 6.75F,
               var12
            );
            this.renderPistonRodSN(
               (double)((float)par2 + 4.0666666F * 0.15368852F),
               (double)((float)par2 + 0.6923077F * 0.90277773F),
               (double)((float)par3 + 0.06818182F * 5.5F),
               (double)((float)par3 + 2.0869565F * 0.29947916F),
               (double)((float)par4 + 1.5F * 0.16666667F),
               (double)((float)par4 + 1.2068965F * 0.20714286F + var11),
               0.7714286F * 0.7777778F,
               var12
            );
            this.renderPistonRodSN(
               (double)((float)par2 + 0.24444444F * 1.5340909F),
               (double)((float)par2 + 0.6691176F * 0.93406594F),
               (double)((float)par3 + 1.9285715F * 0.19444445F),
               (double)((float)par3 + 2.7878788F * 0.13451087F),
               (double)((float)par4 + 0.43125F * 0.5797101F),
               (double)((float)par4 + 1.4166666F * 0.1764706F + var11),
               10.2F * 0.04901961F,
               var12
            );
            this.renderPistonRodSN(
               (double)((float)par2 + 2.6538463F * 0.23550723F),
               (double)((float)par2 + 0.6862745F * 0.54642856F),
               (double)((float)par3 + 2.125F * 0.29411766F),
               (double)((float)par3 + 6.015625F * 0.103896104F),
               (double)((float)par4 + 0.11688312F * 2.1388888F),
               (double)((float)par4 + 0.078125F * 3.2F + var11),
               1.0F,
               var12
            );
            break;
         case 3:
            this.uvRotateSouth = 2;
            this.uvRotateNorth = 1;
            this.uvRotateTop = 3;
            this.uvRotateBottom = 3;
            this.setRenderBounds(0.0, 0.0, 0.22222222F * 3.3749999748542905, 1.0, 1.0, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.renderPistonRodSN(
               (double)((float)par2 + 0.16304348F * 2.3F),
               (double)((float)par2 + 1.5F * 0.25F),
               (double)((float)par3 + 0.675F * 0.9259259F),
               (double)((float)par3 + 0.4903846F * 0.7647059F),
               (double)((float)par4 - 2.7F * 0.09259259F + 1.0F - var11),
               (double)((float)par4 - 2.5714285F * 0.097222224F + 1.0F),
               0.290625F * 2.064516F,
               var12
            );
            this.renderPistonRodSN(
               (double)((float)par2 + 1.5625F * 0.4F),
               (double)((float)par2 + 3.5F * 0.17857143F),
               (double)((float)par3 + 0.1764706F * 2.125F),
               (double)((float)par3 + 0.99489796F * 0.6282051F),
               (double)((float)par4 - 0.036231883F * 6.9F + 1.0F - var11),
               (double)((float)par4 - 1.8695652F * 0.13372093F + 1.0F),
               0.44230768F * 1.3565218F,
               var12
            );
            this.renderPistonRodSN(
               (double)((float)par2 + 0.546875F * 0.6857143F),
               (double)((float)par2 + 0.8F * 0.78125F),
               (double)((float)par3 + 71.0F * 0.00528169F),
               (double)((float)par3 + 0.51346153F * 0.7303371F),
               (double)((float)par4 - 0.12373737F * 2.0204082F + 1.0F - var11),
               (double)((float)par4 - 1.027027F * 0.24342106F + 1.0F),
               1.109375F * 0.45070422F,
               var12
            );
            this.renderPistonRodSN(
               (double)((float)par2 + 0.7346491F * 0.8507463F),
               (double)((float)par2 + 2.3839285F * 0.15730338F),
               (double)((float)par3 + 1.0416666F * 0.6F),
               (double)((float)par3 + 0.65384614F * 0.9558824F),
               (double)((float)par4 - 0.6440678F * 0.38815787F + 1.0F - var11),
               (double)((float)par4 - 0.6354167F * 0.3934426F + 1.0F),
               1.0F,
               var12
            );
            break;
         case 4:
            this.uvRotateEast = 1;
            this.uvRotateWest = 2;
            this.uvRotateTop = 2;
            this.uvRotateBottom = 1;
            this.setRenderBounds(0.0, 0.0, 0.0, 1.3793104F * 0.1812499967589975, 1.0, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.renderPistonRodEW(
               (double)((float)par2 + 1.2777778F * 0.19565217F),
               (double)((float)par2 + 0.64893615F * 0.38524592F + var11),
               (double)((float)par3 + 0.64F * 0.5859375F),
               (double)((float)par3 + 0.969697F * 0.38671875F),
               (double)((float)par4 + 4.0588236F * 0.1539855F),
               (double)((float)par4 + 0.5808824F * 0.6455696F),
               0.083333336F * 6.0F,
               var12
            );
            this.renderPistonRodEW(
               (double)((float)par2 + 1.4285715F * 0.175F),
               (double)((float)par2 + 0.28703704F * 0.87096775F + var11),
               (double)((float)par3 + 1.8125F * 0.3448276F),
               (double)((float)par3 + 4.111111F * 0.15202703F),
               (double)((float)par4 + 4.546875F * 0.082474224F),
               (double)((float)par4 + 0.95652175F * 0.65340906F),
               1.0F,
               var12
            );
            this.renderPistonRodEW(
               (double)((float)par2 + 0.4469697F * 0.55932206F),
               (double)((float)par2 + 0.87499994F * 0.2857143F + var11),
               (double)((float)par3 + 0.4471154F * 0.83870965F),
               (double)((float)par3 + 0.45238096F * 1.3815789F),
               (double)((float)par4 + 0.8611111F * 0.43548387F),
               (double)((float)par4 + 0.22959183F * 1.6333333F),
               0.8181818F * 0.73333335F,
               var12
            );
            this.renderPistonRodEW(
               (double)((float)par2 + 0.6328125F * 0.39506173F),
               (double)((float)par2 + 1.18F * 0.21186441F + var11),
               (double)((float)par3 + 1.4603175F * 0.42798913F),
               (double)((float)par3 + 0.7894737F * 0.475F),
               (double)((float)par4 + 0.112500004F * 5.5555553F),
               (double)((float)par4 + 2.0F * 0.3125F),
               6.5F * 0.092307694F,
               var12
            );
            break;
         case 5:
            this.uvRotateEast = 2;
            this.uvRotateWest = 1;
            this.uvRotateTop = 1;
            this.uvRotateBottom = 2;
            this.setRenderBounds(0.9358974F * 0.8013698852605821, 0.0, 0.0, 1.0, 1.0, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.renderPistonRodEW(
               (double)((float)par2 - 0.011904762F * 21.0F + 1.0F - var11),
               (double)((float)par2 - 0.04761905F * 5.25F + 1.0F),
               (double)((float)par3 + 0.5816327F * 0.6447368F),
               (double)((float)par3 + 0.7916666F * 0.47368422F),
               (double)((float)par4 + 1.338983F * 0.46677214F),
               (double)((float)par4 + 0.35869566F * 1.0454545F),
               0.5294118F * 0.9444444F,
               var12
            );
            this.renderPistonRodEW(
               (double)((float)par2 - 1.0232558F * 0.24431817F + 1.0F - var11),
               (double)((float)par2 - 2.142857F * 0.11666667F + 1.0F),
               (double)((float)par3 + 0.60714287F * 1.0294118F),
               (double)((float)par3 + 0.09195402F * 6.796875F),
               (double)((float)par4 + 0.43589744F * 0.8602941F),
               (double)((float)par4 + 1.3F * 0.48076925F),
               1.0F,
               var12
            );
            this.renderPistonRodEW(
               (double)((float)par2 - 2.8888888F * 0.086538464F + 1.0F - var11),
               (double)((float)par2 - 0.23076922F * 1.0833334F + 1.0F),
               (double)((float)par3 + 0.25609756F * 1.4642857F),
               (double)((float)par3 + 0.25714287F * 2.4305553F),
               (double)((float)par4 + 0.684375F * 0.5479452F),
               (double)((float)par4 + 0.987013F * 0.37993422F),
               0.21176471F * 2.8333335F,
               var12
            );
            this.renderPistonRodEW(
               (double)((float)par2 - 0.48125F * 0.5194805F + 1.0F - var11),
               (double)((float)par2 - 0.1491228F * 1.6764706F + 1.0F),
               (double)((float)par3 + 2.4358974F * 0.25657895F),
               (double)((float)par3 + 0.5686275F * 0.6594827F),
               (double)((float)par4 + 1.3372092F * 0.4673913F),
               (double)((float)par4 + 0.4787234F * 1.3055556F),
               1.0963856F * 0.5472527F,
               var12
            );
      }

      this.uvRotateEast = 0;
      this.uvRotateWest = 0;
      this.uvRotateSouth = 0;
      this.uvRotateNorth = 0;
      this.uvRotateTop = 0;
      this.uvRotateBottom = 0;
      this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      return true;
   }

   public boolean renderBlockLever(Block par1, int par2, int par3, int par4) {
      int var5 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      int var6 = var5 & 7;
      boolean var7 = (var5 & 8) > 0;
      Tessellator var8 = Tessellator.instance;
      boolean var9 = this.hasOverrideBlockTexture();
      if (!var9) {
         this.setOverrideBlockTexture(this.getBlockIcon(Blocks.cobblestone));
      }

      float var10 = 0.5151515F * 0.48529413F;
      float var11 = 0.9404762F * 0.19936709F;
      float var12 = 0.30555555F * 0.6136364F;
      if (var6 == 5) {
         this.setRenderBounds(
            (double)(3.2941177F * 0.15178572F - var11),
            0.0,
            (double)(0.5153846F * 0.9701493F - var10),
            (double)(0.04477612F * 11.166667F + var11),
            (double)var12,
            (double)(0.29896906F * 1.6724138F + var10)
         );
      } else if (var6 == 6) {
         this.setRenderBounds(
            (double)(23.0F * 0.02173913F - var10),
            0.0,
            (double)(0.85915494F * 0.58196723F - var11),
            (double)(0.074074075F * 6.75F + var10),
            (double)var12,
            (double)(64.0F * 0.0078125F + var11)
         );
      } else if (var6 == 4) {
         this.setRenderBounds(
            (double)(0.5959596F * 0.83898306F - var11),
            (double)(1.3333334F * 0.375F - var10),
            (double)(1.0F - var12),
            (double)(0.81914896F * 0.6103896F + var11),
            (double)(0.65217394F * 0.76666665F + var10),
            1.0
         );
      } else if (var6 == 3) {
         this.setRenderBounds(
            (double)(3.5357144F * 0.14141414F - var11),
            (double)(5.5555553F * 0.09F - var10),
            0.0,
            (double)(0.58947366F * 0.8482143F + var11),
            (double)(0.2375F * 2.1052632F + var10),
            (double)var12
         );
      } else if (var6 == 2) {
         this.setRenderBounds(
            (double)(1.0F - var12),
            (double)(1.5F * 0.33333334F - var10),
            (double)(1.4626865F * 0.34183675F - var11),
            1.0,
            (double)(0.20754716F * 2.409091F + var10),
            (double)(0.16666667F * 3.0F + var11)
         );
      } else if (var6 == 1) {
         this.setRenderBounds(
            0.0,
            (double)(1.0F * 0.5F - var10),
            (double)(0.018518519F * 27.0F - var11),
            (double)var12,
            (double)(0.013513514F * 37.0F + var10),
            (double)(1.42F * 0.35211268F + var11)
         );
      } else if (var6 == 0) {
         this.setRenderBounds(
            (double)(0.5252525F * 0.9519231F - var10),
            (double)(1.0F - var12),
            (double)(1.7837838F * 0.28030303F - var11),
            (double)(0.06666667F * 7.5F + var10),
            1.0,
            (double)(2.0416667F * 0.24489795F + var11)
         );
      } else if (var6 == 7) {
         this.setRenderBounds(
            (double)(1.25F * 0.4F - var11),
            (double)(1.0F - var12),
            (double)(0.72727275F * 0.6875F - var10),
            (double)(0.8775511F * 0.5697674F + var11),
            1.0,
            (double)(2.4210527F * 0.20652173F + var10)
         );
      }

      this.renderStandardBlock(par1, par2, par3, par4);
      if (!var9) {
         this.clearOverrideBlockTexture();
      }

      var8.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var8.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      IIcon var13 = this.getBlockIconFromSide(par1, 0);
      if (this.hasOverrideBlockTexture()) {
         var13 = this.overrideBlockTexture;
      }

      double var14 = (double)var13.method_313();
      double var16 = (double)var13.method_310();
      double var18 = (double)var13.method_311();
      double var20 = (double)var13.method_312();
      Vec3[] var22 = new Vec3[8];
      float var23 = 0.05827703F * 1.0724638F;
      float var24 = 0.0010775862F * 58.0F;
      float var25 = 0.4861111F * 1.2857143F;
      var22[0] = Vec3.createVectorHelper((double)(-var23), 0.0, (double)(-var24));
      var22[1] = Vec3.createVectorHelper((double)var23, 0.0, (double)(-var24));
      var22[2] = Vec3.createVectorHelper((double)var23, 0.0, (double)var24);
      var22[3] = Vec3.createVectorHelper((double)(-var23), 0.0, (double)var24);
      var22[4] = Vec3.createVectorHelper((double)(-var23), (double)var25, (double)(-var24));
      var22[5] = Vec3.createVectorHelper((double)var23, (double)var25, (double)(-var24));
      var22[6] = Vec3.createVectorHelper((double)var23, (double)var25, (double)var24);
      var22[7] = Vec3.createVectorHelper((double)(-var23), (double)var25, (double)var24);

      for (int var26 = 0; var26 < 8; var26++) {
         if (var7) {
            var22[var26].zCoord -= 0.05050505F * 1.2375000239722436;
            var22[var26].rotateAroundX(1.4807693F * 0.4714656F);
         } else {
            var22[var26].zCoord += 0.1875 * 0.3333333333333333;
            var22[var26].rotateAroundX(0.36363637F * -1.9198623F);
         }

         if (var6 == 0 || var6 == 7) {
            var22[var26].rotateAroundZ(0.33333334F * (float) (Math.PI * 3));
         }

         if (var6 == 6 || var6 == 0) {
            var22[var26].rotateAroundY(0.57608694F * 2.7266655F);
         }

         if (var6 > 0 && var6 < 5) {
            var22[var26].yCoord -= 3.2692308F * 0.11470587977901055;
            var22[var26].rotateAroundX(0.49741882F * 3.1578948F);
            if (var6 == 4) {
               var22[var26].rotateAroundY(0.0F);
            }

            if (var6 == 3) {
               var22[var26].rotateAroundY(0.53125F * 5.913586F);
            }

            if (var6 == 2) {
               var22[var26].rotateAroundY(1.5660378F * 1.0030386F);
            }

            if (var6 == 1) {
               var22[var26].rotateAroundY(1.6428572F * -0.9561369F);
            }

            var22[var26].xCoord += (double)par2 + 0.15384616F * 3.2499998789280697;
            var22[var26].yCoord += (double)((float)par3 + 0.6838235F * 0.7311828F);
            var22[var26].zCoord += (double)par4 + 0.38043477077790644 * 1.3142858F;
         } else if (var6 != 0 && var6 != 7) {
            var22[var26].xCoord += (double)par2 + 1.9400001086950363 * 0.25773194F;
            var22[var26].yCoord += (double)((float)par3 + 0.3181818F * 0.39285716F);
            var22[var26].zCoord += (double)par4 + 0.30232558307162877 * 1.6538461F;
         } else {
            var22[var26].xCoord += (double)par2 + 0.01694915254237288 * 29.5;
            var22[var26].yCoord += (double)((float)par3 + 0.53629035F * 1.6315789F);
            var22[var26].zCoord += (double)par4 + 0.08108108F * 6.1666669423381615;
         }
      }

      Vec3 var31 = null;
      Vec3 var27 = null;
      Vec3 var28 = null;
      Vec3 var29 = null;

      for (int var30 = 0; var30 < 6; var30++) {
         if (var30 == 0) {
            var14 = (double)var13.getInterpolatedU((double)7);
            var16 = (double)var13.getInterpolatedV((double)6);
            var18 = (double)var13.getInterpolatedU((double)9);
            var20 = (double)var13.getInterpolatedV((double)8);
         } else if (var30 == 2) {
            var14 = (double)var13.getInterpolatedU((double)7);
            var16 = (double)var13.getInterpolatedV((double)6);
            var18 = (double)var13.getInterpolatedU((double)9);
            var20 = (double)var13.method_312();
         }

         if (var30 == 0) {
            var31 = var22[0];
            var27 = var22[1];
            var28 = var22[2];
            var29 = var22[3];
         } else if (var30 == 1) {
            var31 = var22[7];
            var27 = var22[6];
            var28 = var22[5];
            var29 = var22[4];
         } else if (var30 == 2) {
            var31 = var22[1];
            var27 = var22[0];
            var28 = var22[4];
            var29 = var22[5];
         } else if (var30 == 3) {
            var31 = var22[2];
            var27 = var22[1];
            var28 = var22[5];
            var29 = var22[6];
         } else if (var30 == 4) {
            var31 = var22[3];
            var27 = var22[2];
            var28 = var22[6];
            var29 = var22[7];
         } else if (var30 == 5) {
            var31 = var22[0];
            var27 = var22[3];
            var28 = var22[7];
            var29 = var22[4];
         }

         var8.addVertexWithUV(var31.xCoord, var31.yCoord, var31.zCoord, var14, var20);
         var8.addVertexWithUV(var27.xCoord, var27.yCoord, var27.zCoord, var18, var20);
         var8.addVertexWithUV(var28.xCoord, var28.yCoord, var28.zCoord, var18, var16);
         var8.addVertexWithUV(var29.xCoord, var29.yCoord, var29.zCoord, var14, var16);
      }

      if (Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
         this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
      }

      return true;
   }

   public boolean renderBlockTripWireSource(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      int var7 = var6 & 3;
      boolean var8 = (var6 & 4) == 4;
      boolean var9 = (var6 & 8) == 8;
      boolean var10 = !World.doesBlockHaveSolidTopSurface(this.blockAccess, par2, par3 - 1, par4);
      boolean var11 = this.hasOverrideBlockTexture();
      if (!var11) {
         this.setOverrideBlockTexture(this.getBlockIcon(Blocks.planks));
      }

      float var12 = 0.4516129F * 0.55357146F;
      float var13 = 0.07446808F * 1.6785715F;
      float var14 = 0.023972603F * 5.214286F;
      float var15 = 0.17777778F * 1.6875F - var12;
      float var16 = 2.0769231F * 0.14444445F + var12;
      if (var7 == 2) {
         this.setRenderBounds(
            (double)(0.5487805F * 0.9111111F - var13), (double)var15, (double)(1.0F - var14), (double)(0.54901963F * 0.91071427F + var13), (double)var16, 1.0
         );
      } else if (var7 == 0) {
         this.setRenderBounds((double)(0.4347826F * 1.1500001F - var13), (double)var15, 0.0, (double)(0.17857143F * 2.8F + var13), (double)var16, (double)var14);
      } else if (var7 == 1) {
         this.setRenderBounds(
            (double)(1.0F - var14), (double)var15, (double)(1.5384616F * 0.325F - var13), 1.0, (double)var16, (double)(0.102564104F * 4.875F + var13)
         );
      } else if (var7 == 3) {
         this.setRenderBounds(
            0.0, (double)var15, (double)(0.40677965F * 1.2291667F - var13), (double)var14, (double)var16, (double)(1.3571429F * 0.36842105F + var13)
         );
      }

      this.renderStandardBlock(par1, par2, par3, par4);
      if (!var11) {
         this.clearOverrideBlockTexture();
      }

      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      IIcon var17 = this.getBlockIconFromSide(par1, 0);
      if (this.hasOverrideBlockTexture()) {
         var17 = this.overrideBlockTexture;
      }

      double var18 = (double)var17.method_313();
      double var20 = (double)var17.method_310();
      double var22 = (double)var17.method_311();
      double var24 = (double)var17.method_312();
      Vec3[] var26 = new Vec3[8];
      float var27 = 0.53846157F * 0.08705357F;
      float var28 = 2.9655173F * 0.015806686F;
      float var29 = 4.4F * 0.07102273F;
      var26[0] = Vec3.createVectorHelper((double)(-var27), 0.0, (double)(-var28));
      var26[1] = Vec3.createVectorHelper((double)var27, 0.0, (double)(-var28));
      var26[2] = Vec3.createVectorHelper((double)var27, 0.0, (double)var28);
      var26[3] = Vec3.createVectorHelper((double)(-var27), 0.0, (double)var28);
      var26[4] = Vec3.createVectorHelper((double)(-var27), (double)var29, (double)(-var28));
      var26[5] = Vec3.createVectorHelper((double)var27, (double)var29, (double)(-var28));
      var26[6] = Vec3.createVectorHelper((double)var27, (double)var29, (double)var28);
      var26[7] = Vec3.createVectorHelper((double)(-var27), (double)var29, (double)var28);

      for (int var30 = 0; var30 < 8; var30++) {
         var26[var30].zCoord += 0.07916666383544614 * 0.7894737F;
         if (var9) {
            var26[var30].rotateAroundX(1.2819144F * 0.4084507F);
            var26[var30].yCoord -= 2.5294118F * 0.17296511436101875;
         } else if (var8) {
            var26[var30].rotateAroundX(0.14600351F * 0.59770113F);
            var26[var30].yCoord -= 1.4874999379366662 * 0.29411766F;
         } else {
            var26[var30].rotateAroundX((float) (-Math.PI / 20) * 4.4444447F);
            var26[var30].yCoord -= 2.0833333F * 0.18000000686645534;
         }

         var26[var30].rotateAroundX(0.5555556F * (float) (Math.PI * 9.0 / 10.0));
         if (var7 == 2) {
            var26[var30].rotateAroundY(0.0F);
         }

         if (var7 == 0) {
            var26[var30].rotateAroundY(((float) Math.PI * 2.0F / 9.0F) * 4.5F);
         }

         if (var7 == 1) {
            var26[var30].rotateAroundY(1.1126474F * 1.4117647F);
         }

         if (var7 == 3) {
            var26[var30].rotateAroundY(2.5294118F * -0.6210125F);
         }

         var26[var30].xCoord += (double)par2 + 21.25 * 0.023529411764705882;
         var26[var30].yCoord += (double)((float)par3 + 0.041666668F * 7.5F);
         var26[var30].zCoord += (double)par4 + 24.25 * 0.020618556701030927;
      }

      Vec3 var60 = null;
      Vec3 var31 = null;
      Vec3 var32 = null;
      Vec3 var33 = null;
      byte var34 = 7;
      byte var35 = 9;
      byte var36 = 9;
      byte var37 = 16;

      for (int var38 = 0; var38 < 6; var38++) {
         if (var38 == 0) {
            var60 = var26[0];
            var31 = var26[1];
            var32 = var26[2];
            var33 = var26[3];
            var18 = (double)var17.getInterpolatedU((double)var34);
            var20 = (double)var17.getInterpolatedV((double)var36);
            var22 = (double)var17.getInterpolatedU((double)var35);
            var24 = (double)var17.getInterpolatedV((double)(var36 + 2));
         } else if (var38 == 1) {
            var60 = var26[7];
            var31 = var26[6];
            var32 = var26[5];
            var33 = var26[4];
         } else if (var38 == 2) {
            var60 = var26[1];
            var31 = var26[0];
            var32 = var26[4];
            var33 = var26[5];
            var18 = (double)var17.getInterpolatedU((double)var34);
            var20 = (double)var17.getInterpolatedV((double)var36);
            var22 = (double)var17.getInterpolatedU((double)var35);
            var24 = (double)var17.getInterpolatedV((double)var37);
         } else if (var38 == 3) {
            var60 = var26[2];
            var31 = var26[1];
            var32 = var26[5];
            var33 = var26[6];
         } else if (var38 == 4) {
            var60 = var26[3];
            var31 = var26[2];
            var32 = var26[6];
            var33 = var26[7];
         } else if (var38 == 5) {
            var60 = var26[0];
            var31 = var26[3];
            var32 = var26[7];
            var33 = var26[4];
         }

         var5.addVertexWithUV(var60.xCoord, var60.yCoord, var60.zCoord, var18, var24);
         var5.addVertexWithUV(var31.xCoord, var31.yCoord, var31.zCoord, var22, var24);
         var5.addVertexWithUV(var32.xCoord, var32.yCoord, var32.zCoord, var22, var20);
         var5.addVertexWithUV(var33.xCoord, var33.yCoord, var33.zCoord, var18, var20);
      }

      float var61 = 0.14405487F * 0.6507937F;
      float var39 = 0.033793606F * 2.7741935F;
      float var40 = 0.98507464F * 0.031723484F;
      var26[0] = Vec3.createVectorHelper((double)(-var61), 0.0, (double)(-var39));
      var26[1] = Vec3.createVectorHelper((double)var61, 0.0, (double)(-var39));
      var26[2] = Vec3.createVectorHelper((double)var61, 0.0, (double)var39);
      var26[3] = Vec3.createVectorHelper((double)(-var61), 0.0, (double)var39);
      var26[4] = Vec3.createVectorHelper((double)(-var61), (double)var40, (double)(-var39));
      var26[5] = Vec3.createVectorHelper((double)var61, (double)var40, (double)(-var39));
      var26[6] = Vec3.createVectorHelper((double)var61, (double)var40, (double)var39);
      var26[7] = Vec3.createVectorHelper((double)(-var61), (double)var40, (double)var39);

      for (int var41 = 0; var41 < 8; var41++) {
         var26[var41].zCoord += 1.0264423112219652 * 0.21311475F;
         if (var9) {
            var26[var41].yCoord -= 0.046875 * 2.0;
            var26[var41].zCoord -= 8.857142F * 0.01834677504017007;
            var26[var41].rotateAroundX(0.0F);
         } else if (var8) {
            var26[var41].yCoord += 0.0074823940646859 * 2.0882354F;
            var26[var41].zCoord -= 0.10026041567066893 * 1.7142857F;
            var26[var41].rotateAroundX(0.32654548F * 0.5344828F);
         } else {
            var26[var41].rotateAroundX(0.36363637F * 2.3998277F);
         }

         if (var7 == 2) {
            var26[var41].rotateAroundY(0.0F);
         }

         if (var7 == 0) {
            var26[var41].rotateAroundY(0.9830508F * 3.195758F);
         }

         if (var7 == 1) {
            var26[var41].rotateAroundY(0.4861111F * 3.2313526F);
         }

         if (var7 == 3) {
            var26[var41].rotateAroundY(2.0F * (float) (-Math.PI / 4));
         }

         var26[var41].xCoord += (double)par2 + 0.4499999785423289 * 1.1111112F;
         var26[var41].yCoord += (double)((float)par3 + 7.4444447F * 0.04197761F);
         var26[var41].zCoord += (double)par4 + 0.054054055F * 9.249999776016926;
      }

      byte var62 = 5;
      byte var42 = 11;
      byte var43 = 3;
      byte var44 = 9;

      for (int var45 = 0; var45 < 6; var45++) {
         if (var45 == 0) {
            var60 = var26[0];
            var31 = var26[1];
            var32 = var26[2];
            var33 = var26[3];
            var18 = (double)var17.getInterpolatedU((double)var62);
            var20 = (double)var17.getInterpolatedV((double)var43);
            var22 = (double)var17.getInterpolatedU((double)var42);
            var24 = (double)var17.getInterpolatedV((double)var44);
         } else if (var45 == 1) {
            var60 = var26[7];
            var31 = var26[6];
            var32 = var26[5];
            var33 = var26[4];
         } else if (var45 == 2) {
            var60 = var26[1];
            var31 = var26[0];
            var32 = var26[4];
            var33 = var26[5];
            var18 = (double)var17.getInterpolatedU((double)var62);
            var20 = (double)var17.getInterpolatedV((double)var43);
            var22 = (double)var17.getInterpolatedU((double)var42);
            var24 = (double)var17.getInterpolatedV((double)(var43 + 2));
         } else if (var45 == 3) {
            var60 = var26[2];
            var31 = var26[1];
            var32 = var26[5];
            var33 = var26[6];
         } else if (var45 == 4) {
            var60 = var26[3];
            var31 = var26[2];
            var32 = var26[6];
            var33 = var26[7];
         } else if (var45 == 5) {
            var60 = var26[0];
            var31 = var26[3];
            var32 = var26[7];
            var33 = var26[4];
         }

         var5.addVertexWithUV(var60.xCoord, var60.yCoord, var60.zCoord, var18, var24);
         var5.addVertexWithUV(var31.xCoord, var31.yCoord, var31.zCoord, var22, var24);
         var5.addVertexWithUV(var32.xCoord, var32.yCoord, var32.zCoord, var22, var20);
         var5.addVertexWithUV(var33.xCoord, var33.yCoord, var33.zCoord, var18, var20);
      }

      if (var8) {
         double var63 = var26[0].yCoord;
         float var47 = 0.48314607F * 0.06468023F;
         float var48 = 0.42647058F * 1.1724138F - var47 / 2.0F;
         float var49 = var48 + var47;
         double var50 = (double)var17.method_313();
         double var52 = (double)var17.getInterpolatedV(var8 ? (double)2 : 0.0);
         double var54 = (double)var17.method_311();
         double var56 = (double)var17.getInterpolatedV(var8 ? (double)4 : (double)2);
         double var58 = (double)(var10 ? 0.5890411F * 5.94186F : 0.3292683F * 4.5555553F) / (double)16;
         var5.setColorOpaque_F(1.6444445F * 0.45608106F, 0.3432836F * 2.1847825F, 3.2727273F * 0.22916667F);
         if (var7 == 2) {
            var5.addVertexWithUV((double)((float)par2 + var48), (double)par3 + var58, (double)par4 + 1.3380282F * 0.18684210198077475, var50, var52);
            var5.addVertexWithUV((double)((float)par2 + var49), (double)par3 + var58, (double)par4 + 0.05468749755527835 * 4.571429F, var50, var56);
            var5.addVertexWithUV((double)((float)par2 + var49), (double)par3 + var58, (double)par4, var54, var56);
            var5.addVertexWithUV((double)((float)par2 + var48), (double)par3 + var58, (double)par4, var54, var52);
            var5.addVertexWithUV((double)((float)par2 + var48), var63, (double)par4 + 25.0 * 0.02, var50, var52);
            var5.addVertexWithUV((double)((float)par2 + var49), var63, (double)par4 + 0.4130434675568221 * 1.2105263F, var50, var56);
            var5.addVertexWithUV((double)((float)par2 + var49), (double)par3 + var58, (double)par4 + 3.95F * 0.06329113847646667, var54, var56);
            var5.addVertexWithUV((double)((float)par2 + var48), (double)par3 + var58, (double)par4 + 1.8571428F * 0.13461538831863187, var54, var52);
         } else if (var7 == 0) {
            var5.addVertexWithUV((double)((float)par2 + var48), (double)par3 + var58, (double)par4 + 0.17602041073264507 * 4.2608695F, var50, var52);
            var5.addVertexWithUV((double)((float)par2 + var49), (double)par3 + var58, (double)par4 + 0.024390243F * 30.75000114552681, var50, var56);
            var5.addVertexWithUV((double)((float)par2 + var49), var63, (double)par4 + 0.6428571319093511 * 0.7777778F, var54, var56);
            var5.addVertexWithUV((double)((float)par2 + var48), var63, (double)par4 + 3.0 * 0.16666666666666666, var54, var52);
            var5.addVertexWithUV((double)((float)par2 + var48), (double)par3 + var58, (double)(par4 + 1), var50, var52);
            var5.addVertexWithUV((double)((float)par2 + var49), (double)par3 + var58, (double)(par4 + 1), var50, var56);
            var5.addVertexWithUV((double)((float)par2 + var49), (double)par3 + var58, (double)par4 + 0.17000000324249273 * 4.4117646F, var54, var56);
            var5.addVertexWithUV((double)((float)par2 + var48), (double)par3 + var58, (double)par4 + 0.84090906F * 0.8918919206275141, var54, var52);
         } else if (var7 == 1) {
            var5.addVertexWithUV((double)par2, (double)par3 + var58, (double)((float)par4 + var49), var50, var56);
            var5.addVertexWithUV((double)par2 + 0.29513888571261904 * 0.84705883F, (double)par3 + var58, (double)((float)par4 + var49), var54, var56);
            var5.addVertexWithUV((double)par2 + 1.2166666316158252 * 0.20547946F, (double)par3 + var58, (double)((float)par4 + var48), var54, var52);
            var5.addVertexWithUV((double)par2, (double)par3 + var58, (double)((float)par4 + var48), var50, var52);
            var5.addVertexWithUV((double)par2 + 0.34895833419998074 * 0.7164179F, (double)par3 + var58, (double)((float)par4 + var49), var50, var56);
            var5.addVertexWithUV((double)par2 + 0.175F * 2.857142905799711, var63, (double)((float)par4 + var49), var54, var56);
            var5.addVertexWithUV((double)par2 + 0.6666667F * 0.7499999776482589, var63, (double)((float)par4 + var48), var54, var52);
            var5.addVertexWithUV((double)par2 + 0.022988506F * 10.875000040512532, (double)par3 + var58, (double)((float)par4 + var48), var50, var52);
         } else {
            var5.addVertexWithUV((double)par2 + 2.5294117026263057 * 0.19767442F, var63, (double)((float)par4 + var49), var50, var56);
            var5.addVertexWithUV((double)par2 + 0.5390624899591787 * 1.3913044F, (double)par3 + var58, (double)((float)par4 + var49), var54, var56);
            var5.addVertexWithUV((double)par2 + 0.1469072143283252 * 5.105263F, (double)par3 + var58, (double)((float)par4 + var48), var54, var52);
            var5.addVertexWithUV((double)par2 + 32.99999901652339 * 0.015151516F, var63, (double)((float)par4 + var48), var50, var52);
            var5.addVertexWithUV((double)par2 + 2.275F * 0.3296703158506324, (double)par3 + var58, (double)((float)par4 + var49), var50, var56);
            var5.addVertexWithUV((double)(par2 + 1), (double)par3 + var58, (double)((float)par4 + var49), var54, var56);
            var5.addVertexWithUV((double)(par2 + 1), (double)par3 + var58, (double)((float)par4 + var48), var54, var52);
            var5.addVertexWithUV((double)par2 + 0.849999993244807 * 0.88235295F, (double)par3 + var58, (double)((float)par4 + var48), var50, var52);
         }
      }

      return true;
   }

   public boolean renderBlockTripWire(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      IIcon var6 = this.getBlockIconFromSide(par1, 0);
      int var7 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      boolean var8 = (var7 & 4) == 4;
      boolean var9 = (var7 & 2) == 2;
      if (this.hasOverrideBlockTexture()) {
         var6 = this.overrideBlockTexture;
      }

      if ((Boolean)CheatBreaker.getInstance().getGlobalSettings().redString.getValue()) {
         var6 = Block.iIcon;
         var5.setColorRGBA_F(1.0F, 0.0F, 0.0F, 1.0F);
      } else {
         var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
         var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      }

      double var10 = (double)var6.method_313();
      double var12 = (double)var6.getInterpolatedV(var8 ? (double)2 : 0.0);
      double var14 = (double)var6.method_311();
      double var16 = (double)var6.getInterpolatedV(var8 ? (double)4 : (double)2);
      double var18 = (double)(var9 ? 0.7241379F * 4.8333335F : 0.4871795F * 3.0789473F) / (double)16;
      boolean var20 = BlockTripWire.func_150139_a(this.blockAccess, par2, par3, par4, var7, 1);
      boolean var21 = BlockTripWire.func_150139_a(this.blockAccess, par2, par3, par4, var7, 3);
      boolean var22 = BlockTripWire.func_150139_a(this.blockAccess, par2, par3, par4, var7, 2);
      boolean var23 = BlockTripWire.func_150139_a(this.blockAccess, par2, par3, par4, var7, 0);
      float var24 = 1.2682927F * 0.024639424F;
      float var25 = 1.3636364F * 0.36666667F - var24 / 2.0F;
      float var26 = var25 + var24;
      if (!var22 && !var21 && !var23 && !var20) {
         var22 = true;
         var23 = true;
      }

      if (var22) {
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 0.1580882314141441 * 1.5813954F, var10, var12);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 1.968749886320445 * 0.12698413F, var10, var16);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4, var14, var16);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4, var14, var12);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4, var14, var12);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4, var14, var16);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 0.045731707051139305 * 5.4666667F, var10, var16);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 1.4791666942182933 * 0.16901408F, var10, var12);
      }

      if (var22 || var23 && !var21 && !var20) {
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 0.14285714285714285 * 3.5, var10, var12);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 1.4999999552965178 * 0.33333334F, var10, var16);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 0.041176469202272664 * 6.071429F, var14, var16);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 0.3255814F * 0.7678571281460478, var14, var12);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 1.7575758F * 0.1422413798950515, var14, var12);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 0.10156249621650218 * 2.4615386F, var14, var16);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 0.12650602591333657 * 3.952381F, var10, var16);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 2.3333333F * 0.21428572158424247, var10, var12);
      }

      if (var23 || var22 && !var21 && !var20) {
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 0.9058441719717917 * 0.827957F, var10, var12);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 7.928571158525904 * 0.0945946F, var10, var16);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 0.5403225790868192 * 0.92537314F, var14, var16);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 0.6935484F * 0.7209302385540638, var14, var12);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 0.23404254131912974 * 2.1363637F, var14, var12);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 0.16494845360824742 * 3.03125, var14, var16);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 0.5249999874830249 * 1.4285715F, var10, var16);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 0.3478261F * 2.156249959836715, var10, var12);
      }

      if (var23) {
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)(par4 + 1), var10, var12);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)(par4 + 1), var10, var16);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 0.6785714555354356 * 1.1052631F, var14, var16);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 0.239690712812363 * 3.1290324F, var14, var12);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)par4 + 0.9464286F * 0.7924528087997578, var14, var12);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)par4 + 0.7307692173670032 * 1.0263158F, var14, var16);
         var5.addVertexWithUV((double)((float)par2 + var26), (double)par3 + var18, (double)(par4 + 1), var10, var16);
         var5.addVertexWithUV((double)((float)par2 + var25), (double)par3 + var18, (double)(par4 + 1), var10, var12);
      }

      if (var20) {
         var5.addVertexWithUV((double)par2, (double)par3 + var18, (double)((float)par4 + var26), var10, var16);
         var5.addVertexWithUV((double)par2 + 1.65F * 0.15151515370448654, (double)par3 + var18, (double)((float)par4 + var26), var14, var16);
         var5.addVertexWithUV((double)par2 + 0.27302631707423447 * 0.91566265F, (double)par3 + var18, (double)((float)par4 + var25), var14, var12);
         var5.addVertexWithUV((double)par2, (double)par3 + var18, (double)((float)par4 + var25), var10, var12);
         var5.addVertexWithUV((double)par2, (double)par3 + var18, (double)((float)par4 + var25), var10, var12);
         var5.addVertexWithUV((double)par2 + 0.8333333F * 0.30000000715255754, (double)par3 + var18, (double)((float)par4 + var25), var14, var12);
         var5.addVertexWithUV((double)par2 + 1.0 * 0.25, (double)par3 + var18, (double)((float)par4 + var26), var14, var16);
         var5.addVertexWithUV((double)par2, (double)par3 + var18, (double)((float)par4 + var26), var10, var16);
      }

      if (var20 || var21 && !var22 && !var23) {
         var5.addVertexWithUV((double)par2 + 0.10526316F * 2.374999982304871, (double)par3 + var18, (double)((float)par4 + var26), var10, var16);
         var5.addVertexWithUV((double)par2 + 0.40425533F * 1.236842070342432, (double)par3 + var18, (double)((float)par4 + var26), var14, var16);
         var5.addVertexWithUV((double)par2 + 0.4385964967317309 * 1.14F, (double)par3 + var18, (double)((float)par4 + var25), var14, var12);
         var5.addVertexWithUV((double)par2 + 1.323077F * 0.18895348260988107, (double)par3 + var18, (double)((float)par4 + var25), var10, var12);
         var5.addVertexWithUV((double)par2 + 0.1701388871987109 * 1.4693878F, (double)par3 + var18, (double)((float)par4 + var25), var10, var12);
         var5.addVertexWithUV((double)par2 + 0.1111111111111111 * 4.5, (double)par3 + var18, (double)((float)par4 + var25), var14, var12);
         var5.addVertexWithUV((double)par2 + 4.187500097497835 * 0.11940298F, (double)par3 + var18, (double)((float)par4 + var26), var14, var16);
         var5.addVertexWithUV((double)par2 + 0.25 * 1.0, (double)par3 + var18, (double)((float)par4 + var26), var10, var16);
      }

      if (var21 || var20 && !var22 && !var23) {
         var5.addVertexWithUV((double)par2 + 1.2098765F * 0.4132653081332679, (double)par3 + var18, (double)((float)par4 + var26), var10, var16);
         var5.addVertexWithUV((double)par2 + 1.8461539F * 0.40624999798213446, (double)par3 + var18, (double)((float)par4 + var26), var14, var16);
         var5.addVertexWithUV((double)par2 + 0.7355768809194243 * 1.0196079F, (double)par3 + var18, (double)((float)par4 + var25), var14, var12);
         var5.addVertexWithUV((double)par2 + 2.8333333F * 0.17647059318516095, (double)par3 + var18, (double)((float)par4 + var25), var10, var12);
         var5.addVertexWithUV((double)par2 + 0.4655172605151662 * 1.074074F, (double)par3 + var18, (double)((float)par4 + var25), var10, var12);
         var5.addVertexWithUV((double)par2 + 0.4534883746074431 * 1.6538461F, (double)par3 + var18, (double)((float)par4 + var25), var14, var12);
         var5.addVertexWithUV((double)par2 + 0.68F * 1.1029411648693384, (double)par3 + var18, (double)((float)par4 + var26), var14, var16);
         var5.addVertexWithUV((double)par2 + 0.08235293840454533 * 6.071429F, (double)par3 + var18, (double)((float)par4 + var26), var10, var16);
      }

      if (var21) {
         var5.addVertexWithUV((double)par2 + 5.666666366435879 * 0.13235295F, (double)par3 + var18, (double)((float)par4 + var26), var10, var16);
         var5.addVertexWithUV((double)(par2 + 1), (double)par3 + var18, (double)((float)par4 + var26), var14, var16);
         var5.addVertexWithUV((double)(par2 + 1), (double)par3 + var18, (double)((float)par4 + var25), var14, var12);
         var5.addVertexWithUV((double)par2 + 6.357143F * 0.11797752682570632, (double)par3 + var18, (double)((float)par4 + var25), var10, var12);
         var5.addVertexWithUV((double)par2 + 0.7040816429305803 * 1.0652174F, (double)par3 + var18, (double)((float)par4 + var25), var10, var12);
         var5.addVertexWithUV((double)(par2 + 1), (double)par3 + var18, (double)((float)par4 + var25), var14, var12);
         var5.addVertexWithUV((double)(par2 + 1), (double)par3 + var18, (double)((float)par4 + var26), var14, var16);
         var5.addVertexWithUV((double)par2 + 0.47826087F * 1.5681818011871056, (double)par3 + var18, (double)((float)par4 + var26), var10, var16);
      }

      return true;
   }

   public boolean renderBlockFire(BlockFire par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      IIcon var6 = par1.getFireIcon(0);
      IIcon var7 = par1.getFireIcon(1);
      IIcon var8 = var6;
      if (this.hasOverrideBlockTexture()) {
         var8 = this.overrideBlockTexture;
      }

      var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      double var9 = (double)var8.method_313();
      double var11 = (double)var8.method_310();
      double var13 = (double)var8.method_311();
      double var15 = (double)var8.method_312();
      float var17 = 3.5F * 0.4F;
      if (!World.doesBlockHaveSolidTopSurface(this.blockAccess, par2, par3 - 1, par4) && !Blocks.fire.canBlockCatchFire(this.blockAccess, par2, par3 - 1, par4)
         )
       {
         float var74 = 0.2736842F * 0.7307693F;
         float var33 = 0.050204918F * 1.244898F;
         if ((par2 + par3 + par4 & 1) == 1) {
            var9 = (double)var7.method_313();
            var11 = (double)var7.method_310();
            var13 = (double)var7.method_311();
            var15 = (double)var7.method_312();
         }

         if ((par2 / 2 + par3 / 2 + par4 / 2 & 1) == 1) {
            double var59 = var13;
            var13 = var9;
            var9 = var59;
         }

         if (Blocks.fire.canBlockCatchFire(this.blockAccess, par2 - 1, par3, par4)) {
            var5.addVertexWithUV((double)((float)par2 + var74), (double)((float)par3 + var17 + var33), (double)(par4 + 1), var13, var11);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 1), var13, var15);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 0), var9, var15);
            var5.addVertexWithUV((double)((float)par2 + var74), (double)((float)par3 + var17 + var33), (double)(par4 + 0), var9, var11);
            var5.addVertexWithUV((double)((float)par2 + var74), (double)((float)par3 + var17 + var33), (double)(par4 + 0), var9, var11);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 0), var9, var15);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 1), var13, var15);
            var5.addVertexWithUV((double)((float)par2 + var74), (double)((float)par3 + var17 + var33), (double)(par4 + 1), var13, var11);
         }

         if (Blocks.fire.canBlockCatchFire(this.blockAccess, par2 + 1, par3, par4)) {
            var5.addVertexWithUV((double)((float)(par2 + 1) - var74), (double)((float)par3 + var17 + var33), (double)(par4 + 0), var9, var11);
            var5.addVertexWithUV((double)(par2 + 1 - 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 0), var9, var15);
            var5.addVertexWithUV((double)(par2 + 1 - 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 1), var13, var15);
            var5.addVertexWithUV((double)((float)(par2 + 1) - var74), (double)((float)par3 + var17 + var33), (double)(par4 + 1), var13, var11);
            var5.addVertexWithUV((double)((float)(par2 + 1) - var74), (double)((float)par3 + var17 + var33), (double)(par4 + 1), var13, var11);
            var5.addVertexWithUV((double)(par2 + 1 - 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 1), var13, var15);
            var5.addVertexWithUV((double)(par2 + 1 - 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 0), var9, var15);
            var5.addVertexWithUV((double)((float)(par2 + 1) - var74), (double)((float)par3 + var17 + var33), (double)(par4 + 0), var9, var11);
         }

         if (Blocks.fire.canBlockCatchFire(this.blockAccess, par2, par3, par4 - 1)) {
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17 + var33), (double)((float)par4 + var74), var13, var11);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 0), var13, var15);
            var5.addVertexWithUV((double)(par2 + 1), (double)((float)(par3 + 0) + var33), (double)(par4 + 0), var9, var15);
            var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17 + var33), (double)((float)par4 + var74), var9, var11);
            var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17 + var33), (double)((float)par4 + var74), var9, var11);
            var5.addVertexWithUV((double)(par2 + 1), (double)((float)(par3 + 0) + var33), (double)(par4 + 0), var9, var15);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 0), var13, var15);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17 + var33), (double)((float)par4 + var74), var13, var11);
         }

         if (Blocks.fire.canBlockCatchFire(this.blockAccess, par2, par3, par4 + 1)) {
            var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17 + var33), (double)((float)(par4 + 1) - var74), var9, var11);
            var5.addVertexWithUV((double)(par2 + 1), (double)((float)(par3 + 0) + var33), (double)(par4 + 1 - 0), var9, var15);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 1 - 0), var13, var15);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17 + var33), (double)((float)(par4 + 1) - var74), var13, var11);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17 + var33), (double)((float)(par4 + 1) - var74), var13, var11);
            var5.addVertexWithUV((double)(par2 + 0), (double)((float)(par3 + 0) + var33), (double)(par4 + 1 - 0), var13, var15);
            var5.addVertexWithUV((double)(par2 + 1), (double)((float)(par3 + 0) + var33), (double)(par4 + 1 - 0), var9, var15);
            var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17 + var33), (double)((float)(par4 + 1) - var74), var9, var11);
         }

         if (Blocks.fire.canBlockCatchFire(this.blockAccess, par2, par3 + 1, par4)) {
            double var60 = (double)par2 + 0.6756757F * 0.739999984121323 + 2.694444500208822 * 0.185567F;
            double var62 = (double)par2 + 1.0434783F * 0.4791666714267599 - 0.033898305F * 14.749999972525984;
            double var64 = (double)par4 + 0.19021738538895322 * 2.6285715F + 0.3265306F * 1.53125003137393;
            double var66 = (double)par4 + 0.5686274350308221 * 0.87931037F - 0.30232558307162877 * 1.6538461F;
            double var68 = (double)par2 + 0.4193548322592269 * 1.1923077F - 2.8095238F * 0.17796610097575552;
            double var70 = (double)par2 + 0.11764705882352941 * 4.25 + 1.0897435839144045 * 0.45882353F;
            double var72 = (double)par4 + 1.4615384F * 0.3421052695971778 - 0.5535714450691432 * 0.9032258F;
            double var34 = (double)par4 + 1.3191489F * 0.37903226899616954 + 1.559322F * 0.3206521809763067;
            var9 = (double)var6.method_313();
            var11 = (double)var6.method_310();
            var13 = (double)var6.method_311();
            var15 = (double)var6.method_312();
            par3++;
            var17 = 1.2758621F * -0.15675676F;
            if ((par2 + par3 + par4 & 1) == 0) {
               var5.addVertexWithUV(var68, (double)((float)par3 + var17), (double)(par4 + 0), var13, var11);
               var5.addVertexWithUV(var60, (double)(par3 + 0), (double)(par4 + 0), var13, var15);
               var5.addVertexWithUV(var60, (double)(par3 + 0), (double)(par4 + 1), var9, var15);
               var5.addVertexWithUV(var68, (double)((float)par3 + var17), (double)(par4 + 1), var9, var11);
               var9 = (double)var7.method_313();
               var11 = (double)var7.method_310();
               var13 = (double)var7.method_311();
               var15 = (double)var7.method_312();
               var5.addVertexWithUV(var70, (double)((float)par3 + var17), (double)(par4 + 1), var13, var11);
               var5.addVertexWithUV(var62, (double)(par3 + 0), (double)(par4 + 1), var13, var15);
               var5.addVertexWithUV(var62, (double)(par3 + 0), (double)(par4 + 0), var9, var15);
               var5.addVertexWithUV(var70, (double)((float)par3 + var17), (double)(par4 + 0), var9, var11);
            } else {
               var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17), var34, var13, var11);
               var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), var66, var13, var15);
               var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), var66, var9, var15);
               var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17), var34, var9, var11);
               var9 = (double)var7.method_313();
               var11 = (double)var7.method_310();
               var13 = (double)var7.method_311();
               var15 = (double)var7.method_312();
               var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17), var72, var13, var11);
               var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), var64, var13, var15);
               var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), var64, var9, var15);
               var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17), var72, var9, var11);
            }
         }
      } else {
         double var32 = (double)par2 + 0.8681319F * 0.5759493618740369 + 0.12749999791011218 * 1.5686275F;
         double var18 = (double)par2 + 13.0 * 0.038461538461538464 - 0.16 * 1.25;
         double var20 = (double)par4 + 0.029411764705882353 * 17.0 + 0.20408164F * 0.9799999664127839;
         double var22 = (double)par4 + 1.9523809967127528 * 0.25609756F - 0.54651165F * 0.36595743195726793;
         double var24 = (double)par2 + 3.06250006274786 * 0.1632653F - 0.9189189F * 0.3264705922415925;
         double var26 = (double)par2 + 1.2222222F * 0.4090909135243125 + 0.37083333978015526 * 0.80898875F;
         double var28 = (double)par4 + 0.2916666637692187 * 1.7142857F - 1.875 * 0.16;
         double var30 = (double)par4 + 1.7407408F * 0.2872340367249421 + 0.13902438296795214 * 2.1578948F;
         var5.addVertexWithUV(var24, (double)((float)par3 + var17), (double)(par4 + 1), var13, var11);
         var5.addVertexWithUV(var32, (double)(par3 + 0), (double)(par4 + 1), var13, var15);
         var5.addVertexWithUV(var32, (double)(par3 + 0), (double)(par4 + 0), var9, var15);
         var5.addVertexWithUV(var24, (double)((float)par3 + var17), (double)(par4 + 0), var9, var11);
         var5.addVertexWithUV(var26, (double)((float)par3 + var17), (double)(par4 + 0), var13, var11);
         var5.addVertexWithUV(var18, (double)(par3 + 0), (double)(par4 + 0), var13, var15);
         var5.addVertexWithUV(var18, (double)(par3 + 0), (double)(par4 + 1), var9, var15);
         var5.addVertexWithUV(var26, (double)((float)par3 + var17), (double)(par4 + 1), var9, var11);
         var9 = (double)var7.method_313();
         var11 = (double)var7.method_310();
         var13 = (double)var7.method_311();
         var15 = (double)var7.method_312();
         var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17), var30, var13, var11);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), var22, var13, var15);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), var22, var9, var15);
         var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17), var30, var9, var11);
         var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17), var28, var13, var11);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), var20, var13, var15);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), var20, var9, var15);
         var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17), var28, var9, var11);
         var32 = (double)par2 + 0.02564102564102564 * 19.5 - 4.090909085367337 * 0.12222222F;
         var18 = (double)par2 + 2.2121212F * 0.22602739356923768 + 0.68041235F * 0.7348485054213926;
         var20 = (double)par4 + 1.375 * 0.36363636363636365 - 0.55232556455196 * 0.9052632F;
         var22 = (double)par4 + 2.1935484F * 0.2279411708762078 + 0.006944444444444444 * 72.0;
         var24 = (double)par2 + 0.42028984F * 1.1896552029780068 - 0.34482759612919206 * 1.16F;
         var26 = (double)par2 + 0.3977272587189502 * 1.2571429F + 0.29047618470494724 * 1.3770492F;
         var28 = (double)par4 + 1.6470588F * 0.30357142469408566 - 0.5416667F * 0.7384615113749317;
         var30 = (double)par4 + 0.6F * 0.8333333002196431 + 1.519999945640566 * 0.2631579F;
         var5.addVertexWithUV(var24, (double)((float)par3 + var17), (double)(par4 + 0), var9, var11);
         var5.addVertexWithUV(var32, (double)(par3 + 0), (double)(par4 + 0), var9, var15);
         var5.addVertexWithUV(var32, (double)(par3 + 0), (double)(par4 + 1), var13, var15);
         var5.addVertexWithUV(var24, (double)((float)par3 + var17), (double)(par4 + 1), var13, var11);
         var5.addVertexWithUV(var26, (double)((float)par3 + var17), (double)(par4 + 1), var9, var11);
         var5.addVertexWithUV(var18, (double)(par3 + 0), (double)(par4 + 1), var9, var15);
         var5.addVertexWithUV(var18, (double)(par3 + 0), (double)(par4 + 0), var13, var15);
         var5.addVertexWithUV(var26, (double)((float)par3 + var17), (double)(par4 + 0), var13, var11);
         var9 = (double)var6.method_313();
         var11 = (double)var6.method_310();
         var13 = (double)var6.method_311();
         var15 = (double)var6.method_312();
         var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17), var30, var9, var11);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), var22, var9, var15);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), var22, var13, var15);
         var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17), var30, var13, var11);
         var5.addVertexWithUV((double)(par2 + 1), (double)((float)par3 + var17), var28, var9, var11);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), var20, var9, var15);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), var20, var13, var15);
         var5.addVertexWithUV((double)(par2 + 0), (double)((float)par3 + var17), var28, var13, var11);
      }

      return true;
   }

   public boolean renderBlockRedstoneWire(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      IIcon var7 = BlockRedstoneWire.getRedstoneWireIcon("cross");
      IIcon var8 = BlockRedstoneWire.getRedstoneWireIcon("line");
      IIcon var9 = BlockRedstoneWire.getRedstoneWireIcon("cross_overlay");
      IIcon var10 = BlockRedstoneWire.getRedstoneWireIcon("line_overlay");
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      float var11 = (float)var6 / (float)15;
      float var12 = var11 * 5.0F * 0.120000005F + 0.0125F * 32.0F;
      if (var6 == 0) {
         var12 = 0.09512195F * 3.1538463F;
      }

      float var13 = var11 * var11 * 0.86935484F * 0.8051948F - 4.875F * 0.102564104F;
      float var14 = var11 * var11 * 0.12413793F * 4.8333335F - 0.10909091F * 6.4166665F;
      if (var13 < 0.0F) {
         var13 = 0.0F;
      }

      if (var14 < 0.0F) {
         var14 = 0.0F;
      }

      var5.setColorOpaque_F(var12, var13, var14);
      double var15 = 0.038651314698201 * 0.40425533F;
      double var17 = 0.04520089252036996 * 0.34567901F;
      boolean var19 = BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2 - 1, par3, par4, 1)
         || !this.blockAccess.a_(par2 - 1, par3, par4).isBlockNormalCube()
            && BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2 - 1, par3 - 1, par4, -1);
      boolean var20 = BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2 + 1, par3, par4, 3)
         || !this.blockAccess.a_(par2 + 1, par3, par4).isBlockNormalCube()
            && BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2 + 1, par3 - 1, par4, -1);
      boolean var21 = BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2, par3, par4 - 1, 2)
         || !this.blockAccess.a_(par2, par3, par4 - 1).isBlockNormalCube()
            && BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2, par3 - 1, par4 - 1, -1);
      boolean var22 = BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2, par3, par4 + 1, 0)
         || !this.blockAccess.a_(par2, par3, par4 + 1).isBlockNormalCube()
            && BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2, par3 - 1, par4 + 1, -1);
      if (!this.blockAccess.a_(par2, par3 + 1, par4).isBlockNormalCube()) {
         if (this.blockAccess.a_(par2 - 1, par3, par4).isBlockNormalCube()
            && BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2 - 1, par3 + 1, par4, -1)) {
            var19 = true;
         }

         if (this.blockAccess.a_(par2 + 1, par3, par4).isBlockNormalCube()
            && BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2 + 1, par3 + 1, par4, -1)) {
            var20 = true;
         }

         if (this.blockAccess.a_(par2, par3, par4 - 1).isBlockNormalCube()
            && BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2, par3 + 1, par4 - 1, -1)) {
            var21 = true;
         }

         if (this.blockAccess.a_(par2, par3, par4 + 1).isBlockNormalCube()
            && BlockRedstoneWire.isPowerProviderOrWire(this.blockAccess, par2, par3 + 1, par4 + 1, -1)) {
            var22 = true;
         }
      }

      float var23 = (float)(par2 + 0);
      float var24 = (float)(par2 + 1);
      float var25 = (float)(par4 + 0);
      float var26 = (float)(par4 + 1);
      int var27 = 0;
      if ((var19 || var20) && !var21 && !var22) {
         var27 = 1;
      }

      if ((var21 || var22) && !var20 && !var19) {
         var27 = 2;
      }

      if (var27 == 0) {
         int var28 = 0;
         int var29 = 0;
         int var30 = 16;
         int var31 = 16;
         boolean var32 = true;
         if (!var19) {
            var23 += 0.27294305F * 1.1449275F;
         }

         if (!var19) {
            var28 += 5;
         }

         if (!var20) {
            var24 -= 4.5555553F * 0.06859756F;
         }

         if (!var20) {
            var30 -= 5;
         }

         if (!var21) {
            var25 += 0.15427215F * 2.025641F;
         }

         if (!var21) {
            var29 += 5;
         }

         if (!var22) {
            var26 -= 1.0096153F * 0.30952382F;
         }

         if (!var22) {
            var31 -= 5;
         }

         var5.addVertexWithUV(
            (double)var24,
            (double)par3 + 0.013221154452340166 * 1.1818181F,
            (double)var26,
            (double)var7.getInterpolatedU((double)var30),
            (double)var7.getInterpolatedV((double)var31)
         );
         var5.addVertexWithUV(
            (double)var24,
            (double)par3 + 2.5 * 0.00625,
            (double)var25,
            (double)var7.getInterpolatedU((double)var30),
            (double)var7.getInterpolatedV((double)var29)
         );
         var5.addVertexWithUV(
            (double)var23,
            (double)par3 + 0.008144946643241991 * 1.9183674F,
            (double)var25,
            (double)var7.getInterpolatedU((double)var28),
            (double)var7.getInterpolatedV((double)var29)
         );
         var5.addVertexWithUV(
            (double)var23,
            (double)par3 + 0.006283967521583879 * 2.4864864F,
            (double)var26,
            (double)var7.getInterpolatedU((double)var28),
            (double)var7.getInterpolatedV((double)var31)
         );
         var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
         var5.addVertexWithUV(
            (double)var24,
            (double)par3 + 0.02649456411881803 * 0.5897436F,
            (double)var26,
            (double)var9.getInterpolatedU((double)var30),
            (double)var9.getInterpolatedV((double)var31)
         );
         var5.addVertexWithUV(
            (double)var24,
            (double)par3 + 0.75 * 0.020833333333333332,
            (double)var25,
            (double)var9.getInterpolatedU((double)var30),
            (double)var9.getInterpolatedV((double)var29)
         );
         var5.addVertexWithUV(
            (double)var23,
            (double)par3 + 0.015451388929821092 * 1.011236F,
            (double)var25,
            (double)var9.getInterpolatedU((double)var28),
            (double)var9.getInterpolatedV((double)var29)
         );
         var5.addVertexWithUV(
            (double)var23,
            (double)par3 + 11.142858F * 0.0014022435383096033,
            (double)var26,
            (double)var9.getInterpolatedU((double)var28),
            (double)var9.getInterpolatedV((double)var31)
         );
      } else if (var27 == 1) {
         var5.addVertexWithUV(
            (double)var24, (double)par3 + 0.013208763503454412 * 1.1829268F, (double)var26, (double)var8.method_311(), (double)var8.method_312()
         );
         var5.addVertexWithUV((double)var24, (double)par3 + 0.00976562485448085 * 1.6F, (double)var25, (double)var8.method_311(), (double)var8.method_310());
         var5.addVertexWithUV((double)var23, (double)par3 + 1.5 * 0.010416666666666666, (double)var25, (double)var8.method_313(), (double)var8.method_310());
         var5.addVertexWithUV(
            (double)var23, (double)par3 + 1.6666666F * 0.009375000223517423, (double)var26, (double)var8.method_313(), (double)var8.method_312()
         );
         var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
         var5.addVertexWithUV(
            (double)var24, (double)par3 + 0.02507267560026115 * 0.6231884F, (double)var26, (double)var10.method_311(), (double)var10.method_312()
         );
         var5.addVertexWithUV(
            (double)var24, (double)par3 + 0.0022035256679672544 * 7.090909F, (double)var25, (double)var10.method_311(), (double)var10.method_310()
         );
         var5.addVertexWithUV((double)var23, (double)par3 + 0.013020832815931924 * 1.2F, (double)var25, (double)var10.method_313(), (double)var10.method_310());
         var5.addVertexWithUV((double)var23, (double)par3 + 0.001488095238095238 * 10.5, (double)var26, (double)var10.method_313(), (double)var10.method_312());
      } else {
         var5.addVertexWithUV(
            (double)var24, (double)par3 + 0.5925926F * 0.026367187303549144, (double)var26, (double)var8.method_311(), (double)var8.method_312()
         );
         var5.addVertexWithUV((double)var24, (double)par3 + 1.2375F * 0.01262626311278153, (double)var25, (double)var8.method_313(), (double)var8.method_312());
         var5.addVertexWithUV((double)var23, (double)par3 + 0.4375 * 0.03571428571428571, (double)var25, (double)var8.method_313(), (double)var8.method_310());
         var5.addVertexWithUV(
            (double)var23, (double)par3 + 0.0028994845645893192 * 5.388889F, (double)var26, (double)var8.method_311(), (double)var8.method_310()
         );
         var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
         var5.addVertexWithUV(
            (double)var24, (double)par3 + 1.2424242F * 0.012576219439063308, (double)var26, (double)var10.method_311(), (double)var10.method_312()
         );
         var5.addVertexWithUV(
            (double)var24, (double)par3 + 0.003710937367286538 * 4.2105265F, (double)var25, (double)var10.method_313(), (double)var10.method_312()
         );
         var5.addVertexWithUV(
            (double)var23, (double)par3 + 0.4387755F * 0.035610465165640676, (double)var25, (double)var10.method_313(), (double)var10.method_310()
         );
         var5.addVertexWithUV(
            (double)var23, (double)par3 + 1.8780488F * 0.00831980520768569, (double)var26, (double)var10.method_311(), (double)var10.method_310()
         );
      }

      if (!this.blockAccess.a_(par2, par3 + 1, par4).isBlockNormalCube()) {
         float var33 = 0.008544922F * 2.56F;
         if (this.blockAccess.a_(par2 - 1, par3, par4).isBlockNormalCube() && this.blockAccess.a_(par2 - 1, par3 + 1, par4) == Blocks.redstone_wire) {
            var5.setColorOpaque_F(var12, var13, var14);
            var5.addVertexWithUV(
               (double)par2 + 0.16875000553205627 * 0.09259259F,
               (double)((float)(par3 + 1) + 0.21212122F * 0.103125F),
               (double)(par4 + 1),
               (double)var8.method_311(),
               (double)var8.method_310()
            );
            var5.addVertexWithUV(
               (double)par2 + 0.59090906F * 0.026442308904680332, (double)(par3 + 0), (double)(par4 + 1), (double)var8.method_313(), (double)var8.method_310()
            );
            var5.addVertexWithUV(
               (double)par2 + 0.004766949306648038 * 3.2777777F, (double)(par3 + 0), (double)(par4 + 0), (double)var8.method_313(), (double)var8.method_312()
            );
            var5.addVertexWithUV(
               (double)par2 + 2.0588236F * 0.007589285507494095,
               (double)((float)(par3 + 1) + 0.012664474F * 1.7272727F),
               (double)(par4 + 0),
               (double)var8.method_311(),
               (double)var8.method_312()
            );
            var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            var5.addVertexWithUV(
               (double)par2 + 0.5744681F * 0.027199074494382896,
               (double)((float)(par3 + 1) + 0.24528302F * 0.08918269F),
               (double)(par4 + 1),
               (double)var10.method_311(),
               (double)var10.method_310()
            );
            var5.addVertexWithUV(
               (double)par2 + 1.3387097F * 0.011671686445244312, (double)(par3 + 0), (double)(par4 + 1), (double)var10.method_313(), (double)var10.method_310()
            );
            var5.addVertexWithUV(
               (double)par2 + 0.8269231F * 0.018895348941976798, (double)(par3 + 0), (double)(par4 + 0), (double)var10.method_313(), (double)var10.method_312()
            );
            var5.addVertexWithUV(
               (double)par2 + 0.03125 * 0.5,
               (double)((float)(par3 + 1) + 0.5689655F * 0.03844697F),
               (double)(par4 + 0),
               (double)var10.method_311(),
               (double)var10.method_312()
            );
         }

         if (this.blockAccess.a_(par2 + 1, par3, par4).isBlockNormalCube() && this.blockAccess.a_(par2 + 1, par3 + 1, par4) == Blocks.redstone_wire) {
            var5.setColorOpaque_F(var12, var13, var14);
            var5.addVertexWithUV(
               (double)(par2 + 1) - 0.7083333F * 0.02205882414814512,
               (double)(par3 + 0),
               (double)(par4 + 1),
               (double)var8.method_313(),
               (double)var8.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1) - 0.006904069920563585 * 2.2631578F,
               (double)((float)(par3 + 1) + 0.8764045F * 0.024959935F),
               (double)(par4 + 1),
               (double)var8.method_311(),
               (double)var8.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1) - 0.00599315052834209 * 2.607143F,
               (double)((float)(par3 + 1) + 0.72727275F * 0.030078124F),
               (double)(par4 + 0),
               (double)var8.method_311(),
               (double)var8.method_310()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1) - 0.16406249694409786 * 0.0952381F,
               (double)(par3 + 0),
               (double)(par4 + 0),
               (double)var8.method_313(),
               (double)var8.method_310()
            );
            var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            var5.addVertexWithUV(
               (double)(par2 + 1) - 0.026562498891726183 * 0.5882353F,
               (double)(par3 + 0),
               (double)(par4 + 1),
               (double)var10.method_313(),
               (double)var10.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1) - 9.0 * 0.001736111111111111,
               (double)((float)(par3 + 1) + 0.0030252659F * 7.230769F),
               (double)(par4 + 1),
               (double)var10.method_311(),
               (double)var10.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1) - 1.2096775F * 0.012916666256056905,
               (double)((float)(par3 + 1) + 0.09393382F * 0.23287672F),
               (double)(par4 + 0),
               (double)var10.method_311(),
               (double)var10.method_310()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1) - 0.29166666F * 0.05357143039606062,
               (double)(par3 + 0),
               (double)(par4 + 0),
               (double)var10.method_313(),
               (double)var10.method_310()
            );
         }

         if (this.blockAccess.a_(par2, par3, par4 - 1).isBlockNormalCube() && this.blockAccess.a_(par2, par3 + 1, par4 - 1) == Blocks.redstone_wire) {
            var5.setColorOpaque_F(var12, var13, var14);
            var5.addVertexWithUV(
               (double)(par2 + 1), (double)(par3 + 0), (double)par4 + 7.0 * 0.002232142857142857, (double)var8.method_313(), (double)var8.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1),
               (double)((float)(par3 + 1) + 0.008242753F * 2.6538463F),
               (double)par4 + 0.57894737F * 0.0269886365098771,
               (double)var8.method_311(),
               (double)var8.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 0),
               (double)((float)(par3 + 1) + 0.0046875F * 4.6666665F),
               (double)par4 + 0.014295212185830778 * 1.0930233F,
               (double)var8.method_311(),
               (double)var8.method_310()
            );
            var5.addVertexWithUV(
               (double)(par2 + 0), (double)(par3 + 0), (double)par4 + 0.61538464F * 0.025390624054125545, (double)var8.method_313(), (double)var8.method_310()
            );
            var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            var5.addVertexWithUV(
               (double)(par2 + 1), (double)(par3 + 0), (double)par4 + 1.0430107F * 0.014980670692234263, (double)var10.method_313(), (double)var10.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1),
               (double)((float)(par3 + 1) + 0.063875F * 0.34246576F),
               (double)par4 + 0.85555553F * 0.01826298746537512,
               (double)var10.method_311(),
               (double)var10.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 0),
               (double)((float)(par3 + 1) + 0.925F * 0.023648648F),
               (double)par4 + 0.013247282059409015 * 1.1794872F,
               (double)var10.method_311(),
               (double)var10.method_310()
            );
            var5.addVertexWithUV(
               (double)(par2 + 0), (double)(par3 + 0), (double)par4 + 1.0285715F * 0.015190971367072684, (double)var10.method_313(), (double)var10.method_310()
            );
         }

         if (this.blockAccess.a_(par2, par3, par4 + 1).isBlockNormalCube() && this.blockAccess.a_(par2, par3 + 1, par4 + 1) == Blocks.redstone_wire) {
            var5.setColorOpaque_F(var12, var13, var14);
            var5.addVertexWithUV(
               (double)(par2 + 1),
               (double)((float)(par3 + 1) + 4.2067308E-4F * 52.0F),
               (double)(par4 + 1) - 0.012936828437887245 * 1.2077922F,
               (double)var8.method_311(),
               (double)var8.method_310()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1),
               (double)(par3 + 0),
               (double)(par4 + 1) - 0.61538464F * 0.025390624054125545,
               (double)var8.method_313(),
               (double)var8.method_310()
            );
            var5.addVertexWithUV(
               (double)(par2 + 0),
               (double)(par3 + 0),
               (double)(par4 + 1) - 0.371134F * 0.04210069531576285,
               (double)var8.method_313(),
               (double)var8.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 0),
               (double)((float)(par3 + 1) + 0.009339888F * 2.3421052F),
               (double)(par4 + 1) - 0.011088709933266562 * 1.4090909F,
               (double)var8.method_311(),
               (double)var8.method_312()
            );
            var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            var5.addVertexWithUV(
               (double)(par2 + 1),
               (double)((float)(par3 + 1) + 0.06363636F * 0.34375F),
               (double)(par4 + 1) - 0.036305146931532035 * 0.43037975F,
               (double)var10.method_311(),
               (double)var10.method_310()
            );
            var5.addVertexWithUV(
               (double)(par2 + 1),
               (double)(par3 + 0),
               (double)(par4 + 1) - 0.72F * 0.021701388026553206,
               (double)var10.method_313(),
               (double)var10.method_310()
            );
            var5.addVertexWithUV(
               (double)(par2 + 0),
               (double)(par3 + 0),
               (double)(par4 + 1) - 1.1724138F * 0.013327205508534895,
               (double)var10.method_313(),
               (double)var10.method_312()
            );
            var5.addVertexWithUV(
               (double)(par2 + 0),
               (double)((float)(par3 + 1) + 1.4333333F * 0.015261629F),
               (double)(par4 + 1) - 0.028033088677591782 * 0.55737704F,
               (double)var10.method_311(),
               (double)var10.method_312()
            );
         }
      }

      return true;
   }

   public boolean renderBlockMinecartTrack(BlockRailBase par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      IIcon var7 = this.getBlockIconFromSideAndMetadata(par1, 0, var6);
      if (this.hasOverrideBlockTexture()) {
         var7 = this.overrideBlockTexture;
      }

      if (Config.method_414() && this.overrideBlockTexture == null) {
         var7 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, 1, var7);
      }

      if (par1.isPowered()) {
         var6 &= 7;
      }

      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      double var8 = (double)var7.method_313();
      double var10 = (double)var7.method_310();
      double var12 = (double)var7.method_311();
      double var14 = (double)var7.method_312();
      double var16 = 0.09821428738686507 * 0.6363636F;
      double var18 = (double)(par2 + 1);
      double var20 = (double)(par2 + 1);
      double var22 = (double)(par2 + 0);
      double var24 = (double)(par2 + 0);
      double var26 = (double)(par4 + 0);
      double var28 = (double)(par4 + 1);
      double var30 = (double)(par4 + 1);
      double var32 = (double)(par4 + 0);
      double var34 = (double)par3 + var16;
      double var36 = (double)par3 + var16;
      double var38 = (double)par3 + var16;
      double var40 = (double)par3 + var16;
      if (var6 == 1 || var6 == 2 || var6 == 3 || var6 == 7) {
         var18 = var24 = (double)(par2 + 1);
         var20 = var22 = (double)(par2 + 0);
         var26 = var28 = (double)(par4 + 1);
         var30 = var32 = (double)(par4 + 0);
      } else if (var6 == 8) {
         var18 = var20 = (double)(par2 + 0);
         var22 = var24 = (double)(par2 + 1);
         var26 = var32 = (double)(par4 + 1);
         var28 = var30 = (double)(par4 + 0);
      } else if (var6 == 9) {
         var18 = var24 = (double)(par2 + 0);
         var20 = var22 = (double)(par2 + 1);
         var26 = var28 = (double)(par4 + 0);
         var30 = var32 = (double)(par4 + 1);
      }

      if (var6 == 2 || var6 == 4) {
         var34++;
         var40++;
      } else if (var6 == 3 || var6 == 5) {
         var36++;
         var38++;
      }

      var5.addVertexWithUV(var18, var34, var26, var12, var10);
      var5.addVertexWithUV(var20, var36, var28, var12, var14);
      var5.addVertexWithUV(var22, var38, var30, var8, var14);
      var5.addVertexWithUV(var24, var40, var32, var8, var10);
      var5.addVertexWithUV(var24, var40, var32, var8, var10);
      var5.addVertexWithUV(var22, var38, var30, var8, var14);
      var5.addVertexWithUV(var20, var36, var28, var12, var14);
      var5.addVertexWithUV(var18, var34, var26, var12, var10);
      if (Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
         this.renderSnow(par2, par3, par4, 2.642857F * 0.018918919406553717);
      }

      return true;
   }

   public boolean renderBlockLadder(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      IIcon var6 = this.getBlockIconFromSide(par1, 0);
      if (this.hasOverrideBlockTexture()) {
         var6 = this.overrideBlockTexture;
      }

      int var7 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      if (Config.method_414() && this.overrideBlockTexture == null) {
         var6 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, var7, var6);
      }

      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      double var8 = (double)var6.method_313();
      double var10 = (double)var6.method_310();
      double var12 = (double)var6.method_311();
      double var14 = (double)var6.method_312();
      double var16 = 0.0;
      double var18 = 0.08999999704957022 * 0.5555556F;
      if (var7 == 5) {
         var5.addVertexWithUV((double)par2 + var18, (double)(par3 + 1) + var16, (double)(par4 + 1) + var16, var8, var10);
         var5.addVertexWithUV((double)par2 + var18, (double)(par3 + 0) - var16, (double)(par4 + 1) + var16, var8, var14);
         var5.addVertexWithUV((double)par2 + var18, (double)(par3 + 0) - var16, (double)(par4 + 0) - var16, var12, var14);
         var5.addVertexWithUV((double)par2 + var18, (double)(par3 + 1) + var16, (double)(par4 + 0) - var16, var12, var10);
      }

      if (var7 == 4) {
         var5.addVertexWithUV((double)(par2 + 1) - var18, (double)(par3 + 0) - var16, (double)(par4 + 1) + var16, var12, var14);
         var5.addVertexWithUV((double)(par2 + 1) - var18, (double)(par3 + 1) + var16, (double)(par4 + 1) + var16, var12, var10);
         var5.addVertexWithUV((double)(par2 + 1) - var18, (double)(par3 + 1) + var16, (double)(par4 + 0) - var16, var8, var10);
         var5.addVertexWithUV((double)(par2 + 1) - var18, (double)(par3 + 0) - var16, (double)(par4 + 0) - var16, var8, var14);
      }

      if (var7 == 3) {
         var5.addVertexWithUV((double)(par2 + 1) + var16, (double)(par3 + 0) - var16, (double)par4 + var18, var12, var14);
         var5.addVertexWithUV((double)(par2 + 1) + var16, (double)(par3 + 1) + var16, (double)par4 + var18, var12, var10);
         var5.addVertexWithUV((double)(par2 + 0) - var16, (double)(par3 + 1) + var16, (double)par4 + var18, var8, var10);
         var5.addVertexWithUV((double)(par2 + 0) - var16, (double)(par3 + 0) - var16, (double)par4 + var18, var8, var14);
      }

      if (var7 == 2) {
         var5.addVertexWithUV((double)(par2 + 1) + var16, (double)(par3 + 1) + var16, (double)(par4 + 1) - var18, var8, var10);
         var5.addVertexWithUV((double)(par2 + 1) + var16, (double)(par3 + 0) - var16, (double)(par4 + 1) - var18, var8, var14);
         var5.addVertexWithUV((double)(par2 + 0) - var16, (double)(par3 + 0) - var16, (double)(par4 + 1) - var18, var12, var14);
         var5.addVertexWithUV((double)(par2 + 0) - var16, (double)(par3 + 1) + var16, (double)(par4 + 1) - var18, var12, var10);
      }

      return true;
   }

   public boolean renderBlockVine(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      IIcon var6 = this.getBlockIconFromSide(par1, 0);
      if (this.hasOverrideBlockTexture()) {
         var6 = this.overrideBlockTexture;
      }

      int var7 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      if (Config.method_414() && this.overrideBlockTexture == null) {
         byte var8 = 0;
         if ((var7 & 1) != 0) {
            var8 = 2;
         } else if ((var7 & 2) != 0) {
            var8 = 5;
         } else if ((var7 & 4) != 0) {
            var8 = 3;
         } else if ((var7 & 8) != 0) {
            var8 = 4;
         }

         var6 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, var8, var6);
      }

      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var22 = CustomColorizer.getColorMultiplier(par1, this.blockAccess, par2, par3, par4);
      float var9 = (float)(var22 >> 16 & 0xFF) / (float)255;
      float var10 = (float)(var22 >> 8 & 0xFF) / (float)255;
      float var11 = (float)(var22 & 0xFF) / (float)255;
      var5.setColorOpaque_F(var9, var10, var11);
      double var12 = (double)var6.method_313();
      double var14 = (double)var6.method_310();
      double var16 = (double)var6.method_311();
      double var18 = (double)var6.method_312();
      double var20 = 0.13559322F * 0.3687500048079528;
      if ((var7 & 2) != 0) {
         var5.addVertexWithUV((double)par2 + var20, (double)(par3 + 1), (double)(par4 + 1), var12, var14);
         var5.addVertexWithUV((double)par2 + var20, (double)(par3 + 0), (double)(par4 + 1), var12, var18);
         var5.addVertexWithUV((double)par2 + var20, (double)(par3 + 0), (double)(par4 + 0), var16, var18);
         var5.addVertexWithUV((double)par2 + var20, (double)(par3 + 1), (double)(par4 + 0), var16, var14);
         var5.addVertexWithUV((double)par2 + var20, (double)(par3 + 1), (double)(par4 + 0), var16, var14);
         var5.addVertexWithUV((double)par2 + var20, (double)(par3 + 0), (double)(par4 + 0), var16, var18);
         var5.addVertexWithUV((double)par2 + var20, (double)(par3 + 0), (double)(par4 + 1), var12, var18);
         var5.addVertexWithUV((double)par2 + var20, (double)(par3 + 1), (double)(par4 + 1), var12, var14);
      }

      if ((var7 & 8) != 0) {
         var5.addVertexWithUV((double)(par2 + 1) - var20, (double)(par3 + 0), (double)(par4 + 1), var16, var18);
         var5.addVertexWithUV((double)(par2 + 1) - var20, (double)(par3 + 1), (double)(par4 + 1), var16, var14);
         var5.addVertexWithUV((double)(par2 + 1) - var20, (double)(par3 + 1), (double)(par4 + 0), var12, var14);
         var5.addVertexWithUV((double)(par2 + 1) - var20, (double)(par3 + 0), (double)(par4 + 0), var12, var18);
         var5.addVertexWithUV((double)(par2 + 1) - var20, (double)(par3 + 0), (double)(par4 + 0), var12, var18);
         var5.addVertexWithUV((double)(par2 + 1) - var20, (double)(par3 + 1), (double)(par4 + 0), var12, var14);
         var5.addVertexWithUV((double)(par2 + 1) - var20, (double)(par3 + 1), (double)(par4 + 1), var16, var14);
         var5.addVertexWithUV((double)(par2 + 1) - var20, (double)(par3 + 0), (double)(par4 + 1), var16, var18);
      }

      if ((var7 & 4) != 0) {
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), (double)par4 + var20, var16, var18);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 1), (double)par4 + var20, var16, var14);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 1), (double)par4 + var20, var12, var14);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), (double)par4 + var20, var12, var18);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), (double)par4 + var20, var12, var18);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 1), (double)par4 + var20, var12, var14);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 1), (double)par4 + var20, var16, var14);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), (double)par4 + var20, var16, var18);
      }

      if ((var7 & 1) != 0) {
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 1), (double)(par4 + 1) - var20, var12, var14);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), (double)(par4 + 1) - var20, var12, var18);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), (double)(par4 + 1) - var20, var16, var18);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 1), (double)(par4 + 1) - var20, var16, var14);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 1), (double)(par4 + 1) - var20, var16, var14);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 0), (double)(par4 + 1) - var20, var16, var18);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 0), (double)(par4 + 1) - var20, var12, var18);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 1), (double)(par4 + 1) - var20, var12, var14);
      }

      if (this.blockAccess.a_(par2, par3 + 1, par4).isBlockNormalCube()) {
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 1) - var20, (double)(par4 + 0), var12, var14);
         var5.addVertexWithUV((double)(par2 + 1), (double)(par3 + 1) - var20, (double)(par4 + 1), var12, var18);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 1) - var20, (double)(par4 + 1), var16, var18);
         var5.addVertexWithUV((double)(par2 + 0), (double)(par3 + 1) - var20, (double)(par4 + 0), var16, var14);
      }

      return true;
   }

   public boolean renderBlockStainedGlassPane(Block block, int x, int y, int z) {
      int var5 = this.blockAccess.getHeight();
      Tessellator var6 = Tessellator.instance;
      var6.setBrightness(block.getMixedBrightnessForBlock(this.blockAccess, x, y, z));
      int var7 = block.colorMultiplier(this.blockAccess, x, y, z);
      float var8 = (float)(var7 >> 16 & 0xFF) / (float)255;
      float var9 = (float)(var7 >> 8 & 0xFF) / (float)255;
      float var10 = (float)(var7 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var11 = (var8 * (float)30 + var9 * (float)59 + var10 * (float)11) / (float)100;
         float var12 = (var8 * (float)30 + var9 * (float)70) / (float)100;
         float var13 = (var8 * (float)30 + var10 * (float)70) / (float)100;
         var8 = var11;
         var9 = var12;
         var10 = var13;
      }

      var6.setColorOpaque_F(var8, var9, var10);
      boolean var85 = block instanceof BlockStainedGlassPane;
      int var86 = 0;
      IIcon var14;
      IIcon var87;
      if (this.hasOverrideBlockTexture()) {
         var87 = this.overrideBlockTexture;
         var14 = this.overrideBlockTexture;
      } else {
         var86 = this.blockAccess.getBlockMetadata(x, y, z);
         var87 = this.getBlockIconFromSideAndMetadata(block, 0, var86);
         var14 = var85 ? ((BlockStainedGlassPane)block).func_150104_b(var86) : ((BlockPane)block).func_150097_e();
      }

      IIcon var15 = var87;
      boolean var16 = true;
      boolean var17 = true;
      if (Config.method_414() && this.overrideBlockTexture == null) {
         IIcon var18 = ConnectedTextures.method_574(this.blockAccess, block, x, y, z, 4, var87);
         IIcon var19 = ConnectedTextures.method_574(this.blockAccess, block, x, y, z, 3, var87);
         if (var18 != var87 || var19 != var87) {
            BlockPane var20 = (BlockPane)block;
            var16 = this.blockAccess.a_(x, y + 1, z) != block || this.blockAccess.getBlockMetadata(x, y + 1, z) != var86;
            var17 = this.blockAccess.a_(x, y - 1, z) != block || this.blockAccess.getBlockMetadata(x, y - 1, z) != var86;
         }

         var87 = var18;
         var15 = var19;
      }

      double var88 = (double)var87.method_313();
      double var89 = (double)var87.getInterpolatedU((double)7);
      double var22 = (double)var87.getInterpolatedU((double)9);
      double var24 = (double)var87.method_311();
      double var26 = (double)var87.method_310();
      double var28 = (double)var87.method_312();
      double var30 = (double)var15.method_313();
      double var32 = (double)var15.getInterpolatedU((double)7);
      double var34 = (double)var15.getInterpolatedU((double)9);
      double var36 = (double)var15.method_311();
      double var38 = (double)var15.method_310();
      double var40 = (double)var15.method_312();
      double var42 = (double)var14.getInterpolatedU((double)7);
      double var44 = (double)var14.getInterpolatedU((double)9);
      double var46 = (double)var14.method_310();
      double var48 = (double)var14.method_312();
      double var50 = (double)var14.getInterpolatedV((double)7);
      double var52 = (double)var14.getInterpolatedV((double)9);
      double var54 = (double)x;
      double var56 = (double)(x + 1);
      double var58 = (double)z;
      double var60 = (double)(z + 1);
      double var62 = (double)x + 2.8636362899310353 * 0.17460318F - 0.06414473674149147 * 0.974359F;
      double var64 = (double)x + 0.28431371751541107 * 1.7586207F + 0.48F * 0.13020833624371644;
      double var66 = (double)z + 49.00000100396576 * 0.010204081F - 0.9583333F * 0.0652173926564381;
      double var68 = (double)z + 0.29508197F * 1.6944444107788588 + 2.0 * 0.03125;
      boolean var70 = var85
         ? ((BlockStainedGlassPane)block).canPaneConnectToBlock(this.blockAccess.a_(x, y, z - 1))
         : ((BlockPane)block).canPaneConnectToBlock(this.blockAccess.a_(x, y, z - 1));
      boolean var71 = var85
         ? ((BlockStainedGlassPane)block).canPaneConnectToBlock(this.blockAccess.a_(x, y, z + 1))
         : ((BlockPane)block).canPaneConnectToBlock(this.blockAccess.a_(x, y, z + 1));
      boolean var72 = var85
         ? ((BlockStainedGlassPane)block).canPaneConnectToBlock(this.blockAccess.a_(x - 1, y, z))
         : ((BlockPane)block).canPaneConnectToBlock(this.blockAccess.a_(x - 1, y, z));
      boolean var73 = var85
         ? ((BlockStainedGlassPane)block).canPaneConnectToBlock(this.blockAccess.a_(x + 1, y, z))
         : ((BlockPane)block).canPaneConnectToBlock(this.blockAccess.a_(x + 1, y, z));
      double var74 = 0.0010740740479919324 * 0.9310345F;
      double var76 = 1.7894737F * 0.5582647156691677;
      double var78 = 6.6666665F * 1.5000000357627877E-4;
      boolean var80 = !var70 && !var71 && !var72 && !var73;
      double var81 = (double)y + 8.5 * 0.11752941176470588;
      double var83 = (double)y + 7.083333157416852E-4 * 1.4117647F;
      if (!var16) {
         var81 = (double)(y + 1);
      }

      if (!var17) {
         var83 = (double)y;
      }

      if (!var72 && !var80) {
         if (!var70 && !var71) {
            var6.addVertexWithUV(var62, var81, var66, var89, var26);
            var6.addVertexWithUV(var62, var83, var66, var89, var28);
            var6.addVertexWithUV(var62, var83, var68, var22, var28);
            var6.addVertexWithUV(var62, var81, var68, var22, var26);
         }
      } else if (var72 && var73) {
         if (!var70) {
            var6.addVertexWithUV(var56, var81, var66, var36, var38);
            var6.addVertexWithUV(var56, var83, var66, var36, var40);
            var6.addVertexWithUV(var54, var83, var66, var30, var40);
            var6.addVertexWithUV(var54, var81, var66, var30, var38);
         } else {
            var6.addVertexWithUV(var62, var81, var66, var32, var38);
            var6.addVertexWithUV(var62, var83, var66, var32, var40);
            var6.addVertexWithUV(var54, var83, var66, var30, var40);
            var6.addVertexWithUV(var54, var81, var66, var30, var38);
            var6.addVertexWithUV(var56, var81, var66, var36, var38);
            var6.addVertexWithUV(var56, var83, var66, var36, var40);
            var6.addVertexWithUV(var64, var83, var66, var34, var40);
            var6.addVertexWithUV(var64, var81, var66, var34, var38);
         }

         if (!var71) {
            var6.addVertexWithUV(var54, var81, var68, var30, var38);
            var6.addVertexWithUV(var54, var83, var68, var30, var40);
            var6.addVertexWithUV(var56, var83, var68, var36, var40);
            var6.addVertexWithUV(var56, var81, var68, var36, var38);
         } else {
            var6.addVertexWithUV(var54, var81, var68, var30, var38);
            var6.addVertexWithUV(var54, var83, var68, var30, var40);
            var6.addVertexWithUV(var62, var83, var68, var32, var40);
            var6.addVertexWithUV(var62, var81, var68, var32, var38);
            var6.addVertexWithUV(var64, var81, var68, var34, var38);
            var6.addVertexWithUV(var64, var83, var68, var34, var40);
            var6.addVertexWithUV(var56, var83, var68, var36, var40);
            var6.addVertexWithUV(var56, var81, var68, var36, var38);
         }

         if (var16) {
            var6.addVertexWithUV(var54, var81, var68, var44, var46);
            var6.addVertexWithUV(var56, var81, var68, var44, var48);
            var6.addVertexWithUV(var56, var81, var66, var42, var48);
            var6.addVertexWithUV(var54, var81, var66, var42, var46);
         }

         if (var17) {
            var6.addVertexWithUV(var56, var83, var68, var42, var48);
            var6.addVertexWithUV(var54, var83, var68, var42, var46);
            var6.addVertexWithUV(var54, var83, var66, var44, var46);
            var6.addVertexWithUV(var56, var83, var66, var44, var48);
         }
      } else {
         if (!var70 && !var80) {
            var6.addVertexWithUV(var64, var81, var66, var34, var38);
            var6.addVertexWithUV(var64, var83, var66, var34, var40);
            var6.addVertexWithUV(var54, var83, var66, var30, var40);
            var6.addVertexWithUV(var54, var81, var66, var30, var38);
         } else {
            var6.addVertexWithUV(var62, var81, var66, var32, var38);
            var6.addVertexWithUV(var62, var83, var66, var32, var40);
            var6.addVertexWithUV(var54, var83, var66, var30, var40);
            var6.addVertexWithUV(var54, var81, var66, var30, var38);
         }

         if (!var71 && !var80) {
            var6.addVertexWithUV(var54, var81, var68, var30, var38);
            var6.addVertexWithUV(var54, var83, var68, var30, var40);
            var6.addVertexWithUV(var64, var83, var68, var34, var40);
            var6.addVertexWithUV(var64, var81, var68, var34, var38);
         } else {
            var6.addVertexWithUV(var54, var81, var68, var30, var38);
            var6.addVertexWithUV(var54, var83, var68, var30, var40);
            var6.addVertexWithUV(var62, var83, var68, var32, var40);
            var6.addVertexWithUV(var62, var81, var68, var32, var38);
         }

         if (var16) {
            var6.addVertexWithUV(var54, var81, var68, var44, var46);
            var6.addVertexWithUV(var62, var81, var68, var44, var50);
            var6.addVertexWithUV(var62, var81, var66, var42, var50);
            var6.addVertexWithUV(var54, var81, var66, var42, var46);
         }

         if (var17) {
            var6.addVertexWithUV(var62, var83, var68, var42, var50);
            var6.addVertexWithUV(var54, var83, var68, var42, var46);
            var6.addVertexWithUV(var54, var83, var66, var44, var46);
            var6.addVertexWithUV(var62, var83, var66, var44, var50);
         }
      }

      if ((var73 || var80) && !var72) {
         if (!var71 && !var80) {
            var6.addVertexWithUV(var62, var81, var68, var32, var38);
            var6.addVertexWithUV(var62, var83, var68, var32, var40);
            var6.addVertexWithUV(var56, var83, var68, var36, var40);
            var6.addVertexWithUV(var56, var81, var68, var36, var38);
         } else {
            var6.addVertexWithUV(var64, var81, var68, var34, var38);
            var6.addVertexWithUV(var64, var83, var68, var34, var40);
            var6.addVertexWithUV(var56, var83, var68, var36, var40);
            var6.addVertexWithUV(var56, var81, var68, var36, var38);
         }

         if (!var70 && !var80) {
            var6.addVertexWithUV(var56, var81, var66, var36, var38);
            var6.addVertexWithUV(var56, var83, var66, var36, var40);
            var6.addVertexWithUV(var62, var83, var66, var32, var40);
            var6.addVertexWithUV(var62, var81, var66, var32, var38);
         } else {
            var6.addVertexWithUV(var56, var81, var66, var36, var38);
            var6.addVertexWithUV(var56, var83, var66, var36, var40);
            var6.addVertexWithUV(var64, var83, var66, var34, var40);
            var6.addVertexWithUV(var64, var81, var66, var34, var38);
         }

         if (var16) {
            var6.addVertexWithUV(var64, var81, var68, var44, var52);
            var6.addVertexWithUV(var56, var81, var68, var44, var46);
            var6.addVertexWithUV(var56, var81, var66, var42, var46);
            var6.addVertexWithUV(var64, var81, var66, var42, var52);
         }

         if (var17) {
            var6.addVertexWithUV(var56, var83, var68, var42, var48);
            var6.addVertexWithUV(var64, var83, var68, var42, var52);
            var6.addVertexWithUV(var64, var83, var66, var44, var52);
            var6.addVertexWithUV(var56, var83, var66, var44, var48);
         }
      } else if (!var73 && !var70 && !var71) {
         var6.addVertexWithUV(var64, var81, var68, var89, var26);
         var6.addVertexWithUV(var64, var83, var68, var89, var28);
         var6.addVertexWithUV(var64, var83, var66, var22, var28);
         var6.addVertexWithUV(var64, var81, var66, var22, var26);
      }

      if (!var70 && !var80) {
         if (!var73 && !var72) {
            var6.addVertexWithUV(var64, var81, var66, var34, var38);
            var6.addVertexWithUV(var64, var83, var66, var34, var40);
            var6.addVertexWithUV(var62, var83, var66, var32, var40);
            var6.addVertexWithUV(var62, var81, var66, var32, var38);
         }
      } else if (var70 && var71) {
         if (!var72) {
            var6.addVertexWithUV(var62, var81, var58, var88, var26);
            var6.addVertexWithUV(var62, var83, var58, var88, var28);
            var6.addVertexWithUV(var62, var83, var60, var24, var28);
            var6.addVertexWithUV(var62, var81, var60, var24, var26);
         } else {
            var6.addVertexWithUV(var62, var81, var58, var88, var26);
            var6.addVertexWithUV(var62, var83, var58, var88, var28);
            var6.addVertexWithUV(var62, var83, var66, var89, var28);
            var6.addVertexWithUV(var62, var81, var66, var89, var26);
            var6.addVertexWithUV(var62, var81, var68, var22, var26);
            var6.addVertexWithUV(var62, var83, var68, var22, var28);
            var6.addVertexWithUV(var62, var83, var60, var24, var28);
            var6.addVertexWithUV(var62, var81, var60, var24, var26);
         }

         if (!var73) {
            var6.addVertexWithUV(var64, var81, var60, var24, var26);
            var6.addVertexWithUV(var64, var83, var60, var24, var28);
            var6.addVertexWithUV(var64, var83, var58, var88, var28);
            var6.addVertexWithUV(var64, var81, var58, var88, var26);
         } else {
            var6.addVertexWithUV(var64, var81, var66, var89, var26);
            var6.addVertexWithUV(var64, var83, var66, var89, var28);
            var6.addVertexWithUV(var64, var83, var58, var88, var28);
            var6.addVertexWithUV(var64, var81, var58, var88, var26);
            var6.addVertexWithUV(var64, var81, var60, var24, var26);
            var6.addVertexWithUV(var64, var83, var60, var24, var28);
            var6.addVertexWithUV(var64, var83, var68, var22, var28);
            var6.addVertexWithUV(var64, var81, var68, var22, var26);
         }

         if (var16) {
            var6.addVertexWithUV(var64, var81, var58, var44, var46);
            var6.addVertexWithUV(var62, var81, var58, var42, var46);
            var6.addVertexWithUV(var62, var81, var60, var42, var48);
            var6.addVertexWithUV(var64, var81, var60, var44, var48);
         }

         if (var17) {
            var6.addVertexWithUV(var62, var83, var58, var42, var46);
            var6.addVertexWithUV(var64, var83, var58, var44, var46);
            var6.addVertexWithUV(var64, var83, var60, var44, var48);
            var6.addVertexWithUV(var62, var83, var60, var42, var48);
         }
      } else {
         if (!var72 && !var80) {
            var6.addVertexWithUV(var62, var81, var58, var88, var26);
            var6.addVertexWithUV(var62, var83, var58, var88, var28);
            var6.addVertexWithUV(var62, var83, var68, var22, var28);
            var6.addVertexWithUV(var62, var81, var68, var22, var26);
         } else {
            var6.addVertexWithUV(var62, var81, var58, var88, var26);
            var6.addVertexWithUV(var62, var83, var58, var88, var28);
            var6.addVertexWithUV(var62, var83, var66, var89, var28);
            var6.addVertexWithUV(var62, var81, var66, var89, var26);
         }

         if (!var73 && !var80) {
            var6.addVertexWithUV(var64, var81, var68, var22, var26);
            var6.addVertexWithUV(var64, var83, var68, var22, var28);
            var6.addVertexWithUV(var64, var83, var58, var88, var28);
            var6.addVertexWithUV(var64, var81, var58, var88, var26);
         } else {
            var6.addVertexWithUV(var64, var81, var66, var89, var26);
            var6.addVertexWithUV(var64, var83, var66, var89, var28);
            var6.addVertexWithUV(var64, var83, var58, var88, var28);
            var6.addVertexWithUV(var64, var81, var58, var88, var26);
         }

         if (var16) {
            var6.addVertexWithUV(var64, var81, var58, var44, var46);
            var6.addVertexWithUV(var62, var81, var58, var42, var46);
            var6.addVertexWithUV(var62, var81, var66, var42, var50);
            var6.addVertexWithUV(var64, var81, var66, var44, var50);
         }

         if (var17) {
            var6.addVertexWithUV(var62, var83, var58, var42, var46);
            var6.addVertexWithUV(var64, var83, var58, var44, var46);
            var6.addVertexWithUV(var64, var83, var66, var44, var50);
            var6.addVertexWithUV(var62, var83, var66, var42, var50);
         }
      }

      if ((var71 || var80) && !var70) {
         if (!var72 && !var80) {
            var6.addVertexWithUV(var62, var81, var66, var89, var26);
            var6.addVertexWithUV(var62, var83, var66, var89, var28);
            var6.addVertexWithUV(var62, var83, var60, var24, var28);
            var6.addVertexWithUV(var62, var81, var60, var24, var26);
         } else {
            var6.addVertexWithUV(var62, var81, var68, var22, var26);
            var6.addVertexWithUV(var62, var83, var68, var22, var28);
            var6.addVertexWithUV(var62, var83, var60, var24, var28);
            var6.addVertexWithUV(var62, var81, var60, var24, var26);
         }

         if (!var73 && !var80) {
            var6.addVertexWithUV(var64, var81, var60, var24, var26);
            var6.addVertexWithUV(var64, var83, var60, var24, var28);
            var6.addVertexWithUV(var64, var83, var66, var89, var28);
            var6.addVertexWithUV(var64, var81, var66, var89, var26);
         } else {
            var6.addVertexWithUV(var64, var81, var60, var24, var26);
            var6.addVertexWithUV(var64, var83, var60, var24, var28);
            var6.addVertexWithUV(var64, var83, var68, var22, var28);
            var6.addVertexWithUV(var64, var81, var68, var22, var26);
         }

         if (var16) {
            var6.addVertexWithUV(var64, var81, var68, var44, var52);
            var6.addVertexWithUV(var62, var81, var68, var42, var52);
            var6.addVertexWithUV(var62, var81, var60, var42, var48);
            var6.addVertexWithUV(var64, var81, var60, var44, var48);
         }

         if (var17) {
            var6.addVertexWithUV(var62, var83, var68, var42, var52);
            var6.addVertexWithUV(var64, var83, var68, var44, var52);
            var6.addVertexWithUV(var64, var83, var60, var44, var48);
            var6.addVertexWithUV(var62, var83, var60, var42, var48);
         }
      } else if (!var71 && !var73 && !var72) {
         var6.addVertexWithUV(var62, var81, var68, var32, var38);
         var6.addVertexWithUV(var62, var83, var68, var32, var40);
         var6.addVertexWithUV(var64, var83, var68, var34, var40);
         var6.addVertexWithUV(var64, var81, var68, var34, var38);
      }

      if (var16) {
         var6.addVertexWithUV(var64, var81, var66, var44, var50);
         var6.addVertexWithUV(var62, var81, var66, var42, var50);
         var6.addVertexWithUV(var62, var81, var68, var42, var52);
         var6.addVertexWithUV(var64, var81, var68, var44, var52);
      }

      if (var17) {
         var6.addVertexWithUV(var62, var83, var66, var42, var50);
         var6.addVertexWithUV(var64, var83, var66, var44, var50);
         var6.addVertexWithUV(var64, var83, var68, var44, var52);
         var6.addVertexWithUV(var62, var83, var68, var42, var52);
      }

      if (var80) {
         var6.addVertexWithUV(var54, var81, var66, var89, var26);
         var6.addVertexWithUV(var54, var83, var66, var89, var28);
         var6.addVertexWithUV(var54, var83, var68, var22, var28);
         var6.addVertexWithUV(var54, var81, var68, var22, var26);
         var6.addVertexWithUV(var56, var81, var68, var89, var26);
         var6.addVertexWithUV(var56, var83, var68, var89, var28);
         var6.addVertexWithUV(var56, var83, var66, var22, var28);
         var6.addVertexWithUV(var56, var81, var66, var22, var26);
         var6.addVertexWithUV(var64, var81, var58, var34, var38);
         var6.addVertexWithUV(var64, var83, var58, var34, var40);
         var6.addVertexWithUV(var62, var83, var58, var32, var40);
         var6.addVertexWithUV(var62, var81, var58, var32, var38);
         var6.addVertexWithUV(var62, var81, var60, var32, var38);
         var6.addVertexWithUV(var62, var83, var60, var32, var40);
         var6.addVertexWithUV(var64, var83, var60, var34, var40);
         var6.addVertexWithUV(var64, var81, var60, var34, var38);
      }

      return true;
   }

   public boolean renderBlockPane(BlockPane par1, int par2, int par3, int par4) {
      int var5 = this.blockAccess.getHeight();
      Tessellator var6 = Tessellator.instance;
      var6.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var7 = par1.colorMultiplier(this.blockAccess, par2, par3, par4);
      float var8 = (float)(var7 >> 16 & 0xFF) / (float)255;
      float var9 = (float)(var7 >> 8 & 0xFF) / (float)255;
      float var10 = (float)(var7 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var11 = (var8 * (float)30 + var9 * (float)59 + var10 * (float)11) / (float)100;
         float var12 = (var8 * (float)30 + var9 * (float)70) / (float)100;
         float var13 = (var8 * (float)30 + var10 * (float)70) / (float)100;
         var8 = var11;
         var9 = var12;
         var10 = var13;
      }

      var6.setColorOpaque_F(var8, var9, var10);
      IIcon var96;
      IIcon var97;
      if (this.hasOverrideBlockTexture()) {
         var96 = this.overrideBlockTexture;
         var97 = this.overrideBlockTexture;
      } else {
         int var98 = this.blockAccess.getBlockMetadata(par2, par3, par4);
         var96 = this.getBlockIconFromSideAndMetadata(par1, 0, var98);
         var97 = par1.func_150097_e();
      }

      IIcon var99 = var96;
      IIcon var14 = var96;
      IIcon var15 = var96;
      if (Config.method_414() && this.overrideBlockTexture == null) {
         var96 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, 2, var96);
         var99 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, 3, var99);
         var14 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, 4, var14);
         var15 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, 5, var15);
      }

      double var16 = (double)var96.method_313();
      double var18 = (double)var96.getInterpolatedU((double)8);
      double var20 = (double)var96.method_311();
      double var22 = (double)var96.method_310();
      double var24 = (double)var96.method_312();
      double var26 = (double)var99.method_313();
      double var28 = (double)var99.getInterpolatedU((double)8);
      double var30 = (double)var99.method_311();
      double var32 = (double)var99.method_310();
      double var34 = (double)var99.method_312();
      double var36 = (double)var14.method_313();
      double var38 = (double)var14.getInterpolatedU((double)8);
      double var40 = (double)var14.method_311();
      double var42 = (double)var14.method_310();
      double var44 = (double)var14.method_312();
      double var46 = (double)var15.method_313();
      double var48 = (double)var15.getInterpolatedU((double)8);
      double var50 = (double)var15.method_311();
      double var52 = (double)var15.method_310();
      double var54 = (double)var15.method_312();
      double var56 = (double)var97.getInterpolatedU((double)7);
      double var58 = (double)var97.getInterpolatedU((double)9);
      double var60 = (double)var97.method_310();
      double var62 = (double)var97.getInterpolatedV((double)8);
      double var64 = (double)var97.method_312();
      double var66 = (double)par2;
      double var68 = (double)par2 + 2.3529413F * 0.21249999113380946;
      double var70 = (double)(par2 + 1);
      double var72 = (double)par4;
      double var74 = (double)par4 + 0.2967033F * 1.685185116361855;
      double var76 = (double)(par4 + 1);
      double var78 = (double)par2 + 0.9200000175476077 * 0.54347825F - 1.8863636F * 0.033132530310829175;
      double var80 = (double)par2 + 1.0892857F * 0.4590163862663584 + 0.02631578947368421 * 2.375;
      double var82 = (double)par4 + 1.5625 * 0.32 - 0.15476190827601088 * 0.40384614F;
      double var84 = (double)par4 + 0.1627907F * 3.071428512584191 + 1.421875 * 0.04395604395604396;
      boolean var86 = par1.canPaneConnectToBlock(this.blockAccess.a_(par2, par3, par4 - 1));
      boolean var87 = par1.canPaneConnectToBlock(this.blockAccess.a_(par2, par3, par4 + 1));
      boolean var88 = par1.canPaneConnectToBlock(this.blockAccess.a_(par2 - 1, par3, par4));
      boolean var89 = par1.canPaneConnectToBlock(this.blockAccess.a_(par2 + 1, par3, par4));
      boolean var90 = par1.shouldSideBeRendered(this.blockAccess, par2, par3 + 1, par4, 1);
      boolean var91 = par1.shouldSideBeRendered(this.blockAccess, par2, par3 - 1, par4, 0);
      double var92 = 0.3799999971687794 * 0.02631579F;
      double var94 = 7.647058651934038E-4 * 6.5384617F;
      if ((!var88 || !var89) && (var88 || var89 || var86 || var87)) {
         if (var88 && !var89) {
            var6.addVertexWithUV(var66, (double)(par3 + 1), var74, var16, var22);
            var6.addVertexWithUV(var66, (double)(par3 + 0), var74, var16, var24);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var74, var18, var24);
            var6.addVertexWithUV(var68, (double)(par3 + 1), var74, var18, var22);
            var6.addVertexWithUV(var68, (double)(par3 + 1), var74, var28, var32);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var74, var28, var34);
            var6.addVertexWithUV(var66, (double)(par3 + 0), var74, var30, var34);
            var6.addVertexWithUV(var66, (double)(par3 + 1), var74, var30, var32);
            if (!var87 && !var86) {
               var6.addVertexWithUV(var68, (double)(par3 + 1), var84, var56, var60);
               var6.addVertexWithUV(var68, (double)(par3 + 0), var84, var56, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 0), var82, var58, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 1), var82, var58, var60);
               var6.addVertexWithUV(var68, (double)(par3 + 1), var82, var56, var60);
               var6.addVertexWithUV(var68, (double)(par3 + 0), var82, var56, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 0), var84, var58, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 1), var84, var58, var60);
            }

            if (var90 || par3 < var5 - 1 && this.blockAccess.isAirBlock(par2 - 1, par3 + 1, par4)) {
               var6.addVertexWithUV(var66, (double)(par3 + 1) + 3.0714285F * 0.0032558139895928627, var84, var58, var62);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.51724136F * 0.01933333410157101, var84, var58, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.02749999918043616 * 0.36363637F, var82, var56, var64);
               var6.addVertexWithUV(var66, (double)(par3 + 1) + 0.0013333333333333333 * 7.5, var82, var56, var62);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.013333333333333334 * 0.75, var84, var58, var62);
               var6.addVertexWithUV(var66, (double)(par3 + 1) + 0.27631578F * 0.03619047762855657, var84, var58, var64);
               var6.addVertexWithUV(var66, (double)(par3 + 1) + 0.04749999964609743 * 0.21052632F, var82, var56, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.0014285714285714286 * 7.0, var82, var56, var62);
            }

            if (var91 || par3 > 1 && this.blockAccess.isAirBlock(par2 - 1, par3 - 1, par4)) {
               var6.addVertexWithUV(var66, (double)par3 - 0.01487179546274693 * 0.67241377F, var84, var58, var62);
               var6.addVertexWithUV(var68, (double)par3 - 22.333334F * 4.4776118128303467E-4, var84, var58, var64);
               var6.addVertexWithUV(var68, (double)par3 - 0.004891304068957491 * 2.0444446F, var82, var56, var64);
               var6.addVertexWithUV(var66, (double)par3 - 0.6041667F * 0.016551723593622288, var82, var56, var62);
               var6.addVertexWithUV(var68, (double)par3 - 0.0017857143161248193 * 5.6F, var84, var58, var62);
               var6.addVertexWithUV(var66, (double)par3 - 3.1111112F * 0.0032142856595467556, var84, var58, var64);
               var6.addVertexWithUV(var66, (double)par3 - 21.75 * 4.597701149425287E-4, var82, var56, var64);
               var6.addVertexWithUV(var68, (double)par3 - 3.875 * 0.0025806451612903226, var82, var56, var62);
            }
         } else if (!var88 && var89) {
            var6.addVertexWithUV(var68, (double)(par3 + 1), var74, var18, var22);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var74, var18, var24);
            var6.addVertexWithUV(var70, (double)(par3 + 0), var74, var20, var24);
            var6.addVertexWithUV(var70, (double)(par3 + 1), var74, var20, var22);
            var6.addVertexWithUV(var70, (double)(par3 + 1), var74, var26, var32);
            var6.addVertexWithUV(var70, (double)(par3 + 0), var74, var26, var34);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var74, var28, var34);
            var6.addVertexWithUV(var68, (double)(par3 + 1), var74, var28, var32);
            if (!var87 && !var86) {
               var6.addVertexWithUV(var68, (double)(par3 + 1), var82, var56, var60);
               var6.addVertexWithUV(var68, (double)(par3 + 0), var82, var56, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 0), var84, var58, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 1), var84, var58, var60);
               var6.addVertexWithUV(var68, (double)(par3 + 1), var84, var56, var60);
               var6.addVertexWithUV(var68, (double)(par3 + 0), var84, var56, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 0), var82, var58, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 1), var82, var58, var60);
            }

            if (var90 || par3 < var5 - 1 && this.blockAccess.isAirBlock(par2 + 1, par3 + 1, par4)) {
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.014222222222222223 * 0.703125, var84, var58, var60);
               var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.004666666815016009 * 2.142857F, var84, var58, var62);
               var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.010526315921561542 * 0.95F, var82, var56, var62);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.0022784810401636564 * 4.388889F, var82, var56, var60);
               var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.02599999953508378 * 0.3846154F, var84, var58, var60);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 99.0 * 1.0101010101010101E-4, var84, var58, var62);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.004745762558443666 * 2.107143F, var82, var56, var62);
               var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.012916667051613342 * 0.7741935F, var82, var56, var60);
            }

            if (var91 || par3 > 1 && this.blockAccess.isAirBlock(par2 + 1, par3 - 1, par4)) {
               var6.addVertexWithUV(var68, (double)par3 - 1.1842105F * 0.008444444354963892, var84, var58, var60);
               var6.addVertexWithUV(var70, (double)par3 - 0.013623188923597606 * 0.7340425F, var84, var58, var62);
               var6.addVertexWithUV(var70, (double)par3 - 1.3396226F * 0.007464788870261887, var82, var56, var62);
               var6.addVertexWithUV(var68, (double)par3 - 0.003857143027928418 * 2.5925925F, var82, var56, var60);
               var6.addVertexWithUV(var70, (double)par3 - 0.0022222222222222222 * 4.5, var84, var58, var60);
               var6.addVertexWithUV(var68, (double)par3 - 0.0027142857050409122 * 3.6842105F, var84, var58, var62);
               var6.addVertexWithUV(var68, (double)par3 - 0.8333333F * 0.012000000286102302, var82, var56, var62);
               var6.addVertexWithUV(var70, (double)par3 - 0.007179486916145169 * 1.3928572F, var82, var56, var60);
            }
         }
      } else {
         var6.addVertexWithUV(var66, (double)(par3 + 1), var74, var16, var22);
         var6.addVertexWithUV(var66, (double)(par3 + 0), var74, var16, var24);
         var6.addVertexWithUV(var70, (double)(par3 + 0), var74, var20, var24);
         var6.addVertexWithUV(var70, (double)(par3 + 1), var74, var20, var22);
         var6.addVertexWithUV(var70, (double)(par3 + 1), var74, var26, var32);
         var6.addVertexWithUV(var70, (double)(par3 + 0), var74, var26, var34);
         var6.addVertexWithUV(var66, (double)(par3 + 0), var74, var30, var34);
         var6.addVertexWithUV(var66, (double)(par3 + 1), var74, var30, var32);
         if (var90) {
            var6.addVertexWithUV(var66, (double)(par3 + 1) + 2.2325583F * 0.0044791664441840625, var84, var58, var64);
            var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.08999999932944776 * 0.11111111F, var84, var58, var60);
            var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.22222222F * 0.04499999966472388, var82, var56, var60);
            var6.addVertexWithUV(var66, (double)(par3 + 1) + 0.011568627653787434 * 0.86440676F, var82, var56, var64);
            var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.125 * 0.08, var84, var58, var64);
            var6.addVertexWithUV(var66, (double)(par3 + 1) + 0.26923078F * 0.03714285524523998, var84, var58, var60);
            var6.addVertexWithUV(var66, (double)(par3 + 1) + 0.007812500174622986 * 1.28F, var82, var56, var60);
            var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.4F * 0.024999999627470976, var82, var56, var64);
         } else {
            if (par3 < var5 - 1 && this.blockAccess.isAirBlock(par2 - 1, par3 + 1, par4)) {
               var6.addVertexWithUV(var66, (double)(par3 + 1) + 3.0 * 0.0033333333333333335, var84, var58, var62);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.4888889F * 0.020454545426836685, var84, var58, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.007826086875396326 * 1.2777778F, var82, var56, var64);
               var6.addVertexWithUV(var66, (double)(par3 + 1) + 0.21333333333333335 * 0.046875, var82, var56, var62);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.063076923944541 * 0.15853658F, var84, var58, var62);
               var6.addVertexWithUV(var66, (double)(par3 + 1) + 0.015384615948919735 * 0.65F, var84, var58, var64);
               var6.addVertexWithUV(var66, (double)(par3 + 1) + 0.017499999217689074 * 0.5714286F, var82, var56, var64);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 2.8076923F * 0.0035616438588811526, var82, var56, var62);
            }

            if (par3 < var5 - 1 && this.blockAccess.isAirBlock(par2 + 1, par3 + 1, par4)) {
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.0011538461115233308 * 8.666667F, var84, var58, var60);
               var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.010126582156234668 * 0.9875F, var84, var58, var62);
               var6.addVertexWithUV(var70, (double)(par3 + 1) + 2.4F * 0.004166666501098215, var82, var56, var62);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.022857142857142857 * 0.4375, var82, var56, var60);
               var6.addVertexWithUV(var70, (double)(par3 + 1) + 1.1081082F * 0.009024389797842716, var84, var58, var60);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 1.0 * 0.01, var84, var58, var62);
               var6.addVertexWithUV(var68, (double)(par3 + 1) + 0.06451613F * 0.15500000461936012, var82, var56, var62);
               var6.addVertexWithUV(var70, (double)(par3 + 1) + 0.0050649352139215485 * 1.9743589F, var82, var56, var60);
            }
         }

         if (var91) {
            var6.addVertexWithUV(var66, (double)par3 - 0.003977272587189502 * 2.5142858F, var84, var58, var64);
            var6.addVertexWithUV(var70, (double)par3 - 2.7368422F * 0.0036538460868350163, var84, var58, var60);
            var6.addVertexWithUV(var70, (double)par3 - 0.013333334F * 0.7499999818392102, var82, var56, var60);
            var6.addVertexWithUV(var66, (double)par3 - 1.1521739F * 0.008679245556321769, var82, var56, var64);
            var6.addVertexWithUV(var70, (double)par3 - 0.042307692647156635 * 0.23636363F, var84, var58, var64);
            var6.addVertexWithUV(var66, (double)par3 - 0.26760563F * 0.03736842122847354, var84, var58, var60);
            var6.addVertexWithUV(var66, (double)par3 - 0.013538461339826417 * 0.7386364F, var82, var56, var60);
            var6.addVertexWithUV(var70, (double)par3 - 0.010714285668669915 * 0.93333334F, var82, var56, var64);
         } else {
            if (par3 > 1 && this.blockAccess.isAirBlock(par2 - 1, par3 - 1, par4)) {
               var6.addVertexWithUV(var66, (double)par3 - 15.166667F * 6.593406455209618E-4, var84, var58, var62);
               var6.addVertexWithUV(var68, (double)par3 - 0.02739726F * 0.3650000027194619, var84, var58, var64);
               var6.addVertexWithUV(var68, (double)par3 - 0.96938777F * 0.010315789318348895, var82, var56, var64);
               var6.addVertexWithUV(var66, (double)par3 - 0.0024242424242424242 * 4.125, var82, var56, var62);
               var6.addVertexWithUV(var68, (double)par3 - 0.4848485F * 0.02062499938532712, var84, var58, var62);
               var6.addVertexWithUV(var66, (double)par3 - 0.05749999892897906 * 0.17391305F, var84, var58, var64);
               var6.addVertexWithUV(var66, (double)par3 - 1.8888888F * 0.005294117795554829, var82, var56, var64);
               var6.addVertexWithUV(var68, (double)par3 - 0.011666666550768747 * 0.85714287F, var82, var56, var62);
            }

            if (par3 > 1 && this.blockAccess.isAirBlock(par2 + 1, par3 - 1, par4)) {
               var6.addVertexWithUV(var68, (double)par3 - 1.475F * 0.006779660907362907, var84, var58, var60);
               var6.addVertexWithUV(var70, (double)par3 - 0.016730769710207493 * 0.59770113F, var84, var58, var62);
               var6.addVertexWithUV(var70, (double)par3 - 1.5081967F * 0.00663043482556573, var82, var56, var62);
               var6.addVertexWithUV(var68, (double)par3 - 0.008681318624456383 * 1.1518987F, var82, var56, var60);
               var6.addVertexWithUV(var70, (double)par3 - 0.0069117649603364474 * 1.4468085F, var84, var58, var60);
               var6.addVertexWithUV(var68, (double)par3 - 0.008874999695830058 * 1.1267606F, var84, var58, var62);
               var6.addVertexWithUV(var68, (double)par3 - 0.028823528300107187 * 0.3469388F, var82, var56, var62);
               var6.addVertexWithUV(var70, (double)par3 - 0.4090909F * 0.024444444606333604, var82, var56, var60);
            }
         }
      }

      if ((!var86 || !var87) && (var88 || var89 || var86 || var87)) {
         if (var86 && !var87) {
            var6.addVertexWithUV(var68, (double)(par3 + 1), var72, var36, var42);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var72, var36, var44);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var74, var38, var44);
            var6.addVertexWithUV(var68, (double)(par3 + 1), var74, var38, var42);
            var6.addVertexWithUV(var68, (double)(par3 + 1), var74, var48, var52);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var74, var48, var54);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var72, var50, var54);
            var6.addVertexWithUV(var68, (double)(par3 + 1), var72, var50, var52);
            if (!var89 && !var88) {
               var6.addVertexWithUV(var78, (double)(par3 + 1), var74, var56, var60);
               var6.addVertexWithUV(var78, (double)(par3 + 0), var74, var56, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 0), var74, var58, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1), var74, var58, var60);
               var6.addVertexWithUV(var80, (double)(par3 + 1), var74, var56, var60);
               var6.addVertexWithUV(var80, (double)(par3 + 0), var74, var56, var64);
               var6.addVertexWithUV(var78, (double)(par3 + 0), var74, var58, var64);
               var6.addVertexWithUV(var78, (double)(par3 + 1), var74, var58, var60);
            }

            if (var90 || par3 < var5 - 1 && this.blockAccess.isAirBlock(par2, par3 + 1, par4 - 1)) {
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 7.75 * 6.451612903225806E-4, var72, var58, var60);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.0024242424242424242 * 2.0625, var74, var58, var62);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 3.2380953F * 0.001544117625403157, var74, var56, var62);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.018076923284128577 * 0.27659574F, var72, var56, var60);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.007291666467467122 * 0.6857143F, var74, var58, var60);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.2159091F * 0.023157894446248828, var72, var58, var62);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.46875 * 0.010666666666666666, var72, var56, var62);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.9066667F * 0.005514705703500342, var74, var56, var60);
            }

            if (var91 || par3 > 1 && this.blockAccess.isAirBlock(par2, par3 - 1, par4 - 1)) {
               var6.addVertexWithUV(var78, (double)par3 - 2.6363637F * 0.0018965516461770433, var72, var58, var60);
               var6.addVertexWithUV(var78, (double)par3 - 0.6282051F * 0.007959183770286597, var74, var58, var62);
               var6.addVertexWithUV(var80, (double)par3 - 0.44262296F * 0.011296296071859058, var74, var56, var62);
               var6.addVertexWithUV(var80, (double)par3 - 0.003163265221469457 * 1.5806452F, var72, var56, var60);
               var6.addVertexWithUV(var78, (double)par3 - 1.9473684F * 0.0025675676172018237, var74, var58, var60);
               var6.addVertexWithUV(var78, (double)par3 - 0.009574468109390756 * 0.5222222F, var72, var58, var62);
               var6.addVertexWithUV(var80, (double)par3 - 0.0036597936929938357 * 1.3661972F, var72, var56, var62);
               var6.addVertexWithUV(var80, (double)par3 - 4.639175303342911E-4 * 10.777778F, var74, var56, var60);
            }
         } else if (!var86 && var87) {
            var6.addVertexWithUV(var68, (double)(par3 + 1), var74, var38, var42);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var74, var38, var44);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var76, var40, var44);
            var6.addVertexWithUV(var68, (double)(par3 + 1), var76, var40, var42);
            var6.addVertexWithUV(var68, (double)(par3 + 1), var76, var46, var52);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var76, var46, var54);
            var6.addVertexWithUV(var68, (double)(par3 + 0), var74, var48, var54);
            var6.addVertexWithUV(var68, (double)(par3 + 1), var74, var48, var52);
            if (!var89 && !var88) {
               var6.addVertexWithUV(var80, (double)(par3 + 1), var74, var56, var60);
               var6.addVertexWithUV(var80, (double)(par3 + 0), var74, var56, var64);
               var6.addVertexWithUV(var78, (double)(par3 + 0), var74, var58, var64);
               var6.addVertexWithUV(var78, (double)(par3 + 1), var74, var58, var60);
               var6.addVertexWithUV(var78, (double)(par3 + 1), var74, var56, var60);
               var6.addVertexWithUV(var78, (double)(par3 + 0), var74, var56, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 0), var74, var58, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1), var74, var58, var60);
            }

            if (var90 || par3 < var5 - 1 && this.blockAccess.isAirBlock(par2, par3 + 1, par4 + 1)) {
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.007881356043673153 * 0.6344086F, var74, var56, var62);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.020454545426836685 * 0.24444444F, var76, var56, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.003306451638332887 * 1.5121951F, var76, var58, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.0015060241266680594 * 3.32F, var74, var58, var62);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.5849057F * 0.008548386751613075, var76, var56, var62);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.0011818182023103575 * 4.230769F, var74, var56, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 5.4F * 9.259259095734859E-4, var74, var58, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.010862068909704332 * 0.46031746F, var76, var58, var62);
            }

            if (var91 || par3 > 1 && this.blockAccess.isAirBlock(par2, par3 - 1, par4 + 1)) {
               var6.addVertexWithUV(var78, (double)par3 - 0.048780486F * 0.1025000038184227, var74, var56, var62);
               var6.addVertexWithUV(var78, (double)par3 - 0.008023256192083567 * 0.6231884F, var76, var56, var64);
               var6.addVertexWithUV(var80, (double)par3 - 0.24074075F * 0.020769230293099003, var76, var58, var64);
               var6.addVertexWithUV(var80, (double)par3 - 1.0843374F * 0.004611111092788202, var74, var58, var62);
               var6.addVertexWithUV(var78, (double)par3 - 0.2027027F * 0.02466666686269972, var76, var56, var62);
               var6.addVertexWithUV(var78, (double)par3 - 0.703125 * 0.0071111111111111115, var74, var56, var64);
               var6.addVertexWithUV(var80, (double)par3 - 1.0481927F * 0.0047701150863232724, var74, var58, var64);
               var6.addVertexWithUV(var80, (double)par3 - 0.20408164F * 0.024499999160319596, var76, var58, var62);
            }
         }
      } else {
         var6.addVertexWithUV(var68, (double)(par3 + 1), var76, var46, var52);
         var6.addVertexWithUV(var68, (double)(par3 + 0), var76, var46, var54);
         var6.addVertexWithUV(var68, (double)(par3 + 0), var72, var50, var54);
         var6.addVertexWithUV(var68, (double)(par3 + 1), var72, var50, var52);
         var6.addVertexWithUV(var68, (double)(par3 + 1), var72, var36, var42);
         var6.addVertexWithUV(var68, (double)(par3 + 0), var72, var36, var44);
         var6.addVertexWithUV(var68, (double)(par3 + 0), var76, var40, var44);
         var6.addVertexWithUV(var68, (double)(par3 + 1), var76, var40, var42);
         if (var90) {
            var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.8064516F * 0.006199999955654145, var76, var58, var64);
            var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.011666666550768747 * 0.42857143F, var72, var58, var60);
            var6.addVertexWithUV(var78, (double)(par3 + 1) + 9.523809523809524E-4 * 5.25, var72, var56, var60);
            var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.4375 * 0.011428571428571429, var76, var56, var64);
            var6.addVertexWithUV(var80, (double)(par3 + 1) + 1.75 * 0.002857142857142857, var72, var58, var64);
            var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.0021830986282036107 * 2.2903225F, var76, var58, var60);
            var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.9285714F * 0.0053846155327452756, var76, var56, var60);
            var6.addVertexWithUV(var78, (double)(par3 + 1) + 6.632652932134882E-4 * 7.5384617F, var72, var56, var64);
         } else {
            if (par3 < var5 - 1 && this.blockAccess.isAirBlock(par2, par3 + 1, par4 - 1)) {
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 1.0724638F * 0.004662162237266628, var72, var58, var60);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 1.6206896F * 0.0030851064299285123, var74, var58, var62);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 1.7441860851950111E-4 * 28.666666F, var74, var56, var62);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.005059523805933677 * 0.9882353F, var72, var56, var60);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.004812499935459347 * 1.038961F, var74, var58, var60);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.022045454679842084 * 0.22680412F, var72, var58, var62);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.5744681F * 0.008703703838202527, var72, var56, var62);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.87323946F * 0.005725806313998124, var74, var56, var60);
            }

            if (par3 < var5 - 1 && this.blockAccess.isAirBlock(par2, par3 + 1, par4 + 1)) {
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.93877554F * 0.00532608679089069, var74, var56, var62);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.010249999755620963 * 0.4878049F, var76, var56, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.85542166F * 0.0058450705893714665, var76, var58, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 3.4883721703900223E-4 * 14.333333F, var74, var58, var62);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.006999999833106999 * 0.71428573F, var76, var56, var62);
               var6.addVertexWithUV(var78, (double)(par3 + 1) + 0.7692308F * 0.006499999883770945, var74, var56, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 0.013709677116214678 * 0.3647059F, var74, var58, var64);
               var6.addVertexWithUV(var80, (double)(par3 + 1) + 7.222222030898676E-4 * 6.923077F, var76, var58, var62);
            }
         }

         if (var91) {
            var6.addVertexWithUV(var80, (double)par3 - 0.007702702380080059 * 0.64912283F, var76, var58, var64);
            var6.addVertexWithUV(var80, (double)par3 - 1.037037F * 0.004821428674064123, var72, var58, var60);
            var6.addVertexWithUV(var78, (double)par3 - 1.9230769F * 0.0026000000743865988, var72, var56, var60);
            var6.addVertexWithUV(var78, (double)par3 - 0.36363637F * 0.01374999959021808, var76, var56, var64);
            var6.addVertexWithUV(var80, (double)par3 - 0.4090909F * 0.012222222303166802, var72, var58, var64);
            var6.addVertexWithUV(var80, (double)par3 - 0.7297297F * 0.006851852018237936, var76, var58, var60);
            var6.addVertexWithUV(var78, (double)par3 - 0.010681818094997367 * 0.4680851F, var76, var56, var60);
            var6.addVertexWithUV(var78, (double)par3 - 0.4516129F * 0.011071428901382865, var72, var56, var64);
         } else {
            if (par3 > 1 && this.blockAccess.isAirBlock(par2, par3 - 1, par4 - 1)) {
               var6.addVertexWithUV(var78, (double)par3 - 0.7209302F * 0.006935484004318406, var72, var58, var60);
               var6.addVertexWithUV(var78, (double)par3 - 0.02 * 0.25, var74, var58, var62);
               var6.addVertexWithUV(var80, (double)par3 - 2.0 * 0.0025, var74, var56, var62);
               var6.addVertexWithUV(var80, (double)par3 - 0.46067417F * 0.01085365831568297, var72, var56, var60);
               var6.addVertexWithUV(var78, (double)par3 - 6.617647244443536E-4 * 7.5555553F, var74, var58, var60);
               var6.addVertexWithUV(var78, (double)par3 - 0.0025925925468057607 * 1.9285715F, var72, var58, var62);
               var6.addVertexWithUV(var80, (double)par3 - 0.8095238F * 0.006176470501612628, var72, var56, var62);
               var6.addVertexWithUV(var80, (double)par3 - 1.0 * 0.005, var74, var56, var60);
            }

            if (par3 > 1 && this.blockAccess.isAirBlock(par2, par3 - 1, par4 + 1)) {
               var6.addVertexWithUV(var78, (double)par3 - 0.67391306F * 0.007419354638993808, var74, var56, var62);
               var6.addVertexWithUV(var78, (double)par3 - 2.7857144F * 0.0017948717290362922, var76, var56, var64);
               var6.addVertexWithUV(var80, (double)par3 - 0.59574467F * 0.008392857303652839, var76, var58, var64);
               var6.addVertexWithUV(var80, (double)par3 - 0.0031443298737216497 * 1.590164F, var74, var58, var62);
               var6.addVertexWithUV(var78, (double)par3 - 1.6296296F * 0.0030681818514323436, var76, var56, var62);
               var6.addVertexWithUV(var78, (double)par3 - 0.41860464F * 0.011944444701535472, var74, var56, var64);
               var6.addVertexWithUV(var80, (double)par3 - 0.02406250002240995 * 0.20779221F, var74, var58, var64);
               var6.addVertexWithUV(var80, (double)par3 - 2.1666667F * 0.0023076922230466615, var76, var58, var62);
            }
         }
      }

      if (Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
         this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
      }

      return true;
   }

   public boolean renderCrossedSquares(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var6 = CustomColorizer.getColorMultiplier(par1, this.blockAccess, par2, par3, par4);
      float var7 = (float)(var6 >> 16 & 0xFF) / (float)255;
      float var8 = (float)(var6 >> 8 & 0xFF) / (float)255;
      float var9 = (float)(var6 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var10 = (var7 * (float)30 + var8 * (float)59 + var9 * (float)11) / (float)100;
         float var11 = (var7 * (float)30 + var8 * (float)70) / (float)100;
         float var12 = (var7 * (float)30 + var9 * (float)70) / (float)100;
         var7 = var10;
         var8 = var11;
         var9 = var12;
      }

      var5.setColorOpaque_F(var7, var8, var9);
      double var19 = (double)par2;
      double var20 = (double)par3;
      double var14 = (double)par4;
      if (par1 == Blocks.tallgrass) {
         long var16 = (long)(par2 * 3129871) ^ (long)par4 * 116129781L ^ (long)par3;
         var16 = var16 * var16 * 42317861L + var16 * 11L;
         var19 += ((double)((float)(var16 >> 16 & 15L) / (float)15) - 3.375 * 0.14814814814814814) * 0.59090906F * 0.8461538849497706;
         var20 += ((double)((float)(var16 >> 20 & 15L) / (float)15) - 1.0) * 2.5555556F * 0.07826086875396326;
         var14 += ((double)((float)(var16 >> 24 & 15L) / (float)15) - 0.005747126436781609 * 87.0) * 0.74626863F * 0.6700000239610681;
      } else if (par1 == Blocks.red_flower || par1 == Blocks.yellow_flower) {
         long var22 = (long)(par2 * 3129871) ^ (long)par4 * 116129781L ^ (long)par3;
         var22 = var22 * var22 * 42317861L + var22 * 11L;
         var19 += ((double)((float)(var22 >> 16 & 15L) / (float)15) - 0.1764706F * 2.8333332629667405) * 0.35714286829338626 * 0.84F;
         var14 += ((double)((float)(var22 >> 24 & 15L) / (float)15) - 0.24242425F * 2.062499938532712) * 10.79999991953373 * 0.027777778F;
      }

      IIcon var18 = this.getBlockIconFromSideAndMetadata(par1, 0, this.blockAccess.getBlockMetadata(par2, par3, par4));
      if (Config.method_414() && this.overrideBlockTexture == null) {
         var18 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, 2, var18);
      }

      this.drawCrossedSquares(var18, var19, var20, var14, 1.0F);
      if (Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
         this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
      }

      return true;
   }

   public boolean renderBlockDoublePlant(BlockDoublePlant par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var6 = CustomColorizer.getColorMultiplier(par1, this.blockAccess, par2, par3, par4);
      float var7 = (float)(var6 >> 16 & 0xFF) / (float)255;
      float var8 = (float)(var6 >> 8 & 0xFF) / (float)255;
      float var9 = (float)(var6 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var10 = (var7 * (float)30 + var8 * (float)59 + var9 * (float)11) / (float)100;
         float var11 = (var7 * (float)30 + var8 * (float)70) / (float)100;
         float var12 = (var7 * (float)30 + var9 * (float)70) / (float)100;
         var7 = var10;
         var8 = var11;
         var9 = var12;
      }

      var5.setColorOpaque_F(var7, var8, var9);
      long var59 = (long)(par2 * 3129871) ^ (long)par4 * 116129781L;
      var59 = var59 * var59 * 42317861L + var59 * 11L;
      double var61 = (double)par2;
      double var14 = (double)par3;
      double var16 = (double)par4;
      var61 += ((double)((float)(var59 >> 16 & 15L) / (float)15) - 1.5208333446644247 * 0.32876712F) * 1.6551725F * 0.18124999414819;
      var16 += ((double)((float)(var59 >> 24 & 15L) / (float)15) - 0.031914894F * 15.666666705575254) * 0.19354838F * 1.550000046193601;
      int var18 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      boolean var19 = false;
      boolean var20 = BlockDoublePlant.func_149887_c(var18);
      int var21;
      if (var20) {
         if (this.blockAccess.a_(par2, par3 - 1, par4) != par1) {
            return false;
         }

         var21 = BlockDoublePlant.func_149890_d(this.blockAccess.getBlockMetadata(par2, par3 - 1, par4));
      } else {
         var21 = BlockDoublePlant.func_149890_d(var18);
      }

      IIcon var22 = par1.func_149888_a(var20, var21);
      this.drawCrossedSquares(var22, var61, var14, var16, 1.0F);
      if (var20 && var21 == 0) {
         IIcon var23 = par1.sunflowerIcons[0];
         double var24 = Math.cos((double)var59 * 2.666666560702858 * 0.3F) * 4.4566779875072005 * 0.704918F * 10.0 * 0.01;
         double var26 = Math.cos(var24);
         double var28 = Math.sin(var24);
         double var30 = (double)var23.method_313();
         double var32 = (double)var23.method_310();
         double var34 = (double)var23.method_311();
         double var36 = (double)var23.method_312();
         double var38 = 0.73214287F * 0.4097560927954407;
         double var40 = -0.01904761904761905 * 2.625;
         double var42 = 4.95F * 0.10101010490225223 + 0.03333333333333333 * 9.0 * var26 - 1.1666666550768747 * 0.42857143F * var28;
         double var44 = 0.7710843F * 0.6484375241561802 + 0.6826923342983762 * 0.73239434F * var26 + 7.7272725F * 0.038823530500735406 * var28;
         double var46 = 0.20652173377841104 * 2.4210527F + 0.6923076859592686 * 0.43333334F * var26 + 2.4999999627470975 * 0.2F * var28;
         double var48 = 0.13461538831863187 * 3.7142856F + 0.19298245F * -2.590909171633979 * var26 + 0.34615386F * 0.8666666437078411 * var28;
         double var50 = 0.7692307974459868 * 0.65F + -0.2047619070866211 * 0.24418604F * var26 + 0.9888888915085499 * 0.505618F * var28;
         double var52 = 0.09090909090909091 * 5.5 + 11.333333F * -0.04411764829629024 * var26 + -0.026153845674187486 * 1.9117647F * var28;
         double var54 = 0.18181818181818182 * 2.75 + -0.041025641025641026 * 1.21875 * var26 - 0.9756098F * 0.5124999877810481 * var28;
         double var56 = 0.7826087F * 0.6388888952356798 + 5.5 * 0.09090909090909091 * var26 + 1.6440678F * -0.030412371732030884 * var28;
         var5.addVertexWithUV(var61 + var50, var14 + 1.0, var16 + var52, var30, var36);
         var5.addVertexWithUV(var61 + var54, var14 + 1.0, var16 + var56, var34, var36);
         var5.addVertexWithUV(var61 + var42, var14 + 0.0, var16 + var44, var34, var32);
         var5.addVertexWithUV(var61 + var46, var14 + 0.0, var16 + var48, var30, var32);
         IIcon var58 = par1.sunflowerIcons[1];
         var30 = (double)var58.method_313();
         var32 = (double)var58.method_310();
         var34 = (double)var58.method_311();
         var36 = (double)var58.method_312();
         var5.addVertexWithUV(var61 + var54, var14 + 1.0, var16 + var56, var30, var36);
         var5.addVertexWithUV(var61 + var50, var14 + 1.0, var16 + var52, var34, var36);
         var5.addVertexWithUV(var61 + var46, var14 + 0.0, var16 + var48, var34, var32);
         var5.addVertexWithUV(var61 + var42, var14 + 0.0, var16 + var44, var30, var32);
      }

      if (Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
         this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
      }

      return true;
   }

   public boolean renderBlockStem(Block par1, int par2, int par3, int par4) {
      BlockStem var5 = (BlockStem)par1;
      Tessellator var6 = Tessellator.instance;
      var6.setBrightness(var5.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var7 = CustomColorizer.getStemColorMultiplier(var5, this.blockAccess, par2, par3, par4);
      float var8 = (float)(var7 >> 16 & 0xFF) / (float)255;
      float var9 = (float)(var7 >> 8 & 0xFF) / (float)255;
      float var10 = (float)(var7 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var11 = (var8 * (float)30 + var9 * (float)59 + var10 * (float)11) / (float)100;
         float var12 = (var8 * (float)30 + var9 * (float)70) / (float)100;
         float var13 = (var8 * (float)30 + var10 * (float)70) / (float)100;
         var8 = var11;
         var9 = var12;
         var10 = var13;
      }

      var6.setColorOpaque_F(var8, var9, var10);
      var5.setBlockBoundsBasedOnState(this.blockAccess, par2, par3, par4);
      int var14 = var5.getState(this.blockAccess, par2, par3, par4);
      if (var14 < 0) {
         this.renderBlockStemSmall(
            var5,
            this.blockAccess.getBlockMetadata(par2, par3, par4),
            this.renderMaxY,
            (double)par2,
            (double)((float)par3 - 0.060000002F * 1.0416666F),
            (double)par4
         );
      } else {
         this.renderBlockStemSmall(
            var5,
            this.blockAccess.getBlockMetadata(par2, par3, par4),
            0.71428573F * 0.6999999833106999,
            (double)par2,
            (double)((float)par3 - 0.06746032F * 0.9264706F),
            (double)par4
         );
         this.renderBlockStemBig(
            var5,
            this.blockAccess.getBlockMetadata(par2, par3, par4),
            var14,
            this.renderMaxY,
            (double)par2,
            (double)((float)par3 - 0.033653848F * 1.8571428F),
            (double)par4
         );
      }

      return true;
   }

   public boolean renderBlockCrops(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      this.renderBlockCropsImpl(
         par1, this.blockAccess.getBlockMetadata(par2, par3, par4), (double)par2, (double)((float)par3 - 1.030303F * 0.060661767F), (double)par4
      );
      return true;
   }

   public void renderTorchAtAngle(Block par1, double par2, double par3, double par4, double par5, double par6, int par7) {
      Tessellator var13 = Tessellator.instance;
      IIcon var14 = this.getBlockIconFromSideAndMetadata(par1, 0, par7);
      if (this.hasOverrideBlockTexture()) {
         var14 = this.overrideBlockTexture;
      }

      double var15 = (double)var14.method_313();
      double var17 = (double)var14.method_310();
      double var19 = (double)var14.method_311();
      double var21 = (double)var14.method_312();
      double var23 = (double)var14.getInterpolatedU((double)7);
      double var25 = (double)var14.getInterpolatedV((double)6);
      double var27 = (double)var14.getInterpolatedU((double)9);
      double var29 = (double)var14.getInterpolatedV((double)8);
      double var31 = (double)var14.getInterpolatedU((double)7);
      double var33 = (double)var14.getInterpolatedV((double)13);
      double var35 = (double)var14.getInterpolatedU((double)9);
      double var37 = (double)var14.getInterpolatedV((double)15);
      par2 += 1.90625 * 0.26229508196721313;
      par4 += 0.121212125F * 4.124999877065424;
      double var39 = par2 - 1.2857142638187022 * 0.3888889F;
      double var41 = par2 + 0.4603174533493185 * 1.0862069F;
      double var43 = par4 - 0.4318181841580336 * 1.1578947F;
      double var45 = par4 + 1.382353F * 0.3617021258247552;
      double var47 = 0.01290760836115069 * 4.8421054F;
      double var49 = 0.6145833F * 1.0169491854182482;
      var13.addVertexWithUV(par2 + par5 * (1.0 - var49) - var47, par3 + var49, par4 + par6 * (1.0 - var49) - var47, var23, var25);
      var13.addVertexWithUV(par2 + par5 * (1.0 - var49) - var47, par3 + var49, par4 + par6 * (1.0 - var49) + var47, var23, var29);
      var13.addVertexWithUV(par2 + par5 * (1.0 - var49) + var47, par3 + var49, par4 + par6 * (1.0 - var49) + var47, var27, var29);
      var13.addVertexWithUV(par2 + par5 * (1.0 - var49) + var47, par3 + var49, par4 + par6 * (1.0 - var49) - var47, var27, var25);
      var13.addVertexWithUV(par2 + var47 + par5, par3, par4 - var47 + par6, var35, var33);
      var13.addVertexWithUV(par2 + var47 + par5, par3, par4 + var47 + par6, var35, var37);
      var13.addVertexWithUV(par2 - var47 + par5, par3, par4 + var47 + par6, var31, var37);
      var13.addVertexWithUV(par2 - var47 + par5, par3, par4 - var47 + par6, var31, var33);
      var13.addVertexWithUV(par2 - var47, par3 + 1.0, var43, var15, var17);
      var13.addVertexWithUV(par2 - var47 + par5, par3 + 0.0, var43 + par6, var15, var21);
      var13.addVertexWithUV(par2 - var47 + par5, par3 + 0.0, var45 + par6, var19, var21);
      var13.addVertexWithUV(par2 - var47, par3 + 1.0, var45, var19, var17);
      var13.addVertexWithUV(par2 + var47, par3 + 1.0, var45, var15, var17);
      var13.addVertexWithUV(par2 + par5 + var47, par3 + 0.0, var45 + par6, var15, var21);
      var13.addVertexWithUV(par2 + par5 + var47, par3 + 0.0, var43 + par6, var19, var21);
      var13.addVertexWithUV(par2 + var47, par3 + 1.0, var43, var19, var17);
      var13.addVertexWithUV(var39, par3 + 1.0, par4 + var47, var15, var17);
      var13.addVertexWithUV(var39 + par5, par3 + 0.0, par4 + var47 + par6, var15, var21);
      var13.addVertexWithUV(var41 + par5, par3 + 0.0, par4 + var47 + par6, var19, var21);
      var13.addVertexWithUV(var41, par3 + 1.0, par4 + var47, var19, var17);
      var13.addVertexWithUV(var41, par3 + 1.0, par4 - var47, var15, var17);
      var13.addVertexWithUV(var41 + par5, par3 + 0.0, par4 - var47 + par6, var15, var21);
      var13.addVertexWithUV(var39 + par5, par3 + 0.0, par4 - var47 + par6, var19, var21);
      var13.addVertexWithUV(var39, par3 + 1.0, par4 - var47, var19, var17);
   }

   public void drawCrossedSquares(IIcon par1, double par2, double par3, double par4, float par5) {
      Tessellator var9 = Tessellator.instance;
      if (this.hasOverrideBlockTexture()) {
         par1 = this.overrideBlockTexture;
      }

      double var10 = (double)par1.method_313();
      double var12 = (double)par1.method_310();
      double var14 = (double)par1.method_311();
      double var16 = (double)par1.method_312();
      double var18 = 2.6F * 0.17307692942534703 * (double)par5;
      double var20 = par2 + 4.285714F * 0.11666667037540024 - var18;
      double var22 = par2 + 0.42857143F * 1.1666666550768747 + var18;
      double var24 = par4 + 0.35227272F * 1.41935487145812 - var18;
      double var26 = par4 + 0.7014925622759492 * 0.71276593F + var18;
      var9.addVertexWithUV(var20, par3 + (double)par5, var24, var10, var12);
      var9.addVertexWithUV(var20, par3 + 0.0, var24, var10, var16);
      var9.addVertexWithUV(var22, par3 + 0.0, var26, var14, var16);
      var9.addVertexWithUV(var22, par3 + (double)par5, var26, var14, var12);
      var9.addVertexWithUV(var22, par3 + (double)par5, var26, var10, var12);
      var9.addVertexWithUV(var22, par3 + 0.0, var26, var10, var16);
      var9.addVertexWithUV(var20, par3 + 0.0, var24, var14, var16);
      var9.addVertexWithUV(var20, par3 + (double)par5, var24, var14, var12);
      var9.addVertexWithUV(var20, par3 + (double)par5, var26, var10, var12);
      var9.addVertexWithUV(var20, par3 + 0.0, var26, var10, var16);
      var9.addVertexWithUV(var22, par3 + 0.0, var24, var14, var16);
      var9.addVertexWithUV(var22, par3 + (double)par5, var24, var14, var12);
      var9.addVertexWithUV(var22, par3 + (double)par5, var24, var10, var12);
      var9.addVertexWithUV(var22, par3 + 0.0, var24, var10, var16);
      var9.addVertexWithUV(var20, par3 + 0.0, var26, var14, var16);
      var9.addVertexWithUV(var20, par3 + (double)par5, var26, var14, var12);
   }

   public void renderBlockStemSmall(Block par1, int par2, double par3, double par4, double par5, double par6) {
      Tessellator var11 = Tessellator.instance;
      IIcon var12 = this.getBlockIconFromSideAndMetadata(par1, 0, par2);
      if (this.hasOverrideBlockTexture()) {
         var12 = this.overrideBlockTexture;
      }

      double var13 = (double)var12.method_313();
      double var15 = (double)var12.method_310();
      double var17 = (double)var12.method_311();
      double var19 = (double)var12.getInterpolatedV(par3 * (double)16);
      double var21 = par4 + 1.4642857049344755 * 0.34146342F - 1.74F * 0.2586206813865931;
      double var23 = par4 + 0.9166667F * 0.5454545336321368 + 0.21176470027250402 * 2.125;
      double var25 = par6 + 0.2916666637692187 * 1.7142857F - 0.64705884F * 0.6954545044209359;
      double var27 = par6 + 0.011363636363636364 * 44.0 + 0.06666667F * 6.74999946914616;
      var11.addVertexWithUV(var21, par5 + par3, var25, var13, var15);
      var11.addVertexWithUV(var21, par5 + 0.0, var25, var13, var19);
      var11.addVertexWithUV(var23, par5 + 0.0, var27, var17, var19);
      var11.addVertexWithUV(var23, par5 + par3, var27, var17, var15);
      var11.addVertexWithUV(var23, par5 + par3, var27, var17, var15);
      var11.addVertexWithUV(var23, par5 + 0.0, var27, var17, var19);
      var11.addVertexWithUV(var21, par5 + 0.0, var25, var13, var19);
      var11.addVertexWithUV(var21, par5 + par3, var25, var13, var15);
      var11.addVertexWithUV(var21, par5 + par3, var27, var13, var15);
      var11.addVertexWithUV(var21, par5 + 0.0, var27, var13, var19);
      var11.addVertexWithUV(var23, par5 + 0.0, var25, var17, var19);
      var11.addVertexWithUV(var23, par5 + par3, var25, var17, var15);
      var11.addVertexWithUV(var23, par5 + par3, var25, var17, var15);
      var11.addVertexWithUV(var23, par5 + 0.0, var25, var17, var19);
      var11.addVertexWithUV(var21, par5 + 0.0, var27, var13, var19);
      var11.addVertexWithUV(var21, par5 + par3, var27, var13, var15);
   }

   public boolean renderBlockLilyPad(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      IIcon var6 = this.getBlockIconFromSide(par1, 1);
      if (this.hasOverrideBlockTexture()) {
         var6 = this.overrideBlockTexture;
      }

      if (Config.method_414() && this.overrideBlockTexture == null) {
         var6 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, 1, var6);
      }

      float var7 = 0.011432927F * 1.3666667F;
      double var8 = (double)var6.method_313();
      double var10 = (double)var6.method_310();
      double var12 = (double)var6.method_311();
      double var14 = (double)var6.method_312();
      long var16 = (long)(par2 * 3129871) ^ (long)par4 * 116129781L ^ (long)par3;
      var16 = var16 * var16 * 42317861L + var16 * 11L;
      int var18 = (int)(var16 >> 16 & 3L);
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      float var19 = (float)par2 + 0.24479167F * 2.0425532F;
      float var20 = (float)par4 + 0.8035714F * 0.62222224F;
      float var21 = (float)(var18 & 1) * 1.0923077F * 0.45774648F * (float)(1 - var18 / 2 % 2 * 2);
      float var22 = (float)(var18 + 1 & 1) * 2.3055556F * 0.21686748F * (float)(1 - (var18 + 1) / 2 % 2 * 2);
      int var23 = CustomColorizer.getLilypadColor();
      var5.setColorOpaque_I(var23);
      var5.addVertexWithUV((double)(var19 + var21 - var22), (double)((float)par3 + var7), (double)(var20 + var21 + var22), var8, var10);
      var5.addVertexWithUV((double)(var19 + var21 + var22), (double)((float)par3 + var7), (double)(var20 - var21 + var22), var12, var10);
      var5.addVertexWithUV((double)(var19 - var21 + var22), (double)((float)par3 + var7), (double)(var20 - var21 - var22), var12, var14);
      var5.addVertexWithUV((double)(var19 - var21 - var22), (double)((float)par3 + var7), (double)(var20 + var21 - var22), var8, var14);
      var5.setColorOpaque_I((var23 & 16711422) >> 1);
      var5.addVertexWithUV((double)(var19 - var21 - var22), (double)((float)par3 + var7), (double)(var20 + var21 - var22), var8, var14);
      var5.addVertexWithUV((double)(var19 - var21 + var22), (double)((float)par3 + var7), (double)(var20 - var21 - var22), var12, var14);
      var5.addVertexWithUV((double)(var19 + var21 + var22), (double)((float)par3 + var7), (double)(var20 - var21 + var22), var12, var10);
      var5.addVertexWithUV((double)(var19 + var21 - var22), (double)((float)par3 + var7), (double)(var20 + var21 + var22), var8, var10);
      return true;
   }

   public void renderBlockStemBig(BlockStem par1, int par2, int par3, double par4, double par5, double par6, double par7) {
      Tessellator var12 = Tessellator.instance;
      IIcon var13 = par1.getStemIcon();
      if (this.hasOverrideBlockTexture()) {
         var13 = this.overrideBlockTexture;
      }

      double var14 = (double)var13.method_313();
      double var16 = (double)var13.method_310();
      double var18 = (double)var13.method_311();
      double var20 = (double)var13.method_312();
      double var22 = par5 + 0.061728396F * 8.099999939650298 - 0.35897437F * 1.392857110241847;
      double var24 = par5 + 15.25 * 0.03278688524590164 + 1.75 * 0.2857142857142857;
      double var26 = par7 + 0.3333333333333333 * 1.5 - 0.62857145F * 0.7954545174379004;
      double var28 = par7 + 1.9038461691220485 * 0.26262626F + 1.1052631509601245 * 0.45238096F;
      double var30 = par5 + 0.92753625F * 0.5390624899591787;
      double var32 = par7 + 0.796875 * 0.6274509803921569;
      if ((par3 + 1) / 2 % 2 == 1) {
         double var34 = var18;
         var18 = var14;
         var14 = var34;
      }

      if (par3 < 2) {
         var12.addVertexWithUV(var22, par6 + par4, var32, var14, var16);
         var12.addVertexWithUV(var22, par6 + 0.0, var32, var14, var20);
         var12.addVertexWithUV(var24, par6 + 0.0, var32, var18, var20);
         var12.addVertexWithUV(var24, par6 + par4, var32, var18, var16);
         var12.addVertexWithUV(var24, par6 + par4, var32, var18, var16);
         var12.addVertexWithUV(var24, par6 + 0.0, var32, var18, var20);
         var12.addVertexWithUV(var22, par6 + 0.0, var32, var14, var20);
         var12.addVertexWithUV(var22, par6 + par4, var32, var14, var16);
      } else {
         var12.addVertexWithUV(var30, par6 + par4, var28, var14, var16);
         var12.addVertexWithUV(var30, par6 + 0.0, var28, var14, var20);
         var12.addVertexWithUV(var30, par6 + 0.0, var26, var18, var20);
         var12.addVertexWithUV(var30, par6 + par4, var26, var18, var16);
         var12.addVertexWithUV(var30, par6 + par4, var26, var18, var16);
         var12.addVertexWithUV(var30, par6 + 0.0, var26, var18, var20);
         var12.addVertexWithUV(var30, par6 + 0.0, var28, var14, var20);
         var12.addVertexWithUV(var30, par6 + par4, var28, var14, var16);
      }
   }

   public void renderBlockCropsImpl(Block par1, int par2, double par3, double par4, double par5) {
      Tessellator var9 = Tessellator.instance;
      IIcon var10 = this.getBlockIconFromSideAndMetadata(par1, 0, par2);
      if (this.hasOverrideBlockTexture()) {
         var10 = this.overrideBlockTexture;
      }

      double var11 = (double)var10.method_313();
      double var13 = (double)var10.method_310();
      double var15 = (double)var10.method_311();
      double var17 = (double)var10.method_312();
      double var19 = par3 + 0.8809523509473227 * 0.5675676F - 0.2749999918043616 * 0.90909094F;
      double var21 = par3 + 0.33536585170835487 * 1.4909091F + 0.1230158748780489 * 2.032258F;
      double var23 = par5 + 0.7368421330016086 * 0.6785714F - 2.0270271F * 0.24666665412055186;
      double var25 = par5 + 0.34615385250227 * 1.4444444F + 0.23913044469793754 * 2.090909F;
      var9.addVertexWithUV(var19, par4 + 1.0, var23, var11, var13);
      var9.addVertexWithUV(var19, par4 + 0.0, var23, var11, var17);
      var9.addVertexWithUV(var19, par4 + 0.0, var25, var15, var17);
      var9.addVertexWithUV(var19, par4 + 1.0, var25, var15, var13);
      var9.addVertexWithUV(var19, par4 + 1.0, var25, var11, var13);
      var9.addVertexWithUV(var19, par4 + 0.0, var25, var11, var17);
      var9.addVertexWithUV(var19, par4 + 0.0, var23, var15, var17);
      var9.addVertexWithUV(var19, par4 + 1.0, var23, var15, var13);
      var9.addVertexWithUV(var21, par4 + 1.0, var25, var11, var13);
      var9.addVertexWithUV(var21, par4 + 0.0, var25, var11, var17);
      var9.addVertexWithUV(var21, par4 + 0.0, var23, var15, var17);
      var9.addVertexWithUV(var21, par4 + 1.0, var23, var15, var13);
      var9.addVertexWithUV(var21, par4 + 1.0, var23, var11, var13);
      var9.addVertexWithUV(var21, par4 + 0.0, var23, var11, var17);
      var9.addVertexWithUV(var21, par4 + 0.0, var25, var15, var17);
      var9.addVertexWithUV(var21, par4 + 1.0, var25, var15, var13);
      var19 = par3 + 1.2142856987763426 * 0.4117647F - 2.451613F * 0.2039473645822494;
      var21 = par3 + 0.41666665010982157 * 1.2F + 0.5964912F * 0.838235308812564;
      var23 = par5 + 1.7307691553817026 * 0.2888889F - 0.08749999791383749 * 2.857143F;
      var25 = par5 + 0.1764706F * 2.8333332629667405 + 0.1710526347985889 * 1.4615384F;
      var9.addVertexWithUV(var19, par4 + 1.0, var23, var11, var13);
      var9.addVertexWithUV(var19, par4 + 0.0, var23, var11, var17);
      var9.addVertexWithUV(var21, par4 + 0.0, var23, var15, var17);
      var9.addVertexWithUV(var21, par4 + 1.0, var23, var15, var13);
      var9.addVertexWithUV(var21, par4 + 1.0, var23, var11, var13);
      var9.addVertexWithUV(var21, par4 + 0.0, var23, var11, var17);
      var9.addVertexWithUV(var19, par4 + 0.0, var23, var15, var17);
      var9.addVertexWithUV(var19, par4 + 1.0, var23, var15, var13);
      var9.addVertexWithUV(var21, par4 + 1.0, var25, var11, var13);
      var9.addVertexWithUV(var21, par4 + 0.0, var25, var11, var17);
      var9.addVertexWithUV(var19, par4 + 0.0, var25, var15, var17);
      var9.addVertexWithUV(var19, par4 + 1.0, var25, var15, var13);
      var9.addVertexWithUV(var19, par4 + 1.0, var25, var11, var13);
      var9.addVertexWithUV(var19, par4 + 0.0, var25, var11, var17);
      var9.addVertexWithUV(var21, par4 + 0.0, var25, var15, var17);
      var9.addVertexWithUV(var21, par4 + 1.0, var25, var15, var13);
   }

   public boolean renderBlockLiquid(Block var1, int var2, int var3, int var4) {
      Tessellator var5 = Tessellator.instance;
      int var6 = CustomColorizer.getFluidColor(var1, this.blockAccess, var2, var3, var4);
      float var7 = (float)(var6 >> 16 & 0xFF) / (float)255;
      float var8 = (float)(var6 >> 8 & 0xFF) / (float)255;
      float var9 = (float)(var6 & 0xFF) / (float)255;
      boolean var10 = var1.shouldSideBeRendered(this.blockAccess, var2, var3 + 1, var4, 1);
      boolean var11 = var1.shouldSideBeRendered(this.blockAccess, var2, var3 - 1, var4, 0);
      boolean[] var12 = new boolean[]{
         var1.shouldSideBeRendered(this.blockAccess, var2, var3, var4 - 1, 2),
         var1.shouldSideBeRendered(this.blockAccess, var2, var3, var4 + 1, 3),
         var1.shouldSideBeRendered(this.blockAccess, var2 - 1, var3, var4, 4),
         var1.shouldSideBeRendered(this.blockAccess, var2 + 1, var3, var4, 5)
      };
      if (!var10 && !var11 && !var12[0] && !var12[1] && !var12[2] && !var12[3]) {
         return false;
      } else {
         boolean var13 = false;
         float var14 = 0.07865169F * 6.3571424F;
         float var15 = 1.0F;
         float var16 = 0.22456141F * 3.5625F;
         float var17 = 0.5888889F * 1.018868F;
         double var18 = 0.0;
         double var20 = 1.0;
         Material var22 = var1.getMaterial();
         int var23 = this.blockAccess.getBlockMetadata(var2, var3, var4);
         double var24 = (double)this.getLiquidHeight(var2, var3, var4, var22);
         double var26 = (double)this.getLiquidHeight(var2, var3, var4 + 1, var22);
         double var28 = (double)this.getLiquidHeight(var2 + 1, var3, var4 + 1, var22);
         double var30 = (double)this.getLiquidHeight(var2 + 1, var3, var4, var22);
         double var32 = 0.8363636F * 0.0011956522632381482;
         if (this.renderAllFaces || var10) {
            var13 = true;
            IIcon var49 = this.getBlockIconFromSideAndMetadata(var1, 1, var23);
            float var50 = (float)BlockLiquid.getFlowDirection(this.blockAccess, var2, var3, var4, var22);
            if (var50 > (float)-999) {
               var49 = this.getBlockIconFromSideAndMetadata(var1, 2, var23);
            }

            var24 -= var32;
            var26 -= var32;
            var28 -= var32;
            var30 -= var32;
            double var37;
            double var39;
            double var41;
            double var43;
            double var45;
            double var47;
            double var51;
            double var53;
            if (var50 < (float)-999) {
               var51 = (double)var49.getInterpolatedU(0.0);
               var43 = (double)var49.getInterpolatedV(0.0);
               var37 = var51;
               var45 = (double)var49.getInterpolatedV((double)16);
               var39 = (double)var49.getInterpolatedU((double)16);
               var47 = var45;
               var41 = var39;
               var53 = var43;
            } else {
               float var34 = MathHelper.sin(var50) * 0.14814815F * 1.6875F;
               float var35 = MathHelper.cos(var50) * 0.06315789F * 3.9583335F;
               float var36 = (float)8;
               var51 = (double)var49.getInterpolatedU((double)((float)8 + (-var35 - var34) * (float)16));
               var43 = (double)var49.getInterpolatedV((double)((float)8 + (-var35 + var34) * (float)16));
               var37 = (double)var49.getInterpolatedU((double)((float)8 + (-var35 + var34) * (float)16));
               var45 = (double)var49.getInterpolatedV((double)((float)8 + (var35 + var34) * (float)16));
               var39 = (double)var49.getInterpolatedU((double)((float)8 + (var35 + var34) * (float)16));
               var47 = (double)var49.getInterpolatedV((double)((float)8 + (var35 - var34) * (float)16));
               var41 = (double)var49.getInterpolatedU((double)((float)8 + (var35 - var34) * (float)16));
               var53 = (double)var49.getInterpolatedV((double)((float)8 + (-var35 - var34) * (float)16));
            }

            var5.setBrightness(var1.getMixedBrightnessForBlock(this.blockAccess, var2, var3, var4));
            var5.setColorOpaque_F(var15 * var7, var15 * var8, var15 * var9);
            double var55 = 1.4833860401350084E-6 * 26.333334F;
            var5.addVertexWithUV((double)(var2 + 0), (double)var3 + var24, (double)(var4 + 0), var51 + var55, var43 + var55);
            var5.addVertexWithUV((double)(var2 + 0), (double)var3 + var26, (double)(var4 + 1), var37 + var55, var45 - var55);
            var5.addVertexWithUV((double)(var2 + 1), (double)var3 + var28, (double)(var4 + 1), var39 - var55, var47 - var55);
            var5.addVertexWithUV((double)(var2 + 1), (double)var3 + var30, (double)(var4 + 0), var41 - var55, var53 + var55);
            var5.addVertexWithUV((double)(var2 + 0), (double)var3 + var24, (double)(var4 + 0), var51 + var55, var43 + var55);
            var5.addVertexWithUV((double)(var2 + 1), (double)var3 + var30, (double)(var4 + 0), var41 - var55, var53 + var55);
            var5.addVertexWithUV((double)(var2 + 1), (double)var3 + var28, (double)(var4 + 1), var39 - var55, var47 - var55);
            var5.addVertexWithUV((double)(var2 + 0), (double)var3 + var26, (double)(var4 + 1), var37 + var55, var45 - var55);
         }

         if (this.renderAllFaces || var11) {
            var5.setBrightness(var1.getMixedBrightnessForBlock(this.blockAccess, var2, var3 - 1, var4));
            var5.setColorOpaque_F(var14 * var7, var14 * var8, var14 * var9);
            this.renderFaceYNeg(var1, (double)var2, (double)var3 + var32, (double)var4, this.getBlockIconFromSide(var1, 0));
            var13 = true;
         }

         for (int var66 = 0; var66 < 4; var66++) {
            int var67 = var2;
            int var68 = var4;
            if (var66 == 0) {
               var68 = var4 - 1;
            }

            if (var66 == 1) {
               var68++;
            }

            if (var66 == 2) {
               var67 = var2 - 1;
            }

            if (var66 == 3) {
               var67++;
            }

            IIcon var52 = this.getBlockIconFromSideAndMetadata(var1, var66 + 2, var23);
            if (this.renderAllFaces || var12[var66]) {
               double var60;
               double var61;
               double var62;
               double var63;
               double var64;
               double var65;
               if (var66 == 0) {
                  var60 = var24;
                  var61 = var30;
                  var62 = (double)var2;
                  var64 = (double)(var2 + 1);
                  var63 = (double)var4 + var32;
                  var65 = (double)var4 + var32;
               } else if (var66 == 1) {
                  var60 = var28;
                  var61 = var26;
                  var62 = (double)(var2 + 1);
                  var64 = (double)var2;
                  var63 = (double)(var4 + 1) - var32;
                  var65 = (double)(var4 + 1) - var32;
               } else if (var66 == 2) {
                  var60 = var26;
                  var61 = var24;
                  var62 = (double)var2 + var32;
                  var64 = (double)var2 + var32;
                  var63 = (double)(var4 + 1);
                  var65 = (double)var4;
               } else {
                  var60 = var30;
                  var61 = var28;
                  var62 = (double)(var2 + 1) - var32;
                  var64 = (double)(var2 + 1) - var32;
                  var63 = (double)var4;
                  var65 = (double)(var4 + 1);
               }

               var13 = true;
               float var69 = var52.getInterpolatedU(0.0);
               float var57 = var52.getInterpolatedU((double)8);
               float var58 = var52.getInterpolatedV((1.0 - var60) * (double)16 * 0.20512820512820512 * 2.4375);
               float var59 = var52.getInterpolatedV((1.0 - var61) * (double)16 * 1.5714285F * 0.3181818250782235);
               float var54 = var52.getInterpolatedV((double)8);
               var5.setBrightness(var1.getMixedBrightnessForBlock(this.blockAccess, var67, var3, var68));
               float var70 = 1.0F;
               var70 *= var66 < 2 ? var16 : var17;
               var5.setColorOpaque_F(var15 * var70 * var7, var15 * var70 * var8, var15 * var70 * var9);
               var5.addVertexWithUV(var62, (double)var3 + var60, var63, (double)var69, (double)var58);
               var5.addVertexWithUV(var64, (double)var3 + var61, var65, (double)var57, (double)var59);
               var5.addVertexWithUV(var64, (double)(var3 + 0), var65, (double)var57, (double)var54);
               var5.addVertexWithUV(var62, (double)(var3 + 0), var63, (double)var69, (double)var54);
               var5.addVertexWithUV(var62, (double)(var3 + 0), var63, (double)var69, (double)var54);
               var5.addVertexWithUV(var64, (double)(var3 + 0), var65, (double)var57, (double)var54);
               var5.addVertexWithUV(var64, (double)var3 + var61, var65, (double)var57, (double)var59);
               var5.addVertexWithUV(var62, (double)var3 + var60, var63, (double)var69, (double)var58);
            }
         }

         this.renderMinY = var18;
         this.renderMaxY = var20;
         return var13;
      }
   }

   public float getLiquidHeight(int var1, int var2, int var3, Material var4) {
      int var5 = 0;
      float var6 = 0.0F;

      for (int var7 = 0; var7 < 4; var7++) {
         int var8 = var1 - (var7 & 1);
         int var9 = var3 - (var7 >> 1 & 1);
         if (this.blockAccess.a_(var8, var2 + 1, var9).getMaterial() == var4) {
            return 1.0F;
         }

         Material var10 = this.blockAccess.a_(var8, var2, var9).getMaterial();
         if (var10 == var4) {
            int var11 = this.blockAccess.getBlockMetadata(var8, var2, var9);
            if (var11 >= 8 || var11 == 0) {
               var6 += BlockLiquid.getLiquidHeightPercent(var11) * (float)10;
               var5 += 10;
            }

            var6 += BlockLiquid.getLiquidHeightPercent(var11);
            var5++;
         } else if (!var10.isSolid()) {
            var6++;
            var5++;
         }
      }

      return 1.0F - var6 / (float)var5;
   }

   public void renderBlockSandFalling(Block par1, World par2, int par3, int par4, int par5, int par6) {
      float var7 = 1.25F * 0.4F;
      float var8 = 1.0F;
      float var9 = 0.6037736F * 1.325F;
      float var10 = 1.2763158F * 0.4701031F;
      Tessellator var11 = Tessellator.instance;
      var11.startDrawingQuads();
      var11.setBrightness(par1.getMixedBrightnessForBlock(par2, par3, par4, par5));
      var11.setColorOpaque_F(var7, var7, var7);
      this.renderFaceYNeg(
         par1,
         1.5454545F * -0.32352942083946173,
         -0.22307692798637085 * 2.2413793F,
         -0.3483146207378669 * 1.4354838F,
         this.getBlockIconFromSideAndMetadata(par1, 0, par6)
      );
      var11.setColorOpaque_F(var8, var8, var8);
      this.renderFaceYPos(
         par1,
         -0.16666666666666666 * 3.0,
         1.3731344F * -0.36413042251520705,
         -2.7727273703852995 * 0.18032786F,
         this.getBlockIconFromSideAndMetadata(par1, 1, par6)
      );
      var11.setColorOpaque_F(var9, var9, var9);
      this.renderFaceZNeg(
         par1,
         -0.2272727223467237 * 2.2F,
         -2.1944444789608695 * 0.2278481F,
         0.9230769F * -0.5416666639761792,
         this.getBlockIconFromSideAndMetadata(par1, 2, par6)
      );
      var11.setColorOpaque_F(var9, var9, var9);
      this.renderFaceZPos(
         par1,
         0.5394737F * -0.9268292197863476,
         0.84210527F * -0.5937499955762178,
         0.054054055F * -9.249999776016926,
         this.getBlockIconFromSideAndMetadata(par1, 3, par6)
      );
      var11.setColorOpaque_F(var10, var10, var10);
      this.renderFaceXNeg(
         par1,
         1.1470588F * -0.4358974279031247,
         -0.2068965449202786 * 2.4166667F,
         -0.12195122234882314 * 4.1F,
         this.getBlockIconFromSideAndMetadata(par1, 4, par6)
      );
      var11.setColorOpaque_F(var10, var10, var10);
      this.renderFaceXPos(
         par1, -0.034246574447669084 * 14.6F, 15.0 * -0.03333333333333333, -0.29761905691115526 * 1.68F, this.getBlockIconFromSideAndMetadata(par1, 5, par6)
      );
      var11.draw();
   }

   public boolean renderStandardBlock(Block blockType, int blockX, int blockY, int blockZ) {
      int var5 = CustomColorizer.getColorMultiplier(blockType, this.blockAccess, blockX, blockY, blockZ);
      float var6 = (float)(var5 >> 16 & 0xFF) / (float)255;
      float var7 = (float)(var5 >> 8 & 0xFF) / (float)255;
      float var8 = (float)(var5 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var9 = (var6 * (float)30 + var7 * (float)59 + var8 * (float)11) / (float)100;
         float var10 = (var6 * (float)30 + var7 * (float)70) / (float)100;
         float var11 = (var6 * (float)30 + var8 * (float)70) / (float)100;
         var6 = var9;
         var7 = var10;
         var8 = var11;
      }

      return Minecraft.isAmbientOcclusionEnabled() && blockType.getLightValue() == 0
         ? (
            this.partialRenderBounds
               ? this.renderStandardBlockWithAmbientOcclusionPartial(blockType, blockX, blockY, blockZ, var6, var7, var8)
               : this.renderStandardBlockWithAmbientOcclusion(blockType, blockX, blockY, blockZ, var6, var7, var8)
         )
         : this.renderStandardBlockWithColorMultiplier(blockType, blockX, blockY, blockZ, var6, var7, var8);
   }

   public boolean renderBlockLog(Block par1, int par2, int par3, int par4) {
      int var5 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      int var6 = var5 & 12;
      if (var6 == 4) {
         this.uvRotateEast = 2;
         this.uvRotateWest = 1;
         this.uvRotateTop = 1;
         this.uvRotateBottom = 2;
      } else if (var6 == 8) {
         this.uvRotateSouth = 2;
         this.uvRotateNorth = 1;
         this.uvRotateTop = 3;
         this.uvRotateBottom = 3;
      }

      boolean var7 = this.renderStandardBlock(par1, par2, par3, par4);
      this.uvRotateSouth = 0;
      this.uvRotateEast = 0;
      this.uvRotateWest = 0;
      this.uvRotateNorth = 0;
      this.uvRotateTop = 0;
      this.uvRotateBottom = 0;
      return var7;
   }

   public boolean renderBlockQuartz(Block par1, int par2, int par3, int par4) {
      int var5 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      if (var5 == 3) {
         this.uvRotateEast = 2;
         this.uvRotateWest = 1;
         this.uvRotateTop = 1;
         this.uvRotateBottom = 2;
      } else if (var5 == 4) {
         this.uvRotateSouth = 2;
         this.uvRotateNorth = 1;
         this.uvRotateTop = 3;
         this.uvRotateBottom = 3;
      }

      boolean var6 = this.renderStandardBlock(par1, par2, par3, par4);
      this.uvRotateSouth = 0;
      this.uvRotateEast = 0;
      this.uvRotateWest = 0;
      this.uvRotateNorth = 0;
      this.uvRotateTop = 0;
      this.uvRotateBottom = 0;
      return var6;
   }

   public boolean renderStandardBlockWithAmbientOcclusion(Block par1, int par2, int par3, int par4, float par5, float par6, float par7) {
      this.enableAO = true;
      boolean var8 = Tessellator.instance.defaultTexture;
      boolean var9 = Config.method_385() && var8;
      boolean var10 = par1 == Blocks.glass;
      boolean var11 = false;
      float var12 = 0.0F;
      float var13 = 0.0F;
      float var14 = 0.0F;
      float var15 = 0.0F;
      boolean var16 = true;
      int var17 = -1;
      Tessellator var18 = Tessellator.instance;
      var18.setBrightness(983055);
      if (par1 == Blocks.grass) {
         var16 = false;
      } else if (this.hasOverrideBlockTexture()) {
         var16 = false;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3 - 1, par4, 0)) {
         if (this.renderMinY <= 0.0) {
            par3--;
         }

         this.aoBrightnessXYNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         this.aoBrightnessYZNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         this.aoBrightnessYZNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         this.aoBrightnessXYPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         this.aoLightValueScratchXYNN = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         this.aoLightValueScratchYZNN = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         this.aoLightValueScratchYZNP = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         this.aoLightValueScratchXYPN = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         boolean var19 = this.blockAccess.a_(par2 + 1, par3 - 1, par4).isTranslucent();
         boolean var20 = this.blockAccess.a_(par2 - 1, par3 - 1, par4).isTranslucent();
         boolean var21 = this.blockAccess.a_(par2, par3 - 1, par4 + 1).isTranslucent();
         boolean var22 = this.blockAccess.a_(par2, par3 - 1, par4 - 1).isTranslucent();
         if (!var22 && !var20) {
            this.aoLightValueScratchXYZNNN = this.aoLightValueScratchXYNN;
            this.aoBrightnessXYZNNN = this.aoBrightnessXYNN;
         } else {
            this.aoLightValueScratchXYZNNN = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4 - 1);
            this.aoBrightnessXYZNNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4 - 1);
         }

         if (!var21 && !var20) {
            this.aoLightValueScratchXYZNNP = this.aoLightValueScratchXYNN;
            this.aoBrightnessXYZNNP = this.aoBrightnessXYNN;
         } else {
            this.aoLightValueScratchXYZNNP = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4 + 1);
            this.aoBrightnessXYZNNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4 + 1);
         }

         if (!var22 && !var19) {
            this.aoLightValueScratchXYZPNN = this.aoLightValueScratchXYPN;
            this.aoBrightnessXYZPNN = this.aoBrightnessXYPN;
         } else {
            this.aoLightValueScratchXYZPNN = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4 - 1);
            this.aoBrightnessXYZPNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4 - 1);
         }

         if (!var21 && !var19) {
            this.aoLightValueScratchXYZPNP = this.aoLightValueScratchXYPN;
            this.aoBrightnessXYZPNP = this.aoBrightnessXYPN;
         } else {
            this.aoLightValueScratchXYZPNP = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4 + 1);
            this.aoBrightnessXYZPNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4 + 1);
         }

         if (this.renderMinY <= 0.0) {
            par3++;
         }

         if (var17 < 0) {
            var17 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         int var23 = var17;
         if (this.renderMinY <= 0.0 || !this.blockAccess.a_(par2, par3 - 1, par4).isOpaqueCube()) {
            var23 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         }

         float var24 = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         var12 = (this.aoLightValueScratchXYZNNP + this.aoLightValueScratchXYNN + this.aoLightValueScratchYZNP + var24) / (float)4;
         var15 = (this.aoLightValueScratchYZNP + var24 + this.aoLightValueScratchXYZPNP + this.aoLightValueScratchXYPN) / (float)4;
         var14 = (var24 + this.aoLightValueScratchYZNN + this.aoLightValueScratchXYPN + this.aoLightValueScratchXYZPNN) / (float)4;
         var13 = (this.aoLightValueScratchXYNN + this.aoLightValueScratchXYZNNN + var24 + this.aoLightValueScratchYZNN) / (float)4;
         this.brightnessTopLeft = this.getAoBrightness(this.aoBrightnessXYZNNP, this.aoBrightnessXYNN, this.aoBrightnessYZNP, var23);
         this.brightnessTopRight = this.getAoBrightness(this.aoBrightnessYZNP, this.aoBrightnessXYZPNP, this.aoBrightnessXYPN, var23);
         this.brightnessBottomRight = this.getAoBrightness(this.aoBrightnessYZNN, this.aoBrightnessXYPN, this.aoBrightnessXYZPNN, var23);
         this.brightnessBottomLeft = this.getAoBrightness(this.aoBrightnessXYNN, this.aoBrightnessXYZNNN, this.aoBrightnessYZNN, var23);
         if (var10) {
            var13 = var24;
            var14 = var24;
            var15 = var24;
            var12 = var24;
            this.brightnessTopLeft = this.brightnessTopRight = this.brightnessBottomRight = this.brightnessBottomLeft = var23;
         }

         if (var16) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 0.105882354F * 4.7222223F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 0.43835616F * 1.140625F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 0.36206895F * 1.3809525F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 1.5714287F * 0.3181818F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 1.1315789F * 0.44186047F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 0.34895834F * 1.4328358F;
         }

         this.colorRedTopLeft *= var12;
         this.colorGreenTopLeft *= var12;
         this.colorBlueTopLeft *= var12;
         this.colorRedBottomLeft *= var13;
         this.colorGreenBottomLeft *= var13;
         this.colorBlueBottomLeft *= var13;
         this.colorRedBottomRight *= var14;
         this.colorGreenBottomRight *= var14;
         this.colorBlueBottomRight *= var14;
         this.colorRedTopRight *= var15;
         this.colorGreenTopRight *= var15;
         this.colorBlueTopRight *= var15;
         this.renderFaceYNeg(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 0));
         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3 + 1, par4, 1)) {
         if (this.renderMaxY >= 1.0) {
            par3++;
         }

         this.aoBrightnessXYNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         this.aoBrightnessXYPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         this.aoBrightnessYZPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         this.aoBrightnessYZPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         this.aoLightValueScratchXYNP = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         this.aoLightValueScratchXYPP = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         this.aoLightValueScratchYZPN = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         this.aoLightValueScratchYZPP = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         boolean var50 = this.blockAccess.a_(par2 + 1, par3 + 1, par4).isTranslucent();
         boolean var55 = this.blockAccess.a_(par2 - 1, par3 + 1, par4).isTranslucent();
         boolean var60 = this.blockAccess.a_(par2, par3 + 1, par4 + 1).isTranslucent();
         boolean var65 = this.blockAccess.a_(par2, par3 + 1, par4 - 1).isTranslucent();
         if (!var65 && !var55) {
            this.aoLightValueScratchXYZNPN = this.aoLightValueScratchXYNP;
            this.aoBrightnessXYZNPN = this.aoBrightnessXYNP;
         } else {
            this.aoLightValueScratchXYZNPN = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4 - 1);
            this.aoBrightnessXYZNPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4 - 1);
         }

         if (!var65 && !var50) {
            this.aoLightValueScratchXYZPPN = this.aoLightValueScratchXYPP;
            this.aoBrightnessXYZPPN = this.aoBrightnessXYPP;
         } else {
            this.aoLightValueScratchXYZPPN = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4 - 1);
            this.aoBrightnessXYZPPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4 - 1);
         }

         if (!var60 && !var55) {
            this.aoLightValueScratchXYZNPP = this.aoLightValueScratchXYNP;
            this.aoBrightnessXYZNPP = this.aoBrightnessXYNP;
         } else {
            this.aoLightValueScratchXYZNPP = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4 + 1);
            this.aoBrightnessXYZNPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4 + 1);
         }

         if (!var60 && !var50) {
            this.aoLightValueScratchXYZPPP = this.aoLightValueScratchXYPP;
            this.aoBrightnessXYZPPP = this.aoBrightnessXYPP;
         } else {
            this.aoLightValueScratchXYZPPP = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4 + 1);
            this.aoBrightnessXYZPPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4 + 1);
         }

         if (this.renderMaxY >= 1.0) {
            par3--;
         }

         if (var17 < 0) {
            var17 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         int var70 = var17;
         if (this.renderMaxY >= 1.0 || !this.blockAccess.a_(par2, par3 + 1, par4).isOpaqueCube()) {
            var70 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         }

         float var75 = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         var15 = (this.aoLightValueScratchXYZNPP + this.aoLightValueScratchXYNP + this.aoLightValueScratchYZPP + var75) / (float)4;
         var12 = (this.aoLightValueScratchYZPP + var75 + this.aoLightValueScratchXYZPPP + this.aoLightValueScratchXYPP) / (float)4;
         var13 = (var75 + this.aoLightValueScratchYZPN + this.aoLightValueScratchXYPP + this.aoLightValueScratchXYZPPN) / (float)4;
         var14 = (this.aoLightValueScratchXYNP + this.aoLightValueScratchXYZNPN + var75 + this.aoLightValueScratchYZPN) / (float)4;
         this.brightnessTopRight = this.getAoBrightness(this.aoBrightnessXYZNPP, this.aoBrightnessXYNP, this.aoBrightnessYZPP, var70);
         this.brightnessTopLeft = this.getAoBrightness(this.aoBrightnessYZPP, this.aoBrightnessXYZPPP, this.aoBrightnessXYPP, var70);
         this.brightnessBottomLeft = this.getAoBrightness(this.aoBrightnessYZPN, this.aoBrightnessXYPP, this.aoBrightnessXYZPPN, var70);
         this.brightnessBottomRight = this.getAoBrightness(this.aoBrightnessXYNP, this.aoBrightnessXYZNPN, this.aoBrightnessYZPN, var70);
         if (var10) {
            var13 = var75;
            var14 = var75;
            var15 = var75;
            var12 = var75;
            this.brightnessTopLeft = this.brightnessTopRight = this.brightnessBottomRight = this.brightnessBottomLeft = var70;
         }

         this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5;
         this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6;
         this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7;
         this.colorRedTopLeft *= var12;
         this.colorGreenTopLeft *= var12;
         this.colorBlueTopLeft *= var12;
         this.colorRedBottomLeft *= var13;
         this.colorGreenBottomLeft *= var13;
         this.colorBlueBottomLeft *= var13;
         this.colorRedBottomRight *= var14;
         this.colorGreenBottomRight *= var14;
         this.colorBlueBottomRight *= var14;
         this.colorRedTopRight *= var15;
         this.colorGreenTopRight *= var15;
         this.colorBlueTopRight *= var15;
         this.renderFaceYPos(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 1));
         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3, par4 - 1, 2)) {
         if (this.renderMinZ <= 0.0) {
            par4--;
         }

         this.aoLightValueScratchXZNN = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         this.aoLightValueScratchYZNN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         this.aoLightValueScratchYZPN = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         this.aoLightValueScratchXZPN = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         this.aoBrightnessXZNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         this.aoBrightnessYZNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         this.aoBrightnessYZPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         this.aoBrightnessXZPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         boolean var51 = this.blockAccess.a_(par2 + 1, par3, par4 - 1).isTranslucent();
         boolean var56 = this.blockAccess.a_(par2 - 1, par3, par4 - 1).isTranslucent();
         boolean var61 = this.blockAccess.a_(par2, par3 + 1, par4 - 1).isTranslucent();
         boolean var66 = this.blockAccess.a_(par2, par3 - 1, par4 - 1).isTranslucent();
         if (!var56 && !var66) {
            this.aoLightValueScratchXYZNNN = this.aoLightValueScratchXZNN;
            this.aoBrightnessXYZNNN = this.aoBrightnessXZNN;
         } else {
            this.aoLightValueScratchXYZNNN = this.getAmbientOcclusionLightValue(par2 - 1, par3 - 1, par4);
            this.aoBrightnessXYZNNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3 - 1, par4);
         }

         if (!var56 && !var61) {
            this.aoLightValueScratchXYZNPN = this.aoLightValueScratchXZNN;
            this.aoBrightnessXYZNPN = this.aoBrightnessXZNN;
         } else {
            this.aoLightValueScratchXYZNPN = this.getAmbientOcclusionLightValue(par2 - 1, par3 + 1, par4);
            this.aoBrightnessXYZNPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3 + 1, par4);
         }

         if (!var51 && !var66) {
            this.aoLightValueScratchXYZPNN = this.aoLightValueScratchXZPN;
            this.aoBrightnessXYZPNN = this.aoBrightnessXZPN;
         } else {
            this.aoLightValueScratchXYZPNN = this.getAmbientOcclusionLightValue(par2 + 1, par3 - 1, par4);
            this.aoBrightnessXYZPNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3 - 1, par4);
         }

         if (!var51 && !var61) {
            this.aoLightValueScratchXYZPPN = this.aoLightValueScratchXZPN;
            this.aoBrightnessXYZPPN = this.aoBrightnessXZPN;
         } else {
            this.aoLightValueScratchXYZPPN = this.getAmbientOcclusionLightValue(par2 + 1, par3 + 1, par4);
            this.aoBrightnessXYZPPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3 + 1, par4);
         }

         if (this.renderMinZ <= 0.0) {
            par4++;
         }

         if (var17 < 0) {
            var17 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         int var71 = var17;
         if (this.renderMinZ <= 0.0 || !this.blockAccess.a_(par2, par3, par4 - 1).isOpaqueCube()) {
            var71 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         }

         float var76 = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         var12 = (this.aoLightValueScratchXZNN + this.aoLightValueScratchXYZNPN + var76 + this.aoLightValueScratchYZPN) / (float)4;
         var13 = (var76 + this.aoLightValueScratchYZPN + this.aoLightValueScratchXZPN + this.aoLightValueScratchXYZPPN) / (float)4;
         var14 = (this.aoLightValueScratchYZNN + var76 + this.aoLightValueScratchXYZPNN + this.aoLightValueScratchXZPN) / (float)4;
         var15 = (this.aoLightValueScratchXYZNNN + this.aoLightValueScratchXZNN + this.aoLightValueScratchYZNN + var76) / (float)4;
         this.brightnessTopLeft = this.getAoBrightness(this.aoBrightnessXZNN, this.aoBrightnessXYZNPN, this.aoBrightnessYZPN, var71);
         this.brightnessBottomLeft = this.getAoBrightness(this.aoBrightnessYZPN, this.aoBrightnessXZPN, this.aoBrightnessXYZPPN, var71);
         this.brightnessBottomRight = this.getAoBrightness(this.aoBrightnessYZNN, this.aoBrightnessXYZPNN, this.aoBrightnessXZPN, var71);
         this.brightnessTopRight = this.getAoBrightness(this.aoBrightnessXYZNNN, this.aoBrightnessXZNN, this.aoBrightnessYZNN, var71);
         if (var10) {
            var13 = var76;
            var14 = var76;
            var15 = var76;
            var12 = var76;
            this.brightnessTopLeft = this.brightnessTopRight = this.brightnessBottomRight = this.brightnessBottomLeft = var71;
         }

         if (var16) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 42.4F * 0.018867925F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 0.9647059F * 0.8292683F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 0.12195122F * 6.56F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 0.5753425F * 1.3904762F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 0.9074074F * 0.8816327F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 1.7083334F * 0.46829268F;
         }

         this.colorRedTopLeft *= var12;
         this.colorGreenTopLeft *= var12;
         this.colorBlueTopLeft *= var12;
         this.colorRedBottomLeft *= var13;
         this.colorGreenBottomLeft *= var13;
         this.colorBlueBottomLeft *= var13;
         this.colorRedBottomRight *= var14;
         this.colorGreenBottomRight *= var14;
         this.colorBlueBottomRight *= var14;
         this.colorRedTopRight *= var15;
         this.colorGreenTopRight *= var15;
         this.colorBlueTopRight *= var15;
         IIcon var25 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 2);
         if (var9) {
            var25 = this.fixAoSideGrassTexture(var25, par2, par3, par4, 2, par5, par6, par7);
         }

         this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)par4, var25);
         if (var8 && fancyGrass && var25 == TextureUtils.iconGrassSide && !this.hasOverrideBlockTexture()) {
            this.colorRedTopLeft *= par5;
            this.colorRedBottomLeft *= par5;
            this.colorRedBottomRight *= par5;
            this.colorRedTopRight *= par5;
            this.colorGreenTopLeft *= par6;
            this.colorGreenBottomLeft *= par6;
            this.colorGreenBottomRight *= par6;
            this.colorGreenTopRight *= par6;
            this.colorBlueTopLeft *= par7;
            this.colorBlueBottomLeft *= par7;
            this.colorBlueBottomRight *= par7;
            this.colorBlueTopRight *= par7;
            this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3, par4 + 1, 3)) {
         if (this.renderMaxZ >= 1.0) {
            par4++;
         }

         this.aoLightValueScratchXZNP = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         this.aoLightValueScratchXZPP = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         this.aoLightValueScratchYZNP = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         this.aoLightValueScratchYZPP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         this.aoBrightnessXZNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         this.aoBrightnessXZPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         this.aoBrightnessYZNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         this.aoBrightnessYZPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         boolean var52 = this.blockAccess.a_(par2 + 1, par3, par4 + 1).isTranslucent();
         boolean var57 = this.blockAccess.a_(par2 - 1, par3, par4 + 1).isTranslucent();
         boolean var62 = this.blockAccess.a_(par2, par3 + 1, par4 + 1).isTranslucent();
         boolean var67 = this.blockAccess.a_(par2, par3 - 1, par4 + 1).isTranslucent();
         if (!var57 && !var67) {
            this.aoLightValueScratchXYZNNP = this.aoLightValueScratchXZNP;
            this.aoBrightnessXYZNNP = this.aoBrightnessXZNP;
         } else {
            this.aoLightValueScratchXYZNNP = this.getAmbientOcclusionLightValue(par2 - 1, par3 - 1, par4);
            this.aoBrightnessXYZNNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3 - 1, par4);
         }

         if (!var57 && !var62) {
            this.aoLightValueScratchXYZNPP = this.aoLightValueScratchXZNP;
            this.aoBrightnessXYZNPP = this.aoBrightnessXZNP;
         } else {
            this.aoLightValueScratchXYZNPP = this.getAmbientOcclusionLightValue(par2 - 1, par3 + 1, par4);
            this.aoBrightnessXYZNPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3 + 1, par4);
         }

         if (!var52 && !var67) {
            this.aoLightValueScratchXYZPNP = this.aoLightValueScratchXZPP;
            this.aoBrightnessXYZPNP = this.aoBrightnessXZPP;
         } else {
            this.aoLightValueScratchXYZPNP = this.getAmbientOcclusionLightValue(par2 + 1, par3 - 1, par4);
            this.aoBrightnessXYZPNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3 - 1, par4);
         }

         if (!var52 && !var62) {
            this.aoLightValueScratchXYZPPP = this.aoLightValueScratchXZPP;
            this.aoBrightnessXYZPPP = this.aoBrightnessXZPP;
         } else {
            this.aoLightValueScratchXYZPPP = this.getAmbientOcclusionLightValue(par2 + 1, par3 + 1, par4);
            this.aoBrightnessXYZPPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3 + 1, par4);
         }

         if (this.renderMaxZ >= 1.0) {
            par4--;
         }

         if (var17 < 0) {
            var17 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         int var72 = var17;
         if (this.renderMaxZ >= 1.0 || !this.blockAccess.a_(par2, par3, par4 + 1).isOpaqueCube()) {
            var72 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         }

         float var77 = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         var12 = (this.aoLightValueScratchXZNP + this.aoLightValueScratchXYZNPP + var77 + this.aoLightValueScratchYZPP) / (float)4;
         var15 = (var77 + this.aoLightValueScratchYZPP + this.aoLightValueScratchXZPP + this.aoLightValueScratchXYZPPP) / (float)4;
         var14 = (this.aoLightValueScratchYZNP + var77 + this.aoLightValueScratchXYZPNP + this.aoLightValueScratchXZPP) / (float)4;
         var13 = (this.aoLightValueScratchXYZNNP + this.aoLightValueScratchXZNP + this.aoLightValueScratchYZNP + var77) / (float)4;
         this.brightnessTopLeft = this.getAoBrightness(this.aoBrightnessXZNP, this.aoBrightnessXYZNPP, this.aoBrightnessYZPP, var72);
         this.brightnessTopRight = this.getAoBrightness(this.aoBrightnessYZPP, this.aoBrightnessXZPP, this.aoBrightnessXYZPPP, var72);
         this.brightnessBottomRight = this.getAoBrightness(this.aoBrightnessYZNP, this.aoBrightnessXYZPNP, this.aoBrightnessXZPP, var72);
         this.brightnessBottomLeft = this.getAoBrightness(this.aoBrightnessXYZNNP, this.aoBrightnessXZNP, this.aoBrightnessYZNP, var72);
         if (var10) {
            var13 = var77;
            var14 = var77;
            var15 = var77;
            var12 = var77;
            this.brightnessTopLeft = this.brightnessTopRight = this.brightnessBottomRight = this.brightnessBottomLeft = var72;
         }

         if (var16) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 0.14020619F * 5.7058825F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 0.72F * 1.111111F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 2.0F * 0.4F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 0.7164179F * 1.1166667F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 0.93939394F * 0.8516129F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 0.7692308F * 1.04F;
         }

         this.colorRedTopLeft *= var12;
         this.colorGreenTopLeft *= var12;
         this.colorBlueTopLeft *= var12;
         this.colorRedBottomLeft *= var13;
         this.colorGreenBottomLeft *= var13;
         this.colorBlueBottomLeft *= var13;
         this.colorRedBottomRight *= var14;
         this.colorGreenBottomRight *= var14;
         this.colorBlueBottomRight *= var14;
         this.colorRedTopRight *= var15;
         this.colorGreenTopRight *= var15;
         this.colorBlueTopRight *= var15;
         IIcon var80 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 3);
         if (var9) {
            var80 = this.fixAoSideGrassTexture(var80, par2, par3, par4, 3, par5, par6, par7);
         }

         this.renderFaceZPos(par1, (double)par2, (double)par3, (double)par4, var80);
         if (var8 && fancyGrass && var80 == TextureUtils.iconGrassSide && !this.hasOverrideBlockTexture()) {
            this.colorRedTopLeft *= par5;
            this.colorRedBottomLeft *= par5;
            this.colorRedBottomRight *= par5;
            this.colorRedTopRight *= par5;
            this.colorGreenTopLeft *= par6;
            this.colorGreenBottomLeft *= par6;
            this.colorGreenBottomRight *= par6;
            this.colorGreenTopRight *= par6;
            this.colorBlueTopLeft *= par7;
            this.colorBlueBottomLeft *= par7;
            this.colorBlueBottomRight *= par7;
            this.colorBlueTopRight *= par7;
            this.renderFaceZPos(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2 - 1, par3, par4, 4)) {
         if (this.renderMinX <= 0.0) {
            par2--;
         }

         this.aoLightValueScratchXYNN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         this.aoLightValueScratchXZNN = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         this.aoLightValueScratchXZNP = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         this.aoLightValueScratchXYNP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         this.aoBrightnessXYNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         this.aoBrightnessXZNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         this.aoBrightnessXZNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         this.aoBrightnessXYNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         boolean var53 = this.blockAccess.a_(par2 - 1, par3 + 1, par4).isTranslucent();
         boolean var58 = this.blockAccess.a_(par2 - 1, par3 - 1, par4).isTranslucent();
         boolean var63 = this.blockAccess.a_(par2 - 1, par3, par4 - 1).isTranslucent();
         boolean var68 = this.blockAccess.a_(par2 - 1, par3, par4 + 1).isTranslucent();
         if (!var63 && !var58) {
            this.aoLightValueScratchXYZNNN = this.aoLightValueScratchXZNN;
            this.aoBrightnessXYZNNN = this.aoBrightnessXZNN;
         } else {
            this.aoLightValueScratchXYZNNN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4 - 1);
            this.aoBrightnessXYZNNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4 - 1);
         }

         if (!var68 && !var58) {
            this.aoLightValueScratchXYZNNP = this.aoLightValueScratchXZNP;
            this.aoBrightnessXYZNNP = this.aoBrightnessXZNP;
         } else {
            this.aoLightValueScratchXYZNNP = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4 + 1);
            this.aoBrightnessXYZNNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4 + 1);
         }

         if (!var63 && !var53) {
            this.aoLightValueScratchXYZNPN = this.aoLightValueScratchXZNN;
            this.aoBrightnessXYZNPN = this.aoBrightnessXZNN;
         } else {
            this.aoLightValueScratchXYZNPN = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4 - 1);
            this.aoBrightnessXYZNPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4 - 1);
         }

         if (!var68 && !var53) {
            this.aoLightValueScratchXYZNPP = this.aoLightValueScratchXZNP;
            this.aoBrightnessXYZNPP = this.aoBrightnessXZNP;
         } else {
            this.aoLightValueScratchXYZNPP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4 + 1);
            this.aoBrightnessXYZNPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4 + 1);
         }

         if (this.renderMinX <= 0.0) {
            par2++;
         }

         if (var17 < 0) {
            var17 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         int var73 = var17;
         if (this.renderMinX <= 0.0 || !this.blockAccess.a_(par2 - 1, par3, par4).isOpaqueCube()) {
            var73 = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         }

         float var78 = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         var15 = (this.aoLightValueScratchXYNN + this.aoLightValueScratchXYZNNP + var78 + this.aoLightValueScratchXZNP) / (float)4;
         var12 = (var78 + this.aoLightValueScratchXZNP + this.aoLightValueScratchXYNP + this.aoLightValueScratchXYZNPP) / (float)4;
         var13 = (this.aoLightValueScratchXZNN + var78 + this.aoLightValueScratchXYZNPN + this.aoLightValueScratchXYNP) / (float)4;
         var14 = (this.aoLightValueScratchXYZNNN + this.aoLightValueScratchXYNN + this.aoLightValueScratchXZNN + var78) / (float)4;
         this.brightnessTopRight = this.getAoBrightness(this.aoBrightnessXYNN, this.aoBrightnessXYZNNP, this.aoBrightnessXZNP, var73);
         this.brightnessTopLeft = this.getAoBrightness(this.aoBrightnessXZNP, this.aoBrightnessXYNP, this.aoBrightnessXYZNPP, var73);
         this.brightnessBottomLeft = this.getAoBrightness(this.aoBrightnessXZNN, this.aoBrightnessXYZNPN, this.aoBrightnessXYNP, var73);
         this.brightnessBottomRight = this.getAoBrightness(this.aoBrightnessXYZNNN, this.aoBrightnessXYNN, this.aoBrightnessXZNN, var73);
         if (var10) {
            var13 = var78;
            var14 = var78;
            var15 = var78;
            var12 = var78;
            this.brightnessTopLeft = this.brightnessTopRight = this.brightnessBottomRight = this.brightnessBottomLeft = var73;
         }

         if (var16) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 0.53571427F * 1.1200001F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 0.5058824F * 1.1860465F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 0.21473685F * 2.7941177F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 6.076923F * 0.098734185F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 0.6518519F * 0.92045456F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 0.18421052F * 3.257143F;
         }

         this.colorRedTopLeft *= var12;
         this.colorGreenTopLeft *= var12;
         this.colorBlueTopLeft *= var12;
         this.colorRedBottomLeft *= var13;
         this.colorGreenBottomLeft *= var13;
         this.colorBlueBottomLeft *= var13;
         this.colorRedBottomRight *= var14;
         this.colorGreenBottomRight *= var14;
         this.colorBlueBottomRight *= var14;
         this.colorRedTopRight *= var15;
         this.colorGreenTopRight *= var15;
         this.colorBlueTopRight *= var15;
         IIcon var81 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 4);
         if (var9) {
            var81 = this.fixAoSideGrassTexture(var81, par2, par3, par4, 4, par5, par6, par7);
         }

         this.renderFaceXNeg(par1, (double)par2, (double)par3, (double)par4, var81);
         if (var8 && fancyGrass && var81 == TextureUtils.iconGrassSide && !this.hasOverrideBlockTexture()) {
            this.colorRedTopLeft *= par5;
            this.colorRedBottomLeft *= par5;
            this.colorRedBottomRight *= par5;
            this.colorRedTopRight *= par5;
            this.colorGreenTopLeft *= par6;
            this.colorGreenBottomLeft *= par6;
            this.colorGreenBottomRight *= par6;
            this.colorGreenTopRight *= par6;
            this.colorBlueTopLeft *= par7;
            this.colorBlueBottomLeft *= par7;
            this.colorBlueBottomRight *= par7;
            this.colorBlueTopRight *= par7;
            this.renderFaceXNeg(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2 + 1, par3, par4, 5)) {
         if (this.renderMaxX >= 1.0) {
            par2++;
         }

         this.aoLightValueScratchXYPN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         this.aoLightValueScratchXZPN = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         this.aoLightValueScratchXZPP = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         this.aoLightValueScratchXYPP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         this.aoBrightnessXYPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         this.aoBrightnessXZPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         this.aoBrightnessXZPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         this.aoBrightnessXYPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         boolean var54 = this.blockAccess.a_(par2 + 1, par3 + 1, par4).isTranslucent();
         boolean var59 = this.blockAccess.a_(par2 + 1, par3 - 1, par4).isTranslucent();
         boolean var64 = this.blockAccess.a_(par2 + 1, par3, par4 + 1).isTranslucent();
         boolean var69 = this.blockAccess.a_(par2 + 1, par3, par4 - 1).isTranslucent();
         if (!var59 && !var69) {
            this.aoLightValueScratchXYZPNN = this.aoLightValueScratchXZPN;
            this.aoBrightnessXYZPNN = this.aoBrightnessXZPN;
         } else {
            this.aoLightValueScratchXYZPNN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4 - 1);
            this.aoBrightnessXYZPNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4 - 1);
         }

         if (!var59 && !var64) {
            this.aoLightValueScratchXYZPNP = this.aoLightValueScratchXZPP;
            this.aoBrightnessXYZPNP = this.aoBrightnessXZPP;
         } else {
            this.aoLightValueScratchXYZPNP = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4 + 1);
            this.aoBrightnessXYZPNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4 + 1);
         }

         if (!var54 && !var69) {
            this.aoLightValueScratchXYZPPN = this.aoLightValueScratchXZPN;
            this.aoBrightnessXYZPPN = this.aoBrightnessXZPN;
         } else {
            this.aoLightValueScratchXYZPPN = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4 - 1);
            this.aoBrightnessXYZPPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4 - 1);
         }

         if (!var54 && !var64) {
            this.aoLightValueScratchXYZPPP = this.aoLightValueScratchXZPP;
            this.aoBrightnessXYZPPP = this.aoBrightnessXZPP;
         } else {
            this.aoLightValueScratchXYZPPP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4 + 1);
            this.aoBrightnessXYZPPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4 + 1);
         }

         if (this.renderMaxX >= 1.0) {
            par2--;
         }

         if (var17 < 0) {
            var17 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         int var74 = var17;
         if (this.renderMaxX >= 1.0 || !this.blockAccess.a_(par2 + 1, par3, par4).isOpaqueCube()) {
            var74 = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         }

         float var79 = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         var12 = (this.aoLightValueScratchXYPN + this.aoLightValueScratchXYZPNP + var79 + this.aoLightValueScratchXZPP) / (float)4;
         var13 = (this.aoLightValueScratchXYZPNN + this.aoLightValueScratchXYPN + this.aoLightValueScratchXZPN + var79) / (float)4;
         var14 = (this.aoLightValueScratchXZPN + var79 + this.aoLightValueScratchXYZPPN + this.aoLightValueScratchXYPP) / (float)4;
         var15 = (var79 + this.aoLightValueScratchXZPP + this.aoLightValueScratchXYPP + this.aoLightValueScratchXYZPPP) / (float)4;
         this.brightnessTopLeft = this.getAoBrightness(this.aoBrightnessXYPN, this.aoBrightnessXYZPNP, this.aoBrightnessXZPP, var74);
         this.brightnessTopRight = this.getAoBrightness(this.aoBrightnessXZPP, this.aoBrightnessXYPP, this.aoBrightnessXYZPPP, var74);
         this.brightnessBottomRight = this.getAoBrightness(this.aoBrightnessXZPN, this.aoBrightnessXYZPPN, this.aoBrightnessXYPP, var74);
         this.brightnessBottomLeft = this.getAoBrightness(this.aoBrightnessXYZPNN, this.aoBrightnessXYPN, this.aoBrightnessXZPN, var74);
         if (var10) {
            var13 = var79;
            var14 = var79;
            var15 = var79;
            var12 = var79;
            this.brightnessTopLeft = this.brightnessTopRight = this.brightnessBottomRight = this.brightnessBottomLeft = var74;
         }

         if (var16) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 0.1969697F * 3.0461538F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 0.22857144F * 2.625F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 0.2065574F * 2.9047618F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 12.450001F * 0.04819277F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 0.09850747F * 6.090909F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 0.61428577F * 0.9767442F;
         }

         this.colorRedTopLeft *= var12;
         this.colorGreenTopLeft *= var12;
         this.colorBlueTopLeft *= var12;
         this.colorRedBottomLeft *= var13;
         this.colorGreenBottomLeft *= var13;
         this.colorBlueBottomLeft *= var13;
         this.colorRedBottomRight *= var14;
         this.colorGreenBottomRight *= var14;
         this.colorBlueBottomRight *= var14;
         this.colorRedTopRight *= var15;
         this.colorGreenTopRight *= var15;
         this.colorBlueTopRight *= var15;
         IIcon var82 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 5);
         if (var9) {
            var82 = this.fixAoSideGrassTexture(var82, par2, par3, par4, 5, par5, par6, par7);
         }

         this.renderFaceXPos(par1, (double)par2, (double)par3, (double)par4, var82);
         if (var8 && fancyGrass && var82 == TextureUtils.iconGrassSide && !this.hasOverrideBlockTexture()) {
            this.colorRedTopLeft *= par5;
            this.colorRedBottomLeft *= par5;
            this.colorRedBottomRight *= par5;
            this.colorRedTopRight *= par5;
            this.colorGreenTopLeft *= par6;
            this.colorGreenBottomLeft *= par6;
            this.colorGreenBottomRight *= par6;
            this.colorGreenTopRight *= par6;
            this.colorBlueTopLeft *= par7;
            this.colorBlueBottomLeft *= par7;
            this.colorBlueBottomRight *= par7;
            this.colorBlueTopRight *= par7;
            this.renderFaceXPos(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var11 = true;
      }

      this.enableAO = false;
      return var11;
   }

   public boolean renderStandardBlockWithAmbientOcclusionPartial(Block par1, int par2, int par3, int par4, float par5, float par6, float par7) {
      this.enableAO = true;
      boolean var8 = false;
      float var9 = 0.0F;
      float var10 = 0.0F;
      float var11 = 0.0F;
      float var12 = 0.0F;
      boolean var13 = true;
      int var14 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
      Tessellator var15 = Tessellator.instance;
      var15.setBrightness(983055);
      if (par1 == Blocks.grass) {
         var13 = false;
      } else if (this.hasOverrideBlockTexture()) {
         var13 = false;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3 - 1, par4, 0)) {
         if (this.renderMinY <= 0.0) {
            par3--;
         }

         this.aoBrightnessXYNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         this.aoBrightnessYZNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         this.aoBrightnessYZNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         this.aoBrightnessXYPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         this.aoLightValueScratchXYNN = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         this.aoLightValueScratchYZNN = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         this.aoLightValueScratchYZNP = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         this.aoLightValueScratchXYPN = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         boolean var16 = this.blockAccess.a_(par2 + 1, par3 - 1, par4).isTranslucent();
         boolean var17 = this.blockAccess.a_(par2 - 1, par3 - 1, par4).isTranslucent();
         boolean var18 = this.blockAccess.a_(par2, par3 - 1, par4 + 1).isTranslucent();
         boolean var19 = this.blockAccess.a_(par2, par3 - 1, par4 - 1).isTranslucent();
         if (!var19 && !var17) {
            this.aoLightValueScratchXYZNNN = this.aoLightValueScratchXYNN;
            this.aoBrightnessXYZNNN = this.aoBrightnessXYNN;
         } else {
            this.aoLightValueScratchXYZNNN = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4 - 1);
            this.aoBrightnessXYZNNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4 - 1);
         }

         if (!var18 && !var17) {
            this.aoLightValueScratchXYZNNP = this.aoLightValueScratchXYNN;
            this.aoBrightnessXYZNNP = this.aoBrightnessXYNN;
         } else {
            this.aoLightValueScratchXYZNNP = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4 + 1);
            this.aoBrightnessXYZNNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4 + 1);
         }

         if (!var19 && !var16) {
            this.aoLightValueScratchXYZPNN = this.aoLightValueScratchXYPN;
            this.aoBrightnessXYZPNN = this.aoBrightnessXYPN;
         } else {
            this.aoLightValueScratchXYZPNN = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4 - 1);
            this.aoBrightnessXYZPNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4 - 1);
         }

         if (!var18 && !var16) {
            this.aoLightValueScratchXYZPNP = this.aoLightValueScratchXYPN;
            this.aoBrightnessXYZPNP = this.aoBrightnessXYPN;
         } else {
            this.aoLightValueScratchXYZPNP = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4 + 1);
            this.aoBrightnessXYZPNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4 + 1);
         }

         if (this.renderMinY <= 0.0) {
            par3++;
         }

         int var20 = var14;
         if (this.renderMinY <= 0.0 || !this.blockAccess.a_(par2, par3 - 1, par4).isOpaqueCube()) {
            var20 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         }

         float var21 = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         var9 = (this.aoLightValueScratchXYZNNP + this.aoLightValueScratchXYNN + this.aoLightValueScratchYZNP + var21) / (float)4;
         var12 = (this.aoLightValueScratchYZNP + var21 + this.aoLightValueScratchXYZPNP + this.aoLightValueScratchXYPN) / (float)4;
         var11 = (var21 + this.aoLightValueScratchYZNN + this.aoLightValueScratchXYPN + this.aoLightValueScratchXYZPNN) / (float)4;
         var10 = (this.aoLightValueScratchXYNN + this.aoLightValueScratchXYZNNN + var21 + this.aoLightValueScratchYZNN) / (float)4;
         this.brightnessTopLeft = this.getAoBrightness(this.aoBrightnessXYZNNP, this.aoBrightnessXYNN, this.aoBrightnessYZNP, var20);
         this.brightnessTopRight = this.getAoBrightness(this.aoBrightnessYZNP, this.aoBrightnessXYZPNP, this.aoBrightnessXYPN, var20);
         this.brightnessBottomRight = this.getAoBrightness(this.aoBrightnessYZNN, this.aoBrightnessXYPN, this.aoBrightnessXYZPNN, var20);
         this.brightnessBottomLeft = this.getAoBrightness(this.aoBrightnessXYNN, this.aoBrightnessXYZNNN, this.aoBrightnessYZNN, var20);
         if (var13) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 0.7380952F * 0.67741936F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 0.45212764F * 1.1058824F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 0.9285714F * 0.53846157F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 0.7822581F * 0.63917524F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 2.1363637F * 0.23404254F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 0.24242425F * 2.0625F;
         }

         this.colorRedTopLeft *= var9;
         this.colorGreenTopLeft *= var9;
         this.colorBlueTopLeft *= var9;
         this.colorRedBottomLeft *= var10;
         this.colorGreenBottomLeft *= var10;
         this.colorBlueBottomLeft *= var10;
         this.colorRedBottomRight *= var11;
         this.colorGreenBottomRight *= var11;
         this.colorBlueBottomRight *= var11;
         this.colorRedTopRight *= var12;
         this.colorGreenTopRight *= var12;
         this.colorBlueTopRight *= var12;
         this.renderFaceYNeg(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 0));
         var8 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3 + 1, par4, 1)) {
         if (this.renderMaxY >= 1.0) {
            par3++;
         }

         this.aoBrightnessXYNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         this.aoBrightnessXYPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         this.aoBrightnessYZPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         this.aoBrightnessYZPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         this.aoLightValueScratchXYNP = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         this.aoLightValueScratchXYPP = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         this.aoLightValueScratchYZPN = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         this.aoLightValueScratchYZPP = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         boolean var55 = this.blockAccess.a_(par2 + 1, par3 + 1, par4).isTranslucent();
         boolean var60 = this.blockAccess.a_(par2 - 1, par3 + 1, par4).isTranslucent();
         boolean var65 = this.blockAccess.a_(par2, par3 + 1, par4 + 1).isTranslucent();
         boolean var70 = this.blockAccess.a_(par2, par3 + 1, par4 - 1).isTranslucent();
         if (!var70 && !var60) {
            this.aoLightValueScratchXYZNPN = this.aoLightValueScratchXYNP;
            this.aoBrightnessXYZNPN = this.aoBrightnessXYNP;
         } else {
            this.aoLightValueScratchXYZNPN = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4 - 1);
            this.aoBrightnessXYZNPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4 - 1);
         }

         if (!var70 && !var55) {
            this.aoLightValueScratchXYZPPN = this.aoLightValueScratchXYPP;
            this.aoBrightnessXYZPPN = this.aoBrightnessXYPP;
         } else {
            this.aoLightValueScratchXYZPPN = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4 - 1);
            this.aoBrightnessXYZPPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4 - 1);
         }

         if (!var65 && !var60) {
            this.aoLightValueScratchXYZNPP = this.aoLightValueScratchXYNP;
            this.aoBrightnessXYZNPP = this.aoBrightnessXYNP;
         } else {
            this.aoLightValueScratchXYZNPP = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4 + 1);
            this.aoBrightnessXYZNPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4 + 1);
         }

         if (!var65 && !var55) {
            this.aoLightValueScratchXYZPPP = this.aoLightValueScratchXYPP;
            this.aoBrightnessXYZPPP = this.aoBrightnessXYPP;
         } else {
            this.aoLightValueScratchXYZPPP = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4 + 1);
            this.aoBrightnessXYZPPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4 + 1);
         }

         if (this.renderMaxY >= 1.0) {
            par3--;
         }

         int var75 = var14;
         if (this.renderMaxY >= 1.0 || !this.blockAccess.a_(par2, par3 + 1, par4).isOpaqueCube()) {
            var75 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         }

         float var80 = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         var12 = (this.aoLightValueScratchXYZNPP + this.aoLightValueScratchXYNP + this.aoLightValueScratchYZPP + var80) / (float)4;
         var9 = (this.aoLightValueScratchYZPP + var80 + this.aoLightValueScratchXYZPPP + this.aoLightValueScratchXYPP) / (float)4;
         var10 = (var80 + this.aoLightValueScratchYZPN + this.aoLightValueScratchXYPP + this.aoLightValueScratchXYZPPN) / (float)4;
         var11 = (this.aoLightValueScratchXYNP + this.aoLightValueScratchXYZNPN + var80 + this.aoLightValueScratchYZPN) / (float)4;
         this.brightnessTopRight = this.getAoBrightness(this.aoBrightnessXYZNPP, this.aoBrightnessXYNP, this.aoBrightnessYZPP, var75);
         this.brightnessTopLeft = this.getAoBrightness(this.aoBrightnessYZPP, this.aoBrightnessXYZPPP, this.aoBrightnessXYPP, var75);
         this.brightnessBottomLeft = this.getAoBrightness(this.aoBrightnessYZPN, this.aoBrightnessXYPP, this.aoBrightnessXYZPPN, var75);
         this.brightnessBottomRight = this.getAoBrightness(this.aoBrightnessXYNP, this.aoBrightnessXYZNPN, this.aoBrightnessYZPN, var75);
         this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5;
         this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6;
         this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7;
         this.colorRedTopLeft *= var9;
         this.colorGreenTopLeft *= var9;
         this.colorBlueTopLeft *= var9;
         this.colorRedBottomLeft *= var10;
         this.colorGreenBottomLeft *= var10;
         this.colorBlueBottomLeft *= var10;
         this.colorRedBottomRight *= var11;
         this.colorGreenBottomRight *= var11;
         this.colorBlueBottomRight *= var11;
         this.colorRedTopRight *= var12;
         this.colorGreenTopRight *= var12;
         this.colorBlueTopRight *= var12;
         this.renderFaceYPos(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 1));
         var8 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3, par4 - 1, 2)) {
         if (this.renderMinZ <= 0.0) {
            par4--;
         }

         this.aoLightValueScratchXZNN = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         this.aoLightValueScratchYZNN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         this.aoLightValueScratchYZPN = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         this.aoLightValueScratchXZPN = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         this.aoBrightnessXZNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         this.aoBrightnessYZNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         this.aoBrightnessYZPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         this.aoBrightnessXZPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         boolean var56 = this.blockAccess.a_(par2 + 1, par3, par4 - 1).isTranslucent();
         boolean var61 = this.blockAccess.a_(par2 - 1, par3, par4 - 1).isTranslucent();
         boolean var66 = this.blockAccess.a_(par2, par3 + 1, par4 - 1).isTranslucent();
         boolean var71 = this.blockAccess.a_(par2, par3 - 1, par4 - 1).isTranslucent();
         if (!var61 && !var71) {
            this.aoLightValueScratchXYZNNN = this.aoLightValueScratchXZNN;
            this.aoBrightnessXYZNNN = this.aoBrightnessXZNN;
         } else {
            this.aoLightValueScratchXYZNNN = this.getAmbientOcclusionLightValue(par2 - 1, par3 - 1, par4);
            this.aoBrightnessXYZNNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3 - 1, par4);
         }

         if (!var61 && !var66) {
            this.aoLightValueScratchXYZNPN = this.aoLightValueScratchXZNN;
            this.aoBrightnessXYZNPN = this.aoBrightnessXZNN;
         } else {
            this.aoLightValueScratchXYZNPN = this.getAmbientOcclusionLightValue(par2 - 1, par3 + 1, par4);
            this.aoBrightnessXYZNPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3 + 1, par4);
         }

         if (!var56 && !var71) {
            this.aoLightValueScratchXYZPNN = this.aoLightValueScratchXZPN;
            this.aoBrightnessXYZPNN = this.aoBrightnessXZPN;
         } else {
            this.aoLightValueScratchXYZPNN = this.getAmbientOcclusionLightValue(par2 + 1, par3 - 1, par4);
            this.aoBrightnessXYZPNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3 - 1, par4);
         }

         if (!var56 && !var66) {
            this.aoLightValueScratchXYZPPN = this.aoLightValueScratchXZPN;
            this.aoBrightnessXYZPPN = this.aoBrightnessXZPN;
         } else {
            this.aoLightValueScratchXYZPPN = this.getAmbientOcclusionLightValue(par2 + 1, par3 + 1, par4);
            this.aoBrightnessXYZPPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3 + 1, par4);
         }

         if (this.renderMinZ <= 0.0) {
            par4++;
         }

         int var76 = var14;
         if (this.renderMinZ <= 0.0 || !this.blockAccess.a_(par2, par3, par4 - 1).isOpaqueCube()) {
            var76 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         }

         float var81 = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         float var22 = (this.aoLightValueScratchXZNN + this.aoLightValueScratchXYZNPN + var81 + this.aoLightValueScratchYZPN) / (float)4;
         float var23 = (var81 + this.aoLightValueScratchYZPN + this.aoLightValueScratchXZPN + this.aoLightValueScratchXYZPPN) / (float)4;
         float var24 = (this.aoLightValueScratchYZNN + var81 + this.aoLightValueScratchXYZPNN + this.aoLightValueScratchXZPN) / (float)4;
         float var25 = (this.aoLightValueScratchXYZNNN + this.aoLightValueScratchXZNN + this.aoLightValueScratchYZNN + var81) / (float)4;
         var9 = (float)(
            (double)var22 * this.renderMaxY * (1.0 - this.renderMinX)
               + (double)var23 * this.renderMaxY * this.renderMinX
               + (double)var24 * (1.0 - this.renderMaxY) * this.renderMinX
               + (double)var25 * (1.0 - this.renderMaxY) * (1.0 - this.renderMinX)
         );
         var10 = (float)(
            (double)var22 * this.renderMaxY * (1.0 - this.renderMaxX)
               + (double)var23 * this.renderMaxY * this.renderMaxX
               + (double)var24 * (1.0 - this.renderMaxY) * this.renderMaxX
               + (double)var25 * (1.0 - this.renderMaxY) * (1.0 - this.renderMaxX)
         );
         var11 = (float)(
            (double)var22 * this.renderMinY * (1.0 - this.renderMaxX)
               + (double)var23 * this.renderMinY * this.renderMaxX
               + (double)var24 * (1.0 - this.renderMinY) * this.renderMaxX
               + (double)var25 * (1.0 - this.renderMinY) * (1.0 - this.renderMaxX)
         );
         var12 = (float)(
            (double)var22 * this.renderMinY * (1.0 - this.renderMinX)
               + (double)var23 * this.renderMinY * this.renderMinX
               + (double)var24 * (1.0 - this.renderMinY) * this.renderMinX
               + (double)var25 * (1.0 - this.renderMinY) * (1.0 - this.renderMinX)
         );
         int var26 = this.getAoBrightness(this.aoBrightnessXZNN, this.aoBrightnessXYZNPN, this.aoBrightnessYZPN, var76);
         int var27 = this.getAoBrightness(this.aoBrightnessYZPN, this.aoBrightnessXZPN, this.aoBrightnessXYZPPN, var76);
         int var28 = this.getAoBrightness(this.aoBrightnessYZNN, this.aoBrightnessXYZPNN, this.aoBrightnessXZPN, var76);
         int var29 = this.getAoBrightness(this.aoBrightnessXYZNNN, this.aoBrightnessXZNN, this.aoBrightnessYZNN, var76);
         this.brightnessTopLeft = this.mixAoBrightness(
            var26,
            var27,
            var28,
            var29,
            this.renderMaxY * (1.0 - this.renderMinX),
            this.renderMaxY * this.renderMinX,
            (1.0 - this.renderMaxY) * this.renderMinX,
            (1.0 - this.renderMaxY) * (1.0 - this.renderMinX)
         );
         this.brightnessBottomLeft = this.mixAoBrightness(
            var26,
            var27,
            var28,
            var29,
            this.renderMaxY * (1.0 - this.renderMaxX),
            this.renderMaxY * this.renderMaxX,
            (1.0 - this.renderMaxY) * this.renderMaxX,
            (1.0 - this.renderMaxY) * (1.0 - this.renderMaxX)
         );
         this.brightnessBottomRight = this.mixAoBrightness(
            var26,
            var27,
            var28,
            var29,
            this.renderMinY * (1.0 - this.renderMaxX),
            this.renderMinY * this.renderMaxX,
            (1.0 - this.renderMinY) * this.renderMaxX,
            (1.0 - this.renderMinY) * (1.0 - this.renderMaxX)
         );
         this.brightnessTopRight = this.mixAoBrightness(
            var26,
            var27,
            var28,
            var29,
            this.renderMinY * (1.0 - this.renderMinX),
            this.renderMinY * this.renderMinX,
            (1.0 - this.renderMinY) * this.renderMinX,
            (1.0 - this.renderMinY) * (1.0 - this.renderMinX)
         );
         if (var13) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 0.023529412F * 34.0F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 0.8518519F * 0.9391304F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 0.7304348F * 1.0952381F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 0.08791208F * 9.1F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 32.666668F * 0.024489796F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 0.047058824F * 17.0F;
         }

         this.colorRedTopLeft *= var9;
         this.colorGreenTopLeft *= var9;
         this.colorBlueTopLeft *= var9;
         this.colorRedBottomLeft *= var10;
         this.colorGreenBottomLeft *= var10;
         this.colorBlueBottomLeft *= var10;
         this.colorRedBottomRight *= var11;
         this.colorGreenBottomRight *= var11;
         this.colorBlueBottomRight *= var11;
         this.colorRedTopRight *= var12;
         this.colorGreenTopRight *= var12;
         this.colorBlueTopRight *= var12;
         IIcon var30 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 2);
         this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)par4, var30);
         if (fancyGrass && var30.getIconName().equals("grass_side") && !this.hasOverrideBlockTexture()) {
            this.colorRedTopLeft *= par5;
            this.colorRedBottomLeft *= par5;
            this.colorRedBottomRight *= par5;
            this.colorRedTopRight *= par5;
            this.colorGreenTopLeft *= par6;
            this.colorGreenBottomLeft *= par6;
            this.colorGreenBottomRight *= par6;
            this.colorGreenTopRight *= par6;
            this.colorBlueTopLeft *= par7;
            this.colorBlueBottomLeft *= par7;
            this.colorBlueBottomRight *= par7;
            this.colorBlueTopRight *= par7;
            this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var8 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3, par4 + 1, 3)) {
         if (this.renderMaxZ >= 1.0) {
            par4++;
         }

         this.aoLightValueScratchXZNP = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         this.aoLightValueScratchXZPP = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         this.aoLightValueScratchYZNP = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         this.aoLightValueScratchYZPP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         this.aoBrightnessXZNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         this.aoBrightnessXZPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         this.aoBrightnessYZNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         this.aoBrightnessYZPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         boolean var57 = this.blockAccess.a_(par2 + 1, par3, par4 + 1).isTranslucent();
         boolean var62 = this.blockAccess.a_(par2 - 1, par3, par4 + 1).isTranslucent();
         boolean var67 = this.blockAccess.a_(par2, par3 + 1, par4 + 1).isTranslucent();
         boolean var72 = this.blockAccess.a_(par2, par3 - 1, par4 + 1).isTranslucent();
         if (!var62 && !var72) {
            this.aoLightValueScratchXYZNNP = this.aoLightValueScratchXZNP;
            this.aoBrightnessXYZNNP = this.aoBrightnessXZNP;
         } else {
            this.aoLightValueScratchXYZNNP = this.getAmbientOcclusionLightValue(par2 - 1, par3 - 1, par4);
            this.aoBrightnessXYZNNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3 - 1, par4);
         }

         if (!var62 && !var67) {
            this.aoLightValueScratchXYZNPP = this.aoLightValueScratchXZNP;
            this.aoBrightnessXYZNPP = this.aoBrightnessXZNP;
         } else {
            this.aoLightValueScratchXYZNPP = this.getAmbientOcclusionLightValue(par2 - 1, par3 + 1, par4);
            this.aoBrightnessXYZNPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3 + 1, par4);
         }

         if (!var57 && !var72) {
            this.aoLightValueScratchXYZPNP = this.aoLightValueScratchXZPP;
            this.aoBrightnessXYZPNP = this.aoBrightnessXZPP;
         } else {
            this.aoLightValueScratchXYZPNP = this.getAmbientOcclusionLightValue(par2 + 1, par3 - 1, par4);
            this.aoBrightnessXYZPNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3 - 1, par4);
         }

         if (!var57 && !var67) {
            this.aoLightValueScratchXYZPPP = this.aoLightValueScratchXZPP;
            this.aoBrightnessXYZPPP = this.aoBrightnessXZPP;
         } else {
            this.aoLightValueScratchXYZPPP = this.getAmbientOcclusionLightValue(par2 + 1, par3 + 1, par4);
            this.aoBrightnessXYZPPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3 + 1, par4);
         }

         if (this.renderMaxZ >= 1.0) {
            par4--;
         }

         int var77 = var14;
         if (this.renderMaxZ >= 1.0 || !this.blockAccess.a_(par2, par3, par4 + 1).isOpaqueCube()) {
            var77 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         }

         float var82 = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         float var85 = (this.aoLightValueScratchXZNP + this.aoLightValueScratchXYZNPP + var82 + this.aoLightValueScratchYZPP) / (float)4;
         float var88 = (var82 + this.aoLightValueScratchYZPP + this.aoLightValueScratchXZPP + this.aoLightValueScratchXYZPPP) / (float)4;
         float var91 = (this.aoLightValueScratchYZNP + var82 + this.aoLightValueScratchXYZPNP + this.aoLightValueScratchXZPP) / (float)4;
         float var94 = (this.aoLightValueScratchXYZNNP + this.aoLightValueScratchXZNP + this.aoLightValueScratchYZNP + var82) / (float)4;
         var9 = (float)(
            (double)var85 * this.renderMaxY * (1.0 - this.renderMinX)
               + (double)var88 * this.renderMaxY * this.renderMinX
               + (double)var91 * (1.0 - this.renderMaxY) * this.renderMinX
               + (double)var94 * (1.0 - this.renderMaxY) * (1.0 - this.renderMinX)
         );
         var10 = (float)(
            (double)var85 * this.renderMinY * (1.0 - this.renderMinX)
               + (double)var88 * this.renderMinY * this.renderMinX
               + (double)var91 * (1.0 - this.renderMinY) * this.renderMinX
               + (double)var94 * (1.0 - this.renderMinY) * (1.0 - this.renderMinX)
         );
         var11 = (float)(
            (double)var85 * this.renderMinY * (1.0 - this.renderMaxX)
               + (double)var88 * this.renderMinY * this.renderMaxX
               + (double)var91 * (1.0 - this.renderMinY) * this.renderMaxX
               + (double)var94 * (1.0 - this.renderMinY) * (1.0 - this.renderMaxX)
         );
         var12 = (float)(
            (double)var85 * this.renderMaxY * (1.0 - this.renderMaxX)
               + (double)var88 * this.renderMaxY * this.renderMaxX
               + (double)var91 * (1.0 - this.renderMaxY) * this.renderMaxX
               + (double)var94 * (1.0 - this.renderMaxY) * (1.0 - this.renderMaxX)
         );
         int var97 = this.getAoBrightness(this.aoBrightnessXZNP, this.aoBrightnessXYZNPP, this.aoBrightnessYZPP, var77);
         int var100 = this.getAoBrightness(this.aoBrightnessYZPP, this.aoBrightnessXZPP, this.aoBrightnessXYZPPP, var77);
         int var103 = this.getAoBrightness(this.aoBrightnessYZNP, this.aoBrightnessXYZPNP, this.aoBrightnessXZPP, var77);
         int var106 = this.getAoBrightness(this.aoBrightnessXYZNNP, this.aoBrightnessXZNP, this.aoBrightnessYZNP, var77);
         this.brightnessTopLeft = this.mixAoBrightness(
            var97,
            var106,
            var103,
            var100,
            this.renderMaxY * (1.0 - this.renderMinX),
            (1.0 - this.renderMaxY) * (1.0 - this.renderMinX),
            (1.0 - this.renderMaxY) * this.renderMinX,
            this.renderMaxY * this.renderMinX
         );
         this.brightnessBottomLeft = this.mixAoBrightness(
            var97,
            var106,
            var103,
            var100,
            this.renderMinY * (1.0 - this.renderMinX),
            (1.0 - this.renderMinY) * (1.0 - this.renderMinX),
            (1.0 - this.renderMinY) * this.renderMinX,
            this.renderMinY * this.renderMinX
         );
         this.brightnessBottomRight = this.mixAoBrightness(
            var97,
            var106,
            var103,
            var100,
            this.renderMinY * (1.0 - this.renderMaxX),
            (1.0 - this.renderMinY) * (1.0 - this.renderMaxX),
            (1.0 - this.renderMinY) * this.renderMaxX,
            this.renderMinY * this.renderMaxX
         );
         this.brightnessTopRight = this.mixAoBrightness(
            var97,
            var106,
            var103,
            var100,
            this.renderMaxY * (1.0 - this.renderMaxX),
            (1.0 - this.renderMaxY) * (1.0 - this.renderMaxX),
            (1.0 - this.renderMaxY) * this.renderMaxX,
            this.renderMaxY * this.renderMaxX
         );
         if (var13) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 0.6210526F * 1.2881356F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 0.5F * 1.6F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 15.679999F * 0.05102041F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 3.875F * 0.20645161F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 0.91034484F * 0.8787879F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 0.14285715F * 5.6F;
         }

         this.colorRedTopLeft *= var9;
         this.colorGreenTopLeft *= var9;
         this.colorBlueTopLeft *= var9;
         this.colorRedBottomLeft *= var10;
         this.colorGreenBottomLeft *= var10;
         this.colorBlueBottomLeft *= var10;
         this.colorRedBottomRight *= var11;
         this.colorGreenBottomRight *= var11;
         this.colorBlueBottomRight *= var11;
         this.colorRedTopRight *= var12;
         this.colorGreenTopRight *= var12;
         this.colorBlueTopRight *= var12;
         IIcon var109 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 3);
         this.renderFaceZPos(par1, (double)par2, (double)par3, (double)par4, var109);
         if (fancyGrass && var109.getIconName().equals("grass_side") && !this.hasOverrideBlockTexture()) {
            this.colorRedTopLeft *= par5;
            this.colorRedBottomLeft *= par5;
            this.colorRedBottomRight *= par5;
            this.colorRedTopRight *= par5;
            this.colorGreenTopLeft *= par6;
            this.colorGreenBottomLeft *= par6;
            this.colorGreenBottomRight *= par6;
            this.colorGreenTopRight *= par6;
            this.colorBlueTopLeft *= par7;
            this.colorBlueBottomLeft *= par7;
            this.colorBlueBottomRight *= par7;
            this.colorBlueTopRight *= par7;
            this.renderFaceZPos(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var8 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2 - 1, par3, par4, 4)) {
         if (this.renderMinX <= 0.0) {
            par2--;
         }

         this.aoLightValueScratchXYNN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         this.aoLightValueScratchXZNN = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         this.aoLightValueScratchXZNP = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         this.aoLightValueScratchXYNP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         this.aoBrightnessXYNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         this.aoBrightnessXZNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         this.aoBrightnessXZNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         this.aoBrightnessXYNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         boolean var58 = this.blockAccess.a_(par2 - 1, par3 + 1, par4).isTranslucent();
         boolean var63 = this.blockAccess.a_(par2 - 1, par3 - 1, par4).isTranslucent();
         boolean var68 = this.blockAccess.a_(par2 - 1, par3, par4 - 1).isTranslucent();
         boolean var73 = this.blockAccess.a_(par2 - 1, par3, par4 + 1).isTranslucent();
         if (!var68 && !var63) {
            this.aoLightValueScratchXYZNNN = this.aoLightValueScratchXZNN;
            this.aoBrightnessXYZNNN = this.aoBrightnessXZNN;
         } else {
            this.aoLightValueScratchXYZNNN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4 - 1);
            this.aoBrightnessXYZNNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4 - 1);
         }

         if (!var73 && !var63) {
            this.aoLightValueScratchXYZNNP = this.aoLightValueScratchXZNP;
            this.aoBrightnessXYZNNP = this.aoBrightnessXZNP;
         } else {
            this.aoLightValueScratchXYZNNP = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4 + 1);
            this.aoBrightnessXYZNNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4 + 1);
         }

         if (!var68 && !var58) {
            this.aoLightValueScratchXYZNPN = this.aoLightValueScratchXZNN;
            this.aoBrightnessXYZNPN = this.aoBrightnessXZNN;
         } else {
            this.aoLightValueScratchXYZNPN = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4 - 1);
            this.aoBrightnessXYZNPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4 - 1);
         }

         if (!var73 && !var58) {
            this.aoLightValueScratchXYZNPP = this.aoLightValueScratchXZNP;
            this.aoBrightnessXYZNPP = this.aoBrightnessXZNP;
         } else {
            this.aoLightValueScratchXYZNPP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4 + 1);
            this.aoBrightnessXYZNPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4 + 1);
         }

         if (this.renderMinX <= 0.0) {
            par2++;
         }

         int var78 = var14;
         if (this.renderMinX <= 0.0 || !this.blockAccess.a_(par2 - 1, par3, par4).isOpaqueCube()) {
            var78 = par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4);
         }

         float var83 = this.getAmbientOcclusionLightValue(par2 - 1, par3, par4);
         float var86 = (this.aoLightValueScratchXYNN + this.aoLightValueScratchXYZNNP + var83 + this.aoLightValueScratchXZNP) / (float)4;
         float var89 = (var83 + this.aoLightValueScratchXZNP + this.aoLightValueScratchXYNP + this.aoLightValueScratchXYZNPP) / (float)4;
         float var92 = (this.aoLightValueScratchXZNN + var83 + this.aoLightValueScratchXYZNPN + this.aoLightValueScratchXYNP) / (float)4;
         float var95 = (this.aoLightValueScratchXYZNNN + this.aoLightValueScratchXYNN + this.aoLightValueScratchXZNN + var83) / (float)4;
         var9 = (float)(
            (double)var89 * this.renderMaxY * this.renderMaxZ
               + (double)var92 * this.renderMaxY * (1.0 - this.renderMaxZ)
               + (double)var95 * (1.0 - this.renderMaxY) * (1.0 - this.renderMaxZ)
               + (double)var86 * (1.0 - this.renderMaxY) * this.renderMaxZ
         );
         var10 = (float)(
            (double)var89 * this.renderMaxY * this.renderMinZ
               + (double)var92 * this.renderMaxY * (1.0 - this.renderMinZ)
               + (double)var95 * (1.0 - this.renderMaxY) * (1.0 - this.renderMinZ)
               + (double)var86 * (1.0 - this.renderMaxY) * this.renderMinZ
         );
         var11 = (float)(
            (double)var89 * this.renderMinY * this.renderMinZ
               + (double)var92 * this.renderMinY * (1.0 - this.renderMinZ)
               + (double)var95 * (1.0 - this.renderMinY) * (1.0 - this.renderMinZ)
               + (double)var86 * (1.0 - this.renderMinY) * this.renderMinZ
         );
         var12 = (float)(
            (double)var89 * this.renderMinY * this.renderMaxZ
               + (double)var92 * this.renderMinY * (1.0 - this.renderMaxZ)
               + (double)var95 * (1.0 - this.renderMinY) * (1.0 - this.renderMaxZ)
               + (double)var86 * (1.0 - this.renderMinY) * this.renderMaxZ
         );
         int var98 = this.getAoBrightness(this.aoBrightnessXYNN, this.aoBrightnessXYZNNP, this.aoBrightnessXZNP, var78);
         int var101 = this.getAoBrightness(this.aoBrightnessXZNP, this.aoBrightnessXYNP, this.aoBrightnessXYZNPP, var78);
         int var104 = this.getAoBrightness(this.aoBrightnessXZNN, this.aoBrightnessXYZNPN, this.aoBrightnessXYNP, var78);
         int var107 = this.getAoBrightness(this.aoBrightnessXYZNNN, this.aoBrightnessXYNN, this.aoBrightnessXZNN, var78);
         this.brightnessTopLeft = this.mixAoBrightness(
            var101,
            var104,
            var107,
            var98,
            this.renderMaxY * this.renderMaxZ,
            this.renderMaxY * (1.0 - this.renderMaxZ),
            (1.0 - this.renderMaxY) * (1.0 - this.renderMaxZ),
            (1.0 - this.renderMaxY) * this.renderMaxZ
         );
         this.brightnessBottomLeft = this.mixAoBrightness(
            var101,
            var104,
            var107,
            var98,
            this.renderMaxY * this.renderMinZ,
            this.renderMaxY * (1.0 - this.renderMinZ),
            (1.0 - this.renderMaxY) * (1.0 - this.renderMinZ),
            (1.0 - this.renderMaxY) * this.renderMinZ
         );
         this.brightnessBottomRight = this.mixAoBrightness(
            var101,
            var104,
            var107,
            var98,
            this.renderMinY * this.renderMinZ,
            this.renderMinY * (1.0 - this.renderMinZ),
            (1.0 - this.renderMinY) * (1.0 - this.renderMinZ),
            (1.0 - this.renderMinY) * this.renderMinZ
         );
         this.brightnessTopRight = this.mixAoBrightness(
            var101,
            var104,
            var107,
            var98,
            this.renderMinY * this.renderMaxZ,
            this.renderMinY * (1.0 - this.renderMaxZ),
            (1.0 - this.renderMinY) * (1.0 - this.renderMaxZ),
            (1.0 - this.renderMinY) * this.renderMaxZ
         );
         if (var13) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 0.07368421F * 8.142858F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 1.5428572F * 0.3888889F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 1.6571429F * 0.36206898F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 1.255814F * 0.47777778F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 0.061016954F * 9.833333F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 2.8500001F * 0.21052632F;
         }

         this.colorRedTopLeft *= var9;
         this.colorGreenTopLeft *= var9;
         this.colorBlueTopLeft *= var9;
         this.colorRedBottomLeft *= var10;
         this.colorGreenBottomLeft *= var10;
         this.colorBlueBottomLeft *= var10;
         this.colorRedBottomRight *= var11;
         this.colorGreenBottomRight *= var11;
         this.colorBlueBottomRight *= var11;
         this.colorRedTopRight *= var12;
         this.colorGreenTopRight *= var12;
         this.colorBlueTopRight *= var12;
         IIcon var110 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 4);
         this.renderFaceXNeg(par1, (double)par2, (double)par3, (double)par4, var110);
         if (fancyGrass && var110.getIconName().equals("grass_side") && !this.hasOverrideBlockTexture()) {
            this.colorRedTopLeft *= par5;
            this.colorRedBottomLeft *= par5;
            this.colorRedBottomRight *= par5;
            this.colorRedTopRight *= par5;
            this.colorGreenTopLeft *= par6;
            this.colorGreenBottomLeft *= par6;
            this.colorGreenBottomRight *= par6;
            this.colorGreenTopRight *= par6;
            this.colorBlueTopLeft *= par7;
            this.colorBlueBottomLeft *= par7;
            this.colorBlueBottomRight *= par7;
            this.colorBlueTopRight *= par7;
            this.renderFaceXNeg(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var8 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2 + 1, par3, par4, 5)) {
         if (this.renderMaxX >= 1.0) {
            par2++;
         }

         this.aoLightValueScratchXYPN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4);
         this.aoLightValueScratchXZPN = this.getAmbientOcclusionLightValue(par2, par3, par4 - 1);
         this.aoLightValueScratchXZPP = this.getAmbientOcclusionLightValue(par2, par3, par4 + 1);
         this.aoLightValueScratchXYPP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4);
         this.aoBrightnessXYPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4);
         this.aoBrightnessXZPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1);
         this.aoBrightnessXZPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1);
         this.aoBrightnessXYPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4);
         boolean var59 = this.blockAccess.a_(par2 + 1, par3 + 1, par4).isTranslucent();
         boolean var64 = this.blockAccess.a_(par2 + 1, par3 - 1, par4).isTranslucent();
         boolean var69 = this.blockAccess.a_(par2 + 1, par3, par4 + 1).isTranslucent();
         boolean var74 = this.blockAccess.a_(par2 + 1, par3, par4 - 1).isTranslucent();
         if (!var64 && !var74) {
            this.aoLightValueScratchXYZPNN = this.aoLightValueScratchXZPN;
            this.aoBrightnessXYZPNN = this.aoBrightnessXZPN;
         } else {
            this.aoLightValueScratchXYZPNN = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4 - 1);
            this.aoBrightnessXYZPNN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4 - 1);
         }

         if (!var64 && !var69) {
            this.aoLightValueScratchXYZPNP = this.aoLightValueScratchXZPP;
            this.aoBrightnessXYZPNP = this.aoBrightnessXZPP;
         } else {
            this.aoLightValueScratchXYZPNP = this.getAmbientOcclusionLightValue(par2, par3 - 1, par4 + 1);
            this.aoBrightnessXYZPNP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4 + 1);
         }

         if (!var59 && !var74) {
            this.aoLightValueScratchXYZPPN = this.aoLightValueScratchXZPN;
            this.aoBrightnessXYZPPN = this.aoBrightnessXZPN;
         } else {
            this.aoLightValueScratchXYZPPN = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4 - 1);
            this.aoBrightnessXYZPPN = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4 - 1);
         }

         if (!var59 && !var69) {
            this.aoLightValueScratchXYZPPP = this.aoLightValueScratchXZPP;
            this.aoBrightnessXYZPPP = this.aoBrightnessXZPP;
         } else {
            this.aoLightValueScratchXYZPPP = this.getAmbientOcclusionLightValue(par2, par3 + 1, par4 + 1);
            this.aoBrightnessXYZPPP = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4 + 1);
         }

         if (this.renderMaxX >= 1.0) {
            par2--;
         }

         int var79 = var14;
         if (this.renderMaxX >= 1.0 || !this.blockAccess.a_(par2 + 1, par3, par4).isOpaqueCube()) {
            var79 = par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4);
         }

         float var84 = this.getAmbientOcclusionLightValue(par2 + 1, par3, par4);
         float var87 = (this.aoLightValueScratchXYPN + this.aoLightValueScratchXYZPNP + var84 + this.aoLightValueScratchXZPP) / (float)4;
         float var90 = (this.aoLightValueScratchXYZPNN + this.aoLightValueScratchXYPN + this.aoLightValueScratchXZPN + var84) / (float)4;
         float var93 = (this.aoLightValueScratchXZPN + var84 + this.aoLightValueScratchXYZPPN + this.aoLightValueScratchXYPP) / (float)4;
         float var96 = (var84 + this.aoLightValueScratchXZPP + this.aoLightValueScratchXYPP + this.aoLightValueScratchXYZPPP) / (float)4;
         var9 = (float)(
            (double)var87 * (1.0 - this.renderMinY) * this.renderMaxZ
               + (double)var90 * (1.0 - this.renderMinY) * (1.0 - this.renderMaxZ)
               + (double)var93 * this.renderMinY * (1.0 - this.renderMaxZ)
               + (double)var96 * this.renderMinY * this.renderMaxZ
         );
         var10 = (float)(
            (double)var87 * (1.0 - this.renderMinY) * this.renderMinZ
               + (double)var90 * (1.0 - this.renderMinY) * (1.0 - this.renderMinZ)
               + (double)var93 * this.renderMinY * (1.0 - this.renderMinZ)
               + (double)var96 * this.renderMinY * this.renderMinZ
         );
         var11 = (float)(
            (double)var87 * (1.0 - this.renderMaxY) * this.renderMinZ
               + (double)var90 * (1.0 - this.renderMaxY) * (1.0 - this.renderMinZ)
               + (double)var93 * this.renderMaxY * (1.0 - this.renderMinZ)
               + (double)var96 * this.renderMaxY * this.renderMinZ
         );
         var12 = (float)(
            (double)var87 * (1.0 - this.renderMaxY) * this.renderMaxZ
               + (double)var90 * (1.0 - this.renderMaxY) * (1.0 - this.renderMaxZ)
               + (double)var93 * this.renderMaxY * (1.0 - this.renderMaxZ)
               + (double)var96 * this.renderMaxY * this.renderMaxZ
         );
         int var99 = this.getAoBrightness(this.aoBrightnessXYPN, this.aoBrightnessXYZPNP, this.aoBrightnessXZPP, var79);
         int var102 = this.getAoBrightness(this.aoBrightnessXZPP, this.aoBrightnessXYPP, this.aoBrightnessXYZPPP, var79);
         int var105 = this.getAoBrightness(this.aoBrightnessXZPN, this.aoBrightnessXYZPPN, this.aoBrightnessXYPP, var79);
         int var108 = this.getAoBrightness(this.aoBrightnessXYZPNN, this.aoBrightnessXYPN, this.aoBrightnessXZPN, var79);
         this.brightnessTopLeft = this.mixAoBrightness(
            var99,
            var108,
            var105,
            var102,
            (1.0 - this.renderMinY) * this.renderMaxZ,
            (1.0 - this.renderMinY) * (1.0 - this.renderMaxZ),
            this.renderMinY * (1.0 - this.renderMaxZ),
            this.renderMinY * this.renderMaxZ
         );
         this.brightnessBottomLeft = this.mixAoBrightness(
            var99,
            var108,
            var105,
            var102,
            (1.0 - this.renderMinY) * this.renderMinZ,
            (1.0 - this.renderMinY) * (1.0 - this.renderMinZ),
            this.renderMinY * (1.0 - this.renderMinZ),
            this.renderMinY * this.renderMinZ
         );
         this.brightnessBottomRight = this.mixAoBrightness(
            var99,
            var108,
            var105,
            var102,
            (1.0 - this.renderMaxY) * this.renderMinZ,
            (1.0 - this.renderMaxY) * (1.0 - this.renderMinZ),
            this.renderMaxY * (1.0 - this.renderMinZ),
            this.renderMaxY * this.renderMinZ
         );
         this.brightnessTopRight = this.mixAoBrightness(
            var99,
            var108,
            var105,
            var102,
            (1.0 - this.renderMaxY) * this.renderMaxZ,
            (1.0 - this.renderMaxY) * (1.0 - this.renderMaxZ),
            this.renderMaxY * (1.0 - this.renderMaxZ),
            this.renderMaxY * this.renderMaxZ
         );
         if (var13) {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = par5 * 0.55135137F * 1.0882353F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = par6 * 1.8857144F * 0.3181818F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = par7 * 0.6911765F * 0.86808515F;
         } else {
            this.colorRedTopLeft = this.colorRedBottomLeft = this.colorRedBottomRight = this.colorRedTopRight = 0.43764707F * 1.3709677F;
            this.colorGreenTopLeft = this.colorGreenBottomLeft = this.colorGreenBottomRight = this.colorGreenTopRight = 0.92753625F * 0.646875F;
            this.colorBlueTopLeft = this.colorBlueBottomLeft = this.colorBlueBottomRight = this.colorBlueTopRight = 0.10666667F * 5.625F;
         }

         this.colorRedTopLeft *= var9;
         this.colorGreenTopLeft *= var9;
         this.colorBlueTopLeft *= var9;
         this.colorRedBottomLeft *= var10;
         this.colorGreenBottomLeft *= var10;
         this.colorBlueBottomLeft *= var10;
         this.colorRedBottomRight *= var11;
         this.colorGreenBottomRight *= var11;
         this.colorBlueBottomRight *= var11;
         this.colorRedTopRight *= var12;
         this.colorGreenTopRight *= var12;
         this.colorBlueTopRight *= var12;
         IIcon var111 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 5);
         this.renderFaceXPos(par1, (double)par2, (double)par3, (double)par4, var111);
         if (fancyGrass && var111.getIconName().equals("grass_side") && !this.hasOverrideBlockTexture()) {
            this.colorRedTopLeft *= par5;
            this.colorRedBottomLeft *= par5;
            this.colorRedBottomRight *= par5;
            this.colorRedTopRight *= par5;
            this.colorGreenTopLeft *= par6;
            this.colorGreenBottomLeft *= par6;
            this.colorGreenBottomRight *= par6;
            this.colorGreenTopRight *= par6;
            this.colorBlueTopLeft *= par7;
            this.colorBlueBottomLeft *= par7;
            this.colorBlueBottomRight *= par7;
            this.colorBlueTopRight *= par7;
            this.renderFaceXPos(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var8 = true;
      }

      this.enableAO = false;
      return var8;
   }

   public int getAoBrightness(int par1, int par2, int par3, int par4) {
      if (par1 == 0) {
         par1 = par4;
      }

      if (par2 == 0) {
         par2 = par4;
      }

      if (par3 == 0) {
         par3 = par4;
      }

      return par1 + par2 + par3 + par4 >> 2 & 16711935;
   }

   public int mixAoBrightness(int par1, int par2, int par3, int par4, double par5, double par6, double par7, double par8) {
      int var13 = (int)(
            (double)(par1 >> 16 & 0xFF) * par5 + (double)(par2 >> 16 & 0xFF) * par6 + (double)(par3 >> 16 & 0xFF) * par7 + (double)(par4 >> 16 & 0xFF) * par8
         )
         & 0xFF;
      int var14 = (int)((double)(par1 & 0xFF) * par5 + (double)(par2 & 0xFF) * par6 + (double)(par3 & 0xFF) * par7 + (double)(par4 & 0xFF) * par8) & 0xFF;
      return var13 << 16 | var14;
   }

   public boolean renderStandardBlockWithColorMultiplier(Block par1, int par2, int par3, int par4, float par5, float par6, float par7) {
      this.enableAO = false;
      boolean var8 = Tessellator.instance.defaultTexture;
      boolean var9 = Config.method_385() && var8;
      Tessellator var10 = Tessellator.instance;
      boolean var11 = false;
      int var12 = -1;
      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3 - 1, par4, 0)) {
         if (var12 < 0) {
            var12 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         float var13 = 0.4857143F * 1.0294118F;
         float var14 = var13;
         float var15 = var13;
         float var16 = var13;
         if (par1 != Blocks.grass) {
            var14 = var13 * par5;
            var15 = var13 * par6;
            var16 = var13 * par7;
         }

         var10.setBrightness(this.renderMinY > 0.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4));
         var10.setColorOpaque_F(var14, var15, var16);
         this.renderFaceYNeg(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 0));
         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3 + 1, par4, 1)) {
         if (var12 < 0) {
            var12 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         float var19 = 1.0F;
         float var20 = var19 * par5;
         float var25 = var19 * par6;
         float var30 = var19 * par7;
         var10.setBrightness(this.renderMaxY < 1.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4));
         var10.setColorOpaque_F(var20, var25, var30);
         this.renderFaceYPos(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 1));
         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3, par4 - 1, 2)) {
         if (var12 < 0) {
            var12 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         float var21 = 0.025316456F * 31.6F;
         float var26 = var21;
         float var31 = var21;
         float var17 = var21;
         if (par1 != Blocks.grass) {
            var26 = var21 * par5;
            var31 = var21 * par6;
            var17 = var21 * par7;
         }

         var10.setBrightness(this.renderMinZ > 0.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1));
         var10.setColorOpaque_F(var26, var31, var17);
         IIcon var18 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 2);
         if (var9) {
            if (var18 == TextureUtils.iconGrassSide || var18 == TextureUtils.iconMyceliumSide) {
               var18 = Config.getSideGrassTexture(this.blockAccess, par2, par3, par4, 2, var18);
               if (var18 == TextureUtils.iconGrassTop) {
                  var10.setColorOpaque_F(var26 * par5, var31 * par6, var17 * par7);
               }
            }

            if (var18 == TextureUtils.iconGrassSideSnowed) {
               var18 = Config.getSideSnowGrassTexture(this.blockAccess, par2, par3, par4, 2);
            }
         }

         this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)par4, var18);
         if (var8 && fancyGrass && var18 == TextureUtils.iconGrassSide && !this.hasOverrideBlockTexture()) {
            var10.setColorOpaque_F(var26 * par5, var31 * par6, var17 * par7);
            this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3, par4 + 1, 3)) {
         if (var12 < 0) {
            var12 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         float var22 = 0.73333335F * 1.0909091F;
         float var27 = var22;
         float var32 = var22;
         float var35 = var22;
         if (par1 != Blocks.grass) {
            var27 = var22 * par5;
            var32 = var22 * par6;
            var35 = var22 * par7;
         }

         var10.setBrightness(this.renderMaxZ < 1.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1));
         var10.setColorOpaque_F(var27, var32, var35);
         IIcon var38 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 3);
         if (var9) {
            if (var38 == TextureUtils.iconGrassSide || var38 == TextureUtils.iconMyceliumSide) {
               var38 = Config.getSideGrassTexture(this.blockAccess, par2, par3, par4, 3, var38);
               if (var38 == TextureUtils.iconGrassTop) {
                  var10.setColorOpaque_F(var27 * par5, var32 * par6, var35 * par7);
               }
            }

            if (var38 == TextureUtils.iconGrassSideSnowed) {
               var38 = Config.getSideSnowGrassTexture(this.blockAccess, par2, par3, par4, 3);
            }
         }

         this.renderFaceZPos(par1, (double)par2, (double)par3, (double)par4, var38);
         if (var8 && fancyGrass && var38 == TextureUtils.iconGrassSide && !this.hasOverrideBlockTexture()) {
            var10.setColorOpaque_F(var27 * par5, var32 * par6, var35 * par7);
            this.renderFaceZPos(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2 - 1, par3, par4, 4)) {
         if (var12 < 0) {
            var12 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         float var23 = 2.96875F * 0.20210527F;
         float var28 = var23;
         float var33 = var23;
         float var36 = var23;
         if (par1 != Blocks.grass) {
            var28 = var23 * par5;
            var33 = var23 * par6;
            var36 = var23 * par7;
         }

         var10.setBrightness(this.renderMinX > 0.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4));
         var10.setColorOpaque_F(var28, var33, var36);
         IIcon var39 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 4);
         if (var9) {
            if (var39 == TextureUtils.iconGrassSide || var39 == TextureUtils.iconMyceliumSide) {
               var39 = Config.getSideGrassTexture(this.blockAccess, par2, par3, par4, 4, var39);
               if (var39 == TextureUtils.iconGrassTop) {
                  var10.setColorOpaque_F(var28 * par5, var33 * par6, var36 * par7);
               }
            }

            if (var39 == TextureUtils.iconGrassSideSnowed) {
               var39 = Config.getSideSnowGrassTexture(this.blockAccess, par2, par3, par4, 4);
            }
         }

         this.renderFaceXNeg(par1, (double)par2, (double)par3, (double)par4, var39);
         if (var8 && fancyGrass && var39 == TextureUtils.iconGrassSide && !this.hasOverrideBlockTexture()) {
            var10.setColorOpaque_F(var28 * par5, var33 * par6, var36 * par7);
            this.renderFaceXNeg(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var11 = true;
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2 + 1, par3, par4, 5)) {
         if (var12 < 0) {
            var12 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
         }

         float var24 = 0.7418182F * 0.8088235F;
         float var29 = var24;
         float var34 = var24;
         float var37 = var24;
         if (par1 != Blocks.grass) {
            var29 = var24 * par5;
            var34 = var24 * par6;
            var37 = var24 * par7;
         }

         var10.setBrightness(this.renderMaxX < 1.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4));
         var10.setColorOpaque_F(var29, var34, var37);
         IIcon var40 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 5);
         if (var9) {
            if (var40 == TextureUtils.iconGrassSide || var40 == TextureUtils.iconMyceliumSide) {
               var40 = Config.getSideGrassTexture(this.blockAccess, par2, par3, par4, 5, var40);
               if (var40 == TextureUtils.iconGrassTop) {
                  var10.setColorOpaque_F(var29 * par5, var34 * par6, var37 * par7);
               }
            }

            if (var40 == TextureUtils.iconGrassSideSnowed) {
               var40 = Config.getSideSnowGrassTexture(this.blockAccess, par2, par3, par4, 5);
            }
         }

         this.renderFaceXPos(par1, (double)par2, (double)par3, (double)par4, var40);
         if (var8 && fancyGrass && var40 == TextureUtils.iconGrassSide && !this.hasOverrideBlockTexture()) {
            var10.setColorOpaque_F(var29 * par5, var34 * par6, var37 * par7);
            this.renderFaceXPos(par1, (double)par2, (double)par3, (double)par4, BlockGrass.getIconSideOverlay());
         }

         var11 = true;
      }

      return var11;
   }

   public boolean renderBlockCocoa(BlockCocoa par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      var5.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      int var7 = BlockDirectional.getDirection(var6);
      int var8 = BlockCocoa.func_149987_c(var6);
      IIcon var9 = par1.getCocoaIcon(var8);
      int var10 = 4 + var8 * 2;
      int var11 = 5 + var8 * 2;
      double var12 = (double)15 - (double)var10;
      double var14 = (double)15;
      double var16 = (double)4;
      double var18 = (double)4 + (double)var11;
      double var20 = (double)var9.getInterpolatedU(var12);
      double var22 = (double)var9.getInterpolatedU(var14);
      double var24 = (double)var9.getInterpolatedV(var16);
      double var26 = (double)var9.getInterpolatedV(var18);
      double var28 = 0.0;
      double var30 = 0.0;
      switch (var7) {
         case 0:
            var28 = (double)8 - (double)(var10 / 2);
            var30 = (double)15 - (double)var10;
            break;
         case 1:
            var28 = 1.0;
            var30 = (double)8 - (double)(var10 / 2);
            break;
         case 2:
            var28 = (double)8 - (double)(var10 / 2);
            var30 = 1.0;
            break;
         case 3:
            var28 = (double)15 - (double)var10;
            var30 = (double)8 - (double)(var10 / 2);
      }

      double var32 = (double)par2 + var28 / (double)16;
      double var34 = (double)par2 + (var28 + (double)var10) / (double)16;
      double var36 = (double)par3 + ((double)12 - (double)var11) / (double)16;
      double var38 = (double)par3 + 1.2916666F * 0.5806451791531095;
      double var40 = (double)par4 + var30 / (double)16;
      double var42 = (double)par4 + (var30 + (double)var10) / (double)16;
      var5.addVertexWithUV(var32, var36, var40, var20, var26);
      var5.addVertexWithUV(var32, var36, var42, var22, var26);
      var5.addVertexWithUV(var32, var38, var42, var22, var24);
      var5.addVertexWithUV(var32, var38, var40, var20, var24);
      var5.addVertexWithUV(var34, var36, var42, var20, var26);
      var5.addVertexWithUV(var34, var36, var40, var22, var26);
      var5.addVertexWithUV(var34, var38, var40, var22, var24);
      var5.addVertexWithUV(var34, var38, var42, var20, var24);
      var5.addVertexWithUV(var34, var36, var40, var20, var26);
      var5.addVertexWithUV(var32, var36, var40, var22, var26);
      var5.addVertexWithUV(var32, var38, var40, var22, var24);
      var5.addVertexWithUV(var34, var38, var40, var20, var24);
      var5.addVertexWithUV(var32, var36, var42, var20, var26);
      var5.addVertexWithUV(var34, var36, var42, var22, var26);
      var5.addVertexWithUV(var34, var38, var42, var22, var24);
      var5.addVertexWithUV(var32, var38, var42, var20, var24);
      int var44 = var10;
      if (var8 >= 2) {
         var44 = var10 - 1;
      }

      var20 = (double)var9.method_313();
      var22 = (double)var9.getInterpolatedU((double)var44);
      var24 = (double)var9.method_310();
      var26 = (double)var9.getInterpolatedV((double)var44);
      var5.addVertexWithUV(var32, var38, var42, var20, var26);
      var5.addVertexWithUV(var34, var38, var42, var22, var26);
      var5.addVertexWithUV(var34, var38, var40, var22, var24);
      var5.addVertexWithUV(var32, var38, var40, var20, var24);
      var5.addVertexWithUV(var32, var36, var40, var20, var24);
      var5.addVertexWithUV(var34, var36, var40, var22, var24);
      var5.addVertexWithUV(var34, var36, var42, var22, var26);
      var5.addVertexWithUV(var32, var36, var42, var20, var26);
      var20 = (double)var9.getInterpolatedU((double)12);
      var22 = (double)var9.method_311();
      var24 = (double)var9.method_310();
      var26 = (double)var9.getInterpolatedV((double)4);
      var28 = (double)8;
      var30 = 0.0;
      switch (var7) {
         case 0:
            var28 = (double)8;
            var30 = (double)12;
            double var63 = var20;
            var20 = var22;
            var22 = var63;
            break;
         case 1:
            var28 = 0.0;
            var30 = (double)8;
            break;
         case 2:
            var28 = (double)8;
            var30 = 0.0;
            break;
         case 3:
            var28 = (double)12;
            var30 = (double)8;
            double var45 = var20;
            var20 = var22;
            var22 = var45;
      }

      var32 = (double)par2 + var28 / (double)16;
      var34 = (double)par2 + (var28 + (double)4) / (double)16;
      var36 = (double)par3 + 4.1904764F * 0.17897726302920347;
      var38 = (double)par3 + 1.0;
      var40 = (double)par4 + var30 / (double)16;
      var42 = (double)par4 + (var30 + (double)4) / (double)16;
      if (var7 == 2 || var7 == 0) {
         var5.addVertexWithUV(var32, var36, var40, var22, var26);
         var5.addVertexWithUV(var32, var36, var42, var20, var26);
         var5.addVertexWithUV(var32, var38, var42, var20, var24);
         var5.addVertexWithUV(var32, var38, var40, var22, var24);
         var5.addVertexWithUV(var32, var36, var42, var20, var26);
         var5.addVertexWithUV(var32, var36, var40, var22, var26);
         var5.addVertexWithUV(var32, var38, var40, var22, var24);
         var5.addVertexWithUV(var32, var38, var42, var20, var24);
      } else if (var7 == 1 || var7 == 3) {
         var5.addVertexWithUV(var34, var36, var40, var20, var26);
         var5.addVertexWithUV(var32, var36, var40, var22, var26);
         var5.addVertexWithUV(var32, var38, var40, var22, var24);
         var5.addVertexWithUV(var34, var38, var40, var20, var24);
         var5.addVertexWithUV(var32, var36, var40, var22, var26);
         var5.addVertexWithUV(var34, var36, var40, var20, var26);
         var5.addVertexWithUV(var34, var38, var40, var20, var24);
         var5.addVertexWithUV(var32, var38, var40, var22, var24);
      }

      return true;
   }

   public boolean renderBlockBeacon(BlockBeacon par1, int par2, int par3, int par4) {
      float var5 = 0.734375F * 0.25531915F;
      this.setOverrideBlockTexture(this.getBlockIcon(Blocks.glass));
      this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      this.renderStandardBlock(par1, par2, par3, par4);
      this.renderAllFaces = true;
      this.setOverrideBlockTexture(this.getBlockIcon(Blocks.obsidian));
      this.setRenderBounds(
         0.3161764628282882 * 0.39534885F,
         0.00645833362204334 * 0.9677419F,
         0.67741936F * 0.18452380690512477,
         0.7656249657738969 * 1.1428572F,
         (double)var5,
         0.39969135684822416 * 2.1891892F
      );
      this.renderStandardBlock(par1, par2, par3, par4);
      IIcon var6 = this.getBlockIcon(Blocks.beacon);
      if (Config.method_414()) {
         var6 = ConnectedTextures.method_574(this.blockAccess, par1, par2, par3, par4, -1, var6);
      }

      this.setOverrideBlockTexture(var6);
      this.setRenderBounds(
         0.08398437082845117 * 2.2325583F,
         (double)var5,
         0.3256579018881613 * 0.57575756F,
         3.632353004854444 * 0.2236842F,
         0.5587349261167628 * 1.5660378F,
         1.1777778F * 0.6898584967726447
      );
      this.renderStandardBlock(par1, par2, par3, par4);
      this.renderAllFaces = false;
      this.clearOverrideBlockTexture();
      return true;
   }

   public boolean renderBlockCactus(Block par1, int par2, int par3, int par4) {
      int var5 = par1.colorMultiplier(this.blockAccess, par2, par3, par4);
      float var6 = (float)(var5 >> 16 & 0xFF) / (float)255;
      float var7 = (float)(var5 >> 8 & 0xFF) / (float)255;
      float var8 = (float)(var5 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var9 = (var6 * (float)30 + var7 * (float)59 + var8 * (float)11) / (float)100;
         float var10 = (var6 * (float)30 + var7 * (float)70) / (float)100;
         float var11 = (var6 * (float)30 + var8 * (float)70) / (float)100;
         var6 = var9;
         var7 = var10;
         var8 = var11;
      }

      return this.renderBlockCactusImpl(par1, par2, par3, par4, var6, var7, var8);
   }

   public boolean renderBlockCactusImpl(Block par1, int par2, int par3, int par4, float par5, float par6, float par7) {
      Tessellator var8 = Tessellator.instance;
      boolean var9 = false;
      float var10 = 1.25F * 0.4F;
      float var11 = 1.0F;
      float var12 = 1.7169812F * 0.46593407F;
      float var13 = 0.44927537F * 1.3354839F;
      float var14 = var10 * par5;
      float var15 = var11 * par5;
      float var16 = var12 * par5;
      float var17 = var13 * par5;
      float var18 = var10 * par6;
      float var19 = var11 * par6;
      float var20 = var12 * par6;
      float var21 = var13 * par6;
      float var22 = var10 * par7;
      float var23 = var11 * par7;
      float var24 = var12 * par7;
      float var25 = var13 * par7;
      float var26 = 0.12068966F * 0.51785713F;
      int var27 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3 - 1, par4, 0)) {
         var8.setBrightness(this.renderMinY > 0.0 ? var27 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4));
         var8.setColorOpaque_F(var14, var18, var22);
         this.renderFaceYNeg(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 0));
      }

      if (this.renderAllFaces || par1.shouldSideBeRendered(this.blockAccess, par2, par3 + 1, par4, 1)) {
         var8.setBrightness(this.renderMaxY < 1.0 ? var27 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4));
         var8.setColorOpaque_F(var15, var19, var23);
         this.renderFaceYPos(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 1));
      }

      var8.setBrightness(var27);
      var8.setColorOpaque_F(var16, var20, var24);
      var8.addTranslation(0.0F, 0.0F, var26);
      this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 2));
      var8.addTranslation(0.0F, 0.0F, -var26);
      var8.addTranslation(0.0F, 0.0F, -var26);
      this.renderFaceZPos(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 3));
      var8.addTranslation(0.0F, 0.0F, var26);
      var8.setColorOpaque_F(var17, var21, var25);
      var8.addTranslation(var26, 0.0F, 0.0F);
      this.renderFaceXNeg(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 4));
      var8.addTranslation(-var26, 0.0F, 0.0F);
      var8.addTranslation(-var26, 0.0F, 0.0F);
      this.renderFaceXPos(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 5));
      var8.addTranslation(var26, 0.0F, 0.0F);
      return true;
   }

   public boolean renderBlockFence(BlockFence par1, int par2, int par3, int par4) {
      boolean var5 = false;
      float var6 = 0.11597938F * 3.2333333F;
      float var7 = 0.625F * 1.0F;
      this.setRenderBounds((double)var6, 0.0, (double)var6, (double)var7, 1.0, (double)var7);
      this.renderStandardBlock(par1, par2, par3, par4);
      var5 = true;
      boolean var8 = false;
      boolean var9 = false;
      if (par1.canConnectFenceTo(this.blockAccess, par2 - 1, par3, par4) || par1.canConnectFenceTo(this.blockAccess, par2 + 1, par3, par4)) {
         var8 = true;
      }

      if (par1.canConnectFenceTo(this.blockAccess, par2, par3, par4 - 1) || par1.canConnectFenceTo(this.blockAccess, par2, par3, par4 + 1)) {
         var9 = true;
      }

      boolean var10 = par1.canConnectFenceTo(this.blockAccess, par2 - 1, par3, par4);
      boolean var11 = par1.canConnectFenceTo(this.blockAccess, par2 + 1, par3, par4);
      boolean var12 = par1.canConnectFenceTo(this.blockAccess, par2, par3, par4 - 1);
      boolean var13 = par1.canConnectFenceTo(this.blockAccess, par2, par3, par4 + 1);
      if (!var8 && !var9) {
         var8 = true;
      }

      var6 = 0.13815789F * 3.1666667F;
      var7 = 0.29605263F * 1.9F;
      float var14 = 8.875F * 0.08450704F;
      float var15 = 5.909091F * 0.15865384F;
      float var16 = var10 ? 0.0F : var6;
      float var17 = var11 ? 1.0F : var7;
      float var18 = var12 ? 0.0F : var6;
      float var19 = var13 ? 1.0F : var7;
      this.field_152631_f = true;
      if (var8) {
         this.setRenderBounds((double)var16, (double)var14, (double)var6, (double)var17, (double)var15, (double)var7);
         this.renderStandardBlock(par1, par2, par3, par4);
         var5 = true;
      }

      if (var9) {
         this.setRenderBounds((double)var6, (double)var14, (double)var18, (double)var7, (double)var15, (double)var19);
         this.renderStandardBlock(par1, par2, par3, par4);
         var5 = true;
      }

      var14 = 16.6F * 0.022590362F;
      var15 = 2.9117646F * 0.19318183F;
      if (var8) {
         this.setRenderBounds((double)var16, (double)var14, (double)var6, (double)var17, (double)var15, (double)var7);
         this.renderStandardBlock(par1, par2, par3, par4);
         var5 = true;
      }

      if (var9) {
         this.setRenderBounds((double)var6, (double)var14, (double)var18, (double)var7, (double)var15, (double)var19);
         this.renderStandardBlock(par1, par2, par3, par4);
         var5 = true;
      }

      this.field_152631_f = false;
      par1.setBlockBoundsBasedOnState(this.blockAccess, par2, par3, par4);
      if (Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
         this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
      }

      return var5;
   }

   public boolean renderBlockWall(BlockWall par1, int par2, int par3, int par4) {
      boolean var5 = par1.canConnectWallTo(this.blockAccess, par2 - 1, par3, par4);
      boolean var6 = par1.canConnectWallTo(this.blockAccess, par2 + 1, par3, par4);
      boolean var7 = par1.canConnectWallTo(this.blockAccess, par2, par3, par4 - 1);
      boolean var8 = par1.canConnectWallTo(this.blockAccess, par2, par3, par4 + 1);
      boolean var9 = var7 && var8 && !var5 && !var6;
      boolean var10 = !var7 && !var8 && var5 && var6;
      boolean var11 = this.blockAccess.isAirBlock(par2, par3 + 1, par4);
      if ((var9 || var10) && var11) {
         if (var9) {
            this.setRenderBounds(0.5473684F * 0.5709134759353863, 0.0, 0.0, 3.6666666666666665 * 0.1875, 0.3690476F * 2.2016129455568896, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
         } else {
            this.setRenderBounds(0.0, 0.0, 1.484375 * 0.21052631578947367, 1.0, 1.6296296F * 0.49857955085775585, 0.8108974582050921 * 0.84782606F);
            this.renderStandardBlock(par1, par2, par3, par4);
         }
      } else {
         this.setRenderBounds(
            0.458333319673936 * 0.54545456F, 0.0, 3.1F * 0.08064516377126521, 3.4500001130998172 * 0.2173913F, 1.0, 0.32258064F * 2.3250000692904016
         );
         this.renderStandardBlock(par1, par2, par3, par4);
         if (var5) {
            this.setRenderBounds(
               0.0, 0.0, 0.1969697F * 1.5865384142559322, 0.984375 * 0.25396825396825395, 0.3300781127036321 * 2.4615386F, 0.4054054F * 1.695833346810606
            );
            this.renderStandardBlock(par1, par2, par3, par4);
         }

         if (var6) {
            this.setRenderBounds(
               0.8651685F * 0.8668831443958537, 0.0, 4.3333335F * 0.07211538197020817, 1.0, 0.7291667F * 1.1142856839238389, 17.874999334104384 * 0.03846154F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
         }

         if (var7) {
            this.setRenderBounds(
               0.3412828963427931 * 0.91566265F, 0.0, 0.0, 0.7870065684545106 * 0.87356323F, 3.9375 * 0.20634920634920634, 0.2525510230194351 * 0.989899F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
         }

         if (var8) {
            this.setRenderBounds(2.4722223F * 0.12640448896410272, 0.0, 1.171875026193448 * 0.64F, 0.11 * 6.25, 0.5121951F * 1.5863095598291115, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
         }
      }

      par1.setBlockBoundsBasedOnState(this.blockAccess, par2, par3, par4);
      if (Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
         this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
      }

      return true;
   }

   public boolean renderBlockDragonEgg(BlockDragonEgg par1, int par2, int par3, int par4) {
      boolean var5 = false;
      int var6 = 0;

      for (int var7 = 0; var7 < 8; var7++) {
         int var8 = 0;
         int var9 = 1;
         if (var7 == 0) {
            var8 = 2;
         }

         if (var7 == 1) {
            var8 = 3;
         }

         if (var7 == 2) {
            var8 = 4;
         }

         if (var7 == 3) {
            var8 = 5;
            var9 = 2;
         }

         if (var7 == 4) {
            var8 = 6;
            var9 = 3;
         }

         if (var7 == 5) {
            var8 = 7;
            var9 = 5;
         }

         if (var7 == 6) {
            var8 = 6;
            var9 = 2;
         }

         if (var7 == 7) {
            var8 = 3;
         }

         float var10 = (float)var8 / (float)16;
         float var11 = 1.0F - (float)var6 / (float)16;
         float var12 = 1.0F - (float)(var6 + var9) / (float)16;
         var6 += var9;
         this.setRenderBounds(
            (double)(3.5384614F * 0.14130436F - var10),
            (double)var12,
            (double)(2.419355F * 0.20666666F - var10),
            (double)(0.43037975F * 1.1617647F + var10),
            (double)var11,
            (double)(0.6818182F * 0.73333335F + var10)
         );
         this.renderStandardBlock(par1, par2, par3, par4);
      }

      var5 = true;
      this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      return var5;
   }

   public boolean renderBlockFenceGate(BlockFenceGate par1, int par2, int par3, int par4) {
      boolean var5 = true;
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      boolean var7 = BlockFenceGate.isFenceGateOpen(var6);
      int var8 = BlockDirectional.getDirection(var6);
      float var9 = 0.4471154F * 0.83870965F;
      float var10 = 1.7407408F * 0.3231383F;
      float var11 = 1.7916667F * 0.41860464F;
      float var12 = 1.4210526F * 0.65972227F;
      float var13 = 2.4347825F * 0.12834822F;
      float var14 = 1.0F;
      if ((var8 == 2 || var8 == 0)
            && this.blockAccess.a_(par2 - 1, par3, par4) == Blocks.cobblestone_wall
            && this.blockAccess.a_(par2 + 1, par3, par4) == Blocks.cobblestone_wall
         || (var8 == 3 || var8 == 1)
            && this.blockAccess.a_(par2, par3, par4 - 1) == Blocks.cobblestone_wall
            && this.blockAccess.a_(par2, par3, par4 + 1) == Blocks.cobblestone_wall) {
         var9 -= 17.5F * 0.010714286F;
         var10 -= 0.8125F * 0.23076923F;
         var11 -= 0.47596154F * 0.3939394F;
         var12 -= 0.05745968F * 3.2631578F;
         var13 -= 0.01171875F * 16.0F;
         var14 -= 0.46875F * 0.4F;
      }

      this.renderAllFaces = true;
      if (var8 != 3 && var8 != 1) {
         float var22 = 0.0F;
         float var33 = 0.1978022F * 0.6319444F;
         float var45 = 0.043269232F * 10.111111F;
         float var56 = 0.2675305F * 2.102564F;
         this.setRenderBounds((double)var22, (double)var13, (double)var45, (double)var33, (double)var14, (double)var56);
         this.renderStandardBlock(par1, par2, par3, par4);
         var22 = 2.0723684F * 0.42222223F;
         var33 = 1.0F;
         this.setRenderBounds((double)var22, (double)var13, (double)var45, (double)var33, (double)var14, (double)var56);
         this.renderStandardBlock(par1, par2, par3, par4);
      } else {
         this.uvRotateTop = 1;
         float var15 = 0.9625F * 0.45454547F;
         float var16 = 0.030303031F * 18.5625F;
         float var17 = 0.0F;
         float var18 = 0.8181818F * 0.15277778F;
         this.setRenderBounds((double)var15, (double)var13, (double)var17, (double)var16, (double)var14, (double)var18);
         this.renderStandardBlock(par1, par2, par3, par4);
         var17 = 0.99013156F * 0.88372093F;
         var18 = 1.0F;
         this.setRenderBounds((double)var15, (double)var13, (double)var17, (double)var16, (double)var14, (double)var18);
         this.renderStandardBlock(par1, par2, par3, par4);
         this.uvRotateTop = 0;
      }

      if (var7) {
         if (var8 == 2 || var8 == 0) {
            this.uvRotateTop = 1;
         }

         if (var8 == 3) {
            float var24 = 0.0F;
            float var35 = 0.6081081F * 0.20555556F;
            float var46 = 6.25F * 0.14F;
            float var57 = 1.0F;
            float var19 = 0.06329114F * 8.8875F;
            float var20 = 0.6628289F * 1.2258065F;
            float var21 = 0.12408089F * 7.5555553F;
            this.setRenderBounds(
               0.5180723F * 1.5683138991402368, (double)var9, 0.0, 0.04761905F * 19.687499633291743, (double)var12, 0.27272728F * 0.458333319673936
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(2.6812499200925255 * 0.3030303F, (double)var9, 1.2181818F * 0.7182835641975369, 2.0 * 0.46875, (double)var12, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.030241934863635342 * 18.6F, (double)var9, 0.0, 1.031249969266356 * 0.7878788F, (double)var10, 0.32394367F * 0.3858695502176408
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(1.4375 * 0.391304347826087, (double)var9, 0.14583333333333334 * 6.0, 2.9285715F * 0.27743902116357966, (double)var10, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(4.866667F * 0.11558218876088315, (double)var11, 0.0, 2.742187479569111 * 0.2962963F, (double)var12, 0.125 * 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               1.553571490304813 * 0.36206895F, (double)var11, 3.7019231066262055 * 0.23636363F, 0.3704044026738377 * 2.1935484F, (double)var12, 1.0
            );
            this.renderStandardBlock(par1, par2, par3, par4);
         } else if (var8 == 1) {
            float var25 = 0.0F;
            float var36 = 2.1764705F * 0.057432435F;
            float var47 = 5.4444447F * 0.16071428F;
            float var58 = 1.0F;
            float var66 = 0.14112903F * 0.44285715F;
            float var69 = 0.28729838F * 0.6526316F;
            float var72 = 0.31578946F * 1.3854167F;
            this.setRenderBounds(
               0.50769234F * 0.12310605349072234, (double)var9, 0.0, 2.3023255F * 0.0814393972735688, (double)var12, 0.3620689714706186 * 0.3452381F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.024816177166663258 * 2.5185184F, (double)var9, 0.14705883F * 5.949999751746665, 0.9883721F * 0.18970588341716252, (double)var12, 1.0
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               1.171875026193448 * 0.16F, (double)var9, 0.0, 1.3880597F * 0.31518816436673347, (double)var10, 0.8507463F * 0.14692982363954035
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.96938777F * 0.19342104971904178, (double)var9, 9.52777768312781 * 0.091836736F, 0.3598790184190574 * 1.2156863F, (double)var10, 1.0
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.6850961711224636 * 0.2736842F, (double)var11, 0.0, 0.3815407045497855 * 1.1466666F, (double)var12, 4.0869565F * 0.030585106538128886
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.2056451668259258 * 0.9117647F, (double)var11, 1.909090867712479 * 0.45833334F, 0.15730338F * 2.781249872708167, (double)var12, 1.0
            );
            this.renderStandardBlock(par1, par2, par3, par4);
         } else if (var8 == 0) {
            float var26 = 0.0F;
            float var37 = 0.014344262F * 8.714286F;
            float var48 = 0.5277778F * 1.6578947F;
            float var59 = 1.0F;
            float var67 = 0.3125F * 1.8F;
            float var70 = 0.46774194F * 1.737069F;
            float var73 = 7.0312495F * 0.13333334F;
            this.setRenderBounds(0.0, (double)var9, 8.124999878928067 * 0.1F, 0.1208333381348188 * 1.0344827F, (double)var12, 0.5625000134110454 * 1.6666666F);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(0.9210526431366348 * 0.95F, (double)var9, 0.25 * 3.25, 1.0, (double)var12, 0.8254075808880159 * 1.1358025F);
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.0, (double)var9, 0.23719880335700266 * 2.3714285F, 0.16911764646587074 * 0.73913044F, (double)var10, 0.8029412125056193 * 1.0119047F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               14.349999657869347 * 0.06097561F, (double)var9, 2.357143F * 0.23863635673995864, 1.0, (double)var10, 6.093749682186188 * 0.13333334F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.0, (double)var11, 0.30617087914587093 * 1.8372093F, 2.6875000100117177 * 0.046511628F, (double)var12, 1.573138210091082 * 0.51648355F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(0.875 * 1.0, (double)var11, 0.02739726F * 20.531250152969733, 1.0, (double)var12, 5.0 * 0.1625);
            this.renderStandardBlock(par1, par2, par3, par4);
         } else if (var8 == 2) {
            float var27 = 0.0F;
            float var38 = 2.46875F * 0.050632913F;
            float var49 = 0.28125F * 3.1111112F;
            float var60 = 1.0F;
            float var68 = 0.07089552F * 0.8815789F;
            float var71 = 0.051282052F * 3.65625F;
            float var74 = 7.0F * 0.0625F;
            this.setRenderBounds(
               0.0, (double)var9, 1.2375000239722436 * 0.05050505F, 0.3764706F * 0.33203124350620794, (double)var12, 7.3333335F * 0.025568181264006413
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.47499999838215967 * 1.8421053F, (double)var9, 0.041666666666666664 * 1.5, 1.0, (double)var12, 0.6180555814792846 * 0.30337077F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.0, (double)var9, 0.39583334F * 0.4736841986384091, 1.9583333381969068 * 0.06382979F, (double)var10, 0.27840909694344557 * 1.5714285F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               4.59374991443474 * 0.1904762F, (double)var9, 2.0208333F * 0.09278350880351544, 1.0, (double)var10, 0.4748475513111299 * 0.92134833F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(
               0.0, (double)var11, 0.06104651230486617 * 3.0714285F, 2.6774194F * 0.04668674578097725, (double)var12, 0.6124999853968623 * 0.71428573F
            );
            this.renderStandardBlock(par1, par2, par3, par4);
            this.setRenderBounds(2.5 * 0.35, (double)var11, 0.35185185F * 0.5328947385138422, 1.0, (double)var12, 2.075F * 0.21084336864877337);
            this.renderStandardBlock(par1, par2, par3, par4);
         }
      } else if (var8 != 3 && var8 != 1) {
         float var29 = 16.2F * 0.023148147F;
         float var40 = 0.5487805F * 0.9111111F;
         float var54 = 0.17119566F * 2.5555556F;
         float var65 = 0.43945312F * 1.28F;
         this.setRenderBounds((double)var29, (double)var9, (double)var54, (double)var40, (double)var12, (double)var65);
         this.renderStandardBlock(par1, par2, par3, par4);
         var29 = 2.8076923F * 0.1780822F;
         var40 = 0.41330644F * 1.5121951F;
         this.setRenderBounds((double)var29, (double)var9, (double)var54, (double)var40, (double)var12, (double)var65);
         this.renderStandardBlock(par1, par2, par3, par4);
         var29 = 0.8238636F * 0.7586207F;
         var40 = 4.0526314F * 0.21590911F;
         this.setRenderBounds((double)var29, (double)var9, (double)var54, (double)var40, (double)var10, (double)var65);
         this.renderStandardBlock(par1, par2, par3, par4);
         this.setRenderBounds((double)var29, (double)var11, (double)var54, (double)var40, (double)var12, (double)var65);
         this.renderStandardBlock(par1, par2, par3, par4);
         var29 = 0.11363636F * 1.1F;
         var40 = 0.16810346F * 2.2307692F;
         this.setRenderBounds((double)var29, (double)var9, (double)var54, (double)var40, (double)var10, (double)var65);
         this.renderStandardBlock(par1, par2, par3, par4);
         this.setRenderBounds((double)var29, (double)var11, (double)var54, (double)var40, (double)var12, (double)var65);
         this.renderStandardBlock(par1, par2, par3, par4);
      } else {
         this.uvRotateTop = 1;
         float var28 = 0.24374999F * 1.7948718F;
         float var39 = 2.8125F * 0.2F;
         float var50 = 0.36574075F * 1.0253165F;
         float var61 = 0.52000004F * 0.96153843F;
         this.setRenderBounds((double)var28, (double)var9, (double)var50, (double)var39, (double)var12, (double)var61);
         this.renderStandardBlock(par1, par2, par3, par4);
         var50 = 0.21428572F * 2.3333333F;
         var61 = 2.25F * 0.2777778F;
         this.setRenderBounds((double)var28, (double)var9, (double)var50, (double)var39, (double)var12, (double)var61);
         this.renderStandardBlock(par1, par2, par3, par4);
         var50 = 4.409091F * 0.14175257F;
         var61 = 1.5087719F * 0.57994187F;
         this.setRenderBounds((double)var28, (double)var9, (double)var50, (double)var39, (double)var10, (double)var61);
         this.renderStandardBlock(par1, par2, par3, par4);
         this.setRenderBounds((double)var28, (double)var11, (double)var50, (double)var39, (double)var12, (double)var61);
         this.renderStandardBlock(par1, par2, par3, par4);
         var50 = 0.60493827F * 0.20663266F;
         var61 = 0.056451615F * 6.642857F;
         this.setRenderBounds((double)var28, (double)var9, (double)var50, (double)var39, (double)var10, (double)var61);
         this.renderStandardBlock(par1, par2, par3, par4);
         this.setRenderBounds((double)var28, (double)var11, (double)var50, (double)var39, (double)var12, (double)var61);
         this.renderStandardBlock(par1, par2, par3, par4);
      }

      if (Config.method_371() && this.hasSnowNeighbours(par2, par3, par4)) {
         this.renderSnow(par2, par3, par4, Blocks.snow_layer.getBlockBoundsMaxX());
      }

      this.renderAllFaces = false;
      this.uvRotateTop = 0;
      this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      return var5;
   }

   public boolean renderBlockHopper(BlockHopper par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      var5.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
      int var6 = par1.colorMultiplier(this.blockAccess, par2, par3, par4);
      float var7 = (float)(var6 >> 16 & 0xFF) / (float)255;
      float var8 = (float)(var6 >> 8 & 0xFF) / (float)255;
      float var9 = (float)(var6 & 0xFF) / (float)255;
      if (EntityRenderer.anaglyphEnable) {
         float var10 = (var7 * (float)30 + var8 * (float)59 + var9 * (float)11) / (float)100;
         float var11 = (var7 * (float)30 + var8 * (float)70) / (float)100;
         float var12 = (var7 * (float)30 + var9 * (float)70) / (float)100;
         var7 = var10;
         var8 = var11;
         var9 = var12;
      }

      var5.setColorOpaque_F(var7, var8, var9);
      return this.renderBlockHopperMetadata(par1, par2, par3, par4, this.blockAccess.getBlockMetadata(par2, par3, par4), false);
   }

   public boolean renderBlockHopperMetadata(BlockHopper par1, int par2, int par3, int par4, int par5, boolean par6) {
      Tessellator var7 = Tessellator.instance;
      int var8 = BlockHopper.getDirectionFromMetadata(par5);
      double var9 = 0.4166666666666667 * 1.5;
      this.setRenderBounds(0.0, var9, 0.0, 1.0, 1.0, 1.0);
      if (par6) {
         var7.startDrawingQuads();
         var7.setNormal(0.0F, (float)-1, 0.0F);
         this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 0, par5));
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, 1.0F, 0.0F);
         this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 1, par5));
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, 0.0F, (float)-1);
         this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 2, par5));
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, 0.0F, 1.0F);
         this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 3, par5));
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal((float)-1, 0.0F, 0.0F);
         this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 4, par5));
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(1.0F, 0.0F, 0.0F);
         this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 5, par5));
         var7.draw();
      } else {
         this.renderStandardBlock(par1, par2, par3, par4);
      }

      if (!par6) {
         var7.setBrightness(par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4));
         int var12 = par1.colorMultiplier(this.blockAccess, par2, par3, par4);
         float var13 = (float)(var12 >> 16 & 0xFF) / (float)255;
         float var11 = (float)(var12 >> 8 & 0xFF) / (float)255;
         float var14 = (float)(var12 & 0xFF) / (float)255;
         if (EntityRenderer.anaglyphEnable) {
            float var15 = (var13 * (float)30 + var11 * (float)59 + var14 * (float)11) / (float)100;
            float var16 = (var13 * (float)30 + var11 * (float)70) / (float)100;
            float var17 = (var13 * (float)30 + var14 * (float)70) / (float)100;
            var13 = var15;
            var11 = var16;
            var14 = var17;
         }

         var7.setColorOpaque_F(var13, var11, var14);
      }

      IIcon var23 = BlockHopper.getHopperIcon("hopper_outside");
      IIcon var24 = BlockHopper.getHopperIcon("hopper_inside");
      float var22 = 0.10129311F * 1.2340425F;
      if (par6) {
         var7.startDrawingQuads();
         var7.setNormal(1.0F, 0.0F, 0.0F);
         this.renderFaceXPos(par1, (double)((float)-1 + var22), 0.0, 0.0, var23);
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal((float)-1, 0.0F, 0.0F);
         this.renderFaceXNeg(par1, (double)(1.0F - var22), 0.0, 0.0, var23);
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, 0.0F, 1.0F);
         this.renderFaceZPos(par1, 0.0, 0.0, (double)((float)-1 + var22), var23);
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, 0.0F, (float)-1);
         this.renderFaceZNeg(par1, 0.0, 0.0, (double)(1.0F - var22), var23);
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, 1.0F, 0.0F);
         this.renderFaceYPos(par1, 0.0, (double)-1 + var9, 0.0, var24);
         var7.draw();
      } else {
         this.renderFaceXPos(par1, (double)((float)par2 - 1.0F + var22), (double)par3, (double)par4, var23);
         this.renderFaceXNeg(par1, (double)((float)par2 + 1.0F - var22), (double)par3, (double)par4, var23);
         this.renderFaceZPos(par1, (double)par2, (double)par3, (double)((float)par4 - 1.0F + var22), var23);
         this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)((float)par4 + 1.0F - var22), var23);
         this.renderFaceYPos(par1, (double)par2, (double)((float)par3 - 1.0F) + var9, (double)par4, var24);
      }

      this.setOverrideBlockTexture(var23);
      double var25 = 0.34615386F * 0.7222222030898676;
      double var26 = 0.19411765250367705 * 1.2878788F;
      this.setRenderBounds(var25, var26, var25, 1.0 - var25, var9 - 1.2727273F * 0.001571428598189841, 1.0 - var25);
      if (par6) {
         var7.startDrawingQuads();
         var7.setNormal(1.0F, 0.0F, 0.0F);
         this.renderFaceXPos(par1, 0.0, 0.0, 0.0, var23);
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal((float)-1, 0.0F, 0.0F);
         this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, var23);
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, 0.0F, 1.0F);
         this.renderFaceZPos(par1, 0.0, 0.0, 0.0, var23);
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, 0.0F, (float)-1);
         this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, var23);
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, 1.0F, 0.0F);
         this.renderFaceYPos(par1, 0.0, 0.0, 0.0, var23);
         var7.draw();
         var7.startDrawingQuads();
         var7.setNormal(0.0F, (float)-1, 0.0F);
         this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, var23);
         var7.draw();
      } else {
         this.renderStandardBlock(par1, par2, par3, par4);
      }

      if (!par6) {
         double var18 = 0.0515624984633178 * 7.2727275F;
         double var20 = 1.3999999666213998 * 0.17857143F;
         this.setOverrideBlockTexture(var23);
         if (var8 == 0) {
            this.setRenderBounds(var18, 0.0, var18, 1.0 - var18, 0.17279412400841118 * 1.4468085F, 1.0 - var18);
            this.renderStandardBlock(par1, par2, par3, par4);
         }

         if (var8 == 2) {
            this.setRenderBounds(var18, var26, 0.0, 1.0 - var18, var26 + var20, var25);
            this.renderStandardBlock(par1, par2, par3, par4);
         }

         if (var8 == 3) {
            this.setRenderBounds(var18, var26, 1.0 - var25, 1.0 - var18, var26 + var20, 1.0);
            this.renderStandardBlock(par1, par2, par3, par4);
         }

         if (var8 == 4) {
            this.setRenderBounds(0.0, var26, var18, var25, var26 + var20, 1.0 - var18);
            this.renderStandardBlock(par1, par2, par3, par4);
         }

         if (var8 == 5) {
            this.setRenderBounds(1.0 - var25, var26, var18, 1.0, var26 + var20, 1.0 - var18);
            this.renderStandardBlock(par1, par2, par3, par4);
         }
      }

      this.clearOverrideBlockTexture();
      return true;
   }

   public boolean renderBlockStairs(BlockStairs par1, int par2, int par3, int par4) {
      par1.setBaseBounds(this.blockAccess, par2, par3, par4);
      this.setRenderBoundsFromBlock(par1);
      this.renderStandardBlock(par1, par2, par3, par4);
      this.field_152631_f = true;
      boolean var5 = par1.func_150145_f(this.blockAccess, par2, par3, par4);
      this.setRenderBoundsFromBlock(par1);
      this.renderStandardBlock(par1, par2, par3, par4);
      if (var5 && par1.func_150144_g(this.blockAccess, par2, par3, par4)) {
         this.setRenderBoundsFromBlock(par1);
         this.renderStandardBlock(par1, par2, par3, par4);
      }

      this.field_152631_f = false;
      return true;
   }

   public boolean renderBlockDoor(Block par1, int par2, int par3, int par4) {
      Tessellator var5 = Tessellator.instance;
      int var6 = this.blockAccess.getBlockMetadata(par2, par3, par4);
      if ((var6 & 8) != 0) {
         if (this.blockAccess.a_(par2, par3 - 1, par4) != par1) {
            return false;
         }
      } else if (this.blockAccess.a_(par2, par3 + 1, par4) != par1) {
         return false;
      }

      boolean var7 = false;
      float var8 = 0.88F * 0.5681818F;
      float var9 = 1.0F;
      float var10 = 0.30208334F * 2.6482759F;
      float var11 = 0.8F * 0.75F;
      int var12 = par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4);
      var5.setBrightness(this.renderMinY > 0.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 - 1, par4));
      var5.setColorOpaque_F(var8, var8, var8);
      this.renderFaceYNeg(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 0));
      var7 = true;
      var5.setBrightness(this.renderMaxY < 1.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3 + 1, par4));
      var5.setColorOpaque_F(var9, var9, var9);
      this.renderFaceYPos(par1, (double)par2, (double)par3, (double)par4, this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 1));
      var7 = true;
      var5.setBrightness(this.renderMinZ > 0.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 - 1));
      var5.setColorOpaque_F(var10, var10, var10);
      IIcon var13 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 2);
      this.renderFaceZNeg(par1, (double)par2, (double)par3, (double)par4, var13);
      var7 = true;
      this.flipTexture = false;
      var5.setBrightness(this.renderMaxZ < 1.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2, par3, par4 + 1));
      var5.setColorOpaque_F(var10, var10, var10);
      var13 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 3);
      this.renderFaceZPos(par1, (double)par2, (double)par3, (double)par4, var13);
      var7 = true;
      this.flipTexture = false;
      var5.setBrightness(this.renderMinX > 0.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2 - 1, par3, par4));
      var5.setColorOpaque_F(var11, var11, var11);
      var13 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 4);
      this.renderFaceXNeg(par1, (double)par2, (double)par3, (double)par4, var13);
      var7 = true;
      this.flipTexture = false;
      var5.setBrightness(this.renderMaxX < 1.0 ? var12 : par1.getMixedBrightnessForBlock(this.blockAccess, par2 + 1, par3, par4));
      var5.setColorOpaque_F(var11, var11, var11);
      var13 = this.getBlockIcon(par1, this.blockAccess, par2, par3, par4, 5);
      this.renderFaceXPos(par1, (double)par2, (double)par3, (double)par4, var13);
      var7 = true;
      this.flipTexture = false;
      return var7;
   }

   public void renderFaceYNeg(Block var1, double var2, double var4, double var6, IIcon var8) {
      Tessellator var9 = Tessellator.instance;
      if (this.hasOverrideBlockTexture()) {
         var8 = this.overrideBlockTexture;
      }

      if (Config.method_414() && this.overrideBlockTexture == null) {
         var8 = ConnectedTextures.method_574(this.blockAccess, var1, (int)var2, (int)var4, (int)var6, 0, var8);
      }

      boolean var10 = false;
      if (Config.method_377() && this.overrideBlockTexture == null && this.uvRotateBottom == 0) {
         NaturalProperties var11 = NaturalTextures.getNaturalProperties(var8);
         if (var11 != null) {
            int var12 = Config.getRandom((int)var2, (int)var4, (int)var6, 0);
            if (var11.rotation > 1) {
               this.uvRotateBottom = var12 & 3;
            }

            if (var11.rotation == 2) {
               this.uvRotateBottom = this.uvRotateBottom / 2 * 3;
            }

            if (var11.flip) {
               this.flipTexture = (var12 & 4) != 0;
            }

            var10 = true;
         }
      }

      double var37 = (double)var8.getInterpolatedU(this.renderMinX * (double)16);
      double var13 = (double)var8.getInterpolatedU(this.renderMaxX * (double)16);
      double var15 = (double)var8.getInterpolatedV(this.renderMinZ * (double)16);
      double var17 = (double)var8.getInterpolatedV(this.renderMaxZ * (double)16);
      if (this.renderMinX < 0.0 || this.renderMaxX > 1.0) {
         var37 = (double)var8.method_313();
         var13 = (double)var8.method_311();
      }

      if (this.renderMinZ < 0.0 || this.renderMaxZ > 1.0) {
         var15 = (double)var8.method_310();
         var17 = (double)var8.method_312();
      }

      if (this.flipTexture) {
         double var19 = var37;
         var37 = var13;
         var13 = var19;
      }

      double var42 = var13;
      double var21 = var37;
      double var23 = var15;
      double var25 = var17;
      if (this.uvRotateBottom == 2) {
         var37 = (double)var8.getInterpolatedU(this.renderMinZ * (double)16);
         var15 = (double)var8.getInterpolatedV((double)16 - this.renderMaxX * (double)16);
         var13 = (double)var8.getInterpolatedU(this.renderMaxZ * (double)16);
         var17 = (double)var8.getInterpolatedV((double)16 - this.renderMinX * (double)16);
         if (this.flipTexture) {
            double var27 = var37;
            var37 = var13;
            var13 = var27;
         }

         var23 = var15;
         var25 = var17;
         var42 = var37;
         var21 = var13;
         var15 = var17;
         var17 = var15;
      } else if (this.uvRotateBottom == 1) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMaxZ * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMinX * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMinZ * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMaxX * (double)16);
         if (this.flipTexture) {
            double var43 = var37;
            var37 = var13;
            var13 = var43;
         }

         var42 = var13;
         var21 = var37;
         var37 = var13;
         var13 = var37;
         var23 = var17;
         var25 = var15;
      } else if (this.uvRotateBottom == 3) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMinX * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMaxX * (double)16);
         var15 = (double)var8.getInterpolatedV((double)16 - this.renderMinZ * (double)16);
         var17 = (double)var8.getInterpolatedV((double)16 - this.renderMaxZ * (double)16);
         if (this.flipTexture) {
            double var44 = var37;
            var37 = var13;
            var13 = var44;
         }

         var42 = var13;
         var21 = var37;
         var23 = var15;
         var25 = var17;
      }

      if (var10) {
         this.uvRotateBottom = 0;
         this.flipTexture = false;
      }

      double var45 = var2 + this.renderMinX;
      double var29 = var2 + this.renderMaxX;
      double var31 = var4 + this.renderMinY;
      double var33 = var6 + this.renderMinZ;
      double var35 = var6 + this.renderMaxZ;
      if (this.renderFromInside) {
         var45 = var2 + this.renderMaxX;
         var29 = var2 + this.renderMinX;
      }

      if (this.enableAO) {
         var9.setColorOpaque_F(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft);
         var9.setBrightness(this.brightnessTopLeft);
         var9.addVertexWithUV(var45, var31, var35, var21, var25);
         var9.setColorOpaque_F(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft);
         var9.setBrightness(this.brightnessBottomLeft);
         var9.addVertexWithUV(var45, var31, var33, var37, var15);
         var9.setColorOpaque_F(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight);
         var9.setBrightness(this.brightnessBottomRight);
         var9.addVertexWithUV(var29, var31, var33, var42, var23);
         var9.setColorOpaque_F(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight);
         var9.setBrightness(this.brightnessTopRight);
         var9.addVertexWithUV(var29, var31, var35, var13, var17);
      } else {
         var9.addVertexWithUV(var45, var31, var35, var21, var25);
         var9.addVertexWithUV(var45, var31, var33, var37, var15);
         var9.addVertexWithUV(var29, var31, var33, var42, var23);
         var9.addVertexWithUV(var29, var31, var35, var13, var17);
      }
   }

   public void renderFaceYPos(Block var1, double var2, double var4, double var6, IIcon var8) {
      Tessellator var9 = Tessellator.instance;
      if (this.hasOverrideBlockTexture()) {
         var8 = this.overrideBlockTexture;
      }

      if (Config.method_414() && this.overrideBlockTexture == null) {
         var8 = ConnectedTextures.method_574(this.blockAccess, var1, (int)var2, (int)var4, (int)var6, 1, var8);
      }

      boolean var10 = false;
      if (Config.method_377() && this.overrideBlockTexture == null && this.uvRotateTop == 0) {
         NaturalProperties var11 = NaturalTextures.getNaturalProperties(var8);
         if (var11 != null) {
            int var12 = Config.getRandom((int)var2, (int)var4, (int)var6, 1);
            if (var11.rotation > 1) {
               this.uvRotateTop = var12 & 3;
            }

            if (var11.rotation == 2) {
               this.uvRotateTop = this.uvRotateTop / 2 * 3;
            }

            if (var11.flip) {
               this.flipTexture = (var12 & 4) != 0;
            }

            var10 = true;
         }
      }

      double var37 = (double)var8.getInterpolatedU(this.renderMinX * (double)16);
      double var13 = (double)var8.getInterpolatedU(this.renderMaxX * (double)16);
      double var15 = (double)var8.getInterpolatedV(this.renderMinZ * (double)16);
      double var17 = (double)var8.getInterpolatedV(this.renderMaxZ * (double)16);
      if (this.flipTexture) {
         double var19 = var37;
         var37 = var13;
         var13 = var19;
      }

      if (this.renderMinX < 0.0 || this.renderMaxX > 1.0) {
         var37 = (double)var8.method_313();
         var13 = (double)var8.method_311();
      }

      if (this.renderMinZ < 0.0 || this.renderMaxZ > 1.0) {
         var15 = (double)var8.method_310();
         var17 = (double)var8.method_312();
      }

      double var42 = var13;
      double var21 = var37;
      double var23 = var15;
      double var25 = var17;
      if (this.uvRotateTop == 1) {
         var37 = (double)var8.getInterpolatedU(this.renderMinZ * (double)16);
         var15 = (double)var8.getInterpolatedV((double)16 - this.renderMaxX * (double)16);
         var13 = (double)var8.getInterpolatedU(this.renderMaxZ * (double)16);
         var17 = (double)var8.getInterpolatedV((double)16 - this.renderMinX * (double)16);
         if (this.flipTexture) {
            double var27 = var37;
            var37 = var13;
            var13 = var27;
         }

         var23 = var15;
         var25 = var17;
         var42 = var37;
         var21 = var13;
         var15 = var17;
         var17 = var15;
      } else if (this.uvRotateTop == 2) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMaxZ * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMinX * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMinZ * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMaxX * (double)16);
         if (this.flipTexture) {
            double var43 = var37;
            var37 = var13;
            var13 = var43;
         }

         var42 = var13;
         var21 = var37;
         var37 = var13;
         var13 = var37;
         var23 = var17;
         var25 = var15;
      } else if (this.uvRotateTop == 3) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMinX * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMaxX * (double)16);
         var15 = (double)var8.getInterpolatedV((double)16 - this.renderMinZ * (double)16);
         var17 = (double)var8.getInterpolatedV((double)16 - this.renderMaxZ * (double)16);
         if (this.flipTexture) {
            double var44 = var37;
            var37 = var13;
            var13 = var44;
         }

         var42 = var13;
         var21 = var37;
         var23 = var15;
         var25 = var17;
      }

      if (var10) {
         this.uvRotateTop = 0;
         this.flipTexture = false;
      }

      double var45 = var2 + this.renderMinX;
      double var29 = var2 + this.renderMaxX;
      double var31 = var4 + this.renderMaxY;
      double var33 = var6 + this.renderMinZ;
      double var35 = var6 + this.renderMaxZ;
      if (this.renderFromInside) {
         var45 = var2 + this.renderMaxX;
         var29 = var2 + this.renderMinX;
      }

      if (this.enableAO) {
         var9.setColorOpaque_F(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft);
         var9.setBrightness(this.brightnessTopLeft);
         var9.addVertexWithUV(var29, var31, var35, var13, var17);
         var9.setColorOpaque_F(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft);
         var9.setBrightness(this.brightnessBottomLeft);
         var9.addVertexWithUV(var29, var31, var33, var42, var23);
         var9.setColorOpaque_F(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight);
         var9.setBrightness(this.brightnessBottomRight);
         var9.addVertexWithUV(var45, var31, var33, var37, var15);
         var9.setColorOpaque_F(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight);
         var9.setBrightness(this.brightnessTopRight);
         var9.addVertexWithUV(var45, var31, var35, var21, var25);
      } else {
         var9.addVertexWithUV(var29, var31, var35, var13, var17);
         var9.addVertexWithUV(var29, var31, var33, var42, var23);
         var9.addVertexWithUV(var45, var31, var33, var37, var15);
         var9.addVertexWithUV(var45, var31, var35, var21, var25);
      }
   }

   public void renderFaceZNeg(Block var1, double var2, double var4, double var6, IIcon var8) {
      Tessellator var9 = Tessellator.instance;
      if (this.hasOverrideBlockTexture()) {
         var8 = this.overrideBlockTexture;
      }

      if (Config.method_414() && this.overrideBlockTexture == null) {
         var8 = ConnectedTextures.method_574(this.blockAccess, var1, (int)var2, (int)var4, (int)var6, 2, var8);
      }

      boolean var10 = false;
      if (Config.method_377() && this.overrideBlockTexture == null && this.uvRotateEast == 0) {
         NaturalProperties var11 = NaturalTextures.getNaturalProperties(var8);
         if (var11 != null) {
            int var12 = Config.getRandom((int)var2, (int)var4, (int)var6, 2);
            if (var11.rotation > 1) {
               this.uvRotateEast = var12 & 3;
            }

            if (var11.rotation == 2) {
               this.uvRotateEast = this.uvRotateEast / 2 * 3;
            }

            if (var11.flip) {
               this.flipTexture = (var12 & 4) != 0;
            }

            var10 = true;
         }
      }

      double var37 = (double)var8.getInterpolatedU(this.renderMinX * (double)16);
      double var13 = (double)var8.getInterpolatedU(this.renderMaxX * (double)16);
      if (this.field_152631_f) {
         var13 = (double)var8.getInterpolatedU((1.0 - this.renderMinX) * (double)16);
         var37 = (double)var8.getInterpolatedU((1.0 - this.renderMaxX) * (double)16);
      }

      double var15 = (double)var8.getInterpolatedV((double)16 - this.renderMaxY * (double)16);
      double var17 = (double)var8.getInterpolatedV((double)16 - this.renderMinY * (double)16);
      if (this.flipTexture) {
         double var19 = var37;
         var37 = var13;
         var13 = var19;
      }

      if (this.renderMinX < 0.0 || this.renderMaxX > 1.0) {
         var37 = (double)var8.method_313();
         var13 = (double)var8.method_311();
      }

      if (this.renderMinY < 0.0 || this.renderMaxY > 1.0) {
         var15 = (double)var8.method_310();
         var17 = (double)var8.method_312();
      }

      double var42 = var13;
      double var21 = var37;
      double var23 = var15;
      double var25 = var17;
      if (this.uvRotateEast == 2) {
         var37 = (double)var8.getInterpolatedU(this.renderMinY * (double)16);
         var13 = (double)var8.getInterpolatedU(this.renderMaxY * (double)16);
         var15 = (double)var8.getInterpolatedV((double)16 - this.renderMinX * (double)16);
         var17 = (double)var8.getInterpolatedV((double)16 - this.renderMaxX * (double)16);
         if (this.flipTexture) {
            double var27 = var37;
            var37 = var13;
            var13 = var27;
         }

         var23 = var15;
         var25 = var17;
         var42 = var37;
         var21 = var13;
         var15 = var17;
         var17 = var15;
      } else if (this.uvRotateEast == 1) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMaxY * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMinY * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMaxX * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMinX * (double)16);
         if (this.flipTexture) {
            double var43 = var37;
            var37 = var13;
            var13 = var43;
         }

         var42 = var13;
         var21 = var37;
         var37 = var13;
         var13 = var37;
         var23 = var17;
         var25 = var15;
      } else if (this.uvRotateEast == 3) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMinX * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMaxX * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMaxY * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMinY * (double)16);
         if (this.flipTexture) {
            double var44 = var37;
            var37 = var13;
            var13 = var44;
         }

         var42 = var13;
         var21 = var37;
         var23 = var15;
         var25 = var17;
      }

      if (var10) {
         this.uvRotateEast = 0;
         this.flipTexture = false;
      }

      double var45 = var2 + this.renderMinX;
      double var29 = var2 + this.renderMaxX;
      double var31 = var4 + this.renderMinY;
      double var33 = var4 + this.renderMaxY;
      double var35 = var6 + this.renderMinZ;
      if (this.renderFromInside) {
         var45 = var2 + this.renderMaxX;
         var29 = var2 + this.renderMinX;
      }

      if (this.enableAO) {
         var9.setColorOpaque_F(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft);
         var9.setBrightness(this.brightnessTopLeft);
         var9.addVertexWithUV(var45, var33, var35, var42, var23);
         var9.setColorOpaque_F(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft);
         var9.setBrightness(this.brightnessBottomLeft);
         var9.addVertexWithUV(var29, var33, var35, var37, var15);
         var9.setColorOpaque_F(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight);
         var9.setBrightness(this.brightnessBottomRight);
         var9.addVertexWithUV(var29, var31, var35, var21, var25);
         var9.setColorOpaque_F(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight);
         var9.setBrightness(this.brightnessTopRight);
         var9.addVertexWithUV(var45, var31, var35, var13, var17);
      } else {
         var9.addVertexWithUV(var45, var33, var35, var42, var23);
         var9.addVertexWithUV(var29, var33, var35, var37, var15);
         var9.addVertexWithUV(var29, var31, var35, var21, var25);
         var9.addVertexWithUV(var45, var31, var35, var13, var17);
      }
   }

   public void renderFaceZPos(Block var1, double var2, double var4, double var6, IIcon var8) {
      Tessellator var9 = Tessellator.instance;
      if (this.hasOverrideBlockTexture()) {
         var8 = this.overrideBlockTexture;
      }

      if (Config.method_414() && this.overrideBlockTexture == null) {
         var8 = ConnectedTextures.method_574(this.blockAccess, var1, (int)var2, (int)var4, (int)var6, 3, var8);
      }

      boolean var10 = false;
      if (Config.method_377() && this.overrideBlockTexture == null && this.uvRotateWest == 0) {
         NaturalProperties var11 = NaturalTextures.getNaturalProperties(var8);
         if (var11 != null) {
            int var12 = Config.getRandom((int)var2, (int)var4, (int)var6, 3);
            if (var11.rotation > 1) {
               this.uvRotateWest = var12 & 3;
            }

            if (var11.rotation == 2) {
               this.uvRotateWest = this.uvRotateWest / 2 * 3;
            }

            if (var11.flip) {
               this.flipTexture = (var12 & 4) != 0;
            }

            var10 = true;
         }
      }

      double var37 = (double)var8.getInterpolatedU(this.renderMinX * (double)16);
      double var13 = (double)var8.getInterpolatedU(this.renderMaxX * (double)16);
      double var15 = (double)var8.getInterpolatedV((double)16 - this.renderMaxY * (double)16);
      double var17 = (double)var8.getInterpolatedV((double)16 - this.renderMinY * (double)16);
      if (this.flipTexture) {
         double var19 = var37;
         var37 = var13;
         var13 = var19;
      }

      if (this.renderMinX < 0.0 || this.renderMaxX > 1.0) {
         var37 = (double)var8.method_313();
         var13 = (double)var8.method_311();
      }

      if (this.renderMinY < 0.0 || this.renderMaxY > 1.0) {
         var15 = (double)var8.method_310();
         var17 = (double)var8.method_312();
      }

      double var42 = var13;
      double var21 = var37;
      double var23 = var15;
      double var25 = var17;
      if (this.uvRotateWest == 1) {
         var37 = (double)var8.getInterpolatedU(this.renderMinY * (double)16);
         var17 = (double)var8.getInterpolatedV((double)16 - this.renderMinX * (double)16);
         var13 = (double)var8.getInterpolatedU(this.renderMaxY * (double)16);
         var15 = (double)var8.getInterpolatedV((double)16 - this.renderMaxX * (double)16);
         if (this.flipTexture) {
            double var27 = var37;
            var37 = var13;
            var13 = var27;
         }

         var23 = var15;
         var25 = var17;
         var42 = var37;
         var21 = var13;
         var15 = var17;
         var17 = var15;
      } else if (this.uvRotateWest == 2) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMaxY * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMinX * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMinY * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMaxX * (double)16);
         if (this.flipTexture) {
            double var43 = var37;
            var37 = var13;
            var13 = var43;
         }

         var42 = var13;
         var21 = var37;
         var37 = var13;
         var13 = var37;
         var23 = var17;
         var25 = var15;
      } else if (this.uvRotateWest == 3) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMinX * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMaxX * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMaxY * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMinY * (double)16);
         if (this.flipTexture) {
            double var44 = var37;
            var37 = var13;
            var13 = var44;
         }

         var42 = var13;
         var21 = var37;
         var23 = var15;
         var25 = var17;
      }

      if (var10) {
         this.uvRotateWest = 0;
         this.flipTexture = false;
      }

      double var45 = var2 + this.renderMinX;
      double var29 = var2 + this.renderMaxX;
      double var31 = var4 + this.renderMinY;
      double var33 = var4 + this.renderMaxY;
      double var35 = var6 + this.renderMaxZ;
      if (this.renderFromInside) {
         var45 = var2 + this.renderMaxX;
         var29 = var2 + this.renderMinX;
      }

      if (this.enableAO) {
         var9.setColorOpaque_F(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft);
         var9.setBrightness(this.brightnessTopLeft);
         var9.addVertexWithUV(var45, var33, var35, var37, var15);
         var9.setColorOpaque_F(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft);
         var9.setBrightness(this.brightnessBottomLeft);
         var9.addVertexWithUV(var45, var31, var35, var21, var25);
         var9.setColorOpaque_F(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight);
         var9.setBrightness(this.brightnessBottomRight);
         var9.addVertexWithUV(var29, var31, var35, var13, var17);
         var9.setColorOpaque_F(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight);
         var9.setBrightness(this.brightnessTopRight);
         var9.addVertexWithUV(var29, var33, var35, var42, var23);
      } else {
         var9.addVertexWithUV(var45, var33, var35, var37, var15);
         var9.addVertexWithUV(var45, var31, var35, var21, var25);
         var9.addVertexWithUV(var29, var31, var35, var13, var17);
         var9.addVertexWithUV(var29, var33, var35, var42, var23);
      }
   }

   public void renderFaceXNeg(Block var1, double var2, double var4, double var6, IIcon var8) {
      Tessellator var9 = Tessellator.instance;
      if (this.hasOverrideBlockTexture()) {
         var8 = this.overrideBlockTexture;
      }

      if (Config.method_414() && this.overrideBlockTexture == null) {
         var8 = ConnectedTextures.method_574(this.blockAccess, var1, (int)var2, (int)var4, (int)var6, 4, var8);
      }

      boolean var10 = false;
      if (Config.method_377() && this.overrideBlockTexture == null && this.uvRotateNorth == 0) {
         NaturalProperties var11 = NaturalTextures.getNaturalProperties(var8);
         if (var11 != null) {
            int var12 = Config.getRandom((int)var2, (int)var4, (int)var6, 4);
            if (var11.rotation > 1) {
               this.uvRotateNorth = var12 & 3;
            }

            if (var11.rotation == 2) {
               this.uvRotateNorth = this.uvRotateNorth / 2 * 3;
            }

            if (var11.flip) {
               this.flipTexture = (var12 & 4) != 0;
            }

            var10 = true;
         }
      }

      double var37 = (double)var8.getInterpolatedU(this.renderMinZ * (double)16);
      double var13 = (double)var8.getInterpolatedU(this.renderMaxZ * (double)16);
      double var15 = (double)var8.getInterpolatedV((double)16 - this.renderMaxY * (double)16);
      double var17 = (double)var8.getInterpolatedV((double)16 - this.renderMinY * (double)16);
      if (this.flipTexture) {
         double var19 = var37;
         var37 = var13;
         var13 = var19;
      }

      if (this.renderMinZ < 0.0 || this.renderMaxZ > 1.0) {
         var37 = (double)var8.method_313();
         var13 = (double)var8.method_311();
      }

      if (this.renderMinY < 0.0 || this.renderMaxY > 1.0) {
         var15 = (double)var8.method_310();
         var17 = (double)var8.method_312();
      }

      double var42 = var13;
      double var21 = var37;
      double var23 = var15;
      double var25 = var17;
      if (this.uvRotateNorth == 1) {
         var37 = (double)var8.getInterpolatedU(this.renderMinY * (double)16);
         var15 = (double)var8.getInterpolatedV((double)16 - this.renderMaxZ * (double)16);
         var13 = (double)var8.getInterpolatedU(this.renderMaxY * (double)16);
         var17 = (double)var8.getInterpolatedV((double)16 - this.renderMinZ * (double)16);
         if (this.flipTexture) {
            double var27 = var37;
            var37 = var13;
            var13 = var27;
         }

         var23 = var15;
         var25 = var17;
         var42 = var37;
         var21 = var13;
         var15 = var17;
         var17 = var15;
      } else if (this.uvRotateNorth == 2) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMaxY * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMinZ * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMinY * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMaxZ * (double)16);
         if (this.flipTexture) {
            double var43 = var37;
            var37 = var13;
            var13 = var43;
         }

         var42 = var13;
         var21 = var37;
         var37 = var13;
         var13 = var37;
         var23 = var17;
         var25 = var15;
      } else if (this.uvRotateNorth == 3) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMinZ * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMaxZ * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMaxY * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMinY * (double)16);
         if (this.flipTexture) {
            double var44 = var37;
            var37 = var13;
            var13 = var44;
         }

         var42 = var13;
         var21 = var37;
         var23 = var15;
         var25 = var17;
      }

      if (var10) {
         this.uvRotateNorth = 0;
         this.flipTexture = false;
      }

      double var45 = var2 + this.renderMinX;
      double var29 = var4 + this.renderMinY;
      double var31 = var4 + this.renderMaxY;
      double var33 = var6 + this.renderMinZ;
      double var35 = var6 + this.renderMaxZ;
      if (this.renderFromInside) {
         var33 = var6 + this.renderMaxZ;
         var35 = var6 + this.renderMinZ;
      }

      if (this.enableAO) {
         var9.setColorOpaque_F(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft);
         var9.setBrightness(this.brightnessTopLeft);
         var9.addVertexWithUV(var45, var31, var35, var42, var23);
         var9.setColorOpaque_F(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft);
         var9.setBrightness(this.brightnessBottomLeft);
         var9.addVertexWithUV(var45, var31, var33, var37, var15);
         var9.setColorOpaque_F(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight);
         var9.setBrightness(this.brightnessBottomRight);
         var9.addVertexWithUV(var45, var29, var33, var21, var25);
         var9.setColorOpaque_F(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight);
         var9.setBrightness(this.brightnessTopRight);
         var9.addVertexWithUV(var45, var29, var35, var13, var17);
      } else {
         var9.addVertexWithUV(var45, var31, var35, var42, var23);
         var9.addVertexWithUV(var45, var31, var33, var37, var15);
         var9.addVertexWithUV(var45, var29, var33, var21, var25);
         var9.addVertexWithUV(var45, var29, var35, var13, var17);
      }
   }

   public void renderFaceXPos(Block var1, double var2, double var4, double var6, IIcon var8) {
      Tessellator var9 = Tessellator.instance;
      if (this.hasOverrideBlockTexture()) {
         var8 = this.overrideBlockTexture;
      }

      if (Config.method_414() && this.overrideBlockTexture == null) {
         var8 = ConnectedTextures.method_574(this.blockAccess, var1, (int)var2, (int)var4, (int)var6, 5, var8);
      }

      boolean var10 = false;
      if (Config.method_377() && this.overrideBlockTexture == null && this.uvRotateSouth == 0) {
         NaturalProperties var11 = NaturalTextures.getNaturalProperties(var8);
         if (var11 != null) {
            int var12 = Config.getRandom((int)var2, (int)var4, (int)var6, 5);
            if (var11.rotation > 1) {
               this.uvRotateSouth = var12 & 3;
            }

            if (var11.rotation == 2) {
               this.uvRotateSouth = this.uvRotateSouth / 2 * 3;
            }

            if (var11.flip) {
               this.flipTexture = (var12 & 4) != 0;
            }

            var10 = true;
         }
      }

      double var37 = (double)var8.getInterpolatedU(this.renderMinZ * (double)16);
      double var13 = (double)var8.getInterpolatedU(this.renderMaxZ * (double)16);
      if (this.field_152631_f) {
         var13 = (double)var8.getInterpolatedU((1.0 - this.renderMinZ) * (double)16);
         var37 = (double)var8.getInterpolatedU((1.0 - this.renderMaxZ) * (double)16);
      }

      double var15 = (double)var8.getInterpolatedV((double)16 - this.renderMaxY * (double)16);
      double var17 = (double)var8.getInterpolatedV((double)16 - this.renderMinY * (double)16);
      if (this.flipTexture) {
         double var19 = var37;
         var37 = var13;
         var13 = var19;
      }

      if (this.renderMinZ < 0.0 || this.renderMaxZ > 1.0) {
         var37 = (double)var8.method_313();
         var13 = (double)var8.method_311();
      }

      if (this.renderMinY < 0.0 || this.renderMaxY > 1.0) {
         var15 = (double)var8.method_310();
         var17 = (double)var8.method_312();
      }

      double var42 = var13;
      double var21 = var37;
      double var23 = var15;
      double var25 = var17;
      if (this.uvRotateSouth == 2) {
         var37 = (double)var8.getInterpolatedU(this.renderMinY * (double)16);
         var15 = (double)var8.getInterpolatedV((double)16 - this.renderMinZ * (double)16);
         var13 = (double)var8.getInterpolatedU(this.renderMaxY * (double)16);
         var17 = (double)var8.getInterpolatedV((double)16 - this.renderMaxZ * (double)16);
         if (this.flipTexture) {
            double var27 = var37;
            var37 = var13;
            var13 = var27;
         }

         var23 = var15;
         var25 = var17;
         var42 = var37;
         var21 = var13;
         var15 = var17;
         var17 = var15;
      } else if (this.uvRotateSouth == 1) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMaxY * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMaxZ * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMinY * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMinZ * (double)16);
         if (this.flipTexture) {
            double var43 = var37;
            var37 = var13;
            var13 = var43;
         }

         var42 = var13;
         var21 = var37;
         var37 = var13;
         var13 = var37;
         var23 = var17;
         var25 = var15;
      } else if (this.uvRotateSouth == 3) {
         var37 = (double)var8.getInterpolatedU((double)16 - this.renderMinZ * (double)16);
         var13 = (double)var8.getInterpolatedU((double)16 - this.renderMaxZ * (double)16);
         var15 = (double)var8.getInterpolatedV(this.renderMaxY * (double)16);
         var17 = (double)var8.getInterpolatedV(this.renderMinY * (double)16);
         if (this.flipTexture) {
            double var44 = var37;
            var37 = var13;
            var13 = var44;
         }

         var42 = var13;
         var21 = var37;
         var23 = var15;
         var25 = var17;
      }

      if (var10) {
         this.uvRotateSouth = 0;
         this.flipTexture = false;
      }

      double var45 = var2 + this.renderMaxX;
      double var29 = var4 + this.renderMinY;
      double var31 = var4 + this.renderMaxY;
      double var33 = var6 + this.renderMinZ;
      double var35 = var6 + this.renderMaxZ;
      if (this.renderFromInside) {
         var33 = var6 + this.renderMaxZ;
         var35 = var6 + this.renderMinZ;
      }

      if (this.enableAO) {
         var9.setColorOpaque_F(this.colorRedTopLeft, this.colorGreenTopLeft, this.colorBlueTopLeft);
         var9.setBrightness(this.brightnessTopLeft);
         var9.addVertexWithUV(var45, var29, var35, var21, var25);
         var9.setColorOpaque_F(this.colorRedBottomLeft, this.colorGreenBottomLeft, this.colorBlueBottomLeft);
         var9.setBrightness(this.brightnessBottomLeft);
         var9.addVertexWithUV(var45, var29, var33, var13, var17);
         var9.setColorOpaque_F(this.colorRedBottomRight, this.colorGreenBottomRight, this.colorBlueBottomRight);
         var9.setBrightness(this.brightnessBottomRight);
         var9.addVertexWithUV(var45, var31, var33, var42, var23);
         var9.setColorOpaque_F(this.colorRedTopRight, this.colorGreenTopRight, this.colorBlueTopRight);
         var9.setBrightness(this.brightnessTopRight);
         var9.addVertexWithUV(var45, var31, var35, var37, var15);
      } else {
         var9.addVertexWithUV(var45, var29, var35, var21, var25);
         var9.addVertexWithUV(var45, var29, var33, var13, var17);
         var9.addVertexWithUV(var45, var31, var33, var42, var23);
         var9.addVertexWithUV(var45, var31, var35, var37, var15);
      }
   }

   public void renderBlockAsItem(Block par1, int par2, float par3) {
      Tessellator var4 = Tessellator.instance;
      boolean var5 = par1 == Blocks.grass;
      if (par1 == Blocks.dispenser || par1 == Blocks.dropper || par1 == Blocks.furnace) {
         par2 = 3;
      }

      if (this.useInventoryTint) {
         int var6 = par1.getRenderColor(par2);
         if (var5) {
            var6 = 16777215;
         }

         float var7 = (float)(var6 >> 16 & 0xFF) / (float)255;
         float var8 = (float)(var6 >> 8 & 0xFF) / (float)255;
         float var9 = (float)(var6 & 0xFF) / (float)255;
         GL11.glColor4f(var7 * par3, var8 * par3, var9 * par3, 1.0F);
      }

      int var17 = par1.getRenderType();
      this.setRenderBoundsFromBlock(par1);
      if (var17 != 0 && var17 != 31 && var17 != 39 && var17 != 16 && var17 != 26) {
         if (var17 == 1) {
            var4.startDrawingQuads();
            var4.setNormal(0.0F, (float)-1, 0.0F);
            IIcon var31 = this.getBlockIconFromSideAndMetadata(par1, 0, par2);
            this.drawCrossedSquares(var31, 0.012987013F * -38.50000003585592, -2.2499999832361937 * 0.22222222F, -1.928571469625649 * 0.25925925F, 1.0F);
            var4.draw();
         } else if (var17 == 19) {
            var4.startDrawingQuads();
            var4.setNormal(0.0F, (float)-1, 0.0F);
            par1.setBlockBoundsForItemRender();
            this.renderBlockStemSmall(
               par1, par2, this.renderMaxY, 4.263158F * -0.11728395199815671, -0.48876402006653885 * 1.0229886F, -0.3562499973457307 * 1.4035088F
            );
            var4.draw();
         } else if (var17 == 23) {
            var4.startDrawingQuads();
            var4.setNormal(0.0F, (float)-1, 0.0F);
            par1.setBlockBoundsForItemRender();
            var4.draw();
         } else if (var17 == 13) {
            par1.setBlockBoundsForItemRender();
            GL11.glTranslatef(-0.6349206F * 0.7875F, -0.2377049F * 2.1034484F, 1.0777777F * -0.46391755F);
            float var18 = 2.2F * 0.02840909F;
            var4.startDrawingQuads();
            var4.setNormal(0.0F, (float)-1, 0.0F);
            this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 0));
            var4.draw();
            var4.startDrawingQuads();
            var4.setNormal(0.0F, 1.0F, 0.0F);
            this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 1));
            var4.draw();
            var4.startDrawingQuads();
            var4.setNormal(0.0F, 0.0F, (float)-1);
            var4.addTranslation(0.0F, 0.0F, var18);
            this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 2));
            var4.addTranslation(0.0F, 0.0F, -var18);
            var4.draw();
            var4.startDrawingQuads();
            var4.setNormal(0.0F, 0.0F, 1.0F);
            var4.addTranslation(0.0F, 0.0F, -var18);
            this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 3));
            var4.addTranslation(0.0F, 0.0F, var18);
            var4.draw();
            var4.startDrawingQuads();
            var4.setNormal((float)-1, 0.0F, 0.0F);
            var4.addTranslation(var18, 0.0F, 0.0F);
            this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 4));
            var4.addTranslation(-var18, 0.0F, 0.0F);
            var4.draw();
            var4.startDrawingQuads();
            var4.setNormal(1.0F, 0.0F, 0.0F);
            var4.addTranslation(-var18, 0.0F, 0.0F);
            this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 5));
            var4.addTranslation(var18, 0.0F, 0.0F);
            var4.draw();
            GL11.glTranslatef(0.1875F * 2.6666667F, 0.4893617F * 1.0217391F, 1.0526316F * 0.475F);
         } else if (var17 == 22) {
            GL11.glRotatef((float)90, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0952381F * -5.25F, 40.5F * -0.012345679F, -0.6328125F * 0.79012346F);
            TileEntityRendererChestHelper.instance.renderChest(par1, par2, par3);
            GL11.glEnable(32826);
         } else if (var17 == 6) {
            var4.startDrawingQuads();
            var4.setNormal(0.0F, (float)-1, 0.0F);
            this.renderBlockCropsImpl(par1, par2, 2.0238094F * -0.24705883461711367, 1.3392857F * -0.3733333285861546, 2.0526316F * -0.2435897391223344);
            var4.draw();
         } else if (var17 == 2) {
            var4.startDrawingQuads();
            var4.setNormal(0.0F, (float)-1, 0.0F);
            this.renderTorchAtAngle(par1, -0.16666666666666666 * 3.0, 2.3636363F * -0.21153847123744265, -0.9615384968074834 * 0.52F, 0.0, 0.0, 0);
            var4.draw();
         } else if (var17 == 10) {
            for (int var25 = 0; var25 < 2; var25++) {
               if (var25 == 0) {
                  this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 4.117647F * 0.12142856811990552);
               }

               if (var25 == 1) {
                  this.setRenderBounds(0.0, 0.0, 0.7407407276587887 * 0.675F, 1.0, 0.4946808560826003 * 1.0107527F, 1.0);
               }

               GL11.glTranslatef(0.097222224F * -5.142857F, -0.27835053F * 1.7962962F, 0.6363636F * -0.7857143F);
               var4.startDrawingQuads();
               var4.setNormal(0.0F, (float)-1, 0.0F);
               this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 0));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 1.0F, 0.0F);
               this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 1));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, (float)-1);
               this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, 1.0F);
               this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 3));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal((float)-1, 0.0F, 0.0F);
               this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 4));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(1.0F, 0.0F, 0.0F);
               this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 5));
               var4.draw();
               GL11.glTranslatef(1.3636364F * 0.36666667F, 0.09210527F * 5.428571F, 0.7416667F * 0.6741573F);
            }
         } else if (var17 == 27) {
            int var26 = 0;
            GL11.glTranslatef(-0.30769232F * 1.625F, 1.8461539F * -0.27083334F, 6.857143F * -0.072916664F);
            var4.startDrawingQuads();

            for (int var32 = 0; var32 < 8; var32++) {
               int var12 = 0;
               int var13 = 1;
               if (var32 == 0) {
                  var12 = 2;
               }

               if (var32 == 1) {
                  var12 = 3;
               }

               if (var32 == 2) {
                  var12 = 4;
               }

               if (var32 == 3) {
                  var12 = 5;
                  var13 = 2;
               }

               if (var32 == 4) {
                  var12 = 6;
                  var13 = 3;
               }

               if (var32 == 5) {
                  var12 = 7;
                  var13 = 5;
               }

               if (var32 == 6) {
                  var12 = 6;
                  var13 = 2;
               }

               if (var32 == 7) {
                  var12 = 3;
               }

               float var14 = (float)var12 / (float)16;
               float var15 = 1.0F - (float)var26 / (float)16;
               float var16 = 1.0F - (float)(var26 + var13) / (float)16;
               var26 += var13;
               this.setRenderBounds(
                  (double)(33.5F * 0.014925373F - var14),
                  (double)var16,
                  (double)(0.097826086F * 5.111111F - var14),
                  (double)(0.27142859F * 1.8421053F + var14),
                  (double)var15,
                  (double)(0.93939394F * 0.5322581F + var14)
               );
               var4.setNormal(0.0F, (float)-1, 0.0F);
               this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 0));
               var4.setNormal(0.0F, 1.0F, 0.0F);
               this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 1));
               var4.setNormal(0.0F, 0.0F, (float)-1);
               this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 2));
               var4.setNormal(0.0F, 0.0F, 1.0F);
               this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 3));
               var4.setNormal((float)-1, 0.0F, 0.0F);
               this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 4));
               var4.setNormal(1.0F, 0.0F, 0.0F);
               this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 5));
            }

            var4.draw();
            GL11.glTranslatef(1.3833333F * 0.36144578F, 0.4013158F * 1.2459016F, 0.2956989F * 1.6909091F);
            this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
         } else if (var17 == 11) {
            for (int var27 = 0; var27 < 4; var27++) {
               float var20 = 28.666666F * 0.0043604653F;
               if (var27 == 0) {
                  this.setRenderBounds((double)(1.6333333F * 0.30612245F - var20), 0.0, 0.0, (double)(0.6F * 0.8333333F + var20), 1.0, (double)(var20 * 2.0F));
               }

               if (var27 == 1) {
                  this.setRenderBounds(
                     (double)(0.005050505F * 99.0F - var20), 0.0, (double)(1.0F - var20 * 2.0F), (double)(0.29473683F * 1.6964287F + var20), 1.0, 1.0
                  );
               }

               var20 = 0.4814815F * 0.1298077F;
               if (var27 == 2) {
                  this.setRenderBounds(
                     (double)(2.025F * 0.24691357F - var20),
                     (double)(1.0F - var20 * (float)3),
                     (double)(-var20 * 2.0F),
                     (double)(0.19117647F * 2.6153846F + var20),
                     (double)(1.0F - var20),
                     (double)(1.0F + var20 * 2.0F)
                  );
               }

               if (var27 == 3) {
                  this.setRenderBounds(
                     (double)(2.5F * 0.2F - var20),
                     (double)(1.125F * 0.44444445F - var20 * (float)3),
                     (double)(-var20 * 2.0F),
                     (double)(0.33333334F * 1.5F + var20),
                     (double)(0.5576923F * 0.8965517F - var20),
                     (double)(1.0F + var20 * 2.0F)
                  );
               }

               GL11.glTranslatef(0.9310345F * -0.537037F, -2.71875F * 0.18390805F, 0.46268657F * -1.0806452F);
               var4.startDrawingQuads();
               var4.setNormal(0.0F, (float)-1, 0.0F);
               this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 0));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 1.0F, 0.0F);
               this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 1));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, (float)-1);
               this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, 1.0F);
               this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 3));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal((float)-1, 0.0F, 0.0F);
               this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 4));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(1.0F, 0.0F, 0.0F);
               this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 5));
               var4.draw();
               GL11.glTranslatef(0.775F * 0.64516133F, 0.45679012F * 1.0945946F, 1.2F * 0.41666666F);
            }

            this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
         } else if (var17 == 21) {
            for (int var28 = 0; var28 < 3; var28++) {
               float var22 = 0.8448276F * 0.073979594F;
               if (var28 == 0) {
                  this.setRenderBounds(
                     (double)(1.5F * 0.33333334F - var22),
                     0.9281250377447577 * 0.32323232F,
                     0.0,
                     (double)(33.5F * 0.014925373F + var22),
                     1.0,
                     (double)(var22 * 2.0F)
                  );
               }

               if (var28 == 1) {
                  this.setRenderBounds(
                     (double)(0.39893618F * 1.2533333F - var22),
                     0.8892857827512307 * 0.33734939F,
                     (double)(1.0F - var22 * 2.0F),
                     (double)(0.93333334F * 0.53571427F + var22),
                     1.0,
                     1.0
                  );
               }

               var22 = 4.571429F * 0.013671874F;
               if (var28 == 2) {
                  this.setRenderBounds(
                     (double)(3.9545453F * 0.12643678F - var22),
                     0.1233766294888895 * 4.0526314F,
                     0.0,
                     (double)(0.5154639F * 0.97F + var22),
                     (double)(1.0F - var22),
                     1.0
                  );
               }

               GL11.glTranslatef(-0.13829787F * 3.6153846F, -3.3999999F * 0.14705883F, 0.48351648F * -1.0340909F);
               var4.startDrawingQuads();
               var4.setNormal(0.0F, (float)-1, 0.0F);
               this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 0));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 1.0F, 0.0F);
               this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 1));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, (float)-1);
               this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, 1.0F);
               this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 3));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal((float)-1, 0.0F, 0.0F);
               this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 4));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(1.0F, 0.0F, 0.0F);
               this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSide(par1, 5));
               var4.draw();
               GL11.glTranslatef(0.4137931F * 1.2083334F, 0.30612245F * 1.6333333F, 3.8F * 0.13157895F);
            }
         } else if (var17 == 32) {
            for (int var29 = 0; var29 < 2; var29++) {
               if (var29 == 0) {
                  this.setRenderBounds(0.0, 0.0, 0.969697F * 0.3222656153957362, 1.0, 0.487500011622906 * 1.6666666F, 2.4062498924322475 * 0.2857143F);
               }

               if (var29 == 1) {
                  this.setRenderBounds(
                     0.3888889F * 0.6428571319093511,
                     0.0,
                     0.33750001106411254 * 0.7407407F,
                     0.9354839F * 0.8017241362832247,
                     1.0,
                     2.802631592135515 * 0.26760563F
                  );
               }

               GL11.glTranslatef(-1.1911765F * 0.41975307F, -1.6428572F * 0.3043478F, 0.34210527F * -1.4615384F);
               var4.startDrawingQuads();
               var4.setNormal(0.0F, (float)-1, 0.0F);
               this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 0, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 1.0F, 0.0F);
               this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 1, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, (float)-1);
               this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 2, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, 1.0F);
               this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 3, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal((float)-1, 0.0F, 0.0F);
               this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 4, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(1.0F, 0.0F, 0.0F);
               this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 5, par2));
               var4.draw();
               GL11.glTranslatef(0.62857145F * 0.7954545F, 1.1481482F * 0.43548387F, 0.81609195F * 0.6126761F);
            }

            this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
         } else if (var17 == 35) {
            GL11.glTranslatef(0.37313432F * -1.34F, -0.4772727F * 1.0476191F, 1.75F * -0.2857143F);
            this.renderBlockAnvilOrient((BlockAnvil)par1, 0, 0, 0, par2 << 2, true);
            GL11.glTranslatef(0.55737704F * 0.89705884F, 0.015463918F * 32.333332F, 3.375F * 0.14814815F);
         } else if (var17 == 34) {
            for (int var30 = 0; var30 < 3; var30++) {
               if (var30 == 0) {
                  this.setRenderBounds(
                     0.11868686268444226 * 1.0531915F,
                     0.0,
                     0.04F * 3.125000069849195,
                     0.9843749926658347 * 0.8888889F,
                     0.07211538726056126 * 2.6F,
                     0.9830246841243411 * 0.8901099F
                  );
                  this.setOverrideBlockTexture(this.getBlockIcon(Blocks.obsidian));
               } else if (var30 == 1) {
                  this.setRenderBounds(
                     0.08888889F * 2.109374948922779,
                     0.0678191485921416 * 2.764706F,
                     0.23369564490642822 * 0.8023256F,
                     0.13483146F * 6.026041771427523,
                     1.2142857F * 0.7205882251881399,
                     0.08783783783783784 * 9.25
                  );
                  this.setOverrideBlockTexture(this.getBlockIcon(Blocks.beacon));
               } else if (var30 == 2) {
                  this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                  this.setOverrideBlockTexture(this.getBlockIcon(Blocks.glass));
               }

               GL11.glTranslatef(-0.09883721F * 5.0588236F, -0.48507464F * 1.0307692F, 1.1612903F * -0.43055558F);
               var4.startDrawingQuads();
               var4.setNormal(0.0F, (float)-1, 0.0F);
               this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 0, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 1.0F, 0.0F);
               this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 1, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, (float)-1);
               this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 2, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(0.0F, 0.0F, 1.0F);
               this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 3, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal((float)-1, 0.0F, 0.0F);
               this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 4, par2));
               var4.draw();
               var4.startDrawingQuads();
               var4.setNormal(1.0F, 0.0F, 0.0F);
               this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 5, par2));
               var4.draw();
               GL11.glTranslatef(0.65F * 0.7692308F, 1.03125F * 0.4848485F, 2.2666667F * 0.22058824F);
            }

            this.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            this.clearOverrideBlockTexture();
         } else if (var17 == 38) {
            GL11.glTranslatef(-0.20967741F * 2.3846154F, 0.26666668F * -1.8749999F, 0.20987654F * -2.382353F);
            this.renderBlockHopperMetadata((BlockHopper)par1, 0, 0, 0, 0, true);
            GL11.glTranslatef(2.6764705F * 0.18681319F, 1.038961F * 0.48125F, 3.3461537F * 0.1494253F);
         }
      } else {
         if (var17 == 16) {
            par2 = 1;
         }

         par1.setBlockBoundsForItemRender();
         this.setRenderBoundsFromBlock(par1);
         GL11.glRotatef((float)90, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(5.714286F * -0.0875F, -0.2840909F * 1.76F, -1.5714287F * 0.3181818F);
         var4.startDrawingQuads();
         var4.setNormal(0.0F, (float)-1, 0.0F);
         this.renderFaceYNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 0, par2));
         var4.draw();
         if (var5 && this.useInventoryTint) {
            int var10 = par1.getRenderColor(par2);
            float var19 = (float)(var10 >> 16 & 0xFF) / (float)255;
            float var24 = (float)(var10 >> 8 & 0xFF) / (float)255;
            float var11 = (float)(var10 & 0xFF) / (float)255;
            GL11.glColor4f(var19 * par3, var24 * par3, var11 * par3, 1.0F);
         }

         var4.startDrawingQuads();
         var4.setNormal(0.0F, 1.0F, 0.0F);
         this.renderFaceYPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 1, par2));
         var4.draw();
         if (var5 && this.useInventoryTint) {
            GL11.glColor4f(par3, par3, par3, 1.0F);
         }

         var4.startDrawingQuads();
         var4.setNormal(0.0F, 0.0F, (float)-1);
         this.renderFaceZNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 2, par2));
         var4.draw();
         var4.startDrawingQuads();
         var4.setNormal(0.0F, 0.0F, 1.0F);
         this.renderFaceZPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 3, par2));
         var4.draw();
         var4.startDrawingQuads();
         var4.setNormal((float)-1, 0.0F, 0.0F);
         this.renderFaceXNeg(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 4, par2));
         var4.draw();
         var4.startDrawingQuads();
         var4.setNormal(1.0F, 0.0F, 0.0F);
         this.renderFaceXPos(par1, 0.0, 0.0, 0.0, this.getBlockIconFromSideAndMetadata(par1, 5, par2));
         var4.draw();
         GL11.glTranslatef(0.46376812F * 1.078125F, 0.8333333F * 0.6F, 1.1875F * 0.42105263F);
      }
   }

   public static boolean renderItemIn3d(int par0) {
      switch (par0) {
         case -1:
            return false;
         case 0:
         case 10:
         case 11:
         case 13:
         case 16:
         case 21:
         case 22:
         case 26:
         case 27:
         case 31:
         case 32:
         case 34:
         case 35:
         case 39:
            return true;
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 12:
         case 14:
         case 15:
         case 17:
         case 18:
         case 19:
         case 20:
         case 23:
         case 24:
         case 25:
         case 28:
         case 29:
         case 30:
         case 33:
         case 36:
         case 37:
         case 38:
         default:
            return false;
      }
   }

   public IIcon getBlockIcon(Block par1, IBlockAccess par2, int par3, int par4, int par5, int par6) {
      return this.getIconSafe(par1.getIcon(par2, par3, par4, par5, par6));
   }

   public IIcon getBlockIconFromSideAndMetadata(Block par1, int par2, int par3) {
      return this.getIconSafe(par1.getIcon(par2, par3));
   }

   public IIcon getBlockIconFromSide(Block par1, int par2) {
      return this.getIconSafe(par1.getBlockTextureFromSide(par2));
   }

   public IIcon getBlockIcon(Block par1) {
      return this.getIconSafe(par1.getBlockTextureFromSide(1));
   }

   public IIcon getIconSafe(IIcon par1) {
      if (par1 == null) {
         par1 = ((TextureMap)Minecraft.getMinecraft().getTextureManager().getTexture(TextureMap.locationBlocksTexture)).getAtlasSprite("missingno");
      }

      return par1;
   }

   private float getAmbientOcclusionLightValue(int i, int j, int k) {
      Block var4 = this.blockAccess.a_(i, j, k);
      return var4.isBlockNormalCube() ? this.aoLightValueOpaque : 1.0F;
   }

   private IIcon fixAoSideGrassTexture(IIcon tex, int x, int y, int z, int side, float f, float f1, float f2) {
      if (tex == TextureUtils.iconGrassSide || tex == TextureUtils.iconMyceliumSide) {
         tex = Config.getSideGrassTexture(this.blockAccess, x, y, z, side, tex);
         if (tex == TextureUtils.iconGrassTop) {
            this.colorRedTopLeft *= f;
            this.colorRedBottomLeft *= f;
            this.colorRedBottomRight *= f;
            this.colorRedTopRight *= f;
            this.colorGreenTopLeft *= f1;
            this.colorGreenBottomLeft *= f1;
            this.colorGreenBottomRight *= f1;
            this.colorGreenTopRight *= f1;
            this.colorBlueTopLeft *= f2;
            this.colorBlueBottomLeft *= f2;
            this.colorBlueBottomRight *= f2;
            this.colorBlueTopRight *= f2;
         }
      }

      if (tex == TextureUtils.iconGrassSideSnowed) {
         tex = Config.getSideSnowGrassTexture(this.blockAccess, x, y, z, side);
      }

      return tex;
   }

   private boolean hasSnowNeighbours(int x, int y, int z) {
      Block var4 = Blocks.snow_layer;
      return this.blockAccess.a_(x - 1, y, z) != var4
            && this.blockAccess.a_(x + 1, y, z) != var4
            && this.blockAccess.a_(x, y, z - 1) != var4
            && this.blockAccess.a_(x, y, z + 1) != var4
         ? false
         : this.blockAccess.a_(x, y - 1, z).isOpaqueCube();
   }

   private void renderSnow(int x, int y, int z, double maxY) {
      if (this.betterSnowEnabled) {
         this.setRenderBoundsFromBlock(Blocks.snow_layer);
         this.renderMaxY = maxY;
         this.renderStandardBlock(Blocks.snow_layer, x, y, z);
      }
   }

   public static RenderBlocks getInstance_2() {
      if (instance == null) {
         instance = new RenderBlocks();
      }

      return instance;
   }
}
