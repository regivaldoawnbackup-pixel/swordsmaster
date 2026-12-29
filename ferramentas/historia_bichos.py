# A campanha (6.0): Íris, os Enferrujados, o Colecionador, o Reflexo e a Ferrugem; usado por porta.py depois de montarias.py
FE=('metal','8a4a2a');F2=('metal','5c301c');FC=('metal','c0703a');CZ=('metal','4f9a86');CZ2=('metal','2f6458');OCO=('estrela','140806','ff8a3c');BRA=('brilho','ffe0a0','ff7a2a');TRA=('pano','4a3428','7a5a40')
_AG=('metal','8c7a6c');_AG2=('metal','b48a60')
def _quebrada(b,o,x,y,z,h,l=3.2,rot=(0,0,0),m=None,cabo=True):
    """lâmina velha, partida na ponta"""
    m=m or FC;pv=(x,y,z);b.c(o,(x-l/2,y,z-.5),(l,h,1),m,rot=rot,pv=pv);b.c(o,(x-l/2,y+h,z-.5),(l*.55,h*.16,1),m,rot=rot,pv=pv)
    if cabo:b.c(o,(x-l*.95,y-1.2,z-.9),(l*1.9,1.4,1.8),F2,rot=rot,pv=pv);b.c(o,(x-.6,y-5,z-.6),(1.2,4,1.2),TRA,rot=rot,pv=pv)
@fera
def enferrujado(b):
    O={'x':'120604','o':'ff9a3c','w':'ffe0a0'}
    b.osso('corpo','raiz',(0,23,0),(6,0,0));b.c('corpo',(-3.6,13,-2),(7.2,10,4),OCO);b.c('corpo',(-5,17,-3),(10,6.5,6),FE);b.c('corpo',(-1.4,15,-3.4),(3.6,4,1),FC);b.c('corpo',(-4.4,12,-2.6),(8.8,2.2,5.2),F2);b.c('corpo',(2.6,20.6,-3.6),(3,3.4,1),CZ);b.c('corpo',(-4.4,5.4,-2.4),(3.6,7,1),TRA);b.c('corpo',(.6,3.8,-2.4),(3.4,8.4,1),TRA);b.c('corpo',(-4,5,2),(8,8,1),TRA)
    b.osso('cabeca','corpo',(0,24,0));b.c('cabeca',(-3.2,24.6,-3.2),(6.4,6.6,6.4),OCO);b.c('cabeca',(-4,24,-4.2),(8,8.4,8),FE,dec={'north':(['........','..x.....','xxxxxxxx','xowxxowx','xxxxxxxx','.x.xx.x.','.x.xx.x.','...x....'],O,0,0)});b.c('cabeca',(-4.4,31.6,-4.6),(8.8,1.6,8.8),F2);b.c('cabeca',(1.4,33,-3),(1.8,4.4,1.8),FC,rot=(0,0,-14),pv=(2,33,-2));b.c('cabeca',(-4.6,26.4,-1.4),(1,4,3),CZ)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*6,22,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(4.8,2.6),11.5,-1.3),(2.6,10.5,2.6),OCO);b.c(n,(x(4.4,4.2),19,-2.6),(4.2,4.8,5.2),FE if s<0 else CZ);b.c(n,(x(4.5,3.4),11,-1.8),(3.4,4.6,3.6),F2)
    _quebrada(b,'braco_esquerdo',7.4,22,1.4,7,2,(20,0,-26),FC,False)
    b.osso('arma','braco_direito',(-6,12,0),(74,0,0));_arma(b,'arma',-6,6,0,28,11)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*2.4,12,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(1,2.8),5,-1.4),(2.8,7.4,2.8),OCO);b.c(n,(x(.4,4.2),0,-2.8),(4.2,6,5.4),FE if s>0 else F2)
