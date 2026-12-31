# Monstros e chefes da 2.1, montados em cubos: cada peça tem um material, e a textura sai daqui também. Usado por mundo21.py
import random as _rd
def _c(h):return np.array([int(h[i:i+2],16) for i in(0,2,4)],float)
def pele(mat,face,w,h,r):
    """Um lado do cubo pintado pixel por pixel. mat: (tipo, cor, cor2)"""
    tipo,a,b=mat[0],_c(mat[1]),_c(mat[2]) if len(mat)>2 else _c(mat[1])*.6
    f={'up':1.14,'down':.68,'north':1.03,'south':.92,'east':.96,'west':.96}[face];g=np.zeros((h,w,3));ru=np.array([[r.random() for _ in range(w)] for _ in range(h)])
    Y=np.linspace(1.08,.84,h)[:,None] if face not in('up','down') else np.ones((h,1))
    k=np.ones((h,w));m2=np.zeros((h,w),bool);brilha=np.zeros((h,w),bool)
    if tipo in('pelo','palha'):
        col=np.array([r.random() for _ in range(w)])[None,:].repeat(h,0);k=.8+.28*col+.16*ru
        if tipo=='palha':m2=ru<.14
        else:
            for x in range(w):
                y=r.randrange(h);k[y:y+2,x]*=.78
    elif tipo=='escama':
        for y in range(h):
            for x in range(w):k[y,x]=(1.12 if (x+(y//2)%2*1)%3==0 else .82 if (x+(y//2)%2)%3==2 else .97)+(ru[y,x]-.5)*.1-(.08 if y%2 else 0)
        m2=ru<.07
    elif tipo in('pedra','runa','veias','areia'):
        k=.88+.22*ru
        for _ in range(max(1,w*h//26)):
            x,y=r.randrange(w),r.randrange(h);k[y,x:x+r.randint(1,3)]*=.76
        if w>3 and h>3:k[0]*=1.12;k[-1]*=.8;k[:,-1]*=.88;k[:,0]*=1.05
        if tipo=='veias' and w>2 and h>2:
            for _ in range(max(1,(w+h)//7)):
                x,y=r.randrange(w),r.randrange(h)
                for _ in range(r.randint(3,max(4,(w+h)//2))):
                    brilha[y,x]=1;x=max(0,min(w-1,x+r.choice((-1,0,1))));y=max(0,min(h-1,y+r.choice((-1,0,1,1))))
        if tipo=='runa' and w>4 and h>4 and face not in('down',):
            R=['x.x','.x.','x.x'],['xxx','..x','.xx'],['x..','xxx','..x'],['.x.','xxx','.x.'],['xx.','x.x','.xx']
            for yy in range(1,h-3,5):
                for xx in range(1+(yy//5)%2*2,w-3,5):
                    if r.random()<.62:
                        q=r.choice(R)
                        for j in range(3):
                            for i in range(3):brilha[yy+j,xx+i]|=q[j][i]=='x'
        if tipo=='areia' and h>5:
            for y in range(3,h,5):k[y]*=.82
    elif tipo=='metal':
        k=.93+.1*ru
        if w>2 and h>2:k[0]*=1.3;k[:,0]*=1.14;k[-1]*=.7;k[:,-1]*=.78
        if w>5 and h>5:
            for x,y in((1,1),(w-2,1),(1,h-2),(w-2,h-2)):k[y,x]*=1.32
            if h>8:k[h//2]*=.8
    elif tipo in('osso','chifre'):
        k=.9+.14*ru;k*=np.linspace(1.08,.78 if tipo=='osso' else .62,h)[:,None]
        if tipo=='chifre':k[::3]*=.84
    elif tipo=='madeira':k=.84+.1*ru+.16*np.array([r.random() for _ in range(w)])[None,:]
    elif tipo=='pano':
        k=.92+.1*ru;k[::2,::2]*=.95
        if face not in('up','down') and h>5:m2[-1]=1;m2[-3]=1
    elif tipo=='cristal': # facetas claras e escuras, sem o miolo redondo da gema
        x=np.arange(w)/max(1,w);k=np.where(x<.34,1.0,np.where(x<.7,.55,.2))[None,:].repeat(h,0)+(ru-.5)*.22
        if w>2 and h>1:k[r.randrange(h),r.randrange(w)]=1.25
        k=np.clip(k,0,1)[...,None];g=a*k+b*(1-k);o=np.zeros((h,w,4),np.uint8);o[...,:3]=np.clip(g*(f*.2+.84),0,255);o[...,3]=255;return o
    elif tipo in('brilho','gema'):
        yy,xx=np.mgrid[0:h,0:w];d=np.hypot((xx-w/2+.5)/max(1,w/2),(yy-h/2+.5)/max(1,h/2));g[:]=a*(1-np.clip(d,0,1)[...,None])+b*np.clip(d,0,1)[...,None]
        if tipo=='gema' and w>2 and h>2:g[0]=np.minimum(255,g[0]*1.3);g[h//3,w//3]=255
        o=np.zeros((h,w,4),np.uint8);o[...,:3]=np.clip(g*(1 if tipo=='brilho' else f),0,255);o[...,3]=255;return o
    elif tipo=='gelo':
        for y in range(h):
            for x in range(w):k[y,x]=1.16 if (x+y)%7==0 else 1.04 if (x+y)%7==1 else .93+.08*ru[y,x]
    elif tipo=='estrela':
        k=.86+.2*ru;m2=ru>.95
        if w>5 and h>5:
            for _ in range(w*h//60):
                x,y=r.randrange(1,w-1),r.randrange(1,h-1);brilha[y,x]=1
    elif tipo=='carne':k=.88+.2*ru;m2=ru<.12
    else:k=.92+.14*ru
    g=a[None,None]*(k*Y*f)[...,None];g[m2]=(b*(.9+.2*r.random())*f)
    if brilha.any():g[brilha]=b
    o=np.zeros((h,w,4),np.uint8);o[...,:3]=np.clip(g,0,255);o[...,3]=255;return o
class Bicho:
    def __init__(s,nome):s.n=nome;s.r=_rd.Random(nome);s.ossos=[];s.ix={};s.pix=[];s.osso('raiz',None,(0,0,0))
    def osso(s,n,pai,pv,rot=None):
        b={'name':n,'pivot':list(pv),'cubes':[]}
        if pai:b['parent']=pai
        if rot:b['rotation']=list(rot)
        s.ossos.append(b);s.ix[n]=b;return n
    def c(s,osso,o,t,mat,dec=None,rot=None,pv=None,infl=0):
        """Um cubo; dec: {lado: (linhas, cores[, dx, dy])} pinta por cima."""
        q={'origin':[float(v) for v in o],'size':[float(v) for v in t],'uv':{},'mat':mat}
        if infl:q['inflate']=infl
        if rot:q['rotation']=list(rot);q['pivot']=list(pv or [o[i]+t[i]/2 for i in range(3)])
        x,y,z=t
        for f,(w,h) in dict(north=(x,y),south=(x,y),east=(z,y),west=(z,y),up=(x,z),down=(x,z)).items():
            W,H=max(1,math.ceil(w)),max(1,math.ceil(h));im=pele(mat,f,W,H,s.r)
            if dec and f in dec:
                l,co=dec[f][:2];dx=dec[f][2] if len(dec[f])>2 else (W-len(l[0]))//2;dy=dec[f][3] if len(dec[f])>3 else (H-len(l))//2
                for j,row in enumerate(l):
                    for i,ch in enumerate(row):
                        if ch in co and 0<=j+dy<H and 0<=i+dx<W:im[j+dy,i+dx]=(*[int(co[ch][k:k+2],16) for k in(0,2,4)],255)
            s.pix.append((im,q,f))
        s.ix[osso]['cubes'].append(q)
    def dos2(s,osso,o,t,mat,**k):
        """A mesma peça dos dois lados."""
        s.c(osso,o,t,mat,**k);e=dict(k)
        if e.get('rot'):e['rot']=(e['rot'][0],-e['rot'][1],-e['rot'][2])
        if e.get('pv'):e['pv']=(-e['pv'][0],e['pv'][1],e['pv'][2])
        s.c(osso,(-o[0]-t[0],o[1],o[2]),t,mat,**e)
    def fecha(s):
        P_=sorted(s.pix,key=lambda p:-p[0].shape[0]);area=sum((p[0].shape[0]+1)*(p[0].shape[1]+1) for p in P_);W=128
        while W*W<area*1.15:W*=2
        x=y=alt=0;pos=[]
        for im,q,f in P_:
            h,w=im.shape[:2]
            if x+w>W:x=0;y+=alt;alt=0
            pos.append((x,y));x+=w;alt=max(alt,h)
        H=y+alt;H=-(-H//16)*16;o=np.zeros((H,W,4),np.uint8)
        for (im,q,f),(x,y) in zip(P_,pos):h,w=im.shape[:2];o[y:y+h,x:x+w]=im;q['uv'][f]={'uv':[x,y],'uv_size':[w,h]}
        return {'description':{'texture_width':W,'texture_height':H},'bones':s.ossos},Image.fromarray(o)
def retrato(g,im,tam=300,giro=-32,incl=12,escala=None):
    """Foto do modelo parado, para conferir."""
    L=geo(g);por={l[0]:l for l in L};P_=[];pts=[]
    def leva(p,n):
        while n:
            _,pai,pv,rt,_q=por[n]
            if any(rt):p=rot(p,pv,rt)
            n=pai
        return p
    v=lambda p:rot(rot((-p[0],24-p[1],-p[2]),(0,0,0),(0,giro,0)),(0,0,0),(incl,0,0))
    for l in L:
        P_.append((l[4],im,lambda p,n=l[0]:v(leva(p,n))))
        for q in l[4]:
            for k in range(4):pts.append(v(leva(tuple(q[k*5:k*5+3]),l[0])))
    a=np.array(pts) if pts else np.zeros((1,3));mi,ma=a.min(0),a.max(0);e=escala or (tam-16)/max(ma[0]-mi[0],ma[1]-mi[1])
    return raster(P_,tam,e,centro=((mi[0]+ma[0])/2,(mi[1]+ma[1])/2,0),fina=2)
FERAS={}
def fera(f):b=Bicho(f.__name__);f(b);FERAS[f.__name__]=b.fecha();return f
def pernas4(b,x,y,zf,zt,larg,mat,casco):
    for n,sx,z in(('perna_direita',-1,zt),('perna_esquerda',1,zt),('braco_direito',-1,zf),('braco_esquerdo',1,zf)):
        b.osso(n,'raiz' if n[0]=='p' else 'corpo',(sx*x,y,z));o=sx*x-larg/2
        b.c(n,(o,2.5,z-larg/2),(larg,y-1.5,larg),mat);b.c(n,(o-.3,0,z-larg/2-.5),(larg+.6,2.6,larg+.8),casco)
# ---------- mundo normal ----------
@fera
def javali_runico(b):
    P1=('pelo','6b4a34');P2=('pelo','3d2a22');OS=('osso','efe2bd');RU=('runa','5a3f30','4fe8d8');CA=('pedra','2a201c')
    b.osso('corpo','raiz',(0,12,0));b.c('corpo',(-6,7,-9),(12,11,18),P1);b.c('corpo',(-5,17,-9),(10,4,12),P2);b.c('corpo',(-6.4,9,-6),(12.8,7,10),RU);b.c('corpo',(-4,6,-7),(8,2,14),('pelo','8a6448'))
    for i in range(6):b.c('corpo',(-.8,20.5-i*.7,-9+i*3),(1.6,3.4-i*.3,2.4),P2,rot=(-24,0,0))
    b.osso('cabeca','corpo',(0,13,-8));O={'x':'0a0506','o':'4fe8d8','w':'d8fffa'}
    b.c('cabeca',(-4.5,8,-16),(9,9,8),P1,dec={'north':(['xox...xox','xwx...xwx'],O,0,2)});b.c('cabeca',(-3,7.6,-20.5),(6,5,5),('carne','a8705a','7a4a3c'),dec={'north':(['.x..x.'],{'x':'2a1210'},0,2)});b.c('cabeca',(-3.5,16.4,-14),(7,2,6),P2)
    b.dos2('cabeca',(3,7,-19.5),(1.6,2,2),OS);b.dos2('cabeca',(3.6,8.6,-20.4),(1.5,4.6,1.5),OS,rot=(14,0,-14));b.dos2('cabeca',(4,15,-11),(3,4,1.4),P2,rot=(0,0,-32))
    pernas4(b,3.6,8,-6,6,4,P2,CA);b.osso('rabo','corpo',(0,16,9),(30,0,0));b.c('rabo',(-.7,10,9),(1.4,7,1.4),P2)
@fera
def yeti(b):
    F=('pelo','e6eef5');F2=('pelo','b9cbdb');P_=('carne','6f8aa8','4d6684');CH=('chifre','5a6478');GE_=('gelo','9fdcff')
    b.osso('corpo','raiz',(0,18,0));b.c('corpo',(-9,20,-6),(18,16,12),F);b.c('corpo',(-7,14,-5),(14,7,10),F2);b.c('corpo',(-5,21,-6.6),(10,10,1),P_)
    for x,y,h in((-5,34,6),(0,35,8),(5,33,5),(-3,29,5),(3,28,6)):b.c('corpo',(x-1.3,y-3,4.5),(2.6,h,2.6),GE_,rot=(-38,0,x*2))
    b.osso('cabeca','corpo',(0,34,-5));O={'x':'1a2433','o':'ffd84a','w':'ffffff','m':'3a1a24'}
    b.c('cabeca',(-5,31,-13),(10,10,9),F);b.c('cabeca',(-4,31.500,-13.6),(8,7,1),P_,dec={'north':(['xx....xx','xo....ox','........','.mmmmmm.','.wm..mw.'],O,0,1)});b.c('cabeca',(-5.6,38,-13.4),(11.2,2.4,3),F2)
    b.dos2('cabeca',(4.6,37,-10),(4,2.600,2.600),CH);b.dos2('cabeca',(7.4,38,-10),(2.2,5.4,2.2),CH,rot=(0,0,12));b.c('cabeca',(-3,29,-12.6),(6,3,2),F2)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*10,34,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(8.500,7),26,-4),(7,10,8),F);b.c(n,(x(9,6.400),14,-3.600),(6.400,13,7.200),F2);b.c(n,(x(9.400,6),9,-3.600),(6,6,7),P_)
        for i in range(3):b.c(n,(x(9.700+i*2,1.400),7,-4.200),(1.400,3,1.600),CH)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*4.500,14,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(1,7),3,-3.500),(7,12,7.500),F);b.c(n,(x(.6,7.800),0,-6),(7.800,3.600,10),P_)
@fera
def espantalho(b):
    PA=('palha','d8b04a','8a6420');PN=('pano','7a3b2a','c9963a');CA=('pano','34456b','c9963a');SA=('pano','c8a872','a5834e');MA=('madeira','6a4a2c');FE=('metal','aeb6c0')
    b.osso('corpo','raiz',(0,24,0));b.c('corpo',(-5,13,-3),(10,11,6),CA);b.c('corpo',(-5.400,11,-3.300),(10.800,3,6.600),PN);b.c('corpo',(-4,22.500,-2.600),(8,2.600,5.200),PA);b.c('corpo',(-1.600,15,-3.600),(3.200,3.200,1),PN);b.c('corpo',(-9,20.800,-.8),(18,1.600,1.600),MA)
    b.osso('cabeca','corpo',(0,24,0));O={'x':'2a140a','o':'ff8a1c','y':'ffd84a'}
    b.c('cabeca',(-4,24.500,-4),(8,8,8),SA,dec={'north':(['.x....x.','xox..xox','xyx..xyx','.x....x.','........','x.x.x.x.','.x.x.x.x'],O,0,1)});b.c('cabeca',(-7,31.500,-7),(14,1.200,14),PA);b.c('cabeca',(-4.500,32.500,-4.500),(9,3.500,9),('pano','5a3a22','c0392b'));b.c('cabeca',(-3,35.500,-2.500),(6,3,5),('pano','5a3a22'),rot=(-16,0,8))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*6,22,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(5,4),14,-2),(4,9.500,4),CA);b.c(n,(x(5.200,3.600),10,-1.800),(3.600,4.500,3.600),PA);b.c(n,(x(4.700,4.600),13.200,-2.300),(4.600,1.600,4.600),PN)
    b.osso('arma','braco_direito',(-7,11,0),(64,0,0));b.ix['arma']['cubes'].append({'origin':[-7,0,-6],'size':[0,34,12],'uv':{}})
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*2.300,12,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(.3,4),4,-2),(4,8.500,4),('pano','4a3728','2f2219'));b.c(n,(x(.6,3.400),0,-1.700),(3.400,4.500,3.400),PA)
@fera
def cogumelao(b):
    TA=('carne','e8dcc0','c9b48c');CH=('escama','8a2f8f','d86ae0');LU=('brilho','c8fff0','4fe0c0');LA=('pano','d8c8a8','b09a70')
    b.osso('corpo','raiz',(0,20,0));O={'x':'2a1530','o':'4fe0c0'}
    b.c('corpo',(-5,6,-4.500),(10,14,9),TA,dec={'north':(['.xx....xx.','.xo....ox.','..........','...xxxx...','..x....x..'],O,0,3)});b.c('corpo',(-5.600,17,-5.200),(11.200,2,10.400),LA)
    b.osso('cabeca','corpo',(0,20,0));b.c('cabeca',(-11,20,-11),(22,4,22),CH);b.c('cabeca',(-9,24,-9),(18,4,18),CH);b.c('cabeca',(-6,28,-6),(12,3,12),CH);b.c('cabeca',(-10,19.200,-10),(20,1,20),LA)
    for x,y,z,t in((-8,23.600,-9.500,4),(3,23.600,-10,3.500),(5,27.600,2,4),(-6,27.600,3,3),(-2,30.600,-3,4),(7,23.600,6,3),(-10,23.600,4,3)):b.c('cabeca',(x,y,z),(t,1.200,t),LU)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*5.500,16,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(5,3.400),8,-1.700),(3.400,9,3.400),TA);b.c(n,(x(4.500,4.400),5.500,-2.200),(4.400,3.500,4.400),('carne','b98fc0','8a2f8f'))
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*2.600,6,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(.6,4),0,-2.200),(4,6.500,4.400),TA)
    for x,z in((-5,3),(4,4)):b.c('corpo',(x-1,10,z),(1.400,4,1.400),TA);b.c('corpo',(x-2.300,13.500,z-1.300),(4,1.800,4),CH)
@fera
def mariposa(b):
    P_=('pelo','cfd6f2');PE=('pelo','8f86c9');A=('pano','6f6bd0','f0e6a8');A2=('pano','4a4790','f0e6a8');AN=('osso','f0e6a8');O={'x':'14102a','o':'ffe9a8','w':'ffffff','p':'3a2f7a'}
    olho=(['..pppp..','.pooooop','.poxxoop','.pxwxxop','.poxxoop','.poooop.','..pppp..'],O)
    b.osso('corpo','raiz',(0,16,0),(-14,0,0));b.c('corpo',(-3.500,12.500,-5),(7,7,8),P_);b.c('corpo',(-3,12.800,3),(6,5.500,10),PE);b.c('corpo',(-4.200,17.500,-6),(8.400,3,7),P_)
    b.osso('cabeca','corpo',(0,16.500,-5));b.c('cabeca',(-3,13.500,-10),(6,6,5.500),P_,dec={'north':(['x....x','xx..xx','xw..wx','.x..x.'],O,0,1)});b.dos2('cabeca',(1.200,18.500,-13),(1,1,6),AN,rot=(-46,-18,0));b.dos2('cabeca',(1.400,22,-14),(3.400,.8,3),AN,rot=(-46,-18,0))
    for d,s in(('d',-1),('e',1)):
        x=lambda a,w:a if s>0 else -a-w
        b.osso('asa_'+d,'corpo',(s*3,18,-1));b.c('asa_'+d,(x(3,14),17.600,-9),(14,.9,14),A,dec={'up':(olho[0],olho[1],3,3)});b.c('asa_'+d,(x(3,11),17.200,4),(11,.8,11),A2,dec={'up':(olho[0],olho[1],2,2)})
        b.osso('ponta_'+d,'asa_'+d,(s*17,18,-2));b.c('ponta_'+d,(x(17,9),17.700,-11),(9,.8,12),A2)
    b.osso('rabo','corpo',(0,14,12));b.c('rabo',(-2,13.200,12.500),(4,4,5),P_)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'corpo',(s*2,13,-1))
        for i in range(3):b.c(n,(s*2.400-.4,8.500,-4+i*2.600),(.8,5,.8),PE,rot=(0,0,s*16))
# ---------- Nether ----------
@fera
def salamandra(b):
    E1=('veias','3a1e1c','ff8a1c');E2=('escama','5a2a20','ff8a1c');BA=('carne','d8743a','ffb84a');CR=('brilho','ffe27a','ff5a14')
    b.osso('corpo','raiz',(0,7,0));b.c('corpo',(-5,3.500,-9),(10,6.500,18),E1);b.c('corpo',(-4,2.800,-8),(8,1.500,16),BA)
    for i in range(7):b.c('corpo',(-.7,9.500,-8+i*2.500),(1.400,3.500-abs(i-2)*.4,1.800),CR,rot=(-20,0,0))
    b.osso('cabeca','corpo',(0,7,-9));O={'x':'1a0806','o':'fff2b0','y':'ff8a1c'}
    b.c('cabeca',(-4.500,4.500,-18),(9,5,9.500),E2,dec={'north':(['.y.....y.'],O,0,2),'east':(['xox'],O,2,1),'west':(['xox'],O,4,1)});b.c('cabeca',(-3.500,9,-15),(7,1.600,6),E1);b.dos2('cabeca',(2.800,9.200,-14),(2,2,2.400),('gema','fff2b0','ff8a1c'))
    b.osso('queixo','cabeca',(0,4.500,-9),(6,0,0));b.c('queixo',(-4.200,2.800,-17.500),(8.400,1.800,8.500),BA);b.dos2('cabeca',(4,10,-9),(1.300,1.300,6),CR,rot=(26,-24,0));b.dos2('cabeca',(4,7,-9),(1.300,1.300,6),CR,rot=(8,-34,0))
    for n,s,z in(('perna_direita',-1,6),('perna_esquerda',1,6),('braco_direito',-1,-6),('braco_esquerdo',1,-6)):
        b.osso(n,'raiz' if n[0]=='p' else 'corpo',(s*4.500,7,z));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(4,6),4.500,z-1.800),(6,3,3.600),E2,rot=(0,0,-s*14));b.c(n,(x(8,2.800),0,z-1.500),(2.800,6,3),E1);b.c(n,(x(7.400,4),0,z-3.600),(4,1.200,4.600),BA)
    p='corpo'
    for i,(z,t,l) in enumerate(((9,6.500,8),(17,4.600,8),(25,2.800,8))):
        b.osso(f'cauda{i}',p,(0,6.500,z));b.c(f'cauda{i}',(-t/2,6.500-t/2,z-.5),(t,t,l),E1);b.c(f'cauda{i}',(-.6,6.500+t/2-.4,z+1),(1.200,2.200,l-2),CR);p=f'cauda{i}'
@fera
def carrasco(b):
    CO=('carne','7a3a34','4a1e1e');FE=('metal','3a3640');BR=('veias','2a262c','ff7a1c');PN=('pano','5a1420','c9963a');CR=('brilho','fff0a8','ff5a14');OU=('metal','c9963a');MA=('madeira','4a3428')
    b.osso('corpo','raiz',(0,26,0));b.c('corpo',(-7,15,-4.500),(14,12,9),CO,dec={'north':(['..x........x..','...x......x...','....x....x....','.....x..x.....'],{'x':'2a262c'},0,1)});b.c('corpo',(-6.500,12,-4),(13,4,8),FE);b.c('corpo',(-2,11.500,-5),(4,4,1.500),OU);b.c('corpo',(-5,3,-4.600),(10,10,1),PN);b.c('corpo',(-8,24.500,-5),(16,3,10),BR)
    b.osso('cabeca','corpo',(0,27,0));O={'x':'120a0c','o':'ffd84a','r':'ff5a14'}
    b.c('cabeca',(-4,27,-4.500),(8,8,8),PN,dec={'north':(['........','xxx..xxx','xor..rox','xxx..xxx','........','.x.xx.x.'],O,0,1)});b.c('cabeca',(-4.500,34,-5),(9,2,9),PN);b.c('cabeca',(-2,35.500,-1),(4,4,5),PN,rot=(-28,0,0));b.dos2('cabeca',(3.500,30,-2),(3,2,2),('chifre','3a3036'));b.dos2('cabeca',(5.500,31,-2),(1.800,5,1.800),('chifre','3a3036'))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*8.500,25,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(7,5.500),17,-2.800),(5.500,9.500,5.600),CO);b.c(n,(x(7.300,4.900),11,-2.500),(4.900,6.500,5),FE);b.c(n,(x(6.600,6.500),24,-3.400),(6.500,3.500,6.800),BR);b.c(n,(x(8,2),27,-1),(2,3.500,2),('chifre','8f8478'))
    b.osso('arma','braco_direito',(-9.700,12.500,0),(62,0,0));b.ix['arma']['cubes'].append({'origin':[-9.7,-3,-8],'size':[0,43,16],'uv':{}})
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*3.500,13,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(.8,5.600),5,-2.800),(5.600,8.500,5.600),('pano','2a2026','4a3428'));b.c(n,(x(.5,6.200),0,-4),(6.200,5.500,7.600),FE)
@fera
def brasalume(b):
    DO=('veias','a8341c','ffd84a');BO=('carne','ff8a3a','ffd84a');TE=('escama','d8501c','ffb84a');LU=('brilho','fffbe0','ff9a1c')
    b.osso('corpo','raiz',(0,22,0));b.c('corpo',(-7,20,-7),(14,8,14),DO);b.c('corpo',(-5,27.500,-5),(10,3.500,10),DO);b.c('corpo',(-8.500,18.500,-8.500),(17,3,17),BO);b.c('corpo',(-4,15.500,-4),(8,5,8),LU);b.c('corpo',(-2,30.500,-2),(4,2,4),LU)
    b.osso('cabeca','corpo',(0,24,-7));O={'x':'2a0c06','w':'fffbe0'};b.c('cabeca',(-5,21.500,-7.700),(10,5,1),DO,dec={'north':(['.xx....xx.','.xw....wx.','.xx....xx.'],O,0,1)})
    b.osso('manto','corpo',(0,18,0))
    for i in range(6):
        g=i*math.pi/3;x,z=math.cos(g)*6,math.sin(g)*6;l=12+i%3*3;b.osso(f'tira{i}','manto',(x,18,z));b.c(f'tira{i}',(x-1.200,18-l,z-1.200),(2.400,l,2.400),TE);b.c(f'tira{i}',(x-1.800,16-l,z-1.800),(3.600,3,3.600),LU)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):b.osso(n,'corpo',(s*8,20,0));b.c(n,(s*9-1.300,8,-1.300),(2.600,12,2.600),TE);b.c(n,(s*9-2,6,-2),(4,3,4),LU)
