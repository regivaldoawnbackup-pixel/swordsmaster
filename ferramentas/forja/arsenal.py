# 6.8: os desenhos das armas, todos originais. Cada elemento tem silhueta, borda, veio aceso e enfeite próprios;
# o nível põe metal, luz e peças; na fusão a lâmina é uma só: a forma do primeiro com a borda, o veio, a joia e a cor do segundo.
import modelos as V
from nobre import *
ACO=['1b1f2a','343b4b','59637a','8791a8','b9c3d4','e6ecf5'];NEGRO=['0b0c12','171a24','272c3a','3c4456','5a657c'];CLARO=['aeb8c8','cdd6e2','e8eef6','ffffff'];OSSO=['4a3a2c','7c6848','b09a70','dccaa0','fbf2d8'];OURO=['3e200a','7c4a12','b97f20','e8b83e','fff0b0']
TAM=(.80,.86,.92,.96,1.)
def cores(e,n,b=None,**k):
    d=V.EL[e];B=V.EL[b] if b else d;R=k.get('R',d['R']);RB=B['R'] if b else R;v=k.get('V',B['V']);f=(.12,.18,.24,.30,.34)[n-1]*k.get('forca',1)
    c=dict(e=e,n=n,b=b,marca=b or e,R=R,RB=RB,B=k.get('B') or mistura(ACO,[R[0],R[0],R[1],R[2],R[3],R[4]],f),E=k.get('E') or mistura(NEGRO,R,.30+.07*n),L=k.get('L') or mistura(CLARO,[R[3],R[4],R[4],R[4]],.10+.05*n),V=[hx(x) for x in v],G=k.get('G',B['G']),M=k.get('M',V.metal(e,n)),C=mistura(k.get('C',d['C'][0]),['14161c','23262e','3a3e49'],.45),F=B['C'][1])
    PR=['0c0d12','171920','262932','3a3e4a','59606e','868e9c'];preto=lambda q:q in('fogo','sangue','sombra','vazio','wither','supremo','dragao');tinge=lambda q,R:mistura(PR if preto(q) else ACO,[R[0],R[0],R[1],R[1],R[2],R[3]],(.16 if preto(q) else .10)+f*.6+k.get('tinta',0))
    c['escuro']=preto(e);c['B']=k.get('B') or tinge(e,R);c['BB']=tinge(b or e,RB);c['E']=k.get('E') or mistura(PR[:5],R,.22);c['EB']=mistura(PR[:5],RB,.25);c['L']=k.get('L') or mistura(['98a2b0','c0c8d2','e2e8ee','ffffff'],[R[2],R[3],R[4],R[4]],.12);return c
# ---------- veios que acendem: devolvem 0 (nada), 1 (cor) ou 2 (miolo claro) ----------
GLIFO=['00100 01110 10101 00100 01010 10001','11011 00100 00100 01110 10101 00100','00100 01010 10001 01010 00100 11111','10101 10101 01110 00100 00100 01110','01110 10001 00100 00100 10001 01110','10001 11011 10101 00100 00100 00100','00100 00100 11111 00100 01010 10001','11111 00100 01110 01110 00100 11111']
def runas(x,s,passo=9,ini=3,larg=1.):
    """letras inventadas, simétricas como um selo, de cinco pixels de largura"""
    o=np.zeros(x.shape,int);k=np.floor((s-ini)/passo).astype(int);y=np.floor(s-ini-k*passo).astype(int);c=np.floor(x/larg+2.5).astype(int);v=(k>=0)&(c>=0)&(c<5)&(y>=0)&(y<6)
    for g in range(len(GLIFO)):
        T=np.array([[int(z) for z in l] for l in GLIFO[g].split()]);m=v&(k%len(GLIFO)==g);o[m]=np.maximum(o[m],T[y[m],c[m]])
    return o
def tri(x):f=np.mod(x,1);return np.where(f<.5,4*f-1,3-4*f)
def veio(e,x,s,w,L):
    """x: distância do meio; s: ao longo; w: meia largura do miolo; L: comprimento"""
    o=np.zeros(x.shape,int);q=np.clip(s/L,0,1)
    def poe(m,k):o[m]=np.maximum(o[m],k)
    if e in('fogo','dragao'): # brasa rachada que sobe afinando
        c=1.0*np.sin(s*.24)+.4*np.sin(s*.61);g=(1-q)*w*.42+.45;poe(np.abs(x-c)<g,1);poe(np.abs(x-c)<g-.85,2);r=(np.mod(s+x*1.3,15)<1.1)&(np.abs(x)<w*(1-q*.7));poe(r,1)
    elif e=='raio':c=tri(s/13)*w*.72;poe(np.abs(x-c)<.95,1);poe((np.abs(x-c)<.5)&(np.mod(s,13)<9),2);poe((np.abs(x+c*.9)<.5)&(np.mod(s,26)<8),1)
    elif e in('agua','supremo_'):
        c=np.sin(s*.26)*w*.55;poe(np.abs(x-c)<.8,1);y=np.mod(s,14);poe((np.abs(np.hypot((x+c*.6),(y-7)*.8)-2.1)<.55)&(x*c<1),2)
    elif e=='gelo':
        poe(np.abs(x)<.55,1);y=np.mod(s,10);poe((np.abs(y-np.abs(x)*1.3-1)<.75)&(np.abs(x)<w*.8),1);poe((np.abs(x)<1.3)&(y<1.2),2)
    elif e=='terra':c=np.sin(s*.21)*1.6+np.sin(s*.07)*1.2;poe(np.abs(x-c)<.7,1);y=np.mod(s,12);poe((np.abs((x-c)-(y-3)*.7*np.where(np.floor(s/12)%2,1,-1))<.6)&(y>3)&(y<7.5),1);poe((np.abs(np.abs(x-c)-2.8)<.9)&(np.abs(y-7.4)<1),2)
    elif e=='vento':
        c=(np.mod(s,19)-9.5)/9.5;poe((np.abs(x-c*np.abs(c)*w*.8)<.62)&(np.abs(c)<.86),1);poe((np.abs(x+w*.35-c*w*.5)<.5)&(np.abs(c)<.45),2)
    elif e=='sangue':c=.8*np.sin(s*.17);poe(np.abs(x-c)<.7,1);y=np.mod(s,17);k=np.where(np.floor(s/17)%2,1,-1);poe((np.abs(x-c-k*2)<.55)&(y>4)&(y<12),1);poe(np.hypot(x-c-k*2,(y-4)*.8)<1.25,2)
    elif e=='veneno':
        poe(np.hypot(x-np.sin(np.floor(s/8)*2.4)*w*.45,np.mod(s,8)-4)<1.2+.9*sorte(s/8,0,3),1);poe(np.hypot(x-np.sin(np.floor(s/8)*2.4)*w*.45+.5,np.mod(s,8)-4.6)<.72,2);poe((np.abs(x-np.sin(s*.4)*1.2)<.5),1)
    elif e=='caos':
        c=(np.mod(s,15)<8)*2.2-1.1;poe(np.abs(x-c)<.6,1);poe((np.mod(s,15)<1.1)&(np.abs(x)<1.9),1);poe((np.mod(s,15)>=8)&(np.mod(s,15)<9.1)&(np.abs(x)<1.9),1);poe((np.abs(np.mod(s,30)-20)<1.1)&(np.abs(x-1)<1.1),2)
    elif e=='sombra':c=np.sin(s*.45)*.9;poe(np.abs(x-c)<.62,1);y=np.mod(s,22)-11;poe(np.abs(np.hypot(x*1.1,y*.75)-2.2)<.6,1);poe((np.abs(x)<.6)&(np.abs(y)<1.6),2)
    elif e=='wither':y=np.mod(s,9);poe((np.abs(x)<w*.62)&(np.abs(y-3-np.abs(x)*.5)<.7),1);poe((np.abs(x)<.6)&(y<6),2)
    elif e=='vazio':
        y=np.mod(s,24)-12;r=np.hypot(x,y*.8);poe(np.abs(r-2.7)<.62,1);poe((np.abs(x)<.55)&(np.abs(y)>3.6),1);poe((np.abs(r-2.7)<.6)&(x*.6+y>2),2)
    elif e=='astral':
        y=np.mod(s,20)-10;x0=np.sin(np.floor(s/20)*2)*1.1;a,b_=np.abs(x-x0),np.abs(y);poe((a*b_<.9)&(a<2.9)&(b_<4),1);poe((a<.9)&(b_<1.4),2);poe(sorte(x,s,9)>.965,1)
    else:o=runas(x,s);o[(o>0)&(np.mod(s,14)<7)]=2 # luz e supremo: escrita
    return o
# ---------- bordas: o recorte que o elemento dá ao fio e ao dorso ----------
def dentes(L0,t0,t1,m,alto,forma=.75,cresce=0):
    """dentes de serra num contorno [(t, largura)]"""
    b=np.array(L0,float);w=lambda t:np.interp(t,b[:,0],b[:,1]);o=[(t,x) for t,x in b if t<t0 or t>t1];E=np.linspace(t0,t1,m+1)
    for i in range(m):
        a,c=E[i],E[i+1];h=alto*(1+cresce*i/m);k=a+(c-a)*forma;o+=[(a+1e-4,w(a)),(k,w(k)+h),(k+(c-a)*.05,w(k)+h*.25),(c-1e-4,w(c))]
    return sorted(o)
def cortes(L0,ts,fundo,larg=.012):
    b=np.array(L0,float);w=lambda t:np.interp(t,b[:,0],b[:,1]);o=[(t,x) for t,x in b if all(abs(t-a)>larg*1.3 for a in ts)]
    for a in ts:o+=[(a-larg,w(a-larg)),(a-larg*.2,w(a)-fundo),(a+larg*.6,w(a)-fundo*.7),(a+larg,w(a+larg))]
    return sorted(o)
def borda(e,dorso,fio,k=1.):
    """aplica a marca do elemento aos dois contornos"""
    k*=.52
    if e=='fogo':return dentes(dorso,.30,.86,5,2.1*k,.62),fio
    if e=='dragao':return dentes(dorso,.12,.88,7,1.8*k,.35),dentes(fio,.55,.86,3,1.1*k,.7)
    if e=='raio':return sorted([(t,w+(1.7*k*((t*7)%1<.45) if .14<t<.86 else 0)) for t,w in _fino([(a,b) for a,b in dorso],8,0)]+[(x+d,float(np.interp(x,*zip(*dorso)))+(1.7*k if up else 0)) for i in range(1,6) for x,d,up in((i/7,0,1),(i/7,-.004,0),((i+.45)/7,0,1),((i+.45)/7,.02,0))]),fio
    if e=='agua':return [(t,w+.9*k*sin(t*26)*min(1,t*6)*min(1,(1-t)*6)) for t,w in _fino(dorso,60)],fio
    if e=='gelo':return dentes(dorso,.14,.80,4,2.6*k,.85),dentes(fio,.30,.72,2,1.4*k,.85)
    if e=='terra':return cortes(dorso,(.22,.41,.63,.80),2.0*k,.018),cortes(fio,(.33,.70),1.5*k,.016)
    if e=='vento':return dentes(dorso,.45,.90,3,2.2*k,.9),fio
    if e=='sangue':return dentes(dorso,.10,.52,4,2.3*k,.25),fio
    if e=='veneno':return dorso,dentes(fio,.12,.62,7,1.2*k,.5)
    if e=='caos':return cortes(dorso,(.30,.58),2.6*k,.03),dentes(fio,.42,.60,1,2.4*k,.5)
    if e=='sombra':return dentes(dorso,.55,.92,3,2.4*k,.30),cortes(fio,(.48,),1.8*k,.02)
    if e=='wither':return dentes(dorso,.10,.80,8,1.3*k,.5),fio
    if e=='vazio':return cortes(dorso,(.5,),3.0*k,.06),fio
    if e=='astral':return dentes(dorso,.62,.80,1,3.0*k,.5),dentes(fio,.62,.80,1,1.6*k,.5)
    if e=='luz':return dentes(dorso,.06,.16,1,2.4*k,.5),dentes(fio,.06,.16,1,2.4*k,.5)
    return dentes(dorso,.70,.88,1,2.4*k,.4),dentes(fio,.20,.34,1,2.0*k,.6)
def _fino(b,n,passos=0):
    b=np.array(b,float);t=np.linspace(b[0,0],b[-1,0],n)
    if passos:t=np.unique(np.concatenate([t]+[[i/passos-1e-3,i/passos+1e-3] for i in range(1,passos)]))
    return [(x,float(np.interp(x,b[:,0],b[:,1]))) for x in t if b[0,0]<=x<=b[-1,0]]
# ---------- pintura das lâminas ----------
def perto(m,r=1):
    """vizinhança de uma máscara: o clarão em volta do que acende"""
    q=np.pad(m,r);o=np.zeros(m.shape,bool);H,W=m.shape
    for j in range(-r,r+1):
        for i in range(-r,r+1):
            if abs(i)+abs(j)<=r:o|=q[r+j:r+j+H,r+i:r+i+W]
    return o
def fogueia(c,g,z,ultimo):
    """a cor do veio: quase branca na guarda, pura no meio e funda no fim"""
    q=np.clip(g/max(ultimo,.01),0,1);R=c['RB'];V0,V1=c['V'];return tom([V1,V1*.5+V0*.5,V0,V0*.86+hx(R[2])*.10,V0*.62+hx(R[1])*.30],np.clip(q-.22*(z>1),0,1))
def polido(c,b,k,U,Vv,g,semente=0,pal='B'):
    """aço de espelho: base em facetas e dois reflexos inclinados que atravessam a lâmina"""
    y=Vv+U*1.9+semente*7;r=.15*(np.mod(y,41)<3.2)+.09*(np.abs(np.mod(y,41)-6.2)<1.1)+.10*(np.abs(np.mod(y,67)-40)<2.0);m=mancha(U*.9,Vv*.35,semente);b=b+r*np.clip(.35+k,0,1)+.022*np.where(np.abs(m)>.55,m,0)-.16*np.exp(-Vv/7)+.12*g
    return tom(c[pal],b)
def aco(c,L,corte='LR',miolo=.40,meio=0.,luz=(.05,.72),fio=1.15,veios=True,escuro=True,semente=0,mistura_=True):
    """aço polido: fio branco, chanfro claro separado por uma linha, facetas, miolo escuro e o elemento subindo da guarda"""
    n,e,b=c['n'],c['e'],c['b']
    def f(U,Vv,t,uL,uR):
        w=np.maximum(uR-uL,.1);k=np.clip((U-uL)/w,0,1);cen=uL+w*(.5+meio);x=U-cen;g=(t-t.min())/(np.ptp(t)+1e-9);gr=sorte(U*1.4,Vv*1.4,semente)*2-1
        if corte=='R':base=np.where(k<.22,.50,.26+.30*k)
        elif corte=='L':base=np.where(k>.78,.50,.26+.30*(1-k))
        else:base=np.where(k<.5,.62-.10*k,.36+.10*(k-.5)) # a luz vem da esquerda: um lado claro, outro na sombra
        o=polido(c,base,k,U,Vv,g,semente)
        q=np.clip(1-g/.55,0,1)**1.6*(.0,.22,.30,.38,.46)[n-1];o=o*(1-q[...,None])+tom(c['R'],.20+.55*base)*q[...,None] # a cor do elemento nasce na guarda e some no aço
        if b and mistura_: # na fusão o segundo metal entra aos poucos, em grãos, até a ponta
            z=np.clip((g-.34)/.34+.30*gr,0,1)[...,None];z=np.round(z*3)/3;o=o*(1-z)+polido(c,base,k,U,Vv,g,semente,'BB')*z
        ml=miolo*w/2;esc=escuro and n>1
        if esc:
            fim=luz[1]+.10;q=np.clip(1-(g-(fim-.16))/.16,0,1) if corte=='LR' else np.ones(g.shape);mm=ml*(q**.8) if corte=='LR' else np.minimum(ml,1.4);v=(np.abs(x)<mm)&(g<fim);E=tom(c['E'],.20+.16*k+.10*(np.mod(Vv+U*1.9,41)<3.2));o[v]=E[v]
            a_=(x<-mm+.7)&v;o[a_]=tom(c['E'],.02);a_=(x>=mm)&(x<mm+.75)&(g<fim)&(mm>.5);o[a_]=(o*.45+tom(c['L'],.45)*.55)[a_] # a parede do sulco: uma sombra e uma luz
        ch=np.maximum(fio*1.05,w*.17)
        for lado,pe,cl in(('R',uR-U,0),('L',U-uL,.12)):
            if lado in corte:
                v=pe<ch;o[v]=(o*.30+tom(c['L'],.22+cl+.30*(1-pe/ch)+.22*(np.mod(Vv+U*1.9,41)<3.2))*.70)[v];v=(pe>=ch)&(pe<ch+.62);o[v]*=.66;v=pe<fio*.72;o[v]=tom(c['L'],.95)
        if veios and n>1:
            Lm=Vv.max();y=(Vv-luz[0]*Lm);fim=min((.40,.50,.60,.70)[n-2],luz[1]);z=veio(c['marca'],x,y,np.maximum(ml*.8,1.2),(luz[1]-luz[0])*Lm)
            z=np.where((y>0)&(g<fim)&(np.abs(x)<np.maximum(ml,1.7))&(uR-U>1.6)&(U-uL>(1.6 if 'L' in corte else .5)),z,0);ac=z>0;h=perto(ac,2)&~ac&(np.abs(x)<np.maximum(ml,1.7)+.6);h1=perto(ac)&h;o[h]=(o*.86+c['V'][0]*.14)[h];o[h1]=(o*.66+c['V'][0]*.34)[h1];o[ac]=fogueia(c,g,z,fim)[ac];return o,ac
        return o
    return f
def metal(pal,claro=True,mais=0,s=0,runa=None,cor=None,friso=None):
    """placa de metal: borda clara de cima, escura de baixo, miolo em manchas"""
    def f(X,Y,D,L):
        m_=mancha(X,Y,s);k=.40+.06*m_*(np.abs(m_)>.4)+.03*(sorte(X,Y,s)*2-1)+mais+.004*(X-Y*.5);k=np.where(D<3.2,.44+.26*L+.04*m_,k);k=np.where((D<1.1)&claro,.58+.36*L,k);o=tom(pal,k)
        if friso is not None:v=(D>1.75)&(D<3.15);o[v]=tom(friso,.22+.25*L)[v]
        if runa is not None:z=runa(X,Y,D);o[z>0]=np.where((z>1)[...,None],cor[1],cor[0])[z>0];return o,z>0
        return o
    return f
# ---------- cabos ----------
def cabo(p,c,y0,y1,r=1.9,estilo='couro',chato=1.18,cen=lambda y:0):
    P=c['C'];F=c['F'];ys=np.linspace(y0,y1,9);forma=lambda t:r*(1+.10*sin(pi*t))
    def pinta(g,v,k,S):
        a=np.mod(g/(2*pi),1);o=tom(P,k)
        if estilo=='ito': # fita trançada com losangos
            z=np.abs(tri(v/7.0+np.round(a*2)*0));d=np.abs(np.mod(a*2,1)-.5)*2;l=np.abs(tri(v/14.));q=(d<.62*(1-l)+.02);l=np.abs(tri(v/9.+.25));q=d<.5*(1-l);u=np.abs(np.mod(g,pi)-pi/2)*r*chato;y=np.mod(v,5.6)-2.8;o=tom(mistura(P,['0c0e13','1c2028','343a46'],.35),k+.04-.10*(np.mod(v+u*1.2,2.8)<.9));q=(u*1.0+np.abs(y)*.86<1.95);o[q]=tom(mistura(['5a564a','98917c','d8d0b4'],F,.18),k+.10*(y>0))[q]
        elif estilo=='couro':z=np.mod(v+a*6,6);o=tom(P,k-.05);o[z<1.6]=tom(mistura(P,F,.38),k+.05)[z<1.6];b=(z>=1.6)&(z<2.4);o[b]=tom(P,k-.28)[b]
        elif estilo=='escama':z=np.mod(v+np.floor(a*8)%2*2,4);o=tom(P,k+.16-.12*z)
        elif estilo=='osso':o=tom(OSSO,k-.02);z=np.mod(v,9)<1.2;o[z]=tom(OSSO,k-.45)[z]
        return o
    p.tubo([(cen(y),y,0) for y in ys],forma,P,10,chato,pinta)
