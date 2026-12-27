# Relevo e peças em 3D dos chefes, e a camada que brilha no escuro de todos os monstros. Roda depois das malhas prontas; usado por porta.py
import colorsys
exec(open(LOC+'pecas3d.py',encoding='utf-8').read())
_hx=lambda h:tuple(int(h[i:i+2],16) for i in(0,2,4))
def le_malha(p):
    b=open(p,'rb').read();n,i=struct.unpack_from('>i',b)[0],4;O=[]
    for _ in range(n):
        l=struct.unpack_from('>h',b,i)[0];nm=b[i+2:i+2+l].decode();i+=2+l;pai=struct.unpack_from('>h',b,i)[0];i+=2;f=struct.unpack_from('>6f',b,i);i+=24;k=struct.unpack_from('>i',b,i)[0];i+=4
        O.append([nm,pai,f,[list(struct.unpack_from('>23f',b,i+j*92)) for j in range(k)]]);i+=k*92
    return O
def relevo(Q,im,alt):
    """Levanta do quadrilátero os pixels com altura > 0: cada retângulo vira uma peça com lados de verdade."""
    H,W=im.shape[:2];N=[]
    for q in Q:
        P=np.array(q[:20]).reshape(4,5);u,v=P[:,3]*W,P[:,4]*H;u0,v0,u1,v1=(int(round(x)) for x in(u.min(),v.min(),u.max(),v.max()));w,h=u1-u0,v1-v0
        if w<1 or h<1:continue
        # posição de um ponto da textura no espaço (o quad é um retângulo)
        A=np.c_[u,v,np.ones(4)];S=np.linalg.lstsq(A,P[:,:3],rcond=None)[0];pos=lambda a,b:np.array([a,b,1.])@S;n=np.array(q[20:])
        g=np.array([[alt(im[y,x]) for x in range(u0,u1)] for y in range(v0,v1)]);feito=np.zeros_like(g,bool)
        for y in range(h):
            for x in range(w):
                a=g[y,x]
                if a<=0 or feito[y,x]:continue
                x2=x+1
                while x2<w and g[y,x2]==a and not feito[y,x2]:x2+=1
                y2=y+1
                while y2<h and (g[y2,x:x2]==a).all() and not feito[y2,x:x2].any():y2+=1
                feito[y:y2,x:x2]=1
                # na beirada do cubo a peça passa um pouco para fechar a quina
                du=np.linalg.norm(S[0]) or 1;dv=np.linalg.norm(S[1]) or 1;f=lambda c,l,t:c-(a*.98/t if c==0 else 0)+(a*.98/t if c==l else 0)
                X0,X1,Y0,Y1=u0+f(x,w,du),u0+f(x2,w,du),v0+f(y,h,dv),v0+f(y2,h,dv);c=[(X0,Y0),(X0,Y1),(X1,Y1),(X1,Y0)];b=[pos(*k) for k in c];t=[p+n*a for p in b]
                tu=[(u0+x,v0+y),(u0+x,v0+y2),(u0+x2,v0+y2),(u0+x2,v0+y)];m=(sum(b)/4)
                N.append([k for p,z in zip(t,tu) for k in(*p,z[0]/W,z[1]/H)]+list(n))
                for i in range(4):
                    j=(i+1)%4;e=.35;ca,cb=tu[i],tu[j];cen=((tu[0][0]+tu[2][0])/2,(tu[0][1]+tu[2][1])/2)
                    den=lambda z:(z[0]+(e if z[0]<cen[0] else -e),z[1]+(e if z[1]<cen[1] else -e));ia,ib=den(ca),den(cb)
                    nn=np.cross(b[j]-b[i],n);d=np.linalg.norm(nn)
                    if d<1e-6:continue
                    nn/=d
                    if nn@((b[i]+b[j])/2-m)<0:nn=-nn
                    N.append([k for p,z in((t[i],ia),(b[i],ia),(b[j],ib),(t[j],ib)) for k in(*p,z[0]/W,z[1]/H)]+list(nn))
    return N
def alturas(**k):
    t={_hx(c):a for a,l in k.values() for c in l.split()}
    return lambda p:t.get(tuple(int(v) for v in p[:3]),0) if p[3]>25 else 0
