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
exec(open(LOC+'arte_artefatos.py',encoding='utf-8').read(),dict(globals()))
# ---------- telas das mochilas ----------
def fundo_mochila(n):
    """176 de largura mais 12 de cada lado; alça de 14 em cima e base de 6."""
    couro={1:((122,78,46),(92,57,33)),2:((134,76,40),(100,54,28)),3:((74,84,104),(52,60,78)),4:((62,48,58),(43,33,42))}[n]
    m=[tuple(int(k[i:i+2],16) for i in(0,2,4)) for k in{1:('f2f4f6','c3c9cf','868e97','4b525b'),2:('fff2b0','f3c23c','b9811f','6d4710'),3:('e0fffb','6fe6dc','2fa5a5','14595f'),4:('b7a9b3','6f5f6b','4a3d47','241c22')}[n]]
    li=[18,27,45,54][n-1]//9;W,H=200,114+li*18+20;im=np.zeros((256,256,4),np.uint8);rd=np.random.default_rng(40+n)
    ru=np.kron(rd.integers(-7,8,(130,130)),np.ones((2,2),int))[:256,:256]+rd.integers(-3,4,(256,256))
    def cx(x0,y0,x1,y1,c,tex=1.0,r=0):
        for y in range(y0,y1):
            for x in range(x0,x1):
                k=min(x-x0,x1-1-x)+min(y-y0,y1-1-y)
                if k<r:continue
                im[y,x]=[max(0,min(255,int(v+ru[y,x]*tex))) for v in c]+[255]
    esc=lambda c,k:tuple(max(0,min(255,int(v*k))) for v in c)
    def bisel(x0,y0,x1,y1,c,r=3,tex=1.0,k=2):
        cx(x0-1,y0-1,x1+1,y1+1,(20,13,9),0,r);cx(x0,y0,x1,y1,esc(c,.6),tex,r);cx(x0,y0,x1-k,y1-k,esc(c,1.35),tex,r);cx(x0+k,y0+k,x1-k,y1-k,c,tex,0)
    # alça de carregar
    for w_,c in((23,(20,13,9)),(21,esc(couro[1],1.1)),(19,couro[1])):cx(100-w_,3+(23-w_)//2,100+w_,20,c,.6,6)
    im[8:16,84:116]=0;cx(83,7,117,8,(20,13,9),0);cx(83,7,84,16,(20,13,9),0);cx(116,7,117,16,(20,13,9),0)
    # bolsos dos lados
    for x0 in(1,185):bisel(x0,40,x0+14,H-34,couro[1],4);cx(x0+2,52,x0+12,54,(20,13,9),.2);cx(x0+5,48,x0+9,58,m[1],0);cx(x0+5,48,x0+9,49,m[0],0);cx(x0+5,57,x0+9,58,m[3],0)
    bisel(10,13,190,H-3,couro[0],5)
    # costura clara em volta
    cl=esc((224,190,140),{1:1,2:1.05,3:.95,4:.8}[n])
    for x in range(17,184,6):
        for y in(17,H-8):cx(x,y,x+3,y+1,cl,.3);cx(x,y+1,x+3,y+2,esc(couro[0],.55),.3)
    for y in range(24,H-14,6):
        for x in(14,185):cx(x,y,x+1,y+3,cl,.3);cx(x+1,y,x+2,y+3,esc(couro[0],.55),.3)
    # placa do nome, com fivelas do metal
    bisel(36,17,164,29,couro[1],2,.8,1)
    for x in(28,166):
        cx(x,15,x+7,31,(20,13,9),0);cx(x+1,16,x+6,30,m[1],0);cx(x+1,16,x+6,17,m[0],0);cx(x+1,16,x+2,30,m[0],0);cx(x+1,29,x+6,30,m[3],0);cx(x+5,17,x+6,30,m[2],0);cx(x+2,20,x+5,26,(20,13,9),0);cx(x+3,18,x+4,28,m[1],0)
    # cantoneiras
    for sx in(0,1):
        for sy in(0,1):
            for a in range(13):
                for b in range(13-a):
                    if a+b<3:continue
                    x=10+a if not sx else 189-a;y=13+b if not sy else H-4-b
                    im[y,x]=(m[3] if a+b>=11 else m[0] if (a==0 or b==0) and not(sx or sy) else m[2] if a<1 or b<1 else m[1])+(255,)
            x=15 if not sx else 183;y=18 if not sy else H-11;cx(x,y,x+2,y+2,m[3],0);im[y,x]=m[0]+(255,)
    def vaga(x,y,c):
        cx(x-1,y-1,x+17,y+17,esc(c,1.45),.3);cx(x-1,y-1,x+16,y+16,esc(c,.32),.2);cx(x,y,x+16,y+16,esc(c,.62),.5)
    # interior, mais escuro, com os espaços
    cx(17,30,183,30+li*18+4,(20,13,9),0,1);cx(18,31,182,30+li*18+3,esc(couro[1],.8),.8)
    for i in range(li*9):vaga(12+8+i%9*18,14+18+i//9*18,couro[1])
    y=14+103+(li-4)*18
    # cinto que separa as duas partes
    for i in range(27):vaga(20+i%9*18,y+i//9*18,couro[0])
    for i in range(9):vaga(20+i*18,y+58,couro[0])
    if n>=3:# joia no fecho
        for k,c in((5,(20,13,9)),(4,m[2]),(3,m[1]),(1,m[0])):
            for a in range(-k,k+1):
                for b in range(-k,k+1):
                    if abs(a)+abs(b)<=k:im[14+b,100+a]=c+(255,)
    return Image.fromarray(im)
for n in range(1,5):png(fundo_mochila(n),f'textures/gui/mochila_{n}.png')
nvs(('aviso.art.sobra','A aba de artefatos agora tem 15 espaços. O que não coube voltou para o seu inventário.','The artifacts tab now has 15 slots. What did not fit went back to your inventory.'),
 ('dica.artefato','Vale no inventário ou na aba ao lado da armadura, até 15 de uma vez. Botão direito guarda na aba.','Works in the inventory or in the tab beside the armor, up to 15 at once. Right-click stores it in the tab.'))
# ---------- itens da masmorra ----------
for i,a,b,c,d,e,f in(('poeira_alma','Poeira das Almas','Soul Dust','Material: chaves, elixires e bombas','Material: keys, elixirs and bombs','Cai dos monstros e dos baús da masmorra','Drops from dungeon monsters and chests'),
 ('fragmento_chave','Fragmento de Chave','Key Fragment','Quatro formam uma Chave da Masmorra','Four make a Dungeon Key','Cai dos monstros e dos baús da masmorra','Drops from dungeon monsters and chests'),
 ('elo_carcereiro','Elo do Carcereiro','Jailer\'s Link','Material do Elo das Almas','Material for the Soul Link','Todo chefe da masmorra deixa um','Every dungeon boss leaves one'),
 ('elixir_furia','Elixir da Fúria','Elixir of Fury','Força II e Velocidade I por 1 minuto','Strength II and Speed I for 1 minute','Baús da masmorra, ou fabrique','Dungeon chests, or craft it'),
 ('elixir_pedra','Elixir de Pedra','Elixir of Stone','Resistência II e Absorção III por 1 minuto','Resistance II and Absorption III for 1 minute','Baús da masmorra, ou fabrique','Dungeon chests, or craft it'),
 ('bomba_almas','Bomba das Almas','Soul Bomb','Explode onde você mira e só fere inimigos','Explodes where you aim and only hurts enemies','Baús da masmorra, ou fabrique','Dungeon chests, or craft it'),
 ('pedra_retorno','Pedra de Retorno','Return Stone','Sai da masmorra na hora, com a chave de volta','Leaves the dungeon at once, with your key back','Baús da masmorra, ou fabrique','Dungeon chests, or craft it')):
    item_novo(i,a,b);nv('item.'+i,c,d);nv(f'item.{i}.onde',e,f)
_b=json.load(open(R+'bonus.json'))
for k,a,b,bo,c,d,e,f in(('elo_almas','Elo das Almas','Soul Link',{'dano':8,'danoMorto':25,'matarCura':2},'+8%% de dano; +25%% em mortos-vivos; cada morte cura 1 coração','+8%% damage; +25%% against undead; each kill heals 1 heart','Fabrique com 4 Elos do Carcereiro','Craft it with 4 Jailer\'s Links'),
 ('lampiao_perdido','Lampião Perdido','Lost Lantern',{'visao':1,'xp':15,'danoNoite':10},'Visão noturna; +15%% de XP; +10%% de dano à noite','Night vision; +15%% XP; +10%% damage at night','Baús da masmorra, do andar 5 em diante','Dungeon chests, from floor 5 on')):
    item_novo('art_'+k,a,b);acresc('artefatos.txt','art_'+k);_b['artefatos'][k]={'chance':0,'mobs':[],'b':bo,'classe':''};nv('art.'+k,c,d);nv(f'art.{k}.onde',e,f)
json.dump(_b,open(R+'bonus.json','w'),separators=(',',':'))
receita('chave_masmorra',['FF','FF'],{'F':IM('fragmento_chave')},nome='chave_masmorra_fragmentos')
receita('elixir_furia',['PGP',' V '],{'P':IM('poeira_alma'),'G':IM('gema_fogo'),'V':IV('glass_bottle')})
receita('elixir_pedra',['PGP',' V '],{'P':IM('poeira_alma'),'G':IM('gema_terra'),'V':IV('glass_bottle')})
receita('bomba_almas',[' P ','PGP',' P '],{'P':IM('poeira_alma'),'G':IV('gunpowder')},n=2)
receita('pedra_retorno',['PPP','PEP','PPP'],{'P':IM('poeira_alma'),'E':IV('ender_pearl')})
receita('art_elo_almas',['EPE','PNP','EPE'],{'E':IM('elo_carcereiro'),'P':IM('poeira_alma'),'N':IM('essencia')})
nvs(('aviso.ms_sem_chave','A porta só abre com uma Chave da Masmorra no inventário: 4 ferros, 4 ametistas e 1 diamante, ou 4 Fragmentos de Chave.','The door only opens with a Dungeon Key in your inventory: 4 iron, 4 amethyst and 1 diamond, or 4 Key Fragments.'),
 ('aviso.ms_fora','Seu amigo entrou na masmorra. Para ir junto, tenha a sua própria chave.','Your friend entered the dungeon. To join, carry your own key.'),
 ('aviso.ms_caiu','Você caiu no andar %s e a chave se perdeu. Seus itens estão a salvo.','You fell on floor %s and the key was lost. Your items are safe.'),
 ('aviso.ms_retorno','A pedra trouxe você e a sua chave de volta','The stone brought you and your key back'),('aviso.retorno_fora','A Pedra de Retorno só funciona dentro da masmorra','The Return Stone only works inside the dungeon'),
 ('ms.chave_gasta','A chave virou pó ao abrir a porta. Se você cair, precisa de outra.','The key turned to dust as the door opened. If you fall, you need another one.'),
 ('ms.bau','Um baú escondido apareceu na sala','A hidden chest appeared in the room'),('ms.bau_grande','O tesouro do andar apareceu. Abra o baú!','The floor treasure appeared. Open the chest!'),
 ('ms.diz','A porta só abre com uma chave no inventário, e ela some assim que você entra. Quem estiver a até 8 blocos entra junto, com a própria chave. Vença as ondas e o chefe no fim de cada andar. Cair lá dentro não perde itens, mas a chave se perde. Do andar 4 em diante há maldições, e a cada 10 vem um chefe especial.',
  'The door only opens with a key in your inventory, and it vanishes as soon as you enter. Anyone within 8 blocks joins with their own key. Beat the waves and the boss at the end of each floor. Falling inside does not lose items, but the key is gone. From floor 4 on there are curses, and every 10 floors a special boss.'))
# ---------- livro, missões e entrada no mundo ----------
nvs(('livro.nome','Guia do SwordMasters','SwordMasters Guide'),('livro.diz','Tudo sobre o mod. Clique nos títulos para ir até a página.','Everything about the mod. Click the titles to jump to the page.'),
 ('aviso.livro','Você ganhou o Guia do SwordMasters. Cada jogador recebe só um: guarde bem!','You got the SwordMasters Guide. Each player gets only one: keep it safe!'),
 ('aviso.sem_classe','Aperte %s para escolher a sua classe','Press %s to choose your class'),('ola.titulo','Escolha a sua classe','Choose your class'),('ola.sub','Aperte %s para começar','Press %s to begin'),
 ('jei.missoes','Missões do SwordMasters','SwordMasters Quests'),('jei.agora','agora','now'),('jei.premio','Prêmio:','Reward:'),
 ('op.tecla_missoes','Tecla das missões','Quests key'),('op.tecla_missoes.diz','Com o JEI instalado, as missões abrem nele. Sem o JEI, abrem na aba do painel.','With JEI installed, quests open in it. Without JEI, they open in the panel tab.'),
 ('missao.traje.como','Vista as 4 peças do conjunto da sua classe. As receitas estão no livro de receitas da bancada.','Wear the 4 pieces of your class outfit. The recipes are in the crafting recipe book.'))
pt[f'key.{M}.missoes'],en[f'key.{M}.missoes']='Missões','Quests'
def tema(k,a,b,t1,t2):nvs((f'guia.{k}',a,b),(f'guia.{k}.texto',t1,t2))
def antes(k,a,b):
    for o,x in((pt,a),(en,b)):o[f'{M}.guia.{k}.texto']=x+'\n'+o[f'{M}.guia.{k}.texto']
antes('armas','Cada golpe faz o que o nome da arma diz. Fogo incendeia, Raio faz cair um raio, Gelo congela, Terra racha o chão, Vento joga para cima e Astral derruba uma estrela.\nTridente do Wither: segure o botão direito e solte para arremessar. Ele acerta, volta sozinho para a sua mão e já nasce com Lealdade. Um toque rápido no botão direito solta o poder.',
 'Every hit does what the weapon name says. Fire burns, Lightning calls a bolt, Ice freezes, Earth cracks the ground, Wind throws up and Astral drops a star.\nWither Trident: hold right-click and release to throw it. It hits, comes back to your hand by itself and is born with Loyalty. A quick tap of right-click uses the power.')
for o,x in((pt,'\nOrbe das Lâminas, do Invocador: as lâminas giram nas suas costas. Ao atacar, todas voam em quem está na mira, a até 20 blocos, e voltam. São 4 lâminas no nível I e 7 no IV.'),(en,'\nBlade Orb, for the Summoner: the blades spin behind your back. When you attack, all of them fly at your target, up to 20 blocks away, and come back. 4 blades at level I and 7 at IV.')):o[f'{M}.guia.classes.texto']+=x
tema('armaduras','Armaduras e artefatos','Armor and artifacts','Cada elemento tem um conjunto de 4 peças, do nível I ao V. A cada nível, cada peça ganha 3 de armadura e 2 de resistência da armadura.\nVestir as 4 peças do mesmo elemento dá o bônus do conjunto. Os trajes de classe ficam no meio da escala.\nArtefatos caem de monstros e são raros. A aba deles fica ao lado da armadura, no inventário, com 15 espaços.\nEles também valem no inventário, mas só 15 contam de uma vez. Repetidos não somam.\nBotão direito com o artefato na mão guarda na aba.',
 'Each element has a set of 4 pieces, from level I to V. At each level, each piece gains 3 armor and 2 armor toughness.\nWearing 4 pieces of the same element gives the set bonus. Class outfits sit in the middle of the scale.\nArtifacts drop from monsters and are rare. Their tab is beside the armor, in the inventory, with 15 slots.\nThey also work in the inventory, but only 15 count at once. Duplicates do not stack.\nRight-click with an artifact in hand stores it in the tab.')
tema('masmorra','Masmorra das Almas','Dungeon of Souls','A porta só abre com uma Chave da Masmorra no inventário. Ela some assim que você entra. Se você cair lá dentro, os itens ficam, mas a chave se perde.\nChave: 4 ferros, 4 ametistas e 1 diamante, ou 4 Fragmentos de Chave.\nCada andar tem de 3 a 5 ondas e um chefe no fim. A cada 3 andares o cenário muda, e os monstros ficam sempre mais fortes.\nQuem estiver a até 8 blocos entra junto, com a própria chave. Vencer um andar pela primeira vez devolve a chave.\nDo andar 4 em diante há maldições; a dourada é boa. A cada 10 andares vem um chefe especial.\nBaús aparecem entre as ondas e no fim do andar. Eles guardam Poeira das Almas, elixires, bombas, a Pedra de Retorno e, do andar 5 em diante, o Lampião Perdido.\nTodo chefe deixa um Elo do Carcereiro. Quatro deles, com Poeira e uma Essência, viram o Elo das Almas.',
 'The door only opens with a Dungeon Key in your inventory. It vanishes as soon as you enter. If you fall inside, you keep the items, but the key is lost.\nKey: 4 iron, 4 amethyst and 1 diamond, or 4 Key Fragments.\nEach floor has 3 to 5 waves and a boss at the end. Every 3 floors the scenery changes, and the monsters always get stronger.\nAnyone within 8 blocks joins, with their own key. Beating a floor for the first time returns the key.\nFrom floor 4 on there are curses; the golden one is good. Every 10 floors comes a special boss.\nChests appear between waves and at the end of the floor. They hold Soul Dust, elixirs, bombs, the Return Stone and, from floor 5 on, the Lost Lantern.\nEvery boss leaves a Jailer\'s Link. Four of them, with Dust and an Essence, become the Soul Link.')
tema('mundo','Estruturas','Structures','Há 32 estruturas espalhadas pelo mundo normal, Nether e End, com baús, artefatos e monstros próprios. Elas aparecem só em terreno que ainda não foi explorado.\nOs monstros delas voltam 3 minutos depois de derrotados.\nCada chefe tem uma arena. Segure e use o selo para ver a direção; use no pedestal para chamar o chefe.\nDe dia, do nível 5 em diante, andam por aí caranguejos, escorpiões, faraós, plantas, ents, samurais, lobos de gelo e medusas. Os outros esperam a noite.',
 'There are 32 structures across the Overworld, Nether and End, with their own chests, artifacts and monsters. They only appear in unexplored terrain.\nTheir monsters return 3 minutes after being defeated.\nEach boss has an arena. Hold and use the seal to see the direction; use it on the pedestal to call the boss.\nBy day, from level 5 on, you can meet crabs, scorpions, pharaohs, plants, ents, samurai, ice wolves and medusas. The others wait for the night.')
_larg={**{c:4 for c in ' "()*I[]t{}îÍ'},**{c:2 for c in "!',.:;i|"},**{c:3 for c in 'l`íì'},**{c:5 for c in 'fk<>°'},**{c:7 for c in '~@»'}}
def linhas(s):
    """Quantas linhas o texto ocupa na página do livro (114 pontos de largura; aqui, 110 de folga)."""
    n=0
    for p in s.split('\n'):
        x=0;n+=1;gordo=p.startswith('§') and '§l' in p[:5]
        for pal in re.sub('§.','',p).split(' '):
            t=sum(_larg.get(c,6)+gordo for c in pal)
            if x and x+4+t>110:n+=1;x=t
            else:x+=(4 if x else 0)+t
    return n
LV=[]
def folha(a,b,**k):
    i=len(LV);nv(f'livro.{i}',*(x.replace('%%','%').replace('%','%%') for x in(a,b)));LV.append({'texto':f'livro.{i}',**k});return i+1
def junta(l):
    r=l[0]
    for x in l[1:]:r+=('\n' if x[0] in '•§' or r.endswith('§r') and '\n' not in r else ' ')+x
    return r
def capitulo(ta,tb,un,cabe=13):
    """un: pares (pt, en) que não se separam; as duas línguas quebram a página no mesmo lugar."""
    ini=len(LV)+1;A,B_=[f'§4§l{ta}§r'],[f'§4§l{tb}§r']
    def solta(fim=False):
        if fim and max(linhas(junta(A)),linhas(junta(B_)))<14:folha(junta(A),junta(B_),vai=[['livro.indice',2]])
        else:folha(junta(A),junta(B_))
    for a,b in un:
        if A and max(linhas(junta(A+[a])),linhas(junta(B_+[b])))>cabe:solta();A,B_=[],[]
        A.append(a);B_.append(b)
    solta(True);return ini
def unidades(a,b):
    """Parágrafos em pares; os compridos viram frases, juntando quando o número de frases não bate."""
    pa,pb=a.split('\n'),b.split('\n');assert len(pa)==len(pb),(a[:60],len(pa),len(pb));U=[]
    fr=lambda s:re.findall(r'.+?(?:[.!?:;](?= )|$) ?',s)
    for x,y in zip(pa,pb):
        x,y='• '+x,'• '+y;fx,fy=fr(x),fr(y)
        if max(linhas(x),linhas(y))<=6 or len(fx)!=len(fy):
            k=-(-max(linhas(x),linhas(y))//10)
            if k<=1:U.append((x,y));continue
            cor=lambda s:[' '.join(s.split(' ')[i*len(s.split(' '))//k:(i+1)*len(s.split(' '))//k]) for i in range(k)]
            U+=list(zip(cor(x),cor(y)));continue
        # junta frases até umas 5 linhas
        ax=ay=''
        for p,q in zip(fx,fy):
            if ax and max(linhas(ax+p),linhas(ay+q))>5:U.append((ax.strip(),ay.strip()));ax=ay=''
            ax+=p;ay+=q
        U.append((ax.strip(),ay.strip()))
    return U
nvs(('livro.indice','Voltar ao índice','Back to index'),('livro.ir','Abrir o índice','Open the index'),('livro.teclas','Teclas','Keys'),('livro.elementos','Os 15 elementos','The 15 elements'),('livro.lugares','Onde fica cada lugar','Where each place is'))
folha('§4§lSwordMasters§r\n§8Guia do espadachim§r\n\nEspadas elementais, classes, chefes e masmorras.\n\nClique nos títulos roxos para ir direto à página.\n','§4§lSwordMasters§r\n§8The swordsman\'s guide§r\n\nElemental swords, classes, bosses and dungeons.\n\nClick the purple titles to jump to the page.\n',vai=[['livro.ir',2],['livro.teclas',4]])
folha('§4§lÍndice§r','§4§lIndex§r');folha('§4§lÍndice§r','§4§lIndex§r')
TEC=[('livro.t.painel','painel'),('livro.t.missoes','missoes'),('livro.t.poder','poder'),('livro.t.super','super'),('livro.t.habilidade','habilidade'),('livro.t.trocar','trocar'),('livro.t.mochila','mochila')]
nvs(('livro.t.painel','Painel','Panel'),('livro.t.missoes','Missões','Quests'),('livro.t.poder','Poder','Power'),('livro.t.super','Superpoder','Super power'),('livro.t.habilidade','Habilidade','Ability'),('livro.t.trocar','Trocar','Switch'),('livro.t.mochila','Mochila','Backpack'))
folha('§4§lTeclas§r\nMude em Opções > Controles.\n','§4§lKeys§r\nChange them in Options > Controls.\n',teclas=[[a,f'key.{M}.{b}'] for a,b in TEC],vai=[['livro.indice',2]])
IND=[('livro.teclas',4)]
for k in 'classes armas lendas duplo bancada armaduras aliados mochila nivel masmorra lua vila clas'.split():
    IND.append((f'guia.{k}',capitulo(pt[f'{M}.guia.{k}'],en[f'{M}.guia.{k}'],unidades(pt[f'{M}.guia.{k}.texto'],en[f'{M}.guia.{k}.texto']))))
_i=len(LV)+1;EL_='fogo raio gelo agua vento terra veneno luz sombra sangue astral vazio wither dragao caos'.split()
IND.append(('livro.elementos',_i));folha('§4§lElementos§r','§4§lElements§r');folha('§4§lElementos§r','§4§lElements§r');VE=[]
for e in EL_:
    g=lambda o,k:o[f'espada.{M}.{e}.{k}']
    U=[(f'§1{a}:§r {g(pt,k)}',f'§1{b}:§r {g(en,k)}') for k,a,b in(('golpe','Golpe','Hit'),('poder','Poder','Power'),('super','Superpoder','Super'),('passiva','Passiva','Passive'))]+[(f'§1Minério:§r {pt[f"{M}.onde.{e}"]}',f'§1Ore:§r {en[f"{M}.onde.{e}"]}')]
    VE.append([f'elemento.{e}',capitulo(pt[f'{M}.elemento.{e}'],en[f'{M}.elemento.{e}'],U)])
LV[_i-1]['vai']=VE[:8];LV[_i]['vai']=VE[8:]+[['livro.indice',2]]
IND.append(('guia.mundo',capitulo(pt[f'{M}.guia.mundo'],en[f'{M}.guia.mundo'],unidades(pt[f'{M}.guia.mundo.texto'],en[f'{M}.guia.mundo.texto']))))
PL=json.load(open(R+'plantas.json'));_pl=[(k,v) for k,v in(PL.items() if isinstance(PL,dict) else [(x['nome'],x) for x in PL])]
def lugar(k,mon=True):return tuple('\n'.join([f'§2§l{o[f"{M}.lugar.{k}"]}§r']+([f'§8{o[f"{M}.lugar.{k}.monstro"]}§r'] if mon else [])+[o[f'{M}.lugar.{k}.onde']])for o in(pt,en))
_ar=[tuple(f'§2§l{o[f"{M}.lugar.{k}"]}§r\n{o[f"{M}.lu.{k}"]}.' for o in(pt,en)) for k in('mestre','colosso','soberano')]+[lugar('vila',False)]
_ok=[k for k,_ in _pl if f'{M}.lugar.{k}.monstro' in pt and f'{M}.lugar.{k}.onde' in pt]
print('lugares no livro:',len(_ok))
IND.append(('livro.lugares',capitulo(pt[f'{M}.livro.lugares'],en[f'{M}.livro.lugares'],_ar+[lugar(k) for k in _ok])))
# o índice em duas páginas, com nomes curtos
CURTO=dict(classes=('Classes e magia','Classes, magic'),armas=('Armas e poderes','Weapons'),lendas=('Lendárias','Legendaries'),duplo=('Duas lâminas','Two blades'),bancada=('Fusões','Fusions'),armaduras=('Armaduras','Armor'),aliados=('Aliados','Allies'),mochila=('Mochilas','Backpacks'),nivel=('Vida e nível','Life, level'),masmorra=('Masmorra','Dungeon'),lua=('Lua de Sangue','Blood Moon'),vila=('Vilas','Villages'),clas=('Clãs','Clans'),mundo=('Estruturas','Structures'))
for k,(a,b) in CURTO.items():nv('livro.i.'+k,a,b)
nvs(('livro.elementos','Elementos','Elements'),('livro.lugares','Lugares','Places'))
IND=[(k.replace('guia.','livro.i.'),p) for k,p in IND]
_a=[];_n=1
for k,p in IND:
    q=max(linhas('» '+o[f'{M}.{k}']) for o in(pt,en))
    if _n+q>13:break
    _n+=q;_a.append([k,p])
LV[1]['vai']=_a;LV[2]['vai']=[list(x) for x in IND[len(_a):]]
json.dump({'paginas':LV},open(R+'livro.json','w'),ensure_ascii=False,separators=(',',':'))
_mx=[(max(linhas(o[f'{M}.livro.{i}'].replace('%%','%')) for o in(pt,en))+sum(max(linhas('» '+o[f'{M}.{a}']) for o in(pt,en)) for a,_ in f.get('vai',[]))+len(f.get('teclas',[])),i+1) for i,f in enumerate(LV)]
print('livro:',len(LV),'páginas; cheias demais:',[x for x in _mx if x[0]>14])
