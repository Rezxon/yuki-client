package net.minecraft.server.management;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PreYggdrasilConverter {
   private static final Logger LOGGER = LogManager.getLogger();
   public static final File OLD_IPBAN_FILE = new File("banned-ips.txt");
   public static final File OLD_PLAYERBAN_FILE = new File("banned-players.txt");
   public static final File OLD_OPS_FILE = new File("ops.txt");
   public static final File OLD_WHITELIST_FILE = new File("white-list.txt");

   private static void lookupNames(MinecraftServer server, Collection names, ProfileLookupCallback callback) {
      String[] var3 = Iterators.toArray(Iterators.filter(names.iterator(), new Predicate() {
         public boolean func_152733_a(String par1) {
            return !StringUtils.isNullOrEmpty(par1);
         }

         @Override
         public boolean apply(Object p_apply_1_) {
            return this.func_152733_a((String)p_apply_1_);
         }
      }), String.class);
      if (server.isServerInOnlineMode()) {
         server.getGameProfileRepository().findProfilesByNames(var3, Agent.MINECRAFT, callback);
      } else {
         for (String var7 : var3) {
            UUID var8 = EntityPlayer.getUUID(new GameProfile((UUID)null, var7));
            GameProfile var9 = new GameProfile(var8, var7);
            callback.onProfileLookupSucceeded(var9);
         }
      }
   }

   public static String func_152719_a(String par1) {
      if (!StringUtils.isNullOrEmpty(par1) && par1.length() <= 16) {
         final MinecraftServer var1 = MinecraftServer.getServer();
         GameProfile var2 = var1.getPlayerProfileCache().getGameProfileForUsername(par1);
         if (var2 != null && var2.getId() != null) {
            return var2.getId().toString();
         } else if (!var1.isSinglePlayer() && var1.isServerInOnlineMode()) {
            final ArrayList var3 = Lists.newArrayList();
            ProfileLookupCallback var4 = new ProfileLookupCallback() {
               @Override
               public void onProfileLookupSucceeded(GameProfile p_onProfileLookupSucceeded_1_) {
                  var1.getPlayerProfileCache().func_152649_a(p_onProfileLookupSucceeded_1_);
                  var3.add(p_onProfileLookupSucceeded_1_);
               }

               @Override
               public void onProfileLookupFailed(GameProfile p_onProfileLookupFailed_1_, Exception p_onProfileLookupFailed_2_) {
                  PreYggdrasilConverter.LOGGER
                     .warn("Could not lookup user whitelist entry for " + p_onProfileLookupFailed_1_.getName(), p_onProfileLookupFailed_2_);
               }
            };
            lookupNames(var1, Lists.newArrayList(par1), var4);
            return var3.size() > 0 && ((GameProfile)var3.get(0)).getId() != null ? ((GameProfile)var3.get(0)).getId().toString() : "";
         } else {
            return EntityPlayer.getUUID(new GameProfile((UUID)null, par1)).toString();
         }
      } else {
         return par1;
      }
   }
}
