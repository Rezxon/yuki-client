package net.minecraft.src;

import java.util.Properties;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

public class CustomSkyLayer {
   public String source = null;
   private int startFadeIn = -1;
   private int endFadeIn = -1;
   private int startFadeOut = -1;
   private int endFadeOut = -1;
   private int blend = 1;
   private boolean rotate = false;
   private float speed = 1.0F;
   private float[] axis;
   public int textureId;
   public static final float[] DEFAULT_AXIS = new float[]{1.0F, 0.0F, 0.0F};

   public CustomSkyLayer(Properties props, String defSource) {
      this.axis = DEFAULT_AXIS;
      this.textureId = -1;
      this.source = props.getProperty("source", defSource);
      this.startFadeIn = this.parseTime(props.getProperty("startFadeIn"));
      this.endFadeIn = this.parseTime(props.getProperty("endFadeIn"));
      this.startFadeOut = this.parseTime(props.getProperty("startFadeOut"));
      this.endFadeOut = this.parseTime(props.getProperty("endFadeOut"));
      this.blend = Blender.parseBlend(props.getProperty("blend"));
      this.rotate = this.parseBoolean(props.getProperty("rotate"), true);
      this.speed = this.parseFloat(props.getProperty("speed"), 1.0F);
      this.axis = this.parseAxis(props.getProperty("axis"), DEFAULT_AXIS);
   }

   private int parseTime(String str) {
      if (str == null) {
         return -1;
      } else {
         String[] var2 = Config.tokenize(str, ":");
         if (var2.length != 2) {
            Config.warn("Invalid time: " + str);
            return -1;
         } else {
            String var3 = var2[0];
            String var4 = var2[1];
            int var5 = Config.parseInt(var3, -1);
            int var6 = Config.parseInt(var4, -1);
            if (var5 >= 0 && var5 <= 23 && var6 >= 0 && var6 <= 59) {
               var5 -= 6;
               if (var5 < 0) {
                  var5 += 24;
               }

               return var5 * 1000 + (int)((double)var6 / (double)60 * (double)1000);
            } else {
               Config.warn("Invalid time: " + str);
               return -1;
            }
         }
      }
   }

   private boolean parseBoolean(String str, boolean defVal) {
      if (str == null) {
         return defVal;
      } else if (str.toLowerCase().equals("true")) {
         return true;
      } else if (str.toLowerCase().equals("false")) {
         return false;
      } else {
         Config.warn("Unknown boolean: " + str);
         return defVal;
      }
   }

   private float parseFloat(String str, float defVal) {
      if (str == null) {
         return defVal;
      } else {
         float var3 = Config.parseFloat(str, (Float.MIN_VALUE) * 0.8125F);
         if (var3 == 0.2159091F * 7.0E-45F) {
            Config.warn("Invalid value: " + str);
            return defVal;
         } else {
            return var3;
         }
      }
   }

   private float[] parseAxis(String str, float[] defVal) {
      if (str == null) {
         return defVal;
      } else {
         String[] var3 = Config.tokenize(str, " ");
         if (var3.length != 3) {
            Config.warn("Invalid axis: " + str);
            return defVal;
         } else {
            float[] var4 = new float[3];

            for (int var5 = 0; var5 < var3.length; var5++) {
               var4[var5] = Config.parseFloat(var3[var5], 0.88F * (Float.MIN_VALUE));
               if (var4[var5] == 3.0E-45F * 0.42857143F) {
                  Config.warn("Invalid axis: " + str);
                  return defVal;
               }

               if (var4[var5] < (float)-1 || var4[var5] > 1.0F) {
                  Config.warn("Invalid axis values: " + str);
                  return defVal;
               }
            }

            float var9 = var4[0];
            float var6 = var4[1];
            float var7 = var4[2];
            if (var9 * var9 + var6 * var6 + var7 * var7 < 2.580645E-6F * 3.875F) {
               Config.warn("Invalid axis values: " + str);
               return defVal;
            } else {
               return new float[]{var7, var6, -var9};
            }
         }
      }
   }

