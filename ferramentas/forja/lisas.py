# 6.6: as espadas novas, realistas e em camadas, no lugar das de cubinhos. Quatro oficinas: katana, espada real, élfica e arcana, mais as armas de cabo longo.
# Cada elemento tem o seu desenho; o nível põe metal, joia, luz e enfeites; a fusão mistura a cor, a marca e a joia do segundo elemento.
import modelos as V
from oficina import *
from PIL import Image
ACO=['2a303c','566072','8e9ab0','c6d0e0','fbfdff'];NEGRO=['0d0f16','1f2430','3a4252','687286','aeb8cc'];CLARO=['8b95a6','aab4c4','c4ccd8','dfe5ee','ffffff'];BR=hx('ffffff')
OSSO=['5a4838','8c7658','c0a880','e4d4b0','fffaea'];OURO=['4a280c','8e5a1a','c98f2c','f0c858','fff4bc']
TAM=(.80,.86,.92,.96,1.) # o comprimento cresce com o nível
def cores(e,n,b=None,**k):
    d=V.EL[e];B=V.EL[b] if b else d;R=k.get('R',d['R']);RB=B['R'] if b else R;v=k.get('V',B['V']);G=k.get('G',B['G']);forca=(.06,.10,.14,.17,.18)[n-1]
    c=dict(R=R,B=mistura(ACO,R,forca+k.get('tinta',0)),E=mistura(NEGRO,R,k.get('dorso',.20+.05*n)),V=[hx(x) for x in v],G=G,M=k.get('M',V.metal(e,n)),C=d['C'][0],F=B['C'][1],n=n,e=e,b=b,marca=b or e)
    if 'corpo' in k:c['B']=mistura(NEGRO,R,k['corpo']*(.55+.09*n));c['E']=mistura(['06060a','12121a','20222e','363a4a','565c70'],R,.35)
    c['L']=mistura(CLARO,R,k.get('fioR',.05+.025*n));c['H']=mistura(RB[1:]+[v[0]],[v[0]]*5,.25);c['RB']=RB
    if n==1:c['V']=[rampa(c['B'],.95)]*2 # sem luz ainda: só a marca no aço
    def tinge(cor,t,x=0):
        """perto do cabo a lâmina puxa para o elemento; na fusão, a cor do segundo sobe até a ponta em ondas"""
        k_=(.05*n)*max(0,1-t*2.6);cor=cor*(1-k_)+rampa(R,.72)*k_
        if b:w=min(1,max(0,(t-.22)/.6+.16*sin(t*31+x*1.3)))*.45;cor=cor*(1-w)+(rampa(RB,.45+.4*min(1,cor.mean()/235)))*w
        return cor
    c['tinge']=tinge;return c
TS=lambda n,p=.86:np.concatenate([np.linspace(0,p,n,endpoint=False),p+(1-p)*(1-(1-np.linspace(0,1,9))**1.6)])
def reflexo(t,f=0):return .10*sin(t*9+f)+.05*sin(t*23+f*2)
def onda(e,t):
    k=t*15
    if e in('fogo','dragao'):f=k%1;return (1.25*(f/.72) if f<.72 else 1.25*(1-(f-.72)/.28))*(1 if int(k)%2 else .6)-.3
    if e=='raio':f=(k*1.1)%1;return (f*2 if f<.5 else 2-f*2)*1.5-.75
    if e in('gelo','luz','astral','supremo'):return .65 if (k*.9)%1<.5 else -.35
    if e in('terra','wither'):return .5*((int(k*1.3)*7)%5/2-1)
    if e=='sangue':f=(k*.8)%1;return 1.0*max(0,1-abs(f-.5)*5)-.25
    if e=='caos':return .5*sin(k*2.1)+.6*(((int(k*1.7)*5)%4)/2-.75)
    return .75*sin(k*2.6)+.25*sin(k*5.7+1)
def ponto(cen,t,u):
    x,y=cen(t);a,b=cen(t+1e-3);d=np.array([a-x,b-y]);d/=np.linalg.norm(d);return (x+d[1]*u,y-d[0]*u)
def cabo(p,y0,y1,C,F,r=1.55,chato=1.25,passo=4.2,centro=lambda y:0,cruzado=False,grosso=.36):
    n=max(6,int((y1-y0)/2.2));ys=np.linspace(y0,y1,n);forma=lambda t:r*(1+.10*sin(pi*t))
    if cruzado: # pele de arraia por baixo, fita trançada por cima, deixando losangos
        p.tubo([(centro(y),y,0) for y in ys],lambda t:forma(t)*.93,mistura(['4a4438','8a8270','bcb49e','dcd6c2','f6f2e4'],C,.12),10,chato,mat='same')
        fita=mistura(C,F,.22)
        for s in(1,-1):
            N=round((y1-y0)/5.2);m=N*12;P=[]
            for i in range(m+1):
                a=s*2*pi*i/12+(0 if s>0 else pi);y=y0+.7+(y1-y0-1.4)*i/m;R=forma(i/m)*(1.03+.05*(sin(a*1.0)**2 if s>0 else cos(a)**2));P.append((R*cos(a),y,R*chato*sin(a)))
            P=np.array(P)
            for i in range(m): # fita chata: dois panos com uma dobra no meio
                T=P[i+1]-P[i];nor=np.array([P[i][0],0,P[i][2]/chato**2]);nor/=np.linalg.norm(nor);nr=np.array([P[i+1][0],0,P[i+1][2]/chato**2]);nr/=np.linalg.norm(nr);la=np.array([0,.95,0])
                for g,(u,v) in enumerate(((-1,0),(0,1))):
                    e=lambda q,nn,f:q+la*f+nn*(.20 if f==0 else .02);p.face(e(P[i],nor,u),e(P[i],nor,v),e(P[i+1],nr,v),e(P[i+1],nr,u),fita,.10 if g else -.04,nor,None,'fita')
    else:
        p.tubo([(centro(y),y,0) for y in ys],forma,C,10,chato,mat='couro')
        m=max(12,int((y1-y0)/passo*8));cam=[]
        for i in range(m+1):a=2*pi*i/8;y=y0+.5+(y1-y0-1)*i/m;R=forma(i/m)*1.03;cam.append((centro(y)+R*cos(a),y,R*chato*sin(a)))
        if grosso>.05:p.tubo(cam,grosso,F,4,mais=.05)
def pena(p,cam,raio,r,chato=.42,lados=5,mais=0):p.tubo(cam,raio,r,lados,chato,mais)
def folha(p,cam,k,g,s,cor,tam=1,h0=.12):
    T=(cam[k+1]-cam[k-1])[:2];T=T/np.linalg.norm(T);a=radians(g*s);d=np.array([T[0]*cos(a)-T[1]*sin(a),T[0]*sin(a)+T[1]*cos(a)]);n=np.array([-d[1],d[0]]);b=cam[k][:2];h=cam[k][2]
    q=[b,b+d*1.2*tam+n*.62*tam,b+d*3.0*tam,b+d*1.2*tam-n*.62*tam]
    for z in(h0,-h0):p.quad(*[np.array([*v,h+z*(1+3*(i in(1,3)))]) for i,v in enumerate(q)],cor)
