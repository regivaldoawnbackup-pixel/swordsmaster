# 6.8: o desenho de cada arma. Formatos e cores próprios do SwordMasters.
from tela import *
# aço (7 tons), luz (3), cabo (3)
EL={k:tuple(R(x) for x in v) for k,v in dict(
 fogo=('1f1016 48181c 7c2820 b4461f e88636 ffcb7c fff5d8','e8501a ff9a2c ffe88a','2c1a1c 5a2a24 8c4630'),
 raio=('16142c 2a2a58 444890 6c78c8 a2b2f0 d8e2ff ffffff','e0a010 ffdc3a fffbc0','1c1a34 34305e 544c90'),
 agua=('0d1a32 16365e 20609c 3894cc 74cbea bff0fa f6ffff','18b8d8 6cf0ec e4ffff','122036 1e3e60 34648c'),
 vento=('13282c 204e4c 388072 64b698 a0e0be d6f8e0 fcfffa','2cd89c 84ffcc eafff2','2c3438 505c5e 84908c'),
 sangue=('18080f 3a0c1a 6a1226 a21a32 d43c4a f49088 ffe8de','c80c30 ff3a50 ffb0a4','1c0e14 3e1820 662834'),
 luz=('3c2c30 70543f ab8a5a dcbd80 f4e2b0 fff8e0 ffffff','f0a820 ffd854 fff8c8','4a2c28 80503a b48458'),
 terra=('1b191c 36322f 585046 80745c aa9c78 d2c69e f2ead0','3ca030 84e04c dcffa0','2a2018 4e3a28 7a5c3c'),
 dragao=('1a0812 420e1c 74162a a82c30 d05c3c f0a468 ffeac0','e8480e ff8a24 ffe07a','241018 4c1c24 7c3430'),
 gelo=('18264a 2a4a84 4680bc 7ab6e0 b0e0f6 def8ff ffffff','38b8f0 90ecff f0ffff','202c50 38508a 5c80ba'),
 veneno=('121c16 243c20 40662a 6a9a34 a0cc50 d8f090 fbffe0','5cc81c b0ff3c f0ffa8','201828 3e2c50 644a80'),
 sombra=('0b0912 191426 2c2442 4a3c6a 7664a4 b09cd8 ece2ff','8420e0 c05cff f0c0ff','120e1c 281e3c 463664'),
 caos=('1b0a22 3e124e 701e7a aa369a de6cb6 fab4d4 fff2f8','f08010 ffc02c fff4a0','200e2c 441c54 703488'),
 supremo=('0e1a28 1a3a4c 2a6674 469c9c 86d2c6 cef4e6 ffffff','10c8c0 60ffe0 e8fff8','221c30 443a5e 74689a'),
 vazio=('090d14 12222c 1e4046 306a66 589c8e a0d8c4 ecfff4','6a30e8 a474ff e4ccff','0e141c 1e2c36 384c56'),
 wither=('121014 26242a 433f48 69646c 98928e cac2b2 f6eeda','c01820 ff4038 ffb498','181416 342c2c 584c48'),
 astral=('1a1638 382e72 5c50ac 8c84dc bcbaf8 e4e6ff ffffff','e060d8 ff9cec ffe4fc','201840 40307a 6a54b4')).items()}
_F=R('12121a 262835 434859 6f778c a6afc3 dbe2ee ffffff')
for _k,(_a,_b,_c) in list(EL.items()):EL[_k]=(_a*(1-_m)+_F*_m if (_m:=dict(luz=.12,gelo=.08,terra=.15,wither=.25,sombra=.1,astral=.2,vazio=.2,dragao=.25).get(_k,.36)) else _a,_b,_c)
METAL=[None]+[R(x) for x in('221f26 45424c 6c6a74 9a9aa2 cccdd0','2a1610 5a301c 92542a c88444 f0bc78','20242e 465062 7a889c b4c2d0 f0f6fa','2a1812 5e3c22 987036 cda258 f3dfa4','2e1814 6e4420 b07e30 e6b850 fff2bc')]
PROPRIO=dict(gelo=R('1e2a4a 48608c 8098c0 bcd0ea f8fcff'),sombra=R('100c1a 2a2040 4c3c70 7c68a8 c0acec'),wither=R('2a221e 5a4c40 928068 c8b898 f8f0d8'),vazio=R('0e1220 262e48 465278 7484ae bccaea'),veneno=R('1c1028 40265c 6a4490 9c74c4 dcbcf4'),sangue=R('1c1014 40282c 6e484a a47a74 e8c4b4'))
def metal(e,n):
    if e in PROPRIO and n>2:return PROPRIO[e] if n<5 or e in('gelo','sombra') else (PROPRIO[e]*.45+METAL[5]*.55)
    return METAL[n]
# ---------- lâminas: comprimento, eixo, costas, fio ----------
def dente(t,n,f=.75):
    k=(t*n)%1;return k/f if k<f else (1-k)/(1-f)
