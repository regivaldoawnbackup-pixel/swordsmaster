# 7.4: os guardiões dos quatro monarcas novos, esculpidos do zero com as mesmas formas dos ceifadores. Roda sozinho, chamado por porta.py depois deles
import sys,os;sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import ceifadores as K
from ceifadores import *
def bracos(s,mat,junta,L,placa,piv=(7,-4),grosso=1.,garra=None,cabo=.95,luva=None):
    """braço cheio, de armadura: ombro, braço, cotovelo, antebraço e a mão à parte, que o jogo vira para a arma"""
    for l,nm in((-1,'braco_direito'),(1,'braco_esquerdo')):
        x,y=l*piv[0],piv[1];s.osso(nm,'corpo',(x,y,0));j=y+L*.42;f=y+L-2.5*max(1,grosso)
        s.bola((x,y,0),1.9*grosso,junta,8,5);s.tubo([(x,y+.4,0),(x,y+L*.2,0),(x,j-.4,0)],[1.75*grosso,1.9*grosso,1.3*grosso],mat,8);s.bola((x,j,.2),1.35*grosso,junta,8,5)
        s.tubo([(x,j+.5,0),(x,j+L*.16,0),(x,f,0)],[1.3*grosso,1.75*grosso,1.15*grosso],mat,8);placa(l,x,y,L)
    A=(-piv[0],piv[1]+L,0);K.ARMA=A;lu=luva if luva is not None else mat
    s.osso('mao_d','braco_direito',A,(72,0,0));s.t=lambda p:p+V(*A);s.mao(lu,cabo,1,garra,grosso);s.t=None
    s.osso('mao_e','braco_esquerdo',(piv[0],piv[1]+L,0),(72,0,0));s.t=lambda p:p+V(piv[0],piv[1]+L,0);s.mao(lu,cabo,-1,garra,grosso);s.t=None
    s.osso('arma','braco_direito',A,(72,0,0));return A
def pena(s,b,d,h,larg,m,fio,lado,esp=.3):
    """uma pena de lâmina: sai de b para d, com o fio do lado pedido"""
    b,d,lado=V(*b),nz(d),nz(lado);s.gume([b+d*h*t-lado*larg*.25*sin(t*pi) for t in(0,.25,.55,.82,1)],[larg*.7,larg,larg*.95,larg*.6,.08],esp,m,fio,[lado]*5,.66)
