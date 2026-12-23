"""Small sound workshop: clean recordings, change pitch and length separately, stack layers, put them in a room. 44.1 kHz float mono unless said otherwise."""
import numpy as np,json,subprocess,os
from scipy.signal import butter,sosfiltfilt,sosfilt,fftconvolve,resample_poly,get_window
from scipy.io import wavfile
SR=44100;ESC='/home/claude/ref/snd/esc50/';IX=json.load(open('/home/claude/ref/snd/esc.json'))
USED=set()
def load(cid): # '3-146972-A'
    import glob
    f=glob.glob(ESC+'audio/'+cid+'-*.wav')[0];sr,x=wavfile.read(f);x=x.astype(np.float64)/32768.;USED.add(cid);return x if x.ndim==1 else x.mean(1)
sos=lambda a,b,o=2:butter(o,[a,min(b,SR*.49)],'band',fs=SR,output='sos')
def bp(x,a,b,o=2):return sosfiltfilt(sos(a,b,o),x) if len(x)>64 else x
def hp(x,a,o=2):return sosfiltfilt(butter(o,a,'high',fs=SR,output='sos'),x)
def lp(x,a,o=2):return sosfiltfilt(butter(o,min(a,SR*.49),'low',fs=SR,output='sos'),x)
def shelf(x,f,db):l=lp(x,f,1);return l*10**(db/20)+(x-l) # low shelf
def tilt(x,f,db):l=lp(x,f,1);return l+(x-l)*10**(db/20) # high shelf
nm=lambda x,p=1.:x*p/(np.abs(x).max()+1e-12)
rms=lambda x:np.sqrt((x**2).mean()+1e-20)
t_=lambda d:np.arange(int(d*SR))/SR
N_=2048;HOP=512;WN=get_window('hann',N_)
def stft(x,n=N_,h=HOP):
    w=get_window('hann',n);x=np.pad(x,(n,n));k=(len(x)-n)//h+1;ix=np.arange(n)[None]+h*np.arange(k)[:,None];return np.fft.rfft(x[ix]*w,axis=1)
def istft(S,n=N_,h=HOP,L=None):
    w=get_window('hann',n);y=np.fft.irfft(S,n,axis=1)*w;o=np.zeros(h*(len(S)-1)+n);z=np.zeros_like(o)
    for i in range(len(S)):o[i*h:i*h+n]+=y[i];z[i*h:i*h+n]+=w*w
    o/=np.maximum(z,1e-3);o=o[n:];return o[:L] if L else o
def clean(x,amt=1.,q=15,floor=.04): # spectral gate: the quietest frames tell what the room sounds like
    S=stft(x);A=np.abs(S);e=A.sum(1);ne=e[e>e.max()*1e-5];thr=np.percentile(ne,q);n=np.median(A[(e<=thr)&(e>e.max()*1e-5)],0) if (e<=thr).any() else 0
    g=np.clip(1-(1.6*amt*n/(A+1e-9))**2,floor,1);from scipy.ndimage import uniform_filter;g=uniform_filter(g,(3,5));return istft(S*g,L=len(x))
def stretch(x,r): # phase vocoder with locked peaks; attacks stay attacks
    if abs(r-1)<.01:return x
    S=stft(x);n,b=S.shape;m=int(n*r);A=np.abs(S);P=np.angle(S);w=2*np.pi*HOP*np.arange(b)/N_;d=np.diff(P,axis=0,prepend=P[:1]);d=(d-w+np.pi)%(2*np.pi)-np.pi+w
    fl=np.r_[0,np.maximum(0,np.diff(A,axis=0)).sum(1)];fl=fl/(A.sum(1)+1e-9);out=np.zeros((m,b),complex);ph=P[0].copy()
    for i in range(m):
        t=min(i/r,n-1.001);j=int(t);f=t-j;a=A[j]*(1-f)+A[min(j+1,n-1)]*f
        if fl[j]>.35 and f<1/r:ph=P[j].copy()
        else:
            ph=ph+d[min(j+1,n-1)];pk=np.where((a[1:-1]>a[:-2])&(a[1:-1]>=a[2:]))[0]+1
            if len(pk):near=pk[np.clip(np.searchsorted((pk[1:]+pk[:-1])/2,np.arange(b)),0,len(pk)-1)];ph=ph[near]+P[j]-P[j][near]
        out[i]=a*np.exp(1j*ph)
    return istft(out,L=int(len(x)*r))
