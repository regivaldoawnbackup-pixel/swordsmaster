# 7.4: quatro monarcas novos, o sorteio pago e uma passiva a mais para cada um; usado por porta.py com uma cópia dos nomes, depois de guardioes.py
_pc=lambda s:s.replace('%','%%')
# ---------- os monarcas: nome, resumo, três passivas, a quarta e quatro habilidades ----------
_MO=dict(
aurora=('Monarca da Aurora','Monarch of Dawn','Luz que cura os seus e queima o resto','Light that heals your own and burns the rest',
 (('Primeira Luz','First Light','seus golpes acendem o inimigo e causam 50% a mais em mortos-vivos','your hits light up enemies and deal 50% more to the undead'),('Manhã Eterna','Eternal Morning','você e aliados a até 8 blocos curam 1% da vida por segundo','you and allies within 8 blocks heal 1% health per second'),('Renascer','Rebirth','um golpe fatal cura metade da vida e cega quem está perto, a cada 4 minutos','a fatal blow heals half your health and blinds those near, every 4 minutes')),
 (('Lança Solar','Solar Lance','uma lança de luz atravessa tudo por 26 blocos','a lance of light pierces everything for 26 blocks',20,7),('Asas da Alvorada','Wings of Dawn','você sobe, plana por 5 s e chove luz embaixo','you rise, glide for 5 s and rain light below',35,18),('Círculo do Sol','Sun Circle','por 8 s o chão claro queima inimigos e cura aliados','for 8 s the bright ground burns enemies and heals allies',40,24),('Amanhecer','Daybreak','o sol nasce no campo de batalha: três explosões de luz, cada uma maior','the sun rises over the battlefield: three bursts of light, each larger',80,90))),
mares=('Monarca das Marés','Monarch of the Tides','A onda que nunca para de voltar','The wave that never stops coming back',
 (('Corrente','Current','a cada 4 golpes, uma onda empurra todos à frente','every 4 hits, a wave pushes everyone ahead'),('Pulmão do Mar','Sea Lung','respira e nada como peixe, e recebe 15% menos dano; molhado, 30%','breathes and swims like a fish, and takes 15% less damage; 30% when wet'),('Maré Cheia','High Tide','cada habilidade usada devolve um quarto da mana que gastou','each ability used gives back a quarter of its mana')),
 (('Tridente das Ondas','Wave Trident','três jatos de água abrem à frente','three jets of water open ahead',20,6),('Redemoinho','Whirlpool','um redemoinho puxa e afoga inimigos por 5 s onde você mira','a whirlpool pulls and drowns enemies for 5 s where you aim',35,17),('Tentáculos','Tentacles','oito tentáculos brotam em volta e golpeiam por 8 s','eight tentacles sprout around and strike for 8 s',40,24),('Tsunami','Tsunami','uma parede de água avança 30 blocos e leva tudo','a wall of water advances 30 blocks and takes everything',80,90))),
montanhas=('Monarca das Montanhas','Monarch of the Mountains','Não recua, não cai, não esquece','Does not retreat, does not fall, does not forget',
 (('Peso da Terra','Weight of the Earth','cada golpe tem 20% de chance de abrir o chão e prender o inimigo','each hit has a 20% chance to open the ground and hold the enemy'),('Pele de Rocha','Rock Skin','recebe 25% menos dano e não é empurrado','takes 25% less damage and cannot be pushed'),('Avalanche','Avalanche','quanto mais tempo sem parar de bater, mais forte: até 40% a mais','the longer you keep hitting, the stronger: up to 40% more')),
 (('Punho de Pedra','Stone Fist','um punho sai do chão embaixo do inimigo e o lança longe','a fist rises under the enemy and throws them',20,6),('Muralha Viva','Living Wall','pedras giram em volta por 8 s, seguram golpes e ferem quem encosta','stones circle you for 8 s, holding blows and hurting whoever touches',35,20),('Fenda','Fissure','o chão se abre em linha reta por 20 blocos','the ground opens in a straight line for 20 blocks',40,20),('Queda da Montanha','Fall of the Mountain','uma montanha cai do céu onde você mira','a mountain falls from the sky where you aim',80,90))),
abismo=('Monarca do Abismo','Monarch of the Abyss','O que olha de volta','What looks back',
 (('Olhar Vazio','Empty Gaze','inimigos que olham para você ficam fracos e lentos','enemies looking at you become weak and slow'),('Entre Mundos','Between Worlds','20% de chance de o golpe passar por você sem ferir','20% chance for a hit to pass through you'),('Fome','Hunger','cada inimigo derrotado aumenta seu dano em 4% por 30 s, até 40%','each enemy defeated raises your damage by 4% for 30 s, up to 40%')),
 (('Rasgo','Rift','um corte no vazio que atravessa paredes de inimigos e volta','a cut in the void that goes through enemies and comes back',20,6),('Troca','Swap','troca de lugar com o alvo e deixa uma explosão onde você estava','swaps places with the target and leaves a blast where you were',30,12),('Mil Olhos','Thousand Eyes','olhos se abrem no ar por 8 s e disparam nos inimigos','eyes open in the air for 8 s and fire at enemies',40,24),('Horizonte Negro','Black Horizon','um buraco negro engole tudo por 5 s e explode','a black hole swallows everything for 5 s and explodes',80,90))))