def anel(p,y,r,M,h=1.6,chato=1.1,lados=10,x0=0):p.torno([(y-h/2,r*.86),(y-h*.28,r),(y+h*.28,r),(y+h/2,r*.86)],M,lados,x0=x0,chato=chato)
# ---------- enfeite do segundo elemento (ou do próprio, nos níveis altos): sai da guarda e abraça a lâmina ----------
def broto(p,c,e,y=33,x=4.4,k=1.,z=0):
    R=V.EL[e]['R'];G=V.EL[e]['G'];VV=[hx(v) for v in V.EL[e]['V']];M=c['M']
    for s in(1,-1):
        T=lambda q:[(s*(x+a*k),y+b*k) for a,b in q]
        if e in('gelo','astral','supremo'):p.cristal((s*x*.6,y-1),(s*(x+4*k),y+11*k),1.5*k,R,brilha=e!='gelo');p.cristal((s*x*.7,y-2),(s*(x+6.4*k),y+4.6*k),1.1*k,R)
        elif e in('fogo','dragao'):p.placa(T([(-2,-2),(1.6,0),(3.4,4),(2.6,7),(5,11),(2,9.6),(1.4,14),(-.4,8),(.2,4)]),[(0,.3),(1.1,.95)],_chama(R,VV))
        elif e=='raio':p.placa(T([(-1,-2),(3.4,2),(1.8,4),(5,8.4),(2.4,8.2),(4,14),(-.4,7),(1.6,6.2)]),[(0,.35),(.9,.9)],metal(R,mais=.2))
        elif e in('agua','vento'):cam=suave([(s*x*.7,y-2),(s*(x+3*k),y+1),(s*(x+4.2*k),y+7*k),(s*(x+1.4*k),y+10*k),(s*(x+.6*k),y+7.4*k)],5);p.tubo(cam,lambda t:1.25*k*(1-t*.8),R,6,.8)
        elif e in('terra','veneno'):
            cam=suave([(s*x*.6,y-2),(s*(x+2.4),y+2),(s*(x+.4),y+7*k),(s*(x+2.2),y+12*k)],6);p.tubo(cam,lambda t:.95*(1-t*.7),V.EL['terra']['R'][:4] if e=='terra' else R,5)
            for i in(7,12,16):a=cam[i];p.cristal((a[0],a[1]),(a[0]+s*3*k,a[1]+2.6*k),.95*k,[R[2],R[3],R[4],VV[0]] if e=='veneno' else ['1e5a20','3c9a34','70d850','c8ffa0'],5,.45,e=='veneno',.4)
        elif e=='sangue':p.placa(T([(-2,-2),(3,0),(6.6,5),(7.4,11),(4.4,7),(2,5.4),(1.8,8),(0,4)]),[(0,.25),(1,.9)],metal(R,mais=.05))
        elif e=='luz':
            for i,(a,b) in enumerate(((7,9),(5,12.4),(2.6,14.4))):p.placa(fita(bez((s*x*.6,y-1),(s*(x+a*k*.9),y+b*.25*k),(s*(x+a*k),y+b*k)),lambda t:1.35*k*sin(pi*min(1,.25+t*.75))+.05),[(0,.3),(.8,.6+.15*i)],metal(R,mais=.2))
        elif e=='caos':q=[(1,-1,4.4,5),(5,3,3,7),(3,9,2.4,5)];[p.placa(T([(a,b),(a+w*.7,b+h*.3),(a+w*.4,b+h),(a-w*.2,b+h*.5)]),[(0,.4),(.9,1)],metal(OURO if (i+(s>0))%2 else R,mais=.1)) for i,(a,b,w,h) in enumerate(q)]
        elif e in('sombra','vazio'):p.placa(T([(-2,-2),(3,-1),(7,4),(7,12),(4.8,6),(1.6,3),(.6,6)]),[(0,.25),(1,1)],metal(R,mais=.1))
        else:p.tubo(suave([(s*x*.6,y-2),(s*(x+4*k),y),(s*(x+5*k),y+6*k),(s*(x+2.4*k),y+11*k)],5),lambda t:1.35*k*(1-t)**.8+.06,OSSO,6)
def _chama(R,VV):
    def f(X,Y,D,L):k=.35+D*.16+.12*mancha(X,Y);return tom(list(R)+[VV[0]],k),np.zeros(X.shape,bool)
    return f
def lascas(p,c,q,R=None,k=1):
    """pedaços soltos no ar, como na lâmina que se desfaz"""
    R=R or c['RB']
    for i,(x,y,t) in enumerate(q):p.placa([(x-1.5*t*k,y-1.2*t),(x+.4*t*k,y-2.4*t),(x+1.7*t*k,y+.6*t),(x-.2*t*k,y+2.8*t)],[(0,.25),(.8*t,.8*t)],metal(R,mais=.12))
# ---------- 1. katanas ----------
def curvo(L,Y0,k,ini=0):return lambda t:(-k*t*t+ini*t,Y0+L*t)
KAT=dict( # curva, meia largura do dorso e do fio na base e perto da ponta
 fogo=dict(k=9,d=(2.5,2.0),f=(2.7,2.3)),raio=dict(k=3.0,d=(2.3,1.8),f=(2.4,2.0)),agua=dict(k=14,d=(2.2,1.8),f=(2.4,2.1),comp=1.06),vento=dict(k=12,d=(2.4,2.1),f=(2.4,2.4)),sangue=dict(k=10,d=(2.3,2.0),f=(2.7,2.5)))
def tsuba(p,c,e):
    """guarda deitada, vista de cima como um desenho, e com relevo de lado"""
    n=c['n'];M=c['M'];N=48;A=np.linspace(0,2*pi,N,endpoint=False);u=A/(2*pi)
    if n<2:r=np.full(N,4.9)
    elif e=='fogo':f=(u*6)%1;r=5.0+1.9*np.where(f<.72,f/.72,(1-f)/.28)
    elif e=='raio':f=(u*8)%1;r=4.8+2.0*np.abs(1-2*f)
    elif e=='agua':r=5.7+.75*np.sin(6*A)
    elif e=='vento':f=(u*4)%1;r=4.5+2.5*f**1.4
    else:r=4.7+2.0*np.abs(np.cos(2.5*A))**1.6
    q=[(a*cos(g),a*sin(g)*.86) for a,g in zip(r,A)];i=len(p.q)
    def pin(X,Y,D,L):
        o=tom(M,.45+.35*L+.1*mancha(X,Y));v=D<1.1;o[v]=tom(M,.8+.2*L)[v];R_=np.hypot(X,Y/.86)
        if n>1:z=(np.abs(R_-3.6)<.55);o[z]=tom(c['RB'],.45+.3*L)[z]
        return o
    p.placa(q,[(0,.6),(.8,1.25)],pin);p.move(i,lambda v:np.stack([v[:,0],28.6+v[:,2],-v[:,1]],1))
    p.torno([(29.3,2.9),(29.9,2.9)],c['E'],12,chato=.8);p.torno([(26.6,2.2),(27.8,2.5)],c['E'],12,chato=.95)
def bainha(e,n,b=None):
    """a bainha de cada katana: laca na cor do elemento, boca e ponta de metal, cordão enrolado. Mesma curva da lâmina, no mesmo lugar."""
    p=Peca();c=cores(e,n,b);K=KAT[e];M=c['M'];L=99*TAM[n-1]*K.get('comp',1);cen=curvo(L,30.5,K['k']*TAM[n-1]);R=c['R'];RB=c['RB'];r=3.15+.05*n
    laca=mistura(['08090d','10121a','1a1d28','2c303e','525a70','9aa4ba'],[R[0],R[0],R[0],R[1],R[2],R[3]],.42 if n>1 else .15);T=np.linspace(.034,1.02,16);cam=[(cen(t)[0]-.05,cen(t)[1]) for t in T]
    def pinta(g,v,k,S):
        o=tom(laca,k*.62+.03);br=np.abs(np.cos(g-2.2)-.92)<.05;o[br]=tom(laca,.86)[br] if False else tom(laca,np.full(v.shape,.80))[br]
        z=(v>12)&(v<27);q=z&(np.mod(v,2.6)<1.7);o[z]=tom(laca,.04)[None] if False else tom(laca,np.full(v.shape,.05))[z];o[q]=tom(mistura(c['C'],RB,.55),k*.8+.1)[q] # cordão
        if n>2: # faixas finas perto da ponta
            for y in(S-16,S-20,S-24)[:n-2]:q=np.abs(v-y)<.6;o[q]=tom(RB,k+.1)[q]
        return o
    p.tubo(cam,r,laca,10,.60,pinta)
    def aro(t0,t1,g,pal):p.tubo([cen(t) for t in np.linspace(t0,t1,3)],r+g,pal,10,.62)
    aro(.030,.062,.45,M);aro(.965,1.03,.40,M);aro(.30,.315,.35,M)
    if n>1:p.placa([(cen(.105)[0]-r-2.0,cen(.10)[1]-2),(cen(.105)[0]-r+.6,cen(.10)[1]-2.6),(cen(.105)[0]-r+.6,cen(.10)[1]+2.6),(cen(.105)[0]-r-2.0,cen(.10)[1]+2)],[(0,.7),(.5,1.2)],metal(M)) # a presilha do cordão
    if n>3:poe_simbolo(p,c,c['marca'],cen(.50)[0],cen(.50)[1],.22,2.0,n>4,alto=.35)
    return p
def tempera(e,Vv):
    """o hamon: a altura da linha da têmpera, com o desenho do elemento"""
    if e=='fogo':f=np.mod(Vv,8.5)/8.5;return 2.3*np.where(f<.68,f/.68,(1-f)/.32)**1.3+.2 # línguas de fogo
    if e=='raio':return 1.15+1.05*tri(Vv/7.5)
    if e=='agua':return 1.2+.95*np.sin(Vv*.55)
    if e=='vento':return 1.0+.8*np.sin(Vv*.22)+.35*np.sin(Vv*.51)
    if e=='sangue':f=np.mod(Vv,11)-5.5;return .5+2.1*np.exp(-(f/1.7)**2) # gotas
    return 1.+.6*np.sin(Vv*.36)
def katana(e,n,b=None,comp=1.,**kw):
    p=Peca();c=cores(e,n,b,tinta=.55 if e=='sangue' else .30,**kw);K=KAT[e];L=99*TAM[n-1]*comp*K.get('comp',1);Y0=30.5;cen=curvo(L,Y0,K['k']*TAM[n-1]);g=.98+.045*n;m=c['marca']
    d0,d1=(x*g for x in K['d']);f0,f1=(x*g for x in K['f'])
    D=[(0,d0),(.5,(d0+d1)/2),(.94,d1),(1,d1*.96)];F=[(0,f0),(.5,(f0+f1)/2),(.945,f1),(.975,f1*.35),(1,-d1*.93)]
    def pinta(U,Vv,t,uL,uR):
        w=np.maximum(uR-uL,.1);k=np.clip((U-uL)/w,0,1);pe=uR-U;do=U-uL;lom=do<w*.30;g=t;ac=np.zeros(U.shape,bool)
        o=polido(c,np.where(lom,.56,.24+.20*k),k,U,Vv,g,3);v=(do>=w*.30)&(do<w*.30+.6);o[v]*=.62 # shinogi: a quina que separa o dorso do plano
        if n>1:q=np.clip(1-g/.6,0,1)**1.5*(.0,.25,.35,.45,.55)[n-1];o=o*(1-q[...,None])+tom(c['R'],.12+.5*k)*q[...,None]
        if b:z=np.clip((g-.34)/.34+.3*(sorte(U*1.4,Vv*1.4,1)*2-1),0,1)[...,None];z=np.round(z*3)/3;o=o*(1-z)+polido(c,.24+.20*k,k,U,Vv,g,3,'BB')*z
        # a têmpera: névoa clara e, na beira dela, a linha do elemento
        h=1.35+tempera(m,Vv)*(.55+.09*n);v=(pe<h)&(t<.985);o[v]=(o*.22+tom(c['L'],.10+.42*(1-pe/h)+.16*(np.mod(Vv+U*1.9,41)<3.2))*.78)[v];li=(pe>=h)&(pe<h+.62)&(t<.93)&(do>w*.30+.6)
        if n>1:o[li]=(o*.35+hx(c['RB'][3])*.65)[li]
        if n>3:
            z=li&(t<(.45,.80)[n-4]);ac|=z;o[z]=fogueia(c,t,np.ones(U.shape),.9)[z]
        if n>2: # um sulco aceso junto do dorso, que afina até sumir
            f=(np.abs(do-w*.16)<.34)&(t>.035)&(t<(.34,.50,.66)[n-3]);h_=perto(f)&~f&lom;o[h_]=(o*.62+c['V'][0]*.38)[h_];ac|=f;o[f]=fogueia(c,t,np.full(U.shape,1),(.34,.50,.66)[n-3])[f]
        v=(t>.948)&(t<.956);o[v]*=.6;v=t>=.956;o[v]=(o*.35+tom(c['L'],.62)*.65)[v];v=(pe<.8)|(t>.95)&(pe<1.0);o[v]=tom(c['L'],.97)
        return (o,ac) if ac.any() else o
    p.lamina(cen,D,F,pinta,1.15,'R',.42,n=34,lombo=.8)
    p.placa([(-d0-.6,29.4),(f0+.6,29.4),(f0+.5,32.4),(f0-.6,33.6),(0,34.4),(-d0+.6,33.6),(-d0-.5,32.4)],[(0,1.1),(.5,1.55)],metal(c['M'],mais=.08)) # habaki
    tsuba(p,c,e);cabo(p,c,0,27,1.75,'ito' if n>1 else 'couro',1.3);anel(p,26.2,2.15,c['M'],1.5,1.3);anel(p,24.4,1.98,c['E'],.7,1.3);p.torno([(-2.4,1.2),(-1.9,2.0),(.9,2.15),(1.5,1.85)],c['M'],10,chato=1.3)
    if n>1:p.torno([(1.5,2.0),(2.1,2.0)],c['RB'],10,chato=1.3)
    if n>2: # menuki: um enfeite pequeno preso na fita
        for g_ in(1,-1):p.cristal((-.3,12.2,g_*2.2),(.3,16.8,g_*2.2),.85,c['M'] if n<5 else c['G'],5,.5,n>4)
    if b and n>2:broto(p,c,b,30.4,3.0,.40)
    return p
# ---------- 2. foices ----------
def haste(p,c,y1,r=1.55,y0=3,estilo=None,brilho=True):
    n=c['n'];M=c['M'];P=c['C'];V0=c['V']
    def pinta(g,v,k,S):
        o=tom(P,k);a=np.mod(g/(2*pi),1);z=(v>14)&(v<34);q=np.mod(v+a*5,5)<1.3;o[z]=tom(mistura(P,c['F'],.35),k-.12)[z];o[z&q]=tom(c['F'],k+.15)[z&q]
        ac=np.zeros(v.shape,bool)
        if n>2:h=(v>42)&(v<S-12)&(np.abs(np.mod(v+a*18,18)-2)<.62);o[h]=V0[0];ac=h if n>3 else ac
        return o,ac
    p.tubo([(0,y,0) for y in np.linspace(y0,y1,9)],lambda t:r*(1-.08*t),P,8,1.05,pinta)
    for y in((13,35) if n<3 else (13,35,y1-14)):anel(p,y,r+1.0,M,2.6)
    p.torno([(y0-1,r+.3),(y0+1,r+.9),(y0+3,r+.2)],M,8)
    p.cristal((0,y0-5.4),(0,y0+.6),1.7,M,6,.72)
def lam_livre(p,c,cam,le,ld,corte='R',esp_=1.4,miolo=.34,luz=(.08,.74),marca=True,n=34,k=1.,crista=.5):
    """lâmina que segue um caminho qualquer, com a borda do elemento"""
    P=np.array(cam,float);S=np.concatenate([[0],np.cumsum(np.linalg.norm(np.diff(P,axis=0),axis=1))]);L=S[-1];S=S/L;cen=lambda t:(np.interp(t,S,P[:,0]),np.interp(t,S,P[:,1]));D,F=le,ld
    if marca and c['n']>1:D,F=borda(c['marca'],D,F,(0,.4,.7,.9,1)[c['n']-1]*k)
    p.lamina(cen,D,F,aco(c,L,corte,miolo,(-.10 if corte=='R' else .10 if corte=='L' else 0),luz,semente=int(P[0,0]+50)),esp_,corte,crista,n=n);return cen
def foice(e,n,b=None,rustico=False,**kw):
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];k=TAM[n-1];Y=104;haste(p,c,Y-2);R=c['R']
    X=lambda q:[(x*k,Y+y*k) for x,y in q]
    # a lâmina grande: nasce do lado de cá do cabo, sobe e desaba em gancho
    cam=suave(X([(7,-2),(-7,7),(-23,10),(-39,3),(-50,-13),(-54,-35)]),8)
    D=[(0,1.2),(.10,3.6),(.35,5.4),(.70,4.0),(1,.02)];F=[(0,1.4),(.12,5.0),(.38,7.6),(.70,5.4),(.90,2.2),(1,.02)]
    if rustico:D=[(0,1),(.1,2),(.7,2),(1,.02)];F=[(0,1),(.12,2.8),(.6,3.0),(1,.02)]
    lam_livre(p,c,cam,F,D,'L',1.7,.34,(.12,.80)) # o fio é o de dentro
    if n>2: # segunda garra, menor, por baixo
        lam_livre(p,c,suave(X([(-3,-9),(-12,-7),(-20,-11),(-25,-21)]),7),[(0,1),(.3,2.6),(1,.02)],[(0,1),(.3,1.5),(1,.02)],'L',1.1,.3,(.15,.7),False,14)
    # contrapeso: bico de corvo do outro lado
    lam_livre(p,c,suave(X([(-2,0),(8,3),(14,10),(14,20 if n>1 else 14)]),6),[(0,2.4),(.4,2.4),(1,.02)],[(0,2.4),(.4,1.6),(1,.02)],'L',1.3,.3,(.2,.7),False,14)
    q=[(0,-13),(4,-11),(5.6,-4),(4.4,2),(7,8),(3.4,8.6),(0,17)];p.placa(par([(x,Y+y) for x,y in q]),[(0,1.3),(1.2,2.5),(2.2,2.9)],metal(M,friso=c['RB'] if n>2 else None))
    if n>1:p.gema(0,Y-2,2.7,c['G'],1.35,2.7,.6)
    if n>3:
        for s in(1,-1):p.placa([(s*x,Y+y) for x,y in [(3,-12),(7.6,-15),(9,-22),(5.6,-18.6),(3.4,-21),(1.4,-16)]],[(0,.35),(.9,1.1)],metal(R,mais=.1))
    if n>4: # estilhaços de vazio em volta da joia
        for i in range(6):a=i*pi/3+.3;x,y=11*cos(a),Y-3+11*sin(a)*.9;p.cristal((x-.5*sin(a)*4,y+.5*cos(a)*4),(x+.5*sin(a)*4,y-.5*cos(a)*4),.9,c['G'][1:],5,.5,True)
    if b:broto(p,c,b,Y+4,3.6,.9)
    return p
# ---------- 3. lança e tridente ----------
def folha(p,c,y0,L,w,forma='folha',marca=True,esp_=1.7,miolo=.36,k=1.,x=0):
    F={'folha':[(0,.42),(.05,.62),(.10,.55),(.30,1),(.46,.92),(1,.02)],'punhal':[(0,.8),(.12,1),(.62,.74),(.84,.62),(1,.02)],'larga':[(0,.55),(.10,1.0),(.30,.82),(.55,.88),(.80,.60),(1,.02)]}[forma];D=[(t,v*w) for t,v in F];E=list(D)
    if marca and c['n']>1:D,E=borda(c['marca'],D,E,(0,.4,.7,.9,1)[c['n']-1]*k)
    p.lamina(lambda t:(x,y0+L*t),D,E,aco(c,L,'LR',miolo,0,(.06,.76)),esp_,'LR',.5,n=26)
