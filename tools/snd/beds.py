"""Long things: the air of every biome and the music. Stereo, seamless loops."""
import sys
from aud import *
from voices import C,X,P,M,patter,tick,boom,noise,REG,RG,OUT,HINGE,HINGE2,BULLS,BABY,LAUGH,KR,EVIL,SIREN
def wrap(L,n): # add (mono, start s, gain, pan) into a circular stereo buffer
    o=np.zeros((n,2))
    for x,s,g,p in L:
        i=(np.arange(len(x))+int(s*SR))%n;l,r=np.sqrt((1-p)/2),np.sqrt((1+p)/2);np.add.at(o[:,0],i,x*g*l*1.4);np.add.at(o[:,1],i,x*g*r*1.4)
    return o
def cloud(x,n,seed,gr=1.4,ov=5,p=0.,det=.03): # endless texture out of a short recording
    r=np.random.default_rng(seed);o=np.zeros((n,2));g=int(gr*SR);k=int(n/g*ov);w=np.hanning(g)
    for c in(0,1):
        for j in range(k):
            sp=2**((p+r.normal()*det*12)/12);m=int(g*sp)+2;a=r.integers(0,max(1,len(x)-m));q=np.interp(np.arange(g)*sp,np.arange(m),np.resize(x[a:a+m],m));i=(np.arange(g)+int(j*n/k+r.integers(g)))%n;np.add.at(o[:,c],i,q*w)
    return o/np.sqrt(ov)
def cverb(o,kind,wet,seed=1): # reverb that wraps around too
    n=len(o);out=o.copy()
    for c in(0,1):h=ir(kind,seed+c);h=np.pad(h,(0,max(0,n-len(h))))[:n];y=np.fft.irfft(np.fft.rfft(o[:,c])*np.fft.rfft(h),n);out[:,c]+=wet*y*rms(o)/(rms(y)+1e-9)
    return out
def feq(o,f):return np.column_stack([f(np.r_[o[:,c][-SR:],o[:,c],o[:,c][:SR]])[SR:-SR] for c in(0,1)])
def lfo(n,per,lo,hi,ph=0):t=np.arange(n)/n;return (lo+(hi-lo)*(.5+.5*np.sin(2*np.pi*(per*t+ph))))[:,None]
def out(o,name,loud=.07,q=3):
    o=feq(o,lambda x:hp(x,28));k=np.sqrt((o**2).mean());o=np.tanh(o*loud/k*1.0/1.)
    m=np.abs(o).max();o=o*min(1,.96/m);save(o,OUT+name+'.ogg',q,True);print(name,len(o)/SR,'s rms %.3f peak %.2f'%(np.sqrt((o**2).mean()),np.abs(o).max()),flush=True)
WIND=lambda:clean(load('5-117773-A'),.3);WIND2=lambda:clean(load('3-117504-A'),.5)
def ev(r,n,names,k,g,lo=.0): # rare events, far away
    d=n/SR;L=[]
    for j in range(k):nm_=names[r.integers(len(names))];f,i=REG[nm_];L.append((nrm(f(i)),(j+r.uniform(.1,.8))*d/k,g*r.uniform(.5,1),r.uniform(-.9,.9)))
    return wrap(L,n)
