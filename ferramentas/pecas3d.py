# Peças feitas à mão para cada chefe: placas, espinhos, correntes, cristais. Coordenadas do Bedrock: a frente é -z. Usado por chefes3d.py
class Peca(Bicho):
    den=2 # dois pixels por unidade: detalhe mais fino que o do corpo
    def c(s,osso,o,t,mat,rot=None,pv=None,infl=0,dec=None):
        n=len(s.pix);x,y,z=t;q={'origin':[float(v) for v in o],'size':[float(v) for v in t],'uv':{},'mat':mat}
        if infl:q['inflate']=infl
        if rot:q['rotation']=[-v for v in rot];q['pivot']=list(pv or [o[i]+t[i]/2 for i in range(3)])
        for f,(w_,h_) in dict(north=(x,y),south=(x,y),east=(z,y),west=(z,y),up=(x,z),down=(x,z)).items():
            W,H=max(1,round(w_*s.den)),max(1,round(h_*s.den));s.pix.append((pele(mat,f,W,H,s.r),q,f))
        s.ix[osso]['cubes'].append(q)
    # ---------- formas ----------
    def ponta(s,osso,p,l,comp,mat,rot=(0,0,0),n=4,fim=None):
        """Espinho: começa em p, sobe comp e afina. rot vira ele em volta da base."""
        if comp>5:n+=1
        if comp>7.5:n+=1
        h=comp/n;cr=lambda m,f:('cristal',m[1],'%02x%02x%02x'%tuple(int(c+(d-c)*f*.45) for c,d in zip(_c(m[2]),_c(m[1])))) if m[0]=='gema' else m
        for i in range(n):
            a=l*(1-(i/n)**1.25*.9);s.c(osso,(p[0]-a/2,p[1]+h*i,p[2]-a/2),(a,h+.05,a),cr(fim if fim and i>=n-1 else mat,i/n),rot=rot,pv=p)
    def losango(s,osso,p,l,fund,moldura,gema):
        """Gema num losango com moldura, virada para a frente."""
        x,y,z=p;s.c(osso,(x-l/2,y-l/2,z-fund/2),(l,l,fund),moldura,rot=(0,0,45));k=l*.62;s.c(osso,(x-k/2,y-k/2,z-fund*.95),(k,k,fund),gema,rot=(0,0,45))
    def corrente(s,osso,a,b,mat,elo=1.1,cai=0,gross=.32):
        """Elos alternados de a até b; cai = barriga da corrente."""
        a,b=np.array(a,float),np.array(b,float);n=max(2,int(np.linalg.norm(b-a)/(elo*.72)));pts=[a+(b-a)*i/n-np.array([0,cai*4*(i/n)*(1-i/n),0]) for i in range(n+1)]
        for i in range(n):
            p,q=pts[i],pts[i+1];d=q-p;m=(p+q)/2;L=elo;ax=math.degrees(math.atan2(math.hypot(d[0],d[2]),-d[1]));gy=math.degrees(math.atan2(d[0],d[2])) if abs(d[0])+abs(d[2])>1e-6 else 0
            w_=elo*.62;R=(ax*(-1 if d[2]>0 else 1),0,0) if abs(d[0])<abs(d[2]) else (0,0,ax*(1 if d[0]>0 else -1));k=gross
            for t in(-1,1):
                s.c(osso,(m[0]+(t*w_/2 if i%2 else 0)-k/2,m[1]-L/2,m[2]+(0 if i%2 else t*w_/2)-k/2),(k,L,k),mat,rot=R,pv=tuple(m))
                e=(w_,k,k) if i%2 else (k,k,w_);s.c(osso,(m[0]-e[0]/2,m[1]+t*L/2-k/2,m[2]-e[2]/2),e,mat,rot=R,pv=tuple(m))
    def cristais(s,osso,p,mat,n=4,l=1.4,comp=4,abre=32,sx=1,base=None):
        """Tufo de cristais que sai de p para cima, abrindo em leque."""
        for i in range(n):
            a=(i-(n-1)/2)/max(1,n-1)*2*abre;k=1-.38*abs(i-(n-1)/2)/max(1,n/2);s.ponta(osso,(p[0]+a/abre*l*.7,p[1],p[2]+(i%2)*l*.6),l*(.75+.25*k),comp*k,mat,(s.r.uniform(-16,16),0,-a*sx),3)
        if base:s.c(osso,(p[0]-l*1.3,p[1]-.4,p[2]-l),(l*2.6,.9,l*2.2),base)
    def caveira(s,osso,p,t,mat,olho):
        x,y,z=p;s.c(osso,(x-t/2,y,z-t*.3),(t,t*.72,t*.6),mat);s.c(osso,(x-t*.32,y-t*.3,z-t*.34),(t*.64,t*.34,t*.45),mat)
        for d in(-1,1):s.c(osso,(x+d*t*.24-t*.13,y+t*.16,z-t*.38),(t*.26,t*.24,t*.2),olho)
        for i in range(4):s.c(osso,(x-t*.28+i*t*.15,y-t*.36,z-t*.4),(t*.1,t*.16,t*.1),mat)
        s.c(osso,(x-t*.06,y+t*.02,z-t*.34),(t*.12,t*.14,t*.1),('liso','141014'))
    def rebites(s,osso,pts,mat,t=.55):
        for p in pts:s.c(osso,(p[0]-t/2,p[1]-t/2,p[2]-t/2),(t,t,t),mat)
    def lados(s,f):
        """Chama f(osso do braço, osso da perna, sinal de x) para os dois lados."""
        f('braco_direito','perna_direita',-1);f('braco_esquerdo','perna_esquerda',1)
    def m(s,osso,sx,o,t,mat,rot=None,pv=None):
        """Peça escrita para o lado esquerdo (x positivo), espelhada quando sx = -1."""
        if sx<0:
            o=(-o[0]-t[0],o[1],o[2]);rot=rot and (rot[0],-rot[1],-rot[2]);pv=pv and (-pv[0],pv[1],pv[2])
        s.c(osso,o,t,mat,rot=rot,pv=pv)
    def mp(s,osso,sx,p,l,comp,mat,rot=(0,0,0),n=4,fim=None):s.ponta(osso,(p[0]*sx,p[1],p[2]),l,comp,mat,(rot[0],rot[1]*sx,rot[2]*sx),n,fim)
PECAS={}
def peca(*ns):
    def d(f):
        for n in ns:PECAS[n]=f
        return f
    return d