# ---------- The End ----------
@fera
def sentinela(b):
    PU=('runa','a87ba8','f0c8ff');P2=('pedra','8a5f8c');ES=('pedra','e6e2a8');GE_=('gema','fff0ff','c04dff');HA=('brilho','ffffff','f0c8ff')
    b.osso('corpo','raiz',(0,18,0));b.c('corpo',(-8,20,-5),(16,14,10),PU);b.c('corpo',(-5,15,-4),(10,6,8),P2);b.c('corpo',(-9,32,-6),(18,4,12),ES);b.c('corpo',(-3,23,-6),(6,6,2),GE_);b.c('corpo',(-6,34,3),(3,10,3),P2);b.c('corpo',(3,34,3),(3,10,3),P2);b.c('corpo',(-5.300,43,3.700),(1.600,5,1.600),HA);b.c('corpo',(3.700,43,3.700),(1.600,5,1.600),HA)
    b.osso('cabeca','corpo',(0,35,-3));O={'x':'2a1030','o':'ff8aff','w':'ffffff'}
    b.c('cabeca',(-4,35,-7),(8,8,8),PU,dec={'north':(['xxxxxxxx','xoo..oox','xow..wox','xxxxxxxx','........','..xxxx..'],O,0,1)});b.c('cabeca',(-4.600,42,-7.600),(9.200,2,9.200),ES);b.c('cabeca',(-1,43.500,-5),(2,5,2),HA)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*11,33,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(9.500,7),27,-4),(7,9,8),ES);b.c(n,(x(10.500,5),18,-2.600),(5,8,5.200),PU);b.c(n,(x(9.500,7),9,-3.600),(7,8.500,7.200),P2);b.c(n,(x(12,2),12,-4.800),(2,2,2),GE_)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*4.500,16,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(1.500,6),7,-3),(6,9,6),PU);b.c(n,(x(.8,7.400),0,-4.400),(7.400,7.500,8.600),P2)
