# Versão II das armas elementais, armas supremas, adagas, martelos e a Trindade; usado por aliados.py
ADU={l.split()[0]:l.split() for l in linhas}# id dano durabilidade ...
TODOS=list(ARS)+['supremo']
GEMA={e:(json.load(open(BP+f'items/arco_{e}.json'))['minecraft:item']['components']['minecraft:repairable']['repair_items'][0]['items'][0].split(':')[-1] if e!='supremo' else 'soberanita') for e in TODOS}
def novo(i,a,b,hand='handheld'):
    pt[f'item.{M}.{i}'],en[f'item.{M}.{i}']=a,b;novos.add(i)
    w(f'assets/{M}/models/item/{i}.json',{'parent':'minecraft:item/'+hand,'textures':{'layer0':f'{M}:item/{i}'}})
def nome(t,e):
    if e=='supremo':
        n={'arco':('Arco','Bow'),'escudo':('Escudo','Shield'),'cajado':('Cajado','Staff'),'adaga':('Adaga','Dagger'),'martelo':('Martelo','Hammer')}[t];return f'{n[0]} Suprem{"a" if t=="adaga" else "o"}',f'Supreme {n[1]}'
    a,b=pt[f'item.{M}.arco_{e}'],en[f'item.{M}.arco_{e}']
    if t in('arco','escudo','cajado'):return pt[f'item.{M}.{t}_{e}'],en[f'item.{M}.{t}_{e}']
    q={'adaga':('Adaga','Dagger'),'martelo':('Martelo','Hammer')}[t];return a.replace('Arco',q[0]),b.replace('Bow',q[1])
X=lambda i:{'item':f'{M}:{i}'};V=lambda i:{'item':'minecraft:'+i}
def forma(i,pad,key):w(f'data/{M}/recipe/{i}.json',{'type':'minecraft:crafting_shaped','category':'equipment','pattern':pad,'key':key,'result':{'id':f'{M}:{i}','count':1}})
FORMAS=dict(arco=['GS','MS','GS'],escudo=['GMG','GGG',' G '],cajado=[' GG',' MG','S  '],adaga=[' G','M ','S '],martelo=['GMG','GSG',' S '])
Arm=[];HL2=[]
for e in TODOS:
    g=GEMA[e];k=1 if e=='supremo' else 1
    for t in('arco','escudo','cajado','adaga','martelo'):
        i=f'{t}_{e}';a,b=nome(t,e)
        if t in('adaga','martelo') or e=='supremo':
            novo(i,a,b,'handheld' if t in('adaga','martelo','cajado') else 'generated')
            m=V('netherite_ingot') if e=='supremo' else V('gold_ingot');key={'G':X(g),'M':m,'S':V('string') if t=='arco' else V('stick')}
            if t=='escudo':key.pop('S')
            forma(i,FORMAS[t],key)
            for q in({'arco':['bow','durability'],'escudo':['durability'],'cajado':[]}.get(t,['sword','weapon','sharp_weapon','fire_aspect','durability','mining' if t=='martelo' else 'sword'])):tags_mc.setdefault('enchantable/'+q,[]).append(f'{M}:{i}')
        else:w(f'assets/{M}/models/item/{i}.json',{'parent':'minecraft:item/'+('handheld' if t=='cajado' else 'generated'),'textures':{'layer0':f'{M}:item/{i}'}})
        novo(i+'_2',a+' II',b+' II','handheld' if t in('adaga','martelo','cajado') else 'generated')
        # a bancada de ferraria guarda os encantamentos
        w(f'data/{M}/recipe/{i}_2.json',{'type':'minecraft:smithing_transform','template':X(g),'base':X(i),'addition':V('netherite_ingot') if e!='supremo' else X('essencia'),'result':{'id':f'{M}:{i}_2','count':1}})
        for q in({'arco':['bow','durability'],'escudo':['durability'],'cajado':[]}.get(t,['sword','weapon','sharp_weapon','fire_aspect','durability'])):tags_mc.setdefault('enchantable/'+q,[]).append(f'{M}:{i}_2')
        if t in('adaga','martelo'):
            f=.62 if t=='adaga' else 1.35
            for s,n in(('','_2'),('_2','_4')):
                l=ADU[f'espada_{e}{n}'];Arm.append(f'{i}{s} {round(int(l[1])*f)} {int(l[2]) or 40000} {"epic" if s or e=="supremo" else "rare"} {g}')