def armadura(b,M,A,G,C,ombro=True,elmo=True,espinho=None,saia=True):
    """Armadura completa por cima do corpo dos chefes de forma humana. M metal, A borda, G gema, C couro."""
    E=espinho or A
    # peitoral em placas
    b.dos2('corpo',(.35,17.3,-4.4),(4.5,4.3,1.5),M,rot=(-7,9,0));b.dos2('corpo',(.3,21.3,-4.35),(4.9,.75,1.4),A,rot=(0,7,0));b.dos2('corpo',(.5,16.7,-4.2),(4.2,.6,1.2),A,rot=(0,8,0))
    for i in range(3):
        y=14.9-i*1.75;l=8.8-i*.7;b.c('corpo',(-l/2,y,-4.0+i*.12),(l,1.45,1.2),M,rot=(-14,0,0));b.c('corpo',(-l/2-.15,y-.1,-4.15+i*.12),(l+.3,.42,1.2),A,rot=(-14,0,0))
    b.c('corpo',(-.55,10.2,-4.75),(1.1,6.6,1.2),A);b.losango('corpo',(0,19.4,-5.0),2.7,1.3,A,G)
    b.dos2('corpo',(5,12,-2.4),(.7,8.6,4.8),M);b.dos2('corpo',(5.3,14,-1.6),(.7,.6,3.2),A);b.dos2('corpo',(5.3,17,-1.6),(.7,.6,3.2),A)
    # gola
    b.c('corpo',(-3.9,22.9,-3.9),(7.8,1.1,1.1),A);b.dos2('corpo',(3.5,22.8,-3.5),(1.1,2.9,6.4),M,rot=(0,0,-12));b.dos2('corpo',(3.7,25.4,-3.3),(.8,.5,6),A,rot=(0,0,-12))
    # cinto
    b.c('corpo',(-5.3,8.4,-3.6),(10.6,1.8,7.2),C);b.c('corpo',(-1.9,7.8,-4.5),(3.8,3,1.2),A);b.c('corpo',(-1.1,8.5,-4.9),(2.2,1.6,.8),G);b.rebites('corpo',[(x*k,9.3,-3.7) for x in(2.7,3.7,4.7) for k in(-1,1)],A,.6)
    b.dos2('corpo',(3.1,6.2,-4.3),(1.7,2.4,1.2),C);b.dos2('corpo',(3.0,7.9,-4.45),(1.9,.7,1.4),A)
    if saia:
        for k,(x,l,r) in enumerate(((.7,2.9,4),(3.4,2.5,9))):b.dos2('corpo',(x,3.1+k*.5,-4.1),(l,5.6-k*.5,.8),M,rot=(-9,0,r));b.dos2('corpo',(x-.1,2.8+k*.5,-4.25),(l+.2,.6,1),A,rot=(-9,0,r))
        b.dos2('corpo',(5.0,3.2,-2.6),(.8,5.6,5.2),M,rot=(0,0,9));b.dos2('corpo',(5.0,2.9,-2.7),(.95,.6,5.4),A,rot=(0,0,9))
    def lado(br,pe,sx):
        m=lambda *a,**k:b.m(br,sx,*a,**k);p=lambda *a,**k:b.m(pe,sx,*a,**k)
        if ombro:
            # três lâminas que descem do ombro, cada uma com a borda
            for i in range(3):m((4.7+i*.25,24.2-i*1.9,-4.1+i*.25),(6.4-i*.3,2,8.2-i*.5),M,rot=(0,0,-8-i*4));m((4.6+i*.25,23.9-i*1.9,-4.3+i*.25),(6.8-i*.3,.55,8.6-i*.5),A,rot=(0,0,-8-i*4))
            m((4.9,28.2,-3.7),(5.9,.8,7.4),A);b.rebites(br,[((5.4+k*2.4)*sx,25.6,-4.4) for k in range(3)],A,.7)
            for i,(z,c) in enumerate(((-2.2,3.6),(0,5),(2.2,3.6))):b.mp(br,sx,(8.6,28.4,z),1.6,c,E,(z*5,0,-34),4)
            b.c(br,(7.4*sx-1,24.9,-4.9),(2,2,1),A,rot=(0,0,45));b.c(br,(7.4*sx-.6,25.3,-5.3),(1.2,1.2,1),G,rot=(0,0,45))
        # braçadeira e luva
        m((4.5,13.4,-3.6),(5.4,4.4,7.2),M);m((4.3,17.4,-3.8),(5.8,.7,7.6),A);m((4.3,13,-3.8),(5.8,.7,7.6),A);m((9.7,14.2,-1.6),(.8,2.8,3.2),A)
        for i in range(3):b.mp(br,sx,(9.8,14.1+i*1.3,0),1.1,2.6-i*.4,E,(0,0,-68),3)
        for i in range(4):m((5.1+i*1.15,11.9,-3.9),(.95,1.2,.9),A)
        # joelho, canela e bota
        p((.35,5.9,-4.1),(4,2.6,1.4),M);b.c(pe,(2.35*sx-1.1,6.1,-4.8),(2.2,2.2,1.2),A,rot=(0,0,45));b.mp(pe,sx,(2.35,7.1,-4.9),1.1,2.2,E,(-62,0,0),3)
        p((.5,1.9,-3.9),(3.7,3.9,.9),M);p((1.95,1.7,-4.4),(.8,4.4,.9),A);p((0,0,-4.6),(4.7,1.6,2),M);p((0,1.5,-4.5),(4.7,.5,1.6),A);p((4.4,2.4,-1.8),(.6,6,3),M);b.mp(pe,sx,(2.35,2.2,2.4),1,2.2,E,(58,0,0),3)
        p((-.1,9.6,-3.5),(4.8,.7,6.2),A)
    b.lados(lado)
    if elmo:
        b.c('cabeca',(-4.9,30.3,-5.1),(9.8,1,1.3),A);b.c('cabeca',(-.5,27.2,-5.2),(1,3.6,1),A);b.dos2('cabeca',(3.2,24,-5.0),(1.7,4.4,2.2),M,rot=(0,-10,0));b.dos2('cabeca',(3.1,23.8,-5.15),(1.9,.55,2.4),A,rot=(0,-10,0))
        b.dos2('cabeca',(4.4,26.4,-1.6),(.9,3.2,3.2),A);b.dos2('cabeca',(5,27.2,-.8),(.6,1.6,1.6),G);b.c('cabeca',(-3.9,24,-4.9),(7.8,1.1,.9),M)
        for i in range(5):b.c('cabeca',(-2.6+i*1.2,24.2,-5.2),(.4,2,.6),A)
def dobras(b,mat,x0,x1,y0,y1,z,n=6,osso='capa',barra=None):
    """Pregas da capa em volume."""
    l=(x1-x0)/n
    for i in range(n):h=b.r.uniform(-.8,.8);b.c(osso,(x0+i*l+.12,y0+h,z),(l*.62,y1-y0-h,.8+.35*(i%2)),mat);barra and b.c(osso,(x0+i*l+.05,y0+h-.2,z-.05),(l*.72,.7,1+.35*(i%2)),barra)
def arma(b,osso,cx,y0,y1,cz,M,A,G,tipo='espinho'):
    """Enfeites da arma do chefe: guarda com pontas, gemas soltas em volta da lâmina e pingente no cabo."""
    L=y1-y0;g=y0+L*.31
    for s in(-1,1):
        b.ponta(osso,(cx,g,cz+s*3.4),1.5,4.4,A,(s*62,0,0),4);b.ponta(osso,(cx,g+1.2,cz+s*2.2),1.2,3.4,M,(s*36,0,0),3)
        b.c(osso,(cx+s*1.5-.6,g-.6,cz-.8),(1.2,1.6,1.6),G,rot=(45,0,0))
    if tipo=='cristal':
        for i in range(6):
            f=.42+i*.085;s=1 if i%2 else -1;b.ponta(osso,(cx,y0+L*f,cz+s*2.1),1.2,3.2-i*.25,G,(s*(58-i*4),0,0),3)
    elif tipo=='espinho':
        for i in range(5):
            f=.45+i*.1;s=1 if i%2 else -1;b.ponta(osso,(cx,y0+L*f,cz+s*2.0),1,2.4,A,(s*70,0,0),3)
    if tipo!='nada':
        for i in range(4):b.c(osso,(cx-1.45,y0+L*(.44+.12*i),cz-.45),(2.9,1.3,.9),G,rot=(45,0,0))
    b.corrente(osso,(cx,y0+.6,cz),(cx,y0-3.6,cz+.02),A,1.2);b.c(osso,(cx-.7,y0-5,cz-.7),(1.4,1.4,1.4),G,rot=(0,45,0))
AZ=lambda c,d:('metal',c,d)
@peca('mestre')
def _(b):
    M,A,G,C=AZ('5a5288','2a2648'),AZ('ffd257','9a6a18'),('gema','fff6d0','ffb020'),('pano','5a2418','8a3a20')
    armadura(b,M,A,G,C);dobras(b,('pano','8a1230','ffd257'),-5.8,5.8,.2,22.5,4.1,barra=A);arma(b,'arma',-6.8,7,49,0,M,A,('gema','f0c8ff','a040ff'),'cristal')
    # coroa de três lâminas com as cores da Trindade
    for x,c in((-3,'ff8f1f'),(0,'cdf2ea'),(3,'f2545b')):b.ponta('cabeca',(x,37.6 if x==0 else 36.4,-3.4),1.3,4.6 if x==0 else 3.4,AZ(c,'7a4a18'),(-8,0,-x*4),4);b.losango('cabeca',(x,34.6,-4.7),1.7,1,A,('gema','ffffff',c))
    for s in(-1,1):b.corrente('corpo',(s*4.6,21.6,-4.9),(s*.9,16.2,-5.6),A,1.0,1.2)
    b.c('corpo',(-6.2,21.8,2.6),(12.4,2.2,2.4),('pelo','e8dcc0','b8a888'));b.dos2('corpo',(4.6,20.8,2.2),(2.2,2.2,2.8),('pelo','e8dcc0','b8a888'))
    # bainhas vazias nas costas: as lâminas que saíram delas giram em volta
    for i,c in enumerate(('ff8f1f','cdf2ea','f2545b')):b.c('corpo',(-1+(i-1)*2.6,8,5.4),(1.9,13,1.6),AZ('3a2a18','1a1208'),rot=(0,0,(i-1)*-24),pv=(0,14,6));b.c('corpo',(-1.2+(i-1)*2.6,20,5.2),(2.3,1.2,2),AZ(c,'6a4a18'),rot=(0,0,(i-1)*-24),pv=(0,14,6))
@peca('conde')
def _(b):
    M,A,G,C=AZ('4a3442','20141c'),AZ('b01c38','5a0a18'),('gema','ffd0d8','ff1838'),('pano','2a0c14','6a1020')
    armadura(b,M,A,G,C,espinho=AZ('c8b8b0','6a5450'));dobras(b,('pano','6c0c1c','ff3048'),-5.8,5.8,2.6,22.5,4.1);arma(b,'arma',-6.8,7,41,0,M,A,G,'espinho')
    # gola alta de morcego, presas e cálice no cinto
    for s in(-1,1):
        for i in range(3):b.ponta('gola',(s*(3.6+i*1.1),30.4-i*.7,-1.4+i*1.4),1.2,4-i*.5,A,(8,0,-s*(14+i*12)),4)
        b.ponta('cabeca',(s*1.3,25.2,-4.9),.7,1.8,('osso','fff4ea'),(180,0,0),3)
        # ossos dos dedos da asa em volume
        o='asa_d' if s<0 else 'asa_e'
        for i in range(4):b.ponta(o,(s*3.2,24,4.6),1.3,15.5-i*1.6,('chifre','8a3040'),(4,0,-s*(38+i*26)),6,('osso','ffe0d8'))
        b.c(o,(s*3.2-1.2,22.8,3.8),(2.4,2.4,2),A,rot=(0,0,45));b.c(o,(s*3.2-.7,23.3,3.4),(1.4,1.4,1),G,rot=(0,0,45))
    b.caveira('corpo',(0,12.6,-5.0),3,('osso','e8d8d0'),('brilho','ffb0b8','ff1838'))
    for i in range(6):b.ponta('halo',(math.sin(i*1.05-2.6)*8.6,33.8+math.cos(i*1.05-2.6)*8.6,6),1.1,2.8,G,(0,0,-math.degrees(i*1.05-2.6)),3)
