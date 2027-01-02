"""3.1: pieces of a model that hang in the air are moved until they touch. What is meant to float is named here. snap31.py [dry]"""
import sys,json,re
sys.path.insert(0,'/home/claude/work')
from loose import *
import itertools
FLOAT={'mutantblaze':'.*','blazeking':'.*','riftwalker':'.*','jellyfish':'.*','gear_ender':'.*','gear_blaze':'.*','gear_lich':'.*','gear_prism':'.*','gear_void':'.*','mirrorknight':'.*','voidmother':'.*','voidherald':'.*','seraph':'.*','enderking':'.*','skeletonking':'of.*','ashlich':'orb.*','hive':'.*','creeperking':'.*','mutantender':'bk.*','towerkeeper':'gr.*|ru.*|fh.*|fj.*','dreamflower':'po.*','sand_guardian':'.*','goldface':'fs.*','ghost_spider':'.*','sculk_spider':'.*','moonpriest':'halo','pharaoh':'sun','titan_ghostsails':'.*','titan_ghostship':'.*','snow_titan':'ln','skylord':'.*','siege_ballista':'wheel.*','siege_catapult':'wheel.*','siege_ram':'wheel.*'}
def near(A,B):
    best=(1e9,None)
    S=np.array(list(itertools.product((-1,-.5,0,.5,1),repeat=3)))
    for src,dst,sg in((A,B,1),(B,A,-1)):
        for a in src:
            P=a[1]+(S*a[3])@a[2].T
            for b in dst:
                if np.linalg.norm(a[1]-b[1])-np.linalg.norm(a[3])-np.linalg.norm(b[3])>best[0]:continue
                u=(P-b[1])@b[2];q=np.clip(u,-b[3],b[3]);v=(q-u)@b[2].T;d=np.linalg.norm(v,axis=1);i=int(d.argmin())
                if d[i]<best[0]:best=(float(d[i]),v[i]*sg)
    return best
def groups(n):
    B=load(n);k=len(B);r=one(n)
    span=r[3];g=max(.35,span*.006);C=np.array([b[1] for b in B]);H=np.array([np.linalg.norm(b[3]) for b in B]);P=list(range(k))
    def f(i):
        while P[i]!=i:i=P[i]
        return i
    for i in range(k):
        for j in range(i+1,k):
            if np.linalg.norm(C[i]-C[j])<=H[i]+H[j]+g and f(i)!=f(j) and sat(B[i],B[j],g):P[f(i)]=f(j)
    G={}
    for i in range(k):G.setdefault(f(i),[]).append(i)
    return B,sorted(G.values(),key=lambda q:-sum(float(np.prod(B[i][3])) for i in q)),span
def fix(n,dry):
    out=[]
    for turn in range(40):
        B,G,span=groups(n);d=json.load(open(F+n+'.json'));idx=[(p,b) for p in d['parts'] for b in p['boxes']];moved=False
        for q in G[1:]:
            names={B[i][0] for i in q}
            if all(re.fullmatch(FLOAT.get(n,'-'),x) for x in names):continue
            rest=[B[i] for i in range(len(B)) if i not in set(q)];gap,v=near([B[i] for i in q],rest)
            if gap<1e-3:continue
            v=v*(1+min(.6,span*.01)/gap);par={p['name']:p.get('parent') or '' for p in d['parts']}
            whole=[x for x in names if all(i in q for i in range(len(B)) if B[i][0]==x)];roots=[x for x in whole if par[x] not in names]
            kids=lambda x:[c for c in par if par[c]==x]
            def sub(x):return [x]+[z for c in kids(x) for z in sub(c)]
            W={b[0]:b[2] for b in B}
            if len(whole)==len(names) and len(roots)==1 and all(z in names or not any(b[0]==z for b in B) for z in sub(roots[0])) and par[roots[0]]:
                pa=par[roots[0]];M=W.get(pa)
                if M is None:out.append((n,'skip',roots,round(gap,2)));continue
                l=M.T@v;p=next(p for p in d['parts'] if p['name']==roots[0]);p['pivot']=[round(a+b,4) for a,b in zip(p['pivot'],l)]
            else:
                for i in q:
                    l=B[i][2].T@v;b=idx[i][1]['box']
                    for a in range(3):b[a]=round(b[a]+float(l[a]),4)
            out.append((n,sorted(names)[:2],len(q),'gap',round(gap,2),'of',span));moved=True
            if not dry:json.dump(d,open(F+n+'.json','w'),separators=(',',':'));break
        if dry or not moved:break
    return out
if __name__=='__main__':
    dry='dry' in sys.argv;N=[l.split()[0] for l in open('/tmp/loose.txt') if 'of 614' not in l]
    with mp.Pool() as p:
        for r in p.starmap(fix,[(n,dry) for n in N]):
            for x in r:print(*x)
