# De 3.3 a 3.6: oficina, configuração, bestiário, troféus, elites e fendas; usado por porta.py depois de raridade.py
# ---------- configuração ----------
nvs(('config.leu','SwordMasters: configuração lida de config/swordmasters.properties','SwordMasters: settings read from config/swordmasters.properties'),('config.ruim','SwordMasters: não entendi estas opções e usei o normal: %s','SwordMasters: could not read these settings, using the normal ones: %s'))
for _p in glob.glob(R+f'data/{M}/worldgen/placed_feature/veio_*.json'):
    _t=json.load(open(_p));_t['placement'].insert(0,{'type':f'{M}:quantidade'});json.dump(_t,open(_p,'w'),separators=(',',':'))
# ---------- os dois blocos da oficina, virados para quem os põe ----------
def lados(n):w(f'assets/{M}/blockstates/{n}.json',{'variants':{f'facing={f}':{'model':f'{M}:block/{n}',**({'y':y} if y else {})} for f,y in(('north',0),('east',90),('south',180),('west',270))}})
m=Mesa('bancada_desmonte')
m.c((1,0,1),(14,2,14),('pedra','3c3a40'));m.c((2,2,2),(12,1,12),_ou)
for x in(2,11):
    for z in(2,11):m.c((x,3,z),(3,7,3),('madeira','4a3020'));m.c((x-.3,4.5,z-.3),(3.6,1,3.6),_fe)
m.c((5,3,5),(6,5,6),('veias','2a2422','ff6a2c'));m.c((4.5,7.6,4.5),(7,1.2,7),_fe)
m.c((0,10,0),(16,2.5,16),('madeira','5a3a24'));m.c((-.2,10.6,-.2),(16.4,.8,16.4),_fe);m.c((1.5,12.5,1.5),(13,.5,13),('metal','4a4e58'))
# morsa com a lâmina presa, serra e pilha de cacos
m.c((5.5,13,6),(5,1.6,4),('metal','6a7282'));m.c((5,14,5.600),(1.6,2,4.800),('metal','8a94a8'));m.c((9.400,14,5.600),(1.6,2,4.800),('metal','8a94a8'));m.c((6.8,14.4,7.5),(2.4,1.8,1),('metal','c8d4e8'),('z',22.5));m.c((11,14.6,7.500),(3.4,.8,.8),_fe)
m.c((2.2,13,2.2),(5,.5,1.8),('metal','9aa4b8'),('y',22.5));m.c((2,13,3.2),(1.6,1.2,1.4),('madeira','7a4a2a'),('y',22.5))
for x,z,i in((11.6,2.4,2),(13,3.4,3),(12.2,11.6,4),(3,12,1)):m.c((x,13,z),(1.4,1.2,1.4),_cr(i),('y',22.5),1)
m.fecha(6);lados('bancada_desmonte')
m=Mesa('espelho_aparencias')
_mo,_pr=('madeira','4a2c4a'),('metal','c8ccd8')
m.c((1,0,3),(14,2,10),_mo);m.c((1.4,1.4,2.8),(13.200,.8,10.400),_pr)
for x in(1.2,12.800):m.c((x,2,6),(2,13,3),_mo);m.c((x-.3,14,5.700),(2.6,1.4,3.600),_pr);m.c((x+.3,15.200,6.800),(1.400,.8,1.400),_cr(2),None,1)
m.c((3.2,2,6.600),(9.600,1.2,1.800),_pr);m.c((3.2,13.200,6.600),(9.600,1.4,1.800),_pr);m.c((6.500,14.200,6.200),(3,1.6,2.400),_ou);m.c((7.200,14.600,5.800),(1.600,.8,.6),_cr(3),None,1)
m.c((3.2,3.200,7),(9.600,10,.8),('brilho','dff4ff','6ab8e8'),None,1);m.c((3.2,3.200,8),(9.600,10,.8),_mo)
for x,y,h in((4.200,6,5),(5.400,4.600,3),(10.600,7.400,4)):m.c((x,y,6.900),(.6,h,.2),('brilho','ffffff','ffffff'),None,1)
m.c((3,2,3.400),(4,1.200,2.400),('pelo','8a3cf0'));m.c((9,2,3.600),(3.400,.8,2),('pelo','d8a040'))
m.fecha(8);lados('espelho_aparencias')
for n,a,b,c,d in(('bancada_desmonte','Bancada de Desmonte','Salvage Bench','Desmonta armas, armaduras, ferramentas e artefatos em pedras, gemas e barras','Breaks weapons, armor, tools and artifacts into gems, jewels and ingots'),('espelho_aparencias','Espelho das Aparências','Mirror of Looks','Dá a uma armadura o visual de outra, sem mudar a força','Gives a piece of armor the look of another, without changing its power')):pt[f'block.{M}.{n}'],en[f'block.{M}.{n}']=a,b;nv(f'item.{n}.onde',c,d)
receita('bancada_desmonte',['BSB','PTP','PPP'],{'B':IM('barra_cinzanio'),'S':IV('stonecutter'),'T':IV('crafting_table'),'P':IV('cobblestone')})
receita('espelho_aparencias',['BJB','VGV','PPP'],{'B':IM('barra_verdanio'),'J':IM('joia_1'),'V':IV('glass'),'G':IV('gold_ingot'),'P':IV('dark_oak_planks')})
_p=R+'data/minecraft/tags/block/mineable/pickaxe.json';_t=json.load(open(_p));_t['values']+=[f'{M}:bancada_desmonte'];json.dump(_t,open(_p,'w'),separators=(',',':'))
_p=R+'data/minecraft/tags/block/mineable/axe.json';_t=json.load(open(_p)) if os.path.exists(_p) else {'values':[]};_t['values']+=[f'{M}:espelho_aparencias'];w('data/minecraft/tags/block/mineable/axe.json',_t)
def _des(o,f):
    for y0 in(21,39,57):
        for x0 in(11,29,47):f(x0,y0,18,'4a4456','1a1620','7a7090')
        for x0 in(113,131,149):f(x0,y0,18,'3a4a44','141e1a','70907e')
    _seta(o,77,40,'8a3a18','ffa060')
    for x0,x1,c in((8,66,'d8a040'),(110,168,'5be06a')):
        o[18,x0:x1]=o[75,x0:x1]=_h(c);o[18:76,x0]=o[18:76,x1]=_h(c)
