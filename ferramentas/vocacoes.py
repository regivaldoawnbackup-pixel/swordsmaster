# As doze vocações do nível 100: nome, resumo, bônus, passiva e habilidade; usado por porta.py
_CL='guerreiro assassino arcano guardiao sanguinario invocador arqueira'.split()
_VOC=[
 ('berserker','Berserker','Berserker','Quanto mais ferido, mais perigoso.','The more wounded, the more dangerous.','+12% de dano, +1% de roubo de vida, +2 corações','+12% damage, +1% life steal, +2 hearts',
  'Sangue Quente','Hot Blood','Abaixo de metade da vida, causa 35% a mais de dano. Cada inimigo derrotado cura 8%.','Below half health, deals 35% more damage. Each enemy defeated heals 8%.',
  'Fúria Titânica','Titan Fury','Por 8 segundos, bate 50% mais forte, corre e ataca mais rápido, e queima quem estiver por perto.','For 8 seconds, hits 50% harder, runs and attacks faster, and burns whoever is near.'),
 ('cavaleiro','Cavaleiro','Knight','A linha de frente, que protege quem está atrás.','The front line, protecting those behind.','+10% de defesa, +5 corações, +4% de dano','+10% defense, +5 hearts, +4% damage',
  'Juramento','Oath','Recebe 15% menos dano, e 30% menos agachado ou com o escudo levantado.','Takes 15% less damage, and 30% less while sneaking or blocking.',
  'Investida Real','Royal Charge','Cinco lanças de luz avançam lado a lado e empurram tudo. Os aliados ganham corações dourados.','Five spears of light advance side by side and push everything. Allies gain golden hearts.'),
 ('ceifador','Ceifador','Reaper','Aparece quando a luta está no fim.','Shows up when the fight is ending.','+8% de crítico, +8% de dano','+8% critical, +8% damage',
  'Sentença','Sentence','Causa 60% a mais em quem tem menos de 30% da vida. Cada morte adianta as habilidades em 3 segundos.','Deals 60% more to those below 30% health. Each kill speeds up abilities by 3 seconds.',
  'Colheita Final','Final Harvest','Marca até 8 inimigos e, dois segundos depois, corta todos. Em quem está fraco, o dano dobra.','Marks up to 8 enemies and, two seconds later, cuts them all. The damage doubles on the weak.'),
 ('duelista','Duelista','Duelist','Um alvo por vez, sem deixar respirar.','One target at a time, with no room to breathe.','+8% de desvio, +5% de crítico, +4% de dano','+8% dodge, +5% critical, +4% damage',
  'Cadência','Cadence','Golpes seguidos no mesmo inimigo batem cada vez mais forte, até 40% a mais.','Consecutive hits on the same enemy get stronger, up to 40% more.',
  'Mil Estocadas','Thousand Thrusts','Chega ao inimigo, dá 16 estocadas sem poder ser ferido e termina com um corte pesado.','Reaches the enemy, lands 16 thrusts without being hurt and ends with a heavy cut.'),
 ('elementalista','Elementalista','Elementalist','Fogo, gelo, raio e terra na mesma mão.','Fire, ice, lightning and earth in the same hand.','+15% de dano mágico, +60 de mana','+15% magic damage, +60 mana',
  'Sobrecarga','Overcharge','Habilidades e magias causam 25% a mais de dano.','Abilities and spells deal 25% more damage.',
  'Conjunção','Conjunction','Quatro elementos caem no mesmo ponto, um depois do outro: queima, congela, enfraquece e levanta.','Four elements strike the same spot, one after another: burn, freeze, weaken and lift.'),
 ('cronomante','Cronomante','Chronomancer','O tempo trabalha para ele.','Time works for them.','+10% de recarga, +40 de mana, +1 de mana por segundo','+10% cooldown, +40 mana, +1 mana per second',
  'Fluxo','Flow','As habilidades voltam 15% mais cedo.','Abilities return 15% sooner.',
  'Parar o Tempo','Stop Time','Prende os inimigos em volta por 5 segundos, e o golpe vem quando o tempo volta. Chefes resistem mais. Adianta as suas recargas.','Holds the enemies around for 5 seconds, and the blow lands when time returns. Bosses resist more. Speeds up your cooldowns.'),
 ('paladino','Paladino','Paladin','Bate com a luz e cura com ela.','Strikes with the light and heals with it.','+6 corações, +6% de dano','+6 hearts, +6% damage',
  'Bênção','Blessing','A cada 5 segundos, cura 4% da vida de quem estiver por perto. Causa 30% a mais em mortos-vivos.','Every 5 seconds, heals 4% of the health of those near. Deals 30% more to the undead.',
  'Martelo do Céu','Heaven Hammer','Um martelo de luz cai onde você mira, com dano enorme, e cura os aliados em 30% da vida.','A hammer of light falls where you aim, with huge damage, and heals allies by 30% of their health.'),
 ('bastiao','Bastião','Bastion','Uma muralha que devolve o golpe.','A wall that hits back.','+12% de defesa, +10% de espinhos, +3 corações','+12% defense, +10% thorns, +3 hearts',
  'Muralha','Rampart','Apara um golpe em cada cinco. Abaixo de metade da vida, recebe 30% menos dano.','Parries one hit in five. Below half health, takes 30% less damage.',
  'Fortaleza Viva','Living Fortress','Atrai todos os inimigos por 8 segundos, recebe bem menos dano e termina num terremoto.','Draws every enemy for 8 seconds, takes far less damage and ends in an earthquake.'),
 ('vampiro','Vampiro','Vampire','Vive do que tira dos outros.','Lives on what it takes from others.','+2% de roubo de vida, +3 corações, +8% de dano à noite','+2% life steal, +3 hearts, +8% damage at night',
  'Sanguessuga','Leech','Cada golpe cura 5% do dano, e cada morte dá corações dourados.','Each hit heals 5% of the damage, and each kill gives golden hearts.',
  'Enxame','Swarm','Morcegos de sangue rodam por 6 segundos, mordem três inimigos por vez e trazem a vida para você.','Blood bats swirl for 6 seconds, biting three enemies at a time and bringing the life to you.'),
 ('hemomante','Hemomante','Hemomancer','O próprio sangue é a arma.','Their own blood is the weapon.','+10% de dano mágico, +8% de dano','+10% magic damage, +8% damage',
  'Pacto','Pact','Habilidades gastam 40% menos mana. Quanto menos vida, mais dano, principalmente nas habilidades.','Abilities cost 40% less mana. The less health, the more damage, mostly on abilities.',
  'Explosão Carmesim','Crimson Burst','Troca um quinto da vida por uma explosão que murcha tudo em volta.','Trades a fifth of the health for a blast that withers everything around.'),
 ('comandante','Comandante','Commander','Nunca luta sozinho.','Never fights alone.','+3 corações, +5% de defesa, +5% de recarga','+3 hearts, +5% defense, +5% cooldown',
  'Legião','Legion','Em luta, um soldado se junta a você a cada 15 segundos.','In combat, a soldier joins you every 15 seconds.',
  'Estandarte de Guerra','War Banner','Finca um estandarte por 12 segundos: soldados aparecem, os aliados perto dele batem 40% mais forte e os inimigos se ferem.','Plants a banner for 12 seconds: soldiers appear, allies near it hit 40% harder and enemies are hurt.'),
 ('armeiro','Armeiro','Armorer','Cem lâminas, uma vontade só.','A hundred blades, a single will.','+6% de dano, +10% de dano mágico','+6% damage, +10% magic damage',
  'Arsenal Vivo','Living Arsenal','As lâminas que atacam sozinhas causam 80% a mais de dano.','The blades that attack on their own deal 80% more damage.',
  'Chuva de Lâminas','Rain of Blades','Trinta lâminas caem sobre a área que você mira, por 3 segundos.','Thirty blades fall on the area you aim at, for 3 seconds.'),
 ('atiradora','Atiradora','Sharpshooter','Quanto mais longe, melhor.','The farther, the better.','+10% de crítico, +15% de dano de flecha, +4% de dano','+10% critical, +15% arrow damage, +4% damage',
  'Olho de Águia','Eagle Eye','A partir de 8 blocos, cada bloco de distância aumenta o dano, até 50% a mais.','Beyond 8 blocks, each block of distance adds damage, up to 50% more.',
  'Tiro Celeste','Sky Shot','Mira por um segundo e solta um feixe de luz que atravessa tudo em até 70 blocos.','Aims for a second and releases a beam of light that pierces everything up to 70 blocks.'),
 ('cacadora','Caçadora','Huntress','A presa nunca está sozinha com ela.','The prey is never alone with her.','+6% de desvio, +2 corações, +8% de dano de flecha, +5% de dano','+6% dodge, +2 hearts, +8% arrow damage, +5% damage',
  'Instinto','Instinct','Causa 25% a mais em quem está marcado ou lento. Cada morte dá velocidade e adianta as habilidades em 2 segundos.','Deals 25% more to marked or slowed enemies. Each kill gives speed and speeds up abilities by 2 seconds.',
  'Revoada','Falcon Flock','Falcões de vento giram por 6 segundos, mergulham em três inimigos por vez e os marcam.','Wind falcons circle for 6 seconds, dive on three enemies at a time and mark them.')]
