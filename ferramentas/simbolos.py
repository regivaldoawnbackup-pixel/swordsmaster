# Ícones das habilidades: pixel art 16x16 no estilo dos itens do jogo, um desenho para cada nome. Usado por porta.py
import numpy as _n
from PIL import Image as _I
#            contorno escuro  médio  claro  brilho
RP=dict(fogo='3c0c04 b8300c f0701a ffb03a fff0a0',gelo='163c60 3a88c8 78c0f4 bce8ff ffffff',raio='4a2c04 c88410 f8c820 ffec78 fffde0',agua='0a2054 1c58c0 3090f4 84ccff eafaff',
 sangue='2c0206 80101c cc2438 f45c64 ffc8c4',sombra='10061e 34185c 6434a4 a070ec e8d0ff',luz='5c3c08 c8901c f8cc48 ffee9c ffffff',veneno='12300a 2e7c18 5cc428 a4f050 f0ffc0',
 aco='22262e 6c7484 a4aebc d8e0e8 ffffff',ouro='4c2c04 b07414 eaac28 ffdc5c fff6c0',madeira='24140a 5a3818 86582a b0804a dcb07c',osso='38322a 948a74 cfc6ac f0ead8 ffffff',pedra='24242a 5a5c64 84868e aeb0b8 dcdee4',
 vazio='02201e 0c5c58 14988e 4ce0d0 d8fffa',astral='1c1450 4c40b8 8478f4 c0b8ff ffffff',carvao='0c0a0c 262228 423c44 645c66 98909a',couro='2a160c 6c3c1c 9c5c2c c88848 eabc84',lua='34343c 8c8c98 c4c4d0 ececf4 ffffff',
 carne='341008 8c3820 c86440 ec9c70 ffd8b8',verde='0c3010 1e7430 38b050 80e88c e0ffe0',noite='04040c 10102a 201c4c 3a3480 7c74d0',rosa='44102c a03c70 e070a8 ffacd0 ffe8f4',roxo='1e0a34 5c2494 9844dc cc90ff f4e4ff')
RP={k:[tuple(int(c[i:i+2],16) for i in(0,2,4)) for c in v.split()] for k,v in RP.items()}
# letras: d escuro, m médio, l claro, w brilho; maiúsculas usam a segunda cor; k contorno
DS=dict(
chama=['...l...','..ll...','..lml..','.lmmll.','lmmwmml','lmwwwml','dmwwwmd','.dmwmd.','..ddd..'],
gota=['..l..','..l..','.lml.','.lmm.','lwmmd','lmmmd','.ddd.'],
caveira=['.lwwwl.','lwwwwwl','wwwwwwm','wkkwkkm','wkkwkkm','lwwkwwm','.lwwwm.','.wkwkm.','.m.m.m.'],
coracao=['.lm.mm.','lwmmmmm','lmmmmmd','lmmmmmd','.mmmmd.','..mmd..','...d...'],
escudo=['llllmmm','lwlmmmd','lwlmmmd','lwlmmmd','llmmmmd','lmmmmmd','.mmmmd.','..mmd..','...d...'],
estrela=['...w...','...w...','..lwl..','wwwwwww','..lwl..','...l...','...l...'],
estrelinha=['..l..','..w..','lwwwl','..w..','..l..'],
floco=['....w....','.w..l..w.','..l.w.l..','...lwl...','wlwwwwwlw','...lwl...','..l.w.l..','.w..l..w.','....w....'],
raio_=['...lww.','..lwl..','.lwl...','lwwwwm.','..lwm..','..lm...','.lm....','.m.....'],
olho=['..mmmmm..','.mwwkwwm.','mwwkkkwwm','.mwwkwwm.','..mmmmm..'],
bota=['.lmm...','.lmm...','.lmm...','.LLM...','.lmmm..','lmmmmm.','lmmmmmd','DDDDDDD'],
asa=['.........lw','.......llwl','.....llwwlm','...llwwllm.','..lwwllwlm.','.lwllwwlm..','lwllwllm...','.mlwlmm....','..mlmm.....','...mm......'],cacto=['....lm....','l...wm..l.','lm..lm..lm','lm.wlmm.lm','lmmlmm..lm','.mmmlmmmmm','...wlmmm..','...lmm....','..wlmm....','...lmmw...','...lmm....'],nevoa=['..lwl...........','.l...lwl...lwl..','m.......lwl...l.','................','....lwwl........','..ll....lwwl..l.','.m..........ll..'],
chifre=['.......wl','......lwm','.....lwm.','LM.llwm..','LMlwwm...','.LMmm....','..LM.....'],
calice=['LlllllM','LwllllM','LLlllMM','.LLMMD.','..LMD..','...M...','...M...','..LMD..','.LLMMD.'],
punho=['.lmlml.','lmlmlmd','lmlmlmd','lmmmmmd','llmmmmd','.mmmmd.','.LMMD..','.LMMD..'],
mao=['..l.l...','l.l.l.l.','l.l.l.l.','lmlmlml.','lmmmmmm.','mmmmmmml','.mmmmmm.','..mmmd..','..LMD...'],
elmo=['...lwwm...','..lwllmm..','.lwllmmmd.','.lwlmmmmd.','.lkkkkkkd.','.lkWkkWkd.','.lmmkkmmd.','.lmlkkmmd.','..mlkkmd..','...mkkd...'],
lobo=['.l.....l.','.ll...ll.','.lmlllml.','lmmmmmmml','lkwmmmwkl','lmmmmmmmd','.mmlwlmd.','..mwkwm..','...mmm...'],
uivo=['......ll.','.....lwm.','...llwmm.','..lwkmmd.','.llmmmm..','ll.mmmmm.','..lmmmmm.','..lmmmmmd','.lmmmmmmd'],
pata=['..l..l..','.lm..lm.','l.....l.','lm.ll.lm','..lmmm..','.lmmmmd.','.mmmmmd.','..m..d..'],
nuvem=['....lww....','..llwwwll..','.lwwwwwwwl.','lwwwwwwwwwl','mllllllllmm','.mmmmmmmmm.'],
martelo=['lwwlllllmm', 'lwllllmmmd', 'lllllmmmmd', 'lmmmmmmmdd', '....LM....', '....LM....', '....LM....', '....LM....', '....LM....', '....DD....'],
foice=['...lwwwl..','..lwllllw.','.lwm..LMlw','lwm..LM..l','lm..LM....','m..LM.....','..LM......','.LM.......','LM........'],
relogio=['..LMMMD..','.LwwwwwD.','LwwwkwwwD','MwwwkwwwD','MwwwkkkwD','MwwwwwwwD','DwwwwwwwD','.DwwwwwD.','..DDDDD..'],
ampulheta=['LMMMMMD','.lw.wl.','.lmmml.','..lml..','...m...','..lwl..','.lwmwl.','.lmmml.','LMMMMMD'],
torre=['l.lm.md','llllmmd','.lmmmd.','.lkmmd.','.lmmmd.','.lmmkd.','.lmmmd.','llkkmmd','lmkkmmd'],
tornado=['lwwwwwwwwl','.mllllllm.','..lwwwwl..','..mllllm..','...lwwl...','...mllm...','....wl....','....lm....','...lm.....','...m......'],
cristal=['...w...','..lwl..','..lwm..','..lwm.w','w.lmm.l','lmlmmlm','lmlmmlm','dmdmddm'],
espinho=['...w......','...l..w...','..lm..l.w.','w.lm.lm.l.','l.lmmlm.lm','lmlmmlmmlm','dmdmmdmmdm'],
peito=['ll...md','lwl.mmd','llllmmd','.lwmmd.','.lmmmd.','.lmmmd.','.lmmmd.','.mmmdd.'],
presa=['mmmmmmmmm','dwwdddwwd','dwwd.dwwd','.wl...wl.','.w.....w.'],
livro=['.lllll.','lmmmmmW','lmLLmmW','lmLLmmW','lmmmmmW','lmmmmmW','dWWWWWW','.dddddd'],
frasco=['..LLL..','...L...','..w.w..','.w...w.','wllmmmw','wlmmmmw','wmmmmdw','.wwwww.'],
coroa=['l..l..l','lm.lm.l','lmlwlml','lwlllmm','LMmLmLM','ddddddd'],
bandeira=['MD.......','Mlwwlmmm.','Mwwllmmmd','Mwlllmmmd','Mllmmmmd.','Mlmmm.md.','M........','M........','M........','D........'],
corrente=['.lwl......','l..ml.....','l...lwl...','m..l..ml..','.ml...l.wl','...m..m..l','....ml...l','......m..m','.......ml.'],
cerebro=['..lwl.lm..','.lmmdlwmm.','lwlmdmlmmd','lmmmdmmmmd','.mdmdmmdm.','.mmmdmmmd.','...ddddL..','......LM..'],
inseto=['w.......w.', 'ww.kkk.ww.', 'lww.m.wwl.', '.lwkmkwl..', 'k.kmmmk.k.', '.kkwmwkk..', 'k.kmmmk.k.', '.kkmmmkk..', 'k..kmk..k.'],
machado=['..LM.lm...', '..LMlwlmm.', '.lLMwwllmm', 'lwLMwlllmm', 'lwLMwlllmm', '.lLMwwllmm', '..LMlwlmm.', '..LM.lm...', '..LM......', '..LM......', '..LM......', '..DD......'],
moeda=['..LLLM..','.LwLLLM.','LwLMMLMD','LLMwwMMD','LLMwwMMD','LLLMMMMD','.LMMMMD.','..MDDD..'],
fenix=['..l.l......', '.lwlwl.....', '..lwwwl....', '.lwwwwwl...', 'LLwkwwwml..', 'LMMwwwmmm..', '.DMwwmmmm..', '..lwwmmmm..', '.lwwmmmmm..', 'lwwmmmmd...'],
raiz=['l.......l','.l..l..l.','.lm.l.lm.','..lmlml..','...lmm...','..lmmm...','.lm.lml..','lm..l.lm.','m..lm..lm'],
osso=['.ll......','lwwl.....','.lwwl....','..lwwl...','...lwwl..','....lwwl.','.....lwwl','......ll.'],
vulcao=['....lwl....','...lwlwl...','....LML....','...lLWMm...','..llLMmmd..','.lllmLmmdd.','lllmmLMmddd','llmmmmmdddd'],
templo=['.....w.....','...lllmm...','.lllllmmmm.','lwwwwwwwwwm','.lm.lm.lm..','.lm.lm.lm..','.lm.lm.lm..','lllllmmmmmd'],
cubo=['..lwwwwl..','.lwwwwwll.','lllllllmmd','lw..m..mmd','l..mmm.mmd','l...m..mmd','l..mmm.mmd','ll.m.m.mdd','.mmmmmmdd.'],
capuz=['...lmm...','..lmmmm..','.lmdddmm.','lmdkkkdmm','lmkWkWkmd','lmkkkkkmd','.lmkkkmd.','lmmmkmmmd','lmmmmmmmd'],
montanha=['.....w.....','....www....','...wwlwm...','..lwlllmm..','.llwllmmmd.','.lllmlmmmd.','llllmmmmddd'],
)
class Ic:
    def __init__(s):s.a=_n.zeros((16,16,4),_n.uint8);s.k=[]
    def px(s,x,y,c):
        x,y=int(round(x)),int(round(y))
        if 0<=x<16 and 0<=y<16:s.a[y,x]=(*c,255)
    def _cont(s,m,cor):
        """contorno escuro em volta da peça, sem apagar o que ela mesma pinta"""
        for y in range(16):
            for x in range(16):
                if m[y,x]:
                    for i,j in((1,0),(-1,0),(0,1),(0,-1)):
                        a,b=x+i,y+j
                        if 0<=a<16 and 0<=b<16 and not m[b,a]:s.a[b,a]=(*cor,255)
    def s(s,n,x,y,r,r2=None,fx=False,fy=False,cont=True,giro=0):
        g=[list(l) for l in DS[n]];h=max(map(len,g));g=[l+['.']*(h-len(l)) for l in g]
        if fx:g=[l[::-1] for l in g]
        if fy:g=g[::-1]
        for _ in range(giro):g=[list(l) for l in zip(*g[::-1])]
        A,B=RP[r],RP[r2 or r];T={'k':A[0],'d':A[1],'m':A[2],'l':A[3],'w':A[4],'K':B[0],'D':B[1],'M':B[2],'L':B[3],'W':B[4]};m=_n.zeros((16,16),bool);P=[]
        for j,l in enumerate(g):
            for i,c in enumerate(l):
                if c!='.' and 0<=x+i<16 and 0<=y+j<16:P.append((x+i,y+j,T[c]));m[y+j,x+i]=True
        if cont:s._cont(m,A[0])
        for a,b,c in P:s.a[b,a]=(*c,255)
        return s
    def l(s,x0,y0,x1,y1,r,t=3,cont=False,fim=None):
        """risco de um pixel; t escolhe o tom, fim escurece até outro tom"""
        n=int(max(abs(x1-x0),abs(y1-y0)))or 1;m=_n.zeros((16,16),bool);P=[]
        for i in range(n+1):
            x,y=int(round(x0+(x1-x0)*i/n)),int(round(y0+(y1-y0)*i/n));q=t if fim is None else round(t+(fim-t)*i/n)
            if 0<=x<16 and 0<=y<16:P.append((x,y,RP[r][q]));m[y,x]=True
        if cont:s._cont(m,RP[r][0])
        for a,b,c in P:s.a[b,a]=(*c,255)
        return s
    def disco(s,cx,cy,ra,r,cont=True,furo=0,arco=None):
        """bola com luz em cima à esquerda, ou anel; arco=(de, até) em graus"""
        m=_n.zeros((16,16),bool);P=[]
        for y in range(16):
            for x in range(16):
                dx,dy=x-cx,y-cy;d=(dx*dx+dy*dy)**.5
                if d>ra+.25 or d<furo:continue
                if arco:
                    g=_n.degrees(_n.arctan2(-dy,dx))%360
                    if not((arco[0]<=g<=arco[1]) if arco[0]<=arco[1] else (g>=arco[0] or g<=arco[1])):continue
                b=(-dx-dy)/max(1,ra);t=4 if b>.95 and not furo else 3 if b>.3 else 2 if b>-.65 else 1;P.append((x,y,RP[r][t]));m[y,x]=True
        if cont:s._cont(m,RP[r][0])
        for a,b,c in P:s.a[b,a]=(*c,255)
        return s
    def esp(s,x,y,n,r,g='ouro',c='madeira',fx=1,fy=-1,cabo=2):
        """espada na diagonal; x,y é o centro da guarda e a lâmina vai para fx,fy"""
        A,G,C=RP[r],RP[g],RP[c];m=_n.zeros((16,16),bool);P=[]
        def q(a,b,k):
            a,b=x+a*fx,y+b*fy
            if 0<=a<16 and 0<=b<16:P.append((a,b,k));m[b,a]=True
        for i in range(1,cabo+1):q(-i,-i,C[3 if i%2 else 2])
        q(-cabo-1,-cabo-1,G[2])
        for i in range(1,n+1):
            q(i,i,A[4 if i%3==1 else 3])
            if i<n:q(i,i+1,A[3]);q(i+1,i,A[1 if i%3==2 else 2])
        for j in(-2,-1,0,1,2):
            q(j,-j,G[3 if j<0 else 2])
        q(0,0,G[4]);s._cont(m,A[0])
        for a,b,k in P:s.a[b,a]=(*k,255)
        return s
    def espv(s,x,y,n,r,g='ouro',cima=True,larga=False,cabo=2,cont=True):
        """espada em pé: x é o meio, y a guarda"""
        A,G,C=RP[r],RP[g],RP['madeira'];m=_n.zeros((16,16),bool);P=[];f=-1 if cima else 1
        def q(a,b,k):
            if 0<=a<16 and 0<=b<16:P.append((a,b,k));m[b,a]=True
        for i in range(1,n+1):
            q(x,y+f*i,A[4 if i<n else 3])
            if i<n:q(x-1,y+f*i,A[3]) if larga else None;q(x+1,y+f*i,A[1 if larga else 2])
        for i in range(1,cabo+1):q(x,y-f*i,C[3 if i<cabo else 2])
        for j in range(-2 if larga else -1,4 if larga else 3):q(x+j,y,G[3 if j<1 else 2])
        if cont:s._cont(m,A[0])
        for a,b,k in P:s.a[b,a]=(*k,255)
        return s
    def pt(s,r,*l,t=4):
        for x,y in l:s.px(x,y,RP[r][t])
        return s
