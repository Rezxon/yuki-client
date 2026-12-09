package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.util.MathHelper;

/**
 * Render-only first-person POV projection for {@link ClassicPotAnimationModule}.
 *
 * Instead of nudging the potion's world-space position (which gets outrun by
 * Speed II sprinting), the visual render position is rebuilt every frame from
 * the LOCAL PLAYER'S INTERPOLATED CAMERA:
 *   camera eye position + forward * depth + right * screenX + up * screenY
 *
 * This keeps the bottle locked into the player's view frustum for its whole
 * flight, so it visibly arcs across the screen no matter how fast the player
 * is moving.
 *
 * NO entity coordinates, hitboxes, collision, splash physics or packets are
 * changed. Only the GL translate (and a small visual scale) inside the render
 * pass is affected.
 */
public final class ClassicPotRender {

   /** Seconds-ish of flight used to normalise the visible arc (16 ticks). */
   private static final float ARC_TICKS = 16.0F;

   private ClassicPotRender() {
   }

   public static boolean active() {
      try {
         if (ClientRef.cb == null || ClientRef.cb.getModuleManager() == null) return false;
         ClassicPotAnimationModule m = ClientRef.cb.getModuleManager().classicPotAnimation;
         return m != null && m.isIsEditable() && (Boolean) ClassicPotAnimationModule.enabled.getValue();
      } catch (Throwable ignored) {
         return false;
      }
   }

   /** Raw slider value, 0..100 percent. */
   public static float pointOfView() {
      try {
         Object v = ClassicPotAnimationModule.pointOfView.getValue();
         if (v instanceof Number) return MathHelper.clamp_float(((Number) v).floatValue(), 0.0F, 100.0F);
      } catch (Throwable ignored) {}
      return 85.0F;
   }

   /** Secondary visual-lead value, only used to push the POV depth slightly further. */
   public static float leadMs() {
      try {
         Object v = ClassicPotAnimationModule.visualLeadMs.getValue();
         if (v instanceof Number) return MathHelper.clamp_float(((Number) v).floatValue(), 0.0F, 150.0F);
      } catch (Throwable ignored) {}
      return 60.0F;
   }

   /** Makes the bottle unmistakable at high POV values. Visual scale only. */
   public static float povScale(Entity entity) {
      if (!shouldTrack(entity)) return 1.0F;
      return 1.0F + 0.35F * (pointOfView() / 100.0F);
   }

   private static boolean selfOnly() {
      try {
         Object v = ClassicPotAnimationModule.mode.getValue();
         return "Self Only".equals(String.valueOf(v));
      } catch (Throwable ignored) {
         return true;
      }
   }

   private static boolean shouldTrack(Entity entity) {
      if (!active() || !(entity instanceof EntityPotion)) return false;
      if (pointOfView() <= 0.0F) return false;

      EntityPotion potion = (EntityPotion) entity;
      if (selfOnly()) {
         EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
         if (player == null) return false;

         Entity thrower = potion.getThrower();
         if (thrower != null) {
            return thrower == player;
         }

         // On 1.7.10 multiplayer servers getThrower() is commonly null on the
         // client. Never filter those out - fall back to a proximity + freshness
         // check so a potion thrown right next to us is still projected.
         double dx = potion.posX - player.posX;
         double dy = potion.posY - player.posY;
         double dz = potion.posZ - player.posZ;
         return dx * dx + dy * dy + dz * dz < 36.0D && potion.ticksExisted < 40;
      }
      return true;
   }

