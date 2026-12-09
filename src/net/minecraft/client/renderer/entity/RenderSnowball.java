package net.minecraft.client.renderer.entity;

import com.cheatbreaker.client.custom.ClassicPotRender;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSnowball extends Render {
   private Item itemForRender;
   private int metadata;

   public RenderSnowball(Item par1, int par2) {
      this.itemForRender = par1;
      this.metadata = par2;
   }

   public RenderSnowball(Item par1) {
      this(par1, 0);
   }

   @Override
   public void doRender(Entity par1, double par2, double par3, double par4, float par5, float par6) {
      IIcon var10 = this.itemForRender.getIconFromDamage(this.metadata);
      if (var10 != null) {
         // --- Classic Pot Animation: first-person POV projection ---
         // Rebuild the visual position from the player's interpolated camera
         // every frame, so the bottle stays clearly in front of the screen even
         // while sprinting with Speed II. Real coordinates, hitbox, physics and
         // packets are never touched.
         double renderX = par2;
         double renderY = par3;
         double renderZ = par4;
         float visualScale = 1.0F;
         if (par1 instanceof EntityPotion) {
            double[] visual = ClassicPotRender.getVisualPosition(par1, par6);
            if (visual != null) {
               // CRITICAL: doRender receives entityPos - renderPos (camera-relative).
               // The POV target is in WORLD space, so convert it back before glTranslatef.
               renderX = visual[0] - RenderManager.renderPosX;
               renderY = visual[1] - RenderManager.renderPosY;
               renderZ = visual[2] - RenderManager.renderPosZ;
               visualScale = ClassicPotRender.povScale(par1);
            }
         }

         GL11.glPushMatrix();
         // Translate FIRST - renderEntity() applies the playerViewY/playerViewX
         // billboard rotation afterwards. Doing it in this order keeps the
         // sprite at the projected world point in every compass direction.
         GL11.glTranslatef((float) renderX, (float) renderY, (float) renderZ);
         // Preserve/restore lighting, blend and depth state around the sprite draw.
         GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
         GL11.glEnable(GL11.GL_BLEND);
         GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
         GL11.glDisable(GL11.GL_LIGHTING);
         GL11.glEnable(32826);
         GL11.glScalef(21.25F * 0.023529412F * visualScale,
               0.9285714F * 0.53846157F * visualScale,
               0.49107143F * 1.0181818F * visualScale);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.bindEntityTexture(par1);
         Tessellator var11 = Tessellator.instance;
         if (var10 == ItemPotion.func_94589_d("bottle_splash")) {
            int var12 = PotionHelper.func_77915_a(((EntityPotion) par1).getPotionDamage(), false);
            float var13 = (float) (var12 >> 16 & 0xFF) / (float) 255;
            float var14 = (float) (var12 >> 8 & 0xFF) / (float) 255;
            float var15 = (float) (var12 & 0xFF) / (float) 255;
            GL11.glColor4f(var13, var14, var15, 1.0F);
            GL11.glPushMatrix();
            this.renderEntity(var11, ItemPotion.func_94589_d("overlay"));
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.renderEntity(var11, var10);
         GL11.glDisable(32826);
         GL11.glPopAttrib();
         GL11.glPopMatrix();
      }
   }

   @Override
   public ResourceLocation getEntityTexture(Entity par1) {
      return TextureMap.locationItemsTexture;
   }

   private void renderEntity(Tessellator var1, IIcon var2) {
      float var3 = var2.method_313();
      float var4 = var2.method_311();
      float var5 = var2.method_310();
      float var6 = var2.method_312();
      float var7 = 1.0F;
      float var8 = 2.7692308F * 0.18055555F;
      float var9 = 0.69827586F * 0.3580247F;
      GL11.glRotatef((float) 180 - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
      var1.startDrawingQuads();
      var1.setNormal(0.0F, 1.0F, 0.0F);
      var1.addVertexWithUV((double) (0.0F - var8), (double) (0.0F - var9), 0.0, (double) var3, (double) var6);
      var1.addVertexWithUV((double) (var7 - var8), (double) (0.0F - var9), 0.0, (double) var4, (double) var6);
      var1.addVertexWithUV((double) (var7 - var8), (double) (var7 - var9), 0.0, (double) var4, (double) var5);
      var1.addVertexWithUV((double) (0.0F - var8), (double) (var7 - var9), 0.0, (double) var3, (double) var5);
      var1.draw();
   }
}
