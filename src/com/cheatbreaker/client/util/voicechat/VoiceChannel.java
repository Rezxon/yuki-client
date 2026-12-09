package com.cheatbreaker.client.util.voicechat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.util.EnumChatFormatting;

public class VoiceChannel {
   private final UUID uuid;
   private final String string;
   private final List<VoiceUser> voiceUsers = new ArrayList<>();
   private final List<UUID> listeningList = new ArrayList<>();

   public VoiceChannel(UUID uuid, String string) {
      this.uuid = uuid;
      this.string = string;
   }

   public VoiceUser getOrCreateVoiceUser(UUID uuid, String string) {
      VoiceUser var3 = new VoiceUser(uuid, EnumChatFormatting.getTextWithoutFormattingCodes(string));
      if (!this.isInChannel(uuid)) {
         this.voiceUsers.add(var3);
      }

      return var3;
   }

   public boolean method_558(UUID uUID) {
      return this.voiceUsers.removeIf(voiceUser -> voiceUser.getUUID().equals(uUID));
   }

   public void addToListening(UUID uuid, String string) {
      if (this.isInChannel(uuid)) {
         this.listeningList.add(uuid);
      }
   }

   public boolean removeListener(UUID uUID) {
      return this.listeningList.removeIf(var1xx -> var1xx.equals(uUID));
   }

   public boolean isListening(UUID uUID) {
      return this.listeningList.stream().anyMatch(var1xx -> var1xx.equals(uUID));
   }

   public boolean isInChannel(UUID uUID) {
      return this.voiceUsers.stream().anyMatch(var1xx -> var1xx.getUUID().equals(uUID));
   }

   public UUID getUUID() {
      return this.uuid;
   }

   public String getString() {
      return this.string;
   }

   public List<VoiceUser> getUsers() {
      return this.voiceUsers;
   }
}