SOLTO=CORDAO=True # o cordão das katanas é solto: no jogo quem o desenha é cliente/Fisica.java
def solto(p,c,q):
    """no nível 5, fagulhas do elemento em volta da lâmina"""
    return # realista: nada solto no ar
    e=c['marca']
    for i,(x,y) in enumerate(q[:{4:2,5:4}.get(c['n'],0)]):
        t=(1,.75,.85,.6)[i]
        if e in('raio',):p.tubo([(x-.5,y-2*t,0),(x+.5,y-.4*t,0),(x-.4,y+.3*t,0),(x+.5,y+2*t,0)],lambda k:.22,None,3,cor=c['V'][i%2])
        elif e in('agua','sangue','veneno'):p.torno([(y-1.2*t,.05),(y-.6*t,.55*t),(y,.5*t),(y+1.7*t,.02)],c['H'],6,x0=x,mais=.12)
        else:p.cristal((x,y-1.5*t,0),(x+(.5 if e in('fogo','dragao','sombra') else 0),y+2*t,0),.55*t,c['G'],4,.4)
def anel_solto(p,y,r,inc,c,abre=2,cor=None,grosso=.24):
    A=np.linspace(0,2*pi,29);cam=[(r*cos(a),y+inc*r*cos(a),r*sin(a)) for a in A];p.tubo(cam[abre:29-abre] if abre else cam,grosso,c['M'],4,mais=.12,cor=cor)
    if abre:a=A[0];p.cristal((r*cos(a),y+inc*r*cos(a)-1.4,r*sin(a)),(r*cos(a),y+inc*r*cos(a)+1.4,r*sin(a)),.6,c['G'],4,.5)
# ---------- 1. katana ----------
def tsuba(e,a,n):
    k=a/(2*pi)
    if n<3:return 5.0
    if e=='fogo':f=(k*6)%1;return 4.9+1.7*(f/.7 if f<.7 else (1-f)/.3)
    if e=='raio':f=(k*8)%1;return 4.6+2.3*abs(1-2*f)**1.6
    if e=='agua':return 5.4+.75*sin(6*a)
    if e=='vento':f=(k*4)%1;return 4.5+2.2*f**1.7
    return 4.7+1.9*abs(cos(2.5*a))**2.2 # sangue: cinco pétalas
def katana(e,n,b=None,comp=1.,**kw):
    p=Peca();c=cores(e,n,b,dorso=.05+.045*n,tintaB=1,**kw);m_=c['marca'];Y0,L=31,98*TAM[n-1]*comp;cen=lambda t:(-6.2*TAM[n-1]*t*t+.4*t,Y0+L*t);lar=lambda t:2.45-.55*t
    ha=lambda t:.42+(.10 if n==1 else .17)*onda(m_,t)*min(1,t*12)*min(1,(1-t)*9)
    def perfil(t):
        w=lar(t);k=0 if t<.93 else ((t-.93)/.07);e_=.95-.25*t;fio=w-w*2*k**1.7;h=ha(t);z=lambda u,v:v*(1-k**3) if u<fio-1e-6 else 0
        return [(min(u,fio),z(u,v)) for u,v in [(-w,.62*e_),(-w*.38,e_),(w*h-1.75,.86*e_),(w*h-.65,.70*e_),(w*h-.12,.62*e_),(w*h+.14,.56*e_),(w,0)]]
    g=(0,.5,.75,1,1)[n-1]
    def cor(i,t):
        r=reflexo(t,i);T_=c['tinge'];B=lambda k:rampa(c['B'],k)
        return (T_(rampa(c['E'],.50+r),t),T_(B(.50+r),t,1),T_(B(.46+r),t,2)*(1-.45*g)+rampa(c['H'],.25)*.45*g,B(.6)*(1-.85*g)+rampa(c['H'],.55)*.85*g,c['V'][1],rampa(c['L'],.95+r*.5))[i]
    p.lamina(TS(50,.90),cen,perfil,cor,lambda t:rampa(c['E'],.75+reflexo(t)),(0,1,2),(2,3,4,5),hx(c['R'][2]),.08+.016*n)
    if n>1:p.faixa([ponto(cen,t,-lar(t)*.70) for t in np.linspace(.03,.62,14)],lambda t:.24*min(1,(1-t)*8),rampa(c['E'],.06),.90)
    if n>3: # três sinais acesos perto da guarda
        for k in range(3 if n<5 else 5):x,y=ponto(cen,.075+k*.05,-.35);p.faixa([(x-.42,y-1.1),(x+.30,y),(x-.42,y+1.1)] if k%2 else [(x+.05,y-1.2),(x+.05,y+1.2)],.17,c['V'][k%2],1.02)
    p.torno([(29.5,2.1),(30.2,2.65),(32.0,2.6),(32.2,2.45),(34.8,2.4),(35.3,2.0)],c['M'],10,chato=.46)
    for y,r,k in((29.35,2.9,.10),(27.85,2.9,-.05)):p.torno([(y,r),(y+.22,r)],c['M'],14,chato=.80,mais=k) # arruelas
    N=40;A=np.linspace(0,2*pi,N,endpoint=False);R=[tsuba(e,a,n) for a in A];p.chapa([(r*cos(a),r*.88*sin(a)) for r,a in zip(R,A)],(0,0),.60,c['M'],.4,plano='xz',y0=28.7)
    if n>1:p.torno([(28.0,3.5),(29.45,3.5)],c['E'],10,chato=.86)
    if n>2:
        for k in range(6):a=2*pi*k/6+.3;p.tubo([(4.15*cos(a),y,3.6*sin(a)) for y in(27.75,29.65)],.42,None,5,cor=c['V'][0])
    p.torno([(25.6,1.9),(25.9,2.15),(27.4,2.2),(27.8,2.0)],c['M'],12,chato=1.05);cabo(p,1,26.4,c['C'],c['F'],1.5,1.3,7.0,cruzado=n>1,grosso=.42);p.torno([(-1.5,.9),(-1.1,1.7),(-.4,2.0),(1.2,2.05),(1.4,1.85),(1.9,1.9),(2.2,1.65)],c['M'],12,chato=1.2)
    if n>2:p.gema(0,14,1.1,c['G'],1.6,1.75,.7)
    for k,(x,l) in enumerate(((-.5,9),(.45,11))[:max(0,n-2) if CORDAO else 0]):
        p.tubo(bez((0,-.9,0),(x*3,-3-k,1),(x*5,-5,.4),(x*4,-l,.2),n=8),lambda t:.30,c['F'],3);p.tubo([(x*4,-l,.2),(x*4,-l-.8,.2),(x*4,-l-3.6,.2)],lambda t:(.45,.75,.5)[round(t*2)],c['RB'],5,mais=.15)
    solto(p,c,[(-10,Y0+L*.62),(5.5,Y0+L*.52),(-7.5,Y0+L*.34),(3.5,Y0+L*.80)]);return p