def lanca(e,n,b=None,**kw):
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];k=TAM[n-1];Y=78;haste(p,c,Y-2);R=c['R']
    folha(p,c,Y+7,52*k,5.6+.25*n,'larga')
    # lua deitada atrás da lâmina, com pontas para cima
    lua=[(0,-3.6),(6,-3.2),(12.6,1),(17,8.4),(18,18),(13.6,11.4),(8.6,7),(4,5.6),(0,5.4)] if n>1 else [(0,-3),(6,-2.6),(11,1.4),(13.6,7),(8.6,4.4),(0,5)]
    p.placa(par([(x*(.58+.046*n),Y+4+y*(.58+.046*n)) for x,y in lua]),[(0,.35),(1.3,1.6),(2.6,2.1)],metal(M,friso=c['RB'] if n>2 else None))
    if n>2: # asas menores embaixo, da cor do elemento
        q=[(0,-10),(4,-10.4),(9,-7),(12.4,-1.4),(7.6,-3.4),(3,-3.6),(0,-3)];p.placa(par([(x,Y+y) for x,y in q]),[(0,.3),(1.1,1.4)],metal(R,mais=.08))
    p.torno([(Y-8,1.9),(Y-5,3.0),(Y-1,3.2),(Y+1.5,2.6)],M,8)
    if n>1:p.gema(0,Y+4,2.5,c['G'],1.3,2.0,.7)
    if n>3: # constelação: estrelas presas no ar, de cada lado
        for s,y,t in((1,30,1),(-1,24,.85),(1,44,.7),(-1,39,.8))[:n-3]:
            t*=.7;x=s*(11.4+(y%5)*.3);q=[(x+(3.4 if i%2==0 else 1.05)*t*cos(a),Y+y+(4.6 if i%2==0 else 1.05)*t*sin(a)) for i,a in enumerate(np.linspace(0,2*pi,8,endpoint=False))];ini=len(p.q);p.placa(q,[(0,.2),(.9,.8)],metal(c['G'],mais=.2));p.b[ini:]=[True]*(len(p.b)-ini)
    if n>9: # fita de seda
        for s in(1,-1):p.tubo(suave([(s*2,Y-7,0),(s*6,Y-11,1),(s*5,Y-18,-.6),(s*8.4,Y-24,.6),(s*6.6,Y-31,0)][:4+(n>3)],5),lambda t:1.15*sin(pi*min(1,.25+t*.75))+.12,c['RB'],5,.35)
    if b:broto(p,c,b,Y+8,4.6,.9)
    return p
def tridente(e,n,b=None,**kw):
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];k=TAM[n-1];Y=80;haste(p,c,Y-4);O=OSSO if n>1 else M
    folha(p,c,Y+7,45*k,4.6,'punhal',esp_=1.8)
    for s in(1,-1):
        cam=suave([(s*2,Y+1),(s*11,Y+1),(s*15.4,Y+9),(s*13.4,Y+20),(s*14.6,Y+9+34*k)],7);D=[(0,1.8),(.35,2.9),(.62,2.8),(1,.02)];F=[(0,1.8),(.35,2.4),(.62,2.0),(1,.02)]
        lam_livre(p,c,cam,D if s<0 else F,F if s<0 else D,'L' if s<0 else 'R',1.5,.30,(.34,.86),k=.7)
        if n>2:p.placa([(s*x,Y+y) for x,y in((13,4),(17,3),(22,8),(23,16),(18.6,11.6),(14.6,10.6))],[(0,.3),(1,1.2)],metal(O))
    # caveira no encaixe
    if n>1:
        t=.72+.056*n;q=[(0,-7.4),(3.4,-7.4),(3.8,-3.6),(6.2,-1.6),(7.0,3),(5.6,7.6),(2.4,9.8),(0,10)]
        def cara(X,Y_,D,L):
            o=tom(O,.52+.30*L*(D<3)+.12*mancha(X,Y_));x=np.abs(X)/t;y=(Y_-Y)/t;z=(np.hypot((x-3)*1.0,(y-2)*.85)<1.9);f=(x<.75)&(y>-2.6)&(y<-.4)|(np.abs(y+5.2)<2)&(np.mod(X/t+.5,2)<.7)&(y<-3.4);o[f]=hx('1a1210');o[z]=hx('0c0808');ac=(np.hypot(x-3,y-2.2)<1.1)&(n>2);o[ac]=c['V'][0];return o,ac
        p.placa(par([(x*t,Y+y*t) for x,y in q]),[(0,1.6),(1.2,3.2),(2.4,4.0)],cara)
        if n>3:
            for s in(1,-1):p.tubo(suave([(s*4.6,Y+7,0),(s*9,Y+10,2),(s*9.6,Y+16,2.6),(s*7,Y+20,2)],5),lambda t:1.5*(1-t)**.8+.05,O,6)
    else:p.torno([(Y-6,2),(Y-2,3.4),(Y+5,3.2),(Y+8,2)],M,8)
    if n>2: # vértebras no alto do cabo
        for i in range(n):y=Y-10-i*4.4;p.torno([(y-1.5,1.6),(y-.6,2.7),(y+.7,2.5),(y+1.5,1.5)],O,7);[p.cristal((s*2,y),(s*(5.6-.4*i),y-2.2),.75,O,4,.3) for s in(1,-1)]
    if b:broto(p,c,b,Y+9,3.6,.8)
    return p
# ---------- 4. espadas de duas mãos e de cavaleiro ----------
def pomo(p,c,estilo='roda',y=2.4):
    n=c['n'];M=c['M']
    if estilo=='roda':
        q=[(4.2*cos(a),y+4.2*sin(a)) for a in np.linspace(0,2*pi,12,endpoint=False)];p.placa(q,[(0,1.0),(1.0,1.9)],metal(M,friso=c['E']));p.torno([(-3.4,.3),(-2.4,1.3),(-1.4,1.1)],M,6)
        if n>2:p.gema(0,y,1.9,c['G'],1,1.9,.5)
    elif estilo=='garra':
        p.torno([(0,1.3),(2,2.4),(5,2.2),(6.4,1.8)],M,8)
        for s in(1,-1):p.tubo(suave([(s*1.6,3),(s*3.6,0),(s*2.6,-4.4),(s*.4,-6.4)],5),lambda t:1.05*(1-t)**.7+.05,M,6)
        if n>2:p.gema(0,-1.8,1.6,c['G'],1.2,.6,1)
    elif estilo=='cristal':p.torno([(1.6,1.4),(3,2.4),(5,2.1)],M,8);p.cristal((0,-4.6),(0,3),2.0,M,6,.62)
    else:p.torno([(-1.4,.9),(-.4,2.3),(2.4,2.6),(4.4,2.0)],M,8)
def reta(e,n,b=None,comp=1.,larga=1.,guarda='asas',ponta='lanca',cabo_='couro',pomo_='roda',miolo=.38,marca=None,racha=False,**kw):
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];R=c['R'];L=98*TAM[n-1]*comp;Y0=31;w=larga*(.84+.04*n);k=(0,.4,.75,.95,1.)[n-1];m=marca or c['marca']
    F={'lanca':[(0,5.0),(.05,5.6),(.55,4.9),(.80,4.4),(1,.02)],'laje':[(0,6.0),(.5,6.4),(.90,6.7),(.915,6.0),(1,1.4)],'garfo':[(0,5.0),(.35,4.4),(.72,5.8),(.86,4.6),(1,.02)],'folha':[(0,3.4),(.22,3.2),(.62,5.2),(.80,4.2),(1,.02)]}[ponta]
    D=[(t,v*w) for t,v in F];E=list(D)
    if ponta=='laje':D=[(0,6*w),(.93,6.6*w),(1,5.2*w)];E=[(0,6*w),(.80,6.5*w),(.9,4.4*w),(1,-4.6*w)]
    if n>1:
        D,E=borda(m,D,E,k*(larga**.7))
        if b:D,E=borda(e,D,E,.45*k) if e in('dragao','terra') and b!=e else (D,E)
    p.lamina(lambda t:(0,Y0+L*t),D,E,aco(c,L,'LR',miolo,0,(.05,.70),1.2*larga**.4,semente=ord(e[0])),1.7*larga**.6,'LR',.5,n=30)
    P=lambda q,z,pin,**k_:p.placa(par([(x*(.70+.06*n),29+(y-29)*(.70+.06*n)) for x,y in q]),z,pin,**k_)
    if guarda=='asas':
        if n>1: # asas abertas, pena por pena
            for s in(1,-1):
                for i in range(min(5,n+1)):
                    a=[(2,27),(9+i*1.4,24.6+i*1.4),(18.5-i*2.6,29+i*2.4),(21.5-i*3.4,38+i*3.4)];q=fita([(s*x,y) for x,y in bez(*a,n=11)],lambda t:2.3*sin(pi*min(1,.22+t*.78))**.7+.04);p.placa(q,[(0,.25),(1.0,1.15-.12*i)],metal(M if i==0 else c['L'],mais=(.0 if i==0 else .06 if i%2 else -.22)),desloca=0)
        P([(0,22.5),(4.4,24),(6.6,28.6),(5.4,33),(2.6,37),(0,40)],[(0,1.4),(1.4,2.6),(2.4,3.0)],metal(M,friso=c['RB'] if n>2 else None))
    elif guarda=='raiz':
        P([(0,24),(7,24.6),(14,23),(19,25.6),(20,31),(16,34.6),(10,32.6),(5,35),(0,36)],[(0,1.3),(1.6,2.7),(3,3.2)],metal(M,friso=c['E']))
        if n>2:
            for s in(1,-1):
                cam=suave([(s*3,33,1),(s*9,36,2.4),(s*15,33,1),(s*19,37,-1),(s*15,42,0),(s*17,47,0)][:3+n-1],5);p.tubo(cam,lambda t:1.35*(1-t*.75),V.EL['terra']['C'][0],6)
                for i in(8,13,18,23)[:n-1]:
                    if i<len(cam):p.cristal(cam[i],(cam[i][0]+s*2.8,cam[i][1]+3.2,cam[i][2]),1.05,['1e5a20','3c9a34','70d850','c8ffa0'],5,.45,False,.4)
    elif guarda=='chifres':
        for s in(1,-1):
            O=OSSO if n>1 else M;p.tubo(suave([(s*1,28,0),(s*9,24.6,0),(s*17,27,0),(s*21,35,0),(s*17.6,44,0)],6),lambda t:3.0*(1-t)**.65+.05,O,8,.9,lambda g,v,k_,S,O=O:np.where((np.mod(v,5)<1.1)[...,None],tom(O,k_-.35),tom(O,k_)))
            if n>2:p.placa([(s*x,y) for x,y in[(2,33),(7,34),(11.4,39),(12,46),(8,41.4),(4.6,41),(2,38)]],[(0,.4),(1.2,1.8)],metal(M))
            if n>3:p.tubo(suave([(s*3,25,0),(s*8,20.4,0),(s*8.4,14,0),(s*5.6,10,0)],5),lambda t:1.7*(1-t)**.7+.05,O,6)
        # cabeça: focinho para baixo, olhos acesos
        t_=.74+.052*n
        def cara(X,Y,D,L):
            o=tom(M,.50+.34*L*(D<3.4)+.12*mancha(X,Y));x=np.abs(X)/t_;y=(Y-29)/t_;z=(np.abs(y-1.2-(x-3.4)*.55)<1.05)&(x>1.7)&(x<5.4);v=(np.abs(y-3-(x-3.4)*.55)<.8)&(x>1.2)&(x<6);o[v]=tom(M,.05);ac=z&(n>1);o[z]=c['G'] and hx(c['G'][3]);f=(np.abs(x-1.1)<.6)&(np.abs(y+4.4)<.8);o[f]=tom(M,.02);return o,ac
        p.placa(par([(x*t_,29+y*t_) for x,y in[(0,-8.6),(2.8,-8),(4.2,-3),(7.2,1),(7.4,5.4),(4.6,9.4),(2.2,13.6),(0,11.6)]]),[(0,1.5),(1.4,3.1),(2.8,3.9)],cara)
    elif guarda=='bloco':
        P([(0,23),(11,23.6),(15,21.4),(19,24),(19,33),(15,36.4),(11,34),(0,35)],[(0,2.6),(1.3,3.7)],metal(c['E'] if n>1 else M,friso=M));[p.gema(s*15*(.7+.06*n),29,1.9,c['G'],1.3,3.6,.5) for s in(1,-1) if n>2]
    if guarda!='chifres' and n>1:p.gema(0,29,2.5+.1*n,c['G'],1.3,2.9 if guarda!='bloco' else 3.8,.6)
    cabo(p,c,4,25,1.95*larga**.3,cabo_);anel(p,24.6,2.7,M,2)
    if n>2:anel(p,14.4,2.5,M,1.8)
    pomo(p,c,pomo_)
    if b and n>2:broto(p,c,b,35,5.0*w,.85)
    if racha:lascas(p,c,[(-10*w,Y0+L*.52,1.1),(9.6*w,Y0+L*.62,1.),(-9*w,Y0+L*.72,.8),(9*w,Y0+L*.40,.9)],R)
    return p
# ---------- 5. gelo: a lâmina é um cristal que cresceu ----------
def glacial(e,n,b=None,comp=1.,**kw):
    p=Peca();c=cores(e,n,b,B=['16306a','2c62b4','5a9ee4','9ad2f8','d4f0ff','ffffff'],**kw);M=c['M'];R=c['R'];L=100*TAM[n-1]*comp;Y0=31;k=(0,.4,.75,.95,1.)[n-1]
    D=[(0,3.6),(.10,5.4),(.42,4.2),(.60,5.6),(.84,3.0),(1,.02)];E=[(0,3.6),(.22,5.0),(.52,4.0),(.72,5.0),(.90,2.2),(1,.02)]
    if n>1:D,E=borda(c['marca'],D,E,k*.8)
    p.lamina(lambda t:(0,Y0+L*t),D,E,aco(c,L,'LR',.34,.04,(.06,.70)),1.9,'LR',.42,n=26)
    # cristais irmãos, presos à base
    for s,x,h,r,inc in((-1,4.4,30,2.3,5.6),(1,4.6,22,2.1,6.2),(-1,6.8,16,1.7,8.6),(1,7,13,1.5,9.4))[:n-1+(n>4)]:p.cristal((s*x*.55,29),(s*(x+inc),32+h),r,c['RB'] if b and s>0 else R,6,.40)
    F=[(0,23.6),(6,25.4),(12,23.4),(17,18.4),(15.6,25),(20.6,28.4),(14,30),(11.4,34.6),(5.6,33),(0,37)]
    p.placa(par([(x*(.70+.06*n),29+(y-29)*(.70+.06*n)) for x,y in F]),[(0,.4),(1.3,1.8),(2.8,2.5)],metal(M if n<3 else R[1:],mais=.05))
    if n>2:p.placa(par([(0,24.6),(4,26),(6,29),(4,33),(0,36)]),[(0,2.0),(1.2,3.1)],metal(M))
    if n>1:p.gema(0,29.4,2.6,c['G'],1.45,2.8,.6)
    cabo(p,c,4,25,1.9,'couro');anel(p,24.6,2.6,M,2);pomo(p,c,'cristal')
    if b and n>2:broto(p,c,b,35,4.4,.85)
    return p
# ---------- 6. veneno: presa curva que pinga ----------
def presa(e,n,b=None,comp=.88,nome='',**kw):
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];R=c['R'];L=96*TAM[n-1]*comp;Y0=31;k=(0,.4,.75,.95,1.)[n-1];cen=lambda t:(5.6*sin(t*pi*1.25)-13*t*t,Y0+L*t)
    D=[(0,3.2),(.18,4.4),(.45,4.0),(.75,3.2),(1,.02)];E=[(0,3.4),(.22,5.4),(.50,5.2),(.78,3.4),(1,.02)]
    if n>1:D,E=borda(c['marca'],D,E,k)
    p.lamina(cen,D,E,aco(c,L,'R',.42,-.10,(.05,.78),1.3),1.6,'R',.42,n=32)
    if n>2: # glândulas de peçonha no dorso
        for i,t in enumerate((.12,.24,.35,.45)[:n-1]):x,y=cen(t);w=np.interp(t,*zip(*D));p.cristal((x-w-.2,y-3.2),(x-w-1.5,y+2.8),2.1-.25*i,c['G'],7,.45,True)
    for s in(1,-1):
        G_=c['C'] if n>1 else M;p.tubo(suave([(s*1,28,0),(s*8,25.4,0),(s*13.6,29,0),(s*13,37,0),(s*8.6,38.6,0),(s*8.4,34.6,0)][:4+(n>2)*2],6),lambda t:2.4*(1-t*.82),M if n>3 else G_,7,.9)
        if n>3:
            for i,(x,y) in enumerate(((9.4,25.6),(13.4,28.8),(14,33.6))):p.cristal((s*(x-.6),y+.4),(s*(x+4-.8*i),y-3.4+i*2.6),1.1,OSSO,5,.3)
    p.placa(par([(0,22),(4,24),(6,29),(4,34.6),(0,38)]),[(0,1.3),(1.3,2.6),(2.4,3.0)],metal(R[:4],friso=M))
    if n>1:p.gema(0,29,2.4,c['G'],1.5,2.9,.7)
    cabo(p,c,3,25,1.9,'escama');anel(p,24.6,2.6,M,2)
    p.tubo(suave([(0,4,0),(-1,0,0),(1,-4.4,0),(4.4,-4.4,0),(5,-1,0)],5),lambda t:2.2*(1-t*.8),M,7)
    if b and n>2:broto(p,c,b,35,4.8,.85)
    return p
# ---------- 7. arcanas ----------
def sombria(e,n,b=None,comp=.90,**kw):
    """a lâmina se desfaz em lascas perto da ponta; na guarda, um olho entre dois crescentes"""
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];R=c['R'];L=100*TAM[n-1]*comp;Y0=31;k=(0,.4,.75,.95,1.)[n-1]
    D=[(0,4.0),(.12,5.6),(.40,4.6),(.66,5.0),(1,.02)];E=[(0,4.0),(.20,5.0),(.46,5.6),(.70,4.4),(1,.02)]
    if n>1:D,E=borda(c['marca'],D,E,k*.9)
    pin=aco(c,L,'LR',.40,0,(.05,.92));bs=[(0,1)] if n<3 else [(0,.62),(.60,.80),(.78,1)] if n<5 else [(0,.52),(.50,.67),(.65,.80),(.78,.91),(.89,1)]
    w=lambda q,t:float(np.interp(t,[x[0] for x in q],[x[1] for x in q]))
    for i,(a,z) in enumerate(bs): # cada caco acaba num corte torto que encaixa no seguinte
        d=.034;Da=[x for x in D if a<x[0]<z-d];Ea=[x for x in E if a+d<x[0]<z]
        Da=[(a,w(D,a))]+Da+([(z-d,w(D,z-d)),(z,-w(E,z)*.72)] if z<1 else [(1,.02)]);Ea=([(a,-w(D,a)*.72),(a+d,w(E,a+d))] if i else [(0,w(E,0))])+Ea+[(z,w(E,z) if z<1 else .02)]
        x=(0,1.2,-.8,1.3,.2)[i];sobe=(0,2.0,4.0,6.4,9.0)[i];gir=(0,.03,-.05,.06,-.02)[i];p.lamina(lambda t,a=a,x=x,gir=gir,sobe=sobe:(x+gir*L*(t-a),Y0+L*t*.93+sobe),Da,Ea,pin,1.6,'LR',.5,n=max(5,int(26*(z-a))),afina=.35*(z-a))
    if n>2:lascas(p,c,[(-9,Y0+L*.60,1.2),(8.6,Y0+L*.70,1.1),(-7.6,Y0+L*.80,.9),(7,Y0+L*.52,.8)][:n-1],c['RB'],1)
    G=[(0,23),(6,21.6),(13,24),(18,30.6),(19,39),(16.4,46),(15,37.6),(11,32.6),(5.6,31),(0,35)];p.placa(par([(x*(.70+.06*n),29+(y-29)*(.70+.06*n)) for x,y in G]),[(0,.3),(1.4,1.9),(3,2.5)],metal(M,friso=c['V'] and [c['RB'][1],c['RB'][2],c['RB'][4]] if n>2 else None))
    if n>3:p.placa(par([(0,24),(4,22),(8,17),(8.6,10.6),(5.4,15.4),(2.4,18),(0,19)]),[(0,.3),(1.1,1.5)],metal(R[1:]))
    t_=.72+.056*n
    def olho(X,Y,D_,L_):
        o=tom(M,.55+.3*L_);x=X/t_;y=(Y-28.6)/t_;v=(np.abs(y)<3.0*(1-(np.abs(x)/6)**1.7));o[v]=hx('0a0612');r=np.hypot(x,y);i=v&(r<2.7);o[i]=c['G'] and hx(c['G'][1]);i2=v&(r<2.0);o[i2]=hx(c['G'][3]);f=(np.abs(x)<.62)&v;o[f]=hx('0a0612');return o,(v&(r<2.7)&~f if n>1 else np.zeros(v.shape,bool))
    p.placa([(7.2*t_*cos(a)*(1 if abs(cos(a))<.9 else 1.12),28.6+5.0*t_*sin(a)) for a in np.linspace(0,2*pi,16,endpoint=False)],[(0,2.2),(1.2,3.3)],olho)
    cabo(p,c,4,24,1.85,'couro');anel(p,23.6,2.5,M,2);pomo(p,c,'garra')
    if b and n>2:broto(p,c,b,35,5,.8)
    return p
