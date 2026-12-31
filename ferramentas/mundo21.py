# Conteúdo da 2.1: monstros, chefes, estruturas, vilas, itens, armas dos chefes e força das espadas; usado por porta.py depois de dois.py
import io
exec(open(LOC+'bichos.py',encoding='utf-8').read());exec(open(LOC+'lugares21.py',encoding='utf-8').read())
_g=dict(ARTE);exec(open(LOC+'arte21.py',encoding='utf-8').read(),_g);ITEM21,ART21,ARMA21=_g['ITEM21'],_g['ART21'],_g['ARMA21']
ARTE['desenha']({**ITEM21,**{'art_'+k:v for k,v in ART21.items()}})
# ---------- força: cada nível vale bem mais que o anterior ----------
_f=(1.2,1.6,2.1,2.8,3.7);_l=[];MAIS=1.95 # 7.1: todas as armas batem 30% mais; 7.5: outros 50%
_b1={l.split()[0].split('_')[1]:int(l.split()[1]) for l in open(R+'espadas.txt') if len(l.split()[0].split('_'))==2}
for l in open(R+'espadas.txt').read().split('\n'):
    c=l.split(' ')
    if len(c)>2:
        n=c[0].split('_');k=int(n[2])-1 if len(n)>2 else 0;b=_b1[n[1]];c[1]=str(round(MAIS*(b*(1.1+.45*k) if n[1]=='supremo' else b*_f[k])))
    _l.append(' '.join(c))
open(R+'espadas.txt','w').write('\n'.join(_l));_l=[]
for l in open(R+'armas.txt').read().split('\n'):
    c=l.split(' ')
    if len(c)>2 and c[0].startswith('adaga_'):c[1]=str(round(MAIS*int(c[1])*((1.4 if c[0].endswith('_2') else 1.2) if 'supremo' in c[0] else 2.1 if c[0].endswith('_2') else 1.5)))
    elif len(c)>2:c[1]=str(round(MAIS*int(c[1])*(1.35 if c[0].endswith('_2') and 'supremo' not in c[0] else 1.15)))
    _l.append(' '.join(c))
open(R+'armas.txt','w').write('\n'.join(_l))
# os chefes acompanham as espadas novas
_l=[]
for l in open(R+'monstros.txt').read().split('\n'):
    c=l.split(' ')
    if len(c)>10 and c[9]=='1':c[1]=str(int(float(c[1])*1.5))
    _l.append(' '.join(c))
