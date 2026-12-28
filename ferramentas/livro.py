# O livro-guia, montado por último para incluir tudo que os outros arquivos criaram; usado por porta.py
# ---------- livro, missões e entrada no mundo ----------
nvs(('livro.nome','Guia do SwordMasters','SwordMasters Guide'),('livro.diz','Tudo sobre o mod. Clique nos títulos para ir até a página.','Everything about the mod. Click the titles to jump to the page.'),
 ('aviso.livro','Você ganhou o Guia do SwordMasters. Cada jogador recebe só um: guarde bem!','You got the SwordMasters Guide. Each player gets only one: keep it safe!'),
 ('aviso.sem_classe','Aperte %s para escolher a sua classe','Press %s to choose your class'),('ola.titulo','Escolha a sua classe','Choose your class'),('ola.sub','Aperte %s para começar','Press %s to begin'),
 ('jei.missoes','Missões do SwordMasters','SwordMasters Quests'),('jei.agora','agora','now'),('jei.premio','Prêmio:','Reward:'),
 ('op.tecla_missoes','Tecla das missões','Quests key'),('op.tecla_missoes.diz','Com o JEI instalado, as missões abrem nele. Sem o JEI, abrem na aba do painel.','With JEI installed, quests open in it. Without JEI, they open in the panel tab.'),
 ('missao.traje.como','Vista as 4 peças do conjunto da sua classe. As receitas estão no livro de receitas da bancada.','Wear the 4 pieces of your class outfit. The recipes are in the crafting recipe book.'))
pt[f'key.{M}.missoes'],en[f'key.{M}.missoes']='Missões','Quests'
def tema(k,a,b,t1,t2):nvs((f'guia.{k}',a,b),(f'guia.{k}.texto',t1,t2))
def antes(k,a,b):
    for o,x in((pt,a),(en,b)):o[f'{M}.guia.{k}.texto']=x+'\n'+o[f'{M}.guia.{k}.texto']
antes('armas','Cada golpe faz o que o nome da arma diz. Fogo incendeia, Raio faz cair um raio, Gelo congela, Terra racha o chão, Vento joga para cima e Astral derruba uma estrela.\nTridente do Wither: segure o botão direito e solte para arremessar. Ele acerta, volta sozinho para a sua mão e já nasce com Lealdade. Um toque rápido no botão direito solta o poder.',
 'Every hit does what the weapon name says. Fire burns, Lightning calls a bolt, Ice freezes, Earth cracks the ground, Wind throws up and Astral drops a star.\nWither Trident: hold right-click and release to throw it. It hits, comes back to your hand by itself and is born with Loyalty. A quick tap of right-click uses the power.')
for o,x in((pt,'\nOrbe das Lâminas, do Invocador: as lâminas giram nas suas costas. Ao atacar, todas voam em quem está na mira, a até 20 blocos, e voltam. São 4 lâminas no nível I e 7 no IV.'),(en,'\nBlade Orb, for the Summoner: the blades spin behind your back. When you attack, all of them fly at your target, up to 20 blocks away, and come back. 4 blades at level I and 7 at IV.')):o[f'{M}.guia.classes.texto']+=x
tema('armaduras','Armaduras e artefatos','Armor and artifacts','Cada elemento tem um conjunto de 4 peças, do nível I ao V. A cada nível, cada peça ganha 3 de armadura e 2 de resistência da armadura.\nVestir as 4 peças do mesmo elemento dá o bônus do conjunto. Os trajes de classe ficam no meio da escala.\nArtefatos caem de monstros e são raros. A aba deles fica ao lado da armadura, no inventário, com 15 espaços.\nEles também valem no inventário, mas só 15 contam de uma vez. Repetidos não somam.\nBotão direito com o artefato na mão guarda na aba.',
 'Each element has a set of 4 pieces, from level I to V. At each level, each piece gains 3 armor and 2 armor toughness.\nWearing 4 pieces of the same element gives the set bonus. Class outfits sit in the middle of the scale.\nArtifacts drop from monsters and are rare. Their tab is beside the armor, in the inventory, with 15 slots.\nThey also work in the inventory, but only 15 count at once. Duplicates do not stack.\nRight-click with an artifact in hand stores it in the tab.')