def caotica(e,n,b=None,comp=1.,**kw):
    """duas metades que não combinam, separadas por uma fenda acesa"""
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];R=c['R'];L=98*TAM[n-1]*comp;Y0=31;k=(0,.4,.75,.95,1.)[n-1];ou=dict(c,B=['5a2c06','94560e','c98a1c','eeb83a','ffe07a','fff6c8'],E=['2a1404','4e2a08','7c4a10','a8701c'],L=['ffe07a','fff0b0','fffbe0','ffffff'],b=None)
    g=.0 if n<2 else .75+.1*n
    E1=[(0,5.0),(.18,6.2),(.40,5.0),(.405,6.8),(.70,5.2),(.90,3.0),(1,.1)];D1=[(0,4.6),(.28,5.4),(.285,4.0),(.60,5.6),(.605,4.4),(.84,3.6),(.92,.1)]
    if n>1:
        if b:D1,E1=borda(b,D1,E1,.9*k)
        else:D1=dentes(D1,.62,.84,2,1.5*k,.4)
    p.lamina(lambda t:(0,Y0+4+(L-4)*t),[(0,-g),(.9,-g),(1,0)],E1,aco(c,L,'R',.42,-.05,(.05,.75)),1.75,'R',.35,n=26)
    p.lamina(lambda t:(0,Y0+L*t*.96),D1,[(0,-g),(.86,-g),(.92,0)],aco(ou,L,'L',.0,.05,(.05,.7),veios=False,escuro=False),1.55,'L',.6,n=26)
    if n>1:
        for i in range(int(L*.8/9)):y=Y0+8+i*9;p.cristal((0,y-4),(0,y+4),g*.8,c['G'] if i%2 else [c['V'][0]]*2+[c['V'][1]]*2,4,.5,True)
    if n>2:lascas(p,c,[(11,Y0+L*.58,1.2),(-10,Y0+L*.40,1.0),(9.4,Y0+L*.76,.9),(-8.8,Y0+L*.70,1.1)][:n-1],R)
    S=.70+.06*n;f=lambda q:[(x*S,29+(y-29)*S) for x,y in q]
    p.placa(f([(0,24),(8,22.6),(16,27),(21,36.4),(14.4,34.6),(17,44),(10.6,38),(6,35),(0,36)]),[(0,.4),(1.4,2.2),(2.8,2.8)],metal(OURO,friso=R if n>2 else None))
    p.placa(f([(0,36),(-6,34),(-11,35.4),(-15,31),(-19.6,31.6),(-16,24.6),(-20,17),(-11.4,20.6),(-6,23),(0,24)]),[(0,.4),(1.4,2.2),(2.8,2.8)],metal(R,friso=OURO[2:] if n>2 else None))
    p.placa([(5.4*S*cos(a),29+5.4*S*sin(a)) for a in np.linspace(0,2*pi,6,endpoint=False)],[(0,2.6),(1.2,3.5)],metal(M));p.gema(0,29,2.8,c['G'],1.1,3.4,.6,6,n>1)
    cabo(p,c,4,24.4,1.9,'couro');anel(p,24,2.6,M,2);anel(p,14,2.4,M,1.6);pomo(p,c,'cristal')
    if b and n>2:broto(p,c,b,36,5.6,.8)
    return p
def vazia(e,n,b=None,comp=1.05,**kw):
    """a Espada do Vazio: lâmina larga aberta em volta de um rasgo com um sol negro"""
    if not b:kw=dict(V=('b46cff','f2dcff'))|kw
    p=Peca();c=cores(e,n,b,B=['140f22','2a2144','4c3e78','7a68b4','b0a0e4','e8e0ff'],**kw);M=c['M'];R=c['R'];L=100*TAM[n-1]*comp;Y0=31;k=(0,.4,.75,.95,1.)[n-1];S=.72+.056*n
    D=[(0,5.0),(.08,7.4),(.20,8.6),(.36,7.0),(.66,6.6),(.82,5.0),(1,.02)];D=[(t,v*S) for t,v in D];E=list(D)
    if n>1:D,E=borda(c['marca'],D,E,k)
    v=lambda t:0 if n<2 or t<.13 or t>.62 else (3.6*sin(pi*(t-.13)/.19*.5)**.7 if t<.32 else 3.6*max(0,1-((t-.32)/.30))**.8)*S*(.7+.06*n)
    pin=aco(c,L,'LR',.0 if n<2 else .42,0,(.62,.93),1.3);w=lambda q,t:float(np.interp(t,[x[0] for x in q],[x[1] for x in q]))
    if n<2:p.lamina(lambda t:(0,Y0+L*t),D,E,pin,1.8,'LR',.5,n=24)
    else:
        pe=lambda a,z,s:(lambda U,Vv,t,uL,uR:_meia(c,U,Vv,t,uL,uR,s))
        def corta(q,a,z):return [(a,w(q,a))]+[x for x in q if a<x[0]<z]+[(z,w(q,z))]
        p.lamina(lambda t:(0,Y0+L*t),corta(D,0,.13),corta(E,0,.13),pin,1.8,'LR',.5,n=5,afina=.04)
        T=sorted(set([x[0] for x in D+E if .13<x[0]<.62]+list(np.linspace(.13,.62,18))));p.lamina(lambda t:(0,Y0+L*t),[(t,w(D,t)) for t in T],[(t,-v(t)) for t in T],pe(0,1,-1),1.75,'L',.5,n=8,afina=.15);p.lamina(lambda t:(0,Y0+L*t),[(t,-v(t)) for t in T],[(t,w(E,t)) for t in T],pe(0,1,1),1.75,'R',.5,n=8,afina=.15)
        p.lamina(lambda t:(0,Y0+L*t),corta(D,.62,1),corta(E,.62,1),pin,1.45,'LR',.5,n=12,afina=.22)
        y=Y0+L*.30;r=2.5*S;p.torno([(y-r,.1),(y-r*.7,r*.72),(y,r),(y+r*.7,r*.72),(y+r,.1)],['050308','0c0814','1a1030'],10)
        A=np.linspace(0,2*pi,25);p.tubo([(r*1.42*cos(a),y+r*.42*sin(a)*.8+r*.18*cos(a),r*1.1*sin(a)) for a in A],.34,None or [c['V'][0]]*2+[c['V'][1]],4,pinta=lambda g,vv,k_,S_:tom([c['V'][0],c['V'][1]],.5+.5*np.sin(vv*.5)),brilha=True,ponta=False)
        for i in range(2,int(L*.30/8)):p.cristal((0,y+i*7-2.6),(0,y+i*7+2.6),.75,c['G'],4,.5,True)
    q=[(0,22),(7,23),(14,20),(20,13.6),(18,23),(26,27),(18.6,30.6),(21,40),(12.6,35),(7,36.6),(0,41)]
    p.placa(par([(x*S*.92,29+(y-29)*S*.92) for x,y in q]),[(0,.3),(1.5,2.0),(3,2.7)],metal(M,friso=c['RB'] if n>2 else None))
    if n>2:p.placa(par([(x*S*.92,29+(y-29)*S*.92) for x,y in[(0,24),(5,25),(9,22),(12.6,25),(12,30),(8,33),(3.6,34.6),(0,38)]]),[(0,2.4),(1.2,3.4)],metal(c['E'],friso=c['R'][2:]))
    if n>1:p.gema(0,29,2.9,c['G'],1.35,3.4,.7)
    cabo(p,c,4,23,2.0,'couro');anel(p,22.6,2.8,M,2.2);anel(p,13.6,2.5,M,1.8);pomo(p,c,'cristal')
    if n>3:
        for s in(1,-1):
            for i in range(n-2):y=Y0+L*(.42+.14*i);p.cristal((s*(11.4+i%2)*S,y-3.6),(s*(12.4+i%2)*S,y+4.6),1.15,R[1:],5,.4)
    return p
def _meia(c,U,Vv,t,uL,uR,s):
    m=mancha(U,Vv,s);pe=(uR-U) if s>0 else (U-uL);de=(U-uL) if s>0 else (uR-U);o=tom(c['B'],.50+.10*m*(np.abs(m)>.4)+(.06 if s<0 else -.04));v=de<2.2;o[v]=tom(c['E'],.35+.2*m)[v];v=pe<2.5;o[v]=tom(c['L'],.25+.2*m)[v];v=pe<1.4;o[v]=tom(c['L'],.9)
    if c['b']:v=(t>.40+.1*m)&(pe>1.4);o[v]=tom(c['BB'],.5+.1*m)[v]
    ac=(de<1.0);o[ac]=c['V'][0];z=ac&(np.mod(Vv,9)<4);o[z]=c['V'][1];return o,ac
# ---------- 8. adagas: curtas, uma forma para cada elemento ----------
ADG=dict( # curva para trás, dorso, fio, corte, guarda, cabo, pomo
 fogo=dict(cur=lambda t:2.6*sin(t*9.5)*(1-t*.5),d=[(0,3.6),(.6,2.8),(1,.02)],f=[(0,3.6),(.6,2.8),(1,.02)],g='chama'),
 gelo=dict(d=[(0,2.6),(.18,5.0),(.55,3.4),(1,.02)],f=[(0,2.6),(.30,4.4),(.62,3.6),(1,.02)],g='lascas',pomo='cristal'),
 raio=dict(cur=lambda t:2.4*(1 if .34<t<.67 else -1)*(1 if t<.98 else 0)*.8,d=[(0,3.4),(.5,2.8),(1,.02)],f=[(0,3.4),(.5,2.8),(1,.02)],g='raio'),
 agua=dict(cur=lambda t:-15*t*t+5*t,d=[(0,2.6),(.4,3.2),(.8,2.2),(1,.02)],f=[(0,3.2),(.45,5.2),(.8,3.2),(1,.02)],co='R',g='onda',cabo='ito'),
 vento=dict(cur=lambda t:-24*t**1.7+6*t,d=[(0,2.8),(.35,3.4),(1,.02)],f=[(0,2.8),(.4,4.6),(1,.02)],co='L',g='argola',cabo='ito',pomo='argola'),
 terra=dict(d=[(0,5.2),(.76,5.8),(1,1.0)],f=[(0,5.2),(.55,6.0),(.80,4.0),(1,-.9)],co='R',g='bloco'),
 sangue=dict(cur=lambda t:-6*t*t,d=[(0,3.4),(.7,2.6),(1,.02)],f=[(0,3.0),(.20,4.8),(.5,3.4),(.74,4.0),(1,.02)],co='R',g='morcego',pomo='garra'),
 luz=dict(d=[(0,2.8),(.08,4.0),(.55,2.8),(.86,2.0),(1,.02)],f=[(0,2.8),(.08,4.0),(.55,2.8),(.86,2.0),(1,.02)],g='asas'),
 sombra=dict(d=[(0,1.8),(.22,6.0),(1,.02)],f=[(0,1.8),(.22,6.0),(1,.02)],g='crescente',pomo='argola'),
 veneno=dict(cur=lambda t:5*sin(t*3.6)-9*t*t,d=[(0,3.0),(.4,3.6),(1,.02)],f=[(0,3.0),(.4,4.8),(1,.02)],co='R',g='tentaculo',cabo='escama'),
 caos=dict(d=[(0,3.6),(.44,5.2),(.45,2.8),(.92,2.2),(1,.02)],f=[(0,3.6),(.24,3.0),(.25,5.6),(.7,3.6),(1,.02)],g='torta'),
 dragao=dict(cur=lambda t:-13*t*t+3*t,d=[(0,4.2),(.5,3.6),(1,.02)],f=[(0,4.4),(.3,5.6),(.7,3.8),(1,.02)],co='R',g='chifres',cabo='escama',pomo='garra'),
 wither=dict(cur=lambda t:-8*t*t,d=[(0,3.0),(.6,2.6),(1,.02)],f=[(0,3.4),(.4,4.2),(1,.02)],co='R',g='costela',cabo='osso'),
 vazio=dict(cur=lambda t:-20*sin(t*pi*.62)**2+9*sin(t*pi),d=[(0,2.8),(.5,3.6),(1,.02)],f=[(0,2.8),(.5,4.8),(1,.02)],co='L',g='crescente'),
 astral=dict(d=[(0,3.0),(.30,3.4),(.34,5.4),(.42,3.2),(1,.02)],f=[(0,3.0),(.30,3.4),(.34,5.4),(.42,3.2),(1,.02)],g='lua',pomo='cristal'),
 supremo=dict(d=[(0,3.6),(.12,6.0),(.40,4.6),(.72,4.8),(1,.02)],f=[(0,3.6),(.12,6.0),(.40,4.6),(.72,4.8),(1,.02)],g='espinhos',pomo='cristal'))
GUA=dict( # metade direita da guarda, em volta de (0,0)
 chama=[(0,-5),(5,-4),(9,0),(9.4,6),(6.6,3.4),(6,8),(3.4,4.4),(0,7)],lascas=[(0,-5),(5,-3),(12,-6),(9,0),(12.6,4.4),(5.4,4),(0,7)],raio=[(0,-5),(7,-4),(5,-1),(12,1),(8,3),(11,9),(4,4.6),(0,6)],onda=[(0,-4.4),(6,-4),(10.6,0),(10,5),(7,6),(7.6,2.4),(4,3.6),(0,5.6)],argola=[(0,-4),(5,-4),(7,0),(5,4),(0,5)],bloco=[(0,-4.6),(9,-4.6),(11,-2),(11,3),(8,5),(0,5.4)],
 morcego=[(0,-6),(3,-3),(6,-5),(8,-1.6),(12.4,-3),(12,5),(8,3),(4,5),(0,7)],asas=[(0,-5),(5,-4),(11,0),(14,8),(9,5),(8.4,9),(5,5),(0,7)],crescente=[(0,-4),(6,-4),(11,1),(11.4,9),(7.4,4.6),(3.6,3.4),(0,6)],tentaculo=[(0,-5),(5,-4.4),(10,-6),(8.6,-1),(10.6,3.4),(5,3.4),(0,6)],torta=[(0,-5),(8,-3),(12,5),(6,4),(0,6.4)],chifres=[(0,-5.4),(5,-4),(10,-6),(14,-1),(13.4,7),(9.4,2.4),(4.6,4),(0,8)],costela=[(0,-4.6),(4,-4.6),(11,-8),(9,-3),(12,-1),(7,1),(8,5),(0,6)],
 lua=[(0,-4.4),(6,-3.6),(10.4,1),(11,8),(6.6,4.4),(0,4)],espinhos=[(0,-6),(4,-4.4),(11,-9),(8.4,-2),(14,1),(8,3),(8.6,9),(3.4,5.6),(0,8)],garras=[(0,-5),(6,-4),(12,-1),(13,6),(8,3),(0,6)])
def adaga(e,v,b=None,**kw):
    p=Peca();n=(0,3,5)[v];c=cores(e,n,b,**kw);K=ADG[e];M=c['M'];R=c['R'];Yg=23;L=46 if v==1 else 53;Y0=Yg+2;t_=.88 if v==1 else 1.04;cu=K.get('cur',lambda t:0);co=K.get('co','LR');D=[(t,x*t_) for t,x in K['d']];E=[(t,x*t_) for t,x in K['f']]
    if v==2 or e in('gelo','raio','veneno'):
        D,E=borda(e,D,E,.62 if v==2 else .4) if co!='L' else borda(e,E,D,.5)[::-1]
    p.lamina(lambda t:(cu(t),Y0+L*t),D,E,aco(c,L,co,.40,(-.10 if co=='R' else .1 if co=='L' else 0),(.08,.78),1.15),1.45,co,.5 if co=='LR' else .42 if co=='R' else .58,n=26,extra=(.335,.345,.665,.675) if e=='raio' else ())
    q=[(x*t_*.80,Yg+y*t_*.80) for x,y in GUA[K['g']]]
    if K['g']=='torta':f=une(q,[(-x*.8,2*Yg-y) for x,y in q],[(4*cos(a),Yg+4*sin(a)) for a in np.linspace(0,6.28,9)])
    else:f=par(q)
    p.placa(f,[(0,.4),(1.2,1.7),(2.4,2.3)],metal(M,friso=c['RB'] if v==2 else None))
    if K['g']=='argola':
        A=np.linspace(0,2*pi,17);[p.tubo([(s*6+2.8*cos(a),Yg+3.2*sin(a),0) for a in A],.9,R,6,ponta=False) for s in(1,-1)]
    p.gema(0,Yg,1.7*t_,c['G'],1.3,2.2,.6)
    cabo(p,c,3,19,1.75,K.get('cabo','couro'));anel(p,18.8,2.4,M,1.8);pm=K.get('pomo','bola')
    if pm=='argola':p.torno([(1,1.4),(3.6,2.2)],M,8);A=np.linspace(0,2*pi,19);p.tubo([(4.0*cos(a),-2.4+4.0*sin(a),0) for a in A],1.0,M,6,ponta=False)
    else:pomo(p,c,pm if pm!='bola' else 'bola')
    return p
