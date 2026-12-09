package com.cheatbreaker.client.ui.module;

import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.client.gui.ScaledResolution;

public class CBAnchorHelper {
   public static CBGuiAnchor getAnchor(float x, float y, ScaledResolution scaledResolution) {
      int var3 = scaledResolution.getScaledWidth();
      int var4 = scaledResolution.getScaledHeight();
      if (x < (float)(var3 / 3) && y < (float)(var4 / 3)) {
         return CBGuiAnchor.LEFT_TOP;
      } else if (x > (float)(var3 / 3 * 2) && y < (float)(var4 / 3)) {
         return CBGuiAnchor.RIGHT_TOP;
      } else if (y < (float)(var4 / 3)) {
         return CBGuiAnchor.MIDDLE_TOP;
      } else if (x < (float)(var3 / 3) && y < (float)(var4 / 3 * 2)) {
         return CBGuiAnchor.LEFT_MIDDLE;
      } else if (x > (float)(var3 / 3 * 2) && y < (float)(var4 / 3 * 2)) {
         return CBGuiAnchor.RIGHT_MIDDLE;
      } else if (y < (float)(var4 / 3 * 2)) {
         return CBGuiAnchor.MIDDLE_MIDDLE;
      } else if (x < (float)(var3 / 3)) {
         return CBGuiAnchor.LEFT_BOTTOM;
      } else if (x < (float)(var3 / 3 * 2)) {
         return x > (float)(var3 / 3 + var3 / 6) ? CBGuiAnchor.cBGuiAnchor2 : CBGuiAnchor.cBGuiAnchor;
      } else {
         return CBGuiAnchor.RIGHT_BOTTOM;
      }
   }

   public static float[] getPositions(float x, float y, ScaledResolution scaledResolution) {
      float var3 = (float)scaledResolution.getScaledWidth();
      float var4 = (float)scaledResolution.getScaledHeight();
      CBGuiAnchor var5 = getAnchor(x, y, scaledResolution);
      float var6 = 0.0F;
      float var7 = 0.0F;
      switch (var5) {
         case LEFT_TOP:
            var6 = 0.0F;
            var7 = 0.0F;
            break;
         case RIGHT_TOP:
            var6 = var3 / 3.0F * 2.0F;
            var7 = 0.0F;
            break;
         case MIDDLE_TOP:
            var6 = var3 / 3.0F;
            var7 = 0.0F;
            break;
         case LEFT_MIDDLE:
            var6 = 0.0F;
            var7 = var4 / 3.0F;
            break;
         case RIGHT_MIDDLE:
            var6 = var3 / 3.0F * 2.0F;
            var7 = var4 / 3.0F;
            break;
         case MIDDLE_MIDDLE:
            var6 = var3 / 3.0F;
            var7 = var4 / 3.0F;
            break;
         case LEFT_BOTTOM:
            var6 = 0.0F;
            var7 = var4 / 3.0F * 2.0F;
            break;
         case cBGuiAnchor2:
            var6 = var3 / 3.0F + var3 / 6.0F;
            var7 = var4 / 3.0F * 2.0F;
            break;
         case cBGuiAnchor:
            var6 = var3 / 3.0F;
            var7 = var4 / 3.0F * 2.0F;
            break;
         case RIGHT_BOTTOM:
            var6 = var3 / 3.0F * 2.0F;
            var7 = var4 / 3.0F * 2.0F;
      }

      return new float[]{var6, var7};
   }

   public static float[] getPositions(CBGuiAnchor anchor, ScaledResolution resolution, float x, float y, float scale) {
      float var5 = 0.0F;
      float var6 = 0.0F;
      x *= scale;
      y *= scale;
      switch (anchor) {
         case LEFT_TOP:
            var5 = 2.0F;
            var6 = 2.0F;
            break;
         case RIGHT_TOP:
            var5 = (float)resolution.getScaledWidth() - x - 2.0F;
            var6 = 2.0F;
            break;
         case MIDDLE_TOP:
            var5 = (float)(resolution.getScaledWidth() / 2) - x / 2.0F;
            var6 = 2.0F;
            break;
         case LEFT_MIDDLE:
            var5 = 2.0F;
            var6 = (float)(resolution.getScaledHeight() / 2) - y / 2.0F;
            break;
         case RIGHT_MIDDLE:
            var5 = (float)resolution.getScaledWidth() - x;
            var6 = (float)(resolution.getScaledHeight() / 2) - y / 2.0F;
            break;
         case MIDDLE_MIDDLE:
            var5 = (float)(resolution.getScaledWidth() / 2) - x / 2.0F;
            var6 = (float)(resolution.getScaledHeight() / 2) - y / 2.0F;
            break;
         case LEFT_BOTTOM:
            var6 = (float)resolution.getScaledHeight() - y - 2.0F;
            var5 = 2.0F;
            break;
         case cBGuiAnchor2:
            var5 = (float)(resolution.getScaledWidth() / 2);
            var6 = (float)resolution.getScaledHeight() - y - 2.0F;
            break;
         case cBGuiAnchor:
            var5 = (float)(resolution.getScaledWidth() / 2) - x;
            var6 = (float)resolution.getScaledHeight() - y - 2.0F;
            break;
         case RIGHT_BOTTOM:
            var5 = (float)resolution.getScaledWidth() - x;
            var6 = (float)resolution.getScaledHeight() - y;
      }

      return new float[]{var5, var6};
   }

