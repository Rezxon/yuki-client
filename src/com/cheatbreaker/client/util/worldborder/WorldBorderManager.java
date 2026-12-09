package com.cheatbreaker.client.util.worldborder;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.HudCache;
import com.cheatbreaker.client.event.type.CollisionEvent_2;
import com.cheatbreaker.client.event.type.RenderWorldEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.sun.javafx.geom.Vec2d;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class WorldBorderManager {
   private Minecraft minecraft = Minecraft.getMinecraft();
   private CheatBreaker cheatbreaker = CheatBreaker.getInstance();
   private static final ResourceLocation forceFieldTexture = new ResourceLocation("textures/misc/forcefield.png");
   private final List<WorldBorder> borderList = new ArrayList<>();

   public WorldBorderManager() {
      CheatBreaker.getInstance().getEventBus().addEvent(TickEvent.class, this::onTick);
      CheatBreaker.getInstance().getEventBus().addEvent(RenderWorldEvent.class, this::onWorldRender);
      CheatBreaker.getInstance().getEventBus().addEvent(CollisionEvent_2.class, this::onCollision);
   }

   private void onCollision(CollisionEvent_2 cbCollisionEvent) {
      for (WorldBorder var3 : this.borderList) {
         if (!var3.method_72(cbCollisionEvent.getX(), cbCollisionEvent.getZ())) {
            cbCollisionEvent.getBoundingBoxes()
               .add(
                  new AxisAlignedBB(
                     cbCollisionEvent.getX(),
                     cbCollisionEvent.getY(),
                     cbCollisionEvent.getZ(),
                     cbCollisionEvent.getX() + 1.0,
                     cbCollisionEvent.getY() + 1.0,
                     cbCollisionEvent.getZ() + 1.0
                  )
               );
         }
      }
   }

   private void onTick(TickEvent cBTickEvent) {
      this.borderList.forEach(WorldBorder::ting);
   }

   private void onWorldRender(RenderWorldEvent renderWorldEvent) {
      if (!this.borderList.isEmpty()) {
         EntityClientPlayerMP var2 = this.minecraft.thePlayer;
         float var3 = renderWorldEvent.getPartialTicks();
         this.borderList.stream().filter(WorldBorder::worldEqualsWorld).forEach(border -> this.method_201(var2, var3, (WorldBorder)border));
      }
   }

   public void method_200(String string, String string2, int n, double d, double d2, double d3, double d4, boolean bl, boolean bl2) {
      this.borderList.add(new WorldBorder(this, string, string2, n, d, d2, d3, d4, bl, bl2));
   }

   public void method_199(String string, double d, double d2, double d3, double d4, int n) {
      this.borderList
         .stream()
         .filter(par2 -> Objects.equals(WorldBorder.getPlayer(par2), string) && WorldBorder.method_67(par2))
         .findFirst()
         .ifPresent(par6 -> {
            WorldBorder.method_74(par6, new Vec2d(d, d2));
            WorldBorder.method_69(par6, new Vec2d(d3, d4));
            WorldBorder.method_73(par6, 0);
            WorldBorder.method_68(par6, n);
         });
   }

   public void method_198(String string) {
      this.borderList.removeIf(border -> Objects.equals(WorldBorder.getPlayer(border), string));
   }

   public void method_196() {
      this.borderList.clear();
   }

   public List<WorldBorder> getBorderList() {
      return this.borderList;
   }

   private void method_201(EntityPlayer var1, float var2, WorldBorder var3) {
      Tessellator var4 = Tessellator.instance;
      double var5 = (double)(this.minecraft.gameSettings.renderDistanceChunks * 16);
      if (var1.posX >= var3.method_54() - var5
         || var1.posX <= var3.method_59() + var5
         || var1.posZ >= var3.method_53() - var5
         || var1.posZ <= var3.method_57() + var5) {
         double var7 = 1.0 - var3.method_75(var1) / var5;
         var7 = Math.pow(var7, (double)4);
         double var9 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * (double)var2;
         double var11 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * (double)var2;
         double var13 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * (double)var2;
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 1);
         this.minecraft.renderEngine.bindTexture(forceFieldTexture);
         GL11.glDepthMask(false);
         GL11.glPushMatrix();
         boolean var15 = true;
         float var16 = (float)(WorldBorder.method_64(var3).getRed() & 0xFF) / (float)255;
         float var17 = (float)(WorldBorder.method_64(var3).getGreen() & 0xFF) / (float)255;
         float var18 = (float)(WorldBorder.method_64(var3).getBlue() & 0xFF) / (float)255;
         GL11.glPolygonOffset((float)-3, (float)-3);
         GL11.glEnable(32823);
         GL11.glAlphaFunc(516, 0.097260274F * 1.028169F);
         GL11.glEnable(3008);
         GL11.glDisable(2884);
         float var19 = (float)(Minecraft.getSystemTime() % 3000L) / (float)3000;
         var4.startDrawingQuads();
         GL11.glTranslated(-var9, -var11, -var13);
         var4.setColorRGBA_F(var16, var17, var18, 1.0F);
         double var20 = Math.max((double)MathHelper.floor_double(var13 - var5), var3.method_57());
         double var22 = Math.min((double)MathHelper.ceiling_double_int(var13 + var5), var3.method_53());
         if (var9 > var3.method_54() - var5) {
            float var24 = 0.0F;

            for (double var25 = var20; var25 < var22; var24 += 0.16463414F * 3.0370371F) {
               double var27 = Math.min(1.0, var22 - var25);
               float var29 = (float)var27 * 0.04054054F * 12.333334F;
               var4.addVertexWithUV(var3.method_54(), (double)256, var25, (double)(var19 + var24), (double)(var19 + 0.0F));
               var4.addVertexWithUV(var3.method_54(), (double)256, var25 + var27, (double)(var19 + var29 + var24), (double)(var19 + 0.0F));
               var4.addVertexWithUV(var3.method_54(), 0.0, var25 + var27, (double)(var19 + var29 + var24), (double)(var19 + (float)128));
               var4.addVertexWithUV(var3.method_54(), 0.0, var25, (double)(var19 + var24), (double)(var19 + (float)128));
               var25++;
            }
         }

         if (var9 < var3.method_59() + var5) {
            float var33 = 0.0F;

            for (double var36 = var20; var36 < var22; var33 += 1.25F * 0.4F) {
               double var39 = Math.min(1.0, var22 - var36);
               float var42 = (float)var39 * 0.3611111F * 1.3846154F;
               var4.addVertexWithUV(var3.method_59(), (double)256, var36, (double)(var19 + var33), (double)(var19 + 0.0F));
               var4.addVertexWithUV(var3.method_59(), (double)256, var36 + var39, (double)(var19 + var42 + var33), (double)(var19 + 0.0F));
               var4.addVertexWithUV(var3.method_59(), 0.0, var36 + var39, (double)(var19 + var42 + var33), (double)(var19 + (float)128));
               var4.addVertexWithUV(var3.method_59(), 0.0, var36, (double)(var19 + var33), (double)(var19 + (float)128));
               var36++;
            }
         }

         var20 = Math.max((double)MathHelper.floor_double(var9 - var5), var3.method_59());
         var22 = Math.min((double)MathHelper.ceiling_double_int(var9 + var5), var3.method_54());
         if (var13 > var3.method_53() - var5) {
            float var34 = 0.0F;

            for (double var37 = var20; var37 < var22; var34 += 1.5882353F * 0.31481484F) {
               double var40 = Math.min(1.0, var22 - var37);
               float var43 = (float)var40 * 0.3115942F * 1.6046512F;
               var4.addVertexWithUV(var37, (double)256, var3.method_53(), (double)(var19 + var34), (double)(var19 + 0.0F));
               var4.addVertexWithUV(var37 + var40, (double)256, var3.method_53(), (double)(var19 + var43 + var34), (double)(var19 + 0.0F));
               var4.addVertexWithUV(var37 + var40, 0.0, var3.method_53(), (double)(var19 + var43 + var34), (double)(var19 + (float)128));
               var4.addVertexWithUV(var37, 0.0, var3.method_53(), (double)(var19 + var34), (double)(var19 + (float)128));
               var37++;
            }
         }

         if (var13 < var3.method_57() + var5) {
            float var35 = 0.0F;

            for (double var38 = var20; var38 < var22; var35 += 2.2820513F * 0.21910112F) {
               double var41 = Math.min(1.0, var22 - var38);
               float var44 = (float)var41 * 1.6071428F * 0.31111112F;
               var4.addVertexWithUV(var38, (double)256, var3.method_57(), (double)(var19 + var35), (double)(var19 + 0.0F));
               var4.addVertexWithUV(var38 + var41, (double)256, var3.method_57(), (double)(var19 + var44 + var35), (double)(var19 + 0.0F));
               var4.addVertexWithUV(var38 + var41, 0.0, var3.method_57(), (double)(var19 + var44 + var35), (double)(var19 + (float)128));
               var4.addVertexWithUV(var38, 0.0, var3.method_57(), (double)(var19 + var35), (double)(var19 + (float)128));
               var38++;
            }
         }

         var4.draw();
         GL11.glTranslated(0.0, 0.0, 0.0);
         GL11.glEnable(2884);
         GL11.glDisable(3008);
         GL11.glPolygonOffset(0.0F, 0.0F);
         GL11.glDisable(32823);
         GL11.glEnable(3008);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
         GL11.glDepthMask(true);
      }
   }

   public static CheatBreaker getCheatbreaker(WorldBorderManager cBWorldBorder) {
      return cBWorldBorder.cheatbreaker;
   }
}
