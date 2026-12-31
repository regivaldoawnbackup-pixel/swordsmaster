# 9.1: a pele dos monstros em dobro de detalhe. Cada lado de cada cubo é repintado no material dele (pelo, pena, escama, casco, rocha, metal, pano...)
# por cima das cores que já tinha; olhos, runas, faixas e tudo que é desenho miúdo fica. Roda por último em porta.py, depois de todas as malhas.
import sys,os,struct,zlib,math
import numpy as np
from PIL import Image
AS=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../src/main/resources/assets/swordmasters/')
hx=lambda c:np.array([int(c[i:i+2],16) for i in(0,2,4)],float)
def lab(rgb):
    c=np.asarray(rgb,float)/255;c=np.where(c>.04045,((c+.055)/1.055)**2.4,c/12.92);x=c@np.array([[.4124,.2126,.0193],[.3576,.7152,.1192],[.1805,.0722,.9505]])/np.array([.9505,1,1.089]);f=np.where(x>.008856,np.cbrt(x),7.787*x+16/116)
    return np.stack([116*f[...,1]-16,500*(f[...,0]-f[...,1]),200*(f[...,1]-f[...,2])],-1)
def rgb(l):
    y=(l[...,0]+16)/116;x=y+l[...,1]/500;z=y-l[...,2]/200;f=np.stack([x,y,z],-1);f=np.where(f>.2069,f**3,(f-16/116)/7.787)*np.array([.9505,1,1.089])
    c=f@np.array([[3.2406,-.9689,.0557],[-1.5372,1.8758,-.2040],[-.4986,.0415,1.0570]]);c=np.clip(c,0,1);return np.where(c>.0031308,1.055*c**(1/2.4)-.055,12.92*c)*255
# ---------- os materiais: um campo de -1 a 1 do tamanho do lado ----------
def _rnd(r,h,w):return r.random((h,w))
def suave(a,n=1):
    for _ in range(n):p=np.pad(a,1,mode='edge');a=(p[1:-1,1:-1]*2+p[:-2,1:-1]+p[2:,1:-1]+p[1:-1,:-2]+p[1:-1,2:])/6
    return a
