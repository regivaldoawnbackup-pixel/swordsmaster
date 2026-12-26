# Textos do painel (tecla K) e lista de missões; usado por porta.py
T={
'key.swordmasters.painel':('Abrir painel','Open panel'),'key.categories.swordmasters':('SwordMasters','SwordMasters'),
'aba.status':('Status','Status'),'aba.habilidades':('Habilidades','Skills'),'aba.missoes':('Missões','Quests'),'aba.guia':('Guia','Guide'),'aba.opcoes':('Opções','Options'),'aba.breve':('Em breve','Coming soon'),
'nivel':('NÍVEL','LEVEL'),'nivel_n':('Nível %s','Level %s'),'xp':('%s/%s XP','%s/%s XP'),'xp_max':('Nível máximo','Max level'),'pontos':('%s pontos','%s points'),'ponto':('1 ponto','1 point'),'sem_pontos':('Sem pontos','No points'),
'subiu':('Nível %s!','Level %s!'),'subiu.sub':('+%s ponto(s)! Abra o painel: %s','+%s point(s)! Open the panel: %s'),'turbo':('XP em dobro: %s min','Double XP: %s min'),
'titulo.100':('Imortal','Immortal'),'titulo.75':('Lenda','Legend'),'titulo.50':('SwordMaster','SwordMaster'),'titulo.35':('Mestre','Master'),'titulo.20':('Duelista','Duelist'),'titulo.10':('Espadachim','Swordsman'),'titulo.1':('Aprendiz','Apprentice'),
'arvore.combate':('Combate','Combat'),'arvore.magia':('Magia','Magic'),'arvore.defesa':('Defesa','Defense'),
'hab.forca':('Força','Strength'),'hab.critico':('Golpe Crítico','Critical Hit'),'hab.execucao':('Execução','Execution'),'hab.roubo':('Roubo de Vida','Life Steal'),
'hab.mana':('Mana Máxima','Max Mana'),'hab.regen':('Fluxo de Mana','Mana Flow'),'hab.economia':('Economia','Thrift'),'hab.recarga':('Recarga Rápida','Quick Recharge'),
'hab.vida':('Vitalidade','Vitality'),'hab.defesa':('Resistência','Toughness'),'hab.agil':('Agilidade','Agility'),'hab.cacador':('Caçador','Hunter'),
'diz.forca':('+%s%% de dano','+%s%% damage'),'diz.critico':('%s%% de chance de dano dobrado','%s%% chance to deal double damage'),'diz.execucao':('+%s%% de dano em quem tem menos de 30%% da vida','+%s%% damage to targets below 30%% health'),'diz.roubo':('Cura %s por golpe','Heals %s per hit'),
'diz.mana':('+%s de mana','+%s mana'),'diz.regen':('+%s de mana por segundo','+%s mana per second'),'diz.economia':('Poderes gastam %s%% menos','Powers cost %s%% less'),'diz.recarga':('Recarga %s%% menor','%s%% shorter cooldowns'),
'diz.vida':('+%s corações','+%s hearts'),'diz.defesa':('%s%% menos dano recebido','%s%% less damage taken'),'diz.agil':('Queda dói %s%% menos','%s%% less fall damage'),'diz.agil.vel':('Velocidade %s','Speed %s'),'diz.agil.desvio':('%s%% de chance de desviar','%s%% chance to dodge'),'diz.cacador':('+%s%% de XP e %s%% de chance de gema extra','+%s%% XP and %s%% chance of an extra gem'),
'agora':('Agora','Now'),'proximo':('Próximo','Next'),'nada':('Nada ainda','Nothing yet'),'maximo':('No máximo','Maxed out'),'max':('Máx','Max'),'escolha':('Toque em uma habilidade','Pick a skill'),'arraste':('Arraste para mover, role para aproximar','Drag to move, scroll to zoom'),
'redistribuir':('Redistribuir','Reset points'),'redistribuir.diz':('Todos os pontos voltam para você gastar de novo. Seu nível e XP continuam iguais.','All points come back for you to spend again. Your level and XP stay the same.'),
'recomecar':('Recomeçar do nível 1','Restart from level 1'),'recomecar.diz':('Seu nível, seu XP e os pontos gastos voltam ao começo. Não dá para desfazer.','Your level, XP and spent points start over. This cannot be undone.'),'confirmar':('Confirmar','Confirm'),'cancelar':('Cancelar','Cancel'),
'raio.ataque':('ATAQUE','ATTACK'),'raio.precisao':('PRECISÃO','PRECISION'),'raio.magia':('MAGIA','MAGIC'),'raio.foco':('FOCO','FOCUS'),'raio.corpo':('CORPO','BODY'),'raio.agilidade':('AGILIDADE','AGILITY'),
'st.vida':('Vida','Health'),'st.mana':('Mana','Mana'),'st.dano':('Dano','Damage'),'st.critico':('Crítico','Critical'),'st.execucao':('Execução','Execution'),'st.roubo':('Roubo de vida','Life steal'),'st.regen':('Mana/s','Mana/s'),'st.custo':('Custo de mana','Mana cost'),'st.recarga':('Recargas','Cooldowns'),'st.defesa':('Dano recebido','Damage taken'),'st.desvio':('Desvio','Dodge'),'st.xp':('XP ganho','XP gain'),'st.frutos':('Corações da Vida','Hearts of Life'),'st.cristais':('Cristais de Mana','Mana Crystals'),
'st.arma':('ARMA NA MÃO','WEAPON IN HAND'),'st.sem_arma':('Nenhuma arma elemental','No elemental weapon'),
'mis.agora':('O QUE FAZER AGORA','WHAT TO DO NOW'),'mis.premio':('Prêmio: %s','Reward: %s'),'mis.feitas':('%s de %s','%s of %s'),'mis.fim':('Você cumpriu todas as missões disponíveis!','You finished every available quest!'),'mis.breve':('Chega em outra versão','Coming in another version'),'mis.cumprida':('Missão cumprida: %s','Quest complete: %s'),
'op.barra':('Barra de vida','Health bar'),'op.barra.diz':('Troca os corações por uma barra. Desligada, voltam os corações.','Replaces hearts with a bar. Turn off to get hearts back.'),'op.efeitos':('Efeitos','Effects'),'op.efeitos.diz':('Quantidade de partículas dos poderes. Vale para o mundo todo.','Amount of power particles. Applies to the whole world.'),'op.efeitos.0':('Completos','Full'),'op.efeitos.1':('Reduzidos','Reduced'),'op.efeitos.2':('Mínimos','Minimal'),
'op.tecla':('Tecla do painel','Panel key'),'op.tecla.diz':('Escolha a tecla que abre esta tela.','Choose the key that opens this screen.'),'op.aperte':('Aperte uma tecla','Press a key'),'op.idioma':('O idioma segue o do Minecraft.','Language follows your Minecraft setting.'),'ligada':('Ligada','On'),'desligada':('Desligada','Off'),
'guia.elementos':('Elementos','Elements'),'guia.minerio':('Minério: %s','Ore: %s'),'guia.golpe':('Golpe','Hit'),'guia.poder':('Poder','Power'),'guia.super':('Superpoder','Superpower'),'guia.passiva':('Passiva','Passive'),
'breve.titulo':('Chegando nas próximas versões','Coming in the next versions'),'breve.classes':('Classes e monarcas','Classes and monarchs'),'breve.artefatos':('Artefatos','Artifacts'),'breve.companheiros':('Companheiros','Companions'),'breve.masmorra':('Masmorra','Dungeon'),'breve.cla':('Clã','Clan'),'breve.estruturas':('Estruturas','Structures'),
'aviso.vida_cheia':('Vida cheia!','Health full!'),'aviso.mana_cheia':('Mana cheia!','Mana full!'),'aviso.turbo':('XP dos monstros em dobro por %s minutos','Double monster XP for %s minutes'),'aviso.limite':('Você já está no limite (%s/%s)','You already reached the limit (%s/%s)'),'aviso.coracao':('+2 corações para sempre! (%s/%s)','+2 hearts forever! (%s/%s)'),'aviso.cristal':('+20 de mana máxima para sempre! (%s/%s)','+20 max mana forever! (%s/%s)'),
}
for e,a,b in (('terra','Terra','Earth'),('vento','Vento','Wind'),('agua','Água','Water'),('veneno','Veneno','Poison'),('gelo','Gelo','Ice'),('fogo','Fogo','Fire'),('raio','Raio','Lightning'),('sangue','Sangue','Blood'),('luz','Luz','Light'),('sombra','Sombra','Shadow'),('astral','Astral','Astral'),('vazio','Vazio','Void'),('caos','Caos','Chaos'),('wither','Wither','Wither'),('dragao','Dragão','Dragon'),('supremo','Supremo','Supreme')):T['elemento.'+e]=(a,b)
onde={'terra':('-20 a 56','-20 to 56'),'vento':('0 a 56','0 to 56'),'agua':('-40 a 56','-40 to 56'),'veneno':('-60 a 16','-60 to 16'),'gelo':('-60 a 30','-60 to 30'),'fogo':('-60 a 10','-60 to 10'),'raio':('-60 a 0','-60 to 0'),'sangue':('-60 a -10','-60 to -10'),'luz':('-60 a -10','-60 to -10'),'sombra':('-60 a -35','-60 to -35')}
pic={0:('qualquer picareta','any pickaxe'),1:('picareta de pedra','stone pickaxe'),2:('picareta de ferro','iron pickaxe'),3:('picareta de diamante','diamond pickaxe')}
for e,(a,b) in onde.items():T['onde.'+e]=(f'camadas {a}, {pic[nivel[e]][0]}',f'layers {b}, {pic[nivel[e]][1]}')
T['onde.astral']=T['onde.vazio']=('no End, picareta de diamante','in the End, diamond pickaxe');T['onde.caos']=('no Nether, camadas 8 a 22, picareta de diamante','in the Nether, layers 8 to 22, diamond pickaxe')
T['onde.wither']=('Fragmentos soltos pelo Wither','Fragments dropped by the Wither');T['onde.dragao']=('Dragonita solta pelo Dragão do End','Dragonite dropped by the Ender Dragon');T['onde.supremo']=('materiais de chefes que ainda vão chegar','materials from bosses still to come')
G=[('armas','espada_fogo','Armas e poderes','Weapons and powers',
'O botão direito solta o poder (20 de mana). Agachado, solta o superpoder (50 de mana).|Nível II: fusão + arma + netherita. Soma o bônus do outro elemento.|Nível III: núcleo + arma II + netherita. Soma também o golpe dele e o Eco nos poderes.|Nível IV: 4 Dragonitas nos cantos e 4 Fragmentos do Wither em volta da arma. Cada inimigo derrotado tira 2 s das recargas.|Nível V: 4 Essências Primordiais em volta da arma. A cada 6 golpes, os dois elementos explodem.',
'Right-click releases the power (20 mana). Sneaking releases the superpower (50 mana).|Level II: fusion + weapon + netherite. Adds the bonus of the other element.|Level III: core + weapon II + netherite. Also adds its hit and the Echo on powers.|Level IV: 4 Dragonite in the corners and 4 Wither Fragments around the weapon. Each kill cuts 2 s off cooldowns.|Level V: 4 Primordial Essences around the weapon. Every 6 hits, both elements explode.'),
('bancada','bancada_fusao','Bancada, fusões e núcleos','Fusion Table, fusions and cores',
'Bancada de Fusão, na bancada comum: ametista, diamante, ametista; obsidiana, bancada, obsidiana; 3 obsidianas.|Fusão, na Bancada de Fusão: as duas pedras cruzadas em 2x2. Faz 2.|Núcleo, na bancada comum: 4 fusões iguais em volta de 1 diamante.|Essência Primordial, na Bancada de Fusão: Dragonita nos cantos, Fragmentos do Wither nos lados e netherita no meio.|Trocar o par: arma II + outra fusão, ou arma III no meio de duas fusões.|A arma melhorada mantém encantamentos e desgaste.',
'Fusion Table, in a crafting table: amethyst, diamond, amethyst; obsidian, crafting table, obsidian; 3 obsidian.|Fusion, in the Fusion Table: both gems crossed in 2x2. Makes 2.|Core, in a crafting table: 4 equal fusions around 1 diamond.|Primordial Essence, in the Fusion Table: Dragonite in the corners, Wither Fragments on the sides and netherite in the middle.|Change the pair: weapon II + another fusion, or weapon III between two fusions.|Upgraded weapons keep enchantments and wear.'),
('nivel','coracao_vida','Vida, mana e nível','Health, mana and level',
'O nível só sobe derrotando monstros em que você bateu. Um zumbi vale 15 de XP, um Enderman 35, um Warden 1000.|Cada nível dá 1 ponto, e a cada 5 níveis vem 1 a mais.|A mana começa em 100 e volta 2 por segundo. Cada inimigo derrotado devolve 5.|Coração da Vida: +2 corações para sempre, até 10 vezes.|Cristal de Mana: +20 de mana para sempre, até 10 vezes.|Pergaminho de XP: XP em dobro por 10 minutos.',
'Your level only goes up by defeating monsters you hit. A zombie is worth 15 XP, an Enderman 35, a Warden 1000.|Each level gives 1 point, plus 1 extra every 5 levels.|Mana starts at 100 and returns 2 per second. Each kill returns 5.|Heart of Life: +2 hearts forever, up to 10 times.|Mana Crystal: +20 mana forever, up to 10 times.|XP Scroll: double XP for 10 minutes.')]
for i,_,a,b,c,d in G:T['guia.'+i]=(a,b);T[f'guia.{i}.texto']=(c.replace('|','\n'),d.replace('|','\n'))
for k,(a,b) in T.items():
    q=k if k.startswith('key.') else M+'.'+k
    pt[q],en[q]=a,b
