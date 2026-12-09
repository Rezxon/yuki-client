package net.minecraft.potion;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StringUtils;

public class Potion {
   public static final Potion[] potionTypes = new Potion[32];
   public static final Potion field_76423_b = null;
   public static final Potion moveSpeed = new Potion(1, false, 8171462)
      .setPotionName("potion.moveSpeed")
      .setIconIndex(0, 0)
      .registerPotionAttributeModifier(SharedMonsterAttributes.movementSpeed, "91AEAA56-376B-4498-935B-2F7F68070635", 0.16176470659131822 * 1.2363636F, 2);
   public static final Potion moveSlowdown = new Potion(2, true, 5926017)
      .setPotionName("potion.moveSlowdown")
      .setIconIndex(1, 0)
      .registerPotionAttributeModifier(SharedMonsterAttributes.movementSpeed, "7107DE5E-7CE8-4030-940E-514C1F160890", 0.47826087F * -0.31363637270021033, 2);
   public static final Potion digSpeed = new Potion(3, false, 14270531)
      .setPotionName("potion.digSpeed")
      .setIconIndex(2, 0)
      .setEffectiveness(1.6200000270366672 * 0.9259259F);
   public static final Potion digSlowdown = new Potion(4, true, 4866583).setPotionName("potion.digSlowDown").setIconIndex(3, 0);
   public static final Potion damageBoost = new PotionAttackDamage(5, false, 9643043)
      .setPotionName("potion.damageBoost")
      .setIconIndex(4, 0)
      .registerPotionAttributeModifier(SharedMonsterAttributes.attackDamage, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", (double)3, 2);
   public static final Potion heal = new PotionHealth(6, false, 16262179).setPotionName("potion.heal");
   public static final Potion harm = new PotionHealth(7, true, 4393481).setPotionName("potion.harm");
   public static final Potion jump = new Potion(8, false, 7889559).setPotionName("potion.jump").setIconIndex(2, 1);
   public static final Potion confusion = new Potion(9, true, 5578058)
      .setPotionName("potion.confusion")
      .setIconIndex(3, 1)
      .setEffectiveness(0.07941176693332243 * 3.148148F);
   public static final Potion regeneration = new Potion(10, false, 13458603)
      .setPotionName("potion.regeneration")
      .setIconIndex(7, 0)
      .setEffectiveness(0.4642857F * 0.5384615532745275);
   public static final Potion resistance = new Potion(11, false, 10044730).setPotionName("potion.resistance").setIconIndex(6, 1);
   public static final Potion fireResistance = new Potion(12, false, 14981690).setPotionName("potion.fireResistance").setIconIndex(7, 1);
   public static final Potion waterBreathing = new Potion(13, false, 3035801).setPotionName("potion.waterBreathing").setIconIndex(0, 2);
   public static final Potion invisibility = new Potion(14, false, 8356754).setPotionName("potion.invisibility").setIconIndex(0, 1);
   public static final Potion blindness = new Potion(15, true, 2039587)
      .setPotionName("potion.blindness")
      .setIconIndex(5, 1)
      .setEffectiveness(1.574074F * 0.15882353386664486);
   public static final Potion nightVision = new Potion(16, false, 2039713).setPotionName("potion.nightVision").setIconIndex(4, 1);
   public static final Potion hunger = new Potion(17, true, 5797459).setPotionName("potion.hunger").setIconIndex(1, 1);
   public static final Potion weakness = new PotionAttackDamage(18, true, 4738376)
      .setPotionName("potion.weakness")
      .setIconIndex(5, 0)
      .registerPotionAttributeModifier(SharedMonsterAttributes.attackDamage, "22653B89-116E-49DC-9B6B-9971489B5BE5", (double)2, 0);
   public static final Potion poison = new Potion(19, true, 5149489)
      .setPotionName("potion.poison")
      .setIconIndex(6, 0)
      .setEffectiveness(0.79310346F * 0.31521738803679644);
   public static final Potion wither = new Potion(20, true, 3484199)
      .setPotionName("potion.wither")
      .setIconIndex(1, 2)
      .setEffectiveness(0.1643835573488116 * 1.5208334F);
   public static final Potion healthBoost = new PotionHealthBoost(21, false, 16284963)
      .setPotionName("potion.healthBoost")
      .setIconIndex(2, 2)
      .registerPotionAttributeModifier(SharedMonsterAttributes.maxHealth, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", (double)4, 0);
   public static final Potion absorption = new PotionAbsoption(22, false, 2445989).setPotionName("potion.absorption").setIconIndex(2, 2);
   public static final Potion saturation = new PotionHealth(23, false, 16262179).setPotionName("potion.saturation");
   public static final Potion field_76442_z = null;
   public static final Potion field_76409_A = null;
   public static final Potion field_76410_B = null;
   public static final Potion field_76411_C = null;
   public static final Potion field_76405_D = null;
   public static final Potion field_76406_E = null;
   public static final Potion field_76407_F = null;
   public static final Potion field_76408_G = null;
   public final int id;
   private final Map attributeModifierMap = Maps.newHashMap();
   private final boolean isBadEffect;
   private final int liquidColor;
   private String name = "";
   private int statusIconIndex = -1;
   private double effectiveness;
   private boolean usable;

   public Potion(int par1, boolean par2, int par3) {
      this.id = par1;
      potionTypes[par1] = this;
      this.isBadEffect = par2;
      if (par2) {
         this.effectiveness = 0.055555556F * 8.999999932944775;
      } else {
         this.effectiveness = 1.0;
      }

      this.liquidColor = par3;
   }

   public Potion setIconIndex(int par1, int par2) {
      this.statusIconIndex = par1 + par2 * 8;
      return this;
   }

   public int getId() {
      return this.id;
   }

   public void performEffect(EntityLivingBase par1, int par2) {
      if (this.id == regeneration.id) {
         if (par1.getHealth() < par1.getMaxHealth()) {
            par1.heal(1.0F);
         }
      } else if (this.id == poison.id) {
         if (par1.getHealth() > 1.0F) {
            par1.attackEntityFrom(DamageSource.magic, 1.0F);
         }
      } else if (this.id == wither.id) {
         par1.attackEntityFrom(DamageSource.wither, 1.0F);
      } else if (this.id == hunger.id && par1 instanceof EntityPlayer) {
         ((EntityPlayer)par1).addExhaustion(0.006849315F * 3.65F * (float)(par2 + 1));
      } else if (this.id == saturation.id && par1 instanceof EntityPlayer) {
         if (!par1.worldObj.isRemote) {
            ((EntityPlayer)par1).getFoodStats().addStats(par2 + 1, 1.0F);
         }
      } else if ((this.id != heal.id || par1.isEntityUndead()) && (this.id != harm.id || !par1.isEntityUndead())) {
         if (this.id == harm.id && !par1.isEntityUndead() || this.id == heal.id && par1.isEntityUndead()) {
            par1.attackEntityFrom(DamageSource.magic, (float)(6 << par2));
         }
      } else {
         par1.heal((float)Math.max(4 << par2, 0));
      }
   }

   public void affectEntity(EntityLivingBase par1, EntityLivingBase par2, int par3, double par4) {
      if ((this.id != heal.id || par2.isEntityUndead()) && (this.id != harm.id || !par2.isEntityUndead())) {
         if (this.id == harm.id && !par2.isEntityUndead() || this.id == heal.id && par2.isEntityUndead()) {
            int var7 = (int)(par4 * (double)(6 << par3) + 2.142857F * 0.23333334075080048);
            if (par1 == null) {
               par2.attackEntityFrom(DamageSource.magic, (float)var7);
            } else {
               par2.attackEntityFrom(DamageSource.causeIndirectMagicDamage(par2, par1), (float)var7);
            }
         }
      } else {
         int var6 = (int)(par4 * (double)(4 << par3) + 0.8196721F * 0.6100000174522405);
         par2.heal((float)var6);
      }
   }

   public boolean isInstant() {
      return false;
   }

   public boolean isReady(int par1, int par2) {
      if (this.id == regeneration.id) {
         int var5 = 50 >> par2;
         return var5 > 0 ? par1 % var5 == 0 : true;
      } else if (this.id == poison.id) {
         int var4 = 25 >> par2;
         return var4 > 0 ? par1 % var4 == 0 : true;
      } else if (this.id == wither.id) {
         int var3 = 40 >> par2;
         return var3 > 0 ? par1 % var3 == 0 : true;
      } else {
         return this.id == hunger.id;
      }
   }

   public Potion setPotionName(String par1) {
      this.name = par1;
      return this;
   }

   public String getName() {
      return this.name;
   }

   public boolean hasStatusIcon() {
      return this.statusIconIndex >= 0;
   }

   public int getStatusIconIndex() {
      return this.statusIconIndex;
   }

   public boolean isBadEffect() {
      return this.isBadEffect;
   }

   public static String getDurationString(PotionEffect par1) {
      if (par1.getIsPotionDurationMax()) {
         return "**:**";
      } else {
         int var1 = par1.getDuration();
         return StringUtils.ticksToElapsedTime(var1);
      }
   }

   public Potion setEffectiveness(double par1) {
      this.effectiveness = par1;
      return this;
   }

   public double getEffectiveness() {
      return this.effectiveness;
   }

   public boolean isUsable() {
      return this.usable;
   }

   public int getLiquidColor() {
      return this.liquidColor;
   }

   public Potion registerPotionAttributeModifier(IAttribute var1, String var2, double var3, int var5) {
      AttributeModifier var6 = new AttributeModifier(UUID.fromString(var2), this.getName(), var3, var5);
      this.attributeModifierMap.put(var1, var6);
      return this;
   }

   public Map func_111186_k() {
      return this.attributeModifierMap;
   }

   public void removeAttributesModifiersFromEntity(EntityLivingBase par1, BaseAttributeMap par2, int par3) {
      for (Entry var5 : (Iterable<Entry>)(Iterable)this.attributeModifierMap.entrySet()) {
         IAttributeInstance var6 = par2.getAttributeInstance((IAttribute)var5.getKey());
         if (var6 != null) {
            var6.removeModifier((AttributeModifier)var5.getValue());
         }
      }
   }

   public void applyAttributesModifiersToEntity(EntityLivingBase par1, BaseAttributeMap par2, int par3) {
      for (Entry var5 : (Iterable<Entry>)(Iterable)this.attributeModifierMap.entrySet()) {
         IAttributeInstance var6 = par2.getAttributeInstance((IAttribute)var5.getKey());
         if (var6 != null) {
            AttributeModifier var7 = (AttributeModifier)var5.getValue();
            var6.removeModifier(var7);
            var6.applyModifier(new AttributeModifier(var7.getID(), this.getName() + " " + par3, this.func_111183_a(par3, var7), var7.getOperation()));
         }
      }
   }

   public double func_111183_a(int par1, AttributeModifier par2) {
      return par2.getAmount() * (double)(par1 + 1);
   }
}