tela('bancada_desmonte','4a3a34',(),_des)
def _esp(o,f):
    _seta(o,48,45,'3a6a9a','bfe8ff')
    o[29:59,77:107]=_h('0c2a4a');o[30:58,78:106]=_h('6ab8e8');o[31:57,79:105]=_h('4a4456');o[31,79:105]=_h('1a1620');o[31:57,79]=_h('1a1620')
    yy,xx=np.mgrid[17:79,121:168];b=np.array(_h('16283c')[:3]);t=((xx+yy)%23<3)*18+((xx+yy)%23==8)*10
    o[16:80,120:169]=_h('d8a040');o[17:79,121:168,:3]=np.clip(b+t[...,None]+(79-yy)[...,None]*.25,0,255)
tela('espelho_aparencias','3a4458',((22,24,'ffb92e'),(22,50,'86c4ff')),_esp)
nvs(('desmonte.botao','Desmontar','Salvage'),('ap.peca','Em cima, a peça que você usa','Top: the piece you wear'),('ap.modelo','Embaixo, a que tem o visual','Bottom: the one with the look'),('ap.pronto','Pronto! O modelo não é gasto','Done! The model is not used up'),('ap.volta','Pegue para voltar ao visual original','Take it to restore the original look'),('ap.lugar','As duas têm de ser do mesmo lugar do corpo','Both must go on the same body part'),('ap.igual','Ela já tem esse visual','It already has that look'),('ap.linha','Visual de: %s','Looks like: %s'))
nvs(('missao.desmonte','Nada se Perde','Nothing Goes to Waste'),('missao.desmonte.como','Use a Bancada de Desmonte para transformar uma peça repetida em materiais.','Use the Salvage Bench to turn a spare piece into materials.'),('missao.aparencia','Do Seu Jeito','Your Own Style'),('missao.aparencia.como','Use o Espelho das Aparências para dar a uma armadura o visual de outra.','Use the Mirror of Looks to give a piece of armor the look of another.'))
_l=[l for l in open(R+'missoes.txt').read().split('\n') if l]
_k=next(i for i,l in enumerate(_l) if l.startswith('2 infusao '))+1;_l[_k:_k]=['2 desmonte 1 barra_verdanio*3 moeda_alma*3','2 aparencia 1 joia_2*2 moeda_alma*4'];open(R+'missoes.txt','w').write('\n'.join(_l)+'\n')
# ---------- bestiário ----------
BICHO=dict(
basilisco=('Cavernas abaixo da camada 45. O sopro envenena: ataque de lado.','Caves below layer 45. Its breath poisons: attack from the side.'),
cao_infernal=('Nether. Cospe fogo de perto e é muito rápido.','Nether. Spits fire up close and is very fast.'),
caranguejo=('Praias, de dia também. A carapaça fecha antes do golpe forte.','Beaches, by day too. The shell closes before the strong hit.'),
cavaleiro_fogo=('Desertos, savanas e Nether. Gelo e Água o derrubam mais depressa.','Deserts, savannas and Nether. Ice and Water bring it down faster.'),
cavaleiro_gelo=('Biomas nevados, à noite. O corte deixa você lento.','Snowy biomes, at night. Its slash slows you.'),
cavaleiro_veneno=('Pântanos e selvas, à noite. Leve algo que cure veneno.','Swamps and jungles, at night. Bring a poison cure.'),
corvo=('Planícies e florestas, à noite. Mergulha e volta para longe.','Plains and forests, at night. Dives and flies back.'),
ent=('Florestas e pântanos, de dia também. Lento, mas as raízes alcançam 9 blocos.','Forests and swamps, by day too. Slow, but its roots reach 9 blocks.'),
escorpiao=('Desertos e savanas, de dia também. Pule quando o ferrão subir.','Deserts and savannas, by day too. Jump when the stinger rises.'),
espectro=('Ilhas do End. Some e aparece nas suas costas.','End islands. Vanishes and shows up behind you.'),
farao=('Desertos, de dia também. Chama a areia de longe: chegue perto.','Deserts, by day too. Calls the sand from afar: get close.'),
fenix=('Nether. Solta bolas de fogo do alto. Arcos ajudam.','Nether. Drops fireballs from above. Bows help.'),
gargula=('Montanhas, à noite. Parece pedra até você passar.','Mountains, at night. Looks like stone until you walk by.'),
golem=('Cavernas abaixo da camada 40. O soco é lento e muito forte.','Caves below layer 40. Its punch is slow and very strong.'),
golem_cristal=('Cavernas abaixo da camada 25. Pode virar companheiro com um Laço das Almas.','Caves below layer 25. Can become a companion with a Soul Lasso.'),
lobo_gelo=('Neve e taigas, de dia também. Pode virar companheiro com um Laço das Almas.','Snow and taigas, by day too. Can become a companion with a Soul Lasso.'),
medusa=('Praias, desertos e montanhas, de dia também. O olhar prende quem encara.','Beaches, deserts and mountains, by day too. Its gaze holds whoever stares.'),
mimico=('Cavernas rasas e superfície escura. Um barril sozinho? Desconfie.','Shallow caves and dark surface. A lonely barrel? Be suspicious.'),
necromante=('Pântanos, taigas e florestas, à noite. Derrote-o antes dos ajudantes.','Swamps, taigas and forests, at night. Beat it before its helpers.'),
planta=('Selvas e pântanos, de dia também. Quase não anda: lute de longe.','Jungles and swamps, by day too. Barely walks: fight from afar.'),
samurai=('Planícies e cerejeiras, de dia também. Cada corte segue o anterior: bloqueie o primeiro.','Plains and cherry groves, by day too. Each slash follows the last: block the first.'),
vigia=('Ilhas do End. O raio avisa com uma linha: saia dela.','End islands. The beam warns with a line: step out of it.'),
viuva=('Cavernas e florestas, à noite. A teia prende: queime-a.','Caves and forests, at night. The web traps: burn it.'),
javali_runico=('Campos e taigas, de dia também. Corre em linha reta: saia do caminho.','Fields and taigas, by day too. Charges straight: step aside.'),
yeti=('Neve, à noite. Joga gelo e bate no chão. Fogo assusta.','Snow, at night. Throws ice and pounds the ground. Fire scares it.'),
espantalho=('Planícies e savanas, à noite. Chama corvos e queima fácil.','Plains and savannas, at night. Calls crows and burns easily.'),
cogumelao=('Pântanos, selvas e florestas escuras, de dia também. Não fique na nuvem.','Swamps, jungles and dark forests, by day too. Stay out of the cloud.'),
mariposa=('Florestas e cerejeiras, à noite. O pó das asas dá sono.','Forests and cherry groves, at night. Its wing dust makes you drowsy.'),
salamandra=('Nether. Deixa rastro de lava. Resistência ao fogo resolve.','Nether. Leaves a lava trail. Fire resistance solves it.'),
carrasco=('Nether. O machado racha o chão: pule de lado, não para trás.','Nether. The axe splits the ground: jump aside, not back.'),
brasalume=('Nether, em grupos. Flutua e acende o chão embaixo de você.','Nether, in groups. Floats and lights the ground under you.'),
sentinela=('Ilhas do End. Pesada e blindada: quebre a guarda com martelo.','End islands. Heavy and armored: break its guard with a hammer.'),
arraia=('Ilhas do End. Passa voando e empurra: longe da beirada!','End islands. Flies by and pushes: away from the edge!'),
cavaleiro_estelar=('Ilhas do End. Teleporta antes do corte. Vire-se.','End islands. Teleports before the slash. Turn around.'),
arauto=('Venha com o Cálice da Provação, no nível 25. A cura dele pode ser interrompida.','Comes with the Chalice of Trial, at level 25. Its healing can be interrupted.'),
carcereiro=('Fim de cada andar da Masmorra das Almas. A jaula atordoa.','End of each floor of the Dungeon of Souls. The cage stuns.'),
colosso=('Forja Primordial, no Nether. O pisão racha o chão em linhas.','Primordial Forge, in the Nether. Its stomp splits the ground in lines.'),
conde=('Meia-noite da Lua de Sangue. Vira morcegos para se curar.','Midnight of the Blood Moon. Turns into bats to heal.'),
guarda_cinzas=('Guardião do Monarca das Cinzas. Fique longe das colunas de fogo.','Guardian of the Monarch of Ashes. Stay away from the fire columns.'),
guarda_crepusculo=('Guardião do Monarca do Crepúsculo. A foice alcança mais do que parece.','Guardian of the Monarch of Twilight. The scythe reaches further than it seems.'),
guarda_inverno=('Guardiã do Monarca do Inverno. Ande sempre: parado, você congela.','Guardian of the Monarch of Winter. Keep moving: standing still, you freeze.'),
guarda_lua=('Guardião do Monarca da Lua. Mais forte à noite.','Guardian of the Monarch of the Moon. Stronger at night.'),
guarda_podridao=('Guardião do Monarca da Podridão. Interrompa a cura dele.','Guardian of the Monarch of Rot. Interrupt its healing.'),
guarda_tempestade=('Guardião do Monarca da Tempestade. O raio cai onde você estava.','Guardian of the Monarch of Storms. Lightning lands where you were.'),
mestre=('Santuário das Lâminas, no mundo normal. Aprenda o ritmo dos três cortes.','Sanctuary of Blades, in the Overworld. Learn the rhythm of the three slashes.'),
soberano_2=('Trono do Vazio, no End. Cai uma vez e volta mais forte.','Throne of the Void, in the End. Falls once and comes back stronger.'),
hidra=('Santuário da Hidra, em pântanos e selvas. Três cabeças, três jatos.','Hydra Sanctuary, in swamps and jungles. Three heads, three jets.'),
tita_areia=('Templo do Titã, em desertos. Pule quando a onda de areia chegar.','Titan Temple, in deserts. Jump when the sand wave arrives.'),
senhor_brasas=('Trono das Brasas, no Nether. Resistência ao fogo é quase obrigatória.','Throne of Embers, in the Nether. Fire resistance is almost a must.'),
devorador=('Boca das Estrelas, no End. Corra para fora do buraco negro.','Mouth of the Stars, in the End. Run out of the black hole.'),
mestre_dojo=('Dojo das Cerejeiras, no mundo normal. Quando ele ficar parado com as mãos abertas, não bata: espere.','Cherry Dojo, in the Overworld. When he stands still with open hands, do not hit: wait.'),
forjador=('Forja Eterna, no Nether. Quando as espadas caírem, fique junto de uma.','Eternal Forge, in the Nether. When the blades fall, stay next to one.'))
for k,(a,b) in BICHO.items():nv('bicho.'+k,a,b)
nvs(('aba.bestiario','Bestiário','Bestiary'),('bs.vistos','Descobertos: %s de %s','Discovered: %s of %s'),('bs.elites','Elites: %s','Elites: %s'),('bs.monstros','Monstros','Monsters'),('bs.chefes','Chefes','Bosses'),('bs.oculto','Criatura desconhecida','Unknown creature'),
 ('bs.grau.0','Não descoberto','Undiscovered'),('bs.grau.1','Visto','Seen'),('bs.grau.2','Estudado','Studied'),('bs.grau.3','Caçador','Hunter'),('bs.grau.4','Mestre','Master'),
 ('bs.conta','%s de %s','%s of %s'),('bs.vezes','%s derrotados','%s defeated'),('bs.forca','Vida %s · Dano %s','Health %s · Damage %s'),('bs.bonus','+%s%% de dano nele','+%s%% damage to it'),('bs.estude','Derrote mais para causar +%s%% de dano nele','Defeat more to deal +%s%% damage to it'),
 ('bs.subiu','Bestiário: %s agora é %s','Bestiary: %s is now %s'),('bs.marco','Bestiário: %s de %s criaturas descobertas! Prêmio entregue.','Bestiary: %s of %s creatures discovered! Reward delivered.'))
