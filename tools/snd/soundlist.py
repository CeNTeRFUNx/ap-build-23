"""sounds.json, Sounds.java and subtitles from whatever lies in the sounds folder."""
import os,re,json
R='/home/claude/work/mod/src/main/';M='arachnophobia_nightmare';A=R+f'resources/assets/{M}/'
G={}
for f in sorted(os.listdir(A+'sounds')):
    n=f[:-4];G.setdefault(re.sub(r'\d+$','',n),[]).append(n)
STREAM=('amb_','menu','music_','lullaby')
SUB=[('heavy_lift','Скрипит огромное оружие','A giant weapon creaks'),('heavy_swing','Гудит тяжёлое лезвие','A heavy blade hums'),('heavy_hit','Тяжёлый удар','A heavy blow'),('heavy_slam','Земля трескается','The ground cracks'),('small_idle','Паук стрекочет','Spider chitters'),('large_idle','Крупный паук урчит','Large spider growls'),('haunt_idle','Что-то стонет','Something moans'),('long_idle','Трещат сочленения','Joints rattle'),('wing_idle','Гудят крылья','Wings drone'),('boss_idle','Чудовище дышит','A monster breathes'),('roar_','Рёв','Roar'),('step_','Шаги многих лап','Many feet'),('h_whisper','Шёпот','Whisper'),('h_breath','Кто-то дышит за спиной','Someone breathes behind you'),('h_laugh','Далёкий смех','Distant laughter'),('h_cry','Далёкий плач','Distant crying'),('h_knock','Стук','Knocking'),('h_scratch','Скрежет когтей','Claws scratch'),('h_run','Кто-то бежит по потолку','Something runs on the ceiling'),('h_creak','Скрип','Creaking'),('h_scream','Далёкий крик','Distant scream'),('h_moan','Стон из глубины','A moan from below'),('h_drip','Капает вода','Dripping'),('heart','Сердце колотится','Heart pounds'),('scare','Визг','Shriek'),('web_shoot','Выстрел паутиной','Web shoots'),('splat','Шлепок','Splat'),('thread','Натягивается нить','A thread tightens'),('egg_hatch','Лопается яйцо','An egg cracks'),('burst','Взрыв','Burst'),('slam','Удар о землю','Ground slam'),('charge','Разбег','Charge'),('void_blink','Шаг сквозь пустоту','A step through the void'),('nova','Набирается сила','Power gathers'),('altar','Алтарь пробуждается','The altar wakes'),('pw_','Сила оружия','Weapon power'),('bite','Укус','Bite'),('quest','Задание','Quest')]
J={};ru={};en={}
for g,v in G.items():
    e={'sounds':[]}
    for n in v:
        s={'name':f'{M}:{n}'}
        if n.startswith(STREAM):s['stream']=True
        d=64 if n.startswith(('roar_','boss_death','slam','nova')) else 40 if n.startswith(('boss_','step_colossal','void_blink','charge')) else 32 if n.startswith(('h_','haunt')) else 0
        if d:s['attenuation_distance']=d
        e['sounds'].append(s if len(s)>1 else s['name'])
    q=next(((a,b) for k,a,b in SUB if g.startswith(k)),None)
    if q is None:
        for k,a,b in(('_idle','голос','calls'),('_hurt','ранен','hurts'),('_death','умирает','dies'),('_attack','нападает','attacks')):
            if g.endswith(k):
                sp=g[:-len(k)];q=('Паук '+a if sp in('small','large','haunt','long','wing','boss') else f'Тварь: {a}','Spider '+b if sp in('small','large','haunt','long','wing','boss') else f'{sp.capitalize()} {b}');break
    if q and not g.startswith(STREAM):e['subtitle']=f'subtitles.{M}.{g}';ru[e['subtitle']],en[e['subtitle']]=q
    J[g]=e
json.dump(J,open(A+'sounds.json','w'),indent=1)
names=sorted(J);rows='';line='\t\t'
for n in names:
    if len(line)>150:rows+=line.rstrip()+'\n';line='\t\t'
    line+=f'"{n}", '
rows+=line.rstrip()
open(R+'java/dev/center/arachnophobia/Sounds.java','w').write(f'''package dev.center.arachnophobia;

/** Every sound event of the mod; written by tools/snd/soundlist.py together with sounds.json. */
final class Sounds {{
	private Sounds() {{ }}
	static final String[] ALL = {{
{rows}
	}};
}}
''')
for f,d in(('ru_ru',ru),('en_us',en)):
    p=A+f'lang/{f}.json';o=json.load(open(p,encoding='utf8'));o={k:v for k,v in o.items() if not k.startswith(f'subtitles.{M}.')};o.update(d);json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=1)
print(len(J),'events')
