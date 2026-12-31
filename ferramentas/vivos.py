# 9.1: blocos com vida. Placas entalhadas, chapas e lampiões redesenhados, tábuas que variam, e texturas que se mexem: o brilho que corre
# nos cristais, a lava que pulsa nas rachaduras, a chama que dança. Roda depois de pedraria.py, com os nomes dela.
def _placa9(k,var=0):
    """placa entalhada: moldura chanfrada, filete no material de enfeite, cantos em triângulo e um losango no meio"""
    c,op,veio,cl,fo,_=PED[k];R=rampa(c,**op);s=sum(map(ord,k))+50+var*31;g=ruido(s,8,3);a,b=np.minimum(X,N-1-X),np.minimum(Y,N-1-Y);d=np.minimum(a,b);o=np.abs(X-15.5)+np.abs(Y-15.5)
    H=np.where(d<1,0,np.where(d<3,1,np.where(d<4,.3,.62)));q=(a+b<13)&(d>=4);H=np.where(q,.95,H);H=np.where((a+b>=13)&(a+b<14.1)&(d>=4),.2,H);los=o<8.2;H=np.where((o>=8.2)&(o<9.6),.18,H);H=np.where(los,.70+np.clip(8.2-o,0,3)*.1,H)
    T=(g-.5)*(.18 if k not in('marmore','jade') else .24)+np.where(los,np.where(X+Y<31,.09,-.10)+np.where(X-Y>0,.03,-.03),0);t=tom(H,.54,.32,.36,T);im=cor(t,R);E=rampa(veio,esc=.45,cla=1.45) if veio else R
    if k in('marmore','jade','glacial'):v=anda(s+1,4,26)&(H>.5);im=poe(im,v,cor(t*0+.62+g*.2,rampa(veio,esc=.6)) if k=='marmore' else cor(t+.2,R))
    if k in('farao','marmore'):
        A=rampa('e0a838',esc=.42,cla=1.4) if k=='marmore' else E;im=poe(im,(d==3)|((o>=8.2)&(o<9.6)),cor(tom(H,.62,.2,.1,(X+Y)%7*.03),A));im=poe(im,q&(d>=5)&(a+b<11)&(a+b>8.5),cor(t+.1,A))
    if k in('umbra','aco'):
        m=((o>=8.2)&(o<9.6))|((d==3)&(a+b>14));im=brilho(im,m,veio,.35)
        if k=='umbra':im=brilho(im,(o<2.2),veio,.5)
        else:
            for x,y in((1,1),(29,1),(1,29),(29,29)):im[y,x]=R[8];im[y+1,x+1]=R[1]
    if k=='fornalha':m=((o>=8.2)&(o<9.6));im=brilho(im,m,'f0600c',.5);im=poe(im,m&(g>.5),hexa('ffc050'));v=anda(s+3,1,12)&(H>.5)&~los;im=brilho(im,v,'f0600c',.4)
    if k=='ferrugem':az=ruido(s+3,9,3);im=poe(im,(az>.70)&(d>0),cor(t+.05,rampa(veio,esc=.4,cla=1.35)))
    if k=='carmim':im=poe(im,(d==3)|((o>=8.2)&(o<9.6)),cor(tom(H,.5,.2,.1),rampa('d8a040',esc=.4,cla=1.4)))
    if k in('partido','carmim','ferrugem'):l=(ruido(s+8,4,2)>.76)&(d<3);im=poe(im,l,cor(t-.26,R));v=anda(s,1,16)&(H>.5);im=poe(im,v,cor(t-.32,R))
    return im
