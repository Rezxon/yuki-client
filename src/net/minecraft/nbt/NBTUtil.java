package net.minecraft.nbt;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.util.UUID;
import net.minecraft.util.StringUtils;

public final class NBTUtil {
   public static GameProfile readGameProfileFromNBT(NBTTagCompound compound) {
      String var1 = null;
      String var2 = null;
      if (compound.hasKey("Name", 8)) {
         var1 = compound.getString("Name");
      }

      if (compound.hasKey("Id", 8)) {
         var2 = compound.getString("Id");
      }

      if (StringUtils.isNullOrEmpty(var1) && StringUtils.isNullOrEmpty(var2)) {
         return null;
      } else {
         UUID var3;
         try {
            var3 = UUID.fromString(var2);
         } catch (Throwable var12) {
            var3 = null;
         }

         GameProfile var4 = new GameProfile(var3, var1);
         if (compound.hasKey("Properties", 10)) {
            NBTTagCompound var5 = compound.getCompoundTag("Properties");

            for (String var7 : (Iterable<String>)(Iterable)var5.getKeySet()) {
               NBTTagList var8 = var5.getTagList(var7, 10);

               for (int var9 = 0; var9 < var8.tagCount(); var9++) {
                  NBTTagCompound var10 = var8.getCompoundTagAt(var9);
                  String var11 = var10.getString("Value");
                  if (var10.hasKey("Signature", 8)) {
                     var4.getProperties().put(var7, new Property(var7, var11, var10.getString("Signature")));
                  } else {
                     var4.getProperties().put(var7, new Property(var7, var11));
                  }
               }
            }
         }

         return var4;
      }
   }

   public static void writeGameProfileToNBT(NBTTagCompound compound, GameProfile profile) {
      if (!StringUtils.isNullOrEmpty(profile.getName())) {
         compound.setString("Name", profile.getName());
      }

      if (profile.getId() != null) {
         compound.setString("Id", profile.getId().toString());
      }

      if (!profile.getProperties().isEmpty()) {
         NBTTagCompound var2 = new NBTTagCompound();

         for (String var4 : profile.getProperties().keySet()) {
            NBTTagList var5 = new NBTTagList();

            for (Property var8 : profile.getProperties().get(var4)) {
               NBTTagCompound var6 = new NBTTagCompound();
               var6.setString("Value", var8.getValue());
               if (var8.hasSignature()) {
                  var6.setString("Signature", var8.getSignature());
               }

               var5.appendTag(var6);
            }

            var2.setTag(var4, var5);
         }

         compound.setTag("Properties", var2);
      }
   }
}
