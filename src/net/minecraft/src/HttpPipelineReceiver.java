package net.minecraft.src;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.LinkedHashMap;

public class HttpPipelineReceiver extends Thread {
   private HttpPipelineConnection httpPipelineConnection = null;
   private static final Charset ASCII = Charset.forName("ASCII");
   private static final String HEADER_CONTENT_LENGTH = "Content-Length";
   private static final char CR = '\r';
   private static final char LF = '\n';

   public HttpPipelineReceiver(HttpPipelineConnection httpPipelineConnection) {
      super("HttpPipelineReceiver");
      this.httpPipelineConnection = httpPipelineConnection;
   }

   @Override
   public void run() {
      while (!Thread.interrupted()) {
         HttpPipelineRequest var1 = null;

         try {
            var1 = this.httpPipelineConnection.getNextRequestReceive();
            InputStream var2 = this.httpPipelineConnection.getInputStream();
            HttpResponse var3 = this.readResponse(var2);
            this.httpPipelineConnection.onResponseReceived(var1, var3);
         } catch (InterruptedException var4) {
            return;
         } catch (Exception var5) {
            this.httpPipelineConnection.method_596(var1, var5);
         }
      }
   }

   private HttpResponse readResponse(InputStream in) throws IOException {
      String var2 = this.readLine(in);
      String[] var3 = Config.tokenize(var2, " ");
      if (var3.length < 3) {
         throw new IOException("Invalid status line: " + var2);
      } else {
         String var4 = var3[0];
         int var5 = Config.parseInt(var3[1], 0);
         String var6 = var3[2];
         LinkedHashMap var7 = new LinkedHashMap();

         while (true) {
            String var8 = this.readLine(in);
            if (var8.length() <= 0) {
               byte[] var14 = null;
               String var15 = (String)var7.get("Content-Length");
               if (var15 != null) {
                  int var12 = Config.parseInt(var15, -1);
                  if (var12 > 0) {
                     var14 = new byte[var12];
                     this.readFull(var14, in);
                  }
               } else {
                  String var13 = (String)var7.get("Transfer-Encoding");
                  if (Config.method_399(var13, "chunked")) {
                     var14 = this.readContentChunked(in);
                  }
               }

               return new HttpResponse(var5, var2, var7, var14);
            }

            int var10 = var8.indexOf(":");
            if (var10 > 0) {
               String var9 = var8.substring(0, var10).trim();
               String var11 = var8.substring(var10 + 1).trim();
               var7.put(var9, var11);
            }
         }
      }
   }

   private byte[] readContentChunked(InputStream in) throws IOException {
      ByteArrayOutputStream var2 = new ByteArrayOutputStream();

      int var3;
      do {
         String var4 = this.readLine(in);
         String[] var5 = Config.tokenize(var4, "; ");
         var3 = Integer.parseInt(var5[0], 16);
         byte[] var6 = new byte[var3];
         this.readFull(var6, in);
         var2.write(var6);
         this.readLine(in);
      } while (var3 != 0);

      return var2.toByteArray();
   }

   private void readFull(byte[] buf, InputStream in) throws IOException {
      int var4 = 0;

      while (var4 < buf.length) {
         int var3 = in.read(buf, var4, buf.length - var4);
         if (var3 < 0) {
            throw new EOFException();
         }

         var4 += var3;
      }
   }

   private String readLine(InputStream in) throws IOException {
      ByteArrayOutputStream var2 = new ByteArrayOutputStream();
      int var3 = -1;
      boolean var4 = false;

      while (true) {
         int var5 = in.read();
         if (var5 < 0) {
            break;
         }

         var2.write(var5);
         if (var3 == 13 && var5 == 10) {
            var4 = true;
            break;
         }

         var3 = var5;
      }

      byte[] var7 = var2.toByteArray();
      String var6 = new String(var7, ASCII);
      if (var4) {
         var6 = var6.substring(0, var6.length() - 2);
      }

      return var6;
   }
}
