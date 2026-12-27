# Texturas dos ataques desenhados no mundo e as poses de quem ataca. Usado por porta.py
_G='textures/golpe/'
def _im(a):return Image.fromarray(np.clip(a,0,255).astype(np.uint8))
def _branco(al,k=None):
    o=np.zeros((*al.shape,4));o[...,:3]=255 if k is None else k[...,None]*255;o[...,3]=al*255;return _im(o)
_rg=random.Random(23);_nr=np.random.RandomState(23)
def _polar(n):
    y,x=np.mgrid[0:n,0:n]+.5;x,y=x-n/2,y-n/2;return np.hypot(x,y)/(n/2),np.degrees(np.arctan2(y,x))%360,x,y
# aviso: anel duplo com marcas; o miolo é outro desenho, que enche até a hora do golpe
R_g,A_g,X_g,Y_g=_polar(96)
_a=((R_g>.93)&(R_g<.995))*1.+((R_g>.80)&(R_g<.835))*.85+((R_g>.835)&(R_g<.93)&((A_g%15)<4.5))*.75+((R_g>.70)&(R_g<.80)&((A_g%45)<5))*.9
for q in range(4): # quatro setas apontando para dentro
    t=(A_g-q*90-22.5+180)%360-180;_a=np.maximum(_a,((R_g>.52)&(R_g<.70)&(np.abs(t)<(R_g-.52)*70))*.9)