# ---------- elites ----------
for k,a,b in(('veloz','Veloz','Swift'),('blindado','Blindado','Armored'),('vampiro','Vampiro','Vampiric'),('flamejante','Flamejante','Blazing'),('gelido','Gélido','Frozen'),('toxico','Tóxico','Toxic'),('gigante','Gigante','Giant'),('espinhoso','Espinhoso','Thorny'),('explosivo','Explosivo','Explosive'),('regenerante','Regenerante','Regenerating'),('dividido','Dividido','Splitting')):nv('dom.'+k,a,b)
# ---------- fendas ----------
nvs(('fd.nome','Fenda de %s','%s Rift'),('fd.abriu','Uma Fenda de %s se abriu','A %s Rift has opened'),('fd.onde','A %s blocos, ao %s. Chegue perto para enfrentar as ondas','%s blocks away, to the %s. Get close to face the waves'),('fd.north','norte','north'),('fd.south','sul','south'),('fd.east','leste','east'),('fd.west','oeste','west'),
 ('fd.barra','Fenda de %s: onda %s de %s','%s Rift: wave %s of %s'),('fd.guardiao','Um elite guarda a fenda','An elite guards the rift'),('fd.fechou','Fenda fechada!','Rift closed!'),('fd.premio','Você recebeu o que estava do outro lado','You received what was on the other side'),('fd.perdeu','A fenda se fechou sozinha','The rift closed on its own'))
