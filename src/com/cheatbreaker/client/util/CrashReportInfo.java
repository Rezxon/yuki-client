package com.cheatbreaker.client.util;

public class CrashReportInfo {
   private String crashId;
   private String version;
   private String osInfo;
   private String memoryInfo;
   private String stackTrace;

   public CrashReportInfo(String crashId, String version, String osInfo, String memoryInfo, String stackTrace) {
      this.crashId = crashId;
      this.version = version;
      this.osInfo = osInfo;
      this.memoryInfo = memoryInfo;
      this.stackTrace = stackTrace;
   }
}
