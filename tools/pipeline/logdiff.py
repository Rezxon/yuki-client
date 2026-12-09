# Compare original vs deobf game logs after normalizing names, timestamps, addresses and line numbers.
import csv, re, sys, difflib
out = sys.argv[1]
cm = {}
for r in csv.reader(open(sys.argv[2], encoding='utf-8')):
    if r and r[0] == 'class': cm[r[1]] = r[4]
dotted = {k.replace('/', '.'): v.replace('/', '.') for k, v in cm.items()}
def norm(line):
    line = re.sub(r'\d\d:\d\d:\d\d(\.\d+)?', 'TIME', line)
    line = re.sub(r'@[0-9a-f]{5,}', '@ADDR', line)
    line = re.sub(r'\((?:[\w$]+\.java|Unknown Source):?\d*\)', '(SRC)', line)
    line = re.sub(r'\d+ms', 'Nms', line)
    line = re.sub(r'\b[Il]{8,}(\$[\w$]+)?\b', lambda m: dotted.get(m.group(0), cm.get(m.group(0), m.group(0))), line)
    line = re.sub(r'classesSeen=\d+ cbGameClasses=\d+', 'classesSeen=N cbGameClasses=N', line)
    return line.rstrip()
def load(name):
    lines = []
    for f in ('stdout', 'stderr'):
        try: lines += [norm(l) for l in open('%s/%s-%s.log' % (out, name, f), encoding='utf-8', errors='replace')]
        except FileNotFoundError: pass
    return lines
A = sys.argv[3] if len(sys.argv) > 3 else 'original'; B = sys.argv[4] if len(sys.argv) > 4 else 'deobf'
a, b = load(A), load(B)
print(A, 'lines', len(a), B, 'lines', len(b))
sa, sb = set(a), set(b)
only_a = [l for l in a if l not in sb]; only_b = [l for l in b if l not in sa]
print('--- only in %s (%d) ---' % (A, len(only_a))); print('\n'.join(only_a[:60]))
print('--- only in %s (%d) ---' % (B, len(only_b))); print('\n'.join(only_b[:60]))