def telha(r,h,w,L,A,ponta=1.6,fio=.5,rac=False,desl=.5,sombra=.75,canto=0):
    """fileiras que se cobrem: a de cima faz sombra na de baixo e a beirada pega luz"""
    k=np.zeros((h,w));y,x=np.mgrid[0:h,0:w];o=r.integers(0,L);v=r.random((h//A+4,w//L+5))
    for f in range(h//A+2,-2,-1):
        X=x+o+(f%2)*L*desl;c=(X//L).astype(int);u=(X%L-(L-1)/2)/(L/2);b=f*A+A+ponta-np.abs(u)**1.7*ponta*1.6;d=b-y;m=(d>=0)&(d<A+ponta*2+2);t=np.clip(d/(A+ponta),0,1)
        q=.75-1.5*t**1.3+(v[(f+2)%v.shape[0],c%v.shape[1]]-.5)*fio-.3*np.maximum(0,u)
        q=np.where(d<1,q+.15,q);q=np.where((d>=1)&(d<2.1),q+.18,q)
        if rac:q=np.where((np.abs(u)<1.05/(L/2))&(d>1),q-.35,q)
        if canto:q=np.where((np.abs(u)>1-1.9/L)&(d>=0),q-canto,q)
        k=np.where(m,q,k)
        s=(d<0)&(d>-1.4);k=np.where(s,k-sombra,k)
    return k
def pelo(r,h,w):return telha(r,h,w,5,7,3.2,.45,sombra=.3)*.62+(r.random((1,w)).repeat(h,0)-.5)*.62+(_rnd(r,h,w)-.5)*.22
def pelo_curto(r,h,w):return telha(r,h,w,4,5,2,.4,sombra=.3)*.5+(_rnd(r,h,w)-.5)*.35
def pena(r,h,w):return telha(r,h,w,6,7,2.4,.35,True,sombra=.5,canto=.3)*.9
def escama(r,h,w):return telha(r,h,w,6,4,1.5,.55,sombra=.45,canto=.55)*.8
def folha(r,h,w):return telha(r,h,w,5,4,2.6,1.1,True)*1.05+(_rnd(r,h,w)-.5)*.3
def palha(r,h,w):
    k=(r.random((1,w)).repeat(h,0)-.5)*1.5
    for _ in range(h*w//30):x,y=r.integers(0,w),r.integers(0,h);k[y:y+r.integers(2,6),x]+=r.choice((-.7,.6))
    return k
def casco(r,h,w):
    k=np.zeros((h,w));p=9 if h>14 else 99;y,x=np.mgrid[0:h,0:w];o=r.integers(2,6);t=((y+o)%p)/p if p<99 else y/max(1,h-1)
    k=.55-1.05*t;k=np.where((t>.16)&(t<.34),k+.42*(np.abs(x-w*.36)<w*.24),k)
    if p<99:k=np.where((y+o)%p==p-1,-1.05,k);k=np.where((y+o)%p==0,.75,k)
    for _ in range(h*w//70):a,b=r.integers(0,h),r.integers(0,w);k[a,b]-=.45
    return k+(_rnd(r,h,w)-.5)*.14
def rocha(r,h,w,t=46,fenda=1.05):
    n=max(2,h*w//t+1);P=np.c_[r.random(n)*h,r.random(n)*w];v=r.random(n);y,x=np.mgrid[0:h,0:w];D=np.hypot(y[...,None]-P[:,0],(x[...,None]-P[:,1])*.85);i=np.argsort(D,-1);a=np.take_along_axis(D,i[...,:1],-1)[...,0];b=np.take_along_axis(D,i[...,1:2],-1)[...,0];q=i[...,0]
    k=(v[q]-.5)*.5-np.clip(((y-P[q,0])+(x-P[q,1])*.6)*.12,-.6,.6);k=np.where(b-a<fenda,-1.0,k);z=np.pad(b-a<fenda,1)[:-2,1:-1];k=np.where(z&(b-a>=fenda),k+.45,k);return k+(_rnd(r,h,w)-.5)*.16
def cristal(r,h,w):
    y,x=np.mgrid[0:h,0:w];s=r.choice((-1,1));u=(x*s+y*.55+r.integers(0,9))/5.;c=np.floor(u).astype(int);v=r.random(40);k=(v[c%40]-.5)*1.7;k=np.where((u-c)*5<1,k+.6,k);k[(x+y*2+r.integers(0,30))%23==0]+=.35
    return k
def metal(r,h,w):
    y,x=np.mgrid[0:h,0:w];k=.42-.85*(y/max(1,h-1))**1.2;f=(x*1.+y*.7-r.integers(0,w+4))%max(14,w+6);k=np.where(f<3,k+.55,np.where(f<4.4,k+.22,k))
    if h>6 and w>6:
        k[0]=.95;k[:,0]=np.maximum(k[:,0],.55);k[-1]=-1;k[:,-1]=-.8
        if h>11 and w>11:
            for a,b in((2,2),(2,w-3),(h-3,2),(h-3,w-3)):k[a,b]=1.;k[a+1,b]=-.75;k[a,b+1]=-.4 if b+1<w else 0
    for _ in range(h*w//90):a,b=r.integers(0,h),r.integers(0,max(1,w-3));k[a,b:b+r.integers(2,4)]-=.4
    return k+(_rnd(r,h,w)-.5)*.12
def pano(r,h,w):
    x=np.arange(w);f=r.random()*6;q=np.sin(x*.85+f)+.6*np.sin(x*.41+f*2);y=np.arange(h)[:,None]/max(1,h-1);k=q[None]*(.28+.34*y)+((np.add.outer(np.arange(h),x)%2)-.5)*.13;return k-.25*y+.1
def couro(r,h,w):
    k=suave(_rnd(r,h,w)-.5,2)*3.4+(_rnd(r,h,w)-.5)*.3
    if h>9 and w>9:
        for a in range(2,w-2,3):k[2,a]=.7;k[3,a]=-.7;k[-3,a]=.6
    return k
def madeira(r,h,w):
    y,x=np.mgrid[0:h,0:w];o=r.random()*9;u=x+np.sin(y*.32+o)*.9+np.sin(y*.13+o*2)*1.2;p=4;c=np.floor(u/p).astype(int);v=r.random(60);k=(v[c%60]-.5)*.8+(.45-(u/p-c)*.7);k=np.where(u-c*p<1,-1.,k)
    for _ in range(h*w//70):a,b=r.integers(0,h),r.integers(0,w);k[a:a+r.integers(2,5),b]-=.4
    if h>10 and w>7:
        a,b=r.integers(3,h-3),r.integers(3,w-3);d=np.hypot((y-a)*.7,x-b);k=np.where(d<2.6,np.where(d<1,-1,np.where(d<1.8,.4,-.6)),k)
    return k
def tabua(r,h,w):
    y,x=np.mgrid[0:h,0:w];p=6;c=x//p;v=r.random(40);k=(v[c%40]-.5)*.7+(r.random((1,w)).repeat(h,0)-.5)*.6;k=np.where(x%p==p-1,-1.1,k);k=np.where(x%p==0,k+.4,k)
    for _ in range(h*w//50):a,b=r.integers(0,h),r.integers(0,w);k[a:a+r.integers(2,6),b]-=.45
    return k
def osso(r,h,w):
    y,x=np.mgrid[0:h,0:w];k=.5-.9*(y/max(1,h-1))-.35*(x/max(1,w-1))+(_rnd(r,h,w)-.5)*.2
    for _ in range(max(1,h*w//80)):
        a,b=r.integers(0,h),r.integers(0,w)
        for _ in range(r.integers(2,5)):k[a,b]-=.75;a=min(h-1,a+1);b=int(np.clip(b+r.choice((-1,0,1)),0,w-1))
    return k
def carne(r,h,w):
    k=suave(_rnd(r,h,w)-.5,2)*3.6
    for _ in range(max(1,h*w//90)):
        a,b=r.integers(0,h),r.integers(0,w)
        for _ in range(r.integers(4,9)):k[a,b]=-.7;k[a,min(w-1,b+1)]+=.35;a=int(np.clip(a+r.choice((0,1)),0,h-1));b=int(np.clip(b+r.choice((-1,1)),0,w-1))
    return k
def gel(r,h,w):
    y,x=np.mgrid[0:h,0:w];d=np.minimum(np.minimum(x,w-1-x)/max(1,w/2),np.minimum(y,h-1-y)/max(1,h/2));k=.85-1.5*d
    for _ in range(max(1,h*w//60)):
        a,b=r.integers(0,h),r.integers(0,w);k[a,b]=1.1
        if a+1<h and b+1<w:k[a+1,b+1]=-.5
    return k+suave(_rnd(r,h,w)-.5)*.9
def lisa(r,h,w):return suave(_rnd(r,h,w)-.5,1)*1.3
def purpur(r,h,w):
    y,x=np.mgrid[0:h,0:w];f=y//6;X=x+(f%2)*5;k=(r.random(99)[(X//10+f*7)%99]-.5)*.6+(_rnd(r,h,w)-.5)*.4;k=np.where((y%6==5)|(X%10==9),-1.,k);return np.where((y%6==0)&(X%10!=9),k+.45,k)
MAT={k:v for k,v in globals().items() if k in 'pelo pelo_curto pena escama folha palha casco rocha cristal metal pano couro madeira tabua osso carne gel lisa purpur'.split()}
FORCA=dict(pelo=15,pelo_curto=12,pena=16,escama=16,folha=14,palha=11,casco=17,rocha=14,cristal=14,metal=17,pano=13,couro=10,madeira=14,tabua=12,osso=12,carne=11,gel=13,lisa=7,purpur=12)
# material de cada bicho: o geral e, para cores certas, outro
QUEM=dict(
 lobo_gelo='pelo',pet_lobo='pelo',cao_infernal='pelo',corvo='pena 2a2a4a:pena e8b84c:osso',fenix='pena f8d878:osso',pet_fenix='pena f8d878:osso',golem='rocha',golem_cristal='cristal',pet_golem='cristal',ent='madeira 58a838:folha',
 caranguejo='casco',escorpiao='casco',viuva='pelo_curto',planta='folha c02868:carne f0e8d0:osso',basilisco='escama c0b070:casco',medusa='gel e8b84c:metal',vigia='casco a8b8c8:metal',mimico='tabua c0c4cc:metal f0ead8:osso b03060:carne e8b84c:metal',
 mercador='pano a87840:madeira e8b84c:metal d8d0b8:osso',espectro='pano a8b4c0:metal',necromante='pano a8b4c0:metal d8d8c0:osso',gargula='metal',soldado='metal',samurai='metal e8b84c:osso',farao='metal 2060a0:pano',guarda_vila='metal 3050a0:metal',
 mestre='metal',conde='metal',arauto='metal',carcereiro='metal',guarda_inverno='metal',guarda_tempestade='metal',colosso='rocha',guarda_cinzas='rocha',guarda_lua='pelo',
 cavaleiro_fogo='metal',cavaleiro_gelo='metal',cavaleiro_veneno='metal',pet_dragao='escama b03090:carne f0ead8:osso')
TIPO=dict(pelo='pelo',palha='palha',escama='escama',pedra='rocha',runa='rocha',veias='rocha',areia='rocha',metal='metal',osso='osso',chifre='osso',madeira='madeira',pano='pano',gelo='cristal',carne='carne',estrela='lisa',cogumelo='lisa')
TROCA=dict(salamandra=dict(rocha='escama'),sentinela=dict(rocha='purpur'),carrasco=dict(rocha='couro'),brasalume=dict(rocha='gel'),cogumelao=dict(lisa='carne',escama='couro'))
def dobra(a):
    """o dobro do tamanho, com as diagonais arredondadas"""
    h,w=a.shape[:2];p=np.pad(a,((1,1),(1,1),(0,0)),mode='edge').astype(int);P=p[1:-1,1:-1];A,B,C,D=p[:-2,1:-1],p[1:-1,2:],p[1:-1,:-2],p[2:,1:-1];e=lambda u,v:(u==v).all(-1);o=np.repeat(np.repeat(a,2,0),2,1)
    for (i,j),m,q in(((0,0),e(C,A)&~e(C,D)&~e(A,B),A),((0,1),e(A,B)&~e(A,C)&~e(B,D),B),((1,0),e(D,C)&~e(D,B)&~e(C,A),C),((1,1),e(B,D)&~e(B,A)&~e(D,C),D)):o[i::2,j::2][m]=q[m]
    return o
def le(p):
    b=open(p,'rb').read();n,i=struct.unpack_from('>i',b)[0],4;O=[]
    for _ in range(n):
        l=struct.unpack_from('>h',b,i)[0];nm=b[i+2:i+2+l].decode();i+=2+l+2+24;k=struct.unpack_from('>i',b,i)[0];i+=4;O.append((nm,np.frombuffer(b,'>f4',k*23,i).reshape(k,23).astype(float)));i+=k*92
    return O
def tinta(L,k,mat):
    """a cor de base, o campo do material e a luz viram tons: escuro puxa para o frio e fica mais vivo, claro puxa para o quente"""
    d=k*FORCA[mat];d=np.where(L[...,0:1][...,0]<22,d*.72,d);d=np.round(d/3.6)*3.6;o=L.copy();o[...,0]=np.clip(L[...,0]+d,3,98);c=np.hypot(L[...,1],L[...,2]);viva=1+np.clip(-d,-14,18)*.012;o[...,1:]*=viva[...,None];o[...,1]+=np.where(d<0,-d*.05,-d*.03)*(c>4);o[...,2]+=np.where(d<0,d*.28,d*.16)*np.clip(c/14,.25,1);return o
def lado(c,mat_de,cima,semente):
    """repinta um lado; c é o recorte na resolução antiga"""
    h,w=c.shape[:2];r=np.random.default_rng(semente);a=c[...,3]>250;L=lab(c[...,:3]);sobra=a.copy();grande=dobra(c).astype(float);G=lab(grande[...,:3]);H,W=h*2,w*2;out=G.copy();muda=np.zeros((H,W),bool)
    # luz do lado: clareia em cima, escurece embaixo e na quina
    Y,X=np.mgrid[0:H,0:W];luz=np.zeros((H,W))
    if not cima:luz+=np.interp(Y/max(1,H-1),(0,.12,.5,1),(5,2,0,-7))
    if H>5 and W>5:luz[0]+=4;luz[-1]-=5;luz[:,0]-=2;luz[:,-1]-=4
    interno=np.zeros((h,w),bool);interno[1:-1,1:-1]=1;interno&=a
    if not interno.any():interno=a
    for _ in range(5):
        if not sobra.any():break
        t=sobra&interno if (sobra&interno).any() else sobra;cor=np.round(L[t]/6);u,i,n=np.unique(cor,axis=0,return_inverse=True,return_counts=True);m0=np.median(L[t][i.ravel()==n.argmax()],0)
        dc=np.hypot(L[...,1]-m0[1],L[...,2]-m0[2]);dl=L[...,0]-m0[0];borda=~interno
        m=sobra&((dc<13)&(np.abs(dl)<21)|borda&(dc<24)&(dl<0)&(dl>-62));q=m.sum()
        if q<max(8,a.sum()*.1):
            if q==0:break
            sobra&=~m;continue
        base=np.median(L[m&interno] if (m&interno).any() else L[m],0);mat=mat_de(base);k=MAT[mat](r,H,W)
        # a mancha antiga vira variação mansa de tom
        z=np.where(m,np.clip(L[...,0]-base[0],-12,12),0);z[borda]=np.clip(z[borda],-4,6);z=suave(np.repeat(np.repeat(z,2,0),2,1),2)*.5
        B=np.empty((H,W,3));B[:]=base;B[...,0]+=z+luz;P=tinta(B,k,mat);mm=np.repeat(np.repeat(m,2,0),2,1);
        # onde a ampliação arredondou para outra cor, vale o desenho
        mm&=np.hypot(G[...,1]-base[1],G[...,2]-base[2])<15;out[mm]=P[mm];muda|=mm;sobra&=~m
    f=~muda&(grande[...,3]>25);out[f,0]=np.clip(out[f,0]+luz[f]*.45,2,99);o=np.empty((H,W,4),np.uint8);o[...,:3]=rgb(out);o[...,3]=grande[...,3];return o
def refaz(n,mats=None):
    T=AS+f'textures/entity/{n}.png';im=np.asarray(Image.open(T).convert('RGBA'));H,W=im.shape[:2];o=dobra(im);q_=QUEM.get(n,'lisa').split();geral=q_[0];ex=[(lab(hx(x[:6])),x[7:]) for x in q_[1:]]
    por={}
    for m,u in mats or():
        if m:por[tuple(int(v) for v in u['uv'])]=m[0]
    R=[]
    for osso_,Q in le(AS+f'malhas/monstro/{n}.bin'):
        if osso_.startswith(('arma','lamina')) and n!='lamina_viva':continue
        for q in Q:
            P=q[:20].reshape(4,5);u=P[:,3]*W;v=P[:,4]*H;x0,x1,y0,y1=(int(round(k)) for k in(u.min(),u.max(),v.min(),v.max()))
            if x1-x0>1 and y1-y0>1 and max(abs(u-np.round(u)).max(),abs(v-np.round(v)).max())<.05:R.append((-(x1-x0)*(y1-y0),x0,y0,x1,y1,abs(q[21])>.7))
    pronto=np.zeros((H,W),bool)
    for _,x0,y0,x1,y1,cima in sorted(set(R)):
        if pronto[y0:y1,x0:x1].any():continue # relevo: a peça de cima usa o mesmo pedaço da textura
        pronto[y0:y1,x0:x1]=1;t=por.get((x0,y0))
        if t in('brilho','gema','cristal'):continue
        if t:mt=TIPO.get(t,'couro');mt=TROCA.get(n,{}).get(mt,mt);de=lambda b:mt
        else:
            def de(b):
                d=[(np.hypot(b[1]-c[1],b[2]-c[2])+.25*abs(b[0]-c[0]),m) for c,m in ex];d=min(d,default=(99,geral),key=lambda z:z[0]);return d[1] if d[0]<30 else geral
        o[y0*2:y1*2,x0*2:x1*2]=lado(im[y0:y1,x0:x1],de,cima,zlib.crc32(f'{n}{x0}{y0}'.encode()))
    return o

# quem foi esculpido à mão já tem a própria pintura fina
FORA_='soberano soberano_2 guarda_crepusculo guarda_podridao guarda_abismo guarda_aurora guarda_mares guarda_montanhas tita_eras tita_parte'.split()
def acende(n,k):
    """refaz a malha do brilho: só os lados que têm algum ponto aceso"""
    d=open(AS+f'malhas/monstro/{n}.bin','rb').read();H,W=k.shape;t,i=struct.unpack_from('>i',d)[0],4;o=struct.pack('>i',t);S=np.pad(k.astype(int).cumsum(0).cumsum(1),((1,0),(1,0)))
    for _ in range(t):
        a=i;i+=2+struct.unpack_from('>h',d,i)[0]+2+24;c=struct.unpack_from('>i',d,i)[0];o+=d[a:i];i+=4;Q=np.frombuffer(d,'>f4',c*23,i).reshape(c,23);i+=c*92;m=[]
        for q in Q:
            u,v=q[3:20:5]*W,q[4:20:5]*H;x0,y0=int(u.min()+.02),int(v.min()+.02);x1,y1=min(W,max(x0+1,math.ceil(u.max()-.02))),min(H,max(y0+1,math.ceil(v.max()-.02)));m.append(S[y1,x1]-S[y0,x1]-S[y1,x0]+S[y0,x0]>0)
        q=Q[np.array(m,bool)] if c else Q;o+=struct.pack('>i',len(q))+q.astype('>f4').tobytes()
    open(AS+f'malhas/brilho/{n}.bin','wb').write(o)
def tudo(mats):
    import json
    N=sorted(a[:-4] for a in os.listdir(AS+'textures/entity') if a.endswith('.png') and a[:-4] not in FORA_)
    for n in N:
        o=refaz(n,mats.get(n));b=AS+f'textures/entity/brilho/{n}.png';semi=(o[...,3]>25)&(o[...,3]<200);k=semi.copy()
        if os.path.exists(b):l=np.asarray(Image.open(b).convert('RGBA'));k|=np.repeat(np.repeat(l[...,3]>0,2,0),2,1)
        o[semi,3]=255;Image.fromarray(o).save(AS+f'textures/entity/{n}.png',optimize=True)
        if k.any(): # os olhos, veios e runas que na addon acendiam acendem aqui também
            Image.fromarray(np.where(k[...,None],o,0).astype(np.uint8)).save(b,optimize=True);acende(n,k)
    print('pele nova:',len(N),'monstros')