# ---------- itens ----------
_e=lambda s:eval(s,ARTE)
ARTE['desenha']({'art_codice_cacador':_e("P('M5 3 L24 1 L28 4 L28 28 L9 31 L5 28Z','#5a2a1c')+P('M9 6 L27 4 L27 27 L9 30Z','#7a3a24')+P('M6 28 L9 30.500 L27.500 27.500 L27.500 26 L9 29Z','#efe2bd')+C(18,16,7,'#d8a040')+C(18,16,5.200,'#3a1a12')+P('M18 10.500 L20 15 L18 21.500 L16 15Z','#ff4a3a')+C(18,15.500,1.300,'#1a0808')+P('M9 6 L13 5.500 L9 10Z M27 4 L23 4.500 L27 8.500Z M27 27 L23 27.600 L27 23Z M9 30 L13 29.300 L9 25.500Z','#d8a040')"),
 'estilhaco_fenda':_e("P('M14 1 L20 9 L18 17 L24 22 L16 31 L12 21 L6 18 L11 11Z','#3a1a6a')+P('M14 1 L20 9 L15 14 L11 11Z','#c89aff')+P('M15 14 L18 17 L24 22 L17 24Z','#8a4af0')+P('M11 11 L15 14 L17 24 L12 21 L6 18Z','#6a2ad0')+T('M15 5 L15.500 14 L17 25','#f6e8ff',1.300)+C(26,8,1.600,'#8a4af0')+C(5,8,1.200,'#c89aff')+C(27,28,1.200,'#c89aff')")})
