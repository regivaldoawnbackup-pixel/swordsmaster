# 9.1: os ícones das teclas de poder (V) e superpoder (H), desenhados como itens do jogo; executado dentro de simbolos.py
RP.update({k:[tuple(int(c[i:i+2],16) for i in(0,2,4)) for c in v.split()] for k,v in dict(
 vento='1c3c3a 5c9c94 9cd8cc d4f8ec ffffff',terra='2a1a0c 6c4824 9c6c38 c8985c ecd0a0',dragao='1c0820 6c1c78 b43cc4 ec88f4 ffe4ff',wither='08080c 26262e 484854 74747f b8b8c4',supremo='140628 4a1c80 8c3cd8 c88cff fff0b8',caos='2c0830 a0207c e84cb0 40e0d0 fff8c0',musgo='1c2a10 4c6c24 7c9c3c acc864 e0f0a0',mar='061c40 124c98 2484d8 6cc8f8 e8fcff').items()})
DS.update(
labareda=['......l......','.....ll......','.....lml...l.','....lmml..ll.','.l..lmmml.ml.','.ll.lmmmmlmm.','.mllmmlmmmmm.','lmmmmllmmlmmd','lmmmllwlmmlmd','lmmllwwwlmmmd','lmmlwwwwwlmmd','dmmlwwwwwlmd.','.dmmlwwwlmmd.','..ddmmmmmdd..'],
relampago=['.....lwwwm','....lwwwm.','....lwwm..','...lwwm...','...lwwlll.','..lwwwwwm.','..llllwwm.','.....lwm..','....lwwm..','....lwm...','...lwm....','...lm.....','..lm......','..m.......'],
gotona=['....l....','....l....','...lml...','...lml...','..lmmml..','..lmmmm..','.lmmmmmm.','.lwmmmmm.','lmwmmmmmd','lwlmmmmmd','lwlmmmmmd','lmllmmmmd','.mmmmmmd.','..ddddd..'],
coracaozao=['..lll...mmm..','.lwwll.lmmmm.','lwwllllmmmmmd','lwlllmmmmmmmd','llllmmmmmmmmd','lllmmmmmmmmmd','.lmmmmmmmmmd.','..lmmmmmmmd..','...mmmmmmd...','....mmmmd....','.....mmd.....','......d......'],
caveirao=['..llllllm..','.lwwwwwllm.','lwwwwwwwllm','lwwwwwwwllm','lwkkwwwkkmm','lkkkkwkkkkm','lkkkwwwkkkm','mlwwwkwwlmd','.mlwwwwwmd.','..lwlwlwm..','..lkwkwkm..','..m.m.m.d..'],
onda=['....lwww.....','..lwwllwwl...','.lwllmmmlww..','.wllmmmmmdlw.','lwlmmmm.ddkw.','lllmmm....lk.','llmmmm.......','lmmmmmm....w.','lmmmmmmm..lwl','mmlmmmmmmllwm','mlmmlmmmmmmmm','dmmmmmmlmmmmd','ddddddddddddd'],
rocha=['...llllll...','..lwwllllm..','.lwllllmmmm.','lwlllmmmmmmd','lllkmmmmmmmd','llmmkmmmkmmd','lmmkkmmkmmdd','mmkmmkkmmmdd','mmmkmmkmmddd','.mmmkmmkddd.','..mmmmmddd..','...dddddd...'],
cometa=['...........wl','.........llm.','.......llmm..','......lmmm...','...w.lmmm....','..www.mm.....','.wwwwwlm.....','lwwwwwwwl....','.lwwwwwl.....','.lwwlwwl.....','.lwl.lwl.....','.ll...ll.....'],
dragao_=['l.........l..','lm.......lm..','.lm.lll.lm...','.lmmllllmm...','..mmmmmmmmm..','.lkkmmmkkmmm.','.lWkmmmWkmmmd','.lmmmmmmmmmd.','lmmmmmmmmmd..','lkmmmkmmmd...','lmmmmmmmd....','.wdwdwdw.....','..d.d.d......'],
vortice=['....llll.....','..llwwwwll...','.lww....wwl..','.lw..lll..wl.','lw..lwwwl..w.','lw.lw..ww..wl','lw.lw.w.w..wl','lw.lww..w..wl','.w..lww.w..w.','.wl..ll.w.lw.','..ww...ww.w..','...lwwww.....'],
corte=['.........lww.','......llwwwml','....lwwwwmm.w','...lwwmm....w','..lwwm.......','.lwwm........','.lwm.........','lwwm.........','lwm..........','lwm..........','.wm..........','.w...........'],
asas=['l...........l','ll...lml...ll','lml..lml..lml','lmmllmmmllmml','lmmmmmwmmmmml','lmdmmmwmmmdml','lm.dmmwmmd.ml','ld..dmmmd..dl','l....dmd....l','......d......'],
estrelona=['......l......','......l......','.....lwl.....','.....lwl.....','....lwwml....','.lllwwwwmmll.','lwwwwwwwwwmml','.mmmmwwwmmmm.','....mwwmm....','.....mwm.....','.....mmm.....','......m......','......m......'],
chifrudo=['l.........l','ll.......lm','lm.lllll.mm','.lmlmmmmlm.','..lmmmmmmd.','.lmkkmkkmmd','.lmmkmkmmmd','.lmmmmmmmmd','..mkkkkkmd.','..mwkwkwmd.','...mmmmmd..','....ddd....'],
)
def _onda(i,r,*l):
    for ra,a,b in l:i.disco(7.5,13,ra,r,False,ra-.9,(a,b))