# ---------- 2. espada real ----------
RU=(((0,1),(0,-1)),((-.5,.9),(.5,.2),(-.5,-.3)),((0,1),(0,-1),(.5,-.3)),((-.5,1),(.5,-.1),(-.5,-1)),((.5,.9),(0,.2),(0,-1)),((0,1),(-.5,.2),(0,-.5),(.5,.2),(0,1)))
def real(e,n,b=None,comp=1.,larga=1.,ondula=0,guarda='real',sulco='runas',nomeR='',fio=None,aba=.62,veias=(),**kw):
    p=Peca();c=cores(e,n,b,**kw);m_=c['marca'];Y0,L=32,98*TAM[n-1]*comp;cen=lambda t:(0,Y0+L*t);fl=ondula*(0,.4,.8,1,1)[n-1]
    base=lambda t:larga*((2.75-.75*t) if t<.9 else 2.075*(1-((t-.9)/.1)**1.5));lar=lambda t:base(t)+(fl*sin(t*44)*min(1,t*10)*min(1,(1-t)*6) if fl else 0)
    F_=.58 if n>1 else .40
    def perfil(t):
        w=max(lar(t),0);z=(1.02-.25*t)*(1+.35*(larga-1));f=min(1,max(0,(F_-t)*14));z*=min(1,w/1.2);a,b_=(min(w*.62,1.55*larga) if aba==.62 else w*aba),(.34+.32*(f>0))*(1+.5*(larga-1));b_=min(b_,a*.7)
        return [(-w,0),(-a,z*.86),(-b_,z),(0,z*(1.06 if f<=0 else 1-.5*f)),(b_,z),(a,z*.86),(w,0)]
    fi=[hx(x) for x in fio] if fio else None
    def cor(i,t):
        r=reflexo(t,i*.7);T_=c['tinge']
        if i in(2,3) and t<F_:return rampa(c['E'],.20 if i==2 else .40)
        if fi and i in(0,5):return fi[0 if i==0 else 1]*(.94+r*.4)
        return (rampa(c['L'],.95+r),T_(rampa(c['B'],.72+r),t),T_(rampa(c['B'],.86+r),t,1),T_(rampa(c['B'],.52+r),t,2),T_(rampa(c['B'],.45+r),t,3),T_(rampa(c['L'],.45+r),t))[i]
    p.lamina(TS(80 if fl else 40),cen,perfil,cor,None,(1,2,3,4),(),hx(c['R'][1]),.07+.02*n);y1=Y0+L*F_
    if n>1 and sulco=='runas':
        N=int((y1-39)/4.4);h=len(nomeR or m_)
        for k in range(N):
            y=39+k*4.4
            for a,d in zip(RU[(k*5+h*3)%6],RU[(k*5+h*3)%6][1:]):p.faixa([(a[0]*.75*larga,y+a[1]*1.35),(d[0]*.75*larga,y+d[1]*1.35)],.17*larga,c['V'][k%2],1.0*(1+.35*(larga-1)))
    if n>1 and sulco=='raiz': # uma raiz viva sobe pelo sulco
        T=np.linspace(37,y1-3,34);p.faixa([(.42*sin(y*.42),y) for y in T],lambda k:.24*(1-.6*k),lambda k:c['V'][0]*(1-k)+c['V'][1]*k,1.0)
        for k,y in enumerate(np.arange(41,y1-6,5.2)):s=1 if k%2 else -1;p.faixa([(.3*s,y),(1.1*s*larga,y+1.5),(1.75*s*larga,y+3.6)],lambda q:.34*sin(pi*min(1,q*.9+.1))+.03,c['V'][1],.98)
    if n>1 and sulco=='chama':
        T=np.linspace(37,y1-2,40);p.faixa([(.38*sin(y*.55),y) for y in T],lambda k:(.44+.14*sin(k*40))*(1-.85*k),lambda k:c['V'][0]*(1-k)+c['V'][1]*k,1.0*(1+.35*(larga-1)))
    for cam in veias: # ouro nas emendas
        cam=[(t0+(t1-t0)*q,(u0+(u1-u0)*q)*.93) for (t0,u0),(t1,u1) in zip(cam,cam[1:]) for q in(0,.34,.67)]+[(cam[-1][0],cam[-1][1]*.93)];p.faixa([ponto(cen,t,u*lar(t)) for t,u in cam],lambda q:.20-.06*q,hx('ffcf4a'),lambda x,y:1.02*max(0,1-abs(x)/2.9)**.55+.09)
    M=c['M']
    for s in(1,-1):
        if guarda=='asas' and n>1: # penas de luz que se abrem para cima
            P_=[((1.5,28.4),(8,26.6),(15.5,30),(18.5,40)),((1.5,29.6),(7,28.8),(12.4,32.6),(14.4,42.4)),((1.5,30.6),(5.4,30.8),(9.4,34.8),(10.6,43.4)),((1.6,31.4),(4.2,32.6),(6.4,36),(7,42.6))][:n-1]
            for i,q in enumerate(P_):pena(p,bez(*[(x*s,y,(.5-i*.3)*0) for x,y in q],n=11),lambda t:1.55*sin(pi*min(1,.28+t*.72))**.8*(1-.0*t)+.03,mistura(CLARO,M,.10) if i%2 else M,.5,6,.05)
            continue
        if guarda=='tronco':
            q=np.array([(1.4*s,29.8,0),(5*s,29.2,0),(10*s,29.6,0),(13.2*s,31.0,0)]);p.tubo(q,lambda t:1.45+.25*t,M,7,.9)
            if n>1:p.torno([(28.6,1.0),(29.4,2.0),(32.4,2.2),(33.4,1.2)],M,7,x0=13.4*s,mais=.05);p.gema(13.4*s,31,.95,c['G'],1.2,2.0,.7) if n>2 else None
            if n>2:
                T=np.linspace(0,1,22);p.tubo([(1.8*s+11*s*t,29.5+1.4*t+1.75*sin(t*11),1.6*cos(t*11)) for t in T],.32,c['H'],4,mais=.1)
            if n>3:cam=bez((13.4*s,33.2,0),(13.8*s,36,0),(11.6*s,38,0),(12.4*s,41,0),n=12);p.tubo(cam,lambda t:.55*(1-t)+.08,M,5);[folha(p,cam,k,g,1,rampa(c['H'],.7),.9) for k,g in((4,60),(7,-60),(10,50))]
            continue
        if guarda=='chifres':
            O_=OSSO if n>2 else M;q=bez((0,28.6,0),(6*s,26.4,0),(13*s,28,0),(14.6*s,35.4,0),(11.4*s,41.5,0),n=18);p.tubo(q,lambda t:1.85*(1-t)**.75+.04,O_,8,.9,mat='osso' if n>2 else 'metal')
            if n>1:p.tubo(bez((1*s,30.4,0),(5.6*s,30.6,0),(7.6*s,34.4,0),(5.6*s,40.4,0),n=12),lambda t:1.15*(1-t)**.8+.04,M,6,.9)
            if n>3:p.tubo(bez((2*s,27.4,0),(6*s,25,0),(8.6*s,21.4,0),(7.4*s,17.2,0),n=12),lambda t:1.0*(1-t)**.8+.04,M,6,.9)
            for i in((5,8,11) if n>2 else ()):T=q[i+1]-q[i];p.tubo([q[i]-T*.3,q[i]+T*.3],1.85*(1-i/17)**.75+.16,M,7,.95,mais=.1)
            continue
        if guarda=='laje':
            p.chapa([(1.5*s,33.4),(12.6*s,35.6),(16.4*s,32.6),(15.2*s,27.4),(10*s,26),(1.5*s,26.2)],(8*s,30.4),2.0,mistura(NEGRO,c['R'],.7),.7);p.chapa([(12.8*s,36.8),(17.4*s,33),(16*s,26),(12.8*s,25.2)],(14.6*s,31),2.5,M,.7);p.gema(14.6*s,31,1.1,['0a4a5a','1c9ab0','6fe8ff','d0fbff','ffffff'],1.4,2.5,.6)
            continue
        q=bez((0,29.6,0),(5*s,28.0,0),(10*s,28.2,0),(13.4*s,32.6,0),n=13);p.tubo(q,lambda t:1.25-.62*t,M,7,.85);p.torno([(31.8,.6),(32.4,1.15),(33.3,1.35),(34.2,1.1),(35.0,.35)],M,7,x0=13.45*s)
        if n>2:p.gema(13.45*s,33.3,.62,c['G'],1.1,1.15,.7)
        if n>1:p.tubo(bez((2.4*s,31,0),(4.5*s,31.6,0),(5.4*s,33.6,0),(3.8*s,35.4,0),(3.2*s,33.6,0),n=11),lambda t:.62-.4*t,M,5)
        if guarda=='abraco':
            cam=bez((1.4*s,28,0),(5.4*s,30,0),(6.4*s,37,.4),(3.4*s,45,.4),n=14);p.tubo(cam,lambda t:.9*(1-t)+.06,M,6);cam=bez((2*s,27.6,0),(6*s,24.6,0),(10*s,24.4,0),(13*s,27,0),n=10);p.tubo(cam,lambda t:.75*(1-t)+.06,['1e4848','3e8478','62b8a0','a0e8d0','e8fff4'],6);[folha(p,cam,k,-55,s,hx('a0e8d0'),1.1) for k in(4,7)]
    a=np.linspace(0,2*pi,8,endpoint=False);p.chapa([(3.7*larga**.5*sin(t)*(1 if i%2 else .92),30.2+(5.2 if i==0 else 4.2)*cos(t)) for i,t in enumerate(a)],(0,30.2),1.05*larga**.5,c['E'],.4,.12);p.chapa([(3.1*larga**.5*sin(t)*(1 if i%2 else .92),30.2+(4.6 if i==0 else 3.6)*cos(t)) for i,t in enumerate(a)],(0,30.2),1.55*larga**.5,M,.5)
    if n>1:p.gema(0,30.2,1.65,c['G'],1.25,1.5*larga**.5,1.0)
    if guarda=='chifres' and n>2:p.faixa([(0,32.0),(0,28.4)],lambda t:.42*sin(pi*min(.98,max(.02,t))),hx('0a0810'),1.5*larga**.5+.93,1)
    cabo(p,6.5,26.6,c['C'],c['F'],1.45,1.1,3.3,grosso=.26);p.torno([(24.9,1.65),(25.2,1.95),(25.9,1.95),(26.1,1.75),(26.8,2.2)],M,12);p.torno([(5.2,1.9),(5.7,2.05),(6.2,1.9),(6.4,1.65),(6.9,1.75),(7.2,1.6)],M,12)
    if n>2:p.torno([(15.8,1.75),(16.5,2.1),(17.3,1.75)],M,8,chato=1.1)
    if guarda=='chifres' and n>1:p.tubo(bez((0,6,0),(-1.4,2.4,0),(-2.4,-2.4,0),(2.8,-4.2,0),n=11),lambda t:1.8*(1-t)**.8+.03,OSSO if n>2 else M,8,mat='osso' if n>2 else 'metal')
    else:
        T=np.linspace(0,2*pi,18,endpoint=False);p.chapa([(3.4*cos(t),2.2+3.4*sin(t)) for t in T],(0,2.2),.95,M,.5);p.chapa([(2.6*cos(t),2.2+2.6*sin(t)) for t in T],(0,2.2),1.2,c['E'],.3,.10);p.torno([(-2.6,.4),(-1.9,.9),(-1.2,.8)],M,6)
        if n>2:p.gema(0,2.2,1.7,c['G'],1,1.2,.9)
    if guarda=='asas' and n>4:anel_solto(p,Y0+20,6.4,.12,c,0,hx('ffe28a'),.30)
    solto(p,c,[(-7.6*larga,Y0+L*.60),(7.8*larga,Y0+L*.48),(-7*larga,Y0+L*.36),(6.6*larga,Y0+L*.76)]);return p
