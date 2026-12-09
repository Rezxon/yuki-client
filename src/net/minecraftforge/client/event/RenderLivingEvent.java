package net.minecraftforge.client.event;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;

public class RenderLivingEvent extends Event {
   public static class Post extends RenderLivingEvent {
      public Post() {
      }

      public Post(EntityLivingBase var1, RendererLivingEntity var2, double var3, double var5, double var7) {
      }
   }

   public static class Pre extends RenderLivingEvent {
      public Pre() {
      }

      public Pre(EntityLivingBase var1, RendererLivingEntity var2, double var3, double var5, double var7) {
      }
   }
}