open(R+'monstros.txt','w').write('\n'.join(_l))
# ---------- monstros ----------
LAMINA['cavaleiro_estelar']='astral';LAMINA['senhor_brasas']='dragao+fogo';LAMINA['espantalho']='rustica';LAMINA['carrasco']='carrasco'
H4='olhar,humano_parado,humano_andar,atacar';GO='olhar,golem_parado,golem_andar,golem_atacar';AV='olhar,ave_voar,ave_atacar'
for n,num,c1,c2,an,sq,a,b in(
 ('javali_runico','90 10 0.31 1.3 1.5 0.95 0 0 0 0.3 25 40','#6b4a34','#4fe8d8',H4,'presa_runica*0*2,carne_javali*1*3','Javali Rúnico','Runic Boar'),
 ('yeti','260 16 0.25 1.6 2.9 1.05 0 0 0 0.6 50 90','#e6eef5','#6f8aa8',GO,'pelo_yeti*1*3,gema_gelo*0*2','Yeti','Yeti'),
 ('espantalho','130 12 0.3 0.8 2.3 1 0 1 0 0 30 50','#d8b04a','#34456b',H4,'palha_maldita*1*2','Espantalho Maldito','Cursed Scarecrow'),
 ('cogumelao','150 11 0.23 1.1 2 0.95 0 0 0 0.2 30 50','#8a2f8f','#4fe0c0',H4,'esporo_luz*1*2','Fungo Andante','Walking Fungus'),
 ('mariposa','90 10 0.36 1.2 1.3 0.9 0 0 0 0 25 45','#6f6bd0','#f0e6a8',AV,'po_lunar*1*2','Mariposa Lunar','Lunar Moth'),
 ('salamandra','160 14 0.31 1.4 1.1 1 1 0 0 0.2 40 65','#3a1e1c','#ff8a1c',H4+',cauda_mexe,salamandra_morder','escama_magma*1*2','Salamandra de Magma','Magma Salamander'),
 ('carrasco','300 20 0.27 1.1 2.6 1.1 1 0 0 0.5 60 110','#3a3640','#ff5a14',H4,'ferro_carrasco*1*2,gema_sangue*0*2','Carrasco das Brasas','Ember Executioner'),
 ('brasalume','120 13 0.29 1.1 2.1 1 1 0 0 0 40 65','#a8341c','#ffd84a','olhar,flutuar,atacar','gel_brasa*1*2','Brasalume','Emberglow'),
 ('sentinela','320 18 0.23 1.7 3 1.05 1 0 0 0.8 60 130','#a87ba8','#e6e2a8',GO,'lasca_purpur*1*3','Sentinela de Purpur','Purpur Sentinel'),
 ('arraia','150 15 0.38 1.7 1.1 1.05 1 0 0 0 45 90','#1c1440','#8a5cff',AV,'membrana_estelar*1*2','Arraia do Vazio','Void Ray'),
 ('cavaleiro_estelar','200 17 0.32 0.9 2.3 1.05 1 0 0 0.2 50 110','#2f3a78','#d8c06a',H4+',halo_so','poeira_estelar*1*3,gema_astral*0*2','Cavaleiro Estelar','Star Knight'),
 ('hidra','4200 22 0.25 3.4 4.6 1.5 0 0 1 1.0 1800 1700','#2f6b46','#c0392b','humano_andar,hidra_mexe,hidra_morder,cauda_mexe','coracao_hidra*1*1,presa_hidra*-2*1,gema_veneno*12*26,gema_agua*8*18,essencia*1*3','Hidra do Pântano','Swamp Hydra'),
 ('tita_areia','4800 24 0.23 3.2 5.2 1.8 0 0 1 1.0 1800 1700','#d9c07a','#1fb8c8',GO+',halo_so','nucleo_areia*1*1,punho_tita*-2*1,gema_terra*12*26,gema_luz*8*18,essencia*1*3','Titã de Areia','Sand Titan'),
 ('senhor_brasas','6200 28 0.31 1.8 4.4 1.7 1 0 1 1.0 2400 2300','#201820','#ff6a14',H4+',brasas_mexe','coroa_quebrada*1*1,lamina_brasas*-2*1,gema_fogo*16*30,gema_dragao*0*0,essencia*2*4','Senhor das Brasas','Lord of Embers'),
 ('devorador','7500 32 0.3 3.4 4.6 1.6 1 0 1 1.0 3000 3000','#140c34','#ffe27a','olhar,flutuar,halo_so,devora,devora_morder,atacar','olho_devorador*1*1,foice_estelar*-2*1,gema_astral*16*30,gema_vazio*12*24,essencia*2*5','Devorador Estelar','Star Devourer'),
 ('forjador','13000 40 0.3 3 5.6 1.75 1 0 1 1.0 6000 6000','#2a2f3c','#ffb428',H4+',halo_so','coracao_forja*1*1,lamina_primordial*-2*1,gema_fogo*18*32,gema_sangue*14*28,essencia*4*8','Forjador Primordial','Primordial Smith'),
 ('mestre_dojo','2700 16 0.35 0.9 2.3 1.2 0 0 1 1.0 1300 1200','#b83420','#f0c860',H4,'faixa_mestre*1*2,punhos_mestre*-2*1,gema_raio*10*20,gema_vento*10*20,essencia*1*2','Mestre do Dojo','Dojo Master')):
    g,im=FERAS[n];im.save(f'/tmp/f_{n}.png');monstro3d(n,f'/tmp/f_{n}.png',g);sq=sq.replace(',gema_dragao*0*0','')
    acresc('monstros.txt',f'{n} {num} {c1} {c2} {an} {sq}')
    pt[f'entity.{M}.{n}'],en[f'entity.{M}.{n}']=a,b;o=f'ovo_{n}';pt[f'item.{M}.{o}'],en[f'item.{M}.{o}']='Ovo de '+a,b+' Spawn Egg';w(f'assets/{M}/models/item/{o}.json',{'parent':'minecraft:item/template_spawn_egg'})
S_=lambda f,a,b='anim_time':f'math.sin(query.{b} * {f}) * {a}'
AT='math.sin(variable.attack_time * 180)'
_a=json.load(open(AS+'animacoes.json'))
_a['cauda_mexe']={f'cauda{i}':{'rotation':[0,f'math.sin(query.anim_time * 90 - {i*45}) * {8+i*3}',0]} for i in range(4)}
_a['salamandra_morder']={'queixo':{'rotation':[f'34 * {AT}',0,0]},'cabeca':{'rotation':[f'-22 * {AT}',0,0]}}
_a['hidra_mexe']={'corpo':{'position':[0,S_(55,.4),0]}}
for k in range(3):
    for j,c in enumerate('abc'):_a['hidra_mexe'][f'pesc{k}{c}']={'rotation':[f'math.sin(query.anim_time * {58+k*9} + {k*110-j*40}) * {4+j*2}',0,f'math.sin(query.anim_time * {47+k*7} + {k*90-j*50}) * {5+j*3}']}
    _a['hidra_mexe']['cabeca'+('' if k==0 else str(k))]={'rotation':[f'math.sin(query.anim_time * 70 + {k*120}) * -7','query.target_y_rotation * 0.6',0]};_a['hidra_mexe'][f'queixo{k}']={'rotation':[f'8 + math.sin(query.anim_time * 85 + {k*140}) * 8',0,0]}
