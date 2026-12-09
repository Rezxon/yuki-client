package net.minecraft.stats;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IJsonSerializable;
import net.minecraft.util.TupleIntJsonSerializable;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StatisticsFile extends StatFileWriter {
   private static final Logger logger = LogManager.getLogger();
   private final MinecraftServer field_150890_c;
   private final File field_150887_d;
   private final Set field_150888_e = Sets.newHashSet();
   private int field_150885_f = -300;
   private boolean field_150886_g = false;

   public StatisticsFile(MinecraftServer par1, File par2) {
      this.field_150890_c = par1;
      this.field_150887_d = par2;
   }

   public void func_150882_a() {
      if (this.field_150887_d.isFile()) {
         try {
            this.field_150875_a.clear();
            this.field_150875_a.putAll(this.func_150881_a(FileUtils.readFileToString(this.field_150887_d)));
         } catch (IOException var2) {
            logger.error("Couldn't read statistics file " + this.field_150887_d, var2);
         } catch (JsonParseException var3) {
            logger.error("Couldn't parse statistics file " + this.field_150887_d, var3);
         }
      }
   }

   public void func_150883_b() {
      try {
         FileUtils.writeStringToFile(this.field_150887_d, func_150880_a(this.field_150875_a));
      } catch (IOException var2) {
         logger.error("Couldn't save stats", var2);
      }
   }

   @Override
   public void func_150873_a(EntityPlayer par1, StatBase par2, int par3) {
      int var4 = par2.isAchievement() ? this.writeStat(par2) : 0;
      super.func_150873_a(par1, par2, par3);
      this.field_150888_e.add(par2);
      if (par2.isAchievement() && var4 == 0 && par3 > 0) {
         this.field_150886_g = true;
         if (this.field_150890_c.method_670()) {
            this.field_150890_c
               .getConfigurationManager()
               .sendChatMsg(new ChatComponentTranslation("chat.type.achievement", par1.getFormattedCommandSenderName(), par2.func_150955_j()));
         }
      }
   }

   public Set func_150878_c() {
      HashSet var1 = Sets.newHashSet(this.field_150888_e);
      this.field_150888_e.clear();
      this.field_150886_g = false;
      return var1;
   }

   public Map func_150881_a(String par1) {
      JsonElement var2 = new JsonParser().parse(par1);
      if (!var2.isJsonObject()) {
         return Maps.newHashMap();
      } else {
         JsonObject var3 = var2.getAsJsonObject();
         HashMap var4 = Maps.newHashMap();

         for (Entry var6 : var3.entrySet()) {
            StatBase var7 = StatList.getOneShotStat((String)var6.getKey());
            if (var7 != null) {
               TupleIntJsonSerializable var8 = new TupleIntJsonSerializable();
               if (((JsonElement)var6.getValue()).isJsonPrimitive() && ((JsonElement)var6.getValue()).getAsJsonPrimitive().isNumber()) {
                  var8.setIntegerValue(((JsonElement)var6.getValue()).getAsInt());
               } else if (((JsonElement)var6.getValue()).isJsonObject()) {
                  JsonObject var9 = ((JsonElement)var6.getValue()).getAsJsonObject();
                  if (var9.has("value") && var9.get("value").isJsonPrimitive() && var9.get("value").getAsJsonPrimitive().isNumber()) {
                     var8.setIntegerValue(var9.getAsJsonPrimitive("value").getAsInt());
                  }

                  if (var9.has("progress") && var7.func_150954_l() != null) {
                     try {
                        Constructor var10 = var7.func_150954_l().getConstructor();
                        IJsonSerializable var11 = (IJsonSerializable)var10.newInstance();
                        var11.func_152753_a(var9.get("progress"));
                        var8.setJsonSerializableValue(var11);
                     } catch (Throwable var12) {
                        logger.warn("Invalid statistic progress in " + this.field_150887_d, var12);
                     }
                  }
               }

               var4.put(var7, var8);
            } else {
               logger.warn("Invalid statistic in " + this.field_150887_d + ": Don't know what " + (String)var6.getKey() + " is");
            }
         }

         return var4;
      }
   }

   public static String func_150880_a(Map par1) {
      JsonObject var1 = new JsonObject();

      for (Entry var3 : (Iterable<Entry>)(Iterable)par1.entrySet()) {
         if (((TupleIntJsonSerializable)var3.getValue()).getJsonSerializableValue() != null) {
            JsonObject var4 = new JsonObject();
            var4.addProperty("value", ((TupleIntJsonSerializable)var3.getValue()).getIntegerValue());

            try {
               var4.add("progress", ((TupleIntJsonSerializable)var3.getValue()).getJsonSerializableValue().getSerializableElement());
            } catch (Throwable var6) {
               logger.warn("Couldn't save statistic " + ((StatBase)var3.getKey()).getStatName() + ": error serializing progress", var6);
            }

            var1.add(((StatBase)var3.getKey()).statId, var4);
         } else {
            var1.addProperty(((StatBase)var3.getKey()).statId, ((TupleIntJsonSerializable)var3.getValue()).getIntegerValue());
         }
      }

      return var1.toString();
   }

   public void func_150877_d() {
      for (StatBase var2 : (Iterable<StatBase>)(Iterable)this.field_150875_a.keySet()) {
         this.field_150888_e.add(var2);
      }
   }

   public void func_150876_a(EntityPlayerMP par1) {
      int var2 = this.field_150890_c.getTickCounter();
      HashMap var3 = Maps.newHashMap();
      if (this.field_150886_g || var2 - this.field_150885_f > 300) {
         this.field_150885_f = var2;

         for (StatBase var5 : (Iterable<StatBase>)(Iterable)this.func_150878_c()) {
            var3.put(var5, this.writeStat(var5));
         }
      }

      par1.playerNetServerHandler.sendPacket(new S37PacketStatistics(var3));
   }

   public void func_150884_b(EntityPlayerMP par1) {
      HashMap var2 = Maps.newHashMap();

      for (Achievement var4 : (Iterable<Achievement>)(Iterable)AchievementList.achievementList) {
         if (this.hasAchievementUnlocked(var4)) {
            var2.put(var4, this.writeStat(var4));
            this.field_150888_e.remove(var4);
         }
      }

      par1.playerNetServerHandler.sendPacket(new S37PacketStatistics(var2));
   }

   public boolean func_150879_e() {
      return this.field_150886_g;
   }
}