tema('masmorra','Masmorra das Almas','Dungeon of Souls','A porta só abre com uma Chave da Masmorra no inventário. Ela some assim que você entra. Se você cair lá dentro, os itens ficam, mas a chave se perde.\nChave: 4 ferros, 4 ametistas e 1 diamante, ou 4 Fragmentos de Chave.\nCada andar tem de 3 a 5 ondas e um chefe no fim. A cada 3 andares o cenário muda, e os monstros ficam sempre mais fortes.\nQuem estiver a até 8 blocos entra junto, com a própria chave. Vencer um andar pela primeira vez devolve a chave.\nDo andar 4 em diante há maldições; a dourada é boa. A cada 10 andares vem um chefe especial.\nBaús aparecem entre as ondas e no fim do andar. Eles guardam Poeira das Almas, elixires, bombas, a Pedra de Retorno e, do andar 5 em diante, o Lampião Perdido.\nTodo chefe deixa um Elo do Carcereiro. Quatro deles, com Poeira e uma Essência, viram o Elo das Almas.',
 'The door only opens with a Dungeon Key in your inventory. It vanishes as soon as you enter. If you fall inside, you keep the items, but the key is lost.\nKey: 4 iron, 4 amethyst and 1 diamond, or 4 Key Fragments.\nEach floor has 3 to 5 waves and a boss at the end. Every 3 floors the scenery changes, and the monsters always get stronger.\nAnyone within 8 blocks joins, with their own key. Beating a floor for the first time returns the key.\nFrom floor 4 on there are curses; the golden one is good. Every 10 floors comes a special boss.\nChests appear between waves and at the end of the floor. They hold Soul Dust, elixirs, bombs, the Return Stone and, from floor 5 on, the Lost Lantern.\nEvery boss leaves a Jailer\'s Link. Four of them, with Dust and an Essence, become the Soul Link.')
tema('mundo','Estruturas e chefes','Structures and bosses','Há 43 estruturas e 8 arenas de chefes espalhadas pelo mundo normal, Nether e End, com baús, artefatos e monstros próprios. Elas aparecem só em terreno que ainda não foi explorado.\nOs monstros delas voltam 3 minutos depois de derrotados.\nCada chefe tem uma arena. Segure e use o selo para ver a direção; use no pedestal para chamar o chefe.\nHidra do Pântano: chuva de ácido e jatos das três cabeças. Fuja das marcas no chão.\nTitã de Areia: o pisão corre pelo chão. Pule para escapar.\nSenhor das Brasas: meteoros, linhas de fogo e investidas. Leve resistência ao fogo.\nDevorador Estelar: puxa todos para um buraco negro e faz flutuar.\nCada um deixa um material para fazer a arma dele, um artefato e muitas pedras. A arma também pode cair pronta.\nDe dia, do nível 5 em diante, andam por aí caranguejos, escorpiões, faraós, plantas, ents, samurais, lobos de gelo, medusas, javalis rúnicos e cogumelões. Os outros esperam a noite.',
 'There are 43 structures and 8 boss arenas across the Overworld, Nether and End, with their own chests, artifacts and monsters. They only appear in unexplored terrain.\nTheir monsters return 3 minutes after being defeated.\nEach boss has an arena. Hold and use the seal to see the direction; use it on the pedestal to call the boss.\nSwamp Hydra: acid rain and jets from its three heads. Run from the marks on the ground.\nSand Titan: the stomp runs along the ground. Jump to escape.\nEmber Lord: meteors, lines of fire and charges. Bring fire resistance.\nStar Devourer: pulls everyone into a black hole and makes you float.\nEach one drops a material to craft its weapon, an artifact and many gems. The weapon can also drop ready.\nBy day, from level 5 on, you can meet crabs, scorpions, pharaohs, plants, ents, samurai, ice wolves, medusas, runic boars and giant mushrooms. The others wait for the night.')
def depois(k,a,b):
    for o,x in((pt,a),(en,b)):o[f'{M}.guia.{k}.texto']+='\n'+x
