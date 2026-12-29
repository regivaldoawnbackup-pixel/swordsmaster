# 6.8: a espada na mão. Modelo facetado e liso (lâmina com chanfro, cabo, guarda e joia com volume) e textura de pixel pintada peça a peça.
# Mesmas medidas dos desenhos de armas.py: S do cabo à ponta, U atravessado (U>0 é o fio), Z a espessura.
from armas import *
from armas import _acos,_F
TX=.36 # tamanho de um pixel da textura
def ruido(h,w,sem,comp=5):
    """riscos de polimento: compridos ao longo da peça, um pixel de largura"""
    r=np.random.RandomState(sem);a=r.rand(h//comp+2,w);b=r.rand(h,w);k=np.arange(h)/comp;i=k.astype(int);f=(k-i)[:,None];return (a[i]*(1-f)+a[i+1]*f)*.7+b*.3-.5
def bez(*P,n=12):
    P=np.array(P,float);o=[]
    for t in np.linspace(0,1,n):
        q=P
        while len(q)>1:q=q[:-1]*(1-t)+q[1:]*t
        o.append(q[0])
    return np.array(o)
class Solido:
    def __init__(s):s.pan=[];s.Q=[];s.sem=1
    def pano(s,im):s.pan.append(np.clip(im,8,255));return len(s.pan)-1
    def liso(s,cor):return s.pano(np.broadcast_to(np.array(cor,float),(2,2,3)).copy())
    def q(s,P,k,uv,luz=False,vira=False):s.Q.append((np.array(P[::-1] if vira else P,float),k,uv[::-1] if vira else uv,luz))
    # ---------- lâmina ----------
    def lamina(s,cam,larg,esp,aco,um=True,hamon=None,sulco=False,claro=0,M=30,base=0.):
        """cam(t)->(S,U); larg(t)->(costas,fio); esp: meia espessura. Devolve onde(t,c)->ponto e altura da face"""
        T=np.unique(np.concatenate([np.linspace(0,.82,int(M*.66)),np.linspace(.82,1,M-int(M*.66)+1)]));C=lambda t:np.array(cam(min(1,max(0,t))),float)
        def n_(t):d=C(min(1,t+.004))-C(max(0,t-.004));d/=np.linalg.norm(d)+1e-9;return np.array([-d[1],d[0]])
        L=sum(np.linalg.norm(C(a)-C(b)) for a,b in zip(T,T[1:]));A=max(max(larg(t)[0] for t in T),.4);B=max(max(larg(t)[1] for t in T),.4);h=max(8,round(L/TX));w=max(4,ceil((A+B)/TX));s.sem+=1
        # textura: uma linha por passo no comprimento, uma coluna por passo na largura
        tt=((np.arange(h)+.5)/h)[:,None]*np.ones((1,w));dd=(-A+(np.arange(w)+.5)*(A+B)/w)[None,:]*np.ones((h,1));la=np.array([larg(t) for t in tt[:,0]]);a,b=np.maximum(la[:,:1],.3),np.maximum(la[:,1:],.3);c=np.where(dd<0,dd/a,dd/b)
        if um:
            on=np.zeros_like(tt) if hamon is None else np.array([hamon(t) for t in tt[:,0]])[:,None];v=np.where(c<-.45,1.5,np.where(c<.18+on,2.5,4.2));v=np.where(c>1-TX/b,5.7,v);v=np.where(c<-1+TX/a,1.0,v)
        else:v=np.where(c<0,3.5,2.3);v=np.where(abs(c)>.58,np.where(c<0,4.8,3.9),v);v=np.where(abs(c)>1-TX/np.maximum(a,.5),5.7,v)
        if sulco:v=np.where((abs(dd)<.5)&(tt<.62),np.where(dd<0,.6,1.3),v)
        v=v+ruido(h,w,s.sem,9)*1.25+.9*tt-.75+claro+np.where(((tt*L*.8+dd*1.2)%17<2.2),.7,0);k=s.pano(aco.cor(v,tt,dd));esc=s.pano(aco.cor(np.clip(ruido(h,2,s.sem+50,7)*1.6+1.0,0,3),tt[:,:2],dd[:,:2]))
        def sec(t):
            a,b=larg(t);a,b=max(a,.02),max(b,.02);z=(esp(t) if callable(esp) else esp)*min(1,(a+b)/1.0)
            return [(-a,z*.62),(-.30*a,z),(.30*b,z*.86),(b,0.)] if um else [(-a,0.),(-.58*a,z*.72),(0.,z),(.58*b,z*.72),(b,0.)]
        G=[]
        for t in T:p,n=C(t),n_(t);G.append([(np.array([*(p+n*u),z]),((u+A)/(A+B)*w,t*h)) for u,z in sec(t)])
        for g0,g1 in zip(G,G[1:]):
            for i in range(len(g0)-1):
                P=[g1[i],g0[i],g0[i+1],g1[i+1]];uv=[x[1] for x in P];s.q([x[0] for x in P],k,uv);m=np.array([1,1,-1]);s.q([P[j][0]*m for j in(3,2,1,0)],k,[uv[j] for j in(3,2,1,0)])
            if um:
                x,y=g0[0],g1[0];m=np.array([1,1,-1]);s.q([y[0]*m,x[0]*m,x[0],y[0]],esc,[(0,y[1][1]),(0,x[1][1]),(2,x[1][1]),(2,y[1][1])])
        for g,r in((G[0],1),(G[-1],-1)): # tampas
            m=np.array([1,1,-1])
            for i in range(len(g)-1):P=[g[i][0]*m,g[i][0],g[i+1][0],g[i+1][0]*m][::r];s.q(P,esc,[(0,0),(2,0),(2,2),(0,2)],vira=True)
        def onde(t,c):
            a,b=larg(t);u=c*(a if c<0 else b);S_=sec(t);z=float(np.interp(u,[x[0] for x in S_],[x[1] for x in S_]));return np.array([*(C(t)+n_(t)*u),z])
        onde.L=L;return onde
    def filete(s,P,w,cores,sobe=.05):
        """linha acesa por cima da lâmina, dos dois lados. P: pontos com altura"""
        P=np.array(P,float)
        if len(P)<2:return
        n=len(P);k=s.pano(np.array([[np.array(cores(i/(max(1,n-2))),float)]*2 for i in range(n)]));N=[]
        for i in range(n):d=(P[min(n-1,i+1)]-P[max(0,i-1)])[:2];d/=np.linalg.norm(d)+1e-9;N.append(np.array([-d[1],d[0],0])*w)
        for i in range(n-1):
            for z in(1,-1):
                f=lambda j,l:np.array([*(P[j]+N[j]*l)[:2],(P[j][2]+sobe)*z]);A=[f(i+1,-1),f(i,-1),f(i,1),f(i+1,1)];uv=[(0,i+1),(0,i),(2,i),(2,i+1)];s.q(A[::z],k,uv[::z],True)
    # ---------- peças ----------
    def tubo(s,cam,r,rampa,lados=6,chato=1.,estilo='metal',gira=None,luz=False,pont=True):
        """corpo que segue um caminho [(S,U[,Z])], com raio r(t) e achatamento em Z"""
        cam=np.array([(*p,0.)[:3] for p in cam],float);n=len(cam);R=[r(i/(n-1)) if callable(r) else r for i in range(n)];c=np.concatenate([[0],np.cumsum(np.linalg.norm(np.diff(cam,axis=0),axis=1))]);L=c[-1];w=max(lados,round(2*pi*max(R)*(1+chato)/2/TX));w=lados*max(1,round(w/lados));h=max(2,round(L/TX));s.sem+=1
        gira=pi/lados if gira is None else gira;N=[]
        for i in range(n):d=cam[min(n-1,i+1)]-cam[max(0,i-1)];d=d/(np.linalg.norm(d)+1e-9);u=np.array([-d[1],d[0],0]);u/=np.linalg.norm(u)+1e-9;N.append((u,np.cross(d,u)))
        x=(np.arange(w)+.5)/w;an=2*pi*np.floor(x*lados)/lados+pi/lados+gira;y=(np.arange(h)+.5)/h;K=len(rampa)-1
        base=(-.55*np.cos(an)+.55*np.abs(np.sin(an)))[None,:]*np.ones((h,1));bor=(np.abs((x*lados)%1-.5)>.5-lados/w*.55)[None,:]
        if estilo=='metal':v=K*.52+base*1.15+ruido(h,w,s.sem,3)*1.0+np.where(bor,.55,0);v[-1:]+=.7;v[:1]-=.9
        elif estilo=='couro':
            j=np.arange(h)[:,None];i=np.arange(w)[None,:];o=(j+i*(h and 1))%4;o2=(j-i)%4;v=np.where(np.minimum(o,o2)==0,K*.95,K*.30)+base*.5+ruido(h,w,s.sem,2)*.7
        elif estilo=='faixa':j=np.arange(h)[:,None]+np.arange(w)[None,:]//max(1,w//2);v=np.where(j%4==0,K*.02,np.where(j%4==1,K*.9,K*.55))+base*.4+ruido(h,w,s.sem,2)*.6
        else:v=K*.5+base*.9+ruido(h,w,s.sem,4)*.8
        k=s.pano(rampa[np.clip(np.rint(v),0,K).astype(int)]);G=[[cam[i]+(N[i][0]*cos(a)+N[i][1]*sin(a)*chato)*R[i] for a in(2*pi*np.arange(lados+1)/lados+gira)] for i in range(n)]
        for i in range(n-1):
            y0,y1=c[i]/L*h,c[i+1]/L*h
            for j in range(lados):s.q([G[i+1][j],G[i][j],G[i][j+1],G[i+1][j+1]],k,[(j*w/lados,y1),(j*w/lados,y0),((j+1)*w/lados,y0),((j+1)*w/lados,y1)],luz,vira=True)
        for i,d in((0,1),(n-1,-1)):
            if R[i]>.06:
                kk=s.pano(rampa[[int(K*.45),int(K*.7)]][:,None,:]*np.ones((1,2,1)))
                for j in range(lados):s.q([cam[i],G[i][j],G[i][j+1],cam[i]][::-d] if 0 else ([cam[i],G[i][j+1],G[i][j],cam[i]] if d>0 else [cam[i],G[i][j],G[i][j+1],cam[i]]),kk,[(0,0),(2,0),(2,2),(0,2)],luz,vira=True)
    def torno(s,perfil,rampa,lados=8,chato=1.,estilo='metal',u=0.,luz=False):
        """peça torneada em volta do cabo: [(S,raio)]"""
        S=[p[0] for p in perfil];R=[p[1] for p in perfil];L=[(a,u) for a in S];n=len(S)-1;s.tubo(L,lambda t:R[int(round(t*n))],rampa,lados,chato,estilo,luz=luz)
    def disco(s,S0,esp,raio,rampa,chato=1.,N=20):
        """guarda de katana: chapa de pé, raio(ângulo)"""
        A=2*pi*np.arange(N+1)/N;P=lambda a,f,x:np.array([x,cos(a)*raio(a)*f,sin(a)*raio(a)*f*chato]);R=max(raio(a) for a in A);w=max(8,2*round(R/TX));s.sem+=1;K=len(rampa)-1
        y,x=np.mgrid[0:w,0:w];d=np.hypot(x-w/2+.5,y-w/2+.5)/(w/2);v=np.where(d>.80,K*.95,np.where(d>.62,K*.15,K*.52))+ruido(w,w,s.sem,2)*1.1;k=s.pano(rampa[np.clip(np.rint(v),0,K).astype(int)]);b=s.pano(rampa[[int(K*.55),int(K*.85)]][:,None,:]*np.ones((1,2,1)));uv=lambda p:((p[1]/R+1)*w/2,(p[2]/R/chato+1)*w/2)
        for i in range(N):
            a,c=A[i],A[i+1]
            for z,g in((-1,1),(1,-1)):o=np.array([S0+z*esp,0,0]);q=[o,P(a,.92,S0+z*esp),P(c,.92,S0+z*esp),o][::-g];s.q(q,k,[uv(e) for e in q],vira=True);q=[P(a,.92,S0+z*esp),P(a,1,S0+z*esp*.45),P(c,1,S0+z*esp*.45),P(c,.92,S0+z*esp)][::-g];s.q(q,b,[(0,0),(0,2),(2,2),(2,0)],vira=True)
            s.q([P(a,1,S0+esp*.45),P(a,1,S0-esp*.45),P(c,1,S0-esp*.45),P(c,1,S0+esp*.45)][::-1],b,[(0,0),(0,2),(2,2),(2,0)])
    def gema(s,S0,U0,k,z0,lz,z1=None,al=1.35,lados=6):
        """pedra lapidada, acesa, dos dois lados"""
        z1=z0+k*.55 if z1 is None else z1;A=2*pi*np.arange(lados+1)/lados;P=lambda a,f,z:np.array([S0+cos(a)*k*f*al,U0+sin(a)*k*f,z]);c=[s.liso(lz[i]) for i in(0,1,2,2,1,0)]
        for z in(1,-1):
            for i in range(lados):
                a,b=A[i],A[i+1];f=c[(i+(z<0))%len(c)];q=[P(a,1,z0*z),P(a,.55,z1*z),P(b,.55,z1*z),P(b,1,z0*z)][::-z];s.q(q,f,[(0,0),(0,2),(2,2),(2,0)],True,vira=True);q=[np.array([S0,U0,z1*z]),P(b,.55,z1*z),P(a,.55,z1*z),np.array([S0,U0,z1*z])][::-z];s.q(q,c[2],[(0,0),(0,2),(2,2),(2,0)],True,vira=True)
    def bloco(s,cen,dim,rampa,ang=0.,estilo='metal'):
        """caixa com as quinas da frente chanfradas; dim: metades em S, U e Z"""
        c_,q_=cos(ang),sin(ang);S,U,Z=dim;s.sem+=1;K=len(rampa)-1;f=.78;G=lambda a,b,z:np.array([cen[0]+a*c_-b*q_,cen[1]+a*q_+b*c_,z]);h,w=max(3,round(2*S/TX)),max(3,round(2*U/TX));y,x=np.mgrid[0:h,0:w];v=K*.55+ruido(h,w,s.sem,3)*1.2;v=np.where((x==0)|(y==h-1),K*.95,v);v=np.where((x==w-1)|(y==0),K*.2,v);k=s.pano(rampa[np.clip(np.rint(v),0,K).astype(int)]);l=[s.liso(rampa[i]) for i in(int(K*.8),int(K*.3),int(K*.9),int(K*.45))]
        cs=[(-1,-1),(-1,1),(1,1),(1,-1)]
        for z in(1,-1):
            q=[G(a*S*(1-(1-f)*min(1,U/S)),b*U*f,Z*z) for a,b in cs];uv=[((b+1)*w/2,(a+1)*h/2) for a,b in cs];s.q(q[::-z],k,uv[::-z],vira=True)
            for i in range(4):(a,b),(c,d)=cs[i],cs[(i+1)%4];g=S*(1-(1-f)*min(1,U/S));q=[G(a*S,b*U,Z*.6*z),G(c*S,d*U,Z*.6*z),G(c*g,d*U*f,Z*z),G(a*g,b*U*f,Z*z)][::-z];s.q(q,l[(1,3,0,2)[i]],[(0,0),(2,0),(2,2),(0,2)],vira=True)
        for i in range(4):(a,b),(c,d)=cs[i],cs[(i+1)%4];s.q([G(a*S,b*U,-Z*.6),G(c*S,d*U,-Z*.6),G(c*S,d*U,Z*.6),G(a*S,b*U,Z*.6)][::-1],l[(1,3,0,2)[i]],[(0,0),(2,0),(2,2),(0,2)],vira=True)
    # ---------- saída ----------
    def pronto(s,ponha):
        """junta os panos numa textura só e devolve os quads prontos e a imagem"""
        ordem=sorted(range(len(s.pan)),key=lambda i:-s.pan[i].shape[0]);area=sum((p.shape[0]+2)*(p.shape[1]+2) for p in s.pan);W=64
        while W*W*.8<area or W<max(p.shape[0] for p in s.pan)+2 and W<256:W*=2
        at={};x=y=lh=0;Hm=0
        for i in ordem:
            h,w=s.pan[i].shape[:2]
            if x+w+2>W:x=0;y+=lh;lh=0
            at[i]=(x+1,y+1);x+=w+2;lh=max(lh,h+2);Hm=max(Hm,y+h+2)
        H=16*ceil(Hm/16);im=np.zeros((H,W,4));Q=[]
        for i,(x,y) in at.items():p=np.pad(s.pan[i],((1,1),(1,1),(0,0)),'edge');im[y-1:y-1+p.shape[0],x-1:x-1+p.shape[1],:3]=p;im[y-1:y-1+p.shape[0],x-1:x-1+p.shape[1],3]=255
        for P,k,uv,lz in s.Q:
            V=np.array([ponha(*v) for v in P]);n=np.cross(V[1]-V[0],V[2]-V[0])
            if np.linalg.norm(n)<1e-7:n=np.cross(V[2]-V[0],V[3]-V[0])
            if np.linalg.norm(n)<1e-7:continue
            n/=np.linalg.norm(n);x,y=at[k];ph,pw=s.pan[k].shape[:2];l=[]
            for v,(a,b) in zip(V,uv):l+=[*v,(x+min(pw-.02,max(.02,a)))/W+2*bool(lz),(y+min(ph-.02,max(.02,b)))/H]
            Q.append(l+list(n))
        return Q,Image.fromarray(im.clip(0,255).astype('uint8'))
# ---------- peças da espada ----------
def degrade(lz):return lambda x:lz[2] if x<.28 else lz[1] if x<.8 else lz[0]*.6+lz[1]*.4
def ritmo(e,x):
    """o caminho da luz: (posição, aceso?) a cada passo"""
    if e=='raio':return (2*abs(2*((x*.16)%1)-1)-1)*.62,True
    if e=='agua':return .45*sin(x*.75),True
    if e=='vento':return .05,x%7<5.2
    if e=='sangue':return .50,True
    if e=='veneno':return .1+.25*sin(x*2.3),x%3.4<1.7
    if e=='wither':return 0,x%3<1.5
    if e in('terra','caos'):return (-.35,.35,.0,-.2)[int(x*.32)%4],True
    if e in('gelo','astral'):return 0,x%6<4.4
    if e=='fogo':return .25*sin(x*.55)+.12*sin(x*1.7),True
    if e=='sombra':return .28*sin(x*.45),True
    return 0,True
def luzes(p,o,e,lz,n,t0=.04,t1=.84,w=.17):
    if n<2:return
    fim=t0+(t1-t0)*(0,.42,.62,.82,1)[n-1];N=max(8,round((fim-t0)*o.L/.55));P=[];g=degrade(lz);tudo=[]
    for i in range(N+1):
        t=t0+(fim-t0)*i/N;q,on=ritmo(e,t*o.L)
        if on:P.append((i,o(t,q)))
        elif P:tudo.append(P);P=[]
    if P:tudo.append(P)
    for P in tudo:
        a,b=P[0][0]/N,P[-1][0]/N;p.filete([x[1] for x in P],w,lambda x,a=a,b=b:g(a+(b-a)*x))
    if e in('luz','dragao','gelo','supremo','sombra','vazio','wither') and n>2: # runas curtas ao lado do filete
        for i,t in enumerate(np.arange(t0+.06,fim-.05,.10)):
            for z in((1,-1) if e in('gelo','luz','supremo','wither') else ((1,) if i%2 else (-1,))):p.filete([o(t+(.018 if e in('gelo','dragao') else 0),.20*z),o(t,.52*z)],w*.75,lambda x:g(t/fim))
def punho(p,e,m,lz,n,s0,s1,r,kat):
    cb=EL[e][2]
    if kat:
        p.tubo([(s,0) for s in np.linspace(s0,s1-.8,7)],lambda t:r*(1+.08*cos(2*pi*t)),np.concatenate([cb,(cb[2]*.45+m[4]*.55)[None]]),8,1.25,'couro');p.torno([(s0-1.5,r*.75),(s0-1.2,r*1.15),(s0+.5,r*1.2),(s0+.8,r*1.02)],m,8,1.25);p.torno([(s1-1.6,r*1.05),(s1-1.4,r*1.18),(s1-.5,r*1.18)],m,8,1.25)
        if n>2:p.gema((s0+s1)/2,0,.34,r*1.2,lz,r*1.2+.16,1.8,4)
    else:
        p.tubo([(s,0) for s in np.linspace(s0,s1-.6,6)],lambda t:r*(1+.12*sin(pi*t)),np.concatenate([cb,(cb[2]*.6+m[3]*.4)[None]]),8,1.1,'faixa');p.torno([(s1-1.8,r*1.0),(s1-1.5,r*1.3),(s1-.6,r*1.3)],m,8,1.1)
        if n>2:p.torno([((s0+s1)/2-.5,r*1.1),((s0+s1)/2-.2,r*1.32),((s0+s1)/2+.2,r*1.32),((s0+s1)/2+.5,r*1.1)],m,8,1.1)
def pomo3(p,e,m,lz,n,s,r):
    if e in('veneno','vento','caos'):
        A=np.linspace(0,2*pi,13);p.tubo([(s-1.1+1.25*cos(a),1.25*sin(a)) for a in A],.38,m,4,1.1)
    elif e in('dragao','sombra','sangue','wither','vazio'):p.tubo(bez((s+.6,0),(s-1.2,-.3),(s-2.2,.2),(s-2.7,1.6),n=8),lambda t:r*1.25*(1-t)**.6+.05,m,6,1.)
    elif e in('gelo','astral'):p.torno([(s-3.,.04),(s-1.4,r*1.5),(s-.2,r*1.2),(s+.5,r*1.05)],m if e!='gelo' else EL['gelo'][0][1:],6)
    else:
        p.torno([(s-2.2,r*.5),(s-1.8,r*1.35),(s-.6,r*1.7),(s+.2,r*1.35),(s+.6,r*1.05)],m,8)
        if n>2:p.gema(s-.8,0,r*.62,r*1.62,lz,r*1.9)
def tsuba3(p,e,s,m,n):
    g=(n-1)/4;R=2.0+.55*g
    f=dict(fogo=lambda a:R+(.55+.3*g)*(((a*6/(2*pi))%1)**1.5),raio=lambda a:R+(.7+.3*g)*abs(1-2*((a*4/(2*pi))%1))**1.4-.2,agua=lambda a:R+.30*sin(6*a),vento=lambda a:R-.2+(1.0+.3*g)*((a*3/(2*pi))%1)**1.8,sangue=lambda a:R-.1+(.75+.2*g)*abs(cos(2.5*a))**2.).get(e,lambda a:R)
    p.disco(s,.36,(lambda a:R) if n==1 else f,m,.92,24);p.torno([(s-.75,1.15),(s-.35,1.35)],m,10);p.torno([(s+.35,1.35),(s+.6,1.2),(s+1.9,1.12),(s+2.2,.85)],m,8,.62)
def guarda3(p,e,s,m,lz,n,k=1.,ac=None):
    """braços da guarda; o nível abre mais peças"""
    g=(n-1)/4;h=lambda P,r0,q=1.,ch=.85,z=(1,-1),rp=None,nn=9:[p.tubo([(s+a,b*k*j) for a,b in bez(*P,n=nn)],lambda t:1.12*r0*k*(1-t)**(q*.72)+.04,rp if rp is not None else m,6,ch) for j in z]
    if e in('fogo','raio','agua','vento','sangue') :
        x=dict(fogo=(3.4,1.2),raio=(-1.2,.9),agua=(2.2,1.),vento=(4.2,1.),sangue=(4.8,1.1))[e]
        h([(0,0),(-.3,2.6),(.4,4.2),(x[0]+g,5.6+g)],x[1]);n>2 and h([(-.2,.6),(-1.2,2),(-3,2.8),(-4-g,4.4)],.7)
    elif e=='luz':
        h([(-.2,0),(-1,3),(.2,6),(4.4+g*2,7+g*1.4)],1.15);n>2 and h([(.2,.4),(.4,3),(2.6,5),(7+g*2,4.8+g)],.8);n>3 and h([(.4,.4),(1.6,2),(4,3),(8+g*2,2.6)],.55)
    elif e=='terra':
        for z in(1,-1):
            p.bloco((s,2.6*z*k),(1.3,2.2*k,.95),m)
            if n>1:p.bloco((s+.1,5.2*z*k),(2.0+.4*g,1.15*k,1.25),m)
            if n>3:p.gema(s+.1,5.2*z*k,.6,1.25,lz)
    elif e=='dragao':
        h([(-.2,0),(-1,4),(1.6,7),(7+g*2,5.4+g)],1.35);n>2 and h([(-.4,.6),(-1.8,2.4),(-4,3),(-5.4-g,5.2)],.85);n>3 and h([(.4,1),(1.4,3),(3,4),(6,3)],.6)
    elif e=='gelo':
        A=(ac if ac is not None else EL['gelo'][0])[1:]
        for a,b,r in((-.2,5.6+g*1.6,.85),(3.2+g*1.4,4.4,.7),(-3-g,4.2,.65))[:1 if n<3 else 3]:
            for z in(1,-1):d=np.array([a,b*z])*k;p.tubo([(s,0),(s+d[0]*.55,d[1]*.55),(s+d[0],d[1])],lambda t:(r if t<.8 else .04)*(1 if t<.8 and t>.2 else .7 if t<.2 else 1),A,5,.8)
    elif e=='veneno':
        h([(0,0),(-.6,2.4),(-2.6,3.6),(-3.6-g,5.6+g)],1.);h([(.4,.4),(1.4,2.4),(3,3),(4.6+g,4.6)],.75)
    elif e=='sombra':
        h([(-.2,0),(-.8,4),(3,6.4),(8+g*2,3.4)],1.25);n>3 and h([(-.4,1),(-2,2.6),(-3.4,3.4),(-3.6,5.4)],.7)
    elif e=='caos':
        h([(0,0),(.6,3),(2,5),(5.4+g,7+g)],1.2,z=(1,));h([(0,0),(-.8,3),(-2.6,4.6),(-5-g,5.6+g)],1.2,z=(-1,));n>2 and h([(.2,.4),(2,2),(3,3.4),(6,3.4)],.65,z=(-1,))
    elif e=='supremo':
        for a,b in((.2,7+g*1.6),(4+g*2,6+g),(-3-g,5.4))[:1+min(n,3)-(n<3)]:
            for z in(1,-1):p.tubo([(s,0),(s+a*.5,b*z*.55*k),(s+a,b*z*k)],lambda t:(1.05,.9,.04)[int(round(t*2))]*k,m,4,.8)
    elif e=='vazio':h([(0,0),(-1,3),(.4,5),(4+g*2,5.6)],1.)
    elif e=='wither':h([(0,0),(.4,3),(-.6,5),(1.6,6.6)],1.,.3);n>2 and h([(0,1),(-1.4,2.4),(-3.4,2.4),(-4.4,4)],.6)
    else:h([(0,0),(.4,3),(2.4,4.4),(5+g*2,5.4)],1.);n>2 and h([(-.2,.4),(-1.4,2),(-3,2.4),(-4.6,4)],.7)
    p.torno([(s-1.7,.95*k),(s-1.,1.6*k),(s+.9,1.65*k),(s+1.9,1.1*k)],m,8,.78)
    if n>1:p.gema(s,0,(.62,.8,.95,1.1)[n-2]*k,1.22*k,lz)
def ondula(e):return {'fogo':lambda t:.22*(((t*9)%1)-.5),'raio':lambda t:.24*(2*abs(2*((t*8)%1)-1)-1),'agua':lambda t:.18*sin(t*40),'vento':lambda t:.12*sin(t*26),'sangue':lambda t:.2*max(0,1-abs(((t*7)%1)-.5)*4)}.get(e,lambda t:.1*sin(t*30))
def espada3(e,n=5,b=None,c=None):
    if e=='vazio':return foice3(e,n,b)
    if e=='wither':return tridente3(e,n,b)
    if e=='astral':return lanca3(e,n,b)
    p=Solido();q=b or e;lz=EL[q][1];m=metal(q,n);aco=_acos(e,n,b,c);kat=e in KATANAS
    def mais(t,a,h):
        if b:u,y=mistura_forma(b,t,.8 if kat else 1.);a+=u;h+=y
        return a,h
    if kat:
        s1=17;L=46*TAM[n-1];o=p.lamina(lambda t:(s1+.4+L*t,curva_k(e,t)),lambda t:mais(t,*larg_k(e,t,n)),lambda t:.42-.10*t,aco,True,ondula(q));luzes(p,o,q,lz,n);punho(p,e,m,lz,n,3,s1,.82,True);tsuba3(p,q,s1,m,n)
        return p
    s1=15;L=COMP[e]*TAM[n-1];f=lambda t:mais(t,*forma(e,t,n)[1:]);cam=lambda t:(s1+.8+L*t,forma(e,t,n)[0]);r=.85;k=.8
    if e=='terra': # duas lajes amarradas
        r,k=1.05,.9;l=lambda t,z:mais(t,1.35,1.45)
        o=p.lamina(lambda t:(s1+.8+L*t,-1.55),lambda t:(lambda a,h:(a*(1 if t<.96 else .7),h))(*l(t,-1)),.78,aco,True);o2=p.lamina(lambda t:(s1+.8+L*.93*t,1.5),lambda t:(lambda a,h:(a,h*corte(t,.90)))(*l(t,1)),.70,aco,True,claro=.3)
        fx=EL['terra'][2]*.8+20
        for x in np.linspace(.10,.50,(2,3,4,5,5)[n-1]):p.bloco((s1+.8+L*x,0),(.75,3.55,.98),fx,.10*(-1)**int(x*20),'faixa')
        luzes(p,o,q,lz,n);n>3 and luzes(p,o2,q,lz,n-1)
    elif e=='supremo':
        r,k=1.0,.92;g=(n-1)/4;w=2.3+.25*g
        for z in(-1,1):o=p.lamina(lambda t,z=z:(s1+.8+L*t,z*(.45*max(0,min(1,(t-.16)*9))*(1 if t<.80 else max(0,1-(t-.80)*9)))),lambda t,z=z:((lambda a,h:(a if z<0 else .02,.02 if z<0 else h))(*mais(t,w*corte(t,.86),w*corte(t,.86)))),.72,aco,False,claro=.3*z)
        for x in np.linspace(.28,.72,(1,2,3,4,5)[n-1]):p.gema(s1+.8+L*x,0,.42,.05,lz,.62,2.2,4)
        if n>1:p.filete([(s1+2+a,0,.82) for a in np.linspace(0,L*.12,4)],.2,degrade(lz))
        if c:
            for h_,v in enumerate((EL['vento'][1],EL['sangue'][1])):p.filete([(s1+2+L*t,1.5*sin(t*12+h_*pi),.60) for t in np.linspace(.0,.80,44)],.17,degrade(v),.10)
        elif b:
            for z in(1,-1):p.filete([(s1+2+L*t,1.35*z+.25*ritmo(b,t*L)[0],.45) for t in np.linspace(.04,.74,36)],.14,degrade(lz),.12)
    elif e=='caos': # duas pontas de aço torto
        o=p.lamina(cam,f,lambda t:.52-.14*t,aco,True,ondula(q));p.lamina(lambda t:(s1+L*(.40+.34*t),forma(e,.40+.34*t,n)[0]-1.5-2.2*t),lambda t:(.9*(1-t)+.02,.8*(1-t)+.02),.34,aco,True);luzes(p,o,q,lz,n)
    else:
        esp=dict(dragao=.70,veneno=.48,gelo=.80,luz=.62,sombra=.55)[e];r=1.0 if e=='dragao' else .82;o=p.lamina(cam,f,lambda t:esp*(1-.25*t),aco,e in GUME,ondula(q) if e in GUME else None,e=='luz',claro=-.9 if e=='sombra' and not b else 0);luzes(p,o,q,lz,n)
        if e=='dragao' and n>1: # escamas nas costas
            for t in np.linspace(.08,.70,n+2):x=o(t,-.9);p.tubo([(x[0]-.8,x[1]+.5),(x[0]+.3,x[1]-.5),(x[0]+2.0,x[1]-1.6-.4*(n-1)/4)],lambda u:(.62,.5,.04)[int(round(u*2))],EL['dragao'][0][1:5],5,.75)
        if e=='gelo' and n>2:
            for t,z in((.10,1),(.20,-1),(.33,1),(.45,-1))[:n]:x=o(t,.6*z);p.tubo([(x[0],x[1]-.4*z),(x[0]+1.4,x[1]+.7*z),(x[0]+3.2,x[1]+1.5*z)],lambda u:(.6,.55,.04)[int(round(u*2))],EL['gelo'][0][2:],5,.8)
        if e in('luz','sombra') and n>2:p.torno([(s1+.6,1.55),(s1+3.6,1.0),(s1+6.2,.05)],m,4,.62)
    punho(p,e,m,lz,n,4,s1,r,False);pomo3(p,q,m,lz,n,4,r);guarda3(p,q,s1,m,lz,n,k,EL[q][0]);return p
# ---------- cabos longos ----------
def haste3(p,e,n,s1,m,lz,s0=4,r=.72):
    cb=EL[e][2];p.tubo([(a,0) for a in np.linspace(s0,s1,10)],r,np.concatenate([cb,(cb[2]*1.25)[None]]),8,1.,'pau');p.tubo([(s0+13,0),(s0+24,0)],r*1.18,np.concatenate([cb*.8,(cb[2]*.5+m[3]*.5)[None]]),8,1.,'couro')
    for a in([s0+12,s0+25] if n<3 else [s0+12,s0+25,s1-8]):p.torno([(a-.9,r),(a-.5,r*1.55),(a+.5,r*1.55),(a+.9,r)],m,8)
    p.torno([(s0-3.,.05),(s0-.6,r*1.6),(s0+1.2,r*1.45),(s0+2,r)],m,6);n>2 and p.gema(s0-.2,0,.45,r*1.35,lz)
def foice3(e,n=5,b=None,m=None):
    p=Solido();q=b or e;lz=EL[q][1];m=metal(q,n) if m is None else m;aco=_acos(e,n,b,None);k=TAM[n-1];Y=50;haste3(p,e,n,Y+3,m,lz);Z=lambda *P:[(Y+a*k,u*k) for a,u in P]
    def lua(P,w,esp,**kw):
        P=np.array(P,float)
        def cam(t):
            x=P
            while len(x)>1:x=x[:-1]*(1-t)+x[1:]*t
            return x[0]
        # o fio fica no lado de dentro da curva
        return p.lamina(cam,lambda t:(w(t)*.55,w(t)*1.0),esp,aco,True,**kw)
    o=lua(Z((-1,1),(15,-4),(14,-23),(-9,-25)),lambda t:(2.9+.5*sin(pi*t))*(1-t**2.4)+.03,.66,M=34);luzes(p,o,q,lz,n,.08,.80)
    if n>2:lua(Z((-2,1),(5,-5),(1,-14),(-9,-16)),lambda t:1.0*(1-t)+.03,.36,M=18,claro=-1)
    lua(Z((0,-1),(4,5),(9,7),(13,6)),lambda t:1.7*(1-t)+.03,.5,M=14)
    if n>3:p.tubo([(Y+a,u) for a,u in bez((-3,0),(-3,4),(-6,6),(-10,6),n=10)],lambda t:1.0*(1-t)+.05,m,6)
    p.torno([(Y-6,.9),(Y-3,1.9),(Y+2.4,2.1),(Y+5,1.2),(Y+7,.05)],m,8,.85);p.gema(Y,0,(.6,.8,1.,1.15,1.3)[n-1],1.68,lz);return p
def folha3(p,s,L,w,esp,aco,cen=lambda t:0.,**kw):return p.lamina(lambda t:(s+L*t,cen(t)),lambda t:(w(t),)*2,esp,aco,False,**kw)
def tridente3(e,n=5,b=None):
    p=Solido();q=b or e;lz=EL[q][1];m=metal(q,n);aco=_acos(e,n,b,None);k=TAM[n-1];Y=48;g=(n-1)/4;haste3(p,e,n,Y,m,lz)
    for z in(1,-1):
        folha3(p,Y,22*k,lambda t:(1.15+.7*g*max(0,1-abs(t-.70)*8))*ponta(t,.70,1.2)+.02,.55,aco,lambda t,z=z:z*(.6+7.2*min(1,t*2.6)**.6-1.6*max(0,t-.4)),M=26)
        if n>2:p.tubo([(Y+a,u*z) for a,u in bez((-2,.4),(-4,4),(-8,3.4),(-12,4.4),n=9)],lambda t:.7*(1-t)+.05,m,5)
    o=folha3(p,Y+1,26*k,lambda t:(1.35+.8*exp(-((t-.62)/.16)**2))*ponta(t,.66,1.1)+.02,.75,aco);luzes(p,o,q,lz,n,.14,.80);p.torno([(Y-5,.9),(Y-2.4,1.7),(Y+1.2,2.2),(Y+4,1.3)],m,8,.85);p.gema(Y-.4,0,(.6,.8,1.,1.1,1.2)[n-1],1.62,lz);return p
def lanca3(e,n=5,b=None):
    p=Solido();q=b or e;lz=EL[q][1];m=metal(q,n);aco=_acos(e,n,b,None);k=TAM[n-1];Y=45;g=(n-1)/4;haste3(p,e,n,Y,m,lz)
    o=folha3(p,Y+1,29*k,lambda t:(1.4+1.9*exp(-((t-.34)/.17)**2)+.8*g*max(0,1-abs(t-.12)*14))*ponta(t,.40,1.15)+.02,.85,aco);luzes(p,o,q,lz,n,.12,.80)
    for z in(1,-1):
        p.tubo([(Y+a,u*z) for a,u in bez((-1,.4),(-2,6),(3,8),(10+g*4,6+g),n=12)],lambda t:1.15*(1-t)**.8+.05,m,6,.7);n>2 and p.tubo([(Y+a,u*z) for a,u in bez((-1,.6),(-4,4),(-6,3),(-10-g*2,5),n=9)],lambda t:.8*(1-t)+.05,m,5);n>3 and p.gema(Y+.8,4.8*z,.55,.72,lz)
    p.torno([(Y-5,.9),(Y-2,1.6),(Y+1,1.9),(Y+4,1.)],m,8,.85);p.gema(Y-.4,0,(.6,.8,.95,1.05,1.15)[n-1],1.42,lz);return p
# ---------- relíquias ----------
def reliquia3(nome):
    if nome=='foice_estelar':return foice3('astral',5,None,METAL[5])
    p=Solido();O=METAL[5];s1=15;H=hx
    def fim(e,g,m,lz,r=.95,k=.92):punho(p,e,m,lz,5,4,s1,r,False);pomo3(p,g,m,lz,5,4,r);guarda3(p,g,s1,m,lz,5,k);return p
    if nome=='lamina_brasas':
        A=R('120c10 221820 3a2a32 5a444a 86686a c09c90 ffe2c0');lz=EL['fogo'][1];o=p.lamina(lambda t:(s1+.8+45*t,-1.5*t*t),lambda t:((2.0+1.4*dente(t+.02,5,.8)*(t<.82))*corte(t,.90),(2.2+1.1*dente(t+.12,5,.8)*(t<.80)+1.3*max(0,1-abs(t-.86)*9))*corte(t,.89)),lambda t:.75-.2*t,Aco(A),True,M=44);luzes(p,o,'fogo',lz,5,w=.36);luzes(p,o,'raio',lz,4,w=.12);return fim('dragao','dragao',METAL[2],lz)
    if nome=='lamina_primordial':
        A=R('101836 1e306c 34549e 5c86cc 98bcee d8eaff ffffff');lz=R('0a6a7a 40e0d0 e0fff8');f=lambda t:(2.5+.8*max(0,1-abs(t-.62)*8)+.6*max(0,1-abs(t-.06)*14))*ponta(t,.66,1.15)+.02;o=folha3(p,s1+.8,45,f,.72,Aco(A),M=36);p.torno([(s1+1,1.7),(s1+9,1.15),(s1+20,.7),(s1+29,.05)],O,4,.95)
        for x in(5,11,17):p.gema(s1+x,0,.5,1.1-.02*x,lz,None,1.6,4)
        for z in(1,-1):p.filete([o(t,.72*z) for t in np.linspace(.05,.60,20)],.13,degrade(R('ff9a1c ffd060 fff4c0')))
        return fim('raio','supremo',O,lz)
    if nome=='lamina_partida':
        A=R('2a2230 5c4e58 94847c c8b8a0 ece0c8 fff8ea ffffff');B=R('0f0a1c 221638 402c68 6a4ca4 9c7cd8 d0b8ff f8f0ff');lz=EL['vazio'][1];cx=((0,.44,0.),(.48,.64,.9),(.68,.82,-.7),(.86,1.,.7))
        for a,b_,u in cx:o=p.lamina(lambda t,a=a,b_=b_,u=u:(s1+.8+46*(a+(b_-a)*t),u),lambda t,a=a,b_=b_:(lambda x:(max(.02,2.0*corte(x,.92)*min(1,.35+t*3.+(a==0))),max(.02,2.1*corte(x,.86)*min(1,(1-t)*3.+.3+(b_==1)))))(a+(b_-a)*t),.60,Aco(A if a==0 else B),True,M=14);luzes(p,o,'supremo',lz,5,.06,.94,.15)
        p.filete([(s1+3+44*t,.35*sin(t*30),0) for t in np.linspace(.35,.92,40)],.16,degrade(lz));return fim('sombra','caos',O,lz,.85,.85)
    if nome=='oitava_lamina':
        A=R('22343e 466474 7898a8 a8c4d0 d2e6ec f4fcff ffffff');lz=EL['agua'][1];o=p.lamina(lambda t:(s1+.8+46*t,-1.8*t*t),lambda t:((1.5+.6*max(0,1-abs(t-.10)*10))*corte(t,.95),(1.8+.6*sin(pi*t))*corte(t,.84)),lambda t:.56-.14*t,Aco(A),True,M=36)
        for X in([(.10,-1),(.15,-.3),(.13,.2),(.19,.9)],[(.33,.9),(.30,.2),(.37,-.2),(.35,-1)],[(.52,-1),(.56,-.2),(.53,.3),(.61,.9)],[(.72,.9),(.70,.1),(.77,-1)]):p.filete([o(a0+(a1-a0)*x,c0+(c1-c0)*x) for (a0,c0),(a1,c1) in zip(X,X[1:]) for x in(0,.34,.67)]+[o(*X[-1])],.15,lambda x:H('ffd052'))
        return fim('vento','luz',O,lz,.82,.8)
    if nome=='quebra_eras':
        A=R('10141e 1e2636 343e54 505c76 7884a0 aab4cc e4ecfa');lz=R('24b0d0 6fe8ff d8fbff');f=lambda t:3.5+.3*(int(t*4)%2);o=p.lamina(lambda t:(s1+.8+40*t,0),lambda t:(f(t),f(t)*corte(t,.91)),.95,Aco(A),True,M=30)
        for x in(.05,.46,.86):p.bloco((s1+.8+40*x,0),(.8,4.1,1.2),O)
        for i,x in enumerate((.14,.24,.34,.56,.66,.76)):
            for X in([[(-.028,.45),(.028,0),(-.028,-.45)]] if i%2 else [[(-.03,0),(.03,0)],[(0,-.42),(0,.42)]]):p.filete([o(x+a0+(a1-a0)*y,c0+(c1-c0)*y) for (a0,c0),(a1,c1) in zip(X,X[1:]) for y in(0,.5,1)],.24,lambda x:lz[1])
        return fim('terra','terra',O,lz,1.1,1.05)
    B=R('2a2418 564a30 8c7c50 beb07c e4daa8 fbf6d8 ffffff');A,lz,_=EL['veneno'];m=PROPRIO['veneno']
    for z in(1,-1):p.lamina(lambda t,z=z:(s1+28*t,z*(2.2+4.6*sin(pi*min(1,t*1.05+.08))**.9)),lambda t:(1.1*(1-t)**.6+.02,)*2,.7,Aco(B,A),False,M=20)
    o=p.lamina(lambda t:(s1+42*t,-3.2*sin(pi*t)+1.4*t),lambda t:(1.7*(1-t)**.5+.02,1.7*(1-t)**.5+.02),lambda t:.85-.3*t,Aco(B,A),True,M=30);luzes(p,o,'veneno',lz,5);return fim('veneno','veneno',m,lz,.9,.8)
