package com.cheatbreaker.client.audio;

public class AudioDevice {
   private final String name;
   private final String descriptor;

   public AudioDevice(String var1, String var2) {
      this.name = var1;
      this.descriptor = var2;
   }

   public String getName() {
      return this.name;
   }

   public String getDescriptor() {
      return this.descriptor;
   }
}