_a['hidra_morder']={'pesc0a':{'rotation':[f'30 * {AT}',0,0]},'pesc0b':{'rotation':[f'18 * {AT}',0,0]},'queixo0':{'rotation':[f'34 * {AT}',0,0]},'pesc1a':{'rotation':[f'20 * {AT}',0,0]},'pesc2a':{'rotation':[f'20 * {AT}',0,0]},'queixo1':{'rotation':[f'24 * {AT}',0,0]},'queixo2':{'rotation':[f'24 * {AT}',0,0]}}
_a['brasas_mexe']={'braco2_d':{'rotation':[S_(70,9),0,S_(55,6)]},'braco2_e':{'rotation':[S_(63,9),0,S_(50,6)]}}
_a['devora']={'tampa':{'rotation':[f'-7 + {S_(65,6)}',0,0]},'queixo':{'rotation':[f'6 + {S_(65,7)}',0,0]},'lingua':{'rotation':[S_(110,6),S_(75,10),0]}}
_a['devora_morder']={'tampa':{'rotation':[f'-38 * {AT}',0,0]},'queixo':{'rotation':[f'24 * {AT}',0,0]},'corpo':{'position':[0,0,f'-9 * {AT}']}}
json.dump(_a,open(AS+'animacoes.json','w'),separators=(',',':'))
# ---------- estruturas ----------
PV=json.load(open(R+'plantas.json'));PV.update(LG)
BI21=dict(javali_runico='plains sunflower_plains meadow #forest #taiga',yeti='snowy_plains ice_spikes snowy_taiga grove snowy_slopes',espantalho='plains sunflower_plains #savanna meadow',cogumelao='swamp mangrove_swamp dark_forest #jungle',mariposa='#forest cherry_grove flower_forest meadow',hidra='swamp mangrove_swamp #jungle',tita_areia='desert #badlands',mestre_dojo='cherry_grove plains sunflower_plains bamboo_jungle birch_forest forest meadow')
for k in LG:
    t=LG[k]['tipo'];d='#nether' if t in('nether','colosso') else '#end' if t in('fim','soberano') else BI21[k]
    w(f'data/{M}/tags/worldgen/biome/tem_{k}.json',{'values':B_(d)})
    w(f'data/{M}/worldgen/structure/{k}.json',{'type':f'{M}:planta','planta':k,'biomes':f'#{M}:tem_{k}','step':'underground_decoration' if t in('nether','colosso') else 'top_layer_modification','spawn_overrides':{},'terrain_adaptation':'none'})
    if LG[k]['ped']:w(f'data/{M}/tags/worldgen/structure/{k}.json',{'values':[f'{M}:{k}']})
for n,t,p in(('superficie','sol',2),('nether','nether',1),('fim','fim',1)):
    f=R+f'data/{M}/worldgen/structure_set/{n}.json';d=json.load(open(f));d['structures']+=[{'structure':f'{M}:{k}','weight':p} for k,v in LG.items() if v['tipo']==t]
    if n!='superficie':d['placement']['spacing']-=1
    json.dump(d,open(f,'w'),separators=(',',':'))
for i,(n,a,b) in enumerate((('hidra',30,12),('tita_areia',28,12),('senhor_brasas',22,9),('devorador',26,11),('forjador',30,12),('mestre_dojo',28,11))):
    q={'type':'minecraft:random_spread','spacing':a,'separation':b,'salt':90417733+i*1311}
    if i<2 or i>4:q['exclusion_zone']={'other_set':f'{M}:superficie','chunk_count':2}
    w(f'data/{M}/worldgen/structure_set/{n}.json',{'structures':[{'structure':f'{M}:{n}','weight':1}],'placement':q})
BAU=dict(javali_runico=(('*presa_runica',1,4,.9),('*carne_javali',2,6,.8),('*gema_terra',2,6,.7),('*art_runa_javali',1,1,.04)),yeti=(('*pelo_yeti',2,6,.9),('*gema_gelo',2,6,.7),('*art_manto_yeti',1,1,.04),('packed_ice',4,10,.5)),
 espantalho=(('*palha_maldita',2,5,.9),('wheat',6,16,.8),('golden_carrot',2,5,.4),('*gema_veneno',1,4,.5)),cogumelao=(('*esporo_luz',2,6,.9),('*ensopado_fungo',1,2,.6),('*gema_veneno',2,5,.6),('red_mushroom',3,8,.7)),
 mariposa=(('*po_lunar',2,6,.9),('*gema_luz',1,4,.5),('*gema_sombra',1,4,.5),('*art_asa_lunar',1,1,.04)),salamandra=(('*escama_magma',2,6,.9),('*gema_fogo',2,6,.7),('blaze_powder',2,6,.6),('gold_ingot',3,9,.6)),
 carrasco=(('*ferro_carrasco',2,5,.9),('*gema_sangue',2,5,.6),('netherite_scrap',1,1,.2),('gold_ingot',3,9,.6)),brasalume=(('*gel_brasa',2,6,.9),('*gema_raio',1,4,.5),('glowstone_dust',4,12,.7),('magma_cream',2,5,.6)),
 sentinela=(('*lasca_purpur',3,8,.9),('*gema_vazio',2,5,.6),('diamond',2,5,.6),('ender_pearl',2,5,.7)),arraia=(('*membrana_estelar',2,6,.9),('*gema_astral',2,5,.6),('chorus_fruit',4,10,.7),('diamond',1,4,.5)),
 cavaleiro_estelar=(('*poeira_estelar',2,7,.9),('*frasco_estrelas',1,2,.6),('*gema_astral',2,6,.7),('experience_bottle',3,9,.7)))
