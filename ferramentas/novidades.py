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
 ('chefe.postura','Postura','Poise'),('chefe.barra.tonto','Postura quebrada','Poise broken'),('chefe.barra.cura','Curando','Healing'),('chefe.quebrou','Postura quebrada! Ataque agora!','Poise broken! Attack now!'),('chefe.curando','%s está se curando. Bata para interromper!','%s is healing. Hit it to interrupt!'),('chefe.interrompeu','Cura interrompida!','Healing interrupted!'),
 ('aviso.refugio','Corra para o círculo de luz!','Run to the circle of light!'),
 ('op.dif.diz','Só sua: monstros e chefes crescem com o seu nível. No Pesadelo eles aguentam 50%% e batem 30%% a mais, dão 50%% a mais de XP, e os chefes ganham 3 ataques, o dobro do saque e Fragmentos de Pesadelo.','Yours only: monsters and bosses grow with your level. On Nightmare they are 50%% tougher, hit 30%% harder, give 50%% more XP, and bosses gain 3 attacks, double loot and Nightmare Shards.'))
for _l,_a,_f in((pt,'Atordoado','Firme'),(en,'Stunned','Steady')):_l[f'effect.{M}.atordoado']=_a;_l[f'effect.{M}.firme']=_f
# ---------- 2.5: graveto divino, o cabo de todo equipamento ----------
item_novo('graveto_divino','Graveto Divino','Divine Stick','handheld')
pixel('graveto_divino',['............kkk.','...........kywk.','..........kyyok.','.........kyyok..','........kyook...','.......kfook....','......kwfsk.....','.....kwffsk.....','.....kfsssk.....','....kyfssk......','...kyyok........','..kyyok.........','.kyyok..........','kywok...........','kyok............','.kk.............'],dict(k='3a2408',w='fffbe0',y='ffd84a',o='d9921c',f='f2f4f8',s='a4acba'))
acresc('materiais.txt','graveto_divino')
receita('graveto_divino',['O','F','O'],{'O':IV('gold_ingot'),'F':IV('iron_ingot')})
for _k in('arma','magia'):
    pt[f'{M}.missao.{_k}.como']=pt[f'{M}.missao.{_k}.como'].replace('1 graveto','1 Graveto Divino');en[f'{M}.missao.{_k}.como']=en[f'{M}.missao.{_k}.como'].replace('1 stick','1 Divine Stick')
