package net.minecraft.src;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;

public class PlayerItemParser {
   private static JsonParser jsonParser = new JsonParser();
   public static final String ITEM_TYPE = "type";
   public static final String ITEM_TEXTURE_SIZE = "textureSize";
   public static final String ITEM_USE_PLAYER_TEXTURE = "usePlayerTexture";
   public static final String ITEM_MODELS = "models";
   public static final String MODEL_ID = "id";
   public static final String MODEL_BASE_ID = "baseId";
   public static final String MODEL_TYPE = "type";
   public static final String MODEL_ATTACH_TO = "attachTo";
   public static final String MODEL_INVERT_AXIS = "invertAxis";
   public static final String MODEL_MIRROR_TEXTURE = "mirrorTexture";
   public static final String MODEL_TRANSLATE = "translate";
   public static final String MODEL_ROTATE = "rotate";
   public static final String MODEL_SCALE = "scale";
   public static final String MODEL_BOXES = "boxes";
   public static final String MODEL_SPRITES = "sprites";
   public static final String MODEL_SUBMODEL = "submodel";
   public static final String MODEL_SUBMODELS = "submodels";
   public static final String BOX_TEXTURE_OFFSET = "textureOffset";
   public static final String BOX_COORDINATES = "coordinates";
   public static final String BOX_SIZE_ADD = "sizeAdd";
   public static final String ITEM_TYPE_MODEL = "PlayerItem";
   public static final String MODEL_TYPE_BOX = "ModelBox";

   public static PlayerItemModel parseItemModel(JsonObject obj) {
      String var1 = Json.getString(obj, "type");
      if (!Config.method_399(var1, "PlayerItem")) {
         throw new JsonParseException("Unknown model type: " + var1);
      } else {
         int[] var2 = Json.parseIntArray(obj.get("textureSize"), 2);
         checkNull(var2, "Missing texture size");
         Dimension var3 = new Dimension(var2[0], var2[1]);
         boolean var4 = Json.getBoolean(obj, "usePlayerTexture", false);
         JsonArray var5 = (JsonArray)obj.get("models");
         checkNull(var5, "Missing elements");
         HashMap var6 = new HashMap();
         ArrayList var7 = new ArrayList();
         new ArrayList();

         for (int var8 = 0; var8 < var5.size(); var8++) {
            JsonObject var9 = (JsonObject)var5.get(var8);
            String var10 = Json.getString(var9, "baseId");
            if (var10 != null) {
               JsonObject var11 = (JsonObject)var6.get(var10);
               if (var11 == null) {
                  Config.warn("BaseID not found: " + var10);
                  continue;
               }

               for (Entry var14 : var11.entrySet()) {
                  if (!var9.has((String)var14.getKey())) {
                     var9.add((String)var14.getKey(), (JsonElement)var14.getValue());
                  }
               }
            }

            String var16 = Json.getString(var9, "id");
            if (var16 != null) {
               if (!var6.containsKey(var16)) {
                  var6.put(var16, var9);
               } else {
                  Config.warn("Duplicate model ID: " + var16);
               }
            }

            PlayerItemRenderer var17 = parseItemRenderer(var9, var3);
            if (var17 != null) {
               var7.add(var17);
            }
         }

         PlayerItemRenderer[] var15 = (PlayerItemRenderer[])var7.toArray(new PlayerItemRenderer[var7.size()]);
         return new PlayerItemModel(var3, var4, var15);
      }
   }

   private static void checkNull(Object obj, String msg) {
      if (obj == null) {
         throw new JsonParseException(msg);
      }
   }

   private static ResourceLocation makeResourceLocation(String texture) {
      int var1 = texture.indexOf(58);
      if (var1 < 0) {
         return new ResourceLocation(texture);
      } else {
         String var2 = texture.substring(0, var1);
         String var3 = texture.substring(var1 + 1);
         return new ResourceLocation(var2, var3);
      }
   }

   private static int parseAttachModel(String attachModelStr) {
      if (attachModelStr == null) {
         return 0;
      } else if (attachModelStr.equals("body")) {
         return 0;
      } else if (attachModelStr.equals("head")) {
         return 1;
      } else if (attachModelStr.equals("leftArm")) {
         return 2;
      } else if (attachModelStr.equals("rightArm")) {
         return 3;
      } else if (attachModelStr.equals("leftLeg")) {
         return 4;
      } else if (attachModelStr.equals("rightLeg")) {
         return 5;
      } else if (attachModelStr.equals("cape")) {
         return 6;
      } else {
         Config.warn("Unknown attachModel: " + attachModelStr);
         return 0;
      }
   }

