package com.cheatbreaker.client;

import com.cheatbreaker.client.audio.AudioDevice;
import com.cheatbreaker.client.api.ExternalModuleLoader;
import com.cheatbreaker.client.config.ConfigManager;
import com.cheatbreaker.client.config.GlobalSettings;
import com.cheatbreaker.client.config.Profile;
import com.cheatbreaker.client.event.EventBus;
import com.cheatbreaker.client.event.type.CollisionEvent;
import com.cheatbreaker.client.event.type.DisconnectEvent;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.PluginMessageEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.ModuleManager;
import com.cheatbreaker.client.nethandler.NetHandler;
import com.cheatbreaker.client.network.messages.Message;
import com.cheatbreaker.client.ui.element.profile.ProfilesListElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.overlay.OverlayGui;
import com.cheatbreaker.client.ui.util.font.CBFontRenderer;
import com.cheatbreaker.client.util.ClientRef;
import com.cheatbreaker.client.util.SessionServer;
import com.cheatbreaker.client.util.cosmetic.Cosmetic;
import com.cheatbreaker.client.util.dash.CBDashManager;
import com.cheatbreaker.client.util.friend.FriendsManager;
import com.cheatbreaker.client.util.friend.Status;
import com.cheatbreaker.client.util.thread.ServerStatusThread;
import com.cheatbreaker.client.util.title.TitleManager;
import com.cheatbreaker.client.util.worldborder.WorldBorderManager;
import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.client.WSPacketClientKeySync;
import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.IPCListener;
import com.jagrosh.discordipc.entities.RichPresence.Builder;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.TargetDataLine;
import javax.sound.sampled.AudioFormat.Encoding;
import javax.sound.sampled.Mixer.Info;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.realms.RealmsSharedConstants;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Session;

public class CheatBreaker {
   private List<ResourceLocation> presetLocations = new ArrayList<>();
   public List<Session> sessions = new ArrayList<>();
   public List<Profile> profiles = new ArrayList<>();
   public List<SessionServer> statusServers = new ArrayList<>();
   public Profile activeProfile;
   private boolean profileInitComplete = false;
   private static CheatBreaker instance;
   private ModuleManager moduleManager;
   private GlobalSettings globalSettings;
   private NetHandler netHandler;
   public ConfigManager configManager;
   private EventBus eventBus;
   private static String string = "?";
   private static String string2 = "?";
   private static String string3 = "?";
   private boolean consoleAllowed;
   private boolean acceptingFriendRequests = true;
   private List<String> consoleLines = new ArrayList<>();
   private AssetsWebSocket websocket;
   private List<Cosmetic> list;
   private List<Cosmetic> list2;
   private final FriendsManager friendsManager;
   private final CBDashManager radioManager;
   private final long startTime;
   private final TitleManager titleManager;
   private final WorldBorderManager borderManager;
   private static List list3 = new ArrayList();
   public static long field_709;
   private IPCClient iPCClient;
   private String string4;
   private Status statusEnum;
   public CBFontRenderer playBold22px;
   public CBFontRenderer playRegular22px;
   public CBFontRenderer ubuntuMedium16px;
   public CBFontRenderer playBold18px;
   public CBFontRenderer robotoRegular24px;
   public CBFontRenderer playRegular18px;
   public CBFontRenderer playRegular16px;
   public CBFontRenderer playRegular14px;
   public CBFontRenderer robotoRegular13px;
   public CBFontRenderer robotoBold14px;
   public CBFontRenderer playRegular12px;
   private static final ResourceLocation resourceLocation = new ResourceLocation("client/font/Play-Bold.ttf");
   private static final ResourceLocation resourceLocation2 = new ResourceLocation("client/font/Roboto-Regular.ttf");
   private static final ResourceLocation resourceLocation3 = new ResourceLocation("client/font/Roboto-Bold.ttf");
   private final ResourceLocation resourceLocation4 = new ResourceLocation("client/font/Play-Regular.ttf");
   private static final ResourceLocation resourceLocation5 = new ResourceLocation("client/font/Ubuntu-M.ttf");
   private final Map<String, ResourceLocation> playerSkins;
   public static byte[] processBytesAuth = new byte[]{86, 79, 84, 69, 32, 84, 82, 85, 77, 80, 32, 50, 48, 50, 48, 33};
   public static AudioFormat universalAudioFormat = new AudioFormat(Encoding.PCM_SIGNED, 16000.0F, 16, 1, 2, 16000.0F, false);
   public static ResourceLocation icontexture;

