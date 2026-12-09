package cbloader.hooks;

import cbloader.shaded.web.asm.ClassReader;
import cbloader.shaded.web.asm.ClassWriter;
import cbloader.shaded.web.asm.tree.AbstractInsnNode;
import cbloader.shaded.web.asm.tree.ClassNode;
import cbloader.shaded.web.asm.tree.FieldInsnNode;
import cbloader.shaded.web.asm.tree.InsnList;
import cbloader.shaded.web.asm.tree.InsnNode;
import cbloader.shaded.web.asm.tree.LdcInsnNode;
import cbloader.shaded.web.asm.tree.MethodInsnNode;
import cbloader.shaded.web.asm.tree.MethodNode;
import cbloader.shaded.web.asm.tree.TypeInsnNode;
import cbloader.shaded.web.asm.tree.VarInsnNode;
import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;

public final class HookTransformer implements ClassFileTransformer {
   static final String H = "cbloader/hooks/H";
   static final String MC = "net/minecraft/client/Minecraft";
   static final String ER = "net/minecraft/client/renderer/EntityRenderer";
   static final String WORLD_FIELD = "theWorld";
   static final String WORLD_DESC = "Lnet/minecraft/client/multiplayer/WorldClient;";
   static final String START_GAME = "startGame";
   static final String RUN_TICK = "runTick";
   static final String LOAD_WORLD = "loadWorld";
   static final String TM = "net/minecraft/client/renderer/texture/TextureMap";
   static final String GI = "net/minecraft/client/gui/GuiIngame";
   static final String GUI = "net/minecraft/client/gui/GuiScreen";
   static final String RES = "net/minecraft/client/resources/IResourceManager";
   static final String TM_LOAD = "loadTextureAtlas";
   static final String DISPLAY_GUI = "displayGuiScreen";
   static final String GI_OVERLAY = "renderGameOverlay";
   static final String ER_UPDATE = "updateCameraAndRender";
   static final String ER_RENDER_WORLD = "renderWorld";

   @Override
   public byte[] transform(ClassLoader var1, String var2, Class<?> var3, ProtectionDomain var4, byte[] var5) {
      if (var2 != null
         && (
            var2.equals("net/minecraft/client/Minecraft")
               || var2.equals("net/minecraft/client/renderer/EntityRenderer")
               || var2.equals("net/minecraft/client/renderer/texture/TextureMap")
               || var2.equals("net/minecraft/client/gui/GuiIngame")
         )) {
         try {
            ClassNode var6 = new ClassNode();
            new ClassReader(var5).accept(var6, 0);
            int var7 = 0;

            for (MethodNode var9 : var6.methods) {
               if (var2.equals("net/minecraft/client/Minecraft")) {
                  if (var9.name.equals("startGame") && var9.desc.equals("()V")) {
                     beforeReturns(var9, call("boot", "()V"));
                     var7++;
                  } else if (var9.name.equals("runTick") && var9.desc.equals("()V")) {
                     atHead(var9, ic(0), call("clientTick", "(I)V"));
                     beforeReturns(var9, ic(1), call("clientTick", "(I)V"));
                     var7++;
                  } else if (var9.name.equals("loadWorld") && var9.desc.equals("(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V")) {
                     atHead(
                        var9,
                        new VarInsnNode(25, 0),
                        new FieldInsnNode(180, "net/minecraft/client/Minecraft", "theWorld", "Lnet/minecraft/client/multiplayer/WorldClient;"),
                        call("worldUnload", "(Ljava/lang/Object;)V")
                     );
                     beforeReturns(
                        var9,
                        new VarInsnNode(25, 0),
                        new FieldInsnNode(180, "net/minecraft/client/Minecraft", "theWorld", "Lnet/minecraft/client/multiplayer/WorldClient;"),
                        call("worldLoad", "(Ljava/lang/Object;)V")
                     );
                     var7++;
                  }

                  if (var9.name.equals("displayGuiScreen") && var9.desc.equals("(Lnet/minecraft/client/gui/GuiScreen;)V")) {
                     atHead(
                        var9,
                        new VarInsnNode(25, 1),
                        call("guiOpen", "(Ljava/lang/Object;)Ljava/lang/Object;"),
                        new TypeInsnNode(192, "net/minecraft/client/gui/GuiScreen"),
                        new VarInsnNode(58, 1)
                     );
                     var7++;
                  }
               } else if (!var2.equals("net/minecraft/client/renderer/texture/TextureMap")) {
                  if (var2.equals("net/minecraft/client/gui/GuiIngame")) {
                     if (var9.name.equals("renderGameOverlay") && var9.desc.equals("(FZII)V")) {
                        atHead(var9, ic(0), new VarInsnNode(23, 1), call("overlay", "(IF)V"));
                        beforeReturns(var9, ic(1), new VarInsnNode(23, 1), call("overlay", "(IF)V"));
                        var7++;
                     }
                  } else if (var9.name.equals("updateCameraAndRender") && var9.desc.equals("(F)V")) {
                     atHead(var9, ic(0), new VarInsnNode(23, 1), call("renderTick", "(IF)V"));
                     beforeReturns(var9, ic(1), new VarInsnNode(23, 1), call("renderTick", "(IF)V"));
                     var7++;
                  } else if (var9.name.equals("renderWorld") && var9.desc.equals("(FJ)V") && afterHandSection(var9)) {
                     var7++;
                  }
               } else if (var9.name.equals("loadTextureAtlas") && var9.desc.equals("(Lnet/minecraft/client/resources/IResourceManager;)V")) {
                  AbstractInsnNode[] var10 = var9.instructions.toArray();
                  int var11 = var10.length;
                  int var12 = 0;

                  while (true) {
                     if (var12 < var11) {
                        AbstractInsnNode var13 = var10[var12];
                        if (!(var13 instanceof MethodInsnNode)
                           || var13.getOpcode() != 183
                           || !((MethodInsnNode)var13).owner.equals("net/minecraft/client/renderer/texture/TextureMap")
                           || !((MethodInsnNode)var13).desc.equals("()V")) {
                           var12++;
                           continue;
                        }

                        InsnList var14 = new InsnList();
                        var14.add(ic(0));
                        var14.add(new VarInsnNode(25, 0));
                        var14.add(call("textureStitch", "(ILjava/lang/Object;)V"));
                        var9.instructions.insert(var13, var14);
                        var7++;
                     }

                     atHead(var9, new VarInsnNode(25, 0), call("tmEnter", "(Ljava/lang/Object;)V"));
                     beforeReturns(var9, ic(1), new InsnNode(1), call("textureStitch", "(ILjava/lang/Object;)V"));
                     break;
                  }
               }
            }

            if (var7 == 0) {
               System.out.println("[CBHooks] WARNING: no hook applied to " + var2);
               return null;
            } else {
               System.out.println("[CBHooks] hooked " + var2 + " (" + var7 + " methods)");
               ClassWriter var16 = new ClassWriter(1);
               var6.accept(var16);
               return var16.toByteArray();
            }
         } catch (Throwable var15) {
            System.out.println("[CBHooks] FAILED on " + var2 + ": " + var15);
            return null;
         }
      } else {
         return null;
      }
   }

