package net.minecraft.client.resources;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Map;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;

public class SimpleResource implements IResource {
   private final Map mapMetadataSections = Maps.newHashMap();
   private final ResourceLocation srResourceLocation;
   private final InputStream resourceInputStream;
   private final InputStream mcmetaInputStream;
   private final IMetadataSerializer srMetadataSerializer;
   private boolean mcmetaJsonChecked;
   private JsonObject mcmetaJson;

   public SimpleResource(ResourceLocation par1, InputStream par2, InputStream par3, IMetadataSerializer par4) {
      this.srResourceLocation = par1;
      this.resourceInputStream = par2;
      this.mcmetaInputStream = par3;
      this.srMetadataSerializer = par4;
   }

   @Override
   public InputStream getInputStream() {
      return this.resourceInputStream;
   }

   @Override
   public boolean hasMetadata() {
      return this.mcmetaInputStream != null;
   }

   @Override
   public IMetadataSection getMetadata(String par1) {
      if (!this.hasMetadata()) {
         return null;
      } else {
         if (this.mcmetaJson == null && !this.mcmetaJsonChecked) {
            this.mcmetaJsonChecked = true;
            BufferedReader var2 = null;

            try {
               var2 = new BufferedReader(new InputStreamReader(this.mcmetaInputStream));
               this.mcmetaJson = new JsonParser().parse(var2).getAsJsonObject();
            } finally {
               IOUtils.closeQuietly((Reader)var2);
            }
         }

         IMetadataSection var6 = (IMetadataSection)this.mapMetadataSections.get(par1);
         if (var6 == null) {
            var6 = this.srMetadataSerializer.parseMetadataSection(par1, this.mcmetaJson);
         }

         return var6;
      }
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (this == p_equals_1_) {
         return true;
      } else if (p_equals_1_ instanceof SimpleResource) {
         SimpleResource var2 = (SimpleResource)p_equals_1_;
         return this.srResourceLocation != null ? this.srResourceLocation.equals(var2.srResourceLocation) : var2.srResourceLocation == null;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return this.srResourceLocation == null ? 0 : this.srResourceLocation.hashCode();
   }
}
