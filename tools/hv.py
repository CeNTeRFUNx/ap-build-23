from lib import *;from centi import _seg;import sys
from PIL import ImageDraw
W,H=320,230;N=list(SP);S_=Image.new('RGB',(W*4*2,H*10))
for i,n in enumerate(N):
    b=build(n);P={g.name:g for g in b['parts']};
    if n=='spine':P.update({f'seg{k}':_seg(k) for k in range(13)})
    L=open(f'/tmp/ho/{n}.txt').read().split('\n');k=0
    for c in range(4):
        _,f,m,sc=L[k].split();m=int(m);sc=float(sc);sz=max(SP[n]['reach'])*sc*(1.7 if n=='spine' else 1);v=Sc(W,H,(sz*1.5,sz*1.0+SP[n]['h']*sc*.6,sz*2.2),(0,SP[n]['h']*sc*.7,0),44,1.5)
        for l in L[k+1:k+1+m]:
            q=l.split();g=P[q[0]];R_=np.array(q[1:10],float).reshape(3,3);T0=np.array(q[10:13],float);kk=float(q[13]);v.raw((g.V@R_.T)*sc*kk+T0,g.N@R_.T,g.U,g.C,g.Q,*X(n))
        k+=m+1;s=sz;im=v.render([dict(pos=(-1.5*s,3*s,2.4*s),at=(0,0,0),col=(1,.95,.9),pow=6,rad=2.*s,sh=False)],amb=(.5,.5,.55),fogc=(.05,.055,.065),fog=.0,steps=0,vig=0,grain=0);S_.paste(im,((i%2)*W*4+c*W,i//2*H))
    ImageDraw.Draw(S_).text(((i%2)*W*4+6,i//2*H+4),n,fill=(255,220,120))
S_.save('hv.png')
