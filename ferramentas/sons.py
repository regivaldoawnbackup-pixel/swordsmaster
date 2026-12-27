"""Sons originais do mod, feitos só com matemática (senos, ruído e filtros). Rode uma vez: grava em arte/sons."""
import numpy as np,os,subprocess,wave
from scipy.signal import butter,sosfilt,fftconvolve
T=44100;SAI=os.path.dirname(os.path.abspath(__file__))+'/../arte/sons/'
R=np.random.default_rng(7)
t=lambda s:np.arange(int(T*s))/T
def seno(f,s=None):
    """f pode ser número ou curva."""
    if np.isscalar(f):f=np.full(int(T*s),float(f))
    return np.sin(2*np.pi*np.cumsum(f)/T)
serra=lambda f:2*((np.cumsum(f)/T)%1)-1
curva=lambda s,*p:np.interp(t(s),[a*s for a,_ in p],[b for _,b in p])
def env(s,ataque=.005,cai=4):
    x=t(s);return np.minimum(1,x/ataque)*np.exp(-cai*x/s)*np.minimum(1,(s-x)/.03)
ruido=lambda s:R.standard_normal(int(T*s))
def passa(x,a,b,o=2):return sosfilt(butter(o,[max(20,a),min(b,T/2-100)],'band',fs=T,output='sos'),x)
grave=lambda x,f,o=2:sosfilt(butter(o,f,'low',fs=T,output='sos'),x)
agudo=lambda x,f,o=2:sosfilt(butter(o,f,'high',fs=T,output='sos'),x)
def varre(x,cs,q=.35,bloco=512):
    """Ruído com o centro do filtro andando pela curva cs."""
    o=np.zeros(len(x)+bloco);j=np.hanning(bloco*2)
    for i in range(0,len(x)-bloco*2,bloco):
        c=cs[i];s=butter(2,[max(30,c*(1-q)),min(c*(1+q),T/2-200)],'band',fs=T,output='sos')
        o[i:i+bloco*2]+=(sosfilt(s,x[max(0,i-bloco):i+bloco*2])[-bloco*2:]*j)[:len(o)-i]
    return o[:len(x)]
def soma(*p):
    n=max(int(T*a)+len(x) for a,x in p);o=np.zeros(n)
    for a,x in p:i=int(T*a);o[i:i+len(x)]+=x
    return o
def sala(x,s=1.2,m=.25,claro=5000):
    r=grave(R.standard_normal(int(T*s)),claro)*np.exp(-6*t(s)/s);r/=np.sqrt((r**2).sum())
    y=np.concatenate([x,np.zeros(len(r))]);return y+m*fftconvolve(x,r)[:len(y)] if len(x)+len(r)-1>=len(y) else np.pad(x,(0,len(r)))+m*np.pad(fftconvolve(x,r),(0,1))[:len(y)]
def sino(f,s,par=((1,1),(2.76,.5),(5.4,.25),(8.93,.12)),cai=5):return sum(a*seno(f*k,s)*env(s,.002,cai*(1+k*.15)) for k,a in par if f*k<18000)
def salva(nome,x,nivel=.8):
    x=x-x.mean();x=agudo(x,28);x=np.tanh(x/np.abs(x).max()*1.3);x*=nivel/np.abs(x).max()
    # corta o silêncio do fim
    q=np.where(np.abs(x)>.004)[0];x=x[:q[-1]+400] if len(q) else x;x[-300:]*=np.linspace(1,0,300)
    os.makedirs(SAI,exist_ok=True);w='/tmp/som.wav'
    with wave.open(w,'wb') as f:f.setnchannels(1);f.setsampwidth(2);f.setframerate(T);f.writeframes((x*32767).astype('<i2').tobytes())
    subprocess.run(['ffmpeg','-y','-loglevel','error','-i',w,'-c:a','libvorbis','-q:a','3','-map_metadata','-1',SAI+nome+'.ogg'],check=True)
    print(f'{nome:16} {len(x)/T:.2f}s')
def estalos(s,n,f0,f1,d=.012):
    return soma((s,np.zeros(1)),*[(R.uniform(0,s-.03),passa(ruido(d),f0,f1)*env(d,.0005,5)*R.uniform(.3,1)) for _ in range(n)])
