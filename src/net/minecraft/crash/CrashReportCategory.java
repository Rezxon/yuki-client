package net.minecraft.crash;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;

public class CrashReportCategory {
   private final CrashReport theCrashReport;
   private final String field_85076_b;
   private final List field_85077_c = new ArrayList();
   private StackTraceElement[] stackTrace = new StackTraceElement[0];

   public CrashReportCategory(CrashReport par1, String par2) {
      this.theCrashReport = par1;
      this.field_85076_b = par2;
   }

   public void addCrashSectionCallable(String par1, Callable par2) {
      try {
         this.addCrashSection(par1, par2.call());
      } catch (Throwable var4) {
         this.addCrashSectionThrowable(par1, var4);
      }
   }

   public void addCrashSection(String par1, Object par2) {
      this.field_85077_c.add(new CrashReportCategory.Entry(par1, par2));
   }

   public void addCrashSectionThrowable(String par1, Throwable par2) {
      this.addCrashSection(par1, par2);
   }

   public int getPrunedStackTrace(int par1) {
      StackTraceElement[] var2 = Thread.currentThread().getStackTrace();
      if (var2.length <= 0) {
         return 0;
      } else {
         this.stackTrace = new StackTraceElement[var2.length - 3 - par1];
         System.arraycopy(var2, 3 + par1, this.stackTrace, 0, this.stackTrace.length);
         return this.stackTrace.length;
      }
   }

   public boolean firstTwoElementsOfStackTraceMatch(StackTraceElement par1, StackTraceElement par2) {
      if (this.stackTrace.length != 0 && par1 != null) {
         StackTraceElement var3 = this.stackTrace[0];
         if (var3.isNativeMethod() == par1.isNativeMethod()
            && var3.getClassName().equals(par1.getClassName())
            && var3.getFileName().equals(par1.getFileName())
            && var3.getMethodName().equals(par1.getMethodName())) {
            if (par2 != null != this.stackTrace.length > 1) {
               return false;
            } else if (par2 != null && !this.stackTrace[1].equals(par2)) {
               return false;
            } else {
               this.stackTrace[0] = par1;
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void trimStackTraceEntriesFromBottom(int par1) {
      StackTraceElement[] var2 = new StackTraceElement[this.stackTrace.length - par1];
      System.arraycopy(this.stackTrace, 0, var2, 0, var2.length);
      this.stackTrace = var2;
   }

   public void appendToStringBuilder(StringBuilder par1) {
      par1.append("-- ").append(this.field_85076_b).append(" --\n");
      par1.append("Details:");
      if (this.stackTrace != null && this.stackTrace.length > 0) {
         par1.append("\nStacktrace:");

         for (StackTraceElement var5 : this.stackTrace) {
            par1.append("\n\tat ");
            par1.append(var5.toString());
         }
      }
   }

   public StackTraceElement[] func_147152_a() {
      return this.stackTrace;
   }

   public static void addBlockInfo(CrashReportCategory category, int x, int y, int z, Block blockIn, int meta) {
   }

   public static class Entry {
      private final String field_85092_a;
      private final String field_85091_b;

      public Entry(String par1, Object par2) {
         this.field_85092_a = par1;
         if (par2 == null) {
            this.field_85091_b = "~~NULL~~";
         } else if (par2 instanceof Throwable) {
            Throwable var3 = (Throwable)par2;
            this.field_85091_b = "~~ERROR~~ " + var3.getClass().getSimpleName() + ": " + var3.getMessage();
         } else {
            this.field_85091_b = par2.toString();
         }
      }

      public String func_85089_a() {
         return this.field_85092_a;
      }

      public String func_85090_b() {
         return this.field_85091_b;
      }
   }
}