   public String getPluginMessageChannel() {
      return "CB-Client";
   }

   public String getLunarChannel() {
      return "Lunar-Client";
   }

   public String getLatestLunarChannel() {
      return "lunarclient:pm";
   }

   public String getPluginBinaryChannel() {
      return "CB-Binary";
   }

   public CheatBreaker() throws IOException {
      this.statusEnum = Status.ONLINE;
      this.playerSkins = new HashMap<>();
      this.startTime = System.currentTimeMillis();
      System.out.println("[CB] Starting Yuki setup");
      Info[] mixers = AudioSystem.getMixerInfo();
      int mixersLength = mixers.length;

      for (Info info : mixers) {
         Mixer mixer = AudioSystem.getMixer(info);

         try {
            javax.sound.sampled.DataLine.Info tdlLineInfo = new javax.sound.sampled.DataLine.Info(TargetDataLine.class, universalAudioFormat);
            TargetDataLine tdl = (TargetDataLine)mixer.getLine(tdlLineInfo);
            if (info != null) {
               Message.g(new String[]{info.getDescription()}, new String[]{info.getName()});
            }
         } catch (LineUnavailableException | IllegalArgumentException var10) {
         }
      }

      this.createDefaultConfigPresets();
      System.out.println("[CB] Created default configuration presets");
      instance = this;
      ClientRef.cb = this;
      this.ensureDefaultProfile();
      this.globalSettings = new GlobalSettings();
      System.out.println("[CB] Created settings");
      this.eventBus = new EventBus();
      System.out.println("[CB] Created EventBus");
      this.moduleManager = new ModuleManager(this.eventBus);
      System.out.println("[CB] Created Mod Manager");
      this.netHandler = new NetHandler();
      System.out.println("[CB] Created Network Manager");
      this.radioManager = new CBDashManager();
      System.out.println("[CB] Created Dash Manager");
      this.friendsManager = new FriendsManager();
      this.titleManager = new TitleManager();
      this.borderManager = new WorldBorderManager();
      System.out.println("[CB] Created Friend Manager");
      EventBus eventBus = this.eventBus;
      NetHandler netHandler = this.netHandler;
      eventBus.addEvent(DisconnectEvent.class, obj -> netHandler.onDisconnect(obj));
      eventBus.addEvent(PluginMessageEvent.class, obj -> netHandler.onPluginMessage(obj));
      eventBus.addEvent(CollisionEvent.class, obj -> netHandler.onCollision(obj));
      TitleManager etc = this.titleManager;
      eventBus.addEvent(GuiDrawEvent.class, obj -> etc.onGuiDraw(obj));
      eventBus.addEvent(TickEvent.class, obj -> etc.onTick(obj));
      System.out.println("[CB] Registered network events");
      SimpleReloadableResourceManager.updatepack();
   }

