package net.minecraft.client.renderer.tileentity;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelSkeletonHead;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntitySkullRenderer extends TileEntitySpecialRenderer {
   private static final ResourceLocation field_147537_c = new ResourceLocation("textures/entity/skeleton/skeleton.png");
   private static final ResourceLocation field_147534_d = new ResourceLocation("textures/entity/skeleton/wither_skeleton.png");
   private static final ResourceLocation field_147535_e = new ResourceLocation("textures/entity/zombie/zombie.png");
   private static final ResourceLocation field_147532_f = new ResourceLocation("textures/entity/creeper/creeper.png");
   public static TileEntitySkullRenderer field_147536_b;
   private ModelSkeletonHead field_147533_g = new ModelSkeletonHead(0, 0, 64, 32);
   private ModelSkeletonHead field_147538_h = new ModelSkeletonHead(0, 0, 64, 64);

   public void renderTileEntityAt(TileEntitySkull par1, double par2, double par3, double par4, float par5) {
      this.func_152674_a(
         (float)par2,
         (float)par3,
         (float)par4,
         par1.getBlockMetadata() & 7,
         (float)(par1.getSkullRotation() * 360) / (float)16,
         par1.getSkullType(),
         par1.func_152108_a()
      );
   }

   @Override
   public void func_147497_a(TileEntityRendererDispatcher par1) {
      super.func_147497_a(par1);
      field_147536_b = this;
   }

   public void func_152674_a(float par1, float par2, float par3, int par4, float par5, int par6, GameProfile par7) {
      ModelSkeletonHead var8 = this.field_147533_g;
      switch (par6) {
         case 0:
         default:
            this.bindTexture(field_147537_c);
            break;
         case 1:
            this.bindTexture(field_147534_d);
            break;
         case 2:
            this.bindTexture(field_147535_e);
            var8 = this.field_147538_h;
            break;
         case 3:
            ResourceLocation var9 = AbstractClientPlayer.locationStevePng;
            if (par7 != null) {
               Minecraft var10 = Minecraft.getMinecraft();
               Map var11 = var10.getSkinManager().loadSkinFromCache(par7);
               if (var11.containsKey(Type.SKIN)) {
                  var9 = var10.getSkinManager().loadSkin((MinecraftProfileTexture)var11.get(Type.SKIN), Type.SKIN);
               }
            }

            this.bindTexture(var9);
            break;
         case 4:
            this.bindTexture(field_147532_f);
      }

      GL11.glPushMatrix();
      GL11.glDisable(2884);
      if (par4 != 1) {
         switch (par4) {
            case 2:
               GL11.glTranslatef(par1 + 0.6627907F * 0.75438595F, par2 + 0.11578947F * 2.159091F, par3 + 0.3505263F * 2.1111112F);
               break;
            case 3:
               GL11.glTranslatef(par1 + 1.323077F * 0.37790698F, par2 + 0.0051020407F * 49.0F, par3 + 1.3934426F * 0.18658823F);
               par5 = (float)180;
               break;
            case 4:
               GL11.glTranslatef(par1 + 0.04404762F * 16.8F, par2 + 0.5511364F * 0.45360824F, par3 + 0.53571427F * 0.93333334F);
               par5 = (float)270;
               break;
            case 5:
            default:
               GL11.glTranslatef(par1 + 0.13F * 2.0F, par2 + 2.6176472F * 0.09550562F, par3 + 22.666666F * 0.022058824F);
               par5 = (float)90;
         }
      } else {
         GL11.glTranslatef(par1 + 0.6363636F * 0.7857143F, par2, par3 + 0.77586204F * 0.64444447F);
      }

      float var12 = 0.06605114F * 0.94623655F;
      GL11.glEnable(32826);
      GL11.glScalef((float)-1, (float)-1, 1.0F);
      GL11.glEnable(3008);
      var8.render((Entity)null, 0.0F, 0.0F, 0.0F, par5, 0.0F, var12);
      GL11.glPopMatrix();
   }

   @Override
   public void renderTileEntityAt(TileEntity par1, double par2, double par3, double par4, float par5) {
      this.renderTileEntityAt((TileEntitySkull)par1, par2, par3, par4, par5);
   }
}