@peca('arauto')
def _(b):
    M,A,G,C=AZ('dfe4f0','8a98b8'),AZ('ffd257','a8741c'),('gema','ffffff','ffd860'),('pano','2c58b4','ffdc62')
    armadura(b,M,A,G,C,espinho=AZ('fff0b0','d99a2b'));dobras(b,('pano','2c58b4','ffd257'),-5.8,5.8,2.6,22.5,4.1,barra=A);arma(b,'arma',-6.8,7,41,0,M,A,G,'cristal')
    for s in(-1,1):
        o='asa_d' if s<0 else 'asa_e'
        # penas em três fileiras
        for f in range(3):
            for i in range(7-f):a=12+i*(21-f);l=(12.5-f*3)*(1-.06*i);b.c(o,(s*2.6-.95,22,3.4+f*.7 if 0 else 4.0-f*.55),(1.9,l,.7),AZ('f4f6fc','b8c4dc') if f<2 else AZ('ffe9a0','c89030'),rot=(0,0,-s*a),pv=(s*2.6,21,4.4))
        b.ponta('cabeca',(s*4.9,28,-.6),1.5,6,AZ('f4f6fc','b8c4dc'),(24,0,-s*22),4);b.ponta('cabeca',(s*5,27,.6),1.2,4.6,A,(42,0,-s*28),4)
    for i in range(8):a=i*math.pi/4;b.c('halo',(math.sin(a)*8.2-.8,35+math.cos(a)*8.2-.8,3.4),(1.6,1.6,2.2),G,rot=(0,0,45+math.degrees(-a)))
    for i in range(8):a=(i+.5)*math.pi/4;b.ponta('halo',(math.sin(a)*8.6,35+math.cos(a)*8.6,4.5),1.2,3.4,A,(0,0,-math.degrees(a)),3)
    # correntes do Graal e o livro da lei
    for s in(-1,1):b.corrente('corpo',(s*4.2,21.8,-4.8),(s*1.5,19.6,-5.2),A,.9,.6)
    b.c('corpo',(3.9,3.2,-5.4),(3.2,4,1.5),('pano','6a3a1c','ffd257'));b.c('corpo',(4.1,3.4,-5.1),(3.1,3.6,1.1),('liso','f4ead0'));b.losango('corpo',(5.5,5.2,-5.5),1.3,.7,A,G)
@peca('carcereiro')
def _(b):
    M,A,G,C=AZ('56606e','262c36'),AZ('9aa4b4','4a5260'),('gema','d8fff8','30e8d0'),('pano','3c2426','5a3a30')
    F=AZ('3a4250','161a22');armadura(b,M,A,G,C,elmo=False,espinho=F);dobras(b,('pano','0b4a58','48f0d8'),-5.8,5.8,2.6,22.5,4.1)
    # cadeado no peito, com o buraco da chave aceso
    b.c('corpo',(-2.4,15.8,-6.2),(4.8,4.4,1.6),AZ('d8a050','7a5628'));b.c('corpo',(-.5,17.4,-6.5),(1,1.2,.8),G);b.c('corpo',(-.25,16.4,-6.5),(.5,1.2,.8),G)
    for x in(-1.8,1):b.c('corpo',(x,20,-5.8),(.8,2,.8),A)
    b.c('corpo',(-1.8,21.6,-5.8),(3.6,.8,.8),A)
    # grades do elmo e trancas
    for i in range(5):b.c('capuz',(-3.6+i*1.65,24.4,-5.9),(.6,9.4,.8),A)
    for y in(26.4,30.6):b.c('capuz',(-4.8,y,-6.1),(9.6,.7,.8),F)
    b.dos2('capuz',(4.5,27,-2.6),(1,4,4),F);b.rebites('capuz',[(s*5.4,y,z) for s in(-1,1) for y in(27.6,30.4) for z in(-2,.8)],A,.8)
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo'
        # algemas com a corrente arrebentada
        b.m(o,s,(4,11.9,-3.9),(6.4,1.8,7.8),F);b.corrente(o,(s*10.2,12.8,0),(s*13.4,5.4,.4),A,1.5);b.corrente('corpo',(s*5.4,22,3.6),(s*5.6,6,5.4),A,1.4)
        b.corrente('perna_direita' if s<0 else 'perna_esquerda',(s*4.8,1.6,0),(s*9.6,.8,.6),A,1.3);b.c('perna_direita' if s<0 else 'perna_esquerda',(s*2.3-2.8,.9,-3.7),(5.6,1.6,6.8),F)
    # molho de chaves no cinto
    b.c('corpo',(-5.6,5.6,-4.9),(2.2,.4,.4),A);b.c('corpo',(-5.6,7.4,-4.9),(2.2,.4,.4),A);b.dos2('corpo',(3.5,5.6,-4.9),(.4,2.2,.4),A)
    for i in range(3):b.c('corpo',(-5.4+i*.8,2.2+i*.4,-5),(.4,3.6,.4),AZ('d8b070','8a5a20'),rot=(0,0,(i-1)*18),pv=(-4.5,6,-4.8));b.c('corpo',(-5.4+i*.8,2.2+i*.4,-5),(1.1,.4,.4),AZ('d8b070','8a5a20'),rot=(0,0,(i-1)*18),pv=(-4.5,6,-4.8))
    # a chave gigante: dentes, aro com espinhos e almas presas
    for i in range(3):b.c('arma',(-10.6-.4*i,31+i*2.4,-1.3),(3.2,1.4,2.6),AZ('d8b070','7a5628'))
    for i in range(6):a=i*math.pi/3;b.ponta('arma',(-5.3+math.sin(a)*4.6,4.8+math.cos(a)*4.6,0),1.2,2.6,F,(0,0,-math.degrees(a)),3)
    b.c('arma',(-6.6,3.5,-1.5),(2.6,2.6,3),G,rot=(0,0,45));b.corrente('arma',(-6.4,12,1),(-6.4,30,1.02),A,1.6)
    b.cristais('lanterna',(6.8,12,0),('gema','d8fff8','30e8d0'),3,1.1,3,30)
@peca('guarda_inverno')
def _(b):
    M,A,G,C=AZ('6ca4d0','1c4068'),AZ('d8ecf8','7ab0d8'),('gema','ffffff','60d0ff'),('pelo','e8f4fc','a8c8e0')
    X=('gelo','a8e4ff');armadura(b,M,A,G,C,espinho=X);dobras(b,('pano','3c70a0','d8ecf8'),-5.8,5.8,2.6,22.5,4.1);arma(b,'arma',-6.8,7,41,0,M,A,G,'cristal')
    b.c('corpo',(-6.4,21.6,2.4),(12.8,2.8,2.8),('pelo','f4fbff','b8d4e8'));b.dos2('corpo',(4.4,21,-4.2),(2.2,2.6,8.6),('pelo','f4fbff','b8d4e8'))
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo';q='perna_direita' if s<0 else 'perna_esquerda'
        b.cristais(o,(s*8,28.4,.4),G,5,1.6,7,44)
        for i in range(5):b.ponta(o,(s*(5.6+i*1.2),19.6,-4.0+(i%2)*.4),.7,1.8+(i*7%3)*.9,X,(180,0,0),3);b.ponta(o,(s*10.8,19.4,-3+i*1.5),.7,1.6+(i*5%3)*.9,X,(180,0,0),3)
        b.cristais(q,(s*2.6,4.8,-4.2),G,3,.9,2.6,34);b.ponta('cabeca',(s*4.6,30.6,-.6),1.6,6.4,X,(14,0,-s*30),4)
        for i in range(4):b.ponta('asa_d' if s<0 else 'asa_e',(s*(4+i*2.4),24+i*2.2,4.4),1.3,4.6,G,(0,0,-s*(24+i*17)),4)
    for i in range(6):b.ponta('corpo',(-3.8+i*1.5,3.2,-4.4),.7,1.6+(i*5%3)*.8,X,(180,0,0),3)
@peca('guarda_tempestade')
def _(b):
    M,A,G,C=AZ('4c5284','222648'),AZ('ffd830','a87810'),('gema','ffffff','ffe135'),('pano','2c2006','8a6a18')
    armadura(b,M,A,G,C);dobras(b,('pano','222648','ffe135'),-5.8,5.8,2.6,22.5,4.1);arma(b,'arma',-6.8,7,41,0,M,A,G,'espinho')
    cob=AZ('d8783c','7a3a18')
    def raio(o,x,y,z,k,s):
        for i,(dx,dy) in enumerate(((0,0),(1.3,1.7),(.3,3.4),(1.6,5.1))):b.c(o,(x+s*dx*k-.55*k,y+dy*k,z),(1.1*k,2.3*k,.9*k),G,rot=(0,0,(-34 if i%2 else 34)*s))
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo'
        # bobinas de cobre nos braços, com o para-raios
        for i in range(4):b.m(o,s,(4.3,18.6+i*.95 if 0 else 18.4+i*.9,-3.9),(5.8,.45,7.8),cob)
        b.m(o,s,(9.6,17.6,-.8),(1.2,7,1.6),cob);b.ponta(o,(s*8,29,0),1.1,9,cob,(0,0,-s*12),5,G);raio(o,s*8.4,29.4,2.4,1.05,s);raio('cabeca',s*4.8,30,-.8,.85,s);raio('perna_direita' if s<0 else 'perna_esquerda',s*4.6,1.2,-1,.7,s)
    raio('corpo',-1.4,12.2,-5.6,.62,1)
    for i in range(8):a=i*math.pi/4;b.c('halo',(math.sin(a)*13.2-1,22+math.cos(a)*13.2-1,3.4),(2,2,2.4),cob if i%2 else G,rot=(0,0,45));i%2 or b.ponta('halo',(math.sin(a)*13.6,22+math.cos(a)*13.6,4.5),1.3,4,A,(0,0,-math.degrees(a)),4)

