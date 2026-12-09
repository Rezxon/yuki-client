import json,re,sys
def parse(s):
    owner=None
    if s.startswith('L') and ';' in s and ('(' not in s or s.index(';')<s.index('(')):
        owner=s[1:s.index(';')]; s=s[s.index(';')+1:]
    m=re.match(r'^([^(:]*)(.*)$',s); name=m.group(1); desc=m.group(2)
    if desc.startswith(':'): desc=desc[1:]
    return owner,name,desc
def classes(desc): return re.findall(r'L([^;]+);',desc)
pairs={}
for f in sys.argv[1:]:
    d=json.load(open(f))
    for mix,ents in d['mappings'].items():
        for k,v in ents.items():
            ko,kn,kd=parse(k); vo,vn,vd=parse(v)
            if ko and vo: pairs.setdefault(ko,set()).add(vo)
            a,b=classes(kd),classes(vd)
            if kd and len(a)==len(b):
                for x,y in zip(a,b):
                    pairs.setdefault(x,set()).add(y)
for a,bs in sorted(pairs.items()):
    for b in bs:
        if a!=b: print(b+'\t'+a)
