# As criaturas do Reino Partido (4.0), montadas em cubos; usado por porta.py depois de mundo21.py e antes de chefes3d.py, que acende os olhos e as runas
PRT=('metal','a8b0c4');PR2=('metal','5a6078');VZ=('estrela','120a24','8a5cff');LRO=('brilho','f0e0ff','8a4af0');OUR=('metal','d8a040');PDR=('pedra','6a6c7a');PDE=('pedra','44465a')
def _arma(b,osso,x,y,z,alt,larg):b.ix[osso]['cubes'].append({'origin':[x,y,z-larg/2],'size':[0,alt,larg],'uv':{}})
@fera
def armadura_vazia(b):
    PN=('pano','3a2a5a','8a5cff');O={'x':'08040f','o':'b98aff','w':'ffffff'}
    b.osso('corpo','raiz',(0,24,0));b.c('corpo',(-4,13,-2),(8,10,4),VZ);b.c('corpo',(-5.500,17,-3.500),(5,7.500,7),PRT);b.c('corpo',(1,16.200,-3.500),(5,7.500,7),PRT);b.c('corpo',(-1,18,-3.900),(2,3,1),LRO)
    b.c('corpo',(-5,12.500,-3),(10,2,6),OUR);b.c('corpo',(-5,6,-3),(4,6,1),PN);b.c('corpo',(1.500,5,-3),(3.500,7,1),PN);b.c('corpo',(-4.500,5,2.200),(9,8,1),PN)
    b.osso('capa','corpo',(0,23.500,3.500),(10,0,0))
    for i,h in enumerate((17,20,15)):b.c('capa',(-6+i*4,24-h,3.500),(4,h,1),PN)
    b.osso('cabeca','corpo',(0,25,0));b.c('cabeca',(-3,26,-3),(6,5,6),VZ);b.c('cabeca',(-4,25.500,-4.500),(8,9,8.500),PRT,dec={'north':(['........','........','xxxxxxxx','xoxxxxox','xxxxxxxx','..x..x..','..x..x..'],O,0,1)});b.c('cabeca',(-.800,33,-5),(1.600,5,9),OUR);b.dos2('cabeca',(3.500,30,-2),(1.500,6,4),PR2,rot=(0,0,-22));b.c('cabeca',(-3.500,24,-4.900),(7,1.600,1),PR2)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*7,22,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(5.500,3),12,-1.500),(3,10,3),VZ);b.c(n,(x(5,6.500),20,-3.500),(6.500,5,7),PRT);b.c(n,(x(9.500,2),23,-1),(2,4,2),PR2,rot=(0,0,-s*24));b.c(n,(x(5,4),11,-2.200),(4,5.500,4.400),PRT);b.c(n,(x(4.700,4.600),14.800,-2.600),(4.600,1.200,5.200),OUR)
    b.osso('arma','braco_direito',(-7,12,0),(74,0,0));_arma(b,'arma',-7,6,0,32,13)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*2.500,12,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(1,3),6,-1.500),(3,7,3),VZ);b.c(n,(x(.3,4.600),0,-3),(4.600,7,6),PRT);b.c(n,(x(.6,4),6.500,-3.400),(4,2,1.500),OUR)
@fera
def cervo_lamina(b):
    PL=('pelo','8a2c34');P2=('pelo','e8c8a0');LA=('metal','dfe6f4');LB=('metal','98a2bc');CA=('pedra','2a1c24');O={'x':'14060a','o':'ffd84a','w':'fff8d8'}
    b.osso('corpo','raiz',(0,17,0));b.c('corpo',(-5,13,-10),(10,10,12),PL);b.c('corpo',(-4.500,13.500,2),(9,9,9),PL);b.c('corpo',(-4,12.400,-9),(8,2,18),P2);b.c('corpo',(-5.400,15,-7),(10.800,5,5),('runa','6a2028','ffd84a'))
    for i in range(5):b.c('corpo',(-.6,22.500-abs(i-1)*.4,-9+i*4),(1.200,5-i*.6,2.600),LA,rot=(-28,0,0))
    b.osso('cabeca','corpo',(0,22,-9));b.c('cabeca',(-3,18,-14),(6,12,6),PL,rot=(18,0,0),pv=(0,20,-10));b.c('cabeca',(-3.500,27,-19),(7,7,9),PL,dec={'east':(['.....xo..','.....xw..'],O,0,2),'west':(['..ox.....','..wx.....'],O,0,2)});b.c('cabeca',(-2.500,27,-24),(5,4.500,5.500),P2,dec={'north':(['x...x'],O,0,1)});b.dos2('cabeca',(3.200,31,-12.500),(4,2.400,1.200),P2,rot=(0,0,18))
    # galhada feita de espadas
    for s in(-1,1):
        for x,y,z,h,gx,gz in((2.200,33,-14,17,-14,24),(6,40,-13,11,-34,62),(5,42,-16,9,30,20),(9.500,47,-11,9,-6,4)):b.c('cabeca',(s*x-.9,y,z),(1.800,h,.8),LA,rot=(gx,0,s*gz),pv=(s*x,y,z));b.c('cabeca',(s*x-1.700,y,z-.4),(3.400,1.400,1.600),OUR,rot=(gx,0,s*gz),pv=(s*x,y,z))
    pernas4(b,3.200,14,-7,8,3.600,PL,CA);b.osso('rabo','corpo',(0,21,11),(38,0,0));b.c('rabo',(-.8,12,11),(1.600,9,.8),LB);b.c('rabo',(-1.600,20,10.600),(3.200,2,1.800),P2)