SB={}
def ic(*n):
    def d(f):
        for k in n:
            i=Ic();f(i,k);SB[k]=i.a
        return f
    return d
def cada(**k):
    for n,f in k.items():i=Ic();f(i);SB[n]=i.a

E3=lambda i,*p,r='aco',n=5:[i.esp(x,y,n,r,fx=fx,fy=fy,cabo=1) for x,y,fx,fy in p]
def rasga(i,r,*c):
    """cortes: riscos inclinados com ponta fina e miolo claro"""
    for x0,y0,x1,y1 in c:
        i.l(x0+1,y0,x1+1,y1,r,1);i.l(x0,y0+1,x1,y1+1,r,2);i.l(x0,y0,x1,y1,r,4,fim=3)
def faisca_(i,r,*l):
    for x,y in l:i.s('estrelinha',x-2,y-2,r,cont=False)
def fissura(i,y=13,r='pedra'):
    i.l(0,y,15,y,r,2);i.l(0,y+1,15,y+1,r,1);i.l(0,y+2,15,y+2,r,1) if y<14 else None
    for x,a,b in((2,0,1),(3,1,0),(6,0,1),(7,1,1),(9,0,0),(10,1,1),(13,0,1),(12,1,0)):i.px(x,y+a,RP['carvao'][0]);i.px(x+b,y+1,RP['carvao'][0])
def vento_(i,r,*l):
    for x0,y,x1 in l:i.l(x0,y,x1,y,r,2,fim=4)
def sobe(i,x,y,r):i.s('gota',x,y,r) if 0 else [i.l(x+2,y,x+2,y+5,r,3,cont=True),i.pt(r,(x+1,y+1),(x+3,y+1),(x,y+2),(x+4,y+2),(x+2,y))]
def meteoro(i,cx,cy,ra,r='fogo'):
    for a,b,t in((-2,0,1),(0,2,1),(-1,0,2),(0,1,2),(0,0,3),(1,1,3),(0,-1,3) if ra>2 else (0,0,3)):
        n=int(ra*2.4)+3;i.l(cx+a+1,cy+b-1,cx+a+n-abs(a)-abs(b),cy+b-n+abs(a)+abs(b),r,t+1 if a==b==0 else t,fim=max(1,t-1))
        i.l(cx+a+2,cy+b-1,cx+a+n-abs(a)-abs(b),cy+b-n+1+abs(a)+abs(b),r,t,fim=1)
    i.disco(cx,cy,ra,'pedra');i.pt(r,(cx-1,cy+1),(cx,cy+ra-1),(cx+1,cy),t=3);i.pt(r,(cx-ra+1,cy),t=4)
def corrente_(i,r,x=3,y=3):i.s('corrente',x,y,r)
def seta(i,x,y,r):
    i.l(x,y-3,x,y+2,r,3,cont=True);i.l(x-2,y-1,x,y-3,r,4,cont=True);i.l(x+2,y-1,x,y-3,r,3,cont=True);i.l(x,y-3,x,y+2,r,3)
def paralela(i,x,y,n,r):
    """lâmina solta apontando para a direita, com rastro"""
    A=RP[r];i.l(x,y,x+n,y,r,4,cont=True);i.l(x,y+1,x+n-1,y+1,r,2,cont=True);i.l(x,y,x+n,y,r,4);i.px(x,y-1,RP['ouro'][3]);i.px(x,y+2,RP['ouro'][2]);i.l(x-4,y,x-2,y,r,1,fim=2)
