"""Walls as they look in the game: tiled, lit from a lamp, faces of a corner shaded like Minecraft does."""
import numpy as np,sys
from PIL import Image
import blk;T=blk.A_
def tile(n,w,h):q=np.asarray(Image.open(T+n+'.png').convert('RGB'));return np.tile(q,(h,w,1)).astype(float)
def room(rock,brick,pil,floor,lamp,S=5):
    a=tile(brick,4,4);a[48:]=tile(rock,4,1);a[:, :16]=tile(pil,1,4);a[16:32,48:64]=tile(lamp,1,1);b=tile(floor,4,1)*1.
    y,x=np.mgrid[0:80,0:64];l=.52+.62*np.exp(-np.hypot(x-56,y-24)/26);I=np.vstack([a*.8,b])*l[...,None]+np.array([6,5,9.]);return np.asarray(Image.fromarray(I.clip(0,255).astype(np.uint8)).resize((64*S,80*S),0))
if __name__=='__main__':
    R=[('cinder_rock','cinder_bricks','cinder_pillar','ember_moss_top','ember_lamp'),('geode_rock','geode_bricks','geode_pillar','crystal_moss_top','prism_lamp'),('fossil_rock','fossil_bricks','fossil_pillar','ossuary_sand','marrow_lamp'),('mire_rock','mire_bricks','mire_pillar','mire_moss_top','mire_lamp'),('silkstone','silkstone_bricks','silk_pillar','web_grass_top','silk_lamp')]
    Image.fromarray(np.hstack([room(*r) for r in R])).save('/tmp/room.png')
