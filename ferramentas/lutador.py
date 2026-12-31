# 9.0: a classe Lutador: luvas de cada elemento, Punhos do Tigre, traje, símbolo, textos e números; usado por porta.py com uma cópia dos nomes. Os modelos estão em samurai.py
import colorsys as _cs
_pc=lambda s:s.replace('%','%%')
def _par(k,a,b,c,d):nvs((k,a,b),(k+'.diz',_pc(c),_pc(d)))
def _tag(t,l):
    p=f'{R}data/minecraft/tags/item/{t}.json';j=json.load(open(p)) if os.path.exists(p) else {'values':[]};j['values']+=[f'{M}:{i}' for i in l if f'{M}:{i}' not in j['values']];os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(j,open(p,'w'),separators=(',',':'))
# ---------- luvas: a força da adaga e mais um pouco, porque a mão que bate é a mesma arma ----------
_L=[l.split() for l in open(R+'armas.txt').read().split('\n') if l.startswith('adaga_')];_nov=[]
for c in _L:
    i=c[0].replace('adaga','luva');e=i.split('_')[1];_nov.append(' '.join([i,str(round(int(c[1])*1.12)),*c[2:]]));a,b=pt[f'item.{M}.{c[0]}'],en[f'item.{M}.{c[0]}']
    item_novo(i,a.replace('Adaga Suprema','Luvas Supremas').replace('Adaga','Luvas'),b.replace('Dagger','Gauntlets'))
    if i.endswith('_2'):w(f'data/{M}/recipe/{i}.json',{'type':'minecraft:smithing_transform','template':IM(c[4]),'base':IM(i[:-2]),'addition':IV('netherite_ingot') if e!='supremo' else IM('essencia'),'result':{'id':f'{M}:{i}','count':1}})
    else:w(f'data/{M}/recipe/{i}.json',{'type':'minecraft:crafting_shaped','category':'equipment','pattern':['GMG','MSM'],'key':{'G':IM(c[4]),'M':IV('netherite_ingot') if e=='supremo' else IV('gold_ingot'),'S':IM('graveto_divino')},'result':{'id':f'{M}:{i}','count':1}})
acresc('armas.txt',*_nov);_ids=[l.split()[0] for l in _nov]
for q in('sword','weapon','sharp_weapon','fire_aspect','durability'):_tag('enchantable/'+q,_ids)
# ---------- Punhos do Tigre: a arma da classe ----------
PUN=['punhos_tigre','punhos_tigre_2','punhos_tigre_3','punhos_tigre_4']
for _i,_d,_s in zip(PUN,(12,16,21,28),('',' II',' III',' IV')):item_novo(_i,'Punhos do Tigre'+_s,'Tiger Fists'+_s);acresc('habilidades.txt',f'item_{_i} {_d} 0 0')
receita('punhos_tigre',['RGR','GSG','L L'],{'R':IM('gema_raio'),'G':IV('gold_ingot'),'S':IM('graveto_divino'),'L':IV('leather')})
receita('punhos_tigre_2',['GDG','DWD','GDG'],{'G':IM('gema_raio'),'D':IV('diamond'),'W':IM('punhos_tigre')})
receita('punhos_tigre_3',['AVA','VWV','AVA'],{'A':IM('gema_astral'),'V':IM('gema_fogo'),'W':IM('punhos_tigre_2')})
receita('punhos_tigre_4',['DED','DWD','DED'],{'D':IM('dragonita'),'E':IM('essencia'),'W':IM('punhos_tigre_3')})
_par('hc.punhos_tigre.0','Garra do Tigre','Tiger Claw','três rasgos à frente, que fazem o inimigo sangrar','three slashes ahead that make the enemy bleed')
_par('hc.punhos_tigre.1','Bote do Tigre','Tiger Pounce','pula em até 5 inimigos, um soco em cada, sem poder ser ferido','leaps at up to 5 enemies, one punch each, untouchable')
acresc('habilidades.txt','punhos_tigre 0 10 3','punhos_tigre 1 28 12')
# ---------- traje ----------
_NO=dict(elmo=('Faixa do Lutador','Fighter Headband'),peitoral=('Quimono do Lutador','Fighter Gi'),calcas=('Hakama do Lutador','Fighter Hakama'),botas=('Sandálias do Lutador','Fighter Sandals'))
_AR=dict(elmo=(3,621,['MGM','M M']),peitoral=(8,900,['M M','MGM','MMM']),calcas=(6,846,['MGM','M M','M M']),botas=(3,729,['G G','M M']))
for _q in _NO:
    _i=f'traje_{_q}_lutador';acresc('armaduras.txt',f"{_i} {_q} lutador 1 1 {_AR[_q][0]} {_AR[_q][1]} rare gema_raio sm_{_i} sm_{_i}");item_novo(_i,*_NO[_q]);receita(_i,_AR[_q][2],{'M':IV('leather'),'G':IM('gema_raio')});_tag(dict(elmo='head',peitoral='chest',calcas='leg',botas='foot')[_q]+'_armor',[_i])
