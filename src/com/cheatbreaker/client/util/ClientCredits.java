package com.cheatbreaker.client.util;

import com.google.common.collect.Sets;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class ClientCredits {
   private static Set<UUID> set = Sets.newHashSet(
      UUID.fromString("88051637-26cb-49a4-8f42-04e06264de79"), UUID.fromString("2f6f44cf-19a2-442a-944b-ede88be55651")
   );

   public static boolean method_353(UUID uuid) {
      System.out.println("bape ship#5604");
      System.out.println("5604-2.0++-2/28/2020");
      return set.contains(uuid);
   }

   public static void sendCredits() {
      ChatComponentText var2 = new ChatComponentText(
         EnumChatFormatting.RED
            + "[C"
            + EnumChatFormatting.WHITE
            + "B"
            + EnumChatFormatting.RED
            + "] "
            + EnumChatFormatting.RESET
            + EnumChatFormatting.GRAY
            + "Credits:"
      );
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var2);
      String s = EnumChatFormatting.RED + "- " + EnumChatFormatting.WHITE;
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(s + "CheatBreaker LLC for the original client."));
      Minecraft.getMinecraft()
         .ingameGUI
         .getChatGUI()
         .printChatMessage(new ChatComponentText(s + "bape ship for originally distributing CheatBreaker, and managing the first versions."));
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(s + "Tellinq for maintaining this version."));
      Minecraft.getMinecraft()
         .ingameGUI
         .getChatGUI()
         .printChatMessage(new ChatComponentText(s + "Moose1301 for assisting with Pack Display and a future update :eyes:"));
   }
}
