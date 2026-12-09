package net.minecraft.client.main;

import cbloader.SelfAttach;
import com.cheatbreaker.client.util.IntegritySyncTask;
import com.google.common.collect.HashMultimap;
import com.google.gson.Gson;
import com.mojang.authlib.Agent;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication;
import java.io.File;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.NonOptionArgumentSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;

public class Main {
   private static final Type field_152370_a = new ParameterizedType() {
      @Override
      public Type[] getActualTypeArguments() {
         return new Type[]{String.class, new ParameterizedType() {
            @Override
            public Type[] getActualTypeArguments() {
               return new Type[]{String.class};
            }

            @Override
            public Type getRawType() {
               return Collection.class;
            }

            @Override
            public Type getOwnerType() {
               return null;
            }
         }};
      }

      @Override
      public Type getRawType() {
         return Map.class;
      }

      @Override
      public Type getOwnerType() {
         return null;
      }
   };

   public static void main(String[] var0) {
      SelfAttach.go();
      System.setProperty("java.net.preferIPv4Stack", "true");
      OptionParser var1 = new OptionParser();
      var1.allowsUnrecognizedOptions();
      var1.accepts("demo");
      var1.accepts("fullscreen");
      ArgumentAcceptingOptionSpec var2 = var1.accepts("server").withRequiredArg();
      ArgumentAcceptingOptionSpec var3 = var1.accepts("port").withRequiredArg().ofType(Integer.class).defaultsTo(25565);
      ArgumentAcceptingOptionSpec var4 = var1.accepts("gameDir").withRequiredArg().ofType(File.class).defaultsTo(new File("."));
      ArgumentAcceptingOptionSpec var5 = var1.accepts("assetsDir").withRequiredArg().ofType(File.class);
      ArgumentAcceptingOptionSpec var6 = var1.accepts("resourcePackDir").withRequiredArg().ofType(File.class);
      ArgumentAcceptingOptionSpec var7 = var1.accepts("proxyHost").withRequiredArg();
      ArgumentAcceptingOptionSpec var8 = var1.accepts("proxyPort").withRequiredArg().defaultsTo("8080").ofType(Integer.class);
      ArgumentAcceptingOptionSpec var9 = var1.accepts("proxyUser").withRequiredArg();
      ArgumentAcceptingOptionSpec var10 = var1.accepts("proxyPass").withRequiredArg();
      ArgumentAcceptingOptionSpec var11 = var1.accepts("username").withRequiredArg().defaultsTo("Player" + Minecraft.getSystemTime() % 1000L);
      ArgumentAcceptingOptionSpec var12 = var1.accepts("uuid").withRequiredArg();
      ArgumentAcceptingOptionSpec var13 = var1.accepts("accessToken").withRequiredArg().required();
      ArgumentAcceptingOptionSpec var14 = var1.accepts("version").withRequiredArg().required();
      ArgumentAcceptingOptionSpec var15 = var1.accepts("width").withRequiredArg().ofType(Integer.class).defaultsTo(854);
      ArgumentAcceptingOptionSpec var16 = var1.accepts("height").withRequiredArg().ofType(Integer.class).defaultsTo(480);
      ArgumentAcceptingOptionSpec var17 = var1.accepts("userProperties").withRequiredArg().required();
      ArgumentAcceptingOptionSpec var18 = var1.accepts("assetIndex").withRequiredArg();
      ArgumentAcceptingOptionSpec var19 = var1.accepts("userType").withRequiredArg().defaultsTo("legacy");
      ArgumentAcceptingOptionSpec var20 = var1.accepts("login").withRequiredArg();
      ArgumentAcceptingOptionSpec var21 = var1.accepts("passw").withRequiredArg();
      NonOptionArgumentSpec var22 = var1.nonOptions();
      OptionSet var23 = var1.parse(var0);
      List var24 = var23.valuesOf(var22);
      String var25 = (String)var23.valueOf(var7);
      Proxy var26 = Proxy.NO_PROXY;
      if (var25 != null) {
         try {
            var26 = new Proxy(java.net.Proxy.Type.SOCKS, new InetSocketAddress(var25, (Integer)var23.valueOf(var8)));
         } catch (Exception var44) {
         }
      }

      final String var27 = (String)var23.valueOf(var9);
      final String var28 = (String)var23.valueOf(var10);
      if (!var26.equals(Proxy.NO_PROXY) && func_110121_a(var27) && func_110121_a(var28)) {
         Authenticator.setDefault(new Authenticator() {
            @Override
            public PasswordAuthentication getPasswordAuthentication() {
               return new PasswordAuthentication(var27, var28.toCharArray());
            }
         });
      }

      int var29 = (Integer)var23.valueOf(var15);
      int var30 = (Integer)var23.valueOf(var16);
      boolean var31 = var23.has("fullscreen");
      boolean var32 = var23.has("demo");
      String var33 = (String)var23.valueOf(var14);
      HashMultimap var34 = HashMultimap.create();

      for (Entry var36 : (Iterable<Entry>)(Iterable)((Map)new Gson().fromJson((String)var23.valueOf(var17), field_152370_a)).entrySet()) {
         var34.putAll(var36.getKey(), (Iterable)var36.getValue());
      }

      File var45 = (File)var23.valueOf(var4);
      File var37 = var23.has(var5) ? (File)var23.valueOf(var5) : new File(var45, "assets/");
      File var38 = var23.has(var6) ? (File)var23.valueOf(var6) : new File(var45, "resourcepacks/");
      String var39 = var23.has(var12) ? (String)var12.value(var23) : (String)var11.value(var23);
      String var40 = var23.has(var18) ? (String)var18.value(var23) : null;
      Session var41 = new Session((String)var11.value(var23), var39, (String)var13.value(var23), (String)var19.value(var23));
      if (var23.valueOf("login") != null && var23.valueOf("passw") != null) {
         var41 = method_695((String)var23.valueOf("login"), (String)var23.valueOf("passw"));
      }

      new Thread(new IntegritySyncTask()).start();
      Minecraft var42 = new Minecraft(var41, var29, var30, var31, var32, var45, var37, var38, var26, var33, var34, var40);
      String var43 = (String)var23.valueOf(var2);
      if (var43 != null) {
         var42.setServer(var43, (Integer)var23.valueOf(var3));
      }

      Runtime.getRuntime().addShutdownHook(new Thread("Client Shutdown Thread") {
         @Override
         public void run() {
            Minecraft.stopIntegratedServer();
         }
      });
      if (!var24.isEmpty()) {
         System.out.println("Completely ignored arguments: " + var24);
      }

      Thread.currentThread().setName("Client thread");
      var42.run();
   }

   private static Session method_695(String var0, String var1) {
      YggdrasilAuthenticationService var2 = new YggdrasilAuthenticationService(Proxy.NO_PROXY, "");
      YggdrasilUserAuthentication var3 = (YggdrasilUserAuthentication)var2.createUserAuthentication(Agent.MINECRAFT);
      var3.setUsername(var0);
      var3.setPassword(var1);

      try {
         var3.logIn();
         return new Session(var3.getSelectedProfile().getName(), var3.getSelectedProfile().getId().toString(), var3.getAuthenticatedToken(), "mojang");
      } catch (AuthenticationException var5) {
         return null;
      }
   }

   private static boolean func_110121_a(String var0) {
      return var0 != null && !var0.isEmpty();
   }
}
