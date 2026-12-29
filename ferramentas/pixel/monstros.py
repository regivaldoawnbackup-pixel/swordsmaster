# 6.8: troca a espada embutida na mão de cada monstro pela nova. Rode uma vez sobre as malhas da 6.7: python3 ferramentas/pixel/monstros.py
import subprocess,io
from gera import *
RAIZ=os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../');REL='src/main/resources/assets/swordmasters/';BASE='8c4f7915' # a 6.7.0
antigo=lambda f:subprocess.run(['git','-C',RAIZ,'show',f'{BASE}:{REL}{f}'],capture_output=True).stdout
def le(b):
    k=struct.unpack('>i',b[:4])[0];p=4;L=[]
    for _ in range(k):
        l=struct.unpack('>h',b[p:p+2])[0];c=b[p:p+2+l+26];nm=b[p+2:p+2+l].decode();p+=2+l+26;q=struct.unpack('>i',b[p:p+4])[0];p+=4;L.append([nm,c,[list(struct.unpack('>23f',b[p+i*92:p+i*92+92])) for i in range(q)]]);p+=q*92
    return L
def escreve(f,L):
    b=struct.pack('>i',len(L))
    for _,c,Q in L:b+=c+struct.pack('>i',len(Q))+b''.join(struct.pack('>23f',*q) for q in Q)
    open(f,'wb').write(b)
QUEM=dict(arauto='luz+astral',armadura_vazia='sombra+luz',cavaleiro_estelar='astral',cavaleiro_fogo='fogo',cavaleiro_gelo='gelo',cavaleiro_veneno='veneno',colecionador='terra',conde='sangue',enferrujado='terra+fogo',espectro='vazio',farao='luz+agua',ferrugem='terra+fogo',gargula='terra+fogo',guarda_crepusculo='vazio+sombra',guarda_inverno='gelo',guarda_podridao='vazio+terra',guarda_tempestade='raio',guarda_vila='agua+luz',mestre='caos',necromante='vazio+veneno',reflexo='gelo+agua',rei_partido='*lamina_partida',samurai='sangue',senhor_brasas='dragao+fogo',soberano='vazio',soberano_2='supremo',soldado='sombra')
OUTRO=dict(lamina0='fogo',lamina1='vento',lamina2='sangue',arma_e='vazio')
def nova(e,_f={}):
    if e not in _f:
        if e[0]=='*':p=reliquia3(e[1:])
        else:a,_,b=e.partition('+');p=espada3(a,5,b or None)
        _f[e]=p.pronto(lambda s,u,z:((s+u)*PX,(s-u)*PX,z*PX*2**.5))
    return _f[e]
def encaixa(Q,ref,olha):
    """mesma altura, mesmo punho e mesmo lado do fio da espada antiga"""
    V=np.array(ref)[:,:20].reshape(-1,5);y0,y1=V[:,1].min(),V[:,1].max();ox=(V[:,0].min()+V[:,0].max())/2;c=V[V[:,1]>y1-(y1-y0)*.16];oz=(c[:,2].min()+c[:,2].max())/2
    N=np.array(Q);r=.5**.5;W=N[:,:20].reshape(-1,4,5);D=(W[...,0]+W[...,1])*r;d0,d1=D.min(),D.max();e=(y1-y0)/(d1-d0);o=W.copy();o[...,0]=ox+W[...,2]*e;o[...,1]=y1-(D-d0)*e;o[...,2]=oz-(W[...,0]-W[...,1])*r*e*olha
    n=N[:,20:];return o,np.stack([n[:,2],-(n[:,0]+n[:,1])*r,-(n[:,0]-n[:,1])*r*olha],-1)
def monstro(n,e):
    O=le(antigo(f'malhas/monstro/{n}.bin'));im=Image.open(io.BytesIO(antigo(f'textures/entity/{n}.png'))).convert('RGBA');bb=antigo(f'malhas/brilho/{n}.bin');B=le(bb) if bb else None;lu=Image.open(io.BytesIO(antigo(f'textures/entity/brilho/{n}.png'))).convert('RGBA') if B else None
    B=B or [[a,c,[]] for a,c,_ in O]
    alvo=[o for o in O if o[2] and (o[0].startswith('arma') or o[0].startswith('lamina'))];tipos=[OUTRO.get(o[0],e) for o in alvo];us=list(dict.fromkeys(tipos));W,H=im.size;larg=sum(nova(t)[1].width for t in us);W2=max(W,larg);H2=H+max(nova(t)[1].height for t in us)
    T,Lz=Image.new('RGBA',(W2,H2)),Image.new('RGBA',(W2,H2));T.paste(im);x=0;px={}
    if lu:Lz.paste(lu)
    for t in us:
        a=nova(t)[1];T.paste(a,(x,H));Lz.paste(a,(x,H));px[t]=x;x+=a.width # só as faces acesas são desenhadas na camada de brilho
    for L in(O,B or []):
        for o in L:
            for q in o[2]:
                for k in range(0,20,5):q[k+3]*=W/W2;q[k+4]*=H/H2
    for o,t in zip(alvo,tipos):
        Q,p=nova(t);g,nn=encaixa(Q,o[2],-1 if t.startswith('vazio') else 1);nv=[];ac=[]
        for a,m in zip(g,nn):
            on=a[0,3]>=1.99;a=a.copy();a[:,3]-=2*on;a[:,3]=(a[:,3]*p.width+px[t])/W2;a[:,4]=(a[:,4]*p.height+H)/H2;q=list(map(float,a.reshape(-1)))+list(map(float,m));nv.append(q);on and ac.append(q)
        o[2]=nv
        if B:next(b for b in B if b[0]==o[0])[2]=ac
    escreve(AS+f'malhas/monstro/{n}.bin',O);T.save(AS+f'textures/entity/{n}.png',optimize=True)
    if B:escreve(AS+f'malhas/brilho/{n}.bin',B);Lz.save(AS+f'textures/entity/brilho/{n}.png',optimize=True)
if __name__=='__main__':
    for n,e in QUEM.items():monstro(n,e)
    print(len(QUEM),'monstros com as espadas novas')