open(R+'armas.txt','w').write('\n'.join(Arm)+'\n')
La2.append('supremo 78 4.2 6000 6000 epic soberanita');open(R+'arsenal.txt','w').write('\n'.join(La2)+'\n')
# cajados: a versão II e o supremo entram na lista de itens mágicos
HL3=[];d0=None
for l in open(R+'habilidades.txt').read().split('\n'):
    HL3.append(l)
    if l.startswith('item_cajado_'):
        c=l.split();HL3.append(f'{c[0]}_2 {int(c[1])+4 if int(c[1]) else 0} {int(c[2])*2} 0');d0=c
HL3=[l for l in HL3 if l]
HL3+=['forca_supremo 0 0 4.0',f'item_cajado_supremo {int(d0[1])+6} 9000 0',f'item_cajado_supremo_2 {int(d0[1])+12} 18000 0']
open(R+'habilidades.txt','w').write('\n'.join(HL3)+'\n')
def tt(k,a,b):pt[f'{M}.{k}'],en[f'{M}.{k}']=a,b
tt('escudo.supremo','murcha, cega e explode quem bate em você','withers, blinds and blasts attackers')
tt('cajado.supremo','Fim de Tudo','End of Everything');tt('cajado.supremo.diz','abre um buraco negro e derruba uma chuva de meteoros sombrios','opens a black hole and drops a rain of dark meteors');tt('cajado.supremo.flecha','murcha, explode e suga em volta','withers, explodes and pulls enemies in')
tt('dica.adaga.golpe','Pelas costas: +70% de dano','Backstab: +70% damage');tt('dica.adaga.poder','Botão direito: investida cortante (10 de mana)','Right-click: cutting dash (10 mana)')
tt('dica.martelo.golpe','Cada golpe acerta em volta','Every hit strikes around');tt('dica.martelo.poder','Botão direito: pancada no chão (18 de mana)','Right-click: ground slam (18 mana)');tt('dica.toque','Toque: %s','Touch: %s')
# ---------- Trindade das Lâminas ----------
for e in('fogo','vento','sangue'):
    i=f'trindade_{e}';novo(i,re.sub(r'\t.*','',LP[f'item.elementais:{i}']),re.sub(r'\t.*','',LE[f'item.elementais:{i}']))
    # as três katanas cruzadas, com a escolhida na frente
    o=Image.new('RGBA',(64,64));ordem=[q for q in('vento','sangue','fogo') if q!=e]+[e]
    for n,q in enumerate(ordem):
        s=FORJA.icone(frente_espada(q))
        if n==0:s=s.transpose(Image.FLIP_LEFT_RIGHT)
        if n==1:s=girado(FORJA.em_escala(.64,lambda:FORJA.frente(FORJA.faz(q,5,None,False))),64,0,q,0)
        o.alpha_composite(s)
    png(o,f'textures/item/{i}.png')
