"""1.19: words and leavings of the mimicker, the house that was not there and the last night."""
import works
from works import *
T=AB.T;T.clear()
t=lambda k,r,e:nm(k.replace('@',M),r,e)
def words_():
    t('falseface.@.somebody','Знакомый голос','A voice you know');t('falseface.@.say','%s: «%s»','%s: "%s"');t('falseface.@.not','Это не %s','That is not %s');t('falseface.@.dead','Под кафтаном никого не было','There was nobody under the coat')
    for i,(r,e) in enumerate((('%s, иди сюда','%s, come here'),('%s, я тут, в темноте','%s, I am here, in the dark'),('Помоги. Я ногу подвернул','Help. I have turned my ankle'),('Почему ты не подходишь, %s?','Why do you not come, %s?'),('Я нашёл твою дверь','I found your door'),('Тут светлее, чем кажется','It is lighter here than it looks'),('%s, не бери факел','%s, leave the torch'),('Подойди. Я не могу обернуться','Come. I cannot turn round'),('Это я. Это же я','It is me. It is only me'),('Ты всегда приходил, когда я звал','You always came when I called'))):t(f'falseface.@.line.{i}',r,e)
    t('elsewhere.@.house','Дом за деревьями','A house behind the trees');t('elsewhere.@.home','Это твой дом. Но ты шёл не домой','This is your house. But you were not going home');t('elsewhere.@.long','Дома нет такого коридора','There is no such corridor at home');t('elsewhere.@.you','Это ты','It is you');t('elsewhere.@.warm','Стена тёплая и не поддаётся','The wall is warm and does not give');t('elsewhere.@.almost','почти %s','almost %s')
    t('last_night.@.name','Мать ночи','The Mother of Night');t('omen.@.last_night','ПОСЛЕДНЯЯ НОЧЬ','THE LAST NIGHT');t('omen.@.last_night.hint','Солнце не взойдёт, пока жива Мать ночи. Она ходит на горизонте. Подойди к ней.','The sun will not rise while the Mother of Night lives. She walks on the horizon. Go to her.')
    t('last_night.@.awake','Этой ночью не спят','Nobody sleeps tonight');t('last_night.@.stands','Она остановилась','She has stopped');t('last_night.@.how','По четырём лапам вьются ступени. На каждом колене бьётся жила: руби её. Потом сердце на спине.','Steps wind up four of her legs. On each of those knees beats a vein: cut it. Then the heart on her back.');t('last_night.@.hold','Она вздрагивает! Присядь и держись','She shudders! Crouch and hold on')
    t('last_night.@.shut','Сердце закрыто. Живых жил: %s','The heart is shut. Veins alive: %s');t('last_night.@.vein','Жила перерублена. Осталось: %s','A vein is cut. Left: %s');t('last_night.@.open','Сердце открылось. Оно на спине','The heart is open. It is on her back');t('last_night.@.falls','Мать ночи падает. Светает','The Mother of Night falls. Day is coming')
def loot():
    e_=lambda n,a,b,ch=None:{'rolls':1,'entries':[{'type':'minecraft:item','name':n,'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b}}]}],**({'conditions':[{'condition':'minecraft:random_chance','chance':ch}]} if ch else {})}
    J(D+'loot_table/entities/falseface.json',{'type':'minecraft:entity','pools':[e_('minecraft:emerald',2,6),e_(N('chitin'),1,4),e_(N('ichor'),1,1,.35),e_('minecraft:leather',0,2)]})
if __name__=='__main__':
    words_();loot();home.T.clear();home.T.update(T);home.words();print('night ok',len(T))