# ---------- símbolos: o desenho de cada elemento, usado em escudos e martelos (cabe em -10..10) ----------
def _disco(r,n=16,x=0,y=0,k=1):return [(x+r*cos(a),y+r*k*sin(a)) for a in np.linspace(0,2*pi,n,endpoint=False)+pi/n]
def _raios(n,a,b,ini=pi/2):return [((a if i%2==0 else b)*cos(ini+i*pi/n),(a if i%2==0 else b)*sin(ini+i*pi/n)) for i in range(2*n)]
def _giro(q,g):return [(x*cos(g)-y*sin(g),x*sin(g)+y*cos(g)) for x,y in q]
def simbolo(e):
    if e=='fogo':return Polygon([(0,-9),(5,-7),(7,-2),(5.6,3),(4,1),(3.6,6),(0,11),(-.6,5.4),(-3.4,3),(-4.4,6),(-7,-1),(-5.4,-6.4)])
    if e=='gelo':return une(*[_giro([(-1.2,0),(-1.2,9.4),(0,11),(1.2,9.4),(1.2,0)],k*pi/3) for k in range(6)],*[_giro([(0,4.6),(4,8),(4,9.6),(0,6.6),(-4,9.6),(-4,8)],k*pi/3) for k in range(6)])
    if e=='raio':return Polygon([(2,11),(-6,-1),(-1,-1),(-3.4,-11),(6.4,2.4),(1.2,2.4),(5.4,11)])
    if e=='agua':return une([(0,11),(5,3.6),(6.4,-2),(4.4,-7),(0,-9),(-4.4,-7),(-6.4,-2),(-5,3.6)]).difference(Polygon(_disco(2.2,8,-1.6,-3)))
    if e=='vento':return une(*[_giro(fita(bez((0,0),(1,6),(7,10),(10,4.4),n=10),lambda t:2.1*sin(pi*min(1,.3+t*.7))+.1),k*2*pi/3) for k in range(3)])
    if e=='terra':return Polygon([(-10,-7),(-4,4),(-2,1.6),(2.4,9.6),(10,-7)])
    if e=='sangue':return une([(0,-10),(3.4,-4),(10,-2),(10.6,6),(6,3),(3,5),(1.6,8.4),(0,6.4),(-1.6,8.4),(-3,5),(-6,3),(-10.6,6),(-10,-2),(-3.4,-4)])
    if e=='luz':return une(_raios(8,11,5.6),_disco(5.6))
    if e=='sombra':return Polygon(_disco(9.4,24)).difference(Polygon(_disco(7.6,20,3.6,2.4)))
    if e=='veneno':return une([(-7,8),(-2,6),(0,3),(2,6),(7,8),(6.4,1),(4.2,-9.6),(2.2,-2),(0,-1),(-2.2,-2),(-4.2,-9.6),(-6.4,1)])
    if e=='caos':return une([(-9,2),(-2,2),(-2,9),(2,9.6),(2.4,2.6),(6,3),(6.4,-2),(2,-2.4),(2.6,-10),(-1.6,-9),(-2,-2),(-5,-5),(-9.4,-4)])
    if e=='dragao':return une([(0,-10),(3,-6),(5,-1),(10,3),(8.4,9.6),(5,5.4),(2.4,5),(0,8),(-2.4,5),(-5,5.4),(-8.4,9.6),(-10,3),(-5,-1),(-3,-6)])
    if e=='wither':return une([(0,9),(5,8),(7.6,3),(6.4,-2),(3.6,-3.6),(3.6,-8.6),(-3.6,-8.6),(-3.6,-3.6),(-6.4,-2),(-7.6,3),(-5,8)]).difference(une(_disco(1.9,8,-3.2,1.8),_disco(1.9,8,3.2,1.8)))
    if e=='vazio':return une(Polygon(_disco(9,24)).difference(Polygon(_disco(6.2,20))),_disco(3,10),[(-1,6),(0,12),(1,6)],[(-1,-6),(0,-12),(1,-6)])
    if e=='astral':return une(_raios(4,11.4,3),_giro(_raios(4,6.6,2.6),pi/4))
    return une([(-9,-6),(9,-6),(10.4,6.6),(5,1),(0,10),(-5,1),(-10.4,6.6)])
def poe_simbolo(p,c,e,x,y,k,z,brilha=True,lados=(1,-1),alto=1.1):
    F=affinity.translate(affinity.scale(simbolo(e),k,k,origin=(0,0)),x,y);G=c['G'];pal=[G[1],G[2],G[3],G[4]]
    p.placa(F,[(0,z),(min(1.1,1.4*k),z+alto)],lambda X,Y,D,L:(tom(pal,.45+.35*L+.1*mancha(X,Y)),(D>.3) if brilha else np.zeros(X.shape,bool)),lados=lados)
# ---------- 9. martelos ----------
MAR=dict( # metade direita da cabeça, em volta de (0,0): largura até 18, altura até 14
 fogo=[(0,-10),(10,-10),(12,-7),(16,-11),(19,-4),(17.4,3),(20,9),(14,7),(13,13),(8,9),(0,12)],gelo=[(0,-11),(8,-9),(11,-11),(18,-6),(20,1),(16,8),(11,10),(8,8),(4,14),(0,10)],raio=[(0,-9),(9,-9),(8,-5),(15,-12),(18,-3),(15,-3),(20,8),(12,4),(10,9),(0,10)],
 agua=[(0,-9),(9,-9),(10,-11),(16,-11),(18,-7),(18,7),(16,11),(10,11),(9,9),(0,9)],vento=[(0,-7),(8,-8),(14,-12),(19,-7),(16.4,0),(19,7),(14,12),(8,8),(0,7)],terra=[(0,-12),(16,-12),(19,-9),(19,8),(15,12),(0,12)],sangue=[(0,-9),(8,-9),(11,-11),(14,-8),(21,-9),(17,-3),(21,0),(17,3),(21,9),(14,8),(11,11),(8,9),(0,9)],
 luz=[(0,-10),(8,-9),(9,-12),(17,-12),(16,-5),(19,0),(16,5),(17,12),(9,12),(8,9),(3,10),(0,15)],sombra=[(0,-8),(8,-9),(15,-14),(20,-9),(17,-4),(16,0),(17,4),(20,9),(15,14),(8,9),(0,8)],veneno=[(0,-9),(7,-10),(12,-12),(17,-9),(19,-3),(19,3),(17,9),(12,12),(7,10),(0,9)],caos=[(0,-10),(12,-10),(12,-13),(18,-12),(18,10),(12,13),(10,9),(0,10)],
 dragao=[(0,-10),(9,-10),(14,-13),(20,-8),(17,-4),(21,0),(17,4),(20,10),(12,9),(9,15),(6,9),(0,11)],wither=[(0,-9),(9,-9),(10,-12),(17,-10),(18,0),(17,10),(10,12),(9,9),(0,9)],vazio=[(0,-9),(7,-9),(11,-12),(17,-11),(15,-4),(15,4),(17,11),(11,12),(7,9),(0,9)],astral=[(0,-9),(8,-8),(12,-12),(16,-5),(22,0),(16,5),(12,12),(8,8),(3,9),(0,16)],
 supremo=[(0,-11),(8,-9),(12,-14),(16,-8),(22,-11),(19,0),(22,11),(16,8),(12,14),(8,9),(3,10),(0,17)])
def martelo(e,v,b=None,cabeca=None,n=None,**kw):
    p=Peca();n=n or (0,3,5)[v];c=cores(e,n,b,**kw);M=c['M'];R=c['R'];k=.88 if n<4 else 1.02;Y=101;q=cabeca or MAR[e];haste(p,c,92,1.75)
    f=[(x*k,Y+y*k) for x,y in q];F=une(f,[(-x*.72,y) for x,y in f] if e=='caos' and not cabeca else esp(f))
    def pin(X,Y_,D,L):
        o=tom(M,.42+.10*mancha(X,Y_)+(.34*L)*(D<3.4));v_=(np.abs(X)>5.5*k)&(np.abs(X)<11*k)&(D>2.2);o[v_]=tom(c['B'],.36+.14*mancha(X,Y_,2))[v_];ac=np.zeros(X.shape,bool)
        if n>1:z=veio(c['marca'],(np.abs(X)-8.2*k),Y_-Y+40,2.6*k,90);z=np.where(v_&(D>2.6),z,0);o[z==1]=c['V'][0];o[z==2]=c['V'][1];ac=z>0
        return o,ac
    p.placa(F,[(0,4.2*k),(1.5,6.0*k),(3.2,6.6*k)],pin)
    p.placa([(x*k*.92,Y+y*k*.92) for x,y in _disco(6.6,8)],[(0,6.4*k),(1.2,7.8*k)],metal(c['E'],friso=M));poe_simbolo(p,c,c['marca'],0,Y,.46*k,7.8*k)
    p.torno([(Y-17*k,2.2),(Y-14*k,3.4),(Y-9*k,4.2)],M,8)
    if n>3 and not cabeca:
        ini=len(p.q);broto(p,c,e,Y+9*k,2.6,.8)
        for s in(1,-1):p.cristal((s*17*k,Y),(s*24.5*k,Y),2.0,c['G'],6,.3,True)
    return p
# ---------- 10. cajados ----------
def cajado(e,v,b=None,**kw):
    p=Peca();n=(0,3,5)[v];c=cores(e,n,b,**kw);M=c['M'];R=c['R'];k=.84 if v==1 else 1.;Y=102;G=c['G'];VV=c['V'];haste(p,c,Y-12,1.6);X=lambda q:[(x*k,Y+y*k,*r) for x,y,*r in q]
    pon=lambda q,l,pal=M,lados=6,ch=.9,nn=6:p.tubo(suave(X(q),nn),l,pal,lados,ch)
    anel(p,Y-13,3.0,M,3);y=Y+8*k
    if e in('sombra','wither','astral'):p.torno([(Y-13,1.9),(Y-9,3.2),(Y-(4 if e!='wither' else 0)*k,2.0)],M,8)
    if e=='fogo':
        for a in range(4):g=a*pi/2+pi/4;pon([(2*cos(g),-12,2*sin(g)),(8*cos(g),-4,8*sin(g)),(7*cos(g),7,7*sin(g)),(2.4*cos(g),17+3*(a%2),2.4*sin(g))],lambda t:1.7*(1-t*.8))
        poe_simbolo(p,c,e,0,y-1,.62*k,.6,alto=1.8)
    elif e=='gelo':
        p.cristal((0,Y-10*k),(0,Y+25*k),5.0*k,G,6,.35,True)
        for i in range(6):a=i*pi/3+.3;p.cristal((2*cos(a),Y-10*k,2*sin(a)),(11*k*cos(a),Y+(6+4*(i%2))*k,8*k*sin(a)),2.0*k,R)
    elif e=='raio':
        for s in(1,-1):p.placa([(s*x*k,Y+z*k) for x,z in[(0,-13),(6,-10),(12,-1),(9,1),(13,12),(7.6,22),(8.6,12),(5.4,9),(7.4,1),(3,-5),(0,-6)]],[(0,.4),(1.2,1.6)],metal(M,friso=R))
        poe_simbolo(p,c,e,0,y,.66*k,.5,alto=1.4)
    elif e=='agua':
        p.placa(Polygon(_disco(14*k,28,0,y)).difference(Polygon(_disco(11.4*k,24,2.6*k,y+3*k))),[(0,.4),(1.3,1.7)],metal(M,friso=R));pon([(-3,-12,0),(-10,-2,2),(-9,8,3),(-3,13,1),(2,9,-1)],lambda t:1.7*(1-t*.8),R);p.gema(1*k,y,5.0*k,G,1.0,1.0,.9,10)
    elif e=='vento':
        T=np.linspace(0,1,40);p.tubo([((3+7*sin(pi*t)**.8)*k*cos(t*15),Y+(-12+34*t)*k,(3+7*sin(pi*t)**.8)*k*sin(t*15)) for t in T],lambda t:1.35*(1-t*.6),R,5);p.cristal((0,Y-6*k),(0,Y+19*k),2.8*k,G,6,.5,True)
        for s in(1,-1):p.placa([(s*x*k,Y+z*k) for x,z in[(2,-12),(8,-9),(15,-2),(19,8),(12,3),(6,-3)]],[(0,.3),(1.1,1.2)],metal(M))
    elif e=='terra':
        W_=['2a1608','4a2a12','6e4420','966234','c08c50'];pon([(0,-13),(-8,-4),(-11,8),(-5,19),(6,19),(10,10),(5,4)],lambda t:2.7*(1-t*.72),W_,7,.95);pon([(1,-12),(8,-6),(12,2),(10.6,9)],lambda t:1.8*(1-t*.75),W_);p.cristal((0,Y-1*k),(0,Y+15*k),3.8*k,['1e5a20','3c9a34','70d850','c8ffa0'],6,.4,True)
        for x,z,s in((-11,6,-1),(-6,18.6,-1),(8,16,1),(10,-2,1)):p.cristal((x*k,Y+z*k),((x+4.4*s)*k,Y+(z+3.4)*k),1.5,['1e5a20','3c9a34','70d850','c8ffa0'],5,.45,False,.4)
    elif e=='sangue':
        for s in(1,-1):
            pon([(s*1,-13),(s*11,-7),(s*13,5),(s*6,19)],lambda t:2.0*(1-t)**.6+.05,M)
            for x,z in((11,-6),(13.4,2),(11.6,10)):p.cristal((s*(x-1)*k,Y+z*k),(s*(x+5)*k,Y+(z+2)*k),1.0,R[1:],5,.3)
        p.gema(0,y-2*k,5.4*k,G,1.25,1.2,.85,8);p.cristal((0,Y-11*k),(0,Y-2*k),1.4,G,5,.3,True)
    elif e=='luz':
        p.placa(affinity.translate(affinity.scale(simbolo(e),1.55*k,1.55*k,origin=(0,0)),0,y+2*k),[(0,.4),(1.5,1.8)],metal(OURO,friso=OURO[2:]));p.gema(0,y+2*k,5.2*k,G,1,1.8,.6,12)
        for s in(1,-1):
            for i in range(4):p.placa(fita(bez(*[(s*x*k,Y+z*k) for x,z in((2,-12),(12-i*2,-13+i*2),(19-i*3,-4+i*3),(20-i*3,9+i*2))],n=10),lambda t:1.8*sin(pi*min(1,.2+t*.8))**.7+.04),[(0,.25),(.8,1.0-.12*i)],metal(c['L'],mais=-.2+.1*i))
    elif e=='sombra':
        p.placa(Polygon(_disco(14.6*k,28,0,y+1*k)).difference(Polygon(_disco(11.4*k,24,0,y+6*k))),[(0,.3),(1.6,2.0)],metal(M,friso=R[2:]));p.cristal((0,y-5*k),(0,y+13*k),3.6*k,G,6,.5,True);lascas(p,c,[(-6,y+13*k,1),(7,y+10*k,.9),(0,y+18*k,.8)],R)
    elif e=='veneno':
        T=np.linspace(0,1,44);p.tubo([(3.0*k*cos(t*16)*(1+.3*t),Y+(-34+30*t)*k,3.0*k*sin(t*16)*(1+.3*t)) for t in T],lambda t:1.0+1.0*t,R[:4],6)
        pon([(3,-4,2),(9,2,0),(7,12,0),(-1,15,0),(-7,11,0)],lambda t:2.5-.2*t,R[:4],7);p.placa([(x*k,Y+z*k) for x,z in[(-3,8.6),(-3,17.4),(-8,17),(-14,13),(-18,10.4),(-15,8.8),(-17,6),(-11,7)]],[(0,1.1),(1.2,2.4)],metal(R[:4]));p.gema(-9*k,Y+13.4*k,1.5,G,1,2.0,.5);p.gema(0,Y+3*k,4.4*k,G,1.15,.6,1)
    elif e=='caos':
        for i in range(7):
            a=i*2*pi/7+.2;r=11.6*k;q=_giro([(-2.6,-3.4),(2.2,-2.6),(2.8,3),(-1.6,3.8)],a+i);p.placa([(u*k+r*cos(a),w*k+y+r*sin(a)) for u,w in q],[(0,.8),(1,2.0+.4*(i%3))],metal(OURO if i%2 else R,mais=.05))
        for s in(1,-1):pon([(s*1,-13),(s*7,-9),(s*8,-4)],lambda t:1.9*(1-t*.6),OURO if s>0 else R)
        p.cristal((0,y-9*k),(0,y+9*k),4.4*k,G,6,.5,True)
    elif e=='dragao':
        for a in range(4):g=a*pi/2+pi/4;pon([(2*cos(g),-13,2*sin(g)),(10*cos(g),-7,8*sin(g)),(11*cos(g),5,9*sin(g)),(5*cos(g),14,4*sin(g))],lambda t:2.3*(1-t)**.55+.05,M,7)
        p.gema(0,y-1*k,6.2*k,G,1.0,2.4,.6,12)
        for s in(1,-1):pon([(s*3,-14),(s*11,-15),(s*17,-9),(s*18,0)],lambda t:1.9*(1-t)**.7+.05,OSSO)
    elif e=='wither':
        q=[(0,-9),(4,-9),(4.4,-4.6),(7.4,-2),(8.4,3.4),(6.6,9),(2.8,11.4),(0,11.6)]
        def cara(X_,Y_,D,L):
            o=tom(OSSO,.52+.30*L*(D<3)+.12*mancha(X_,Y_));x=np.abs(X_)/k;z=(Y_-y)/k;f=((x<.8)&(z>-3)&(z<-.4))|((np.abs(z+6.2)<2.2)&(np.mod(X_/k+.5,2)<.7)&(z<-4));o[f]=hx('1a1210');v_=np.hypot(x-3.5,(z-2.6)*.85)<2.3;o[v_]=hx('0c0808');ac=np.hypot(x-3.5,z-2.8)<1.3;o[ac]=VV[0];return o,ac
        p.placa(par([(u*k,y+w*k) for u,w in q]),[(0,2),(1.4,4.2),(2.8,5.2)],cara)
        for s in(1,-1):pon([(s*6,14,0),(s*13,15,2),(s*16,22,2),(s*11,29,0)],lambda t:2.1*(1-t)**.7+.05,OSSO,7);pon([(s*1,-14),(s*9,-11),(s*11,-3)],lambda t:1.6*(1-t*.8),M)
    elif e=='vazio':
        p.torno([(y-5*k,.2),(y-3.6*k,3.6*k),(y,5*k),(y+3.6*k,3.6*k),(y+5*k,.2)],['050308','0c0814','1a1030','2a1c48'],12);A=np.linspace(0,2*pi,33)
        for inc,r,pal,br in((.35,9.4,[VV[0]]*2+[VV[1]],True),(-.5,12.6,M,False)):p.tubo([(r*k*cos(a),y+inc*r*k*cos(a),r*k*sin(a)*.8) for a in A],.7 if br else 1.1,pal,5,brilha=br,ponta=False)
        for s in(1,-1):pon([(s*1,-13),(s*9,-8),(s*12,2),(s*9,12)],lambda t:2.0*(1-t)**.6+.05,M);p.cristal((s*4*k,y+9*k),(s*5*k,y+17*k),1.3,G,5,.5,True)
    elif e=='astral':
        p.placa(Polygon(_disco(14*k,28,0,y)).difference(Polygon(_disco(11.6*k,24,0,y+5.4*k))),[(0,.3),(1.4,1.7)],metal(OURO,friso=R));poe_simbolo(p,c,e,0,y+3*k,.86*k,.4,alto=1.9)
        for x,z,t in((-12,14,.26),(12.6,12,.3),(0,21,.24)):poe_simbolo(p,c,e,x*k,y+z*k-6*k,t,.2,alto=.6)
    else:
        p.cristal((0,y-13*k),(0,y+15*k),4.8*k,G,6,.45,True);A=np.linspace(0,2*pi,33)
        for inc,r in((.45,9),(-.45,10.6),(0,13)):p.tubo([(r*k*cos(a),y+inc*r*k*cos(a),r*k*sin(a)*.85) for a in A],.95,OURO if inc else R[1:],5,ponta=False)
        for s in(1,-1):p.placa([(s*x*k,Y+z*k) for x,z in[(1,-14),(9,-15),(17,-10),(22,2),(15,-3),(16,6),(9,-4),(3,-6)]],[(0,.3),(1.3,1.7)],metal(M,friso=R[2:]))
    return p
