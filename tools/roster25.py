"""2.5: who of the new ones goes into the game: final id, where it is drawn, how big."""
import sizes41,lords27,lords27k,lords27r,lords27h,lords27q,lords43,lords45,giant42,convict32,skel38,skel39,king40,lords46,lords47,lords48
from beasts import MOB
skel38.PICK=4
WHO=dict(
 mutantzombie=('zq2',convict32.q6,12.5),mutantskeleton=('zs1',king40.skeleton2,13.5),skeletonking=('zs2',king40.king,17.5),
 mutantcreeper=('mutcreeper46',lords46.creeper46,12),creeperking=('creeperking46',lords46.creeperking46,16.5),
 mutantender=('mutender46',lords46.ender46,15),enderking=('enderking46',lords46.enderking46,19),
 mutantraider=('mutraider46',lords46.raider46,13),
 wyrm=('knightC',lords27k.k3,20),greatknight=('sunknight27',lords45.knight45,16.5),stockgiant=('stockgiant',giant42.giant,12),
 scarablord=('scarablord27',lords27r.scarab4,16),goldface=('idol27',lords45.idol45,15.5),towerkeeper=('starkeeper27',lords43.keeper43,16),
 goblinshaman=('goblinshaman27',lords43.goblin43,9.5),dreamflower=('dreamflower27',lords43.flower43,15),
 snowape=('snowape27',lords27r.ape4,13),hollowsnowman=('hollowsnowman27',lords43.snowman43,12),
 rubycrab=('rubyrose',lords27h.ruby2,8),diamondcrab=('diamondcrab',lords27h.dia2,9.5),goldcrab=('pyritecrab27',lords27q.hoard,9.5),
 mutantblaze=('mutblaze47',lords47.blaze47,12),blazeking=('blazeking47',lords47.blazeking47,17),piglinking=('piglinking47',lords47.piglin47,15.5),satan=('satan47',lords47.satan47,22.5),
 mutantangel=('angel48',lords48.angel48,13),archangel=('archangel48',lords48.archangel48,17),seraph=('seraph48',lords48.seraph48,18),skylord=('skylord48',lords48.skylord48,21.6),
 abysslord=('cthulhu48',lords48.cthulhu48,21),islekaiju=('deepkaiju48',lords48.deep48,19),enddragon=('enddragon48',lords48.dragon48,17))
def make(n):
    k,f,tall=WHO[n];f();MOB[n]=m=MOB[k];return m,tall/sizes41.raw(k) if hasattr(sizes41,'raw') else tall
if __name__=='__main__':
    for n,(k,f,t) in WHO.items():
        f();m=MOB[k];sizes41.SIZE.pop(k,None);h=sizes41.tall(k);P=m['parts'];print(n,k,'boxes',sum(len(p[4]) for p in P),'raw %.1f size %.2f tw %d'%(h,t/h,m['tw']));print('   ',' '.join(f'{p[0]}<{p[1] or ""}' for p in P)[:900])