depois('classes','A classe é para sempre: depois de escolher, não dá para trocar. A segunda também. Na dúvida, o botão Classe aleatória deixa o destino escolher.\nAsas de lâminas: só de carregar o Orbe das Lâminas, na mão ou no inventário, elas flutuam nas suas costas. Dois pulos e você voa.\nO voo gasta 6 de mana por segundo no nível I, 4 no II e 2 no III. No IV é de graça.',
 'Your class is forever: once you choose, you cannot change it. The second one too. If in doubt, the Random class button lets fate choose.\nBlade wings: just by carrying the Blade Orb, in hand or in the inventory, the blades float behind your back. Jump twice and you fly.\nFlying costs 6 mana per second at level I, 4 at II and 2 at III. At IV it is free.')
depois('aliados','A flecha do arco elemental leva o poder do arco e deixa um rastro da cor dele. Se errar o alvo, o poder sai onde ela bater, em quem estiver a até 3 blocos.','The arrow of an elemental bow carries the bow\'s power and leaves a trail in its color. If it misses, the power is released where it lands, on anyone within 3 blocks.')
depois('mundo','Forjador Primordial: o último chefe. O selo leva o coração da Hidra, o núcleo do Titã, a coroa do Senhor das Brasas e o olho do Devorador. A Forja Eterna fica no Nether.\nQuando três espadas caírem na arena dele, corra para perto de uma: o resto do chão vai explodir.','Primordial Smith: the last boss. His seal takes the Hydra heart, the Titan core, the Lord of Embers crown and the Devourer eye. The Eternal Forge is in the Nether.\nWhen three blades fall in his arena, run to one of them: the rest of the floor will explode.')
tema('raridade','Raridades e infusão','Rarities and infusion','São seis raridades: Comum, Incomum, Raro, Ultra Raro, Lendário e Mítico. A cor do nome diz qual é. Quase tudo do mod tem a sua.\nAs 13 pedras elementais também: ao minerar, às vezes sai uma mais rara. Fortuna ajuda.\nSeis minérios novos: Cinzânio, Verdânio e Azurânio no mundo normal, Violânio no Nether, Dourânio e Rubrânio no End. Derreta para fazer barras.\nBancada de Criação: 2 barras iguais e a gema anterior viram a gema daquela raridade. A primeira usa ametista.\nEla também funde: 2 pedras iguais e a gema da raridade seguinte viram uma pedra mais rara.\nBancada de Infusão: arma ou armadura, 1 pedra, 1 gema e 3 barras da mesma raridade da pedra. A pedra fica dentro da peça.\nPeças Comuns e Incomuns aceitam 1 pedra; Raras e Ultra Raras, 2; Lendárias e Míticas, 3. Não repete elemento.\nSem espaço, uma pedra mais rara toma o lugar da mais fraca, que se perde.\nDa Ultra Rara em diante, Ignita incendeia, Gelita deixa lento, Toxinita envenena e Caosita aplica Wither.\nAs gemas também caem dos chefes e aparecem em baús.\nOs baús do Minecraft também trazem itens do mod. Vilas e navios dão peças fracas; masmorras, um pouco mais; templos e fortalezas, até Ultra Raras e poucas Lendárias. O melhor fica nas Cidades Ancestrais, nos tesouros dos Bastiões e nas Cidades do End.',
 'There are six rarities: Common, Uncommon, Rare, Ultra Rare, Legendary and Mythic. The name color tells which. Almost everything in the mod has one.\nThe 13 elemental gems too: when mining, sometimes a rarer one drops. Fortune helps.\nSix new ores: Cinderium, Verdium and Azurium in the Overworld, Violium in the Nether, Dorium and Rubrium in the End. Smelt them into ingots.\nCreation Bench: 2 equal ingots and the previous jewel become the jewel of that rarity. The first one uses amethyst.\nIt also fuses: 2 equal gems and the jewel of the next rarity become a rarer gem.\nInfusion Bench: weapon or armor, 1 gem, 1 jewel and 3 ingots of the same rarity as the gem. The gem stays inside the piece.\nCommon and Uncommon pieces hold 1 gem; Rare and Ultra Rare, 2; Legendary and Mythic, 3. Elements do not repeat.\nWith no room, a rarer gem takes the place of the weakest one, which is lost.\nFrom Ultra Rare on, the fire gem burns, the ice one slows, the poison one poisons and the chaos one applies Wither.\nJewels also drop from bosses and appear in chests.\nMinecraft chests also hold items from the mod. Villages and ships give weak pieces; dungeons, a bit better; pyramids and strongholds, up to Ultra Rare and a few Legendaries. The best is in Ancient Cities, Bastion treasures and End Cities.')
