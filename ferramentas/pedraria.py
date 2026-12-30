# Texturas de bloco da 8.1, em 32x32: cada bloco nasce de um relevo (altura de cada ponto), iluminado de cima e da esquerda,
# com sombra nas juntas e cores tiradas de uma rampa curta. Usado por porta.py depois de todos os outros; sozinho, serve de prévia.
import numpy as np,random,os,math,colorsys
from PIL import Image
N=32
Y,X=np.mgrid[0:N,0:N]
VAR=0 # as variantes de um bloco têm as mesmas pedras, com manchas e rachaduras próprias
def hexa(c):c=c.lstrip('#');return np.array([int(c[i:i+2],16) for i in(0,2,4)],float)
def junta(a,b,k):return a*(1-k)+b*k
def rampa(c,n=9,esc=.34,cla=1.42,frio='241c4a',quente='fff0c8',kf=.30,kq=.30):
    """do escuro ao claro: a sombra puxa para o frio e a luz para o quente"""
    c=hexa(c) if isinstance(c,str) else c;e=junta(c*esc,hexa(frio),kf);l=junta(np.clip(c*cla,0,255),hexa(quente),kq);o=[]
    for i in range(n):
        t=i/(n-1);o.append(junta(e,c,t*2) if t<.5 else junta(c,l,(t-.5)*2))
    return np.array(o)
def rola(a,dy,dx):return np.roll(np.roll(a,dy,0),dx,1)
def borra(a,k=1):
    for _ in range(k):a=(a*2+rola(a,1,0)+rola(a,-1,0)+rola(a,0,1)+rola(a,0,-1))/6
    return a
def ruido(s,cel=8,oit=3,ex=1,ey=1):
    """ruído suave que emenda nas bordas, de 0 a 1"""
    r=np.random.default_rng(s+VAR*101);o=np.zeros((N,N));p=1;t=0
    for _ in range(oit):
        cx,cy=max(1,int(N/cel*ex)),max(1,int(N/cel*ey));g=r.random((cy,cx));fx,fy=X/N*cx,Y/N*cy;x0,y0=fx.astype(int),fy.astype(int);u,v=fx-x0,fy-y0;u,v=u*u*(3-2*u),v*v*(3-2*v)
        q=lambda a,b:g[(y0+a)%cy,(x0+b)%cx]
        o+=p*(q(0,0)*(1-u)*(1-v)+q(0,1)*u*(1-v)+q(1,0)*(1-u)*v+q(1,1)*u*v);t+=p;p*=.5;cel=max(1,cel/2)
    o/=t;return (o-o.min())/(np.ptp(o)+1e-6)
def grao(s,k=1):return (np.random.default_rng(s).random((N,N))-.5)*k
def tom(H,base=.5,luz=.5,vao=.5,T=0,fundo=0):
    """altura -> claridade: a face virada para a luz clareia, a oposta escurece e o fundo fica na sombra"""
    d=(H-rola(H,1,0))*.62+(H-rola(H,0,1))*.38;e=(H-rola(H,-1,0))*.62+(H-rola(H,0,-1))*.38
    return base+luz*(np.clip(d,-1,1)-np.clip(e,-1,1)*.85)-vao*np.clip(borra(H,3)-H,0,1)+T-fundo*(H<=.02)
def cor(t,R):
    n=len(R);return R[np.clip(np.round(t*(n-1)),0,n-1).astype(int)]
def poe(im,m,c):
    im=im.copy();im[m]=c[m] if getattr(c,'ndim',1)==3 else c;return im