   private static PlayerItemRenderer parseItemRenderer(JsonObject elem, Dimension textureDim) {
      String var2 = Json.getString(elem, "type");
      if (!Config.method_399(var2, "ModelBox")) {
         Config.warn("Unknown model type: " + var2);
         return null;
      } else {
         String var3 = Json.getString(elem, "attachTo");
         int var4 = parseAttachModel(var3);
         float var5 = Json.getFloat(elem, "scale", 1.0F);
         ModelPlayerItem var6 = new ModelPlayerItem();
         var6.textureWidth = textureDim.width;
         var6.textureHeight = textureDim.height;
         ModelRenderer var7 = parseModelRenderer(elem, var6);
         return new PlayerItemRenderer(var4, var5, var7);
      }
   }

   private static ModelRenderer parseModelRenderer(JsonObject elem, ModelBase modelBase) {
      ModelRenderer var2 = new ModelRenderer(modelBase);
      String var3 = Json.getString(elem, "invertAxis", "").toLowerCase();
      boolean var4 = var3.contains("x");
      boolean var5 = var3.contains("y");
      boolean var6 = var3.contains("z");
      float[] var7 = Json.parseFloatArray(elem.get("translate"), 3, new float[3]);
      if (var4) {
         var7[0] = -var7[0];
      }

      if (var5) {
         var7[1] = -var7[1];
      }

      if (var6) {
         var7[2] = -var7[2];
      }

      float[] var8 = Json.parseFloatArray(elem.get("rotate"), 3, new float[3]);

      for (int var9 = 0; var9 < var8.length; var9++) {
         var8[var9] = var8[var9] / (float)180 * (float) (Math.PI * 16) * 0.0625F;
      }

      if (var4) {
         var8[0] = -var8[0];
      }

      if (var5) {
         var8[1] = -var8[1];
      }

      if (var6) {
         var8[2] = -var8[2];
      }

      var2.setRotationPoint(var7[0], var7[1], var7[2]);
      var2.rotateAngleX = var8[0];
      var2.rotateAngleY = var8[1];
      var2.rotateAngleZ = var8[2];
      String var20 = Json.getString(elem, "mirrorTexture", "").toLowerCase();
      boolean var10 = var20.contains("u");
      boolean var11 = var20.contains("v");
      if (var10) {
         var2.mirror = true;
      }

      if (var11) {
         var2.mirrorV = true;
      }

      JsonArray var12 = elem.getAsJsonArray("boxes");
      if (var12 != null) {
         for (int var14 = 0; var14 < var12.size(); var14++) {
            JsonObject var13 = var12.get(var14).getAsJsonObject();
            int[] var15 = Json.parseIntArray(var13.get("textureOffset"), 2);
            if (var15 == null) {
               throw new JsonParseException("Texture offset not specified");
            }

            float[] var16 = Json.parseFloatArray(var13.get("coordinates"), 6);
            if (var16 == null) {
               throw new JsonParseException("Coordinates not specified");
            }

            if (var4) {
               var16[0] = -var16[0] - var16[3];
            }

            if (var5) {
               var16[1] = -var16[1] - var16[4];
            }

            if (var6) {
               var16[2] = -var16[2] - var16[5];
            }

            float var17 = Json.getFloat(var13, "sizeAdd", 0.0F);
            var2.setTextureOffset(var15[0], var15[1]);
            var2.addBox(var16[0], var16[1], var16[2], (int)var16[3], (int)var16[4], (int)var16[5], var17);
         }
      }

      JsonArray var22 = elem.getAsJsonArray("sprites");
      if (var22 != null) {
         for (int var23 = 0; var23 < var22.size(); var23++) {
            JsonObject var26 = var22.get(var23).getAsJsonObject();
            int[] var28 = Json.parseIntArray(var26.get("textureOffset"), 2);
            if (var28 == null) {
               throw new JsonParseException("Texture offset not specified");
            }

            float[] var18 = Json.parseFloatArray(var26.get("coordinates"), 6);
            if (var18 == null) {
               throw new JsonParseException("Coordinates not specified");
            }

            if (var4) {
               var18[0] = -var18[0] - var18[3];
            }

            if (var5) {
               var18[1] = -var18[1] - var18[4];
            }

            if (var6) {
               var18[2] = -var18[2] - var18[5];
            }

            float var19 = Json.getFloat(var26, "sizeAdd", 0.0F);
            var2.setTextureOffset(var28[0], var28[1]);
            var2.addSprite(var18[0], var18[1], var18[2], (int)var18[3], (int)var18[4], (int)var18[5], var19);
         }
      }

      JsonObject var21 = (JsonObject)elem.get("submodel");
      if (var21 != null) {
         ModelRenderer var24 = parseModelRenderer(var21, modelBase);
         var2.addChild(var24);
      }

      JsonArray var25 = (JsonArray)elem.get("submodels");
      if (var25 != null) {
         for (int var27 = 0; var27 < var25.size(); var27++) {
            JsonObject var29 = (JsonObject)var25.get(var27);
            ModelRenderer var30 = parseModelRenderer(var29, modelBase);
            var2.addChild(var30);
         }
      }

      return var2;
   }
}