# ---------- Aurora: um serafim de porcelana e ouro; seis asas de lâminas, máscara sem olhos e o sol nascendo atrás ----------
def aurora():
    s=Corpo(71);por=s.cor('porcelana','b8a89c d8ccc0 f0e8dc fffaf0','metal');ouro=s.cor('ouro','8a5614 c4862a f0b84a ffe49a','metal');pano=s.cor('pano','c87a6a e4a48c f6ccb0 fff0dc','pano');rosa=s.cor('barra','a8485c cc6a72 ec9a8c','pano');esc=s.cor('sombra','3a2a34 54404a','liso')
    luz=s.cor('luz','ffd070 fff0b0 ffffff','luz',True);sol=s.cor('sol','ffb44a ffdc8a fff8e0','luz',True);lam=s.cor('lamina','d8c8b8 f0e4d4 fffaf0 ffffff','metal');fio=s.cor('fio','ffc860 ffe8a8 fffbe8','luz',True)
    s.osso('raiz',None,(0,24,0)).osso('corpo','raiz',(0,2,0))
    s.tubo([(0,5.6,.2),(0,2.4,.1),(0,-1.4,0),(0,-4.6,0),(0,-6.4,.2)],[3.4,2.9,4.1,4.9,2.6],por,10,achata=.72,cima=(0,0,1))
    for y,r in((3.4,3.5),(1.7,3.35)):s.tubo([(0,y-.32,.1),(0,y+.32,.1)],r,ouro,10,achata=.74)
    for l in(-1,1): # peitoral em duas conchas, com o coração de luz no meio
        G=[[V(l*(.5+4.4*sin(t)*(1-.12*k)),-5.6+k*5.2+.6*sin(t*2),-.3-(4.1-.5*k)*cos(t)) for t in np.linspace(.05,1.5,6)] for k in(0,.35,.7,1)];s.pano(G,por,None,(0,-3,0));s.tubo(G[-1],.36,ouro,5,cima=(0,1,0));s.tubo(G[0],.36,ouro,5,cima=(0,1,0))
        for k in range(3):e=1-.17*k;G=[[V(l*(5.2+4.1*sin(u)*e),-8.6+k*1.9-(2.2*cos(u)-.6)*e,3.7*e*v) for v in np.linspace(-1,1,5)] for u in np.linspace(.1,1.7,5)];s.pano(G,por if k!=1 else ouro,por,(l*6,-4,0));s.tubo(G[-1],.32,ouro,5,cima=(0,1,0))
    s.bola((0,-3.2,-3.9),(1.25,1.6,.9),luz,8,5);s.tubo([(1.9*cos(t),-3.2+2.3*sin(t),-4.1) for t in np.linspace(0,2*pi,13)],.3,ouro,5,False,cima=(0,0,1))
    s.tubo([(0,-6.6,.1),(0,-8.4,-.1)],[1.35,1.2],esc,8)
    # cabeça: máscara lisa, dividida por um risco de luz, e uma coroa de raios
    s.osso('cabeca','corpo',(0,-8.2,0));s.bola((0,-11.4,.3),(2.75,3.3,2.95),pano,10,7);s.bola((0,-11.2,-.55),(2.35,3.1,2.55),por,10,7);s.caixa((0,-10.9,-3.02),(.34,3.6,.24),luz)
    for l in(-1,1):s.caixa((l*1.05,-11.5,-2.82),(1.05,.26,.3),esc,rz(l*.22));G=[[V(l*(2.2+.5*k),-13.6+j*2.4+.2*k,-1.4+k*2.6) for j in(0,1,2,3)] for k in(0,.5,1)];s.pano(G,ouro,ouro,(0,-11,0))
    s.tubo([(2.75*cos(t),-13.4,2.75*sin(t)+.1) for t in np.linspace(0,2*pi,15)],.42,ouro,6,False,cima=(0,1,0))
    for k in range(7):t=-pi/2+(k-3)*.42;h=(3.2,4.4,5.6,8.2,5.6,4.4,3.2)[k];b=V(2.8*cos(t),-13.6,2.8*sin(t)+.1);d=V(cos(t)*.28,-1,sin(t)*.22+.1);pena(s,b,d,h,1.05,ouro,fio,(-sin(t)*(1 if k>=3 else -1),0,cos(t)))
    # manto: pétalas compridas de pano, claras em cima e cor de aurora na barra
    s.osso('manto','corpo',(0,5,0));s.tubo([V(3.7*cos(t),5.2,2.9*sin(t)) for t in np.linspace(0,2*pi,17)],.7,ouro,6,False,cima=(0,1,0));s.bola((0,5.3,-3.3),1.05,sol,8,5)
    for c in(0,1):
        for k in range(9):
            a=k*2*pi/9+c*.35+.17;f=(15.5 if c==0 else 11.5)+s.r.uniform(-1.4,1.4);G=[[V((3.5+c*.5+3.6*h+.35*sin(h*7+k))*cos(a+o*(1-.45*h*h)),5.2+f*h,(2.7+c*.5+3.3*h)*sin(a+o*(1-.45*h*h))+(1.6*h*h if sin(a)>0 else 0)) for o in(-.38,-.13,.13,.38)] for h in np.linspace(0,1,7)]
            s.pano(G[:5],pano,rosa,(0,12,0));s.pano(G[4:],rosa,rosa,(0,12,0));s.tubo([g[1]*.5+g[2]*.5 for g in G],[.24]*6+[.08],ouro,4)
    # três pares de asas
    for i,(y,ang,n,h0) in enumerate(((-6.4,.95,9,17),(-3.4,.05,8,14.5),(-.4,-.72,7,11.5))):
        for l,nm in((-1,'asa_d'),(1,'asa_e')):
            if i==0:s.osso(nm,'corpo',(l*2.6,-5,3.2))
            else:s.em(nm)
            B=V(l*2.4,y,3.);u=V(l*cos(ang),-sin(ang),.16);J=B+u*5.2;Q=J+V(l*cos(ang-.35),-sin(ang-.35),.1)*(h0*.42);s.tubo([B,J,Q],[.85,.7,.35],ouro,6);s.bola(J,1.,ouro,7,4)
            for k in range(n):
                t=k/(n-1);b=J+(Q-J)*t if t>.3 else B+(J-B)*(.35+t*2.1);g=ang+.28-t*.15-(1-t)*1.25;d=V(l*cos(g),-sin(g),.10+.04*k);pena(s,b+V(0,0,.12*k-.4),d,h0*(.62+.42*sin(t*pi*.85+.25)),1.7-.05*k,lam,fio if k%2==0 else rosa,(l*sin(g),cos(g),0))
    # o sol nascendo
    s.osso('halo','corpo',(0,-9,6.4));c=V(0,-9,6.4)
    for R,r in((7.4,.55),(5.2,.32)):s.tubo([c+V(cos(t)*R,sin(t)*R,0) for t in np.linspace(0,2*pi,25)],r,ouro if R>6 else sol,6,False,cima=(0,0,1))
    for k in range(16):t=k*pi/8+.1;d=V(cos(t),sin(t),0);h=5.4 if k%2==0 else 3.;[pena(s,c+d*7.7,d,h,1.25,ouro if k%2 else lam,fio,(-sin(t)*q,cos(t)*q,0),.34) for q in(-1,1)]
    def placa(l,x,y,L):
        for a,b in((.12,.30),(.50,.66),(.70,.80)):s.tubo([(x,y+L*a,0),(x,y+L*b,0)],[2.15,1.75 if a<.4 else 2.],por,8);s.tubo([(x,y+L*b-.25,0),(x,y+L*b+.2,0)],2.05 if a<.4 else 2.2,ouro,8)
        pena(s,(x+l*1.4,y+L*.6,.6),(l*.5,-1,.5),5.5,1.2,lam,fio,(l,0,0))
    A=bracos(s,por,ouro,14.5,placa,piv=(6.9,-5.4),grosso=1.05,luva=ouro)
    # a lança do amanhecer
    s.em('arma');p=lambda *q:V(A[0]+q[0],A[1]+q[1],A[2]+q[2]);s.tubo([p(0,y,0) for y in(-17,-8,0,9,18)],[.62,.7,.78,.7,.6],por,8)
    for y in(-15.5,-9,-5.8,5.8,9.5,16.5):s.tubo([p(0,y-.4,0),p(0,y+.4,0)],1.05,ouro,8)
    s.tubo([p(0,18,0),p(0,20,0),p(0,24.5,0)],[1.15,.95,.06],ouro,6);s.bola(p(0,-17.6,0),1.65,sol,8,5)
    for q in(-1,1):
        s.gume([p(0,-18-13.5*t,0) for t in(0,.18,.45,.78,1)],[1.5,2.7,2.5,1.4,.08],.55,lam,fio,[V(0,0,q)]*5,.62)
        s.gume([p(0,-17.4-6.4*sin(t),q*(1.4+5.6*(1-cos(t)))) for t in np.linspace(.1,1.5,6)],[1.,1.5,1.6,1.3,.8,.08],.4,ouro,fio,[V(0,.35,q)]*6,.62)
    return s