tema('duelo','Como vencer os chefes','How to beat the bosses','Embaixo da vida do chefe fica a barra de postura. Cada golpe seu enche um pouco; se você parar de bater por 5 segundos, ela esvazia.\nQuando enche, a postura quebra: os ataques dele que ainda não caíram somem, ele fica tonto por 4 segundos e recebe 50% a mais de dano.\nBloqueio perfeito com o escudo enche 15% de uma vez. A cada quebra ele fica mais firme.\nHidra, Devorador, Carcereiro, Arauto, Profeta da Podridão e o Soberano na forma verdadeira param para se curar, com 60% e com 30% da vida. Bata sem parar para interromper.\nGolpes pesados atordoam você por 1 segundo: a jaula do Carcereiro, o pisão do Colosso e do Titã e a explosão de areia. Escudo levantado segura. Depois você fica firme por 10 segundos.\nSe todos fugirem da arena, o chefe espera 15 segundos e recupera a vida.',
 'Below the boss health is the poise bar. Each hit fills it a little; if you stop hitting for 5 seconds, it drains.\nWhen it is full, the poise breaks: its attacks that have not landed yet vanish, it is dizzy for 4 seconds and takes 50% more damage.\nA perfect shield block fills 15% at once. After each break it gets firmer.\nThe Hydra, Devourer, Jailer, Herald, Prophet of Rot and the Sovereign in its true form stop to heal at 60% and 30% health. Keep hitting to interrupt.\nHeavy hits stun you for 1 second: the Jailer\'s cage, the stomp of the Colossus and the Titan, and the sand blast. A raised shield holds it. After that you stand firm for 10 seconds.\nIf everyone flees the arena, the boss waits 15 seconds and recovers its health.')
depois('duelo','Revanche: depois da primeira vitória, clique no pedestal com a mão vazia e escolha de I a X. Prêmios e recordes ficam na aba Chefes.\nCada Guardião tem um ataque só dele, e em fúria a arena dos chefes maiores também ataca.','Rematch: after the first win, click the pedestal with an empty hand and choose from I to X. Rewards and records are in the Bosses tab.\nEach Guardian has an attack of its own, and when enraged the arena of the bigger bosses attacks too.')
depois('armas','Maestria: a arma aprende com cada inimigo derrotado, do nível 0 ao 10. Cada nível dá 3% de dano; no 3 ela fica Afiada, no 6 Sedenta e no 10 Desperta. O progresso fica na arma e continua quando ela evolui.','Mastery: the weapon learns from each defeated enemy, from level 0 to 10. Each level gives 3% damage; at 3 it becomes Keen, at 6 Thirsty and at 10 Awakened. Progress stays in the weapon and carries on when it is upgraded.')
depois('nivel','A habilidade Força vai até 50 pontos, e cada ponto dá 6% de dano. As outras vão até 25, e Vitalidade e Mana não têm limite.','The Strength skill goes up to 50 points, and each point gives 6% damage. The others go up to 25, and Vitality and Mana have no limit.')
depois('armas','Armas de chefe: Presa da Hidra, Punho do Titã, Lâmina das Brasas e Foice Estelar. O golpe tem efeito próprio e o botão direito solta o ataque do dono, por 40 de mana.','Boss weapons: Hydra Fang, Titan Fist, Ember Blade and Star Scythe. The hit has its own effect and right-click unleashes the owner\'s attack, for 40 mana.')
for o,x in((pt,'Toda vila do Minecraft agora é uma Vila das Lâminas, com uma espada gigante na praça, portões, taverna, templo, biblioteca, mercado, moinho, curral e torres de vigia.\nSão 8 estilos: planície, neve, deserto, savana, taiga, pântano, selva e cerejeira. Só vale para terreno que ainda não foi explorado.'),(en,'Every Minecraft village is now a Blade Village, with a giant sword in the square, gates, a tavern, temple, library, market, windmill, corral and watchtowers.\nThere are 8 styles: plains, snow, desert, savanna, taiga, swamp, jungle and cherry. Only in unexplored terrain.')):
    _l=o[f'{M}.guia.vila.texto'].split('\n');_l[0]=x;o[f'{M}.guia.vila.texto']='\n'.join(_l)
