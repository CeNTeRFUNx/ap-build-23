// tiny sculpting kit: smooth unions, carving, noise relief; orthographic view down -z; x right, y up, units = pixels
#include <math.h>
#include <stdlib.h>
#include <string.h>
typedef struct{float a[3],b[3],ra,rb,k,t0,t1,e;int type,op,mat,pad;}P; // 0 round cone, 1 ellipsoid(a,b radii,ra rot z,rb rot x), 2 triangle a,b,(ra,rb,e) thick t0, 3 crystal a->b radius ra facets rb, 4 box a, half b, rot ra, round rb
typedef struct{float amp,freq,ring,rfreq,crack;int kind,p1,p2;}M;
static inline float cl(float x,float a,float b){return x<a?a:x>b?b:x;}
static float h3(int x,int y,int z){unsigned n=x*374761393u+y*668265263u+z*2147483647u;n=(n^(n>>13))*1274126177u;return((n^(n>>16))&0xffff)/65535.f;}
static float vn(float x,float y,float z){int i=floorf(x),j=floorf(y),k=floorf(z);x-=i;y-=j;z-=k;x=x*x*(3-2*x);y=y*y*(3-2*y);z=z*z*(3-2*z);float r=0;for(int a=0;a<8;a++)r+=h3(i+(a&1),j+((a>>1)&1),k+(a>>2))*((a&1)?x:1-x)*((a&2)?y:1-y)*((a&4)?z:1-z);return r;}
static float fb(float x,float y,float z){return vn(x,y,z)*.55f+vn(x*2.1f+7,y*2.1f,z*2.1f)*.3f+vn(x*4.3f,y*4.3f+3,z*4.3f)*.15f;}
static inline float dot(const float*a,const float*b){return a[0]*b[0]+a[1]*b[1]+a[2]*b[2];}
static float prim(const P*q,const float*p,float*tt){
 float v[3]={p[0]-q->a[0],p[1]-q->a[1],p[2]-q->a[2]};*tt=0;
 if(q->type==0){float ba[3]={q->b[0]-q->a[0],q->b[1]-q->a[1],q->b[2]-q->a[2]};float l=dot(ba,ba);float h=l>1e-6?cl(dot(v,ba)/l,0,1):0;float d[3]={v[0]-ba[0]*h,v[1]-ba[1]*h,(v[2]-ba[2]*h)*q->e};*tt=q->t0+(q->t1-q->t0)*h;return(sqrtf(dot(d,d))-(q->ra+(q->rb-q->ra)*h))/fmaxf(1,q->e);}
 if(q->type==1||q->type==4){float c=cosf(q->ra),s=sinf(q->ra);float x=c*v[0]+s*v[1],y=-s*v[0]+c*v[1],z=v[2];
  if(q->type==4){float dx=fabsf(x)-q->b[0]+q->rb,dy=fabsf(y)-q->b[1]+q->rb,dz=fabsf(z)-q->b[2]+q->rb;float o=sqrtf(fmaxf(dx,0)*fmaxf(dx,0)+fmaxf(dy,0)*fmaxf(dy,0)+fmaxf(dz,0)*fmaxf(dz,0));return o+fminf(fmaxf(dx,fmaxf(dy,dz)),0)-q->rb;}
  c=cosf(q->rb);s=sinf(q->rb);float y2=c*y+s*z,z2=-s*y+c*z;x/=q->b[0];y2/=q->b[1];z2/=q->b[2];float k0=sqrtf(x*x+y2*y2+z2*z2),gx=x/q->b[0],gy=y2/q->b[1],gz=z2/q->b[2],k1=sqrtf(gx*gx+gy*gy+gz*gz);*tt=k0;return k0<1e-4?-fminf(q->b[0],fminf(q->b[1],q->b[2])):k0*(k0-1)/k1;}
 if(q->type==2){float A[3],B[3],C[3]={q->ra,q->rb,q->e};memcpy(A,q->a,12);memcpy(B,q->b,12);float e[3][3],w[3][3];for(int i=0;i<3;i++){e[0][i]=B[i]-A[i];e[1][i]=C[i]-B[i];e[2][i]=A[i]-C[i];w[0][i]=p[i]-A[i];w[1][i]=p[i]-B[i];w[2][i]=p[i]-C[i];}
  float n[3]={e[0][1]*-e[2][2]+e[0][2]*e[2][1],e[0][2]*-e[2][0]+e[0][0]*e[2][2],e[0][0]*-e[2][1]+e[0][1]*e[2][0]};int in=1;float best=1e9;
  for(int i=0;i<3;i++){float c[3]={e[i][1]*n[2]-e[i][2]*n[1],e[i][2]*n[0]-e[i][0]*n[2],e[i][0]*n[1]-e[i][1]*n[0]};if(dot(c,w[i])>0)in=0;float h=cl(dot(e[i],w[i])/dot(e[i],e[i]),0,1);float d[3]={w[i][0]-e[i][0]*h,w[i][1]-e[i][1]*h,w[i][2]-e[i][2]*h};best=fminf(best,dot(d,d));}
  // winding independent inside test
  int in2=1;for(int i=0;i<3;i++){float c[3]={e[i][1]*n[2]-e[i][2]*n[1],e[i][2]*n[0]-e[i][0]*n[2],e[i][0]*n[1]-e[i][1]*n[0]};if(dot(c,w[i])<0)in2=0;}
  if(in||in2){float x=dot(n,w[0]);best=x*x/dot(n,n);}return sqrtf(best)-q->t0;}
 if(q->type==3){float ba[3]={q->b[0]-q->a[0],q->b[1]-q->a[1],q->b[2]-q->a[2]};float l=sqrtf(dot(ba,ba));for(int i=0;i<3;i++)ba[i]/=l;float h=dot(v,ba);float u[3]={-ba[1],ba[0],0};float ul=sqrtf(dot(u,u));if(ul<1e-3){u[0]=1;u[1]=0;ul=1;}u[0]/=ul;u[1]/=ul;float w[3]={ba[1]*u[2]-ba[2]*u[1],ba[2]*u[0]-ba[0]*u[2],ba[0]*u[1]-ba[1]*u[0]};float x=dot(v,u),y=dot(v,w);int n=(int)q->rb;float d=-1e9;for(int i=0;i<n;i++){float a=6.28318f*i/n+.5f;d=fmaxf(d,x*cosf(a)+y*sinf(a));}
  float s=h/l;float r=s<.72f?q->ra*(.62f+.38f*s/.72f):q->ra*(1-(s-.72f)/.28f);*tt=s;return fmaxf((d-r)*.8f,fmaxf(-h,(h-l)*.8f));}
 return 1e9;}