# ---------- 2.5: primeiros passos ----------
nvs(('passo.topo','PRIMEIROS PASSOS','FIRST STEPS'),('passo.feito','FEITO!','DONE!'),('passo.fim','Você terminou os primeiros passos! Ganhou 2 Essências e 20 Moedas das Almas. O próximo objetivo está na aba Missões.','You finished the first steps! You got 2 Essences and 20 Soul Coins. Your next goal is in the Quests tab.'),
 ('passo.pedra','Pedras elementais','Elemental gems'),('passo.pedra.como','Minere 4 pedras do mesmo elemento. A Terranita é a mais fácil: qualquer picareta serve.','Mine 4 gems of the same element. Terranite is the easiest: any pickaxe works.'),
 ('passo.camada.boa','Camada %s: tem Terranita aqui','Layer %s: Terranite spawns here'),('passo.camada.alta','Camada %s: desça até a 56','Layer %s: go down to 56'),('passo.camada.baixa','Camada %s: suba até a -20','Layer %s: go up to -20'),
 ('passo.graveto','Graveto Divino','Divine Stick'),('passo.graveto.como','Junte 1 ferro no meio e 2 ouros, um em cima e outro embaixo. É o cabo de toda arma e ferramenta do mod.','Put 1 iron in the middle and 2 gold, one above and one below. It is the handle of every weapon and tool in the mod.'),
 ('passo.espada','Sua primeira espada','Your first sword'),('passo.espada.como','Monte assim na bancada de trabalho. Com outra pedra, muda o material do meio.','Craft it like this on a crafting table. Other gems use a different middle material.'),
 ('passo.poder','Solte o poder','Unleash the power'),('passo.poder.como','Com a espada na mão, aperte %s ou %s. Gasta a barra azul de mana.','Holding the sword, press %s or %s. It uses the blue mana bar.'),
 ('passo.ponto','Fique mais forte','Get stronger'),('passo.ponto.como','Aperte %s e gaste 1 ponto na aba Habilidades. Força aumenta o dano.','Press %s and spend 1 point in the Skills tab. Strength raises your damage.'),
 ('passo.classe','Escolha sua classe','Choose your class'),('passo.classe.como','Aperte %s e abra a aba Classe. A escolha é para sempre.','Press %s and open the Class tab. The choice is forever.'),
 ('passo.habilidade','Golpe da classe','Class ability'),('passo.habilidade.como','Aperte %s para usar a habilidade da sua classe. Ela gasta mana e demora um pouco para voltar.','Press %s to use your class ability. It costs mana and takes a moment to recharge.'),
 ('passo.nivel','Chegue ao nível 10','Reach level 10'),('passo.nivel.como','Derrote monstros para ganhar XP. À noite aparecem os do SwordMasters, que valem mais.','Defeat monsters to earn XP. The SwordMasters ones come at night and are worth more.'),
 ('passo.bancada','Bancada de Fusão','Fusion Table'),('passo.bancada.como','Faça com 5 obsidianas, 2 ametistas, 1 diamante e 1 bancada de trabalho, e abra. Ela evolui as espadas.','Make it with 5 obsidian, 2 amethyst, 1 diamond and 1 crafting table, then open it. It upgrades swords.'),
 ('passo.chefe','O primeiro chefe','The first boss'),('passo.chefe.como','No nível %s você recebe o Cálice da Provação. Use-o ao ar livre e vença o Arauto do Graal.','At level %s you receive the Trial Chalice. Use it in the open and beat the Grail Herald.'),
 ('op.guia','Primeiros passos','First steps'),('op.guia.diz','O cartão no canto da tela que mostra o que fazer no começo.','The card in the corner of the screen that shows what to do at the start.'))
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
# ---------- 1.7: guardas ----------
import colorsys
_d=json.load(open(sorted(glob.glob(RP+'entity/cavaleiro_gelo*.json'),key=len)[0]))['minecraft:client_entity']['description']
_t=Image.open(RP+_d['textures']['default']+'.png').convert('RGBA');_px=_t.load()
for y in range(_t.height):
    for x in range(_t.width):
        r,g,b,a=_px[x,y]
        if not a:continue
        h,s,v=colorsys.rgb_to_hsv(r/255,g/255,b/255)
        # o azul do gelo vira o azul-real da farda; o claro vira aço e o brilho vira ouro
        if s>.45 and v>.75:q=colorsys.hsv_to_rgb(.115,.72,min(1,v*1.02))
        elif s>.4:q=colorsys.hsv_to_rgb(.62,.68,v*.78)
        else:q=colorsys.hsv_to_rgb(.6,.09,v*.9)
        _px[x,y]=tuple(round(k*255) for k in q)+(a,)
