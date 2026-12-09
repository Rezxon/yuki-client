p = 'tool/src/Remap.java'
s = open(p).read()
assert 'javacSyntheticNames' not in s
s = s.replace('''        // remaining generated fields: type-derived names''', r'''        javacSyntheticNames(code);
        // remaining generated fields: type-derived names''')
s = s.replace('''    static void applyField(String key, String name, String why) {''', r'''    /** javac's own names for synthetic fields: enum switch maps ($SwitchMap$pkg$Enum), outer instance (this$0) and captured locals (val$x) */
    static void javacSyntheticNames(Map<String, ClassNode> code) {
        int sw = 0, outer = 0, cap = 0;
        for (ClassNode cn : code.values()) {
            for (MethodNode m : cn.methods) {
                if (!m.name.equals("<clinit>") || m.instructions == null) continue;
                AbstractInsnNode[] ins = m.instructions.toArray();
                for (int i = 0; i + 3 < ins.length; i++) {
                    if (!(ins[i] instanceof MethodInsnNode) || !((MethodInsnNode) ins[i]).name.equals("values")) continue;
                    MethodInsnNode v = (MethodInsnNode) ins[i];
                    int j = i + 1; while (j < ins.length && ins[j].getOpcode() < 0) j++;
                    if (j >= ins.length || ins[j].getOpcode() != Opcodes.ARRAYLENGTH) continue;
                    j++; while (j < ins.length && ins[j].getOpcode() < 0) j++;
                    if (j >= ins.length || ins[j].getOpcode() != Opcodes.NEWARRAY) continue;
                    j++; while (j < ins.length && ins[j].getOpcode() < 0) j++;
                    if (j >= ins.length || ins[j].getOpcode() != Opcodes.PUTSTATIC) continue;
                    FieldInsnNode f = (FieldInsnNode) ins[j];
                    if (!f.owner.equals(cn.name) || !f.desc.equals("[I")) continue;
                    String enumName = mapClass(v.owner);
                    String name = "$SwitchMap$" + enumName.replace('/', '$');
                    String key = cn.name + "." + f.name + ":" + f.desc;
                    if (name.equals(fieldMap.get(key))) continue;
                    if (fieldNameTaken(cn.name, name) || descendantHas(cn.name, name, f.desc, false)) continue;
                    fieldMap.put(key, name); fieldSource.put(key, "javac synthetic: enum switch map"); sw++;
                }
            }
            // inner classes: fields assigned straight from constructor parameters
            String nn = mapClass(cn.name); int d = nn.lastIndexOf('$'); if (d < 0) continue;
            String outerName = nn.substring(0, d); boolean anon = nn.substring(d + 1).matches("\\d+");
            for (MethodNode m : cn.methods) {
                if (!m.name.equals("<init>") || m.instructions == null) continue;
                Type[] at = Type.getArgumentTypes(m.desc);
                int[] slotToArg = new int[64]; Arrays.fill(slotToArg, -1); int slot = 1; for (int i = 0; i < at.length && slot < 64; i++) { slotToArg[slot] = i; slot += at[i].getSize(); }
                AbstractInsnNode[] ins = m.instructions.toArray();
                for (int i = 0; i + 2 < ins.length; i++) {
                    if (ins[i].getOpcode() != Opcodes.ALOAD || ((VarInsnNode) ins[i]).var != 0) continue;
                    AbstractInsnNode ld = ins[i + 1], put = ins[i + 2];
                    if (!(ld instanceof VarInsnNode) || ld.getOpcode() == Opcodes.ALOAD && ((VarInsnNode) ld).var == 0 || put.getOpcode() != Opcodes.PUTFIELD) continue;
                    FieldInsnNode f = (FieldInsnNode) put; if (!f.owner.equals(cn.name)) continue;
                    int var = ((VarInsnNode) ld).var; if (var >= 64 || slotToArg[var] < 0) continue;
                    String key = cn.name + "." + f.name + ":" + f.desc; String cur = fieldMap.get(key);
                    if (cur == null || cur.startsWith("this$") || cur.startsWith("val$")) continue;
                    String src = fieldSource.getOrDefault(key, "");
                    if (!(generated(cur) || src.startsWith("inferred"))) continue;
                    String name;
                    if (f.desc.equals("L" + cn.name.substring(0, cn.name.lastIndexOf('$') > 0 ? cn.name.lastIndexOf('$') : cn.name.length()) + ";") || mapDesc(f.desc).equals("L" + outerName + ";")) { name = "this$0"; outer++; }
                    else if (anon) { name = "val$" + (src.startsWith("inferred") ? cur : simpleOf(f.desc)); cap++; }
                    else continue;
                    String c = name; int k = 2; while (fieldNameTaken(cn.name, c) || descendantHas(cn.name, c, f.desc, false)) c = name + "_" + (k++);
                    fieldMap.put(key, c); fieldSource.put(key, "javac synthetic: " + (name.equals("this$0") ? "outer instance" : "captured variable"));
                }
            }
        }
        System.out.println("javac synthetic names: switch maps " + sw + ", this$0 " + outer + ", captured " + cap);
    }
    static void applyField(String key, String name, String why) {''')
open(p, 'w').write(s)
print('ok')