@peca('senhor_brasas')
def _(b):
    M,A,G,F=AZ('3a2c38','161016'),AZ('f0a030','8a4a10'),('brilho','fff0a0','ff5a10'),AZ('2a2028','0e0a0e')
    # peitoral de fornalha: grade na frente do fogo
    b.c('corpo',(-4,15.5,-6),(8,8.5,1.4),G)
    for x in range(5):b.c('corpo',(-4+x*1.85,15,-6.9),(.7,9.6,.9),F)
    b.c('corpo',(-5,23.8,-7),(10,1.5,2),A);b.c('corpo',(-5,14,-7),(10,1.4,2),A);b.dos2('corpo',(4.2,14.4,-6.9),(1.4,10,1.9),A);b.rebites('corpo',[(x,y,-7.2) for x in(-4.3,4.3) for y in(14.7,24.5)],F,1)
    b.dos2('corpo',(.6,25.2,-6.4),(6.4,2.4,2),M,rot=(0,-6,0));b.dos2('corpo',(6.6,12,-3.6),(1.6,13,7.2),M)
    for i in range(3):b.dos2('corpo',(7.7,14+i*3.6,-2.6),(.8,1,5.2),A)
    b.c('corpo',(-8.2,9.6,-5.8),(16.4,2.6,11),F);b.caveira('corpo',(0,10.2,-6.6),4.6,('chifre','c8b8a8'),G);b.rebites('corpo',[(s*x,10.9,-6) for x in(4,5.6,7.2) for s in(-1,1)],A,.9)
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo';q='perna_direita' if s<0 else 'perna_esquerda';b2='braco2_d' if s<0 else 'braco2_e'
        for i in range(3):b.m(o,s,(6.4+i*.4,29.6-i*2.3,-5+i*.3),(8.6-i*.4,2.4,10-i*.6),M,rot=(0,0,-10-i*5));b.m(o,s,(6.3+i*.4,29.2-i*2.3,-5.2+i*.3),(9-i*.4,.7,10.4-i*.6),A,rot=(0,0,-10-i*5))
        b.caveira(o,(s*10.6,33.6,-3.6),4.2,('chifre','c8b8a8'),G)
        for z,h in((-1,6),(1.6,7.5),(4,5)):b.mp(o,s,(11.8,33.4,z),2.2,h,('chifre','3a2830','ff7a20'),(z*4,0,-30),5,G)
        b.m(o,s,(6.2,13.4,-4.6),(7.6,5.6,9.2),M);b.m(o,s,(6,18.6,-4.8),(8,.9,9.6),A);b.m(o,s,(6,13,-4.8),(8,.9,9.6),A)
        for i in range(3):b.mp(o,s,(13.6,14.4+i*1.6,0),1.5,3.6-i*.5,('chifre','3a2830'),(0,0,-70),4,G)
        b.m(b2,s,(6,6.4,-2),(5,4,6),F);b.m(b2,s,(5.8,10,-2.2),(5.4,.7,6.4),A)
        for i in range(4):b.mp(b2,s,(6.8+i*1.1,6.6,-1.8),.9,2.6,('chifre','2a1a1a','ff7a20'),(-150,0,0),3,G)
        b.m(q,s,(.7,6.2,-4.8),(5,3.6,1.6),M);b.c(q,(s*3.2-1.3,6.9,-5.5),(2.6,2.6,1.2),A,rot=(0,0,45));b.mp(q,s,(3.2,8.2,-5.6),1.4,3.2,('chifre','3a2830'),(-62,0,0),4,G)
        b.m(q,s,(.2,0,-5.2),(6,2,2.4),M);b.m(q,s,(.9,2,-4.6),(4.6,4.2,1.2),M);b.m(q,s,(5.4,1.6,-2.4),(.9,8,4.4),M)
        b.corrente('corpo',(s*7.4,26.5,-6.4),(s*2.4,13.4,-7.4),F,1.7,1.4)
    for i in range(7):x=-7+i*2;b.ponta('capa',(x+1,-1.2,5.2),1.2,2.4+(i*3%4)*.7,G,(180,0,0),3);b.c('capa',(x,0,5.2),(1.3,26,.9+.4*(i%2)),('pano','5a0d14','ff7a20'))
    # chifres maiores na coroa e brasas soltas
    for s in(-1,1):
        b.ponta('cabeca',(s*6.6,37.5,-1),2.6,8,('chifre','3a2830'),(-10,0,-s*48),5);b.ponta('cabeca',(s*11.6,42.4,-2),1.9,7,('chifre','3a2830','ff7a20'),(-18,0,s*10),5,G)
        b.dos2('cabeca',(3.6,28.4,-6.4),(2,5,2.4),M,rot=(0,-10,0)) if s>0 else None
    b.c('cabeca',(-6.2,37.6,-6.4),(12.4,1.8,1.6),A);b.losango('cabeca',(0,39.6,-6.6),3,1.4,A,G)
    arma(b,'arma',-9.5,8,50,0,F,A,G,'cristal')
def manto(b,M,A,G,P,ossos=None,cr=None):
    """Chefes de manto: costelas por fora, colar em camadas, mangas e garras. """
    X=ossos or ('osso','e0d8cc')
    for i in range(4):
        y=25.6-i*2.1;l=5.8-i*.5
        for s in(-1,1):
            b.m('corpo',s,(.5,y,-4.9),(l,.9,.9),X,rot=(0,0,-12));b.m('corpo',s,(l+.1,y-1.1,-4.6),(.9,1.2,5.4),X)
    b.c('corpo',(-.7,18.4,-5.1),(1.4,9,1.1),X)
    for i in range(5):b.c('corpo',(-.9,18+i*2.1,3.6),(1.8,1.3,1.6),X);b.ponta('corpo',(0,18.8+i*2.1,5),1,2.6,X,(52,0,0),3)
    b.losango('corpo',(0,21.4,-5.8),3.4,1.6,A,G)
    # colar largo em três voltas
    for i in range(3):
        r=8.2-i*1.4;b.c('corpo',(-r,27.6+i*.9,-5.2+i*.5),(2*r,1.1,1.6),M if i%2==0 else A);b.dos2('corpo',(r-1.2,27.6+i*.9,-5+i*.5),(1.6,1.1,10-i),M if i%2==0 else A)
    b.c('manto',(-6.6,16.4,-4.8),(13.2,1.9,9.6),A);b.c('manto',(-1.7,15.6,-5.6),(3.4,3.4,1.4),A,rot=(0,0,45));b.c('manto',(-1,16.3,-6.1),(2,2,1),G,rot=(0,0,45))
    for i in range(6):
        x=(-5,0,5,-4.5,.4,5.4)[i];z=-4.9 if i<3 else 4.7;y=(-3,-5,-7,-3,-5,-7)[i];o=f'tira{i}';b.c(o,(x-.45,y+1,z-.3),(.9,11.5,.7),A if i in(1,4) else P);b.ponta(o,(x-1.2,y+.4,z),.8,2.2,P,(180,0,0),3);b.ponta(o,(x+1.3,y+.4,z),.8,1.6,P,(180,0,0),3)
        i%3==1 and b.c(o,(x-.9,y+7.6,z-.6),(1.8,1.8,1.2),G,rot=(0,0,45))
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo'
        for i in range(3):b.m(o,s,(4.7+i*.4,30.6-i*1.7,-4.7+i*.2),(7.8-i*.2,1.9,9.4-i*.4),M if i%2==0 else A,rot=(0,0,-9-i*5))
        for z,h in((-2.6,4),(0,5.6),(2.6,4)):b.mp(o,s,(9.4,33.6,z),1.6,h,cr or X,(z*4,0,-34),4)
        b.m(o,s,(4.4,13.6,-4.5),(7.8,1.5,9),A);b.m(o,s,(4.2,12.8,-4.7),(8.2,.8,9.4),P)
        for i in range(4):b.mp(o,s,(5.6+i*1.4,10,-3.2),.9,3,X,(-160,0,0),3)
@peca('soberano')
def _(b):
    M,A,G=AZ('2a4a52','101c22'),AZ('e8b840','8a5a14'),('gema','ffffff','60ffe0');P=('pano','1a1434','12908a')
    manto(b,M,A,G,P,AZ('a8c4c8','4a666c'),G);b.den=2
    for i in range(12):a=i*math.pi/6;R=25 if i%3==0 else 20;x,y=math.sin(a)*R,30+math.cos(a)*R;b.ponta('halo',(x,y,9),2.2,6 if i%3 else 10,G if i%3==0 else AZ('b9c8ff','4a5a9a'),(0,0,-math.degrees(a)),5);b.c('halo',(x-1.4,y-1.4,7.4),(2.8,2.8,3.2),A,rot=(0,0,45-math.degrees(a)))
    for i in range(5):b.ponta('cabeca',((i-2)*2.6,42.6-abs(i-2)*1.2,-4.6),1.6,6.4-abs(i-2)*1.2,A,(-6,0,-(i-2)*9),5,G)
    b.c('cabeca',(-7,39.4,-7.2),(14,1.5,1.6),A);b.losango('cabeca',(0,41.4,-7.4),3,1.4,A,G)
    for s in(-1,1):
        o='garra_d' if s<0 else 'garra_e';b.c(o,(s*21-4.6,19.8,-9.4),(9.2,1.4,6),A);b.c(o,(s*21-1.6,20.6,-10),(3.2,3.2,1.4),G,rot=(0,0,45))
        for i in range(4):b.ponta(o,(s*21-3.4+i*2.3,9.4,-6.6),1.3,3.4,AZ('a8c4c8','4a666c'),(-168,0,0),4)
        for i in range(4):b.c(o,(s*21-3.9+i*2.3,13.4,-9.2),(1.5,1.6,1.2),A)
    arma(b,'arma',-7.2,-6,44,0,M,A,G,'nada')
