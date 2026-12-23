#include <math.h>
#include <stdlib.h>
#include <string.h>
static inline float mx(float a,float b){return a>b?a:b;} static inline float mn(float a,float b){return a<b?a:b;} static inline float cl(float x){return mn(1,mx(0,x));}
static inline void smp(const unsigned char*t,int w,int h,float u,float v,float*c){float fu=u*w-.5f,fv=v*h-.5f;int iu=(int)floorf(fu),iv=(int)floorf(fv);float du=fu-iu,dv=fv-iv;c[0]=c[1]=c[2]=c[3]=0;
 for(int j=0;j<2;j++)for(int i=0;i<2;i++){int U=iu+i,V=iv+j;U=U<0?0:U>=w?w-1:U;V=V<0?0:V>=h?h-1:V;float q=(i?du:1-du)*(j?dv:1-dv);const unsigned char*p=t+4*(V*w+U);for(int s=0;s<4;s++)c[s]+=q*p[s];}}
// v: n*9 [view x,y,-z(depth) , n3, u,v,c]; m: per tri gloss,emis,trans ; G: per px [r,g,b(lin), nx,ny,nz, gloss, emis, trans]
void gbuf(const float*v,const int*t,const float*mt,int m,const unsigned char*tex,const unsigned char*nt,int tw,int th,float bump,float*G,float*zb,int W,int H,float f){
 #pragma omp parallel for schedule(static,1)
 for(int band=0;band<8;band++){int by0=H*band/8,by1=H*(band+1)/8;
 for(int k=0;k<m;k++){const float*a=v+9*t[3*k],*b=v+9*t[3*k+1],*c=v+9*t[3*k+2]; if(a[2]<=.02f||b[2]<=.02f||c[2]<=.02f)continue;
  float ia=1/a[2],ib=1/b[2],ic=1/c[2],ax=W*.5f+f*a[0]*ia,ay=H*.5f-f*a[1]*ia,bx=W*.5f+f*b[0]*ib,byy=H*.5f-f*b[1]*ib,cx=W*.5f+f*c[0]*ic,cy=H*.5f-f*c[1]*ic;
  float A=(bx-ax)*(cy-ay)-(byy-ay)*(cx-ax); if(fabsf(A)<1e-9f)continue;
  int x0=(int)floorf(mn(ax,mn(bx,cx))),x1=(int)ceilf(mx(ax,mx(bx,cx))),y0=(int)floorf(mn(ay,mn(byy,cy))),y1=(int)ceilf(mx(ay,mx(byy,cy)));
  if(x0<0)x0=0;if(y0<by0)y0=by0;if(x1>=W)x1=W-1;if(y1>=by1)y1=by1-1; if(x0>x1||y0>y1)continue;
  float T[3]={0},B[3]={0};if(nt){float du1=b[6]-a[6],dv1=b[7]-a[7],du2=c[6]-a[6],dv2=c[7]-a[7],det=du1*dv2-du2*dv1;if(fabsf(det)>1e-12f){det=1/det;for(int s=0;s<3;s++){float g=s==2?-1:1,e1=g*(b[s]-a[s]),e2=g*(c[s]-a[s]);T[s]=(e1*dv2-e2*dv1)*det;B[s]=(e2*du1-e1*du2)*det;}
    float l=sqrtf(T[0]*T[0]+T[1]*T[1]+T[2]*T[2])+1e-9f,l2=sqrtf(B[0]*B[0]+B[1]*B[1]+B[2]*B[2])+1e-9f;for(int s=0;s<3;s++){T[s]/=l;B[s]/=l2;}}}
  for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){float px=x+.5f,py=y+.5f,w0=((bx-px)*(cy-py)-(byy-py)*(cx-px))/A,w1=((cx-px)*(ay-py)-(cy-py)*(ax-px))/A,w2=1-w0-w1;if(w0<0||w1<0||w2<0)continue;
   float iz=w0*ia+w1*ib+w2*ic;int p=y*W+x;if(iz<=zb[p])continue;float q[9];for(int i=3;i<9;i++)q[i]=(w0*a[i]*ia+w1*b[i]*ib+w2*c[i]*ic)/iz;float C[4];smp(tex,tw,th,q[6],q[7],C);if(C[3]<90)continue;zb[p]=iz;
   float n=1/(sqrtf(q[3]*q[3]+q[4]*q[4]+q[5]*q[5])+1e-9f),N[3]={q[3]*n,q[4]*n,q[5]*n};float X=(px-W*.5f)/f,Y=(H*.5f-py)/f;if(N[0]*X+N[1]*Y-N[2]>0){N[0]=-N[0];N[1]=-N[1];N[2]=-N[2];}
   float gl=.5f;if(nt){float M[4];smp(nt,tw,th,q[6],q[7],M);float mxn=(M[0]/127.5f-1)*bump,myn=(M[1]/127.5f-1)*bump;for(int s=0;s<3;s++)N[s]+=T[s]*mxn+B[s]*myn;n=1/(sqrtf(N[0]*N[0]+N[1]*N[1]+N[2]*N[2])+1e-9f);for(int s=0;s<3;s++)N[s]*=n;gl=M[3]/255;}
   float*g=G+9*p;for(int s=0;s<3;s++){float z=C[s]/255;g[s]=z*z*(z*.3f+.7f)*q[8];}g[3]=N[0];g[4]=N[1];g[5]=N[2];g[6]=cl(gl*mt[3*k]);g[7]=mt[3*k+1];g[8]=mt[3*k+2];}
 }}}