@fera
def colecionador(b):
    O={'x':'0a0604','o':'ffcf5a','w':'ffffff'};CP=('pano','2c2630','b8863a')
    b.osso('corpo','raiz',(0,30,0),(12,0,0));b.c('corpo',(-7,20,-5),(14,16,10),CP);b.c('corpo',(-8,33,-6),(16,4,12),F2);b.c('corpo',(-6,24,-5.8),(12,2.4,1),('metal','b8863a'));b.c('corpo',(-7.6,6,-5.4),(15.2,15,10.8),CP);b.c('corpo',(-4,26,-6.2),(2.6,2.6,1),BRA);b.c('corpo',(2,29,-6.2),(2,2,1),('gema','8ff4ff','1c6a9a'))
    # nas costas, um leque de espadas dos outros
    b.osso('halo','corpo',(0,30,6));b.c('halo',(-7,18,5),(14,16,6),('pelo','4a3626'));b.c('halo',(-7.6,24,4.6),(15.2,2,6.8),('metal','b8863a'))
    M=(('metal','c4ccd8'),FC,('metal','8f6ad8'),CZ,('metal','d8b040'),FE,('metal','6fb0e8'),('metal','c4ccd8'),('metal','b04a4a'))
    for i,m in enumerate(M):
        g=-56+i*14;h=(20,25,22,28,31,27,23,26,19)[i];_quebrada(b,'halo',-6+i*1.5,31,7+(i%3)*1.2,h,2.8,(-6,0,-g),m)
    b.osso('cabeca','corpo',(0,36,-3));b.c('cabeca',(-4,36,-7),(8,9,8),OCO);b.c('cabeca',(-5,35.5,-8),(10,11,10),CP,dec={'north':(['..........','.xxxxxxxx.','xxxxxxxxxx','xxowxxwoxx','xxxxxxxxxx','xxxxxxxxxx','.xxxxxxxx.','..xxxxxx..'],O,0,1)});b.c('cabeca',(-6,45,-9),(12,1.6,12),('pelo','4a3626'));b.c('cabeca',(-3.8,46.4,-6.6),(7.6,5.4,7.6),('pelo','4a3626'));b.c('cabeca',(-4,46.4,-7),(8,1.6,8.4),('metal','b8863a'));_quebrada(b,'cabeca',3.6,47,-2,9,1.6,(0,0,-30),('metal','c4ccd8'),False)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*9,34,0),(-14,0,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(7.4,5),12,-2.5),(5,22,5),CP);b.c(n,(x(6.8,7),31,-4),(7,5,8),F2);b.c(n,(x(7.2,5.4),9,-2.8),(5.4,5,5.6),FE)
        if s>0:
            for k in(-1,0,1):b.c(n,(x(8.6+k*1.5,1),3,-1),(1,7,1.4),FC,rot=(0,0,k*7),pv=(x(8.6,1),9,0))
    b.osso('arma','braco_direito',(-10,10,0),(78,0,0));_arma(b,'arma',-10,2,0,44,18)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*4,16,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(1.6,4.6),4,-2.3),(4.6,13,4.6),OCO);b.c(n,(x(1,6),0,-4.4),(6,5,8.4),F2)
@fera
def reflexo(b):
    """quem luta com você é você, feito de espelho e ferrugem"""
    VI=('gema','bfe8ff','2a5a7a');V2=('metal','a8c8dc');RA=('brilho','ffffff','8fd8ff');O={'x':'08141c','o':'ff7a2a','w':'ffffff'}
    b.osso('corpo','raiz',(0,24,0));b.c('corpo',(-4,12,-2),(8,12,4),VI);b.c('corpo',(-4.6,17,-2.8),(6,6,5.6),V2);b.c('corpo',(1.8,12.6,-2.6),(2.8,8,5.2),FE);b.c('corpo',(-.5,12.4,-2.4),(1,11,.6),RA,rot=(0,0,16),pv=(0,18,-2))
    b.osso('cabeca','corpo',(0,24,0));b.c('cabeca',(-4,24,-4),(8,8,8),VI,dec={'north':(['........','........','........','.ww..oo.','.ww..oo.','........','........','........'],O,0,0)});b.c('cabeca',(.4,27,-4.4),(4,5.4,8.8),FE);b.c('cabeca',(-4.4,30.4,-4.4),(5,2,8.8),V2);b.c('cabeca',(-.3,24,-4.6),(.6,8,.6),RA)
    for i in range(6):b.c('corpo',((-9,8,-10,10,-7,9)[i],(27,30,18,16,33,23)[i],(3,4,2,3,5,5)[i]),(1.6,(5,6,4,5,4,6)[i],.6),VI if i%2 else V2,rot=(0,0,(20,-24,-14,30,40,-8)[i]))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*5,22,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(4,4),12,-2),(4,12,4),VI if s<0 else FE);b.c(n,(x(3.7,4.7),19.6,-2.5),(4.7,4.8,5),V2 if s<0 else F2)
    b.osso('arma','braco_direito',(-6,13,0),(76,0,0));_arma(b,'arma',-6,6,0,32,13)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*2,12,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(0,4),0,-2),(4,12,4),VI if s<0 else FE);b.c(n,(x(-.3,4.6),0,-2.6),(4.6,4,5.2),V2 if s<0 else F2)
