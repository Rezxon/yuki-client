package com.thevoxelbox.voxelmap.util;

import java.util.ArrayList;
import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.world.biome.BiomeGenBase;

public class MapData {
   private int width;
   private int height;
   private Object dataLock = new Object();
   private Object labelLock = new Object();
   private static int TINTPOS = 16;
   private static int LIGHTPOS = 0;
   private static int OCEANFLOORHEIGHTPOS = 1;
   private static int OCEANFLOORMATERIALPOS = 2;
   private static int OCEANFLOORMETADATAPOS = 3;
   private static int OCEANFLOORTINTPOS = 4;
   private static int OCEANFLOORLIGHTPOS = 5;
   private static int TRANSPARENTHEIGHTPOS = 6;
   private static int TRANSPARENTIDPOS = 7;
   private static int TRANSPARENTMETADATAPOS = 8;
   private static int TRANSPARENTTINTPOS = 9;
   private static int TRANSPARENTLIGHTPOS = 10;
   private static int BIOMEIDPOS = 11;
   private static int field_845 = 12;
   private static int field_846 = 13;
   private static int field_847 = 14;
   private static int field_848 = 15;
   private int[] data;
   public MapData.Point[][] points;
   public ArrayList<MapData.Segment> segments;
   private ArrayList<MapData.BiomeLabel> labels = new ArrayList<>();

   public MapData(int width, int height) {
      this.width = width;
      this.height = height;
      this.data = new int[width * height * TINTPOS];
   }

   public int getLight(int x, int z) {
      return this.getData(x, z, LIGHTPOS);
   }

   public int getOceanFloorHeight(int x, int z) {
      return this.getData(x, z, OCEANFLOORHEIGHTPOS);
   }

   public int getOceanFloorMaterial(int x, int z) {
      return this.getData(x, z, OCEANFLOORMATERIALPOS);
   }

   public int getOceanFloorMetadata(int x, int z) {
      return this.getData(x, z, OCEANFLOORMETADATAPOS);
   }

   public int getOceanFloorBiomeTint(int x, int z) {
      return this.getData(x, z, OCEANFLOORTINTPOS);
   }

   public int getOceanFloorLight(int x, int z) {
      return this.getData(x, z, OCEANFLOORLIGHTPOS);
   }

   public int getTransparentHeight(int x, int z) {
      return this.getData(x, z, TRANSPARENTHEIGHTPOS);
   }

   public int getTransparentId(int x, int z) {
      return this.getData(x, z, TRANSPARENTIDPOS);
   }

   public int getTransparentMetadata(int x, int z) {
      return this.getData(x, z, TRANSPARENTMETADATAPOS);
   }

   public int getTransparentBiomeTint(int x, int z) {
      return this.getData(x, z, TRANSPARENTTINTPOS);
   }

   public int getTransparentLight(int x, int z) {
      return this.getData(x, z, TRANSPARENTLIGHTPOS);
   }

   public int getBiomeID(int x, int z) {
      return this.getData(x, z, BIOMEIDPOS);
   }

   public int method_553(int var1, int var2) {
      return this.getData(var1, var2, field_845);
   }

   public int method_551(int var1, int var2) {
      return this.getData(var1, var2, field_846);
   }

   public int method_554(int var1, int var2) {
      return this.getData(var1, var2, field_847);
   }

   public int method_549(int var1, int var2) {
      return this.getData(var1, var2, field_848);
   }

   public int getData(int x, int z, int bit) {
      int var4 = (x + z * this.width) * TINTPOS + bit;
      return this.data[var4];
   }

   public void setLight(int x, int z, int value) {
      this.setData(x, z, LIGHTPOS, value);
   }

   public void setOceanFloorHeight(int x, int z, int value) {
      this.setData(x, z, OCEANFLOORHEIGHTPOS, value);
   }

   public void setOceanFloorMaterial(int x, int z, int value) {
      this.setData(x, z, OCEANFLOORMATERIALPOS, value);
   }

