package net.minecraft.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public interface IWorldAccess {
   void markBlockForUpdate(int var1, int var2, int var3);

   void markBlockForRenderUpdate(int var1, int var2, int var3);

   void markBlockRangeForRenderUpdate(int p_147585_1_, int p_147585_2_, int p_147585_3_, int p_147585_4_, int p_147585_5_, int p_147585_6_);

   void playSound(String soundName, double x, double y, double z, float volume, float pitch);

   void playSoundToNearExcept(
      EntityPlayer p_85102_1_, String p_85102_2_, double p_85102_3_, double p_85102_5_, double p_85102_7_, float p_85102_9_, float p_85102_10_
   );

   void spawnParticle(String p_72708_1_, double p_72708_2_, double p_72708_4_, double p_72708_6_, double p_72708_8_, double p_72708_10_, double p_72708_12_);

   void onEntityCreate(Entity var1);

   void onEntityDestroy(Entity var1);

   void playRecord(String p_72702_1_, int p_72702_2_, int p_72702_3_, int p_72702_4_);

   void broadcastSound(int var1, int var2, int var3, int var4, int var5);

   void playAuxSFX(EntityPlayer p_72706_1_, int p_72706_2_, int p_72706_3_, int p_72706_4_, int p_72706_5_, int p_72706_6_);

   void destroyBlockPartially(int var1, int var2, int var3, int var4, int var5);

   void onStaticEntitiesChanged();
}
