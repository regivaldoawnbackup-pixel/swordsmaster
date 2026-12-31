import json,os,glob,shutil,re
import sys
A=os.environ.get('ADDON','/home/claude/addon/');BP=A+'SwordMastersBP/';RP=A+'SwordMastersRP/'
P='/home/claude/swordsmaster/';R=P+'src/main/resources/';M='swordmasters'
for d in ('assets/swordmasters/malhas','assets/swordmasters/models','assets/swordmasters/textures','assets/swordmasters/lang','assets/swordmasters/blockstates','data'):
    shutil.rmtree(R+d,ignore_errors=True)
def w(p,o):
    p=R+p;os.makedirs(os.path.dirname(p),exist_ok=True)
    json.dump(o,open(p,'w',encoding='utf-8'),ensure_ascii=False,separators=(',',':'))
def cp(a,b):
    b=R+'assets/swordmasters/textures/'+b;os.makedirs(os.path.dirname(b),exist_ok=True);shutil.copy(a,b)
def lang(f):
    d={}
    for l in open(RP+'texts/'+f,encoding='utf-8'):
        l=l.rstrip('\n').split('\t#')[0]
        if '=' in l and not l.startswith('#'):k,v=l.split('=',1);d[k]=v
    return d
LP,LE=lang('pt_BR.lang'),lang('en_US.lang')
pt,en={},{}
itens=sorted(p.split('/')[-1][:-5] for p in glob.glob(BP+'items/*.json'))
esp=[i for i in itens if i.startswith('espada_')]
mats=[i for i in itens if re.match('(gema|fusao|nucleo)_',i)]+['dragonita','fragmento_wither','essencia','laminita','primordita','soberanita','lamina_vazio','punhal_primordial','cabo_mestre']
usaveis=['elixir_vida','elixir_mana','coracao_vida','cristal_mana','pergaminho_xp']
mats+=['moeda_alma']+usaveis+['orbe_xp','aro_encantado']
blocos=sorted(p.split('/')[-1][:-5] for p in glob.glob(BP+'blocks/minerio_*.json'))+['bancada_fusao','barril_xp']
tags={}
linhas=[]
for i in esp+mats:
    c=json.load(open(BP+f'items/{i}.json'))['minecraft:item'];k=c['components']
    pt[f'item.{M}.{i}']=LP[f'item.elementais:{i}'];en[f'item.{M}.{i}']=LE[f'item.elementais:{i}']
    cp(RP+f'textures/items/{i}.png',f'item/{i}.png')
    w(f'assets/{M}/models/item/{i}.json',{'parent':'minecraft:item/'+('handheld' if i in esp else 'generated'),'textures':{'layer0':f'{M}:item/{i}'}})
    if i in esp:
        du=k.get('minecraft:durability',{}).get('max_durability',0)
        rep=(k.get('minecraft:repairable') or {}).get('repair_items',[{'items':['-']}])[0]['items'][0].split(':')[-1]
        linhas.append(' '.join(map(str,(i,k['minecraft:damage'],du,k['minecraft:enchantable']['value'],rep,k['minecraft:rarity'],int(k['minecraft:glint']),int(c['description']['menu_category']['category']!='none')))))
        for t in k['minecraft:tags']['tags']:
            if t.startswith('elementais:'):tags.setdefault(t[11:],[]).append(f'{M}:{i}')
