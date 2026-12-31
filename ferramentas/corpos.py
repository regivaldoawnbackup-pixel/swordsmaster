# 9.2: o corpo dos monstros antigos, esculpido de novo com curvas, tufos, escamas e placas no lugar dos cubos. Roda por último, depois de pele.py.
# Os ossos, os pivôs e as animações são os mesmos de antes; a arma que cada um segura também. Medidas do Bedrock: y para cima, a frente é -z, a esquerda é +x.
import os,sys
_A=os.path.dirname(os.path.abspath(__file__));_av=sys.argv;sys.argv=['x','nada'];exec(compile(open(_A+'/samurai.py').read(),'samurai.py','exec'),dict(globals(),__name__='samurai',__file__=_A+'/samurai.py')) if 0 else None
_G=dict(__name__='samurai',__file__=_A+'/samurai.py');exec(compile(open(_A+'/samurai.py').read(),'samurai.py','exec'),_G);globals().update({k:v for k,v in _G.items() if not k.startswith('__')});sys.argv=_av
Peca.leve=True
# ---------- formas ----------
def ventre(cima,baixo,q=.17,dente=.06):
    """dois materiais numa folha que dá a volta: a barriga fica nas duas pontas da largura"""
    def f(r,h,w):
        a,b=np.asarray(cima(r,h,w)),np.asarray(baixo(r,h,w));x=np.abs((np.arange(w)+.5)/w-.5)[None]+(r.rand(h,w)-.5)*dente;return np.where((x>.5-q)[...,None],b,a)
    return f
def barriga(costas,frente,q=.17,dente=.05):
    """o contrário de ventre: nos corpos em pé a frente fica no meio da folha"""
    def f(r,h,w):
        a,b=np.asarray(costas(r,h,w)),np.asarray(frente(r,h,w));x=np.abs((np.arange(w)+.5)/w-.5)[None]+(r.rand(h,w)-.5)*dente;return np.where((x<q)[...,None],b,a)
    return f
def brilhante(X):return cristal(X[:-1] if len(X)>3 else X)
def pinta(base,C,q=.12,g=2):
    """manchas de outra cor por cima"""
    def f(r,h,w):a=np.asarray(base(r,h,w)).copy();m=ruido(r,h,w,g)>1-q;a[m]=tons(C,.35+.5*r.rand(m.sum()));return a
    return f
def listra(base,C,passo=9,larg=2):
    def f(r,h,w):
        a=np.asarray(base(r,h,w)).copy();yy,xx=np.mgrid[0:h,0:w];m=((yy+(np.abs(xx-w/2)*.35).astype(int))%passo<larg)&(np.abs(xx-w/2)<w*.36);a[m]=tons(C,.3+.5*r.rand(m.sum()));return a
    return f
def quitina(R,brilho=.9):
    """casca de inseto: escura, com um risco de luz e poros"""
    def f(r,h,w):
        yy,xx=np.mgrid[0:h,0:w];k=.42+.16*np.cos(xx/w*2*pi)+(ruido(r,h,w,2)-.5)*.16-.16*yy/max(1,h-1);k[r.rand(h,w)<.05]-=.25;c=int(w*.42);k[:,max(0,c-1):c+1]+=.32*brilho;k[0]=.05;k[-1]=.05;return tons(R,np.clip(k,0,1))
    return f