tags['trindade']=[f'{M}:trindade_{e}' for e in('fogo','vento','sangue')]
for q in('sword','weapon','sharp_weapon'):tags_mc.setdefault('enchantable/'+q,[]).extend(tags['trindade'])
w(f'data/{M}/recipe/trindade_fogo.json',{'type':f'{M}:fusao','pattern':['LFL','VCS','LEL'],'key':{'L':X('laminita'),'F':X('espada_fogo_5'),'V':X('espada_vento_5'),'S':X('espada_sangue_5'),'C':X('cabo_mestre'),'E':X('essencia')},'result':{'id':f'{M}:trindade_fogo','count':1}})
for k,a,b in(('trocar','Botão direito: troca a katana e corta em volta','Right-click: swaps the katana and cuts around'),('poder','Agachado + botão direito: poder; de novo, superpoder','Sneak + right-click: power; again, superpower'),('danca','Use os três poderes em 15 s: Dança das Três Lâminas','Use all three powers within 15 s: Dance of the Three Blades'),('orbita','As outras katanas giram em volta e ferem quem chega perto','The other katanas orbit you and hurt nearby enemies'),('voo','Dois pulos: voa gastando mana','Double jump: fly using mana')):tt('dica.trindade.'+k,a,b)
for e,a,b in(('fogo','Katana de Fogo','Fire Katana'),('vento','Katana de Vento','Wind Katana'),('sangue','Katana de Sangue','Blood Katana')):tt('aviso.katana.'+e,a,b)
tt('aviso.danca','Dança das Três Lâminas!','Dance of the Three Blades!');tt('aviso.sem_voo','Sua mana acabou!','Out of mana!')
for k,a,b in(('furia','%s entrou em fúria!','%s is enraged!'),('vitoria','Vitória!','Victory!'),('derrotado','%s foi derrotado','%s was defeated'),('trindade','DROP ULTRA RARO! %s conseguiu a Trindade das Lâminas!','ULTRA RARE DROP! %s got the Trinity of Blades!'),('ainda','Ainda não acabou...','It is not over yet...'),('abrindo','o vazio está se abrindo','the void is opening'),('verdadeira','Forma Verdadeira','True Form'),('despertou','%s despertou','%s has awakened'),('acordou','despertou','has awakened')):tt('chefe.'+k,a,b)
print(len(Arm),'adagas e martelos')
# ---------- Lua de Sangue, mercador, clãs e opções ----------
for i in('orbe_lunar','sino_mercador'):simples(i);novos.add(i)
for k,a,b in(('nome','Lua de Sangue','Blood Moon'),('sub','XP em dobro e moedas das almas','Double XP and soul coins'),('nasceu','A Lua de Sangue nasceu. Os monstros estão mais fortes e não dá para dormir. À meia-noite, o Conde Rubro vem caçar.','The Blood Moon has risen. Monsters are stronger and nobody can sleep. At midnight, the Crimson Count comes hunting.'),
 ('fim','Amanheceu','Dawn breaks'),('fim.sub','você sobreviveu à Lua de Sangue: +%s moedas','you survived the Blood Moon: +%s coins'),('conde','o dono da noite chegou','the lord of the night is here'),('sem_sono','Ninguém dorme sob a Lua de Sangue','Nobody sleeps under the Blood Moon'),
 ('orbe','Use no começo da noite: chama a Lua de Sangue','Use at nightfall: calls the Blood Moon'),('ja','A Lua de Sangue já está no céu','The Blood Moon is already up'),('desligada','A Lua de Sangue está desligada nas Opções do painel','The Blood Moon is off in the panel Options'),('so_mundo','Só funciona no mundo normal','Only works in the Overworld'),('paz','Não funciona no Pacífico','Does not work on Peaceful'),('hora','Use no começo da noite','Use it at nightfall')):tt('lua.'+k,a,b)
for k,a,b in(('comprar','Comprar','Buy'),('vender','Vender gemas','Sell gems'),('shift','Shift + clique vende tudo','Shift + click sells all'),('acabou','acabou','sold out'),('resta','Restam %s hoje','%s left today'),('troca','%s por %s moedas','%s for %s coins'),('artefato','Artefato Misterioso: qual será?','Mystery Artifact: which one?'),('ganhou','Você ganhou: %s','You got: %s'),
 ('sino','Toque para chamar o Mercador das Almas por 3 minutos','Ring to call the Soul Merchant for 3 minutes'),('descansa','O Mercador precisa descansar: %s s','The Merchant needs rest: %s s'),('perto','Ele já está aqui perto','He is already nearby'),('sem_espaco','Não há espaço perto de você para ele aparecer','No room near you for him to appear'),('atendeu','O Mercador das Almas atendeu ao chamado, por 3 minutos','The Soul Merchant answered, for 3 minutes'),('chegou','O Mercador das Almas chegou perto de você! Ele fica por 10 minutos.','The Soul Merchant arrived near you! He stays for 10 minutes.')):tt('loja.'+k,a,b)
