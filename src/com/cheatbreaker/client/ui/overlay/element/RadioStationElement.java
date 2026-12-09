package com.cheatbreaker.client.ui.overlay.element;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.dash.DashUtil;
import com.cheatbreaker.client.util.dash.Station;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RadioStationElement extends AbstractElement {
   private final Station station;
   private final ResourceLocation starIcon = new ResourceLocation("client/icons/star-21.png");
   private final ResourceLocation startFilledIcon = new ResourceLocation("client/icons/star-filled-21.png");
   private final RadioElement parent;

   public RadioStationElement(RadioElement parent, Station station) {
      this.parent = parent;
      this.station = station;
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      if (this.isMouseInsideElement(f, f2) && bl) {
         Gui.drawRect(this.x, this.y, this.x + (float)22, this.y + this.height, -13158601);
      } else if (this.isMouseInside(f, f2) && bl) {
         Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, -13158601);
      }

      boolean var4 = this.station.isFavourite();
      if (var4) {
         GL11.glColor4f(1.1833333F * 0.8028169F, 0.75956047F * 0.9479167F, 0.14558825F * 1.030303F, 1.0F);
      } else {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }

      boolean var5 = CheatBreaker.getInstance().getRadioManager().getCurrentStation() == this.station;
      RenderUtil.drawIcon(var4 ? this.startFilledIcon : this.starIcon, (float)5, this.x + (float)6, this.y + (float)5);
      CheatBreaker.getInstance().playRegular16px.drawString(this.station.getName(), this.x + (float)24, this.y + 0.627451F * 2.390625F, var5 ? -13369549 : -1);
      CheatBreaker.getInstance().playRegular16px.drawString(this.station.getGenre(), this.x + (float)24, this.y + 2.375F * 4.0F, -1342177281);
   }

   private boolean isMouseInsideElement(float f, float f2) {
      return this.isMouseInside(f, f2) && f < this.x + (float)22;
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      if (!bl) {
         return false;
      } else if (this.isMouseInsideElement(f, f2) && bl) {
         this.station.setFavourite(!this.station.isFavourite());
         this.parent.updateElementSize();
         return true;
      } else {
         if (this.isMouseInside(f, f2) && bl) {
            if (DashUtil.isPlayerNotNull()) {
               DashUtil.end();
            }

            this.station.play = true;
            CheatBreaker.getInstance().getRadioManager().getDashQueueThread().offerStation(this.station);
            CheatBreaker.getInstance().getRadioManager().setCurrentStation(this.station);
         }

         return false;
      }
   }

   public Station getStation() {
      return this.station;
   }
}
