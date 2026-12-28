# Minérios da 4.3: desenho próprio de cada um, em relevo sobre a pedra do jogo, com miolo que brilha, e cristais.
# Usado por porta.py depois de casas.py; a geração no mundo fica na segunda metade.
# Letras do desenho: d escuro e m médio (relevo baixo); l claro, w brilho e x segunda cor (relevo alto); k contorno e c rachadura (rentes à pedra)
MINA=dict(
fogo=('3a0c08 b02a0c f0641a ffae3a fff0a8 ff5a2a',[['...l..','.l.wl.','.lwwl.','dmwwlm','dmllmm','.dmmd.'],['..l.','lwl.','mwlm','dmmd'],['l.','wl','mm']],3),
gelo=('1c4468 3c8cc8 66b8ec a8e2ff ffffff a8e0ff',[['....ww','...wlm','w.wlmd','lwlmd.','mlmd..','.md...'],['..w','wlm','lmd','md.'],['w','l','m']],0),
raio=('2a1e50 c07a10 f8b81c ffe14a fffbe0 8a6aff',[['....ww','...wl.','..wlll','...lm.','..wl..','.wl...','lm....'],['..wl','.wl.','wlll','.lm.','lm..'],['wl','m.']],3),
agua=('0c2450 1454b4 2a8cf0 7cd0ff eaf9ff 48b0ff',[['...l..','..mlm.','.mllm.','mwllmm','mwlmmd','dmmmdd','.dddd.'],['.l.','mlm','wmd','dd.'],['wm','md']],0),
vento=('24484c 5ea8a4 86d4c6 b4f0e2 ffffff b8f0e4',[['.wwl..','w...l.','..wl.m','l.m..m','.l..m.','..mmd.'],['wwl.','...l','.llm','m...'],['wll']],0),
terra=('2a1c10 4c7a24 7cb83c b4e468 ecffb4 9ad850',[['.mll..','mlwll.','dmlllm','dmmlmm','.ddmmd'],['mll','dlm','ddm'],['lm','md']],0),
veneno=('14300c 2c8418 5ccc22 a8f84c f0ffb0 7ce830',[['.mll..','mwlmm.','mlmmd.','.mmd.w','.d...m','.d....','.m....'],['mwl','mmd','.d.','.m.'],['wm','md']],2),
luz=('6a4a10 d89a20 ffcf4a ffe98a ffffff ffd84a',[['...w...','...l...','..lwl..','wlwwwlw','..lwl..','...l...','...w...'],['..l..','.lwl.','lwwwl','.lwl.','..l..'],['.l.','lwl','.l.']],0),
sombra=('0c0614 2c1650 5a2ea0 a070f0 e6ccff 7a3ed8',[['..lwl.','.ml...','ml..w.','ml...l','dmm.ml','.dmmm.'],['.lw','m..','ml.','.mm'],['lm','d.']],2),
sangue=('2a0208 7a0a1a c81c32 f45a62 ffc4c0 e02840',[['..l...','.lwl..','.mllm.','dmmlmd','dmmmd.','.dmd..','..d...'],['.l.','lwm','dmd','.d.'],['l','m']],4),
astral=('1c2058 4a52c0 6a78ff a4b2ff ffffff 7a86ff',[['..w..','..l..','wlwlw','..l..','..w..'],['.w.','wlw','.w.'],['w']],5),
vazio=('02080c 063a3e 0e8a88 48e4d4 d8fff6 20b8ac',[['.mll..','m.kkl.','mkkkkl','dkkkkm','.dkkm.','..ddm.'],['.ll.','mkkl','dkkm','.dm.'],['lm','kd']],2),
caos=('22062e 8a1ec0 e040ff ff9cf4 ffffff 4a6cff',[['l...w.','ml.wl.','.mwlx.','..xxl.','.xwl.m','xl...m'],['w.x','lxl','x.m'],['wx']],3),
cinzanio=(None,[['mlllw.','dmmmlm','.ddmmd'],['mlw','dmm'],['lm']],0),
verdanio=(None,[['.lww.','lwlmm','lllmd','mlmmd','.mdd.'],['.l.','lwm','lmd','.d.'],['l','m']],0),
azuranio=(None,[['lwl...','mllmww','mmdlwl','dd.mlm','...dmd'],['lw','ml','dm'],['lm']],0),
violanio=(None,[['..w...','.lwm.w','.lmmwl','.lmdlm','lmmdlm','dmd.md'],['.w','lm','lm','md'],['w','m']],0),
douranio=(None,[['.lwl..','lwwlm.','mllmmd','.mmdd.'],['.wl','lmm','mdd'],['wl','md']],0),
rubranio=(None,[['lw.lw.','lwllmm','mllmmd','.mmmd.','..md..'],['l.w','lmm','.md'],['l','d']],0),
reinita=('2a1850 5a2ab0 8a4af0 c89aff f8f0ff a06aff',[['....w','...wl','..wlm','m.lm.','.mmd.','md.m.'],['..w','.lm','md.'],['w','l']],0))
ELEM=list(MINA)[:13]
for i,m_ in enumerate(MET):MINA[m_]=(' '.join(PAL[i])+' '+PAL[i][3],*MINA[m_][1:])
ALT={'d':1,'m':1,'l':2,'w':2,'x':2}
def veia(n,qual):
    """um lado do minério: um grupo grande, alguns menores e migalhas, sem repetir a posição"""
    pal,E_,rach=MINA[n];r=random.Random(f'{n}{qual}');t=[['.']*16 for _ in range(16)];usa=[]
    ordem=(((0,1,1,2,2),(1,1,0,2),(0,1,2,2,2)) if n not in('astral','luz') else ((0,1,2,2,2),(1,1,2,2),(0,1,2,2)))[qual]
    for q in ordem:
        e=[list(l) for l in E_[q]];
        if r.random()<.5 and n not in('raio','luz','astral','rubranio'):e=[l[::-1] for l in e]
        h,w_=len(e),max(map(len,e));melhor=None;alvo=r.uniform(1.6,4)
        for _ in range(120):
            x,y=r.randint(0,16-w_),r.randint(0,16-h);f=min([math.hypot(x+w_/2-a,y+h/2-b)-(max(w_,h)+c)/2 for a,b,c in usa] or [9])
            livre=all(t[y+j][x+i]=='.' for j in range(h) for i in range(len(e[j])))
            if livre and f>.6 and (melhor is None or abs(f-alvo)<melhor[0]):melhor=(abs(f-alvo),x,y)
        if not melhor:continue
        _,x,y=melhor;usa.append((x+w_/2,y+h/2,max(w_,h)))
        for j,l in enumerate(e):
            for i,c in enumerate(l):
                if c!='.':t[y+j][x+i]=c
    # rachaduras que saem dos grupos
    for k in range(rach):
        x,y,_=usa[k%len(usa)];g=r.random()*6.28;x+=math.cos(g)*2.5;y+=math.sin(g)*2.5
        if n=='astral' and len(usa)>1: # liga as estrelas, como constelação
            a,b=usa[k%len(usa)],usa[(k+1)%len(usa)];m=int(max(abs(a[0]-b[0]),abs(a[1]-b[1])))
            pts=[(a[0]+(b[0]-a[0])*i/m,a[1]+(b[1]-a[1])*i/m) for i in range(m) if i%2 or m<4]
        else:
            pts=[]
            for _ in range(r.randint(4,7)):pts.append((x,y));x+=math.cos(g);y+=math.sin(g);g+=r.uniform(-.8,.8)
        for x,y in pts:
            if 0<=x<16 and 0<=y<16 and t[int(y)][int(x)]=='.':t[int(y)][int(x)]='c'
    # sombra embaixo e à direita, como nos minérios novos do jogo
    s=[l[:] for l in t]
    for y in range(16):
        for x in range(16):
            if t[y][x]=='.' and any(0<=x-i<16 and 0<=y-j<16 and t[y-j][x-i] in ALT for i,j in((1,0),(0,1),(1,1))):s[y][x]='k'
    return s
