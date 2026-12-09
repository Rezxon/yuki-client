import cbloader.SelfAttach;
import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.AssetFix;
import java.io.File;
import java.util.Arrays;

public class Start {
   public static CheatBreaker cb;

   public static void main(String[] args) {
      SelfAttach.go();
      try {
         File file = new File(new File(System.getenv("APPDATA")), ".minecraft");
         System.loadLibrary("graphics-hook64");
         AssetFix.main(
            concat(
               new String[]{
                  "--version",
                  "Yuki",
                  "--accessToken",
                  "eyJhbGciOiJIUzI1NiJ9.eyJ4dWlkIjoiMjUzNTQyMDM2MTY2MDkyMCIsImFnZyI6IkFkdWx0Iiwic3ViIjoiMWEzNDVlN2MtZDgwZC00NDY4LWI3YzQtOWM3MzVlYjkzMDM4IiwibmJmIjoxNjQwMjMwNzUxLCJhdXRoIjoiWEJPWCIsInJvbGVzIjpbXSwiaXNzIjoiYXV0aGVudGljYXRpb24iLCJleHAiOjE2NDAzMTcxNTEsImlhdCI6MTY0MDIzMDc1MSwicGxhdGZvcm0iOiJVTktOT1dOIiwieXVpZCI6IjZkM2JkNDE0OWE5ZjQ3MGY5NDljY2Y2NjViMWFjZjgxIn0.Pk4gvKd2BnOTwX71J-UnbXOsff9lnUdla4yuD6JOjv4",
                  "--assetIndex",
                  "1.7.10",
                  "--userProperties",
                  "{}",
                  "--username",
                  "Tellinq",
                  "--uuid",
                  "d8f72541-823d-4ded-9f7f-b67fdb34f43c",
                  "--gameDir",
                  file.getAbsolutePath(),
                  "--assetsDir",
                  new File(file, "assets").getAbsolutePath()
               },
               args
            )
         );
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   private static <T> T[] concat(T[] first, T[] second) {
      T[] result = (T[])Arrays.copyOf(first, first.length + second.length);
      System.arraycopy(second, 0, result, first.length, second.length);
      return result;
   }
}
