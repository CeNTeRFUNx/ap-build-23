"""3.1: small things look small in the inventory: everything drawn from a model fills its slot as a chest does. Run last but for mips31."""
import json,os,math
A='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/';N='arachnophobia_nightmare:'
rd=lambda p:json.load(open(p,encoding='utf8'))
def chain(m):
    out={};n=0
    while m and n<9:
        n+=1;ns,p=m.split(':') if ':' in m else ('minecraft',m)
        f=(A if ns==N[:-1] else '/home/claude/ref/mc-assets-json/assets/minecraft/')+'models/'+p+'.json'
        if not os.path.exists(f):break
        j=rd(f)
        for k in('elements','display'):
            if k=='display':
                for a,b in j.get('display',{}).items():out.setdefault('display',{}).setdefault(a,b)
            elif k in j:out.setdefault(k,j[k])
        m=j.get('parent')
    return out
def rot(v,r):
    x,y,z=v;a,b,c=(math.radians(q) for q in r)
    x,y=x*math.cos(c)-y*math.sin(c),x*math.sin(c)+y*math.cos(c)
    x,z=x*math.cos(b)+z*math.sin(b),-x*math.sin(b)+z*math.cos(b)
    y,z=y*math.cos(a)-z*math.sin(a),y*math.sin(a)+z*math.cos(a)
    return x,y,z
done=[]
for f in sorted(os.listdir(A+'items')):
    if f.endswith('_slab.json'):continue
    j=rd(A+'items/'+f);m=j.get('model',{})
    if m.get('type')!='minecraft:model':continue
    c=chain(m['model'])
    if 'elements' not in c:continue
    g=c.get('display',{}).get('gui',{});r=g.get('rotation',[0,0,0]);s=g.get('scale',[1,1,1]);t=g.get('translation',[0,0,0]);P=[]
    for e in c['elements']:
        a,b=e['from'],e['to']
        for i in range(8):P.append(rot([((b if i>>k&1 else a)[k]-8)*s[k] for k in range(3)],r))
    x0,x1=min(p[0] for p in P),max(p[0] for p in P);y0,y1=min(p[1] for p in P),max(p[1] for p in P);big=max(x1-x0,y1-y0)
    if big<=0 or 12.6<=big<=17.5 and abs((x0+x1)/2+t[0])<1.6 and abs((y0+y1)/2+t[1])<1.6:continue
    k=14.6/big;k=min(k,4/max(s));ns=[round(v*k,4) for v in s];nt=[round(-(x0+x1)/2*k,3),round(-(y0+y1)/2*k,3),0]
    n='item/fit/'+f[:-5];os.makedirs(A+'models/item/fit',exist_ok=True);old=m['model']
    if old.startswith(N+'item/fit/'):continue
    json.dump({"parent":old,"display":{"gui":{"rotation":r,"translation":nt,"scale":ns}}},open(A+'models/'+n+'.json','w'),separators=(',',':'))
    m['model']=N+n;json.dump(j,open(A+'items/'+f,'w'),separators=(',',':'));done.append((f[:-5],round(big,1)))
print(len(done),done[:60])