def _chapa(c,s,**k):
    """ferro de piso: gomos cruzados em relevo e rebites na moldura"""
    R=rampa(c,**k);d=np.minimum(np.minimum(X,N-1-X),np.minimum(Y,N-1-Y));u,v=X%8,Y%8;par=((X//8+Y//8)%2==0);w=np.where(par,np.abs(u-v),np.abs(u-(7-v)));l=np.where(par,np.abs(u+v-7),np.abs(u-v));H=.45+.5*((w<1.2)&(l<5.2));H=np.where(d<1,.2,np.where(d<3,1,np.where(d<4,.25,H)))
    im=cor(tom(H,.5,.42,.4,(ruido(s,9,2)-.5)*.2),R)
    for x in(1,10,20,29):
        for y in(1,10,20,29):
            if x in(1,29) or y in(1,29):im[y,x]=R[8];im[min(N-1,y+1),min(N-1,x+1)]=R[1]
    return im
def _aco_espelho(c,s,**k):
    """aço polido de lâmina: riscos do polimento, um sulco gravado e a luz que corta em diagonal"""
    R=rampa(c,**k);r=np.random.default_rng(s);d=np.minimum(np.minimum(X,N-1-X),np.minimum(Y,N-1-Y));f=(r.random((N,1))-.5)*.16+(r.random((N,N))-.5)*.05;H=np.where(d<1,.1,np.where(d<2,1,.8));H=np.where((np.abs(X-15.5)<2.6)&(d>4),.45,H);z=(X+Y*.6)%40;L=np.where(z<6,.20,np.where(z<9,.09,0))
    return cor(tom(H,.52,.34,.3,f+L),R)
def _luz9(c,t=0.):
    """vidro com a brasa no meio: o miolo pulsa e a chama sobe"""
    R=rampa(c,esc=.50,cla=1.35,quente='ffffff',kf=.2,kq=.75);p=2*math.pi*t;x=X-15.5+np.sin(Y*.45+p)*1.5*(1-Y/N);y=(Y-18)/np.where(Y<18,1.55,1.);q=np.hypot(x,y);k=.60+.05*math.sin(p);z=k-np.clip(q-3,0,30)/21;z=np.where(q<8.6,z+.16,z);z=np.where(q<5.2,z+.18,z)
    im=cor(z+(ruido(3,6,2)-.5)*.10,R);a,b=np.abs(X-15.5),np.abs(Y-15.5);m=np.maximum(a,b);return poe(im,(m>14.4),R[2])
# ---------- movimento ----------
def folha_(L,quadros=None,tempo=2,entre=False):
    """empilha os quadros numa tira e escreve o ritmo"""
    a={'frametime':tempo}
    if entre:a['interpolate']=True
    if quadros:a['frames']=quadros
    return Image.fromarray(np.concatenate([np.asarray(i) for i in L])),{'animation':a}
def corre(im,s,larg=5.,pausa=70):
    """uma faixa de luz atravessa o cristal e some"""
    a=np.asarray(im.convert('RGBA')).astype(float);v=a[...,:3].mean(-1);lim=np.median(v[a[...,3]>0]);L=[im.convert('RGBA')];z=X+Y*.55
    for i in range(9):
        d=np.abs(z-(-3+i*7));k=np.clip(1-d/larg,0,1)*np.where(v>lim,.72,.30);o=a.copy();o[...,:3]+=(255-o[...,:3])*k[...,None];L.append(Image.fromarray(np.clip(o,0,255).astype(np.uint8)))
    return folha_(L,[{'index':0,'time':pausa+s%5*13}]+list(range(1,10)),2)
def pulsa(im,s,quente,tempo=6,n=8):
    """só o que já brilha respira, cada pedaço na sua hora"""
    a=np.asarray(im.convert('RGBA')).astype(float);r,g,b=(a[...,i]/255 for i in range(3));mx,mn=np.maximum(np.maximum(r,g),b),np.minimum(np.minimum(r,g),b);sat=(mx-mn)/(mx+1e-6);m=quente(r,g,b,mx,sat);f=ruido(s,7,2);L=[]
    for i in range(n):k=1-.34*(.5-.5*np.cos(2*math.pi*(i/n+f*1.3)));o=a.copy();o[...,:3]*=np.where(m,k,1)[...,None];o[...,1]=np.where(m,o[...,1]*(.55+.45*k),o[...,1]);L.append(Image.fromarray(np.clip(o,0,255).astype(np.uint8)))
    return folha_(L,None,tempo,True)
def danca(im,n=12):
    """a chama sobe em ondas; a base fica presa"""
    a=np.asarray(im.convert('RGBA'));L=[]
    for i in range(n):
        p=2*math.pi*i/n;alto=1-Y/(N-1);x=X+np.sin(Y*.42+p)*2.3*alto**1.1+np.sin(Y*.9+p*2)*.9*alto;y=Y+np.sin(X*.5+p)*2.6*alto+np.cos(X*.23-p*2+1)*1.6*alto;L.append(Image.fromarray(np.where(((y>=0)&(y<N)&(x>=0)&(x<N))[...,None],a[np.clip(np.round(y),0,N-1).astype(int),np.clip(np.round(x),0,N-1).astype(int)],0).astype(np.uint8)))
    return folha_(L,None,2)
FOGO_=lambda r,g,b,v,s:(v>.62)&(s>.6)&(r>b*1.6)
def novos():
    O={f'placa_{k}':_placa9(k) for k in PED};O['ferro_negro']=_chapa('30343e',6,cla=1.8);O['lamina_estatua']=_aco_espelho('b8c4da',5,esc=.42,cla=1.25,quente='ffffff',kq=.6)
    for k in('prata','rubro'):
        for v in(1,2):O[f'tabuas_{k}_{v}']=_tabua(k,v*17)
    return O
def mexe(le):
    """nome -> (tira, ritmo)"""
    O={}
    for i,k in enumerate(CRI):O['cristal_'+k]=corre(le('cristal_'+k),i*7+3)
    O['chao_cristal']=corre(le('chao_cristal'),2,4.,110)
    for n in('meteorito','cinza_viva','brasa_viva','tijolos_fornalha','tijolos_fornalha_1','fuste_fornalha','placa_fornalha'):O[n]=pulsa(le(n),len(n),FOGO_)
    for n in('tijolos_umbra','tijolos_umbra_1','placa_umbra','entalhado_umbra'):O[n]=pulsa(le(n),len(n),lambda r,g,b,v,s:(v>.58)&(s>.45),8)
    for n in('tijolos_aco','tijolos_aco_1','placa_aco'):O[n]=pulsa(le(n),len(n),lambda r,g,b,v,s:(v>.70)&(s>.45)&(b>r*1.6),8)
    for n in('chama_alma','chama_ouro'):O[n]=danca(le(n))
    for k,c in(('cristal','6ae4f8'),('ouro','ffd45a'),('rubro','ff5a4a')):O[f'lampiao_{k}_luz']=folha_([para_png(_luz9(c,i/10)) for i in range(10)],None,3)
    return O
if 'M' in globals():
    _b=f'{R}assets/{M}/textures/block/';_ler=lambda n:Image.open(_b+n+'.png')
    for _n,_v in novos().items():para_png(_v).save(_b+_n+'.png')
    for _n,(_i,_t) in mexe(_ler).items():_i.save(_b+_n+'.png');w(f'assets/{M}/textures/block/{_n}.png.mcmeta',_t)
    for _k in('prata','rubro'):
        for _v in(1,2):w(f'assets/{M}/models/block/tabuas_{_k}_{_v}.json',{'parent':'minecraft:block/cube_all','textures':{'all':f'{M}:block/tabuas_{_k}_{_v}'}})
        w(f'assets/{M}/blockstates/tabuas_{_k}.json',{'variants':{'':[{'model':f'{M}:block/tabuas_{_k}'+s} for s in('','_1','_2')]}})
