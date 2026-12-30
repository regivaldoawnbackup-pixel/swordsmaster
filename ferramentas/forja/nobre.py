# 6.8: o motor das armas novas. Silhueta livre com chanfro de verdade, textura em pixel art (1 pixel por unidade, 80 por bloco) e partes que acendem.
# x = largura (o fio fica em +x), y = comprimento, z = espessura. Precisa de shapely e mapbox_earcut (pip).
import numpy as np, mapbox_earcut, numba
from math import *
from shapely.geometry import Polygon, MultiPolygon
from shapely.ops import unary_union
from shapely import affinity
def hx(s):return np.array([int(s[i:i+2],16) for i in(0,2,4)],float) if isinstance(s,str) else np.asarray(s,float)
def mistura(a,b,k):return [hx(x)*(1-k)+hx(y)*k for x,y in zip(a,b)]
def tom(r,k):
    """tons próximos da paleta, quatro entre cada duas cores: degradê curto, ainda em pixels"""
    R=np.array([hx(c) for c in r]);n=len(R)-1;x=np.round(np.clip(np.asarray(k,float),0,1)*n*4)/4;i=np.minimum(x.astype(int),n-1);f=(x-i)[...,None];return R[i]*(1-f)+R[i+1]*f
def sobrio(t):
    """a luz do Epic Fight: cor viva mas sem estourar, sombra funda e o fio claro"""
    t=np.asarray(t,float);l=(t@np.array([.30,.55,.15]))[...,None];x=l+(t-l)*.86;y=l/255;return np.clip(x*(.66+.34*y**.7)+np.array([1,2,5]),0,255)
FINO=1.7 # pixels por unidade nas lâminas
def sorte(i,j,s=0):n=np.sin(np.floor(i)*127.1+np.floor(j)*311.7+s*74.7)*43758.5453;return n-np.floor(n)
def mancha(x,y,s=0):
    """manchas de dois e três pixels, como pintadas à mão; de -1 a 1"""
    return .62*(sorte(x/2+sorte(0,y/3,s)*2,y/3,s)*2-1)+.38*(sorte(x,y/2,s+3)*2-1)
def bez(*p,n=14):
    p=np.array(p,float);o=[]
    for t in np.linspace(0,1,n):
        q=p.copy()
        while len(q)>1:q=q[:-1]*(1-t)+q[1:]*t
        o.append(q[0])
    return np.array(o)
def suave(P,n=6):
    """curva que passa pelos pontos"""
    P=[np.array(q,float) for q in P];P=[2*P[0]-P[1]]+P+[2*P[-1]-P[-2]];o=[]
    for i in range(1,len(P)-2):
        a,b,c,d=P[i-1:i+3]
        for t in np.linspace(0,1,n,endpoint=False):o.append(.5*(2*b+(c-a)*t+(2*a-5*b+4*c-d)*t*t+(3*b-a-3*c+d)*t**3))
    return np.array(o+[P[-2]])
def fita(cam,larg):
    """contorno de uma fita que segue o caminho, com meia largura larg(t)"""
    c=np.array(cam,float)[:,:2];n=len(c);A,B=[],[]
    for i in range(n):
        T=c[min(i+1,n-1)]-c[max(i-1,0)];T/=np.linalg.norm(T)+1e-9;l=larg(i/(n-1)) if callable(larg) else larg;N=np.array([-T[1],T[0]]);A.append(c[i]+N*l);B.append(c[i]-N*l)
    return A+B[::-1]
def esp(q):return [(-x,y) for x,y in q]
def une(*f):
    """junta contornos num só"""
    return unary_union([(g if hasattr(g,'area') else Polygon(g)).buffer(0) for g in f])
def par(q):return une([(x if abs(x)>1e-6 else -.02,y) for x,y in q],[(-x if abs(x)>1e-6 else .02,y) for x,y in q])
def _aneis(P):
    for g in(P.geoms if hasattr(P,'geoms') else [P]):
        if isinstance(g,Polygon) and g.area>1e-3:yield g
