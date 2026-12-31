# 9.0: as armaduras de samurai, esculpidas em placas finas e pintadas pixel por pixel: elmo com chifres, máscara, peitoral em lâminas atadas com seda,
# ombreiras, saiote, grevas; e as luvas do Lutador. Roda sozinho, chamado no fim de porta.py. Medidas do Bedrock: y para cima, a frente é -z, a esquerda do corpo é +x.
import os,sys,struct,json,zlib,numpy as np
from math import *
from PIL import Image
RAIZ=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))+'/src/main/resources/';AS=RAIZ+'assets/swordmasters/'
V=lambda *a:np.array(a,float)
def hx(c):return np.array([int(c[i:i+2],16) for i in(0,2,4)],float)
def nz(v):v=np.asarray(v,float);return v/(np.linalg.norm(v)+1e-9)
def rampa(*c):
    """tons do escuro ao claro"""
    c=c[0].split() if len(c)==1 else c;return np.array([hx(x) for x in c])
def mistura(a,b,k):return a*(1-k)+b*k
DEN=2.5 # pixels por unidade: duas vezes e meia o detalhe da pele do jogador
def giroX(a):a=radians(a);return np.array([[1,0,0],[0,cos(a),-sin(a)],[0,sin(a),cos(a)]])
def giroY(a):a=radians(a);return np.array([[cos(a),0,sin(a)],[0,1,0],[-sin(a),0,cos(a)]])
def giroZ(a):a=radians(a);return np.array([[cos(a),-sin(a),0],[sin(a),cos(a),0],[0,0,1]])
# ---------- materiais: cada um pinta uma folha de h por w pixels ----------
def tons(R,k):
    """k de 0 a 1 vira um tom da rampa, sem meio-termo: é o que deixa cara de pixel art"""
    return R[np.clip(np.round(np.asarray(k)*(len(R)-1)).astype(int),0,len(R)-1)]
