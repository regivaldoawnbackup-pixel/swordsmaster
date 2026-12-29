# Oficina de armas realistas: malha de facetas com textura própria, pintada aqui mesmo (aço dobrado, metal polido, couro, osso).
# x = largura, y = comprimento, z = espessura. Cada faceta tem um retalho de textura; frente e costas dividem o mesmo.
import numpy as np
from math import *
def hx(s):return np.array([int(s[i:i+2],16) for i in(0,2,4)],float) if isinstance(s,str) else np.asarray(s,float)
def rampa(r,t):
    r=[hx(c) if isinstance(c,str) else c for c in r];t=min(max(t,0),1)*(len(r)-1);i=min(int(t),len(r)-2);return r[i]+(r[i+1]-r[i])*(t-i)
def mistura(a,b,k):return [hx(x)*(1-k)+hx(y)*k for x,y in zip(a,b)]
def rampaV(r,k):
    R=np.array([hx(c) for c in r]);x=np.clip(k,0,1)*(len(R)-1);i=np.minimum(x.astype(int),len(R)-2);f=(x-i)[...,None];return R[i]*(1-f)+R[i+1]*f
def _h(i,j):n=np.sin(i*127.1+j*311.7)*43758.5453;return n-np.floor(n)
def ruido(x,y):
    """ruído suave, de 0 a 1"""
    i,j=np.floor(x),np.floor(y);f,g=x-i,y-j;f=f*f*(3-2*f);g=g*g*(3-2*g);return (_h(i,j)*(1-f)+_h(i+1,j)*f)*(1-g)+(_h(i,j+1)*(1-f)+_h(i+1,j+1)*f)*g
def polido(k):
    """o metal não clareia aos poucos: tem uma faixa escura e um brilho estreito"""
    return .06+.62*k+.42*np.exp(-((k-.86)/.075)**2)-.20*np.exp(-((k-.60)/.09)**2)+.10*np.exp(-((k-.22)/.08)**2)
