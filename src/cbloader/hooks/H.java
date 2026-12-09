package cbloader.hooks;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.RenderTickEvent;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;

public final class H {
   static PrintWriter log;
   static final Set<String> seenErr = new HashSet<>();
   static boolean booted;
   static final String[] MODS = new String[]{"com.gtnewhorizon.gtnhlib.GTNHLib", "com.gtnewhorizons.angelica.AngelicaMod", "jss.notfine.NotFine"};
   static Object curMap;

   static synchronized void log(String var0) {
      String var1 = "[CBHooks] " + var0;
      System.out.println(var1);

      try {
         if (log == null) {
            log = new PrintWriter(new FileWriter("cbloader-hooks.log", false), true);
         }

         log.println(var1);
      } catch (Throwable var3) {
      }
   }

   static void err(String var0, Throwable var1) {
      Throwable var2 = var1 instanceof InvocationTargetException && var1.getCause() != null ? var1.getCause() : var1;
      if (seenErr.add(var0 + var2.getClass().getName())) {
         StringWriter var3 = new StringWriter();
         var2.printStackTrace(new PrintWriter(var3));
         log("ERROR in " + var0 + ": " + var3);
      }
   }

   public static void boot() {
      if (!booted) {
         booted = true;
         if ("false".equals(System.getProperty("cbloader.mods"))) {
            log("mod boot disabled (-Dcbloader.mods=false)");
         } else {
            log("booting mods " + Arrays.toString((Object[])MODS));
            ArrayList var0 = new ArrayList();
            ArrayList var1 = new ArrayList();

            for (String var5 : MODS) {
               try {
                  Class var6 = Class.forName(var5, true, ClassLoader.getSystemClassLoader());
                  Object var7 = var6.getDeclaredConstructor().newInstance();
                  injectProxy(var6, var7);
                  var0.add(var7);
                  var1.add(var5);
                  log("constructed " + var5);
               } catch (Throwable var13) {
                  err("construct " + var5, var13);
               }
            }

            String[][] var14 = new String[][]{
               {"construct", "FMLConstructionEvent"},
               {"preInit", "FMLPreInitializationEvent"},
               {"init", "FMLInitializationEvent"},
               {"postInit", "FMLPostInitializationEvent"}
            };
            Event[] var15 = new Event[]{
               new FMLConstructionEvent(), new FMLPreInitializationEvent(), new FMLInitializationEvent(), new FMLPostInitializationEvent()
            };

            for (int var16 = 0; var16 < var14.length; var16++) {
               for (int var17 = 0; var17 < var0.size(); var17++) {
                  Object var18 = var0.get(var17);

                  for (Method var10 : var18.getClass().getDeclaredMethods()) {
                     if (var10.getName().equals(var14[var16][0])
                        && var10.getParameterTypes().length == 1
                        && var10.getParameterTypes()[0].getSimpleName().equals(var14[var16][1])) {
                        try {
                           var10.setAccessible(true);
                           var10.invoke(var18, var15[var16]);
                           log((String)var1.get(var17) + "." + var10.getName() + " OK");
                        } catch (Throwable var12) {
                           err((String)var1.get(var17) + "." + var10.getName(), var12);
                        }
                     }
                  }
               }
            }

            log("mod boot finished");
         }
      }
   }

   static void injectProxy(Class<?> var0, Object var1) {
      for (Field var5 : var0.getDeclaredFields()) {
         boolean var6 = false;

         for (Annotation var10 : var5.getAnnotations()) {
            if (var10.annotationType().getSimpleName().equals("SidedProxy")) {
               var6 = true;
            }
         }

         if (var6 || var5.getName().equals("proxy") && Modifier.isStatic(var5.getModifiers())) {
            try {
               String var13 = var5.getType().getPackage().getName();

               Class var14;
               try {
                  var14 = Class.forName(var13 + ".ClientProxy", true, ClassLoader.getSystemClassLoader());
               } catch (ClassNotFoundException var11) {
                  var14 = var5.getType();
               }

               var5.setAccessible(true);
               var5.set(Modifier.isStatic(var5.getModifiers()) ? null : var1, var14.getDeclaredConstructor().newInstance());
               log("proxy " + var0.getSimpleName() + "." + var5.getName() + " = " + var14.getName());
            } catch (Throwable var12) {
               err("proxy " + var5, var12);
            }
         }
      }
   }

   static void fml(Event var0, String var1) {
      try {
         FMLCommonHandler.instance().bus().post(var0);
      } catch (Throwable var3) {
         err(var1, var3);
      }
   }

   static void forge(Event var0, String var1) {
      try {
         MinecraftForge.EVENT_BUS.post(var0);
      } catch (Throwable var3) {
         err(var1, var3);
      }
   }

   public static void clientTick(int var0) {
      ClientTickEvent var1 = new ClientTickEvent();
      var1.phase = var0 == 0 ? Phase.START : Phase.END;
      fml(var1, "clientTick");
   }

   public static void renderTick(int var0, float var1) {
      RenderTickEvent var2 = new RenderTickEvent();
      var2.phase = var0 == 0 ? Phase.START : Phase.END;
      fml(var2, "renderTick");
   }

   public static void renderWorldLast(float var0) {
      RenderWorldLastEvent var1 = new RenderWorldLastEvent();
      var1.partialTicks = var0;
      forge(var1, "renderWorldLast");
   }

   public static void worldLoad(Object var0) {
      if (var0 != null) {
         try {
            WorldEvent.Load var1 = new WorldEvent.Load();
            WorldEvent.Load.class.getField("world").set(var1, var0);
            forge(var1, "worldLoad");
         } catch (Throwable var2) {
            err("worldLoad", var2);
         }
      }
   }

   public static void worldUnload(Object var0) {
      if (var0 != null) {
         try {
            WorldEvent.Unload var1 = new WorldEvent.Unload();
            WorldEvent.Unload.class.getField("world").set(var1, var0);
            forge(var1, "worldUnload");
         } catch (Throwable var2) {
            err("worldUnload", var2);
         }
      }
   }

   static void setField(Object var0, String var1, Object var2) {
      try {
         var0.getClass().getField(var1).set(var0, var2);
      } catch (NoSuchFieldException var4) {
      } catch (Throwable var5) {
         err("setField " + var1, var5);
      }
   }

   public static void tmEnter(Object var0) {
      curMap = var0;
   }

   public static void textureStitch(int var0, Object var1) {
      if (var1 == null) {
         var1 = curMap;
      }

      try {
         Object var2 = var0 == 0 ? new TextureStitchEvent.Pre() : new TextureStitchEvent.Post();
         setField(var2, "map", var1);
         forge((Event)var2, "textureStitch" + var0);
      } catch (Throwable var3) {
         err("textureStitch", var3);
      }
   }

   public static Object guiOpen(Object var0) {
      try {
         GuiOpenEvent var1 = new GuiOpenEvent();
         setField(var1, "gui", var0);
         forge(var1, "guiOpen");
         return GuiOpenEvent.class.getField("gui").get(var1);
      } catch (Throwable var3) {
         err("guiOpen", var3);
         return var0;
      }
   }

   public static void overlay(int var0, float var1) {
      try {
         Object var2 = var0 == 0 ? new RenderGameOverlayEvent.Pre() : new RenderGameOverlayEvent.Post();
         setField(var2, "partialTicks", var1);
         setField(var2, "type", RenderGameOverlayEvent.ElementType.ALL);
         forge((Event)var2, "overlay" + var0);
      } catch (Throwable var3) {
         err("overlay", var3);
      }
   }
}