# ---------- 3. élfica ----------
def elfica(e,n,b=None,comp=1.,ramo='folhas',**kw):
    p=Peca();c=cores(e,n,b,**kw);K=TAM[n-1]*comp;Y0,L=30,102*K;cen=lambda t:((3.4*sin(pi*(t*1.12-.06))*t-5.4*t*t)*K,Y0+L*t);M=c['M']
    def lar(t):
        x=1.60+1.55*exp(-((t-.60)/.20)**2)+.15*t;return x if t<.68 else x*max(0,1-((t-.68)/.32)**2.1)
    def perfil(t):w=lar(t);z=min(.95,w*.62)*(1-.2*t);return [(-w,0),(-w*.58,z*.62),(0,z),(w*.58,z*.62),(w,0)]
    def cor(i,t):r=reflexo(t,i);T_=c['tinge'];return (rampa(c['L'],1+r),T_(rampa(c['B'],.80+r),t),T_(rampa(c['B'],.52+r),t,1),T_(rampa(c['L'],.42+r),t,2))[i]
    p.lamina(TS(46),cen,perfil,cor,None,(1,2),(),hx(c['R'][1]),.07+.016*n);pt=lambda t,u:ponto(cen,t,u)
    if n>1:
        fim=(0,.42,.55,.66,.72)[n-1]
        if ramo=='gelo': # ramo de geada: galhos retos, a 60 graus
            p.faixa([pt(t,0) for t in np.linspace(.08,fim,20)],lambda k:.17*(1-.5*k),c['V'][0],1.0)
            for k,t in enumerate(np.linspace(.12,fim-.03,4+n*2)):
                for s in(1,-1):
                    a=pt(t,0);d=pt(t+.030,.66*lar(t)*s);p.faixa([a,d],.13,c['V'][1],1.0);m=pt(t+.018,.36*lar(t)*s)
                    if n>3:p.faixa([m,pt(t+.033,.30*lar(t)*s)],.10,c['V'][1],1.0)
        else:
            T=np.linspace(.09,fim,46);p.faixa([pt(t,.34*lar(t)*sin(t*46)) for t in T],lambda k:.20*(1-.6*k),lambda k:c['V'][0]*(1-k)+c['V'][1]*k,1.0)
            for k,t in enumerate(np.linspace(.14,fim-.05,2+n)):s=1 if sin(t*46+1.2)>0 else -1;a,d=pt(t,.1*s),pt(t+.022,.62*lar(t)*s);p.faixa([a,(a[0]*.45+d[0]*.55,a[1]*.5+d[1]*.5),d],lambda k:.34*sin(pi*min(1,k*.9+.1))+.02,c['V'][1],.97)
    for s in(1,-1):
        p.tubo(bez((0,24,0),(4.5*s,25,0),(9.5*s,27.5,0),(9*s,34,0),(5.6*s,36,0),(4.6*s,32.4,0),n=17),lambda t:1.15*(1-t)+.25,M,6)
        sobe=bez((1.0*s,27,0),(4.4*s,31,0),(2.0*s,37,1.1),(2.9*s,43,.6),(1.5*s,50,0),n=24);fora=bez((5.6*s,26.2,0),(10*s,25.4,0),(13.6*s,27.6,0),(14.6*s,32.4,0),n=24)
        if n>1:p.tubo(fora[::2],lambda t:.78*(1-t)+.06,M,5)
        if n>2:p.tubo(sobe[::2],lambda t:.72*(1-t)+.08,M,5)
        F_=[(fora,7,-75),(fora,14,60),(fora,19,-55),(sobe,11,-38),(sobe,16,-34)][:(0,2,3,5,5)[n-1]]
        for i,(cam,k,g) in enumerate(F_):
            if ramo=='gelo':
                T=(cam[k+1]-cam[k-1])[:2];T/=np.linalg.norm(T);a=radians(g*s);d=np.array([T[0]*cos(a)-T[1]*sin(a),T[0]*sin(a)+T[1]*cos(a)]);q=cam[k];p.cristal(q-np.array([*d*.4,0]),q+np.array([*d*(3.6 if i<3 else 3),0]),.62,c['RB'],5,.4)
            else:folha(p,cam,k,g,s,rampa(c['H'],.6 if i%2 else .8))
        if ramo=='espinho' and n>2:
            for k in(5,10,16):T=(fora[k+1]-fora[k-1])[:2];T/=np.linalg.norm(T);p.tubo([fora[k],fora[k]+np.array([T[1]*s,-T[0]*s,0])*2.0+np.array([*T*.8,0])],lambda t:.42*(1-t)+.03,M,4)
    if n>1:p.gema(0,28.2,1.55,c['G'],1.55,.9,1.1)
    p.torno([(25.6,1.0),(28.2,2.05),(31.2,1.2),(32.4,.6)],M,8,chato=.62);cc=lambda y:-1.1*sin((y-2)/24*pi);cabo(p,2,25.8,c['C'],c['F'],1.25,1.15,9,centro=cc,grosso=.34)
    p.tubo(bez((cc(3),3,0),(-1.6,.5,0),(.4,-2.5,0),(2.6,-2.0,0),(2.4,1.2,0),n=12),lambda t:1.35*(1-t)+.18,M,6)
    if n>2:p.gema(.9,-.6,.8,c['G'],1.2,.4,1)
    solto(p,c,[(-8.5,Y0+L*.58),(7.6,Y0+L*.44),(-7.4,Y0+L*.34),(5.4,Y0+L*.74)]);return p