@fera
def arraia(b):
    V=('estrela','1c1440','b9c8ff');V2=('estrela','2c1f5c','ff8aff');BA=('carne','6a5aa0','8f7fd0');LU=('brilho','ffffff','8a5cff');O={'x':'05030f','o':'ff8aff','w':'ffffff'}
    b.osso('corpo','raiz',(0,14,0));b.c('corpo',(-5,12,-11),(10,4.500,20),V);b.c('corpo',(-4,11.200,-10),(8,1.200,17),BA);b.c('corpo',(-3,16,-8),(6,1.500,13),V2)
    for i in range(4):b.c('corpo',(-.8,17,-6+i*3.500),(1.600,1.600,1.600),LU)
    b.osso('cabeca','corpo',(0,14,-11));b.c('cabeca',(-4,12.300,-15),(8,3.800,5),V,dec={'north':(['ow....wo','........'],O,0,1)});b.dos2('cabeca',(3,12,-20),(2,2,6),V2,rot=(0,12,0))
    for d,s in(('d',-1),('e',1)):
        x=lambda a,w:a if s>0 else -a-w
        b.osso('asa_'+d,'corpo',(s*5,14.500,0));b.c('asa_'+d,(x(5,10),13.300,-10),(10,2,16),V);b.c('asa_'+d,(x(5,9),13,5.500),(9,1.200,4),V2)
        b.osso('ponta_'+d,'asa_'+d,(s*15,14.500,0));b.c('ponta_'+d,(x(15,8),13.600,-7),(8,1.400,11),V2);b.c('ponta_'+d,(x(23,5),13.900,-4),(5,.9,6),LU)
    b.osso('rabo','corpo',(0,14,9));b.c('rabo',(-1.200,13,8.500),(2.400,2.400,10),V);b.c('rabo',(-.8,13.300,18),(1.600,1.600,10),V2);b.c('rabo',(-2,12.200,27),(4,4,4),LU)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):b.osso(n,'corpo',(s*2,12,4));b.c(n,(s*2-.7,8,3),(1.400,4.500,1.400),V2)
