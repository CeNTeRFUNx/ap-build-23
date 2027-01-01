"""2.3.0: chests can be dyed. What a chest is mostly made of gets a pale twin that takes the colour; iron, gold and locks keep their own."""
import json,glob,os,numpy as np
from PIL import Image
A='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/';M='arachnophobia_nightmare';P=A+'models/block/prop_';T=A+'textures/block/prop/'
def twin(im,key=None):
    a=np.asarray(im.convert('RGBA')).astype(float);c=a[...,:3];o=a[...,3]>40;s=c.sum(-1)+1e-3;q=np.stack([c[...,0]/s,c[...,1]/s],-1);lum=c@[.3,.59,.11]
    if key is None: # the chroma most of it has
        g=np.round(q[o&(lum>14)]/.03).astype(int);v,n=np.unique(g,axis=0,return_counts=True);key=v[n.argmax()]*.03
    d=np.hypot(*(q-key).transpose(2,0,1));m=o&((d<.062)|(lum<=14)&False);med=np.median(lum[m]);g=np.clip(.80*(lum/max(med,1))**.62,.18,1.15);g=np.clip(g,0,1);R=np.zeros(a.shape,np.uint8);R[m]=np.dstack([g*255]*3+[np.full(g.shape,255.)])[m].astype(np.uint8);return Image.fromarray(R),key,m.sum()/o.sum()
def main():
    N=[os.path.basename(f)[:-5] for f in sorted(glob.glob(A+'blockstates/*_chest.json')) if os.path.exists(T+os.path.basename(f)[:-5]+'.png')]
    for n in N:
        t,key,s=twin(Image.open(T+n+'.png'));t.save(T+n+'_dye.png')
        if os.path.exists(T+n+'_open.png'):u,_,_=twin(Image.open(T+n+'_open.png'),key);u.save(T+n+'_open_dye.png')
        for f in glob.glob(P+n+'.json')+glob.glob(P+n+'_*.json'):
            if f.endswith('_dyed.json'):continue
            d=json.load(open(f));r={k:v for k,v in d['textures'].items()};main=r['t'];r['d']=main+'_dye';E=d['elements']+[{**e,'faces':{k:{**v,'texture':'#d','tintindex':0} for k,v in e['faces'].items()}} for e in d['elements']];json.dump({**d,'textures':r,'elements':E},open(f[:-5]+'_dyed.json','w'),separators=(',',':'))
        b=json.load(open(A+f'blockstates/{n}.json'));V={}
        for k,v in b['variants'].items():
            k=','.join(x for x in k.split(',') if not x.startswith('dyed='));
            if (k+',dyed=false') in V:continue
            base=dict(v);base['model']=base['model'].removesuffix('_dyed');V[k+',dyed=false']=base;V[k+',dyed=true']={**base,'model':base['model']+'_dyed'}
        json.dump({'variants':V},open(A+f'blockstates/{n}.json','w'),separators=(',',':'));mo=f'{M}:block/prop_{n}'
        json.dump({'model':{'type':'minecraft:condition','property':'minecraft:has_component','component':'minecraft:dyed_color','on_true':{'type':'minecraft:model','model':mo+'_dyed','tints':[{'type':'minecraft:dye','default':-1}]},'on_false':{'type':'minecraft:model','model':mo}}},open(A+f'items/{n}.json','w'),separators=(',',':'));print(n,round(s,2),end='; ')
    f=A.replace(f'assets/{M}','data/minecraft')+'tags/item/dyeable.json';os.makedirs(os.path.dirname(f),exist_ok=True);old=json.load(open(f))['values'] if os.path.exists(f) else [];json.dump({'replace':False,'values':sorted(set(old)|{f'{M}:{n}' for n in N})},open(f,'w'))
main()