_t.save('/tmp/guarda.png');LAMINA['guarda_vila']='agua+luz';monstro3d('guarda_vila','/tmp/guarda.png',GE[_d['geometry']['default'].split('.')[-1]])
acresc('monstros.txt','guarda_vila 160 16 0.32 0.8 2.1 1 0 0 0 0.4 0 0 #8c96a8 #e0b040 olhar,humano_parado,humano_andar,atacar -')
pt[f'entity.{M}.guarda_vila'],en[f'entity.{M}.guarda_vila']='Guarda da Vila','Village Guard'
pt[f'item.{M}.ovo_guarda_vila'],en[f'item.{M}.ovo_guarda_vila']='Contrato de Guarda','Guard Contract';w(f'assets/{M}/models/item/ovo_guarda_vila.json',{'parent':'minecraft:item/template_spawn_egg'})
for i,(a,b) in enumerate((('Durma tranquilo. Nenhum monstro passa por mim.','Sleep well. No monster gets past me.'),('Se a noite ficar quieta demais, toque o sino.','If the night gets too quiet, ring the bell.'),('Um lingote de ferro conserta minha armadura.','An iron ingot repairs my armor.'),('O Caçador vende um berrante que chama encrenca.','The Hunter sells a horn that calls trouble.'),('Já ouviu a história das três lâminas? Pergunte ao Ferreiro.','Heard the tale of the three blades? Ask the Smith.'))):nv(f'guarda.fala.{i}',a,b)
# ---------- 1.7: ataque à vila ----------
item_novo('berrante_guerra','Berrante de Guerra','War Horn')
pixel('berrante_guerra',['.kkkk........','kwwwwk.......','kqqwwwk......','.kkqwwlk.....','...kqwllk....','....kwlllk...','....kqllldk..','.....kqlldk..','......kqldok.','.......kqoyk.','........kooyk','.........kkyk','...........k.'],dict(k='2a1a10',w='fff4d8',l='e6cfa0',d='b08a5a',q='c8a878',o='d99a2b',y='ffe07a'))
receita('berrante_guerra',['  O','GSO','OG '],{'O':IV('bone'),'G':IV('gold_ingot'),'S':IM('gema_sangue')})
nvs(('dica.berrante_guerra','Toque dentro de uma Vila das Lâminas para chamar um ataque','Blow it inside a Village of Blades to call an attack'),('aviso.berrante.longe','Só funciona dentro de uma Vila das Lâminas','Only works inside a Village of Blades'),('aviso.berrante.ja','A vila já está sob ataque!','The village is already under attack!'),
 ('at.nome','Ataque à Vila','Village Attack'),('at.perigo','Vila em perigo!','Village in danger!'),('at.chegam','os monstros chegam em %s segundos','monsters arrive in %s seconds'),('at.onda','Onda %s de %s','Wave %s of %s'),('at.ultima','o Capitão veio junto!','the Captain came along!'),('at.capitao','Capitão da Horda','Horde Captain'),
 ('at.barra','Ataque à Vila: onda %s de %s','Village Attack: wave %s of %s'),('at.salva','Vila salva!','Village saved!'),('at.salva.sub','%s moradores vivos, recompensa entregue','%s villagers alive, reward delivered'),('at.caiu','A vila caiu','The village has fallen'),('at.caiu.sub','ninguém sobrou para defender','no one was left to defend'))
# ---------- 1.7: pedidos com história ----------
item_novo('art_medalhao_laminas','Medalhão das Lâminas','Medallion of Blades')
pixel('art_medalhao_laminas',['.kk......kk.','kbbk....kbbk','.kbbk..kbbk.','..kbbkkbbk..','..kkooookk..','.koyyyyyyok.','kowyrllvyyqk','koyrrllvvyqk','koyrrllvvyqk','koyyrllvyyqk','.koyyyyyyqk.','..kqqqqqqk..','...kkkkkk...'],dict(k='2a1a10',b='8a2f4a',o='d99a2b',y='ffe07a',w='ffffff',q='9a6414',r='ff5a2a',l='e8f6ff',v='c81e3a'))
acresc('artefatos.txt','art_medalhao_laminas')
_b=json.load(open(R+'bonus.json'));_b['artefatos']['medalhao_laminas']={'chance':0,'mobs':[],'b':{'dano':10,'defesa':8,'vida':4,'xp':20,'recarga':8},'classe':''};json.dump(_b,open(R+'bonus.json','w'),separators=(',',':'))
nvs(('art.medalhao_laminas','Presente da vila a quem conheceu toda a história','A gift from the village to whoever learned the whole story'),('art.medalhao_laminas.onde','Termine os 20 pedidos da Vila das Lâminas','Finish the 20 requests of the Village of Blades'),
 ('ped.titulo','Pedidos da vila','Village requests'),('ped.va','fale com ele agachado','talk to them while sneaking'),('ped.acabou','história completa','story complete'),('ped.traz','Traga %s: %s','Bring %s: %s'),('ped.mata','Derrote %s: %s','Defeat %s: %s'),('ped.andar','Vença o andar %s da masmorra','Clear dungeon floor %s'),
 ('ped.fez.lua','Sobreviva a uma Lua de Sangue','Survive a Blood Moon'),('ped.fez.vila','Defenda uma Vila das Lâminas de um ataque','Defend a Village of Blades from an attack'),
 ('ped.paga','Recompensa','Reward'),('ped.aceitar','Aceitar','Accept'),('ped.entregar','Entregar','Deliver'),('ped.tchau','Até mais','See you'),('ped.lenda','Lenda da Vila','Village Legend'),('ped.lenda.sub','a vila inteira entrega a você o Medalhão das Lâminas','the whole village gives you the Medallion of Blades'),
 ('aviso.ped.agache','Agache e clique para ouvir a história dele','Sneak and click to hear their story'),('aviso.ped.falta','%s: %s de %s','%s: %s of %s'),('aviso.ped.pronto','%s: pronto! Volte à vila','%s: done! Return to the village'))
