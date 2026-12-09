a={};b={}
for f,d in (('work/matches3.tsv',a),('work/matches4.tsv',b)):
    for l in open(f):
        p=l.rstrip('\n').split('\t')
        if p[0]=='C': d[p[1]]=p[2]
both=[k for k in a if a[k]!='-' and b.get(k,'-')!='-']
agree=sum(1 for k in both if a[k].lower()==b[k].lower())
print('matched v3',sum(v!='-' for v in a.values()),'v4',sum(v!='-' for v in b.values()),'both',len(both),'agree',agree)
for k in both:
    if a[k].lower()!=b[k].lower(): print('DISAGREE',k,a[k],b[k])
only4=[k for k in b if b[k]!='-' and a.get(k,'-')=='-']; only3=[k for k in a if a[k]!='-' and b.get(k,'-')=='-']
print('only v4',len(only4),[b[k] for k in only4][:30]); print('only v3',len(only3),[a[k] for k in only3][:30])