ponta=lambda t,a,p=1.4:1 if t<a else max(0,1-((t-a)/(1-a))**p)
corte=lambda t,a:1 if t<a else max(0,1-(t-a)/(1-a)) # ponta em chanfro
def marcas(e,t0=.06,t1=.74):
    """o sinal do elemento gravado na lâmina: linhas de (t, posição de -1 a 1)"""
    D=t1-t0;T=lambda k:t0+D*k
    if e=='fogo':return [[(T(0),0),(T(.18),0),(T(.26),-.45),(T(.50),-.45),(T(.58),0),(T(.84),0),(T(.9),-.4),(T(1),-.4)]]
    if e=='raio':return [[(T(k/7),(-.45,.4)[k%2]) for k in range(7)]]
    if e=='agua':return [[(T(k/24),-.15+.42*sin(k*.62)) for k in range(24)]]
    if e=='vento':return [[(T(0),-.2),(T(.34),-.2)],[(T(.42),-.2),(T(.72),-.2)],[(T(.80),-.2),(T(.95),-.2)]]
    if e=='sangue':return [[(T(0),-.35),(T(.42),-.35)],[(T(.50),-.35),(T(.74),-.35)],[(T(.82),-.35),(T(.92),-.35)]]
    if e=='luz':return [[(T(0),0),(T(1.),0)],[(T(.30),-.5),(T(.30),.5)],[(T(.62),-.4),(T(.62),.4)]]
    if e=='terra':return [[(T(0),-.2),(T(.12),.3),(T(.26),.0),(T(.4),.4),(T(.6),-.1),(T(.78),.2)],[(T(.26),0),(T(.36),-.6)],[(T(.6),-.1),(T(.7),-.6)]]
    if e=='dragao':return [[(T(a),-.55),(T(a+.09),0),(T(a),.55)] for a in(.02,.22,.42,.62,.82)]
    if e=='gelo':return [[(T(0),0),(T(.92),0)]]+[[(T(a),0),(T(a+.10),s*.55)] for a in(.18,.44,.70) for s in(1,-1)]
    if e=='veneno':return [[(T(a),u)]*2 for a,u in((0,0),(.10,-.4),(.2,.3),(.34,-.1),(.48,.4),(.56,-.35),(.70,.1),(.84,.4),(.95,0))]
    if e=='sombra':return [[(T(k/20),.4*sin(k*.55)*(1-k/26)) for k in range(20)]]
    if e=='caos':return [[(T(0),-.4),(T(.2),-.4),(T(.2),.3),(T(.42),.3),(T(.42),-.3),(T(.66),-.3),(T(.66),.35),(T(.86),.35)]]
    if e=='supremo':return [[(T(0),0),(T(.98),0)]]+[[(T(a),-.5),(T(a+.07),0),(T(a),.5)] for a in(.12,.40,.68)]
    if e=='vazio':return [[(T(a),-.35),(T(a+.05),.1),(T(a+.13),.1),(T(a+.18),-.35)] for a in(.05,.36,.67)]
    if e=='wither':return [[(T(a),-.6),(T(a),.6)] for a in(0,.16,.32,.48,.64,.80)]
    return [[(T(a),u)]*2 for a,u in((0,0),(.15,.35),(.28,-.35),(.45,.1),(.6,-.3),(.74,.35),(.92,0))]+[[(T(.0),0),(T(.15),.35)],[(T(.45),.1),(T(.6),-.3)]]
class Aco:
    """a rampa da lâmina; na fusão, as duas cores se derretem uma na outra"""
    def __init__(s,a,b=None,c=None):s.a,s.b,s.c=a,b,c
    def cor(s,v,t,u):
        k=np.clip(np.rint(v),0,6).astype(int);A=s.a[k]
        if s.b is None:return A
        o=np.clip((t-.42+.13*np.sin(u*1.7+t*19)+.07*np.sin(t*47-u))/.34+.5,0,1);w=np.rint(o*4)/4;w=(.12+.78*w)[...,None]
        o=A*(1-w)+s.b[k]*w
        if s.c is not None:z=(np.clip((t-.68)*5,0,1)*.8)[...,None];o=o*(1-z)+s.c[k]*z
        return o
def lamina(p,s0,L,f,aco,um=True,alt=3,vao=None,claro=0,escura=False):
    """f(t)->(eixo,costas,fio). Devolve onde(t,c) para pôr sinais em cima"""
    M=200;Ts=np.linspace(0,1,M);F=np.array([f(x) for x in Ts]);t=np.clip((p.S-s0)/L,0,1);k=(t*(M-1)).astype(int);cen,a,b=F[k,0],F[k,1],F[k,2];d=p.U-cen
    m=(p.S>=s0)&(p.S<=s0+L)&(d>=-a-.05)&(d<=b+.05)&(a+b>.35);c=np.where(d<0,d/np.maximum(a,.3),d/np.maximum(b,.3))
    if vao is not None:m&=~vao(t,d)
    q=np.pad(m,1);fd=~q[1:-1,2:]|~q[:-2,1:-1];fe=~q[1:-1,:-2]|~q[2:,1:-1] # borda do fio e das costas
    if um:v=np.where(d<-.35*a,1.3,np.where(d<.30*b,2.1,3.7));v=np.where(fe,.8,v);v=np.where(fd,5.5,v)
    else:v=np.where(d<-.4,3.8,np.where(d>.4,2.0,1.0));v=np.where(fd,3.0,v);v=np.where(fe,5.5,v)
    v=v+1.5*t-.55+claro+np.where((np.round(p.S*1.0+p.U*.0)%13<2)&(t>.12),.8,0) # luz crescendo para a ponta e um reflexo de tempos em tempos
    if escura:v=np.where(fe|fd,v,v-1.4)
    al=np.where(fd|fe,2,alt);p.por(m,aco.cor(v,t,p.U),al)
    def onde(x,c):e,g,h=F[int(min(1,max(0,x))*(M-1))];return s0+L*x,e+c*(g if c<0 else h)
    onde.m=m;onde.t=t;onde.f=f;return onde