void depth(const float*v,const int*t,int m,float*zb,int W,float f){ // stride 3 view pos
 #pragma omp parallel for schedule(static,1)
 for(int band=0;band<8;band++){int by0=W*band/8,by1=W*(band+1)/8;for(int k=0;k<m;k++){const float*a=v+3*t[3*k],*b=v+3*t[3*k+1],*c=v+3*t[3*k+2];if(a[2]<=.05f||b[2]<=.05f||c[2]<=.05f)continue;
  float ia=1/a[2],ib=1/b[2],ic=1/c[2],ax=W*.5f+f*a[0]*ia,ay=W*.5f-f*a[1]*ia,bx=W*.5f+f*b[0]*ib,by=W*.5f-f*b[1]*ib,cx=W*.5f+f*c[0]*ic,cy=W*.5f-f*c[1]*ic,A=(bx-ax)*(cy-ay)-(by-ay)*(cx-ax);if(fabsf(A)<1e-9f)continue;
  int x0=(int)mx(0,mn(ax,mn(bx,cx))),x1=(int)mn(W-1,mx(ax,mx(bx,cx))+1),y0=(int)mx(by0,mn(ay,mn(by,cy))),y1=(int)mn(by1-1,mx(ay,mx(by,cy))+1);
  for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){float px=x+.5f,py=y+.5f,w0=((bx-px)*(cy-py)-(by-py)*(cx-px))/A,w1=((cx-px)*(ay-py)-(cy-py)*(ax-px))/A,w2=1-w0-w1;if(w0<-.001f||w1<-.001f||w2<-.001f)continue;float iz=w0*ia+w1*ib+w2*ic;if(iz>zb[y*W+x])zb[y*W+x]=iz;}}}}
// light: 0 type(0dir 1pt) 1-3 dir/pos(view) 4-6 rgb*pow 7 radius 8 shadowidx(-1) 9 vol ; shadow cam: 12 (3x4 view->sc) + f
#define LS 10
static float shad(const float*P,const float*sc,const float*sm,int S,float bias,int pcf){float q[3];for(int i=0;i<3;i++)q[i]=sc[4*i]*P[0]+sc[4*i+1]*P[1]+sc[4*i+2]*P[2]+sc[4*i+3];float d=-q[2];if(d<.05f)return 1;float x=S*.5f+sc[12]*q[0]/d,y=S*.5f-sc[12]*q[1]/d;if(x<2||y<2||x>=S-3||y>=S-3)return 1;
 float r=0;int n=0;for(int j=-pcf;j<=pcf;j++)for(int i=-pcf;i<=pcf;i++){float iz=sm[((int)y+j)*S+(int)x+i];r+=(iz<=0||1/iz>d-bias-.004f*d);n++;}return r/n;}
