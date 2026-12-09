package com.thevoxelbox.voxelmap.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class ReflectionUtils {
   public static Object getPrivateFieldValueByType(Object o, Class objectClasstype, Class fieldClasstype) {
      return getPrivateFieldValueByType(o, objectClasstype, fieldClasstype, 0);
   }

   public static Object getPrivateFieldValueByType(Object o, Class objectClasstype, Class fieldClasstype, int index) {
      Class var4 = o.getClass();

      while (!var4.equals(objectClasstype) && var4.getSuperclass() != null) {
         var4 = var4.getSuperclass();
      }

      int var5 = 0;
      Field[] var6 = var4.getDeclaredFields();

      for (int var7 = 0; var7 < var6.length; var7++) {
         if (fieldClasstype.equals(var6[var7].getType())) {
            if (var5 == index) {
               try {
                  var6[var7].setAccessible(true);
                  return var6[var7].get(o);
               } catch (IllegalAccessException var9) {
               }
            }

            var5++;
         }
      }

      return null;
   }

   public static Object getFieldValueByName(Object o, String fieldName) {
      Field[] var2 = o.getClass().getFields();

      for (int var3 = 0; var3 < var2.length; var3++) {
         if (fieldName.equals(var2[var3].getName())) {
            try {
               var2[var3].setAccessible(true);
               return var2[var3].get(o);
            } catch (IllegalAccessException var5) {
            }
         }
      }

      return null;
   }

   public static ArrayList<Field> getFieldsByType(Object o, Class objectClassBaseType, Class fieldClasstype) {
      ArrayList var3 = new ArrayList();

      for (Class var4 = o.getClass(); !var4.equals(objectClassBaseType) && var4.getSuperclass() != null; var4 = var4.getSuperclass()) {
         Field[] var5 = var4.getDeclaredFields();

         for (int var6 = 0; var6 < var5.length; var6++) {
            if (fieldClasstype.equals(var5[var6].getType())) {
               var5[var6].setAccessible(true);
               var3.add(var5[var6]);
            }
         }
      }

      return var3;
   }

   public static Field getFieldByType(Object o, Class objectClasstype, Class fieldClasstype) {
      return getFieldByType(o, objectClasstype, fieldClasstype, 0);
   }

   public static Field getFieldByType(Object o, Class objectClasstype, Class fieldClasstype, int index) {
      Class var4 = o.getClass();

      while (!var4.equals(objectClasstype) && var4.getSuperclass() != null) {
         var4 = var4.getSuperclass();
      }

      int var5 = 0;
      Field[] var6 = var4.getDeclaredFields();

      for (int var7 = 0; var7 < var6.length; var7++) {
         if (fieldClasstype.equals(var6[var7].getType())) {
            if (var5 == index) {
               var6[var7].setAccessible(true);
               return var6[var7];
            }

            var5++;
         }
      }

      return null;
   }

   public static Method getMethodByType(Class objectType, Class returnType, Class... parameterTypes) {
      return getMethodByType(0, objectType, returnType, parameterTypes);
   }

   public static Method getMethodByType(int index, Class objectType, Class returnType, Class... parameterTypes) {
      Method[] var4 = objectType.getDeclaredMethods();
      int var5 = 0;

      for (int var6 = 0; var6 < var4.length; var6++) {
         if (returnType.equals(var4[var6].getReturnType())) {
            Class[] var7 = var4[var6].getParameterTypes();
            if (parameterTypes.length == var7.length) {
               boolean var8 = true;

               for (int var9 = 0; var9 < parameterTypes.length; var9++) {
                  if (parameterTypes[var9] != var7[var9]) {
                     var8 = false;
                  }
               }

               if (var5 == index) {
                  var4[var6].setAccessible(true);
                  return var4[var6];
               }
            }

            var5++;
         }
      }

      return null;
   }

   public static boolean classExists(String className) {
      try {
         Class.forName(className);
         return true;
      } catch (ClassNotFoundException var2) {
         return false;
      }
   }
}