def grava_marca(p,o,e,luz,n,t0=.07,t1=.72,w=.36):
    if n<2:return
    fim=t0+(t1-t0)*(0,.45,.70,.88,1)[n-1]
    for L in marcas(e,t0,t1):
        L=[q for q in L if q[0]<=fim]
        if not L:continue
        P=[o(*q) for q in L];P=P*2 if len(P)==1 else P;m=p.risco(P,max(w,.51))&o.m
        x=(p.S-o(0,0)[0])/max(1,o(1,0)[0]-o(0,0)[0])/max(fim,.1);c=np.where((x<(.0 if n<4 else .38))[...,None],luz[2],np.where((x<.78)[...,None],luz[1],luz[0]));p.brilha(m,c)
# ---------- guardas ----------
def guarda(p,e,s,m,g,luz,n,w=1.):
    n_=n
    """cada elemento tem a sua; o nível abre mais peças"""
    q=(n-1)/4;X=lambda P:[(s+a,b*w) for a,b in P];P_=lambda P,alt=5,r=m:[p.relevo(p.poly(X([(a,b*z) for a,b in P])),r,alt) for z in(1,-1)]
    if e=='fogo':
        P_([(-1,0),(-1,3.2),(1.4,5+q*1.6),(4.4+q*2,5.2+q*1.6),(1.8,3.6),(1.6,0)])
        if n>3:P_([(-1,1),(-3.6,3),(-4.6,5.6),(-1,4)])
    elif e=='raio':
        P_([(-1,0),(-1,2.6),(-2.6,3.0),(.4,6.4+q*2),(-.2,4.2),(2.2,4.0),(1.4,0)])
        if n>3:P_([(1,1),(3,2.6),(2.4,3.6),(6.4,4.4),(3,1.6)])
    elif e=='agua':
        p.relevo(p.disco(s,0,3.2+q*.6)&(abs(p.S-s)<=1.6),m)
        if n>2:P_([(-.4,2.4),(-1.6,4.4),(.4,6.4+q),(3,5.6+q),(1.4,5),(.6,3.8),(1.4,2.4)])
    elif e=='vento':
        P_([(-.8,0),(-.8,3.4),(-3.2-q*2,5.6+q),(1.0,4.6+q),(1.0,0)])
        if n>2:P_([(.6,1.2),(2.4,3),(5.2+q*2,3.2+q),(2.6,1.2)])
    elif e=='sangue':
        P_([(-1,0),(-1,2.6),(1,4.8+q),(5+q*2.4,4.4+q*.6),(2.2,3),(1.4,0)])
        if n>2:P_([(-.6,1.6),(-3.4-q,3.6+q),(-1.6,4),(0,3)])
    elif e=='luz':
        P_([(-1.1,0),(-1.1,4),(.6,7+q*2),(5+q*3,8+q*2),(3,5.6),(1.2,4),(1.2,0)])
        if n>2:P_([(1,1.2),(3.2,4.2),(8+q*3,5.6+q),(5,2.8),(2,1)],4)
        if n>3:P_([(-1,2),(-3,5),(-1.4,8.2),(-.4,4)],4)
    elif e=='terra':
        P_([(-1.8,0),(-1.8,5.2+q),(2.2,5.2+q),(2.2,0)],6)
        if n>2:P_([(-2.6,4.2+q),(-2.6,7.0+q),(3,7.0+q),(3,4.2+q)],7)
    elif e=='dragao':
        P_([(-1.4,0),(-1.4,3),(.6,6.2),(5.6+q*3,7+q*1.4),(8+q*3,5.4+q),(4.6,5),(2.4,3.4),(2,0)],6)
        if n>2:P_([(-1,1.6),(-3.6,4),(-4.4-q,7.4+q),(-1.4,5)],5)
    elif e=='gelo':
        for a,b,c in((-.4,6.6+q*2,1.5),(2.8+q*2,4.6+q,1.1),(-3.4-q,4.6+q,1.1))[:1 if n<3 else 3]:
            for z in(1,-1):p.relevo(p.poly([(s+.9,.6*z),(s+a+c*.6,b*.62*z),(s+a,b*z),(s+a-c*.9,b*.55*z),(s-.9,.6*z)]),m,5)
    elif e=='veneno':
        P_([(-1,0),(-1,2.6),(-3.4-q*2,4.6+q),(-1.2,6+q),(1.4,4.4),(1.4,0)])
        if n>2:P_([(1,2),(2.4,4.4),(5+q*2,5.4+q),(2.8,2.4)])
    elif e=='sombra':
        P_([(-1.2,0),(-1.4,3.6),(1.4,6.4+q),(6.4+q*2.6,6.2+q),(9+q*2.6,3.4),(6,4.6),(2.8,4.2),(1.6,2.6),(1.4,0)])
        if n>3:P_([(-1,2.6),(-3.4,4.6),(-3,6.4),(0,4.8)])
    elif e=='caos':
        p.relevo(p.poly(X([(-1,0),(-1,3),(3.4+q*3,8+q*2),(2.4,3.6),(1.6,0)])),m);p.relevo(p.poly(X([(-1.6,0),(-3.4-q*2.4,-7-q*2),(-.6,-5),(1.4,-3),(1.4,0)])),m)
        if n>2:p.relevo(p.poly(X([(1,-1),(5+q*2,-4.6),(2,-3.4),(0,-1.6)])),m,4);p.relevo(p.poly(X([(-1,1),(-4.6,4),(-1.6,3.6)])),m,4)
    elif e=='supremo':
        for a,b in((3+q*3,8+q*2),(-1,7.6+q*2),(-4-q,5+q)):P_([(1.2,0),(a*.5+1.2,b*.55),(a,b),(a*.5-1,b*.5),(-1.2,0)],5)
    elif e=='vazio':
        P_([(-1,0),(-1.4,4),(-.4,6.2+q),(4+q*2,6+q),(2.6,3.4),(1.4,0)]);
    elif e=='wither':
        P_([(-1.2,0),(-1.2,3),(-.4,6.6+q),(1.8,6.6+q),(1.2,3),(1.2,0)])
        if n>2:P_([(-2,5.4+q),(-1,7.8+q),(2.6,7.8+q),(3.2,5.4+q)],6)
    else: # astral
        P_([(-.8,0),(-.4,3),(-3,4.6),(.2,5),(1.2,8+q),(2,4.8),(4.8+q,4),(1.6,2.6),(1.4,0)])
    p.relevo(p.poly(X([(-2,0),(0,-2.1),(2.6,0),(0,2.1)])),m,6)
    if n>1:p.gema(s,0,g,.55 if n<3 else 1.05,7)
