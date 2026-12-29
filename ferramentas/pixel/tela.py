# 6.8: motor das armas em pixel. Cada arma é um desenho na diagonal, em camadas; a malha 3D e o ícone saem dele.
# S corre pelo eixo da arma (do cabo à ponta) e U atravessa: U>0 é o lado do fio. Uma unidade = um passo na diagonal.
import struct,random
import numpy as np
from math import *
from PIL import Image
hx=lambda s:np.array([int(s[i:i+2],16) for i in(0,2,4)],float)
R=lambda s:np.array([hx(x) for x in s.split()])
ALT={1:.20,2:.36,3:.50,4:.66,5:.84,6:1.02,7:1.25} # meia espessura de cada camada
def viz(m):
    p=np.pad(m,1);return p[:-2,1:-1]|p[2:,1:-1]|p[1:-1,:-2]|p[1:-1,2:]
class Tela:
    def __init__(t,N=64,reta=False):
        N+=2;t.N=N;t.reta=reta;j,i=np.mgrid[0:N,0:N].astype(float)-1;t.i,t.j=i,j # um pixel de folga em volta
        t.S,t.U=(j,i-(N-3)/2) if reta else((i+j)/2,(i-j)/2)
        t.cor=np.zeros((N,N,3));t.alt=np.zeros((N,N),int);t.luz=np.zeros((N,N),bool)
    def poly(t,P):
        """dentro do polígono [(s,u)...] em pelo menos metade do pixel"""
        P=np.array(P,float);q=np.zeros((t.N,t.N));D=(-.3,0,.3)
        for a in D:
            for b in D:
                s,u=(t.S+b,t.U+a) if t.reta else(t.S+(a+b)/2,t.U+(a-b)/2);d=np.zeros(s.shape,bool)
                for (s0,u0),(s1,u1) in zip(P,np.roll(P,-1,0)):
                    if s0!=s1:d^=((s0>s)!=(s1>s))&(u<(u1-u0)*(s-s0)/(s1-s0)+u0)
                q+=d
        return q>=4.5
    def risco(t,P,w=.5):
        """linha quebrada com espessura (número ou função de 0..1)"""
        P=np.array(P,float);m=np.zeros((t.N,t.N),bool);n=len(P)-1
        for k in range(n):
            a,b=P[k],P[k+1];d=b-a;l=max(1e-9,d@d);h=np.clip(((t.S-a[0])*d[0]+(t.U-a[1])*d[1])/l,0,1)
            g=w((k+h)/n) if callable(w) else w;m|=np.hypot(t.S-a[0]-h*d[0],t.U-a[1]-h*d[1])<=g
        return m
    def disco(t,s,u,r,k=1):return ((t.S-s)**2+((t.U-u)*k)**2)<=r*r
    def separa(t,m,forca=.38):
        """linha escura onde a peça nova encosta no que já existe"""
        b=viz(m)&~m&(t.alt>0);t.cor[b]=t.cor[b]*forca;t.luz[b]=False
    def por(t,m,cor,alt,luz=False,sep=True):
        if sep:t.separa(m)
        t.cor[m]=cor[m] if cor.ndim==3 else cor;t.alt[m]=alt[m] if isinstance(alt,np.ndarray) else alt;t.luz[m]=luz
    def relevo(t,m,r,alt=5,sep=True,meio=2.6):
        """peça maciça: luz de cima à esquerda, sombra embaixo à direita"""
        p=np.pad(m,1);cima=~p[2:,1:-1];esq=~p[1:-1,:-2];baixo=~p[:-2,1:-1];dir_=~p[1:-1,2:];n=len(r)-1
        v=np.full(m.shape,meio)+np.where((t.i-t.j)%7<1,.6,0);v=np.where(cima|esq,meio+1.4,v);v=np.where(baixo|dir_,meio-1.4,v);v=np.where(cima&esq,n,v)
        t.por(m,r[np.clip(np.rint(v),0,n).astype(int)],alt,sep=sep)
    def gema(t,s,u,g,k=1.5,alt=6,mold=None):
        d=abs(t.S-s)+abs(t.U-u)
        if mold is not None:t.relevo(d<=k+1.05,mold,alt-1)
        m=d<=k;v=np.where((t.U-u)-(t.S-s)*.6<-k*.35,2,np.where((t.U-u)-(t.S-s)*.4>k*.4,0,1));t.por(m,g[v],alt,True)
    def brilha(t,m,c,so=True):
        if so:m=m&(t.alt>0)
        t.cor[m]=c[m] if np.ndim(c)==3 else c;t.luz[m]=True
    def contorno(t,tinta=.17):
        m=t.alt>0;b=viz(m)&~m;p=np.pad(t.cor,((1,1),(1,1),(0,0)));q=np.pad(m,1);s=np.zeros_like(t.cor);n=np.zeros(m.shape)
        for a,c in((0,1),(2,1),(1,0),(1,2)):
            f=q[a:a+t.N,c:c+t.N];s+=p[a:a+t.N,c:c+t.N]*f[...,None];n+=f
        t.cor[b]=(s[b]/n[b][:,None])*tinta+hx('0b0a12')*.8;t.alt[b]=1
    # ---------- saída ----------
    def imagem(t):
        o=np.zeros((t.N,t.N,4),'uint8');o[...,:3]=np.clip(t.cor,8,255);o[...,3]=(t.alt>0)*255;o[t.alt==0]=0;return Image.fromarray(o[::-1])
    def icone(t,tam=None,brilhos=0,semente=0):
        """o próprio desenho, no meio do quadro"""
        im=t.imagem();im=im.crop(im.getbbox());assert not tam or max(im.size)<=tam,('ícone grande',im.size,tam);tam=tam or next(k for k in(32,48,64,80,96) if max(im.size)<=k);o=Image.new('RGBA',(tam,tam));o.paste(im,((tam-im.width)//2,(tam-im.height)//2));q=o.load();c=o.copy().load();r=random.Random(semente);n=v=0
        while n<brilhos and v<500:
            v+=1;x,y=r.randrange(3,tam-3),r.randrange(3,tam-3)
            if any(c[x+a,y+b][3] for a in range(-2,3) for b in range(-2,3)):continue
            n+=1
            for a,b in((1,0),(-1,0),(0,1),(0,-1)):q[x+a,y+b]=(255,226,140,255)
            q[x,y]=(255,250,215,255)
        return o
    def malha(t,px,ponha,costas=None):
        """quads [4*(x,y,z,u,v)+normal]; ponha(x,y,z) leva do desenho para o item. u+2 marca o que brilha no escuro."""
        N=t.N;H=t.alt;Z=lambda a:ALT[int(a)];Q=[];feito=np.zeros((N,N),bool);chave=H*2+t.luz
        def q(v,uv,lz):
            v=[np.array(ponha(*p),float) for p in v];n=np.cross(v[1]-v[0],v[2]-v[0]);n/=np.linalg.norm(n) or 1
            Q.append([k for p,(a,b) in zip(v,uv) for k in(*p,a/N+2*lz,1-b/N)]+list(n))
        for j in range(N):
            for i in range(N):
                if not H[j,i] or feito[j,i]:continue
                a=chave[j,i];i1=i;j1=j
                while i1+1<N and chave[j,i1+1]==a and not feito[j,i1+1]:i1+=1
                while j1+1<N and (chave[j1+1,i:i1+1]==a).all() and not feito[j1+1,i:i1+1].any():j1+=1
                feito[j:j1+1,i:i1+1]=1;x0,x1,y0,y1,z,lz=i*px,(i1+1)*px,j*px,(j1+1)*px,Z(H[j,i]),int(t.luz[j,i]);b=-z if costas is None else -costas
                T=[(i,j1+1),(i,j),(i1+1,j),(i1+1,j1+1)];q([(x0,y1,z),(x0,y0,z),(x1,y0,z),(x1,y1,z)],T,lz);q([(x1,y1,b),(x1,y0,b),(x0,y0,b),(x0,y1,b)],[T[3],T[2],T[1],T[0]],lz)
        def lados(dj,di):
            P=np.pad(H,1);V=P[1+dj:1+dj+N,1+di:1+di+N];ao=dj==0 # ao longo de j quando o vizinho é lateral
            for a in range(N):
                k=0
                while k<N:
                    c=(k,a) if ao else(a,k);h,v,lz=int(H[c]),int(V[c]),int(t.luz[c])
                    if not h or v>=h:k+=1;continue
                    f=k
                    while f+1<N:
                        d=(f+1,a) if ao else(a,f+1)
                        if (int(H[d]),int(V[d]),int(t.luz[d]))!=(h,v,lz):break
                        f+=1
                    z1,z0=Z(h),(Z(v) if v else None);fx=[(-z1 if costas is None else -costas,z1)] if not v else [(z0,z1)]+([(-z1,-z0)] if costas is None else [])
                    for A,B in fx:
                        if ao:
                            x=(a+(di>0))*px;y0,y1=k*px,(f+1)*px;p=[(x,y1,B),(x,y0,B),(x,y0,A),(x,y1,A)];uv=[(a+.5,f+1),(a+.5,k),(a+.5,k),(a+.5,f+1)]
                            if di<0:p=p[::-1];uv=uv[::-1]
                        else:
                            y=(a+(dj>0))*px;x0,x1=k*px,(f+1)*px;p=[(x0,y,A),(x0,y,B),(x1,y,B),(x1,y,A)];uv=[(k,a+.5),(k,a+.5),(f+1,a+.5),(f+1,a+.5)]
                            if dj<0:p=p[::-1];uv=uv[::-1]
                        q(p,uv,lz)
                    k=f+1
        lados(0,1);lados(0,-1);lados(1,0);lados(-1,0);return Q
def grava(p,Q):
    b=bytearray(struct.pack('>ii',-1,len(Q)))
    for q in Q:
        for k in range(4):b+=struct.pack('>5h',*(round(q[k*5+i]*800) for i in range(3)),round(q[k*5+3]*8192),round(q[k*5+4]*8192))
        b+=struct.pack('>3b',*(round(n*127) for n in q[20:]))
    open(p,'wb').write(b)