png(_branco(np.clip(_a,0,1)),_G+'aviso.png')
png(_branco(np.where(R_g<.985,.30+.5*np.clip((R_g-.55)/.45,0,1)**2+.08*(((X_g+Y_g).astype(int)//4)%2==0),0)),_G+'miolo.png')
# feixe: estrias verticais que correm
_f=np.zeros((64,16))
for x in range(16):
    b=1-abs(x-7.5)/8;ph=_rg.random()*64
    for y in range(64):_f[y,x]=.35+.65*b*(.6+.4*math.sin((y+ph)*2*math.pi/(16 if x%2 else 32)))+(_rg.random()<.07)*.35
png(_branco(np.clip(_f,0,1),np.clip(.72+_f*.4,0,1)),_G+'feixe.png')
# rasgo: a faixa do corte; u = começo -> fim, v = fio -> dentro
_v,_u=np.mgrid[0:16,0:64];_l=1-(_v/15.);_c=np.clip(_l**.7*(1.05-.55*np.abs(_u/63.-.5)*2),0,1);_c*=np.where((_v>5)&(((_u*7+_v*13)%11)<(_v-5)*.9),.25,1);_c[0]=1;_c[1]=1
png(_branco(_c,np.where(_v<3,1,np.where(_v<7,.9,.72))),_G+'rasgo.png')
# rachadura com o fundo aceso
_k=np.zeros((64,64));
for i in range(9):
    a=a0=i*2*math.pi/9+_rg.uniform(-.15,.15);x=y=32.
    for s in range(_rg.randint(20,30)):
        a=a0+(a-a0)*.7+_rg.uniform(-.7,.7);x+=math.cos(a);y+=math.sin(a);l=1 if s>12 else 2
        for dx in range(l):
            for dy in range(l):
                if 0<=int(x)+dx<64 and 0<=int(y)+dy<64:_k[int(y)+dy,int(x)+dx]=1
        if s%7==6:
            b=a+_rg.choice((-1,1))*.9;px,py=x,y
            for _ in range(6):
                px+=math.cos(b);py+=math.sin(b)
                if 0<=int(px)<64 and 0<=int(py)<64:_k[int(py),int(px)]=1
_viz=np.zeros_like(_k)
for dx,dy in((1,0),(-1,0),(0,1),(0,-1)):_viz=np.maximum(_viz,np.roll(np.roll(_k,dx,1),dy,0))
_o=np.zeros((64,64,4));_o[...,:3]=np.where(_k[...,None]>0,255,30);_o[...,3]=np.where(_k>0,255,np.where(_viz>0,190,0));png(_im(_o),_G+'rachadura.png')
# disco do buraco negro: braços em espiral
R2,A2,_,_=_polar(96);_s=(np.sin(np.radians(A2*3)+R2*11)+1)/2;_d=np.where((R2>.34)&(R2<.98),np.clip(_s*1.3-.25,0,1)*np.clip((1-R2)*2.4,0,1)+((R2<.42)*.9),0);png(_branco(np.clip(_d,0,1),np.clip(.6+_s*.5,0,1)),_G+'disco.png')
# cúpula: escamas em losango
_yy,_xx=np.mgrid[0:32,0:32];_h=np.minimum((_xx+_yy)%16,(_xx-_yy)%16);png(_branco(np.where(_h<1,1,np.where(_h<3,.5,.16))),_G+'cupula.png')
# coroa do eclipse, seta do caminho, corrente, grade, morcego, garra, mordida
R3,A3,_,_=_polar(128);_ra=.52+.30*np.abs(np.sin(np.radians(A3*6)))**6+.13*np.abs(np.sin(np.radians(A3*14+20)))**4;png(_branco(np.where(R3<.47,0,np.where(R3<.53,1,np.where(R3<_ra,np.clip((_ra-R3)/.22,0,1)**.8,0)))),_G+'coroa.png')
_t=np.zeros((32,32))
for y in range(32):
    for x in range(32):
        d=(y+abs(x-15.5)*.8)%16;_t[y,x]=.95 if d<3.4 else .16
_t[:,:2]=1;_t[:,-2:]=1;png(_branco(_t),_G+'seta.png')
png(_pix(['.......kk.......','......kyyk......','......kyyk......','.....kywyok.....','kkkkkkywyokkkkkk','kyyyyywwyyoooook','.kywwwwwyyyyook.','..kywwwyyyyook..','...kywyyyyook...','...kywyyyyook...','..kywyyyyyyook..','..kyyyyooyyyok..','.kyyyookkooyook.','.kyook....kooqk.','.kkk........kkk.','................'],k='5a3208',y='ffd23a',w='fff6c0',o='f09a1c',q='c46a10'),_G+'estrela.png')
png(_pix(['..................','.......kk.........','......kyyk....k...','..kkkkkywykkkkyk..','..kyyywwyyyooyk...','...kywwwyyyook....','....kywyyyook.....','....kywyyyyok.....','...kyyyokoyyyk....','...kyokkkkkoyk....','...kkkkwwwwkkk....','...kwwwwwwwwwwk...','..kwwkkwwwwkkwwk..','..kwwkwkwwkwkwwk..','..kwwwwwwwwwwwwk..','...kwwwkkkkwwwk...','....kkwwwwwwkk....','......kkkkkk......'],k='3a2410',y='ffd23a',w='f4d9b0',o='f09a1c'),'textures/mob_effect/atordoado.png')
png(_pix(['..................','..kkkkkkkkkkkkkk..','..kwwwwwwbbbbbbk..','..kwaaaaabbbbbck..','..kwaaaaabbbbbck..','..kwaawwwwwwbbck..','..kwaawyyyywbbck..','..kwaawyyyywbbck..','..kwaaawyywbbbck..','..kwaaaawwbbbbck..','..kwaaaaabbbbbck..','...kwaaaabbbbck...','...kwaaaabbbbck...','....kwaaabbbck....','.....kwaabbck.....','......kwabck......','.......kkkk.......','..................'],k='12263c',w='e8f6ff',a='8fd0ff',b='5aa6e4',c='2f6ea8',y='ffd23a'),'textures/mob_effect/firme.png')
png(_pix(['..aabb..','.a....b.','.a....b.','.a....c.','.b....c.','..bbcc..','...ab...','...ab...','...bc...','...bc...','...bc...','...bc...'],a='f0f4ff',b='9aa4b8',c='4a5264'),_G+'corrente.png')
png(_pix(['a......b......a','aa....abb....aa','.aaa..abb..aaa.','..aaaaabbaaaa..','...aaaabbaaa...','....aaabbaa....','......bab......','......c.c......'],a='241a2c',b='4a3454',c='ff4050'),_G+'morcego_0.png')
png(_pix(['.......b.......','......abb......','......abb......','..aaaaabbaaaa..','.aaaaaabbaaaaa.','aaa..aabba..aaa','a.....bab.....a','......c.c......'],a='241a2c',b='4a3454',c='ff4050'),_G+'morcego_1.png')
_g=np.zeros((32,32));_gk=np.ones((32,32))
for i in range(4):
    for y in range(2+i%2*2,30-i%2*2):
        c=5+i*7+math.sin(y/31*math.pi)*3.2-1.6;l=2.3*math.sin((y-1)/30*math.pi)**.7
        for x in range(32):
            d=abs(x-c)
            if d<l:_g[y,x]=1;_gk[y,x]=1 if d<l*.45 else .72
png(_branco(_g,_gk),_G+'garra.png')
_m=np.zeros((48,48));_mk=np.ones((48,48))
for cima in(1,-1): # duas arcadas curvas com presas de tamanhos diferentes
    for x in range(2,46):
        b=3+((x-23.5)/23.5)**2*7;y=int(round(b if cima>0 else 47-b))
        for q in range(2):_m[y+cima*q,x]=1;_mk[y+cima*q,x]=.42
    for cx,alt,lar in((5,9,2.4),(12,17,3.4),(19,11,2.5),(23.5,8,1.9),(28,11,2.5),(35,17,3.4),(42,9,2.4)):
        b=4+((cx-23.5)/23.5)**2*7
        for k in range(alt):
            l=lar*(1-k/alt)**.8;y=int(round(b+k if cima>0 else 47-b-k))
            for x in range(48):
                d=x-cx
                if abs(d)<=max(l,.5):_m[y,x]=1;_mk[y,x]=1 if -l*.7<d<l*.25 else .66
png(_branco(_m,_mk),_G+'mordida.png')
# material das pontas que saem do chão, um por elemento
MAT=dict(fogo=('brilho','fff0a0','ff6a10'),gelo=('cristal','f4fdff','5cc0f4'),raio=('cristal','ffffff','ffd21c'),agua=('cristal','d8f6ff','2c8ee8'),vento=('cristal','ffffff','9cdcd0'),terra=('pedra','8a6a48'),veneno=('madeira','4c8a1c'),luz=('cristal','ffffff','ffd860'),sombra=('cristal','6a3cb8','1a0e30'),
 sangue=('cristal','ff6a70','8a0c1c'),astral=('cristal','ffffff','7a94f8'),vazio=('cristal','40e0c8','06201e'),wither=('metal','5a6470','1c2026'),dragao=('cristal','ffc8ff','8a34d0'),caos=('cristal','ffd0f8','c04dff'),supremo=('cristal','fff4d0','a850ff'),trindade=('metal','ffe08a','a8741c'))
for e,t in MAT.items():png(Image.fromarray(np.vstack([pele(t,'north',16,16,_rg)])),_G+f'm_{e}.png')
_mg=np.asarray(pele(('pedra','3a2420'),'north',16,16,_rg)).copy()
for i in range(3):
    x,y=_rg.randrange(16),0
    while y<16:_mg[y,x]=(255,_rg.choice((120,170,220)),40,255);y+=1;x=(x+_rg.choice((-1,0,0,1)))%16
png(Image.fromarray(_mg),_G+'m_meteoro.png');png(Image.fromarray(np.zeros((8,8,4),np.uint8)+np.array([6,4,12,255],np.uint8)),_G+'m_nada.png')
# ---------- poses de ataque ----------
def _q(**k):return {a.replace('_','.',1)[1:] if a[0]=='t' else a:v for a,v in k.items()}
def _rot(*l):return {'rotation':{str(float(t)):list(v) for t,*v in l}}
def _mov(o,*l):o['position']={str(float(t)):list(v) for t,*v in l};return o
Z=(0,0,0)
POSE=dict(
 # tonto: joga a cabeça para trás, desaba para a frente e balança até se levantar (4 s)
 tonto=dict(corpo=_mov(_rot((0,*Z),(.18,-24,0,0),(.55,30,0,5),(1.1,26,0,-6),(1.7,31,0,6),(2.3,26,0,-6),(2.9,31,0,5),(3.4,28,0,0),(4.0,*Z)),(0,*Z),(.18,0,1,2),(.55,0,-3,-2),(3.4,0,-3,-2),(4.0,*Z)),
  cabeca=_rot((0,*Z),(.18,-34,0,0),(.55,34,14,0),(1.1,30,-18,6),(1.7,36,18,-6),(2.3,30,-18,6),(2.9,36,14,-4),(3.4,20,0,0),(4.0,*Z)),
  braco_direito=_rot((0,*Z),(.18,-70,0,60),(.55,-34,0,6),(1.7,-26,0,12),(2.9,-34,0,6),(3.4,-30,0,8),(4.0,*Z)),braco_esquerdo=_rot((0,*Z),(.18,-70,0,-60),(.55,-30,0,-6),(1.7,-38,0,-12),(2.9,-30,0,-6),(3.4,-30,0,-8),(4.0,*Z)),
  perna_direita=_rot((0,*Z),(.55,-24,0,4),(3.4,-24,0,4),(4.0,*Z)),perna_esquerda=_rot((0,*Z),(.55,16,0,-4),(3.4,16,0,-4),(4.0,*Z)),arma=_rot((0,*Z),(.55,34,0,0),(3.4,34,0,0),(4.0,*Z)),
  capa=_rot((0,*Z),(.18,30,0,0),(.6,-6,0,0),(3.4,-4,0,0),(4.0,*Z)),queixo=_rot((0,*Z),(.55,30,0,0),(3.2,26,0,0),(4.0,*Z)),asa_d=_rot((0,*Z),(.18,0,-40,0),(.6,0,30,24),(3.4,0,30,24),(4.0,*Z)),asa_e=_rot((0,*Z),(.18,0,40,0),(.6,0,-30,-24),(3.4,0,-30,-24),(4.0,*Z)),garra_d=_rot((0,*Z),(.6,26,0,0),(3.4,26,0,0),(4.0,*Z)),garra_e=_rot((0,*Z),(.6,26,0,0),(3.4,26,0,0),(4.0,*Z))),
 # cura: braços abertos para o alto, corpo subindo e descendo com a respiração (5 s)
 cura=dict(corpo=_mov(_rot((0,*Z),(.4,-10,0,0),(1.4,-14,0,0),(2.4,-10,0,0),(3.4,-14,0,0),(4.5,-10,0,0),(5.0,*Z)),(0,*Z),(.5,0,1,0),(1.4,0,3,0),(2.4,0,1.5,0),(3.4,0,3,0),(4.5,0,1,0),(5.0,*Z)),cabeca=_rot((0,*Z),(.5,-26,0,0),(4.5,-26,0,0),(5.0,*Z)),
  braco_direito=_rot((0,*Z),(.5,-34,0,74),(1.4,-46,0,92),(2.4,-34,0,78),(3.4,-46,0,92),(4.5,-34,0,74),(5.0,*Z)),braco_esquerdo=_rot((0,*Z),(.5,-34,0,-74),(1.4,-46,0,-92),(2.4,-34,0,-78),(3.4,-46,0,-92),(4.5,-34,0,-74),(5.0,*Z)),
  capa=_rot((0,*Z),(.6,24,0,0),(1.6,14,0,0),(2.6,26,0,0),(3.6,14,0,0),(4.5,20,0,0),(5.0,*Z)),queixo=_rot((0,*Z),(.5,24,0,0),(4.5,24,0,0),(5.0,*Z)),asa_d=_rot((0,*Z),(.5,0,34,-16),(4.5,0,34,-16),(5.0,*Z)),asa_e=_rot((0,*Z),(.5,0,-34,16),(4.5,0,-34,16),(5.0,*Z)),garra_d=_rot((0,*Z),(.5,-40,24,0),(4.5,-40,24,0),(5.0,*Z)),garra_e=_rot((0,*Z),(.5,-40,-24,0),(4.5,-40,-24,0),(5.0,*Z))),
 corte=dict(arma=_rot((0,*Z),(.6,-14,0,0),(.95,78,0,0),(1.25,74,0,0),(1.8,*Z)),braco_direito=_rot((0,*Z),(.45,-95,55,20),(.7,-100,68,25),(.95,-88,-58,0),(1.25,-70,-66,0),(1.8,*Z)),braco_esquerdo=_rot((0,*Z),(.5,20,0,-28),(.95,-30,0,-40),(1.8,*Z)),
  corpo=_mov(_rot((0,*Z),(.6,-6,34,0),(.95,14,-38,0),(1.3,10,-34,0),(1.8,*Z)),(0,*Z),(.6,0,0,1.5),(.95,0,-.8,-3),(1.8,*Z)),perna_direita=_rot((0,*Z),(.6,16,0,0),(.95,-22,0,0),(1.8,*Z)),perna_esquerda=_rot((0,*Z),(.6,-14,0,0),(.95,20,0,0),(1.8,*Z)),
  garra_d=_rot((0,*Z),(.6,-30,30,0),(.95,-60,-30,0),(1.8,*Z)),asa_d=_rot((0,*Z),(.6,0,26,0),(.95,0,-20,0),(1.8,*Z)),asa_e=_rot((0,*Z),(.6,0,-26,0),(.95,0,20,0),(1.8,*Z))),
 giro=dict(corpo=_mov(_rot((0,*Z),(.6,8,48,0),(.95,10,56,0),(1.45,6,-664,0),(1.7,4,-720,0),(2.0,0,-720,0)),(0,*Z),(.8,0,-2,0),(1.2,0,1,0),(2.0,*Z)),braco_direito=_rot((0,*Z),(.6,-20,0,70),(.95,-10,0,88),(1.6,-10,0,88),(2.0,*Z)),braco_esquerdo=_rot((0,*Z),(.6,-20,0,-70),(.95,-10,0,-88),(1.6,-10,0,-88),(2.0,*Z)),
  capa=_rot((0,*Z),(.9,8,0,0),(1.3,46,0,0),(1.7,30,0,0),(2.0,*Z))),
 pisao=dict(corpo=_mov(_rot((0,*Z),(.7,-16,0,0),(1.05,-18,0,0),(1.2,24,0,0),(1.5,20,0,0),(2.0,*Z)),(0,*Z),(.7,0,3,0),(1.05,0,4,0),(1.2,0,-3,-1),(1.5,0,-2.5,-1),(2.0,*Z)),braco_direito=_rot((0,*Z),(.7,-160,0,14),(1.05,-176,0,16),(1.2,-48,0,-6),(1.55,-42,0,-6),(2.0,*Z)),braco_esquerdo=_rot((0,*Z),(.7,-160,0,-14),(1.05,-176,0,-16),(1.2,-48,0,6),(1.55,-42,0,6),(2.0,*Z)),
  perna_direita=_rot((0,*Z),(.7,-52,0,0),(1.05,-58,0,0),(1.2,-8,0,0),(2.0,*Z)),cabeca=_rot((0,*Z),(.8,-20,0,0),(1.2,16,0,0),(2.0,*Z)),queixo=_rot((0,*Z),(.8,30,0,0),(1.3,34,0,0),(2.0,*Z))),
 investida=dict(arma=_rot((0,*Z),(.78,-20,0,0),(.92,84,0,0),(1.5,82,0,0),(1.9,*Z)),corpo=_mov(_rot((0,*Z),(.55,-16,16,0),(.78,-18,18,0),(.9,32,-6,0),(1.5,30,-6,0),(1.9,*Z)),(0,*Z),(.6,0,-2.5,3),(.9,0,-1,-3),(1.5,0,-1,-3),(1.9,*Z)),braco_direito=_rot((0,*Z),(.6,46,0,24),(.78,54,0,26),(.92,-104,-12,0),(1.5,-100,-12,0),(1.9,*Z)),braco_esquerdo=_rot((0,*Z),(.6,-40,0,-10),(.92,52,0,-22),(1.5,50,0,-22),(1.9,*Z)),
  perna_direita=_rot((0,*Z),(.6,-30,0,0),(.92,44,0,0),(1.5,40,0,0),(1.9,*Z)),perna_esquerda=_rot((0,*Z),(.6,24,0,0),(.92,-46,0,0),(1.5,-42,0,0),(1.9,*Z)),capa=_rot((0,*Z),(.7,4,0,0),(.95,52,0,0),(1.5,48,0,0),(1.9,*Z)),asa_d=_rot((0,*Z),(.7,0,-24,10),(.95,0,44,-20),(1.5,0,40,-20),(1.9,*Z)),asa_e=_rot((0,*Z),(.7,0,24,-10),(.95,0,-44,20),(1.5,0,-40,20),(1.9,*Z)),
  queixo=_rot((0,*Z),(.7,26,0,0),(1.5,30,0,0),(1.9,*Z))),
 feixe=dict(arma=_rot((0,*Z),(.5,60,0,0),(1.6,64,0,0),(2.0,*Z)),braco_direito=_rot((0,*Z),(.5,-84,-20,0),(1.6,-90,-14,0),(2.0,*Z)),braco_esquerdo=_rot((0,*Z),(.5,-84,20,0),(1.6,-90,14,0),(2.0,*Z)),corpo=_mov(_rot((0,*Z),(.6,-12,0,0),(1.2,10,0,0),(1.6,10,0,0),(2.0,*Z)),(0,*Z),(.6,0,1.5,1.5),(1.2,0,1.5,-1),(2.0,*Z)),cabeca=_rot((0,*Z),(.6,-12,0,0),(1.2,6,0,0),(2.0,*Z)),
  asa_d=_rot((0,*Z),(.6,0,34,0),(1.5,0,30,0),(2.0,*Z)),asa_e=_rot((0,*Z),(.6,0,-34,0),(1.5,0,-30,0),(2.0,*Z)),tampa=_rot((0,*Z),(.6,-26,0,0),(1.6,-24,0,0),(2.0,*Z)),queixo=_rot((0,*Z),(.6,22,0,0),(1.6,20,0,0),(2.0,*Z))),
 salto=dict(corpo=_mov(_rot((0,*Z),(.4,18,0,0),(.55,-22,0,0),(1.15,-10,0,0),(1.3,28,0,0),(1.55,22,0,0),(2.0,*Z)),(0,*Z),(.4,0,-4,0),(.6,0,1,0),(1.3,0,-3,0),(2.0,*Z)),braco_direito=_rot((0,*Z),(.4,36,0,10),(.7,-165,0,12),(1.15,-172,0,12),(1.3,-46,0,0),(1.6,-40,0,0),(2.0,*Z)),braco_esquerdo=_rot((0,*Z),(.4,36,0,-10),(.7,-165,0,-12),(1.15,-172,0,-12),(1.3,-46,0,0),(1.6,-40,0,0),(2.0,*Z)),
  perna_direita=_rot((0,*Z),(.4,-34,0,0),(.7,34,0,0),(1.15,-34,0,0),(1.4,*Z)),perna_esquerda=_rot((0,*Z),(.4,-34,0,0),(.7,46,0,0),(1.15,-22,0,0),(1.4,*Z)),asa_d=_rot((0,*Z),(.4,0,0,30),(.7,0,0,-40),(1.2,0,0,24),(2.0,*Z)),asa_e=_rot((0,*Z),(.4,0,0,-30),(.7,0,0,40),(1.2,0,0,-24),(2.0,*Z))),
 sopro=dict(corpo=_mov(_rot((0,*Z),(.6,-16,0,0),(.88,-20,0,0),(1.0,16,0,0),(1.65,14,0,0),(2.0,*Z)),(0,*Z),(.7,0,1,2.5),(1.0,0,0,-2.5),(1.65,0,0,-2.5),(2.0,*Z)),cabeca=_rot((0,*Z),(.6,-26,0,0),(.88,-32,0,0),(1.0,12,0,0),(1.3,8,8,0),(1.65,8,-8,0),(2.0,*Z)),queixo=_rot((0,*Z),(.8,8,0,0),(1.0,38,0,0),(1.65,36,0,0),(2.0,*Z)),asa_d=_rot((0,*Z),(.8,0,-26,20),(1.0,0,34,-14),(1.65,0,26,10),(2.0,*Z)),asa_e=_rot((0,*Z),(.8,0,26,-20),(1.0,0,-34,14),(1.65,0,-26,-10),(2.0,*Z))))
# a pose de invocar e a do golpe ganham corpo, pernas, asas e capa
_an=json.load(open(AS+'animacoes.json'))
_an['golpe'].update(corpo=_mov(_rot((0,*Z),(.8,-14,0,0),(1.1,-18,0,0),(1.3,24,0,0),(1.7,18,0,0),(2.1,*Z)),(0,*Z),(.9,0,2,1),(1.3,0,-2,-2),(1.7,0,-2,-2),(2.1,*Z)),cabeca=_rot((0,*Z),(.9,-16,0,0),(1.3,10,0,0),(2.1,*Z)),perna_direita=_rot((0,*Z),(1.0,10,0,0),(1.3,-24,0,0),(1.7,-20,0,0),(2.1,*Z)),perna_esquerda=_rot((0,*Z),(1.0,-8,0,0),(1.3,18,0,0),(1.7,16,0,0),(2.1,*Z)),
 asa_d=_rot((0,*Z),(1.0,0,-30,14),(1.3,0,34,-10),(2.1,*Z)),asa_e=_rot((0,*Z),(1.0,0,30,-14),(1.3,0,-34,10),(2.1,*Z)),capa=_rot((0,*Z),(1.0,-4,0,0),(1.35,38,0,0),(2.1,*Z)),queixo=_rot((0,*Z),(1.0,30,0,0),(1.4,10,0,0),(2.1,*Z)),garra_d=_rot((0,*Z),(1.0,-60,0,0),(1.3,10,0,0),(2.1,*Z)),garra_e=_rot((0,*Z),(1.0,-60,0,0),(1.3,10,0,0),(2.1,*Z)))
_an['invocar'].update(cabeca=_rot((0,*Z),(.5,-22,0,0),(1.6,-24,0,0),(2.0,*Z)),asa_d=_rot((0,*Z),(.5,0,36,-16),(1.6,0,30,-10),(2.0,*Z)),asa_e=_rot((0,*Z),(.5,0,-36,16),(1.6,0,-30,10),(2.0,*Z)),capa=_rot((0,*Z),(.6,26,0,0),(1.1,18,0,0),(1.6,26,0,0),(2.0,*Z)),queixo=_rot((0,*Z),(.5,26,0,0),(1.6,24,0,0),(2.0,*Z)),tampa=_rot((0,*Z),(.5,-24,0,0),(1.6,-22,0,0),(2.0,*Z)))
_an.update(POSE);json.dump(_an,open(AS+'animacoes.json','w'),separators=(',',':'));print(len(POSE)+2,'poses de ataque')
if os.environ.get('VER'):
    L=sorted(glob.glob(AS+_G+'*.png'));o=Image.new('RGBA',(8*132,-(-len(L)//8)*132),(70,80,96,255))
    for i,p in enumerate(L):
        im=Image.open(p).convert('RGBA');k=128/max(im.size);im=im.resize((max(1,int(im.width*k)),max(1,int(im.height*k))),Image.NEAREST);o.paste(im,(i%8*132,i//8*132),im)
    o.convert('RGB').save('/tmp/golpes.png')
