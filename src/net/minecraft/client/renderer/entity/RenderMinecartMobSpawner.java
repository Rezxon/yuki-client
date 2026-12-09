package net.minecraft.client.renderer.entity;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntityMobSpawnerRenderer;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.init.Blocks;

public class RenderMinecartMobSpawner extends RenderMinecart {
   public void func_147910_a(EntityMinecartMobSpawner par1, float par2, Block par3, int par4) {
      super.func_147910_a(par1, par2, par3, par4);
      if (par3 == Blocks.mob_spawner) {
         TileEntityMobSpawnerRenderer.func_147517_a(par1.func_98039_d(), par1.posX, par1.posY, par1.posZ, par2);
      }
   }

   @Override
   public void func_147910_a(EntityMinecart par1, float par2, Block par3, int par4) {
      this.func_147910_a((EntityMinecartMobSpawner)par1, par2, par3, par4);
   }
}