@fera
def ferrugem(b):
    """A Ferrugem: um corpo feito das lâminas que ela comeu, oco, com uma brasa que nunca apaga"""
    O={'x':'0c0402','o':'7af0d8','w':'ffffff'}
    b.osso('corpo','raiz',(0,36,0),(10,0,0));b.c('corpo',(-7,28,-5),(14,22,10),OCO);b.c('corpo',(-2.6,37,-5.8),(5.2,6,1.4),BRA)
    for y,wd,m in((28,17,F2),(33,19,FE),(38.6,22,F2),(44,25,FE),(49,27,FC)): # costelas de chapa, abertas na frente
        b.c('corpo',(-wd/2,y,-7),(wd/2-3.4,3.6,14),m);b.c('corpo',(3.4,y,-7),(wd/2-3.4,3.6,14),m);b.c('corpo',(-3.6,y,4),(7.2,3.6,3.4),F2)
    b.c('corpo',(-6.6,24,-5.6),(13.2,4.6,11.2),CZ2);b.c('corpo',(-8.6,6,-5),(5,19,1),TRA);b.c('corpo',(-2.5,3,-5.6),(5,22,1),TRA);b.c('corpo',(3.8,8,-5),(5,17,1),TRA);b.c('corpo',(-8,4,5),(16,21,1),TRA)
    b.c('corpo',(-13,51,-7),(26,3,14),F2);b.c('corpo',(-10,33,-7.5),(3,8,1),CZ);b.c('corpo',(6,45,-7.5),(5,4,1),CZ);b.c('corpo',(8,29,-7.4),(2,7,1),CZ)
    # a corcova: espadas cravadas, cada uma de alguém
    b.osso('halo','corpo',(0,50,6))
    MM=(FC,FE,('metal','8c7a6c'),CZ,FC,('metal','b48a60'),FE,('metal','8c7a6c'),CZ,FC,FE)
    for i,m in enumerate(MM):
        g=-75+i*15;h=(22,28,25,34,30,40,31,36,24,29,21)[i];_quebrada(b,'halo',-10+i*2,48+4*math.cos(math.radians(g)),6+(i%3)*2.4,h,4,(-16-(i%3)*8,0,-g),m)
    b.osso('cabeca','corpo',(0,52,-6),(-8,0,0));b.c('cabeca',(-5,52,-12),(10,11,10),OCO);b.c('cabeca',(-6.4,51,-13.6),(12.8,13,12),FE,dec={'north':(['.............','...x.........','.xxxxxxxxxxx.','xxoowxxxwooxx','xxoooxxxoooxx','.xxxxxxxxxxx.','...xx...xx...','..xxxxxxxxx..','..x.x.x.x.x..','...x.x.x.x...'],O,0,1)});b.c('cabeca',(-7,62,-14),(14,2.4,13),F2);b.c('cabeca',(-1.4,63,-14.6),(2.8,7,2.4),CZ)
    for s in(-1,1):
        b.c('cabeca',(s*7-1.5,58,-9),(3,3,3),F2);b.c('cabeca',(s*8.6-1.2,59,-9),(2.4,20,2.4),FC,rot=(-12,0,-s*28),pv=(s*8.6,59,-8));b.c('cabeca',(s*8.6-1.8,58.4,-9.6),(3.6,3,3.6),FE,rot=(-12,0,-s*28),pv=(s*8.6,59,-8))
    for i in range(5):b.c('cabeca',(-5+i*2.2,44.6-(i%2)*2.4,-12.8),(1.3,7,1.2),CZ if i%2 else F2)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*15,49,0),(-10,0,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(12.6,6.4),25,-3.2),(6.4,24,6.4),OCO);b.c(n,(x(11,11),44,-6.6),(11,9,13.2),FE);b.c(n,(x(12,10),52,-5),(10,2.4,10),F2);b.c(n,(x(11.8,8),34,-4),(8,4,8),FC);b.c(n,(x(11.4,9),20,-4.6),(9,12,9.2),F2 if s<0 else FE)
        for k in range(3):b.c(n,(x(14+k*2.6,1.6),52,-3+k*2),(1.6,7+k*3,1.6),FC,rot=(0,0,-s*(14+k*13)),pv=(x(14+k*2.6,1.6),52,-2))
        if s>0:
            for k in range(4):b.c(n,(11.4+k*2.6,7,-5.4+(k%2)*1.6),(1.9,14,2.2),FC if k%2 else CZ,rot=(-10,0,-(k-1.5)*7),pv=(15.5,20,-3))
            b.c(n,(10.8,9,2),(2,12,2.2),FC,rot=(16,0,14),pv=(12,20,2))
    b.osso('arma','braco_direito',(-16,20,0),(96,0,0));b.ix['arma']['cubes'].append({'origin':[-16,6,-15],'size':[0,72,30],'uv':{}})
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*6,27,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(2.4,6.6),13,-3.2),(6.6,15,6.6),OCO);b.c(n,(x(1.6,9),17,-5),(9,9,9.6),FE if s>0 else F2);b.c(n,(x(1.8,8.6),3,-3.6),(8.6,12,8.4),F2 if s>0 else FE);b.c(n,(x(1,10),0,-8.4),(10,4.4,13.6),FE)
        for k in range(3):b.c(n,(x(1.6+k*3,2.4),0,-11.4),(2.4,3,3.6),FC)