PED=dict(
ferreiro_elemental=[('traz :iron_ingot 16','moeda_alma*4 gema_terra*6','A fornalha apagada','The cold furnace',
 'Meu avô forjou três lâminas aqui, para três irmãos. Depois disso a fornalha nunca mais pegou fogo de verdade. Quero reacender, mas me falta ferro.','My grandfather forged three blades here, for three siblings. The furnace has never truly burned since. I want to light it again, but I lack iron.','Isso! Ouça como ela ronca. Agora falta o fogo certo.','Yes! Hear it roar. Now it needs the right fire.'),
 ('mata cavaleiro_fogo 3','moeda_alma*5 gema_fogo*4','Brasa de cavaleiro','Knight ember','Carvão comum não derrete laminita. Só a brasa dos Cavaleiros de Fogo, que marcham na superfície e no Nether. Derrube três e o calor vem junto com você.','Common coal will not melt laminite. Only the ember of Fire Knights, who march on the surface and in the Nether. Fell three and the heat comes back with you.','Sua roupa ainda solta faíscas. Perfeito.','Your clothes still spark. Perfect.'),
 ('traz gema_vento 8','moeda_alma*6 runa_saque_4*1','O sopro do irmão','The brother\'s breath','A segunda lâmina era do irmão do meio, rápido como o vento. O molde pede oito pedras de vento.','The second blade belonged to the middle brother, quick as wind. The mold calls for eight wind gems.','O molde assobia. Meu avô dizia que era a risada dele.','The mold whistles. My grandfather said it was his laugh.'),
 ('traz gema_sangue 5','moeda_alma*8 laminita*2','A lâmina que ninguém queria','The blade no one wanted','A terceira lâmina bebeu sangue e enlouqueceu o irmão mais novo. Ele virou o Mestre que guarda o Santuário. Traga cinco pedras de sangue: preciso entender o erro.','The third blade drank blood and drove the youngest brother mad. He became the Master who guards the Sanctuary. Bring five blood gems: I must understand the mistake.','Agora entendo. Não foi a lâmina. Foi a solidão dele.','Now I understand. It was not the blade. It was his loneliness.'),
 ('mata mestre 1','cabo_mestre*1 essencia*2','O descanso do Mestre','The Master\'s rest','Só resta uma coisa a fazer. Vá ao Santuário das Lâminas e dê descanso ao Mestre. Ele era da minha família.','Only one thing is left. Go to the Sanctuary of Blades and give the Master rest. He was my family.','Obrigado. A fornalha está acesa e, desta vez, vai continuar assim.','Thank you. The furnace is lit and, this time, it will stay that way.'),
 'As três lâminas podem ser uma só outra vez. Se alguém merece juntá-las, é você.','The three blades can be one again. If anyone deserves to join them, it is you.'],
arcanista=[('traz :amethyst_shard 12','elixir_mana*3 moeda_alma*4','Os livros mudos','The silent books','Meus livros pararam de sussurrar na noite em que o céu ficou vermelho. Cacos de ametista guardam som. Traga doze e eu escuto de novo.','My books stopped whispering the night the sky turned red. Amethyst shards hold sound. Bring twelve and I will hear again.','Shhh... Eles estão falando de uma porta embaixo do mundo.','Shhh... They speak of a door beneath the world.'),
 ('mata :witch 2','moeda_alma*5 gema_sombra*3','Páginas roubadas','Stolen pages','As bruxas arrancaram duas páginas do meu grimório. Sem elas não sei como a porta se abre.','The witches tore two pages from my grimoire. Without them I cannot tell how the door opens.','Manchadas de poção, mas dá para ler: a chave é feita de almas.','Stained with potion, but readable: the key is made of souls.'),
 ('andar masmorra 1','moeda_alma*7 chave_masmorra*1','A porta das almas','The door of souls','Faça uma Chave da Masmorra e desça o primeiro andar. Quero saber quem está preso lá.','Craft a Dungeon Key and clear the first floor. I want to know who is imprisoned there.','Um carcereiro sem rosto... Então não é uma prisão de monstros. É de lembranças.','A faceless jailer... So it is not a prison of monsters. It is one of memories.'),
 ('mata necromante 4','livro_magia_2*1 moeda_alma*8','Os que chamam os mortos','Those who call the dead','Os necromantes alimentam a masmorra com almas roubadas. Eles andam pelos pântanos e florestas. Cale quatro deles.','Necromancers feed the dungeon with stolen souls. They roam swamps and forests. Silence four of them.','As almas estão mais leves. Meus livros até riram.','The souls feel lighter. My books even laughed.'),
 ('andar masmorra 5','cristal_mana*1 essencia*2','O fundo do poço','The bottom of the well','Desça até o quinto andar e vença. Lá embaixo está a lembrança que os três irmãos perderam.','Go down to the fifth floor and win. Down there lies the memory the three siblings lost.','Eles brincavam nesta praça. Era só isso que queriam lembrar.','They used to play in this square. That was all they wanted to remember.'),
 'Meus livros agora contam a sua história. O último capítulo ainda está em branco.','My books now tell your story. The last chapter is still blank.'],
cacador=[('mata :zombie 12','elixir_vida*3 moeda_alma*4','Barulho no milharal','Noise in the cornfield','Toda noite os zumbis pisam na horta. Eu acerto um e aparecem dois. Derrube doze para eu dormir uma noite inteira.','Every night zombies trample the garden. I hit one and two appear. Take down twelve so I can sleep a whole night.','Silêncio. Até estranhei.','Silence. It even felt odd.'),
 ('mata samurai 3','moeda_alma*6 gema_raio*3','Os que marcham juntos','Those who march together','Os samurais que andam pela planície não são daqui. Eles observam a vila e contam as casas. Quero menos olhos em cima de nós.','The samurai roaming the plains are not from here. They watch the village and count houses. I want fewer eyes on us.','Um deles levava um mapa da vila. Alguém está planejando um ataque.','One of them carried a map of the village. Someone is planning an attack.'),
 ('fez vila 1','moeda_alma*10 arco_fogo*1','A noite do berrante','The night of the horn','Se eles vêm, que venham quando estivermos prontos. Compre comigo ou faça um Berrante de Guerra, toque na praça e lute ao nosso lado.','If they are coming, let it be when we are ready. Buy from me or craft a War Horn, blow it in the square and fight beside us.','Você ouviu o grito da vila? Eu nunca tinha ouvido isso.','Did you hear the village cheer? I had never heard that.'),
 ('fez lua 1','moeda_alma*10 orbe_lunar*1','O céu vermelho','The red sky','O Capitão não era o chefe deles. O chefe só aparece quando a lua sangra. Sobreviva a uma noite dessas e me conte o que viu.','The Captain was not their leader. The leader only shows up when the moon bleeds. Survive such a night and tell me what you saw.','Um conde... Então as histórias da minha avó eram verdade.','A count... So my grandmother\'s tales were true.'),
 ('mata conde 1','coracao_vida*1 essencia*2','A última caçada','The last hunt','O Conde Rubro deu a terceira lâmina de beber ao irmão mais novo. Tudo começou com ele. Acabe com isso.','The Crimson Count gave the third blade its first drink. It all began with him. End it.','Pendurei minha besta. Pela primeira vez em anos, não preciso dela.','I hung up my crossbow. For the first time in years, I do not need it.'),
 'Se um dia cansar de aventura, tem uma cadeira na minha varanda.','If you ever tire of adventure, there is a chair on my porch.'],
joalheiro=[('traz :gold_ingot 12','gema_agua*6 moeda_alma*4','Um colar para a praça','A necklace for the square','Os três irmãos usavam o mesmo medalhão, partido em pedaços. Quero refazer. Começo com ouro: doze barras.','The three siblings wore the same medallion, broken in pieces. I want to remake it. I start with gold: twelve ingots.','Ouro bom. Veja como pega a luz.','Good gold. See how it catches the light.'),
 ('mata mimico 2','moeda_alma*6 gema_luz*3','O baú que mordeu','The chest that bit','Um pedaço do medalhão estava num baú. O baú me mordeu e fugiu. Não ria! Derrote dois mímicos e reviste os dentes.','A piece of the medallion was in a chest. The chest bit me and ran. Do not laugh! Defeat two mimics and check their teeth.','Está babado, mas é o pedaço do irmão do meio!','It is drooled on, but it is the middle brother\'s piece!'),
 ('traz gema_raio 5','moeda_alma*7 gema_gelo*5','Solda de trovão','Thunder solder','Os pedaços não se juntam com fogo comum. Preciso de cinco pedras de raio.','The pieces will not join with common fire. I need five lightning gems.','Uni dois pedaços. O terceiro treme quando chego perto.','I joined two pieces. The third trembles when I get close.'),
 ('traz gema_astral 3','moeda_alma*10 laminita*2','Poeira de estrela','Stardust','O pedaço do mais novo tem medo. Três pedras astrais devem acalmar. Elas vêm do End, mas o caminho vale a pena.','The youngest\'s piece is afraid. Three astral gems should calm it. They come from the End, but the trip is worth it.','Parou de tremer. Acho que ele só queria ver as estrelas.','It stopped trembling. I think he just wanted to see the stars.'),
 ('mata colosso 1','primordita*4 essencia*2','O selo final','The final seal','Falta o fogo que fez o mundo. O Colosso guarda essa chama na Forja Primordial, no Nether. Traga o calor dele em você.','It lacks the fire that made the world. The Colossus guards that flame in the Primordial Forge, in the Nether. Bring its heat upon you.','Está inteiro! Quando a vila toda contar a história dela, ele será seu.','It is whole! When the entire village has told its story, it will be yours.'),
 'Todo mundo aqui guarda um pedaço da mesma história. Já falou com os outros?','Everyone here keeps a piece of the same story. Have you talked to the others?'])