_px={}
def veia_img(n,t):
    p=[_rgb(c) for c in MINA[n][0].split()];o=np.zeros((16,16,4),np.uint8);r=random.Random(n)
    for y in range(16):
        for x in range(16):
            c=t[y][x]
            if c=='.':continue
            v=np.array(p['kdmlwx'.index(c)] if c!='c' else p[5] if n in('fogo','raio','caos','astral') else p[1],float);v=v*(1+r.uniform(-.05,.05)) if c!='w' else v
            o[y,x]=(*np.clip(v,0,255).astype(int),255)
    return o
def grupos(cond):
    """retângulos que cobrem os pixels marcados"""
    f=cond.copy();o=[]
    for y in range(16):
        for x in range(16):
            if not f[y,x]:continue
            x1=x
            while x1+1<16 and f[y,x1+1]:x1+=1
            y1=y
            while y1+1<16 and f[y1+1,x:x1+1].all():y1+=1
            f[y:y1+1,x:x1+1]=False;o.append((x,y,x1+1,y1+1))
    return o
BRILHA=set(ELEM)|{'reinita'}
FACES_=('north','south','west','east','up','down')
def _pos(face,x0,y0,x1,y1,h0,h1):
    """do desenho (x para a direita, y para baixo, h para fora) para o bloco"""
    if face=='north':return [16-x1,16-y1,-h1],[16-x0,16-y0,-h0]
    if face=='south':return [x0,16-y1,16+h0],[x1,16-y0,16+h1]
    if face=='west':return [-h1,16-y1,x0],[-h0,16-y0,x1]
    if face=='east':return [16+h0,16-y1,16-x1],[16+h1,16-y0,16-x0]
    if face=='up':return [x0,16+h0,y0],[x1,16+h1,y1]
    return [x0,-h1,16-y1],[x1,-h0,16-y0]
