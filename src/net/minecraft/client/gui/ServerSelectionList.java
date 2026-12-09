package net.minecraft.client.gui;

import com.cheatbreaker.client.ui.serverlist.PinnedServerEntry;
import com.cheatbreaker.client.util.ClientRef;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.network.LanServerDetector;

public class ServerSelectionList extends GuiListExtended {
   private final GuiMultiplayer owner;
   public final List field_148198_l = Lists.newArrayList();
   public final List field_148199_m = Lists.newArrayList();
   private final GuiListExtended.IGuiListEntry lanScanEntry = new ServerListEntryLanScan();
   private int field_148197_o = -1;

   public int method_598(ServerListEntryNormal var1) {
      if (this.field_148198_l.contains(var1)) {
         return this.field_148198_l.indexOf(var1);
      } else {
         return this.field_148199_m.contains(var1) ? this.field_148199_m.indexOf(var1) : 0;
      }
   }

   public ServerSelectionList(GuiMultiplayer par1, Minecraft par2, int par3, int par4, int par5, int par6, int par7) {
      super(par2, par3, par4, par5, par6, par7);
      this.owner = par1;
   }

   @Override
   public GuiListExtended.IGuiListEntry getListEntry(int var1) {
      if (var1 < this.field_148198_l.size()) {
         return (GuiListExtended.IGuiListEntry)this.field_148198_l.get(var1);
      } else {
         var1 -= this.field_148198_l.size();
         return var1 == 0 ? this.lanScanEntry : (GuiListExtended.IGuiListEntry)this.field_148199_m.get(--var1);
      }
   }

   @Override
   public int getSize() {
      return this.field_148198_l.size() + 1 + this.field_148199_m.size();
   }

   public void func_148192_c(int par1) {
      this.field_148197_o = par1;
   }

   @Override
   public boolean isSelected(int par1) {
      return par1 == this.field_148197_o;
   }

   public int func_148193_k() {
      return this.field_148197_o;
   }

   public void func_148195_a(ServerList par1) {
      this.field_148198_l.clear();

      for (int var2 = 0; var2 < par1.countServers(); var2++) {
         ServerData var3 = par1.getServerData(var2);
         if (var3.lanServer) {
            this.field_148198_l.add(new PinnedServerEntry(this.owner, var3));
         } else if (!ClientRef.cb.getGlobalSettings().method_50().stream().anyMatch(var1x -> var1x[1].equalsIgnoreCase(var3.serverIP))) {
            this.field_148198_l.add(new ServerListEntryNormal(this.owner, var3));
         }
      }
   }

   public void func_148194_a(List par1) {
      this.field_148199_m.clear();

      for (LanServerDetector.LanServer var3 : (Iterable<LanServerDetector.LanServer>)(Iterable)par1) {
         this.field_148199_m.add(new ServerListEntryLanDetected(this.owner, var3));
      }
   }

   @Override
   public int getScrollBarX() {
      return super.getScrollBarX() + 30;
   }

   @Override
   public int getListWidth() {
      return super.getListWidth() + 85;
   }
}