@peca('guarda_crepusculo')
def _(b):
    M,A,G=AZ('5a6678','1e2430'),AZ('8a5ad8','35196b'),('gema','f0e0ff','a040ff');P=('pano','20163c','8a5ad8');manto(b,M,A,G,P,None,G)
    for i in range(7):b.ponta('coroa',((i-3)*1.6,41.4-abs(i-3)*.5,-3+abs(i-3)*.7),1.3,5.6-abs(i-3)*.9,G,(-4,0,-(i-3)*9),4)
    # lua minguante atrás da cabeça
    for i in range(9):a=-2.2+i*.5;b.c('halo',(math.sin(a)*9.4-1.5,30+math.cos(a)*9.4-1.5,3.2),(3,3,2.4),A,rot=(0,0,-math.degrees(a)));i%2 or b.ponta('halo',(math.sin(a)*10.4,30+math.cos(a)*10.4,4.4),1.4,4.4,G,(0,0,-math.degrees(a)),4)
    b.corrente('corpo',(-6.4,28,-5.4),(6.4,28,-5.3),A,1.4,1.6);arma(b,'arma',-7.2,-4,36,0,M,A,G,'nada')
@peca('guarda_podridao')
def _(b):
    M,A,G=AZ('5a5a30','22260e'),('madeira','6a4a2a'),('gema','f6ffc0','8fe030');P=('pano','3a3e1c','74cf2c');manto(b,M,A,G,P,('osso','d8d0a0'),('chifre','6a5a34'))
    def cogu(o,p,t,rot=(0,0,0),cor='74cf2c'):b.c(o,(p[0]-t*.22,p[1],p[2]-t*.22),(t*.44,t*.7,t*.44),('osso','e8e4c0'),rot=rot,pv=p);b.c(o,(p[0]-t*.6,p[1]+t*.6,p[2]-t*.6),(t*1.2,t*.42,t*1.2),('escama',cor,'f0ffb0'),rot=rot,pv=p);b.c(o,(p[0]-t*.36,p[1]+t*.98,p[2]-t*.36),(t*.72,t*.24,t*.72),('escama',cor,'f0ffb0'),rot=rot,pv=p);b.c(o,(p[0]-t*.42,p[1]+t*.5,p[2]-t*.42),(t*.84,t*.14,t*.84),G,rot=rot,pv=p)
    r=b.r
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo'
        for i in range(5):cogu(o,(s*(6+i*1.3),33.4,-3.4+(i*3%5)*1.5),r.uniform(1.6,3.2),(r.uniform(-14,14),0,-s*i*8),('74cf2c','3d9626','b8d84a')[i%3])
        for i in range(4):cogu(o,(s*11.6,18+i*3.4,-2+(i%2)*3),1.6+i*.2,(0,0,-s*76),'8fd63c')
        b.corrente('corpo',(s*6,27.6,-5.2),(s*1.6,17,-5.9),('madeira','4c6a1c'),1.3,1.2)
    for i in range(6):cogu('corpo',(-4.6+i*1.8,17.4+(i*5%4)*1.4,4),1.8+(i%3)*.5,(66,0,0),('74cf2c','b8d84a')[i%2])
    for i in range(7):b.ponta('cabeca',((i-3)*1.3,37.6,-4.4+(i%2)*.5),.8,2.6+(i*3%4)*.7,('madeira','6a4a2a'),(-20,0,-(i-3)*14),4)
    for i in range(6):b.ponta('manto',(-5+i*2,6.4,-4.4),.7,3+(i*5%4),('madeira','4c6a1c'),(180,0,0),3)
    arma(b,'arma',-7.2,-4,36,0,M,A,G,'nada')
@peca('soberano_2')
def _(b):
    M,A,G=AZ('3a3468','141028'),AZ('f0c040','8a5a14'),('gema','ffffff','c060ff');T=('gema','ffffff','40f0d8');O=AZ('c8bce8','5a4a8a')
    for i in range(4):
        y=33.6-i*3;l=9-i*.9
        for s in(-1,1):b.m('corpo',s,(.8,y,-6.8),(l,1.4,1.4),O,rot=(0,0,-12));b.m('corpo',s,(l+.3,y-1.8,-6.4),(1.4,1.8,8),O)
    b.c('corpo',(-1.2,21,-7),(2.4,16,1.4),O)
    # o olho do peito ganha pálpebras e cílios de lâmina
    for i in range(10):a=i*math.pi/5;b.ponta('corpo',(math.sin(a)*3.6,31+math.cos(a)*3.6,-7),1.3,3.6,A,(-14,0,-math.degrees(a)),4)
    b.c('corpo',(-2.2,28.8,-8),(4.4,4.4,1.6),A,rot=(0,0,45));b.c('corpo',(-1.4,29.6,-8.6),(2.8,2.8,1.4),G,rot=(0,0,45))
    for i in range(3):r=11.4-i*2;b.c('corpo',(-r,38.4+i*1.3,-6.8+i*.7),(2*r,1.5,2),M if i%2 else A);b.dos2('corpo',(r-1.6,38.4+i*1.3,-6.4+i*.7),(2.2,1.5,12-i),M if i%2 else A)
    for i in range(6):b.c('corpo',(-1.4,20+i*3.2,5),(2.8,2,2.4),O);b.ponta('corpo',(0,21+i*3.2,7),1.7,5,T if i%2 else G,(48,0,0),4)
    for i in range(5):
        o=f'cauda{i}';y=15.4-i*6.7;l=4.4-i*.75;b.c(o,(-l-.4,y,-l-.4),(2*l+.8,1.4,2*l+.8),A)
        for s in(-1,1):b.ponta(o,(s*(l+.2),y+.6,0),1.4-i*.15,4.6-i*.5,T if i%2 else G,(0,0,-s*118),4)
        b.c(o,(-.9,y-3,-l-.9),(1.8,1.8,1),G,rot=(0,0,45))
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo';w_='asa_d' if s<0 else 'asa_e';g='garra_d' if s<0 else 'garra_e'
        for i in range(4):b.m(o,s,(8.6+i*.5,36.6-i*2.3,-5.4+i*.3),(9.4-i*.4,2.5,10.8-i*.6),M if i%2==0 else A,rot=(0,0,-10-i*5))
        for z,h in((-3.4,6),(0,9),(3.4,6)):b.mp(o,s,(14,39.6,z),2.2,h,A,(z*4,0,-36),5,G)
        b.m(o,s,(8.2,14,-5),(8.4,6.4,10),M);b.m(o,s,(8,20,-5.2),(8.8,1,10.4),A);b.m(o,s,(8,13.4,-5.2),(8.8,1,10.4),A)
        for i in range(4):b.mp(o,s,(9.4+i*1.8,11,-3.6),1.2,3.8,O,(-158,0,0),4)
        for i in range(4):b.mp(g,s,(7.4+i*1,10.8,-1),1,3.4,O,(-172,0,0),4)
        b.m(g,s,(6.4,18,-2.4),(5,1.4,4.8),A)
        for i in range(5):a=16+i*27;b.c(w_,(s*8.4-1.1,41+5,3.6),(2.2,13,1),A,rot=(0,0,-s*a),pv=(s*8.4,41,6));b.c(w_,(s*8.4-1.5,41+17,3.4),(3,3,1.6),G if i%2 else T,rot=(0,0,-s*a+45),pv=(s*8.4,41,6)) if 0 else None
        b.c(w_,(s*8.4-2.6,38.4,3),(5.2,5.2,3),A,rot=(0,0,45));b.c(w_,(s*8.4-1.6,39.4,2.4),(3.2,3.2,2),T,rot=(0,0,45))
    for i in range(7):b.ponta('cabeca',((i-3)*2.6,54-abs(i-3)*1.7,-5),1.9,9-abs(i-3)*1.5,A,(-8,0,-(i-3)*10),5,G if i%2 else T)
    b.c('cabeca',(-7.4,50.4,-7.4),(14.8,1.9,2),A);b.losango('cabeca',(0,53,-7.6),3.6,1.6,A,G)
    for s in(-1,1):b.m('cabeca',s,(5,40.6,-7),(2.6,6.4,3),M,rot=(0,-12,0));b.m('cabeca',s,(4.8,40.2,-7.2),(3,.8,3.3),A,rot=(0,-12,0))
    for i in range(12):a=(i+.5)*math.pi/6;b.c('halo',(math.sin(a)*24-1.7,34+math.cos(a)*24-1.7,10.4),(3.4,3.4,3),A if i%2 else T,rot=(0,0,45-math.degrees(a)));i%2 and b.ponta('halo',(math.sin(a)*26,34+math.cos(a)*26,12),2,7,G,(0,0,-math.degrees(a)),5)
    arma(b,'arma',-11.6,8,60,0,M,A,G,'cristal');arma(b,'arma_e',11.6,-6,46,0,M,A,T,'nada')
