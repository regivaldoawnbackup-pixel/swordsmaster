# 7.3: três classes base, a prova do nível 10, atributos por classe e passivas novas; usado por porta.py com uma cópia dos nomes
import colorsys as _cs
_pc=lambda s:s.replace('%','%%')
def _par(k,a,b,c,d):nvs((k,a,b),(k+'.diz',_pc(c),_pc(d)))
# ---------- classes base ----------
nvs(('classe.guerreiro.resumo','Linha de frente: dano forte de perto','Front line: strong melee damage'),
 ('classe.especialista','Especialista','Specialist'),('classe.especialista.resumo','Velocidade e precisão, de perto ou de longe','Speed and precision, near or far'),
 ('classe.conjurador','Conjurador','Conjurer'),('classe.conjurador.resumo','Magia: mana vira dano, controle e cura','Magic: mana becomes damage, control and healing'))
_par('classe.especialista.p0','Primeiro Golpe','First Strike','+30% de dano em quem está com a vida cheia','+30% damage to enemies at full health')
_par('classe.especialista.p1','Pés Atentos','Alert Feet','8% de chance de desviar de ataques','8% chance to dodge attacks')
_par('classe.conjurador.p0','Fonte de Mana','Mana Spring','recupera 2 de mana a mais por segundo','recovers 2 more mana per second')
_par('classe.conjurador.p1','Concentração','Concentration','habilidades causam 15% a mais de dano','abilities deal 15% more damage')
_HB=dict(especialista=[('Corte Relâmpago','Lightning Cut','avança cortando quem estiver no caminho','dashes, cutting everyone in the way',12,5),('Salto Reverso','Reverse Leap','salta para trás sem poder ser ferido; o próximo dano sai 50% mais forte','leaps back, untouchable; the next damage is 50% stronger',14,9),('Leque de Facas','Knife Fan','5 facas voam abertas à frente','5 knives fly out ahead',18,8)],
 conjurador=[('Dardos de Mana','Mana Darts','3 dardos procuram os inimigos à frente','3 darts seek the enemies ahead',12,4),('Pulso','Pulse','fere e afasta todos em volta e os deixa lentos','hurts, pushes away and slows everyone around',18,9),('Canalizar','Channel','em 3 s recupera bastante mana e um pouco de vida','recovers plenty of mana and a little health over 3 s',0,20)])
for _c,_l in _HB.items():
    for _i,(a,b,c,d,m,s) in enumerate(_l):_par(f'hc.{_c}.{_i}',a,b,c,d);acresc('habilidades.txt',f'{_c} {_i} {m} {s}')
# ---------- passivas novas das 7 classes: a quarta (nível 30) e a quinta (nível 60) ----------
for k,a,b,c,d in (
 ('arcano.p3','Eco Arcano','Arcane Echo','usar outra habilidade em até 6 s deixa ela 20% mais forte','using another ability within 6 s makes it 20% stronger'),
 ('arcano.p4','Barreira Rúnica','Runic Barrier','um escudo anula um golpe inteiro e volta depois de 20 s','a shield cancels one whole hit and returns after 20 s'),
 ('guardiao.p3','Guarda Viva','Living Guard','aliados a até 8 blocos recebem 20% menos dano, e você 8% menos','allies within 8 blocks take 20% less damage, and you 8% less'),
 ('guardiao.p4','Contra-Força','Counterforce','cada golpe que você leva dá 6% de dano por 8 s, até 48%','each hit you take gives 6% damage for 8 s, up to 48%'),
 ('sanguinario.p3','Sangria','Bleeding','35% de chance de o golpe deixar o inimigo sangrando','35% chance for a hit to leave the enemy bleeding'),
 ('sanguinario.p4','Renascer Rubro','Crimson Rebirth','derrotar um inimigo com menos de 35% da vida cura 25%','defeating an enemy below 35% health heals 25%'),
 ('invocador.p3','Escolta','Escort','quem fere você leva uma lâmina de volta','whoever hurts you gets a blade in return'),
 ('invocador.p4','Mestre das Lâminas','Blade Master','lâminas, soldados e companheiros batem 30% mais forte','blades, soldiers and companions hit 30% harder'),
 ('arqueira.p3','Mira Paciente','Patient Aim','a flecha em quem está com a vida cheia causa 50% a mais','an arrow on an enemy at full health deals 50% more'),
 ('arqueira.p4','Olho do Falcão','Falcon Eye','cada flecha certeira seguida dá 4% de dano, até 40%','each arrow that hits in a row gives 4% damage, up to 40%'),
 ('guerreiro.p4','Sangue de Batalha','Battle Blood','com 3 inimigos ou mais por perto: +20% de dano e 10% menos dano recebido','with 3 or more enemies near: +20% damage and 10% less damage taken'),
 ('assassino.p4','Golpe Final','Final Blow','abaixo de 20% da vida, o inimigo leva 4 vezes o dano; chefes, 25% a mais','below 20% health, enemies take 4 times the damage; bosses take 25% more')):_par('classe.'+k,a,b,c,d)
