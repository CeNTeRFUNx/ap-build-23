import sys
from aud import *
from multiprocessing import Pool
def one(q):
    c,f,s,a=q;i=f[6:].rsplit('-',1)[0];x=load(i);x=hp(x,45);n=np.sqrt(np.convolve(x**2,np.ones(882)/882,'same'));snr=20*np.log10(np.percentile(n,97)/(np.percentile(n[n>1e-6],10)+1e-7)) if (n>1e-6).any() else 0
    E=events(x);r=[]
    for k,(a_,b) in enumerate(E[:5]):y=x[a_:b];f_,h=f0(y);r.append(f'{(b-a_)/SR:.2f}s f{f_:.0f}/{h:.2f} c{cent(y):.0f}')
    return c,i,s[:34],round(snr),len(E),r
if __name__=='__main__':
    C=sys.argv[1].split(',');Q=[(c,*v) for c in C for v in IX[c]]
    with Pool(2) as p:
        for r in p.map(one,Q):print(r[0][:9],r[1],'|',r[2],'| snr',r[3],'n',r[4],'|',' ; '.join(r[5][:4]))