# ---------- 11. arcos: o centro é o cabo; a corda fica em x=6.8 e vai de ponta a ponta ----------
def arco(e,v,b=None,**kw):
    p=Peca();n=(0,3,5)[v];c=cores(e,n,b,**kw);M=c['M'];R=c['R'];T_=44.2 if v==1 else 49.3;k=T_/49.3;VV=c['V'];g=.86 if v==1 else 1.05
    CAM=dict(raio=[(0,8),(-7,15),(-1,22),(-6,31),(3,38),(1,43),(7,49.3)],vento=[(0,8),(-6,17),(-5,30),(4,40),(12,45),(7,50)],sombra=[(0,8),(-9,17),(-9,31),(0,42),(7,49.3)],dragao=[(0,8),(-8,15),(-9,27),(-2,38),(9,43),(7,49.6)],terra=[(0,8),(-4,19),(-4,33),(2,43),(7,49.3)],vazio=[(0,8),(-10,14),(-13,27),(-6,41),(7,49.3)],luz=[(0,8),(-7,14),(-8,26),(0,36),(4,44),(7,49.6)]).get(e,[(0,8),(-6,17),(-6,30),(1,41),(7,49.3)])
    for s in(1,-1):
        q=[(x*k,s*y*k) for x,y in CAM];cam=np.array(q) if e=='raio' else suave(q,7);l=lambda t:(3.7-2.0*t)*g*(1 if t<.94 else .7);F=Polygon(fita(cam,l)).buffer(0);J=[F]
        # farpas do elemento por fora do braço
        N=len(cam);D=dict(fogo=(4,8,.5),gelo=(3,9,.2),raio=(3,7,.0),agua=(2,8,.9),vento=(3,12,.7),terra=(0,0,0),sangue=(5,6,.3),luz=(4,13,.6),sombra=(3,8,.8),veneno=(5,5,.1),caos=(3,8,-.3),dragao=(5,7,.5),wither=(5,7,.05),vazio=(2,11,.8),astral=(2,9,.4),supremo=(4,9,.5)).get(e)
        for i in range(D[0] if v==2 else max(0,D[0]-2)):
            j=int(N*(.14+.66*i/max(1,D[0]-1)));a=cam[j];t=cam[min(j+1,N-1)]-cam[max(j-1,0)];t=t/np.linalg.norm(t);nn=np.array([t[1],-t[0]])*(-s);nn=nn if nn[0]<0 else -nn;d=nn*(1-abs(D[2])*.5)+t*D[2];d/=np.linalg.norm(d);z=D[1]*g*(1-.07*i);w=2.2*g
            J.append(Polygon([a-t*w,a+d*z*.55-t*w*.5,a+d*z,a+d*z*.45+t*w*.8,a+t*w]).buffer(0))
        P0=c['L'] if e in('luz','vento') and v==2 else None
        def pin(X,Y,D_,L_):
            o=tom(R,.44+.36*L_*(D_<2.4)+.12*mancha(X,Y));ac=np.zeros(X.shape,bool)
            if v==2:
                Cx=np.interp(np.abs(Y),np.abs(cam[:,1])[np.argsort(np.abs(cam[:,1]))],cam[:,0][np.argsort(np.abs(cam[:,1]))]);z=veio(c['marca'],X-Cx,np.abs(Y)-10,1.5*g,36);z=np.where((np.abs(Y)>13)&(np.abs(Y)<40*k)&(D_>.9),z,0);o[z==1]=VV[0];o[z==2]=VV[1];ac=z>0
            return o,ac
        if e in('luz','vento'):p.placa(J[0],[(0,1.0),(1.1,2.1)],pin);[p.placa(f,[(0,.25),(.9,.9)],metal(c['L'] if e=='luz' else R,mais=-.05)) for f in J[1:]]
        else:p.placa(une(*J),[(0,.9),(1.1,1.9),(2.2,2.3)],pin)
        # ponteira e anéis de metal
        a,b_=cam[-1],cam[-3];p.placa(fita(cam[-(3 if e=='raio' else 6):] if e!='raio' else [cam[-2]*.4+cam[-1]*.6,cam[-1],cam[-1]*1.02],lambda t:2.3*g),[(0,1.6),(.9,2.4)],metal(M));p.cristal(tuple(a),(a[0]+1.2,a[1]+s*(5 if v==1 else 7)),1.6,c['G'] if v==2 else M,6,.3,v==2)
        for t in((.10,) if v==1 else (.10,.62)):
            j=int(N*t);p.placa(fita(cam[j:j+2] if e=='raio' else cam[j:j+4],lambda q:5.0*g*(1 if t<.2 else .72)) if e!='raio' else [(cam[0][0]-4.4,s*8),(cam[0][0]+4.4,s*8),(cam[0][0]+3,s*13),(cam[0][0]-5,s*13)],[(0,2.0),(1.2,3.2)],metal(M,friso=R if v==2 else None))
            if e=='raio':break
    P=c['C'];cabo(p,c,-9,9,2.5*g,'couro',1.1);[anel(p,y,3.4*g,M,2.2) for y in(-9,9)]
    if v==2:p.cristal((-3.0,-5),(-3.0,5),1.5,c['G'],6,.5,True)
    return p
CORDA_X=6.8
# ---------- 12. escudos: frente em relevo, costas de madeira ----------
ESC=dict( # metade direita do contorno
 fogo=[(0,-44),(14,-33),(26,-14),(31,8),(29,26),(33,40),(22,34),(18,45),(10,37),(0,50)],gelo=[(0,-47),(15,-32),(28,-20),(24,-6),(34,6),(27,18),(29,36),(14,34),(0,49)],raio=[(0,-48),(10,-30),(22,-30),(18,-14),(33,-8),(27,8),(34,30),(20,28),(16,44),(6,34),(0,42)],
 agua=[(34*sin(a),38*cos(a)*(1+.04*cos(a*9))) for a in np.linspace(pi,0,22)],vento=[(0,-42),(13,-39),(24,-27),(32,-24),(31,-8),(36,2),(30,14),(31,28),(20,32),(13,41),(0,42)],terra=[(0,-42),(18,-40),(27,-33),(30,-10),(29,24),(31,36),(24,42),(9,40),(0,44)],
 sangue=[(0,-48),(9,-34),(20,-28),(22,-14),(32,-10),(30,6),(36,24),(33,42),(22,33),(12,37),(8,48),(0,41)],luz=[(0,-46),(16,-30),(27,-8),(30,14),(36,34),(24,34),(14,40),(0,52)],sombra=[(0,-46),(12,-36),(26,-16),(30,6),(28,24),(35,46),(20,36),(9,31),(0,36)],
 veneno=[(0,-48),(8,-34),(21,-28),(29,-10),(33,8),(27,22),(30,38),(17,36),(8,42),(0,36)],caos=[(0,-44),(18,-34),(26,-16),(33,-12),(29,8),(33,26),(24,40),(8,36),(0,43)],dragao=[(0,-48),(12,-36),(25,-22),(31,-2),(30,16),(38,32),(34,46),(24,36),(12,37),(7,50),(0,43)],
 wither=[(0,-44),(9,-42),(11,-30),(24,-26),(22,-14),(31,-10),(28,2),(33,10),(29,34),(15,44),(0,46)],vazio=[(34*sin(a)*(1+.10*(i%2)),40*cos(a)*(1+.10*(i%2))) for i,a in enumerate(np.linspace(pi,0,17))],astral=[(0,-50),(8,-26),(24,-26),(22,-8),(36,2),(22,12),(25,30),(9,30),(0,52)],
 supremo=[(0,-52),(10,-36),(23,-32),(24,-17),(36,-12),(29,4),(38,24),(27,27),(26,42),(12,37),(0,54)])
def escudo(e,v,b=None,**kw):
    p=Peca();n=(0,3,5)[v];c=cores(e,n,b,**kw);M=c['M'];R=c['R'];k=.86 if v==1 else .93;F=par([(x*k,y*k) for x,y in ESC[e]]);z=5.0
    if e=='caos':F=une(F.intersection(Polygon([(0,-60),(60,-60),(60,60),(0,60)])),affinity.translate(F.intersection(Polygon([(0,-60),(-60,-60),(-60,60),(0,60)])),0,-5),[(-2,-30),(2,-30),(2,30),(-2,30)])
    # aro de metal
    G_=F.buffer(-6.4,join_style=2);p.placa(F.difference(G_.buffer(.4,join_style=2)),[(0,2.6),(1.8,z+.4),(3.0,z+.8)],metal(M,mais=.02),z0=0,lados=(1,));G_=F.buffer(-5.6,join_style=2)
    def campo(X,Y,D,L):
        m=mancha(X,Y,5);q=np.where(X*.35+Y*.0>0,-.06,.05)+.44+.13*m*(np.abs(m)>.35)+.38*L*(D<2);o=tom(R,q);r=np.hypot(X,Y);ac=np.zeros(X.shape,bool)
        if e in('dragao','agua'):t=np.mod(Y+np.floor(X/6)%2*4,8);o=tom(R,q+.16-.05*t);v_=(np.hypot(np.mod(X,6)-3,t-3.4)>3.3)&(t<4);o[v_]=tom(R,q-.25)[v_]
        elif e in('terra','wither'):t=(np.mod(Y,14)<1.1)|((np.mod(X+np.floor(Y/14)%2*8,16)<1.1));o[t]=tom(R,.05)
        elif e in('luz','fogo','astral','supremo'):a=np.arctan2(Y,X);t=np.mod(a/(2*pi)*16,1)<.5;o=np.where(t[...,None],tom(R,q+.14),tom(R,q-.12))
        elif e in('gelo','raio'):t=np.mod(X*np.sign(X)*.8+Y*.6,13)<6.5;o=np.where(t[...,None],tom(R,q+.12),tom(R,q-.12))
        else:t=np.mod(r+2.2*np.sin(np.arctan2(Y,X)*5),12)<6;o=np.where(t[...,None],tom(R,q+.09),tom(R,q-.13))
        if v==2:ac=(D>1.8)&(D<3.0)&(np.mod(np.floor((np.arctan2(Y,X)/(2*pi)+.5)*56),7)<5);o[ac]=c['V'][0]
        v_=D<1.2;o[v_]=tom(c['E'],.12);return o,ac&~v_
    p.placa(G_,[(0,2.4),(1.0,2.8),(14,5.8)],campo,lados=(1,),borda=c['E'][0])
    # medalhão com o símbolo
    r=14.5 if v==1 else 16.5
    p.placa(_disco(r,8 if e in('gelo','raio','terra','astral','supremo','caos') else 20),[(0,4.6),(1.6,8.2),(3.2,8.8)],metal(M,friso=c['E']),lados=(1,));p.placa(_disco(r-4.4,16),[(0,8.8),(.5,9.3)],metal(c['E']),lados=(1,));poe_simbolo(p,c,c['marca'],0,0,(r-5)/11,9.3,True,(1,),1.5)
    if v==2: # joias e espigões
        for x,y in((0,31),(0,-31),(21.5,0),(-21.5,0)):p.gema(x*k*1.0,y*k,2.8,c['G'],1.3 if x==0 else 1,6.4,.7,8,True,(1,))
        ini=len(p.q);broto(p,c,e,F.bounds[3]-7,8,1.05);p.move(ini,lambda q:q+[0,0,3.0])
    # costas: tábuas, travessa e alça de couro
    W_=['1e120a','3a2414','54361e','6e4a2a','86603a']
    def tabuas(X,Y,D,L):o=tom(W_,.52+.16*mancha(X/2,Y/5,7)+.05*np.sin(np.floor(X/9)*4));q=np.mod(X,9)<1.0;o[q]=tom(W_,.05);q=D<3;o[q]=tom(M,.30+.2*L)[q];return o
    p.placa(F,[(0,0),(.01,0)],tabuas,lados=(-1,),borda=M[1] if isinstance(M[1],str) else None)
    for y in(20,-20):p.placa([(-20*k,y-2.6),(20*k,y-2.6),(20*k,y+2.6),(-20*k,y+2.6)],[(0,.6),(.8,1.4)],metal(M),lados=(-1,))
    p.tubo([(0,-13,-.6),(0,-9,-5),(0,9,-5),(0,13,-.6)],2.0,c['C'],6)
    return p
# ---------- 13. armas de classe, em quatro níveis ----------
def kunai(e,v,**kw):
    p=Peca();n=v+1;c=cores('sombra',n,**kw);t=.84+.055*v;Y0=23.4;M=c['M']
    D=[(0,1.8*t),(.16,3.0*t),(.30,8.2*t),(.38,7.0*t),(1,.02)];E=list(D)
    if v>2:D=E=dentes(D,.40,.80,v-1,1.5,.2)
    p.lamina(lambda q:(0,Y0+(42+3.4*v)*q),D,E,aco(c,45,'LR',.40,0,(.10,.74),1.2),2.0,'LR',.5,n=22)
    if v>1:p.placa(par([(x*t,24+y*t) for x,y in[(0,-4),(4,-5),(9,-9),(8,-2),(11,5),(5,2.4),(0,6)]]),[(0,.4),(1.2,1.8)],metal(c['R'][1:],friso=c['R'][3:]))
    if v>1:p.gema(0,24,2.2*t,c['G'],1.3,2.0,.7)
    cabo(p,c,3,23,1.7,'ito');anel(p,22.6,2.5,M,2);A=np.linspace(0,2*pi,21);p.tubo([(5*cos(a),-3.4+5*sin(a),0) for a in A],1.25,M,7,ponta=False)
    if v>2: # duas tiras de pano presas na argola
        for s in(1,-1)[:v-2]:p.tubo(suave([(s*3,-7,0),(s*6,-11,.6),(s*4,-16,-.6),(s*8,-21,0)],5),lambda q:1.3*(1-q*.7),c['R'][1:],5,.3)
    if v>3:lascas(p,c,[(-10,56,1),(10,50,.9),(-8.4,42,.7),(8.6,62,.8)],c['R'])
    return p
def guerra(e,v,**kw): # martelo de guerra: bigorna com bico
    R=['2c1a4a','5230a0','7c50d0','b08cf4','e6d8ff'];q=[(0,-9-v),(9,-9-v),(11,-12-v),(18,-11-v),(18+v*.6,-4),(18+v*.6,5),(18,11+v),(11,12+v),(9,9),(4,10),(0,12+v)]
    p=martelo('terra',2,cabeca=q,n=v+1,R=R,V=('ffb43a','fff0b0'),G=['8a3a08','d8781c','ffb43a','ffe08a','fff8e0'],C=['2a120a','4e2414','76402a'],M=[V.FERRO,V.PRATA,OURO,OURO][v-1])
    c=cores('raio',v+1)
    if v>1:p.placa(par([(0,112+v),(3,112+v),(4.4,118),(1.6,121),(0,128+v)]),[(0,.4),(1.2,1.8)],metal(R[1:]))
    if v>2:
        for s in(1,-1):p.cristal((s*17,101),(s*(23+v),101),2.4,['8a3a08','d8781c','ffb43a','ffe08a'],6,.3,v>3)
    if v>3:broto(p,c,'luz',111,5,.7)
    return p
def maca(e,v,**kw): # maça sagrada: aletas em volta de um sol
    p=Peca();n=v+1;c=cores('luz',n,**kw);M=[V.FERRO,V.PRATA,OURO,OURO][v-1];c['M']=M;R=['5a5470','9a94b4','d8d4e8','ffffff'];Y=100;haste(p,c,Y-10,1.7);k=.84+.05*v
    for i in range(6 if v<3 else 8):
        a=i*2*pi/(6 if v<3 else 8);ini=len(p.q);p.placa([(x*k,Y+y*k) for x,y in([(2,-14),(9,-10),(14,-3),(13,2),(16,6),(10,11),(3,15)] if v>1 else [(2,-12),(9,-8),(12,0),(9,8),(2,12)])],[(0,.5),(1.2,1.5)],metal(M if i%2==0 or v<2 else R,friso=c['R'][2:] if v>2 else None));p.move(ini,lambda q,a=a:np.stack([q[:,0]*cos(a)-q[:,2]*sin(a),q[:,1],q[:,0]*sin(a)+q[:,2]*cos(a)],1))
    p.torno([(Y-16*k,2),(Y-13*k,4.4),(Y-9*k,5.2*k),(Y+9*k,5.2*k),(Y+14*k,4),(Y+18*k,2)],M,10)
    if v>1:p.cristal((0,Y+15*k),(0,Y+28*k),2.4,c['G'],6,.4,v>2)
    if v>2:
        A=np.linspace(0,2*pi,33);p.tubo([(19*k*cos(a),Y+1,19*k*sin(a)) for a in A],.9,OURO[2:],5,brilha=v>3,ponta=False)
    if v>3:
        for s in(1,-1):
            for i in range(3):p.placa(fita(bez((s*3,Y-14),(s*(11-i*2),Y-19+i*2),(s*(19-i*3),Y-15+i*4),(s*(22-i*4),Y-5+i*3),n=9),lambda t:2.0*sin(pi*min(1,.2+t*.8))**.7+.05),[(0,.25),(.9,1.1)],metal(R,mais=-.15+.12*i))
    return p
def ceifa(e,v,**kw): # ceifa rubra: foice curta de lâmina de sangue
    p=Peca();n=v+1;c=cores('sangue',n,**kw);M=c['M'];Y=92;k=.80+.06*v;haste(p,c,Y,1.6);X=lambda q:[(x*k,Y+y*k) for x,y in q]
    lam_livre(p,c,suave(X([(5,2),(-6,12),(-20,15),(-33,7),(-41,-9),(-41,-24)]),7),[(0,2),(.12,4.4),(.4,6.6),(.75,4.4),(1,.02)],[(0,2),(.12,3.0),(.4,4.2),(.75,3.0),(1,.02)],'L',1.6,.38,(.10,.82))
    lam_livre(p,c,suave(X([(0,3),(9,7),(14,15),(12,25)]),6),[(0,2.6),(.5,2.0),(1,.02)],[(0,2.6),(.5,2.0),(1,.02)],'R',1.3,.3,(.2,.7),False,12)
    if v>2:lam_livre(p,c,suave(X([(-3,-4),(-12,-3),(-20,-9),(-22,-18)]),6),[(0,1),(.3,2.4),(1,.02)],[(0,1),(.3,1.6),(1,.02)],'L',1.1,.3,(.15,.7),False,12)
    p.placa(par(X([(0,-11),(4,-9),(6,-2),(4.6,4),(6.4,10),(0,17)])),[(0,1.3),(1.2,2.6),(2.2,3.0)],metal(M,friso=c['R'][2:] if v>1 else None));p.gema(0,Y+1,2.6*k,c['G'],1.35,2.8,.6)
    if v>3:
        for s in(1,-1):p.placa([(s*x,Y+y) for x,y in[(2,-9),(8,-12),(14,-10),(11,-14),(12,-19),(7,-17),(5,-22),(2,-16)]],[(0,.3),(1,1.2)],metal(c['R'][1:]))
    return p
def orbita(e,v,**kw):
    """as lâminas que giram em volta do Orbe: estilhaços afiados"""
    p=Peca();c=cores(('gelo','raio','sombra','supremo')[v-1],5);D=[(0,.02),(.22,5+v*.5),(.34,3.4),(1,.02)]
    p.lamina(lambda t:(0,-34+68*t),D,D,aco(c,68,'LR',.5,0,(.26,.80),1.1),2.6,'LR',.5,n=18);p.placa(par([(0,-22),(6,-24),(12,-17),(9,-15),(11,-8),(4,-12),(0,-8)]),[(0,.4),(1.2,1.8)],metal(c['M']));p.gema(0,-15,2.6,c['G'],1.3,2.4,.7);return p