_pc=lambda s:s.replace('%','%%')
for _i,(_k,_a,_b,_c,_d,_e,_f,_g,_h,_j,_l,_m,_n,_o,_p) in enumerate(_VOC):
    nvs((f'voc.{_k}',_a,_b),(f'voc.{_k}.resumo',_c,_d),(f'voc.{_k}.soma',_pc(_e),_pc(_f)),(f'voc.{_k}.p',_g,_h),(f'voc.{_k}.p.diz',_pc(_j),_pc(_l)))
    _q=f'hc.{_CL[_i//2]}.{6+_i%2}';nvs((_q,_m,_n),(_q+'.diz',_pc(_o),_pc(_p)))
nvs(('voc.escolha','Escolha a sua vocação','Choose your vocation'),('voc.depois','Vocação: no nível 100 você escolhe um destes caminhos','Vocation: at level 100 you choose one of these paths'),('voc.seguir','Seguir','Follow'),
 ('voc.confirma','Seguir o caminho: %s','Follow the path: %s'),('voc.confirma.diz','Essa escolha é para sempre. O outro caminho se fecha.','This choice is forever. The other path closes.'),('aviso.aparou','Aparou!','Parried!'),
 ('op.brasao','Brasão da vocação','Vocation crest'),('op.brasao.diz','O emblema que flutua nas suas costas. Todos veem.','The emblem floating on your back. Everyone sees it.'))
pt[f'key.{M}.hab16'],en[f'key.{M}.hab16']='Classe principal: habilidade da vocação','Main class: vocation ability'
for _o,_a in((pt,'\nVocação: no nível 100, a classe principal escolhe um de dois caminhos, na aba Classe. Cada um dá atributos, uma passiva, uma habilidade a mais e um brasão nas costas, que dá para esconder em Opções. São 14 ao todo, e a escolha é para sempre.'),(en,'\nVocation: at level 100, the main class chooses one of two paths, in the Class tab. Each gives attributes, a passive, one more ability and a crest on your back, which you can hide in Options. There are 14 in all, and the choice is forever.')):_o[f'{M}.guia.classes.texto']+=_a
