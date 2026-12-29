# 7.2: os três ceifadores, cada um com o próprio corpo, esculpidos do zero: osso, pano, raiz e ouro. As mãos são ossos à parte,
# com os dedos fechados em volta do cabo; quem as vira para a foice é o jogo (CorpoMonstro). Roda sozinho, chamado por porta.py depois de empunha.py
import os,struct,sys,numpy as np;from math import *;from PIL import Image
RAIZ=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))+'/src/main/resources/';AS=RAIZ+'assets/swordmasters/'
V=lambda *a:np.array(a,float)
def nz(v):v=np.array(v,float);return v/(np.linalg.norm(v)+1e-9)
def hexa(c):return [int(c[i:i+2],16) for i in(0,2,4)]
class Corpo:
    def __init__(s,sem):s.r=np.random.RandomState(sem);s.O=[];s.Q={};s.M=[];s.luz=set();s.at=None;s.t=None
    def osso(s,n,pai,piv,rot=(0,0,0)):s.O.append((n,pai,piv,rot));s.Q[n]=[];s.at=n;return s
    def em(s,n):s.at=n;return s
    def cor(s,nome,cores,estilo='osso',aceso=False):
        """material: cores do escuro ao claro e como elas se misturam"""
        i=len(s.M);s.M.append((nome,[hexa(c) for c in cores.split()],estilo));s.luz|={i} if aceso else set();return i
    def q(s,p,m,fora=None):
        p=np.array(p,float);n=np.cross(p[2]-p[0],p[3]-p[1])
        if np.linalg.norm(n)<1e-7:return
        if fora is not None and n@(p.mean(0)-fora)<0:p=p[::-1]
        if s.t is not None:p=s.t(p)
        s.Q[s.at].append((p,m))
    # ---- formas
    def caixa(s,c,t,m,R=None,topo=1.,fundo=1.):
        c=V(*c);h=V(*t)/2;P=np.array([[x*(topo if y<0 else fundo),y,z*(topo if y<0 else fundo)] for y in(-1,1) for z in(-1,1) for x in(-1,1)])*h
        if R is not None:P=P@R.T
        P=P+c
        for f in((0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3)):s.q(P[list(f)],m,c)
    def tubo(s,L,R,m,n=6,pontas=True,achata=1.,cima=(0,0,1)):
        """um tubo que passa por estes pontos, com estes raios"""
        L=[V(*p) for p in L];R=list(R) if hasattr(R,'__len__') else [R]*len(L);A=[];u=None
        for i,p in enumerate(L):
            d=nz(L[min(i+1,len(L)-1)]-L[max(i-1,0)])
            if u is None:u=nz(np.cross(d,cima)) if np.linalg.norm(np.cross(d,cima))>.05 else nz(np.cross(d,(1,0,0)))
            u=nz(u-d*(u@d));w=np.cross(d,u);A.append([p+R[i]*(cos(a)*u+sin(a)*achata*w) for a in np.arange(n)*2*pi/n+pi/n])
        for a,b,p,k in zip(A,A[1:],L,L[1:]):
            for j in range(n):s.q([a[j],a[(j+1)%n],b[(j+1)%n],b[j]],m,(p+k)/2)
        if pontas:
            for a,p,o in((A[0],L[0],L[1]),(A[-1],L[-1],L[-2])):
                for j in range(0,n-2,2):s.q([a[0],a[j+1],a[(j+2)%n],a[(j+3)%n] if j+3<n else a[0]],m,o)
        return A
    def bola(s,c,r,m,n=8,k=5,R=None,lo=0,hi=pi):
        c=V(*c);r=V(*(r if hasattr(r,'__len__') else (r,)*3));P=[[V(sin(t)*cos(a),-cos(t),sin(t)*sin(a))*r for a in np.arange(n)*2*pi/n] for t in np.linspace(lo,hi,k+1)]
        if R is not None:P=[[R@p for p in l] for l in P]
        for a,b in zip(P,P[1:]):
            for j in range(n):s.q([a[j]+c,a[(j+1)%n]+c,b[(j+1)%n]+c,b[j]+c],m,c)
    def gume(s,L,larg,esp,m,fio,lado,passa=.62):
        """lâmina curva: segue os pontos; lado é para onde o fio aponta em cada um; o fio é a faixa clara"""
        L=[V(*p) for p in L];k=len(L);X=V(1,0,0)
        for i in range(k-1):
            for z in(-1,1):
                A=[]
                for j in(i,i+1):
                    d=nz(lado[j]);w=larg[j];e=esp*(.35+.65*w/max(larg));A.append((L[j]-d*w*.22+X*z*e*.5,L[j]+d*w*.12+X*z*e,L[j]+d*w*passa+X*z*e*.55,L[j]+d*w))
                a,b=A;c=(L[i]+L[i+1])/2
                for t,mm in((0,m),(1,m),(2,fio)):s.q([a[t],a[t+1],b[t+1],b[t]],mm,c+(a[t]+b[t+1])/2-(a[t]+b[t+1])/2-X*z*9)
            a=[L[j]-nz(lado[j])*larg[j]*.22 for j in(i,i+1)];e=[esp*(.35+.65*larg[j]/max(larg))*.5 for j in(i,i+1)];s.q([a[0]-X*e[0],a[0]+X*e[0],a[1]+X*e[1],a[1]-X*e[1]],m,(L[i]+L[i+1])/2+nz(lado[i])*3)
    def pano(s,G,m,avesso=None,fora=None):
        """malha de pontos [linha][coluna]; o avesso fica um fio para dentro"""
        c=np.mean([np.mean(l,0) for l in G],0) if fora is None else V(*fora)
        for a,b in zip(G,G[1:]):
            for j in range(len(a)-1):
                p=[a[j],a[j+1],b[j+1],b[j]];s.q(p,m,c)
                if avesso is not None:
                    n=nz(np.cross(V(*p[2])-p[0],V(*p[3])-p[1]));n=n if n@(np.mean(p,0)-c)>0 else -n;s.q([V(*x)-n*.16 for x in p][::-1],avesso,np.mean(p,0)+n*9)
    # ---- ossos do esqueleto
    def longo(s,a,b,r,m,no=1.7):
        """osso comprido: fino no meio e grosso nas juntas"""
        a,b=V(*a),V(*b);d=b-a;s.tubo([a,a+d*.10,a+d*.25,a+d*.75,a+d*.90,b],[r*no*.8,r*no,r,r*.94,r*no*.92,r*no*.7],m,7)
    def mao(s,m,R=1.25,l=1,garra=None,g=1.):
        """a mão fechada: o cabo é o eixo y, o pulso vem de +z; l=-1 espelha. O dedo de cima é o mais perto da lâmina"""
        s.bola((0,0,(R+2.3)*1.),.95*g,m,6,4)
        for i,y in enumerate((-1.75,-.6,.55,1.65)):
            y*=g;k=(1.,1.08,1.04,.9)[i];r=.42*g
            s.tubo([(.25*l,y*.35,R+2.1),(.9*l,y*.8,R+1.1),(l*(R+.45),y,.75)],[r*.9,r*1.05,r*1.2],m,5) # dorso
            arco=[(cos(t)*(R+.42)*l,y+.08*j,sin(t)*(R+.42)) for j,t in enumerate(np.radians((24,-28,-78,-124*k-8,-168*k)))]
            for a,b in zip(arco,arco[1:]):s.tubo([a,b],[r*1.12,r*.86],m,5) # falanges
            if garra is not None:s.tubo([arco[-1],(arco[-1][0]*.99-.15*l,arco[-1][1]+.05,arco[-1][2]+1.15*g)],[r*.8,.08],garra,4)
        s.tubo([(.2*l,-.5*g,R+1.9),(-.95*l,-1.7*g,R+.7),(-(R+.45)*l,-2.1*g,-.3),(-(R*.55)*l,-2.2*g,-(R+.45))],[.5*g,.5*g,.44*g,.34*g],m,5) # polegar
    def cranio(s,c,e,m,oco,olho,boca=.25,dentes=8,largo=1.):
        c=V(*c);p=lambda x,y,z:c+V(x*largo,y,z)*e
        s.bola(p(0,-1.2,.6),(3.1*largo*e,3.*e,3.5*e),m,10,6);s.caixa(p(0,.6,-1.5),(4.4*largo*e,2.4*e,2.8*e),m,topo=1.12,fundo=.82);s.caixa(p(0,-1.62,-2.75),(5.2*largo*e,.62*e,1.1*e),m) # testa, face, supercílio
        for l in(-1,1):
            s.caixa(p(l*1.24,-.42,-3.02),(1.8*largo*e,1.6*e,.5*e),oco,rz(l*.14));s.caixa(p(l*1.2,-.36,-3.28),(.86*largo*e,.74*e,.14*e),olho);s.tubo([p(l*2.5,.45,-1.9),p(l*2.95,.55,-.2),p(l*2.7,.1,1.)],[.5*e,.42*e,.3*e],m,5) # órbita, olho, maçã do rosto
        s.caixa(p(0,1.,-3.02),(.85*e,1.*e,.3*e),oco,topo=.45);s.caixa(p(0,1.75,-1.9),(3.3*largo*e,.7*e,2.2*e),m,fundo=.92)
        for i in range(dentes):
            x=(i-(dentes-1)/2)*3.*largo/dentes;z=-2.95+.12*x*x;s.caixa(p(x,2.3,z),(.3*e,.62*e,.3*e),m,fundo=.7);s.caixa(p(x,2.72+boca*2.2,z+.12),(.3*e,.55*e,.3*e),m,topo=.7)
        s.caixa(p(0,3.35+boca*2.2,-1.8),(3.3*largo*e,.95*e,2.3*e),m,fundo=.72)
        for l in(-1,1):s.tubo([p(l*1.75,3.2+boca*2.2,-1.),p(l*2.2,2.5+boca*1.5,.5),p(l*2.2,.6,.9)],[.42*e,.45*e,.35*e],m,5)
        s.caixa(p(0,2.6+boca,-1.4),(2.6*largo*e,1.1*e,1.6*e),oco)
    def costelas(s,y0,n,passo,rx,rz_,m,abre=.14,zc=0,r=.36,afina=.12):
        for i in range(n):
            f=1-abs(i-1.6)*afina
            for l in(-1,1):
                P=[(l*rx*f*sin(t),y0+i*passo+1.5*sin(t*.5)**2,zc+rz_*f*cos(t)) for t in np.linspace(.12,pi*(1-abre),8)];s.tubo(P,[r*1.15,r*1.1,r,r,r,r*.95,r*.85,r*.7],m,5)
    def coluna(s,L,r,m):
        L=[V(*p) for p in L]
        for i,(a,b) in enumerate(zip(L,L[1:])):
            d=nz(b-a);c=(a+b)/2;t=np.linalg.norm(b-a);s.tubo([a+d*t*.12,c,b-d*t*.12],[r,r*.78,r],m,6);z=nz(V(0,0,1)-d*d[2]);s.tubo([c,c+z*r*2.1+d*.4],[r*.45,r*.18],m,4)
            for l in(-1,1):s.tubo([c,c+V(l*r*1.8,-.1,.3)],[r*.38,r*.16],m,4)
    # ---- sai do forno
    def fecha(s,n,arma=None):
        W=256;P=32;linhas=(len(s.M)+W//P-1)//(W//P);H0=0;tx=np.zeros((linhas*P,W,4),np.uint8)
        for i,(nm,C,e) in enumerate(s.M):
            y,x=i//(W//P)*P,i%(W//P)*P;tx[y:y+P,x:x+P,:3]=s.pele(C,e);tx[y:y+P,x:x+P,3]=255
        lz=np.zeros_like(tx)
        for i in s.luz:y,x=i//(W//P)*P,i%(W//P)*P;lz[y:y+P,x:x+P]=tx[y:y+P,x:x+P]
        velha=vl=None
        if arma:velha,vl,Qa,Qb=arma;H0=velha.shape[0]
        h=tx.shape[0];H=H0+h;T=np.zeros((H,W,4),np.uint8);L=np.zeros_like(T);T[H0:]=tx;L[H0:]=lz
        if arma:T[:H0]=velha;L[:H0]=vl
        nomes=[o[0] for o in s.O];O=[];B=[]
        for nm,pai,piv,rot in s.O:
            D=[];G=[]
            for p,m in s.Q[nm]:
                a,b=(np.linalg.norm(p[1]-p[0])+np.linalg.norm(p[2]-p[3]))/2,(np.linalg.norm(p[3]-p[0])+np.linalg.norm(p[2]-p[1]))/2;a,b=min(P-1,max(1,a*1.6)),min(P-1,max(1,b*1.6));u0,v0=m%(W//P)*P+s.r.randint(0,int(P-a)) if P-a>=1 else m%(W//P)*P,m//(W//P)*P+(s.r.randint(0,int(P-b)) if P-b>=1 else 0)+H0
                nn=nz(np.cross(p[2]-p[0],p[3]-p[1]));l=[]
                for k,(du,dv) in enumerate(((0,0),(a,0),(a,b),(0,b))):l+=[*p[k],(u0+du)/W,(v0+dv)/H]
                l+=list(nn);D.append(l)
                if m in s.luz:G.append(l)
            if arma and nm=='arma' and Qa is not None:
                for src,dst in((Qa,D),(Qb,G)):
                    for q in src:
                        q=np.array(q,float)
                        for k in range(4,20,5):q[k]*=H0/H
                        dst.append(list(q))
            O.append((nm,nomes.index(pai) if pai else -1,(*piv,*rot),D));B.append((nm,nomes.index(pai) if pai else -1,(*piv,*rot),G))
        grava(AS+f'malhas/monstro/{n}.bin',O);grava(AS+f'malhas/brilho/{n}.bin',B);Image.fromarray(T).save(AS+f'textures/entity/{n}.png');Image.fromarray(L).save(AS+f'textures/entity/brilho/{n}.png');return sum(len(o[3]) for o in O)
    def pele(s,C,e):
        r=s.r;P=32;y,x=np.mgrid[:P,:P];n=len(C)
        if e=='osso':v=.55+.22*r.rand(P,P)+.18*np.sin(x*.9+r.rand()*6)*.5;v-=.35*(r.rand(P,P)<.05);v-=.28*((np.abs((x*3+y*2)%23-11)<.8)&(r.rand(P,P)<.55))
        elif e=='pano':f=r.rand(P);v=.3+.38*np.repeat(f[None],P,0)+.16*r.rand(P,P);v+=.18*(np.roll(f,1)[None]<f[None]-.35)
        elif e=='metal':v=.45+.4*((y%8)<2)-.25*((y%8)==7)+.16*r.rand(P,P)
        elif e=='casca':f=r.rand(P);v=.25+.4*np.repeat(f[None],P,0)+.2*r.rand(P,P);v-=.3*(r.rand(P,P)<.10)
        elif e=='musgo':b=np.kron(r.rand(16,16),np.ones((2,2)));v=.2+.5*b+.3*r.rand(P,P)
        elif e=='luz':v=.45+.55*np.kron(r.rand(8,8),np.ones((4,4)))*.7+.2*r.rand(P,P)
        else:v=.5+.2*r.rand(P,P)
        i=np.clip((v*n).astype(int),0,n-1);return np.array(C,np.uint8)[i]
def rx(a):c,s=cos(a),sin(a);return np.array([[1,0,0],[0,c,-s],[0,s,c]])
def ry(a):c,s=cos(a),sin(a);return np.array([[c,0,s],[0,1,0],[-s,0,c]])
def rz(a):c,s=cos(a),sin(a);return np.array([[c,-s,0],[s,c,0],[0,0,1]])
def le(p):
    b=open(p,'rb').read();n,i=struct.unpack_from('>i',b)[0],4;O=[]
    for _ in range(n):
        l=struct.unpack_from('>h',b,i)[0];nm=b[i+2:i+2+l].decode();i+=2+l;pai=struct.unpack_from('>h',b,i)[0];i+=2;f=struct.unpack_from('>6f',b,i);i+=24;k=struct.unpack_from('>i',b,i)[0];i+=4;O.append((nm,pai,f,np.frombuffer(b,'>f4',k*23,i).reshape(k,23).astype(float)));i+=k*92
    return O
def grava(p,O):
    b=struct.pack('>i',len(O))
    for nm,pai,f,Q in O:e=nm.encode();b+=struct.pack('>h',len(e))+e+struct.pack('>h',pai)+struct.pack('>6f',*f)+struct.pack('>i',len(Q))+np.array(Q,'>f4').tobytes()
    open(p,'wb').write(b)
def foice(s,pv,cabo,laco,osso,lam,fio,gema,comprido=(-19,20),raio=.95,**k):
    """o cabo passa pela origem do osso da arma, em pé: a lâmina para cima (-y) e para a frente (-z)"""
    x,y,z=pv;a,b=comprido;p=lambda *q:V(x+q[0],y+q[1],z+q[2])
    s.tubo([p(sin(t*3)*.25,a+(b-a)*t,cos(t*4)*.2-.2) for t in np.linspace(0,1,9)],[raio*.86,raio*.9,raio,raio,raio*1.04,raio,raio,raio*.95,raio*1.1],cabo,8)
    for t in(-7.5,-6.6,6.2,7.1,13):s.tubo([p(0,t-.35,-.05),p(0,t+.35,-.05)],raio*1.28,laco,8)
    s.tubo([p(0,b-.4,0),p(0,b+1.2,0),p(0,b+3.6,0)],[raio*1.5,raio*1.25,.1],osso,6)
    return p
# ---------- Crepúsculo: alto, magro, encapuzado; asas de pano rasgado e uma lua nas costas ----------
def crepusculo():
    s=Corpo(11);osso=s.cor('osso','6d6480 9c92ac c9c0d2 efe9f2');esc=s.cor('oco','07040d 0c0716','liso');olho=s.cor('olho','c98aff f0d8ff ffffff','luz',True)
    pano=s.cor('pano','0d0818 170f2a 22163c 2f1f52','pano');claro=s.cor('forro','3a2468 4f3190 6a45b8','pano');tira=s.cor('barra','6a3fc0 8f5fe6 b98cff','metal');prata=s.cor('prata','4a4f66 727a96 a5aec8 dde4f4','metal');lua=s.cor('lua','a878ff cfa8ff f4e6ff','luz',True);noite=s.cor('noite','140b26 1e1138','pano')
    s.osso('raiz',None,(0,24,0)).osso('corpo','raiz',(0,-2,0))
    s.coluna([(0,-3.5,1),(0,-1.5,1.5),(0,.5,1.9),(0,2.5,1.9),(0,4.5,1.5),(0,6.5,1.)],.85,osso);s.costelas(-2.4,5,1.75,4.3,3.4,osso,zc=-.8,r=.40);s.tubo([(0,-1.8,-4.3),(0,1.,-4.7),(0,3.4,-4.4)],[.7,.6,.35],osso,5)
    for l in(-1,1):s.tubo([(l*.6,-2.4,-3.6),(l*3,-3.2,-2.6),(l*6,-3.,-.6)],[.42,.5,.62],osso,5)
    # capa aberta na frente: gola alta e ombros de pano
    for l in(-1,1):
        G=[[V(l*(1.6+5.9*sin(t)*k),-4.6+h+1.3*sin(t)**2*k,1.2+3.6*cos(t)*k-(.9*(1-cos(t)))) for t in np.linspace(0,2.35,7)] for h,k in((-1.6,.62),(0,.95),(2.4,1.22),(5.2,1.34),(8.6,1.28))];s.pano(G,pano,noite,(0,2,-.5))
        s.tubo([G[0][j] for j in range(7)],.34,tira,5,cima=(0,1,0));s.tubo([G[i][6] for i in range(5)],.32,tira,5)
        for k,(e,m) in enumerate(((1.,prata),(.72,tira))): # ombreira em lua crescente
            L=[V(l*(7.2+3.1*e*sin(t)),-3.6-3.4*e*cos(t)-k*.5,-.2) for t in np.linspace(-1.9,1.5,9)];s.tubo(L,[.12,.5,.8,.95,1.,.92,.75,.45,.1],m,6,cima=(0,0,1),achata=1.7)
    s.osso('cabeca','corpo',(0,-4,0));s.t=lambda p:p+V(0,.9,-1.1);s.cranio((0,-5.6,.2),1.12,osso,esc,olho,.18,largo=.92);s.t=None
    H=[];pf=((-5.6,-6.4,4.5,6.),(-5.2,-6.8,4.9,6.4),(-3,-7.3,5.1,6.4),(0,-7.2,5.,5.9),(2.8,-6.8,4.2,4.9),(5.4,-7.4,2.9,3.3),(8.,-9.2,1.6,1.7),(10.2,-11.4,.15,.15))
    for z,y,a,b in pf:H.append([V(a*sin(t),y-b*cos(t)*(1.18 if cos(t)>0 else .86)-(1.4*max(0,cos(t))**6 if z<-4 else 0),z-(1.5*max(0,cos(t)) if z<-4 else 0)+(.9*max(0,-cos(t)) if z<0 else 0)) for t in np.linspace(-2.75,2.75,13)])
    s.pano(H,pano,noite,(0,-6.5,0));s.tubo(H[0],.42,tira,5,cima=(0,0,1));s.caixa((0,-14.6,-6.9),(1.,1.,.5),lua,rz(pi/4))
    # saia em seis partes, em farrapos
    s.osso('manto','corpo',(0,6,0));s.tubo([V(4.*cos(t),6.6,3.*sin(t)+.4) for t in np.linspace(0,2*pi,13)],.62,prata,5,False,cima=(0,1,0));s.caixa((0,6.9,-3.),(2.,2.,.7),lua,rz(pi/4));s.caixa((0,6.9,-2.8),(2.9,2.9,.5),prata,rz(pi/4))
    for k in range(6):
        a0=-pi/2+k*pi/3-pi/6;s.osso(f'tira{k}','manto',(3.4*cos(a0+pi/6),7,2.6*sin(a0+pi/6)+.4))
        for c,(e,m) in enumerate(((1,pano),(.8,claro))):
            for d in range(3):
                a=a0+pi/3*(d+.5)/3+(.12 if c else 0);f=s.r.uniform(15,24)*(1 if c==0 else .84);w=.27;G=[]
                for h in np.linspace(0,1,7):R=(3.9+3.4*h**.8+.5*sin(h*7+k+d))*e;ww=w*(1-.75*max(0,h-.6)/.4);G.append([V(R*1.08*cos(a+o),7+f*h,R*.88*sin(a+o)+.4+.7*h) for o in(-ww,0,ww)])
                s.pano(G,m,noite,(0,14,.4))
    braco(s,osso,14,prata,None);p=None
    s.osso('halo','corpo',(0,-7,7.5)) # a lua crescente
    for m,e,r0,k in((prata,.9,13.2,0.),(lua,1.2,12.3,.75)):
        O_=[V(cos(t)*r0,-10+sin(t)*r0,7.5) for t in np.linspace(pi/2-2.05,pi/2+2.05,19)];a_=O_[0]
        I=[V(sin(-u)*-1*0+cos(t)*a_[0]/cos(pi/2-1.72)*(1-k*.05),0,7.5) for t,u in zip(np.linspace(pi/2-1.72,pi/2+1.72,19),range(19))];R_=abs(a_[0]/cos(pi/2-1.72));cy=a_[1]-R_*sin(pi/2-1.72);I=[V(cos(t)*R_,cy+sin(t)*R_*(1-k*.0)+k*.8*sin(t)*(1 if sin(t)>0 else 0),7.5) for t in np.linspace(pi/2-1.72,pi/2+1.72,19)]
        for i in range(18):
            c=(O_[i]+I[i+1])/2
            for z in(-e/2,e/2):s.q([O_[i]+V(0,0,z),O_[i+1]+V(0,0,z),I[i+1]+V(0,0,z),I[i]+V(0,0,z)],m,c-V(0,0,z)*9)
            for X in(O_,I):s.q([X[i]+V(0,0,-e/2),X[i+1]+V(0,0,-e/2),X[i+1]+V(0,0,e/2),X[i]+V(0,0,e/2)],m,c)
    for l,nm in((-1,'asa_d'),(1,'asa_e')): # asas de pano em farrapos
        s.osso(nm,'corpo',(l*2.5,-1,3.6))
        for i,(g,c) in enumerate(((-.62,17),(-.18,19),(.28,17),(.74,13))):
            d=V(l*cos(g),sin(g),.32);e=V(-l*sin(g)*.4,1,0);b=V(l*2.5,-1+i*1.1,3.8+i*.25);s.tubo([b,b+d*c*.5+V(0,-1.6,0),b+d*c],[.5,.36,.12],osso,5)
            G=[[b+d*c*h+V(0,-1.6*4*h*(1-h),0)+e*w*(5.4*(1-h)**.6+.4)*(1+.18*sin(h*13+i)) for w in(0,.5,1)] for h in np.linspace(0,1,7)];s.pano(G,pano if i%2==0 else noite,claro,(0,0,-20))
    return s
# ---------- Podridão: curvado, com crânio de cervo, pernas, raízes e cogumelos nas costas ----------
def podridao():
    s=Corpo(23);osso=s.cor('osso','5e5738 8a8052 b5aa74 d9d0a0');esc=s.cor('oco','0b0d04 141806','liso');olho=s.cor('olho','a8f048 e4ff9a ffffff','luz',True);casca=s.cor('casca','2a1d10 3f2d18 573f22 6f5430','casca');musgo=s.cor('musgo','2c4a14 3f6a1c 5a9026 7fb83a','musgo');podre=s.cor('podre','3a3a1a 52521f 6d6a2c','musgo')
    chapeu=s.cor('chapeu','7a2a4a a83c5c d0607a','musgo');pinta=s.cor('pinta','e8f0c0 ffffff','liso');lamela=s.cor('lamela','b8a878 d8caa0','pano');cor=s.cor('coracao','4fae1c 8fe03c d8ff8a','luz',True);ferro=s.cor('ferrugem','3c2418 6a3a20 95552c b87a48','musgo');corte_=s.cor('fio','8a8468 c8c4a4 eeeacb','metal')
    s.osso('raiz',None,(0,24,0)).osso('corpo','raiz',(0,8,1))
    s.coluna([(0,8.5,2),(0,6.3,2.9),(0,4,3.7),(0,1.6,4.2),(0,-.9,4.2),(0,-3.3,3.4),(0,-5.2,1.6),(0,-6.4,-.8),(0,-6.9,-3.2)],1.25,osso)
    s.costelas(-4.4,5,2.25,6.3,5.6,osso,abre=.10,zc=-1.2,r=.58,afina=.07);s.tubo([(0,-3.6,-6.6),(0,0,-7.2),(0,3.4,-6.6)],[.95,.8,.45],osso,6)
    s.bola((.4,1.2,-1.6),(2.5,2.9,2.3),cor,9,6)
    for a in range(7):t=a*.9;s.tubo([(.4+2.3*cos(t),1.2+2.4*sin(t),-1.6),(3.6*cos(t+.4),1.+4.2*sin(t+.3),-1.),(5.4*cos(t+.7),.4+5.4*sin(t+.5),-.6)],[.42,.32,.2],casca,5) # raízes presas no coração
    for l in(-1,1):s.tubo([(l*.8,-5.,-5.4),(l*4,-6.,-4),(l*8,-5.2,-1)],[.6,.7,.9],osso,6);s.bola((l*2.8,8.4,1.4),(3.,2.,2.4),osso,8,5);s.tubo([(l*1.,9.4,-.2),(l*2.6,10.4,-1.4),(l*.4,10.8,-1.8)],[.6,.6,.4],osso,5)
    for i in range(16): # o morro de musgo nas costas
        a,b=s.r.uniform(-1,1),s.r.uniform(0,1);s.bola((a*7.,-6.2+b*8.5+abs(a)*2,4.6+1.6*sin(b*3)*(1-abs(a)*.5)),(s.r.uniform(1.7,2.9),s.r.uniform(1.2,2.),s.r.uniform(1.4,2.2)),musgo if i%4 else podre,7,4)
    s.osso('cogumelos','corpo',(0,-4,4))
    for x,y,z,h,r,g in((-4.6,-6.4,4.6,4.6,3.2,-.35),(3.4,-7.4,4.4,6.6,3.8,.22),(-.6,-7.6,6.4,3.8,2.5,-.05),(7.2,-5.2,2.8,3.2,2.3,.55),(-8.,-4.4,2.6,2.9,1.9,-.7),(1.6,-1.6,7.6,2.6,2.2,.1),(-3.8,-.4,7.4,2.2,1.7,-.3)):
        R=rz(g)@rx(.25 if z<5 else -.8);o=V(x,y,z);p=lambda a,b,c:o+R@V(a,b,c);s.tubo([p(0,.8,0),p(.2,-h*.5,0),p(0,-h,0)],[r*.30,r*.22,r*.26],lamela,7);s.bola(p(0,-h,0),(r,r*.72,r),chapeu,10,3,R,0,pi/2);s.bola(p(0,-h,0),(r*.98,r*.2,r*.98),lamela,10,2,R,pi/2,pi)
        for k in range(6):t=k*1.05+x;e=.62 if k%2 else .3;s.bola(p(r*e*cos(t),-h-r*.72*sqrt(1-e*e)+.05,r*e*sin(t)),(r*.15,r*.09,r*.15),pinta if k%3 else cor,5,2,R)
    # crânio de cervo, baixo e para a frente
    s.osso('cabeca','corpo',(0,-6.6,-3.4));c=V(0,-7.2,-7.);R=rx(.32);p=lambda x,y,z:c+R@V(x,y,z)
    s.bola(p(0,-.6,1.8),(2.9,2.7,3.3),osso,10,6,R);s.tubo([p(0,.1,0),p(0,.7,-3),p(0,1.2,-6),p(0,1.7,-8.2)],[2.5,1.85,1.35,.95],osso,8,achata=.86,cima=(0,1,0));s.caixa(p(0,1.9,-7.9),(1.5,.7,1.5),osso,R)
    for l in(-1,1):
        s.bola(p(l*2.15,-.35,-.6),(.75,1.05,1.15),esc,7,4,R);s.bola(p(l*2.62,-.25,-.75),(.32,.42,.42),olho,6,3,R);s.caixa(p(l*.42,.95,-8.),(.42,.5,1.2),esc,R)
        s.tubo([p(l*2.6,.8,.4),p(l*2.3,1.3,-2),p(l*1.3,1.8,-4.4)],[.42,.36,.22],osso,5);s.tubo([p(l*1.7,2.6,1.6),p(l*1.5,3.3,-1.),p(l*.9,3.3,-4.6),p(l*.55,2.8,-7.2)],[.62,.62,.48,.36],osso,6)
        for k in range(6):s.caixa(p(l*(1.32-.09*k),2.25,-1.6-k*.75),(.34,.75,.42),osso,R,fundo=.5)
        # galhada: tronco e pontas, com musgo pendurado
        T=[p(l*1.5,-2.6,2.2),p(l*3.4,-5.4,3.4),p(l*6.4,-7.6,3.6),p(l*8.8,-10.6,2.),p(l*9.4,-14.2,-.4),p(l*8.4,-17.4,-1.8)];s.tubo(T,[.95,.85,.78,.66,.48,.14],casca,6)
        for i,(d,t) in enumerate(((V(l*-.2,-1,-1.),4.6),(V(l*.5,-1.,-.7),5.6),(V(l*1.,-.7,.2),5.),(V(l*-.7,-1,.1),5.))):b=T[i+1];s.tubo([b,b+d*t*.5+V(0,.3,0),b+d*t],[.56,.42,.1],casca,5)
        for i in(1,2,3):b=T[i];s.bola(b+V(0,-.5,0),(1.1,.6,1.),musgo,6,3);G=[[b+V(o*.8,h*s.r.uniform(3.4,5.6)+.2,.1*sin(h*5)) for o in(-1,0,1)] for h in(0,.4,.75,1)];s.pano(G,musgo,None,b+V(0,0,9))
    # quadril: raízes e trapos de musgo
    s.osso('manto','corpo',(0,8.5,1.4))
    for k in range(13):
        a=k*2*pi/13;f=s.r.uniform(5.5,10.5);x,z=3.8*cos(a),2.9*sin(a)+1.4
        if k%2:s.tubo([(x,8.2,z),(x*1.25,8.2+f*.45,z*1.2),(x*1.12,8.2+f*.8,z*1.1),(x*1.3,8.2+f,z*1.25)],[.55,.42,.3,.1],casca,5)
        else:G=[[V((x*1.1+(-sin(a))*o)*(1+.16*h),8+f*h,(z+cos(a)*o)*(1+.12*h)) for o in(-1.5*(1-.6*h),0,1.5*(1-.6*h))] for h in np.linspace(0,1,5)];s.pano(G,musgo if k%4 else podre,podre,(0,10,1.4))
    for l,nm in((-1,'perna_direita'),(1,'perna_esquerda')): # fêmur, canela e casco de raiz
        x=l*3.6;s.osso(nm,'raiz',(x,9,0));s.longo((x,9.2,0),(x,16.1,0),.95,osso,1.65);s.bola((x,16.6,-.5),(1.5,1.4,1.5),osso,7,4);s.longo((x,17.2,0),(x,22.4,.1),.78,osso,1.6);s.tubo([(x+l*.9,17.4,.4),(x+l*1.,19.6,.6),(x+l*.7,22,.3)],[.42,.32,.4],osso,5)
        for a in(-.75,0,.75,2.6,3.7):s.tubo([(x,22.,.2),(x+sin(a)*1.5,22.9,-cos(a)*1.6),(x+sin(a)*3.,23.75,-cos(a)*3.4)],[.85,.62,.16],casca,5)
        s.tubo([(x+1.2*cos(t*2.4),11+t*2.,1.2*sin(t*2.4)) for t in np.linspace(0,3.4,12)],.26,casca,4);s.bola((x-l*.2,12.6,1.1),(1.3,1.1,.9),musgo,6,3)
    def enfeite(l,x,y,L):
        s.tubo([(x+1.05*cos(t*2.2+1),y+.6+t*1.15,1.05*sin(t*2.2+1)) for t in np.linspace(0,4.4,15)],.24,casca,4);s.bola((x+l*.6,y-.6,.6),(2.6,1.7,2.4),musgo,8,4);s.bola((x-l*.3,y+L*.62,1.),(1.1,1.5,.8),musgo,6,3)
        for k in range(5):s.tubo([(x+l*(.4+k*.45),y-1.4,-1+k*.6),(x+l*(1.2+k*.8),y-3.8-k%2,-1.6+k*.9)],[.42,.08],casca,5)
    braco(s,osso,15,None,enfeite,piv=(7.8,-4.6),grosso=1.3,garra=casca)
    x,y,z=ARMA;s.em('arma');p=foice(s,ARMA,casca,musgo,casca,ferro,corte_,cor,(-18,19),1.05) # a foice dele é de raiz e ferro velho
    for t in np.linspace(0,1,3):s.tubo([p(1.1*cos(q*2+t*2),-17+q*3.2,1.1*sin(q*2+t*2)) for q in np.linspace(0,3.2,10)],.28,casca,4)
    s.bola(p(0,-18.4,.2),(1.7,2.,1.8),casca,8,5);s.bola(p(0,-18.6,-.9),(1.05,1.1,1.1),cor,7,4)
    T=np.linspace(0,1,13);C=[p(.0,-19.2+15.5*(1-cos(t*1.75))*.62-1.6*sin(t*3.1),-1.-17.*sin(t*1.62)) for t in T];LD=[V(0,.92*cos(t*1.5)+.1,.55*sin(t*2.)+.25) for t in T];s.gume(C,[3.4,4.6,5.,5.1,5.,4.7,4.3,3.9,3.4,2.8,2.1,1.2,.15],.55,ferro,corte_,LD)
    for t in(2,4,6,8):s.tubo([C[t]-LD[t]*.4,C[t]-LD[t]*2.4+V(0,-.6,0)],[.6,.08],ferro,4) # dentes no dorso
    s.bola(C[1]+V(0,-1.3,0),(1.2,.9,1.5),musgo,6,3);s.bola(p(0,-20.8,1.4),(1.5,1.,1.5),chapeu,8,3,None,0,pi/2)
    return s
# ---------- Soberano: rei morto de armadura de ouro, saia de placas, o sol negro atrás e duas mãos gigantes soltas ----------
def soberano():
    s=Corpo(37);osso=s.cor('osso','5f7a80 8fa9ac bcd0cf ecf6f2');esc=s.cor('oco','030607 071012','liso');olho=s.cor('olho','48f0d8 b8fff2 ffffff','luz',True);pano=s.cor('pano','060a14 0c1424 142036 1d2e4a','pano');ouro=s.cor('ouro','7a4f14 b07a20 e0ac3a ffe08a','metal');aço=s.cor('aco','0e141c 18222e 26364a 3c5268','metal');mar=s.cor('mar','0f6a66 1a9c92 48d8c4','pano')
    luz=s.cor('coroa','2ad8c0 7ff4e2 e8fffa','luz',True);negro=s.cor('eclipse','010103 05050a','liso');gema=s.cor('gema','2fd0ff a0f0ff ffffff','luz',True)
    s.osso('raiz',None,(0,24,0)).osso('corpo','raiz',(0,-2,0))
    s.coluna([(0,-4,1),(0,-1.6,1.5),(0,.8,1.8),(0,3.2,1.8),(0,5.6,1.2),(0,7.4,.6)],1.,osso);s.costelas(-2.2,5,1.8,4.6,3.6,osso,zc=-.8,r=.46)
    # peitoral aberto no meio, em três placas de cada lado
    for l in(-1,1):
        for i,(y,h,a) in enumerate(((-3.2,3.6,1.),(.1,3.2,.92),(3.1,2.9,.80))):
            G=[[V(l*(1.5+4.3*sin(t))*a*(1+.05*k),y+h*k+.5*sin(t),-.5-(4.4-.25*k)*cos(t)*a) for t in np.linspace(.12,2.75,7)] for k in(0,.5,1)];s.pano(G,aço,aço,(0,1,-.5));s.tubo(G[2],.34,ouro,5,cima=(0,1,0));s.tubo(G[0],.24,ouro,5,cima=(0,1,0));s.bola(G[1][0],.55,gema,6,3)
        for k in range(3): # ombreiras em camadas, com espigões
            e=1-.16*k;G=[[V(l*(5.6+(5.2*sin(u))*e),-5.2+k*2.1-(2.9*cos(u)-1.)*e*.9,4.6*e*v) for v in np.linspace(-1,1,5)] for u in np.linspace(.05,1.75,6)];s.pano(G,aço if k%2==0 else mar,aço,(l*6,0,0));s.tubo(G[-1],.42,ouro,5,cima=(0,1,0))
            for v in(0,4):s.tubo([G[i][v] for i in range(6)],.28,ouro,5)
        for k in range(4):s.tubo([(l*(7.+k*1.15),-6.9+k*.8,-1.6+k*1.1),(l*(8.4+k*1.9),-12.2+k*1.5,-2.+k*1.6)],[.75,.08],ouro,6)
        for k in range(5): # gola em leque
            a=.35+k*.36;b=V(l*2.2*sin(a)*1.6,-4.4,1.4+1.8*cos(a));d=V(l*sin(a)*.95,-1.7,.75*cos(a)+.15);s.gume([b+d*t*4.6 for t in(0,.35,.7,1)],[1.5,1.7,1.2,.1],.28,ouro if k%2 else aço,luz if k%2==0 else ouro,[V(l*cos(a),.1,-sin(a))]*4,.75)
    s.osso('cabeca','corpo',(0,-4,0));s.cranio((0,-9.2,-.9),1.18,osso,esc,olho,.45,largo=.96)
    A=[V(4.*cos(t),-11.9+.35*cos(t*2),4.3*sin(t)-.5) for t in np.linspace(0,2*pi,17)];s.tubo(A,.72,ouro,6,False,cima=(0,1,0));s.tubo([p+V(0,1.1,0) for p in A],.36,ouro,5,False,cima=(0,1,0))
    for k in range(12): # coroa alta de lâminas
        t=-pi/2+k*pi/6;h=(9.2,5.2,6.8,4.6,5.8,4.6,6.2,4.6,5.8,4.6,6.8,5.2)[k];b=V(4.*cos(t),-12.3,4.3*sin(t)-.5);d=V(cos(t)*.24,-1,sin(t)*.24);w=V(-sin(t),0,cos(t));P=[b+w*.85,b+d*h*.45+w*1.05,b+d*h,b+d*h*.45-w*1.05,b-w*.85];n=V(cos(t),0,sin(t))*.3
        for z in(-1,1):s.q([P[0]+n*z,P[1]+n*z,P[3]+n*z,P[4]+n*z],ouro,b-n*z*9);s.q([P[1]+n*z,P[2],P[2],P[3]+n*z],ouro,b-n*z*9)
        for i in range(4):s.q([P[i]-n,P[i]+n,P[i+1]+n,P[i+1]-n],ouro,b+d*h*.4)
        if k%2==0:s.bola(b+d*h*.42+n*1.2,(.55,.85,.55),gema if k else luz,6,3)
    for x in(-1.1,0,1.1):s.tubo([(x,-3.9,-3.4),(x*1.1,-1.6-abs(x)*-.4,-4.4),(x*.5,1.6-abs(x),-4.6)],[.55,.42,.08],osso,5) # barba de osso
    # saia: pano por baixo, três andares de placas por cima
    s.osso('manto','corpo',(0,6,0));s.tubo([V(5.*cos(t),6.4,3.9*sin(t)) for t in np.linspace(0,2*pi,17)],.85,ouro,6,False,cima=(0,1,0));s.caixa((0,6.8,-4.2),(2.6,2.6,.9),ouro,rz(pi/4));s.bola((0,6.8,-4.7),1.,gema,7,4)
    for k in range(6):
        a0=-pi/2+k*pi/3-pi/6;s.osso(f'tira{k}','manto',(4.4*cos(a0+pi/6),7,3.4*sin(a0+pi/6)));tras=k in(2,3,4)
        for d in range(2):
            a=a0+pi/3*(d+.5)/2;G=[[V((4.7+5.2*h**1.15+.35*sin(h*9+d))*1.05*cos(a+o),7+(24 if tras else 21)*h,(4.+4.4*h**1.15)*sin(a+o)+(3.4*h*h if tras else 0)) for o in(-.29,-.1,.1,.29)] for h in np.linspace(0,1,8)];s.pano(G,pano,mar,(0,14,0));s.tubo(G[-1],.4,ouro,5,cima=(0,1,0))
        for r in range(3):
            y0=7.2+r*4.7;q0=1-.10*r
            for d in(0,1) if r%2 else(.5,):
                a=a0+pi/3*(d+(.5 if r%2==0 else .0) if r%2==0 else d*.5+.25);b=lambda h,o:V((5.4+1.25*r+1.7*h)*1.06*cos(a+o),y0+5.6*h,(4.5+1.05*r+1.4*h)*sin(a+o));w=.30 if r%2==0 else .24
                G=[[b(h,o*w*(1 if h<.6 else (1-h)*2.2+.12)) for o in(-1,-.33,.33,1)] for h in(0,.3,.6,.82,1)];s.pano(G,aço if r%2==0 else mar,aço,(0,y0,0))
                for c in(0,3):s.tubo([g[c]+nz(V(g[c][0],0,g[c][2]))*.1 for g in G],.26,ouro,4)
                s.bola((G[1][1]+G[1][2])/2+nz(V(G[1][1][0],0,G[1][1][2]))*.35,.5,luz,5,3)
    def enfeite(l,x,y,L):
        for k,(a,b,r) in enumerate(((.50,.62,1.75),(.62,.74,1.6),(.74,.86,1.45))):s.tubo([(x,y+L*a,0),(x,y+L*(b-.015),0)],[r,r*1.12],aço if k%2==0 else mar,8);s.tubo([(x,y+L*(b-.03),0),(x,y+L*b,0)],r*1.22,ouro,8)
        s.tubo([(x+l*1.4,y+L*.58,.3),(x+l*3.6,y+L*.40,1.2)],[.7,.06],ouro,5);s.tubo([(x,y+L*.08,0),(x,y+L*.30,0)],[1.7,1.5],aço,8);s.tubo([(x,y+L*.28,0),(x,y+L*.32,0)],1.7,ouro,8)
    braco(s,osso,14,None,enfeite,piv=(7.2,-2.6),grosso=1.1)
    s.osso('halo','corpo',(0,-7,8.5));c=V(0,-7,8.5) # o eclipse
    s.bola(c,(8.6,8.6,1.3),negro,20,8)
    for r,e,m in((9.5,.75,luz),(11.4,.42,ouro)):s.tubo([c+V(cos(t)*r,sin(t)*r,0) for t in np.linspace(0,2*pi,33)],e,m,5,False,cima=(0,0,1))
    for k in range(16):
        t=k*pi/8;h=(7.4,3.2,4.8,3.2)[k%4];d=V(cos(t),sin(t),0);s.gume([c+d*(10.6+h*u) for u in(0,.4,.8,1)],[1.5,1.7,.8,.08],.34,ouro if k%2 else aço,luz,[V(-sin(t),cos(t),0)]*4,.5);s.gume([c+d*(10.6+h*u) for u in(0,.4,.8,1)],[1.5,1.7,.8,.08],.34,ouro if k%2 else aço,luz,[V(sin(t),-cos(t),0)]*4,.5)
    for l,nm in((-1,'garra_d'),(1,'garra_e')): # as mãos gigantes que flutuam
        o=V(l*21,4,-6);s.osso(nm,'raiz',tuple(o));s.tubo([o+V(0,-5.4,0),o+V(0,-3.4,0),o+V(0,-1.4,0)],[2.6,3.,2.7],aço,8)
        for y in(-5.4,-1.5):s.tubo([o+V(0,y-.4,0),o+V(0,y+.4,0)],3.25,ouro,8)
        s.bola(o+V(0,-3.4,-3.),(1.1,1.4,.7),gema,7,4);s.tubo([o+V(0,-9.6,0),o+V(0,-7.4,0),o+V(0,-5.2,0)],[.1,1.2,1.9],luz,6)
        for k in range(4):
            x=(k-1.5)*1.75;P=[o+V(x*.55,-1,0),o+V(x,3.6,-.2),o+V(x*1.22,7.2,-.9),o+V(x*1.3,9.8,-2.4),o+V(x*1.28,11.4,-4.4)]
            for i,(a,b) in enumerate(zip(P,P[1:])):s.longo(a,b,(.72,.62,.52,.42)[i],osso,1.45)
            s.tubo([P[-1],P[-1]+V(0,.7,-2.)],[.5,.05],ouro,5)
        P=[o+V(-l*1.8,-.6,-.4),o+V(-l*4.,2.2,-1.6),o+V(-l*4.8,5.2,-3.)];s.longo(P[0],P[1],.72,osso,1.45);s.longo(P[1],P[2],.56,osso,1.45);s.tubo([P[2],P[2]+V(0,1.4,-1.6)],[.55,.05],ouro,5)
    x,y,z=ARMA;s.em('arma');p=foice(s,ARMA,aço,ouro,ouro,aço,luz,gema,(-20,21),.95) # a foice do rei: duas luas, uma de cada lado
    s.bola(p(0,-20,0),(1.9,2.2,1.9),ouro,8,5);s.bola(p(0,-20,-1.1),(1.2,1.4,1.2),gema,7,4);s.gume([p(0,-21.4-5.6*t,.2) for t in(0,.35,.7,1)],[1.7,2.1,1.2,.1],.5,ouro,luz,[V(0,0,-1)]*4,.6);s.gume([p(0,-21.4-5.6*t,.2) for t in(0,.35,.7,1)],[1.7,2.1,1.2,.1],.5,ouro,luz,[V(0,0,1)]*4,.6)
    for sg,e in((-1,1.),(1,.52)):
        T=np.linspace(0,1,15);C=[p(0,-20.4+e*(16.5*(1-cos(t*1.85))*.60-2.6*sin(t*3.0)),sg*(1.+e*17.5*sin(t*1.72))) for t in T];LD=[V(0,.95*cos(t*1.5)+.08,-sg*(.55*sin(t*2.)+.25)) for t in T];w=[e*q for q in(2.4,3.6,4.4,4.8,4.9,4.8,4.6,4.2,3.8,3.3,2.7,2.1,1.5,.8,.1)];s.gume(C,w,.5,aço,luz,LD,.72);s.tubo([a-d*b*.2 for a,b,d in zip(C,w,LD)],[.42*max(.25,b/5/e) for b in w],ouro,5)
        for t in(3,6,9):s.tubo([C[t]-LD[t]*.6,C[t]-LD[t]*(3.*e)+V(0,-.4,0)],[.55*e+.1,.06],ouro,4)
    return s
# ---------- Soberano, segunda forma: a armadura estoura, o eclipse racha, e as mãos soltas viram um segundo par de braços ----------
def soberano2():
    s=Corpo(53);osso=s.cor('osso','4f6a72 7f9ea4 aecac8 e6f4ef');esc=s.cor('oco','030607 071012','liso');olho=s.cor('olho','ff5ad8 ffc0f4 ffffff','luz',True);pano=s.cor('pano','0a0716 140e28 20163c 30205a','pano');ouro=s.cor('ouro','7a4f14 b07a20 e0ac3a ffe08a','metal');aço=s.cor('aco','120e1e 1e1830 30264c 4c3c74','metal');mar=s.cor('mar','0f6a66 1a9c92 48d8c4','pano')
    luz=s.cor('coroa','2ad8c0 7ff4e2 e8fffa','luz',True);roxo=s.cor('roxo','8b2fe0 c070ff f0d0ff','luz',True);negro=s.cor('eclipse','010103 05050a','liso');gema=s.cor('gema','ff5ad8 ffb0f0 ffffff','luz',True)
    s.osso('raiz',None,(0,24,0)).osso('corpo','raiz',(0,-6,0))
    s.coluna([(0,-15.5,1.5),(0,-12.6,2.4),(0,-9.6,2.9),(0,-6.6,2.9),(0,-3.6,2.5),(0,-.8,1.6),(0,1.8,.6),(0,4.6,0)],1.45,osso);s.costelas(-14.2,6,2.35,7.,5.8,osso,zc=-1.,r=.66,abre=.13,afina=.09);s.tubo([(0,-13.4,-6.7),(0,-9.8,-7.3),(0,-6.6,-6.8)],[1.,.85,.4],osso,6)
    s.bola((0,-8.2,-1.2),(2.7,3.1,2.5),roxo,10,7) # o núcleo aceso dentro das costelas
    for k in range(9):t=k*.7;s.tubo([(2.4*cos(t),-8.2+2.7*sin(t),-1.2),(4.6*cos(t+.35),-8.2+4.6*sin(t+.35),-1.1)],[.5,.06],luz if k%2 else roxo,5)
    for l in(-1,1):
        s.tubo([(l*1.,-14.6,-5.6),(l*5,-15.6,-4),(l*10,-13.6,-.6)],[.7,.8,1.05],osso,6)
        for i,(y,h,a) in enumerate(((-13.4,4.6,1.),(-8.4,4.2,.95),(-3.8,3.4,.78))): # placas rasgadas, abertas para os lados
            G=[[V(l*(3.6+4.8*sin(t)+.9*k)*a,y+h*k+1.1*sin(t*2+i)*(k>.4),-.6-(6.4-.5*k)*cos(t)*a) for t in np.linspace(.62,2.6,7)] for k in(0,.5,1)];s.pano(G,aço,aço,(0,-7,-.5));s.tubo(G[0],.34,ouro,5,cima=(0,1,0));s.tubo(G[2],.42,ouro,5,cima=(0,1,0));s.bola(G[1][0],.75,gema,7,4)
        for k in range(4): # ombreiras de lâmina
            e=1-.14*k;G=[[V(l*(8.4+7.2*sin(u)*e),-17.2+k*2.5-(4.*cos(u)-1.4)*e*.9,6.2*e*v) for v in np.linspace(-1,1,5)] for u in np.linspace(.05,1.75,6)];s.pano(G,aço if k%2==0 else mar,aço,(l*9,-10,0));s.tubo(G[-1],.55,ouro,5,cima=(0,1,0))
        for k in range(5):b=V(l*(9.4+k*1.7),-19.4+k*1.1,-2.4+k*1.4);d=nz(V(l*(.35+k*.22),-1,.12*k));s.gume([b+d*u*(9.5-k*.9) for u in(0,.35,.7,1)],[1.9,2.1,1.3,.1],.5,ouro if k%2 else aço,luz,[nz(V(l*.9,.35,0))]*4,.62)
    # caveira com a coroa partida e fogo por dentro
    s.osso('cabeca','corpo',(0,-16,-1));s.cranio((0,-21.4,-2.2),1.55,osso,esc,olho,.95,largo=.98)
    A=[V(5.2*cos(t),-25.2+.4*cos(t*2),5.6*sin(t)-1.6) for t in np.linspace(-1.2,4.5,15)];s.tubo(A,.95,ouro,6,True,cima=(0,1,0))
    for k in range(11):
        t=-1.15+k*.56;h=(7.,11.5,8.,14.,9.5,17.,9.,13.,7.5,10.5,6.)[k];b=V(5.2*cos(t),-25.6,5.6*sin(t)-1.6);d=nz(V(cos(t)*.42,-1,sin(t)*.42));s.gume([b+d*h*u for u in(0,.3,.68,1)],[2.,2.3,1.4,.1],.62,ouro if k%2 else aço,luz,[V(-sin(t),0,cos(t))]*4,.55);s.gume([b+d*h*u for u in(0,.3,.68,1)],[2.,2.3,1.4,.1],.62,ouro if k%2 else aço,luz,[V(sin(t),0,-cos(t))]*4,.55)
    for k in range(9):t=k*.7;e=3.6 if k%2 else 2.2;s.tubo([(e*cos(t)*.7,-25.4,e*sin(t)*.7-1.6),(e*cos(t+.5)*.8,-28.4-k%3,e*sin(t+.5)*.8-1.4),(e*cos(t+1)*.3,-32.-1.6*(k%3),e*sin(t+1)*.3-1.)],[1.3,.85,.06],luz if k%2 else roxo,6) # chama
    for x in(-1.6,-.5,.6,1.7):s.tubo([(x,-14.4,-6.6),(x*1.2,-11.4,-8.4),(x*.6,-7.6+abs(x),-9.)],[.7,.5,.08],osso,5)
    # manto em farrapos na cintura e a cauda de vértebras
    s.osso('manto','corpo',(0,2,0));s.tubo([V(5.4*cos(t),1.6,4.2*sin(t)) for t in np.linspace(0,2*pi,17)],1.,ouro,6,False,cima=(0,1,0));s.bola((0,1.8,-4.8),1.4,gema,8,5)
    for k in range(14):
        a=k*2*pi/14;f=s.r.uniform(9,17)*(1.25 if sin(a)>.2 else .8);G=[[V((5.2+3.8*h+.5*sin(h*8+k))*cos(a+o*(1-.72*h)),2+f*h,(4.+3.4*h)*sin(a+o*(1-.72*h))+(2.6*h*h if sin(a)>0 else 0)) for o in(-.25,0,.25)] for h in np.linspace(0,1,7)];s.pano(G,pano if k%2 else mar,pano,(0,8,0))
        if k%2:s.tubo([g[1] for g in G],[.34]*6+[.08],ouro,4)
    pv=((0,5,0),(0,12,0),(0,18,0),(0,25,0),(0,31,0));rt=(12,20,24,24,18);pai='corpo'
    for i,(p,g) in enumerate(zip(pv,rt)):
        s.osso(f'cauda{i}',pai,p,(g,0,0));pai=f'cauda{i}';h=(7,6,7,6,8)[i];e=1.7-.27*i;s.coluna([(0,p[1]+h*u,0) for u in(0,.34,.67,1)],e,osso)
        for l in(-1,1):s.tubo([(l*e*.6,p[1]+h*.3,0),(l*e*2.1,p[1]+h*.5,.4),(l*e*2.4,p[1]+h*.95,.9)],[.5,.42,.06],osso if i<3 else roxo,5)
    s.em('cauda4');s.gume([(0,38,0),(0,42,.8),(0,46,.2),(0,50,-1.6)],[2.2,3.2,2.2,.1],.6,aço,luz,[V(0,0,-1)]*4,.6);s.gume([(0,38,0),(0,42,.8),(0,46,.2),(0,50,-1.6)],[2.2,3.2,2.2,.1],.6,aço,luz,[V(0,0,1)]*4,.6)
    def enfeite(l,x,y,L):
        for k,(a,b,q) in enumerate(((.50,.60,2.3),(.62,.72,2.1),(.74,.83,1.9))):s.tubo([(x,y+L*a,0),(x,y+L*(b-.012),0)],[q,q*1.12],aço if k%2==0 else mar,8);s.tubo([(x,y+L*(b-.025),0),(x,y+L*b,0)],q*1.24,ouro,8)
        s.tubo([(x+l*1.8,y+L*.58,.4),(x+l*5.4,y+L*.34,2.)],[1.,.06],luz,6);s.tubo([(x,y+L*.07,0),(x,y+L*.30,0)],[2.2,1.9],aço,8);s.tubo([(x,y+L*.28,0),(x,y+L*.32,0)],2.2,ouro,8)
    braco(s,osso,20,None,enfeite,piv=(11,-13),grosso=1.45,garra=ouro,cabo=1.35)
    for l,nm in((-1,'garra_d'),(1,'garra_e')): # o segundo par de braços: as mãos gigantes da primeira forma
        o=V(l*7.4,-4.6,1.2);s.osso(nm,'corpo',tuple(o),(-42,0,-l*40));s.bola(o,1.7,osso,8,5);s.longo(o,o+V(0,8.6,0),.95,osso,1.7);s.bola(o+V(0,9.2,0),1.55,osso,8,5);s.longo(o+V(-.8,9.6,0),o+V(-.7,17.6,-.4),.62,osso,1.6);s.longo(o+V(.8,9.6,0),o+V(.7,17.6,-.4),.56,osso,1.6)
        for a,b in((11.2,13.6),(14.4,16.4)):s.tubo([o+V(0,a,0),o+V(0,b,-.2)],[2.1,2.3],aço,8);s.tubo([o+V(0,b-.3,-.2),o+V(0,b+.3,-.2)],2.6,ouro,8)
        p=o+V(0,18.6,-.5)
        for k in range(4):
            x=(k-1.5)*1.55;P=[p+V(x*.5,-.6,0),p+V(x,3.4,-.5),p+V(x*1.25,6.6,-1.6),p+V(x*1.35,8.8,-3.4),p+V(x*1.3,9.8,-5.6)]
            for i,(a,b) in enumerate(zip(P,P[1:])):s.longo(a,b,(.66,.58,.48,.40)[i],osso,1.45)
            s.tubo([P[-1],P[-1]+V(0,.2,-2.6)],[.55,.05],ouro,5)
        P=[p+V(-l*1.6,-.4,-.4),p+V(-l*3.8,2.,-1.8),p+V(-l*4.2,4.6,-3.6)];s.longo(P[0],P[1],.66,osso,1.45);s.longo(P[1],P[2],.52,osso,1.45);s.tubo([P[2],P[2]+V(0,.8,-2.2)],[.55,.05],ouro,5)
    # o eclipse rachado: três pedaços de anel, o disco partido e estilhaços
    s.osso('halo','corpo',(0,-13,12));c=V(0,-13,12)
    for sg in(-1,1): # duas metades do sol negro, afastadas
        G=[[c+V(sg*(1.1+.7*sin(v*5)),v*10.5,0) if u==0 else c+V(sg*(1.1+(11.2*sqrt(max(0,1-v*v))-.4)*u+.7*sin(v*5)*(1-u)),v*11.2,0) for u in(0,.5,1)] for v in np.linspace(-.98,.98,13)]
        for z in(-.7,.7):s.pano([[p+V(0,0,z) for p in g] for g in G],negro,None,c-V(0,0,z)*20)
        s.tubo([g[0] for g in G],.5,roxo,5);s.tubo([g[2] for g in G],.8,luz,6)
    for a,b in((-2.5,-.75),(-.35,1.15),(1.75,3.35)):
        P=[c+V(cos(t)*15.4,sin(t)*15.4,0) for t in np.linspace(a,b,11)];s.tubo(P,[.2,.8,1.,1.05,1.1,1.1,1.1,1.05,1.,.8,.2],ouro,6)
        for k in range(1,10,2):t=a+(b-a)*k/10;d=V(cos(t),sin(t),0);h=9.5 if k==5 else 5.;[s.gume([c+d*(15.6+h*u) for u in(0,.4,.8,1)],[2.,2.3,1.1,.1],.5,ouro if k%4==1 else aço,luz,[V(-sin(t)*q,cos(t)*q,0)]*4,.55) for q in(-1,1)]
    for k in range(10):t=s.r.uniform(0,6.28);q=s.r.uniform(18,24);s.bola(c+V(cos(t)*q,sin(t)*q,s.r.uniform(-2,2)),(s.r.uniform(.5,1.1),s.r.uniform(.8,1.8),.5),negro if k%2 else roxo,5,3,rz(t))
    for l,nm in((-1,'asa_d'),(1,'asa_e')): # asas de lâminas presas em ossos
        s.osso(nm,'corpo',(l*5,-12,5));B=V(l*5,-12,5);J=B+V(l*11,-9,4);K=B+V(l*24,-13,5.5);s.longo(B,J,1.1,osso,1.6);s.longo(J,K,.85,osso,1.6);s.bola(J,1.5,osso,7,4)
        for i,u in enumerate((.12,.34,.56,.78,1.,1.22,1.44,1.68,1.92)):
            b=B+(J-B)*u if u<1 else J+(K-J)*(u-1);g=1.42-.24*i;d=nz(V(l*cos(g),sin(g),.10));h=15.5+8.5*sin(i/8*pi*.9)+(5 if i==8 else 0);e=nz(V(l*sin(g),-cos(g),0));L_=[b+d*h*w-e*1.6*sin(w*pi) for w in(0,.2,.45,.7,.9,1)];s.gume(L_,[1.3,2.,2.5,2.2,1.2,.1],.42,aço if i%2==0 else mar,luz if i%2==0 else roxo,[e]*6,.68);s.tubo([L_[0],L_[1],L_[2]],[.6,.5,.2],ouro,5)
    s.em('arma');p=foice(s,ARMA,aço,ouro,ouro,aço,luz,gema,(-31,29),1.35) # uma foice de duas pontas, do tamanho dele
    for sg,y0,E in((-1,-31,1.55),(1,29.5,1.0)):
        s.bola(p(0,y0,0),(2.7,3.,2.7),ouro,8,5);s.bola(p(0,y0,sg*1.7),(1.6,1.9,1.5),gema,7,4)
        for z in(-1,1):s.gume([p(0,y0+sg*(2+9*t),.2) for t in(0,.35,.7,1)],[2.3,2.8,1.6,.1],.7,ouro,luz,[V(0,0,z)]*4,.6)
        T=np.linspace(0,1,15);C=[p(0,y0+(-sg)*E*(16.5*(1-cos(t*1.85))*.60-2.6*sin(t*3.)),sg*(1.6+E*17.5*sin(t*1.72))) for t in T];LD=[V(0,-sg*(.95*cos(t*1.5)+.08),-sg*(.55*sin(t*2.)+.25)) for t in T];w=[E*q for q in(2.4,3.8,4.8,5.2,5.3,5.2,5.,4.6,4.1,3.5,2.9,2.2,1.5,.8,.1)];s.gume(C,w,.7,aço,luz if sg<0 else roxo,LD,.72);s.tubo([a-d*b*.2 for a,b,d in zip(C,w,LD)],[.6*max(.25,b/5.2/E) for b in w],ouro,5)
        for t in(2,4,6,8,10):s.tubo([C[t]-LD[t]*.8,C[t]-LD[t]*(4.2*E*(1-t*.05))+V(0,0,0)],[.8,.06],ouro,5)
    return s
ARMA=(-7,11,0)
def braco(s,osso,L,punho,enfeite,piv=(6.5,-1.5),grosso=1.,garra=None,cabo=.95):
    """braço de esqueleto: úmero, rádio e ulna; a mão é outro osso, e a foice sai da direita"""
    global ARMA
    for l,nm in((-1,'braco_direito'),(1,'braco_esquerdo')):
        x,y=l*piv[0],piv[1];s.osso(nm,'corpo',(x,y,0));j=y+L*.42;f=y+L-2.7*max(1,grosso*.95)
        s.bola((x,y,0),1.25*grosso,osso,7,4);s.longo((x,y+.2,0),(x,j-.35,0),.62*grosso,osso,1.75);s.bola((x,j,.15),1.02*grosso,osso,7,4) # cotovelo
        s.longo((x-.52*grosso,j+.5,0),(x-.42*grosso,f,0),.42*grosso,osso,1.6);s.longo((x+.52*grosso,j+.4,.1),(x+.42*grosso,f,0),.38*grosso,osso,1.6)
        if punho is not None:
            for a,b in((.62,.70),(.72,.79)):s.tubo([(x,y+L*a,0),(x,y+L*b,0)],[1.35,1.5],punho,8)
        if enfeite:enfeite(l,x,y,L)
    ARMA=(-piv[0],piv[1]+L,0)
    s.osso('mao_d','braco_direito',ARMA,(72,0,0));s.t=lambda p:p+V(*ARMA);s.mao(osso,cabo,1,garra,grosso);s.t=None
    s.osso('mao_e','braco_esquerdo',(piv[0],piv[1]+L,0),(72,0,0));s.t=lambda p:p+V(piv[0],piv[1]+L,0);s.mao(osso,cabo,-1,garra,grosso);s.t=None
    s.osso('arma','braco_direito',ARMA,(72,0,0))
def velha(n):
    """a foice que o Crepúsculo já tinha, com o desenho e o brilho dela"""
    p=AS+f'malhas/monstro/{n}.bin';O=le(p);B=le(AS+f'malhas/brilho/{n}.bin');T=[np.asarray(Image.open(AS+f'textures/entity/{b}{n}.png').convert('RGBA')) for b in('','brilho/')];i=[o[0] for o in O].index('arma');a=np.array(O[i][2][:3]);d=V(*ARMA)-a+V(.05,0,0);Q=[x[i][3].copy() for x in(O,B)]
    m=O[i][3][:,:20].reshape(-1,5)[:,:3];eixo=m[(m[:,1]>a[1]-4)&(m[:,1]<a[1]+6)].mean(0);d[0]-=eixo[0]-a[0];d[2]-=eixo[2]-a[2]
    for q in Q:
        for k in range(0,20,5):q[:,k:k+3]+=d
    return T[0],T[1],Q[0],Q[1]
def todos():
    s=crepusculo();a=velha('guarda_crepusculo');print('crepúsculo',s.fecha('guarda_crepusculo',a),'podridão',podridao().fecha('guarda_podridao'),'soberano',soberano().fecha('soberano'),soberano2().fecha('soberano_2'))
    p=RAIZ+'monstros.txt';L=open(p).read().split('\n')
    for i,l in enumerate(L): # a Podridão agora tem pernas, e a lua do Crepúsculo não gira
        if l.startswith('guarda_podridao '):L[i]=l.replace('olhar,flutuar,atacar','olhar,humano_parado,humano_andar,atacar')
        if l.startswith('guarda_crepusculo '):L[i]=l.replace(',halo_so','')
    open(p,'w').write('\n'.join(L))
if __name__=='__main__':todos()
