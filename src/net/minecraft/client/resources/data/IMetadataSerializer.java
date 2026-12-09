package net.minecraft.client.resources.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumTypeAdapterFactory;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IRegistry;
import net.minecraft.util.RegistrySimple;

public class IMetadataSerializer {
   private final IRegistry metadataSectionSerializerRegistry = new RegistrySimple();
   private final GsonBuilder gsonBuilder = new GsonBuilder();
   private Gson gson;

   public IMetadataSerializer() {
      this.gsonBuilder.registerTypeHierarchyAdapter(IChatComponent.class, new IChatComponent.Serializer());
      this.gsonBuilder.registerTypeHierarchyAdapter(ChatStyle.class, new ChatStyle.Serializer());
      this.gsonBuilder.registerTypeAdapterFactory(new EnumTypeAdapterFactory());
   }

   public void registerMetadataSectionType(IMetadataSectionSerializer par1, Class par2) {
      this.metadataSectionSerializerRegistry.putObject(par1.getSectionName(), new IMetadataSerializer.Registration(par1, par2, null));
      this.gsonBuilder.registerTypeAdapter(par2, par1);
      this.gson = null;
   }

   public IMetadataSection parseMetadataSection(String par1, JsonObject par2) {
      if (par1 == null) {
         throw new IllegalArgumentException("Metadata section name cannot be null");
      } else if (!par2.has(par1)) {
         return null;
      } else if (!par2.get(par1).isJsonObject()) {
         throw new IllegalArgumentException("Invalid metadata for '" + par1 + "' - expected object, found " + par2.get(par1));
      } else {
         IMetadataSerializer.Registration var3 = (IMetadataSerializer.Registration)this.metadataSectionSerializerRegistry.getObject(par1);
         if (var3 == null) {
            throw new IllegalArgumentException("Don't know how to handle metadata section '" + par1 + "'");
         } else {
            return (IMetadataSection)this.getGson().fromJson(par2.getAsJsonObject(par1), var3.field_110500_b);
         }
      }
   }

   private Gson getGson() {
      if (this.gson == null) {
         this.gson = this.gsonBuilder.create();
      }

      return this.gson;
   }

   public class Registration {
      public final IMetadataSectionSerializer field_110502_a;
      public final Class field_110500_b;

      private Registration(IMetadataSectionSerializer par2, Class par3) {
         this.field_110502_a = par2;
         this.field_110500_b = par3;
      }

      public Registration(IMetadataSectionSerializer par2, Class par3, Object par4) {
         this(par2, par3);
      }
   }
}
