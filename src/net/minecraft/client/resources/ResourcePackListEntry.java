package net.minecraft.client.resources;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public abstract class ResourcePackListEntry implements GuiListExtended.IGuiListEntry {
   private static final ResourceLocation field_148316_c = new ResourceLocation("textures/gui/resource_packs.png");
   public final Minecraft field_148317_a;
   public final GuiScreenResourcePacks field_148315_b;

   public ResourcePackListEntry(GuiScreenResourcePacks par1) {
      this.field_148315_b = par1;
      this.field_148317_a = Minecraft.getMinecraft();
   }

   @Override
   public void drawEntry(int var1, int var2, int var3, int var4, int var5, Tessellator var6, int var7, int var8, boolean var9) {
      this.func_148313_c();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Gui.drawModalRectWithCustomSizedTexture(var2, var3, 0.0F, 0.0F, 32, 32, (float)32, (float)32);
      if ((this.field_148317_a.gameSettings.touchscreen || var9) && this.func_148310_d()) {
         this.field_148317_a.getTextureManager().bindTexture(field_148316_c);
         Gui.drawRect((float)var2, (float)var3, (float)(var2 + 32), (float)(var3 + 32), -1601138544);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         int var11 = var7 - var2;
         int var10 = var8 - var3;
         if (this.func_148309_e()) {
            if (var11 < 32) {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 0.0F, (float)32, 32, 32, (float)256, (float)256);
            } else {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 0.0F, 0.0F, 32, 32, (float)256, (float)256);
            }
         } else {
            if (this.func_148308_f()) {
               if (var11 < 16) {
                  Gui.drawModalRectWithCustomSizedTexture(var2, var3, (float)32, (float)32, 32, 32, (float)256, (float)256);
               } else {
                  Gui.drawModalRectWithCustomSizedTexture(var2, var3, (float)32, 0.0F, 32, 32, (float)256, (float)256);
               }
            }

            if (this.func_148314_g()) {
               if (var11 < 32 && var11 > 16 && var10 < 16) {
                  Gui.drawModalRectWithCustomSizedTexture(var2, var3, (float)96, (float)32, 32, 32, (float)256, (float)256);
               } else {
                  Gui.drawModalRectWithCustomSizedTexture(var2, var3, (float)96, 0.0F, 32, 32, (float)256, (float)256);
               }
            }

            if (this.func_148307_h()) {
               if (var11 < 32 && var11 > 16 && var10 > 16) {
                  Gui.drawModalRectWithCustomSizedTexture(var2, var3, (float)64, (float)32, 32, 32, (float)256, (float)256);
               } else {
                  Gui.drawModalRectWithCustomSizedTexture(var2, var3, (float)64, 0.0F, 32, 32, (float)256, (float)256);
               }
            }
         }
      }

      String var15 = this.func_148312_b();
      int var14 = this.field_148317_a.fontRendererObj.getStringWidth(var15);
      if (var14 > 157) {
         var15 = this.field_148317_a.fontRendererObj.trimStringToWidth(var15, 157 - this.field_148317_a.fontRendererObj.getStringWidth("...")) + "...";
      }

      this.field_148317_a.fontRendererObj.drawStringWithShadow(var15, (float)(var2 + 32 + 2), (float)(var3 + 1), 16777215);
      List var12 = this.field_148317_a.fontRendererObj.listFormattedStringToWidth(this.func_148311_a(), 157);

      for (int var13 = 0; var13 < 2 && var13 < var12.size(); var13++) {
         this.field_148317_a.fontRendererObj.drawStringWithShadow((String)var12.get(var13), (float)(var2 + 32 + 2), (float)(var3 + 12 + 10 * var13), 8421504);
      }
   }

   public abstract String func_148311_a();

   public abstract String func_148312_b();

   public abstract void func_148313_c();

   public boolean func_148310_d() {
      return true;
   }

   public boolean func_148309_e() {
      return !this.field_148315_b.hasResourcePackEntry(this);
   }

   public boolean func_148308_f() {
      return this.field_148315_b.hasResourcePackEntry(this);
   }

   public boolean func_148314_g() {
      List var1 = this.field_148315_b.func_146962_b(this);
      int var2 = var1.indexOf(this);
      return var2 > 0 && ((ResourcePackListEntry)var1.get(var2 - 1)).func_148310_d();
   }

   public boolean func_148307_h() {
      List var1 = this.field_148315_b.func_146962_b(this);
      int var2 = var1.indexOf(this);
      return var2 >= 0 && var2 < var1.size() - 1 && ((ResourcePackListEntry)var1.get(var2 + 1)).func_148310_d();
   }

   @Override
   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (this.func_148310_d() && var5 <= 32) {
         if (this.func_148309_e()) {
            this.field_148315_b.func_146962_b(this).remove(this);
            this.field_148315_b.func_146963_h().add(0, this);
            return true;
         }

         if (var5 < 16 && this.func_148308_f()) {
            this.field_148315_b.func_146962_b(this).remove(this);
            this.field_148315_b.func_146964_g().add(0, this);
            return true;
         }

         if (var5 > 16 && var6 < 16 && this.func_148314_g()) {
            List var9 = this.field_148315_b.func_146962_b(this);
            int var10 = var9.indexOf(this);
            var9.remove(this);
            var9.add(var10 - 1, this);
            return true;
         }

         if (var5 > 16 && var6 > 16 && this.func_148307_h()) {
            List var7 = this.field_148315_b.func_146962_b(this);
            int var8 = var7.indexOf(this);
            var7.remove(this);
            var7.add(var8 + 1, this);
            return true;
         }
      }

      return false;
   }

   @Override
   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
   }
}
