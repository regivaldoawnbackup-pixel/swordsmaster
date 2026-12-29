# 6.2: a Fortaleza em cinco etapas; cada planta põe só o que muda. Executado por casas.py antes de gravar plantas.json. O portão fica no norte (z=-20).
for _i in range(1,6):PV[f'fortaleza_{_i}']=dict(PV['masmorra_calabouco'],bicho='')
_CN|={'bancada_fusao','bancada_criacao','bancada_infusao','bancada_desmonte','espelho_aparencias','mesa_arcana','lapidadora'}
FT,FA='telha_azul','aco'
def _rua(o,x0,z0,x1,z1):
    for x in range(min(x0,x1),max(x0,x1)+1):
        for z in range(min(z0,z1),max(z0,z1)+1):o.B(o.r_.choice(('stone_bricks','stone_bricks','placa_aco','cracked_stone_bricks','polished_andesite')),x,0,z)
def _salao(o,x0,x1,z0,z1,alto,F,viga,reb,telha,vit,porta,base=None,teto=True):
    """prédio de pedra e viga: porta=(x,z,lado) numa das paredes compridas"""
    base=base or 'placa_'+F;xm,zm=(x0+x1)//2,(z0+z1)//2
    o.B('air',x0-1,1,z0-1,x1+1,alto+(x1-x0)//2+5,z1+1);o.B(base,x0-1,0,z0-1,x1+1,0,z1+1);o.B(viga+'_planks',x0+1,0,z0+1,x1-1,0,z1-1)
    o.B('tijolos_'+F,x0,1,z0,x1,1,z1);o.B(reb,x0,2,z0,x1,alto,z1);o.B('air',x0+1,1,z0+1,x1-1,alto,z1-1)
    log=viga+'_log'
    for x in(x0,x1):
        for z in(z0,z1):o.P(F,x,1,z,alto)
        for z in range(z0+3,z1-1,3 if (z1-z0)%3==0 else 4):o.B('stripped_'+log,x,2,z,x,alto,z)
        o.B(f'stripped_{log}[axis=z]',x,alto,z0+1,x,alto,z1-1)
    for z in(z0,z1):o.B(f'stripped_{log}[axis=x]',x0+1,alto,z,x1-1,alto,z)
    for z in range(z0+2,z1-1,3 if (z1-z0)%3==0 else 4):
        for x,f in((x0,'west'),(x1,'east')):
            if abs(z-porta[1])<2 and x==porta[0]:continue
            o.B(vit,x,3,z,x,3,z);o.E(F,OP[f],x+(-1 if f=='west' else 1),2,z,alto=True)
    if teto:
        o.telhado(telha,x0,x1,z0,z1,alto+1,'z',1,reb)
        for z in(z0,z1):o.B(vit,xm,alto+2,z);o.B(vit,xm,alto+3,z)
        for z in range(z0+2,z1,4):o.B(f'stripped_{log}[axis=x]',x0+1,alto,z,x1-1,alto,z);o.pendura('lampiao_ouro',xm,alto-1,z,0)
    px,pz,pf=porta;dx=1 if px==x1 else -1
    o.B('air',px,1,pz-1,px,3,pz+1);o.B('stripped_'+log,px,1,pz-1,px,3,pz-1);o.B('stripped_'+log,px,1,pz+1,px,3,pz+1);o.B(f'stripped_{log}[axis=z]',px,4,pz-1,px,4,pz+1)
    o.porta(viga,px,1,pz,pf)
    for k in(-1,1):o.B('muro_'+F,px+dx,1,pz+k*2);o.B('lampiao_ouro',px+dx,2,pz+k*2)
    for k in(-1,0,1):o.J(telha,px+dx,4,pz+k)
@casa_('fortaleza_1',21)
def _(o):
    """o acampamento: terreno plano, paliçada, barracas e o coração no meio"""
    o.B('air',-20,1,-20,20,24,20);o.B('dirt',-20,-1,-20,20,-1,20);o.B('grass_block',-20,0,-20,20,0,20);o.mancha('coarse_dirt',0,17,46,rmin=7);o.mancha('moss_block',0,17,26,rmin=7)
    o.mosaico(0,6,[(1,'entalhado_aco',None),(2,'placa_aco',None),(4,'tijolos_aco','placa_aco'),(5,'stone_bricks',None),(6,'polished_andesite','stone_bricks')]);_rua(o,-1,-20,1,-7)
    for x in(-3,3):
        for z in(-3,3):o.P('aco',x,1,z,3);o.B('braseiro',x,4,z)
    # paliçada
    for k in range(-19,20):
        for x,z in((k,-19),(k,19),(-19,k),(19,k)):
            if z==-19 and abs(x)<3:continue
            h=3+(abs(k)%2);o.B('spruce_log',x,1,z,x,h,z);o.B('spruce_fence',x,h+1,z)
    for x in(-3,3):o.B('spruce_log',x,1,-19,x,6,-19);o.pendura('lampiao_ouro',x-(1 if x>0 else -1),5,-19,0);o.bandeira('azul','north',x,5,-20,3)
    o.B('stripped_spruce_log[axis=x]',-4,6,-19,4,6,-19);o.B('spruce_slab[type=bottom]',-4,7,-19,4,7,-19)
    for x in(-17,17):
        for z in(-17,17):o.B('spruce_log',x,1,z,x,2,z);o.B('braseiro',x,3,z)
    def barraca(cx,cz,a,b):
        for k in range(4):
            w=a if k%2==0 else b
            for s in(-1,1):o.B(w+'_wool',cx+s*(3-k),1+k,cz-3,cx+s*(3-k),1+k,cz+3)
        o.B('white_wool',cx-2,1,cz+3,cx+2,1,cz+3);o.B('white_wool',cx-1,2,cz+3,cx+1,2,cz+3);o.B('white_wool',cx,3,cz+3)
        o.B('spruce_fence',cx,1,cz-3,cx,3,cz-3);o.B('spruce_planks',cx-2,0,cz-3,cx+2,0,cz+3);o.B('barrel[facing=up]',cx-2,1,cz+2);o.B('lampiao_ouro',cx+2,1,cz+2);o.B(a+'_carpet',cx,1,cz,cx,1,cz+1)
    barraca(-11,-9,'blue','light_blue');barraca(11,-9,'blue','light_blue')
    o.B('campfire',11,1,9)
    for x,z,e in((9,8,'z'),(13,9,'z'),(11,11,'x')):o.B(f'stripped_spruce_log[axis={e}]',x,1,z)
    o.B('crafting_table',13,1,6);o.B('furnace[facing=west]',14,1,7);o.B('anvil[facing=north]',13,1,5)
    for x,z in((-12,8),(-9,10),(-13,12)):o.B('spruce_fence',x,1,z);o.B('hay_block',x,2,z);o.B('carved_pumpkin[facing=north]',x,3,z)
    for x,z in((-6,15),(4,16),(-15,2),(15,-1),(6,13)):o.B('flowering_azalea',x,1,z)
@casa_('fortaleza_2',21)
def _(o):
    """as muralhas de aço rúnico, com quatro torres e um portão de verdade"""
    F='aco'
    for a,b in((-20,-16),(16,20)):
        o.B('air',-20,1,a,20,9,b);o.B('air',a,1,-20,b,9,20);o.B('placa_aco',-20,0,a,20,0,b);o.B('placa_aco',a,0,-20,b,0,20)
    for k in(-19,-18,-17,17,18,19):
        m='tijolos_aco' if abs(k)!=18 else 'stone_bricks'
        o.B(m,-19,1,k,19,6,k);o.B(m,k,1,-19,k,6,19)
    for k in(-18,18):o.B('placa_aco',-18,6,k,18,6,k);o.B('placa_aco',k,6,-18,k,6,18)
    for k in(-19,19):
        o.B('tijolos_aco',-19,7,k,19,7,k);o.B('tijolos_aco',k,7,-19,k,7,19);o.B('entalhado_aco',-19,3,k,19,3,k);o.B('entalhado_aco',k,3,-19,k,3,19)
        for i in range(-18,19,2):o.B('muro_aco',i,8,k);o.B('muro_aco',k,8,i)
        s='north' if k<0 else 'south';t='west' if k<0 else 'east';e=k+(1 if k>0 else -1)
        for i in range(-12,13,6): # contrafortes
            o.B('tijolos_aco',i,1,e,i,4,e);o.E(F,OP[s],i,5,e);o.B('tijolos_aco',e,1,i,e,4,i);o.E(F,OP[t],e,5,i)
    for k in(-17,17):
        for i in range(-12,13,4):o.B('muro_aco',i,7,k);o.B('lampiao_ouro',i,8,k);o.B('muro_aco',k,7,i);o.B('lampiao_ouro',k,8,i)
    # torres
    for sx in(-1,1):
        for sz in(-1,1):
            x,z=sx*17,sz*17;o.cilindro('tijolos_aco',3,1,11,x,z,'stone_bricks',.12);o.disco('placa_aco',6,2,x,z);o.disco('spruce_planks',11,2,x,z);o.anel('entalhado_aco',9,3,x0=x,z0=z)
            o.B('air',x-sx*3,7,z,x-sx*3,8,z);o.B('air',x,7,z-sz*3,x,8,z-sz*3);o.B('air',x-sx*3,1,z-sz,x-sx*2,2,z-sz) if 0 else None
            for a,b in((sx*3,0),(0,sz*3)):o.B('vitral_azul',x+a,4,z+b);o.B('vitral_azul',x+a,8,z+b)
            o.cone(FT,4,12,7,x,z,'gold_block');o.B('lampiao_ouro',x,7,z)
            o.bandeira('azul','north' if sz<0 else 'south',x,6,z+sz*4,3) if sz<0 else None
    # escadas até o caminho da ronda, dos dois lados do portão
    for s in(-1,1):
        for i in range(6):
            x=s*(7+i);o.B('tijolos_aco',x,1,-16,x,1+i,-16);o.E(F,'east' if s>0 else 'west',x,1+i,-16)
        o.B('placa_aco',s*13,6,-16);o.B('tijolos_aco',s*13,1,-16,s*13,5,-16);o.B('air',s*13,7,-17,s*13,8,-16)
    # portão
    for s in(-1,1):
        o.B('tijolos_aco',s*3,1,-20,s*6,9,-16);o.B('stone_bricks',s*4,2,-19,s*5,8,-17);o.B('entalhado_aco',s*3,5,-20,s*6,5,-20)
        o.B('vitral_azul',s*4,7,-20,s*5,8,-20);o.B('vitral_azul',s*4,7,-16,s*5,8,-16);o.pagode(FT,min(s*2,s*7),max(s*2,s*7),-21,-15,10,3);o.B('gold_block',s*4,13,-18,s*5,13,-18) if s>0 else o.B('gold_block',-5,13,-18,-4,13,-18)
        o.bandeira('azul','north',s*4,4,-21,3);o.B('muro_aco',s*3,1,-21);o.B('lampiao_ouro',s*3,2,-21)
    o.B('air',-2,1,-20,2,5,-16);o.B('tijolos_aco',-2,6,-20,2,8,-16);o.B('air',-2,7,-19,2,8,-17);o.B('entalhado_aco',-2,6,-20,2,6,-20);o.B('placa_aco',-2,6,-19,2,6,-17)
    o.E(F,'west',-2,5,-20,alto=True);o.E(F,'east',2,5,-20,alto=True);o.E(F,'west',-2,5,-16,alto=True);o.E(F,'east',2,5,-16,alto=True)
    o.B('iron_bars',-1,5,-18,1,5,-18);o.B('iron_bars',-2,4,-18);o.B('iron_bars',2,4,-18);o.pendura('lampiao_ouro',0,5,-17,0)
    for x in range(-2,3,2):o.B('muro_aco',x,9,-20)
    o.B('gold_block',0,7,-20);_rua(o,-2,-21,2,-7)
    for s in(-1,1):
        for x in(s*3,s*6):o.B('air',x,7,-18,x,8,-18)
@casa_('fortaleza_3',21)
def _(o):
    """a oficina com todas as bancadas e a casa do tesouro"""
    _salao(o,-15,-8,-12,-4,5,'aco','dark_oak','white_terracotta',FT,'vitral_ambar',(-8,-8,'east'))
    for i,b in enumerate(('bancada_fusao','bancada_criacao','bancada_infusao','bancada_desmonte')):o.B(b,-14,1,-11+i*2)
    o.B('espelho_aparencias',-12,1,-5)
    o.B('anvil[facing=east]',-11,1,-11);o.B('blast_furnace[facing=south]',-10,1,-11);o.B('smithing_table',-9,1,-11);o.B('grindstone[face=floor,facing=north]',-12,1,-11);o.B('mesa_arcana',-9,1,-5);o.B('lapidadora',-10,1,-5);o.B('crafting_table',-11,1,-5)
    o.B('tijolos_carmim',-16,1,-10,-16,9,-8);o.B('campfire',-16,10,-9);o.B('muro_carmim',-16,10,-10);o.B('muro_carmim',-16,10,-8)
    _salao(o,8,15,-12,-4,5,'marmore','spruce','light_blue_terracotta','telha_dourada','vitral_azul',(8,-8,'west'))
    for z in(-11,-10,-6,-5):o.B('barrel[facing=west]',14,1,z);o.B('barrel[facing=west]',14,2,z)
    o.B('gold_block',13,1,-9,14,1,-7);o.B('gold_block',14,2,-8);o.B('entalhado_marmore',11,0,-8);o.B('lampiao_ouro',9,1,-11);o.B('lampiao_ouro',9,1,-5);o.B('raw_gold_block',14,1,-9);o.B('emerald_block',14,1,-7);o.B('lectern[facing=west]',11,1,-11)
    _rua(o,-7,-8,-2,-7);_rua(o,2,-8,7,-7)
    for x in(-5,5):
        for z in(-12,):o.B('muro_aco',x,1,z);o.B('spruce_fence',x,2,z,x,3,z);o.B('lampiao_ouro',x,4,z)
@casa_('fortaleza_4',21)
def _(o):
    """o templo das lâminas e o estábulo"""
    _salao(o,-15,-7,4,12,6,'marmore','birch','smooth_quartz',FT,'vitral_ambar',(-7,6,'east'),teto=True)
    o.B('placa_marmore',-14,0,5,-8,0,11);o.B('blue_carpet',-13,1,8,-10,1,8);o.B('blue_carpet',-10,1,6,-8,1,6);o.B('blue_carpet',-10,1,7)
    for z in(6,10):o.P('marmore',-11,1,z,5)
    o.B('entalhado_marmore',-14,1,7,-14,1,9);o.B('estatua_lamina[facing=east]',-14,2,8);o.B('gold_block',-15,3,7,-15,5,7);o.B('gold_block',-15,3,9,-15,5,9);o.B('sea_lantern',-15,3,8,-15,5,8)
    for z in(5,11):o.B('braseiro',-14,1,z);o.B('enchanting_table' if z==5 else 'bookshelf',-9,1,z);o.B('bookshelf',-10,1,z,-10,2,z);o.B('candle[candles=3,lit=true]',-12,1,z)
    # estábulo: aberto para a praça
    o.B('air',7,1,3,16,12,13);o.B('coarse_dirt',7,0,4,15,0,12);o.mancha('hay_block',0,3,8,11,9)
    for x in(7,15):
        for z in(4,8,12):o.B('stripped_spruce_log',x,1,z,x,4,z)
    o.B('stripped_spruce_log[axis=z]',7,5,4,7,5,12);o.B('stripped_spruce_log[axis=z]',15,5,4,15,5,12);o.B('stripped_spruce_log[axis=x]',8,5,8,14,5,8);o.B('spruce_planks',15,1,4,15,4,12);o.B('spruce_planks',8,1,4,14,4,4);o.B('spruce_planks',8,1,12,14,4,12);o.B('stripped_spruce_log[axis=x]',8,5,4,14,5,4);o.B('stripped_spruce_log[axis=x]',8,5,12,14,5,12)
    o.telhado(FT,7,15,4,12,6,'z',1,'spruce_planks')
    for z in(8,):o.B('spruce_fence',9,1,z,14,2,z)
    for z in(5,7,9,11):o.B('hay_block',14,1,z);o.B('hay_block',14,2,z) if z in(5,11) else None
    for z in(6,10):o.B('water_cauldron[level=3]',14,1,z);o.B('spruce_fence',9,1,z-1);o.B('spruce_fence',9,1,z+1);o.pendura('lampiao_ouro',11,5,z,0)
    _rua(o,-6,5,-3,6);_rua(o,3,7,6,8);_rua(o,-3,4,3,7)
    for x in(-5,5):o.B('muro_aco',x,1,14);o.B('spruce_fence',x,2,14,x,3,14);o.B('lampiao_ouro',x,4,14)
@casa_('fortaleza_5',21)
def _(o):
    """a cidadela: salão do trono, torres e a grande espada por cima"""
    F='aco';o.B('air',-6,1,8,6,26,16);o.B('placa_aco',-6,0,8,6,0,16)
    o.B('tijolos_aco',-5,1,9,5,13,16);o.B('air',-4,1,10,4,7,15);o.B('air',-4,9,10,4,12,15);o.B('placa_aco',-4,8,10,4,8,15);o.B('placa_marmore',-4,0,10,4,0,15);o.B('blue_carpet',-1,1,10,1,1,13)
    o.B('entalhado_aco',-5,8,9,5,8,16);o.B('entalhado_aco',-5,13,9,5,13,16);o.B('air',-4,13,10,4,13,15);o.B('placa_aco',-4,13,10,4,13,15)
    # fachada
    o.B('air',-1,1,9,1,4,9);o.E(F,'west',-1,4,9,alto=True);o.E(F,'east',1,4,9,alto=True)
    for x in(-2,2):o.P(F,x,1,8,6);o.B('braseiro',x,7,8);
    o.J(F,-3,7,8,-3);o.J(F,3,7,8,3)
    for x in(-4,4):o.bandeira('azul','north',x,7,8,4)
    o.B('vitral_azul',-1,9,9,1,11,9);o.B('gold_block',0,12,9);o.B('vitral_ambar',0,6,9,0,7,9)
    for x in(-5,5):
        for z in(12,14):o.B('vitral_azul',x,3,z,x,5,z);o.B('vitral_azul',x,10,z,x,11,z)
    # torres da frente e coroa de ameias
    for s in(-1,1):
        o.cilindro('tijolos_aco',2,1,16,s*6,10,'placa_aco',.15);o.anel('entalhado_aco',14,2,x0=s*6,z0=10);o.B('vitral_azul',s*6,11,8,s*6,12,8);o.cone(FT,3,17,6,s*6,10,'gold_block')
    for x in range(-5,6,2):o.B('muro_aco',x,14,16);o.B('muro_aco',x,14,9) if abs(x)<4 else None
    for z in range(13,16,2):o.B('muro_aco',-5,14,z);o.B('muro_aco',5,14,z)
    # a grande espada, cravada no alto
    o.B('entalhado_marmore',-1,14,12,1,14,13);o.B('placa_marmore',-1,15,12,1,20,12);o.B('sea_lantern',0,15,12,0,19,12);o.B('gold_block',-3,21,12,3,21,12);o.B('gold_block',-3,20,12);o.B('gold_block',3,20,12);o.B('amethyst_block',0,21,12);o.B('tijolos_carmim',0,22,12,0,23,12);o.B('gold_block',0,24,12)
    # o trono
    o.B('placa_marmore',-2,1,14,2,1,15);o.E('marmore','south',-2,1,13,2,13);o.B('gold_block',-1,2,15,1,5,15);o.B('entalhado_marmore',0,2,15,0,4,15);o.E('marmore','south',0,2,14);o.B('gold_block',0,6,15)
    for x in(-3,3):o.B('braseiro',x,1,14);o.B('estatua_lamina[facing=north]',x,1,15);o.pendura('lampiao_ouro',x,7,12,1)
    for x in(-4,4):o.B('bookshelf',x,9,10,x,11,15);
    o.B('enchanting_table',0,9,12);o.B('blue_bed[facing=south,part=foot]',2,9,14);o.B('blue_bed[facing=south,part=head]',2,9,15);o.B('ladder[facing=north]',-3,1,15,-3,8,15) if False else None
    o.B('tijolos_aco',5,1,10,5,8,10) # a torre abriu este pedaço da parede, e a escada precisa dela
    for i in range(8):o.B('ladder[facing=west]',4,1+i,10)
    o.B('air',4,9,10,4,11,10);o.B('lampiao_ouro',-3,9,10);o.pendura('lampiao_ouro',0,12,12,0)
    # o pátio ganha mármore e luz
    o.mosaico(0,6,[(1,'entalhado_marmore',None),(2,'placa_marmore',None),(3,'gold_block','entalhado_aco'),(5,'tijolos_marmore','placa_aco'),(6,'tijolos_aco',None)])
    for x in(-6,6):
        for z in(-4,4):o.P('marmore',x,1,z,2);o.B('lampiao_ouro',x,3,z)
# ---------- 6.5: a beira do abismo, onde o Titã dorme ----------
PV['arena_tita']=dict(PV['masmorra_calabouco'],bicho='')
@casa_('arena_tita',24)
def _(o):
    Ro=('rocha_partida','rocha_partida','deepslate','cobbled_deepslate');R=15
    # a ilha: chão em anéis e o fundo que afina
    for x in range(-19,20):
        for z in range(-19,20):
            d=math.hypot(x,z)+1.1*math.sin(math.atan2(z,x)*5)+.7*math.sin(math.atan2(z,x)*11+1)
            if d>R+1.6:continue
            fundo=int(max(1,(1-(d/(R+2))**1.7)*13+o.r_.random()*2))
            for y in range(-fundo,0):o.B(o.r_.choice(Ro) if y<-1 else 'tijolos_partidos',x,y,z)
            e=math.hypot(x,z);g=math.degrees(math.atan2(z,x))%45
            q='rocha_entalhada' if e<1.6 else 'gold_block' if 3.4<=e<4.2 else 'placa_partido' if e<3.4 else 'tijolos_aco' if e<7.4 else 'amethyst_block' if e<8.3 else 'placa_aco' if e<12.6 else 'gold_block' if e<13.4 else 'tijolos_partidos'
            if 4.2<=e<12.6 and min(g,45-g)*e*.0175<.55:q='entalhado_aco' if int(e)%2 else 'rocha_entalhada'
            if e>11 and o.r_.random()<.14:q=o.r_.choice(('rocha_partida','cobbled_deepslate','moss_block'))
            o.B(q,x,0,z)
    # colunas quebradas na volta, menos na frente dele
    for i,(a,h) in enumerate(((20,7),(50,3),(80,9),(100,9),(130,4),(160,6),(-20,2),(200,3))):
        g=math.radians(a);x,z=round(math.cos(g)*14),round(math.sin(g)*14);o.B('entalhado_aco',x,0,z);o.P('partido',x,1,z,h);o.B('braseiro_alma' if h>5 else 'lampiao_cristal',x,h+1,z)
    for x in(-5,5):o.bandeira('roxo','north',x,1,0,0) if 0 else None
    # pedras que flutuam, com correntes que seguravam o gigante
    for x,y,z,a in((-21,5,4,3),(22,9,-2,3),(-19,13,-12,2),(20,2,12,2),(-24,-4,-10,4),(24,-3,-16,4),(0,-6,22,3),(-12,17,16,2),(14,15,18,2)):
        o.esfera('rocha_partida',x,y,z,a,a*.7,a,'cobbled_deepslate',.3);o.B('cristal_partido',x,y+max(1,round(a*.7))+1,z);o.B('amethyst_block',x,y,z)
        for k in range(1,5):o.B('chain',x,y-round(a*.7)-k,z)
    for s in(-1,1): # as correntes partidas
        for i in range(9):o.B('chain[axis=x]' if i%2 else 'iron_block',s*(17+i),2+i,-8-i//2)
    # a fenda de onde ele sai: rocha em brasa dos dois lados
    for x in range(-23,24):
        for z in range(-34,-17):
            if ((x)/13)**2+((z+21)/9.5)**2<1:continue
            d=math.hypot(x*.8,(z+22)*1.1)
            if d>19 or o.r_.random()<.08:continue
            y=-9-int(o.r_.random()*2)-int(max(0,d-13)*.8);o.B(o.r_.choice(Ro),x,y-3,z,x,y,z)
            if d<14.5 and o.r_.random()<.4:o.B('brasa_viva',x,y,z)
