package net.minecraft.command;

public class WrongUsageException extends SyntaxErrorException {
   public WrongUsageException(String par1, Object... par2) {
      super(par1, par2);
   }
}
