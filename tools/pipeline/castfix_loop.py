import subprocess
for r in range(10):
    subprocess.run(['bash', 'tool/compile_source.sh'], stdout=subprocess.DEVNULL)
    out = subprocess.run(['python', '-I', 'tool/castfix.py', 'final/javac.log'], capture_output=True, text=True).stdout.strip()
    print('castfix round', r + 1, out)
    if out.startswith('casts inserted 0 '): break
