package net.minecraft.src;

public class MatchBlock {
   private int blockId = -1;
   private int[] metadatas = null;

   public MatchBlock(int blockId) {
      this.blockId = blockId;
   }

   public MatchBlock(int blockId, int metadata) {
      this.blockId = blockId;
      if (metadata >= 0 && metadata <= 15) {
         this.metadatas = new int[]{metadata};
      }
   }

   public MatchBlock(int blockId, int[] metadatas) {
      this.blockId = blockId;
      this.metadatas = metadatas;
   }

   public int getBlockId() {
      return this.blockId;
   }

   public int[] getMetadatas() {
      return this.metadatas;
   }

   public boolean matches(int id, int metadata) {
      if (id != this.blockId) {
         return false;
      } else {
         if (this.metadatas != null) {
            boolean var3 = false;

            for (int var4 = 0; var4 < this.metadatas.length; var4++) {
               int var5 = this.metadatas[var4];
               if (var5 == metadata) {
                  var3 = true;
                  break;
               }
            }

            if (!var3) {
               return false;
            }
         }

         return true;
      }
   }

   public void addMetadata(int metadata) {
      if (this.metadatas != null && metadata >= 0 && metadata <= 15) {
         for (int var2 = 0; var2 < this.metadatas.length; var2++) {
            if (this.metadatas[var2] == metadata) {
               return;
            }
         }

         this.metadatas = Config.addIntToArray(this.metadatas, metadata);
      }
   }

   @Override
   public String toString() {
      return "" + this.blockId + ":" + Config.arrayToString(this.metadatas);
   }
}