# ---------- 4. arcana ----------
def arcana(e,n,b=None,comp=1.,larga=1.,guarda='estrela',par=None,**kw):
    p=Peca();c=cores(e,n,b,**kw);K=TAM[n-1]*comp;Y0,YF=36,36+94*K;M=c['M'];L=YF-Y0;q=larga
    lar=lambda t:q*((3.1-.5*t) if t<.80 else 2.7*(1-((t-.80)/.20)**1.25));vao=lambda t:q*.95*(1 if t<.70 else max(0,1-((t-.70)/.10)))*(1 if n>1 else .5)
    for s in(1,-1):
        # par: a rampa de cada metade, quando as duas não são do mesmo aço
        P_=par[(1+s)//2] if par else None;Lm=mistura(CLARO,P_,.55) if P_ else c['L'];Em=mistura(NEGRO,P_,.6) if P_ else c['E']
        def perfil(t,s=s):
            w=lar(t);v=vao(t);z=(.95-.3*t)*(1+.3*(q-1));m=v+(w-v)*.42;u=[(v,z*.55*(1 if v>0 else 1.5)),(m,z*(1 if w>.8 else w/.8)),(w,0)];u=[(a*s,h) for a,h in u];return u if s>0 else u[::-1]
        def cor(i,t,s=s):r=reflexo(t,i+s);k=i if s>0 else 1-i;return c['tinge'](rampa(Em,.42+r+.14*(s<0)),t,k) if k==0 else c['tinge'](rampa(Lm,(.98 if s<0 else .62)+r),t,2)
        y=Y0+(0 if s<0 else 5);p.lamina(TS(36,.80),lambda t,y=y:(0,y+(YF-y)*t),perfil,cor,lambda t:c['V'][0]*.75,(0,) if s>0 else (1,),(),hx(c['R'][1]),.07+.02*n,semente=7.*s)
        if n>2:p.cristal((s*2.0*q,y-5.5,0),(s*2.0*q,y+4,0),1.0,c['G'])
        else:p.tubo([(s*1.6*q,29,0),(s*2.0*q,y+1.5,0)],.95,M,5)
    fim=Y0+L*.69
    if n>1:p.tubo([(0,y,0) for y in np.linspace(33,fim,6)],lambda t:.34*(1-.7*t),None,5,cor=c['V'][1])
    for y in np.linspace(46,fim-6,(0,0,3,4,5)[n-1]):p.cristal((0,y-2.6,0),(0,y+2.6,0),.62*q,c['G'],4,.5)
    for y,r,inc in((42,5.4*q,.30),(47,4.1*q,-.36),(YF-18,4.6,.22))[:(0,0,0,1,3 if guarda=='seis' else 2)[n-1]]:anel_solto(p,y,r,inc,c)
    for s in(1,-1):
        if guarda=='crescente':
            p.tubo(bez((0,28.6,0),(6*s,25,0),(12.6*s,28,0),(13.6*s,36,0),(9.6*s,43,0),n=17),lambda t:1.7*sin(pi*min(1,.45+t*.55))**.8+.03,M,6,.75)
            if n>2:p.tubo(bez((2*s,30.4,0),(6*s,30,0),(8.4*s,33.6,0),(6.6*s,39.6,0),n=12),lambda t:.95*(1-t)**.8+.03,c['E'],5,.8,mais=.1)
            if n>3:p.faixa(bez((3*s,27.2,0),(8*s,26.4,0),(12.4*s,30,0),(12.4*s,35.4,0),n=10)[:,:2],lambda t:.26*(1-t*.8),c['V'][0],1.22,1)
            continue
        P2=[(1.4,30.5,13.8,37.0,1.15),(1.4,28.2,10.4,28.6,.95),(1.4,26.4,6.8,22.6,.7)]
        if guarda=='seis':P2=[(1.4,31,17.6,42.0,1.5),(1.4,29.4,16.4,33.0,1.25),(1.4,27.8,13.4,25.4,1.05),(1.4,26.4,8.6,19.6,.8)]
        if guarda=='torta':P2=[(1.4,30.5,15.6,40.0,1.35),(1.4,28.2,8.4,30.0,.95),(1.4,26.4,6.0,23.0,.7)] if s>0 else [(1.4,29.5,10.4,32.6,1.15),(1.4,27.6,14.0,22.4,1.2),(1.4,26,5.6,20.4,.7)]
        for i,(x0,y0,x1,y1,g) in enumerate(P2[:max(1,n-1 if guarda!='seis' else n)]):
            a,d_=np.array([x0*s,y0]),np.array([x1*s,y1]);d=d_-a;l=np.linalg.norm(d);d/=l;N=np.array([-d[1],d[0]]);rr=M if i%2==0 else c['E']
            if guarda=='torta' and s<0:rr=mistura(V.EL[e]['R'],M,.15) if i%2==0 else M
            p.chapa([a+N*g,a+d*l*.62+N*g*1.15,d_,a+d*l*.5-N*g*.9,a-N*g],a+d*l*.42,.62,rr,.38)
            if g>1 and n>2:p.faixa([a+d*l*.12,a+d*l*.86],lambda t:.26*(1-t*.8),c['V'][0],.68,1)
    p.chapa([(2.6,29),(0,34.6),(-2.6,29),(0,23.6)],(0,29),1.35,M,.7)
    if n>1:p.gema(0,29,1.55,c['G'],1.7,1.3,1,6)
    cabo(p,5,24.6,c['C'],c['F'],1.35,1.15,30,grosso=.01)
    for y in(8.5,12.5,16.5,20.5):
        p.torno([(y-.55,1.5),(y,1.8),(y+.55,1.5)],M,6,chato=1.1)
        if n>3:p.faixa([(0,y+1.1),(0,y+2.9)],.22,c['V'][0],1.62,1)
    p.torno([(3.4,1.0),(5,1.9),(6,1.6)],M,6);p.cristal((0,-5.0,0),(0,4.2,0),1.5,c['G'] if n>2 else M,6,.62)
    for s in(1,-1):p.tubo(bez((1.2*s,4.6,0),(3.0*s,2,0),(1.5*s,-2.6,0),n=7),lambda t:.6*(1-t)+.06,M,5)
    solto(p,c,[(-7.8*q,Y0+L*.62),(8*q,Y0+L*.50),(-7*q,Y0+L*.38),(6*q,Y0+L*.80)]);return p
# ---------- armas de cabo longo ----------
def haste(p,c,y1,r=1.15,fita=True):
    n=c['n'];M=c['M'];p.tubo([(0,y,0) for y in np.linspace(3,y1,9)],lambda t:r*(1-.12*t),c['C'],8,mat='couro');p.torno([(-3.4,.1),(-.6,1.5),(1.6,1.9),(3.4,1.4)],M,7)
    for y in(8,28) if n<3 else(8,28,46,y1-14):p.torno([(y-.9,r+.15),(y-.2,r+.6),(y+.6,r+.6),(y+1.3,r+.15)],M,8)
    m=26;p.tubo([(r*1.02*cos(a),10+17*i/m,r*1.02*sin(a)) for i in range(m+1) for a in(i*.9,)],.24,c['F'],3)
    if n>3:p.tubo([(r*1.05*cos(a),30+(y1-46)*i/40,r*1.05*sin(a)) for i in range(41) for a in(i*.55,)],.20,None,3,cor=c['V'][0])
    if n>2:p.cristal((0,-7.6,0),(0,-.6,0),.95,c['G'],5,.6)
def curva(p,c,pts,w,cor,z=.9,N=30,fio=-1):
    """lâmina que segue uma curva: w(t) largura, fio do lado de baixo"""
    P_=np.array(pts,float)
    def cen(t):
        q=P_.copy()
        while len(q)>1:q=q[:-1]*(1-t)+q[1:]*t
        return tuple(q[0])
    def perfil(t):a=w(t);h=z*min(1,a/1.1)*(1-.3*t);q=[(-a,0),(-a*.30,h*.62),(a*.35,h),(a*.8,h*.5)];return q if fio<0 else [(-u,k) for u,k in q[::-1]]
    p.lamina(np.linspace(0,1,N),cen,perfil,lambda i,t:cor(i if fio<0 else 2-i,t),lambda t:rampa(c['E'],.7),(1,2) if fio<0 else (0,1),(),hx(c['R'][1]),.07+.02*c['n']);return cen
def aco(c):return lambda i,t:(rampa(c['L'],.96+reflexo(t)),c['tinge'](rampa(c['B'],.62+reflexo(t,1)),t,1),c['tinge'](rampa(c['E'],.55+reflexo(t,2)),t,2))[i]
def foice(e,n,b=None,**kw):
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];k=TAM[n-1];Y=104;haste(p,c,Y);X=lambda x,y:(x*k,Y-4+(y)*k)
    pts=[X(0,0),X(-15,9),X(-33,4),X(-40,-19),X(-41,-34)];w=lambda t:4.1*(1-t**2.2)*(.80+.35*sin(pi*min(1,t*1.4)))+.02;cen=curva(p,c,pts,w,aco(c),1.15,40)
    if n>1:p.faixa([ponto(cen,t,.95*w(t)*.42+.28*onda(c['marca'],t)*min(1,t*8)) for t in np.linspace(.06,.86,44)],lambda t:.30*(1-.7*t),lambda t:c['V'][0]*(1-t)+c['V'][1]*t,1.18)
    if n>2: # segunda lâmina fina, solta embaixo da primeira
        curva(p,c,[X(-6,-7),X(-15,0),X(-25,-4),X(-31,-20)],lambda t:1.25*sin(pi*min(1,.12+t*.88))**.7+.02,lambda i,t:(c['V'][1],c['V'][0]*.8+rampa(c['E'],.4)*.2,rampa(c['E'],.5))[i],.55,22)
    curva(p,c,[X(1,0),X(8,5),X(13,12),X(12,20)],lambda t:2.2*(1-t)**.8+.02,aco(c),.9,14,fio=1)
    for s in(1,-1):p.tubo(bez((1*s,Y-14,0),(4.6*s,Y-10,0),(3.8*s,Y-4,0),(1.6*s,Y+1.5,0),n=9),lambda t:.75*(1-.6*t),M,5)
    p.torno([(Y-9,1.5),(Y-6,2.6),(Y-1,2.9),(Y+3,2.2),(Y+8.5,.05)],M,8,chato=.85)
    if n>1:p.gema(0,Y-2.6,1.8,c['G'],1.3,2.2,.9)
    if n>4:anel_solto(p,Y-22,4.6,.3,c);anel_solto(p,Y-27,3.5,-.3,c)
    solto(p,c,[(-15,Y-20),(9,Y-14),(-24,Y-13),(7,Y+17)]);return p