PX=3.0 # pixels de textura por unidade
LUZ=np.array([-.55,.45,.7]);LUZ/=np.linalg.norm(LUZ)
class Peca:
    fz=1.0 # espessura da lâmina: com volume, para se ver que é 3D também de lado
    def __init__(s):s.q=[];s.c=[];s.r=[]
    def quad(s,a,b,c,d,cor):s.quadT(a,b,c,d,np.asarray(cor,float).reshape(1,1,3))
    def quadT(s,a,b,c,d,tex,vira=False,k=None):
        """tex: linhas de a para d, colunas de a para b; k repete um retalho já feito, espelhado"""
        s.q.append([a,b,c,d])
        if k is None:s.r.append(tex);k=len(s.r)-1
        s.c.append((k,vira));return k
    def _malha(s,a,b,c,d):
        w=int(min(8,max(1,round(max(np.linalg.norm(b-a),np.linalg.norm(c-d))*PX))));h=int(min(10,max(1,round(max(np.linalg.norm(d-a),np.linalg.norm(c-b))*PX))))
        v,u=np.meshgrid((np.arange(h)+.5)/h,(np.arange(w)+.5)/w,indexing='ij');return u,v
    def face(s,a,b,c,d,r,mais=0,fora=None,ns=None,mat='metal'):
        """retalho pintado: sombra pela direção (suave quando ns traz a normal de cada canto) e o grão do material"""
        a,b,c,d=(np.asarray(v,float) for v in(a,b,c,d));n=np.cross(c-a,d-b);l=np.linalg.norm(n)
        if l<1e-9:return
        n/=l
        if fora is not None and n@fora<0:n=-n
        sh=lambda m:.5+.5*(m[0]*LUZ[0]+m[1]*LUZ[1]+abs(m[2])*LUZ[2]);K=[sh(n)]*4 if ns is None else [sh(m/(np.linalg.norm(m)+1e-9)) for m in ns]
        u,v=s._malha(a,b,c,d);bl=lambda A,B,C,D:(A*(1-u)+B*u)*(1-v)+(D*(1-u)+C*u)*v;k=bl(*K);X,Y,Z=(bl(*[q[i] for q in(a,b,c,d)]) for i in range(3));g=np.arctan2(Z,X)
        if mat=='metal':k=polido(k)+.09*(ruido(X*1.7+Z*2.3,Y*1.7)-.5)+.045*(ruido(X*7+Z*5,Y*1.1)-.5)-.10*(ruido(X*.8+9,Y*.8+Z)<.30)
        elif mat=='couro':k=k*.8+.05+.26*(ruido(g*5,Y*3.1)-.5)+.16*(ruido(g*11,Y*7)-.5)
        elif mat=='same':m=(np.sin(g*9+np.floor(Y*1.6)%2*1.57)*np.sin(Y*1.6*pi*2));k=.30+k*.55+.16*m+.08*(ruido(g*9,Y*6)-.5)
        elif mat=='fita':k=k*.72+.12+.13*np.sin(Y*9+g*5)+.10*(ruido(g*8,Y*8)-.5)
        elif mat=='osso':k=k*.9+.10+.20*(ruido(X*3.2+Z*2,Y*.7)-.5)-.10*(ruido(X*6,Y*2.2)<.22)
        else:k=k*.95
        s.quadT(a,b,c,d,rampaV(r,k+mais))
    def lamina(s,ts,centro,perfil,cor,dorso=None,dobra=(1,2),macio=(),tinta=None,forca=.17,semente=0.):
        """perfil(t): pontos da frente, da esquerda para a direita, (deslocamento, altura); cor(i,t): faixa i.
        dobra: faixas com o desenho do aço dobrado; macio: divisas entre faixas em que uma cor escorre para a outra"""
        A=[];U=[]
        for t in ts:
            p=np.array(centro(t));e=1e-3;d=np.array(centro(min(1,t+e)))-np.array(centro(max(0,t-e)));d/=np.linalg.norm(d);n=np.array([d[1],-d[0]]);f=perfil(t)
            A.append([(p[0]+n[0]*u,p[1]+n[1]*u,z*s.fz) for u,z in f]);U.append([u for u,z in f])
        A=np.array(A);U=np.array(U);B=A*[1,1,-1];Y=np.concatenate([[0],np.cumsum(np.linalg.norm(np.diff(A[:,A.shape[1]//2,:2],axis=0),axis=1))]);nf=A.shape[1]-1;larg=np.abs(np.diff(U,axis=1)).max(0)
        for j in range(len(ts)-1):
            h=max(1,int(round((Y[j+1]-Y[j])*PX)));f=(np.arange(h)+.5)/h;T=ts[j]+(ts[j+1]-ts[j])*f;C=np.array([[cor(i,t) for i in range(nf)] for t in T])
            for i in range(nf):
                w=max(1,int(round(larg[i]*PX*1.35)));g=(np.arange(w)+.5)/w;F_,G=np.meshgrid(f,g,indexing='ij');u=(U[j,i]*(1-G)+U[j,i+1]*G)*(1-F_)+(U[j+1,i]*(1-G)+U[j+1,i+1]*G)*F_;y=Y[j]+(Y[j+1]-Y[j])*F_+semente
                c=np.repeat(C[:,i:i+1],w,1)
                if i in macio and i:q=np.clip(1-G*2,0,1)[...,None]*.5;c=c*(1-q)+C[:,i-1:i]*q
                if i+1 in macio and i+1<nf:q=np.clip(G*2-1,0,1)[...,None]*.5;c=c*(1-q)+C[:,i+1:i+2]*q
                risco=ruido(u*7+3,y*.35)-.5
                if i in dobra: # as camadas do aço dobrado, como os anéis de uma madeira
                    v=u*1.5+.8*np.sin(y*.31)+.5*np.sin(y*.83+u*1.6)+1.9*ruido(u*.7+5,y*.24)+.5*ruido(u*2.1,y*.7);b=.5-.5*np.sin(v*6.2);b=(b**1.6)[...,None];c=c*(1-forca*b)
                    if tinta is not None:c=c*(1-forca*.8*b)+np.asarray(tinta)*forca*.8*b
                    c=c*(1+.10*risco[...,None])
                else:c=c*(1+.13*risco[...,None]+.05*(ruido(u*3,y*2.4)-.5)[...,None])
                c=c*1.05*(1-.38*np.exp(-(y-semente)/1.7))[...,None] # sombra junto da guarda
                k=s.quadT(A[j,i],A[j,i+1],A[j+1,i+1],A[j+1,i],c);s.quadT(B[j,i+1],B[j,i],B[j+1,i],B[j+1,i+1],None,True,k)
            for i,k in((0,1),(-1,-1)):
                if A[j,i,2]>1e-6 or A[j+1,i,2]>1e-6:s.quadT(A[j,i],A[j+1,i],B[j+1,i],B[j,i],np.asarray(dorso((ts[j]+ts[j+1])/2) if dorso else C[len(C)//2,0]).reshape(1,1,3))
        return A
    def tubo(s,cam,raio,r,lados=6,chato=1,mais=0,cor=None,mat='metal'):
        """segue um caminho; raio(t) pode acabar em ponta"""
        cam=np.array(cam,float);n=len(cam);R=[]
        for i in range(n):
            T=cam[min(i+1,n-1)]-cam[max(i-1,0)];T/=np.linalg.norm(T)+1e-9;ref=np.array([0,0,1.]) if abs(T[2])<.85 else np.array([1.,0,0])
            N=np.cross(T,ref);N/=np.linalg.norm(N);B=np.cross(N,T);t=i/(n-1);a=raio(t) if callable(raio) else raio
            R.append([cam[i]+a*(cos(g)*N+sin(g)*B*chato) for g in np.linspace(0,2*pi,lados,endpoint=False)+pi/lados])
        for i in range(n-1):
            for k in range(lados):
                j=(k+1)%lados;m=(R[i][k]+R[i][j]+R[i+1][k]+R[i+1][j])/4-(cam[i]+cam[i+1])/2
                if cor is not None:s.quad(R[i][k],R[i][j],R[i+1][j],R[i+1][k],cor)
                else:s.face(R[i][k],R[i][j],R[i+1][j],R[i+1][k],r,mais(( i+.5)/(n-1)) if callable(mais) else mais,m,[R[i][k]-cam[i],R[i][j]-cam[i],R[i+1][j]-cam[i+1],R[i+1][k]-cam[i+1]],mat)
        for i,sg in((0,-1),(n-1,1)):
            T=(cam[1]-cam[0])*-1 if i==0 else cam[-1]-cam[-2]
            for k in range(0,lados,2):
                a,b,c=R[i][k],R[i][(k+1)%lados],R[i][(k+2)%lados]
                if cor is not None:s.quad(cam[i],a,b,c,cor)
                else:s.face(cam[i],a,b,c,r,mais(i/(n-1)) if callable(mais) else mais,T,None,mat)
    def torno(s,pts,r,lados=10,x0=0,chato=1,mais=0,gira=0,mat='metal'):
        """peça torneada em volta do eixo: pts = (y, raio)"""
        an=np.linspace(0,2*pi,lados,endpoint=False)+pi/lados+gira;R=[[np.array([x0+a*cos(g),y,a*sin(g)*chato]) for g in an] for y,a in pts]
        for i in range(len(pts)-1):
            for k in range(lados):
                j=(k+1)%lados;m=np.array([cos((an[k]+an[k-lados+1 if k<lados-1 else 0])/2) if k<lados-1 else cos(an[k]+pi/lados),0,sin(an[k]+pi/lados)])
                inc=(pts[i][1]-pts[i+1][1])/max(abs(pts[i+1][0]-pts[i][0]),.05);inc=max(-2.5,min(2.5,inc));N=lambda q:np.array([cos(an[q]),inc,sin(an[q])]);s.face(R[i][k],R[i][j],R[i+1][j],R[i+1][k],r,mais,m,[N(k),N(j),N(j),N(k)],mat)
        for i,T in((0,np.array([0,-1.,0])),(-1,np.array([0,1.,0]))):
            if pts[i][1]>1e-3:
                c=np.array([x0,pts[i][0],0.])
                for k in range(0,lados,2):s.face(c,R[i][k],R[i][(k+1)%lados],R[i][(k+2)%lados],r,mais,T,None,mat)
    def chapa(s,fora,dentro,h,r,chanfro=.35,mais=0,plano='xy',y0=0,mat='metal'):
        """placa com furo (dentro tem o mesmo número de pontos) ou cheia (dentro = centro). plano 'xz': deitada, como uma tsuba"""
        F_=np.array(fora,float);n=len(F_);D=np.array(dentro,float) if np.ndim(dentro)>1 else np.repeat([dentro],n,0).astype(float);furo=np.ndim(dentro)>1
        G=F_+(D-F_)/np.maximum(np.linalg.norm(D-F_,axis=1),1e-6)[:,None]*chanfro
        v=(lambda p,z:np.array([p[0],p[1],z])) if plano=='xy' else (lambda p,z:np.array([p[0],y0+z,p[1]]))
        for k in range(n):
            j=(k+1)%n;m=v((F_[k]+F_[j]-D[k]-D[j])/2,0)-v((0,0),0)
            s.face(v(F_[k],h-chanfro*.7),v(F_[j],h-chanfro*.7),v(F_[j],-h+chanfro*.7),v(F_[k],-h+chanfro*.7),r,mais,m)
            for g in(1,-1):
                up=v((0,0),g)-v((0,0),0)
                s.face(v(F_[k],g*(h-chanfro*.7)),v(F_[j],g*(h-chanfro*.7)),v(G[j],g*h),v(G[k],g*h),r,mais+.12,up+m*.3,None,mat)
                s.face(v(G[k],g*h),v(G[j],g*h),v(D[j],g*h),v(D[k],g*h),r,mais-.06,up,None,mat)
            if furo:s.face(v(D[k],h),v(D[j],h),v(D[j],-h),v(D[k],-h),r,mais-.25,-m)
    def gema(s,x,y,r,cores,alto=1.3,z=0,fundo=1,lados=8):
        """pedra lapidada: mesa, coroa e ponta, dos dois lados"""
        for g in(1,-1):
            an=np.linspace(0,2*pi,lados,endpoint=False)+pi/lados;P=[np.array([x+r*cos(a),y+r*alto*sin(a),g*z]) for a in an];Q=[np.array([x+.5*r*cos(a),y+.5*r*alto*sin(a),g*(z+r*.55*fundo)]) for a in an]
            for k in range(lados):
                j=(k+1)%lados;a=an[k]+pi/lados;l=.5+.5*(cos(a)*-.7+sin(a)*.7);s.quad(P[k],P[j],Q[j],Q[k],rampa(cores,.12+l*.7))
            for k in range(0,lados,2):s.quad(np.array([x,y,g*(z+r*.55*fundo)]),Q[k],Q[(k+1)%lados],Q[(k+2)%lados],rampa(cores,.62 if k else .98))
    def cristal(s,p,q,r,cores,lados=6,meio=.35):
        """cristal de duas pontas entre p e q"""
        p,q=np.array(p,float),np.array(q,float);T=q-p;L=np.linalg.norm(T);T/=L;ref=np.array([0,0,1.]);N=np.cross(T,ref);N/=np.linalg.norm(N);B=np.cross(N,T);m=p+(q-p)*meio
        R=[m+r*(cos(a)*N+sin(a)*B) for a in np.linspace(0,2*pi,lados,endpoint=False)]
        for k in range(lados):
            j=(k+1)%lados;n=(R[k]+R[j])/2-m;n/=np.linalg.norm(n);l=.5+.5*(n@LUZ)
            s.quad(p,p,R[k],R[j],rampa(cores,l*.75));s.quad(R[k],R[j],q,q,rampa(cores,.15+l*.85))
    def faixa(s,cam,larg,cor,z,fz=None):
        """traço colado na lâmina, dos dois lados: z(x,y) é a altura da superfície"""
        fz=fz or s.fz
        cam=np.array(cam,float);n=len(cam);E=[]
        for i in range(n):
            T=cam[min(i+1,n-1)]-cam[max(i-1,0)];T/=np.linalg.norm(T)+1e-9;N=np.array([-T[1],T[0]]);l=larg(i/(n-1)) if callable(larg) else larg;E.append((cam[i]+N*l,cam[i]-N*l))
        for i in range(n-1):
            c=cor(i/(n-1)) if callable(cor) else cor
            for g in(1,-1):s.quad(*[np.array([p[0],p[1],g*fz*(z(p[0],p[1]) if callable(z) else z)]) for p in(E[i][0],E[i][1],E[i+1][1],E[i+1][0])],c)
    def pronto(s):
        """devolve os quadriláteros, a posição na textura, as normais e a textura"""
        q=np.array(s.q,float);n=np.cross(q[:,2]-q[:,0],q[:,3]-q[:,1]);l=np.linalg.norm(n,axis=1);ok=l>1e-7;L=192;pos={};usa={};x=y=alt=0
        cores={} # retalhos de uma cor só dividem o mesmo pixel
        for i in np.flatnonzero(ok):usa[s.c[i][0]]=1
        for k in sorted(usa,key=lambda k:(-s.r[k].shape[0],-s.r[k].shape[1])):
            t=s.r[k]=np.clip(s.r[k],0,255);h,w=t.shape[:2];c=tuple(t[0,0].round().astype(int)) if h==w==1 else None
            if c in cores:pos[k]=pos[cores[c]];continue
            if x+w>L:x=0;y+=alt;alt=0
            pos[k]=(x,y);x+=w;alt=max(alt,h)
            if c:cores[c]=k
        H=y+alt;im=np.zeros((H,L,4),'uint8')
        for k,(a,b) in pos.items():t=s.r[k];im[b:b+t.shape[0],a:a+t.shape[1],:3]=t.round();im[b:b+t.shape[0],a:a+t.shape[1],3]=255
        uv=np.zeros((len(q),4,2));e=.06
        for i in np.flatnonzero(ok):
            k,vira=s.c[i];a,b=pos[k];h,w=s.r[k].shape[:2];u0,u1,v0,v1=(a+e)/L,(a+w-e)/L,(b+e)/H,(b+h-e)/H
            if vira:u0,u1=u1,u0
            uv[i]=[(u0,v0),(u1,v0),(u1,v1),(u0,v1)]
        return q[ok],uv[ok],n[ok]/l[ok][:,None],im
def bez(*p,n=14):
    p=np.array(p,float);o=[]
    for t in np.linspace(0,1,n):
        q=p.copy()
        while len(q)>1:q=q[:-1]*(1-t)+q[1:]*t
        o.append(q[0])
    return np.array(o)
def espelho(c):return np.array(c)*([-1]+[1]*(np.shape(c)[1]-1))
# ---------- prévia com a luz do jogo ----------
def desenha(q,uv,n,tex,S=(500,900),giro=24,sobe=0,rola=0,escala=6.5,centro=(0,60),ss=2):
    W,H=S[0]*ss,S[1]*ss;a,b,d=radians(rola),radians(giro),radians(sobe);e=escala*ss;tH,tW=tex.shape[:2];tx=tex[...,:3].astype(float)
    M=np.array([[cos(a),-sin(a),0],[sin(a),cos(a),0],[0,0,1]])@np.array([[1,0,0],[0,cos(d),-sin(d)],[0,sin(d),cos(d)]])@np.array([[cos(b),0,sin(b)],[0,1,0],[-sin(b),0,cos(b)]])
    P=(q-[centro[0],centro[1],0])@M.T;N=n@M.T;X=P[...,0]*e+W/2;Y=H/2-P[...,1]*e;Z=P[...,2];im=np.zeros((H,W,4));zb=np.full((H,W),-1e9)
    N=np.where((N[:,2]<0)[:,None],-N,N);l1=np.array([-.16,.8,.57]);l2=np.array([.6,.55,.58]);L=np.minimum(1,.5+.38*np.maximum(0,N@l1)+.38*np.maximum(0,N@l2))*1.08
    for i in range(len(q)):
        for tr in((0,1,2),(0,2,3)):
            x,y,z=X[i,tr],Y[i,tr],Z[i,tr];x0,x1=int(max(0,x.min()//1)),int(min(W,x.max()//1+2));y0,y1=int(max(0,y.min()//1)),int(min(H,y.max()//1+2))
            if x0>=x1 or y0>=y1:continue
            D=(y[1]-y[2])*(x[0]-x[2])+(x[2]-x[1])*(y[0]-y[2])
            if abs(D)<1e-9:continue
            gy,gx=np.mgrid[y0:y1,x0:x1]+.5;u=((y[1]-y[2])*(gx-x[2])+(x[2]-x[1])*(gy-y[2]))/D;v=((y[2]-y[0])*(gx-x[2])+(x[0]-x[2])*(gy-y[2]))/D;w=1-u-v
            k=(u>=-1e-4)&(v>=-1e-4)&(w>=-1e-4);zz=u*z[0]+v*z[1]+w*z[2];k&=zz>zb[y0:y1,x0:x1]
            if not k.any():continue
            f=uv[i][list(tr)];U=u*f[0,0]+v*f[1,0]+w*f[2,0];V_=u*f[0,1]+v*f[1,1]+w*f[2,1];c=np.clip(tx[np.clip((V_[k]*tH).astype(int),0,tH-1),np.clip((U[k]*tW).astype(int),0,tW-1)]*L[i],0,255)
            im[y0:y1,x0:x1][k]=np.concatenate([c,np.full((len(c),1),255.)],1);zb[y0:y1,x0:x1][k]=zz[k]
    a=im[...,3:]/255;im[...,:3]*=a;im=im.reshape(S[1],ss,S[0],ss,4).mean((1,3));im[...,:3]/=np.maximum(im[...,3:]/255,1e-6)
    from PIL import Image
    return Image.fromarray(np.clip(im,0,255).astype('uint8'))