@fera
def iris(b):
    PE=('liso','b87850');CA=('pelo','2a1a3a');CO=('pano','2f4a6b','e8c060');C2=('pano','e8dcc0','b8863a');OU=('metal','d8a83c');BO=('liso','4a2f1c');O={'x':'1a0f0a','w':'ffffff','g':'3a8c7a'}
    b.osso('corpo','raiz',(0,24,0));b.c('corpo',(-3.8,12,-2),(7.6,12,4),C2);b.c('corpo',(-4.4,12.6,-2.6),(3.4,11.8,5.2),CO);b.c('corpo',(1,12.6,-2.6),(3.4,11.8,5.2),CO);b.c('corpo',(-4.2,11,-2.7),(8.4,2,5.4),BO);b.c('corpo',(-1,11,-3.1),(2,2,.8),OU);b.c('corpo',(-4.6,3.4,-2.6),(3.4,8,5.2),CO);b.c('corpo',(1.2,3.4,-2.6),(3.4,8,5.2),CO);b.c('corpo',(-3.4,22.4,-3.2),(6.8,2.2,6.4),('pano','a83c3c','e8c060'));b.c('corpo',(1.4,13,-3.4),(2.4,9.6,1),('pano','a83c3c','e8c060'))
    # rolos de mapa às costas, bússola no cinto
    b.c('corpo',(-5.4,14,2.6),(11,2.6,2.6),('pano','e8dcc0'),rot=(0,0,18),pv=(0,16,3));b.c('corpo',(-5.4,17.6,2.8),(11,2.2,2.2),('pano','d0b88c'),rot=(0,0,18),pv=(0,19,3));b.c('corpo',(-1,13,2.2),(1.6,11,3.6),BO,rot=(0,0,0));b.c('corpo',(3.4,9,-3),(2.6,2.6,1.2),OU);b.c('corpo',(4.1,9.7,-3.3),(1.2,1.2,.6),('gema','8ff4ff','1c6a9a'))
    b.osso('cabeca','corpo',(0,24,0));b.c('cabeca',(-4,24,-4),(8,8,8),PE,dec={'north':(['........','........','........','........','.wg..gw.','........','...xx...','........'],O,0,0)})
    b.c('cabeca',(-4.4,29.6,-4.4),(8.8,3,8.8),CA);b.c('cabeca',(-4.4,24.6,.6),(8.8,6,3.8),CA);b.c('cabeca',(-4.5,26,-4.5),(1.6,5,5),CA);b.c('cabeca',(3.2,27.4,-4.5),(1.4,3.6,4),CA);b.c('cabeca',(-1.6,16,3.4),(3.2,10,2),CA,rot=(8,0,0));b.c('cabeca',(-1.9,17,3.2),(3.8,1.4,2.4),OU,rot=(8,0,0));b.c('cabeca',(-3.4,30.4,-5),(6.8,1.8,1),OU);b.c('cabeca',(-2.8,29.9,-5.4),(2.2,2.2,.8),('gema','8ff4ff','1c6a9a'));b.c('cabeca',(.6,29.9,-5.4),(2.2,2.2,.8),('gema','8ff4ff','1c6a9a'))
    b.c('cabeca',(3.4,24.4,-3),(1,3,2),FC) # a primeira mancha de ferrugem, no pescoço
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*5,22,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(4,3.4),14,-1.8),(3.4,10,3.6),CO);b.c(n,(x(3.7,4),13.4,-2.1),(4,2,4.2),C2);b.c(n,(x(4.2,3),11,-1.6),(3,3,3.2),PE)
    b.c('braco_esquerdo',(4.4,6,-2.6),(3.2,5,3.2),('brilho','fff0b0','ffa030'));b.c('braco_esquerdo',(4,10.4,-3),(4,1,4),OU);b.c('braco_esquerdo',(4,5.4,-3),(4,.8,4),OU)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*2,12,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(.2,3.6),3,-1.8),(3.6,9,3.6),C2);b.c(n,(x(0,4),0,-2.4),(4,4.6,5),BO)