   public void setOceanFloorMetadata(int x, int z, int value) {
      this.setData(x, z, OCEANFLOORMETADATAPOS, value);
   }

   public void setOceanFloorBiomeTint(int x, int z, int value) {
      this.setData(x, z, OCEANFLOORTINTPOS, value);
   }

   public void setOceanFloorLight(int x, int z, int value) {
      this.setData(x, z, OCEANFLOORLIGHTPOS, value);
   }

   public void setTransparentHeight(int x, int z, int value) {
      this.setData(x, z, TRANSPARENTHEIGHTPOS, value);
   }

   public void setTransparentId(int x, int z, int value) {
      this.setData(x, z, TRANSPARENTIDPOS, value);
   }

   public void setTransparentMetadata(int x, int z, int value) {
      this.setData(x, z, TRANSPARENTMETADATAPOS, value);
   }

   public void setTransparentBiomeTint(int x, int z, int value) {
      this.setData(x, z, TRANSPARENTTINTPOS, value);
   }

   public void setTransparentLight(int x, int z, int value) {
      this.setData(x, z, TRANSPARENTLIGHTPOS, value);
   }

   public void setBiomeID(int x, int z, int value) {
      this.setData(x, z, BIOMEIDPOS, value);
   }

   public void method_552(int var1, int var2, int var3) {
      this.setData(var1, var2, field_845, var3);
   }

   public void method_555(int var1, int var2, int var3) {
      this.setData(var1, var2, field_846, var3);
   }

   public void method_550(int var1, int var2, int var3) {
      this.setData(var1, var2, field_847, var3);
   }

   public void method_556(int var1, int var2, int var3) {
      this.setData(var1, var2, field_848, var3);
   }

   public void setData(int x, int z, int bit, int value) {
      int var5 = (x + z * this.width) * TINTPOS + bit;
      this.data[var5] = value;
   }

   public void moveX(int offset) {
      synchronized (this.dataLock) {
         if (offset > 0) {
            System.arraycopy(this.data, offset * TINTPOS, this.data, 0, this.data.length - offset * TINTPOS);
         } else if (offset < 0) {
            System.arraycopy(this.data, 0, this.data, -offset * TINTPOS, this.data.length + offset * TINTPOS);
         }
      }
   }

   public void moveZ(int offset) {
      synchronized (this.dataLock) {
         if (offset > 0) {
            System.arraycopy(this.data, offset * this.width * TINTPOS, this.data, 0, this.data.length - offset * this.width * TINTPOS);
         } else if (offset < 0) {
            System.arraycopy(this.data, 0, this.data, -offset * this.width * TINTPOS, this.data.length + offset * this.width * TINTPOS);
         }
      }
   }

   public void segmentBiomes() {
      this.points = new MapData.Point[this.width][this.height];
      this.segments = new ArrayList<>();

      for (int var1 = 0; var1 < this.width; var1++) {
         for (int var2 = 0; var2 < this.height; var2++) {
            this.points[var1][var2] = new MapData.Point(var1, var2, this.method_549(var1, var2));
         }
      }

      synchronized (this.dataLock) {
         for (int var8 = 0; var8 < this.width; var8++) {
            for (int var3 = 0; var3 < this.height; var3++) {
               if (!this.points[var8][var3].inSegment) {
                  MapData.Segment var4 = new MapData.Segment(this.points[var8][var3]);
                  this.segments.add(var4);
                  var4.flood();
               }
            }
         }
      }
   }

   public void findCenterOfSegments() {
      if (this.segments != null) {
         for (int var1 = 0; var1 < this.segments.size(); var1++) {
            MapData.Segment var2 = this.segments.get(var1);
            if (var2.centerX != -1) {
               var2.calculateCenter();
            }
         }
      }

      synchronized (this.labelLock) {
         this.labels.clear();
         if (this.segments != null) {
            for (int var8 = 0; var8 < this.segments.size(); var8++) {
               MapData.Segment var3 = this.segments.get(var8);
               if (var3.centerX != -1) {
                  MapData.BiomeLabel var4 = new MapData.BiomeLabel();
                  var4.biomeInt = var3.centerX;
                  var4.size = var3.memberPoints.size();
                  var4.x = var3.centerZ;
                  var4.z = var3.biome;
                  this.labels.add(var4);
               }
            }
         }
      }
   }

