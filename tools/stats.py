import re,os,sys,collections
sc=lambda s: bool(re.fullmatch(r'[Il]{8,}',s))
F=Fm=M=Mm=0; refs=set()
for l in open(sys.argv[1]):
    p=l.rstrip('\n').split('\t')
    if p[0]=='C' and p[2]!='-': refs.add(p[2])
    if p[0]=='F':
        if sc(p[2]) or p[2].startswith('field_'): F+=1; Fm+= p[4]!='-'
    if p[0]=='M':
        if sc(p[2]) or p[2].startswith('func_'): M+=1; Mm+= p[4]!='-'
print('fields',Fm,'/',F,' methods',Mm,'/',M)
allref=set()
for dp,dn,fn in os.walk('refbin'):
    for f in fn:
        if f.endswith('.class'): allref.add(os.path.relpath(os.path.join(dp,f),'refbin')[:-6].replace(os.sep,'/'))
un=sorted(allref-refs)
print('unmatched ref', len(un))
print(collections.Counter('/'.join(x.split('/')[:-1]) for x in un).most_common(25))
print([x for x in un if '$' not in x][:100])