   public boolean isValid(String path) {
      if (this.source == null) {
         Config.warn("No source texture: " + path);
         return false;
      } else {
         this.source = TextureUtils.fixResourcePath(this.source, TextureUtils.getBasePath(path));
         if (this.startFadeIn >= 0 && this.endFadeIn >= 0 && this.endFadeOut >= 0) {
            int var2 = this.normalizeTime(this.endFadeIn - this.startFadeIn);
            if (this.startFadeOut < 0) {
               this.startFadeOut = this.normalizeTime(this.endFadeOut - var2);
               if (this.timeBetween(this.startFadeOut, this.startFadeIn, this.endFadeIn)) {
                  this.startFadeOut = this.endFadeIn;
               }
            }

            int var3 = this.normalizeTime(this.startFadeOut - this.endFadeIn);
            int var4 = this.normalizeTime(this.endFadeOut - this.startFadeOut);
            int var5 = this.normalizeTime(this.startFadeIn - this.endFadeOut);
            int var6 = var2 + var3 + var4 + var5;
            if (var6 != 24000) {
               Config.warn("Invalid fadeIn/fadeOut times, sum is not 24h: " + var6);
               return false;
            } else if (this.speed < 0.0F) {
               Config.warn("Invalid speed: " + this.speed);
               return false;
            } else {
               return true;
            }
         } else {
            Config.warn("Invalid times, required are: startFadeIn, endFadeIn and endFadeOut.");
            return false;
         }
      }
   }

   private int normalizeTime(int timeMc) {
      while (timeMc >= 24000) {
         timeMc -= 24000;
      }

      while (timeMc < 0) {
         timeMc += 24000;
      }

      return timeMc;
   }

   public void render(int timeOfDay, float celestialAngle, float rainBrightness) {
      float var4 = rainBrightness * this.getFadeBrightness(timeOfDay);
      var4 = Config.limit(var4, 0.0F, 1.0F);
      if (var4 >= 9.888889E-4F * 0.101123594F) {
         GL11.glBindTexture(3553, this.textureId);
         Blender.setupBlend(this.blend, var4);
         GL11.glPushMatrix();
         if (this.rotate) {
            GL11.glRotatef(celestialAngle * (float)360 * this.speed, this.axis[0], this.axis[1], this.axis[2]);
         }

         Tessellator var5 = Tessellator.instance;
         GL11.glRotatef((float)90, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef((float)-90, 0.0F, 0.0F, 1.0F);
         this.renderSide(var5, 4);
         GL11.glPushMatrix();
         GL11.glRotatef((float)90, 1.0F, 0.0F, 0.0F);
         this.renderSide(var5, 1);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glRotatef((float)-90, 1.0F, 0.0F, 0.0F);
         this.renderSide(var5, 0);
         GL11.glPopMatrix();
         GL11.glRotatef((float)90, 0.0F, 0.0F, 1.0F);
         this.renderSide(var5, 5);
         GL11.glRotatef((float)90, 0.0F, 0.0F, 1.0F);
         this.renderSide(var5, 2);
         GL11.glRotatef((float)90, 0.0F, 0.0F, 1.0F);
         this.renderSide(var5, 3);
         GL11.glPopMatrix();
      }
   }

   private float getFadeBrightness(int timeOfDay) {
      if (this.timeBetween(timeOfDay, this.startFadeIn, this.endFadeIn)) {
         int var4 = this.normalizeTime(this.endFadeIn - this.startFadeIn);
         int var5 = this.normalizeTime(timeOfDay - this.startFadeIn);
         return (float)var5 / (float)var4;
      } else if (this.timeBetween(timeOfDay, this.endFadeIn, this.startFadeOut)) {
         return 1.0F;
      } else if (this.timeBetween(timeOfDay, this.startFadeOut, this.endFadeOut)) {
         int var2 = this.normalizeTime(this.endFadeOut - this.startFadeOut);
         int var3 = this.normalizeTime(timeOfDay - this.startFadeOut);
         return 1.0F - (float)var3 / (float)var2;
      } else {
         return 0.0F;
      }
   }

   private void renderSide(Tessellator tess, int side) {
      double var3 = (double)(side % 3) / (double)3;
      double var5 = (double)(side / 3) / (double)2;
      tess.startDrawingQuads();
      tess.addVertexWithUV((double)-70, (double)-70, (double)-70, var3, var5);
      tess.addVertexWithUV((double)-70, (double)-70, (double)70, var3, var5 + 0.7666666392485311 * 0.65217394F);
      tess.addVertexWithUV((double)70, (double)-70, (double)70, var3 + 0.9381443F * 0.3553113567077206, var5 + 0.4 * 1.25);
      tess.addVertexWithUV((double)70, (double)-70, (double)-70, var3 + 0.18589743504510123 * 1.7931035F, var5);
      tess.draw();
   }

   public boolean isActive(int timeOfDay) {
      return !this.timeBetween(timeOfDay, this.endFadeOut, this.startFadeIn);
   }

   private boolean timeBetween(int timeOfDay, int timeStart, int timeEnd) {
      return timeStart <= timeEnd ? timeOfDay >= timeStart && timeOfDay <= timeEnd : timeOfDay >= timeStart || timeOfDay <= timeEnd;
   }
}