@fera
def cavaleiro_estelar(b):
    AR=('metal','2f3a78');OU=('metal','d8c06a');ES=('estrela','141a44','ffffff');LU=('brilho','ffffff','8ab8ff');PN=('pano','1a1f52','d8c06a');O={'x':'05060f','o':'9fd0ff','w':'ffffff','g':'d8c06a'}
    b.osso('corpo','raiz',(0,24,0));b.c('corpo',(-5,14,-3),(10,10,6),AR,dec={'north':(['....g....','....g....','..ggwgg..','....g....','....g....'],O,0,2)});b.c('corpo',(-4,11,-2.500),(8,3,5),ES);b.c('corpo',(-5.400,12.500,-3.300),(10.800,1.800,6.600),OU);b.c('corpo',(-4.500,6,-3.200),(9,6,1),PN)
    b.osso('capa','corpo',(0,23.500,3.200),(8,0,0));b.c('capa',(-6,2,3.200),(12,21.500,1),ES)
    b.osso('cabeca','corpo',(0,24,0));b.c('cabeca',(-4,24,-4),(8,8,8),AR,dec={'north':(['........','xxxxxxxx','xowxxwox','xxxxxxxx','...xx...','...xx...'],O,0,1)});b.c('cabeca',(-4.500,30.500,-4.500),(9,1.600,9),OU);b.dos2('cabeca',(4,30,-1),(2,7,2),OU,rot=(0,0,-20));b.dos2('cabeca',(6.400,35.500,-1),(1.600,4.500,1.600),OU,rot=(0,0,16));b.c('cabeca',(-1.500,33,-3.500),(3,3,3),LU,rot=(45,0,45))
    b.osso('halo','corpo',(0,26,5))
    for i in range(8):
        g=i*math.pi/4;b.c('halo',(math.cos(g)*11-1.100,26+math.sin(g)*11-1.100,4.500),(2.200,2.200,1),LU,rot=(0,0,45))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*6,22,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(5.300,3.600),12,-2),(3.600,10,4),ES);b.c(n,(x(4.800,4.600),11.500,-2.400),(4.600,5,4.800),AR);b.c(n,(x(4.400,6),20.500,-3.200),(6,4,6.400),OU)
    b.osso('arma','braco_direito',(-6.800,12.500,0),(72,0,0));b.ix['arma']['cubes'].append({'origin':[-6.800,7,-6.200],'size':[0,34,12.400],'uv':{}})
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*2.300,12,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(.3,4),5,-2),(4,7.500,4),ES);b.c(n,(x(.1,4.600),0,-2.800),(4.600,6,5.400),AR);b.c(n,(x(.6,3.600),5.500,-3.200),(3.600,2.400,1.400),OU)
# ---------- chefes ----------
@fera
def mestre_dojo(b): # 9.2: só os ossos e as medidas; o corpo de verdade sai em corpos.py
    PA=('pano','b83420','f0c860');PE=('couro','b07c54')
    b.osso('corpo','raiz',(0,24,0));b.c('corpo',(-4,12,-2),(8,12,4),PA);b.osso('cabeca','corpo',(0,24,0));b.c('cabeca',(-4,24,-4),(8,8,8),PE)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):b.osso(n,'corpo',(s*6,22,0));b.c(n,(4 if s>0 else -8,12,-2),(4,12,4),PE)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):b.osso(n,'raiz',(s*2,12,0));b.c(n,(0 if s>0 else -4,0,-2),(4,12,4),PA)