item_novo('art_codice_cacador','Códice do Caçador','Hunter\'s Codex');acresc('artefatos.txt','art_codice_cacador')
_b=json.load(open(R+'bonus.json'));_b['artefatos']['codice_cacador']={'chance':0,'mobs':[],'b':{'dano':12,'danoChefe':12,'xp':20,'defesa':6},'classe':''};json.dump(_b,open(R+'bonus.json','w'),separators=(',',':'))
nvs(('art.codice_cacador','+12%% de dano; +12%% em chefes; +20%% de XP; 6%% menos dano recebido','+12%% damage; +12%% on bosses; +20%% XP; 6%% less damage taken'),('art.codice_cacador.onde','Descubra todas as criaturas do Bestiário','Discover every creature in the Bestiary'))
def raro(n,r,a,b,c,d):
    """Material novo com raridade: o Java registra tudo que está em raridades.txt."""
    item_novo(n,a,b);nv(f'item.{n}.onde',c,d);acresc('raridades.txt',f'{n} {r}')
raro('estilhaco_fenda',3,'Estilhaço de Fenda','Rift Splinter','Feche uma Fenda Elemental','Close an Elemental Rift')
# ---------- troféus ----------
for n,a,b,c in(('trofeu_base',('pedra','23232c'),('metal','d8a040'),3),('trofeu_base_pesadelo',('runa','241634','c06cff'),('metal','8a4ad0'),5)):
    m=Mesa(n);m.c((2,0,2),(12,1.5,12),a);m.c((2.600,1.5,2.600),(10.800,.7,10.800),b);m.c((3.200,2.200,3.200),(9.600,2,9.600),a);m.c((2.800,4.200,2.800),(10.400,.8,10.400),b);m.c((6,2.400,2.700),(4,1.400,.6),_cr(c),None,1);m.fecha(4)
    for f in(f'assets/{M}/blockstates/{n}.json',f'assets/{M}/models/item/{n}.json',f'data/{M}/loot_table/blocks/{n}.json'):os.remove(R+f)