nvs(('aviso.barreira','A barreira segurou o golpe!','The barrier held the blow!'))
# ---------- atributos ----------
for k,a,b,c,d in (('furia','Fúria','Rage','até +%s%% de dano, quanto menos vida você tiver','up to +%s%% damage, the less health you have'),('sombra','Golpe Sombrio','Shadow Strike','+%s%% de dano pelas costas','+%s%% damage from behind'),
 ('flecha','Pontaria','Marksmanship','+%s%% de dano das flechas','+%s%% arrow damage'),('comando','Comando','Command','lâminas, soldados e companheiros causam +%s%% de dano','blades, soldiers and companions deal +%s%% damage'),
 ('magia','Poder Mágico','Magic Power','habilidades e magias causam +%s%% de dano','abilities and spells deal +%s%% damage'),('cura','Vigor','Vigor','tudo que cura você rende +%s%%','everything that heals you gives +%s%%'),
 ('espinhos','Espinhos','Thorns','devolve %s%% do dano recebido','returns %s%% of the damage taken')):nvs((f'hab.{k}',a,b),(f'diz.{k}',c,d))
nvs(('foco_classe','Foco da classe: rende 25%% a mais','Class focus: gives 25%% more'),('foco_de','Foco do %s','%s focus'),
 ('diz.velocidade.arco','. Puxa o arco %s%% mais rápido e a flecha voa %s%% mais veloz','. Draws the bow %s%% faster and arrows fly %s%% quicker'),
 ('diz.mana.mago','. Habilidades e magias: +%s%% de dano','. Abilities and spells: +%s%% damage'),('diz.vida.guardiao','. E +%s%% de dano','. And +%s%% damage'),
 ('aviso.devolvidos','Os atributos agora são da sua classe: %s pontos voltaram para você. Aperte %s para usar.','Attributes now belong to your class: %s points came back to you. Press %s to spend them.'))
# ---------- escolha, prova e troca ----------
nvs(('cl.bases','No nível 10 você escolhe a especialização','At level 10 you choose the specialization'),('cl.vira','Vira %s ou %s','Becomes %s or %s'),
 ('cl.confirma.base','Você recebe a arma dela. No nível 10, uma prova abre as duas especializações.','You get its weapon. At level 10, a trial opens its two specializations.'),
 ('cl.sortear.diz','O destino escolhe por você, e a escolha é para sempre. Quer mesmo sortear?','Fate chooses for you, and the choice is forever. Draw anyway?'),
 ('cm.escolha','Escolha a sua especialização','Choose your specialization'),('cm.depois','No nível 10 você escolhe um destes caminhos','At level 10 you choose one of these paths'),
 ('cm.foco','Foco:','Focus:'),('cm.ganha','Ganha na hora: %s e %s','Gained at once: %s and %s'),('cm.ver','Ver tudo','See everything'),('cm.provar','Fazer a prova','Take the trial'),
 ('cm.confirma','Prova: %s','Trial: %s'),('cm.confirma.diz','Um Eco vai aparecer à sua frente e lutar como esta classe. Vença para virar especialista nela. Se perder, pode tentar de novo.','An Echo will appear ahead of you and fight like this class. Win to specialize in it. If you lose, you can try again.'),
 ('cm.herda','%s (metade)','%s (half)'),('cm.troca','Trocar para %s','Switch to %s'),('cm.troca.diz','Gasta um Espelho das Almas. Você vira %s, no mesmo nível, e recebe de volta os talentos. A vocação é escolhida outra vez.','Spends a Soul Mirror. You become %s, at the same level, and get your talents back. The vocation is chosen again.'),
 ('cm.trocar','Usar o Espelho (%s)','Use the Mirror (%s)'),('cm.troca.confirma','O Espelho das Almas se quebra. Quer mesmo trocar?','The Soul Mirror breaks. Switch anyway?'),
 ('prova.eco','Eco: %s','Echo: %s'),('prova.sub','Vença para seguir este caminho','Win to follow this path'),
 ('aviso.eco_ja','Você já está em uma prova','You are already in a trial'),('aviso.eco_fugiu','O Eco se desfez. Abra a aba Classe para tentar de novo.','The Echo faded. Open the Class tab to try again.'),('aviso.eco_perdeu','O Eco venceu desta vez. Você pode tentar de novo.','The Echo won this time. You can try again.'),
 ('aviso.evoluiu','Agora você é %s! As habilidades novas já estão na aba Classe.','You are now %s! The new abilities are in the Class tab.'),('aviso.sem_espelho','Falta um Espelho das Almas','You need a Soul Mirror'),
 ('tl.evolua','Os talentos abrem quando você escolher a especialização, no nível 10','Talents open once you choose your specialization, at level 10'))
