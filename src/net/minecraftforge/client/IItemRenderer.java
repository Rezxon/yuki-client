package net.minecraftforge.client;

public interface IItemRenderer {
   public static enum ItemRenderType {
      ENTITY,
      EQUIPPED,
      EQUIPPED_FIRST_PERSON,
      FIRST_PERSON_MAP,
      INVENTORY;
   }

   public static enum ItemRendererHelper {
      ENTITY_BOBBING,
      ENTITY_ROTATION;
   }
}
