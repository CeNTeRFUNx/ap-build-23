"""1.13: a boat with a sail and a real ship, benches and furnaces as they stand in the world."""
import props as PP
from props import *
import beasts10,beasts11,beasts16
from beasts23 import ramp_
ramp_('cop_',52,.085,.24,.80)
def P_(n,*b,par=None,pv=(0,0,0),rot=(0,0,0)):return(n,par,pv,rot,[q for x in b for q in(x if isinstance(x,list) else [x])])
two=lambda f:[q for s in(-1,1) for q in f(s)]
def sbox(s,x_,y,z,w,h,d,*a,**k):return B(x_ if s>0 else -x_-w,y,z,w,h,d,*a,**k)
ramp_('gho_',168,.022,.08,.50);ramp_('ghr_',185,.030,.12,.52);ramp_('ghs_',160,.040,.26,.84)
# ---- the ship: the hull is laid in courses, wide in the middle, narrow at both ends; the water stands at 14
SEG=[(-92,10,6),(-82,12,13),(-70,14,19),(-56,20,24),(-36,34,28),(-2,34,28),(32,24,27),(56,20,24),(76,8,20)]
def hull():
    o=[]
    for i,(z,d,w) in enumerate(SEG):
        a=max(3,w-10);b=max(5,w-4);up=6 if i==0 else 4 if i==1 else 2 if i==2 else 0
        o+= [B(-a,0+up,z,2*a,7,d,'umber',2,'wood',x='bands'),B(-b,6+up,z,2*b,8,d,'umber',3,'wood',x='bands'),B(-w,13+up,z,2*w,11-up,d,'rust',3,'wood',x='bands')]
        o+=two(lambda s:[sbox(s,w-2,24,z,2.6,6,d,'rust',2,'wood'),sbox(s,w-2.6,30,z,4,1.6,d,'umber',5,'wood'),sbox(s,w-.6,19,z,1.4,2,d,'gold',3,'plate')])
    o+=[B(-7,24,-94,14,8,3,'rust',3,'wood'),B(-3,2,-95,6,30,5,'umber',4,'wood',x='rim'),B(-1.6,0,-86,3.2,3,170,'umber',1,'wood')]
    return o
def castle():
    o=[B(-24,24,46,48,18,38,'rust',4,'wood',x='bands'),B(-25,41,44,50,3,41,'umber',4,'wood',x='bands'),B(-22,8,84,44,34,3,'umber',3,'wood',x='bands'),B(-23,40,84,46,3,5,'gold',4,'plate')]
    o+=[B(x,29,86.4,7,8,1.4,'fire',5,'lava',x='glow') for x in(-18,-3.5,11)]+[B(x-1,28,86,9,1.4,2.4,'gold',4,'plate') for x in(-18,-3.5,11)]+[B(x-1,37,86,9,1.4,2.4,'gold',4,'plate') for x in(-18,-3.5,11)]
    o+=two(lambda s:[sbox(s,23.4,30,z,1.4,7,6,'fire',5,'lava',x='glow') for z in(54,66)]+[sbox(s,23,44,46,2,7,38,'rust',2,'wood',x='bands'),sbox(s,22.4,51,46,3.4,1.6,38,'umber',5,'wood')])
    o+=[B(-24,44,83,48,7,2,'rust',2,'wood',x='bands'),B(-25,51,82.6,50,1.6,3,'umber',5,'wood')]
    o+=[B(-5,24,44.6,10,15,1.6,'umber',2,'wood',x='rim'),B(2.6,31,43.8,1.4,2,1.2,'gold',6,'plate')]                                      # the door
    o+=[B(12,24+i*4,34+i*2.4,10,4,2.6,'umber',4,'wood') for i in range(5)]                                                                   # the stairs
    for x in(-20,18):o+=[B(x,52,83,2,8,2,'black',4,'plate'),B(x-1.4,59,81.6,4.8,6,4.8,'fire',5,'lava',x='glow'),B(x-2,65,81,6,1.6,6,'gold',4,'plate'),B(x-2,58,81,6,1.4,6,'gold',4,'plate')]
    return o