EXT|=set(ITEM21)|{'art_'+k for k in ART21}
for k,l in BAU.items():w(f'data/{M}/loot_table/bau/{k}.json',{'type':'minecraft:chest','pools':[p for p in[pote(*x) for x in l]+[pote(*x) for x in CO] if p]})
# ---------- vilas: maiores, em oito estilos e no lugar das do jogo ----------
_velhas=dict(praca=praca,forja=forja,torre=torre,caca=caca,joia=joia,casa1=casa1,casa2=casa2,horta=horta,poste=poste);ESTILO.update(ESTILO21)
for e,k in ESTILO.items():
    for n,f in {**_velhas,**NOVAS}.items():
        if e in VILA_JA and n in _velhas:continue
        o,g=f(k);PV[f'vila_{e}_{n}']=dict(tipo='vila',raio=o.r,altura=o.h,base=k['a'],y=[0,0],monstros=0,bicho='',livre=True,baus=o.baus,ped=None,blocos=o.bl,ops=o.ops,gente=g)
json.dump(PV,open(R+'plantas.json','w'),separators=(',',':'))
BV.update(planicie='plains sunflower_plains meadow flower_forest forest birch_forest',neve='snowy_plains snowy_taiga',taiga='taiga old_growth_pine_taiga old_growth_spruce_taiga',pantano='swamp mangrove_swamp',selva='jungle sparse_jungle bamboo_jungle',cerejeira='cherry_grove')
for e in ESTILO:
    w(f'data/{M}/tags/worldgen/biome/tem_vila_{e}.json',{'values':['minecraft:'+x for x in BV[e].split()]})
    w(f'data/{M}/worldgen/structure/vila_{e}.json',{'type':f'{M}:vila','estilo':e,'biomes':f'#{M}:tem_vila_{e}','step':'surface_structures','spawn_overrides':{},'terrain_adaptation':'none'})
os.remove(R+f'data/{M}/worldgen/structure_set/vila.json')
w('data/minecraft/worldgen/structure_set/villages.json',{'structures':[{'structure':f'{M}:vila_{e}','weight':1} for e in ESTILO],'placement':{'type':'minecraft:random_spread','spacing':34,'separation':8,'salt':10387312}})
w(f'data/{M}/tags/worldgen/structure/vila.json',{'values':[f'{M}:vila_{e}' for e in ESTILO]})
w('data/minecraft/tags/worldgen/structure/village.json',{'replace':True,'values':[f'{M}:vila_{e}' for e in ESTILO]})
for a,l in dict(desert='deserto',plains='planicie cerejeira',savanna='savana',snowy='neve',taiga='taiga pantano selva').items():w(f'data/minecraft/tags/worldgen/structure/on_{a}_village_maps.json',{'replace':True,'values':[f'{M}:vila_{e}' for e in l.split()]})
for n,l in dict(taverna=(('bread',2,6,1),('baked_potato',2,6,.8),('emerald',1,3,.6),('*elixir_vida',1,1,.4),('*moeda_alma',1,4,.6)),templo=(('gold_ingot',1,4,.8),('golden_apple',1,1,.25),('*gema_luz',1,3,.5),('*elixir_vida',1,2,.5),('candle',2,5,.7)),
 ferreiro=(('iron_ingot',3,9,1),('coal',4,12,.8),('diamond',1,2,.3),('iron_pickaxe',1,1,.3),('*gema_terra',2,5,.6),('*gema_fogo',1,3,.4)),biblioteca=(('book',2,6,1),('paper',4,12,.8),('experience_bottle',1,4,.5),('*pergaminho_xp',1,1,.15),('*livro_magia_1',1,1,.1)),
 casa3=(('bread',1,4,.9),('apple',1,5,.8),('emerald',1,3,.5),('*moeda_alma',1,3,.4)),moinho=(('wheat',6,18,1),('wheat_seeds',4,12,.8),('bread',2,6,.8),('*moeda_alma',1,2,.4))).items():w(f'data/{M}/loot_table/bau/vila_{n}.json',{'type':'minecraft:chest','pools':[p for p in[pote(*x) for x in l] if p]})
