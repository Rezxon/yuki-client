# Writes a copy of the jar without the listed classes (used as the compile classpath for the decompiled source).
import sys, zipfile
src, listf, out = sys.argv[1:4]
skip = set(l.strip() for l in open(listf) if l.strip())
n = 0
with zipfile.ZipFile(src) as zi, zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as zo:
    for info in zi.infolist():
        if info.filename in skip: continue
        if info.filename.endswith('/'): continue
        zo.writestr(info, zi.read(info.filename)); n += 1
print('libs-only entries', n, 'skipped', len(skip))
