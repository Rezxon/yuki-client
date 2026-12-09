package net.minecraft.client.resources.data;

import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AnimationMetadataSection implements IMetadataSection {
   private final List animationFrames;
   private final int frameWidth;
   private final int frameHeight;
   private final int frameTime;

   public AnimationMetadataSection(List par1, int par2, int par3, int par4) {
      this.animationFrames = par1;
      this.frameWidth = par2;
      this.frameHeight = par3;
      this.frameTime = par4;
   }

   public int getFrameHeight() {
      return this.frameHeight;
   }

   public int getFrameWidth() {
      return this.frameWidth;
   }

   public int getFrameCount() {
      return this.animationFrames.size();
   }

   public int getFrameTime() {
      return this.frameTime;
   }

   private AnimationFrame getAnimationFrame(int par1) {
      return (AnimationFrame)this.animationFrames.get(par1);
   }

   public int getFrameTimeSingle(int par1) {
      AnimationFrame var2 = this.getAnimationFrame(par1);
      return var2.hasNoTime() ? this.frameTime : var2.getFrameTime();
   }

   public boolean frameHasTime(int par1) {
      return !((AnimationFrame)this.animationFrames.get(par1)).hasNoTime();
   }

   public int getFrameIndex(int par1) {
      return ((AnimationFrame)this.animationFrames.get(par1)).getFrameIndex();
   }

   public Set getFrameIndexSet() {
      HashSet var1 = Sets.newHashSet();

      for (AnimationFrame var3 : (Iterable<AnimationFrame>)(Iterable)this.animationFrames) {
         var1.add(var3.getFrameIndex());
      }

      return var1;
   }
}
