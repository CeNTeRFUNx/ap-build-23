"""2.5: what a lord is worth. spoils/<id>: the prize of the victory, own weapon or ornament among it; spoils/mini and spoils/great: one prize for every piece broken off."""
import json,os
R='/home/claude/work/mod/src/main/resources/';M='arachnophobia_nightmare';D=R+f'data/{M}/loot_table/spoils/'
OWN='''puppeteer web_whip charm_bone_idol|hive venom_repeater charm_ember_core|mirequeen venom_staff charm_pearl_tear|bride blood_staff charm_widow_heart|crow_captain moon_ballista jewel_feather_cloak|emperor venom_sting jewel_dino_bracers|colossus web_greatsword jewel_bear_gloves|ashlich cinder_staff charm_ember_core|chitinknight moon_sabre jewel_ant_belt
mothqueen lunamoth_fan jewel_moth_cloak|noose_captain banner_hook jewel_ant_jaws|reaper void_scythe charm_soul_lantern|skullback web_flail charm_fossil_shell|thousand prism_staff charm_spider_eye|gravewarden venom_glaive jewel_antler_crown|headsman cinder_axe charm_soul_lantern|organist blood_mace charm_moon_locket|axe_captain banner_axe jewel_fang_amulet|cinderbull cinder_maul jewel_ivory_crown
clockmaker cinder_saw charm_moon_locket|butcher cinder_greatsword jewel_bear_gloves|mirrorknight prism_mirror jewel_mantis_ring|voidherald void_staff charm_black_star|abyss prism_lance charm_silk_ring|broodmother web_mortar charm_widow_heart|twin venom_twinblade jewel_raptor_gloves|icegiant winter_glaive jewel_frost_ring|hydra venom_fangs jewel_snake_ring|rottree blood_sickle jewel_antler_crown|boneking blood_wing charm_bone_idol
mantisdragon mantid_katana jewel_mantis_blades|serpentmother serpentine_staff jewel_snake_amulet|antqueen formic_mace jewel_ant_ring|scolomother scolo_spear jewel_scolo_belt|mawking shark_saw jewel_shark_amulet|deadlamp keeper_lamp charm_soul_lantern|swarmqueen formic_shears jewel_ant_jaws|skyqueen lunamoth_staff jewel_moth_amulet|tidelord guardian_harpoon jewel_coral_crown|jungle_king ivory_spear jewel_fang_amulet
pharaoh nile_khopesh jewel_snake_belt|pyremarshal cinder_dragon charm_ember_core|keeper keeper_lamp jewel_pearl_ring|elderpede scolo_chain jewel_scolo_amulet|titanoboa serpentine_bow jewel_snake_ring|leviathan moon_harpoon jewel_manta_cloak|siegebreaker siege_maul jewel_ivory_crown|snow_moose winter_staff jewel_antler_crown|sleeper moon_axe charm_fossil_shell|croc_king nile_trident jewel_croc_belt|tyrant_rex tyrant_cleaver jewel_saurian_crown
wreckback wreck_cutlass jewel_seal_gloves|megalodon mega_blade jewel_mega_belt|chained_king king_flail jewel_bear_gloves|kraken kraken_lash jewel_kraken_bracers|voidmother void_reaper charm_black_star|progenitor night_reaper charm_widow_heart|fateweaver fate_shears charm_silk_ring'''
q=lambda a:f'{M}:{a}'
def it(n,w,c=None,lv=None):
    e={'type':'minecraft:item','name':n if ':' in n else q(n),'weight':w};f=[]
    if c:f.append({'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':c[0],'max':c[1]}})
    if lv:f.append({'function':'minecraft:enchant_with_levels','levels':{'type':'minecraft:uniform','min':lv[0],'max':lv[1]},'options':'#minecraft:on_random_loot'})
    return e|({'functions':f} if f else {})
def wr(n,pools):
    os.makedirs(D,exist_ok=True)
    for p in pools:
        for e in p['entries']:
            a,b=e['name'].split(':')
            if a==M:assert os.path.exists(R+f'assets/{M}/items/{b}.json'),(n,b)
    json.dump({'type':'minecraft:chest','pools':pools},open(D+n+'.json','w'),separators=(',',':'))
gem='moonsilver_ingot arachnite_ingot bloodstone venomite_ingot prismite cinderite_ingot'.split()
wr('mini',[{'rolls':1,'entries':[*[it(g,6,(2,5)) for g in gem],it('minecraft:diamond',10,(2,4)),it('minecraft:golden_apple',10,(1,2)),it('minecraft:book',12,None,(18,28)),it('ichor',10,(2,4)),it('minecraft:experience_bottle',8,(6,14))]}])
wr('great',[{'rolls':2,'entries':[*[it(g,4,(5,10)) for g in gem],it('voidsteel_ingot',12,(1,3)),it('minecraft:netherite_scrap',12,(1,2)),it('minecraft:enchanted_golden_apple',3),it('minecraft:book',16,None,(30,39)),it('royal_chitin',12,(2,5)),it('minecraft:diamond_block',6)]}])
G='mawking deadlamp swarmqueen skyqueen tidelord jungle_king pharaoh pyremarshal keeper elderpede titanoboa leviathan siegebreaker snow_moose sleeper croc_king tyrant_rex wreckback megalodon chained_king kraken voidmother progenitor fateweaver hydra rottree icegiant boneking mantisdragon serpentmother antqueen scolomother abyss broodmother twin'.split()
ids=[]
for l in OWN.replace('\n','|').split('|'):
    n,a,j=l.split();ids.append(n);g=n in G;lv=(28,38) if g else (15,25)
    wr(n,[{'rolls':1,'entries':[it(a,24 if g else 16,None,lv),it(j,20 if g else 14),it('minecraft:book',20,None,lv),*[it(x,5,(3,7) if g else (2,4)) for x in gem]]}])
if __name__=='__main__':
    import sys;sys.path.insert(0,'/tmp');import bal;S={b[0] for b in bal.B};assert set(ids)==S,(S-set(ids),set(ids)-S);assert len(ids)==len(set(ids));print(len(ids),'lords have their spoils')
