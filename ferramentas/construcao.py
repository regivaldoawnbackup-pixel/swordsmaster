# Blocos de construção (4.2): 9 pedras e 2 madeiras em famílias completas, telhas, vitrais e enfeites em 3D; usado por porta.py depois de reino.py
CONS=[] # nome classe cor som dureza luz (lido por Construcao.java)
MB=lambda n:f'{M}:block/{n}'
def _reg(n,classe,cor,som,dura=2,luz=0,base='-'):CONS.append(f'{n} {classe} {cor} {som} {dura} {luz} {base}')
def _mix(a,b,k):return a*(1-k)+b*k
def tijolo(cor,junta,sem,jeito='tijolo',veio=None,forte=.08):
    """pedra lapidada: cada peça com luz em cima, sombra embaixo e a junta funda"""
    t=chapa(cor,sem,forte);J=_rgb(junta);r=np.random.default_rng(sem)
    if jeito=='tijolo':P=[(x,y,8,8 if False else 4) for y in range(0,16,4) for x in((0,8) if y//4%2 else (-4,4,12))];P=[(x,y,8,4) for x,y,_,_ in P]
    elif jeito=='grande':P=[(0,0,16,8),(-8,8,16,8),(8,8,16,8)]
    elif jeito=='placa':P=[(0,0,16,16)]
    elif jeito=='misto':P=[(0,0,10,6),(10,0,6,6),(0,6,5,5),(5,6,11,5),(0,11,8,5),(8,11,8,5)]
    elif jeito=='quadra':P=[(0,0,8,8),(8,0,8,8),(0,8,8,8),(8,8,8,8)]
    for i,(x,y,w_,h) in enumerate(P):
        k=1+.16*(r.random()-.5)
        for a in range(max(0,x),min(16,x+w_)):
            for b in range(max(0,y),min(16,y+h)):
                u,v=a-x,b-y;f=k
                if v==h-1 or u==w_-1:t[b,a]=J*(1+.1*(r.random()-.5));continue
                if v==0:f*=1.2
                elif u==0:f*=1.1
                elif v==h-2:f*=.84
                elif u==w_-2:f*=.92
                t[b,a]*=f
    if veio:
        c,n=veio;c=_rgb(c);rr=_rb.Random(sem)
        for _ in range(n):
            x,y=rr.randrange(16),rr.randrange(16)
            for _ in range(rr.randrange(5,10)):
                t[y%16,x%16]=_mix(t[y%16,x%16],c,.85);x+=rr.choice((-1,0,1,1));y+=rr.choice((0,1,1))
    return t
EMB=dict(espada=['......##......','.....####.....','.....#++#.....','.....#++#.....','.....#++#.....','.....#++#.....','.....#++#.....','.....#++#.....','..#..#++#..#..','..##########..','...########...','......##......','......##......','.....####.....'],
 sol=['......##......','.#....##....#.','..#........#..','....######....','...##++++##...','...#++++++#...','##.#++##++#.##','##.#++##++#.##','...#++++++#...','...##++++##...','....######....','..#........#..','.#....##....#.','......##......'],
 olho=['..............','....######....','..##......##..','.#...####...#.','#...######...#','#..###++###..#','#..##+##+##..#','#..##+##+##..#','#..###++###..#','#...######...#','.#...####...#.','..##......##..','....######....','..............'],
 chama=['......#.......','.....##.......','.....###...#..','....####..##..','.#..#####.##..','.##.########..','.############.','.####+++#####.','.###+++++####.','.###++++++###.','..##++++++##..','..###++++###..','...########...','.....####.....'],
 neve=['......##......','...#..##..#...','..###.##.###..','...########...','.#..######..#.','.###.####.###.','####++##++####','####++##++####','.###.####.###.','.#..######..#.','...########...','..###.##.###..','...#..##..#...','......##......'],
 cobra=['....#####.....','...##+++##....','...#+#+#+#....','...##+++##....','....#####.....','.....###......','..#######.....','.###...###....','.##.....##....','.###....##..#.','..########.##.','....#####.###.','.........###..','..............'],
 lua=['....#####.....','..####........','.####.......#.','.###.......#+#','####........#.','###....#......','###...#+#.....','###....#......','####..........','.###..........','.####.........','..####....#...','....######....','..............'],
 coroa=['..............','.#....##....#.','###...##...###','.#...####...#.','.##..####..##.','.###.####.###.','.############.','.###+####+###.','.##+++##+++##.','.###+####+###.','.############.','..............','.############.','..............'],
 flor=['.....####.....','....######....','....##++##....','.#####++#####.','#######+######','###+##++##+###','##+++####+++##','.##++#++#++##.','..####++####..','...########...','..####..####..','..###....###..','...#......#...','..............'])
def entalhe(base,emb,claro,forte_):
    """moldura funda com o emblema em relevo"""
    t=base.copy()
    for i,j in np.ndindex(16,16):
        d=min(i,j,15-i,15-j)
        if d==0:t[i,j]*=1.12 if i==0 or j==0 else .8
        elif d==1:t[i,j]*=.62
        else:t[i,j]*=.86
    e=EMB[emb]
    for i in range(14):
        for j in range(14):
            q=e[i][j]
            if q=='.':continue
            if 1<=i+1<=14 and 1<=j+1<=14:
                t[i+1,j+1]=_rgb(claro if q=='#' else forte_)*(1.12 if i<5 else .92 if i>9 else 1)
                if q=='#' and i+2<16 and (i==13 or e[i+1][j]=='.'):t[i+2,j+1]*=.6
    return t
def fuste(cor,sem):
    """coluna canelada"""
    t=chapa(cor,sem,.06);k=np.array([.7,1.12,1.0,.82]*4)
    return t*k[None,:,None]
def _q(n,a,b,**k):bloco(n,a,b,**k)
def _escada(n,a,b,t,lado=None,fim=None):
    x={'bottom':fim or t,'top':fim or t,'side':lado or t}
    for s,p in(('','stairs'),('_dentro','inner_stairs'),('_fora','outer_stairs')):w(f'assets/{M}/models/block/{n}{s}.json',{'parent':'minecraft:block/'+p,'textures':x})
    V={}
    for f,ry in dict(east=0,south=90,west=180,north=270).items():
        for h in('bottom','top'):
            for s in('straight','inner_left','inner_right','outer_left','outer_right'):
                m=n+('' if s=='straight' else '_dentro' if 'inner' in s else '_fora');g=ry-(90 if s.endswith('left') and h=='bottom' else 0)+(90 if s.endswith('right') and h=='top' else 0)
                o={'model':MB(m)}
                if h=='top':o['x']=180
                if g%360:o['y']=g%360
                if len(o)>1:o['uvlock']=True
                V[f'facing={f},half={h},shape={s}']=o
    _q(n,a,b,modelo=False,estado={'variants':V})
def _laje(n,a,b,t,cheio,lado=None):
    x={'bottom':t,'top':t,'side':lado or t}
    w(f'assets/{M}/models/block/{n}.json',{'parent':'minecraft:block/slab','textures':x});w(f'assets/{M}/models/block/{n}_cima.json',{'parent':'minecraft:block/slab_top','textures':x})
    _q(n,a,b,modelo=False,estado={'variants':{'type=bottom':{'model':MB(n)},'type=top':{'model':MB(n+'_cima')},'type=double':{'model':MB(cheio)}}},cai={'type':'minecraft:block','pools':[{'rolls':1,'entries':[{**_so(n),'functions':[{'function':'minecraft:set_count','count':2,'conditions':[{'condition':'minecraft:block_state_property','block':f'{M}:{n}','properties':{'type':'double'}}]}]}]}]})
def _muro(n,a,b,t):
    for s,p in(('_poste','template_wall_post'),('_lado','template_wall_side'),('_alto','template_wall_side_tall'),('_item','wall_inventory')):w(f'assets/{M}/models/block/{n}{s}.json',{'parent':'minecraft:block/'+p,'textures':{'wall':t}})
    P=[{'when':{'up':'true'},'apply':{'model':MB(n+'_poste')}}]
    for f,y in dict(north=0,east=90,south=180,west=270).items():
        for v,s in(('low','_lado'),('tall','_alto')):P.append({'when':{f:v},'apply':{'model':MB(n+s),'uvlock':True,**({'y':y} if y else {})}})
    _q(n,a,b,modelo=False,estado={'multipart':P},item={'parent':MB(n+'_item')})
_FC=dict(north=0,east=90,south=180,west=270)
def _cx(f,t,tex='#0',uv=None):
    """caixa de modelo com o recorte certo da textura em cada face"""
    x,y,z=f;X,Y,Z=t;F={'north':[16-X,16-Y,16-x,16-y],'south':[x,16-Y,X,16-y],'west':[z,16-Y,Z,16-y],'east':[16-Z,16-Y,16-z,16-y],'up':[x,z,X,Z],'down':[x,16-Z,X,16-z]}
    return {'from':f,'to':t,'faces':{k:{'uv':uv or [max(0,min(16,q)) for q in v],'texture':tex} for k,v in F.items()}}
_DSP={'gui':{'rotation':[30,225,0],'scale':[.625]*3},'ground':{'translation':[0,3,0],'scale':[.25]*3},'fixed':{'scale':[.5]*3},'thirdperson_righthand':{'rotation':[75,45,0],'translation':[0,2.5,0],'scale':[.375]*3},'firstperson_righthand':{'rotation':[0,45,0],'scale':[.4]*3},'firstperson_lefthand':{'rotation':[0,225,0],'scale':[.4]*3}}
def _mod(n,el,tx,p,amb=True):w(f'assets/{M}/models/block/{n}.json',{'ambientocclusion':amb,'textures':{**tx,'particle':p},'elements':el,'display':_DSP})
def _pilar(n,a,b,fu,pe):
    """coluna que se monta sozinha: base embaixo, capitel em cima"""
    tx={'0':fu,'1':pe};S=_cx([3,0,3],[13,16,13]);B=[_cx([0,0,0],[16,4,16],'#1'),_cx([1.5,4,1.5],[14.5,6,14.5],'#1')];C=[_cx([0,12,0],[16,16,16],'#1'),_cx([1.5,10,1.5],[14.5,12,14.5],'#1')]
    _mod(n+'_meio',[S],tx,fu);_mod(n+'_base',[_cx([3,6,3],[13,16,13])]+B,tx,fu);_mod(n+'_topo',[_cx([3,0,3],[13,10,13])]+C,tx,fu);_mod(n,[_cx([3,6,3],[13,10,13])]+B+C,tx,fu)
    _q(n,a,b,modelo=False,estado={'variants':{f'parte={k}':{'model':MB(n+s)} for k,s in(('so',''),('base','_base'),('meio','_meio'),('topo','_topo'))}})
def _fam_receitas(base,n,ref=None):
    I={'T':IM(base)}
    receita('escada_'+n,['T  ','TT ','TTT'],I,4);receita('laje_'+n,['TTT'],I,6)
def _serra(base,l):
    for q,c in l:w(f'data/{M}/recipe/{q}_serra.json',{'type':'minecraft:stonecutting','ingredient':IM(base),'result':{'id':f'{M}:{q}','count':c}})
# ---------- pedras ----------
PEDRAS={ # id: nome pt, nome en, cor, junta, jeito, veio, emblema, claro, forte, cor do mapa, ingrediente
 'aco':('Aço Rúnico','Runic Steel','7484a0','2e3648','misto',('58d8f0',1),'espada','c8d8ec','58d8f0','LIGHT_BLUE_GRAY','minecraft:iron_ingot'),
 'marmore':('Mármore Dourado','Gilded Marble','e6e2da','b0a690','grande',('d8a83c',2),'coroa','f0c050','fff0b0','OFF_WHITE','minecraft:quartz'),
 'umbra':('Pedra Umbral','Umbral Stone','3a3052','171024','tijolo',('8a4ae0',1),'olho','8a6cc8','e060ff','PURPLE','minecraft:amethyst_shard'),
 'farao':('Arenito do Faraó','Pharaoh Sandstone','dcbc78','9a7638','grande',None,'sol','f4d060','2f7fd0','PALE_YELLOW','minecraft:lapis_lazuli'),
 'fornalha':('Pedra da Fornalha','Furnace Stone','4a3a3c','1a1012','tijolo',('ff7a1c',2),'chama','ff8a2c','ffe27a','TERRACOTTA_BLACK','minecraft:magma_cream'),
 'glacial':('Pedra Glacial','Glacial Stone','a4c8e8','5a86b8','misto',('ffffff',2),'neve','f0faff','5a9ae0','LIGHT_BLUE','minecraft:packed_ice'),
 'jade':('Jade','Jade','4c9a74','1e4a38','misto',('a8f0c0',1),'cobra','b8f0c8','ffd860','EMERALD_GREEN','minecraft:emerald'),
 'ferrugem':('Ferro Esquecido','Forgotten Iron','8e5434','2c1610','misto',('3e8a78',2),'espada','d89a60','7fe0c8','TERRACOTTA_ORANGE','minecraft:copper_ingot'),
 'carmim':('Pedra Carmim','Crimson Stone','8c3440','3a1018','grande',('2a0a10',2),'flor','f0a0a8','ffd0d8','DARK_RED','minecraft:red_dye')}
_dem=lambda n:n # frases: "Escada de X"
for i,(k,(a,b,cor,jun,jeito,veio,emb,cl,fo,mapa,ing)) in enumerate(PEDRAS.items()):
    t=tijolo(cor,jun,300+i,jeito,veio)
    if k=='farao':t[6:8]=_rgb('2f6fb8')*(1+.1*np.random.default_rng(3).random((2,16,1)));t[5]=t[8]=_rgb('e8b83c')
    _bl('tijolos_'+k,t);_bl('entalhado_'+k,entalhe(tijolo(cor,jun,330+i,'placa',None),emb,cl,fo));_bl('fuste_'+k,fuste(cor,360+i));_bl('placa_'+k,tijolo(cor,jun,390+i,'placa',veio))
    _q('tijolos_'+k,'Tijolos de '+a,b+' Bricks');_q('entalhado_'+k,a+' Entalhado' if k in('aco','marmore','farao','jade','ferrugem') else a+' Entalhada','Chiseled '+b)
    _q('placa_'+k,'Placa de '+a,'Polished '+b)
    T=MB('tijolos_'+k);_escada('escada_'+k,'Escada de '+a,b+' Stairs',T);_laje('laje_'+k,'Laje de '+a,b+' Slab',T,'tijolos_'+k);_muro('muro_'+k,'Muro de '+a,b+' Wall',T);_pilar('pilar_'+k,'Pilar de '+a,b+' Pillar',MB('fuste_'+k),MB('placa_'+k))
    luz=6 if k in('fornalha','umbra','aco') else 0
    for q,c,l in(('tijolos_','cubo',0),('entalhado_','cubo',luz),('placa_','cubo',0),('escada_','escada',0),('laje_','laje',0),('muro_','muro',0),('pilar_','pilar',0)):_reg(q+k,c,mapa,'pedra',2,l,'tijolos_'+k)
    receita('tijolos_'+k,['SSS','SIS','SSS'],{'S':IV('stone_bricks'),'I':IV(ing.split(':')[1])},8)
FAM_P=list(PEDRAS)+['partido']
T=MB('tijolos_partidos');a,b='Tijolos Partidos','Sundered Brick';_bl('fuste_partido',fuste('8a8ca4',380));_bl('placa_partido',tijolo('7c7e94','3c3d50',381,'placa'))
_escada('escada_partido','Escada de '+a,b+' Stairs',T);_laje('laje_partido','Laje de '+a,b+' Slab',T,'tijolos_partidos');_muro('muro_partido','Muro de '+a,b+' Wall',T);_q('placa_partido','Placa de Rocha Partida','Polished Sundered Rock');_pilar('pilar_partido','Pilar de Rocha Partida','Sundered Rock Pillar',MB('fuste_partido'),MB('placa_partido'))
for q,c in(('placa_','cubo'),('escada_','escada'),('laje_','laje'),('muro_','muro'),('pilar_','pilar')):_reg(q+'partido',c,'LIGHT_BLUE_GRAY','pedra',2.4,0,'tijolos_partidos')
for k in FAM_P:
    B_='tijolos_partidos' if k=='partido' else 'tijolos_'+k;I={'T':IM(B_)};_fam_receitas(B_,k);receita('muro_'+k,['TTT','TTT'],I,6);receita('placa_'+k,['TT','TT'],I,4);receita('pilar_'+k,['T','T','T'],I,3)
    if k!='partido':receita('entalhado_'+k,['L','L'],{'L':IM('laje_'+k)},1)
    _serra(B_,[('escada_'+k,1),('laje_'+k,2),('muro_'+k,1),('placa_'+k,1),('pilar_'+k,1)]+([('entalhado_'+k,1)] if k!='partido' else []))
# ---------- madeiras ----------
def _cerca(n,a,b,t):
    for s,p in(('_poste','fence_post'),('_lado','fence_side'),('_item','fence_inventory')):w(f'assets/{M}/models/block/{n}{s}.json',{'parent':'minecraft:block/'+p,'textures':{'texture':t}})
    _q(n,a,b,modelo=False,estado={'multipart':[{'apply':{'model':MB(n+'_poste')}}]+[{'when':{f:'true'},'apply':{'model':MB(n+'_lado'),'uvlock':True,**({'y':y} if y else {})}} for f,y in _FC.items()]},item={'parent':MB(n+'_item')})
def _portao(n,a,b,t):
    for s,p in(('','template_fence_gate'),('_aberto','template_fence_gate_open'),('_muro','template_fence_gate_wall'),('_muro_aberto','template_fence_gate_wall_open')):w(f'assets/{M}/models/block/{n}{s}.json',{'parent':'minecraft:block/'+p,'textures':{'texture':t}})
    V={}
    for f,y in dict(south=0,west=90,north=180,east=270).items():
        for iw in(0,1):
            for o in(0,1):V[f'facing={f},in_wall={"true" if iw else "false"},open={"true" if o else "false"}']={'model':MB(n+('_muro' if iw else '')+('_aberto' if o else '')),'uvlock':True,**({'y':y} if y else {})}
    _q(n,a,b,modelo=False,estado={'variants':V})
def _porta(n,a,b):
    x={'bottom':MB(n+'_baixo'),'top':MB(n+'_cima')};V={}
    for h in('bottom','top'):
        for l in('left','right'):
            for o in('','_open'):w(f'assets/{M}/models/block/{n}_{h}_{l}{o}.json',{'parent':f'minecraft:block/door_{h}_{l}{o}','textures':x})
    for f,y in dict(east=0,south=90,west=180,north=270).items():
        for h in('lower','upper'):
            for l in('left','right'):
                for o in(0,1):
                    g=y+(0 if not o else 90 if l=='left' else 270);V[f'facing={f},half={h},hinge={l},open={"true" if o else "false"}']={'model':MB(f'{n}_{"bottom" if h=="lower" else "top"}_{l}{"_open" if o else ""}'),**({'y':g%360} if g%360 else {})}
    _q(n,a,b,modelo=False,estado={'variants':V},item={'parent':'minecraft:item/generated','textures':{'layer0':f'{M}:item/{n}'}},cai={'type':'minecraft:block','pools':[{'rolls':1,'entries':[{**_so(n),'conditions':[{'condition':'minecraft:block_state_property','block':f'{M}:{n}','properties':{'half':'lower'}}]}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
def _alcapao(n,a,b,t):
    for s in('bottom','top','open'):w(f'assets/{M}/models/block/{n}_{s}.json',{'parent':'minecraft:block/template_orientable_trapdoor_'+s,'textures':{'texture':t}})
    V={}
    for f,y in dict(north=0,east=90,south=180,west=270).items():
        for h in('bottom','top'):
            for o in(0,1):
                m={'model':MB(f'{n}_{"open" if o else h}')};g=y
                if o and h=='top':m['x']=180;g=y+180
                if g%360:m['y']=g%360
                V[f'facing={f},half={h},open={"true" if o else "false"}']=m
    _q(n,a,b,modelo=False,estado={'variants':V},item={'parent':MB(n+'_bottom')})
MAD={'prata':('Madeira de Prata','Silver','c8d4dc','ece8e0','OFF_WHITE','58b8e0'),'rubro':('Madeira Rubra','Crimsonwood','b8604a','4a2420','TERRACOTTA_RED','ffb43a')}
def tinta_porta(n,claro,escuro,vidro,sem):
    """porta de duas folhas de almofada com uma lâmina de vidro"""
    c,e,v=_rgb(claro),_rgb(escuro),_rgb(vidro);A=np.zeros((32,16,4));k=np.random.default_rng(sem)
    A[...,:3]=c*(1+.12*(k.random((32,16,1))-.5))*np.where(np.arange(16)%5==4,.8,1)[None,:,None];A[...,3]=255
    A[:,[0,15],:3]=e;A[[0,31],:,:3]=e;A[:,[1,14],:3]*=1.12
    for y0,y1 in((18,29),):
        A[y0:y1,3:13,:3]*=.72;A[y0+1:y1-1,4:12,:3]=c*1.08;A[y0+1,4:12,:3]=c*1.25
    for y in range(3,15): # janela em forma de espada
        m=1 if y<5 else 2 if y<11 else 4 if y<13 else 1
        for x in range(8-m,8+m):A[y,x,:3]=v*(1.25 if x<8 else .9);A[y,x,3]=255
        for x in(7-m,8+m):A[y,x,:3]=e
    A[15,4:12,:3]=e;A[16,12:14,:3]=_rgb('e8bc3c');A[17,12:14,:3]=_rgb('8a5418')
    for y in(4,24):A[y,0:4,:3]=_rgb('5e6a84');A[y+1,0:4,:3]=_rgb('3a4256')
    A=np.clip(A,0,255)
    _bl(n+'_cima',A[:16]);_bl(n+'_baixo',A[16:]);im=Image.new('RGBA',(16,16));im.paste(Image.fromarray(A.astype(np.uint8)).resize((8,16),Image.NEAREST),(4,0));png(im,f'textures/item/{n}.png')
for i,(k,(a,b,claro,casca,mapa,vid)) in enumerate(MAD.items()):
    T=MB('tabuas_'+k);I={'T':IM('tabuas_'+k),'P':IV('stick')}
    s=chapa(claro,420+i,.07)*(1+.12*np.sin(np.arange(16)*1.7+i))[None,:,None];_bl(f'tronco_descascado_{k}',s);q=MB(f'tronco_descascado_{k}')
    _q(f'tronco_descascado_{k}','Tronco Descascado '+a.replace('Madeira ',''),'Stripped '+b+' Log',modelo={'parent':'minecraft:block/cube_column','textures':{'end':MB(f'tronco_{k}_topo'),'side':q}},estado=_eixo(f'tronco_descascado_{k}'));_reg(f'tronco_descascado_{k}','eixo',mapa,'madeira',2,0,f'tronco_{k}')
    _escada('escada_'+k,'Escada de '+a,b+' Stairs',T);_laje('laje_'+k,'Laje de '+a,b+' Slab',T,'tabuas_'+k);_cerca('cerca_'+k,'Cerca de '+a,b+' Fence',T);_portao('portao_'+k,'Portão de '+a,b+' Fence Gate',T)
    tinta_porta('porta_'+k,claro if k=='prata' else 'a04a38',casca if k!='prata' else '6a7a90',vid,440+i);_porta('porta_'+k,'Porta de '+a,b+' Door')
    t=np.dstack([chapa(claro if k=='prata' else 'a04a38',450+i,.1),np.full((16,16),255.)]);E_=_rgb('6a7a90' if k=='prata' else '4a2420')
    t[[0,15],:,:3]=E_;t[:,[0,15],:3]=E_;t[[7,8],:,:3]=E_;t[:,[7,8],:3]=E_
    for y0 in(2,10):
        for x0 in(2,10):t[y0:y0+4,x0:x0+4,3]=0
    _bl('alcapao_'+k,t);_alcapao('alcapao_'+k,'Alçapão de '+a,b+' Trapdoor',MB('alcapao_'+k))
    for q,c in(('escada_','escada'),('laje_','laje'),('cerca_','cerca'),('portao_','portao'),('porta_','porta'),('alcapao_','alcapao')):_reg(q+k,c,mapa,'madeira',2 if q not in('porta_','alcapao_') else 3,0,'tabuas_'+k)
    _fam_receitas('tabuas_'+k,k);receita('cerca_'+k,['TPT','TPT'],I,3);receita('portao_'+k,['PTP','PTP'],I,1);I={'T':I['T']};receita('porta_'+k,['TT','TT','TT'],I,3);receita('alcapao_'+k,['TTT','TTT'],I,2)
# ---------- telhas ----------
TELHAS=dict(azul=('Azul','Blue','3f6cb0','COLOR_BLUE','blue_dye'),rubra=('Rubra','Red','b0402f','COLOR_RED','red_dye'),verde=('Verde','Green','3f8a5c','COLOR_GREEN','green_dye'),roxa=('Roxa','Purple','6e46a8','COLOR_PURPLE','purple_dye'),escura=('Escura','Dark','474a5c','COLOR_BLACK','black_dye'),dourada=('Dourada','Golden','d09a34','GOLD','yellow_dye'))
for i,(k,(a,b,cor,mapa,dye)) in enumerate(TELHAS.items()):
    t=chapa(cor,500+i,.1)
    for y in range(16):
        for x in range(16):
            u=(x+(4 if y//4%2 else 0))%8;v=y%4;beira=[2,1,0,0,0,0,1,2][u]
            f=1.18-.1*v-(.12 if u>4 else 0)
            if v==3 and beira==0:f=.52
            if v==2 and beira==1 or v==1 and beira==2:f=.56
            if v==0 and u in(2,3):f=1.38
            t[y,x]*=f
    n='telhas_'+k;_bl(n,t);_q(n,'Telhas '+a+('s' if a[-1]!='l' else '') if a!='Azul' else 'Telhas Azuis',b+' Roof Tiles');T=MB(n);s='telha_'+k
    _escada('escada_'+s,'Escada de Telha '+a,b+' Roof Tile Stairs',T);_laje('laje_'+s,'Laje de Telha '+a,b+' Roof Tile Slab',T,n)
    _reg(n,'cubo',mapa,'telha',1.6,0,n);_reg('escada_'+s,'escada',mapa,'telha',1.6,0,n);_reg('laje_'+s,'laje',mapa,'telha',1.6,0,n)
    receita(n,['BBB','BDB','BBB'],{'B':IV('brick'),'D':IV(dye)},8);_fam_receitas(n,s);_serra(n,[('escada_'+s,1),('laje_'+s,2)])
# ---------- vitrais ----------
VIT=dict(azul=('Azul','Blue','3f8ae0','9ad4ff','COLOR_BLUE','blue_stained_glass'),rubro=('Rubro','Red','d03040','ff9a90','COLOR_RED','red_stained_glass'),ambar=('Âmbar','Amber','e8a020','fff0a0','COLOR_YELLOW','yellow_stained_glass'),roxo=('Roxo','Purple','8a3ae0','e0a8ff','COLOR_PURPLE','purple_stained_glass'))
for i,(k,(a,b,c1,c2,mapa,ing)) in enumerate(VIT.items()):
    t=np.zeros((16,16,4))
    for y in range(16):
        for x in range(16):
            u=(x-7.5);v=(y-7.5);d=abs(u)+abs(v);q=int(np.hypot(u,v)//3)+int((np.arctan2(v,u)+3.1416)//.7854)
            t[y,x]=(*(_rgb(c2) if q%3==0 else _rgb(c1)*(.8+.2*(q%2))),150)
            if abs(d-6.5)<.6 or abs(u)<.6 or abs(v)<.6 or min(x,y,15-x,15-y)==0:t[y,x]=(52,56,70,255)
            if d<2.6:t[y,x]=(*_rgb(c2),205)
    n='vitral_'+k;_bl(n,t);X={'pane':MB(n),'edge':MB('placa_aco')}
    for s,p in(('_poste','post'),('_lado','side'),('_lado2','side_alt'),('_sem','noside'),('_sem2','noside_alt')):w(f'assets/{M}/models/block/{n}{s}.json',{'parent':'minecraft:block/template_glass_pane_'+p,'render_type':'translucent','textures':X})
    A=[{'apply':{'model':MB(n+'_poste')}}]
    for f,(s,y) in dict(north=('_lado',0),east=('_lado',90),south=('_lado2',0),west=('_lado2',90)).items():A.append({'when':{f:'true'},'apply':{'model':MB(n+s),**({'y':y} if y else {})}})
    for f,(s,y) in dict(north=('_sem',0),east=('_sem2',0),south=('_sem2',90),west=('_sem',270)).items():A.append({'when':{f:'false'},'apply':{'model':MB(n+s),**({'y':y} if y else {})}})
    _q(n,'Vitral '+a,b+' Stained Window',modelo=False,estado={'multipart':A},item={'parent':'minecraft:item/generated','textures':{'layer0':MB(n)}});_reg(n,'vidraca',mapa,'vidro',.5,0,n)
    receita(n,['FGF','GGG','FGF'],{'F':IV('iron_nugget'),'G':IV(ing)},8)
# ---------- enfeites em 3D ----------
_bl('ferro_negro',tijolo('343844','14161e',600,'placa'));_bl('ouro_velho',tijolo('c8963a','6a4414',601,'placa'))
def fogo_(n,c):
    t=np.zeros((16,16,4));r=np.random.default_rng(602)
    for x in range(16):
        h=int(6+6*np.exp(-((x-7.5)/4.2)**2)+r.random()*4)
        for y in range(16-h,16):k=(y-(16-h))/h;t[y,x]=(*_rgb(c[min(2,int(k*3))]),255)
    _bl(n,t)
fogo_('chama_ouro',('e8501a','ff9a2c','ffe890'));fogo_('chama_alma',('1a7a9a','40d8e8','d8ffff'))
for n,a,b,ch in(('braseiro','Braseiro','Brazier','chama_ouro'),('braseiro_alma','Braseiro das Almas','Soul Brazier','chama_alma')):
    el=[_cx([5,0,5],[11,1,11]),_cx([6.5,1,6.5],[9.5,6,9.5]),_cx([5.5,3,5.5],[10.5,4,10.5],'#1'),_cx([4,6,4],[12,7,12]),_cx([2,7,2],[14,8,14]),_cx([1.5,8,1.5],[14.5,11,2.5]),_cx([1.5,8,13.5],[14.5,11,14.5]),_cx([1.5,8,2.5],[2.5,11,13.5]),_cx([13.5,8,2.5],[14.5,11,13.5]),_cx([1,10,1],[3,12,3],'#1'),_cx([13,10,1],[15,12,3],'#1'),_cx([1,10,13],[3,12,15],'#1'),_cx([13,10,13],[15,12,15],'#1'),_cx([2.5,8,2.5],[13.5,9.5,13.5],'#3')]
    for g in(45,-45):el.append({'from':[1.5,9,8],'to':[14.5,22,8],'shade':False,'rotation':{'origin':[8,8,8],'axis':'y','angle':g},'faces':{k:{'uv':[0,0,16,16],'texture':'#2'} for k in('north','south')}})
    _mod(n,el,{'0':MB('ferro_negro'),'1':MB('ouro_velho'),'2':MB(ch),'3':'minecraft:block/magma' if ch=='chama_ouro' else 'minecraft:block/soul_sand'},MB('ferro_negro'),False);_q(n,a,b,modelo=False);_reg(n,'braseiro','BLACK','ferro',2.5,15 if ch=='chama_ouro' else 11,'-')
    receita(n,['I I','ICI',' I '],{'I':IV('iron_ingot'),'C':IV('campfire' if ch=='chama_ouro' else 'soul_campfire')},2)
for n,a,b,c,ing in(('lampiao_cristal','Lampião de Cristal','Crystal Lantern','8fe8ff','amethyst_shard'),('lampiao_ouro','Lampião Dourado','Golden Lantern','ffd86a','glowstone_dust'),('lampiao_rubro','Lampião Rubro','Crimson Lantern','ff6a5a','redstone')):
    t=chapa(c,610,.12);d=np.abs(xx-7.5)+np.abs(yy-7.5);t[d<5]=_mix(t[d<5],np.array([255.,255,255]),.6);_bl(n+'_luz',t)
    def _l(y,pend):
        e=[_cx([5,y,5],[11,y+1,11]),_cx([5.5,y+1,5.5],[10.5,y+7,10.5],'#1'),_cx([4.5,y+7,4.5],[11.5,y+8,11.5]),_cx([6,y+8,6],[10,y+9.5,10]),_cx([4.6,y+1,4.6],[5.6,y+7,5.6]),_cx([10.4,y+1,4.6],[11.4,y+7,5.6]),_cx([4.6,y+1,10.4],[5.6,y+7,11.4]),_cx([10.4,y+1,10.4],[11.4,y+7,11.4])]
        return e+([_cx([7.4,y+9.5,7.4],[8.6,16,8.6])] if pend else [])
    X={'0':MB('ouro_velho'),'1':MB(n+'_luz')};_mod(n,_l(0,0),X,X['0'],False);_mod(n+'_pendurado',_l(2,1),X,X['0'],False)
    _q(n,a,b,modelo=False,estado={'variants':{'hanging=false':{'model':MB(n)},'hanging=true':{'model':MB(n+'_pendurado')}}});_reg(n,'lampiao','GOLD','lampiao',2,15,'-')
    receita(n,['NGN','GIG','NGN'],{'N':IV('gold_nugget'),'G':IV('glass_pane'),'I':IV(ing)},2)
for i,(k,a,b,c1,c2,dye) in enumerate((('azul','Azul','Blue','2c50a0','e8c050','blue_wool'),('rubro','Rubro','Red','a02430','f0c050','red_wool'),('roxo','Roxo','Purple','5a2c90','d8b0ff','purple_wool'),('verde','Verde','Green','2a7048','e8e090','green_wool'))):
    n='estandarte_'+k;A=np.zeros((32,16,4));A[:,2:14,:3]=_rgb(c1)*(1+.1*(np.random.default_rng(620+i).random((32,12,1))-.5));A[:,2:14,3]=255;A[:,[2,13],:3]=_rgb(c2);A[::1,3:13:3,:3]*=.9
    e=EMB['espada']
    for y in range(14):
        for x in range(14):
            if e[y][x]!='.' and 3<=x+1<=12:A[y+8,x+1,:3]=_rgb(c2)*(1 if e[y][x]=='#' else 1.15)
    for x in range(2,14):h=int(abs(x-7.5)*.9);A[31-max(0,h-1)+0:,x,3]=0 if h>1 else A[31-max(0,h-1)+0:,x,3];A[30-h if 30-h>24 else 24,x,:3]=_rgb(c2)
    A=np.clip(A,0,255);_bl(n+'_cima',A[:16]);_bl(n+'_baixo',A[16:]);B=A[16:].copy();B[-7:]=B[-14:-7];B[:,2:14,3]=255;_bl(n+'_meio',B)
    pan=lambda tx:{'from':[0,0,14.6],'to':[16,16,14.6],'faces':{'north':{'uv':[16,0,0,16],'texture':tx},'south':{'uv':[0,0,16,16],'texture':tx}}}
    vara=[_cx([1,14.4,13.6],[15,15.6,15.4],'#0'),_cx([.2,14,13.4],[1.4,16,15.8],'#0'),_cx([14.6,14,13.4],[15.8,16,15.8],'#0')]
    for s,tx,v in(('_topo','_cima',1),('_meio','_meio',0),('_base','_baixo',0),('','_baixo',1)):_mod(n+s,[pan('#1')]+(vara if v else []),{'0':MB('ouro_velho'),'1':MB(n+tx)},MB(n+'_cima'),False)
    _q(n,'Estandarte '+a,b+' Sword Banner',modelo=False,estado={'variants':{f'facing={f},parte={p}':{'model':MB(n+s),**({'y':y} if y else {})} for f,y in _FC.items() for p,s in(('so',''),('topo','_topo'),('meio','_meio'),('base','_base'))}})
    _reg(n,'estandarte','COLOR_BLUE','la',.4,0,'-');receita(n,['PPP','WNW','WWW'],{'P':IV('stick'),'W':IV(dye),'N':IV('gold_nugget')},3)
# estátua: espada cravada na pedra
_bl('lamina_estatua',tijolo('b8c4d8','5a6884',640,'placa'))
for n,a,b,pe in(('estatua_lamina','Estátua da Lâmina','Blade Statue','placa_aco'),('estatua_sombria','Estátua Sombria','Shadow Statue','placa_umbra')):
    el=[_cx([1,0,1],[15,3,15],'#1'),_cx([3,3,3],[13,6,13],'#1'),_cx([5,6,5],[11,8,11],'#1'),_cx([6,8,7.2],[10,22,8.8]),_cx([7,8,6.8],[9,21,9.2]),_cx([3,22,6.6],[13,24,9.4],'#2'),_cx([2,23,7],[4,26,9],'#2'),_cx([12,23,7],[14,26,9],'#2'),_cx([7.1,24,7.1],[8.9,29,8.9],'#3'),_cx([6.6,29,6.6],[9.4,31.5,9.4],'#2'),_cx([7,21.8,6.2],[9,24.2,9.8],'#4')]
    _mod(n,el,{'0':MB('lamina_estatua' if n=='estatua_lamina' else 'fuste_umbra'),'1':MB(pe),'2':MB('ouro_velho'),'3':MB('ferro_negro'),'4':MB('lampiao_cristal_luz' if n=='estatua_lamina' else 'lampiao_rubro_luz')},MB(pe),False)
    j=json.load(open(R+f'assets/{M}/models/block/{n}.json'));j['display']={**_DSP,'gui':{'rotation':[30,225,0],'translation':[0,-3.4,0],'scale':[.42]*3}};w(f'assets/{M}/models/block/{n}.json',j)
    _q(n,a,b,modelo=False,estado={'variants':{f'facing={f}':{'model':MB(n),**({'y':y} if y else {})} for f,y in _FC.items()}});_reg(n,'estatua','LIGHT_BLUE_GRAY','pedra',2.5,5,'-')
    receita(n,[' S ','PPP'],{'S':IV('iron_sword'),'P':IM(pe)},1)
for n,a,b,c,c2 in(('urna_farao','Urna do Faraó','Pharaoh Urn','d8b060','2f7fd0'),('urna_jade','Urna de Jade','Jade Urn','4c9a74','ffd860')):
    t=chapa(c,650,.08)*np.linspace(1.15,.8,16)[None,:,None];t[4:6]=_rgb(c2);t[11]=_rgb(c2);t[7:9,::3]=_rgb(c2);_bl(n,t);_mod(n,[_cx([5,0,5],[11,1,11]),_cx([3.5,1,3.5],[12.5,4,12.5]),_cx([3,4,3],[13,9,13]),_cx([4,9,4],[12,11,12]),_cx([5.5,11,5.5],[10.5,13,10.5]),_cx([4.6,13,4.6],[11.4,14,11.4])],{'0':MB(n)},MB(n),False);_q(n,a,b,modelo=False);_reg(n,'urna','PALE_YELLOW','vaso',.6,0,'-')
    receita(n,['B B','B B','BDB'],{'B':IV('brick'),'D':IV('lapis_lazuli' if 'farao' in n else 'emerald')},2)
# ---------- listas do jogo ----------
_N={}
for l in CONS:n,c,*_r=l.split();_N.setdefault((c,_r[1]),[]).append(n)
_nm=lambda *cs,som=None:[n for (c,s),v in _N.items() if c in cs and (som is None or s in som) for n in v]
tag('minecraft/tags/block/mineable/pickaxe',*_nm('cubo','escada','laje','muro','pilar','braseiro','lampiao','estatua','urna',som=('pedra','telha','ferro','lampiao','vaso')));tag('minecraft/tags/block/mineable/axe',*_nm('eixo','escada','laje','cerca','portao','porta','alcapao',som=('madeira',)))
for t in('block','item'):
    md=dict(som=('madeira',));f=lambda p,*l:tag(f'minecraft/tags/{t}/{p}',*l)
    f('stairs',*_nm('escada',som=('pedra','telha')));f('slabs',*_nm('laje',som=('pedra','telha')));f('walls',*_nm('muro'));f('wooden_stairs',*_nm('escada',**md));f('wooden_slabs',*_nm('laje',**md));f('wooden_fences',*_nm('cerca'));f('fence_gates',*_nm('portao'));f('wooden_doors',*_nm('porta'));f('wooden_trapdoors',*_nm('alcapao'));f('logs_that_burn',*_nm('eixo'))
for t in('stairs','slabs'):pass
open(R+'construcao.txt','w').write('\n'.join(CONS)+'\n')
nv('aba.construcao','SwordMasters: construção','SwordMasters: building')
print('blocos de construção:',len(CONS))