#            lado esquerdo, direito, de cima e de baixo do desenho em cada face do bloco
_LAD=dict(north=('east','west','up','down'),south=('west','east','up','down'),west=('north','south','up','down'),east=('south','north','up','down'),up=('west','east','north','south'),down=('west','east','south','north'))
def relevo(face,t,tex,brilha):
    a=np.array([[ALT.get(c,0) for c in l] for l in t]);ch=np.array([[c for c in l] for l in t]);el=[]
    H_={1:.55,2:1.15}
    def caixa(x0,y0,x1,y1,h,plano,luz):
        f,g=_pos(face,x0,y0,x1,y1,0,.02 if plano else h);cor=lambda uv,**k:{'uv':uv,'texture':tex,'cullface':face,**({'tintindex':7} if luz else {}),**k}
        F={face:cor([x0,y0,x1,y1])}
        if not plano:
            v=a[y0:y1,x0:x1][0,0];viz=lambda s:any((0 if not(0<=yy<16 and 0<=xx_<16) else a[yy,xx_])<v for yy,xx_ in s);r={'rotation':90} if face in('up','down') else {}
            L=_LAD[face]
            if viz([(y,x0-1) for y in range(y0,y1)]):F[L[0]]=cor([x0,y0,x0+1,y1],**r)
            if viz([(y,x1) for y in range(y0,y1)]):F[L[1]]=cor([x1-1,y0,x1,y1],**r)
            if viz([(y0-1,x) for x in range(x0,x1)]):F[L[2]]=cor([x0,y0,x1,y0+1])
            if viz([(y1,x) for x in range(x0,x1)]):F[L[3]]=cor([x0,y1-1,x1,y1])
        return {'from':[round(v,3) for v in f],'to':[round(v,3) for v in g],'faces':F}
    for q in grupos(ch=='k'):el.append(caixa(*q,0,True,False))
    for q in grupos(ch=='c'):el.append(caixa(*q,0,True,brilha))
    for v in(1,2):
        for q in grupos(a==v):el.append(caixa(*q,H_[v],False,brilha and v==2))
    return el
