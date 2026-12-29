# 7.0: a arma do tamanho da mão de cada monstro. Roda depois de chefes3d.py, com as armaduras já no lugar; usado por porta.py
# EMPUNHA (porta3d.py) guarda, para cada arma: osso, espada, eixo (x, base, z), escala e as pontas dela.
_MAIOR=dict(arauto=1.32,conde=1.36,guarda_inverno=1.34,guarda_tempestade=1.36,mestre=1.24,soberano=1.16,soberano_2=1.12,guarda_crepusculo=1.22,guarda_podridao=1.22,senhor_brasas=1.16,rei_partido=1.10,ferrugem=1.04,colecionador=1.08,carrasco=1.08) # quanto a lâmina cresce; os comuns, 1,12
_HASTE=('vazio','wither','astral','rustica','carrasco')
def _guarda(e):
    """altura da guarda e do pomo no desenho da arma"""
    return (LISAS.guarda_em(e),2. if e in LISAS.KAT else 3.5)
def _suave(a,b,x):t=np.clip((x-a)/(b-a),0,1);return t*t*(3-2*t)
def _matrizes(O):
    M={}
    def rot(r):
        x,y,z=np.radians(r);cx,sx,cy,sy,cz,sz=np.cos(x),np.sin(x),np.cos(y),np.sin(y),np.cos(z),np.sin(z)
        return np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
    def m(i):
        if i not in M:
            _,pai,f,_=O[i];L=np.eye(4);L[:3,:3]=rot(f[3:]);L[:3,3]=np.array(f[:3])-L[:3,:3]@np.array(f[:3]);M[i]=m(pai)@L if pai>=0 else L
        return M[i]
    return [m(i) for i in range(len(O))]
def _mao(O,i,x,z):
    """de onde a onde o braço (com a armadura) ocupa o eixo da arma, na altura do osso dela"""
    M=_matrizes(O);inv=np.linalg.inv(M[i]);pai=O[i][1];Y=[]
    for j,o in enumerate(O):
        k=j;meu=False
        while k>=0:meu|=k==pai;k=O[k][1]
        if not meu or o[0].startswith(('arma','lamina')) or not o[3]:continue
        T=inv@M[j];p=np.array(o[3])[:,:20].reshape(-1,4,5)[...,:3]@T[:3,:3].T+T[:3,3]
        for t in((0,1,2),(0,2,3)):
            A,B,C=(p[:,c] for c in t);u1,v1=B-A,C-A;D=u1[:,0]*v1[:,2]-u1[:,2]*v1[:,0];ok=np.abs(D)>1e-9;D=np.where(ok,D,1)
            for dx,dz in((0,0),(.7,0),(-.7,0),(0,.7),(0,-.7)):
                px,pz=x+dx+1e-3-A[:,0],z+dz+1e-3-A[:,2];u=(px*v1[:,2]-pz*v1[:,0])/D;v=(u1[:,0]*pz-u1[:,2]*px)/D;d=ok&(u>=0)&(v>=0)&(u+v<=1);Y+=list((A[:,1]+u*u1[:,1]+v*v1[:,1])[d])
    return (min(Y),max(Y)) if Y else None
def _ajusta(n,osso,e,ox,oy,oz,esc,d0,d1,F,B):
    """a função que leva cada ponto da arma ao lugar novo; y cresce para o cabo"""
    e=e.split('+')[0];S=_MAIOR.get(n,1.12);t=.205 if e in LISAS.LONGAS else .2
    if e in _HASTE: # a mão corre pelo cabo comprido: a arma cresce em volta dela e o cabo engrossa
        c=(F+B)/2;R=1.30
        def f(p):
            q=p.copy();dx,dz=p[...,0]-ox,p[...,2]-oz;r=np.hypot(dx,dz);k=1+(R-1)*(1-_suave(.62*esc,1.1*esc,r));q[...,0]=ox+dx*S*k;q[...,2]=oz+dz*S*k;q[...,1]=c+(p[...,1]-c)*S;return q
        return f
    yg,yp=(24-(oy+(v*t+.6-d0)*esc) for v in _guarda(e));frente=F-.35;fundo=B+.7;kg=(fundo-frente)/(yp-yg);R=min(1.9,max(1.25,S*1.2,kg**.8))
    G=S*(1.22 if e in LISAS.KAT and n in _MAIOR else 1.) # a katana dos chefes é mais larga, para não sumir ao lado deles
    def f(p):
        dx,y,dz=p[...,0]-ox,p[...,1],p[...,2]-oz;r=np.hypot(dx,dz)
        lam=np.stack([ox+dx*G,frente+(y-yg)*S,oz+dz*G],-1) # lâmina e guarda
        pun=np.stack([ox+dx*R,np.where(y<yp,frente+(y-yg)*kg,fundo+(y-yp)*R),oz+dz*R],-1) # cabo e pomo
        w=_suave(yg-.25*esc,yg+.45*esc,y)*(1-_suave(.75*esc,1.25*esc,r)*(1-_suave(yp-1.6*esc,yp-.6*esc,y))) # as asas da guarda que descem ficam com ela
        return lam*(1-w[...,None])+pun*w[...,None]
    return f
def _grava(arq,O):malha(arq,[(o[0],O[o[1]][0] if o[1]>=0 else None,o[2][:3],o[2][3:],o[3]) for o in O])
_n=0
for n,_L in EMPUNHA.items():
    O=le_malha(AS+f'malhas/monstro/{n}.bin');_b=AS+f'malhas/brilho/{n}.bin';OB=le_malha(_b) if os.path.exists(_b) else None;nomes=[o[0] for o in O]
    for osso,e,ox,oy,oz,esc,d0,d1,ini,quantos in _L:
        i=nomes.index(osso);so=O[i][3][ini:ini+quantos] # os enfeites soltos das armas antigas saem
        if OB:
            fica={tuple(np.round(q[:20],3)) for q in so}
            for x in OB:
                if x[0]==osso:x[3][:]=[q for q in x[3] if tuple(np.round(q[:20],3)) in fica]
        O[i][3][:]=O[i][3][:ini]+so;m=_mao(O,i,ox,oz) if osso.startswith('arma') else None
        if not m:continue
        f=_ajusta(n,osso,e,ox,oy,oz,esc,d0,d1,*m);_n+=1
        for o in [O[i]]+([x for x in OB if x[0]==osso] if OB else []):
            if not o[3]:continue
            q=np.array(o[3]);p=q[:,:20].reshape(-1,4,5);p[...,:3]=f(p[...,:3]);k=np.cross(p[:,2,:3]-p[:,0,:3],p[:,3,:3]-p[:,1,:3]);c=np.linalg.norm(k,axis=1,keepdims=True);k=np.where(c>1e-9,k/np.maximum(c,1e-9),q[:,20:]);k*=np.where((k*q[:,20:]).sum(1,keepdims=True)<0,-1,1);q[:,:20]=p.reshape(-1,20);q[:,20:]=k;o[3][:]=q.tolist()
    _grava('monstro/'+n,O)
    if OB:_grava('brilho/'+n,OB)
print(_n,'armas do tamanho da mão')
