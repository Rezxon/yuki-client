package net.minecraft.client.renderer;

import com.cheatbreaker.client.CheatBreaker;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.util.PriorityQueue;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.shader.TesselatorVertexState;
import net.minecraft.client.util.QuadComparator;
import net.minecraft.src.Config;
import net.minecraft.src.VertexData;
import org.lwjgl.opengl.GL11;

public class Tessellator {
   private ByteBuffer byteBuffer;
   private IntBuffer intBuffer;
   private FloatBuffer floatBuffer;
   private ShortBuffer shortBuffer;
   private int[] rawBuffer;
   private int vertexCount;
   private double textureU;
   private double textureV;
   private int brightness;
   private int color;
   private boolean hasColor;
   private boolean hasTexture;
   private boolean hasBrightness;
   private boolean hasNormals;
   private int rawBufferIndex;
   private int addedVertices;
   private boolean isColorDisabled;
   public int drawMode;
   public double xOffset;
   public double yOffset;
   public double zOffset;
   private int normal;
   public static Tessellator instance = new Tessellator(524288);
   public boolean isDrawing;
   private int bufferSize;
   private boolean renderingChunk = false;
   private static boolean littleEndianByteOrder = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;
   public static boolean renderingWorldRenderer = false;
   public boolean defaultTexture = true;
   public int normal_2 = 0;
   public boolean isDrawing_2 = true;
   private VertexData[] vertexDatas = null;
   private boolean[] drawnIcons = new boolean[256];
   private TextureAtlasSprite[] vertexQuadIcons = null;

   public Tessellator() {
      this(65536);
      this.defaultTexture = false;
   }

   public Tessellator(int par1) {
      this.bufferSize = par1;
      this.byteBuffer = GLAllocation.createDirectByteBuffer(par1 * 4);
      this.intBuffer = this.byteBuffer.asIntBuffer();
      this.floatBuffer = this.byteBuffer.asFloatBuffer();
      this.shortBuffer = this.byteBuffer.asShortBuffer();
      this.rawBuffer = new int[par1];
      this.vertexDatas = new VertexData[4];

      for (int var2 = 0; var2 < this.vertexDatas.length; var2++) {
         this.vertexDatas[var2] = new VertexData();
      }
   }

   public int draw() {
      if (!this.isDrawing) {
         throw new IllegalStateException("Not tesselating!");
      } else {
         this.isDrawing = false;
         if (this.vertexCount > 0 && (!this.renderingChunk || !Config.method_416())) {
            ((Buffer)this.intBuffer).clear();
            this.intBuffer.put(this.rawBuffer, 0, this.rawBufferIndex);
            ((Buffer)this.byteBuffer).position(0);
            ((Buffer)this.byteBuffer).limit(this.rawBufferIndex * 4);
            if (this.hasTexture) {
               ((Buffer)this.floatBuffer).position(3);
               GL11.glTexCoordPointer(2, 32, this.floatBuffer);
               GL11.glEnableClientState(32888);
            }

            if (this.hasBrightness) {
               OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
               ((Buffer)this.shortBuffer).position(14);
               GL11.glTexCoordPointer(2, 32, this.shortBuffer);
               GL11.glEnableClientState(32888);
               OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
            }

            if (this.hasColor) {
               ((Buffer)this.byteBuffer).position(20);
               GL11.glColorPointer(4, true, 32, this.byteBuffer);
               GL11.glEnableClientState(32886);
            }

            if (this.hasNormals) {
               ((Buffer)this.byteBuffer).position(24);
               GL11.glNormalPointer(32, this.byteBuffer);
               GL11.glEnableClientState(32885);
            }

            ((Buffer)this.floatBuffer).position(0);
            GL11.glVertexPointer(3, 32, this.floatBuffer);
            GL11.glEnableClientState(32884);
            GL11.glDrawArrays(this.drawMode, 0, this.vertexCount);
            GL11.glDisableClientState(32884);
            if (this.hasTexture) {
               GL11.glDisableClientState(32888);
            }

            if (this.hasBrightness) {
               OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
               GL11.glDisableClientState(32888);
               OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
            }

            if (this.hasColor) {
               GL11.glDisableClientState(32886);
            }

            if (this.hasNormals) {
               GL11.glDisableClientState(32885);
            }
         }

         int var1 = this.rawBufferIndex * 4;
         this.reset();
         return var1;
      }
   }

