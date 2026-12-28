"""1.19: what is left of the bosses: a board, an icon for each cut out of its own bar, words."""
import re,works
from works import *
T=AB.T;T.clear()
def ids():
    J_='/home/claude/work/mod/src/main/java/dev/center/arachnophobia/';return sorted(f[:-4] for f in os.listdir(A+'textures/gui/bossbar') if f.endswith('.png'))
def go():
    L='minecraft:block/';box=lambda a,b,t:{'from':a,'to':b,'faces':{f:{'texture':t} for f in('north','south','east','west','up','down')}}
    J(A+'models/block/boss_trophy.json',{'parent':'minecraft:block/block','textures':{'w':L+'dark_oak_planks','s':L+'stripped_dark_oak_log','g':L+'gold_block','particle':L+'dark_oak_planks'},'elements':[box([3,1,14.6],[13,15,16],'#w'),box([1.6,3.4,14.8],[14.4,13.6,16],'#w'),box([4,2.2,14],[12,13.8,15],'#s'),*[box([x,y,14.2],[x+1.2,y+1.2,15],'#g') for x in(3,11.8) for y in(3.8,11)],box([5.4,.4,14.4],[10.6,2.4,15.4],'#g')]})
    J(A+'blockstates/boss_trophy.json',{'variants':{f'facing={d}':{'model':N('block/boss_trophy'),**({'y':r} if r else {})} for d,r in(('north',0),('east',90),('south',180),('west',270))}})
    C=[]
    for n in ids():
        s=np.asarray(Image.open(A+f'textures/gui/bossbar/{n}.png').convert('RGBA'))[:84];q=s[:,160-34:160+34];ys=np.where(q[...,3].any(1))[0];y0,y1=ys[0],ys[-1]+1;k=max(48,y1-y0);k=min(k,68);c=(y0+y1)//2;y=max(0,min(84-k,c-k//2));I=Image.fromarray(q[y:y+k,34-k//2:34-k//2+k])
        b=Image.new('RGBA',(48,48));b.alpha_composite(I.resize((48,48),Image.NEAREST) if k>48 else I);b.save(A+f'textures/item/trophy_{n}.png');J(A+f'models/item/trophy_{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/trophy_{n}')}});C.append({'when':n,'model':{'type':'minecraft:model','model':N(f'item/trophy_{n}')}})
    J(A+'items/boss_trophy.json',{'model':{'type':'minecraft:select','property':'minecraft:custom_model_data','index':0,'cases':C,'fallback':{'type':'minecraft:model','model':N('block/boss_trophy')}}})
    f=RS+'data/minecraft/tags/block/mineable/axe.json';o=json.load(open(f));o['values']=sorted(set(o['values'])|{N('boss_trophy')});J(f,o)
    nm(f'block.{M}.boss_trophy','Доска для трофея','Trophy Board');nm(f'block.{M}.boss_trophy.of','Трофей: %s','Trophy: %s')
    for k,r,e in(('.life','+половина сердца здоровья','+half a heart of health'),('.blow','+1,5%% урона','+1.5%% damage'),('.hide','+0,5 брони','+0.5 armour'),('.step','+0,5%% скорости','+0.5%% speed'),('','Повесь дома на стену. Действует рядом и ещё сутки после. Одинаковые не складываются','Hang it on a wall at home. Works nearby and for a day after. Two of a kind count once')):nm(f'tooltip.{M}.trophy{k}',r,e)
    return len(C)
if __name__=='__main__':n=go();home.T.clear();home.T.update(T);home.words();print('trophies',n)
