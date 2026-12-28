# Espadas, fusões e armas em cubos: malha, textura e ícone; usado por porta3d.py
import gzip,random
VX=P+'arte/armas_voxel/'
def compacta(nome,Q,vistos={}):
    """Um osso só, em números inteiros: posição em 1/800 de pixel e textura em 1/8192."""
    p=AS+'malhas/'+nome+'.bin';os.makedirs(os.path.dirname(p),exist_ok=True)
    b=bytearray(struct.pack('>ii',-1,len(Q)))
    for q in Q:
        for k in range(4):b+=struct.pack('>5h',*(round(q[k*5+i]*800) for i in range(3)),round(q[k*5+3]*8192),round(q[k*5+4]*8192))
        b+=struct.pack('>3b',*(round(n*127) for n in q[20:]))
    open(p,'wb').write(b)
def quads(elementos):
    Q=[]
    for e in elementos:
        x0,y0,z0=e['from'];x1,y1,z1=e['to'];r=e.get('rotation');g=lambda p:p
        if r:
            an={'x':0,'y':1,'z':2}[r['axis']];rr=[0,0,0];rr[an]=r['angle'];g=lambda p,rr=rr,o=r['origin']:rot(p,o,rr)
        F={'north':[(x1,y1,z0),(x1,y0,z0),(x0,y0,z0),(x0,y1,z0)],'south':[(x0,y1,z1),(x0,y0,z1),(x1,y0,z1),(x1,y1,z1)],'west':[(x0,y1,z0),(x0,y0,z0),(x0,y0,z1),(x0,y1,z1)],'east':[(x1,y1,z1),(x1,y0,z1),(x1,y0,z0),(x1,y1,z0)],'up':[(x0,y1,z0),(x0,y1,z1),(x1,y1,z1),(x1,y1,z0)],'down':[(x0,y0,z1),(x0,y0,z0),(x1,y0,z0),(x1,y0,z1)]}
        for k,f in e['faces'].items():
            u0,v0,u1,v1=(t/16 for t in f['uv']);Q.append(quad(F[k],[(u0,v0),(u0,v1),(u1,v1),(u1,v0)],g))
    return Q
def girado(im,tam=64,brilhos=0,semente=0,ang=45):
    """Ícone na diagonal, com contorno escuro e pixels inteiros."""
    a=im.convert('RGBA');a=a.crop(a.getbbox());w,h=a.size;d=(w+h)/2**.5 if ang else max(w,h)
    e=min(1,(tam-3)/d) if ang else (tam-2)/max(w,h);px=a.load();o=Image.new('RGBA',(tam,tam));q=o.load();s=2**.5/2 if ang else 1
    for y in range(tam):
        for x in range(tam):
            dx,dy=(x+.5-tam/2)/e,(y+.5-tam/2)/e
            u,v=((dx*s+dy*s),(-dx*s+dy*s)) if ang else (dx,dy)
            u,v=int(math.floor(u+w/2)),int(math.floor(v+h/2))
            if 0<=u<w and 0<=v<h and px[u,v][3]>60:q[x,y]=px[u,v][:3]+(255,)
    c=o.copy().load()
    for y in range(tam):
        for x in range(tam):
            if c[x,y][3]:continue
            viz=[c[x+i,y+j] for i,j in((1,0),(-1,0),(0,1),(0,-1)) if 0<=x+i<tam and 0<=y+j<tam and c[x+i,y+j][3]]
            if viz:q[x,y]=tuple(int(k*.28) for k in min(viz)[:3])+(255,)
    r=random.Random(semente);n=0
    while n<brilhos:
        x,y=r.randrange(3,tam-3),r.randrange(3,tam-3)
        if any(c[x+i,y+j][3] for i in range(-2,3) for j in range(-2,3)):continue
        n+=1
        for i,j in((0,0),(1,0),(-1,0),(0,1),(0,-1)):q[x+i,y+j]=(255,250,215,255) if i==j==0 else (255,226,140,255)
    return o
# ---------- espadas ----------
# esculpidas em ferramentas/forja/modelos.py: um modelo por nível e um por fusão
import sys
sys.path.insert(0,LOC+'forja');sys.dont_write_bytecode=True
import modelos as FORJA
exec(open(LOC+'katanas.py',encoding='utf-8').read())
usou={}
def leve(e,feitas={}):
    """versão com metade das faces, para os monstros que seguram espadas"""
    k='f_'+e.replace('+','_') if '+' in e else e+'_5'
    if k in KATANA:return katana(k)[:2]
    if e not in feitas:a,_,b=e.partition('+');feitas[e]=FORJA.em_escala(.6,lambda:FORJA.no_jogo(FORJA.faz(a,5,b or None,False),'haste' in FORJA.EL[a]))
    return feitas[e]