void shade(const float*G,const float*zb,int W,int H,float f,const float*L,int nl,const float*SC,const float*SM,int S,const float*amb,const float*up,const float*fogc,float fogd,float ey,float hf,const float*AO,const float*VOL,int vw,int vh,float expo,float*out){
 #pragma omp parallel for schedule(dynamic,16)
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){int p=y*W+x;const float*g=G+9*p;float X=(x+.5f-W*.5f)/f,Y=(H*.5f-y-.5f)/f,z=zb[p]>0?1/zb[p]:300;float P[3]={X*z,Y*z,-z},c[3]={0,0,0};
  if(zb[p]>0){float l=1/sqrtf(X*X+Y*Y+1),V[3]={-X*l,-Y*l,l};const float*N=g+3;float gl=g[6],sh=6+gl*gl*170,si=gl*gl*1.6f,ao=AO[p];float u=.5f+.5f*(N[0]*up[0]+N[1]*up[1]+N[2]*up[2]);float NV=cl(N[0]*V[0]+N[1]*V[1]+N[2]*V[2]),fr=powf(1-NV,4);
   for(int s=0;s<3;s++)c[s]=g[s]*amb[s]*(.35f+.65f*u)*ao+amb[s]*(fr*(.10f+.55f*gl))*ao*(.3f+.7f*u);
   for(int k=0;k<nl;k++){const float*q=L+LS*k;float D[3],at=1,dist=1;if(q[0]<.5f){D[0]=q[1];D[1]=q[2];D[2]=q[3];}else{for(int s=0;s<3;s++)D[s]=q[1+s]-P[s];dist=sqrtf(D[0]*D[0]+D[1]*D[1]+D[2]*D[2])+1e-6f;for(int s=0;s<3;s++)D[s]/=dist;float r=dist/q[7];at=1/(.25f+r*r);float e=dist/(q[7]*9);at*=cl(1-e*e);}
     if(at<.002f)continue;float nl_=N[0]*D[0]+N[1]*D[1]+N[2]*D[2];float s_=1;if(q[8]>=0){float O[3]={P[0]+N[0]*.02f,P[1]+N[1]*.02f,P[2]+N[2]*.02f};s_=shad(O,SC+13*(int)q[8],SM+(size_t)S*S*(int)q[8],S,.012f,2);}
     float h[3]={D[0]+V[0],D[1]+V[1],D[2]+V[2]},hl=1/(sqrtf(h[0]*h[0]+h[1]*h[1]+h[2]*h[2])+1e-9f),nh=cl((N[0]*h[0]+N[1]*h[1]+N[2]*h[2])*hl);float d=mx(0,(nl_+.08f)/1.08f),sp=powf(nh,sh)*si*(sh+8)*.03f*(nl_>0),tr=g[8]*mx(0,.35f-nl_*.65f);
     for(int s=0;s<3;s++)c[s]+=q[4+s]*at*(s_*(g[s]*d+sp)+(.35f+.65f*s_)*tr*g[s]*(s==0?1.35f:s==1?.7f:.5f))*(.4f+.6f*ao);}
   for(int s=0;s<3;s++)c[s]+=g[s]*g[7]*3.f;}
  float d=z*sqrtf(X*X+Y*Y+1);float T=exp(-fogd*mx(0,d-1));
  float vx=(x+.5f)/W*vw-.5f,vy=(y+.5f)/H*vh-.5f;int ix=(int)mx(0,floorf(vx)),iy=(int)mx(0,floorf(vy));if(ix>vw-2)ix=vw-2;if(iy>vh-2)iy=vh-2;float fx=cl(vx-ix),fy=cl(vy-iy);
  for(int s=0;s<3;s++){const float*v=VOL+3*(iy*vw+ix)+s;float vv=(v[0]*(1-fx)+v[3]*fx)*(1-fy)+(v[3*vw]*(1-fx)+v[3*vw+3]*fx)*fy;float q=(c[s]*T+fogc[s]*(1-T)+vv)*expo;q=q*(2.51f*q+.03f)/(q*(2.43f*q+.59f)+.14f);out[3*p+s]=powf(cl(q),1/2.2f)*255;}
 }}
