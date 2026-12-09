# Inserts casts where the decompiler dropped them (the original obfuscator stripped generic signatures, so raw
# collections and Setting.getValue() return Object). Driven by javac diagnostics (file:line, message, source line,
# caret line, and for binary operators the "first type:/second type:" lines).
import re, sys, collections
log = open(sys.argv[1], encoding='utf-8', errors='replace').read().splitlines()
PRIMS = {'boolean': 'Boolean', 'int': 'Integer', 'long': 'Long', 'float': 'Float', 'double': 'Double', 'short': 'Short', 'byte': 'Byte', 'char': 'Character'}
RAW = r'(Object|Object\[\]|Iterator|Comparable|Number|Collection|Set|List|Map|Iterable|Entry|Enumeration)'

def ident_left(s, p):
    while p > 0 and (s[p - 1].isalnum() or s[p - 1] in '_$'): p -= 1
    return p
def match_left(s, p, close, open_):
    depth = 0
    while p >= 0:
        if s[p] == close: depth += 1
        elif s[p] == open_:
            depth -= 1
            if depth == 0: return p
        p -= 1
    return -1
def chain_start(s, p):
    """p = index just after the end of a postfix chain; returns the chain start"""
    p = min(p, len(s))
    while True:
        q = p
        while q > 0 and s[q - 1] == ' ': q -= 1
        if q > 0 and s[q - 1] in ')]':
            o = match_left(s, q - 1, s[q - 1], '(' if s[q - 1] == ')' else '[')
            if o < 0: return None
            r = ident_left(s, o)
            if r == o:
                if s[o] == '(':
                    # cast or grouping: (Type)expr or (expr) -> stop at the paren
                    return o
                p = o; continue
            p = r
        else:
            p = ident_left(s, q)
            if p == q: return None
        q = p
        while q > 0 and s[q - 1] == ' ': q -= 1
        if q > 0 and s[q - 1] == '>':
            o = match_left(s, q - 1, '>', '<')
            if o > 0 and s[o - 1] == '.': q = o
        if q > 0 and s[q - 1] == '.': p = q - 1; continue
        break
    q = p
    while q > 0 and s[q - 1] == ' ': q -= 1
    if q >= 3 and s[q - 3:q] == 'new' and (q == 3 or not (s[q - 4].isalnum() or s[q - 4] in '_$')): p = q - 3
    return p
def chain_end(s, p):
    """p = start of an operand; returns index after its postfix chain"""
    n = len(s); i = p
    while i < n and s[i] == ' ': i += 1
    if s.startswith('new ', i): i += 4
    while i < n:
        if s[i].isalnum() or s[i] in '_$.': i += 1
        elif s[i] in '([':
            close = ')' if s[i] == '(' else ']'; depth = 0
            while i < n:
                if s[i] in '([': depth += 1
                elif s[i] in ')]':
                    depth -= 1
                    if depth == 0: break
                i += 1
            i += 1
        elif s[i] == '<' and i > 0 and s[i - 1] == '.':
            i = s.index('>', i) + 1
        else: break
    return min(i, n)
def expr_start_at(s, col):
    if col < len(s) and s[col] in '([':
        return chain_start(s, chain_end(s, ident_left(s, col)))
    if col < len(s) and s[col] == '.':
        return chain_start(s, chain_end(s, col + 1))
    if col < len(s) and (s[col].isalnum() or s[col] in '_$'):
        st = ident_left(s, col + 1)
        return chain_start(s, chain_end(s, st))
    # caret just past the expression (e.g. ternary condition "x.getValue() ? a : b")
    if col > 0 and s[col - 1] in ')]_$' or (col > 0 and s[col - 1].isalnum()):
        return chain_start(s, col)
    return None

