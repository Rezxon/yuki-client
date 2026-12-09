package net.minecraft.src;

import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Proxy;
import java.net.Socket;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Pattern;

public class HttpPipelineConnection {
   private String host = null;
   private int port = 0;
   private Proxy proxy = Proxy.NO_PROXY;
   private List<HttpPipelineRequest> listRequests = new LinkedList<>();
   private List<HttpPipelineRequest> listRequestsSend = new LinkedList<>();
   private Socket socket = null;
   private InputStream inputStream = null;
   private OutputStream outputStream = null;
   private HttpPipelineSender httpPipelineSender = null;
   private HttpPipelineReceiver httpPipelineReceiver = null;
   private int countRequests = 0;
   private boolean responseReceived = false;
   private long keepaliveTimeoutMs = 5000L;
   private int keepaliveMaxCount = 1000;
   private long timeLastActivityMs = System.currentTimeMillis();
   private boolean terminated = false;
   private static final String LF = "\n";
   public static final int TIMEOUT_CONNECT_MS = 5000;
   public static final int TIMEOUT_READ_MS = 5000;
   private static final Pattern patternFullUrl = Pattern.compile("^[a-zA-Z]+://.*");

   public HttpPipelineConnection(String host, int port) {
      this(host, port, Proxy.NO_PROXY);
   }

   public HttpPipelineConnection(String host, int port, Proxy proxy) {
      this.host = host;
      this.port = port;
      this.proxy = proxy;
      this.httpPipelineSender = new HttpPipelineSender(this);
      this.httpPipelineSender.start();
      this.httpPipelineReceiver = new HttpPipelineReceiver(this);
      this.httpPipelineReceiver.start();
   }

   public synchronized boolean addRequest(HttpPipelineRequest pr) {
      if (this.isClosed()) {
         return false;
      } else {
         this.addRequest(pr, this.listRequests);
         this.addRequest(pr, this.listRequestsSend);
         this.countRequests++;
         return true;
      }
   }

   private void addRequest(HttpPipelineRequest pr, List<HttpPipelineRequest> list) {
      list.add(pr);
      this.notifyAll();
   }

   public synchronized void setSocket(Socket s) throws IOException {
      if (!this.terminated) {
         if (this.socket != null) {
            throw new IllegalArgumentException("Already connected");
         }

         this.socket = s;
         this.socket.setTcpNoDelay(true);
         this.inputStream = this.socket.getInputStream();
         this.outputStream = new BufferedOutputStream(this.socket.getOutputStream());
         this.onActivity();
         this.notifyAll();
      }
   }

   public synchronized OutputStream getOutputStream() throws IOException, InterruptedException {
      while (this.outputStream == null) {
         this.checkTimeout();
         this.wait(1000L);
      }

      return this.outputStream;
   }

   public synchronized InputStream getInputStream() throws IOException, InterruptedException {
      while (this.inputStream == null) {
         this.checkTimeout();
         this.wait(1000L);
      }

      return this.inputStream;
   }

   public synchronized HttpPipelineRequest getNextRequestSend() throws InterruptedException, IOException {
      if (this.listRequestsSend.size() <= 0 && this.outputStream != null) {
         this.outputStream.flush();
      }

      return this.getNextRequest(this.listRequestsSend, true);
   }

   public synchronized HttpPipelineRequest getNextRequestReceive() throws InterruptedException {
      return this.getNextRequest(this.listRequests, false);
   }

   private HttpPipelineRequest getNextRequest(List<HttpPipelineRequest> list, boolean remove) throws InterruptedException {
      while (list.size() <= 0) {
         this.checkTimeout();
         this.wait(1000L);
      }

      this.onActivity();
      return remove ? (HttpPipelineRequest)list.remove(0) : (HttpPipelineRequest)list.get(0);
   }

   private void checkTimeout() {
      if (this.socket != null) {
         long var1 = this.keepaliveTimeoutMs;
         if (this.listRequests.size() > 0) {
            var1 = 5000L;
         }

         long var3 = System.currentTimeMillis();
         if (var3 > this.timeLastActivityMs + var1) {
            this.terminate(new InterruptedException("Timeout " + var1));
         }
      }
   }

   private void onActivity() {
      this.timeLastActivityMs = System.currentTimeMillis();
   }

   public synchronized void onRequestSent(HttpPipelineRequest pr) {
      if (!this.terminated) {
         this.onActivity();
      }
   }