   public void initialize() {
      this.loadFonts();
      System.out.println("[CB] Loaded all fonts");
      this.loadProfiles();
      this.profileInitComplete = true;
      System.out.println("[CB] Loaded " + this.profiles.size() + " custom profiles");
      this.loadVersionData();
      System.out.println("[CB] Loaded client properties");
      this.initAudioDevices();
      System.out.println("[CB] Loaded mojang session status entries");
      try {
         File gameDir = net.minecraft.client.Minecraft.getMinecraft() == null ? new File(".") : net.minecraft.client.Minecraft.getMinecraft().mcDataDir;
         ExternalModuleLoader.load(this, gameDir);
         System.out.println("[CB] Loaded external module integrations");
      } catch (Throwable t) {
         System.out.println("[CB] External module loading failed: " + t);
         t.printStackTrace();
      }
      this.configManager = new ConfigManager();
      try { com.cheatbreaker.client.custom.opt.OptRegistry.init(); } catch (Throwable ignored) {}
      this.configManager.read();
      System.out.println("[CB] Loaded configuration");
      try {
         com.cheatbreaker.client.custom.AngelicaRendererIntegration.logStartupStatus();
      } catch (Throwable t) {
         System.err.println("[YukiRenderer] Init hook failed: " + t);
      }
      System.out.println("[CB] Loaded Overlay Gui");
      OverlayGui.setInstance(new OverlayGui());

      try {
         System.out.println("[CB] Connecting to player assets server");
         this.connectToAssetsServer();
      } catch (Exception var4) {
         var4.printStackTrace();
      }

      System.out.println("[CB] Loaded cb profile handler");
      ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
      ServerStatusThread sessionPinger = new ServerStatusThread();
      scheduler.scheduleAtFixedRate(sessionPinger, 0L, (long)this.globalSettings.reconnectTime, TimeUnit.SECONDS);
      scheduler.scheduleAtFixedRate(() -> {
         try {
            this.saveActiveProfile();
         } catch (Throwable t) {
            t.printStackTrace();
         }
      }, 60L, 60L, TimeUnit.SECONDS);
      Runtime.getRuntime().addShutdownHook(new Thread(() -> {
         try {
            this.saveActiveProfile();
         } catch (Throwable t) {
         }
      }, "Yuki-Profile-Save"));
      System.out.println("[CB] Scheduled session server status updates");
      this.list = new ArrayList<>();
      this.list2 = new ArrayList<>();
      this.getModuleManager().keyStrokes.initialize();
      System.out.println("[CB] Finished startup in " + (System.currentTimeMillis() - this.startTime) + "ms!");
      ClientRef.cb = this;
      new Thread(() -> {
         try {
            while (true) {
               try {
                  if (this.websocket != null) {
                     this.websocket.sentToServer(new WSPacketClientKeySync());
                  }
               } catch (Exception var2x) {
                  var2x.printStackTrace();
               }

               Thread.sleep(30000L);
            }
         } catch (InterruptedException var3x) {
            var3x.printStackTrace();
         }
      }).start();
      String os = System.getProperty("os.name").toLowerCase();
      if (os.contains("win") && (Boolean)ClientRef.cb.getGlobalSettings().showRPC.getValue()) {
         this.connectDiscordIPC();
      }
   }

   public void method_343(String account) {
      if ((Boolean)ClientRef.cb.getGlobalSettings().showServer.getValue()) {
         if (this.string4.toLowerCase().endsWith("lunar.gg")) {
            this.method_342(this.iPCClient, account, this.string4, "lunar", "Lunar Network");
         } else if (this.string4.toLowerCase().endsWith("vipermc.net")) {
            this.method_342(this.iPCClient, account, this.string4, "viper", "ViperMC Network");
         } else if (this.string4.toLowerCase().endsWith("minemen.club")
            || this.string4.toLowerCase().endsWith("mineman.club")
            || this.string4.toLowerCase().endsWith("icantjoinlmfao.club")) {
            this.method_342(this.iPCClient, account, this.string4, "minemen", "Minemen Club");
         } else if (this.string4.toLowerCase().endsWith("pvp.land")) {
            this.method_342(this.iPCClient, account, this.string4, "pvpland", "PvP Land");
         } else if (this.string4.toLowerCase().endsWith("potion.land")) {
            this.method_342(this.iPCClient, account, this.string4, "potionland", "Potion Land");
         } else if (this.string4.toLowerCase().endsWith("veltpvp.com")) {
            this.method_342(this.iPCClient, account, this.string4, "velt", "VeltPvP");
         } else if (this.string4.toLowerCase().endsWith("akuma.gg")) {
            this.method_342(this.iPCClient, account, this.string4, "akuma", "Akuma");
         } else if (ClientRef.mc.isSingleplayer()) {
            this.method_342(this.iPCClient, account, this.string4, "yuki", "singleplayer");
         } else {
            this.method_342(this.iPCClient, account, this.string4, "yuki", "this.IlIllllIIIlIllllIIIIIllII");
         }
      } else {
         this.method_342(this.iPCClient, account, this.string4, "yuki", "Minecraft " + RealmsSharedConstants.VERSION_STRING);
      }
   }

