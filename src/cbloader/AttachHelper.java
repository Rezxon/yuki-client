package cbloader;

public final class AttachHelper {
   public static void main(String[] var0) throws Exception {
      Class var1 = Class.forName("com.sun.tools.attach.VirtualMachine");
      Object var2 = var1.getMethod("attach", String.class).invoke(null, var0[0]);

      try {
         var1.getMethod("loadAgent", String.class).invoke(var2, var0[1]);
      } finally {
         var1.getMethod("detach").invoke(var2);
      }
   }
}
