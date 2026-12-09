package com.cheatbreaker.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

public class FpsLimiterHelp {
   public static void sendMessage() {
      ChatComponentText var2 = new ChatComponentText(
         EnumChatFormatting.RED
            + "[C"
            + EnumChatFormatting.WHITE
            + "B"
            + EnumChatFormatting.RED
            + "] "
            + EnumChatFormatting.RESET
            + EnumChatFormatting.GRAY
            + "FPS limiting is handled by the client frame pacing system."
      );
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var2);
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(EnumChatFormatting.GRAY + "Frame pacing modes: VANILLA, ADAPTIVE VSYNC, MAILBOX / TRIPLE BUFFER, UNCAPPED + PACED"));
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(EnumChatFormatting.GRAY + "Use the client settings (or /cb limitfps) to control the frame rate."));
      String s = EnumChatFormatting.RED + "- " + EnumChatFormatting.WHITE;
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(s + "/cb limitfps <on|off>"));
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(s + "Toggles the FPS limiter."));
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(s + "/cb limitfps <amount>"));
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(s + "Sets the limited FPS amount."));
   }
}
