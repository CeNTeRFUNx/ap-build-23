"""Worn armour: Pixel Perfection's netherite set (CC BY-SA 4.0) in our colours with bone or gold trim, spikes and eyes painted on."""
import numpy as np;from PIL import Image
from blk import rec,PP
import sys;sys.path.insert(0,'/home/claude/work/v4');from sculpt import RP
A_='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/entity/equipment/'
def go():
    for k,r,t in(('chitin','chitin','bone'),('royal','royal','gold')):
        for i,d in((1,'humanoid'),(2,'humanoid_leggings')):
            a=np.asarray(Image.open(PP+f'models/armor/netherite_layer_{i}.png').convert('RGBA'));s=a.shape[1]//64;a=np.asarray(Image.fromarray(a).resize((64,32),Image.NEAREST)).astype(float);o=rec(a,RP[r][1:7],0.,g=.85);m=a[...,3]>20;l=a[...,:3].mean(-1);T=RP[t]
            hi=m&(l>np.percentile(l[m],93));o[hi,:3]=T[5]
            if i==1:
                for x,y in((10,12),(13,12),(9,11),(14,11)):o[y,x]=(*RP['gore'][5],255) if o[y,x,3]>0 else o[y,x]
                for x0,x1,y in((20,28,20),(44,48,20),(4,8,26)):o[y,x0:x1,:3]=np.where(m[y,x0:x1,None],T[4],o[y,x0:x1,:3])
                for y in(23,26,29):
                    for x in range(20,28):
                        if m[y,x]:o[y,x,:3]=T[3 if x in(20,27) else 5]
            else:
                for x0,x1,y in((16,40,27),(0,16,21)):o[y,x0:x1,:3]=np.where(m[y,x0:x1,None],T[4],o[y,x0:x1,:3])
            Image.fromarray(o.clip(0,255).astype(np.uint8)).save(A_+f'{d}/{k}.png')
