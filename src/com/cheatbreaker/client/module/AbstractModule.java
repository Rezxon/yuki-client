package com.cheatbreaker.client.module;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.EventBus;
import com.cheatbreaker.client.ui.module.CBAnchorHelper;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import com.cheatbreaker.client.ui.module.CBPositionEnum;
import com.cheatbreaker.client.util.ClientRef;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class AbstractModule {
   public Minecraft minecraft;
   private boolean staffModuleEnabled = false;
   private boolean defaultState = false;
   private String name;
   private String description;
   private String[] creators;
   private boolean isEditable = false;
   public boolean defaultRenderHud = false;
   public CBGuiAnchor guiAnchor;
   public CBGuiAnchor defaultGuiAnchor;
   private float field_1 = 0.0F;
   public float height = 0.0F;
   private float field_2 = 0.0F;
   public float field_3 = 0.0F;
   private boolean renderHud = true;
   public boolean staffModule = true;
   public float width = 0.0F;
   public float field_4 = 0.0F;
   public boolean enabled = true;
   private List<Setting> settingsList;
   private List<Object> defaultSettingsValues;
   public Setting scale;
   public Setting scaleBasedOn;
   private Map<Class<? extends EventBus.Event>, Consumer> eventMap;
   private AbstractModule.PreviewType previewType;
   private ResourceLocation previewIconLocation;
   private float previewIconHeight;
   private float previewIconWidth;
   private float previewLabelSize;
   private String previewLabel;
   private ScaledResolution scaledResolution;
   public final CheatBreaker cb;

   public AbstractModule(String string) {
      this.cb = ClientRef.cb;
      this.name = string;
      this.eventMap = new HashMap<>();
      this.minecraft = Minecraft.getMinecraft();
      this.settingsList = new ArrayList<>();
      this.defaultSettingsValues = new ArrayList<>();
      this.scaledResolution = new ScaledResolution(this.minecraft, this.minecraft.field_739, this.minecraft.field_740);
      this.scale = new Setting(this, "Scale").setValue(1.0F).method_467(0.5F, 1.5F);
   }

   public <T extends EventBus.Event> void addEvent(Class<T> eventClass, Consumer<T> consumer) {
      this.eventMap.put(eventClass, consumer);
   }

   public void addAllEvents() {
      for (Entry var2 : this.eventMap.entrySet()) {
         this.cb.getEventBus().addEvent((Class)var2.getKey(), (Consumer)var2.getValue());
      }
   }

   public void removeAllEvents() {
      for (Entry var2 : this.eventMap.entrySet()) {
         this.cb.getEventBus().removeEvent((Class)var2.getKey(), (Consumer)var2.getValue());
      }
   }

   public void setState(boolean state) {
      if (this.cb != null && this.cb.isProfileInitComplete() && state != this.defaultRenderHud) {
         this.cb.createNewProfile();
      }

      if (state) {
         if (!this.isEditable) {
            this.isEditable = true;
            this.addAllEvents();
         }
      } else if (this.isEditable) {
         this.isEditable = false;
         this.removeAllEvents();
      }
   }

   public void setDefaultState(boolean state) {
      if (state) {
         if (!this.isEditable) {
            this.isEditable = true;
            this.addAllEvents();
         }
      } else if (this.isEditable) {
         this.isEditable = false;
         this.removeAllEvents();
      }

      this.defaultRenderHud = this.isEditable;
   }

   public void setTranslations(float x, float y) {
      this.field_1 = x;
      this.field_2 = y;
   }

   public void setDefaultTranslations(float x, float y) {
      this.field_1 = x;
      this.field_2 = y;
      this.height = x;
      this.field_3 = y;
   }

   public void setDimensions(float width, float height) {
      this.width = width;
      this.field_4 = height;
   }

   public boolean isStaffEnabledModule() {
      return this.staffModuleEnabled;
   }

   public void setStaffModule(boolean bl) {
      this.staffModuleEnabled = bl;
   }

   public boolean isDefaultState() {
      return this.defaultState;
   }

   public void setStaffModuleEnabled(boolean bl) {
      this.defaultState = bl;
      if (!bl && this.isIsEditable()) {
         this.setState(false);
      }
   }

   public boolean isIsEditable() {
      return this.isEditable;
   }

   public String getName() {
      return this.name;
   }

   public void setDescription(String description) {
      this.description = description;
   }

   public void setCreators(String[] creators) {
      this.creators = creators;
   }

   public String getDescription() {
      return this.description;
   }

   public String[] getCreators() {
      return this.creators;
   }

   public float getWidth() {
      return this.width;
   }

   public float method_208() {
      return this.field_4;
   }

   public float method_205() {
      return this.field_1;
   }

   public float method_204() {
      return this.field_2;
   }

   public void method_207(float var1) {
      this.field_2 = var1;
   }

   public void method_206(float var1) {
      this.field_1 = var1;
   }

   public List<Setting> getSettingsList() {
      return this.settingsList;
   }

   public List<Object> getDefaultSettingsValues() {
      return this.defaultSettingsValues;
   }

   public void scaleAndTranslate(ScaledResolution resolution) {
      this.scaleAndTranslate(resolution, this.width, this.field_4);
   }

   public void scaleAndTranslate(ScaledResolution resolution, float f, float f2) {
      float var4 = 0.0F;
      float var5 = 0.0F;
      GL11.glScalef(this.getScaleMaster(), this.getScaleMaster(), this.getScaleMaster());
      f *= this.getScaleMaster();
      f2 *= this.getScaleMaster();
      switch (AbstractModule$1.$SwitchMap$com$cheatbreaker$client$ui$module$CBGuiAnchor[this.guiAnchor.ordinal()]) {
         case 1:
            var4 = 2.0F;
            var5 = 2.0F;
            break;
         case 2:
            var4 = 2.0F;
            var5 = (float)(resolution.getScaledHeight() / 2) - f2 / 2.0F;
            break;
         case 3:
            var5 = (float)resolution.getScaledHeight() - f2 - 2.0F;
            var4 = 2.0F;
            break;
         case 4:
            var4 = (float)(resolution.getScaledWidth() / 2) - f / 2.0F;
            var5 = 2.0F;
            break;
         case 5:
            var4 = (float)(resolution.getScaledWidth() / 2) - f / 2.0F;
            var5 = (float)(resolution.getScaledHeight() / 2) - f2 / 2.0F;
            break;
         case 6:
            var4 = (float)(resolution.getScaledWidth() / 2) - f;
            var5 = (float)resolution.getScaledHeight() - f2 - 2.0F;
            break;
         case 7:
            var4 = (float)(resolution.getScaledWidth() / 2);
            var5 = (float)resolution.getScaledHeight() - f2 - 2.0F;
            break;
         case 8:
            var4 = (float)resolution.getScaledWidth() - f - 2.0F;
            var5 = 2.0F;
            break;
         case 9:
            var4 = (float)resolution.getScaledWidth() - f;
            var5 = (float)(resolution.getScaledHeight() / 2) - f2 / 2.0F;
            break;
         case 10:
            var4 = (float)resolution.getScaledWidth() - f;
            var5 = (float)resolution.getScaledHeight() - f2;
      }

      GL11.glTranslatef(var4 / this.getScaleMaster(), var5 / this.getScaleMaster(), 0.0F);
      GL11.glTranslatef(this.field_1 / this.getScaleMaster(), this.field_2 / this.getScaleMaster(), 0.0F);
   }

   public float[] getScaledPoints(ScaledResolution scaledResolution, boolean bl) {
      float var3 = 0.0F;
      float var4 = 0.0F;
      float var5 = this.width * this.getScaleMaster();
      float var6 = this.field_4 * this.getScaleMaster();
      switch (AbstractModule$1.$SwitchMap$com$cheatbreaker$client$ui$module$CBGuiAnchor[this.guiAnchor.ordinal()]) {
         case 1:
            var3 = 2.0F;
            var4 = 2.0F;
            break;
         case 2:
            var3 = 2.0F;
            var4 = (float)(scaledResolution.getScaledHeight() / 2) - var6 / 2.0F;
            break;
         case 3:
            var4 = (float)scaledResolution.getScaledHeight() - var6 - 2.0F;
            var3 = 2.0F;
            break;
         case 4:
            var3 = (float)(scaledResolution.getScaledWidth() / 2) - var5 / 2.0F;
            var4 = 2.0F;
            break;
         case 5:
            var3 = (float)(scaledResolution.getScaledWidth() / 2) - var5 / 2.0F;
            var4 = (float)(scaledResolution.getScaledHeight() / 2) - var6 / 2.0F;
            break;
         case 6:
            var3 = (float)(scaledResolution.getScaledWidth() / 2) - var5;
            var4 = (float)scaledResolution.getScaledHeight() - var6 - 2.0F;
            break;
         case 7:
            var3 = (float)(scaledResolution.getScaledWidth() / 2);
            var4 = (float)scaledResolution.getScaledHeight() - var6 - 2.0F;
            break;
         case 8:
            var3 = (float)scaledResolution.getScaledWidth() - var5 - 2.0F;
            var4 = 2.0F;
            break;
         case 9:
            var3 = (float)scaledResolution.getScaledWidth() - var5;
            var4 = (float)(scaledResolution.getScaledHeight() / 2) - var6 / 2.0F;
            break;
         case 10:
            var3 = (float)scaledResolution.getScaledWidth() - var5;
            var4 = (float)scaledResolution.getScaledHeight() - var6;
      }

      return new float[]{(var3 + (bl ? this.field_1 : 0.0F)) / this.getScaleMaster(), (var4 + (bl ? this.field_2 : 0.0F)) / this.getScaleMaster()};
   }

   public boolean isRenderHud() {
      return this.renderHud;
   }

   public CBGuiAnchor getGuiAnchor() {
      return this.guiAnchor;
   }

   public void setAnchor(CBGuiAnchor cBGuiAnchor) {
      if (this.cb != null && this.cb.isProfileInitComplete() && cBGuiAnchor != this.defaultGuiAnchor) {
         this.cb.createNewProfile();
      }

      this.guiAnchor = cBGuiAnchor;
   }

   public void setDefaultAnchor(CBGuiAnchor cBGuiAnchor) {
      this.guiAnchor = cBGuiAnchor;
      this.defaultGuiAnchor = cBGuiAnchor;
   }

   public CBPositionEnum getPosition() {
      return CBAnchorHelper.getHorizontalPositionEnum(this.guiAnchor);
   }

   public void setPreviewIcon(ResourceLocation location, int width, int height) {
      this.previewType = AbstractModule.PreviewType.RESOURCE;
      this.previewIconLocation = location;
      this.previewIconHeight = (float)width;
      this.previewIconWidth = (float)height;
   }

   public void setPreviewLabel(String label, float size) {
      this.previewType = AbstractModule.PreviewType.TEXT;
      this.previewLabel = label;
      this.previewLabelSize = size;
   }

   public AbstractModule.PreviewType getPreviewType() {
      return this.previewType;
   }

   public ResourceLocation getPreviewIcon() {
      return this.previewIconLocation;
   }

   public float getPreviewIconHeight() {
      return this.previewIconHeight;
   }

   public float getPreviewIconWidth() {
      return this.previewIconWidth;
   }

   public String getPreviewLabel() {
      return this.previewLabel;
   }

   public float getPreviewLabelSize() {
      return this.previewLabelSize;
   }

   public void setSettingsList(List<Setting> list) {
      this.settingsList = list;
   }

   public void setRenderHud(boolean renderHud) {
      if (this.cb != null && this.cb.isProfileInitComplete() && renderHud != this.staffModule) {
         this.cb.createNewProfile();
      }

      this.renderHud = renderHud;
   }

   public void setDefaultRenderHud(boolean bl) {
      this.renderHud = bl;
      this.staffModule = bl;
   }

   public float getScaleMaster() {
      return (Float)this.scale.getValue();
   }

   public static enum PreviewType {
      TEXT,
      RESOURCE;
   }
}