@fera
def hidra(b):
    E1=('escama','2f6b46','8fe05a');E2=('escama','1f4a3a');BA=('carne','b8c070','8a9a50');CR=('escama','c0392b','ffb84a');OS=('osso','f0e6c0');O={'x':'0a140a','o':'ffe03a','r':'ff5a1c'}
    b.osso('corpo','raiz',(0,14,0));b.c('corpo',(-10,8,-10),(20,14,24),E1);b.c('corpo',(-8,6.500,-9),(16,3,22),BA);b.c('corpo',(-8,21,-8),(16,3,18),E2)
    for i in range(7):b.c('corpo',(-1,23,-8+i*3.400),(2,6-abs(i-2)*.7,2.600),CR,rot=(-22,0,0))
    for n,s,z in(('perna_direita',-1,9),('perna_esquerda',1,9),('braco_direito',-1,-6),('braco_esquerdo',1,-6)):
        b.osso(n,'raiz' if n[0]=='p' else 'corpo',(s*9,12,z));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(8,6),6,z-3.500),(6,9,7.500),E1);b.c(n,(x(8.500,5.500),0,z-3.500),(5.500,7,6.500),E2);b.c(n,(x(8,6.500),0,z-6),(6.500,2.400,3.500),E2)
        for i in range(3):b.c(n,(x(8.200+i*2.200,1.200),0,z-7.500),(1.200,1.600,2.200),OS)
    p='corpo'
    for i,(z,t) in enumerate(((14,11),(23,8),(32,5),(40,3))):
        b.osso(f'cauda{i}',p,(0,13,z));b.c(f'cauda{i}',(-t/2,13-t/2,z-1),(t,t,10),E1 if i%2==0 else E2);b.c(f'cauda{i}',(-.8,13+t/2-.4,z+2),(1.600,2.500,5),CR);p=f'cauda{i}'
    for k,(x0,gy,gx,al) in enumerate(((0,0,0,4),(-7,26,14,0),(7,-26,14,0))):
        p='corpo';y,z=19,-8
        for j in range(3):
            t=7.500-j*.9;n=f'pesc{k}{"abc"[j]}';b.osso(n,p,(x0,y,z),(gx-26+j*12 if j else gx-8,gy if j==0 else 0,0));b.c(n,(x0-t/2,y-1,z-t/2),(t,9.500+al*.5,t),E1);b.c(n,(x0-t/2+1,y-.5,z-t/2-.6),(t-2,9+al*.5,1),BA);b.c(n,(x0-.8,y+1,z+t/2-.3),(1.600,6,2),CR);y+=8.500+al*.5;p=n
        n='cabeca' if k==0 else f'cabeca{k}';b.osso(n,p,(x0,y,z),(22,0,0));b.c(n,(x0-5,y-1,z-11),(10,6,13),E1,dec={'north':(['.o......o.','.r......r.'],O,0,1),'east':(['xox','xrx'],O,3,1),'west':(['xox','xrx'],O,7,1)});b.c(n,(x0-3.500,y+4.500,z-9),(7,2,9),E2)
        for s in(-1,1):b.c(n,(x0+s*3.500-.9,y+5.500,z-1),(1.800,1.800,7),OS,rot=(28,-s*10,0));b.c(n,(x0+s*5-.4,y,z),(.8,5,5),CR,rot=(0,s*24,0))
        for i in range(4):b.c(n,(x0-4.300+i*2.500,y-2.600,z-10.600),(1,2,1),OS)
        q=f'queixo{k}';b.osso(q,n,(x0,y-1,z),(12,0,0));b.c(q,(x0-4.500,y-3,z-10.500),(9,2.200,11.500),BA)