def modelos_minerio(n):
    T=[veia(n,q) for q in range(3)]
    for q in range(3):v_=veia_img(n,T[q]);v_[v_[...,3]==0]=(*_rgb(MINA[n][0].split()[2]),255);png(Image.fromarray(v_),f'textures/block/veia_{n}_{q}.png') # fundo cheio: de longe a cor não escurece
    for v,(o,) in enumerate((((0,1,2,1,0,2),),((2,0,1,2,1,0),))):
        el=[{'from':[0,0,0],'to':[16,16,16],'faces':{f:{'texture':'#topo' if f in('up','down') else '#lado','cullface':f} for f in FACES_}}]
        for f,q in zip(FACES_,o):el+=relevo(f,T[q],f'#v{q}',n in BRILHA)
        w(f'assets/{M}/models/block/veia_{n}_{"ab"[v]}.json',{'parent':'minecraft:block/block','textures':{f'v{q}':f'{M}:block/veia_{n}_{q}' for q in range(3)},'elements':el})
    return T
BASE_M=dict(pedra=('minecraft:block/stone',)*2,ardosia=('minecraft:block/deepslate','minecraft:block/deepslate_top'),nether=('minecraft:block/netherrack',)*2,fim=('minecraft:block/end_stone',)*2,partida=(f'{M}:block/rocha_partida',)*2)
_bimg=PEDRA_LIMPA
def cada_minerio():
    for n in MINA:
        T=modelos_minerio(n)
        bases=[('nether','')] if n in('caos','violanio') else [('fim','')] if n in('astral','vazio','douranio','rubranio') else [('partida','')] if n=='reinita' else [('pedra',''),('ardosia','_profundo')]
        for b,suf in bases:
            i=f'minerio_{n}{suf}';fundo=_bimg[b] if b!='partida' else np.asarray(Image.open(AS+'textures/block/rocha_partida.png').convert('RGB'))
            m=veia_img(n,T[0]);o=np.dstack([np.where(m[...,3:]>0,m[...,:3],fundo),np.full((16,16),255)]).astype(np.uint8);png(Image.fromarray(o),f'textures/block/{i}.png')
            for v in 'ab':w(f'assets/{M}/models/block/{i}_{v}.json',{'parent':f'{M}:block/veia_{n}_{v}','textures':{'lado':BASE_M[b][0],'topo':BASE_M[b][1],'particle':f'{M}:block/{i}'}})
            w(f'assets/{M}/models/block/{i}.json',{'parent':f'{M}:block/{i}_a'});w(f'assets/{M}/models/item/{i}.json',{'parent':f'{M}:block/{i}_a'})
            w(f'assets/{M}/blockstates/{i}.json',{'variants':{'':[{'model':f'{M}:block/{i}_{v}',**({'y':y} if y else {})} for v in 'ab' for y in(0,90,180,270)]}})
# ---------- cristais que crescem nos filões ----------
#          altura, folga, prismas (x, z, largura, altura, inclinação, eixo)
_CRI=dict(ponta=[(8,8,3.2,12,0,'z'),(5.2,6.6,2.2,8.5,22.5,'z'),(10.8,9.4,2.2,9,-22.5,'z'),(8.6,4.8,2,7,-22.5,'x'),(7,11,2,6.5,22.5,'x'),(12,5.5,1.4,3.6,0,'z'),(4,11.5,1.4,3,0,'z')],
 bloco=[(8,8,4.4,7,0,'z'),(4.8,7,3,4.6,22.5,'z'),(11.4,9,3.2,5,-22.5,'z'),(9,4.4,2.6,4,-22.5,'x'),(6.6,11.8,2.4,3.4,22.5,'x'),(12.4,5,1.6,2,0,'z')],
 lingua=[(8,8,2.8,13,0,'z'),(5.6,8.6,2.4,10,22.5,'z'),(10.6,7.2,2.4,10.5,-22.5,'z'),(7.6,5,2.2,8,-22.5,'x'),(9,11,2,7.4,22.5,'x'),(4.2,4.6,1.4,4,0,'z')],
 lasca=[(8,8,2.4,11,22.5,'z'),(9.6,7,2.6,9.5,-22.5,'z'),(6,6,2,9,-22.5,'x'),(7,11,2,8,22.5,'x'),(11.6,11,1.6,6,22.5,'z'),(4.4,10,1.4,5,-22.5,'z')])