@fera
def rastejante_cristal(b):
    CO=('pedra','3c4a6a');CB=('cristal','bfefff','4a90e0');CC=('cristal','e8d0ff','8a5cff');O={'x':'0a1024','o':'8ff4ff','w':'ffffff'}
    b.osso('corpo','raiz',(0,9,0));b.c('corpo',(-6,6,-5),(12,6,12),CO);b.c('corpo',(-4.500,11,-4),(9,3,10),CO);b.c('corpo',(-7,7,7),(14,8,8),('veias','3c4a6a','8ff4ff'))
    for i,(x,y,z,w,h,gx,gz) in enumerate(((-3,12,-2,3,9,-10,14),(1.500,13,1,3.400,12,-22,-8),(-5,13,8,3.200,11,-34,22),(3,13,9,3,10,-38,-24),(-1,14,11,4,14,-46,2),(-6,9,12,2.400,8,-60,30),(5,9,13,2.400,8,-60,-30))):b.c('corpo',(x,y,z),(w,h,w),CB if i%2 else CC,rot=(gx,0,gz))
    b.osso('cabeca','corpo',(0,9,-5));b.c('cabeca',(-4.500,5.500,-12),(9,6.500,7),CO,dec={'north':(['.........','xo.o.o.ox','xw.....wx','..o...o..'],O,0,1)});b.dos2('cabeca',(1.500,2.800,-14.500),(2,4,2.600),CC,rot=(24,0,-8));b.c('cabeca',(-1.500,11.500,-11),(3,5,3),CB,rot=(20,0,0))
    # oito patas; as quatro do meio andam, as outras acompanham o corpo
    def pata(o,s,z,g):
        x=lambda a,w:a if s>0 else -a-w
        b.c(o,(x(4.500,9),10.200,z-1.200),(9,2.400,2.400),CO);b.c(o,(x(12,3),9.600,z-1.500),(3,3.600,3),CC);b.c(o,(x(12.400,2.200),-.2,z-1.100),(2.200,10.400,2.200),CB,rot=(0,0,s*6),pv=(s*13.500,10,z))
    for n,s,z,g in(('braco_direito',-1,-4.500,24),('braco_esquerdo',1,-4.500,24),('perna_direita',-1,6,-22),('perna_esquerda',1,6,-22)):b.osso(n,'raiz',(s*5,10,z));pata(n,s,z,g)
    for s in(-1,1):pata('corpo',s,-1,0);pata('corpo',s,2.500,0)
