# As 16 espadas em 5 níveis, as fusões e a Trindade. Cada elemento tem lâmina, guarda, pomo e um traço que passa para a fusão
import forja as F
from forja import *
OURO=['5a3210','8a5418','c08a24','e8bc3c','fff0a0'];PRATA=['3a4256','5e6a84','8c9ab4','c0cce0','f4f8ff'];COBRE=['3e1e10','6e3a1e','a05c30','cc8850','f2c090'];FERRO=['22252e','3c414e','5c6374','868fa2','b8c2d2']
NOITE=['0c0a14','201b30','3a3254','645a8c','a49cd4'];BRONZE=['24100c','451a10','74301a','a8502a','e08a48'];OSSO=['3a2c24','6c5848','a8907a','dcc8a8','fff6dc'];ACO=['1a1d26','343a48','5a6476','8e9cb0','d4e0ee']
CL=(.78,.84,.90,.95,1);WL=(.80,.87,.93,.97,1);GL=(.60,.70,.80,.90,1)
def Bl(q,n,y0=33):return [(x*WL[n-1],y0+(y-y0)*CL[n-1]) for x,y in q]
def Gu(q,n,y0=28):return [(x*GL[n-1],y0+(y-y0)*(.5+.5*GL[n-1])) for x,y in q]
def nas(p,m):return zip(*np.nonzero(m))
def cruz(p,x,y,a,b,r=1):
    """faísca solta de cinco pontas"""
    x,y=CX+int(round(x*F.K)),int(y*F.K)
    for i in range(-r,r+1):
        for j in range(-r,r+1):
            for k in range(-r,r+1):
                if abs(i)+abs(j)+abs(k)<=r:p._por(x+i,y+j,CZ+k,b if i==j==0 else a,True)
def caco(p,q,r,h=(0,1,1)):esculpe(p,forma(q),h,r)
EL={}
def el(nome,**k):EL[nome]=k
def espinhas(p,n,M,lados,h=(1,2,3,3)):
    esculpe(p,forma(Gu(lados,n),esp(Gu(lados,n))),h,M)
def joia(p,n,G,y=29,x=0,r=4,alt=1.2,z=3):
    r=(2,3,3,4,4)[n-1]*r/4;gema(p,x,y,max(1,round(r)),G,alt,z,2)
def pomoliso(p,n,M,G,q=[(-3,8),(-4,4),(0,-.2),(4,4),(3,8)],g=True):
    esculpe(p,forma(q),(1,2,3),M)
    if g and n>=3:gema(p,0,4,2,G,1.1,3,1)
# ---------- fogo ----------
def lam_fogo(p,n):
    L=[(-5,33),(-6.5,40),(-4.5,46),(-7,53),(-8.5,60),(-6,58.5),(-4,63),(-5,71),(-1.5,79),(1.5,90),(2.5,80),(5.5,72),(4,65),(6.5,61),(8.5,66),(8,57),(5,50),(6.5,43),(5,33)]
    if n<3:L=[(-5,33),(-6,41),(-4.5,48),(-6.5,56),(-4.5,65),(-5,71),(-1.5,79),(1.5,90),(2.5,80),(5.5,72),(4.2,64),(6.8,57),(5,50),(6,43),(5,33)]
    esculpe(p,forma(Bl(L,n)),(0,1,1,2,2,2),EL['fogo']['R'])
    pinta(p,forma(Bl([(-2.5,33),(-3.5,41),(-1.8,47),(-4,55),(-2,63),(-2,70),(.6,81),(1.4,72),(2.6,66),(1.6,58),(3.6,50),(2,42),(2.6,33)],n)),'ffb83c',0)
    if n>1:pinta(p,forma(Bl([(-1.2,33),(-1.8,41),(-.2,48),(-2,56),(-.4,64),(-.2,72),(.5,66),(.6,57),(1.6,50),(.4,42),(1.2,33)],n)),'fff2a8',1 if n>2 else 0)
def gua_fogo(p,n,M,G):
    espinhas(p,n,M,[(0,24),(-5,24.5),(-11,27),(-15.5,33),(-17,41),(-13,36),(-11.5,41),(-9,35),(-7,38),(-5,33),(0,34)])
    if n>2:b=Gu([(-4,27),(-10,29),(-14,35),(-10,32),(-6,31.5),(-3,31)],n);pinta(p,forma(b,esp(b)),G[2],0)
    joia(p,n,G)
def ext_fogo(p,n):
    for i,(x,y) in enumerate(((-11,66),(11,75),(-9,80),(12,52))[:n-1]):
        c=[(x-1.4,y-2),(x-1.8,y),(x,y+4.5),(x+1.8,y),(x+1.4,y-2)];caco(p,c,['c0300c','f8701c','ffb83c','ffe890'],(0,1))
el('fogo',R=['7a1010','b01c14','de3a18','f8701c','ffa234'],V=('ffb83c','fff2a8'),M=BRONZE,G=['8a1808','d83c10','ff8a20','ffd050','fffbd8'],C=(['2c0f0c','4e1c14','6e2c1c'],['a8502a','e08a48','ffb870']),lam=lam_fogo,gua=gua_fogo,pom=pomoliso,ext=ext_fogo)
# ---------- gelo ----------
def cristal(p,q,meio,h,R):
    m=forma(q);d=nd.distance_transform_edt(np.pad(m,1))[1:-1,1:-1]
    for x,y in nas(p,m):
        X=x-CX;l=X-meio(y/F.K)*F.K;t=3 if l<-.6 else 1 if l>.6 else 4
        if d[x,y]<=1.01:t=4 if l<0 else 0
        if t in(3,1) and (y+int(X*1.5))%17 in(3,4):t+=1
        k=min(h,int(d[x,y]*.62))
        for z in range(-k,k+1):p._por(x,y,CZ+z,R[t])
def lam_gelo(p,n):
    R=EL['gelo']['R']
    if n>3:cristal(p,[(-9,34),(-13,44),(-12.5,52),(-7,44),(-4,34)],lambda y:-6.5-(y-34)*.33,1,R)
    if n>2:cristal(p,[(4,34),(8,43),(12.5,58),(12.8,49),(9,34)] if n>3 else [(3,34),(7,42),(10,52),(10.4,45),(7.5,34)],lambda y:6.5+(y-34)*.26,1,R)
    if n>1:cristal(p,Bl([(-3,34),(-8,50),(-8.5,63),(-4,58),(0,40)],n),lambda y:-2.5-(y-34)*.19,1,R)
    cristal(p,Bl([(-5,33),(-5.5,60),(-3.5,78),(.5,91),(4.5,74),(5.5,55),(4.5,33)],n),lambda y:.5,3,R)
def gua_gelo(p,n,M,G):
    espinhas(p,n,M,[(0,25),(-6,26),(-12,24),(-18.5,18),(-15,26),(-19.5,29),(-13,31),(-9,35),(-5,33),(0,35)]);joia(p,n,G,30,alt=1.25)
def pom_gelo(p,n,M,G):esculpe(p,forma([(-2.5,8),(-3.5,5),(0,-.4),(3.5,5),(2.5,8)]),(1,2,3),EL['gelo']['R'] if n>2 else M)
def ext_gelo(p,n):
    for x,y,s in((-11.5,72,1),(11,80,.8),(12,66,.7),(-10,84,.6))[:n-1]:caco(p,[(x-1.6*s,y),(x,y+3.4*s),(x+1.6*s,y),(x,y-3.4*s)],EL['gelo']['R'][1:],(0,1))
def brota_gelo(p,n):
    R=EL['gelo']['R'];cristal(p,[(-9,34),(-13,44),(-12.5,52),(-7,44),(-4,34)],lambda y:-6.5-(y-34)*.33,1,R);cristal(p,[(4,34),(8,43),(12.5,58),(12.8,49),(9,34)],lambda y:6.5+(y-34)*.26,1,R);ext_gelo(p,3)