for k,(a,b,c,d,P_,H_) in _MO.items():
    nvs((f'monarca.{k}',a,b),(f'monarca.{k}.resumo',c,d))
    for i,(p,q,x,y) in enumerate(P_):nvs((f'monarca.{k}.p{i}',p,q),(f'monarca.{k}.p{i}.diz',_pc(x),_pc(y)))
    for i,(p,q,x,y,m_,s_) in enumerate(H_):nvs((f'hc.{k}.{i}',p,q),(f'hc.{k}.{i}.diz',_pc(x),_pc(y)));acresc('habilidades.txt',f'{k} {i} {m_} {s_}')
for k,a,b,c,d in(('crepusculo','Exército sem Fim','Endless Army','soldados que caem explodem em sombra e voltam uma vez','soldiers that fall burst into shadow and return once'),('inverno','Coração de Gelo','Heart of Ice','inimigos lentos têm 20% de chance de congelar de vez a cada golpe','slowed enemies have a 20% chance to freeze solid with each hit'),('cinzas','Fênix','Phoenix','abaixo de 30% da vida, você pega fogo sem se ferir e queima todos em volta','below 30% health, you burn without harm and scorch everyone around'),
 ('tempestade','Olho da Tormenta','Eye of the Storm','a cada 5 s em luta, um raio cai no inimigo mais perto','every 5 s in combat, lightning strikes the nearest enemy'),('podridao','Colheita','Harvest','inimigos com veneno ou Wither recebem 30% a mais de dano seu','enemies with poison or Wither take 30% more damage from you'),('lua','Caçador da Noite','Night Hunter','à noite, golpes têm 25% de chance de sair duas vezes','at night, hits have a 25% chance to land twice'),
 ('aurora','Sol do Meio-dia','Midday Sun','de dia e em dimensões sem noite, +25% de dano e +1 coração curado por golpe','by day and in dimensions without night, +25% damage and 1 heart healed per hit'),('mares','Rei do Fundo','King of the Deep','as recargas correm 20% mais rápido, e na chuva ou na água, 40%','cooldowns run 20% faster, 40% in rain or water'),('montanhas','Raiz do Mundo','Root of the World','parado por 1 s, você cura 2% da vida por segundo e devolve 30% do dano','standing still for 1 s, you heal 2% health per second and return 30% of damage'),
 ('abismo','Além do Véu','Beyond the Veil','habilidades têm 20% de chance de sair duas vezes','abilities have a 20% chance to fire twice')):nvs((f'monarca.{k}.p3',a,b),(f'monarca.{k}.p3.diz',_pc(c),_pc(d)))