# ---------- um timbre para cada elemento ----------
def fogo():
    s=1.0;return sala(varre(ruido(s),curva(s,(0,250),(.25,2200),(1,350)),.6)*env(s,.05,3.2)*3+grave(ruido(s),160)*env(s,.02,3)*2+soma((s,np.zeros(1)),(.05,estalos(.85,26,1500,7000)))[:int(T*s)]*.9,.7,.15)
def gelo():
    return sala(soma(*[(i*.035+R.uniform(0,.02),sino(f,.7,cai=6)*.5) for i,f in enumerate((2093,2637,3136,3951,4699,5274,6271))],(0,agudo(ruido(.5),5000)*env(.5,.004,7)*.6),(.02,estalos(.4,14,3000,12000))),1.3,.35,9000)
def raio():
    s=.9;b=np.sign(seno(curva(s,(0,95),(1,60))+R.standard_normal(int(T*s))*220))*.35*env(s,.001,6)
    return sala(ruido(s)*env(s,.0008,16)*1.5+passa(b,200,7000)+grave(ruido(s),110)*env(s,.01,3)*4+soma((s,np.zeros(1)),(.06,ruido(.12)*env(.12,.001,7)*.8),(.17,ruido(.1)*env(.1,.001,7)*.5))[:int(T*s)],1,.2)
def agua():
    return sala(soma((0,grave(ruido(.8),1400)*env(.8,.03,4)*1.6),*[(R.uniform(0,.55),seno(curva(d:=R.uniform(.05,.1),(0,f:=R.uniform(280,750)),(1,f*2.1)))*env(d,.004,3)*.5) for _ in range(20)]),.6,.2,3500)
def vento():
    s=1.0;x=curva(s,(0,350),(.35,1700),(.6,1100),(1,300))*(1+.12*np.sin(2*np.pi*7*t(s)))
    return sala(varre(ruido(s),x,.16)*np.hanning(int(T*s))*3+varre(ruido(s),x*2.02,.1)*np.hanning(int(T*s)),.6,.15)
def terra():
    return sala(soma((0,seno(curva(.7,(0,95),(.2,48),(1,32)))*env(.7,.003,4)*1.6),(0,grave(ruido(.35),420)*env(.35,.002,6)*2.4),(.03,estalos(.55,18,180,1500,.03)*1.6)),.6,.15,1500)
def veneno():
    s=.9;return sala(soma((0,varre(ruido(s),curva(s,(0,4200),(1,1500)),.4)*env(s,.05,3)*.8),*[(R.uniform(0,.7),seno(curva(d:=R.uniform(.06,.14),(0,f:=R.uniform(110,300)),(1,f*1.7))+60*np.sin(2*np.pi*31*t(d)))*env(d,.006,2.5)*.8) for _ in range(16)]),.5,.18,3000)
def sangue():
    b=lambda:seno(curva(.2,(0,85),(1,42)))*env(.2,.004,4)
    return sala(soma((0,b()*1.5),(.17,b()),(.05,varre(ruido(.5),curva(.5,(0,300),(.5,1500),(1,250)),.4)*env(.5,.06,3.5)*1.6),(.12,passa(ruido(.25),350,1100)*env(.25,.01,5)*np.abs(np.sin(2*np.pi*23*t(.25))))),.6,.15,2500)
def luz():
    return sala(soma(*[(i*.055,sino(f,1.1,((1,1),(2,.4),(3,.2),(4.02,.1)),5)*.6) for i,f in enumerate((523.3,659.3,784,1046.5,1318.5))],(.1,agudo(ruido(.8),7000)*np.hanning(int(T*.8))*.12)),1.6,.4,9000)
def sombra():
    s=.9;x=sum(seno(f*(1+.004*np.sin(2*np.pi*3*t(s)+i))) for i,f in enumerate((73.4,87.3,110,146.8)))*curva(s,(0,0),(.75,1),(.82,.5),(1,0))
    return sala(x*.5+varre(ruido(s),curva(s,(0,600),(.8,2600),(1,300)),.3)*curva(s,(0,0),(.78,1),(.86,.1),(1,0))*1.3,1.1,.4,2500)
