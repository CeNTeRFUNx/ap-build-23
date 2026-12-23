import sys
from lib import *;from centi import *;import custom as CU
def studio(n,W=640,H=460,az=38,el=15,zoom=1.,fc=False,**k):
    az,el=dict(hive=(128,30),reaper=(28,12),boneking=(30,14),bellymaw=(24,16),thousand=(44,26),twin=(16,16),pustule=(118,24)).get(n,(az,el)) if not fc else (az,el);b=B(n);p=b['p'];ext=max(p['reach']);h=p['h'];a,e=np.radians(az),np.radians(el);dz=dict(bellymaw=dict(maw=.75,abdp=1.75),hive=dict(abdp=-.12)).get(n,{})
    cy_=h*.75+(.45 if n=='bellymaw' else 0);D_=(ext*2.6+.35)/zoom
    if n=='abyss':D_*=1.25;cy_=h*.62
    ch=p.get('chain');
    if ch:
        import centi,real as RE;f=RE.seg(ch,n);S13=[f(k) for k in range(13)];old=centi.parts;centi.parts=lambda lod=0:(b,S13);feet=p['feet']
    if n=='spine' or ch:D_=(8.2 if h<.5 else 9)/zoom;cy_=.4;ext=2.4
    look=np.array([0,cy_,0. if n!='spine' and not ch else -1.6]);eye=look+D_*np.array([np.sin(a)*np.cos(e),np.sin(e),np.cos(a)*np.cos(e)])
    v=Sc(W,H,eye,look,34)
    if ch:
        u=np.linspace(0,7,60);L_=Centi().posed(flat(np.stack([.75*np.sin(u*1.25),0*u,.9-u*.80],1)),1.);cut=[];k_=0
        for it in L_:
            if it[0].name[:3]=='seg':k_=int(it[0].name[3:])
            if it[0].name[:3]=='leg' and k_>=feet:continue
            cut.append(it)
        off=.42-h;cut=[(g,R_,P_-np.array([0,off,0]) if g.name[:3]!='leg' else P_) for g,R_,P_ in cut] if h<.35 and feet==0 else cut;v.spider(b,cut,X(n),glow=.3);centi.parts=old
    elif n=='spine':u=np.linspace(0,7,60);v.spider(b,Centi().posed(flat(np.stack([.55*np.sin(u*1.05),0*u,.9-u*.93],1)),1.),X(n),glow=.3)
    else:v.spider(b,pose(b,**(dict(step=.5,chel=.45,palp=.4)|dz|k)),X(n),glow=5. if n=='thousand' else .15)
    if n=='bellymaw':tongues(v,b,0,1.,1.75)
    s=ext;return v.render([dict(pos=(-2.2*s,3.4*s,2.4*s),at=(0,.2,0),col=(1,.93,.82),pow=8.5,rad=2.2*s,sfov=60),dict(pos=(2.6*s,1.6*s,-2.6*s),at=(0,.2,0),col=(.45,.62,1),pow=5.,rad=2*s,sh=False),dict(pos=(2.5*s,.5*s,2.6*s),at=(0,0,0),col=(1,.35,.2),pow=.9,rad=2*s,sh=False)],amb=(.34,.35,.40),fogc=(.012,.013,.017),fog=.10/s,expo=1.15,aor=.12,steps=0,vig=.5,grain=1.5)
def tongues(v,b,t,k,abdp,pos=(0,0,0),yaw=0,scale=1.,h=None,pitch=0,sway=0,n=6):
    """flesh whips from the belly mouth"""
    p=b['p'];h=p['h'] if h is None else h;Y=ry(yaw);q=Part('t')
    for i in range(n):
        a=i*2*np.pi/n+.4;l=(1.25+.45*np.sin(i*2.3))*k;w=lambda s:.26*s*np.array([np.sin(t*5.1+i*1.7+s*3),np.cos(t*4.3+i*2.1+s*2.5),0]);pts=[]
        for s in np.linspace(0,1,8):
            c=np.array([np.sin(a)*(.06+.36*s),np.cos(a)*(.06+.36*s)+p['abdy'],-.25-l*s])+w(s);pts.append(rx(pitch)@(ry(sway)@rx(abdp)@c)+[0,h,0])
        surf(q,tube(pts,[.062,.055,.048,.040,.030,.020,.004],wob=.06),26,8,'flesh')
    q.done();x=X(b['name']);v.raw(q.V@Y.T*scale+np.array(pos,float),q.N@Y.T,q.U,q.C,q.Q,x[0],x[1],1.)
if __name__=='__main__':
    L=list(CU.SCL)+['nightmare','broodmother','stalker'];S_=Image.new('RGB',(1920,460*4))
    for i,n in enumerate(L):S_.paste(studio(n),(i%3*640,i//3*460))
    S_.save('t3.png')
