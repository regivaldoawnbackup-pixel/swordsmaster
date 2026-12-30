# 7.2: como cada chefe segura a arma, parado e lutando, e a sequência que só ele sabe; usado por porta.py e pelos testes de pose
# pose: mão (x para a esquerda dele, y para baixo, z para trás; medidas do jogador), ponta, fio, tronco, inclina, perna direita, perna esquerda (graus), mão esquerda
# mão esquerda: 'c' no cabo, 'h' mais acima na haste, 's' solta, ou onde ela fica
def P(m,p,f,tr=0,inc=4,d=16,e=-16,esq='c'):return (*m,*p,*f,tr,inc,d,e,esq)
BASE={ # (parado, lutando)
 'arauto':(P((-1.2,8.2,-8),(0,-1,-.06),(0,-.06,1),0,2,3,-3),P((-1,4.6,-8.4),(.10,-.96,-.26),(0,.26,-.96),12,5,20,-20)), # espada em pé, diante do rosto
 'carcereiro':(P((-6.4,11,-1.5),(-.1,.35,-.93),(0,.93,.35),-10,4,6,-6,(6.4,5,-6.6)),P((-8,8.6,1.2),(-.36,-.30,-.88),(0,.88,-.30),-16,9,-18,20,(5.6,4.2,-8))), # a lanterna vai na frente
 'conde':(P((-7,9.6,.2),(-.42,.50,-.76),(0,-.83,-.55),20,-3,8,-6,(5.6,9.4,4.4)),P((-3.4,6.2,-9),(.10,-.22,-.97),(0,.97,-.22),44,0,24,-24,(6,7.6,4.6))), # esgrima: de lado, a outra mão nas costas
 'guarda_inverno':(P((-1,4.4,-8.6),(0,1,-.06),(0,-.06,-1),0,3,2,-2),P((-5,7.4,-6),(.62,-.52,-.58),(.3,.8,-.45),24,6,22,-22)),
 'guarda_tempestade':(P((-6.6,10.6,2.2),(-.12,.30,.94),(0,-.94,.30),14,3,8,-8,(5.8,8.6,-4)),P((-6.4,-.6,-2.4),(.34,-.30,-.89),(0,.89,-.30),40,3,26,-26,(3.4,3.6,-8.4))), # lâmina alta, na altura dos olhos
 'guarda_crepusculo':(P((-3.4,8.4,-6.4),(.30,-.94,-.16),(-.30,-.02,-.95),10,4,0,0,'h'),P((-4.6,5.6,-6.6),(.62,-.66,.42),(-.30,.24,-.92),24,10,0,0,'h')),
 'guarda_podridao':(P((-3.6,8.6,-6.4),(-.42,-.86,-.28),(.1,.26,-.96),-6,12,6,-6,'h'),P((-5,9.6,-5.4),(-.84,.10,-.53),(-.1,.96,.25),-24,22,20,-20,'h')),
 'guarda_aurora':(P((-4.2,8.6,-6),(.12,-.98,-.12),(0,-.12,-.98),8,0,0,0,'h'),P((-5.8,4.4,-3.4),(.30,-.26,-.92),(0,.92,-.30),34,2,0,0,'h')), # a lança no alto, apontada para baixo da linha dos olhos
 'guarda_mares':(P((-5.4,9.4,-4.4),(-.10,-.98,-.16),(0,-.16,.98),4,3,0,0,'h'),P((-6.2,8.8,-2.4),(.36,-.44,-.82),(0,.86,-.44),30,8,0,0,'h')), # o tridente firme na altura do quadril
 'mestre':(P((-1,3.8,-8.6),(0,1,-.08),(0,-.08,-1),0,1,3,-3),P((-5.4,1.6,-2.6),(.12,-.90,.42),(0,-.42,-.90),30,3,24,-24)), # a lâmina em pé, ao lado da cabeça
 'soberano':(P((-3.4,7.4,-7.4),(.34,-.93,-.12),(-.5,-.10,-.86),8,0,0,0,'h'),P((-5.4,7.2,-5.4),(-.62,-.60,-.50),(.5,.18,-.84),22,6,0,0,'h')),
 'soberano_2':(P((-3.6,7.4,-7),(.52,-.84,-.14),(-.5,-.2,-.84),8,4,0,0,'h'),P((-4.4,6.2,-6.4),(-.80,-.52,-.30),(.3,.05,-.95),18,12,0,0,'h')),
 'senhor_brasas':(P((-6,3.4,-3.6),(-.16,-.50,.85),(0,-.85,-.50),10,2,8,-8,'s'),P((-7.6,10.4,1.6),(-.40,.42,.81),(0,-.88,.46),34,12,-20,26,'s')), # descansa no ombro; na luta, arrasta atrás
 'forjador':(P((-5.4,5.2,-5),(-.30,-.80,.52),(0,-.55,-.84),6,2,6,-6,'s'),P((-6.4,8.6,-4),(.55,-.62,-.55),(.2,.7,-.68),22,9,20,-18,'s')),
 'rei_partido':(P((-1,5.4,-8),(0,1,-.05),(0,-.04,-1),0,1,3,-3),P((-5.6,9.6,-3.6),(-.34,.40,-.85),(0,.90,.42),24,6,22,-24)), # o espadão fincado diante dele
 'ferrugem':(P((-6.6,11.4,1),(-.20,.56,.80),(0,-.82,.57),8,8,8,-6,'s'),P((-6,11,2.6),(-.46,.34,.82),(0,-.92,.38),36,14,-22,26,'s')),
}
# golpes: preparo, impacto e fim, de onde saem as sequências
A=(P((-6.4,-3.6,-2.4),(-.20,-.62,.75),(0,-.75,-.62),40,-5,26,-18),P((-1,4,-9.8),(.20,-.12,-.97),(.35,.92,-.12),-6,13,-28,28),P((4.4,9.8,-6),(.78,.58,-.10),(.4,.1,.9),-42,19,-32,32))
B=(P((5.2,9.6,-4.6),(.84,.44,.30),(-.2,-.2,-.95),-46,14,-24,26),P((-2.4,4.6,-9.6),(-.10,-.10,-.99),(-.95,-.28,.1),4,8,26,-28),P((-10,-1,-4.6),(-.80,-.52,.30),(-.34,-.1,-.93),46,0,30,-34))
C=(P((-1,-7.4,-1),(0,-.40,.92),(0,-.92,-.40),6,-14,20,-10),P((-1,6.6,-10),(0,.20,-.98),(0,.98,.20),0,22,-42,36),P((-.8,10.2,-8),(0,.52,-.85),(0,.85,.52),0,30,-44,36))
D=(P((-7.4,6.4,3),(.10,-.05,-.99),(0,.99,-.05),50,-3,28,-20),P((-2,4.6,-10.4),(.04,0,-1),(0,1,0),-22,16,-44,38),P((-2.4,5,-9.4),(.04,.02,-1),(0,1,0),-18,14,-40,34))
U=(P((-7,11,3),(-.20,.70,.68),(0,-.70,.70),44,18,-18,26),P((-4,6,-9.6),(-.05,-.10,-.99),(0,-.99,.10),4,2,24,-28),P((-3,-6.4,-4),(.1,-.86,.50),(0,-.5,-.86),-18,-12,28,-26))
G=(P((-1,-5,-6),(0,.98,-.2),(0,-.2,-.98),0,-10,10,-8),P((-1,9,-7.6),(0,1,-.05),(0,-.05,-1),0,18,6,-8),P((-1,9.6,-7.4),(0,1,-.05),(0,-.05,-1),0,20,6,-8))
S=(P((-9,5,2.4),(-.80,.05,.60),(-.6,0,-.80),50,6,24,-22),P((-9.4,5.2,-3.4),(-.94,.05,-.34),(-.34,0,-.94),-26,9,-20,24),P((-8.4,5.6,-5.4),(-.70,.05,-.70),(.7,0,-.7),-34,8,-16,18)) # o corpo inteiro roda: GIRA
GIRA=(0,0,-190,-320,-360)
L=(P((-7.6,9.4,1),(-.36,-.20,-.90),(0,.9,-.2),-24,6,-16,20,(5.4,-1.4,-7.6)),P((-7.8,9.6,2.2),(-.36,-.10,-.92),(0,.9,-.1),14,-6,24,-22,(5.6,7.6,1.6)),P((-7.8,9.6,2),(-.36,-.10,-.92),(0,.9,-.1),16,-4,22,-20,(5.6,8,2))) # a lanterna puxa a corrente
H=(P((-4,-8.4,-1),(.06,-1,-.02),(0,.02,-1),14,-10,14,-12),P((-4,-9,-1),(.06,-1,-.02),(0,.02,-1),14,-14,14,-12),P((-4,-8.6,-1),(.06,-1,-.02),(0,.02,-1),14,-12,14,-12)) # ergue a arma e chama o poder
SEQ={ # (golpe, tique do impacto, quanto dura o preparo)
 'arauto':[(A,20,14),(B,34,9),(C,58,18)],'carcereiro':[(L,18,12),(S,42,14),(C,68,16)],'conde':[(D,16,10),(D,25,6),(D,34,6),(D,43,6),(B,62,13)],
 'guarda_inverno':[(A,22,14),(B,42,12),(G,68,16)],'guarda_tempestade':[(H,18,12),(D,40,12),(C,64,16)],'guarda_crepusculo':[(S,26,16),(S,52,14)],'guarda_podridao':[(A,24,16),(B,48,14),(U,74,16)],
 'guarda_aurora':[(D,20,14),(D,34,9),(S,54,14),(G,80,18)],'guarda_mares':[(U,24,16),(D,42,12),(H,62,14),(C,84,16)],
 'mestre':[(A,18,12),(B,31,9),(A,44,9),(C,70,18)],'soberano':[(S,30,18),(C,60,18)],'soberano_2':[(A,22,14),(S,46,14),(C,72,16)],'senhor_brasas':[(U,26,16),(C,56,18)],
 'forjador':[(C,22,14),(C,40,10),(C,58,10),(C,84,18)],'rei_partido':[(A,28,18),(B,54,16),(D,82,18)],'ferrugem':[(C,30,20),(A,64,18)]}
