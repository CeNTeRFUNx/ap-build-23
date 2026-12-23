import numpy as np
from scipy.signal import butter,sosfilt,fftconvolve
from scipy.io import wavfile
SR=44100;R=np.random.default_rng(5);D=[4.6,4.6,4.6,3.7,3.7,4.4,4.4,5.0,4.6];D=[int(d*30)/30 for d in D];O=np.cumsum([0]+D);N=int(O[-1]*SR)+SR;mix=np.zeros((N,2))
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

def whoosh(d=.35):t=tt(d);return nm(bp(nz(d),500,5000)*np.sin(np.pi*t/d)**3)
def metal(d=.9):
    t=tt(d);return nm(sum(np.sin(2*np.pi*f*t+R.uniform(0,6))*np.exp(-t*R.uniform(4,12)) for f in(2140,3310,4720,6050,7480,1230))+.6*bp(nz(d),3000,12000)*np.exp(-t*30)*3)
def crack():return nm(bp(nz(.12),700,7000)*np.exp(-tt(.12)*60))
for i,f in enumerate((39,34,42,29,37,30,35,46,31)):put(drone(D[i]+.25,f),O[i],.17);put(nm(bp(nz(D[i]),300,1500)*(1+np.sin(tt(D[i])*1.7)))*.5,O[i],.045,.3)
a=O[0]
for c in(0,.8,1.6):steps(a+c,.52,26,.30,1900,-.1)
put(hiss(.8,1800,9000),a+2.4,.35);put(growl(.9,70),a+2.35,.18)
for x,p in((3.0,.4),(3.42,-.4)):put(whoosh(),a+x-.10,.6,p);put(metal(),a+x+.10,.30,-p);put(boom(.7,80),a+x+.10,.45)
a=O[1];put(growl(1.6,38),a+.5,.22)
for k in range(9):put(squelch(),a+.7+k*.13,.16,R.uniform(-.6,.6))
for k in range(7):put(squelch(),a+1.72+k*.05,.45,R.uniform(-.6,.6))
put(growl(2.6,52),a+1.8,.42);put(shriek(1.6),a+1.8,.24)
for x in(2.65,3.35,4.05):put(crack(),a+x,.45);put(squelch(),a+x,.3)
a=O[2];steps(a,3.05,48,.26,1500,-.1,.2);steps(a+.2,2.8,30,.10,700,0)
for k in range(12):put(crack(),a+3.05+k*.055,.26,R.uniform(-.4,.4))
put(shriek(1.4),a+3.15,.42);put(hiss(1.2,1500,8000),a+3.2,.35)
a=O[3]
for k in range(26):put(squelch()*.6,a+.5+1.6*(k/26)**.8,.09,R.uniform(-.8,.8));put(tap(3400,.03),a+.5+1.6*(k/26)**.8,.12,R.uniform(-.8,.8))
put(nm(bp(nz(.7),300,2500)*np.exp(tt(.7)*4)),a+2.25,.16);steps(a+2.95,.45,50,.40,1800);put(shriek(.75),a+2.98,.85);put(boom(1.2,72),a+2.98,.6)
a=O[4]
for k in range(26):put(squelch(),a+.5+1.9*(k/26)**.65,.07+.012*k,R.uniform(-.5,.5))
tq=tt(1.85);put(nm(np.sin(2*np.pi*np.cumsum(160+520*(tq/1.85)**2)/SR)*(1+np.sin(2*np.pi*np.cumsum(8+22*tq/1.85)/SR)))*(tq/1.85)**2,a+.58,.12)
put(boom(1.6,95),a+2.45,.95);put(nm(lp(nz(.7),2600)*np.exp(-tt(.7)*8)),a+2.45,.6)
for k in range(26):put(squelch(),a+2.5+.035*k+R.uniform(0,.1),.30*np.exp(-k*.06),R.uniform(-.9,.9))
a=O[5]
for x,p in((.62,-.5),(1.1,.5)):put(boom(1.3,55),a+x,.8,p);put(crack(),a+x,.4,p)
put(growl(2.9,42),a+1.4,.5,-.5);put(growl(2.7,57),a+1.55,.42,.5);put(shriek(2.1),a+1.6,.24,-.6);put(shriek(1.9),a+1.95,.20,.6)
a=O[6];put(growl(1.2,33),a+.1,.18)
for k in range(46):put(squelch(),a+1.2+k*.055,.13,R.uniform(-.8,.8))
steps(a+1.4,2.9,44,.17,4800);steps(a+1.9,2.4,70,.13,5600);steps(a+2.4,1.9,90,.10,6400)
a=O[7]
for k,x in enumerate(np.arange(.25,4.9,.47)):put(boom(1.3,44),a+x,.38,-.5+k*.1);put(tap(420,.14),a+x,.2,-.5+k*.1)
t=tt(5.);put(nm(np.sin(2*np.pi*(212+6*np.sin(t*1.9))*t)*(.55+.45*np.sin(t*3.4))+.5*np.sin(2*np.pi*318.7*t)*(.5+.5*np.sin(t*2.1))),a,.075);put(growl(1.8,27),a+2.6,.26)
a=O[8];put(growl(1.3,36),a+.9,.3)
for k in range(8):put(crack(),a+1.0+k*.11,.22,R.uniform(-.5,.5))
put(shriek(1.0)*.6,a+1.3,.22);put(whoosh(.4),a+2.35,.7);put(boom(2.,60),a+2.60,1.);put(boom(1.,120),a+2.60,.55)
for k in range(30):put(crack(),a+2.62+.03*k+R.uniform(0,.08),.34*np.exp(-k*.07),R.uniform(-.9,.9))
ir=np.exp(-tt(1.3)*4.2)[:,None]*R.normal(size=(int(1.3*SR),2));ir=np.column_stack([lp(ir[:,0],3800),lp(ir[:,1],3800)]);ir/=np.sqrt((ir**2).sum(0));w=np.column_stack([fftconvolve(mix[:,c],ir[:,c])[:N] for c in(0,1)]);m=mix+.30*w
m=m[:int(O[-1]*SR)];m=np.tanh(m*1.05)*.80;m[-int(.12*SR):]*=np.linspace(1,0,int(.12*SR))[:,None];wavfile.write('mix.wav',SR,(m*32767).astype(np.int16));print(O,np.abs(m).max())
