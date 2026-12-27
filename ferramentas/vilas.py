# Vila das Lâminas: construções, blocos de trabalho, roupas dos aldeões e textos; usado por estruturas.py
import random as _r
ESTILO={ # tábua, tronco, telhado (escada e laje), pedra, escada de pedra, cerca, porta, chão, cama, enfeite, alicerce
 'planicie':dict(t='oak_planks',l='oak_log',e='dark_oak_stairs',s='dark_oak_slab',p='stone_bricks',q='stone_brick_stairs',c='oak_fence',d='oak_door',g='grass_block',b='red_bed',f='poppy',a='cobblestone'),
 'neve':dict(t='spruce_planks',l='spruce_log',e='deepslate_tile_stairs',s='deepslate_tile_slab',p='polished_andesite',q='polished_andesite_stairs',c='spruce_fence',d='spruce_door',g='snow_block',b='light_blue_bed',f='air',a='cobblestone'),
 'deserto':dict(t='cut_sandstone',l='chiseled_sandstone',e='acacia_stairs',s='acacia_slab',p='smooth_sandstone',q='smooth_sandstone_stairs',c='acacia_fence',d='acacia_door',g='sand',b='orange_bed',f='dead_bush',a='sandstone'),
 'savana':dict(t='orange_terracotta',l='acacia_log',e='mangrove_stairs',s='mangrove_slab',p='mud_bricks',q='mud_brick_stairs',c='acacia_fence',d='acacia_door',g='grass_block',b='yellow_bed',f='orange_tulip',a='packed_mud')}
class Obra:
    def __init__(s,k,r):s.k=k;s.r=r;s.bl=[];s.ops=[];s.baus=[];s.h=0
    def B(s,b,x,y,z,X=None,Y=None,Z=None):
        X,Y,Z=(x if X is None else X),(y if Y is None else Y),(z if Z is None else Z)
        m=re.match(r'\{(\w)\}(.*)',b);b=s.k[m.group(1)]+m.group(2) if m else b
        if b=='dead_bush' and y==1:pass
        if b not in s.bl:s.bl.append(b)
        s.ops+=[s.bl.index(b),min(x,X),min(y,Y),min(z,Z),max(x,X),max(y,Y),max(z,Z)];s.h=max(s.h,y,Y)
    def porta(s,x,z):
        for y,h in((1,'lower'),(2,'upper')):s.B('{d}'+f'[half={h},facing=south,hinge=left]',x,y,z)
    def cama(s,x,z):# pé em z-1, cabeça em z (para o fundo)
        s.B('{b}[part=foot,facing=south]',x,1,z-1);s.B('{b}[part=head,facing=south]',x,1,z)
    def casa(s,w,d,alto=3,parede='{t}',canto='{l}',base='{p}',janela='glass_pane'):
        # frente para o norte (z negativo), telhado de duas águas com a cumeeira em x
        s.B('air',-w-1,1,-d-1,w+1,alto+d+4,d+1);s.B(base,-w,0,-d,w,0,d);s.B('{t}',-w+1,0,-d+1,w-1,0,d-1)
        s.B(base,-w,1,-d,w,1,d);s.B(parede,-w,2,-d,w,alto,d);s.B('air',-w+1,1,-d+1,w-1,alto,d-1)
        for x in(-w,w):
            for z in(-d,d):s.B(canto,x,1,z,x,alto,z)
        for x in(-w+2,w-2):s.B(janela,x,2,-d);s.B(janela,x,2,d)
        for x in(-w,w):s.B(janela,x,2,0);s.B(janela,x,2,1)
        for k in range(d+1):
            y=alto+1+k
            if k<=d-1 or True:
                s.B(parede,-w,y,-d+k,w,y,d-k)
                if k<d+1 and y>alto:s.B('air',-w+1,y,-d+k,w-1,y,d-k)
            s.B('{e}[facing=south]',-w-1,y,-d-1+k,w+1,y,-d-1+k);s.B('{e}[facing=north]',-w-1,y,d+1-k,w+1,y,d+1-k)
        s.B('{s}',-w-1,alto+2+d,0,w+1,alto+2+d,0);s.B(canto+('[axis=x]' if canto=='{l}' and s.k['l'].endswith('_log') else ''),-w,alto+1+d,0,w,alto+1+d,0)
        s.B(janela,-w,alto+2,0);s.B(janela,w,alto+2,0)
        s.porta(0,-d);s.B('{q}[facing=south]',0,0,-d-1)
        s.B('lantern[hanging=true]',0,alto+d,0);s.B('wall_torch[facing=north]',-1,3,-d-1);s.B('wall_torch[facing=north]',1,3,-d-1)
