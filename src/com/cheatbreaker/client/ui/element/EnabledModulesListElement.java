package com.cheatbreaker.client.ui.element;

import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

@Deprecated
public class EnabledModulesListElement extends AbstractModuleListElement {
   public EnabledModulesListElement(int var1, float var2, int var3, int var4, int var5, int var6) {
      super(var1, var2, var3, var4, var5, var6);
   }

   @Override
   public boolean hasSettings(AbstractModule var1) {
      return var1.isIsEditable();
   }

   @Override
   public void handleModuleMouseClick(AbstractModule var1) {
      if (var1.isIsEditable()) {
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         var1.setState(false);
      }
   }
}
