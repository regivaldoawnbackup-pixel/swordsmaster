"""Trilhas originais das lutas, compostas e sintetizadas aqui (sem amostras de ninguém). Rode uma vez: grava em arte/musica."""
import numpy as np,os,subprocess,wave,sys
from scipy.signal import butter,sosfilt,fftconvolve
T=44100;SAI=os.path.dirname(os.path.abspath(__file__))+'/../arte/musica/';R=np.random.default_rng(11)
N={'c':0,'c#':1,'d':2,'d#':3,'e':4,'f':5,'f#':6,'g':7,'g#':8,'a':9,'a#':10,'b':11}
def m(n):return 12*(int(n[-1])+1)+N[n[:-1]]
hz=lambda k:440*2**((k-69)/12)
def filtro(x,f,t,o=2):return sosfilt(butter(o,np.clip(f,20,T/2-300),t,fs=T,output='sos'),x)
def serra(f,n,fase=0):
    d=f/T;p=(fase+d*np.arange(n))%1;y=2*p-1
    a=p<d;x=p[a]/d;y[a]-=x+x-x*x-1;a=p>1-d;x=(p[a]-1)/d;y[a]-=x*x+x+x+1
    return y
def bloco(f,n,k,des):return sum(serra(f*(1+des*(i-(k-1)/2)/(k-1)),n,R.random()) for i in range(k))/k**.5
def forma(n,at,so,cai=0):
    x=np.arange(n)/T;e=np.minimum(1,x/at)*np.minimum(1,(n/T-x)/so).clip(0);return e*np.exp(-cai*x)
G={}
def guarda(f):
    def g(*a):
        k=(f.__name__,)+a
        if k not in G:G[k]=f(*a)
        return G[k]
    return g
@guarda
def corda(k,s): # arco curto
    n=int(T*(s+.09));x=bloco(hz(k),n,5,.009);return filtro(x,min(5200,hz(k)*7),'low')*forma(n,.006,.08,5.5)+R.standard_normal(n)*.02*forma(n,.002,.05,60)
@guarda
def longa(k,s): # cordas seguradas
    n=int(T*(s+.35));x=bloco(hz(k),n,7,.012);return filtro(x,min(3600,hz(k)*5),'low')*forma(n,.16,.35)
@guarda
def metal(k,s): # trompas e trombones
    n=int(T*(s+.12));x=bloco(hz(k),n,4,.006);a=filtro(x,hz(k)*2.2+200,'low');b=filtro(x,min(6500,hz(k)*8+800),'low');t=np.arange(n)/T
    q=np.minimum(1,t/.07)*np.exp(-1.1*t);return (a*(1-q*.75)+b*q*.75)*forma(n,.028,.11)*1.1
@guarda
def coro(k,s):
    n=int(T*(s+.5));t=np.arange(n)/T;o=np.zeros(n)
    for i in range(5):
        f=hz(k)*(1+.004*(i-2))*(1+.006*np.sin(2*np.pi*(4.7+.3*i)*t+i)*np.minimum(1,t));p=np.cumsum(f)/T+R.random();o+=2*(p%1)-1
    v=filtro(o,[560,800],'band')*1.6+filtro(o,[980,1300],'band')*1.1+filtro(o,[2400,3100],'band')*.5+filtro(o,350,'low')*.5
    return v*forma(n,.22,.5)*.7
@guarda
def baixo(k,s):
    n=int(T*(s+.05));t=np.arange(n)/T;f=hz(k);return (np.tanh(1.8*(np.sin(2*np.pi*f*t)+.5*filtro(serra(f,n),f*6,'low')))*forma(n,.006,.05,1.6))
@guarda
def solo(k,s): # violino elétrico, canta por cima
    n=int(T*(s+.18));t=np.arange(n)/T;f=hz(k)*(1+.007*np.sin(2*np.pi*5.6*t)*np.clip(t*3-.25,0,1));p=np.cumsum(f)/T
    x=sum(2*((p*(1+d)+R.random())%1)-1 for d in(-.002,0,.0025));x=np.tanh(filtro(x,[250,4200],'band')*1.3);return x*forma(n,.045,.16)*.62
@guarda
def sino(k,s):
    n=int(T*(s+1.2));t=np.arange(n)/T;f=hz(k);return sum(a*np.sin(2*np.pi*f*q*t)*np.exp(-c*t) for q,a,c in((1,1,2.2),(2.76,.45,3.4),(5.4,.22,5),(8.9,.1,8)))*forma(n,.002,.1)*.6
@guarda
def taiko(g):
    n=int(T*.9);t=np.arange(n)/T;f=np.interp(t,(0,.05,.3),(150*g,72*g,48*g));return np.tanh((np.sin(2*np.pi*np.cumsum(f)/T)*np.exp(-5.5*t)*1.6+filtro(R.standard_normal(n),900,'low')*np.exp(-38*t)*1.4))
@guarda
def caixa():
    n=int(T*.28);t=np.arange(n)/T;return filtro(R.standard_normal(n),[900,7500],'band')*np.exp(-17*t)*.9+np.sin(2*np.pi*190*t)*np.exp(-26*t)*.6
