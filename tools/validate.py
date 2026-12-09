import json,re,sys
sys.path.insert(0,'tool')
exec(open('tool/refmap_pairs.py').read().split('pairs={}')[0])
cm={}; mm={}; fm={}
for l in open(sys.argv[1]):
    p=l.rstrip('\n').split('\t')
    if p[0]=='C': cm[p[1]]=p[2]
    elif p[0]=='M': mm[(p[1],p[2],p[3])]=p[4]
    elif p[0]=='F': fm[(p[1],p[2])]=p[4]
ok=bad=0
for l in open('work2/refmap_classes.tsv'):
    o,r=l.rstrip('\n').split('\t')
    if o in cm:
        if cm[o].lower()==r.lower(): ok+=1
        else: bad+=1; print('CLASS BAD',o,cm[o],r)
print('classes ok',ok,'bad',bad)
ok=bad=un=0
for f in ['in/mixins.angelica.refmap.json','in/mixins.gtnhlib.refmap.json']:
    for mix,ents in json.load(open(f))['mappings'].items():
        for k,v in ents.items():
            ko,kn,kd=parse(k); vo,vn,vd=parse(v)
            if not (ko and vo) or kn.startswith('func_') or kn.startswith('field_') or vn.startswith(('func_','field_')): continue
            if not re.fullmatch('[Il]+',vn): continue
            if kd.startswith('('): got=mm.get((vo,vn,vd))
            else: got=fm.get((vo,vn))
            if got is None or got=='-': un+=1; continue
            if got==kn: ok+=1
            else: bad+=1; print('MEMBER BAD',ko,kn,kd,'->',got)
print('members ok',ok,'bad',bad,'unmatched',un)
