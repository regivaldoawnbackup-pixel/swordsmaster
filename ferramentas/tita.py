# 6.5: o Titã das Eras, meio corpo de pedra que sai do abismo. 6,4 unidades por bloco (a escala é 2,5). Usado por porta.py depois de historia_bichos.py
@fera
def tita_eras(b):
    P1=('pedra','4c566c');P2=('pedra','343c50');P3=('pedra','66728c');RU=('runa','3e485e','6fe8ff');VE=('veias','3a4256','ffb04a');OU=('metal','c89838');O2=('metal','8a5a20');NU=('brilho','fff6d0','ffb43a');OCO=('estrela','080a14','5ae0ff');MU=('pelo','4a6a3a');AC=('metal','8c9ab4');GE_=('gema','8ff4ff','1c6a9a')
    # da cintura para baixo é montanha
    b.osso('raiz2','raiz',(0,0,0));b.c('raiz2',(-34,0,-26),(68,36,52),P2);b.c('raiz2',(-40,8,-30),(80,16,60),VE)
    for x,z,h in((-40,-10,30),(38,-6,34),(-24,-32,26),(22,-34,28),(0,28,40),(-34,20,36),(34,20,30)):b.c('raiz2',(x-8,0,z-8),(16,h,16),P1)
    b.osso('corpo','raiz',(0,40,0))
    b.c('corpo',(-28,34,-20),(56,28,40),P2);b.c('corpo',(-26,40,-23),(52,8,46),RU);b.c('corpo',(-24,52,-24),(48,6,48),O2)
    # tronco em placas, com o vão do núcleo no peito
    b.c('corpo',(-42,62,-22),(84,20,46),P1);b.c('corpo',(-48,82,-24),(28,40,50),P1);b.c('corpo',(20,82,-24),(28,40,50),P1);b.c('corpo',(-20,82,-6),(40,40,32),P2);b.c('corpo',(-22,116,-26),(44,14,52),P1);b.c('corpo',(-50,122,-22),(100,14,46),P3)
    b.c('corpo',(-21,82,-8),(42,36,4),OCO)
    b.osso('nucleo','corpo',(0,100,-14));b.c('nucleo',(-9,91,-21),(18,18,14),NU);b.c('nucleo',(-7,93,-23),(14,14,18),NU,rot=(0,0,45));b.c('nucleo',(-12,98.500,-20),(24,3,10),OU);b.c('nucleo',(-1.500,88,-20),(3,24,10),OU)
    for s in(-1,1): # costelas de ouro que seguram o núcleo
        for i in range(4):b.c('corpo',(s*13-(7 if s>0 else 5)+(0 if s>0 else -2),85+i*8.500,-27),(14,4,7),OU,rot=(0,s*16,s*(8-i*5)))
        b.c('corpo',(s*34-12,86,-29),(24,30,6),RU);b.c('corpo',(s*34-14,112,-30),(28,6,8),O2);b.c('corpo',(s*33-10,66,-26),(20,12,5),VE)
        b.c('corpo',(s*46-8,96,-14),(16,26,30),P2)
    for x,y,z,w,h in((-40,136,4,18,5),(16,136,-10,22,4),(-14,130,20,24,6),(38,136,8,10,7),(-46,118,20,14,8)):b.c('corpo',(x,y,z),(w,h,14),MU)
    for i in range(7):y=72+i*9;b.c('corpo',(-5,y,24),(10,7,8+abs(3-i)*-1.500+6),P3);b.c('corpo',(-2,y+2,34),(4,5,8),AC,rot=(-30,0,0))
    # cabeça: capacete de rocha, barba de correntes e uma coroa de espadas
    b.osso('cabeca','corpo',(0,134,-6));O={'x':'05070e','o':'8ff4ff','w':'ffffff'}
    b.c('cabeca',(-17,136,-24),(34,32,36),P1);b.c('cabeca',(-14,130,-20),(28,8,28),P2);b.c('cabeca',(-19,160,-26),(38,8,40),P3);b.c('cabeca',(-19.500,146,-27),(8,16,10),P3);b.c('cabeca',(11.500,146,-27),(8,16,10),P3)
    b.c('cabeca',(-13,150,-25.500),(26,9,3),OCO);b.c('cabeca',(-11,152,-26.500),(8,4.500,2),('brilho','e8ffff','5ae0ff'));b.c('cabeca',(3,152,-26.500),(8,4.500,2),('brilho','e8ffff','5ae0ff'));b.c('cabeca',(-3,142,-28),(6,18,6),P3);b.c('cabeca',(-11,138,-25.500),(22,5,2),OCO)
    for x in(-9,-3,3,9):b.c('cabeca',(x-1.500,138,-26.500),(3,3,2),P3)
    for x,h in((-13,20),(-7,28),(0,34),(7,26),(13,18)):
        for k in range(int(h//6)):b.c('cabeca',(x-2+(k%2)*.6,132-k*6,-26+(k%2)),(4,5,4),AC if k%3 else OU)
    b.c('cabeca',(-21,166,-28),(42,6,44),OU);b.c('cabeca',(-4,164,-30.500),(8,10,3),GE_)
    for x,z,h,rz,m in((-17,-22,26,10,AC),(-8,-25,34,4,AC),(2,-25,42,-2,OU),(11,-24,30,-6,AC),(18,-18,22,-12,AC),(-19,4,24,14,O2),(19,4,26,-14,AC),(-8,13,20,6,AC),(9,13,22,-6,O2)):
        pv=(x,170,z);b.c('cabeca',(x-2.500,170,z-1),(5,h,2),m,rot=(-6 if z<0 else 8,0,rz),pv=pv);b.c('cabeca',(x-1.200,170+h,z-1),(2.400,5,2),m,rot=(-6 if z<0 else 8,0,rz),pv=pv);b.c('cabeca',(x-5,172,z-1.600),(10,2.400,3.200),O2,rot=(-6 if z<0 else 8,0,rz),pv=pv)
    for s in(-1,1):b.c('cabeca',(s*22-5,150,-14),(10,20,14),P2);b.c('cabeca',(s*26-3,160,-12),(6,26,6),P3,rot=(0,0,-s*24),pv=(s*26,160,-9))
    # braços: ombro, antebraço e punho; o osso "ponta" marca onde o punho toca o chão
    for n,s in(('direito',-1),('esquerdo',1)):
        X=s*62;x=lambda a,w,c=X:c+(a if s>0 else -a-w)
        b.osso('braco_'+n,'corpo',(s*56,128,0))
        b.c('braco_'+n,(x(-14,30),112,-17),(30,30,34),P1);b.c('braco_'+n,(x(-16,34),134,-19),(34,8,38),OU);b.c('braco_'+n,(x(-10,24),142,-13),(24,8,26),P3);b.c('braco_'+n,(x(-12,26),104,-14),(26,12,28),RU)
        for k,(dx,h) in enumerate(((-6,20),(4,28),(13,18))):b.c('braco_'+n,(x(dx,6),146,-3),(6,h,6),P2,rot=(0,0,-s*(6+k*10)),pv=(x(dx,6)+3,146,0))
        b.c('braco_'+n,(x(-9,20),72,-10),(20,34,20),P2);b.c('braco_'+n,(x(-11,24),84,-12),(24,8,24),VE)
        b.osso('antebraco_'+n,'braco_'+n,(X,70,0))
        b.c('antebraco_'+n,(x(-9,20),62,-10),(20,16,20),O2);b.c('antebraco_'+n,(x(-12,26),26,-13),(26,38,26),P1);b.c('antebraco_'+n,(x(-14,30),44,-15),(30,8,30),RU);b.c('antebraco_'+n,(x(-13,28),28,-14.500),(28,7,29),OU)
        for k in range(3):b.c('antebraco_'+n,(x(12,6),30+k*11,-4),(6,14,8),P3,rot=(0,0,-s*28),pv=(x(12,6)+3,30+k*11,0))
        b.c('antebraco_'+n,(x(-13,8),52,6),(8,14,8),MU)
        b.osso('mao_'+n,'antebraco_'+n,(X,26,0))
        b.c('mao_'+n,(x(-13,28),4,-14),(28,22,28),P2);b.c('mao_'+n,(x(-15,31),18,-16),(31,7,32),O2)
        for k in range(4):b.c('mao_'+n,(x(-13+k*7,6.400),0,-18),(6.400,17,9),P3);b.c('mao_'+n,(x(-12+k*7,4.400),12,-19.500),(4.400,4,3),NU if k%3==0 else AC)
        b.c('mao_'+n,(x(-19,8),4,-10),(8,15,12),P3);b.c('mao_'+n,(x(-7,16),24,-17.500),(16,4,4),('gema','ffd98a','a0601c'))
        b.osso('ponta_'+n,'mao_'+n,(X,0,0))
@fera
def tita_parte(b):b.osso('corpo','raiz',(0,0,0));b.c('corpo',(-.5,0,-.5),(1,1,1),('pedra','4c566c'))
if 'TITA_SO' not in globals():
    for n,num,c1,c2,an,sq,a,b in(
     ('tita_eras','900 50 0 10 26 2.5 1 0 1 1.0 12000 12000','#4c566c','#6fe8ff','olhar','coracao_eras*1*2,reinita*8*14,ferro_celeste*6*10,essencia*8*14,joia_6*1*1','Titã das Eras','Titan of Ages'),
     ('tita_parte','450 1 0 5 4.4 1 1 0 0 1 0 0','#4c566c','#6fe8ff','olhar','-','Punho do Titã',"Titan's Fist")):
        g,im=FERAS[n];im.save(f'/tmp/f_{n}.png');monstro3d(n,f'/tmp/f_{n}.png',g);acresc('monstros.txt',f'{n} {num} {c1} {c2} {an} {sq}');pt[f'entity.{M}.{n}'],en[f'entity.{M}.{n}']=a,b
        if n=='tita_eras':o=f'ovo_{n}';pt[f'item.{M}.{o}'],en[f'item.{M}.{o}']='Ovo de '+a,b+' Spawn Egg';w(f'assets/{M}/models/item/{o}.json',{'parent':'minecraft:item/template_spawn_egg'})
