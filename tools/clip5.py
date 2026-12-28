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
D=lambda i,k,t,a=40,n=250:(f'duel_{1+i//4}of2',f'd{i}_{k}',a,n,t,'замах, удар, возврат')
if __name__=='__main__':
    go([D(0,'tarantula','Птицеед'),D(2,'stalker','Следящий'),D(3,'mantis','Богомол-палач'),D(4,'emperor','Скорпион-император'),D(5,'reaper','Жнец'),D(6,'broodmother','Матка'),D(7,'boneking','Костяной Царь'),('halls_3of3','h99_nest',0,330,'Гнездо','набухло, лопнуло')],'/mnt/user-data/outputs/obzor/0.5.0_udary_i_gnezdo.mp4')
    go([('vast_1of4','_cathedral',0,900,'Собор Молчания','Паутинный мир'),('vast_2of4','_well',0,900,'Колодец Матерей','Паутинный мир'),('vast_3of4','_citadel',0,240,'Пепельная цитадель','Тлеющие земли'),('vast_3of4','_citadel',520,320,'Пепельная цитадель','Тлеющие земли'),('vast_4of4','_titan',0,930,'Кости Титана','Тлеющие земли'),('halls_1of3','h00_',0,216,'Галерея','катакомбы'),('halls_1of3','h01_',0,216,'Провал','логово паутины'),('halls_1of3','h02_',0,216,'Цистерна','болотное логово'),('halls_1of3','h03_',0,216,'Круглая библиотека','логово Незера')],'/mnt/user-data/outputs/obzor/0.5.0_danzhi.mp4')