CRISTAL=dict(fogo='lingua',gelo='ponta',raio='lasca',agua='ponta',vento='lasca',terra='bloco',veneno='bloco',luz='ponta',sombra='lingua',sangue='lasca',astral='ponta',vazio='lingua',caos='lasca')
_NC=dict(fogo=('Fogo','Fire'),gelo=('Gelo','Ice'),raio=('Raio','Lightning'),agua=('Água','Water'),vento=('Vento','Wind'),terra=('Terra','Earth'),veneno=('Veneno','Poison'),luz=('Luz','Light'),sombra=('Sombra','Shadow'),sangue=('Sangue','Blood'),astral=('Astral','Astral'),vazio=('Vazio','Void'),caos=('Caos','Chaos'))
def cristal_tex(n):
    """facetas na vertical: aresta clara, face média, sombra e ponta quase branca"""
    k,d,m,l,wv,x=[np.array(_rgb(c),float) for c in MINA[n][0].split()];o=np.zeros((16,16,4),np.uint8);r=np.random.default_rng(sum(map(ord,n)))
    for y in range(16):
        g=1-y/15 # 1 na ponta
        for i in range(16):
            c=[l,m,m,d][i%4]*(.72+.38*g)+(wv-l)*max(0,g-.62)*1.3+(x-m)*(.35 if (i//4+y//3)%5==0 else 0)
            if i%4==0 and y%5==1:c=wv
            o[y,i]=(*np.clip(c*(1+r.uniform(-.04,.04)),0,255).astype(int),255)
    return Image.fromarray(o)
def modelo_cristal(n):
    el=[]
    for j,(x,z,l,h,g,e) in enumerate(_CRI[CRISTAL[n]]):
        def pr(l,y0,y1,u):
            a=l/2;q={'from':[round(x-a,2),y0,round(z-a,2)],'to':[round(x+a,2),round(y1,2),round(z+a,2)],'faces':{}}
            if g:q['rotation']={'origin':[x,0,z],'axis':e,'angle':g}
            v0=16-min(16,y1/h*16);v1=16-y0/h*16
            for i,f in enumerate(('north','east','south','west')):q['faces'][f]={'uv':[(u+i*4)%16,round(v0,2),(u+i*4)%16+4,round(v1,2)],'texture':'#c','tintindex':7}
            q['faces']['up']={'uv':[u%12,0,u%12+2,2],'texture':'#c','tintindex':7};el.append(q)
        pr(l,0,h*.72,j*4);pr(l*.62,h*.72,h*.9,j*4);pr(l*.3,h*.9,h,j*4) if h>5 else None
    return el
def cristais():
    for n in ELEM:
        i=f'cristal_{n}';png(cristal_tex(n),f'textures/block/{i}.png')
        w(f'assets/{M}/models/block/{i}.json',{'ambientocclusion':False,'textures':{'c':f'{M}:block/{i}','particle':f'{M}:block/{i}'},'elements':modelo_cristal(n)})
        w(f'assets/{M}/models/item/{i}.json',{'parent':f'{M}:block/{i}','display':{'gui':{'rotation':[20,35,0],'translation':[0,1.5,0],'scale':[1,1,1]},'ground':{'translation':[0,3,0],'scale':[.5]*3},'fixed':{'scale':[.8]*3,'translation':[0,1,0]},'thirdperson_righthand':{'rotation':[70,45,0],'translation':[0,3,1],'scale':[.5]*3},'firstperson_righthand':{'rotation':[0,45,0],'translation':[0,3,0],'scale':[.6]*3},'firstperson_lefthand':{'rotation':[0,225,0],'translation':[0,3,0],'scale':[.6]*3}}})
        R4=dict(up=(0,0),down=(180,0),north=(90,0),south=(90,180),west=(90,270),east=(90,90))
        w(f'assets/{M}/blockstates/{i}.json',{'variants':{f'facing={f}':{'model':f'{M}:block/{i}',**({'x':x} if x else {}),**({'y':y} if y else {})} for f,(x,y) in R4.items()}})
# ---------- no jogo ----------
cada_minerio();cristais()
for n in ELEM:
    a,b=_NC[n];nv_=f'block.{M}.cristal_{n}';pt[nv_],en[nv_]=('Cristal '+('' if n=='astral' else 'de ')+a,f'{b} Crystal')
    i=f'cristal_{n}';seda={'type':'minecraft:item','name':f'{M}:{i}','conditions':[{'condition':'minecraft:match_tool','predicate':{'predicates':{'minecraft:enchantments':[{'enchantments':'minecraft:silk_touch','levels':{'min':1}}]}}}]}
    w(f'data/{M}/loot_table/blocks/{i}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:alternatives','children':[seda,{'type':'minecraft:item','name':f'{M}:gema_{n}','conditions':[{'condition':'minecraft:table_bonus','enchantment':'minecraft:fortune','chances':[.4,.55,.7,.9]}]}]}]}]})
