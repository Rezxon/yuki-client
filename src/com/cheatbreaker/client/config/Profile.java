package com.cheatbreaker.client.config;

public class Profile {
   private String name;
   private boolean editable = false;
   public int index = 0;

   public Profile(String name, boolean editable) {
      this.name = name;
      this.editable = editable;
   }

   public String getName() {
      return this.name;
   }

   public boolean isEditable() {
      return this.editable;
   }

   public void setName(String name) {
      this.name = name;
   }
}