PO={'arauto':'pena#ffffff,luz','carcereiro':'faisca#48f0d8,wither','conde':'petala#d22a48,sangue','guarda_inverno':'gelo,faisca#ffffff','guarda_tempestade':'raio,faisca#ffe135','guarda_crepusculo':'sombra,runa#b070ff','guarda_podridao':'esporo#b8f048,veneno','soberano':'astral,runa#48f0d8','guarda_aurora':'pena#fff0dc,luz','guarda_mares':'agua,faisca#90f4ff',
 'soberano_2':'supremo,runa#d48aff','senhor_brasas':'fogo,brasa#ffc040','forjador':'brasa#ffb428,faisca#ffe0a0','rei_partido':'faisca#e8c8ff,vazio','ferrugem':'brasa#ff8a3c,fumaca#8a4a2a'}
COMUM={'A':A,'B':B,'C':C}
NOMES={'arauto':('Três Juízos','Three Judgments'),'carcereiro':('Corrente e Chave','Chain and Key'),'conde':('Estocadas Rubras','Crimson Thrusts'),'guarda_inverno':('Lâmina da Geada','Frost Blade'),'guarda_tempestade':('Para-raios','Lightning Rod'),
 'guarda_crepusculo':('Ceifa do Crepúsculo','Twilight Reaping'),'guarda_podridao':('Colheita Podre','Rotten Harvest'),'guarda_aurora':('Lança do Amanhecer','Lance of Daybreak'),'guarda_mares':('Fúria das Marés','Fury of the Tides'),'mestre':('Dança da Trindade','Trinity Dance'),'soberano':('Foice do Eclipse','Eclipse Scythe'),'soberano_2':('Cruz do Fim','Cross of the End'),
 'senhor_brasas':('Aço em Brasa','Burning Steel'),'forjador':('Quatro Marteladas','Four Hammer Blows'),'rei_partido':('Meia-lua Partida','Broken Crescent'),'ferrugem':('Peso das Eras','Weight of the Ages')}