def tridente(e,n,b=None,**kw):
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];k=TAM[n-1];Y=84;haste(p,c,Y-4);cor=aco(c)
    lamina_reta(p,c,Y+2,Y+2+44*k,2.35)
    for s in(1,-1):
        curva(p,c,[(1.0*s,Y-2),(11*s,Y-4),(13.4*s,Y+10),(9.8*s,Y+18),(10.8*s,Y+2+33*k)],lambda t:(1.35+.75*sin(pi*t))*min(1,(1-t)*3.2)+.02,cor,.85,30,fio=s)
        if n>2:curva(p,c,[(9.6*s,Y+6),(14.6*s,Y+7),(17*s,Y+12),(16.4*s,Y+18)],lambda t:1.05*(1-t)**.8+.02,cor,.6,12,fio=-s)
        if n>1: # costelas
            for i,y in enumerate((Y-8,Y-13,Y-18)[:n-1]):p.tubo(bez((.8*s,y,0),(4.4*s,y+1.8,0),(5.4*s-.5*i*s,y-1.6,0),(3.4*s,y-4.4,0),n=9),lambda t:.62*(1-t)+.06,OSSO if n>2 else M,5)
    p.torno([(Y-7,1.3),(Y-3.6,2.7),(Y+1.5,2.9),(Y+4.6,1.6),(Y+6.5,.6)],OSSO if n>3 else M,8,chato=.9)
    if n>1:
        for x in(-1.05,1.05):p.gema(x,Y-.2,.72,c['G'],1.5,2.35,.7,6)
    solto(p,c,[(-17,Y+30),(17.4,Y+26),(-5.4,Y+34),(5.6,Y+42)]);return p
def lamina_reta(p,c,y0,y1,w,folha_=False):
    n=c['n'];L=y1-y0;lar=(lambda t:w*(.62+.62*sin(pi*min(1,t*1.5+.08)))*(1 if t<.5 else 1-((t-.5)/.5)**1.7)) if folha_ else (lambda t:w*(1-.25*t) if t<.7 else w*.825*(1-((t-.7)/.3)**1.4));cen=lambda t:(0,y0+L*t)
    def perfil(t):a=max(lar(t),0);z=1.05*min(1,a/1.2);return [(-a,0),(-a*.5,z*.7),(0,z),(a*.5,z*.7),(a,0)]
    p.lamina(TS(26),cen,perfil,lambda i,t:(rampa(c['L'],.97),c['tinge'](rampa(c['B'],.80+reflexo(t)),t),c['tinge'](rampa(c['B'],.48+reflexo(t)),t,1),c['tinge'](rampa(c['L'],.45),t))[i],None,(1,2),(),hx(c['R'][1]),.07+.02*n)
    if n>1:p.faixa([(0,y0+L*t) for t in np.linspace(.06,.72,8)],lambda t:.34*(1-t*.8),lambda t:c['V'][0]*(1-t)+c['V'][1]*t,1.10)
