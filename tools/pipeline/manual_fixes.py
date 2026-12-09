# Hand-made fixes for decompiler output that does not compile, applied after castfix/postfix.
# Each entry: (file, old, new). Every entry must match exactly once.
import os, sys
R = 'final/src/'
FIX = [
 # --- raw local types the decompiler widened to Object
 ('cbloader/AccessTx.java', 'Object var7 = BY_CLASS.get(var5[1]);', 'List<AccessTx.E> var7 = BY_CLASS.get(var5[1]);'),
 ('cbloader/AccessTx.java', 'BY_CLASS.put(var5[1], (List<AccessTx.E>)var7);', 'BY_CLASS.put(var5[1], var7);'),
 ('cbloader/Audit.java', 'Object var17 = (List)var2.get(var15);', 'List var17 = (List)var2.get(var15);'),
 ('net/minecraft/src/ConnectedTextures.java', 'Object var3 = (List)list.get(id);', 'List var3 = (List)list.get(id);'),
 ('net/minecraft/MinecraftMovementInputHelper.java', 'Object var3 = "";', 'String var3 = "";'),
 ('net/minecraft/item/ItemStack.java', 'Object var5 = this.getDisplayName();', 'String var5 = this.getDisplayName();'),
 ('net/minecraft/item/ItemStack.java', 'var5 = EnumChatFormatting.ITALIC + (String)var5 + EnumChatFormatting.RESET;', 'var5 = EnumChatFormatting.ITALIC + var5 + EnumChatFormatting.RESET;'),
 ('com/cheatbreaker/client/custom/CullingAngelica.java', 'Object var2 = "";', 'String var2 = "";'),
 # --- Setting.getValue() returns Object
 ('com/cheatbreaker/client/custom/PackDisplaySimpleModule.java', ': (this.excludeNeutralColors.getValue() ?', ': ((Boolean)this.excludeNeutralColors.getValue() ?'),
 ('com/cheatbreaker/client/custom/SaturationSimpleModule.java', '|| this.hideExceedingNumbers.getValue()', '|| (Boolean)this.hideExceedingNumbers.getValue()'),
 # --- lambdas over raw collections
 ('com/cheatbreaker/client/event/EventBus.java', 'var3.forEach(consumer -> consumer.accept(event));', 'var3.forEach(consumer -> ((java.util.function.Consumer)consumer).accept(event));'),
 ('com/cheatbreaker/client/util/voicechat/VoiceChat.java', 'var2.forEach(var1x -> {\n            Long var10000 = map.remove(var1x);', 'var2.forEach(var1y -> {\n            Long var10000 = map.remove(var1y);'),
 ('com/cheatbreaker/client/ui/overlay/VoiceChatGui.java', 'var8.sort((voiceUser, voiceUser2) -> {', 'var8.sort((Object voiceUserA, Object voiceUserB) -> {\n         VoiceUser voiceUser = (VoiceUser)voiceUserA, voiceUser2 = (VoiceUser)voiceUserB;'),
 # --- method references the decompiler made from capturing lambdas
 ('com/cheatbreaker/client/util/worldborder/WorldBorderManager.java', '.forEach(this::method_201);', '.forEach(border -> this.method_201(var2, var3, (WorldBorder)border));'),
 ('com/cheatbreaker/client/ui/overlay/OverlayGui.java', 'this.alertList.forEach(this::method_320);', 'this.alertList.forEach(alert -> this.method_320(var4, (Alert)alert));'),
 ('com/cheatbreaker/client/ui/overlay/OverlayGui.java', 'this.alertQueue.forEach(this::method_322);', 'this.alertQueue.forEach(alert -> this.method_322(var4, (Alert)alert));'),
 ('com/cheatbreaker/client/config/option/AbstractOption.java', 'this.optional.ifPresent(AbstractOption::method_178);', 'this.optional.ifPresent(consumer -> AbstractOption.method_178(var1, (Consumer)consumer));'),
 ('com/cheatbreaker/client/nethandler/server/PacketOverrideNametags.java', 'this.tags = buf.readOptional(PacketOverrideNametags::method_122);', 'this.tags = buf.readOptional(() -> PacketOverrideNametags.method_122(buf));'),
 # --- generics restored too narrowly
 ('com/cheatbreaker/client/websocket/server/WSPacketFriendsUpdate.java', 'this.onlineMap.put(var1.readStringFromBuffer(52), ImmutableList.of(', 'this.onlineMap.put(var1.readStringFromBuffer(52), (List)ImmutableList.of('),
 ('com/cheatbreaker/client/websocket/server/WSPacketFriendsUpdate.java', 'this.offlineMap.put(var1.readStringFromBuffer(52), ImmutableList.of(', 'this.offlineMap.put(var1.readStringFromBuffer(52), (List)ImmutableList.of('),
 ('com/cheatbreaker/client/module/type/armourstatus/ArmourStatusDamageComparable.java', 'implements Comparable<ArmourStatusDamageComparable> {', 'implements Comparable {'),
 # --- class shapes Java source cannot express directly
 ('com/cheatbreaker/client/CheatBreaker.java', '   private static class ClientListener implements IPCListener {\n', '   private static class ClientListener implements IPCListener {\n      private final CheatBreaker this$0;\n\n'),
 ('net/minecraft/inventory/ContainerPlayer.java', 'for (final int var7 = 0; var7 < 4; var7++) {', 'for (int var7l = 0; var7l < 4; var7l++) {\n         final int var7 = var7l;'),
 ('com/thevoxelbox/voxelmap/ColorManager.java', 'for (Entry var7 : var4.entrySet()) {', 'for (java.util.Map.Entry var7 : (Iterable<java.util.Map.Entry>)(Iterable)var4.entrySet()) {'),
 ('com/thevoxelbox/voxelmap/WaypointManager.java', '(TreeSet)(Integer)(Integer)var1.descendingSet()', '(Iterable<Integer>)(Iterable)var1.descendingSet()'),
 ('net/minecraft/entity/passive/EntityVillager.java', '            var2.getFirst() >= var2.getSecond()\n               ? (Integer)var2.getFirst()\n               : (Integer)var2.getFirst() + par2.nextInt', '            (Integer)var2.getFirst() >= (Integer)var2.getSecond()\n               ? (Integer)var2.getFirst()\n               : (Integer)var2.getFirst() + par2.nextInt', 2),
 ('net/minecraft/command/PlayerSelector.java', 'return var19.isEmpty() ? new EntityPlayerMP[0] : var19.toArray(', 'return var19.isEmpty() ? new EntityPlayerMP[0] : (EntityPlayerMP[])var19.toArray('),
 ('net/minecraft/command/PlayerSelector.java', 'return var17.isEmpty() ? new EntityPlayerMP[0] : var17.toArray(', 'return var17.isEmpty() ? new EntityPlayerMP[0] : (EntityPlayerMP[])var17.toArray('),
 ('net/minecraft/util/MessageSerializer.java', 'Integer var4 = (Integer)p_encode_1_.channel().<BiMap>attr(NetworkManager.attrKeyConnectionState).get().inverse().get(', 'Integer var4 = (Integer)((BiMap)p_encode_1_.channel().attr(NetworkManager.attrKeyConnectionState).get()).inverse().get('),
 ('net/minecraftforge/common/config/Configuration.java', 'new Property(var6, var5.toArray(new String[0]), Property.typeOf(var7));', 'new Property(var6, (String[])var5.toArray(new String[0]), Property.typeOf(var7));'),
 ('net/minecraft/client/main/Main.java', 'new InetSocketAddress(var25, var23.valueOf(var8))', 'new InetSocketAddress(var25, (Integer)var23.valueOf(var8))'),
 ('net/minecraft/client/main/Main.java', 'for (Entry var36 : new Gson().<Map>fromJson(var23.valueOf(var17), field_152370_a).entrySet()) {', 'for (Entry var36 : (Iterable<Entry>)(Iterable)((Map)new Gson().fromJson((String)var23.valueOf(var17), field_152370_a)).entrySet()) {'),
 ('net/minecraft/client/main/Main.java', 'File var37 = var23.has(var5) ? var23.valueOf(var5) :', 'File var37 = var23.has(var5) ? (File)var23.valueOf(var5) :'),
 ('net/minecraft/client/main/Main.java', 'File var38 = var23.has(var6) ? var23.valueOf(var6) :', 'File var38 = var23.has(var6) ? (File)var23.valueOf(var6) :'),
 # --- CFR output for MobSpawnerBaseLogic (Vineflower crashed on this class)
 ('net/minecraft/tileentity/MobSpawnerBaseLogic.java', '            Object object = new NBTTagCompound();\n            entity.writeToNBTOptional((NBTTagCompound)object);\n            for (String string : (Iterable<String>)(Iterable)this.getRandomEntity().field_98222_b.getKeySet()) {\n                entity2 = this.getRandomEntity().field_98222_b.getTag(string);\n                object.setTag(string, entity2.copy());\n            }', '            NBTTagCompound object = new NBTTagCompound();\n            entity.writeToNBTOptional(object);\n            for (String string : (Iterable<String>)(Iterable)this.getRandomEntity().field_98222_b.getKeySet()) {\n                NBTBase nbtCopy = this.getRandomEntity().field_98222_b.getTag(string);\n                object.setTag(string, nbtCopy.copy());\n            }'),
 ('net/minecraft/tileentity/MobSpawnerBaseLogic.java', '                String string;\n                string = object.getCompoundTag("Riding");', '                NBTTagCompound string;\n                string = object.getCompoundTag("Riding");'),
 ('net/minecraft/tileentity/MobSpawnerBaseLogic.java', 'for (String string2 : string.getKeySet()) {', 'for (String string2 : (Iterable<String>)(Iterable)string.getKeySet()) {'),
 # --- Exceptions attributes stripped by the original obfuscator (compile-time only)
 ('com/cheatbreaker/client/nethandler/Packet.java', 'public abstract void write(ByteBufWrapper var1);', 'public abstract void write(ByteBufWrapper var1) throws IOException;'),
 ('com/cheatbreaker/client/nethandler/Packet.java', 'public abstract void read(ByteBufWrapper var1);', 'public abstract void read(ByteBufWrapper var1) throws IOException;'),
 ('com/cheatbreaker/client/websocket/WSPacket.java', 'public abstract void write(PacketBuffer var1);', 'public abstract void write(PacketBuffer var1) throws java.io.IOException;'),
 ('com/cheatbreaker/client/websocket/WSPacket.java', 'public abstract void read(PacketBuffer var1);', 'public abstract void read(PacketBuffer var1) throws java.io.IOException;'),
 
 # --- the custom PingSimpleModule calls vanilla's pinger, whose UnknownHostException was undeclared in the obfuscated jar
 ('com/cheatbreaker/client/custom/PingSimpleModule.java', 'new Thread(() -> this.checkPing.ping(var1)).start();', 'new Thread(() -> {\n            try {\n               this.checkPing.ping(var1);\n            } catch (java.net.UnknownHostException e) {\n               throw PingSimpleModule.<RuntimeException>sneakyThrow(e); // rethrows unchanged, as the original code did\n            }\n         }).start();'),
 ('com/cheatbreaker/client/custom/PingSimpleModule.java', '   private void getPing(ServerData var1) {', '   @SuppressWarnings("unchecked")\n   private static <T extends Throwable> RuntimeException sneakyThrow(Throwable t) throws T {\n      throw (T)t;\n   }\n\n   private void getPing(ServerData var1) {'),
 # --- ResourcePackRepository.Entry: the custom "FastPacks" code put static members into this inner class, which Java source
 #     only allows in a static nested class; the outer instance becomes an explicit first constructor parameter (same descriptors)
 ('net/minecraft/client/resources/ResourcePackRepository.java', '   public class Entry {\n      private final File resourcePackFile;', '   public static class Entry {\n      public final ResourcePackRepository field_110525_a;\n      private final File resourcePackFile;'),
 ('net/minecraft/client/resources/ResourcePackRepository.java', '      private Entry(File par2) {\n         this.resourcePackFile = par2;', '      private Entry(ResourcePackRepository outer, File par2) {\n         this.field_110525_a = outer;\n         this.resourcePackFile = par2;'),
 ('net/minecraft/client/resources/ResourcePackRepository.java', '      public Entry(File par2, Object par3) {\n         this(par2);', '      public Entry(ResourcePackRepository outer, File par2, Object par3) {\n         this(outer, par2);'),
 ('net/minecraft/client/resources/ResourcePackRepository.java', 'prefetch(ResourcePackRepository.this, par2);', 'prefetch(this.field_110525_a, par2);'),
 ('net/minecraft/client/resources/ResourcePackRepository.java', ': load(ResourcePackRepository.this, this.resourcePackFile);', ': load(this.field_110525_a, this.resourcePackFile);'),
 ('net/minecraft/client/resources/ResourcePackRepository.java', 'new ResourcePackRepository.Entry(var3, null);', 'new ResourcePackRepository.Entry(this, var3, null);'),
 ('net/minecraft/client/gui/GuiScreenResourcePacks.java', '      public final ResourcePackRepository resourcePackRepository;\n', '      public final ResourcePackRepository resourcePackRepository;\n      public final GuiScreenResourcePacks this$0_2;\n'),
 ('com/cheatbreaker/client/custom/OptimizationSettings.java', 'Object var1 = "GPU PRIORITY "', 'String var1 = "GPU PRIORITY "'),
 ('com/cheatbreaker/client/ui/element/type/SettingTypeSwitchMap.java', 'public class SettingTypeSwitchMap {\n', 'public class SettingTypeSwitchMap {\n   public static final int[] $SwitchMap$com$cheatbreaker$client$config$Setting$Type = new int[Setting.Type.values().length];\n\n'),
 ('com/thevoxelbox/voxelmap/ColorManager.java', '         Object var4 = null;\n         Object var5 = ReflectionUtils.getPrivateFieldValueByType(', '         java.util.Map var4 = null;\n         Object var5 = ReflectionUtils.getPrivateFieldValueByType('),
 ('net/minecraft/block/BlockChest.java', 'for (Entity var6 : var0.getEntitiesWithinAABB(', 'for (Entity var6 : (Iterable<Entity>)(Iterable)var0.getEntitiesWithinAABB('),
 ('net/minecraft/src/CapeUtils.java', 'new IImageBuffer(player) {\n            public final WeakReference weakReference;\n\n            {\n               this.weakReference = new WeakReference<>(par1);', 'new IImageBuffer() {\n            public final WeakReference weakReference;\n\n            {\n               this.weakReference = new WeakReference<>(player);'),
]
bad = 0
for e in FIX:
    f, old, new = e[0], e[1], e[2]; want = e[3] if len(e) > 3 else 1
    p = R + f
    if not os.path.exists(p): print('MISSING FILE', f); bad += 1; continue
    s = open(p, encoding='utf-8').read()
    if new in s and old not in new: continue  # already applied
    if old in new and s.count(new) >= want: continue  # insertion already applied
    c = s.count(old)
    if c != want: print('NO UNIQUE MATCH (%d) in %s: %s' % (c, f, old[:70].replace('\n', '\\n'))); bad += 1; continue
    open(p, 'w', encoding='utf-8').write(s.replace(old, new))
# methods the decompiler could not decompile at all: re-written from the bytecode listing it prints
import re
REWRITE = [
 ('com/cheatbreaker/client/CheatBreaker.java', r'   public String getStatusString\(\) \{\n      // \$VF: Couldn\'t be decompiled.*?\n   \}\n',
  '   public String getStatusString() {\n      // rewritten by hand from the bytecode (the decompiler failed on this ordinal switch)\n      String var1;\n      switch (this.statusEnum.ordinal()) {\n         case 1:\n            var1 = "Away";\n            break;\n         case 2:\n            var1 = "Busy";\n            break;\n         case 3:\n            var1 = "Hidden";\n            break;\n         case 4:\n         default:\n            var1 = "Online";\n      }\n\n      return var1;\n   }\n'),
]
for f, pat, rep in REWRITE:
    q = R + f; t = open(q, encoding='utf-8').read(); t2, n = re.subn(pat, lambda m: rep, t, count=1, flags=re.S)
    if n != 1: print('REWRITE FAILED', f); bad += 1
    else: open(q, 'w', encoding='utf-8').write(t2)
print('manual fixes applied', len(FIX) + len(REWRITE) - bad, 'of', len(FIX) + len(REWRITE))