def _tri(g):
    r=[np.array(g.exterior.coords)[:-1]]+[np.array(i.coords)[:-1] for i in g.interiors];v=np.concatenate(r);e=np.cumsum([len(x) for x in r]).astype(np.uint32);return v,mapbox_earcut.triangulate_float64(v,e).reshape(-1,3)
LUZ=(-.62,.78)
class Peca:
    def __init__(s):s.q=[];s.uv=[];s.k=[];s.b=[];s.tx=[];s.cor={};s.vivo={}
    def _face(s,v,uv,k,brilha=False):s.q.append(np.array(v,float));s.uv.append(np.array(uv,float));s.k.append(k);s.b.append(brilha)
    def _tex(s,t):s.tx.append(np.clip(np.asarray(t,float),0,255).round().astype('uint8'));return len(s.tx)-1
    def lisa(s,a,b,c,d,cor,brilha=False):
        """uma face de uma cor só"""
        cor=tuple(int(round(min(255,max(0,x)))) for x in hx(cor))
        if (cor,brilha) not in s.cor:s.cor[cor,brilha]=s._tex(np.array(cor).reshape(1,1,3));s.vivo[s.cor[cor,brilha]]=brilha
        s._face((a,b,c,d),[(.5,.5)]*4,s.cor[cor,brilha],brilha)
    # ---------- placas ----------
    def placa(s,forma,perfil,pinta,z0=0,lados=(1,-1),borda=None,desloca=0):
        """forma: contorno; perfil: [(distância da borda, altura)]; pinta(X,Y,D,L) devolve as cores e, se quiser, a máscara do que acende"""
        F=forma if hasattr(forma,'area') else Polygon(forma)
        for P in _aneis(F.buffer(0)):
            x0,y0,x1,y1=P.bounds;x0,y0=floor(x0)-1,floor(y0)-1;W,H=int(ceil(x1)-x0+1),int(ceil(y1)-y0+1);X,Y=np.meshgrid(x0+np.arange(W)+.5,y0+np.arange(H)+.5)
            import shapely;pt=shapely.points(X.ravel(),Y.ravel());D=(shapely.distance(P.boundary,pt)*np.where(shapely.contains(P,pt),1,-1)).reshape(H,W)
            gy,gx=np.gradient(D);m=np.hypot(gx,gy)+1e-6;L=-(gx*LUZ[0]+gy*LUZ[1])/m;r=pinta(X,Y,np.maximum(D,.01),L);cor,ac=r if isinstance(r,tuple) else (r,None);k=s._tex(cor)
            U=lambda v:[(np.clip(a-x0,.05,W-.05),np.clip(b-y0,.05,H-.05)) for a,b in v]
            niv=[(d,z) for d,z in perfil];B=[P]
            for d,z in niv[1:]:B.append(P.buffer(-d,join_style=2,mitre_limit=2.5))
            for i in range(len(niv)):
                if B[i].is_empty:break
                ult=i==len(niv)-1 or B[i+1].is_empty;reg=B[i] if ult else B[i].difference(B[i+1])
                for g in _aneis(reg):
                    v,T=_tri(g)
                    if ult:z=np.full(len(v),float(niv[i][1]))
                    else:
                        dd=np.array([B[i].boundary.distance(shapely.Point(p)) for p in v]);z=np.where(dd<(niv[i+1][0]-niv[i][0])*.35,niv[i][1],niv[i+1][1]).astype(float)
                        if i+2>len(niv)-1 or True:pass
                    for a,b,c in T:
                        t=[(*v[j],z[j]) for j in(a,b,c)];ar=abs((v[b]-v[a])[0]*(v[c]-v[a])[1]-(v[b]-v[a])[1]*(v[c]-v[a])[0])
                        if ar<1e-4:continue
                        for g_ in lados:q=[(x,y,z0+g_*h+desloca) for x,y,h in t];q=q if g_>0 else q[::-1];s._face(q+[q[-1]],U([(a_[0],a_[1]) for a_ in q+[q[-1]]]),k)
            zb=niv[0][1]
            if zb>.02:
                for an in[P.exterior]+list(P.interiors):
                    c=np.array(an.coords)
                    for a,b in zip(c,c[1:]):
                        m_=(a+b)/2;n=np.array([b[1]-a[1],a[0]-b[0]]);n/=np.linalg.norm(n)+1e-9;q_=[m_-n*.7,m_+n*.7];q_=q_[0] if P.contains(shapely.Point(q_[0])) else q_[1];j,i=int(np.clip(q_[1]-y0,0,H-1)),int(np.clip(q_[0]-x0,0,W-1));co=hx(borda) if borda is not None else s.tx[k][j,i]*.78
                        zz=(z0+zb+desloca,z0-(zb if -1 in lados else 0)+desloca);s.lisa((*a,zz[0]),(*b,zz[0]),(*b,zz[1]),(*a,zz[1]),co)
            if ac is not None:
                def alt(x,y):
                    d=P.boundary.distance(shapely.Point(x,y)) if P.contains(shapely.Point(x,y)) else 0;return float(np.interp(d,[n_[0] for n_ in niv],[n_[1] for n_ in niv]))
                s._acende(ac&(D>.3),s.tx[k],lambda i,j:(x0+i,y0+j,alt(x0+i,y0+j)),z0+desloca,lados)
    def _acende(s,ac,tx,S,z0,lados=(1,-1)):
        """os pixels acesos viram faces próprias, um fio acima da superfície"""
        H,W=ac.shape;f=np.zeros_like(ac)
        for j in range(H):
            i=0
            while i<W:
                if not ac[j,i] or f[j,i]:i+=1;continue
                c=tuple(tx[j,i]);a=i
                while a+1<W and a-i<2 and ac[j,a+1] and not f[j,a+1] and tuple(tx[j,a+1])==c:a+=1
                b=j
                while b+1<H and b-j<4 and all(ac[b+1,k] and not f[b+1,k] and tuple(tx[b+1,k])==c for k in range(i,a+1)):b+=1
                f[j:b+1,i:a+1]=1;q=[S(i,j),S(a+1,j),S(a+1,b+1),S(i,b+1)];m=S((i+a+1)/2,(j+b+1)/2)[2]-sum(v[2] for v in q)/4;m=max(m,0)
                for g in lados:v=[(x,y,z0+g*(z+m+.09)) for x,y,z in q];s.lisa(*(v if g>0 else v[::-1]),c,True)
                i=a+1
    # ---------- lâminas ----------
    def lamina(s,cen,esq,dir_,pinta,esp_=1.35,corte='LR',crista=.5,extra=(),n=26,chanfro=.42,afina=.35,lombo=None):
        """cen(t): o meio; esq e dir_: contornos [(t, largura)]; corte: de que lado fica o fio; crista: onde fica a parte mais alta.
        A textura segue a lâmina: colunas de través, linhas ao longo."""
        e=np.array(esq,float);d=np.array(dir_,float);ts=np.unique(np.round(np.concatenate([np.linspace(min(e[0,0],d[0,0]),max(e[-1,0],d[-1,0]),n),e[:,0],d[:,0],extra]),5))
        wl=lambda t:np.interp(t,e[:,0],e[:,1]);wr=lambda t:np.interp(t,d[:,0],d[:,1]);C=np.array([cen(t) for t in ts],float)
        T=np.gradient(C,ts,axis=0);T/=np.linalg.norm(T,axis=1)[:,None];N=np.stack([T[:,1],-T[:,0]],1);S=np.concatenate([[0],np.cumsum(np.linalg.norm(np.diff(C,axis=0),axis=1))])
        # larguras "calmas" para o chanfro não acompanhar cada dente
        lis=lambda f:np.array([max(.02,np.median([f(min(max(x+q,ts[0]),ts[-1])) for q in np.linspace(-.05,.05,9)])) for x in ts])
        A,B=np.array([wl(t) for t in ts]),np.array([wr(t) for t in ts]);a_,b_=np.minimum(lis(wl),A),np.minimum(lis(wr),B);P=[]
        for i,t in enumerate(ts):
            w=A[i]+B[i];z=esp_*(1-afina*(t-ts[0])/(ts[-1]-ts[0]))*min(1,w/2.6);m=-a_[i]+(a_[i]+b_[i])*crista
            if corte=='LR':p=[(-A[i],.10),(-A[i]*0+(-a_[i]*(1-chanfro)),z*.82),(m,z),(b_[i]*(1-chanfro),z*.82),(B[i],.10)]
            elif corte=='R':p=[(-A[i],z*(lombo or .62)),(-a_[i]*.72,z),(m,z*.94),(b_[i]-(a_[i]+b_[i])*chanfro*.55,z*.72),(B[i],.06)]
            else:p=[(-A[i],.06),(-a_[i]+(a_[i]+b_[i])*chanfro*.55,z*.72),(m,z*.94),(b_[i]*.72,z),(B[i],z*(lombo or .62))]
            u=[q[0] for q in p];u=np.maximum.accumulate(np.minimum(u,p[-1][0]));P.append([(x,q[1]) for x,q in zip(u,p)])
        P=np.array(P);xm=floor(P[...,0].min())-1;f_=FINO;W=int(ceil((P[...,0].max()-xm+1)*f_));H=int(ceil(S[-1]*f_))+1;U,V=np.meshgrid(xm+(np.arange(W)+.5)/f_,(np.arange(H)+.5)/f_);tt=np.interp(V,S,ts);uL=-np.interp(tt,ts,A);uR=np.interp(tt,ts,B)
        r=pinta(U,V,tt,uL,uR);cor,ac=r if isinstance(r,tuple) else (r,None);k=s._tex(cor);v3=lambda i,j,g:(C[i,0]+N[i,0]*P[i,j,0],C[i,1]+N[i,1]*P[i,j,0],g*P[i,j,1])
        for i in range(len(ts)-1):
            for j in range(4):
                if max(P[i,j+1,0]-P[i,j,0],P[i+1,j+1,0]-P[i+1,j,0])<1e-3:continue
                ix=((i,j),(i,j+1),(i+1,j+1),(i+1,j));uv=[(np.clip((P[a,b,0]-xm)*f_,.05,W-.05),min(S[a]*f_,H-.05)) for a,b in ix]
                s._face([v3(a,b,1) for a,b in ix],uv,k);s._face([v3(a,b,-1) for a,b in ix[::-1]],uv[::-1],k)
            for j,g in((0,.7),(4,-.7)):
                if P[i,j,1]>.03:
                    x=P[i,j,0]+g;co=s.tx[k][int(np.clip((S[i]+S[i+1])/2*f_,0,H-1)),int(np.clip((x-xm)*f_,0,W-1))]*.8;s.lisa(v3(i,j,1),v3(i+1,j,1),v3(i+1,j,-1),v3(i,j,-1),co)
        for i in(0,len(ts)-1): # tampas
            if P[i,4,0]-P[i,0,0]>.3:
                co=s.tx[k][min(H-1,int(S[i]*f_)),W//2]*.7
                for j in range(4):s.lisa(v3(i,j,1),v3(i,j+1,1),v3(i,j+1,-1),v3(i,j,-1),co)
        if ac is not None:
            def Q(i,j):
                u,y=xm+i/f_,min(j/f_,S[-1]);x=[np.interp(y,S,P[:,q,0]) for q in range(5)];h=[np.interp(y,S,P[:,q,1]) for q in range(5)];u=min(max(u,x[0]),x[4]);c=[np.interp(y,S,C[:,q]) for q in(0,1)];m=[np.interp(y,S,N[:,q]) for q in(0,1)];return (c[0]+m[0]*u,c[1]+m[1]*u,float(np.interp(u,x,h)))
            s._acende(ac&(U>uL+.2)&(U<uR-.2)&(V<S[-1]),s.tx[k],Q,0)
    # ---------- peças redondas ----------
    def tubo(s,cam,raio,pal,lados=8,chato=1,pinta=None,mais=0,brilha=False,ponta=True):
        cam=np.array(cam,float)
        if cam.shape[1]==2:cam=np.concatenate([cam,np.zeros((len(cam),1))],1)
        n=len(cam);S=np.concatenate([[0],np.cumsum(np.linalg.norm(np.diff(cam,axis=0),axis=1))]);H=max(1,int(round(S[-1])));an=np.linspace(0,2*pi,lados,endpoint=False)+pi/lados;R=[];Nm=[]
        ra=[raio(i/(n-1)) if callable(raio) else raio for i in range(n)]
        for i in range(n):
            T=cam[min(i+1,n-1)]-cam[max(i-1,0)];T/=np.linalg.norm(T)+1e-9;ref=np.array([0,0,1.]) if abs(T[2])<.9 else np.array([1.,0,0]);N=np.cross(T,ref);N/=np.linalg.norm(N);B=np.cross(N,T);Nm.append((N,B));R.append([cam[i]+ra[i]*(cos(a)*N+sin(a)*B*chato) for a in an])
        W=max(lados,int(round(2*pi*max(ra))));W=W if W%2==0 else W+1;g,v=np.meshgrid((np.arange(W)+.5)/W*2*pi+pi/lados,(np.arange(H)+.5));fi=np.clip(np.interp(v,S,range(n)).round().astype(int),0,n-1);NN=np.array([x[0] for x in Nm])[fi];BB=np.array([x[1] for x in Nm])[fi];nx=np.cos(g)[...,None]*NN+np.sin(g)[...,None]*BB
        l=.46+.40*(nx[...,0]*LUZ[0]+nx[...,1]*LUZ[1])+.16*np.abs(nx[...,2]);k_=l+.10*mancha(np.cos(g)*W/3,v,len(s.q)%17)+mais;r=pinta(g,v,k_,S[-1]) if pinta else tom(pal,k_)
        cor,ac=r if isinstance(r,tuple) else (r,None);k=s._tex(cor)
        for i in range(n-1):
            for q in range(lados):
                j=(q+1)%lados;u0,u1=q*W/lados,(q+1)*W/lados;v0,v1=S[i]/S[-1]*H,S[i+1]/S[-1]*H;f=[R[i][q],R[i][j],R[i+1][j],R[i+1][q]];uv=[(u0,v0),(u1,v0),(u1,v1),(u0,v1)]
                s._face(f,uv,k,brilha)
        if ponta:
            for i in(0,n-1):
                if ra[i]>.12:
                    co=np.median(s.tx[k][min(H-1,int(S[i]/S[-1]*(H-1)))],0)*(.8 if i==0 else 1)
                    for q in range(0,lados,2):s.lisa(cam[i],R[i][q],R[i][(q+1)%lados],R[i][(q+2)%lados],co,brilha)
        if ac is not None and ac.any():
            for j,i in zip(*np.nonzero(ac)):
                a0,a1=(i/W*2*pi+pi/lados),((i+1)/W*2*pi+pi/lados)
                def Q(a,y):
                    y=y/H*S[-1];c=np.array([np.interp(y,S,cam[:,z]) for z in range(3)]);m=min(int(np.interp(y,S,range(n))),n-1);r_=np.interp(y,S,ra)*(1.0)+.10;return c+r_*(cos(a)*Nm[m][0]+sin(a)*Nm[m][1]*chato)
                s.lisa(Q(a0,j),Q(a1,j),Q(a1,j+1),Q(a0,j+1),s.tx[k][j,i],True)
    def torno(s,pts,pal,lados=10,x0=0,z0=0,chato=1,mais=0,brilha=False):
        """anéis e pomos: pts = [(y, raio)], um tom por anel e por lado"""
        an=np.linspace(0,2*pi,lados,endpoint=False)+pi/lados;R=[[np.array([x0+r*cos(a),y,z0+r*sin(a)*chato]) for a in an] for y,r in pts]
        for i in range(len(pts)-1):
            dy=pts[i+1][0]-pts[i][0];inc=(pts[i][1]-pts[i+1][1])/max(abs(dy),.2);inc=max(-1.5,min(1.5,inc))
            for q in range(lados):
                a=an[q]+pi/lados;n=np.array([cos(a),inc,sin(a)]);n/=np.linalg.norm(n);l=.44+.42*(n[0]*LUZ[0]+n[1]*LUZ[1])+.18*abs(n[2])+.07*(sorte(i,q,x0)*2-1)+mais;s.lisa(R[i][q],R[i][(q+1)%lados],R[i+1][(q+1)%lados],R[i+1][q],tom(pal,l),brilha)
        for i,l in((0,.12),(-1,.85)):
            if pts[i][1]>.1:
                for q in range(0,lados,2):s.lisa((x0,pts[i][0],z0),R[i][q],R[i][(q+1)%lados],R[i][(q+2)%lados],tom(pal,l+mais),brilha)
    def gema(s,x,y,r,cores,alto=1.3,z=0,fundo=.8,lados=8,brilha=True,frente=(1,-1)):
        for g in frente:
            r=r*.86 if g==frente[0] else r;an=np.linspace(0,2*pi,lados,endpoint=False)+pi/lados;P=[(x+r*cos(a),y+r*alto*sin(a),g*z) for a in an];Q=[(x+.52*r*cos(a),y+.52*r*alto*sin(a),g*(z+r*fundo)) for a in an]
            for k in range(lados):
                j=(k+1)%lados;a=an[k]+pi/lados;l=.5+.5*(cos(a)*LUZ[0]+sin(a)*LUZ[1]);s.lisa(P[k],P[j],Q[j],Q[k],tom(cores,.04+l*.68),brilha)
            for k in range(0,lados,2):s.lisa((x,y,g*(z+r*fundo)),Q[k],Q[(k+1)%lados],Q[(k+2)%lados],tom(cores,.84 if k==2 else .52),brilha)
    def cristal(s,p,q,r,cores,lados=6,meio=.35,brilha=False,chato=1):
        """cristal de duas pontas entre p e q"""
        p,q=(np.array([*v,0] if len(v)==2 else v,float) for v in(p,q));T=q-p;T/=np.linalg.norm(T);ref=np.array([0,0,1.]) if abs(T[2])<.9 else np.array([1.,0,0]);N=np.cross(T,ref);N/=np.linalg.norm(N);B=np.cross(N,T);m=p+(q-p)*meio;L3=np.array([-.55,.5,.67])
        R=[m+r*(cos(a)*N+sin(a)*B*chato) for a in np.linspace(0,2*pi,lados,endpoint=False)]
        for k in range(lados):
            j=(k+1)%lados;n=(R[k]+R[j])/2-m;n/=np.linalg.norm(n);l=.5+.5*(n[0]*L3[0]+n[1]*L3[1]+abs(n[2])*L3[2]);s.lisa(p,p,R[k],R[j],tom(cores,l*.62),brilha);s.lisa(R[k],R[j],q,q,tom(cores,.12+l*.86),brilha)
    def move(s,ini,f):
        """aplica f(pontos) às faces feitas desde ini"""
        for i in range(ini,len(s.q)):s.q[i]=f(s.q[i])
    def pronto(s):
        acesas={k for k,b in zip(s.k,s.b) if b}
        for i in range(len(s.tx)):
            if i not in acesas:s.tx[i]=sobrio(s.tx[i]).round().astype('uint8')
        """primeiro as faces que acendem: quads, posição na textura, normais, textura e quantas acendem"""
        q=np.array(s.q);n=np.cross(q[:,2]-q[:,0],q[:,3]-q[:,1]);l=np.linalg.norm(n,axis=1);k=np.array(s.k);b=np.array(s.b);ok=np.flatnonzero(l>1e-6);ok=ok[np.argsort(~b[ok],kind='stable')]
        usa=sorted(set(k[ok]),key=lambda i:(-s.tx[i].shape[0],-s.tx[i].shape[1]));L=max(128,max(s.tx[i].shape[1] for i in usa));pos={};pr=[] # prateleiras
        x=y=alt=0;ultimo=[]
        for i in usa:
            h,w=s.tx[i].shape[:2]
            if x+w>L:x=0;y+=alt;alt=0
            pos[i]=(x,y);x+=w;alt=max(alt,h)
        H=y+alt;im=np.zeros((H,L,3),'uint8')
        for i,(a,c) in pos.items():h,w=s.tx[i].shape[:2];im[c:c+h,a:a+w]=s.tx[i]
        uv=np.array([(np.asarray(s.uv[i])+pos[k[i]])/(L,H) for i in ok]);return q[ok],uv,n[ok]/l[ok][:,None],im,int(b[ok].sum())
# ---------- prévia, com a luz do jogo ----------
@numba.njit(cache=True)
def _ras(P,uv,L,tx,W,H):
    im=np.zeros((H,W,4));zb=np.full((H,W),-1e9);th,tw=tx.shape[:2]
    for i in range(len(P)):
        for a,b,c in((0,1,2),(0,2,3)):
            x0,y0,z0=P[i,a];x1,y1,z1=P[i,b];x2,y2,z2=P[i,c];D=(y1-y2)*(x0-x2)+(x2-x1)*(y0-y2)
            if abs(D)<1e-9:continue
            for y in range(max(0,int(min(y0,y1,y2))),min(H,int(max(y0,y1,y2))+2)):
                for x in range(max(0,int(min(x0,x1,x2))),min(W,int(max(x0,x1,x2))+2)):
                    u=((y1-y2)*(x+.5-x2)+(x2-x1)*(y+.5-y2))/D;v=((y2-y0)*(x+.5-x2)+(x0-x2)*(y+.5-y2))/D;w=1-u-v
                    if u<-1e-4 or v<-1e-4 or w<-1e-4:continue
                    z=u*z0+v*z1+w*z2
                    if z<=zb[y,x]:continue
                    zb[y,x]=z;s=u*uv[i,a,0]+v*uv[i,b,0]+w*uv[i,c,0];t=u*uv[i,a,1]+v*uv[i,b,1]+w*uv[i,c,1];m=min(tw-1,max(0,int(s*tw)));n=min(th-1,max(0,int(t*th)))
                    for k in range(3):im[y,x,k]=min(255.,tx[n,m,k]*L[i])
                    im[y,x,3]=255
    return im
def desenha(pr,S=(300,900),giro=0,sobe=0,rola=0,escala=None,centro=None,ss=3,noite=1.):
    from PIL import Image
    q,uv,n,tx,ac=pr;W,H=S[0]*ss,S[1]*ss;a,b,d=radians(rola),radians(giro),radians(sobe);M=np.array([[cos(a),-sin(a),0],[sin(a),cos(a),0],[0,0,1]])@np.array([[1,0,0],[0,cos(d),-sin(d)],[0,sin(d),cos(d)]])@np.array([[cos(b),0,sin(b)],[0,1,0],[-sin(b),0,cos(b)]])
    P=q@M.T;N=n@M.T;lo,hi=P.reshape(-1,3).min(0),P.reshape(-1,3).max(0)
    if escala is None:escala=min((S[0]-6)/(hi[0]-lo[0]),(S[1]-6)/(hi[1]-lo[1]))
    c=(lo+hi)/2 if centro is None else np.array([*centro,0]);P=(P-c)*escala*ss*[1,-1,1]+[W/2,H/2,0];N=np.where((N[:,2]<0)[:,None],-N,N);L=np.minimum(1,.5+.38*np.maximum(0,N@np.array([-.16,.8,.57]))+.38*np.maximum(0,N@np.array([.6,.55,.58])))*1.06*noite;L[:ac]=1.
    im=_ras(P,uv,L,tx.astype(float),W,H);im[...,:3]*=im[...,3:]/255;im=im.reshape(S[1],ss,S[0],ss,4).mean((1,3));im[...,:3]/=np.maximum(im[...,3:]/255,1e-6);return Image.fromarray(np.clip(im,0,255).astype('uint8'))
