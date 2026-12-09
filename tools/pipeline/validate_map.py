import json,re,csv,sys
exec(open('tool/refmap_pairs.py').read().split('pairs={}')[0])
cm={};mm={};fm={}
for r in csv.reader(open('out/mappings/mappings.csv',encoding='utf-8')):
    if not r or r[0]=='kind': continue
    if r[0]=='class': cm[r[1]]=r[4]
    elif r[0]=='method': mm[(r[1],r[2],r[3])]=r[5]
    elif r[0]=='field': fm[(r[1],r[2])]=r[5]
ok=bad=0
for l in open('work2/refmap_classes.tsv'):
    o,r=l.rstrip('\n').split('\t')
    if o in cm: 
        if cm[o]==r: ok+=1
        else: bad+=1; print('CLASS',o,cm[o],r)
print('classes exact',ok,'differ',bad)
srg_ok=same=diff=0; diffs=[]
for f in ['in/mixins.angelica.refmap.json','in/mixins.gtnhlib.refmap.json']:
    for mix,ents in json.load(open(f))['mappings'].items():
        for k,v in ents.items():
            ko,kn,kd=parse(k); vo,vn,vd=parse(v)
            if not (ko and vo) or not re.fullmatch('[Il]+',vn): continue
            got = mm.get((vo,vn,vd)) if kd.startswith('(') else fm.get((vo,vn))
            if got is None: continue
            if got==kn: same+=1
            else: diff+=1; diffs.append((ko,kn,got))
print('refmap members same name',same,'different name',diff)
for d in sorted(set(diffs)): print('  ',d)
