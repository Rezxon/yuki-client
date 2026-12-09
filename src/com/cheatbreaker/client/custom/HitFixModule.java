package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.util.ResourceLocation;

public class HitFixModule extends AbstractModule {
   private boolean syncing;

   public HitFixModule() {
      super("HitFix");
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/swordblur.png"), 32, 32);
      this.setDescription("Faster hit registration. Drains incoming packets every frame so your hits land sooner.");
      this.setCreators(new String[]{"HitFix"});
      this.syncFromHitFix();
   }

   public void syncFromHitFix() {
      this.syncing = true;

      try {
         this.setDefaultState(HitFix.isEnabled());
      } finally {
         this.syncing = false;
      }
   }

   @Override
   public void setState(boolean var1) {
      this.setDefaultState(var1);
   }

   @Override
   public void addAllEvents() {
      super.addAllEvents();
      if (!this.syncing) {
         HitFix.setEnabled(true);
      }
   }

   @Override
   public void removeAllEvents() {
      super.removeAllEvents();
      if (!this.syncing) {
         HitFix.setEnabled(false);
      }
   }
}