   public TesselatorVertexState getVertexState(float par1, float par2, float par3) {
      if (this.rawBufferIndex < 1) {
         return null;
      } else {
         int[] var4 = new int[this.rawBufferIndex];
         PriorityQueue var5 = new PriorityQueue(
            this.rawBufferIndex, new QuadComparator(this.rawBuffer, par1 + (float)this.xOffset, par2 + (float)this.yOffset, par3 + (float)this.zOffset)
         );
         int var6 = 32;

         for (int var7 = 0; var7 < this.rawBufferIndex; var7 += var6) {
            var5.add(Integer.valueOf(var7));
         }

         for (int var10 = 0; !var5.isEmpty(); var10 += var6) {
            int var8 = (Integer)var5.remove();

            for (int var9 = 0; var9 < var6; var9++) {
               var4[var10 + var9] = this.rawBuffer[var8 + var9];
            }
         }

         System.arraycopy(var4, 0, this.rawBuffer, 0, var4.length);
         return new TesselatorVertexState(var4, this.rawBufferIndex, this.vertexCount, this.hasTexture, this.hasBrightness, this.hasNormals, this.hasColor);
      }
   }

   public void setVertexState(TesselatorVertexState par1) {
      System.arraycopy(par1.getRawBuffer(), 0, this.rawBuffer, 0, par1.getRawBuffer().length);
      this.rawBufferIndex = par1.getRawBufferIndex();
      this.vertexCount = par1.getVertexCount();
      this.hasTexture = par1.getHasTexture();
      this.hasBrightness = par1.getHasBrightness();
      this.hasColor = par1.getHasColor();
      this.hasNormals = par1.getHasNormals();
   }

   private void reset() {
      this.vertexCount = 0;
      ((Buffer)this.byteBuffer).clear();
      this.rawBufferIndex = 0;
      this.addedVertices = 0;
   }

   public void startDrawingQuads() {
      this.startDrawing(7);
   }

   public void startDrawing(int par1) {
      if (this.isDrawing) {
         throw new IllegalStateException("Already tesselating!");
      } else {
         this.isDrawing = true;
         this.reset();
         this.drawMode = par1;
         this.hasNormals = false;
         this.hasColor = false;
         this.hasTexture = false;
         this.hasBrightness = false;
         this.isColorDisabled = false;
      }
   }

   public void setTextureUV(double par1, double par3) {
      this.hasTexture = true;
      this.textureU = par1;
      this.textureV = par3;
   }

   public void setBrightness(int par1) {
      this.hasBrightness = true;
      this.brightness = par1;
   }

   public void setColorOpaque_F(float par1, float par2, float par3) {
      this.setColorOpaque((int)(par1 * (float)255), (int)(par2 * (float)255), (int)(par3 * (float)255));
   }

   public void setColorRGBA_F(float par1, float par2, float par3, float par4) {
      this.setColorRGBA((int)(par1 * (float)255), (int)(par2 * (float)255), (int)(par3 * (float)255), (int)(par4 * (float)255));
   }

   public void setColorOpaque(int par1, int par2, int par3) {
      this.setColorRGBA(
         par1,
         par2,
         par3,
         CheatBreaker.getInstance() != null
               && CheatBreaker.getInstance().getModuleManager() != null
               && CheatBreaker.getInstance().getModuleManager().xray.isIsEditable()
            ? (Integer)CheatBreaker.getInstance().getModuleManager().xray.opacity.getValue()
            : 255
      );
   }

   public void setColorRGBA(int red, int green, int blue, int alpha) {
      if (!this.isColorDisabled) {
         if (red > 255) {
            red = 255;
         }

         if (green > 255) {
            green = 255;
         }

         if (blue > 255) {
            blue = 255;
         }

         if (alpha > 255) {
            alpha = 255;
         }

         if (red < 0) {
            red = 0;
         }

         if (green < 0) {
            green = 0;
         }

         if (blue < 0) {
            blue = 0;
         }

         if (alpha < 0) {
            alpha = 0;
         }

         this.hasColor = true;
         if (littleEndianByteOrder) {
            this.color = alpha << 24 | blue << 16 | green << 8 | red;
         } else {
            this.color = red << 24 | green << 16 | blue << 8 | alpha;
         }
      }
   }

   public void func_154352_a(byte par1, byte par2, byte par3) {
      this.setColorOpaque(par1 & 255, par2 & 255, par3 & 255);
   }

   public void addVertexWithUV(double x, double y, double z, double u, double v) {
      this.setTextureUV(u, v);
      this.addVertex(x, y, z);
   }