def lanca(e,n,b=None,**kw):
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];k=TAM[n-1];Y=78;haste(p,c,Y-3);lamina_reta(p,c,Y+3,Y+3+50*k,4.0,True)
    if n>2:
        for i,t in enumerate(np.linspace(.14,.60,n)):
            y=Y+3+50*k*t;s=1 if i%2 else -1;q=[(1.7*s+1.0*cos(a)*(1 if j%2==0 else .34),y+1.0*sin(a)*(1 if j%2==0 else .34)*1.3) for j,a in enumerate(np.linspace(0,2*pi,9))]
            for j in range(8):
                for g in(1,-1):p.quad(np.array([1.7*s,y,g*.95*p.fz]),np.array([*q[j],g*.92*p.fz]),np.array([*q[j+1],g*.92*p.fz]),np.array([1.7*s,y,g*.95*p.fz]),c['V'][1])
    for s in(1,-1):
        cam=bez((1*s,Y-1,0),(8*s,Y-5,0),(13.5*s,Y+3,0),(11.4*s,Y+18,0),n=18);p.tubo(cam,lambda t:1.45*sin(pi*min(1,.35+t*.65))**.8+.03,M,6,.7)
        if n>1:p.tubo(bez((1*s,Y+1,0),(5.6*s,Y,0),(8*s,Y+5,0),(6.4*s,Y+13,0),n=12),lambda t:.8*(1-t)**.7+.03,c['H'],5,.7)
        if n>3:p.tubo(bez((1*s,Y-5,0),(5*s,Y-8,.6),(6.4*s,Y-15,-.4),(3.6*s,Y-22,.6),(6*s,Y-29,0),n=14),lambda t:.62*sin(pi*min(1,.3+t*.7))+.05,c['H'],4,.4)
    p.torno([(Y-6,1.3),(Y-3,2.4),(Y+1,2.6),(Y+4.4,1.3)],M,8,chato=.9)
    if n>1:p.gema(0,Y-.6,1.6,c['G'],1.4,2.0,.9)
    if n>4:anel_solto(p,Y+17,7.4,.22,c)
    solto(p,c,[(-15,Y+30),(14.6,Y+24),(-7.6,Y+44),(9,Y+38)]);return p
def presa(e,n,b=None,**kw):
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];cor=aco(c);D=lambda i,t:(rampa(OSSO,1),rampa(OSSO,.72)*(1-.5*t)+c['V'][0]*.5*t,rampa(OSSO,.45)*(1-.6*t)+c['V'][0]*.6*t)[i]
    for s in(1,-1):curva(p,c,[(2.4*s,31),(10.5*s,38),(8.4*s,58),(3.4*s,82)],lambda t:2.0*(1-t)**.7+.02,D,1.0,26,fio=s)
    curva(p,c,[(0,32),(-3,55),(3,78),(-1.2,106)],lambda t:2.6*(1-t)**.62+.02,cor,1.2,34);p.faixa(bez((0,36),(-2.4,55),(2.4,74),(-.6,92),n=20),lambda t:.42*(1-t)+.05,c['V'][0],1.25)
    for s in(1,-1):
        cam=bez((0,29,0),(5*s,26,0),(10.4*s,28,0),(11*s,34,0),n=12);p.tubo(cam,lambda t:1.6*(1-t)**.6+.04,c['R'],6,.85,mais=.1);p.gema(5.6*s,28,.8,c['G'],1.3,1.3,.7)
    p.torno([(24.6,1.6),(28,2.9),(32,3.0),(36,1.2)],c['R'],8,chato=.7,mais=.08);p.gema(0,30,1.6,c['G'],1.3,1.9,.9);cabo(p,4,25,c['C'],c['F'],1.4,1.15,3.4,grosso=.3);p.torno([(1,.1),(3,2.2),(5.4,1.5)],M,7);solto(p,c,[(-12,70),(11,62),(-10,48),(9,86)]);return p
def machado(e,n,b=None,**kw):
    """o machado do Carrasco: meia-lua de ferro com o fio em brasa"""
    p=Peca();c=cores(e,n,b,**kw);M=c['M'];Y=88;haste(p,c,Y);w=lambda t:6.2*sin(pi*min(1,.10+t*.80))**.75*(1-.15*t)+.02
    f=lambda i,t:(c['V'][1],rampa(c['E'],.62+reflexo(t)),rampa(c['E'],.42+reflexo(t,1)))[i]
    cen=curva(p,c,[(-10,Y+19),(-25,Y+9),(-25,Y-12),(-9,Y-25)],w,f,1.1,32,fio=1);p.faixa([ponto(cen,t,w(t)*.40) for t in np.linspace(.12,.9,30)],lambda t:.34*sin(pi*t),c['V'][0],1.12)
    for y0,y1 in((Y+4,Y+8),(Y-8,Y-13)):p.chapa([(-1,y0+2.4),(-16,y1+1.8),(-21,y1),(-16,y1-1.8),(-1,y0-2.4)],(-7,(y0+y1)/2),.9,M,.5)
    curva(p,c,[(1,Y-2),(8,Y+1),(13,Y-1),(17,Y-6)],lambda t:2.6*(1-t)**.8+.02,f,1.0,12,fio=1);p.torno([(Y-15,1.4),(Y-11,2.7),(Y+8,2.7),(Y+11,1.6),(Y+17,.05)],M,8,chato=.85);p.gema(0,Y-2,1.9,c['G'],1.4,2.2,.9);return p
