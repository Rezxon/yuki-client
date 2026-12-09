package com.cheatbreaker.client.module.staff;

import com.cheatbreaker.client.config.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;

public class XRayModule extends StaffModule {
   private List<Integer> blocks;
   public Setting opacity;

   public XRayModule(String var1) {
      super(var1);
      this.setStaffModule(true);
      this.blocks = new ArrayList<>();
      Collections.addAll(this.blocks, 14, 15, 16, 15, 56, 129, 52);
      this.opacity = new Setting(this, "Opacity").setValue(45).method_467(15, 255);
   }

   @Override
   public void addAllEvents() {
      super.addAllEvents();
      Minecraft.getMinecraft().renderGlobal.loadRenderers();
   }

   @Override
   public void removeAllEvents() {
      super.removeAllEvents();
      Minecraft.getMinecraft().renderGlobal.loadRenderers();
   }

   public boolean method_535(int n, boolean bl) {
      return !this.isIsEditable() ? bl : this.blocks.contains(n);
   }

   public List<Integer> getBlocks() {
      return this.blocks;
   }
}