# ---------- katanas ----------
KATANAS=('fogo','raio','agua','vento','sangue')
TAM=(.80,.86,.91,.96,1.)
def curva_k(e,t):
    """a linha de cada katana: sabre que abre, reta, clássica, longa e arqueada, e a que dobra na ponta"""
    if e=='fogo':return -3.6*t**2.2+.9*sin(pi*t)
    if e=='raio':return -.9*t*t
    if e=='agua':return -3.6*t*t+.5*t
    if e=='vento':return -6.0*t**1.8+.9*t
    return -.5*t if t<.70 else -.35-13*(t-.70)**1.3 # sangue
def larg_k(e,t,n):
    g=(n-1)/4;p=corte(t,.95);q=corte(t,.86)
    if e=='fogo':return (.95+.35*max(0,1-abs(t-.76)*6))*p,(1.05+(.45+.3*g)*exp(-((t-.70)/.18)**2))*q
    if e=='raio':return 1.0*p,1.05*corte(t,.93)
    if e=='agua':return .95*p,(1.15+.2*g)*q
    if e=='vento':return .85*p,1.0*q
    return .9*p,(1.05+.25*g*(t>.70))*q
def tsuba(p,e,s,m,lz,n):
    P=lambda L,alt=5,r=m:p.relevo(p.poly([(s+a,b) for a,b in L]),r,alt);g=(n-1)/4;h=2.5+.7*g
    if e in('fogo','dragao'): # cruz curva
        for z in(1,-1):P([(-.8,0),(-.8,2*z),(.6,(h+1.)*z),(2.2+g,(h+1.4)*z),(1.2,1.6*z),(.9,0)])
    elif e in('raio','luz','supremo'): # travessa em degrau
        P([(-.7,-h),(.8,-h),(.8,h),(-.7,h)]);n>2 and [P([(.2,(h-.6)*z),(2.4+g,(h-.2)*z),(.6,(h+.9)*z)]) for z in(1,-1)]
    elif e in('agua','gelo'): # disco de perfil
        P([(-.8,-h),(.8,-h),(.8,h),(-.8,h)]);P([(.6,-1.5),(2.2,-1.2),(2.2,1.2),(.6,1.5)],4)
        if n>3:p.brilha(p.risco([(s,-h+.4),(s,-h+.5)],.51),lz[1]);p.brilha(p.risco([(s,h-.4),(s,h-.5)],.51),lz[1])
    elif e in('vento','astral'): # assimétrica, varrida
        P([(-.8,0),(-2.-g,-h-.6),(-.6,-h-.9),(.8,-1),(.8,0)]);P([(-.8,0),(-.4,h),(1.8+g,h+1.),(.9,0)])
    elif e in('sangue','sombra','vazio'): # gancho
        P([(-.8,-h+.4),(.8,-h+.4),(.8,h),(-.8,h)]);P([(.4,h-.9),(3+g*1.6,h+.7),(.2,h+1.1)])
        if n>3:P([(-.4,-h+1.2),(-3,-h-.4),(-.2,-h-.4)])
    elif e in('terra','wither'):P([(-1.1,-h),(1.2,-h),(1.2,h),(-1.1,h)],6)
    else: # veneno, caos
        P([(-.8,-h-.6),(1.,-h+.6),(1.,h-.6),(-.8,h+.6)])
    if n>1:p.gema(s,0,lz,.55,6)
def mistura_forma(b,t,k=1.):
    """o jeito do segundo elemento na lâmina do primeiro: (costas, fio)"""
    if t>.84 or t<.05:return 0,0
    f=k*min(1,(t-.05)*8)*min(1,(.84-t)*8);d=lambda n,q=.8:dente(t,n,q);u=lambda c,l:max(0,1-abs(t-c)/l)
    a,c=dict(fogo=(.8*d(4),0),raio=(.7*(int(t*6)%2),0),agua=(0,.35+.35*sin(t*18)),vento=(-.2,.1),sangue=(0,.9*d(4,.25)),luz=(.35*u(.12,.1),.5*u(.12,.1)),terra=(.5*(int(t*5)%2),.4),dragao=(1.1*d(3,.75),0),gelo=(.9*u(.3,.07)+.8*u(.6,.07),.9*u(.45,.07)),veneno=(0,.8*exp(-((t-.64)/.14)**2)),sombra=(.9*u(.10,.08),.9*u(.10,.08)),caos=(.8*(int(t*7)%3==1),.7*(int(t*7)%3==2)),supremo=(.3,.4),vazio=(1.0*u(.72,.10),0),wither=(.7*(int(t*11)%2),0),astral=(.7*u(.25,.06)+.6*u(.55,.06),0))[b];return a*f,c*f