nrm=lambda x:x/(np.abs(x).max()+1e-9)
def bed(name):
    r=np.random.default_rng(abs(hash(name))%99991 if 0 else sum(map(ord,name)));n=int(44*SR);w=cloud(WIND(),n,1,2.2,5,-5);w=feq(w,lambda x:lp(x,700));w/=np.sqrt((w**2).mean());low=cloud(P(X(*('1-51805-G',0.,2.4)),-24,1.),n,2,2.6,5,-3);low=feq(low,lambda x:lp(x,260));low/=np.sqrt((low**2).mean())
    if name=='amb_forest':
        c=cloud(clean(load('4-202749-A'),.6),n,3,1.8,4,-3);c/=np.sqrt((c**2).mean());o=w*lfo(n,3,.35,1.)+.16*c*lfo(n,2,.2,1.,.3)+.3*low*lfo(n,1,.3,1);o=o+cverb(ev(r,n,['h_creak1','h_creak4','h_creak3','spinebill_idle2','small_idle2','h_scratch1'],9,2.4),'huge',.8)*.7
    elif name=='amb_silk':o=.45*low+.35*w*lfo(n,2,.2,1);o=o+cverb(ev(r,n,['h_drip1','h_drip2','h_drip3'],14,1.6),'cave',1.)+cverb(ev(r,n,['small_idle1','small_idle3','h_run2','thread1','step_small2','h_scratch2'],8,1.5),'cave',1.4)
    elif name=='amb_ember':
        f=cloud(clean(load('5-186924-A'),.2),n,4,1.6,5,-4);f/=np.sqrt((f**2).mean());o=.8*f*lfo(n,3,.4,1)+.9*feq(cloud(load('4-156993-A'),n,5,2.4,4,-16),lambda x:lp(x,220))/.12*.1+.5*low;o=o+cverb(ev(r,n,['large_idle3','h_moan1','slam2','emberling_idle1','h_creak2'],6,1.8),'huge',1.)
    elif name=='amb_crystal':
        g=0;t=np.arange(n)/SR
        for j,f in enumerate((220,277.2,329.6,440,554.4,659.3,987.8)):q=np.round(f*44)/44;g=g+np.column_stack([np.sin(2*np.pi*q*t+a)*(.5+.5*np.sin(2*np.pi*(j%3+1)/44*t+j*1.3+a))**2 for a in(0,.6)])/(1+j*.55)
        o=.5*g/np.sqrt((g**2).mean())*.55+.35*low+.25*w;o=o+cverb(ev(r,n,['drifter_idle1','drifter_idle2','h_drip2','pw_moon','crystalback_idle1','h_whisper3'],10,1.3),'huge',1.6)
    elif name=='amb_bone':w2=cloud(WIND2(),n,6,2.4,5,-7);w2/=np.sqrt((w2**2).mean());o=.8*w2*lfo(n,3,.3,1)+.5*w*lfo(n,2,.4,1,.4)+.3*low;o=o+cverb(ev(r,n,['h_moan2','h_moan1','h_knock1','bonehound_idle1','long_idle1','h_creak3','h_scream1'],8,1.7),'huge',1.4)
    elif name=='amb_mire':
        f=cloud(clean(load('5-187201-A'),.5),n,7,1.7,4,-4);f/=np.sqrt((f**2).mean());y=cloud(P(X('5-195518-A',.2,4.),-3,1.),n,8,1.5,3,-2);y/=np.sqrt((y**2).mean());o=.30*f*lfo(n,2,.2,1)+.10*y*lfo(n,5,.0,1)+.45*w+.4*low;o=o+cverb(ev(r,n,['mirelurk_idle1','mirelurk_idle2','h_drip3','splat3','h_moan3','glowsnail_idle1','mirequeen_idle1'],12,1.4),'cave',1.1)
    elif name=='amb_hollow':o=.7*low*lfo(n,2,.4,1)+.35*w*lfo(n,3,.2,1);o=o+cverb(ev(r,n,['h_whisper1','h_whisper2','h_cry2','h_laugh2','h_run1','h_run3','h_creak1','haunt_idle2','thread2'],10,1.7),'huge',1.6)
    elif name=='amb_lair':o=.75*low*lfo(n,2,.5,1)+.2*w;o=o+cverb(ev(r,n,['h_knock1','h_knock3','h_scratch1','h_scratch3','h_creak2','h_drip1','h_drip2','h_whisper4','large_idle1','h_run1','h_cry3'],13,1.6),'hall',1.8)
    out(o,name,.075)
# ------------------------------------------------ music
def saw(f,d,det=(0,.07,-.07,.12,-.11),seed=0):
    t=t_(d);r=np.random.default_rng(seed);o=0
    for c in det:ph=(f*2**(c/12)*t+r.uniform())%1;o=o+2*ph-1
    return o/len(det)
