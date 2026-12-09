package net.minecraft.client.renderer;

import com.cheatbreaker.client.custom.HudCache;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import org.lwjgl.opengl.ARBFramebufferObject;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.ARBVertexShader;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.EXTBlendFuncSeparate;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

public class OpenGlHelper {
   public static boolean openGL21;
   public static int defaultTexUnit;
   public static int lightmapTexUnit;
   public static boolean field_153197_d;
   public static int field_153198_e;
   public static int field_153199_f;
   public static int field_153200_g;
   public static int field_153201_h;
   public static int field_153202_i;
   public static int field_153203_j;
   public static int field_153204_k;
   public static int field_153205_l;
   public static int field_153206_m;
   private static int field_153212_w;
   public static boolean framebufferSupported;
   private static boolean field_153213_x;
   private static boolean field_153214_y;
   public static int GL_LINK_STATUS;
   public static int GL_LINK_STATUS_2;
   public static int GL_VERTEX_SHADER;
   public static int GL_VERTEX_SHADER_2;
   public static boolean anisotropicFilteringSupported;
   public static int anisotropicFilteringMax;
   private static boolean field_153215_z;
   private static boolean openGL14;
   public static boolean field_153211_u;
   public static boolean shadersSupported;
   private static String field_153196_B = "";
   public static float lastBrightnessX_2 = 0.0F;
   public static float lastBrightnessY_2 = 0.0F;

   public static void initializeTextures() {
      Config.initDisplay();
      ContextCapabilities var0 = GLContext.getCapabilities();
      field_153215_z = var0.GL_ARB_multitexture && !var0.OpenGL13;
      if (field_153215_z) {
         field_153196_B = field_153196_B + "Using multitexturing ARB.\n";
         defaultTexUnit = 33984;
         lightmapTexUnit = 33985;
      } else {
         field_153196_B = field_153196_B + "Using GL 1.3 multitexturing.\n";
         defaultTexUnit = 33984;
         lightmapTexUnit = 33985;
      }

      field_153211_u = var0.GL_EXT_blend_func_separate && !var0.OpenGL14;
      openGL14 = var0.OpenGL14 || var0.GL_EXT_blend_func_separate;
      framebufferSupported = openGL14 && (var0.GL_ARB_framebuffer_object || var0.GL_EXT_framebuffer_object || var0.OpenGL30);
      if (framebufferSupported) {
         field_153196_B = field_153196_B + "Using framebuffer objects because ";
         if (var0.OpenGL30) {
            field_153196_B = field_153196_B + "OpenGL 3.0 is supported and separate blending is supported.\n";
            field_153212_w = 0;
            field_153198_e = 36160;
            field_153199_f = 36161;
            field_153200_g = 36064;
            field_153201_h = 36096;
            field_153202_i = 36053;
            field_153203_j = 36054;
            field_153204_k = 36055;
            field_153205_l = 36059;
            field_153206_m = 36060;
         } else if (var0.GL_ARB_framebuffer_object) {
            field_153196_B = field_153196_B + "ARB_framebuffer_object is supported and separate blending is supported.\n";
            field_153212_w = 1;
            field_153198_e = 36160;
            field_153199_f = 36161;
            field_153200_g = 36064;
            field_153201_h = 36096;
            field_153202_i = 36053;
            field_153204_k = 36055;
            field_153203_j = 36054;
            field_153205_l = 36059;
            field_153206_m = 36060;
         } else if (var0.GL_EXT_framebuffer_object) {
            field_153196_B = field_153196_B + "EXT_framebuffer_object is supported.\n";
            field_153212_w = 2;
            field_153198_e = 36160;
            field_153199_f = 36161;
            field_153200_g = 36064;
            field_153201_h = 36096;
            field_153202_i = 36053;
            field_153204_k = 36055;
            field_153203_j = 36054;
            field_153205_l = 36059;
            field_153206_m = 36060;
         }
      } else {
         field_153196_B = field_153196_B + "Not using framebuffer objects because ";
         field_153196_B = field_153196_B + "OpenGL 1.4 is " + (var0.OpenGL14 ? "" : "not ") + "supported, ";
         field_153196_B = field_153196_B + "EXT_blend_func_separate is " + (var0.GL_EXT_blend_func_separate ? "" : "not ") + "supported, ";
         field_153196_B = field_153196_B + "OpenGL 3.0 is " + (var0.OpenGL30 ? "" : "not ") + "supported, ";
         field_153196_B = field_153196_B + "ARB_framebuffer_object is " + (var0.GL_ARB_framebuffer_object ? "" : "not ") + "supported, and ";
         field_153196_B = field_153196_B + "EXT_framebuffer_object is " + (var0.GL_EXT_framebuffer_object ? "" : "not ") + "supported.\n";
      }

      anisotropicFilteringSupported = var0.GL_EXT_texture_filter_anisotropic;
      anisotropicFilteringMax = (int)(anisotropicFilteringSupported ? GL11.glGetFloat(34047) : 0.0F);
      field_153196_B = field_153196_B + "Anisotropic filtering is " + (anisotropicFilteringSupported ? "" : "not ") + "supported";
      if (anisotropicFilteringSupported) {
         field_153196_B = field_153196_B + " and maximum anisotropy is " + anisotropicFilteringMax + ".\n";
      } else {
         field_153196_B = field_153196_B + ".\n";
      }

      GameSettings.Options.ANISOTROPIC_FILTERING.setValueMax((float)anisotropicFilteringMax);
      openGL21 = var0.OpenGL21;
      field_153213_x = openGL21 || var0.GL_ARB_vertex_shader && var0.GL_ARB_fragment_shader && var0.GL_ARB_shader_objects;
      field_153196_B = field_153196_B + "Shaders are " + (field_153213_x ? "" : "not ") + "available because ";
      if (field_153213_x) {
         if (var0.OpenGL21) {
            field_153196_B = field_153196_B + "OpenGL 2.1 is supported.\n";
            field_153214_y = false;
            GL_LINK_STATUS = 35714;
            GL_LINK_STATUS_2 = 35713;
            GL_VERTEX_SHADER = 35633;
            GL_VERTEX_SHADER_2 = 35632;
         } else {
            field_153196_B = field_153196_B + "ARB_shader_objects, ARB_vertex_shader, and ARB_fragment_shader are supported.\n";
            field_153214_y = true;
            GL_LINK_STATUS = 35714;
            GL_LINK_STATUS_2 = 35713;
            GL_VERTEX_SHADER = 35633;
            GL_VERTEX_SHADER_2 = 35632;
         }
      } else {
         field_153196_B = field_153196_B + "OpenGL 2.1 is " + (var0.OpenGL21 ? "" : "not ") + "supported, ";
         field_153196_B = field_153196_B + "ARB_shader_objects is " + (var0.GL_ARB_shader_objects ? "" : "not ") + "supported, ";
         field_153196_B = field_153196_B + "ARB_vertex_shader is " + (var0.GL_ARB_vertex_shader ? "" : "not ") + "supported, and ";
         field_153196_B = field_153196_B + "ARB_fragment_shader is " + (var0.GL_ARB_fragment_shader ? "" : "not ") + "supported.\n";
      }

      shadersSupported = framebufferSupported && field_153213_x;
      field_153197_d = GL11.glGetString(7936).toLowerCase().contains("nvidia");
   }

