package com.cheatbreaker.client.module.type.cooldowns;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.type.armourstatus.ArmourStatusModule;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class CooldownRenderer {
   private String name;
   private int itemId;
   private long duration;
   private long time;
   private Minecraft minecraft = Minecraft.getMinecraft();
   private ItemStack item;
   private final CheatBreaker cb;

   public CooldownRenderer(String name, int itemId, long duration) {
      this.cb = ClientRef.cb;
      this.name = name;
      this.itemId = itemId;
      this.duration = duration;
      this.time = System.currentTimeMillis();
      this.item = new ItemStack(Item.getItemById(itemId));
   }

   public void method_595(Setting cBSetting, float f, float f2, int n) {
      byte var5 = 17;
      GL11.glPushMatrix();
      float var6 = ArmourStatusModule.renderItem.zLevel;
      ArmourStatusModule.renderItem.zLevel = -200.0F;
      float var7 = 1.35F;
      GL11.glTranslatef(-0.5F, -1.0F, 0.0F);
      GL11.glScalef(var7, var7, var7);
      RenderHelper.enableStandardItemLighting();
      ArmourStatusModule.renderItem
         .renderItemAndEffectIntoGUI(
            this.minecraft.fontRendererObj,
            this.minecraft.getTextureManager(),
            this.item,
            (int)((f + (float)(var5 / 2)) / var7),
            (int)((f2 + (float)(var5 / 2)) / var7)
         );
      RenderHelper.disableStandardItemLighting();
      GL11.glPopMatrix();
      ArmourStatusModule.renderItem.zLevel = var6;
      double var8 = (double)(this.duration - (System.currentTimeMillis() - this.time));
      if (var8 > 0.0) {
         if (((String)cBSetting.getValue()).equalsIgnoreCase("Bright")) {
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.2F);
            RenderUtil.method_495(
               (double)(f + (float)var5), (double)(f2 + (float)var5), (double)var5, 0.0, (double)((float)this.duration / 3.95F), (int)this.duration, var8
            );
            GL11.glColor4f(0.9F, 0.9F, 0.9F, 1.0F);
            RenderUtil.method_495(
               (double)(f + (float)var5),
               (double)(f2 + (float)var5),
               (double)((float)var5 + 0.1F),
               (double)(var5 - 2),
               (double)((float)this.duration / 3.95F),
               (int)this.duration,
               (double)this.duration
            );
            GL11.glColor4f(0.35F, 0.35F, 0.35F, 0.6F);
            RenderUtil.method_495(
               (double)(f + (float)var5),
               (double)(f2 + (float)var5),
               (double)((float)var5 + 0.1F),
               (double)(var5 - 2),
               (double)((float)this.duration / 3.95F),
               (int)this.duration,
               var8
            );
         } else if (((String)cBSetting.getValue()).equalsIgnoreCase("Dark")) {
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.2F);
            RenderUtil.method_493((double)(f + (float)var5), (double)(f2 + (float)var5), (double)var5);
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.2F);
            RenderUtil.method_495(
               (double)(f + (float)var5), (double)(f2 + (float)var5), (double)var5, 0.0, (double)((float)this.duration / 3.95F), (int)this.duration, var8
            );
            GL11.glColor4f(0.0F, 0.9F, 0.0F, 1.0F);
            RenderUtil.method_495(
               (double)(f + (float)var5),
               (double)(f2 + (float)var5),
               (double)((float)var5 + 0.1F),
               (double)(var5 - 2),
               (double)((float)this.duration / 3.95F),
               (int)this.duration,
               (double)this.duration
            );
            GL11.glColor4f(0.0F, 0.5F, 0.0F, 1.0F);
            RenderUtil.method_495(
               (double)(f + (float)var5),
               (double)(f2 + (float)var5),
               (double)((float)var5 + 0.1F),
               (double)(var5 - 2),
               (double)((float)this.duration / 3.95F),
               (int)this.duration,
               var8
            );
         } else if (((String)cBSetting.getValue()).equalsIgnoreCase("Colored")) {
            float var11 = (float)(n >> 24 & 0xFF) / 255.0F;
            float var10 = (float)(n >> 16 & 0xFF) / 255.0F;
            float var12 = (float)(n >> 8 & 0xFF) / 255.0F;
            float var13 = (float)(n & 0xFF) / 255.0F;
            GL11.glColor4f(var10, var12, var13, var11 * 0.15F);
            RenderUtil.method_493((double)(f + (float)var5), (double)(f2 + (float)var5), (double)var5);
            GL11.glColor4f(var10, var12, var13, var11 * 0.25F);
            RenderUtil.method_495(
               (double)(f + (float)var5), (double)(f2 + (float)var5), (double)var5, 0.0, (double)((float)this.duration / 3.95F), (int)this.duration, var8
            );
            GL11.glColor4f(var10, var12, var13, var11);
            RenderUtil.method_495(
               (double)(f + (float)var5),
               (double)(f2 + (float)var5),
               (double)((float)var5 + 0.1F),
               (double)(var5 - 2),
               (double)((float)this.duration / 3.95F),
               (int)this.duration,
               (double)this.duration
            );
            GL11.glColor4f(var10, var12, var13, var11 * 0.15F);
            RenderUtil.method_495(
               (double)(f + (float)var5),
               (double)(f2 + (float)var5),
               (double)((float)var5 + 0.1F),
               (double)(var5 - 2),
               (double)((float)this.duration / 3.95F),
               (int)this.duration,
               var8
            );
         }

         String var15 = String.format("%." + com.cheatbreaker.client.custom.CooldownsModule.decimals.getValue() + "f", var8 / 1000.0);
         float var14 = (float)ClientRef.cb.ubuntuMedium16px.getStringWidth(var15);
         ClientRef.cb
            .ubuntuMedium16px
            .drawStringWithShadow(var15, (double)(f + (float)var5 - var14 / 2.0F), (double)(f2 + (float)(var5 / 2) + 4.0F), -1, 1862270976);
      }
   }

   public boolean isTimeOver() {
      return this.time < System.currentTimeMillis() - this.duration;
   }

   public void setDuration(long l) {
      this.duration = l;
   }

   public void updateTime() {
      this.time = System.currentTimeMillis();
   }

   public String getName() {
      return this.name;
   }

   public long getDuration() {
      return this.duration;
   }

   public int getItemId() {
      return this.itemId;
   }
}