# ---------- Marés: um rei afogado, de escamas e coral; da cintura para baixo, seis tentáculos ----------
def mares():
    s=Corpo(83);esca=s.cor('escama','0c2a3c 124a5e 1c7484 3aa4a8','musgo');barr=s.cor('barriga','4a8a94 7cb8b4 b0dcd0','pano');prof=s.cor('fundo','061824 0a2636 103a4c','musgo');cor=s.cor('coral','8a2c44 c04a58 ec7a70 ffb49a','musgo');ouro=s.cor('bronze','3a4a34 6a7a48 a89a58 dcc88a','metal');osso=s.cor('concha','a89c8c d0c4b0 f0e8d8','osso')
    luz=s.cor('luz','30d8f0 90f4ff ffffff','luz',True);olho=s.cor('olho','ffd860 fff4b0','luz',True);esc=s.cor('oco','02080c 041018','liso');lam=s.cor('lamina','3a6a74 6aa0a4 a8d4d0 e0fff8','metal');vent=s.cor('ventosa','d8a8a0 f0cabc','liso')
    s.osso('raiz',None,(0,24,0)).osso('corpo','raiz',(0,2,0))
    s.tubo([(0,7,.6),(0,3,.4),(0,-1.4,.2),(0,-5,.4),(0,-7,.8)],[4.2,3.7,5.,5.9,3.4],esca,11,achata=.76)
    for i in range(6):y=-3.6+i*1.75;w=2.9-.22*i;s.tubo([(-w,y,-3.4+.16*i*i*.4),(0,y+.35,-4.3+.1*i),(w,y,-3.4+.16*i*i*.4)],[.5,.8,.5],barr,6,cima=(0,1,0))
    s.bola((0,-4.6,-4.3),(1.5,1.5,.8),luz,8,5);s.tubo([(2.1*cos(t),-4.6+2.1*sin(t),-4.5) for t in np.linspace(0,2*pi,13)],.36,ouro,5,False,cima=(0,0,1))
    # ombros de concha e coral
    for l in(-1,1):
        o=V(l*7.2,-5.6,0);s.tubo([(l*3.6,-5.2,.3),(l*6,-5.6,.1),(l*8.2,-5,0)],[2.6,2.5,2.2],esca,8);s.bola((l*7.8,-5.4,0),(2.6,2.4,2.6),esca,8,5)
        for k in range(7):a=(k-3)*.36;G=[[o+V(l*(1+4.6*h*cos(a*.6)),-1.4-1.6*sin(h*2.6)+2.2*h*h,sin(a+d*.18)*5.2*h) for d in(-1,1)] for h in(0,.35,.7,1)];s.pano(G,osso if k%2 else ouro,osso,o+V(0,4,0));s.tubo([(g[0]+g[1])/2+V(0,-.2,0) for g in G],[.34,.4,.4,.2],osso,5)
        for k in range(6):
            b=o+V(l*(-1.6+k*.9),-2.+.3*k,1.6-k*.7);T=[b]
            for q in range(3):T.append(T[-1]+V(l*s.r.uniform(-.2,.9),-s.r.uniform(1.5,2.4),s.r.uniform(-.5,.6)))
            s.tubo(T,[.75,.6,.5,.3],cor,5);s.tubo([T[1],T[1]+V(l*1.3,-1.4,.5)],[.45,.25],cor,5);s.bola(T[-1],.45,cor,5,3)
    # cabeça: elmo de tubarão com crista de nadadeira
    s.osso('cabeca','corpo',(0,-8,0));s.tubo([(0,-7,.6),(0,-9.4,.3)],[2.7,2.4],esca,9);s.bola((0,-12.2,.6),(3.3,3.4,3.9),esca,11,7);s.tubo([(0,-12.8,-2),(0,-12.4,-4.6),(0,-11.8,-6.6)],[2.9,2.1,.5],esca,8,achata=.62,cima=(0,1,0));s.tubo([(0,-9.8,-1.4),(0,-9.6,-3.4),(0,-9.9,-5.)],[2.3,1.8,.7],barr,8,achata=.5,cima=(0,1,0))
    for l in(-1,1):
        s.bola((l*2.55,-12.7,-2.3),(.6,.75,.85),esc,7,4);s.bola((l*2.95,-12.7,-2.45),(.3,.42,.45),olho,6,4)
        for k in range(7):z=-2.4-k*.6;x=l*(2.25-.24*k);s.tubo([(x,-11.1,z),(x*.94,-10.2,z-.1)],[.3,.05],osso,4);s.tubo([(x*.86,-9.9,z+.2),(x*.9,-10.7,z+.1)],[.26,.05],osso,4)
        for k in range(3):s.caixa((l*3.2,-11.2,1.2+k*.9),(.3,2.2-.3*k,.28),esc,rz(l*.1))
        G=[[V(l*(3.+3.8*h),-12.4-2.6*h+j*(1.7-.5*h),1.+1.6*h+j*.5) for j in(0,1,2)] for h in(0,.5,1)];s.pano(G,cor,prof,(0,-12,1));[s.tubo([g[j] for g in G],[.35,.28,.1],osso,4) for j in(0,1,2)]
    for k in range(6):h=(3.2,5.2,6.8,6.4,5.,3.)[k];b=V(0,-15.2+.18*(k-2)**2,-1.8+k*1.35);s.tubo([b,b+V(0,-h,1.6+.4*k)],[.42,.1],osso,4)
    G=[[V(0,-15.2+.18*(k-2)**2-(3.2,5.2,6.8,6.4,5.,3.)[k]*h*.92,-1.8+k*1.35+(1.6+.4*k)*h) for k in range(6)] for h in(0,.5,1)];s.pano(G,cor,cor,(9,-15,0));s.pano(G,cor,None,(-9,-15,0))
    s.tubo([(3.5*cos(t),-13.9-.6*sin(t),3.9*sin(t)+.5) for t in np.linspace(-.35,pi+.35,12)],.5,ouro,6,cima=(0,1,0))
    for k in range(5):t=.2+k*(pi-.4)/4;s.tubo([(3.5*cos(t),-14.4,3.9*sin(t)+.5),(4.3*cos(t),-17.4-(k==2)*1.4,4.6*sin(t)+.5)],[.65,.08],ouro,5)
    # cinto e tentáculos: cada um é uma corrente de quatro ossos, que o jogo ondula
    s.osso('manto','corpo',(0,6,0));s.tubo([V(4.6*cos(t),6.2,3.7*sin(t)+.5) for t in np.linspace(0,2*pi,17)],.95,ouro,6,False,cima=(0,1,0));s.bola((0,6.2,-3.6),1.4,luz,8,5)
    for k in range(9):a=k*2*pi/9+.2;f=s.r.uniform(4.5,7);G=[[V((4.4+1.7*h)*cos(a+o*(1-.5*h)),6.4+f*h,(3.5+1.6*h)*sin(a+o*(1-.5*h))+.5) for o in(-.3,0,.3)] for h in(0,.4,.75,1)];s.pano(G,prof,esca,(0,9,0));s.tubo([g[1] for g in G],[.3,.28,.24,.08],cor,4)
    for k in range(6):
        a=-pi/2+pi/6+k*pi/3;x,z=cos(a),sin(a);P=[V(2.6*x,7,2.2*z+.5),V(5.4*x,11.4,5.2*z+.5),V(8.2*x,16.4,8.*z+.5),V(8.8*x,20.6,8.8*z+.5),V(12.4*x,22.8,12.4*z+.5)];pai='corpo'
        for q in range(4):
            nm=f'tent{k}{"abcd"[q]}';s.osso(nm,pai,tuple(P[q]));pai=nm;r0,r1=(2.15,1.7,1.25,.85)[q],(1.7,1.25,.85,.12)[q];M_=(P[q]+P[q+1])/2+V(x*.5,0,z*.5)*(1 if q<3 else 0);s.tubo([P[q],M_,P[q+1]],[r0,(r0+r1)/2+.08,r1],esca,8);s.bola(P[q],r0*1.02,esca,8,4)
            for w in(.2,.5,.8):o=P[q]+(P[q+1]-P[q])*w-V(x,-.1,z)*(r0+(r1-r0)*w)*.86;s.bola(o,(r0+(r1-r0)*w)*.34,vent,6,3)
            o=P[q]+(P[q+1]-P[q])*.5+V(x,-.4,z)*(r0+r1)*.48;s.tubo([o,o+V(x*1.2,-1.3,z*1.2)],[.42,.06],cor,4)
    def placa(l,x,y,L):
        for a,b in((.52,.62),(.66,.76)):s.tubo([(x,y+L*a,0),(x,y+L*b,0)],[1.95,2.1],ouro,8)
        G=[[V(x+l*(1.2+3.6*h*(1-abs(j-1)*.35)),y+L*(.42+.17*j)-2.2*h,.6+1.8*h) for j in(0,1,2)] for h in(0,.5,1)];s.pano(G,cor,prof,(x,y+L*.5,-3));[s.tubo([g[j] for g in G],[.3,.24,.08],osso,4) for j in(0,1,2)]
    A=bracos(s,esca,prof,15,placa,piv=(7.8,-5.6),grosso=1.2,garra=osso,cabo=1.05)
    s.em('arma');p=lambda *q:V(A[0]+q[0],A[1]+q[1],A[2]+q[2]);s.tubo([p(.12*sin(y),y,.12*cos(y)) for y in np.linspace(-17,19,9)],[.75,.8,.85,.9,.95,.9,.85,.8,.75],ouro,8)
    for t in np.linspace(0,1,2):s.tubo([p(1.05*cos(q*1.7+t*pi),-15+q*3.3,1.05*sin(q*1.7+t*pi)) for q in np.linspace(0,9.6,34)],.2,cor if t else lam,4)
    s.bola(p(0,-17.6,0),(1.9,2.1,1.9),luz,9,6);s.tubo([p(0,19,0),p(0,20.6,0),p(0,24,0)],[1.3,1.05,.06],osso,6)
    for z,h,cv in((0,15,0),(-4.6,11.5,-1.5),(4.6,11.5,1.5)):
        if z:s.tubo([p(0,-17,z*.25),p(0,-17.4,z*.7),p(0,-19.4,z)],[.95,.9,.85],ouro,6)
        for q in(-1,1):s.gume([p(0,-19-h*t,z+cv*sin(t*pi)) for t in(0,.2,.5,.8,1)],[.9,1.35,1.3,1.5,.06],.45,lam,luz,[V(0,0,q)]*5,.62)
        for q in(-1,1):s.tubo([p(0,-19-h*.72,z+q*.6),p(0,-19-h*.52,z+q*2.1)],[.55,.06],lam,4)
    return s
