# Source-level rewrites for recurring decompiler artifacts (run after castfix).
import os, re
n = collections = 0
cnt = {'var': 0, 'registry': 0, 'multiline-for': 0}
for dp, dn, fn in os.walk('final/src'):
    if '.git' in dp: continue
    for f in fn:
        if not f.endswith('.java'): continue
        p = os.path.join(dp, f); s = open(p, encoding='utf-8').read(); o = s
        # "var x = new T(...) {" -> "T x = new T(...) {"  (anonymous class locals; Java 8 has no 'var')
        s, k = re.subn(r'\bvar (\w+) = new ([\w.<>]+)\(', lambda m: m.group(2).split('<')[0] + ' ' + m.group(1) + ' = new ' + m.group(2) + '(', s); cnt['var'] += k
        # registries iterate as raw Iterable
        s, k = re.subn(r'for \((Item|Block) (\w+) : (Item\.itemRegistry|Block\.blockRegistry)\)', r'for (\1 \2 : (Iterable<\1>)(Iterable)\3)', s); cnt['registry'] += k
        # for (T v : expr\n   .call(...)) -> cast the whole iterable
        s, k = re.subn(r'for \((?:final )?([\w.]+) (\w+) : (\w[\w.()]*)\n(\s*)\.', lambda m: 'for (' + m.group(1) + ' ' + m.group(2) + ' : (Iterable<' + m.group(1) + '>)(Iterable)' + m.group(3) + '\n' + m.group(4) + '.', s); cnt['multiline-for'] += k
        if s != o: open(p, 'w', encoding='utf-8').write(s)
print('postfix', cnt)

# imports for exception types that appear only in throws clauses (the decompiler omits them)
import collections
index = collections.defaultdict(set)
for dp, dn, fn in os.walk('final/src'):
    if '.git' in dp: continue
    for f in fn:
        if f.endswith('.java') and '$' not in f:
            pkg = os.path.relpath(dp, 'final/src').replace(os.sep, '.')
            index[f[:-5]].add(pkg)
LANG = {'Exception', 'Throwable', 'Error', 'RuntimeException', 'InterruptedException', 'ClassNotFoundException', 'CloneNotSupportedException',
        'IllegalAccessException', 'InstantiationException', 'NoSuchFieldException', 'NoSuchMethodException', 'IllegalArgumentException', 'IllegalStateException'}
added = 0
for dp, dn, fn in os.walk('final/src'):
    if '.git' in dp: continue
    for f in fn:
        if not f.endswith('.java'): continue
        p = os.path.join(dp, f); s = open(p, encoding='utf-8').read()
        pkg = os.path.relpath(dp, 'final/src').replace(os.sep, '.')
        names = set()
        for m in re.finditer(r'\bthrows\s+([\w.,\s]+?)\s*[{;]', s):
            for t in m.group(1).split(','):
                t = t.strip()
                if t and '.' not in t and t not in LANG: names.add(t)
        imports = []
        for n in sorted(names):
            if re.search(r'^import\s+[\w.]*\.' + re.escape(n) + r';', s, re.M): continue
            pk = index.get(n, set())
            if pkg in pk or len(pk) != 1: continue
            imports.append('import ' + next(iter(pk)) + '.' + n + ';')
        if imports:
            s = re.sub(r'^(package [\w.]+;\n)', lambda m: m.group(1) + '\n' + '\n'.join(imports) + '\n', s, count=1, flags=re.M)
            open(p, 'w', encoding='utf-8').write(s); added += len(imports)
print('throws imports added', added)