@fera
def tita_areia(b):
    AR=('areia','d9c07a');A2=('areia','b8935a');RU=('runa','c9a860','2fd0d8');OU=('metal','f0bd3a');LA=('metal','2456b0');GE_=('gema','c8ffff','1fb8c8');O={'x':'2a1c0a','o':'2fe0ff','w':'ffffff'}
    b.osso('corpo','raiz',(0,18,0));b.c('corpo',(-9,24,-6),(18,14,12),RU);b.c('corpo',(-6,16,-4.500),(12,9,9),A2);b.c('corpo',(-10,35,-7),(20,4,14),AR);b.c('corpo',(-3.500,27,-7.200),(7,7,2),OU);b.c('corpo',(-2.300,28.200,-8),(4.600,4.600,2),GE_);b.c('corpo',(-7,16,-5.500),(14,3,11),OU);b.c('corpo',(-3,6,-5.500),(6,11,1.200),LA)
    b.osso('cabeca','corpo',(0,38,-4));b.c('cabeca',(-4.500,37,-10),(9,9,9),AR,dec={'north':(['.........','xxx...xxx','xow...wox','.........','...xxx...','..x...x..'],O,0,1)})
    b.c('cabeca',(-6,45,-10.600),(12,3,11),OU);b.dos2('cabeca',(4.500,33,-9),(3,13,8),LA);b.dos2('cabeca',(4.600,36,-9.400),(3,1.600,8.600),OU);b.dos2('cabeca',(4.600,40,-9.400),(3,1.600,8.600),OU);b.c('cabeca',(-1,46,-12),(2,5,2.500),OU,rot=(12,0,0));b.c('cabeca',(-1.200,32.500,-10),(2.400,5,2.400),OU)
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*12,36,0));x=lambda a,w:a if s>0 else -a-w;m=1.500 if s<0 else 0
        b.c(n,(x(9.500,8),29,-4.500),(8,10,9),RU);b.c(n,(x(9.200,8.600),37.500,-5),(8.600,2.600,10),OU);b.c(n,(x(11,5),20,-2.800),(5,9.500,5.600),A2);b.c(n,(x(9-m,8+m*2),9-m,-5-m/2),(8+m*2,11.500+m,10+m),AR);b.c(n,(x(8.700-m,8.600+m*2),17,-5.300-m/2),(8.600+m*2,2,10.600+m),OU)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*5,17,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(1.500,7),7,-3.500),(7,10,7),A2);b.c(n,(x(.8,8.600),0,-5),(8.600,8,10),RU)
    b.osso('halo','corpo',(0,30,9))
    for i in range(6):
        g=i*math.pi/3;b.c('halo',(math.cos(g)*17-2,30+math.sin(g)*17-2,8),(4,4,4),AR if i%2 else GE_,rot=(20,i*30,45))