novos=set();tags_mc={}
LOC=os.path.dirname(os.path.abspath(__file__))+'/'
def arr(n):return json.loads(re.search(r'export const '+n+r' ?= ?(\[.*?\]);?\n?(?=export|$)',tx,re.S).group(1))
exec(open(LOC+'porta3d.py',encoding='utf-8').read())
open(R+'espadas.txt','w').write('\n'.join(linhas)+'\n');open(R+'materiais.txt','w').write('\n'.join(m for m in mats if m not in usaveis)+'\n')
for t,v in tags.items():w(f'data/{M}/tags/item/{t}.json',{'values':v})
w(f'data/{M}/tags/item/espadas.json',{'values':[f'{M}:{i}' for i in esp]})
for t,v in tags_mc.items():w(f'data/minecraft/tags/item/{t}.json',{'values':v})
w('data/minecraft/tags/item/swords.json',{'values':[f'#{M}:espadas']})
# blocos
nivel=dict(terra=0,vento=1,agua=1,veneno=2,gelo=2,fogo=2,raio=2,sangue=2,luz=3,sombra=3,astral=3,vazio=3,caos=3)
tool={1:[],2:[],3:[]}
for b in blocos:
    pt[f'block.{M}.{b}']=LP[f'tile.elementais:{b}.name'];en[f'block.{M}.{b}']=LE[f'tile.elementais:{b}.name']
    w(f'assets/{M}/blockstates/{b}.json',{'variants':{'':{'model':f'{M}:block/{b}'}}})
    w(f'assets/{M}/models/item/{b}.json',{'parent':f'{M}:block/{b}'})
    if b=='bancada_fusao':
        for l in ('baixo','cima','frente','lado'):cp(RP+f'textures/blocks/bancada_{l}.png',f'block/bancada_{l}.png')
        t=lambda l:f'{M}:block/bancada_{l}'
        w(f'assets/{M}/models/block/{b}.json',{'parent':'minecraft:block/cube','textures':{'particle':t('lado'),'north':t('frente'),'south':t('frente'),'east':t('lado'),'west':t('lado'),'up':t('cima'),'down':t('baixo')}})
        drop={'type':'minecraft:item','name':f'{M}:{b}'}
    elif b=='barril_xp':
        for l in ('baixo','cima','lado'):cp(RP+f'textures/blocks/barril_xp_{l}.png',f'block/barril_xp_{l}.png')
        t=lambda l:f'{M}:block/barril_xp_{l}'
        w(f'assets/{M}/models/block/{b}.json',{'parent':'minecraft:block/cube_bottom_top','textures':{'side':t('lado'),'top':t('cima'),'bottom':t('baixo')}})
        drop={'type':'minecraft:item','name':f'{M}:{b}'}
    else:
        cp(RP+f'textures/blocks/{b}.png',f'block/{b}.png')
        w(f'assets/{M}/models/block/{b}.json',{'parent':'minecraft:block/cube_all','textures':{'all':f'{M}:block/{b}'}})
        e=b.split('_')[1]
        if nivel[e]:tool[nivel[e]].append(f'{M}:{b}')
        silk={'type':'minecraft:item','name':f'{M}:{b}','conditions':[{'condition':'minecraft:match_tool','predicate':{'predicates':{'minecraft:enchantments':[{'enchantments':'minecraft:silk_touch','levels':{'min':1}}]}}}]}
        drop={'type':'minecraft:alternatives','children':[silk,{'type':'minecraft:item','name':f'{M}:gema_{e}','functions':[{'function':'minecraft:apply_bonus','enchantment':'minecraft:fortune','formula':'minecraft:ore_drops'}]}]}
    w(f'data/{M}/loot_table/blocks/{b}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[drop]}]})
w('data/minecraft/tags/block/mineable/pickaxe.json',{'values':[f'{M}:{b}' for b in blocos if b!='barril_xp']+[f'{M}:lapidadora']})
for n,t in ((1,'needs_stone_tool'),(2,'needs_iron_tool'),(3,'needs_diamond_tool')):w(f'data/minecraft/tags/block/{t}.json',{'values':tool[n]})
# geracao: veios, tamanho, y
G=dict(terra=(8,9,-20,56),vento=(6,8,0,56),agua=(5,7,-40,56),veneno=(4,6,-60,16),gelo=(2.5,6,-60,30),fogo=(2,6,-60,10),raio=(1.3,5,-60,0),sangue=(1,4,-60,-10),luz=(.9,4,-60,-10),sombra=(.8,4,-60,-30),astral=(1.6,4,10,60),vazio=(.8,4,10,60),caos=(.8,4,8,30))
for e,(v,t,a,b) in G.items():
    st=lambda n:{'Name':f'{M}:{n}'}
    if e in('astral','vazio'):tg=[{'target':{'predicate_type':'minecraft:block_match','block':'minecraft:end_stone'},'state':st('minerio_'+e)}]
    elif e=='caos':tg=[{'target':{'predicate_type':'minecraft:tag_match','tag':'minecraft:base_stone_nether'},'state':st('minerio_caos')}]
    else:tg=[{'target':{'predicate_type':'minecraft:tag_match','tag':'minecraft:stone_ore_replaceables'},'state':st('minerio_'+e)},{'target':{'predicate_type':'minecraft:tag_match','tag':'minecraft:deepslate_ore_replaceables'},'state':st(f'minerio_{e}_profundo')}]
    w(f'data/{M}/worldgen/configured_feature/veio_{e}.json',{'type':'minecraft:ore','config':{'size':t,'discard_chance_on_air_exposure':0.0,'targets':tg}})
    i=int(v);f=round((v-i)*100)
    cnt=i if not f else {'type':'minecraft:weighted_list','distribution':[{'weight':100-f,'data':i},{'weight':f,'data':i+1}]}
    w(f'data/{M}/worldgen/placed_feature/veio_{e}.json',{'feature':f'{M}:veio_{e}','placement':[{'type':'minecraft:count','count':cnt},{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':a},'max_inclusive':{'absolute':b}}},{'type':'minecraft:biome'}]})
# receitas
tem=set(esp+mats+blocos)|novos
def ing(x):
    x=x['item'] if isinstance(x,dict) and 'item' in x else ('#'+x['tag'] if isinstance(x,dict) else x)
    if x.startswith('#elementais:') or (x.startswith('elementais:') and x[11:] in tags and x[11:] not in tem):return {'tag':f'{M}:'+x.split(':')[1]}
    if x.startswith('elementais:'):return {'item':f'{M}:'+x[11:]} if x[11:] in tem else None
    assert x.startswith('minecraft:'),x
    return {'item':x}
n=0;fora=[]
for p in glob.glob(BP+'recipes/*.json'):
    r=json.load(open(p));k=[x for x in r if x!='format_version'][0];b=r[k];nome=p.split('/')[-1][:-5]
    res=b['result'];ri=res['item'] if isinstance(res,dict) else res
    if ri[11:] not in tem:continue
    saida={'id':f'{M}:'+ri[11:],'count':res.get('count',1) if isinstance(res,dict) else 1}
    if k.endswith('smithing_transform'):o={'type':'minecraft:smithing_transform','template':ing(b['template']),'base':ing(b['base']),'addition':ing(b['addition']),'result':saida};ok=[o['template'],o['base'],o['addition']]
    elif k.endswith('shaped'):
        key={a:ing(v) for a,v in b['key'].items()};ok=list(key.values())
        fus='elementais:fusao' in b['tags']
        o={'type':f'{M}:fusao' if fus else 'minecraft:crafting_shaped','pattern':b['pattern'],'key':key,'result':saida}
        if not fus:o['category']='equipment' if ri[11:] in esp else 'misc'
    elif k.endswith('shapeless'):
        L=[ing(x) for x in b['ingredients'] for _ in range(x.get('count',1))];ok=L
        if 'elementais:fusao' in b['tags']:
            ks={};ch=''
            for x in L:
                kx=json.dumps(x);ks.setdefault(kx,'ABCDEFGHI'[len(ks)]);ch+=ks[kx]
            o={'type':f'{M}:fusao','pattern':[ch[i:i+3].ljust(3) for i in range(0,len(ch),3)] if len(ch)>3 else [ch],'key':{v:json.loads(q) for q,v in ks.items()},'result':saida}
        else:o={'type':'minecraft:crafting_shapeless','category':'misc','ingredients':L,'result':saida}
    else:fora.append(nome);continue
    if None in ok:fora.append(nome);continue
    w(f'data/{M}/recipe/{nome}.json',o);n+=1
print(len(esp),'espadas',len(mats),'materiais',len(blocos),'blocos',n,'receitas; fora:',fora,len(tags),'tags')
# textos
ele={'fogo':('Queima e corta em volta','Rajada de chamas','Meteoro','Brasa: quem bate em você pega fogo','Burns and slashes around','Flame burst','Meteor','Ember: attackers catch fire'),
'gelo':('Deixa lento','Congela em volta','Nevasca que segue você','Pele Gélida: quem bate em você fica lento','Slows','Freezes nearby enemies','Blizzard that follows you','Frost Skin: attackers are slowed'),
'raio':('30% de chance de relâmpago','Relâmpago na mira','Tempestade de relâmpagos','Condutor: cada golpe adianta as recargas','30% lightning chance','Lightning at your aim','Lightning storm','Conductor: hits reduce cooldowns'),
'veneno':('Envenena e fere mais pelas costas','Nuvem tóxica na mira','Praga','Contágio: a morte espalha o veneno','Poisons, extra damage from behind','Toxic cloud at your aim','Plague','Contagion: kills spread poison'),
'vento':('Joga para cima e corta em volta','Investida','Tornado','Leveza: sem dano de queda','Launches and slashes around','Dash','Tornado','Lightness: no fall damage'),
'terra':('35% de chance de atordoar','Pancada no chão','Terremoto em três ondas','Muralha: reduz o dano recebido','35% stun chance','Ground slam','Three-wave earthquake','Bulwark: reduces damage taken'),
'agua':('Empurra o alvo',"Jato d'água",'Tsunami','Maré: cura dentro da água','Pushes the target','Water jet','Tsunami','Tide: heals in water'),
'sombra':('Enfraquece e fere mais pelas costas','Teleporte para a mira','Execução de até 6 inimigos','Esquiva: chance de evitar golpes','Weakens, extra damage from behind','Teleport to your aim','Executes up to 6 enemies','Evasion: chance to dodge'),
'luz':('Dano extra em mortos-vivos','Cura você e quem está perto','Julgamento','Segunda Chance: evita um golpe fatal','Extra damage to undead','Heals you and nearby players','Judgment','Second Chance: prevents a fatal hit'),
'sangue':('Rouba vida e corta em volta','Suga até 5 inimigos','Fúria','Sede: derrotar inimigos cura','Steals life and slashes around','Drains up to 5 enemies','Fury','Thirst: kills heal you'),
'astral':('Atravessa e chama estrelas','Cometa','Chuva de Estrelas','Constelação: mais forte à noite e no End','Pierces and calls stars','Comet','Star Rain','Constellation: stronger at night and in the End'),
'vazio':('Faz levitar e gira em volta','Buraco negro na mira','Colapso','Retorno: salva você do vazio','Levitates and sweeps around','Black hole at your aim','Collapse','Return: saves you from the void'),
'wither':('Efeito wither em até 3 alvos','Três Crânios','Tempestade Negra','Ceifador: a morte se espalha e cura','Withers up to 3 targets','Three Skulls','Black Storm','Reaper: death spreads and heals'),
'dragao':('Golpe pesado à frente','Sopro do Dragão','Queda do Dragão','Escamas: protege de explosões e projéteis','Heavy frontal blow','Dragon Breath','Dragon Fall','Scales: resists explosions and projectiles'),
'caos':('Efeito sorteado','Poder sorteado','Apocalipse','Instável: chance de zerar a recarga','Random effect','Random power','Apocalypse','Unstable: chance to reset cooldown'),
'supremo':('Wither e rasgos no vazio','Corte do Vazio','Fim de Tudo','Retorno, Muralha e Condutor','Wither and void rifts','Void Slash','End of Everything','Return, Bulwark and Conductor')}
for e,v in ele.items():
    for j,c in enumerate(('golpe','poder','super','passiva')):pt[f'espada.{M}.{e}.{c}']=v[j];en[f'espada.{M}.{e}.{c}']=v[j+4]
for k,a,b in (('dica.golpe','Golpe: %s','Hit: %s'),('dica.poder','Botão direito: %s','Right-click: %s'),('dica.super','Agachado + botão direito: %s','Sneak + right-click: %s'),('dica.passiva','Passiva: %s','Passive: %s'),
 ('aviso.mana','Mana insuficiente (precisa de %s)','Not enough mana (needs %s)'),('aviso.mira','Mire em um inimigo ou bloco','Aim at an enemy or block'),('aviso.perto','Nenhum inimigo por perto','No enemies nearby'),('aviso.sem_espaco','Sem espaço para pousar','No room to land'),('aviso.lava','Destino perigoso: lava','Dangerous destination: lava'),
 ('aviso.retorno','Retorno!','Return!'),('aviso.esquiva','Esquiva!','Dodged!'),('aviso.chance','Segunda Chance!','Second Chance!'),('aviso.ascensao','Ascensão!','Ascension!'),('barra.pronto','pronto','ready'),('barra','Poder %s  Super %s  Mana %s','Power %s  Super %s  Mana %s'),
 ('aba.espadas','SwordMasters: Espadas','SwordMasters: Swords'),('aba.fusoes','SwordMasters: Espadas de Fusão','SwordMasters: Fusion Swords'),('aba.materiais','SwordMasters: Materiais e selos','SwordMasters: Materials')):
    pt[f'{M}.{k}']=a;en[f'{M}.{k}']=b
for k,(a,b,c,d) in {'primeira':('Mestre Iniciante','Consiga sua primeira espada elemental','Novice Master','Get your first elemental sword'),'todas':('SwordMaster','Tenha as 15 armas elementais ao mesmo tempo','SwordMaster','Hold all 15 elemental weapons at once')}.items():
    t=f'advancement.{M}.{k}';pt[t+'.titulo'],pt[t+'.desc'],en[t+'.titulo'],en[t+'.desc']=a,b,c,d
    pr=k=='primeira'
    adv={} if pr else {'parent':f'{M}:primeira'}
    adv['display']={'icon':{'id':f'{M}:espada_'+('fogo' if pr else 'supremo')},'title':{'translate':t+'.titulo'},'description':{'translate':t+'.desc'},'frame':'task' if pr else 'challenge'}
    if pr:adv['display']['background']='minecraft:textures/block/deepslate_tiles.png'
    adv['criteria']={'tem':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':f'#{M}:espadas'}] if pr else [{'items':f'{M}:espada_{e}'} for e in ele if e!='supremo']}}}
    w(f'data/{M}/advancement/{k}.json',adv)
exec(open(os.path.dirname(os.path.abspath(__file__))+'/painel.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/novidades.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/dois.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/mundo21.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/reino_bichos.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/montarias.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/historia_bichos.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/tita.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/chefes3d.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/empunha.py',encoding='utf-8').read()) # 7.0: a arma do tamanho da mão de cada um
import subprocess;subprocess.run([sys.executable,os.path.dirname(os.path.abspath(__file__))+'/ceifadores.py'],check=True) # 7.2: os três ceifadores, do zero
subprocess.run([sys.executable,os.path.dirname(os.path.abspath(__file__))+'/guardioes.py'],check=True) # 7.4: os guardiões dos monarcas novos
exec(open(os.path.dirname(os.path.abspath(__file__))+'/guardas.py',encoding='utf-8').read(),dict(globals()))
exec(open(os.path.dirname(os.path.abspath(__file__))+'/particulas.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/tres.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/raridade.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/rpg.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/reino.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/construcao.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/casas.py',encoding='utf-8').read())
exec(open(os.path.dirname(os.path.abspath(__file__))+'/minerios.py',encoding='utf-8').read())
# armas, ferramentas e armas de classe remodeladas na 3.3 (arquivo do dono do mod)
import zipfile
for _n in(_z:=zipfile.ZipFile(os.path.dirname(os.path.abspath(__file__))+'/../arte/armas_3_3.zip')).namelist():
    if _n.split('/')[-1].rsplit('.',1)[0] in LISAS.ARMA:continue # estas foram refeitas na 6.6
    _p=R+'assets/swordmasters/'+_n;os.makedirs(os.path.dirname(_p),exist_ok=True);open(_p,'wb').write(_z.read(_n))
# o graveto comum não serve mais: todo equipamento leva o Graveto Divino
_gr=0;_obra={l.split()[0] for l in CONS} # escada, porta e estandarte continuam com graveto comum
for _p in glob.glob(f'{R}data/{M}/recipe/*.json'):
    _t=open(_p,encoding='utf-8').read()
    if '"minecraft:stick"' in _t and (json.loads(_t).get('result') or {}).get('id','').split(':')[-1] not in _obra:open(_p,'w',encoding='utf-8').write(_t.replace('"minecraft:stick"',f'"{M}:graveto_divino"'));_gr+=1
print(_gr,'receitas com graveto divino')
# os selos dos chefes pedem diamante, não netherita
for _p in glob.glob(f'{R}data/{M}/recipe/selo_*.json'):
    _t=open(_p,encoding='utf-8').read();open(_p,'w',encoding='utf-8').write(_t.replace('minecraft:netherite_ingot','minecraft:diamond').replace('minecraft:netherite_block','minecraft:diamond_block'))
_sb=dict(globals());exec(open(os.path.dirname(os.path.abspath(__file__))+'/simbolos.py',encoding='utf-8').read(),_sb);_sb['salvar_simbolos']();print(len(_sb['SB']),'ícones de habilidade')
for _i in range(1,16):
    _q,_e,_k=('Classe principal','Main class',_i) if _i<7 else ('Segunda classe','Second class',_i-6) if _i<12 else ('Monarca','Monarch',_i-11);pt[f'key.{M}.hab{_i}'],en[f'key.{M}.hab{_i}']=f'{_q}: habilidade {_k}',f'{_e}: ability {_k}'
for _k,_a,_b in(('habilidade','Usar habilidade da classe','Use class ability'),('segunda','Usar habilidade da segunda classe','Use second class ability'),('monarca','Usar habilidade do monarca','Use monarch ability'),('trocar','Trocar habilidade (Shift: segunda classe, Ctrl: monarca)','Switch ability (Shift: second class, Ctrl: monarch)')):pt[f'key.{M}.{_k}'],en[f'key.{M}.{_k}']=_a,_b
nvs(('cl.dica1','%s usa, Shift + %s troca','%s uses, Shift + %s switches'),('cl.dica2','%s usa, Ctrl + %s troca','%s uses, Ctrl + %s switches'),
 ('op.tecla_segunda','Tecla da segunda classe','Second class key'),('op.tecla_segunda.diz','Usa a habilidade da sua segunda classe. Para trocar qual, segure Shift e aperte a tecla de trocar.','Uses the ability of your second class. To change which one, hold Shift and press the switch key.'),
 ('op.tecla_monarca','Tecla do monarca','Monarch key'),('op.tecla_monarca.diz','Usa o poder do seu monarca. Para trocar qual, segure Ctrl e aperte a tecla de trocar.','Uses the power of your monarch. To change which one, hold Ctrl and press the switch key.'),
 ('aviso.sem_segunda','Você ainda não tem segunda classe','You do not have a second class yet'),('aviso.sem_monarca','Você ainda não despertou um monarca','You have not awakened a monarch yet'))
for _o,_a in((pt,'\nAs duas classes lutam juntas: R usa a habilidade da principal e Z a da segunda, cada uma com o seu ícone e a sua recarga. Y usa o poder do monarca.\nG troca a habilidade da principal, Shift + G a da segunda e Ctrl + G a do monarca.'),(en,'\nBoth classes fight together: R uses the ability of the main one and Z the one of the second, each with its own icon and cooldown. Y uses the power of the monarch.\nG switches the ability of the main class, Shift + G of the second and Ctrl + G of the monarch.')):_o[f'{M}.guia.classes.texto']+=_a
exec(open(os.path.dirname(os.path.abspath(__file__))+'/arqueira.py',encoding='utf-8').read(),dict(globals())) # 4.9
exec(open(os.path.dirname(os.path.abspath(__file__))+'/cozinha.py',encoding='utf-8').read(),_cz:=dict(globals()));PRATOS=_cz['PRATOS'] # 4.8
exec(open(os.path.dirname(os.path.abspath(__file__))+'/eventos.py',encoding='utf-8').read(),dict(globals())) # 5.0
exec(open(os.path.dirname(os.path.abspath(__file__))+'/duelo.py',encoding='utf-8').read(),dict(globals())) # 5.1
exec(open(os.path.dirname(os.path.abspath(__file__))+'/pacto.py',encoding='utf-8').read(),dict(globals())) # 9.2
exec(open(os.path.dirname(os.path.abspath(__file__))+'/coliseu.py',encoding='utf-8').read(),dict(globals())) # 8.0
exec(open(os.path.dirname(os.path.abspath(__file__))+'/combate.py',encoding='utf-8').read(),dict(globals())) # 5.2
exec(open(os.path.dirname(os.path.abspath(__file__))+'/talentos.py',encoding='utf-8').read(),dict(globals())) # 5.5
exec(open(os.path.dirname(os.path.abspath(__file__))+'/historia.py',encoding='utf-8').read(),dict(globals())) # 6.0
exec(open(os.path.dirname(os.path.abspath(__file__))+'/fortaleza.py',encoding='utf-8').read(),dict(globals())) # 6.2
exec(open(os.path.dirname(os.path.abspath(__file__))+'/eras.py',encoding='utf-8').read(),dict(globals())) # 6.5
exec(open(os.path.dirname(os.path.abspath(__file__))+'/vocacoes.py',encoding='utf-8').read(),dict(globals()))
exec(open(os.path.dirname(os.path.abspath(__file__))+'/golpes.py',encoding='utf-8').read(),dict(globals())) # à parte, para não misturar os nomes curtos
subprocess.run([sys.executable,'-W','ignore',os.path.dirname(os.path.abspath(__file__))+'/ataques93.py'],check=True) # 9.3: as texturas dos ataques
exec(open(os.path.dirname(os.path.abspath(__file__))+'/lua.py',encoding='utf-8').read(),dict(globals())) # 7.5
exec(open(os.path.dirname(os.path.abspath(__file__))+'/monarcas.py',encoding='utf-8').read(),dict(globals())) # 7.4
exec(open(os.path.dirname(os.path.abspath(__file__))+'/caminhos.py',encoding='utf-8').read(),dict(globals())) # 7.3
exec(open(os.path.dirname(os.path.abspath(__file__))+'/porte.py',encoding='utf-8').read(),dict(globals())) # 6.9
exec(open(os.path.dirname(os.path.abspath(__file__))+'/lutador.py',encoding='utf-8').read(),dict(globals())) # 9.0
exec(open(os.path.dirname(os.path.abspath(__file__))+'/posturas.py',encoding='utf-8').read(),dict(globals())) # 7.2
exec(open(os.path.dirname(os.path.abspath(__file__))+'/livro.py',encoding='utf-8').read())
for _k in pt: # as espadas de Água e de Raio também são katanas
    if re.match(rf'item\.{M}\.espada_(agua|raio)(_|$)',_k):pt[_k]=pt[_k].replace('Espada de','Katana de');en[_k]=re.sub(r'(Water|Lightning) Sword',r'\1 Katana',en[_k])
# 9.2: capuz não é elmo; o nome acompanha o estilo da armadura (trajes.py)
for _t0,_p0,_e0,_p1,_e1 in(('elmo','Elmo','Helmet','Capuz','Hood'),('peitoral','Peitoral','Chestplate','Manto','Robe')):
    for _k in pt:
        _m=re.match(rf'item\.{M}\.(?:traje_)?{_t0}_([a-z]+)',_k)
        if _m and _m[1] in('astral arcano invocador'+(' sombra vento veneno assassino arqueira' if _t0=='elmo' else '')).split():pt[_k]=pt[_k].replace(_p0,_p1);en[_k]=en[_k].replace(_e0,_e1)
        elif _m and _t0=='elmo' and _m[1]=='wither':pt[_k]=pt[_k].replace('Elmo','Caveira');en[_k]=en[_k].replace('Helmet','Skull')
_sv=dict(globals());exec(open(os.path.dirname(os.path.abspath(__file__))+'/serventia.py',encoding='utf-8').read(),_sv) # textos do JEI
_pd={**globals(),'EMB_':EMB};exec(open(os.path.dirname(os.path.abspath(__file__))+'/pedraria.py',encoding='utf-8').read(),_pd) # 8.1: texturas de bloco em 32x32
exec(open(os.path.dirname(os.path.abspath(__file__))+'/vivos.py',encoding='utf-8').read(),_pd) # 9.1: placas entalhadas e blocos que se mexem
for l,o in (('pt_br',pt),('pt_pt',pt),('en_us',en)):w(f'assets/{M}/lang/{l}.json',o)
shutil.copy(RP+'pack_icon.png',R+f'assets/{M}/icon.png')

import subprocess;subprocess.run([sys.executable,os.path.dirname(os.path.abspath(__file__))+'/armas68.py'],check=True) # 6.8: todas as armas, por último
subprocess.run([sys.executable,os.path.dirname(os.path.abspath(__file__))+'/samurai.py'],check=True) # 9.0: armaduras de samurai e luvas
import pickle;pickle.dump(_mats,open('/tmp/mats.pk','wb'));_pl={'__file__':os.path.dirname(os.path.abspath(__file__))+'/pele.py','__name__':'pele'};exec(open(_pl['__file__'],encoding='utf-8').read(),_pl)
if not os.environ.get('SEM_PELE'):_pl['tudo'](_mats) # 9.1: a pele nova dos monstros
if not os.environ.get('SEM_CORPO'):subprocess.run([sys.executable,'-W','ignore',os.path.dirname(os.path.abspath(__file__))+'/corpos.py'],check=True) # 9.2: o corpo esculpido dos monstros antigos
