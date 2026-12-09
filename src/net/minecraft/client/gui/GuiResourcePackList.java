package net.minecraft.client.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.ResourcePackListEntry;
import net.minecraft.util.EnumChatFormatting;

public abstract class GuiResourcePackList extends GuiListExtended {
   public final Minecraft mc_2;
   public List field_148204_l;

   public GuiResourcePackList(Minecraft par1, int par2, int par3, List par4) {
      super(par1, par2, par3, 32, par3 - 55 + 4, 36);
      this.mc_2 = par1;
      this.field_148204_l = par4;
      this.field_148163_i = false;
      this.setHasListHeader(true, (int)((float)par1.fontRendererObj.FONT_HEIGHT * 1.8148148F * 0.82653064F));
   }

   @Override
   public void drawListHeader(int var1, int var2, Tessellator var3) {
      String var4 = EnumChatFormatting.UNDERLINE + "" + EnumChatFormatting.BOLD + this.getListHeader();
      this.mc_2
         .fontRendererObj
         .drawString(var4, var1 + this.width / 2 - this.mc_2.fontRendererObj.getStringWidth(var4) / 2, Math.min(this.top + 3, var2), 16777215);
   }

   public abstract String getListHeader();

   public List getList() {
      return this.field_148204_l;
   }

   @Override
   public int getSize() {
      return this.getList().size();
   }

   public ResourcePackListEntry getListEntry(int var1) {
      return (ResourcePackListEntry)this.getList().get(var1);
   }

   @Override
   public int getListWidth() {
      return this.width;
   }

   @Override
   public int getScrollBarX() {
      return this.right - 6;
   }
}
