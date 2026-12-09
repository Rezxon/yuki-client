package net.minecraft.entity;

import java.util.Collection;
import java.util.UUID;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SharedMonsterAttributes {
   private static final Logger logger = LogManager.getLogger();
   public static final IAttribute maxHealth = new RangedAttribute("generic.maxHealth", (double)20, 0.0, 1.2790698F * 1.4054691629337213E308)
      .setDescription("Max Health")
      .setShouldWatch(true);
   public static final IAttribute followRange = new RangedAttribute("generic.followRange", (double)32, 0.0, (double)2048).setDescription("Follow Range");
   public static final IAttribute knockbackResistance = new RangedAttribute("generic.knockbackResistance", 0.0, 0.0, 1.0)
      .setDescription("Knockback Resistance");
   public static final IAttribute movementSpeed = new RangedAttribute(
         "generic.movementSpeed", 1.1818181F * 0.592307709377899, 0.0, 1.382840923693315E308 * 1.3F
      )
      .setDescription("Movement Speed")
      .setShouldWatch(true);
   public static final IAttribute attackDamage = new RangedAttribute("generic.attackDamage", (double)2, 0.0, 8.5 * 2.1149330998380184E307);

   public static NBTTagList writeBaseAttributeMapToNBT(BaseAttributeMap par1) {
      NBTTagList var1 = new NBTTagList();

      for (IAttributeInstance var3 : (Iterable<IAttributeInstance>)(Iterable)par1.getAllAttributes()) {
         var1.appendTag(writeAttributeInstanceToNBT(var3));
      }

      return var1;
   }

   private static NBTTagCompound writeAttributeInstanceToNBT(IAttributeInstance par1) {
      NBTTagCompound var1 = new NBTTagCompound();
      IAttribute var2 = par1.getAttribute();
      var1.setString("Name", var2.getAttributeUnlocalizedName());
      var1.setDouble("Base", par1.getBaseValue());
      Collection var3 = par1.func_111122_c();
      if (var3 != null && !var3.isEmpty()) {
         NBTTagList var4 = new NBTTagList();

         for (AttributeModifier var6 : (Iterable<AttributeModifier>)(Iterable)var3) {
            if (var6.isSaved()) {
               var4.appendTag(writeAttributeModifierToNBT(var6));
            }
         }

         var1.setTag("Modifiers", var4);
      }

      return var1;
   }

   private static NBTTagCompound writeAttributeModifierToNBT(AttributeModifier par1) {
      NBTTagCompound var1 = new NBTTagCompound();
      var1.setString("Name", par1.getName());
      var1.setDouble("Amount", par1.getAmount());
      var1.setInteger("Operation", par1.getOperation());
      var1.setLong("UUIDMost", par1.getID().getMostSignificantBits());
      var1.setLong("UUIDLeast", par1.getID().getLeastSignificantBits());
      return var1;
   }

   public static void func_151475_a(BaseAttributeMap par1, NBTTagList par2) {
      for (int var2 = 0; var2 < par2.tagCount(); var2++) {
         NBTTagCompound var3 = par2.getCompoundTagAt(var2);
         IAttributeInstance var4 = par1.getAttributeInstanceByName(var3.getString("Name"));
         if (var4 != null) {
            applyModifiersToAttributeInstance(var4, var3);
         } else {
            logger.warn("Ignoring unknown attribute '" + var3.getString("Name") + "'");
         }
      }
   }

   private static void applyModifiersToAttributeInstance(IAttributeInstance par1, NBTTagCompound par2) {
      par1.setBaseValue(par2.getDouble("Base"));
      if (par2.hasKey("Modifiers", 9)) {
         NBTTagList var2 = par2.getTagList("Modifiers", 10);

         for (int var3 = 0; var3 < var2.tagCount(); var3++) {
            AttributeModifier var4 = readAttributeModifierFromNBT(var2.getCompoundTagAt(var3));
            AttributeModifier var5 = par1.getModifier(var4.getID());
            if (var5 != null) {
               par1.removeModifier(var5);
            }

            par1.applyModifier(var4);
         }
      }
   }

   public static AttributeModifier readAttributeModifierFromNBT(NBTTagCompound par1) {
      UUID var1 = new UUID(par1.getLong("UUIDMost"), par1.getLong("UUIDLeast"));
      return new AttributeModifier(var1, par1.getString("Name"), par1.getDouble("Amount"), par1.getInteger("Operation"));
   }
}