   public void connectDiscordIPC() {
      try {
         this.iPCClient = new IPCClient(733025674423697469L);
         this.iPCClient.setListener(new CheatBreaker.ClientListener(this));
         this.iPCClient.connect();
      } catch (Exception var2) {
      }
   }

   public void method_342(IPCClient client, String state, String server, String largeImage, String serverName) {
      try {
         if (client != null) {
            Minecraft mc = Minecraft.getMinecraft();
            boolean menus = server == null || server.equals("");
            boolean singleplayer = mc.isSingleplayer();
            String details = !menus
               ? "Playing on " + (singleplayer ? "singleplayer" : (serverName.endsWith("Network") ? "the " : "") + serverName)
               : "In Menus";
            Builder var8 = new Builder();
            var8.setState(state)
               .setDetails(details)
               .setStartTimestamp(OffsetDateTime.now())
               .setLargeImage(largeImage, serverName)
               .setSmallImage("yuki", "Yuki Client");
            client.sendRichPresence(var8.build());
            if (!(Boolean)ClientRef.cb.getGlobalSettings().showRPC.getValue()) {
               this.iPCClient.close();
            }
         }
      } catch (Exception var11) {
      }
   }

   public void method_344(String server, String ip, int port) {
      try {
         this.string4 = server;
         this.method_343(Minecraft.getMinecraft().getSession().getUsername());
      } catch (Exception | UnsatisfiedLinkError var5) {
      }

      if (!server.equals(ip + ":" + port)) {
         this.websocket.sendUpdateServer(server);
      } else {
         this.websocket.sendUpdateServer("server");
      }
   }

   public static CheatBreaker getInstance() {
      return instance;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public GlobalSettings getGlobalSettings() {
      return this.globalSettings;
   }

   public String getStatusString() {
      // rewritten by hand from the bytecode (the decompiler failed on this ordinal switch)
      String var1;
      switch (this.statusEnum.ordinal()) {
         case 1:
            var1 = "Away";
            break;
         case 2:
            var1 = "Busy";
            break;
         case 3:
            var1 = "Hidden";
            break;
         case 4:
         default:
            var1 = "Online";
      }

      return var1;
   }

   public void connectToAssetsServer() throws URISyntaxException {
      Minecraft mc = Minecraft.getMinecraft();
      HashMap data = new HashMap();
      data.put("username", mc.getSession().getUsername());
      data.put("playerId", mc.getSession().getPlayerID());
      data.put("version", "1.7.10");
      data.put("gitCommit", string3);
      if (this.string4 != null) {
         data.put("server", this.string4);
      }

      this.websocket = new AssetsWebSocket(new URI("ws://35.139.102.164:8083/connect"), data);
      this.websocket.connect();
   }

   private void loadVersionData() {
      try {
         ResourceLocation var1 = new ResourceLocation("client/properties/app.properties");
         Properties var2 = new Properties();
         InputStream var3 = Minecraft.getMinecraft().getResourceManager().getResource(var1).getInputStream();
         if (var3 == null) {
            return;
         }

         var2.load(var3);
         var3.close();
         string = var2.getProperty("git.commit.id.abbrev");
         string3 = var2.getProperty("git.commit.id");
         string2 = var2.getProperty("git.branch");
      } catch (IOException var41) {
         var41.printStackTrace();
      }
   }

   private void initAudioDevices() {
      this.statusServers.add(new SessionServer("Login", "authserver.mojang.com"));
   }

   private void createDefaultConfigPresets() {
      File profiles = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "config" + File.separator + "client" + File.separator + "profiles");
      if (profiles.exists() || profiles.mkdirs()) {
         for (Object o : this.presetLocations) {
            ResourceLocation var3 = (ResourceLocation)o;
            String var4 = var3.getResourcePath().replaceAll("([a-zA-Z0-9/]+)/", "");
            File var5 = new File(profiles, var4);
            if (!var5.exists()) {
               try {
                  InputStream var6 = Minecraft.getMinecraft().getResourceManager().getResource(var3).getInputStream();
                  Files.copy(var6, var5.toPath());
                  var6.close();
               } catch (IOException var8) {
                  var8.printStackTrace();
               }
            }
         }
      }
   }

