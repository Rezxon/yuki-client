package com.cheatbreaker.client.util.discord;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.shaded.com.jagrosh.discordipc.IPCClient;
import com.cheatbreaker.shaded.com.jagrosh.discordipc.IPCListener;
import net.minecraft.client.Minecraft;

public class DiscordRPCListener implements IPCListener {
   public final CheatBreaker cheatBreaker;

   public DiscordRPCListener(CheatBreaker var1) {
      this.cheatBreaker = var1;
   }

   @Override
   public void onReady(IPCClient var1) {
      CheatBreaker.lIIIIlIIllIIlIIlIIIlIIllI(this.cheatBreaker, var1, Minecraft.getMinecraft().getSession().getUsername(), "", "yuki", "Yuki Client");
   }
}
