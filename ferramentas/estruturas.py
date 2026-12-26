# Estruturas, baús, masmorra e pedestais; usado por porta3d.py
JV=dict(azalea_leaves_flowered='flowering_azalea_leaves',brick_block='bricks',end_bricks='end_stone_bricks',dirt_with_roots='rooted_dirt',magma='magma_block',melon_block='melon',nether_brick='nether_bricks',red_nether_brick='red_nether_bricks',snow='snow_block',web='cobweb')
import subprocess,sys
jb=lambda b:(lambda n:n+'[persistent=true]' if n.endswith('_leaves') else n)(JV.get(b,b))
hd=js('habitats_dados.js');HB={m.group(1):json.loads(m.group(2)) for m in re.finditer(r'\n  (\w+): (\{.*\}),?',hd)}
pl=js('plantas.js');PL={}
for m in re.finditer(r'(\w+): \{ blocos: (\[.*?\]), ped: (\[.*?\]), ops: (\[.*?\]) \}',pl,re.S):PL[m.group(1)]=dict(blocos=json.loads(m.group(2)),ped=json.loads(m.group(3)),ops=json.loads(re.sub(r',\s*\]',']',m.group(4))))
PL['mestre'].update(raio=17,altura=23,base='stone',tipo='mestre');PL['colosso'].update(raio=19,altura=24,base='netherrack',tipo='colosso');PL['soberano'].update(raio=18,altura=28,tipo='soberano')
CEN=json.loads(re.search(r'CENARIOS = (\{.*\})',js('masmorra_dados.js'),re.S).group(1))
TODOS={}
for k,h in {**HB,**PL}.items():
    TODOS[k]=dict(tipo=h['tipo'],raio=h['raio'],altura=h['altura'],base=jb(h['base']) if h.get('base') else '',y=h.get('y',[0,0]),monstros=h.get('monstros',0),bicho=h.get('bicho','').replace('elementais:',M+':') or (f'{M}:{k}' if k in HB else ''),livre=bool(h.get('livre')),baus=h.get('baus',[]),ped=h.get('ped'),blocos=[jb(b) for b in h['blocos']],ops=h['ops'])
for k,h in CEN.items():
    ops=[x for o in h['ops'] for x in o];TODOS['masmorra_'+k]=dict(tipo='masmorra',raio=18,altura=12,base='',y=[0,0],monstros=0,bicho='',livre=False,baus=[],ped=None,blocos=[jb(b) for b in h['blocos']],ops=ops);T2('masmorra.'+k,h['nome'])
    chao=set()
    for o in h['ops']:
        if o[2]==0 and h['blocos'][o[0]]!='air':chao|={(x,z) for x in range(o[1],o[4]+1) for z in range(o[3],o[6]+1)}
    if len(chao)<37*37:print('piso com buracos em',k,37*37-len(chao))
json.dump(TODOS,open(R+'plantas.json','w'),separators=(',',':'))
for k,h in HB.items():T2('lugar.'+k,h['nome']);T2(f'lugar.{k}.monstro',h['monstro']);T2(f'lugar.{k}.onde',h['onde'])
lc=js('estruturas.js')
for k in PL:cv('lugar.'+k,re.search(k+r': \{ dim: "[^"]+", nome: "([^"]+)"',lc).group(1))
# biomas de cada uma
B_=lambda s:[('#minecraft:is_'+x[1:]) if x[0]=='#' else 'minecraft:'+x for x in s.split()]
TERRA='#forest #taiga #jungle #savanna #badlands #hill #mountain plains sunflower_plains desert snowy_plains ice_spikes swamp mangrove_swamp'
BI=dict(escorpiao='#badlands #savanna',farao='desert',caranguejo='beach',lobo_gelo='snowy_plains ice_spikes snowy_taiga grove snowy_slopes frozen_peaks',corvo='plains sunflower_plains meadow dark_forest',planta='#jungle swamp mangrove_swamp',samurai='cherry_grove birch_forest old_growth_birch_forest plains flower_forest sunflower_plains',necromante='swamp #taiga dark_forest',gargula='#hill #mountain stony_shore',ent='#forest #taiga #jungle',medusa='plains desert #savanna meadow',torre_mago='#forest #taiga swamp grove',casa='plains #forest meadow #taiga #savanna',moinho='plains sunflower_plains meadow #savanna flower_forest',navio='beach desert #badlands',horta='plains #forest meadow #savanna',mestre=TERRA)
DIMB=dict(nether='#nether',colosso='#nether',fim='#end',soberano='#end',caverna='#overworld')
SETS={}
for k,h in TODOS.items():
    t=h['tipo']
    if t=='masmorra':continue
    w(f'data/{M}/tags/worldgen/biome/tem_{k}.json',{'values':B_(DIMB.get(t) or BI.get(k,TERRA))})
    w(f'data/{M}/worldgen/structure/{k}.json',{'type':f'{M}:planta','planta':k,'biomes':f'#{M}:tem_{k}','step':'underground_decoration' if t in('caverna','nether','colosso') else 'top_layer_modification','spawn_overrides':{},'terrain_adaptation':'none'})
    SETS.setdefault('superficie' if t in('sol','praia','livre') else t,[]).append({'structure':f'{M}:{k}','weight':2 if t in('sol','praia') else 1})