def vendaval(e,v,**kw):
    c0=(dict(R=['23300f','3a5220','567a2e','7ba445','a8cf6c']),dict(R=['10331f','1c5a34','2f8a4c','55bd6c','a0eaa0']),dict(R=['0c3a34','12665a','1e9c84','4fd8b4','c8fff0']),dict(R=['1f8a86','3cc8b4','8cf4dc','c8fff0','ffffff']))[v-1]
    p=Peca();n=v+1;c=cores('vento',n,**c0);M=[V.FERRO,V.PRATA,OURO,OURO][v-1];R=c['R']
    for s in(1,-1):
        cam=suave([(0,s*8),(-4,s*17),(-3,s*28),(5,s*38),(16,s*43),(20,s*46.5)],7)
        for i,j in enumerate((8,14,20,26)[:v]): # penas compridas por fora do braço
            a=cam[j];z=20+v*1.5-i*2;g=radians(150-i*22);u=np.array([cos(g),s*sin(g)]);w=np.array([-u[1],u[0]]);q=[a-w*2.4,a+u*z*.5-w*2.9,a+u*z,a+u*z*.55+w*2.2,a+w*2.4]
            def pena(X,Y,D,L,a=a,u=u,w=w):x=(X-a[0])*w[0]+(Y-a[1])*w[1];y=(X-a[0])*u[0]+(Y-a[1])*u[1];o=tom(c['L'] if v>2 else R,.52+.2*L-.35*(np.mod(y+np.abs(x),4)<1));z_=np.abs(x)<.6;o[z_]=hx((M[-2] if isinstance(M[-2],str) else M[-2]));return o
            p.placa(q,[(0,.25),(1.0,1.0)],pena)
        def pin(X,Y,D,L):o=tom(R,.46+.36*L*(D<2.4)+.12*mancha(X,Y));z=(np.mod(Y*s*.9+X*.3,8)<1.1)&(D>1.3);o[z]=c['V'][0];return o,(z if v>1 else z&False)
        p.placa(fita(cam,lambda t:4.2-2.4*t),[(0,1.0),(1.1,2.2),(2.2,2.7)],pin);p.placa(fita(cam[-6:],lambda t:2.9-t*.8),[(0,1.7),(.8,2.5)],metal(M))
        for j in((3,),(3,20),(3,16,26),(3,14,21,27))[v-1]:p.placa(fita(cam[j:j+3],5.4-.09*j),[(0,2.2),(1.1,3.3)],metal(M,friso=R[2:] if v>2 else None))
        if v>2:p.cristal(tuple(cam[-1]),(cam[-1][0]+2,s*54),1.7,c['G'],6,.3,True)
    cabo(p,c,-9,9,2.7,'couro',1.1);[anel(p,y,3.7,M,2.4) for y in(-9,9)];p.cristal((-3.2,-6),(-3.2,6),1.7,c['G'],6,.5,v>1);return p
# ---------- 14. as armas com nome ----------
def primordial(e,n=5,b=None,**kw):
    """Lâmina Primordial: a primeira espada forjada; azul profundo, letras de ouro e asas de bigorna"""
    R=['0e1a44','1c3478','3460b8','6ca4ec','d0ecff'];p=reta('luz',5,comp=1.06,larga=1.45,ponta='garfo',guarda='asas',R=R,E=['0a1230','122050','1c3478','2c4e9c'],V=('ffa82c','fff0b0'),G=['0a4a5a','1c9ab0','40e0d0','c0fff0','ffffff'],M=OURO,C=['101a3c','1e2e60','30488c'],marca='luz')
    c=cores('luz',5,R=R,M=OURO)
    for s in(1,-1):p.placa([(s*x,y) for x,y in[(3,20),(10,18),(17,20),(21,16),(18,24),(10,25),(4,26)]],[(0,.5),(1.3,2.0)],metal(OURO,friso=R[1:]))
    A=np.linspace(0,2*pi,41);p.tubo([(14*cos(a),66+3*cos(a),12*sin(a)) for a in A],.8,OURO[2:],5,brilha=True,ponta=False);return p
def brasas(e,n=5,b=None,**kw):
    """Lâmina das Brasas: ferro queimado com o miolo ainda derretendo"""
    p=Peca();c=cores('fogo',5,B=['0c0808','1e1412','3a2620','5c3c30','8a5c44','c08a60'],E=['3a0a04','7a1c08','b8340c','e05a18'],L=['8a4a2a','c87a3c','ffb060','ffe8b8'],M=['140c10','2c1c20','4a3034','74504c','a87c68']);L=104;Y0=31
    D=dentes([(0,6),(.10,8.4),(.55,8),(.84,9.6),(.93,6),(1,.02)],.16,.80,5,3.2,.30);E=dentes([(0,6),(.10,8.4),(.55,8),(.84,8.4),(1,.02)],.24,.70,3,2.6,.7)
    p.lamina(lambda t:(1.4*sin(t*7),Y0+L*t),D,E,aco(c,L,'LR',.52,0,(.03,.88),1.2),2.1,'LR',.5,n=34)
    for s in(1,-1):
        p.tubo(suave([(s*1,28,0),(s*9,22,0),(s*18,23,0),(s*23,32,0),(s*20,43,0)],6),lambda t:3.4*(1-t)**.6+.05,c['M'],8,.9,lambda g,v,k,S:(lambda o,z:(o.__setitem__(z,hx('ff7a1c')) or (o,z)))(tom(c['M'],k),(np.mod(v,7)<1)&(v<S*.7)))
        p.placa([(s*x,y) for x,y in[(3,34),(9,36),(13,43),(12,52),(8.6,45),(5,43)]],[(0,.4),(1.2,1.6)],metal(c['R']))
    p.placa(par([(0,17),(5,20),(8,27),(6.4,35),(3,40),(0,45)]),[(0,1.8),(1.6,3.4),(3,4.0)],metal(c['M'],friso=c['R'][2:]));p.gema(0,29,3.6,c['G'],1.5,4.0,.6);cabo(p,c,3,20,2.2,'couro');anel(p,19,3.0,c['M'],2.4);pomo(p,c,'garra');lascas(p,c,[(-15,80,1.3),(15,92,1.2),(-13,108,1),(13,66,.9)],['7a1c08','e05a18','ffb060'],1);return p
def partida(e,n=5,b=None,**kw):
    """Lâmina Partida: a espada do rei, quebrada e presa no ar pela fenda"""
    R=['2a1a4c','4a3084','7a54c4','b494f0','ecdcff'];return _coroa(sombria('sombra',5,comp=1.04,R=R,B=['4a3a24','86703e','c0a868','e4d49c','f8f0d0','ffffff'],E=['1a1030','2e1c54','4a3084','7a54c4'],L=['e8dcb0','fff6d8','ffffff','ffffff'],V=('c070ff','ffffff'),G=['4a1a8a','8a3ae0','c080ff','f0d8ff','ffffff'],M=OURO,C=['1a1030','2e1c54','4a3084']),R)
def _coroa(p,R):
    p.placa(par([(0,33),(5,33),(10,31),(12,40),(8,37),(6,45),(3,38),(0,48)]),[(0,2.4),(1.1,3.6)],metal(OURO,friso=R[2:]));return p
def oitava(e,n=5,b=None,**kw):
    """Oitava Lâmina: sete espadas em leque na guarda e a oitava, a maior, remendada com ouro"""
    R=['4a6478','7c9cb4','b4d0e4','e8f6ff','ffffff'];p=Peca();c=cores('luz',5,R=R,B=['3c4c5c','64788c','94aabe','c4d6e4','e8f4fc','ffffff'],E=['1c3a4c','2c5a70','4888a0','7cc0d4'],V=('ffc83c','fff4c0'),G=['0a5a6a','1ca0b8','5ce0ee','c8fbff','ffffff'],M=OURO,C=['14303c','20505e','347c8c']);L=104;Y0=31
    D=[(0,6),(.06,7.4),(.60,6.2),(.84,6.8),(1,.02)];lin=[[(.10,-1),(.15,-.4),(.13,.1),(.19,.9)],[(.32,.95),(.29,.3),(.36,-.2),(.33,-.95)],[(.50,-.95),(.55,-.3),(.51,.3),(.59,.95)],[(.70,.95),(.67,.2),(.75,-.3),(.72,-.95)],[(.86,-.9),(.84,0),(.90,.8)]];base=aco(c,L,'LR',.36,0,(.05,.7),1.3,False)
    def pin(U,Vv,t,uL,uR):
        o=base(U,Vv,t,uL,uR);k=(U-(uL+uR)/2)/np.maximum((uR-uL)/2,.1);ac=np.zeros(U.shape,bool)
        for q in lin:
            for(a,x),(b,y) in zip(q,q[1:]):
                f=np.clip((k-x)/(y-x+1e-9),0,1);d=np.abs(t-(a+(b-a)*f))*L;ac|=(d<1.05)&(k>=min(x,y)-.02)&(k<=max(x,y)+.02)
        o[ac]=c['V'][0];z=ac&(mancha(U,Vv,2)>.2);o[z]=c['V'][1];return o,ac
    p.lamina(lambda t:(0,Y0+L*t),D,D,pin,1.9,'LR',.5,n=26)
    for i,a in enumerate(np.linspace(-78,78,8)): # as outras sete (três e quatro de cada lado, a do meio é a grande)
        if i==3 and False:continue
        g=radians(a);z=(19,24,27,25,25,27,24,19)[i] if abs(a)>20 else 0
        if not z or i==7:continue
        u=np.array([sin(g),cos(g)]);w=np.array([u[1],-u[0]]);o=np.array([0,29.]);E_=o+u*6;p.placa([E_-w*2.2,E_+u*z*.75-w*1.9,E_+u*z,E_+u*z*.75+w*1.9,E_+w*2.2],[(0,.2),(1.2,1.3)],metal(c['B'][1:],mais=.05),desloca=0);m=E_+u*1.5;p.placa([m-w*4-u*1,m+w*4-u*1,m+w*4.6+u*1,m-w*4.6+u*1],[(0,1.0),(.7,1.8)],metal(OURO))
    a=78;g=radians(a);u=np.array([sin(g),cos(g)]);w=np.array([u[1],-u[0]]);E_=np.array([0,29.])+u*6;p.placa([E_-w*2.2,E_+u*14-w*1.9,E_+u*19,E_+u*14+w*1.9,E_+w*2.2],[(0,.2),(1.2,1.3)],metal(c['B'][1:],mais=.05));m=E_+u*1.5;p.placa([m-w*4-u,m+w*4-u,m+w*4.6+u,m-w*4.6+u],[(0,1.0),(.7,1.8)],metal(OURO))
    p.placa([(9*cos(a),29+9*sin(a)) for a in np.linspace(0,2*pi,16,endpoint=False)],[(0,1.8),(1.4,3.2),(2.8,3.6)],metal(OURO,friso=c['E']));p.gema(0,29,4.0,c['G'],1.1,3.6,.5,8);cabo(p,c,4,21,2.0,'ito');anel(p,20.4,2.8,OURO,2.2);anel(p,12,2.6,OURO,1.6);pomo(p,c);return p
def juramento(e,n=5,b=None,**kw):
    """Juramento: aço negro com as oito joias dos campeões na lâmina e um louro de ouro por guarda"""
    p=Peca();c=cores('luz',5,B=['0c0d14','1a1d2a','30364a','525c78','8894b0','d0daea'],E=['07080d','10131e','1c2234','303a54'],V=('ffc83c','fff4c0'),G=['7a4a08','c8881c','ffd050','fff0b0','ffffff'],M=OURO,C=['241410','3a221a','5a382a']);L=106;Y0=31
    D=[(0,5.2),(.05,7.0),(.14,5.6),(.60,6.4),(.80,7.0),(.88,5.4),(1,.02)]
    p.lamina(lambda t:(0,Y0+L*t),D,D,aco(c,L,'LR',.44,0,(.05,.80),1.35,False,semente=4),2.0,'LR',.5,n=26)
    for i,k in enumerate((('fogo','d83c10','ff8a20','ffe0a0'),('luz','c8a040','ffe890','ffffff'),('sangue','a00c24','ff3850','ffb0b8'),('sombra','4a1c8a','9a50f0','e0c0ff'),('vento','1c8a74','50e0c0','d0fff4'),('raio','2a4ac8','6c9cff','e0ecff'),('astral','1a7a9a','50d8f0','e0fcff'))):
        y=Y0+11+i*10.6;R=list(k[1:]);p.placa([(0,y-4.4),(3.0,y),(0,y+4.4),(-3.0,y)],[(0,1.7),(.8,2.2)],metal(OURO));p.cristal((0,y-3.3,1.9),(0,y+3.3,1.9),2.1,[R[0],R[1],R[1],R[2],'ffffff'],4,.5,True);p.cristal((0,y-3.3,-1.9),(0,y+3.3,-1.9),2.1,[R[0],R[1],R[1],R[2],'ffffff'],4,.5,True)
    for s in(1,-1): # o louro: um ramo de cada lado, folha por folha
        cam=suave([(s*2,28,0),(s*10,25,0),(s*17,28,0),(s*20,36,0),(s*18,44,0)],6);p.tubo(cam,lambda t:1.3*(1-t*.6),OURO,6)
        for j,i in enumerate(range(3,len(cam),3)):
            a=np.array(cam[i][:2]);d=np.array(cam[min(i+1,len(cam)-1)][:2])-np.array(cam[i-1][:2]);d=d/(np.linalg.norm(d)+1e-9);w=np.array([d[1],-d[0]])
            for z in(1,-1):
                h=(6.4-.25*j)*(1 if z*s>0 else .85);t=d*.62+w*z*.78;t/=np.linalg.norm(t);u=np.array([t[1],-t[0]]);p.placa([a,a+t*h*.35+u*1.5,a+t*h*.75+u*1.2,a+t*h,a+t*h*.75-u*1.2,a+t*h*.35-u*1.5],[(0,.25),(.8,1.0)],metal(OURO,mais=.08 if z>0 else -.06))
    p.placa(par([(0,22),(5,23.4),(7,28),(5.4,33),(2.6,37.6),(0,41)]),[(0,1.6),(1.4,2.9),(2.6,3.4)],metal(OURO,friso=c['E']));p.gema(0,29.4,3.3,c['G'],1.3,3.4,.6,8)
    cabo(p,c,4,22.4,2.0,'couro');anel(p,22,2.8,OURO,2.2);anel(p,13,2.5,OURO,1.6);pomo(p,c);return p
def eras(e,n=5,b=None,**kw):
    """Quebra-Eras: um pedaço do Titã com cabo; a ampulheta no meio guarda o tempo que ele parou"""
    PE=['141a28','28324a','414e68','62728e','8c9cb6','bccade'];p=Peca();c=cores('terra',5,R=PE[:5],B=PE,E=['0c1220','1a2438','2c3a54','44546e'],L=['b08030','e8b83e','ffe08a','fff8d8'],V=('5ce0ff','e0fcff'),G=['8a4a08','d88a18','ffb43a','ffe08a','fff8e0'],M=OURO,C=['201408','3e2a14','644420']);L=102;Y0=31
    D=[(0,9),(.03,12),(.30,12.6),(.31,11.2),(.62,12.4),(.63,11),(.90,13),(1,10)];E=[(0,9),(.03,12),(.44,12.8),(.45,11.4),(.76,13),(.86,10),(1,-7)];D=cortes(D,(.18,.48,.78),2.2,.014)
    p.lamina(lambda t:(0,Y0+L*t),D,E,aco(c,L,'R',.0,0,(.05,.8),1.6,False,False),3.0,'R',.45,n=22,afina=.25)
    def amp(X,Y,D_,L_):o=tom(c['E'],.45+.3*L_+.1*mancha(X,Y));z=veio('luz',X,Y-Y0-6,2,80);z=np.where(D_>1.4,z,0);o[z==1]=c['V'][0];o[z==2]=c['V'][1];return o,z>0
    p.placa([(-4,Y0+4),(4,Y0+4),(4.6,Y0+30),(4,Y0+33),(-4,Y0+33),(-4.6,Y0+30)],[(0,2.6),(.8,3.4)],amp)
    y=Y0+52;p.placa(Polygon(_disco(11.4,24,0,y)).difference(Polygon(_disco(7.6,20,0,y))),[(0,2.8),(1.2,4.2)],metal(OURO,friso=PE[1:4]));p.placa(Polygon(_disco(7.8,20,0,y)),[(0,3.0),(.5,3.2)],metal(['06101c','0c2438','164460','206a88']));poe=une([(-5,y+6.6),(5,y+6.6),(.8,y),(5,y-6.6),(-5,y-6.6),(-.8,y)]);p.placa(poe,[(0,3.2),(1,4.4)],lambda X,Y,D_,L_:(tom(c['G'][1:],.5+.4*L_),D_>.3))
    for i in range(8):a=i*pi/4+pi/8;x,z=11.6*cos(a),y+11.6*sin(a);p.placa(_giro([(-1.6,-1.6),(1.6,-1.6),(1.6,1.6),(-1.6,1.6)],a) and [(u+x,w+z) for u,w in _giro([(-1.8,-1.6),(1.8,-1.6),(1.8,1.6),(-1.8,1.6)],a)],[(0,3.0),(.6,4.0)],metal(OURO))
    p.placa(par([(0,21),(12,22),(18,18),(24,23),(24,34),(18,38),(12,35),(0,36)]),[(0,3.4),(1.6,5.0)],metal(PE[1:],friso=OURO));[p.gema(s*18,28.4,3.0,c['V'] and ['0a4a5a','1c9ab0','6fe8ff','d0fbff','ffffff'],1.3,4.8,.5) for s in(1,-1)];p.gema(0,28.6,3.4,c['G'],1.2,5.0,.5)
    cabo(p,c,4,21,2.3,'couro');anel(p,20,3.4,OURO,2.6);anel(p,12,3.0,OURO,2);p.torno([(-3.4,1.6),(-1.6,3.6),(2.4,3.8),(4.4,2.6)],PE[1:],6);return p
def estelar(e,n=5,b=None,**kw):
    """Foice Estelar: a lua minguante no fio e uma estrela no lugar da joia"""
    p=foice('astral',5,R=['1c1a54','34389c','6070e0','a4b4ff','e8ecff'],M=OURO,V=('6cecff','ffffff'),C=['14143c','24246a','383c9c']);c=cores('astral',5,M=OURO);poe_simbolo(p,c,'astral',0,103,.92,3.4,True)
    for x,y,t in((-20,126,.34),(-38,120,.28),(18,96,.30),(-14,74,.26),(12,128,.24)):poe_simbolo(p,c,'astral',x,y,t,.2,alto=.7)
    return p
def hidra(e,n=5,b=None,**kw):
    """Presa da Hidra: três presas que nascem de um só punho, cada uma com seu veneno"""
    p=Peca();c=cores('veneno',5,M=OURO);R=c['R'];O=dict(c,B=['4a3a20','806a40','b09a68','d8c898','f4ecd0','ffffff'],E=['2a5a10','4a9a18','80d830','b8f860'],L=['f0e8c8','ffffff','ffffff','ffffff'])
    for s in(1,-1):
        cam=suave([(s*3,30),(s*15,38),(s*17,56),(s*11,74),(s*13,92)],8);D=[(0,3.4),(.3,5.2),(1,.02)];E=[(0,3.4),(.3,3.6),(1,.02)];lam_livre(p,O,cam,D if s<0 else E,E if s<0 else D,'L' if s<0 else 'R',1.7,.36,(.08,.7),False,22)
    lam_livre(p,c,suave([(0,30),(-4,54),(3,80),(-1,104),(-5,130)],8),[(0,4),(.25,5.6),(.7,4.6),(1,.02)],[(0,4),(.25,6.0),(.7,4.6),(1,.02)],'LR',1.9,.40,(.05,.8),True,30)
    def cara(X,Y,D,L):o=tom(R[:4],.48+.34*L*(D<3)-.18*(np.mod(Y+np.floor(X/3)%2*2,4)<1));x=np.abs(X);z=(np.abs(Y-31-(x-4)*.6)<1.4)&(x>2)&(x<7.4);o[z]=hx('fff06a');q=z&(np.abs(x-4.6)<.6);o[q]=hx('102008');return o,z&~q
    p.placa(par([(0,17),(4,19),(6,24),(10.4,29),(11,35),(7,39),(3.4,44),(0,42)]),[(0,1.8),(1.6,3.8),(3.2,4.6)],cara)
    for s in(1,-1):
        for i,(x,y) in enumerate(((10,29),(10.6,34),(7.6,39))):p.tubo(suave([(s*x*.8,y,0),(s*(x+4),y+1,0),(s*(x+6-i),y+6,0)],4),lambda t:1.5*(1-t)**.7+.05,OURO,6)
    cabo(p,c,3,18,2.0,'escama');anel(p,17.4,2.8,OURO,2);p.tubo(suave([(0,4,0),(-1,0,0),(2,-5,0),(6,-4,0),(5,0,0)],5),lambda t:2.4*(1-t*.8),R[:4],7);return p
def corroida(e,n=5,b=None,**kw):
    return reta('terra',5,larga=1.8,ponta='laje',guarda='bloco',marca='fogo',R=['2a1208','5c2c14','8e4a22','c0743a','e8a860'],V=('ff8a2c','ffd890'),G=['5a1c04','b84a10','ff8a2c','ffd890','fff4d8'],M=V.BRONZE)
