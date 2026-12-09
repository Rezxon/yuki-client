package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityNote;
import net.minecraft.world.World;

public class BlockNote extends BlockContainer {
   public BlockNote() {
      super(Material.wood);
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      boolean var6 = worldIn.isBlockIndirectlyGettingPowered(x, y, z);
      TileEntityNote var7 = (TileEntityNote)worldIn.getTileEntity(x, y, z);
      if (var7 != null && var7.previousRedstoneState != var6) {
         if (var6) {
            var7.triggerNote(worldIn, x, y, z);
         }

         var7.previousRedstoneState = var6;
      }
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (worldIn.isRemote) {
         return true;
      } else {
         TileEntityNote var10 = (TileEntityNote)worldIn.getTileEntity(x, y, z);
         if (var10 != null) {
            var10.changePitch();
            var10.triggerNote(worldIn, x, y, z);
         }

         return true;
      }
   }

   @Override
   public void onBlockClicked(World worldIn, int x, int y, int z, EntityPlayer player) {
      if (!worldIn.isRemote) {
         TileEntityNote var6 = (TileEntityNote)worldIn.getTileEntity(x, y, z);
         if (var6 != null) {
            var6.triggerNote(worldIn, x, y, z);
         }
      }
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntityNote();
   }

   @Override
   public boolean onBlockEventReceived(World worldIn, int x, int y, int z, int eventId, int eventData) {
      float var7 = (float)Math.pow((double)2, (double)(eventData - 12) / (double)12);
      String var8 = "harp";
      if (eventId == 1) {
         var8 = "bd";
      }

      if (eventId == 2) {
         var8 = "snare";
      }

      if (eventId == 3) {
         var8 = "hat";
      }

      if (eventId == 4) {
         var8 = "bassattack";
      }

      worldIn.playSoundEffect(
         (double)x + 2.874999946448953 * 0.17391305F,
         (double)y + 0.13725491F * 3.642856964499375,
         (double)z + 0.4479166444184063 * 1.1162791F,
         "note." + var8,
         (float)3,
         var7
      );
      worldIn.spawnParticle(
         "note",
         (double)x + 1.9600000186920168 * 0.25510204F,
         (double)y + 1.117647F * 1.0736842172627965,
         (double)z + 0.9583333F * 0.5217391412515048,
         (double)eventData / (double)24,
         0.0,
         0.0
      );
      return true;
   }
}