   public static boolean func_153193_b() {
      return shadersSupported;
   }

   public static String func_153172_c() {
      return field_153196_B;
   }

   public static int glGetProgrami(int var0, int var1) {
      return field_153214_y ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetProgrami(var0, var1);
   }

   public static void glAttachShader(int var0, int var1) {
      if (field_153214_y) {
         ARBShaderObjects.glAttachObjectARB(var0, var1);
      } else {
         GL20.glAttachShader(var0, var1);
      }
   }

   public static void glDeleteShader(int var0) {
      if (field_153214_y) {
         ARBShaderObjects.glDeleteObjectARB(var0);
      } else {
         GL20.glDeleteShader(var0);
      }
   }

   public static int glCreateShader(int var0) {
      return field_153214_y ? ARBShaderObjects.glCreateShaderObjectARB(var0) : GL20.glCreateShader(var0);
   }

   public static void glShaderSource(int var0, ByteBuffer var1) {
      if (field_153214_y) {
         ARBShaderObjects.glShaderSourceARB(var0, var1);
      } else {
         GL20.glShaderSource(var0, var1);
      }
   }

   public static void glCompileShader(int var0) {
      if (field_153214_y) {
         ARBShaderObjects.glCompileShaderARB(var0);
      } else {
         GL20.glCompileShader(var0);
      }
   }

   public static int glGetShaderi(int var0, int var1) {
      return field_153214_y ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetShaderi(var0, var1);
   }

   public static String glGetShaderInfoLog(int var0, int var1) {
      return field_153214_y ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetShaderInfoLog(var0, var1);
   }

   public static String glGetProgramInfoLog(int var0, int var1) {
      return field_153214_y ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetProgramInfoLog(var0, var1);
   }

   public static void glUseProgram(int var0) {
      if (field_153214_y) {
         ARBShaderObjects.glUseProgramObjectARB(var0);
      } else {
         GL20.glUseProgram(var0);
      }
   }

   public static int glCreateProgram() {
      return field_153214_y ? ARBShaderObjects.glCreateProgramObjectARB() : GL20.glCreateProgram();
   }