_l=[]
for q,l in PED.items():
    nv(f'ped.{q}.fim',l[-2],l[-1])
    for i,(o,da,a,b,c,d,e,f) in enumerate(l[:-2]):
        t,al,n=o.split();_l.append(f'{q} {t} {al} {n} {da}')
        for k,x,y in((str(i),a,b),(f'{i}.fala',c,d),(f'{i}.obrigado',e,f)):nv(f'ped.{q}.{k}',x,y)
open(R+'pedidos.txt','w').write('\n'.join(_l)+'\n')
for o,x in((pt,'\nPedidos: agache e clique em um dos quatro ofícios para ouvir a história dele. São 20 pedidos, e quem termina todos recebe o Medalhão das Lâminas. O brilho verde mostra quem tem algo a dizer.\nAtaques: de noite, do nível 10 em diante, monstros podem atacar a vila em que você está. O Berrante de Guerra chama um ataque na hora. Defenda os moradores e a recompensa vem no fim.\nDois guardas protegem a praça. Um lingote de ferro cura, e o Caçador vende contratos de guarda.'),(en,'\nRequests: sneak and click one of the four trades to hear their story. There are 20 requests, and finishing them all earns the Medallion of Blades. The green sparkle shows who has something to say.\nAttacks: at night, from level 10 on, monsters may attack the village you are in. The War Horn calls an attack right away. Defend the villagers and the reward comes at the end.\nTwo guards protect the square. An iron ingot heals them, and the Hunter sells guard contracts.')):o[f'{M}.guia.vila.texto']+=x
# ---------- 1.8: sons ----------
SOM=os.path.join(LOC,'..','arte','sons')
_leg=dict(laminas=('Lâminas se cruzam','Blades clash'),combo=('Combo','Combo'),missao=('Missão cumprida','Quest complete'),nivel=('Nível sobe','Level up'),chefe_surge=('Chefe surge','Boss rises'),chefe_furia=('Chefe se enfurece','Boss rages'),chefe_cai=('Chefe cai','Boss falls'),lua=('Lua de Sangue','Blood Moon'),berrante=('Berrante toca','War horn sounds'),vitoria=('Vitória','Victory'),masmorra=('Porta da masmorra','Dungeon door'),mochila_abre=('Mochila abre','Backpack opens'),mochila_fecha=('Mochila fecha','Backpack closes'))
_sj={};_nomes=sorted(f[:-4] for f in os.listdir(SOM) if f.endswith('.ogg'))
os.makedirs(R+f'assets/{M}/sounds',exist_ok=True)
for n in _nomes:
    shutil.copy(f'{SOM}/{n}.ogg',R+f'assets/{M}/sounds/{n}.ogg')
    a,b=_leg.get(n) or ('Poder elemental','Elemental power');nv('legenda.'+n,a,b);_sj[n]={'subtitle':f'{M}.legenda.{n}','sounds':[f'{M}:{n}']}
