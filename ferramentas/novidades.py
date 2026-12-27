# Conteúdo próprio do mod da 1.5 em diante; usado por porta.py depois de painel.py
def nv(k,a,b):pt[f'{M}.{k}'],en[f'{M}.{k}']=a,b
def nvs(*l):
    for x in l:nv(*x)
def pixel(nome,linhas_,cores):
    """Desenho 16x16 letra por letra; ponto é vazio."""
    im=Image.new('RGBA',(16,16));dy=(16-len(linhas_))//2
    for y,l in enumerate(linhas_):
        dx=(16-len(l))//2
        for x,c in enumerate(l):
            if c not in' .':im.putpixel((x+dx,y+dy),tuple(int(cores[c][i:i+2],16) for i in(0,2,4))+(255,))
    png(im,f'textures/item/{nome}.png')
def item_novo(i,a,b,mao='generated'):
    pt[f'item.{M}.{i}'],en[f'item.{M}.{i}']=a,b
    w(f'assets/{M}/models/item/{i}.json',{'parent':'minecraft:item/'+mao,'textures':{'layer0':f'{M}:item/{i}'}})
def receita(i,pad,key,n=1,nome=None):w(f'data/{M}/recipe/{nome or i}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':pad,'key':key,'result':{'id':f'{M}:{i}','count':n}})
def acresc(f,*l):
    t=open(R+f).read().rstrip('\n')
    open(R+f,'w').write(t+'\n'+'\n'.join(l)+'\n')
IM=lambda i:{'item':f'{M}:{i}'};IV=lambda i:{'item':'minecraft:'+i}
# ---------- 1.5: Pesadelo ----------
item_novo('fragmento_pesadelo','Fragmento de Pesadelo','Nightmare Shard')
pixel('fragmento_pesadelo',['.....kk.....','....kwpk....','....kpvk....','...kwpvdk...','.k.kpvvdk...','kpkkpvrdk.k.','kvdkpvrdkkpk','kvdkvvrdkpdk','.kdkvrvdkvdk','.kvkvrddkvk.','..kkvdddkk..','...kkddkk...','.....kk.....'],dict(k='1a0b26',w='f6d2ff',p='c86bf0',v='8a35c4',d='4c1a78',r='ff3a6a'))
acresc('materiais.txt','fragmento_pesadelo')
item_novo('art_coroa_pesadelo','Coroa do Pesadelo','Nightmare Crown')
pixel('art_coroa_pesadelo',['.k....kk....k.','kpk..kwpk..kpk','kvk..kpvk..kvk','kvvk.kpvk.kvvk','kvvvkkvvkkvvdk','kvrvvvvvvvvrdk','kvvvvvrrvvvvdk','kddvvrwwrvvddk','.kddddrrddddk.','.koyoyooyoyok.','.koooooooooqk.','..kkkkkkkkkk..'],dict(k='1a0b26',w='ffd9e4',p='c86bf0',v='7a2eb0',d='4c1a78',r='ff3a6a',o='d99a2b',y='ffe07a',q='9a6414'))
acresc('artefatos.txt','art_coroa_pesadelo')
_b=json.load(open(R+'bonus.json'));_b['artefatos']['coroa_pesadelo']={'chance':0,'mobs':[],'b':{'dano':15,'danoChefe':20,'critico':6,'matarCura':4},'classe':''};json.dump(_b,open(R+'bonus.json','w'),separators=(',',':'))
nvs(('art.coroa_pesadelo','Feita do medo de quem venceu os chefes no Pesadelo','Made from the fear of bosses beaten on Nightmare'),('art.coroa_pesadelo.onde','Fabrique com 6 Fragmentos de Pesadelo','Craft it with 6 Nightmare Shards'))
receita('art_coroa_pesadelo',['F F','FNF','FEF'],{'F':IM('fragmento_pesadelo'),'N':IV('netherite_ingot'),'E':IM('essencia')})
w(f'data/{M}/recipe/essencia_pesadelo.json',{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[IM('fragmento_pesadelo'),IV('nether_star')],'result':{'id':f'{M}:essencia','count':8}})
nvs(('chefe.pesadelo','%s do Pesadelo','Nightmare %s'),('chefe.pesadelo.sub','Ataques novos, o dobro do saque e Fragmentos de Pesadelo','New attacks, double loot and Nightmare Shards'),('chefe.ultima','%s usa a última força!','%s uses its last strength!'),
 ('aviso.refugio','Corra para o círculo de luz!','Run to the circle of light!'),
 ('op.dif.diz','Só sua: monstros e chefes crescem com o seu nível. No Pesadelo eles aguentam 50%% e batem 30%% a mais, dão 50%% a mais de XP, e os chefes ganham 3 ataques, o dobro do saque e Fragmentos de Pesadelo.','Yours only: monsters and bosses grow with your level. On Nightmare they are 50%% tougher, hit 30%% harder, give 50%% more XP, and bosses gain 3 attacks, double loot and Nightmare Shards.'))