el('gelo',R=['1c4a9a','3a7ed0','6cb8f0','b0e4ff','ffffff'],V=('b0e4ff','ffffff'),M=PRATA,G=['2a1a7a','5a3ad0','8a70ff','c8b8ff','ffffff'],C=(['16244c','24407c','3a62a8'],['5e6a84','8c9ab4','f4f8ff']),lam=lam_gelo,gua=gua_gelo,pom=pom_gelo,ext=ext_gelo,brota=brota_gelo)
# ---------- raio ----------
def lam_raio(p,n):
    R=EL['raio']['R']
    e=[(-7.5,34),(-7.5,47),(-10.5,48),(-5.5,63),(-9,64),(.5,90),(-2.2,68),(1,67),(-3.4,52),(-1.2,51.5),(-2.6,34)]
    d=[(7.5,34),(7.5,43),(10.5,45),(7,56),(10,58),(1.8,90),(1.2,72),(4.6,66),(.6,51),(2.8,50),(2.4,34)]
    z=forma(Bl([(-.9,33),(.9,33),(1.2,50),(-.6,52),(2.4,66.5),(-.2,69),(1.4,84),(-1.4,68),(.8,66.6),(-2.6,51.5),(-.6,49)],n))
    esculpe(p,forma(Bl(e,n)),(0,1,2,2),R);esculpe(p,forma(Bl(d,n)),(0,1,2,2),R)
    if n<3:
        m=forma(Bl([(-3,33),(-3,52),(0,67),(1,86),(3,66),(3,33)],n));m&=~p.v.any(2)
        if m.any():esculpe(p,m,(0,1),R[:3])
    for x,y in nas(p,z):
        for k in(-1,0,1):p._por(x,y,CZ+k*(2 if n<3 else 1),'fff6b0' if (y//3)%2 else 'ffd83a')
def gua_raio(p,n,M,G):
    a=[(0,24),(-7,25),(-14,28),(-14,41),(-11.5,41),(-11.5,32.5),(-9,31.5),(-9,37),(-6.5,37),(-6.5,33),(0,35)]
    if n<3:a=[(0,24),(-7,25),(-14,28),(-14,34),(-11.5,34),(-11.5,32),(-6.5,33),(0,35)]
    espinhas(p,n,M,a)
    if n>2:
        t=Gu([(-15,40),(-15.2,43),(-12.75,46),(-10.3,43),(-10.5,40)],n);esculpe(p,forma(t,esp(t)),(1,2,2),G)
    joia(p,n,G,alt=1.25)
def ext_raio(p,n):
    for q in(((-11,55),(-10,56),(-11,57),(-10,58)),((11,68),(10,69),(11,70),(10,71)),((-7,78),(-8,79),(-7,80)),((13,53),(12,54),(13,55)))[:n-1]:
        for x,y in q:
            for k in(0,1):p._por(CX+int(round(x*F.K)),int(y*F.K)+k,CZ,'ffe45a' if k else 'fff6b0',True)
el('raio',R=['1e1244','3a2284','5a3cc4','8468f0','c0b0ff'],V=('ffd83a','fff6b0'),M=OURO,G=['0a5a8a','1c9ad0','50d8ff','b8f6ff','ffffff'],C=(['1a1236','2c1f5c','44328a'],['8a5418','c08a24','fff0a0']),lam=lam_raio,gua=gua_raio,pom=lambda p,n,M,G:esculpe(p,forma([(-4,8),(-4,4),(-1.5,4.5),(0,0),(1.5,4.5),(4,4),(4,8)]),(1,2,3),M),ext=ext_raio)
# ---------- luz ----------
def lam_luz(p,n):
    q=Bl([(-5,34),(-5,70),(-6.5,73),(0,91),(6.5,73),(5,70),(5,34)],n);j=Bl([(-1.6,40),(-1.6,60),(0,66),(1.6,60),(1.6,40),(0,37)],n)
    m=forma(q,fura=(j,) if n>1 else ());esculpe(p,m,(1,1,2,2),EL['luz']['R'])
    if n>1:
        for x,y in nas(p,forma(j)):p._por(x,y,CZ,['ffe070','fff6c0','ffd040'][(y//2+(x-CX))%3])
    b=forma(q);dd=nd.distance_transform_edt(np.pad(b,1))[1:-1,1:-1]
    if n>1:pinta(p,b&(dd<=1.01),'ffc83c',0)
    if n>3:pinta(p,forma(Bl([(-.8,68),(-.8,72),(-3,72),(-3,74),(-.8,74),(-.8,82),(.8,82),(.8,74),(3,74),(3,72),(.8,72),(.8,68)],n)),'ffc83c',1)
def gua_luz(p,n,M,G):
    if n>2:
        a=Gu([(0,25),(-5,25),(-10,28),(-15,30),(-20.5,37),(-15.5,36),(-18,42),(-12.5,39.5),(-13.5,45),(-8.5,39),(-5,36),(0,36)],n)
        esculpe(p,forma(a,esp(a)),(1,2,2,3),['a8a0b8','ccc8dc','ecebf6','ffffff','ffffff'],textura=lambda x,y,d:-1.6 if (y-abs(x)*.75)%5<1 and abs(x)>4 else 0)
    else:espinhas(p,n,M,[(0,26),(-10,27),(-17,25),(-19,29.5),(-17,34),(-10,32),(0,34)])
    esculpe(p,forma(Gu([(-5.5,25),(-6,31),(-3,37),(3,37),(6,31),(5.5,25),(0,22.5)],n)),(3,3,4,4),M);joia(p,n,G,30,r=3,alt=1.3,z=4)
def pom_luz(p,n,M,G):
    c=lambda r:[(r*np.cos(t),4.6+r*np.sin(t)) for t in np.linspace(0,6.28,40)]
    esculpe(p,forma(c(4.6),fura=(c(2.4),)),(1,1,1),M)
    for x,y in((0,4),(0,5),(-1,5),(1,4),(0,3),(0,6),(-1,4),(1,5)):
        for k in(-1,0,1):p.por(CX+x,y,CZ+k,'fff6c0' if k else 'ffd040')
def ext_luz(p,n):
    for x,y in((-11,62),(11,72),(-9,82),(10,54))[:n-1]:cruz(p,x,y,'ffd040','ffffff')
    if n>4: # auréola
        for t in np.linspace(0,6.283,90):
            X,Z=CX+int(round(9.5*F.K*np.cos(t))),CZ+int(round(6.4*F.K*np.sin(t)));p._por(X,int(50*F.K)+(0),Z,'ffe070' if np.sin(t)*2+np.cos(t)>0 else 'fff6c0')
el('luz',R=['8a94b4','b4c0dc','dce6f8','f6faff','ffffff'],V=('ffc83c','fff6c0'),M=OURO,G=['b03070','e85a9a','ff90c4','ffd0e8','ffffff'],C=(['c8c0d4','e4e0ee','ffffff'],['c08a24','e8bc3c','fff0a0']),lam=lam_luz,gua=gua_luz,pom=pom_luz,ext=ext_luz)
# ---------- sombra ----------
CACOS=([(-5,68.5),(-3,76),(0,72),(1,66)],[(2,66),(5.8,70),(4.8,76),(1.4,73.5)],[(-2.5,77.5),(.5,84.5),(3,80),(1,75)],[(1,85.5),(1.8,91),(3.6,86),(2.6,83)])
SOLTOS=([(-9.5,64),(-8,70),(-6.5,66)],[(8,72),(9.5,77),(10.2,72)],[(8,56),(9.4,61),(10.4,57)],[(-9.5,50),(-8.4,55),(-7.6,51)])
def lam_sombra(p,n):
    R=EL['sombra']['R'];m=[(-5,33),(-6.5,44),(-5.5,58),(-7.5,60),(-4,66),(1,63),(5.5,67),(5.5,50),(6.5,42),(5,33)]
    if n<3:m=[(-5,33),(-6.5,44),(-5,58),(-4,66),(-2,76),(1,86),(3,76),(5,66),(5.5,50),(6.5,42),(5,33)]
    esculpe(p,forma(Bl(m,n)),(0,1,2,2,2),R)
    if n>2:
        for q in CACOS:esculpe(p,forma(Bl(q,n)),(0,1,1),R)
        for q in([(-2,69),(-1.6,73),(-.6,69)],[(3,69),(3.6,73),(4.2,70)],[(.2,78),(.8,82),(1.4,79)]):pinta(p,forma(Bl(q,n)),'e83cff',0)
    pinta(p,forma(Bl([(-.8,34),(-1.6,46),(-.5,56),(-1.6,64),(1,62),(1.4,52),(.4,44),(1,34)],n)),'e83cff' if n>1 else '9a30c8',0)
    if n>1:pinta(p,forma(Bl([(-.6,36),(-.6,60),(.6,60),(.6,36)],n)),'ffa8ff',0)
def olho(p,n,G,y0=28):
    e=(.6,.7,.85,1,1)[n-1]*F.K;a,b=int(6*e),int(4*e)
    for x in range(-a,a+1):
        for y in range(-b,b+1):
            q=(x/(5.2*e))**2+(y/(3.2*e))**2
            if q>1.05:continue
            c='140a20' if q>.72 else '08040c' if x==0 and abs(y)<=e else G[4] if (x,y)==(-1,1) else G[2] if x*x+y*y<=4.2*e*e else G[0]
            for s in(-1,1):
                for k in range(2,int(5+(q<.72))):p._por(CX+x,int(y0*F.K)+y,CZ+s*k if k*F.K<=5 else CZ,c)
def gua_sombra(p,n,M,G):
    espinhas(p,n,M,[(0,22.5),(-7,23.5),(-13,28),(-16.5,36),(-16,45),(-12.5,37),(-8,32.5),(-3,31.5),(0,34.5)]);olho(p,n,G)
def ext_sombra(p,n):
    for q in SOLTOS[:n-1]:caco(p,q,EL['sombra']['R'][1:])
el('sombra',R=['0c0816','1c1230','32204e','543680','8a5cc8'],V=('e83cff','ffa8ff'),M=NOITE,G=['6a1290','b020d8','e83cff','ff90ff','ffc8ff'],C=(['120c1e','221836','38285a'],['3a3254','645a8c','a49cd4']),lam=lam_sombra,gua=gua_sombra,pom=lambda p,n,M,G:esculpe(p,forma([(-3.5,9),(-5,4),(-3,0),(-2.4,4),(0,5),(2.4,4),(3,0),(5,4),(3.5,9)]),(1,2,3),M),ext=ext_sombra)
# ---------- dragão ----------
def lam_dragao(p,n):
    m=[(-4,33),(-5,50),(-6,64),(-5.5,76),(-2,88),(3,92),(3.5,84),(6,84),(4.8,76),(8,74.5),(5.8,67),(9,64.5),(6.2,58),(9,55),(6,49),(8,46),(5,41),(4.6,33)]
    if n<3:m=[(-4,34),(-5,50),(-6,64),(-5.5,76),(-2,88),(3,92),(4.4,80),(6.6,72),(5.4,62),(6.8,54),(5.2,46),(4.6,34)]
    m=forma(Bl(m,n));d=esculpe(p,m,(1,1,2,2,3),EL['dragao']['R'],textura=lambda x,y,d:(.9 if (y+(x//2)*2)%6<2 and d>2 else 0) if n>1 else 0)
    f=forma(Bl([(-4.2,34),(-5.4,50),(-6.4,64),(-5.9,76),(-2.2,88.2),(3,92),(-.2,85),(-3.2,75),(-3.6,64),(-2.6,50),(-1.8,34)],n))&m;pinta(p,f,'ffe0c0',0);pinta(p,f&~(d<=1.01),'e8a890',0)
def gua_dragao(p,n,M,G):
    if n>1:h=Gu([(-4,24),(-9,21),(-15,21.5),(-20,26.5),(-21,34),(-18,29.5),(-13,28),(-6,31)],n);esculpe(p,forma(h,esp(h)),(1,2,3),OSSO)
    if n>2:h=Gu([(-7,29),(-12.5,33),(-14,38.5),(-10,37),(-6,36)],n);esculpe(p,forma(h,esp(h)),(1,1,2),M)
    e=(.78,.84,.92,1,1)[n-1];S=lambda q:[(x*e,30+(y-30)*e) for x,y in q]
    esculpe(p,forma(S([(-3.5,21.5),(-7.5,26),(-8.5,31),(-6,36),(-5.6,42),(-3.4,46.5),(-2.6,41),(0,39.5),(2.6,41),(3.4,46.5),(5.6,42),(6,36),(8.5,31),(7.5,26),(3.5,21.5)])),(2,3,4,4),M)
    pinta(p,forma(S([(-.9,22),(-1.3,30),(-.6,38),(.6,38),(1.3,30),(.9,22)])),M[4],1)
    for s in(-1,1):
        pinta(p,forma(S([(s*1.8,29.6),(s*7,34.8),(s*7.2,33),(s*6.8,30),(s*4,27.6)])),M[0],0);pinta(p,forma(S([(s*2.4,29.5),(s*6.6,33.2),(s*6.4,31),(s*4.2,28.6)])),G[2],1)
        pinta(p,forma(S([(s*1.6,36),(s*2.6,38.4),(s*3.4,37)])),M[0],0)
        for y0,al in((41,6),(37,4)):
            a,b,c=(3.4,5.4,4.2) if y0==41 else (6.2,7.6,7);esculpe(p,forma(S([(s*a,y0),(s*b,y0),(s*c,y0+al)])),(2,3),OSSO[2:])
def ext_dragao(p,n):
    for x,y in((-11,70),(12,78),(-9,84),(13,56))[:n-1]:caco(p,[(x-1.8,y),(x,y+3),(x+1.8,y),(x,y-2)],['7a2010','d8482c','ff9a50','ffe0a0'],(0,1))
def brota_dragao(p,n):
    for y,x in((44,7),(53,8.5),(62,8),(71,7)):caco(p,[(x-3.5,y-3),(x+3.5,y+3.5),(x-3,y+2)],EL['dragao']['R'],(0,1,1))
    ext_dragao(p,3)
el('dragao',R=['3a0818','70122c','a82440','dc4a58','ff9488'],V=('ffe0c0','fff6e8'),M=['3a1c08','74400e','b87a1c','ecb83a','fff0a0'],G=['0a7a60','1cc098','3cffc8','b0ffe8','ffffff'],C=(['2a0a14','4a1222','701e34'],['74400e','b87a1c','ecb83a']),lam=lam_dragao,gua=gua_dragao,pom=lambda p,n,M,G:esculpe(p,forma([(-3,10),(-4.5,6),(-2,1),(3,-.2),(8,2.5),(4,3),(2,5.5),(3.5,10)]),(1,2,2),M),ext=ext_dragao,brota=brota_dragao)
# ---------- água ----------
def lam_agua(p,n):
    # onda que sobe e quebra na ponta
    m=[(-4.5,33),(-6.5,42),(-7.5,52),(-7,62),(-4.5,71),(-.5,79),(3.5,85),(8.5,89.5),(13,89),(14,84.5),(11.5,81),(8.8,82.5),(10.8,85.5),(8,85.8),(5.4,80),(6,72),(7,63),(6.8,52),(6,42),(5,33)]
    if n<3:m=[(-4.5,33),(-6.5,42),(-7.5,52),(-7,62),(-4.5,71),(-.5,79),(6,88),(7.6,80),(7,63),(6.8,52),(6,42),(5,33)]
    m=forma(Bl(m,n));d=esculpe(p,m,(0,1,2,2,3),EL['agua']['R'],textura=lambda x,y,d:(1.2 if (y*.45+np.sin(x*.7)*2.2)%7<1.6 and d>1.5 else 0))
    f=forma(Bl([(-4.5,33),(-6.5,42),(-7.5,52),(-7,62),(-4.5,71),(-.5,79),(3.5,85),(8.5,89.5),(13,89),(8,87.4),(2.4,81),(-2.4,72),(-4.6,62),(-5,52),(-4.2,42),(-2.6,33)],n))&m;pinta(p,f,'e8fbff',0)
    if n>1:
        for a in((-1,40),(1.5,49),(-1.5,58),(1.2,67)):pinta(p,forma(Bl([(a[0]+2.6,a[1]),(a[0]-.6,a[1]+2.6),(a[0]-2.6,a[1]+.4),(a[0]-.4,a[1]+1.2)],n))&m,'c8f4ff',1 if n>3 else 0)
def gua_agua(p,n,M,G):
    a=[(0,24),(-6,24.5),(-12,27),(-16.5,32),(-17.5,38),(-14.5,42),(-10.5,41),(-10,37.5),(-13,37.5),(-13.6,35),(-10.5,32.5),(-5,33),(0,35)]
    if n<3:a=[(0,24),(-6,24.5),(-12,26),(-17,24),(-19,28),(-15,32),(-7,33),(0,35)]
    espinhas(p,n,M,a)
    # concha
    q=[(0,23)]+[(7.4*np.cos(t)*(1.02+.1*np.cos(t*10)),27+9*np.sin(t)*(1.02+.1*np.cos(t*10))) for t in np.linspace(-.35,3.49,60)]
    esculpe(p,forma([((x)*(.6+.4*GL[n-1]),y) for x,y in q]),(2,3,3,4),['3a7a9a','7cc4d8','c0ecf0','f0ffff','ffffff'],textura=lambda x,y,d:-1.5 if int(np.degrees(np.arctan2(y-22,x))//13)%2 else 0);joia(p,n,G,28,r=3,alt=1,z=4)
def ext_agua(p,n):
    for x,y,r in((-12,60,1.7),(12.5,70,2),(-10.5,74,1.3),(12,57,1.2),(-12,80,1))[:n if n>2 else n-1]:
        c=[(x+r*np.cos(t),y+r*np.sin(t)) for t in np.linspace(0,6.28,16)];esculpe(p,forma(c),(1,1),['3a9ad8','8ad8ff','e8fbff'])
el('agua',R=['0c2c6c','1450a4','1e7cd0','3ab0ee','8ce0ff'],V=('c8f4ff','ffffff'),M=OURO,G=['0a6a70','14a8a0','40e8cc','b0fff0','ffffff'],C=(['0c2448','16407a','2468a8'],['8a5418','c08a24','fff0a0']),lam=lam_agua,gua=gua_agua,pom=lambda p,n,M,G:pomoliso(p,n,M,['8ab8c8','c0e0e8','f0ffff','ffffff','ffffff'],[(4.4*np.cos(t),4+4.4*np.sin(t)) for t in np.linspace(0,6.28,30)]),ext=ext_agua)
# ---------- vento ----------
def curva(a,b,k):return lambda y:a+(b-a)*((y-33)/58)**2*k
def lam_vento(p,n):
    # katana vazada: três rasgos por onde o vento assobia
    c=lambda y:-3.6+8.5*(max(0,y-33)/58)**1.9
    ys=np.linspace(33,86,30);m=[(c(y)-.2,y) for y in ys]+[(c(91)+4.6,92)]+[(c(y)+7-(.0 if y<78 else (y-78)*.14),y) for y in ys[::-1]]
    fu=[]
    if n>2:
        for y in(42,54,66)[:n-2]:fu.append(Bl([(c(y)+5.4,y),(c(y+9)+5.2,y+9.6),(c(y+7)+3,y+7),(c(y)+3,y+1)],n))
    m=forma(Bl(m,n),fura=fu);d=esculpe(p,m,(0,1,1,2),EL['vento']['R'])
    f=forma(Bl([(c(y)-.4,y) for y in ys]+[(c(91)+4.6,92)]+[(c(y)+1.7,y) for y in ys[::-1]],n))&m;pinta(p,f,'f4fffc',0)
    if n>1: # hamon
        for x,y in nas(p,m):
            u=(x-CX)/F.K/WL[n-1]-c(33+(y/F.K-33)/CL[n-1])
            if 1.7<u<2.9+np.sin(y*.5/F.K)*.8:
                z=np.nonzero(p.v[x,y])[0];p.v[x,y,z.min()]=p.v[x,y,z.max()]=p.tinta('b8ece0')
def gua_vento(p,n,M,G):
    # tsuba redonda vazada em espiral, vista de lado como disco grosso, e fitas ao vento
    a=[(0,26),(-6,26),(-9.5,27.5),(-9.5,32),(-6,33.5),(0,33.5)];esculpe(p,forma(Gu(a,n),esp(Gu(a,n))),(4,5,5),M)
    a=[(-7,28),(-12,27),(-16.5,30),(-18.5,36),(-15.5,41),(-11.5,39.5),(-12.6,36.5),(-15,37),(-15.2,33.5),(-12,31),(-7,32)]
    if n>2:esculpe(p,forma(Gu(a,n),esp(Gu(a,n))),(1,2,2),EL['vento']['R'][1:])
    joia(p,n,G,29.6,r=3,z=5)
def pom_vento(p,n,M,G):
    esculpe(p,forma([(-3,8.5),(-3.6,5),(-2,2.6),(2,2.6),(3.6,5),(3,8.5)]),(2,3,3),M)
    if n>1:caco(p,[(1,4),(5,3),(8,5),(11,3.4),(14,6),(10.6,6.2),(8,7.6),(5,5.6),(1,6.4)],['3a8c7c','6cc8b4','b0f0e0'],(0,0,0))
    if n>3:caco(p,[(1,3),(4,1),(7,2),(9.6,0),(12.6,1.4),(9.6,2.8),(7,4),(4,3),(1,4.6)],['3a8c7c','6cc8b4','b0f0e0'],(0,0,0))
def ext_vento(p,n):
    for x,y in((-11,66),(10.5,56),(-10,48),(13,74))[:n-1]:
        q=[(x+(r)*np.cos(t),y+r*.8*np.sin(t)) for t,r in zip(np.linspace(0,7.6,34),np.linspace(.3,3.2,34))];q+=[(x+(r-1.2)*np.cos(t),y+(r-1.2)*.8*np.sin(t)) for t,r in list(zip(np.linspace(0,7.6,34),np.linspace(1.3,3.2,34)))[::-1]];caco(p,q,['8cdccc','d8fff6','ffffff'],(0,0))
el('vento',R=['1e6a5c','34a08c','62ccb4','a0ecda','e0fff8'],V=('b8ece0','ffffff'),M=OURO,G=['4a8a10','80c820','b8f048','e4ffa0','ffffff'],C=(['d0dcd8','ecf4f2','ffffff'],['1e6a5c','34a08c','62ccb4']),lam=lam_vento,gua=gua_vento,pom=pom_vento,ext=ext_vento)
# ---------- terra ----------
def lam_terra(p,n):
    # laje quebrada, com raiz e cristal verde nas rachaduras
    m=[(-6.5,33),(-7.5,41),(-6.8,50),(-8.4,52),(-8,63),(-9,66),(-8.4,78),(-9,84),(-5,90),(-1,87.5),(3,91),(7.5,87),(8.6,79),(7.6,71),(9,68),(8.4,56),(7,54),(7.8,44),(6.5,33)]
    m=forma(Bl(m,n));d=esculpe(p,m,(1,2,3,3),EL['terra']['R'],textura=lambda x,y,d:{0:-1,1:.8}.get(int((np.sin(x*2.3+int(y/3)*5.1)*43.7)%1*9),0) if d>1.5 else 0)
    r=[[(-3,33),(-4.4,43),(-1,49),(-3,58),(1,66),(-1.6,75),(1.4,82),(.4,75),(3,66),(-.8,58),(1.2,49),(-2.2,43),(-1,33)],[(1,49),(5.8,55),(6.4,58),(4.4,56),(.6,51)],[(-2,60),(-6,65),(-6.6,68),(-4.6,66),(-1.6,62)],[(1.4,68),(5.6,74),(5.6,76.6),(3.6,75),(.8,70)]]
    if n>1:
        for q in r[:n-1]:pinta(p,forma(Bl(q,n))&m,'4ada3c',-1 if n<4 else 0)
        pinta(p,forma(Bl([(-2.8,36),(-3.4,43),(-.2,49),(-2.2,58),(1.6,66),(-.6,75),(1,80),(.2,75),(2.2,66),(-1.4,58),(.6,49),(-2.6,43)],n))&m,'c8ffa0',0)
    # musgo
    if n>2:
        for x0,y0 in((-8,52),(8.4,68),(-8.6,84),(7,54)):
            for x,y in nas(p,m):
                X,Y=(x-CX)/F.K,y/F.K
                if (X-x0*WL[n-1])**2/9+(Y-33-(y0-33)*CL[n-1])**2/7<1+.5*np.sin(X*3+Y*2):
                    z=np.nonzero(p.v[x,y])[0];p.v[x,y,z.min()]=p.v[x,y,z.max()]=p.tinta(['3c7a24','5aa834'][(x+y)%2])
def gua_terra(p,n,M,G):
    a=[(0,24),(-6,23.5),(-11,25),(-14.5,22.5),(-18.5,26),(-18.5,33),(-15,37),(-11,34.5),(-6,35.5),(0,36)];a=[(0,24),(-6,23.5),(-9,25),(-11,23),(-13.6,24.4),(-15.4,21.6),(-19,25),(-18,29),(-19.4,33),(-16,37.4),(-13.4,35),(-10,36.4),(-7,34),(-4,36.4),(0,36)]
    espinhas(p,n,M,a,(2,3,4,4))
    q=Gu(a,n);m=forma(q,esp(q))
    for x,y in nas(p,m): # veios da pedra
        X,Y=(x-CX)/F.K,y/F.K
        if n>1 and int((np.sin(int(X/2)*3.1+int(Y/2)*7.7)*43.7)%1*7)==0:
            z=np.nonzero(p.v[x,y])[0];c=p.tinta(M[1] if y%2 else M[3]);p.v[x,y,z.min()]=p.v[x,y,z.max()]=c
    if n>2: # raízes
        for s in(-1,1):caco(p,[(s*6,35),(s*9,40),(s*7.4,45),(s*9.4,49),(s*6.6,45),(s*7.6,40.5),(s*3.4,35)],['3a2410','5e3c1c','8a5c30'],(1,2,2))
    joia(p,n,G,29.5,alt=1.1,z=4)
def ext_terra(p,n):
    for x,y,s in((-13,60,1),(13.6,74,1.1),(13,48,.8),(-12.6,76,.8))[:n-1]:caco(p,[(x-2*s,y-1*s),(x-1.4*s,y+1.6*s),(x+1.2*s,y+2*s),(x+2.2*s,y),(x+.6*s,y-2*s)],EL['terra']['R'],(1,1))
def brota_terra(p,n):
    for s in(-1,1):caco(p,[(s*5,36),(s*8.4,42),(s*6.4,48),(s*9,55),(s*5.6,48),(s*6.8,42.5),(s*3,36)],['3a2410','5e3c1c','8a5c30'],(1,2,2))
    ext_terra(p,4)
el('terra',R=['3a3630','5a544a','7e766a','a49c8c','ccc4b0'],V=('4ada3c','c8ffa0'),M=['3a2210','64401e','94663a','c0905a','e8c490'],G=['0e6a20','1ea83c','4ada3c','b0ff90','ffffff'],C=(['2e1c0e','503218','785028'],['3c7a24','5aa834','8ad05a']),lam=lam_terra,gua=gua_terra,pom=lambda p,n,M,G:pomoliso(p,n,M,G,[(-4,8.5),(-5,5),(-3.6,.6),(0,0),(4,1),(5,5),(4,8.5)]),ext=ext_terra,brota=brota_terra)
# ---------- veneno ----------
def lam_veneno(p,n):
    # adaga em forma de presa, com a bolsa de veneno à vista
    c=lambda y:3.4*np.sin((y-33)*.21)*(1-(y-33)/62);ys=np.linspace(33,82,34)
    w=lambda y:5.6*(1-((y-33)/50)**2.3)+.7
    m=[(c(y)-w(y),y) for y in ys]+[(c(84),86)]+[(c(y)+w(y)*.95,y) for y in ys[::-1]]
    m=forma(Bl(m,n));esculpe(p,m,(0,1,2,2,3),EL['veneno']['R'])
    pinta(p,forma(Bl([(c(y)-w(y)*.22,y) for y in ys[:-3]]+[(c(y)+w(y)*.22,y) for y in ys[:-3][::-1]],n))&m,'b8f83c' if n>1 else '7ac028',0)
    if n>2: # serrilha de ferrões
        for y,s in((44,-1),(52,1),(59,-1),(66,1),(73,-1))[:n]:
            q=[(c(y)+s*w(y)*.7,y-2.4),(c(y)+s*(w(y)+3.6),y+3.4),(c(y)+s*w(y)*.7,y+2)];esculpe(p,forma(Bl(q,n)),(0,1),['3a1a5c','6a34a0','a868e0'])
    if n>1: # bolsa
        for y,r in((40,3.2),(48.5,2.4),(56,1.7))[:n-1]:
            X,Y=c(y),y;q=Bl([(X+r*np.cos(t),Y+r*1.15*np.sin(t)) for t in np.linspace(0,6.28,24)],n);esculpe(p,forma(q),(3,4,4),['3a9a10','6cd81c','a8ff3c','e0ff90','ffffff'])
def gua_veneno(p,n,M,G):
    # duas serpentes que olham para fora
    a=[(0,24.5),(-5,24),(-9,27),(-11,32),(-15,33),(-19,30.5),(-22,31),(-21.6,35),(-17.5,38.8),(-12.6,38.6),(-8.6,36),(-6,32.5),(0,34.5)]
    if n<3:a=[(0,24.5),(-5,24),(-11,26),(-17,31),(-19,37),(-14,35),(-8,33),(0,34.5)]
    espinhas(p,n,M,a)
    if n>2:
        for s in(-1,1):
            q=Gu([(s*15,35),(s*17.4,36.4),(s*17.6,34.8),(s*15.6,33.8)],n);pinta(p,forma(q),G[2],0)
            q=Gu([(s*20.4,31.8),(s*21.2,26),(s*18.8,31)],n);esculpe(p,forma(q),(0,1),OSSO[2:])
    joia(p,n,G,29.5,alt=1.3)
def ext_veneno(p,n):
    for x,y,r in((10.5,60,1.7),(-11,68,1.5),(9.5,74,1.1),(-10.6,52,1.2))[:n-1]:
        q=[(x-r,y),(x-r*.7,y-r*.9),(x,y-r*1.2),(x+r*.7,y-r*.9),(x+r,y),(x,y+r*2)];esculpe(p,forma(q),(0,1),['3a9a10','8ae82c','e0ff90'])
el('veneno',R=['143c10','1f661a','2f9426','58c43c','a4f070'],V=('b8f83c','f0ffb0'),M=['2a1244','4a2478','7440b0','a070dc','d8b8ff'],G=['3a9a10','6cd81c','a8ff3c','e0ff90','ffffff'],C=(['1c0e2e','34194f','502a78'],['1f661a','2f9426','58c43c']),lam=lam_veneno,gua=gua_veneno,pom=lambda p,n,M,G:pomoliso(p,n,M,G,[(-3,8.5),(-4.2,5),(-2,2.6),(1,-.2),(4.6,1.2),(3,2.4),(4,5),(3,8.5)]),ext=ext_veneno)
# ---------- sangue ----------
def lam_sangue(p,n):
    c=lambda y:-3+10*((y-33)/58)**2.1;ys=np.linspace(33,87,32)
    m=[(c(y)-.6,y) for y in ys]+[(c(91)+3.6,92.5)]+[(c(y)+7.4-(0 if y<76 else (y-76)*.2),y) for y in ys[::-1]]
    m=forma(Bl(m,n));esculpe(p,m,(0,1,2,2),EL['sangue']['R'])
    f=forma(Bl([(c(y)-.8,y) for y in ys]+[(c(91)+3.6,92.5)]+[(c(y)+1.8,y) for y in ys[::-1]],n))&m;pinta(p,f,'ff4050',0)
    pinta(p,forma(Bl([(c(y)+.6,y) for y in ys]+[(c(y)+1.7,y) for y in ys[::-1]],n))&m,'ffb0a8',0)
    if n>1: # veias
        for y in(38,47,56,65,74)[:n]:
            q=[(c(y)+1,y),(c(y+5)+4.4,y+4),(c(y+9)+6.6,y+9),(c(y+5)+5,y+6),(c(y)+1.6,y+2.4)];pinta(p,forma(Bl(q,n))&m,'d0182c',0)
    if n>2: # espinhos no dorso
        for y in(44,55,66,76)[:n-1]:
            q=[(c(y)+6,y-3),(c(y)+11.4,y+4.6),(c(y+2)+6.6,y+2.6)];esculpe(p,forma(Bl(q,n)),(0,1),EL['sangue']['R'])
def gua_sangue(p,n,M,G):
    # asas de morcego
    a=[(0,25),(-4,25),(-7,28),(-9,24.5),(-12,29),(-15,24.6),(-17,30),(-20.6,28),(-21.5,37),(-17,43),(-16,37.5),(-10,36),(-5,33.5),(0,35)]
    if n<3:a=[(0,25),(-7,26),(-14,29),(-19,36),(-12,33.5),(-5,33.5),(0,35)]
    espinhas(p,n,M,a,(1,1,2,3))
    if n>3:
        for s in(-1,1):
            for x,y in((9,25.6),(15,25.8),(20.6,29)):
                q=[(s*4,32.6),(s*x,y),(s*(x+.9),y+.9),(s*4,33.8)];pinta(p,forma(q),'b0182c',0)
    joia(p,n,G,29.5,alt=1.35)
def ext_sangue(p,n):
    for x,y,r in((-10,58,1.6),(-8.5,72,1.3),(13.6,62,1.4),(-10,44,1.2))[:n-1]:
        q=[(x-r,y),(x-r*.7,y-r*.9),(x,y-r*1.2),(x+r*.7,y-r*.9),(x+r,y),(x,y+r*2.2)];esculpe(p,forma(q),(0,1),['7a0a18','d0182c','ff8088'])
el('sangue',R=['120a10','241820','3c2a34','5c444e','8a6c76'],V=('ff4050','ffb0a8'),M=['2c0a10','501420','802030','b84048','f08888'],G=['7a0414','c01024','ff2c40','ff9098','ffffff'],C=(['1c0a10','380e1a','5c1626'],['5c444e','8a6c76','c8b0b8']),lam=lam_sangue,gua=gua_sangue,pom=lambda p,n,M,G:pomoliso(p,n,M,G,[(-3,8.5),(-4.4,5),(-1.6,3),(0,-.4),(1.6,3),(4.4,5),(3,8.5)]),ext=ext_sangue)
# ---------- caos ----------
def lam_caos(p,n):
    # pedaços de lâminas diferentes que não caem porque o caos não deixa
    R=EL['caos']['R'];A=['0a4a5c','148a98','30c8c8','90f4e4','ffffff'];B=['6a1048','a82078','e83cac','ff8cd4','ffe0f4'];O=['5a3a08','a87410','ecb428','ffe070','ffffd0']
    P=[([(-6,33),(-7.4,45),(-3,51.6),(2,47.4),(6.6,50),(6,33)],R),([(-5,54.6),(-8.6,60),(-7,68),(-1.4,63.4),(-1,53)],B),([(1.4,50.4),(1,61),(7.4,66),(9.6,57.6),(6.8,53.4)],A),([(-4.4,70),(-4.6,77.6),(1,81.4),(6.4,75),(4.6,68.6),(0,66)],R),([(-1.6,83.6),(2.6,93),(5.6,82),(3.4,80.4)],O)]
    if n<3:P=[([(-6,33),(-7,45),(-6,60),(-1,57),(6,62),(7,45),(6,33)],R),([(-5.6,63),(-5.6,72),(1,86),(5.6,74),(5.6,65),(-1,60)],B)]
    for q,r in P:esculpe(p,forma(Bl(q,n)),(0,1,2,2,3),r)
    # a corrente que segura tudo
    m=forma(Bl([(-.9,33),(-1.4,48),(.6,56),(-1,66),(1.4,76),(1,86),(2.4,76),(.4,66),(2,56),(.2,48),(1,33)],n))
    for x,y in nas(p,m):
        z=np.nonzero(p.v[x,y])[0]
        for k in ([z.min(),z.max()] if len(z) else [CZ-1,CZ,CZ+1]):p._por(x,y,k,'ffffff' if (x+y)%3==0 and n>1 else 'ff70f0')
def gua_caos(p,n,M,G):
    # de um lado chifre, do outro asa quebrada
    a=Gu([(1,24),(-6,24),(-12,27),(-17,33),(-18,42),(-14,37),(-9,34),(-4,34),(1,35)],n);b=Gu([(-1,24),(7,25),(13,22),(19.5,24),(15,27),(20.5,30.6),(14,31.4),(17,37),(9.6,34.4),(4,34),(-1,35)],n)
    esculpe(p,forma(a),(1,2,3,3),M);esculpe(p,forma(b),(1,2,3,3),['3a1058','6a2098','a048d8','d08cff','f8e0ff'] if n>2 else M)
    joia(p,n,G,29.5,alt=1.2)
def ext_caos(p,n):
    C=(('30c8c8','90f4e4'),('ecb428','ffe070'),('e83cac','ff8cd4'),('8a5cff','d0b8ff'),('30c8c8','ffffff'))
    for (x,y,r),(a,b) in list(zip(((-12,52,1),(13,71,1),(-10.6,75,1),(12.6,47,.6),(9.6,84,.6)),C))[:n if n>2 else n-1]:
        r=max(1,round(r*2*F.K));X,Y=CX+int(round(x*F.K)),int(y*F.K)
        for i in range(-r+1,r+1):
            for j in range(-r+1,r+1):
                for k in range(-r+1,r+1):p._por(X+i,Y+j,CZ+k,b if j==r or i==-r+1 else a)
el('caos',R=['1c0838','3a1070','6420ac','9a48e4','d8a0ff'],V=('ff70f0','ffffff'),M=OURO,G=['8a4a00','e08a10','ffd040','fff0a0','ffffff'],C=(['180a2c','2e1450','4a2280'],['a82078','e83cac','ff8cd4']),lam=lam_caos,gua=gua_caos,pom=lambda p,n,M,G:pomoliso(p,n,M,G,[(-3,8.5),(-5.4,5),(-2,3.4),(-.6,-.4),(3,2),(3.4,8.5)]),ext=ext_caos)
# ---------- armas de haste ----------
def haste(p,n,C,M,y1,y0=3):
    cabo(p,y0,y1,C[0],C[1],1.7,6)
    for y in (3,20,37,50)[:max(2,n)]:
        if y<y1-5:anel(p,y,3 if n>2 else 2,M)
# vazio: foice
def lam_vazio(p,n):
    e=(.8,.87,.93,1,1)[n-1];S=lambda q:[(x*e,84+(y-84)*e) for x,y in q]
    m=[(3,88),(-4,92.5),(-13,93),(-22,88),(-29,78),(-33.5,64),(-35.5,49),(-29.5,59),(-23.6,68),(-16,74.4),(-8,77.4),(3,78.4)]
    m=forma(S(m));esculpe(p,m,(0,1,1,2,2,3),EL['vazio']['R'],luz=(-.3,.9))
    f=forma(S([(-35.5,49),(-29.5,59),(-23.6,68),(-16,74.4),(-8,77.4),(3,78.4),(3,80.2),(-8.4,79.6),(-17,76.6),(-25,70),(-30.6,61)]))&m;pinta(p,f,'c8fff4',0)
    if n>1:pinta(p,forma(S([(-31.6,64),(-27,75),(-20.6,84),(-12.6,88.6),(-4,88.6),(-4,87),(-12,86.6),(-19.4,82),(-25.4,74)]))&m,'40e8d0',0)
    if n>2: # dentes no dorso
        for x,y,dx,dy in((-14,92,-2,5),(-23,86,-4,4.4),(-29.6,75.6,-5,3),(-33,64,-4.6,1.6))[:n-1]:esculpe(p,forma(S([(x+2.6,y+.6),(x+dx,y+dy),(x-2,y-3.4)])),(0,1),EL['vazio']['R'])
def junta_vazio(p,n,M,G):
    if n>1:esculpe(p,forma([(2,82),(8,84),(13,89),(18,97),(16.6,87),(11,79.6),(5,76),(2,76)] if n>3 else [(2,82),(8,84),(12,89),(10,81),(5,77),(2,76)]),(1,2,2),M)
    # buraco negro no encaixe
    r=(4.4,5,5.8,6.6,6.6)[n-1]*F.K;y0=int(83*F.K)
    for x in range(-9,10):
        for y in range(-9,10):
            d=np.hypot(x,y)
            if d>r+.3:continue
            c=(M[4] if x<0 or y>0 else M[2]) if d>r-1.4*F.K else (G[3] if (x-y)>0 else G[2]) if d>r-2.6*F.K and n>1 else '020208'
            for s in(-1,1):
                for k in range(int(round(5*F.K if d>r-2.6*F.K else 4*F.K))):p._por(CX+x,y0+y,CZ+s*k,c)
def gua_vazio(p,n,M,G):
    espinhas(p,n,M,[(0,25),(-6,25),(-12,28),(-17.5,27),(-21,21),(-21.5,28),(-18,34),(-12,35.5),(-6,33.5),(0,35)])
    for x in range(-7,8):
        for y in range(-7,8):
            d=np.hypot(x,y)/F.K
            if d>5.6:continue
            for s in(-1,1):
                for k in range(int(5*F.K)):p._por(CX+x,int(29.5*F.K)+y,CZ+s*k,M[4 if x<0 else 2] if d>4.4 else G[2] if d>3.2 else '020208')
def ext_vazio(p,n):
    for x,y in((-12,58),(12.5,66),(-11,72),(11,48))[:n-1]:
        for i in range(-2,3):
            for j in range(-2,3):
                d=np.hypot(i,j)
                if d<2.4*max(.8,F.K):p._por(CX+int(round(x*F.K))+i,int(y*F.K)+j,CZ,'020208' if d<1.1 else '40e8d0',True)
el('vazio',R=['04201f','0a4644','12807a','28b4a8','7cf0dc'],V=('40e8d0','c8fff4'),M=OURO,G=['3a1080','6a2ad0','a060ff','d8b8ff','ffffff'],C=(['12141c','242836','3a4256'],['0a4644','12807a','28b4a8']),lam=lam_vazio,junta=junta_vazio,gua=gua_vazio,pom=lambda p,n,M,G:pomoliso(p,n,M,G,g=n>3),ext=ext_vazio,haste=82)
# wither: tridente
def lam_wither(p,n):
    R=EL['wither']['R'];e=CL[n-1];S=lambda q:[(x*(.75+.25*GL[n-1]),58+(y-58)*e) for x,y in q]
    esculpe(p,forma(S([(-2.4,56),(-2.6,74),(-4.6,77),(0,97),(4.6,77),(2.6,74),(2.4,56)])),(0,1,2,2),R)
    a=S([(-1,54),(-8,55.6),(-13,61),(-14.6,70),(-12.6,80),(-14.4,81),(-10.4,91),(-8,80.6),(-9.6,79),(-9.8,70),(-8,64),(-4.6,61),(-1,60.6)]);esculpe(p,forma(a,esp(a)),(0,1,2,2),R)
    if n>1:
        q=S([(-.8,60),(-.8,80),(0,90),(.8,80),(.8,60)]);pinta(p,forma(q),'e8dcc8',0)
        for s in(-1,1):pinta(p,forma(S([(s*11.6,66),(s*12.2,72),(s*11,84),(s*10.4,72)])),'e8dcc8',0)
    if n>2: # farpas
        for s in(-1,1):
            for y in(66,74)[:n-2]:esculpe(p,forma(S([(s*13,y-2.4),(s*18.6,y+3.4),(s*13.4,y+2)])),(0,1),R)
def junta_wither(p,n,M,G):
    e=(.8,.86,.94,1,1)[n-1];S=lambda q:[(x*e,56+(y-56)*e) for x,y in q]
    esculpe(p,forma(S([(-6.6,53),(-7.4,59),(-5,64),(0,65.6),(5,64),(7.4,59),(6.6,53),(4,51),(3.6,47),(-3.6,47),(-4,51)])),(3,4,5,5),['5a5048','8a7e70','c0b4a0','e8e0cc','ffffff'])
    for s in(-1,1):
        pinta(p,forma(S([(s*1.4,55),(s*1.8,59.4),(s*5.6,59.8),(s*5.6,55.4),(s*3.4,54)])),'120c0c',-1);pinta(p,forma(S([(s*2.6,56),(s*2.6,58.2),(s*4.6,58.2),(s*4.6,56)])),G[2],0)
    pinta(p,forma(S([(-.9,52.4),(0,54.8),(.9,52.4)])),'120c0c',0)
    for x in(-2.4,0,2.4):pinta(p,forma(S([(x-.35,47),(x-.35,50),(x+.35,50),(x+.35,47)])),'3a302a',0)
    if n>3: # costelas na haste
        for y in(42,36.6):
            a=[(-1.6,y),(-6,y+.6),(-8,y+4.4),(-5.4,y+2.6),(-1.6,y+2.2)];esculpe(p,forma(a,esp(a)),(1,1),['8a7e70','c0b4a0','e8e0cc'])
def ext_wither(p,n):
    for x,y in((-19,80),(18,86),(5.6,95),(-20,62))[:n-1]:caco(p,[(x-1.7,y-1),(x-1.2,y+2),(x+1.4,y+1.4),(x+1.7,y-1.4)],['14161c','2c323e','5d6a75'],(1,1))
el('wither',R=['0e0f14','1e222b','353c48','5d6a75','9aa8b4'],V=('e8dcc8','ffffff'),M=['3a302a','6a5c50','a09080','d4c8b4','fffaec'],G=['7a0c08','c81c10','ff4028','ffa080','ffffff'],C=(['100e10','221e20','3a3434'],['5a5048','8a7e70','c0b4a0']),lam=lam_wither,junta=junta_wither,pom=lambda p,n,M,G:pomoliso(p,n,M,G,g=n>3),ext=ext_wither,haste=50)
# astral: lança
def lam_astral(p,n):
    R=EL['astral']['R'];e=CL[n-1];S=lambda q:[(x*(.8+.2*GL[n-1]),56+(y-56)*e) for x,y in q]
    m=forma(S([(-2.6,54),(-6.4,64),(-4.4,70),(-3.4,80),(0,97.5),(3.4,80),(4.4,70),(6.4,64),(2.6,54)]));esculpe(p,m,(0,1,2,3),R)
    if n>1: # faixa em espiral, como um chifre de unicórnio
        for x,y in nas(p,m):
            X,Y=(x-CX)/F.K,y/F.K
            q=(Y*.9-X*1.1)%9
            if q<1.7:
                z=np.nonzero(p.v[x,y])[0];p.v[x,y,z.min()]=p.v[x,y,z.max()]=p.tinta('ff9ce8' if int((Y*.9-X*1.1)//9)%2 else '6cf0ff')
    if n>2: # lua crescente que abraça a ponta
        a=[(-3,50),(-9,52),(-14,59),(-15,68),(-11.6,76),(-12,68),(-10.4,61.6),(-6.6,57.6),(-3,56.6)]
        if n<4:a=[(-3,50),(-8,52),(-11.6,58),(-12,65),(-9.4,60),(-6,57),(-3,56)]
        esculpe(p,forma(a,esp(a)),(0,1,2),R)
def estrela(p,x,y,r,a,b,z=0,vago=True):
    q=[(x+(r if i%2==0 else r*.36)*np.sin(i*np.pi/4),y+(r if i%2==0 else r*.36)*np.cos(i*np.pi/4)) for i in range(8)]
    m=forma(q)
    for i,j in nas(p,m):
        for k in range(-z,z+1):p._por(i,j,CZ+k,b if abs(i-CX-x*F.K)+abs(j-y*F.K)<1.3 else a,vago)
def junta_astral(p,n,M,G):
    esculpe(p,forma([(-3.6,45),(-5,50),(-3.4,56),(3.4,56),(5,50),(3.6,45)]),(3,3,4),M);joia(p,n,G,50.6,r=3,alt=1.25,z=4)
    if n>3: # fitas
        for s in(-1,1):caco(p,[(s*3,46),(s*7,43),(s*8,37),(s*11,32),(s*7.4,33.6),(s*5.4,38.6),(s*2.6,42.6)],['6a50c0','9a80f0','d0c0ff'],(0,1))
def gua_astral(p,n,M,G):
    espinhas(p,n,M,[(0,24),(-7,24.6),(-13,28.6),(-17,35),(-17.6,43),(-13.6,50),(-14.6,42),(-12.6,36),(-7,32.6),(0,34.6)]);joia(p,n,G,29.5,alt=1.3)
def ext_astral(p,n):
    for x,y,r in((-12,82,3.2),(11,88,2.6),(-17,58,2.4),(14,46,2))[:n-1]:estrela(p,x,y,r,'ffe890','ffffff')
def brota_astral(p,n):
    for x,y,r in((-12,66,3.4),(12,74,3),(-11,80,2.2),(12,54,2.2)):estrela(p,x,y,r,'ffe890','ffffff')
el('astral',R=['3a3a90','6468cc','9aa4f4','ccd8ff','ffffff'],V=('6cf0ff','ff9ce8'),M=OURO,G=['0c6a98','1cb0dc','6cf0ff','d0ffff','ffffff'],C=(['2a1c58','46308c','6a50c0'],['c0689c','ff9ce8','ffd8f4']),lam=lam_astral,junta=junta_astral,gua=gua_astral,pom=lambda p,n,M,G:pomoliso(p,n,M,G,g=n>3),ext=ext_astral,brota=brota_astral,haste=48)
# ---------- espada do vazio ----------
def cosmo(x,y):
    """céu preso na lâmina: nebulosa em faixas e estrelas"""
    h=np.sin(x*12.9898+y*78.233)*43758.5453;h-=np.floor(h)
    if h>.955:return 'ffffff'
    if h>.925:return 'ffe8a0'
    v=np.sin(y*.13+np.sin(x*.5+y*.07)*1.6)+np.sin(x*.8-y*.21)*.45
    return '0c0620' if v<-.75 else '1e0c48' if v<-.25 else '3c1484' if v<.3 else '7a22c0' if v<.8 else 'c04dff' if v<1.15 else 'ff90f0'
def lam_supremo(p,n):
    q=[(-6,33),(-6.6,48),(-8.6,51),(-7,56),(-7.6,72),(-10,76),(-6.4,80),(0,97),(6.4,80),(10,76),(7.6,72),(7,56),(8.6,51),(6.6,48),(6,33)]
    if n<3:q=[(-6,33),(-6.8,54),(-7.4,74),(-5.6,80),(0,95),(5.6,80),(7.4,74),(6.8,54),(6,33)]
    m=forma(Bl(q,n));d=esculpe(p,m,(0,1,2,2,3),EL['supremo']['R'])
    j=forma(Bl([(-2.6,38),(-3.6,56),(-3.8,72),(0,88),(3.8,72),(3.6,56),(2.6,38),(0,35)],n))
    for x,y in nas(p,j):
        z=np.nonzero(p.v[x,y])[0];a,b=z.min(),z.max();c=p.tinta(cosmo((x-CX)/F.K,y/F.K));p.v[x,y,a]=p.v[x,y,b]=0;p.v[x,y,a+1]=p.v[x,y,b-1]=c
    if n>1:
        k=nd.binary_dilation(j)&~j;pinta(p,k&m,'ffd860' if n>3 else 'c8d4e4',0)
    pinta(p,m&(d<=1.01),'e8e0ff' if n>1 else 'a49cc4',0)
def gua_supremo(p,n,M,G):
    # seis asas em leque e coroa
    A=[[(0,25),(-8,24),(-16,20.6),(-23,14.6),(-20,22),(-14,28),(-5,31)],[(0,27),(-9,27.6),(-18,28),(-27,25.6),(-22,31.6),(-13,34),(-4,33)],[(0,29),(-8,32),(-15,37),(-20,45),(-13.6,42.4),(-8,38),(-3,35)]]
    for i,a in enumerate(A[:1 if n<2 else 2 if n<4 else 3] if n>1 else [A[1]]):
        a=Gu(a,n);esculpe(p,forma(a,esp(a)),(1,2,2,3),M if i==1 else ['140a28','2c1a50','4a3080','7a5cc0','c0a8ff'],textura=lambda x,y,d:-1.2 if int(abs(x))%5==0 and abs(x)>5 else 0)
    esculpe(p,forma(Gu([(-6,24.6),(-6.6,31),(-4,38),(0,41),(4,38),(6.6,31),(6,24.6),(0,21.6)],n)),(3,4,4,5),M);joia(p,n,G,30,r=4,alt=1.35,z=4)
def ext_supremo(p,n):
    if n>4: # anel de luz inclinado
        for t in np.linspace(0,6.283,150):
            X,Z=12.4*np.cos(t),6.6*np.sin(t);p._por(CX+int(round(X*F.K)),int((60+X*.34)*F.K),CZ+int(round(Z*F.K)),'ffd860' if int(t*7)%2 else 'fff4c0')
    for x,y,r in((-13,74,2.6),(13,84,2.4),(-13.4,50,2),(14,48,1.8))[:n-1]:estrela(p,x,y,r,'ffd860','ffffff')
el('supremo',R=['08060e','16121f','2a2438','4c4464','8a80ac'],V=('e8e0ff','ffffff'),M=OURO,G=['5a10a0','9a30e8','d880ff','f4d0ff','ffffff'],C=(['0c0814','1c1430','302450'],['8a5418','e8bc3c','fff0a0']),lam=lam_supremo,gua=gua_supremo,pom=lambda p,n,M,G:pomoliso(p,n,M,G,[(-3,9),(-6,6),(-3.4,3.4),(0,-.4),(3.4,3.4),(6,6),(3,9)]),ext=ext_supremo)
# ---------- armas de chefes e monstros ----------
def lam_partida(p,n):
    # duas metades que não se encostam: a do rei vivo e a do rei morto
    m=forma([(-1.4,34),(-6.4,34),(-7.6,44),(-6.8,58),(-9.6,62),(-7.4,68),(-6.4,82),(-1,97),(-1.8,80),(-1,64),(-2.2,50)]);d=esculpe(p,m,(1,1,2,3),['8a90a8','b8c0d4','dfe5f0','ffffff','ffffff']);pinta(p,m&(d<=1.01),'ffd060',0)
    for y in(42,52,72):pinta(p,forma([(-5.4,y),(-3.4,y+3.4),(-5,y+6),(-6.2,y+3)]),'ffd060',1)
    m=forma([(1.6,30),(6.6,31),(7.6,40),(6.8,52),(10,57),(7.4,62),(8.2,70),(5,76),(5.6,82),(2,90),(2,74),(1.2,60),(2.4,46)]);esculpe(p,m,(0,1,2,3),['0e0a1a','1e1636','382a60','5c44a0','8a6cd8'],textura=lambda x,y,d:.9 if (y+x*2)%11<1 and d>1.5 else 0)
    r=forma([(-.8,34),(.6,34),(1.6,46),(-.8,54),(1,64),(-.8,76),(1,88),(.2,93),(-1.4,76),(.2,64),(-1.6,54),(.6,46)])
    for x,y in nas(p,r):
        for k in(-1,0,1):p._por(x,y,CZ+k,'ffffff' if y%5<2 else 'd890ff',True)
    for q in([(9.6,66),(12.4,70),(11.6,64)],[(8,80),(10.6,85),(10,79)],[(6,90),(8,95),(7.6,89)],[(12,50),(14.4,54),(13.6,48)]):caco(p,q,['1e1636','382a60','5c44a0'])
def gua_partida(p,n,M,G):
    a=[(-1,24),(-7,24.6),(-13,28),(-18,35),(-19,44),(-14.6,38),(-11,37),(-10,42.6),(-6.6,36.4),(-1,35.6)];esculpe(p,forma(a),(2,3,3,4),OURO)
    a=[(1.4,22),(6,22.6),(11,20.4),(12.6,24.6),(18,24),(16,29),(12.4,28.6),(10,33),(5.6,31.6),(1.4,33)];esculpe(p,forma(a),(2,3,3,4),['14121c','2a2636','464056','6a627e','948cac'])
    joia(p,n,G,29,alt=1.35)
el('partida',R=['8a90a8','b8c0d4','dfe5f0','ffffff','ffffff'],V=('d890ff','ffffff'),M=OURO,G=['4a1a8a','8a3ae0','c080ff','f0d8ff','ffffff'],C=(['1a1430','2e2450','4a3a7c'],['8a5418','e8bc3c','fff0a0']),lam=lam_partida,gua=gua_partida,pom=lambda p,n,M,G:pomoliso(p,n,M,G),ext=lambda p,n:estrela(p,-12.6,74,2.4,'ffd060','ffffff'))
def lam_oitava(p,n):
    # a lâmina que lembra: aço claro remendado com ouro, como quem conserta louça
    m=forma([(-6,33),(-7.4,40),(-6.4,47),(-7.8,55),(-7,68),(-8.4,76),(-4.6,88),(0,99),(4.6,88),(8.4,76),(7,68),(7.8,55),(6.4,47),(7.4,40),(6,33)]);d=esculpe(p,m,(0,1,2,2,3),['6c8296','9cb4c8','cfe0ec','f4fbff','ffffff'])
    j=forma([(-1.5,37),(-1.7,72),(0,80),(1.7,72),(1.5,37),(0,34)]);pinta(p,j,'7fd8e8',0);pinta(p,forma([(-.6,40),(-.6,70),(0,75),(.6,70),(.6,40)]),'e8ffff',0)
    # as veias de ouro
    V=[[(-7.4,42),(-4,45),(-1.6,43)],[(7.6,53),(4.4,50),(1.8,53)],[(-7.4,60),(-4.2,58),(-2,62)],[(7,66),(4,69.6),(1.6,67)],[(-7.6,74),(-3.4,76.4),(1,83),(4.4,85.6)],[(8,76),(4,78),(1,83)],[(-4.4,86),(-1.6,88),(1,83)]]
    for l in V:
        for (x0,y0),(x1,y1) in zip(l,l[1:]):
            for s in np.linspace(0,1,40):
                x,y=x0+(x1-x0)*s,y0+(y1-y0)*s;pinta(p,forma([(x-.55,y-.55),(x-.55,y+.55),(x+.55,y+.55),(x+.55,y-.55)])&m&(d>1.5),'ffcf4a',0)
def gua_oitava(p,n,M,G):
    for s in(-1,1): # duas folhas de um lado e do outro: a guarda abraça a lâmina
        a=[(0,24),(s*6,24),(s*12,27.6),(s*17.6,35),(s*18.6,45),(s*13.6,39.4),(s*11.4,47),(s*8.4,38),(s*4,35.6),(0,36)];esculpe(p,forma(a),(2,3,3,4),OURO)
        b=[(s*4,23),(s*9,20.6),(s*14,21.6),(s*17,26),(s*12,25.6),(s*7,27)];esculpe(p,forma(b),(1,2,3),['2c5a5a','3e8478','62b8a0','a0e8d0','e8fff4'])
    joia(p,n,G,29.6,r=5,alt=1.4,z=4)
el('oitava',R=['6c8296','9cb4c8','cfe0ec','f4fbff','ffffff'],V=('ffcf4a','fff6d0'),M=OURO,G=['0a5a6a','1ca0b8','5ce0ee','c8fbff','ffffff'],C=(['2a1c14','4a3020','6e4a30'],['8a5418','e8bc3c','fff0a0']),lam=lam_oitava,gua=gua_oitava,pom=lambda p,n,M,G:pomoliso(p,n,M,G),ext=lambda p,n:[estrela(p,x,y,r,'ffcf4a','ffffff') for x,y,r in((-13,66,2.4),(13.4,82,2),(12.6,54,1.6))])
def lam_eras(p,n):
    # um pedaço do próprio Titã: laje de rocha com runas acesas e fio de ouro
    Pe=['1c2232','343c50','4c566c','66728c','8a96b0']
    m=forma([(-9,34),(-12,40),(-11,58),(-13.4,64),(-12.4,82),(-9,92),(-3,95),(2,93),(9,97),(12.6,86),(11.4,70),(13,62),(11.6,44),(12.4,38),(9,34)]);d=esculpe(p,m,(1,2,3,4,4),Pe,textura=lambda x,y,q:(-1 if (int(x*2)*7+int(y*2)*11)%17<3 else .7 if (int(x)*5-int(y)*3)%13<2 else 0));pinta(p,m&(d<=1.01),'d8a838',0)
    g=forma([(-1.4,38),(-2.6,50),(.4,56),(-1.8,66),(1.6,74),(-.6,86),(1.2,88),(3.2,74),(.4,65),(2.4,55),(-.2,49),(1.4,38)]);pinta(p,g,'ffb43a',0);pinta(p,forma([(-.4,40),(-1.2,50),(1.2,56),(-.6,66),(2.4,74),(.6,82),(1.6,74),(0,66),(2,55.500),(0,49),(.6,40)]),'fff0c0',0)
    for x,y in((-7,46),(6.4,44),(-8,60),(7,58),(-8,75),(7.4,76),(-6,86),(6.6,89)): # runas
        pinta(p,forma([(x-1.8,y-1.8),(x-1.8,y+1.8),(x-.8,y+1.8),(x-.8,y-1.8)]),'6fe8ff',1);pinta(p,forma([(x-1.8,y+.8),(x-1.8,y+1.8),(x+1.8,y+1.8),(x+1.8,y+.8)]),'6fe8ff',1);pinta(p,forma([(x+.2,y-2),(x+.2,y-.8),(x+1.8,y-.8),(x+1.8,y-2)]),'6fe8ff',1)
def gua_eras(p,n,M,G):
    a=[(-15,28),(-16.4,35),(-10,38),(0,36),(10,38),(16.4,35),(15,28),(9,25),(0,23),(-9,25)];esculpe(p,forma(a),(2,3,4,5),['1c2232','343c50','4c566c','66728c','8a96b0'])
    for s in(-1,1):esculpe(p,forma([(s*13,26),(s*18.6,24),(s*20,31),(s*17.6,39),(s*13,37)]),(3,4,5),OURO)
    joia(p,n,G,30,r=5,alt=1.5,z=5)
el('eras',R=['1c2232','343c50','4c566c','66728c','8a96b0'],V=('ffb43a','fff0c0'),M=OURO,G=['8a4a08','d88a18','ffb43a','ffe08a','fff8e0'],C=(['141a28','242c40','3a4660'],['8a5418','e8bc3c','fff0a0']),lam=lam_eras,gua=gua_eras,pom=lambda p,n,M,G:pomoliso(p,n,M,G),ext=lambda p,n:[caco(p,q,['343c50','4c566c','66728c']) for q in([(-16,70),(-18.6,75),(-17,66)],[(15.4,78),(18.4,82),(17,74)],[(14.6,50),(17.4,53),(16.4,47)])])
def lam_corroida(p,n):
    # o cutelo da Ferrugem: várias espadas soldadas pelo tempo, com o fio comido
    Fe=['2a1208','5c2c14','8e4a22','c0743a','e8a860']
    m=forma([(-3,33),(-10,36),(-15,44),(-13,49),(-18,55),(-16,60),(-20,69),(-16.6,73),(-19,82),(-13,86),(-12.4,94),(-5,90),(0,98),(3,88),(7,84),(5.6,74),(8.4,66),(6,57),(8,48),(5,40),(3,33)]);d=esculpe(p,m,(0,1,2,2,3,3),Fe,textura=lambda x,y,q:(-1 if (x*3+y*5)%13<2 else .8 if (x*7-y*3)%17<2 else 0))
    for q in([(-12,44),(-9,47),(-10.4,70),(-13,64)],[(-6,40),(-3.4,42),(-4,86),(-7,80)],[(1,44),(3,48),(2.4,76),(.4,72)]):pinta(p,forma(q)&m,'3e8478',1)
    for q in([(-9,50),(-7,58),(-8,66),(-9.6,58)],[(-1,52),(.6,60),(-.4,70),(-1.8,60)]):pinta(p,forma(q)&m,'ff8a2c',0);pinta(p,forma([(x*.96,y+1) for x,y in q])&m,'ffd890',0)
    for x,y,h in((-16,78,11),(4,80,12),(-20,60,7)):caco(p,[(x-1.6,y),(x-.6,y+h),(x+1.8,y+1)],Fe)
def gua_corroida(p,n,M,G):
    esculpe(p,forma([(-14,30),(-9,24),(0,22.6),(8,25),(12,32),(8,31),(3,36),(-6,37),(-10,33)]),(1,2,3,4),['1a0c06','3a1c0e','5c301c','8a4a2a','c0703a']);joia(p,n,G,30,alt=1.3)
el('corroida',R=['2a1208','5c2c14','8e4a22','c0743a','e8a860'],V=('ff8a2c','ffd890'),M=BRONZE,G=['5a1c04','b84a10','ff8a2c','ffd890','fff4d8'],C=(['1a100a','2e1e14','4a3224'],['4a2a14','8a5228','c08a50']),lam=lam_corroida,gua=gua_corroida,pom=lambda p,n,M,G:pomoliso(p,n,M,G,g=False),ext=lambda p,n:None)
def lam_carrasco(p,n):
    # meia-lua de ferro com o fio em brasa
    m=forma([(2,72),(-6,71),(-13,64),(-21,54),(-24.6,66),(-25.6,78),(-22,91),(-16,97.6),(-12,90),(-6,86.4),(2,86)]);d=esculpe(p,m,(0,1,2,3,3,4),['120e14','241e28','3c3440','5c5262','8a7e90'],luz=(-.4,.8))
    f=forma([(-21,54),(-24.6,66),(-25.6,78),(-22,91),(-16,97.6),(-17.4,90),(-20.6,82),(-21,72),(-19.4,63)])&m;pinta(p,f,'ff7a1c',0);pinta(p,f&(d<=2),'ffd070',0)
    for q in([(-17,70),(-11,75),(-5,74),(-10,77.4),(-17,75)],[(-16,86),(-11,81.6),(-5,81.4),(-10,79.4),(-17,81)]):pinta(p,forma(q)&m,'e8501a',0)
    esculpe(p,forma([(2,73),(9,75),(17,79),(9,83),(2,85)]),(1,2,3),['120e14','241e28','3c3440','5c5262','8a7e90'])
def junta_carrasco(p,n,M,G):esculpe(p,forma([(-4,69),(-4.6,79),(-3.4,89.6),(0,95),(3.4,89.6),(4.6,79),(4,69),(0,66)]),(3,4,5),M);joia(p,n,G,79,alt=1.4,z=5)
el('carrasco',R=['120e14','241e28','3c3440','5c5262','8a7e90'],V=('ff7a1c','ffd070'),M=BRONZE,G=['8a1808','d83c10','ff8a20','ffd050','fffbd8'],C=(['1c0e0c','341a14','4e2a1e'],['74301a','a8502a','e08a48']),lam=lam_carrasco,junta=junta_carrasco,pom=pomoliso,ext=lambda p,n:None,haste=70)
def lam_rustica(p,n):
    m=forma([(2,85),(-6,89),(-15,88),(-23,81),(-29,69),(-31,58),(-25.6,67),(-18.6,74.6),(-10,78.6),(2,79.6)]);d=esculpe(p,m,(0,1,1,2),['3a4048','5a626c','848e98','b4bcc4','e4eaee'],luz=(-.3,.9))
    for x,y in nas(p,m): # ferrugem
        if (np.sin(x*2.1+y*3.7)*43.7)%1<.13:pinta1(p,x,y,'a0562c')
def pinta1(p,x,y,c):
    z=np.nonzero(p.v[x,y])[0];p.v[x,y,z.min()]=p.v[x,y,z.max()]=p.tinta(c)
def junta_rustica(p,n,M,G):
    for y in range(78,88,2):anel(p,y,3,['6a4a20','a07a3c','d0a860','f0d090'])
    for x,y in((3,76),(4,73),(5,71),(-3,75),(-4,72)):caco(p,[(x-.6,y+3),(x+.8,y+3),(x+.4,y-3)],['a07a3c','d0a860','f0d090'],(1,1))
el('rustica',R=['3a4048','5a626c','848e98','b4bcc4','e4eaee'],V=('e4eaee','ffffff'),M=COBRE,G=OURO,C=(['2e1c0e','503218','785028'],['503218','785028','a0744a']),lam=lam_rustica,junta=junta_rustica,pom=lambda p,n,M,G:None,ext=lambda p,n:None,haste=88)
# ---------- montagem ----------
def metal(e,n):return EL[e]['M'] if n>3 else (FERRO,COBRE,PRATA if e!='gelo' else ACO)[n-1]
def cabos(p,e,n,C,M):
    k=EL[e]
    if 'haste' in k:haste(p,n,C,M,k['haste']);return
    cabo(p,8,25,*C)
    if n>1:anel(p,22,3,M)
    if n>2 or n==1:anel(p,8,3 if n>1 else 2,M)
def espada(e,n,solto=True):
    k=EL[e];p=Peca();M=metal(e,n)
    if 'haste' in k:cabos(p,e,n,k['C'],M)
    k['lam'](p,n);k.get('junta',k.get('gua'))(p,n,M,k['G'])
    if 'haste' not in k:cabos(p,e,n,k['C'],M)
    k['pom'](p,n,M,k['G'])
    if n>1 and solto:k['ext'](p,n)
    return p
def damasco(p,a,b):
    """aço dobrado: ondas do segundo elemento dentro da lâmina do primeiro, mais fortes perto da ponta"""
    A,B=EL[a],EL[b];tr={hx(c):hx(d) for c,d in zip(A['R'],B['R'])};br={hx(c):hx(d) for c,d in zip(A['V'],B['V'])}
    X,Y,Z=np.nonzero(p.v)
    alto=A.get('haste') and a=='vazio';novo=p.v.copy();ind={}
    for i,c in enumerate(p.cor):
        if c in tr:ind[i]=(1,p.tinta(tr[c]))
        elif c in br:ind[i]=(2,p.tinta(br[c]))
    y0,y1=Y.min(),Y.max()
    for x,y,z in zip(X,Y,Z):
        c=p.v[x,y,z]
        if c not in ind:continue
        q,d=ind[c]
        u,v=((x-CX)/F.K,y/F.K);s=(-u/36 if alto else (y-y0)/(y1-y0));t=(-u*1.1+v*.5 if alto else v)
        w=np.sin(t*.36+1.7*np.sin(u*.42+t*.11))+(s-.42)*1.5
        if q==2 or w>0:novo[x,y,z]=d
    p.v=novo
def fusao(a,b,solto=True):
    A,B=EL[a],EL[b];p=Peca();C=(A['C'][0],B['C'][1]);M=A['M']
    A['lam'](p,5);damasco(p,a,b)
    if 'haste' in A:
        q=Peca();cabos(q,a,5,C,M);junta2(q,p);p=q;A['junta'](p,5,M,B['G'])
    else:
        B['gua'](p,5,M if b!='luz' else M,B['G']);cabos(p,a,5,C,M)
    A['pom'](p,5,M,B['G']);
    if 'haste' in A:solto and B['ext'](p,5)
    elif solto or b in('gelo','terra'):B.get('brota',B['ext'])(p,5)
    return p
def junta2(q,p):
    X,Y,Z=np.nonzero(p.v)
    for x,y,z in zip(X,Y,Z):q.v[x,y,z]=q.tinta(p.cor[p.v[x,y,z]])
def trindade(solto=True):
    """a Espada do Vazio com as três katanas dentro: fogo, vento e sangue"""
    p=Peca();n=5;k=EL['supremo'];k['lam'](p,n)
    tr={hx(c) for c in k['R']};T=[EL[e]['R'] for e in('fogo','vento','sangue')];S=[['7a0a18','b01428','e02c40','ff6c78','ffc0c0'] if e==2 else T[e] for e in range(3)]
    R=[hx(c) for c in k['R']];X,Y,Z=np.nonzero(p.v)
    for x,y,z in zip(X,Y,Z):
        c=p.cor[p.v[x,y,z]]
        if c in R:
            u,v=(x-CX)/F.K,y/F.K;p.v[x,y,z]=p.tinta(S[int((v+3*np.sin(u*.5)+u*1.2)//9)%3][min(4,R.index(c)+1)])
    k['gua'](p,n,k['M'],k['G']);cabos(p,'supremo',n,k['C'],k['M']);k['pom'](p,n,k['M'],k['G']);solto and k['ext'](p,n);return p

# ---------- saída para o jogo ----------
R2=2**.5
def faz(e,n=5,par=None,solto=True):return trindade(solto) if e=='supremo' and par else fusao(e,par,solto) if par else espada(e,n,solto)
def no_jogo(p,haste=False):
    """malha na diagonal do item, como as outras armas: devolve quads do mod e a paleta"""
    q,n,pal=malha(p);t=(.215 if haste else .2)/F.K;x=(q[...,0]-CX-.5)*t;u=q[...,1]*t+.6;z=(q[...,2]-CZ-.5)*t+8
    v=np.stack([(u+x)/R2,(u-x)/R2,z,q[...,3],q[...,4]],-1);m=np.stack([(n[:,1]+n[:,0])/R2,(n[:,1]-n[:,0])/R2,n[:,2]],-1)
    return np.concatenate([v.reshape(len(v),20),m],1).tolist(),Image.fromarray(pal)
def frente(p):
    """vista de frente, um pixel por cubinho"""
    o=np.zeros((H,W,4),'uint8');X,Y=np.nonzero(p.v.any(2))
    for x,y in zip(X,Y):
        z=np.nonzero(p.v[x,y])[0].max();o[H-1-y,x]=(*p.cor[p.v[x,y,z]],255)
    return Image.fromarray(o)
def em_escala(k,f,*a,**b):
    F.K=k
    try:return f(*a,**b)
    finally:F.K=1.
def desenho(e,n=5,par=None,tam=61):
    """frente no tamanho exato para o ícone: a espada deitada na diagonal ocupa o quadro inteiro"""
    X,Y=np.nonzero(faz(e,n,par,False).v.any(2));a,b=X+Y,X-Y;d=max(np.ptp(a),np.ptp(b))/R2+1.5
    return em_escala(min(1.,tam/d),lambda:frente(faz(e,n,par,False)))
def icone(im,tam=64,brilhos=0,semente=0):
    """deita a frente na diagonal, com contorno escuro e faíscas"""
    import random
    a=np.asarray(im);ys,xs=np.nonzero(a[...,3]);w=R2/2;p,q=(xs-ys)*w,(xs+ys)*w
    # na tela: i cresce com x-y (para cima à direita), j cresce com x+y
    ci,cj=(p.max()+p.min())/2,(q.max()+q.min())/2;g=np.arange(tam)+.5-tam/2;i,j=np.meshgrid(g,g)
    I,J=i+ci+w*0,j+cj+w;X,Y=np.floor((I+J)*w).astype(int),np.floor((J-I)*w).astype(int)
    ok=(X>=0)&(Y>=0)&(X<a.shape[1])&(Y<a.shape[0]);o=np.zeros((tam,tam,4),'uint8');o[ok]=a[Y[ok],X[ok]];o[o[...,3]==0]=0
    v=o.copy();m=v[...,3]>0;P=np.pad(v,((1,1),(1,1),(0,0)))
    for dj,di in((0,1),(0,-1),(1,0),(-1,0)):
        viz=P[1+dj:1+dj+tam,1+di:1+di+tam];f=~m&(viz[...,3]>0)&(o[...,3]==0);o[f]=np.concatenate([(viz[f][:,:3]*.28).astype('uint8'),np.full((f.sum(),1),255,'uint8')],1)
    r=random.Random(semente);n=t=0
    while n<brilhos and t<400:
        t+=1;x,y=r.randrange(3,tam-3),r.randrange(3,tam-3)
        if o[y-2:y+3,x-2:x+3,3].any():continue
        n+=1
        for di,dj in((1,0),(-1,0),(0,1),(0,-1)):o[y+dj,x+di]=(255,226,140,255)
        o[y,x]=(255,250,215,255)
    return Image.fromarray(o)
