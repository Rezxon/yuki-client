package net.minecraftforge.event.entity.living;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.entity.EntityLivingBase;

public class LivingFallEvent extends Event {
   public EntityLivingBase entityLiving;

   @Override
   public void setCanceled(boolean var1) {
   }
}
