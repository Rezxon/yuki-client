package net.minecraft.util;

import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RegistrySimple implements IRegistry {
   private static final Logger logger = LogManager.getLogger();
   public final Map registryObjects = this.createUnderlyingMap();

   public Map createUnderlyingMap() {
      return Maps.newHashMap();
   }

   @Override
   public Object getObject(Object par1) {
      return this.registryObjects.get(par1);
   }

   @Override
   public void putObject(Object par1, Object par2) {
      if (this.registryObjects.containsKey(par1)) {
         logger.debug("Adding duplicate key '" + par1 + "' to registry");
      }

      this.registryObjects.put(par1, par2);
   }

   public Set getKeys() {
      return Collections.unmodifiableSet(this.registryObjects.keySet());
   }

   public boolean containsKey(Object par1) {
      return this.registryObjects.containsKey(par1);
   }
}
