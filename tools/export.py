import os,zipfile
from lib import *
EN=dict(widow='chernaya_vdova',tarantula='pticeed',stalker='sledyashiy',jumper='skakun',weaver='tkach',albino='albinos',spiderling='pauchonok',nightmare='koshmar',colossus='koloss',broodmother='matka_boss',reaper='zhnec',bellymaw='bryuhopast',spine='hrebet',pustule='gnoynik',thousand='tysyacheglaz',twin='dvuglavaya_boss',hive='uley_boss',abyss='tkach_bezdny_boss',boneking='kostyanoy_car_boss')
from centi import *
os.makedirs('blender',exist_ok=True)
for n,f in EN.items():
    A,N=X(n);Image.fromarray(A).save(f'blender/{f}_color.png');M=N[...,:3].copy();M[...,0]=N[...,0];M[...,1]=255-N[...,1];Image.fromarray(M).save(f'blender/{f}_normal.png')
    open(f'blender/{f}.mtl','w').write(f'newmtl {f}\nKd 1 1 1\nNs 120\nmap_Kd {f}_color.png\nmap_d -imfchan m {f}_color.png\nmap_Bump -bm 1 {f}_normal.png\n');b=B(n);o=[f'mtllib {f}.mtl'];k=1;c={};k_=SCALE[n]
    PS=Centi().posed(flat(np.stack([.55*np.sin(np.linspace(0,7,60)*1.05),np.zeros(60),.9-np.linspace(0,7,60)*.93],1)),1.) if n=='spine' else pose(b,maw=.75 if n=='bellymaw' else 0,abdp=1.75 if n=='bellymaw' else 0)
    for g,Rm,t in PS:
        c[g.name]=c.get(g.name,0)+1;V=(g.V@Rm.T+t)*k_;NN=g.N@Rm.T;o+=[f'o {g.name}_{c[g.name]}' if g.name[:3]=='leg' else f'o {g.name}',f'usemtl {f}','s 1'];o+=['v %.5f %.5f %.5f'%tuple(v) for v in V]+['vt %.5f %.5f'%(u[0],1-u[1]) for u in g.U]+['vn %.4f %.4f %.4f'%tuple(v) for v in NN];o+=['f '+' '.join(f'{i+k}/{i+k}/{i+k}' for i in q) for q in g.Q];k+=len(V)
    open(f'blender/{f}.obj','w').write('\n'.join(o)+'\n')
    L=open(f'blender/{f}.obj').read().split('\n');nv=sum(l[:2]=='v ' for l in L);F=[[int(p.split('/')[0]) for p in l.split()[1:]] for l in L if l[:2]=='f '];assert max(map(max,F))==nv and min(map(min,F))==1 and len(F)==sum(len(g.Q) for g,_,_ in PS);print(f,nv,len(F))
open('blender/ПРОЧТИ.txt','w').write('Как открыть:\n1. Blender -> File -> Import -> Wavefront (.obj)\n2. Выбери файл, например matka_boss.obj, нажми Import\n3. Справа вверху включи режим Material Preview\n\nКарта *_normal.png: рельеф. Масштаб: 1 единица = 1 блок.\nЭто LOD0 (ближняя модель) в стойке покоя, без анимации.\nКаждый сегмент лапы - отдельный объект.\n')
with zipfile.ZipFile('Arachnophobia_models_Blender.zip','w',zipfile.ZIP_DEFLATED) as z:
    for f in sorted(os.listdir('blender')):z.write('blender/'+f,'Arachnophobia_models/'+f)
print(os.path.getsize('Arachnophobia_models_Blender.zip')/1e6)