# ---------- quem é quem ----------
PEDRA=['1c2232','343c50','4c566c','66728c','8a96b0'];ROXO=['0e0a1a','1e1636','382a60','5c44a0','8a6cd8']
ARMA=dict(fogo=(katana,{}),raio=(katana,{}),agua=(katana,{}),vento=(katana,{}),sangue=(katana,{}),
 luz=(real,dict(guarda='asas')),terra=(real,dict(guarda='tronco',sulco='raiz',larga=1.15,tinta=.10)),dragao=(real,dict(guarda='chifres',sulco='chama',larga=1.3,comp=1.07,ondula=.42,corpo=.36,fioR=.04,R=['3a0a10','741018','a81c22','d8483a','f8a878'])),
 gelo=(elfica,dict(ramo='gelo')),veneno=(elfica,dict(ramo='espinho',comp=.88)),
 sombra=(arcana,dict(guarda='crescente',comp=.90,par=(['2a1e44','543680','8a5cc8','b890f0','e0c8ff'],['0c0816','1c1230','32204e','543680','8a5cc8']))),caos=(arcana,dict(guarda='torta',par=(['8a5418','c08a24','e8bc3c','fff0a0','ffffff'],['3a1070','6a24b0','9a50e0','c890ff','f0e0ff']))),
 supremo=(arcana,dict(guarda='seis',comp=1.05,larga=1.25,par=(['2a2050','5a48a8','9a80e8','d0c0ff','ffffff'],['16121f','2a2438','4c4464','8a80ac','c8c0e0']))),vazio=(foice,dict(corpo=.34)),wither=(tridente,dict(corpo=.7,fioR=.35)),astral=(lanca,{}),
 # as armas dos chefes
 lamina_brasas=(real,dict(el='fogo',guarda='chifres',sulco='chama',larga=1.25,ondula=.5,R=['120a0e','201820','382830','584048','7a5a58'],M=V.BRONZE,corpo=.9,fioR=.25)),
 lamina_primordial=(real,dict(el='supremo',guarda='asas',sulco='runas',larga=1.2,comp=1.05,R=['1a2a5a','2c4c9a','5080d0','90b8f0','e0f0ff'],V=('ff9a1c','fff0b0'),G=['0a4a5a','1c9ab0','40e0d0','c0fff0','ffffff'],M=OURO,tinta=.25)),
 lamina_partida=(arcana,dict(el='vazio',guarda='torta',larga=1.2,par=(['a89868','d8c890','f0e8cc','ffffff','ffffff'],ROXO),R=ROXO,V=('d890ff','ffffff'),G=['4a1a8a','8a3ae0','c080ff','f0d8ff','ffffff'],M=OURO)),
 oitava_lamina=(real,dict(el='luz',guarda='abraco',larga=1.15,comp=1.05,R=['6c8296','9cb4c8','cfe0ec','f4fbff','ffffff'],V=('7fd8e8','e8ffff'),G=['0a5a6a','1ca0b8','5ce0ee','c8fbff','ffffff'],M=OURO,veias=([(.10,-1),(.15,-.4),(.13,.1),(.19,.9)],[(.34,.95),(.31,.3),(.37,-.2),(.35,-.95)],[(.52,-.95),(.56,-.3),(.53,.3),(.60,.95)],[(.70,.95),(.68,.2),(.75,-.3),(.73,-.95)],[(.86,-.9),(.85,0),(.90,.8)]))),
 quebra_eras=(real,dict(el='terra',guarda='laje',sulco='runas',nomeR='eras!',larga=1.85,comp=1.02,aba=.88,corpo=.95,R=PEDRA,V=('6fe8ff','d8fbff'),G=['8a4a08','d88a18','ffb43a','ffe08a','fff8e0'],M=OURO,fio=('ffd86a','c8922a'))),
 corroida=(real,dict(el='fogo',guarda='laje',sulco='chama',larga=1.95,comp=.98,ondula=.55,R=['2a1208','5c2c14','8e4a22','c0743a','e8a860'],V=('ff8a2c','ffd890'),G=['5a1c04','b84a10','ff8a2c','ffd890','fff4d8'],M=V.BRONZE,corpo=.95,fioR=.75)),
 carrasco=(machado,dict(el='fogo',R=['120e14','241e28','3c3440','5c5262','8a7e90'],V=('ff7a1c','ffd070'),M=V.BRONZE)),rustica=(foice,dict(el='terra',R=['3a4048','5a626c','848e98','b4bcc4','e4eaee'],M=V.COBRE)),
 foice_estelar=(foice,dict(el='astral',M=OURO)),presa_hidra=(presa,dict(el='veneno',M=OURO)))
for a,b in(('partida','lamina_partida'),('oitava','oitava_lamina'),('eras','quebra_eras')):ARMA[a]=ARMA[b] # como os monstros as chamam
def faz(e,n=5,par=None):
    f,k=ARMA[e];k=dict(k);n=1 if e=='rustica' else n;el=k.pop('el',e)
    return trindade() if e=='supremo' and par else f(el,n,par,**k)
def trindade():
    """a Espada do Vazio com as três katanas dentro: fogo, vento e sangue em volta do núcleo"""
    p=faz('supremo');c=[V.EL[e]['V'] for e in('fogo','vento','sangue')]
    for k,v in enumerate(c):p.tubo([(.80*cos(a),y,.80*sin(a)) for i,y in enumerate(np.linspace(40,112,34)) for a in(i*.55+k*2*pi/3,)],lambda t:.27*(1-.6*t),None,3,cor=hx(v[0]))
    return p
LONGAS=('vazio','wither','astral','foice_estelar','carrasco','rustica')
def no_jogo(e,n=5,par=None):
    """na diagonal do item, como as outras armas do mod: quads e a textura"""
    q,uv,m,im=faz(e,n,par).pronto();im=Image.fromarray(im[...,:3]).quantize(160,dither=0).convert('RGB').convert('RGBA')
    t=.205 if e in LONGAS else .2;x=q[...,0]*t;y=q[...,1]*t+.6;z=q[...,2]*t+8;r=2**.5
    v=np.stack([(y+x)/r,(y-x)/r,z,uv[...,0],uv[...,1]],-1);m=np.stack([(m[:,1]+m[:,0])/r,(m[:,1]-m[:,0])/r,m[:,2]],-1);return np.concatenate([v.reshape(len(v),20),m],1).tolist(),im
_ic={}
def icone(e,n=5,par=None,brilhos=0,semente=0,rola=-45,tam=64):
    """o ícone sai da própria malha, de frente, com contorno escuro e pixels inteiros"""
    import random
    k=(e,n,par,rola,tam)
    if k not in _ic:
        q,c,m,tx_=faz(e,n,par).pronto();q=q*[1.3 if e not in LONGAS else 1.12,1,1];a=radians(rola);P=np.stack([q[...,0]*cos(a)-q[...,1]*sin(a),q[...,0]*sin(a)+q[...,1]*cos(a)],-1).reshape(-1,2);lo,hi=P.min(0),P.max(0);es=(tam-3.2)/max(hi-lo);ce=(lo+hi)/2
        cx,cy=ce[0]*cos(-a)-ce[1]*sin(-a),ce[0]*sin(-a)+ce[1]*cos(-a);o=np.asarray(desenha(q,c,m,tx_,(tam,tam),giro=0,rola=rola,escala=es,centro=(cx,cy),ss=5)).copy();ch=o[...,3]>88;o[...,3]=ch*255;o[~ch]=0
        o[...,:3]=np.clip((o[...,:3].astype(float)-128)*1.12+134,0,255)*ch[...,None];w=o.copy();G=np.pad(ch,1)
        for dj,di in((0,1),(0,-1),(1,0),(-1,0)):
            viz=np.roll(o,(-dj,-di),(0,1));f=~ch&G[1+dj:1+dj+tam,1+di:1+di+tam]&(w[...,3]==0);w[f]=np.concatenate([(viz[f][:,:3]*.26).astype('uint8'),np.full((f.sum(),1),255,'uint8')],1)
        _ic[k]=w
    o=_ic[k].copy();r=random.Random(semente);h=t=0
    while h<brilhos and t<400:
        t+=1;x,y=r.randrange(3,tam-3),r.randrange(3,tam-3)
        if o[y-2:y+3,x-2:x+3,3].any():continue
        h+=1
        for di,dj in((1,0),(-1,0),(0,1),(0,-1)):o[y+dj,x+di]=(255,226,140,255)
        o[y,x]=(255,250,215,255)
    return Image.fromarray(o)
if __name__=='__main__':
    import sys;L=[x.split(':') for x in sys.argv[2:]];W=int(sys.argv[1]);o=Image.new('RGB',(W*len(L),900),(38,42,54))
    for i,x in enumerate(L):
        e,n=x[0],int(x[1]) if len(x)>1 else 5;b=x[2] if len(x)>2 else None;P=faz(e,n,b).pronto();print(*x,len(P[0]),P[3].shape,end=' | ');lon=e in LONGAS or e in('presa_hidra',)
        im=desenha(*P,(W,830),giro=24,escala=5.9 if e!='quebra_eras' else 5.7,centro=(-13 if 'foice' in e or e=='vazio' else -1,60));o.paste(im,(i*W,0),im);im=icone(e,n,b,{4:2,5:4}.get(n,0),str(x));o.paste(im,(i*W+W//2-32,832),im)
    o.save('/tmp/l.png');print()