@fera
def senhor_brasas(b):
    OB=('veias','201820','ff6a1c');FE=('metal','2c2630');OU=('metal','d8902a');CR=('brilho','fff6c0','ff6a14');OS=('osso','d8c8b0');PN=('pano','6a1018','ffb84a');O={'x':'0a0406','o':'ffe27a','r':'ff5a14'}
    b.osso('corpo','raiz',(0,26,0));b.c('corpo',(-7,16,-4),(14,12,8),OB);b.c('corpo',(-5,12,-3),(10,5,6),FE);b.c('corpo',(-3,18.500,-5),(6,6,2),CR);b.c('corpo',(-7.600,13,-4.600),(15.200,2.400,9.200),OU);b.c('corpo',(-4,2,-4),(8,11,1),PN)
    b.osso('capa','corpo',(0,27,4.500),(10,0,0));b.c('capa',(-8,1,4.500),(16,26,1),PN)
    for i in range(5):b.c('capa',(-8+i*3.400,-2+i%2*1.500,4.400),(2,4,1.200),CR)
    b.osso('cabeca','corpo',(0,28,0));b.c('cabeca',(-4,28,-4),(8,8,8),OS,dec={'north':(['.xx..xx.','.xo..ox.','.xr..rx.','...xx...','.x.xx.x.','.x.xx.x.'],O,0,1)});b.c('cabeca',(-5,34,-5),(10,2.600,10),OU)
    for x,z,h in((-5,-5,4),(-1,-5.400,6.500),(3,-5,4),(-5,3,5),(3,3,5),(-1,3.600,7)):b.c('cabeca',(x,36,z),(2,h,2),OU);b.c('cabeca',(x+.3,36+h,z+.3),(1.400,2.400,1.400),CR)
    b.dos2('cabeca',(3.600,33,-1.500),(5,2.600,3),('chifre','3a2a2e'));b.dos2('cabeca',(7,34.500,-1.200),(2.600,7,2.400),('chifre','3a2a2e'),rot=(0,0,10))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*8.500,26,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(7.300,4.600),15,-2.500),(4.600,11,5),OB);b.c(n,(x(6.800,5.600),13,-3),(5.600,6,6),FE);b.c(n,(x(6.300,8),25,-4),(8,4.500,8),OU);b.c(n,(x(8.500,2.200),29,-1),(2.200,5,2.200),CR)
    for d,s in(('d',-1),('e',1)):
        n='braco2_'+d;b.osso(n,'corpo',(s*7,20,1),(-52,s*-20,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(6.500,3.800),9,-1),(3.800,11,4),OB);b.c(n,(x(6,4.800),6,-1.500),(4.800,4,5),CR)
    b.osso('arma','braco_direito',(-9.500,14.500,0),(70,0,0));b.ix['arma']['cubes'].append({'origin':[-9.500,8,-7.500],'size':[0,42,15],'uv':{}})
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*3,14,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(.6,5),6,-2.500),(5,8.500,5),OB);b.c(n,(x(.3,5.700),0,-3.600),(5.700,7,6.800),FE);b.c(n,(x(1,4.200),6,-3.600),(4.200,3,1.500),OU)
@fera
def devorador(b):
    V=('estrela','140c34','c8b8ff');V2=('estrela','2a1458','ff8aff');CA=('carne','8a2a8f','d84ad0');OS=('osso','f0e6ff');LU=('brilho','ffffff','8a5cff');O={'x':'05020c','o':'ffe27a','w':'ffffff','p':'ff4ad0'}
    olho=(['.xxxx.','xooox.','xoxxox','xoxxox','xoooox','.xxxx.'],O)
    b.osso('corpo','raiz',(0,26,0));b.c('corpo',(-11,20,-6),(22,14,20),V);b.c('corpo',(-9,18,-4),(18,18,16),V2);b.c('corpo',(-7,22,13),(14,11,5),V);b.c('corpo',(-9,21,-8),(18,8,4),CA)
    for x,y,z in((-6,34,-2),(0,35,2),(6,34,-2),(-3,34,8),(4,34,9)):b.c('corpo',(x-1.300,y,z),(2.600,6+x%3,2.600),LU,rot=(-24,0,x*3))
    b.osso('tampa','corpo',(0,27,-2));b.c('tampa',(-12,27,-18),(24,9,18),V,dec={'north':(olho[0],olho[1],2,1),'east':(olho[0],olho[1],3,1),'west':(olho[0],olho[1],9,1)});b.c('tampa',(4,29,-18.400),(6,6,1),V,dec={'north':olho});b.c('tampa',(-9,35.500,-15),(18,3,14),V2);b.c('tampa',(-1.800,31,-19),(3.600,4,2),('gema','ffffff','ff4ad0'))
    for i in range(7):b.c('tampa',(-11+i*3.300,23.500+i%2,-17.600),(2,4,2),OS)
    for i in range(4):b.dos2('tampa',(9.600,23.500+i%2,-14+i*3.400),(2,4,2),OS)
    b.osso('queixo','corpo',(0,20,-2),(16,0,0));b.c('queixo',(-11,16,-17),(22,5,17),V2);b.c('queixo',(-9,20.400,-15),(18,1,14),CA)
    for i in range(6):b.c('queixo',(-9.500+i*3.500,20.500,-16.600),(2,3.500,2),OS)
    b.osso('lingua','queixo',(0,21,-3));b.c('lingua',(-2.500,21,-14),(5,1.600,12),('carne','ff4ad0','ffb8f0'))
    b.osso('manto','corpo',(0,19,4))
    for i in range(6):
        g=i*math.pi/3+.5;x,z=math.cos(g)*8,4+math.sin(g)*7;l=14+i%3*4;b.osso(f'tira{i}','manto',(x,19,z));b.c(f'tira{i}',(x-1.600,19-l,z-1.600),(3.200,l,3.200),V2);b.c(f'tira{i}',(x-1.100,15-l,z-1.100),(2.200,5,2.200),LU)
    b.osso('halo','corpo',(0,27,9))
    for i in range(12):
        g=i*math.pi/6;b.c('halo',(math.cos(g)*21-2,27+math.sin(g)*21-1,8.500),(4,2,1.500),LU if i%3==0 else V2,rot=(0,0,math.degrees(g)+90))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*14,27,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(13,5),17,-3),(5,11,6),V);b.c(n,(x(12.500,6),12,-4),(6,6,8),V2)
        for i in range(3):b.c(n,(x(12.800+i*2,1.500),7.500,-4.500),(1.500,5,1.800),OS)