# as armas dos chefes na mão de quem joga: guarda, três golpes, arcos (cores e quantos) e as partículas que só elas têm
RELIQUIAS={
 'presa_hidra':(P((-3,8.8,-8.4),(.30,-.34,-.89),(.2,.90,-.30),26,10,26,-24,'s'),(D,B,U),'7ad83c c8ff7a 3 esporo#7ad83c,veneno,agua'),
 'lamina_brasas':(BASE['senhor_brasas'][1][:13]+('c',),(U,A,C),'ff7a1c ffd257 1 brasa#ffc040,fogo,fumaca#3a2a24'),
 'foice_estelar':(BASE['guarda_crepusculo'][1],(A,S,B),'b192ff 48f0d8 2 astral,runa#b192ff,faisca#ffffff'),
 'lamina_primordial':(P((-5.6,3.2,-3),(.04,-.62,.78),(0,-.78,-.62),26,5,22,-22),(C,A,S),'ffb428 48f0d8 2 fogo,vento,sangue,runa#ffd257'),
 'lamina_partida':(BASE['rei_partido'][1],(A,B,D),'fff2b0 8a5cff 2 luz,vazio,faisca#e8c8ff'),
 'juramento':(BASE['rei_partido'][1],(A,S,C),'ffe6a0 ffffff 2 luz,faisca#ffd050,runa#ffe6a0'),
 'oitava_lamina':(BASE['mestre'][1],(A,B,S),'ffffff 6cc8ff 2 pena#ffffff,luz,agua'),
 'quebra_eras':(BASE['ferrugem'][1][:13]+('c',),(C,A,C),'ff9a30 8ff0e0 1 terra,brasa#ff9a30,runa#8ff0e0'),
 **{'lua_errante'+(f'_{k}' if k<7 else ''):(P((-4.8,6.4,-6.2),(.46,-.78,-.42),(-.25,.4,-.88),24,6,22,-22,'h'),(A,C,S),c) for k,c in enumerate(('c8ccd4 8a8e98 1 faisca#c8ccd4','5be06a d8ffdc 1 faisca#5be06a','4f8cff dce8ff 1 faisca#4f8cff,runa#dce8ff','b45cff f4e0ff 2 astral,faisca#b45cff,runa#f4e0ff','ffb92e fff6d0 2 luz,faisca#ffb92e,brasa#ffe08a','ff2844 ffd0cc 2 petala#d22a48,faisca#ff2844,brasa#ff5c6c','fff2b8 c880ff 2 astral,luz,faisca#fff2b8,runa#c880ff'),1)},
 'punho_tita':(None,(),'d8b070 ff9a30 1 terra,faisca#ffd860,brasa#ff9a30')}
