package net.minecraft.util;

public class ChatComponentText extends ChatComponentStyle {
   private final String text;

   public ChatComponentText(String par1) {
      this.text = par1;
   }

   public String getChatComponentText_TextValue() {
      return this.text;
   }

   @Override
   public String getUnformattedTextForChat() {
      return this.text;
   }

   public ChatComponentText createCopy() {
      ChatComponentText var1 = new ChatComponentText(this.text);
      var1.setChatStyle(this.getChatStyle().createShallowCopy());

      for (IChatComponent var3 : (Iterable<IChatComponent>)(Iterable)this.getSiblings()) {
         var1.appendSibling(var3.createCopy());
      }

      return var1;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (this == p_equals_1_) {
         return true;
      } else if (!(p_equals_1_ instanceof ChatComponentText)) {
         return false;
      } else {
         ChatComponentText var2 = (ChatComponentText)p_equals_1_;
         return this.text.equals(var2.getChatComponentText_TextValue()) && super.equals(p_equals_1_);
      }
   }

   @Override
   public String toString() {
      return "TextComponent{text='" + this.text + '\'' + ", siblings=" + this.siblings + ", style=" + this.getChatStyle() + '}';
   }
}