   /**
    * Computes the target visual position for a potion in WORLD space.
    *
    * IMPORTANT: 1.7.10's {@code RenderManager} passes {@code entityPos - renderPos}
    * into {@code doRender}, so the caller MUST subtract {@code RenderManager.renderPosX/Y/Z}
    * before handing these values to {@code glTranslatef}. Passing world coords
    * directly draws the sprite miles away from the camera (invisible).
    *
    * @return {worldX, worldY, worldZ}, or null when the caller should use the
    *         vanilla render-relative position.
    */
   public static double[] getVisualPosition(Entity entity, float partialTicks) {
      if (!shouldTrack(entity)) return null;

      EntityPotion potion = (EntityPotion) entity;
      EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
      if (player == null) return null;

      float pov = pointOfView() / 100.0F;
      if (pov <= 0.0F) return null;

      // ---- vanilla interpolated world position (the fallback / lerp source) ----
      double vanillaX = potion.prevPosX + (potion.posX - potion.prevPosX) * (double) partialTicks;
      double vanillaY = potion.prevPosY + (potion.posY - potion.prevPosY) * (double) partialTicks;
      double vanillaZ = potion.prevPosZ + (potion.posZ - potion.prevPosZ) * (double) partialTicks;

      // ---- interpolated camera eye position ----
      double camX = player.prevPosX + (player.posX - player.prevPosX) * (double) partialTicks;
      double camY = player.prevPosY + (player.posY - player.prevPosY) * (double) partialTicks
            + (double) player.getEyeHeight();
      double camZ = player.prevPosZ + (player.posZ - player.prevPosZ) * (double) partialTicks;

      // ---- interpolated view angles (Minecraft convention: yaw 0 -> -Z) ----
      float yaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * partialTicks;
      float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks;
      float yawRad = yaw * 0.017453292F;
      float pitchRad = pitch * 0.017453292F;
      float cy = MathHelper.cos(yawRad), sy = MathHelper.sin(yawRad);
      float cp = MathHelper.cos(pitchRad), sp = MathHelper.sin(pitchRad);

      // Minecraft 1.7.10 yaw convention (verified against EntityThrowable's
      // throw velocity): yaw 0 = +Z/South, 90 = -X/West, 180 = -Z/North,
      // -90 = +X/East. The X/Z sign pair MUST match exactly or the projection
      // only works on the East/West axis.
      //
      // forward = (-sin(yaw)cos(pitch), -sin(pitch), +cos(yaw)cos(pitch))
      double fx = -sy * cp;
      double fy = -sp;
      double fz = cy * cp;
      // horizontal right: perpendicular to forward on the XZ plane
      double rx = cy;
      double rz = sy;
      // camera up = forward x right (exact orthonormal basis)
      double ux = fy * rz;
      double uy = fz * rx - fx * rz;
      double uz = -fy * rx;

      // ---- flight progress -> smooth screen-space arc ----
      float age = (float) potion.ticksExisted + partialTicks;
      float u = MathHelper.clamp_float(age / ARC_TICKS, 0.0F, 1.0F);
      float arc = MathHelper.sin(u * 3.1415927F);

      // Starts low-left, rises through the centre, drops low-right.
      double screenX = -0.55 + u * 1.10;
      double screenY = -0.30 + arc * 0.85 - u * 0.60;

      // Depth ahead of the camera. Higher Visual Lead pushes it out a touch.
      double depth = 2.35 + u * 0.75 + ((double) leadMs() / 150.0D) * 0.35;

      // Camera-relative POV position - this moves WITH the player, so Speed II
      // sprinting can never outrun it or leave it behind the camera.
      double povX = camX + fx * depth + rx * screenX + ux * screenY;
      double povY = camY + fy * depth + uy * screenY;
      double povZ = camZ + fz * depth + rz * screenX + uz * screenY;

      // ---- 0% = pure vanilla, 100% = pure POV ----
      double renderX = vanillaX + (povX - vanillaX) * pov;
      double renderY = vanillaY + (povY - vanillaY) * pov;
      double renderZ = vanillaZ + (povZ - vanillaZ) * pov;

      // ---- never clip into the floor ----
      if (potion.worldObj != null) {
         int bx = MathHelper.floor_double(renderX);
         int bz = MathHelper.floor_double(renderZ);
         int by = MathHelper.floor_double(renderY);
         for (int y = by; y > by - 12; y--) {
            if (potion.worldObj.a_(bx, y, bz).getMaterial().isSolid()) {
               double floor = (double) y + 1.22D;
               if (renderY < floor) renderY = floor;
               break;
            }
         }
      }

      // Bypass frustum culling for this client-side entity so a close bottle is
      // never culled. Render-only flag - no coordinates/hitbox/packets touched.
      potion.ignoreFrustumCheck = true;

      return new double[]{renderX, renderY, renderZ};
   }
}
