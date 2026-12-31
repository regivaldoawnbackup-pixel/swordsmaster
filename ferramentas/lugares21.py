# Lugares da 2.1: a casa de cada monstro novo, as quatro arenas e as construções novas das vilas. Usado por mundo21.py
class Lugar(Obra):
    """Obra com formas redondas e sorteio sempre igual."""
    def __init__(s,k,r,n='x'):super().__init__(k,r);s.r_=random.Random(n)
    def disco(s,b,y,r,x0=0,z0=0,Y=None):
        for z in range(-r,r+1):
            w=int((r*r+r*.6-z*z)**.5) if z*z<=r*r+r*.6 else -1
            if w>=0:s.B(b,x0-w,y,z0+z,x0+w,Y if Y is not None else y,z0+z)
    def anel(s,b,y,r,g=1,Y=None,x0=0,z0=0,falha=0,corte=None):
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                d=x*x+z*z
                if (r-g)*(r-g)+(r-g)*.6<d<=r*r+r*.6 and (not falha or s.r_.random()>=falha) and not(corte and corte(x,z)):s.B(b,x0+x,y,z0+z,x0+x,Y if Y is not None else y,z0+z)
    def domo(s,b,r,y0=0,oco=True,alto=1,b2=None,p2=.2,corte=None,x0=0,z0=0):
        for y in range(0,int(r*alto)+1):
            rr=max(0,(r*r-(y/alto)**2))**.5
            for x in range(-r,r+1):
                for z in range(-r,r+1):
                    d=(x*x+z*z)**.5
                    if d>rr+.3 or corte and corte(x,y,z):continue
                    casca=d>max(0,((r-1)**2-(y/alto)**2))**.5-.2 if (y/alto)<r-1 else True
                    if casca:s.B(b2 if b2 and s.r_.random()<p2 else b,x0+x,y0+y,z0+z)
                    elif oco:s.B('air',x0+x,y0+y,z0+z)
    def mancha(s,b,y,r,n,x0=0,z0=0,rmin=0):
        for _ in range(n):
            g,d=s.r_.random()*6.283,rmin+(r-rmin)*s.r_.random()**.6;s.B(b,x0+round(math.cos(g)*d),y,z0+round(math.sin(g)*d))
    def torto(s,b,x,z,y,h,dx=0,dz=0,b2=None):
        """Coluna que se inclina enquanto sobe."""
        for i in range(h):s.B(b2 if b2 and s.r_.random()<.25 else b,x+round(dx*i/h),y+i,z+round(dz*i/h))
    def limpa(s,r,h):s.disco('air',1,r,Y=h)
LG={}
def lugar_(nome,tipo,bicho,r,monstros=2,ped=None,base='stone'):
    def d(f):
        o=Lugar({},r,nome);f(o);LG[nome]=dict(tipo=tipo,raio=r,altura=o.h,base=base,y=[0,0],monstros=monstros,bicho=f'{M}:{bicho}' if bicho else '',livre=False,baus=o.baus,ped=ped,blocos=o.bl,ops=o.ops);return f
    return d
CARD=((1,0,'west'),(-1,0,'east'),(0,1,'north'),(0,-1,'south'))
# ---------- mundo normal ----------
@lugar_('javali_runico','sol','javali_runico',9,3,base='dirt')
def _(o):
    o.limpa(9,9);o.disco('grass_block',0,9);o.mancha('coarse_dirt',0,8,40);o.mancha('mud',0,6,26,0,-5)
    o.domo('rooted_dirt',6,0,b2='mossy_cobblestone',alto=.85,corte=lambda x,y,z:abs(x)<=1 and y<=3 and z<-2,z0=2);o.anel('grass_block',5,3,3,z0=2);o.disco('moss_block',6,1,0,2);o.disco('podzol',0,4,0,2)
    for x,z,h in((-7,-4,3),(7,-4,4),(-8,3,3),(8,4,3),(-4,-7,2),(5,-7,3)):o.B('mossy_cobblestone',x,1,z,x,h,z);o.B('chiseled_stone_bricks',x,h,z);o.B('verdant_froglight' if h>2 else 'moss_carpet',x,h+1,z)
    for x,z in((-3,2),(3,3),(0,6)):o.B('hay_block',x,1,z)
    o.B('bone_block',-2,1,5);o.B('hanging_roots',1,4,2);o.mancha('fern',1,8,9,rmin=7);o.baus=[[2,1,5],[-2,1,4]]
@lugar_('yeti','sol','yeti',10,2,base='packed_ice')
def _(o):
    o.limpa(10,13);o.disco('snow_block',0,10);o.domo('packed_ice',8,0,b2='blue_ice',p2=.28,alto=1.1,corte=lambda x,y,z:abs(x)<=2 and y<=4 and z<-3);o.disco('packed_ice',0,7);o.mancha('snow_block',0,6,24)
    for x,z,h in((-9,-3,6),(9,-2,7),(-7,7,8),(7,7,7),(-4,-9,4),(5,-9,5),(0,10,6)):o.torto('blue_ice',x,z,1,h,-x*.25,-z*.25,'packed_ice')
    for x,z in((-3,-2),(3,-2),(-4,3),(4,3),(0,5)):o.B('packed_ice',x,6,z,x,7,z);o.B('blue_ice',x,5,z)
    o.B('white_carpet',-2,1,2,2,1,4);o.B('campfire[lit=true]',0,1,-1);o.B('bone_block',-5,1,0);o.B('skeleton_skull[rotation=4]',-5,2,0);o.B('snow_block',5,1,1,5,2,2);o.B('soul_lantern[hanging=true]',0,8,0);o.baus=[[-3,1,5],[3,1,5]]
