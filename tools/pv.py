import sys;from lib import *;import t3
from concurrent.futures import ProcessPoolExecutor as PE
def f(n):
    try:return np.asarray(t3.studio(n,480,400,zoom=1.0)),n,quads(build(n)),quads(build(n,2))
    except Exception as ex:
        import traceback;traceback.print_exc();return np.zeros((400,480,3),np.uint8),n,0,0
if __name__=='__main__':
    L=sys.argv[2:];O=[];
    with PE(2) as p:
        for a,n,q,q2 in p.map(f,L):
            a=a[...,:3].copy();cv2.putText(a,f'{n} {q}/{q2}',(8,20),0,.55,(255,255,255),1);O.append(a);print(n,q,q2)
    while len(O)%4:O.append(O[0]*0)
    Image.fromarray(np.vstack([np.hstack(O[i:i+4]) for i in range(0,len(O),4)])).save(sys.argv[1])