def speed(x,k): # tape: lower and longer together
    from fractions import Fraction
    f=Fraction(1/k).limit_denominator(160);y=lp(x,SR*.47/max(1,k)) if k>1 else x;return resample_poly(y,f.numerator,f.denominator)
def bend(x,k0,k1,curve=1.): # tape that slows down or speeds up
    n=int(len(x)*2/(k0+k1));u=np.linspace(0,1,n)**curve;p=np.cumsum(k0+(k1-k0)*u);p=p/p[-1]*(len(x)-1);return np.interp(p,np.arange(len(x)),x)
def pitch(x,semi,length=1.):k=2**(semi/12);return speed(stretch(x,k*length),k)
def sat(x,g=2.,mix=1.):x=nm(x);y=np.tanh(g*x)/np.tanh(g);return x*(1-mix)+y*mix
def ring(x,f,d=1.,wob=0.):t=np.arange(len(x))/SR;return x*(1-d+d*np.sin(2*np.pi*(f*t+wob*np.sin(2*np.pi*3.1*t))))
def trem(x,f,d=.5,wob=.15):
    t=np.arange(len(x))/SR;ph=2*np.pi*np.cumsum(f*(1+wob*np.sin(2*np.pi*.9*t+1)))/SR;return x*(1-d*.5*(1+np.sin(ph)))
def env(x,a=.005,r=.05):n=len(x);e=np.ones(n);i=min(n,int(a*SR));j=min(n,int(r*SR));e[:i]*=np.linspace(0,1,i)**1.5 if i else 1;e[n-j:]*=np.linspace(1,0,j)**1.6 if j else 1;return x*e
def shape(x,pts):n=len(x);t=[p[0]*n for p in pts];return x*np.interp(np.arange(n),t,[p[1] for p in pts])
def comp(x,thr=.25,ratio=3.,rel=.08): # evens out, brings the tail up
    e=np.abs(x);a=np.exp(-1/(rel*SR));from scipy.signal import lfilter;e=np.maximum(lfilter([1-a],[1,-a],e),1e-6)*1.6;g=np.where(e>thr,(thr/e)**(1-1/ratio),1.);return x*g
def mixdown(*L): # (sound, start s, gain)
    n=max(int(s*SR)+len(x) for x,s,_ in L);o=np.zeros(n)
    for x,s,g in L:i=int(s*SR);o[i:i+len(x)]+=x*g
    return o
_ir={}
def ir(kind='cave',seed=1):
    if (kind,seed) in _ir:return _ir[(kind,seed)]
    d,dec,dark,pre=dict(cave=(2.6,2.2,2600,.028),hall=(1.7,3.4,4200,.018),room=(.5,11.,6500,.004),huge=(4.2,1.35,1700,.05),pipe=(.9,7.,1900,.002))[kind];r=np.random.default_rng(seed);t=t_(d);n=r.normal(size=len(t));o=np.zeros(len(t))
    for i,(f,k) in enumerate(((dark*.25,1.),(dark*.6,1.35),(dark,1.9),(dark*2.4,3.2))):o+=lp(n,f)*np.exp(-t*dec*k)*(1. if i<2 else .7)
    o*=np.minimum(1,t/.012)
    for i in range(14):k=int((pre+r.uniform(0,.075))*SR);o[k]+=r.choice([-1,1])*4.5*np.exp(-i*.16)*np.abs(o).max()*.35
    o/=np.sqrt((o**2).sum());_ir[(kind,seed)]=o;return o
def verb(x,kind='cave',wet=.25,tail=None,seed=1):
    h=ir(kind,seed);y=fftconvolve(x,h);d=np.pad(x,(0,len(h)-1));o=d+wet*y*rms(x)/(rms(y[:len(x)])+1e-9);return o[:len(x)+int((tail if tail is not None else 1.)*SR)]
