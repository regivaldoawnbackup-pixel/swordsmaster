# 4.8: encantamentos do mod, cozinha dos monstros e elixires novos; usado por porta.py com uma cópia dos nomes
from PIL import Image as _I
T_,P_,C_,E__,B_,G__=ARTE['T'],ARTE['P'],ARTE['C'],ARTE['E_'],ARTE['B'],ARTE['G']
_tig=lambda sopa,claro:P_('M3 15 H29 C29 24 24 30 16 30 C8 30 3 24 3 15Z','#8a5a33')+P_('M6 24 C9 29 23 29 26 24 C23 31 9 31 6 24Z','#6a3f22')+E__(16,15,13,4.5,'#6a3f22')+E__(16,15,11,3.3,sopa)+E__(13,14.4,4,1.1,claro)
_fras=lambda a,b:B_(13,1,6,4.5,'#a8743f',1)+P_('M12.5 5 H19.5 V11 L26 24 C27 28 25 30.5 22 30.5 H10 C7 30.5 5 28 6 24 L12.5 11Z','#dff0f2')+P_('M10.3 18 H21.7 L24.5 24.5 C25 27.5 24 29 21.5 29 H10.5 C8 29 7 27.5 7.5 24.5Z',a)+P_('M10.3 18 H21.7 L22.6 20 H9.4Z',b)
_carne=lambda x,y:P_(f'M{x-4} {y-3} L{x+2} {y-5} L{x+5} {y} L{x+3} {y+4} L{x-3} {y+4} L{x-5} {y}Z','#8a4422')+P_(f'M{x-3} {y-2} L{x+1} {y-3.5} L{x+2} {y-1} L{x-2} {y+1}Z','#c97a3f')
DES=dict(
espeto_javali=T_('M3 29 L29 3','#b98a5a',2)+_carne(9,23)+_carne(16,16)+_carne(23,9)+C_(12.6,19.4,1.8,'#58a83a')+C_(19.5,12.5,1.8,'#e0482f'),
torta_lunar=P_('M2 17 C5 10 27 10 30 17 L26 27 C22 30 10 30 6 27Z','#c98a45')+E__(16,16,14,6,'#e8b468')+E__(16,15.4,11.5,4.4,'#8f86c9')+P_('M18 11.6 A4.6 3.4 0 1 0 21 17.4 A3.8 2.8 0 0 1 18 11.6Z','#ffe9a8')+T_('M6 20 L8 27 M12 22 L13 29 M20 22 L19 29 M26 20 L24 27','#a06a2e',1.2),
sopa_magma=_tig('#ff7a1c','#ffd24a')+P_('M20 12 L23 11 L24 14 L21 15Z','#3a2430')+P_('M9 14 L11 12.6 L12.6 14.6 L10.5 16Z','#3a2430'),
gelatina_brasa=E__(16,27,13,3.6,'#e6ecf0')+P_('M7 26 C7 16 9 8 16 8 C23 8 25 16 25 26 C21 29 11 29 7 26Z','#ff6a2a')+P_('M10 22 C10 15 12 11 15 10.6 C13 14 12 18 12.6 23Z','#ffc06a')+C_(18,19,2.2,'#ffe14a')+C_(21,24,1.4,'#ffe14a')+C_(16,6,2.6,'#d3172e')+T_('M16 4 C17 2 19 2 20 1','#4a8a2a',1),
caldo_cacador=_tig('#c98a3a','#f0c878')+_carne(19,13)+C_(10.6,14.6,1.7,'#58c8b0')+C_(13.6,16.6,1.3,'#d3305a'),
pao_espantalho=P_('M2 19 C2 11 9 7 16 7 C23 7 30 11 30 19 C30 25 25 26 16 26 C7 26 2 25 2 19Z','#d6a04a')+P_('M5 17 C6 12 10 9.5 16 9.5 C20 9.5 23 10.6 25 12.6 C18 11.6 10 13 5 17Z','#f2cd7a')+P_('M9 15 L13 16 L10 18.6Z M23 15 L19 16 L22 18.6Z','#4a2a12')+T_('M9 21.6 L11.5 20.4 L13.6 22 L16 20.4 L18.4 22 L20.5 20.4 L23 21.6','#4a2a12',1.4),
salada_estelar=_tig('#3f8a4a','#6fc05a')+P_('M8 14 C7 9 11 8 13 13Z M23 14 C25 8 20 7 18 12Z','#7ad06a')+P_('M16 6.5 L17.6 10 L21 10.6 L18.4 13 L19 16.4 L16 14.6 L13 16.4 L13.6 13 L11 10.6 L14.4 10Z','#ffe98a')+C_(9.6,15.4,1.4,'#d86aff')+C_(23,15.6,1.4,'#6ad8ff'),
doce_cristal=T_('M16 18 L16 31','#e8e0d0',2.2)+P_('M16 1 L24 7 L24 16 L16 22 L8 16 L8 7Z','#b45cf0')+P_('M16 1 L16 11 L8 7Z','#e6b8ff')+P_('M16 11 L24 7 L24 16Z','#8a3ac8')+P_('M16 11 L8 16 L16 22Z','#c97af8')+T_('M10.6 26 L21.6 23','#ff8ac0',1.6),
banquete_rei=E__(16,24,15,6,'#d9a93a')+E__(16,22.8,12.6,4.2,'#f7dc83')+_carne(11,19)+P_('M16 21 C16 14 27 14 27 21 C25 24 18 24 16 21Z','#d6a04a')+C_(20,20,1.2,'#8f86c9')+P_('M9 11 L8 3 L12.4 7 L16 1.6 L19.6 7 L24 3 L23 11Z','#ffcf3a')+C_(16,8.4,1.5,'#d3172e')+C_(6,22,1.8,'#58a83a')+C_(25.6,23.6,1.6,'#e0482f'),
elixir_foco=_fras('#3a8cff','#a8d8ff')+P_('M17 19 L12.6 24.6 H15.6 L14.4 28.4 L19.6 22.8 H16.6Z','#ffffff'),
elixir_sombras=_fras('#4a2a7a','#8a5ac8')+P_('M11 24.5 C13 21.6 19 21.6 21 24.5 C19 27.4 13 27.4 11 24.5Z','#e8d8ff')+C_(16,24.5,1.5,'#2a1040'),
elixir_escamas=_fras('#1c9a86','#7ae0c8')+T_('M10 23 C11.500 21.500 13 21.500 14 23 C15 21.500 17 21.500 18 23 C19 21.500 21 21.500 22 23 M12 26.5 C13 25 15 25 16 26.500 C17 25 19 25 20 26.500','#0c5a50',1.1),
elixir_pureza=_fras('#f6f0c8','#ffffff')+P_('M14.8 20.6 H17.2 V23.2 H19.8 V25.6 H17.2 V28 H14.8 V25.6 H12.2 V23.2 H14.8Z','#5ac85a'))
ARTE['desenha'](DES)
# ---------- pratos: comida, saturação, segundos, tigela, bônus ----------
PRATOS=[('espeto_javali','Espeto de Javali','Boar Skewer',8,.8,300,0,dict(dano=10,critico=5),'+10%% de dano; +5%% de crítico','+10%% damage; +5%% critical'),
 ('torta_lunar','Torta Lunar','Lunar Pie',7,.7,480,0,dict(danoNoite=20,visao=1),'Visão noturna; +20%% de dano à noite','Night vision; +20%% damage at night'),
 ('sopa_magma','Sopa de Magma','Magma Soup',8,.8,300,1,dict(semfogo=1,fogo=4),'Fogo não machuca; seus golpes incendeiam por 4 s','Fire does not hurt; your hits burn for 4 s'),
 ('gelatina_brasa','Gelatina de Brasa','Ember Jelly',5,.5,300,0,dict(veloz=1,pulo=1,queda=50),'Velocidade e salto; metade do dano de queda','Speed and jump; half fall damage'),
 ('caldo_cacador','Caldo do Caçador','Hunter\'s Broth',9,1.,480,1,dict(vida=2,regen=.5),'+4 corações; cura aos poucos','+4 hearts; heals over time'),
 ('pao_espantalho','Pão do Espantalho','Scarecrow Bread',7,.6,480,0,dict(xp=25),'+25%% de XP das espadas','+25%% sword XP'),
 ('salada_estelar','Salada Estelar','Star Salad',6,.7,480,1,dict(mana=60,regenMana=2),'+60 de mana; +2 de mana por segundo','+60 mana; +2 mana per second'),
 ('doce_cristal','Doce de Cristal','Crystal Candy',3,.3,300,0,dict(recarga=12,custo=12),'Habilidades 12%% mais rápidas e mais baratas','Abilities 12%% faster and cheaper'),
 ('banquete_rei','Banquete do Rei','King\'s Banquet',18,1.2,600,0,dict(dano=12,defesa=12,vida=2,mana=40,regenMana=1.5),'+12%% de dano; 12%% menos dano recebido; +4 corações; +40 de mana e mana mais rápida','+12%% damage; 12%% less damage taken; +4 hearts; +40 mana and faster mana')]