# ---------- Montanhas: um colosso com uma serra nas costas, neve nos picos e o miolo aceso entre as pedras ----------
def montanhas():
    s=Corpo(97);ped=s.cor('pedra','3c3a38 5a5650 7c7668 a29a86','musgo');esc_=s.cor('fundo','201e20 302c2c 444038','musgo');musgo=s.cor('musgo','2c4a1c 47702a 6c9a3c','musgo');neve=s.cor('neve','c4d4e4 e4eef8 ffffff','musgo');terra=s.cor('terra','4a3220 6a4a2e 8a6a44','casca');ouro=s.cor('veio','a8701c dca03c ffe08a','metal')
    luz=s.cor('luz','ff9a2c ffd070 fff8d0','luz',True);tronco=s.cor('tronco','3a2614 5a3e22','casca')
    def rocha(c,t,m=ped,g=0,n=7):
        """um bloco de pedra lascado"""
        c,t=V(*c),V(*t)/2;R=ry(g)@rz(s.r.uniform(-.1,.1));A=[]
        for y,k in((-1,.72),(-.55,.98),(.45,1.),(1,.78)):A.append([c+R@V(cos(a)*t[0]*k*s.r.uniform(.9,1.06),y*t[1],sin(a)*t[2]*k*s.r.uniform(.9,1.06)) for a in np.arange(n)*2*pi/n+.3])
        for a,b in zip(A,A[1:]):
            for j in range(n):s.q([a[j],a[(j+1)%n],b[(j+1)%n],b[j]],m,c)
        for a in(A[0],A[-1]):
            o=np.mean(a,0)
            for j in range(0,n):s.q([a[j],a[(j+1)%n],o,o+(a[j]-o)*.01],m,c)
    def pico(b,h,r,g,topo=True):
        """uma ponta de serra, com neve do meio para cima"""
        b=V(*b);d=nz(g);u=nz(np.cross(d,(0,0,1)));w=np.cross(d,u);n=6;fa=[s.r.uniform(.78,1.2) for _ in range(n)];pt=lambda t,j,k=1.:b+d*h*t+(u*cos(j*2*pi/n)+w*sin(j*2*pi/n))*r*(1-t)**.85*fa[j%n]*k
        N=[.52+.1*(j%2)+s.r.uniform(-.04,.04) for j in range(n)]
        for j in range(n):
            q=(j+1)%n;s.q([pt(0,j),pt(0,q),pt(N[q],q),pt(N[j],j)],ped,b+d*h*.3);s.q([pt(N[j],j,1.1),pt(N[q],q,1.1),pt(.97,q),pt(.97,j)],neve if topo else ped,b+d*h*.7)
    s.osso('raiz',None,(0,24,0)).osso('corpo','raiz',(0,4,0))
    rocha((0,5.6,0),(11,6,8.5),esc_);rocha((0,.4,-.6),(15,7.5,10.5));rocha((0,-5.4,-.4),(20,8.4,12),ped,.2,9)
    for l in(-1,1):rocha((l*5.4,-6.4,-4.4),(8.4,7,5.4),ped,l*.3);rocha((l*8.6,-9.6,1),(8.5,6.4,9),ped,l*.5);s.bola((l*8.8,-12.2,1),(4.4,1.5,4.6),musgo,9,3)
    for x,y in((-2.2,-3),(1.8,-1.4),(-.4,1.4)):rocha((x,y,-5.6),(3.4,3.2,2.),esc_)
    # o miolo aceso aparece nas frestas do peito
    s.bola((0,-2.6,-4.6),(2.5,2.9,2.6),luz,9,6)
    for a in range(9):t=a*.7;s.tubo([(2.2*cos(t),-2.6+2.4*sin(t),-5.9),(4.6*cos(t+.15),-2.6+4.4*sin(t+.15),-6.3),(7.2*cos(t+.3),-2.8+6.*sin(t+.3),-5.5)],[.5,.34,.06],luz,5)
    s.tubo([(3.2*cos(t),-2.6+3.5*sin(t),-6.4) for t in np.linspace(0,2*pi,10)],.7,ouro,5,False,cima=(0,0,1))
    # a serra
    s.osso('serra','corpo',(0,-6,5))
    for x,y,z,h,r,gx,gz in((0,-8,6.4,20,5.8,0,.35),(-6.4,-8,5.6,14.5,4.6,-.32,.4),(6.6,-7.6,5.4,16.5,4.9,.34,.4),(-10.6,-6.4,3.6,9.5,3.4,-.6,.3),(10.8,-6,3.8,8.5,3.2,.65,.3),(-2.8,-3.4,8.6,10.5,4.2,-.12,.8),(3.8,-2.6,8.4,9,3.9,.2,.85),(0,3.,4.6,8.5,3.8,0,1.)):pico((x,y,z),h,r,(gx,-1,gz))
    for x,y,z,h in((-9.6,-13.2,-1.4,5.2),(-7.2,-13.4,-2.8,3.8),(9.4,-13.2,-1.8,4.6),(11.6,-12.4,.6,3.6),(-11.4,-12.4,1.2,3.4)): # pinheiros nos ombros
        s.tubo([(x,y+1,z),(x,y-1,z)],[.4,.3],tronco,5)
        for k in range(3):s.tubo([(x,y-.4-k*h*.27,z),(x,y-.4-k*h*.27-h*.45,z)],[1.55-.38*k,.05],musgo,6)
    # cabeça: um bloco baixo com sobrancelha pesada
    s.osso('cabeca','corpo',(0,-9,-5));rocha((0,-11.2,-6.6),(7.6,7.2,6.8),ped,.1,8);rocha((0,-12.8,-9.2),(8.2,2.2,3.),ped,0,6);rocha((0,-8.4,-8.4),(6.6,3.,4.4),esc_,0,7);s.bola((0,-14.6,-6.4),(3.4,1.2,3.2),neve,9,3)
    for l in(-1,1):s.caixa((l*1.75,-11.2,-10.1),(1.7,.9,.7),luz,rz(l*.16));pico((l*2.6,-13.6,-6),4.6,1.5,(l*.5,-1,.1));s.tubo([(l*1.4,-7.6,-10.4),(l*1.6,-5.4,-10.2),(l*1.1,-3.4,-9.4)],[.9,.7,.1],musgo,5)
    s.tubo([(0,-7.4,-10.6),(.2,-4.6,-10.6),(-.2,-1.6,-9.6)],[1.1,.8,.1],musgo,5)
    for l,nm in((-1,'braco_direito'),(1,'braco_esquerdo')):
        x=l*13.6;s.osso(nm,'corpo',(x,-7.4,0));rocha((x,-6.4,0),(7.4,7.4,7.6),ped,l*.4);pico((x+l*2.4,-8.6,.6),6.4,2.6,(l*.9,-1,.1));rocha((x+l*.4,-.6,0),(5.4,6.6,5.8),esc_,l*.2);s.bola((x+l*.4,2.8,0),(2.1,1.7,2.1),luz,8,4);rocha((x+l*.9,7.6,-.4),(8.2,10,8.6),ped,l*.3,8);s.tubo([(x+l*.9+4.3*cos(t),4.6,-.4+4.4*sin(t)) for t in np.linspace(0,2*pi,11)],.8,ouro,5,False,cima=(0,1,0));rocha((x+l*.9,14.4,-1),(9.6,7,9.6),ped,l*.1,8)
        for k in range(4):rocha((x+l*.9-3.4+k*2.25,17,-4.6),(2.2,3.6,3.2),esc_,0,6)
        s.bola((x-l*.6,4.4,2.4),(3.,1.6,2.4),musgo,7,3)
    for l,nm in((-1,'perna_direita'),(1,'perna_esquerda')):
        x=l*5.6;s.osso(nm,'raiz',(x,8.4,0));rocha((x,10.6,0),(7,6.4,7.4),esc_,l*.2);s.bola((x,14.2,-1.6),(2.4,1.7,2.2),luz,8,4);rocha((x,17.4,0),(7.8,7.4,8),ped,l*.3,8);rocha((x,22,-1),(9.4,4.2,10.4),ped,0,8)
        for k in(-1,0,1):rocha((x+k*2.7,22.7,-6),(2.5,2.6,2.8),esc_,0,6)
        s.bola((x+l*1.6,13.6,2.2),(2.6,1.4,2.2),musgo,7,3)
    return s