def dper(a,b):d=np.abs(a-b)%N;return np.minimum(d,N-d)
def anda(s,n,passos,cai=.5,inicio=None,curva=.7):
    """rachadura ou veio: caminhos finos que emendam nas bordas"""
    r=random.Random(s+VAR*101);m=np.zeros((N,N),bool)
    for k in range(n):
        x,y=inicio[k] if inicio else (r.uniform(0,N),r.uniform(0,N));g=r.uniform(0,6.28) if r.random()>cai else r.uniform(.9,2.2)
        for _ in range(passos):
            m[int(y)%N,int(x)%N]=1;x+=math.cos(g);y+=math.sin(g);g+=r.uniform(-curva,curva)
            if r.random()<.06:
                a,b,h=x,y,g+r.choice((-1.1,1.1))
                for _ in range(passos//3):m[int(b)%N,int(a)%N]=1;a+=math.cos(h);b+=math.sin(h);h+=r.uniform(-.5,.5)
    return m
def pecas(L,s,fresta=1,chanfro=2.2,canto=1.6,lasca=.5,tinta=.10):
    """pedras encaixadas: L = (x,y,largura,altura) em 32; devolve altura, tom de cada peça e qual é"""
    H=np.zeros((N,N));T=np.zeros((N,N));Q=-np.ones((N,N),int);r=np.random.default_rng(s);gas=ruido(s+7,5,2)
    for i,(x,y,w,h) in enumerate(L):
        u,v=(X-x)%N,(Y-y)%N;m=(u<w)&(v<h);a=np.minimum(u,w-1-u)-fresta/2;b=np.minimum(v,h-1-v)-fresta/2
        d=np.minimum(a,b)-np.clip(canto-np.minimum(a,b)-np.abs(a-b)*.7,0,9)*.8
        d=d-lasca*np.clip(gas-.62,0,1)*5
        k=np.clip(d/chanfro,0,1);H[m]=k[m];T[m]=tinta*(r.random()*2-1);Q[m]=i
    return H,T,Q
CORRIDO=[(x+(8 if j%2 else 0),j*8,16,8) for j in range(4) for x in(0,16)]
GRANDE=[(0,0,32,16),(-16,16,32,16)]
MISTO=[(0,0,20,12),(20,0,12,12),(0,12,10,10),(10,12,22,10),(0,22,16,10),(16,22,16,10)]
def ladrilho(f):
    H,T,Q=pecas(*f[:2],**(f[2] if len(f)>2 else {}));return H,T,Q
def voron(s,n,ey=1.,rel=0):
    """células irregulares que emendam: devolve qual é, distância à borda e o centro"""
    r=np.random.default_rng(s);P=r.random((n,2))*N
    for _ in range(rel): # espalha os centros
        D=np.stack([np.hypot(dper(X,p[0]),dper(Y,p[1])*ey) for p in P]);Q=D.argmin(0)
        for i in range(n):
            m=Q==i
            if m.any():dx=(X[m]-P[i,0]+N/2)%N-N/2;dy=(Y[m]-P[i,1]+N/2)%N-N/2;P[i]=(P[i]+[dx.mean(),dy.mean()])%N
    D=np.stack([np.hypot(dper(X,p[0]),dper(Y,p[1])*ey) for p in P]);S=np.sort(D,0);Q=D.argmin(0)
    dx=(X-P[Q,0]+N/2)%N-N/2;dy=(Y-P[Q,1]+N/2)%N-N/2
    return Q,S[1]-S[0],dx,dy
def dobra(e):
    """o desenho de 14x14 em 28x28, com as diagonais lisas"""
    h,w=len(e),len(e[0]);o=[['.']*(w*2) for _ in range(h*2)];g=lambda y,x:e[y][x] if 0<=y<h and 0<=x<w else '.'
    for y in range(h):
        for x in range(w):
            p,a,b,c,d=g(y,x),g(y-1,x),g(y,x+1),g(y,x-1),g(y+1,x)
            o[2*y][2*x]=a if c==a and c!=d and a!=b else p;o[2*y][2*x+1]=b if a==b and a!=c and b!=d else p
            o[2*y+1][2*x]=c if d==c and d!=b and c!=a else p;o[2*y+1][2*x+1]=d if b==d and b!=a and d!=c else p
    return np.array(o)
# ---------- as nove pedras e a pedra partida ----------
PED={ # cor, rampa, veio, cor do emblema, miolo do emblema, desenho
 'aco':('7484a0',{},'58d8f0','c8d8ec','58d8f0','espada'),'marmore':('dcd6ca',dict(esc=.5,cla=1.14,kq=.2,frio='6a5a6a'),'d8a83c','f0c050','fff0b0','coroa'),
 'umbra':('423762',dict(esc=.36,cla=1.7,quente='b49cff'),'9a50f0','8a6cc8','e060ff','olho'),'farao':('dab872',dict(esc=.5,cla=1.18,frio='6a3a2a'),'2f6fb8','f4d060','2f7fd0','sol'),
 'fornalha':('4e3e42',dict(esc=.34,cla=1.7,quente='d8a890'),'ff7a1c','ff8a2c','ffe27a','chama'),'glacial':('9cc4e8',dict(esc=.5,cla=1.25,frio='2a4a9a',quente='ffffff',kq=.6),'ffffff','f0faff','5a9ae0','neve'),
 'jade':('4a9c76',dict(esc=.4,cla=1.45,frio='0c3040'),'a8f0c0','b8f0c8','ffd860','cobra'),'ferrugem':('94583a',dict(esc=.36,cla=1.45,frio='2a1226'),'4aa48e','d89a60','7fe0c8','espada'),
 'carmim':('903644',dict(esc=.34,cla=1.42,frio='280a2a'),'2a0a10','f0a0a8','ffd0d8','flor'),'partido':('7e7c96',dict(esc=.4,cla=1.4),'b48cff','c0a0ff','ecdcff','partida')}
def brilho(im,m,c,halo=.35):
    """linha que brilha: o risco claro e um clarão em volta"""
    h=np.clip(borra(m.astype(float),2)*2.2,0,1)*halo;im=im*(1-h[...,None])+hexa(c)*h[...,None];return poe(im,m,hexa(c))
def _tij(k):
    c,op,veio,*_=PED[k];R=rampa(c,**op);s=sum(map(ord,k));g=ruido(s,6,3)
    if k=='aco': # chapas com rebites e um fio de energia na junta
        H,T,Q=pecas([(0,0,20,10),(20,0,12,10),(0,10,12,12),(12,10,20,12),(0,22,16,10),(16,22,16,10)],s,1,1.4,1.2,.0,.09);risco=ruido(s+3,4,2,.4,3)
        t=tom(H,.52,.34,.4,T+(risco-.5)*.12,.16);im=cor(t,R)
        for i,(x,y,w,h) in enumerate([(0,0,20,10),(20,0,12,10),(0,10,12,12),(12,10,20,12),(0,22,16,10),(16,22,16,10)]):
            for a,b in((x+2,y+2),(x+w-4,y+2),(x+2,y+h-4),(x+w-4,y+h-4)):im[b%N,a%N]=R[8];im[b%N,(a+1)%N]=R[5];im[(b+1)%N,a%N]=R[4];im[(b+1)%N,(a+1)%N]=R[1]
        m=(Y==21)&(X>12) if VAR==0 else (Y==9)&(X<18) if VAR==1 else Y<0;im=brilho(im,m&(X%7!=3),veio,.4);return im
    if k=='marmore':
        H,T,Q=pecas(GRANDE,s,1,2,1,.15,.05);v=anda(s+1,[1,2,0][VAR],24,.5,None,.24);t=tom(H,.60,.34,.5,T+(g-.5)*.20,.34);im=cor(t,R);cz=anda(s+5,2,18,.5,None,.3);im[cz&(H>.6)]=im[cz&(H>.6)]*.88
        o=rampa(veio,esc=.6,cla=1.3);return poe(im,v&(H>.3),cor(.45+g*.5,o))
    if k=='umbra': # lajes finas, com a luz roxa escapando das juntas
        L=[(x+[0,11,5,18][j],j*8,w,8) for j in range(4) for x,w in((0,18),(18,14))];H,T,Q=pecas(L,s,1,1.8,1.2,.5,.12);t=tom(H,.5,.42,.5,T+(g-.5)*.18,.2);im=cor(t,R)
        m=(H<=.02)&(rola(H,1,0)<=.02)&(rola(H,0,1)<=.02)&(ruido(s+9,9,2)>[.55,.42,.75][VAR]);return brilho(im,m,veio,.55)
    if k=='farao': # blocos grandes com a faixa de lápis e ouro
        L=[(0,0,16,10),(16,0,16,10),(-8,19,16,13),(8,19,16,13)];H,T,Q=pecas(L,s,1,1.8,1,.5,.07);t=tom(H,.56,.36,.5,T+(g-.5)*.12+grao(s,.05),.2);im=cor(t,R)
        f=(Y>=10)&(Y<19);A=rampa(veio,esc=.45,cla=1.5);O=rampa('e8b83c',esc=.5,cla=1.3);y=Y-10
        im=poe(im,f,cor(.5+(y==2)*.18-(y==6)*.18+(g-.5)*.12,A));im=poe(im,f&((y<2)|(y>6)),cor(np.where((y==0)|(y==7),.8,.4),O))
        G=['.##..#..','#..#.##.','.##..#.#','..#..###']; # sinais gravados, inventados
        G=['..#...###..#..#.','.###..#.#..#.###','..#...###.###.#.','.#.#...#...#..#.']
        for j,l in enumerate(G):
            for i in range(N):
                if l[i%16]=='#':im[12+j+(0),i]=O[7] if j<2 else O[5]
        return im
    if k=='fornalha': # basalto rachado com brasa por dentro
        H,T,Q=pecas([(x+(7 if j%2 else 0),j*8,w,8) for j in range(4) for x,w in((0,13),(13,19))],s,1,1.8,1.4,.8,.12);t=tom(H,.46,.42,.5,T+(g-.5)*.24,.12);im=cor(t,R);v=anda(s+2,[2,3,0][VAR],15,.3,None,.34);q=ruido(s+4,8,2)
        im=brilho(im,v,'f0500c',.5);im=poe(im,v&(q>.45),hexa('ff9a2a'));return poe(im,v&(q>.72),hexa('ffe08a'))
    if k=='glacial': # blocos de gelo: miolo fundo e bordas de geada
        H,T,Q=pecas(MISTO,s,1,2.6,1.6,.3,.07);t=tom(H,.52,.40,.4,T+(g-.5)*.16,.18);im=cor(t,R)
        dia=((X*1+Y*2)%23<2)|((X+2*Y+9)%31<1);im=poe(im,dia&(H>.9),cor(t+.2,R));ge=(H>.3)&(H<.7)&((rola(H,1,0)<H)|(rola(H,0,1)<H))&(ruido(s+1,4,2)>.38);return poe(im,ge,hexa('f4fbff'))
    if k=='jade': # pedras polidas, com reflexo
        H,T,Q=pecas(MISTO,s,1,2.8,2.4,0,.09);t=tom(H,.46,.46,.5,T+(ruido(s,9,2,.6,1.8)-.5)*.24,.26);im=cor(t,R);v=anda(s+1,2,18);im=poe(im,v&(H>.7),cor(t+.24,R))
        for x,y,w,h in MISTO:
            for a in range(3 if w>12 else 2):im[(y+2)%N,(x+3+a)%N]=hexa('d8ffe8')
        return im
    if k=='ferrugem': # chapas velhas com azinhavre escorrendo
        H,T,Q=pecas([(0,0,14,12),(14,0,18,8),(14,8,18,12),(0,12,14,8),(0,20,20,12),(20,20,12,12)],s,1,1.6,1,.9,.12);t=tom(H,.5,.38,.5,T+(g-.5)*.26+grao(s,.10),.16);im=cor(t,R)
        az=ruido(s+3,9,3,1.4,.7);L_=[.70,.62,.78][VAR];m=(az>L_)&(H>.05);im=poe(im,m,cor(t+.06,rampa(veio,esc=.4,cla=1.35)));return poe(im,(az>L_-.04)&(az<=L_)&(H>.05),cor(t-.2,R))
    if k=='carmim':
        H,T,Q=pecas([(-6,0,20,11),(14,0,12,11),(0,11,13,10),(13,11,19,10),(-10,21,18,11),(8,21,14,11)],s,1,2.2,1.6,.9,.12);t=tom(H,.5,.42,.55,T+(g-.5)*.20,.22);im=cor(t,R);v=anda(s+1,[1,2,0][VAR],13);t2=tom(np.where(v,H-.7,H),.5,.42,.55,T+(g-.5)*.2)
        return poe(im,v|rola(v,1,0),cor(t2,R))
    # partido: pedras irregulares, sem duas iguais
    Q,d,dx,dy=voron(19,9,1.5,3);H=np.clip((d-1)/2.6,0,1);r=np.random.default_rng(4).random(9);t=tom(H,.5,.42,.6,(r[Q]-.5)*.18+(g-.5)*.2);im=cor(t,R);v=anda(31,2,12)&(H>.5);return poe(im,v,cor(t-.34,R))
def _placa(k):
    c,op,veio,cl,fo,_=PED[k];R=rampa(c,**op);s=sum(map(ord,k))+50;g=ruido(s,8,3);d=np.minimum(np.minimum(X,N-1-X),np.minimum(Y,N-1-Y))
    H=np.where(d<1,0,np.where(d<4,1,np.where(d<5,.35,.72)));a,b=np.minimum(X,N-1-X),np.minimum(Y,N-1-Y);q=(a<8)&(b<8)&(a+b<12)&(d>=5);H=np.where(q,1,H) # cantoneiras
    T=(g-.5)*(.2 if k not in('marmore','jade') else .26);t=tom(H,.55,.30,.35,T);im=cor(t,R);dentro=(d>=5)&~q
    if k in('marmore','jade','glacial'):v=anda(s+1,4,26);im=poe(im,v&dentro,cor(t*0+.62+g*.2,rampa(veio,esc=.6)) if k=='marmore' else cor(t+.22,R))
    if k=='fornalha':v=anda(s+3,2,15)&dentro;im=brilho(im,v,'f0600c',.5);im=poe(im,v&(g>.55),hexa('ffc050'))
    if k in('umbra','aco'):
        m=(d==4)&((a>10)|(b>10))&~((a>13)&(b>13));m=(d==4)&(((a>=9)&(b==4))|((b>=9)&(a==4)));im=brilho(im,m,veio,.35)
    if k=='ferrugem':az=ruido(s+3,9,3);im=poe(im,(az>.72)&(d>0),cor(t+.05,rampa(veio,esc=.4,cla=1.35)))
    if k=='carmim':v=anda(s,2,12)&dentro;im=poe(im,v,cor(t-.35,R));im=poe(im,rola(v,1,0)&dentro&~v,cor(t+.12,R))
    if k=='farao':
        A=rampa(veio,esc=.45,cla=1.5);im=poe(im,(d==4),cor(t+.2,A))
    if k=='aco':
        for x in(2,28):
            for y in(2,28):im[y,x]=R[8];im[y+1,x+1]=R[1]
    if k in('partido','carmim','fornalha','ferrugem'): # lascas nas quinas
        l=(ruido(s+8,4,2)>.74)&(d<4)&(d>0);im=poe(im,l,cor(t-.28,R))
    return im
def _fuste(k):
    c,op,veio,*_=PED[k];R=rampa(c,**op);s=sum(map(ord,k))+90;u=X%8;P=np.array([.62,.80,.70,.40,.30,.36,.46,.54])[u] # filete saliente e canal fundo
    P=np.array([.72,.86,.66,.26,.32,.40,.46,.50])[u];g=ruido(s,8,3,1.5,.5);t=P+(g-.5)*.16;im=cor(t,R)
    if k=='marmore':v=anda(s,2,26,1);im=poe(im,v,cor(t*.6+.3,rampa(veio,esc=.6)))
    if k=='jade':v=anda(s,2,20,1);im=poe(im,v,cor(t+.18,R))
    if k=='ferrugem':az=ruido(s+3,9,3,1.6,.5);im=poe(im,az>.66,cor(t+.05,rampa(veio,esc=.4,cla=1.35)))
    if k=='fornalha':v=anda(s+1,1,16,1);im=brilho(im,v,'f0600c',.4)
    if k in('umbra','aco'):im=brilho(im,(X==12)&(g>.55),veio,.3)
    if k=='farao':im=poe(im,(u==4)|(u==5),cor(t+.22,rampa(veio,esc=.45,cla=1.5)))
    if k=='glacial':im=poe(im,(u==1)&(g>.5),hexa('f4fbff'))
    return im
PARTIDA=['......##......','.....#++#.....','....#++.+#....','...#++.#.+#...','..#++.###.+#..','.#++..#+#..+#.','#++..##.##..+#','#+..##.+.##..#','.#+..#+.+#..#.','..#+..#+#..#..','...#+..#..#...','....#+...#....','.....#+.#.....','......##......']
def _figura(n):
    """flor e floco de neve, desenhados por conta"""
    a,b=X-15.5,Y-15.5;d=np.hypot(a,b);e=np.full((N,N),'.')
    if n=='flor':
        g=np.arctan2(a,-b);k=np.abs(((g/(2*np.pi/5)+.5)%1)-.5)*2;p=6.2+5.6*np.cos(k*np.pi/2)**.7-1.6*(k<.10);e[d<p]='#';e[(k>.93)&(d>3.4)&(d<p)]='.';e[(k<.12)&(d>4.5)&(d<8.5)]='+';e[d<2.9]='+';return e
    for i in range(3): # três hastes com galhos
        g=i*np.pi/3+np.pi/2;u,v=a*np.cos(g)+b*np.sin(g),-a*np.sin(g)+b*np.cos(g);u,v=np.abs(u),np.abs(v);e[(v<1.05)&(u<12)]='#'
        for c,l in((5,4.2),(8.6,3.2)):w=u-c;e[(np.abs(w-v*.72)<.85)&(v<l)&(u<12.4)]='#'
    e[d<3.6]='#';e[d<2]='+';return e
def _ent(k,emb=None):
    c,op,veio,cl,fo,nome=PED[k];R=rampa(c,**op);s=sum(map(ord,k))+70;g=ruido(s,7,3);d=np.minimum(np.minimum(X,N-1-X),np.minimum(Y,N-1-Y))
    e=np.full((N,N),'.');e[2:30,2:30]=dobra((EMB_[nome] if nome!='partida' else PARTIDA));e=_figura(nome) if nome in('flor','neve') else e;e[d<4]='.'
    fig=e!='.';mi=e=='+';di=np.zeros((N,N));q=fig.copy()
    while q.any():di+=q;q=q&rola(q,1,0)&rola(q,-1,0)&rola(q,0,1)&rola(q,0,-1)
    H=np.where(d<1,.35,np.where(d<3,1,np.where(d<4,.45,.12)));T=(g-.5)*.18;im=cor(tom(H,.5,.40,.3,T-.10*(d>=4)),R)
    som=~fig&(rola(fig,1,1)|rola(fig,1,0)|rola(fig,2,1))&(d>=4);im[som]=im[som]*.55
    Hf=np.where(fig,.4+np.clip(di,0,3)/3*.6,.1);t=tom(Hf,.58,.55,.0,(g-.5)*.08);im=poe(im,fig,cor(t,rampa(cl,esc=.42,cla=1.2)));F=rampa(fo,esc=.5,cla=1.4,quente='ffffff',kq=.5)
    im=poe(im,mi,cor(tom(np.where(mi,.9,.2),.6,.4,0),F));return im
# ---------- o resto da pedra e do chão ----------
def _metal(c,s,**k):
    """chapa batida, com rebites"""
    R=rampa(c,**k);d=np.minimum(np.minimum(X,N-1-X),np.minimum(Y,N-1-Y));Q,b,dx,dy=voron(s,26,1,3);H=np.clip(b/3,0,1)*.25+.75;H=np.where(d<1,.3,np.where(d<3,1,np.where(d<4,.55,H*.9)));im=cor(tom(H,.52,.42,.4,(ruido(s,9,2)-.5)*.22),R)
    for x in(1,15,29):
        for y in(1,29) if x==15 else(1,15,29):im[y,x]=R[8];im[y,x+1]=R[6];im[y+1,x]=R[5];im[y+1,x+1]=R[1]
    return im
def _rocha(c,s,n,ey=1.3,kt=.2,**op):
    R=rampa(c,**op);Q,d,dx,dy=voron(s,n,ey,2);H=np.clip((d-.6)/3,0,1);r=np.random.default_rng(s).random(n);g=ruido(s,5,3);return R,H,(r[Q]-.5)*.2+(g-.5)*kt,g
def _terra(s=5):
    R=rampa('5c5670',esc=.45,cla=1.35);g=ruido(s,5,3);t=.46+(g-.5)*.44+grao(s,.12);im=cor(t,R);r=random.Random(s)
    for _ in range(9): # pedrinhas
        x,y=r.randrange(N),r.randrange(N);w=r.choice((2,3))
        for a in range(w):
            for b in range(2):im[(y+b)%N,(x+a)%N]=R[7-b*2] if a<w-1 else R[4-b]
        for a in range(w):im[(y+2)%N,(x+a)%N]=R[1]
    return im
def _folhagem(c,s,n=70,tam=(3,5),tons=(.22,.52),**op):
    """folhas miúdas empilhadas, das de baixo (escuras) às de cima (claras)"""
    R=rampa(c,**op);im=np.zeros((N,N,3));al=np.zeros((N,N),bool);r=random.Random(s);im[:]=R[1]
    for i in range(n):
        x,y=r.uniform(0,N),r.uniform(0,N);g=r.uniform(-.9,.9)+(1.57 if r.random()<.5 else 0);L=r.uniform(*tam);k=i/n
        a,b=(X-x+N/2)%N-N/2,(Y-y+N/2)%N-N/2;u,v=a*math.cos(g)+b*math.sin(g),-a*math.sin(g)+b*math.cos(g);m=(np.abs(u)/L+np.abs(v)/(L*.42))<1
        so=rola(m,1,0)&~m;im[so&al]=im[so&al]*.72
        t=tons[0]+tons[1]*k+np.where(np.abs(v)<.5,-.10,np.where(v<0,.13,0))+(u<0)*.05;im=poe(im,m,cor(t,R));al|=m
    return im,al
def _grama(c,s,**op):
    im,al=_folhagem(c,s,170,(2,3.4),(.36,.24),**op);R=rampa(c,**op);r=random.Random(s)
    for _ in range(46): # lâminas de capim vistas de cima
        x,y=r.randrange(N),r.randrange(N);h=r.choice((2,3,3,4));dx=r.choice((-1,0,1))
        for j in range(h):im[(y-j)%N,(x+dx*(j//2))%N]=R[min(7,4+j+r.choice((0,1)))]
        im[(y+1)%N,x]=R[3]
    return im
def _grama_lado(c,s,**op):
    im=_terra(9);R=rampa(c,**op);r=random.Random(s);cima=_grama(c,s,**op);al=[r.choice((5,6,7,8,9,10,12)) for _ in range(N)]
    for x in range(N):
        h=(al[x]+al[x//2*2])//2
        for y in range(h):im[y,x]=cima[y,x] if y<h-3 else R[max(1,5-(y-h+4)*1)]
        im[h,x]=im[h,x]*.62;im[(h+1),x]=im[(h+1),x]*.82
    return im
def _cristal(k):
    c,c2=CRI[k];R=rampa(c,esc=.34,cla=1.5,frio='1a1050',quente='ffffff',kf=.25,kq=.55);s=sum(map(ord,k));Q,d,dx,dy=voron(s,9,.55,2);r=np.random.default_rng(s)
    lado=np.where(dx+dy*.25<-.6,1,np.where(dx-dy*.3>1.2,-1,0));ba=r.random(9)-.5;t=.52+lado*.17+ba[Q]*.16-dy*.012 # cada ponta com três faces
    q=(d<1.1);t=np.where(q,np.where(rola(q,1,1)&q,.12,.2),t);cr=(np.abs(dx+dy*.25+.6)<.55)&~q;t=np.where(cr,.93,t);t=t+(ruido(s,7,2)-.5)*.12;im=cor(t,R)
    if c2:
        m=(ruido(s+5,10,2)>.6)&~q;im=poe(im,m,cor(t,rampa(c2,esc=.4,cla=1.5,quente='ffffff',kq=.5)))
    for i in range(4):
        x,y=int(r.integers(2,30)),int(r.integers(2,30));im[y,x]=255
        for a,b in((0,1),(1,0),(0,-1),(-1,0)):im[y+a,x+b]=junta(im[y+a,x+b],hexa('ffffff'),.55)
    return im
CRI=dict(fogo=('f0641a','ffc23a'),agua=('2a80e8',None),gelo=('78c0f0',None),raio=('f6b81c','8a5aff'),vento=('7ed0c0',None),terra=('74a838',None),veneno=('58c41e',None),luz=('f4c646',None),sombra=('5a30a8',None),sangue=('c41c34',None),astral=('6470f4',None),vazio=('108480','48e4d4'),caos=('d030f0','4a6cff'))
# ---------- madeira ----------
MAD=dict(prata=('dcd6c4',dict(esc=.5,cla=1.12,frio='6a6a80'),'c4ccd8',dict(esc=.45,cla=1.2,frio='3a4468')),rubro=('ae5440',dict(esc=.42,cla=1.35),'5a2a30',dict(esc=.4,cla=1.5)),carvalho=('8a5c30',dict(esc=.4,cla=1.4),'5a3a20',{}),escura=('6a4228',dict(esc=.4,cla=1.4),'40281a',{}))
def _veio(s,ey=.35,ex=3):return ruido(s,8,3,ex,ey)
def _tabua(k,s=0,pe=True):
    c,op,*_=MAD[k];R=rampa(c,**op);L=[(0,0,32,8),(18,8,32,8),(7,16,32,8),(25,24,32,8)];H,T,Q=pecas(L,s+3,1,1.2,.4,0,.12)
    v=ruido(s+11,8,3,.35,3);nos=np.zeros((N,N));t=tom(H,.58,.24,.3,T+(v-.5)*.16,.22);t=np.where((v>.47)&(v<.52)&(H>.5),t-.09,t);im=cor(t,R)
    for x,y,w,h in L:
        for a in(x+1,x+w-3):im[(y+3)%N,a%N]=R[2]
    return im
def _casca(k):
    _,_,c,op=MAD[k];R=rampa(c,**op);s=len(k)+40;v=_veio(s,.3,4);w=_veio(s+1,.6,2)
    if k=='prata': # casca lisa com riscos deitados
        t=.60+(w-.5)*.3;im=cor(t,R);r=random.Random(3)
        for _ in range(17):
            x,y,l=r.randrange(N),r.randrange(N),r.choice((2,3,4,6,8))
            for a in range(l):im[y,(x+a)%N]=R[1 if 0<a<l-1 else 3];im[(y+1)%N,(x+a)%N]=R[8]
        return im
    H=np.abs(v-.5)*2;H=np.clip(H*2.2,0,1);return cor(tom(H,.48,.34,.6,(w-.5)*.24),R)
def _topo(k):
    c,op,cc,oc=MAD[k];R=rampa(c,**op);C=rampa(cc,**oc);w=ruido(6,9,2)*2.4;d=np.maximum(np.abs(X-15.5),np.abs(Y-15.5))*.55+np.hypot(X-15.5,Y-15.5)*.45+w;a=d%3.4;t=.60-np.where(a<1.1,.24,0)+np.where((a>2.2),.08,0)-(d>12)*.04;im=cor(t+(ruido(8,4,2)-.5)*.1,R)
    b=np.minimum(np.minimum(X,N-1-X),np.minimum(Y,N-1-Y));im=poe(im,b<2,cor(.5+(ruido(2,3,2)-.5)*.5-(b==1)*.2,C));f=anda(12,2,9,inicio=[(16,16),(15,15)]);return poe(im,f,cor(t-.3,R))
def _liso(k):
    c,op,*_=MAD[k];R=rampa(c,**op);v=_veio(71,.25,4);t=.56+(v-.5)*.34;t=np.where((v>.47)&(v<.53),t-.16,t);return cor(t,R)
def caixa(im,x0,y0,x1,y1,R,alto=True,t0=.5,s=1):
    """moldura em relevo (ou fundo, se alto for falso)"""
    m=(X>=x0)&(X<=x1)&(Y>=y0)&(Y<=y1);a=(X==x0)|(Y==y0);b=(X==x1)|(Y==y1);t=np.full((N,N),t0)+(ruido(s+x0,6,2)-.5)*.16;l=.26 if alto else -.24;t=np.where(a,t+l,np.where(b,t-l,t));return poe(im,m,cor(t,R))
def risca(im,D,x,y,P):
    """desenho em letras"""
    for j,l in enumerate(D):
        for i,c in enumerate(l):
            if c in P and 0<=y+j<N and 0<=x+i<N:im[y+j,x+i]=hexa(P[c]) if isinstance(P[c],str) else P[c]
    return im
FERRO=rampa('8a90a0',esc=.4,cla=1.4);OURO=rampa('e0a83a',esc=.42,cla=1.3);PEDRA=rampa('80828c',esc=.42,cla=1.35)
def cantos(im,R=FERRO,w=5):
    for x0 in(0,N-w):
        for y0 in(0,N-w):
            m=(X>=x0)&(X<x0+w)&(Y>=y0)&(Y<y0+w)&((np.minimum(X,N-1-X)<2)|(np.minimum(Y,N-1-Y)<2));H=m.astype(float);im=poe(im,m,cor(tom(H,.55,.3,0),R));im[1 if y0==0 else N-2,1 if x0==0 else N-2]=R[8]
    return im
def _porta(k,parte):
    c,op,*_=MAD[k];R=rampa(c,**op);im=_liso(k);vid,met=('6ae0ff','8a9ab4') if k=='prata' else ('ffc83a','6a5a5c');F=rampa(met,esc=.4)
    for x in(0,8,16,24):im[:,x]=R[2];im[:,(x+1)]=R[7]
    if parte=='cima':
        im=caixa(im,0,0,31,3,R,True,.6);im=caixa(im,6,5,25,30,R,False,.28);D=['.......##.......','......#++#......','......#++#......','......#++#......','.....##++##.....','.....#+++o#.....','.....#+++o#.....','.....#+++o#.....','.....#+++o#.....','.....#+++o#.....','.....#+++o#.....','.....#+++o#.....','.....#+++o#.....','.....#+++o#.....','.....#+++o#.....','.....#+++o#.....','..#..#+++o#..#..','.##############.','..############..','......#oo#......','......#oo#......','......####......']
        V=rampa(vid,esc=.5,cla=1.3,quente='ffffff',kq=.6);im=risca(im,D,8,7,{'#':F[6],'+':V[6],'o':V[3]})
    else:
        im=caixa(im,6,2,25,14,R,True,.58);im=caixa(im,8,4,23,12,R,False,.46);im=caixa(im,6,17,25,28,R,True,.58);im=caixa(im,8,19,23,26,R,False,.46);im=caixa(im,26,1,29,6,OURO,True,.6)
    for y in((6,) if parte=='cima' else(22,)):
        im=caixa(im,0,y,11,y+3,F,True,.5)
        for x in(2,8):im[y+1,x]=F[8];im[y+2,x+1]=F[1]
    return im
def _alcapao(k):
    c,op,*_=MAD[k];R=rampa(c,**op);v=ruido(5,8,3,.4,3);H=np.ones((N,N));fu=np.zeros((N,N),bool)
    for x0 in(5,18):
        for y0 in(5,18):fu|=(X>=x0)&(X<x0+9)&(Y>=y0)&(Y<y0+9)
    H[fu]=0;d=np.minimum(np.minimum(X,N-1-X),np.minimum(Y,N-1-Y));H[(d<1)]=.4;H[((X==15)|(Y==15))&~fu]=.55;im=cor(tom(H,.56,.36,.2,(v-.5)*.3),R);im=cantos(im,FERRO,6);return im,np.where(fu,0,255)
def _telha(k):
    c=dict(azul='2f5fae',dourada='dc9c2a',escura='3a3c4e',roxa='6a3aa8',rubra='bc3e26',verde='2f8552')[k];R=rampa(c,esc=.32,cla=1.5);im=np.zeros((N,N,3));g=ruido(33,5,2);r=np.random.default_rng(5).random((8,8))
    B=[4,6,7,7,7,7,6,4]
    for y in range(N):
        for x in range(N): # a ponta redonda de cada telha cobre o começo da fileira de baixo
            f=y//8;v=y%8;q=(x+(4 if f%2 else 0))%N;u=q%8;p=q//8;baixo=v>B[u]
            if baixo:q=(x+(0 if f%2 else 4))%N;u=q%8;p=q//8;f=(f+1)%4 # aqui aparece a de baixo, na sombra
            t=.66-.035*(v if not baixo else 0)+(-.20 if u in(0,7) else .12 if u in(2,3) else -.05 if u in(5,6) else 0)+(r[f%4,p%8]-.5)*.2+(g[y,x]-.5)*.12
            if baixo:t=.20-(.10 if v==B[(x+(4 if (y//8)%2 else 0))%8]+1 else 0)
            elif v==B[u]:t+=.20
            elif v<2 and u not in(0,7):t-=.10-.05*v
            im[y,x]=R[int(np.clip(round(t*8),0,8))]
    return im
def _vitral(k):
    c=dict(ambar='f0b23a',azul='4a90e0',roxo='9a52e0',rubro='d84040')[k];R=rampa(c,esc=.45,cla=1.4,quente='ffffff',kq=.5);C=rampa('3a3c4a',esc=.4);a,b=np.abs(X-15.5),np.abs(Y-15.5);o=a+b;m=np.maximum(a,b)
    ch=(m>14.6)|(np.abs(o-15.5)<.8)|(np.abs(o-7)<.8)|((np.abs(a-b)<.8)&(o>15.5))|((np.minimum(a,b)<.6)&(o>7)&(o<15.5)) # o chumbo
    z=np.where(o<7,.86,np.where(o<15.5,.55+.12*(X<16)-.1*(Y>16),.36+.14*(Y<16)));im=cor(z+(ruido(3,8,2)-.5)*.22,R);al=np.where(ch,255,np.where(o<7,205,165));im=poe(im,ch,cor(tom(ch.astype(float),.5,.3,0),C));g=((X-Y)%N==5)&~ch;im=poe(im,g,R[8]);return im,al
def _lamp(c):
    R=rampa(c,esc=.62,cla=1.35,quente='ffffff',kf=.1,kq=.7);d=np.hypot(X-15.5,Y-15.5);t=1-d/24+(ruido(3,6,2)-.5)*.16;im=cor(t,R);a,b=np.abs(X-15.5),np.abs(Y-15.5);m=np.maximum(a,b);return poe(im,(np.abs(a+b-11)<.8),R[6]*.9)
def _planta(D,P):
    """de 32 em 32, feita de riscos: cada haste é (x, base, altura, curva, rampa)"""
    im=np.zeros((N,N,3));al=np.zeros((N,N),int);return im,al
def _haste(im,al,x,h,cv,R,g=1):
    for j in range(h):
        k=j/max(1,h-1);a=int(round(x+cv*k*k));w=g if k<.6 else max(1,g-1)
        for i in range(w):
            if 0<=a+i<N:im[31-j,a+i]=R[int(np.clip(2+k*6-(i>0)*1.5,0,8))];al[31-j,a+i]=255
    return a
def plantas():
    O={};z=lambda:(np.zeros((N,N,3)),np.zeros((N,N),int));r=random.Random(4)
    im,al=z();R=rampa('a4bccc',esc=.4,cla=1.3,quente='ffffff',kq=.5)
    for i in range(17):_haste(im,al,2+i*1.75,r.randint(8,18),r.choice((-4,-2,2,4)),R,2 if i%2 else 1)
    O['capim_prata']=im,al
    im,al=z();R=rampa('3c2a2c');F=rampa('ff9a2a',esc=.7,cla=1.3,quente='ffffe0',kq=.6,kf=.1)
    for x,h,c in((15,19,1),(13,13,-6),(17,14,7),(14,8,-3)):
        a=_haste(im,al,x,h,c,R,2)
        if h>9:risca(im,['..o..','.owo.','owWwo','owWwo','.owo.'],a-2,31-h-4,{'o':F[2],'w':F[5],'W':F[8]});al[31-h-4:31-h+1]=np.where(im[31-h-4:31-h+1].sum(-1)>0,255,al[31-h-4:31-h+1])
    O['broto_brasa']=im,al
    im,al=z();R=rampa('4a6a78');_haste(im,al,15,14,0,R,2);_haste(im,al,14,8,-6,R,2);_haste(im,al,17,9,6,R,2)
    D=['...............ww...............','..............wllm..............','..............wllm..............','......w.......wllm.......w......','.....wlm.....wwllmm.....wlm.....','.....wllm....wwllmm....wllm.....','......wllm...wwllmm...wllm......','......wwlm...wwllmm...wllm......','.......wllm..wwllmm..wllm.......','..ww...wwllm.wwllmm.wllmm...mm..','..wllmm.wwllmwwllmmwllmm.wwllm..','...wwllmmwwllmpppplwllmwwllmm...','.....wwllmmwlppqqppllmwllmm.....','.......wwllmpqqQQqqpwllmm.......','.........wwlppqQQqppllm.........','............mppqqppm............','..............gggg..............']
    risca(im,D,0,1,{'w':'ffffff','l':'ccd6ea','m':'8a98bc','p':'7a34c8','q':'b468ff','Q':'f4dcff','g':'d8a43a'});al[1:18]=np.where(im[1:18].sum(-1)>0,255,0);O['flor_lamina']=im,al
    im,al=z()
    for x,w,h in((3,6,11),(8,7,18),(14,8,27),(21,7,20),(26,5,12)):
        for j in range(h):
            k=j/h;l=w/2*(1 if k<.72 else (1-k)/.28);c=x+w/2
            for i in range(N):
                if abs(i+.5-c)<=max(l,.5):im[31-j,i]=hexa('ffffff' if i+.5<c-l*.3 else 'a8ccf8' if i+.5<c+l*.35 else '5c8ce0')*(.78+.22*k);al[31-j,i]=255
    O['dente_cristal']=im,al
    for n,p in(('chama_ouro','c8300c f0641a ff9a2a ffd24a fff6c0'),('chama_alma','14607c 1c98b4 3ad4e4 9af4f8 f0ffff')):
        im,al=z();p=[hexa(c) for c in p.split()];g=ruido(17,6,3,1,.7)
        for y in range(N):
            for x in range(N):
                k=(31-y)/31;a=abs(x-15.5)/16;f=1.12-k*1.05-a*a*.42+(g[y,x]-.5)*(.35+.75*k)-.25*abs(math.sin(x*.62))*k
                if f>.16:im[y,x]=p[min(4,int((f-.16)*6.2))];al[y,x]=255
        O[n]=im,al
    return O
def estandartes():
    O={}
    for k,(c,b) in dict(azul=('26509c','e4b43c'),roxo=('5a2894','cda0f4'),rubro=('a01e28','ecb040'),verde=('226840','e4d888')).items():
        R=rampa(c,esc=.42,cla=1.4);B=rampa(b,esc=.45,cla=1.2);dob=np.sin((X-4)*.62)*.13;pano=.5+dob+(ruido(9,4,2,3,.6)-.5)*.14
        for parte in('cima','meio','baixo'):
            im=cor(pano,R);m=(X>=4)&(X<28);f=np.full((N,N),99.)
            if parte=='baixo':
                f=(32-np.abs(X-15.5)*.95)-Y*1.;m&=f>0
            lado=np.minimum(X-4,27-X);bo=np.minimum(lado,f) if parte=='baixo' else lado;im=poe(im,(bo<3)&m,cor(np.where(bo<1,.4,np.where(bo<2,.75,.55))+dob,B));im=poe(im,(bo==3)&m,cor(pano-.24,R))
            if parte=='cima':
                D=['.......##.......','......#oo#......','.....#o##o#.....','....#o#..#o#....','....#o#..#o#....','....#o#oo#o#....','....#o#oo#o#....','....#o####o#....'];risca(im,D,8,14,{'#':B[6],'o':B[8]})
                im=poe(im,m&(Y>=22)&(np.abs(X-15.5)<5),cor(.62+dob,B));im=poe(im,m&(Y>=24)&(np.abs(X-15.5)<3),cor(pano-.1,R))
            if parte=='meio':
                for y0 in(3,19):
                    im=poe(im,m&(Y>=y0)&(Y<y0+2)&(lado>4),cor(.6+dob+.2*(Y==y0),B));im=poe(im,m&(np.abs(X-15.5)+np.abs(Y-y0-5.5)<4.2),cor(.6+.2*(X+Y<15.5+y0+5.5),B));im=poe(im,m&(np.abs(X-15.5)+np.abs(Y-y0-5.5)<1.6),R[8])
            if parte=='baixo':
                im=poe(im,m&(np.abs(X-15.5)+np.abs(Y-7.5)<6.2)&(np.abs(X-15.5)+np.abs(Y-7.5)>3.8),cor(.6+.2*(X+Y<23),B));im=poe(im,m&(np.abs(X-15.5)+np.abs(Y-7.5)<2.2),B[8])
            O[f'estandarte_{k}_{parte}']=im,np.where(m,255,0)
    return O
def moveis():
    O={}
    # bancada da forja
    b=_tabua('escura',4);O['bancada_baixo']=cantos(b.copy(),OURO,5);R=rampa('34304a',esc=.4,cla=1.6)
    l=b.copy();l=caixa(l,0,0,31,6,R,True,.5);l=caixa(l,0,7,31,8,OURO,True,.55);l=cantos(l,OURO,5)
    for x in(4,15,26):l[3,x]=OURO[8];l[4,x+1]=OURO[2]
    f=caixa(l.copy(),7,11,24,29,rampa('4a2c1c'),False,.3);risca(f,['..mmmmmmmmm...','.mlllllllllmm.','mlwwwwwwwwwlmm','mllllllllllmmd','mmmmmmmmmmmdd.','.ddddhhHddd...','.....hhH......','.....hhH......','.....hhH......','.....hhH......','.....hhH......','.....hhH......','.....hhH......','.....hhH......','.....hhH......'],9,13,{'m':FERRO[4],'l':FERRO[6],'w':FERRO[8],'d':FERRO[2],'h':'b07a44','H':'6a4424'});O['bancada_frente']=f
    f=caixa(l.copy(),7,11,24,29,rampa('4a2c1c'),False,.3);risca(f,['............ww','...........wpP','..........wpP.','.........wpP..','........wpP...','.......wpP....','......wpP.....','.o...wpP......','.oo.wpP.......','..oopP........','...ooo........','..hO.oo.......','.hH...........','hH............'],9,13,{'w':'ffe0ff','p':'d86cf4','P':'7a34c0','o':OURO[6],'O':OURO[3],'h':'9a6a3c','H':'5c3a20'});O['bancada_lado']=f
    c=caixa(np.zeros((N,N,3)),0,0,31,31,OURO,True,.55);c=caixa(c,3,3,28,28,rampa('1c1634',cla=2),False,.36,3);a=np.hypot(X-15.5,Y-15.5);an=np.arctan2(Y-15.5,X-15.5);c=poe(c,np.abs(a-10.5)<.7,hexa('6a52b4'));c=poe(c,(np.abs(a-7.4)<.6)&(np.sin(an*8)>-.4),hexa('4a3a8c'))
    for i,q in enumerate('f0641a 2a8cf0 5ccc22 ffd84a e6ccff c81c32 48e4d4 ff9cf4'.split()):
        x,y=int(15.5+10.5*math.cos(i*.785)),int(15.5+10.5*math.sin(i*.785));c[y:y+2,x:x+2]=hexa(q);c[y,x]=255
    e=np.abs(X-15.5)+np.abs(Y-15.5);c=poe(c,e<6,cor(.62+.3*((X+Y)<31)-.15*(X>15),rampa('b45cff',quente='ffffff',kq=.6)));c=poe(c,e<2,hexa('ffffff'));O['bancada_cima']=c
    # barril de experiência
    v=_liso('carvalho');R=rampa('8a5c30',esc=.4,cla=1.4)
    for x in range(0,32,6):v[:,x]=R[1];v[:,(x+1)%N]=R[7]
    la=v.copy()
    for y in(2,26):la=caixa(la,-1,y,32,y+3,FERRO,True,.5)
    for y in(3,27):
        for x in(4,16,27):la[y,x]=FERRO[8];la[y+1,x+1]=FERRO[1]
    G=rampa('7ad81c',esc=.4,cla=1.35,quente='ffffe0',kq=.5);d=np.hypot(X-15.5,Y-15.5);g=np.hypot(X-12,Y-12)
    def bola(im,r):im=poe(im,d<r+2,FERRO[2]);im=poe(im,(d<r+2)&(d>=r)&(X+Y<30),FERRO[6]);im=poe(im,d<r,cor(1-g/(r*1.9),G));return poe(im,g<1.6,hexa('ffffff'))
    O['barril_xp_lado']=bola(la,7);O['barril_xp_baixo']=cantos(v.copy(),FERRO,7);O['barril_xp_cima']=bola(cantos(v.copy(),FERRO,7),9)
    # mesa arcana
    b=_tabua('escura',9);O['mesa_arcana_baixo']=b;c=caixa(np.zeros((N,N,3)),0,0,31,31,OURO,True,.55);c=caixa(c,3,3,28,28,rampa('3c1e78',cla=1.6),False,.45,5);a=np.hypot(X-15.5,Y-15.5);c=poe(c,np.abs(a-11)<.6,hexa('7a52d0'));an=np.arctan2(Y-15.5,X-15.5)+math.pi/2;k=np.abs(((an/(2*math.pi/5)+.5)%1)-.5)*2;est=a<10.2-6.0*np.clip(k*1.25,0,1);c=poe(c,est,cor(.62+.24*(np.sin(an*5)>0)-.02*a,OURO));c=poe(c,a<2,hexa('eafffa'))
    for x,y in((5,5),(26,5),(5,26),(26,26)):c[y,x]=hexa('d8a8ff')
    O['mesa_arcana_cima']=c
    for n,s in(('frente',1),('lado',2)):
        f=b.copy();P=rampa('7436cc',cla=1.5)
        for y0 in(10,21):
            f=caixa(f,2,y0,29,y0+8,rampa('2a1810'),False,.3);x=3;r=random.Random(s*10+y0)
            while x<28:
                w=r.choice((2,3,3));h=r.choice((6,7,7,5));q=rampa(r.choice('c83c44 3cb45c 3c7cd8 e0a83a 9a52e0 e8e0d0 38b0a8'.split()))
                if r.random()<.12:x+=2;continue
                for i in range(w):
                    if x+i>28:break
                    for j in range(h):f[y0+7-j,x+i]=q[[7,5,2][min(i,2)] if w>2 else [6,3][i]]
                    f[y0+7-h+2,min(28,x+i)]=OURO[7]
                x+=w
        f=caixa(f,0,0,31,2,OURO,True,.58);fr=[8,7,6,5,4,5,6,7]
        for x in range(N):
            for y in range(3,fr[x%8]+1):f[y,x]=P[6-(y==3)*2-(x%8 in(3,4))*1]
            f[fr[x%8]+1,x]=OURO[6] if x%8==4 else f[fr[x%8]+1,x]*.55
        O['mesa_arcana_'+n]=f
    # lapidadora
    H,T,Q=pecas(MISTO,8,1,1.6,1,.2,.08);p=cor(tom(H,.5,.34,.4,T+(ruido(4,5,3)-.5)*.2),PEDRA)
    for n in('baixo','frente','lado'):
        f=caixa(p.copy(),0,0,31,31,PEDRA,True,.52);f=caixa(f,3,2,28,14,OURO,True,.55);f=caixa(f,5,4,26,12,rampa('1c1830',cla=2),False,.3)
        for x,q in((6,'48d8c8'),(13,'d83a50'),(20,'48c85c')):
            q=rampa(q,quente='ffffff',kq=.6);risca(f,['.abb..','abbccd','bbcccd','.bccd.','..cd..'],x,6,{'a':q[8],'b':q[6],'c':q[4],'d':q[2]})
        f=caixa(f,3,17,28,29,rampa('4c3a6c'),True,.42);f=caixa(f,5,19,26,27,rampa('2a1c44'),False,.36);f=caixa(f,9,22,22,24,FERRO,True,.6);O['lapidadora_'+n]=f
    f=caixa(p.copy(),0,0,31,31,PEDRA,True,.52);f=caixa(f,4,4,27,27,FERRO,True,.6);f=caixa(f,6,6,25,25,rampa('5a5e70'),False,.4);d=np.hypot(X-15.5,Y-15.5);an=np.arctan2(Y-15.5,X-15.5);f=poe(f,d<8,cor(.5+.2*np.cos(an+2.3)+.12*(np.round(d)%2),PEDRA));q=rampa('48d8c8',quente='ffffff',kq=.6);risca(f,['..abb...','.abbbcc.','abbbcccd','bbbccccd','.bbcccd.','..bccd..','...cd...'],12,12,{'a':q[8],'b':q[6],'c':q[4],'d':q[2]});O['lapidadora_cima']=f
    # quadro de caça
    b=_tabua('carvalho',6)
    for n in('baixo','cima','lado'):O['quadro_caca_'+n]=_tabua('carvalho',dict(baixo=6,cima=7,lado=8)[n])
    f=caixa(b,0,0,31,31,rampa('6a4424'),True,.5);f=caixa(f,2,2,29,29,rampa('5a3a22'),False,.42,7);P=rampa('ecdcb8',esc=.55,cla=1.1);t='7a5a3a'
    for x0,y0,x1,y1 in((3,3,14,19),(17,4,27,15),(4,21,13,28),(17,18,28,28)):
        f=poe(f,(X>=x0+1)&(X<=x1+1)&(Y>=y0+1)&(Y<=y1+1),f*.55);f=caixa(f,x0,y0,x1,y1,P,True,.62,x0);f[y0:y0+2,(x0+x1)//2:(x0+x1)//2+2]=hexa('d8303c');f[y0,(x0+x1)//2]=hexa('ff9a9a')
    risca(f,['.######.','########','#oo##oo#','#oo##oo#','########','.##..##.','..####..','..#.#.#.'],5,6,{'#':'3a2a34','o':'e84a4a'});f[16,5:13]=hexa('c03a40');f[17,5:10]=hexa(t);risca(f,['#.....#','.#...#.','..#.#..','...#...','..#.#..','.#...#.'],19,7,{'#':'3a2a34'});f[13,18:26]=hexa(t)
    for y in(24,26):f[y,6:12]=hexa(t)
    risca(f,['..bbb...','.bbbbb..','bbwbbbb.','bbbbbbbb','.bbbbbb.'],19,21,{'b':'3a78c8','w':'d8f0ff'});f[27,19:26]=hexa(t);O['quadro_caca_frente']=f
    # urnas
    for n,c,q in(('farao','dcaa4a','2f7fd0'),('jade','46a070','f4d058')):
        R=rampa(c,esc=.42,cla=1.35);A=rampa(q,esc=.45,cla=1.4);re=.62-np.abs(X-11)*.022+(ruido(4,8,2)-.5)*.1;f=cor(re,R)
        for y0,y1 in((6,8),(23,25)):f=poe(f,(Y>=y0)&(Y<=y1),cor(re+.1-(Y==y1)*.22,A))
        z=(Y>=11)&(Y<=20);f=poe(f,z&(np.abs((X%8)-3.5)+np.abs(Y-15.5)*.8<3.4),cor(re+.08,A));f=poe(f,z&(np.abs((X%8)-3.5)+np.abs(Y-15.5)*.8<1.4),R[8]);f=poe(f,(Y==10)|(Y==21),cor(re-.24,R));O['urna_'+n]=f
    return O
def lustra(im16,s=0,forca=1):
    """dobra um desenho de 16 sem mudar o contorno: cada ponto vira quatro, com luz, face e sombra próprias (os minérios em relevo seguem a grade de 16)"""
    a=im16.astype(float);o=np.repeat(np.repeat(a,2,0),2,1);g=a[...,:3];n=16;v=g.sum(-1)
    cima,esq,bai,dir_=[np.abs(g-q).sum(-1)>70 for q in(np.roll(g,1,0),np.roll(g,1,1),np.roll(g,-1,0),np.roll(g,-1,1))]
    for y in range(n):
        for x in range(n):
            q=lambda j,i:g[(y+j)%n,(x+i)%n]
            for j in(0,1):
                for i in(0,1):
                    viz=(q(-1 if j==0 else 1,0)+q(0,-1 if i==0 else 1))/2;c=g[y,x]*.72+viz*.28 if np.abs(viz-g[y,x]).sum()<240 else g[y,x]*(1.10 if i+j==0 else .92 if i+j==2 else 1)
                    if i+j==0 and (cima[y,x] or esq[y,x]) and v[y,x]>150:c=c*1.12+8*forca
                    if i+j==2 and (bai[y,x] or dir_[y,x]):c=c*.86
                    o[2*y+j,2*x+i,:3]=c
    return np.clip(o,0,255)
def variantes():
    """mais dois desenhos de cada tijolo, para a parede não repetir"""
    global VAR
    O={}
    for v in(1,2):
        VAR=v
        for k in PED:
            if k!='partido':O[f'tijolos_{k}_{v}']=_tij(k)
    VAR=0;return O
def tudo(le=None):
    """nome -> (cores, alfa ou None); le(nome) devolve a textura de 16 já feita"""
    O={}
    for k in PED:
        O['tijolos_'+k if k!='partido' else 'tijolos_partidos']=_tij(k);O['placa_'+k]=_placa(k);O['fuste_'+k]=_fuste(k);O['entalhado_'+k if k!='partido' else 'rocha_entalhada']=_ent(k)
    R,H,T,g=_rocha('6e6c86',3,11,1.6,.26,esc=.42);v=anda(8,2,16);im=cor(tom(H*.8+.2,.5,.34,.55,T),R);O['rocha_partida']=poe(im,v,cor(tom(H,.5,.3,.5,T)-.32,R))
    O['terra_partida']=_terra()
    for k,c,op in(('prata','a8c0cc',dict(esc=.60,cla=1.22,quente='ffffff',kq=.4)),('rubra','bc4630',dict(esc=.58,cla=1.3))):
        O[f'grama_{k}_topo']=_grama(c,3,**op);O[f'grama_{k}_lado']=_grama_lado(c,3,**op)
    for k,c,op in(('prata','94b8dc',dict(esc=.34,cla=1.35,quente='ffffff',kq=.5)),('rubro','e04e2c',dict(esc=.34,cla=1.35))):
        im,al=_folhagem(c,12,175,(2.6,4.2),**op);O['folhas_'+k]=im,np.where(al,255,0)
    R,H,T,g=_rocha('3c3448',7,8,1,.3);im=cor(tom(H,.5,.4,.6,T),R);m=(H<.12);im=brilho(im,m,'e8500c',.5);im=poe(im,m&(g>.5),hexa('ffa030'));O['meteorito']=poe(im,m&(g>.74),hexa('ffe890'))
    R=rampa('383440',cla=1.7);g=ruido(12,4,3);im=cor(.42+(g-.5)*.5+grao(3,.16),R);q=ruido(21,3,2);m=(q>.80);im=brilho(im,m&(rola(q,1,0)>.72),'ff7a1c',.4);O['cinza_viva']=im
    Q,d,dx,dy=voron(9,10,1,3);rr=np.random.default_rng(2).random(10);H=np.clip(d/3.4,0,1);im=cor(.25+H*.62+(rr[Q]-.5)*.2-np.hypot(dx,dy)*.012,rampa('ff8a20',esc=.45,cla=1.25,frio='6a0c0c',quente='fff6b0',kq=.7));im=poe(im,d<1.3,hexa('3a1412'));im=poe(im,(np.hypot(dx+1,dy+1)<1.5),hexa('fff2a8'));O['brasa_viva']=im
    H,T,Q=pecas([(0,0,16,16),(16,0,16,16),(0,16,16,16),(16,16,16,16)],4,1,2,1,0,.07);R=rampa('a4c8f0',esc=.5,cla=1.2,frio='2a4a9a',quente='ffffff',kq=.6);u,v=X%16,Y%16;f=np.where(u>v,.10,-.02)+np.where(u+v>15,-.08,.04);im=cor(tom(H,.56,.3,.4,T+f),R);im=poe(im,((u==v)|(u+v==15))&(H>.9),cor(tom(H,.74,.2,0),R));O['chao_cristal']=im
    Q,d,dx,dy=voron(15,7,.7,2);R=rampa('8c6cc4',esc=.45,cla=1.45,quente='ffffff',kq=.6);l=np.where(dx+dy*.3<0,.14,-.08);im=cor(.52+l+(np.random.default_rng(1).random(7)[Q]-.5)*.2,R);b=d<1;im=poe(im,b,R[7]);O['cristal_partido']=im,np.where(b,210,np.where(l>0,180,150))
    O['lamina_estatua']=_metal('b8c4da',5,esc=.45,cla=1.2);O['ferro_negro']=_metal('30343e',6,cla=1.8);O['ouro_velho']=_metal('d49a34',7,esc=.42,cla=1.3)
    for k in CRI:O['cristal_'+k]=_cristal(k)
    for k in('prata','rubro'):
        O['tabuas_'+k]=_tabua(k);O['tronco_'+k]=_casca(k);O[f'tronco_{k}_topo']=_topo(k);O['tronco_descascado_'+k]=_liso(k);O['alcapao_'+k]=_alcapao(k)
        for p in('cima','baixo'):O[f'porta_{k}_{p}']=_porta(k,p)
    for k in 'azul dourada escura roxa rubra verde'.split():O['telhas_'+k]=_telha(k)
    for k in 'ambar azul roxo rubro'.split():O['vitral_'+k]=_vitral(k)
    for k,c in(('cristal','6ae4f8'),('ouro','ffd45a'),('rubro','ff5a4a')):O[f'lampiao_{k}_luz']=_lamp(c)
    O.update(plantas());O.update(estandartes());O.update(moveis())
    return O
def para_png(v):
    im,al=v if isinstance(v,tuple) else (v,None);o=np.zeros((N,N,4),np.uint8);o[...,:3]=np.clip(im,0,255);o[...,3]=255 if al is None else al;o[o[...,3]==0]=0;return Image.fromarray(o)

if 'M' in globals(): # dentro do porta.py
    for _n,_v in {**tudo(),**variantes()}.items():para_png(_v).save(f'{R}assets/{M}/textures/block/{_n}.png')
    for _p in glob.glob(f'{R}assets/{M}/textures/block/veia_*.png')+glob.glob(f'{R}assets/{M}/textures/block/minerio_*.png'):
        _i=np.array(Image.open(_p).convert('RGBA'))
        if _i.shape[0]==16:Image.fromarray(lustra(_i).astype(np.uint8)).save(_p)
    for _k in PED:
        if _k=='partido':continue
        for _v in(1,2):w(f'assets/{M}/models/block/tijolos_{_k}_{_v}.json',{'parent':'minecraft:block/cube_all','textures':{'all':f'{M}:block/tijolos_{_k}_{_v}'}})
        w(f'assets/{M}/blockstates/tijolos_{_k}.json',{'variants':{'':[{'model':f'{M}:block/tijolos_{_k}','weight':4},{'model':f'{M}:block/tijolos_{_k}_1','weight':1},{'model':f'{M}:block/tijolos_{_k}_2','weight':4}]}})
    for _k in('grama_prata','grama_rubra','terra_partida'):w(f'assets/{M}/blockstates/{_k}.json',{'variants':{'':[{'model':f'{M}:block/{_k}',**({'y':_g} if _g else {})} for _g in(0,90,180,270)]}})
