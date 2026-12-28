"""1.17: the board in the square and its sheets, outposts that change hands, what comes to the house at night: words, lists, one picture, one recipe."""
import works
from works import *
from PIL import ImageDraw
import random
T=AB.T;T.clear()
def picture():
    r=random.Random(5);I=Image.new('RGBA',(512,256));d=ImageDraw.Draw(I);W,H=316,190
    wood=['#3a2616','#452d1a','#4e341e','#593c23']
    d.rectangle((0,0,W-1,H-1),fill='#160d07')
    for i,y in enumerate(range(8,H-8,22)):
        c=wood[(i*3)%4];d.rectangle((8,y,W-9,min(H-9,y+21)),fill=c)
        for _ in range(26):x=r.randrange(10,W-40);q=r.randrange(y+2,min(H-10,y+20));d.line((x,q,x+r.randrange(6,34),q),fill=wood[(i*3+r.choice((1,3)))%4])
        d.line((8,y,W-9,y),fill='#6b4a2c');d.line((8,min(H-9,y+21),W-9,min(H-9,y+21)),fill='#20130a')
        for x in(13,W-15):d.rectangle((x,y+9,x+2,y+11),fill='#8d8478');d.point((x,y+9),fill='#cfc6b4')
    for a,b,c in((0,7,'#5d4027'),(2,5,'#7a5634')):
        for k in range(a,b):d.rectangle((k,k,W-1-k,H-1-k),outline=c)
    d.rectangle((0,0,W-1,H-1),outline='#160d07');d.rectangle((7,7,W-8,H-8),outline='#1d1109')
    for i,(x,y) in enumerate(((17,17),(114,24),(211,14))):
        w,h=88,118;d.rectangle((x+3,y+4,x+w+2,y+h+3),fill='#1d1109');P=['#d9c596','#e2d0a4','#cfba88'][i];d.rectangle((x,y,x+w-1,y+h-1),fill=P)
        for _ in range(170):q=(x+r.randrange(w),y+r.randrange(h));d.point(q,fill=r.choice(('#c7b07c','#ecdcb4','#bda570')))
        for _ in range(3):a,b=x+r.randrange(6,w-20),y+r.randrange(30,h-20);d.ellipse((a,b,a+14,b+11),outline='#c4ab76')
        for k in range(0,w,1):
            if r.random()<.35:d.point((x+k,y+h-1),fill='#1d1109')
            if r.random()<.16:d.point((x+k,y),fill='#1d1109')
        d.rectangle((x,y,x+w-1,y+h-1),outline='#a98f5c');d.line((x+8,y+20,x+w-9,y+20),fill='#a98f5c');d.line((x+8,y+h-24,x+w-9,y+h-24),fill='#b9a06c')
        X=x+w//2;d.rectangle((X-2,y+1,X+2,y+5),fill='#7d1414');d.rectangle((X-1,y+1,X+1,y+3),fill='#c23a2e');d.point((X-1,y+1),fill='#f0a08c')
    d.rectangle((13,144,W-14,183),fill='#24160c');d.rectangle((13,144,W-14,183),outline='#6b4a2c')
    I.save(A+'textures/gui/notices.png')
def lists():
    J(D+'tags/worldgen/structure/towns.json',{'values':[N(x) for x in('hamlet','cattown','oasis','longhouses','croft','camp','lodge','burrows','burgh','bazaar')if os.path.exists(D+f'worldgen/structure/{x}.json')]})
    J(D+'tags/worldgen/structure/outposts.json',{'values':[N(x) for x in('tollgate','stockade','gallowsyard','rookery','slagworks')]})
    J(D+'recipe/notice_board.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':['PPP','LLL','S S'],'key':{'P':'minecraft:paper','L':'#minecraft:planks','S':'minecraft:stick'},'result':{'id':N('notice_board'),'count':1}})
