package net.minecraft.client.renderer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.lwjgl.opengl.GL11;

public class GLAllocation {
   private static final Map mapDisplayLists = new HashMap();
   private static final List listDummy = new ArrayList();

   public static synchronized int generateDisplayLists(int par1) {
      int var1 = GL11.glGenLists(par1);
      mapDisplayLists.put(var1, par1);
      return var1;
   }

   public static synchronized void deleteDisplayLists(int par1) {
      GL11.glDeleteLists(par1, (Integer)mapDisplayLists.remove(par1));
   }

   public static synchronized void deleteTexturesAndDisplayLists() {
      for (Entry var1 : (Iterable<Entry>)(Iterable)mapDisplayLists.entrySet()) {
         GL11.glDeleteLists((Integer)var1.getKey(), (Integer)var1.getValue());
      }

      mapDisplayLists.clear();
   }

   public static synchronized ByteBuffer createDirectByteBuffer(int par1) {
      return ByteBuffer.allocateDirect(par1).order(ByteOrder.nativeOrder());
   }

   public static IntBuffer createDirectIntBuffer(int par1) {
      return createDirectByteBuffer(par1 << 2).asIntBuffer();
   }

   public static FloatBuffer createDirectFloatBuffer(int par1) {
      return createDirectByteBuffer(par1 << 2).asFloatBuffer();
   }
}
