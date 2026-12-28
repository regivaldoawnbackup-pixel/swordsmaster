# O Reino Partido (4.0): blocos, biomas, terreno, estruturas, itens e o chefe; usado por porta.py depois de rpg.py
import random as _rb
_rgb=lambda h:np.array([int(h[i:i+2],16) for i in(0,2,4)],float)
def _ruido(sem,forte=.16,e=16):
    r=np.random.default_rng(sem);a=r.random((e,e));b=r.random((e//2,e//2)).repeat(2,0).repeat(2,1);return 1+forte*((a*.6+b*.4)-.5)*2
def _bl(n,a):png(Image.fromarray(np.dstack([np.clip(a[...,:3],0,255),a[...,3] if a.shape[-1]==4 else np.full(a.shape[:2],255)]).astype(np.uint8)),f'textures/block/{n}.png')
def chapa(cor,sem,forte=.16):return _rgb(cor)[None,None]*_ruido(sem,forte)[...,None]
def bloco(n,a,b,modelo=None,cai=None,estado=None,item=None):
    pt[f'block.{M}.{n}'],en[f'block.{M}.{n}']=a,b;t=f'{M}:block/{n}'
    if modelo is not False:w(f'assets/{M}/models/block/{n}.json',modelo or {'parent':'minecraft:block/cube_all','textures':{'all':t}})
    w(f'assets/{M}/blockstates/{n}.json',estado or {'variants':{'':{'model':t}}});w(f'assets/{M}/models/item/{n}.json',item or {'parent':t})
    w(f'data/{M}/loot_table/blocks/{n}.json',cai or {'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'{M}:{n}'}]}]})
_so=lambda n:{'type':'minecraft:item','name':f'{M}:{n}'}
_SEDA={'condition':'minecraft:match_tool','predicate':{'predicates':{'minecraft:enchantments':[{'enchantments':'minecraft:silk_touch','levels':{'min':1}}]}}}
_eixo=lambda n:{'variants':{'axis=y':{'model':f'{M}:block/{n}'},'axis=x':{'model':f'{M}:block/{n}','x':90,'y':90},'axis=z':{'model':f'{M}:block/{n}','x':90}}}
# ---------- chão e pedra ----------
yy,xx=np.mgrid[0:16,0:16];r=_rb.Random(7)
a=chapa('6f7186',1,.12)
for k in range(5):
    x,y=r.randrange(16),r.randrange(16)
    for _ in range(9):a[y%16,x%16]=_rgb('4a4b60');a[(y+1)%16,x%16]=_rgb('8a8ca2');x+=r.choice((-1,0,1));y+=r.choice((0,1,1))
_bl('rocha_partida',a);PEDRA=a
bloco('rocha_partida','Rocha Partida','Sundered Rock')
t=chapa('7c7e94',2,.1);l=(yy%8==7)|((xx+(yy//8%2)*8)%16==15);t[l]=_rgb('3c3d50');t[(yy%8==0)&~l]*=1.18;t[(yy%8==6)&~l]*=.84;_bl('tijolos_partidos',t);bloco('tijolos_partidos','Tijolos Partidos','Sundered Bricks')
t=chapa('8a8ca4',3,.06);b_=(yy==0)|(xx==0);c_=(yy==15)|(xx==15);t[b_]*=1.2;t[c_]*=.66;m=np.abs(np.hypot(xx-7.5,yy-7.5)-4.5)<.7;t[m]=_rgb('b98aff');t[(np.abs(xx-7.5)<1)&(yy>2)&(yy<13)]=_rgb('d8c0ff');_bl('rocha_entalhada',t);bloco('rocha_entalhada','Rocha Entalhada','Chiseled Sundered Rock')
TERRA=chapa('4e4a5e',4,.3);_bl('terra_partida',TERRA);bloco('terra_partida','Terra Partida','Sundered Soil')
def grama(n,topo,a,b,sem):
    t=chapa(topo,sem,.26);r=np.random.default_rng(sem);t[r.random((16,16))>.93]*=1.25;_bl(n+'_topo',t);s=TERRA.copy();h=3+(r.random(16)*2.6).astype(int)
    for x in range(16):s[:h[x],x]=t[:h[x],x]*(1.02-.05*np.arange(h[x]))[:,None]
    _bl(n+'_lado',s);q=f'{M}:block/{n}';bloco(n,a,b,{'parent':'minecraft:block/cube_bottom_top','textures':{'top':q+'_topo','side':q+'_lado','bottom':f'{M}:block/terra_partida'}},{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:alternatives','children':[{**_so(n),'conditions':[_SEDA]},_so('terra_partida')]}]}]})
grama('grama_prata','9fb8c8','Grama de Prata','Silver Grass',5);grama('grama_rubra','b04a3c','Grama Rubra','Crimson Grass',6)
t=chapa('34303a',8,.34);r=np.random.default_rng(8);t[r.random((16,16))>.965]=_rgb('ff8a2c');_bl('cinza_viva',t);bloco('cinza_viva','Cinza Viva','Living Ash')
t=chapa('a8c8ec',9,.1);t[((xx+yy)%7==0)]*=1.14;t[((xx-yy)%9==0)]*=.86;_bl('chao_cristal',t);bloco('chao_cristal','Chão de Cristal','Crystal Ground')
t=chapa('ff8a2c',10,.2);d=np.minimum.reduce([np.hypot((xx-a+8)%16-8,(yy-b+8)%16-8) for a,b in((3,4),(11,3),(7,10),(14,12),(1,13))]);t[d>3.3]=_rgb('4a2420');t[d<1.4]=_rgb('ffe27a');_bl('brasa_viva',t);bloco('brasa_viva','Brasa Viva','Living Ember')
# cristal que deixa ver através
t=np.dstack([chapa('b48cff',11,.1),np.full((16,16),150.)]);q=((xx+yy*2)%11<2);t[q,:3]=_rgb('e8d8ff');t[q,3]=210;bd=(xx==0)|(yy==0)|(xx==15)|(yy==15);t[bd,:3]=_rgb('c4a0ff');t[bd,3]=180;_bl('cristal_partido',t);bloco('cristal_partido','Cristal Partido','Sundered Crystal')
# minério
t=PEDRA.copy();r=_rb.Random(21)
for x,y in((3,3),(10,2),(6,8),(12,10),(2,12),(9,13)):
    for i,j,c in((0,0,'f8f0ff'),(1,0,'c89aff'),(0,1,'c89aff'),(1,1,'8a4af0'),(2,1,'5a2ab0'),(-1,0,'2a1850'),(0,-1,'2a1850'),(1,2,'2a1850')):t[(y+j)%16,(x+i)%16]=_rgb(c)
_bl('minerio_reinita',t);bloco('minerio_reinita','Minério de Reinita','Reinite Ore',cai={'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:alternatives','children':[{**_so('minerio_reinita'),'conditions':[_SEDA]},{**_so('reinita'),'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':1,'max':2}},{'function':'minecraft:apply_bonus','enchantment':'minecraft:fortune','formula':'minecraft:ore_drops'}]}]}]}]})
# ---------- árvores ----------
def arvore(n,casca,miolo,folha,a,b,c,d,sem):
    r=np.random.default_rng(sem);t=chapa(casca,sem,.1)*(1+.18*(r.random(16)-.5))[None,:,None];t[r.random((16,16))>.95]*=.6;_bl('tronco_'+n,t);u=chapa(miolo,sem+1,.08);d_=np.maximum(np.abs(xx-7.5),np.abs(yy-7.5));u[(d_.astype(int)%2==0)]*=.86;u[d_>6.6]=t[d_>6.6];_bl(f'tronco_{n}_topo',u);q=f'{M}:block/tronco_{n}'
    bloco('tronco_'+n,a,b,{'parent':'minecraft:block/cube_column','textures':{'end':q+'_topo','side':q}},estado=_eixo('tronco_'+n))
    p=chapa(miolo,sem+2,.08);p[yy%4==3]*=.66;p[(yy%4==0)]*=1.1
    for i in range(4):p[i*4:i*4+4,(5+i*7)%16]*=.72
    _bl('tabuas_'+n,p);bloco('tabuas_'+n,'Tábuas '+c,d+' Planks');w(f'data/{M}/recipe/tabuas_{n}.json',{'type':'minecraft:crafting_shapeless','category':'building','group':'planks','ingredients':[IM('tronco_'+n)],'result':{'id':f'{M}:tabuas_{n}','count':4}})
    f=np.dstack([chapa(folha,sem+3,.34),np.full((16,16),255.)]);z=r.random((16,16));f[z>.86,3]=0;f[z<.1,:3]*=1.3;_bl('folhas_'+n,f)
    bloco('folhas_'+n,'Folhas '+c,d+' Leaves',cai={'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:alternatives','children':[{**_so('folhas_'+n),'conditions':[{'condition':'minecraft:any_of','terms':[_SEDA,{'condition':'minecraft:match_tool','predicate':{'items':'minecraft:shears'}}]}]},{'type':'minecraft:item','name':'minecraft:stick','conditions':[{'condition':'minecraft:random_chance','chance':.06}]}]}]}]})
