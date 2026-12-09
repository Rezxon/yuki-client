package net.minecraft.client.renderer;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderHelper {
   private static FloatBuffer colorBuffer = GLAllocation.createDirectFloatBuffer(16);
   private static final Vec3 field_82884_b = Vec3.createVectorHelper(0.19512194F * 1.0250000534579178, 1.0, -0.3999999931880406 * 1.75).normalize();
   private static final Vec3 field_82885_c = Vec3.createVectorHelper(1.2608696F * -0.15862068484640313, 1.0, 4.5 * 0.15555555290646023).normalize();

   public static void disableStandardItemLighting() {
      GL11.glDisable(2896);
      GL11.glDisable(16384);
      GL11.glDisable(16385);
      GL11.glDisable(2903);
   }

   public static void enableStandardItemLighting() {
      GL11.glEnable(2896);
      GL11.glEnable(16384);
      GL11.glEnable(16385);
      GL11.glEnable(2903);
      GL11.glColorMaterial(1032, 5634);
      float var0 = 1.1219512F * 0.35652176F;
      float var1 = 0.6619718F * 0.90638304F;
      float var2 = 0.0F;
      GL11.glLight(16384, 4611, setColorBuffer(field_82884_b.xCoord, field_82884_b.yCoord, field_82884_b.zCoord, 0.0));
      GL11.glLight(16384, 4609, setColorBuffer(var1, var1, var1, 1.0F));
      GL11.glLight(16384, 4608, setColorBuffer(0.0F, 0.0F, 0.0F, 1.0F));
      GL11.glLight(16384, 4610, setColorBuffer(var2, var2, var2, 1.0F));
      GL11.glLight(16385, 4611, setColorBuffer(field_82885_c.xCoord, field_82885_c.yCoord, field_82885_c.zCoord, 0.0));
      GL11.glLight(16385, 4609, setColorBuffer(var1, var1, var1, 1.0F));
      GL11.glLight(16385, 4608, setColorBuffer(0.0F, 0.0F, 0.0F, 1.0F));
      GL11.glLight(16385, 4610, setColorBuffer(var2, var2, var2, 1.0F));
      GL11.glShadeModel(7424);
      GL11.glLightModel(2899, setColorBuffer(var0, var0, var0, 1.0F));
   }

   private static FloatBuffer setColorBuffer(double par1, double par2, double par3, double par4) {
      return setColorBuffer((float)par1, (float)par2, (float)par3, (float)par4);
   }

   private static FloatBuffer setColorBuffer(float par1, float par2, float par3, float par4) {
      ((Buffer)colorBuffer).clear();
      colorBuffer.put(par1).put(par2).put(par3).put(par4);
      ((Buffer)colorBuffer).flip();
      return colorBuffer;
   }

   public static void enableGUIStandardItemLighting() {
      GL11.glPushMatrix();
      GL11.glRotatef((float)-30, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef((float)165, 1.0F, 0.0F, 0.0F);
      enableStandardItemLighting();
      GL11.glPopMatrix();
   }
}