for f in sorted(os.listdir(os.path.join(LOC,'..','arte','musica'))): # trilhas das lutas: tocam em fluxo, sem legenda
    n=f[:-4];shutil.copy(os.path.join(LOC,'..','arte','musica',f),R+f'assets/{M}/sounds/{f}');_sj[n]={'sounds':[{'name':f'{M}:{n}','stream':True}]};_nomes.append(n)
w(f'assets/{M}/sounds.json',_sj);open(R+'sons.txt','w').write('\n'.join(_nomes)+'\n')
# ---------- 1.8: mochilas ----------
for i,(a,b) in enumerate((('Mochila de Ferro','Iron Backpack'),('Mochila de Ouro','Golden Backpack'),('Mochila de Diamante','Diamond Backpack'),('Mochila de Netherite','Netherite Backpack')),1):
    item_novo(f'mochila_{i}',a,b);cp(RP+f'textures/items/mochila_{i}.png',f'item/mochila_{i}.png')
    _d=json.load(open(sorted(glob.glob(RP+f'entity/mochila_{i}*.json'),key=len)[0]))['minecraft:client_entity']['description']
    cp(RP+_d['textures']['default']+'.png',f'entity/mochila_{i}.png');malha(f'mochila_{i}',geo(GE[f'mochila_{i}']))
