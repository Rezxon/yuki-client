package net.minecraft.client.shader;

import com.google.common.collect.Maps;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Map;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.BufferUtils;

public class ShaderLoader {
   private final ShaderLoader.ShaderType shaderType;
   private final String shaderFilename;
   private int shader;
   private int shaderAttachCount = 0;

   private ShaderLoader(ShaderLoader.ShaderType par1, int par2, String par3) {
      this.shaderType = par1;
      this.shader = par2;
      this.shaderFilename = par3;
   }

   public void attachShader(ShaderManager manager) {
      this.shaderAttachCount++;
      OpenGlHelper.glAttachShader(manager.getProgram(), this.shader);
   }

   public void deleteShader(ShaderManager manager) {
      this.shaderAttachCount--;
      if (this.shaderAttachCount <= 0) {
         OpenGlHelper.glDeleteShader(this.shader);
         this.shaderType.getLoadedShaders().remove(this.shaderFilename);
      }
   }

   public String getShaderFilename() {
      return this.shaderFilename;
   }

   public static ShaderLoader loadShader(IResourceManager resourceManager, ShaderLoader.ShaderType type, String filename) throws IOException {
      ShaderLoader var3 = (ShaderLoader)type.getLoadedShaders().get(filename);
      if (var3 == null) {
         ResourceLocation var4 = new ResourceLocation("shaders/program/" + filename + type.getShaderExtension());
         BufferedInputStream var5 = new BufferedInputStream(resourceManager.getResource(var4).getInputStream());
         byte[] var6 = IOUtils.toByteArray(var5);
         ByteBuffer var7 = BufferUtils.createByteBuffer(var6.length);
         var7.put(var6);
         ((Buffer)var7).position(0);
         int var8 = OpenGlHelper.glCreateShader(type.getShaderMode());
         OpenGlHelper.glShaderSource(var8, var7);
         OpenGlHelper.glCompileShader(var8);
         if (OpenGlHelper.glGetShaderi(var8, OpenGlHelper.GL_LINK_STATUS_2) == 0) {
            String var9 = StringUtils.trim(OpenGlHelper.glGetShaderInfoLog(var8, 32768));
            JsonException var10 = new JsonException("Couldn't compile " + type.getShaderName() + " program: " + var9);
            var10.func_151381_b(var4.getResourcePath());
            throw var10;
         }

         var3 = new ShaderLoader(type, var8, filename);
         type.getLoadedShaders().put(filename, var3);
      }

      return var3;
   }

   public static enum ShaderType {
      VERTEX("VERTEX", 0, "vertex", ".vsh", OpenGlHelper.GL_VERTEX_SHADER),
      FRAGMENT("FRAGMENT", 1, "fragment", ".fsh", OpenGlHelper.GL_VERTEX_SHADER_2);

      private final String shaderName;
      private final String shaderExtension;
      private final int shaderMode;
      private final Map loadedShaders = Maps.newHashMap();
      private static final ShaderLoader.ShaderType[] $VALUES = new ShaderLoader.ShaderType[]{VERTEX, FRAGMENT};
      private static final ShaderLoader.ShaderType[] $VALUES_2 = new ShaderLoader.ShaderType[]{VERTEX, FRAGMENT};

      private ShaderType(String par3, int par4, String par5, String par6, int par7) {
         this.shaderName = par5;
         this.shaderExtension = par6;
         this.shaderMode = par7;
      }

      public String getShaderName() {
         return this.shaderName;
      }

      public String getShaderExtension() {
         return this.shaderExtension;
      }

      public int getShaderMode() {
         return this.shaderMode;
      }

      public Map getLoadedShaders() {
         return this.loadedShaders;
      }
   }
}
