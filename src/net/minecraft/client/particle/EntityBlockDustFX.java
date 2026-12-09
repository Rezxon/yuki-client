package net.minecraft.client.particle;

import net.minecraft.block.Block;
import net.minecraft.world.World;

public class EntityBlockDustFX extends EntityDiggingFX {
   public EntityBlockDustFX(World par1, double par2, double par3, double par4, double par5, double par6, double par7, Block par8, int par9) {
      super(par1, par2, par3, par4, par5, par6, par7, par8, par9);
      this.motionX = par5;
      this.motionY = par6;
      this.motionZ = par7;
   }
}