def quadros(n):
    """a sequência em (tique, pose, volta do corpo); a mão esquerda segue o jeito de lutar do chefe, a não ser que o golpe peça outra"""
    e=BASE[n][1][-1];q=[];volta=0
    for g,t,w in SEQ[n]:
        for k,(p,x) in enumerate(zip((g[0],g[0],g[1],g[2],g[2]),(t-w*.45,t-2.5,t,t+3,t+7 if w>9 else t+4))):
            p=list(p);p[-1]=e if p[-1]=='c' else p[-1];q.append((round(x,1),tuple(p),volta+(GIRA[k] if g is S else 0)))
        if g is S:volta-=360
    q=[a for i,a in enumerate(q) if i==0 or a[0]>q[i-1][0]];return q,volta,SEQ[n][-1][1]+18
def linha(n,modo,t,p,volta=0):
    e=p[-1];return ' '.join([n,modo,f'{t:g}',*(f'{v:g}' for v in p[:-1]),f'{volta:g}',e if isinstance(e,str) else ','.join(f'{v:g}' for v in e)])
def escreve(arq):
    o=[linha('_','parado',0,P((-6.2,10.4,-2.4),(-.10,.40,-.91),(0,.91,.40),8,3,6,-6,'s')),linha('_','luta',0,P((-1.6,8.4,-8),(.16,-.60,-.78),(0,.78,-.60),14,5,20,-20)),
     linha('_haste','parado',0,P((-6,8,-5),(.02,-.99,-.10),(0,.10,-.99),0,3,3,-3,'s')),linha('_haste','luta',0,P((-5.4,8.6,-3.4),(.40,-.74,-.54),(-.2,.5,-.84),24,6,22,-22,'h'))]
    for g,c in COMUM.items():o+=[linha('_',g,t,p) for t,p in zip((1.4,4,6.5,8.5),(c[0],c[1],c[2],c[2]))]
    for n,(r,g) in BASE.items():
        o+=[linha(n,'parado',0,r),linha(n,'luta',0,g)];q,v,fim=quadros(n);o+=[linha(n,'golpe',*a) for a in q];o.append(linha(n,'golpe',fim,g,v))
        for i,(k,t,w) in enumerate(SEQ[n]):
            t_=next(a for a,b in dict(A=A,B=B,C=C,D=D,U=U,G=G,S=S,L=L,H=H).items() if b is k);o.append(f"{n} impacto {t} {t_} {PO[n] if n in PO else ('fogo,brasa#ff8f1f','vento,faisca#d8fff4','sangue,petala#d22a48','caos,runa#ffd257')[i]}")
    for n,(g,l,r) in RELIQUIAS.items():
        o.append(f'{n} rastro {r}')
        if g:o.append(linha(n,'luta',0,g))
        for k,q in zip('ABC',l):o+=[linha(n,k,t,p,v) for t,p,v in zip((.20,.42,.56,.80),(q[0],q[1],q[2],q[2]),(0,-190,-330,-360) if q is S else (0,)*4)]
    open(arq,'w').write('\n'.join(o)+'\n');return len(o)
if __name__!='posturas':
    print('posturas',escreve(R+'posturas.txt'))
    for k,(a,b) in NOMES.items():pt[f'{M}.golpe_arma.{k}'],en[f'{M}.golpe_arma.{k}']=a,b