for _i in(1,2):pt[f'key.{M}.hab{16+_i}'],en[f'key.{M}.hab{16+_i}']=f'Classe principal: habilidade {_i} da classe base',f'Main class: base class ability {_i}'
item_novo('espelho_almas','Espelho das Almas','Soul Mirror')
pixel('espelho_almas',['.....yyyy.....','...yyoooodyy..','..yoakkkkcody.','.yoakpppvkcod.','.yoakpwpvvkcd.','yoakppppvvkcod','yoakpwpvvvkcod','yoakppvvvdkcod','.yoakvvvddkcd.','.yoaakvddkccd.','..yoaakkkccd..','...yyoccccd...','.....yord.....','......sr......','.....ysod.....','......dd......'],dict(y='fff0a0',o='e0a82c',d='7a4c10',a='bfe8f0',c='4c7c94',k='141028',p='b48cff',w='ffffff',v='7a48d8',s='d0d6e0',r='8a5a1c'))
receita('espelho_almas',['LVL','EML','LVL'] if 0 else ['LVL','EME','LVL'],{'L':IM('laminita'),'V':IM('gema_vazio'),'E':IM('essencia'),'M':IM('moeda_alma')})
acresc('materiais.txt','espelho_almas')
for _o,_a in((pt,'\nClasses base: você começa como Guerreiro, Especialista ou Conjurador. No nível 10, faça a prova na aba Classe: um Eco luta com você, e a vitória abre a especialização. Guerreiro vira Guardião ou Sanguinário; Especialista vira Assassino ou Arqueira; Conjurador vira Arcano ou Invocador. Duas habilidades da base continuam com você, e a primeira passiva dela fica pela metade. Um Guerreiro pode ficar como está e seguir com tudo o que é dele.\nTrocar: o Espelho das Almas troca a especialização pela outra da mesma base.\nAtributos: cada classe tem os seus, e três deles são o foco, que rendem 25% a mais. Vão até 100 pontos; Força, Vitalidade e Mana Máxima não têm limite.'),
 (en,'\nBase classes: you start as Warrior, Specialist or Conjurer. At level 10, take the trial in the Class tab: an Echo fights you, and winning opens the specialization. Warrior becomes Guardian or Bloodletter; Specialist becomes Assassin or Archer; Conjurer becomes Arcane Mage or Summoner. Two base abilities stay with you, and its first passive stays at half strength. A Warrior may stay as is and keep everything.\nSwitching: the Soul Mirror switches your specialization for the other one of the same base.\nAttributes: each class has its own, and three of them are its focus, giving 25% more. They go up to 100 points; Strength, Vitality and Max Mana have no limit.')):_o[f'{M}.guia.classes.texto']+=_a
# ---------- símbolos das duas bases: a moldura das outras com outra cor e outro desenho ----------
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
_simbolo('especialista',.42,.9,['........wh','.......whm','......whm.','.g...whm..','..g.whm...','...ghm....','...ogg....','..oo..g...','.oo....g..','oo........'],dict(w=(240,255,246),h=(150,230,190),m=(70,150,120),g=(236,200,90),o=(140,92,52)))
_simbolo('conjurador',.58,.95,['....ww....','...wllw...','...wllw...','..wllllw..','..lllmml..','.wllmmmmw.','.lllmmddl.','.llmmmddl.','..lmmddl..','...llll...'],dict(w=(240,252,255),l=(140,210,255),m=(60,140,240),d=(30,80,180)))
