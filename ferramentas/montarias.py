# 5.0: as três montarias e o Caravaneiro, em cubos; usado por porta.py depois de reino_bichos.py e antes de chefes3d.py, que acende olhos e runas
_SE=('liso','6b3f22');_S2=('liso','4a2a16');_FI=('metal','d8a83c')
def _sela(b,y,z,larg,pano,borda):
    """manta, sela, estribos e correias por cima do lombo"""
    b.c('corpo',(-larg/2-.4,y-5,z-5),(larg+.8,5.6,11),pano);b.c('corpo',(-larg/2-.6,y-5.4,z-5.2),(larg+1.2,.8,11.4),borda)
    b.c('corpo',(-3.6,y+.5,z-3.6),(7.2,1.6,8),_SE);b.c('corpo',(-3,y+1.9,z-4.2),(6,2.6,1.6),_S2);b.c('corpo',(-3.2,y+1.9,z+3.4),(6.4,3.2,1.6),_S2);b.c('corpo',(-1,y+4.2,z-4.4),(2,1.4,1.8),_FI)
    b.dos2('corpo',(larg/2+.3,y-8,z-.8),(.7,8,1.4),_S2);b.dos2('corpo',(larg/2+.1,y-9.4,z-1.6),(1.2,1.4,3),_FI)
@fera
def montaria_lobo(b):
    P1=('pelo','6d7c94');P2=('pelo','3f4a60');P3=('pelo','d4deea');PA=('pedra','2a2e3a');OS=('osso','f0e8d4');GE_=('gelo','9fdcff');O={'x':'0a1018','o':'6fe0ff','w':'ffffff'}
    b.osso('corpo','raiz',(0,17,0));b.c('corpo',(-6.5,13,-10),(13,11.5,12),P1);b.c('corpo',(-5.5,13.5,1),(11,9.5,11),P1);b.c('corpo',(-5,12,-9),(10,2.4,19),P3)
    # juba em camadas
    b.c('corpo',(-7.4,14.5,-11.6),(14.8,11.4,5.6),P2);b.c('corpo',(-6.4,12.6,-12.6),(12.8,9.6,3),P3);b.c('corpo',(-5.6,23.8,-10.6),(11.2,3,7.6),P2)
    for i in range(4):b.c('corpo',(-1.3,24.6-i*.9,-9+i*3.6),(2.6,3.4-i*.4,3),P2,rot=(-28,0,0))
    for x,g in((-6,-24),(6,24)):b.c('corpo',(x-1,22,-9.4),(2,5.4,2),GE_,rot=(-22,0,-g))
    b.osso('cabeca','corpo',(0,23,-11));b.c('cabeca',(-5,20,-20),(10,9.4,9.4),P1,dec={'north':(['..........','.xx....xx.','.xox..xox.','.xwx..xwx.'],O,0,1)});b.c('cabeca',(-2.8,20,-26),(5.6,4.8,6.4),P3);b.c('cabeca',(-1.6,23.6,-26.6),(3.2,1.8,1.6),('liso','14161c'));b.c('cabeca',(-2.4,18.4,-25),(4.8,1.8,5.6),P2)
    b.dos2('cabeca',(1.4,18.8,-25.6),(.9,1.8,.9),OS);b.dos2('cabeca',(4.4,21,-18.4),(2.4,6,5.4),P3,rot=(0,14,0));b.dos2('cabeca',(2.2,28.8,-15),(2.8,5.4,2),P2,rot=(-8,0,-10));b.dos2('cabeca',(2.8,29,-15.4),(1.6,3.6,.8),('carne','c89098'),rot=(-8,0,-10))
    b.c('cabeca',(-3.2,27.6,-20.6),(6.4,1.6,1),_S2);b.dos2('cabeca',(4.9,22,-20.4),(.5,6,1),_S2);b.c('cabeca',(-3.1,21.4,-23.4),(6.2,.9,1),_S2);b.dos2('cabeca',(3,20.8,-23.8),(1,2,1.6),_FI)
    pernas4(b,4.2,14,-7,8.5,4.4,P1,PA)
    for n,sx,z in(('perna_direita',-1,8.5),('perna_esquerda',1,8.5),('braco_direito',-1,-7),('braco_esquerdo',1,-7)):b.c(n,(sx*4.2-2.6,9,z-2.8),(5.2,5.6,5.8),P2 if z<0 else P1);b.c(n,(sx*4.2-2,0,z-4),(4,1.8,1.6),P3)
    b.osso('rabo','corpo',(0,21,11.5),(48,0,0));b.c('rabo',(-2.2,8,10.4),(4.4,13,4.4),P1);b.c('rabo',(-2.8,5,9.8),(5.6,7,5.6),P2);b.c('rabo',(-1.8,2.4,10.8),(3.6,3.4,3.6),P3)
    _sela(b,23,1.5,11.4,('pano','2c5c9a','d8a83c'),_FI)