_k={'L':IV('leather'),'F':IV('iron_ingot'),'B':IV('chest')}
receita('mochila_1',['LTL','FBF','LTL'],{**_k,'T':IV('string')})
receita('mochila_1',['LTL','FBF','LTL'],{**_k,'T':IV('cobweb')},nome='mochila_1_teia')
for n,m_ in((2,'gold_ingot'),(3,'diamond')):w(f'data/{M}/recipe/mochila_{n}.json',{'type':f'{M}:mochila','pattern':['MMM','MBM','MMM'],'key':{'M':IV(m_),'B':IM(f'mochila_{n-1}')},'result':{'id':f'{M}:mochila_{n}','count':1}})
w(f'data/{M}/recipe/mochila_4.json',{'type':'minecraft:smithing_transform','template':IV('netherite_upgrade_smithing_template'),'base':IM('mochila_3'),'addition':IV('netherite_ingot'),'result':{'id':f'{M}:mochila_4','count':1}})
nvs(('mochila.aba','Aba %s de %s','Tab %s of %s'),('mochila.espacos','%s de %s espaços ocupados','%s of %s slots used'),('mochila.mais','e mais %s...','and %s more...'),('mochila.melhora.1','8 barras de ouro em volta: vira de Ouro','8 gold ingots around it: becomes Golden'),('mochila.melhora.2','8 diamantes em volta: vira de Diamante','8 diamonds around it: becomes Diamond'),('mochila.melhora.3','Bancada de ferraria: molde e barra de netherite','Smithing table: netherite template and ingot'),
 ('aviso.mochila.sem','Você não carrega nenhuma mochila','You carry no backpack'),
 ('guia.mochila','Mochilas','Backpacks'),('guia.mochila.texto','Quatro mochilas: Ferro (2 baús de espaço), Ouro (3), Diamante (4) e Netherite (6). Cada aba mostra 2 baús: clique nela ou use a roda do mouse.\nMochila de Ferro, na bancada comum: 4 couros nos cantos, 2 linhas, 2 barras de ferro e 1 baú no meio.\nPara melhorar, cerque a mochila com 8 barras de ouro, depois 8 diamantes; a de Netherite sai da bancada de ferraria. O que estava dentro passa para a nova.\nBotão direito abre. A tecla B abre a maior que você carrega, sem precisar segurar.\nEla aparece nas suas costas. Uma mochila não cabe em outra, e a de Netherite não queima.','Four backpacks: Iron (2 chests of room), Golden (3), Diamond (4) and Netherite (6). Each tab shows 2 chests: click it or use the mouse wheel.\nIron Backpack, in a crafting table: 4 leather in the corners, 2 string, 2 iron ingots and 1 chest in the middle.\nTo upgrade, surround it with 8 gold ingots, then 8 diamonds; the Netherite one comes from the smithing table. Everything inside moves to the new one.\nRight-click opens it. The B key opens the largest one you carry, without holding it.\nIt shows on your back. One backpack does not fit in another, and the Netherite one does not burn.'))