def praca(k):
    o=Obra(k,9)
    for z in range(-8,9):
        w=int((70-z*z)**.5) if z*z<=70 else 0
        o.B('air',-w,1,z,w,17,z);o.B('{p}',-w,0,z,w,0,z)
        w2=int((40-z*z)**.5) if z*z<=40 else -1
        if w2>=0:o.B('polished_andesite' if k['p']!='polished_andesite' else 'polished_deepslate',-w2,0,z,w2,0,z)
    o.B('{p}',-3,1,-3,3,1,3);o.B('polished_blackstone',-2,2,-2,2,2,2)
    for x,z,f in((0,-4,'south'),(0,4,'north'),(-4,0,'east'),(4,0,'west')):o.B('{q}'+f'[facing={f}]',x-(3 if f in('south','north') else 0),1,z-(3 if f in('east','west') else 0),x+(3 if f in('south','north') else 0),1,z+(3 if f in('east','west') else 0))
    for x,z,f in((0,-3,'south'),(0,3,'north'),(-3,0,'east'),(3,0,'west')):o.B('polished_blackstone_stairs'+f'[facing={f}]',x-(2 if f in('south','north') else 0),2,z-(2 if f in('east','west') else 0),x+(2 if f in('south','north') else 0),2,z+(2 if f in('east','west') else 0))
    # a grande espada fincada: ponta embaixo, guarda dourada e cabo
    o.B('quartz_block',-1,3,0,1,10,0);o.B('sea_lantern',0,4,0,0,9,0);o.B('quartz_stairs[facing=east,half=top]',-1,3,0);o.B('quartz_stairs[facing=west,half=top]',1,3,0)
    o.B('gold_block',-3,11,0,3,11,0);o.B('gold_block',-3,10,0);o.B('gold_block',3,10,0);o.B('red_nether_bricks',0,12,0,0,14,0);o.B('gold_block',0,15,0);o.B('amethyst_block',0,11,0)
    o.B('amethyst_cluster[facing=up]',0,16,0)
    for x in(-6,6):
        for z in(-6,6):
            if x*x+z*z>70:x_,z_=(5 if x>0 else -5),(5 if z>0 else -5)
            o.B('{c}',x_,1,z_,x_,3,z_);o.B('lantern',x_,4,z_)
    o.B('bell[attachment=floor,facing=north]',5,1,-3)
    return o,0
def forja(k):
    o=Obra(k,4);o.casa(4,4,parede='{p}',base='polished_blackstone')
    o.B('swordmasters:bancada_fusao',3,1,2);o.B('anvil[facing=north]',1,1,0);o.B('lava_cauldron',-3,1,0);o.B('polished_blackstone_wall',-3,3,0,-3,7,0) if 0 else None
    o.B('bricks',-3,1,1,-3,3,2);o.B('campfire[lit=true]',-3,1,-1) if 0 else None
    o.B('stone_brick_wall',3,1,-2);o.cama(-1,3);o.baus=[[2,1,3]];o.B('crafting_table',3,1,-1)
    return o,1
def torre(k):
    o=Obra(k,3);H=9
    o.B('air',-4,1,-4,4,H+7,4);o.B('{p}',-3,0,-3,3,0,3);o.B('{p}',-3,1,-3,3,H,3);o.B('air',-2,1,-2,2,H,2)
    for x in(-3,3):
        for z in(-3,3):o.B('purpur_pillar',x,1,z,x,H,z)
    o.B('{t}',-2,5,-2,2,5,2);o.B('air',2,5,2);o.B('ladder[facing=north]',2,1,2,2,5,2)
    for y in(3,7):
        for a,b in((-3,0),(3,0),(0,3),(0,-3)):o.B('purple_stained_glass_pane',a,y,b)
    for i in range(5):
        r=4-i;y=H+1+i
        if r<=0:break
        o.B('purpur_block',-r,y,-r,r,y,r);o.B('air',-r+1,y,-r+1,r-1,y,r-1) if r>1 else None
        for f,x,z,X,Z in(('south',-r,-r,r,-r),('north',-r,r,r,r),('east',-r,-r+1,-r,r-1),('west',r,-r+1,r,r-1)):o.B(f'purpur_stairs[facing={f}]',x,y,z,X,y,Z)
    o.B('purpur_block',0,H+5,0);o.B('amethyst_cluster[facing=up]',0,H+6,0);o.B('soul_lantern[hanging=true]',0,4,0);o.B('soul_lantern[hanging=true]',0,H+3,0)
    o.porta(0,-3);o.B('{q}[facing=south]',0,0,-4)
    o.B('swordmasters:mesa_arcana',-2,1,0);o.B('bookshelf',-2,1,-2,-2,3,-2);o.B('bookshelf',2,1,-2,2,2,-2);o.cama(-1,2) ;o.B('bookshelf',-2,6,2,1,7,2);o.B('brewing_stand',-2,6,-2) if 0 else None;o.B('purple_carpet',0,1,0);o.baus=[[-2,6,0]]
    return o,1
