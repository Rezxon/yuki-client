package net.minecraft.command;

public class CommandException extends RuntimeException {
   private Object[] errorObjects;

   public CommandException(String par1, Object... par2) {
      super(par1);
      this.errorObjects = par2;
   }

   public Object[] getErrorOjbects() {
      return this.errorObjects;
   }
}