   static MethodInsnNode call(String var0, String var1) {
      return new MethodInsnNode(184, "cbloader/hooks/H", var0, var1, false);
   }

   static InsnNode ic(int var0) {
      return new InsnNode(3 + var0);
   }

   static void atHead(MethodNode var0, AbstractInsnNode... var1) {
      InsnList var2 = new InsnList();

      for (AbstractInsnNode var6 : var1) {
         var2.add(var6);
      }

      var0.instructions.insert(var2);
   }

   static void beforeReturns(MethodNode var0, AbstractInsnNode... var1) {
      for (AbstractInsnNode var5 : var0.instructions.toArray()) {
         if (var5.getOpcode() == 177) {
            InsnList var6 = new InsnList();

            for (AbstractInsnNode var10 : var1) {
               var6.add(clone(var10));
            }

            var0.instructions.insertBefore(var5, var6);
         }
      }
   }

   static AbstractInsnNode clone(AbstractInsnNode var0) {
      if (var0 instanceof MethodInsnNode) {
         MethodInsnNode var3 = (MethodInsnNode)var0;
         return new MethodInsnNode(var3.getOpcode(), var3.owner, var3.name, var3.desc, var3.itf);
      } else if (var0 instanceof FieldInsnNode) {
         FieldInsnNode var2 = (FieldInsnNode)var0;
         return new FieldInsnNode(var2.getOpcode(), var2.owner, var2.name, var2.desc);
      } else if (var0 instanceof VarInsnNode) {
         VarInsnNode var1 = (VarInsnNode)var0;
         return new VarInsnNode(var1.getOpcode(), var1.var);
      } else {
         return new InsnNode(var0.getOpcode());
      }
   }

   static boolean afterHandSection(MethodNode var0) {
      for (AbstractInsnNode var4 : var0.instructions.toArray()) {
         if (var4 instanceof LdcInsnNode && "hand".equals(((LdcInsnNode)var4).cst)) {
            AbstractInsnNode var5 = var4.getNext();

            while (var5 != null && !(var5 instanceof MethodInsnNode)) {
               var5 = var5.getNext();
            }

            if (var5 == null) {
               return false;
            }

            InsnList var6 = new InsnList();
            var6.add(new VarInsnNode(23, 1));
            var6.add(call("renderWorldLast", "(F)V"));
            var0.instructions.insert(var5, var6);
            return true;
         }
      }

      return false;
   }
}
