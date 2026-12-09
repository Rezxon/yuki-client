package net.minecraft.src;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Socket;
import java.nio.charset.Charset;
import java.util.Map;

public class HttpPipelineSender extends Thread {
   private HttpPipelineConnection httpPipelineConnection = null;
   private static final String CRLF = "\r\n";
   private static Charset ASCII = Charset.forName("ASCII");

   public HttpPipelineSender(HttpPipelineConnection httpPipelineConnection) {
      super("HttpPipelineSender");
      this.httpPipelineConnection = httpPipelineConnection;
   }

   @Override
   public void run() {
      HttpPipelineRequest var1 = null;

      try {
         this.connect();

         while (!Thread.interrupted()) {
            var1 = this.httpPipelineConnection.getNextRequestSend();
            HttpRequest var2 = var1.getHttpRequest();
            OutputStream var3 = this.httpPipelineConnection.getOutputStream();
            this.writeRequest(var2, var3);
            this.httpPipelineConnection.onRequestSent(var1);
         }
      } catch (InterruptedException var4) {
         return;
      } catch (Exception var5) {
         this.httpPipelineConnection.method_597(var1, var5);
      }
   }

   private void connect() throws IOException {
      String var1 = this.httpPipelineConnection.getHost();
      int var2 = this.httpPipelineConnection.getPort();
      Proxy var3 = this.httpPipelineConnection.getProxy();
      Socket var4 = new Socket(var3);
      var4.connect(new InetSocketAddress(var1, var2), 5000);
      this.httpPipelineConnection.setSocket(var4);
   }

   private void writeRequest(HttpRequest req, OutputStream out) throws IOException {
      this.write(out, req.getMethod() + " " + req.getFile() + " " + req.getHttp() + "\r\n");
      Map var3 = req.getHeaders();

      for (String var6 : (Iterable<String>)(Iterable)var3.keySet()) {
         String var7 = req.getHeaders().get(var6);
         this.write(out, var6 + ": " + var7 + "\r\n");
      }

      this.write(out, "\r\n");
   }

   private void write(OutputStream out, String str) throws IOException {
      byte[] var3 = str.getBytes(ASCII);
      out.write(var3);
   }
}
