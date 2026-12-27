# Conteúdo da 2.0; usado por porta.py depois de novidades.py
hx=lambda s:tuple(int(s[i:i+2],16) for i in(0,2,4))+(255,)
def raster(partes,tam,escala=1,luz=(-.35,.75,.56),centro=(0,0,0),fina=3):
    """Foto de quadriláteros com sombra simples, para fazer os ícones. partes: [(quads, imagem, função que gira)]"""
    S=tam*fina;cor=np.zeros((S,S,4),np.float32);prof=np.full((S,S),-1e9,np.float32);L=np.array(luz)/np.linalg.norm(luz)
    for Q,tx,g in partes:
        a=np.asarray(tx.convert('RGBA'),np.float32);th,tw=a.shape[:2]
        for q in Q:
            V=np.array([g(tuple(q[k*5:k*5+3])) for k in range(4)],np.float32)-np.array(centro,np.float32);uv=np.array([q[k*5+3:k*5+5] for k in range(4)])
            n=np.cross(V[1]-V[0],V[2]-V[0]);d=np.linalg.norm(n)
            if d<1e-9:continue
            n=n/d;s=.62+.38*max(0,abs(float(n@L)) if n[2]*1>=0 else 0)
            P=np.stack([S/2+V[:,0]*escala*fina,S/2-V[:,1]*escala*fina],1)
            for t in((0,1,2),(0,2,3)):
                A,B,C=P[list(t)];ar=(B[0]-A[0])*(C[1]-A[1])-(B[1]-A[1])*(C[0]-A[0])
                if abs(ar)<1e-6:continue
                x0,x1=int(max(0,min(A[0],B[0],C[0]))),int(min(S-1,max(A[0],B[0],C[0])+1));y0,y1=int(max(0,min(A[1],B[1],C[1]))),int(min(S-1,max(A[1],B[1],C[1])+1))
                if x1<x0 or y1<y0:continue
                X,Y=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5)
                w1=((X-A[0])*(C[1]-A[1])-(Y-A[1])*(C[0]-A[0]))/ar;w2=((B[0]-A[0])*(Y-A[1])-(B[1]-A[1])*(X-A[0]))/ar;w0=1-w1-w2
                z=w0*V[t[0],2]+w1*V[t[1],2]+w2*V[t[2],2];m=(w0>=-1e-4)&(w1>=-1e-4)&(w2>=-1e-4)&(z>prof[y0:y1+1,x0:x1+1])
                if not m.any():continue
                u=w0*uv[t[0],0]+w1*uv[t[1],0]+w2*uv[t[2],0];v=w0*uv[t[0],1]+w1*uv[t[1],1]+w2*uv[t[2],1]
                c=a[np.clip((v*th).astype(int),0,th-1),np.clip((u*tw).astype(int),0,tw-1)];m&=c[...,3]>60
                c=c.copy();c[...,:3]*=s
                prof[y0:y1+1,x0:x1+1][m]=z[m];cor[y0:y1+1,x0:x1+1][m]=c[m]
    # um pixel do ícone é a cor que mais aparece no quadradinho dele
    o=np.zeros((tam,tam,4),np.uint8);B=cor.reshape(tam,fina,tam,fina,4).transpose(0,2,1,3,4).reshape(tam,tam,fina*fina,4);on=B[...,3]>0;n=on.sum(-1)
    md=(B[...,:3]*on[...,None]).sum(2)/np.maximum(n,1)[...,None];k=n*2>=fina*fina;o[k,:3]=md[k].clip(0,255);o[k,3]=255
    return Image.fromarray(o)
def contorno(im,f=.25):
    a=np.asarray(im).copy();on=a[...,3]>0;o=a.copy()
    for dy,dx in((0,1),(0,-1),(1,0),(-1,0)):
        v=np.roll(a,(dy,dx),(0,1));vo=np.roll(on,(dy,dx),(0,1))
        if dy>0:vo[0]=0
        if dy<0:vo[-1]=0
        if dx>0:vo[:,0]=0
        if dx<0:vo[:,-1]=0
        k=~on&vo&(o[...,3]==0);o[k,:3]=v[k,:3]*f;o[k,3]=255
    return Image.fromarray(o)
