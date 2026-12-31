# 9.2: cada elemento com o próprio estilo de armadura. Executado dentro de samurai.py, com as ferramentas dela. Fogo e Sangue continuam samurai.
# ---------- materiais novos ----------
def escamas(R,p=5,borda=None):
    """escamas em gota que se cobrem: luz em cima à esquerda, sombra na ponta"""
    M={5:('43332','43322','.332.','..1..'),4:('4332','4322','.21.'),6:('443332','433332','.3322.','..21..'),3:('432','.2.')}[p];H=len(M)
    def f(r,h,w):
        k=np.zeros((h,w));v=r.rand(h//H+3,w//p+3)
        for y in range(h):
            l=y//H;a=y%H
            for x in range(w):
                X=x+(l%2)*(p//2)+p;c=M[a][X%p];q=v[l,X//p]
                if c=='.':k[y,x]=.16 if a<H-1 else .05
                else:k[y,x]={'4':.92,'3':.66,'2':.46,'1':.26}[c]+(q-.5)*.22+(.12 if q>.9 else 0)-.10*(y/h)
        k[-1]=.04;g=tons(R,np.clip(k,0,1))
        if borda is not None and h>5:g[-2]=tons(borda,.5+.2*np.sin(np.arange(w)*.8));g[-3]=borda[-2]
        return g
    return f
def aco(R,borda=None,friso=True,reb=0):
    """chapa polida: faixa clara em diagonal, risco fino, beirada chanfrada e rebites"""
    def f(r,h,w):
        yy,xx=np.mgrid[0:h,0:w];k=.66-.34*yy/max(1,h-1)+(r.rand(h,w)-.5)*.05;z=(xx+yy*.8+r.randint(0,9))%max(12,w*.9);k=np.where(z<3,k+.26,np.where(z<4.5,k+.12,k))
        for _ in range(h*w//120):y,x=r.randint(h),r.randint(max(1,w-3));k[y,x:x+3]-=.12
        k[0]=.96;k[-1]=.03
        if w>5:k[:,0]=np.maximum(k[:,0],.8);k[:,-1]=.12
        g=tons(R,np.clip(k,0,1))
        if borda is not None and h>6 and w>6:
            for a in(slice(0,1),slice(-2,-1)):g[a]=tons(borda,.6+.25*np.sin(np.arange(w)*.7))[None]
            g[1:-1,:1]=borda[-2];g[1:-1,-1:]=borda[1]
            if friso:g[2,2:-2]=tons(R,np.full(w-4,.12))
        if reb and h>5:
            y=h//2 if h<9 else 3
            for x in range(3,w-2,reb):g[y,x]=R[-1];g[min(h-1,y+1),x]=R[0]
        return g
    return f
def couro_(R,costura=True):
    def f(r,h,w):
        k=.55-.2*np.linspace(0,1,h)[:,None]+(ruido(r,h,w,2)-.5)*.26+(r.rand(h,w)-.5)*.10;k=np.broadcast_to(k,(h,w)).copy();g=tons(R,np.clip(k,0,1))
        if costura and h>6 and w>6:
            for x in range(1,w-1,3):g[1,x:x+2]=PALHA[-2];g[-2,x:x+2]=PALHA[2]
        g[-1]=R[0];return g
    return f
def osso_(R=None):
    R=MARF if R is None else R
    def f(r,h,w):
        yy,xx=np.mgrid[0:h,0:w];k=.78-.38*yy/max(1,h-1)-.16*xx/max(1,w-1)+(r.rand(h,w)-.5)*.10
        for _ in range(max(1,h*w//70)):
            y,x=r.randint(h),r.randint(w)
            for _ in range(r.randint(2,6)):k[y,x]-=.42;y=min(h-1,y+1);x=int(np.clip(x+r.randint(-1,2),0,w-1))
        k[0]=.95;k[-1]=.08;return tons(R,np.clip(k,0,1))
    return f
def veios(R,G,q=.5):
    """rocha escura com rachaduras acesas"""
    def f(r,h,w):
        n=max(2,h*w//46);P=np.c_[r.rand(n)*h,r.rand(n)*w];yy,xx=np.mgrid[0:h,0:w];D=np.sort(np.hypot(yy[...,None]-P[:,0],xx[...,None]-P[:,1]),-1);i=np.argmin(np.hypot(yy[...,None]-P[:,0],xx[...,None]-P[:,1]),-1);k=.30+.45*r.rand(n)[i]-.15*yy/max(1,h);g=tons(R,np.clip(k,0,1));m=D[...,1]-D[...,0]<.9;g[m]=R[0];b=m&(ruido(r,h,w,5)>1-q);g[b]=tons(G,.35+.6*r.rand(b.sum()));return g
    return f
def pena_(R):
    def f(r,h,w):
        yy,xx=np.mgrid[0:h,0:w];c=(w-1)/2;k=.72-.3*yy/max(1,h-1)+np.where((yy+np.abs(xx-c).astype(int))%3==0,-.22,.04)
        k[:,int(c)]=.98;return tons(R,np.clip(k,0,1))
    return f
# ---------- partes que os estilos dividem ----------
CXB=6.05;CXP=2.05
def P_(E):return E['placa'],E['seda'],E['metal'],E['pano']
YS=np.array([29,30.2,31.4,32.6,33.6,34.4,35.0,35.3])
def raio_(y,r=5.65):return r*(1-np.clip((y-29)/6.32,0,1)**3)**(1/2.2)
def domo(p,mat,r=5.65,y0=29.,alto=0.):
    """o casco que cobre o cabelo; alto estica a ponta"""
    G=[anel(y+alto*np.clip((y-31)/4.3,0,1)**1.5,raio_(y,r),raio_(y,r),5.5-3*((y-29)/6.3)**2) for y in YS if y>=y0][::-1];p.folha(G,mat,(0,29,0));return G
def nervura(p,mat,L,r=5.65,larg=2.6,alto=0.):
    for a in L:p.folha([[se(a+d,raio_(y,r)+.18,raio_(y,r)+.18,5.5-3*((y-29)/6.3)**2,y=y+alto*np.clip((y-31)/4.3,0,1)**1.5) for d in(-larg,larg)] for y in YS[:-1]][::-1],mat,(0,29,0))
def volta(p,mat,y1,y0,r,n=5.5,a0=None,esp=0,beira=None,dr=0.):
    """uma faixa em volta da cabeça; com a0, aberta na frente"""
    A=dict(a0=a0,a1=360-a0) if a0 is not None else {};G=[anel(y1,r,r,n,**A),anel((y1+y0)/2,r+dr*.4,r+dr*.4,n,**A),anel(y0,r+dr,r+dr,n,**A)]
    if esp:p.placa(G,mat,esp,avesso=lisa(NEG,.2),beira=beira,fora=(0,(y1+y0)/2+1,0))
    else:p.folha(G,mat,(0,(y1+y0)/2,0))
def capuz(p,mat,beira,r=5.35,ponta=0.,a=46,baixo=23.6,cai=1.2):
    """capuz de pano: fundo e lados inteiros, aberto no rosto, com a beirada grossa"""
    Y=[33.6,34.5,35.2,35.8,36.1];p.folha([[se(b,q,q,n,y=y,cz=.25*ponta*(i>2)) for b in np.linspace(-180,180,21)] for i,(y,q,n) in enumerate(zip(Y,(r+.12,r-.25,r-1.1,r-2.7,.15),(5,4.4,3.6,3,2)))][::-1],mat,(0,29,0))
    L=[(33.6,r+.12),(31,r+.22),(28,r+.2),(25.6,r+.35),(baixo,r+cai)];p.placa([[se(b,q,q,4.8,y=y+(.5 if i==0 else 0)*0) for b in np.linspace(a,360-a,19)] for i,(y,q) in enumerate(L)],mat,.3,avesso=lisa(NEG,.15),beira=mat,fora=(0,28,0))
    p.placa([[se(b,r+.12,r+.12,4.8,y=y) for b in np.linspace(-a-2,a+2,9)] for y in(33.8,32.3)],mat,.3,avesso=lisa(NEG,.15),beira=beira,fora=(0,30,0))
    de=len(p.Q);p.tubo([se(a-1,r+.1,r+.1,4.8,y=32.5),se(a,r+.2,r+.2,4.8,y=29),se(a,r+.3,r+.3,4.8,y=26),se(a-4,r+cai,r+cai,4.8,y=baixo)],[.42]*4,beira,6);p.espelha(de);p.tubo([se(b,r+.22,r+.22,4.8,y=32.45-.10*cos(radians(b*2))) for b in np.linspace(-a,a,7)],[.42]*7,beira,6)
    if ponta:p.tubo([(0,34.4,2.2),(0,35.2,5.2),(0,33.6,8.0*ponta),(0,30.8,8.6*ponta)],[2.9,2.0,1.1,.1],mat,8)
def veu(p,mat,y1=27.3,y0=23.9,r=4.95):
    """pano ou placa que cobre do nariz para baixo"""
    G=[[se(a,r+e-.0*abs(a),r+e+.55*max(0,1-abs(a)/20)*(y>25),4.6,y=y) for a in np.linspace(-78,78,15)] for y,e in((y1,0),((y1+y0)/2,.12),(y0,-.05))];p.folha(G,mat,(0,25,2));p.folha([G[-1],[q*V(.85,1,.85) for q in G[-1]]],lisa(NEG,.1),(0,30,0))
def tronco(p,mat,e=0.,y1=24.1,y0=12.2,costas=None):
    p.folha([anel(y1,4.4+e,2.55+e,4.6),anel(22.4,4.72+e,2.86+e,4.6),anel(17,4.72+e,2.86+e,4.6),anel(y0,4.72+e,2.86+e,4.6)],mat,(0,18,0));p.folha([anel(y1,4.4+e,2.55+e,4.6),anel(24.35,3.4,2.1,4)],mat,(0,20,0))
def gola(p,mat,r=4.1,y=25.0,abre=.2):p.folha([anel(y,r+abre,3.3+abre,3.4),anel(24.1,r,3.05,3.4),anel(23.2,r,3.0,3.4)],mat,(0,24,0));p.folha([anel(y,r+abre,3.3+abre,3.4),anel(24.2,3.6,2.9,3.4)],lisa(NEG,.2),(0,30,0))
def cinto(p,mat,B,y=12.5,mon=None,E=None,larg=1.0):
    p.folha([anel(y+larg,5.15,3.28,4.6),anel(y,5.25,3.36,4.6),anel(y-larg,5.15,3.28,4.6)],mat,(0,y,0));p.placa([[V(x,yy,-3.55) for x in(-1.35,0,1.35)] for yy in(y+1.2,y-1.2)],ouro(B),.4,beira=ouro(B,1),fora=(0,y,0))
    if E:p.sprite(E['mon'],E['cores'],(0,y,-3.95),2.1,.35)
def manga(p,mat,larga=0.,y0=17.,e=0.):
    c=CXB;p.folha([anel(24.15,2.15+e,2.15+e,3.6,cx=c,k=14),anel(22.6,2.4+e,2.4+e,3.6,cx=c,k=14),anel(y0,2.4+e+larga,2.4+e+larga,3.6,cx=c,k=14)],mat,(c,20,0));p.folha([anel(24.15,2.15+e,2.15+e,3.6,cx=c,k=14),[V(c,24.3,0)]*15],mat,(c,20,0))
    if larga:p.folha([anel(y0,2.4+e+larga,2.4+e+larga,3.6,cx=c,k=14),anel(y0+.6,2.2,2.2,3.6,cx=c,k=14)],lisa(NEG,.2),(c,y0+4,0))
def braco(p,mat,mao,y1=18.,ym=13.3,dedo=None):
    c=CXB;p.folha([anel(y1,2.38,2.38,3.7,cx=c,k=14),anel(ym,2.36,2.36,3.7,cx=c,k=14)],mat,(c,15,0));p.folha([anel(ym,2.4,2.4,3.7,cx=c,k=14),anel(11.75,2.36,2.36,3.7,cx=c,k=14)],mao,(c,13,0));p.folha([anel(11.75,2.36,2.36,3.7,cx=c,k=14),[V(c,11.75,0)]*15],mao,(c,15,0))
def bracal(p,mat,be,y1=18.2,y0=13.8,e=.35,abre=.35,a=(-180,180)):
    c=CXB;f=a==(-180,180);G=[anel(y,2.4+q,2.4+q,3.6,a[0],a[1],k=14,cx=c) for y,q in((y1,e+abre),((y1+y0)/2,e+.05),(y0,e))];p.placa(G,mat,.28,avesso=lisa(NEG,.2),beira=be,fora=(c,16,0))
def concha(p,mat,be,y=25.2,r=3.35,n=3,cai=1.55,fora=8.0,abre=.42,gordo=1.):
    """ombreira arredondada em camadas, de dentro para fora"""
    for i in range(n):
        yy=y-i*cai;G=[]
        for f_ in(0,28,56,82):
            q=radians(f_);rr=r*(1+.05*i);G.append([V(5.6+i*abre+(rr*sin(q)*(1-.16*t*t))*gordo,yy-rr*.86+rr*.98*cos(q)*(1-.18*t*t) if i==0 else yy-rr*.86+rr*.98*cos(radians(max(f_,34)))*(1-.12*t*t),t*(3.15+.08*i)*(1-.10*(f_/82)**2)) for t in np.linspace(-1,1,7)])
        p.placa(G if i==0 else G[1:],mat,.32,avesso=lisa(NEG,.2),beira=be,fora=(4.2,yy-4,0))
def coxa(p,mat,larga=0.,y0=4.2):
    c=CXP;p.em('body').folha([anel(12.9,4.7,2.8,4.6),anel(10.6,4.78,2.88,4.6)],mat,(0,12,0));p.em('leftLeg')
    p.folha([anel(11.9,2.12,2.42,3.8,cx=c,k=14),anel(8.4,2.4+larga*.5,2.55+larga*.5,3.6,cx=c,k=14),anel(y0+1.2,2.42+larga,2.55+larga,3.5,cx=c,k=14),anel(y0,2.3,2.4,3.5,cx=c,k=14)],mat,(c,8,0))
def bota(p,cano,pe,sola,y1=6.8,e=0.,bico=0.):
    c=CXP;p.folha([anel(y1,2.62+e,2.68+e,3.7,cx=c,k=14),anel(4,2.48+e,2.54+e,3.7,cx=c,k=14),anel(1.4,2.5+e,2.56+e,3.7,cx=c,k=14)],cano,(c,4,0));p.folha([anel(y1,2.62+e,2.68+e,3.7,cx=c,k=14),anel(y1,2.1,2.1,3.7,cx=c,k=14)],lisa(NEG,.2),(c,y1-3,0))
    p.caixa((c,1.0,-.65),(4.85,1.9,5.7),pe);p.caixa((c,.0,-.75),(5.1,.55,6.2),sola)
    if bico:p.placa([[V(c+x,y,z) for x in(-2.2*q,0,2.2*q)] for y,z,q in((2.1,-2.9,1.06),(1.75,-4.1,1.0),(.7,-4.5-bico*.7,.72))],pe,.5,beira=pe,fora=(c,-1,0))
def painel(p,mat,x0,x1,y1,y0,z,abre=.5,be=None,esp=.24,tras=False,k=3):
    s_=1 if tras else -1;p.placa([[V(x,y,s_*(z+abre*(i/(k-1))**1.2)) for x in(x0,(x0+x1)/2,x1)] for i,y in enumerate(np.linspace(y1,y0,k))],mat,esp,avesso=lisa(NEG,.2),beira=be,fora=((x0+x1)/2,(y0+y1)/2,0))
def capa(p,mat,be=None,larg=4.3,y1=24.2,y0=4.5,abre=1.3,avesso=None,recorte=0,z0=0.):
    X=np.linspace(-1,1,9);G=[]
    for i,y in enumerate(np.linspace(y1,y0,6)):
        t=i/5;G.append([V(x*(larg+abre*t),y-(recorte*(abs(x)*4%1.0>.4) if i==5 else 0),3.35+z0+.95*t+.28*cos(x*7)*t+.25*(1-x*x)) for x in X])
    p.placa(G,mat,.24,avesso=avesso or mat,beira=be,fora=(0,14,-3))
def joia(p,E,c,t=1.1,R=None,luz=True):p.caixa(c,(t,t,t*.8),gema(rampa(*['%02x%02x%02x'%tuple(int(v) for v in E['cores'][k]) for k in 'xoaw'])),(np.eye(3) if R is None else R)@giroZ(45),luz=luz)
def brasao(p,E,c,l,n,esp=.5,R=None,min_=5):p.sprite(E['mon'],E['cores'],c,l,esp,R,luz=E['acende'] if n>=min_ else '')
def mt_(E,k=4):
    t,R,P=E['chifre'];return cristal(R) if t=='gelo' else corno(R,k,P)
def espinho(p,o,d,h,r,mat,n=6,luz=False,curvo=0.):o=V(*o);d=nz(V(*d));p.tubo([o,o+d*h*.5+V(0,curvo,0),o+d*h+V(0,curvo*2.4,0)],[r,r*.68,.05],mat,n,luz=luz)
PELE=lambda E:rampa('3a2c20 6c5640 a08a6c d0bc98 f4e8cc') if E['mon'] is not MON['gelo'] else rampa('6c8498 a0b8c8 d0e0ea f4faff ffffff')
def tufos(p,L,r,mat,cai=1.4):
    """gola ou beirada de pelo: tufos caídos em volta"""
    for i,(c,d) in enumerate(L):c=V(*c);d=nz(V(*d));p.tubo([c,c+d*cai*.6+V(0,-.15,0),c+d*cai+V(0,-cai*.55,0)],[r,r*.72,.08],mat,5)
def roda(y,rx,rz,k,a0=-180,a1=180,cx=0):
    return [(se(a,rx,rz,3.6,cx=cx,y=y),(sin(radians(a)),-.35,-cos(radians(a)))) for a in np.linspace(a0,a1,k,endpoint=a1-a0<360)]
# ====================================================== viking: Gelo e Terra
def elmo_viking(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);M=FER if E['mon'] is MON['terra'] else PRA;domo(p,aco(mistura(R,M,.5),None,False),5.6,alto=.9);nervura(p,ouro(B),(0,90,180,-90) if n<4 else(0,45,90,135,180,-45,-90,-135),5.6,3.4,.9);p.tubo([(0,35.9,0),(0,36.8,0),(0,37.6,0)],[1.1,.8,.1],ouro(B,1),8)
    volta(p,ouro(B),30.4,29.0,5.95);p.folha([anel(29.0,5.95,5.95,5.5),anel(28.9,4.9,4.9,5.5)],lisa(NEG,.2),(0,33,0))
    for a in range(-150,181,30):q=se(a,6.05,6.05,5.5,y=29.7);p.caixa(q,(.7,.7,.7),ouro(B,1),giroY(-a))
    # guarda do nariz e aros dos olhos
    p.placa([[V(x,y,-6.0-.25*(1-abs(x))) for x in(-.7,0,.7)] for y in(29.4,27.6,25.9)],aco(M,B if n>1 else None),.42,beira=ouro(B,1),fora=(0,27,0))
    if n>=2:
        de=len(p.Q);p.tubo([(.6,29.0,-5.8),(.9,27.0,-5.75),(2.4,26.3,-5.65),(4.0,27.0,-5.4),(4.4,29.0,-5.2)],[.34]*5,ouro(B,1),6);p.espelha(de)
    # cota de malha na nuca, e trança de barba de pelo
    volta(p,cota(M),29.0,24.2 if n<3 else 23.4,5.35,4.6,a0=62,dr=.9)
    de=len(p.Q)
    if n>=2:p.placa([[se(a,5.3+e,5.3+e,4.8,y=y) for a in(52,66,80)] for y,e in((28.9,0),(26.6,.15),(24.8,.05))],aco(M,B),.36,beira=ouro(B,1),fora=(0,27,0))
    if n>=4:
        for z in(-3.2,):p.tubo([(5.9,25.6,z),(6.3,23.6,z-.2),(6.2,21.8,z-.1)],[.55,.5,.38],corda(PELE(E)),6);p.tubo([(6.2,21.9,z-.1),(6.2,21.3,z-.1)],[.55,.5],ouro(B,1),6)
    p.espelha(de)
    if n>=3:tufos(p,roda(29.1,5.9,5.9,14,58,302),.95,pelo(PELE(E)),1.5)
    chifres(p,{**E,'chifre':('touro',)+tuple(E['chifre'][1:])},n);return p
def peitoral_viking(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);M=FER if E['mon'] is MON['terra'] else PRA;F=PELE(E);tronco(p,cota(M) if n>1 else couro_(COURO))
    # colete de couro com fileiras de placas
    for i in range(3 if n<3 else 4):
        y=21.0-i*2.1
        for f in(1,-1):p.placa([[V(x,yy,-f*(3.15+e-.02*x*x)) for x in np.linspace(-4.5,4.5,9)] for yy,e in((y,0),(y-1.2,.16),(y-2.2,.22))],aco(R,B if n>=3 else None,False,5),.26,beira=lisa(R,.7),fora=(0,y,0))
    # correias cruzadas com argola no peito
    for s_ in(1,-1):
        for f in(1,-1):p.placa([[V(s_*(x+d),y,-f*(3.62+.1*(s_>0))) for d in(-.6,.6)] for x,y in((-3.6,23.6),(0,19.4),(3.9,14.6))],couro_(COURO,False),.24,fora=(0,19,0))
    p.tubo([V(1.35*cos(a),19.4+1.35*sin(a),-4.0) for a in np.linspace(0,2*pi,11)],[.36]*11,ouro(B,1),6,ponta=False);brasao(p,E,(0,19.4,-4.05),2.0 if n<4 else 2.6,n,.4)
    cinto(p,couro_(COURO),B,mon=1,E=E if n>1 else None)
    # manto de pelo nos ombros e na nuca
    m=pelo(F);k=14 if n<3 else 18;tufos(p,roda(24.1,4.8,3.4,k),1.35,m,2.0)
    if n>=2:tufos(p,roda(23.0,5.0,3.6,k,8,352),1.2,m,2.2)
    if n>=4:capa(p,pelo(F*.92),None,4.4,24,6.5 if n<5 else 4.4,1.2,avesso=pano(C),recorte=1.2)
    p.em('leftArm');de=len(p.Q);manga(p,cota(M) if n>1 else pano(C));braco(p,pano(C),couro_(COURO,False));bracal(p,couro_(COURO) if n<3 else aco(R,B,reb=4),ouro(B,1))
    for y in(17.2,14.7):p.folha([anel(y,2.98,2.98,3.6,cx=CXB,k=14),anel(y-.6,2.98,2.98,3.6,cx=CXB,k=14)],couro_(COURO*.7,False),(CXB,y,0))
    tufos(p,[(se(a,3.0,3.0,3.6,cx=CXB,y=18.3),(sin(radians(a)),.5,-cos(radians(a)))) for a in range(0,360,45)],.6,m,.9)
    # ombreira: disco de escudo com o umbo
    if n>=2:
        r=2.5+.18*n;D=[[V(8.75+.9*(1-(q/r)**2),23.3+q*sin(a),q*cos(a)) for a in np.linspace(0,2*pi,15)] for q in(.05,r*.55,r)];p.placa(D,madeira_(rampa('3a2010 6c4424 9c6c3c c89860')) if n<4 else aco(R),.42,beira=ouro(B,1),fora=(6,23.3,0));p.tubo([(9.4,23.3,0),(10.2,23.3,0),(10.6,23.3,0)],[1.0,.8,.1],ouro(B,1),8);p.tubo([V(8.95,23.3+r*sin(a),r*cos(a)) for a in np.linspace(0,2*pi,15)],[.34]*15,ouro(B,1),6,ponta=False)
    concha(p,couro_(COURO) if n<3 else aco(R,B),ouro(B,1),n=2 if n<4 else 3)
    if n>=5:
        for z in(-1.8,1.8):espinho(p,(7.6,25.6,z),(.7,1,z*.12),3.0,.62,mt_(E),luz=E['chifre'][0]=='gelo')
    p.espelha(de);return p
def madeira_(R):
    def f(r,h,w):
        k=np.repeat(.55+(r.rand(1,w)-.5)*.3,h,0)+(r.rand(h,w)-.5)*.08
        for x in range(0,w,4):k[:,x]=.08
        return tons(R,np.clip(k,0,1))
    return f
def calcas_viking(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);M=FER if E['mon'] is MON['terra'] else PRA;de=0;coxa(p,pano(C,E.get('mot') if n>1 else None,E.get('fio')),.15)
    b=couro_(COURO) if n<3 else aco(R,B,reb=5)
    for i in range(1 if n<2 else 2):
        painel(p,b,.12+.1*i,4.4,11.9-i*2.2,8.9-i*2.2,3.0+.35*i,.5,ouro(B,1));painel(p,b,.12,4.4,11.9-i*2.2,8.9-i*2.2,2.95+.35*i,.5,ouro(B,1),tras=True);p.placa([[V(4.75+.3*i+e,y,z) for z in(-2.5,-.8,.8,2.5)] for y,e in((11.9-i*2.2,0),(8.9-i*2.2,.5))],b,.26,avesso=lisa(NEG,.2),beira=ouro(B,1),fora=(1,10,0))
    yb=9.0-(2.2 if n>=2 else 0);tufos(p,[((x,yb,-3.75),(0,-1,-.35)) for x in(.8,2.2,3.6)]+[((x,yb,3.7),(0,-1,.35)) for x in(.8,2.2,3.6)]+[((5.3,yb,z),(.35,-1,0)) for z in(-1.8,0,1.8)],.95,pelo(PELE(E)),1.7)
    if n>=3:p.em('leftLeg');brasao(p,E,(2.2,8.2,-4.4),2.2,n,.4)
    if n>=4:p.tubo([(4.9,11.6,-1.8),(5.6,9.8,-2.6),(5.3,7.2,-3.0)],[.5,.62,.1],mt_(E),6) # corno de beber
    p.espelha(de);return p
def botas_viking(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);F=PELE(E);bota(p,couro_(COURO,False),couro_(COURO),lisa(COURO,.2));c=CXP
    for i,y in enumerate((5.6,4.4,3.2,2.0)):p.tubo([se(a,2.86,2.92,3.6,cx=c,y=y+(.55 if (k+i)%2 else -.55)) for k,a in enumerate(np.linspace(-180,180,9))],[.24]*9,corda(PALHA),4,ponta=False)
    tufos(p,roda(7.0,2.75,2.8,9,cx=c),.95,pelo(F),1.3)
    if n>=2:p.placa([[se(a,3.05,3.1,3.2,cx=c,y=y) for a in(-34,0,34)] for y in(6.4,4.2,2.0)],aco(R,B if n>=3 else None,reb=4),.32,beira=ouro(B,1),fora=(c,4,0))
    if n>=3:p.placa([[V(c+x,y-.08*x*x,z) for x in(-2.4,0,2.4)] for y,z in((2.3,-1.8),(2.0,-3.2),(1.2,-4.0))],aco(R,B),.3,beira=ouro(B,1),fora=(c,-1,0));p.placa([[se(a,3.0+e,3.15+e,3.0,cx=c,y=y) for a in np.linspace(-50,50,5)] for y,e in((8.4,.4),(7.3,.3),(6.4,.1))],aco(R,B),.34,beira=ouro(B,1),fora=(c,7,2));brasao(p,E,(c,7.4,-3.9),1.8,n,.35)
    if n>=5:espinho(p,(4.9,6.6,0),(1,.9,.1),2.2,.5,mt_(E))
    p.espelha(0);return p
# ====================================================== cavaleiro medieval: Luz e o Guardião
def elmo_cavaleiro(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);ch=aco(R,None,False);domo(p,ch,5.7,alto=.5);nervura(p,ouro(B,1) if n>1 else ch,(0,180),5.75,4.5,.5)
    volta(p,ch,29.0,25.0,5.6,5.2,a0=48,dr=.0);volta(p,ouro(B),29.7,28.9,5.8);volta(p,aco(R,B if n>1 else None),25.0,23.2,5.6,5,esp=.34,beira=ouro(B,1),dr=.75)
    # viseira em quilha, com a fenda dos olhos e respiros
    def viz(r,h,w):
        g=aco(R,B if n>1 else None,False)(r,h,w);c=w/2
        for x in range(w):
            d=abs(x-c+.5)
            if 1.5<d<w*.40:
                y=int(h*.20);g[y]=g[y];g[y,x]=NEG[0];g[y+1,x]=NEG[0];g[min(h-1,y+2),x]=R[-1]
            if d>w*.12 and d<w*.40 and int(d)%3==0:
                for y in range(int(h*.55),int(h*.82),3):g[y,x]=NEG[0]
        return g
    p.placa([[se(a,5.75,5.75+e*max(0,1-abs(a)/40),4.6,y=y+.45*max(0,1-abs(a)/30)*(i==0)) for a in np.linspace(-62,62,13)] for i,(y,e) in enumerate(((29.6,.35),(27.6,1.25),(26.0,1.75),(24.6,1.0)))],viz,.36,avesso=lisa(NEG,.2),beira=ouro(B,1) if n>1 else ch,fora=(0,27,2))
    de=len(p.Q);p.tubo([(5.3,28.0,-2.4),(6.5,28.0,-2.5)],[1.25,1.05],ouro(B,1),8)
    if n>=3: # asas de metal
        for i,(a,h) in enumerate(((38,6.4),(56,5.6),(74,4.6),(92,3.4))[:n-1]):o=V(6.0,29.0-i*.55,-1.2+i*.7);d=V(sin(radians(a))*.72,cos(radians(a))+.15,.42);chato(p,[o,o+d*h*.55+V(.3,0,.3),o+d*h*(.85+.07*n)],[.9,1.6,.15],pena_(DOU if n<5 else rampa('a07820 e0b448 fff0a0 ffffff')),ouro(B,1),.36)
    p.espelha(de)
    if n>=2: # penacho
        S=pelo(L);k=5+n
        for i in range(k):t=i/(k-1);z=-3.2+6.8*t;y=35.9-.9*(2*t-1)**2;p.tubo([(0,y,z),(0,y+1.6+.5*n*(1-.5*t),z+.9),(0,y+1.3+.6*n*(1-.6*t),z+2.6+.5*n*t),(0,y-.3,z+3.6+.5*n*t)],[.55,.95,.8,.1],S,6)
    if n>=2:brasao(p,E,(0,32.3,-6.35),1.9+.25*n,n,.45)
    return p
def peitoral_cavaleiro(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);bo=B if n>1 else None;tronco(p,cota(PRA))
    for f in(1,-1): # couraça com vinco no meio
        p.placa([[V(x*w,y,-f*(z+.75*q*max(0,1-abs(x)*1.1)-.35*abs(x)**2.5)) for x in np.linspace(-1,1,9)] for y,w,z,q in((23.7,3.3,2.95,.0),(22.2,4.6,3.35,.6),(19.6,5.0,3.55,1.),(17.0,4.8,3.45,.8),(15.2,4.6,3.2,.4))],aco(R,bo),.4,beira=ouro(B,1),fora=(0,19,0))
        for i in range(2):y=15.3-i*1.5;p.placa([[V(x*(4.75+.1*i),yy,-f*(3.25+.12*i+e-.35*abs(x)**2.5)) for x in np.linspace(-1,1,7)] for yy,e in((y,0),(y-1.75,.16))],aco(R,bo,False),.3,beira=ouro(B,1) if n>1 else lisa(R,.7),fora=(0,y,0))
    for s_ in(1,-1):p.placa([[V(s_*(4.75+.25),y,z) for z in(-2.6,0,2.6)] for y in(20,16,12.6)],cota(PRA),.2,fora=(0,16,0))
    # tabardo com o brasão
    if n>=2:painel(p,pano(L,E.get('mot') if n>3 else None,E.get('fio'),B),-2.3,2.3,20.9,9.0 if n<4 else 6.6,4.15,.35,ouro(B,1),k=4);painel(p,pano(L,None,None,B),-2.3,2.3,20.6,9.0 if n<4 else 6.6,3.95,.35,ouro(B,1),tras=True,k=4)
    brasao(p,E,(0,18.6 if n>1 else 19.8,-4.65),2.4+.35*n,n,.5);cinto(p,couro_(COURO),B)
    volta_=[anel(26.3,4.7,3.9,3.4,62,298),anel(24.8,4.5,3.5,3.4,52,308),anel(23.4,4.7,3.4,3.4,40,320)];p.placa(volta_,aco(R,bo),.34,avesso=lisa(L,.3),beira=ouro(B,1),fora=(0,24,0))
    if n>=4:capa(p,pano(L,E.get('mot'),E.get('fio'),B),ouro(B,1),4.5,24.0,3.4,1.5,z0=1.0)
    p.em('leftArm');de=len(p.Q);manga(p,cota(PRA));braco(p,aco(R,None,False),couro_(COURO,False));bracal(p,aco(R,bo),ouro(B,1) if n>1 else lisa(R,.6),18.0,13.9,.3,.45)
    p.placa([[V(8.75+e,y,z) for z in(-2.0,0,2.0)] for y,e in((19.6,0),(18.2,.7),(16.9,.1))],aco(R,bo),.4,beira=ouro(B,1),fora=(5,18,0)) # cotoveleira
    p.placa([[V(x,y,z) for z in(-2.4,-.8,.8,2.4)] for x,y in((8.6,14.2),(8.85,13),(8.6,11.6))],aco(R,bo,False),.34,beira=lisa(R,.7),fora=(5,13,0))
    concha(p,aco(R,bo),ouro(B,1) if n>1 else lisa(R,.75),25.6+.06*n,3.5+.08*n,2 if n<2 else 3 if n<5 else 4)
    if n>=3:p.placa([[V(5.4+.25*t,y,z) for z in(-2.6,0,2.6)] for t,y in((0,25.9),(1,27.4+.2*n))],aco(R,bo),.36,beira=ouro(B,1),fora=(9,26,0));brasao(p,E,(9.5,23.6,0),2.4,n,.4,giroY(90))
    p.espelha(de);return p
def calcas_cavaleiro(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);bo=B if n>1 else None;coxa(p,cota(PRA))
    for i in range(2 if n<3 else 3):
        y=12.0-i*1.7;b=ouro(B,1) if n>1 else lisa(R,.7)
        p.placa([[V(x,yy,-(3.05+.3*i+e-.02*(x-2)**2)) for x in(.5,1.8,3.2,4.5)] for yy,e in((y,0),(y-2.0,.4))],aco(R,bo,False),.3,avesso=lisa(NEG,.2),beira=b,fora=(2,y,0));p.placa([[V(x,yy,(2.95+.3*i+e)) for x in(.2,1.8,3.2,4.5)] for yy,e in((y,0),(y-2.0,.4))],aco(R,bo,False),.3,avesso=lisa(NEG,.2),beira=b,fora=(2,y,0));p.placa([[V(4.8+.3*i+e,yy,z) for z in(-2.6,-.9,.9,2.6)] for yy,e in((y,0),(y-2.0,.4))],aco(R,bo,False),.3,avesso=lisa(NEG,.2),beira=b,fora=(1,y,0))
    p.placa([[se(a,2.8,2.95,3.4,cx=CXP,y=y) for a in np.linspace(-58,100,7)] for y in(8.6,6.8,4.9)],aco(R,bo),.3,beira=ouro(B,1) if n>1 else lisa(R,.7),fora=(CXP,7,0))
    if n>=3:brasao(p,E,(2.7,8.9-(1.2 if n>2 else 0),-4.6),1.9,n,.35)
    p.espelha(0);return p
def botas_cavaleiro(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);bo=B if n>1 else None;c=CXP;bota(p,aco(R,None,False),aco(R,None,False),lisa(FER,.2),bico=.4+.2*n)
    p.placa([[se(a,2.95,3.0,3.3,cx=c,y=y) for a in np.linspace(-80,80,7)] for y in(6.5,4,1.6)],aco(R,bo),.3,beira=ouro(B,1) if n>1 else lisa(R,.7),fora=(c,4,0));p.placa([[V(c+x*.35,y,-3.5-.25*(1-abs(x))) for x in(-1,0,1)] for y in(6.3,4,1.9)],ouro(B,1) if n>1 else aco(R),.3,fora=(c,4,0))
    for i in range(3):z=-1.6-i*1.05;y=2.5-i*.34;p.placa([[V(c+x,y-.09*x*x,z) for x in(-2.45,-1.2,0,1.2,2.45)],[V(c+x,y-.4-.09*x*x,z-1.25) for x in(-2.45,-1.2,0,1.2,2.45)]],aco(R,bo if n>=4 else None,False),.26,beira=ouro(B,1) if n>=3 else lisa(R,.75),fora=(c,-2,0))
    p.placa([[se(a,2.95+e,3.1+e,3.0,cx=c,y=y) for a in np.linspace(-60,60,7)] for y,e in((8.6,.3),(7.4,.75),(6.1,.15))],aco(R,bo),.36,beira=ouro(B,1) if n>1 else lisa(R,.7),fora=(c,7,2));p.placa([[V(5.0+e,7.4+d,z) for z in(-1.4,0,1.4)] for d,e in((1.2,.1),(0,.7),(-1.2,.1))],aco(R,bo,False),.3,beira=ouro(B,1),fora=(2,7.4,0))
    if n>=3:brasao(p,E,(c,7.5,-4.35),1.8,n,.35)
    if n>=4:espinho(p,(c,3.0,3.0),(0,.25,1),1.8,.4,ouro(B,1)) # espora
    p.espelha(0);return p
# ====================================================== gladiador romano: Raio e o Guerreiro
def elmo_romano(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);H=aco(B if n>1 else BRO,None,False);bz=ouro(B,1);domo(p,H,5.6);volta(p,ouro(B),30.1,29.0,5.85);nervura(p,bz,(0,180),5.65,2.2)
    p.placa([[se(a,r,r+e*cos(radians(a)),4.6,y=y) for a in np.linspace(-60,60,9)] for y,r,e in((30.4,5.75,0),(29.9,6.1,.9),(29.5,6.3,1.5))],H,.3,beira=bz,fora=(0,25,3)) # viseira
    p.placa([[se(a,r,r,4.4,y=y) for a in np.linspace(100,260,11)] for y,r in((29.2,5.7),(26.8,5.9),(24.6,6.6),(24.0,7.6))],H,.3,avesso=lisa(NEG,.2),beira=bz,fora=(0,29,0)) # nuca
    de=len(p.Q);p.placa([[se(a,5.35+e,5.35+e,4.8,y=y) for a in A] for y,e,A in((29.1,.1,(38,56,76)),(26.8,.3,(30,50,74)),(24.9,.25,(24,42,62)),(23.6,.1,(26,38,50)))],aco(B if n>1 else BRO,NEG if n>2 else None,False),.32,beira=bz,fora=(0,27,0));p.tubo([(5.4,28.0,-.4),(6.2,28.0,-.4)],[.9,.7],bz,8);p.espelha(de)
    # crista de crina
    S=pelo(L);k=9+2*n;h=1.7+.55*n;tr=n>=5
    p.placa([[V(-.45,35.4,z),V(.45,35.4,z)] for z in(-4.6,-1.5,1.5,4.6)],bz,.8,fora=(0,30,0))
    for i in range(k):
        t=i/(k-1);a=radians(-62+t*190);c=V(0,29.6+5.7*cos(a)*1.02,5.7*sin(a)*1.02);d=V(0,cos(a),sin(a));w=1.0 if n<3 else 1.25
        p.tubo([c,c+d*h*.6,c+d*h*(1.05-.1*abs(t-.4))],[w*.62,w,w*.86],S,6,achata=.55)
        if i%2==0:p.caixa(c+d*.1,(1.5,.8,1.2),bz,giroX(degrees(a)))
    if n>=2:brasao(p,E,(0,31.9,-6.4),2.0+.22*n,n,.45)
    if E['mon'] is MON['raio'] and n>=3:chifres(p,E,n-1)
    elif n>=4:chifres(p,{**E,'chifre':('lua',)+tuple(E['chifre'][1:])},n-2)
    return p
def peitoral_romano(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);bz=ouro(B,1);bo=B if n>1 else None;tronco(p,pano(L))
    if n<3 or E['mon'] is MON['raio']: # cintas de ferro
        for i in range(5):
            y=21.0-i*1.75
            for f in(1,-1):p.placa([[V(x*4.85,yy,-f*(3.05+e+.42*(1-x*x)**.5)) for x in np.linspace(-1,1,9)] for yy,e in((y,0),(y-1.95,.18))],aco(R,bo,False,6 if n>2 else 0),.28,beira=bz if n>1 else lisa(R,.75),fora=(0,y,0))
        for f in(1,-1):p.placa([[V(x*(3.6+q),y,-f*(3.1+.4*(1-x*x)**.5+z)) for x in np.linspace(-1,1,7)] for y,q,z in((24.0,-.4,-.3),(22.4,.9,.08),(20.6,1.2,.3))],aco(R,bo),.34,beira=bz,fora=(0,21,0))
        for y in(19.6,16.1):p.caixa((0,y,-3.95),(1.5,1.0,.5),bz)
    else: # couraça de músculos em bronze
        def musc(r,h,w):
            yy,xx=np.mgrid[0:h,0:w];u=(xx/(w-1)-.5)*2;v=yy/(h-1);k=.62-.18*v+(r.rand(h,w)-.5)*.05;pe=np.hypot((np.abs(u)-.42)/.42,(v-.27)/.20);k+=np.where(pe<1,.26*(1-pe),0);k-=np.where(np.abs(pe-1)<.13,.34,0);k-=np.where(np.abs(u)<.03,.3,0)
            for q in(.55,.69,.83):k-=np.where((np.abs(v-q)<.018)&(np.abs(u)<.42),.3,0)
            k-=np.where((np.abs(np.abs(u)-.43)<.03)&(v>.5),.24,0);k[0]=.95;k[-1]=.05;return tons(B,np.clip(k,0,1))
        for f in(1,-1):p.placa([[V(x*w,y,-f*(z+.55*(1-x*x)**.5+.35*q*max(0,1-abs(abs(x)-.45)*3))) for x in np.linspace(-1,1,11)] for y,w,z,q in((23.8,3.4,2.75,0),(22.4,4.7,3.0,.6),(20.8,5.0,3.1,1),(18.8,4.95,3.05,.4),(16,4.8,3.0,.2),(12.6,4.75,2.95,.2))],musc,.36,beira=bz,fora=(0,19,0))
    brasao(p,E,(0,21.9,-4.15),2.0+.3*n,n,.45);cinto(p,couro_(COURO),B,E=E if n>2 else None)
    gola(p,pano(L,None,None,B))
    if n>=3:capa(p,pano(L,E.get('mot') if n>4 else None,E.get('fio'),B),bz,4.6,24.4,3.6 if n>3 else 9,1.5,z0=.75);de=len(p.Q);p.tubo([(3.6,24.2,-2.9),(3.6,24.2,-3.6)],[1.05,.8],bz,8);p.espelha(de)
    p.em('leftArm');de=len(p.Q);manga(p,pano(L,None,None,B),.1,19.8);braco(p,lisa(CARNE) if 0 else faixa(ALVO),couro_(COURO,False));bracal(p,aco(B if n>1 else BRO,NEG if n>2 else None),bz,18.0,13.8,.25,.3)
    for i in range(3): # tiras de couro do ombro
        for z in(-2.2,0,2.2):p.placa([[V(8.35+e,y,z+d) for d in(-.85,.85)] for y,e in((23.4,.25),(20.9,.55),(19.0-.3*(z==0),.75))],couro_(COURO if i==0 else L,False),.2,beira=bz,fora=(5,21,z)) if i==0 else None
    for i in range(3 if n<4 else 4):y=25.6-i*1.35;p.placa([[V(5.6+.42*i+x,yy,t*(3.05+.08*i)) for t in np.linspace(-1,1,7)] for x,yy in((0,y+.35),(1.5,y+.25),(2.75,y-.55),(3.15,y-1.75))],aco(R if n<3 or E['mon'] is MON['raio'] else B,bo,False,6 if n>2 else 0),.3,avesso=lisa(L,.2),beira=bz if n>1 else lisa(R,.75),fora=(4,y-4,0))
    if n>=4:brasao(p,E,(9.85,22.4,0),2.4,n,.4,giroY(90))
    if n>=5:
        for z in(-1.7,1.7):espinho(p,(7.8,26.0,z),(.5,1,z*.1),2.6,.5,bz)
    p.espelha(de);return p
def calcas_romano(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);bz=ouro(B,1);coxa(p,pano(C));p.em('leftLeg')
    painel(p,pano(L,None,None,B),.05,4.5,11.9,6.6,2.95,.75,bz);painel(p,pano(L,None,None,B),.05,4.5,11.9,6.6,2.9,.75,bz,tras=True);p.placa([[V(4.65+e,y,z) for z in(-2.6,0,2.6)] for y,e in((11.9,0),(6.6,.8))],pano(L,None,None,B),.24,beira=bz,fora=(1,9,0))
    def tira(P1,P2,P3,o):
        p.placa([P1,P2,P3],couro_(COURO if n<3 else COURO*1.1,False),.26,beira=lisa(COURO,.3),fora=o);c=np.mean(P3,0);p.caixa(c,(1.0,1.0,1.0) if n<2 else(1.15,1.3,1.15),bz)
        if n>=2:p.caixa(np.mean(P2,0),(.7,.7,.7) if abs(P2[0][2]-P2[1][2])<.1 or 1 else 0,bz)
    fim=5.9 if n<4 else 5.2
    for x in(.75,2.2,3.65):
        tira([V(x-.6,12,-3.2),V(x+.6,12,-3.2)],[V(x-.6,9,-3.75),V(x+.6,9,-3.75)],[V(x-.5,fim,-4.1),V(x+.5,fim,-4.1)],(x,9,0));tira([V(x-.6,12,3.15),V(x+.6,12,3.15)],[V(x-.6,9,3.7),V(x+.6,9,3.7)],[V(x-.5,fim,4.05),V(x+.5,fim,4.05)],(x,9,0))
    for z in(-1.8,0,1.8):tira([V(4.95,12,z-.6),V(4.95,12,z+.6)],[V(5.4,9,z-.6),V(5.4,9,z+.6)],[V(5.75,fim,z-.5),V(5.75,fim,z+.5)],(1,9,z))
    if n>=3:brasao(p,E,(2.2,9.6,-4.35),1.9,n,.35)
    p.espelha(0);return p
def botas_romano(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);bz=ouro(B,1);c=CXP;M=B if n>1 else BRO;bota(p,faixa(ALVO),couro_(COURO,False),lisa(COURO,.3),6.4)
    for z in(-3.0,-1.7,-.4):p.placa([[V(c+x,y,z+d) for d in(-.36,.36)] for x,y in((-2.55,.6),(-2.3,2.05),(0,2.25),(2.3,2.05),(2.55,.6))],couro_(COURO*.8,False),.2,fora=(c,0,z))
    p.placa([[se(a,2.95+e*max(0,1-abs(a)/60),3.0+e*max(0,1-abs(a)/60),3.0,cx=c,y=y) for a in np.linspace(-74,74,7)] for y,e in((8.6,.35),(7.4,.75),(6.4,.2),(4.4,.35),(1.8,.05))],aco(M,NEG if n>2 else None),.32,beira=bz,fora=(c,5,0))
    for y in(5.6,3.0):p.folha([anel(y,2.8,2.86,3.4,60,300,k=10,cx=c),anel(y-.6,2.8,2.86,3.4,60,300,k=10,cx=c)],couro_(COURO,False),(c,y,0))
    if n>=2:brasao(p,E,(c,7.4,-4.2),1.7+.1*n,n,.35)
    if n>=4: # asinhas no tornozelo
        for i in range(3):o=V(4.7,3.0+i*.7,.4);chato(p,[o,o+V(.8,.5+.4*i,1.4),o+V(1.0,1.4+.5*i,2.6+.2*i)],[.5,.9,.1],pena_(B),bz,.25)
    p.espelha(0);return p
# ====================================================== ninja: Sombra, Vento e o Assassino
def elmo_ninja(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);T=pano(C,E.get('mot') if n>2 else None,E.get('fio'));capuz(p,T,pano(L),5.3,.0,50,23.8,.7);veu(p,pano(R,None,None,None,1.3) if n<3 else laca(R,B))
    if n>=3: # máscara: dentes gravados
        p.sprite(['x.x.x.x.x','xxxxxxxxx','x.x.x.x.x'],dict(x=E['cores']['o']),(0,25.3,-5.75),3.6,.3,luz='x' if n>=5 else '')
    p.placa([[se(a,5.6,5.6,5,y=y) for a in np.linspace(-46,46,7)] for y in(32.6,31.2,29.9)],aco(B if n>1 else FER,None,True,5),.36,beira=ouro(B,1),fora=(0,30,0));volta(p,pano(L),32.2,30.4,5.62,5,a0=44)
    if n>=2:brasao(p,E,(0,31.3,-6.1),2.0+.2*n,n,.4)
    # pontas da faixa ao vento
    p.caixa((0,31.3,5.9),(1.7,1.6,1.0),pano(L));k=1+.12*n
    for x,q in((-1,0),(1,.8)):p.placa([[V(x*.3,31.7,6.0),V(x*.8,30.7,6.0)],[V(x*1.4,31.2,8.0*k),V(x*1.8,29.8,8.0*k)],[V(x*2.2,29.4-q,10.0*k),V(x*2.6,27.8-q,9.8*k)],[V(x*3.4,28.6-q,12.2*k),V(x*3.4,27.6-q,12.0*k)]],pano(L,None,None,B),.22,fora=(0,29,8))
    if n>=4:
        de=len(p.Q)
        for i,(a,h) in enumerate(((24,6.0),(44,4.6),(64,3.4))[:n-2]):o=V(2.4+1.2*i,32.6-.5*i,-5.4+.5*i);d=V(sin(radians(a)),cos(radians(a)),.25);chato(p,[o,o+d*h*.5,o+d*h],[.8,1.1,.08],m2(E['chifre'][1],E['chifre'][2]),ouro(B,1),.32)
        p.espelha(de)
    return p
def peitoral_ninja(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);T=pano(C,E.get('mot') if n>2 else None,E.get('fio'));tronco(p,T,.02);gola(p,pano(L) if n>1 else T,4.0,25.6,.5)
    for s_ in(1,-1):p.placa([[V(s_*x,y,z) for x in(a,b)] for y,a,b,z in((24.5,2.0,4.0,-.6),(23.9,1.7,3.8,-2.75),(21.3,.7,3.0,-3.3-.12*(s_>0)),(18.2,-.7,1.7,-3.3-.12*(s_>0)),(14.6,-2.2,.3,-3.25-.12*(s_>0)))],pano(R,None,None,B if n>1 else None),.3,fora=(0,20,2))
    if n>=2: # placas leves no peito
        for i in range(3):y=21.9-i*2.0;p.placa([[V(x*(4.3-.3*i),yy,-(3.6+e+.25*(1-x*x))) for x in np.linspace(-1,1,7)] for yy,e in((y,0),(y-1.8,.2))],lamelar(R,L) if n<4 else laca(R,B),.26,beira=ouro(B,1),fora=(0,y,0))
    for f in(1,-1):p.placa([[V(x+d,y,-f*3.95) for d in(-.55,.55)] for x,y in((-4.0*f,23.8),(0,19.6),(4.2*f,14.4))],couro_(COURO if n<3 else NEG+20,False),.24,fora=(0,19,0))
    for i,(x,y) in enumerate(((-2.3,21.9),(-1.0,20.6),(.4,19.2))[:1+n//2]): # facas na correia
        p.placa([[V(x-.35,y+.5,-4.35),V(x+.35,y+.5,-4.35)],[V(x-.55,y-.6,-4.4),V(x+.55,y-.6,-4.4)],[V(x-.05,y-2.4,-4.4),V(x+.05,y-2.4,-4.4)]],aco(PRA),.25,fora=(x,y,0));p.tubo([(x,y+.5,-4.35),(x,y+1.6,-4.35)],[.28,.28],corda(L),5)
    if n>=2:p.tubo([(4.6,25.6,4.2),(-3.8,14.4,4.4)],[.62,.5],corda(L),6);p.tubo([(4.6,25.6,4.2),(6.6,28.3,4.1)],[.42,.42],corda(NEG+12),6);p.caixa((4.7,25.8,4.2),(1.5,.5,1.5),ouro(B,1),giroZ(-37)) # espada nas costas
    brasao(p,E,(0,20.4,-4.6) if n<4 else(0,20.2,-4.7),1.9+.28*n,n,.4);p.folha([anel(13.7,5.05,3.2,4.6),anel(12.4,5.15,3.28,4.6),anel(11.2,5.0,3.2,4.6)],pano(L,None,None,B if n>3 else None),(0,12.4,0));p.caixa((3.0,12.3,-3.4),(1.5,1.6,.9),pano(L))
    for x,y in((2.5,7.6),(4.0,8.4)):p.placa([[V(x-.6,11.8,-3.6),V(x+.4,11.8,-3.6)],[V(x-.5,(11.8+y)/2,-4.2),V(x+.7,(11.8+y)/2,-4.1)],[V(x-.3,y,-4.1),V(x+1.0,y+.3,-4.0)]],pano(L,None,None,B),.2,fora=(x,9,0))
    if n>=4: # cachecol
        p.folha([anel(25.9,4.9,4.1,3.4),anel(24.9,5.3,4.4,3.4),anel(23.8,4.9,4.0,3.4)],pano(L,None,None,B),(0,24.8,0));p.placa([[V(1.0,25.2,4.3),V(2.8,24.6,4.2)],[V(1.4,21.5,6.4),V(3.6,21.2,6.2)],[V(1.0,17.4,7.0),V(3.6,17.0,6.9)],[V(2.0,13.0,7.8),V(4.4,13.6,7.4)]],pano(L,None,None,B),.24,fora=(1,20,3))
    p.em('leftArm');de=len(p.Q);manga(p,T,.25,17.8);braco(p,faixa(NEG+18 if E['mon'] is not MON['vento'] else ALVO),couro_(NEG+10,False));bracal(p,laca(R,B) if n>1 else couro_(COURO),ouro(B,1),17.4,13.9,.2,.2,(-20,200));p.placa([[V(8.7,y,z) for z in(-1.8,0,1.8)] for y in(14.0,12.6,11.6)],aco(FER,B if n>2 else None),.3,beira=ouro(B,1),fora=(5,13,0))
    for i in range(1 if n<2 else 2 if n<4 else 3):y=25.3-i*1.5;p.placa([[V(6.9+.3*i+x-.35*t*t,yy,t*(2.75+.08*i)) for t in np.linspace(-1,1,7)] for x,yy in((0,y),(1.1,y-.35),(1.75,y-1.75))],laca(R,B if n>1 else None),.3,avesso=lisa(L,.2),beira=ouro(B,1) if n>1 else lisa(R,.7),fora=(4,y-3,0))
    if n>=5:
        for i in range(3):o=V(9.0,16.8-i*1.1,0);chato(p,[o,o+V(1.1,.4,.2),o+V(1.9,1.7,.3)],[.6,.8,.06],aco(PRA),ouro(B,1),.25) # lâminas do antebraço
    p.espelha(de);return p
def calcas_ninja(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);coxa(p,pano(C,E.get('mot') if n>2 else None,E.get('fio'),None,1.4),.55)
    if n>=2:
        for i in range(2 if n<4 else 3):y=11.8-i*1.7;p.placa([[V(4.7+.25*i+e,yy,z) for z in(-2.2,0,2.2)] for yy,e in((y,0),(y-2.0,.3))],lamelar(R,L) if n<4 else laca(R,B),.26,avesso=lisa(L,.2),beira=ouro(B,1),fora=(1,y,0))
    p.folha([anel(8.4,2.92,3.05,3.5,cx=CXP,k=14),anel(7.4,2.95,3.08,3.5,cx=CXP,k=14)],couro_(COURO,False),(CXP,8,0));p.caixa((4.6,7.2,-1.2),(1.0,2.6,2.0),couro_(COURO));painel(p,pano(L,None,None,B),.05,1.7,11.9,5.6 if n<3 else 4.4,3.05,.8,ouro(B,1));painel(p,pano(L,None,None,B),.05,1.9,11.9,5.6 if n<3 else 4.4,3.0,.8,ouro(B,1),tras=True)
    for z in(-1.8,-.6)[:1+(n>2)]:p.tubo([(4.8,8.6,z),(4.8,9.9,z)],[.28,.28],corda(L),5)
    if n>=3:p.em('leftLeg');p.sprite(E['mon'],E['cores'],(1.7,8.0,-4.1),1.9,.3,luz=E['acende'] if n>=5 else '')
    p.espelha(0);return p
def botas_ninja(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);c=CXP;X=NEG+16 if E['mon'] is not MON['vento'] else ALVO;bota(p,faixa(X),pano(NEG+6),lisa(COURO,.2),7.0);p.caixa((c-1.2,.75,-3.8),(1.6,1.3,1.3),pano(NEG+6))
    for y in(6.6,4.4,2.4):p.folha([anel(y,2.78,2.84,3.6,cx=c,k=12),anel(y-.55,2.78,2.84,3.6,cx=c,k=12)],corda(L),(c,y,0))
    if n>=2:p.placa([[se(a,2.98,3.04,3.1,cx=c,y=y) for a in(-40,0,40)] for y in(6.4,4,1.9)],laca(R,B if n>2 else None),.28,beira=ouro(B,1),fora=(c,4,0))
    if n>=3:p.placa([[se(a,3.0+e,3.1+e,3,cx=c,y=y) for a in np.linspace(-48,48,5)] for y,e in((8.5,.3),(7.4,.45),(6.6,.1))],laca(R,B),.32,beira=ouro(B,1),fora=(c,7,2));brasao(p,E,(c,7.5,-3.95),1.7,n,.3)
    if n>=4:o=V(4.8,5.2,1.0);chato(p,[o,o+V(1.0,.4,1.4),o+V(1.4,1.4,3.0)],[.7,1.0,.08],aco(PRA),ouro(B,1),.28)
    p.espelha(0);return p
# ====================================================== guerreiro do mar: Água
CORAL=rampa('6c1c30 b83c48 f0705c ffa884 ffe0c8');PEROLA=rampa('8c98b0 c4cce0 ecf0fa ffffff')
def leque(p,c,r,mat,be,R=None,a=80,k=9,fundo=.9):
    """concha de vieira: gomos que abrem de um ponto"""
    R=np.eye(3) if R is None else R;c=V(*c);G=[]
    for q in(.12,.5,.82,1.):G.append([c+R@V(sin(radians(b))*r*q,cos(radians(b))*r*q,-(fundo*sin(pi*min(q,.96)*.8)+.16*(j%2)*q)) for j,b in enumerate(np.linspace(-a,a,k*2+1))])
    return p.placa(G,mat,.3,beira=be,fora=c+R@V(0,r*.4,6))
def vieira(R):
    def f(r,h,w):
        x=np.arange(w);k=np.repeat((.58+.30*np.cos(x/w*9*2*pi+pi))[None],h,0)-.10*np.linspace(1,0,h)[:,None]
        for y in range(2,h,4):k[y]-=.14
        return tons(R,np.clip(k,0,1))
    return f
def elmo_mar(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);bz=ouro(B,1);domo(p,escamas(R),5.6);volta(p,ouro(B),30.3,29.1,5.85);volta(p,escamas(R,5,B if n>1 else None),29.1,24.2,5.4,4.8,a0=54,esp=.28,beira=bz,dr=.7)
    leque(p,(0,30.0,-5.2),3.0+.45*n,vieira(R if n<3 else L),bz,giroX(-14),70,7,.7);bolas(p,[(0,30.4,-6.6)],.8+.05*n,gema(PEROLA),n>=5)
    de=len(p.Q) # barbatanas do lado
    k=3+(n>2)+(n>4)
    for i in range(k):a=30+i*24;o=V(5.6,28.6-i*.5,-1.0+i*.5);d=V(sin(radians(a))*.85,cos(radians(a)),.35+.12*i);h=(3.6+.75*n)*(1-.12*i);p.tubo([o,o+d*h*.6,o+d*h],[.42,.3,.05],bz,5)
    G=[[V(5.6,28.6-i*.5,-1.0+i*.5)+V(sin(radians(30+i*24))*.85,cos(radians(30+i*24)),.35+.12*i)*(3.6+.75*n)*(1-.12*i)*q for i in range(k)] for q in(.95,.5,.05)];p.placa(G,m2(L,PEROLA),.16,avesso=m2(L,PEROLA),fora=(3,28,-3))
    if n>=4:
        for o,d,h in(((3.4,33.4,-2.4),(.5,1,-.05),5.2),((4.2,32.6,-.2),(.8,.8,.2),4.2),((2.0,34.4,.4),(.15,1,.3),4.0)):espinho(p,o,d,h,.62,corno(CORAL,3),6);o=V(*o)+nz(V(*d))*h*.5;espinho(p,o,(d[0]+.7,.6,d[2]-.4),h*.42,.4,corno(CORAL,3),5)
    p.espelha(de)
    if n>=2:
        k=6;Z=np.linspace(-3.6,4.4,k);G=[[V(0,34.9-.05*(z*z)+q*(2.2+.55*n)*(1-abs(z)/9),z+q*1.6) for z in Z] for q in(1,.5,0)];p.placa(G,m2(R,L),.26,avesso=m2(R,L),beira=bz,fora=(-6,34,0)) # crista no meio
        for z in Z:p.tubo([(0,34.6-.05*z*z,z),(0,34.9-.05*z*z+(2.4+.55*n)*(1-abs(z)/9),z+1.7)],[.34,.08],bz,5)
    if n>=3:veu(p,escamas(R,5,B),26.7,23.8)
    return p
def peitoral_mar(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);bz=ouro(B,1);tronco(p,escamas(R));gola(p,escamas(R,5,B if n>1 else None),4.1,25.6,.5)
    s_=1;de=len(p.Q);leque(p,(2.35,18.4,-3.1),3.2+.12*n,vieira(R if n<2 else L),bz,giroZ(-8),84,7,1.0);p.espelha(de);bolas(p,[(0,18.9,-4.1)],.95,gema(PEROLA),n>=5)
    A=[se(a,4.5,3.55,3,y=22.7-1.6*cos(radians(a)*.5)**2) for a in np.linspace(-150,150,13 if n<4 else 19)];bolas(p,A,.42 if n<4 else .5,gema(PEROLA if n>1 else CORAL))
    if n>=2:leque(p,(0,17.6,3.0),4.6,vieira(R),bz,giroY(180),84,8,1.0)
    cinto(p,escamas(L,5,B),B,E=E);
    if n>=3:
        de=len(p.Q)
        for i in range(4):x=.9+i*1.15;p.placa([[V(x-.5,11.6,-3.6),V(x+.5,11.6,-3.6)],[V(x-.3+.3*(i%2),9.2,-4.2),V(x+.6+.3*(i%2),9.2,-4.2)],[V(x-.4,6.8-.6*(i%2),-4.0),V(x+.2,6.8-.6*(i%2),-4.0)]],pano(rampa('0c3c30 1c6c50 38a474 80dca0'),None,None,None,1.4),.16,fora=(x,9,0)) # algas
        p.espelha(de)
    if n>=4:capa(p,escamas(mistura(R,L[-1],.12),6,B),bz,4.2,24,4.4,1.9,avesso=pano(L))
    p.em('leftArm');de=len(p.Q);manga(p,escamas(R));braco(p,escamas(mistura(R,NEG[1],.35)),escamas(mistura(R,NEG[1],.5)));bracal(p,vieira(R if n<3 else L),bz,18.1,13.9,.3,.4)
    for i in range(1 if n<3 else 2):leque(p,(7.2+.9*i,22.8-1.9*i,0),3.5+.1*n-.3*i,vieira(R if (i+n)%2 else L),bz,giroY(90)@giroX(-40+34*i),86,8,1.1)
    G=[[V(8.8+q*(1.7+.35*n)*(1-.22*abs(i-1)),18.0-i*1.7+q*1.3,.4+q*1.4) for i in range(3)] for q in(1,.5,0)];p.placa(G,m2(L,PEROLA),.18,avesso=m2(L,PEROLA),beira=bz,fora=(8.8,16,-5)) # barbatana do antebraço
    if n>=4:
        for o,d,h in(((7.0,25.3,-1.6),(.3,1,-.2),3.0),((7.8,25.0,1.0),(.6,1,.25),3.6)):espinho(p,o,d,h,.55,corno(CORAL,3));q=V(*o)+nz(V(*d))*h*.5;espinho(p,q,(d[0]+.8,.5,d[2]),h*.45,.36,corno(CORAL,3),5)
    p.espelha(de);return p
def calcas_mar(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);bz=ouro(B,1);coxa(p,escamas(mistura(R,NEG[1],.25)),.05)
    for i in range(1 if n<2 else 2):
        y=12.2-i*2.3
        for x in(1.2,3.5):leque(p,(x,y,-(3.0+.35*i)),2.7,vieira(L if (i+n)%2 else R),bz,giroZ(180)@giroX(-6)@giroY(0),74,5,.5) if 0 else p.placa([[V(x+t*w,yy,-(3.05+.35*i+e+.10*(j%2))) for j,t in enumerate(np.linspace(-1,1,9))] for yy,w,e in((y,.7,0),(y-1.4,1.15,.25),(y-2.5,1.05,.4),(y-3.1,.55,.45))],vieira(L if (i+n)%2 else R),.24,avesso=lisa(NEG,.2),beira=bz,fora=(x,y,0))
        for x in(1.2,3.5):p.placa([[V(x+t*w,yy,(3.0+.35*i+e+.10*(j%2))) for j,t in enumerate(np.linspace(-1,1,9))] for yy,w,e in((y,.7,0),(y-1.4,1.15,.25),(y-2.5,1.05,.4),(y-3.1,.55,.45))],vieira(L if (i+n)%2 else R),.24,avesso=lisa(NEG,.2),beira=bz,fora=(x,y,0))
        p.placa([[V(4.75+.35*i+e+.10*(j%2),yy,t*w) for j,t in enumerate(np.linspace(-1,1,11))] for yy,w,e in((y,1.4,0),(y-1.4,2.5,.25),(y-2.5,2.2,.4),(y-3.3,1.0,.45))],vieira(R if (i+n)%2 else L),.24,avesso=lisa(NEG,.2),beira=bz,fora=(1,y,0))
    if n>=3:p.em('leftLeg').folha([anel(6.0,2.75,2.85,3.5,cx=CXP,k=14),anel(5.0,2.75,2.85,3.5,cx=CXP,k=14)],ouro(B),(CXP,5.5,0));bolas(p,[(2.2,9.9,-4.0),(5.6,9.6,0)],.6,gema(PEROLA),n>=5)
    p.espelha(0);return p
def botas_mar(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);bz=ouro(B,1);c=CXP;bota(p,escamas(R),escamas(mistura(R,NEG[1],.3)),lisa(NEG,.3));p.placa([anel(8.2,3.1,3.15,3.5,cx=c,k=14),anel(7.2,2.86,2.9,3.5,cx=c,k=14),anel(6.2,2.75,2.8,3.5,cx=c,k=14)],vieira(L if n>1 else R),.28,avesso=lisa(NEG,.2),beira=bz,fora=(c,7,0))
    p.placa([[V(c+x*w,y,z-.12*(j%2)) for j,x in enumerate(np.linspace(-1,1,7))] for y,z,w in((2.2,-2.6,1.6),(1.6,-4.2,2.4),(.6,-5.2,2.7))],vieira(R),.24,beira=bz,fora=(c,-2,0)) # pé de pato
    k=3 if n<4 else 4;G=[[V(4.7+q*(1.2+.35*n)*(1-.2*i),6.4-i*1.5+q*1.1,.6+q*1.6) for i in range(k)] for q in(1,.5,0)];p.placa(G,m2(L,PEROLA),.18,avesso=m2(L,PEROLA),beira=bz,fora=(4.7,5,-5))
    if n>=2:leque(p,(c,6.0,-2.75),2.4,vieira(R if n%2 else L),bz,giroX(-6),78,6,.6);bolas(p,[(c,6.4,-3.7)],.5,gema(PEROLA),n>=5)
    p.espelha(0);return p
# ====================================================== caçador: Veneno e a Arqueira
def elmo_cacador(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);bz=ouro(B,1);V_=E['mon'] is MON['veneno'];CO=couro_(COURO) if not V_ else escamas(R,5);ca=escamas(R,5,B if n>2 else None) if V_ else pano(R,E.get('mot') if n>2 else None,E.get('fio'));capuz(p,ca,couro_(COURO,False),5.35,.8,48,23.7,1.0);veu(p,pano(L if V_ else COURO,None,None,B if n>1 else None),26.9,23.8)
    p.placa([[se(a,5.62,5.62,5,y=y+.5*max(0,1-abs(a)/22)*(i==0)) for a in np.linspace(-50,50,9)] for i,y in enumerate((33.0,31.8,30.9))],CO if n<3 else aco(B),.34,beira=bz,fora=(0,30,0))
    if V_:
        if n>=2: # cabeça de cobra por cima do capuz
            p.placa([[V(x*w,y+.35*(1-x*x),z) for x in np.linspace(-1,1,7)] for z,y,w in((-8.0-.2*n,33.5,.9),(-6.8,34.5,2.0),(-4.4,35.9,3.1),(-1.6,37.0,2.9),(1.6,36.7,2.0))],escamas(R,4),.8,avesso=lisa(CARNE,.4),beira=lisa(R,.75),fora=(0,30,-2));de=len(p.Q)
            p.caixa((2.0,36.2,-5.2),(.9,.9,1.1),gema(rampa('4c5c00 b8d818 f4ff70 ffffff')),luz=n>=3);chifre(p,[V(1.1,33.7,-7.4),V(1.15,32.4,-7.6),V(1.0,31.1,-7.0)],.42,corno(MARF,3),5,3)
            for i in range(n):o=V(2.0+.3*i,36.4-.2*i,-3.0+1.3*i);espinho(p,o,(.7,1,.5),1.5+.2*n,.45,mt_(E),5)
            p.espelha(de)
    else:
        de=len(p.Q)
        for i in range(1+n//2): # penas presas do lado
            o=V(5.6,31.6-.4*i,-1.4+i*.9);d=V(.35+.18*i,1,.55+.25*i);h=3.6+.7*n-.6*i;chato(p,[o,o+d*h*.45,o+d*h*.95],[.45,1.05,.1],pena_(rampa(*[('5c3010','a86428','e8b060','fff0c8'),('28481c','548c30','98cc58','e8ffc0'),('6c1c14','b84428','f08858','ffe0c0')][i%3])),lisa(MARF,.5),.22)
        p.espelha(de);chifres(p,E,max(2,n-1)) if n>=4 else None
    if n>=2 and not V_:brasao(p,E,(0,32.0,-6.2),1.8+.2*n,n,.4)
    return p
def peitoral_cacador(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);bz=ouro(B,1);V_=E['mon'] is MON['veneno'];tronco(p,pano(C));gola(p,couro_(COURO),4.1,25.4,.4);mt=escamas(R,5,B if n>2 else None) if V_ else couro_(COURO if n<3 else mistura(COURO[:4],COURO[-1],.15))
    for f in(1,-1):p.placa([[V(x*w,y,-f*(z+.35*(1-x*x))) for x in np.linspace(-1,1,9)] for y,w,z in((23.8,3.4,2.85),(21.6,4.75,3.15),(18,4.85,3.2),(14.6,4.8,3.1),(12.9,4.85,3.15))],mt,.32,beira=bz if n>1 else couro_(COURO*.7,False),fora=(0,19,0))
    for y in(21.6,19.6,17.6,15.6):p.tubo([(-.75,y,-3.75),(.75,y-.9,-3.8)],[.2,.2],corda(PALHA),4);p.tubo([(.75,y,-3.75),(-.75,y-.9,-3.8)],[.2,.2],corda(PALHA),4)
    for f in(1,-1):p.placa([[V(x+d,y,-f*4.0) for d in(-.6,.6)] for x,y in((4.1*f,23.8),(0,19.2),(-4.3*f,14.2))],couro_(COURO*.75,False),.24,fora=(0,19,0))
    cinto(p,couro_(COURO*.8,False),B,E=E if n>1 else None)
    # aljava com flechas
    if not V_ or n>=3:
        o=V(2.6,14.6,4.6);q=V(-3.4,24.8,4.9);p.tubo([o,o*.5+q*.5,q],[1.15,1.35,1.5],couro_(COURO),8);p.tubo([q-V(-.36,.6,0),q+V(-.2,.35,0)],[1.65,1.65],bz,8,ponta=False)
        for i in range(2+n):a=i*2.4;c=q+V(.8*cos(a),0,.75*sin(a));d=nz(q-o);p.tubo([c,c+d*2.2],[.16,.16],lisa(PALHA),4);chato(p,[c+d*1.4,c+d*2.6,c+d*3.4],[.45,.55,.3],pena_((L if i%2 else MARF) if V_ else (rampa('6c1c14 b84428 f08858 ffe0c0') if i%2 else MARF)),lisa(MARF),.18)
    if n>=2: # frascos ou bolsas no cinto
        for x in(-3.8,3.7):
            if V_:p.tubo([(x,12.4,-3.9),(x,11.6,-3.9),(x,10.5,-3.9),(x,10.0,-3.9)],[.35,.8,.85,.2],gema(rampa('1c4c08 50b818 a8f040 f4ffc0')),7,luz=True);p.caixa((x,12.7,-3.9),(.6,.6,.6),lisa(PALHA))
            else:p.caixa((x,11.4,-3.8),(2.0,2.2,1.3),couro_(COURO));p.caixa((x,12.0,-4.0),(2.1,.9,1.3),couro_(COURO*.8))
    F=pelo(rampa('38281c 6c5438 a48860 d8c098')) if not V_ else pena_(L)
    if n>=2:tufos(p,roda(24.3,4.7,3.5,14 if n<4 else 18,24,336),1.0 if not V_ else .8,F,1.9)
    if n>=4:capa(p,ca_(E,V_,B),None,4.4,24,5.4,1.4,avesso=pano(C),recorte=1.6)
    brasao(p,E,(0,20.6,-4.5),1.8+.3*n,n,.45)
    p.em('leftArm');de=len(p.Q);manga(p,pano(C),.1,18.0);braco(p,pano(C),couro_(COURO,False));bracal(p,mt,bz if n>1 else couro_(COURO*.7,False),18.1,13.7,.25,.25)
    for y in(17,15.7,14.4):p.tubo([(8.95,y,-1.2),(9.0,y-.8,1.2)],[.18,.18],corda(PALHA),4)
    concha(p,mt,bz if n>1 else couro_(COURO*.7,False),25.3,3.2+.06*n,2 if n<4 else 3)
    if V_ and n>=2:
        for i in range(n):espinho(p,(6.6+.6*i,25.7-.45*i,-1.8+1.0*i),(.45+.15*i,1,.2),1.6+.3*n,.48,mt_(E),5)
    if not V_ and n>=3: # folhas de metal
        for i in range(3):o=V(6.6+.9*i,25.4-.7*i,(-1.6,0,1.6)[i]);chato(p,[o,o+V(1.2,1.4,.1),o+V(2.5,1.7,.3)],[.5,1.0,.08],m2(rampa('28481c 548c30 98cc58 e8ffc0'),B),bz,.25)
    p.espelha(de);return p
def ca_(E,V_,B):return escamas(E['placa'],6,B) if V_ else pano(E['placa'],E.get('mot'),E.get('fio'),B)
def calcas_cacador(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);bz=ouro(B,1);V_=E['mon'] is MON['veneno'];coxa(p,pano(C),.12);mt=escamas(R,5,B if n>2 else None) if V_ else couro_(COURO)
    painel(p,mt,.6,4.6,11.9,7.8,3.05,.45,bz if n>1 else couro_(COURO*.7,False));painel(p,mt,.4,4.6,11.9,7.4,2.95,.45,bz if n>1 else couro_(COURO*.7,False),tras=True);p.placa([[V(4.75+e,y,z) for z in(-2.5,-.8,.8,2.5)] for y,e in((11.9,0),(9.4,.4),(6.9,.6))],mt,.28,avesso=lisa(NEG,.2),beira=bz if n>1 else couro_(COURO*.7,False),fora=(1,9.5,0))
    if n>=2:
        for y in(8.0,6.4):p.folha([anel(y,2.75,2.9,3.5,cx=CXP,k=14),anel(y-.6,2.75,2.9,3.5,cx=CXP,k=14)],couro_(COURO*.7,False),(CXP,y,0))
        p.tubo([(5.5,9.6,-1.0),(5.6,5.6,-1.4)],[.55,.42],couro_(COURO),6);p.tubo([(5.5,9.6,-1.0),(5.5,11.0,-.9)],[.32,.36],osso_(),6) # faca na coxa
    if n>=3:p.placa([[se(a,2.95+e,3.1+e,3.2,cx=CXP,y=y) for a in(-42,0,42)] for y,e in((7.2,0),(5.8,.4),(4.6,.05))],mt,.3,beira=bz,fora=(CXP,6,0));p.em('leftLeg');brasao(p,E,(2.6,10.0,-3.95),1.8,n,.35)
    p.espelha(0);return p
def botas_cacador(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);bz=ouro(B,1);c=CXP;V_=E['mon'] is MON['veneno'];mt=escamas(R,5,B if n>2 else None) if V_ else couro_(COURO);bota(p,couro_(COURO,False),couro_(COURO*.85),lisa(COURO,.15),7.6);p.placa([anel(8.4,3.25,3.3,3.5,cx=c,k=14),anel(7.4,3.1,3.15,3.5,cx=c,k=14),anel(6.7,2.8,2.85,3.5,cx=c,k=14)],mt,.28,avesso=lisa(NEG,.2),beira=bz if n>1 else couro_(COURO*.7,False),fora=(c,7,0))
    for y in(5.6,4.0,2.4):p.folha([anel(y,2.72,2.78,3.6,cx=c,k=12),anel(y-.6,2.72,2.78,3.6,cx=c,k=12)],couro_(COURO*.65,False),(c,y,0));p.caixa((c+2.75,y-.3,0),(.4,.9,.9),bz)
    if n>=2:p.placa([[se(a,2.95,3.0,3.1,cx=c,y=y) for a in(-36,0,36)] for y in(6.4,4,1.9)],mt,.28,beira=bz,fora=(c,4,0))
    if n>=3:brasao(p,E,(c,7.5,-3.75),1.7,n,.3)
    if n>=4:
        if V_:
            for x in(-1.4,0,1.4):espinho(p,(c+x,1.0,-3.4),(x*.1,.1,-1),1.7,.42,corno(MARF,3),5)
        else:o=V(4.8,6.4,.4);chato(p,[o,o+V(.6,.9,1.4),o+V(.9,1.9,2.8)],[.4,.9,.08],pena_(rampa('5c3010 a86428 e8b060 fff0c8')),lisa(MARF),.2)
    p.espelha(0);return p
# ====================================================== escamas e asas de dragão
def asa(p,E,o,ab,h,n,mem=None):
    """asa de pele: ossos em leque com a pele entre eles; desenhada do lado esquerdo"""
    R,L,B,C=P_(E);o=V(*o);bz=corno(E['chifre'][1],5,E['chifre'][2]);D=[(.55,1.0,.45),(1.0,.62,.62),(1.05,.05,.60),(.72,-.55,.45),(.25,-.95,.25)];H=[h,h*1.06,h*.98,h*.82,h*.62];co=o+V(ab*.28,h*.42,1.0);p.tubo([o,o*.4+co*.6+V(0,.5,.3),co],[.75,.62,.55],bz,6);pt=[co+nz(V(*d))*hh*.72 for d,hh in zip(D,H)]
    for q in pt:p.tubo([co,co*.45+q*.55+V(0,.35,.25),q],[.5,.34,.06],bz,5)
    espinho(p,co,(-.1,1,-.2),1.6,.45,mt_(E),5)
    F=[]
    for i in range(len(pt)-1):
        m=(pt[i]+pt[i+1])/2*.80+co*.20;F+=[pt[i],m]
    F.append(pt[-1]);G=[[co*(1-q)+f*q for f in F] for q in(.04,.5,.98)];mem=mem or m2(L,L);p.placa(G,mem,.14,avesso=mem,fora=co+V(0,0,-8))
def pele_asa(L):
    def f(r,h,w):
        yy,xx=np.mgrid[0:h,0:w];k=.62-.34*yy/max(1,h-1)+(ruido(r,h,w,3)-.5)*.22
        for _ in range(max(2,w//5)):
            x=r.randint(w);y=0
            while y<h:k[y,x]-=.24;y+=1;x=int(np.clip(x+r.randint(-1,2),0,w-1))
        return tons(L,np.clip(k,0,1))
    return f
def elmo_dragao(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);bz=ouro(B,1);es=escamas(R,5);domo(p,es,5.65);volta(p,es,29.4,24.2,5.5,4.9,a0=56,esp=.3,beira=lisa(R,.75),dr=.7)
    p.placa([[V(x*w,y+.5*(1-x*x),z) for x in np.linspace(-1,1,9)] for z,y,w in((-9.0-.25*n,30.4,1.3),(-7.4,31.5,2.6),(-5.6,33.0,3.9),(-3.0,35.2,4.4),(.4,36.2,3.8),(3.2,35.4,2.8))],escamas(R,4,B if n>2 else None),.7,avesso=lisa(CARNE,.35),beira=lisa(R,.75),fora=(0,29,-2)) # focinho
    de=len(p.Q);p.caixa((3.35,33.7,-5.0),(.8,1.1,1.3),gema(rampa('6c1000 e04010 ffb040 fff4c0')),giroY(-20),luz=True);p.placa([[V(2.0,34.6,-6.0),V(4.2,34.7,-5.0)],[V(2.4,35.3,-3.6),V(4.9,35.4,-2.8)]],es,.45,beira=lisa(R,.8),fora=(2,30,-4));p.caixa((.8,31.5,-8.9-.2*n),(.5,.5,.8),lisa(NEG,.05))
    for i,z in enumerate((-8.4,-7.2,-6.2)[:2+(n>2)]):chifre(p,[V(1.0+.75*i,30.4+.35*i,z),V(1.05+.75*i,29.3+.35*i,z-.1),V(1.0+.7*i,28.4+.35*i,z+.2)],.36,corno(MARF,3),5,3)
    for i in range(1+n//2):o=V(5.7,29.6-1.5*i,-1.0+.9*i);espinho(p,o,(1,.1-.25*i,.7),1.9+.35*n-.4*i,.55,mt_(E),6)
    p.espelha(de)
    for i in range(3+n//2):z=-2.6+1.9*i;espinho(p,(0,36.2-.10*(z-.4)**2,z),(0,1,.55),1.5+.25*n,.6,mt_(E),5)
    if n>=2:
        G=[[se(a,5.35+q*.55*max(0,1-abs(a)/60),5.35+q*max(0,1-abs(a)/50),4.4,y=y) for a in np.linspace(-66,66,11)] for y,q in((26.0,.6),(24.8,1.5),(23.7,1.0))];p.placa(G,escamas(R,4,B if n>2 else None),.4,avesso=lisa(CARNE,.3),beira=lisa(R,.75),fora=(0,25,2));de=len(p.Q)
        for x in(1.2,2.7,3.9):q=se(degrees(np.arctan2(x,5.6)),5.7,6.1,4.4,y=26.0);chifre(p,[q,q+V(0,.7,-.05),q+V(0,1.3,.1)],.32,corno(MARF,3),5,2)
        p.espelha(de)
    chifres(p,E,n);return p
def peitoral_dragao(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);bz=ouro(B,1);tronco(p,escamas(R,5));gola(p,escamas(R,4,B if n>1 else None),4.2,25.8,.6)
    for i in range(6): # placas da barriga
        y=21.2-i*1.5;w=2.5-.10*i;p.placa([[V(x*w,yy,-(3.35+e+.35*(1-x*x))) for x in np.linspace(-1,1,7)] for yy,e in((y,0),(y-1.0,.25),(y-1.75,.18))],osso_(rampa('3c2010 805430 c49460 ecd0a0 fff4dc')),.28,beira=lisa(MARF,.5),fora=(0,y,0))
    de=len(p.Q);p.placa([[V(x,y,z) for x,z in zip(X,Z)] for y,X,Z in((23.6,(1.2,2.8,4.2),(-3.0,-2.9,-2.0)),(21.6,(1.4,3.4,4.9),(-3.9,-3.8,-2.4)),(19.4,(2.2,3.6,4.9),(-3.8,-3.7,-2.6)),(18.0,(3.0,3.9,4.7),(-3.4,-3.3,-2.8)))],escamas(R,4,B if n>1 else None),.42,beira=bz if n>1 else lisa(R,.75),fora=(2,20,0));p.espelha(de)
    joia(p,E,(0,22.2,-4.2),1.3+.12*n);cinto(p,escamas(R,4,B),B,E=E)
    for i in range(4+(n>2)):y=23.4-i*2.3;espinho(p,(0,y,3.0),(0,.55,1),1.5+.35*n-.15*i,.62,mt_(E),5)
    de=len(p.Q);h=(0,6.5,9.2,12,14.6,17)[n];asa(p,E,(1.9,21.6,3.1),h*.42,h,n,pele_asa(L));p.espelha(de)
    if n>=4: # cauda
        p.tubo([(0,13.0,3.0),(0,10.4,5.2),(.4,7.2,6.6),(1.4,4.8,8.0),(2.8,4.4,9.6)],[1.3,1.15,.9,.6,.1],escamas(R,4),8)
        for q,h_ in(((0,11.0,5.8),1.4),((.3,8.2,7.2),1.2),((1.0,5.9,8.4),1.0)):espinho(p,q,(0,.5,1),h_,.42,mt_(E),5)
    p.em('leftArm');de=len(p.Q);manga(p,escamas(R,5));braco(p,escamas(mistura(R,NEG[1],.3),5),escamas(mistura(R,NEG[1],.45),4));bracal(p,escamas(R,4,B if n>1 else None),bz if n>1 else lisa(R,.75),18.2,13.8,.3,.4);concha(p,escamas(R,4,B if n>1 else None),bz if n>1 else lisa(R,.75),25.4,3.35+.07*n,3 if n>1 else 2)
    for z in(-1.7,-.55,.55,1.7):chifre(p,[V(8.4,12.4,z),V(8.8,11.4,z),V(8.3,10.2-.12*n,z)],.38,corno(MARF,3),5,3)
    for i in range(1+(n+1)//2):espinho(p,(6.4+.95*i,25.7-.55*i,.2),(.35+.25*i,1,.15),1.8+.42*n-.3*i,.62,mt_(E),6)
    if n>=3:
        for y in(17.4,15.6):espinho(p,(8.7,y,.5),(1,.55,.5),1.8,.45,mt_(E),5)
    p.espelha(de);return p
def calcas_dragao(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);bz=ouro(B,1) if n>1 else lisa(R,.75);coxa(p,escamas(mistura(R,NEG[1],.25),5))
    for i in range(2 if n<3 else 3):y=11.9-i*1.9;p.placa([[V(4.75+.25*i+e,yy,t*w) for t in np.linspace(-1,1,7)] for yy,e,w in((y,0,2.5),(y-1.4,.45,2.5),(y-2.4,.5,1.3))],escamas(R,4,B if n>1 else None),.3,avesso=lisa(NEG,.2),beira=bz,fora=(1,y,0));p.placa([[V(2.5+t*w,yy,-(3.05+.25*i+e)) for t in np.linspace(-1,1,7)] for yy,e,w in((y,0,2.0),(y-1.4,.4,2.0),(y-2.4,.45,.9))],escamas(R,4,B if n>1 else None),.3,avesso=lisa(NEG,.2),beira=bz,fora=(2,y,0))
    painel(p,pele_asa(L),.1,4.4,11.6,5.6 if n<3 else 4.2,3.0,.9,None,tras=True)
    p.em('leftLeg');p.placa([[se(a,2.9+e,3.05+e,3.1,cx=CXP,y=y) for a in(-46,0,46)] for y,e in((7.6,0),(6.2,.45),(4.8,.05))],escamas(R,4,B if n>2 else None),.32,beira=bz,fora=(CXP,6,0));espinho(p,(CXP,6.3,-3.5),(0,.5,-1),1.0+.25*n,.5,mt_(E),5)
    if n>=3:espinho(p,(5.6,10.8,0),(1,.6,.2),1.8,.5,mt_(E),5)
    p.espelha(0);return p
def botas_dragao(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);bz=ouro(B,1) if n>1 else lisa(R,.75);c=CXP;bota(p,escamas(R,5),escamas(R,4),lisa(NEG,.2),6.8);p.placa([[se(a,2.95,3.0,3.1,cx=c,y=y) for a in np.linspace(-60,60,5)] for y in(6.6,4,1.8)],escamas(R,4,B if n>1 else None),.3,beira=bz,fora=(c,4,0))
    for x in(-1.6,0,1.6):p.caixa((c+x,1.2,-3.6),(1.35,1.7,1.6),escamas(R,3));chifre(p,[V(c+x,1.3,-4.2),V(c+x,1.1,-5.2),V(c+x,.1,-5.9-.1*n)],.46,corno(MARF,3),5,3)
    for i in range(1+(n>2)):espinho(p,(c,3.4+2.2*i,2.7),(0,.6,1),1.3+.3*n,.5,mt_(E),5)
    if n>=2:p.placa([[se(a,3.0+e,3.15+e,3,cx=c,y=y) for a in np.linspace(-52,52,5)] for y,e in((8.4,.45),(7.4,.4),(6.4,.1))],escamas(R,4,B if n>2 else None),.32,beira=bz,fora=(c,7,2))
    if n>=4:o=V(4.8,5.6,.6);espinho(p,o,(1,.7,.7),2.6,.5,mt_(E),6)
    p.espelha(0);return p
# ====================================================== ossos e caveira: Wither
def elmo_ossos(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);O=osso_();bz=ouro(FER,1);capuz(p,pano(R),pano(NEG+4),5.2,.5,64,23.9,.9)
    G=[[se(a,5.55,5.55+e*max(0,1-abs(a)/60),4.6,y=y+.4*cos(radians(a*3))*(i==3)) for a in np.linspace(-66,66,13)] for i,(y,e) in enumerate(((35.6,-1.2),(34.0,.2),(32.0,.55),(30.0,.75)))];p.placa(G,O,.42,avesso=lisa(NEG,.1),beira=lisa(MARF,.6),fora=(0,30,2)) # testa da caveira
    de=len(p.Q);p.tubo([V(.7,30.2,-6.4),V(2.4,30.9,-6.3),V(4.2,30.2,-5.7),V(4.9,28.4,-5.0)],[.42,.55,.5,.45],O,6);p.tubo([V(4.9,28.4,-5.0),V(3.6,27.0,-5.9),V(1.6,26.8,-6.3)],[.45,.55,.4],O,6);p.placa([[V(x,y,z) for x,z in X] for y,X in((27.3,((3.2,-5.75),(4.9,-4.8),(5.5,-2.2))),(25.4,((3.4,-5.6),(4.8,-4.7),(5.4,-2.4))),(24.0,((3.2,-5.5),(4.5,-4.6),(5.0,-2.8))))],O,.36,beira=lisa(MARF,.55),fora=(0,26,0))
    for i in range(3):x=.55+1.0*i;p.caixa((x,26.0,-6.35+.12*i*i),(.72,1.35,.5),osso_(rampa('8c7c50 c8b888 f0e8c8 fffef0')))
    if n>=2:
        for i in range(3):x=.55+1.0*i;p.caixa((x,24.6,-6.25+.12*i*i),(.72,1.0,.5),osso_(rampa('8c7c50 c8b888 f0e8c8 fffef0')))
        p.tubo([V(5.0,25.6,-3.2),V(3.8,23.8,-5.3),V(0,23.5,-6.3)],[.5,.62,.62],O,6)
    if n>=3:p.caixa((2.45,28.6,-5.35),(1.0,1.0,.5),gema(rampa('0c4c8c 40a8f0 a0e8ff ffffff')),giroZ(45),luz=True)
    p.espelha(de);k=3+2*(n-1) # coroa de vértebras e espinhos
    for i,a in enumerate(np.linspace(-68,68,k)):
        q=se(a,5.3,5.3,4,y=34.4);h=(1.3+.55*n)*(1.35 if i==k//2 else 1. if i%2==0 else .7);p.tubo([q,q+V(q[0]*.06,h*.55,-.1),q+V(q[0]*.10,h,.3)],[.62,.5,.06],O,5)
    if n>=2:chifres(p,E,n)
    return p
def peitoral_ossos(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);O=osso_();tronco(p,pano(R));bz=ouro(FER,1)
    for i in range(5): # costelas
        y=22.6-i*1.75;w=4.9-.15*i;f=.55 if i<4 else 1.6
        for s_ in(1,-1):
            p.tubo([V(s_*sin(radians(a))*w+(s_*.0),y-1.1*abs(sin(radians(a)))**2+.9*(1-cos(radians(a)))*.25,-cos(radians(a))*(3.45)-.18) for a in np.linspace(8+f*8,172,9)],[.42,.52,.55,.55,.55,.55,.5,.45,.4],O,6)
    p.tubo([(0,23.4,-3.75),(0,20.6,-3.95),(0,17.6,-3.8),(0,16.4,-3.6)],[.75,.85,.7,.15],O,6)
    for i in range(7):y=23.8-i*1.65;p.caixa((0,y,3.5),(1.7,1.15,1.2),O);espinho(p,(0,y,4.0),(0,-.25,1),.9+.25*n,.4,O,5)
    de=len(p.Q);p.tubo([(.6,23.7,-3.3),(2.6,24.4,-3.0),(4.4,24.3,-1.8)],[.5,.42,.5],O,6);p.placa([[V(x,y,-z) for x,z in X] for y,X in((13.6,((.6,3.4),(3,3.5),(4.9,2.6))),(12.2,((.8,3.9),(3,4.0),(5.4,2.8))),(10.8,((1.0,3.7),(2.4,3.8),(4.4,3.0))))],O,.4,beira=lisa(MARF,.55),fora=(0,12,0));p.espelha(de);p.folha([anel(13.4,5.0,3.2,4.6),anel(11.8,5.05,3.25,4.6)],couro_(NEG+8,False),(0,12.6,0))
    # caveira do cinto
    p.sprite(['..xxxxx..','.xoooooxx','xoooooooz','xo..o..oz','xo..o..oz','xooo.oooz','.xoooooz.','..o.o.o..','..x.x.x..'],dict(x=MARF[-1],o=MARF[-2],z=MARF[1]),(0,12.4,-4.4),3.0+.2*n,.9)
    if n>=3:p.caixa((0,20.4,-4.0),(1.5,1.5,1.0),gema(rampa('0c4c8c 40a8f0 a0e8ff ffffff')),giroZ(45),luz=True)
    if n>=2:capa(p,pano(R,None,None,L),None,4.3,24.0,(0,0,11,7,5,3.6)[n],1.2,recorte=2.4)
    if n>=4:gola(p,pano(R,None,None,L),4.4,26.6,1.4)
    p.em('leftArm');de=len(p.Q);manga(p,pano(R));braco(p,pano(NEG+6),couro_(NEG+10,False))
    for x,z in((8.75,-1.1),(8.75,1.1)):p.tubo([V(x,18.6,z),V(x-.05,16.2,z*.75),V(x,13.8,z)],[.62,.42,.6],O,6)
    for y in(18.0,14.3):p.folha([anel(y,2.85,2.85,3.6,cx=CXB,k=14),anel(y-.6,2.85,2.85,3.6,cx=CXB,k=14)],couro_(NEG+14,False),(CXB,y,0))
    for z in(-1.8,-.6,.6,1.8):p.tubo([V(8.65,13.2,z),V(8.7,11.9,z),V(8.3,11.0,z)],[.36,.3,.26],O,5)
    # caveira na ombreira
    concha(p,O if n>1 else pano(R),lisa(MARF,.6),25.3,3.3+.08*n,1 if n<3 else 2)
    if n>=2:p.sprite(['.xxxxx.','xoooooz','x..o..z','x..o..z','xoo.ooz','.ooooo.','.x.x.x.'],dict(x=MARF[-1],o=MARF[-2],z=MARF[1]),(9.35+.1*n,23.2,0),3.2+.15*n,1.0,giroY(90))
    for i in range(n if n>1 else 1):z=-1.9+3.8*i/max(1,n-1) if n>1 else 0;espinho(p,(7.2,25.5,z),(.4,1,z*.12),1.5+.45*n*(1.2 if abs(z)<1 else .8),.55,O,6)
    p.espelha(de);return p
def calcas_ossos(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);O=osso_();coxa(p,pano(R),.1);p.em('leftLeg')
    painel(p,pano(R,None,None,L),.1,4.5,11.8,5.4 if n<3 else 3.8,2.95,.8,None);painel(p,pano(R,None,None,L),.1,4.5,11.8,5.4 if n<3 else 3.8,2.9,.9,None,tras=True)
    for x in(3.4,)+((1.6,) if n>1 else ()):p.tubo([V(x,11.6,-3.75),V(x,9.6,-4.15),V(x,7.2,-4.35)],[.8,.48,.75],O,6)
    p.tubo([V(5.2,11.8,0),V(5.4,9.4,0),V(5.6,7.0,0)],[.85,.5,.8],O,6);p.placa([[se(a,2.9+e,3.05+e,3,cx=CXP,y=y) for a in(-40,0,40)] for y,e in((7.0,.1),(5.7,.55),(4.5,.1))],O,.4,beira=lisa(MARF,.6),fora=(CXP,5,0))
    if n>=3:espinho(p,(CXP,5.9,-3.6),(0,.5,-1),1.5+.2*n,.5,O,5);espinho(p,(5.8,8.0,0),(1,.6,0),1.6+.2*n,.5,O,5)
    if n>=2:p.sprite(['.xxxxx.','xoooooz','x..o..z','x..o..z','xoo.ooz','.ooooo.','.x.x.x.'],dict(x=MARF[-1],o=MARF[-2],z=MARF[1]),(2.6,10.4,-4.5) if n>1 else(2.6,10,-4),1.7,.5)
    p.espelha(0);return p
def botas_ossos(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);O=osso_();c=CXP;bota(p,pano(R),couro_(NEG+8),lisa(NEG,.2),6.6)
    for x in(-1.1,1.1):p.tubo([V(c+x,7.0,-2.95),V(c+x*.85,4.6,-3.05),V(c+x,2.4,-2.95)],[.72,.42,.7],O,6)
    for x in(-1.7,-.55,.55,1.7):p.tubo([V(c+x*.7,2.1,-2.9),V(c+x,1.7,-3.9),V(c+x*1.05,.5,-4.9)],[.46,.42,.12],O,5)
    for y in(6.4,3.2):p.folha([anel(y,2.78,2.84,3.6,cx=c,k=12),anel(y-.6,2.78,2.84,3.6,cx=c,k=12)],couro_(NEG+14,False),(c,y,0))
    if n>=2:p.placa([[se(a,2.95+e,3.1+e,3,cx=c,y=y) for a in(-46,0,46)] for y,e in((8.6,.35),(7.5,.6),(6.6,.1))],O,.4,beira=lisa(MARF,.6),fora=(c,7,2))
    if n>=3:espinho(p,(4.7,6.2,.2),(1,.8,.2),1.5+.3*n,.5,O,5)
    if n>=4:espinho(p,(c,4.0,2.8),(0,.5,1),2.0,.5,O,5)
    p.espelha(0);return p
# ====================================================== mago: Astral, Arcano e Invocador
def elmo_mago(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);bz=ouro(B,1);T=pano(R,E.get('mot') if n>1 else None,E.get('fio'));capuz(p,T,ouro(B,1),5.55,.9+.05*n,47,23.4,1.6)
    p.folha([anel(33.4,4.9,4.9,4.8,-60,60,k=10),anel(25.6,4.9,4.9,4.8,-60,60,k=10)],lisa(NEG,.12),(0,30,3)) if n>=5 else None
    if n>=5:
        de=len(p.Q);p.caixa((1.95,28.6,-5.0),(1.7,.75,.4),lisa(rampa(*['%02x%02x%02x'%tuple(int(v) for v in E['cores'][k_]) for k_ in 'xoaw']),.95),giroZ(-10),luz=True);p.espelha(de)
    p.tubo([se(a,5.75,5.75,4.8,y=32.8+.35*cos(radians(a*2))) for a in np.linspace(-60,60,11)],[.36]*11,bz,6);joia(p,E,(0,33.2,-6.1),1.1+.12*n)
    if n>=2:
        k=2+n
        for a in np.linspace(-46,46,k):q=se(a,5.8,5.8,4.8,y=33.2);h=1.1+.5*n*(1-abs(a)/80);p.tubo([q,q+V(q[0]*.05,h*.5,-.1),q+V(q[0]*.08,h,0)],[.4,.34,.05],bz if E['mon'] is not MON['invocador'] else mt_(E),5)
    if n>=3: # auréola de estrelas atrás da cabeça
        r=6.2+.45*n;c=V(0,32.0,6.4);p.tubo([c+V(r*cos(a),r*sin(a),0) for a in np.linspace(-.35,pi+.35,23)],[.34]*23,bz,6,luz=n>=5)
        for i,a in enumerate(np.linspace(-.35,pi+.35,2*n-1)):q=c+V(cos(a),sin(a),0)*r;s=1.0 if i%2 else 1.6;p.caixa(q,(s,s,.7),gema(rampa(*['%02x%02x%02x'%tuple(int(v) for v in E['cores'][k_]) for k_ in 'xoaw'])),giroZ(45+degrees(a)),luz=True)
    if n>=2:veu(p,pano(L,None,None,B),26.6,23.0,5.0)
    if n>=4 and E['mon'] is MON['invocador']:chifres(p,E,n-1)
    return p
def peitoral_mago(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);bz=ouro(B,1);T=pano(R,E.get('mot') if n>1 else None,E.get('fio'));tronco(p,T,.05);tronco(p,pano(L),0) if 0 else None
    for f,z in((-1,3.3),): # frente aberta com a túnica clara por baixo
        painel(p,pano(L,None,None,B),-1.9,1.9,24.0,9.4,3.2,.55,None,k=5)
    de=len(p.Q);p.placa([[V(x,y,z) for x in(a,b)] for y,a,b,z in((24.6,1.6,3.9,-1.0),(23.6,1.5,4.2,-2.95),(19,1.6,4.4,-3.45),(13.6,1.4,4.6,-3.4))],T,.32,beira=bz,fora=(3,19,1));p.espelha(de)
    p.placa([anel(25.4,4.9,4.1,3.4,40,320),anel(24.4,5.0,3.9,3.4,34,326),anel(22.9,6.0,4.4,3.4,24,336),anel(21.6,6.4,4.7,3.4,18,342)],pano(L if n<3 else R,None,None,B),.32,avesso=pano(L),beira=bz,fora=(0,22,0)) if n>=2 else gola(p,pano(L),4.2,25.2,.4)
    if n>=2:p.tubo([se(a,5.0,4.2,3.4,y=22.8-1.4*cos(radians(a)*.7)**2) for a in np.linspace(-60,60,9)],[.3]*9,bz,5)
    joia(p,E,(0,20.6,-4.5),1.5+.18*n);brasao(p,E,(0,17.6,-4.3),1.8+.25*n,n,.4,min_=4)
    p.folha([anel(13.8,4.95,3.2,4.6),anel(12.6,5.1,3.3,4.6),anel(11.6,4.95,3.2,4.6)],pano(L,None,None,B),(0,12.6,0));p.placa([[V(x,yy,-3.75) for x in(-1.1,0,1.1)] for yy in(13.8,11.6)],ouro(B),.35,beira=bz,fora=(0,12.7,0))
    p.caixa((-3.9,10.6,-3.7),(2.2,2.8,1.3),couro_(COURO));p.caixa((-3.9,10.6,-3.75),(1.0,1.0,1.5),bz) # livro
    for x in(3.2,4.3)[:1+(n>1)]:p.tubo([(x,11.8,-3.7),(x,10.8,-3.9),(x,9.6,-3.9)],[.3,.65,.6],gema(rampa(*['%02x%02x%02x'%tuple(int(v) for v in E['cores'][k]) for k in 'xoaw'])),6,luz=True)
    if n>=3:capa(p,pano(R,E.get('mot'),E.get('fio'),B),bz,4.8,23.4,3.2 if n>3 else 5,1.9,avesso=pano(L))
    p.em('leftArm');de=len(p.Q);braco(p,pano(L),faixa(ALVO));p.folha([anel(24.2,2.25,2.25,3.4,cx=CXB,k=14),anel(21.6,2.65,2.65,3.4,cx=CXB,k=14),anel(17.4,2.85,2.95,3.2,cx=CXB+.1,k=14),anel(13.6,3.15+.10*n,3.7+.18*n,2.8,cx=CXB+.35,cz=.4,k=14)],T,(CXB,19,0));p.folha([anel(13.6,3.15+.10*n,3.7+.18*n,2.8,cx=CXB+.35,cz=.4,k=14),anel(16.4,2.42,2.42,3.6,cx=CXB,k=14)],pano(L),(CXB,18,0));p.tubo([(*se(a,3.2+.10*n,3.75+.18*n,2.8,cx=CXB+.35,cz=.4,y=13.7),) for a in np.linspace(-180,180,15)],[.32]*15,bz,5,ponta=False);p.folha([anel(24.2,2.25,2.25,3.4,cx=CXB,k=14),[V(CXB,24.4,0)]*15],T,(CXB,20,0))
    if n>=2:
        for i in range(1 if n<4 else 2):y=25.4-i*1.6;p.placa([[V(5.8+.5*i+x-.3*t*t,yy,t*(3.0+.1*i)) for t in np.linspace(-1,1,7)] for x,yy in((0,y+.1),(1.7,y-.1),(2.9,y-1.2),(3.3,y-2.4))],ouro(B) if i==0 else pano(L,None,None,B),.32,avesso=lisa(NEG,.2),beira=bz,fora=(4,y-4,0))
        joia(p,E,(8.4,25.5,0),1.0+.12*n,giroY(90))
    if n>=4: # cristais que flutuam
        for q,s in(((9.8,28.4,1.5),1.0),((11.2,26.6,-.8),.75))[:n-3]:p.tubo([V(*q)-V(0,s*1.7,0),V(*q),V(*q)+V(0,s*2.1,0)],[.05,s*.62,.05],cristal(E['chifre'][1] if E['mon'] is not MON['arcano'] else rampa('2c50a8 5c8ce4 98c4ff d8f0ff ffffff')),6,luz=True)
    p.espelha(de);return p
def calcas_mago(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);bz=ouro(B,1);T=pano(R,E.get('mot') if n>1 else None,E.get('fio'),B);coxa(p,pano(L),.2);p.em('leftLeg');c=CXP
    # saia da túnica: meia volta em cada perna
    y0=(0,5.0,4.0,3.0,2.4,1.8)[n];G=[[V(2.05+sx*sin(radians(a)) if sin(radians(a))>0 else 2.05+(2.0)*sin(radians(a)),y,-sz*np.sign(cos(radians(a)))*abs(cos(radians(a)))**.7) for a in np.linspace(-90,270,21)] for y,sx,sz in((12.0,2.75,3.05),(8.6,3.1,3.5),(y0,3.7,4.3))];p.folha(G,T,(c,8,0));p.folha([G[-1],[V(c+(q[0]-c)*.75,y0+.8,q[2]*.75) for q in G[-1]]],lisa(NEG,.2),(c,y0+5,0));p.tubo(G[-1],[.28]*21,bz,5,ponta=False)
    if n>=2:painel(p,pano(L,None,None,B),.05,1.7,11.9,y0+.9,3.35,1.0,bz)
    if n>=3:p.tubo([V(2.4,11.2,-3.5),V(3.4,9.6,-4.0),V(4.9,9.0,-3.2),V(5.5,9.8,-1.6)],[.26]*4,bz,5);p.caixa((3.4,9.2,-4.2),(.9,.9,.7),gema(rampa(*['%02x%02x%02x'%tuple(int(v) for v in E['cores'][k]) for k in 'xoaw'])),giroZ(45),luz=True)
    if n>=4:brasao(p,E,(3.4,6.4,-4.35),1.9,n,.3,min_=4)
    p.espelha(0);return p
def botas_mago(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);bz=ouro(B,1);c=CXP;bota(p,pano(C,E.get('mot') if n>2 else None,E.get('fio'),B),pano(L),lisa(COURO,.2),6.8,bico=.6);p.tubo([V(c,1.0,-5.4),V(c,1.5,-6.4),V(c,2.7,-6.5)],[.62,.4,.12],bz if n>1 else pano(L),6)
    p.placa([anel(7.6,3.15,3.2,3.4,cx=c,k=14),anel(6.8,2.85,2.9,3.4,cx=c,k=14),anel(6.0,2.75,2.8,3.4,cx=c,k=14)],pano(L,None,None,B),.25,avesso=lisa(NEG,.2),beira=bz,fora=(c,6.5,0))
    if n>=2:joia(p,E,(c,6.4,-3.2),.9+.06*n)
    if n>=3:
        for y in(4.8,3.0):p.folha([anel(y,2.72,2.78,3.6,cx=c,k=12),anel(y-.5,2.72,2.78,3.6,cx=c,k=12)],ouro(B),(c,y,0))
    if n>=4:
        for i in range(3):o=V(4.6,4.2+.5*i,.6);chato(p,[o,o+V(.8,.6+.35*i,1.3),o+V(1.1,1.5+.5*i,2.4+.2*i)],[.4,.8,.08],pena_(PRA if E['mon'] is not MON['arcano'] else DOU),bz,.22)
    p.espelha(0);return p
# ====================================================== cristal vivo: Vazio e Caos
def cr_(E):
    if E['mon'] is MON['vazio']:return cristal(rampa('0c4c48 1c9088 48dccc a8fff0 ffffff')),veios(E['placa'],rampa('0c5850 28c0b0 90fff0')),cristal(rampa('3c1064 7030b0 b070f0 e8c8ff ffffff'))
    return cristal(rampa('6c1080 b030c8 ec70f0 ffc0ff ffffff')),veios(E['placa'],rampa('0c6c70 20d0c8 b0fff8')),cristal(rampa('08585c 14a8a4 50f0dc c8fff4 ffffff'))
def drusa(p,L,mats,luz=True,esc=1.):
    for i,(o,d,h,r) in enumerate(L):
        o=V(*o);d=nz(V(*d))*h*esc;p.tubo([o,o+d*.62,o+d],[r*.82*esc,r*esc,.04],mats[i%len(mats)],5,luz=luz,torce=.0) if 0 else p.tubo([o,o+d*.62,o+d],[r*.82*esc,r*esc,.04],mats[i%len(mats)],5,luz=luz)
def elmo_cristal(E,n,nome):
    p=Peca(nome+str(n)).em('head');R,L,B,C=P_(E);K1,RO,K2=cr_(E);M=[K1,K2];domo(p,RO,5.65);volta(p,RO,29.4,24.2,5.5,4.9,a0=52,esp=.32,beira=lisa(R,.7),dr=.5);r=np.random.RandomState(5)
    # máscara facetada, com fenda acesa
    p.placa([[se(a,5.6,5.6+e*max(0,1-abs(a)/55),4.0,y=y) for a in(-60,-34,0,34,60)] for y,e in((32.8,.3),(31.0,1.0),(29.6,.9))],RO,.45,beira=lisa(R,.75),fora=(0,30,2));p.placa([[se(a,5.35,5.4+e*max(0,1-abs(a)/45),3.8,y=y) for a in(-58,-30,0,30,58)] for y,e in((27.2,.9),(25.4,1.3),(23.8,.5))],RO,.45,beira=lisa(R,.75),fora=(0,26,2))
    de=len(p.Q);p.placa([[V(1.0,28.9,-5.85),V(4.3,29.3,-5.0)],[V(1.3,27.9,-5.8),V(4.2,28.3,-5.0)]],K1,.2,fora=(2,28,0),luz=True) if n>=3 else None
    drusa(p,[((5.4,29.2-1.6*i,-1.6+1.1*i),(1,.55-.35*i,.35+.15*i),1.9+.45*n-.4*i,.72) for i in range(1+(n+1)//2)],M);p.espelha(de)
    k=3+n;L_=[]
    for i in range(k):a=radians(-75+150*i/(k-1));h=(2.2+.95*n)*(1-.42*abs(sin(a)))*(1 if i%2 else .72);L_.append(((4.0*sin(a),34.8-.9*abs(sin(a)),-3.2*cos(a)+.6),(.62*sin(a),1,-.12+.2*(i%2)),h,.62+.07*n))
    drusa(p,L_,M)
    if n>=3:drusa(p,[((2.6*sin(a),34.6,2.2+1.2*cos(a)),(.45*sin(a),1,.55),2.4+.6*n,.8) for a in(-1.2,0,1.2)],M[::-1])
    if n>=4:chifres(p,{**E},n-1)
    return p
def peitoral_cristal(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=P_(E);K1,RO,K2=cr_(E);M=[K1,K2];tronco(p,pano(C));be=lisa(R,.72) if n<2 else ouro(B,1)
    de=len(p.Q) # placas de rocha facetadas
    for P in([(.25,23.4,-3.3),(3.9,23.6,-2.6),(4.9,20.2,-3.0),(1.6,18.9,-4.2)],[(1.6,18.6,-4.0),(4.9,19.9,-2.9),(4.7,16.0,-2.9),(.9,15.4,-3.7)],[(.4,15.1,-3.6),(4.7,15.7,-2.8),(4.8,12.9,-3.0),(.2,12.6,-3.5)]):p.placa([[V(*P[0]),V(*P[1])],[V(*P[3]),V(*P[2])]],RO,.5,beira=be,fora=(2,18,0))
    for P in([(.2,23.6,3.0),(4.1,23.6,2.6),(4.9,18.8,3.0),(.2,18.0,3.6)],[(.2,17.7,3.5),(4.9,18.4,3.0),(4.7,12.8,3.0),(.2,12.6,3.3)]):p.placa([[V(*P[0]),V(*P[1])],[V(*P[3]),V(*P[2])]],RO,.45,beira=be,fora=(2,18,0))
    p.espelha(de);s=1.0+.16*n;p.tubo([V(0,20.2-2.0*s,-4.0),V(0,20.6,-4.5),V(0,20.6+2.2*s,-4.0)],[.05,1.05*s,.05],K1,6,luz=True);cinto(p,pano(L,None,None,B),B,E=E)
    drusa(p,[((x,24.0,2.2),(x*.16,1,.5),1.5+.42*n*(1-.1*abs(x)),.62) for x in(-3.4,-1.7,0,1.7,3.4)[(n<3):(5 if n>2 else 4)]],M);drusa(p,[((x,22.0-1.8*abs(x)*.3-q*3,3.4),(x*.22,.45,1),1.3+.4*n,.7) for q in range(1+n//3) for x in(-2.2,0,2.2)],M[::-1])
    if n>=4:capa(p,pano(L if E['mon'] is MON['vazio'] else E['seda2'] if E.get('seda2') is not None else L,'estrela',E.get('fio'),B),None,4.2,23.6,5,1.4,recorte=2.6,avesso=pano(C))
    p.em('leftArm');de=len(p.Q);manga(p,pano(C));braco(p,pano(C),RO);bracal(p,RO,be,18.1,13.8,.35,.3);drusa(p,[((8.7,17.4-1.7*i,-.6+.7*i),(1,.75,.2*i-.2),1.2+.36*n,.55) for i in range(1+n//2)],M);concha(p,RO,be,25.2,3.3+.06*n,1 if n<3 else 2)
    Z=((0,0),(-1.6,-.25),(1.6,-.2),(-.7,.6),(.9,.7))[:2+n//2+(n>4)];drusa(p,[((7.2+.6*x,25.0-.2*abs(z)-.4*x,z),(.55+.45*x,1,z*.22),(2.3+.72*n)*(1-.13*i),.72+.05*n) for i,(z,x) in enumerate(Z)],M)
    if n>=5:drusa(p,[((10.6,28.6,2.0),(0,1,0),1.7,.5),((10.6,28.6,2.0),(0,-1,0),1.3,.5)],[K1]) # um estilhaço que flutua
    p.espelha(de);return p
def calcas_cristal(E,n,nome):
    p=Peca(nome+str(n));R,L,B,C=P_(E);K1,RO,K2=cr_(E);M=[K1,K2];be=lisa(R,.72) if n<2 else ouro(B,1);coxa(p,pano(C),.08)
    for i in range(1 if n<2 else 2):
        y=12.0-i*2.6;q=.35*i
        for P in([(.4,y,-3.1-q),(4.5,y,-2.9-q),(4.2,y-3.0,-3.4-q),(1.4,y-3.8,-3.8-q)],[(.4,y,3.0+q),(4.5,y,2.8+q),(4.2,y-3.0,3.3+q),(1.4,y-3.8,3.7+q)],[(4.8+q,y,-2.5),(4.8+q,y,2.5),(5.3+q,y-3.4,1.3),(5.3+q,y-2.9,-1.7)]):p.placa([[V(*P[0]),V(*P[1])],[V(*P[3]),V(*P[2])]],RO,.42,avesso=lisa(NEG,.15),beira=be,fora=(2,y,0))
    p.em('leftLeg');drusa(p,[((5.2,10.6-1.6*i,-.8+.9*i),(1,.8,.1),1.2+.35*n,.55) for i in range(1+n//2)],M);p.placa([[V(.5,7.4,-3.1),V(CXP,7.8,-3.7),V(3.7,7.4,-3.1)],[V(.7,4.6,-3.0),V(CXP,4.2,-3.4),V(3.5,4.6,-3.0)]],RO,.4,beira=be,fora=(CXP,6,0));drusa(p,[((CXP,6.4,-3.5),(0,.6,-1),.9+.3*n,.55)],[K2 if n<3 else K1])
    if n>=3:painel(p,pano(L,None,None,B),.1,1.9,11.8,4.6,3.6,.9,None)
    p.espelha(0);return p
def botas_cristal(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=P_(E);K1,RO,K2=cr_(E);M=[K1,K2];be=lisa(R,.72) if n<2 else ouro(B,1);c=CXP;bota(p,pano(C),RO,lisa(NEG,.15),6.6)
    p.placa([[V(c-2.0,7.4,-2.7),V(c,8.2,-3.3),V(c+2.0,7.4,-2.7)],[V(c-2.3,4.6,-2.9),V(c,4.8,-3.7),V(c+2.3,4.6,-2.9)],[V(c-2.0,1.8,-2.8),V(c,1.6,-3.4),V(c+2.0,1.8,-2.8)]],RO,.4,beira=be,fora=(c,4,0));p.placa([[V(4.75,7.2,-2.0),V(4.9,7.6,.2),V(4.7,7.0,2.0)],[V(5.0,3.6,-1.6),V(5.1,3.2,.2),V(5.0,3.6,1.6)]],RO,.36,beira=be,fora=(c,5,0))
    drusa(p,[((5.0,6.4-1.5*i,.2+.6*i),(1,.95,.25),1.2+.35*n,.52) for i in range(1+(n>1)+(n>3))],M);drusa(p,[((c+x,1.5,-3.4),(x*.2,.5,-1),.8+.22*n,.5) for x in(-1.3,0,1.3)],M[::-1])
    if n>=3:drusa(p,[((c,4.4,2.7),(0,.8,1),1.8+.2*n,.58)],[K1])
    p.espelha(0);return p
# ---------- quem veste o quê ----------
def _con(s):return {t:globals()[t+'_'+s] for t in('elmo','peitoral','calcas','botas')}
FAMILIA={e:_con(s) for s,L in dict(viking='gelo terra',cavaleiro='luz guardiao',romano='raio guerreiro',ninja='sombra vento assassino',mar='agua',cacador='veneno arqueira',dragao='dragao',ossos='wither',mago='astral arcano invocador',cristal='vazio caos').items() for e in L.split()}
