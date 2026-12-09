package net.minecraft.tileentity;

import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class TileEntityNote extends TileEntity {
   public byte note;
   public boolean previousRedstoneState;

   @Override
   public void writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      compound.setByte("note", this.note);
   }

   @Override
   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      this.note = compound.getByte("note");
      if (this.note < 0) {
         this.note = 0;
      }

      if (this.note > 24) {
         this.note = 24;
      }
   }

   public void changePitch() {
      this.note = (byte)((this.note + 1) % 25);
      this.markDirty();
   }

   public void triggerNote(World var1, int var2, int var3, int var4) {
      if (var1.a_(var2, var3 + 1, var4).getMaterial() == Material.air) {
         Material var5 = var1.a_(var2, var3 - 1, var4).getMaterial();
         byte var6 = 0;
         if (var5 == Material.rock) {
            var6 = 1;
         }

         if (var5 == Material.sand) {
            var6 = 2;
         }

         if (var5 == Material.glass) {
            var6 = 3;
         }

         if (var5 == Material.wood) {
            var6 = 4;
         }

         var1.addBlockEvent(var2, var3, var4, Blocks.noteblock, var6, this.note);
      }
   }
}