def frente_espada(e):return katana_frente(e+'_5') if e+'_5' in KATANA else FORJA.desenho(e,5)
for i in esp:
    s=i.split('_');e=s[1];k=int(s[2]) if len(s)>2 else 1;par=s[3] if len(s)>3 else None
    if par=='trindade':par='fogo'
    alvo=f'{e}_{k}' if par is None else f'f_{e}_{par}'
    if alvo not in usou:
        if alvo in KATANA:
            q,pal,_=katana(alvo);compacta('espada/'+alvo,q);png(pal,f'textures/arma/{alvo}.png');usou[alvo]=katana_frente(alvo);png(FORJA.icone(usou[alvo],64,{4:2,5:4}.get(k,0),i),f'textures/item/{i}.png');continue
        n=k if par is None else 5;q,pal=FORJA.no_jogo(FORJA.faz(e,n,par),e in('vazio','wither','astral'))
        compacta('espada/'+alvo,q);png(pal,f'textures/arma/{alvo}.png');usou[alvo]=FORJA.desenho(e,n,par)
    png(FORJA.icone(usou[alvo],64,{4:2,5:4}.get(k,0),i),f'textures/item/{i}.png')
print(len(usou),'modelos de espada')
# ---------- armas reconstruídas em cubos ----------
def malha_voxel(t,esc,cx,cy,back=0):
    """Alturas simétricas (ou costas retas) viram quadriláteros; a textura tem a frente e, ao lado, as costas."""
    H,W=t.shape;Q=[];X=lambda i:(i-cx)*esc;Y=lambda j:(j-cy)*esc;Z=lambda v:v*.25*esc
    fundo=lambda a:-back if back else -int(a);TW=W*2;U=lambda i:i/TW;V=lambda j:(H-j)/H
    feito=np.zeros_like(t,bool);id_=lambda p:p
    for j in range(H):
        for i in range(W):
            if not t[j,i] or feito[j,i]:continue
            a=t[j,i];i1=i
            while i1+1<W and t[j,i1+1]==a and not feito[j,i1+1]:i1+=1
            j1=j
            while j1+1<H and (t[j1+1,i:i1+1]==a).all() and not feito[j1+1,i:i1+1].any():j1+=1
            feito[j:j1+1,i:i1+1]=1;x0,x1,y0,y1,z,b=X(i),X(i1+1),Y(j),Y(j1+1),Z(int(a)),Z(fundo(a))
            uv=[(U(i),V(j1+1)),(U(i),V(j)),(U(i1+1),V(j)),(U(i1+1),V(j1+1))]
            Q.append(quad([(x0,y1,z),(x0,y0,z),(x1,y0,z),(x1,y1,z)],uv,id_))
            uv=[(U(W+i1+1),V(j1+1)),(U(W+i1+1),V(j)),(U(W+i),V(j)),(U(W+i),V(j1+1))]
            Q.append(quad([(x1,y1,b),(x1,y0,b),(x0,y0,b),(x0,y1,b)],uv,id_))
    def lado(cel,viz,pts):
        """Junta colunas seguidas com as mesmas alturas."""
        k=0
        while k<len(cel):
            j,i=cel[k];a=int(t[j,i]);b=int(viz[k])
            if not a or b>=a:k+=1;continue
            f=k
            while f+1<len(cel) and int(t[cel[f+1]])==a and int(viz[f+1])==b:f+=1
            faixas=[(fundo(a),a)] if not b else [(b,a)] if back else [(b,a),(-a,-b)]
            for z0,z1 in faixas:pts(k,f,Z(z0),Z(z1))
            k=f+1
    for i in range(W):
        cel=[(j,i) for j in range(H)];u=(i+.5)/TW
        lado(cel,[t[j,i+1] if i+1<W else 0 for j in range(H)],lambda a,b,z0,z1:Q.append(quad([(X(i+1),Y(b+1),z1),(X(i+1),Y(a),z1),(X(i+1),Y(a),z0),(X(i+1),Y(b+1),z0)],[(u,V(b+1)),(u,V(a)),(u,V(a)),(u,V(b+1))],id_)))
        lado(cel,[t[j,i-1] if i else 0 for j in range(H)],lambda a,b,z0,z1:Q.append(quad([(X(i),Y(b+1),z0),(X(i),Y(a),z0),(X(i),Y(a),z1),(X(i),Y(b+1),z1)],[(u,V(b+1)),(u,V(a)),(u,V(a)),(u,V(b+1))],id_)))
    for j in range(H):
        cel=[(j,i) for i in range(W)];v=(H-j-.5)/H
        lado(cel,[t[j+1,i] if j+1<H else 0 for i in range(W)],lambda a,b,z0,z1:Q.append(quad([(X(a),Y(j+1),z0),(X(a),Y(j+1),z1),(X(b+1),Y(j+1),z1),(X(b+1),Y(j+1),z0)],[(U(a+.01),v),(U(a+.01),v),(U(b+.99),v),(U(b+.99),v)],id_)))
        lado(cel,[t[j-1,i] if j else 0 for i in range(W)],lambda a,b,z0,z1:Q.append(quad([(X(a),Y(j),z1),(X(a),Y(j),z0),(X(b+1),Y(j),z0),(X(b+1),Y(j),z1)],[(U(a+.01),v),(U(a+.01),v),(U(b+.99),v),(U(b+.99),v)],id_)))
    return Q