cada(
# ---------- Guerreiro ----------
hc_guerreiro_0=lambda i:(i.disco(7.5,7.5,7,'fogo',False,6,(20,200)),i.disco(7.5,7.5,7,'fogo',False,6,(230,330)),i.esp(5,10,7,'aco'),i.pt('fogo',(15,5),(0,9),t=3)),
hc_guerreiro_1=lambda i:(fissura(i,12),i.s('bota',4,2,'aco','couro'),i.pt('fogo',(2,10),(13,10),(1,8),(14,8),t=3),i.pt('raio',(3,11),(12,11))),
hc_guerreiro_2=lambda i:(i.s('chifre',1,6,'osso','ouro'),i.disco(8,8,4,'fogo',False,3.3,(10,80)),i.disco(8,8,6.4,'fogo',False,5.6,(10,80)),),
hc_guerreiro_3=lambda i:([i.l(7+a,8+b,7+a*2.1,8+b*2.1,'luz',2,fim=1) for a,b in((4,-3),(-4,-3),(4,1),(-4,1),(3,3),(-3,3))],i.espv(7,11,10,'luz',larga=True)),
hc_guerreiro_4=lambda i:(i.s('tornado',3,4,'lua'),i.disco(7.5,6,7.2,'fogo',False,6.4,(190,280)),i.disco(7.5,6,7.2,'fogo',False,6.4,(20,80)),i.l(0,12,4,8,'aco',4,cont=True),i.l(11,13,15,9,'aco',4,cont=True),i.l(1,4,3,2,'aco',4,cont=True),i.px(0,13,RP['ouro'][3]),i.px(11,14,RP['ouro'][3]),i.px(0,5,RP['ouro'][3])),
hc_guerreiro_5=lambda i:(rasga(i,'gelo',(13,1,2,12)),i.l(1,1,13,13,'fogo',1),i.l(3,1,14,12,'fogo',2),i.l(2,1,14,13,'fogo',4,fim=3),i.pt('luz',(7,7),(8,7),(7,6),(8,6))),
pa_guerreiro_0=lambda i:(i.s('chama',1,5,'fogo'),i.l(11,4,11,12,'sangue',3,cont=True),i.l(8,6,11,3,'sangue',4,cont=True),i.l(14,6,11,3,'sangue',3,cont=True),i.l(11,3,11,12,'sangue',4),i.l(12,5,12,12,'sangue',2)),
pa_guerreiro_1=lambda i:(i.s('coracao',4,3,'carvao'),i.l(5,8,9,8,'sangue',2),i.l(6,9,8,9,'sangue',2),i.px(7,10,RP['sangue'][3]),i.l(7,3,6,6,'carvao',0),i.l(6,6,8,8,'carvao',0),i.pt('sangue',(2,13),(12,13),(2,1),(12,1),t=3)),
pa_guerreiro_2=lambda i:(i.s('bandeira',4,1,'sangue','ouro'),i.l(1,14,14,14,'pedra',2,cont=True)),
pa_guerreiro_3=lambda i:(i.esp(11,10,7,'fogo',fx=-1),i.esp(4,10,7,'aco')),
# ---------- Assassino ----------
hc_assassino_0=lambda i:(vento_(i,'sombra',(0,4,5),(1,8,5),(0,12,4)),i.s('bota',7,3,'sombra','roxo'),i.pt('sombra',(4,6),(5,10),t=3)),
hc_assassino_1=lambda i:i.s('capuz',3,3,'noite','sangue'),
hc_assassino_2=lambda i:(i.esp(3,12,4,'sombra',cabo=1),i.esp(12,12,4,'sombra',fx=-1,cabo=1),i.espv(7,8,6,'aco',cabo=1),i.pt('roxo',(1,5),(14,5),t=3)),
hc_assassino_3=lambda i:rasga(i,'sangue',(12,0,1,11),(14,4,5,13),(2,2,13,13),(0,7,8,15)),
hc_assassino_4=lambda i:(i.disco(7.5,7.5,7,'sombra',False,6.2,(30,150)),i.disco(7.5,7.5,7,'sombra',False,6.2,(210,330)),i.esp(4,10,4,'aco',cabo=1),i.esp(11,5,4,'aco',fx=-1,fy=1,cabo=1)),
hc_assassino_5=lambda i:([i.l(7,13,x,y,'sombra',3,cont=True) for x,y in((1,7),(3,3),(7,1),(11,3),(14,7))],[i.l(7+(x-7)*.6,13+(y-13)*.6,x,y,'aco',4) for x,y in((1,7),(3,3),(7,1),(11,3),(14,7))],i.disco(7,13,1.2,'ouro')),
pa_assassino_0=lambda i:(i.disco(6,4,2.6,'carvao'),i.l(2,9,10,9,'carvao',3,cont=True),[i.l(2,y,10,y,'carvao',2,cont=True) for y in range(10,16)],i.l(2,9,10,9,'carvao',3),i.esp(9,8,2,'aco',fx=-1,fy=1,cabo=3),i.pt('sangue',(6,12),(6,13),(7,11),t=2)),
pa_assassino_1=lambda i:(i.s('asa',0,1,'lua'),i.s('bota',7,6,'couro','madeira')),
pa_assassino_2=lambda i:(i.esp(11,4,6,'sangue',fx=-1,fy=1,cabo=2),i.s('gota',9,8,'sangue')),
pa_assassino_3=lambda i:(i.esp(11,10,5,'sombra',fx=-1,cabo=2),i.esp(4,10,5,'aco',cabo=2)),
# ---------- Arcano ----------
hc_arcano_0=lambda i:(i.disco(7.5,7.5,4.6,'roxo'),i.pt('astral',(1,3),(14,4),(2,13),(13,12)),i.pt('roxo',(5,5),(6,5),(5,6)),i.disco(7.5,7.5,7.2,'roxo',False,6.7,(100,170)),i.disco(7.5,7.5,7.2,'roxo',False,6.7,(280,350))),
hc_arcano_1=lambda i:(i.disco(7.5,7.5,7.3,'gelo',False,6.5),i.s('floco',3,3,'gelo')),
hc_arcano_2=lambda i:([(i.l(x+3,y-3,x+7,y-7,'astral',3,fim=1),i.s('estrelinha',x,y-2,'astral')) for x,y in((1,6),(8,7),(3,13))],),
hc_arcano_3=lambda i:([i.l(7.5,7.5,7.5+7.5*a,7.5+7.5*b,'roxo',3,fim=1) for a,b in((1,0),(-1,0),(0,1),(0,-1),(.7,.7),(-.7,.7),(.7,-.7),(-.7,-.7))],i.disco(7.5,7.5,4.6,'fogo'),i.disco(7.5,7.5,2,'luz',False),i.pt('luz',(7,7),(8,7),(7,8),(8,8))),
hc_arcano_4=lambda i:(i.disco(2.5,12.5,2,'roxo'),i.disco(13,3,2,'roxo'),i.disco(12.5,13,1.6,'astral'),i.l(4,11,6,7,'astral',3,cont=True),i.l(6,7,9,9,'astral',4,cont=True),i.l(9,9,11,4,'astral',3,cont=True),i.l(4,11,6,7,'astral',3),i.l(9,9,11,12,'astral',3)),
hc_arcano_5=lambda i:(i.l(0,9,5,8,'luz',4),i.l(9,7,15,3,'sangue',3),i.l(9,8,15,5,'fogo',3),i.l(9,8,15,7,'raio',3),i.l(9,9,15,9,'verde',3),i.l(9,9,15,11,'agua',3),i.l(9,10,15,13,'roxo',3),i.s('cristal',3,4,'astral')),
pa_arcano_0=lambda i:(i.s('cerebro',2,4,'rosa'),faisca_(i,'astral',(13,2))),
pa_arcano_1=lambda i:(i.s('escudo',4,3,'agua'),i.pt('agua',(7,5),(7,6),(6,7),(8,7),(6,8),(8,8),(7,9))),
pa_arcano_2=lambda i:(i.s('foice',2,1,'astral','madeira'),i.s('estrelinha',10,9,'agua')),
# ---------- Guardião ----------
hc_guardiao_0=lambda i:(vento_(i,'luz',(0,4,4),(1,7,4),(0,10,4)),i.s('escudo',7,3,'aco'),i.l(10,4,10,10,'ouro',3),i.l(8,6,12,6,'ouro',3)),
hc_guardiao_1=lambda i:([i.l(1,y,14,y,'pedra',2) for y in range(8,15)],[i.l(1,y,14,y,'pedra',0) for y in(8,11,14)],[i.px(x,y,RP['pedra'][0]) for x,y in((5,9),(5,10),(10,9),(10,10),(3,12),(3,13),(8,12),(8,13),(12,12),(12,13))],i.s('coracao',4,1,'ouro')),
hc_guardiao_2=lambda i:(i.s('torre',4,5,'pedra'),i.l(7,0,7,4,'madeira',2),i.pt('sangue',(8,0),(9,0),(8,1),(9,1),(10,1),t=2),fissura(i,14,'verde') if 0 else i.l(2,14,13,14,'verde',2)),
hc_guardiao_3=lambda i:([i.l(7+a*5,7+b*5,7+a*7.5,7+b*7.5,'luz',3,fim=2) for a,b in((1,0),(-1,0),(0,-1),(.75,.75),(-.75,.75),(.75,-.75),(-.75,-.75))],i.s('escudo',4,3,'ouro'),i.l(7,4,7,10,'luz',4),i.l(5,6,9,6,'luz',4)),
hc_guardiao_4=lambda i:([i.l(x,1,x,14,'ouro',4 if x==7 else 2,cont=True) for x in(7,8)],[i.l(3,y,12,y,'ouro',4 if y==5 else 2,cont=True) for y in(5,6)],i.l(7,1,7,14,'ouro',4),i.l(8,2,8,14,'ouro',2),i.l(3,5,12,5,'ouro',4),i.l(3,6,12,6,'ouro',2),i.pt('luz',(2,2),(13,2),(3,10),(12,10),(2,13),(13,13))),
hc_guardiao_5=lambda i:(i.disco(7.5,9,7.4,'luz',False,6.7,(0,180)),i.s('templo',2,6,'lua')),
pa_guardiao_0=lambda i:i.s('peito',4,4,'aco'),
pa_guardiao_1=lambda i:(i.s('cacto',3,2,'verde'),i.pt('osso',(1,4),(14,3),(5,1),(10,1),(2,8),(14,8),(10,11),(5,12)),i.l(4,14,11,14,'raio',2,cont=True)),
pa_guardiao_2=lambda i:(i.s('escudo',4,2,'aco'),i.s('coracao',4,3,'ouro')),
# ---------- Sanguinário ----------
hc_sanguinario_0=lambda i:(i.esp(4,11,8,'sangue'),i.s('gota',10,8,'sangue')),
hc_sanguinario_1=lambda i:(i.disco(7.5,7.5,7,'sangue',False,6.2,(20,130)),i.disco(7.5,7.5,7,'sangue',False,6.2,(200,310)),i.s('gota',5,4,'sangue'),i.pt('sangue',(12,11),(13,11),(12,12),(2,4),(1,4),(2,3))),
hc_sanguinario_2=lambda i:(i.disco(7.5,7.5,6,'sangue'),i.pt('sangue',(5,9),(6,9),(9,5),(10,6),(9,10),(10,10),(5,5),t=1),i.pt('sangue',(4,4),(5,4),(4,5))),
hc_sanguinario_3=lambda i:(i.s('calice',4,5,'ouro','ouro'),i.l(4,5,10,5,'sangue',3),i.l(5,6,9,6,'sangue',2),i.l(6,7,8,7,'sangue',1),i.pt('sangue',(4,7),(4,8),(4,9),(10,7),t=2),i.pt('sangue',(7,1),(5,2),(9,2),t=3),i.pt('sangue',(7,2),t=2)),
hc_sanguinario_4=lambda i:(i.s('espinho',2,5,'sangue'),i.l(1,13,14,13,'sangue',1),i.pt('sangue',(2,3),(12,2),(7,1),t=3)),
hc_sanguinario_5=lambda i:(i.s('nuvem',2,1,'sangue'),i.s('nevoa',0,8,'sangue',cont=False),i.pt('sangue',(3,15),(8,15),(12,14),t=2)),
pa_sanguinario_0=lambda i:([i.l(2+abs(y-3)//1*0,y,13,y,'sangue',2 if y==3 else 1,cont=True) for y in(3,4)],[i.l(4,y,11,y,'sangue',0) for y in range(5,11)],[i.l(4,y,11,y,'sangue',2 if y==11 else 1,cont=True) for y in(11,12)],[i.l(x,5,x,8,'osso',4) for x in(4,10)],[i.l(x+1,5,x+1,7,'osso',2) for x in(4,10)],i.l(6,5,9,5,'osso',3),i.pt('sangue',(4,9),(4,10),(10,9),t=3),i.pt('osso',(6,10),(9,10),t=3)),
pa_sanguinario_1=lambda i:(i.s('olho',3,6,'sangue'),i.l(2,4,6,2,'sangue',2,cont=True) if 0 else i.l(2,2,6,4,'sangue',3,cont=True),i.l(13,2,9,4,'sangue',3,cont=True),i.pt('sangue',(4,12),(4,13),(11,12),(11,13),(11,14),t=2)),
pa_sanguinario_2=lambda i:(i.disco(6,6,4.6,'carne'),i.l(9,9,13,13,'osso',4,cont=True),i.l(10,9,13,12,'osso',2),i.pt('osso',(14,12),(12,14),(13,13)),i.pt('carne',(4,4),(5,4),(4,5))),
# ---------- Invocador ----------
hc_invocador_0=lambda i:(paralela(i,5,3,8,'vazio'),paralela(i,4,8,9,'vazio'),paralela(i,5,13,8,'vazio')),
hc_invocador_1=lambda i:(i.disco(7.5,7.5,3.4,'vazio',False,2.6),[(i.l(7.5+a*4,7.5+b*4,7.5+a*7.5,7.5+b*7.5,'vazio',3,cont=True),i.pt('vazio',(7.5+a*7,7.5+b*7))) for a,b in((1,0),(-1,0),(0,1),(0,-1),(.75,.75),(-.75,.75),(.75,-.75),(-.75,-.75))]),
hc_invocador_2=lambda i:(i.espv(2,5,7,'vazio',cima=False,cabo=2),i.espv(12,5,7,'vazio',cima=False,cabo=2),i.espv(7,6,8,'vazio',cima=False,cabo=3)),
hc_invocador_3=lambda i:(i.disco(7.5,3,7,'vazio',False,5.9,(180,360)) if 0 else [i.l(1,2,14,2,'vazio',4,cont=True),i.l(3,1,12,1,'vazio',2),i.l(3,3,12,3,'vazio',2)],[(i.l(x,y,x,y+4,'vazio',4,cont=True),i.px(x,y,RP['ouro'][3]),i.px(x-1,y,RP['ouro'][2]),i.px(x+1,y,RP['ouro'][2])) for x,y in((2,6),(5,9),(8,6),(11,10),(13,5))]),
hc_invocador_4=lambda i:([(i.l(7.5+a*3,13+b*3,7.5+a*10,13+b*10,'vazio',3,cont=True),i.pt('vazio',(7.5+a*9.6,13+b*9.6),(7.5+a*7,13+b*7))) for a,b in((-.72,-.35),(-.5,-.75),(0,-1.1),(.5,-.75),(.72,-.35))],i.disco(7.5,13,1.8,'ouro')),
hc_invocador_5=lambda i:(i.esp(4,5,5,'vazio',fx=1,fy=1,cabo=2) if 0 else (i.esp(3,12,8,'vazio'),i.esp(12,12,8,'vazio',fx=-1)),i.s('elmo',3,3,'vazio','luz')),
pa_invocador_0=lambda i:(i.disco(7.5,7.5,7.2,'luz',False,6.6,(30,150)),i.espv(7,11,8,'vazio',larga=True)),
pa_invocador_1=lambda i:(i.disco(5,5,4.2,'vazio',furo=2.4),i.disco(10,10,4.2,'ouro',furo=2.4),i.disco(5,5,4.2,'vazio',False,2.4,(280,330))),
pa_invocador_2=lambda i:(i.espv(4,11,9,'vazio'),i.espv(10,11,9,'vazio')),
)
cada(
# ---------- Crepúsculo ----------
hc_crepusculo_0=lambda i:(i.s('mao',3,2,'osso','osso'),i.disco(7.5,15,7.2,'couro',furo=0,arco=(0,180)) if 0 else [i.l(0,12,15,12,'couro',2),i.l(0,13,15,13,'couro',1),i.l(0,14,15,14,'couro',1),i.l(0,15,15,15,'couro',0)],i.pt('couro',(2,11),(3,11),(12,11),(13,11),(5,13),(10,14),t=3)),
hc_crepusculo_1=lambda i:(i.l(1,14,9,6,'madeira',3,cont=True),i.l(2,14,9,7,'madeira',1),i.l(9,6,14,1,'sombra',4,cont=True),i.l(9,5,13,1,'sombra',3,cont=True),i.l(10,6,14,2,'sombra',2,cont=True),i.l(9,6,14,1,'sombra',4),i.l(6,7,8,9,'ouro',3),i.pt('sombra',(4,6),(9,12),(2,9),(12,9),t=3)),
hc_crepusculo_2=lambda i:(i.disco(7.5,7.5,6.6,'sombra'),i.disco(7.5,8,4.6,'carvao',False),[i.l(x,4+abs(x-7)//3,x,5+abs(x-7)//3,'osso',4) for x in(4,6,8,10)],[i.l(x,10-abs(x-7)//4,x,11-abs(x-7)//4,'osso',4) for x in(5,7,9)]),
hc_crepusculo_3=lambda i:(i.s('caveira',0,6,'osso'),i.s('caveira',9,6,'osso'),i.s('caveira',4,7,'osso'),i.s('coroa',4,1,'ouro','sangue')),
pa_crepusculo_0=lambda i:(i.s('caveira',1,6,'osso'),seta(i,12,7,'sombra')),
pa_crepusculo_1=lambda i:([i.l(0,y,15,y,'roxo',1) for y in range(10,12)],i.disco(7.5,10,5,'fogo',arco=(0,180)),[i.l(1,y,14,y,'noite',2) for y in(12,14)],i.l(1,11,14,11,'noite',4),i.l(3,13,12,13,'noite',4),i.pt('luz',(2,2),(12,1),(14,5),(1,6))),
pa_crepusculo_2=lambda i:(i.s('bandeira',1,3,'sombra','madeira'),i.pt('osso',(4,5),(5,5),(4,6),(5,6),(6,5),(6,6),(5,7)),i.s('caveira',9,6,'osso')),
# ---------- Inverno ----------
hc_inverno_0=lambda i:(i.s('espinho',2,5,'gelo'),i.l(1,13,14,13,'gelo',1),i.pt('gelo',(2,2),(12,1),(8,1))),
hc_inverno_1=lambda i:i.s('cubo',3,3,'gelo','carvao'),
hc_inverno_2=lambda i:(i.s('nuvem',2,1,'lua'),i.s('estrelinha',1,9,'gelo'),i.s('estrelinha',9,8,'gelo'),i.pt('gelo',(7,9),(7,14),(14,14),(6,12),(13,13))),
hc_inverno_3=lambda i:(i.s('montanha',2,5,'gelo'),i.l(1,13,14,13,'gelo',2),i.l(2,14,13,14,'gelo',1),i.s('estrelinha',11,0,'gelo',cont=False),i.pt('gelo',(2,3),(4,1))),
pa_inverno_0=lambda i:(i.s('mao',4,4,'gelo'),i.s('estrelinha',0,0,'gelo')),
pa_inverno_1=lambda i:(i.s('coracao',4,3,'gelo'),i.l(7,4,8,7,'gelo',4),i.l(8,7,6,9,'gelo',4),i.pt('gelo',(2,2),(12,3),(2,12),(12,12))),
pa_inverno_2=lambda i:(i.disco(7.5,7.5,2.4,'gelo'),[(i.l(7.5+a*4,7.5+b*4,7.5+a*6.6,7.5+b*6.6,'gelo',3,cont=True),i.pt('gelo',(7.5+a*5.5,7.5+b*5.5))) for a,b in((1,.2),(-1,-.3),(.2,-1),(-.3,1),(.75,.8),(-.8,.7),(.8,-.75),(-.75,-.9))]),
# ---------- Cinzas ----------
hc_cinzas_0=lambda i:(i.s('chama',7,4,'fogo',giro=1),i.s('chama',2,5,'fogo',giro=1) if 0 else i.disco(3,7.5,2.6,'carvao'),i.pt('fogo',(4,7),(5,7),(4,8),(5,8)),i.l(5,5,9,2,'fogo',2),i.l(5,10,9,13,'fogo',2),i.pt('carvao',(12,2),(14,13),(11,14),t=3)),
hc_cinzas_1=lambda i:meteoro(i,5,10,3.6),
hc_cinzas_2=lambda i:(i.s('vulcao',2,6,'carvao','fogo'),i.s('chama',4,-1,'fogo'),i.pt('fogo',(2,4),(13,3),(1,2),(14,6),t=3)),
hc_cinzas_3=lambda i:(meteoro(i,3,6,1.8),meteoro(i,10,7,1.8),meteoro(i,5,13,1.8)),
pa_cinzas_0=lambda i:(i.s('chama',0,0,'fogo'),i.s('chama',8,0,'fogo'),i.s('punho',4,6,'carne','couro')),
pa_cinzas_1=lambda i:(i.s('peito',4,4,'carvao'),i.pt('fogo',(6,6),(7,7),(7,8),(9,6),(6,10),(9,9),(8,10),t=3)),
pa_cinzas_2=lambda i:([i.l(7.5+a*3,7.5+b*3,7.5+a*7,7.5+b*7,'fogo',3,cont=True,fim=2) for a,b in((1,0),(-1,0),(0,1),(0,-1),(.8,.8),(-.8,.8),(.8,-.8),(-.8,-.8))],i.disco(7.5,7.5,3.8,'fogo'),i.pt('luz',(7,7),(8,7),(7,8),(8,8),(6,6))),
# ---------- Tempestade ----------
hc_tempestade_0=lambda i:([i.s('raio_',4,1,'raio')],i.l(4,9,5,13,'raio',3),i.pt('raio',(2,13),(8,13),(5,14),(1,11))),
hc_tempestade_1=lambda i:(i.s('bota',1,4,'aco','raio'),i.s('raio_',8,4,'raio')),
hc_tempestade_2=lambda i:(i.disco(7.5,7.5,6.8,'raio',True,5.6),i.s('raio_',4,4,'raio'),i.pt('luz',(1,1),(14,1),(1,14),(14,14))),
hc_tempestade_3=lambda i:(i.s('raio_',1,7,'raio'),i.s('raio_',8,7,'raio'),i.s('nuvem',2,1,'pedra')),
pa_tempestade_0=lambda i:(corrente_(i,'aco',1,1),i.s('raio_',8,7,'raio') if 0 else i.s('raio_',8,1,'raio')),
pa_tempestade_1=lambda i:(i.disco(7.5,3.5,2.4,'raio'),[i.l(5,y,10,y,'raio',2,cont=True) for y in(7,8,9,10)],i.l(5,7,10,7,'raio',4),i.l(3,7,3,10,'raio',3,cont=True),i.l(12,7,12,10,'raio',2,cont=True),i.l(6,11,6,14,'raio',3,cont=True),i.l(9,11,9,14,'raio',2,cont=True),i.pt('agua',(1,4),(2,3),(13,3),(14,4),(1,12),(14,12),(2,13))),
pa_tempestade_2=lambda i:(i.s('relogio',1,5,'ouro','ouro'),i.s('raio_',8,0,'raio')),
# ---------- Podridão ----------
hc_podridao_0=lambda i:(i.s('nuvem',2,1,'veneno'),i.s('nuvem',2,9,'veneno'),i.s('caveira',4,4,'osso')),
hc_podridao_1=lambda i:(i.s('mao',4,1,'veneno','carvao'),i.s('gota',5,9,'veneno') if 0 else i.pt('veneno',(5,11),(5,12),(9,11),(9,12),(9,13),(3,2),t=3),i.pt('veneno',(6,6),(8,7),(9,5),t=0)),
hc_podridao_2=lambda i:(i.s('inseto',3,3,'veneno'),i.pt('veneno',(1,2),(14,3),(1,13),(14,13),(8,14),t=3)),
hc_podridao_3=lambda i:(i.disco(7.5,7.5,7,'veneno',True,6),i.s('caveira',4,3,'veneno')),
pa_podridao_0=lambda i:(i.esp(4,11,8,'veneno'),i.s('gota',10,8,'veneno')),
pa_podridao_1=lambda i:(i.s('escudo',4,2,'veneno'),i.s('caveira',4,2,'osso') if 0 else [i.l(7,4,7,8,'luz',4),i.l(5,6,9,6,'luz',4)]),
pa_podridao_2=lambda i:(i.disco(7.5,8,3,'veneno'),[(i.l(7.5+a*3,8+b*3,7.5+a*5,8+b*5,'veneno',2),i.disco(7.5+a*6.3,8+b*6,1,'veneno')) for a,b in((1,0),(-1,0),(0,-1),(.7,.8),(-.7,.8))]),
# ---------- Lua ----------
hc_lua_0=lambda i:(i.s('pata',3,4,'lua'),i.l(0,14,4,10,'astral',2) if 0 else vento_(i,'astral',(0,13,4),(9,14,14)),i.pt('sangue',(4,1),(7,0),(10,1),t=3)),
hc_lua_1=lambda i:(i.disco(4,4,3.4,'luz'),i.s('uivo',5,5,'pedra')),
hc_lua_2=lambda i:rasga(i,'sangue',(6,1,1,10),(10,2,5,13),(14,3,9,14)),
hc_lua_3=lambda i:(i.disco(7.5,7.5,6.4,'lua'),i.pt('lua',(5,8),(6,8),(5,9),(9,4),(10,5),(10,9),(9,10),(10,10),(7,11),t=1),i.pt('luz',(0,1),(15,2),(1,14),(14,15))),
pa_lua_0=lambda i:(i.s('lobo',3,3,'pedra','luz'),i.pt('raio',(5,7),(10,7))),
pa_lua_1=lambda i:([i.l(x,2,x-2,11,'osso',4,cont=True) for x in(5,9,13)],[i.l(x+1,3,x-1,9,'osso',2) for x in(5,9,13)],i.pt('sangue',(3,12),(7,13),(11,12),t=3),[i.px(x,y,RP['couro'][2]) for x,y in((5,1),(6,1),(9,1),(10,1),(13,1),(14,1))]),
pa_lua_2=lambda i:(i.s('coracao',4,2,'sangue'),i.s('pata',7,8,'lua')),
# ---------- armas de classe ----------
hc_martelo_guerra_0=lambda i:(i.s('martelo',3,1,'aco','madeira'),i.pt('fogo',(1,7),(14,7),(2,10),(13,10),t=3),i.pt('luz',(0,4),(15,4),(3,13),(12,13))),
hc_martelo_guerra_1=lambda i:(i.s('martelo',3,0,'fogo','madeira'),fissura(i,12),i.pt('pedra',(1,8),(2,10),(13,10),(14,7),(0,10),t=3)),
hc_kunai_sombria_0=lambda i:(i.esp(7,8,6,'sombra',g='carvao',cabo=1),i.disco(3.5,12,1.8,'carvao',furo=.8),vento_(i,'sombra',(0,5,4),(1,8,3))),
hc_kunai_sombria_1=lambda i:(i.s('caveira',2,5,'osso'),i.esp(11,4,4,'sombra',g='carvao',fx=-1,fy=1,cabo=2)),
hc_maca_sagrada_0=lambda i:(i.l(1,14,7,8,'madeira',3,cont=True),i.disco(10,5,3.4,'ouro'),[i.pt('luz',(x,y)) for x,y in((10,0),(15,5),(10,10),(6,2),(14,1),(14,9),(9,4),(10,4))]),
hc_maca_sagrada_1=lambda i:(i.s('livro',4,3,'luz','ouro') if 0 else i.s('livro',4,4,'sangue','ouro'),[i.l(7+a*5,3+b*2,7+a*7,3+b*3.4,'luz',3) for a,b in((.7,-.6),(-.7,-.6),(0,-1))]),
hc_ceifa_rubra_0=lambda i:(i.s('foice',4,3,'sangue','madeira'),i.disco(6,8,6.6,'sangue',False,5.9,(100,200))),
hc_ceifa_rubra_1=lambda i:(i.s('foice',4,1,'aco','madeira'),i.s('coracao',0,7,'sangue')),
hc_orbe_laminas_0=lambda i:(i.disco(10,5,4.6,'sangue',True,3.7),i.l(10,0,10,2,'sangue',3),i.l(13,5,15,5,'sangue',3),i.esp(4,11,4,'vazio',cabo=2)),
hc_orbe_laminas_1=lambda i:(i.disco(7.5,7.5,2.8,'vazio'),i.espv(7,3,3,'aco',cabo=0),i.espv(7,11,3,'aco',cima=False,cabo=0),i.l(0,7,3,7,'aco',4,cont=True),i.l(12,7,15,7,'aco',4,cont=True),i.pt('ouro',(3,6),(3,8),(12,6),(12,8),t=3)),
)
RAIOS=lambda i,r,cx=7.5,cy=7.5,de=3,ate=7:[i.l(cx+a*de,cy+b*de,cx+a*ate,cy+b*ate,r,3,cont=True,fim=2) for a,b in((1,0),(-1,0),(0,1),(0,-1),(.75,.75),(-.75,.75),(.75,-.75),(-.75,-.75))]
OLHO=lambda i,x,y,r='vazio':i.s('olho',x,y,r)
cada(
# ---------- Aurora ----------
hc_aurora_0=lambda i:(i.l(1,14,9,6,'ouro',3,cont=True),i.l(2,14,9,7,'ouro',1),i.l(9,6,14,1,'luz',4,cont=True),i.l(8,6,13,1,'luz',3,cont=True),i.l(10,6,14,2,'luz',2,cont=True),i.l(9,6,14,1,'luz',4),i.l(6,7,8,9,'sangue',3)),
hc_aurora_1=lambda i:(i.s('asa',5,0,'luz'),i.pt('luz',(2,9),(4,11),(1,12),(6,12),(3,14),(7,14),t=3)),
hc_aurora_2=lambda i:(i.disco(7.5,7.5,7,'luz',True,6),i.disco(7.5,7.5,2.6,'ouro'),i.pt('luz',(7,2),(7,13),(2,7),(13,7),(4,4),(11,11),(4,11),(11,4),t=3)),
hc_aurora_3=lambda i:([i.l(7.5+a*5,10+b*5,7.5+a*9,10+b*9,'ouro',3,cont=True,fim=2) for a,b in((0,-1),(.7,-.7),(-.7,-.7),(.95,-.3),(-.95,-.3))],i.disco(7.5,11,4.4,'luz',arco=(0,180)),i.l(0,12,15,12,'couro',2,cont=True),i.l(1,14,14,14,'couro',1)),
pa_aurora_0=lambda i:(i.disco(7.5,8,3,'luz'),i.pt('luz',(7,2),(8,1),(2,8),(1,7),(13,8),(14,9),(7,14),(12,3),(3,13)),i.pt('ouro',(3,3),(12,13),t=3)),
pa_aurora_1=lambda i:(i.s('coracao',1,5,'sangue'),i.s('coracao',8,2,'luz')),
pa_aurora_2=lambda i:(i.s('fenix',2,4,'luz','ouro'),i.pt('luz',(13,2),(14,5),(12,13))),
pa_aurora_3=lambda i:(RAIOS(i,'ouro'),i.disco(7.5,7.5,4,'luz')),
# ---------- Marés ----------
hc_mares_0=lambda i:(i.l(1,14,10,5,'ouro',3,cont=True),[i.l(x,y,x+4,y-4,'agua',4,cont=True) for x,y in((7,4),(10,5),(11,8))],i.l(7,4,11,8,'ouro',3,cont=True)),
hc_mares_1=lambda i:(i.disco(7.5,7.5,7,'agua'),i.disco(7.5,7.5,5.6,'agua',False,4.7,(30,300)),i.disco(8,8,3.4,'noite',False),i.disco(8,8,3.4,'agua',False,2.6,(200,100)),i.pt('agua',(4,3),(12,9),(3,10))),
hc_mares_2=lambda i:([i.l(x,15,x+a,9,'agua',3,cont=True,fim=2) for x,a in((2,0),(7,1),(12,0))],[i.l(x+a,9,x+a+b,4,'agua',3,cont=True) for x,a,b in((2,0,2),(7,1,-2),(12,0,-1))],[i.disco(x,y,1.5,'agua') for x,y in((5,3),(5,4),(12,3))],i.pt('luz',(3,8),(8,8),(12,7),(3,11),(8,11),(12,11))),
hc_mares_3=lambda i:([i.l(x,15,x,h,'agua',2 if x%3 else 1) for x,h in enumerate((13,12,11,9,7,5,4,3,2,2,3,4,4,3,2,2))],i.disco(9,8,4,'noite',False,0,(180,360)) if 0 else i.disco(12,7,3.4,'noite',False),i.l(3,9,7,3,'agua',4),i.l(7,3,10,1,'agua',4),i.l(10,1,14,2,'agua',4),i.pt('agua',(15,3),(14,4),(13,3),(15,5),(2,10),(1,11)),i.l(5,14,8,8,'agua',3)),
pa_mares_0=lambda i:(i.s('punho',7,4,'carne','couro'),i.disco(5,8,6,'agua',False,5,(110,250)),i.disco(7,8,6,'agua',False,5.2,(120,240))),
pa_mares_1=lambda i:([i.disco(x,y,ra,'agua',True,ra-1.1) for x,y,ra in((5,10,3.8),(11,5,2.8),(12,12,2))],i.pt('luz',(3,8),(10,3))),
pa_mares_2=lambda i:(i.s('gota',5,1,'agua'),i.disco(7.5,8,6.4,'astral',False,5.6,(190,350)),seta(i,13,7,'astral')),
pa_mares_3=lambda i:(i.s('coroa',4,1,'ouro','agua'),i.s('relogio',3,7,'agua','ouro')),
# ---------- Montanhas ----------
hc_montanhas_0=lambda i:(i.s('punho',4,1,'pedra','pedra'),fissura(i,12),i.pt('ouro',(1,8),(13,7),(2,5),t=3)),
hc_montanhas_1=lambda i:([i.s('cubo',x,y,'pedra','carvao') if 0 else i.disco(x,y,2.4,'pedra') for x,y in((3,4),(12,4),(3,12),(12,12))],i.disco(7.5,8,6.6,'ouro',False,6,(60,120)),i.disco(7.5,8,6.6,'ouro',False,6,(240,300)),i.s('coracao',4,4,'sangue')),
hc_montanhas_2=lambda i:([i.l(0,y,15,y,'pedra',2 if y%2 else 1) for y in range(2,14)],i.l(1,14,6,9,'carvao',0),i.l(6,9,8,10,'carvao',0),i.l(8,10,14,2,'carvao',0),i.l(2,14,7,10,'fogo',2),i.l(8,9,14,3,'fogo',3),i.l(3,13,8,10,'fogo',4,fim=2)),
hc_montanhas_3=lambda i:(i.s('montanha',2,1,'pedra',fy=True),i.l(1,14,14,14,'couro',2,cont=True),i.pt('ouro',(2,11),(13,11),(4,12),(11,12),t=3)),
pa_montanhas_0=lambda i:(i.s('bota',4,1,'pedra','ouro'),fissura(i,11)),
pa_montanhas_1=lambda i:(i.s('escudo',4,3,'pedra'),i.l(7,4,6,7,'carvao',0),i.l(6,7,8,9,'carvao',0),i.pt('ouro',(9,5),(5,8),t=3)),
pa_montanhas_2=lambda i:([i.disco(x,y,ra,'pedra') for x,y,ra in((11,3,1.6),(7,6,2.2),(5,11,3.6))],i.l(13,6,10,14,'pedra',2,cont=True),i.pt('ouro',(12,1),(10,8),(14,3),t=3)),
pa_montanhas_3=lambda i:(i.s('montanha',2,1,'pedra'),[i.l(x,9,x+a,15,'madeira',3,cont=True) for x,a in((4,-2),(7,0),(10,2))],i.pt('verde',(3,9),(7,9),(11,9),t=3)),
# ---------- Abismo ----------
hc_abismo_0=lambda i:(rasga(i,'vazio',(13,0,2,13)),i.l(12,2,4,12,'noite',0),i.pt('vazio',(5,3),(10,12),(3,6),(13,9))),
hc_abismo_1=lambda i:(i.disco(4,4,3.4,'vazio',True,2.2),i.disco(11,11,3.4,'roxo',True,2.2),i.l(7,3,12,3,'vazio',3,cont=True),i.l(12,3,12,5,'vazio',4,cont=True),i.l(8,12,3,12,'roxo',3,cont=True),i.l(3,12,3,10,'roxo',4,cont=True)),
hc_abismo_2=lambda i:(OLHO(i,3,0),OLHO(i,0,5,'roxo') if 0 else OLHO(i,0,9),OLHO(i,6,6) if 0 else i.disco(12,8,2.3,'vazio'),i.px(12,8,RP['noite'][0]),i.pt('vazio',(1,6),(9,7),(14,3))),
hc_abismo_3=lambda i:(i.disco(7.5,7.5,7,'vazio',False,6,(20,160)),i.disco(7.5,7.5,7,'roxo',False,6,(200,340)),i.disco(7.5,7.5,4.6,'vazio'),i.disco(7.5,7.5,3.6,'noite',False),i.disco(7.5,7.5,2.4,'noite',False),i.l(0,8,15,8,'vazio',4)),
pa_abismo_0=lambda i:(OLHO(i,3,5),i.pt('vazio',(7,2),(3,3),(11,3),(7,12),(3,11),(11,11),t=3)),
pa_abismo_1=lambda i:(i.s('capuz',1,4,'roxo','vazio'),i.disco(11,6,4,'vazio',False,3.2,(270,90)),i.disco(13,6,4,'vazio',False,3.2,(290,70))),
pa_abismo_2=lambda i:(i.s('presa',3,2,'vazio'),i.s('presa',3,9,'vazio',fy=True),i.disco(7.5,7.5,1.4,'sangue')),
pa_abismo_3=lambda i:(i.disco(5.5,7.5,4.4,'vazio'),i.disco(10,7.5,4.4,'roxo'),i.pt('luz',(4,5),(9,5))),
# ---------- a quarta passiva dos seis primeiros ----------
pa_crepusculo_3=lambda i:(i.s('caveira',4,4,'sombra','roxo'),i.disco(7.5,7.5,7,'roxo',False,6.3,(30,150)),i.disco(7.5,7.5,7,'roxo',False,6.3,(210,330)),seta(i,14,6,'roxo')),
pa_inverno_3=lambda i:(i.s('coracao',4,4,'gelo'),i.s('estrelinha',5,4,'gelo',cont=False),i.pt('gelo',(2,2),(12,2),(2,12),(12,12),(7,1))),
pa_cinzas_3=lambda i:(i.s('fenix',2,3,'fogo','ouro'),i.pt('carvao',(1,13),(13,12),(14,3),t=2)),
pa_tempestade_3=lambda i:(i.disco(7.5,7.5,7,'pedra',True,4.6),i.s('raio_',4,4,'raio')),
pa_podridao_3=lambda i:(i.s('foice',4,2,'aco','madeira'),i.pt('veneno',(2,3),(1,6),(3,11),(13,12),t=3),i.s('gota',0,8,'veneno')),
pa_lua_3=lambda i:(i.disco(11,4,3.4,'lua'),i.esp(3,12,6,'aco',cabo=1),i.esp(7,13,5,'astral',cabo=1)),
)
cada(
# ---------- livro de magias ----------
hc_magia_0=lambda i:[(i.l(x-6,y+3,x-2,y+1,'roxo',1,fim=2),i.disco(x,y,1.6,'roxo')) for x,y in((12,2),(9,7),(12,11))],
hc_magia_1=lambda i:(i.s('coracao',4,3,'sangue'),i.l(7,5,7,9,'luz',4),i.l(5,7,9,7,'luz',4),i.pt('verde',(2,2),(12,3),(2,11),(12,12),t=3)),
hc_magia_2=lambda i:(i.s('escudo',4,3,'roxo'),i.s('estrelinha',5,4,'luz',cont=False)),
hc_magia_3=lambda i:([i.disco(7.5,y,4.4,'roxo',False) for y in(5,7,9,10)],i.disco(7.5,7.5,3,'noite',False),i.disco(7.5,9,2.4,'noite',False),i.pt('roxo',(6,6),(8,8),(7,10),(9,6),t=3),i.pt('roxo',(1,3),(14,5),(2,12),(13,13),t=4)),
hc_magia_4=lambda i:SB['hc_arcano_4'] is not None and setattr(i,'a',SB['hc_arcano_4'].copy()),
hc_magia_5=lambda i:(i.s('raiz',3,2,'madeira'),i.pt('verde',(2,1),(12,2),(1,6),(13,7),(7,1),t=3),i.l(1,12,14,12,'couro',2),i.l(1,13,14,13,'couro',1)),
hc_magia_6=lambda i:setattr(i,'a',SB['hc_guardiao_5'].copy()),
hc_magia_7=lambda i:setattr(i,'a',SB['hc_cinzas_1'].copy()),
hc_magia_8=lambda i:(i.s('relogio',3,3,'gelo','gelo'),i.s('estrelinha',11,0,'gelo',cont=False),i.pt('gelo',(1,13),(1,2),(14,13))),
# ---------- companheiros ----------
pet_lobo_0=lambda i:([i.l(2,3,13,3,'gelo',2,cont=True)],[i.l(x,4,x,4+h,'lua',4,cont=True) for x,h in((3,3),(6,2),(9,2),(12,3))],i.l(2,13,13,13,'gelo',1,cont=True),[i.l(x,12-h,x,12,'lua',4,cont=True) for x,h in((4,2),(7,1),(10,2))]),
pet_lobo_1=lambda i:(i.s('uivo',1,6,'gelo'),i.s('floco',8,0,'gelo') if 0 else i.s('estrelinha',11,1,'gelo'),i.disco(8,6,4,'gelo',False,3.3,(20,80))),
pet_lobo_2=lambda i:(i.s('pata',3,4,'gelo'),vento_(i,'gelo',(0,13,4),(9,14,14))),
pet_fenix_0=lambda i:(i.s('fenix',3,3,'fogo','ouro'),i.pt('fogo',(1,5),(0,8),(1,11),t=3)),
pet_fenix_1=lambda i:(i.s('gota',5,4,'fogo'),faisca_(i,'luz',(3,3),(12,4)),i.pt('verde',(3,12),(12,12),t=3)),
pet_fenix_2=lambda i:([(i.s('chama',x,y,'fogo',fy=True)) for x,y in((0,0),(8,1),(4,7))],),
pet_golem_0=lambda i:(i.s('punho',5,4,'pedra','pedra'),vento_(i,'pedra',(0,5,3),(0,8,3),(0,11,3)),i.pt('astral',(8,8),(10,6),t=3)),
pet_golem_1=lambda i:(i.s('bota',2,1,'pedra','pedra'),i.s('cristal',9,6,'astral'),i.l(1,13,14,13,'pedra',2),i.l(0,14,15,14,'pedra',1),i.pt('astral',(2,11),(5,11),t=3)),
pet_golem_2=lambda i:(i.s('escudo',4,3,'pedra'),i.s('cristal',4,2,'astral')),
pet_dragao_0=lambda i:([i.l(x,2,x-2,12,'roxo',4,cont=True) for x in(5,9,13)],[i.l(x+1,3,x-1,10,'roxo',2) for x in(5,9,13)]),
pet_dragao_1=lambda i:(i.s('chama',7,4,'roxo',giro=1),i.disco(3,7.5,2.6,'noite'),i.pt('roxo',(4,7),(5,7),(4,8),(5,8)),i.l(5,5,10,2,'roxo',2),i.l(5,10,10,13,'roxo',2)),
pet_dragao_2=lambda i:(i.s('asa',7,1,'roxo'),i.s('asa',1,3,'roxo') if 0 else [i.l(3,13,9,7,'roxo',3,cont=True),i.l(4,13,9,8,'roxo',2)],i.pt('fogo',(2,14),(1,12),(4,15),(1,14),t=3)),
pet_dragao_3=lambda i:(i.s('asa',8,4,'roxo'),i.s('asa',1,4,'roxo',fx=True),i.l(7,5,7,11,'noite',3,cont=True),i.l(8,5,8,11,'noite',2)),
# ---------- atributos ----------
hab_forca=lambda i:(i.s('punho',4,4,'carne','couro'),i.pt('luz',(2,4),(13,4),(2,9),(13,9),(8,1))),
hab_critico=lambda i:([i.l(7.5+a*3,7.5+b*3,7.5+a*7,7.5+b*7,'raio',4,cont=True,fim=2) for a,b in((1,0),(-1,0),(0,1),(0,-1),(.75,.75),(-.75,.75),(.75,-.75),(-.75,-.75))],i.disco(7.5,7.5,3,'sangue')),
hab_execucao=lambda i:(i.s('machado',3,2,'aco','madeira'),i.pt('sangue',(11,8),(11,10),(12,12),(10,8),t=2)),
hab_roubo=lambda i:(i.s('coracao',1,1,'sangue'),i.s('gota',9,7,'sangue')),
hab_velocidade=lambda i:(vento_(i,'aco',(0,4,5),(0,8,3),(1,12,3)),i.esp(6,10,7,'aco',cabo=2)),
hab_mana=lambda i:(i.s('frasco',4,3,'agua','couro'),i.pt('agua',(2,4),(12,5),(13,11),t=3)),
hab_regen=lambda i:(i.s('gota',2,5,'agua'),i.s('gota',8,1,'agua'),i.disco(9,11,3,'agua',False,2.2,(180,360))),
hab_economia=lambda i:(i.s('moeda',4,6,'ouro','ouro'),i.s('gota',1,0,'agua')),
hab_recarga=lambda i:(i.s('ampulheta',4,3,'ouro','madeira'),i.disco(7.5,7.5,7.2,'luz',False,6.6,(40,140)),i.disco(7.5,7.5,7.2,'luz',False,6.6,(220,320))),
hab_vida=lambda i:(i.s('coracao',4,3,'sangue'),i.pt('sangue',(5,5),(5,6))),
hab_defesa=lambda i:(i.s('escudo',4,3,'aco'),i.l(7,4,7,10,'ouro',3),i.l(5,6,9,6,'ouro',3)),
hab_agil=lambda i:(i.s('asa',0,1,'luz'),i.s('bota',7,6,'couro','ouro')),
hab_cacador=lambda i:(i.disco(7.5,7.5,6,'sangue',True,5),i.l(7,0,7,4,'sangue',3),i.l(7,11,7,15,'sangue',3),i.l(0,7,4,7,'sangue',3),i.l(11,7,15,7,'sangue',3),i.px(7,7,RP['raio'][4])),
)
cada(
# ---------- vocações: a passiva de cada caminho e a habilidade que ele abre ----------
voc_berserker=lambda i:(i.s('machado',3,2,'fogo','madeira'),i.pt('fogo',(1,5),(1,10),(14,12),(12,13),t=3)),
voc_cavaleiro=lambda i:(i.s('elmo',3,4,'aco','luz'),i.l(8,1,11,2,'sangue',3),i.l(9,2,13,5,'sangue',2),i.l(8,0,10,0,'sangue',4)),
voc_ceifador=lambda i:(i.s('foice',3,3,'sombra','osso'),i.pt('sombra',(2,3),(13,12),(11,14),t=4)),
voc_duelista=lambda i:(i.esp(4,11,8,'aco',cabo=2),i.l(9,1,15,1,'raio',4),i.l(14,2,14,7,'raio',3),i.pt('raio',(6,3),(12,10),(4,6),t=4)),
voc_elementalista=lambda i:(i.disco(7.5,3.2,2.8,'fogo'),i.disco(12,7.5,2.8,'gelo'),i.disco(7.5,11.8,2.8,'verde'),i.disco(3,7.5,2.8,'raio'),i.px(7,7,RP['luz'][4]),i.px(8,8,RP['luz'][4]),i.px(8,7,RP['luz'][3]),i.px(7,8,RP['luz'][3])),
voc_cronomante=lambda i:(i.s('relogio',3,3,'ouro','astral'),i.disco(7.5,7.5,7.4,'astral',False,6.8,(200,290)),i.disco(7.5,7.5,7.4,'astral',False,6.8,(20,110))),
voc_paladino=lambda i:(i.s('martelo',3,3,'luz','ouro'),i.pt('luz',(1,2),(14,2),(1,9),(14,9),t=4)),
voc_bastiao=lambda i:(i.s('torre',4,1,'pedra'),i.s('escudo',7,6,'ouro')),
voc_vampiro=lambda i:(i.l(1,5,6,8,'sangue',2,cont=True),i.l(14,5,9,8,'sangue',2,cont=True),i.l(1,6,5,9,'sangue',1,cont=True),i.l(14,6,10,9,'sangue',1,cont=True),i.pt('sangue',(2,8),(4,10),(13,8),(11,10),t=1),i.disco(7.5,8,2.6,'sangue'),i.pt('sangue',(6,5),(9,5),t=2),i.pt('raio',(6,7),(9,7),t=4),i.pt('osso',(7,10),(8,10),t=4)),
voc_hemomante=lambda i:(i.disco(7.5,7.5,7,'sangue',True,5.6),i.s('gota',5,4,'sangue'),i.pt('luz',(7,0),(7,15),(0,7),(15,7),t=3)),
voc_comandante=lambda i:(i.s('bandeira',4,3,'vazio','ouro'),i.s('coroa',5,4,'ouro','sangue') if 0 else i.pt('vazio',(7,6),(9,6),(8,5),(8,7),t=4)),
voc_armeiro=lambda i:(i.espv(3,12,8,'vazio'),i.espv(11,12,8,'vazio'),i.espv(7,11,10,'astral')),
hc_guerreiro_6=lambda i:(i.s('chama',4,0,'fogo'),i.s('punho',4,7,'carne','fogo'),i.pt('fogo',(2,6),(13,6),(1,10),(14,10),t=3)),
hc_guerreiro_7=lambda i:([(i.l(1,y,11,y,'madeira',3,cont=True),i.l(11,y,15,y,'luz',4,cont=True),i.px(11,y-1,RP['luz'][3]),i.px(11,y+1,RP['luz'][2])) for y in(3,8,13)],),
hc_assassino_6=lambda i:(i.s('caveira',1,6,'osso'),i.s('foice',6,0,'sangue','madeira')),
hc_assassino_7=lambda i:([i.l(x,y,x+7,y-5,'raio',4,cont=True,fim=2) for x,y in((0,15),(3,12),(1,8),(6,15),(8,10),(5,6))],),
hc_arcano_6=lambda i:([i.disco(7.5,7.5,7,c,False,5.4,z) for c,z in(('fogo',(5,85)),('gelo',(95,175)),('raio',(185,265)),('verde',(275,355)))],i.s('estrela',4,4,'astral')),
hc_arcano_7=lambda i:(i.disco(7.5,7.5,7.4,'gelo',False,6.4),i.s('ampulheta',4,3,'astral','ouro')),
hc_guardiao_6=lambda i:([i.l(x,0,x,3,'luz',3) for x in(3,7,11)],i.s('martelo',3,4,'luz','ouro'),i.l(1,14,14,14,'pedra',2),i.l(3,15,12,15,'pedra',1)),
hc_guardiao_7=lambda i:(i.s('torre',4,3,'aco'),i.disco(7.5,8,7.2,'couro',False,6.2,(150,210)),i.disco(7.5,8,7.2,'couro',False,6.2,(-30,30)),i.l(1,14,14,14,'pedra',2)),
hc_sanguinario_6=lambda i:[(i.disco(x,y+1,1.2,'sangue'),i.l(x-4,y-1,x-1,y+1,'sangue',2,cont=True),i.l(x+4,y-1,x+1,y+1,'sangue',2,cont=True),i.pt('sangue',(x-3,y+1),(x-2,y+2),(x+3,y+1),(x+2,y+2),t=1),i.px(x,y+1,RP['raio'][3])) for x,y in((4,1),(11,6),(4,11))],
hc_sanguinario_7=lambda i:([i.l(7.5+a*3,7.5+b*3,7.5+a*7.4,7.5+b*7.4,'sangue',3,cont=True,fim=1) for a,b in((1,0),(-1,0),(0,1),(0,-1),(.72,.72),(-.72,.72),(.72,-.72),(-.72,-.72))],i.disco(7.5,7.5,4,'sangue'),i.disco(7.5,7.5,2,'luz',False)),
hc_invocador_6=lambda i:(i.s('bandeira',5,1,'vazio','ouro'),i.disco(2.5,10.5,1.8,'vazio'),i.l(1,13,4,13,'vazio',1),i.disco(12.5,10.5,1.8,'vazio'),i.l(11,13,14,13,'vazio',1)),
hc_invocador_7=lambda i:([i.espv(x,y,h,'vazio' if x%2 else 'astral',cima=False) for x,y,h in((2,5,7),(6,1,8),(10,6,8),(13,2,7))],),
)
def _fle(i,x0,y0,x1,y1,pena='verde',haste='madeira',ponta='aco'):
    """uma flecha: haste, ponta e penas"""
    n=max(abs(x1-x0),abs(y1-y0));dx,dy=(x1-x0)/n,(y1-y0)/n;i.l(x0,y0,x1-dx,y1-dy,haste,3,cont=True);px,py=-dy,dx
    i.pt(ponta,(round(x1),round(y1)),t=4)
    if dx and dy:i.pt(ponta,(round(x1-dx),round(y1)),(round(x1),round(y1-dy)),t=3);i.pt(ponta,(round(x1-2*dx),round(y1)),(round(x1),round(y1-2*dy)),t=2);[i.pt(pena,(round(x0+k*dx-dx),round(y0+k*dy)),(round(x0+k*dx),round(y0+k*dy-dy)),t=3-k%2) for k in(0,1,2)]
    else:i.pt(ponta,(round(x1-dx+px),round(y1-dy+py)),(round(x1-dx-px),round(y1-dy-py)),t=3);[i.pt(pena,(round(x0+k*dx+px),round(y0+k*dy+py)),(round(x0+k*dx-px),round(y0+k*dy-py)),t=3-k%2) for k in(0,1,2)]
def _arc(i,x,y,r,cor='madeira'):
    """um arco de pé, com a corda à esquerda"""
    i.disco(x,y,r,cor,True,r-1.6,(290,70));i.l(x+r*.34,y-r*.94,x+r*.34,y+r*.94,'osso',3)
cada(
hc_arqueira_0=lambda i:(i.s('escudo',6,2,'aco'),_fle(i,0,15,15,0) if 0 else _fle(i,1,14,14,1)),
hc_arqueira_1=lambda i:(i.s('bota',1,6,'couro','ouro'),_fle(i,7,5,15,5),_fle(i,9,9,15,9),i.l(0,3,3,3,'lua',4),i.l(0,1,5,1,'lua',3)),
hc_arqueira_2=lambda i:(i.disco(7.5,7.5,7,'sangue',True,5.8),i.s('olho',3,5,'verde') if 0 else i.s('olho',3,5,'osso'),i.l(7,0,7,2,'sangue',4),i.l(7,13,7,15,'sangue',4),i.l(0,7,1,7,'sangue',4),i.l(14,7,15,7,'sangue',4)),
hc_arqueira_3=lambda i:(i.s('nuvem',2,0,'noite'),[_fle(i,x,y,x,y+7) for x,y in((3,6),(8,8),(13,6))]),
hc_arqueira_4=lambda i:[_fle(i,x,y,x+9,y) for x,y in((1,3),(5,8),(1,13))],
hc_arqueira_5=lambda i:(i.s('presa',3,3,'aco'),i.s('presa',3,8,'aco',fy=True),i.l(5,14,10,14,'pedra',2),i.pt('sangue',(7,7),(8,7),t=3)),
hc_arqueira_6=lambda i:([i.l(7.5+a*3,7.5+b*3,7.5+a*7,7.5+b*7,'luz',3) for a,b in((1,0),(-1,0),(0,1),(0,-1),(.7,.7),(-.7,-.7))],_fle(i,2,13,13,2,'luz','ouro','luz')),
hc_arqueira_7=lambda i:(i.s('asa',5,0,'gelo') if 0 else i.s('asa',4,0,'lua'),i.s('asa',-2,6,'verde')),
pa_arqueira_0=lambda i:(i.disco(6,9,6,'sangue'),i.disco(6,9,4,'lua',False),i.disco(6,9,2,'sangue',False),_fle(i,15,0,7,8)),
pa_arqueira_1=lambda i:(i.s('bota',7,6,'couro','ouro'),i.s('asa',-1,2,'lua')),
pa_arqueira_2=lambda i:(_fle(i,1,11,11,1),_fle(i,5,15,15,5)),
hc_vendaval_0=lambda i:(_arc(i,5,7.5,7),_fle(i,1,7,14,7)),
hc_vendaval_1=lambda i:(i.s('tornado',0,2,'gelo'),_fle(i,7,3,15,3),_fle(i,7,8,15,8),_fle(i,7,13,15,13)),
voc_atiradora=lambda i:(i.disco(7.5,7.5,7,'aco',True,5.4),i.l(7,1,7,14,'luz',3),i.l(1,7,14,7,'luz',3),i.disco(7.5,7.5,1.6,'sangue')),
voc_cacadora=lambda i:(i.s('fenix',3,3,'madeira','raio'),i.pt('verde',(1,3),(14,12),(13,2),t=3)),
)
cada(
hc_lutador_0=lambda i:(vento_(i,'raio',(0,3,4),(0,8,4),(0,13,4)),i.s('punho',4,0,'carne','sangue'),i.s('punho',8,7,'carne','sangue')),
hc_lutador_1=lambda i:(fissura(i,12),i.s('punho',4,2,'fogo','couro',fy=True),i.l(4,0,4,3,'fogo',3),i.l(11,0,11,3,'fogo',3),i.pt('raio',(1,9),(14,9),t=4)),
hc_lutador_2=lambda i:([i.l(x,2,x-3,13,'raio',4,cont=True,fim=2) for x in(6,10,14)],i.disco(3,3,2.4,'fogo'),i.pt('fogo',(1,8),(1,12),t=3)),
hc_lutador_3=lambda i:(i.disco(8,7.5,7.2,'fogo',True,5.8,(100,260)),i.s('punho',5,3,'raio','ouro'),vento_(i,'fogo',(0,4,3),(0,8,3),(0,12,3))),
hc_lutador_4=lambda i:(i.s('punho',4,5,'carne','sangue'),i.l(2,14,2,4,'raio',3,cont=True),i.l(13,14,13,4,'raio',3,cont=True),seta(i,5,0,'raio')),
hc_lutador_5=lambda i:(i.s('mao',5,6,'carne','sangue'),i.l(0,3,6,8,'raio',4,cont=True),i.disco(2.5,3,2.2,'pedra')),
hc_lutador_6=lambda i:([i.l(7.5+a*4,7.5+b*4,7.5+a*7,7.5+b*7,'luz',4,cont=True) for a,b in((1,0),(-1,0),(0,1),(0,-1),(.7,.7),(-.7,.7),(.7,-.7),(-.7,-.7))],i.s('mao',4,4,'luz','ouro')),
hc_lutador_7=lambda i:(i.disco(7.5,7.5,7.2,'fogo',True,5.6),i.s('punho',4,3,'carne','sangue'),i.pt('luz',(2,2),(13,2),(2,13),(13,13),t=4)),
pa_lutador_0=lambda i:(i.s('punho',0,6,'carne','couro'),i.s('punho',4,3,'carne','couro'),i.s('punho',8,0,'carne','couro')),
pa_lutador_1=lambda i:(i.s('peito',4,3,'carne'),i.disco(7.5,8,7.2,'raio',False,6.4,(20,160)),i.disco(7.5,8,7.2,'raio',False,6.4,(200,340))),
pa_lutador_2=lambda i:(i.s('caveira',4,5,'osso'),i.s('estrelinha',0,0,'raio',cont=False),i.s('estrelinha',10,0,'raio',cont=False)),
pa_lutador_3=lambda i:(i.s('coracao',4,6,'sangue'),i.s('punho',4,0,'carne','couro')),
pa_lutador_4=lambda i:(vento_(i,'lua',(0,5,5),(0,9,5)),i.s('punho',3,1,'gelo','gelo'),i.s('punho',8,6,'carne','couro')),
hc_punhos_tigre_0=lambda i:rasga(i,'sangue',(5,1,1,13),(10,1,6,14),(15,1,11,13)),
hc_punhos_tigre_1=lambda i:(i.s('pata',3,4,'raio'),vento_(i,'fogo',(0,3,4),(9,14,14))),
voc_monge=lambda i:(i.s('mao',4,4,'carne','luz'),i.disco(7.5,7.5,7.2,'luz',True,6.2)),
voc_pugilista=lambda i:(i.s('punho',4,3,'sangue','couro'),i.pt('raio',(1,2),(14,2),(1,8),(14,8),(7,0),t=4)),
tl_impacto=lambda i:(i.disco(7.5,8,7.2,'raio',False,6.4),i.disco(7.5,8,5.4,'raio',False,4.8),i.s('punho',4,4,'carne','couro')),
tl_demolidor=lambda i:(i.l(1,14,14,14,'pedra',2),i.pt('pedra',(2,12),(5,13),(10,13),(13,11),(12,3),(3,4),t=3),i.s('punho',4,2,'fogo','couro')),
tl_corpo_aco=lambda i:(i.s('peito',4,4,'aco'),i.disco(7.5,8,7.2,'aco',False,6.6)),
tl_nao_cai=lambda i:(i.s('coracao',4,3,'sangue'),i.l(1,14,14,14,'raio',4,cont=True),i.pt('luz',(2,1),(13,1),(2,9),(13,9),t=4)),
tl_fluxo=lambda i:(i.s('tornado',4,2,'gelo'),i.s('punho',7,6,'carne','couro')),
tl_ritmo=lambda i:(i.s('relogio',2,2,'ouro','raio'),i.s('punho',8,7,'carne','couro')),
)
_AROS=dict(monge=('luz',12,'gota'),pugilista=('fogo',8,'espinho'),berserker=('fogo',12,'espinho'),cavaleiro=('luz',8,'losango'),ceifador=('sombra',6,'foice'),duelista=('raio',4,'espada'),elementalista=('gelo',4,'gema'),cronomante=('astral',12,'traco'),
 paladino=('luz',16,'raio'),bastiao=('pedra',8,'ameia'),vampiro=('sangue',5,'foice'),hemomante=('sangue',9,'gota'),comandante=('vazio',6,'losango'),armeiro=('astral',10,'espada'),atiradora=('luz',4,'traco'),cacadora=('verde',8,'espinho'))
# ---------- talentos (5.5) ----------
cada(
tl_rolo=lambda i:(i.disco(7.5,7.5,6.4,'gelo',True,4.9,(40,330)),i.l(11,1,14,5,'gelo',3,cont=True),i.l(14,5,9,6,'gelo',3,cont=True),i.disco(7.5,7.5,2.2,'couro')),
tl_contra=lambda i:(i.s('escudo',1,2,'aco'),i.esp(7,12,6,'gelo',cabo=1),i.pt('luz',(13,2),(15,5),(10,1))),
tl_brasa=lambda i:(i.s('punho',4,6,'carne','couro'),i.s('chama',4,0,'fogo'),i.pt('fogo',(1,9),(14,8),(2,4),(13,3))),
tl_devastar=lambda i:(fissura(i,12),i.s('martelo',3,1,'fogo','madeira'),i.pt('raio',(1,10),(14,10),(3,8),(13,7))),
tl_ferro=lambda i:(i.s('peito',4,3,'aco'),i.pt('luz',(5,4),(6,5)),i.l(1,2,3,4,'sangue',3),i.l(14,2,12,4,'sangue',3),i.l(1,13,3,11,'sangue',3),i.l(14,13,12,11,'sangue',3)),
tl_revide=lambda i:(i.s('escudo',0,3,'pedra'),i.l(3,4,5,9,'carvao',0),i.esp(8,11,6,'sangue',cabo=2),i.pt('fogo',(14,3),(12,1))),
tl_carga=lambda i:(i.s('chifre',0,7,'osso','ouro'),i.disco(8,8,4,'raio',False,3.2,(5,85)),i.disco(8,8,6.6,'raio',False,5.8,(5,85)),seta(i,4,4,'raio')),
tl_executor=lambda i:(i.s('caveira',4,1,'osso'),i.s('machado',3,4,'sangue','madeira') if 0 else i.l(1,14,14,9,'sangue',3,cont=True),i.l(1,9,14,14,'sangue',4,cont=True)),
tl_rastro=lambda i:(vento_(i,'sombra',(0,4,6),(0,8,4),(0,12,6)),i.s('capuz',6,3,'noite','gelo')),
tl_fantasma=lambda i:(i.s('bota',1,6,'sombra','roxo'),i.s('bota',7,1,'lua','sombra'),i.pt('roxo',(13,12),(3,3),(14,14))),
tl_toxina=lambda i:(i.esp(3,12,8,'veneno',cabo=2),i.s('gota',10,8,'veneno')),
tl_praga=lambda i:(i.disco(7.5,8,6.8,'veneno',False,5.8),i.s('caveira',4,3,'osso'),i.pt('veneno',(1,1),(14,2),(0,14),(15,13))),
tl_gemeos=lambda i:(i.esp(2,12,7,'aco',cabo=1),i.esp(6,13,7,'sombra',cabo=1)),
tl_milcortes=lambda i:rasga(i,'lua',(13,0,4,9),(15,4,6,13),(9,0,0,9),(3,3,12,12),(1,7,8,14)),
tl_sobrecarga=lambda i:(i.disco(7.5,8,5.4,'roxo'),i.s('raio_',4,3,'raio'),i.pt('roxo',(1,2),(14,3),(1,14),(14,13))),
tl_centelha=lambda i:(i.disco(3,12,2.6,'raio'),i.disco(12.5,3,2.6,'astral'),i.l(5,10,7,7,'raio',4,cont=True),i.l(7,7,9,8,'raio',4,cont=True),i.l(9,8,11,5,'raio',4,cont=True)),
tl_eco=lambda i:(i.s('ampulheta',1,2,'astral','ouro'),i.s('ampulheta',8,5,'gelo','ouro')),
tl_mente=lambda i:(i.s('cerebro',3,4,'rosa','carne'),i.disco(7.5,8,7.2,'gelo',False,6.6,(20,160)),i.pt('gelo',(7,0),(1,4),(14,4))),
tl_manto=lambda i:(i.disco(7.5,7.5,7,'gelo',True,5.8),i.s('gota',5,4,'agua')),
tl_nova=lambda i:(i.s('floco',3,3,'gelo'),i.disco(7.5,7.5,7.4,'agua',False,6.7)),
tl_julgamento=lambda i:(i.espv(7,9,8,'luz',cima=False,larga=True),i.l(1,2,4,2,'luz',3),i.l(11,2,14,2,'luz',3)) if 0 else (i.s('martelo',3,2,'luz','ouro'),i.pt('luz',(1,3),(14,3),(2,12),(13,12)),i.s('coracao',0,8,'rosa') if 0 else i.pt('rosa',(7,14),(8,14))),
tl_vingadora=lambda i:(i.disco(7.5,7.5,3,'luz'),[i.l(7.5+a*4.4,7.5+b*4.4,7.5+a*7,7.5+b*7,'luz',4,cont=True) for a,b in((1,0),(-1,0),(0,1),(0,-1),(.7,.7),(-.7,.7),(.7,-.7),(-.7,-.7))]) if 0 else (i.s('estrela',4,4,'luz'),i.disco(7.5,7.5,7.2,'luz',True,6.2)),
tl_baluarte=lambda i:(i.s('escudo',0,4,'aco'),i.s('escudo',8,4,'aco'),i.s('escudo',4,2,'ouro')),
tl_inquebravel=lambda i:(i.s('torre',4,2,'aco'),i.l(0,3,4,6,'sangue',3),i.pt('luz',(12,3),(13,2),(14,4)),i.l(15,12,11,9,'sangue',3)),
tl_comunhao=lambda i:(i.s('calice',4,5,'luz','ouro'),i.s('coracao',4,0,'rosa')),
tl_fe=lambda i:(i.s('chama',4,4,'luz'),i.s('coroa',4,0,'ouro','luz') if 0 else i.disco(7.5,2.5,5,'luz',False,4.2,(0,360)) if 0 else i.pt('luz',(7,1),(8,1),(2,6),(13,6),(3,3),(12,3))),
tl_hemorragia=lambda i:(rasga(i,'sangue',(12,1,3,8)),i.s('gota',1,8,'sangue'),i.s('gota',8,8,'sangue')),
tl_frenesi=lambda i:(i.s('olho',3,2,'sangue') if 0 else i.s('presa',3,3,'sangue') ,i.s('gota',5,8,'sangue'),i.pt('fogo',(1,2),(14,2),(1,12),(14,12))),
tl_pacto=lambda i:(i.s('livro',4,4,'sangue','osso'),i.l(1,14,14,1,'osso',3) if 0 else i.s('gota',9,8,'sangue')),
tl_negro=lambda i:(i.s('coracao',4,4,'noite'),i.disco(7.5,7.5,7,'sangue',True,6)),
tl_colheita=lambda i:(i.s('foice',3,2,'sangue','madeira'),i.s('caveira',0,7,'osso') if 0 else i.pt('sangue',(12,12),(10,14),(14,10))),
tl_renascido=lambda i:(i.s('fenix',2,3,'sangue','raio'),i.pt('sangue',(1,1),(14,13),(13,1),t=3)),
tl_vanguarda=lambda i:(i.s('elmo',3,3,'vazio','aco'),i.l(1,1,1,14,'madeira',3,cont=True),i.pt('aco',(1,0),(1,1))),
tl_exercito=lambda i:(i.s('caveira',0,5,'vazio') if 0 else i.s('elmo',0,5,'pedra','vazio'),i.s('elmo',6,2,'vazio','luz')),
tl_fiel=lambda i:(i.espv(7,11,10,'vazio',larga=True),i.disco(7.5,7.5,7.2,'vazio',False,6.6,(30,150)),i.disco(7.5,7.5,7.2,'vazio',False,6.6,(210,330))),
tl_chuva=lambda i:(i.espv(3,4,7,'vazio',cima=False),i.espv(11,4,7,'vazio',cima=False),i.espv(7,6,8,'aco',cima=False)),
tl_elo=lambda i:(i.s('corrente',3,3,'vazio'),i.s('coracao',0,0,'rosa') if 0 else i.pt('vazio',(1,1),(14,14),(13,2),(2,13))),
tl_chamado=lambda i:(i.s('chifre',1,6,'vazio','ouro'),i.disco(8,8,4,'vazio',False,3.2,(5,85)),i.disco(8,8,6.6,'vazio',False,5.8,(5,85))),
tl_carregado=lambda i:(i.disco(4,11,4,'raio',False,3),_fle(i,2,13,14,1,'verde','madeira','raio'),i.pt('raio',(1,6),(9,14),(13,6))),
tl_explosiva=lambda i:(i.disco(10.5,5,4.4,'fogo'),_fle(i,1,14,10,5,'verde','madeira','aco'),i.pt('fogo',(15,10),(5,0),(15,0))),
tl_pes=lambda i:(i.s('bota',5,5,'couro','madeira'),i.s('asa',0,0,'verde')),
tl_falcao=lambda i:(i.s('fenix',4,0,'madeira','raio'),_fle(i,0,15,6,9,'verde')),
tl_marca=lambda i:(i.disco(7.5,7.5,7,'verde',True,5.8),i.disco(7.5,7.5,3.4,'verde',True,2.4),i.disco(7.5,7.5,1,'sangue'),i.pt('verde',(7,0),(7,15),(0,7),(15,7),t=3)),
hc_especialista_0=lambda i:(vento_(i,'verde',(0,5,5),(0,9,6),(1,13,5)),i.esp(6,10,7,'veneno',cabo=2)),
hc_especialista_1=lambda i:(i.s('bota',7,5,'couro','madeira'),i.l(1,5,6,2,'verde',3,cont=True),i.l(1,5,4,8,'verde',3,cont=True),i.l(1,5,6,6,'verde',4)),
hc_especialista_2=lambda i:([i.l(7,14,x,y,'verde',2,cont=True) for x,y in((1,6),(3,2),(7,0),(11,2),(14,6))],[i.l(7+(x-7)*.55,14+(y-14)*.55,x,y,'aco',4) for x,y in((1,6),(3,2),(7,0),(11,2),(14,6))],i.disco(7,14,1.2,'couro')),
hc_conjurador_0=lambda i:(i.l(1,14,10,5,'agua',2,fim=1),i.l(0,8,6,2,'agua',2,fim=1),i.l(8,15,14,9,'agua',2,fim=1),i.disco(10.5,4.5,2.2,'agua'),i.disco(6.5,1.8,1.6,'gelo'),i.disco(14,8.5,1.6,'gelo')),
hc_conjurador_1=lambda i:(i.disco(7.5,7.5,7.2,'agua',False,6.3),i.disco(7.5,7.5,4.6,'agua',False,3.8),i.disco(7.5,7.5,2,'gelo')),
hc_conjurador_2=lambda i:(i.s('mao',4,6,'carne','agua'),i.disco(7.5,3,2.4,'agua'),i.pt('agua',(2,5),(13,5),(3,1),(12,1),t=3)),
pa_especialista_0=lambda i:(i.disco(9,6,5,'sangue',True,3.9),i.disco(9,6,1.6,'sangue'),i.esp(4,12,4,'aco',cabo=2)),
pa_especialista_1=lambda i:(i.s('olho',3,2,'verde'),i.s('bota',4,8,'couro','madeira')),
pa_conjurador_0=lambda i:(i.disco(7.5,13,6.5,'agua',False,5,(0,180)),i.s('gota',4,3,'agua'),i.pt('agua',(2,4),(12,3),t=3)),
pa_conjurador_1=lambda i:(i.s('olho',3,6,'agua'),i.disco(7.5,8,7.2,'astral',False,6.5,(20,160)),i.disco(7.5,8,7.2,'astral',False,6.5,(200,340))),
pa_arcano_3=lambda i:(i.disco(5,8,4.4,'roxo',False,3.5),i.disco(10,8,4.4,'astral',False,3.5),i.pt('luz',(7,8),(8,8),(7,7),(8,7))),
pa_arcano_4=lambda i:(i.s('escudo',4,3,'astral'),i.s('estrelinha',5,5,'luz',cont=False),i.disco(7.5,7.5,7.3,'roxo',False,6.7,(30,150))),
pa_guardiao_3=lambda i:(i.s('escudo',0,3,'ouro'),i.s('escudo',8,3,'ouro'),i.s('coracao',4,7,'sangue')),
pa_guardiao_4=lambda i:(i.s('escudo',1,5,'aco'),i.s('punho',8,2,'carne','ouro'),i.pt('luz',(7,1),(15,1),(7,13),t=4)),
pa_sanguinario_3=lambda i:(rasga(i,'sangue',(11,0,3,8)),i.s('gota',2,8,'sangue'),i.pt('sangue',(11,8),(11,10),(11,13),(9,11),t=3)),
pa_sanguinario_4=lambda i:(i.s('fenix',2,3,'sangue','raio'),i.s('coracao',8,8,'sangue') if 0 else i.pt('rosa',(1,2),(14,2),(14,13))),
pa_invocador_3=lambda i:(i.s('coracao',4,6,'vazio'),i.espv(3,5,5,'vazio',cima=False,cabo=1),i.espv(11,5,5,'vazio',cima=False,cabo=1)),
pa_invocador_4=lambda i:(i.s('coroa',4,0,'ouro','vazio'),i.espv(3,13,6,'vazio',cabo=1),i.espv(7,14,8,'vazio',cabo=1),i.espv(11,13,6,'vazio',cabo=1)),
pa_arqueira_3=lambda i:(i.disco(9.5,6,5.4,'verde',True,4.3),i.disco(9.5,6,1.6,'sangue'),_fle(i,0,15,8,7,'verde')),
pa_arqueira_4=lambda i:(i.s('asa',0,0,'madeira'),i.s('olho',5,9,'raio')),
pa_guerreiro_4=lambda i:(i.esp(3,12,8,'sangue',cabo=2),i.esp(12,12,8,'fogo',fx=-1,cabo=2),i.s('gota',4,8,'sangue')),
pa_assassino_4=lambda i:(i.s('caveira',4,1,'osso'),rasga(i,'sangue',(14,4,3,15))),
hab_furia=lambda i:(i.s('chama',1,5,'fogo'),i.s('chama',8,2,'sangue')),
hab_sombra=lambda i:(i.s('capuz',0,0,'noite','roxo'),i.esp(8,12,5,'sombra',cabo=2)),
hab_flecha=lambda i:(i.disco(10,5.5,4.6,'sangue',True,3.5),i.pt('sangue',(10,5),(10,6)),_fle(i,0,15,10,5,'lua')),
hab_comando=lambda i:(i.s('bandeira',5,1,'vazio','ouro'),i.espv(2,12,7,'vazio',cabo=2)),
hab_magia=lambda i:(i.s('livro',4,6,'roxo','osso'),i.s('estrela',4,0,'astral')),
hab_cura=lambda i:(i.s('coracao',4,4,'verde'),i.l(7,6,7,10,'luz',4),i.l(5,8,9,8,'luz',4)),
hab_espinhos=lambda i:(i.s('escudo',4,5,'aco'),i.s('espinho',3,0,'verde') if 0 else [i.l(x,4,x,0+abs(x-7)//3,'verde',3,cont=True) for x in(4,7,10)]),
tl_matilha=lambda i:(i.s('lobo',0,5,'pedra'),i.s('lobo',7,1,'madeira')))
def brasao(n):
    """128x64: o aro que gira à esquerda e o emblema com asas à direita, em pixel art"""
    c,q,f=_AROS[n];P=RP[c];o=_n.zeros((64,128,4),_n.uint8);y,x=_n.mgrid[0:64,0:64]+.5;dx,dy=x-32,y-32;r=_n.hypot(dx,dy);g=(_n.degrees(_n.arctan2(dy,dx))+360)%360;v=360/q;k=(g+v/2)%v-v/2 # ângulo até o enfeite mais perto
    def por(m,cor,a=255):o[:,:64][m]=tuple(cor)+(a,)
    por((r<24.5)&(r>=21),P[1]);por((r<23.6)&(r>=22),P[3]);por((r<19.6)&(r>=18.6),P[2])
    s=_n.radians(k)*r # distância de lado até o raio do enfeite
    if f=='espinho':m=(r>=23)&(r<31)&(abs(s)<(31-r)*.32)
    elif f=='losango':m=abs(s)+abs(r-26.5)<4.4
    elif f=='foice':m=(r>=22)&(r<31)&(abs(s-(r-22)**2*.09+2)<1.5+(31-r)*.14)
    elif f=='espada':m=(r>=17)&(r<31.5)&(abs(s)<_n.where(r>29,31.5-r,1.6))|(abs(r-20)<1)&(abs(s)<3.4)
    elif f=='gema':m=_n.hypot(s,r-26.5)<4.6
    elif f=='traco':m=(r>=24)&(r<29)&(abs(s)<1.1)
    elif f=='raio':m=(r>=24)&(r<_n.where(((g+v/2)//v)%2==0,31.5,28))&(abs(s)<1.2)
    elif f=='ameia':m=(r>=24)&(r<29)&(abs(s)<3.2)
    else:m=_n.hypot(s,r-26)<3.2-.35*_n.clip(r-26,0,9)
    por(m,P[2]);por(m&(s<0),P[3]);
    cheio=o[:,:64,3]>0;b=_n.zeros_like(cheio)
    for a_,b_ in((1,0),(-1,0),(0,1),(0,-1)):b|=_n.roll(cheio,(a_,b_),(0,1))
    por(b&~cheio,P[0],230)
    if n=='elementalista': # cada gema com a sua cor
        for w_,e in enumerate(('raio','verde','fogo','gelo')):
            z=(abs((g-w_*90+180)%360-180)<20)&(_n.hypot(s,r-26.5)<4.6);o[:,:64][z]=tuple(RP[e][2])+(255,);z&=(s<0);o[:,:64][z]=tuple(RP[e][3])+(255,)
    e=_n.kron(SB['voc_'+n],_n.ones((2,2,1),_n.uint8));o[16:48,80:112]=e;return _I.fromarray(o)
exec(open(__import__('os').path.dirname(__import__('os').path.abspath(__file__))+'/teclas.py',encoding='utf-8').read())
def salvar_simbolos():
    for k,a in SB.items():png(_I.fromarray(a),f'textures/habilidade/{k}.png')
    for n in _AROS:png(brasao(n),f'textures/brasao/{n}.png')
