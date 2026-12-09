# Restores explicit arrays at varargs call sites the decompiler collapsed. The original code passed e.g.
# "new String[]{...}" to an Object... parameter (or a single int[][] wrapped in a new int[][][]{...}); written in
# varargs form, javac builds an Object[] instead (ClassCastException where the callee casts it back to String[]) or
# spreads the single array argument. VarargScan lists the original call sites (final/vararg-sites.tsv); CallCheck
# lists the methods whose rebuilt array creations differ (final/call-check.txt). Only call sites in those methods are
# rewritten, as  callee(fixed..., new T[]{varargs...}).
# usage: python tool/varargfix.py final/vararg-sites.tsv final/call-check.txt     (log: final/varargfix.log)
import re, sys, collections
sys.path.insert(0, 'tool')
from narrowfix_lib import find_method, argc as _argc

def argc(desc):
    return _argc(desc[desc.index('(') + 1:desc.index(')')])

def java_type(internal):
    dims = 0
    while internal.startswith('['): dims += 1; internal = internal[1:]
    prim = {'I': 'int', 'J': 'long', 'F': 'float', 'D': 'double', 'Z': 'boolean', 'B': 'byte', 'S': 'short', 'C': 'char'}
    if dims and internal in prim: base = prim[internal]
    else: base = internal[1:-1] if internal.startswith('L') else internal
    t = base.replace('/', '.').replace('$', '.')
    if t.startswith('java.lang.') and t.count('.') == 2: t = t[10:]
    return t + '[]' * dims

def split_args(s, start):
    """s[start] is just after '('. Returns (list of arg strings, index of the matching ')')."""
    depth = 0; i = start; cur = start; args = []; q = None
    while i < len(s):
        c = s[i]
        if q:
            if c == '\\': i += 2; continue
            if c == q: q = None
        elif c in '"\'': q = c
        elif c in '([{': depth += 1
        elif c in ')]}':
            if depth == 0:
                if s[cur:i].strip(): args.append(s[cur:i])
                return args, i
            depth -= 1
        elif c == ',' and depth == 0:
            args.append(s[cur:i]); cur = i + 1
        i += 1
    return None, None

flagged = set()
for l in open(sys.argv[2], encoding='utf-8'):
    if l.startswith('    ') or l.startswith('methods'): continue
    flagged.add(l.strip())
anew = set()
cur = None
for l in open(sys.argv[2], encoding='utf-8'):
    if not l.startswith('    '): cur = l.strip(); continue
    if l.strip().startswith('anewarray ') and not cur.endswith('<clinit>()V'): anew.add(cur)

sites = collections.defaultdict(list)
for l in open(sys.argv[1], encoding='utf-8'):
    cls, m, desc, callee, cdesc, elem, cnt = l.rstrip('\n').split('\t')
    key = cls + '.' + m + desc
    if key in anew: sites[(cls, m, desc)].append((callee, cdesc, elem, int(cnt)))

log = open('final/varargfix.log', 'a', encoding='utf-8'); fixed = 0; missed = []
for (cls, m, desc), lst in sorted(sites.items()):
    parts = cls.split('$'); top = parts[0]; inner = [p for p in parts[1:] if not p.isdigit()]
    f = 'final/src/' + top + '.java'
    lines = open(f, encoding='utf-8').read().split('\n')
    span = find_method(lines, top.split('/')[-1], inner, m, argc(desc))
    if not span: missed.append(cls + '.' + m + desc); continue
    body = '\n'.join(lines[span[0]:span[1] + 1]); orig = body
    for callee, cdesc, elem, cnt in lst:
        nfixed = argc(cdesc) - 1; jt = java_type(elem) + '[]'  # type of the array being created
        pos = 0
        while True:
            mm = re.compile(r'\b' + re.escape(callee) + r'\s*\(').search(body, pos)
            if not mm: break
            args, end = split_args(body, mm.end())
            if args is None: break
            pos = mm.end()
            if len(args) < nfixed: continue
            va = args[nfixed:]
            if len(va) == 1 and re.match(r'\s*new\s+[\w.<>]+\s*(\[\s*\])+\s*\{', va[0]): continue   # already explicit
            if len(va) == 1 and re.match(r'\s*new\s+[\w.<>]+\s*\[', va[0]) and cnt != 1: continue
            if cnt >= 0 and len(va) != cnt: continue
            new_args = args[:nfixed] + ['new ' + jt + '{' + ', '.join(x.strip() for x in va) + '}']
            rep = ', '.join(x.strip() if i < nfixed else x for i, x in enumerate(new_args))
            body = body[:mm.end()] + rep + body[end:]
            pos = mm.end() + len(rep)
            fixed += 1; log.write('explicit %s[] at %s(...) in %s.%s%s\n' % (jt[:-2], callee, cls, m, desc))
    if body != orig:
        lines[span[0]:span[1] + 1] = body.split('\n')
        open(f, 'w', encoding='utf-8').write('\n'.join(lines))
for x in missed: log.write('MISSED ' + x + '\n')
print('varargfix: call sites made explicit', fixed, 'methods missed', len(missed))
for x in missed: print('  missed', x)