def arma_voxel(tipo,e,n):
    d=np.load(VX+f'{tipo}_{e}_{n}.npz');t,c=d['t'].astype(int),d['c']
    ys,xs=np.nonzero(t);t=t[ys.min():ys.max()+1,xs.min():xs.max()+1];c=c[ys.min():ys.max()+1,xs.min():xs.max()+1]
    H,W=t.shape;im=np.zeros((H,W,4),np.uint8);im[...,:3]=c[::-1];im[...,3]=(t[::-1]>0)*255
    return t,im,H,W
ESC=dict(adaga=.29,martelo=.3,cajado=.33,arco=.27,escudo=.3)
CORDA={}
VOX=[(q,e,n) for q in ESC for e in NOVO for n in(1,2)]
for q,e,n in VOX:
    t,im,H,W=arma_voxel(q,e,n);es=ESC[q]
    ic=Image.fromarray(im);i=f'{q}_{e}'+('_2' if n==2 else '')
    # o cabo da mão fica no mesmo lugar do cabo das espadas
    col=np.flatnonzero((t>0)[:max(3,H//6)].any(0));meio=(col.min()+col.max()+1)/2
    if q=='escudo':Q=malha_voxel(t,es,W/2,H/2,6)
    elif q=='arco':
        xc=json.load(open(VX+'cordas.json'))[f'{e}_{n}'];CORDA[i]=[round((xc['x']-xc['m'])*es,2),round((xc['a']-H/2)*es,2),round((xc['b']-H/2)*es,2),xc['cor']];Q=malha_voxel(t,es,xc['m'],H/2)
        # no ícone a corda aparece reta
        for y in range(int(H-xc['b']),int(H-xc['a'])):
            xx=int(xc['x'])
            if xx<W and not im[y,xx,3]:im[y,xx]=[int(xc['cor'][z:z+2],16) for z in(1,3,5)]+[255]
        if int(xc['x'])>=W:
            novo=np.zeros((H,int(xc['x'])+1,4),np.uint8);novo[:,:W]=im;novo[int(H-xc['b']):int(H-xc['a']),int(xc['x'])]=[int(xc['cor'][z:z+2],16) for z in(1,3,5)]+[255];im=novo
        ic=Image.fromarray(im[:,::-1]) if 0 else Image.fromarray(im)
    else:Q=malha_voxel(t,es,meio,{'adaga':8,'martelo':14,'cajado':22}[q]);Q=[[v+(8 if k%5==0 and k<20 else 2.2 if k%5==1 and k<20 else 8 if k%5==2 and k<20 else 0) for k,v in enumerate(z)] for z in Q]
    costas=im.copy();
    if q=='escudo':
        g=(costas[...,:3].astype(float).mean(-1,keepdims=True)*.18+np.array([52,36,24]));costas[...,:3]=g.clip(0,255)
    fr=Image.fromarray(im[:,:W]);tx=Image.new('RGBA',(W*2,H));tx.paste(fr,(0,0));tx.paste(Image.fromarray(costas[:,:W]),(W,0))
    compacta(f'arma/{i}',Q);png(tx,f'textures/arma/{i}.png')
    png(girado(ic,64,0,i,0 if q=='escudo' else 45),f'textures/item/{i}.png')
json.dump(CORDA,open(AS+'cordas.json','w'),separators=(',',':'))
print(len(VOX),'armas em cubos')
EM_CUBOS={f'{q}_{e}'+('_2' if n==2 else '') for q,e,n in VOX}
