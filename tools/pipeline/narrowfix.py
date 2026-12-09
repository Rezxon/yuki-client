# Vineflower sometimes types an int local as byte/short/char when every constant assigned to it fits (e.g. a loop
# counter "for (byte i = 0; i < 360; i += 90)"). Java then truncates the arithmetic (i2b/i2s/i2c), which changes
# behaviour - that loop never ends. NarrowCheck lists the methods whose recompiled bytecode narrows more than the
# original; in exactly those methods this widens the local declarations of the narrowed kind back to int.
# usage: python tool/narrowfix.py final/narrow-check.txt     (appends to final/narrowfix.log)
import re, sys, os
KIND = {0: 'byte', 1: 'short', 2: 'char'}
LINE = re.compile(r'^(\S+)\.([^.(]+)\((.*?)\)\S*\s+i2b/i2s/i2c original \[(\d+), (\d+), (\d+)\] rebuilt \[(\d+), (\d+), (\d+)\]')
log = open('final/narrowfix.log', 'a', encoding='utf-8')

import sys as _s; _s.path.insert(0, 'tool')
from narrowfix_lib import argc, body_span, find_method

changed = 0; missed = []
for l in open(sys.argv[1], encoding='utf-8'):
    m = LINE.match(l.strip())
    if not m: continue
    cls, name, desc = m.group(1), m.group(2), m.group(3)
    o = [int(x) for x in m.group(4, 5, 6)]; r = [int(x) for x in m.group(7, 8, 9)]
    kinds = [KIND[k] for k in range(3) if r[k] > o[k]]
    parts = cls.split('$'); top = parts[0]
    f = 'final/src/' + top + '.java'
    if not os.path.exists(f): missed.append(cls + '.' + name + ' (no file)'); continue
    lines = open(f, encoding='utf-8').read().split('\n')
    inner = [p for p in parts[1:] if not p.isdigit()]
    if len(inner) != len(parts) - 1: missed.append(cls + '.' + name + ' (anonymous class)'); continue
    span = find_method(lines, top.split('/')[-1], inner, name, argc(desc))
    if not span: missed.append(cls + '.' + name + desc); continue
    n = 0
    for i in range(span[0] + 1, span[1]):
        for k in kinds:
            # local declarations (incl. counted for-loops), not for-each loops and not casts
            new = re.sub(r'(?<![\w.(])' + k + r'(\s+\w+\s*=)', r'int\1', lines[i])
            new = re.sub(r'(\bfor\s*\(\s*)' + k + r'(\s+\w+\s*=)', r'\1int\2', new)
            new = re.sub(r'^(\s*)' + k + r'(\s+\w+\s*;)', r'\1int\2', new)  # declaration without initializer
            if new != lines[i]: lines[i] = new; n += 1
    if n:
        open(f, 'w', encoding='utf-8').write('\n'.join(lines)); changed += n
        log.write('widened %d declaration(s) to int in %s.%s%s\n' % (n, cls, name, desc))
    else:
        missed.append(cls + '.' + name + desc + ' (no narrow local found)')
for x in missed: log.write('MISSED ' + x + '\n')
print('narrowfix: declarations widened', changed, 'missed', len(missed))
for x in missed: print('  missed', x)