# missoes
js=open(BP+'scripts/missoes.js',encoding='utf-8').read();tx=open(BP+'scripts/textos.js',encoding='utf-8').read()
arr=lambda n:json.loads(re.search(r'export const '+n+r' ?= ?(\[.*?\]);?\n?(?=export|$)',tx,re.S).group(1))
Tp,Te=arr('PT'),arr('EN')
cod=lambda s:int(re.search(r'\\u000e([0-9a-z]+)',s).group(1),36)
prontas=set('gema arma nivel5 bancada arma2 arma3 fruto wither dragao nivel50 vazio arma5 nivel100'.split())
bloco=js[js.index('const CAPITULOS'):js.index('const TODAS')]
cap=-1;L=[]
for l in bloco.split('\n'):
    m=re.search(r'\{ nome: "([^"]+)", missoes',l)
    if m:cap+=1;pt[f'{M}.capitulo.{cap}'],en[f'{M}.capitulo.{cap}']=Tp[cod(m.group(1))],Te[cod(m.group(1))];continue
    m=re.search(r'id: "(\w+)", nome: "([^"]+)", como: "([^"]+)".*moedas: (\d+), da: (\[\[.*\]\])',l)
    if not m:continue
    i,a,b,mo,da=m.groups()
    da=re.sub(r'g\("(\w+)"\)',r'"gema_\1"',da);da=dict(json.loads(da));da['moeda_alma']=da.get('moeda_alma',0)+int(mo)
    f=lambda t:re.sub('§.','',t).replace('neste livro','no painel').replace('in this book','in the panel').replace('no Livro de Habilidades','no painel').replace('no livro','no painel')
    for lg,A in((pt,Tp),(en,Te)):lg[f'{M}.missao.{i}']=f(A[cod(a)]);lg[f'{M}.missao.{i}.como']=f(A[cod(b)])
    L.append(' '.join([str(cap),i,'1' if i in prontas else '0']+[f'{k}*{v}' for k,v in da.items() if v]))
open(R+'missoes.txt','w').write('\n'.join(L)+'\n')
print(len(L),'missoes',sum(l.split()[2]=='1' for l in L),'prontas')
