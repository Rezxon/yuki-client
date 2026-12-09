package com.cheatbreaker.client.ui.module;

public enum CBGuiAnchor {
   LEFT_TOP("LEFT_TOP"),
   LEFT_MIDDLE("LEFT_MIDDLE"),
   LEFT_BOTTOM("LEFT_BOTTOM"),
   MIDDLE_TOP("MIDDLE_TOP"),
   MIDDLE_MIDDLE("MIDDLE_MIDDLE"),
   cBGuiAnchor("MIDDLE_BOTTOM_LEFT"),
   cBGuiAnchor2("MIDDLE_BOTTOM_RIGHT"),
   RIGHT_TOP("RIGHT_TOP"),
   RIGHT_MIDDLE("RIGHT_MIDDLE"),
   RIGHT_BOTTOM("RIGHT_BOTTOM");

   private final String label;

   private CBGuiAnchor(String var3) {
      this.label = var3;
   }

   public String getLabel() {
      return this.label;
   }
}