def casca_(R):
    """casca de árvore: sulcos compridos e nós"""
    def f(r,h,w):
        k=np.repeat(.5+(r.rand(1,w)-.5)*.5,h,0)+(ruido(r,h,w,3)-.5)*.25
        for x in range(0,w,4):
            s=x
            for y in range(h):k[y,s%w]=.05;s+=r.randint(-1,2) if r.rand()<.3 else 0
        if h>9 and w>9:
            for _ in range(h*w//400+1):
                y,x=r.randint(3,h-3),r.randint(3,w-3);k[y-2:y+3,x-2:x+3]=.15;k[y-1:y+2,x-1:x+2]=.6;k[y,x]=.05
        return tons(R,np.clip(k,0,1))
    return f
def rocha(R,M=None,q=.0):
    """rocha lascada; M é o musgo ou a neve que nasce em cima"""
    def f(r,h,w):
        n=max(2,h*w//60);P=np.c_[r.rand(n)*h,r.rand(n)*w];yy,xx=np.mgrid[0:h,0:w];D=np.hypot(yy[...,None]-P[:,0],xx[...,None]-P[:,1]);i=D.argmin(-1);S=np.sort(D,-1);k=.36+.42*r.rand(n)[i]+(r.rand(h,w)-.5)*.10-.12*yy/max(1,h);k[S[...,1]-S[...,0]<.7]-=.26;g=tons(R,np.clip(k,0,1))
        if M is not None:
            m=yy<h*q*(.6+.8*ruido(r,h,w,2));g[m]=tons(M,.3+.6*r.rand(m.sum()))
        return g
    return f
def folhas_(C,furo=.22,F=None):
    """copa: folhinhas com furos; F são flores ou frutos"""
    def f(r,h,w):
        k=.25+.6*r.rand(h,w);k=(k+np.roll(k,1,1))/2;k+=(ruido(r,h,w,3)-.5)*.4;g=np.concatenate([tons(C,np.clip(k,0,1)),np.full((h,w,1),255.)],2)
        if F is not None:m=r.rand(h,w)<.035;g[m,:3]=F[-2]
        if furo:g[ruido(r,h,w,2)<furo*.8]=0
        return g
    return f
def gel(R,M=None):
    def f(r,h,w):
        yy,xx=np.mgrid[0:h,0:w];k=.72-.45*yy/max(1,h-1)+.10*np.sin(xx*.8)+(ruido(r,h,w,3)-.5)*.12;k[yy==h//6]+=.2;g=tons(R,np.clip(k,0,1))
        if M is not None:m=ruido(r,h,w,3)>.84;g[m]=tons(M,.7+.3*r.rand(m.sum()))
        return g
    return f
def lombo(p,L,mat,k=12,tampa=True,luz=False,cx=0):
    """corpo deitado: seções (z, y, meia largura, meia altura[, quadrado]) da frente para trás; a linha de baixo do contorno fica nas pontas da pintura"""
    G=[]
    for a in L:
        z,y,rx,ry=a[:4];n=a[4] if len(a)>4 else 2.4;R=[]
        for t in np.linspace(-pi,pi,k+1):S,C=sin(t),cos(t);r=(abs(S)**n+abs(C)**n)**(-1/n);R.append(V(cx+S*r*rx,y+C*r*ry,z))
        G.append(R)
    for A,B in zip(range(len(G)-1),range(1,len(G))):pass
    c=V(cx,np.mean([a[1] for a in L]),np.mean([a[0] for a in L]));t0=len(p.Q);p.folha(G,mat,c,luz);_eixo(p,t0,[V(cx,a[1],a[0]) for a in L])
    if tampa:
        for g,a,o in((G[0],L[0],1),(G[-1],L[-1],-1)):p.folha([[q for q in g],[V(cx,a[1],a[0])]*(k+1)],mat,V(cx,a[1],a[0]+o*5),luz)
    return G
def _eixo(p,t0,L):
    """as normais saem da linha do meio"""
    for i in range(t0,len(p.Q)):
        o,P,t,U,nn,l=p.Q[i];c=P.mean(0);m=1e9
        for a,b in zip(L,L[1:]):
            q=a+(b-a)*np.clip(((c-a)@(b-a))/((b-a)@(b-a)+1e-9),0,1);d=np.linalg.norm(c-q)
            if d<m:m,e=d,q
        if nn@(c-e)<0:p.Q[i]=(o,P,t,U,-nn,l)
def torso(p,L,mat,k=12,tampa=True,luz=False,cx=0,cz=0):
    """corpo em pé: seções (y, meia largura, meia fundura[, quadrado, z do meio]) de cima para baixo"""
    G=[anel(a[0],a[1],a[2],a[3] if len(a)>3 else 2.6,k=k,cx=cx,cz=cz+(a[4] if len(a)>4 else 0)) for a in L];E=[V(cx,a[0],cz+(a[4] if len(a)>4 else 0)) for a in L];t0=len(p.Q);p.folha(G,mat,E[0],luz);_eixo(p,t0,E)
    if tampa:p.folha([G[0],[E[0]]*(k+1)],mat,E[0]-V(0,5,0),luz);p.folha([G[-1],[E[-1]]*(k+1)],mat,E[-1]+V(0,5,0),luz)
    return G
def bola(p,c,r,mat,k=10,m=6,luz=False,R=None,amassa=0.,n=2.):
    """bola, ovo ou pedregulho; amassa entorta os vértices"""
    c=V(*c);rx,ry,rz=r if hasattr(r,'__len__') else(r,r,r);R=np.eye(3) if R is None else R;G=[]
    for i,t in enumerate(np.linspace(.0,pi,m+1)):
        L=[]
        for j in range(k):
            q=se(-180+360*j/k,1,1,n);s=sin(t)**(1 if n<=2.2 else .55);w=1+(p.r.rand()-.5)*amassa*(0<i<m);L.append(c+R@V(q[0]*s*rx*w,(cos(t) if n<=2.2 else np.sign(cos(t))*abs(cos(t))**.6)*ry*(1+(p.r.rand()-.5)*amassa*.7*(0<i<m)),q[2]*s*rz*w))
        G.append(L+[L[0]])
    t0=len(p.Q);p.folha(G,mat,c,luz);return G
def pedra(p,c,r,mat,R=None,am=.34,k=7,m=4,luz=False):return bola(p,c,r,mat,k,m,luz,R,am,3.4)
def ferrao_(p,o,d,h,r,mat,n=5,luz=False,cai=0.):o=V(*o);d=nz(V(*d));p.tubo([o,o+d*h*.55+V(0,cai*.4,0),o+d*h+V(0,cai,0)],[r,r*.62,.04],mat,n,luz=luz,ponta=False)
def dentes(p,L,h,r,mat=None,baixo=True):
    for x,y,z in L:p.tubo([(x,y,z),(x,y+(-h if baixo else h),z-.1)],[r,.04],mat or lisa(MARF,.85),4,ponta=False)
def olho(p,c,t,cor,R=None,pup=None,espelha=True,fundo=None):
    de=len(p.Q);c=V(*c);fundo is not None and p.caixa(c+V(0,0,.10),(t[0]*1.45,t[1]*1.6,t[2] if len(t)>2 else .5),lisa(fundo,.1),R);p.caixa(c,(t[0],t[1],t[2] if len(t)>2 else .5),lisa(cor,.45),R,luz=True)
    if pup is not None:p.caixa(c+V(-.12,0,-.08),(t[0]*.34,t[1]*.9,t[2] if len(t)>2 else .5),lisa(NEG,.05),R)
    if espelha:vira(p,de)
LADO_={'braco_esquerdo':'braco_direito','perna_esquerda':'perna_direita','asa_e':'asa_d','ponta_e':'ponta_d','garra_e':'garra_d','braco_e':'braco_d','pata4':'pata0','pata5':'pata1','pata6':'pata2','pata7':'pata3'}
def vira(p,de):
    X=V(-1,1,1)
    for o,P,t,U,n,l in p.Q[de:len(p.Q)]:p.Q.append((LADO_.get(o,o),P*X,t,U,n*X,l))
def garras_(p,c,mat,r=.34,h=1.5,n=3,larg=2.6,dy=-.45):
    for i in range(n):x=c[0]+(i-(n-1)/2)*larg/max(1,n-1);p.tubo([(x,c[1],c[2]),(x,c[1]+dy*.2,c[2]-h*.6),(x,c[1]+dy*1.6,c[2]-h)],[r,r*.8,.05],mat,4,ponta=False)
def pata_(p,c,t,mat,garra=None,h=1.4):
    """pata de fera: a almofada arredondada e as garras"""
    x,y,z=c;lombo(p,[(z-t[2]*.62,y-t[1]*.18,t[0]*.62,t[1]*.62),(z-t[2]*.40,y,t[0],t[1]),(z+t[2]*.3,y+.1,t[0]*.95,t[1]),(z+t[2]*.62,y,t[0]*.6,t[1]*.7)],mat,8,cx=x)
    if garra is not None:garras_(p,(x,y-t[1]*.35,z-t[2]*.55),garra,.36,h,3,t[0]*1.35,-.4)
def pelagem(p,L,r,mat,comp=2.2,cai=.5):
    for c,d in L:c=V(*c);d=nz(V(*d));p.tubo([c-d*.4,c+d*comp*.55,c+d*comp-V(0,comp*cai,0)],[r,r*.72,.05],mat,5,ponta=False)
def pluma(p,o,d,comp,larg,mat,beira=None,lado=(0,1,0),cai=0.,esp=.16,luz=False):
    """uma pena: chapa fina em ponta; lado é para onde a face olha"""
    o=V(*o);d=nz(V(*d));u=nz(np.cross(d,V(*lado)));G=[]
    for t,w in((0,.45),(.35,1.),(.75,.9),(1.,.12)):c=o+d*comp*t-V(0,cai*t*t,0);G.append([c-u*larg*w/2,c+u*larg*w/2])
    c=np.mean([g for l in G for g in l],0);p.folha(G,mat,c-V(*lado),luz);p.folha(G,mat,c+V(*lado),luz) if esp==0 else None
# ---------- lobos ----------
def lobo(p,E,pet=0):
    F,Ve,X=E['pelo'],E['ventre'],E['fogo'];m=ventre(pinta(pelo(F),X,E.get('mancha',.03)),pelo(Ve));g=corno(NEG+20 if E.get('negra') else MARF,3);xl=E.get('acende',True)
    p.em('corpo');lombo(p,[(-12.2,21.6,4.0,4.6),(-8.5,20.2,5.9,6.9),(-4,20.0,6.1,6.9),(1,20.6,5.0,5.7),(6,20.7,5.2,5.6),(10.6,20.4,4.8,5.0),(12.9,20.2,2.7,3.0)],m,14)
    pelagem(p,[((x,y,z),(x*.35,.25,.8)) for z,y,q in((-10.5,25.0,4),(-8,26.0,4.6),(-5,25.8,4.6)) for x in(-q,-q*.45,0,q*.45,q)],1.35,pelo(F),3.2,.25)
    pelagem(p,[((x,14.6+abs(x)*.4,z),(x*.2,-1,-.35)) for z in(-11,-8.4,-5.6) for x in(-3,0,3)],1.25,pelo(Ve),2.4,0)
    for i in range(7):z=-3+2.35*i;ferrao_(p,(0,26.0-.05*(i-1)**2*.5,z),(0,1,.75),2.9-.22*i,.75,brilhante(X),5,xl)
    p.em('cabeca');lombo(p,[(-9.2,22.0,4.6,5.0),(-11.6,22.8,5.0,4.9),(-15.2,23.3,4.7,4.2,2.8),(-17.6,22.9,3.9,3.5,2.8),(-18.9,21.7,2.5,2.2),(-22.2,21.0,2.0,1.7,2.8),(-24.6,20.8,1.6,1.35,2.8)],ventre(pinta(pelo(F),X,.02),pelo(Ve),.2),12)
    p.caixa((0,21.9,-24.9),(1.9,1.2,1.0),lisa(NEG,.2));de=len(p.Q);p.placa([[V(1.5,26.2,-15.4),V(4.3,25.6,-13.2)],[V(2.0,29.2,-14.9),V(4.6,28.5,-12.9)],[V(3.5,32.6,-13.9),V(3.8,32.5,-13.6)]],pelo(F),.9,avesso=pelo(E['orelha']),beira=pelo(F),fora=(3,28,-20))
    p.placa([[V(1.0,25.0,-18.0),V(3.6,25.4,-16.7)],[V(1.1,24.3,-18.7),V(4.1,24.4,-17.2)]],pelo(F),.7,beira=pelo(F),fora=(2,20,-14))
    pelagem(p,[((4.5,22.6-1.5*i,-13.4+.6*i),(1,-.25-.2*i,.75)) for i in range(4)],1.1,pelo(F if E.get('negra') else Ve),2.6,.15);dentes(p,[(1.75,20.1,-21-i*1.15) for i in range(3)]+[(1.35,20.0,-24.2)],1.1,.28);dentes(p,[(1.5,20.1,-23.4)],1.9,.42);vira(p,de);olho(p,(2.45,23.6,-18.45),(1.5,.75,.6),E['olho'],giroZ(16)@giroY(-24),fundo=NEG)
    p.em('queixo');lombo(p,[(-13.5,18.6,2.6,1.3),(-18.6,18.4,2.2,1.05),(-22,18.2,1.6,.85),(-24.2,18.3,1.0,.6)],pelo(Ve),8);p.placa([[V(-1.0,19.3,-15),V(1.0,19.3,-15)],[V(-1.0,19.4,-20),V(1.0,19.4,-20)],[V(-.6,19.2,-23),V(.6,19.2,-23)]],lisa(CARNE*V(1.3,.7,.7),.7),.3,fora=(0,10,-19));de=len(p.Q);dentes(p,[(1.45,18.9,-20.2-i*1.1) for i in range(3)],.9,.24,baixo=False);dentes(p,[(.9,18.8,-23.6)],1.5,.34,baixo=False);vira(p,de)
    p.em('cauda');p.tubo([(0,21.5,10.2),(0,17.5,11.6),(0,12.5,12.4),(0,7.5,12.5),(0,2.0,12.0)],[1.5,2.0,2.7,2.3,.1],pinta(pelo(F),X,.04),8);pelagem(p,[((1.6*sin(a),7+i*2.6,12.4+1.6*cos(a)),(sin(a),-.9,cos(a))) for i in range(3) for a in(0+i,2.1+i,4.2+i)],1.0,pelo(F),2.4,.1);p.tubo([(0,5.0,12.3),(0,2.8,12.2),(0,.2,11.9)],[1.7,1.2,.05],brilhante(X),6,luz=xl)
    p.em('braco_esquerdo');de=len(p.Q);x=4.5;p.tubo([(x-.5,19.5,-7.6),(x,15.6,-7.9),(x+.1,10.8,-6.2),(x,6.6,-7.2),(x,2.0,-7.8)],[2.6,2.9,1.95,1.4,1.45],ventre(pelo(F),pelo(Ve),.1),8);pelagem(p,[((x,11.0,-4.6),(0,-.5,1)),((x+1.2,13.4,-5.6),(.8,-.7,.8))],.9,pelo(F),2.2);pata_(p,(x,1.25,-8.6),(1.85,1.25,2.9),pelo(F),g)
    p.em('perna_esquerda');p.tubo([(x-.6,19.5,8.0),(x-.1,15.4,7.2),(x+.2,10.6,5.8),(x+.1,6.6,9.2),(x,2.0,8.4)],[2.8,3.4,2.2,1.35,1.4],ventre(pinta(pelo(F),X,.03),pelo(Ve),.1),8);pelagem(p,[((x+.1,7.8,10.0),(0,-.4,1)),((x+1.8,13.6,8.6),(.9,-.8,.6))],.85,pelo(F),2.0);pata_(p,(x,1.25,7.6),(1.8,1.25,2.8),pelo(F),g);vira(p,de)
    if pet:coleira(p,(0,20.4,-12.6),5.0,(0,15.0,-13.4),giroX(74))
def coleira(p,c,r,g,R,L=None):
    p.em('coleira');L=[V(*c)+R@V(r*sin(a),0,-r*cos(a)) for a in np.linspace(0,2*pi,13)];p.tubo(L,[.75]*13,couro_(COURO),6,ponta=False);p.caixa(g,(1.9,1.9,1.0),ouro(DOU,1),giroZ(45));p.caixa(V(*g)+V(0,0,-.35),(1.2,1.2,1.0),gema(rampa('0a5c50 20c0a0 90ffe0 ffffff')),giroZ(45),luz=True)
LOBO=dict(pelo=rampa('3c5870 6488a4 94b8d0 c4dcec eef8ff'),ventre=rampa('8cacc4 bcd4e4 e4f2fa ffffff'),fogo=rampa('2c88c0 60c8f0 b0ecff ffffff'),orelha=rampa('4c7494 7ca4c0'),olho=rampa('58c8ff ffffff'))
CAO=dict(pelo=rampa('120606 24100c 3c1c14 58301e 7c4a2c'),ventre=rampa('30140c 5c2410 8c3c14 b85c1c'),fogo=rampa('c03000 ff7810 ffc040 fff4b0'),orelha=rampa('a03008 e87020'),olho=rampa('ffb020 fff4a0'),negra=1,mancha=.07)
# ---------- aves ----------
def ave(p,E,pet=0):
    F,A,X=E['pena'],E['asa'],E['ponta'];m=ventre(escamas(F,4),pena_(E['peito']),.2);lz=E.get('fogo',False);bi=osso_(E['bico']);p.em('corpo');lombo(p,[(-7.4,19.4,2.6,2.8),(-5,18.2,4.0,4.2),(-1,17.2,4.4,4.8),(3,17.2,3.7,4.0),(6.4,17.4,2.2,2.4),(7.8,17.6,1.0,1.1)],m,12)
    for i,(x,z) in enumerate(((-2.4,-5.6),(0,-6.2),(2.4,-5.6),(-1.4,-4),(1.4,-4))):pluma(p,(x,15.2-.6*(i>2),z),(x*.1,-1,-.25),2.6,1.8,pena_(E['peito']),lado=(0,.1,-1))
    p.em('cabeca');bola(p,(0,24.2,-9.2),(3.5,3.6,3.9),escamas(F,4),10,6);p.tubo([(0,20.2,-5.6),(0,22.6,-7.6)],[3.4,3.2],escamas(F,4),8);p.tubo([(0,24.6,-12.4),(0,24.3,-14.6),(0,22.9,-16.6)],[1.45,1.05,.06],bi,6);p.tubo([(0,23.0,-12.2),(0,22.7,-13.8),(0,22.5,-14.8)],[1.0,.7,.06],bi,5)
    for i in range(5):pluma(p,(0,27.2-.25*i,-9.6+1.0*i),(0,1,.35+.38*i),4.4+(1.6 if lz else 0)-.5*i,1.5,pena_(X if i%2==0 else F),lado=(1,0,0),luz=lz and i%2==0)
    olho(p,(3.0,25.0,-11.0),(.5,1.2,1.2),E['olho'],giroY(18),fundo=NEG);de=len(p.Q);pluma(p,(1.4,26.4,-12.2),(1,.35,.7),2.6,1.0,pena_(F),lado=(.4,1,-.4));vira(p,de)
    de=len(p.Q);p.em('asa_e');p.tubo([(3.4,20.2,-2.0),(9,20.7,-2.6),(15.2,20.1,-2.2)],[1.35,1.05,.8],escamas(F,4),6)
    for i in range(6):x=4.2+i*2.0;pluma(p,(x,19.9,-1.2),(.06*i,0,1),8.4+.7*i,2.7,pena_(A),cai=.6)
    for i in range(6):x=4.0+i*2.0;pluma(p,(x,20.45,-1.8),(.05*i,0,1),4.6+.2*i,2.5,pena_(F),cai=.3)
    p.em('ponta_e');p.tubo([(14.8,20.1,-2.2),(19.6,20.2,-2.4),(24.0,19.9,-1.0)],[.85,.6,.12],escamas(F,4),5)
    for i in range(7):a=radians(6+i*12.5);x=15.4+i*1.35;pluma(p,(x,19.9,-1.7+.10*i),(sin(a),0,cos(a)),11.6-.35*i,2.3,pena_(X if i>3 else A),cai=.8,luz=lz and i>3)
    for i in range(5):a=radians(8+i*12);pluma(p,(15.4+i*1.6,20.4,-2.0),(sin(a),0,cos(a)),5.0,2.0,pena_(F),cai=.2)
    p.em('perna_esquerda');p.tubo([(2.4,14.2,2.0),(2.5,11.4,1.4)],[1.7,1.0],pena_(F),6);p.tubo([(2.5,11.6,1.4),(2.4,8.4,2.2),(2.4,5.8,1.6)],[.55,.42,.5],bi,5)
    for d in((-.6,-1),(0,-1.1),(.6,-1),(0,.8)):p.tubo([(2.4,5.8,1.5),(2.4+d[0]*1.6,5.5,1.5+d[1]*1.8),(2.4+d[0]*2.2,5.0,1.5+d[1]*2.7)],[.4,.32,.04],corno(NEG+20,3),4,ponta=False)
    vira(p,de);p.em('rabo')
    for i in range(7):a=(i-3)*.17;pluma(p,(.6*(i-3),16.8+.12*abs(i-3),5.6),(sin(a),-.10,cos(a)),11.5+(3.5 if lz else 0)-abs(i-3)*1.0,2.4,pena_(X if i%2 else A),luz=lz and i%2==1)
    if pet:coleira(p,(0,20.6,-6.4),3.5,(0,17.4,-8.4),giroX(48))
CORVO=dict(pena=rampa('0a0a16 16162a 26264a 3c3c70 6464a4'),peito=rampa('12122a 282850 4c4c88'),asa=rampa('0c0c1c 1c1c38 343464 54548c'),ponta=rampa('2c1c60 5838a8 9068e0 c8b0ff'),bico=rampa('2a2430 4c4450 7c7480 b0a8b0'),olho=rampa('ff4060 ffc0c8'))
FENIX=dict(pena=rampa('6c1004 b82c08 ec6410 ffa428 ffe070'),peito=rampa('c04008 f08c18 ffd050 fff4b0'),asa=rampa('8c1c04 d84c0c ff9020 ffd860'),ponta=rampa('d85008 ffa020 ffe468 ffffe0'),bico=rampa('6c4410 b88028 f0c860 fff4c0'),olho=rampa('ffffff ffffff'),fogo=1)
# ---------- gigantes de pedra ----------
def golem(p,E,pet=0):
    R,M=E['pedra'],E.get('musgo');q=E.get('q',.0);m=rocha(R,M,q);m2_=rocha(R);v=veios(R,E['luz'],.6);K=[brilhante(c) for c in E['cristais']];lz=True
    p.em('corpo');pedra(p,(0,31,.6),(10.6,7.8,6.4),m,am=.22,k=10,m=6);pedra(p,(0,21.6,.4),(7.4,5.4,5.2),v,am=.2,k=9,m=5);pedra(p,(0,16.6,.2),(6.8,3.4,4.8),m2_,am=.22,k=8)
    for x,y,z,r in((6.2,35.4,-1,4.4),(-6.6,35.0,-.6,4.6),(3.6,28.4,-4.6,3.6),(-3.8,28.8,-4.6,3.7),(0,36.8,2.6,4.6),(5.8,24.6,1.8,3.2),(-5.6,24.2,2.0,3.3)):pedra(p,(x,y,z),(r,r*.82,r*.8),m if y>30 else m2_,giroY(p.r.randint(0,180)))
    p.caixa((0,28.2,-7.2),(4.4,4.4,1.6),lisa(R,.25),giroZ(45));p.caixa((0,28.2,-7.7),(3.0,3.0,1.6),gema(E['nucleo']),giroZ(45),luz=True)
    for i,(x,z,h,a) in enumerate(((0,2.4,12,0),(-4.4,2.6,9.6,-.28),(4.6,2.4,10,.3),(-8,1.4,7.4,-.5),(8.2,1.2,7.6,.52),(-2.4,5,8,-.12),(2.8,5,7.4,.2))):drusa(p,[((x,36.2-.32*abs(x),z),(a,1,.22),h*(1 if i%2==0 else .92),1.55)],[K[i%len(K)]],lz)
    p.em('cabeca');pedra(p,(0,38.6,-7),(4.7,4.3,4.0),m,am=.14,k=9,m=6);p.placa([[V(x*4.4,41.0+.3*(1-abs(x)),-9.6-1.5*(1-x*x)) for x in(-1,-.5,0,.5,1)],[V(x*4.6,39.6,-9.9-1.7*(1-x*x)) for x in(-1,-.5,0,.5,1)]],m2_,1.1,beira=m2_,fora=(0,38,0));pedra(p,(0,35.2,-9.2),(3.6,1.7,2.4),m2_,am=.18)
    olho(p,(1.9,38.6,-10.9),(1.7,1.0,.8),E['nucleo'][1:],giroY(-14),fundo=NEG);de=len(p.Q);drusa(p,[((3.6,41.6,-6.4),(.55,1,.1),4.4,1.0)],[K[1%len(K)]],lz);vira(p,de)
    p.em('braco_esquerdo');de=len(p.Q);pedra(p,(13.4,35.4,0),(5.2,4.8,4.6),m,am=.24,k=9,m=5);pedra(p,(14.2,28.2,0),(3.4,4.6,3.2),v,am=.2);pedra(p,(14.8,20.6,-.2),(3.7,4.6,3.5),m2_,am=.22);pedra(p,(15.2,12.4,-.4),(4.8,5.0,4.3),v,am=.18,k=9,m=5)
    for z in(-3,-1,1,3):pedra(p,(15.0+.5*(z*z<2),6.0,z*.95-.4),(1.8,2.9,1.3),m2_,am=.16,k=6)
    pedra(p,(11.0,8.0,-2.0),(1.5,2.5,1.5),m2_,am=.16,k=6);drusa(p,[((16.4,38.2,-1.2),(.7,1,-.1),6.0,1.25),((17.2,36.8,1.6),(1,.7,.3),4.6,1.1),((18.4,14.6,0),(1,.55,0),4.0,1.05),((18.0,11.0,1.6),(1,.2,.3),3.0,.9)],K,lz)
    p.em('perna_esquerda');pedra(p,(4.4,12.6,-.2),(3.9,4.2,3.9),m2_,am=.18);pedra(p,(4.5,6.6,-.4),(3.6,3.6,3.7),v,am=.16);lombo(p,[(-6.4,1.5,2.8,1.4,3),(-3.4,2.1,4.0,2.1,3),(1.6,2.2,3.9,2.2,3),(4.2,1.8,3.0,1.7,3)],m2_,9,cx=4.5);drusa(p,[((4.4,8.4,-3.6),(0,.5,-1),2.8,.95)],K[::-1],lz);vira(p,de)
    if pet:p.em('coleira');p.tubo([se(a,8.2,6.6,2.6,y=20.0) for a in np.linspace(-180,180,15)],[.9]*15,couro_(COURO),6,ponta=False);p.caixa((0,19.6,-7.2),(2.4,2.4,1.2),ouro(DOU,1),giroZ(45));p.caixa((0,19.6,-7.6),(1.5,1.5,1.2),gema(rampa('0a5c50 20c0a0 90ffe0 ffffff')),giroZ(45),luz=True)
MUSGO=rampa('24440c 3c6c18 60982c 94c850')
GOLEM=dict(pedra=rampa('1c1a1c 343034 504a4c 706868 989090'),musgo=MUSGO,q=.36,luz=rampa('c05010 ffa020 ffe880'),nucleo=rampa('1858a8 48b0ff b8ecff ffffff'),cristais=[rampa('1c60a8 48b0f0 b0ecff ffffff'),rampa('3c7c10 80d030 d4ff80 ffffe0'),rampa('b04c08 ff9428 ffd880 fffbe0'),rampa('a87c08 f4cc30 fff290 ffffff')])
GCRIS=dict(pedra=rampa('2c2050 4a3c7c 7060a8 9c8cd0 ccc0f0'),musgo=rampa('8878c0 b4a8e4 e4dcff ffffff'),q=.2,luz=rampa('1c70c8 58c4ff d0f4ff'),nucleo=rampa('1858a8 48b0ff b8ecff ffffff'),cristais=[rampa('1c70c0 50bcf8 b4ecff ffffff'),rampa('5830b0 9468e8 d0b8ff ffffff')])
GPET={**GCRIS,'cristais':[rampa('1c70c0 50bcf8 b4ecff ffffff'),rampa('a88408 f0d048 fff4a8 ffffff')]}
def ent(p,E=None):
    R=rampa('1a100a 32200f 4e3418 6c4a24 8c6634 b08c50');C=rampa('1c3c0c 305c14 4a8420 74b034 a8d858');F=rampa('b81838 f05070 ffa0b0');K=casca_(R);S=rampa('c01838 ff4c68 ffb8c0');fo=lambda q=.2:folhas_(C,q,F)
    p.em('corpo');torso(p,[(31,5.2,4.2),(27.5,7.2,5.0),(22,6.3,4.6),(17,6.6,5.0),(13.4,7.4,5.6)],K,12)
    for x,z,y in((5.4,-3,20),(-5.6,-2.6,21),(3,-4.6,16),(-3,-4.6,16),(5,3.4,19),(-5,3.4,18)):p.tubo([(x*.7,y+7,z*.9),(x,y,z),(x*1.15,13.6,z*1.15)],[.5,1.0,1.4],K,5) # raízes que sobem pelo tronco
    p.placa([[V(x*3.0,y,-5.0-.4*(1-x*x)) for x in(-1,0,1)] for y in(27.2,24.8,22.4)],lisa(R,.05),.5,fora=(0,25,0));p.sprite(['.xx.xx.','xoxxoox','xoooxxx','xxxxxxx','.xxxxx.','..xxx..','...x...'],dict(x=S[1],o=S[2]),(0,24.9,-5.9),4.6,1.0,luz='xo')
    for x,y,z,r in((5.6,30.6,0,3.4),(-5.8,30.4,.4,3.6),(0,31.2,3.6,3.4),(3,30.6,-3.4,2.4),(-3.2,30.8,-3.2,2.4)):bola(p,(x,y,z),(r,r*.75,r),fo(),8,5,amassa=.3)
    p.em('cabeca');torso(p,[(41,3.4,3.4,2.6,.0),(38.4,4.6,4.4,2.6,-.4),(34,4.8,4.7,2.6,-.6),(30.4,4.0,4.0,2.6,-.4)],K,10);p.tubo([(0,37.0,-4.6),(0,35.0,-7.0),(0,33.6,-8.2)],[1.0,1.0,.3],K,6);p.placa([[V(x*2.6,y,-5.0-.4*(1-x*x)) for x in(-1,0,1)] for y in(33.4,32.6,31.8)],lisa(R,.02),.4,fora=(0,32,0))
    for x in(-1.6,-.5,.6,1.7):p.tubo([(x,33.4,-5.5),(x,32.5,-5.6)],[.3,.05],K,4)
    olho(p,(2.3,36.6,-5.0),(1.7,1.1,.6),S[1:],giroZ(14)@giroY(-14),fundo=NEG);de=len(p.Q);p.placa([[V(.8,38.0,-5.3),V(4.2,39.0,-4.4)],[V(.8,37.2,-5.5),V(4.3,38.0,-4.6)]],K,.7,beira=K,fora=(2,37,0));p.tubo([(3.2,39.6,0),(7.4,41.8,.6),(10.8,45.2,.4)],[1.3,.9,.35],K,6);p.tubo([(7.0,41.6,.6),(9.6,41.0,-2.2)],[.7,.2],K,5);bola(p,(11.0,45.0,.4),(3.4,2.6,3.2),fo(),8,5,amassa=.3);bola(p,(9.8,41.0,-2.6),(2.2,1.7,2.1),fo(),7,4,amassa=.3);vira(p,de)
    for x,y,z,r in((0,43.4,.6,5.6),(-3.8,42.0,-2,3.6),(3.9,42.2,-1.6,3.5),(0,42.0,4.2,4.2),(0,46.2,0,3.4)):bola(p,(x,y,z),(r,r*.62,r),fo(.18),9,5,amassa=.28)
    for x,z in((-3,-4),(-1,-5),(1.2,-5),(3.2,-4)):p.tubo([(x,41,z),(x*1.1,38.6,z-1.1),(x*1.05,36.4-(x*x)*.1,z-1.0)],[.45,.35,.05],lisa(C,.5),4,ponta=False)
    p.em('braco_esquerdo');de=len(p.Q);p.tubo([(6.4,29.2,0),(9.4,25.6,.2),(9.0,19,.4),(9.0,12.4,-.4)],[2.6,2.4,2.0,2.4],K,8);p.tubo([(8.0,27,-1.6),(11,20,-1.6),(8.2,13,-1.8)],[.5,.7,.5],K,5);bola(p,(8.6,29.4,0),(3.4,2.2,3.2),fo(),8,5,amassa=.3)
    for x,z,h in((7.4,-1.6,6.6),(8.8,-2.2,7.6),(10.2,-1.4,6.4),(10.4,.8,5.4),(7.2,1.0,4.6)):p.tubo([(x,12.8,z*.7),(x+.3*(x-8.8),9.6,z),(x+.15*(x-8.8),12.6-h*1.35,z*1.3-.5)],[.95,.7,.08],K,5)
    p.em('perna_esquerda');p.tubo([(3.2,15,0),(3.6,9,0),(3.4,3.4,0)],[3.0,2.6,2.9],K,9)
    for a in(-70,-25,20,75,140,215):s,c=sin(radians(a)),-cos(radians(a));p.tubo([(3.4+s*1.6,4.6,c*1.6),(3.4+s*3.4 if s>0 else 3.4+s*2.4,1.2,c*3.8),(3.4+(s*4.6 if s>0 else s*2.6),.3,c*5.6)],[1.4,.95,.1],K,5)
    vira(p,de)
# ---------- caranguejo, escorpião e aranha ----------
def perna_inseto(p,o,x0,z,K,ponta,lz,r=1.0,pelos=None):
    """perna do lado esquerdo, em três gomos; o osso já vira ela para o lado certo"""
    p.em(o);j=[(x0-.6,9.2,z),(x0+4.8,14.6,z),(x0+9.0,8.6,z),(x0+11.4,-.6,z)];p.tubo([j[0],V(*j[0])*.45+V(*j[1])*.55,j[1]],[r*.95,r*1.25,r*.8],K,6);p.tubo([j[1],V(*j[1])*.5+V(*j[2])*.5+V(.5,.3,0),j[2]],[r*.95,r*1.05,r*.6],K,6);p.tubo([j[2],V(*j[2])*.5+V(*j[3])*.5+V(.4,.4,0),j[3]],[r*.72,r*.55,.05],K,5);p.tubo([V(*j[2])*.35+V(*j[3])*.65,j[3]],[r*.55,.04],ponta,5,luz=lz)
    for q in(j[1],j[2]):bola(p,q,r*1.05,K,6,4)
    ferrao_(p,V(*j[1])+V(0,.5,0),(.25,1,0),2.0,.5,ponta,4,lz)
    if pelos is not None:
        for t in(.25,.5,.75):q=V(*j[0])*(1-t)+V(*j[1])*t;ferrao_(p,q+V(0,.7,0),(-.2,1,.4),1.5,.3,pelos,4);q=V(*j[1])*(1-t)+V(*j[2])*t;ferrao_(p,q+V(.4,.3,0),(1,.6,-.4),1.3,.28,pelos,4)
def pinca(p,x0,K,ponta,lz,s=1.):
    """garra grande: braço, mão e os dois dedos com dentes"""
    p.em('garra_e');p.tubo([(x0-1,8.2,-5.4),(x0+3.0,9.0,-8.2),(x0+3.2,8.6,-12.6)],[1.4*s,1.7*s,1.3*s],K,7);bola(p,(x0+3.0,9.0,-8.6),1.7*s,K,7,4);lombo(p,[(-12,8.5,1.5*s,1.5*s),(-14.6,8.5,3.2*s,2.7*s),(-18,8.4,3.3*s,2.8*s),(-20,8.4,2.4*s,2.2*s)],K,10,cx=x0+3.2)
    L=[(x0+4.4,8.8,-18.6),(x0+6.0,9.0,-22.4),(x0+5.0,8.9,-25.6),(x0+3.0,8.7,-28.0)];p.tubo(L,[1.6*s,1.5*s,1.0*s,.06],K,6);M=[(x0+2.0,8.2,-19.0),(x0+.6,8.1,-22.4),(x0+1.0,8.2,-25.0),(x0+2.2,8.3,-26.8)];p.tubo(M,[1.2*s,1.1*s,.8*s,.06],K,6)
    for i in range(3):p.tubo([(x0+4.6-.2*i,8.8,-21.2-1.5*i),(x0+3.6-.2*i,8.7,-21.4-1.5*i)],[.45,.05],lisa(MARF,.8),4,ponta=False);p.tubo([(x0+1.4+.1*i,8.2,-21.0-1.4*i),(x0+2.4,8.3,-21.2-1.4*i)],[.4,.05],lisa(MARF,.8),4,ponta=False)
    for q,d in(((x0+4.6,11.0*1,-15),(.4,1,-.1)),((x0+5.8,10.0,-17.4),(1,.6,-.2)),((x0+2.2,11.2,-17),(-.1,1,-.3))):ferrao_(p,q,d,2.2*s,.7*s,ponta,5,lz)
def caranguejo(p,E=None):
    R=rampa('3c0c0c 74201a a83a2a d4604a f09a78 ffd4b0');X=rampa('0c6c74 28b8b8 88f0e4 f0ffff');K=pinta(quitina(R),rampa('5c1414 8c2c20'),.10);kx=brilhante(X)
    p.em('corpo');G=[];L=[(13.6,1.2),(13.2,4.6),(12.0,7.8),(10.2,10.2),(8.6,11.0),(7.0,9.6),(6.0,5.4)];t0=len(p.Q);torso(p,[(y,r,r*.62,2.3) for y,r in L],K,16)
    for a in range(-75,76,15):q=se(a,11.0,6.9,2.3,y=9.0);ferrao_(p,q,(q[0]*.10,.12,q[2]*.16),1.7,.7,lisa(R,.85),4)
    for x,z,r in((-3.6,-1,1.5),(4,.6,1.7),(0,2.8,1.5),(-6.6,1.6,1.2),(7,-1.6,1.1)):bola(p,(x,12.6-abs(x)*.16,z),(r,r*.6,r),pinta(quitina(R),R[-2:],.3),7,3)
    drusa(p,[((0,12.6,1.2),(0,1,.25),9.0,1.5),((-3,12.4,1.8),(-.35,1,.3),7.0,1.25),((3,12.4,1.6),(.38,1,.3),7.4,1.25),((-5.4,11.8,.4),(-.7,1,.1),4.8,1.0),((5.6,11.8,.6),(.7,1,.1),5.0,1.0),((1.4,12.6,-1.6),(.15,1,-.35),4.4,.95),((-1.8,12.6,-1.4),(-.2,1,-.3),4.0,.9)],[kx,brilhante(rampa('b83c48 f0705c ffa884 ffe0c8'))])
    p.placa([[V(x*3.6,y,-6.9-.4*(1-x*x)) for x in(-1,-.5,0,.5,1)] for y in(9.4,7.8,6.4)],quitina(R),.5,fora=(0,8,0));de=len(p.Q);p.tubo([(2.0,10.4,-6.0),(2.5,12.6,-6.9),(2.7,14.0,-7.2)],[.5,.42,.5],K,5);bola(p,(2.75,14.8,-7.4),1.05,lisa(NEG,.25),7,5);p.caixa((2.75,15.1,-8.2),(.7,.7,.4),lisa(X,.95),luz=True)
    for x,h in((.6,2.2),(1.4,1.8)):p.tubo([(x,7.6,-7.2),(x+.3,6.4,-8.0),(x*.6,7.0-h,-8.2)],[.4,.35,.05],lisa(R,.8),4,ponta=False)
    vira(p,de);de=len(p.Q);pinca(p,9.0,K,lisa(X,.7),True,1.12)
    for i,o in enumerate(('pata4','pata5','pata6','pata7')):perna_inseto(p,o,9.0,(-5,-1,3,7)[i],K,kx,True,.95)
    vira(p,de)
def escorpiao(p,E=None):
    R=rampa('140a08 2a1812 46281c 683e28 946040');X=rampa('b04000 ff8818 ffc860 fff8d0');K=pinta(quitina(R),X[:2],.03);kx=brilhante(X)
    p.em('corpo')
    for i in range(6):z=-9.6+i*3.7;w=(3.6,4.9,5.3,5.1,4.4,3.4)[i];lombo(p,[(z,9.4,w*.86,3.0),(z+.7,9.8,w,3.6),(z+3.2,9.7,w*.96,3.4),(z+4.2,9.3,w*.78,2.8)],K,12);i and ferrao_(p,(0,13.0,z+2.4),(0,1,.7),2.2,.7,kx,5,True)
    olho(p,(1.3,11.6,-9.9),(1.0,.8,.5),X[1:],fundo=NEG);olho(p,(2.9,11.0,-9.4),(.6,.6,.5),X[1:],fundo=NEG);de=len(p.Q);p.tubo([(1.4,8.0,-9.6),(1.7,7.4,-11.6),(.7,6.6,-12.8)],[.9,.75,.06],K,5);vira(p,de)
    J=[(0,11,13),(0,14.6,16.6),(0,19.6,18.2),(0,24.8,16.6),(0,28.8,12.2),(0,30.4,6.8)]
    for i in range(5):
        p.em('cauda%d'%i);a,b=V(*J[i]),V(*J[i+1]);r=2.5-.27*i;p.tubo([a-(b-a)*.12,a*.75+b*.25,a*.3+b*.7,b+(b-a)*.06],[r*.72,r,r*1.04,r*.7],K,8);n=nz(np.cross(b-a,(1,0,0)));n=n if n@(V(0,20,8)-a)<0 else -n;ferrao_(p,a*.45+b*.55+n*r*.8,n,1.6,.55,kx,4,True)
    p.em('ferrao');bola(p,(0,30.3,5.6),(2.5,2.4,2.8),pinta(quitina(R),X,.14),8,5);p.tubo([(0,30.6,3.4),(0,29.6,1.0),(0,27.0,-.2),(0,24.2,1.0)],[1.5,1.15,.7,.05],kx,6,luz=True)
    de=len(p.Q);pinca(p,5.0,K,kx,True,.86)
    for i,o in enumerate(('pata4','pata5','pata6','pata7')):perna_inseto(p,o,5.0,(-5,-1,3,7)[i],K,kx,True,.85)
    vira(p,de)
def viuva(p,E=None):
    R=rampa('0a0812 16121f 262034 3c3350 5c5078');X=rampa('8010b0 d048f0 f0a8ff ffffff');K=pelo(R);kx=brilhante(X);p.em('corpo');lombo(p,[(-9.8,9.0,2.4,2.0),(-8,9.6,4.0,3.2),(-4.6,10.0,4.7,3.6),(-1.4,9.6,3.4,2.8),(.6,9.8,1.6,1.4)],K,12)
    pelagem(p,[((x,12.6-abs(x)*.25,z),(x*.12,1,-.2)) for z in(-7,-4.4) for x in(-2.6,0,2.6)],.55,K,1.6,0)
    for x,y,t in((.9,10.6,1.05),(2.4,11.0,.85),(3.4,10.0,.6),(1.6,12.0,.6)):olho(p,(x,y,-9.6+.32*x),(t,t,.6),X[1:],giroY(-14*x/2),fundo=NEG)
    de=len(p.Q);p.tubo([(1.3,8.2,-9.6),(1.8,7.0,-10.8)],[1.15,.95],K,6);p.tubo([(1.8,7.2,-10.8),(1.6,5.0,-11.4),(.9,3.2,-10.6)],[.7,.5,.05],kx,5,luz=True);p.tubo([(3.0,8.6,-9.4),(4.0,8.4,-12.2),(3.4,6.2,-14.0)],[.7,.6,.2],K,5);vira(p,de)
    p.em('abdomen');lombo(p,[(-.4,10.6,1.6,1.6),(1.6,12.2,4.6,4.4),(5.4,14.0,7.0,6.6),(9.6,14.2,6.8,6.4),(13,12.6,4.4,4.0),(15.2,11.2,1.6,1.5)],pinta(K,rampa('30284a 504474'),.08),14)
    p.sprite(['xxxxx','.xxx.','..x..','..x..','.xxx.','xxxxx'],dict(x=X[1]),(0,20.4,6.6),4.4,.7,giroX(-82),luz='x')
    for i in range(6):z=2.4+i*2.1;ferrao_(p,(0,(16.6,19.4,20.6,20.4,19,16.6)[i],z),(0,1,.5),(3.2,4.4,5.0,4.6,3.6,2.4)[i],.85,kx,5,True)
    pelagem(p,[((sin(a)*6.4,14+cos(a)*5.6,z),(sin(a),cos(a),.5)) for z in(5,9.4) for a in(-2.2,-1.4,-.7,.7,1.4,2.2)],.6,K,2.0,.1);p.tubo([(0,11.2,15),(0,10.6,16.8)],[.9,.2],K,5)
    de=len(p.Q)
    for i,o in enumerate(('pata4','pata5','pata6','pata7')):perna_inseto(p,o,5.0,(-5,-1.8,1.4,4.6)[i],K,kx,True,.78,K)
    vira(p,de)
# ---------- planta ----------
def planta(p,E=None):
    C=rampa('14340c 24561a 3c8026 66ac38 a4d860');B=rampa('4c0828 8c1444 c43068 ec6c98 ffb4cc');X=rampa('c81860 ff6ca8 ffd0e4');m=pinta(pena_(C),C[-2:],.06);bo=pinta(lisa(B,.55),rampa('6c0c34 f8a8c4'),.16);p.em('raiz')
    for i in range(8):a=i*2*pi/8+.2;d=V(sin(a),0,cos(a));q=[V(0,1.2,0)+d*r+V(0,h,0) for r,h in((1.6,1.0),(6,1.9),(10,.4),(12.6,-1.0))];u=V(cos(a),0,-sin(a));p.placa([[c-u*w,c-V(0,.35,0),c+u*w] for c,w in zip(q,(1.0,2.6,2.0,.1))],m,.24,avesso=lisa(C,.3),beira=lisa(C,.8),fora=(0,-20,0))
    p.em('corpo');L=curva([(0,.6,0),(1.2,6,.8),(-1.0,12,1.2),(0,18.4,0)],3);p.tubo(L,[2.9-.10*i for i in range(len(L))],casca_(C),8)
    for i,c in enumerate(L[1:-1]):a=i*2.3;ferrao_(p,c+V(sin(a)*2.0,0,cos(a)*2.0),(sin(a),.5,cos(a)),1.7,.5,lisa(B,.7),4)
    for a in(.6,2.7,4.6):d=V(sin(a),0,cos(a));u=V(cos(a),0,-sin(a));p.placa([[c-u*w,c+u*w] for c,w in((V(0,17,0)+d*2,.8),(V(0,18.6,0)+d*4.6,2.0),(V(0,17.4,0)+d*7.4,.1))],m,.22,avesso=lisa(C,.3),beira=lisa(C,.8),fora=(0,0,0))
    def concha_(o,y0,s):
        p.em(o);G=[]
        for q in(.12,.45,.78,1.):G.append([V(sin(t)*7.0*q,y0-s*(1-q**2.4)*3.6,-6-cos(t)*7.4*q) for t in np.linspace(-pi,pi,17)])
        c=V(0,y0+s*4,-6);p.folha(G,bo,c);p.folha([[g+V(0,s*.5,0) if i<3 else g for g in l] for i,l in enumerate(G)],pinta(lisa(rampa('7c1030 b02850 d85878'),.5),rampa('5c0820 ff9cb8'),.12),c-V(0,s*12,0));p.tubo(G[-1],[.7]*17,lisa(B,.85),6,ponta=False)
        for i,t in enumerate(np.linspace(-2.4,2.4,11)):h=2.7 if i%2==0 else 1.8;q=V(sin(t)*6.6,y0,-6-cos(t)*7.0);p.tubo([q,q+V(-sin(t)*.5,s*h,cos(t)*.5)],[.55,.05],osso_(),5,ponta=False)
        for t in(-1.2,0,1.2):q=V(sin(t)*4.6,y0-s*2.6,-6-cos(t)*5);bola(p,q,(1.2,.7,1.2),lisa(X,.7),6,3,luz=True)
    concha_('boca',21.4,1);p.tubo([(0,18.6,-3),(0,20.4,-1.4),(0,21.8,.2)],[2.4,2.6,1.6],casca_(C),8);L=[(0,20.4,-4),(.6,21.6,-9),(-.4,21.4,-13),(.4,19.6,-15.6)];p.tubo(L,[1.2,1.3,1.0,.2],lisa(rampa('a01840 e04870 ff90b0'),.6),6,achata=.45);concha_('tampa',23.2,-1)
    for i in range(5):a=(i-2)*.42;pluma(p,(3.2*sin(a),25.6,-2.4),(sin(a),.9,.8),6.0,2.6,pena_(C),lado=(0,.7,-.7));pluma(p,(3.2*sin(a),25.6,-2.4),(sin(a),.9,.8),6.0,2.6,pena_(C),lado=(0,-.7,.7))
    p.em('braco_esquerdo');de=len(p.Q);_z=lambda q:giroZ(-34)@(V(*q)-V(3,4,-1))+V(3,4,-1);L=curva([_z(q) for q in((3,3,-1),(9.4,9,-3),(9.0,17,-5),(13.6,23,-8))],3);p.tubo(L,[1.25-.05*i for i in range(len(L))],casca_(C),6)
    for i,c in enumerate(L[1:-1]):ferrao_(p,c,(1 if i%2 else -1,.3,-.4),1.6,.42,lisa(B,.7),4)
    for d in((.7,1,-.4),(-.6,1,-.5),(.1,1,.6)):p.placa([[V(*L[-1])+nz(V(*d))*t+V(-w,0,0),V(*L[-1])+nz(V(*d))*t+V(w,0,0)] for t,w in((0,.4),(1.8,1.0),(3.8,.08))],lisa(B,.7),.3,beira=lisa(X,.6))
    vira(p,de)
# ---------- serpente ----------
def anel_tubo(p,L,R,mat,n=10):p.tubo(L,R,mat,n)
def basilisco(p,E=None):
    R=rampa('0c2414 183c20 285c30 44843c 78b458');B=rampa('7c6830 b09c58 d8c888 f8f0c0');X=rampa('b89000 ffe030 fff8a0');es=pinta(escamas(R,5),X[:2],.03);bar=barriga(escamas(R,5),listra(lisa(B,.6),B[:2],4,1),.13);p.em('raiz');L=[V(cos(a)*7.4*(1-.03*a/2),2.5+.55*max(0,a-5.2),3.2+sin(a)*7.0*(1-.03*a/2)) for a in np.linspace(.75,2*pi+1.0,17)];p.tubo(L,[2.5]*17,es,9)
    L=[V(cos(a)*3.6,5.6+.5*a/3,3.0+sin(a)*3.4) for a in np.linspace(-1.0,3.6,9)];p.tubo(L,[2.4]*9,es,9);p.em('cauda');p.tubo([(6.2,2.4,8.0),(9,2.3,11),(11.6,2.2,14.4),(12.4,2.6,18.8)],[2.4,1.8,1.1,.4],es,8);[bola(p,(12.4+.1*i,2.8+.25*i,19+i*1.2),(1.0-.14*i,)*3,osso_(),6,4) for i in range(3)]
    p.em('corpo');torso(p,[(12.4,3.7,3.2,2.4,.9),(8,3.9,3.6,2.4,1.6),(3.4,3.8,3.8,2.4,2.4)],bar,12,False);p.em('seg1');torso(p,[(19.6,3.6,3.0,2.4,0),(15,3.7,3.1,2.4,.3),(10.4,3.7,3.2,2.4,.9)],bar,12,False)
    p.em('seg2');torso(p,[(28.6,3.4,3.0,2.4,-1.2),(24,3.6,3.0,2.4,-.8),(18,3.6,3.0,2.4,0)],bar,12,False);G=[[V(x*w,y,-.2+1.7*x*x+.9*(1-abs(x))) for x in np.linspace(-1,1,9)] for y,w in((30.4,3.2),(28.4,8.6),(24.6,10.6),(20.4,7.6),(17.2,3.4))];p.placa(G,listra(escamas(R,5),X[:2],10,2),.5,avesso=escamas(R,5),beira=lisa(R,.9),fora=(0,24,20))
    de=len(p.Q);p.sprite(['.xxx.','xo.ox','x.o.x','xo.ox','.xxx.'],dict(x=X[1],o=X[0]),(6.2,25.4,2.4),3.4,.5,giroY(-14),luz='x');vira(p,de)
    p.em('cabeca');lombo(p,[(1.0,28.8,3.0,2.8),(-1.8,29.4,4.6,3.4,2.8),(-5,29.2,4.9,3.1,2.8),(-8.4,28.4,3.6,2.4,2.8),(-11.2,27.8,2.2,1.6,2.8)],es,12);de=len(p.Q);p.placa([[V(1.2,31.6,-7.4),V(4.7,31.4,-4.8)],[V(1.8,32.5,-4.4),V(5.4,32.2,-2.0)]],es,.7,beira=lisa(R,.9),fora=(3,28,-4));L=curva([(3.0,32.0,-2),(4.2,35.2,-.2),(4.0,38.4,2.4)],4);p.tubo(L,[1.1*(1-i/len(L))+.05 for i in range(len(L))],corno(X,3),6);p.caixa((1.0,28.6,-11.2),(.45,.45,.6),lisa(NEG,.05));dentes(p,[(1.6,26.5,-10.2)],3.2,.5);dentes(p,[(2.6,26.6,-8),(3.2,26.8,-6)],1.1,.28);vira(p,de);olho(p,(4.1,30.0,-6.2),(.7,1.1,1.7),X[1:],giroY(-22)@giroX(-8),pup=1,fundo=NEG)
    for i in range(4):ferrao_(p,(0,32.4-.15*i,-5+2.2*i),(0,1,.8),2.2-.2*i,.6,corno(X,3),4)
    p.em('queixo');lombo(p,[(-1.2,25.8,3.6,1.3),(-5.4,25.4,3.7,1.1),(-9.4,25.2,2.2,.8),(-10.8,25.4,1.2,.5)],lisa(B,.6),9);de=len(p.Q);dentes(p,[(1.2,25.6,-9.8),(2.2,25.7,-8.2)],1.3,.3,baixo=False);vira(p,de);p.tubo([(0,26.4,-4),(0,26.7,-10),(0,26.2,-13.4)],[.7,.5,.3],lisa(rampa('8c1030 e04060'),.7),5,achata=.5);[p.tubo([(0,26.2,-13.2),(x,26.4,-14.8),(x*2,25.8,-16)],[.28,.22,.04],lisa(rampa('8c1030 e04060'),.7),4,ponta=False) for x in(-.7,.7)]
# ---------- os que flutuam ----------
def tiras(p,pos,mat,ponta,r=1.5,lz=True,fino=.5,ondas=.9,bolinha=1.,enrola=0):
    for i,(x,z,y1,y0) in enumerate(pos):
        p.em('tira%d'%i);L=[V(x+ondas*sin(t*5+i*2)*t,y1+(y0-y1)*t,z+ondas*cos(t*4+i)*t) for t in np.linspace(0,1,7)];p.tubo(L,[r*(1-(1-fino)*t) for t in np.linspace(0,1,7)],mat,6)
        if ponta is not None:bola(p,L[-1],r*bolinha,ponta,7,4,luz=lz)
def medusa(p,E=None):
    R=rampa('102c6c 1c4c9c 3478cc 60acec a8dcff');X=rampa('5c30b8 9868f0 d0b4ff ffffff');m=gel(R,X);p.em('corpo');torso(p,[(39.6,1.4,1.4,2),(39.0,3.8,3.8,2),(37,6.6,6.6,2),(33.6,8.6,8.6,2),(29.4,9.2,9.2,2),(26.2,8.4,8.4,2)],m,18,False);torso(p,[(26.2,8.4,8.4,2),(28.6,6.6,6.6,2),(30,3,3,2)],gel(R*.7),18,False)
    p.tubo([se(a,9.1,9.1,2,y=26.6+.5*cos(radians(a*9))) for a in np.linspace(-180,180,37)],[.75]*37,ouro(DOU,1),5,ponta=False)
    for a in range(0,360,30):q=se(a,8.6,8.6,2,y=26.2);d=nz(q*V(1,0,1));u=V(d[2],0,-d[0]);p.placa([[q-u*1.9,q+d*.5,q+u*1.9],[q-u*1.5+V(0,-1.6,0)+d*.5,q+V(0,-2.4,0)+d*.9,q+u*1.5+V(0,-1.6,0)+d*.5]],gel(R,X),.2,fora=(0,26,0))
    olho(p,(2.7,31.4,-8.2),(2.5,2.9,.7),rampa('c0f0ff ffffff'),giroY(-18),fundo=NEG);de=len(p.Q);p.caixa((2.9,31.2,-8.65),(1.1,1.5,.5),lisa(NEG,.1),giroY(-18));vira(p,de)
    drusa(p,[((0,39,0),(0,1,0),7.0,1.4),((-2.4,38.4,0),(-.4,1,0),5.0,1.1),((2.4,38.4,0),(.4,1,0),5.0,1.1),((0,38.4,2.4),(0,1,.4),4.6,1.1),((0,38.4,-2.4),(0,1,-.4),3.6,1.0)],[brilhante(X),brilhante(rampa('2c88d0 78ccff d8f4ff ffffff'))]);pontos=[(6.2,0),(3.1,5.4),(-3.1,5.4),(-6.2,0),(-3.1,-5.4),(3.1,-5.4)]
    for i,(x,z) in enumerate(pontos):bola(p,se(i*60+30,8.7,8.7,2,y=33.0),1.0,lisa(X,.8),6,4,luz=True)
    tiras(p,[(x,z,27,(8.4,5.4,2.4)[i%3]) for i,(x,z) in enumerate(pontos)],gel(R,X),lisa(X,.8),1.7);p.em('braco_esquerdo');de=len(p.Q);L=[V(8+sin(t*5)*1.3,26.4-24*t,-3-.8*sin(t*7)) for t in np.linspace(0,1,8)];p.tubo(L,[1.6-.9*t for t in np.linspace(0,1,8)],gel(R,X),7);bola(p,L[-1],1.9,lisa(X,.8),7,5,luz=True);[bola(p,q+V(0,0,-1.1),.55,lisa(X,.6),5,3,luz=True) for q in L[2:6]];vira(p,de)
def vigia(p,E=None):
    R=rampa('0c0a18 1c1630 32284c 50406c 7c6898');X=rampa('0c7c74 28d0c0 98fff0 ffffff');W=rampa('8c98b0 c8d0e0 f0f4fc ffffff');P2=rampa('4c20a0 8c50e0 c8a0ff');p.em('corpo');K=pinta(couro_(R,False),rampa('3c2c5c 6c5490'),.12);bola(p,(0,24,.8),(8.6,8.6,7.8),K,14,9)
    def iris(r,h,w):
        yy,xx=np.mgrid[0:h,0:w];d=np.hypot((xx-w/2+.5)/w,(yy-h/2+.5)/h)*2;a=np.arctan2(yy-h/2,xx-w/2);g=tons(W,np.clip(.9-.5*d**3+(r.rand(h,w)-.5)*.1,0,1));v=(d>.68)&(np.abs(np.sin(a*5+d*7))<.14);g[v]=(208,70,90);m=d<.62;g[m]=tons(X,np.clip(.28+.55*np.abs(np.sin(a*9))+.3*(d[m.nonzero()].reshape(-1)[0]*0)+(r.rand(h,w)-.5)*.2,0,1))[m];g[(d<.64)&(d>.56)]=X[0];g[(np.abs(xx-w/2+.5)<w*.07)&(np.abs(yy-h/2)<h*.24)]=NEG[0];g[(d<.2)]=NEG[0];g[(np.hypot((xx-w*.40)/w,(yy-h*.38)/h)<.06)]=(255,255,255);return g
    G=[[V(6.2*sin(a)*q,24+6.2*cos(a)*q,-6.0-2.4*sqrt(max(0,1-(q*.92)**2))) for a in np.linspace(0,2*pi,17)] for q in(.02,.4,.75,1.)];X_=[[V(x*6.1,24-y*6.1,-6.0-2.5*sqrt(max(0,1-.5*(x*x+y*y)))) for x in np.linspace(-1,1,7)] for y in np.linspace(-1,1,7)]
    X_=[[V(q[0]*(1-.29*(abs(j-3)/3)**2*1.0),24+(q[1]-24)*(1-.29*(abs(i-3)/3)**2),q[2]) for i,q in enumerate(l)] for j,l in enumerate(X_)];p.folha(X_,iris,(0,24,8),luz=True);p.tubo([V(6.3*sin(a),24+6.3*cos(a),-5.4) for a in np.linspace(0,2*pi,17)],[1.0]*17,K,6,ponta=False)
    for x,y,z,d in((-5,18,3,(-.6,-.6,.4)),(5,18.4,3,(.6,-.6,.4)),(-6.6,27,4,(-1,.3,.5)),(6.6,27,4,(1,.3,.5)),(0,22,8,(0,0,1)),(-3,29,6,(-.3,.6,.8)),(3,29,6,(.3,.6,.8))):ferrao_(p,(x,y,z),d,3.0,1.1,corno(P2,3),6)
    p.em('palpebra');G=[[V(sin(b)*cos(a)*w*8.9,24+sin(a)*8.9,.4-cos(b)*cos(a)*9.0) for b in np.linspace(-1.25,1.25,11)] for a,w in((1.45,1),(1.1,1),(.78,1),(.52,1))];p.placa(G,aco(FER,PRA,True,6),.6,avesso=lisa(NEG,.2),beira=ouro(PRA,1),fora=(0,24,0));drusa(p,[((x,31.4-.2*abs(x),-2.2),(x*.10,1,.1),5.6-.5*abs(x),1.0) for x in(-4,-2,0,2,4)],[brilhante(X),brilhante(rampa('4c20a0 8c50e0 c8a0ff ffffff'))])
    pontos=[(4.4,0),(2.2,3.8),(-2.2,3.8),(-4.4,0),(-2.2,-3.8),(2.2,-3.8)];tiras(p,[(x,z,18.4,(5.6,1.6,-1.4)[i%3]) for i,(x,z) in enumerate(pontos)],K,lisa(X,.7),1.25)
    p.em('braco_esquerdo');de=len(p.Q);p.folha([[V(9.0,24+3*cos(a),3*sin(a)) for a in np.linspace(0,2*pi,9)],[V(10.6,24+2.2*cos(a),2.2*sin(a)) for a in np.linspace(0,2*pi,9)]],ouro(PRA,1),(9.8,24,0));drusa(p,[((10.4,24,0),(1,.75,0),6.4,1.5),((10.4,23.4,0),(1,-.75,0),6.4,1.4),((10.2,24,1),(1,0,.4),4.0,1.2),((10.2,24,-1),(1,0,-.5),4.0,1.2)],[brilhante(rampa('4c20a0 8c50e0 c8a0ff ffffff')),brilhante(X)]);vira(p,de)
    p.em('halo')
    for i in range(12):
        a=i*2*pi/12;b=[V(sin(a+t)*14.6,24+cos(a+t)*14.6,8) for t in np.linspace(-.19,.19,4)];p.tubo(b,[.75,1.1,1.1,.75],cristal(X) if i%3 else ouro(PRA,1),5,luz=i%3>0)
        if i%3==0:ferrao_(p,V(sin(a)*15,24+cos(a)*15,8),(sin(a),cos(a),0),3.4,.9,ouro(PRA,1),5)
def brasalume(p,E=None):
    R=rampa('5c1004 a82c08 e05c10 ff9828 ffd860');X=rampa('ff9010 ffd040 fff8b0 ffffff');m=pinta(gel(R),X[:2],.14,3);p.em('corpo');torso(p,[(33.4,1.4,1.4,2),(32.8,3.4,3.4,2),(30.8,6.2,6.2,2),(27,8.0,8.0,2),(22.6,8.6,8.6,2),(19.6,8.0,8.0,2)],m,16,False);torso(p,[(19.6,8.0,8.0,2),(22,5.6,5.6,2),(23,2,2,2)],lisa(X,.5),16,False)
    for a in range(0,360,30):q=se(a,8.2,8.2,2,y=19.8);d=nz(q*V(1,0,1));p.tubo([q,q+d*1.2-V(0,1.6,0),q+d*.8-V(0,3.4,0)],[1.5,1.0,.05],lisa(X,.45),5,luz=True)
    for i in range(7):a=i*.9;h=5.5-.3*i;c=V(sin(a)*(.6*i),32.6-.12*i*i,cos(a)*(.6*i));p.tubo([c,c+V(.5*sin(i*2),h*.5,.4),c+V(0,h,.8)],[1.3,.9,.05],lisa(X,.35+.08*(i%4)),5,luz=True)
    p.em('cabeca');olho(p,(2.6,25.4,-7.9),(2.0,2.4,.7),X[2:],giroY(-16),fundo=NEG);p.placa([[V(x,y-.35*abs(x),-8.4+.12*x*x) for x in(-2.2,-1,0,1,2.2)] for y in(22.8,21.6)],lisa(NEG,.1),.4,fora=(0,22,0));de=len(p.Q);dentes(p,[(.6,22.6,-8.8),(1.6,22.3,-8.5)],.9,.3,lisa(X,.8));p.caixa((2.8,25.2,-8.3),(.8,1.2,.4),lisa(NEG,.05),giroY(-16));vira(p,de)
    pontos=[(6,0),(3,5.2),(-3,5.2),(-6,0),(-3,-5.2),(3,-5.2)];tiras(p,[(x,z,20,(5.4,2.4,-.4)[i%3]) for i,(x,z) in enumerate(pontos)],m,lisa(X,.55),1.6);p.em('braco_esquerdo');de=len(p.Q);L=[V(8.4+sin(t*4)*1.4,21-13.6*t,-.6*sin(t*6)) for t in np.linspace(0,1,6)];p.tubo(L,[1.7,1.6,1.4,1.2,1.0,.9],m,7);bola(p,L[-1],1.8,lisa(X,.6),7,5,luz=True);vira(p,de)
def lamina_viva(p,E=None):
    A=rampa('1c2030 3c445c 6c7890 a4b0c8 dce4f4 ffffff');X=rampa('4818a0 8c48f0 c8a0ff f4ecff');R=rampa('120c20 241a3c 3c2c60 5c4888');p.em('corpo');la=aco(A,None,True)
    for f in(1,-1):p.placa([[V(-w,y,-f*.12),V(-w*.35,y,-f*.8),V(w*.35,y,-f*.8),V(w,y,-f*.12)] for y,w in((16.5,3.0),(13,2.4),(6,2.6),(0,2.0),(-4.4,.1))],la,.16,beira=lisa(A,.95),fora=(0,6,0))
    p.placa([[V(-.5,y,-1.0),V(.5,y,-1.0)] for y in(15.5,8,1.5)],lisa(X,.6),.25,fora=(0,8,0),luz=True);p.placa([[V(-.5,y,1.0),V(.5,y,1.0)] for y in(15.5,8,1.5)],lisa(X,.6),.25,fora=(0,8,0),luz=True)
    p.tubo([(0,22,0),(0,29.4,0)],[1.25,1.05],corda(R),8);bola(p,(0,31,0),(1.9,1.9,1.9),ouro(DOU,1),8,5);p.caixa((0,31,-1.7),(1.4,1.4,.8),gema(X),giroZ(45),luz=True);de=len(p.Q);L=curva([(.6,19.4,0),(5.4,19.8,0),(9.4,22.6,0),(10.4,26.0,0)],4);p.tubo(L,[1.7-.12*i for i in range(len(L))],ouro(DOU),7);p.tubo([(2.6,19,0),(4.6,16.4,0),(4.0,14.2,0)],[1.0,.8,.06],ouro(DOU,1),6);chato(p,[V(3,21,.6),V(6.4,25.6,.8),V(7.4,30.6,.6)],[1.6,1.7,.08],la,lisa(A,.9),.3);vira(p,de);bola(p,(0,19.7,0),(3.6,3.0,1.9),ouro(DOU),10,6)
    p.em('cabeca');p.placa([[V(x*2.4*w,19.7+y,-2.2-.5*(1-x*x)) for x in(-1,-.5,0,.5,1)] for y,w in((1.5,.35),(.8,.9),(0,1),(-.8,.9),(-1.5,.35))],gema(X),.5,beira=lisa(R,.3),fora=(0,19.7,2),luz=True);p.caixa((0,19.7,-3.1),(.6,2.2,.3),lisa(NEG,.0))
    for i in range(6):a=i*pi/3;x,z=9*cos(a),9*sin(a);p.em('tira%d'%i);R_=giroY(degrees(-a)+90);c=V(x,0,z);y0=4 if i%2 else 8;P=lambda u,y,t:c+R_@V(u,y,t);[p.placa([[P(-w,y,f*.1),P(0,y,f*.45),P(w,y,f*.1)] for y,w in((19,1.0),(14,1.25),(9,1.0),(y0,.05))],la,.12,beira=lisa(A,.95),fora=c+V(0,12,0)) for f in(1,-1)];p.placa([[P(-1.9,20.2,-.4),P(1.9,20.2,-.4)],[P(-1.7,19.2,-.4),P(1.7,19.2,-.4)]],ouro(DOU,1),.9);p.tubo([P(0,19.8,0),P(0,22.6,0)],[.55,.5],corda(R),5)
    p.em('braco_esquerdo');de=len(p.Q);p.tubo([(13,24.8,0),(13,21.2,0)],[.6,.6],corda(R),6);p.tubo([(11,21,0),(13,20.4,0),(15,21,0)],[.4,.7,.4],ouro(DOU,1),6);[p.placa([[V(13-w,y,f*.1),V(13,y,f*.5),V(13+w,y,f*.1)] for y,w in((20.4,1.1),(15,1.4),(10,1.2),(5.6,.05))],la,.12,beira=lisa(A,.95),fora=(13,12,0)) for f in(1,-1)];vira(p,de)
# ---------- feras de quatro patas ----------
def pernas4(p,x,zf,zt,m,casco,r=1.,alto=15.,fino=.62):
    """quatro pernas de casco: ombro, joelho, canela e o casco"""
    de=len(p.Q);p.em('braco_esquerdo');p.tubo([(x-.5,alto+3,zf-.2),(x,alto-1.5,zf-.6),(x,alto*.52,zf+.1),(x,alto*.28,zf-.1),(x,1.9,zf-.4)],[2.5*r,2.5*r,1.6*r,1.6*r*fino*1.25,1.75*r*fino*1.2],m,8);p.tubo([(x,2.3,zf-.4),(x,.05,zf-1.0)],[1.5*r*fino*1.4,1.95*r*fino*1.4],casco,8)
    p.em('perna_esquerda');p.tubo([(x-.6,alto+3,zt+.2),(x-.1,alto-1,zt-.6),(x+.1,alto*.62,zt-1.2),(x,alto*.40,zt+1.6),(x,1.9,zt+.6)],[2.8*r,3.1*r,2.0*r,1.55*r*fino*1.2,1.7*r*fino*1.2],m,8);p.tubo([(x,2.3,zt+.6),(x,.05,zt+0)],[1.5*r*fino*1.4,1.95*r*fino*1.4],casco,8);vira(p,de)
def cervo(p,E,sela=0):
    F,Ve,A,X=E['pelo'],E['ventre'],E['aco'],E['luz'];m=ventre(pinta(pelo(F),Ve[-2:],.05),pelo(Ve),.16);p.em('corpo');lombo(p,[(-11.0,20.8,3.2,4.4),(-8,19.4,4.7,5.8),(-3,18.8,4.9,5.6),(3,19.0,4.4,4.8),(8,19.6,4.5,4.8),(11.2,20.0,2.6,3.0)],m,12);pelagem(p,[((x,17-abs(x)*.2,z),(x*.2,-1,-.5)) for z in(-10.4,-8.6) for x in(-2.4,0,2.4)],1.2,pelo(Ve),3.0,0)
    if not sela:[ferrao_(p,(0,24.6-.05*i,-4+2.6*i),(0,1,.6),2.6-.2*i,.55,aco(A),4) for i in range(6)]
    p.em('cabeca');p.tubo([(0,20.0,-8.2),(0,24.8,-11.2),(0,29.4,-13.2),(0,31.6,-14.0)],[4.2,3.2,2.6,2.3],ventre(pelo(F),pelo(Ve),.12),10);pelagem(p,[((x,22.6+2*i,-12.6-.9*i),(x*.3,-1,-.7)) for i in range(3) for x in(-1.4,0,1.4)],.95,pelo(Ve),2.8,0);lombo(p,[(-11.6,32.0,2.2,2.2),(-14.0,32.4,2.8,2.7),(-17,31.4,2.2,2.2),(-21,29.8,1.55,1.6),(-23.2,29.2,1.2,1.2)],ventre(pelo(F),pelo(Ve),.22),10);p.caixa((0,29.9,-23.3),(1.5,1.0,.8),lisa(NEG,.2));olho(p,(2.45,32.6,-15.9),(.5,1.0,1.1),X[-2:],giroY(12),fundo=NEG)
    p.placa([[V(x,y,z) for x in(-.9,0,.9)] for y,z in((34.8,-15.0),(33.4,-17.4),(31.6,-20.4))],aco(A,DOU),.35,beira=ouro(DOU,1),fora=(0,28,-12));p.caixa((0,34.0,-16.7),(1.0,1.0,.7),gema(X),giroX(-35)@giroZ(45),luz=True);de=len(p.Q);p.placa([[V(1.8,33.4,-12.6),V(2.0,32.2,-12.4)],[V(4.6,34.0,-11.6),V(4.4,32.0,-11.6)],[V(6.6,32.6,-11.0),V(6.5,32.4,-11.0)]],pelo(F),.5,avesso=pelo(E['orelha']),beira=pelo(F),fora=(3,33,-2))
    la=aco(A,None,False);b=lisa(A,.98) # galhada de lâminas
    P=[(1.2,34.4,-13.0),(4.0,38.6,-10.6),(7.4,44.0,-9.0),(8.0,50.4,-10.6),(6.4,55.6,-13.0)];chato(p,P,[1.1,1.7,1.7,1.5,.08],la,b,.5,3)
    for a,q,c in(((3.4,37.8,-11.0),(4.0,41.6,-15.4),(2.6,45.2,-17.8)),((6.6,42.6,-9.4),(10.8,45.0,-10.2),(13.6,49.4,-11.8)),((7.7,47.4,-9.6),(11.0,50.6,-8.6),(11.6,54.6,-9.6)),((5.6,41.0,-9.8),(8.2,41.0,-6.0),(10.8,43.4,-3.6))):chato(p,[a,q,c],[1.2,1.4,.06],la,b,.42,3);bola(p,a,1.05,ouro(DOU,1),6,4)
    vira(p,de);pernas4(p,3.2,-7.0,8.0,pelo(F),lisa(NEG,.35),.82,14.,.55);p.em('rabo');p.tubo([(0,22,10.6),(0,18.6,12),(0,14.4,12.4),(0,12,12)],[1.4,1.8,1.4,.1],ventre(pelo(Ve),pelo(F),.2),7)
    if sela:arreio(p,E,(4.9,24.5,-3,3),(18.8,5.0,5.9))
def arreio(p,E,s,c):
    """manta, sela, cilha e estribos"""
    w,y,z0,z1=s;yc,rx,ry=c;M=E['manta'];p.em('corpo');G=[[V(sin(a)*(rx+.35),yc+cos(a)*(ry+.35),z) for a in np.linspace(-1.75,1.75,13)] for z in(z0-2.6,0,z1+3.2)];p.placa(np.swapaxes(np.array(G),0,1),pano(M,'flor',DOU[3],None),.3,avesso=lisa(M,.2),beira=ouro(DOU,1),fora=(0,yc-4,0))
    p.placa([[V(x*w*.78,y+.5+1.3*zz*zz-.6*x*x,(z0+z1)/2+zz*4.6) for x in np.linspace(-1,1,7)] for zz in(-1,-.6,0,.6,1)],couro_(COURO),.9,beira=couro_(COURO*.7,False),fora=(0,y-6,0));p.tubo([(0,y+1.4,z0-1.2),(0,y+3.2,z0-1.7)],[.8,.6],couro_(COURO*.8,False),6);bola(p,(0,y+3.5,z0-1.7),.9,ouro(DOU,1),6,4)
    p.tubo([V(sin(a)*(rx+.5),yc+cos(a)*(ry+.5),z0-.2) for a in np.linspace(-pi,pi,17)],[.55]*17,couro_(COURO*.75,False),5,ponta=False);de=len(p.Q);p.placa([[V(rx+.7,yc+3,-1.2+d) for d in(-.5,.5)],[V(rx+1.0,yc-4.4,-1.2+d) for d in(-.5,.5)]],couro_(COURO*.8,False),.25,fora=(0,yc,0));p.tubo([V(rx+1.0,yc-5.8+1.3*sin(a),-1.2+1.3*cos(a)) for a in np.linspace(0,2*pi,9)],[.3]*9,ouro(DOU,1),5,ponta=False);vira(p,de)
ACO=rampa('2c3444 5c687c 98a4b8 d0d8e4 f4f8ff ffffff')
CERVO=dict(pelo=rampa('30080c 5c1218 8c2028 b43c3c d8685c'),ventre=rampa('8c5044 c88c70 ecc8a4'),aco=ACO,luz=rampa('801018 f04040 ffb0a0'),orelha=rampa('c08070 ecb8a0'))
CERVOM=dict(pelo=rampa('6c7480 98a0b0 c4cad8 e8ecf4 ffffff'),ventre=rampa('a0a8b8 d4d8e4 ffffff'),aco=ACO,luz=rampa('186c9c 58c8ff e0f8ff'),orelha=rampa('d0a8a0 f0d0c8'),manta=rampa('0c3418 185c2c 2c8c48 58b870'))
LOBOM=dict(pelo=rampa('1c2030 343c50 546078 7c8ca4 b0bccc'),ventre=rampa('8894a8 b8c4d4 e8eef4 ffffff'),fogo=rampa('2c88c0 60c8f0 b0ecff ffffff'),orelha=rampa('a06870 d8a0a0'),olho=rampa('58c8ff ffffff'),mancha=.0,manta=rampa('0c2048 183c7c 2c60b0 6098dc'))
def montaria_lobo(p,E=None):
    """o lobo grande, com outra lista de ossos: a cauda chama rabo e a boca faz parte da cabeça"""
    q=Peca('mob_montaria_lobo');lobo(q,LOBOM);d={'cauda':(('rabo'),giroX(-10),V(0,20,11),V(0,21,11.5)),'queixo':('cabeca',giroX(16),V(0,18.4,-18),V(0,18.9,-18))}
    for o,P,t,U,n,l in q.Q:
        if o in d:o2,R,a,b=d[o];P=(P-a)@R.T+b;n=R@n;o=o2
        P=P+V(0,.6,0) if o in('cabeca','corpo') else P;p.Q.append((o,P,t+len(p.T),U,n,l))
    p.T+=q.T;arreio(p,LOBOM,(5.2,26.9,-2,4),(20.6,5.6,6.2))
CAV=dict(pelo=rampa('1c0e08 341a0e 54301a 784a2a a0703f'),ventre=rampa('4c2a18 7c4c2c a87444'),crina=rampa('0c0806 20140e 3c281c 5c4030'),manta=rampa('38080c 641018 981c28 cc4448'))
def cavalo(p,E=CAV):
    F,C,A=E['pelo'],E['crina'],ACO;m=ventre(pelo(F),pelo(E['ventre']),.14);p.em('corpo');lombo(p,[(-12.2,21.6,3.6,4.8),(-9,20.6,5.2,6.4),(-3,20.0,5.4,6.2),(3,20.2,5.2,5.8),(8,20.9,5.6,6.2),(11.8,21.0,3.4,4.4)],m,14)
    for f,z,r,h in((1,-10.6,6.3,7.4),(-1,8.8,6.4,7.0)): # barda no peito e na garupa
        G=[[V(sin(a)*(r+e),20.8+cos(a)*(h-1.1)*(1 if cos(a)>0 else 1.25),z+f*(-2.2+dz)) for a in np.linspace(-2.2,2.2,15)] for dz,e in((-1.0,-1.4),(1.4,-.1),(4.4,.1))];p.placa(G,aco(A,DOU,True,7),.45,avesso=lisa(NEG,.3),beira=ouro(DOU,1),fora=(0,20.8,0))
    p.placa([[V(x,y,-13.6-.3*(1-abs(x)/3)) for x in(-3,0,3)] for y in(23.6,19.4,15.0)],aco(A,DOU),.45,beira=ouro(DOU,1),fora=(0,19,0));p.caixa((0,19.6,-14.3),(2.6,2.6,.9),ouro(DOU,1),giroZ(45));p.caixa((0,19.6,-14.7),(1.7,1.7,.9),gema(rampa('0c4c8c 40b0f8 b0ecff ffffff')),giroZ(45),luz=True);arreio(p,E,(5.0,25.9,-2.4,3.4),(20.1,5.4,6.1))
    p.em('cabeca');L=[(0,22.0,-9.0),(0,28.0,-13.2),(0,34.0,-15.8),(0,37.0,-17.2)];p.tubo(L,[4.9,3.9,3.1,2.7],m,10,achata=1.2);[p.placa([[V(sin(a)*(3.3+.42*(3-i)),q[1]+cos(a)*1.0+1.2,q[2]-cos(a)*.9-3.2-.15*(3-i)) for a in np.linspace(-1.3,1.3,7)],[V(sin(a)*(3.7+.42*(3-i)),q[1]+cos(a)*1.0-1.4,q[2]-cos(a)*.9-3.6-.2*(3-i)) for a in np.linspace(-1.3,1.3,7)]],aco(A,DOU),.36,beira=ouro(DOU,1),fora=(0,q[1],-8)) for i,q in enumerate([V(0,24.6,-11.4),V(0,28,-13.2),V(0,31.4,-14.8)])]
    lombo(p,[(-14.6,37.6,2.5,2.9),(-17.8,37.8,2.9,3.4),(-21.6,36.0,2.4,2.7),(-26,33.8,1.9,2.1),(-29.2,32.6,1.7,1.8)],m,10);p.placa([[V(x*w,y+.4*(1-x*x),z) for x in(-1,-.4,.4,1)] for y,z,w in((41.4,-17.4,1.8),(39.6,-21.4,2.0),(37.2,-25.6,1.6),(35.0,-28.8,1.0))],aco(A,DOU),.45,beira=ouro(DOU,1),fora=(0,33,-20));p.tubo([(0,41.0,-19),(0,43.6,-20.2),(0,46.4,-21.2)],[.9,.55,.05],ouro(DOU,1),7);olho(p,(2.7,38.2,-20.2),(.5,1.1,1.3),rampa('40c0ff e0f8ff'),fundo=NEG)
    de=len(p.Q);p.placa([[V(1.0,40.6,-16.8),V(2.6,40.2,-16.4)],[V(1.4,42.8,-16.4),V(2.8,42.4,-16.0)],[V(2.1,45.2,-16.2),V(2.3,45.1,-16.1)]],pelo(F),.5,avesso=pelo(E['ventre']),beira=pelo(F),fora=(2,42,-10));p.caixa((1.35,33.4,-29.0),(.5,.8,.5),lisa(NEG,.05));p.tubo([(1.9,34.4,-26.6),(2.5,36.4,-21),(2.8,38.4,-16)],[.3]*3,couro_(COURO,False),4);vira(p,de)
    for i in range(8):t=i/7;q=V(0,41.2-17*t,-14.8+7.2*t);p.tubo([q,q+V((1.6 if i%2 else -1.6),-.2,1.6),q+V((2.6 if i%2 else -2.6),-3.6,2.2)],[1.1,1.0,.06],pelo(C),5,ponta=False)
    [p.tubo([(x*.3,41.4,-17.2),(x,42.0,-19.4),(x*1.3,39.6,-21.6)],[.8,.6,.05],pelo(C),5,ponta=False) for x in(-.7,.7)];pernas4(p,3.6,-8.0,8.5,pelo(F),lisa(NEG,.3),.95,16.,.66);de=len(p.Q)
    for o,z in(('braco_esquerdo',-8.2),('perna_esquerda',9.6)):p.em(o);p.placa([anel(y,rr,rr,2.6,-120,120,k=9,cx=3.6,cz=z) for y,rr in((8.6,2.0),(6.4,1.9),(3.8,2.1))],aco(A,DOU),.32,beira=ouro(DOU,1),fora=(3.6,6,z));p.folha([anel(3.6,1.7,1.7,2,cx=3.6,cz=z-.2,k=10),anel(1.0,2.4,2.4,2,cx=3.6,cz=z-.4,k=10)],pelo(C),(3.6,3,z))
    vira(p,de);p.em('rabo');p.tubo([(0,24.8,10.8),(0,20.6,12.8),(0,15.0,13.2),(0,9.6,12.0)],[1.0,2.0,2.1,.1],pelo(C),8)
def javali(p,E=None):
    R=rampa('180e0a 2e1c12 4a2e1c 6c4828 946840');C=rampa('0c0806 1c120c 34221a 503628');X=rampa('0c7c6c 38e0c0 c8fff0');S=rampa('6c3428 a05c48 cc8870');m=ventre(pelo(R),pelo(C),.12);p.em('corpo');lombo(p,[(-10.4,14.8,4.4,5.4),(-7,15.0,6.4,7.4),(-2,14.6,6.6,7.0),(4,13.6,6.0,6.0),(8,13.2,4.8,5.0),(10,13.2,2.4,2.8)],m,14)
    for i in range(9):z=-9.6+i*1.9;h=3.6-.25*i;[p.tubo([(x,21.6-.16*(i-1.5)**2*.6+(0 if i<6 else .4),z),(x*1.4,22.6-.15*i+h*.5,z+.9),(x*1.6,21.8-.2*i+h*.8,z+2.4)],[.95,.7,.05],pelo(C),5,ponta=False) for x in(-1.0,1.0)]
    de=len(p.Q);p.sprite(['..x..','.x.x.','x.x.x','.x.x.','..x..','.xxx.','..x..'],dict(x=X[1]),(6.45,15.2,-1.4),4.4,.5,giroY(-90)@giroX(6),luz='x');p.sprite(['x.x','.x.','xxx','.x.'],dict(x=X[1]),(5.9,14.0,4.6),2.4,.5,giroY(-96),luz='x');vira(p,de)
    p.em('cabeca');lombo(p,[(-7.6,14.4,4.6,5.2),(-11,14.2,5.2,5.0),(-14.4,13.0,4.0,3.9),(-17.4,11.6,2.8,2.7),(-19.6,11.0,2.5,2.4)],ventre(pelo(R),pelo(C),.2),12);p.tubo([(0,11.1,-19.3),(0,11.1,-20.8)],[2.7,2.6],lisa(S,.6),10);de=len(p.Q);p.caixa((.95,11.3,-20.9),(.8,1.1,.4),lisa(NEG,.05));L=curva([(2.4,9.6,-17.6),(4.6,9.0,-19.4),(6.0,11.4,-20.6),(5.2,15.0,-20.2)],4);p.tubo(L,[1.05*(1-(i/len(L))**1.4)+.05 for i in range(len(L))],corno(MARF,3),7);p.tubo([(2.6,10.0,-15.8),(4.6,10.2,-16.6),(5.2,12.2,-16.8)],[.7,.6,.05],corno(MARF,3),5)
    p.placa([[V(2.6,18.2,-9.4),V(4.8,17.0,-10.0)],[V(4.0,20.8,-10.2),V(7.2,18.8,-10.4)],[V(6.4,20.6,-12.2),V(6.8,20.2,-12.2)]],pelo(R),.6,avesso=lisa(S,.4),beira=pelo(C),fora=(3,18,-4));p.placa([[V(1.0,16.8,-14.0),V(4.4,16.6,-12.4)],[V(1.2,15.9,-14.8),V(4.6,15.4,-13.2)]],pelo(C),.8,beira=pelo(C),fora=(2,14,-8));pelagem(p,[((4.8,13.4-1.5*i,-11+.5*i),(1,-.5,.3)) for i in range(3)],.95,pelo(C),2.4);vira(p,de);olho(p,(3.7,14.9,-14.6),(.9,.8,.6),X[1:],giroY(-34),fundo=NEG);pernas4(p,3.6,-6.0,6.0,pelo(R),lisa(NEG,.35),.98,8.4,.72);p.em('rabo');p.tubo([(0,16.6,9.0),(.6,14,10.2),(-.4,11.6,10.2),(0,9.6,10)],[.6,.45,.45,.9],pelo(C),5)
def salamandra(p,E=None):
    R=rampa('140806 2c100a 48180e 6c2814 944020');X=rampa('d04808 ff9018 ffd860 fffbd0');m=ventre(pinta(escamas(R,4),X[:2],.10,2),lisa(X,.35),.16);p.em('corpo');lombo(p,[(-9.6,7.4,3.6,3.2),(-6,7.8,4.8,4.4),(0,7.8,5.0,4.6),(6,7.6,4.4,4.0),(9.8,7.0,3.0,3.0)],m,12);kx=brilhante(X)
    for i in range(7):ferrao_(p,(0,11.4-.10*(i-3)**2,-7+2.4*i),(0,1,.55),3.4-.18*abs(i-2),.85,kx,5,True)
    p.em('cabeca');lombo(p,[(-7.4,8.0,3.8,3.4),(-11,8.4,4.8,3.2,2.8),(-14.6,7.6,4.4,2.5,2.8),(-17.8,6.8,2.8,1.7,2.8)],pinta(escamas(R,4),X[:2],.06),12);olho(p,(3.7,10.4,-12.4),(1.0,1.2,1.5),X[1:],giroY(-30),pup=1,fundo=NEG);de=len(p.Q);[p.tubo([(4.0,8.4+i*.9,-8.4),(6.4,9.2+1.7*i,-6.6),(8.2,9.0+2.4*i,-4.2)],[.9,.8,.05],lisa(X,.45),5,luz=True) for i in range(3)];p.placa([[V(1.6,11.0,-14.0),V(4.4,10.8,-11.4)],[V(2.0,11.8,-12.4),V(4.9,11.4,-9.8)]],escamas(R,4),.6,fora=(3,8,-12));dentes(p,[(1.2,6.0,-17.2),(2.4,6.0,-16),(3.3,6.2,-14.4)],1.0,.32);p.caixa((.9,7.6,-17.8),(.5,.5,.5),lisa(NEG,.05));vira(p,de)
    p.em('queixo');lombo(p,[(-8.6,4.6,3.4,1.4),(-13,4.3,3.9,1.2),(-16.6,4.3,2.6,.9),(-17.8,4.4,1.4,.6)],lisa(X,.4),9);p.em('braco_esquerdo');de=len(p.Q)
    for o,z,d in(('braco_esquerdo',-6,-1),('perna_esquerda',6,1)):
        p.em(o);p.tubo([(3.6,7.6,z),(7.6,7.8,z+d*1.4),(9.0,4.0,z+d*.4),(9.2,1.4,z-.6)],[1.9,1.6,1.25,1.2],pinta(escamas(R,4),X[:2],.12),7);bola(p,(9.3,1.0,-1.0+z),(1.7,.9,1.9),escamas(R,3),8,4)
        for a in(-50,-18,14,46):s,c=sin(radians(a)),-cos(radians(a));p.tubo([(9.3+s*1.2,.9,z-1.0+c*1.4),(9.3+s*2.8,.9,z-1.0+c*3.0),(9.3+s*3.6,.3,z-1.0+c*4.0)],[.62,.5,.05],escamas(R,3),4,ponta=False);bola(p,(9.3+s*2.9,.75,z-1.0+c*3.1),.55,lisa(X,.5),5,3,luz=True)
    vira(p,de)
    for i,(a,b,r0,r1) in enumerate(((9,17.6,3.1,2.5),(17,25.6,2.5,1.7),(25,33.4,1.7,.1))):p.em('cauda%d'%i);p.tubo([(0,6.8,a-.5),(0,6.6,(a+b)/2),(0,6.6,b)],[r0,(r0+r1)/2+.15,r1],pinta(escamas(R,4),X[:2],.10),9);[ferrao_(p,(0,6.4+(r0+r1)/2,a+1+j*2.8),(0,1,.8),2.8-.6*i,.7-.1*i,kx,5,True) for j in range(3)]
    p.tubo([(0,6.6,30),(0,7.4,33),(0,9.6,35)],[1.3,1.0,.05],kx,6,luz=True)
def rastejante(p,E=None):
    R=rampa('0c1430 18244c 2c3c70 4c649c 8098c8');K=[brilhante(rampa('2c78a8 70d0f0 c8f4ff ffffff')),brilhante(rampa('6c40b0 b888e8 e8d0ff ffffff'))];q=rocha(R);v=veios(R,rampa('1c9cb8 60e8ff d8ffff'),.45);p.em('corpo')
    for z,w,y,h in((-3.4,4.6,9.4,3.8),(2.4,5.8,10.0,4.8),(8.4,5.6,10.2,4.8),(13.8,4.0,9.6,3.6),(17.6,2.2,9.0,2.2)):pedra(p,(0,y,z),(w,h,3.9 if z<16 else 2.4),v if w>5 else q,am=.16,k=10,m=6)
    drusa(p,[((0,13.6,2),(0,1,.35),14,2.0),((-2.6,13.0,4.6),(-.35,1,.45),12,1.7),((2.8,13.0,5),(.4,1,.5),11.6,1.7),((-3.8,12.0,-.6),(-.7,1,.1),8,1.4),((4,12,-.4),(.7,1,.1),8.6,1.4),((0,13.0,9),(.05,1,.7),10,1.6),((-3.2,12,10),(-.6,1,.7),7.4,1.3),((3.4,12,10.4),(.6,1,.7),7.6,1.3),((0,11.4,15),(0,1,1.1),6.4,1.2),((1.4,12.8,-3),(.2,1,-.3),6,1.2),((-1.8,12.6,-3),(-.3,1,-.2),5,1.1)],K);p.em('cabeca');pedra(p,(0,9.2,-8.6),(4.3,3.7,4.8),q,am=.14,k=9,m=6)
    for x,y,t in((1.0,10.6,1.0),(2.5,10.2,.8),(1.7,11.8,.6),(3.4,9.0,.55)):olho(p,(x,y,-13.3+.55*x),(t,t,.7),rampa('58e8ff e8ffff'),giroY(-16*x/2),fundo=NEG)
    de=len(p.Q);p.tubo([(1.8,6.8,-11.6),(2.8,5.0,-14.0),(1.2,3.0,-15.4)],[1.3,1.0,.05],K[1],6,luz=True);drusa(p,[((2.4,12.0,-8.4),(.5,1,-.1),4.6,.95)],K);vira(p,de);de=len(p.Q)
    for o,z,d in(('braco_esquerdo',-4.5,-1),('perna_esquerda',6,1)):
        p.em(o)
        for j,dz in enumerate((-1.2,1.4)):p.tubo([(4.2,10,z+dz*.4),(8.6,14.2,z+dz+d*.4)],[1.5,1.3],q,6);p.tubo([(8.4,14.4,z+dz+d*.4),(12.0,13.4,z+dz*1.4+d),(14.8,-.4,z+dz*1.6+d*1.4)],[1.35,1.5,.05],K[(j+(d>0))%2],6,luz=True);pedra(p,(8.6,14.2,z+dz+d*.4),(1.6,1.5,1.6),q,k=6,m=3)
    vira(p,de)
def arraia(p,E=None):
    R=rampa('100a24 1e1440 342464 503c90 7c64c0');B=rampa('3c2c68 6c54a4 a48cd8');X=rampa('6828d8 b880ff ecd8ff ffffff');m=pinta(couro_(R,False),X[1:],.05);p.em('corpo');lombo(p,[(-11.6,14.0,3.6,1.6),(-7,14.6,5.4,2.7),(-1,14.8,5.4,3.1),(5,14.6,4.2,2.5),(9.8,14.1,2.0,1.4)],ventre(m,lisa(B,.5),.2),14);[ferrao_(p,(0,17.2-.05*(i-2)**2,-6+2.8*i),(0,1,.8),2.4-.2*i,.6,brilhante(X),4,True) for i in range(5)]
    p.em('cabeca');lombo(p,[(-9.4,14.1,4.8,1.9),(-12.6,14.0,5.4,1.8),(-15.2,13.8,4.6,1.3)],ventre(m,lisa(B,.5),.2),12);de=len(p.Q);p.placa([[V(2.0,14.6,-14.4),V(5.0,14.4,-13.0)],[V(3.4,14.0,-18.0),V(5.8,13.9,-16.6)],[V(4.0,13.0,-20.8),V(4.6,13.0,-20.6)]],m,.7,avesso=lisa(B,.5),beira=lisa(R,.8),fora=(4,10,-16));bola(p,(4.6,15.6,-11.6),(1.2,1.1,1.5),m,7,4);p.caixa((5.6,15.7,-11.9),(.5,1.0,1.3),lisa(X,.7),luz=True);vira(p,de);de=len(p.Q)
    def asa_(o,A):
        p.em(o);G=[[V(x,yf+.1,z) for x,(zf,zt,yf) in A for z in(zf+(zt-zf)*t,)] for t in(0,.12,.4,.75,1.)]
        for g,t in zip(G,(0,.12,.4,.75,1.)):
            for i,q in enumerate(g):q[1]+=(1.0*sin(pi*min(1,t*1.4)**.7)*max(0,1-t))*(1-i/len(g)*.5)
        p.placa(G,m,.7,avesso=lisa(B,.5),beira=lisa(X,.5),fora=(np.mean([a[0] for a in A]),4,0))
    asa_('asa_e',[(4.4,(-9.6,8.8,14.4)),(8,(-9.4,9.8,14.7)),(11.6,(-8.4,8.6,14.8)),(15.2,(-6.8,6.0,14.6))]);asa_('ponta_e',[(14.8,(-6.9,6.1,14.6)),(19.4,(-4.6,4.4,14.5)),(23.8,(-1.4,4.0,14.3)),(28.2,(3.4,4.6,14.0))]);bola(p,(27.6,14.1,3.8),(1.5,.9,1.5),lisa(X,.6),7,4,luz=True)
    for x,z in((8,-2),(12,1.6),(9.6,4.6)):p.em('asa_e');bola(p,(x,15.6-.05*x,z),(.9,.4,.9),lisa(X,.7),6,3,luz=True)
    p.em('perna_esquerda');p.tubo([(1.8,12.6,3.6),(2.4,10.4,4.4),(2.6,8,6.0)],[.8,.6,.06],m,5);vira(p,de);p.em('rabo');p.tubo([(0,14.1,8.6),(0,14.4,14),(.6,14.6,20),(0,14.2,27)],[1.5,1.0,.65,.45],m,7);p.tubo([(0,14.2,26),(0,14.8,28),(0,15.0,31.4)],[1.0,1.7,.05],brilhante(X),6,luz=True);[ferrao_(p,(0,15.2-.05*i,12+3.4*i),(0,1,1),1.6,.4,brilhante(X),4,True) for i in range(4)]
def mariposa(p,E=None):
    R=rampa('6c6878 a09cb0 d0ccdc f4f0fa ffffff');A=rampa('241c50 3c3080 5c50b4 8c84dc c8c4ff');X=rampa('d0a020 ffe068 fffbd0');p.em('corpo');lombo(p,[(-5.8,16.6,2.8,2.8),(-2,16.8,4.0,3.9),(2,16.0,3.4,3.3),(4,15.8,2.8,2.8)],pelo(R),12);[p.tubo([(0,16.0-.18*i,4+i*2.2),(0,15.8-.18*i,5+i*2.2),(0,15.6-.18*i,6.6+i*2.2)],[2.4-.3*i,2.7-.34*i,2.1-.3*i],pelo(R if i%2 else A[1:]),9) for i in range(4)]
    pelagem(p,[((3.0*sin(a),17+2.8*cos(a),-3.4),(sin(a),cos(a),-.35)) for a in np.linspace(-2.2,2.2,9)],1.0,pelo(R),2.4,.1);p.em('cabeca');bola(p,(0,17.0,-7.6),(3.0,2.8,2.8),pelo(R),10,6);de=len(p.Q);bola(p,(2.3,17.6,-9.0),(1.3,1.5,1.2),lisa(NEG,.25),8,5);p.caixa((2.6,18.1,-10.1),(.6,.6,.4),lisa(rampa('c0a0ff ffffff'),.9),luz=True)
    L=curva([(1.0,19.4,-8.6),(2.6,22.2,-10.6),(4.8,24.0,-13.4)],4);p.tubo(L,[.3]*len(L),lisa(X,.4),4,ponta=False);[pluma(p,q,(s,.3,.5*s),2.4-.2*i,.6,pena_(X),lado=(0,1,-1)) for i,q in enumerate(L[1:]) for s in(1,-1)];vira(p,de)
    def asa(r,h,w): # desenho da asa: beirada escura, olho aceso e veios
        yy,xx=np.mgrid[0:h,0:w];k=.62-.3*yy/h+(ruido(r,h,w,2)-.5)*.2;k[:,::max(3,w//6)]-=.25;g=tons(A,np.clip(k,0,1));d=np.hypot((xx-w*.6)/w*1.1,(yy-h*.45)/h*1.1);g[d<.24]=A[0];g[d<.18]=X[0];g[d<.13]=X[1];g[d<.06]=A[0];m=(yy>h-3)|(yy<2);g[m]=A[0];g[(yy>h-5)&(yy<=h-3)&(xx%4<2)]=X[1];return g
    de=len(p.Q);p.em('asa_e');G=[[V(x,18.3+.25*sin(x*.4),zf+(zt-zf)*t) for x,zf,zt in((2.6,-3,5),(6.4,-7,8.6),(10.6,-9,12.6),(14.2,-9.2,15),(17.2,-8.6,13.6))] for t in(0,.33,.66,1)];p.placa(G,asa,.22,avesso=asa,beira=lisa(A,.1),fora=(8,0,2));p.em('ponta_e');G=[[V(x,18.2,zf+(zt-zf)*t) for x,zf,zt in((16.8,-8.8,3.0),(20.4,-10.4,1.8),(23.8,-11.4,-2.0),(26.4,-11.8,-9.0))] for t in(0,.5,1)];p.placa(G,asa,.22,avesso=asa,beira=lisa(A,.1),fora=(20,0,-4))
    p.em('perna_esquerda');[p.tubo([(1.2,14.0,z),(3.4,12.4,z-.6),(3.0,9.0,z-1.6*(1 if z<0 else -1))],[.5,.4,.05],lisa(A,.4),4,ponta=False) for z in(-3,-.6,1.8)];vira(p,de);p.em('rabo');[pluma(p,(x,15,11.6),(x*.2,-.1,1),5.6,1.8,pena_(R),lado=(0,1,0)) for x in(-1.2,0,1.2)]
def cogumelao(p,E=None):
    C=rampa('4c0844 7c1070 b0289c d85cc0 f4a0e0');T=rampa('8c8068 bcb094 e0d8bc f8f4e0');X=rampa('14907c 48e8c8 d8fff4');p.em('corpo');torso(p,[(20.4,4.2,4.2,2.2),(17,4.8,4.7,2.2),(12,5.4,5.2,2.2),(8,5.9,5.6,2.2),(5.6,4.4,4.2,2.2)],pinta(pena_(T),T[:2],.08),14);p.placa([anel(18.6,5.0,5.0,2,k=16),anel(17.2,6.4,6.4,2,k=16),anel(16.0,7.2,7.0,2,k=16)],pena_(T),.3,avesso=lisa(T,.3),beira=lisa(T,.9),fora=(0,20,0))
    olho(p,(2.1,13.8,-5.0),(1.5,1.7,.6),X[1:],giroY(-14),pup=1,fundo=NEG);p.placa([[V(x,11.0-.22*x*x+dy,-5.4+.1*x*x) for x in(-2,-1,0,1,2)] for dy in(0,-1.0)],lisa(NEG,.1),.35,fora=(0,11,0));de=len(p.Q);p.placa([[V(.8,16.1,-5.2),V(3.4,15.2,-4.6)],[V(.8,15.3,-5.5),V(3.4,14.4,-4.9)]],lisa(T,.2),.5,fora=(2,15,0));dentes(p,[(.8,10.6,-5.7)],.8,.28);vira(p,de)
    [p.tubo([(x,y,z),(x*1.35,y+2.0,z*1.2)],[.5,.42],lisa(T,.6),6) or bola(p,(x*1.4,y+2.3,z*1.25),(1.5,.9,1.5),lisa(C,.6),7,4) for x,y,z in((5.0,8.6,1.6),(-4.6,10.4,2.6),(-5.2,7.6,-1))]
    p.em('cabeca');m=pinta(couro_(C,False),C[-2:],.05,3);torso(p,[(32.6,.8,.8,2),(32.2,3.6,3.6,2),(30,7.4,7.4,2),(26.4,10.4,10.4,2),(22.6,11.6,11.6,2),(20.6,11.0,11.0,2)],m,18,False);torso(p,[(20.6,11.0,11.0,2),(22.0,7,7,2),(21.6,4,4,2)],pena_(T),18,False)
    for i,(a,y,r) in enumerate(((20,27.2,1.9),(75,24.6,1.6),(130,28.4,1.5),(190,25.4,2.1),(250,28.0,1.6),(310,24.4,1.7),(345,30.6,1.2),(100,30.4,1.2))):R0=np.interp(y,(20.6,22.6,26.4,30,32.2),(11,11.6,10.4,7.4,3.6));q=se(a,R0,R0,2,y=y);bola(p,q,(r,r*.8,r),lisa(X,.5 if i%2 else .75),7,4,luz=True)
    for a in range(0,360,36):q=se(a,10.8,10.8,2,y=20.8);p.tubo([q,q+V(0,-1.6-.6*(a%72>0),0)],[.4,.55],lisa(C,.7),5)
    p.em('braco_esquerdo');de=len(p.Q);p.tubo([(4.4,16.2,0),(7.0,13.6,0),(7.4,9.6,-.4)],[1.4,1.3,1.6],pena_(T),7);bola(p,(7.4,7.6,-.4),(2.1,2.2,2.1),m,8,5);p.em('perna_esquerda');p.tubo([(2.6,7.2,0),(2.7,3.4,0),(2.7,1.4,0)],[2.3,2.0,2.2],pena_(T),8);bola(p,(2.7,1.2,-.6),(2.4,1.3,2.8),pinta(pena_(T),T[:2],.15),9,4);vira(p,de)
def sentinela(p,E=None):
    R=rampa('3c2048 5c346c 805090 a874b4 d4a4dc');O=rampa('807848 b4ac74 dcd8a4 f8f6d0');X=rampa('8810d0 e058ff f8c0ff ffffff')
    def tj(r,h,w):
        k=np.zeros((h,w))+.55
        for y in range(h):
            l=y//5
            for x in range(w):k[y,x]=.08 if y%5==4 or (x+(l%2)*5)%10==9 else .82 if y%5==0 else .5+.25*((l*7+(x+(l%2)*5)//10*13)%5)/5
        return tons(R,np.clip(k+(r.rand(h,w)-.5)*.14,0,1))
    be=ouro(O,1);cap=aco(O,R[:3],True);p.em('corpo');torso(p,[(36,8.6,5.4,4),(31,9.0,5.6,4),(25,6.6,4.6,4),(20,5.6,4.2,4),(15.6,7.0,4.8,4)],tj,16)
    for f in(1,-1):p.placa([[V(x*8.8*w,y,-f*(5.7+.6*(1-x*x))) for x in(-1,-.5,0,.5,1)] for y,w in((36.4,.9),(33,1),(29.4,.62),(27.4,.05))],cap,.7,beira=be,fora=(0,32,0))
    p.caixa((0,27.0,-6.0),(4.2,4.2,1.2),be,giroZ(45));p.caixa((0,27.0,-6.5),(3.0,3.0,1.2),gema(X),giroZ(45),luz=True);p.folha([anel(22.0,6.4,4.9,4),anel(20.6,6.4,4.9,4)],be,(0,21,0));p.folha([anel(17.4,7.0,5.0,4),anel(15.8,7.4,5.2,4)],be,(0,16,0))
    for i,(x,h) in enumerate(((-5.6,8),(5.6,8),(0,10))):p.tubo([(x,36,3.4),(x,36+h*.7,3.8),(x,36+h,3.8)],[1.5,1.3,.05],tj if i<2 else cap,4)
    p.em('cabeca');torso(p,[(47,2.0,2.0,4,-3),(45.6,3.9,3.9,4,-3),(41,4.4,4.4,4,-3),(37.4,3.8,3.8,4,-3),(35,3.0,3.0,4,-3)],tj,12);p.placa([[V(x*4.7,y,-7.3-.6*(1-x*x)) for x in(-1,0,1)] for y in(44.8,42.8)],cap,.6,beira=be,fora=(0,43,0));p.placa([[V(x*3.4,y,-7.4-.5*(1-x*x)) for x in(-1,0,1)] for y in(39.4,37.4,35.8)],tj,.6,beira=be,fora=(0,38,0));p.caixa((0,41.0,-7.5),(6.4,1.9,.8),lisa(NEG,.1));olho(p,(1.6,41.0,-7.8),(1.7,.9,.7),X[1:]);p.tubo([(0,46,-3),(0,50,-2.6),(0,53,-2)],[1.0,.9,.05],brilhante(X),5,luz=True)
    p.em('braco_esquerdo');de=len(p.Q);torso(p,[(37.4,2.6,2.8,4),(36,4.6,4.4,4),(32,4.9,4.7,4),(30,3.6,3.6,4)],cap,12,cx=13);p.folha([anel(31.4,5.0,4.8,4,cx=13),anel(30,4.8,4.6,4,cx=13)],be,(13,31,0));torso(p,[(30.4,2.8,2.8,4),(24,2.6,2.6,4),(20,2.9,2.9,4)],tj,10,cx=13);torso(p,[(21,3.4,3.6,4),(19,4.4,4.5,4),(12,4.5,4.6,4),(9.2,3.6,3.9,4)],tj,12,cx=13.2);p.folha([anel(20.4,4.5,4.6,4,cx=13.2),anel(18.8,4.7,4.8,4,cx=13.2)],be,(13.2,19,0));p.caixa((17.6,15,0),(.9,2.4,2.4),gema(X),giroX(45),luz=True);ferrao_(p,(14.8,37,0),(.5,1,0),4.6,1.1,brilhante(X),5,True)
    p.em('perna_esquerda');torso(p,[(16.6,3.0,3.4,4),(10,3.2,3.4,4),(8,3.7,3.9,4),(2.4,3.8,4.1,4),(0,4.0,4.4,4)],tj,12,cx=4.5);p.placa([[V(4.5+x*3.0,y,-4.2-.6*(1-x*x)-e) for x in(-1,0,1)] for y,e in((10.4,-.3),(8.4,.4),(6.0,-.1))],cap,.6,beira=be,fora=(4.5,8,0));p.folha([anel(2.0,4.3,4.6,4,cx=4.5),anel(.4,4.4,4.8,4,cx=4.5)],be,(4.5,1,0));vira(p,de)
def yeti(p,E=None):
    F=rampa('8c9cb4 b8c8dc dce8f4 f8fcff ffffff');S=rampa('2c4460 446890 6c94bc 9cc0dc');m=pelo(F);g=corno(NEG+24,3);p.em('corpo');torso(p,[(38.6,5.4,4.6,2.4),(36,8.6,6.0,2.4),(31,9.6,6.6,2.4),(24,8.0,5.8,2.4),(18,7.0,5.4,2.4),(14,6.6,5.2,2.4)],m,16)
    p.placa([[V(x*5.2*w,y,-6.3-.9*(1-x*x)) for x in np.linspace(-1,1,7)] for y,w in((35,.9),(31.6,1),(28,.8),(24.4,.6),(20,.4))],lisa(S,.6),.35,avesso=lisa(S,.2),beira=m,fora=(0,28,0));de=len(p.Q)
    pelagem(p,[((x,y,-6.0+.05*x*x),(x*.12,-1,-.4)) for y in(36.4,18.6,16) for x in(1.4,4.2,6.6)]+[((7.6,y,z),(1,-.9,.1)) for y in(33,28,23) for z in(-3,2)]+[((x,y,5.4),(x*.1,-1,.6)) for y in(37,31.6,26,20.4) for x in(1.6,5.0)],1.5,m,3.8,.2);vira(p,de);drusa(p,[((x,36.6-.3*abs(x),4.0),(x*.1,1,.7),7-.6*abs(x),1.2) for x in(-5,-2.4,0,2.4,5)],[brilhante(rampa('3088c0 78d0f0 d0f4ff ffffff'))],False)
    p.em('cabeca');bola(p,(0,37.4,-7.4),(5.2,5.8,5.2),m,12,7);p.placa([[V(x*3.7*w,y,-12.0-1.0*(1-x*x)*q) for x in np.linspace(-1,1,7)] for y,w,q in((40.4,.8,.6),(38.4,1.05,.9),(35.8,1.0,1.4),(33.4,.8,1.1),(31.8,.5,.2))],lisa(S,.7),.5,beira=m,fora=(0,36,-4));olho(p,(1.75,38.0,-13.2),(1.2,.9,.5),rampa('ffd840 fff8c0'),pup=1,fundo=NEG);p.placa([[V(x*2.5,y,-13.7-.4*(1-x*x)) for x in(-1,0,1)] for y in(35.2,33.0)],lisa(rampa('2c0810 5c1420'),.4),.3,fora=(0,34,0));de=len(p.Q);dentes(p,[(1.8,33.2,-14.0)],2.0,.42,baixo=False);dentes(p,[(.6,35.2,-14.2),(1.4,35.2,-14.0)],.9,.3);p.placa([[V(.4,39.8,-13.2),V(3.8,40.2,-12.0)],[V(.4,39.0,-13.7),V(4.0,39.0,-12.5)]],m,.8,beira=m,fora=(2,38,-8))
    L=curva([(4.0,40.4,-7),(8.0,41.6,-7.4),(9.6,45.6,-9.0),(8.0,49.0,-10.4)],4);p.tubo(L,[1.7*(1-(i/len(L))**1.3)+.05 for i in range(len(L))],corno(NEG+22,4,rampa('78d0f0 d0f4ff')),7);pelagem(p,[((4.2,35.6-1.4*i,-9.4+.6*i),(.9,-1,-.2)) for i in range(4)]+[((1.4+1.2*i,31.6+.5*i,-11.0+.6*i),(.1,-1,-.3)) for i in range(3)]+[((1.4,42.6,-9.4),(.2,.6,-1))],1.25,m,3.4,.2);vira(p,de)
    p.em('braco_esquerdo');de=len(p.Q);p.tubo([(8.4,34.6,0),(12.0,31.4,.2),(12.6,24,.4),(12.4,17.4,-.6),(12.4,12.4,-1.4)],[4.0,4.2,3.4,3.3,2.8],m,9);pelagem(p,[((12.4+3.0*sin(a),y,3.0*cos(a)),(sin(a),-1.1,cos(a))) for y in(30,24.6,19) for a in(.3,1.5,2.7,-.9)],1.5,m,4.0,.2);bola(p,(12.4,10.4,-1.8),(2.9,2.7,2.9),lisa(S,.55),9,5)
    for z in(-3.6,-1.8,0):p.tubo([(12.8,9.6,z),(13.2,7.6,z-.5),(12.6,5.8,z-.7)],[1.0,.85,.6],lisa(S,.5),6);p.tubo([(12.6,6.0,z-.7),(12.0,4.0,z-1.3)],[.6,.05],g,4,ponta=False)
    p.tubo([(10.2,10.4,-3.4),(9.2,8.2,-4.0)],[.95,.6],lisa(S,.5),6);p.em('perna_esquerda');p.tubo([(4.2,16,0),(4.8,10,-.4),(4.6,3.4,0)],[3.8,3.6,3.0],m,9);pelagem(p,[((4.6+2.8*sin(a),5.4,2.8*cos(a)),(sin(a),-1,cos(a))) for a in np.linspace(0,5.4,7)],1.4,m,3.2,.2);pata_(p,(4.7,1.5,-1.2),(2.9,1.5,4.0),lisa(S,.5),g);vira(p,de)
# ---------- filhote de dragão e o dragão alado ----------
DRAG=dict(R=rampa('1a1040 2c1c68 483498 7058c8 a894f0'),B=rampa('7c2068 b84090 e87cc0 ffc0e4'),M=rampa('58106c 8c2098 c850c0 f498e4'),X=rampa('ff60a8 ffc0dc ffffff'),C=MARF)
def asa_drag(p,oa,op,A,PT,L,D):
    """asa de couro em dois ossos: braço com três dedos e a pele esticada entre eles. A: ombro, cotovelo, punho; PT: pontas dos dedos"""
    R,M,C=D['R'],D['M'],D['C'];pe=pele_asa(M);s,c,w=map(lambda q:V(*q),A);PT=[V(*q) for q in PT];p.em(oa);p.tubo([s,c],[L*1.2,L],escamas(R,4),6);p.tubo([c,w],[L,L*.8],escamas(R,4),6);G=[[s,c,w],[s+(PT[-1]-s)*.45+V(0,-.2,0),(c+PT[-1])/2+V(0,.3,0),w*.45+PT[-1]*.55],[s+V(0,-.2,(PT[-1][2]-s[2])*.8),PT[-1]*.75+s*.25,PT[-1]]];p.placa(G,pe,.18,avesso=pe,beira=lisa(M,.2),fora=(s+w)/2+V(0,-9,0));p.tubo([w,PT[-1]],[L*.6,.08],corno(R,4),5)
    p.em(op);[p.tubo([w,w*.5+q*.5+V(0,.6,0),q],[L*.75,L*.5,.06],corno(R,4,D['X']),5) for q in PT[:-1]];ferrao_(p,w,(.1,.5,-1),L*3.2,L*.55,corno(C,3),5);F=[]
    for a,b in zip(PT,PT[1:]):F+=[a,(a+b)/2*.84+w*.16]
    F.append(PT[-1]);p.placa([[w*(1-q)+f*q for f in F] for q in(.03,.5,.97)],pe,.18,avesso=pe,beira=lisa(M,.2),fora=w+V(3,-12,4))
def cabeca_drag(p,D,c,s,oj,abre=0.):
    """cabeça de dragão centrada em c, tamanho s; oj é o osso do queixo"""
    R,B,X=D['R'],D['B'],D['X'];c=V(*c);T=lambda *q:c+V(*q)*s;es=escamas(R,4);o0=p.o;lombo(p,[(c[2]+3.0*s,c[1]+.2*s,2.6*s,2.6*s),(c[2]+.4*s,c[1]+.5*s,3.4*s,3.2*s),(c[2]-2.8*s,c[1]+.2*s,3.0*s,2.5*s,2.8),(c[2]-5.4*s,c[1]-.6*s,2.1*s,1.6*s,2.8),(c[2]-8.4*s,c[1]-.8*s,1.9*s,1.4*s,2.8),(c[2]-10*s,c[1]-.9*s,1.3*s,.9*s,2.8)],es,12);olho(p,T(2.75,1.2,-2.7),(1.3*s,1.0*s,1.1*s),X,giroY(-28)@giroZ(14),pup=1,fundo=NEG);de=len(p.Q)
    p.placa([[T(1.0,2.4,-4.4),T(3.6,2.6,-2.0)],[T(1.4,3.3,-3.0),T(4.2,3.4,-.6)]],es,.6*s,beira=lisa(R,.8),fora=T(2,0,-2));p.caixa(T(1.0,.4,-9.4),(.7*s,.6*s,.6*s),lisa(NEG,.05));L=curva([T(1.9,2.6,.6),T(3.0,5.4,2.4),T(3.0,8.2,5.6)],4);p.tubo(L,[1.05*s*(1-(i/len(L))**1.2)+.05 for i in range(len(L))],corno(D['C'],3),7);[ferrao_(p,T(3.0,.2-1.1*i,1.0+.5*i),(1,.35-.4*i,.8),(3.4-.6*i)*s,.6*s,corno(D['C'],3),5) for i in range(3)];dentes(p,[T(1.4,-1.9,-8.8-0*i) if i==0 else T(1.6,-1.9,-7.2+1.4*(i-1)) for i in range(4)],1.2*s,.3*s)
    p.placa([[T(3.0,1.4,.6),T(3.0,-1.6,1.2)],[T(6.4,3.4,2.6),T(6.0,-2.4,3.0)]],pele_asa(D['M']),.18,avesso=pele_asa(D['M']),beira=lisa(R,.6),fora=T(3,0,-9));vira(p,de);[ferrao_(p,T(0,2.6-.3*abs(i-1),-3+1.9*i),(0,1,.8),1.8*s,.5*s,corno(D['C'],3),4) for i in range(4)]
    p.em(oj);lombo(p,[(c[2]+.6*s,c[1]-2.0*s,2.6*s,1.3*s),(c[2]-4.4*s,c[1]-2.6*s,1.9*s,.9*s),(c[2]-8.2*s,c[1]-2.6*s,1.4*s,.7*s),(c[2]-9.4*s,c[1]-2.5*s,.8*s,.5*s)],lisa(B,.4),8);de=len(p.Q);dentes(p,[T(1.1,-2.2,-8.0),T(1.3,-2.2,-6.4)],.9*s,.26*s,baixo=False);vira(p,de);p.em(o0)
def pet_dragao(p,D=DRAG):
    R,B,M,X=D['R'],D['B'],D['M'],D['X'];es=escamas(R,4);m=ventre(es,listra(lisa(B,.5),B[:2],5,1),.17);p.em('corpo');lombo(p,[(-5.8,16.4,2.6,2.8),(-3.2,15.2,4.2,4.4),(1,14.2,4.4,4.6),(4.4,13.4,3.4,3.6),(6.6,12.8,2.2,2.4)],m,12);p.tubo([(0,16.0,-3.6),(0,18.8,-5.4)],[3.0,2.6],es,8);[ferrao_(p,(0,19.0-.55*i,-3+2.0*i),(0,1,.6),2.2,.6,corno(D['C'],3),4) for i in range(5)];p.em('cabeca');cabeca_drag(p,D,(0,19.8,-7.4),1.0,'cabeca');de=len(p.Q)
    asa_drag(p,'asa_e','ponta_e',((3.0,17.4,-1),(8,19.4,-2.2),(13.4,17.6,-1)),((23,17.6,-2.6),(21.4,17.2,3),(18.2,17.0,7.0),(12.6,16.8,8.6)),.85,D);p.em('perna_esquerda');p.tubo([(2.6,12.4,3),(3.8,9.8,1.6),(3.2,7.0,3.4),(3.2,5.4,2.4)],[2.1,1.9,1.1,1.0],es,7);garras_(p,(3.2,5.4,1.6),corno(D['C'],3),.36,1.6,3,2.0);p.tubo([(2.8,13.4,-3.4),(3.6,11.4,-4.4),(3.0,9.8,-6.0)],[1.1,.8,.55],es,6);garras_(p,(3.0,9.8,-6.0),corno(D['C'],3),.26,1.0,3,1.2);vira(p,de)
    p.em('rabo');p.tubo([(0,12.8,5.4),(0,12.0,11),(0,12.4,17),(0,13.6,22)],[2.3,1.6,1.0,.5],m,9);[ferrao_(p,(0,14.6-.35*i,7+2.6*i),(0,1,1),1.8-.15*i,.5,corno(D['C'],3),4) for i in range(5)];p.placa([[V(0,14.6,20.6),V(0,12.6,20.6)],[V(0,17.4,24),V(0,11.0,24)],[V(0,14.4,28),V(0,13.6,28)]],pele_asa(M),.4,avesso=pele_asa(M),beira=lisa(X,.4),fora=(-9,14,24))
    if any(o=='coleira' for o in p.ossos):coleira(p,(0,16.8,-4.6),3.4,(0,13.6,-6.2),giroX(50))
def dragao_alado(p,D=DRAG):
    R,B,M,X=D['R'],D['B'],D['M'],D['X'];es=pinta(escamas(R,5),X[:1],.015);m=ventre(es,listra(lisa(B,.45),B[:2],7,1),.17);p.em('corpo');lombo(p,[(-15,25,4.8,5.0),(-10,23.4,7.8,8.0),(-3,22.0,8.4,8.6),(5,21.8,7.4,7.6),(12,22.4,6.4,6.6),(18.6,23,4.2,4.4)],m,16);[ferrao_(p,(0,30.6-.02*(i-2)**2*4,7+2.8*i),(0,1,.7),3.4,.95,corno(D['C'],3),5) for i in range(4)];ferrao_(p,(0,31.2,-12.4),(0,1,.6),3.4,.95,corno(D['C'],3),5)
    p.em('sela');G=[[V(sin(a)*8.9,22.2+cos(a)*9.0,z) for z in(-10.4,-3,5.0)] for a in np.linspace(-1.9,1.9,15)];p.placa(G,pano(rampa('38080c 641018 981c28 cc4448'),'flor',DOU[3]),.35,avesso=lisa(COURO,.2),beira=ouro(DOU,1),fora=(0,18,0));p.placa([[V(x*4.6,31.8+2.6*zz*zz*(1 if zz>0 else .8)-.6*x*x,-3+zz*6) for x in np.linspace(-1,1,7)] for zz in(-1,-.6,0,.6,1)],couro_(COURO),1.2,beira=couro_(COURO*.7,False),fora=(0,24,0));p.tubo([(0,33.4,-8.6),(0,36.2,-9.4)],[1.1,.8],couro_(COURO*.8,False),7);bola(p,(0,36.6,-9.4),1.1,ouro(DOU,1),7,4);p.tubo([V(sin(a)*8.8,22.0+cos(a)*8.9,-7) for a in np.linspace(-pi,pi,17)],[.7]*17,couro_(COURO*.75,False),5,ponta=False);de=len(p.Q);p.placa([[V(9.4,28,z) for z in(-3.6,-2.2)],[V(9.6,19,z) for z in(-3.6,-2.2)]],couro_(COURO*.8,False),.3,fora=(0,22,0));p.tubo([V(9.7,17+1.8*sin(a),-2.9+1.8*cos(a)) for a in np.linspace(0,2*pi,9)],[.4]*9,ouro(DOU,1),5,ponta=False);vira(p,de)
    p.em('pescoco');p.tubo([(0,26,-11.6),(0,31.4,-15.4),(0,37,-20),(0,42,-24.8)],[5.2,4.3,3.7,3.3],m,12);[ferrao_(p,(0,31.4+3.0*i,-12.4-2.9*i),(0,1,.9),3.6,.9,corno(D['C'],3),5) for i in range(4)];p.em('cabeca');cabeca_drag(p,D,(0,42.8,-28.0),1.62,'queixo');de=len(p.Q)
    asa_drag(p,'asa_e','ponta_e',((7.0,28.4,-6),(18,33.0,-9),(32,28.4,-6)),((55.0,28.4,-9.4),(51.6,27.8,4),(44,27.4,12.6),(31.0,27.0,16.6)),1.7,D)
    for o,z,x in(('perna_esquerda',10,6),('braco_e',-9,6.6)):
        p.em(o);f=o[0]=='p';p.tubo([(x-.4,20,z),(x+1.4,14.8,z-1.4 if f else z+.8),(x+.8,8.6,z+2.4 if f else z+1.0),(x+.8,2.4,z-.2 if f else z-1.2)],[4.4,4.0,2.4,2.2] if f else [3.6,3.0,2.2,2.0],es,9);pata_(p,(x+.8,1.6,z-2.0),(2.7,1.6,3.6),escamas(R,4),corno(D['C'],3));ferrao_(p,(x+3.0,14,z),(1,.6,.7),2.8,.8,corno(D['C'],3),5)
    vira(p,de);p.em('rabo');p.tubo([(0,23.4,16.4),(0,22.4,28),(0,21.6,40),(0,22.6,52),(0,24.6,62)],[4.6,3.6,2.5,1.5,.6],m,11);[ferrao_(p,(0,27.0-.55*i,20+5.0*i),(0,1,1),3.4-.3*i,.95-.07*i,corno(D['C'],3),5) for i in range(8)];p.placa([[V(0,26.4,58),V(0,22.4,58)],[V(0,31,64),V(0,18.8,64)],[V(0,26,70),V(0,25,70)]],pele_asa(M),.5,avesso=pele_asa(M),beira=lisa(X,.4),fora=(-9,25,64))
def mimico(p,E=None):
    W=rampa('2c180a 4c2c14 744824 9c683a c49458');X=rampa('58a018 a8f040 f0ffb0');C=rampa('6c0c30 a82050 e05888 ff9cbc');F=aco(FER,None,True,5);w=madeira_(W);O=ouro(DOU,1);p.em('corpo');torso(p,[(18.6,8.4,8.4,9),(12,8.3,8.3,9),(6.2,8.0,8.0,9)],w,16,False);torso(p,[(18.6,8.4,8.4,9),(17.4,6.8,6.8,9),(12.4,6.4,6.4,9),(12.2,.2,.2,9)],lisa(C,.25),16,False);torso(p,[(6.2,8.0,8.0,9),(6.0,.2,.2,9)],lisa(W,.1),16,False)
    for y in(17.6,8.0):p.folha([anel(y+.9,8.75,8.75,9),anel(y-.9,8.7,8.7,9)],F,(0,y,0));p.folha([anel(y+.9,8.75,8.75,9),anel(y+.9,8.2,8.2,9)],F,(0,y-3,0));p.folha([anel(y-.9,8.7,8.7,9),anel(y-.9,8.0,8.0,9)],F,(0,y+3,0))
    de=len(p.Q);[p.placa([[V(8.1*sx if ax else 6.6*sx,y,(8.95) if ax else 8.1) for sx in()]],F) for ax in()];p.caixa((8.3,12.6,-8.3),(1.5,13,1.5),F);p.caixa((8.3,12.6,8.3),(1.5,13,1.5),F);vira(p,de)
    for a in range(-170,190,20):q=se(a,7.9,7.9,9,y=18.6);h=3.4 if a%40==10 else 2.4;p.tubo([q,q+V(-q[0]*.04,h*.6,-q[2]*.04),q+V(-q[0]*.10,h,-q[2]*.10)],[.85,.65,.05],osso_(),5,ponta=False)
    olho(p,(4.6,12.8,-8.5),(2.6,1.7,.7),X[:2],giroZ(16),pup=1,fundo=NEG);p.caixa((0,8.0,-8.9),(3.0,3.6,.9),O);p.caixa((0,7.8,-9.3),(.9,1.6,.4),lisa(NEG,.05));[p.tubo([(x,17,-8.6),(x+.2,14.4,-8.9),(x,12.2,-8.7)],[.35,.4,.1],lisa(X,.6),5,luz=True) for x in(-6.6,1.6)]
    p.em('lingua');p.placa([[V(x*2.1*w_,y-.3*(1-abs(x)),z) for x in(-1,-.5,0,.5,1)] for y,z,w_ in((21.2,-2,1.1),(21.8,-7,1.15),(20.4,-10.6,1.1),(17.0,-12.2,1.0),(14.0,-12.0,.75),(12.2,-11.4,.2))],pinta(lisa(C,.6),C[-2:],.12),.7,avesso=lisa(C,.4),beira=lisa(C,.5),fora=(0,14,-4))
    p.em('tampa');K=np.linspace(-1.5,1.5,9);G=[[V(x,21.6+5.6*cos(a)**.8 if cos(a)>0 else 21.6,-.4+8.5*sin(a)) for x in np.linspace(-8.5,8.5,5)] for a in K];p.placa(G,madeira_(W) if 0 else (lambda r,h,w_:np.asarray(w(r,w_,h)).swapaxes(0,1)),.8,avesso=lisa(C,.3),beira=F,fora=(0,20,-.4))
    for x in(-7.7,0,7.7):p.placa([[V(x+d,21.7+6.1*max(0,cos(a))**.8,-.4+8.95*sin(a)) for d in(-.95,.95)] for a in K],F if x else ouro(DOU),.5,fora=(x,20,-.4))
    for sx in(-1,1):p.folha([[V(sx*8.5,21.6+5.6*max(0,cos(a))**.8,-.4+8.5*sin(a)) for a in K],[V(sx*8.5,21.6,-.4+8.5*sin(a)) for a in K]],w,(0,22,0))
    p.caixa((0,22.4,-9.2),(3.0,3.4,1.0),O);p.caixa((0,22.0,-9.6),(1.2,1.2,.6),gema(X),giroZ(45),luz=True);[p.tubo([(x,21.4,-8.3+.35*(abs(x)>7)*2),(x*.98,19.2,-8.2),(x*.94,21.4-(3.6 if i%2 else 2.6),-7.6)],[.85,.6,.05],osso_(),5,ponta=False) for i,x in enumerate(np.linspace(-7.4,7.4,8))];de=len(p.Q);[p.tubo([(8.0,21.4,z),(7.7,18.8,z)],[.8,.05],osso_(),5,ponta=False) for z in(-5.4,-2.4,.6)];L=curva([(5.4,26.0,-3.6),(7.4,29.2,-4.4),(6.6,32.6,-6.6)],4);p.tubo(L,[1.3*(1-i/len(L))+.05 for i in range(len(L))],corno(X*V(.8,.8,.7),3,X),6);vira(p,de)
    p.em('braco_esquerdo');de=len(p.Q);p.tubo([(8.0,16.4,0),(10.2,14,.4),(10.0,9.6,.6),(9.8,6.2,0)],[1.5,1.7,1.35,1.5],w,7);p.folha([anel(8.2,1.9,1.9,2,cx=9.9,cz=.3,k=10),anel(5.6,2.1,2.1,2,cx=9.8,k=10)],F,(9.9,7,.2));bola(p,(9.8,5.2,-.2),(1.8,1.5,1.8),lisa(C,.5),8,4);[p.tubo([(9.8+x,4.6,z),(10+x*1.5,3.0,z*1.5-.6),(9.6+x*1.1,1.2,z*1.4-1.2)],[.75,.6,.05],osso_(),5,ponta=False) for x,z in((-1.0,-1),(0,-1.5),(1.0,-1),(0,1.1))]
    p.em('perna_esquerda');p.tubo([(4,8,-.4),(4.2,4,-.6),(4,2,-.4)],[2.2,1.8,2.0],w,8);lombo(p,[(-4.4,1.0,1.6,.9),(-2,1.5,2.5,1.5),(1.6,1.5,2.3,1.5),(2.8,1.2,1.5,1.0)],F,8,cx=4);garras_(p,(4,1.0,-3.6),osso_(),.5,1.7,3,2.8);vira(p,de)
# ---------- os de forma humana: vestem as armaduras de trajes.py por cima do próprio corpo ----------
OSSO=dict(head='cabeca',body='corpo',leftArm='braco_esquerdo',rightArm='braco_direito',leftLeg='perna_esquerda',rightLeg='perna_direita');_capa0=_G['capa'];_tem=[False]
def _capa1(p,*a,**k):
    o=p.o
    if _tem[0]:p.em('capa')
    _capa0(p,*a,**k);p.em(o)
_G['capa']=_capa1
def junta(p,q,T=None):
    """traz para o monstro as peças de outra escultura, trocando os nomes dos ossos; T muda a medida de cada osso: (escala, soma)"""
    k=len(p.T);p.T+=q.T
    for o,P,t,U,n,l in q.Q:
        o=OSSO.get(o,o)
        if T and o in T:e,d=T[o];P=P*V(*e)+V(*d);n=nz(n/V(*e))
        p.Q.append((o,P,t+k,U,n,l))
def veste(p,E,kit,n,sem='',T=None,pecas='elmo peitoral calcas botas'):
    _tem[0]='capa' in p.ossos
    for t in pecas.split():
        if t not in sem.split():junta(p,(FAMILIA[kit] if kit in FAMILIA else PEC)[t](E,n,'mob'+sem+kit),T)
    _tem[0]=False
def vazio_(p,cor,olhos=((1.7,27.7),),t=(1.7,.9),R=0,fundo=NEG,T=None):
    """cabeça de sombra com os olhos acesos"""
    q=Peca('vz'+str(len(p.Q)));q.em('head').caixa((0,27.6,.2),(7.4,7.0,7.2),lisa(fundo,.12));de=len(q.Q)
    for x,y in olhos:q.caixa((x,y,-3.75),(*t,.5),lisa(cor,.45),giroZ(R),luz=True)
    q.espelha(de);junta(p,q,T)
def corpo_h(p,M,T=None,maos=None):
    """o corpo por baixo da roupa"""
    q=Peca('ch'+str(len(p.T)));q.em('body');tronco(q,M);q.em('leftArm');manga(q,M);braco(q,M,maos or M);q.em('leftLeg');q.folha([anel(12,2.0,2.2,3.6,cx=2.05,k=12),anel(.2,2.0,2.2,3.6,cx=2.05,k=12)],M,(2.05,6,0));q.folha([anel(12,4.5,2.6,4.4),anel(10.6,4.4,2.5,4.4)],M,(0,11,0));n=len(q.Q);q.espelha(0);q.Q=q.Q[:n]+[z for z in q.Q[n:] if z[0] in('rightArm','rightLeg')];junta(p,q,T)
def P_E(placa,seda,metal,pn,cores,mon,ch,cr=None,mot='flor',fio='d8a040',**k):
    e=E_(placa,seda,metal,pn,('touro' if isinstance(ch,np.ndarray) else ch[0],ch if isinstance(ch,np.ndarray) else ch[1],None if isinstance(ch,np.ndarray) else ch[2]),mon,cores,cr or placa,mot,fio,**k);return e
def fenda(p,cor,T=None):
    """os olhos que brilham na fenda do elmo fechado"""
    q=Peca('fe'+str(len(p.Q)));q.em('head').caixa((1.95,28.35,-6.35),(1.9,.75,.4),lisa(cor,.45),giroY(-17),luz=True);q.espelha(0);junta(p,q,T)
def soldado(p,_=None):
    E={**ESTILO['sombra'],'metal':rampa('1c1030 38205c 6440a0 9c70e0 d0a8ff f4e8ff')};corpo_h(p,cota(FER));vazio_(p,rampa('c070ff f0d8ff'),R=12);veste(p,E,'guerreiro',3)
def samurai_(p,_=None):corpo_h(p,pano(NEG+10));vazio_(p,rampa('ff3040 ffc0c0'),R=14);veste(p,ESTILO['sangue'],'sangue',2)
def cav_fogo(p,_=None):
    E=P_E('1c0c0a 34140e 542014 7c3018 b04c20 f08848','8c1804 d84808 ff8c18 ffd860',rampa('4c1c08 8c380c d06414 ff9c30 ffd870 fff4c0'),'2a0c08 501810 7c2814 a84020',('6c1c04','ff8020','ffd050','fff8d0'),'fogo',rampa('2a1008 5c2410 a04818 f09038'),mot='chama',fio='ffb030');corpo_h(p,cota(FER));vazio_(p,rampa('ffa020 fff0b0'));fenda(p,rampa('ffa020 fff0b0'));veste(p,E,'luz',3);p.em('cabeca');[p.tubo([(x,35.2,z),(x*1.2,37.4+h,z+.8),(x*.8,39.6+h,z+1.8)],[1.1,.8,.05],lisa(rampa('f05808 ff9820 ffe060'),.3+.1*i),5,luz=True) for i,(x,z,h) in enumerate(((0,-1.5,1.6),(-1.5,.4,0),(1.5,.4,.2),(0,2.2,.6)))]
def cav_gelo(p,_=None):corpo_h(p,cota(PRA));vazio_(p,rampa('60d0ff f0ffff'),R=8);veste(p,ESTILO['gelo'],'gelo',2)
def cav_veneno(p,_=None):
    E=P_E('101c10 1c3418 305424 508038 84b858 ccf090','3c1450 742c90 b058cc e8a8f8',BRO,'180c20 2e183c 462a58 62407a',('1c4a10','6cc830','ccff70','f8ffd8'),'veneno',rampa('1c1024 38204a 5e3a78 8c60a4 c09cd0'),mot='folha',fio='7ac43c');corpo_h(p,cota(FER));vazio_(p,rampa('90ff30 f0ffc0'));fenda(p,rampa('90ff30 f0ffc0'));veste(p,E,'luz',2);p.em('braco_esquerdo');de=len(p.Q);[ferrao_(p,(7.0+.9*i,26.0-.5*i,-1.4+1.4*i),(.5+.2*i,1,.1),3.2,.6,corno(E['chifre'][1],3),5) for i in range(3)];vira(p,de);p.em('corpo');[p.tubo([(x,14,-4.4),(x+.2,11,-4.7),(x,8.6,-4.5)],[.5,.6,.1],gema(rampa('1c4c08 50b818 a8f040 f4ffc0')),6,luz=True) for x in(-3.0,3.2)]
def guarda_vila(p,_=None):
    E=P_E('303848 505c74 7c8ca8 a8b8d0 d4e0f0 ffffff','0c2460 1c48a8 3c78e0 a0c8ff',DOU,'1c2c50 304a7c 4a6ca4 6c90c8',('6a4408','f0c040','4c88dc','fff8e0'),'guerreiro',DOU[1:],mot='flor',fio='f0c860');corpo_h(p,cota(PRA));vazio_(p,rampa('60a8ff e0f0ff'));fenda(p,rampa('60a8ff e0f0ff'));veste(p,E,'luz',3)
def armadura_vazia(p,_=None):
    E=P_E('28283c 484a64 747898 a4a8c4 d4d8ec ffffff','28104c 4c2090 8048d8 c8a0ff',DOU,'100c1c 1c1630 2c2448 403460',('3c1c70','a060f0','e0c0ff','ffffff'),'sombra',rampa('3a3c50 646880 98a0b8 dce4f4'),mot='estrela',fio='a878f0');T={'cabeca':((1,1,1),(0,1.4,0)),'braco_esquerdo':((1,1,1),(1.0,.4,0)),'braco_direito':((1,1,1),(-1.0,.4,0)),'corpo':((1.05,1,1.05),(0,.3,0)),'perna_esquerda':((1,1,1),(.4,0,0)),'perna_direita':((1,1,1),(-.4,0,0))};vazio_(p,rampa('b060ff f0d8ff'),fundo=rampa('1c0838 30105c 4c1c8c'),T=T);fenda(p,rampa('b060ff f0d8ff'),T);veste(p,E,'luz',3,'',T);p.em('corpo');p.tubo([(0,13,0),(.6,18,0),(-.4,22,0),(0,26,0)],[1.6,2.4,2.0,.4],gel(rampa('30105c 6428b8 a868f8 e0c0ff')),7,luz=True)
def enferrujado(p,_=None):
    R=rampa('2c140a 54260f 82401a a85c2c c8824c e8b888');O=rampa('14403c 1f6c60 3a9c88 78ccb4');E=P_E('2c140a 54260f 82401a a85c2c c8824c e8b888','1c100a 34201a 503428 6c4c3c',rampa('0c3430 14544c 2a8474 58b09c 98d8c4 dcfff0'),'14100e 241c18 382c26 4c3e36',('14403c','3a9c88','ffb040','e8fff4'),'terra',rampa('3a1c10 683820 9c6038 cc9460'))
    T={'corpo':((1,1,1),(0,-.6,0))};corpo_h(p,cota(rampa('24140c 48281a 74442a a06a44')),T);vazio_(p,rampa('ff9820 ffe8a0'),((2.0,28.6),),(1.3,.8));fenda(p,rampa('ff9820 ffe8a0'));m0=_G['aco'];_G['aco']=lambda R_,b=None,f=True,reb=0:pinta(m0(R_,b,f,reb),O,.10,2);veste(p,E,'luz',1,'',T);_G['aco']=m0;p.em('corpo');p.placa([[V(-4.4,21.6,-4.6),V(.4,22.4,-5.0)],[V(-3.2,17.4,-4.6),V(1.0,16.8,-5.0)]],lisa(O,.6),.4,beira=lisa(O,.9),fora=(0,19,0));p.em('cabeca');p.tubo([(1.6,35,0),(2.0,37.4,.4)],[1.0,1.3],lisa(R,.4),7);ferrao_(p,(-3,34.4,1),(-.4,1,.3),3.0,.6,lisa(O,.6),5)
def farao(p,_=None):
    O=DOU;Z=rampa('0c2c5c 1c58a4 4094dc 9cd4ff');E=P_E('5c3c08 946414 cc9824 f0c848 ffe890 fffbe0','0c2c5c 1c58a4 4094dc 9cd4ff',DOU,'98885c c4b484 e4d8ac faf4dc',('6a4408','f0c040','40a0f0','fff8e0'),'luz',DOU[1:],mot='flor',fio='3078c8');F=faixa(ALVO);corpo_h(p,F);q=Peca('rosto');q.em('head').caixa((0,27.8,.2),(7.6,7.4,7.4),F);junta(p,q);olho(p.em('cabeca'),(1.8,27.6,-3.8),(1.7,.8,.5),rampa('58c8ff f0ffff'),fundo=NEG);veste(p,E,'raio',2,'elmo')
    p.em('nemes');li=lambda r,h,w:np.where(((np.arange(h)//2)%2==0)[:,None,None],tons(O,.72+(r.rand(h,w)-.5)*.2),tons(Z,.45+(r.rand(h,w)-.5)*.3));domo(p,li,5.4);p.placa([[se(a,5.45+e,5.3+e*.6,5,y=y) for a in np.linspace(52,308,17)] for y,e in((31.5,0),(28,1.0),(24,1.9),(20.4,1.7))],li,.45,avesso=lisa(Z,.1),beira=ouro(O,1),fora=(0,27,0));p.folha([anel(31.8,5.75,5.75,5),anel(30.6,5.8,5.8,5)],ouro(O),(0,30,0));de=len(p.Q);p.placa([[V(2.6,24.0,-5.2),V(6.0,24.2,-4.6)],[V(2.4,20,-5.6),V(5.8,20,-5.2)],[V(2.6,16.6,-5.2),V(5.2,16.8,-5.0)]],li,.5,beira=ouro(O,1),fora=(4,20,0));vira(p,de)
    L=curva([(0,31.6,-6.0),(0,33.6,-7.4),(0,36.0,-6.6),(0,37.4,-7.6)],4);p.tubo(L,[.75,.75,.8,.9,1.0,1.1,1.1,1.0,.8,.6,.4,.3,.2][:len(L)],escamas(rampa('5c3c08 b08020 f0c848 fff0a0'),4),7);p.caixa((0,36.4,-7.7),(1.2,.5,.5),lisa(rampa('ff3030 ffb0a0'),.4),luz=True);p.tubo([(0,24.0,-4.8),(0,22.4,-5.2),(0,20.4,-5.8)],[.7,.6,.7],listra(ouro(O,1),Z,4,2),6)
def gargula(p,_=None):
    R=rampa('1c2024 30363c 4c545c 707a84 9aa6b0 c8d4dc');M=rampa('2c5c18 58a028 98dc50 dcffa0');m=rocha(R,rampa('2c4c1c 4c7c2c 84b048'),.10);v=veios(R,M,.35);p.em('corpo');torso(p,[(24.6,3.4,2.6,2.4),(22.8,6.0,3.6,2.4),(19.4,5.8,3.9,2.4),(15.6,4.1,2.9,2.4),(12,4.5,3.0,2.4),(10.4,4.4,2.8,2.4)],m,14);de=len(p.Q);pedra(p,(2.5,20.6,-2.7),(2.6,2.1,1.7),m,am=.12);[pedra(p,(1.35,17.4-1.9*i,-2.7),(1.3,1.0,.8),m,am=.1,k=6,m=3) for i in range(3)];vira(p,de);p.sprite(['..x..','.xox.','xoaox','.xox.','..x..'],dict(x=M[0],o=M[1],a=M[3]),(0,20.8,-4.7),2.8,.6,luz='oa')
    p.folha([anel(12.4,4.8,3.2,3),anel(9.2,5.2,3.6,3)],couro_(COURO),(0,11,0));p.placa([[V(x,y,-3.5-.05*(12-y)) for x in(-1.8,0,1.8)] for y in(12,8,4.4)],pano(rampa('1c3010 34581c 588c30 8cc454'),None,None,R),.25,fora=(0,8,0));[ferrao_(p,(0,23.4-2.4*i,3.2),(0,.5,1),2.0,.7,corno(R,3),5) for i in range(5)];p.tubo([(0,11.6,2.6),(0,8,5.4),(1.4,4.6,7.4),(3.4,4.0,9.6)],[1.5,1.1,.8,.4],m,7);p.placa([[V(3.0,4.8,9.2),V(3.8,3.2,9.2)],[V(3.4,6.2,11.4),V(5.4,2.8,11.4)],[V(5.0,4.4,13.6),V(5.2,4.2,13.6)]],m2(R,M),.4)
    p.em('cabeca');bola(p,(0,28.6,-.4),(4.4,4.4,4.6),m,11,6);lombo(p,[(-3.2,27.0,3.0,2.3,2.8),(-5.6,26.6,2.4,1.8,2.8),(-6.8,26.6,1.5,1.1,2.8)],m,9);p.placa([[V(x*4.0,y,-4.6-.8*(1-x*x)) for x in(-1,-.5,0,.5,1)] for y in(31.4,30.0)],m,.9,beira=lisa(R,.7),fora=(0,30,0));olho(p,(1.9,29.2,-4.9),(1.5,.9,.6),M[2:],giroZ(14)@giroY(-16),fundo=NEG);de=len(p.Q);dentes(p,[(1.6,25.4,-5.9)],2.0,.4,baixo=False);dentes(p,[(.6,25.6,-6.8)],1.0,.3);p.placa([[V(3.8,30.4,-1.6),V(3.8,27.6,-1.0)],[V(6.4,32.0,.4),V(6.0,28.4,.6)],[V(8.8,34.0,2.4),V(8.6,33.6,2.4)]],m,.5,avesso=lisa(R,.2),beira=lisa(R,.8),fora=(4,30,-9));vira(p,de)
    p.em('chifres');de=len(p.Q);L=curva([(2.6,31.8,-1.8),(5.4,34.4,-1.0),(6.6,38.2,.8),(5.4,41.4,-1.0)],4);p.tubo(L,[1.4*(1-(i/len(L))**1.3)+.05 for i in range(len(L))],corno(R,4,M),7);vira(p,de)
    p.em('braco_esquerdo');de=len(p.Q);pedra(p,(6.8,23.2,0),(2.9,2.7,2.9),m,am=.16,k=8,m=5);p.tubo([(6.4,22,0),(6.8,18,.3),(6.4,14.4,-.2),(6.4,12.4,-.4)],[2.4,2.0,1.9,1.9],v,8);garras_(p,(6.4,12.0,-.6),corno(NEG+20,3),.5,2.0,3,2.6,-1.4);[ferrao_(p,(8.2-.2*i,25.2-1.5*i,.3*i),(1,.9-.4*i,.2),2.6-.4*i,.6,corno(R,3),5) for i in range(3)]
    p.em('perna_esquerda');p.tubo([(2.4,12.4,0),(3.2,8.4,-1.4),(2.9,4.6,1.4),(2.8,1.6,-.2)],[2.5,2.2,1.4,1.5],m,8);pata_(p,(2.8,1.1,-1.2),(1.9,1.1,2.8),m,corno(NEG+20,3));vira(p,de)
    de=len(p.Q);p.em('asa_e');o=V(2.6,20.6,4.2);c=V(9,34,5.6);bz=corno(R,5,M);p.tubo([o,o*.45+c*.55+V(1,.4,.6),c],[1.1,.85,.8],bz,6);PT=[V(17.6,38.6,4.8),V(20.6,29.6,4.6),V(18.0,20.6,4.8),V(11.6,14.6,5.0),V(4.0,14.6,5.2)];[p.tubo([c,c*.5+q*.5+V(.2,.5,.5),q],[.7,.45,.06],bz,5) for q in PT];ferrao_(p,c,(-.1,1,-.3),2.4,.6,corno(R,3),5);F=[]
    for a,b in zip(PT,PT[1:]):F+=[a,(a+b)/2*.84+c*.16]
    F.append(PT[-1]);w_=pele_asa(rampa('18281c 24402a 3c6038 588850'));p.placa([[c*(1-q)+f_*q for f_ in F] for q in(.03,.5,.97)],w_,.2,avesso=w_,beira=lisa(R,.5),fora=(9,26,-9));vira(p,de)
def caveira_(p,c,t,olho_,R=None,fogo=None):
    c=V(*c);R=np.eye(3) if R is None else R;P=lambda *q:c+R@V(*q)*t;O=osso_();bola(p,P(0,.12,.08),(t*.5,t*.46,t*.52),O,9,5,R=R);p.caixa(P(0,-.36,-.16),(t*.58,t*.3,t*.5),O,R);[p.caixa(P(s_*.2,.06,-.44),(t*.24,t*.24,t*.12),lisa(olho_,.45),R,luz=True) for s_ in(1,-1)];p.caixa(P(0,-.12,-.46),(t*.10,t*.14,t*.08),lisa(NEG,.05),R);[p.caixa(P(-.2+.13*i,-.44,-.42),(t*.08,t*.14,t*.06),lisa(MARF,.9),R) for i in range(4)]
    if fogo is not None:[p.tubo([P(x,.42,.1),P(x*1.3,.8+h*.4,.2),P(x*.8,1.05+h,.36)],[t*.22,t*.16,.04],lisa(fogo,.35+.12*i),5,luz=True) for i,(x,h) in enumerate(((0,.25),(-.26,0),(.26,.05)))]
def _manto_solto(p,C,B,X,osso=False,y=4.):
    """a parte de baixo de quem flutua: saia, seis tiras rasgadas e mangas"""
    T=pano(C,'estrela',X[1],None);p.em('corpo');torso(p,[(28.8,3.8,2.8,3),(27,5.2,3.4,3),(22,5.4,3.6,3),(17,4.8,3.4,3)],T,14);p.folha([anel(19,5.1,3.7,3),anel(17,5.2,3.8,3)],couro_(NEG+14,False),(0,18,0));p.caixa((0,18,-3.9),(2.2,2.2,.7),ouro(B,1),giroZ(45));p.caixa((0,18,-4.2),(1.3,1.3,.6),gema(X),giroZ(45),luz=True)
    p.em('manto');torso(p,[(18.4,4.9,3.5,3),(12,5.8,4.4,3),(6.4,6.6,4.8,3)],T,14,False)
    for i,(x,z,y0) in enumerate(((-5,-4.4,-3),(0,-4.8,-5),(5,-4.4,-7),(-4.5,4.0,-3),(.4,4.4,-5),(5.4,4.0,-7))):p.em('tira%d'%i);f=-1 if z<0 else 1;p.placa([[V(x+d*w+sin(yy*.5+i)*.5,yy,z+f*.03*(12-yy)) for d in(-1,0,1)] for yy,w in((12.4,2.3),(6,2.2),(0,1.7),(y0,.25))],pano(C,None,None,None,1.4),.24,avesso=lisa(C,.2),fora=(x,6,0))
    p.em('braco_esquerdo');de=len(p.Q);cx=6.4;p.folha([anel(27.6,2.3,2.4,3,cx=cx,k=12),anel(22,2.7,2.8,3,cx=cx,k=12),anel(15.6,3.6,4.2,2.6,cx=cx+.4,cz=.6,k=12)],T,(cx,22,0));p.folha([anel(15.6,3.6,4.2,2.6,cx=cx+.4,cz=.6,k=12),anel(18.6,2.0,2.0,3,cx=cx,k=12)],lisa(NEG,.1),(cx,22,0));M=osso_() if osso else lisa(X,.5);p.tubo([(cx,18,0),(cx+.1,13.4,0)],[.9,.7],M,6,luz=not osso);bola(p,(cx+.1,12.9,0),(1.2,1.0,1.3),M,7,4,luz=not osso);[p.tubo([(cx+.2,12.4,z),(cx+.7,10.8,z*1.4-.2),(cx+.1,9.4,z*1.3-.6)],[.42,.36,.05],M,4,ponta=False,luz=not osso) for z in(-1.1,-.35,.4,1.1)];vira(p,de)
def espectro(p,_=None):
    C=rampa('0c0a1c 181434 2a2454 443c80 6860b0');X=rampa('087878 28d8d0 b0fff8 ffffff');_manto_solto(p,C,PRA,X);T={'cabeca':((1,1,1),(0,4,0))};vazio_(p,X[1:],((1.7,28.2),),(1.9,1.1),16,T=T);q=Peca('esp');q.em('head');capuz(q,pano(C,'estrela',X[1]),ouro(PRA,1),5.2,1.1,52,23.8,1.2);junta(p,q,T);p.em('braco_esquerdo');de=len(p.Q);[p.placa([[V(5.2+x,y,z) for z in(-3.2,0,3.2)] for x,y in((0,29.4-1.4*i),(2.6+.4*i,28.8-1.4*i),(3.8+.5*i,26.6-1.4*i))],aco(FER,PRA),.35,beira=ouro(PRA,1),fora=(4,24,0)) for i in range(2)];[ferrao_(p,(7.6,29.0,z),(.6,1,.1*z),4.4-abs(z)*.6,.75,brilhante(X),5,True) for z in(-1.6,0,1.6)];vira(p,de)
def necromante(p,_=None):
    C=rampa('0c100c 181e18 283228 3e4c3c 5c6c58');X=rampa('2c7c08 80e028 d8ff90 ffffff');_manto_solto(p,C,FER,X,True);T={'cabeca':((1,1,1),(0,4,0))};q=Peca('nec');q.em('head');capuz(q,pano(C),couro_(NEG+14,False),5.3,.7,58,23.8,1.4);junta(p,q,T);p.em('cabeca');caveira_(p,(0,31.6,-.6),7.6,X[1:]);de=len(p.Q);L=curva([(3.6,36.4,-1.6),(7.4,38.0,-2.4),(8.8,42.4,-3.6),(7.0,46.0,-5.4)],4);p.tubo(L,[1.5*(1-(i/len(L))**1.3)+.05 for i in range(len(L))],corno(MARF,4,NEG+16),7);vira(p,de);p.em('braco_esquerdo');de=len(p.Q);caveira_(p,(8.0,29.0,0),4.4,X[1:],giroY(-60));[p.tubo([(5.6+.8*i,29.6-.3*i,z),(6.6+i,32.4-.4*i,z*1.3)],[.6,.05],osso_(),5,ponta=False) for i in range(3) for z in(-2.4,2.4)];vira(p,de);p.em('corpo');[p.tubo([V(sin(radians(a))*5.0,25.6-1.7*i-1.0*abs(sin(radians(a))),-cos(radians(a))*3.6-.3) for a in np.linspace(-80,80,9)],[.42]*9,osso_(),5) for i in range(4)]
    p.em('halo');[caveira_(p,c,4.6,X[1:],giroY(g),X) for c,g in(((0,49.4,1.0),0),((12.6,38.4,2.4),14),((-12.6,38.4,2.4),-14))]
def mercador(p,_=None):
    E={**ESTILO['astral'],'placa':rampa('120e2c 221a50 38307c 584cac 8478d4 c0b8f8'),'pano':rampa('100c24 1c1640 2c245c 403880'),'seda':rampa('6a4808 b07c18 e8b840 fff0a0'),'metal':DOU,'cores':dict(ESTILO['astral']['cores'])};X=rampa('0c7c74 28d0c0 98fff0 ffffff');T={o:((1,1,1),(0,0,0)) for o in()};corpo_h_=Peca('mer');vazio_(p,X[1:],((1.7,28.4),),(1.7,1.7));junta(p,peitoral_mago(E,1,'merc'));q=calcas_mago({**E},3,'merc');q.Q=[(('body',)+z[1:]) for z in q.Q];junta(p,q);q=Peca('barra');q.em('body');torso(q,[(6,4.6,3.6,3),(.1,5.6,4.6,3)],pano(E['placa'],None,None,DOU),14,False);junta(p,q)
    q=Peca('cap');q.em('head');capuz(q,pano(E['placa'],'estrela',DOU[4]),ouro(DOU,1),5.0,.0,52,23.6,1.0);junta(p,q);p.em('cabeca');CO=couro_(COURO);torso(p,[(37.6,2.8,2.8,2),(37.0,4.0,4.0,2),(34.6,4.7,4.7,2),(33.0,5.2,5.2,2)],CO,14);p.folha([anel(34.6,4.95,4.95,2),anel(33.4,5.3,5.3,2)],pano(rampa('6a4808 b07c18 e8b840 fff0a0')),(0,34,0));p.placa([[se(a,r_,r_,2,y=33.0-.5*(r_-5)*.4+.9*abs(sin(radians(a)))*(r_>7)) for a in np.linspace(-180,180,25)] for r_ in(5.0,7.4,9.0)],CO,.5,avesso=lisa(COURO,.3),beira=couro_(COURO*.7,False),fora=(0,0,0));pluma(p,(4.6,34.4,1.4),(.6,1,.7),7.0,1.8,pena_(X),lado=(1,0,-1),cai=1.6)
    p.em('mochila');CB=rampa('6c5030 987848 c0a070 e0c898');lombo(p,[(4.4,16,5.0,6.6,3.4),(6.4,16,6.2,7.4,3.4),(9.6,15.6,5.8,7.0,3.4),(11,15.4,4.2,5.4,3.4)],pano(CB,None,None,None,.6),12);p.placa([[V(x*6.0,y,z) for x in(-1,0,1)] for y,z in((23.8,5.0),(24.0,8.6),(20.6,11.4),(17.6,11.6))],couro_(COURO),.5,beira=couro_(COURO*.7,False),fora=(0,14,7));[p.caixa((x,18.0,12.0),(1.4,1.6,.6),ouro(DOU,1)) for x in(-3,3)];p.tubo([(-7.2,26,7.6),(7.2,26,7.6)],[2.0,2.0],faixa(rampa('38080c 7c1c24 c04448 f09088')),9);[p.tubo([(x,27.0,8.6),(x*1.05,31.6-abs(x)*.1,9.0)],[.9,.75],pano(MARF),6) for x in(-1.6,.8)];de=len(p.Q);p.caixa((6.4,12,8),(2.0,4.4,4.4),couro_(COURO));p.tubo([(3.6,23.6,3.4),(3.8,17,-3.8+7.0),(4.2,12,3.6)],[.5]*3,couro_(COURO*.8,False),5);vira(p,de);[bola(p,c,.95,gema(rampa(*k)),6,4,luz=True) for c,k in(((-6.8,9.4,9.4),('601010','f04040','ffb0a0','ffffff')),((-6.8,8.2,7.4),('0c4c8c','40b0f8','b0ecff','ffffff')))]
    p.em('braco_esquerdo');p.tubo([(6.1,11.6,0),(6.1,10.0,0)],[.4,.4],FERR,5);p.tubo([V(6.1,8.4+1.5*sin(a),1.5*cos(a)) for a in np.linspace(0,2*pi,9)],[.28]*9,ouro(DOU,1),4,ponta=False);[p.tubo([(6.1,y+.7,0),(6.1,y,0),(6.1,y-.4,0)],[r0,r1,r1*.8],ouro(DOU),8) for y,r0,r1 in((6.6,.8,2.2),(1.0,2.2,1.9))];p.tubo([(6.1,6.2,0),(6.1,1.4,0)],[1.7,1.7],gema(X),8,luz=True);[p.tubo([(6.1+2*cos(a),6.4,2*sin(a)),(6.1+2*cos(a),1.2,2*sin(a))],[.24,.24],ouro(DOU,1),4,ponta=False) for a in(.8,2.36,3.93,5.5)]
FERR=ouro(DOU,1)
def rosto_h(p,pele_,olho_,cabelo,barba=None,boca='6c3028'):
    P=lisa(pele_,.55);p.em('cabeca');bola(p,(0,28.2,0),(4.2,4.4,4.2),P,12,7,n=3.4);p.caixa((0,27.4,-4.5),(1.1,1.7,1.0),lisa(pele_,.7));de=len(p.Q);p.caixa((1.75,28.6,-4.25),(1.5,.95,.3),lisa(MARF,1));p.caixa((1.5,28.6,-4.36),(.75,.95,.3),lisa(olho_,.4));p.caixa((1.8,29.6,-4.4),(2.0,.5,.4),lisa(cabelo,.3));p.caixa((4.3,28.0,.2),(.7,1.8,1.4),P);vira(p,de);barba is None and p.caixa((0,25.6,-4.2),(1.9,.4,.3),lisa(rampa(boca,boca),.5))
def corpo_c(p,pele_):corpo_h(p,lisa(pele_,.55))
def caravaneiro(p,_=None):
    K=rampa('4c2c18 7c4c2c a87044 cc9468');L=rampa('5c1c08 94340c d05c1c f48c3c ffc080');A=rampa('0c3440 185868 30889c 70c0cc');W=rampa('98885c c8b890 e8dcc0 fffaf0');corpo_h(p,pano(W),maos=lisa(K,.55));rosto_h(p,K,rampa('2c1808 5c3818'),NEG+8,1);p.em('cabeca');torso(p,[(27.4,2.4,1.2,2.4,-3.4),(25.4,3.8,2.2,2.4,-3.2),(22.6,3.0,1.9,2.4,-3.6),(19.4,.8,.7,2.4,-4.0)],pelo(NEG+8),12);de=len(p.Q);p.tubo([(.3,26.4,-4.9),(2.0,26.2,-4.8),(3.6,27.0,-4.4)],[.65,.6,.05],pelo(NEG+8),5);vira(p,de);FT=pano(W,None,None,None,1.4);[p.tubo([V((4.6-.2*i)*sin(a),31.2+1.5*i+.7*sin(a+i),(4.6-.2*i)*cos(a)*-1) for a in np.linspace(0,2*pi,13)],[1.35]*13,pano(W if i%2==0 else L,None,None,None,1.2),6,ponta=False) for i in range(3)];bola(p,(0,34.4,0),(4.0,2.4,4.0),FT,10,5);p.caixa((0,32.4,-6.0),(2.0,2.4,.9),ouro(DOU,1),giroZ(45));p.caixa((0,32.4,-6.4),(1.3,1.5,.9),gema(rampa('0c4c8c 40b0f8 b0ecff ffffff')),giroZ(45),luz=True);p.placa([[V(-2,31.6,5.4),V(2,31.6,5.4)],[V(-2.4,26,6.6),V(2.0,26,6.4)],[V(-2.0,20.8,6.0),V(1.2,21.4,5.8)]],FT,.35,fora=(0,26,0))
    T=pano(L,'xadrez',DOU[4],DOU);p.em('corpo');de=len(p.Q);p.placa([[V(x,y,z) for x,z in zip((a,(a+b)/2,b),(za,(za+zb)/2-.3,zb))] for y,a,b,za,zb in((24.6,1.2,4.0,-2.6,-1.0),(20,1.4,5.2,-3.5,-2.2),(13,1.3,5.3,-3.7,-2.4),(5.0,1.6,6.0,-4.4,-2.8))],T,.35,beira=ouro(DOU,1),fora=(2,15,3));p.placa([[V(5.3+e,y,z) for z in(-2.4,0,2.6)] for y,e in((20,0),(12,.1),(5,.8))],T,.3,beira=ouro(DOU,1),fora=(0,13,0));vira(p,de);p.placa([[V(x,y,3.4+.08*(24-y)) for x in(-4.8,0,4.8)] for y in(24.4,14,5)],T,.35,beira=ouro(DOU,1),fora=(0,14,0));p.folha([anel(14.2,5.5,3.9,3),anel(11.4,5.6,4.0,3)],pano(A,None,None,DOU),(0,13,0));p.placa([[V(2.6,12,-4.4),V(4.6,12,-4.2)],[V(2.8,8,-4.9),V(5.2,8.2,-4.6)],[V(3.2,5,-4.8),V(4.8,5.4,-4.6)]],pano(A,None,None,DOU),.25);p.folha([anel(26,4.6,3.8,3),anel(24.4,5.0,4.0,3),anel(22.8,4.4,3.4,3)],pano(A,'flor',DOU[4]),(0,24.4,0));bola(p,(-4.4,9.8,-4.0),(1.6,1.8,1.3),couro_(COURO),7,4);p.tubo([(-5.8,20,6.0),(4.4,31.6,7.4)],[2.0,2.0],listra(pano(rampa('4c0c34 8c1c60 c84898 f4a0d0')),DOU,8,2),9);p.tubo([(-6.2,19.6,6.0),(-5.4,20.4,6.1)],[1.3,1.3],lisa(MARF,.6),7)
    p.tubo([(6.4,17.6,4.6),(6.8,14.8,4.8)],[.25,.25],ouro(DOU,1),4);p.tubo([(6.8,14.8,4.8),(6.8,11.6,4.8)],[1.5,1.5],gema(rampa('a04800 ff9820 ffe070 ffffff')),7,luz=True);p.tubo([(6.8,15.6,4.8),(6.8,14.6,4.8)],[.6,1.8],ouro(DOU),7);p.em('braco_esquerdo');de=len(p.Q);c=6.05;p.folha([anel(24.4,2.4,2.4,3,cx=c,k=12),anel(19,2.9,2.9,3,cx=c,k=12),anel(14.6,3.3,3.4,3,cx=c,k=12)],T,(c,19,0));p.folha([anel(14.6,3.3,3.4,3,cx=c,k=12),anel(16,2.3,2.3,3,cx=c,k=12)],lisa(NEG,.2),(c,20,0));p.folha([anel(24.4,2.4,2.4,3,cx=c,k=12),[V(c,24.6,0)]*13],T,(c,20,0));vira(p,de);calca_bufante(p,pano(L*.8+V(10,10,14)),A)
def calca_bufante(p,M,A):
    p.em('perna_esquerda');de=len(p.Q);c=2.1;p.folha([anel(12.2,2.3,2.6,3,cx=c,k=12),anel(8,2.9,3.2,2.6,cx=c,k=12),anel(5,2.7,3.0,2.6,cx=c,k=12),anel(4,2.2,2.4,3,cx=c,k=12)],M,(c,8,0));p.folha([anel(4.4,2.4,2.6,3,cx=c,k=12),anel(1.4,2.4,2.6,3,cx=c,k=12)],couro_(COURO),(c,3,0));p.folha([anel(4.8,2.6,2.8,3,cx=c,k=12),anel(3.9,2.6,2.8,3,cx=c,k=12)],pano(A),(c,4,0));p.caixa((c,.9,-.7),(4.4,1.8,5.6),couro_(COURO));p.tubo([(c,1.2,-3.2),(c,1.6,-4.6),(c,2.8,-4.8)],[1.0,.6,.1],couro_(COURO),6);vira(p,de)
def iris_(p,_=None):
    K=rampa('4c2818 80482c b07448 d8a070');H=rampa('140c28 281848 443070 6c50a0');A=rampa('0c1c38 183460 28548c 5088c0');W=rampa('98885c c8b890 e8dcc0 fffaf0');V_=rampa('5c1018 941c28 cc3c40 f48078');corpo_h(p,pano(W),maos=lisa(K,.55));rosto_h(p,K,rampa('0c8c80 48e0c8'),H);p.em('cabeca');bola(p,(0,29.8,.7),(4.75,4.1,4.4),pelo(H),12,6,n=3.0);[p.tubo([(x,31.6,-3.4),(x*1.2,30.8,-4.9),(x*1.35+.4,29.0+.1*abs(x),-4.7)],[1.1,.9,.06],pelo(H),5,ponta=False) for x in(-2.6,-1.0,.8,2.6)];de=len(p.Q);p.tubo([(4.2,30,-1.4),(4.8,26.4,-1.2),(4.2,23.0,-1.8)],[1.2,1.1,.06],pelo(H),6);vira(p,de);p.tubo([(0,31.4,4.2),(0,31.0,6.8),(0,27,7.6),(0,22.4,6.4)],[1.6,2.0,1.7,.06],pelo(H),8);p.folha([anel(32.4,4.95,5.0,3),anel(31.2,5.0,5.05,3)],couro_(COURO,False),(0,32,0));de=len(p.Q);p.tubo([(1.9,31.8,-4.6),(1.9,31.8,-5.8)],[1.5,1.5],ouro(DOU,1),9);p.tubo([(1.9,31.8,-5.6),(1.9,31.8,-6.0)],[1.05,1.05],gema(rampa('0c5c9c 48b8f0 c0f0ff ffffff')),9,luz=True);vira(p,de)
    T=pano(A,None,None,DOU);p.em('corpo');de=len(p.Q);p.placa([[V(x,y,z) for x,z in zip((a,(a+b)/2,b),(za,(za+zb)/2-.3,zb))] for y,a,b,za,zb in((24.4,1.4,4.0,-2.5,-1.0),(19,1.3,5.1,-3.4,-2.0),(12.6,.6,5.0,-3.6,-2.2),(5.0,1.6,5.8,-4.2,-2.6))],T,.32,beira=ouro(DOU,1),fora=(2,15,3));p.placa([[V(5.1+e,y,z) for z in(-2.2,0,2.6)] for y,e in((20,0),(12,0),(5,.7))],T,.3,beira=ouro(DOU,1),fora=(0,13,0));vira(p,de);p.placa([[V(x*w,y,3.2+.10*(24-y)) for x in(-1,0,1)] for y,w in((24.4,4.4),(14,5.0),(4.4,5.6))],T,.32,beira=ouro(DOU,1),fora=(0,14,0));[p.caixa((x,y,-3.8),(.7,.7,.5),ouro(DOU,1)) for x in(1.5,) for y in(20.6,18,15.4)];p.folha([anel(26.2,4.4,3.7,3),anel(24.6,4.9,4.0,3),anel(23.2,4.2,3.3,3)],pano(V_),(0,24.6,0));p.placa([[V(-2.6,24,-3.6),V(-.4,24,-4.0)],[V(-2.8,19,-4.2),V(-.6,19,-4.3)],[V(-3.0,14.6,-4.2),V(-1.0,15,-4.3)]],pano(V_,None,None,DOU),.28);p.folha([anel(13,5.3,3.8,3),anel(11.6,5.3,3.8,3)],couro_(COURO,False),(0,12.3,0));p.caixa((0,12.3,-4.0),(1.8,1.8,.6),ouro(DOU,1))
    p.placa([[V(4.4*s_,24.4,-2.6*s2),V(4.4*s_+.9,24.0,-2.6*s2)] if 0 else [V(-4.6+.1*k,23.8-k*1.6,3.6),V(-3.4+.1*k,24-k*1.6,3.6)] for k in range(2) for s_,s2 in((1,1),)],couro_(COURO),.2);p.caixa((-1.0,18,5.6),(6.6,8,2.6),couro_(COURO));p.caixa((-1.0,20.4,5.8),(7.0,3.0,2.7),couro_(COURO*.8));p.tubo([(-5.4,23.4,5.4),(3.6,23.4,5.4)],[1.4,1.4],pano(MARF),8)
    p.em('braco_esquerdo');de=len(p.Q);c=6.05;p.folha([anel(24.4,2.4,2.4,3,cx=c,k=12),anel(18,2.7,2.7,3,cx=c,k=12),anel(14.4,2.85,2.85,3,cx=c,k=12)],T,(c,19,0));p.folha([anel(14.4,2.95,2.95,3,cx=c,k=12),anel(13.2,2.9,2.9,3,cx=c,k=12)],pano(W),(c,14,0));p.folha([anel(24.4,2.4,2.4,3,cx=c,k=12),[V(c,24.6,0)]*13],T,(c,20,0));vira(p,de);p.tubo([(6.1,11.4,-.6),(6.1,9.8,-.6)],[.3,.3],FERR,4);p.tubo([(6.1,9.8,-.6),(6.1,9.0,-.6)],[.5,1.6],ouro(DOU),8);p.tubo([(6.1,9.0,-.6),(6.1,6.4,-.6)],[1.35,1.35],gema(rampa('a04800 ff9820 ffe070 ffffff')),8,luz=True);p.tubo([(6.1,6.4,-.6),(6.1,5.6,-.6)],[1.7,1.5],ouro(DOU),8);p.em('perna_esquerda');de=len(p.Q);p.folha([anel(12.2,2.2,2.5,3.4,cx=2.05,k=12),anel(5.8,2.3,2.5,3.4,cx=2.05,k=12)],pano(A*.7),(2,8,0));p.folha([anel(6.8,2.75,2.95,3.4,cx=2.05,k=12),anel(1.4,2.5,2.7,3.4,cx=2.05,k=12)],couro_(COURO),(2,4,0));p.folha([anel(7.2,2.95,3.1,3.4,cx=2.05,k=12),anel(5.8,2.85,3.0,3.4,cx=2.05,k=12)],couro_(COURO*.75),(2,6,0));p.caixa((2.05,.95,-.7),(4.6,1.9,5.6),couro_(COURO));p.caixa((2.05,4.0,-2.9),(1.2,1.0,.4),ouro(DOU,1));vira(p,de)
def espantalho(p,_=None):
    S=rampa('7c5c34 a88450 d0b07c f0dca8');Pa=rampa('8c6414 c49828 ecc850 fff098');A=rampa('0c1830 182c54 2c4878 4c6ca0');X=rampa('e06000 ffa828 fff0a0');CO=rampa('1c100a 38200f 583620 7c5230');jt=lambda c,d,n,r=.35,h=3.0:[p.tubo([V(*c),V(*c)+nz(V(*d)+V(*(p.r.rand(3)-.5))*.9)*h*(.7+.5*p.r.rand())],[r,.05],lisa(Pa,p.r.rand()),4,ponta=False) for _ in range(n)]
    p.em('cabeca');bola(p,(0,29.0,0),(4.7,4.9,4.6),pano(S,None,None,None,.5),11,7,amassa=.10,n=3);[p.caixa((x,y,-4.75+.03*x*x),(1.7,1.7,.4),lisa(X,.45),giroZ(45),luz=True) for x,y in((-1.9,30.0),(1.9,30.0))];p.caixa((0,28.4,-4.8),(1.0,1.1,.3),lisa(NEG,.05),giroZ(45));L=[V(x,26.6-.25*cos(x*3)+.10*x*x,-4.75+.05*x*x) for x in np.linspace(-3.2,3.2,7)];p.tubo(L,[.22]*7,lisa(NEG,.1),4,ponta=False);[p.caixa((x,26.7+.10*x*x,-4.9+.05*x*x),(.3,1.5,.3),lisa(NEG,.15)) for x in(-2.6,-1.3,0,1.3,2.6)];p.caixa((3.0,31.4,-4.2),(1.8,1.8,.3),pano(rampa('4c1010 8c2424 c04c44')),giroY(-20)@giroZ(10));p.tubo([V(4.4*sin(a),24.6,4.2*cos(a)) for a in np.linspace(0,2*pi,11)],[.55]*11,corda(PALHA),5,ponta=False)
    for a in np.linspace(0,2*pi,13)[:-1]:jt((3.6*sin(a),24.4,3.4*cos(a)),(sin(a),-1.2,cos(a)),1,.42,3.4)
    H=pano(CO,None,None,None,.6);torso(p,[(41.8,.7,.7,2,1.8),(39.4,2.0,2.0,2,1.0),(36.4,3.8,3.8,2,.2),(33.4,5.0,5.0,2)],H,12);p.folha([anel(34.8,4.9,4.9,2),anel(33.6,5.2,5.2,2)],pano(rampa('4c1010 8c2424 c04c44')),(0,34,0));p.placa([[se(a,rr,rr,2,y=33.4-.10*(rr-5)+.7*sin(radians(a*3))*(rr>7)) for a in np.linspace(-180,180,25)] for rr in(4.8,7.0,8.8)],H,.45,avesso=lisa(CO,.3),beira=lisa(Pa,.6),fora=(0,0,0))
    T=pano(A,'xadrez',A[-1]*1.2);p.em('corpo');tronco(p,T,.3);de=len(p.Q);p.placa([[V(x,y,-3.6) for x in(a,b)] for y,a,b in((23.8,1.0,3.6),(18,1.2,4.8),(10.6,1.6,5.2))],T,.35,beira=lisa(CO,.6),fora=(2,16,3));vira(p,de);[p.caixa((0,y,-3.4),(.9,.9,.4),lisa(CO,.7)) for y in(20.4,17,13.8)];p.caixa((2.8,14.4,-4.0),(2.4,2.4,.3),pano(rampa('4c1010 8c2424 c04c44')),giroZ(8));p.tubo([se(a,5.2,3.6,3,y=12) for a in np.linspace(-180,180,15)],[.6]*15,corda(PALHA),5,ponta=False);[jt((x,11.4,z),(x*.2,-1,z*.3),2,.4,3.0) for x in(-3.6,-1.2,1.2,3.6) for z in(-2.8,2.8)];jt((0,22.6,-3.0),(0,.2,-1),4)
    p.em('braco_esquerdo');de=len(p.Q);c=6.05;p.folha([anel(24.3,2.4,2.4,3,cx=c,k=12),anel(18,2.6,2.6,3,cx=c,k=12),anel(14.0,3.0,3.0,3,cx=c,k=12)],T,(c,19,0));p.folha([anel(24.3,2.4,2.4,3,cx=c,k=12),[V(c,24.5,0)]*13],T,(c,20,0));p.tubo([(c,15,0),(c,12.0,0)],[1.8,1.5],lisa(Pa,.5),6)
    for a in np.linspace(0,2*pi,9)[:-1]:jt((c+1.6*sin(a),13.6,1.6*cos(a)),(sin(a)*.7,-1,cos(a)*.7),1,.5,4.0)
    p.em('perna_esquerda');c=2.2;p.folha([anel(12.4,2.1,2.3,3,cx=c,k=12),anel(5,2.3,2.4,3,cx=c,k=12)],pano(CO,None,None,None,.6),(c,8,0));p.caixa((c+.6,8,-2.4),(2.0,2.0,.3),pano(A),giroZ(12));p.tubo([(c,5.4,0),(c,1.0,0)],[1.7,1.9],lisa(Pa,.5),7)
    for a in np.linspace(0,2*pi,9)[:-1]:jt((c+1.6*sin(a),4.6,1.6*cos(a)),(sin(a)*.6,-1,cos(a)*.6),1,.45,4.2)
    vira(p,de)
def forjado(p,_=None):
    R=rampa('121216 22222a 363640 50505c 74747f a0a0ac');C=rampa('4c1c0c 84381a c06430 e8985c ffd0a0');X=rampa('d83800 ff8c18 ffd858 fffbd0');M=aco(R,None,True,6);B=ouro(C,1);v=veios(R,X[:3],.5);p.em('corpo');torso(p,[(41.6,7.0,4.6,3.6),(38,9.4,6.0,3.6),(31,9.4,6.4,3.6),(26,7.4,5.4,3.6),(20,5.8,4.4,3.6),(14,7.0,5.0,3.6)],M,16);[p.folha([anel(y+.9,rx,rz,3.6),anel(y-.9,rx,rz,3.6)],B,(0,y,0)) for y,rx,rz in((39.2,9.4,6.1),(28.4,8.7,6.2),(15,7.4,5.4))]
    p.placa([[V(x*4.6,y,-6.5-.5*(1-x*x)) for x in(-1,-.5,0,.5,1)] for y in(37.6,34,30.6)],lisa(R,.1),.5,beira=B,fora=(0,34,0));p.placa([[V(x*3.8,y,-6.6-.5*(1-x*x)) for x in(-1,0,1)] for y in(36.8,34,31.4)],lisa(X,.45),.5,fora=(0,34,0),luz=True);[p.tubo([(x,37.4,-7.3),(x,30.8,-7.3)],[.42,.42],lisa(R,.4),5) for x in(-2.6,-1.3,0,1.3,2.6)];[p.tubo([(x,41,z),(x,48+h,z+.4)],[1.7,1.5],M,8) or p.tubo([(x,48+h,z+.4),(x,49.4+h,z+.4)],[1.9,1.9],B,8) or p.tubo([(x,49.0+h,z+.4),(x+.4,51+h,z+.8),(x,54+h,z+1.4)],[1.3,1.1,.05],lisa(X,.4),5,luz=True) for x,z,h in((-5.4,3.0,1),(5.6,3.2,-1.4))];[p.sprite(['x.x','.x.','x.x'],dict(x=X[1]),(s_*5.6,22,-4.6),2.6,.4,giroY(-24*s_),luz='x') for s_ in(1,-1)]
    p.em('cabeca');torso(p,[(44,2.8,2.8,3.4,-5),(42.6,4.4,4.2,3.4,-5),(38,4.6,4.4,3.4,-5),(35,3.8,3.8,3.4,-5)],M,12);p.folha([anel(42.8,4.7,4.5,3.4,cz=-5),anel(41.4,4.8,4.6,3.4,cz=-5)],B,(0,42,-5));p.caixa((0,39.8,-9.3),(6.4,1.8,.6),lisa(NEG,.05));olho(p,(1.8,39.8,-9.6),(1.8,1.1,.5),X[1:]);p.placa([[V(x*4.0,y,-9.4-.9*(1-x*x)-e) for x in(-1,-.5,0,.5,1)] for y,e in((38.0,0),(36,.5),(34.2,0))],M,.5,beira=B,fora=(0,36,-5));[p.caixa((x,36.2,-10.9+.1*x*x),(.6,2.4,.4),lisa(X,.4),luz=True) for x in(-1.6,0,1.6)];chato(p,[V(0,43.8,-8),V(0,46.4,-6),V(0,45.4,-1.6)],[1.0,1.6,.3],B,B,.8)
    p.em('braco_esquerdo');de=len(p.Q);bola(p,(11.6,33.6,0),(4.6,4.4,4.6),M,11,6);p.folha([anel(32.6,4.9,4.9,2,cx=11.6,k=12),anel(31.2,4.7,4.7,2,cx=11.6,k=12)],B,(11.6,32,0));p.tubo([(12,30,0),(12.4,22,0)],[2.6,2.4],v,8);torso(p,[(22,3.0,3.2,3.4),(20,4.1,4.4,3.4),(12.6,4.3,4.6,3.4),(9.4,3.8,4.0,3.4)],M,12,cx=12.4);[p.folha([anel(y+.7,4.4,4.7,3.4,cx=12.4,k=12),anel(y-.7,4.45,4.75,3.4,cx=12.4,k=12)],B,(12.4,y,0)) for y in(20,12.4)];[p.caixa((12.4,7.2,z),(3.0,4.4,1.7),M) or p.caixa((12.2,4.0,z-.3),(2.6,2.6,1.6),B) for z in(-2.9,-1,.9,2.8)];p.caixa((16.7,16,0),(.6,3.4,3.4),lisa(X,.45),giroX(45),luz=True)
    p.em('perna_esquerda');torso(p,[(15,3.0,3.3,3.4),(9,2.9,3.1,3.4)],v,10,cx=4.5);torso(p,[(9.4,3.6,3.8,3.4),(6,3.8,4.0,3.4),(1.8,4.0,4.4,3.4,-.2),(0,4.1,5.2,3.4,-.6)],M,12,cx=4.5);p.folha([anel(9.8,3.8,4.0,3.4,cx=4.5,k=12),anel(8.4,3.9,4.1,3.4,cx=4.5,k=12)],B,(4.5,9,0));p.placa([[V(4.5+x*2.4,y,-4.3-e) for x in(-1,0,1)] for y,e in((11.4,-.6),(9,.5),(6.6,-.1))],B,.5,fora=(4.5,9,0));vira(p,de)
def carrasco(p,_=None):
    T={'cabeca':((1.12,1.12,1.12),(0,.1,0)),'corpo':((1.42,1.09,1.45),(0,.4,0)),'braco_esquerdo':((1.3,1.09,1.3),(1.6,-.2,0)),'braco_direito':((1.3,1.09,1.3),(-1.6,-.2,0)),'perna_esquerda':((1.4,1.08,1.35),(.6,0,0)),'perna_direita':((1.4,1.08,1.35),(-.6,0,0))};L_=rampa('38060c 640c14 981c20 cc4038');X=rampa('d83800 ff9018 ffe070');E=P_E('121014 221c22 382e34 544648 786468 a89498','38060c 640c14 981c20 cc4038',rampa('3a1c0c 6c3814 a86420 dc9c40 ffd880 fff4c8'),'1c0c0a 341812 50281c 6c3c28',('5c1004','ff7020','ffd050','fff8d0'),'fogo',rampa('1c181c 383034 5c5054 8c7c80'),mot='chama',fio='ff8830');corpo_h(p,couro_(rampa('30140e 542818 7c4028 a06040')),T,couro_(COURO));q=Peca('cap');q.em('head');bola(q,(0,28.4,0),(4.7,4.9,4.8),pano(L_),12,7,n=3);q.folha([anel(25.4,4.6,4.6,3),anel(23.6,5.8,4.8,3)],pano(L_,None,None,E['metal']),(0,25,0));q.tubo([(0,32.6,.4),(0,35.6,1.6),(0,36.0,4.6),(0,33.4,6.6)],[3.2,1.8,1.0,.1],pano(L_),8);junta(p,q,T);olho(p.em('cabeca'),(2.0,32.4,-5.4),(1.9,.8,.5),X,giroZ(12)@giroY(-10),fundo=NEG);[p.tubo([(x,29.0,-5.6+.05*x*x),(x,27.4,-5.8+.05*x*x)],[.22,.22],lisa(NEG,.2),4) for x in(-2,-1,0,1,2)]
    veste(p,E,'raio',3,'elmo botas',T);veste(p,E,'gelo',3,'elmo peitoral calcas',T);p.em('corpo');[p.tubo([V(s_*3+x,27.6,z) if 0 else V(6.6*sin(a),24.4-1.6*cos(a)*.5,-5.6*cos(a)) for a in np.linspace(-1.9,1.9,13)],[.45]*13,ouro(FER,1),5,ponta=False) for s_,x,z in((1,0,0),)];p.em('braco_esquerdo');de=len(p.Q);[ferrao_(p,(9.0+1.2*i,30.4-.9*i,-1.8+1.8*i),(.3+.35*i,1,.1),4.0-.3*i,.95,corno(E['chifre'][1],3),6) for i in range(3)];vira(p,de)
def cav_estelar(p,_=None):
    E=P_E('0c1040 182068 283c98 4c68d0 88a8f8 e0ecff','6a4808 b07c18 e8b840 fff0a0',DOU,'101440 1c245c 303c84 485cb0',('6a4408','f0c848','a0d8ff','ffffff'),'astral',DOU[1:],mot='estrela',fio='f0d878');corpo_h(p,cota(PRA));vazio_(p,rampa('80c8ff ffffff'));fenda(p,rampa('80c8ff ffffff'));veste(p,E,'luz',4);p.em('halo');c=V(0,26,5.2)
    p.tubo([c+V(sin(a)*11,cos(a)*11,0) for a in np.linspace(0,2*pi,25)],[.34]*25,ouro(DOU,1),5,ponta=False);K=[brilhante(rampa('3060c0 70b0ff c8e8ff ffffff')),ouro(DOU,1)]
    for i in range(12):a=i*pi/6;d=V(sin(a),cos(a),0);h=2.6 if i%3 else 4.0;q=c+d*11;p.tubo([q-d*1.0,q,q+d*h],[.05,.9 if i%3 else 1.2,.05],K[i%2 if i%3 else 0],5,luz=not i%2 or i%3==0)
def mestre_dojo(p,_=None):
    """velho mestre: coque e barba brancos, quimono vermelho aberto, contas no pescoço, faixa e os punhos de ouro"""
    K=rampa('4c2818 80482c b07448 d8a070 f0c090');W=rampa('8c94a4 bcc4d0 e4e8f0 ffffff');E={**ESTILO['mestre'],'mon':ESTILO['lutador']['mon'],'barba':None};corpo_h(p,lisa(K,.55));veste(p,E,'lutador',4,'elmo');rosto_h(p,K,rampa('ffb020 fff0a0'),W,1);p.em('cabeca');p.caixa((1.6,28.6,-4.45),(1.1,.75,.3),lisa(rampa('ffb020 fff0a0'),.4),luz=True);p.caixa((-1.6,28.6,-4.45),(1.1,.75,.3),lisa(rampa('ffb020 fff0a0'),.4),luz=True)
    Bp=pelo(W);de=len(p.Q)
    for i in range(4):x=3.6-.5*i;p.tubo([(4.0,31.2-1.6*i,-1.4+1.1*i),(4.8,29.0-1.6*i,-1.0+1.2*i),(4.4,25.6-1.0*i,-.6+1.3*i)],[1.2,1.0,.06],Bp,6)
    p.tubo([(.8,29.9,-4.6),(2.6,30.5,-4.6),(4.6,29.4,-4.4),(5.6,27.4,-4.4)],[.5,.7,.5,.05],Bp,5);p.tubo([(.4,26.7,-5.0),(2.2,26.5,-5.2),(3.4,24.6,-5.4),(3.8,21.6,-5.6)],[.6,.65,.5,.05],Bp,6);vira(p,de)
    p.tubo([(0,25.4,-3.8),(0,22.6,-5.4),(.3,18.6,-6.2),(0,14.2,-5.8)],[2.4,2.3,1.5,.06],Bp,9);p.tubo([(-1.6,25,-3.8),(-1.9,21.6,-5.2),(-1.2,17.4,-5.8)],[1.5,1.2,.06],Bp,7);p.tubo([(1.6,25,-3.8),(1.9,21.0,-5.2),(1.4,16.6,-5.8)],[1.5,1.2,.06],Bp,7)
    torso(p,[(33.0,1.6,1.8,2.2,1.6),(32.4,3.4,3.4,2.2,1.4),(30.6,4.5,4.3,2.6,1.0),(28.4,4.6,4.2,2.6,1.2)],Bp,12);p.tubo([(0,33.2,2.2),(0,35.2,2.8),(0,36.6,3.4)],[1.3,1.1,.9],pano(rampa('741018 b8282c f07868')),7);bola(p,(0,37.6,3.6),(2.0,1.7,2.0),Bp,9,5);p.tubo([(0,37.8,5.0),(0,36.0,8.0),(0,31.6,9.4),(0,26.4,8.6)],[1.3,1.5,1.2,.05],Bp,7);p.tubo([(-3.6,37.0,3.6),(3.6,38.2,3.6)],[.35,.35],ouro(DOU,1),5)
    junta(p,luva(E,3,'mestre'));[p.caixa((s*9.4,14.4,0),(.5,1.6,1.6),gema(rampa('a86808 ffd040 fff4b0 ffffff')),giroX(45),luz=True) for s in ()]
#%%FIM
CRIA=dict(lobo_gelo=lambda p:lobo(p,LOBO),pet_lobo=lambda p:lobo(p,LOBO,1),cao_infernal=lambda p:lobo(p,CAO),corvo=lambda p:ave(p,CORVO),fenix=lambda p:ave(p,FENIX),pet_fenix=lambda p:ave(p,FENIX,1),golem=lambda p:golem(p,GOLEM),golem_cristal=lambda p:golem(p,GCRIS),pet_golem=lambda p:golem(p,GPET,1),
 ent=ent,caranguejo=caranguejo,escorpiao=escorpiao,viuva=viuva,planta=planta,basilisco=basilisco,medusa=medusa,vigia=vigia,brasalume=brasalume,lamina_viva=lamina_viva,cervo_lamina=lambda p:cervo(p,CERVO),montaria_cervo=lambda p:cervo(p,CERVOM,1),montaria_lobo=montaria_lobo,montaria_cavalo=cavalo,javali_runico=javali,salamandra=salamandra,rastejante_cristal=rastejante,arraia=arraia,mariposa=mariposa,cogumelao=cogumelao,sentinela=sentinela,yeti=yeti,pet_dragao=pet_dragao,pet_dragao_alado=dragao_alado,mimico=mimico,soldado=soldado,samurai=samurai_,farao=farao,guarda_vila=guarda_vila,cavaleiro_fogo=cav_fogo,cavaleiro_gelo=cav_gelo,cavaleiro_veneno=cav_veneno,gargula=gargula,espectro=espectro,necromante=necromante,mercador=mercador,caravaneiro=caravaneiro,iris=iris_,armadura_vazia=armadura_vazia,enferrujado=enferrujado,espantalho=espantalho,forjado=forjado,carrasco=carrasco,cavaleiro_estelar=cav_estelar,mestre_dojo=mestre_dojo)
def le_malha(p):
    b=open(p,'rb').read();n,i=struct.unpack_from('>i',b)[0],4;O=[]
    for _ in range(n):
        l=struct.unpack_from('>h',b,i)[0];nm=b[i+2:i+2+l].decode();i+=2+l;pai=struct.unpack_from('>h',b,i)[0];i+=2;f=struct.unpack_from('>6f',b,i);i+=24;k=struct.unpack_from('>i',b,i)[0];i+=4;O.append((nm,pai,f,np.frombuffer(b,'>f4',k*23,i).reshape(k,23).astype(float)));i+=k*92
    return O
def salva_malha(p,O):
    b=[struct.pack('>i',len(O))]
    for nm,pai,f,q in O:e=nm.encode();b.append(struct.pack('>h',len(e))+e+struct.pack('>h',pai)+struct.pack('>6f',*f)+struct.pack('>i',len(q))+np.asarray(q,'>f4').tobytes())
    open(p,'wb').write(b''.join(b))
FICA=lambda n,o:o.startswith('arma')
def recorta(O,im,ossos):
    """as armas ficam como estavam: só o pedaço da textura que elas usam vem junto"""
    H,W=im.shape[:2];q=[o[3] for o in O if o[0] in ossos and len(o[3])]
    if not q:return None
    q=np.concatenate(q);u,v=q[:,3:20:5]*W,q[:,4:20:5]*H;x0,y0,x1,y1=int(u.min()+1e-3),int(v.min()+1e-3),min(W,int(ceil(u.max()-1e-3))),min(H,int(ceil(v.max()-1e-3)));return x0,y0,x1,y1
def corpo(n):
    """malha e textura novas; devolve também a malha do brilho com a textura dela"""
    M=AS+f'malhas/monstro/{n}.bin';O=le_malha(M);im=np.asarray(Image.open(AS+f'textures/entity/{n}.png').convert('RGBA'));H,W=im.shape[:2];p=Peca('mob_'+n);p.ossos=[o[0] for o in O];CRIA[n](p);nomes={o[0] for o in O};fora={q[0] for q in p.Q}-nomes;assert not fora,(n,'osso que não existe',fora)
    Q,at=p.fecha();h,w=at.shape[:2];arm={o[0] for o in O if FICA(n,o[0])};c=recorta(O,im,arm);Wn=max(w,c[2]-c[0]) if c else w;Hn=h+(c[3]-c[1] if c else 0);novo=np.zeros((Hn,Wn,4),np.uint8);novo[:h,:w]=at
    if c:novo[h:,:c[2]-c[0]]=im[c[1]:c[3],c[0]:c[2]]
    por={o[0]:([],[]) for o in O}
    for o,P,U,nn,l in Q:
        q=[v for a,u in zip(P,U) for v in(a[0],24-a[1],a[2],u[0]*w/Wn,u[1]*h/Hn)]+[nn[0],-nn[1],nn[2]];por[o][0].append(q);l and por[o][1].append(q)
    def muda(q):
        q=q.copy();q[:,3:20:5]=(q[:,3:20:5]*W-c[0])/Wn;q[:,4:20:5]=(q[:,4:20:5]*H-c[1]+h)/Hn;return q
    N=[(o[0],o[1],o[2],muda(o[3]) if o[0] in arm and len(o[3]) else np.array(por[o[0]][0]).reshape(-1,23)) for o in O]
    lz=np.zeros_like(novo);B=[(o[0],o[1],o[2],np.array(por[o[0]][1]).reshape(-1,23)) for o in O];b0=AS+f'malhas/brilho/{n}.bin'
    for o in B: # só o que acende vai para a textura do brilho
        for q in o[3]:u,v=q[3:20:5]*Wn,q[4:20:5]*Hn;s=(slice(int(v.min()+.05),int(ceil(v.max()-.05))),slice(int(u.min()+.05),int(ceil(u.max()-.05))));lz[s]=novo[s]
    if c and os.path.exists(b0):
        bo={o[0]:o[3] for o in le_malha(b0)};bi=np.asarray(Image.open(AS+f'textures/entity/brilho/{n}.png').convert('RGBA'))
        if bi.shape==im.shape:lz[h:,:c[2]-c[0]]=bi[c[1]:c[3],c[0]:c[2]];B=[(a,b,f,muda(bo[a]) if a in arm and len(bo.get(a,())) else q) for a,b,f,q in B]
    return N,novo,(B,lz)
def troca(n):
    N,im,(B,lz)=corpo(n);salva_malha(AS+f'malhas/monstro/{n}.bin',N);Image.fromarray(im).save(AS+f'textures/entity/{n}.png',optimize=True)
    if any(len(o[3]) for o in B):os.makedirs(AS+'textures/entity/brilho',exist_ok=True);salva_malha(AS+f'malhas/brilho/{n}.bin',B);Image.fromarray(lz).save(AS+f'textures/entity/brilho/{n}.png',optimize=True)
    return sum(len(o[3]) for o in N)
def tudo_():
    from multiprocessing import Pool
    with Pool() as q:N=q.map(troca,sorted(CRIA),1)
    print('corpos novos:',len(N),'monstros,',sum(N)//len(N),'faces em média, o maior com',max(N))
if __name__=='__main__':tudo_()