@lugar_('espantalho','sol','espantalho',10,3,base='dirt')
def _(o):
    o.limpa(10,10);o.B('coarse_dirt',-10,0,-10,10,0,10);o.B('farmland[moisture=7]',-9,0,-9,-1,0,9);o.B('water',-5,0,-9,-5,0,9)
    for x in range(-9,0):
        if x!=-5:o.B('wheat[age=7]' if x%2 else 'wheat[age=6]',x,1,-9,x,1,9)
    for x,z in((-7,-5),(-3,3),(-7,6)):
        o.B('coarse_dirt',x,0,z);o.B('oak_fence',x,1,z,x,2,z);o.B('hay_block[axis=x]',x-1,3,z,x+1,3,z);o.B('hay_block',x,3,z);o.B(f'jack_o_lantern[facing={"east" if x<-4 else "north"}]',x,4,z)
    # celeiro em ruína
    o.B('stripped_dark_oak_log',1,0,-2,8,0,7);o.B('dark_oak_planks',1,1,-2,8,4,7);o.B('air',2,1,-1,7,4,6)
    for x in(1,8):
        for z in(-2,7):o.B('dark_oak_log',x,1,z,x,5,z)
    for k in range(4):o.B('red_terracotta',1,5+k,-2+k,8,5+k,7-k);o.B('air',2,5+k,-1+k,7,5+k,6-k) if k<3 else None;o.B('dark_oak_stairs[facing=south]',0,5+k,-3+k,9,5+k,-3+k);o.B('dark_oak_stairs[facing=north]',0,5+k,8-k,9,5+k,8-k)
    o.B('dark_oak_slab',0,9,1,9,9,4);o.B('air',4,1,-2,5,3,-2);o.B('air',6,6,-3,9,9,2);o.mancha('cobweb',3,3,4,4,3)
    for x,y,z in((2,1,5),(2,2,5),(3,1,6),(7,1,0),(2,1,-1)):o.B('hay_block',x,y,z)
    o.B('soul_lantern[hanging=true]',5,7,2);o.B('dark_oak_fence',10,1,-10,10,1,10);o.B('dark_oak_fence',-10,1,-10,10,1,-10);o.B('air',2,1,-10,4,1,-10);o.baus=[[7,1,6],[6,1,6]]
@lugar_('cogumelao','sol','cogumelao',10,3,base='dirt')
def _(o):
    o.limpa(10,15);o.disco('mycelium',0,10);o.mancha('podzol',0,9,30)
    def cog(x,z,h,r,cor):
        o.B('mushroom_stem',x,1,z,x,h,z);o.disco(cor,h,r,x,z);o.disco('air',h,r-1,x,z) if r>2 else None;o.disco(cor,h+1,r-1,x,z);o.disco(cor,h+2,max(1,r-2),x,z);o.B('mushroom_stem',x,h,z,x,h+1,z)
        for a,b,_f in CARD:o.B('shroomlight',x+a*(r-1),h+1,z+b*(r-1))
    cog(0,3,9,5,'red_mushroom_block');cog(-6,-3,6,3,'brown_mushroom_block');cog(6,-4,7,3,'red_mushroom_block');cog(-6,6,5,2,'red_mushroom_block');cog(7,5,4,2,'brown_mushroom_block');cog(0,-8,4,2,'brown_mushroom_block')
    o.mancha('red_mushroom',1,9,12);o.mancha('brown_mushroom',1,9,12);o.mancha('glow_lichen[down=true]',1,8,8);o.B('mushroom_stem',-1,1,2,1,2,4);o.baus=[[2,1,3],[-2,1,3]]
@lugar_('mariposa','sol','mariposa',10,3,base='dirt')
def _(o):
    o.limpa(10,16);o.disco('grass_block',0,10);o.disco('calcite',0,6);o.anel('amethyst_block',0,6);o.disco('water',0,3);o.B('sea_lantern',0,0,0);o.B('lily_pad',2,1,0);o.B('lily_pad',-1,1,2)
    # a lua crescente de pé, atrás do lago
    for y in range(0,13):
        for x in range(-7,8):
            d=(x*x+(y-6.5)**2)**.5;e=((x-3)**2+(y-7.5)**2)**.5
            if d<=6.6 and e>5.2:o.B('sea_lantern' if (x+y)%4==0 else 'smooth_quartz',x,1+y,6)
    for x,z,h in((-8,-2,5),(8,-2,5),(-5,-7,4),(5,-7,4)):
        o.B('quartz_pillar',x,1,z,x,h,z);o.B('quartz_slab',x-1,h+1,z-1,x+1,h+1,z+1);o.B('soul_lantern',x,h+2,z)
    for x,z in((-8,4),(8,5)):o.B('cherry_log',x,1,z,x,5,z);o.domo('cherry_leaves[persistent=true]',3,5,oco=False,x0=x,z0=z);o.B('white_wool',x-1 if x>0 else x+1,3,z-1,x-1 if x>0 else x+1,4,z-1)
    o.mancha('allium',1,9,10,rmin=7);o.mancha('white_tulip',1,9,10,rmin=7);o.mancha('pink_petals[flower_amount=4]',1,9,12,rmin=7);o.baus=[[0,1,8],[4,1,-4]]
# ---------- Nether ----------
@lugar_('salamandra','nether','salamandra',10,3,base='blackstone')
def _(o):
    o.limpa(10,9);o.disco('blackstone',0,10);o.mancha('magma_block',0,9,34);o.mancha('basalt',0,9,26);o.disco('lava',0,3);o.anel('magma_block',0,4);o.anel('polished_basalt',1,4,falha=.55)
    for i in range(9):
        g=i*.698;x,z=round(math.cos(g)*8),round(math.sin(g)*8);o.torto('basalt',x,z,1,4+i%4*2,-math.cos(g)*4,-math.sin(g)*4,'magma_block')
    for x,z in((-6,-1),(-5,0),(-6,1),(6,2),(5,3),(0,7),(1,6)):o.B('gilded_blackstone',x,0,z);o.B('shroomlight',x,1,z);o.B('magma_block',x,2,z)
    o.B('bone_block[axis=x]',4,1,-6,6,1,-6);o.mancha('fire',1,9,5,rmin=8);o.baus=[[-7,1,0],[1,1,7]]