@fera
def forjado(b):
    FE=('metal','3a3034');F2=('veias','2a2024','ff7a1c');CB_=('metal','a85a2c');LV=('brilho','fff0a0','ff6a14');O={'x':'140806','o':'ffb43a','w':'fff8d0'}
    b.osso('corpo','raiz',(0,18,0));b.c('corpo',(-9,20,-6),(18,14,12),FE);b.c('corpo',(-6.500,14,-4.500),(13,7,9),F2);b.c('corpo',(-5,23,-6.700),(10,7,1),LV)
    for x in(-4,-1,2,5):b.c('corpo',(x-.9,22.500,-7.300),(1.200,8,1),FE)
    b.c('corpo',(-9.600,31.500,-6.600),(19.200,2.400,13.200),CB_);b.c('corpo',(-9.500,20,-6.500),(19,1.800,13),CB_)
    for x,h in((-5.500,11),(3,8)):b.c('corpo',(x,33,2),(3.200,h,3.200),FE);b.c('corpo',(x-.5,32.500+h,1.500),(4.200,1.600,4.200),CB_);b.c('corpo',(x+.6,33.800+h,2.600),(2,.6,2),LV)
    b.osso('cabeca','corpo',(0,34,-4));b.c('cabeca',(-4,33.500,-10),(8,7.500,7.500),FE,dec={'north':(['........','xxxxxxxx','xowxxwox','xxxxxxxx','........','.o.oo.o.'],O,0,0)});b.c('cabeca',(-4.500,39.500,-10.500),(9,2,8.500),CB_);b.c('cabeca',(-1,41,-9),(2,2.600,5),LV)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*10,32,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(8.500,7),25,-4),(7,9,8),FE);b.c(n,(x(8,8.500),31,-4.800),(8.500,3,9.600),CB_);b.c(n,(x(9.600,5),15,-2.800),(5,11,5.600),F2)
        if s<0:b.c(n,(x(7,10),5,-6),(10,10,12),FE);b.c(n,(x(6.600,10.800),7,-6.500),(10.800,2,13),CB_);b.c(n,(x(9,6),4.400,-3),(6,1,6),LV)
        else:b.c(n,(x(9,6.200),7,-3.400),(6.200,8.500,6.800),FE);b.c(n,(x(8.800,2),2,-3),(2,6,6),CB_,rot=(0,0,-10));b.c(n,(x(13.400,2),2,-3),(2,6,6),CB_,rot=(0,0,10))
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*4.500,14,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(1.200,6.600),4,-3.300),(6.600,11,6.800),F2);b.c(n,(x(.6,7.800),0,-5.500),(7.800,5,10),FE);b.c(n,(x(.9,7.200),9,-4),(7.200,2,1.600),CB_)
@fera
def lamina_viva(b):
    LA=('metal','e4eaf6');LB=('metal','8e98b4');ES=('estrela','2a1850','d8b0ff')
    b.osso('corpo','raiz',(0,20,0))
    # a espada maior, de ponta para baixo, com um olho na guarda
    b.c('corpo',(-2.500,-1,-.8),(5,19,1.600),LA);b.c('corpo',(-.8,0,-1.200),(1.600,18,2.400),LRO);b.c('corpo',(-1.500,-4,-.7),(3,3.500,1.400),LB);b.c('corpo',(-8,18,-1.800),(16,3.400,3.600),OUR);b.dos2('corpo',(7,19,-1.400),(2.600,5,2.800),OUR,rot=(0,0,-24));b.c('corpo',(-1.200,21,-1.200),(2.400,8,2.400),ES);b.c('corpo',(-2,28.500,-2),(4,3.400,4),OUR)
    b.osso('cabeca','corpo',(0,19.700,-2));b.c('cabeca',(-2.600,17.400,-3.600),(5.200,4.600,2.400),('metal','3a2a5a'),dec={'north':(['.xxx.','xowox','.xxx.'],{'x':'0a0412','o':'c89aff','w':'ffffff'},0,1)})
    b.osso('manto','corpo',(0,18,0))
    for i in range(6):
        g=i*math.pi/3;x,z=math.cos(g)*9,math.sin(g)*9;l=10+i%2*4;b.osso(f'tira{i}','manto',(x,18,z));b.c(f'tira{i}',(x-1.200,18-l,z-.4),(2.400,l,.8),LA if i%2 else LB,rot=(0,-math.degrees(g)+90,0),pv=(x,18,z));b.c(f'tira{i}',(x-2.200,17.400,z-.8),(4.400,1.400,1.600),OUR,rot=(0,-math.degrees(g)+90,0),pv=(x,18,z));b.c(f'tira{i}',(x-.6,18.600,z-.6),(1.200,3.600,1.200),ES,rot=(0,-math.degrees(g)+90,0),pv=(x,18,z))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):b.osso(n,'corpo',(s*8,20,0));b.c(n,(s*13-1.200,6,-.5),(2.400,14,1),LA);b.c(n,(s*13-2.400,19.500,-1),(4.800,1.600,2),OUR);b.c(n,(s*13-.6,21,-.6),(1.200,4,1.200),ES)
