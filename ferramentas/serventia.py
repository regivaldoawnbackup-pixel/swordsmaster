# Para que serve e como conseguir cada item do mod, para o JEI (e qualquer outra tela que queira mostrar).
# Sai em serventia.txt: um grupo por linha, "número item item ...", com os textos em swordmasters.serve.N e swordmasters.onde.N
_limpo=lambda s:re.sub('§.','',re.sub(r'^§.\[[^\]]*\]§. ?|^\[[^\]]*\] ?','',s))
_nm=lambda i:(_limpo(pt.get(f'item.{M}.{i}') or pt[f'block.{M}.{i}']),_limpo(en.get(f'item.{M}.{i}') or en[f'block.{M}.{i}']))
_todos=[k.split('.',2)[2] for k in pt if re.match(rf'(item|block)\.{M}\.[a-z0-9_]+$',k) and not (k.startswith('block.') and f'item.{M}.'+k.split('.',2)[2] in pt)]
_feitos=set()
for _p in glob.glob(f'{R}data/{M}/recipe/*.json'):
    _r=json.load(open(_p)).get('result');_r=_r.get('id','') if isinstance(_r,dict) else _r or '';_feitos.add(_r.split(':')[-1])
# quem derruba o quê
_cai={}
for _l in open(R+'monstros.txt',encoding='utf-8'):
    _c=_l.split()
    if len(_c)<17 or _c[16]=='-':continue
    for _s in _c[16].split(','):
        _q=_s.split('*')
        for _i in _q[0].split('/'):_cai.setdefault(_i,[]).append(_c[0])
_ent=lambda e:(_limpo(pt[f'entity.{M}.{e}']),_limpo(en[f'entity.{M}.{e}']))
# camada e lugar de cada minério, lidos da própria geração do mundo
_LUG=dict(caos=('Nether','the Nether'),violanio=('Nether','the Nether'),astral=('End, nas ilhas','the End islands'),vazio=('End, nas ilhas','the End islands'),douranio=('End, nas ilhas','the End islands'),rubranio=('End, nas ilhas','the End islands'),reinita=('Reino Partido','the Sundered Realm'))
_RICO=dict(fogo=('no deserto','deserts'),gelo=('na neve','snowy lands'),agua=('nos rios e oceanos','rivers and oceans'),raio=('na savana','savannas'),vento=('nas montanhas','mountains'),terra=('nas planícies','plains'),veneno=('no pântano e na selva','swamps and jungles'),luz=('no prado e na cerejeira','meadows and cherry groves'),sombra=('na floresta escura','dark forests'),sangue=('na taiga','taigas'))
def _camada(e):
    for p in json.load(open(f'{R}data/{M}/worldgen/placed_feature/veio_{e}.json'))['placement']:
        h=p.get('height')
        if h:
            a,b=h['min_inclusive']['absolute'],h['max_inclusive']['absolute'];l=_LUG.get(e,('mundo normal','the Overworld'));r=_RICO.get(e)
            return (f'Minério do {l[0]}, da camada {a} à {b}; o melhor é perto da {(a+b)//2}.'+(f' Tem mais {r[0]}.' if r else ''),f'Ore in {l[1]}, from layer {a} to {b}; best near {(a+b)//2}.'+(f' More common in {r[1]}.' if r else ''))