@guarda
def prato(s):
    n=int(T*s);t=np.arange(n)/T;return filtro(R.standard_normal(n),5200,'high')*np.exp(-3.4*t/s)*np.minimum(1,t/.004)*.55
@guarda
def chimbal():
    n=int(T*.06);t=np.arange(n)/T;return filtro(R.standard_normal(n),8000,'high')*np.exp(-70*t)*.5
@guarda
def bigorna(g):
    n=int(T*1.1);t=np.arange(n)/T;return sum(a*np.sin(2*np.pi*f*g*t+i)*np.exp(-c*t) for i,(f,a,c) in enumerate(((1130,.8,7),(1876,.9,6),(2950,.7,8),(4210,.6,10),(5470,.4,13),(6900,.3,18))))*.55+filtro(R.standard_normal(n),3000,'high')*np.exp(-90*t)*.8
@guarda
def subida(s):
    n=int(T*s);t=np.arange(n)/n;x=R.standard_normal(n);return (filtro(x,1200,'low')*(1-t)+filtro(x,3000,'high')*t)*t**2.5*.6
class Mesa:
    def __init__(s,bpm,comp):s.b=60/bpm;s.n=int(T*s.b*4*comp);s.v={};s.comp=comp
    def poe(s,canal,onda,batida,vol=1,pan=0):
        i=int(T*s.b*batida)%s.n;c=s.v.setdefault(canal,np.zeros((2,s.n)));p=(pan+1)*np.pi/4;x=onda*vol
        while len(x): # o que passa do fim volta para o começo: o laço não tem emenda
            q=min(len(x),s.n-i);c[0,i:i+q]+=x[:q]*np.cos(p)*1.41;c[1,i:i+q]+=x[:q]*np.sin(p)*1.41;x=x[q:];i=0
    def canta(s,canal,inst,notas,de,vol=1,pan=0,sobe=0,corta=.94):
        b=de
        for q in notas.split():
            k,d=q.split(':');d=eval(d)
            if k!='-':
                for z in k.split('+'):s.poe(canal,inst(m(z)+sobe,round(d*s.b*corta,4)),b,vol,pan)
            b+=d
        return b
    def fecha(s,nome,mix,sala=2.4,quanto=.2):
        ir=np.stack([filtro(R.standard_normal(int(T*sala)),5200,'low') for _ in range(2)])*np.exp(-6.2*np.arange(int(T*sala))/T/sala);ir/=np.sqrt((ir**2).sum(1,keepdims=True))
        seco=np.zeros((2,s.n));mol=np.zeros((2,s.n))
        for c,(v,e) in mix.items():
            if c in s.v:x=s.v[c];x=x/np.sqrt((x**2).mean()+1e-9)*.1*v;seco+=x;mol+=x*e
        w=np.stack([fftconvolve(np.concatenate([mol[i],mol[i]]),ir[i])[s.n:2*s.n] for i in range(2)])
        x=seco+w*quanto*2.2;x=np.stack([filtro(np.concatenate([c,c]),32,'high')[s.n:] for c in x])
        x=np.tanh(x/np.percentile(np.abs(x),99.7)*1.05)*.82
        os.makedirs(SAI,exist_ok=True);f='/tmp/mus.wav'
        with wave.open(f,'wb') as o:o.setnchannels(2);o.setsampwidth(2);o.setframerate(T);o.writeframes((x.T*32767).astype('<i2').tobytes())
        subprocess.run(['ffmpeg','-y','-loglevel','error','-i',f,'-c:a','libvorbis','-q:a','2.5','-map_metadata','-1',SAI+nome+'.ogg'],check=True);print(nome,round(s.n/T,1),'s',os.path.getsize(SAI+nome+'.ogg')//1024,'KB')
def tambores(z,c0,c1,jeito,vol=1,forte=True):
    for c in range(c0,c1):
        for i,x in enumerate(jeito):
            b=c*4+i*4/len(jeito)
            if x in'XO':z.poe('tambor',taiko(1.0),b,vol)
            if x in'xo':z.poe('tambor',taiko(1.45),b,vol*.6,.3 if i%2 else -.3)
            if x in's':z.poe('caixa',caixa(),b,vol*.9,.1)
        if forte:
            for i in range(8):z.poe('chimbal',chimbal(),c*4+i*.5,.7 if i%2 else .4,.35)
def ostinato(z,canal,inst,ac,padrao,de,comp,vol=1,pan=0,passo=.25):
    """ac: notas do acorde, de baixo para cima; padrao: índice de cada semicolcheia, ponto é pausa."""
    for c in range(comp):
        a=[m(x) for x in ac[c%len(ac)].split()]
        for i in range(int(4/passo)):
            q=padrao[i%len(padrao)]
            if q=='.':continue
            z.poe(canal,inst(a[int(q)%len(a)]+12*(int(q)//len(a)),round(z.b*passo*.8,4)),de*4+c*4+i*passo,vol*(1.25 if i%4==0 else .85),pan)
def acordes(z,canal,inst,ac,de,dura=4,vol=1,espalha=.5):
    for c,a in enumerate(ac):
        n=a.split()
        for i,k in enumerate(n):z.poe(canal,inst(m(k),round(dura*z.b,4)),de*4+c*dura,vol,(i/(max(1,len(n)-1))-.5)*2*espalha)
def graves(z,l,de,jeito='x.xx.xx.',vol=1):
    for c,k in enumerate(l):
        for i,x in enumerate(jeito):
            if x!='.':z.poe('baixo',baixo(m(k)+(12 if x=='o' else 0),round(z.b*4/len(jeito)*.9,4)),de*4+c*4+i*4/len(jeito),vol)
# ---------- Aço: mundo normal, ré menor, marcial ----------
def aco():
    z=Mesa(152,40);A=['d3 a3 d4 f4','a#2 f3 a#3 d4','c3 g3 c4 e4','a2 e3 a3 c#4'];B=['d3 a3 d4 f4','f3 c4 f4 a4','g3 d4 g4 a#4','a2 e3 a3 c#4'];ga=['d2','a#1','c2','a1'];gb=['d2','f2','g1','a1']
    p='0212021202120312';ostinato(z,'corda',corda,A,p,0,16);ostinato(z,'corda',corda,B,p,16,8);ostinato(z,'corda',corda,A,'0.2.1.2.0.2.3.2.',24,8,.8);ostinato(z,'corda',corda,B,p,32,8)
    graves(z,ga*4,0);graves(z,gb*2,16);graves(z,ga*2,24,'x...x...');graves(z,gb*2,32,'x.xox.xo')
    tambores(z,0,4,'X...x...X...x.x.');tambores(z,4,8,'X..xs..xX.x.s.xx');tambores(z,8,24,'X.x.s.x.X.xxs.xx');tambores(z,24,32,'X.......s.......',.9,False);tambores(z,32,40,'X.xxs.x.X.xxsxxx')
    t1='d4:1.5 a4:1.5 g4:1 f4:1.5 g4:.5 a4:2 a#4:1.5 a4:.5 g4:1 e4:1 a4:3 -:1 d5:1.5 c5:.5 a#4:1 a4:1 g4:1.5 f4:.5 g4:1 a4:1 a#4:1 g4:1 e4:1 c#4:1 d4:3 -:1'
    z.canta('metal',metal,t1,32,1,-.2);z.canta('metal',metal,t1,32,.7,.25,-12)
    t2='a4:2 f4:1 a4:1 c5:2 a4:2 d5:1.5 c5:.5 a#4:1 g4:1 e4:2 a4:2 f5:2 e5:1 d5:1 c5:2 f5:2 g5:1.5 f5:.5 d5:1 a#4:1 a4:1 c#5:1 e5:2'
    z.canta('metal',metal,t2,64,1,-.15);z.canta('solo',solo,t2,64,.8,.2,12);acordes(z,'coro',coro,['d4 f4 a4','c4 f4 a4','d4 g4 a#4','c#4 e4 a4']*2,16,4,.8)
    acordes(z,'coro',coro,['d4 f4 a4','d4 f4 a#4','c4 e4 g4','c#4 e4 a4']*2,24);acordes(z,'longa',longa,['d3 a3 f4','a#2 a#3 f4','c3 g3 e4','a2 a3 e4']*2,24,4,.9);z.canta('solo',solo,'d5:3 e5:1 f5:2 d5:2 e5:3 g5:1 e5:4 a5:3 g5:1 f5:2 a#5:2 a5:2 g5:1 e5:1 a5:4',96,1,.1)
    t3=t2;z.canta('metal',metal,t3,128,1.1,-.2);z.canta('metal',metal,t3,128,.8,.3,-12);z.canta('solo',solo,t3,128,1,.1,12);acordes(z,'coro',coro,['d4 f4 a4 d5','c4 f4 a4 c5','d4 g4 a#4 d5','c#4 e4 a4 c#5']*2,32)
    for b in(16,32,64,96,128,144):z.poe('prato',prato(2.6),b,1,.2)
    for b in(28,60,92,124):z.poe('prato',subida(z.b*4),b,.9)
    z.fecha('musica_aco',dict(corda=(1.0,.6),baixo=(1.1,.1),tambor=(1.5,.35),caixa=(.62,.4),chimbal=(.22,.2),metal=(1.25,.7),solo=(.8,.8),coro=(.95,1),longa=(.8,.9),prato=(.5,.7)))
# ---------- Brasa: Nether, mi frígio, pesado e arrastado ----------
def brasa():
    z=Mesa(118,32);A=['e2 b2 e3','f2 c3 f3','e2 b2 e3','d2 a2 d3'];p='0.00.0.20.00.12.'
    for c in range(32):z.poe('tambor',taiko(.8),c*4,1.3)
    ostinato(z,'corda',corda,['e3 b3 e4 f4','f3 c4 f4 g4','e3 b3 e4 g4','d3 a3 d4 f4'],'0010020100300210',4,20,1,-.2);ostinato(z,'corda',corda,['e3 b3 e4 f4','f3 c4 f4 g4','g3 d4 g4 a#4','f3 c4 f4 a4'],'0210021003210321',24,8,1.1,-.2)
    graves(z,['e1','f1','e1','d1']*6,0,'x.xx.x.xx.xx.xo.');graves(z,['e1','f1','g1','f1']*2,24,'x.xx.x.xx.xx.xo.')
    tambores(z,0,8,'X..x..x.X..x.xx.',1,False);tambores(z,8,24,'X..xs.x.X.xxs.xx',1.1);tambores(z,24,32,'X.xxs.xxXxxxsxxx',1.15)
    for c in range(2,32,2):z.poe('bigorna',bigorna(.7),c*4+2,.8,.4)
    t='e4:3 f4:1 e4:2 b3:2 f4:3 g4:1 f4:2 c4:2 g4:2 f4:1 e4:1 b4:3 a4:1 a4:2 f4:2 d4:4';z.canta('metal',metal,t,32,1.1,-.2,-12);z.canta('metal',metal,t,32,.9,.2)
    acordes(z,'coro',coro,['e3 b3 e4','f3 c4 f4','e3 b3 g4','d3 a3 f4']*2,8,4,1);t2='b4:1 c5:1 b4:1 g4:1 e4:3 -:1 c5:1 d5:1 c5:1 a4:1 f4:3 -:1 e5:1.5 d5:.5 b4:1 g4:1 b4:2 e5:2 f5:2 d5:1 a4:1 e5:4'
    z.canta('solo',solo,t2,64,1,.15);z.canta('metal',metal,t2,64,.9,-.2,-12);acordes(z,'longa',longa,['e3 g3 b3','f3 a3 c4','e3 g3 b3','d3 f3 a3']*2,16,4,.9)
    t3='e5:2 f5:1 e5:1 b4:4 f5:2 g5:1 f5:1 c5:4 g5:2 f5:1 d5:1 a#5:3 a5:1 a5:2 f5:2 c5:2 f5:2';z.canta('solo',solo,t3,96,1.1,.1);z.canta('metal',metal,t3,96,1.1,-.25,-12);z.canta('metal',metal,t3,96,.9,.25,-24);acordes(z,'coro',coro,['e4 g4 b4','f4 a4 c5','g4 a#4 d5','f4 a4 c5']*2,24,4,1.1)
    for b in(32,64,96,112):z.poe('prato',prato(3),b,1,-.2)
    for b in(28,60,92,124):z.poe('prato',subida(z.b*4),b,1)
    z.fecha('musica_brasa',dict(corda=(.9,.5),baixo=(1.35,.05),tambor=(1.7,.35),caixa=(.6,.45),chimbal=(.18,.2),bigorna=(.42,.7),metal=(1.35,.6),solo=(.75,.8),coro=(1,1),longa=(.7,.9),prato=(.5,.7)),2.8,.22)
# ---------- Vazio: End, fá sustenido menor, compasso flutuante e coro ----------
def vazio():
    z=Mesa(136,40);A=['f#3 c#4 f#4 a4','d3 a3 d4 f#4','e3 b3 e4 g#4','c#3 g#3 c#4 f4'];B=['b2 f#3 b3 d4','f#3 c#4 f#4 a4','g#2 d#3 g#3 b3','c#3 g#3 c#4 f4']
    ostinato(z,'sino',sino,['f#5 a5 c#6 g#5','f#5 a5 d6 e5','g#5 b5 e6 f#5','g#5 b5 c#6 f5'],'0.1.2.3.1.2.3.1.',0,40,.7,.3);acordes(z,'longa',longa,A*2,0,4,1);acordes(z,'coro',coro,['f#3 c#4 a4','d3 a3 f#4','e3 b3 g#4','c#3 g#3 f4']*2,0,4,.8)
    ostinato(z,'corda',corda,A,'0120123012013210',8,16,1,-.2);ostinato(z,'corda',corda,B,'0123012301230321',24,16,1.05,-.2)
    graves(z,['f#1','d1','e1','c#1']*4,8,'x..x..x.x..x..x.');graves(z,['b1','f#1','g#1','c#1']*4,24,'x.xx.xx.x.xx.xxo')
    tambores(z,4,8,'X.......x.......',.8,False);tambores(z,8,24,'X..x..x.s..x..x.');tambores(z,24,40,'X.xx.xx.s.xx.xxx',1.1)
    t='c#5:3 a4:1 f#4:4 d5:3 c#5:1 a4:4 b4:3 c#5:1 e5:2 g#4:2 f5:2 c#5:2 g#4:4';z.canta('solo',solo,t,48,1,.1);z.canta('metal',metal,t,64,1,-.2);z.canta('solo',solo,t,64,.8,.2,12)
    t2='d5:1.5 c#5:.5 b4:2 f#5:2 d5:2 c#5:1.5 b4:.5 a4:2 c#5:4 d#5:1.5 c#5:.5 b4:2 g#5:2 d#5:2 f5:2 g#5:1 f5:1 c#6:4';acordes(z,'coro',coro,['b3 d4 f#4 b4','a3 c#4 f#4 a4','g#3 b3 d#4 g#4','g#3 c#4 f4 g#4']*4,24,4,1)
    for b in(96,128):z.canta('metal',metal,t2,b,1.1,-.25);z.canta('metal',metal,t2,b,.8,.3,-12)
    z.canta('solo',solo,t2,128,1.1,.1,12)
    for b in(32,64,96,128):z.poe('prato',prato(3.2),b,1,.2)
    for b in(28,60,92,124,156):z.poe('prato',subida(z.b*4),b,.9)
    z.fecha('musica_vazio',dict(sino=(.5,1),corda=(.95,.6),baixo=(1.15,.1),tambor=(1.45,.4),caixa=(.55,.5),chimbal=(.2,.2),metal=(1.2,.7),solo=(.85,.9),coro=(1.15,1),longa=(.8,1),prato=(.5,.7)),3.4,.28)
# ---------- Forja: o último chefe, dó menor, marteladas no compasso e tema em três partes ----------
def forja():
    z=Mesa(160,56);A=['c3 g3 c4 d#4','g#2 d#3 g#3 c4','f3 c4 f4 g#4','g2 d3 g3 b3'];B=['g#2 d#3 g#3 c4','a#2 f3 a#3 d4','c3 g3 c4 d#4','g2 d3 g3 b3'];C=['f3 c4 f4 g#4','c3 g3 c4 d#4','g#2 d#3 g#3 c4','g2 d3 g3 b3']
    for c in range(56):
        if c<8 or c%2==0 or c>=40:z.poe('bigorna',bigorna(.8),c*4+1,1,-.35);z.poe('bigorna',bigorna(1.0),c*4+3,.8,.35)
    ostinato(z,'corda',corda,A,'0123012001230321',4,20,1,-.15);ostinato(z,'corda',corda,B,'0212021203120321',24,8,1,-.15);ostinato(z,'corda',corda,A,'0...1...2...1...',32,8,.8,-.15);ostinato(z,'corda',corda,C,'0123321001233210',40,16,1.1,-.15)
    graves(z,['c2','g#1','f1','g1']*6,0,'x.xx.xx.');graves(z,['g#1','a#1','c2','g1']*2,24,'x.xx.xx.');graves(z,['c2','g#1','f1','g1']*2,32,'x.......');graves(z,['f1','c2','g#1','g1']*4,40,'x.xox.xo')
    tambores(z,0,4,'X...x...X...x.xx',1,False);tambores(z,4,8,'X.x.s.x.X.x.s.xx');tambores(z,8,32,'X.xxs.x.X.xxs.xx',1.05);tambores(z,32,40,'X...............',1,False);tambores(z,40,56,'XxxxsxxxXxxxsxxx',1.05)
    t='c4:1 d#4:.5 f4:.5 g4:2 c5:1.5 a#4:.5 g#4:2 g#4:1 f4:1 c5:1 g#4:1 g4:3 -:1 c4:1 d#4:.5 f4:.5 g4:2 d#5:1.5 d5:.5 c5:2 f5:1 d#5:1 c5:1 g#4:1 b4:3 -:1'
    z.canta('metal',metal,t,32,1.1,-.2);z.canta('metal',metal,t,32,.9,.25,-12);z.canta('solo',solo,t,64,1,.1,12);z.canta('metal',metal,t,64,1.1,-.2);acordes(z,'coro',coro,['c4 d#4 g4','c4 d#4 g#4','c4 f4 g#4','b3 d4 g4']*2,16,4,1)
    t2='d#5:3 c5:1 g#4:4 f5:3 d5:1 a#4:4 g5:3 f5:1 d#5:2 c5:2 d5:2 b4:2 g4:4';z.canta('solo',solo,t2,96,1.1,.1);z.canta('metal',metal,t2,112,1.1,-.2);z.canta('solo',solo,t2,112,1,.15,12);acordes(z,'coro',coro,['g#3 c4 d#4 g#4','a#3 d4 f4 a#4','c4 d#4 g4 c5','b3 d4 g4 b4']*2,24,4,1.1)
    acordes(z,'coro',coro,['c4 g4 d#5','c4 g#4 d#5','c4 f4 c5','b3 g4 d5']*2,32,4,1.2);acordes(z,'longa',longa,['c3 g3 d#4','g#2 d#3 c4','f3 c4 g#4','g2 d3 b3']*2,32,4,1);z.canta('sino',sino,'c5:2 g5:2 d#5:4 c5:2 g#5:2 g5:4 f5:2 c6:2 g#5:4 g5:2 b5:2 d6:4 '*2,128,1,.2)
    t3='f5:1 g5:.5 g#5:.5 c6:2 g#5:1 f5:1 d#5:1 f5:.5 g5:.5 c5:3 -:0 g#5:1 g5:.5 f5:.5 d#5:2 c5:1 d#5:1 d5:1 d#5:.5 f5:.5 g5:3'
    for i,b in enumerate((160,176,192,208)):
        z.canta('metal',metal,t3,b,1.15,-.25,-12);z.canta('metal',metal,t3,b,.9,.3,-24)
        z.canta('solo',solo,t3,b,1.1,.1,0 if i%2==0 else 12)
    acordes(z,'coro',coro,['f4 g#4 c5','d#4 g4 c5','d#4 g#4 c5','d4 g4 b4']*4,40,4,1.2)
    for b in(16,32,64,96,128,160,192):z.poe('prato',prato(3),b,1.1,.2)
    for b in(28,60,92,156,188,220):z.poe('prato',subida(z.b*4),b,1)
    z.fecha('musica_forja',dict(bigorna=(.6,.6),corda=(1,.6),baixo=(1.2,.1),tambor=(1.6,.35),caixa=(.62,.4),chimbal=(.18,.2),metal=(1.35,.7),solo=(.85,.85),coro=(1.15,1),longa=(.8,1),sino=(.5,1),prato=(.5,.7)),2.8,.24)
# ---------- Reino: o Rei Partido, mi menor; o coro pergunta e o metal responde, meio compasso atrasado ----------
def reino():
    z=Mesa(148,52);A=['e3 b3 e4 g4','c3 g3 c4 e4','a2 e3 a3 c4','b2 f#3 b3 d#4'];B=['g2 d3 g3 b3','d3 a3 d4 f#4','a2 e3 a3 c4','b2 f#3 b3 d#4'];C=['c3 g3 c4 e4','d3 a3 d4 f#4','e3 b3 e4 g4','e3 b3 e4 g4']
    acordes(z,'longa',longa,['e3 b3 g4','c3 g3 e4','a2 e3 c4','b2 f#3 d#4'],0,4,1);z.canta('sino',sino,'e5:2 b4:2 g5:3 f#5:1 e5:2 c5:2 d#5:4',0,1.1,.2);z.canta('sino',sino,'e5:2 b4:2 g5:3 f#5:1 e5:2 c5:2 d#5:4',2,.5,-.4,-12)
    ostinato(z,'corda',corda,A,'0321032103210321',4,16,1,-.2);ostinato(z,'corda',corda,B,'0213021302130213',20,8,1,-.2);ostinato(z,'corda',corda,A,'0..3..2.0..3..2.',28,8,.85,-.2);ostinato(z,'corda',corda,C,'0123210123210123',36,16,1.1,-.2)
    graves(z,['e2','c2','a1','b1']*4,4,'x..x..x.');graves(z,['g1','d2','a1','b1']*2,20,'x.xx.xx.');graves(z,['e2','c2','a1','b1']*2,28,'x.......');graves(z,['c2','d2','e2','e2']*4,36,'x.xx.xxo')
    tambores(z,0,4,'X...............',1,False);tambores(z,4,12,'X..x..X.s..x..x.');tambores(z,12,28,'X..xs.X.x.X.s.xx',1.05);tambores(z,28,36,'X.......X.......',1,False);tambores(z,36,52,'X.xxs.xxX.xxs.xx',1.1)
    t='e4:1.5 g4:.5 b4:2 a4:1 g4:1 e4:2 c5:1.5 b4:.5 a4:2 f#4:1 d#4:1 b3:2'
    for i,b in enumerate((16,32,48,64)):
        z.canta('coro',coro,t,b,1.25,-.1,0 if i<2 else 12)
        if i:z.canta('metal',metal,t,b+.5,.8,.3,-12)
    u='b4:3 d5:1 a4:3 f#4:1 e5:2 c5:2 d#5:4';z.canta('solo',solo,u,80,1.1,.1);z.canta('solo',solo,u,96,1.1,.1,12);z.canta('metal',metal,u,96,1,-.2);acordes(z,'coro',coro,['g3 b3 d4 g4','a3 d4 f#4 a4','a3 c4 e4 a4','b3 d#4 f#4 b4']*2,20,4,1)
    acordes(z,'coro',coro,['e4 g4 b4','c4 e4 g4','c4 e4 a4','b3 d#4 f#4']*2,28,4,1.2);acordes(z,'longa',longa,['e3 b3 g4','c3 g3 e4','a2 e3 c4','b2 f#3 d#4']*2,28,4,1);z.canta('sino',sino,'g5:3 b5:1 e6:4 c6:3 b5:1 a5:2 f#5:2 e5:3 g5:1 b5:4 a5:2 c6:2 d#6:4',112,1,.2)
    v='g5:1.5 f#5:.5 e5:2 a5:1.5 g5:.5 f#5:2 b5:2 g5:1 e5:1 b4:4'
    for i,b in enumerate((144,160,176,192)):
        z.canta('metal',metal,v,b,1.15,-.25,-12);z.canta('coro',coro,v,b,1,.1,-12);z.canta('solo',solo,v,b+(.5 if i%2 else 0),1.05,.15,0 if i<2 else 12);z.poe('sino',sino(m('e4'),4),b,1,.3)
    for b in(16,48,80,112,144,176):z.poe('prato',prato(3),b,1.1,.2)
    for b in(12,44,76,108,140,172):z.poe('prato',subida(z.b*4),b,1)
    z.fecha('musica_reino',dict(corda=(1,.6),baixo=(1.2,.1),tambor=(1.55,.38),caixa=(.6,.42),chimbal=(.18,.2),metal=(1.2,.75),solo=(.8,.9),coro=(1.45,1),longa=(.9,1),sino=(.62,1),prato=(.5,.7)),3.2,.28)
# ---------- Ferrugem: a vilã da campanha, lá menor; uma caixinha de música que perdeu notas, até a orquestra lembrar delas ----------
def ferrugem():
    z=Mesa(152,56);A=['a2 e3 a3 c4','f2 c3 f3 a3','d3 a3 d4 f4','e2 b2 e3 g#3'];B=['f2 c3 f3 a3','g2 d3 g3 b3','a2 e3 a3 c4','e2 b2 e3 g#3'];C=['d3 a3 d4 f4','a2 e3 a3 c4','f2 c3 f3 a3','e2 b2 e3 g#3']
    furada='a4:1 -:1 e5:2 -:2 b4:2 c5:1 -:1 f4:2 -:1 g#4:1 -:2';meia='a4:1 c5:1 e5:2 d5:1 -:1 b4:2 c5:1 a4:1 f4:2 -:1 g#4:1 b4:2';toda='a4:1 c5:1 e5:2 d5:1 c5:1 b4:2 c5:1 a4:1 f4:2 e4:1 g#4:1 b4:2'
    z.canta('sino',sino,furada,0,1.2,.2,12);z.canta('sino',sino,furada,16,1.2,-.2,12);z.canta('sino',sino,meia,48,.9,.2,12);z.canta('sino',sino,meia,64,.9,-.2,12);z.canta('sino',sino,furada,128,1.2,.1,12);z.canta('sino',sino,toda,144,1.2,.1,12)
    acordes(z,'longa',longa,['a2 e3 c4','f2 c3 a3','d3 a3 f4','e2 b2 g#3'],0,4,1);acordes(z,'longa',longa,['a2 e3 c4','f2 c3 a3','d3 a3 f4','e2 b2 g#3']*2,32,4,1)
    ostinato(z,'corda',corda,A,'0..1..2.0..1..3.',4,4,.8,-.2);ostinato(z,'corda',corda,A,'0123012001230321',8,12,1,-.2);ostinato(z,'corda',corda,B,'0212021203120321',20,12,1,-.2);ostinato(z,'corda',corda,C,'0123321001233210',40,16,1.1,-.2)
    for c in range(56):
        if 8<=c<32 and c%2==0 or c>=40:z.poe('bigorna',bigorna(.72),c*4+1,.9,-.35);z.poe('bigorna',bigorna(.9),c*4+2.5,.7,.35)
        if c<8 or 32<=c<40:z.poe('bigorna',bigorna(.55),c*4+3,.5,.4)
    graves(z,['a1','f1','d2','e1']*4,4,'x..x..x.');graves(z,['f1','g1','a1','e1']*3,20,'x.xx.xx.');graves(z,['a1','f1','d2','e1']*2,32,'x.......');graves(z,['d2','a1','f1','e1']*4,40,'x.xox.xo')
    tambores(z,4,8,'X.......X...x...',1,False);tambores(z,8,20,'X..x..X.s..x..x.');tambores(z,20,32,'X.xxs.x.X.x.s.xx',1.05);tambores(z,32,40,'X...............',1,False);tambores(z,40,56,'X.xxsxxxX.xxsxxx',1.1)
    # quem ela comeu responde: o metal repete a caixinha com os buracos em outro lugar
    z.canta('metal',metal,'a3:2 e4:2 d4:3 b3:1 c4:2 f3:2 e3:2 g#3:2',32,1.1,-.25);z.canta('metal',metal,'a3:2 e4:2 d4:3 b3:1 c4:2 f3:2 e3:2 g#3:2',64,1.1,-.25);z.canta('metal',metal,'a3:2 e4:2 d4:3 b3:1 c4:2 f3:2 e3:2 g#3:2',64,.8,.3,-12)
    u='a4:1.5 c5:.5 f5:2 d5:1.5 b4:.5 g4:2 e5:1 c5:1 a4:2 b4:1 g#4:1 e4:2';z.canta('solo',solo,u,80,1.1,.1);z.canta('solo',solo,u,96,1.1,.1);z.canta('coro',coro,u,96,1,-.1);z.canta('solo',solo,u,112,1,.15,12);z.canta('metal',metal,u,112,1.1,-.2)
    acordes(z,'coro',coro,['a3 c4 e4','f3 a3 c4','d4 f4 a4','e4 g#4 b4']*2,32,4,1.1);acordes(z,'coro',coro,['f4 a4 d5','e4 a4 c5','f4 a4 c5','e4 g#4 b4']*4,40,4,1.1)
    v='d5:1 f5:1 a5:2 g5:1 e5:1 c5:2 a5:1.5 g5:.5 f5:2 e5:1 g#5:1 b5:2'
    for i,b in enumerate((160,176,192,208)):
        z.canta('metal',metal,v,b,1.15,-.25,-12);z.canta('solo',solo,v,b,1.05,.15,0 if i%2==0 else 12);z.canta('sino',sino,v,b,.8,.3,12);z.canta('coro',coro,v,b,.8,.1,-12)
    for b in(32,80,112,160,192):z.poe('prato',prato(3),b,1.1,.2)
    for b in(28,76,108,156,188,220):z.poe('prato',subida(z.b*4),b,1)
    z.fecha('musica_ferrugem',dict(sino=(.85,1),bigorna=(.5,.7),corda=(1,.6),baixo=(1.2,.1),tambor=(1.55,.36),caixa=(.6,.42),chimbal=(.16,.2),metal=(1.25,.72),solo=(.85,.9),coro=(1.25,1),longa=(.85,1),prato=(.5,.7)),3.2,.27)
# ---------- Titã: dó menor grave e lento; a terra bate duas vezes, e só depois o coro percebe o tamanho dele ----------
def tita():
    z=Mesa(126,48);A=['c2 g2 c3 d#3','g#1 d#2 g#2 c3','f2 c3 f3 g#3','g1 d2 g2 b2'];B=['c2 g2 c3 d#3','a#1 f2 a#2 d3','g#1 d#2 g#2 c3','g1 d2 g2 b2'];C=['f2 c3 f3 g#3','g#1 d#2 g#2 c3','d#2 a#2 d#3 g3','g1 d2 g2 b2']
    for c in range(48): # o passo de um gigante: dois golpes e silêncio
        if c<8 or 24<=c<32 or c%2==0:z.poe('tambor',taiko(.72),c*4,1.5);z.poe('tambor',taiko(.8),c*4+.75,1.1,.2)
        if c>=8 and c%4==3:z.poe('bigorna',bigorna(.5),c*4+2,.7,-.3);z.poe('bigorna',bigorna(.6),c*4+3,.6,.3)
    acordes(z,'longa',longa,['c2 g2 c3','g#1 d#2 c3','f2 c3 g#3','g1 d2 b2'],0,4,1.2);acordes(z,'longa',longa,['c2 g2 c3','g#1 d#2 c3','f2 c3 g#3','g1 d2 b2']*2,24,4,1.1)
    ostinato(z,'corda',corda,A,'0.0.1.0.0.0.2.1.',4,4,.9,-.2);ostinato(z,'corda',corda,A,'0012001300120321',8,8,1,-.2);ostinato(z,'corda',corda,B,'0123012301230123',16,8,1,-.2);ostinato(z,'corda',corda,C,'0213021302130213',32,16,1.1,-.2)
    graves(z,['c2','g#1','f1','g1']*2,8,'x...x.x.',1.2);graves(z,['c2','a#1','g#1','g1']*2,16,'x..x.xx.',1.2);graves(z,['c2','g#1','f1','g1']*2,24,'x.......',1.3);graves(z,['f1','g#1','d#2','g1']*4,32,'x.xxx.xo',1.2)
    tambores(z,8,16,'X...x...X.x...x.',1,False);tambores(z,16,24,'X..xs...X.x.s.x.',1.05);tambores(z,32,48,'X.xxs.x.X.xxs.xx',1.1)
    t='c3:3 g3:1 f3:2 d#3:2 g#3:3 g3:1 f3:2 d3:2';z.canta('metal',metal,t,16,1.2,-.25);z.canta('metal',metal,t,32,1.2,-.25);z.canta('metal',metal,t,48,1.2,-.25,0);z.canta('metal',metal,t,48,.9,.3,-12)
    u='d#4:2 g4:2 f4:3 d4:1 c4:2 d#4:2 d4:2 b3:2';z.canta('coro',coro,u,64,1.3,-.1);z.canta('coro',coro,u,80,1.3,-.1);z.canta('solo',solo,u,80,.9,.1,12);acordes(z,'coro',coro,['c4 d#4 g4','c4 d#4 g#4','c4 f4 g#4','b3 d4 g4']*2,24,4,1.2)
    z.canta('sino',sino,'g5:4 d#5:4 c5:4 d5:4 g5:4 g#5:4 f5:4 d5:4',96,1,.2)
    v='g4:1.5 g#4:.5 c5:2 a#4:1 g#4:1 g4:2 f4:1.5 g4:.5 g#4:2 g4:1 d4:1 b3:2'
    for i,b in enumerate((128,144,160,176)):
        z.canta('metal',metal,v,b,1.2,-.25,-12);z.canta('coro',coro,v,b,1.1,.1);z.canta('solo',solo,v,b,.95,.15,12 if i%2 else 0)
    for b in(32,64,96,128,160):z.poe('prato',prato(4),b,1.2,.2)
    for b in(28,60,92,124,156,188):z.poe('prato',subida(z.b*4),b,1)
    z.fecha('musica_tita',dict(tambor=(1.9,.5),bigorna=(.45,.8),corda=(.95,.6),baixo=(1.35,.1),caixa=(.6,.45),metal=(1.35,.8),solo=(.7,.9),coro=(1.5,1),longa=(1,1),sino=(.55,1),chimbal=(.12,.2),prato=(.55,.7)),3.8,.32)
if __name__=='__main__':
    for f in sys.argv[1:] or('aco','brasa','vazio','forja','reino','ferrugem','tita'):globals()[f]()