def fio_de_luz(p,o,e,lz,n,u=0.):
    """o filete aceso no meio da lâmina: cresce com o nível, no ritmo do elemento"""
    if n<2:return
    fim=(0,.34,.52,.70,.86)[n-1];T=np.linspace(.03,fim,160);m=np.zeros_like(o.m)
    for t in T:
        k=t*18
        if e=='raio':q=(1.8*abs(2*((k*.30)%1)-1)-.9)*(.6 if o(.3,1)[1]-o(.3,-1)[1]<3 else .42);on=True
        elif e=='agua':q=.42*sin(k*1.1);on=True
        elif e=='vento':q=0;on=k%6<4.6
        elif e=='sangue':q=.62;on=True
        elif e=='veneno':q=.1;on=k%2.4<1.1
        elif e=='wither':q=0;on=k%2.2<1.2
        elif e in('terra','caos'):q=(-.3,.35,.05)[int(k*.55)%3];on=True
        elif e in('gelo','astral'):q=0;on=k%4.4<3.4
        else:q=u;on=True
        if on:m|=(np.hypot(p.S-o(t,q)[0],p.U-o(t,q)[1])<=.5)
    m&=o.m;x=((p.S-o(0,0)[0])/(o(fim,0)[0]-o(0,0)[0]))[...,None];p.brilha(m,np.where(x<.30,lz[2],np.where(x<.80,lz[1],lz[0])))
def cabo_k(p,s0,s1,w,r,m,n):
    """cabo comprido e fino: fita trançada, ponteira e anel"""
    k=(p.S>=s0)&(p.S<=s1)&(abs(p.U)<=w);q=np.round(p.S).astype(int)%4;v=np.where(q<1,2,np.where(p.U<-.2,1,0));cl=r.copy();cl[2]=r[2]*.7+m[3]*.3;p.por(k,cl[v],4)
    p.relevo((p.S>=s0-1.6)&(p.S<=s0+.6)&(abs(p.U)<=w+.35),m,5);p.relevo((p.S>=s1-1.6)&(p.S<=s1)&(abs(p.U)<=w+.1),m,5)
def _acos(e,n,b,c):A=EL[e][0];return Aco(A if n>1 else A*.45+_F*.55,EL[b][0] if b else None,EL[c][0] if c else None)
def katana(e,n,b,enc=1.):
    p=Tela(64);q=b or e;lz=EL[q][1];m=metal(q,n);s1=17;L=46*TAM[n-1]*enc
    def f(t):
        a,c=larg_k(e,t,n)
        if b:x,y=mistura_forma(b,t,.8);a+=x;c+=y
        return curva_k(e,t),a,c
    o=lamina(p,s1,L,f,_acos(e,n,b,None),True,3);fio_de_luz(p,o,q,lz,n);cabo_k(p,3,s1,.75,EL[e][2],m,n);tsuba(p,q,s1,m,lz,n)
    if n>2:p.gema(2.6,0,lz,.55,6)
    return p
# ---------- espadas ----------
COMP=dict(luz=44,terra=44,dragao=46,gelo=42,veneno=42,sombra=44,caos=43,supremo=46)
def forma(e,t,n):
    """(eixo, costas, fio) da lâmina do elemento e na altura t"""
    g=(n-1)/4;u=lambda c,l:max(0,1-abs(t-c)/l)
    if e=='luz':w=(1.9-.45*t)*ponta(t,.84,1.2);return 0,w,w # afina reta até a ponta
    if e=='gelo':w=(1.75+(.9*g)*(u(.16,.07)+.8*u(.38,.06)+.6*u(.60,.05)))*ponta(t,.64,1.1);return 0,w,w
    if e=='sombra':return -4.2*max(0,t-.72)**1.0*(t>.72)*1.5,(1.5+(.7*g)*dente(t+.1,4,.8)*(t<.75)+.3)*corte(t,.96),(1.6-.3*t+1.3*g*u(.90,.07))*corte(t,.90) # gancho
    if e=='dragao':return -1.6*t*t,(2.0+(1.1*g)*dente(t+.06,4,.75)*(.05<t<.84))*corte(t,.95),(2.1+.3*sin(pi*t)+1.5*g*u(.88,.08))*corte(t,.90)
    if e=='veneno':return -2.2*t*t+.7*sin(pi*t),1.5*corte(t,.94),(1.3+1.5*t**1.3)*corte(t,.88) # cutelo que abre
    if e=='terra':return 0,2.9*(1 if t<.95 else .8),3.1*corte(t,.93) # montante de lajes
    if e=='caos':return (1.6*sin(pi*min(1,t/.55)) if t<.55 else -7.*(t-.55)**1.1),(1.6+.9*g*u(.50,.06))*corte(t,.93),(1.7+.9*g*u(.16,.06))*corte(t,.84) # quebrada no meio
    if e=='supremo':w=2.35+.2*g;return 0,w*corte(t,.90),w*corte(t,.90)
    raise KeyError(e)