@fera
def rei_partido(b):
    """Metade esquerda de pedra morta, metade direita de luz; uma fenda separa as duas."""
    PZ=('pedra','7a7c8c');PY=('veias','54566a','8a5cff');CO=('metal','c8a050');RX=('estrela','1a0c38','c89aff');MA=('metal','6a4ab8');MB=('runa','3a2478','e8c8ff');BR=('brilho','ffffff','b07cff');PNO=('pano','4a1a5a','d8a040');CI=('pano','6a6a78','8a8a98')
    L=lambda a,w,s:a if s>0 else -a-w # s=1: pedra (esquerda dele); s=-1: luz
    b.osso('corpo','raiz',(0,34,0))
    for s in(-1,1):
        A,B_,D=(PZ,PY,CI) if s>0 else (MA,MB,PNO);dy=-1.600 if s>0 else 1.200
        b.c('corpo',(L(1,10,s),36+dy,-7),(10,17,14),A);b.c('corpo',(L(1.400,8,s),28+dy,-5),(8,9,10),B_);b.c('corpo',(L(.8,10.600,s),50+dy,-7.600),(10.600,3,15.200),CO);b.c('corpo',(L(.8,9,s),27.400+dy,-5.800),(9,2.600,11.600),CO)
        b.c('corpo',(L(2,6,s),40+dy,-8.200),(6,8,1.600),B_);b.c('corpo',(L(1,8,s),10+dy,-6.300),(8,18,1),D);b.c('corpo',(L(1,8.500,s),8+dy,5.400),(8.500,21,1),D)
    b.c('corpo',(-.9,27,-5.500),(1.800,27,11),BR)
    b.osso('capa','corpo',(0,52,8),(9,0,0))
    for i in range(6):
        s=1 if i>2 else -1;h=(38,44,40,34,28,22)[i];b.c('capa',(-13.500+i*4.500,53-h,8),(4.500,h,1.200),(PNO if s<0 else CI));b.c('capa',(-13.500+i*4.500,51,7.600),(4.500,2.400,2),CO)
    b.osso('cabeca','corpo',(0,54,0));O={'x':'0a0618','o':'ffe27a','w':'ffffff','r':'d8a0ff'}
    b.c('cabeca',(-7.200,55.400,-6.500),(6.600,11.500,12),MA,dec={'north':(['.......','xxxxxx.','xwwrxx.','xrrxxx.','.......','xxxxx..','.x.x.x.'],O,0,2)});b.c('cabeca',(.6,53.800,-6.500),(6.600,11.500,12),PZ,dec={'north':(['.......','.xxxxxx','.xxxxxx','.xxxxxx','.......','..xxxxx','.x.x.x.'],O,0,2)});b.c('cabeca',(-.6,54.500,-5.500),(1.200,11.500,10),BR)
    b.c('cabeca',(-6.500,51.500,-6.900),(5.500,5.500,1.400),('pelo','e8e0ff'));b.c('cabeca',(1,50.500,-6.900),(5,5,1.400),PDR)
    # a coroa em dois pedaços
    for s,y in((-1,67.500),(1,65)):
        A=CO if s<0 else ('metal','8a7a58');b.c('cabeca',(L(.8,7.600,s),y,-7.500),(7.600,3,14.500),A)
        for x,z,h in((1.500,-7.500,9),(6.500,-7.500,6),(6.800,-1,7),(6.500,5,6),(1.500,5.500,8)):b.c('cabeca',(L(x,1.800,s),y+2.500,z),(1.800,h if s<0 else h-2.600,1.800),A)
        b.c('cabeca',(L(3.500,2.400,s),y+.3,-8.300),(2.400,2.400,1.400),BR if s<0 else PDE)
    b.osso('halo','corpo',(0,58,11))
    for i in range(12):
        g=i*math.pi/6+.26;gr=math.degrees(g);r=19;px,py=math.cos(g)*r,58+math.sin(g)*r;m=(('metal','e4eaf6') if px<0 else ('pedra','8a8c9c'));l=16 if i%2 else 11
        b.c('halo',(px-1.700,py,10.500),(3.400,l,1.400),m,rot=(0,0,90-gr),pv=(px,py,11));b.c('halo',(px-3.200,py-1,10.100),(6.400,2,2.200),CO if px<0 else PDE,rot=(0,0,90-gr),pv=(px,py,11));b.c('halo',(px-.8,py-6,10.300),(1.600,5.500,1.600),RX if px<0 else PDE,rot=(0,0,90-gr),pv=(px,py,11))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        A,B_=(PZ,PY) if s>0 else (MA,MB);dy=-1.600 if s>0 else 1.200;b.osso(n,'corpo',(s*14,50+dy,0));x=lambda a,w:L(a,w,s)
        b.c(n,(x(11.500,8),38+dy,-4),(8,13,8),B_);b.c(n,(x(12,7),27+dy,-3.600),(7,12,7.200),A);b.c(n,(x(11.400,8.200),30+dy,-4.400),(8.200,2.400,8.800),CO);b.c(n,(x(11.800,7.400),22.500+dy,-4),(7.400,6,8),A)
        b.c(n,(x(10.500,12),48+dy,-6.500),(12,5,13),A);b.c(n,(x(10,13),52+dy,-7),(13,2,14),CO)
        for k,h in enumerate((9,7,5)):b.c(n,(x(13+k*3,2),53+dy,-1+k),(2,h,2),(BR if s<0 else PDE),rot=(0,0,-s*(10+k*12)))
    # o espadão partido ao meio: metade aço, metade luz
    b.osso('arma','braco_direito',(-15.500,25,0),(100,0,0))
    b.c('arma',(-16.500,12,-1.200),(2,17,2.400),RX);b.c('arma',(-17.200,10,-2),(3.400,3.400,4),CO);b.c('arma',(-17.500,28,-8),(4,3.600,16),CO);b.c('arma',(-17,27,-10),(3,6,3),CO,rot=(20,0,0));b.c('arma',(-17,27,7),(3,6,3),CO,rot=(-20,0,0))
    b.c('arma',(-16.300,31,-5),(1.600,40,4.300),('metal','e4eaf6'));b.c('arma',(-16.300,33,1),(1.600,35,4.300),MB);b.c('arma',(-15.900,31,-.8),(.8,38,1.900),BR);b.c('arma',(-16.200,71,-4),(1.400,5,3),('metal','e4eaf6'));b.c('arma',(-16.200,68,1.400),(1.400,4,3),MB)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        A,B_=(PZ,PY) if s>0 else (MA,MB);b.osso(n,'raiz',(s*5.500,28,0));x=lambda a,w:L(a,w,s)
        b.c(n,(x(1.500,7.500),14,-4),(7.500,15,8),B_);b.c(n,(x(1,8.500),0,-5.500),(8.500,15,10.500),A);b.c(n,(x(.6,9.400),12,-6),(9.400,3,11),CO);b.c(n,(x(1.400,7.700),0,-8),(7.700,5,3),A);b.c(n,(x(3.800,2.600),13.500,-7),(2.600,4,2),BR if s<0 else PDE)