arvore('prata','c4ccd8','e2dcd0','8fb4d8','Tronco de Prata','Silver Log','de Prata','Silver',30);arvore('rubro','4a2a30','a85a48','d8583c','Tronco Rubro','Crimson Log','Rubras','Crimson',40)
# ---------- plantas ----------
def planta_(n,a,b,des,cores,leva=True):
    im=np.zeros((16,16,4));
    for y,l in enumerate(des):
        for x,c in enumerate(l):
            if c in cores:im[y+16-len(des),x+(16-len(l))//2]=(*_rgb(cores[c]),255)
    _bl(n,im);q=f'{M}:block/{n}';bloco(n,a,b,{'parent':'minecraft:block/cross','textures':{'cross':q},'render_type':'cutout'},item={'parent':'minecraft:item/generated','textures':{'layer0':q}},cai=None if leva else {'type':'minecraft:block','pools':[{'rolls':1,'entries':[{**_so(n),'conditions':[{'condition':'minecraft:match_tool','predicate':{'items':'minecraft:shears'}}]}]}]})
planta_('capim_prata','Capim de Prata','Silver Grass Tuft',['..l.....m...l...','..m..l..m...m.l.','l.m..m.lm.l.m.m.','m.md.m.mm.m.md.m','md.d.mdmd.mdmd.m','.d.dmd.md.md.dmd','.ddd.d.dd.dd.dd.'],dict(l='dff0f8',m='a8c4d4',d='6f8a9c'),False)
planta_('flor_lamina','Flor de Lâmina','Bladebloom',['.......w.......','......wsw......','......wsw......','...w..wsw..w...','..wsw.wsw.wsw..','..wsw.wsw.wsw..','...wsw.v.wsw...','....wsvpvsw....','.....gvpvg.....','......gvg......','.......m.......','.......m..m....','....m..m.m.....','.....m.mm......','......mm.......'],dict(w='f4f8ff',s='a8b4cc',v='8a4af0',p='e8c8ff',g='d8a040',m='5a7a8a'))
planta_('broto_brasa','Broto de Brasa','Ember Sprout',['......y.......','.....yoy...y..','..y..oro..yoy.','.yoy.oro..oro.','.oro..k...oro.','.oro.kk....k..','..k..k....kk..','..kk.k...kk...','...kkk..kk....','.....kkkk.....'],dict(y='fff0a0',o='ff9a2c',r='e0481c',k='2a2228'))
planta_('dente_cristal','Dente de Cristal','Crystal Fang',['.......w......','......wlw.....','......wlm..w..','..w...wlm.wlm.','.wlm..wlm.wlm.','.wlm.wllmdwlm.','.wlmdwllmdwlmd','.wlmdwllmdwlmd'],dict(w='ffffff',l='c8e8ff',m='7ab0f0',d='4a70c0'))
# ---------- etiquetas ----------
def tag(p,*l):
    f=R+f'data/{p}.json';t=json.load(open(f)) if os.path.exists(f) else {'values':[]};t['values']+=[x if ':' in x else f'{M}:{x}' for x in l if (x if ':' in x else f'{M}:{x}') not in t['values']];w(f'data/{p}.json',t)
_ro=('rocha_partida','tijolos_partidos','rocha_entalhada','minerio_reinita','brasa_viva','chao_cristal','cristal_partido','ancora_fenda');_te=('grama_prata','grama_rubra','terra_partida','cinza_viva')
tag('minecraft/tags/block/mineable/pickaxe',*_ro);tag('minecraft/tags/block/mineable/shovel',*_te);tag('minecraft/tags/block/mineable/axe','tronco_prata','tronco_rubro','tabuas_prata','tabuas_rubro');tag('minecraft/tags/block/mineable/hoe','folhas_prata','folhas_rubro')
tag('minecraft/tags/block/needs_diamond_tool','minerio_reinita')
for t in('block','item'):tag(f'minecraft/tags/{t}/logs_that_burn','tronco_prata','tronco_rubro');tag(f'minecraft/tags/{t}/planks','tabuas_prata','tabuas_rubro');tag(f'minecraft/tags/{t}/leaves','folhas_prata','folhas_rubro')
tag('minecraft/tags/block/dirt',*_te);tag('minecraft/tags/block/overworld_carver_replaceables','rocha_partida','chao_cristal',*_te)
receita('tijolos_partidos',['RR','RR'],{'R':IM('rocha_partida')},4);receita('rocha_entalhada',['T','T'],{'T':IM('tijolos_partidos')},2)
# ---------- itens ----------
ARTE['desenha']({k:_e(v) for k,v in dict(
 reinita="P('M16 1 L26 9 L28 20 L19 31 L8 28 L4 15Z','#5a2ab0')+P('M16 1 L26 9 L17 15Z','#e8d0ff')+P('M16 1 L17 15 L4 15Z','#b98aff')+P('M17 15 L26 9 L28 20 L19 31Z','#8a4af0')+P('M4 15 L17 15 L19 31 L8 28Z','#7038d8')+C(12,10,1.400,'#ffffff')",
 placa_oca="P('M5 5 L16 2 L27 5 L26 19 L16 30 L6 19Z','#5a6078')+P('M8 7.500 L16 5.500 L24 7.500 L23 18 L16 26 L9 18Z','#a8b0c4')+P('M16 5.500 L24 7.500 L23 18 L16 26Z','#868ea6')+P('M12 11 L20 11 L18 19 L14 19Z','#120a24')+C(16,14,1.700,'#b98aff')+T('M5 5 L8 7.500 M27 5 L24 7.500','#d8a040',1.600)",
 galhada_lamina="T('M16 31 C15 24 12 20 9 15','#e8c8a0',2.600)+P('M9 16 L3 4 L10 9 L11 1 L15 12 L12 18Z','#dfe6f4')+P('M16 26 L18 14 L23 3 L24 12 L30 9 L23 19 L18 28Z','#dfe6f4')+T('M4.500 6 L10 14 M11.500 3 L12.500 13 M23 5 L20 17 M28.500 10.500 L21 18','#8e98b4',1.300)+T('M8 16 L13 18 M17 23 L21 21','#d8a040',2)",
 quelicera_cristal="P('M6 2 C16 3 26 10 25 21 C24 27 19 30 13 31 C18 26 19 21 15 16 C11 12 6 12 4 8Z','#4a90e0')+P('M6 2 C14 4 22 10 22 19 C22 24 19 28 15 30 C19 24 19 19 15 14.500 C11 11 7 10 4 8Z','#bfefff')+T('M7 4 C14 6 20 12 20 19','#ffffff',1.400)+P('M3 3 L9 1 L8 10 L3 9Z','#3c4a6a')",
 nucleo_forjado="C(16,16,14,'#2a2024')+C(16,16,10.500,'#a85a2c')+C(16,16,7.500,'#ff6a14')+C(16,16,4.500,'#ffd84a')+C(15,14.500,1.600,'#fffbe0')+T('M16 2 V7 M16 25 V30 M2 16 H7 M25 16 H30 M6 6 L9.500 9.500 M22.500 22.500 L26 26 M26 6 L22.500 9.500 M9.500 22.500 L6 26','#5a4a50',2)",
 fio_vivo="P('M27 1 L30 4 L14 22 L10 18Z','#e4eaf6')+P('M27 1 L28.500 2.500 L12 20 L10 18Z','#ffffff')+P('M7 16 L16 25 L14 27 L5 18Z','#d8a040')+P('M8 21 L11 24 L5 30 L2 27Z','#2a1850')+C(11,21,2.200,'#b98aff')+T('M20 14 C24 18 22 24 27 27','#b98aff',1.400)+T('M23 10 C27 13 27 18 30 19','#d8b0ff',1.200)",
 fragmento_coroa="P('M3 27 L5 10 L10 17 L14 4 L18 16 L20 13 L17 28Z','#c8a050')+P('M3 27 L5 10 L7 14 L6 27Z','#f0d080')+P('M17 28 L20 13 L22 17 L20.500 26Z','#8a6a28')+C(14,5,1.800,'#e8c8ff')+C(11,22,2.600,'#8a4af0')+C(10.200,21.200,.9,'#ffffff')+T('M22 9 L25 12 L23 15 L27 19 L25 25','#b98aff',1.500)+C(28,7,1.200,'#b98aff')",
 pagina_rei="P('M6 3 L26 2 L27 29 L22 27 L17 30 L12 28 L6 30Z','#e8dcc0')+P('M20 2.300 L26 2 L27 29 L22 27Z','#cbb98e')+T('M9 8 H22 M9 12 H23 M9 16 H20 M9 20 H23','#5a4a6a',1.300)+C(16,25,2.600,'#8a4af0')+T('M13 6 L17 12 L14 17 L18 24','#8a7a5a',1)",
 art_coroa_partida="P('M2 26 L3 9 L8 16 L11 4 L15 14 L14 27Z','#c8a050')+P('M17.500 28 L18 15 L22 6 L25 17 L30 11 L29 27Z','#8a8c9c')+P('M2 22 H14.200 V27 L2 26Z','#f0d080')+P('M17.700 23 L29.300 22 L29 27 L17.500 28Z','#6a6c7a')+C(8,24.500,1.700,'#b98aff')+C(23.500,25,1.700,'#48485a')+T('M16 3 L15.500 10 L17 16 L15.800 22 L16.500 30','#e8c8ff',1.700)+C(11,4.500,1.300,'#ffffff')").items()})
_g21=dict(ARTE);exec(open(LOC+'arte21.py',encoding='utf-8').read(),_g21)
ARTE['desenha']({'selo_rei_partido':_g21['_selo']('#8a4ad0','#1a0c38',_e("P('M8 22 L9 11 L13 16 L15.300 8 L15.300 22Z','#c8a050')+P('M16.700 22 L16.700 9 L19 16 L23 11 L24 22Z','#9a9cac')+T('M16 6 V25','#f0e0ff',1.300)"))})
for x in((4,'reinita','Reinita','Reinite','Minério do Reino Partido, com picareta de diamante','Ore of the Sundered Realm, with a diamond pickaxe'),(4,'placa_oca','Placa Oca','Hollow Plate','Cai da Armadura Vazia','Drops from the Hollow Armor'),(4,'galhada_lamina','Galhada de Lâmina','Blade Antler','Cai do Cervo de Lâminas','Drops from the Blade Stag'),(4,'quelicera_cristal','Quelícera de Cristal','Crystal Fang Claw','Cai do Rastejante de Cristal','Drops from the Crystal Crawler'),(4,'nucleo_forjado','Núcleo Forjado','Forged Core','Cai do Forjado','Drops from the Forgeborn'),(4,'fio_vivo','Fio Vivo','Living Edge','Cai da Lâmina Viva','Drops from the Living Blade'),(6,'fragmento_coroa','Fragmento da Coroa','Crown Shard','Cai do Rei Partido','Drops from the Sundered King')):raro(x[1],x[0],*x[2:])
item_novo('selo_rei_partido','Selo do Rei Partido','Sundered King Seal')
PAGS=(('A Primeira Lâmina','The First Blade','O rei pediu ao Forjador uma espada que cortasse qualquer coisa. O Forjador perguntou três vezes se ele tinha certeza.','The king asked the Smith for a sword that could cut anything. The Smith asked three times if he was sure.'),
 ('O Corte','The Cut','No dia da coroação, ele ergueu a lâmina para o povo ver. Ela cortou o céu, depois o chão, depois o próprio rei.','On coronation day he raised the blade for the people to see. It cut the sky, then the ground, then the king himself.'),
 ('As Duas Metades','The Two Halves','Uma metade virou pedra e esqueceu o próprio nome. A outra virou luz e não consegue parar de lembrar.','One half turned to stone and forgot its own name. The other turned to light and cannot stop remembering.'),
 ('Os que Ficaram','Those Who Stayed','Os cavaleiros sumiram, mas as armaduras continuam de guarda. Ninguém contou a elas que a guerra acabou.','The knights vanished, but their armor still stands guard. No one told them the war is over.'),
 ('O Último Pedido','The Last Request','Se você achar esta página, traga uma lâmina feita com as próprias mãos. Só quem forja pode desfazer o corte.','If you find this page, bring a blade made with your own hands. Only one who forges can undo the cut.'))
for i,(a,b,c,d) in enumerate(PAGS):
    n=f'pagina_rei_{i+1}';item_novo(n,f'Página do Rei {i+1}: {a}',f"King's Page {i+1}: {b}");w(f'assets/{M}/models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':f'{M}:item/pagina_rei'}});nv(f'pagina.{i+1}',c,d)