_EL='terra agua vento veneno gelo fogo raio sangue luz sombra astral vazio caos'.split();_e='('+'|'.join(_EL)+')';_m='(cinzanio|verdanio|azuranio|violanio|douranio|rubranio)'
_cam=('A aba "Caminho da peça" mostra todos os níveis e o que cada um pede.','The "Gear path" tab shows every level and what it takes.')
_pod=('Botão direito solta o poder (20 de mana); agachado, o superpoder (50). ','Right-click uses the power (20 mana); sneaking, the super power (50). ')
_br=('Em baús: quanto mais perigoso o lugar, melhor.','In chests: the more dangerous the place, the better.')
_bn=('Só no modo criativo ou por comando.','Only in creative mode or by command.')
_dsup=('Para o nível II: Soberanita + ela + 1 Essência Primordial, na bancada de ferraria.','For level II: Sovereignite + this + 1 Primordial Essence, in the smithing table.')
_dois=('Para o nível II: a pedra do elemento + ela + 1 barra de netherite, na bancada de ferraria.','For level II: the stone of the element + this + 1 netherite ingot, in the smithing table.')
_const=('Bloco de construção.','Building block.')
# regra, para que serve (pt, en), como conseguir (pt, en); a primeira que servir vale
_SV=[
 (r'pacto_dupla',('Faz de você e um amigo uma dupla: missões a dois, mais força lado a lado e o chamado até o parceiro.','Makes you and a friend a duo: missions for two, more strength side by side and the call to your partner.')),
 (r'elo_ouro',('Oito deles e uma Gema da Luz fazem o Laço Dourado.','Eight of them and a Light Gem make the Golden Bow.'),('Cumpra missões em dupla: uma para cada missão, mais nas de elite e de chefe.','Complete duo missions: one per mission, more for elite and boss ones.')),
 (r'luva_desafio',('Propõe um duelo a outro jogador, com aposta em Moedas das Almas. Mostra também o ranking.','Proposes a duel to another player, with a stake in Soul Coins. Also shows the ranking.')),
 (r'ferro_celeste',('Faz as Rédeas do Cavalo de Guerra, a Ampulheta Celeste e a Estrela Cadente, e leva 4 barras de Dourânio a 2 de Rubrânio.','Makes the War Horse Reins, the Celestial Hourglass and the Shooting Star, and turns 4 Dorium ingots into 2 Rubrium ones.'),('Quebre os meteoritos que caem na Chuva de Meteoros, com picareta de diamante. O Caravaneiro também vende.','Break the meteorites that fall in the Meteor Shower, with a diamond pickaxe. The Caravan Master also sells it.')),
 (r'meteorito',('Quebre com picareta de diamante para pegar Ferro Celeste. Com Toque Suave, vira um bloco que brilha.','Break it with a diamond pickaxe to get Celestial Iron. With Silk Touch, it is a glowing block.'),('Cai na Chuva de Meteoros, à noite, no mundo normal.','Falls in the Meteor Shower, at night, in the Overworld.')),
 (r'ampulheta_celeste',('Chama um evento: Chuva de Meteoros (noite), Eclipse ou Caravana (dia). Agachado troca qual.','Calls an event: Meteor Shower (night), Eclipse or Caravan (day). Sneaking switches which.')),
 (r'redeas_[a-z]+',('Botão direito chama a montaria e já põe você em cima; usar de novo guarda.','Right-click calls the mount with you on it; using it again dismisses it.')),
 (r'espada_supremo.*',('A espada mais forte do mod. '+_pod[0]+_cam[0],'The strongest sword in the mod. '+_pod[1]+_cam[1])),
 (r'espada_(wither|dragao)(_.*)?',(_pod[0]+'Já começa mais forte que as elementais. '+_cam[0],_pod[1]+'Starts out stronger than the elemental ones. '+_cam[1])),
 (r'espada_[a-z]+',('Arma elemental, nível I. '+_pod[0]+'Para o nível II: uma pedra de fusão do elemento + ela + 1 barra de netherite, na Bancada de Fusão ou na de ferraria.','Elemental weapon, level I. '+_pod[1]+'For level II: a fusion stone of its element + this + 1 netherite ingot, in the Fusion Bench or the smithing table.')),
 (r'espada_[a-z]+_2.*',('Nível II: soma o bônus do segundo elemento. '+'Para o nível III: um núcleo + ela + 1 barra de netherite.','Level II: adds the bonus of the second element. For level III: a core + this + 1 netherite ingot.')),
 (r'espada_[a-z]+_3.*',('Nível III: soma o golpe do segundo elemento e o Eco nos poderes. Para o nível IV: 4 Dragonitas nos cantos e 4 Fragmentos de Estrela do Wither em volta, na Bancada de Fusão.','Level III: adds the hit of the second element and Echo to the powers. For level IV: 4 Dragonites in the corners and 4 Wither Star Shards around it, in the Fusion Bench.')),
 (r'espada_[a-z]+_4.*',('Nível IV: cada inimigo derrotado tira 2 s das recargas. Para o nível V: 4 Essências Primordiais em volta, na Bancada de Fusão.','Level IV: each enemy defeated takes 2 s off the cooldowns. For level V: 4 Primordial Essences around it, in the Fusion Bench.')),
 (r'espada_(fogo|vento|sangue)_5.*',('Nível V, o último: a cada 6 golpes, os dois elementos explodem. As katanas V de Fogo, Vento e Sangue formam juntas a Trindade das Lâminas.','Level V, the last: every 6 hits, both elements explode. The level V Fire, Wind and Blood katanas together form the Blade Trinity.')),
 (r'espada_[a-z]+_5.*',('Nível V, o último: a cada 6 golpes, os dois elementos explodem.','Level V, the last: every 6 hits, both elements explode.')),
 (r'trindade_.*',('Três katanas em uma. Botão direito troca de katana; agachado, solta o poder. As outras duas giram em volta de você, e dois pulos fazem voar.','Three katanas in one. Right-click switches katana; sneaking uses the power. The other two orbit around you, and a double jump lets you fly.'),('Bancada de Fusão com as katanas V de Fogo, Vento e Sangue, ou 10% de chance ao vencer o Mestre das Lâminas. Troque de katana com o botão direito.','Fusion Bench with the level V Fire, Wind and Blood katanas, or a 10% chance from the Blade Master. Switch katana with right-click.')),
 (r'fusao_.*',('Pedra de fusão: leva a espada e a armadura do elemento ao nível II e entra nos núcleos do nível III.','Fusion stone: takes the sword and armor of the element to level II and goes into the level III cores.')),
 (r'nucleo_areia',('Material de chefe: faz o Punho do Titã e o selo do Forjador.','Boss material: makes the Titan Fist and the Smith Seal.')),
 (r'nucleo_(?!forjado).*',('Leva a arma e a armadura do elemento do nível II ao nível III.','Takes the weapon and armor of the element from level II to level III.')),
 (rf'gema_{_e}',('Pedra elemental, a base de tudo: espadas, adagas, martelos, arcos, cajados, escudos, armaduras e ferramentas do elemento. Na Bancada de Criação, 2 gemas iguais e um núcleo viram 2 runas comuns.','Elemental stone, the base of everything: swords, daggers, hammers, bows, staves, shields, armor and tools of the element. At the Creation Bench, 2 equal gems and a core become 2 common runes.'),'GEMA'),
 (rf'pedra_{_e}_\d',('Runa: guarda um encantamento e entra em armas e armaduras na Bancada de Infusão. Quanto mais rara, mais forte. Da Ultra Rara em diante, ela desperta nas armas.','Rune: holds an enchantment and goes into weapons and armor at the Infusion Bench. The rarer, the stronger. From Ultra Rare on, it awakens in weapons.'),('Bancada de Criação: 2 gemas iguais e um núcleo comum dão 2 runas comuns; 2 runas iguais e o núcleo seguinte dão uma mais rara. Às vezes sai ao minerar, e vem em baús.','Creation Bench: 2 equal gems and a common core give 2 common runes; 2 equal runes and the next core give a rarer one. Sometimes drops from mining, and comes in chests.')),
 (rf'minerio_{_e}(_profundo)?',('Dá a pedra do elemento, e às vezes uma mais rara. Fortuna ajuda.','Gives the stone of the element, and sometimes a rarer one. Fortune helps.'),'MINERIO'),
 (rf'minerio_{_m}(_profundo)?',('Dá o metal bruto: derreta para fazer a barra, usada nas Bancadas de Criação e de Infusão.','Gives the raw metal: smelt it into the ingot used in the Creation and Infusion Benches.'),'MINERIO'),
 (r'minerio_reinita',('Dá Reinita, material do Reino Partido.','Gives Reinite, a material of the Sundered Realm.'),'MINERIO'),
 (rf'cristal_{_e}',('Enfeite que brilha. Ao quebrar, às vezes dá a pedra do elemento.','A glowing decoration. Breaking it sometimes gives the stone of the element.'),('Cresce nos filões que dão para uma caverna e dentro dos geodos. Toque Suave leva o cristal inteiro.','Grows on veins that open into a cave and inside geodes. Silk Touch takes the whole crystal.')),
 (rf'bruto_{_m}',('Derreta na fornalha para fazer a barra.','Smelt it in a furnace to make the ingot.'),'METAL'),
 (r'barra_celestanio',('Faz o Núcleo Rúnico Divino e paga a infusão das runas Divinas.','Makes the Divine Rune Core and pays for infusing Divine runes.')),
 (rf'barra_{_m}',('Faz núcleos rúnicos na Bancada de Criação e paga a infusão: 3 barras por runa.','Makes rune cores at the Creation Bench and pays for infusions: 3 ingots per rune.')),
 (r'joia_\d',('Núcleo Rúnico: entalha e funde runas na Bancada de Criação e prende runas nas armas na Bancada de Infusão.','Rune Core: carves and fuses runes at the Creation Bench and sets runes into weapons at the Infusion Bench.'),('Bancada de Criação: 2 barras iguais e o núcleo anterior (o primeiro usa ametista). Também cai dos chefes.','Creation Bench: 2 equal ingots and the previous core (the first uses amethyst). Also drops from bosses.')),
 (r'lua_errante(_\d)?',('Machado que se lança e volta sozinho para a mão, ferindo na ida e na volta. São sete raridades, da Lua Nova ao Eclipse: cada uma atravessa mais inimigos e bate mais forte.','Axe that is thrown and returns to your hand by itself, hitting on the way out and back. It has seven rarities, from New Moon to Eclipse: each one goes through more enemies and hits harder.'),('A primeira sai na mesa de trabalho. As outras, na Bancada de Fusão, a partir da anterior, e as runas dela continuam.','The first is made at the crafting table. The others, at the Fusion Table from the previous one, and its runes stay.')),
 (r'coroa_vazia',('Use a partir do nível 35: ela sorteia se um dos 10 monarcas aceita você. Pode não vir ninguém, mas cada falha aumenta a chance da próxima, de 25% até 75%.','Use from level 35: it draws whether one of the 10 monarchs accepts you. Nobody may come, but each failure raises the chance of the next, from 25% to 75%.'),None),
 (r'espelho_almas',('Troca a sua especialização pela outra da mesma classe base, na aba Classe do painel.','Switches your specialization for the other one of the same base class, in the Class tab.'),None),
 (r'dragonita',('Faz as armas do Dragão, a Essência Primordial e o nível IV das espadas e armaduras.','Makes the Dragon weapons, the Primordial Essence and level IV swords and armor.'),('Cai do Dragão do End, de 12 a 26. O Mercador das Almas também vende.','Drops from the Ender Dragon, 12 to 26. The Soul Merchant also sells it.')),
 (r'fragmento_wither',('Faz as armas do Wither, a Essência Primordial e o nível IV das espadas e armaduras.','Makes the Wither weapons, the Primordial Essence and level IV swords and armor.'),('Cai do Wither, de 12 a 26. O Mercador das Almas também vende.','Drops from the Wither, 12 to 26. The Soul Merchant also sells it.')),
 (r'essencia',('Leva espadas e armaduras ao nível V e entra na Trindade das Lâminas.','Takes swords and armor to level V and goes into the Blade Trinity.')),
 (r'laminita',('Vai nos cantos da Trindade das Lâminas, evolui a Espada do Vazio e faz o livro de Pilhagem IV.','Goes in the corners of the Blade Trinity, upgrades the Void Sword and makes the Looting IV book.'),('Cai do Mestre das Lâminas. O Mercador e o Ferreiro Elemental também vendem.','Drops from the Blade Master. The Merchant and the Elemental Smith also sell it.')),
 (r'primordita',('Evolui a Espada do Vazio e faz o livro de Pilhagem V.','Upgrades the Void Sword and makes the Looting V book.'),('Cai do Colosso Primordial. O Mercador das Almas também vende.','Drops from the Primordial Colossus. The Soul Merchant also sells it.')),
 (r'soberanita',('Faz e evolui o equipamento Supremo.','Makes and upgrades the Supreme gear.'),('Cai do Soberano do Vazio na forma verdadeira. O Mercador das Almas também vende.','Drops from the true form of the Void Sovereign. The Soul Merchant also sells it.')),
 (r'lamina_vazio',('Uma das três partes da Espada do Vazio: junte com o Punhal Primordial e o Cabo do Mestre.','One of the three parts of the Void Sword: join it with the Primordial Dagger and the Master Hilt.')),
 (r'punhal_primordial',('Uma das três partes da Espada do Vazio.','One of the three parts of the Void Sword.'),('Cai do Colosso Primordial.','Drops from the Primordial Colossus.')),
 (r'cabo_mestre',('Uma das três partes da Espada do Vazio, e o centro da Trindade das Lâminas.','One of the three parts of the Void Sword, and the center of the Blade Trinity.'),('Cai do Mestre das Lâminas.','Drops from the Blade Master.')),
 (r'moeda_alma',('O dinheiro do mod: compre do Mercador das Almas e dos aldeões do mod.','The money of the mod: buy from the Soul Merchant and the villagers of the mod.'),('Venda pedras ao Mercador, faça a caçada do Quadro de Caça, vença o Conde Rubro e lute na Lua de Sangue.','Sell stones to the Merchant, do the Hunting Board hunt, beat the Crimson Count and fight in the Blood Moon.')),
 (r'elixir_vida',('Beba para recuperar vida na hora.','Drink to recover health at once.'),('Baús, Mercador das Almas e Caçador da vila.','Chests, Soul Merchant and the village Hunter.')),
 (r'elixir_mana',('Beba para recuperar mana na hora.','Drink to recover mana at once.'),('Baús, Mercador das Almas e Arcanista da vila.','Chests, Soul Merchant and the village Arcanist.')),
 (r'coracao_vida',('Dá 2 corações para sempre, sem limite de vezes.','Gives 2 hearts forever, with no limit.'),('Cai do Ent da Vida. Também na masmorra, em baús, no Mercador e no Caçador.','Drops from the Life Ent. Also in the dungeon, in chests, from the Merchant and the Hunter.')),
 (r'cristal_mana',('Dá 20 de mana para sempre, sem limite de vezes.','Gives 20 mana forever, with no limit.'),('Cai da Medusa Arcana. Também em baús, no Mercador e no Arcanista.','Drops from the Arcane Jellyfish. Also in chests, from the Merchant and the Arcanist.')),
 (r'pergaminho_xp',('XP em dobro por 10 minutos.','Double XP for 10 minutes.'),('Mercador das Almas, Arcanista, baús e masmorra.','Soul Merchant, Arcanist, chests and dungeon.')),
 (r'orbe_xp',('Material: faz o Barril de XP.','Material: makes the XP Barrel.'),('Cai do Mímico de Barril. Também em baús, no Mercador e no Arcanista.','Drops from the Barrel Mimic. Also in chests, from the Merchant and the Arcanist.')),
 (r'aro_encantado',('Material: faz o Barril de XP.','Material: makes the XP Barrel.'),('Cai do Mímico de Barril e vem nos baús das estruturas do mod.','Drops from the Barrel Mimic and comes in the chests of the mod structures.')),
 (r'barril_xp',('Ponha no chão e abra: 5 níveis de habilidade e 5 níveis de XP.','Place it and open it: 5 skill levels and 5 XP levels.')),
 (r'graveto_divino',('Substitui o graveto em todo equipamento do mod.','Replaces the stick in all the gear of the mod.')),
 (r'fragmento_pesadelo',('Faz a Coroa do Pesadelo e a Essência Primordial.','Makes the Nightmare Crown and Primordial Essence.'),('Vença chefes na dificuldade Pesadelo, revanches do V em diante e andares altos da masmorra.','Beat bosses in Nightmare difficulty, rematches from V up and high dungeon floors.')),
 (r'adaga_supremo(_2)?',('Rápida: 70% a mais de dano pelas costas. Botão direito avança cortando (10 de mana). '+_dsup[0],'Fast: 70% more damage from behind. Right-click dashes and cuts (10 mana). '+_dsup[1])),
 (r'adaga_[a-z]+(_2)?',('Rápida: 70% a mais de dano pelas costas. Botão direito avança cortando (10 de mana). '+_dois[0],'Fast: 70% more damage from behind. Right-click dashes and cuts (10 mana). '+_dois[1])),
 (r'luva_supremo(_2)?',('Só do Lutador: um item veste as duas mãos. O terceiro soco levanta o inimigo. Botão direito avança com um soco que joga longe (10 de mana). '+_dsup[0],'Fighter only: one item covers both hands. The third punch lifts the enemy. Right-click lunges with a punch that sends them flying (10 mana). '+_dsup[1])),
 (r'luva_[a-z]+(_2)?',('Só do Lutador: um item veste as duas mãos. O terceiro soco levanta o inimigo. Botão direito avança com um soco que joga longe (10 de mana). '+_dois[0],'Fighter only: one item covers both hands. The third punch lifts the enemy. Right-click lunges with a punch that sends them flying (10 mana). '+_dois[1])),
 (r'punhos_tigre(_\d)?',('Arma da classe Lutador: garras nas duas mãos. Botão direito rasga à frente e faz sangrar; agachado, pula em até 5 inimigos. '+_cam[0],'Weapon of the Fighter class: claws on both hands. Right-click slashes ahead and causes bleeding; sneaking leaps at up to 5 enemies. '+_cam[1]),('Vem de graça ao escolher a classe; também dá para fabricar.','Free when you choose the class; it can also be crafted.')),
 (r'martelo_guerra(_\d)?',('Arma da classe Guerreiro. Botão direito e agachado soltam os golpes dela. '+_cam[0],'Weapon of the Warrior class. Right-click and sneaking use its strikes. '+_cam[1]),('Vem de graça ao escolher a classe; também dá para fabricar.','Free when you choose the class; it can also be crafted.')),
 (r'vendaval(_\d)?',('Arma da classe Arqueira. Puxe e solte como um arco: não gasta flecha, só 3 de mana. Agachado, solta 3 flechas que perseguem. '+_cam[0],'Weapon of the Archer class. Draw and release like a bow: uses no arrows, only 3 mana. Sneaking, it fires 3 seeking arrows. '+_cam[1]),('Vem de graça ao escolher a classe Arqueira, ou fabrique.','Comes free when choosing the Archer class, or craft it.')),
 (r'(kunai_sombria|maca_sagrada|ceifa_rubra)(_\d)?',('Arma de classe: Kunai do Assassino, Maça do Guardião, Ceifa do Sanguinário. Botão direito e agachado soltam os golpes dela. '+_cam[0],'Class weapon: Kunai for the Assassin, Mace for the Guardian, Scythe for the Bloodletter. Right-click and sneaking use its strikes. '+_cam[1]),('Vem de graça ao escolher a classe; também dá para fabricar.','Free when you choose the class; it can also be crafted.')),
 (r'orbe_laminas(_\d)?',('Arma do Invocador. No inventário, põe lâminas nas suas costas e dois pulos fazem voar, gastando mana; a última evolução voa de graça.','Weapon of the Summoner. In the inventory, it puts blades on your back and a double jump lets you fly, using mana; the last evolution flies for free.'),('Vem de graça ao escolher a classe; também dá para fabricar.','Free when you choose the class; it can also be crafted.')),
 (r'livro_magia_\d',('Dá mana só de estar no inventário. O Arcano lê as magias dele: botão direito lança, agachado troca.','Gives mana just by being in the inventory. The Arcane Mage reads its spells: right-click casts, sneaking switches.')),
 (r'martelo_supremo(_2)?',('Lento e pesado: acerta quem estiver em volta. Botão direito bate no chão e levanta os inimigos (18 de mana). '+_dsup[0],'Slow and heavy: hits everyone around. Right-click slams the ground and lifts enemies (18 mana). '+_dsup[1])),
 (r'martelo_[a-z]+(_2)?',('Lento e pesado: acerta quem estiver em volta. Botão direito bate no chão e levanta os inimigos (18 de mana). '+_dois[0],'Slow and heavy: hits everyone around. Right-click slams the ground and lifts enemies (18 mana). '+_dois[1])),
 (r'arco_supremo(_2)?',('Cada flecha leva o poder do elemento. Agachado, solta 3 de uma vez (15 de mana). '+_dsup[0],'Every arrow carries the power of the element. Sneaking shoots 3 at once (15 mana). '+_dsup[1])),
 (r'arco_[a-z]+(_2)?',('Cada flecha leva o poder do elemento. Agachado, solta 3 de uma vez (15 de mana). '+_dois[0],'Every arrow carries the power of the element. Sneaking shoots 3 at once (15 mana). '+_dois[1])),
 (r'cajado_supremo(_2)?',('Botão direito lança a magia do elemento; agachado, a magia maior. '+_dsup[0],'Right-click casts the spell of the element; sneaking, the greater spell. '+_dsup[1])),
 (r'cajado_[a-z]+(_2)?',('Botão direito lança a magia do elemento; agachado, a magia maior. '+_dois[0],'Right-click casts the spell of the element; sneaking, the greater spell. '+_dois[1])),
 (r'escudo_supremo(_2)?',('Agache para defender, com ele em qualquer mão. Agachar na hora do golpe bloqueia tudo e devolve mana. '+_dsup[0],'Sneak to defend, with it in either hand. Sneaking right as you are hit blocks everything and gives mana back. '+_dsup[1])),
 (r'escudo_[a-z]+(_2)?',('Agache para defender, com ele em qualquer mão. Agachar na hora do golpe bloqueia tudo e devolve mana. '+_dois[0],'Sneak to defend, with it in either hand. Sneaking right as you are hit blocks everything and gives mana back. '+_dois[1])),
 (r'traje_.*',('Traje de classe: cada peça dá um bônus, e as 4 juntas dão outro.','Class outfit: each piece gives a bonus, and the 4 together give another.')),
 (r'(elmo|peitoral|calcas|botas)_[a-z]+(_\d)?',('Armadura elemental, do nível I ao V. As 4 peças do mesmo elemento dão o bônus do conjunto. '+_cam[0],'Elemental armor, from level I to V. The 4 pieces of the same element give the set bonus. '+_cam[1])),
 (r'(picareta|machado|pa|enxada)_[a-z]+',('Ferramenta com o poder do elemento, escrito na descrição dela: quebrar 3x3, derrubar árvores, derreter minério e outros.','Tool with the power of its element, written in its description: breaking 3x3, felling trees, smelting ore and more.')),
 (r'selo_.*',('Segure e use para ver a direção da arena. No pedestal dela, chama o chefe.','Hold and use it to see the direction of the arena. On its pedestal, it calls the boss.')),
 (r'pedestal_.*',('Use o selo do chefe aqui para chamá-lo. Depois da primeira vitória, clique com a mão vazia para a revanche.','Use the boss seal here to call it. After the first victory, click with an empty hand for the rematch.'),('Já vem no meio da arena do chefe e não pode ser quebrado.','Already in the middle of the boss arena, and cannot be broken.')),
 (r'trofeu_.*_pesadelo',('Estátua do chefe para enfeitar. Mostra suas vitórias e o seu recorde.','Statue of the boss for decoration. Shows your victories and your record.'),('A primeira vitória contra o chefe no Pesadelo sempre dá um; depois, uma em dez.','The first victory over the boss in Nightmare always gives one; after that, one in ten.')),
 (r'trofeu_.*',('Estátua do chefe para enfeitar. Mostra suas vitórias e o seu recorde.','Statue of the boss for decoration. Shows your victories and your record.'),('A primeira vitória contra o chefe sempre dá um; depois, uma em dez.','The first victory over the boss always gives one; after that, one in ten.')),
 (r'ovo_dragonita',('Choca o Filhote de Dragão, companheiro que aceita montaria no nível 50.','Hatches the Baby Dragon, a companion you can ride at level 50.')),
 (r'ovo_guarda_vila',('Contrata um guarda para defender a vila.','Hires a guard to defend the village.'),('O Caçador da vila vende.','The village Hunter sells it.')),
 (r'ovo_.*',('Faz nascer a criatura. Veja na aba "O que cada criatura solta" os materiais dela.','Spawns the creature. The "Creature drops" tab shows its materials.'),_bn),
 (r'calice_graal',('Use num lugar aberto para chamar o Arauto do Graal. Vencer dá a segunda classe.','Use it in an open place to call the Grail Herald. Winning gives the second class.'),('Você recebe ao chegar no nível 25 com uma classe.','You receive it when you reach level 25 with a class.')),
 (r'chave_monarca',('Mostra o caminho até o guardião do seu monarca. Vencer libera os poderes dele.','Shows the way to the guardian of your monarch. Winning unlocks its powers.'),('Você recebe no nível 35, se já tiver um monarca.','You receive it at level 35, if you already have a monarch.')),
 (r'laco_almas',('Use num Lobo de Gelo, Fênix ou Golem de Cristal com menos da metade da vida: ele vira seu companheiro.','Use it on an Ice Wolf, Phoenix or Crystal Golem below half health: it becomes your companion.')),
 (r'apito_almas',('Chama e guarda o companheiro. Montado no dragão, solta o sopro.','Calls and stores the companion. Riding the dragon, it uses the breath.')),
 (r'orbe_lunar',('Chama a Lua de Sangue no começo da noite.','Calls the Blood Moon at nightfall.')),
 (r'sino_mercador',('Chama o Mercador das Almas por 3 minutos.','Calls the Soul Merchant for 3 minutes.')),
 (r'berrante_guerra',('Toque dentro de uma vila para chamar um ataque e ganhar a recompensa.','Blow it inside a village to call an attack and earn the reward.')),
 (r'chave_masmorra',('Use para abrir a Masmorra das Almas. Vencer um andar pela primeira vez devolve a chave.','Use it to open the Dungeon of Souls. Clearing a floor for the first time gives the key back.')),
 (r'mesa_arcana',('Cada lápis-lazúli usado nela vira 40 de mana. Perto de um aldeão sem trabalho, cria um Arcanista.','Each lapis lazuli used on it becomes 40 mana. Near a jobless villager, makes an Arcanist.')),
 (r'lapidadora',('Troca 3 pedras elementais iguais por outra ao acaso. Perto de um aldeão sem trabalho, cria um Joalheiro.','Trades 3 equal elemental stones for a random other one. Near a jobless villager, makes a Jeweler.')),
 (r'quadro_caca',('Uma caçada por dia, com moedas e XP. Perto de um aldeão sem trabalho, cria um Caçador.','One hunt per day, with coins and XP. Near a jobless villager, makes a Hunter.')),
 (r'bancada_fusao',('Faz fusões, a Essência Primordial, os níveis II a V das espadas e armaduras e as armas lendárias. Perto de um aldeão sem trabalho, cria um Ferreiro Elemental.','Makes fusions, the Primordial Essence, levels II to V of swords and armor and the legendary weapons. Near a jobless villager, makes an Elemental Smith.')),
 (r'bancada_criacao',('Faz núcleos rúnicos, entalha runas e funde 2 runas iguais em uma mais rara.','Makes rarity jewels and fuses 2 equal stones into a rarer one.')),
 (r'bancada_infusao',('Coloca pedras dentro de armas e armaduras, para dar bônus.','Sets stones into weapons and armor, for bonuses.')),
 (r'bancada_desmonte',('Desmonta peças repetidas em pedras, gemas e barras.','Takes repeated gear apart into stones, jewels and ingots.')),
 (r'espelho_aparencias',('Dá a uma armadura o visual de outra, sem mudar a força e sem gastar o modelo.','Gives one armor the look of another, without changing its strength or using up the model.')),
 (r'ancora_fenda',('Faz o mesmo que o portal do Reino Partido, num bloco só: ponha no chão do mundo normal e use. Lá, outra âncora traz de volta.','Does the same as the Sundered Realm portal in a single block: place it in the Overworld and use it. Another anchor there brings you back.')),
 (r'estilhaco_fenda',('Acende o portal do Reino Partido: use dentro de uma moldura em pé de Tijolos de Aço Rúnico, de 4 por 5. Também faz a Âncora da Fenda.','Lights the portal to the Sundered Realm: use it inside a standing 4 by 5 frame of Runic Steel Bricks. Also makes the Rift Anchor.'),('Feche uma Fenda Elemental: elas se abrem na superfície, perto de você. Chegue perto e vença as ondas.','Close an Elemental Rift: they open on the surface, near you. Come close and beat the waves.')),
 (r'fragmento_chave',('Quatro formam uma Chave da Masmorra.','Four make a Dungeon Key.'),('Cai dos monstros e dos baús da masmorra.','Drops from the monsters and chests of the dungeon.')),
 (r'poeira_alma',('Material de chaves, elixires e bombas.','Material for keys, elixirs and bombs.'),('Cai dos monstros e dos baús da masmorra.','Drops from the monsters and chests of the dungeon.')),
 (r'elo_carcereiro',('Quatro fazem o artefato Elo das Almas.','Four make the Soul Link artifact.'),('Todo chefe da masmorra deixa um.','Every dungeon boss leaves one.')),
 (r'elixir_furia',('Força II e Velocidade I por 1 minuto.','Strength II and Speed I for 1 minute.'),('Fabrique, ou ache nos baús da masmorra.','Craft it, or find it in dungeon chests.')),
 (r'elixir_pedra',('Resistência II e Absorção III por 1 minuto.','Resistance II and Absorption III for 1 minute.'),('Fabrique, ou ache nos baús da masmorra.','Craft it, or find it in dungeon chests.')),
 (r'elixir_foco',('Adianta em 15 s todas as recargas e devolve 60 de mana.','Makes every cooldown 15 s shorter and gives back 60 mana.'),('Fabrique, ou ache nos baús da masmorra.','Craft it, or find it in dungeon chests.')),
 (r'elixir_sombras',('Invisível por 20 s; quem estava atrás de você perde o rastro.','Invisible for 20 s; whoever was after you loses track.'),('Fabrique, ou ache nos baús da masmorra.','Craft it, or find it in dungeon chests.')),
 (r'elixir_escamas',('Por 5 min, fogo não machuca, você respira na água e enxerga no escuro.','For 5 min, fire does not hurt, you breathe underwater and see in the dark.'),('Fabrique, ou ache nos baús da masmorra.','Craft it, or find it in dungeon chests.')),
 (r'elixir_pureza',('Tira todos os efeitos ruins e cura 5 corações.','Removes every bad effect and heals 5 hearts.'),('Fabrique, ou ache nos baús da masmorra.','Craft it, or find it in dungeon chests.')),
*[(i,(f'Prato: {c}, por {t//60} min. Só vale um prato de cada vez.',f'Dish: {d}, for {t//60} min. Only one dish works at a time.')) for i,_,_,_,_,t,_,_,c,d in PRATOS],
 (r'bomba_almas',('Explode onde você mira e só fere inimigos.','Explodes where you aim and only hurts enemies.'),('Fabrique, ou ache nos baús da masmorra.','Craft it, or find it in dungeon chests.')),
 (r'pedra_retorno',('Sai da masmorra na hora, com a chave de volta.','Leaves the dungeon at once, with the key back.'),('Fabrique, ou ache nos baús da masmorra.','Craft it, or find it in dungeon chests.')),
 (r'carne_javali',('Comida. Asse na fornalha para render mais.','Food. Cook it in a furnace to make it better.')),
 (r'carne_javali_assada',('Comida: enche muito e dá Força por 20 s.','Food: very filling and gives Strength for 20 s.')),
 (r'ensopado_fungo',('Comida: enche bem e cura aos poucos.','Food: filling and heals over time.')),
 (r'frasco_estrelas',('Enche a mana e deixa cair devagar por 1 minuto.','Fills the mana and gives slow falling for 1 minute.')),
 (r'juramento',('Arma do último campeão do Coliseu: cada golpe leva a cor de um dos campeões, e o sétimo chama todos. Botão direito: o círculo dos campeões (40 de mana).','Weapon of the last Colosseum champion: each hit carries the color of one champion, and the seventh calls them all. Right-click: the circle of champions (40 mana).'),('Vença Sem-Nome, o último campeão do Coliseu das Lâminas, pela primeira vez.','Beat Nameless, the last champion of the Colosseum of Blades, for the first time.')),
 (r'(presa_hidra|punho_tita|lamina_brasas|foice_estelar|lamina_primordial|lamina_partida|oitava_lamina|quebra_eras|punhos_mestre|manoplas_primordiais)',('Arma de chefe: o golpe tem efeito próprio, e o botão direito solta o ataque do dono (40 de mana).','Boss weapon: its hit has its own effect, and right-click uses the attack of its owner (40 mana).'),('Fabrique com o material do chefe, ou espere cair pronta dele.','Craft it with the boss material, or wait for it to drop ready-made.')),
 (r'coracao_fortaleza',('Funda a sua Fortaleza, ou a do clã: cinco etapas, melhorias, cofre e cercos.','Founds your Stronghold, or your clan\'s: five stages, upgrades, a vault and sieges.')),
 (r'berrante_eras',('Leva o grupo até a beira do abismo e acorda o Titã das Eras.','Takes the group to the edge of the abyss and wakes the Titan of Ages.')),
 (r'coracao_eras',('Faz a Quebra-Eras e o Pulso do Titã.','Makes the Agebreaker and the Titan\'s Wrist.'),('Cai do Titã das Eras.','Drops from the Titan of Ages.')),
 (r'diario_iris',('Abre a campanha: sete capítulos com Íris, a cartógrafa, e dois finais.','Opens the campaign: seven chapters with Iris, the mapmaker, and two endings.'),('Chega sozinho no nível 5. Também dá para fabricar.','Arrives by itself at level 5. It can also be crafted.')),
 (r'memoria_ferrugem',('Faz a Oitava Lâmina e a Bússola de Íris.','Makes the Eighth Blade and Iris\'s Compass.'),('Cai da Ferrugem, no último capítulo da campanha.','Drops from The Rust, in the last chapter of the campaign.')),
 (r'pagina_rei_\d',('Clique com o botão direito para ler. As cinco contam a história do Rei Partido.','Right-click to read. The five tell the story of the Sundered King.'),('Nos baús do Reino Partido.','In the chests of the Sundered Realm.')),
 (r'reinita',('Minério do Reino Partido: faz o selo do Rei, a Lâmina Partida e as gemas Lendária e Mítica.','Ore of the Sundered Realm: makes the King seal, the Sundered Blade and the Legendary and Mythic jewels.'),'REINITA'),
 (r'(presa_runica|pelo_yeti|palha_maldita|esporo_luz|po_lunar|escama_magma|ferro_carrasco|gel_brasa|lasca_purpur|membrana_estelar|poeira_estelar)',('Material de monstro: entra em selos de chefes, artefatos e comidas.','Monster material: used in boss seals, artifacts and food.')),
 (r'faixa_mestre',('Material do Mestre do Dojo: faz os Punhos do Mestre, as luvas de chefe do Lutador.',"Dojo Master material: makes the Master's Fists, the Fighter's boss gloves.")),
 (r'(coracao_hidra|coroa_quebrada|olho_devorador|coracao_forja|fragmento_coroa)',('Material de chefe: faz a arma dele. Os da Hidra, do Titã, do Senhor das Brasas e do Devorador também vão no selo do Forjador.','Boss material: makes its weapon. Those of the Hydra, the Titan, the Lord of Embers and the Devourer also go into the Smith Seal.')),
 (r'(placa_oca|galhada_lamina|quelicera_cristal|fio_vivo|nucleo_forjado)',('Material do Reino Partido: um de cada monstro faz o selo do Rei Partido.','Material of the Sundered Realm: one from each monster makes the Sundered King seal.')),
 # construção e natureza
 (r'(rocha_partida|terra_partida|grama_prata|grama_rubra|cinza_viva|chao_cristal|brasa_viva|cristal_partido|tronco_prata|tronco_rubro|folhas_prata|folhas_rubro|capim_prata|flor_lamina|broto_brasa|dente_cristal)',('Bloco do Reino Partido, para construir e enfeitar.','Block of the Sundered Realm, for building and decorating.'),('Quebre no Reino Partido. Folhas e plantas pedem tesoura.','Break it in the Sundered Realm. Leaves and plants need shears.')),
 (r'tronco_descascado_.*',('Bloco de construção.','Building block.'),('Use o machado num tronco do Reino Partido.','Use an axe on a log of the Sundered Realm.')),
 (r'pilar_.*',('Pilar: empilhe e ele se monta sozinho, com base embaixo e capitel em cima.','Pillar: stack it and it builds itself, with a base below and a capital on top.')),
 (r'braseiro.*',('Enfeite que ilumina. Cuidado: pisar nele queima.','A light for decoration. Careful: stepping on it burns.')),
 (r'lampiao_.*',('Enfeite que ilumina.','A light for decoration.')),
 (r'estandarte_.*',('Enfeite de parede: pendure vários, um embaixo do outro, e viram um só comprido.','Wall decoration: hang several, one below the other, and they become a single long one.')),
 (r'(estatua|urna)_.*',('Enfeite.','Decoration.')),
 (r'(tijolos|entalhado|placa|escada|laje|muro|rocha|tabuas|cerca|portao|porta|alcapao|telhas|vitral)_.*',_const),
]
_SV=[(re.compile(l[0]+r'\Z'),l[1],l[2] if len(l)>2 else None) for l in _SV]
_gr={};_falta=[]
for _i in _todos:
    if _i.startswith(('art_','mochila_','runa_saque_')) or _i=='portal_reino':continue # os artefatos têm os textos deles; as mochilas saíram do mod
    _r=next((x for x in _SV if x[0].match(_i)),None)
    if not _r:_falta.append(_i);continue
    _o=_r[2];_x=_i.split('_')[1] if '_' in _i else _i
    if _o in('MINERIO','GEMA','METAL','REINITA'):
        _a=_camada('reinita' if _i=='reinita' else _x)
        if _o=='GEMA':_a=(_a[0]+' Também cai de monstros, vem em baús e na loja do Joalheiro.',_a[1]+' Also drops from monsters, comes in chests and from the Jeweler.')
        _o=_a
    if _i.startswith('minerio_'): # a picareta que ele pede, lida das etiquetas do jogo
        _k=next((k for k in('diamond','iron','stone') if f'"{M}:{_i}"' in open(f'{R}data/minecraft/tags/block/needs_{k}_tool.json').read()),'wood')
        _k=dict(diamond=('de diamante','diamond'),iron=('de ferro','iron'),stone=('de pedra','stone'),wood=('qualquer','any'))[_k];_o=(_o[0]+f' Pede picareta {_k[0]}'+(' ou melhor.' if _k[1]!='any' else '.'),_o[1]+f' Needs a {_k[1]} pickaxe'+(' or better.' if _k[1]!='any' else '.'))
    if not _o and _i not in _feitos:
        if _i in _cai:_o=('Cai de: '+', '.join(_ent(e)[0] for e in _cai[_i])+'.','Drops from: '+', '.join(_ent(e)[1] for e in _cai[_i])+'.')
        else:_falta.append(_i+' (onde)');continue
    _gr.setdefault((_r[1],_o),[]).append(_i)
