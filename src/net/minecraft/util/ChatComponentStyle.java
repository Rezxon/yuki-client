package net.minecraft.util;

import com.google.common.base.Function;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;

public abstract class ChatComponentStyle implements IChatComponent {
   public List siblings = Lists.newArrayList();
   private ChatStyle style;

   @Override
   public IChatComponent appendSibling(IChatComponent component) {
      component.getChatStyle().setParentStyle(this.getChatStyle());
      this.siblings.add(component);
      return this;
   }

   @Override
   public List getSiblings() {
      return this.siblings;
   }

   @Override
   public IChatComponent appendText(String text) {
      return this.appendSibling(new ChatComponentText(text));
   }

   @Override
   public IChatComponent setChatStyle(ChatStyle style) {
      this.style = style;

      for (IChatComponent var3 : (Iterable<IChatComponent>)(Iterable)this.siblings) {
         var3.getChatStyle().setParentStyle(this.getChatStyle());
      }

      return this;
   }

   @Override
   public ChatStyle getChatStyle() {
      if (this.style == null) {
         this.style = new ChatStyle();

         for (IChatComponent var2 : (Iterable<IChatComponent>)(Iterable)this.siblings) {
            var2.getChatStyle().setParentStyle(this.style);
         }
      }

      return this.style;
   }

   @Override
   public Iterator iterator() {
      return Iterators.concat(Iterators.forArray(this), createDeepCopyIterator(this.siblings));
   }

   @Override
   public final String getUnformattedText() {
      StringBuilder var1 = new StringBuilder();

      for (IChatComponent var3 : (Iterable<IChatComponent>)(Iterable)this) {
         var1.append(var3.getUnformattedTextForChat());
      }

      return var1.toString();
   }

   @Override
   public final String getFormattedText() {
      StringBuilder var1 = new StringBuilder();

      for (IChatComponent var3 : (Iterable<IChatComponent>)(Iterable)this) {
         var1.append(var3.getChatStyle().getFormattingCode());
         var1.append(var3.getUnformattedTextForChat());
         var1.append(EnumChatFormatting.RESET);
      }

      return var1.toString();
   }

   public static Iterator createDeepCopyIterator(Iterable components) {
      Iterator var1 = Iterators.concat(Iterators.transform(components.iterator(), new Function() {
         public Iterator apply(IChatComponent p_apply_1_) {
            return p_apply_1_.iterator();
         }

         @Override
         public Object apply(Object p_apply_1_) {
            return this.apply((IChatComponent)p_apply_1_);
         }
      }));
      return Iterators.transform(var1, new Function() {
         public IChatComponent apply(IChatComponent p_apply_1_) {
            IChatComponent var2 = p_apply_1_.createCopy();
            var2.setChatStyle(var2.getChatStyle().createDeepCopy());
            return var2;
         }

         @Override
         public Object apply(Object p_apply_1_) {
            return this.apply((IChatComponent)p_apply_1_);
         }
      });
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (this == p_equals_1_) {
         return true;
      } else if (!(p_equals_1_ instanceof ChatComponentStyle)) {
         return false;
      } else {
         ChatComponentStyle var2 = (ChatComponentStyle)p_equals_1_;
         return this.siblings.equals(var2.siblings) && this.getChatStyle().equals(var2.getChatStyle());
      }
   }

   @Override
   public int hashCode() {
      return 31 * this.style.hashCode() + this.siblings.hashCode();
   }

   @Override
   public String toString() {
      return "BaseComponent{style=" + this.style + ", siblings=" + this.siblings + '}';
   }
}