# ---------- itens ----------
MAT21=(('presa_runica','Presa Rúnica','Runic Tusk','Cai do Javali Rúnico','Drops from the Runic Boar'),('pelo_yeti','Pelo de Yeti','Yeti Fur','Cai do Yeti','Drops from the Yeti'),('palha_maldita','Palha Maldita','Cursed Straw','Cai do Espantalho Maldito','Drops from the Cursed Scarecrow'),
 ('esporo_luz','Esporo de Luz','Light Spore','Cai do Fungo Andante','Drops from the Walking Fungus'),('po_lunar','Pó Lunar','Lunar Dust','Cai da Mariposa Lunar','Drops from the Lunar Moth'),('escama_magma','Escama de Magma','Magma Scale','Cai da Salamandra de Magma','Drops from the Magma Salamander'),
 ('ferro_carrasco','Ferro do Carrasco','Executioner\'s Iron','Cai do Carrasco das Brasas','Drops from the Ember Executioner'),('gel_brasa','Gel de Brasa','Ember Gel','Cai do Brasalume','Drops from the Emberglow'),('lasca_purpur','Lasca de Purpur','Purpur Shard','Cai da Sentinela de Purpur','Drops from the Purpur Sentinel'),
 ('membrana_estelar','Membrana Estelar','Star Membrane','Cai da Arraia do Vazio','Drops from the Void Ray'),('poeira_estelar','Poeira Estelar','Stardust','Cai do Cavaleiro Estelar','Drops from the Star Knight'),
 ('coracao_hidra','Coração da Hidra','Hydra Heart','Cai da Hidra do Pântano','Drops from the Swamp Hydra'),('nucleo_areia','Núcleo de Areia','Sand Core','Cai do Titã de Areia','Drops from the Sand Titan'),('coroa_quebrada','Coroa Quebrada','Broken Crown','Cai do Senhor das Brasas','Drops from the Lord of Embers'),('olho_devorador','Olho do Devorador','Devourer\'s Eye','Cai do Devorador Estelar','Drops from the Star Devourer'),('coracao_forja','Coração da Forja','Heart of the Forge','Cai do Forjador Primordial','Drops from the Primordial Smith'),('faixa_mestre','Faixa do Mestre',"Master's Belt",'Cai do Mestre do Dojo','Drops from the Dojo Master'))
for i,a,b,c,d in MAT21:item_novo(i,a,b);nv(f'item.{i}.onde',c,d)
open(R+'materiais21.txt','w').write('\n'.join(x[0] for x in MAT21)+'\n')
for i,a,b,c,d in(('carne_javali','Carne de Javali','Boar Meat','Asse na fornalha para render mais','Cook it for more'),('carne_javali_assada','Carne de Javali Assada','Roasted Boar','Enche muito e dá Força por 20 s','Very filling and gives Strength for 20 s'),
 ('ensopado_fungo','Ensopado de Fungo','Fungus Stew','Enche bem e cura aos poucos','Filling and heals over time'),('frasco_estrelas','Frasco de Estrelas','Bottle of Stars','Enche a mana e deixa cair devagar por 1 minuto','Fills your mana and gives Slow Falling for 1 minute')):item_novo(i,a,b);nv('item.'+i,c,d)
CH21=dict(hidra=('Selo da Hidra','Hydra Seal','Santuário da Hidra','Hydra Shrine','Pântanos e selvas','Swamps and jungles'),tita_areia=('Selo do Titã','Titan Seal','Templo do Titã','Titan Temple','Desertos e terras áridas','Deserts and badlands'),
 senhor_brasas=('Selo das Brasas','Ember Seal','Trono das Brasas','Ember Throne','Nether','Nether'),devorador=('Selo do Devorador','Devourer Seal','Boca das Estrelas','Mouth of Stars','The End','The End'),
 forjador=('Selo do Forjador','Smith Seal','Forja Eterna','Eternal Forge','Nether','Nether'),
 mestre_dojo=('Selo do Dojo','Dojo Seal','Dojo das Cerejeiras','Cherry Dojo','Planícies, florestas e cerejeiras','Plains, forests and cherry groves'))
_pd=lambda im,a,b:Image.merge('RGBA',[Image.eval(c,lambda v:v) for c in im.split()])
def tinge(im,c):
    a=np.asarray(im.convert('RGBA')).astype(float);l=a[...,:3].mean(-1,keepdims=True)/255;c=np.array([int(c[i:i+2],16) for i in(0,2,4)],float);x=np.where(l<.5,c*l*2,c+(255-c)*(l*2-1));a[...,:3]=a[...,:3]*.25+x*.75;return Image.fromarray(a.clip(0,255).astype(np.uint8))
_pa=Image.open(RP+'textures/blocks/pedestal_mestre.png')
for (k,(a,b,c,d,e,f)),cor in zip(CH21.items(),('4f9a5a','e0b040','e0601c','7a4ae0','c8883c','c84030')):
    item_novo('selo_'+k,a,b);nv('lugar.'+k,c,d);nv('lu.'+k,f'{e}. Use o {a} no pedestal',f'{f}. Use the {b} on the pedestal');nv('aviso.selo.'+k,f'O {a} só funciona em: {e}',f'The {b} only works in: {f}')
    png(tinge(_pa,cor),f'textures/block/pedestal_{k}.png');m=json.load(open(AS+'models/block/pedestal_mestre.json'));m['textures']={'0':f'{M}:block/pedestal_{k}','particle':f'{M}:block/pedestal_{k}'};w(f'assets/{M}/models/block/pedestal_{k}.json',m)
    w(f'assets/{M}/blockstates/pedestal_{k}.json',{'variants':{'':{'model':f'{M}:block/pedestal_{k}'}}});w(f'assets/{M}/models/item/pedestal_{k}.json',{'parent':f'{M}:block/pedestal_{k}'});pt[f'block.{M}.pedestal_{k}'],en[f'block.{M}.pedestal_{k}']='Pedestal: '+pt[f'entity.{M}.{k}'],'Pedestal: '+en[f'entity.{M}.{k}']
