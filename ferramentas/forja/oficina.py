# Oficina de lâminas lisas: nada de cubinhos, só facetas. x = largura, y = comprimento, z = espessura
import numpy as np
from math import *
def hx(s):return np.array([int(s[i:i+2],16) for i in(0,2,4)],float) if isinstance(s,str) else np.asarray(s,float)
def rampa(r,t):
    r=[hx(c) if isinstance(c,str) else c for c in r];t=min(max(t,0),1)*(len(r)-1);i=min(int(t),len(r)-2);return r[i]+(r[i+1]-r[i])*(t-i)
def mistura(a,b,k):return [hx(x)*(1-k)+hx(y)*k for x,y in zip(a,b)]
LUZ=np.array([-.55,.45,.7]);LUZ/=np.linalg.norm(LUZ)
class Peca:
    fz=.62 # as lâminas são finas também de lado; cabo e guarda ficam como estão
    def __init__(s):s.q=[];s.c=[]
    def quad(s,a,b,c,d,cor):s.q.append([a,b,c,d]);s.c.append(cor)
    def face(s,a,b,c,d,r,mais=0,fora=None):
        """cor da rampa conforme a direção da faceta; a luz vale para os dois lados da arma"""
        a,b,c,d=(np.asarray(v,float) for v in(a,b,c,d));n=np.cross(c-a,d-b);l=np.linalg.norm(n)
        if l<1e-9:return
        n/=l
        if fora is not None and n@fora<0:n=-n
        k=.5+.5*(n[0]*LUZ[0]+n[1]*LUZ[1]+abs(n[2])*LUZ[2]);s.quad(a,b,c,d,rampa(r,k*.95+mais-.08))
    def lamina(s,ts,centro,perfil,cor,dorso=None):
        """perfil(t): pontos da frente, da esquerda para a direita, (deslocamento, altura); cor(i,t,frente): faixa i"""
        A=[]
        for t in ts:
            p=np.array(centro(t));e=1e-3;d=np.array(centro(min(1,t+e)))-np.array(centro(max(0,t-e)));d/=np.linalg.norm(d);n=np.array([d[1],-d[0]])
            A.append([(p[0]+n[0]*u,p[1]+n[1]*u,z*s.fz) for u,z in perfil(t)])
        A=np.array(A);B=A*[1,1,-1]
        for j in range(len(ts)-1):
            t=(ts[j]+ts[j+1])/2
            for i in range(A.shape[1]-1):
                c=cor(i,t)
                s.quad(A[j,i],A[j,i+1],A[j+1,i+1],A[j+1,i],c);s.quad(B[j,i+1],B[j,i],B[j+1,i],B[j+1,i+1],c)
            for i,k in((0,1),(-1,-1)):
                if A[j,i,2]>1e-6 or A[j+1,i,2]>1e-6:s.quad(A[j,i],A[j+1,i],B[j+1,i],B[j,i],dorso(t) if dorso else cor(0,t))
        return A
    def tubo(s,cam,raio,r,lados=6,chato=1,mais=0,cor=None):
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
                else:s.face(R[i][k],R[i][j],R[i+1][j],R[i+1][k],r,mais(( i+.5)/(n-1)) if callable(mais) else mais,m)
        for i,sg in((0,-1),(n-1,1)):
            T=(cam[1]-cam[0])*-1 if i==0 else cam[-1]-cam[-2]
            for k in range(0,lados,2):
                a,b,c=R[i][k],R[i][(k+1)%lados],R[i][(k+2)%lados]
                if cor is not None:s.quad(cam[i],a,b,c,cor)
                else:s.face(cam[i],a,b,c,r,mais(i/(n-1)) if callable(mais) else mais,T)
    def torno(s,pts,r,lados=8,x0=0,chato=1,mais=0,gira=0):
        """peça torneada em volta do eixo: pts = (y, raio)"""
        an=np.linspace(0,2*pi,lados,endpoint=False)+pi/lados+gira;R=[[np.array([x0+a*cos(g),y,a*sin(g)*chato]) for g in an] for y,a in pts]
        for i in range(len(pts)-1):
            for k in range(lados):
                j=(k+1)%lados;m=np.array([cos((an[k]+an[k-lados+1 if k<lados-1 else 0])/2) if k<lados-1 else cos(an[k]+pi/lados),0,sin(an[k]+pi/lados)])
                s.face(R[i][k],R[i][j],R[i+1][j],R[i+1][k],r,mais,m)
        for i,T in((0,np.array([0,-1.,0])),(-1,np.array([0,1.,0]))):
            if pts[i][1]>1e-3:
                c=np.array([x0,pts[i][0],0.])
                for k in range(0,lados,2):s.face(c,R[i][k],R[i][(k+1)%lados],R[i][(k+2)%lados],r,mais,T)
    def chapa(s,fora,dentro,h,r,chanfro=.35,mais=0,plano='xy',y0=0):
        """placa com furo (dentro tem o mesmo número de pontos) ou cheia (dentro = centro). plano 'xz': deitada, como uma tsuba"""
        F_=np.array(fora,float);n=len(F_);D=np.array(dentro,float) if np.ndim(dentro)>1 else np.repeat([dentro],n,0).astype(float);furo=np.ndim(dentro)>1
        G=F_+(D-F_)/np.maximum(np.linalg.norm(D-F_,axis=1),1e-6)[:,None]*chanfro
        v=(lambda p,z:np.array([p[0],p[1],z])) if plano=='xy' else (lambda p,z:np.array([p[0],y0+z,p[1]]))
        for k in range(n):
            j=(k+1)%n;m=v((F_[k]+F_[j]-D[k]-D[j])/2,0)-v((0,0),0)
            s.face(v(F_[k],h-chanfro*.7),v(F_[j],h-chanfro*.7),v(F_[j],-h+chanfro*.7),v(F_[k],-h+chanfro*.7),r,mais,m)
            for g in(1,-1):
                up=v((0,0),g)-v((0,0),0)
                s.face(v(F_[k],g*(h-chanfro*.7)),v(F_[j],g*(h-chanfro*.7)),v(G[j],g*h),v(G[k],g*h),r,mais+.12,up+m*.3)
                s.face(v(G[k],g*h),v(G[j],g*h),v(D[j],g*h),v(D[k],g*h),r,mais,up)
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
        q=np.array(s.q,float);c=np.clip(np.array(s.c),0,255);n=np.cross(q[:,2]-q[:,0],q[:,3]-q[:,1]);l=np.linalg.norm(n,axis=1);k=l>1e-7;q,c,n=q[k],c[k],n[k]/l[k][:,None];return q,c.round().astype(int),n
