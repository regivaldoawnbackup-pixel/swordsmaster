# Forja de espadas em cubinhos: cada espada é esculpida em camadas, com contorno, guarda e cabo próprios
import numpy as np
from PIL import Image,ImageDraw
from scipy import ndimage as nd
K=1.;W,H,D=77,99,15;CX,CZ=38,7
def hx(s):return tuple(int(s[i:i+2],16) for i in(0,2,4))
class Peca:
    def __init__(s):s.v=np.zeros((W,H,D),int);s.cor=[None]
    def tinta(s,c):
        c=hx(c) if isinstance(c,str) else c
        if c not in s.cor:s.cor.append(c)
        return s.cor.index(c)
    def por(s,x,y,z,c):
        # detalhe solto: segue a escala do desenho
        s._por(CX+int(round((x-CX)*K)),int(y*K),CZ+int(round((z-CZ)*K)),c)
    def _por(s,x,y,z,c,vago=False):
        if 0<=x<W and 0<=y<H and 0<=z<D and not(vago and s.v[x,y].any()):s.v[x,y,z]=s.tinta(c)
def forma(*pol,fura=()):
    k=8;im=Image.new('L',(W*k,H*k));d=ImageDraw.Draw(im)
    for q in pol:d.polygon([((x*K+CX+.5)*k,y*K*k) for x,y in q],fill=255)
    for q in fura:d.polygon([((x*K+CX+.5)*k,y*K*k) for x,y in q],fill=0)
    a=np.asarray(im.resize((W,H),Image.BOX));return a.T>120
def esp(q):return [(-x,y) for x,y in q]
def esculpe(p,m,perfil,rampa,luz=(-.75,.65),base=None,textura=None,vinco=0,z0=0):
    """perfil: meia espessura por distância da borda; rampa: do escuro ao claro; a luz escolhe o tom de cada faceta"""
    d=nd.distance_transform_edt(np.pad(m,1))[1:-1,1:-1];s=nd.gaussian_filter(d,1.1);gx,gy=np.gradient(s);n=np.hypot(gx,gy)+1e-6;L=(-(gx*luz[0]+gy*luz[1])/n)
    r=[hx(c) for c in rampa];N=len(r);b=(N-1)/2 if base is None else base
    for x,y in zip(*np.nonzero(m)):
        k=min(int(np.ceil(d[x,y]/K-.01))-1,len(perfil)-1);h=int(round(perfil[max(k,0)]*(K if K<1 else 1)+(.15 if K<1 else 0)))
        plano=n[x,y]<.35
        t=b+(0 if plano else L[x,y]*(N-1)*.42)
        if d[x,y]<=1.01:t+=.9 if L[x,y]>-.2 else -.6
        if textura:t+=textura((x-CX)/K,y/K,d[x,y]/K)
        c=r[int(np.clip(round(t),0,N-1))]
        for z in range(-h,h+1):p._por(x,y,CZ+z0+z,c if abs(z)==h else r[int(np.clip(round(t)-1,0,N-1))])
    return d
def pinta(p,m,c,dz=0,fundo=False):
    """pinta (ou levanta dz camadas) a pele dos dois lados"""
    c=p.tinta(c)
    for x,y in zip(*np.nonzero(m)):
        z=np.nonzero(p.v[x,y])[0]
        if not len(z):continue
        a,b=z.min(),z.max()
        if dz>=0:p.v[x,y,max(a-dz,0):a+1]=c;p.v[x,y,b:min(b+dz,D-1)+1]=c
        else:
            p.v[x,y,a:a-dz]=0;p.v[x,y,b+dz+1:b+1]=0
            z=np.nonzero(p.v[x,y])[0]
            if len(z):p.v[x,y,z.min()]=c;p.v[x,y,z.max()]=c
