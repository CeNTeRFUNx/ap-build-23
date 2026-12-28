"""Asks Modrinth for the newest release of every companion mod for Fabric 1.21.4 with everything it requires; writes the launcher index and the list for the test run."""
import json,urllib.request,urllib.parse,sys,os
MC='1.21.4';W=dict(sodium='mc1.21.4-0.6.13-fabric',lithium='mc1.21.4-0.15.3-fabric',iris='1.8.8+1.21.4-fabric') # what the pack already runs on stays
M={'sodium':1,'lithium':1,'iris':1,'ferrite-core':1,'modmenu':1,'immediatelyfast':1,'entityculling':1,'moreculling':1,'modernfix':1,'dynamic-fps':1,'krypton':1,'badoptimizations':1,'rei':1,'jade':1,'appleskin':1,'mouse-tweaks':1,'xaeros-minimap':1,'xaeros-world-map':1,'simple-voice-chat':1,'rescale':1,'essential':0,'essential-commands':1,'inventoryhudplus':1,'o1tyE5vJ':1}
def get(u):
    for k in range(4):
        try:return json.load(urllib.request.urlopen(urllib.request.Request('https://api.modrinth.com/v2/'+u,headers={'User-Agent':'arachnophobia-pack-test'}),timeout=40))
        except Exception as e:err=e
    print('!!',u,err);return []
import re
TOP={'xaeros-minimap':(25,3,2),'xaeros-world-map':(1,40,2)} # from here on they want a library that Modrinth does not name
def num(v):return tuple(map(int,re.search(r'(\d+)\.(\d+)\.(\d+)',v.replace('fabric-1.21.4-','').replace('_Fabric_1.21.4','')).groups()))
Q=urllib.parse.quote;F=[];L=[];seen=set();T=[]
def add(slug,must,want=None,vid=None):
    pr=get('project/'+slug)
    if not pr or pr['id'] in seen:return
    v=get(f'project/{slug}/version?loaders={Q(json.dumps(["fabric"]))}&game_versions={Q(json.dumps([MC]))}')
    if not v:T.append(f'NONE {slug}');return
    if slug in TOP:v=[x for x in v if num(x['version_number'])<TOP[slug]]
    c=[x for x in v if x['version_number']==want] or [x for x in v if x['version_type']=='release'] or v;x=c[0];f=next((f for f in x['files'] if f['primary']),x['files'][0]);seen.add(pr['id'])
    s=lambda k:'unsupported' if pr[k]=='unsupported' else 'required' if must else 'optional'
    F.append(dict(path='mods/'+f['filename'],hashes=dict(sha1=f['hashes']['sha1'],sha512=f['hashes']['sha512']),env=dict(client='required' if must else 'optional',server=s('server_side')),downloads=[f['url']],fileSize=f['size']))
    T.append(f"{slug} | {pr['title']} | {x['version_number']} | {x['version_type']} | {x['date_published'][:10]} | {pr['license']['id']} | {f['filename']} | {f['size']}")
    if (must or len(sys.argv)>2) and slug!='fabric-api':L.append(f"{pr['id']}:{x['id']}")
    for d in x['dependencies']:
        if d['dependency_type']=='required' and d['project_id'] not in seen:add(d['project_id'],must)
add('fabric-api',1,'0.119.4+1.21.4')
for k,m in M.items():add(k,m,W.get(k))
json.dump(dict(formatVersion=1,game='minecraft',versionId='1.20.0',name='Arachnophobia 1.21.4',summary='Arachnophobia with companions',files=F,dependencies={'minecraft':MC,'fabric-loader':sys.argv[1]}),open('modpack.json','w'),indent=1)
open('modpack.txt','w').write('\n'.join(L));open('modpack.log','w').write('\n'.join(T));print('\n'.join(T))
