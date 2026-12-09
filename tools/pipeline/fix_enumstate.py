# Source-only fix: fold the flattened enum-constant bodies EnumConnectionState$1..$4 back into the enum
# (constant -> body class taken from EnumConnectionState.<clinit>), as in vanilla 1.7.10.
import os, re, sys
d = sys.argv[1] + '/net/minecraft/network'
main = open(d + '/EnumConnectionState.java', encoding='utf-8').read()
order = {'HANDSHAKING': 2, 'PLAY': 4, 'STATUS': 3, 'LOGIN': 1}
ids = {'HANDSHAKING': -1, 'PLAY': 0, 'STATUS': 1, 'LOGIN': 2}
imports = set(re.findall(r'^import [^;]+;', main, re.M))
bodies = {}
for name, n in order.items():
    src = open(d + '/EnumConnectionState$%d.java' % n, encoding='utf-8').read()
    imports |= set(re.findall(r'^import [^;]+;', src, re.M))
    m = re.search(r'EnumConnectionState\$%d\([^)]*\)\s*\{(.*)\}\s*\}\s*$' % n, src, re.S)
    body = m.group(1).rstrip()
    body = re.sub(r'\n\s*\}\s*$', '', body)  # drop constructor close brace
    bodies[name] = '\n'.join('         ' + l.strip() for l in body.strip().splitlines() if l.strip())
consts = ',\n'.join('   %s(%d) {\n      {\n%s\n      }\n   }' % (k, ids[k], bodies[k]) for k in ['HANDSHAKING', 'PLAY', 'STATUS', 'LOGIN']) + ';'
main = re.sub(r'   HANDSHAKING\("HANDSHAKING".*?LOGIN\("LOGIN", 3, 2, null\);', lambda _: consts, main, flags=re.S)
main = re.sub(r'\n   private EnumConnectionState\(String ignore1, int ignore2, int p_i1197_3_, Object p_i1197_4_\) \{\n      this\(p_i1197_3_\);\n   \}\n', '\n', main)
head, rest = main.split('\n', 1)
rest = re.sub(r'^import [^;]+;\n', '', rest, flags=re.M)
main = head + '\n\n' + '\n'.join(sorted(i for i in imports if 'EnumConnectionState' not in i)) + '\n' + rest.lstrip('\n')
main = main.replace('public enum EnumConnectionState {', '// NOTE: the four constant bodies were stored as separate classes EnumConnectionState$1..$4 in the jar\n// (flattened by the original obfuscator); they are folded back here so the file compiles.\npublic enum EnumConnectionState {')
open(d + '/EnumConnectionState.java', 'w', encoding='utf-8').write(main)
for n in order.values(): os.remove(d + '/EnumConnectionState$%d.java' % n)
print(main[:1500].count('{'), 'ok')
