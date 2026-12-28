"""Short film of 0.5.0: list of (film, first frame name part, start, frames, title, subtitle)."""
import tour,cv2,subprocess,sys
import numpy as np
T=tour.T
def rng(v,part):
    n=[x.strip() for x in open(T+v+'.txt')];i=[k for k,x in enumerate(n) if part in x];return i[0],len(i)
def go(L,out):
    ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','bgr24','-s','1280x720','-r','60','-i','-','-c:v','libx264','-crf','22','-preset','faster','-pix_fmt','yuv420p',out],stdin=subprocess.PIPE);tot=0
    for v,part,a,n,t,s in L:
        i,m=rng(v,part);n=min(n,m-a);c=cv2.VideoCapture(T+v+'.mp4');c.set(cv2.CAP_PROP_POS_FRAMES,i+a);C=tour.card(t,s);al=C[620:,:,3:]/255;co=C[620:,:,:3][:,:,::-1]
        for f in range(n):
            ok,im=c.read()
            if not ok:break
            k=min(1,f/12,(n-1-f)/10);im[620:]=im[620:]*(1-al*k)+co*al*k;d=min(1,(f+1)/9,(n-f)/9)
            if d<1:im=(im*d).astype(np.uint8)
            ff.stdin.write(im.tobytes());tot+=1
    ff.stdin.close();ff.wait();print(out,round(tot/60,1),'s')
import json
LR=json.load(open('/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/lang/ru_ru.json'));N=lambda k:LR['entity.arachnophobia_nightmare.'+k]
if __name__=='__main__':
    O='/mnt/user-data/outputs/obzor/'
    H=[]
    for h in range(1,5):
        d=[]
        for x in open(T+f'horde_{h}of4.txt'):
            q=x.strip().split('_',1)[1].split('.')[0].rsplit('_',0)[0]
            if q not in d:d.append(q)
        H+=[(h,q) for q in d]
    import re
    H=[(h,re.sub(r'\.png$','',q)) for h,q in H]
    sp=[(f'horde_{h}of4',q,38,62,N(q[5:]),'пауки') for h,q in H if q.endswith('_spider')]
    be=[(f'horde_{h}of4',q,38 if int(q[1:4])<43 else 70,66 if int(q[1:4])<43 else 122,N(q[5:]),'мини-босс' if int(q[1:4])>=43 else 'звери' if int(q[1:4])<31 else 'кошмары') for h,q in H if not q.endswith('_spider')]
    go(sp,O+'0.6.0_pauki.mp4');go(be,O+'0.6.0_moby.mp4')
    go([('halls_1of2','_25',0,216,'Храм с её статуей','большой зал'),('halls_1of2','_28',0,216,'Литейная','большой зал'),('halls_1of2','_27',0,216,'Мавзолей','большой зал'),('halls_2of2','_20',0,216,'Галерея','большой зал'),('halls_2of2','_22',0,216,'Цистерна','большой зал'),('halls_2of2','_23',0,216,'Библиотека','большой зал'),('vast_1of4','_cathedral',0,600,'Собор Молчания','Паутинный мир'),('vast_3of4','_citadel',540,300,'Пепельная цитадель','Тлеющие земли')],O+'0.6.0_danzhi.mp4')
