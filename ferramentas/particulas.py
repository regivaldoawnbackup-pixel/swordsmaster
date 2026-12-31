# Desenhos das partículas do mod: uma família por elemento e as gerais (runa, corte, onda, brasa). Usado por porta.py
def _pix(l,**c):
    """Desenho por letras; ponto é vazio."""
    h,w_=len(l),max(map(len,l));im=Image.new('RGBA',(w_,h))
    for y,r in enumerate(l):
        for x,k in enumerate(r):
            if k!='.' and k!=' ':im.putpixel((x,y),(*bytes.fromhex(c[k]),255))
    return im
def _quadro(im,t=16):
    o=Image.new('RGBA',(t,t));o.paste(im,((t-im.width)//2,(t-im.height)//2));return o
PT_={}
def _p(n,quadros,t=None):
    t=t or max(max(q.size) for q in quadros);t=8 if t<=8 else 16 if t<=16 else 32;PT_[n]=[_quadro(q,t) for q in quadros]
F=dict(a='fffbe0',b='ffd23c',c='ff8a1c',d='d8380c')
_p('fogo',[_pix(['...c....','..cc..c.','..cbc.c.','.cbbccc.','.cbabbc.','.dbaabd.','.dcaacd.','..dccd..'],**F),_pix(['....c...','.c..cc..','.c.cbc..','.cccbbc.','.cbbabc.','.dbaabd.','.dcaacd.','..dccd..'],**F),_pix(['........','...c.c..','...cc...','..cbbc..','..cabc..','.dcabcd.','..dccd..','...dd...'],**F),_pix(['........','........','...c....','...bc...','..cbc...','..dcd...','...d....','........'],**F)])
G=dict(a='ffffff',b='c8f0ff',c='7ac8f4')
_p('gelo',[_pix(['...b...','.b.a.b.','..bab..','baaaaab','..bab..','.b.a.b.','...b...'],**G),_pix(['c..b..c','.b.a.b.','..aaa..','ba.a.ab','..aaa..','.b.a.b.','c..b..c'],**G),_pix(['...c...','..cbc..','.cbabc.','cbaaabc','.cbabc.','..cbc..','...c...'],**G),_pix(['.......','...c...','..bab..','..aaa..','..bab..','...c...','.......'],**G)])
R_=dict(a='ffffff',b='fff27a',c='ffc21c')
_p('raio',[_pix(['....ba..','...ba...','..baab..','....ab..','...ba...','..ba....','..b.....','.c......'],**R_),_pix(['.ab.....','..ab....','..baab..','..ba....','...ab...','....ab..','.....b..','......c.'],**R_),_pix(['...b....','.c.a..c.','..bab...','baaaaab.','..bab...','.c.a..c.','...b....','........'],**R_),_pix(['........','..c...b.','...b.b..','....a...','...b.b..','..b...c.','........','........'],**R_)])
A_=dict(a='ffffff',b='8adcff',c='38a8f0',d='1c68c0')
_p('agua',[_pix(['...c...','...c...','..cbc..','..bac..','.cbacc.','.cbccd.','.dcccd.','..ddd..'],**A_),_pix(['.......','...c...','..cbc..','.cbacc.','.cbccd.','..ddd..','.......','.......'],**A_),_pix(['.......','..ccc..','.cbacc.','.cacc..','.dcccd.','..ddd..','.......','.......'],**A_)])
V_=dict(a='ffffff',b='d8f8f0',c='9cdcd0')
_p('vento',[_pix(['..bbbb..','.b....b.','b..aa..b','b.a..a.b','.....a.b','...aa..b','.c....b.','..cccc..'],**V_),_pix(['...ccc..','..c...c.','.c..bb.c','.c.b..ac','.c....ac','..b..a.c','b..aa.c.','.bb..b..'],**V_),_pix(['.cc.....','c..bbb..','c.b...b.','..b.a..b','.b..aa.b','..b...b.','...bbb..','........'],**V_),_pix(['........','...bbb..','..c...b.','..c.a.b.','....a.b.','...c.b..','........','........'],**V_)])
T_=dict(a='c89a68',b='9a7048',c='6a4a2c',d='44301c')
_p('terra',[_pix(['..aa..','.abba.','abbbcb','bbbccc','.bccd.','..dd..'],**T_),_pix(['.ab...','abbb..','abbcc.','.bccd.','..dd..','......'],**T_),_pix(['...a..','..abb.','.abbcc','.bbcd.','..cd..','......'],**T_)])
E_=dict(a='f4ffc8',b='a8f048',c='5cc020',d='2c7010')
_p('veneno',[_pix(['..ccc..','.c...c.','c.a...c','c.a...c','c.....c','.c...c.','..ccc..'],**E_),_pix(['..ddd..','.dbbbd.','dbabbcd','dbabbcd','dbbbccd','.dcccd.','..ddd..'],**E_),_pix(['.......','..ccc..','.cba.c.','.cb..c.','.c...c.','..ccc..','.......'],**E_),_pix(['b..c..b','.......','.......','c.....c','.......','.......','b..c..b'],**E_)])
L_=dict(a='ffffff',b='fff4b0',c='ffd860')
_p('luz',[_pix(['....b....','....a....','...bab...','...aaa...','baaaaaaab','...aaa...','...bab...','....a....','....b....'],**L_),_pix(['.........','....c....','....b....','...bab...','.cbaaabc.','...bab...','....b....','....c....','.........'],**L_),_pix(['c.......c','.b.....b.','..b.b.b..','...aaa...','..baaab..','...aaa...','..b.b.b..','.b.....b.','c.......c'],**L_),_pix(['.........','.........','....b....','...bab...','....b....','.........','.........','.........','.........'],**L_)])
S_2=dict(a='8a50d8',b='4c2a80',c='2a1648',d='160a28')
_p('sombra',[_pix(['..ccc...','.cbbbcc.','cbabbbbc','cbbbccbc','cbbccddc','.cccddd.','..dddd..','........'],**S_2),_pix(['...cc...','.ccbbcc.','.cbbabbc','cbbbbcbc','ccbccdc.','.cddddc.','...dd...','........'],**S_2),_pix(['........','..cc.c..','.cbbcbc.','.cbbcdc.','..cddd..','...dd...','........','........'],**S_2),_pix(['........','........','..c..c..','...bc...','..cd....','.....d..','........','........'],**S_2)])
N_=dict(a='ffc8c8',b='ff4450',c='b41424',d='640810')
_p('sangue',[_pix(['...c...','...b...','..cbc..','..bac..','.cbacc.','.cbccd.','.dcccd.','..ddd..'],**N_),_pix(['.......','...b...','..bac..','.cbacd.','.cccdd.','..ddd..','.......','.......'],**N_),_pix(['.......','.......','..cc...','.cabc.c','..ccd..','c..d...','.......','.......'],**N_)])
X_=dict(a='ffffff',b='c8d4ff',c='7a94f8')
_p('astral',[_pix(['....c....','....b....','....a....','..caaac..','cbaaaaabc','..caaac..','....a....','....b....','....c....'],**X_),_pix(['.........','..b...b..','.bab.bab.','..baaab..','...aaa...','..baaab..','.bab.bab.','..b...b..','.........'],**X_),_pix(['.........','....c....','....b....','...bab...','.cbaaabc.','...bab...','....b....','....c....','.........'],**X_),_pix(['.........','.........','....c....','....b....','..cbabc..','....b....','....c....','.........','.........'],**X_)])
Z_=dict(a='a8fff0',b='20c8b4',c='0c6058',d='04100e')
_p('vazio',[_pix(['..bbbb..','.bccccb.','bcddddcb','bcddddcb','bcddddcb','bcddddcb','.bccccb.','..bbbb..'],**Z_),_pix(['........','..abbb..','.bccccb.','.bcddcb.','.bcddcb.','.bccccb.','..bbba..','........'],**Z_),_pix(['........','........','..abb...','..bdcb..','..bcdb..','...bba..','........','........'],**Z_),_pix(['........','........','........','...ab...','...ba...','........','........','........'],**Z_)])
W_=dict(a='e8eef0',b='a0acb4',c='4a565e',d='14181c',e='c8f0ff')
_p('wither',[_pix(['.aaaaa.','abbbbba','abbbbba','addbdda','addbdda','abbdbba','.bcbcb.','.b.b.b.'],**W_),_pix(['.aaaaa.','abbbbba','abbbbba','aedbdea','addbdda','abbdbba','.bcbcb.','.......'],**W_),_pix(['.......','.bbbbb.','bcccccb','bddcddb','bddcddb','.ccdcc.','..c.c..','.......'],**W_)])
D_=dict(a='ffd8ff',b='d870ff',c='8a34d0',d='3c1470')
_p('dragao',[_pix(['...c....','..cc..c.','..cbc.c.','.cbbccc.','.cbabbc.','.dbaabd.','.dcaacd.','..dccd..'],**D_),_pix(['....c...','.c..cc..','.c.cbc..','.cccbbc.','.cbbabc.','.dbaabd.','.dcaacd.','..dccd..'],**D_),_pix(['........','..c.c...','...cc...','..cbbc..','..cabc..','.dcabcd.','..dccd..','...dd...'],**D_),_pix(['........','........','...c....','...bc...','..cbc...','..dcd...','...d....','........'],**D_)])
_cr=['ff4058','ffb020','58e060','38b4ff','c04dff','ffffff']
_p('caos',[_pix(['...b....','..bab...','.bacab..','bacccab.','.bacab..','..bab...','...b....','........'],a=_cr[i],b=_cr[(i+2)%6],c='ffffff') for i in range(5)])
U_=dict(a='ffffff',b='ffe9a0',c='d48aff',d='8b2fe0')
_p('supremo',[_pix(['....b....','...bab...','..c.a.c..','.cc.a.cc.','bbaaaaabb','.cc.a.cc.','..c.a.c..','...bab...','....b....'],**U_),_pix(['d...b...d','.d.bab.d.','..d.a.d..','.b..a..b.','baaaaaaab','.b..a..b.','..d.a.d..','.d.bab.d.','d...b...d'],**U_),_pix(['.........','....c....','...cbc...','..cbabc..','.cbaaabc.','..cbabc..','...cbc...','....c....','.........'],**U_)])
_p('trindade',[_pix(['......ab','.....abc','....abc.','.e.abc..','.eebc...','..ded...','.gd.ee..','g.......'],a='ffffff',b=c,c=d,d='7a4a18',e='ffd257',g='9a6a18') for c,d in(('ffb060','ff6a1c'),('d8fff4','6ad8c0'),('ff9098','e02038'))])
B_=dict(a='ffffff',b='d0d0d0')
# as gerais são claras e recebem a cor na hora
_RN=(['aaa','a.a','aaa','a..','aaa'],['a.a','a.a','.a.','a.a','a.a'],['aaa','..a','.aa','..a','aaa'],['.a.','aaa','a.a','a.a','.a.'],['a..','aa.','a.a','.aa','..a'],['aaa','.a.','.a.','a.a','.a.'],['.a.','a.a','.a.','a.a','a.a'],['aa.','.a.','aaa','.a.','.aa'])
def _runa(r):
    im=Image.new('RGBA',(9,13));
    for y,l in enumerate(r):
        for x,k in enumerate(l):
            if k=='a':[im.putpixel((1+x*2+i+ (x>0)*0,1+y*2+j),(255,255,255,255) if (i+j)%2==0 or 1 else 0) for i in range(2) for j in range(2) if 1+x*2+i<9 and 1+y*2+j<13]
    a=np.asarray(im).copy();b=a[...,3]>0;v=np.zeros_like(b);v[1:]|=b[:-1];v[:-1]|=b[1:];v[:,1:]|=b[:,:-1];v[:,:-1]|=b[:,1:];a[v&~b]=(150,150,150,110);return Image.fromarray(a)
_p('runa',[_runa(r) for r in _RN])
def _arco(f):
    """Arco de corte: abre, passa e se desfaz."""
    yy,xx=np.mgrid[0:32,0:32]+.5;x,y=xx-16,yy-19;r=np.hypot(x,y*1.35);a=np.degrees(np.arctan2(x,-y));o=np.zeros((32,32,4),np.uint8);ini,fim=((-100,-20),(-100,45),(-70,95),(-10,105),(45,108))[f]
    t=np.clip((a-ini)/(fim-ini),0,1);esp=.6+3.6*np.sin(t*math.pi)**.8*(1 if f<3 else .7);m=(a>ini)&(a<fim)&(np.abs(r-13.4)<esp);k=1-np.abs(r-13.4)/esp
    o[m]=(255,255,255,0);o[...,3]=np.where(m,np.where(k>.62,255,np.where(k>.3,190,110)),0);o[...,:3]=np.where((k>.62)[...,None],255,np.where((k>.3)[...,None],225,190));return Image.fromarray(o)
_p('corte',[_arco(i) for i in range(5)],32)
def _anel(f):
    yy,xx=np.mgrid[0:32,0:32]+.5;x,y=xx-16,yy-16;r=np.hypot(x,y);a=np.arctan2(y,x);R=14.6;esp=(4.2,3.2,2.4,1.6)[f];k=(R-r)/esp;m=(r<R)&(k<1);den=(np.sin(a*12+f)>-.2+f*.25)|(k<.4);o=np.zeros((32,32,4),np.uint8);o[...,:3]=255;o[...,3]=np.where(m&den,np.clip(255*(1-k)**1.1*(1-.16*f),0,255),0);return Image.fromarray(o)
_p('onda',[_anel(i) for i in range(4)],32)
_p('brasa',[_pix(['.b.','bab','.b.'],**B_),_pix(['ab.','ba.','...'],**B_),_pix(['...','.a.','...'],**B_)])
_p('esporo',[_pix(['.bb.','baab','baab','.bb.'],**B_),_pix(['....','.ab.','.ba.','....'],**B_)])
_p('pena',[_pix(['.....b.','....ab.','...aab.','..aab..','..aab..','.aab...','.ab....','b......'],**B_),_pix(['.......','bb.....','baab...','.baaab.','..baaab','...bbb.','.......','.......'],**B_)])
_p('petala',[_pix(['.aa..','aaab.','aaab.','.abb.','..b..'],**B_),_pix(['.....','.aab.','aaabb','.bb..','.....'],**B_)])
_p('faisca',[_pix(['...b...','...a...','..bab..','baaaaab','..bab..','...a...','...b...'],**B_),_pix(['.......','...b...','..bab..','.baaab.','..bab..','...b...','.......'],**B_),_pix(['.......','.......','...b...','..bab..','...b...','.......','.......'],**B_)])
_p('fumaca',[_pix(['..bbb...','.baaabb.','baaaaaab','baaaabab','baabbbbb','.bbbbbb.','..bbbb..','........'],**B_),_pix(['...bb...','.bbaabb.','.baaaaab','baaaabab','bbabbbb.','.bbbbbb.','...bb...','........'],**B_),_pix(['........','..bb.b..','.baabab.','.baabbb.','..bbbb..','...bb...','........','........'],**B_)])
_p('solido',[Image.new('RGBA',(8,8),(255,)*4)]) # a cor lisa das partículas em 3D (cliente/Caco.java)
exec(open(os.path.dirname(os.path.abspath(__file__))+'/fagulhas.py',encoding='utf-8').read()) # 9.1: dezesseis pixels e oito momentos
if os.path.isdir(AS+'particles'):shutil.rmtree(AS+'particles')
for n,q in PT_.items():
    for i,im in enumerate(q):png(im,f'textures/particle/{n}_{i}.png')
    w(f'assets/{M}/particles/{n}.json',{'textures':[f'{M}:{n}_{i}' for i in range(len(q))]})
open(R+'particulas.txt','w').write('\n'.join(PT_)+'\n');print(len(PT_),'partículas')
if os.environ.get('VER'):
    o=Image.new('RGBA',(8*66,len(PT_)*66),(60,66,84,255))
    for j,(n,q) in enumerate(PT_.items()):
        for i,im in enumerate(q):z=im.resize((64,64),Image.NEAREST);o.paste(z,(i*66,j*66),z)
    o2=Image.new('RGBA',(3*8*66,-(-len(PT_)//3)*66),(60,66,84,255))
    for k in range(3):o2.paste(o.crop((0,k*-(-len(PT_)//3)*66,8*66,min(len(PT_),(k+1)*-(-len(PT_)//3))*66)),(k*8*66,0))
    o2.convert('RGB').save('/tmp/part.png')
# ---------- de onde sai cada partícula: osso:desenho:quantas por tick[:tamanho]; ~ = rastro da arma no golpe ----------
AURAS='''mestre arma:caos:.35:.9 lamina0:fogo:.35 lamina1:vento:.25 lamina2:sangue:.25 cabeca:faisca#ffe9a0:.12 capa:brasa#ffd257:.15 ~arma:caos:1.2 ~lamina0:fogo:.5 ~lamina1:vento:.5 ~lamina2:sangue:.5
colosso corpo:brasa#ff8f1f:.6:1.4 corpo:fogo:.2:1.2 cabeca:fumaca#3a3030:.18:1.5 braco_direito:faisca#c04dff:.12:1.3 braco_esquerdo:faisca#ffb300:.12:1.3 corpo:terra:.12:1.3 ~braco_direito:terra:1:1.4 ~braco_esquerdo:terra:1:1.4
soberano manto:sombra:.35 halo:astral:.3:1.1 cabeca:faisca#48f0d8:.1 garra_d:vazio:.12 garra_e:vazio:.12 arma:vazio:.25 corpo:runa#48f0d8:.1 ~arma:vazio:1.4
soberano_2 corpo:brasa#c070ff:.4:1.3 cabeca:faisca#7ff4e2:.3:1.2 cauda3:sombra:.3:1.2 cauda4:vazio:.3 asa_d:supremo:.2 asa_e:supremo:.2 halo:astral:.35:1.3 arma:supremo:.3 garra_d:runa#48f0d8:.06 garra_e:runa#48f0d8:.06 ~arma:supremo:1.6:1.3 ~garra_d:sombra:.4 ~garra_e:sombra:.4
conde arma:sangue:.2 halo:petala#d22a48:.2:1.2 asa_d:petala#8a1030:.12 asa_e:petala#8a1030:.12 cabeca:faisca#ff3048:.08 capa:sombra:.12 ~arma:sangue:1.4
arauto asa_d:pena#ffffff:.1:1.1 asa_e:pena#ffffff:.1:1.1 halo:luz:.25 graal:brasa#ffe9a0:.4 arma:luz:.2 corpo:runa#ffd860:.08 ~arma:luz:1.3
carcereiro lanterna:brasa#48f0d8:.5:1.2 lanterna:faisca#c8fff4:.15 correntes:wither:.08 capuz:sombra:.12 arma:faisca#48f0d8:.12 corpo:runa#48f0d8:.06 ~arma:wither:.9
guarda_aurora halo:luz:.35:1.1 halo:faisca#fff0b0:.25:1.2 asa_d:pena#fff6e0:.12:1.1 asa_e:pena#fff6e0:.12:1.1 corpo:brasa#ffc860:.35:1.2 arma:luz:.3 ~arma:luz:1.4
guarda_mares corpo:agua:.3:1.2 tent0c:agua:.12 tent2c:agua:.12 tent4c:agua:.12 cabeca:faisca#60f0ff:.12 arma:faisca#90f4ff:.3 arma:agua:.2 ~arma:agua:1.6
guarda_montanhas corpo:terra:.25:1.3 braco_direito:esporo#c8b898:.2:1.3 braco_esquerdo:esporo#c8b898:.2:1.3 cabeca:brasa#ffb040:.2 corpo:fumaca#e8eef4:.18:1.6 perna_direita:terra:.12 perna_esquerda:terra:.12
guarda_abismo halo:vazio:.35:1.1 corpo:faisca#60f0dc:.25:1.2 garra_d:vazio:.15 garra_e:vazio:.15 cauda3:sombra:.25:1.2 corpo:runa#60f0dc:.08
guarda_cinzas braco_direito:fumaca#4a4440:.25:1.7 braco_esquerdo:fumaca#4a4440:.25:1.7 corpo:brasa#ff8f1f:.7:1.4 corpo:fogo:.2:1.2 ~braco_direito:fogo:1:1.3 ~braco_esquerdo:fogo:1:1.3
guarda_crepusculo manto:sombra:.35 halo:faisca#d9a8ff:.3 asa_d:sombra:.2 asa_e:sombra:.2 cabeca:runa#b070ff:.05 arma:vazio:.2 ~arma:sombra:1.4
guarda_inverno halo:gelo:.3 asa_d:gelo:.2 asa_e:gelo:.2 corpo:fumaca#e8f6ff:.12 coroa:faisca#ffffff:.1 arma:gelo:.2 ~arma:gelo:1.4
guarda_lua corpo:faisca#b8ccff:.25 cauda:astral:.3 cabeca:brasa#6c8cf0:.2 perna_direita:brasa#b8ccff:.15 braco_direito:brasa#b8ccff:.15 ~braco_direito:astral:.7 ~braco_esquerdo:astral:.7
guarda_podridao cogumelos:esporo#b8f048:.8:1.2 manto:veneno:.2 corpo:brasa#a8f048:.25 cabeca:esporo#74cf2c:.08 arma:esporo#b8f048:.2 ~arma:veneno:1.3
guarda_tempestade halo:raio:.3 chifres:raio:.25 braco_direito:raio:.12 braco_esquerdo:raio:.12 arma:raio:.2 corpo:faisca#ffe135:.1 ~arma:raio:1.5
hidra cabeca:veneno:.12 cabeca1:veneno:.12 cabeca2:veneno:.12 queixo0:agua:.08 queixo1:agua:.08 queixo2:agua:.08 corpo:esporo#7ad83c:.2 corpo:fumaca#5a8a3a:.06:1.3 ~cabeca:veneno:.8:1.2 ~cabeca1:veneno:.8:1.2 ~cabeca2:veneno:.8:1.2
tita_areia corpo:terra:.18 braco_direito:esporo#e8c878:.35:1.2 braco_esquerdo:esporo#e8c878:.35:1.2 halo:runa#40d8e0:.14:1.2 corpo:faisca#40d8e0:.12 cabeca:faisca#ffd860:.06 ~braco_direito:terra:1.1:1.3 ~braco_esquerdo:terra:1.1:1.3
mestre_dojo braco_direito:faisca#ffe07a:.35:1.1 braco_esquerdo:faisca#ffe07a:.35:1.1 corpo:petala#ffb8c8:.12 ~braco_direito:faisca#fff4c0:1.4:1.3 ~braco_esquerdo:faisca#fff4c0:1.4:1.3 ~corpo:petala#ffb8c8:.6
forjador corpo:brasa#ffb428:.6:1.4 arma:brasa#ffc040:.5:1.2 braco_esquerdo:fumaca#3a3a42:.5:1.7 braco_esquerdo:fogo:.25 cabeca:brasa#ffd880:.4 halo:faisca#ffe0a0:.35 halo:runa#48f0d8:.12:1.2 tenaz:brasa#ff9a30:.4 ~arma:fogo:1.6:1.2 ~tenaz:fogo:.8
senhor_brasas corpo:brasa#ff8a30:.6:1.3 cabeca:fogo:.2 capa:fogo:.2 capa:fumaca#2a2026:.12:1.3 braco2_d:fogo:.2 braco2_e:fogo:.2 arma:brasa#ffc040:.35 ~arma:fogo:1.5:1.1
devorador halo:astral:.4:1.2 tampa:faisca#ff70d0:.15 tira0:vazio:.08 tira2:vazio:.08 tira4:vazio:.08 corpo:runa#b192ff:.1:1.2 lingua:sombra:.2 corpo:brasa#c0a8ff:.4 ~braco_direito:astral:.9 ~braco_esquerdo:astral:.9 ~tampa:sombra:.5
basilisco *:veneno:.08 *:esporo#7ac040:.1
cao_infernal corpo:brasa#ff8a30:.3 cabeca:fogo:.1 cauda:fogo:.08
caranguejo *:agua:.08 *:faisca#58e8d0:.05
cavaleiro_fogo arma:fogo:.18 corpo:brasa#ff8a30:.15 ~arma:fogo:1
cavaleiro_gelo arma:gelo:.14 corpo:gelo:.07 ~arma:gelo:1
cavaleiro_veneno arma:veneno:.12 corpo:esporo#8ae040:.12 ~arma:veneno:1
cavaleiro_estelar *:astral:.12 arma:faisca#d8c8ff:.1 ~arma:astral:1
corvo *:pena#4a3a78:.05 *:sombra:.05
ent *:petala#6ab840:.08 *:esporo#ffa0b0:.08
escorpiao *:brasa#ff9a30:.18
espectro *:sombra:.18 arma:vazio:.08 ~arma:vazio:.9
farao *:esporo#e8c878:.16 arma:luz:.05 ~arma:luz:.8
fenix *:fogo:.3 *:brasa#ffb040:.3 *:pena#ff9a30:.03
gargula *:brasa#ff8a40:.08 *:terra:.04
golem *:terra:.06 *:faisca#40a8f0:.06
golem_cristal *:faisca#58c8ff:.16 *:runa#58c8ff:.03
lobo_gelo *:gelo:.12
medusa *:astral:.08 *:faisca#c070ff:.12
mercador *:faisca#48f0d8:.05 *:sombra:.03
mimico *:veneno:.04
necromante *:wither:.05 *:brasa#60f0c0:.14 ~arma:wither:.5
planta *:petala#e04090:.05 *:esporo#a8f048:.12
samurai *:petala#ffa8b8:.1 arma:sangue:.05 ~arma:sangue:.9
soldado *:sombra:.08 ~arma:sombra:.7
vigia *:vazio:.08 *:faisca#c060ff:.08
viuva *:sombra:.05 *:faisca#e040ff:.05
javali_runico *:runa#4fe8d8:.05 *:faisca#4fe8d8:.05
yeti *:gelo:.16 cabeca:fumaca#ffffff:.05
espantalho *:petala#d8b048:.07
cogumelao *:esporo#d070ff:.35 *:esporo#60e8e0:.1
mariposa *:faisca#c8d0ff:.2 *:esporo#ffffff:.15
salamandra *:brasa#ff8a20:.35 *:fogo:.06
carrasco arma:brasa#ff6a20:.3 *:brasa#ff8a30:.1 *:fumaca#2a2020:.04 ~arma:fogo:1
brasalume *:brasa#ffc040:.5 *:fogo:.08
sentinela *:faisca#d080ff:.1 *:runa#d080ff:.04
arraia *:astral:.1 *:brasa#b090ff:.2
guarda_vila arma:luz:.03 ~arma:luz:.5
pet_dragao *:dragao:.08
pet_dragao_alado *:dragao:.12 *:faisca#ff70e0:.06
pet_fenix *:fogo:.15 *:brasa#ffb040:.2
pet_golem *:faisca#58c8ff:.08
pet_lobo *:gelo:.08'''
_ids={l.split()[0] for l in open(R+'monstros.txt') if l.strip()};_au={l.split()[0] for l in AURAS.split('\n')}
if _ids-_au:print('sem aura:',_ids-_au)
for l in AURAS.split('\n'):
    n,*p=l.split();os_={o[0] for o in le_malha(AS+f'malhas/monstro/{n}.bin')} if os.path.exists(AS+f'malhas/monstro/{n}.bin') else print('sem malha',n) or set()
    for q in p:
        a=q.lstrip('~').split(':');assert a[1].split('#')[0] in PT_,q
        if a[0]!='*' and a[0] not in os_:print('osso não existe:',n,a[0])
open(R+'auras.txt','w').write(AURAS+'\n')