# ---------- o sorteio: a Coroa Vazia ----------
item_novo('coroa_vazia','Coroa Vazia','Hollow Crown');acresc('materiais.txt','coroa_vazia')
pixel('coroa_vazia',['..k....kk....k..','.kyk..kwyk..kyk.','.kyk..kyok..kyk.','kwyyk.kyok.kyyok','kyvyykkyokkyyvok','kyvpyyyvvyyypvok','kyyppvvppvvppyok','.kyyyypwwpyyyok.','.kwyyyyppyyyyok.','..kyoyoyyoyoyk..','..kgokgokgokgk..','..kyyyyyyyyyok..','...kkkkkkkkkkk..'],dict(k='1c1024',y='d8a83c',w='fff2b0',o='8a5a1c',v='4a2c8a',p='a070ff',g='f4d070'))
receita('coroa_vazia',['JSJ','EOE','BMB'],{'J':IM('joia_4'),'S':IM('fragmento_wither'),'E':IM('essencia'),'O':IV('golden_helmet'),'B':IM('barra_douranio'),'M':IM('moeda_alma')})
nvs(('cl.sem_monarca','A classe Monarca não vem sozinha. Faça uma Coroa Vazia e use a partir do nível 35: ela sorteia se um monarca aceita você. Pode vir ou não. A cada tentativa que falha, a próxima tem mais chance.','The Monarch class does not come by itself. Craft a Hollow Crown and use it from level 35: it draws whether a monarch accepts you. It may come or not. Each failed try raises the chance of the next.'),
 ('cl.sorteio','Chance agora: %s%%','Chance now: %s%%'),('cl.coroa','Usar a Coroa Vazia (%s)','Use the Hollow Crown (%s)'),('cl.coroa.titulo','Tentar a sorte?','Try your luck?'),('cl.coroa.diz','A Coroa Vazia se gasta mesmo que nenhum monarca responda.','The Hollow Crown is spent even if no monarch answers.'),
 ('aviso.coroa_nivel','A Coroa Vazia só responde a partir do nível 35','The Hollow Crown only answers from level 35'),('aviso.coroa_tem','Um monarca já escolheu você','A monarch has already chosen you'),('aviso.coroa_classe','Escolha uma classe primeiro','Choose a class first'),('aviso.sem_coroa','Falta uma Coroa Vazia','You need a Hollow Crown'),
 ('aviso.coroa_gira','Os tronos vazios estão decidindo...','The empty thrones are deciding...'),('aviso.coroa_nao','Nenhum monarca respondeu','No monarch answered'),('aviso.coroa_nao.sub','A próxima tentativa tem %s%% de chance','The next try has a %s%% chance'),
 ('item.coroa_vazia.diz','Sorteia se um dos 10 monarcas aceita você','Draws whether one of the 10 monarchs accepts you'))
nvs(('aviso.vire','O olho está abrindo: vire de costas!','The eye is opening: turn your back!'),('aviso.renasceu','A Aurora trouxe você de volta!','The Dawn brought you back!'),('cl.tronos','Os dez tronos','The ten thrones'),
 ('cl.unica','Depois de escolhida, a base não muda mais. Dentro dela, o Espelho das Almas troca a especialização.','Once chosen, the base does not change. Within it, the Soul Mirror switches the specialization.'),
 ('aviso.classe_fixa','Você já escolheu a sua classe base. O Espelho das Almas troca a especialização.','You already chose your base class. The Soul Mirror switches the specialization.'),
 ('cl.confirma.diz','A classe base não muda depois. Você recebe a arma dela.','The base class does not change later. You receive its weapon.'))
