package com.cheatbreaker.client.custom;

import com.gtnewhorizons.angelica.config.AngelicaConfig;
import com.gtnewhorizons.angelica.config.GpuCullingMode;
import com.gtnewhorizons.angelica.rendering.culling.GpuCulling;
import com.gtnewhorizons.angelica.rendering.culling.GpuCulling.Availability;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CullingAngelica {
   private CullingAngelica() {
   }

   public static String setGpu(boolean var0) {
      GpuCullingMode var1 = GpuCullingMode.CPU_ONLY;
      String var2 = "";
      if (var0) {
         Availability var3 = GpuCulling.availability();
         if (var3 == Availability.AVAILABLE) {
            var1 = GpuCullingMode.COMPUTE;
         } else {
            var2 = " (compute culling unavailable: " + var3 + ")";
         }
      }

      AngelicaConfig.gpuCullingMode = var1;
      AngelicaConfig.applyGpuCullingMode();
      return var1 + var2;
   }

   /**
    * Set Angelica's particle culling toggle without calling ClientProxy.options().
    *
    * <p>That path goes through ConfigMigrator, which still references the SRG
    * field Minecraft.field_71412_D. Yuki is MCP-named (Minecraft.mcDataDir), so
    * the stock loader fails with NoSuchFieldError and the toggle never applied.
    * Parse the JSON with Gson directly, preserve every unrelated option, and
    * publish the resulting object through ClientProxy.CONFIG so the change is
    * live instead of waiting for a restart.
    */
   public static String setParticle(boolean var0) {
      try {
         Path path = optionsPath();
         Class<?> optionsClass = Class.forName("me.jellysquid.mods.sodium.client.gui.SodiumGameOptions");
         Class<?> jsonObjectClass = Class.forName("com.google.gson.JsonObject");
         Class<?> jsonElementClass = Class.forName("com.google.gson.JsonElement");
         Class<?> jsonParserClass = Class.forName("com.google.gson.JsonParser");
         Class<?> gsonClass = Class.forName("com.google.gson.Gson");

         // Do not call SodiumGameOptions.load(): its MathHelper.func_76125_a call
         // is SRG-named and absent in Yuki. Editing the JSON keeps every unrelated
         // option intact, then GSON builds the live object without SRG helpers.
         Object parser = jsonParserClass.getConstructor().newInstance();
         Method parse = jsonParserClass.getMethod("parse", String.class);
         String text = Files.exists(path) ? new String(Files.readAllBytes(path), StandardCharsets.UTF_8) : "{}";
         Object json = parse.invoke(parser, text);
         if (json == null || !jsonObjectClass.isInstance(json)) {
            json = jsonObjectClass.getConstructor().newInstance();
         }

         Method has = jsonObjectClass.getMethod("has", String.class);
         Method getAsJsonObject = jsonObjectClass.getMethod("getAsJsonObject", String.class);
         Method add = jsonObjectClass.getMethod("add", String.class, jsonElementClass);
         Method addProperty = jsonObjectClass.getMethod("addProperty", String.class, Boolean.class);
         Object advanced = ((Boolean)has.invoke(json, "advanced")).booleanValue()
            ? getAsJsonObject.invoke(json, "advanced")
            : null;
         if (advanced == null || !jsonObjectClass.isInstance(advanced)) {
            advanced = jsonObjectClass.getConstructor().newInstance();
            add.invoke(json, "advanced", advanced);
         }
         addProperty.invoke(advanced, "useParticleCulling", Boolean.valueOf(var0));

         Field gsonField = optionsClass.getDeclaredField("GSON");
         gsonField.setAccessible(true);
         Object gson = gsonField.get(null);
         Object options = gsonClass.getMethod("fromJson", jsonElementClass, Class.class).invoke(gson, json, optionsClass);

         Field configPath = optionsClass.getDeclaredField("configPath");
         configPath.setAccessible(true);
         configPath.set(options, path);

         Class<?> proxyClass = Class.forName("com.gtnewhorizons.angelica.proxy.ClientProxy");
         Field config = proxyClass.getDeclaredField("CONFIG");
         config.setAccessible(true);
         config.set(null, options);

         String updated = (String)gsonClass.getMethod("toJson", jsonElementClass).invoke(gson, json);
         Files.write(path, updated.getBytes(StandardCharsets.UTF_8));
         return String.valueOf(var0) + " (saved to " + path.getFileName() + ", applied live)";
      } catch (Throwable var2) {
         Throwable cause = var2 instanceof java.lang.reflect.InvocationTargetException
            && ((java.lang.reflect.InvocationTargetException)var2).getCause() != null
            ? ((java.lang.reflect.InvocationTargetException)var2).getCause() : var2;
         return "not applied (" + cause + ")";
      }
   }

   private static Path optionsPath() throws Exception {
      Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft");
      // MCP names the singleton getMinecraft(); the Fabric/named runtime remaps it to
      // getInstance(). Try the build's own name first so this works in both clients.
      Object minecraft;
      try {
         minecraft = minecraftClass.getMethod("getMinecraft").invoke(null);
      } catch (NoSuchMethodException named) {
         minecraft = minecraftClass.getMethod("getInstance").invoke(null);
      }
      File mcDir = (File)minecraftClass.getField("mcDataDir").get(minecraft);
      File dir = new File(mcDir, "config");
      if (!dir.isDirectory() && !dir.mkdirs() && !dir.isDirectory()) {
         throw new IllegalStateException("could not create " + dir);
      }
      // Angelica's actual ConfigMigrator target is config/angelica-options.json,
      // not config/angelica/angelica-options.json.
      return new File(dir, "angelica-options.json").toPath();
   }
}
