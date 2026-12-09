package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.world.World;

public class StructureMineshaftStart extends StructureStart {
   public StructureMineshaftStart() {
   }

   public StructureMineshaftStart(World par1, Random par2, int par3, int par4) {
      super(par3, par4);
      StructureMineshaftPieces.Room var5 = new StructureMineshaftPieces.Room(0, par2, (par3 << 4) + 2, (par4 << 4) + 2);
      this.components.add(var5);
      var5.buildComponent(var5, this.components, par2);
      this.updateBoundingBox();
      this.markAvailableHeight(par1, par2, 10);
   }
}