_b=json.load(open(R+'bonus.json'));_b['trajes']['lutador']={'p':{'dano':2},'c':{'critico':3,'desvio':2,'veloz':1}};json.dump(_b,open(R+'bonus.json','w'),separators=(',',':'))
nvs(('traje.lutador','Lutador','Fighter'),('traje.lutador.p',*map(_pc,('+2% de dano','+2% damage'))),('traje.lutador.c',*map(_pc,('+3% de crítico, +2% de desvio, Velocidade','+3% critical, +2% dodge, Speed'))))
# os trajes das outras classes viraram armaduras de samurai
for _k,_a,_b2 in(('elmo_arqueira','Elmo da Arqueira','Archer Helmet'),('peitoral_arqueira','Peitoral da Arqueira','Archer Chestplate'),('elmo_arcano','Elmo do Arcano','Arcanist Helmet'),('peitoral_arcano','Peitoral do Arcano','Arcanist Chestplate'),('elmo_assassino','Elmo do Assassino','Assassin Helmet'),('peitoral_assassino','Peitoral do Assassino','Assassin Chestplate'),('elmo_invocador','Elmo do Invocador','Summoner Helmet')):pt[f'item.{M}.traje_{_k}'],en[f'item.{M}.traje_{_k}']=_a,_b2
# ---------- textos da classe ----------
nvs(('classe.lutador','Lutador','Fighter'),('classe.lutador.resumo','Só com os punhos: socos em sequência, ganchos e nocaute','Fists only: punch combos, uppercuts and knockouts'))
for k,a,b,c,d in(('p0','Punhos em Sequência','Rolling Fists','cada golpe seguido dá 4% de dano, até 40%; parar por 3 s zera','each hit in a row gives 4% damage, up to 40%; stopping for 3 s resets it'),
 ('p1','Corpo Fechado','Hardened Body','recebe 12% menos dano','takes 12% less damage'),
 ('p2','Nocaute','Knockout','o gancho, terceiro soco da sequência, também deixa o inimigo atordoado; chefes perdem equilíbrio','the uppercut, third punch of the combo, also stuns the enemy; bosses lose balance'),
 ('p3','Segundo Fôlego','Second Wind','com menos de 40% da vida, cada golpe cura 2%','below 40% health, each hit heals 2%'),
 ('p4','Punho Veloz','Swift Fist','20% de chance de o soco sair em dobro','20% chance for a punch to land twice')):_par('classe.lutador.'+k,a,b,c,d)
