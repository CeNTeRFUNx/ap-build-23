import numpy as np
from scipy.signal import butter,sosfilt,fftconvolve
from scipy.io import wavfile
SR=44100;R=np.random.default_rng(5);D=[4.2,3.6,5.2,5.0,4.6,5.3];D=[int(d*30)/30 for d in D];O=np.cumsum([0]+D);N=int(O[-1]*SR)+SR;mix=np.zeros((N,2))
def bp(x,a,b,o=2):return sosfilt(butter(o,[a,min(b,21000)],'band',fs=SR,output='sos'),x)
def lp(x,a,o=2):return sosfilt(butter(o,a,'low',fs=SR,output='sos'),x)
def put(x,t,g=1,pan=0.):
    i=int(t*SR);x=x[:max(0,N-i)];mix[i:i+len(x),0]+=x*g*np.sqrt((1-pan)/2);mix[i:i+len(x),1]+=x*g*np.sqrt((1+pan)/2)
nz=lambda d:R.normal(size=int(d*SR));tt=lambda d:np.arange(int(d*SR))/SR;nm=lambda x:x/(np.abs(x).max()+1e-9)
def tap(f=2600,d=.05):t=tt(d);return nm(bp(nz(d),f*.6,f*1.6)*np.exp(-t*110)+.5*np.sin(2*np.pi*f*.32*t)*np.exp(-t*160))
def steps(t0,d,rate,g,f=2600,pan=0,j=.35):
    t=t0
    while t<t0+d:put(tap(f*R.uniform(.7,1.4)),t,g*R.uniform(.5,1),np.clip(pan+R.uniform(-.3,.3),-1,1));t+=R.uniform(1-j,1+j)/rate
def hiss(d,a=2500,b=9000):t=tt(d);e=np.minimum(1,t*14)*np.exp(-np.maximum(0,t-d*.55)*7);return nm(bp(nz(d),a,b)*e*(.6+.4*np.sign(np.sin(2*np.pi*(38+9*np.sin(t*5))*t))))
def growl(d,f=48):
    t=tt(d);ph=2*np.pi*np.cumsum(f*(1+.18*np.sin(t*7)+.10*lp(nz(d),14)*20))/SR;s=np.tanh(4*(np.sin(ph)+.6*np.sin(2.02*ph)+.4*np.sin(3.07*ph)));s=bp(s,40,900)+.5*bp(nz(d),200,1600)*(.5+.5*np.sin(ph*.5));e=np.minimum(1,t*5)*np.minimum(1,(d-t)*3);return nm(np.tanh(s*1.5)*e)
def shriek(d):
    t=tt(d);o=0
    for k in range(7):f=R.uniform(700,2600)*(1+.5*np.exp(-t*9))*(1+.03*np.sin(2*np.pi*R.uniform(22,48)*t));p=2*np.pi*np.cumsum(f)/SR;o=o+np.tanh(3*np.sin(p+3*np.sin(p*1.41)))
    return nm(np.tanh(o*.6+1.8*bp(nz(d),900,8000))*np.minimum(1,t*200)*np.exp(-t*2.2))
def boom(d=1.4,f=60):t=tt(d);return nm(np.sin(2*np.pi*np.cumsum(f*np.exp(-t*4)+24)/SR)*np.exp(-t*3.2)+.25*lp(nz(d),160)*np.exp(-t*7)*8)
def squelch():d=R.uniform(.12,.28);t=tt(d);f=R.uniform(280,600);return nm(bp(nz(d),f,f*4)*np.exp(-t*16)*(1+np.sin(2*np.pi*R.uniform(20,60)*t)))
def drone(d,f):
    t=tt(d);o=sum(np.sin(2*np.pi*f*r*t+3*np.sin(t*R.uniform(.2,.7)))/(i+1) for i,r in enumerate((1,1.006,1.5,2.12,2.83)));o=nm(o)+.7*nm(bp(nz(d),60,340)*(1+.6*np.sin(t*.9)));e=np.minimum(1,t*2.5)*np.minimum(1,(d-t)*4);return nm(o*e)
for i,f in enumerate((41,37,41,33,31,36)):put(drone(D[i]+.25,f),O[i],.17);put(nm(bp(nz(D[i]),300,1500)*(1+np.sin(tt(D[i])*1.7)))*.5,O[i],.05,.3)
a=O[0];steps(a,1.9,20,.22,2400,-.4);put(hiss(.7),a+1.95,.22);steps(a+2.7,1.5,24,.32,2100,.2);steps(a,1.9,45,.06,4800,-.5);steps(a+2.7,1.5,45,.06,4800,.3)
a=O[1]
for i in range(8):put(squelch(),a+.55+i*.22,.10,R.uniform(-.6,.6));put(squelch(),a+1.0+i*.22,.30,R.uniform(-.6,.6));put(squelch(),a+1.1+i*.22,.24,R.uniform(-.6,.6))
steps(a+1.2,2.4,38,.12,5200,0);steps(a+1.7,1.9,60,.10,6000,.1)
a=O[2];put(hiss(1.7,1500,7000),a+.15,.30);put(growl(1.5,85),a+.3,.12);put(boom(.7,90),a+2.12,.42);put(hiss(.4,1200,9000),a+2.05,.40);steps(a+2.1,.5,24,.3,1800);put(shriek(.9)*.5,a+3.0,.22);put(boom(.8,70),a+3.45,.40);steps(a+3.7,1.2,14,.12,3600)
a=O[3]
for k,t in enumerate(np.arange(.2,4.9,.42)):put(boom(1.2,52),a+t,.42,-.7+t*.28);put(tap(500,.12),a+t,.24,-.7+t*.28)
put(growl(2.2,34),a+1.7,.20)
a=O[4];put(growl(1.2,40),a+.2,.16);put(growl(2.9,46),a+1.45,.55);put(shriek(2.4),a+1.75,.26);put(hiss(2.5,1200,6000),a+1.7,.24);put(boom(1.6,55),a+1.7,.5)
a=O[5]
for t in np.arange(.1,4.3,.72 ):
    for q,g in((0,.34),(.17,.24)):put(boom(.28,52)*1.,a+t+q,g)
for t in(1.05,1.30,2.35,2.6,3.25,3.62,4.15):put(tap(900,.09),a+t,.35);put(nm(bp(nz(.25),90,160)),a+t,.05)
for t,g in((1.1,.10),(2.4,.18),(3.3,.30),(3.95,.36)):steps(a+t,.35,34,g,2300)
put(nm(bp(nz(.4),500,3000)*np.exp(tt(.4)*6)),a+4.0,.14);put(shriek(1.6),a+4.4,.95);put(growl(1.1,70),a+4.4,.45);put(boom(1.6,75),a+4.4,.75)
ir=np.exp(-tt(1.3)*4.2)[:,None]*R.normal(size=(int(1.3*SR),2));ir=np.column_stack([lp(ir[:,0],3800),lp(ir[:,1],3800)]);ir/=np.sqrt((ir**2).sum(0));w=np.column_stack([fftconvolve(mix[:,c],ir[:,c])[:N] for c in(0,1)]);m=mix+.30*w
m=m[:int(O[-1]*SR)];m[int((O[5]+4.3)*SR):int((O[5]+4.4)*SR)]*=.05;m=np.tanh(m*1.1)*.82;m[-int(.12*SR):]*=np.linspace(1,0,int(.12*SR))[:,None];wavfile.write('mix.wav',SR,(m*32767).astype(np.int16));print(O,np.abs(m).max())