hz=lambda m:440*2**((m-69)/12)
from scipy.signal import lfilter
def lpv(x,fc): # one pole twice, moving cutoff
    k=256;y=np.zeros_like(x);z=[np.zeros(1),np.zeros(1)]
    for i in range(0,len(x),k):
        a=np.exp(-2*np.pi*min(fc[min(i,len(fc)-1)],18000)/SR);s=x[i:i+k]
        for j in(0,1):s,z[j]=lfilter([1-a],[1,-a],s,zi=z[j]*1.)
        y[i:i+k]=s
    return y
_m={}
def memo(f):
    def g(*a):
        k=(f.__name__,)+a
        if k not in _m:_m[k]=f(*a)
        return _m[k]
    return g
@memo
def spic(m,d,v): # short bow
    dd=max(.12,min(d*.9,.26));x=saw(hz(m),dd+.12,seed=m);t=t_(dd+.12);x=lpv(x[:len(t)],(700+4200*v)*np.exp(-t*9)+260);nz=bp(np.random.default_rng(m).normal(size=len(t)),900,5000)*np.exp(-t*60)*.25;return (x+nz)*np.minimum(1,t*220)*np.exp(-t*(7 if d>.2 else 11))
@memo
def bow(m,d,v): # held strings
    x=saw(hz(m),d+.5,(0,.06,-.07,.13,-.12,.02),m+7);t=t_(d+.5)[:len(x)];vib=1;x=lpv(x,(500+1900*v)*(.6+.4*np.minimum(1,t/(.4*d+.01))));return x*np.minimum(1,t/.18)*np.clip((d+.5-t)/.5,0,1)
@memo
def brass(m,d,v):
    x=saw(hz(m),d+.35,(0,.05,-.06),m+3);t=t_(d+.35)[:len(x)];x=lpv(np.tanh(2.2*x),(240+3300*v*np.minimum(1,t/.07)*np.exp(-t*1.1/max(d,.3)*.8)));return np.tanh(1.8*x)*np.minimum(1,t/.02)*np.clip((d+.35-t)/.35,0,1)
@memo
def choir(m,d,v): # vowels through formants
    x=saw(hz(m),d+.8,(0,.09,-.1,.17,-.16,.04,-.03),m+11);t=t_(d+.8)[:len(x)];x=x*(1+.12*np.sin(2*np.pi*5.1*t));o=0
    for f,b,g in((620,110,1.),(1080,130,.6),(2500,260,.22),(3300,300,.12)):o=o+bp(x,f-b,f+b,1)*g
    o=o+.05*bp(np.random.default_rng(m).normal(size=len(x)),2000,7000);return o*2.4*np.minimum(1,t/.35)*np.clip((d+.8-t)/.8,0,1)
@memo
def box(m,d,v): # a music box with a bent tooth
    t=t_(2.2);f=hz(m)*(1+.0015*np.sin(m*7.));return (np.sin(2*np.pi*f*t)*np.exp(-t*2.6)+.35*np.sin(2*np.pi*f*2.76*t)*np.exp(-t*6)+.18*np.sin(2*np.pi*f*5.4*t)*np.exp(-t*12)+.3*bp(np.random.default_rng(m).normal(size=len(t)),2500,9000)*np.exp(-t*90))*np.minimum(1,t*900)
@memo
def drum(k,v):
    r=np.random.default_rng(k+70)
    if k==0:return (boom(1.3,50,4.2)*1.+.35*lp(r.normal(size=int(1.3*SR)),900)*np.exp(-t_(1.3)*26)+.0)*1. # big skin
    if k==1:return boom(.6,92,8.5)+.35*bp(r.normal(size=int(.6*SR)),200,2400)*np.exp(-t_(.6)*34)
    if k==2:return nrm(P(C('5-251426-B',2),2,1.))*.9 # rim
    if k==3:x=nrm(verb(P(C('2-173618-A',0),-8,.25),'hall',.3,.6));return x*.8 # glass on an anvil
    if k==4:return bp(r.normal(size=int(.09*SR)),5000,14000)*np.exp(-t_(.09)*70)*.6
    if k==5:x=bp(r.normal(size=int(1.8*SR)),300,9000);t=t_(1.8);return x*(t/1.8)**3*.6 # riser
    return np.zeros(10)
