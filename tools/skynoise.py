
import numpy as np
from heaven import tile,O
from PIL import Image
def go(n=512):
    L=[]
    for i,(f,o) in enumerate(((3,5),(7,5),(15,4),(31,3))):
        a=tile(n,o,f,100+i);b=np.sort(a.ravel());a=np.searchsorted(b,a)/b.size # flat histogram, then softened
        L.append(.5+(a-.5)*.94)
    Image.fromarray((np.dstack(L)*255).astype(np.uint8),'RGBA').save(O+'sky_noise.png')
if __name__=='__main__':go()
