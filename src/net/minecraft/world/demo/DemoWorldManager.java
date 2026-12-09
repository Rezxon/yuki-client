package net.minecraft.world.demo;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

public class DemoWorldManager extends ItemInWorldManager {
   private boolean field_73105_c;
   private boolean demoTimeExpired;
   private int field_73104_e;
   private int field_73102_f;

   public DemoWorldManager(World par1) {
      super(par1);
   }

   @Override
   public void updateBlockRemoving() {
      super.updateBlockRemoving();
      this.field_73102_f++;
      long var1 = this.theWorld.getTotalWorldTime();
      long var3 = var1 / 24000L + 1L;
      if (!this.field_73105_c && this.field_73102_f > 20) {
         this.field_73105_c = true;
         this.thisPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(5, 0.0F));
      }

      this.demoTimeExpired = var1 > 120500L;
      if (this.demoTimeExpired) {
         this.field_73104_e++;
      }

      if (var1 % 24000L == 500L) {
         if (var3 <= 6L) {
            this.thisPlayerMP.addChatMessage(new ChatComponentTranslation("demo.day." + var3));
         }
      } else if (var3 == 1L) {
         if (var1 == 100L) {
            this.thisPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(5, (float)101));
         } else if (var1 == 175L) {
            this.thisPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(5, (float)102));
         } else if (var1 == 250L) {
            this.thisPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(5, (float)103));
         }
      } else if (var3 == 5L && var1 % 24000L == 22000L) {
         this.thisPlayerMP.addChatMessage(new ChatComponentTranslation("demo.day.warning"));
      }
   }

   private void sendDemoReminder() {
      if (this.field_73104_e > 100) {
         this.thisPlayerMP.addChatMessage(new ChatComponentTranslation("demo.reminder"));
         this.field_73104_e = 0;
      }
   }

   @Override
   public void onBlockClicked(int par1, int par2, int par3, int par4) {
      if (this.demoTimeExpired) {
         this.sendDemoReminder();
      } else {
         super.onBlockClicked(par1, par2, par3, par4);
      }
   }

   @Override
   public void blockRemoving(int var1, int var2, int var3) {
      if (!this.demoTimeExpired) {
         super.blockRemoving(var1, var2, var3);
      }
   }

   @Override
   public boolean tryHarvestBlock(int par1, int par2, int par3) {
      return this.demoTimeExpired ? false : super.tryHarvestBlock(par1, par2, par3);
   }

   @Override
   public boolean tryUseItem(EntityPlayer par1, World par2, ItemStack par3) {
      if (this.demoTimeExpired) {
         this.sendDemoReminder();
         return false;
      } else {
         return super.tryUseItem(par1, par2, par3);
      }
   }

   @Override
   public boolean activateBlockOrUseItem(
      EntityPlayer player, World worldIn, ItemStack stack, int par4, int par5, int par6, int par7, float par8, float par9, float par10
   ) {
      if (this.demoTimeExpired) {
         this.sendDemoReminder();
         return false;
      } else {
         return super.activateBlockOrUseItem(player, worldIn, stack, par4, par5, par6, par7, par8, par9, par10);
      }
   }
}
