# Re-decompiles, with CFR, the classes Vineflower could not decompile at all.
import os, re, shutil, subprocess, glob
failed = []
for dp, dn, fn in os.walk('final/src'):
    for f in fn:
        p = os.path.join(dp, f)
        head = open(p, encoding='utf-8', errors='replace').read(400)
        if head.startswith("// $VF: Couldn't be decompiled"): failed.append(os.path.relpath(p, 'final/src')[:-5].replace(os.sep, '/'))
print('cfr fallback for', failed)
for c in failed:
    tmp = 'final/cfr_in'; shutil.rmtree(tmp, ignore_errors=True)
    files = [x for x in glob.glob('final/cls/' + c + '.class') + glob.glob('final/cls/' + c + '$*.class')]
    for x in files:
        d = os.path.join(tmp, os.path.dirname(os.path.relpath(x, 'final/cls'))); os.makedirs(d, exist_ok=True); shutil.copy(x, d)
    out = 'final/cfr_out'; shutil.rmtree(out, ignore_errors=True)
    subprocess.run([r'C:\Program Files\Java\jdk-17\bin\java.exe', '-jar', 'tools/cfr-0.152.jar', *[os.path.abspath(x) for x in glob.glob(tmp + '/**/*.class', recursive=True)],
                    '--outputdir', out, '--extraclasspath', os.path.abspath('final/libs/libs-only.jar') + ';' + os.path.abspath('final/cls'),
                    '--decodeenumswitch', 'true', '--sugarenums', 'true', '--removeinnerclasssynthetics', 'true', '--silent', 'true', '--comments', 'false'], check=True)
    src = os.path.join(out, c + '.java')
    if os.path.exists(src):
        shutil.copy(src, os.path.join('final/src', c + '.java')); print('  replaced', c)
    else: print('  CFR produced nothing for', c)
