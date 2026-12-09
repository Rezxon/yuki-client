package net.minecraft.util;

public class TupleIntJsonSerializable {
   private int integerValue;
   private IJsonSerializable jsonSerializableValue;

   public int getIntegerValue() {
      return this.integerValue;
   }

   public void setIntegerValue(int par1) {
      this.integerValue = par1;
   }

   public IJsonSerializable getJsonSerializableValue() {
      return this.jsonSerializableValue;
   }

   public void setJsonSerializableValue(IJsonSerializable par1) {
      this.jsonSerializableValue = par1;
   }
}