nv('lugar.vila.onde','Planícies, neve, deserto, savana, taiga, pântano, selva e cerejeiras. No lugar de todas as vilas do Minecraft.','Plains, snow, desert, savanna, taiga, swamp, jungle and cherry groves. In place of every Minecraft village.')
nvs(('dica.asas','Asas: no inventário, dois pulos fazem voar (%s de mana por segundo)','Wings: in your inventory, jump twice to fly (%s mana per second)'),('dica.asas.livre','Asas: no inventário, dois pulos fazem voar, sem gastar mana','Wings: in your inventory, jump twice to fly, with no mana cost'))
nvs(('guia.artefatos','Todos os artefatos','All artifacts'))
_larg={**{c:4 for c in ' "()*I[]t{}îÍ'},**{c:2 for c in "!',.:;i|"},**{c:3 for c in 'l`íì'},**{c:5 for c in 'fk<>°'},**{c:7 for c in '~@»'}}
def linhas(s):
    """Quantas linhas o texto ocupa na página do livro (114 pontos de largura; aqui, 110 de folga)."""
    n=0
    for p in s.split('\n'):
        x=0;n+=1;gordo=p.startswith('§') and '§l' in p[:5]
        for pal in re.sub('§.','',p).split(' '):
            t=sum(_larg.get(c,6)+gordo for c in pal)
            if x and x+4+t>110:n+=1;x=t
            else:x+=(4 if x else 0)+t
    return n
LV=[]
def folha(a,b,**k):
    i=len(LV);nv(f'livro.{i}',*(x.replace('%%','%').replace('%','%%') for x in(a,b)));LV.append({'texto':f'livro.{i}',**k});return i+1
def junta(l):
    r=l[0]
    for x in l[1:]:r+=('\n' if x[0] in '•§' or r.endswith('§r') and '\n' not in r else ' ')+x
    return r
def capitulo(ta,tb,un,cabe=13):
    """un: pares (pt, en) que não se separam; as duas línguas quebram a página no mesmo lugar."""
    ini=len(LV)+1;A,B_=[f'§4§l{ta}§r'],[f'§4§l{tb}§r']
    def solta(fim=False):
        if fim and max(linhas(junta(A)),linhas(junta(B_)))<14:folha(junta(A),junta(B_),vai=[['livro.indice',2]])
        else:folha(junta(A),junta(B_))
    for a,b in un:
        if A and max(linhas(junta(A+[a])),linhas(junta(B_+[b])))>cabe:solta();A,B_=[],[]
        A.append(a);B_.append(b)
    solta(True);return ini