   public synchronized void onResponseReceived(HttpPipelineRequest pr, HttpResponse resp) {
      if (!this.terminated) {
         this.responseReceived = true;
         this.onActivity();
         if (this.listRequests.size() <= 0 || this.listRequests.get(0) != pr) {
            throw new IllegalArgumentException("Response out of order: " + pr);
         }

         this.listRequests.remove(0);
         pr.setClosed(true);
         String var3 = resp.getHeader("Location");
         if (resp.getStatus() / 100 == 3 && var3 != null && pr.getHttpRequest().getRedirects() < 5) {
            try {
               var3 = this.normalizeUrl(var3, pr.getHttpRequest());
               HttpRequest var8 = HttpPipeline.makeRequest(var3, pr.getHttpRequest().getProxy());
               var8.setRedirects(pr.getHttpRequest().getRedirects() + 1);
               HttpPipelineRequest var5 = new HttpPipelineRequest(var8, pr.getHttpListener());
               HttpPipeline.addRequest(var5);
            } catch (IOException var6) {
               pr.getHttpListener().failed(pr.getHttpRequest(), var6);
            }
         } else {
            HttpListener var4 = pr.getHttpListener();
            var4.finished(pr.getHttpRequest(), resp);
         }

         this.checkResponseHeader(resp);
      }
   }

   private String normalizeUrl(String url, HttpRequest hr) {
      if (patternFullUrl.matcher(url).matches()) {
         return url;
      } else if (url.startsWith("//")) {
         return "http:" + url;
      } else {
         String var3 = hr.getHost();
         if (hr.getPort() != 80) {
            var3 = var3 + ":" + hr.getPort();
         }

         if (url.startsWith("/")) {
            return "http://" + var3 + url;
         } else {
            String var4 = hr.getFile();
            int var5 = var4.lastIndexOf("/");
            return var5 >= 0 ? "http://" + var3 + var4.substring(0, var5 + 1) + url : "http://" + var3 + "/" + url;
         }
      }
   }

   private void checkResponseHeader(HttpResponse resp) {
      String var2 = resp.getHeader("Connection");
      if (var2 != null && !var2.toLowerCase().equals("keep-alive")) {
         this.terminate(new EOFException("Connection not keep-alive"));
      }

      String var3 = resp.getHeader("Keep-Alive");
      if (var3 != null) {
         String[] var4 = Config.tokenize(var3, ",;");

         for (int var5 = 0; var5 < var4.length; var5++) {
            String var6 = var4[var5];
            String[] var7 = this.split(var6, '=');
            if (var7.length >= 2) {
               if (var7[0].equals("timeout")) {
                  int var8 = Config.parseInt(var7[1], -1);
                  if (var8 > 0) {
                     this.keepaliveTimeoutMs = (long)(var8 * 1000);
                  }
               }

               if (var7[0].equals("max")) {
                  int var9 = Config.parseInt(var7[1], -1);
                  if (var9 > 0) {
                     this.keepaliveMaxCount = var9;
                  }
               }
            }
         }
      }
   }

   private String[] split(String str, char separator) {
      int var3 = str.indexOf(separator);
      if (var3 < 0) {
         return new String[]{str};
      } else {
         String var4 = str.substring(0, var3);
         String var5 = str.substring(var3 + 1);
         return new String[]{var4, var5};
      }
   }

   public synchronized void method_597(HttpPipelineRequest var1, Exception var2) {
      this.terminate(var2);
   }

   public synchronized void method_596(HttpPipelineRequest var1, Exception var2) {
      this.terminate(var2);
   }

   private synchronized void terminate(Exception e) {
      if (!this.terminated) {
         this.terminated = true;
         this.terminateRequests(e);
         if (this.httpPipelineSender != null) {
            this.httpPipelineSender.interrupt();
         }

         if (this.httpPipelineReceiver != null) {
            this.httpPipelineReceiver.interrupt();
         }

         try {
            if (this.socket != null) {
               this.socket.close();
            }
         } catch (IOException var3) {
         }

         this.socket = null;
         this.inputStream = null;
         this.outputStream = null;
      }
   }

   private void terminateRequests(Exception e) {
      if (this.listRequests.size() > 0) {
         if (!this.responseReceived) {
            HttpPipelineRequest var2 = this.listRequests.remove(0);
            var2.getHttpListener().failed(var2.getHttpRequest(), e);
            var2.setClosed(true);
         }

         while (this.listRequests.size() > 0) {
            HttpPipelineRequest var3 = this.listRequests.remove(0);
            HttpPipeline.addRequest(var3);
         }
      }
   }

   public synchronized boolean isClosed() {
      return this.terminated ? true : this.countRequests >= this.keepaliveMaxCount;
   }

   public int getCountRequests() {
      return this.countRequests;
   }

   public synchronized boolean hasActiveRequests() {
      return this.listRequests.size() > 0;
   }

   public String getHost() {
      return this.host;
   }

   public int getPort() {
      return this.port;
   }

   public Proxy getProxy() {
      return this.proxy;
   }
}
