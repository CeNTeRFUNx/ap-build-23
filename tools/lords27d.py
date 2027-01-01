"""2.5: the three knights under the new brush, and the picture of everybody."""
from lords27c import *
from lords27c import ALL
import lords27,lords27b,lords27c,circle26
KN=dict(grandmaster=('Магистр Павшего ордена',circle26.master,-28),guardcaptain=('Капитан Королевской гвардии',circle26.captain,-28),cursedpaladin=('Проклятый паладин',circle26.paladin,-28))
RAMP=dict(drk_='z_shro',irn_='z_iron',gld_='z_gold',snw_='z_snow',rst_='z_rust',ill_='z_skin',bone='z_bone',wine='z_blud',lth_='z_wood',ghost='z_ghos',gore='z_lava',azure='z_ice',ban_='z_coal',purple='z_arca',whb_='z_bone')
def knight(n):
    def go():
        KN[n][1]();m=MOB[n]
        for p in m['parts']:
            for b in p[4]:
                k=b.get('N');c=b['r']
                if k in('metal','skin','bone','cloth'):
                    for q in('rust','rim','sp2','g','gm'):b.pop(q,None)
                    b['N']='paint';b['gy']=(.55,-.75) if b['b'][4]>2 else (.2,-.2);b['e']=.5 if k=='metal' else 0
                if k=='glow':b['t']=min(b['t'],4)
                b['r']=RAMP.get(c,c)
                if n!='guardcaptain' and c=='drk_':b['r']='z_coal';b['t']-=.2
                if c=='rst_':b['t']-=1.1
    return go
ALL.update({n:(v[0],knight(n),v[2]) for n,v in KN.items()})
W=dict(graveking=('Король могил',lords27.grave,-30),volcanocrab=('Краб-вулкан',lords27.volcano,-34),tombdevourer=('Пожиратель гробниц',lords27.tomb,-36),prisongiant=('Великан в колодках',lords27b.prison,-30),brokenidol=('Расколотый идол',lords27b.idol,-28),nightbeast=('Зверь Долгой ночи',lords27b.beast,-38),hollowsnowman=('Снеговик, которого никто не лепил',lords27b.snow,-28),villageooze=('Топь, съевшая деревню',lords27b.ooze,-30));ALL.update(W)
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=3,Z=900)
