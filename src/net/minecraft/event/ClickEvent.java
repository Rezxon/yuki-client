package net.minecraft.event;

import com.google.common.collect.Maps;
import java.util.Map;

public class ClickEvent {
   private final ClickEvent.Action action;
   private final String value;

   public ClickEvent(ClickEvent.Action par1, String par2) {
      this.action = par1;
      this.value = par2;
   }

   public ClickEvent.Action getAction() {
      return this.action;
   }

   public String getValue() {
      return this.value;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (this == p_equals_1_) {
         return true;
      } else if (p_equals_1_ != null && this.getClass() == p_equals_1_.getClass()) {
         ClickEvent var2 = (ClickEvent)p_equals_1_;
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
      return "ClickEvent{action=" + this.action + ", value='" + this.value + '\'' + '}';
   }

   @Override
   public int hashCode() {
      int var1 = this.action.hashCode();
      return 31 * var1 + (this.value != null ? this.value.hashCode() : 0);
   }

   public static enum Action {
      OPEN_URL("OPEN_URL", 0, "OPEN_URL", 0, "open_url", true),
      OPEN_FILE("OPEN_FILE", 1, "OPEN_FILE", 1, "open_file", false),
      RUN_COMMAND("RUN_COMMAND", 2, "RUN_COMMAND", 2, "run_command", true),
      TWITCH_USER_INFO("TWITCH_USER_INFO", 3, "TWITCH_USER_INFO", 3, "twitch_user_info", false),
      SUGGEST_COMMAND("SUGGEST_COMMAND", 4, "SUGGEST_COMMAND", 4, "suggest_command", true),
      TWITCH_USER_INFO_2("UPLOAD_SCREENSHOT", 5, "UPLOAD_SCREENSHOT", 5, "upload_screenshot", false),
      COPY_SCREENSHOT("COPY_SCREENSHOT", 6, "COPY_SCREENSHOT", 6, "copy_screenshot", true);

      private static final Map nameMapping = Maps.newHashMap();
      private final boolean allowedInChat;
      private final String canonicalName;

      private Action(String name, int ordinal, String s, int n, String liiiIllIIlIlIllIIIlIllIlI, boolean illIIIIIIIlIlIllllIIllIII) {
         this.canonicalName = liiiIllIIlIlIllIIIlIllIlI;
         this.allowedInChat = illIIIIIIIlIlIllllIIllIII;
      }

      public boolean shouldAllowInChat() {
         return this.allowedInChat;
      }

      public String getCanonicalName() {
         return this.canonicalName;
      }

      public static ClickEvent.Action getValueByCanonicalName(String par1) {
         return (ClickEvent.Action)nameMapping.get(par1);
      }

      static {
         for (ClickEvent.Action illIIIIIIlIIlIIllIllIIIIl : values()) {
            nameMapping.put(illIIIIIIlIIlIIllIllIIIIl.getCanonicalName(), illIIIIIIlIIlIIllIllIIIIl);
         }
      }
   }
}