@lugar_('carrasco','nether','carrasco',10,2,base='blackstone')
def _(o):
    o.limpa(10,12);o.disco('soul_soil',0,10);o.B('polished_blackstone_bricks',-6,0,-6,6,0,6);o.B('polished_blackstone_bricks',-5,1,-5,5,1,5);o.mancha('cracked_polished_blackstone_bricks',1,5,16);o.B('polished_blackstone',-4,2,-4,4,2,4)
    for a,b,f in CARD:o.B(f'polished_blackstone_brick_stairs[facing={f}]',a*6-(0 if a else 2),1,b*6-(0 if b else 2),a*6+(0 if a else 2),1,b*6+(0 if b else 2));o.B(f'polished_blackstone_stairs[facing={f}]',a*5-(0 if a else 1),2,b*5-(0 if b else 1),a*5+(0 if a else 1),2,b*5+(0 if b else 1))
    for x in(-4,4):o.B('polished_blackstone_wall',x,3,2,x,8,2)
    o.B('dark_oak_log[axis=x]',-5,9,2,5,9,2);o.B('chain',-2,6,2,-2,8,2);o.B('chain',2,6,2,2,8,2);o.B('iron_bars',-3,3,3,-1,5,3);o.B('iron_bars',1,3,3,3,5,3);o.B('soul_lantern[hanging=true]',0,8,2)
    o.B('anvil[facing=east]',0,3,-1);o.B('red_nether_bricks',-3,3,-3);o.B('red_nether_bricks',3,3,-3)
    for x in(-8,8):
        for z in(-6,0,6):o.B('polished_blackstone_bricks',x,1,z,x,3,z);o.B('soul_soil',x,4,z);o.B('soul_fire',x,5,z)
    o.B('wither_skeleton_skull[rotation=0]',-3,4,-3);o.B('skeleton_skull[rotation=0]',3,4,-3);o.B('bone_block',-7,1,3);o.baus=[[-3,3,0],[3,3,0]]
@lugar_('brasalume','nether','brasalume',10,3,base='netherrack')
def _(o):
    o.limpa(10,13);o.disco('crimson_nylium',0,10);o.mancha('nether_wart_block',0,9,30)
    for i,(x,z,h) in enumerate(((-7,-3,6),(-4,6,9),(6,5,8),(7,-4,7),(0,-8,5),(-8,3,4),(2,8,5))):
        o.torto('crimson_stem' if i%2 else 'nether_wart_block',x,z,1,h,-x*.2,-z*.2);X,Z=x+round(-x*.2),z+round(-z*.2)
        o.domo('orange_stained_glass',2,h,oco=False,x0=X,z0=Z);o.B('shroomlight',X,h+1,Z);o.B('weeping_vines_plant',X+2,h-2,Z,X+2,h-1,Z);o.B('weeping_vines[age=25]',X+2,h-3,Z)
    o.domo('red_stained_glass',4,0,b2='orange_stained_glass',p2=.4,corte=lambda x,y,z:abs(x)<=1 and y<=3 and z<0);o.B('glowstone',0,0,0);o.mancha('crimson_roots',1,9,14,rmin=5);o.mancha('crimson_fungus',1,9,7,rmin=5);o.baus=[[0,1,2],[2,1,1]]
# ---------- The End ----------
@lugar_('sentinela','fim','sentinela',9,2,base='end_stone')
def _(o):
    o.limpa(9,19);o.disco('end_stone_bricks',0,9);o.anel('purpur_block',0,9);o.B('purpur_block',-5,1,-5,5,13,5);o.B('air',-4,1,-4,4,13,4)
    for x in(-5,5):
        for z in(-5,5):o.B('purpur_pillar',x,1,z,x,16,z);o.B('end_rod[facing=up]',x,17,z)
    for y in(6,12):o.B('end_stone_bricks',-4,y,-4,4,y,4);o.B('air',2,y,2,3,y,3)
    o.B('ladder[facing=north]',3,1,4,3,12,4);o.B('air',3,6,3);o.B('air',3,12,3)
    for y in(3,9):
        for a,b,_f in CARD:o.B('magenta_stained_glass',a*5-(0 if a else 1),y,b*5-(0 if b else 1),a*5+(0 if a else 1),y+1,b*5+(0 if b else 1))
    o.B('air',-1,1,-5,1,3,-5);o.B('purpur_stairs[facing=south]',-1,0,-6,1,0,-6);o.B('purpur_slab',-6,13,-6,6,13,-6);o.B('purpur_slab',-6,13,6,6,13,6);o.B('purpur_slab',-6,13,-5,-6,13,5);o.B('purpur_slab',6,13,-5,6,13,5)
    for a in range(-4,5,2):
        for x,z in((a,-5),(a,5),(-5,a),(5,a)):o.B('purpur_block',x,14,z)
    o.B('shulker_box[facing=up]',-3,7,-3) if 0 else None;o.B('sea_lantern',0,13,0);o.B('chorus_flower',7,1,7);o.B('end_rod[facing=up]',-3,7,3);o.baus=[[-3,7,-3],[0,1,3]]
@lugar_('arraia','fim','arraia',11,3,base='end_stone')
def _(o):
    o.limpa(11,17);o.disco('end_stone',0,11);o.mancha('purple_concrete_powder',0,10,40);o.disco('obsidian',0,4);o.disco('crying_obsidian',0,2)
    for i,(x,z,h,dx,dz) in enumerate(((-8,0,11,4,1),(8,2,12,-5,-1),(-3,8,9,1,-4),(4,-8,10,-1,5),(-6,-6,7,2,2),(7,-5,6,-1,2),(6,7,7,-2,-2))):
        for a,b in((0,0),(1,0),(0,1),(1,1)):o.torto('amethyst_block' if i%2 else 'purple_stained_glass',x+a,z+b,1,h-(a+b)*2,dx,dz,'purple_stained_glass')
        o.B('amethyst_cluster[facing=up]',x+round(dx*(h-1)/h),h+1,z+round(dz*(h-1)/h))
    # ilhotas soltas no ar
    for x,y,z,r in((0,13,0,2),(-6,10,5,1),(6,14,-4,1)):o.disco('end_stone',y,r,x,z);o.disco('end_stone',y-1,max(0,r-1),x,z);o.B('end_rod[facing=up]',x,y+1,z)
    o.mancha('end_rod[facing=up]',1,10,8,rmin=6);o.baus=[[0,14,1],[2,1,0]]