void volume(const float*zb,int W,int H,float f,int vw,int vh,const float*L,int nl,const float*SC,const float*SM,int S,float fogd,int steps,float*o){
 #pragma omp parallel for schedule(dynamic,4)
 for(int y=0;y<vh;y++){unsigned sd=y*7919+1;for(int x=0;x<vw;x++){int fx=(int)((x+.5f)*W/vw),fy=(int)((y+.5f)*H/vh);float z=zb[fy*W+fx]>0?1/zb[fy*W+fx]:40;z=mn(z,40);float X=(fx+.5f-W*.5f)/f,Y=(H*.5f-fy-.5f)/f,l=sqrtf(X*X+Y*Y+1);float a[3]={0};sd=sd*1103515245+12345;float j=((sd>>16)&255)/255.f;
  for(int i=0;i<steps;i++){float t0=(i+j)/steps,t=z*t0*t0,dt=z*l*2*t0/steps;float P[3]={X*t,Y*t,-t};float T=exp(-fogd*t*l);for(int k=0;k<nl;k++){const float*q=L+LS*k;if(q[9]<=0)continue;float at=1;if(q[0]>.5f){float d=0;for(int s=0;s<3;s++)d+=(q[1+s]-P[s])*(q[1+s]-P[s]);at=1/(.35f+d/(q[7]*q[7]));}
    if(q[8]>=0)at*=shad(P,SC+13*(int)q[8],SM+(size_t)S*S*(int)q[8],S,.02f,0);for(int s=0;s<3;s++)a[s]+=q[4+s]*at*q[9]*T*dt*fogd;}}
  for(int s=0;s<3;s++)o[3*(y*vw+x)+s]=a[s];}}}
void ssao(const float*zb,int W,int H,float f,float rad,float*ao){
 static const float R[16][2]={{1,0},{.7f,.7f},{0,1},{-.7f,.7f},{-1,0},{-.7f,-.7f},{0,-1},{.7f,-.7f},{.4f,.15f},{.15f,.4f},{-.15f,.4f},{-.4f,.15f},{-.4f,-.15f},{-.15f,-.4f},{.15f,-.4f},{.4f,-.15f}};
 #pragma omp parallel for schedule(dynamic,16)
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){int p=y*W+x;if(zb[p]<=0){ao[p]=1;continue;}float z=1/zb[p],r=mn(rad*f/z,W*.05f),o=0;float rot=((x*13+y*37)%16)*.39f,cs=cosf(rot),sn=sinf(rot);
  for(int i=0;i<16;i+=2){int a=x+(int)(r*(R[i][0]*cs-R[i][1]*sn)),b=y+(int)(r*(R[i][0]*sn+R[i][1]*cs)),a2=2*x-a,b2=2*y-b;if(a<0||b<0||a>=W||b>=H||a2<0||b2<0||a2>=W||b2>=H)continue;float z1=zb[b*W+a]>0?1/zb[b*W+a]:z+rad*4,z2=zb[b2*W+a2]>0?1/zb[b2*W+a2]:z+rad*4;float cv=(2*z-z1-z2)/(rad);if(cv>0.02f)o+=mn(1,cv)*(cv<6?1:6/cv);}
  ao[p]=mx(.15f,1-o/8*1.15f);}}