def unidades(a,b):
    """Parágrafos em pares; os compridos viram frases, juntando quando o número de frases não bate."""
    pa,pb=a.split('\n'),b.split('\n');assert len(pa)==len(pb),(a[:60],len(pa),len(pb));U=[]
    fr=lambda s:re.findall(r'.+?(?:[.!?:;](?= )|$) ?',s)
    for x,y in zip(pa,pb):
        x,y='• '+x,'• '+y;fx,fy=fr(x),fr(y)
        if max(linhas(x),linhas(y))<=6 or len(fx)!=len(fy):
            k=-(-max(linhas(x),linhas(y))//10)
            if k<=1:U.append((x,y));continue
            cor=lambda s:[' '.join(s.split(' ')[i*len(s.split(' '))//k:(i+1)*len(s.split(' '))//k]) for i in range(k)]
            U+=list(zip(cor(x),cor(y)));continue
        # junta frases até umas 5 linhas
        ax=ay=''
        for p,q in zip(fx,fy):
            if ax and max(linhas(ax+p),linhas(ay+q))>5:U.append((ax.strip(),ay.strip()));ax=ay=''
            ax+=p;ay+=q
        U.append((ax.strip(),ay.strip()))
    return U
nvs(('livro.indice','Voltar ao índice','Back to index'),('livro.ir','Abrir o índice','Open the index'),('livro.teclas','Teclas','Keys'),('livro.elementos','Os 15 elementos','The 15 elements'),('livro.lugares','Onde fica cada lugar','Where each place is'))
folha('§4§lSwordMasters§r\n§8Guia do espadachim§r\n\nEspadas elementais, classes, chefes e masmorras.\n\nClique nos títulos roxos para ir direto à página.\n','§4§lSwordMasters§r\n§8The swordsman\'s guide§r\n\nElemental swords, classes, bosses and dungeons.\n\nClick the purple titles to jump to the page.\n',vai=[['livro.ir',2],['livro.teclas',4]])
folha('§4§lÍndice§r','§4§lIndex§r');folha('§4§lÍndice§r','§4§lIndex§r')
TEC=[('livro.t.painel','painel'),('livro.t.missoes','missoes'),('livro.t.poder','poder'),('livro.t.super','super'),('livro.t.habilidade','habilidade'),('livro.t.trocar','trocar'),('livro.t.mochila','mochila')]
nvs(('livro.t.painel','Painel','Panel'),('livro.t.missoes','Missões','Quests'),('livro.t.poder','Poder','Power'),('livro.t.super','Superpoder','Super power'),('livro.t.habilidade','Habilidade','Ability'),('livro.t.trocar','Trocar','Switch'),('livro.t.mochila','Mochila','Backpack'))
folha('§4§lTeclas§r\nMude em Opções > Controles.\n','§4§lKeys§r\nChange them in Options > Controls.\n',teclas=[[a,f'key.{M}.{b}'] for a,b in TEC],vai=[['livro.indice',2]])
IND=[('livro.teclas',4)]
for k in 'classes armas lendas duplo bancada raridade armaduras aliados mochila nivel duelo masmorra lua vila clas'.split():
    IND.append((f'guia.{k}',capitulo(pt[f'{M}.guia.{k}'],en[f'{M}.guia.{k}'],unidades(pt[f'{M}.guia.{k}.texto'],en[f'{M}.guia.{k}.texto']))))
_i=len(LV)+1;EL_='fogo raio gelo agua vento terra veneno luz sombra sangue astral vazio wither dragao caos'.split()
IND.append(('livro.elementos',_i));folha('§4§lElementos§r','§4§lElements§r');folha('§4§lElementos§r','§4§lElements§r');VE=[]
for e in EL_:
    g=lambda o,k:o[f'espada.{M}.{e}.{k}']
    U=[(f'§1{a}:§r {g(pt,k)}',f'§1{b}:§r {g(en,k)}') for k,a,b in(('golpe','Golpe','Hit'),('poder','Poder','Power'),('super','Superpoder','Super'),('passiva','Passiva','Passive'))]+[(f'§1Minério:§r {pt[f"{M}.onde.{e}"]}',f'§1Ore:§r {en[f"{M}.onde.{e}"]}')]
    VE.append([f'elemento.{e}',capitulo(pt[f'{M}.elemento.{e}'],en[f'{M}.elemento.{e}'],U)])
LV[_i-1]['vai']=VE[:8];LV[_i]['vai']=VE[8:]+[['livro.indice',2]]
_ba=json.load(open(R+'bonus.json'))['artefatos'];_x={'coroa_pesadelo':('+15% de dano; +20% em chefes; +6% de crítico; cada morte cura 2 corações','+15% damage; +20% on bosses; +6% critical; each kill heals 2 hearts'),'medalhao_laminas':('+10% de dano; 8% menos dano recebido; +2 corações; +20% de XP; recarga 8% menor','+10% damage; 8% less damage taken; +2 hearts; +20% XP; 8% shorter cooldowns')}
def _ae(k,j):
    o=(pt,en)[j];f=_x[k][j] if k in _x else o[f'{M}.art.{k}'].replace('%%','%');return f"§5§l{re.sub('§.','',o[f'item.{M}.art_{k}'])}§r\n{f[:1].upper()+f[1:]}\n§8{o[f'{M}.art.{k}.onde']}§r"
IND.append(('guia.artefatos',capitulo(pt[f'{M}.guia.artefatos'],en[f'{M}.guia.artefatos'],[(_ae(k,0),_ae(k,1)) for k in _ba])))
IND.append(('guia.mundo',capitulo(pt[f'{M}.guia.mundo'],en[f'{M}.guia.mundo'],unidades(pt[f'{M}.guia.mundo.texto'],en[f'{M}.guia.mundo.texto']))))
PL=json.load(open(R+'plantas.json'));_pl=[(k,v) for k,v in(PL.items() if isinstance(PL,dict) else [(x['nome'],x) for x in PL])]
def lugar(k,mon=True):return tuple('\n'.join([f'§2§l{o[f"{M}.lugar.{k}"]}§r']+([f'§8{o[f"{M}.lugar.{k}.monstro"]}§r'] if mon else [])+[o[f'{M}.lugar.{k}.onde']])for o in(pt,en))
_ar=[tuple(f'§2§l{o[f"{M}.lugar.{k}"]}§r\n{o[f"{M}.lu.{k}"]}.' for o in(pt,en)) for k in('mestre','colosso','soberano','hidra','tita_areia','senhor_brasas','devorador','forjador')]+[lugar('vila',False)]
_ok=[k for k,_ in _pl if f'{M}.lugar.{k}.monstro' in pt and f'{M}.lugar.{k}.onde' in pt]
print('lugares no livro:',len(_ok))
IND.append(('livro.lugares',capitulo(pt[f'{M}.livro.lugares'],en[f'{M}.livro.lugares'],_ar+[lugar(k) for k in _ok])))
# o índice em duas páginas, com nomes curtos
CURTO=dict(duelo=('Vencer chefes','Beat bosses'),artefatos=('Artefatos','Artifacts'),classes=('Classes e magia','Classes, magic'),armas=('Armas e poderes','Weapons'),lendas=('Lendárias','Legendaries'),duplo=('Duas lâminas','Two blades'),bancada=('Fusões','Fusions'),raridade=('Raridades','Rarities'),armaduras=('Armaduras','Armor'),aliados=('Aliados','Allies'),mochila=('Mochilas','Backpacks'),nivel=('Vida e nível','Life, level'),masmorra=('Masmorra','Dungeon'),lua=('Lua de Sangue','Blood Moon'),vila=('Vilas','Villages'),clas=('Clãs','Clans'),mundo=('Estruturas','Structures'))
for k,(a,b) in CURTO.items():nv('livro.i.'+k,a,b)
nvs(('livro.elementos','Elementos','Elements'),('livro.lugares','Lugares','Places'))
IND=[(k.replace('guia.','livro.i.'),p) for k,p in IND]
_a=[];_n=1
for k,p in IND:
    q=max(linhas('» '+o[f'{M}.{k}']) for o in(pt,en))
    if _n+q>13:break
    _n+=q;_a.append([k,p])
LV[1]['vai']=_a;LV[2]['vai']=[list(x) for x in IND[len(_a):]]
json.dump({'paginas':LV},open(R+'livro.json','w'),ensure_ascii=False,separators=(',',':'))
_mx=[(max(linhas(o[f'{M}.livro.{i}'].replace('%%','%')) for o in(pt,en))+sum(max(linhas('» '+o[f'{M}.{a}']) for o in(pt,en)) for a,_ in f.get('vai',[]))+len(f.get('teclas',[])),i+1) for i,f in enumerate(LV)]
print('livro:',len(LV),'páginas; cheias demais:',[x for x in _mx if x[0]>14])