def gema(p,x0,y0,r,rampa,alto=1.25,z=None,frente=2):
    x0,y0,r=int(round(x0*K)),int(y0*K),max(1,round(r*K));z=round((z or 0)*K+(.3 if K<1 else 0))
    R=[hx(c) for c in rampa]
    for x in range(-r,r+1):
        for y in range(-int(r*alto),int(r*alto)+1):
            q=abs(x)/r+abs(y)/(r*alto)
            if q>1.02:continue
            h=int(round((1-q)*frente))+ (z or 0)
            t=2+(1 if y>abs(x)*.4 else -1 if y<-abs(x)*.4 else 0)+(1 if x<0 else -1 if x>0 else 0)
            if x==-1 and y==1:t=len(R)-1
            c=R[int(np.clip(t,0,len(R)-1))]
            for s in(-1,1):
                for k in range(h+1):p._por(CX+x0+x,y0+y,CZ+s*k,c)
def cabo(p,y0,y1,rampa,fio,raio=1.9,passo=4,torto=lambda y:0,anel=None):
    r=[hx(c) for c in rampa];f=[hx(c) for c in fio];y0,y1,raio=int(y0*K),int(y1*K),raio*(K+1)/2 if K<1 else raio;passo=max(3,round(passo*K))
    for y in range(y0,y1):
        o=torto(y);R=raio+(.35 if abs(y-(y0+y1)/2)<(y1-y0)*.22 else 0)
        for x in range(-4,5):
            for z in range(-4,5):
                if x*x+z*z>R*R+.6:continue
                faixa=(y+x*(1 if z>=0 else -1))%passo==0
                t=1+(x<0)-(x>0)+(z!=0)*0
                p._por(CX+x+int(round(o)),y,CZ+z,(f if faixa else r)[int(np.clip(t,0,2))])
def anel(p,y,raio,rampa,alt=2,x0=0):
    r=[hx(c) for c in rampa]
    if K<1:y,raio=int(y*K),max(2,round(raio*K+.2))
    for k in range(alt):
        for x in range(-7,8):
            for z in range(-7,8):
                if max(abs(x),abs(z))<=raio and abs(x)+abs(z)<=raio*1.7:p._por(CX+x0+x,y+k,CZ+z,r[int(np.clip(len(r)//2+(x<0)-(x>0)+(k==alt-1),0,len(r)-1))])
def malha(p,esc=None):
    """junta faces iguais em retângulos; devolve quads (x,y,z,u,v), normais e a paleta"""
    n=len(p.cor);lado=int(np.ceil(np.sqrt(n)));pal=np.zeros((lado,lado,4),'uint8')
    for i,c in enumerate(p.cor):
        if c:pal[i//lado,i%lado]=(*c,255)
    Q=[];N=[];v=np.pad(p.v,1)
    for ax in range(3):
        for s in(-1,1):
            viz=np.roll(v,-s,ax);f=np.where((v>0)&(viz==0),v,0)
            o=[a for a in range(3) if a!=ax]
            for i in range(f.shape[ax]):
                g=np.take(f,i,ax).copy()
                for a in range(g.shape[0]):
                    b=0
                    while b<g.shape[1]:
                        c=g[a,b]
                        if not c:b+=1;continue
                        e=b
                        while e<g.shape[1] and g[a,e]==c:e+=1
                        k=a+1
                        while k<g.shape[0] and (g[k,b:e]==c).all():k+=1
                        g[a:k,b:e]=0;w=i+(s>0)
                        P=[(a,b),(k,b),(k,e),(a,e)];V=[]
                        for q in P:
                            t=[0,0,0];t[ax]=w;t[o[0]],t[o[1]]=q;V.append(t)
                        u=((c%lado)+.5)/lado;vv=((c//lado)+.5)/lado
                        nn=[0,0,0];nn[ax]=s
                        A=np.array(V,float)-1;cr=np.cross(A[1]-A[0],A[2]-A[0])
                        if cr[ax]*s<0:A=A[::-1]
                        Q.append([[*t,u,vv] for t in A]);N.append(nn);b=e
    return np.array(Q,float),np.array(N,float),pal