   public ArrayList<MapData.BiomeLabel> getBiomeLabels() {
      ArrayList var1 = new ArrayList();
      synchronized (this.labelLock) {
         var1.addAll(this.labels);
         return var1;
      }
   }

   public class BiomeLabel {
      public int biomeInt = -1;
      public int size = 0;
      public int x = 0;
      public int z = 0;
   }

   public class Point {
      public int x;
      public int z;
      public boolean inSegment = false;
      public boolean isCandidate = false;
      public boolean isEroded = false;
      public int layer = -1;
      public int biome = -1;

      public Point(int x, int z, int biome) {
         this.x = x;
         this.z = z;
         this.biome = biome;
      }
   }

   public class Segment {
      public ArrayList<MapData.Point> memberPoints;
      public ArrayList<MapData.Point> currentShell;
      public int centerX;
      public int centerZ = 0;
      public int biome = 0;

      public Segment(MapData.Point point) {
         this.centerX = point.biome;
         this.memberPoints = new ArrayList<>();
         this.memberPoints.add(point);
         this.currentShell = new ArrayList<>();
      }

      public void flood() {
         ArrayList var1 = new ArrayList();
         var1.add(this.memberPoints.remove(0));

         while (var1.size() > 0) {
            MapData.Point var2 = (MapData.Point)var1.remove(0);
            var2.isCandidate = false;
            if (var2.biome == this.centerX) {
               this.memberPoints.add(var2);
               var2.inSegment = true;
               boolean var3 = false;
               if (var2.x < MapData.this.width - 1) {
                  MapData.Point var4 = MapData.this.points[var2.x + 1][var2.z];
                  if (!var4.inSegment && !var4.isCandidate) {
                     var1.add(var4);
                     var4.isCandidate = true;
                  }

                  if (var4.biome != var2.biome) {
                     var3 = true;
                  }
               } else {
                  var3 = true;
               }

               if (var2.x > 0) {
                  MapData.Point var5 = MapData.this.points[var2.x - 1][var2.z];
                  if (!var5.inSegment && !var5.isCandidate) {
                     var1.add(var5);
                     var5.isCandidate = true;
                  }

                  if (var5.biome != var2.biome) {
                     var3 = true;
                  }
               } else {
                  var3 = true;
               }

               if (var2.z < MapData.this.height - 1) {
                  MapData.Point var6 = MapData.this.points[var2.x][var2.z + 1];
                  if (!var6.inSegment && !var6.isCandidate) {
                     var1.add(var6);
                     var6.isCandidate = true;
                  }

                  if (var6.biome != var2.biome) {
                     var3 = true;
                  }
               } else {
                  var3 = true;
               }

               if (var2.z > 0) {
                  MapData.Point var7 = MapData.this.points[var2.x][var2.z - 1];
                  if (!var7.inSegment && !var7.isCandidate) {
                     var1.add(var7);
                     var7.isCandidate = true;
                  }

                  if (var7.biome != var2.biome) {
                     var3 = true;
                  }
               } else {
                  var3 = true;
               }

               if (var3) {
                  var2.layer = 0;
                  this.currentShell.add(var2);
               }
            }
         }
      }

      public void calculateCenter() {
         this.calculateCenterOfMass();
         this.morphologicallyErode();
      }

      public void calculateCenterOfMass() {
         this.calculateCenterOfMass(this.memberPoints);
      }