def rocha(b,R,G,C,V):
    """Gigantes de pedra: placas soltas, cristais, correntes partidas e o núcleo atrás das grades. R pedra, C cristais, V veio."""
    r=b.r
    # núcleo do peito
    b.c('corpo',(-4.4,29.4,-7.6),(8.8,1.6,2),R);b.c('corpo',(-4.4,22,-7.6),(8.8,1.6,2),R);b.dos2('corpo',(3.4,22.6,-7.6),(1.6,8,2),R);b.c('corpo',(-3,24,-7),(6,5,1.2),G)
    for x in(-2,-.4,1.2):b.c('corpo',(x,23,-8),(.8,7,.8),AZ('6a5a5a','2a2020'))
    for i in range(9):s=-1 if i%2 else 1;t=r.uniform(2.6,4.4);b.c('corpo',(s*r.uniform(5.4,9)-t/2,16+i*2.3,-6.9),(t,t*.8,1.7),R,rot=(r.uniform(-12,12),r.uniform(-14,14),r.uniform(-25,25)))
    for i in range(3):b.c('corpo',(-5.6+i*.6,16.6-i*0+i*1.9,-6.9),(11.2-i*1.2,1.3,1.4),V if i%2 else R)
    # costas: serra de cristais e pedras
    for i in range(7):b.ponta('corpo',((i%3-1)*5.4,20+i*3.1,6.4),3.4-i*.1,8-(i%3)*1.4,C[i%len(C)],(46,0,-(i%3-1)*26),5)
    for i in range(8):t=r.uniform(3,5);b.c('corpo',(r.uniform(-9,9)-t/2,17+i*2.4,5.6),(t,t*.8,2.6),R,rot=(r.uniform(-12,12),0,r.uniform(-25,25)))
    # mandíbula, dentes e sobrancelha
    b.c('cabeca',(-7,33,-11.8),(14,2.6,3),R)
    for i in range(6):b.ponta('cabeca',(-5.4+i*2.16,35.2,-11.4),1.3,2.2+(i*3%2)*.6,('osso','e8dcc8'),(0,0,0),3)
    b.c('cabeca',(-7.8,41.6,-12.4),(15.6,2.2,3),R,rot=(-8,0,0))
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo';q='perna_direita' if s<0 else 'perna_esquerda'
        b.ponta('cabeca',(s*7.6,41,-7),3,8.6,('chifre','6a5450'),(-14,0,-s*52),5);b.ponta('cabeca',(s*13.6,46.4,-9),2.1,6.6,('chifre','8a746c'),(-26,0,s*14),5)
        b.m(o,s,(8,36.4,-6),(13,3.4,12),R,rot=(0,0,-7));b.m(o,s,(8.6,33.6,-5.6),(12.4,2.6,11.2),R,rot=(0,0,-14))
        for i,(z,h) in enumerate(((-3.6,8),(0,11),(3.4,8.4))):b.mp(o,s,(16,39,z),3.2,h,C[(i+(s>0))%len(C)],(z*3,0,-26),5)
        # manilha com corrente partida
        b.m(o,s,(7.8,15,-5.6),(13,3,11.2),AZ('5a5a64','22222a'));b.rebites(o,[(s*(9.6+k*3.2),16.5,-5.8) for k in range(4)],AZ('b0b0bc','5a5a64'),1.2);b.corrente(o,(s*20.6,16,0),(s*24.6,5,1),AZ('8a8a96','32323c'),2.6,0,.75)
        for i in range(4):b.m(o,s,(9+i*2.9,2,-6.2),(2.4,3.4,2.2),R);b.mp(o,s,(10.2+i*2.9,4,-6.4),1.5,3,C[i%len(C)],(-70,0,0),3)
        for i in range(4):t=r.uniform(2.4,3.8);b.m(o,s,(r.uniform(9,16),6+i*6.4 if i<2 else 8+i*6.6,-5.8),(t,t,1.8),R,rot=(0,0,r.uniform(-30,30)))
        for i in range(3):b.mp(o,s,(19.6,20+i*4.4,0),2.4,6-i,C[(i+1)%len(C)],(0,0,-62),4)
        b.m(q,s,(.4,9.4,-7),(7.8,4.6,2.2),R);b.mp(q,s,(4.4,11.6,-7),2.4,4.6,C[0],(-58,0,0),4);b.m(q,s,(0,0,-7.2),(8.6,3,3),R);b.m(q,s,(1.6,3,-6.4),(5.4,5.6,1.4),R)
        for i in range(3):b.m(q,s,(1+i*2.6,0,-8.4),(1.8,1.8,1.6),('osso','a89888'))
@peca('colosso')
def _(b):
    rocha(b,('pedra','4c3536'),('brilho','ffffff','ff8f1f'),[('gema','fff6d8','ffb300'),('gema','ffd0d8','e02040'),('gema','f4d8ff','a040ff'),('gema','ffe8c0','ff7a1c')],('brilho','ffd080','e8491a'))
@peca('guarda_cinzas')
def _(b):
    G=('brilho','ffffff','ff8f1f');rocha(b,('pedra','46403c'),G,[('gema','fff0c0','ff8a1c'),('pedra','2c2826'),('gema','ffe0b0','e8491a')],('brilho','ffd080','e8491a'))
    # chaminés que soltam cinza nos ombros
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo';b.c(o,(s*11-2,38.6,2),(4,7,4),('pedra','342f2d'));b.c(o,(s*11-2.5,44.6,1.5),(5,1.6,5),('pedra','5a524c'));b.c(o,(s*11-1.3,45.4,2.7),(2.6,1,2.6),G)
@peca('guarda_lua')
def _(b):
    M,A,G=AZ('4a5a8a','1c2440'),AZ('d8e0f8','7a88b8'),('gema','ffffff','7ab0ff')
    # placas nos ombros e no lombo, com crista
    for i in range(6):z=-10+i*4;b.c('corpo',(-5.6+i*.3,25.4-i*.55,z),(11.2-i*.6,1.6,3.4),M,rot=(8,0,0));b.c('corpo',(-5.8+i*.3,25.2-i*.55,z-.3),(11.6-i*.6,.6,.8),A,rot=(8,0,0));b.ponta('corpo',(0,26.4-i*.5,z+1.6),2,6-i*.6,G,(38,0,0),4)
    for s in(-1,1):
        for i in range(4):b.m('corpo',s,(6.6,19+i*1.5,-9.6+i*.7),(1.4,2.2,6.4-i*.8),M,rot=(0,0,16));b.m('corpo',s,(6.9,18.8+i*1.5,-9.8+i*.7),(1.4,.6,6.8-i*.8),A,rot=(0,0,16))
        for i in range(5):b.ponta('corpo',(s*(3+i*.9),24-i*2.4,-11),1.6,5.4,('pelo','c8d8ff','8a9ad8'),(64,0,-s*(20+i*14)),4)
        for q in(('braco_direito','perna_direita') if s<0 else ('braco_esquerdo','perna_esquerda')):
            z=-8.4 if 'braco' in q else 7.6;b.m(q,s,(1.9,7,z-2.9),(5,4.4,1.4),M);b.m(q,s,(1.8,11,z-3),(5.2,.7,1.8),A);b.c(q,(s*4.4-1,8.4,z-3.6),(2,2,1),G,rot=(0,0,45));b.m(q,s,(1.8,1.8,z-2.6),(5.2,1.4,5.4),A)
            for i in range(3):b.ponta(q,(s*(2.9+i*1.5),.9,z-3.2),1,2.6,('osso','f4f0e0'),(-78,0,0),3)
        b.ponta('queixo',(s*4.2,31.4,-13),1.6,5,('pelo','b8ccff','6c8cf0'),(30,0,-s*18),4);None
    # focinheira com runa, coleira e a lua pendurada
    b.losango('cabeca',(0,26.4,-14.6),2.6,1.4,A,G)
    b.c('corpo',(-6,16,-12.6),(12,2,1.6),AZ('5a6480','20283c'));b.dos2('corpo',(5.4,16,-12.4),(1.6,9,1.8),AZ('5a6480','20283c'))
    for i in range(7):a=-1.9+i*.55;b.c('corpo',(math.sin(a)*3-.9,12.4-math.cos(a)*3-.9,-13.6),(1.8,1.8,1.2),G,rot=(0,0,math.degrees(a)))
    for i in range(4):b.ponta('cauda',(0,18-i*4,12.4),2,4.4,G,(60,0,(i%2*2-1)*24),4)
