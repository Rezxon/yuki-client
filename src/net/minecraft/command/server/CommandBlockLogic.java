package net.minecraft.command.server;

import io.netty.buffer.ByteBuf;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public abstract class CommandBlockLogic implements ICommandSender {
   private static final SimpleDateFormat timestampFormat = new SimpleDateFormat("HH:mm:ss");
   private int successCount;
   private boolean trackOutput = true;
   private IChatComponent lastOutput = null;
   private String commandStored = "";
   private String customName = "@";

   public int getSuccessCount() {
      return this.successCount;
   }

   public IChatComponent getLastOutput() {
      return this.lastOutput;
   }

   public void writeDataToNBT(NBTTagCompound var1) {
      var1.setString("Command", this.commandStored);
      var1.setInteger("SuccessCount", this.successCount);
      var1.setString("CustomName", this.customName);
      if (this.lastOutput != null) {
         var1.setString("LastOutput", IChatComponent.Serializer.componentToJson(this.lastOutput));
      }

      var1.setBoolean("TrackOutput", this.trackOutput);
   }

   public void readDataFromNBT(NBTTagCompound var1) {
      this.commandStored = var1.getString("Command");
      this.successCount = var1.getInteger("SuccessCount");
      if (var1.hasKey("CustomName", 8)) {
         this.customName = var1.getString("CustomName");
      }

      if (var1.hasKey("LastOutput", 8)) {
         this.lastOutput = IChatComponent.Serializer.jsonToComponent(var1.getString("LastOutput"));
      }

      if (var1.hasKey("TrackOutput", 1)) {
         this.trackOutput = var1.getBoolean("TrackOutput");
      }
   }

   @Override
   public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
      return permissionLevel <= 2;
   }

   public void setCommand(String var1) {
      this.commandStored = var1;
   }

   public String getCustomName() {
      return this.commandStored;
   }

   public void func_145755_a(World par1) {
      if (par1.isRemote) {
         this.successCount = 0;
      }

      MinecraftServer var2 = MinecraftServer.getServer();
      if (var2 != null && var2.isCommandBlockEnabled()) {
         ICommandManager var3 = var2.getCommandManager();
         this.successCount = var3.executeCommand(this, this.commandStored);
      } else {
         this.successCount = 0;
      }
   }

   @Override
   public String getCommandSenderName() {
      return this.customName;
   }

   @Override
   public IChatComponent getFormattedCommandSenderName() {
      return new ChatComponentText(this.getCommandSenderName());
   }

   public void func_145754_b(String par1) {
      this.customName = par1;
   }

   @Override
   public void addChatMessage(IChatComponent message) {
      if (this.trackOutput && this.getEntityWorld() != null && !this.getEntityWorld().isRemote) {
         this.lastOutput = new ChatComponentText("[" + timestampFormat.format(new Date()) + "] ").appendSibling(message);
         this.func_145756_e();
      }
   }

   public abstract void func_145756_e();

   public abstract int func_145751_f();

   public abstract void func_145757_a(ByteBuf p_145757_1_);

   public void func_145750_b(IChatComponent par1) {
      this.lastOutput = par1;
   }
}