@lugar_('cavaleiro_estelar','fim','cavaleiro_estelar',10,2,base='end_stone')
def _(o):
    o.limpa(10,16);o.disco('end_stone_bricks',0,10);o.anel('blue_glazed_terracotta',0,6);o.anel('end_stone_bricks',1,8,Y=6,corte=lambda x,z:abs(x)<=1 and z<0)
    for i in range(8):
        g=i*math.pi/4+.39;o.B('quartz_pillar',round(math.cos(g)*8),1,round(math.sin(g)*8),round(math.cos(g)*8),8,round(math.sin(g)*8))
    o.domo('blue_stained_glass',8,7,b2='light_blue_stained_glass',p2=.18,alto=.85,corte=lambda x,y,z:x>1 and abs(z)<=2)
    o.anel('smooth_quartz',7,8);o.mancha('sea_lantern',0,5,5);o.anel('bookshelf',1,7,Y=3,falha=.35,corte=lambda x,z:abs(x)<=2 and z<0)
    # a luneta aponta pela abertura
    o.B('polished_deepslate',-1,1,-1,1,1,1);o.B('polished_blackstone_wall',0,2,0,0,3,0)
    for i in range(6):o.B('waxed_copper_block' if i<4 else 'waxed_oxidized_copper',-1+i,4+i//2,0,-1+i,5+i//2,0)
    o.B('gold_block',5,7,0);o.B('blue_carpet',-3,1,-6,3,1,-3);o.B('lectern[facing=north]',0,1,3);o.B('enchanting_table',-4,1,0);o.baus=[[-3,1,4],[3,1,4]]
# ---------- arenas ----------
def escadaria(o,b,st,r,y):
    o.B(b,-r,y,-r,r,y,r)
    for a,c,f in CARD:o.B(f'{st}[facing={f}]',a*r-(0 if a else r-1),y,c*r-(0 if c else r-1),a*r+(0 if a else r-1),y,c*r+(0 if c else r-1))
@lugar_('hidra','mestre','',18,0,[0,3,0],'stone')
def _(o):
    o.limpa(18,17);o.disco('mossy_cobblestone',0,18);o.mancha('moss_block',0,17,90);o.anel('water',0,15,3);o.disco('mossy_stone_bricks',0,11);o.mancha('stone_bricks',0,11,60);o.mancha('cracked_stone_bricks',0,11,40)
    for a,b,_f in CARD:o.B('mossy_stone_bricks',a*13-(2 if a else 1),0,b*13-(2 if b else 1),a*13+(2 if a else 1),0,b*13+(2 if b else 1))
    o.mancha('lily_pad',1,14,14,rmin=13);escadaria(o,'mossy_stone_bricks','mossy_stone_brick_stairs',3,1);escadaria(o,'prismarine_bricks','prismarine_brick_stairs',2,2)
    # três cabeças de serpente de pedra, olhando para o meio
    for g in(1.571,3.665,5.76):
        X,Z=round(math.cos(g)*16),round(math.sin(g)*16)
        for i in range(11):
            t=i/10;x=X-round(math.cos(g)*6*max(0,t-.55)*1.6);z=Z-round(math.sin(g)*6*max(0,t-.55)*1.6);o.B('dark_prismarine' if i%3 else 'prismarine_bricks',x-1,1+i,z-1,x+1,1+i,z+1)
        x,z=X-round(math.cos(g)*5),Z-round(math.sin(g)*5);o.B('dark_prismarine',x-2,11,z-2,x+2,13,z+2);o.B('prismarine',x-1,14,z-1,x+1,14,z+1);hx_,hz=x-round(math.cos(g)*3),z-round(math.sin(g)*3);o.B('dark_prismarine',hx_-1,11,hz-1,hx_+1,12,hz+1)
        for s in(-1,1):o.B('verdant_froglight',x-round(math.cos(g)*2)+round(-math.sin(g)*2)*s,13,z-round(math.sin(g)*2)+round(math.cos(g)*2)*s)
    for i in range(8):
        g=i*math.pi/4+.39;x,z=round(math.cos(g)*10),round(math.sin(g)*10);h=3+(i*5)%5;o.B('mossy_stone_brick_wall' if i%3==0 else 'mossy_stone_bricks',x,1,z,x,h,z);o.B('lantern' if i%2 else 'moss_carpet',x,h+1,z)
    o.mancha('vine[north=true]',2,10,1) if 0 else None;o.mancha('fern',1,17,16,rmin=16)
@lugar_('mestre_dojo','mestre','',18,0,[0,2,6],'stone')
def _(o):o.limpa(18,20);o.disco('grass_block',0,18);o.disco('stone_bricks',0,12);o.B('stone_bricks',-2,1,4,2,1,8) # o Dojo de verdade é construído em casas.py
@lugar_('tita_areia','mestre','',18,0,[0,4,0],'sandstone')
def _(o):
    o.limpa(18,19);o.disco('smooth_sandstone',0,18);o.mancha('sand',0,17,110);o.anel('cut_sandstone',0,12,2);o.anel('blue_terracotta',0,8);o.disco('red_sandstone',0,6);escadaria(o,'cut_sandstone','sandstone_stairs',4,1);escadaria(o,'smooth_sandstone','smooth_sandstone_stairs',3,2);escadaria(o,'chiseled_sandstone','cut_sandstone_slab' if 0 else 'sandstone_stairs',2,3)
    for x in(-12,12):
        for z in(-12,12):# obeliscos
            o.B('sandstone',x-2,1,z-2,x+2,1,z+2);o.B('smooth_sandstone',x-1,2,z-1,x+1,11,z+1)
            for y in(4,7,10):o.B('chiseled_sandstone',x-1,y,z-1,x+1,y,z+1);o.B('lapis_block',x,y,z-1);o.B('lapis_block',x,y,z+1);o.B('lapis_block',x-1,y,z);o.B('lapis_block',x+1,y,z)
            o.B('cut_sandstone',x,12,z,x,13,z);o.B('gold_block',x,14,z);o.B('sea_lantern',x,2,z-1);o.B('sea_lantern',x,2,z+1)
    # duas mãos gigantes saindo da areia
    for s in(-1,1):
        o.B('sandstone',s*15-2,1,-2,s*15+2,5,2)
        for i in range(4):o.B('smooth_sandstone',s*(15-0)+s*(-1),6,-3+i*2,s*15,9+(i%3!=0),-3+i*2);o.B('sandstone_slab',s*14,10+(i%3!=0),-3+i*2)
        o.B('smooth_sandstone',s*13,4,-3,s*13,7,-3)
    for z in(-15,15):o.B('cut_sandstone',-4,1,z,-3,8,z+(1 if z>0 else -1));o.B('cut_sandstone',3,1,z,4,8,z+(1 if z>0 else -1));o.B('chiseled_sandstone',-4,9,z,4,10,z+(1 if z>0 else -1));o.B('gold_block',0,10,z);o.B('orange_wall_banner[facing=north]' if z<0 else 'orange_wall_banner[facing=south]',0,8,z) if 0 else None
    o.mancha('dead_bush',1,16,10,rmin=13)
@lugar_('senhor_brasas','colosso','',19,0,[0,3,-2],'blackstone')
def _(o):
    o.limpa(19,20);o.disco('blackstone',0,19);o.mancha('gilded_blackstone',0,18,36);o.anel('lava',0,15,2);o.disco('polished_blackstone_bricks',0,12);o.mancha('cracked_polished_blackstone_bricks',0,12,60);o.anel('red_nether_bricks',0,9);o.anel('magma_block',0,5)
    for a,b,_f in CARD:o.B('polished_blackstone_bricks',a*14-(2 if a else 2),0,b*14-(2 if b else 2),a*14+(2 if a else 2),0,b*14+(2 if b else 2))
    o.B('polished_blackstone',-3,1,-5,3,1,1);o.B('polished_blackstone',-2,2,-4,2,2,0);o.B('polished_blackstone_stairs[facing=south]',-3,1,-6,3,1,-6);o.B('polished_blackstone_stairs[facing=south]',-2,2,-5,2,2,-5)
    # o trono
    o.B('polished_blackstone_bricks',-6,1,10,6,3,15);o.B('polished_blackstone_brick_stairs[facing=south]',-6,1,8,6,1,8);o.B('polished_blackstone_bricks',-6,1,9,6,1,9);o.B('polished_blackstone_brick_stairs[facing=south]',-6,2,9,6,2,9);o.B('polished_blackstone_brick_stairs[facing=south]',-6,3,10,6,3,10)
    o.B('red_nether_bricks',-3,4,13,3,13,14);o.B('gold_block',-3,4,12,-3,6,13);o.B('gold_block',3,4,12,3,6,13);o.B('crimson_planks',-2,4,12,2,5,12);o.B('gilded_blackstone',-1,8,13,1,11,13);o.B('glowstone',0,9,13,0,10,13)
    for x,h in((-3,16),(-1,15),(1,15),(3,16),(0,18)):o.B('polished_basalt',x,13,13,x,h,13);o.B('gold_block',x,h+1,13)
    for i in range(8):
        g=i*math.pi/4+.39;x,z=round(math.cos(g)*12),round(math.sin(g)*12);o.B('polished_basalt',x-1,1,z-1,x+1,1,z+1);o.B('polished_basalt',x,2,z,x,11,z);o.B('polished_blackstone_bricks',x-1,12,z-1,x+1,12,z+1);o.B('netherrack',x,13,z);o.B('fire',x,14,z);o.B('chain',x-round(math.cos(g)),8,z-round(math.sin(g)),x-round(math.cos(g)),11,z-round(math.sin(g)))
    o.mancha('wither_skeleton_skull[rotation=0]',1,11,7,rmin=9)
@lugar_('devorador','soberano','',19,0,[0,3,0],'end_stone')
def _(o):
    o.limpa(19,21);o.disco('end_stone',-3,9);o.disco('end_stone',-2,13);o.disco('end_stone',-1,17);o.disco('end_stone_bricks',0,19);o.mancha('end_stone',0,18,60);o.anel('obsidian',0,16);o.anel('crying_obsidian',0,11);o.disco('black_concrete',0,8);o.mancha('white_stained_glass',0,8,12);o.mancha('sea_lantern',0,8,9)
    for i in range(10):# estrela no chão
        g=i*math.pi/5-1.571
        for d in range(3,11 if i%2==0 else 6):o.B('purpur_block',round(math.cos(g)*d),0,round(math.sin(g)*d))
    escadaria(o,'purpur_block','purpur_stairs',3,1);escadaria(o,'obsidian','purpur_stairs',2,2)
    # costelas curvas em volta, como uma boca se fechando
    for i in range(10):
        g=i*math.pi/5
        for y in range(1,19):
            d=17-(max(0,y-6)**2)*.055;x,z=round(math.cos(g)*d),round(math.sin(g)*d);b='bone_block' if y>14 else 'purpur_pillar' if y%5==0 else 'end_stone_bricks';o.B(b,x,y,z,x+(1 if y<8 else 0),y,z+(1 if y<8 else 0))
        o.B('end_rod[facing=down]',x,18,z) if 0 else None;x,z=round(math.cos(g+.314)*14),round(math.sin(g+.314)*14);o.B('crying_obsidian',x,1,z,x,2,z);o.B('soul_lantern',x,3,z)
@lugar_('forjador','colosso','',21,0,[0,2,-2],'deepslate')
def _(o):
    o.limpa(21,24);o.disco('deepslate',-1,19);o.disco('deepslate_tiles',0,21);o.mancha('cracked_deepslate_tiles',0,20,70);o.anel('lava',0,16,2);o.disco('polished_deepslate',0,13);o.mancha('deepslate_bricks',0,13,60)
    # engrenagem de cobre no chão, com os dentes virados para a lava
    o.anel('waxed_copper_block',0,11);o.anel('waxed_cut_copper',0,10);o.anel('gold_block',0,5);o.anel('waxed_oxidized_copper',0,4)
    for i in range(16):
        g=i*math.pi/8
        for d in range(6,10) if i%2 else range(12,14):o.B('waxed_cut_copper' if i%2 else 'waxed_copper_block',round(math.cos(g)*d),0,round(math.sin(g)*d))
    for i in range(4):o.B('sea_lantern',(7,-7,0,0)[i],0,(0,0,7,-7)[i])
    for a,b,_f in CARD:o.B('polished_deepslate',a*15-(2 if a else 2),0,b*15-(2 if b else 2),a*15+2,0,b*15+2)
    # altar do selo
    o.B('polished_blackstone_bricks',-2,1,-4,2,1,0);o.B('gilded_blackstone',-1,1,-3,1,1,-1)
    for x in(-2,2):
        for z in(-4,0):o.B('lightning_rod[facing=up]',x,2,z)
    # bigorna gigante com a espada que nunca terminou
    o.B('polished_deepslate',-6,1,14,6,1,20);o.B('blackstone',-5,2,15,5,3,19);o.B('polished_basalt',-3,4,16,3,6,18);o.B('black_concrete',-7,7,14,7,9,20);o.B('gray_concrete',-7,10,14,7,10,20);o.B('black_concrete',-10,8,16,-8,10,18);o.B('gray_concrete',-12,9,17,-11,10,17);o.B('magma_block',-5,10,15,5,10,19)
    o.B('gold_block',-3,14,17,3,14,17);o.B('gold_block',-4,15,17);o.B('gold_block',4,15,17);o.B('iron_block',-1,11,17,1,13,17);o.B('shroomlight',0,11,17,0,13,17)
    o.B('dark_oak_log',0,15,17,0,18,17);o.B('gold_block',0,19,17);o.B('sea_lantern',0,20,17)
    for x in(-3,3):o.B('chain',x,15,17,x,24,17)
    for x in(-6,6):o.B('soul_lantern' if 0 else 'lantern',x,11,15);o.B('lantern',x,11,19)
    # duas fornalhas com chaminé
    for s in(-1,1):
        o.B('deepslate_bricks',s*16-3,1,-3,s*16+3,8,3);o.B('air',s*13,1,-1,s*15,4,1);o.B('lava',s*16,1,-1,s*17,2,1);o.B('iron_bars',s*14,1,-1,s*14,4,1);o.B('waxed_copper_block',s*13,5,-2,s*13,5,2);o.B('waxed_copper_block',s*13,1,-2,s*13,4,-2);o.B('waxed_copper_block',s*13,1,2,s*13,4,2)
        o.B('deepslate_tiles',s*16-2,9,-2,s*16+2,10,2);o.B('bricks',s*16-1,11,-1,s*16+1,20,1);o.B('polished_blackstone_bricks',s*16-1,21,-1,s*16+1,21,1);o.B('campfire[lit=true]',s*16,22,0);o.B('waxed_copper_block',s*16-1,15,-1,s*16+1,15,1)
    # pilares com espadas de luz e correntes
    for i in range(8):
        g=i*math.pi/4+.393;x,z=round(math.cos(g)*18),round(math.sin(g)*18)
        o.B('polished_deepslate',x-1,1,z-1,x+1,1,z+1);o.B('deepslate_bricks',x,2,z,x,10,z);o.B('chiseled_deepslate',x,6,z);o.B('waxed_copper_block',x-1,11,z-1,x+1,11,z+1);o.B('lodestone' if i%2 else 'netherite_block' if 0 else 'chiseled_deepslate',x,12,z);o.B('end_rod[facing=up]',x,13,z);a,c=round(math.cos(g)*17),round(math.sin(g)*17);o.B('chain',a,8,c,a,10,c);o.B('lantern[hanging=true]',a,7,c)
    for x,z in((-8,6),(8,6),(-9,-7),(9,-7)):o.B('anvil[facing=north]',x,1,z);o.B('smithing_table',x+(1 if x<0 else -1),1,z)
    o.B('water_cauldron[level=3]',-6,1,9);o.B('lava_cauldron',6,1,9);o.B('blast_furnace[facing=north,lit=true]',-4,1,11);o.B('blast_furnace[facing=north,lit=true]',4,1,11)
# ---------- vilas: construções novas ----------
def _cama2(o,x,z):o.cama(x,z)
def taverna(k):
    o=Obra(k,6);o.casa(6,5,alto=4);o.B('{t}',-5,0,-4,5,0,4)
    for x in(-4,-1,2):o.B('barrel[facing=up]',x,1,4)
    o.B('{s}[type=top]',-5,1,2,2,1,2);o.B('barrel[facing=south]',4,1,4,5,2,4);o.B('smoker[facing=north]',5,1,2);o.B('furnace[facing=north]',5,1,3)
    for x,z in((-4,-2),(0,-2),(4,-2)):o.B('{c}',x,1,z);o.B('oak_pressure_plate',x,2,z);o.B('{e}[facing=west]',x-1,1,z);o.B('{e}[facing=east]',x+1,1,z)
    o.B('lantern[hanging=true]',-3,5,0);o.B('lantern[hanging=true]',3,5,0);o.B('red_carpet',-1,1,0,1,1,0);o.cama(-5,4) if 0 else None;o.baus=[[3,1,4]];return o,1
def templo(k):
    o=Obra(k,5);o.casa(5,5,alto=5,parede='{p}',canto='{p}',janela='light_blue_stained_glass_pane')
    for z in(-2,0):o.B('{e}[facing=north]',-3,1,z,-1,1,z);o.B('{e}[facing=north]',1,1,z,3,1,z)
    o.B('quartz_block',-1,1,4,1,1,4);o.B('brewing_stand',0,2,4);o.B('candle[candles=3,lit=true]',-1,2,4);o.B('candle[candles=3,lit=true]',1,2,4);o.B('gold_block',0,4,5);o.B('gold_block',0,3,5);o.B('yellow_carpet',0,1,-4,0,1,3);o.cama(3,4)
    o.B('{p}',-1,11,-5,1,13,-3) if 0 else None;o.baus=[[-3,1,4]];return o,1
def ferreiro(k):
    o=Obra(k,5);o.casa(3,4,parede='{p}',canto='{p}')
    o.B('blast_furnace[facing=south]',-2,1,3);o.B('smithing_table',0,1,3);o.B('grindstone[face=floor,facing=north]',2,1,1);o.cama(2,3)
    # forja aberta ao lado
    o.B('{p}',4,0,-3,5,0,3);o.B('air',4,1,-3,5,5,3)
    for z in(-3,3):o.B('{c}',5,1,z,5,3,z)
    o.B('{s}',4,4,-3,5,4,3);o.B('lava_cauldron',5,1,0);o.B('anvil[facing=north]',4,1,-2);o.B('water_cauldron[level=3]',4,1,2);o.baus=[[-2,1,1]];return o,2
def biblioteca(k):
    o=Obra(k,5);o.casa(5,4,alto=4);o.B('bookshelf',-4,1,3,4,3,3);o.B('air',-1,1,3,1,1,3);o.B('lectern[facing=north]',0,1,3);o.B('bookshelf',-4,1,-1,-4,2,2);o.B('cartography_table',4,1,1);o.B('{c}',2,1,-1);o.B('oak_pressure_plate',2,2,-1);o.B('blue_carpet',-2,1,0,1,1,1);o.cama(-2,-2+0) if 0 else None
    o.cama(4,-2);o.baus=[[-4,1,-3]];return o,2
def curral(k):
    o=Obra(k,6);o.B('air',-6,1,-6,6,7,6);o.B('grass_block' if k['g']!='sand' else 'coarse_dirt',-6,0,-6,6,0,6);o.B('{c}',-6,1,-6,6,1,6);o.B('air',-5,1,-5,5,1,5);o.B('oak_fence_gate[facing=north]',0,1,-6)
    for x in(1,5):
        for z in(1,5):o.B('{c}',x,1,z,x,3,z)
    o.B('{s}',0,4,0,6,4,6);o.B('hay_block',5,1,4);o.B('hay_block',4,1,5,5,1,5);o.B('hay_block',5,2,5);o.B('water_cauldron[level=3]',-5,1,5);o.B('loom[facing=north]',2,1,5);o.B('lantern[hanging=true]',3,3,3);return o,0
def mercado(k):
    o=Obra(k,6);o.B('air',-6,1,-6,6,7,6);o.B('{p}',-5,0,-5,5,0,5)
    for x,z,a,b in((-4,-3,'red_wool','white_wool'),(3,-3,'yellow_wool','white_wool'),(-4,3,'blue_wool','white_wool'),(3,3,'green_wool','white_wool')):
        for i,j in((-1,-1),(2,-1),(-1,1),(2,1)):o.B('{c}',x+i,1,z+j,x+i,2,z+j)
        for i in range(-1,3):o.B(a if i%2 else b,x+i,3,z-1,x+i,3,z+1)
        o.B('barrel[facing=up]',x,1,z);o.B('{t}',x+1,1,z);o.B(f'potted_{"poppy" if z<0 else "cactus"}',x+1,2,z)
    o.B('stonecutter[facing=north]',-1,1,4);o.B('fletching_table',0,1,4);o.B('composter',5,1,0);o.B('melon',-5,1,0);o.B('pumpkin',-5,1,1);o.B('lantern',0,1,0);o.baus=[[4,1,3]] if 0 else [];return o,2
def casa3(k):
    o=Obra(k,4);o.casa(4,4,alto=6);o.B('{t}',-3,4,-3,3,4,3);o.B('air',2,4,2,2,4,2);o.B('ladder[facing=north]',2,1,2,2,4,2);o.B('{t}',2,1,3,2,4,3)
    o.B('glass_pane',-2,5,-4);o.B('glass_pane',2,5,-4);o.B('glass_pane',-2,5,4);o.cama(-3,3);o.B('{b}[part=foot,facing=south]',-3,5,2);o.B('{b}[part=head,facing=south]',-3,5,3);o.B('{b}[part=foot,facing=south]',0,5,2);o.B('{b}[part=head,facing=south]',0,5,3)
    o.B('crafting_table',3,1,-2);o.B('furnace[facing=west]',3,1,-1);o.B('bookshelf',-3,1,-2);o.B('{c}',0,1,0);o.B('oak_pressure_plate',0,2,0);o.B('potted_fern',3,5,-3)
    # sacada
    o.B('{t}',-1,4,-5,1,4,-5);o.B('air',0,5,-4,0,6,-4);o.B('{c}',-1,5,-5,1,5,-5);o.baus=[[0,1,3]];return o,3
def moinho_(k):
    o=Obra(k,4);o.B('air',-5,1,-5,5,16,5);o.B('{p}',-3,0,-3,3,0,3);o.B('{p}',-3,1,-3,3,3,3);o.B('{t}',-3,4,-3,3,9,3);o.B('air',-2,1,-2,2,9,2)
    for x in(-3,3):
        for z in(-3,3):o.B('{l}',x,1,z,x,9,z)
    for i in range(4):o.B('{e}[facing=south]',-4+i,10+i,-4+i,4-i,10+i,-4+i);o.B('{e}[facing=north]',-4+i,10+i,4-i,4-i,10+i,4-i);o.B('{e}[facing=east]',-4+i,10+i,-3+i,-4+i,10+i,3-i);o.B('{e}[facing=west]',4-i,10+i,-3+i,4-i,10+i,3-i);o.B('{t}',-3+i,10+i,-3+i,3-i,10+i,3-i) if i<3 else None
    o.B('{s}',0,14,0);o.B('{l}',0,8,-4)
    for d in range(1,5):
        for a,b in((1,1),(1,-1),(-1,1),(-1,-1)):o.B('white_wool' if d>1 else '{c}',a*d,8+b*d,-4)
        for a,b in((1,1),(-1,-1)):o.B('{c}',a*d,8+b*d-(1 if b>0 else -1),-4) if d>1 else None
    o.porta(0,-3);o.B('hay_block',-2,1,1,-2,2,2);o.B('hay_block',2,1,2);o.B('composter',2,1,0);o.B('barrel[facing=up]',1,1,2);o.cama(0,2);o.B('lantern[hanging=true]',0,9,0);o.baus=[[2,1,-2]];return o,1
def vigia_(k):
    o=Obra(k,3);H=11;o.B('air',-3,1,-3,3,H+6,3);o.B('{p}',-2,0,-2,2,0,2);o.B('{p}',-2,1,-2,2,2,2);o.B('air',-1,1,-1,1,2,1)
    for x in(-2,2):
        for z in(-2,2):o.B('{l}',x,1,z,x,H,z)
    o.B('{t}',-2,3,-2,2,H-1,2);o.B('air',-1,3,-1,1,H-1,1);o.B('{t}',-3,H,-3,3,H,3);o.B('air',1,H,1);o.B('ladder[facing=north]',1,1,1,1,H,1);o.B('{t}',1,1,2,1,H-1,2)
    o.B('{c}',-3,H+1,-3,3,H+1,-3);o.B('{c}',-3,H+1,3,3,H+1,3);o.B('{c}',-3,H+1,-2,-3,H+1,2);o.B('{c}',3,H+1,-2,3,H+1,2)
    for x in(-3,3):
        for z in(-3,3):o.B('{c}',x,H+1,z,x,H+3,z)
    o.B('{s}',-3,H+4,-3,3,H+4,3);o.B('{s}',-1,H+5,-1,1,H+5,1);o.B('lantern[hanging=true]',0,H+3,0);o.B('air',0,1,-2,0,2,-2);o.B('glass_pane',0,6,-2);o.B('glass_pane',-2,6,0);o.B('wall_torch[facing=north]',1,3,-3);return o,0
def poco_(k):
    o=Obra(k,3);o.B('air',-3,1,-3,3,6,3);o.B('{p}',-2,0,-2,2,0,2);o.B('{p}',-1,-6,-1,1,1,1);o.B('water',0,-5,0,0,0,0);o.B('air',0,1,0)
    for x in(-1,1):
        for z in(-1,1):o.B('{c}',x,2,z,x,3,z)
    o.B('{s}',-2,4,-2,2,4,2);o.B('{t}',-1,4,-1,1,4,1);o.B('{s}',0,5,0);o.B('chain',0,2,0,0,3,0);o.B('potted_poppy',2,1,2);return o,0
def portao(k):
    o=Obra(k,4)
    for x in(-3,3):
        o.B('{p}',x-1,-3,-1,x+1,4,1);o.B('{l}',x,5,0,x,6,0);o.B('{c}',x-1,5,-1,x-1,5,1);o.B('{c}',x+1,5,-1,x+1,5,1);o.B('lantern',x,7,0);o.B('wall_torch[facing=north]',x,3,-2);o.B('wall_torch[facing=south]',x,3,2)
    o.B('air',-1,1,-1,1,4,1);o.B('{l}'+('[axis=x]' if k['l'].endswith('_log') else ''),-2,5,0,2,5,0);o.B('{s}',-2,6,0,2,6,0);o.B('chain',0,4,0);o.B('lantern[hanging=true]',0,3,0);o.B('gold_block',0,6,0);return o,0
NOVAS=dict(taverna=taverna,templo=templo,ferreiro=ferreiro,biblioteca=biblioteca,curral=curral,mercado=mercado,casa3=casa3,moinho=moinho_,vigia=vigia_,poco=poco_,portao=portao)
ESTILO21={
 'taiga':dict(t='spruce_planks',l='spruce_log',e='dark_oak_stairs',s='dark_oak_slab',p='cobblestone',q='cobblestone_stairs',c='spruce_fence',d='spruce_door',g='podzol',b='green_bed',f='fern',a='cobblestone'),
 'pantano':dict(t='mangrove_planks',l='mangrove_log',e='mud_brick_stairs',s='mud_brick_slab',p='mud_bricks',q='mud_brick_stairs',c='mangrove_fence',d='mangrove_door',g='grass_block',b='lime_bed',f='blue_orchid',a='packed_mud'),
 'selva':dict(t='jungle_planks',l='jungle_log',e='bamboo_stairs',s='bamboo_slab',p='mossy_stone_bricks',q='mossy_stone_brick_stairs',c='bamboo_fence',d='bamboo_door',g='grass_block',b='orange_bed',f='fern',a='mossy_cobblestone'),
 'cerejeira':dict(t='cherry_planks',l='cherry_log',e='dark_oak_stairs',s='dark_oak_slab',p='white_terracotta',q='smooth_quartz_stairs',c='cherry_fence',d='cherry_door',g='grass_block',b='pink_bed',f='pink_tulip',a='stone_bricks')}
