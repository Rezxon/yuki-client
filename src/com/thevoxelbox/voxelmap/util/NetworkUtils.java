package com.thevoxelbox.voxelmap.util;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;

public class NetworkUtils {
   private static ArrayList<InetAddress> localAddresses;
   private static ArrayList<InetAddress> netmasks;

   public static void enumerateInterfaces() throws SocketException {
      localAddresses = new ArrayList<>();
      netmasks = new ArrayList<>();
      Enumeration var0 = NetworkInterface.getNetworkInterfaces();

      while (var0.hasMoreElements()) {
         NetworkInterface var1 = (NetworkInterface)var0.nextElement();
         if (var1 != null && !var1.isLoopback() && var1.isUp()) {
            for (InterfaceAddress var3 : var1.getInterfaceAddresses()) {
               if (var3 != null) {
                  InetAddress var4 = var3.getAddress();
                  if (var4 instanceof Inet4Address) {
                     InetAddress var5 = convertNetPrefixToNetmask(var3.getNetworkPrefixLength());
                     if (var5 != null) {
                        localAddresses.add(var4);
                        netmasks.add(var5);
                     }
                  }
               }
            }
         }
      }
   }

   private static InetAddress convertNetPrefixToNetmask(int netPrefix) {
      try {
         int var1 = Integer.MIN_VALUE;

         for (int var2 = netPrefix - 1; var2 > 0; var2--) {
            var1 >>= 1;
         }

         String var4 = Integer.toString(var1 >> 24 & 0xFF)
            + "."
            + Integer.toString(var1 >> 16 & 0xFF)
            + "."
            + Integer.toString(var1 >> 8 & 0xFF)
            + "."
            + Integer.toString(var1 & 0xFF);
         return InetAddress.getByName(var4);
      } catch (Exception var3) {
         var3.printStackTrace();
         return null;
      }
   }

   private static boolean onSameNetwork(InetAddress ip1, InetAddress ip2, InetAddress mask) throws Exception {
      byte[] var3 = ip1.getAddress();
      byte[] var4 = ip2.getAddress();
      byte[] var5 = mask.getAddress();

      for (int var6 = 0; var6 < var3.length; var6++) {
         if ((var3[var6] & var5[var6]) != (var4[var6] & var5[var6])) {
            return false;
         }
      }

      return true;
   }

   public static boolean isOnLan(InetAddress serverAddress) {
      try {
         for (int var1 = 0; var1 < localAddresses.size(); var1++) {
            if (onSameNetwork(localAddresses.get(var1), serverAddress, netmasks.get(var1))) {
               return true;
            }
         }
      } catch (Exception var2) {
      }

      return false;
   }
}