   public static void glDeleteProgram(int var0) {
      if (field_153214_y) {
         ARBShaderObjects.glDeleteObjectARB(var0);
      } else {
         GL20.glDeleteProgram(var0);
      }
   }

   public static void glLinkProgram(int var0) {
      if (field_153214_y) {
         ARBShaderObjects.glLinkProgramARB(var0);
      } else {
         GL20.glLinkProgram(var0);
      }
   }

   public static int glGetUniformLocation(int var0, CharSequence var1) {
      return field_153214_y ? ARBShaderObjects.glGetUniformLocationARB(var0, var1) : GL20.glGetUniformLocation(var0, var1);
   }

   public static void glUniform1(int var0, IntBuffer var1) {
      if (field_153214_y) {
         ARBShaderObjects.glUniform1ARB(var0, var1);
      } else {
         GL20.glUniform1(var0, var1);
      }
   }

   public static void glUniform1i(int var0, int var1) {
      if (field_153214_y) {
         ARBShaderObjects.glUniform1iARB(var0, var1);
      } else {
         GL20.glUniform1i(var0, var1);
      }
   }

   public static void glUniform1(int var0, FloatBuffer var1) {
      if (field_153214_y) {
         ARBShaderObjects.glUniform1ARB(var0, var1);
      } else {
         GL20.glUniform1(var0, var1);
      }
   }

   public static void glUniform2(int var0, IntBuffer var1) {
      if (field_153214_y) {
         ARBShaderObjects.glUniform2ARB(var0, var1);
      } else {
         GL20.glUniform2(var0, var1);
      }
   }

   public static void glUniform2(int var0, FloatBuffer var1) {
      if (field_153214_y) {
         ARBShaderObjects.glUniform2ARB(var0, var1);
      } else {
         GL20.glUniform2(var0, var1);
      }
   }

   public static void glUniform3(int var0, IntBuffer var1) {
      if (field_153214_y) {
         ARBShaderObjects.glUniform3ARB(var0, var1);
      } else {
         GL20.glUniform3(var0, var1);
      }
   }

   public static void glUniform3(int var0, FloatBuffer var1) {
      if (field_153214_y) {
         ARBShaderObjects.glUniform3ARB(var0, var1);
      } else {
         GL20.glUniform3(var0, var1);
      }
   }

   public static void glUniform4(int var0, IntBuffer var1) {
      if (field_153214_y) {
         ARBShaderObjects.glUniform4ARB(var0, var1);
      } else {
         GL20.glUniform4(var0, var1);
      }
   }

   public static void glUniform4(int var0, FloatBuffer var1) {
      if (field_153214_y) {
         ARBShaderObjects.glUniform4ARB(var0, var1);
      } else {
         GL20.glUniform4(var0, var1);
      }
   }

   public static void glUniformMatrix2(int var0, boolean var1, FloatBuffer var2) {
      if (field_153214_y) {
         ARBShaderObjects.glUniformMatrix2ARB(var0, var1, var2);
      } else {
         GL20.glUniformMatrix2(var0, var1, var2);
      }
   }

   public static void glUniformMatrix3(int var0, boolean var1, FloatBuffer var2) {
      if (field_153214_y) {
         ARBShaderObjects.glUniformMatrix3ARB(var0, var1, var2);
      } else {
         GL20.glUniformMatrix3(var0, var1, var2);
      }
   }

   public static void glUniformMatrix4(int var0, boolean var1, FloatBuffer var2) {
      if (field_153214_y) {
         ARBShaderObjects.glUniformMatrix4ARB(var0, var1, var2);
      } else {
         GL20.glUniformMatrix4(var0, var1, var2);
      }
   }

   public static int glGetAttribLocation(int var0, CharSequence var1) {
      return field_153214_y ? ARBVertexShader.glGetAttribLocationARB(var0, var1) : GL20.glGetAttribLocation(var0, var1);
   }

   public static void func_153171_g(int par1, int par2) {
      if (framebufferSupported) {
         switch (field_153212_w) {
            case 0:
               GL30.glBindFramebuffer(par1, par2);
               break;
            case 1:
               ARBFramebufferObject.glBindFramebuffer(par1, par2);
               break;
            case 2:
               EXTFramebufferObject.glBindFramebufferEXT(par1, par2);
         }
      }
   }

   public static void func_153176_h(int par1, int par2) {
      if (framebufferSupported) {
         switch (field_153212_w) {
            case 0:
               GL30.glBindRenderbuffer(par1, par2);
               break;
            case 1:
               ARBFramebufferObject.glBindRenderbuffer(par1, par2);
               break;
            case 2:
               EXTFramebufferObject.glBindRenderbufferEXT(par1, par2);
         }
      }
   }