def deck():
    o=two(lambda s:[q for z in(-26,-4,18) for q in(sbox(s,17,24,z-3,8,3,7,'umber',3,'wood'),sbox(s,16,27,z-2,22,4.4,4.4,'black',4,'plate',x='bands'),sbox(s,36,26.6,z-2.5,2.4,5.4,5.4,'black',5,'plate',x='rim'),sbox(s,26,24.6,z-4,2.4,8,8.4,'umber',2,'wood',x='rim'))])
    o+=[B(-9,24,-24,18,2.4,16,'umber',3,'wood',x='bands'),*[B(x,26,-23,1.4,1,14,'black',4,'plate') for x in(-6,-.7,4.6)]]                    # the hatch
    o+=[B(-24,24,34,8,9,8,'oldbone',2,'wood',x='bands'),B(-15,24,37,6,7,6,'umber',4,'wood',x='rim'),B(-22,33,35,5,4,5,'umber',4,'wood',x='rim'),B(9,24,-60,7,8,7,'oldbone',2,'wood',x='bands'),B(-16,24,-62,7,3,7,'linen',3,'cloth',x='bands')]
    o+=[B(-12,24,-80,24,2,4,'umber',4,'wood'),B(-1,24,-84,2,9,2,'umber',5,'wood')]
    o+=two(lambda s:[sbox(s,20,10,-72,2,14,2,'black',4,'plate'),sbox(s,19.6,6,-76,2.4,3,10,'black',5,'plate')])                                 # the anchors
    return o
SPI=['..#......#..','.#..#..#..#.','#..#.##.#..#','#.#.####.#.#','.#.######.#.','..########..','.#.######.#.','#.#.####.#.#','#..#.##.#..#','.#..#..#..#.','..#......#..']
def sail(w,h,mark=False):
    q=[E(x+int(w/2)-12+dx,2*y+int(h/2)-11+dy,'crimson',4) for y,r in enumerate(SPI) for x0,c in enumerate(r) if c=='#' for x in(2*x0,) for dx in(0,1) for dy in(0,1)] if mark else []
    return [B(-w/2,-h,-1.2,w,h,1.4,'linen',6,'cloth',x='bands',front=q),B(-w/2+4,-h+3,-3.4,w-8,h-7,2.4,'linen',6,'cloth',front=[(x-4,y-4,c) for x,y,c in q]),B(-w/2-3,-1.4,-1,w+6,2.8,2.8,'umber',4,'wood',x='bands'),B(-w/2-1,-h-1,-.6,w+2,2,2,'umber',4,'wood')]
def mast(z,h,p):
    o=[B(-2.6,24,z-2.6,5.2,h*.55,5.2,'umber',4,'wood',x='bands'),B(-1.9,24+h*.55,z-1.9,3.8,h*.45,3.8,'umber',5,'wood',x='bands'),B(-7,24+h*.62,z-6,14,3,12,'umber',3,'wood',x='rim'),B(-7.4,27+h*.62,z-6.4,14.8,4,1.2,'umber',4,'wood'),B(-7.4,27+h*.62,z+5.2,14.8,4,1.2,'umber',4,'wood')]
    return o
