package com.cheatbreaker.client.module.type;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.module.ModuleRule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.util.ClientRef;
import com.thevoxelbox.voxelmap.VoxelMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

public class MiniMapModule extends AbstractModule {
   private final VoxelMap voxelMap;
   public static ModuleRule state = ModuleRule.MINIMAP_NOT_ALLOWED;

   public VoxelMap getVoxelMap() {
      return this.voxelMap;
   }

   public MiniMapModule() {
      super("Waypoints");
      this.setDefaultState(false);
      this.enabled = false;
      this.setDefaultAnchor(CBGuiAnchor.RIGHT_TOP);
      VoxelMap map = null;
      try {
         map = new VoxelMap(true, true);
      } catch (Throwable t) {
         System.err.println("[CB] MiniMap/VoxelMap init failed, disabling minimap integration");
         t.printStackTrace();
      }
      this.voxelMap = map;
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/zans.png"), 42, 42);
      this.setDescription("Adds a minimap on the top right and allows you to manage waypoints.");
      this.setCreators(new String[]{"Zan"});
      this.addEvent(GuiDrawEvent.class, this::method_42);
   }

   @Override
   public void addAllEvents() {
      super.addAllEvents();
      if (state == ModuleRule.MINIMAP_NOT_ALLOWED) {
         ClientRef.cb
            .getModuleManager()
            .notifications
            .queueNotification("Error", "&4Minimap &fis not allowed on this server. Some functions may not work.", 4000L);
      }
   }

   private void method_42(Object var1) {
      if (this.voxelMap == null) return;
      float var2 = 1.0F / CheatBreaker.method_338();
      switch (this.voxelMap.getMapOptions().field_641) {
         case 0:
            if (this.getGuiAnchor() != CBGuiAnchor.LEFT_TOP) {
               this.setAnchor(CBGuiAnchor.LEFT_TOP);
            }
            break;
         case 1:
            if (this.getGuiAnchor() != CBGuiAnchor.RIGHT_TOP) {
               this.setAnchor(CBGuiAnchor.RIGHT_TOP);
            }
            break;
         case 2:
            if (this.getGuiAnchor() != CBGuiAnchor.RIGHT_BOTTOM) {
               this.setAnchor(CBGuiAnchor.RIGHT_BOTTOM);
            }
            break;
         case 3:
            if (this.getGuiAnchor() != CBGuiAnchor.LEFT_BOTTOM) {
               this.setAnchor(CBGuiAnchor.LEFT_BOTTOM);
            }
      }

      switch (this.voxelMap.getMapOptions().field_640) {
         case -1:
            this.setTranslations((float)((int)(-5.0F * var2)), (float)((int)(5.0F * var2)));
            this.setDimensions((float)((int)(100.0F * var2)), (float)((int)(100.0F * var2)));
            break;
         case 0:
            this.setTranslations((float)((int)(-5.0F * var2)), (float)((int)(5.0F * var2)));
            this.setDimensions((float)((int)(135.0F * var2)), (float)((int)(135.0F * var2)));
            break;
         case 1:
            this.setTranslations((float)((int)(-5.0F * var2)), (float)((int)(5.0F * var2)));
            this.setDimensions((float)((int)(175.0F * var2)), (float)((int)(175.0F * var2)));
      }

      this.voxelMap.onTickInGame(Minecraft.getMinecraft());
   }
}