def por_hsv(f):
    m={}
    def g(p):
        c=tuple(int(v) for v in p)
        if c not in m:m[c]=f(*colorsys.rgb_to_hsv(*(v/255 for v in c[:3]))) if c[3]>25 else 0
        return m[c]
    return g
_our=lambda h,s,v:.5 if .08<h<.17 and s>.55 and v>.82 else 0
RELEVO=dict(
 mestre=alturas(a=(.55,'fff0b0 ffd257 ffdc62 d99a2b fff0a8 c4b08c e8dcc0 fffbe8'),b=(.3,'8d86b8')),conde=alturas(a=(.5,'c41e3a ff3048 a00c24 98142a fff0b0'),b=(.28,'6a5c6c')),
 arauto=alturas(a=(.55,'ffdc62 ffd257 fff0a8 fff0b0'),b=(.28,'c2cadb e4e8f2')),carcereiro=alturas(a=(.5,'12908a 149c90 48f0d8 d8b070'),b=(.3,'9aa4b4 c8d0dc 8e98a8')),
 guarda_inverno=alturas(a=(.5,'4fa9ea 8fdcff'),b=(.26,'d8ecf8 a4c8e0')),guarda_tempestade=alturas(a=(.55,'ffe135 ffb300 d8b030 fff0b0'),b=(.28,'8a90b8')),
 soberano=alturas(a=(.45,'12908a b9c8ff 7fa0ff'),b=(.55,'ffd257 d99a2b fff0b0')),soberano_2=alturas(a=(.5,'d48aff 8b2fe0 12908a b9c8ff'),b=(.6,'ffd257 d99a2b fff0b0')),
 guarda_crepusculo=alturas(a=(.45,'5b2ca3 d9a8ff'),b=(.35,'b9c4d0 7d8a99')),guarda_podridao=alturas(a=(.5,'74cf2c 8fd63c 3d9626 4c8f1c'),b=(.35,'b9c4d0 7d8a99')),
 # nos de pedra é o contrário: a rocha sobe e a lava fica no fundo da rachadura
 colosso=alturas(a=(.75,'4c3536'),b=(.4,'382628'),c=(.2,'25191c')),guarda_cinzas=alturas(a=(.75,'4a4440'),b=(.4,'342f2d'),c=(.2,'221e1d')),
 guarda_lua=alturas(a=(.5,'363e5c 5c543e'),b=(.25,'272d46')),senhor_brasas=por_hsv(_our),tita_areia=por_hsv(_our),devorador=por_hsv(lambda h,s,v:.45 if v>.6 and s>.25 else 0))
ARMAS_=lambda n,o:o.startswith('arma') and n!='carcereiro' or o.startswith('lamina')
# ---------- o que brilha ----------
def acende(p,extra=()):
    """Pixels que brilham no escuro: cores vivas, menos o dourado, e as cores da lista."""
    h,s,v=colorsys.rgb_to_hsv(*(x/255 for x in p[:3]))
    return p[3]>25 and (tuple(int(x) for x in p[:3]) in extra or v>.86 and s>.42 and not .09<h<.17)
LUZES={k:{_hx(c) for c in l.split()} for k,l in dict(mestre='ffffff fffbe8',conde='ff3048 ffd0d8 ffb3b0',arauto='ffffff fff0a8',carcereiro='48f0d8 c8fff4 d8fff8',guarda_inverno='ffffff 8fdcff',guarda_tempestade='ffffff',soberano='b9c8ff c8fff4 7fa0ff dff8f4',
 soberano_2='d48aff c8fff4 b9c8ff f4f0ff 8b2fe0',guarda_crepusculo='d9a8ff dff8f4',guarda_podridao='f0ffb0 e9ff9a 8fd63c',colosso='ffffff fff0a8 ff8f1f fff6b8 ffe135 e8491a ffb300 c04dff',guarda_cinzas='ffffff fff0a8 ff8f1f fff6b8 e8491a',guarda_lua='b8ccff f4f8ff 6c8cf0 fffdf0').items()}
_mats={}
for _n,(_g,_i) in FERAS.items():
    for _b in _g['bones']:
        for _c0 in _b['cubes']:
            for _f,_u in _c0['uv'].items():_mats.setdefault(_n,[]).append((_c0.get('mat'),_u))