def caca(k):
    o=Obra(k,4);o.casa(4,3,parede='{l}',canto='{l}')
    o.B('swordmasters:quadro_caca',-3,1,1);o.cama(2,2);o.B('hay_block',-3,1,-1);o.B('skeleton_skull[rotation=0]',-3,2,-1);o.B('crafting_table',3,1,-1);o.baus=[[0,1,2]]
    return o,1
def joia(k):
    o=Obra(k,3);o.casa(3,3,parede='{t}',janela='yellow_stained_glass_pane')
    o.B('swordmasters:lapidadora',-2,1,1);o.cama(1,2);o.B('amethyst_block',-2,1,-1);o.B('amethyst_cluster[facing=up]',-2,2,-1);o.B('gold_block',2,1,-1);o.B('flower_pot',2,2,-1);o.baus=[[-1,1,2]]
    return o,1
def casa1(k):
    o=Obra(k,4);o.casa(4,3);o.cama(-3,2);o.cama(3,2);o.B('{c}',-2,1,-1);o.B('oak_pressure_plate',-2,2,-1);o.B('bookshelf',0,1,2);o.B('potted_fern',0,2,2);o.B('crafting_table',3,1,-1)
    return o,2
def casa2(k):
    o=Obra(k,3);o.casa(3,3);o.cama(-2,2);o.B('crafting_table',2,1,2);o.B('potted_red_tulip',2,2,2);o.B('{c}',2,1,-1);o.B('oak_pressure_plate',2,2,-1)
    return o,1
def horta(k):
    o=Obra(k,4);o.B('air',-4,1,-4,4,6,4);o.B('{l}',-4,0,-4,4,0,4);o.B('farmland[moisture=7]',-3,0,-3,3,0,3);o.B('water',0,0,-3,0,0,3)
    for x,c in((-3,'wheat[age=7]'),(-2,'wheat[age=5]'),(-1,'carrots[age=7]'),(1,'potatoes[age=7]'),(2,'wheat[age=6]'),(3,'beetroots[age=3]')):o.B(c,x,1,-3,x,1,3)
    o.B('composter',-4,1,-4);o.B('{c}',4,1,4,4,2,4);o.B('lantern',4,3,4)
    return o,0
def poste(k):
    o=Obra(k,1);o.B('air',-1,1,-1,1,5,1);o.B('{p}',-1,0,-1,1,0,1);o.B('{c}',0,1,0,0,3,0);o.B('{c}',-1,3,0,1,3,0);o.B('lantern[hanging=true]',-1,2,0);o.B('lantern[hanging=true]',1,2,0)
    return o,0
PV=json.load(open(R+'plantas.json'));VILA_JA=set(ESTILO) # estes estilos já saem daqui
VILAS={}
for e,k in ESTILO.items():
    for n,f in dict(praca=praca,forja=forja,torre=torre,caca=caca,joia=joia,casa1=casa1,casa2=casa2,horta=horta,poste=poste).items():
        o,g=f(k);PV[f'vila_{e}_{n}']=dict(tipo='vila',raio=o.r,altura=o.h,base=k['a'],y=[0,0],monstros=0,bicho='',livre=True,baus=o.baus,ped=None,blocos=o.bl,ops=o.ops,gente=g)