for k,a,b,c,d in(('javali_runico','Toca do Javali','Boar Den','Campos, florestas e taigas','Fields, forests and taigas'),('yeti','Gruta do Yeti','Yeti Cave','Neve','Snow'),('espantalho','Milharal Maldito','Cursed Field','Planícies e savanas','Plains and savannas'),('cogumelao','Anel de Fungos','Fungus Ring','Pântanos, selvas e florestas escuras','Swamps, jungles and dark forests'),('mariposa','Lago Lunar','Lunar Lake','Florestas e cerejeiras','Forests and cherry groves'),
 ('salamandra','Ninho de Salamandras','Salamander Nest','Nether','Nether'),('carrasco','Pátio do Carrasco','Executioner\'s Yard','Nether','Nether'),('brasalume','Recife em Chamas','Burning Reef','Nether','Nether'),('sentinela','Torre de Purpur','Purpur Tower','Ilhas do The End','The End islands'),('arraia','Jardim de Cristais','Crystal Garden','Ilhas do The End','The End islands'),('cavaleiro_estelar','Observatório Estelar','Star Observatory','Ilhas do The End','The End islands')):
    nv('lugar.'+k,a,b);nv(f'lugar.{k}.monstro',pt[f'entity.{M}.{k}'],en[f'entity.{M}.{k}']);nv(f'lugar.{k}.onde',c,d)
_b=json.load(open(R+'bonus.json'))
for k,a,b,bo,mb,ch,c,d,e,f in(('runa_javali','Runa do Javali','Boar Rune',{'dano':4,'defesa':4},[],0,'+4%% de dano; 4%% menos dano recebido','+4%% damage; 4%% less damage taken','Fabrique com 4 Presas Rúnicas, ou na Toca do Javali','Craft it with 4 Runic Tusks, or in the Boar Den'),
 ('manto_yeti','Manto do Yeti','Yeti Mantle',{'vida':4,'defesa':5},[],0,'+2 corações; 5%% menos dano recebido','+2 hearts; 5%% less damage taken','Fabrique com 6 Pelos de Yeti, ou na Gruta do Yeti','Craft it with 6 Yeti Furs, or in the Yeti Cave'),
 ('asa_lunar','Asa Lunar','Lunar Wing',{'danoNoite':15,'desvio':4},[],0,'+15%% de dano à noite; 4%% de chance de desviar','+15%% damage at night; 4%% dodge chance','Fabrique com 6 Pós Lunares, ou no Lago Lunar','Craft it with 6 Lunar Dusts, or in the Lunar Lake'),
 ('escama_hidra','Escama da Hidra','Hydra Scale',{'regen':1,'vida':6,'semveneno':1},['hidra'],25,'Cura meio coração por segundo; +3 corações; imune a veneno','Heals half a heart per second; +3 hearts; immune to poison','Hidra do Pântano','Swamp Hydra'),
 ('areia_eterna','Areia Eterna','Eternal Sand',{'recarga':12,'defesa':10},['tita_areia'],25,'Recarga 12%% menor; 10%% menos dano recebido','12%% shorter cooldowns; 10%% less damage taken','Titã de Areia','Sand Titan'),
 ('brasa_real','Brasa Real','Royal Ember',{'dano':14,'semfogo':1,'critico':5},['senhor_brasas'],25,'+14%% de dano; +5%% de crítico; imune a fogo e lava','+14%% damage; +5%% critical; immune to fire and lava','Senhor das Brasas','Lord of Embers'),
 ('olho_estelar','Olho Estelar','Star Eye',{'magia':18,'mana':60,'danoChefe':12},['devorador'],25,'+18%% de dano mágico; +60 de mana; +12%% de dano em chefes','+18%% magic damage; +60 mana; +12%% damage to bosses','Devorador Estelar','Star Devourer'),
 ('bigorna_eterna','Bigorna Eterna','Eternal Anvil',{'dano':18,'defesa':10,'vida':8,'critico':6},['forjador'],30,'+18%% de dano; +6%% de crítico; 10%% menos dano recebido; +4 corações','+18%% damage; +6%% critical; 10%% less damage taken; +4 hearts','Forjador Primordial','Primordial Smith')):
    item_novo('art_'+k,a,b);acresc('artefatos.txt','art_'+k);_b['artefatos'][k]={'chance':ch,'mobs':[f'{M}:{x}' for x in mb],'b':bo,'classe':''};nv('art.'+k,c,d);nv(f'art.{k}.onde',e,f)