_HA=[('Rajada de Socos','Punch Barrage','doze socos em pouco mais de um segundo, e o último joga longe','twelve punches in just over a second, and the last one sends them flying',15,6),
 ('Soco Meteoro','Meteor Punch','salta e desce com o punho no chão, levantando todos em volta','leaps and lands fist first, lifting everyone around',25,13),
 ('Postura do Tigre','Tiger Stance','por 10 s, bate 30% mais forte e mais rápido, e cada soco cura','for 10 s, hits 30% harder and faster, and each punch heals',30,32),
 ('Punho do Dragão','Dragon Fist','um punho dourado gigante avança 28 blocos e atropela tudo','a giant golden fist charges 28 blocks and runs over everything',75,90),
 ('Gancho Ascendente','Rising Uppercut','levanta quem está na frente e bate de novo no ar','launches those ahead and strikes again in the air',18,9),
 ('Agarrão','Grab','puxa um inimigo a até 14 blocos e o arremessa nos outros; com chefe, quem voa até ele é você','pulls an enemy from up to 14 blocks and throws it at the others; against a boss, you fly to it',35,18)]
for _i,(a,b,c,d,m,s) in enumerate(_HA):_par(f'hc.lutador.{_i}',a,b,c,d);acresc('habilidades.txt',f'lutador {_i} {m} {s}')
nvs(('combo.aereo','Céu de Socos','Sky of Fists'),('combo.aereo.diz','seis socos em quem estiver por perto, sem deixar cair','six punches on whoever is near, never letting them land'),('combo.vulcao','Vulcão','Volcano'),('combo.vulcao.diz','o chão explode em fogo e lança todos para cima','the ground bursts into fire and launches everyone'),
 ('dica.luva.golpe','Batem as duas mãos. O terceiro soco é o gancho: +60% e levanta o inimigo','Both hands strike. The third punch is the uppercut: +60% and lifts the enemy'),('dica.luva.poder','Botão direito: avança com um soco que joga longe (10 de mana)','Right-click: lunge with a punch that sends them flying (10 mana)'),
 ('aviso.outra_mao','A arma da outra mão só bate com: %s','The weapon in your other hand only works for: %s'),('aviso.tl_naocai','Não Cai!','Still Standing!'),('cl.segue','Fica nela até o fim','Keeps it to the end'),
 ('dica.soma','Uma em cada mão: %s de dano por golpe, somando as duas','One in each hand: %s damage per hit, both added up'))
pt[f'{M}.aviso.duas_laminas'],en[f'{M}.aviso.duas_laminas']='Segure uma arma em cada mão','Hold a weapon in each hand'
# ---------- guias ----------
nvs(('guia.duplo','Duas armas','Two weapons'),('guia.duplo.texto',
 'Qualquer classe pode lutar com uma arma em cada mão: espada, katana, adaga, martelo, machado, foice, luva, arma de chefe, e até espada e machado do Minecraft.\nA regra é uma só: a sua classe precisa saber usar as duas. Se a da outra mão não for sua, aparece um aviso e só a primeira bate.\nA outra mão bate logo depois da primeira, com o elemento dela e metade do dano. Para o Guerreiro e o Assassino ela rende mais: 60%, ou 70% com duas espadas nas mãos do Guerreiro.\nCom duas adagas, o dano do golpe é a soma das duas.\nO Guerreiro e o Assassino ainda atacam 25% mais rápido, e a cada 5 golpes sai um corte em X com o dobro do dano.\nCom duas espadas diferentes, o botão direito solta o poder da outra enquanto a primeira recarrega.\nCada uma dessas duas classes tem duas habilidades só para duas armas, nos níveis 5 e 30. Troque entre elas com a tecla G.\nLuvas: um item só veste as duas mãos.',
 'Any class can fight with a weapon in each hand: sword, katana, dagger, hammer, axe, scythe, gauntlets, boss weapon, and even Minecraft swords and axes.\nThere is one rule: your class must know how to use both. If the one in your other hand is not yours, a warning shows up and only the first one strikes.\nThe other hand strikes right after the first, with its own element and half the damage. It does more for the Warrior and the Assassin: 60%, or 70% with two swords in the hands of the Warrior.\nWith two daggers, the damage of a hit is both added up.\nThe Warrior and the Assassin also attack 25% faster, and every 5 hits release a cross slash with double damage.\nWith two different swords, right-click releases the power of the other while the first recharges.\nEach of these two classes has two abilities just for two weapons, at levels 5 and 30. Switch between them with the G key.\nGauntlets: one item covers both hands.'))