# ---------- 1.5: masmorra ----------
nvs(('ms.especial','Andar especial: %s','Special floor: %s'),('ms.recordes','Recordes deste mundo','Records of this world'),
 ('ms.diz','Vença as ondas de monstros e o chefe no fim de cada andar. Gasta 1 chave, e quem estiver a até 8 blocos entra junto. Do andar 4 em diante há maldições, e a cada 10 andares vem um chefe especial com o grande prêmio. Cair lá dentro não perde itens.','Beat the monster waves and the boss at the end of each floor. Costs 1 key, and anyone within 8 blocks joins. From floor 4 on there are curses, and every 10 floors brings a special boss with the grand prize. Falling inside does not lose items.'),
 ('ms.sair.diz','O andar atual não conta se você sair antes de vencer o chefe.','The current floor does not count if you leave before beating the boss.'),('ms.vindo','O chefe está vindo...','The boss is coming...'))
for k,a,b,c,d in(('veloz','Andar Veloz','Swift Floor','os monstros correm 30% a mais','monsters run 30% faster'),('gigante','Andar dos Gigantes','Giants Floor','menos monstros, porém maiores, com o dobro de vida','fewer but bigger monsters, with twice the health'),('dourada','Andar Dourado','Golden Floor','os prêmios valem o dobro','rewards are doubled'),
 ('explosiva','Andar Explosivo','Explosive Floor','quem cai explode: saia do círculo','the fallen explode: leave the circle'),('escura','Andar Escuro','Dark Floor','a escuridão vai e volta','darkness comes and goes'),('seca','Andar da Seca','Drained Floor','a mana volta pela metade','mana returns at half speed')):
    nv('mal.'+k,a,b);nv(f'mal.{k}.diz',c.replace('%','%%'),d.replace('%','%%'))
for o,x in((pt,'\nA masmorra não tem fim: do andar 4 em diante cada andar tem uma maldição (a dourada é boa) e, a cada 10, um chefe especial guarda o grande prêmio. Os recordes do mundo ficam na aba Masmorra.'),(en,'\nThe dungeon is endless: from floor 4 on each floor has a curse (the golden one is good) and, every 10, a special boss guards the grand prize. World records are shown in the Dungeon tab.')):o[f'{M}.guia.mundo.texto']+=x
# ---------- 1.6: combos ----------
nvs(('cl.combos','Combos (a segunda em até 5 s)','Combos (second within 5 s)'),('combo','Combo: %s','Combo: %s'),('aviso.combo','%s! Agora %s para o combo','%s! Now %s for the combo'),('combo.uniao','União de Classes','Class Union'),('combo.uniao.diz','duas ondas, uma de cada classe','two waves, one from each class'))
for k,a,b,c,d in(('terremoto','Terremoto','Earthquake','onda de 9 blocos que ergue e trava','9-block wave that launches and slows'),('carga','Carga de Guerra','War Charge','golpes de fogo em até 8 inimigos','fire strikes on up to 8 enemies'),
 ('silencio','Morte Silenciosa','Silent Death','4 vezes o dano num só alvo','4 times the damage on a single target'),('rastro','Rastro Sombrio','Shadow Trail','cortes em até 8 e recargas 4 s mais cedo','cuts up to 8 and cooldowns end 4 s sooner'),
 ('estilhaco','Estilhaço','Shatter','o gelo explode em 10 blocos e congela','ice bursts for 10 blocks and freezes'),('tempestade','Tempestade Arcana','Arcane Storm','estrelas caem em até 10 inimigos','stars fall on up to 10 enemies'),
 ('contra','Contra-ataque Sagrado','Holy Counter','onda de luz e 20% de vida para os aliados','wave of light and 20% health for allies'),('julgamento','Julgamento','Judgment','luz do céu em até 10, que enfraquecem','light from the sky on up to 10, weakening them'),
 ('hemorragia','Hemorragia','Hemorrhage','até 8 murcham e você recupera vida','up to 8 wither and you recover health'),('banquete','Banquete','Feast','onda de sangue que devolve 25% da vida','blood wave that returns 25% health'),
 ('tornado','Tornado de Lâminas','Blade Tornado','lâminas caem em até 12 inimigos','blades fall on up to 12 enemies'),('fim','Fim da Linha','End of the Line','puxa todos em volta e explode','pulls everyone around and blasts')):
    nv('combo.'+k,a,b);nv(f'combo.{k}.diz',c.replace('%','%%'),d.replace('%','%%'))
for o,x in((pt,'\nCombos: cada classe tem dois. Use a primeira habilidade e, em até 5 segundos, a segunda. A lista fica na aba Classe. Com duas classes, usar uma habilidade de cada solta a União de Classes.'),(en,'\nCombos: each class has two. Use the first ability and, within 5 seconds, the second. The list is in the Class tab. With two classes, using one ability of each releases the Class Union.')):o[f'{M}.guia.classes.texto']+=x