json.dump(_b,open(R+'bonus.json','w'),separators=(',',':'))
# ---------- armas dos chefes ----------
AR21=dict(presa_hidra=(.3,8,'Presa da Hidra','Hydra Fang','Cada golpe morde três vezes e envenena','Each hit bites three times and poisons','Três cabeças de ácido avançam nos inimigos','Three acid heads lunge at the enemies'),punho_tita=(.36,14,'Punho do Titã','Titan Fist','Esmaga em volta e atordoa','Crushes around and stuns','Terremoto: quatro ondas saem do chão','Earthquake: four waves burst from the ground'),
 lamina_brasas=(.37,11,'Lâmina das Brasas','Ember Blade','Incendeia o alvo e quem estiver perto','Sets the target and nearby enemies on fire','Chuva de meteoros onde você mira','Meteor rain where you aim'),foice_estelar=(.37,16,'Foice Estelar','Star Scythe','Corta em volta e derruba uma estrela','Slashes around and drops a star','Buraco negro que puxa os inimigos e explode','Black hole that pulls enemies and explodes'),
 lamina_primordial=(.4,14,'Lâmina Primordial','Primordial Blade','Cada golpe queima, joga longe ou rouba vida, como a Trindade','Each hit burns, throws back or steals life, like the Trinity','Sete lâminas gigantes caem onde você mira','Seven giant blades fall where you aim'))