def seq(n,L): # (instrument sound, start s, gain, pan)
    return wrap([(x,s,g,p) for x,s,g,p in L],n)
LULL=[(74,2),(69,1),(70,2),(69,1),(67,2),(65,1),(64,3),(74,2),(69,1),(70,2),(72,1),(69,3),(69,3)],[(65,2),(67,1),(69,2),(70,1),(69,2),(67,1),(65,3),(64,2),(65,1),(67,2),(64,1),(62,3),(62,3)]
def menu():
    b=.62;bars=28;n=int(bars*3*b*SR);L=[];t=0
    for rep in range(2):
        for ph in LULL:
            for m,d in ph:L.append((box(m,d,1),t*b,.42*(1 if rep==0 else .8),.15*np.sin(t)));(rep and L.append((box(m-12,d,1),t*b+.012,.25,-.3)));t+=d
        t=(t//3)*3
    H_=[50,50,46,45,50,46,45,45]*4;Q=[(62,65,69),(62,65,70),(58,62,65),(57,61,64),(62,65,69),(58,62,67),(57,62,64),(57,61,64)]*4
    for i in range(0,bars,1):
        if i%1==0 and i<bars:q=Q[(i//2*2//2)%8] if 0 else Q[i%8]
        if i%2==0:
            L.append((bow(H_[(i//2)%8]-12,6*b,.35),i*3*b,.30,0.))
            if i>=8:
                for j,m in enumerate(Q[(i//2)%8]):L.append((bow(m-12 if j==0 else m,6*b,.22),i*3*b,.10,(-.5,.1,.5)[j]))
            if i>=16:L.append((choir(Q[(i//2)%8][2],6*b,.3),i*3*b,.12,.2))
    o=cverb(seq(n,L),'huge',.55);r=np.random.default_rng(4);low=cloud(P(X('1-51805-G',0.,2.4),-24,1.),n,2,2.6,5,-3);low/=np.sqrt((low**2).mean());o=o+.028*low+.35*cverb(ev(r,n,['h_whisper1','h_creak2','h_cry2','thread1','h_drip1','h_laugh2'],5,.35),'huge',1.2);out(o,'menu',.085,4)
def solo(): # the box alone, wound by hand: the first line slows down at the end
    b=.56;L=[];t=0.
    for m,d in LULL[0]+LULL[1]:
        L.append((box(m,d,1),t,.5));t+=d*b*(1+.55*(t/22)**3)
    n=int((t+3)*SR);o=np.zeros(n)
    for x,s,g in L:i=int(s*SR);k=min(len(x),n-i);o[i:i+k]+=x[:k]*g
    r=np.random.default_rng(3);tick=bp(r.normal(size=int(.012*SR)),2500,7000)*np.linspace(1,0,int(.012*SR))
    for s in np.arange(0,t,.14):i=int(s*SR);o[i:i+len(tick)]+=tick[:n-i]*.018
    save(finish(verb(o,'hall',.30),.11),O_+'lullaby.ogg') if 'O_' in globals() else save(finish(verb(o,'hall',.30),.11),'/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/sounds/lullaby.ogg')
def fight(name,bpm,bars,root,lvl):
    b=60/bpm;n=int(bars*4*b*SR);L=[];r=RG(name);R_=root
    prog=dict(music_mini=[0,0,-4,-2,0,0,1,-1],music_boss=[0,0,1,1,-4,-4,-2,1],music_final=[0,0,-4,-4,1,1,-2,-1])[name]
    ost=dict(music_mini=[0,0,7,0,8,7,3,1],music_boss=[0,12,0,7,8,7,3,1,0,12,0,10,8,7,1,3],music_final=[0,0,12,0,13,12,8,7,0,0,12,0,15,13,12,8])[name];st=.5 if name=='music_mini' else .25
    for i in range(bars):
        sec=i/bars;T=i*4*b;c=R_+prog[i%8];full=(i%16)>=8;brk=name!='music_mini' and i%32 in(24,25,26,27) # the bridge breathes
        if not brk:
            for j in range(int(4/st)):
                m=c+ost[j%len(ost)];acc=1.25 if j%4==0 else .8;L.append((spic(m+12,st*b,round(.55+.35*sec,1)),T+j*st*b,.30*acc,-.35));L.append((spic(m,st*b,.4),T+j*st*b,.34*acc,.3))
                if full and lvl>0:L.append((spic(m+24,st*b,.8),T+j*st*b,.12*acc,.55))
        L.append((bow(c-12,4*b,.5),T,.34,0))
        pat=dict(music_mini=[(0,0),(1.5,1),(2,0),(3,1),(3.5,1)],music_boss=[(0,0),(.75,1),(1.5,1),(2,0),(2.75,1),(3.25,1),(3.5,1)],music_final=[(0,0),(.5,1),(1,1),(1.5,0),(2,1),(2.5,0),(3,1),(3.25,1),(3.5,1),(3.75,1)])[name]
        for p,k in pat:
            if brk and p>0:continue
            L.append((drum(k,1),T+p*b,(.85,.55)[k]*r.uniform(.85,1.05),(0,.25 if int(p*4)%2 else -.25)[k]))
        if not brk:
            for j in range(16):
                if lvl>0 and (j%4!=0 or full):L.append((drum(4,1),T+j*.25*b,.10*(1.6 if j%4==2 else 1)*r.uniform(.6,1),.6))
            L.append((drum(2,1),T+1*b,.22,.4));L.append((drum(2,1),T+3*b,.24,-.4))
        if i%4==0:L.append((drum(3,1),T,.22,.2));L.append((brass(c-12,3.2*b,.9),T,.38,0));L.append((brass(c-24,3.2*b,.9),T,.36,0))
        if i%8==7:L.append((drum(5,1),T+4*b-1.8,.28,0)); 
        if i%8==7:[L.append((drum(1,1),T+(3+j*.25)*b,.35+.12*j,(-.5,-.2,.2,.5)[j])) for j in range(4)]
        if full or brk:
            tri=[c+12,c+15 if prog[i%8] in(0,-2) else c+16,c+19]
            for j,m in enumerate(tri):L.append((choir(m,4*b,.6),T,.20 if not brk else .26,(-.6,0,.6)[j]))
        if lvl>0 and i%2==1:L.append((brass(c+(1 if i%4==1 else 0),1.1*b,1.),T+2.5*b,.26,-.3));L.append((brass(c+(0 if i%4==1 else -2),.9*b,1.),T+3.25*b,.22,.3))
    if name=='music_final': # her lullaby, sung over all of it
        t=0
        for start in(16,48):
            t=start*4
            for ph in LULL:
                for m,d in ph:
                    if t*b<n/SR-3:L.append((choir(m-12+(R_-38),d*b*1.33,.9),t*b,.36,0));L.append((box(m+(R_-38),1,1),t*b,.16,.35))
                    t+=d*1.3333
    o=seq(n,L);o=np.tanh(o*.62)/.62;o=cverb(o,'hall',.26);o=feq(o,lambda x:tilt(tilt(shelf(x,125,-8.5),700,4.),3500,3.));out(o,name,.14,4)
JOB={'lullaby':(lambda k:solo(),'lullaby'),**{k:(bed,k) for k in('amb_forest','amb_silk','amb_ember','amb_crystal','amb_bone','amb_mire','amb_hollow','amb_lair')},'menu':(lambda k:menu(),'menu'),'music_mini':(lambda k:fight(k,118,32,38,0),'music_mini'),'music_boss':(lambda k:fight(k,136,32,38,1),'music_boss'),'music_final':(lambda k:fight(k,148,64,38,2),'music_final')}
def run(k):f,a=JOB[k];f(a);return k
if __name__=='__main__':
    from multiprocessing import Pool
    K=[k for k in JOB if len(sys.argv)<2 or any(w in k for w in sys.argv[1].split(','))]
    with Pool(2) as p:p.map(run,K,chunksize=1)