def words_():
    t=lambda k,r,e:nm(k.replace('@',M),r,e)
    for k,r,e in(('captain','Убей капитана Чёрного знамени','Kill a captain of the Black Banner'),('rescue','Найди паучье гнездо, перебей сторожей и освободи пленника','Find the spider nest, kill the guards and free the captive'),('escort','Доведи кочевника до места живым. Он идёт за тобой','Bring the nomad there alive. He follows you'),('deliver','Отнеси весть в другую деревню','Carry word to another village'),
        ('failed','Кочевник мёртв. Задание провалено','The nomad is dead. The errand has failed'),('busy','Где-то уже висит пленник. Сначала найди его','A captive is hanging somewhere already. Find him first'),('nowhere','Рядом такого места нет','There is no such place near here'),('ambush','Засада! Береги кочевника','An ambush! Guard the nomad'),('way','%s: %s м, %s','%s: %s m, %s'),
        ('goal.k','Застава','Outpost'),('goal.e','Привал кочевника','The nomad\'s camp'),('goal.d','Деревня','Village'),('goal.nest','Гнездо','Nest')):t('task.@.'+k,r,e)
    for k,r,e in(('head.k','ОХОТА','HUNT'),('head.b','НУЖДА','WANTED'),('head.c','ГОЛОВА','A HEAD'),('head.r','ПРОПАЛ','MISSING'),('head.e','ПРОВОЖАТЫЙ','ESCORT'),('head.d','ВЕСТЬ','WORD'),('text.k','%s','%s'),('text.b','%s','%s'),('text.c','Капитан Чёрного знамени сидит на заставе. Нам он там не нужен.','A captain of the Black Banner sits in an outpost. We would rather he did not.'),('text.r','Ушёл в лес и не вернулся. Там, где он пропал, всё в паутине.','He went into the woods and never came back. There are webs where he was last seen.'),('text.e','Проводи кочевника. По дороге будут ждать, и не друзья.','Walk with the nomad. Somebody will be waiting on the road, and no friends.'),('text.d','Отнеси весть соседям. Дорога длинная, ночевать под крышей.','Carry word to our neighbours. A long road. Sleep under a roof.'),('choose','Нажми на листок, чтобы взяться','Press a sheet to take it on'),('hand','Сдать','Hand in'),('drop','Бросить','Give up')):t('notice.@.'+k,r,e)
    for k,r,e in(('board_empty','Рядом никто не живёт. Некому писать','Nobody lives near. There is nobody to write'),('board_foe','Листки сорвали, как только тебя увидели','They tore the notes down when they saw you'),('stolen','Ночью закричали. %s: место пустое, нить уходит в лес','Somebody cried out in the night. %s: the place is empty, a thread runs into the woods'),('returned','%s возвращается сам. О том, где был, молчит','%s is back, and will not say where from'),('window','Оно ждало, пока ты уснёшь','It waited until you slept'),('nest.guards','Сторожа ещё живы','The guards are still alive'),('freed','%s свободен и бежит домой','%s is free and runs home')):t('message.@.'+k,r,e)
    for k,r,e in(('taken','Застава наша','The outpost is ours'),('taken.hint','Люди Знамени бежали, пришли свои. Раз в сутки щитоносец из шёлка отдаёт дань. Ночью Знамя может вернуться: если гарнизон погибнет, застава потеряна.','The men of the Banner ran, our own moved in. Once a day a silk guard hands over the tribute. At night the Banner may come back: if the garrison dies, the outpost is lost.'),('lost','Гарнизон погиб. Над заставой снова чёрный флаг','The garrison is dead. The black flag flies over the outpost again'),('wait','Дань соберут через %s мин','The tribute will be ready in %s min'),('tribute','Дань с дороги','The tribute of the road')):t('war.@.'+k,r,e)
if __name__=='__main__':
    picture();lists();words_();home.T.clear();home.T.update(T);home.words();print('board ok',len(T))