   public static void func_153184_g(int par1) {
      if (framebufferSupported) {
         switch (field_153212_w) {
            case 0:
               GL30.glDeleteRenderbuffers(par1);
               break;
            case 1:
               ARBFramebufferObject.glDeleteRenderbuffers(par1);
               break;
            case 2:
               EXTFramebufferObject.glDeleteRenderbuffersEXT(par1);
         }
      }
   }

   public static void func_153174_h(int par1) {
      if (framebufferSupported) {
         switch (field_153212_w) {
            case 0:
               GL30.glDeleteFramebuffers(par1);
               break;
            case 1:
               ARBFramebufferObject.glDeleteFramebuffers(par1);
               break;
            case 2:
               EXTFramebufferObject.glDeleteFramebuffersEXT(par1);
         }
      }
   }

   public static int func_153165_e() {
      if (!framebufferSupported) {
         return -1;
      } else {
         switch (field_153212_w) {
            case 0:
               return GL30.glGenFramebuffers();
            case 1:
               return ARBFramebufferObject.glGenFramebuffers();
            case 2:
               return EXTFramebufferObject.glGenFramebuffersEXT();
            default:
               return -1;
         }
      }
   }

   public static int func_153185_f() {
      if (!framebufferSupported) {
         return -1;
      } else {
         switch (field_153212_w) {
            case 0:
               return GL30.glGenRenderbuffers();
            case 1:
               return ARBFramebufferObject.glGenRenderbuffers();
            case 2:
               return EXTFramebufferObject.glGenRenderbuffersEXT();
            default:
               return -1;
         }
      }
   }

   public static void func_153186_a(int par1, int par2, int par3, int par4) {
      if (framebufferSupported) {
         switch (field_153212_w) {
            case 0:
               GL30.glRenderbufferStorage(par1, par2, par3, par4);
               break;
            case 1:
               ARBFramebufferObject.glRenderbufferStorage(par1, par2, par3, par4);
               break;
            case 2:
               EXTFramebufferObject.glRenderbufferStorageEXT(par1, par2, par3, par4);
         }
      }
   }

   public static void func_153190_b(int par1, int par2, int par3, int par4) {
      if (framebufferSupported) {
         switch (field_153212_w) {
            case 0:
               GL30.glFramebufferRenderbuffer(par1, par2, par3, par4);
               break;
            case 1:
               ARBFramebufferObject.glFramebufferRenderbuffer(par1, par2, par3, par4);
               break;
            case 2:
               EXTFramebufferObject.glFramebufferRenderbufferEXT(par1, par2, par3, par4);
         }
      }
   }

   public static int func_153167_i(int par1) {
      if (!framebufferSupported) {
         return -1;
      } else {
         switch (field_153212_w) {
            case 0:
               return GL30.glCheckFramebufferStatus(par1);
            case 1:
               return ARBFramebufferObject.glCheckFramebufferStatus(par1);
            case 2:
               return EXTFramebufferObject.glCheckFramebufferStatusEXT(par1);
            default:
               return -1;
         }
      }
   }

   public static void func_153188_a(int par1, int par2, int par3, int par4, int par5) {
      if (framebufferSupported) {
         switch (field_153212_w) {
            case 0:
               GL30.glFramebufferTexture2D(par1, par2, par3, par4, par5);
               break;
            case 1:
               ARBFramebufferObject.glFramebufferTexture2D(par1, par2, par3, par4, par5);
               break;
            case 2:
               EXTFramebufferObject.glFramebufferTexture2DEXT(par1, par2, par3, par4, par5);
         }
      }
   }

   public static void setActiveTexture(int par0) {
      if (field_153215_z) {
         ARBMultitexture.glActiveTextureARB(par0);
      } else {
         GL13.glActiveTexture(par0);
      }
   }

   public static void setClientActiveTexture(int par0) {
      if (field_153215_z) {
         ARBMultitexture.glClientActiveTextureARB(par0);
      } else {
         GL13.glClientActiveTexture(par0);
      }
   }

   public static void setLightmapTextureCoords(int par0, float par1, float par2) {
      if (field_153215_z) {
         ARBMultitexture.glMultiTexCoord2fARB(par0, par1, par2);
      } else {
         GL13.glMultiTexCoord2f(par0, par1, par2);
      }

      if (par0 == lightmapTexUnit) {
         lastBrightnessX_2 = par1;
         lastBrightnessY_2 = par2;
      }
   }

   public static void glBlendFunc(int par1, int par2, int par3, int par4) {
      if (openGL14) {
         if (field_153211_u) {
            EXTBlendFuncSeparate.glBlendFuncSeparateEXT(par1, par2, par3, par4);
         } else {
            GL14.glBlendFuncSeparate(par1, par2, par3, par4);
         }
      } else {
         HudCache.glBlendFunc(par1, par2);
      }
   }

   public static boolean isFramebufferEnabled() {
      return framebufferSupported && Minecraft.getMinecraft().gameSettings.fboEnable;
   }
}
