package com.cheatbreaker.client.network.messages;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.beans.ConstructorProperties;

public class MessageJsonBuilder {
   private final String string;
   private final JsonObject jsonObject = new JsonObject();

   public MessageJsonBuilder method_582(String var1, String var2) {
      this.jsonObject.addProperty(var1, var2);
      return this;
   }

   public MessageJsonBuilder method_578(String var1, JsonElement var2) {
      this.jsonObject.add(var1, var2);
      return this;
   }

   public MessageJsonBuilder method_581(String var1, Number var2) {
      this.jsonObject.addProperty(var1, var2);
      return this;
   }

   public MessageJsonBuilder method_579(String var1, Boolean var2) {
      this.jsonObject.addProperty(var1, var2);
      return this;
   }

   public MessageJsonBuilder method_580(String var1, Character var2) {
      this.jsonObject.addProperty(var1, var2);
      return this;
   }

   public String method_577() {
      this.jsonObject.addProperty("action", this.string);
      return this.jsonObject.toString();
   }

   @ConstructorProperties({"action"})
   public MessageJsonBuilder(String var1) {
      this.string = var1;
   }

   public static Message.MessageBuilder method_576() {
      return new Message.MessageBuilder();
   }

   public String method_575() {
      return this.string;
   }
}