def carrasco(e,n=5,b=None,**kw):
    p=Peca();c=cores('fogo',5,B=['120e14','241e28','3c3440','5c5262','8a7e90','bcb0c0'],E=['3a0a04','7a1c08','b8340c'],M=V.BRONZE);Y=92;haste(p,c,Y+14,1.9)
    lam_livre(p,c,suave([(-13,Y+27),(-24,Y+15),(-28,Y),(-24,Y-16),(-12,Y-29)],8),[(0,.02),(.22,8),(.38,17),(.5,24),(.62,17),(.78,8),(1,.02)],[(0,.02),(.25,5),(.5,8),(.75,5),(1,.02)],'R',2.0,.40,(.1,.9),False,28)
    p.placa(par([(0,Y-14),(5,Y-12),(7,Y-4),(7,Y+6),(5,Y+13),(2,Y+17),(0,Y+26)]),[(0,1.8),(1.4,3.6)],metal(c['M'],friso=c['R']));p.placa([(4,Y-5),(14,Y-2),(24,Y-8),(18,Y+3),(12,Y+7),(4,Y+7)],[(0,.5),(1.6,2.4)],metal(c['B'][1:]));p.gema(0,Y+1,3.2,c['G'],1.3,3.6,.6);return p
LUAS=[ # uma fase da lua para cada raridade: tamanho, arco da lua grande, largura, luz do disco, lua de trás, elemento da marca e cores
 dict(k=.80,arco=(118,238),w=8.5,fase=0,tras=0,marca=None,B=['15161a','23252b','363940','4d5159','686d76','868b94'],E=['4a4c52','6a6e76','8c9098','a8acb4','c0c4ca'],L=['9a9ea6','b4b8c0','ccd0d6','e2e4e8'],V=('8a8e98','c8ccd4'),G=['1a1b20','33363e','555a64','7c828e','b0b6c0'],M=['1c1d22','34373e','555a62','7e848e','b0b6be'],C=['16120f','2a221c','42372e']),
 dict(k=.86,arco=(108,246),w=10,fase=.22,tras=.62,marca=None,B=['0d1815','1a2c27','2b453c','426556','5f8a76','88b29c'],E=['5a6c68','84989a','aabcbc','ccdada','eef6f4'],L=['b4ccc4','d4e6de','ecf6f2','ffffff'],V=('5be06a','d8ffdc'),G=['0a3a18','1c7a34','3cb850','7cec8c','e0ffe4'],M=['20262a','414b50','6e7c80','a4b2b4','dce6e4'],C=['0e1714','1c2c26','30463c']),
 dict(k=.91,arco=(102,254),w=11,fase=.5,tras=.8,marca='astral',B=['080d26','101a44','1a2c6c','284496','3e64bc','6a90dc'],E=['5c5f78','8a8ea8','b4b8cc','dadeea','ffffff'],L=['b8c4e0','dce4f4','f4f8ff','ffffff'],V=('4f8cff','dce8ff'),G=['0a1a5a','1c3cb0','4470f0','8cb0ff','eaf0ff'],M=['3a200c','6e4414','a87828','d8ac50','f6e0a0'],C=['0a0f24','172040','28356a']),
 dict(k=.96,arco=(96,262),w=12,fase=.78,tras=.9,marca='astral',B=['120822','241040','3c1c68','5a2e94','8048c0','ac7ae4'],E=['4c4468','8a80b0','c4bcdc','eee8fa','ffffff'],L=['ccb4f4','e8dcff','faf4ff','ffffff'],V=('b45cff','f4e0ff'),G=['2c0850','6a20b0','a850f0','d49cff','fbf0ff'],M=['2a2438','544a6c','8a80a4','bcb4d0','eeeaf8'],C=['120a20','241638','3e2860']),
 dict(k=1.0,arco=(90,268),w=13,fase=1,tras=1,marca='luz',B=['3e1e06','6e3c0c','a4661a','d2962c','f0c050','ffe498'],E=['8a6420','c89c3c','f0d070','fff0b4','ffffff'],L=['ffe49c','fff4cc','ffffff','ffffff'],V=('ffb92e','fff6d0'),G=['7a3c04','c87c10','f8b42c','ffe07c','fffbe4'],M=['3c0c10','70181c','a82c2c','d85440','f49c78'],C=['240a0c','44141a','6c2228']),
 dict(k=1.05,arco=(84,274),w=13.5,fase=1,tras=1.05,marca='sangue',B=['0c0406','1a080c','300c14','4c121e','70182a','9c2438'],E=['5c0a18','9c1428','dc2840','ff5c68','ffc4c0'],L=['ff6c74','ffa8a4','ffe0d8','ffffff'],V=('ff2844','ffd0cc'),G=['3c0410','8c0c24','dc1c3c','ff5c6c','ffd4d0'],M=['120e12','262026','443a42','6c5e68','a08e9a'],C=['0c0608','1c0c12','34141e']),
 dict(k=1.10,arco=(78,284),w=14.5,fase=2,tras=1.12,marca='astral',B=['4c4868','7c7898','b0acc8','dcd8ea','f4f2fa','ffffff'],E=['a87818','dca830','fcd86c','fff0b0','ffffff'],L=['ffe08c','fff4c8','ffffff','ffffff'],V=('fff2b8','ffffff'),G=['5a3408','b47814','f4c03c','fff0a4','ffffff'],M=OURO,C=['1a1624','302a44','4e4668'])]
FIO_LUA=(['2c2620','4a4036','6e6254','94866f'],['16301e','285238','3e7a54','74b088'],['1c2450','30408c','4c64c0','8ca4ec'],['34184e','5a2c84','8648bc','bc84e8'],['5c1218','8c2024','c03c38','f08060'],['3c0a14','6c1424','a82438','e85860'],['8a7858','bca880','e4d4ac','fffae4'])
def lunar(e,n=7,b=None,lado=1,**kw):
    """Lua Errante: machado de uma lâmina, vazado em meia-lua da Rara em diante; a lua da raridade é a joia da cabeça. lado=1 deixa o corte virado para o inimigo"""
    import shapely
    from shapely.geometry import LineString
    n=max(1,min(7,n));q=LUAS[n-1];M=q['M'];B=q['B'];C=q['C'];F=FIO_LUA[n-1];k=(.88,.91,.94,.97,1,1.03,1.06)[n-1];Y=100;p=Peca();K=lambda P:[(-lado*x*k,Y+y*k) for x,y in P];cu=lambda P,m=8:[tuple(z) for z in suave(K(P),m)]
    # ---- o cabo ----
    r=2.35;topo=Y+9
    def pau(g,v,kk,S):
        o=tom(C+[C[-1]],kk);a=np.mod(g/(2*pi),1);z=(v>10)&(v<40);d=np.mod(v+a*7,7);o[z]=tom(F,kk-.05)[z];t=z&(d<1.2);o[t]=tom(F,kk-.45)[t];ac=np.zeros(v.shape,bool)
        if n>3:h=(v>48)&(v<S-26)&(np.abs(np.mod(v+a*16,16)-2)<.6);o[h]=hx(q['V'][0]);ac=h
        return o,ac
    p.tubo([(0,y,0) for y in np.linspace(1,topo,10)],lambda t:r*(1+.10*np.sin(pi*min(1,t*2.2))-.10*t),C,10,1.15,pau)
    for y in(9,41)+((66,) if n>2 else ()):anel(p,y,r+1.1,M,2.8)
    p.torno([(-3.4,1.4),(-1.8,r+1.0),(1.6,r+1.6),(3.4,r+.9)],M,10)
    if n>3:p.gema(0,0,1.7,q['G'],1.1,r+1.9,.6)
    # ---- o aço: o corte é a única borda clara ----
    def aco_(fio,larg,marca=None):
        L=LineString(fio)
        def f(X,Z,D_,L_):
            d=shapely.distance(shapely.points(X.ravel(),Z.ravel()),L).reshape(X.shape);o=tom(B[1:],.34+.42*L_+.10*mancha(X,Z));e=d<larg;o[e]=tom(q['E'][1:],.30+.5*L_+.35*(1-d/larg))[e];e=d<1.1;o[e]=tom(q['L'],.5+.5*L_)[e];e=(d>larg)&(d<larg+1);o[e]=tom(B[:3],.3+0*L_)[e];ac=np.zeros(X.shape,bool)
            if marca:m=marca(-X*lado,Z,d)&(d>larg+1.6)&(D_>1.4);o[m]=hx(q['V'][0]);ac=m
            return o,ac
        return f
    pts=[(-19,31),(-29,20),(-34,4),(-33,-12),(-26,-27)]
    fio=cu(pts)
    if n==1:fio=[(x-(lado*1.9 if i in(9,22) else 0),y) for i,(x,y) in enumerate(fio)] # dentes de tanto uso
    if n==6: # a Lua de Sangue tem presas
        o=[]
        for i,(x,y) in enumerate(fio):o.append((x+lado*2.6*(i%5)/4*(3<i<len(fio)-3),y+(1.2*(i%5)/4)))
        fio=o
    if n==7:fio=[(x+lado*1.2*sin(pi*i/(len(fio)-1)),y) for i,(x,y) in enumerate(fio)]
    P=Polygon(fio+cu([(0,-9),(-10,-10),(-18,-16),(-26,-27)])[::-1]+cu([(-19,31),(-17,20),(-10,11),(0,9)])[::-1]).buffer(0)
    furo=Polygon(cu([(-14,9),(-21,5),(-23,-3),(-19,-10)],6)+cu([(-19,-10),(-17,-4),(-16.5,2),(-14,9)],6)).buffer(0)
    if n>2:P=P.difference(furo)
    def grava(X,Z,d):
        m=(np.abs(d-7.4)<.55)&(np.mod(np.floor(Z-Y),9)<6)
        if n>3: # estrelas de quatro pontas acima e abaixo do vazado
            for a,b_ in((-13.5*k,Y+14.5*k),(-20*k,Y-14*k)):u,v=np.abs(X-a),np.abs(Z-b_);m|=((u<.6)&(v<2.6))|((v<.6)&(u<2.6))
        return m
    p.placa(P,[(0,.12),(3.4,1.3),(8,2.5)],aco_(fio,4.4 if n<7 else 5,grava if n>1 else None))
    if n>4:p.placa(furo.buffer(1.7).difference(furo.buffer(.1)),[(0,2.2),(.8,3.1)],metal(M)) # o aro da meia-lua
    # ---- o bico de trás ----
    t=(1,1.05,1.15,1.25,1.35,1.45,1.5)[n-1];b1=cu([(0,6),(9*t,7.5*t),(17*t,12*t)],6);b2=cu([(17*t,12*t),(13*t,2),(7*t,-3),(0,-5)],6);p.placa(Polygon(b1+b2).buffer(0),[(0,.3),(2.4,1.8),(4.5,2.6)],aco_(b1,2.2))
    # ---- a luva de ferro e a lua ----
    p.placa(par([(0,Y-15*k),(3.6,Y-13*k),(5.4,Y-7*k),(5.4,Y+8*k),(3.4,Y+13*k),(0,Y+(16 if n<4 else 22)*k)]),[(0,2.4),(1.6,4.4)],metal(M,friso=B[1:4] if n>2 else None))
    f=q['fase'];R=3.6*k;p.placa(Polygon(_disco(R+1.7,20,0,Y)),[(0,3.4),(1.0,4.6)],metal(M))
    def lua(X,Z,D_,L_):
        a,b_=X/R,(Z-Y)/R;h=np.sqrt(np.maximum(0,1-b_*b_));ac=np.ones(X.shape,bool) if f==2 else (a>(1-2*f)*h) if f>0 else np.zeros(X.shape,bool);o=tom(q['G'][:2],.4+.3*L_);w=tom(q['G'][2:],.55+.35*L_);o[ac]=w[ac];return o,ac
    p.placa(Polygon(_disco(R,20,0,Y)),[(0,4.6),(R*.6,5.6)],lua)
    if f==2:p.gema(0,Y,R*.62,['08070c','121018','221e2c','3a3448','6a6280'],1.0,5.9,.7)
    if n>4:
        for s in(1,-1):p.placa([(lado*6,Y+s*4*k),(lado*13*k,Y+s*9*k),(lado*12*k,Y+s*6*k),(lado*6,Y+s*1.6*k)],[(0,2.4),(.8,3.4)],metal(M))
    return p
# ---------- quem é quem ----------
_dr=dict(guarda='chifres',ponta='folha',larga=1.45,comp=1.05,cabo_='escama',pomo_='garra',R=['3a0a10','741018','a81c22','d8483a','f8a878'],E=['16060a','2c0c12','4a141a','701c20'])
ARMA=dict({e:(katana,{}) for e in KAT},luz=(reta,dict(guarda='asas',ponta='lanca',larga=1.05)),terra=(reta,dict(guarda='raiz',ponta='laje',larga=1.35)),dragao=(reta,_dr),gelo=(glacial,{}),veneno=(presa,{}),sombra=(sombria,{}),caos=(caotica,{}),supremo=(vazia,{}),vazio=(foice,{}),wither=(tridente,{}),astral=(lanca,{}),
 lamina_brasas=(brasas,{}),lamina_primordial=(primordial,{}),lamina_partida=(partida,{}),oitava_lamina=(oitava,{}),juramento=(juramento,{}),quebra_eras=(eras,{}),foice_estelar=(estelar,{}),presa_hidra=(hidra,{}),lua_errante=(lunar,{}),lua_vitrine=(lunar,dict(lado=-1)),corroida=(corroida,{}),carrasco=(carrasco,{}),rustica=(lambda e,n=5,b=None,**k:foice('terra',1,None,True),{}))
for _a,_b in(('partida','lamina_partida'),('oitava','oitava_lamina'),('eras','quebra_eras')):ARMA[_a]=ARMA[_b] # como os monstros as chamam
NOME={'luz','terra','dragao'}
def faz(e,n=5,par=None):
    if e in('adaga','martelo','cajado','arco','escudo','kunai','guerra','maca','ceifa','orbita','vendaval'):return globals()[e](par,n)
    if e.startswith('bainha_'):return bainha(e[7:],n,par)
    f,k=ARMA[e]
    if e=='supremo' and par:return trindade()
    return f(e,n,par,**k)
def trindade():
    """a Espada do Vazio com as três katanas dentro: fogo, vento e sangue enrolados na lâmina"""
    p=vazia('supremo',5)
    for k,e in enumerate(('fogo','vento','sangue')):R=V.EL[e]['R'];v=[hx(x) for x in V.EL[e]['V']];p.tubo([(11.2*(1-.45*i/39)*cos(a),y,4.2*sin(a)) for i,y in enumerate(np.linspace(40,118,40)) for a in(i*.30+k*2*pi/3,)],lambda t:1.05*(1-t)**.5+.05,[R[2],R[3],v[0],v[1]],5,brilha=True)
    return p
# ---------- para o jogo ----------
LONGAS=('vazio','wither','astral','foice_estelar','carrasco','rustica');RETOS=('arco','vendaval','escudo','orbita');SOLTO=CORDAO=True
def guarda_em(e):
    """onde o cabo acaba e a guarda começa; None para quem não tem guarda"""
    return 26.6 if e in KAT else {'sombra':23,'partida':23,'lamina_partida':23,'caos':23.4,'supremo':22,'adaga':17.8,'kunai':21.8,'lamina_brasas':18.2,'oitava_lamina':19.6,'juramento':21.6,'quebra_eras':18.4,'eras':18.4,'presa_hidra':16.4}.get(e,24)
ENCORPA=False # nas armas do jogador, o cabo é mais comprido e mais grosso; nas dos monstros, empunha.py cuida disso
_HASTES=('vazio','wither','astral','foice_estelar','lua_errante','lua_vitrine','martelo','cajado','guerra','maca','ceifa')
def encorpa(q,e):
    """estica o cabo para baixo, com a guarda parada, e engrossa; o pomo acompanha sem se deformar"""
    if e in RETOS:return q
    sv=lambda a,b,x:(lambda t:t*t*(3-2*t))(np.clip((x-a)/(b-a),0,1));q=q.copy();x,y,z=(q[...,i].copy() for i in range(3));r=np.hypot(x,z)
    if e in _HASTES:k=1+.28*(1-sv(3.0,4.6,r))*(1-sv(50,62,y));q[...,0]=x*k;q[...,2]=z*k;return q
    yg=guarda_em(e);yp=2. if e in KAT else 3.5;L,R=1.34,1.30
    w=(1-sv(yg-2.2,yg+1.,y))*(1-sv(3.8,6.2,r)*sv(yp+3,yp+8,y));cabo_=np.where(y>yp,yg+(y-yg)*L,yg+(yp-yg)*L+(y-yp)*R)
    q[...,0]=x*(1+(R-1)*w);q[...,2]=z*(1+(R-1)*w);q[...,1]=y*(1-w)+cabo_*w;return q
_pr={}
def pronta(e,n=5,par=None):
    k=(e,n,par,ENCORPA)
    if k not in _pr:
        v=faz(e,n,par).pronto();_pr[k]=(encorpa(v[0],e),*v[1:]) if ENCORPA and not e.startswith('bainha_') else v
    return _pr[k]
def no_jogo(e,n=5,par=None):
    """na diagonal do item (arcos e escudos de pé): quads, textura e quantos quads acendem (são os primeiros)"""
    q,uv,m,im,ac=pronta(e,n,par);t=.205 if e in LONGAS else .2;r=2**.5
    if e in RETOS:v=np.concatenate([q*t,uv],-1)
    else:x,y,z=q[...,0]*t,q[...,1]*t+.6,q[...,2]*t+8;v=np.stack([(y+x)/r,(y-x)/r,z,uv[...,0],uv[...,1]],-1);m=np.stack([(m[:,1]+m[:,0])/r,(m[:,1]-m[:,0])/r,m[:,2]],-1)
    from PIL import Image
    return np.concatenate([v.reshape(len(v),20),m],1).tolist(),Image.fromarray(im).convert('RGBA'),ac
_ic={}
def icone(e,n=5,par=None,brilhos=0,semente=0,rola=None,tam=64):
    """o ícone sai do próprio modelo, com contorno escuro e pixels inteiros"""
    import random;from PIL import Image
    rola=(0 if e=='escudo' else -45) if rola is None else rola;k=(e,n,par,rola,tam)
    if k not in _ic:
        P=pronta(e,n,par)
        if e in('arco','vendaval'): # no jogo a corda é à parte; no ícone ela aparece esticada
            p=faz(e,n,par);x,h=(20,47) if e=='vendaval' else (6.8,44 if n==1 else 49);p.tubo([(x,-h,0),(x,h,0)],.75,None,4,1,lambda g,v,k,S:np.broadcast_to(hx('e8e0c8'),(*v.shape,3)).copy());P=p.pronto()
        o=np.asarray(desenha(P,(tam,tam),rola=rola,ss=6)).copy();ch=o[...,3]>96;o[...,3]=ch*255;o[~ch]=0;o[...,:3]=np.clip((o[...,:3].astype(float)-128)*1.10+136,0,255)*ch[...,None];w=o.copy();G_=np.pad(ch,1)
        for dj,di in((0,1),(0,-1),(1,0),(-1,0)):
            viz=np.roll(o,(-dj,-di),(0,1));f=~ch&G_[1+dj:1+dj+tam,1+di:1+di+tam]&(w[...,3]==0);w[f]=np.concatenate([(viz[f][:,:3]*.24).astype('uint8'),np.full((f.sum(),1),255,'uint8')],1)
        _ic[k]=w
    o=_ic[k].copy();r=random.Random(semente);h=t=0
    while h<brilhos and t<400:
        t+=1;x,y=r.randrange(3,tam-3),r.randrange(3,tam-3)
        if o[y-2:y+3,x-2:x+3,3].any():continue
        h+=1
        for di,dj in((1,0),(-1,0),(0,1),(0,-1)):o[y+dj,x+di]=(255,226,140,255)
        o[y,x]=(255,250,215,255)
    return Image.fromarray(o)
