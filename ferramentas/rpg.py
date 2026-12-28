# De 3.3 a 3.6: oficina, configuração, bestiário, troféus, elites e fendas; usado por porta.py depois de raridade.py
# ---------- configuração ----------
nvs(('config.leu','SwordMasters: configuração lida de config/swordmasters.properties','SwordMasters: settings read from config/swordmasters.properties'),('config.ruim','SwordMasters: não entendi estas opções e usei o normal: %s','SwordMasters: could not read these settings, using the normal ones: %s'))
for _p in glob.glob(R+f'data/{M}/worldgen/placed_feature/veio_*.json'):
    _t=json.load(open(_p));_t['placement'].insert(0,{'type':f'{M}:quantidade'});json.dump(_t,open(_p,'w'),separators=(',',':'))
# ---------- os dois blocos da oficina, virados para quem os põe ----------
def lados(n):w(f'assets/{M}/blockstates/{n}.json',{'variants':{f'facing={f}':{'model':f'{M}:block/{n}',**({'y':y} if y else {})} for f,y in(('north',0),('east',90),('south',180),('west',270))}})
m=Mesa('bancada_desmonte')
m.c((1,0,1),(14,2,14),('pedra','3c3a40'));m.c((2,2,2),(12,1,12),_ou)
for x in(2,11):
    for z in(2,11):m.c((x,3,z),(3,7,3),('madeira','4a3020'));m.c((x-.3,4.5,z-.3),(3.6,1,3.6),_fe)
m.c((5,3,5),(6,5,6),('veias','2a2422','ff6a2c'));m.c((4.5,7.6,4.5),(7,1.2,7),_fe)
m.c((0,10,0),(16,2.5,16),('madeira','5a3a24'));m.c((-.2,10.6,-.2),(16.4,.8,16.4),_fe);m.c((1.5,12.5,1.5),(13,.5,13),('metal','4a4e58'))
# morsa com a lâmina presa, serra e pilha de cacos
m.c((5.5,13,6),(5,1.6,4),('metal','6a7282'));m.c((5,14,5.600),(1.6,2,4.800),('metal','8a94a8'));m.c((9.400,14,5.600),(1.6,2,4.800),('metal','8a94a8'));m.c((6.8,14.4,7.5),(2.4,1.8,1),('metal','c8d4e8'),('z',22.5));m.c((11,14.6,7.500),(3.4,.8,.8),_fe)
m.c((2.2,13,2.2),(5,.5,1.8),('metal','9aa4b8'),('y',22.5));m.c((2,13,3.2),(1.6,1.2,1.4),('madeira','7a4a2a'),('y',22.5))
for x,z,i in((11.6,2.4,2),(13,3.4,3),(12.2,11.6,4),(3,12,1)):m.c((x,13,z),(1.4,1.2,1.4),_cr(i),('y',22.5),1)
m.fecha(6);lados('bancada_desmonte')
m=Mesa('espelho_aparencias')
_mo,_pr=('madeira','4a2c4a'),('metal','c8ccd8')
m.c((1,0,3),(14,2,10),_mo);m.c((1.4,1.4,2.8),(13.200,.8,10.400),_pr)
for x in(1.2,12.800):m.c((x,2,6),(2,13,3),_mo);m.c((x-.3,14,5.700),(2.6,1.4,3.600),_pr);m.c((x+.3,15.200,6.800),(1.400,.8,1.400),_cr(2),None,1)
m.c((3.2,2,6.600),(9.600,1.2,1.800),_pr);m.c((3.2,13.200,6.600),(9.600,1.4,1.800),_pr);m.c((6.500,14.200,6.200),(3,1.6,2.400),_ou);m.c((7.200,14.600,5.800),(1.600,.8,.6),_cr(3),None,1)
m.c((3.2,3.200,7),(9.600,10,.8),('brilho','dff4ff','6ab8e8'),None,1);m.c((3.2,3.200,8),(9.600,10,.8),_mo)
for x,y,h in((4.200,6,5),(5.400,4.600,3),(10.600,7.400,4)):m.c((x,y,6.900),(.6,h,.2),('brilho','ffffff','ffffff'),None,1)
m.c((3,2,3.400),(4,1.200,2.400),('pelo','8a3cf0'));m.c((9,2,3.600),(3.400,.8,2),('pelo','d8a040'))
m.fecha(8);lados('espelho_aparencias')
for n,a,b,c,d in(('bancada_desmonte','Bancada de Desmonte','Salvage Bench','Desmonta armas, armaduras, ferramentas e artefatos em pedras, gemas e barras','Breaks weapons, armor, tools and artifacts into gems, jewels and ingots'),('espelho_aparencias','Espelho das Aparências','Mirror of Looks','Dá a uma armadura o visual de outra, sem mudar a força','Gives a piece of armor the look of another, without changing its power')):pt[f'block.{M}.{n}'],en[f'block.{M}.{n}']=a,b;nv(f'item.{n}.onde',c,d)
receita('bancada_desmonte',['BSB','PTP','PPP'],{'B':IM('barra_cinzanio'),'S':IV('stonecutter'),'T':IV('crafting_table'),'P':IV('cobblestone')})
receita('espelho_aparencias',['BJB','VGV','PPP'],{'B':IM('barra_verdanio'),'J':IM('joia_1'),'V':IV('glass'),'G':IV('gold_ingot'),'P':IV('dark_oak_planks')})
_p=R+'data/minecraft/tags/block/mineable/pickaxe.json';_t=json.load(open(_p));_t['values']+=[f'{M}:bancada_desmonte'];json.dump(_t,open(_p,'w'),separators=(',',':'))
_p=R+'data/minecraft/tags/block/mineable/axe.json';_t=json.load(open(_p)) if os.path.exists(_p) else {'values':[]};_t['values']+=[f'{M}:espelho_aparencias'];w('data/minecraft/tags/block/mineable/axe.json',_t)
def _des(o,f):
    for y0 in(21,39,57):
        for x0 in(11,29,47):f(x0,y0,18,'4a4456','1a1620','7a7090')
        for x0 in(113,131,149):f(x0,y0,18,'3a4a44','141e1a','70907e')
    _seta(o,77,40,'8a3a18','ffa060')
    for x0,x1,c in((8,66,'d8a040'),(110,168,'5be06a')):
        o[18,x0:x1]=o[75,x0:x1]=_h(c);o[18:76,x0]=o[18:76,x1]=_h(c)
