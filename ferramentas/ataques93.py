# 9.3: as texturas dos ataques, uma para cada elemento: feixe, corte, cúpula, chão, rachadura, ponta e chama. Usado por porta.py e sozinho (ver)
import os,sys,math
import numpy as np
from PIL import Image
AQ=os.path.dirname(os.path.abspath(__file__));SAI=AQ+'/../src/main/resources/assets/swordmasters/textures/golpe/'
TOM=dict(fogo='5a0c04 a81e08 e84a10 ff8a1c ffc83c fff6b8',gelo='1a3f78 2f74b8 5cb0e8 9cdcf8 d4f4ff ffffff',raio='6a3a00 b46a08 f0ac14 ffdc3c fff49c ffffff',agua='0c2a6a 1650a8 2a84dc 56b8f4 a4e4ff f4fdff',
 vento='1c5a58 3c948a 78ccbc acecdc d8fcf0 ffffff',terra='2c1c12 543822 80593a ac8258 d4b084 f2dcb4',veneno='14320a 2c5c10 4c8e1a 7cc428 b4ec4c ecffa0',luz='8a5410 d0921c f8cc44 ffe88a fff8d0 ffffff',
 sombra='0c0618 1e1038 3c2068 6436a4 9a64dc d8b4ff',sangue='2c0408 5c0a14 981424 d42c38 ff6a68 ffd0c4',astral='141446 2c2c8c 5054d0 8488f8 bcc4ff f8f4ff',vazio='02100e 06302c 0c605a 1ca898 5cecd0 d8fff4',
 wither='0c0e12 22262e 424852 6c7480 a0aab4 dce4e8',dragao='2a0a48 541a8c 8c38d0 c470f4 ecb0ff fff0ff',caos='1c0a5a 5a1cae c83cec ff78c8 ffd0a0 ffffff',supremo='2e0a5c 6a24c0 a860f8 ffc848 ffeca8 ffffff',trindade='4a0818 9c1c30 f03c50 ff9048 ffd878 ffffff')
TOM={k:np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in v.split()],float) for k,v in TOM.items()}
EL=list(TOM)
def grao(s):return np.random.RandomState(abs(hash_(s))%(2**31))
def hash_(s):
    h=5381
    for c in str(s):h=(h*33+ord(c))&0x7fffffff
    return h
def ruido(R,forma,cel,fase=0,nf=1,cz=2):
    """valor que se repete nas duas direções e, se nf>1, também no tempo"""
    H,W=forma;cy,cx=cel;G=R.rand(cz if nf>1 else 1,cy,cx)
    y=np.arange(H)*cy/H;x=np.arange(W)*cx/W;z=fase*cz/nf if nf>1 else 0
    y0=y.astype(int);x0=x.astype(int);z0=int(z);s=lambda t:t*t*(3-2*t);fy=s(y-y0)[:,None];fx=s(x-x0)[None];fz=s(z-z0);nz=G.shape[0]
    def pl(k):
        g=G[k%nz];a=g[np.ix_(y0%cy,x0%cx)];b=g[np.ix_(y0%cy,(x0+1)%cx)];c=g[np.ix_((y0+1)%cy,x0%cx)];d=g[np.ix_((y0+1)%cy,(x0+1)%cx)];return (a*(1-fx)+b*fx)*(1-fy)+(c*(1-fx)+d*fx)*fy
    return pl(z0)*(1-fz)+pl(z0+1)*fz if fz else pl(z0)
def soma(s,forma,cel,oit=3,fase=0,nf=1):
    o=np.zeros(forma);p=1;t=0
    for i in range(oit):o+=p*ruido(grao(f'{s}{i}'),forma,(cel[0]*2**i,cel[1]*2**i),fase,nf);t+=p;p*=.55
    o/=t;return np.clip((o-.5)*1.7+.5,0,1)
def celulas(R,forma,n):
    """voronoi que se repete: distância à borda e número da célula"""
    H,W=forma;P=R.rand(n,2)*[H,W];y,x=np.mgrid[0:H,0:W];D=[]
    for py,px in P:
        dy=np.abs(y+.5-py);dx=np.abs(x+.5-px);D.append(np.hypot(np.minimum(dy,H-dy),np.minimum(dx,W-dx)))
    D=np.array(D);o=np.sort(D,0);return o[1]-o[0],D.argmin(0),o[0]