def ship():
    par=[P_('hull',hull(),castle(),deck()),P_('masts',mast(4,146,0),mast(-52,118,1)),
     P_('sail0',sail(66,44,True),pv=(0,122,0)),P_('sail1',sail(48,30),pv=(0,160,1)),P_('sail2',sail(52,40),pv=(0,104,-56)),P_('sail3',sail(36,24),pv=(0,134,-55)),
     P_('spar',B(-1.6,-1.6,-44,3.2,3.2,50,'umber',4,'wood',x='bands'),pv=(0,31,-90),rot=(-20,0,0)),P_('jib',B(-.5,0,0,1,26,20,'linen',5,'cloth',x='bands'),B(-.5,0,-14,1,14,14,'linen',5,'cloth'),pv=(0,40,-96),rot=(0,0,0)),
     P_('flag',B(-.4,-8,0,.8,8,16,'crimson',4,'cloth',x='fringe'),pv=(0,172,6)),P_('wheel',B(-4.6,-.6,-.5,9.2,1.2,1,'gold',4,'plate'),B(-.6,-4.6,-.5,1.2,9.2,1,'gold',4,'plate'),B(-3.2,-3.2,-.8,6.4,6.4,1.2,'umber',5,'wood',x='rim'),pv=(0,51,49)),P_('post',B(-1.4,44,49.4,2.8,7,2.8,'umber',3,'wood'))]
    # shrouds: ladders of rope from the rail to the tops
    for s in(-1,1):
        for i,(z,h) in enumerate(((4,86),(-52,68))):par.append(P_(f'rope{i}{"L" if s>0 else "R"}',B(-.4,0,-7,.8,h,14,'umber',5,'cloth',x='web'),pv=(s*(27-i*5),30,z),rot=(0,0,-s*(17-i))))
    plate=[]
    for i,(z,d,w) in enumerate(SEG[2:],2):plate+=two(lambda s:[sbox(s,w-.9,8 if i>2 else 10,z+.4,1.8,8,d-.8,'cop_',4 if i%2 else 3,'plate',x='rim'),sbox(s,w-.2,17.4,z,1.6,1.4,d,'cop_',6,'plate')])
    plate+=[B(-3.8,0,-96,7.6,20,6,'cop_',4,'plate',x='rim'),B(-1.6,7,-104,3.2,4,9,'cop_',5,'plate')]                                          # copper along the water, a ram at the bow
    mob('titan_ship',(1,1),'Ship','Ship',par+[P_('plating',plate)],tw=512)
    # the same ship, long drowned
    TO=dict(umber='gho_',rust='ghr_',linen='ghs_',gold='mol_',fire='gfl_',crimson='gfl_',oldbone='brn_',black='nav_');dead=lambda b:dict(b,r=TO.get(b['r'],b['r']),p='slime' if b['p']=='lava' else b['p'],**({'front':[(x,y,(TO.get(c[0],c[0]),c[1])) for x,y,c in b['front']]} if 'front' in b else {}))
    def rags(w,h,mark):
        q=[dead(b) for b in sail(w,h,mark)][2:];n=max(5,int(w//9))
        for i in range(n):l=h*(.56+.44*abs(np.sin(i*2.3+w)));q+=[B(-w/2+i*w/n,-l,-1.2-(i%2)*.7,w/n+.2,l,1.3,'ghs_',5-i%2,'cloth',x='fringe bands')]
        return q
    SL=[P_('sail0',rags(66,44,1),pv=(0,122,0)),P_('sail1',rags(48,30,0),pv=(0,160,1)),P_('sail2',rags(52,40,0),pv=(0,104,-56)),P_('sail3',rags(36,24,0),pv=(0,134,-55))]
    fl=P_('flag',B(-.4,-8,0,.8,8,16,'gfl_',4,'cloth',x='fringe'),pv=(0,172,6))
    body=[(p[0],p[1],p[2],p[3],[dead(b) for b in p[4]]) for p in par if not p[0].startswith(('sail','flag'))]
    grow=[q for i,(z,d,w) in enumerate(SEG[1:-1]) for s in(-1,1) for q in(sbox(s,w+.2,12+i%3*3,z+3+i*2%9,1.6,2.4,2.6,'brn_',5,'rock',x='rim'),sbox(s,w+.1,8,z+9,1,13-i%4*2,3,'kel_',4,'leaf',x='fringe'),sbox(s,w-1,24.6-i%2*7,z+5,1.6,7,2,'kel_',5,'leaf',x='fringe'))]
    mob('titan_ghostship',(1,1),'Ghost','Ghost',body+[P_('grow',grow)]+SL+[fl],tw=512);mob('titan_ghostsails',(1,1),'Sails','Sails',SL+[fl],tw=512)
def boat():
    seg=[(-28,6,4),(-22,8,8),(-14,26,11),(12,10,10),(22,4,8)];o=[]
    for z,d,w in seg:
        o+=[B(-w+2,0,z,2*w-4,4,d,'umber',2,'wood',x='bands'),B(-w,3,z,2*w,4,d,'rust',3,'wood',x='bands')]+two(lambda s:[sbox(s,w-1.6,7,z,2,4,d,'rust',4,'wood'),sbox(s,w-2.2,11,z,3.2,1.4,d,'umber',5,'wood')])
    o+=[B(-4,7,-29,8,5,2,'rust',3,'wood'),B(-8,7,24,16,5,2,'rust',4,'wood'),B(-9.6,8,3,19.2,1.6,5,'umber',4,'wood'),B(-9.6,8,-8,19.2,1.6,4,'umber',4,'wood'),B(-1.4,7,-12,2.8,66,2.8,'umber',4,'wood',x='bands'),B(-1.2,-1,26,2.4,12,3,'umber',3,'wood'),B(-6,7,14,6,5,5,'oldbone',2,'wood',x='bands'),B(3,7,15,4,2,4,'linen',3,'cloth'),B(-1.6,73,-12.2,3.2,2,3.2,'gold',5,'plate')]
    mob('titan_sailboat',(1,1),'Boat','Boat',[P_('hull',o),P_('sail0',*[B(-.7,i*6,1,1.4,6,30-i*4.2,'linen' if i%3 else 'crimson',5,'cloth',x='bands') for i in range(6)],B(-1,-1.6,0,2,2,33,'umber',4,'wood'),pv=(0,33,-9.4)),P_('jib',*[B(-.5,i*9,0,1,9,14-i*3.4,'linen',5,'cloth') for i in range(4)],pv=(0,15,-25)),P_('flag',B(-.4,-5,0,.8,5,9,'crimson',4,'cloth',x='fringe'),pv=(0,73,-9))],tw=256)
def ball():mob('titan_ball',(1,1),'Ball','Ball',[P_('a',B(-3,0,-3,6,6,6,'black',4,'plate'),B(-2,-1,-2,4,8,4,'black',4,'plate'),B(-4,1,-2,8,4,4,'black',4,'plate'),B(-2,1,-4,4,4,8,'black',4,'plate'))],tw=64)
# ---- things that stand
def stand():
    PR.clear()
    vise=lambda x,z:[B(x,14,z,4,3,3,'iron',4,'plate',x='rim'),B(x+1.4,15,z-2,1.2,1.2,6,'iron',5,'plate')]
    prop('great_bench','Мастерская','Workshop Bench',[V('a',P0,P0,B(-8,11,-8,16,3,16,'rust',4,'wood',x='bands'),*[B(x,0,z,3,11,3,'umber',3,'wood') for x in(-7.4,4.4) for z in(-7.4,4.4)],B(-7,3,-7,14,1.6,14,'umber',4,'wood',x='bands'),B(-6,4.6,-5,5,5,6,'oldbone',2,'wood',x='bands'),B(1,4.6,-4,5,3,5,'iron',4,'plate',x='rim'),B(-8.3,11.6,-8.3,16.6,1,.6,'gold',4,'plate'),B(-8.3,11.6,7.7,16.6,1,.6,'gold',4,'plate'),*vise(-7,-6),B(1,14,-5,5,.6,6,'linen',5,'cloth'),B(2,14.6,-3.6,3,.3,.6,'crimson',4,'cloth'),B(-7,14,5,14,6,2.4,'umber',3,'wood',x='rim'),B(-5.6,15,4.2,1.2,4.4,1,'iron',5,'plate'),B(-2.6,15.4,4.2,1.2,4,1,'iron',5,'plate'),B(1,15,4,2.6,2,1.2,'iron',4,'plate'),B(1.8,16.6,4.2,1,3,1,'umber',5,'wood'),*candle(5.4,14,-6,2))],tw=128)
    prop('grand_bench','Верстак корабельщика',"Shipwright's Bench",[V('a',P0,P0,B(-8,12,-8,16,3,16,'umber',4,'wood',x='bands'),B(-8.4,12.6,-8.4,16.8,1.4,16.8,'gold',3,'plate',x='rim'),*[B(x,0,z,4,12,4,'black',3,'plate',x='rim') for x in(-7.8,3.8) for z in(-7.8,3.8)],B(-5,0,-5,10,12,10,'rust',2,'wood',x='bands'),B(-3,4,-7,6,6,2.4,'fire',5,'lava',x='glow'),B(-4,3,-7.4,8,1,3,'black',4,'plate'),B(-4,10,-7.4,8,1,3,'black',4,'plate'),*[B(x,3,-7.6,1,8,1,'black',5,'plate') for x in(-3.6,-.5,2.6)],B(-7,15,-3,5,4,4,'black',4,'plate',x='rim'),B(-8,17.4,-3.4,7.4,2,4.8,'black',5,'plate'),B(1,15,-6,6,.5,8,'linen',5,'cloth'),B(2,15.5,-5,4,.3,.6,'crimson',4,'cloth'),B(2,15.5,-3,3,.3,.6,'blu' if 'blu' in __import__('beasts4').RP else 'teal',4,'cloth'),B(-7.6,15,4,2,12,3,'umber',3,'wood'),B(5.6,15,4,2,12,3,'umber',3,'wood'),B(-8,25,3.6,16,2,3.8,'umber',4,'wood',x='bands'),B(-.4,20,5,.8,5,.8,'iron',5,'plate',x='bands'),B(-1.6,17.4,4.6,3.2,3,1.4,'iron',5,'plate'),B(3,18,4.4,1.4,7,1,'iron',5,'plate'),B(-4.6,17.6,4.4,1.4,7.4,1,'iron',5,'plate'))],tw=128)
    def kiln(n,ru,en,r,t,trim,hot):
        for s,on in(('',0),('_lit',1)):
            fr=lambda x,y,w,h:B(x,y,-8.2,w,h,1.6,'fire' if on else 'void',5 if on else 1,'lava' if on else 'void',x='glow' if on else '')
            big=hot;prop(n+s,ru,en,[V('a',P0,P0,B(-8,0,-7,16,12,15,r,t,'rock',x='rim'),B(-8,0,-8,3,12,2,r,t+1,'rock'),B(5,0,-8,3,12,2,r,t+1,'rock'),B(-5,7,-8,10,2.4,2,trim,4,'plate',x='rim'),B(-5,0,-8,10,1.4,2,trim,3,'plate'),fr(-5,1.4,10,5.6),*[B(x,1.4,-8.8,1,6,1,'black',4,'plate') for x in(-3.6,-.5,2.6)],fr(-3.6,9.4,7.2,2),B(-7,12,-6,14,2,13,trim,4,'plate',x='rim'),B(-5,14,-4,10,2 if not big else 3,9,r,t,'rock'),*([B(x,12,z,2.6,7,2.6,trim,5,'plate') for x in(-7.6,5) for z in(-6.6,5)]+[B(x+.3,18.6,z+.3,2,2.4,2,'fire' if on else 'black',5 if on else 3,'lava' if on else 'plate',x='glow' if on else '') for x in(-7.6,5) for z in(-6.6,5)] if big else [B(-2.4,16,-1,4.8,4,4.8,r,t+1,'rock',x='rim'),B(-1.4,20,0,2.8,.6,2.8,'fire' if on else 'void',5 if on else 1,'lava' if on else 'void',x='glow' if on else '')]))],tw=128)
    kiln('brisk_furnace','Быстрая печь','Brisk Furnace','basalt',4,'iron',0);kiln('infernal_furnace','Адская печь','Infernal Furnace','ash',2,'gold',1)
ship();boat();ball();stand()
if __name__=='__main__':
    S=Image.new('RGB',(1500,900),(40,52,66))
    for n,k,x,y,c in(('titan_ghostship',900,0,0,-52),('titan_ghostship',560,920,0,150),('titan_ship',420,980,500,-52)):q=preview(n,k,yaw=c);S.paste(q,(x,y),q)
    S.save('/tmp/m.jpg',quality=90)