typedef struct{const P*p;const int*id;int n;const M*m;float t;}S;
static float map(const S*s,const float*p,int*mat,float*tt){
 float d=1e9,T=0,ti;int mt=-1;
 for(int i=0;i<s->n;i++){const P*q=s->p+s->id[i];float x=prim(q,p,&ti);
  if(q->op==0){if(q->mat>=0){const M*m=s->m+q->mat;if(x<4){if(m->ring)x-=m->ring*(.5f+.5f*sinf(ti*m->rfreq));}}
   float k=q->k;if(k>0){float h=cl(.5f+.5f*(d-x)/k,0,1);if(h>.5f){mt=q->mat;T=ti;}d=d*(1-h)+x*h-k*h*(1-h);}else if(x<d){d=x;mt=q->mat;T=ti;}}
  else if(q->op==1){float k=fmaxf(q->k,1e-3f);float y=-x;float h=cl(.5f+.5f*(y-d)/k,0,1);if(h>.5f&&q->mat>=0){mt=q->mat;T=ti;}d=d*(1-h)+y*h+k*h*(1-h);}
  else if(x<0&&d<2.f){mt=q->mat;T=ti;}} // paint
 if(mt>=0&&d<3){const M*m=s->m+mt;if(m->amp){float f=m->freq;float n=fb(p[0]*f+mt*3,p[1]*f,p[2]*f)-.5f;d-=m->amp*n*2;}
  if(m->crack){float f=m->freq*.55f;float c=fabsf(vn(p[0]*f+9,p[1]*f,p[2]*f)-.5f);d+=m->crack*(c<.035f?1.f:0.f)*.6f;}}
 *mat=mt;*tt=T;return d;}