for k,a,b in(('diz','Junte até 10 jogadores. Aliados não se ferem, e o nome do clã aparece em cima da cabeça. Contra outros clãs, cada golpe tira no máximo 35%% da vida. Para entrar em um, peça um convite.','Gather up to 10 players. Allies cannot hurt each other, and the clan name shows above your head. Against other clans, each hit takes at most 35%% of health. To join one, ask for an invite.'),
 ('de','%s, convite de %s','%s, invited by %s'),('entrar','Entrar','Join'),('nome','Nome do clã, de 3 a 16 letras','Clan name, 3 to 16 letters'),('criar','Criar clã','Create clan'),('membros','%s de %s','%s of %s'),('cor','Mudar cor','Change color'),('fogo0','Fogo amigo: não','Friendly fire: off'),('fogo1','Fogo amigo: sim','Friendly fire: on'),('sair','Sair do clã','Leave clan'),('sair.diz','Se você for o líder, o próximo da lista assume.','If you are the leader, the next member takes over.'),
 ('lider','líder','leader'),('passar','Dar liderança','Make leader'),('passar.diz','%s passa a mandar no clã.','%s will lead the clan.'),('expulsar','Expulsar','Kick'),('chamar','Jogadores sem clã','Players without a clan'),('convidar','Convidar','Invite'),('curto','O nome precisa de 3 letras ou mais','The name needs 3 or more letters'),('existe','Já existe um clã com esse nome','A clan with that name exists'),('criou','Clã %s criado!','Clan %s created!'),
 ('convite','%s convidou você para o clã %s. Abra o painel (%s).','%s invited you to the clan %s. Open the panel (%s).'),('convidou','Convite enviado para %s','Invite sent to %s'),('acabou','O convite acabou ou o clã está cheio','The invite expired or the clan is full'),('entrou','%s entrou no clã!','%s joined the clan!')):tt('cla.'+k,a,b)
for k,a,b in(('aba.cla','Clã','Clan'),('op.dif','Dificuldade dos monstros','Monster difficulty'),('op.dif.diz','Só sua: os monstros crescem com o seu nível. Pesadelo: aguentam 50%% e batem 30%% a mais, e dão 50%% a mais de XP.','Yours only: monsters grow with your level. Nightmare: 50%% tougher, 30%% stronger, 50%% more XP.'),('op.dif.0','Tranquila','Calm'),('op.dif.1','Normal','Normal'),('op.dif.2','Pesadelo','Nightmare'),
 ('op.lua','Lua de Sangue','Blood Moon'),('op.lua.diz','Algumas noites ficam vermelhas: monstros mais fortes, XP em dobro e o Conde Rubro.','Some nights turn red: stronger monsters, double XP and the Crimson Count.'),('titulo.125','Transcendente','Transcendent'),('titulo.150','Divino','Divine')):tt(k,a,b)

for i in('runa_saque_4','runa_saque_5'):simples(i);novos.add(i)
for k,a,b in(('aviso.barril','Barril de XP: +%s níveis de habilidade e +%s níveis de XP','XP Barrel: +%s skill levels and +%s XP levels'),('aviso.barril_cheio','Você já está no nível máximo. +%s níveis de XP','You are already at max level. +%s XP levels'),
 ('aviso.runa','Pilhagem %s gravada em %s!','Looting %s engraved on %s!'),('aviso.runa_falta','Você precisa de uma arma com Pilhagem %s','You need a weapon with Looting %s'),('dica.runa','Use para levar uma arma de Pilhagem %s para %s','Use to raise a weapon from Looting %s to %s')):tt(k,a,b)