assert not _falta,f'sem serventia: {_falta}'
with open(R+'serventia.txt','w',encoding='utf-8') as _f:
    for _n,((_s,_o),_l) in enumerate(_gr.items()):
        nvs((f'serve.{_n}',*_s))
        if _o:nvs((f'onde.{_n}',*_o))
        _f.write(f"{_n} {'1' if _o else '0'} {' '.join(_l)}\n")
nvs(('serve.titulo','Para que serve','What it is for'),('onde.titulo','Como conseguir','How to get it'),
 ('jei.caminho','Caminho da peça','Gear path'),('jei.quedas','O que cada criatura solta','Creature drops'),('jei.trocas','Compra e venda','Trading'),('jei.uso','Use no bloco','Use on the block'),
 ('jei.vida','Vida: %s','Health: %s'),('jei.quantos','De %s a %s','%s to %s'),('jei.as_vezes','Nem sempre cai','Does not always drop'),('jei.um_destes','Um destes elementos por vez','One of these elements at a time'),
 ('jei.nivel','%s, nível %s','%s, level %s'),('jei.mercador','Mercador das Almas','Soul Merchant'),('jei.vende_sempre','Sempre à venda, até %s por dia','Always on sale, up to %s per day'),('jei.vende_dia','Na loja em alguns dias, até %s por dia','On sale on some days, up to %s per day'),('jei.compra','Ele compra as suas pedras','Buys your stones'),
 ('jei.uso.lapidadora','3 pedras iguais viram outra, ao acaso','3 equal stones become a random other one'),('jei.uso.mesa_arcana','Cada lápis-lazúli enche 40 de mana','Each lapis lazuli fills 40 mana'),('jei.uso.pedestal','Chama o chefe na arena dele','Calls the boss in its arena'),
 ('jei.passo','Nível %s','Level %s'),('jei.desmonte','As runas infundidas também voltam','Infused runes also come back'))
print(len(_gr),'grupos de serventia,',sum(map(len,_gr.values())),'itens')
