package net.minecraft.src;

public class WrUpdateControl implements IWrUpdateControl {
   private int renderPass = 0;

   @Override
   public void resume() {
   }

   @Override
   public void pause() {
   }

   public void setRenderPass(int renderPass) {
      this.renderPass = renderPass;
   }
}