nvs(('passo.classe.como','Aperte %s e abra a aba Classe. A classe base não muda depois.','Press %s and open the Class tab. The base class does not change later.'))
def _guia(o,novas):
    k=f'{M}.guia.classes.texto';L=o[k].split('\n')
    for a,b in novas:
        q=[i for i,l in enumerate(L) if l.startswith(a)];assert len(q)==1,(a,q);L[q[0]]=b
    o[k]='\n'.join(l for l in L if l is not None)
_guia(pt,(('Abra a aba Classe e','Abra a aba Classe e escolha uma das 3 classes base; no nível 10 ela se divide. Cada classe tem 5 passivas, 5 habilidades e uma suprema no nível 40, o Santo Graal. Você recebe a arma dela.'),
 ('Ao escolher a classe','Monarca: não vem pelo nível. A Coroa Vazia, feita por você, sorteia se um dos 10 monarcas aceita você, a partir do nível 35. A primeira tentativa tem 25%% de chance, e cada falha soma 10%% à seguinte, até 75%%. A coroa se gasta sempre.'),
 ('No nível 35, a','Com um monarca, a Chave da Fenda mostra o caminho até o guardião dele. Vença e chegue ao nível 50 para usar os poderes. São quatro habilidades e quatro passivas; a última passiva abre no nível 90.')))
_guia(en,(('Open the Class tab','Open the Class tab and choose one of the 3 base classes; at level 10 it branches. Each class has 5 passives, 5 abilities and an ultimate at level 40, the Holy Grail. You receive its weapon.'),
 ('When choosing a class','Monarch: it does not come with levels. The Hollow Crown, crafted by you, draws whether one of the 10 monarchs accepts you, from level 35. The first try has a 25%% chance, and each failure adds 10%% to the next, up to 75%%. The crown is always spent.'),
 ('At level 35, the','With a monarch, the Rift Key shows the way to its guardian. Win and reach level 50 to use the powers. There are four abilities and four passives; the last passive opens at level 90.')))
# ---------- símbolos dos quatro: a moldura dos outros, em outra cor ----------
import colorsys as _cs
def _simb(nome,tom,sat,des,cores):
    k=np.asarray(Image.open(f'{AS}textures/gui/monarca_inverno.png').convert('RGBA')).copy()
    for y in range(16):
        for x in range(16):
            if k[y,x,3]:
                h,s,v=_cs.rgb_to_hsv(*(k[y,x,:3]/255.));k[y,x,:3]=[int(c*255) for c in _cs.hsv_to_rgb(tom,min(1,s*sat),v)] if s>.25 and .45<h<.72 else k[y,x,:3]
    fu=[tuple(k[y,x,:3]) for y in range(4,12) for x in range(4,12)];k[4:12,4:12,:3]=max(set(fu),key=fu.count)
    for j,l in enumerate(des):
        for i,c in enumerate(l):
            if c in cores:k[4+j,4+i,:3]=cores[c]
    png(Image.fromarray(k),f'textures/gui/monarca_{nome}.png')
_simb('aurora',.1,1.1,['...ww...','.w.ww.w.','..wyyw..','wwyyyyww','wwyyyyww','.oooooo.','rrrrrrrr','.rrrrrr.'],dict(w=(255,246,200),y=(255,206,90),o=(240,140,90),r=(200,80,100)))
_simb('mares',.52,1.1,['...ww...','..wllw..','.wl..lw.','wl....lw','l..ww..l','.wwllww.','wllmmllw','mmm..mmm'],dict(w=(230,255,255),l=(90,220,240),m=(30,120,170)))
_simb('montanhas',.09,.5,['...ww...','..wwww..','..wppw..','.pppppw.','.pppdpp.','pppddppp','ppddddpp','dddddddd'],dict(w=(245,250,255),p=(150,140,122),d=(90,84,74)))
_simb('abismo',.47,1.05,['..tttt..','.twwwwt.','twwkkwwt','twkttkwt','twkttkwt','twwkkwwt','.twwwwt.','..tttt..'],dict(t=(60,220,200),w=(220,248,240),k=(12,14,28)))