for n,(es,cabo,a,b,c,d,e,f) in AR21.items():
    if n in LISAS.ARMA:arma_lisa(n,n);item_novo(n,a,b,'handheld');nv(f'reliquia.{n}.golpe',c,d);nv(f'reliquia.{n}.poder',e,f);continue
    r_=subprocess.run(['rsvg-convert','-w','576','-h','576'],input=f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 72 72">{ARMA21[n]}</svg>'.encode(),capture_output=True);im=ARTE['artefato'](Image.open(io.BytesIO(r_.stdout)).convert('RGBA'),72)
    a_=np.asarray(im);ys,xs=np.nonzero(a_[...,3]);x0,x1,y0,y1=xs.min(),xs.max()+1,ys.min(),ys.max()+1;a_=a_[y0:y1,x0:x1];on=a_[...,3]>0;dt=ARTE['_nd'].distance_transform_edt(np.pad(on,1))[1:-1,1:-1]
    t=np.where(on,np.clip(np.round(1+dt*.8),1,6),0).astype(int)[::-1];Hh,Ww=t.shape;Q=malha_voxel(t,es,36.5-x0,cabo)
    Q=[[v+(8 if k%5==0 and k<20 else 2.2 if k%5==1 and k<20 else 8 if k%5==2 and k<20 else 0) for k,v in enumerate(z)] for z in Q]
    tx=Image.new('RGBA',(Ww*2,Hh));tx.paste(Image.fromarray(a_),(0,0));tx.paste(Image.fromarray(a_),(Ww,0));compacta(f'arma/{n}',Q);png(tx,f'textures/arma/{n}.png');png(girado(im,64,3,n),f'textures/item/{n}.png')
    item_novo(n,a,b,'handheld');nv(f'reliquia.{n}.golpe',c,d);nv(f'reliquia.{n}.poder',e,f)
# ---------- receitas ----------
rf=lambda i,pad,**k:receita(i,pad,{a:(IM(v[1:]) if v[0]=='*' else IV(v)) for a,v in k.items()})
rf('selo_hidra',['PEP','GNG','PEP'],P='*presa_runica',E='*esporo_luz',G='*gema_veneno',N='emerald_block');rf('selo_tita_areia',['PLP','GNG','PLP'],P='*palha_maldita',L='*po_lunar',G='*gema_terra',N='gold_block')
rf('selo_senhor_brasas',['EFE','BNB','EFE'],E='*escama_magma',F='*ferro_carrasco',B='*gel_brasa',N='netherite_ingot');rf('selo_devorador',['LML','PNP','LML'],L='*lasca_purpur',M='*membrana_estelar',P='*poeira_estelar',N='*essencia')
rf('selo_forjador',['HNT','NEN','CND'],H='*coracao_hidra',T='*nucleo_areia',C='*coroa_quebrada',D='*olho_devorador',N='netherite_ingot',E='*essencia');rf('lamina_primordial',['EBE','ECE','NGN'],E='*essencia',B='netherite_block',C='*coracao_forja',N='netherite_ingot',G='*graveto_divino')
rf('selo_mestre_dojo',['CVC','RNR','CVC'],C='leather',V='*gema_vento',R='*gema_raio',N='gold_block');rf('presa_hidra',[' G ','GCG',' N '],G='*presa_runica',C='*coracao_hidra',N='netherite_ingot');rf('punho_tita',['GCG','GNG',' S '],G='*pelo_yeti',C='*nucleo_areia',N='netherite_ingot',S='blaze_rod');rf('lamina_brasas',[' E ','ECE','FNF'],E='*escama_magma',C='*coroa_quebrada',F='*ferro_carrasco',N='netherite_ingot');rf('foice_estelar',['PPC','ML ','N  '],P='*poeira_estelar',C='*olho_devorador',M='*membrana_estelar',L='*lasca_purpur',N='netherite_ingot')
rf('art_runa_javali',['SPS','PGP','SPS'],S='string',P='*presa_runica',G='*gema_terra');rf('art_manto_yeti',['PPP','PGP','P P'],P='*pelo_yeti',G='*gema_gelo');rf('art_asa_lunar',['P P','PGP','P P'],P='*po_lunar',G='*gema_sombra')
rf('ensopado_fungo',['E','M','B'],E='*esporo_luz',M='brown_mushroom',B='bowl');rf('frasco_estrelas',['P','V'],P='*poeira_estelar',V='glass_bottle')
for t,s in(('smelting',200),('smoking',100),('campfire_cooking',600)):w(f'data/{M}/recipe/carne_javali_{t}.json',{'type':'minecraft:'+t,'category':'food','ingredient':IM('carne_javali'),'result':{'id':f'{M}:carne_javali_assada'},'experience':.35,'cookingtime':s})
# ---------- flechas ----------
for e,c in dict(terra='8c6b47',agua='38b4f5',vento='cdf2ea',veneno='74cf2c',gelo='8fdcff',fogo='ff8f1f',raio='ffe135',sangue='f2545b',luz='fff0a8',sombra='9a56e0',astral='b9c8ff',vazio='12b0a8',wither='5d6a75',dragao='a85ad0',caos='c04dff',supremo='f2c64a').items():
    b=[int(c[i:i+2],16) for i in(0,2,4)];k=lambda f:tuple(max(0,min(255,int(v*f))) for v in b)+(255,);cl=tuple(int(v+(255-v)*.6) for v in b)+(255,);im=Image.new('RGBA',(32,32));mad=[(110,78,46,255),(84,58,34,255)]
    for x in range(16):
        im.putpixel((x,2),mad[x%3==0]) if 1<=x<12 else None
        for y in range(5):
            if x<5 and abs(y-2)==1 and x+abs(y-2)>1:im.putpixel((x,y),k(1) if y<2 else k(.7))
            if x<4 and abs(y-2)==2 and x>0:im.putpixel((x,y),k(.85) if y<2 else k(.55))
            if x>=10 and abs(y-2)<=(15-x)/2:im.putpixel((x,y),cl if y<2 else k(1.05) if y==2 else k(.7))
    for x in range(5):
        for y in range(5):
            if (x==2 or y==2) and not(x==2 and y==2):im.putpixel((x,5+y),k(.9))
    im.putpixel((2,7),mad[0]);png(im,f'textures/entity/flecha/{e}.png')
pt[f'entity.{M}.flecha_elemental'],en[f'entity.{M}.flecha_elemental']='Flecha Elemental','Elemental Arrow'
# ---------- missões ----------
acresc('missoes.txt','5 hidra 1 essencia*2 coracao_vida*1','5 tita_areia 1 essencia*2 cristal_mana*1','5 senhor_brasas 1 essencia*3 coracao_vida*2','5 devorador 1 essencia*4 cristal_mana*2','5 forjador 1 essencia*8 coracao_vida*4','4 mestre_dojo 1 essencia*1 coracao_vida*1')
for k in CH21:
    a,b,c,d,e,f=CH21[k];n=(pt[f'entity.{M}.{k}'],en[f'entity.{M}.{k}']);nv('missao.'+k,n[0],n[1]);nv(f'missao.{k}.como',f'Faça o {a}, ache o {c} ({e.lower() if e[0]!="N" and e[0]!="T" else e}) e vença.',f'Craft the {b}, find the {d} ({f.lower() if f[0]!="N" and f[0]!="T" else f}) and win.')
# ---------- textos ----------
nvs(('cl.unica','A classe é para sempre. Depois de escolher, não dá para trocar.','Your class is forever. Once you choose, you cannot change it.'),('cl.confirma.diz','Essa escolha é para sempre: não dá para trocar de classe depois. Você recebe a arma dela.','This choice is forever: you cannot change class later. You receive its weapon.'),
 ('aviso.classe_fixa','Você já escolheu a sua classe, e ela é para sempre','You already chose your class, and it is forever'),('cl.sortear','Classe aleatória','Random class'),('cl.sortear.diz','O destino escolhe por você, e a escolha é para sempre. Quer mesmo sortear?','Fate chooses for you, and the choice is forever. Roll the dice?'),('cl.ver','Ver habilidades','See abilities'),
 ('hc.dica','Clique para ver','Click to see'),('dica.reliquia','Arma de chefe','Boss weapon'),('missao.artefato.como','Consiga um artefato. Eles são raros e caem de monstros. O livro-guia mostra de onde vem cada um.','Get an artifact. They are rare and drop from monsters. The guide book shows where each one comes from.'))