      public void calculateCenterOfMass(Collection<MapData.Point> points) {
         this.centerZ = 0;
         this.biome = 0;

         for (MapData.Point var3 : points) {
            this.centerZ = this.centerZ + var3.x;
            this.biome = this.biome + var3.z;
         }

         this.centerZ = this.centerZ / points.size();
         this.biome = this.biome / points.size();
      }

      public void calculateClosestPointToCenter(Collection<MapData.Point> points) {
         int var2 = 131072;
         MapData.Point var3 = null;

         for (MapData.Point var5 : points) {
            int var6 = (var5.x - this.centerZ) * (var5.x - this.centerZ) + (var5.z - this.biome) * (var5.z - this.biome);
            if (var6 < var2) {
               var2 = var6;
               var3 = var5;
            }
         }

         this.centerZ = var3.x;
         this.biome = var3.z;
      }

      public void morphologicallyErode() {
         float var1 = (float)(Minecraft.getMinecraft().fontRendererObj.getStringWidth(BiomeGenBase.getBiomeGenArray()[this.centerX].biomeName) + 8);
         float var2 = (float)(MapData.this.width / 32);
         float var3 = 2.0F;
         float var4 = var1 / (float)16 * var2 / var3;
         int var5 = 0;

         while (this.currentShell.size() > 0 && (float)var5 < var4) {
            this.currentShell = this.getNextShell(this.currentShell, ++var5);
         }

         if (this.currentShell.size() > 0) {
            ArrayList var6 = new ArrayList();

            for (MapData.Point var8 : this.memberPoints) {
               if (var8.layer < 0 || var8.layer == var5) {
                  var6.add(var8);
               }
            }

            this.calculateClosestPointToCenter(var6);
         }
      }

      public ArrayList<MapData.Point> getNextShell(Collection<MapData.Point> pointsToCheck, int layer) {
         ArrayList var3 = new ArrayList();

         for (MapData.Point var5 : pointsToCheck) {
            if (var5.x < MapData.this.width - 2) {
               MapData.Point var6 = MapData.this.points[var5.x + 1][var5.z];
               MapData.Point var7 = MapData.this.points[var5.x + 2][var5.z];
               if (var6.biome == var5.biome && var6.layer < 0 && var7.biome == var5.biome && var7.layer < 0) {
                  var6.layer = layer;
                  var7.layer = layer;
                  var3.add(var7);
               } else if (var6.biome == var5.biome && var6.layer < 0) {
                  var6.layer = layer;
                  var3.add(var6);
               } else if (var7.biome == var5.biome && var7.layer < 0) {
                  var7.layer = layer;
                  var3.add(var7);
               }
            }

            if (var5.x > 1) {
               MapData.Point var8 = MapData.this.points[var5.x - 1][var5.z];
               MapData.Point var11 = MapData.this.points[var5.x - 2][var5.z];
               if (var8.biome == var5.biome && var8.layer < 0 && var11.biome == var5.biome && var11.layer < 0) {
                  var8.layer = layer;
                  var11.layer = layer;
                  var3.add(var11);
               } else if (var8.biome == var5.biome && var8.layer < 0) {
                  var8.layer = layer;
                  var3.add(var8);
               } else if (var11.biome == var5.biome && var11.layer < 0) {
                  var11.layer = layer;
                  var3.add(var11);
               }
            }

            if (var5.z < MapData.this.height - 1) {
               MapData.Point var9 = MapData.this.points[var5.x][var5.z + 1];
               if (var9.biome == var5.biome && var9.layer < 0) {
                  var9.layer = layer;
                  var3.add(var9);
               }
            }

            if (var5.z > 0) {
               MapData.Point var10 = MapData.this.points[var5.x][var5.z - 1];
               if (var10.biome == var5.biome && var10.layer < 0) {
                  var10.layer = layer;
                  var3.add(var10);
               }
            }
         }

         if (var3.size() > 0) {
            return var3;
         } else {
            this.calculateCenterOfMass(pointsToCheck);
            this.calculateClosestPointToCenter(pointsToCheck);
            return var3;
         }
      }
   }
}