def astral():
    p=(1174.7,1318.5,1568,1760,2093,2349.3,2637,3136);return sala(soma(*[(i*.06+R.uniform(0,.02),sino(p[R.integers(len(p))],.8,((1,1),(3.01,.25),(6.1,.1)),6)*.6) for i in range(11)],(0,seno(curva(.9,(0,220),(1,440)))*np.hanning(int(T*.9))*.35)),1.8,.55,9000)
def vazio():
    s=1.1;f=curva(s,(0,260),(.5,90),(1,38));return sala(seno(f)*env(s,.05,2.2)*(1+.6*seno(f*1.51))+varre(ruido(s),curva(s,(0,2200),(1,120)),.5)*env(s,.08,2.6)*1.3,1.4,.45,1800)
def wither():
    s=.9;f=curva(s,(0,90),(.3,70),(1,48))*(1+.05*np.sign(np.sin(2*np.pi*24*t(s))));return sala(passa(serra(f),120,1800)*env(s,.03,2.4)+soma((s,np.zeros(1)),(.05,estalos(.7,16,700,3500,.02)*1.4))[:int(T*s)],.8,.25,2500)
def rugido(s=1.4,g=1.0):
    j=1+.05*grave(R.standard_normal(int(T*s)),40)*8;f=curva(s,(0,70),(.18,135),(.55,105),(1,46))*g*j
    x=serra(f)+.6*serra(f*1.013)+.5*ruido(s)*(.5+.5*np.sin(2*np.pi*f.cumsum()/T));v=curva(s,(0,420),(.25,900),(1,300))*g
    return (varre(x,v,.45)*2+varre(x,v*2.6,.25)*1.1+grave(x,190)*.8)*curva(s,(0,0),(.08,1),(.5,.85),(1,0))
def dragao():return sala(rugido(1.0,1.25),.9,.25,3000)
def caos():
    s=1.0;m=seno(curva(s,(0,37),(.5,190),(1,11)));return sala(sum(seno(f*(1+.35*m)) for f in(155,233,329,466))*env(s,.01,2.6)*.4+varre(ruido(s),400+1800*(m*.5+.5),.3)*env(s,.01,3),1,.35)
def supremo():
    a=sum(serra(np.full(int(T*1.2),f*d)) for f in(98,146.8,196,293.7) for d in(.997,1.004));return sala(soma((0,varre(a,curva(1.2,(0,500),(.12,3200),(1,350)),.9)*env(1.2,.012,3)*.7),(0,terra()[:int(T*.7)]*.9),(.03,sino(1174.7,1.1)*.3)),1.8,.4)
def laminas():
    return sala(soma(*[(a,sino(f,.55,((1,1),(1.52,.8),(2.41,.6),(3.77,.5),(5.2,.3)),7)*.5+agudo(ruido(.55),4500)*env(.55,.001,14)*.6) for a,f in((0,1480),(.09,1760),(.19,2090))]),1,.25,9000)
# ---------- momentos ----------
def nota(f,s,cai=3):
    x=np.full(int(T*s),f*1.0)*(1+.003*np.sin(2*np.pi*5.5*t(s))*np.minimum(1,t(s)*4));return grave(serra(x)+serra(x*1.004)+.5*serra(x/2),min(6000,f*6))*env(s,.02,cai)*.5
def combo():return sala(soma((0,nota(392,.18)),(.09,nota(587.3,.18)),(.18,nota(784,.55)),(.18,laminas()[:int(T*.8)]*.5)),1,.25)
def missao():return sala(soma((0,nota(392,.25)),(.16,nota(523.3,.25)),(.32,nota(659.3,.25)),(.48,nota(784,1)+nota(523.3,1)*.7+nota(329.6,1)*.6),(.5,sino(1568,1)*.35)),1.5,.35)
def nivel():return sala(soma(*[(i*.075,sino(f,.8,((1,1),(2,.5),(3,.25)),5)*.6) for i,f in enumerate((523.3,659.3,784,1046.5,1568))],(.3,nota(523.3,.8)*.6)),1.5,.35,9000)
def chefe_surge():
    return sala(soma((0,seno(curva(2.2,(0,44),(.5,52),(1,33)))*curva(2.2,(0,0),(.4,1),(1,0))*1.6),(.35,rugido(1.8,.8)*1.1),(0,sum(nota(f,2.2,2) for f in(73.4,110,116.5))*.8),(.35,terra()*1.2)),2.2,.45,2500)