fixes = collections.defaultdict(list)
i = 0
while i < len(log):
    m = re.match(r'^(.*\.java):(\d+): error: (.*)$', log[i])
    if not m: i += 1; continue
    f, ln, msg = m.group(1), int(m.group(2)), m.group(3)
    src = log[i + 1] if i + 1 < len(log) else ''
    car = log[i + 2] if i + 2 < len(log) else ''
    col = car.find('^')
    mm = re.match(r'incompatible types: (.+) cannot be converted to (.+)$', msg)
    if mm and col >= 0 and re.fullmatch(RAW, mm.group(1).strip()):
        fixes[f].append(('expr', ln, col, mm.group(2).strip(), src))
    mm = re.match(r"bad operand type Object for unary operator '(!|-)'", msg)
    if mm and col >= 0:
        fixes[f].append(('unary', ln, col, 'Boolean' if mm.group(1) == '!' else 'Float', src))
    mm = re.match(r"bad operand types for binary operator '([^']+)'", msg)
    if mm and col >= 0:
        t1 = log[i + 3].split('first type:')[-1].strip() if i + 3 < len(log) else ''
        t2 = log[i + 4].split('second type:')[-1].strip() if i + 4 < len(log) else ''
        op = mm.group(1)
        def want(other):
            if op in ('&&', '||'): return 'Boolean'
            if other in PRIMS: return PRIMS[other]
            if other in ('String', 'EnumChatFormatting') and op == '+': return 'String'
            if other in PRIMS.values(): return other
            return None
        if t2 == 'Object' and want(t1): fixes[f].append(('right', ln, col, want(t1), src, op))
        elif t1 == 'Object' and want(t2): fixes[f].append(('left', ln, col, want(t2), src, op))
    i += 1

done = skipped = 0
for f, items in fixes.items():
    lines = open(f, encoding='utf-8').read().split('\n')
    by_line = collections.defaultdict(list)
    for it in items: by_line[it[1]].append(it)
    for ln, lst in by_line.items():
        s = lines[ln - 1]
        if s.rstrip() != lst[0][4].rstrip(): skipped += len(lst); continue
        ins = []
        for it in lst:
            kind, _, col, typ = it[0], it[1], it[2], it[3]
            if '#' in typ: skipped += 1; continue
            if kind == 'expr':
                st = expr_start_at(s, col)
                if st is None or (s[:st].strip() == '' and s[st:].lstrip().startswith('.')): skipped += 1; continue
                fm = re.search(r'\bfor\s*\(\s*(?:final\s+)?([\w.$<>\[\], ]+?)\s+\w+\s*:\s*$', s[:st])
                if fm:
                    decl = fm.group(1).strip(); decl = PRIMS.get(decl, decl)
                    text = '(Iterable<' + decl + '>)(Iterable)'
                elif typ in PRIMS: text = '(' + PRIMS[typ] + ')'
                else: text = '(' + typ + ')'
                ins.append((st, text))
            elif kind == 'unary':
                p = col + 1
                while p < len(s) and s[p] == ' ': p += 1
                ins.append((p, '(' + typ + ')'))
            elif kind == 'right':
                op = it[5]; p = s.find(op, col)
                if p != col: skipped += 1; continue
                p += len(op)
                if p < len(s) and s[p] == '=': p += 1
                while p < len(s) and s[p] == ' ': p += 1
                if s[p] == '!': skipped += 1; continue
                ins.append((p, '(' + typ + ')'))
            elif kind == 'left':
                p = col
                while p > 0 and s[p - 1] == ' ': p -= 1
                st = chain_start(s, p)
                if st is None or (s[:st].strip() == '' and s[st:].lstrip().startswith('.')): skipped += 1; continue
                ins.append((st, '(' + typ + ')'))
        for st, text in sorted(set(ins), reverse=True):
            s = s[:st] + text + s[st:]; done += 1
        lines[ln - 1] = s
    open(f, 'w', encoding='utf-8').write('\n'.join(lines))
print('casts inserted', done, 'skipped', skipped, 'files', len(fixes))
