package net.minecraft.entity;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityMinecartCommandBlock extends EntityMinecart {
   private final CommandBlockLogic field_145824_a = new CommandBlockLogic() {
      @Override
      public void func_145756_e() {
         EntityMinecartCommandBlock.this.getDataWatcher().updateObject(23, this.getCustomName());
         EntityMinecartCommandBlock.this.getDataWatcher().updateObject(24, IChatComponent.Serializer.componentToJson(this.getLastOutput()));
      }

      @Override
      public int func_145751_f() {
         return 1;
      }

      @Override
      public void func_145757_a(ByteBuf par1) {
         par1.writeInt(EntityMinecartCommandBlock.this.getEntityId());
      }

      @Override
      public ChunkCoordinates getCommandSenderPosition() {
         return new ChunkCoordinates(
            MathHelper.floor_double(EntityMinecartCommandBlock.this.posX),
            MathHelper.floor_double(EntityMinecartCommandBlock.this.posY + 0.97619045F * 0.5121951368435167),
            MathHelper.floor_double(EntityMinecartCommandBlock.this.posZ)
         );
      }

      @Override
      public World getEntityWorld() {
         return EntityMinecartCommandBlock.this.worldObj;
      }
   };
   private int field_145823_b = 0;

   public EntityMinecartCommandBlock(World par1) {
      super(par1);
   }

   public EntityMinecartCommandBlock(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.getDataWatcher().addObject(23, "");
      this.getDataWatcher().addObject(24, "");
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.field_145824_a.readDataFromNBT(tagCompund);
      this.getDataWatcher().updateObject(23, this.func_145822_e().getCustomName());
      this.getDataWatcher().updateObject(24, IChatComponent.Serializer.componentToJson(this.func_145822_e().getLastOutput()));
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      this.field_145824_a.writeDataToNBT(tagCompound);
   }

   @Override
   public int getMinecartType() {
      return 6;
   }

   @Override
   public Block getDefaultDisplayTile() {
      return Blocks.command_block;
   }

   public CommandBlockLogic func_145822_e() {
      return this.field_145824_a;
   }

   @Override
   public void onActivatorRailPass(int par1, int par2, int par3, boolean par4) {
      if (par4 && this.ticksExisted - this.field_145823_b >= 4) {
         this.func_145822_e().func_145755_a(this.worldObj);
         this.field_145823_b = this.ticksExisted;
      }
   }

   @Override
   public boolean b_(EntityPlayer var1) {
      if (this.worldObj.isRemote) {
         var1.func_146095_a(this.func_145822_e());
      }

      return super.b_(var1);
   }

   @Override
   public void func_145781_i(int par1) {
      super.func_145781_i(par1);
      if (par1 == 24) {
         try {
            this.field_145824_a.func_145750_b(IChatComponent.Serializer.jsonToComponent(this.getDataWatcher().getWatchableObjectString(24)));
         } catch (Throwable var3) {
         }
      } else if (par1 == 23) {
         this.field_145824_a.setCommand(this.getDataWatcher().getWatchableObjectString(23));
      }
   }
}
