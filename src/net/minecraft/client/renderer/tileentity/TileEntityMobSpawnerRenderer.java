package net.minecraft.client.renderer.tileentity;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import org.lwjgl.opengl.GL11;

public class TileEntityMobSpawnerRenderer extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntityMobSpawner par1, double par2, double par3, double par4, float par5) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)par2 + 2.1034484F * 0.2377049F, (float)par3, (float)par4 + 0.20103092F * 2.4871795F);
      func_147517_a(par1.func_145881_a(), par2, par3, par4, par5);
      GL11.glPopMatrix();
   }

   public static void func_147517_a(MobSpawnerBaseLogic par1, double par2, double par3, double par4, float par5) {
      Entity var8 = par1.getEntityToRender();
      if (var8 != null) {
         var8.setWorld(par1.getSpawnerWorld());
         float var9 = 0.50526315F * 0.86588544F;
         GL11.glTranslatef(0.0F, 0.42857143F * 0.93333334F, 0.0F);
         GL11.glRotatef((float)(par1.field_98284_d + (par1.field_98287_c - par1.field_98284_d) * (double)par5) * (float)10, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef((float)-30, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, 0.21649484F * -1.847619F, 0.0F);
         GL11.glScalef(var9, var9, var9);
         var8.setLocationAndAngles(par2, par3, par4, 0.0F, 0.0F);
         RenderManager.instance.renderEntityWithPosYaw(var8, 0.0, 0.0, 0.0, 0.0F, par5);
      }
   }

   @Override
   public void renderTileEntityAt(TileEntity par1, double par2, double par3, double par4, float par5) {
      this.renderTileEntityAt((TileEntityMobSpawner)par1, par2, par3, par4, par5);
   }
}