   public NetHandler getNetHandler() {
      return this.netHandler;
   }

   public static float method_338() {
      switch (Minecraft.getMinecraft().gameSettings.guiScale) {
         case 0:
            return 2.0F;
         case 1:
            return 0.5F;
         case 2:
         default:
            return 1.0F;
         case 3:
            return 1.5F;
      }
   }

   public void sendSound(String s) {
      this.sendSoundVol(s, 1.0F);
   }

   public void sendSoundVol(String s, float n) {
      if (!(Boolean)this.globalSettings.muteCheatBreakerSounds.getValue()) {
         Minecraft.getMinecraft().getSoundHandler().sndManager.playSound(s, n);
      }
   }

   private void loadProfiles() {
      this.ensureDefaultProfile();
      File var1 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "config" + File.separator + "client" + File.separator + "profiles");
      if (var1.exists()) {
         File[] files = var1.listFiles();
         if (files != null) {
            for (File var5 : files) {
               if (var5 != null && var5.getName().endsWith(".cfg")) {
                  String name = var5.getName().replace(".cfg", "");
                  if (!this.hasProfile(name)) {
                     this.profiles.add(new Profile(name, false));
                  }
               }
            }
         }
      }
      if (this.activeProfile == null) {
         this.activeProfile = this.getDefaultProfile();
      }
   }

   public boolean isProfileInitComplete() {
      return this.profileInitComplete;
   }

   private Profile getDefaultProfile() {
      for (Profile p : this.profiles) {
         if (p != null && "default".equalsIgnoreCase(p.getName())) return p;
      }
      Profile p = new Profile("default", true);
      this.profiles.add(0, p);
      return p;
   }

   private boolean hasProfile(String name) {
      if (name == null) return false;
      for (Profile p : this.profiles) {
         if (p != null && name.equalsIgnoreCase(p.getName())) return true;
      }
      return false;
   }

   private void ensureDefaultProfile() {
      if (this.profiles == null) this.profiles = new ArrayList<>();
      Profile def = this.getDefaultProfile();
      if (this.activeProfile == null) {
         this.activeProfile = def;
      }
   }

   public void saveActiveProfile() {
      try {
         if (this.configManager == null) {
            return;
         }
         Profile active = this.activeProfile;
         if (active != null && active.getName() != null && !active.getName().equalsIgnoreCase("default")) {
            this.configManager.writeProfile(active.getName());
         }
         this.configManager.write();
         Minecraft mc = Minecraft.getMinecraft();
         if (mc != null && mc.gameSettings != null) {
            mc.gameSettings.saveOptions();
         }
      } catch (Throwable t) {
         t.printStackTrace();
      }
   }

   private void loadFonts() {
      this.playBold22px = new CBFontRenderer(resourceLocation, 22.0F);
      this.playRegular22px = new CBFontRenderer(this.resourceLocation4, 22.0F);
      this.playRegular18px = new CBFontRenderer(this.resourceLocation4, 18.0F);
      this.playRegular16px = new CBFontRenderer(this.resourceLocation4, 14.0F);
      this.playRegular12px = new CBFontRenderer(this.resourceLocation4, 12.0F);
      this.playRegular14px = new CBFontRenderer(this.resourceLocation4, 16.0F);
      this.playBold18px = new CBFontRenderer(resourceLocation, 18.0F);
      this.ubuntuMedium16px = new CBFontRenderer(resourceLocation5, 16.0F);
      this.robotoRegular13px = new CBFontRenderer(resourceLocation2, 13.0F);
      this.robotoBold14px = new CBFontRenderer(resourceLocation3, 14.0F);
      this.robotoRegular24px = new CBFontRenderer(resourceLocation2, 24.0F);
   }

   public static String method_333() {
      return string;
   }

   public static String method_351() {
      return string2;
   }

   public static String method_348() {
      return string3;
   }

   private String getNewProfileName(String base) {
      File var2 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "config" + File.separator + "client");
      File var3 = new File(var2 + File.separator + "profiles");
      if (var3.exists() || var3.mkdirs()) {
         File var4 = new File(var3 + File.separator + base + ".cfg");
         if (var4.exists()) {
            return this.getNewProfileName(base + "1");
         }
      }

      return base;
   }

      public void createNewProfile() {
      if (!this.profileInitComplete) {
         return;
      }
      this.ensureDefaultProfile();
      Profile defaultProfileRef = this.getDefaultProfile();
      if (this.activeProfile != null && this.activeProfile != defaultProfileRef) {
         return;
      }
      Profile defaultProfile = new Profile(this.getNewProfileName("Profile 1"), false);
      this.activeProfile = defaultProfile;
      this.profiles.add(defaultProfile);
      if (this.configManager != null) {
         try {
            this.configManager.writeProfile(defaultProfile.getName());
            this.configManager.write();
         } catch (Throwable t) {
            t.printStackTrace();
         }
      }
      Minecraft var2 = Minecraft.getMinecraft();
      if (var2 != null && var2.currentScreen instanceof CBModulesGui) {
         ProfilesListElement var3 = (ProfilesListElement)((CBModulesGui)var2.currentScreen).profilesElement;
         if (var3 != null) {
            var3.method_161();
         }
      }
   }

   public boolean isUsingStaffModules() {
      Iterator var1 = this.getModuleManager().staffModules.iterator();
      if (!var1.hasNext()) {
         return false;
      } else {
         for (AbstractModule var2 = (AbstractModule)var1.next(); !var2.isDefaultState(); var2 = (AbstractModule)var1.next()) {
            if (!var1.hasNext()) {
               return false;
            }
         }

         return true;
      }
   }

   public List method_332() {
      List var1 = new ArrayList();

      for (Cosmetic var3 : this.list) {
         if (var3.getPlayerId().equals(Minecraft.getMinecraft().getSession().getPlayerID())) {
            var1.add(var3);
         }
      }

      for (Cosmetic var3x : this.list2) {
         if (var3x.getPlayerId().equals(Minecraft.getMinecraft().getSession().getPlayerID())) {
            var1.add(var3x);
         }
      }

      return var1;
   }

   public void removeCosmeticsFromPlayer(String playerId) {
      this.list2.removeIf(cape -> cape.getPlayerId().equals(playerId));
      this.list.removeIf(wings -> wings.getPlayerId().equals(playerId));
   }

   public List<Cosmetic> method_352() {
      return this.list;
   }

   public List<Cosmetic> method_341() {
      return this.list2;
   }

   public Cosmetic method_345(UUID uuid) {
      for (Cosmetic cape : this.list2) {
         if (cape.isEquipped() && uuid.toString().equals(cape.getPlayerId())) {
            System.out.println(cape);
            return cape;
         }
      }

      return null;
   }

   public Cosmetic method_340(UUID uuid) {
      Iterator<Cosmetic> wings = this.list.iterator();
      if (!wings.hasNext()) {
         return null;
      } else {
         Cosmetic activeWings;
         for (activeWings = wings.next(); !activeWings.isEquipped() || !uuid.toString().equals(activeWings.getPlayerId()); activeWings = wings.next()) {
            if (!wings.hasNext()) {
               return null;
            }
         }

         return activeWings;
      }
   }

   public EventBus getEventBus() {
      return this.eventBus;
   }

   public ResourceLocation getHeadLocation(String displayName, String uuid) {
      ResourceLocation var3 = this.playerSkins.getOrDefault(displayName, new ResourceLocation("client/heads/" + displayName + ".png"));
      if (!this.playerSkins.containsKey(displayName)) {
         ThreadDownloadImageData var4 = new ThreadDownloadImageData(
            null, "https://minotar.net/helm/" + displayName + "/32.png", new ResourceLocation("client/defaults/steve.png"), null
         );
         Minecraft.getMinecraft().renderEngine.loadTexture(var3, var4);
         this.playerSkins.put(displayName, var3);
      }

      return var3;
   }

   public static String[] method_336() {
      String[] microphones = new String[list3.size()];
      int index = 0;

      for (AudioDevice microphone : (Iterable<AudioDevice>)(Iterable)list3) {
         microphones[index] = microphone.getDescriptor().replace("Primary Sound Capture Driver", "Default");
         index++;
      }

      return microphones;
   }

   public static String method_331(String var0) {
      Iterator var1 = list3.iterator();
      if (!var1.hasNext()) {
         return var0;
      } else {
         AudioDevice var2;
         for (var2 = (AudioDevice)var1.next(); !var2.getDescriptor().equals(var0); var2 = (AudioDevice)var1.next()) {
            if (!var1.hasNext()) {
               return var0;
            }
         }

         return var2.getName();
      }
   }

   public boolean isConsoleAllowed() {
      return true;
   }

   public boolean isAcceptingFriendRequests() {
      return this.acceptingFriendRequests;
   }

   public void setConsoleAllowed(boolean consoleAllowed) {
      this.consoleAllowed = consoleAllowed;
   }

   public void setAcceptingFriendRequests(boolean acceptingFriendRequests) {
      this.acceptingFriendRequests = acceptingFriendRequests;
   }

   public List<String> getConsoleLines() {
      return this.consoleLines;
   }

   public AssetsWebSocket getWebsocket() {
      return this.websocket;
   }

   public void setWebsocket(AssetsWebSocket var1) {
      this.websocket = var1;
   }

   public FriendsManager getFriendsManager() {
      return this.friendsManager;
   }

   public CBDashManager getRadioManager() {
      return this.radioManager;
   }

   public TitleManager getTitleManager() {
      return this.titleManager;
   }

   public WorldBorderManager getBorderManager() {
      return this.borderManager;
   }

   public static List method_335() {
      return list3;
   }

   public Status getStatusEnum() {
      return this.statusEnum;
   }

   public void setStatus(Status cbStatusEnum) {
      this.statusEnum = cbStatusEnum;
   }

   public static ResourceLocation method_349() {
      return resourceLocation;
   }

   public static ResourceLocation method_337() {
      return resourceLocation2;
   }

   public static ResourceLocation method_339() {
      return resourceLocation5;
   }

   public static void method_346(CheatBreaker var0, IPCClient var1, String var2, String var3, String var4, String var5) {
      var0.method_342(var1, var2, var3, var4, var5);
   }

   public static void lIIIIlIIllIIlIIlIIIlIIllI(
      CheatBreaker var0, com.cheatbreaker.shaded.com.jagrosh.discordipc.IPCClient var1, String var2, String var3, String var4, String var5
   ) {
      throw new NoSuchMethodError(
         "not present in the original jar: com.cheatbreaker.client.CheatBreaker.lIIIIlIIllIIlIIlIIIlIIllI(Lcom/cheatbreaker/client/CheatBreaker;Lcom/cheatbreaker/shaded/com/jagrosh/discordipc/IPCClient;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V"
      );
   }

   private static class ClientListener implements IPCListener {
      private final CheatBreaker this$0;

      public ClientListener(CheatBreaker cb) {
         this.this$0 = cb;
      }

      @Override
      public void onReady(IPCClient client) {
         this.this$0.method_342(client, Minecraft.getMinecraft().getSession().getUsername(), "", "yuki", "Yuki Client");
      }
   }
}