def bez(*p,n=14):
    p=np.array(p,float);o=[]
    for t in np.linspace(0,1,n):
        q=p.copy()
        while len(q)>1:q=q[:-1]*(1-t)+q[1:]*t
        o.append(q[0])
    return np.array(o)
def espelho(c):return np.array(c)*([-1]+[1]*(np.shape(c)[1]-1))
# ---------- prévia com a luz do jogo ----------
def desenha(q,c,n,S=(500,900),giro=24,sobe=0,rola=0,escala=6.5,centro=(0,60),ss=2):
    W,H=S[0]*ss,S[1]*ss;a,b,d=radians(rola),radians(giro),radians(sobe);e=escala*ss
    M=np.array([[cos(a),-sin(a),0],[sin(a),cos(a),0],[0,0,1]])@np.array([[1,0,0],[0,cos(d),-sin(d)],[0,sin(d),cos(d)]])@np.array([[cos(b),0,sin(b)],[0,1,0],[-sin(b),0,cos(b)]])
    P=(q-[centro[0],centro[1],0])@M.T;N=n@M.T;X=P[...,0]*e+W/2;Y=H/2-P[...,1]*e;Z=P[...,2];im=np.zeros((H,W,4));zb=np.full((H,W),-1e9)
    N=np.where((N[:,2]<0)[:,None],-N,N);l1=np.array([-.16,.8,.57]);l2=np.array([.6,.55,.58]);L=np.minimum(1,.5+.38*np.maximum(0,N@l1)+.38*np.maximum(0,N@l2))
    K=np.clip(c*L[:,None]*1.08,0,255)
    for i in range(len(q)):
        for tr in((0,1,2),(0,2,3)):
            x,y,z=X[i,tr],Y[i,tr],Z[i,tr];x0,x1=int(max(0,x.min()//1)),int(min(W,x.max()//1+2));y0,y1=int(max(0,y.min()//1)),int(min(H,y.max()//1+2))
            if x0>=x1 or y0>=y1:continue
            D=(y[1]-y[2])*(x[0]-x[2])+(x[2]-x[1])*(y[0]-y[2])
            if abs(D)<1e-9:continue
            gy,gx=np.mgrid[y0:y1,x0:x1]+.5;u=((y[1]-y[2])*(gx-x[2])+(x[2]-x[1])*(gy-y[2]))/D;v=((y[2]-y[0])*(gx-x[2])+(x[0]-x[2])*(gy-y[2]))/D;w=1-u-v
            k=(u>=-1e-4)&(v>=-1e-4)&(w>=-1e-4);zz=u*z[0]+v*z[1]+w*z[2];k&=zz>zb[y0:y1,x0:x1];im[y0:y1,x0:x1][k]=(*K[i],255);zb[y0:y1,x0:x1][k]=zz[k]
    a=im[...,3:]/255;im[...,:3]*=a;im=im.reshape(S[1],ss,S[0],ss,4).mean((1,3));im[...,:3]/=np.maximum(im[...,3:]/255,1e-6)
    from PIL import Image
    return Image.fromarray(np.clip(im,0,255).astype('uint8'))
