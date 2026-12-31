# 9.1: as partículas em 16x16 e com oito momentos cada uma: a chama se desfaz em fiapos, a bolha estoura, a estrela pisca, o redemoinho gira.
# Executado dentro de particulas.py, no lugar dos desenhos de 8x8.
def _fagulhas():
    S=16;y,x=np.mgrid[0:S,0:S]+.5;x=x-8;y=y-8;r=np.hypot(x,y);a=np.arctan2(y,x)
    hx_=lambda s:[np.array([int(c[i:i+2],16) for i in(0,2,4)]) for c in s.split()]
    def nuvem(s,cel=5,sobe=0):
        """ruído suave de 0 a 1 que pode subir"""
        g=np.random.default_rng(s).random((12,12));u,v=(x+8)/cel,(y+8+sobe)/cel;i,j=np.floor(u).astype(int),np.floor(v).astype(int);f,k=u-i,v-j;f=f*f*(3-2*f);k=k*k*(3-2*k);q=lambda b,c:g[(j+b)%12,(i+c)%12]
        return (q(0,0)*(1-f)+q(0,1)*f)*(1-k)+(q(1,0)*(1-f)+q(1,1)*f)*k
    def faixa(v,cores,alfas=None):
        """v de 0 a 1 vira degraus de cor; abaixo de 0 é vazio"""
        P=hx_(cores);n=len(P);i=np.clip((v*n).astype(int),0,n-1);o=np.zeros((S,S,4),np.uint8);o[...,:3]=np.array(P)[i];al=np.array(alfas or [255]*n)[i];o[...,3]=np.where(v>=0,al,0);return Image.fromarray(o)
    def chama(cores,s):
        L=[]
        for f in range(8):
            t=f/7;h=6.6*(1-.35*t);w=(4.6-1.6*t)*np.clip(1-(-y-2)/h*.75,0,1.25);w=np.where(y>4.5-t*2,w*np.clip((7-t*2.5-y)/2.4,0,1),w);n=nuvem(s,3.4,f*3.1)*.62+nuvem(s+1,2.1,f*4.7)*.38;d=1-np.abs(x+np.sin(y*.7+f*1.3)*.9)/(w+.01);v=d*1.05+(n-.5)*1.5-.12-t*.62+np.clip(y,-6,4)*.05
            L.append(faixa(np.where((d>0)&(v>0),np.clip(v,0,.999),-1),cores,[150,235,255,255,255]))
        return L
    def fumo(cores,s,al=(90,170,225,250)):
        L=[]
        for f in range(8):
            t=f/7;R=5.2+2.6*t**.6;n=nuvem(s,3.6,f*1.1)*.65+nuvem(s+3,2,f*1.7)*.35;v=1-r/R+(n-.5)*.95+.12-t*.5;luz=np.clip(v*.9+(-x-y)*.045+.12,0,.999);L.append(faixa(np.where(v>0,luz,-1),cores,list(al)))
        return L
    def bolha(cores,s):
        L=[]
        for f in range(8):
            if f<6:
                R=2.6+f*.78;v=np.where(r<R,np.where(r>R-1.15,.55,.12),-1);v=np.where((np.hypot(x+R*.38,y+R*.42)<max(.8,R*.24)),.95,v);v=np.where((r<R-1.2)&(np.hypot(x-R*.3,y-R*.32)<R*.42),.34,v);L.append(faixa(v,cores,[70,120,255,255]))
            else:
                R=6.4+(f-6)*1.0;m=(np.abs(r-R)<.9)&(np.cos(a*7+s)>(.25 if f<7 else .62));L.append(faixa(np.where(m,.6,-1),cores,[70,120,255,255]))
        return L
    def estrela(cores,pontas=4,s=0,gordo=.9,mini=.35):
        """raios que crescem, brilham e encolhem, com uma auréola"""
        L=[]
        for f in range(8):
            t=math.sin(math.pi*(f+.8)/8.6);R=2.6+5.2*t;g=a+s*.0;k=np.abs(((g*pontas/(2*math.pi))+.5)%1-.5)*2*math.pi/pontas;l=r*np.sin(np.minimum(k,1.57));c=r*np.cos(np.minimum(k,1.57));m=(c<R)&(l<gordo*(1-c/R)+.35);v=np.where(m,np.clip(1.02-c/R*.62,0,.999),-1)
            k2=np.abs((((g+math.pi/pontas)*pontas/(2*math.pi))+.5)%1-.5)*2*math.pi/pontas;l2=r*np.sin(np.minimum(k2,1.57));c2=r*np.cos(np.minimum(k2,1.57));m2=(c2<R*mini*1.5)&(l2<.55);v=np.where(m2&(v<.5),.5,v);h=(r<R*.62)&(v<0);v=np.where(h,.05,v);v=np.where(r<1.2+t*.7,.999,v);L.append(faixa(v,cores,[46,150,255,255,255]))
        return L
    def espiral(cores,s,bracos=2,puxa=1):
        L=[]
        for f in range(8):
            t=f/7;R=7.6*(1-.25*t);q=(a*bracos/(2*math.pi)+r*.17*puxa-f*bracos/8)%1;m=(r<R)&(r>1.4)&(np.abs(q-.5)<.20-.09*t+(r/R)*.05);v=np.where(m,np.clip(.95-r/R*.75+(np.abs(q-.5)<.09)*.2,0,.999),-1);v=np.where((r<=1.4),.2,v) if puxa<0 else v;L.append(faixa(v,cores,[int(130*(1-.4*t)),200,255,255]))
        return L
    def raio(cores,s):
        L=[]
        for f in range(8):
            g=random.Random(s*31+f);o=np.zeros((S,S),int);P=[(g.uniform(5,11),0)]
            while P[-1][1]<15:P.append((min(14,max(1,P[-1][0]+g.choice((-1,1))*g.uniform(1.6,4.2))),P[-1][1]+g.uniform(2,4)))
            R_=[P]
            for _ in range(2):i=g.randrange(1,len(P)-1);bx,by=P[i];d=g.choice((-1,1));R_.append([(bx,by),(bx+d*2.4,by+1.6),(bx+d*3.4,by+4)])
            for j,Q in enumerate(R_):
                for(x0,y0),(x1,y1) in zip(Q,Q[1:]):
                    n=int(max(abs(x1-x0),abs(y1-y0))*2)+1
                    for k in range(n+1):
                        u,v=int(x0+(x1-x0)*k/n),int(y0+(y1-y0)*k/n)
                        for dx,dy in((0,0),(1,0),(-1,0),(0,1),(0,-1)):
                            if 0<=u+dx<S and 0<=v+dy<S:o[v+dy,u+dx]=max(o[v+dy,u+dx],(4 if j==0 else 3) if dx==dy==0 else 2)
            z=np.pad(o,1);h=((z[2:,1:-1]>1)|(z[:-2,1:-1]>1)|(z[1:-1,2:]>1)|(z[1:-1,:-2]>1))&(o==0);o[h]=1
            if f>5:o[np.random.default_rng(s+f).random((S,S))<.25*(f-5)]=0
            L.append(faixa(np.where(o>0,(o-1)/4+.01,-1),cores,[60,170,255,255]))
        return L
    def gota(cores):
        L=[]
        for f in range(8):
            if f<5:
                w=np.where(y<-1,np.clip((y+7.4)/6.4,0,1)*3.4,np.sqrt(np.clip(1-((y-2)/4.2)**2,0,1))*3.9);w=w*(1-.05*f);d=np.abs(x)-w;v=np.where(d<0,np.where(d>-1,.1,np.where(x+y*.2<-1.1,.78,.42)),-1);v=np.where((np.hypot(x+1.4,y-.6)<.95),.99,v)
            else:
                k=f-4;v=-np.ones((S,S))
                for i in range(7):
                    g=math.pi*(1.08+.84*i/6);R=2.2+k*1.6;px,py=math.cos(g)*R*1.15,5+math.sin(g)*R+k*k*.35;v=np.where(np.hypot(x-px,y-py)<1.35-.2*k,.8 if i%2 else .5,v)
                v=np.where((np.abs(y-5.5)<.8)&(np.abs(x)<2.5+k*1.4),.3,v)
            L.append(faixa(v,cores))
        return L
    def buraco(cores):
        L=[]
        for f in range(8):
            t=f/7;R=7.2*(1-.62*t);e=np.hypot(x,y*1.0);q=(a/(2*math.pi)*3+r*.12-f*.375)%1;anel=(e<R)&(e>R*.56);v=np.where(e<=R*.56,0.,np.where(anel,.40+.55*q*np.clip((R-e)/(R*.3),.35,1),-1));L.append(faixa(np.clip(v,-1,.999),cores,[255,190,255,255,255]))
        return L
    def cranio():
        g=['....aaaaaa....','..aabbbbbbaa..','.aabbbbbbbbba.','.abbbbbbbbbbc.','.abbbbbbbbbbc.','.abddbbbbddbc.','.abdedbbdedbc.','.abddbbbbddbc.','..bbbbddbbbc..','...bbbbbbbc...','...cbcbbcbc...','...c.c..c.c...'];L=[]
        P=dict(a='e8eef0',b='a8b2ba',c='5a666e',d='0c1014',e='88e8ff')
        im=_quadro(_pix(g,**P),16);A=np.asarray(im)
        for f in range(8):
            t=f/7;o=A.copy();n=nuvem(9,2.4,f*.6);k=(n<(t-.35)*1.35);o[k]=0
            if f%4==3:o[(o[...,:3]==(0x88,0xe8,0xff)).all(-1)]=(12,16,20,255)
            L.append(Image.fromarray(o))
        return L
    def floco():
        L=[]
        for f in range(8):
            g=a+f*.10;k=np.abs(((g*6/(2*math.pi))+.5)%1-.5)*2*math.pi/6;l=r*np.sin(k);c=r*np.cos(k);R=7.4*(1-.05*f);m=(c<R)&(l<.72);b=(np.abs((c-l*1.0)-R*.52)<.62)&(l<2.4)|(np.abs((c-l*1.0)-R*.80)<.55)&(l<1.6);v=np.where(m|b,np.clip(1.05-c/R*.7,0,.999),-1);v=np.where((r<R*.55)&(v<0),.02,v)
            if f>4:v=np.where(nuvem(5,2.2)<(f-4)*.2,-1,v)
            L.append(faixa(v,'7ac8f4 7ac8f4 c8f0ff ffffff',[40,235,255,255]))
        return L
    def folha_(cores,longa):
        L=[]
        for f in range(8):
            t=f/8*2*math.pi;g=.7+.35*math.sin(t);u,v=x*math.cos(g)+y*math.sin(g),-x*math.sin(g)+y*math.cos(g);w=abs(math.cos(t/2))*.75+.25;A_,B_=(7.2,2.3*w+.5) if longa else (5.2,3.4*w+.5);e=(u/A_)**2+(v/B_)**2;val=np.where(e<1,.55-(v/B_)*.28+np.where(np.abs(v)<.5,-.28,0),-1);
            if not longa:val=np.where((u>A_*.72)&(np.abs(v)<.9),-1,val)
            else:val=np.where((e<1)&(np.abs(v)>.7)&((np.round(u*1.0+np.abs(v))%4)==0),.18,val)
            L.append(faixa(np.clip(val,-1,.999),cores))
        return L
    CZ='707070 a8a8a8 d8d8d8 ffffff'
    return dict(fogo=chama('c02408 e8480c ff8a1c ffd040 fff8d8',3),dragao=chama('3c1470 7a28c0 b850f0 e898ff fff0ff',7),gelo=floco(),raio=raio('ffb010 ffd840 fff8a0 ffffff',2),agua=gota('1c60c0 38a4f0 80d8ff ffffff'),sangue=gota('600810 b41424 f04450 ffd0d0'),
      vento=espiral('8cd8cc b8ece0 e4fbf4 ffffff',1),veneno=bolha('2c7010 58c020 a4f048 f8ffd8',2),luz=estrela('ffd050 ffd860 ffeb90 fff8d8 ffffff'),astral=estrela('6078f0 7a94f8 a8b8ff e0e8ff ffffff',4,0,.75,.55),sombra=fumo('120820 2a1648 4c2a80 8650d0',5,(120,200,240,255)),
      vazio=buraco('04100e 0c6058 14988c 20c8b4 c8fff6'),wither=cranio(),supremo=estrela('8b2fe0 a850f0 d48aff ffe9a0 ffffff',4,0,1.15,.75),faisca=estrela('909090 b0b0b0 d0d0d0 f0f0f0 ffffff',4,0,.8,.4),fumaca=fumo('888888 a8a8a8 d0d0d0 ffffff',8,(90,170,215,240)),
      pena=folha_('8c8c8c b8b8b8 e0e0e0 ffffff',True),petala=folha_('989898 c4c4c4 e8e8e8 ffffff',False),
      caos=[im for i in range(8) for im in [estrela(' '.join((_cr[i%5],_cr[i%5],_cr[(i+1)%5],_cr[(i+2)%5],'ffffff')),4,0,1.2,.8)[i]]],
      brasa=[faixa(np.where(r<R+1.3,np.where(r<R,.9,.1),-1),'909090 ffffff',[80,255]) for R in(2.6,2.4,2.9,2.2,2.5,1.8,1.5,1.0)],esporo=[faixa(np.where(r<R,np.where(np.hypot(x+R*.3,y+R*.3)<R*.4,.95,np.where(r<R-1,.55,.1)),-1),'808080 c8c8c8 ffffff',[110,210,255]) for R in(2.4,3.2,3.8,3.9,3.7,3.3,2.6,1.8)])
for _n,_q in _fagulhas().items():PT_[_n]=_q