static void ortho_tile(const P*pr,int np,const M*ms,int W,int H,float x0,float y0,float px,float zt,float*out,int tx,int ty,int TS,float bounce){
 int*id=malloc(sizeof(int)*np);int n=0;float X0=x0+tx*px-14,X1=x0+(tx+TS)*px+14,Y1=y0-ty*px+14,Y0=y0-(ty+TS)*px-14;
 for(int i=0;i<np;i++){const P*q=pr+i;float a0,a1,b0,b1;if(q->type==1||q->type==4){float r=fmaxf(q->b[0],fmaxf(q->b[1],q->b[2]))*1.42f;a0=q->a[0]-r;a1=q->a[0]+r;b0=q->a[1]-r;b1=q->a[1]+r;}
  else if(q->type==2){a0=fminf(q->a[0],fminf(q->b[0],q->ra));a1=fmaxf(q->a[0],fmaxf(q->b[0],q->ra));b0=fminf(q->a[1],fminf(q->b[1],q->rb));b1=fmaxf(q->a[1],fmaxf(q->b[1],q->rb));}
  else{float r=q->type==3?q->ra*1.3f:fmaxf(q->ra,q->rb);a0=fminf(q->a[0],q->b[0])-r;a1=fmaxf(q->a[0],q->b[0])+r;b0=fminf(q->a[1],q->b[1])-r;b1=fmaxf(q->a[1],q->b[1])+r;}
  if(a1>X0&&a0<X1&&b1>Y0&&b0<Y1)id[n++]=i;}
 S s={pr,id,n,ms,0};if(!n){free(id);return;}
 float L[3]={-.50f,.70f,.52f};float ll=sqrtf(dot(L,L));for(int i=0;i<3;i++)L[i]/=ll;
 for(int y=ty;y<ty+TS&&y<H;y++)for(int x=tx;x<tx+TS&&x<W;x++){
  float p[3]={x0+(x+.5f)*px,y0-(y+.5f)*px,zt};int m;float tt,d=0;int hit=0;
  for(int i=0;i<150;i++){d=map(&s,p,&m,&tt);if(d<.05f){hit=1;break;}p[2]-=fminf(fmaxf(d*.62f,.05f),18);if(p[2]<-60)break;}
  if(!hit||m<0)continue;
  float e=.35f,n[3];int mm;float t2;float q[3];for(int i=0;i<3;i++){memcpy(q,p,12);q[i]+=e;float u=map(&s,q,&mm,&t2);q[i]-=2*e;n[i]=u-map(&s,q,&mm,&t2);}float nl=sqrtf(dot(n,n))+1e-6f;for(int i=0;i<3;i++)n[i]/=nl;
  float ao=0,w=.5f;for(int i=1;i<=4;i++){float h=.9f*i;for(int j=0;j<3;j++)q[j]=p[j]+n[j]*h;float u=map(&s,q,&mm,&t2);ao+=(h-u)*w;w*=.62f;}ao=cl(1-ao*.38f,0,1);
  float sh=1;float t=1.2f;for(int i=0;i<16&&t<26;i++){for(int j=0;j<3;j++)q[j]=p[j]+L[j]*t+n[j]*.5f;float u=map(&s,q,&mm,&t2);sh=fminf(sh,6*u/t);if(sh<0.02f)break;t+=fmaxf(u,.8f);}sh=cl(sh,0,1);
  float nd=fmaxf(0,dot(n,L)),R[3]={2*nd*n[0]-L[0],2*nd*n[1]-L[1],2*nd*n[2]-L[2]};float sp=powf(fmaxf(R[2],0),14);float rim=powf(1-fmaxf(n[2],0),2.2f)*fmaxf(0,n[0]*.7f-n[1]*.25f+.15f);
  float*o=out+(y*W+x)*6;o[0]=1;o[1]=m;o[2]=nd*(.25f+.75f*sh);o[3]=ao;o[4]=p[2];o[5]=sp*sh+ (float)0;((float*)o)[5]=sp*sh;o[3]=ao;o[1]=m;
  // rim is packed with the parameter
  o[2]+=rim*.35f*ao; if(ms[m].kind==1)o[2]=1-cl(n[2],0,1);}
 free(id);}
void render(const P*pr,int np,const M*ms,int W,int H,float x0,float y0,float px,float zt,float*out){for(int ty=0;ty<H;ty+=24)for(int tx=0;tx<W;tx+=24)ortho_tile(pr,np,ms,W,H,x0,y0,px,zt,out,tx,ty,24,0);}