@fera
def montaria_cavalo(b):
    P1=('pelo','4a3226');P2=('pelo','20140e');AC=('metal','c4ccd8');A2=('metal','7c8698');PN=('pano','7a1f2c','d8a83c');CA=('pedra','18120e');LU=('brilho','e8fbff','58c8ff');O={'x':'0a0808','o':'58c8ff','w':'ffffff'}
    b.osso('corpo','raiz',(0,20,0));b.c('corpo',(-5.5,15,-11),(11,11,22),P1);b.c('corpo',(-4.6,13.8,-8),(9.2,1.6,16),P2)
    # barda: peitoral, flancos e garupa
    b.c('corpo',(-6.4,15.4,-13),(12.8,9.4,3),AC);b.c('corpo',(-6.8,14.8,-13.4),(13.6,1,3.6),_FI);b.c('corpo',(-1.8,18.4,-14),(3.6,3.6,1.4),_FI,rot=(0,0,45));b.c('corpo',(-1.1,19.1,-14.4),(2.2,2.2,1),LU,rot=(0,0,45))
    b.dos2('corpo',(5.4,14.2,-9.4),(1.4,9.8,6.6),AC);b.dos2('corpo',(5.3,13.6,-9.6),(1.7,.9,7),_FI);b.dos2('corpo',(5.4,14.6,4.6),(1.4,10.2,6.8),AC);b.dos2('corpo',(5.3,14,4.4),(1.7,.9,7.2),_FI);b.c('corpo',(-6,25.4,5),(12,1.4,7),AC);b.c('corpo',(-5.4,16,11),(10.8,10,1.4),A2);b.dos2('corpo',(5.9,17.4,6.8),(1.4,2.4,2.4),_FI)
    b.dos2('corpo',(5.6,9.4,-2.8),(.8,7,7.4),PN)
    b.osso('cabeca','corpo',(0,25,-9));b.c('cabeca',(-3.2,21,-14),(6.4,14,7),P1,rot=(24,0,0),pv=(0,24,-10));b.c('cabeca',(-1.1,24,-9.4),(2.2,14,3.4),P2,rot=(24,0,0),pv=(0,24,-10))
    for i in range(4):b.c('cabeca',(-3.7,23.4+i*2.9,-15.2),(7.4,2.5,7),AC if i%2 else A2,rot=(24,0,0),pv=(0,24,-10))
    b.c('cabeca',(-3.4,31.5,-24),(6.8,7,9),P1,dec={'east':(['......xo..','......xw..'],O,0,2),'west':(['..ox......','..wx......'],O,0,2)});b.c('cabeca',(-2.7,30.4,-30),(5.4,5.8,6.6),P1);b.c('cabeca',(-2.9,33.6,-30.4),(5.8,3.4,13),AC,rot=(6,0,0));b.c('cabeca',(-.9,36.4,-28),(1.8,1.6,10),_FI,rot=(6,0,0));b.c('cabeca',(-2.2,30.8,-30.4),(4.4,2,.8),P2)
    # o chifre de aço e o penacho
    b.c('cabeca',(-1.1,38,-22.6),(2.2,3,2.2),_FI);b.c('cabeca',(-.7,40.6,-22.2),(1.4,5,1.4),AC,rot=(28,0,0),pv=(0,40,-21.5));b.c('cabeca',(-1.2,38.4,-17.6),(2.4,5.4,4),PN);b.dos2('cabeca',(1.7,37.8,-16.8),(1.6,3.2,1.2),P1,rot=(0,0,-10));b.dos2('cabeca',(2.6,31.2,-26.4),(.8,1.6,1.8),_FI);b.dos2('cabeca',(3,26,-25.4),(.5,1,14),_S2,rot=(-26,0,0))
    pernas4(b,3.6,16,-8,8.5,3.8,P1,CA)
    for n,sx,z in(('perna_direita',-1,8.5),('perna_esquerda',1,8.5),('braco_direito',-1,-8),('braco_esquerdo',1,-8)):b.c(n,(sx*3.6-2.5,6.4,z-2.6),(5,5,5.2),AC);b.c(n,(sx*3.6-2.6,6,z-2.7),(5.2,.8,5.4),_FI);b.c(n,(sx*3.6-2.3,2.4,z-2.6),(4.6,1.8,5),P2)
    b.osso('rabo','corpo',(0,25,11),(20,0,0));b.c('rabo',(-1.4,10,10.4),(2.8,15,2.8),P2);b.c('rabo',(-1.7,20,10),(3.4,1.4,3.4),_FI)
    _sela(b,26,0,11,('pano','7a1f2c','d8a83c'),_FI)
