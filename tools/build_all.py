"""Everything the mod ships as data and pictures, in the right order."""
import subprocess,sys,time
W='/home/claude/work/v3/'
for s in ('content.py','biomes.py','mkarmor.py','gear3.py','story.py','modern.py','icons.py','dusk.py','kingdom.py','ware.py','flesh.py','grass.py','marvel.py','beyond.py','primeval.py','neo.py','living.py','jewels.py','stands.py','alive.py','titan.py','heaven.py','home.py','wild.py','sea.py','abyss.py','works.py','hunt.py','banner.py','board.py','craft18.py','isles18.py','trophy.py','night19.py','finish.py','guide.py','endings.py','split20.py'):
    t=time.time();r=subprocess.run([sys.executable,'-W','ignore',W+s],cwd=W,capture_output=True,text=True);print(s,r.returncode,round(time.time()-t,1),(r.stdout.strip().split('\n') or [''])[-1][:160],flush=True)
    if r.returncode:print(r.stderr[-1500:]);sys.exit(1)
for s in ('tune24.py','trophy24.py','dye24.py'):subprocess.run([sys.executable,W+s],cwd=W,check=True)
r=subprocess.run([sys.executable,'/home/claude/work/snd/soundlist.py'],capture_output=True,text=True);print('soundlist.py',r.returncode,r.stdout.strip()[-80:],r.stderr[-400:])