json.dump(PV,open(R+'plantas.json','w'),separators=(',',':'))
BV=dict(planicie='plains sunflower_plains meadow flower_forest',neve='snowy_plains taiga snowy_taiga',deserto='desert',savana='savanna savanna_plateau')
for e in ESTILO:
    w(f'data/{M}/tags/worldgen/biome/tem_vila_{e}.json',{'values':['minecraft:'+x for x in BV[e].split()]})
    w(f'data/{M}/worldgen/structure/vila_{e}.json',{'type':f'{M}:vila','estilo':e,'biomes':f'#{M}:tem_vila_{e}','step':'surface_structures','spawn_overrides':{},'terrain_adaptation':'none'})
w(f'data/{M}/worldgen/structure_set/vila.json',{'structures':[{'structure':f'{M}:vila_{e}','weight':1} for e in ESTILO],'placement':{'type':'minecraft:random_spread','spacing':30,'separation':12,'salt':93482017,'exclusion_zone':{'other_set':'minecraft:villages','chunk_count':8}}})
w(f'data/{M}/tags/worldgen/structure/vila.json',{'values':[f'{M}:vila_{e}' for e in ESTILO]})
w('data/minecraft/tags/worldgen/structure/village.json',{'replace':False,'values':[f'{M}:vila_{e}' for e in ESTILO]})
def bv(*q):return [p_ for p_ in(pote(*x) for x in q) if p_]
w(f'data/{M}/loot_table/bau/vila_forja.json',{'type':'minecraft:chest','pools':bv(('iron_ingot',3,8,1),('gold_ingot',2,5,.7),('diamond',1,2,.35),('*gema_fogo',1,4,.6),('*gema_terra',2,6,.8),('*gema_raio',1,2,.3),('bread',2,5,.8),('obsidian',2,4,.4),('*moeda_alma',1,4,.6))})
w(f'data/{M}/loot_table/bau/vila_torre.json',{'type':'minecraft:chest','pools':bv(('lapis_lazuli',4,12,1),('amethyst_shard',2,7,.8),('experience_bottle',1,4,.6),('book',1,4,.7),('*elixir_mana',1,2,.6),('*gema_sombra',1,2,.3),('*gema_luz',1,2,.3),('*pergaminho_xp',1,1,.15),('*moeda_alma',1,4,.6))})
w(f'data/{M}/loot_table/bau/vila_caca.json',{'type':'minecraft:chest','pools':bv(('arrow',6,20,1),('leather',2,6,.8),('cooked_beef',2,5,.8),('bone',2,6,.7),('*elixir_vida',1,2,.6),('*laco_almas',1,1,.2),('*gema_veneno',1,3,.4),('*moeda_alma',1,4,.6))})
w(f'data/{M}/loot_table/bau/vila_joia.json',{'type':'minecraft:chest','pools':bv(('emerald',2,6,1),('gold_ingot',1,4,.7),('diamond',1,2,.3),('*gema_agua',2,5,.7),('*gema_vento',2,5,.7),('*gema_gelo',1,3,.5),('*gema_sangue',1,2,.3),('*moeda_alma',2,5,.7))})
# ---------- blocos de trabalho ----------
def tela(c):return Image.new('RGBA',(16,16),c)
def pinta(im,linhas,cores,x0=0,y0=0):
    for y,l in enumerate(linhas):
        for x,c in enumerate(l):
            if c in cores:im.putpixel((x+x0,y+y0),cores[c])
    return im