nvs(('pagina.dica','Clique com o botão direito para ler. Baús do Reino Partido.','Right-click to read. Chests of the Sundered Realm.'),('pagina.conta','%s de 5 páginas lidas','%s of 5 pages read'))
_b=json.load(open(R+'bonus.json'));_b['artefatos']['coroa_partida']={'chance':30,'mobs':[f'{M}:rei_partido'],'b':{'dano':20,'danoChefe':15,'critico':8,'defesa':10,'vida':8},'classe':''};json.dump(_b,open(R+'bonus.json','w'),separators=(',',':'))
item_novo('art_coroa_partida','Coroa Partida','Sundered Crown');acresc('artefatos.txt','art_coroa_partida');nvs(('art.coroa_partida','+20%% de dano; +15%% em chefes; +8%% de crítico; 10%% menos dano recebido; +4 corações','+20%% damage; +15%% on bosses; +8%% critical; 10%% less damage taken; +4 hearts'),('art.coroa_partida.onde','Rei Partido','Sundered King'))
# a arma do Rei
_q,_pal=FORJA.no_jogo(FORJA.faz('partida'));_q=[[v*(1.18 if k<20 and k%5<2 else 1) for k,v in enumerate(q)] for q in _q];compacta('arma/lamina_partida',_q);png(_pal,'textures/arma/lamina_partida.png');png(FORJA.icone(FORJA.desenho('partida'),64,4,'lamina_partida'),'textures/item/lamina_partida.png')
item_novo('lamina_partida','Lâmina Partida','Sundered Blade','handheld');nvs(('reliquia.lamina_partida.golpe','O corte acontece duas vezes, e o segundo atravessa quem estiver perto','The cut happens twice, and the second pierces whoever is near'),('reliquia.lamina_partida.poder','Parte o chão à sua frente em três fendas de luz','Splits the ground ahead of you into three rifts of light'))
rf('selo_rei_partido',['PGN','FEF','QRQ'],P='*placa_oca',G='*galhada_lamina',N='*nucleo_forjado',F='*fio_vivo',E='*essencia',Q='*quelicera_cristal',R='*reinita')
rf('lamina_partida',['RCR','FNF','EGE'],R='*reinita',C='*fragmento_coroa',F='*fio_vivo',N='netherite_block',E='*essencia',G='*graveto_divino');rf('art_coroa_partida',['C C','CEC'],C='*fragmento_coroa',E='*essencia')
for i in(4,5):w(f'data/{M}/recipe/joia_{i+1}_reinita.json',{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[IM(f'joia_{i}'),IM(f'joia_{i}')]+[IM('reinita')]*4,'result':{'id':f'{M}:joia_{i+1}','count':1}})
# ---------- âncora: o caminho de ida e volta ----------
m=Mesa('ancora_fenda');_rx=('runa','241634','c06cff')
m.c((1,0,1),(14,2,14),_rx);m.c((2,2,2),(12,1,12),_ou);m.c((3,3,3),(10,1.200,10),('pedra','3a3450'))
for x in(1.200,12.300):m.c((x,3,6.500),(2.500,10,3),('metal','8a90a8'));m.c((x-.3,12.500,6.100),(3.100,1.400,3.800),_ou);m.c((x+.4,13.900,7.100),(1.700,2,1.700),_cr(3),('y',45),1)
m.c((4,4.200,7.400),(8,9.500,1.200),('brilho','f0d8ff','6a2ad0'),None,1);m.c((5.500,5.700,7.100),(5,6.500,1.800),('brilho','ffffff','b070ff'),None,1);m.c((6.400,3.900,3.400),(3.200,.8,2.600),_cr(3),None,1);m.c((6.400,3.900,10),(3.200,.8,2.600),_cr(3),None,1);m.fecha(12)
pt[f'block.{M}.ancora_fenda'],en[f'block.{M}.ancora_fenda']='Âncora da Fenda','Rift Anchor';nv('item.ancora_fenda.onde','Leva ao Reino Partido e traz de volta','Leads to the Sundered Realm and back')
rf('ancora_fenda',['SJS','EOE','SOS'],S='*estilhaco_fenda',J='*joia_4',E='*essencia',O='obsidian')
nvs(('reino.entrou','O Reino Partido','The Sundered Realm'),('reino.entrou.sub','Cuidado com as beiradas','Mind the edges'),('reino.voltou','Você voltou','You are back'),('reino.vazio','A queda custou caro. O reino devolveu você ao chão.','The fall was costly. The realm put you back on the ground.'),('reino.fraco','Recomendado do nível 80 em diante. Clique de novo para ir assim mesmo.','Recommended from level 80 on. Click again to go anyway.'),('reino.outro','A âncora só funciona no mundo normal e no Reino Partido','The anchor only works in the Overworld and the Sundered Realm'))
# ---------- portal: o rasgo no céu, com a luz do outro lado escorrendo ----------
def _portal():
    n,q=16,32;y,x=np.mgrid[0:n,0:n].astype(float);o=np.zeros((n*q,n,4),np.uint8);R_=np.random.default_rng(46);fio=[(R_.integers(0,16),R_.integers(0,16),R_.choice((-1,1)),R_.integers(1,3)) for _ in range(7)]
    pal=[tuple(int(k[i:i+2],16) for i in(0,2,4)) for k in('1a0c38','2e1666','4a22a0','6a38d8','8f62f4','b79aff','e2dcff')]
    for f in range(q):
        a=2*np.pi*f/q;v=np.sin((x+y)*np.pi/8+a)+np.sin((x-2*y)*np.pi/8-a)*.8+np.sin(y*np.pi/4+2*a+np.sin(x*np.pi/8+a)*1.2)*.7
        k=np.clip(((v+2.5)/5*4.6).round().astype(int),0,4)
        for px,py,d,vel in fio: # cortes claros que sobem na diagonal
            for i in range(4):k[(py-f*vel//2-i)%16,(px+d*i)%16]=6 if i in(1,2) else 5
        for j in range(n):
            for i in range(n):o[f*n+j,i]=pal[k[j,i]]+((150,165,180,190,200,225,240)[k[j,i]],)
    return Image.fromarray(o)
png(_portal(),'textures/block/portal_reino.png');w(f'assets/{M}/textures/block/portal_reino.png.mcmeta',{'animation':{'frametime':2,'interpolate':True}})
for _s,_a,_b,_f in(('x',[0,0,6],[16,16,10],('north','south')),('z',[6,0,0],[10,16,16],('east','west'))):w(f'assets/{M}/models/block/portal_reino_{_s}.json',{'textures':{'particle':f'{M}:block/portal_reino','p':f'{M}:block/portal_reino'},'elements':[{'from':_a,'to':_b,'faces':{k:{'uv':[0,0,16,16],'texture':'#p'} for k in _f}}]})
w(f'assets/{M}/blockstates/portal_reino.json',{'variants':{f'axis={k}':{'model':f'{M}:block/portal_reino_{k}'} for k in 'xz'}})
pt[f'block.{M}.portal_reino'],en[f'block.{M}.portal_reino']='Portal do Reino Partido','Sundered Realm Portal'
w(f'data/{M}/tags/block/moldura_portal.json',{'values':[f'{M}:{k}' for k in('tijolos_aco','entalhado_aco','placa_aco','pilar_aco','tijolos_partidos','rocha_entalhada','rocha_partida','placa_partido','pilar_partido')]})
nvs(('reino.moldura','A moldura não fechou: faça em pé, de 4 de largura por 5 de altura, com Tijolos de Aço Rúnico','The frame is not closed: build it standing, 4 wide and 5 tall, with Runic Steel Bricks'),('reino.fraco.portal','Recomendado do nível 80 em diante. Saia do portal para não ir.','Recommended from level 80 on. Step out of the portal to stay.'),('jei.uso.portal','Moldura em pé de 4 por 5; use o estilhaço por dentro','Standing 4 by 5 frame; use the splinter inside it'))
# ---------- terreno ----------
_n=lambda q,h=1,v=0:{'type':'minecraft:noise','noise':'minecraft:'+q,'xz_scale':h,'y_scale':v}
_ad=lambda a,b,*c:_ad({'type':'minecraft:add','argument1':a,'argument2':b},*c) if c else {'type':'minecraft:add','argument1':a,'argument2':b}
_mu=lambda a,b:{'type':'minecraft:mul','argument1':a,'argument2':b};_mi=lambda a,b:{'type':'minecraft:min','argument1':a,'argument2':b};_ma_=lambda a,b:{'type':'minecraft:max','argument1':a,'argument2':b};_ab=lambda a:{'type':'minecraft:abs','argument':a}
_cl=lambda a,x,y:{'type':'minecraft:clamp','input':a,'min':x,'max':y};_gy=lambda a,b:{'type':'minecraft:y_clamped_gradient','from_y':0,'to_y':256,'from_value':a,'to_value':b}
_dist=_ab(_n('continentalness',2.2));_CH=96
_topo=_ad(_gy(_CH/64,(_CH-256)/64),_mu(.2,_n('erosion',1.4)),_mu(.13,_n('ridge',1.3)),_mu(.04,_n('surface',1)))
_fundo=_ad(_gy(-34/64,222/64),_mu(.3,_n('ridge',2.2)),_mu(.16,_n('surface',.8)),_cl(_mu(1.7,_ad(-.5,_dist)),-.85,0))
_massa=_mi(_mi(_ad(_topo,_mu(.05,_n('surface',1,1))),_ad(_fundo,_mu(.06,_n('surface',1,1)))),_mu(6,_ad(-.085,_dist,_mu(.03,_n('surface',1.5)))))
_ponte=_mi(_mu(9,_ad(.045,_mu(-1,_ab(_n('ridge',1.1))))),_mu(8,_ad(.05,_mu(-1,_ab(_ad(_gy(-90/64,166/64),_mu(.1,_n('erosion',2))))))))
_ilhas=_ad(-.62,_n('surface',.45,.7),_mu(-1,_ab(_gy(-168/38,88/38))))
_z0=0.0
_rot={k:_z0 for k in('barrier','fluid_level_floodedness','fluid_level_spread','lava','continents','erosion','depth','ridges','initial_density_without_jaggedness','vein_toggle','vein_ridged','vein_gap')}
_sh=lambda q,s:{'type':'minecraft:shifted_noise','noise':'minecraft:'+q,'shift_x':'minecraft:shift_x','shift_y':0.0,'shift_z':'minecraft:shift_z','xz_scale':s,'y_scale':0.0}
_rot.update(temperature=_sh('temperature',.6),vegetation=_sh('vegetation',.6),final_density={'type':'minecraft:squeeze','argument':_mu(.64,{'type':'minecraft:interpolated','argument':_ma_(_ma_(_massa,_ponte),_ilhas)})})
_B=lambda n:{'type':'minecraft:block','result_state':{'Name':f'{M}:{n}'}};_se=lambda c,t:{'type':'minecraft:condition','if_true':c,'then_run':t};_sq=lambda *l:{'type':'minecraft:sequence','sequence':list(l)}
_ch=lambda f:{'type':'minecraft:stone_depth','offset':0,'surface_type':'floor','add_surface_depth':f,'secondary_depth_range':0};_bi=lambda n:{'type':'minecraft:biome','biome_is':[f'{M}:{n}']}
BIO=dict(campos_laminas=('grama_prata','terra_partida'),bosque_rubro=('grama_rubra','terra_partida'),ermo_cristal=('chao_cristal','chao_cristal'),forja_morta=('cinza_viva','cinza_viva'))
w(f'data/{M}/worldgen/noise_settings/reino.json',{'sea_level':-64,'disable_mob_generation':False,'aquifers_enabled':False,'ore_veins_enabled':False,'legacy_random_source':False,'default_block':{'Name':f'{M}:rocha_partida'},'default_fluid':{'Name':'minecraft:air'},'noise':{'min_y':0,'height':256,'size_horizontal':1,'size_vertical':2},'noise_router':_rot,'spawn_target':[],
 'surface_rule':_sq(*[_se(_bi(k),_sq(_se(_ch(False),_B(a)),_se(_ch(True),_B(b)))) for k,(a,b) in BIO.items()])})
_p1=lambda t,h:{'temperature':t,'humidity':h,'continentalness':0.0,'erosion':0.0,'weirdness':0.0,'depth':0.0,'offset':0.0}
w(f'data/{M}/dimension/reino.json',{'type':f'{M}:reino','generator':{'type':'minecraft:noise','settings':f'{M}:reino','biome_source':{'type':'minecraft:multi_noise','biomes':[{'biome':f'{M}:{k}','parameters':_p1(*v)} for k,v in dict(campos_laminas=(.35,-.35),bosque_rubro=(.35,.35),ermo_cristal=(-.35,.35),forja_morta=(-.35,-.35)).items()]}}})
w(f'data/{M}/dimension_type/reino.json',{'ultrawarm':False,'natural':False,'coordinate_scale':1.0,'has_skylight':True,'has_ceiling':False,'ambient_light':.12,'piglin_safe':False,'bed_works':True,'respawn_anchor_works':False,'has_raids':False,'logical_height':256,'min_y':0,'height':256,'infiniburn':'#minecraft:infiniburn_overworld','effects':'minecraft:overworld','monster_spawn_light_level':15,'monster_spawn_block_light_limit':7})
# ---------- o que cresce ----------
def cf(n,t,c):w(f'data/{M}/worldgen/configured_feature/{n}.json',{'type':t,'config':c})
def pf(n,f,*p):w(f'data/{M}/worldgen/placed_feature/{n}.json',{'feature':f if ':' in f else f'{M}:{f}','placement':[*p,{'type':'minecraft:biome'}]})
_st=lambda n,**k:{'Name':f'{M}:{n}',**({'Properties':k} if k else {})};_sp=lambda n,**k:{'type':'minecraft:simple_state_provider','state':_st(n,**k)};_q={'type':'minecraft:in_square'};_hm={'type':'minecraft:heightmap','heightmap':'MOTION_BLOCKING_NO_LEAVES'};_hw={'type':'minecraft:heightmap','heightmap':'WORLD_SURFACE_WG'};_co=lambda n:{'type':'minecraft:count','count':n};_rar=lambda n:{'type':'minecraft:rarity_filter','chance':n}
_em=lambda *b:{'type':'minecraft:block_predicate_filter','predicate':{'type':'minecraft:matching_blocks','offset':[0,-1,0],'blocks':[f'{M}:{x}' for x in b]}}
def arv(n,t,alt,r,tipo='straight'):cf('arvore_'+n,'minecraft:tree',{'ignore_vines':True,'force_dirt':False,'minimum_size':{'type':'minecraft:two_layers_feature_size','limit':1,'lower_size':0,'upper_size':1},'dirt_provider':_sp('terra_partida'),'trunk_provider':_sp('tronco_'+t,axis='y'),'foliage_provider':_sp('folhas_'+t,distance='7',persistent='false',waterlogged='false'),'decorators':[],
 'trunk_placer':{'type':f'minecraft:{tipo}_trunk_placer','base_height':alt[0],'height_rand_a':alt[1],'height_rand_b':alt[2]},'foliage_placer':({'type':'minecraft:fancy_foliage_placer','radius':r,'offset':4,'height':4} if tipo=='fancy' else {'type':'minecraft:blob_foliage_placer','radius':r,'offset':0,'height':3})})
arv('prata','prata',(6,3,2),2);arv('rubra','rubro',(9,5,3),2,'fancy');arv('rubra_baixa','rubro',(5,2,1),2)
pf('arvore_prata','arvore_prata',_co(2),_q,_hm,_em('grama_prata'));pf('arvore_rubra','arvore_rubra',_co(7),_q,_hm,_em('grama_rubra'));pf('arvore_rubra_baixa','arvore_rubra_baixa',_co(4),_q,_hm,_em('grama_rubra'))
for n,f,c,b in(('espada_petrea','espada_petrea',3,('grama_prata','grama_rubra')),('espigao_cristal','espigao_cristal',-2,('chao_cristal',)),('coluna_brasa','coluna_brasa',-1,('cinza_viva',))):cf(n,f'{M}:{f}',{});pf(n,n,_rar(c) if c>0 else _co(-c),_q,_hw,_em(*b))
def moita(n,q,t,*b):cf(n,'minecraft:random_patch',{'tries':t,'xz_spread':7,'y_spread':3,'feature':{'feature':{'type':'minecraft:simple_block','config':{'to_place':_sp(n)}},'placement':[{'type':'minecraft:block_predicate_filter','predicate':{'type':'minecraft:all_of','predicates':[{'type':'minecraft:matching_blocks','blocks':'minecraft:air'},{'type':'minecraft:matching_blocks','offset':[0,-1,0],'blocks':[f'{M}:{x}' for x in b]}]}}]}});pf(n,n,_co(q),_q,_hw)
moita('capim_prata',6,40,'grama_prata','grama_rubra');moita('flor_lamina',1,10,'grama_prata','grama_rubra');moita('broto_brasa',3,16,'cinza_viva');moita('dente_cristal',4,20,'chao_cristal')
cf('veio_reinita','minecraft:ore',{'size':5,'discard_chance_on_air_exposure':0.0,'targets':[{'target':{'predicate_type':'minecraft:block_match','block':f'{M}:rocha_partida'},'state':{'Name':f'{M}:minerio_reinita'}}]})
pf('veio_reinita','veio_reinita',{'type':f'{M}:quantidade'},_co(7),_q,{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':20},'max_inclusive':{'absolute':110}}})
for n,b,t,c in(('bolsao_brasa','brasa_viva',22,6),('bolsao_cristal','cristal_partido',18,5)):cf(n,'minecraft:ore',{'size':t,'discard_chance_on_air_exposure':0.0,'targets':[{'target':{'predicate_type':'minecraft:block_match','block':f'{M}:rocha_partida'},'state':{'Name':f'{M}:{b}'}}]});pf(n,n,_co(c),_q,{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':20},'max_inclusive':{'absolute':100}}})
_hx_=lambda h:int(h,16)
def bioma(n,a,b,temp,um,ceu,nev,gr,fo,part,pr,sup,ore):
    pt[f'biome.{M}.{n}'],en[f'biome.{M}.{n}']=a,b;w(f'data/{M}/worldgen/biome/{n}.json',{'has_precipitation':False,'temperature':temp,'downfall':um,'effects':{'sky_color':_hx_(ceu),'fog_color':_hx_(nev),'water_color':_hx_('7a6ad8'),'water_fog_color':_hx_('241a50'),'grass_color':_hx_(gr),'foliage_color':_hx_(fo),'particle':{'options':{'type':'minecraft:'+part},'probability':pr},'mood_sound':{'sound':'minecraft:ambient.cave','tick_delay':6000,'block_search_extent':8,'offset':2.0},'music':{'sound':'minecraft:music.end','min_delay':6000,'max_delay':18000,'replace_current_music':False}},
     'spawners':{k:[] for k in('monster','creature','ambient','axolotls','underground_water_creature','water_creature','water_ambient','misc')},'spawn_costs':{f'{M}:{k}':{'energy_budget':.15,'charge':.55} for k in('armadura_vazia','cervo_lamina','rastejante_cristal','forjado','lamina_viva')},'carvers':{'air':['minecraft:cave','minecraft:cave_extra_underground']},'features':[[],[],[],[],[f'{M}:'+x for x in sup if x in('espada_petrea','espigao_cristal','coluna_brasa')],[],[f'{M}:'+x for x in ore],[],[],[f'{M}:'+x for x in sup if x not in('espada_petrea','espigao_cristal','coluna_brasa')],[]]})
bioma('campos_laminas','Campos de Lâminas','Blade Fields',.6,.4,'8a7ad0','c8c0e8','9fb8c8','8fb4d8','end_rod',.0012,['espada_petrea','arvore_prata','capim_prata','flor_lamina'],['veio_reinita'])
bioma('bosque_rubro','Bosque Rubro','Crimson Grove',.8,.6,'d88a90','f0c0a8','b04a3c','d8583c','cherry_leaves',.006,['espada_petrea','arvore_rubra','arvore_rubra_baixa','capim_prata','flor_lamina'],['veio_reinita'])
bioma('ermo_cristal','Ermo de Cristal','Crystal Wastes',.1,.2,'9ac0f0','d8ecff','a8c8ec','a8c8ec','white_ash',.012,['espigao_cristal','dente_cristal'],['veio_reinita','bolsao_cristal'])
bioma('forja_morta','Forja Morta','Dead Forge',1.6,0,'5a3a48','8a4a3a','5a4a4a','5a4a4a','ash',.03,['coluna_brasa','broto_brasa'],['veio_reinita','bolsao_brasa'])
# ---------- estruturas ----------
_ja=set(LG);Rp,Tj,En,Cr,Br=(f'{M}:'+x for x in('rocha_partida','tijolos_partidos','rocha_entalhada','cristal_partido','brasa_viva'))
@lugar_('armadura_vazia','reino','armadura_vazia',11,4,base=Rp)
def _(o):
    o.limpa(11,11);o.disco(f'{M}:grama_prata',0,11);o.mancha(Tj,0,10,50);o.B(Tj,-1,0,-11,1,0,8)
    for x in(-7,-4,4,7):
        for z in(-6,-1,4):
            o.B(Tj,x-1,1,z,x+1,1,z+1);o.B(Rp,x,2,z+1);o.B('iron_block' if (x+z)%5==0 else 'polished_andesite',x,2,z);o.B('lightning_rod[facing=up]',x,3,z);o.B('chain',x,3,z+1) if (x*z)%3==0 else None
    o.B(Tj,-3,1,6,3,1,10);o.B(En,-2,2,7,2,2,9);o.B(Tj,-3,2,10,3,7,10);o.B(En,-1,4,10,1,6,10);o.B(Cr,0,5,10);o.B(Tj,-4,8,10,4,8,10)
    for x in(-9,9):o.torto(Tj,x,-8,1,8,0,0,Rp);o.B('soul_lantern',x,9,-8);o.torto(Tj,x,7,1,6,-x*.2,0,Rp)
    o.mancha(f'{M}:flor_lamina',1,9,8,rmin=8);o.baus=[[-1,3,8],[1,3,8]]
@lugar_('cervo_lamina','reino','cervo_lamina',11,3,base=f'{M}:terra_partida')
def _(o):
    o.limpa(11,14);o.disco(f'{M}:grama_rubra',0,11);o.mancha('red_terracotta',0,9,24);o.disco(f'{M}:terra_partida',0,3);o.disco('water',0,2);o.B(En,0,0,0,0,1,0);o.B(Cr,0,2,0)
    for i in range(7):
        g=i*math.tau/7;x,z=round(math.cos(g)*8),round(math.sin(g)*8);h=5+i%3*2;o.B('iron_block',x,1,z,x,h,z);o.B('polished_andesite',x,h+1,z,x,h+2,z);o.B('waxed_cut_copper',x-1 if abs(z)>5 else x,h-1,z if abs(z)>5 else z-1,x+1 if abs(z)>5 else x,h-1,z if abs(z)>5 else z+1)
    for x,z in((-5,5),(5,5),(0,9)):
        o.B(f'{M}:tronco_rubro',x,1,z,x,6,z);o.disco(f'{M}:folhas_rubro[persistent=true]',7,2,x,z);o.disco(f'{M}:folhas_rubro[persistent=true]',8,1,x,z);o.B('shroomlight',x,6,z)
    o.mancha(f'{M}:capim_prata',1,9,16,rmin=4);o.baus=[[3,1,8],[-3,1,8]]
@lugar_('rastejante_cristal','reino','rastejante_cristal',10,4,base=f'{M}:chao_cristal')
def _(o):
    o.limpa(10,14);o.disco(f'{M}:chao_cristal',0,10);o.mancha('amethyst_block',0,8,26);o.domo(f'{M}:chao_cristal',8,0,b2=Cr,p2=.3,alto=.95,corte=lambda x,y,z:abs(x)<=2 and y<=4 and z<-3)
    for x,z,h in((-8,-6,9),(8,-5,11),(-9,4,8),(9,5,10),(0,9,12),(-4,-9,6),(5,-9,7)):o.torto(Cr,x,z,1,h,x*.12,z*.12,'amethyst_block')
    o.mancha('cobweb',1,5,8);o.B('budding_amethyst',-1,1,3,1,1,4);o.B('sea_lantern',0,2,4);o.mancha(f'{M}:dente_cristal',1,6,10);o.baus=[[-2,1,4],[2,1,4]]
@lugar_('forjado','reino','forjado',11,2,base=f'{M}:cinza_viva')
def _(o):
    o.limpa(11,15);o.disco(f'{M}:cinza_viva',0,11);o.mancha(Br,0,10,22);o.B(Tj,-7,0,-5,7,0,9);o.B(Tj,-7,1,-5,7,6,9);o.B('air',-6,1,-4,6,6,8);o.B('air',-2,1,-5,2,4,-5);o.B('air',-5,6,-3,5,6,7)
    for x in(-7,7):
        for z in(-5,2,9):o.B('polished_basalt',x,1,z,x,8,z);o.B(Br,x,9,z)
    o.B('deepslate_bricks',-3,1,5,3,5,8);o.B('air',-1,1,5,1,3,6);o.B('lava',-1,1,7,1,1,7);o.B('iron_bars',-1,1,5,1,2,5);o.B('bricks',-1,6,6,1,13,8);o.B('air',0,6,7,0,13,7);o.B('campfire[lit=true]',0,13,7)
    o.B('anvil[facing=west]',-4,1,0);o.B('smithing_table',-5,1,0);o.B('anvil[facing=east]',4,1,1);o.B('lava_cauldron',5,1,-2);o.B('blast_furnace[facing=west,lit=true]',6,1,3);o.B('blast_furnace[facing=east,lit=true]',-6,1,3)
    for x in(-4,4):o.B('chain',x,4,0,x,6,0);o.B('lantern[hanging=true]',x,3,0)
    o.mancha('air',6,7,22,0,2);o.baus=[[-5,1,7],[5,1,7]]
@lugar_('lamina_viva','reino','lamina_viva',9,3,base=Rp)
def _(o):
    o.limpa(9,15);o.disco(Tj,0,9);o.anel(En,0,6);o.disco('polished_diorite',0,3);o.B(Cr,0,0,0)
    for i in range(8):
        g=i*math.tau/8;x,z=round(math.cos(g)*7),round(math.sin(g)*7);o.B(Tj,x,1,z,x,6 if i%2 else 9,z);o.B(En,x,7 if i%2 else 10,z);o.B('end_rod[facing=up]',x,8 if i%2 else 11,z)
        if i%2==0:x,z=round(math.cos(g)*4),round(math.sin(g)*4);o.B('iron_block',x,3,z,x,6,z);o.B('waxed_cut_copper',x,7,z);o.B('chain',x,8,z,x,9,z)
    o.anel(Tj,10,7,1,falha=.3);o.B('polished_diorite',-1,1,-1,1,1,1);o.B('iron_block',0,2,0,0,8,0);o.B('gold_block',-1,9,0,1,9,0);o.B('dark_oak_log',0,10,0,0,11,0);o.B(Cr,0,12,0);o.baus=[[2,1,2],[-2,1,2]]
@lugar_('rei_partido','reino_chefe','',22,0,[0,3,-3],Rp)
def _(o):
    o.limpa(22,30);o.disco(Rp,-2,21,Y=-1);o.disco(Tj,0,22);o.mancha(Rp,0,21,80);o.anel(En,0,19);o.disco('polished_diorite',0,12);o.mancha('smooth_quartz',0,12,40)
    # o corte que atravessa o salão: de um lado pedra, do outro luz
    for z in range(-22,23):
        x=round(math.sin(z*.45)*1.6)
        if x*x+z*z<=470:o.B(Cr,x,0,z,x+1,0,z);o.B('sea_lantern',x,-1,z,x+1,-1,z)
    for i in range(14):
        g=i*math.tau/14+.22;x,z=round(math.cos(g)*19),round(math.sin(g)*19);viva=x<0;h=(12 if viva else 4+i%4*2)
        o.B(Tj,x-1,1,z-1,x+1,2,z+1);o.B('quartz_pillar' if viva else Tj,x,3,z,x,h,z)
        if viva:o.B('chiseled_quartz_block',x-1,h+1,z-1,x+1,h+1,z+1);o.B('purple_stained_glass',x,h+2,z,x,h+3,z);o.B('end_rod[facing=up]',x,h+4,z)
        else:o.B('cobbled_deepslate',x+1,1,z,x+2,1,z+1)
    # escada e trono, também partidos
    for k in range(3):o.B(Tj,-6+k,1+k,-1-k-6,6-k,1+k,2-k);
    o.B('air',-3,4,-5,3,8,-1);o.B(En,-1,2,-4,1,2,-2)
    for s in(-1,1):
        A,D=('smooth_quartz','gold_block') if s<0 else (Tj,'polished_blackstone');dx=-1 if s<0 else 1;y=0 if s<0 else -1
        o.B(A,dx*1,4,-11,dx*4,6+y,-8);o.B(A,dx*1,7+y,-11,dx*4,16+y*2,-10);o.B(D,dx*4,7+y,-9,dx*4,8+y,-8);o.B(D,dx*4,17+y*2,-11,dx*4,19+y*3,-11);o.B(D,dx*2,17+y*2,-11,dx*2,21+y*4,-11);o.B(A,dx*5,1,-11,dx*6,10+y*3,-10);o.B(D,dx*6,11+y*3,-11)
    o.B(Tj,-6,1,-11,6,3,-7);o.B(Cr,0,1,-11,0,18,-10);o.B('sea_lantern',0,8,-11);o.B('sea_lantern',0,14,-11)
    # estandartes de espadas
    for x,z in((-13,8),(13,8),(-13,-8),(13,-8),(-8,14),(8,14)):
        o.B(En,x,1,z);o.B('iron_block' if x<0 else 'polished_andesite',x,2,z,x,8 if x<0 else 5,z);o.B('waxed_cut_copper',x-1,3,z,x+1,3,z)
_no=[k for k in LG if k not in _ja]
PV=json.load(open(R+'plantas.json'));PV.update({k:LG[k] for k in _no});json.dump(PV,open(R+'plantas.json','w'),separators=(',',':'))
_bio=dict(armadura_vazia='campos_laminas',cervo_lamina='bosque_rubro',rastejante_cristal='ermo_cristal',forjado='forja_morta')
for k in _no:
    w(f'data/{M}/tags/worldgen/biome/tem_{k}.json',{'values':[f'{M}:{x}' for x in ([_bio[k]] if k in _bio else BIO)]})
    w(f'data/{M}/worldgen/structure/{k}.json',{'type':f'{M}:planta','planta':k,'biomes':f'#{M}:tem_{k}','step':'top_layer_modification','spawn_overrides':{},'terrain_adaptation':'none'})
w(f'data/{M}/tags/worldgen/structure/rei_partido.json',{'values':[f'{M}:rei_partido']})
w(f'data/{M}/worldgen/structure_set/reino.json',{'structures':[{'structure':f'{M}:{k}','weight':1 if k=='lamina_viva' else 2} for k in _no if k!='rei_partido'],'placement':{'type':'minecraft:random_spread','spacing':11,'separation':5,'salt':74019283}})
w(f'data/{M}/worldgen/structure_set/rei_partido.json',{'structures':[{'structure':f'{M}:rei_partido','weight':1}],'placement':{'type':'minecraft:random_spread','spacing':26,'separation':10,'salt':74019977,'exclusion_zone':{'other_set':f'{M}:reino','chunk_count':2}}})
EXT|={'reinita','placa_oca','galhada_lamina','quelicera_cristal','nucleo_forjado','fio_vivo','estilhaco_fenda'}|{f'pagina_rei_{i}' for i in range(1,6)}
BAUR=dict(armadura_vazia=(('*placa_oca',1,3,.9),('*gema_sombra',2,6,.7),('iron_ingot',4,12,.7)),cervo_lamina=(('*galhada_lamina',1,3,.9),('*gema_sangue',2,6,.7),('golden_apple',1,2,.5)),rastejante_cristal=(('*quelicera_cristal',1,3,.9),('*gema_gelo',2,6,.7),('amethyst_shard',4,12,.7)),forjado=(('*nucleo_forjado',1,3,.9),('*gema_fogo',2,6,.7),('netherite_scrap',1,2,.45)),lamina_viva=(('*fio_vivo',1,3,.9),('*gema_vento',2,6,.7),('diamond',2,6,.6)))
for k,l in BAUR.items():
    P=[p for p in[pote(*x) for x in (*l,('*reinita',1,4,.8),('*joia_4',1,1,.45),('*joia_5',1,1,.16),('*estilhaco_fenda',1,2,.35),('*elixir_vida',1,2,.4),('ender_pearl',1,3,.4))] if p]
    P.append({'rolls':1,'entries':[_so(f'pagina_rei_{i}') for i in range(1,6)],'conditions':[{'condition':'minecraft:random_chance','chance':.5}]});w(f'data/{M}/loot_table/bau/{k}.json',{'type':'minecraft:chest','pools':P})
for k,a,b,c,d in(('armadura_vazia','Cemitério das Armaduras','Armor Graveyard','Reino Partido: Campos de Lâminas','Sundered Realm: Blade Fields'),('cervo_lamina','Clareira do Cervo','Stag Clearing','Reino Partido: Bosque Rubro','Sundered Realm: Crimson Grove'),('rastejante_cristal','Ninho de Cristal','Crystal Nest','Reino Partido: Ermo de Cristal','Sundered Realm: Crystal Wastes'),('forjado','Fundição Morta','Dead Foundry','Reino Partido: Forja Morta','Sundered Realm: Dead Forge'),('lamina_viva','Arsenal Suspenso','Hanging Arsenal','Reino Partido, em qualquer bioma','Sundered Realm, in any biome')):
    nv('lugar.'+k,a,b);nv(f'lugar.{k}.monstro',pt[f'entity.{M}.{k}'],en[f'entity.{M}.{k}']);nv(f'lugar.{k}.onde',c,d)
nvs(('lugar.rei_partido','Trono Partido','Sundered Throne'),('lu.rei_partido','Reino Partido. Use o Selo do Rei Partido no pedestal','Sundered Realm. Use the Sundered King Seal on the pedestal'),('aviso.selo.rei_partido','O Selo do Rei Partido só funciona no Reino Partido','The Sundered King Seal only works in the Sundered Realm'),('chefe.rei_partido.fala','Duas metades. Uma vontade.','Two halves. One will.'),('chefe.rei_partido.pilar','O salão vai se partir!','The hall is about to split!'),('chefe.rei_partido.coroa','Ache a falha no anel de espadas!','Find the gap in the ring of blades!'))
pt[f'block.{M}.pedestal_rei_partido'],en[f'block.{M}.pedestal_rei_partido']='Pedestal do Rei Partido','Sundered King Pedestal'
for f in('blockstates/pedestal_{}.json','models/block/pedestal_{}.json','models/item/pedestal_{}.json'):
    p=R+f'assets/{M}/'+f.format('forjador')
    if os.path.exists(p):open(R+f'assets/{M}/'+f.format('rei_partido'),'w').write(open(p).read())
if os.path.exists(R+f'data/{M}/loot_table/blocks/pedestal_forjador.json'):open(R+f'data/{M}/loot_table/blocks/pedestal_rei_partido.json','w').write(open(R+f'data/{M}/loot_table/blocks/pedestal_forjador.json').read().replace('forjador','rei_partido'))
# ---------- bestiário, auras, missões ----------
for k,a,b in(('armadura_vazia','Campos de Lâminas. Quem a usava sumiu, a guarda continua. Luz a desfaz.','Blade Fields. Its wearer is gone, the watch goes on. Light undoes it.'),('cervo_lamina','Bosque Rubro. Abaixa a galhada antes de correr: saia da frente.','Crimson Grove. Lowers its antlers before charging: step aside.'),('rastejante_cristal','Ermo de Cristal, em bandos. Faz cristais brotarem embaixo de você.','Crystal Wastes, in packs. Makes crystals sprout beneath you.'),('forjado','Forja Morta. Muito forte e muito lento. O martelo racha o chão.','Dead Forge. Very strong and very slow. The hammer splits the ground.'),('lamina_viva','Todo o Reino Partido. Uma espada que ainda procura uma mão.','All over the Sundered Realm. A sword still looking for a hand.'),
 ('rei_partido','Trono Partido, no Reino Partido. Quando as metades se juntam, ele se cura: interrompa.','Sundered Throne, in the Sundered Realm. When the halves join, he heals: interrupt it.')):nv('bicho.'+k,a,b)
open(R+'auras.txt','a').write('''armadura_vazia corpo:sombra:.12 cabeca:faisca#b98aff:.12 capa:runa#8a5cff:.05
cervo_lamina cabeca:faisca#ffd84a:.12 corpo:petala#d8583c:.12
rastejante_cristal corpo:faisca#8ff4ff:.18 corpo:runa#8a5cff:.04
forjado corpo:brasa#ff7a1c:.4:1.2 corpo:fumaca#3a3034:.12:1.4 braco_direito:brasa#ffb43a:.2
lamina_viva corpo:faisca#d8b0ff:.25 manto:vento:.12
rei_partido halo:faisca#ffffff:.35:1.2 corpo:runa#c89aff:.3:1.4 braco_direito:supremo:.12 braco_esquerdo:fumaca#7a7c8c:.18:1.5 cabeca:brasa#ffe27a:.2 arma:faisca#e8c8ff:.4 ~arma:supremo:1.6:1.3 ~braco_direito:vazio:.6
''')
nv('capitulo.6','O Reino Partido','The Sundered Realm')
nvs(('missao.reino','Do Outro Lado do Corte','Across the Cut'),('missao.reino.como','Feche uma Fenda, monte o portal com Tijolos de Aço Rúnico e entre no Reino Partido.','Close a Rift, build the portal with Runic Steel Bricks and enter the Sundered Realm.'),('missao.reinita','Pedaço de Coroa','Piece of a Crown'),('missao.reinita.como','Minere Reinita no Reino Partido.','Mine Reinite in the Sundered Realm.'),('missao.criaturas','Quem Ficou para Trás','Those Left Behind'),('missao.criaturas.como','Derrote os cinco monstros do Reino Partido.','Defeat the five monsters of the Sundered Realm.'),('missao.paginas','A História do Rei','The King\'s Story'),('missao.paginas.como','Leia as cinco Páginas do Rei. Elas ficam nos baús do Reino Partido.','Read the five King\'s Pages. They are in the chests of the Sundered Realm.'),('missao.rei_partido','Rei Partido','Sundered King'),('missao.rei_partido.como','Faça o Selo do Rei Partido, ache o Trono Partido e vença.','Craft the Sundered King Seal, find the Sundered Throne and win.'))
_l=[l for l in open(R+'missoes.txt').read().split('\n') if l]+['6 reino 1 joia_4*2 moeda_alma*15','6 reinita 1 joia_4*1 elixir_vida*4','6 criaturas 1 joia_5*1 moeda_alma*25','6 paginas 1 essencia*6 joia_5*1','6 rei_partido 1 essencia*12 coracao_vida*4 cristal_mana*4'];open(R+'missoes.txt','w').write('\n'.join(_l)+'\n')
nv('aba.reino','SwordMasters: Reino Partido e troféus','SwordMasters: Sundered Realm and trophies')