ESP=dict(superficie=(9,4),caverna=(9,4),nether=(8,3),fim=(11,4),mestre=(34,14),colosso=(20,8),soberano=(28,12))
for i,(n,l) in enumerate(sorted(SETS.items())):
    p={'type':'minecraft:random_spread','spacing':ESP[n][0],'separation':ESP[n][1],'salt':71830451+i*977}
    if n in('superficie','mestre'):p['exclusion_zone']={'other_set':'minecraft:villages' if n=='superficie' else f'{M}:superficie','chunk_count':5 if n=='superficie' else 2}
    w(f'data/{M}/worldgen/structure_set/{n}.json',{'structures':l,'placement':p})
for k in PL:w(f'data/{M}/tags/worldgen/structure/{k}.json',{'values':[f'{M}:{k}']})
# baús
hs=js('habitats.js');EXT=set(novos)|set(mats)|set(usaveis)
def lista(s):return [(a.replace('\\',''),int(b),int(c),float(d)) for a,b,c,d in re.findall(r'\["([^"]+)", (\d+), (\d+), ([\d.]+)\]',s)]
CO=lista(hs[hs.index('const COMUM'):hs.index('const TEMA')]);TM=hs[hs.index('const TEMA'):hs.index('const criar')];falta=set()
def pote(it,a,b,ch):
    i=it[1:] if it[0]=='*' else it
    if it[0]=='*' and i not in EXT:falta.add(i);return None
    e={'type':'minecraft:item','name':(M if it[0]=='*' else 'minecraft')+':'+i}
    if b>1:e['functions']=[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b}}]
    return {'rolls':1,'entries':[e],'conditions':[{'condition':'minecraft:random_chance','chance':ch}]}
for k,h in HB.items():
    ps=[pote(*x) for x in lista(re.search(r'\n  '+k+r': \[(.*)\],?\n',TM).group(1))+CO]
    ar_=[a for a,v in ART.items() if TODOS[k]['bicho'] in [m.replace('elementais:',M+':') for m in v['mobs']]]
    if ar_:ps.append(pote('*art_'+ar_[0],1,1,round((.35/3 if h.get('livre') else .35)/len(h['baus']),4)))
    w(f'data/{M}/loot_table/bau/{k}.json',{'type':'minecraft:chest','pools':[p for p in ps if p]})
if falta:print('fora dos baús:',falta)
# masmorra: dimensão própria, vazia e sempre escura
w(f'data/{M}/dimension_type/masmorra.json',{'ultrawarm':False,'natural':False,'coordinate_scale':1,'has_skylight':False,'has_ceiling':False,'ambient_light':.25,'fixed_time':18000,'piglin_safe':True,'bed_works':False,'respawn_anchor_works':False,'has_raids':False,'logical_height':128,'min_y':0,'height':128,'infiniburn':'#minecraft:infiniburn_end','effects':'minecraft:the_end','monster_spawn_light_level':0,'monster_spawn_block_light_limit':0})
w(f'data/{M}/dimension/masmorra.json',{'type':f'{M}:masmorra','generator':{'type':'minecraft:flat','settings':{'biome':'minecraft:the_void','lakes':False,'features':False,'layers':[],'structure_overrides':[]}}})
simples('chave_masmorra');novos.add('chave_masmorra')
# pedestais
for p in glob.glob(RP+'models/blocks/pedestal_*.json'):
    for g in json.load(open(p))['minecraft:geometry']:GE[g['description']['identifier'].split('.')[-1]]=g
for k in PL:
    g=GE['pedestal_'+k];tw,th=g['description']['texture_width'],g['description']['texture_height'];E_=[]
    for b in g['bones']:
        for c in b.get('cubes',[]):
            x,y,z=c['origin'];a,h_,d=c['size'];F={}
            for f,v in c['uv'].items():
                (u,vv),(su,sv)=v['uv'],v['uv_size'];F[f]={'uv':[u*16/tw,vv*16/th,(u+su)*16/tw,(vv+sv)*16/th],'texture':'#0'}
            e={'from':[x+8,y,z+8],'to':[x+8+a,y+h_,z+8+d],'faces':F}
            r=c.get('rotation')
            if r and any(r):
                i=[j for j in range(3) if r[j]][0];pv=c.get('pivot',[0,0,0]);e['rotation']={'origin':[pv[0]+8,pv[1],pv[2]+8],'axis':'xyz'[i],'angle':max(-45,min(45,round(r[i]/22.5)*22.5))}
            E_.append(e)
    cp(RP+f'textures/blocks/pedestal_{k}.png',f'block/pedestal_{k}.png')
    w(f'assets/{M}/models/block/pedestal_{k}.json',{'ambientocclusion':False,'textures':{'0':f'{M}:block/pedestal_{k}','particle':f'{M}:block/pedestal_{k}'},'elements':E_,'display':{'gui':{'rotation':[25,45,0],'scale':[.6,.6,.6]},'ground':{'scale':[.3,.3,.3]},'fixed':{'scale':[.5,.5,.5]},'thirdperson_righthand':{'rotation':[70,45,0],'translation':[0,2,0],'scale':[.35,.35,.35]},'firstperson_righthand':{'rotation':[0,45,0],'scale':[.4,.4,.4]}}})
    w(f'assets/{M}/blockstates/pedestal_{k}.json',{'variants':{'':{'model':f'{M}:block/pedestal_{k}'}}});w(f'assets/{M}/models/item/pedestal_{k}.json',{'parent':f'{M}:block/pedestal_{k}'})
    for D,Lg in((pt,LP),(en,LE)):D[f'block.{M}.pedestal_{k}']=Lg.get(f'tile.elementais:pedestal_{k}.name','Pedestal')
print(len(TODOS),'plantas')
subprocess.run([sys.executable,LOC+'simbolos.py'],check=True)