open(R+'pratos.txt','w').write('\n'.join(f"{i} {n} {s} {t} {v} {','.join(f'{k}={x}' for k,x in b.items())}" for i,_,_,n,s,t,v,b,_,_ in PRATOS)+'\n')
for i,a,b,n,s,t,v,bo,c,d in PRATOS:
    item_novo(i,a,b);nv('item.'+i,c,d);pt[f'effect.{M}.prato_{i}'],en[f'effect.{M}.prato_{i}']=a,b
    _q=_I.open(f'{R}assets/{M}/textures/item/{i}.png').convert('RGBA').resize((18,18),_I.LANCZOS);png(_q,f'textures/mob_effect/prato_{i}.png')
nvs(('prato.dura','Por %s min. Só vale um prato de cada vez.','For %s min. Only one dish works at a time.'),('aviso.prato','%s: valendo por %s min','%s: working for %s min'))
receita('espeto_javali',['  C',' P ','C  '],{'C':IM('carne_javali_assada'),'P':IM('presa_runica')},n=2)
receita('torta_lunar',['PPP','AOT'],{'P':IM('po_lunar'),'A':IV('sugar'),'O':IV('egg'),'T':IV('wheat')},n=2)
receita('sopa_magma',['ECE',' T '],{'E':IM('escama_magma'),'C':IV('carrot'),'T':IV('bowl')})
receita('gelatina_brasa',['GAG','BBB'],{'G':IM('gel_brasa'),'A':IV('sugar'),'B':IV('sweet_berries')},n=2)
receita('caldo_cacador',['CEB',' T '],{'C':IM('carne_javali'),'E':IM('esporo_luz'),'B':IV('beetroot'),'T':IV('bowl')})
receita('pao_espantalho',['PTP','TTT'],{'P':IM('palha_maldita'),'T':IV('wheat')},n=2)
receita('salada_estelar',['MKM',' T '],{'M':IM('membrana_estelar'),'K':IV('beetroot'),'T':IV('bowl')})
receita('doce_cristal',[' L ','AMA',' S '],{'L':IM('lasca_purpur'),'A':IV('amethyst_shard'),'M':IV('honey_bottle'),'S':IV('sugar')},n=2)
receita('banquete_rei',['EDS','TOL','CPC'],{'E':IM('espeto_javali'),'D':IM('doce_cristal'),'S':IM('salada_estelar'),'T':IM('torta_lunar'),'O':IV('golden_apple'),'L':IM('caldo_cacador'),'C':IV('gold_ingot'),'P':IM('pao_espantalho')},n=2)
# ---------- elixires ----------
for i,a,b,c,d in(('elixir_foco','Elixir do Foco','Elixir of Focus','Adianta em 15 s todas as recargas e devolve 60 de mana','All cooldowns 15 s shorter, and gives back 60 mana'),
 ('elixir_sombras','Elixir das Sombras','Elixir of Shadows','Invisível por 20 s; quem estava atrás de você perde o rastro','Invisible for 20 s; whoever was after you loses track'),
 ('elixir_escamas','Elixir das Escamas','Elixir of Scales','Por 5 min: fogo não machuca, respira na água e enxerga no escuro','For 5 min: fire does not hurt, breathe underwater and see in the dark'),
 ('elixir_pureza','Elixir da Pureza','Elixir of Purity','Tira todos os efeitos ruins e cura 5 corações','Removes every bad effect and heals 5 hearts')):
    item_novo(i,a,b);nv('item.'+i,c,d);nv(f'item.{i}.onde','Fabrique, ou ache na masmorra','Craft it, or find it in the dungeon')
