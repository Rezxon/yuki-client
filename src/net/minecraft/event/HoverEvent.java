package net.minecraft.event;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.util.IChatComponent;

public class HoverEvent {
   private final HoverEvent.Action action;
   private final IChatComponent value;

   public HoverEvent(HoverEvent.Action par1, IChatComponent par2) {
      this.action = par1;
      this.value = par2;
   }

   public HoverEvent.Action getAction() {
      return this.action;
   }

   public IChatComponent getValue() {
      return this.value;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (this == p_equals_1_) {
         return true;
      } else if (p_equals_1_ != null && this.getClass() == p_equals_1_.getClass()) {
         HoverEvent var2 = (HoverEvent)p_equals_1_;
         if (this.action != var2.action) {
            return false;
         } else {
            if (this.value != null) {
               if (!this.value.equals(var2.value)) {
                  return false;
               }
            } else if (var2.value != null) {
               return false;
            }

            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return "HoverEvent{action=" + this.action + ", value='" + this.value + '\'' + '}';
   }

   @Override
   public int hashCode() {
      int var1 = this.action.hashCode();
      return 31 * var1 + (this.value != null ? this.value.hashCode() : 0);
   }

   public static enum Action {
      SHOW_TEXT("SHOW_TEXT", 0, "show_text", true),
      SHOW_ACHIEVEMENT("SHOW_ACHIEVEMENT", 1, "show_achievement", true),
      SHOW_ITEM("SHOW_ITEM", 2, "show_item", true);

      private static final Map nameMapping = Maps.newHashMap();
      private final boolean allowedInChat;
      private final String canonicalName;
      private static final HoverEvent.Action[] $VALUES = new HoverEvent.Action[]{SHOW_TEXT, SHOW_ACHIEVEMENT, SHOW_ITEM};
      private static final HoverEvent.Action[] $VALUES_2 = new HoverEvent.Action[]{SHOW_TEXT, SHOW_ACHIEVEMENT, SHOW_ITEM};

      private Action(String par3, int par4, String par5, boolean par6) {
         this.canonicalName = par5;
         this.allowedInChat = par6;
      }

      public boolean shouldAllowInChat() {
         return this.allowedInChat;
      }

      public String getCanonicalName() {
         return this.canonicalName;
      }

      public static HoverEvent.Action getValueByCanonicalName(String par1) {
         return (HoverEvent.Action)nameMapping.get(par1);
      }

      static {
         for (HoverEvent.Action var3 : values()) {
            nameMapping.put(var3.getCanonicalName(), var3);
         }
      }
   }
}