GUME=('veneno','dragao','sombra','caos')
def espada(e,n=5,b=None,c=None,enc=1.):
    if e=='vazio':return foice(e,n,b)
    if e=='wither':return tridente(e,n,b)
    if e=='astral':return lanca(e,n,b)
    if e in KATANAS:p=katana(e,n,b,enc)
    else:
        p=Tela(64);q=b or e;lz=EL[q][1];m=metal(q,n);s1=15;L=COMP[e]*TAM[n-1]*enc;larga=e in('terra','supremo','dragao')
        def f(t):
            x,a,h=forma(e,t,n)
            if b:u,y=mistura_forma(b,t);a+=u;h+=y
            return x,a,h
        vao=None
        if e=='terra':vao=lambda t,d:(abs(d-.2)<.45)&(t>.66)
        if e=='supremo':vao=lambda t,d:(abs(d)<.45)&(t>.36)&(t<.80)
        o=lamina(p,s1,L,f,_acos(e,n,b,c),e in GUME,3,vao,escura=e=='sombra' and not b)
        if e=='terra': # faixas que prendem as lajes
            for x in np.linspace(.12,.52,(1,2,3,4,4)[n-1]):
                a,z=o(x,-1),o(x,1);p.relevo(p.poly([(a[0]-.7,a[1]-.5),(a[0]+.7,a[1]-.5),(z[0]+1.5,z[1]+.4),(z[0]+.1,z[1]+.4)]),metal('wither' if n<3 else e,n)*.75,5)
        if e=='supremo' and n>1:
            for x in np.linspace(.44,.72,(1,2,3,3)[n-2]):p.gema(o(x,0)[0],0,lz,.55,4)
        fio_de_luz(p,o,q,lz,n if e!='supremo' or b else min(n,2))
        if c:
            for k,x in enumerate((EL['vento'][1],EL['sangue'][1])):p.brilha(p.risco([(s1+3+L*t,1.5*sin(t*12+k*pi)) for t in np.linspace(0,.78,60)],.5)&o.m,x[1])
        cabo_k(p,4,s1,1.05 if larga else .75,EL[e][2],m,n)
        if q in('veneno','vento'):
            p.relevo(p.disco(3.2,0,2.1)&~p.disco(3.2,0,.95),m,4)
        else:
            p.relevo(p.disco(3.,0,1.45),m,5)
            if n>2:p.gema(3.,0,lz,.55,6)
        guarda(p,q,s1,m,lz,lz,min(n,3) if n<5 else 4,.62 if not larga else .74)
    p.contorno();x=p.imagem().getbbox();return p if max(x[2]-x[0],x[3]-x[1])<=64 else espada(e,n,b,c,enc*.98) # cabe no ícone