@peca('tita_areia')
def _(b):
    R,A,G,L=('areia','c9a860'),AZ('ffcc3e','a07e20'),('gema','e0ffff','20c8d0'),AZ('2450b8','102868')
    # colar largo de faraó em cinco voltas
    for i in range(5):
        r=10.4-i*1.3;b.c('corpo',(-r,33.4+i*1.2,-9.6+i*.35),(2*r,1.3,1.8),(A,L,A,G,A)[i],rot=(-6,0,0))
        for k in range(int(r*2/2.6)+1):b.c('corpo',(-r+.4+k*2.6,32.4+i*1.2,-9.9+i*.35),(1,1.2,.8),A if i%2 else G) if i<4 else None
    # escaravelho com asas abertas
    b.c('corpo',(-2.4,23,-10),(4.8,6,2),L);b.c('corpo',(-1.6,28.6,-10),(3.2,1.8,1.8),L);b.c('corpo',(-.25,23.2,-10.4),(.5,5.4,.6),A);b.c('corpo',(-1.5,30.6,-10.4),(3,3,1.6),G,rot=(0,0,45))
    for s in(-1,1):
        for i in range(5):b.m('corpo',s,(2.2,27.4-i*1.25,-9.4),(8.6-i*1.1,1.05,1.1),(A,L,A,G,A)[i],rot=(0,0,16-i*7),pv=(2.2,27,-9))
        for i in range(3):b.m('corpo',s,(2.2,23.6+i*1.5,-10),(1.5,.5,.6),A,rot=(0,0,-20+i*16))
        o='braco_direito' if s<0 else 'braco_esquerdo';q='perna_direita' if s<0 else 'perna_esquerda'
        for i in range(3):b.m(o,s,(8+i*.4,38.4-i*2.6,-7+i*.3),(11.6-i*.3,2.6,14-i*.6),R if i%2==0 else A,rot=(0,0,-5-i*4))
        b.c(o,(s*13-2.2,39.6,-3),(4.4,4,4.4),R);b.ponta(o,(s*13,43.4,-.8),3.4,7,A,(0,0,0),5,G)
        for i in range(3):b.m(o,s,(8,13.4+i*2.2,-6.6),(11,1.3,13.2),(A,L,A)[i])
        b.c(o,(s*13.4-1.6,22.6,-6.6),(3.2,3.2,1.6),A,rot=(0,0,45));b.c(o,(s*13.4-1,23.2,-7.2),(2,2,1.4),G,rot=(0,0,45))
        b.m(q,s,(.6,8.6,-6.4),(9,4.4,1.8),R);b.m(q,s,(.4,12.6,-6.6),(9.4,1,2.2),A);b.m(q,s,(.4,0,-6.8),(9.4,2.2,2.6),R);b.m(q,s,(.3,2.2,-6.2),(9.6,1.2,11.6),A);b.c(q,(s*5-1.3,9.6,-7),(2.6,2.6,1.2),G,rot=(0,0,45))
        # listras do pano da cabeça
        for i in range(5):b.m('cabeca',s,(6.4,33+i*2.6,-6),(2,1.4,6.6),A if i%2 else L)
        b.m('cabeca',s,(5.6,31,-9.4),(2.6,7,2),L);b.m('cabeca',s,(5.4,30.6,-9.6),(3,.9,2.4),A)
    b.ponta('cabeca',(0,47,-8.6),2.6,6,A,(-22,0,0),5,G);b.c('cabeca',(-7.8,45,-9.6),(15.6,1.5,2),A);b.c('cabeca',(-1.1,28.4,-12),(2.2,6,2.2),A)
    # saia de placas e cinto
    b.c('corpo',(-10.6,14.6,-8.8),(21.2,2,17),A);b.losango('corpo',(0,15.6,-9.4),4.4,2,A,G)
    for i in range(7):b.c('corpo',(-9.6+i*2.8,8.4+abs(i-3)*.7,-8.9),(2.2,6.4-abs(i-3)*.7,1.2),(L,A)[i%2],rot=(-7,0,0))
    for i in range(6):b.c('corpo',(-2.4+(i%2)*.6,17+i*3.4,6.6),(4.2,2.4,2.4),R,rot=(0,0,(i%2*2-1)*8))
@peca('hidra')
def _(b):
    E,B,A,O=('escama','2c6b44','7ad83c'),('escama','b8b060','8a8040'),('chifre','d8c890'),('osso','f0e8d0');V=('gema','f0ffc0','80f020')
    # placas do lombo e serra
    for i in range(7):z=-9+i*3.7;b.dos2('corpo',(.6,27-abs(i-2)*.8,z),(8.4-i*.5,1.4,4.2),E,rot=(8,0,-16));b.ponta('corpo',(0,28.4-abs(i-2)*.8,z+1.6),2.8,7.4-abs(i-2)*.7,('chifre','c0392b'),(34,0,0),5)
    for i in range(5):b.c('corpo',(-7.4+i*.3,7.4+i*3.4,-11.2),(14.8-i*.6,2.6,1.6),B,rot=(-8,0,0))
    for s in(-1,1):
        for i in range(5):b.m('corpo',s,(9.4,12+(i%2)*4,-7+i*4.4),(1.6,5,4),E,rot=(0,0,8));b.mp('corpo',s,(10.6,21,-6+i*4.4),1.8,4.2,A,(20,0,-64),4)
        for q,z in((('braco_direito' if s<0 else 'braco_esquerdo'),-7.6),(('perna_direita' if s<0 else 'perna_esquerda'),7.4)):
            for i in range(3):b.m(q,s,(13.6,6+i*3,z-3+i*.6),(1.6,3.6,6.4-i),E,rot=(0,0,10))
            for i in range(3):b.ponta(q,(s*(9.2+i*2.1),1.6,z-6),1.4,3.4,O,(-82,0,0),4)
            b.mp(q,s,(13.6,13,z+1),2,4,A,(28,0,-50),4)
        # corrente partida nas patas da frente
        q='braco_direito' if s<0 else 'braco_esquerdo';b.m(q,s,(7.2,4,-14),(8.2,2,12.4),AZ('6a6a60','2c2c28'));b.corrente(q,(s*14.8,5,-8),(s*18.4,.6,-7),AZ('8a8a7c','34342e'),2.2,0,.6)
    for i in range(4):
        z=17+i*9;h=(20,18.6,17,16)[i]
        for k in range(2):b.ponta(f'cauda{i}',(0,h-.6,z+k*4),2.2-i*.35,5-i*.8,('chifre','c0392b'),(42,0,0),4)
        for s in(-1,1):b.mp(f'cauda{i}',s,(4.6-i*1.2,12.6+i,z+1),1.5-i*.2,3.4-i*.5,A,(30,0,-74),3)
    for k in range(4):b.ponta('cauda3',(0,14,48),1.8,5.4,O,(90,0,k*90+45),4)
    for j,x in enumerate((0,-7,7)):
        c=('cabeca','cabeca1','cabeca2')[j];y=0 if j==0 else -6
        for i,p in enumerate('abc'):
            o=f'pesc{j}{p}';y0=(18,28.5,39)[i] if j==0 else (18,26.5,35)[i]
            for k in range(3):b.ponta(o,(x,y0+2+k*3,-3),1.7,4,('chifre','c0392b'),(62,0,0),4);b.c(o,(x-2.6,y0+1.2+k*3,-12.9 if i==0 else -12.5+i*.5),(5.2,2.2,1.2),B,rot=(-10,0,0))
            for s in(-1,1):b.c(o,(x+s*3.4-.6,y0+3,-10),(1.2,5,4.6),E,rot=(0,0,0))
        Y=48+y
        for s in(-1,1):
            b.ponta(c,(x+s*3.6,Y+10.6,-5),2,7,A,(52,0,-s*18),5);b.ponta(c,(x+s*5,Y+8,-4.4),1.5,5,A,(68,0,-s*44),4)
            b.c(c,(x+s*3.8-1.4,Y+7.6,-14.6),(2.8,1.3,5),E,rot=(-12,0,s*8))
            for k in range(4):b.ponta(c,(x+s*4.3,Y+2.6,-17.6+k*2.3),.9,2.4 if k else 3.6,O,(180,0,0),3)
            for k in range(3):b.c(c,(x+s*5.9-.6,Y+3.6+k*1.8,-9.6+k*1.8),(1.2,1.6,3.6),E)
        for k in range(4):b.ponta(c,(x,Y+10.4-k*.4,-14.6+k*3),1.3,2.6+k*.7,('chifre','c0392b'),(48,0,0),3)
        b.c(c,(x-1.1,Y+9.8,-13),(2.2,1.2,2.2),V,rot=(0,45,0))
        q=f'queixo{j}'
        for s in(-1,1):
            for k in range(3):b.ponta(q,(x+s*3.6,Y+1.4,-17.4+k*2.6),.8,1.9,O,(0,0,0),3)
        b.ponta(q,(x,Y-.2,-16),1.4,3.6,A,(-160,0,0),4)