H=lambda s:tuple(int(s[i:i+2],16) for i in(0,2,4))+(255,)
def ruido(im,s,f=9):
    g=_r.Random(s)
    for y in range(16):
        for x in range(16):
            a=im.getpixel((x,y));d=g.choice((-f,-f//2,0,0,f//2,f));im.putpixel((x,y),tuple(max(0,min(255,v+d)) for v in a[:3])+(255,))
    return im
def tabuas(c,s):
    im=tela(H(c));b=tuple(int(v*.72) for v in H(c)[:3])+(255,);c2=tuple(min(255,int(v*1.12)) for v in H(c)[:3])+(255,)
    for y in(3,7,11,15):
        for x in range(16):im.putpixel((x,y),b)
    for y in(0,4,8,12):
        for x in range(16):im.putpixel((x,y),c2)
    for x,y in((5,0),(12,4),(3,8),(10,12)):
        for k in range(3):im.putpixel((x,y+k),b)
    return ruido(im,s,7)
def borda(im,c,d):
    for i in range(16):
        for p_ in((i,0),(0,i)):im.putpixel(p_,H(c))
        for p_ in((i,15),(15,i)):im.putpixel(p_,H(d))
    return im
def bl3(n,cima,lado,frente=None,baixo=None):
    for q,im in(('cima',cima),('lado',lado),('frente',frente or lado),('baixo',baixo or lado)):png(im,f'textures/block/{n}_{q}.png')
    t=lambda q:f'{M}:block/{n}_{q}'
    w(f'assets/{M}/models/block/{n}.json',{'parent':'minecraft:block/cube','textures':{'particle':t('lado'),'up':t('cima'),'down':t('baixo'),'north':t('frente'),'south':t('frente'),'east':t('lado'),'west':t('lado')}})
    w(f'assets/{M}/blockstates/{n}.json',{'variants':{'':{'model':f'{M}:block/{n}'}}});w(f'assets/{M}/models/item/{n}.json',{'parent':f'{M}:block/{n}'})
    w(f'data/{M}/loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'{M}:{n}'}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
# mesa arcana: tampo roxo com estrela de ouro
CR={'o':H('e8b83a'),'O':H('fff0a0'),'r':H('7a3fd0'),'R':H('b98aff'),'k':H('24133f'),'b':H('6f4a2c'),'B':H('93683f'),'d':H('4a2f1b'),'c':H('5fe0d0'),'C':H('c8fff6'),'v':H('c23a4a'),'w':H('e9e2cf'),'W':H('b8ad92'),'g':H('8b8f98'),'G':H('c4c9d2'),'D':H('565a63'),'y':H('54d06a'),'z':H('3b7fe0')}
ci=pinta(ruido(tela(H('3c2170')),1,8),['oooooooooooooooo','okkkkkkkkkkkkkko','ok............ko','ok.....o......ko','ok.....O......ko','ok....oOo.....ko','ok....oOo.....ko','ok.ooooOoooo..ko','ok..ooOCOoo...ko','ok....oOo.....ko','ok...oo.oo....ko','ok...o...o....ko','ok..R......R..ko','ok............ko','okkkkkkkkkkkkkko','oooooooooooooooo'],CR)
la=pinta(tabuas('5b3a24',2),['oooooooooooooooo','rRrrrRrrrRrrrRrr','rrrrrrrrrrrrrrrr','.r..o..rr..o..r.','................','.kkkkkk..kkkkkk.','.kvyzok..kwrvyk.','.kvyzok..kwrvyk.','.kvyzok..kwrvyk.','.kkkkkk..kkkkkk.','................','.kkkkkk..kkkkkk.','.kozrvk..kycwzk.','.kozrvk..kycwzk.','.kozrvk..kycwzk.','.kkkkkk..kkkkkk.'],CR)
bl3('mesa_arcana',ci,la,None,tabuas('4a2f1b',3))
# lapidadora: pedra com rebolo e gemas
ci=pinta(borda(ruido(tela(H('83868e')),4,9),'a9adb6','55585f'),['','','...DDDDDDDDDD...','..DGGGGGGGGGGD..','..DGggggggggGD..','..DGg.cc...gGD..','..DGgcCCc..gGD..','..DGgcCcc..gGD..','..DGg.cc.v.gGD..','..DGg...vv.gGD..','..DGg.o....gGD..','..DGggggggggGD..','..DGGGGGGGGGGD..','...DDDDDDDDDD...'],CR)
la=pinta(borda(ruido(tela(H('74777f')),5,9),'9a9ea7','4a4d54'),['','.oooooooooooooo.','.o............o.','.o.cc..vv..yy.o.','.ocCccvvvvyyyyo.','.occ..vv...yy.o.','.oooooooooooooo.','','.DDDDDDDDDDDDDD.','.DkkkkkkkkkkkkD.','.DkGGkkkkkkGGkD.','.DkkGGGGGGGGkkD.','.DkkkkkkkkkkkkD.','.DDDDDDDDDDDDDD.'],CR)
bl3('lapidadora',ci,la)
# quadro de caça: tábuas com cartazes
ci=tabuas('8a6238',6)
fr=pinta(borda(tabuas('8a6238',7),'5a3d20','3f2a15'),['','','..vwwwww.wwwvw..','..wwwwww.wwwww..','..wkkkkw.wkwkw..','..wkwkkw.wwkww..','..wkkkkw.wkwkw..','..wwkkww.wwwww..','..wwwwww.wvvvw..','..wvvvvw.wwwww..','..wwwwww........','.........wwvww..','..wvwww..wzzzw..','..wggggw.wzzww..','..wwwwww.wwwww..'],CR)
bl3('quadro_caca',ci,borda(tabuas('7a5530',8),'5a3d20','3f2a15'),fr)
for i in('mesa_arcana','lapidadora','quadro_caca'):novos.add(i)
for i,a,b in(('mesa_arcana','Mesa Arcana','Arcane Table'),('lapidadora','Lapidadora','Gem Cutter'),('quadro_caca','Quadro de Caça','Hunting Board')):pt[f'block.{M}.{i}'],en[f'block.{M}.{i}']=a,b
w('data/minecraft/tags/block/mineable/axe.json',{'values':[f'{M}:mesa_arcana',f'{M}:quadro_caca']})
def rc(i,pad,key):w(f'data/{M}/recipe/{i}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':pad,'key':key,'result':{'id':f'{M}:{i}','count':1}})
_v=lambda i:{'item':'minecraft:'+i}
rc('mesa_arcana',['AGA','TLT','T T'],{'A':_v('amethyst_shard'),'G':_v('gold_ingot'),'T':{'tag':'minecraft:planks'},'L':_v('lapis_block')})
rc('lapidadora',['IGI','SSS','S S'],{'I':_v('iron_ingot'),'G':_v('grindstone'),'S':_v('smooth_stone')})
rc('quadro_caca',['TPT','TIT','T T'],{'T':{'tag':'minecraft:planks'},'P':_v('paper'),'I':_v('iron_sword')})
for t_,l_ in dict(acquirable_job_site=['ferreiro_elemental','arcanista','cacador','joalheiro']).items():w(f'data/minecraft/tags/point_of_interest_type/{t_}.json',{'replace':False,'values':[f'{M}:{x}' for x in l_]})
# ---------- roupas ----------
def caixa(im,u,v,a,h,d,f):# f(face,x,y,larg,alt) -> cor ou None
    for q,X,Y,A_,B_ in(('cima',u+d,v,a,d),('baixo',u+d+a,v,a,d),('dir',u,v+d,d,h),('frente',u+d,v+d,a,h),('esq',u+d+a,v+d,d,h),('tras',u+2*d+a,v+d,a,h)):
        for y in range(B_):
            for x in range(A_):
                c=f(q,x,y,A_,B_)
                if c and 0<=X+x<64 and 0<=Y+y<64:im.putpixel((X+x,Y+y),c)
def tom(c,k):return tuple(max(0,min(255,int(v*k))) for v in H(c)[:3])+(255,)
def tecido(c,s):
    g=_r.Random(s);T_={}
    return lambda q,x,y,k=1:T_.setdefault((q,x,y),tom(c,k*g.choice((.9,.95,1,1,1.05,1.1))*(.88 if q in('dir','esq') else .8 if q=='tras' else 1)))
def roupa(n,manto,aba,detalhe,chapeu=None,rim=None,manga=None,avental=None):
    for z in('villager','zombie_villager'):
        im=Image.new('RGBA',(64,64));A=tecido(manto,n);S_=tecido(manga or manto,n+'m');C_=tecido(chapeu,n+'c') if chapeu else None;V=tecido(avental,n+'a') if avental else None
        def corpo(q,x,y,a,h):
            if q in('cima','baixo'):return A(q,x,y,.8)
            if y>=h-2:return H(aba)
            if q=='frente':
                r=detalhe(x,y,h)
                if r:return r
                if V and 1<=x<=6 and 3<=y<h-4:return V(q,x,y)
                if x in(3,4) and not V:return A(q,x,y,.72)
            if y==10:return H(aba)
            return A(q,x,y)
        caixa(im,0,38,8,20 if z=='villager' else 18,6,corpo);caixa(im,16,20,8,12,6,lambda q,x,y,a,h:A(q,x,y,.85))
        manga_=lambda q,x,y,a,h:H(aba) if y>=h-1 and q not in('cima','baixo') else S_(q,x,y)
        if z=='villager':caixa(im,44,22,4,8,4,manga_);caixa(im,40,38,8,4,4,lambda q,x,y,a,h:S_(q,x,y,.92))
        else:caixa(im,44,22,4,12,4,lambda q,x,y,a,h:None if y>8 else manga_(q,x,y,a,h))
        if C_:caixa(im,32,0,8,10,8,lambda q,x,y,a,h:None if q=='baixo' or q not in('cima',) and y>(3 if q=='frente' else 4) else H(aba) if q!='cima' and y==(3 if q=='frente' else 4) else C_(q,x,y))
        if rim:
            Rm=tecido(rim,n+'r');caixa(im,30,47,16,16,1,lambda q,x,y,a,h:None if q in('frente','tras') and (x-7.5)**2+(y-7.5)**2>62 else Rm('cima',x,y))
        png(im,f'textures/entity/{z}/profession/{n}.png')
        if C_:w(f'assets/{M}/textures/entity/{z}/profession/{n}.png.mcmeta',{'villager':{'hat':'full'}})
ouro,fogo_,gema,osso=H('f0c040'),H('ff7a2a'),H('4fe0d8'),H('e9e2cf')
roupa('ferreiro_elemental','4a4e58','2a2c33',lambda x,y,h:{(3,5):fogo_,(4,5):H('ffd060'),(3,6):H('ffd060'),(4,6):fogo_,(2,3):ouro,(5,3):ouro}.get((x,y)),chapeu='6b3a22',manga='8a5a34',avental='6b4226')
roupa('arcanista','5a2fa8','f0c040',lambda x,y,h:{(3,4):ouro,(4,4):ouro,(2,5):ouro,(5,5):ouro,(3,6):gema,(4,6):gema,(3,13):ouro,(4,13):ouro,(1,15):H('c9a8ff'),(6,16):H('c9a8ff')}.get((x,y)),chapeu='4a2490',rim='4a2490')
roupa('cacador','3f5a2c','5b3a22',lambda x,y,h:H('6b4527') if x-1==y//2 or x-2==y//2 and y<10 else osso if (x,y) in((5,12),(5,13),(6,12)) else None,chapeu='34491f',manga='6b4a2c')
roupa('joalheiro','1f7a78','f0c040',lambda x,y,h:osso if y<3 and 2<=x<=5 else {(3,4):H('e0405a'),(4,4):H('e0405a'),(3,5):H('ff8098'),(6,6):ouro,(5,7):ouro,(4,8):ouro}.get((x,y)),chapeu='8a2f4a',manga='ece6d6')
for i,a,b in(('ferreiro_elemental','Ferreiro Elemental','Elemental Smith'),('arcanista','Arcanista','Arcanist'),('cacador','Caçador','Hunter'),('joalheiro','Joalheiro','Jeweler')):pt[f'entity.minecraft.villager.{i}'],en[f'entity.minecraft.villager.{i}']=a,b
def tx3(k,a,b):pt[f'{M}.{k}'],en[f'{M}.{k}']=a,b
tx3('lugar.vila','Vila das Lâminas','Village of Blades')
tx3('lugar.vila.onde','Planícies, neve, deserto e savana. Quatro ofícios só dela: Ferreiro Elemental, Arcanista, Caçador e Joalheiro.','Plains, snow, desert and savanna. Four trades of its own: Elemental Smith, Arcanist, Hunter and Jeweler.')
for k,a,b in(('mesa.sem','Segure lápis-lazúli: cada um vira 40 de mana','Hold lapis lazuli: each one becomes 40 mana'),('mesa.cheia','Sua mana já está cheia','Your mana is already full'),('mesa.foi','+%s de mana','+%s mana'),
 ('lapida.sem','Segure 3 pedras elementais iguais para trocar por outra','Hold 3 equal elemental gems to trade for another'),('lapida.foi','A pedra virou %s','The gem became %s'),
 ('caca.nova','Caça do dia: %s, %s. Volte aqui para receber.','Hunt of the day: %s, %s. Come back to be paid.'),('caca.falta','Caça do dia: %s, faltam %s','Hunt of the day: %s, %s left'),('caca.pronta','Caça completa! Volte ao Quadro de Caça.','Hunt complete! Return to the Hunting Board.'),('caca.paga','Recompensa: %s moedas das almas e %s de XP','Reward: %s soul coins and %s XP'),('caca.amanha','Você já caçou hoje. Volte amanhã.','You already hunted today. Come back tomorrow.')):tx3('aviso.'+k,a,b)
print(len([k for k in PV if k.startswith('vila_')]),'construções de vila')