# ---------- cabos longos ----------
def haste(p,e,n,s1,m,lz,s0=4,w=.95):
    r=EL[e][2];k=(p.S>=s0)&(p.S<=s1)&(abs(p.U)<=w);v=np.where((np.round(p.S)%9<1),2,1);v=np.where(p.U<-.4,2,v);v=np.where(p.U>.4,0,v);p.por(k,r[v],4);g=k&(p.S>s0+13)&(p.S<s0+24);p.por(g,(r*.6+m[1:4]*.4)[np.where((p.i.astype(int)//2)%2==0,2,0)],5,sep=False)
    for s in([s0+12,s0+25] if n<3 else [s0+12,s0+25,s1-8]):p.relevo((abs(p.S-s)<=.8)&(abs(p.U)<=1.7),m,5)
    p.relevo(p.poly([(s0+2,-1.6),(s0+2,1.6),(s0-3,0)]),m,5)
    if n>2:p.gema(s0+.6,0,lz,.6,6)
def nova_longa(e,n,b):
    q=b or e;return Tela(80),Aco(EL[e][0],EL[b][0] if b else None),metal(q,n),EL[q][1],TAM[n-1],q
def foice(e,n=5,b=None,m_=None,N=80,Y=50,f=1.):
    p,aco,m,lz,k,q=nova_longa(e,n,b);p=Tela(N);k*=f;m=m if m_ is None else m_;haste(p,e,n,Y+3,m,lz)
    def lua(P0,P1,P2,P3,w,alt=3,cor=None,claro=0):
        T=np.linspace(0,1,120);B=np.array([((1-t)**3*np.array(P0)+3*(1-t)**2*t*np.array(P1)+3*(1-t)*t*t*np.array(P2)+t**3*np.array(P3)) for t in T],float);D=np.hypot(p.S[...,None]-B[:,0],p.U[...,None]-B[:,1]);i=D.argmin(-1);d=D.min(-1);t=T[i];W=np.array([w(x) for x in T])[i];mm=d<=W
        tg=np.gradient(B,axis=0)[i];lado=((p.S-B[i,0])*tg[...,1]-(p.U-B[i,1])*tg[...,0])/np.maximum(np.hypot(*np.moveaxis(tg,-1,0)),1e-6);u=lado/np.maximum(W,.4);qd=np.pad(mm,1);bo=~(qd[:-2,1:-1]&qd[2:,1:-1]&qd[1:-1,:-2]&qd[1:-1,2:])
        v=np.where(u<-.1,4.2,np.where(u<.35,2.6,1.4));v=np.where(bo&(u<0),5.6,v);v=np.where(bo&(u>=0),1,v)+1.2*t-.4+claro+np.where(np.round(t*30)%8<1,.8,0);p.por(mm,aco.cor(v,t,p.U) if cor is None else cor[np.clip(np.rint(v),0,len(cor)-1).astype(int)],np.where(bo,2,alt));return mm,t,u,B,tg
    c=-1;Z=lambda s,u:(Y+s*k,u*k*1.)
    mm,t,u,B,_=lua(Z(0,1),Z(14,-5),Z(13,-23),Z(-9,-25),lambda t:(3.3+.6*sin(pi*t))*(1-t**2.4)+.25)
    if n>1:
        nn=np.gradient(B,axis=0);nn/=np.linalg.norm(nn,axis=1)[:,None]+1e-9;P=[];ma=marcas(q,.10,.72)
        for L in ma:
            L=[x for x in L if x[0]<.10+.62*(0,.5,.7,.9,1.01)[n-1]]
            if L:
                P=[B[int(a*119)]+np.array([nn[int(a*119)][1],-nn[int(a*119)][0]])*h*2.2 for a,h in L];P=P*2 if len(P)==1 else P;x=p.risco(P,.51)&mm;p.brilha(x,np.where(((p.i+p.j)%5<2)[...,None],lz[2],lz[1]))
    if n>2:lua(Z(-1,1),Z(4,-6),Z(0,-14),Z(-9,-16),lambda t:1.15*(1-t)+.3,2,claro=-1.2)
    lua(Z(1,0),Z(4,5),Z(9,7),Z(13,6),lambda t:2.3*(1-t)+.25)
    if n>3:lua(Z(-3,0),Z(-3,5),Z(-6,8),Z(-10,8),lambda t:1.4*(1-t)+.25,cor=m)
    p.relevo(p.poly([(Y+a*(.5+.5*f),b*(.4+.6*f)) for a,b in((-6,-1.5),(-3,-2.8),(3,-2.6),(7,0),(3,2.6),(-3,2.8),(-6,1.5))]),m,6);p.gema(Y,0,lz,1. if n<4 else 1.6,7);p.contorno();return p
def reta(p,s0,L,w,aco,alt=3,um=False,cen=lambda t:0):return lamina(p,s0,L,lambda t:(cen(t),*w(t)),aco,um,alt)
def tridente(e,n=5,b=None):
    p,aco,m,lz,k,q=nova_longa(e,n,b);Y=48;haste(p,e,n,Y,m,lz);g=(n-1)/4
    for z in(1,-1):
        L=22*k;x=lambda t,z=z:z*(1.5+7.4*min(1,t*3.2)**.7-1.6*max(0,t-.4));reta(p,Y,L,lambda t:((1.35+.9*g*(z<0)*max(0,1-abs(t-.68)*9))*ponta(t,.72,1.2),(1.35+.9*g*(z>0)*max(0,1-abs(t-.68)*9))*ponta(t,.72,1.2)),aco,3,False,x)
        if n>2:p.relevo(p.poly([(Y-1,1*z),(Y-4,4*z),(Y-10-g*3,4.6*z),(Y-6,2.4*z),(Y-4,.8*z)]),m,5)
    o=reta(p,Y,27*k,lambda t:((1.5+.9*exp(-((t-.62)/.16)**2))*ponta(t,.66,1.1),)*2,aco);grava_marca(p,o,q,lz,n,.12,.72)
    p.relevo(p.poly([(Y-4,-1.7),(Y-1,-4.6),(Y+3,-4.2),(Y+1.8,0),(Y+3,4.2),(Y-1,4.6),(Y-4,1.7)]),m,6);p.gema(Y-.4,0,lz,.8 if n<3 else 1.4,7);p.contorno();return p
def lanca(e,n=5,b=None):
    p,aco,m,lz,k,q=nova_longa(e,n,b);Y=45;haste(p,e,n,Y,m,lz);g=(n-1)/4
    o=reta(p,Y+1,29*k,lambda t:((1.7+2.3*exp(-((t-.34)/.17)**2)+(1.3*g)*max(0,1-abs(t-.12)*14))*ponta(t,.40,1.15),)*2,aco);grava_marca(p,o,q,lz,n,.10,.74)
    for z in(1,-1):
        p.relevo(p.poly([(Y-1.4,0),(Y-1,3.4*z),(Y+3,(6.6+g)*z),(Y+10+g*4,(7+g*1.6)*z),(Y+6,4.6*z),(Y+2.6,3*z),(Y+1.6,0)]),m,5)
        if n>2:p.relevo(p.poly([(Y-1,1*z),(Y-4,4.4*z),(Y-10-g*2,5*z),(Y-5.6,2.2*z)]),m,4)
        if n>3:p.gema(Y+3.4,5.6*z,lz,.6,6)
    p.relevo(p.poly([(Y-4,-1.4),(Y-.4,-2.6),(Y+3.4,0),(Y-.4,2.6),(Y-4,1.4)]),m,6);p.gema(Y-.4,0,lz,.8 if n<3 else 1.3,7);p.contorno();return p

# ---------- relíquias dos chefes ----------
def reliquia(nome):
    n=5
    def monta(A,lz,cb,m,f,L,um,g,mk,w=1.,vao=None,alt=3,meio=None,t0=.07,t1=.72,B=None,cabow=1.05,fino=.76):
        p=Tela(64);o=lamina(p,15,L,lambda t:(lambda x,a,b:(x,a*fino,b*fino))(*f(t)),Aco(A,B),um,alt,vao)
        if meio:meio(p,o)
        if mk:grava_marca(p,o,mk,lz,n,t0,t1)
        cabo_k(p,4,15,cabow,cb,m,n);p.relevo(p.disco(3.,0,1.6),m,5);p.gema(3.,0,lz,.55,6);guarda(p,g,15,m,lz,lz,4,w*.74);p.contorno();return p
    OURO=METAL[5]
    if nome=='lamina_brasas':
        return monta(R('120c10 221820 3a2a32 5a444a 86686a c09c90 ffe2c0'),EL['fogo'][1],EL['dragao'][2],METAL[2],lambda t:(-1.5*t*t,(2.6+2.*dente(t+.02,5,.8)*(t<.82))*corte(t,.88),(2.8+1.6*dente(t+.12,5,.8)*(t<.80)+1.6*max(0,1-abs(t-.86)*9))*corte(t,.88)),45,True,'dragao','fogo',.95,meio=lambda p,o:p.brilha(p.risco([o(x,-.05+.25*sin(x*22)) for x in np.linspace(.05,.8,30)],.95)&o.m,EL['fogo'][1][0]))
    if nome=='lamina_primordial':
        def meio(p,o):
            p.relevo(p.poly([o(.0,-.55),o(.30,-.30),o(.62,0),o(.30,.30),o(.0,.55)]),OURO,4);[p.gema(o(x,0)[0],0,R('0a6a7a 40e0d0 e0fff8'),k,5) for x,k in((.13,1.),(.27,.9),(.40,.6))]
        return monta(R('101836 1e306c 34549e 5c86cc 98bcee d8eaff ffffff'),R('ff9a1c ffd060 fff4c0'),R('1a2038 34406a 5a6c9c'),OURO,lambda t:(0,)+((3.2+1.*max(0,1-abs(t-.62)*8)+.7*max(0,1-abs(t-.06)*14))*ponta(t,.66,1.15),)*2,45,False,'supremo',None,1.,meio=meio)
    if nome=='lamina_partida':
        c=lambda t,d:(abs((t-.46)*45-d*.9)<1.0)|(abs((t-.66)*45+d*.8)<1.2)|(abs((t-.84)*45-d*.7)<.9)
        return monta(R('2a2230 5c4e58 94847c c8b8a0 ece0c8 fff8ea ffffff'),EL['vazio'][1],EL['sombra'][2],OURO,lambda t:((0 if t<.46 else .9 if t<.66 else -.7 if t<.84 else .8),(2.7+.4*sin(t*9))*corte(t,.90),(2.7+.3*sin(t*7+1))*corte(t,.80)),45,False,'caos','sombra',1.,vao=c,B=R('0f0a1c 221638 402c68 6a4ca4 9c7cd8 d0b8ff f8f0ff'),t1=.98)
    if nome=='oitava_lamina':
        def meio(p,o):
            for L in([(.10,-1),(.15,-.3),(.13,.2),(.19,1)],[(.33,1),(.30,.2),(.37,-.2),(.35,-1)],[(.52,-1),(.56,-.2),(.53,.3),(.61,1)],[(.72,1),(.70,.1),(.77,-1)]):p.brilha(p.risco([o(*x) for x in L],.51)&o.m,hx('ffcf4a'))
        return monta(R('22343e 466474 7898a8 a8c4d0 d2e6ec f4fcff ffffff'),EL['agua'][1],R('24343c 44606a 7494a0'),OURO,lambda t:(-1.8*t*t,(1.9+.8*max(0,1-abs(t-.10)*10))*corte(t,.94),(2.3+.8*sin(pi*t))*corte(t,.80)),46,True,'luz',None,.8,meio=meio,cabow=.75)
    if nome=='quebra_eras':
        def meio(p,o):
            q=np.pad(o.m,1);b=o.m&~(q[1:-1,2:]&q[1:-1,:-2]&q[2:,1:-1]&q[:-2,1:-1]);p.cor[b]=OURO[3];p.cor[b&(p.U<0)]=OURO[4]
            for k,x in enumerate((.12,.28,.44,.60,.76)):
                for L in([[(-.03,.45),(.03,0),(-.03,-.45)]] if k%2 else [[(-.05,0),(.05,0)],[(0,-.4),(0,.4)]]):p.brilha(p.risco([o(x+a,c) for a,c in L],.51)&o.m,R('24b0d0 6fe8ff d8fbff')[1 if k>2 else 2])
            for x in(.04,.90):p.relevo(p.poly([o(x-.02,-1.12),o(x+.04,-1.12),o(x+.04,1.12),o(x-.02,1.12)]),OURO,5)
        return monta(R('10141e 1e2636 343e54 505c76 7884a0 aab4cc e4ecfa'),R('24b0d0 6fe8ff d8fbff'),R('20242e 3a4252 5c687c'),OURO,lambda t:(0,4.7+.5*(int(t*4)%2),(4.7+.5*(int(t*4)%2))*corte(t,.90)),39,False,'terra',None,1.15,alt=4,meio=meio,cabow=1.3,fino=.74)
    if nome=='foice_estelar':return foice('astral',5,None,OURO)
    if nome=='presa_hidra':
        p=Tela(64);A,lz,cb=EL['veneno'];O=R('2a2418 564a30 8c7c50 beb07c e4daa8 fbf6d8 ffffff');m=PROPRIO['veneno']
        for z in(1,-1):lamina(p,15,27,lambda t,z=z:(z*(2.2+5.2*sin(pi*min(1,t*1.05+.08))**.9),)+(1.6*(1-t)**.6+.15,)*2,Aco(O,A),False,3)
        o=lamina(p,15,42,lambda t:(-3.2*sin(pi*t)+1.4*t,(2.3)*(1-t)**.5,(2.3)*(1-t)**.5),Aco(O,A),True,4);grava_marca(p,o,'veneno',lz,5,.10,.7)
        cabo_k(p,4,15,.95,cb,m,5);p.relevo(p.disco(3.,0,1.6),m,5);p.gema(3.,0,lz,.55,6);guarda(p,'veneno',15,m,lz,lz,4,.74);p.contorno();return p
RELIQUIAS='lamina_brasas lamina_primordial lamina_partida oitava_lamina quebra_eras foice_estelar presa_hidra'.split()
ELS=list(EL)