def _cervo():
    """o Cervo de Lâminas, em paz: pelo de luar e sela verde"""
    b=Bicho('montaria_cervo');cervo_lamina(b);n=[]
    for im,q,f in b.pix:
        a=im.astype(float);m=(a[...,0]>a[...,1]*1.75)&(a[...,0]>a[...,2]*1.6);l=(a[...,0]/138.)[...,None];a[...,:3]=np.where(m[...,None],np.clip(np.array([206,220,240.])*l,0,255),a[...,:3]);n.append((a.astype(np.uint8),q,f))
    b.pix[:]=n;_sela(b,22.6,.5,10,('pano','2f6b4a','d8a83c'),_FI)
    for k in range(3):b.c('corpo',(-.8,23.4,-9.5+k*2.2),(1.6,4-k*.6,1.6),('brilho','ffffff','9fdcff'),rot=(-24,0,0))
    FERAS['montaria_cervo']=b.fecha()
_cervo()
@fera
def caravaneiro(b):
    TU=('pano','b8542a','e8c060');T2=('pano','2f5f6b','e8c060');PE=('liso','a06a44');CO=('liso','5a3a20');CI=('pano','e8dcc0');OU=('metal','d8a83c');BA=('pelo','3a2a20');O={'x':'1a0f0a','w':'ffffff'}
    b.osso('corpo','raiz',(0,24,0));b.c('corpo',(-4.4,12,-2.6),(8.8,12,5.2),TU);b.c('corpo',(-1.6,12,-3),(3.2,12,.8),CI);b.c('corpo',(-4.9,11.4,-3.1),(9.8,2.4,6.2),T2);b.c('corpo',(-1.2,11.6,-3.7),(2.4,2.2,.9),OU);b.c('corpo',(-4.6,3.6,-2.8),(4.2,8,5.6),TU);b.c('corpo',(.4,3.6,-2.8),(4.2,8,5.6),TU);b.c('corpo',(-5.2,21.4,-3.4),(10.4,3,6.8),T2);b.c('corpo',(-3.2,17,-3.7),(1.6,1.6,.8),OU);b.dos2('corpo',(3.4,9,-3.6),(2.2,3,1.4),CO)
    # a mochila enorme, com tapete, panela, lampião e rolo de mapa
    b.c('corpo',(-5.4,12,2.8),(10.8,13,6.4),CO);b.c('corpo',(-5.8,24,2.6),(11.6,2.2,7),('liso','7a5230'));b.c('corpo',(-7,26.4,3.4),(14,4.2,4.6),('pano','8a2c5a','e8c060'));b.dos2('corpo',(2.6,26,3),(1.2,5,5.4),CO);b.c('corpo',(-3.4,14.4,9),(6.8,5.4,1.6),('liso','7a5230'));b.c('corpo',(-.8,16.6,10.4),(1.6,1.8,.6),OU)
    b.c('corpo',(5.4,13,4),(2,4.6,4),('metal','6c7484'));b.c('corpo',(6.6,17.4,5.4),(.8,3,.8),CO);b.c('corpo',(-8,14,4.6),(2.6,3.8,2.6),('brilho','fff0b0','ffa030'));b.c('corpo',(-8.3,17.6,4.3),(3.2,1,3.2),OU);b.c('corpo',(-8.3,13.4,4.3),(3.2,.8,3.2),OU);b.c('corpo',(-6.4,28,1.6),(1.8,9,1.8),CI,rot=(0,0,14))
    b.osso('cabeca','corpo',(0,24,0));b.c('cabeca',(-4,24,-4),(8,8,8),PE,dec={'north':(['........','........','........','.wx..xw.','........','........','........','........'],O,0,0)});b.c('cabeca',(-1,26.8,-5.6),(2,3,1.8),PE);b.c('cabeca',(-4.2,23,-4.6),(8.4,3.8,1.6),BA);b.c('cabeca',(-2.6,20.6,-4.4),(5.2,2.8,1.4),BA);b.c('cabeca',(-3,26.4,-4.7),(6,1.2,.9),BA)
    b.c('cabeca',(-4.9,30.2,-4.9),(9.8,2.6,9.8),CI);b.c('cabeca',(-4.5,32.2,-4.5),(9,2.6,9),TU);b.c('cabeca',(-3.6,34.4,-3.6),(7.2,1.8,7.2),CI);b.c('cabeca',(-1.2,31.6,-5.8),(2.4,2.8,1.2),('gema','8ff4ff','1c6a9a'));b.c('cabeca',(-1.5,24,4.2),(4,8,1),CI,rot=(8,0,0))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*6,22,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(4.5,4.2),14,-2.4),(4.2,10,4.8),TU);b.c(n,(x(4.2,5),13,-2.8),(5,2.4,5.6),T2);b.c(n,(x(4.8,3.4),10.4,-1.8),(3.4,3,3.6),PE)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*2.2,12,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(.2,4),3,-2),(4,9,4),CI);b.c(n,(x(-.1,4.6),0,-2.8),(4.6,3.6,5.4),CO)
for n,num,c1,c2,an,a,b in(('montaria_lobo','400 14 0.36 1.4 1.7 1.15 0 0 0 1 0 0','#6d7c94','#9fdcff',H4,'Lobo Gigante','Giant Wolf'),('montaria_cavalo','600 14 0.31 1.5 1.9 1.1 0 0 0 1 0 0','#4a3226','#c4ccd8',H4,'Cavalo de Guerra','War Horse'),
 ('montaria_cervo','400 14 0.33 1.4 2.0 1.1 0 0 0 1 0 0','#cedcf0','#d8a83c',H4,'Cervo do Luar','Moonlight Stag'),('caravaneiro','400 2 0.28 0.8 2.1 1 0 0 0 1 0 0','#b8542a','#e8c060',H4,'Caravaneiro','Caravan Master')):
    g,im=FERAS[n];im.save(f'/tmp/f_{n}.png');monstro3d(n,f'/tmp/f_{n}.png',g);acresc('monstros.txt',f'{n} {num} {c1} {c2} {an} -');pt[f'entity.{M}.{n}'],en[f'entity.{M}.{n}']=a,b