def events(x,thr=.12,gap=.09,mn=.06,pad=.02):
    k=int(.01*SR);e=np.sqrt(np.convolve(x**2,np.ones(k)/k,'same'));m=e>thr*e.max();i=np.where(np.diff(np.r_[0,m,0]))[0].reshape(-1,2);J=[]
    for a,b in i:
        if J and a-J[-1][1]<gap*SR:J[-1][1]=b
        else:J.append([a,b])
    return [(max(0,a-int(pad*SR)),min(len(x),b+int(pad*SR))) for a,b in J if b-a>mn*SR]
def cut(cid,i=0,thr=.12,gap=.09,mn=.06,cl=1.,sec=None):
    x=load(cid);x=hp(x,45)
    if cl:x=clean(x,cl)
    if sec:return env(x[int(sec[0]*SR):int(sec[1]*SR)],.004,.03)
    E=events(x,thr,gap,mn);a,b=E[min(i,len(E)-1)];return env(x[a:b],.004,.03)
def f0(x):
    n=min(len(x),8192);i=max(0,len(x)//2-n//2);s=x[i:i+n]*np.hanning(n);A=np.fft.irfft(np.abs(np.fft.rfft(s,2*n))**2)[:n];A/=A[0]+1e-12;lo,hi=int(SR/1800),int(SR/45);k=lo+np.argmax(A[lo:hi]);return SR/k,A[k]
def cent(x):S=np.abs(np.fft.rfft(x*np.hanning(len(x))))**2;f=np.fft.rfftfreq(len(x),1/SR);return (S*f).sum()/(S.sum()+1e-12)
def finish(x,loud=.16,peak=.94,lo=38): # same apparent loudness for everything, no clipping, no dead air
    x=hp(np.asarray(x,float),lo);k=int(.004*SR);e=np.abs(x);m=np.where(e>e.max()*.004)[0];x=x[max(0,m[0]-k):m[-1]+k] if len(m) else x
    w=np.sqrt(np.convolve(x**2,np.ones(int(.12*SR))/int(.12*SR),'same'));x=x*loud/(np.percentile(w,92)+1e-9)
    p=np.abs(x);lim=np.minimum(1,peak/np.maximum(p,1e-9));from scipy.ndimage import minimum_filter1d,uniform_filter1d;g=uniform_filter1d(minimum_filter1d(lim,int(.004*SR)),int(.004*SR));return env(x*g,.002,.02)
def save(x,p,q=4,stereo=False):
    x=np.asarray(x);os.makedirs(os.path.dirname(p),exist_ok=True);raw=(np.clip(x,-1,1)*32767).astype('<i2');subprocess.run(['ffmpeg','-loglevel','error','-y','-f','s16le','-ar',str(SR),'-ac','2' if stereo else '1','-i','-','-c:a','libvorbis','-q:a',str(q),'-map_metadata','-1',p],input=raw.tobytes(),check=True)
def picture(items,p,W=300,Hh=130): # spectrograms side by side
    from PIL import Image,ImageDraw;C=5;R_=(len(items)+C-1)//C;I=Image.new('RGB',(C*(W+6),R_*(Hh+18)),(20,20,26));d=ImageDraw.Draw(I)
    for i,(n,x) in enumerate(items):
        x=np.pad(x,(0,max(0,int(.3*SR)-len(x))));S=20*np.log10(np.abs(stft(x,1024,max(64,len(x)//W)))+1e-4);S=S[:W];f=np.geomspace(45,16000,Hh);b=np.clip(f/(SR/1024),0,512).astype(int);Q=S[:,b].T[::-1];Q=np.clip((Q-Q.max()+62)/62,0,1);q=np.dstack([np.clip(Q*1.6,0,1)*255,np.clip(Q*1.7-.6,0,1)*255,np.clip(.35*np.sin(Q*np.pi)+np.clip(Q*3-2,0,1),0,1)*255]).astype(np.uint8);X,Y=i%C*(W+6),i//C*(Hh+18);I.paste(Image.fromarray(q),(X,Y+14));d.text((X+2,Y+1),f'{n} {len(x)/SR:.2f}s',fill=(230,230,230))
    I.save(p)