pt[f'key.{M}.mochila'],en[f'key.{M}.mochila']='Abrir mochila','Open backpack'
# ---------- 1.9: artefatos na aba, teclas, lua e monstros de dia ----------
for f in glob.glob(R+f'data/{M}/loot_table/bau/*.json'):
    d=json.load(open(f));mudou=False
    for p in d.get('pools',[]):
        if 'art_' not in json.dumps(p['entries']) or f'"{M}:art_' not in json.dumps(p['entries']):continue
        for c in p.get('conditions',[]):
            if c.get('condition')=='minecraft:random_chance':c['chance']=round(c['chance']*.45,4);mudou=True
    if mudou:json.dump(d,open(f,'w'),ensure_ascii=False,separators=(',',':'))
nvs(('aviso.art.foi','%s foi para a aba de artefatos','%s went to the artifacts tab'),('aviso.art.nao','%s já está na aba, ou ela está cheia','%s is already in the tab, or it is full'),
 ('dica.artefato','Vale no inventário ou na aba ao lado da armadura. Botão direito guarda lá.','Works in the inventory or in the tab beside the armor. Right-click puts it there.'),
 ('arte.nada','Ponha artefatos na aba ao lado da armadura (tecla do inventário) ou vista armaduras elementais para ganhar bônus. Repetidos não somam.','Put artifacts in the tab beside the armor (inventory key) or wear elemental armor to gain bonuses. Duplicates do not stack.'),
 ('missao.artefato.como','Consiga um artefato. Eles são raros, caem de monstros e valem no inventário ou na aba ao lado da armadura.','Get an artifact. They are rare, drop from monsters and work in the inventory or in the tab beside the armor.'),
 ('cl.tecla','Tecla: %s','Key: %s'),('numerico','Num %s','Num %s'),('op.tecla_poder','Tecla do poder','Power key'),('op.tecla_poder.diz','Poder da espada, adaga, martelo ou cajado na mão. O botão direito continua valendo.','Power of the sword, dagger, hammer or staff in hand. Right-click still works.'),
 ('op.tecla_super','Tecla do superpoder','Super power key'),('op.tecla_super.diz','Superpoder da arma na mão, sem precisar agachar.','Super power of the weapon in hand, without sneaking.'),
 ('op.tecla_mochila','Tecla da mochila','Backpack key'),('op.tecla_mochila.diz','Abre a maior mochila que você carrega.','Opens the largest backpack you carry.'),
 ('op.controles','Todas as teclas','All keys'),('op.controles.diz','Abre os Controles do Minecraft. Na parte SwordMasters há uma tecla para cada habilidade.','Opens Minecraft Controls. The SwordMasters section has one key for each ability.'),('op.abrir','Abrir','Open'))
for k,a,b in(('poder','Poder da arma','Weapon power'),('super','Superpoder da arma','Weapon super power'),*((f'hab{i}',f'Habilidade {i} (direta)',f'Ability {i} (direct)') for i in range(1,10))):pt[f'key.{M}.{k}'],en[f'key.{M}.{k}']=a,b
for o,x in((pt,'\nA Lua de Sangue volta em um dia sorteado, de 1 a 10 dias depois da última. Quem dorme pula a noite, e ela fica para a próxima noite acordado.'),(en,'\nThe Blood Moon returns on a random day, 1 to 10 days after the last one. Sleeping skips the night, and it waits for the next night you stay awake.')):o[f'{M}.guia.lua.texto']+=x
for o,x in((pt,'\nTeclas: V solta o poder da arma e H o superpoder. No teclado numérico, 1 a 6 usam direto as habilidades da classe principal, e as teclas seguintes as da segunda classe e do monarca. A aba Classe mostra a tecla de cada uma. Mude tudo em Opções > Controles, na parte SwordMasters.'),(en,'\nKeys: V releases the weapon power and H the super power. On the numeric keypad, 1 to 6 use the main class abilities directly, and the next keys use those of the second class and the monarch. Change them all in Options > Controls, under SwordMasters.')):o[f'{M}.guia.classes.texto']+=x
for o,x in((pt,'\nDe dia, do nível 5 em diante, andam por aí caranguejos, escorpiões, faraós, plantas, ents, samurais, lobos de gelo e medusas. Os outros esperam a noite.'),(en,'\nBy day, from level 5 on, you can meet crabs, scorpions, pharaohs, plants, ents, samurai, ice wolves and medusas. The others wait for the night.')):o[f'{M}.guia.mundo.texto']+=x
