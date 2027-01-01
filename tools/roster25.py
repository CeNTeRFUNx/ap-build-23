"""2.5: who of the new ones goes into the game: final id, where it is drawn, how big."""
import sizes41,lords27,lords27k,lords27r,lords27h,lords27q,lords43,lords45,giant42,convict32,skel38,skel39,king40,lords46,lords47,lords48
from beasts import MOB
skel38.PICK=4
WHO=dict(
 mutantzombie=('zq2',convict32.q6,9.0),mutantskeleton=('zs1',king40.skeleton2,10.5),skeletonking=('zs2',king40.king,14),
 mutantcreeper=('mutcreeper46',lords46.creeper46,9.5),creeperking=('creeperking46',lords46.creeperking46,13),
 mutantender=('mutender46',lords46.ender46,11),enderking=('enderking46',lords46.enderking46,14.5),
 mutantraider=('mutraider46',lords46.raider46,9),
 wyrm=('knightC',lords27k.k3,16),greatknight=('sunknight27',lords45.knight45,13.5),stockgiant=('stockgiant',giant42.giant,9.4),
 scarablord=('scarablord27',lords27r.scarab4,13.5),goldface=('idol27',lords45.idol45,12.5),towerkeeper=('starkeeper27',lords43.keeper43,13),
 goblinshaman=('goblinshaman27',lords43.goblin43,7.5),dreamflower=('dreamflower27',lords43.flower43,12.5),
 snowape=('snowape27',lords27r.ape4,9.6),hollowsnowman=('hollowsnowman27',lords43.snowman43,9.7),
 rubycrab=('rubyrose',lords27h.ruby2,6.0),diamondcrab=('diamondcrab',lords27h.dia2,7.3),goldcrab=('pyritecrab27',lords27q.hoard,7.2),
 mutantblaze=('mutblaze47',lords47.blaze47,9),blazeking=('blazeking47',lords47.blazeking47,13),piglinking=('piglinking47',lords47.piglin47,11),satan=('satan47',lords47.satan47,18),
 mutantangel=('angel48',lords48.angel48,9),archangel=('archangel48',lords48.archangel48,12.5),seraph=('seraph48',lords48.seraph48,14),skylord=('skylord48',lords48.skylord48,18),
 abysslord=('cthulhu48',lords48.cthulhu48,17),islekaiju=('deepkaiju48',lords48.deep48,15),enddragon=('enddragon48',lords48.dragon48,13))
def make(n):
    k,f,tall=WHO[n];f();MOB[n]=m=MOB[k];return m,tall/sizes41.raw(k) if hasattr(sizes41,'raw') else tall
if __name__=='__main__':
    for n,(k,f,t) in WHO.items():
        f();m=MOB[k];sizes41.SIZE.pop(k,None);h=sizes41.tall(k);P=m['parts'];print(n,k,'boxes',sum(len(p[4]) for p in P),'raw %.1f size %.2f tw %d'%(h,t/h,m['tw']));print('   ',' '.join(f'{p[0]}<{p[1] or ""}' for p in P)[:900])
