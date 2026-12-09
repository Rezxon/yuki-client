package net.minecraftforge.common.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class ConfigCategory {
   private final String name;
   private final ConfigCategory parent;
   private String comment;
   private String langKey;
   private boolean worldRestart;
   private boolean mcRestart;
   private Class<?> entryClass;
   private final Map<String, Property> props = new TreeMap<>();
   private final List<ConfigCategory> children = new ArrayList<>();

   public ConfigCategory(String var1) {
      this(var1, null);
   }

   public ConfigCategory(String var1, ConfigCategory var2) {
      this.name = var1;
      this.parent = var2;
      if (var2 != null) {
         var2.children.add(this);
      }
   }

   public String getName() {
      return this.name;
   }

   public String getQualifiedName() {
      return this.parent == null ? this.name : this.parent.getQualifiedName() + "." + this.name;
   }

   public ConfigCategory getParent() {
      return this.parent;
   }

   public Property get(String var1) {
      return this.props.get(var1);
   }

   public boolean containsKey(String var1) {
      return this.props.containsKey(var1);
   }

   public void put(String var1, Property var2) {
      this.props.put(var1, var2);
   }

   public Property remove(String var1) {
      return this.props.remove(var1);
   }

   public Set<String> keySet() {
      return this.props.keySet();
   }

   public Map<String, Property> getValues() {
      return this.props;
   }

   public int size() {
      return this.props.size();
   }

   public List<ConfigCategory> getChildren() {
      return this.children;
   }

   public ConfigCategory setComment(String var1) {
      this.comment = var1;
      return this;
   }

   public String getComment() {
      return this.comment;
   }

   public ConfigCategory setLanguageKey(String var1) {
      this.langKey = var1;
      return this;
   }

   public String getLanguagekey() {
      return this.langKey == null ? this.getQualifiedName() : this.langKey;
   }

   public ConfigCategory setRequiresWorldRestart(boolean var1) {
      this.worldRestart = var1;
      return this;
   }

   public boolean requiresWorldRestart() {
      return this.worldRestart;
   }

   public ConfigCategory setRequiresMcRestart(boolean var1) {
      this.mcRestart = var1;
      return this;
   }

   public boolean requiresMcRestart() {
      return this.mcRestart;
   }

   public ConfigCategory setConfigEntryClass(Class<?> var1) {
      this.entryClass = var1;
      return this;
   }

   public Class<?> getConfigEntryClass() {
      return this.entryClass;
   }
}