def ruido(r,h,w,g=3):
    a=r.rand(h//g+2,w//g+2);return np.kron(a,np.ones((g,g)))[:h,:w]
def laca(R,borda=None,brilho=.9,risco=.02,reb=0):
    """placa laqueada: faixa de luz em cima, sombra embaixo, fio de metal na beira e lascas"""
    def f(r,h,w):
        y=np.linspace(0,1,h)[:,None];x=np.linspace(0,1,w)[None,:];k=.62-.34*y+.10*np.cos(x*pi*2-1)+(ruido(r,h,w,2)-.5)*.10
        k=np.broadcast_to(k,(h,w)).copy()
        if h>4:k[max(1,h//6)]+=.24*brilho
        m=r.rand(h,w)<risco;k[m]+=.3;k[np.roll(m,1,0)]-=.16
        k[-1]=.05
        if h>3:k[0]=min(1,.86*brilho)
        g=tons(R,k)
        if borda is not None and h>5 and w>5:
            B=borda;b=max(1,int(round(DEN*.4)));kb=.55+.35*np.sin(np.arange(w)*.7)
            g[:b]=tons(B,np.clip(kb+.25,0,1));g[-b-1:-1]=tons(B,kb);g[-1]=B[0];g[:,:b]=tons(B,np.linspace(.8,.3,h))[:,None];g[:,-b:]=tons(B,np.linspace(.6,.15,h))[:,None]
            g[b,b:-b]=R[0]
            if reb:
                for xx in range(b+2,w-b-1,reb):
                    g[b+2,xx]=B[-1]
                    if b+3<h:g[b+3,xx]=B[0]
        return g
    return f
def lamelar(R,L,borda=None,passo=5):
    """lâmina de escamas laqueadas, atada com pares de cordões de seda; a beira de cima acende e a de baixo escurece"""
    def f(r,h,w):
        y=np.linspace(0,1,h)[:,None];k=(np.broadcast_to(.66-.34*y,(h,w))+(ruido(r,h,w,2)-.5)*.10).copy();k[0]=.9
        for x in range(0,w,passo):
            k[:,x]=np.maximum(.05,k[:,x]-.24)
            if x+1<w:k[1:-1,x+1]+=.10
        g=tons(R,np.clip(k,0,1));o=max(0,(w%passo)//2)
        for x in range(o+2,w,passo):
            for d in range(2):
                if x+d>=w:break
                for j in range(1,h-1):t=(j+d)%3;g[j,x+d]=L[(2,1,1)[t]] if j>1 else L[-1] if d==0 else L[2]
        g[-1]=R[0]*.55
        if borda is not None and h>4:g[-2]=tons(borda,.42+.22*np.sin(np.arange(w)*.8+1))
        return g
    return f
def cota(R):
    """cota de malha: argolas miúdas"""
    def f(r,h,w):
        k=np.zeros((h,w))
        for y in range(h):
            for x in range(w):t=(x+(y//2%2))%2;k[y,x]=(.72 if y%2==0 else .42) if t==0 else .12
        return tons(R,np.clip(k+(ruido(r,h,w,3)-.5)*.2,0,1))
    return f
def pano(C,mot=None,cor=None,barra=None,dobra=1.):
    """tecido com dobras; mot espalha um desenho pequeno na cor pedida"""
    def f(r,h,w):
        x=np.arange(w);k=.5+.22*dobra*np.sin(x*.9+r.rand()*6)+.12*dobra*np.sin(x*2.1+1);k=np.repeat(k[None],h,0)-.22*np.linspace(0,1,h)[:,None]+(r.rand(h,w)-.5)*.12
        g=tons(C,np.clip(k,0,1))
        if mot is not None:
            M=MOTIVO[mot];mh,mw=len(M),len(M[0])
            for y in range(h):
                for xx in range(w):
                    if M[y%mh][(xx+(y//mh%2)*(mw//2))%mw]=='x':g[y,xx]=mistura(g[y,xx],cor,.62)
        if barra is not None and h>5:g[-3]=barra[-2];g[-2]=barra[1]
        g[-1]=C[0];return g
    return f
MOTIVO=dict(ondas=['..xxxx..','.x....x.','x..xx..x','x.x..x.x','.x....x.','x......x'],folha=['x...x...','.x.x....','..x...x.','.x.x.x.x','x...x...','......x.'],flor=['..x.....','.x.x....','..x.....','......x.','.....x.x','......x.'],
 xadrez=['xxx...','xxx...','xxx...','...xxx','...xxx','...xxx'],raio=['..x.....','.x......','xxx...x.','.x...x..','x...xxx.','.....x..'],estrela=['..x.......','.xxx......','..x.......','.......x..','..........','....x.....','..........'],chama=['...x....','..xx....','.xx.x...','.xx.xx..','..xxx...','........'])
def ouro(R,liso=False):
    def f(r,h,w):
        y=np.linspace(0,1,h)[:,None];k=np.broadcast_to(.78-.55*y,(h,w))+.14*np.sin(np.arange(w)*.8)[None]+(r.rand(h,w)-.5)*.10;k=k.copy();k[0]+=.15
        if not liso and h>4 and w>6: # um friso gravado no meio
            m=h//2
            for x in range(1,w-1):
                if x%4 in(0,1):k[m,x]-=.4
                if x%4==2:k[m-1,x]-=.3
        k[-1]=.02;return tons(R,np.clip(k,0,1))
    return f
def corda(C):
    def f(r,h,w):
        k=np.zeros((h,w))
        for y in range(h):
            for x in range(w):k[y,x]=(.85,.6,.35,.08)[(x+y)%4]
        return tons(C,k)
    return f
def faixa(C):
    """atadura: tiras que se cruzam"""
    def f(r,h,w):
        k=np.zeros((h,w))
        for y in range(h):
            for x in range(w):t=(y*2+x//2)%7;k[y,x]=(.1,.62,.78,.86,.8,.7,.5)[t]
        return tons(C,np.clip(k+(r.rand(h,w)-.5)*.14,0,1))
    return f
def corno(R,anel=5,ponta=None,liso=False):
    """chifre: anéis na base, veios ao longo e a ponta de outra cor. A linha 0 é a base"""
    def f(r,h,w):
        x=np.arange(w);k=.55+.34*np.cos(x/w*2*pi-1.1);k=np.repeat(k[None],h,0)+(r.rand(1,w)-.5)*.14+(r.rand(h,w)-.5)*.06
        if not liso:
            y=0;d=anel
            while y<h*.78:
                k[y]-=.30
                if y+1<h:k[y+1]+=.12
                y+=max(3,int(d+r.rand()*2-.5));d*=1.12
        g=tons(R,np.clip(k,0,1))
        if ponta is not None:
            c0=int(h*.58)
            for y in range(c0,h):
                t=(y-c0)/max(1,h-c0-1);m=r.rand(w)<t*1.35-.12;g[y][m]=tons(ponta,np.clip(k[y]*.55+.45*t,0,1))[m]
        return g
    return f
def cristal(R):
    def f(r,h,w):
        k=np.zeros((h,w))
        for x in range(w):k[:,x]=(.95,.7,.45,.25,.55)[int(x/w*5)%5]
        k+=np.linspace(-.12,.18,h)[:,None]
        for _ in range(max(1,h*w//40)):y,x=r.randint(h),r.randint(w);k[y,x]=1
        return tons(R,np.clip(k,0,1))
    return f
def pelo(C):
    def f(r,h,w):
        k=.35+.5*r.rand(1,w)+(ruido(r,h,w,2)-.5)*.3-.1*np.linspace(0,1,h)[:,None];return tons(C,np.clip(k,0,1))
    return f
def gema(R):
    def f(r,h,w):
        yy,xx=np.mgrid[0:h,0:w];d=np.hypot((xx-w*.38)/w,(yy-h*.34)/h);return tons(R,np.clip(1-d*1.35,0,1))
    return f
def lisa(R,k=.6):return lambda r,h,w:tons(R,np.full((h,w),k)+(r.rand(h,w)-.5)*.16)
def desenho(linhas,cores,fundo=None):
    """um desenho pronto, esticado sem borrar para o tamanho da folha"""
    H,W=len(linhas),len(linhas[0]);A=np.zeros((H,W,4))
    for j,l in enumerate(linhas):
        for i,c in enumerate(l):
            if c in cores:A[j,i]=(*cores[c],255)
    def f(r,h,w):
        y=(np.arange(h)*H//h)[:,None];x=(np.arange(w)*W//w)[None];g=A[y,x]
        if fundo is not None:b=fundo(r,h,w);m=g[...,3]<1;g[m]=np.concatenate([b[m][:,:3],np.full((m.sum(),1),255.)],1)
        return g
    return f
# ---------- a escultura ----------
class Peca:
    leve=False # nos monstros: sem avesso e sem a beirada de cada pixel dos brasões, que ninguém vê
    def __init__(s,sem):s.r=np.random.RandomState(zlib.crc32(sem.encode())&0x7fffffff);s.Q=[];s.T=[];s.o='body'
    def em(s,o):s.o=o;return s
    def folha(s,G,mat,fora=None,luz=False,den=None,gira=False):
        """malha de pontos [linha][coluna] com uma pintura só por cima. A linha 0 é a de cima do desenho"""
        G=np.asarray(G,float);d=den or DEN;H,W=G.shape[:2]
        lw=max(np.linalg.norm(G[:,1:]-G[:,:-1],axis=2).sum(1));lh=max(np.linalg.norm(G[1:]-G[:-1],axis=2).sum(0));w,h=max(1,int(round(lw*d))),max(1,int(round(lh*d)))
        im=np.asarray(mat(s.r,w,h).swapaxes(0,1) if gira else mat(s.r,h,w),float)
        if im.shape[2]==3:im=np.concatenate([im,np.full((h,w,1),255.)],2)
        t=len(s.T);s.T.append(np.clip(im,0,255).astype(np.uint8));c=G.reshape(-1,3).mean(0) if fora is None else np.asarray(fora,float)
        for i in range(H-1):
            for j in range(W-1):
                P=np.array([G[i,j],G[i+1,j],G[i+1,j+1],G[i,j+1]]);n=np.cross(P[2]-P[0],P[3]-P[1])
                if np.linalg.norm(n)<1e-6:continue
                n=nz(n)
                if n@(P.mean(0)-c)<0:n=-n
                U=[(j/(W-1),i/(H-1)),(j/(W-1),(i+1)/(H-1)),((j+1)/(W-1),(i+1)/(H-1)),((j+1)/(W-1),i/(H-1))];s.Q.append((s.o,P,t,U,n,luz))
        return G
    def placa(s,G,mat,esp=.35,avesso=None,beira=None,fora=None,luz=False):
        """folha com espessura: a frente pintada, o avesso escuro e a beira em volta"""
        G=np.asarray(G,float);H,W=G.shape[:2];c=G.reshape(-1,3).mean(0) if fora is None else np.asarray(fora,float);N=np.zeros_like(G)
        for i in range(H):
            for j in range(W):
                a=G[min(i+1,H-1),j]-G[max(i-1,0),j];b=G[i,min(j+1,W-1)]-G[i,max(j-1,0)];n=np.cross(a,b)
                if np.linalg.norm(n)<1e-6:n=G[i,j]-c
                n=nz(n);N[i,j]=n if n@(G[i,j]-c)>=0 else -n
        if fora is None: # chapa quase plana: todas as normais para o mesmo lado
            m=nz(N.reshape(-1,3).mean(0));N=np.where((N@m)[...,None]<0,-N,N)
        F=G+N*esp/2;B=G-N*esp/2;q=F.reshape(-1,3).mean(0);s.folha(F,mat,q-N.reshape(-1,3).mean(0)*50 if fora is None else fora,luz);av=avesso or lisa(np.array([[18,14,16],[30,24,26],[42,34,36]],float));s.leve or s.folha(B,av,B.reshape(-1,3).mean(0)+N.reshape(-1,3).mean(0)*50 if fora is None else c+(B.reshape(-1,3).mean(0)-c)*50)
        be=beira or av
        for f,b,o in((F[0],B[0],1),(F[-1],B[-1],-1)):s.folha([f,b],be,G.reshape(-1,3).mean(0),luz)
        for f,b in((F[:,0],B[:,0]),(F[:,-1],B[:,-1])):s.folha([f,b],be,G.reshape(-1,3).mean(0),luz)
        return F
    def tubo(s,L,R,mat,n=6,achata=1.,cima=(0,0,1),ponta=True,luz=False,den=None,torce=0):
        L=[V(*p) for p in L];R=list(R) if hasattr(R,'__len__') else [R]*len(L);A=[];u=None
        for i,p in enumerate(L):
            d=nz(L[min(i+1,len(L)-1)]-L[max(i-1,0)])
            if u is None:u=np.cross(d,cima);u=nz(u if np.linalg.norm(u)>.05 else np.cross(d,(1,0,0)))
            u=nz(u-d*(u@d));w=np.cross(d,u);A.append([p+R[i]*(cos(a)*u+sin(a)*achata*w) for a in np.arange(n+1)*2*pi/n+pi/n+torce*i])
        G=np.array(A);d=den or DEN;t0=len(s.T);s.folha(G,mat,None,luz,d);k=len([1 for q in s.Q if q[2]==t0])
        # as normais saem do eixo, não do centro da peça
        for i in range(len(s.Q)-k,len(s.Q)):
            o,P,t,U,nn,l=s.Q[i];c=P.mean(0);e=min(((np.linalg.norm(c-(a+(b-a)*np.clip(((c-a)@(b-a))/((b-a)@(b-a)+1e-9),0,1))),a+(b-a)*np.clip(((c-a)@(b-a))/((b-a)@(b-a)+1e-9),0,1)) for a,b in zip(L,L[1:])),key=lambda z:z[0])[1]
            if nn@(c-e)<0:s.Q[i]=(o,P,t,U,-nn,l)
        if ponta:
            for a,c in((A[0],L[0]),(A[-1],L[-1])):
                if np.linalg.norm(a[0]-c)>.12:s.folha([a[:-(-(n+1)//2)],a[(n+1)//2:][::-1] if n%2 else a[n//2:][::-1]],mat,np.mean(L,0),luz,d)
        return A
    def caixa(s,c,t,mats,R=None,luz=False,den=None):
        """mats: um só, ou dict com frente, tras, lado, cima, baixo"""
        c=V(*c);h=V(*t)/2;m=lambda k:mats if callable(mats) else mats.get(k,mats['*']);P=lambda x,y,z:c+((R@(V(x,y,z)*h)) if R is not None else V(x,y,z)*h)
        for k,g in dict(frente=[[P(-1,1,-1),P(1,1,-1)],[P(-1,-1,-1),P(1,-1,-1)]],tras=[[P(1,1,1),P(-1,1,1)],[P(1,-1,1),P(-1,-1,1)]],esq=[[P(1,1,-1),P(1,1,1)],[P(1,-1,-1),P(1,-1,1)]],dir=[[P(-1,1,1),P(-1,1,-1)],[P(-1,-1,1),P(-1,-1,-1)]],cima=[[P(-1,1,1),P(1,1,1)],[P(-1,1,-1),P(1,1,-1)]],baixo=[[P(-1,-1,-1),P(1,-1,-1)],[P(-1,-1,1),P(1,-1,1)]]).items():
            s.folha(g,m('lado' if k in('esq','dir') and not callable(mats) and k not in mats else k),c,luz,den)
    def sprite(s,linhas,cores,c,larg,esp=.6,R=None,luz=''):
        """desenho recortado com espessura: brasões, chifres chatos, penas. luz: as letras que acendem"""
        H,W=len(linhas),max(map(len,linhas));linhas=[l.ljust(W,'.') for l in linhas];u=larg/W;c=V(*c);R=np.eye(3) if R is None else R;P=lambda i,j,z:c+R@V((i-W/2)*u,(H/2-j)*u,z)
        for lz in(False,True):
            ok=[[(ch in cores) and ((ch in luz)==lz) for ch in l] for l in linhas]
            if not any(map(any,ok)):continue
            L=[''.join(ch if ok[j][i] else '.' for i,ch in enumerate(l)) for j,l in enumerate(linhas)];im=lambda r,h,w,L=L:np.asarray(desenho(L,cores)(r,H,W))
            for z,f in((-esp/2,1),(esp/2,-1)):
                k=len(s.T);s.folha([[P(0,0,z),P(W,0,z)],[P(0,H,z),P(W,H,z)]],lambda r,h,w:np.zeros((h,w,3)),c+R@V(0,0,9*f),lz);s.T[k]=np.clip(im(None,H,W),0,255).astype(np.uint8)
            for j in range(0 if s.leve else H):
                for i in range(W):
                    if not ok[j][i]:continue
                    q=lambda a,b,o:s.folha([[a[0],a[1]],[b[0],b[1]]],lisa(np.array([cores[linhas[j][i]]])*.72,0),o,lz)
                    if j==0 or not ok[j-1][i]:q((P(i,j,-esp/2),P(i+1,j,-esp/2)),(P(i,j,esp/2),P(i+1,j,esp/2)),P(i,j+3,0))
                    if j==H-1 or not ok[j+1][i]:q((P(i,j+1,-esp/2),P(i+1,j+1,-esp/2)),(P(i,j+1,esp/2),P(i+1,j+1,esp/2)),P(i,j-3,0))
                    if i==0 or not ok[j][i-1]:q((P(i,j,-esp/2),P(i,j+1,-esp/2)),(P(i,j,esp/2),P(i,j+1,esp/2)),P(i+3,j,0))
                    if i==W-1 or not ok[j][i+1]:q((P(i+1,j,-esp/2),P(i+1,j+1,-esp/2)),(P(i+1,j,esp/2),P(i+1,j+1,esp/2)),P(i-3,j,0))
    def espelha(s,de,para=None):
        """copia para o outro lado tudo o que foi feito desde 'de'"""
        X=V(-1,1,1)
        for o,P,t,U,n,l in s.Q[de:len(s.Q)]:
            o2={'leftArm':'rightArm','leftLeg':'rightLeg'}.get(o,o);s.Q.append((o2,P*X,t,U,n*X,l))
    # ---- fechar
    def fecha(s):
        ch={};U=[];qual=[]
        for t in s.T:
            k=(t.shape,t.tobytes());
            if k not in ch:ch[k]=len(U);U.append(t)
            qual.append(ch[k])
        o=sorted(range(len(U)),key=lambda i:(-U[i].shape[0],-U[i].shape[1]));area=sum((t.shape[0]+1)*(t.shape[1]+1) for t in U);W=64
        while W*W<area*1.08 or W<max(t.shape[1] for t in U):W*=2
        x=y=alto=0;pos={}
        for i in o:
            h,w=U[i].shape[:2]
            if x+w>W:x=0;y+=alto;alto=0
            pos[i]=(x,y);x+=w;alto=max(alto,h)
        H=-(-(y+alto)//16)*16;im=np.zeros((H,W,4),np.uint8)
        for i,(x,y) in pos.items():h,w=U[i].shape[:2];im[y:y+h,x:x+w]=U[i]
        Q=[]
        for os_,P,t,uv,n,l in s.Q:
            i=qual[t];x,y=pos[i];h,w=U[i].shape[:2];e=.02
            Q.append((os_,P,np.array([((x+e+(w-2*e)*a)/W,(y+e+(h-2*e)*b)/H) for a,b in uv]),n,l))
        return Q,im
PIVO=dict(head=(0,24,0),body=(0,24,0),rightArm=(-5,22,0),leftArm=(5,22,0),rightLeg=(-1.9,12,0),leftLeg=(1.9,12,0))
def grava(nome,Q):
    """formato curto com ossos: -2, quantos ossos e, em cada um, nome, pivô, acesos e os quadriláteros em inteiros"""
    os_=[o for o in PIVO if any(q[0]==o for q in Q)];p=AS+'malhas/'+nome+'.bin';os.makedirs(os.path.dirname(p),exist_ok=True);b=[struct.pack('>ii',-2,len(os_))]
    for o in os_:
        L=sorted((q for q in Q if q[0]==o),key=lambda q:not q[4]);n=o.encode();pv=PIVO[o];b.append(struct.pack('>h',len(n))+n+struct.pack('>3f',pv[0],24-pv[1],pv[2])+struct.pack('>ii',sum(q[4] for q in L),len(L)))
        for _,P,U,nn,_l in L:
            for p_,u in zip(P,U):b.append(struct.pack('>5h',*(int(round(v*800)) for v in(p_[0],24-p_[1],p_[2])),*(int(round(v*8192)) for v in u)))
            b.append(struct.pack('>3b',*(int(round(v*127)) for v in(nn[0],-nn[1],nn[2]))))
    open(p,'wb').write(b''.join(b))
def foto(L,tam=300,giro=-30,incl=12,esc=None,luz=True,fundo=None,centro=None,larg=None):
    """retrato sem suavizar: L=[(quads, textura)]"""
    larg=larg or tam;M=giroX(incl)@giroY(giro);A=[];s=V(-1,1,-1)
    for Q,im in L:
        for o,P,U,n,l in Q:A.append(((P*s)@M.T,U,(n*s)@M.T,l,im))
    pts=np.concatenate([a[0] for a in A]);mi,ma=pts.min(0),pts.max(0);e=esc or min((larg-4)/(ma[0]-mi[0]),(tam-4)/(ma[1]-mi[1]));c=(mi+ma)/2 if centro is None else np.asarray(centro);Z=np.full((tam,larg),-1e9);O=np.zeros((tam,larg,4),np.uint8);sol=nz(V(-.35,.75,.62))
    for P,U,n,l,im in A:
        X=np.stack([(P[:,0]-c[0])*e+larg/2,tam/2-(P[:,1]-c[1])*e],1);f=1. if l or not luz else min(1.12,.60+.52*abs(n@sol) if n[2]<0 else .62+.5*max(0,n@sol))
        for t in((0,1,2),(0,2,3)):
            a,b,d=X[list(t)];D=(b[0]-a[0])*(d[1]-a[1])-(d[0]-a[0])*(b[1]-a[1])
            if abs(D)<1e-6:continue
            x0,x1=max(0,int(floor(min(a[0],b[0],d[0])))),min(larg-1,int(ceil(max(a[0],b[0],d[0]))));y0,y1=max(0,int(floor(min(a[1],b[1],d[1])))),min(tam-1,int(ceil(max(a[1],b[1],d[1]))))
            if x1<x0 or y1<y0:continue
            yy,xx=np.mgrid[y0:y1+1,x0:x1+1]+.5;w1=((xx-a[0])*(d[1]-a[1])-(d[0]-a[0])*(yy-a[1]))/D;w2=((b[0]-a[0])*(yy-a[1])-(xx-a[0])*(b[1]-a[1]))/D;w0=1-w1-w2;m=(w0>=-1e-4)&(w1>=-1e-4)&(w2>=-1e-4)
            if not m.any():continue
            z=w0*P[t[0],2]+w1*P[t[1],2]+w2*P[t[2],2];u=w0*U[t[0],0]+w1*U[t[1],0]+w2*U[t[2],0];v=w0*U[t[0],1]+w1*U[t[1],1]+w2*U[t[2],1];H,W=im.shape[:2];cor=im[np.clip((v*H).astype(int),0,H-1),np.clip((u*W).astype(int),0,W-1)]
            S=Z[y0:y1+1,x0:x1+1];m&=(cor[...,3]>127)&(z>S);S[m]=z[m];k=cor[m].astype(float);k[:,:3]=np.clip(k[:,:3]*f,0,255);O[y0:y1+1,x0:x1+1][m]=k.astype(np.uint8)
    if fundo is not None:o=np.zeros((tam,larg,4),np.uint8);o[:]=(*fundo,255);m=O[...,3]>0;o[m]=O[m];O=o
    return Image.fromarray(O)
# ---------- medidas do corpo ----------
def se(a,rx,rz,n=4,cx=0,cz=0,y=0):
    """ponto de um contorno arredondado; ângulo 0 na frente, crescendo para a esquerda do corpo"""
    a=radians(a);S,C=sin(a),cos(a);r=(abs(S)**n+abs(C)**n)**(-1/n);return V(cx+S*r*rx,y,cz-C*r*rz)
def anel(y,rx,rz,n=4,a0=-180,a1=180,k=20,cx=0,cz=0):return [se(a,rx,rz,n,cx,cz,y) for a in np.linspace(a0,a1,k+1)]
DOU=rampa('3e2408 7a4c10 b8801e e6b63a fce58a fffbe0');PRA=rampa('2c3340 5a6678 8d9cb0 c0ccda eaf1f8 ffffff');BRO=rampa('2e1a0e 5c3418 8e5626 bf8240 e4b478 fbe6c0');FER=rampa('14161c 282c36 424854 646c7a 8e98a6 c0c8d2')
NEG=rampa('0a0a10 16161f 24242f 383846 585868 8a8a9c');COURO=rampa('1c0f08 361e10 54321c 784c2c a2714a');MARF=rampa('4a3a28 8a7454 c2ac84 e8d8b4 fff8e4')
PALHA=rampa('5a4420 8a6c34 b89850 dcc27c f4e4ac');CARNE=rampa('5a3018 8a5030 b87a50')
# ---------- chifres ----------
def curva(P,k=10):
    """linha suave que passa por estes pontos"""
    P=[V(*p) for p in P];P=[2*P[0]-P[1]]+P+[2*P[-1]-P[-2]];o=[]
    for i in range(1,len(P)-2):
        for t in np.linspace(0,1,k,endpoint=False):a,b,c,d=P[i-1:i+3];o.append(.5*(2*b+(c-a)*t+(2*a-5*b+4*c-d)*t*t+(3*b-a-3*c+d)*t**3))
    return o+[P[-2]]
def chifre(p,P,r,mat,n=7,k=5,fim=.08,fino=1.15,**kw):
    L=curva(P,k);m=len(L)-1;p.tubo(L,[max(fim,r*(1-(i/m)**fino)+.02) for i in range(m+1)],mat,n,**kw);return L
def chato(p,P,larg,mat,beira,esp=.5,k=6,fim=.1,cresce=None):
    """chifre de metal chato, como o dos elmos antigos: P é a linha do meio, larg a largura em cada trecho"""
    L=curva(P,k);m=len(L)-1;W=np.interp(np.linspace(0,1,m+1),np.linspace(0,1,len(larg)),larg);G=[]
    for i,c in enumerate(L):
        d=nz(L[min(i+1,m)]-L[max(i-1,0)]);u=nz(np.cross(d,(0,0,1)));w=max(fim,W[i])/2;G.append([c-u*w,c+u*w])
    G=np.array(G);return p.placa(np.stack([G[:,0],G.mean(1)+V(0,0,-.12),G[:,1]],1),mat,esp,avesso=mat,beira=beira)
def chifres(p,E,n):
    """um par por elemento; n é o nível, que faz crescer"""
    t,R,P=E['chifre'];g=(.62,.78,.92,1.08,1.25)[n-1];lz=n>=5;B=E['metal'];de=len(p.Q);X=lambda *a:V(*a);pt=P if n>=2 else None;m=corno(R,5,pt);be=ouro(B,1);me=ouro(B)
    esc=lambda L,o:[V(*o)+(V(*q)-V(*o))*g for q in L]
    if t=='oni': # grossos, saem de lado e sobem
        o=(3.6,32.4,-3.4);chifre(p,esc([o,(5.6,34.0,-4.6),(6.6,37.2,-4.9),(5.6,40.6,-3.6),(5.0,42.6,-2.4)],o),1.35*g**.5,m)
        if n>=4:o=(1.7,34.0,-4.4);chifre(p,esc([o,(2.2,35.8,-5.8),(2.4,38.0,-5.8)],o),.72,m)
    elif t=='touro': # largos, para os lados e para a frente
        o=(4.6,31.4,-1.4);chifre(p,esc([o,(8.0,31.6,-2.2),(10.6,33.6,-4.0),(10.8,36.8,-5.2),(9.8,39.0,-5.4)],o),1.55*g**.4,m)
    elif t=='carneiro': # dão a volta ao lado da cabeça
        o=(4.2,32.6,-2.0);chifre(p,esc([o,(6.8,34.4,-1.2),(8.6,33.4,1.6),(8.4,30.0,2.8),(7.8,27.4,1.0),(8.2,27.0,-2.2),(9.0,28.6,-4.4)],o),1.5*g**.4,m)
    elif t=='dragao': # deitados para trás, com um menor embaixo
        o=(3.4,33.0,-2.2);chifre(p,esc([o,(5.2,35.4,-.6),(6.2,37.4,3.0),(5.8,40.2,6.6),(5.0,42.4,8.0)],o),1.3*g**.5,m)
        o=(4.8,30.6,-.4);chifre(p,esc([o,(6.8,31.0,1.4),(7.6,32.0,4.0),(7.2,33.8,6.0)],o),.85,m)
        if n>=4:
            for i in range(3):o=(0,34.8-i*.9,-1+i*2.6);p.tubo([o,V(*o)+(0,2.0*g-i*.3,.9)],[.7,.06],m,5)
    elif t=='veado': # galhada
        o=(2.8,33.4,-3.0);L=chifre(p,esc([o,(4.4,36.2,-3.4),(6.6,38.6,-3.0),(7.6,41.8,-2.0),(6.8,44.4,-1.4)],o),.72*g**.5,m,6,luz=False)
        for i,(v,c) in enumerate((((-.4,2.6,-1.6),6),((2.2,1.6,-1.0),9),((-1.8,2.4,.3),12),((2.0,1.8,.4),15))):
            if i<n and c<len(L):a=L[c];chifre(p,[a,a+V(*v)*.55*g,a+V(*v)*g+V(0,.5,0)],.42,m,5,4)
    elif t=='gelo': # leque de cristais
        for i,(x,a,h) in enumerate(((1.6,14,7.2),(3.0,32,9.4),(4.2,54,7.4),(4.9,78,5.2))):
            if i>=min(4,n+1):continue
            o=V(x,32.2-i*.7,-4.2+i*.8);d=V(sin(radians(a)),cos(radians(a)),-.10+.10*i);p.tubo([o,o+d*h*g*.5,o+d*h*g],[.62,.78,.05],cristal(R),5,luz=n>=4)
    elif t=='raio': # chapas em zigue-zague
        o=(1.8,31.4,-5.9);G=esc([o,(5.4,34.6,-6.0),(4.4,36.0,-6.0),(8.6,39.4,-5.6),(7.4,40.6,-5.6),(11.0,45.2,-5.0)],o);W=[1.7,1.9,1.5,1.5,1.2,.1];A=[]
        for i,c in enumerate(G):A.append([V(*c)+V(-.7,.55,0)*W[i],V(*c)+V(.7,-.55,0)*W[i]])
        p.placa(np.array(A),ouro(R,1),.55,avesso=ouro(R,1),beira=lisa(R,.95),luz=lz)
    elif t=='onda': # barbatanas que enrolam como a crista de uma onda
        o=(1.6,31.2,-5.9);chato(p,esc([o,(4.6,34.0,-6.1),(8.2,35.6,-5.8),(10.8,38.4,-5.2),(10.6,41.4,-4.8),(8.6,41.8,-4.8),(8.4,40.0,-5.0)],o),[1.4,2.5,2.8,2.2,1.5,1.0,.3],m2(R,P),be,.5)
        if n>=3:o=(4.4,33.6,-5.6);chato(p,esc([o,(5.2,37.0,-5.4),(4.2,39.4,-5.0),(2.8,39.4,-5.0)],o),[1.6,1.5,1.0,.2],m2(R,P),be,.4)
    elif t=='lua': # o par largo e dourado, em meia-lua
        o=(1.2,31.2,-6.0);chato(p,esc([o,(4.4,32.6,-6.2),(7.2,35.6,-6.0),(8.4,39.4,-5.4),(7.6,43.4,-4.8)],o),[1.6,2.3,2.5,1.9,.2],m2(R,P),be,.5)
    elif t=='pena': # finos, compridos, inclinados para trás
        for i,(a,h) in enumerate(((16,12.5),(36,10.5),(58,8))):
            if i>=(n+2)//2:continue
            o=V(2.6+i*.9,32.6-i*.6,-3.8+i*1.2);d=V(sin(radians(a)),cos(radians(a)),.32+.1*i);chato(p,[o,o+d*h*g*.5+V(0,0,-.5),o+d*h*g],[.7,1.7,.12],m2(R,P),be,.35)
    elif t=='lamina': # duas lâminas retas e altas
        o=V(1.5,31.6,-5.6);chato(p,[o,o+V(2.2,5.4,.2)*g,o+V(3.2,12.6,1.2)*g],[1.5,2.0,.1],m2(R,P),be,.45)
        if n>=4:o=V(4.4,31.4,-4.2);chato(p,[o,o+V(3.2,3.4,0)*g,o+V(4.4,8.0,.8)*g],[1.1,1.4,.1],m2(R,P),be,.4)
    elif t=='vazio': # para dentro, fechando um anel em cima da cabeça
        o=(4.0,31.8,-3.0);chifre(p,esc([o,(7.2,34.0,-3.4),(7.8,38.4,-2.8),(5.0,41.8,-2.0),(1.6,42.2,-1.6)],o),1.25*g**.5,m)
        if n>=3:o=(4.9,30.4,-.6);chifre(p,esc([o,(7.6,30.2,.2),(9.4,32.4,.8),(9.0,35.4,1.0)],o),.8,m)
    elif t=='caveira': # chifres de osso, quebrados e tortos
        o=(3.8,32.2,-2.6);chifre(p,esc([o,(7.0,33.2,-3.4),(9.6,36.0,-3.0),(9.2,39.8,-1.6),(7.2,42.0,-.8),(7.6,44.0,-1.2)],o),1.3*g**.5,m)
        if n>=4:o=(2.0,34.4,-3.2);chifre(p,esc([o,(2.6,37.0,-4.2),(2.0,39.6,-3.8)],o),.7,m)
    elif t=='gazela': # retos, em espiral
        o=(2.6,33.4,-3.2);chifre(p,esc([o,(4.0,37.0,-2.6),(4.8,41.0,-1.0),(6.2,45.0,.6)],o),.95*g**.5,corno(R,3,pt),6,torce=.35)
    p.espelha(de)
    if t=='caos': # um inteiro de cada lado, nunca iguais
        chifre(p,esc([(3.6,32.4,-3.4),(6.2,34.0,-4.6),(7.6,38.0,-4.4),(5.8,42.2,-2.6),(6.8,45.0,-1.4)],(3.6,32.4,-3.4)),1.4*g**.5,m)
        q=corno(E['seda2'],4,pt);chifre(p,esc([(-4.4,31.6,-1.8),(-8.0,31.8,-2.6),(-10.4,34.2,-3.8),(-9.6,37.6,-4.4)],(-4.4,31.6,-1.8)),1.5*g**.4,q)
        if n>=3:chifre(p,esc([(-2.0,34.0,-3.6),(-2.6,37.2,-4.2),(-1.8,40.4,-3.4)],(-2,34,-3.6)),.75,m)
def m2(R,P):
    """chapa de metal com friso no meio e a ponta de outra cor"""
    def f(r,h,w):
        x=np.linspace(-1,1,w)[None];k=.82-.42*np.abs(x)**1.4;k=np.repeat(k,h,0)+(r.rand(h,w)-.5)*.10;k[:,w//2]=.98
        if w>4:k[:,0]=.12;k[:,-1]=.12
        g=tons(R,np.clip(k,0,1))
        for y in range(int(h*.55),h):
            t=(y/h-.55)/.45;m=r.rand(w)<t*1.3-.1;g[y][m]=tons(P,np.clip(k[y]*.6+.4*t,0,1))[m]
        return g
    return f
# ---------- elmo ----------
def elmo(E,n,nome,sem_chifre=False):
    p=Peca(nome+str(n)).em('head');R,L,B,C=E['placa'],E['seda'],E['metal'],E['pano'];rico=n>=2
    ys=np.array([29,30.2,31.4,32.6,33.6,34.4,35.0,35.3]);rs=5.65*(1-np.clip((ys-29)/6.32,0,1)**3)**(1/2.2);G=[anel(y,r,r,5.5-3*((y-29)/6.3)**2) for y,r in zip(ys,rs)][::-1]
    def casco(r,h,w):
        y=np.linspace(1,0,h)[:,None];x=np.arange(w);k=np.repeat((.42+.30*y)[:,:],w,1)+(ruido(r,h,w,2)-.5)*.10;passo=max(5,w//16);k=k.copy()
        for i in range(0,w,passo):
            k[:,i]=.06;k[:,(i+1)%w]+=.26
            if rico:
                for yy in range(3,h-1,3):k[yy,(i+passo//2)%w]=1.;k[min(h-1,yy+1),(i+passo//2)%w]=.05
        g=tons(R,np.clip(k,0,1));return g
    p.folha(G,casco,(0,29,0))
    if rico: # nervuras de metal que sobem do cinto do elmo ao topo
        for a in ((0,60,-60,120,-120,180) if n<4 else range(-180,180,30)):
            H=[[se(a+d,r+.16,r+.16,5.5-3*((y-29)/6.3)**2,y=y) for d in(-2.6,2.6)] for y,r in zip(ys[:-1],rs[:-1])][::-1];p.folha(H,ouro(B,1),(0,29,0))
    p.tubo([(0,35.1,0),(0,35.7,0),(0,36.1,0)],[1.5,1.2,.3],ouro(B,1),8)
    p.folha([anel(30.3,5.95,5.95,5.5),anel(29.2,6.0,6.0,5.5)],ouro(B),(0,29,0)) # o cinto do elmo
    p.folha([anel(29.2,6.0,6.0,5.5),anel(29.1,4.9,4.9,5.5)],lisa(NEG,.2),(0,33,0))
    # aba da frente
    A=np.linspace(-66,66,11);V1=[[se(a,r,r+e*cos(radians(a))*1.0,4.4,y=y-.35*(1-cos(radians(a*1.2)))) for a in A] for y,r,e in((30.0,5.8,0),(29.7,6.2,1.0),(29.25,6.5,1.9))];p.placa(V1,laca(R,B if rico else None),.32,avesso=lisa(L,.3),beira=ouro(B,1),fora=(0,24,3))
    # saia da nuca: três lâminas atadas, abrindo para baixo
    for i in range(3 if n>1 else 2):
        r0,r1,y=5.7+.75*i,6.75+.85*i,29.2-1.95*i;a0=58+i*5;G=[anel(yy,r,r,4.2,a0,360-a0,18) for yy,r in((y,r0),(y-1.2,(r0+r1)/2-.05),(y-2.35,r1))];p.placa(G,lamelar(R,L,B if n>=3 and i==2 else None),.28,avesso=lisa(L,.2),beira=ouro(B,1) if rico and i==2 else lisa(R,.7),fora=(0,y+2,0))
    # asas viradas dos lados do rosto, com o emblema
    de=len(p.Q);G=[[V(4.9,y,-4.2),V(6.4,y+.1,-5.5),V(7.9,y+.2,-5.3),V(9.0,y+.3,-4.0)] for y in(29.3,27.4,25.9)];G[2]=[q+V(-.3*j,.35*j,0) for j,q in enumerate(G[2])]
    p.placa(G,laca(L if n<3 else R,B,.6) if n<3 else desenho(E['mon'],E['cores'],laca(L,B,.6)),.3,avesso=laca(R),beira=ouro(B,1),fora=(5.5,27.5,2));p.espelha(de)
    if n>=3:mascara(p,E,n)
    if not sem_chifre:
        if E['chifre'][0] in('lua','onda','raio','lamina') or n>=2:p.placa([[V(-2.1,31.8,-5.75),V(0,32.2,-6.35),V(2.1,31.8,-5.75)],[V(-1.7,30.2,-5.95),V(0,30.0,-6.65),V(1.7,30.2,-5.95)]],ouro(B),.3,beira=ouro(B,1),fora=(0,31,0))
        chifres(p,E,n)
    if n>=2:p.sprite(E['mon'],E['cores'],(0,33.1+(.5 if n>3 else 0),-6.75),(3.2,3.6,4.0,4.6)[n-2],.55,luz=E['acende'] if n>=4 else '')
    if n>=5: # cordões e contas que descem das têmporas
        de=len(p.Q)
        for i,z in enumerate((-3.4,-2.4)):p.tubo([(6.3,28.2,z),(6.7,26.4,z),(6.6,24.0-i*.7,z-.2)],[.22,.24,.2],corda(L),5);p.tubo([(6.6,24.1-i*.7,z-.2),(6.6,22.4-i*.7,z-.2)],[.35,.55],pelo(L),6)
        p.espelha(de)
    return p
def mascara(p,E,n):
    """meia-máscara de guerra: nariz, bigode, dentes e papada; os olhos ficam de fora"""
    M,B,L=E['mascara'],E['metal'],E['seda'];A=np.linspace(-80,80,17);ys=[(26.85,4.72),(26.0,4.86),(25.0,4.9),(23.9,4.66)];G=[]
    for i,(y,r) in enumerate(ys):
        l=[]
        for a in A:
            q=se(a,r,r,4.6,y=y+(.42*(1-cos(radians(a)*1.1)) if i==0 else 0));k=max(0,1-abs(a)/17);q[2]-=(.35,.95,.5,.75)[i]*k;q[1]+=(.75 if i==0 else 0)*max(0,1-abs(a)/11);q[2]-=.35*max(0,1-abs(abs(a)-34)/14) if i in(1,) else 0;l.append(q)
        G.append(l)
    def cara(r,h,w):
        k=np.full((h,w),.5)+(ruido(r,h,w,2)-.5)*.12-.22*np.linspace(0,1,h)[:,None];c=w/2-.5
        for x in range(w):
            d=abs(x-c)
            for y in range(h):
                if abs(y-(1.2+d*.22))<.6 and d>3:k[y,x]+=.22 # a maçã do rosto
                if abs(y-(3.0+d*.10))<.6 and 3<d<w*.34:k[y,x]-=.26 # a ruga
        k[0]=.95;g=tons(M,np.clip(k,0,1));b=int(h*.60);hw=w*.21
        for x in range(w):
            d=abs(x-c)
            if d<hw:
                for j in range(2 if h<8 else 3):g[min(h-1,b+j),x]=M[0]*.4
                g[b,x]=MARF[-1] if int(d)%2==0 else MARF[2]
                if h>=8:g[b+2,x]=MARF[-2] if int(d+1)%2==0 else MARF[1]
            if abs(d-hw*.78)<.6:
                for j in(-1,0,1):g[min(h-1,b+j),x]=B[-2] if j else B[-1]
        g[-1]=B[1];return g
    p.folha(G,cara,(0,25,2))
    p.folha([G[-1],[q*V(.9,1,.9)+V(0,-.1,0) for q in G[-1]]],lisa(NEG,.1),(0,30,0));q=np.array(G);p.folha([q[:,0],q[:,0]*V(.86,1,.9)],ouro(B,1),(0,25,-9));p.folha([q[:,-1],q[:,-1]*V(.86,1,.9)],ouro(B,1),(0,25,-9))
    if n>=4 and E.get('barba') is not None: # bigode e barbicha
        de=len(p.Q);c=E['barba'];p.tubo(curva([(.5,26.0,-5.9),(2.0,25.7,-6.1),(3.6,24.6,-5.7),(4.1,23.2,-5.5)],3),np.linspace(.42,.06,10),pelo(c),5);p.espelha(de);p.tubo([(0,24.2,-5.5),(0,22.8,-5.9),(0,21.6,-5.7)],[.55,.45,.06],pelo(c),5)
    for i in range(1 if n<5 else 2):y=24.1-i*1.05;r=4.7+.3*i;p.placa([anel(y,r,r+.1,4.4,-52+i*8,52-i*8,8),anel(y-1.25,r+.3,r+.45,4.4,-46+i*8,46-i*8,8)],lamelar(E['placa'],L),.22,avesso=lisa(L,.2),beira=ouro(B,1),fora=(0,y+2,2))
# ---------- peitoral ----------
def peitoral(E,n,nome,arma=True):
    p=Peca(nome+str(n)).em('body');R,L,B,C=E['placa'],E['seda'],E['metal'],E['pano'];rico=n>=2;lam=lamelar(R,L);lc=laca(R,B if rico else None,reb=4 if n in(1,2) else 0)
    # tronco: cinco lâminas que se cobrem
    N=5
    for i in range(N):
        y1=12.3+i*1.85;y0=y1+2.15;rx=4.72+.10*i;rz=2.82+.13*i;m=(lam if i%2==0 or n>=4 else lc) if E.get('do','seda')=='seda' else lc
        p.folha([anel(y0,rx,rz,4.6),anel((y0+y1)/2,rx+.22,rz+.24,4.6),anel(y1,rx+.36,rz+.36,4.6)],m,(0,y1+1,0));p.folha([anel(y1,rx+.36,rz+.36,4.6),anel(y1,rx-.1,rz-.1,4.6)],lisa(R,.1),(0,y1+5,0))
    # placa do peito e das costas
    for f in(1,-1):
        def P(x,y,z):return V(x,y,z*f)
        G=[[P(x,y,-(3.55+z-.03*x*x*.6)) for x in np.linspace(-w,w,7)] for y,w,z in((23.5,3.1,-.25),(22.4,4.1,.06),(21.2,4.75,.2),(20.4,4.9,.12))];p.placa(G,(desenho(E['mon'],E['cores'],laca(R,B)) if 0 else laca(R,B if rico else None)),.42,beira=ouro(B,1),fora=(0,21.5,0))
    if n>=2:p.sprite(E['mon'],E['cores'],(0,20.9 if n<3 else 19.9,-4.2),(2.5,3.0,3.6,4.2)[n-2],.5,luz=E['acende'] if n>=5 else '')
    # alças e gola
    de=len(p.Q);p.placa([[V(x,y,z) for x in(1.9,3.7)] for y,z in((22.9,-3.6),(24.3,-3.0),(24.85,-1.5),(24.9,0),(24.85,1.5),(24.3,3.0),(22.9,3.6))],laca(R,B if rico else None),.4,beira=ouro(B,1),fora=(2.8,20,0));p.espelha(de)
    p.folha([anel(25.0,4.0,3.4,3.4),anel(24.1,4.35,3.2,3.4),anel(23.2,4.2,3.0,3.4)],pano(C,E.get('mot'),E.get('fio'),B if n>=3 else None),(0,24,0));p.folha([anel(25.0,4.0,3.4,3.4),anel(24.4,3.6,3.0,3.4)],lisa(C,.25),(0,30,0))
    # faixa da cintura com o nó
    p.folha([anel(13.4,5.25,3.4,4.6),anel(12.5,5.4,3.5,4.6),anel(11.5,5.25,3.4,4.6)],corda(L) if E.get('corda') else pano(L if n>1 else C,None,None,B if n>=4 else None,.7),(0,12.5,0))
    p.caixa((0,12.5,-3.75),(1.7,1.7,.9),pano(L,None,None,None,.6),giroZ(8))
    for s_ in(-1,1):p.tubo([(s_*.6,12.6,-3.9),(s_*2.1,13.5,-4.2),(s_*2.7,12.5,-4.1),(s_*1.0,12.2,-4.0)],[.3,.62,.55,.3],pano(L,dobra=.6),5,achata=.6);p.placa([[V(s_*.3,12.0,-3.9),V(s_*1.3,12.0,-3.9)],[V(s_*.8,10.2,-4.2),V(s_*2.0,10.2,-4.1)],[V(s_*.9,8.7,-4.1),V(s_*2.3,8.9,-4.0)]],pano(L,None,None,B),.2,fora=(0,10,0))
    if n>=3:p.sprite(['..x...x..','.xox.xox.','.xo.x.ox.','..xxoxx..','....x....','...xox...','..x.x.x..','..x.x.x..','..o.o.o..','..o.o.o..'],dict(x=L[2],o=L[-1]),(0,19.0,4.35),4.2,.5) # laço das costas
    # ---- braços
    p.em('leftArm');de=len(p.Q);cx=6.05
    p.folha([anel(24.15,2.1,2.1,3.4,cx=cx,k=14),anel(23.9,2.5,2.5,3.4,cx=cx,k=14),anel(20.6,2.75,2.75,3.4,cx=cx,k=14),anel(17.6,2.85,2.85,3.4,cx=cx,k=14),anel(16.9,2.45,2.45,3.4,cx=cx,k=14)],pano(C,E.get('mot') if n>=2 else None,E.get('fio'),B if n>=3 else None),(cx,20,0));p.folha([anel(24.15,2.1,2.1,3.4,cx=cx,k=14),[V(cx,24.3,0)]*15],lisa(C,.5),(cx,20,0))
    p.folha([anel(17.3,2.42,2.42,3.6,cx=cx,k=14),anel(13.4,2.36,2.36,3.6,cx=cx,k=14)],cota(FER) if n<4 else cota(mistura(FER,B,.45)),(cx,15,0))
    for a in((90,) if n<2 else (60,90,120) if n<4 else (30,60,90,120,150)):G=[[se(a+d,2.68,2.68,3.4,cx=cx,y=y) for d in(-10,10)] for y in(17.0,13.6)];p.placa(G,laca(R,None,.9),.26,beira=ouro(B,1),fora=(cx,15,0))
    p.folha([anel(13.3,2.4,2.4,3.6,cx=cx,k=14),anel(11.75,2.36,2.36,3.6,cx=cx,k=14)],pano(NEG if n>2 else COURO),(cx,13,0));p.folha([anel(11.75,2.36,2.36,3.6,cx=cx,k=14),[V(cx,11.75,0)]*15],pano(NEG if n>2 else COURO),(cx,15,0))
    p.folha([anel(13.9,2.7,2.7,3.6,cx=cx,k=14),anel(13.2,2.7,2.7,3.6,cx=cx,k=14)],ouro(B,1),(cx,13.5,0))
    p.placa([[V(x,y,z) for z in(-2.3,-.8,.8,2.3)] for x,y in((8.55,14.2),(8.8,13.2),(8.65,12.0),(8.3,11.5))],laca(R,B if rico else None),.36,beira=ouro(B,1),fora=(cx,13,0)) # dorso da mão
    p.sprite(['.xxx.','xooox','xoxox','xooox','.xxx.'],dict(x=B[2],o=B[-2]),(8.95,17.2,0),2.2,.4,giroY(90))
    # ombreira
    q=(3,4,4,5,6)[n-1];cima=25.4;lar=3.1+.13*n
    for i in range(q):
        y=cima-.6-i*1.72;x=8.35+.24*i;l=lar+.06*i;G=[[V(xx+x-.42*(abs(t)**2.2),yy,t*l) for t in np.linspace(-1,1,7)] for yy,xx in((y,0),(y-1,.24),(y-1.95,.42))];p.placa(G,lamelar(R,L,B if n>=3 and i==q-1 else None),.28,avesso=lisa(L,.2),beira=ouro(B,1) if rico and i==q-1 else lisa(R,.75),fora=(4,y,0))
    G=[[V(xx-.3*abs(t)**2,yy,t*(lar+.12)) for t in np.linspace(-1,1,7)] for xx,yy in((6.7,26.1),(7.9,25.9),(8.5,24.7))];p.placa(G,laca(R,B),.36,beira=ouro(B,1),fora=(6.5,22,0))
    for t in(-.62,.62):p.tubo([(6.9,26.1,t*lar),(8.0,26.3,t*lar),(8.7,25.0,t*lar)],[.24]*3,corda(L),5)
    if n>=4:
        p.sprite(E['mon'],E['cores'],(8.62+.24*(q//2),25.4-.6-(q//2)*1.72-.9,0),2.6,.4,giroY(90),luz=E['acende'] if n>=5 else '')
        t,RR,PP=E['chifre'];mt=cristal(RR) if t=='gelo' else corno(RR,4,PP)
        for i,z in enumerate((-1.7,0,1.7) if n>=5 else (0,)):o=V(7.7,26.1,z);chifre(p,[o,o+V(1.3,1.7,z*.15),o+V(1.5,3.9-abs(z)*.5,z*.3)],.62,mt,6,4,luz=t=='gelo' and n>=5)
    p.espelha(de);return p
# ---------- saiote e coxas ----------
def calcas(E,n,nome):
    p=Peca(nome+str(n)).em('body');R,L,B,C=E['placa'],E['seda'],E['metal'],E['pano'];rico=n>=2
    p.folha([anel(12.9,4.7,2.8,4.6),anel(10.6,4.8,2.9,4.6)],pano(C),(0,12,0));p.em('leftLeg');de=len(p.Q);cx=2.05
    p.folha([anel(11.9,2.12,2.42,3.8,cx=cx,k=14),anel(8.6,2.5,2.7,3.6,cx=cx,k=14),anel(5.6,2.66,2.8,3.4,cx=cx,k=14),anel(4.3,2.3,2.4,3.4,cx=cx,k=14)],pano(C,E.get('mot') if n>=2 else None,E.get('fio'),B if n>=3 else None),(cx,8,0))
    # avental da coxa: cartões presos no pano
    for i in range(2 if n<3 else 3):
        y=8.6-i*1.35;G=[[se(a,2.78+.05*i,2.95+.06*i,3.4,cx=cx,y=yy) for a in np.linspace(-52,62,6)] for yy in(y,y-1.25)];p.placa(G,laca(R,B if n>=4 else None),.2,beira=lisa(B,.6),fora=(cx,y,0))
    # saiote: painéis de lâminas na frente, do lado e atrás
    k=(3,3,4,4,5)[n-1]
    for i in range(k):
        y=11.9-i*1.6;ab=.18+.34*i;u=i==k-1;m=lamelar(R,L,B if n>=3 and u else None);be=ouro(B,1) if rico and u else lisa(R,.75);dy=1.85
        p.placa([[V(x+.05*i,yy,-(2.95+ab+e)) for x in(.12,1.4,2.8,4.1)] for yy,e in((y,0),(y-dy,.36))],m,.26,avesso=lisa(L,.2),beira=be,fora=(2,y,0))
        p.placa([[V(x+.05*i,yy,(2.85+ab+e)) for x in(.12,1.4,2.8,4.1)] for yy,e in((y,0),(y-dy,.36))],m,.26,avesso=lisa(L,.2),beira=be,fora=(2,y,0))
        p.placa([[V(4.55+ab+e,yy,z) for z in(-2.6-.06*i,-.9,.9,2.6+.06*i)] for yy,e in((y,0),(y-dy,.36))],m,.26,avesso=lisa(L,.2),beira=be,fora=(1,y,0))
    if n>=3:
        for x,z,o in((2.1,-(3.3+.34*k),(2,0,0)),):p.sprite(E['mon'],E['cores'],(x,11.9-(k-1)*1.6-.6,z-.35),1.9,.3,luz=E['acende'] if n>=5 else '')
    if n>=5:
        for x in(.9,3.4):p.tubo([(x,11.9-k*1.6+.2,-(3.25+.34*k)),(x,11.9-k*1.6-1.6,-(3.35+.34*k))],[.22,.5],pelo(L),6)
    p.espelha(de);return p
# ---------- grevas ----------
def botas(E,n,nome):
    p=Peca(nome+str(n)).em('leftLeg');R,L,B,C=E['placa'],E['seda'],E['metal'],E['pano'];rico=n>=2;cx=2.05
    p.folha([anel(6.4,2.5,2.55,3.6,cx=cx,k=14),anel(4.4,2.62,2.66,3.6,cx=cx,k=14),anel(1.4,2.42,2.46,3.6,cx=cx,k=14)],pano(NEG if n<2 else C),(cx,4,0))
    for a in((0,-34,34) if n<3 else (0,-30,30,-62,62)):
        w=13;G=[[se(a+d,2.98,3.02,3.2,cx=cx,y=y) for d in(-w,0,w)] for y in(6.3-abs(a)*.012,4,1.7+abs(a)*.008)];p.placa(G,laca(R,B if rico and n>=3 else None,1.),.3,beira=ouro(B,1) if rico else lisa(FER,.7),fora=(cx,4,0))
    # joelheira
    G=[[se(a,2.95+e,3.1+e,3.0,cx=cx,y=y-.012*abs(a)) for a in np.linspace(-64,64,7)] for y,e in((8.3,.55),(7.2,.35),(6.1,.1))];p.placa(G,laca(R,B if rico else None),.34,avesso=lisa(L,.3),beira=ouro(B,1),fora=(cx,7,2))
    if n>=2:p.sprite(E['mon'],E['cores'],(cx,7.35,-4.0),1.9,.35,luz=E['acende'] if n>=5 else '')
    for y in(5.4,2.6):p.folha([anel(y,2.78,2.82,3.4,cx=cx,k=12),anel(y-.55,2.78,2.82,3.4,cx=cx,k=12)],corda(L),(cx,y,0))
    # pé: meia de pano, sandália de palha e placas no peito do pé
    p.caixa((cx,.95,-.55),(4.7,1.7,5.6),pano(C if n<3 else NEG));p.caixa((cx+.75,.75,-3.7),(2.9,1.2,1.2),pano(C if n<3 else NEG));p.caixa((cx-1.45,.75,-3.8),(1.25,1.2,1.3),pano(C if n<3 else NEG));p.caixa((cx,-.02,-.8),(5.1,.5,7.2),dict(cima=corda(PALHA),baixo=lisa(COURO,.3),**{'*':corda(PALHA)}))
    for i in range(3):z=-1.7-i*.95;y=2.35-i*.42;p.placa([[V(cx+x,y-.10*x*x,z) for x in(-2.4,-1.2,0,1.2,2.4)],[V(cx+x,y-.45-.10*x*x,z-1.15) for x in(-2.4,-1.2,0,1.2,2.4)]],laca(R,B if n>=4 else None),.24,beira=ouro(B,1) if rico else lisa(R,.75),fora=(cx,-2,0))
    if n>=4:
        t,RR,PP=E['chifre'];mt=cristal(RR) if t=='gelo' else corno(RR,4,PP)
        for i in range(1 if n<5 else 2):o=V(4.9,5.6-i*2.2,.2);chifre(p,[o,o+V(1.2,.7,.4),o+V(1.7,2.3-.4*i,.9)],.5,mt,6,4,luz=t=='gelo' and n>=5)
    p.espelha(0);return p
# ---------- um estilo por elemento e por classe ----------
MON=dict(
 fogo=['.....x.....','....xx.....','....xox..x.','.x..xoxx.x.','.xx.xooxxx.','.xoxxoooox.','xxooooaoox.','xoooaaaoxx.','xooaawaoox.','.xoaawwaox.','..xxaaaxx..','....xxx....'],
 gelo=['.....x.....','..x.xox.x..','.xox.o.xox.','..xo.o.ox..','.x..ooo..x.','xoooowoooox','.x..ooo..x.','..xo.o.ox..','.xox.o.xox.','..x.xox.x..','.....x.....'],
 raio=['......xxxx.','.....xoox..','....xoox...','...xooxxx..','..xooaaox..','..xxxaox...','....xaox...','...xaox....','..xwox.....','..xox......','..xx.......'],
 veneno=['..xxxxxxx..','.xoooooooox','.xoxxxxxoox','.xx....xoox','...xxxxooxx','..xooooox..','.xooxxxx...','.xoox..xx..','.xoxxxxxox.','.xoooooaox.','..xxxxxwx..'],
 vento=['...xxxxx...','.xxoooooxx.','xoooxxxooox','xoxx...xoox','.x..xxx.xox','...xoax.xox','..xowx..xox','..xoxxxxoox','...xooooox.','.xxxxxxxx..','xooooooox..'],
 terra=['....xxx....','...xooox...','..xooaoox..','..xoawaox..','.xooaaooox.','.xoooooooox','xoxxoooxxox','xx..xxx..xx','.xxxxxxxxx.','xoooooooooox'[:11],'.xxxxxxxxx.'],
 agua=['....xxxx...','..xxoooox..','.xoooxxxox.','xooox...xox','xoox.xx.xox','xoox.xoxoox','xooox.xxxx.','xoaoox.....','.xowaooxxxx','..xxoaaooox','....xxxxxx.'],
 sombra=['.x.......x.','.xx.....xx.','.xox...xox.','.xoox.xoox.','.xoooxooox.','xooooooooox','xoawoooawox','.xooooooox.','..xoxoxox..','...xoxox...','....xxx....'],
 luz=['.....x.....','.x..xox..x.','..x.xox.x..','...xxxxx...','.xxxoooxxx.','xooxowoxoox','.xxxoooxxx.','...xxxxx...','..x.xox.x..','.x..xox..x.','.....x.....'],
 sangue=['.....x.....','....xox....','....xox....','...xooox...','..xooooox..','..xoaooox..','.xoawooooxx'[:11],'.xoaaoooox.','.xooaaooox.','..xooooox..','...xxxxx...'],
 astral=['.....x.....','....xox....','....xox....','...xooox...','xxxxoaoxxxx','.xooawaoox.','..xxoaoxx..','..xooxoox..','.xoxx.xxox.','.xx.....xx.','...........'],
 vazio=['...xxxxx...','..xoooooxx.','.xoxxxxooox','xoxaaaaxoox','xoxawwaxoox','xoxawwaxoox','xooxaaxooox','xoooxxoooox','.xoooooooox','..xxoooooxx','....xxxxx..'],
 dragao=['x.........x','xx..xxx..xx','xox.xox.xox','xooxoooxoox','.xoooooooox','.xoaxoxaox.','..xwooowx..','..xooooox..','...xoxox...','...xwowx...','....xxx....'],
 caos=['x....x....x','.x..xox..x.','..xxooaxx..','..xoaaoox..','.xoawwaoox.','xxoawwwaoxx','.xooawwaox.','..xooaaox..','..xxaooxx..','.x..xox..x.','x....x....x'],
 wither=['..xxxxxxx..','.xoooooooxx','.xoooooooox','.xoxxoxxoox','.xoxaoxaoox','.xoxxoxxoox','..xoooooox.','...xooooox.','...xoxoxox.','...xoxoxox.','....xxxxx..'],
 lutador=['...xxxxx...','..xoxoxoxx.','.xooxoxooox','.xoooooooox','xxoxxxxxoox','xoooaaaooox','xoxxxxxxoox','.xoooooooox','..xooooooxx','..xxxxxxx..','..xoooooxx.'],
 guerreiro=['.....x.....','....xox....','....xox....','x...xox...x','xx..xox..xx','xox.xox.xox','xooxxoxxoox','.xoooaooox.','..xxawaxx..','....xox....','....xxx....'],
 guardiao=['xxxxxxxxxxx','xoooooaoooo','xooooawaoox','xoooaawaaox','xooooawaoox','xooooaaaoox','.xooooaoox.','.xoooooox..','..xooooox..','...xooox...','....xxx....'],
 sanguinario=['x.........x','xx.......xx','xox.xxx.xox','xooxoooxoox','.xoooooooox','.xoaaoaaox.','..xoooooox.','..xxxxxxx..','..xwxwxwx..','...xoooox..','....xxxx...'],
 assassino=['....xxxx...','..xxooox...','.xoooxx....','.xoox......','xoox...x...','xoox..xax..','xoox...x...','.xoox......','.xoooxx..xx','..xxoooxxox','....xxxxxx.'],
 arcano=['.....x.....','....xox....','.xxxoooxxx.','.xooxxxoox.','..xxaaaxx..','.xoxawaxox.','..xxaaaxx..','.xooxxxoox.','.xxxoooxxx.','....xox....','.....x.....'],
 invocador=['.x...x...x.','xox.xox.xox','xox.xox.xox','xox.xox.xox','xox.xox.xox','xax.xax.xax','xxxxxxxxxxx','.xooawaoox.','..xoooooox.','...xoxox...','....xxx....'],
 arqueira=['.......xxxx','......xooox','.....xooaox','....xoawox.','.x.xooaox..','xoxxoooox..','xooooaox...','.xoooox....','.xxooxoox..','xoox.xoox..','xxx...xx...'])
def cores(x,o,a,w):return {k:hx(v) for k,v in zip('xoaw',(x,o,a,w))}
def E_(placa,seda,metal,pn,ch,mon,cr,masc,mot=None,fio=None,acende='aw',**k):return dict(placa=rampa(placa),seda=rampa(seda),metal=metal,pano=rampa(pn),chifre=ch,mon=MON[mon],cores=cores(*cr),mascara=rampa(masc),mot=mot,fio=None if fio is None else hx(fio),acende=acende,**k)
ESTILO=dict(
 fogo=E_('1c0606 3e0d0a 6e1810 a62c18 d9502a ffa060','6a1a04 c04808 f08a18 ffd868',DOU,'1a0c0c 34161a 4e2226 6e3034',('oni',rampa('160a0c 2e1618 50262a 7c4038 b07058'),rampa('c02c08 ff6a10 ffb830 fff4b0')),'fogo',('5a1004','f07018','ffc83c','fffbd8'),'200808 4a100c 86201a c04030 f08058','chama','d85a18',barba=MARF),
 gelo=E_('0e2236 1c4464 34749c 62a8cc a4dcf0 f0ffff','1e4c80 4c94cc 94d4f4 f0ffff',PRA,'16283c 28486a 44709a 6c9cc4',('gelo',rampa('2a6ea8 5cb0dc 98dcf4 d4f6ff ffffff'),None),'gelo',('2a6090','a4e0fa','e0faff','ffffff'),'4c7c9c 84b4cc bce0ee ecfaff ffffff','flor','a8d8f0',barba=rampa('8cb8d0 c4e4f0 ffffff')),
 raio=E_('0c0e24 191e44 2c3670 48589c 7c90cc c8d8ff','8a6800 dca800 ffe040 fffcc0',DOU,'10122a 1e2248 303668 4a5290',('raio',rampa('8a5c00 d49800 ffd020 fff27c ffffe8'),rampa('ffe040 fffbc0 ffffff')),'raio',('6a4a00','ffd428','fff39a','ffffff'),'161a38 2c3464 505ca0 8894d0 d0dcff','raio','ffd428',do='placa'),
 veneno=E_('0c1c0c 183a16 2a6022 48902e 7cc444 c8f884','3c1450 742c90 b058cc e8a8f8',BRO,'180c20 2e183c 462a58 62407a',('gazela',rampa('1c1024 38204a 5e3a78 8c60a4 c09cd0'),rampa('3a8a18 6cd428 b4ff5c f0ffc0')),'veneno',('1c4a10','6cc830','ccff70','f8ffd8'),'142810 2a5420 4c8c34 80c454 ccf494','folha','7ac43c'),
 vento=E_('1c3c3c 326462 549490 86c4bc bcece0 f8fffa','2a7c6c 58b8a0 a0ecd0 f4fff8',PRA,'24484a 3e7070 64a09a 94ccc2',('pena',rampa('4a8c84 8accbc c4f4e4 f0fff8 ffffff'),rampa('7cd8b8 b8fce0 ffffff')),'vento',('2c7468','b4f4e0','e4fff4','ffffff'),'5c8c88 90bcb4 c4e8de f0fffa ffffff','ondas','c8fff0',barba=rampa('a0c8c0 d8f4ec ffffff')),
 terra=E_('20140a 3e2814 624222 8c6438 b89058 e8cc98','2c4a18 507c28 84b044 c8e484',BRO,'241a10 40301e 5e4a30 806844',('touro',rampa('3a2614 684a2c 9c7a4e c8a878 f0dcb0'),rampa('4a3018 2c1c10 1a100a')),'terra',('3e2810','b88848','94c84c','f4ffc0'),'2c1c10 54381e 846034 b48c54 e4c890','xadrez','8c7040',barba=rampa('3c2414 6c4828 a87c4c'),do='placa'),
 agua=E_('061a3c 0e3264 1c5494 347cc0 64b0e4 b8ecff','0c5c78 1c98b0 54d4dc d0fffc',DOU,'0c2040 183a68 285890 4480b4',('onda',rampa('0c4c94 2080cc 50b4f0 a0e4ff f0ffff'),rampa('a0e8ff e0fcff ffffff')),'agua',('0c3c70','48b0f0','b4f0ff','ffffff'),'0a2850 184c84 3078b8 68b0e0 c0ecff','ondas','78ccf0'),
 sombra=E_('08060e 14101e 221c32 362e4e 54487a 8c7cc0','341060 6424a8 9c50e8 dcacff',rampa('140a24 2c1848 4c2c78 7848b0 a878e0 e0c8ff'),'0c0814 1a1226 2a1e3c 3e2e58',('lamina',rampa('120c1e 281c44 46327a 7050b8 b490f8'),rampa('6424a8 a458f0 e4bcff')),'sombra',('1e0c38','6a38b0','e060ff','ffe8ff'),'0e0a18 201830 382c54 584888 9480d0','estrela','8c50d8'),
 luz=E_('6c5430 a08454 d0b884 f0e0b4 fffae0 ffffff','9c2418 d8482c ff8458 ffd8b8',DOU,'9c8c68 c4b48c e4d8b4 faf4dc',('lua',rampa('7c5008 c48c18 f4c840 ffec90 fffff0'),rampa('fff0a0 fffbd8 ffffff')),'luz',('8a5a0c','ffd84c','fff6c0','ffffff'),'a88448 d4b474 f4e0a8 fff8dc ffffff','flor','f0c850',do='placa'),
 sangue=E_('180408 34080e 5a0e16 8c1820 c43034 ff7470','14060a 2c0c12 501820 8c343c',rampa('1a1418 342a30 5a4a52 8c7a84 c4b4bc fff4f8'),'14060a 280c12 40141c 5e222a',('oni',rampa('2a0a0c 54141a 88262a bc4440 ec8070'),rampa('1a0406 3a0a10 0a0204')),'sangue',('3c040a','c81c28','ff6c68','ffe8e4'),'2c0408 5e0a12 9c1820 dc3c3c ff9084','chama','a01c28',barba=rampa('1a0c10 3a2028 6a4450')),
 astral=E_('0e0e34 1c1e5c 323a8c 5864c0 94a4f0 e4ecff','483ca0 7c74e0 b8b8ff f4f0ff',PRA,'12123a 22245e 383c84 5860b0',('veado',rampa('6474b4 9cb0e4 ccdcff f0f6ff ffffff'),rampa('a8b8ff e0e8ff ffffff')),'astral',('38409c','b4c4ff','f0f4ff','ffffff'),'2c3478 5464b4 8c9ce8 c8d4ff ffffff','estrela','e0e8ff',barba=rampa('8c9cd0 c8d4f8 ffffff')),
 vazio=E_('04100f 0a2422 133f3c 1e6460 3a9c94 8cf0e4','2c0c48 58208c 9048d0 dca4ff',rampa('08201e 124440 1f726c 38a8a0 74e0d6 dcfffa'),'08161a 10282e 1c4048 2e5e66',('vazio',rampa('0a1416 162a2e 284a50 44767a 78b4b4'),rampa('1a8c84 40e0d0 c0fff8')),'vazio',('0a3a38','20a8a0','70fff0','f0ffff'),'0a1c1c 163838 286462 48a09a 90ece0','estrela','40d8cc',do='placa'),
 dragao=E_('140c20 281a3c 432e60 664a88 987cbc dcc8f4','6a0c20 b42034 f05458 ffc0a8',DOU,'180e24 2e1c42 463060 644a84',('dragao',rampa('2a1e34 4e3c5c 7c6888 b4a0b8 ecdcec'),rampa('8c1c34 e04850 ffb090')),'dragao',('3a1c50','9468c4','ff5058','ffe0b0'),'1e1230 3c2658 645090 9c84cc dcccff','folha','8c60b8',barba=rampa('5a4468 9c84ac e0d0ec'),do='placa'),
 caos=E_('1a0426 380c4c 641880 9c30b8 d864e8 ffc0ff','0a5c60 14a8a4 50f0dc d8fff4',DOU,'200830 3a1250 581e74 7c3498',('caos',rampa('2c0838 5c1870 9838a8 d070d8 ffc4fc'),rampa('ff50c0 ffb0e8 ffffff')),'caos',('500c68','e048e8','60fff0','ffffff'),'300840 641484 a030c0 e06cf0 ffc8ff','raio','40e0d0',seda2=rampa('063438 0c6468 18a09c 50dccc c0fff0')),
 wither=E_('0c0d10 1a1c20 2c3036 444a52 6a7480 a8b6c4','18242c 344c5c 607c90 a8c8dc',FER,'0e1014 1c2026 2e343c 464e58',('caveira',rampa('3c3a34 6c685c a09a88 d0cab4 f8f4e4'),rampa('2c2a28 1a1818 0c0c0e')),'wither',('1c1e22','c8c4b4','70d0ff','ffffff'),'5c5848 948e78 c8c2a8 f0ead4 fffef0','xadrez','505c68',acende='a',do='placa'),
 guerreiro=E_('280808 541010 8c1c18 c4342a ec6448 ffb890','101018 24242e 40404e 686878',DOU,'1c1014 34202a 503440 705060',('lua',DOU[1:],rampa('ffe48c fff8d0 ffffff')),'guerreiro',('6a3c08','f0c040','ff5c30','fff8e0'),'240a0a 541414 902420 c84838 f49070','chama','c8963c',barba=MARF,do='placa'),
 guardiao=E_('4c5c78 7c90ac acc0d4 d4e4f0 f4faff ffffff','143c88 2c68c4 60a0f0 c8e4ff',DOU,'1c2c50 304a7c 4a6ca4 6c90c8',('touro',rampa('7a5410 b88820 e8bc48 ffe08c fffbe0'),rampa('fff0b0 ffffff')),'guardiao',('8a5c10','4c88dc','ffe070','ffffff'),'6c5828 a88c48 dcc47c fff0b8 ffffff','flor','a8c8f0',do='placa'),
 sanguinario=E_('0c0608 1c0c10 32161c 50242a 7c3c40 b87070','5c0610 a01420 e03c40 ffa8a0',rampa('2a0a0e 54141a 8c2428 c44440 f08070 ffd8c8'),'100608 240c10 3a141a 541e26',('oni',rampa('16080a 32100f 5c1c1c 943432 d06058'),rampa('d02028 ff6058 ffd0c0')),'sanguinario',('2c040a','c02028','ffd040','fff4e0'),'500810 981824 dc3438 ff7868 ffc8b0','chama','8c141e',barba=rampa('0c0608 241418 483038')),
 assassino=E_('0c0a12 1a1624 2c263a 443c58 6a6084 a89cc8','280c44 542484 8c4cc8 d0a0ff',FER,'0c0a14 1a1628 2a243c 3e3654',('lamina',rampa('1c1c28 3a3c50 646880 98a0b8 dce4f4'),rampa('8c4cc8 d4a4ff ffffff')),'assassino',('2a1844','b080f0','f0d8ff','ffffff'),'100c18 221c30 3a3250 5c5278 9488b4','estrela','6c48a0'),
 arcano=E_('0c1440 182a70 2c4aa8 4c78dc 84b0ff d8ecff','6c4c08 b88c1c f0cc50 fff4b8',DOU,'101848 1e2c74 3048a0 4c6cc8',('lua',rampa('2c50a8 5c8ce4 98c4ff d8f0ff ffffff'),rampa('fff0a0 ffffff')),'arcano',('84580c','ffd860','8ce0ff','ffffff'),'8494bc b0c0dc d8e4f4 f8fcff ffffff','estrela','ffd860',barba=rampa('a8b4cc dce4f0 ffffff'),do='placa'),
 invocador=E_('06282c 0e484c 1c7470 30a49a 60d8c8 c4fff4','2c3440 566474 8c9cac d0dce8',PRA,'0c2428 18403f 285f5c 3c847e',('gazela',rampa('2c5c60 5c9894 98d0c8 d0f8f0 ffffff'),rampa('40f0dc b0fff4 ffffff')),'invocador',('145854','9cecdc','40fff0','ffffff'),'1c4c4c 34807c 5cb8b0 98e8dc e0fffa','ondas','48c8b8'),
 arqueira=E_('16280e 284818 407024 60983a 94c860 dcf8a8','3a200e 6a4020 a47040 dcb07c',BRO,'1e2c14 324a22 4a6a34 688c4c',('veado',rampa('4a321c 7c5830 b08a50 dcbc84 fff0c8'),rampa('8cc850 d0f490 ffffe0')),'arqueira',('2c4c14','8ccc48','f4e8c0','ffffff'),'3a2814 6c4c28 a07c48 d0b07c f8e4b8','folha','8cb850'))
# ---------- o traje do Lutador: pano, ataduras, corda e contas, com meia-máscara e chifres ----------
ESTILO['lutador']=E_('1c0c06 40200c 7a4012 b8681c e89838 ffd488','2a0e08 6c1c10 b83420 f08058',DOU,'2a1008 5c2410 98401a c86428',('oni',rampa('1a1010 362020 603434 946050 d0a084'),rampa('d86a10 ffb030 fff0b0')),'lutador',('3a1c08','f0a030','fff0d0','ffffff'),'2a1008 6a2c10 b05018 e8903c ffd898','chama','f0a848',barba=None)
ALVO=rampa('7a6a54 a89880 d0c4ac ece4d0 fffaf0')
def bolas(p,L,r,mat,luz=False):
    for c in L:
        c=V(*c);p.folha([[c+V(sin(t)*cos(a),cos(t),sin(t)*sin(a))*r for a in np.linspace(0,2*pi,7)] for t in np.linspace(.05,pi-.05,4)],mat,c,luz)
def elmo_lut(E,n,nome):
    p=Peca(nome).em('head');B,C,L=E['metal'],E['pano'],E['seda'];p.folha([anel(30.7,4.95,4.95,5.5),anel(29.9,5.1,5.1,5.5),anel(29.0,4.95,4.95,5.5)],pano(L,None,None,B),(0,30,0))
    p.placa([[se(a,5.2,5.2,5,y=y) for a in(-34,-17,0,17,34)] for y in(31.4,30.2,28.9)],laca(NEG,B),.35,beira=ouro(B,1),fora=(0,30,0));p.sprite(E['mon'],E['cores'],(0,30.3,-5.6),2.9,.45,luz='aw')
    p.caixa((0,29.9,5.4),(1.8,1.6,1),pano(L)) # o nó atrás e as pontas ao vento
    for x,a in((-1,-10),(1,14)):p.placa([[V(x*.3,30.2,5.6),V(x*1.5,30.1,5.6)],[V(x*1.1,27.4,6.8),V(x*2.5,27.6,6.6)],[V(x*1.2,24.6,7.4),V(x*3.0,24.4,7.2)],[V(x*2.0,21.6,7.2),V(x*3.6,21.9,7.0)]],pano(L,None,None,B),.22,fora=(0,26,0))
    chifres(p,E,3);mascara(p,{**E,'placa':NEG},3);return p
def peitoral_lut(E,n,nome):
    p=Peca(nome).em('body');R,L,B,C=E['placa'],E['seda'],E['metal'],E['pano']
    p.folha([anel(23.9,4.5,2.6,4.6),anel(22,4.85,3.0,4.6),anel(17,4.8,2.95,4.6),anel(12.4,4.7,2.8,4.6)],pano(C,'chama',E['fio']),(0,18,0));p.folha([anel(23.9,4.5,2.6,4.6),anel(24.35,3.6,2.2,4)],pano(C),(0,20,0))
    for s_ in(1,-1):p.placa([[V(s_*x,y,z) for x in(a,b)] for y,a,b,z in((24.6,2.2,3.7,-.6),(24.1,1.9,3.5,-2.7),(21.5,.9,2.5,-3.35-.15*(s_>0)),(18.6,-.4,1.3,-3.35-.15*(s_>0)),(15.4,-1.6,.2,-3.3-.15*(s_>0)))],pano(ALVO,None,None,B),.34,fora=(0,20,2)) # lapelas cruzadas
    # colar de contas grandes
    A=[se(a,4.6,3.6,3,y=22.9-1.9*cos(radians(a)*.5)**2) for a in np.linspace(-165,165,17)];bolas(p,A,.72,gema(rampa('3a1408 7a2c10 c05820 f0a050 fff0d0')));p.tubo([(0,20.2,-4.0),(0,18.9,-4.1)],[.3,.62],pelo(L),6)
    # corda grossa na cintura, com nó e papéis dobrados
    for y,r in((12.9,.78),(11.6,.78)):p.tubo([se(a,5.2,3.4,3.6,y=y) for a in np.linspace(-180,180,19)],[r]*19,corda(PALHA),6,ponta=False)
    p.caixa((0,12.3,-4.2),(2.3,2.6,1.3),corda(PALHA),giroZ(12))
    for x,g in((-1.5,-10),(1.4,8)):p.tubo([(x*.4,11.6,-4.3),(x*.9,9.6,-4.7),(x*1.3,7.9,-4.5)],[.62,.6,.75],corda(PALHA),6)
    for x in(-3.6,3.6):p.sprite(['xx...','xox..','.xox.','..xx.','.xox.','xox..','.xox.','..xxx'],dict(x=ALVO[2],o=ALVO[4]),(x,9.4,-4.0),1.7,.15)
    # um ombro só, com pele e placas
    p.em('leftArm');cx=6.05
    for i in range(3):y=25.2-i*1.75;x=7.95+.3*i;l=3.2+.06*i;p.placa([[V(xx+x-.42*(abs(t)**2.2),yy,t*l) for t in np.linspace(-1,1,7)] for yy,xx in((y,0),(y-1,.24),(y-1.95,.42))],laca(R,B),.3,avesso=lisa(L,.2),beira=ouro(B,1),fora=(4,y,0))
    p.placa([[V(xx-.3*abs(t)**2,yy,t*3.3) for t in np.linspace(-1,1,7)] for xx,yy in((6.2,26.3),(7.7,26.2),(8.5,24.9))],laca(R,B),.36,beira=ouro(B,1),fora=(6.5,22,0));t,RR,PP=E['chifre']
    for z in(-1.8,0,1.8):o=V(7.5,26.3,z);chifre(p,[o,o+V(1.3,1.7,z*.15),o+V(1.4,4.0-abs(z)*.5,z*.3)],.66,corno(RR,4,PP),6,4)
    p.em('body');fur=pelo(rampa('3a2010 6c4020 a87038 d8a868 fbe4b0'))
    for x,z in((2.2,-2.6),(3.6,-1.6),(4.2,0),(3.6,1.6),(2.2,2.6)):p.tubo([(x,24.0,z),(x+.7,25.4,z*1.1),(x+1.2,26.2,z*1.15)],[1.25,1.0,.1],fur,6)
    p.em('leftArm');de=len(p.Q)
    p.folha([anel(24.1,2.2,2.2,3.4,cx=cx,k=14),anel(22.6,2.55,2.55,3.4,cx=cx,k=14),anel(20.4,2.75,2.75,3.4,cx=cx,k=14)],pano(C,'chama',E['fio'],B),(cx,22,0));p.folha([anel(24.1,2.2,2.2,3.4,cx=cx,k=14),[V(cx,24.25,0)]*15],lisa(C,.5),(cx,20,0))
    p.folha([anel(18.2,2.38,2.38,3.6,cx=cx,k=14),anel(13.2,2.36,2.36,3.6,cx=cx,k=14)],faixa(ALVO),(cx,15,0));p.folha([anel(13.2,2.36,2.36,3.6,cx=cx,k=14),anel(11.75,2.34,2.34,3.6,cx=cx,k=14)],faixa(ALVO*.92),(cx,13,0));p.folha([anel(11.75,2.34,2.34,3.6,cx=cx,k=14),[V(cx,11.75,0)]*15],faixa(ALVO*.8),(cx,15,0))
    for y in(18.4,13.6):p.folha([anel(y,2.52,2.52,3.6,cx=cx,k=14),anel(y-.6,2.52,2.52,3.6,cx=cx,k=14)],pano(L),(cx,y,0))
    p.espelha(de);return p
def calcas_lut(E,n,nome):
    p=Peca(nome).em('body');R,L,B,C=E['placa'],E['seda'],E['metal'],E['pano'];p.folha([anel(12.9,4.7,2.8,4.6),anel(10.6,4.8,2.9,4.6)],pano(C),(0,12,0));p.em('leftLeg');de=len(p.Q);cx=2.1
    p.folha([anel(11.9,2.15,2.5,3.8,cx=cx,k=14),anel(8.6,2.6,3.0,3.4,cx=cx,k=14),anel(5.2,2.95,3.35,3.0,cx=cx,k=14),anel(4.1,2.5,2.8,3.0,cx=cx,k=14)],pano(NEG,'chama',E['fio'],B,1.5),(cx,8,0))
    for i in range(3):
        y=11.9-i*1.6;ab=.25+.34*i;p.placa([[V(4.6+ab+e,yy,z) for z in(-2.3-.06*i,-.8,.8,2.3+.06*i)] for yy,e in((y,0),(y-1.85,.36))],laca(R,B),.28,avesso=lisa(L,.2),beira=ouro(B,1),fora=(1,y,0))
    p.placa([[V(x,yy,-z) for x in(.1,1.6,3.0)] for yy,z in((11.6,3.1),(8.4,3.7),(5.0,4.1))],pano(L,None,None,B),.22,fora=(1,9,2));p.placa([[V(x,yy,z) for x in(.1,1.6,3.0)] for yy,z in((11.6,3.0),(8.4,3.6),(5.4,3.9))],pano(L,None,None,B),.22,fora=(1,9,-2));p.espelha(de);p.em('leftLeg').sprite(E['mon'],E['cores'],(1.55,7.6,-4.2),2.6,.4);p.em('rightLeg').sprite(E['mon'],E['cores'],(-1.55,7.6,-4.2),2.6,.4);return p
def botas_lut(E,n,nome):
    p=botas(E,3,nome);p.Q=[q for q in p.Q];de=len(p.Q);p.em('leftLeg');cx=2.05;p.folha([anel(6.9,2.72,2.78,3.6,cx=cx,k=14),anel(1.6,2.66,2.7,3.6,cx=cx,k=14)],faixa(ALVO),(cx,4,0));p.espelha(de);return p
# ---------- luvas: vestem o punho; os nós dos dedos ficam na ponta do braço ----------
def luva(E,n,nome,garras=None):
    """n de 1 a 4: cresce a manopla, as garras e o brilho"""
    p=Peca('luva_'+nome+str(n)).em('leftArm');R,L,B,C=E['placa'],E['seda'],E['metal'],E['pano'];cx=6.0;t,RR,PP=E['chifre'];mt=cristal(RR) if t=='gelo' else corno(RR,4,PP if n>1 else None);rk=dict(cx=cx,k=16)
    # punho de couro e o cano que abre
    p.folha([anel(16.4,2.72,2.72,3.8,**rk),anel(13.4,2.92,2.92,4.4,**rk),anel(11.7,2.8,2.8,4.4,**rk)],pano(COURO if n<2 else NEG),(cx,14,0));p.folha([anel(11.7,2.8,2.8,4.4,**rk),[V(cx,11.5,0)]*17],pano(COURO if n<2 else NEG),(cx,15,0))
    p.placa([anel(19.4+.25*n,3.35+.1*n,3.35+.1*n,3.6,**rk),anel(17.6,2.98,2.98,3.6,**rk),anel(15.9,2.9,2.9,3.8,**rk)],lamelar(R,L) if n==1 else laca(R,B),.32,avesso=lisa(L,.3),beira=ouro(B,1),fora=(cx,17,0))
    for y in(16.5,) if n<3 else(16.5,18.4):p.folha([anel(y,3.12,3.12,3.7,**rk),anel(y-.7,3.12,3.12,3.7,**rk)],corda(L),(cx,y,0))
    # dorso: três placas que se cobrem, e o emblema
    for i in range(3):y=16.0-i*1.45;x=9.0+.12*i;p.placa([[V(x+e-.10*z*z,yy,z) for z in(-2.5,-1.25,0,1.25,2.5)] for yy,e in((y,0),(y-.9,.24),(y-1.75,.2))],laca(R,B if n>1 else None),.34,avesso=lisa(L,.2),beira=ouro(B,1),fora=(4,y,0))
    p.sprite(E['mon'],E['cores'],(9.72,14.6,0),2.7+.15*n,.5,giroY(90),luz=E['acende'] if n>=2 else '')
    # quatro dedos fechados, cada um com a sua placa, na frente e na ponta
    for i,z in enumerate((-2.1,-.7,.7,2.1)):
        p.placa([[V(x,y,z+d) for d in(-.62,0,.62)] for x,y in((8.9,12.5),(8.75,11.35),(7.4,10.95),(5.4,11.05))],laca(R,None,1.),.36,avesso=lisa(NEG,.2),beira=ouro(B,1),fora=(6,14,z))
        p.caixa((7.9,10.85,z),(1.0,.7,.9),ouro(B,1)) # o nó
        if garras or n>=2:h=(1.5,2.4,3.4,4.4)[n-1] if garras else 2.2;o=V(7.9,10.8,z);chifre(p,[o,o+V(.35 if garras else .1,-h*.55,z*.05),o+V(-.1 if garras else .05,-h,z*.10)],.42 if garras else .46,mt,5,3,luz=n>=3 or t=='gelo' and n>=2)
    p.placa([[V(x,y,-3.05-e) for x in(4.2,5.6,7.0)] for y,e in((14.4,0),(13.2,.25),(12.0,.1))],laca(R,None),.4,beira=ouro(B,1),fora=(5.6,13,0)) # polegar
    if n>=3:
        for i in range(n-1):o=V(9.3,18.9-i*1.2,0);chifre(p,[o,o+V(1.3,.7,0),o+V(1.9,2.4-.4*i,.5)],.55,mt,6,4)
    if n>=2:p.caixa((9.35,17.55,0),(.7,1.3,1.3),gema(rampa(*['%02x%02x%02x'%tuple(int(v) for v in E['cores'][k]) for k in 'xoaw'])),giroX(45),luz=True)
    p.espelha(0);return p
def boneco():
    p=Peca('b');P=lisa(rampa('8c5c3c b07c54 cc9870'));K=lisa(rampa('2c6470 3c8490 50a0ac'));J=lisa(rampa('2a2f64 3a4084 4c54a0'))
    def rosto(r,h,w):
        g=P(r,h,w);u=w//8;g[:2*u+1]=hx('3c2414');g[4*u:5*u,u:2*u]=hx('ffffff');g[4*u:5*u,2*u:3*u]=hx('3c50b0');g[4*u:5*u,5*u:6*u]=hx('3c50b0');g[4*u:5*u,6*u:7*u]=hx('ffffff');return g
    p.em('head').caixa((0,28,0),(8,8,8),dict(frente=rosto,**{'*':lisa(rampa('2c180c 3c2414 4c3020'))}));p.em('body').caixa((0,18,0),(8,12,4),K)
    for o,x,y,m in(('leftArm',6,18,P),('rightArm',-6,18,P),('leftLeg',2,6,J),('rightLeg',-2,6,J)):p.em(o).caixa((x,y,0),(4,12,4),m)
    return p.fecha()
# ---------- tudo para o jogo ----------
PEC=dict(elmo=elmo,peitoral=peitoral,calcas=calcas,botas=botas);PEC_L=dict(elmo=elmo_lut,peitoral=peitoral_lut,calcas=calcas_lut,botas=botas_lut)
# 9.2: só Fogo e Sangue (e as luvas) seguem samurai; os outros estilos moram em trajes.py, que usa as ferramentas daqui
exec(compile(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'trajes.py')).read(),'trajes.py','exec'));FAMILIA['lutador']=PEC_L
ELEM='fogo gelo raio veneno vento terra agua sombra luz sangue astral vazio dragao caos wither'.split();CLAS='guerreiro assassino arcano guardiao sanguinario invocador arqueira lutador'.split()
ICONE=dict(elmo=(-30,14,None),peitoral=(-26,14,None),calcas=(-28,12,None),botas=(-34,18,None),luva=(58,14,160))
def icone(Q,im,tipo):
    g,i,z=ICONE[tipo]
    if tipo=='luva':Q=[q for q in Q if q[0]=='leftArm']
    if z:R=giroX(z);c=V(6,14.5,0);Q=[(o,(P-c)@R.T+c,U,n@R.T,l) for o,P,U,n,l in Q]
    a=np.asarray(foto([(Q,im)],60,g,i)).copy();o=np.zeros((64,64,4),np.uint8);o[2:62,2:62]=a;m=o[...,3]>0;P=np.pad(m,1);b=(P[2:,1:-1]|P[:-2,1:-1]|P[1:-1,2:]|P[1:-1,:-2])&~m;o[b]=(16,12,18,255);o[m,3]=255;return Image.fromarray(o)
def png(im,p):p=AS+'textures/'+p;os.makedirs(os.path.dirname(p),exist_ok=True);(im if isinstance(im,Image.Image) else Image.fromarray(im)).save(p,optimize=True)
def faz(t):
    tipo,nome,arq,est,n,extra=t
    if tipo=='luva':Q,im=luva(ESTILO[est],n,est,extra).fecha()
    else:Q,im=FAMILIA.get(est,PEC)[tipo](ESTILO[est],n,est).fecha()
    pasta='luva' if tipo=='luva' else 'armadura';grava(f'{pasta}/{arq}',Q);png(im,f'{pasta}/{arq}.png');png(icone(Q,im,tipo),f'item/{nome}.png');return len(Q)
ESTILO['mestre']=E_('3c1008 6c2010 a83c18 dc6c28 f8a850 ffe0a8','38080c 741018 b8282c f07868',DOU,'2a0c08 501810 842c18 b85030',('lua',DOU[1:],rampa('fff0b0 ffffff')),'lutador',('5a2408','ffc838','fff6d8','ffffff'),'3a1408 7a2c10 c05820 f0a050 fff0d0','flor','ffd070')
ESTILO['supremo']=E_('08040c 180a24 2e1244 4e1e70 8038b0 d08cf8','5c3c08 b07c18 f0c040 fff4b0',DOU,'10081a 201030 341a4c 502c74',('dragao',rampa('1a0c28 3c1c5c 6c3498 a860d8 e8b8ff'),rampa('d02890 ff78c8 ffffff')),'vazio',('3c0c60','c04dff','ffd850','ffffff'),'1a0c28 3c1c5c 6c3498 a860d8 e8b8ff')
def tudo():
    from multiprocessing import Pool
    T=[];p=RAIZ+'armaduras.txt';L=open(p).read().split('\n');fora=[]
    for i,l in enumerate(L):
        c=l.split()
        if len(c)<11:continue
        nome,tipo,est,n=c[0],c[1],c[2],int(c[3]);arq=f'sm_{nome}' if c[4]=='1' else f'sm_{tipo}_{est}_{n}';T.append((tipo,nome,arq,est,4 if c[4]=='1' else n,None));c[9]=c[10]=arq;L[i]=' '.join(c)
    open(p,'w').write('\n'.join(L))
    for l in open(RAIZ+'armas.txt').read().split('\n'):
        if l.startswith('luva_'):n=l.split()[0];q=n.split('_');T.append(('luva',n,n,q[1],2 if len(q)>2 else 1,None))
    for k in range(1,5):n='punhos_tigre'+('' if k<2 else f'_{k}');T.append(('luva',n,n,'lutador',k,1))
    T+=[('luva','punhos_mestre','punhos_mestre','mestre',3,None),('luva','manoplas_primordiais','manoplas_primordiais','supremo',4,1)]
    for d in('malhas/armadura','textures/armadura'):
        for a in os.listdir(AS+d):os.remove(AS+d+'/'+a)
    with Pool() as q:N=q.map(faz,T,4)
    print('samurai:',len(T),'peças',sum(N),'faces')
if __name__=="__main__" and len(sys.argv)<2:tudo()
if __name__=='__main__' and len(sys.argv)>1 and sys.argv[1]=='ver':
    import time
    T=[]
    for e,n in(x.split(':') for x in sys.argv[3:]):
        n=int(n);P=FAMILIA.get(e,PEC);L=[boneco()];t=time.time();q=0
        for k,f in P.items():Q,im=f(ESTILO[e],n,e).fecha();L.append((Q,im));q+=len(Q);print(e,n,k,len(Q),im.shape)
        g=[foto(L,460,a,10,esc=10,fundo=(104,110,122),centro=(0,22,0),larg=330) for a in(-32,150)];o=Image.new('RGB',(660,460));[o.paste(i.convert('RGB'),(330*j,0)) for j,i in enumerate(g)];T.append(o);print(time.time()-t)
    c=min(3,len(T));r=-(-len(T)//c);o=Image.new('RGB',(660*c,460*r));[o.paste(t,(660*(i%c),460*(i//c))) for i,t in enumerate(T)];o.save(sys.argv[2])