_dis={'gui':{'rotation':[20,205,0],'translation':[0,-1.5,0],'scale':[.8,.8,.8]},'ground':{'translation':[0,3,0],'scale':[.4,.4,.4]},'fixed':{'rotation':[0,180,0],'scale':[.6,.6,.6]},'head':{'translation':[0,14,0],'scale':[1,1,1]},'thirdperson_righthand':{'rotation':[70,45,0],'translation':[0,2.5,0],'scale':[.45,.45,.45]},'firstperson_righthand':{'rotation':[0,200,0],'translation':[0,2,0],'scale':[.45,.45,.45]},'firstperson_lefthand':{'rotation':[0,200,0],'translation':[0,2,0],'scale':[.45,.45,.45]}}
def trofeu(c):
    q='soberano' if c=='soberano_2' else c;a,b=re.sub('§.','',pt[f'entity.{M}.{q}']),re.sub('§.','',en[f'entity.{M}.{q}'])
    for n,s,x,y in((f'trofeu_{q}','','Troféu: '+a,b+' Trophy'),(f'trofeu_{q}_pesadelo','_pesadelo','Troféu do Pesadelo: '+a,'Nightmare '+b+' Trophy')):
        pt[f'block.{M}.{n}'],en[f'block.{M}.{n}']=x,y
        w(f'assets/{M}/blockstates/{n}.json',{'variants':{'':{'model':f'{M}:block/trofeu_base{s}'}}});w(f'assets/{M}/models/item/{n}.json',{'parent':'builtin/entity','gui_light':'side','textures':{'particle':f'{M}:block/trofeu_base{s}'},'display':_dis})
        w(f'data/{M}/loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'{M}:{n}'}]}]})
for l in open(R+'monstros.txt'):
    c=l.split(' ')
    if len(c)>9 and c[9]=='1' and c[0]!='soberano':trofeu(c[0])
nvs(('trofeu.dica','A primeira vitória sobre cada chefe dá o troféu dele','The first win over each boss gives its trophy'),('trofeu.tempo','%s · %s vitórias · recorde %s','%s · %s wins · record %s'),('trofeu.vezes','%s · %s vitórias','%s · %s wins'))
nvs(('missao.elite','Fora do Comum','Out of the Ordinary'),('missao.elite.como','Derrote um monstro de elite: ele tem uma estrela e poderes escritos no nome.','Defeat an elite monster: it has a star and powers written in its name.'),('missao.campeao','Duas Estrelas','Two Stars'),('missao.campeao.como','Derrote um elite com duas estrelas ou mais. Eles aparecem do nível 25 em diante.','Defeat an elite with two stars or more. They appear from level 25 on.'),
 ('missao.fenda','Do Outro Lado','The Other Side'),('missao.fenda.como','Feche uma Fenda Elemental. Do nível 10 em diante, elas se abrem perto de você na superfície.','Close an Elemental Rift. From level 10 on, they open near you on the surface.'),('missao.bestiario','Naturalista','Naturalist'),('missao.bestiario.como','Descubra 20 criaturas no Bestiário (tecla K).','Discover 20 creatures in the Bestiary (K key).'),('missao.caderno','Nada Me Escapa','Nothing Escapes Me'),('missao.caderno.como','Descubra todas as criaturas do Bestiário.','Discover every creature in the Bestiary.'))
_l=[l for l in open(R+'missoes.txt').read().split('\n') if l]
def missao(cap,*l):
    k=max(i for i,x in enumerate(_l) if x[0]==str(cap))+1;_l[k:k]=[f'{cap} {x}' for x in l];open(R+'missoes.txt','w').write('\n'.join(_l)+'\n')
missao(2,'elite 1 joia_2*2 moeda_alma*5','fenda 1 joia_3*1 moeda_alma*6');missao(3,'campeao 1 joia_3*2 moeda_alma*8','bestiario 1 joia_4*1 moeda_alma*10');missao(5,'caderno 1 essencia*6 joia_5*2')