LAMINA['enferrujado']='terra+fogo';LAMINA['colecionador']='terra';LAMINA['reflexo']='gelo+agua';LAMINA['ferrugem']='corroida'
for n,num,c1,c2,an,sq,a,b in(
 ('enferrujado','130 14 0.29 0.8 2.1 1 0 1 0 0.3 55 130','#8a4a2a','#ff9a3c',H4,'gema_terra*1*2,poeira_alma*0*1','Enferrujado','Rustbound'),
 ('colecionador','900 24 0.27 1.1 2.8 0.88 0 1 0 0.8 260 500','#2a2430','#c0703a',H4,'moeda_alma*5*9,essencia*1*1,gema_terra*3*6','Colecionador','The Collector'),
 ('reflexo','420 20 0.34 0.8 2.1 1 0 0 0 0.4 160 320','#5a9ac0','#c8f0ff',H4,'gema_gelo*2*4,gema_agua*1*3','Reflexo','Reflection'),
 ('ferrugem','19000 48 0.3 2.6 4.9 1.15 1 1 1 1.0 8500 8500','#5c301c','#8ff0e0',H4,'memoria_ferrugem*2*3,gema_terra*18*32,gema_fogo*14*28,essencia*6*10','A Ferrugem','The Rust'),
 ('iris','400 2 0.28 0.8 1.95 1 0 0 0 1 0 0','#2c4a7a','#ffc85a',H4,'-','Íris','Iris')):
    g,im=FERAS[n];im.save(f'/tmp/f_{n}.png');monstro3d(n,f'/tmp/f_{n}.png',g);acresc('monstros.txt',f'{n} {num} {c1} {c2} {an} {sq}');pt[f'entity.{M}.{n}'],en[f'entity.{M}.{n}']=a,b
    if n!='iris':o=f'ovo_{n}';pt[f'item.{M}.{o}'],en[f'item.{M}.{o}']='Ovo de '+a,b+' Spawn Egg';w(f'assets/{M}/models/item/{o}.json',{'parent':'minecraft:item/template_spawn_egg'})