# ---------- Abismo: um olho sem dono dentro de uma couraça partida, com braços finos demais e uma cauda de nada ----------
def abismo():
    s=Corpo(103);casca=s.cor('casca','0a0c18 141a2c 222c44 36486a','metal');dentro=s.cor('carne','1a0a2c 2c1248 441e68','musgo');br=s.cor('branco','8ab4b8 c0dcd8 eefaf4','musgo');luz=s.cor('luz','14b8a8 60f0dc e0fff8','luz',True);pup=s.cor('pupila','010103 04040a','liso');roxo=s.cor('roxo','6a2cd8 a86cff ecd8ff','luz',True);osso=s.cor('osso','3a4a5c 5e7488 94aab8 d0e0e4','osso');prata=s.cor('prata','4a5468 7a869c b4c0d0 eaf2fa','metal')
    s.osso('raiz',None,(0,24,0)).osso('corpo','raiz',(0,-4,0));c=V(0,-4,0)
    s.bola(c,(7.4,7.4,7.2),dentro,14,10)
    # o olho
    s.osso('cabeca','corpo',(0,-4,0));s.bola(c+V(0,0,-1.6),(6.6,6.4,6.4),br,16,11);f=c+V(0,0,-7.2);disco=lambda z,R,m:[s.q([f+V(0,0,z),f+V(cos(a)*R,sin(a)*R,z+.02),f+V(cos(a+.4)*R,sin(a+.4)*R,z+.02),f+V(0,0,z)+V(.01,0,0)],m,c) for a in np.arange(0,2*pi,.3927)]
    for z,R,m in((-8.2,4.6,luz),(-8.5,3.6,roxo),(-8.8,2.7,pup)):s.bola(c+V(0,0,z+1.1),(R,R,1.1),m,16,6)
    s.caixa(c+V(0,0,-8.75),(.9,4.6,.5),luz)
    for k in range(10):t=k*2*pi/10+.2;P=[c+V(cos(t+.12*q)*sin(1.05+q*.34)*6.85,sin(t+.12*q)*sin(1.05+q*.34)*6.65,-1.6-cos(1.05+q*.34)*6.65) for q in range(4)];s.tubo(P,[.14,.26,.3,.2],roxo,4)
    # pálpebras de couraça, quebradas nas bordas
    s.em('corpo')
    for y0,y1,m_ in((1.25,2.7,-1),(1.25,2.7,1)):
        for k in range(9):
            a=-1.35+k*.3375;ds=s.r.uniform(-.12,.14);G=[[c+V(sin(b)*sin(e)*8.6,m_*cos(e)*8.6,-cos(b)*sin(e)*8.4) for b in(a-.165,a+.165)] for e in np.linspace(.08,1.18+ds+.22*abs(a)*.2,5)];s.pano(G,casca,casca,c);s.tubo([(g[0]+g[1])/2 for g in G[-2:]],[.3,.55],prata,4)
    for k in range(12): # placas de trás, com espinhos
        a=1.75+k*.255;G=[[c+V(sin(b)*sin(e)*8.8,-cos(e)*8.8,-cos(b)*sin(e)*8.6) for b in(a-.135,a+.135)] for e in np.linspace(.5,2.6,6)];s.pano(G,casca,None,c)
        if k%2==0:
            for e in(.9,1.55,2.2):d=V(sin(a)*sin(e),-cos(e),-cos(a)*sin(e));s.tubo([c+d*8.4,c+d*(12.5+2*(e==1.55))+V(0,-1.2,0)],[1.05,.06],casca,5);s.bola(c+d*8.7,1.25,prata,6,3)
    for k in range(5):t=-pi/2+(k-2)*.42;h=(5.5,8,11,8,5.5)[k];b=c+V(cos(t)*8.2,sin(t)*8.2,.6);d=V(cos(t)*.7,sin(t),.22);[s.gume([b+d*h*q for q in(0,.35,.7,1)],[1.9,2.2,1.3,.08],.5,casca,luz,[V(-sin(t)*w,cos(t)*w,0)]*4,.62) for w in(-1,1)]
    # anéis partidos
    s.osso('halo','corpo',(0,-4,0))
    for R,inc,m in((13.6,.32,prata),(16.4,-.42,casca)):
        for a0 in np.arange(0,2*pi,2*pi/3):
            Q=rx(inc);P=[c+Q@V(cos(t)*R,0,sin(t)*R) for t in np.linspace(a0+.22,a0+1.86,12)];s.tubo(P,[.12,.6]+[.75]*8+[.6,.12],m,5,cima=(0,1,0))
            for q in(3,6,9):d=nz(P[q]-c);s.tubo([P[q],P[q]+d*2.6],[.7,.06],m,4);s.bola(P[q],.62,luz if q==6 else roxo,6,3)
    # quatro braços compridos com garras
    for i,(l,nm,y,z,g) in enumerate(((-1,'braco_direito',-1.5,.5,0),(1,'braco_esquerdo',-1.5,.5,0),(-1,'garra_d',2.2,3,1),(1,'garra_e',2.2,3,1))):
        o=c+V(l*7.6,y+3,z);s.osso(nm,'corpo',tuple(o),(0,0,-l*(16 if g==0 else 38)));s.bola(o,1.9,casca,8,5);L=(11,10) if g==0 else(8.5,8);j=o+V(l*.6,L[0],1.2);e=j+V(0,L[1],-2.4);s.longo(o,j,.75,osso,1.5);s.bola(j,1.25,luz,7,4);s.longo(j,e,.62,osso,1.5)
        for a,b in((.2,.45),(.55,.8)):s.tubo([j+(e-j)*a,j+(e-j)*b],[1.5,1.25],casca,7);s.tubo([j+(e-j)*(b-.03),j+(e-j)*b],1.5,prata,7)
        s.bola(e,1.2,osso,7,4)
        for k in range(4):x=(k-1.5)*1.05;P=[e,e+V(x*1.2,2.2,-.6),e+V(x*1.9,4.6,-.9),e+V(x*1.8,7.4,-2.4)];s.longo(P[0],P[1],.42,osso,1.4);s.longo(P[1],P[2],.36,osso,1.4);s.tubo([P[2],P[3]],[.5,.04],luz if g==0 else casca,5)
    # a cauda se desfaz em farrapos e estilhaços
    pai='corpo'
    for i in range(4):
        y=2.6+i*5;s.osso(f'cauda{i}',pai,(0,y,1.4+i*.5));pai=f'cauda{i}';R=4.8-1.15*i
        for k in range(9):a=k*2*pi/9+i*.35;f=5.8+s.r.uniform(-.6,1.6);G=[[V((R-1.1*h)*cos(a+o*(1-.3*h)),y+f*h,1.4+i*.5+(R-1.1*h)*sin(a+o*(1-.3*h))) for o in(-.38,0,.38)] for h in(0,.4,.75,1)];s.pano(G,dentro if k%2 else casca,dentro,(0,y+3,1.5))
        for k in range(4):a=k*pi/2+i;q=V((R+1.6)*cos(a),y+2.6,(R+1.6)*sin(a)+1.5);s.bola(q,(.7,1.3,.5),roxo if k%2 else luz,5,3,rz(a))
    return s
def todos():
    print('guardiões',*(f().fecha('guarda_'+n) for n,f in dict(aurora=aurora,mares=mares,montanhas=montanhas,abismo=abismo).items()))
if __name__=='__main__':todos()