def tinta(el,k,a):
    """k de 0 a 1 escolhe um dos seis tons, com um pontilhado de xadrez entre eles; a é a força"""
    k=np.clip(k,0,1)*5;y,x=np.mgrid[0:k.shape[0],0:k.shape[1]];i=np.clip((k+((x+y)%2-.5)*.34+.5).astype(int),0,5)
    o=np.zeros((*k.shape,4));o[...,:3]=TOM[el][i];o[...,3]=np.round(np.clip(a,0,1)*8)/8*255;return np.clip(o,0,255).astype(np.uint8)
def grava(o,n):
    if SAI:Image.fromarray(o).save(SAI+n+'.png',optimize=True)
    return o
# ---------- o corpo de cada elemento: um campo k (tom) e a (força) numa folha que se repete ----------
def corpo(el,H,W,f,nf,dens=1.):
    """matéria do elemento correndo na vertical; H e W em pontos"""
    cx=max(2,round(W/8*dens));cy=max(1,round(H/32*dens));Y,X=np.mgrid[0:H,0:W]
    if el in('fogo','dragao'):
        w=soma(el+'w',(H,W),(cy*2,cx),2,f,nf);n=soma(el,(H,W),(cy*2,cx),3,f,nf);k=np.clip(n*1.5-.22+(w-.5)*.35,0,1);return .12+.88*k,.35+.65*(n>.36)
    if el=='agua':
        n=soma(el,(H,W),(cy,cx),2,f,nf);q=np.abs(soma(el+'q',(H,W),(cy*2,cx),2,f,nf)-.5);l=q<.045;return np.where(l,.95,.22+.5*n),np.where(l,1,.62+.2*(n>.5))
    if el=='raio':
        q=np.abs(soma(el,(H,W),(cy*2,cx),3,f,nf)-.5);l=np.exp(-(q/.05)**2);h=np.exp(-(q/.16)**2);return .25+.75*l+.2*h,np.clip(.28+l+.45*h,0,1)
    if el=='gelo':
        e,i,_=celulas(grao(el+str(H)),(H,W),max(6,int(H*W/90)));t=grao('t'+el).rand(400)[i];b=((X+Y*2+i*5)%11<2);return np.where(e<1.1,1,.28+.45*t+.2*b),np.where(e<1.1,1,.72)
    if el=='vento':
        n=soma(el,(H,W),(max(1,cy//2),cx*2),2,f,nf);q=np.abs(n-.5);l=q<.065;return np.where(l,1,.45+.4*n),np.where(l,1,np.where(q<.16,.62,.26))
    if el=='terra':
        e,i,_=celulas(grao(el+str(H)),(H,W),max(6,int(H*W/60)));t=grao('t'+el).rand(400)[i];n=soma(el,(H,W),(cy*4,cx*2),2);return np.where(e<1,.0,.25+.4*t+.35*(n-.3)),np.where(e<1,.85,.95)
    if el=='veneno':
        n=soma(el,(H,W),(cy*2,cx),2,f,nf);e,i,d=celulas(grao(el+str(H)),(H,W),max(4,int(H*W/170)));b=d<2.6+grao('b').rand(400)[i]*2.6;r=b&(d>1.6+grao('b').rand(400)[i]*2.2);return np.where(r,.95,np.where(b,.62,.16+.55*n)),np.where(b,1,.74)
    if el=='sangue':
        n=soma(el,(H,W),(cy,cx*2),3,f,nf);l=np.abs(n-.62)<.03;return np.where(l,.9,.1+.75*n**1.3),.72+.28*(n>.4)
    if el=='luz':
        n=soma(el,(H,W),(1,cx*2),2,f,nf);s=grao(el+str(f)).rand(H,W)<.012;return np.where(s,1,.35+.6*n),np.where(s,1,.45+.5*n)
    if el=='sombra':
        n=soma(el,(H,W),(cy*2,cx),3,f,nf);l=np.abs(n-.56)<.03;return np.where(l,.86,.55*n),np.where(l,1,.9-.4*(n>.62))
    if el=='astral':
        n=soma(el,(H,W),(cy*2,cx),3,f,nf);R=grao(el);s=R.rand(H,W)<.018;s2=np.roll(s,1,0)|np.roll(s,-1,0)|np.roll(s,1,1)|np.roll(s,-1,1);b=(R.rand(H,W)*nf).astype(int);p=s&(b!=f);return np.where(p,1,np.where(s2&(b!=f),.72,.08+.62*n)),np.where(p,1,.8)
    if el=='vazio':
        n=soma(el,(H//4,W//4),(max(1,cy),cx),2,f,nf).repeat(4,0).repeat(4,1)[:H,:W];n=np.pad(n,((0,H-n.shape[0]),(0,W-n.shape[1])),'wrap');q=np.abs(soma(el+'q',(H,W),(cy*2,cx),2,f,nf)-.5)<.035;return np.where(q,.92,.45*n),np.where(q,1,.88)
    if el=='wither':
        n=soma(el,(H,W),(cy*2,cx),3,f,nf);return .75*n,.6+.4*(n>.42)
    if el=='caos':
        n=soma(el,(H,W),(cy*2,cx),3,f,nf);m=(n*3+soma(el+'m',(H,W),(cy,cx),2,f,nf)*2)%1;return .15+.8*m,.65+.35*(m>.4)
    if el=='supremo':
        n=soma(el,(H,W),(cy*2,cx),2,f,nf);q=np.abs(np.sin((X/W*2+Y/H*2+n*.55)*2*np.pi/2*2));l=q<.2;return np.where(l,.62+.35*(1-q/.2),.08+.4*n),np.where(l,1,.7)
    n=soma(el,(H,W),(cy*2,cx),2,f,nf);l=((Y+(n*6).astype(int))%8<1);return np.where(l,.95,.3+.5*n),.85+.15*l
def feixe(el,f,nf=4):
    k,a=corpo(el,64,32,f,nf);return tinta(el,k,a)
def chamas(el,nf=8,H=56,W=36):
    """línguas de fogo: o ruído corre para cima e rasga a borda; a volta fecha sem pulo"""
    y,x=np.mgrid[0:H,0:W];v=1-y/(H-1.);q=(x-W/2+.5)/(W/2);o=[]
    A=soma('ch'+el,(H*2,W),(6,4),2);B=soma('cb'+el,(H*2,W),(10,6),2);C=soma('cc'+el,(H*2,W),(4,2),1)
    for f in range(nf):
        d=int(round(H*2*f/nf));a=np.roll(A,-d,0)[:H];b=np.roll(B,-d,0)[:H];c=np.roll(C,-d,0)[:H];z=q+(c-.5)*1.1*v
        larg=.90*(1-v**1.5)**.8*(.62+.5*np.minimum(1,v*5));h=1-(np.abs(z)/np.maximum(larg,.02))**1.7-v*.35+(a-.5)*2.3*v**.8+(b-.5)*.9*v
        k=np.clip(h*.95+.10,0,1);al=np.where(h>.06,np.clip(.62+h,0,1),0);al[-1]=al[-2];o.append(tinta(el,k,al))
    return o
def rasgo(el,f,nf=4,H=32,W=128):
    """a faixa do corte: em cima o fio, embaixo o que se desfaz; a cada quadro sobra menos"""
    y,x=np.mgrid[0:H,0:W];v=y/(H-1.);u=x/(W-1.);n=soma('r'+str(el),(H,W),(4,5),3);l=soma('rl'+str(el),(H,W),(10,3),2);g=f/(nf-1.)
    corta=.98-.42*n-.55*g*(.45+l*.9);a=np.clip((corta-v)*7,0,1)*np.where((v>.42)&(((x*3+y*5)%7)<(v-.42)*7),.35,1);k=np.clip(1.06-v*1.25+(l-.5)*.55,.02,1)
    fio=(y<2)&(g<.99);k=np.where(fio,1,k);a=np.where(fio,1-.55*g,a*(1-.25*g))
    if el is None:
        q=np.where(y<3,1,np.where(k>.62,.94,np.where(k>.34,.80,.62)));o=np.zeros((H,W,4));o[...,:3]=q[...,None]*255;o[...,3]=np.round(a*8)/8*255;return o.astype(np.uint8)
    ck,ca=corpo(el,H,W,f,nf,1.4);k=np.where(fio,1,np.clip(k*.62+ck*.42,0,1));a=np.where(fio,a,a*(.55+.45*ca))
    R=grao('d'+el) # pedaços soltos do elemento, atrás do fio
    for _ in range(12):
        cx,cy,t=R.randint(4,W-6),R.randint(10,H-6),R.randint(1,4);s=g*6;cy=int(cy+s);
        if el in('gelo','terra','astral','luz','caos','supremo','trindade','raio'):m=(np.abs(x-cx)*.8+np.abs(y-cy))<t+.4
        else:m=((x-cx)*.6)**2+(y-cy)**2<t*t+.3
        k=np.where(m,np.where((y<cy),1,.72),k);a=np.where(m,np.maximum(a,1-.6*g),a)
    return tinta(el,k,a)
def cupula(el,f,nf=4,n=64):
    """casca: a matéria bem fraca, com uma rede de linhas acesas por cima"""
    k,a=corpo(el,n,n,f,nf);y,x=np.mgrid[0:n,0:n]
    if el in('gelo','terra','trindade','supremo','luz','wither'):h=np.minimum((x+y)%16,(x-y)%16);l=h<1.2;m=h<3
    elif el in('raio','sangue','vazio','sombra','caos','dragao','fogo'):
        q=np.abs(soma('c'+el,(n,n),(4,4),2,f,nf)-.5);l=q<.03;m=q<.085
    else:
        e,_,_=celulas(grao('c'+el),(n,n),14);l=e<1.2;m=e<3
    return tinta(el,np.where(l,1,np.where(m,.72,k*.8)),np.where(l,.95,np.where(m,.6,.12+a*.26)))
def polar(n):
    y,x=np.mgrid[0:n,0:n]+.5;x=x-n/2;y=y-n/2;return np.hypot(x,y)/(n/2),np.arctan2(y,x),x,y
def miolo(el,n=128):
    """o chão tomado pelo elemento: cheio no meio, com a borda comida"""
    r,t,x,y=polar(n);b=soma('m'+el,(n,n),(8,8),3);ang=soma('ma'+el,(4,360),(1,22),2)[0][(np.degrees(t)%360).astype(int)];lim=.80+.18*ang;k,a=corpo(el,n,n,0,1,.8);d=lim-r
    if el in('agua','veneno','sangue'):
        w=np.sin((r*9+b*1.4)*2*np.pi)>.86;k=np.where(w,.9,k*.75+.08);a=np.where(w,.95,.62+.2*a);k=np.where((d<.035)&(d>0),1,k)
    elif el=='gelo':
        g=np.abs(((np.degrees(t)+soma('mg',(n,n),(6,6),2)*26)%45)-22.5);w=(g<1.5+r*2.2)|((np.abs((r*8)%1-.5)<.06)&(g<9));k=np.where(w,1,.25+.4*b);a=np.where(w,1,.5+.2*b)
    elif el in('luz','astral','supremo','trindade','caos'):
        g=np.abs(((np.degrees(t))%30)-15);w=(g<.8+3*(1-r))&(r>.2);z=(np.abs(r-.42)<.012)|(np.abs(r-.70)<.012);k=np.where(w|z,1,k*.7+.1);a=np.where(w|z,.95,.35+.3*(1-r)+.12*b)
    elif el=='raio':
        q=np.abs(soma('mr',(n,n),(6,6),3)-.5);w=q<.022;k=np.where(w,1,np.where(q<.06,.75,.35));a=np.where(w,1,np.where(q<.06,.7,.22))
    elif el=='vento':
        s=np.sin(t*3+r*15+b*2);w=s>.80;k=np.where(w,1,.55);a=np.where(w,.95,np.where(s>.4,.4,.14))
    else: # fogo, terra, sombra, vazio, wither, dragão: rachado, com o fundo aceso
        e,i,_=celulas(grao('mc'+el),(n,n),46);w=e<1.5;c=np.where(e<3.2,.5,.0);kk=np.where(w,np.clip(1.1-r*.55,.6,1),np.maximum(c*.8,.04+.18*b));k=kk;a=np.where(w,1,.72+.16*b)
        if el=='terra':k=np.where(w,.0,.25+.45*grao('mt').rand(60)[i]);a=np.where(w,.9,.82)
    return tinta(el,k,np.where(d>0,a*np.clip(d*9,0,1),0))
def rachadura(el,n=128):
    R=grao('rac'+str(el));K=np.zeros((n,n));
    def risca(x,y,a,compr,larg,filhos):
        a0=a
        for s in range(compr):
            a=a0+(a-a0)*.72+R.uniform(-.55,.55);x+=math.cos(a);y+=math.sin(a);l=larg*(1-s/compr)**.7
            for dx in range(-2,3):
                for dy in range(-2,3):
                    if dx*dx+dy*dy<=l*l+.2 and 0<=int(x+dx)<n and 0<=int(y+dy)<n:K[int(y+dy),int(x+dx)]=max(K[int(y+dy),int(x+dx)],1-.5*s/compr)
            if filhos and s%9==7:risca(x,y,a+R.choice((-1,1))*R.uniform(.5,1.),int((compr-s)*.55),larg*.6,False)
    for i in range(9):risca(n/2,n/2,i*2*math.pi/9+R.uniform(-.2,.2),R.randint(44,60),2.1,True)
    v=K>0;b1=np.zeros_like(v)
    for dx,dy in((1,0),(-1,0),(0,1),(0,-1)):b1|=np.roll(np.roll(v,dx,1),dy,0)
    b2=np.zeros_like(v)
    for dx,dy in((2,0),(-2,0),(0,2),(0,-2),(1,1),(-1,-1),(1,-1),(-1,1)):b2|=np.roll(np.roll(v,dx,1),dy,0)
    r,t,_,_=polar(n);b=soma('rq'+str(el),(n,n),(8,8),3);quei=np.clip((.62+.3*b-r)*3,0,.62)
    if el is None:
        o=np.zeros((n,n,4));q=np.where(v,.75+.25*K,np.where(b1,.35,.07));o[...,:3]=q[...,None]*255;o[...,3]=np.where(v,1,np.where(b1,.92,np.where(b2,.6,quei)))*255;return o.astype(np.uint8)
    return tinta(el,np.where(v,.55+.45*K*np.clip(1.25-r,0,1),np.where(b1,.4,np.where(b2,.12,0))),np.where(v,1,np.where(b1,.95,np.where(b2,.7,quei))))
DURO=('gelo','luz','astral','caos','dragao','vazio','supremo','raio','agua','vento')
def ponta(el,H=64,W=48):
    """a pele das pontas: v 0 na ponta, 1 no pé; seis lados de oito pontos"""
    y,x=np.mgrid[0:H,0:W];l=W//6;m=x%l;i=x//l;v=y/(H-1.);n=soma('p'+el,(H,W),(8,6),3);R=grao('p'+el);t=R.rand(6)[i]
    if el in DURO:
        k=.86-.62*v+(t-.5)*.30+(n-.5)*.22;d=((x*2+y+i*9)%23)<3;k=np.where(d&(v<.85),k+.22,k);e,_,_=celulas(grao('pc'+el),(H,W),16);k=np.where(e<.8,k+.26,k);k=np.where(m==0,k+.24,np.where(m==l-1,k-.14,k));g=(m==0)|(e<.8)
    elif el in('terra','fogo'):
        e,j,_=celulas(grao('pc'+el),(H,W),40);k=.30+.42*grao('pj'+el).rand(60)[j]+(n-.5)*.5-.12*v;k=np.where(e<1,.02,k);g=np.zeros((H,W),bool)
        if el=='fogo':
            k=np.clip(k*.30,0,.22);q=np.abs(soma('pq',(H,W),(6,4),2)-.5);z=q<.05+.03*(1-v);k=np.where(z,.95-.35*v,np.where(q<.10+.03*(1-v),.5,k));k=np.where(v<.12,.9,k);g=z|(v<.12)
    elif el in('veneno','sangue'):
        r=(y+((m-3.5)**2*.25).astype(int))%8;k=.70-.52*v+(t-.5)*.16+(n-.5)*.24;k=np.where(r==0,k-.26,np.where(r==1,k+.24,k));g=(v<.14);k=np.where(g,.92,k)
        s=R.rand(H,W)<.03;k=np.where(s,.95 if el=='veneno' else .8,k)
    elif el in('sombra','wither'):
        k=.52-.42*v+(n-.5)*.55+(t-.5)*.14
        if el=='wither':
            k=.86-.35*v+(n-.5)*.36+(t-.5)*.14;q=np.abs(soma('pw',(H,W),(5,5),2)-.5);k=np.where(q<.03,.12,k);g=np.zeros((H,W),bool)
        else:q=np.abs(soma('ps',(H,W),(6,4),2)-.5);g=q<.035;k=np.where(g,.92,np.where(q<.075,.62,k))
    else: # trindade: aço dourado lavrado
        k=.80-.35*v+(t-.5)*.3;k=np.where(m==0,1,k);q=((y//2)%8<1)&(m>1)&(m<l-1);k=np.where(q,.18,k);g=(m==0)|(((y//2)%8==2)&(m==l//2))
    return tinta(el,k,np.ones((H,W))*(1 if el not in('agua','vento') else .82)),tinta(el,np.clip(k+.15,0,1),np.where(g,.9,0))
def cinza(k,a):
    o=np.zeros((*k.shape,4));o[...,:3]=np.clip(k,0,1)[...,None]*255;o[...,3]=np.round(np.clip(a,0,1)*8)/8*255;return o.astype(np.uint8)
def aviso(n=160):
    """o aviso no chão, tingido depois: anel grosso com borda escura, marcas e quatro setas para dentro"""
    r,t,x,y=polar(n);g=np.degrees(t)%360;p=2./n;k=np.zeros((n,n));a=np.zeros((n,n))
    def poe(m,kk,aa=1.):
        nonlocal k,a;k=np.where(m,kk,k);a=np.where(m,aa,a)
    poe((r>.90-2*p)&(r<1),.06,.6);poe((r>.90)&(r<.985),.86);poe((r>.955)&(r<.985),1);poe((r>.90)&(r<.915),.6)
    z=(g%11.25);poe((r>.915)&(r<.955)&(z<1.6),.12)
    poe((r>.785-1.5*p)&(r<.815+1.5*p),.06,.55);poe((r>.785)&(r<.815),.9)
    z=np.abs((g+22.5)%45-22.5)*r;poe((r>.815)&(r<.90)&(z<3.6),.06,.55);poe((r>.815)&(r<.90)&(z<2.4),.95)
    for q in range(4):
        d=(g-q*90-45+180)%360-180;l=(r-.50)*64;poe((r>.48)&(r<.755)&(np.abs(d)<l+4)&(np.abs(d)>l*0-1)&~((r>.68)&(np.abs(d)<(r-.68)*150)),.06,.55);poe((r>.51)&(r<.735)&(np.abs(d)<l)&~((r>.665)&(np.abs(d)<(r-.665)*150)),.96)
    return cinza(k,a)
def fundo(n=128):
    r,t,x,y=polar(n);b=soma('fundo',(n,n),(8,8),3);a=np.where(r<.985,.26+.55*np.clip((r-.5)/.48,0,1)**2+.10*(((x+y).astype(int)//5)%2==0)+.1*b,0);return cinza(.82+.18*b,a)
def seta(n=64):
    y,x=np.mgrid[0:n,0:n];d=(y+np.abs(x-n/2+.5)*.85)%32;k=np.where(d<2,1,np.where(d<8,.84,np.where(d<10,.10,.7)));a=np.where(d<8,.98,np.where(d<10,.5,.13+.05*((x+y)%4<2)));b=(x<4)|(x>=n-4);k=np.where(b,np.where((x<1)|(x>=n-1),1,.8),k);a=np.where(b,1,a);c=((x>=4)&(x<6))|((x<n-4)&(x>=n-6));k=np.where(c,.1,k);a=np.where(c,.5,a);return cinza(k,a)
def garra(n=64):
    y,x=np.mgrid[0:n,0:n];k=np.zeros((n,n));a=np.zeros((n,n))
    for i,(c0,cima,baixo,l) in enumerate(((10,8,56,3.2),(24,2,62,4.6),(39,1,60,4.9),(54,7,52,3.4))):
        s=np.clip((y-cima)/(baixo-cima),0,1);c=c0+7*np.sin(s*np.pi)-4;w=l*np.sin(np.pi*s**.62)**.8*((y>=cima)&(y<=baixo));d=x-c;m=np.abs(d)<w;e=(np.abs(d)<w+1.6)&(w>0.2)
        k=np.where(e&~m&(a==0),.12,k);a=np.where(e&~m&(a==0),.75,a);k=np.where(m,np.where(d<-w*.35,1,np.where(d<w*.35,.92,.66)),k);a=np.where(m,1,a)
    R=grao('garra')
    for _ in range(26):
        px,py=R.randint(2,n-2),R.randint(4,n-4)
        if a[py,px]==0:k[py,px]=1;a[py,px]=.9;a[min(n-1,py+1),px]=max(a[min(n-1,py+1),px],.5);k[min(n-1,py+1),px]=max(k[min(n-1,py+1),px],.8)
    return cinza(k,a)
def mordida(n=96):
    y,x=np.mgrid[0:n,0:n];k=np.zeros((n,n));a=np.zeros((n,n));q=(x-n/2+.5)/(n/2)
    for cima in(1,-1):
        yy=y if cima>0 else n-1-y;b=5+q**2*13;g=(yy>=b-4)&(yy<b+4)&(np.abs(q)<.97);k=np.where(g,np.where(yy<b-2,.62,np.where(yy<b+2,.42,.26)),k);a=np.where(g,1,a)
        for cx,alt,lar in((.10,17,4.6),(.24,34,7.4),(.385,21,5),(.5,15,4),(.615,21,5),(.76,34,7.4),(.90,17,4.6)):
            c=cx*n;by=5+((c-n/2)/(n/2))**2*13+3;s=(yy-by)/alt;l=lar*np.clip(1-s,0,1)**.75;m=(s>=0)&(s<1)&(np.abs(x-c)<=l);e=(s>=-.05)&(s<1.06)&(np.abs(x-c)<=l+1.5)
            k=np.where(e&~m,.10,k);a=np.where(e&~m,np.maximum(a,.8),a);d=(x-c)/np.maximum(l,.6);k=np.where(m,np.where(d<-.35,1,np.where(d<.3,.90,.62))-.15*(s<.12),k);a=np.where(m,1,a)
    return cinza(k,a)
def disco(n=128):
    r,t,_,_=polar(n);b=soma('disco',(n,n),(8,8),3);s=(np.sin(t*3+r*12+b*1.6)+1)/2;q=np.where((r>.33)&(r<.99),np.clip(s*1.35-.28,0,1)*np.clip((1-r)*2.6,0,1)+(r<.41)*.9,0);return cinza(np.where(q>.75,1,np.where(q>.4,.84,.64)),q)
def coroa(n=160):
    r,t,_,_=polar(n);g=np.degrees(t)%360;b=soma('coroa',(4,360),(1,30),3)[0][g.astype(int)%360];lim=.54+.24*np.abs(np.sin(np.radians(g*4)))**7+.22*b**2;q=np.where(r<.47,0,np.where(r<.53,1,np.where(r<lim,np.clip((lim-r)/.2,0,1)**.8,0)));return cinza(np.where(q>.7,1,np.where(q>.35,.86,.66)),q)
def corrente(H=24,W=16):
    y,x=np.mgrid[0:H,0:W];k=np.zeros((H,W));a=np.zeros((H,W))
    d=np.hypot((x-7.5)/5.6,np.maximum(np.abs(y-6)-3.4,0)/3.6);m=(d<1)&(d>.46);e=(d<1.18)&(d>.32);k=np.where(m,np.where(x<6,.92,np.where(x<9,.72,.48)),np.where(e,.10,k));a=np.where(e,1,a)
    m=(np.abs(x-7.5)<2)&(y>=9)&(y<24)|(np.abs(x-7.5)<2)&(y<3);e=(np.abs(x-7.5)<3)&((y>=8)|(y<4));k=np.where(m,np.where(x<7,.95,.60),np.where(e&(a==0),.10,k));a=np.where(e,1,a);o=cinza(k,a);o[...,0]=o[...,0]*.90;o[...,1]=o[...,1]*.94;return o
def meteoro(n=32):
    e,i,_=celulas(grao('met'),(n,n),16);t=grao('mett').rand(20)[i];b=soma('met',(n,n),(4,4),3);k=.10+.16*t+.1*b;q=e<1.6;o=tinta('fogo',np.where(q,.72+.28*b,0),np.ones((n,n))).astype(float);p=np.array([[34,22,24],[52,34,34],[74,50,46],[96,68,58]],float)[np.clip((t*2.2+b*1.6).astype(int),0,3)];o[...,:3]=np.where(q[...,None],o[...,:3],p);return o.astype(np.uint8)
def material(el,n=32):
    k,a=corpo(el,n,n,0,1,1.3);y,x=np.mgrid[0:n,0:n];b=(x<1)|(y<1);c=(x>=n-1)|(y>=n-1);k=np.where(b,k+.3,np.where(c,k-.25,k));return tinta(el,k,np.ones((n,n)))
def cabo(ouro,n=32):
    """guarda e punho das espadas que caem do céu"""
    y,x=np.mgrid[0:n,0:n];b=soma('cabo'+str(ouro),(n,n),(4,4),3)
    if ouro:P=np.array([[92,52,14],[150,96,26],[206,150,46],[246,204,92],[255,240,176]],float);k=.45+.4*(b-.5)+.35*(1-y/(n-1.));k=np.where((y%16<1)|(x%16<1),k+.3,np.where((y%16>14)|(x%16>14),k-.35,k))
    else:P=np.array([[38,20,14],[64,34,22],[96,52,32],[134,78,46],[168,108,66]],float);k=.45+.3*(b-.5)+.35*(((x+y)%8)<4)-.3*(((x+y)%8)==4)
    o=np.zeros((n,n,4));o[...,:3]=P[np.clip((k*5).astype(int),0,4)];o[...,3]=255;return o.astype(np.uint8)
def tudo():
    q=0;grava(cabo(True),'m_ouro');grava(cabo(False),'m_couro')
    for el in EL:
        for f in range(4):
            grava(feixe(el,f),f'feixe_{el}_{f}');grava(rasgo(el,f),f'rasgo_{el}_{f}');grava(cupula(el,f),f'cupula_{el}_{f}');q+=3
        for f,o in enumerate(chamas(el)):grava(o,f'chama_{el}_{f}');q+=1
        a,b=ponta(el);grava(a,f'ponta_{el}');grava(b,f'ponta_{el}_luz');grava(miolo(el),f'miolo_{el}');grava(rachadura(el),f'rachadura_{el}');grava(material(el),f'm_{el}');q+=5
    for n,o in dict(aviso=aviso(),miolo=fundo(),seta=seta(),garra=garra(),mordida=mordida(),disco=disco(),coroa=coroa(),corrente=corrente(),rachadura=rachadura(None),m_meteoro=meteoro()).items():grava(o,n);q+=1
    for f in range(4):grava(rasgo(None,f),f'rasgo_{f}')
    grava(rasgo(None,0),'rasgo');print('texturas dos ataques:',q+5)
def ver(arq):
    """folha de tudo, sobre dois fundos"""
    L=[]
    def cola(ims,z=2):
        ims=[Image.fromarray(i) if isinstance(i,np.ndarray) else i for i in ims];ims=[i.resize((i.width*z,i.height*z),0) for i in ims];S=Image.new('RGB',(sum(i.width+4 for i in ims),max(i.height for i in ims)+4),(74,98,62));x=0
        for i in ims:S.paste(i,(x+2,2),i);x+=i.width+4
        L.append(S)
    for el in (sys.argv[3:] or EL):cola([feixe(el,0),feixe(el,2),chamas(el)[0],chamas(el)[4],rasgo(el,0),rasgo(el,2),cupula(el,0),miolo(el),rachadura(el),*ponta(el),material(el)])
    cola([aviso(),fundo(),seta(),garra(),mordida(),disco(),coroa(),corrente(),rachadura(None),meteoro(),rasgo(None,0)])
    S=Image.new('RGB',(max(i.width for i in L),sum(i.height for i in L)));y=0
    for i in L:S.paste(i,(0,y));y+=i.height
    S.save(arq);print(S.size)
if __name__=='__main__':
    if len(sys.argv)>2 and sys.argv[1]=='ver':SAI=None;ver(sys.argv[2])
    else:tudo()
