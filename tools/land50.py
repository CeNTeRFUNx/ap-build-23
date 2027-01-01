"""One grid for everything that stands on the land, so that no place is ever born inside another. Run after every other generator."""
import json,os
P='/home/claude/work/mod/src/main/resources/data/arachnophobia_nightmare/worldgen/structure_set/' if os.path.exists('/home/claude/work/mod/src') else 'src/main/resources/data/arachnophobia_nightmare/worldgen/structure_set/'
N='arachnophobia_nightmare:'
def rd(n):return json.load(open(P+n+'.json'))
def wr(n,d):json.dump(d,open(P+n+'.json','w'),separators=(',',':'))
def merge(into,w,place):
    d=rd(into);have={e['structure'] for e in d['structures']}
    for n,k in w.items():
        if not os.path.exists(P+n+'.json'):continue
        for e in rd(n)['structures']:
            if e['structure'] not in have:d['structures'].append({'structure':e['structure'],'weight':k})
        os.remove(P+n+'.json')
    d['placement'].update(place);wr(into,d);return d
# the farthest two places reach towards each other is 170 blocks, aprons included: 11 chunks apart at the least
d=merge('hamlets',dict(courts=9,small_courts=9,wild_courts=5,outposts=4,black_keep=2,realms=10),dict(spacing=15,separation=10))
merge('ember_catacombs',dict(hell_courts=1),dict(spacing=17,separation=10))
merge('void_halls',dict(end_courts=2),dict(spacing=16,separation=9))
c=rd('catacombs');c['placement'].update(spacing=20,separation=11,exclusion_zone={'other_set':N+'hamlets','chunk_count':5});wr('catacombs',c)
sets={f[:-5] for f in os.listdir(P)};seen=[]
for s in sorted(sets):
    q=rd(s);seen+=[e['structure'] for e in q['structures']];x=q['placement'].get('exclusion_zone')
    assert not x or not x['other_set'].startswith(N) or x['other_set'][len(N):] in sets,(s,x)
assert len(seen)==len(set(seen));print(len(d['structures']),'places on one grid',len(seen))
