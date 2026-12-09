package net.minecraftforge.event.entity.player;

import cpw.mods.fml.common.eventhandler.Event;
import java.util.List;
import net.minecraft.item.ItemStack;

public class ItemTooltipEvent extends Event {
   public ItemStack itemStack;
   public List toolTip;
}