_T=f'{M}.guia.classes.texto'
for o,a,b,x in((pt,'3 classes base; no nível 10 ela se divide','4 classes base; no nível 10 o Especialista e o Conjurador se dividem, e o Guerreiro pode se dividir','\nLutador: escolhe no começo, ao lado do Guerreiro, e segue nele até o fim. Usa só luvas: um item veste as duas mãos. A sequência é direto, direto e gancho, e o gancho tira o inimigo do chão. As luvas de cada elemento saem da bancada comum, 2 pedras, 3 barras de ouro e 1 Graveto Divino. O Punho do Titã também serve nele.\nJá tem outra classe? Um Guerreiro vira Lutador, e um Lutador vira Guerreiro, com o Espelho das Almas. Quem é de outra classe pode pegar o Lutador como segunda.'),
 (en,'3 base classes; at level 10 it branches','4 base classes; at level 10 the Specialist and the Conjurer branch, and the Warrior may branch','\nFighter: chosen at the start, next to the Warrior, and kept to the end. Uses only gauntlets: one item covers both hands. The combo is jab, cross and uppercut, and the uppercut takes the enemy off the ground. The gauntlets of each element are made at the crafting table, 2 stones, 3 gold ingots and 1 Divine Stick. The Titan Fist fits too.\nAlready another class? A Warrior becomes a Fighter, and a Fighter becomes a Warrior, with the Soul Mirror. Other classes can take the Fighter as their second.')):
    assert a in o[_T];o[_T]=o[_T].replace(a,b)+x
for o,a,b in((pt,'você começa como Guerreiro, Especialista ou Conjurador','você começa como Guerreiro, Lutador, Especialista ou Conjurador'),(en,'you start as Warrior, Specialist or Conjurer','you start as Warrior, Fighter, Specialist or Conjurer'),(pt,'\nMartelos e escudos: Guerreiro e Guardião.','\nMartelos e escudos: Guerreiro e Guardião.\nLuvas: Lutador.'),(en,'\nHammers and shields: Warrior and Guardian.','\nHammers and shields: Warrior and Guardian.\nGauntlets: Fighter.')):
    assert a in o[_T],a;o[_T]=o[_T].replace(a,b)
# ---------- símbolo ----------
def _simbolo(nome,tom,sat,des,cores):
    k=np.asarray(Image.open(f'{AS}textures/gui/classe_invocador.png').convert('RGBA')).copy()
    for y in range(16):
        for x in range(16):
            if k[y,x,3]:
                h,s,v=_cs.rgb_to_hsv(*(k[y,x,:3]/255.));k[y,x,:3]=[int(c*255) for c in _cs.hsv_to_rgb(tom,min(1,s*sat),v)] if s>.25 else k[y,x,:3]
    fu=[tuple(k[y,x,:3]) for y in range(3,13) for x in range(3,13)];k[3:13,3:13,:3]=max(set(fu),key=fu.count)
    for j,l in enumerate(des):
        for i,c in enumerate(l):
            if c in cores:k[3+j,3+i,:3]=cores[c]
    png(Image.fromarray(k),f'textures/gui/classe_{nome}.png')
_simbolo('lutador',.07,1.,['..........','.wl.wl.wl.','wlmwlmwlm.','wlmwlmwlmd','lmmlmmlmmd','lmmmmmmmmd','dllllllmmd','.dmmmmmmd.','..rrrrrr..','..ggrggr..'],dict(w=(255,236,190),l=(248,186,110),m=(206,130,62),d=(130,70,30),r=(176,44,34),g=(240,196,80)))
