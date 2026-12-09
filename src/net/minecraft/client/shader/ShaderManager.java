package net.minecraft.client.shader;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.util.JsonBlendingMode;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public class ShaderManager {
   private static final Logger logger = LogManager.getLogger();
   private static final ShaderDefault defaultShaderUniform = new ShaderDefault();
   private static ShaderManager staticShaderManager = null;
   private static int currentProgram = -1;
   private static boolean field_148000_e = true;
   private final Map shaderSamplers = Maps.newHashMap();
   private final List samplerNames = Lists.newArrayList();
   private final List shaderSamplerLocations = Lists.newArrayList();
   private final List shaderUniforms = Lists.newArrayList();
   private final List shaderUniformLocations = Lists.newArrayList();
   private final Map mappedShaderUniforms = Maps.newHashMap();
   private final int program;
   private final String programFilename;
   private final boolean useFaceCulling;
   private boolean isDirty;
   private final JsonBlendingMode field_148016_p;
   private final List field_148015_q;
   private final List field_148014_r;
   private final ShaderLoader vertexShaderLoader;
   private final ShaderLoader fragmentShaderLoader;

   public ShaderManager(IResourceManager par1, String par2) throws JsonException {
      JsonParser var3 = new JsonParser();
      ResourceLocation var4 = new ResourceLocation("shaders/program/" + par2 + ".json");
      this.programFilename = par2;
      InputStream var5 = null;

      try {
         var5 = par1.getResource(var4).getInputStream();
         JsonObject var6 = var3.parse(IOUtils.toString(var5, Charsets.UTF_8)).getAsJsonObject();
         String var29 = JsonUtils.getJsonObjectStringFieldValue(var6, "vertex");
         String var8 = JsonUtils.getJsonObjectStringFieldValue(var6, "fragment");
         JsonArray var9 = JsonUtils.getJsonObjectJsonArrayFieldOrDefault(var6, "samplers", (JsonArray)null);
         if (var9 != null) {
            int var10 = 0;

            for (JsonElement var12 : var9) {
               try {
                  this.parseSampler(var12);
               } catch (Exception var26) {
                  JsonException var14 = JsonException.func_151379_a(var26);
                  var14.func_151380_a("samplers[" + var10 + "]");
                  throw var14;
               }

               var10++;
            }
         }

         JsonArray var30 = JsonUtils.getJsonObjectJsonArrayFieldOrDefault(var6, "attributes", (JsonArray)null);
         if (var30 != null) {
            int var33 = 0;
            this.field_148015_q = Lists.newArrayListWithCapacity(var30.size());
            this.field_148014_r = Lists.newArrayListWithCapacity(var30.size());

            for (JsonElement var13 : var30) {
               try {
                  this.field_148014_r.add(JsonUtils.getJsonElementStringValue(var13, "attribute"));
               } catch (Exception var25) {
                  JsonException var15 = JsonException.func_151379_a(var25);
                  var15.func_151380_a("attributes[" + var33 + "]");
                  throw var15;
               }

               var33++;
            }
         } else {
            this.field_148015_q = null;
            this.field_148014_r = null;
         }

         JsonArray var34 = JsonUtils.getJsonObjectJsonArrayFieldOrDefault(var6, "uniforms", (JsonArray)null);
         if (var34 != null) {
            int var35 = 0;

            for (JsonElement var39 : var34) {
               try {
                  this.parseUniform(var39);
               } catch (Exception var24) {
                  JsonException var17 = JsonException.func_151379_a(var24);
                  var17.func_151380_a("uniforms[" + var35 + "]");
                  throw var17;
               }

               var35++;
            }
         }

         this.field_148016_p = JsonBlendingMode.func_148110_a(JsonUtils.getJsonObjectFieldOrDefault(var6, "blend", (JsonObject)null));
         this.useFaceCulling = JsonUtils.getJsonObjectBooleanFieldValueOrDefault(var6, "cull", true);
         this.vertexShaderLoader = ShaderLoader.loadShader(par1, ShaderLoader.ShaderType.VERTEX, var29);
         this.fragmentShaderLoader = ShaderLoader.loadShader(par1, ShaderLoader.ShaderType.FRAGMENT, var8);
         this.program = ShaderLinkHelper.getStaticShaderLinkHelper().createProgram();
         ShaderLinkHelper.getStaticShaderLinkHelper().linkProgram(this);
         this.setupUniforms();
         if (this.field_148014_r != null) {
            for (String var36 : (Iterable<String>)(Iterable)this.field_148014_r) {
               int var38 = OpenGlHelper.glGetAttribLocation(this.program, var36);
               this.field_148015_q.add(var38);
            }
         }
      } catch (Exception var27) {
         JsonException var7 = JsonException.func_151379_a(var27);
         var7.func_151381_b(var4.getResourcePath());
         throw var7;
      } finally {
         IOUtils.closeQuietly(var5);
      }

      this.markDirty();
   }

   public void deleteShader() {
      ShaderLinkHelper.getStaticShaderLinkHelper().deleteShader(this);
   }

   public void endShader() {
      OpenGlHelper.glUseProgram(0);
      currentProgram = -1;
      staticShaderManager = null;
      field_148000_e = true;

      for (int var1 = 0; var1 < this.shaderSamplerLocations.size(); var1++) {
         if (this.shaderSamplers.get(this.samplerNames.get(var1)) != null) {
            GL13.glActiveTexture(33984 + var1);
            GL11.glBindTexture(3553, 0);
         }
      }
   }

   public void useShader() {
      this.isDirty = false;
      staticShaderManager = this;
      this.field_148016_p.func_148109_a();
      if (this.program != currentProgram) {
         OpenGlHelper.glUseProgram(this.program);
         currentProgram = this.program;
      }

      if (field_148000_e != this.useFaceCulling) {
         field_148000_e = this.useFaceCulling;
         if (this.useFaceCulling) {
            GL11.glEnable(2884);
         } else {
            GL11.glDisable(2884);
         }
      }

      for (int var1 = 0; var1 < this.shaderSamplerLocations.size(); var1++) {
         if (this.shaderSamplers.get(this.samplerNames.get(var1)) != null) {
            GL13.glActiveTexture(33984 + var1);
            GL11.glEnable(3553);
            Object var2 = this.shaderSamplers.get(this.samplerNames.get(var1));
            int var3 = -1;
            if (var2 instanceof Framebuffer) {
               var3 = ((Framebuffer)var2).framebufferTexture;
            } else if (var2 instanceof ITextureObject) {
               var3 = ((ITextureObject)var2).getGlTextureId();
            } else if (var2 instanceof Integer) {
               var3 = (Integer)var2;
            }

            if (var3 != -1) {
               GL11.glBindTexture(3553, var3);
               OpenGlHelper.glUniform1i(OpenGlHelper.glGetUniformLocation(this.program, (CharSequence)this.samplerNames.get(var1)), var1);
            }
         }
      }

      for (ShaderUniform var5 : (Iterable<ShaderUniform>)(Iterable)this.shaderUniforms) {
         var5.upload();
      }
   }

   public void markDirty() {
      this.isDirty = true;
   }

   public ShaderUniform getShaderUniform(String var1) {
      return this.mappedShaderUniforms.containsKey(var1) ? (ShaderUniform)this.mappedShaderUniforms.get(var1) : null;
   }

   public ShaderUniform getShaderUniformOrDefault(String var1) {
      return (ShaderUniform)(this.mappedShaderUniforms.containsKey(var1) ? (ShaderUniform)this.mappedShaderUniforms.get(var1) : defaultShaderUniform);
   }

   private void setupUniforms() {
      int var1 = 0;

      for (int var4 = 0; var1 < this.samplerNames.size(); var4++) {
         String var2 = (String)this.samplerNames.get(var1);
         int var3 = OpenGlHelper.glGetUniformLocation(this.program, var2);
         if (var3 == -1) {
            logger.warn("Shader " + this.programFilename + "could not find sampler named " + var2 + " in the specified shader program.");
            this.shaderSamplers.remove(var2);
            this.samplerNames.remove(var4);
            var4--;
         } else {
            this.shaderSamplerLocations.add(var3);
         }

         var1++;
      }

      for (ShaderUniform var5 : (Iterable<ShaderUniform>)(Iterable)this.shaderUniforms) {
         String var6 = var5.getShaderName();
         int var7 = OpenGlHelper.glGetUniformLocation(this.program, var6);
         if (var7 == -1) {
            logger.warn("Could not find uniform named " + var6 + " in the specified shader program.");
         } else {
            this.shaderUniformLocations.add(var7);
            var5.setUniformLocation(var7);
            this.mappedShaderUniforms.put(var6, var5);
         }
      }
   }

   private void parseSampler(JsonElement var1) {
      JsonObject var2 = JsonUtils.getElementAsJsonObject(var1, "sampler");
      String var3 = JsonUtils.getJsonObjectStringFieldValue(var2, "name");
      if (!JsonUtils.jsonObjectFieldTypeIsString(var2, "file")) {
         this.shaderSamplers.put(var3, null);
         this.samplerNames.add(var3);
      } else {
         this.samplerNames.add(var3);
      }
   }

   public void addSamplerTexture(String var1, Object var2) {
      if (this.shaderSamplers.containsKey(var1)) {
         this.shaderSamplers.remove(var1);
      }

      this.shaderSamplers.put(var1, var2);
      this.markDirty();
   }

   private void parseUniform(JsonElement var1) throws JsonException {
      JsonObject var2 = JsonUtils.getElementAsJsonObject(var1, "uniform");
      String var3 = JsonUtils.getJsonObjectStringFieldValue(var2, "name");
      int var4 = ShaderUniform.parseType(JsonUtils.getJsonObjectStringFieldValue(var2, "type"));
      int var5 = JsonUtils.getJsonObjectIntegerFieldValue(var2, "count");
      float[] var6 = new float[Math.max(var5, 16)];
      JsonArray var7 = JsonUtils.getJsonObjectJsonArrayField(var2, "values");
      if (var7.size() != var5 && var7.size() > 1) {
         throw new JsonException("Invalid amount of values specified (expected " + var5 + ", found " + var7.size() + ")");
      } else {
         int var8 = 0;

         for (JsonElement var10 : var7) {
            try {
               var6[var8] = JsonUtils.getJsonElementFloatValue(var10, "value");
            } catch (Exception var13) {
               JsonException var12 = JsonException.func_151379_a(var13);
               var12.func_151380_a("values[" + var8 + "]");
               throw var12;
            }

            var8++;
         }

         if (var5 > 1 && var7.size() == 1) {
            while (var8 < var5) {
               var6[var8] = var6[0];
               var8++;
            }
         }

         int var14 = var5 > 1 && var5 <= 4 && var4 < 8 ? var5 - 1 : 0;
         ShaderUniform var15 = new ShaderUniform(var3, var4 + var14, var5, this);
         if (var4 <= 3) {
            var15.set((int)var6[0], (int)var6[1], (int)var6[2], (int)var6[3]);
         } else if (var4 <= 7) {
            var15.func_148092_b(var6[0], var6[1], var6[2], var6[3]);
         } else {
            var15.set(var6);
         }

         this.shaderUniforms.add(var15);
      }
   }

   public ShaderLoader getVertexShaderLoader() {
      return this.vertexShaderLoader;
   }

   public ShaderLoader getFragmentShaderLoader() {
      return this.fragmentShaderLoader;
   }

   public int getProgram() {
      return this.program;
   }
}