_C={'fogo':'fogo','gelo':'gelo','raio':'raio','veneno':'veneno','vento':'vento','terra':'terra','agua':'mar','sombra':'sombra','luz':'luz','sangue':'sangue','astral':'astral','vazio':'vazio','wither':'wither','dragao':'dragao','caos':'caos','supremo':'supremo'}
cada(
po_fogo=lambda i:i.s('labareda',1,1,'fogo'),
su_fogo=lambda i:(meteoro(i,5,10,3.8),i.pt('fogo',(1,14),(10,14),(12,12),(1,5),t=3)),
po_gelo=lambda i:(i.s('cristal',5,1,'gelo'),i.s('espinho',3,7,'gelo'),i.s('estrelinha',0,1,'gelo',cont=False),i.pt('gelo',(14,3),(13,6))),
su_gelo=lambda i:(i.s('nuvem',2,1,'lua'),i.s('floco',4,7,'gelo'),i.pt('gelo',(1,10),(2,14),(14,9),(13,14),(0,12),(15,12))),
po_raio=lambda i:i.s('relampago',3,1,'raio'),
su_raio=lambda i:(i.s('raio_',0,7,'raio'),i.s('raio_',8,7,'raio'),i.s('raio_',4,6,'raio'),i.s('nuvem',2,0,'pedra')),
po_veneno=lambda i:(i.s('nuvem',4,2,'veneno'),i.s('nuvem',0,8,'veneno'),i.pt('veneno',(13,11),(14,13),(2,4),(1,6),(12,14),t=3)),
su_veneno=lambda i:(i.disco(7.5,7.5,7.4,'veneno',False,6.4),i.s('caveirao',2,2,'veneno')),
po_vento=lambda i:i.s('vortice',1,2,'vento'),
su_vento=lambda i:(i.s('tornado',3,3,'vento'),i.pt('terra',(1,12),(13,11),(2,8),(14,6),(5,14),(11,14),t=3),i.l(1,1,13,1,'vento',4,cont=True)),
po_terra=lambda i:(i.s('rocha',2,1,'terra'),i.pt('terra',(1,14),(4,15),(11,15),(14,13),(8,15),t=3)),
su_terra=lambda i:(i.s('montanha',2,1,'terra','musgo'),[i.l(x0,y,x1,y,'terra',t,cont=True) for x0,x1,y,t in((3,12,9,3),(1,14,12,3),(0,15,15,2))],i.pt('carvao',(5,9),(9,12),(3,12),(11,15),(6,15),t=0)),
po_agua=lambda i:(i.s('gotona',3,1,'mar'),i.pt('mar',(1,9),(13,8),(14,12),(1,13))),
su_agua=lambda i:i.s('onda',1,1,'mar'),
po_sombra=lambda i:(i.disco(7.5,7.5,6,'sombra'),i.disco(7.5,7.5,3.4,'carvao',False),i.disco(7.5,7.5,3.4,'sombra',False,2.6,(200,20)),i.l(7,5,7,10,'roxo',4),i.l(8,5,8,10,'roxo',3),i.pt('sombra',(4,3),(5,3),(3,4),(3,5)),i.pt('roxo',(1,1),(14,2),(1,13),(14,14),t=3)),
su_sombra=lambda i:(i.esp(3,12,8,'sombra',g='carvao',cabo=1),i.esp(12,12,8,'sombra',g='carvao',fx=-1,cabo=1),i.s('capuz',3,4,'noite','sangue')),
po_luz=lambda i:(i.s('coracaozao',1,2,'luz'),i.l(6,5,6,9,'luz',4),i.l(7,5,7,9,'luz',4),i.l(4,7,9,7,'luz',4),i.l(4,6,9,6,'luz',4)),
su_luz=lambda i:(RAIOS(i,'luz',7.5,7.5,4,7.5),i.disco(7.5,7.5,4.6,'luz'),i.espv(7,3,9,'aco',cima=False,cabo=2)),
po_sangue=lambda i:(i.s('gotona',3,1,'sangue'),i.pt('osso',(6,9),(9,9),(6,10),(9,10),(6,11),(9,11)),i.l(5,8,10,8,'sangue',0)),
su_sangue=lambda i:(i.s('chifrudo',2,2,'sangue','osso'),i.pt('raio',(5,8),(8,8)),i.pt('sangue',(1,14),(13,14),(3,15),t=3)),
po_astral=lambda i:([i.l(6+a,9+b,15+min(0,a),0+max(0,b),'astral',t,cont=True,fim=1) for a,b,t in((-2,-2,2),(2,2,2),(-1,-1,3),(1,1,3),(0,0,4))],i.s('estrela',1,7,'astral',r2='luz'),i.disco(4,10,1.4,'luz',False),i.pt('luz',(4,10),(3,10),(4,9))),
su_astral=lambda i:[(i.l(x+3,y-3,x+6,y-6,'astral',3,cont=True,fim=1),i.s('estrela',x-2,y-3,'astral')) for x,y in((9,3),(2,7),(10,11))],
po_vazio=lambda i:(i.disco(7.5,7.5,7,'vazio',True,5),i.disco(7.5,7.5,4,'carvao',False),i.disco(7.5,7.5,4.6,'vazio',False,3.9,(60,190)),i.l(0,8,3,8,'vazio',4),i.l(12,7,15,7,'vazio',4),i.pt('vazio',(1,1),(14,14),(14,1))),
su_vazio=lambda i:([(i.l(7.5+a*7.5,7.5+b*7.5,7.5+a*4,7.5+b*4,'vazio',2,cont=True,fim=4)) for a,b in((1,.15),(-1,-.15),(.15,-1),(-.15,1),(.78,.7),(-.78,-.7),(.7,-.78),(-.7,.78))],i.disco(7.5,7.5,3.2,'carvao'),i.pt('vazio',(7,7),(8,8),(6,6),(7,6))),
po_wither=lambda i:i.s('caveirao',2,2,'wither'),
su_wither=lambda i:(i.s('caveira',0,1,'wither'),i.s('caveira',9,1,'wither'),i.s('caveira',4,6,'osso')),
po_dragao=lambda i:(i.s('labareda',1,1,'dragao'),i.pt('dragao',(1,3),(13,1),(3,1),t=3)),
su_dragao=lambda i:(i.s('asas',1,1,'dragao'),fissura(i,13,'pedra'),i.pt('dragao',(3,12),(12,12),(6,12),(9,11),t=3)),
po_caos=lambda i:([i.disco(x,y,2.6,r) for x,y,r in((4,4,'fogo'),(11,4,'gelo'),(4,11,'veneno'),(11,11,'raio'))],i.disco(7.5,7.5,2.6,'caos')),
su_caos=lambda i:([i.l(7.5+a*3,7.5+b*3,7.5+a*7.4,7.5+b*7.4,r,3,cont=True,fim=2) for (a,b),r in zip(((1,0),(.75,.75),(0,1),(-.75,.75),(-1,0),(-.75,-.75),(0,-1),(.75,-.75)),'fogo raio veneno vazio gelo astral dragao sangue'.split())],i.disco(7.5,7.5,3.6,'caos')),
po_supremo=lambda i:(i.s('corte',1,1,'supremo'),i.pt('luz',(12,12),(10,9),(13,7),(7,13),t=3)),
su_supremo=lambda i:(i.s('estrelona',1,1,'supremo'),i.disco(7,7,1.6,'luz',False),i.pt('luz',(2,2),(12,2),(2,12),(12,12),t=3)),
po_trindade=lambda i:(i.espv(2,11,7,'fogo',cabo=2),i.espv(12,11,7,'gelo',cabo=2),i.espv(7,12,10,'raio',cabo=2)),
su_trindade=lambda i:(i.disco(7.5,7.5,7.2,'fogo',False,6.2,(95,205)),i.disco(7.5,7.5,7.2,'gelo',False,6.2,(215,325)),i.disco(7.5,7.5,7.2,'raio',False,6.2,(335,85)),i.espv(7,11,8,'aco',cabo=2)),
# armas dos chefes
re_presa_hidra=lambda i:([i.s('gota',x,y,'veneno') for x,y in((0,1),(10,1),(5,7))],i.s('presa',3,0,'osso') if 0 else None),
re_punho_tita=lambda i:(i.s('punho',4,1,'pedra','terra'),fissura(i,12),i.pt('fogo',(5,12),(9,13),(12,13),t=3)),
re_lamina_brasas=lambda i:(meteoro(i,3,8,1.9),meteoro(i,9,5,1.9),meteoro(i,8,13,1.9)),
re_foice_estelar=lambda i:(i.disco(7.5,7.5,7,'astral',True,5.4),i.disco(7.5,7.5,3.8,'carvao',False),i.s('estrelinha',5,5,'astral',cont=False)),
re_lamina_primordial=lambda i:(i.espv(2,4,9,'supremo',cima=False,cabo=2),i.espv(12,4,9,'supremo',cima=False,cabo=2),i.espv(7,3,11,'luz',cima=False,larga=True,cabo=2)),
re_lamina_partida=lambda i:(fissura(i,13),[i.l(x,12,x2,2,'luz',4,cont=True,fim=2) for x,x2 in((3,1),(7,7),(11,14))],i.pt('luz',(5,6),(9,5),t=3)),
re_juramento=lambda i:(i.disco(7.5,7.5,7,'ouro',True,6),i.espv(7,10,8,'aco',larga=True,cabo=2)),
re_oitava_lamina=lambda i:([i.espv(x,y,5,'aco',cima=False,cabo=1) for x,y in((2,2),(12,2),(2,9),(12,9))],i.espv(7,3,10,'fogo',cima=False,larga=True,cabo=2)),
re_quebra_eras=lambda i:(i.s('rocha',2,0,'pedra'),i.l(0,13,15,13,'raio',4,cont=True),i.l(7,11,7,15,'raio',4,cont=True)),
re_lua_errante=lambda i:(i.disco(6.5,7.5,6,'lua'),i.disco(9.5,6,4.6,'noite',False),i.s('estrelinha',10,3,'luz',cont=False),i.pt('lua',(13,12),(11,14))),
)
# armas do jogador: o mesmo gesto, na cor de cada elemento
for _e,_r in _C.items():
    cada(**{f'ad_{_e}':lambda i,r=_r:(i.s('corte',0,0,r),i.esp(7,11,5,'aco',cabo=2),i.pt(r,(14,8),(12,14),(15,12),t=3)),
     f'ma_{_e}':lambda i,r=_r:(i.s('martelo',3,0,'aco','madeira'),i.l(0,12,15,12,r,3,cont=True),i.l(2,14,13,14,r,2,cont=True),i.pt(r,(1,9),(14,9),(2,7),(13,7))),
     f'lu_{_e}':lambda i,r=_r:(vento_(i,r,(0,4,5),(0,8,3),(0,12,5)),i.s('punho',6,3,r,giro=1))})