_mais('data/minecraft/tags/block/mineable/pickaxe.json',[f'{M}:cristal_{n}' for n in ELEM])
#       por pedaço, tamanho do filão, camada de baixo, de cima, parte que acha pedra, cristal
VEIO=dict(terra=(34,9,-20,56,1),vento=(23,8,0,56,1),agua=(19,8,-40,56,1),veneno=(13,7,-60,16,1),gelo=(8.8,6,-60,30,1),fogo=(7.4,6,-60,10,1),raio=(4.2,6,-60,0,1),sangue=(2.2,5,-60,-10,1),luz=(2.1,5,-60,-10,1),sombra=(2,5,-60,-30,1),
 astral=(1.8,5,10,60,.7),vazio=(.9,4,10,60,.7),caos=(.6,4,8,30,.5),cinzanio=(36,8,-20,110,1),verdanio=(17,7,-60,40,1),azuranio=(5.4,5,-60,-16,1),violanio=(3.8,5,10,110,.33),douranio=(2.2,5,8,65,.7),rubranio=(.42,3,8,60,.7),reinita=(12,6,20,110,.7))
def _filao(nome,tipo,conta,tam,a,b,forma='trapezoid'):
    w(f'data/{M}/worldgen/configured_feature/{nome}.json',{'type':f'{M}:filao','config':{'tipo':tipo,'tamanho':tam,'cristal':.42 if tipo in ELEM else 0}})
    q=int(conta);f=round((conta-q)*100);cnt=q if not f else {'type':'minecraft:weighted_list','distribution':[{'weight':100-f,'data':q},{'weight':f,'data':q+1}]}
    w(f'data/{M}/worldgen/placed_feature/{nome}.json',{'feature':f'{M}:{nome}','placement':[{'type':f'{M}:quantidade'},{'type':'minecraft:count','count':cnt},{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:'+forma,'min_inclusive':{'absolute':a},'max_inclusive':{'absolute':b}}},{'type':'minecraft:biome'}]})
for n,(q,t,a,b,p) in VEIO.items():_filao('veio_'+n,n,q/t/p,t,a,b)
# biomas ricos: mais um tanto do mesmo elemento, em filões maiores
RICO=dict(fogo=('desert #minecraft:is_badlands',1,'no deserto e nas badlands','deserts and badlands'),gelo=('snowy_plains ice_spikes snowy_taiga snowy_slopes frozen_peaks jagged_peaks grove snowy_beach frozen_river frozen_ocean deep_frozen_ocean',1,'nos biomas de neve','snowy biomes'),
 raio=('#minecraft:is_savanna stony_shore windswept_gravelly_hills',1,'na savana','savannas'),agua=('#minecraft:is_ocean #minecraft:is_river #minecraft:is_beach',.6,'embaixo de rios e oceanos','under rivers and oceans'),vento=('#minecraft:is_mountain #minecraft:is_hill windswept_hills',.6,'nas montanhas','mountains'),
 terra=('plains sunflower_plains forest birch_forest old_growth_birch_forest dripstone_caves',.4,'nas planícies e florestas','plains and forests'),veneno=('swamp mangrove_swamp #minecraft:is_jungle mushroom_fields',.7,'no pântano e na selva','swamps and jungles'),luz=('meadow cherry_grove flower_forest lush_caves',1.2,'no prado, na cerejeira e na floresta florida','meadows, cherry groves and flower forests'),
 sombra=('dark_forest deep_dark',1.2,'na floresta escura e no Sombrio Profundo','dark forests and the Deep Dark'),sangue=('taiga old_growth_pine_taiga old_growth_spruce_taiga',1.2,'na taiga','taigas'),astral=('end_highlands end_midlands',.6,'nas ilhas altas do End','End highlands'),vazio=('end_barrens small_end_islands end_highlands',.6,'na beira das ilhas do End','the edges of End islands'),caos=('basalt_deltas soul_sand_valley',1.2,'nos deltas de basalto e no vale das almas','basalt deltas and soul sand valleys'))
for n,(l,x,_,_) in RICO.items():
    q,t,a,b,p=VEIO[n];w(f'data/{M}/tags/worldgen/biome/rico_{n}.json',{'values':[{'id':v if v[0]=='#' else 'minecraft:'+v,'required':False} for v in l.split()]})
    if n=='vento':a,b=40,200
    _filao(f'veio_{n}_rico',n,q*x/(t+3)/p,t+3,a,b)
def _geodo(nome,tipos,raro,a,b):
    w(f'data/{M}/worldgen/configured_feature/{nome}.json',{'type':f'{M}:geodo','config':{'tipos':tipos}})
    w(f'data/{M}/worldgen/placed_feature/{nome}.json',{'feature':f'{M}:{nome}','placement':[{'type':f'{M}:quantidade'},{'type':'minecraft:rarity_filter','chance':raro},{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':a},'max_inclusive':{'absolute':b}}},{'type':'minecraft:biome'}]})
_geodo('geodo_mundo',[e for e,q in(('terra',4),('vento',4),('agua',4),('veneno',4),('gelo',4),('fogo',4),('raio',3),('sangue',2),('luz',2),('sombra',2)) for _ in range(q)],24,-52,36)
_geodo('geodo_nether',['caos'],36,14,100);_geodo('geodo_fim',['astral','astral','astral','vazio','vazio'],32,14,52)
# onde achar, nos textos
for n,(q,t,a,b,_) in VEIO.items():
    if n in RICO:
        k=f'{M}.onde.{n}';mp,me=RICO[n][2:]
        if n in('astral','vazio'):pt[k]=f'no End, mais {mp}, picareta de diamante';en[k]=f'in the End, more in {me}, diamond pickaxe'
        elif n=='caos':pt[k]=f'no Nether, camadas {a} a {b}, mais {mp}, picareta de diamante';en[k]=f'in the Nether, layers {a} to {b}, more in {me}, diamond pickaxe'
        else:c=(a+b)//2;x=pt[k].split(', ')[-1];y=en[k].split(', ')[-1];pt[k]=f'camadas {a} a {b}, melhor na {c}, mais {mp}, {x}';en[k]=f'layers {a} to {b}, best at {c}, more in {me}, {y}'
nv('aba.minerios','SwordMasters: minérios e cristais','SwordMasters: ores and crystals')
print(len(MINA),'minérios em relevo',len(ELEM),'cristais')
