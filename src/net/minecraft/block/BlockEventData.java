package net.minecraft.block;

public class BlockEventData {
   private int coordX;
   private int coordY;
   private int coordZ;
   private Block field_151344_d;
   private int eventID;
   private int eventParameter;

   public BlockEventData(int par1, int par2, int par3, Block par4, int par5, int par6) {
      this.coordX = par1;
      this.coordY = par2;
      this.coordZ = par3;
      this.eventID = par5;
      this.eventParameter = par6;
      this.field_151344_d = par4;
   }

   public int func_151340_a() {
      return this.coordX;
   }

   public int func_151342_b() {
      return this.coordY;
   }

   public int func_151341_c() {
      return this.coordZ;
   }

   public int getEventID() {
      return this.eventID;
   }

   public int getEventParameter() {
      return this.eventParameter;
   }

   public Block getBlock() {
      return this.field_151344_d;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (!(p_equals_1_ instanceof BlockEventData)) {
         return false;
      } else {
         BlockEventData var2 = (BlockEventData)p_equals_1_;
         return this.coordX == var2.coordX
            && this.coordY == var2.coordY
            && this.coordZ == var2.coordZ
            && this.eventID == var2.eventID
            && this.eventParameter == var2.eventParameter
            && this.field_151344_d == var2.field_151344_d;
      }
   }

   @Override
   public String toString() {
      return "TE(" + this.coordX + "," + this.coordY + "," + this.coordZ + ")," + this.eventID + "," + this.eventParameter + "," + this.field_151344_d;
   }
}