for i,m,g in(('foco','poeira_estelar','gema_raio'),('sombras','po_lunar','gema_sombra'),('escamas','escama_magma','gema_agua'),('pureza','esporo_luz','gema_luz')):receita('elixir_'+i,['PGP',' V '],{'P':IM(m),'G':IM(g),'V':IV('glass_bottle')})
# ---------- encantamentos ----------
_tem=lambda q:f'#{M}:enchantable/{q}'
tag_e=lambda n,l:w(f'data/{M}/tags/item/enchantable/{n}.json',{'values':l})
_caj=[f'{M}:{p[:-5]}' for p in sorted(os.listdir(f'{R}assets/{M}/models/item')) if re.fullmatch(r'cajado_[a-z]+(_2)?\.json',p)]
assert len(_caj)==32,len(_caj)
tag_e('golpe',['#minecraft:enchantable/weapon']);tag_e('caca',['#minecraft:enchantable/weapon','#minecraft:enchantable/bow','#minecraft:enchantable/crossbow','#minecraft:enchantable/trident']+_caj)
ENC=[('corte_duplo','Corte Duplo','Double Cut','golpe',3,4,'mainhand',(12,12),'%s%% de chance de um segundo corte, com metade do dano','%s%% chance of a second cut, with half the damage',(8,14,20)),
 ('sede_mana','Sede de Mana','Mana Thirst','golpe',3,5,'mainhand',(8,10),'Cada golpe devolve %s de mana','Each hit gives back %s mana',(2,4,6)),
 ('quebra_postura','Quebra-Postura','Poise Breaker','golpe',3,5,'mainhand',(8,10),'Cada golpe enche mais %s%% da postura do chefe','Each hit fills %s%% more of the boss poise',('0,6','1,2','1,8')),
 ('cacador_chefes','Caçador de Chefes','Boss Hunter','caca',5,4,'mainhand',(5,9),'+%s%% de dano em chefes','+%s%% damage against bosses',(6,12,18,24,30)),
 ('eco','Eco','Echo','golpe',2,2,'mainhand',(16,14),'Um golpe em cada 4 adianta as recargas em %s s','One hit in 4 makes cooldowns %s s shorter',(1,2)),
 ('passo_vento','Passo do Vento','Wind Step','minecraft:foot_armor',3,4,'feet',(10,10),'+%s%% de chance de desviar de um golpe','+%s%% chance to dodge a hit',(3,6,9)),
 ('vigor','Vigor','Vigor','minecraft:chest_armor',3,3,'chest',(12,12),'Cura %s de coração por segundo','Heals %s of a heart per second',('1/8','1/4','3/8')),
 ('mente_clara','Mente Clara','Clear Mind','minecraft:head_armor',3,4,'head',(10,10),'+%s de mana por segundo','+%s mana per second',('0,5','1','1,5')),
 ('escudo_runico','Escudo Rúnico','Runic Shield','minecraft:leg_armor',3,4,'legs',(10,10),'%s%% menos dano de chefes','%s%% less damage from bosses',(5,10,15))]