# ---------- orbe em 3D ----------
METAL={1:('f4f8fb','b9c6d2','7f8fa0','4a5665'),2:('d9f3ff','86b9d8','4d7fa6','2a4a6b'),3:('fff3b0','f7c843','c98a1c','7a4a0c'),4:('f3d0ff','c06bf5','7f2fc4','431070')}
VIDRO=('eafffb','9dfbe9','4de8cf','23bfae','12908a','0b6468','083f4a')
def orbe3d(n):
    r=6;R_=9;E_=.62;cel={};rr=random.Random(n)
    for x in range(-R_,R_+1):
        for y in range(-R_,R_+1):
            for z in range(-R_,R_+1):
                d=math.sqrt(x*x+y*y+z*z)
                if d<=r+.35:
                    # redemoinho dentro do vidro
                    a=math.atan2(z,x);s=math.sin(a*2+y*.75)*.9+math.sin(a*3-y*.5+1)*.4
                    k=3.1-y/r*2.1-s*.85;cel[x,y,z]=VIDRO[max(0,min(6,round(k)))]
                h=math.hypot(x,z);yy=y-x*.28 # aro inclinado
                if 6.6<=h<=8.1 and abs(yy)<.75:cel[x,y,z]=METAL[n][1 if (round(math.degrees(math.atan2(z,x)))//15)%2 else 2]
                h2=math.hypot(x,y)
                if n>=2 and 6.6<=h2<=7.6 and abs(z)<.6:cel[x,y,z]=METAL[n][1 if y>0 else 2]
    for a in range(4):# joias no aro
        x,z=round(math.cos(a*math.pi/2)*8),round(math.sin(a*math.pi/2)*8)
        for i,j,k in((0,0,0),(0,1,0),(0,-1,0)):cel[x+i,round(x*.28)+j,z+k]=METAL[n][0] if j==0 else METAL[n][3]
    cores=sorted(set(cel.values()));px=Image.new('RGBA',(16,16))
    for i,c in enumerate(cores):px.putpixel((i%16,i//16),hx(c))
    Q=[]
    for (x,y,z),c in cel.items():
        i=cores.index(c);u,v=(i%16+.5)/16,(i//16+.5)/16;uv=[(u,v)]*4;a,b=lambda t:(t-.5)*E_,lambda t:(t+.5)*E_
        x0,x1,y0,y1,z0,z1=a(x),b(x),a(y),b(y),a(z),b(z)
        for (dx,dy,dz),f in {(0,0,1):[(x0,y1,z1),(x0,y0,z1),(x1,y0,z1),(x1,y1,z1)],(0,0,-1):[(x1,y1,z0),(x1,y0,z0),(x0,y0,z0),(x0,y1,z0)],(1,0,0):[(x1,y1,z1),(x1,y0,z1),(x1,y0,z0),(x1,y1,z0)],(-1,0,0):[(x0,y1,z0),(x0,y0,z0),(x0,y0,z1),(x0,y1,z1)],(0,1,0):[(x0,y1,z0),(x0,y1,z1),(x1,y1,z1),(x1,y1,z0)],(0,-1,0):[(x0,y0,z1),(x0,y0,z0),(x1,y0,z0),(x1,y0,z1)]}.items():
            if (x+dx,y+dy,z+dz) not in cel:Q.append(quad(f,uv,lambda p:p))
    return Q,px
LAMINA=['.....w.....','....wlk....','....wlk....','...wlmdk...','...wlmdk...','..wllmddk..','..wllmddk..','..wllmddk..','..wllmddk..','..wlgmgdk..','..wllmddk..','..wllmddk..','..wllmddk..','..wllmddk..','..wllmddk..','...wlmdk...','...wlmdk...','A..aabcc..C','aaabbBbbccc','.bbccBccdd.','....abd....','....xyx....','....yxy....','....xyx....','....yxy....','....abd....','.....c.....']
ALT={'w':1,'l':2,'m':4,'d':2,'k':1,'g':5,'a':4,'b':5,'c':4,'B':7,'x':3,'y':3,'A':3,'C':3}
def lamina(n):
    m=METAL[n];cr=dict(w='e8fffa',l='8ff0e4',m='d8fff8',d='2fa9a4',k='14595f',g=VIDRO[1],a=m[0],b=m[1],c=m[2],d2=m[3],B=VIDRO[2],x='2a2140',y='4a3a6b',A=m[0],C=m[2])
    H,W=len(LAMINA),len(LAMINA[0]);t=np.zeros((H,W),int);im=np.zeros((H,W,4),np.uint8)
    for j,l in enumerate(LAMINA):
        for i,c in enumerate(l):
            if c=='.':continue
            t[H-1-j,i]=ALT[c];im[j,i]=hx(cr['d2'] if c=='d' and j>16 else cr[c])
    tx=Image.new('RGBA',(W*2,H));a=Image.fromarray(im);tx.paste(a,(0,0));tx.paste(a,(W,0))
    return malha_voxel(t,.5,W/2,H/2),tx
for n in range(1,5):
    Q,tx=orbe3d(n);compacta(f'arma/orbe_{n}',Q);png(tx,f'textures/arma/orbe_{n}.png')
    QL,tl=lamina(n);compacta(f'arma/lamina_orbe_{n}',QL);png(tl,f'textures/arma/lamina_orbe_{n}.png')
    # ícone: a roda de lâminas com o orbe na frente
    k=3+n;P=[]
    for i in range(k):
        g=math.radians(i*360/k+12);P.append((QL,tl,lambda p,g=g:(p[0]*math.cos(g)-(p[1]+10.5)*math.sin(g),p[0]*math.sin(g)+(p[1]+10.5)*math.cos(g),p[2]-9)))
    P.append((Q,tx,lambda p:rot(rot(tuple(c*1.25 for c in p),(0,0,0),(0,28,0)),(0,0,0),(18,0,0))))
    png(contorno(raster(P,64,1.72)),f'textures/item/orbe_laminas{"_%d"%n if n>1 else ""}.png')
# ---------- textos das armas ----------
def dica(k,a,b):pt[k],en[k]=a,b
for e,a,b in(('fogo','Põe fogo no alvo e corta em volta','Sets the target on fire and slashes around'),('gelo','Congela e deixa lento','Freezes and slows'),('raio','Cai um raio no alvo','Lightning strikes the target'),
 ('terra','Racha o chão e pode atordoar','Cracks the ground and may stun'),('agua','Onda que empurra o alvo','Wave that pushes the target'),('sombra','Cega, enfraquece e fere mais pelas costas','Blinds, weakens, extra damage from behind'),
 ('luz','Marca com luz e fere mais os mortos-vivos','Marks with light, extra damage to undead'),('astral','Atravessa e faz cair uma estrela','Pierces and drops a star'),('dragao','Fogo de dragão e golpe pesado à frente','Dragon fire and heavy frontal blow')):dica(f'espada.{M}.{e}.golpe',a,b)
nvs(('dica.toque','Toque no botão direito: %s','Tap right-click: %s'),('dica.arremesso','Segure o botão direito e solte: arremessa, e ele volta sozinho','Hold right-click and release: throws it, and it comes back by itself'),
 ('hc.orbe_laminas.0','Lâminas Caçadoras','Hunting Blades'),('hc.orbe_laminas.0.diz','Todas as lâminas voam nos inimigos à frente. Atacar também lança as lâminas em quem está na mira','All blades fly at the enemies ahead. Attacking also launches the blades at your target'),
 ('hc.orbe_laminas.1.diz','Por 10 s, as lâminas atacam quem chegar perto','For 10 s, the blades attack whoever comes close'))
pt[f'entity.{M}.tridente_lancado'],en[f'entity.{M}.tridente_lancado']='Tridente','Trident'