LAMINA['armadura_vazia']='sombra'
_FL='olhar,flutuar,atacar'
for n,num,c1,c2,an,sq,a,b in(
 ('armadura_vazia','280 19 0.29 0.9 2.3 1.05 0 1 0 0.4 70 160','#a8b0c4','#8a5cff',H4,'placa_oca*1*2,gema_sombra*0*2','Armadura Vazia','Hollow Armor'),
 ('cervo_lamina','240 18 0.36 1.3 2.4 1 0 0 0 0.3 65 150','#8a2c34','#dfe6f4',H4,'galhada_lamina*1*2,gema_sangue*0*2','Cervo de Lâminas','Blade Stag'),
 ('rastejante_cristal','220 17 0.32 1.5 1.2 1 0 0 0 0.3 60 140','#3c4a6a','#8ff4ff',H4,'quelicera_cristal*1*2,gema_gelo*0*2','Rastejante de Cristal','Crystal Crawler'),
 ('forjado','420 24 0.22 1.7 2.9 1.05 1 0 0 0.9 90 200','#3a3034','#ff7a1c',GO,'nucleo_forjado*1*2,gema_fogo*0*2','Forjado','Forgeborn'),
 ('lamina_viva','160 16 0.38 0.9 1.9 1 1 0 0 0.1 55 130','#e4eaf6','#8a4af0',_FL,'fio_vivo*1*2,gema_vento*0*2','Lâmina Viva','Living Blade'),
 ('rei_partido','17000 46 0.31 2.6 5 1.55 1 0 1 1.0 8000 8000','#6a4ab8','#7a7c8c',H4+',halo_so','fragmento_coroa*2*3,lamina_partida*-2*1,gema_vazio*18*32,gema_astral*14*28,essencia*6*10','Rei Partido','Sundered King')):
    g,im=FERAS[n];im.save(f'/tmp/f_{n}.png');monstro3d(n,f'/tmp/f_{n}.png',g);acresc('monstros.txt',f'{n} {num} {c1} {c2} {an} {sq}')
    pt[f'entity.{M}.{n}'],en[f'entity.{M}.{n}']=a,b;o=f'ovo_{n}';pt[f'item.{M}.{o}'],en[f'item.{M}.{o}']='Ovo de '+a,b+' Spawn Egg';w(f'assets/{M}/models/item/{o}.json',{'parent':'minecraft:item/template_spawn_egg'})