   public void addVertex(double par1, double par3, double par5) {
      if (this.isDrawing_2 && this.rawBufferIndex >= this.bufferSize - 32) {
         Config.dbg("Expand tessellator buffer, old: " + this.bufferSize + ", new: " + this.bufferSize * 2);
         this.bufferSize *= 2;
         int[] var7 = new int[this.bufferSize];
         System.arraycopy(this.rawBuffer, 0, var7, 0, this.rawBuffer.length);
         this.rawBuffer = var7;
         this.byteBuffer = GLAllocation.createDirectByteBuffer(this.bufferSize * 4);
         this.intBuffer = this.byteBuffer.asIntBuffer();
         this.floatBuffer = this.byteBuffer.asFloatBuffer();
         this.shortBuffer = this.byteBuffer.asShortBuffer();
         if (this.vertexQuadIcons != null) {
            TextureAtlasSprite[] var8 = new TextureAtlasSprite[this.bufferSize / 4];
            System.arraycopy(this.vertexQuadIcons, 0, var8, 0, this.vertexQuadIcons.length);
            this.vertexQuadIcons = var8;
         }
      }

      this.addedVertices++;
      if (this.hasTexture) {
         this.rawBuffer[this.rawBufferIndex + 3] = Float.floatToRawIntBits((float)this.textureU);
         this.rawBuffer[this.rawBufferIndex + 4] = Float.floatToRawIntBits((float)this.textureV);
      }

      if (this.hasBrightness) {
         this.rawBuffer[this.rawBufferIndex + 7] = this.brightness;
      }

      if (this.hasColor) {
         this.rawBuffer[this.rawBufferIndex + 5] = this.color;
      }

      if (this.hasNormals) {
         this.rawBuffer[this.rawBufferIndex + 6] = this.normal;
      }

      this.rawBuffer[this.rawBufferIndex + 0] = Float.floatToRawIntBits((float)(par1 + this.xOffset));
      this.rawBuffer[this.rawBufferIndex + 1] = Float.floatToRawIntBits((float)(par3 + this.yOffset));
      this.rawBuffer[this.rawBufferIndex + 2] = Float.floatToRawIntBits((float)(par5 + this.zOffset));
      this.rawBufferIndex += 8;
      this.vertexCount++;
      if (!this.isDrawing_2 && this.addedVertices % 4 == 0 && this.rawBufferIndex >= this.bufferSize - 32) {
         this.draw();
         this.isDrawing = true;
      }
   }

   public void setColorOpaque_I(int par1) {
      int var2 = par1 >> 16 & 0xFF;
      int var3 = par1 >> 8 & 0xFF;
      int var4 = par1 & 0xFF;
      this.setColorOpaque(var2, var3, var4);
   }

   public void setColorRGBA_I(int par1, int par2) {
      int var3 = par1 >> 16 & 0xFF;
      int var4 = par1 >> 8 & 0xFF;
      int var5 = par1 & 0xFF;
      this.setColorRGBA(var3, var4, var5, par2);
   }

   public void disableColor() {
      this.isColorDisabled = true;
   }

   public void setNormal(float par1, float par2, float par3) {
      this.hasNormals = true;
      byte var4 = (byte)((int)(par1 * (float)127));
      byte var5 = (byte)((int)(par2 * (float)127));
      byte var6 = (byte)((int)(par3 * (float)127));
      this.normal = var4 & 255 | (var5 & 255) << 8 | (var6 & 255) << 16;
   }

   public void setTranslation(double par1, double par3, double par5) {
      this.xOffset = par1;
      this.yOffset = par3;
      this.zOffset = par5;
   }

   public void addTranslation(float par1, float par2, float par3) {
      this.xOffset += (double)par1;
      this.yOffset += (double)par2;
      this.zOffset += (double)par3;
   }

   public boolean isRenderingChunk() {
      return this.renderingChunk;
   }

   public void setRenderingChunk(boolean renderingChunk) {
      this.renderingChunk = renderingChunk;
   }

   private void draw(int startQuadVertex, int endQuadVertex) {
      int var3 = endQuadVertex - startQuadVertex;
      if (var3 > 0) {
         int var4 = startQuadVertex * 4;
         int var5 = var3 * 4;
         ((Buffer)this.floatBuffer).position(3);
         GL11.glTexCoordPointer(2, 32, this.floatBuffer);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
         ((Buffer)this.shortBuffer).position(14);
         GL11.glTexCoordPointer(2, 32, this.shortBuffer);
         GL11.glEnableClientState(32888);
         OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
         ((Buffer)this.byteBuffer).position(20);
         GL11.glColorPointer(4, true, 32, this.byteBuffer);
         ((Buffer)this.floatBuffer).position(0);
         GL11.glVertexPointer(3, 32, this.floatBuffer);
         GL11.glDrawArrays(this.drawMode, var4, var5);
      }
   }

   private int drawForIcon(TextureAtlasSprite icon, int startQuadPos) {
      icon.bindOwnTexture();
      int var3 = -1;
      int var4 = -1;
      int var5 = this.addedVertices / 4;

      for (int var6 = startQuadPos; var6 < var5; var6++) {
         TextureAtlasSprite var7 = this.vertexQuadIcons[var6];
         if (var7 == icon) {
            if (var4 < 0) {
               var4 = var6;
            }
         } else if (var4 >= 0) {
            this.draw(var4, var6);
            var4 = -1;
            if (var3 < 0) {
               var3 = var6;
            }
         }
      }

      if (var4 >= 0) {
         this.draw(var4, var5);
      }

      if (var3 < 0) {
         var3 = var5;
      }

      return var3;
   }
}