   public static float[] getPositions(AbstractModule module, float x, float y, ScaledResolution scaledResolution) {
      float var4 = (float)scaledResolution.getScaledWidth();
      float var5 = (float)scaledResolution.getScaledHeight();
      CBGuiAnchor var6 = getAnchor(x, y, scaledResolution);
      float var7 = module.width * (Float)module.scale.getValue();
      float var8 = module.field_4 * (Float)module.scale.getValue();
      float var9 = 0.0F;
      float var10 = 0.0F;
      switch (var6) {
         case LEFT_TOP:
            var9 = var7 / 2.0F;
            var10 = var8 / 2.0F;
            break;
         case RIGHT_TOP:
            var9 = var4 / 3.0F - var7 / 2.0F;
            var10 = var8 / 2.0F;
            break;
         case MIDDLE_TOP:
            var9 = var4 / 6.0F;
            var10 = var8 / 2.0F;
            break;
         case LEFT_MIDDLE:
            var9 = var7 / 2.0F;
            var10 = var5 / 6.0F;
            break;
         case RIGHT_MIDDLE:
            var9 = var4 / 3.0F - var7 / 2.0F;
            var10 = var5 / 6.0F;
            break;
         case MIDDLE_MIDDLE:
            var9 = var4 / 6.0F;
            var10 = var5 / 6.0F;
            break;
         case LEFT_BOTTOM:
            var9 = var7 / 2.0F;
            var10 = var5 / 3.0F - var8 / 2.0F;
            break;
         case cBGuiAnchor2:
            var9 = var7 / 2.0F;
            var10 = var5 / 3.0F - var8 / 2.0F;
            break;
         case cBGuiAnchor:
            var9 = var4 / 6.0F - var7 / 2.0F;
            var10 = var5 / 3.0F - var8 / 2.0F;
            break;
         case RIGHT_BOTTOM:
            var9 = var4 / 3.0F - var7 / 2.0F;
            var10 = var5 / 3.0F - var8 / 2.0F;
      }

      return new float[]{var9, var10};
   }

   public static float[] getPositions(CBGuiAnchor cBGuiAnchor) {
      float var1 = 0.0F;
      float var2 = 0.0F;
      switch (cBGuiAnchor) {
         case RIGHT_MIDDLE:
            var1 = -2.0F;
            break;
         case MIDDLE_MIDDLE:
            var2 = -50.0F;
            var1 = 0.0F;
            break;
         case LEFT_BOTTOM:
            var1 = 2.0F;
            var2 = -34.0F;
      }

      return new float[]{var1, var2};
   }

   public static CBPositionEnum getVerticalPositionEnum(CBGuiAnchor cBGuiAnchor) {
      switch (cBGuiAnchor) {
         case LEFT_TOP:
         case RIGHT_TOP:
         case MIDDLE_TOP:
            return CBPositionEnum.TOP;
         case LEFT_MIDDLE:
         case RIGHT_MIDDLE:
         case MIDDLE_MIDDLE:
            return CBPositionEnum.CENTER;
         case LEFT_BOTTOM:
         case cBGuiAnchor2:
         case cBGuiAnchor:
         case RIGHT_BOTTOM:
            return CBPositionEnum.BOTTOM;
         default:
            return null;
      }
   }

   public static CBPositionEnum getHorizontalPositionEnum(CBGuiAnchor cBGuiAnchor) {
      switch (cBGuiAnchor) {
         case LEFT_TOP:
         case LEFT_MIDDLE:
         case LEFT_BOTTOM:
         case cBGuiAnchor2:
            return CBPositionEnum.LEFT;
         case RIGHT_TOP:
         case RIGHT_MIDDLE:
         case cBGuiAnchor:
         case RIGHT_BOTTOM:
            return CBPositionEnum.RIGHT;
         case MIDDLE_TOP:
         case MIDDLE_MIDDLE:
            return CBPositionEnum.CENTER;
         default:
            return null;
      }
   }
}
