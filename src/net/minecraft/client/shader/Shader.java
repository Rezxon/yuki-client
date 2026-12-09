package net.minecraft.client.shader;

import com.google.common.collect.Lists;
import java.util.List;
import javax.vecmath.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.util.JsonException;
import org.lwjgl.opengl.GL11;

public class Shader {
   private final ShaderManager manager;
   public final Framebuffer framebufferIn;
   public final Framebuffer framebufferOut;
   private final List listAuxFramebuffers = Lists.newArrayList();
   private final List listAuxNames = Lists.newArrayList();
   private final List listAuxWidths = Lists.newArrayList();
   private final List listAuxHeights = Lists.newArrayList();
   private Matrix4f projectionMatrix;

   public Shader(IResourceManager par1, String par2, Framebuffer par3, Framebuffer par4) throws JsonException {
      this.manager = new ShaderManager(par1, par2);
      this.framebufferIn = par3;
      this.framebufferOut = par4;
   }

   public void deleteShader() {
      this.manager.deleteShader();
   }

   public void addAuxFramebuffer(String par1, Object par2, int par3, int par4) {
      this.listAuxNames.add(this.listAuxNames.size(), par1);
      this.listAuxFramebuffers.add(this.listAuxFramebuffers.size(), par2);
      this.listAuxWidths.add(this.listAuxWidths.size(), par3);
      this.listAuxHeights.add(this.listAuxHeights.size(), par4);
   }

   private void preLoadShader() {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3042);
      GL11.glDisable(2929);
      GL11.glDisable(3008);
      GL11.glDisable(2912);
      GL11.glDisable(2896);
      GL11.glDisable(2903);
      GL11.glEnable(3553);
      GL11.glBindTexture(3553, 0);
   }

   public void setProjectionMatrix(Matrix4f par1) {
      this.projectionMatrix = par1;
   }

   public void loadShader(float par1) {
      this.preLoadShader();
      this.framebufferIn.unbindFramebuffer();
      float var2 = (float)this.framebufferOut.framebufferTextureWidth;
      float var3 = (float)this.framebufferOut.framebufferTextureHeight;
      GL11.glViewport(0, 0, (int)var2, (int)var3);
      this.manager.addSamplerTexture("DiffuseSampler", this.framebufferIn);

      for (int var4 = 0; var4 < this.listAuxFramebuffers.size(); var4++) {
         this.manager.addSamplerTexture((String)this.listAuxNames.get(var4), this.listAuxFramebuffers.get(var4));
         this.manager
            .getShaderUniformOrDefault("AuxSize" + var4)
            .set((float)((Integer)this.listAuxWidths.get(var4)).intValue(), (float)((Integer)this.listAuxHeights.get(var4)).intValue());
      }

      this.manager.getShaderUniformOrDefault("ProjMat").set(this.projectionMatrix);
      this.manager
         .getShaderUniformOrDefault("InSize")
         .set((float)this.framebufferIn.framebufferTextureWidth, (float)this.framebufferIn.framebufferTextureHeight);
      this.manager.getShaderUniformOrDefault("OutSize").set(var2, var3);
      this.manager.getShaderUniformOrDefault("Time").set(par1);
      Minecraft var8 = Minecraft.getMinecraft();
      this.manager.getShaderUniformOrDefault("ScreenSize").set((float)var8.field_739, (float)var8.field_740);
      this.manager.useShader();
      this.framebufferOut.framebufferClear();
      this.framebufferOut.bindFramebuffer(false);
      GL11.glDepthMask(false);
      GL11.glColorMask(true, true, true, false);
      Tessellator var5 = Tessellator.instance;
      var5.startDrawingQuads();
      var5.setColorOpaque_I(-1);
      var5.addVertex(0.0, (double)var3, (double)500);
      var5.addVertex((double)var2, (double)var3, (double)500);
      var5.addVertex((double)var2, 0.0, (double)500);
      var5.addVertex(0.0, 0.0, (double)500);
      var5.draw();
      GL11.glDepthMask(true);
      GL11.glColorMask(true, true, true, true);
      this.manager.endShader();
      this.framebufferOut.unbindFramebuffer();
      this.framebufferIn.unbindFramebufferTexture();

      for (Object var7 : this.listAuxFramebuffers) {
         if (var7 instanceof Framebuffer) {
            ((Framebuffer)var7).unbindFramebufferTexture();
         }
      }
   }

   public ShaderManager getShaderManager() {
      return this.manager;
   }
}