def luz_de(mats,im,o,dx=0,dy=0):
    for m,u in mats:
        if not m:continue
        x,y=(int(v) for v in u['uv']);w_,h_=(int(v) for v in u['uv_size']);p=im[y:y+h_,x:x+w_]
        if m[0] in('brilho','gema','cristal'):k=np.ones(p.shape[:2],bool)
        elif m[0] in('veias','runa','estrela') and len(m)>2:k=(np.abs(p[...,:3].astype(int)-np.array(_hx(m[2]))).max(-1)<4)
        else:k=p[...,:3].astype(int).min(-1)>400
        o[dy+y:dy+y+h_,dx+x:dx+x+w_][k]=p[k]
q0=q1=0
for _d in('malhas/brilho','textures/entity/brilho'):shutil.rmtree(AS+_d,ignore_errors=True)
for _p in sorted(glob.glob(AS+'malhas/monstro/*.bin')):
    n=_p.split('/')[-1][:-4];_t=AS+f'textures/entity/{n}.png'
    if not os.path.exists(_t):continue
    im=np.asarray(Image.open(_t).convert('RGBA')).copy();H,W=im.shape[:2];lu=np.zeros_like(im);ex=LUZES.get(n,())
    if n in FERAS:
        g0,i0=FERAS[n];luz_de(_mats[n],im,lu);corte=(i0.height,i0.width)
    else:corte=(0,0)
    dentro={}
    for y in range(H):
        for x in range(W):
            if y<corte[0] and x<corte[1]:continue
            c=tuple(int(v) for v in im[y,x])
            if c not in dentro:dentro[c]=acende(c,ex)
            if dentro[c]:lu[y,x]=im[y,x]
    if n in RELEVO or n in PECAS:
        O=le_malha(_p);q0+=sum(len(o[3]) for o in O)
        if n in RELEVO:
            for o in O:
                if not ARMAS_(n,o[0]):o[3]+=relevo(o[3],im,RELEVO[n])
        if n in PECAS:
            b=Peca('pecas_'+n);b.n=n
            for o in O:b.osso(o[0],None,(0,0,0)) if o[0]!='raiz' else None
            PECAS[n](b);g,i2=b.fecha();a2=np.asarray(i2);h2,w2=a2.shape[:2];W2=max(W,w2);N=np.zeros((H+h2,W2,4),np.uint8);N[:H,:W]=im;N[H:,:w2]=a2;L2=np.zeros_like(N);L2[:H,:W]=lu
            luz_de([(c.get('mat'),u) for x in g['bones'] for c in x['cubes'] for u in c['uv'].values()],a2,L2,0,H)
            for o in O:
                for q in o[3]:
                    for k in range(0,20,5):q[k+3]*=W/W2;q[k+4]*=H/(H+h2)
            for nm,_,_,_,Q in geo(g):
                d=next(o for o in O if o[0]==nm)
                for q in Q:
                    for k in range(0,20,5):q[k+3]*=w2/W2;q[k+4]=(q[k+4]*h2+H)/(H+h2)
                    d[3].append(q)
            im,lu=N,L2;Image.fromarray(im).save(_t)
        q1+=sum(len(o[3]) for o in O);malha('monstro/'+n,[(o[0],O[o[1]][0] if o[1]>=0 else None,o[2][:3],o[2][3:],o[3]) for o in O])
    if n=='caranguejo':lu[(lu[...,0]>lu[...,2])]=0 # só as pedras azuis dele brilham
    if lu.any():
        png(Image.fromarray(lu),f'textures/entity/brilho/{n}.png');O=le_malha(_p);hh,ww=lu.shape[:2];ac=lu[...,3]>0
        def _tem(q):
            u=[v*ww for v in q[3:20:5]];v=[k*hh for k in q[4:20:5]];x0,y0=int(min(u)+.01),int(min(v)+.01);return ac[y0:max(y0+1,int(math.ceil(max(v)-.01))),x0:max(x0+1,int(math.ceil(max(u)-.01)))].any()
        malha('brilho/'+n,[(o[0],O[o[1]][0] if o[1]>=0 else None,o[2][:3],o[2][3:],[q for q in o[3] if _tem(q)]) for o in O]) # só o que acende é desenhado de novo
print('chefes em relevo:',len(RELEVO),'quads',q0,'->',q1)
