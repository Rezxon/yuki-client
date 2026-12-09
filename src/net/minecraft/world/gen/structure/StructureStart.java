package net.minecraft.world.gen.structure;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public abstract class StructureStart {
   public LinkedList components = new LinkedList();
   public StructureBoundingBox boundingBox;
   private int field_143024_c;
   private int field_143023_d;

   public StructureStart() {
   }

   public StructureStart(int par1, int par2) {
      this.field_143024_c = par1;
      this.field_143023_d = par2;
   }

   public StructureBoundingBox getBoundingBox() {
      return this.boundingBox;
   }

   public LinkedList getComponents() {
      return this.components;
   }

   public void generateStructure(World par1, Random par2, StructureBoundingBox par3) {
      Iterator var4 = this.components.iterator();

      while (var4.hasNext()) {
         StructureComponent var5 = (StructureComponent)var4.next();
         if (var5.getBoundingBox().intersectsWith(par3) && !var5.addComponentParts(par1, par2, par3)) {
            var4.remove();
         }
      }
   }

   public void updateBoundingBox() {
      this.boundingBox = StructureBoundingBox.getNewBoundingBox();

      for (StructureComponent var2 : (Iterable<StructureComponent>)(Iterable)this.components) {
         this.boundingBox.expandTo(var2.getBoundingBox());
      }
   }

   public NBTTagCompound func_143021_a(int par1, int par2) {
      NBTTagCompound var3 = new NBTTagCompound();
      var3.setString("id", MapGenStructureIO.func_143033_a(this));
      var3.setInteger("ChunkX", par1);
      var3.setInteger("ChunkZ", par2);
      var3.setTag("BB", this.boundingBox.func_151535_h());
      NBTTagList var4 = new NBTTagList();

      for (StructureComponent var6 : (Iterable<StructureComponent>)(Iterable)this.components) {
         var4.appendTag(var6.func_143010_b());
      }

      var3.setTag("Children", var4);
      this.func_143022_a(var3);
      return var3;
   }

   public void func_143022_a(NBTTagCompound var1) {
   }

   public void func_143020_a(World par1, NBTTagCompound par2) {
      this.field_143024_c = par2.getInteger("ChunkX");
      this.field_143023_d = par2.getInteger("ChunkZ");
      if (par2.hasKey("BB")) {
         this.boundingBox = new StructureBoundingBox(par2.getIntArray("BB"));
      }

      NBTTagList var3 = par2.getTagList("Children", 10);

      for (int var4 = 0; var4 < var3.tagCount(); var4++) {
         this.components.add(MapGenStructureIO.func_143032_b(var3.getCompoundTagAt(var4), par1));
      }

      this.func_143017_b(par2);
   }

   public void func_143017_b(NBTTagCompound var1) {
   }

   public void markAvailableHeight(World par1, Random par2, int par3) {
      int var4 = 63 - par3;
      int var5 = this.boundingBox.getYSize() + 1;
      if (var5 < var4) {
         var5 += par2.nextInt(var4 - var5);
      }

      int var6 = var5 - this.boundingBox.maxY;
      this.boundingBox.offset(0, var6, 0);

      for (StructureComponent var8 : (Iterable<StructureComponent>)(Iterable)this.components) {
         var8.getBoundingBox().offset(0, var6, 0);
      }
   }

   public void setRandomHeight(World par1, Random par2, int par3, int par4) {
      int var5 = par4 - par3 + 1 - this.boundingBox.getYSize();
      boolean var6 = true;
      int var7;
      if (var5 > 1) {
         var7 = par3 + par2.nextInt(var5);
      } else {
         var7 = par3;
      }

      int var8 = var7 - this.boundingBox.minY;
      this.boundingBox.offset(0, var8, 0);

      for (StructureComponent var10 : (Iterable<StructureComponent>)(Iterable)this.components) {
         var10.getBoundingBox().offset(0, var8, 0);
      }
   }

   public boolean isSizeableStructure() {
      return true;
   }

   public int func_143019_e() {
      return this.field_143024_c;
   }

   public int func_143018_f() {
      return this.field_143023_d;
   }
}