@peca('devorador')
def _(b):
    E,G,T,O,A=('estrela','2a1458','b192ff'),('gema','ffffff','b060ff'),('gema','ffffff','ff50c8'),('osso','f4f0ff'),AZ('8a78c8','2c2050')
    # casco de placas estelares com cristais
    for i in range(6):
        z=-6+i*4.2;b.c('corpo',(-9.4+i*.5,40.2-i*.5,z),(18.8-i,2,3.8),E,rot=(8,0,0));b.c('corpo',(-9.7+i*.5,40-i*.5,z-.4),(19.4-i,.8,.9),A,rot=(8,0,0))
        b.cristais('corpo',((i%2*2-1)*3.4,41.6-i*.5,z+1.6),G if i%2 else T,3,2,7.4-i*.5,28)
    for s in(-1,1):
        for i in range(4):b.m('corpo',s,(10.4,22+(i%2)*6,-4+i*5),(1.8,7.4,4.6),E,rot=(0,0,8));b.mp('corpo',s,(12,30,-3+i*5),2.2,6,G if i%2 else T,(14,0,-66),4)
        # órbitas dos olhos e olhinhos espalhados
        b.c('tampa',(s*6-3,36.2,-20.4),(6,1.2,2),A,rot=(0,0,-s*8));b.c('tampa',(s*6-3,30.4,-20.2),(6,1,1.8),A);b.m('tampa',s,(8.4,30.8,-20.2),(1.2,6,1.8),A);b.m('tampa',s,(2.6,30.8,-20.2),(1.2,6,1.8),A)
        for x,y,t in((10.6,28.4,1.6),(1.8,28.2,1.3),(9.8,37.8,1.4)):b.c('tampa',(s*x-t/2,y,-20),(t,t,1.2),T);b.c('tampa',(s*x-t*.2,y+t*.25,-20.4),(t*.4,t*.5,.6),('liso','100820'))
        for i in range(3):b.ponta('tampa',(s*(4+i*3.4),38.4,-15+i*4),2.2,7-i,('chifre','b8a8e8','ffffff'),(-26+i*20,0,-s*(16+i*12)),5,G)
        o='braco_direito' if s<0 else 'braco_esquerdo';b.m(o,s,(11.8,24.6,-5.4),(7.6,4,10.4),E);b.m(o,s,(11.6,24.2,-5.6),(8,.9,10.8),A);b.cristais(o,(s*16,28.4,0),G,3,1.8,6,34);b.m(o,s,(12,11.6,-5),(7.2,1.2,9.6),A)
        for i in range(3):b.mp(o,s,(13.4+i*2,8.4,-4),1.4,4.4,O,(-158,0,0),4)
    b.losango('tampa',(0,35.6,-20.4),4.4,1.8,A,T)
    # presas maiores nos cantos e a segunda fileira
    for i in range(9):x=-10+i*2.5;b.ponta('tampa',(x,25.2,-17.6),1.7,4.6 if i in(0,2,6,8) else 2.6,O,(180,0,0),4);b.ponta('queixo',(x*.92,23,-15.6),1.6,4.2 if i in(1,4,7) else 2.4,O,(-6,0,0),4)
    for i in range(7):b.ponta('tampa',(-7.5+i*2.5,25.4,-13.4),1.2,2,O,(170,0,0),3)
    b.c('queixo',(-11.6,16.4,-18),(23.2,2,2),A)
    for i in range(6):o=f'tira{i}';x,z=((7,7.4),(.2,11),(-6.8,7.6),(-7,.6),(-.2,-3),(6.8,.4))[i];b.c(o,(x-2.1,12,z-2.1),(4.2,1.2,4.2),A);b.c(o,(x-1.9,6,z-1.9),(3.8,1,3.8),A);b.ponta(o,(x,(1,-3,-7,1,-3,-7)[i]+.6,z),2.4,5,G,(180,0,0),4)
    for i in range(12):a=i*math.pi/6;b.c('halo',(math.sin(a)*20-1.2,27+math.cos(a)*20-1.2,8),(2.4,2.4,2.4),(G,A,T)[i%3],rot=(0,0,45-math.degrees(a)))

@peca('forjador')
def _(b):
    M,A,G,F,T=AZ('4a5266','1c202c'),AZ('e0a050','7a4a18'),('brilho','fff8d8','ff9a1c'),AZ('20242e','0c0e14'),('brilho','e0fffa','48f0d8')
    # fornalha do peito: portas abertas, dentes da grade e rebites
    for x in range(4):b.c('corpo',(-2.9+x*1.65,28,-7.9),(.75,7.2,.8),F)
    b.c('corpo',(-5.2,35.6,-8),(10.4,1.5,2.4),A);b.c('corpo',(-5.2,26.6,-8),(10.4,1.5,2.4),A)
    for s in(-1,1):b.c('corpo',(s*7-2.1,27.6,-7.4),(4.2,7.8,.8),M,rot=(0,s*24,0));b.rebites('corpo',[(s*(6+k*1.6),28.6+j*2.9,-7.9) for k in range(2) for j in range(3)],A,.7)
    b.rebites('corpo',[(x*2.1-9.45,39.2,-6.9) for x in range(10)],A,.9);b.rebites('corpo',[(s*(4.4+i*1.7),18,-6) for i in range(3) for s in(-1,1)],A,.9)
    b.losango('corpo',(0,18.1,-7.2),3.2,1.3,A,T)
    for i in range(4):b.dos2('corpo',(.4,24.6-i*1.7,-5.6+i*.15),(6.4-i*.3,1.4,1.4),M,rot=(-10,5,0));b.dos2('corpo',(.4,24.4-i*1.7,-5.8+i*.15),(6.6-i*.3,.4,1.4),A,rot=(-10,5,0))
    # ferramentas no cinto
    b.c('corpo',(-9.6,8.5,-5.2),(1.2,8.5,1.2),('madeira','6a4a30'));b.c('corpo',(-11,7,-6),(4,2.6,2.8),M);b.c('corpo',(8.4,7.5,-5),(.8,9.5,1),M,rot=(0,0,6));b.c('corpo',(9.8,7.5,-5),(.8,9.5,1),M,rot=(0,0,-6))
    for s in(-1,1):b.corrente('corpo',(s*8,37.5,-7.2),(s*3.4,19.6,-7.6),F,1.9,1.6)
    # máscara de solda e coroa de forja
    b.c('cabeca',(-4.7,44.6,-9.2),(9.4,1,1.4),A);b.c('cabeca',(-4.7,40.9,-9.2),(9.4,.9,1.4),A)
    for i in range(5):b.c('cabeca',(-3.4+i*1.5,39.3,-8.9),(.7,1.7,.8),F)
    for s in(-1,1):
        b.ponta('cabeca',(s*11.4,53,-3.2),2.8,8,('chifre','e8dab8','8a6a40'),(-12,0,s*14),6,G);b.c('cabeca',(s*5.6-.8,43,-6),(1.6,4.6,4.6),A);b.losango('cabeca',(s*3.6,49,-9),1.9,1,A,T)
        for i in range(3):b.c('cabeca',(s*(8.5+i*.1)-1.9,45.2+i*2.6+(i>0)*1.6,-5.4),(3.8,.8,5),A,rot=(0,0,s*-8))
    for i in range(5):b.ponta('cabeca',(-4.6+i*2.3,49.8,-8),1.5,3.4+(i==2)*2.6+(i%2)*1,A,(8,0,(2-i)*5),4,T if i==2 else None)
    # barba derretida pingando
    for x,y,l in((-3.4,32.6,1.2),(-1.2,29.4,1.3),(1.3,29.2,1.3),(3.4,32.4,1.2)):b.ponta('cabeca',(x,y+.6,-7.8),l,3.2,G,(180,0,0),4)
    b.c('cabeca',(-2.7,36.6,-9.3),(5.4,1.1,3),A);b.c('cabeca',(-2.5,32.8,-9.2),(5,.9,2.8),A)
    # bigorna do ombro e chaminés
    b.c('braco_direito',(-20.8,42.6,-4.4),(12.6,.8,8.8),A);b.ponta('braco_direito',(-26,45.2,0),3.6,5.4,M,(0,0,90),5)
    for i in range(4):b.rebites('braco_direito',[(-18.6+i*2.7,39.2,-5.2)],A,.9)
    for x,z,h in((12.6,-1.9,9),(17.1,.6,12),(13.1,3.4,7)):
        for k in range(2):b.c('braco_esquerdo',(x-1.9,44+k*h*.38,z-1.9),(3.8,.8,3.8),A)
        for i in range(3):b.ponta('braco_esquerdo',(x+(i-1)*.6,42.8+h,z+(i%2)*.6),1.1,2.6+i%2*1.6,G,((i-1)*8,0,(1-i)*14),4)
    for s in(-1,1):
        o='braco_direito' if s<0 else 'braco_esquerdo';q='perna_direita' if s<0 else 'perna_esquerda'
        b.m(o,s,(9.8,14.2,-5.2),(8.9,1,10.4),A);b.m(o,s,(17.9,24,-3),(1.4,8.6,6),M)
        for i in range(3):b.mp(o,s,(18.6,15.4+i*2.2,0),2,4.2-i*.6,A,(0,0,-72),4)
        for i in range(4):b.m(o,s,(10.4+i*1.95,12.6,-4.4),(1.6,2.4,2.4),M);b.c(o,(s*(11.2+i*1.95)-.4,13.4,-4.9),(.8,.8,.8),T)
        b.c(q,(s*6.5-2,11,-5.4),(4,4,1.8),A,rot=(0,0,45));b.c(q,(s*6.5-1.1,11.9,-6),(2.2,2.2,1.4),T,rot=(0,0,45));b.mp(q,s,(6.5,13,-5.8),1.8,4,A,(-58,0,0),4)
        b.m(q,s,(2.3,3.8,-7.4),(8.2,4,1.6),M);b.m(q,s,(5.9,.4,-8.8),(1.2,7.6,1.4),A);b.m(q,s,(10.7,1.6,-3.6),(1.2,6.6,7),A)
    # malho: dentes, correntes e runas nas faces
    for z in(-1,1):
        for x,y in((-20.2,35.4),(-9.4,35.4),(-20.2,46.4),(-9.4,46.4)):b.ponta('arma',(x+.4,y,z*10.5),1.8,3,A,(z*90,0,0),4)
        b.losango('arma',(-14.5,41,z*12.1),4.4,.8,A,T)
    b.ponta('arma',(-14.5,49.8,0),2.4,5,A,(0,0,0),5,T);b.corrente('arma',(-14.5,35.4,0),(-14.5,24,3.6),F,1.7,-1)
    for i in range(5):b.c('arma',(-15.7,24+i*2.1,-1.2),(2.4,1,2.4),AZ('6a2418','3a1410'))
    b.corrente('arma',(-14.5,.6,0),(-14.5,-4.6,0),A,1.5);b.c('arma',(-15.5,-6.6,-1),(2,2,2),T,rot=(0,45,0))
    # as costas: cubo da roda
    b.c('halo',(-3.4,30.6,7.4),(6.8,6.8,2.6),M);b.c('halo',(-2.4,31.6,6.8),(4.8,4.8,4),A,rot=(0,0,45));b.c('halo',(-1.5,32.5,9.6),(3,3,2),T,rot=(0,0,45))
    for i in range(8):b.c('halo',(-.7,37,8.3),(1.4,7.4,1.4),F,rot=(0,0,-22.5-i*45),pv=(0,34,9))
