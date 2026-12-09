package net.minecraft.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S25PacketBlockBreakAnim;
import net.minecraft.network.play.server.S28PacketEffect;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.server.MinecraftServer;

public class WorldManager implements IWorldAccess {
   private MinecraftServer mcServer;
   private WorldServer theWorldServer;

   public WorldManager(MinecraftServer par1, WorldServer par2) {
      this.mcServer = par1;
      this.theWorldServer = par2;
   }

   @Override
   public void spawnParticle(String par1, double par2, double par3, double par4, double par5, double par6, double par7) {
   }

   @Override
   public void onEntityCreate(Entity par1) {
      this.theWorldServer.getEntityTracker().addEntityToTracker(par1);
   }

   @Override
   public void onEntityDestroy(Entity par1) {
      this.theWorldServer.getEntityTracker().untrackEntity(par1);
   }

   @Override
   public void playSound(String soundName, double x, double y, double z, float volume, float pitch) {
      this.mcServer
         .getConfigurationManager()
         .sendToAllNear(
            x,
            y,
            z,
            volume > 1.0F ? (double)((float)16 * volume) : (double)16,
            this.theWorldServer.provider.dimensionId,
            new S29PacketSoundEffect(soundName, x, y, z, volume, pitch)
         );
   }

   @Override
   public void playSoundToNearExcept(EntityPlayer par1, String par2, double par3, double par4, double par5, float par6, float par7) {
      this.mcServer
         .getConfigurationManager()
         .sendToAllNearExcept(
            par1,
            par3,
            par4,
            par5,
            par6 > 1.0F ? (double)((float)16 * par6) : (double)16,
            this.theWorldServer.provider.dimensionId,
            new S29PacketSoundEffect(par2, par3, par4, par5, par6, par7)
         );
   }

   @Override
   public void markBlockRangeForRenderUpdate(int par1, int par2, int par3, int par4, int par5, int par6) {
   }

   @Override
   public void markBlockForUpdate(int par1, int par2, int par3) {
      this.theWorldServer.getPlayerManager().markBlockForUpdate(par1, par2, par3);
   }

   @Override
   public void markBlockForRenderUpdate(int par1, int par2, int par3) {
   }

   @Override
   public void playRecord(String par1, int par2, int par3, int par4) {
   }

   @Override
   public void playAuxSFX(EntityPlayer par1, int par2, int par3, int par4, int par5, int par6) {
      this.mcServer
         .getConfigurationManager()
         .sendToAllNearExcept(
            par1,
            (double)par3,
            (double)par4,
            (double)par5,
            (double)64,
            this.theWorldServer.provider.dimensionId,
            new S28PacketEffect(par2, par3, par4, par5, par6, false)
         );
   }

   @Override
   public void broadcastSound(int par1, int par2, int par3, int par4, int par5) {
      this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S28PacketEffect(par1, par2, par3, par4, par5, true));
   }

   @Override
   public void destroyBlockPartially(int par1, int par2, int par3, int par4, int par5) {
      for (EntityPlayerMP var7 : (Iterable<EntityPlayerMP>)(Iterable)this.mcServer.getConfigurationManager().playerEntityList) {
         if (var7 != null && var7.worldObj == this.theWorldServer && var7.getEntityId() != par1) {
            double var8 = (double)par2 - var7.posX;
            double var10 = (double)par3 - var7.posY;
            double var12 = (double)par4 - var7.posZ;
            if (var8 * var8 + var10 * var10 + var12 * var12 < (double)1024) {
               var7.playerNetServerHandler.sendPacket(new S25PacketBlockBreakAnim(par1, par2, par3, par4, par5));
            }
         }
      }
   }

   @Override
   public void onStaticEntitiesChanged() {
   }
}
