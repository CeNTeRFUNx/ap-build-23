"""The second look of the mod's own blocks: softer, denser drawing. Goes into a resource pack that is switched on in the menu."""
import sys,os,json,shutil;sys.path.insert(0,'/home/claude/work/v3')
import blk,blk2
P='/home/claude/work/mod/src/main/resources/resourcepacks/modern_blocks/';X=P+'assets/arachnophobia_nightmare/'
def go():
    shutil.rmtree(P,ignore_errors=True);d=X+'textures/block/';os.makedirs(d);main=blk.A_
    old=blk2.__dict__.get('A_');blk.A_=d;blk2.A_=d
    try:blk2.go()
    finally:blk.A_=main;blk2.A_=main
    M='arachnophobia_nightmare:block/'
    for i in(1,2):
        if os.path.exists(d+f'skull_wall{i}.png'):os.makedirs(X+'models/block',exist_ok=True);json.dump({'parent':'minecraft:block/cube_all','textures':{'all':M+f'skull_wall{i}'}},open(X+f'models/block/skull_wall{i}.json','w'))
    os.makedirs(X+'blockstates',exist_ok=True);json.dump({'variants':{'':[{'model':M+'skull_wall','weight':3},{'model':M+'skull_wall1','weight':2},{'model':M+'skull_wall2','weight':2}]}},open(X+'blockstates/skull_wall.json','w'))
    json.dump({'pack':{'pack_format':46,'description':'Arachnophobia: soft blocks'}},open(P+'pack.mcmeta','w'));shutil.copy(main+'../../icon.png',P+'pack.png') if os.path.exists(main+'../../icon.png') else 0
    return len(os.listdir(d))
if __name__=='__main__':print(go())
