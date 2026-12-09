package net.minecraft.util;

public interface IProgressUpdate {
   void displaySavingString(String var1);

   void resetProgressAndMessage(String var1);

   void displayLoadingString(String var1);

   void setLoadingProgress(int p_73718_1_);

   void setDoneWorking();
}