@fera
def forjador(b):
    AC=('veias','2a2f3c','ffb428');A2=('metal','3c4354');BZ=('metal','c8883c');BR=('brilho','fff8d8','ff9a1c');CO=('madeira','4a2e20');RU=('runa','2c3444','48f0d8');FO=('metal','1c2028');BA=('brilho','ffe68a','ff6a10')
    O={'x':'0c0e14','o':'48f0d8','w':'ffffff','b':'c8883c','f':'ffb428','F':'fff3c0'}
    b.osso('corpo','raiz',(0,20,0))
    b.c('corpo',(-10,26,-5.500),(20,13,12),AC);b.c('corpo',(-7.500,18,-4.500),(15,9,9.500),A2);b.c('corpo',(-11.500,37,-6.500),(23,4,14),RU)
    b.c('corpo',(-4.500,27.500,-6.800),(9,8.500,2),FO);b.c('corpo',(-3.300,28.700,-7.300),(6.600,6,1.500),BR)
    b.c('corpo',(-8.400,16.500,-5.600),(16.800,3.200,11.600),CO);b.c('corpo',(-2.800,15.700,-6.900),(5.600,4.800,2),BZ)
    b.c('corpo',(-6.500,3,-6),(13,14.500,1.400),CO,dec={'north':(['.b.........b.','..b.......b..','...b.....b...','....bbbbb....','......o......','.....ooo.....','....oo.oo....','.....ooo.....','......o......','.............','bbbbbbbbbbbbb'],O,0,2)})
    b.osso('cabeca','corpo',(0,40,-2))
    b.c('cabeca',(-5,39,-8),(10,10,10),A2,dec={'north':(['..........','xxxxxxxxxx','xoowxxwoox','xxxxxxxxxx','....bb....','...bxxb...'],O,0,2)})
    b.c('cabeca',(-5.700,47.500,-8.700),(11.400,2.600,11.400),BZ);b.c('cabeca',(-1.200,43,-9.200),(2.400,7,2),BZ)
    for x,l,y in((-4.500,2,8),(-2.300,2.200,11),(.1,2.200,11),(2.500,2,8)):b.c('cabeca',(x,41-y,-8.700),(l,y,2.200),BR if y>9 else BA)
    b.dos2('cabeca',(4.800,44,-5),(5.500,3,3.600),('chifre','d8c8a0','8a6a40'));b.dos2('cabeca',(8.800,45.500,-4.700),(3,9,3),('chifre','d8c8a0','8a6a40'),rot=(0,0,-8))
    for i,(x,h) in enumerate(((-3.300,5),(-.900,8),(1.600,5.500))):b.c('cabeca',(x,50,-4+i%2*2),(1.900,h,1.900),BR if i%2 else BA)
    # a roda das oito lâminas gira nas costas
    b.osso('halo','corpo',(0,34,9))
    for i,(c1,c2) in enumerate((('fff0a0','ff7a10'),('ffffff','bfeee6'),('ffc0c0','e0303c'),('ffffff','ffd040'))*2):
        g=i*math.pi/4;s_,c_=math.sin(g),math.cos(g);gr=-math.degrees(g);pv=(0,34,9)
        b.c('halo',(-1.500,49,8.500),(3,14 if i%2==0 else 10,1),('cristal',c1,c2),rot=(0,0,gr),pv=pv);b.c('halo',(-.6,49,8.200),(1.200,12 if i%2==0 else 8,1.600),('brilho',c1,c2),rot=(0,0,gr),pv=pv)
        b.c('halo',(-3,47.500,8),(6,1.700,2),BZ,rot=(0,0,gr),pv=pv);b.c('halo',(-.8,44,8.200),(1.600,3.800,1.600),CO,rot=(0,0,gr),pv=pv)
    for i in range(16):
        g=i*math.pi/8;b.c('halo',(math.cos(g)*10.500-2.200,34+math.sin(g)*10.500-1,8),(4.400,2,2),BZ if i%2 else FO,rot=(0,0,math.degrees(g)+90))
    for n,s in(('braco_direito',-1),('braco_esquerdo',1)):
        b.osso(n,'corpo',(s*13,37,0));x=lambda a,w:a if s>0 else -a-w
        b.c(n,(x(10.500,7.500),27,-4),(7.500,12,8),AC);b.c(n,(x(11,6.500),19,-3.600),(6.500,9,7.200),A2);b.c(n,(x(10,8.500),14,-4.600),(8.500,8,9.200),RU);b.c(n,(x(9.600,9.300),20.500,-5),(9.300,2,10),BZ)
    # ombro direito: uma bigorna; esquerdo: as chaminés
    b.c('braco_direito',(-19.500,38,-5),(10,2.400,10),FO);b.c('braco_direito',(-17.500,40.200,-3),(6,3,6),FO);b.c('braco_direito',(-21,43,-4),(13,4,8),A2);b.c('braco_direito',(-26,43.800,-2.500),(5.500,2.700,5),A2);b.c('braco_direito',(-20,46.900,-3),(10,.8,6),BA)
    b.c('braco_esquerdo',(9.500,38,-5.500),(10.500,3.600,11),FO);b.c('braco_esquerdo',(9.200,41,-5.800),(11,1.300,11.600),BZ)
    for x,z,h in((11,-3.500,9),(15.500,-1,12),(11.500,1.800,7)):b.c('braco_esquerdo',(x,42,z),(3.200,h,3.200),FO);b.c('braco_esquerdo',(x-.4,41.500+h,z-.4),(4,1.400,4),BZ);b.c('braco_esquerdo',(x+.6,42.800+h,z+.6),(2,.8,2),BA)
    # o malho
    b.osso('arma','braco_direito',(-14.500,16,0),(104,0,0))
    b.c('arma',(-15.500,2,-1),(2,40,2),CO)
    for y in(6,11,16,21):b.c('arma',(-15.900,y,-1.400),(2.800,1.300,2.800),BZ)
    b.c('arma',(-19.500,36,-9),(10,10,18),A2);b.c('arma',(-20.300,35.200,-10.500),(11.600,11.600,3),BZ);b.c('arma',(-20.300,35.200,7.500),(11.600,11.600,3),BZ);b.c('arma',(-19,36.500,-12),(9,9,2),BR);b.c('arma',(-19,36.500,10),(9,9,2),BR)
    b.c('arma',(-20,38.500,-5),(11,5,10),RU);b.c('arma',(-16.200,46,-1.700),(3.400,4,3.400),BZ);b.c('arma',(-15.500,.2,-1),(2,2,2),BA)
    # a tenaz com a lâmina em brasa
    b.osso('tenaz','braco_esquerdo',(14,16,-2),(-58,0,0))
    for s in(-1,1):b.c('tenaz',(14+s*1.100-.6,4,-3),(1.200,13,1.200),FO)
    b.c('tenaz',(12.500,3,-3.400),(3,2.500,2),FO);b.c('tenaz',(12.400,-14,-3),(3.200,17,1.200),BR);b.c('tenaz',(13.100,-17,-3),(1.800,3,1.200),BA)
    for n,s in(('perna_direita',-1),('perna_esquerda',1)):
        b.osso(n,'raiz',(s*6.300,18,0));x=lambda a,w:a+1.300 if s>0 else -a-w-1.300
        b.c(n,(x(1.300,7.500),9,-3.800),(7.500,10,7.600),AC);b.c(n,(x(.6,9),0,-5.500),(9,9,10.500),A2);b.c(n,(x(.3,9.600),7.500,-6),(9.600,2.200,11.500),BZ);b.c(n,(x(1.200,7.800),0,-8),(7.800,4,3),FO)