tela('bancada_desmonte','4a3a34',(),_des)
def _esp(o,f):
    _seta(o,48,45,'3a6a9a','bfe8ff')
    o[29:59,77:107]=_h('0c2a4a');o[30:58,78:106]=_h('6ab8e8');o[31:57,79:105]=_h('4a4456');o[31,79:105]=_h('1a1620');o[31:57,79]=_h('1a1620')
    yy,xx=np.mgrid[17:79,121:168];b=np.array(_h('16283c')[:3]);t=((xx+yy)%23<3)*18+((xx+yy)%23==8)*10
    o[16:80,120:169]=_h('d8a040');o[17:79,121:168,:3]=np.clip(b+t[...,None]+(79-yy)[...,None]*.25,0,255)
tela('espelho_aparencias','3a4458',((22,24,'ffb92e'),(22,50,'86c4ff')),_esp)
nvs(('desmonte.botao','Desmontar','Salvage'),('ap.peca','Em cima, a peça que você usa','Top: the piece you wear'),('ap.modelo','Embaixo, a que tem o visual','Bottom: the one with the look'),('ap.pronto','Pronto! O modelo não é gasto','Done! The model is not used up'),('ap.volta','Pegue para voltar ao visual original','Take it to restore the original look'),('ap.lugar','As duas têm de ser do mesmo lugar do corpo','Both must go on the same body part'),('ap.igual','Ela já tem esse visual','It already has that look'),('ap.linha','Visual de: %s','Looks like: %s'))
nvs(('missao.desmonte','Nada se Perde','Nothing Goes to Waste'),('missao.desmonte.como','Use a Bancada de Desmonte para transformar uma peça repetida em materiais.','Use the Salvage Bench to turn a spare piece into materials.'),('missao.aparencia','Do Seu Jeito','Your Own Style'),('missao.aparencia.como','Use o Espelho das Aparências para dar a uma armadura o visual de outra.','Use the Mirror of Looks to give a piece of armor the look of another.'))
_l=[l for l in open(R+'missoes.txt').read().split('\n') if l]
_k=next(i for i,l in enumerate(_l) if l.startswith('2 infusao '))+1;_l[_k:_k]=['2 desmonte 1 barra_verdanio*3 moeda_alma*3','2 aparencia 1 joia_2*2 moeda_alma*4'];open(R+'missoes.txt','w').write('\n'.join(_l)+'\n')
