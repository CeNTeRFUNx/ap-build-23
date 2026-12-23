from pix import *
A_='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/';M='arachnophobia_nightmare'
def J(p,o):os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(o,open(p,'w'),separators=(',',':'))
def rects(dep): # greedy merge of equal thickness
    d=dep.copy();h,w=d.shape;O=[]
    while d.any():
        best=None
        for y in range(h):
            for x in range(w):
                t=d[y,x]
                if t<=0:continue
                mw=w
                for y2 in range(y,h):
                    if d[y2,x]!=t:break
                    k=0
                    while x+k<w and k<mw and d[y2,x+k]==t:k+=1
                    mw=k;a=mw*(y2-y+1)
                    if best is None or a>best[0]:best=(a,x,y,mw,y2-y+1,t)
        _,x,y,ww,hh,t=best;d[y:y+hh,x:x+ww]=0;O.append((x,y,ww,hh,t))
    return O
import pickle
PK=pickle.load(open('/tmp/items.pkl','rb')) if os.path.exists('/tmp/items.pkl') else None
def hand(n):
    o,z=PK[0][('h',n)];al=o[...,3]>128;e=al&(z<-20);d=np.clip(np.round(1+np.where(al,z,0)/1.1),1,5);d[e]=1;return o[...,:3],al,d.astype(int)
def save_icons():
    r,b=PK
    for (k,n),v in r.items():
        if k!='h':Image.fromarray(v).save(A_+f'textures/item/{n}.png')
    for n,v in b.items():Image.fromarray(v).save(A_+f'textures/item/{n}.png')
def model(n):
    rgb,al,dep=hand(n);dep=np.where(al,np.maximum(dep,1),0);img(rgb,al).save(A_+f'textures/item/{n}_hand.png');E=[];uv=lambda a,b,c,d:[round(v/3,4) for v in(a,b,c,d)];p=np.pad(dep,1)
    for x,y,w,h,t in rects(dep):
        z=(t*.5+.25)*.5*1.2;f={'north':{'uv':uv(x+w,y,x,y+h),'texture':'#t'},'south':{'uv':uv(x,y,x+w,y+h),'texture':'#t'}}
        if (p[y,x+1:x+w+1]<t).any():f['up']={'uv':uv(x,y,x+w,y+1),'texture':'#t'}
        if (p[y+h+1,x+1:x+w+1]<t).any():f['down']={'uv':uv(x,y+h-1,x+w,y+h),'texture':'#t'}
        if (p[y+1:y+h+1,x]<t).any():f['west']={'uv':uv(x,y,x+1,y+h),'texture':'#t'}
        if (p[y+1:y+h+1,x+w+1]<t).any():f['east']={'uv':uv(x+w-1,y,x+w,y+h),'texture':'#t'}
        E.append({'from':[x-16,32-y-h,round(8-z,3)],'to':[x+w-16,32-y,round(8+z,3)],'faces':f})
    gun='caster' in n or 'mortar' in n or 'ballista' in n or any(q in n for q in('musket','shotgun','repeater','rifle','dragon','bomber','pistol','netgun'));k=1.
    # the 48 px model keeps its grip where a vanilla sword has it
    D={'thirdperson_righthand':{'rotation':[0,-90,55],'translation':[0,1.5,.9],'scale':[.55]*3},'thirdperson_lefthand':{'rotation':[0,90,-55],'translation':[0,1.5,.9],'scale':[.55]*3},'firstperson_righthand':{'rotation':[0,-70,52],'translation':[1.6,2.4,-2],'scale':[.38]*3},'firstperson_lefthand':{'rotation':[0,110,-52],'translation':[1.6,2.4,-2],'scale':[.38]*3}}
    if gun:
        for s_,r_ in(('righthand',[0,-90,-45]),('lefthand',[0,90,45])):D['thirdperson_'+s_]={'rotation':r_,'translation':[0,2.4,1.6],'scale':[.52]*3};D['firstperson_'+s_]={'rotation':[0,-92,-38] if s_[0]=='r' else [0,92,38],'translation':[1.2,2.6,.4],'scale':[.34]*3}
    J(A_+f'models/item/{n}_hand.json',{'texture_size':[48,48],'textures':{'t':f'{M}:item/{n}_hand','particle':f'{M}:item/{n}_hand'},'elements':E,'display':D})
    J(A_+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':f'{M}:item/{n}'}})
    J(A_+f'items/{n}.json',{'model':{'type':'minecraft:select','property':'minecraft:display_context','cases':[{'when':['gui','ground','fixed'],'model':{'type':'minecraft:model','model':f'{M}:item/{n}'}}],'fallback':{'type':'minecraft:model','model':f'{M}:item/{n}_hand'}}})
    return len(E)
def ramp16(p): # block texture -> 16x16 with six flat tones taken from its own range
    im=Image.open(p).convert('RGB').crop((0,0,32,32)).resize((16,16),Image.BOX);a=np.asarray(im).astype(float);l=a@[.3,.55,.15];lo,hi=np.percentile(l,3),np.percentile(l,97);q=np.clip(((l-lo)/(hi-lo+1e-6)*5.99).astype(int),0,5)
    return a,q
if __name__=='__main__':
    print({n:model(n) for n in WEAP})
    for n in list(WEAP)+FLAT:img(*(icon(n) if n in WEAP else flat(n))).save(A_+f'textures/item/{n}.png')
    os.chdir('.');import bars;[bars.bar(n) for n in bars.TIER]