for k,a,b,q,mx,peso,onde,(b0,pp),c,d,v in ENC:
    w(f'data/{M}/enchantment/{k}.json',{'description':{'translate':f'enchantment.{M}.{k}'},'supported_items':'#minecraft:enchantable/'+q.split(':')[1] if ':' in q else _tem(q),'weight':peso,'max_level':mx,
     'min_cost':{'base':b0,'per_level_above_first':pp},'max_cost':{'base':b0+30,'per_level_above_first':pp},'anvil_cost':2 if mx>2 else 4,'slots':[onde],**({'exclusive_set':'#minecraft:exclusive_set/damage'} if k=='cacador_chefes' else {}),'effects':{}})
    pt[f'enchantment.{M}.{k}'],en[f'enchantment.{M}.{k}']=a,b
    for n,x in enumerate(v,1):nv(f'enc.{k}.{n}',c.replace('%s',str(x),1),d.replace('%s',str(x).replace(',','.'),1))
    pt[f'enchantment.{M}.{k}.desc'],en[f'enchantment.{M}.{k}.desc']=(x.replace('%s','/'.join(str(i) for i in v),1) for x in(c,d)) # lido pelo mod Enchantment Descriptions
w('data/minecraft/tags/enchantment/non_treasure.json',{'values':[f'{M}:{e[0]}' for e in ENC]})
w('data/minecraft/tags/enchantment/exclusive_set/damage.json',{'values':[f'{M}:cacador_chefes']})
# ---------- Pilhagem e Fortuna IV e V: livros no lugar das Runas de Saque (4.9) ----------
for _n in(4,5):os.remove(f'{R}data/{M}/recipe/lenda_runa_{_n}.json')
def livro_enc(nome,pad,key,enc,n):w(f'data/{M}/recipe/{nome}.json',{'type':f'{M}:fusao','pattern':pad,'key':key,'result':{'id':'minecraft:enchanted_book','count':1,'components':{'minecraft:stored_enchantments':{'levels':{enc:n}}}}})
livro_enc('livro_pilhagem_4',['LBL','EKE','LBL'],{'L':IM('laminita'),'B':IV('lapis_block'),'E':IM('essencia'),'K':IV('book')},'minecraft:looting',4)
livro_enc('livro_pilhagem_5',['PSP','SKS','PSP'],{'P':IM('primordita'),'S':IM('soberanita'),'K':IV('book')},'minecraft:looting',5)
livro_enc('livro_fortuna_4',['DGD','EKE','DGD'],{'D':IV('diamond'),'G':IV('emerald_block'),'E':IM('essencia'),'K':IV('book')},'minecraft:fortune',4)
livro_enc('livro_fortuna_5',['RSR','EKE','RSR'],{'R':IM('reinita'),'S':IM('soberanita'),'E':IM('essencia'),'K':IV('book')},'minecraft:fortune',5)
nvs(('aviso.runa_livro','As Runas de Saque viraram encantamento: aqui está o seu livro de Pilhagem %s','Looting Runes became an enchantment: here is your Looting %s book'))
# ---------- guia ----------
nvs(('livro.i.cozinha','Cozinha','Cooking'),('livro.i.encantos','Encantamentos','Enchantments'))
nvs(('guia.cozinha','Cozinha e elixires','Cooking and elixirs'),('guia.cozinha.texto','O que os monstros deixam vira comida de verdade. Cada prato enche a barriga e dá um bônus por 5 a 10 minutos. Só vale um prato de cada vez: comer outro troca. Leite tira o efeito.\n'+'\n'.join(f'{a}: {c}.' for _,a,_,_,_,_,_,_,c,_ in PRATOS)+'\nElixires novos: Foco, Sombras, Escamas e Pureza. As receitas estão no JEI.',
 'What monsters leave behind becomes real food. Each dish fills you up and gives a bonus for 5 to 10 minutes. Only one dish works at a time: eating another replaces it. Milk removes the effect.\n'+'\n'.join(f'{b}: {d}.' for _,_,b,_,_,_,_,_,_,d in PRATOS)+'\nNew elixirs: Focus, Shadows, Scales and Purity. The recipes are in JEI.'),
 ('guia.encantos','Encantamentos','Enchantments'),('guia.encantos.texto','Nove encantamentos do mod saem na mesa de encantamento, nos livros dos baús e com os bibliotecários.\n'+'\n'.join(f"{a}: {c.replace('%s','/'.join(str(x) for x in v),1)}." for _,a,_,_,_,_,_,_,c,_,v in ENC)+'\nCaçador de Chefes não junta com Afiação. Nos cajados e arcos, ele entra pela bigorna.\nPilhagem e Fortuna vão até o V: a mesa pode dar o IV, e dois livros iguais na bigorna sobem um nível. A Bancada de Fusão também faz os livros IV e V.',
 'Nine enchantments of the mod come from the enchanting table, the books in chests and librarians.\n'+'\n'.join(f"{b}: {d.replace('%s','/'.join(str(x).replace(',','.') for x in v),1)}." for _,_,b,_,_,_,_,_,_,d,v in ENC)+'\nBoss Hunter does not go with Sharpness. On staffs, it goes in through the anvil.\nLooting and Fortune go up to V: the table can give IV, and two equal books in an anvil go up one level. The Fusion Table also makes the IV and V books.'))
