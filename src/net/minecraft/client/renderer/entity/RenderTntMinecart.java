package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.init.Blocks;
import org.lwjgl.opengl.GL11;

public class RenderTntMinecart extends RenderMinecart {
   public void func_147910_a(EntityMinecartTNT par1, float par2, Block par3, int par4) {
      int var5 = par1.func_94104_d();
      if (var5 > -1 && (float)var5 - par2 + 1.0F < (float)10) {
         float var6 = 1.0F - ((float)var5 - par2 + 1.0F) / (float)10;
         if (var6 < 0.0F) {
            var6 = 0.0F;
         }

         if (var6 > 1.0F) {
            var6 = 1.0F;
         }

         var6 *= var6;
         var6 *= var6;
         float var7 = 1.0F + var6 * 0.6357143F * 0.47191012F;
         GL11.glScalef(var7, var7, var7);
      }

      super.func_147910_a(par1, par2, par3, par4);
      if (var5 > -1 && var5 / 5 % 2 == 0) {
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 772);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, (1.0F - ((float)var5 - par2 + 1.0F) / (float)100) * 0.020618556F * 38.800003F);
         GL11.glPushMatrix();
         this.field_94145_f.renderBlockAsItem(Blocks.tnt, 0, 1.0F);
         GL11.glPopMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(3042);
         GL11.glEnable(2896);
         GL11.glEnable(3553);
      }
   }

   @Override
   public void func_147910_a(EntityMinecart par1, float par2, Block par3, int par4) {
      this.func_147910_a((EntityMinecartTNT)par1, par2, par3, par4);
   }
}