def chefe_furia():return sala(soma((0,rugido(1.1,1.15)),(0,terra()),(.5,rugido(.9,1.4)*.8),(.05,raio()*.4)),1.2,.3,3500)
def chefe_cai():
    s=2;return sala(soma((0,rugido(1.6,.7)*np.linspace(1,.4,int(T*1.6))),(.7,terra()*1.3),(1.0,sum(nota(f,1.6,2.4) for f in(261.6,329.6,392))*.9),(1.0,luz()*.7)),2,.4)
def lua():
    s=2.8;f=curva(s,(0,215),(.22,435),(.6,410),(1,230))*(1+.012*np.sin(2*np.pi*5*t(s)));u=(seno(f)+.35*seno(f*2)+.12*seno(f*3))*curva(s,(0,0),(.15,1),(.7,.8),(1,0))
    return sala(soma((0,sino(110,2.6,((1,1),(2.02,.7),(2.98,.4),(4.2,.3)),3)*1.3),(.5,u*.6+varre(ruido(s),f*2,.1)*.25*np.hanning(int(T*s))),(0,sum(nota(q,3.2,1.6) for q in(73.4,87.3))*.8)),2.6,.6,2600)
def berrante():
    s=2.0;f=curva(s,(0,128),(.07,146.8),(.85,146.8),(1,132))*(1+.004*np.sin(2*np.pi*5*t(s)));x=serra(f)+.8*serra(f*1.006)+.4*serra(f*2)
    return sala(varre(x,curva(s,(0,300),(.15,1300),(.8,1000),(1,300)),.85)*curva(s,(0,0),(.05,.8),(.3,1),(.85,.9),(1,0))+passa(ruido(s),300,1500)*.08*np.hanning(int(T*s)),2,.4,3000)
def vitoria():return sala(soma((0,nota(523.3,.2)),(.14,nota(523.3,.16)),(.26,nota(523.3,.16)),(.38,(nota(698.5,.5)+nota(440,.5)*.7)),(.72,(nota(784,.3)+nota(493.9,.3)*.7)),(.98,nota(1046.5,1.3)+nota(659.3,1.3)*.8+nota(392,1.3)*.7+nota(261.6,1.3)*.6),(1.0,luz()*.45)),1.8,.35)
def masmorra():
    s=1.5;return sala(soma((0,passa(serra(curva(s,(0,34),(1,27))*(1+.3*grave(R.standard_normal(int(T*s)),20)*6)),60,900)*np.hanning(int(T*s))*1.2),(0,passa(ruido(s),200,900)*np.hanning(int(T*s))*.5),(1.3,terra()*1.6),(1.32,sino(196,1.2)*.4)),2.2,.5,1800)
def mochila_abre():
    return sala(soma((0,passa(ruido(.16),700,3800)*env(.16,.02,2.5)),*[(.1+i*.013,passa(ruido(.01),2500,8000)*env(.01,.001,4)*.8) for i in range(12)],(.27,sino(2300,.12,cai=8)*.25)),.25,.08)
def mochila_fecha():
    return sala(soma(*[(i*.011,passa(ruido(.01),2200,7000)*env(.01,.001,4)*.8) for i in range(10)],(.12,passa(ruido(.14),250,1800)*env(.14,.004,5)*1.4),(.17,sino(1900,.1,cai=8)*.3)),.25,.08)
SONS={**{'poder_'+f.__name__:f for f in(fogo,gelo,raio,agua,vento,terra,veneno,sangue,luz,sombra,astral,vazio,wither,dragao,caos,supremo)},'poder_trindade':laminas,
 **{f.__name__:f for f in(laminas,combo,missao,nivel,chefe_surge,chefe_furia,chefe_cai,lua,berrante,vitoria,masmorra,mochila_abre,mochila_fecha)}}
if __name__=='__main__':
    for n,f in SONS.items():salva(n,f(),.62 if n.startswith(('mochila','poder')) else .8)
