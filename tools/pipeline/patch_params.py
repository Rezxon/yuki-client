p = 'tool/src/Remap.java'
s = open(p).read()
old = '''            String[] rk = paramKey.get(cn.name + "." + m.name + m.desc);
            if (rk == null) continue;
            ClassNode rc = (rk.length > 3 && rk[3].equals("v4") ? refNodes4 : ref).get(rk[0]); if (rc == null) continue;
            for (MethodNode rm : rc.methods) if (rm.name.equals(rk[1]) && rm.desc.equals(rk[2]) && rm.parameters != null) {
                int n = Type.getArgumentTypes(m.desc).length;
                if (rm.parameters.size() != n) break;
                m.parameters = new ArrayList<>();
                for (ParameterNode pn : rm.parameters) m.parameters.add(new ParameterNode(pn.name, pn.access & Opcodes.ACC_FINAL));
                paramsAdded++; break;
            }'''
new = '''            String nk = cn.name + "." + m.name + m.desc;
            for (String[] rk : new String[][]{paramKey.get(nk), paramKey3.get(nk)}) {
                if (rk == null || m.parameters != null) continue;
                ClassNode rc = (rk.length > 3 && rk[3].equals("v4") ? refNodes4 : ref).get(rk[0]); if (rc == null) continue;
                for (MethodNode rm : rc.methods) if (rm.name.equals(rk[1]) && rm.desc.equals(rk[2]) && rm.parameters != null) {
                    int n = Type.getArgumentTypes(m.desc).length;
                    if (rm.parameters.size() != n) break;
                    boolean placeholder = true; for (ParameterNode pn : rm.parameters) if (pn.name != null && !pn.name.matches("p_i?\\\\d+_\\\\d+_")) placeholder = false;
                    if (placeholder && rk.length > 3 && rk[3].equals("v4")) break; // only unnamed MCP params: try the Decencies names
                    m.parameters = new ArrayList<>();
                    for (ParameterNode pn : rm.parameters) m.parameters.add(new ParameterNode(pn.name, pn.access & Opcodes.ACC_FINAL));
                    paramsAdded++; break;
                }
            }'''
assert old in s
s = s.replace(old, new)
s = s.replace('''    static Map<String, String[]> paramKey = new HashMap<>(); // newOwner.newName+newDesc -> ref key''', '''    static Map<String, String[]> paramKey = new HashMap<>(); // newOwner.newName+newDesc -> ref key
    static Map<String, String[]> paramKey3 = new HashMap<>(); // fallback (Decencies) key''')
old2 = '''            paramKey.put(mapClass(owner) + "." + (name.startsWith("<") ? name : methodMap.getOrDefault(k, name)) + mapDesc(desc), pk);'''
assert old2 in s
s = s.replace(old2, '''            String nk2 = mapClass(owner) + "." + (name.startsWith("<") ? name : methodMap.getOrDefault(k, name)) + mapDesc(desc);
            paramKey.put(nk2, pk); paramKey3.put(nk2, e.getValue());''')
open(p, 'w').write(s)
print('ok')
