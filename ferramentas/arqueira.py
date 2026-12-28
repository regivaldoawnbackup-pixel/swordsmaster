# 4.9: a classe Arqueira. Arco do Vendaval esculpido, traje em cubos, símbolo e textos; usado por porta.py com uma cópia dos nomes
import math
# ---------- Arco do Vendaval: quatro níveis ----------
def _fita(pts,larg):
    """Contorno de uma fita que segue os pontos, com meia largura larg(t)."""
    a,b=[],[];n=len(pts)
    for i,(x,y) in enumerate(pts):
        p,q=pts[max(0,i-1)],pts[min(n-1,i+1)];dx,dy=q[0]-p[0],q[1]-p[1];d=math.hypot(dx,dy) or 1;w_=larg(i/(n-1));a.append((x-dy/d*w_,y+dx/d*w_));b.append((x+dy/d*w_,y-dx/d*w_))
    return a+b[::-1]
def _curva(P,n=40):
    """Catmull-Rom pelos pontos."""
    P=[P[0]]+P+[P[-1]];o=[]
    for i in range(1,len(P)-2):
        for k in range(n//(len(P)-3)):
            t=k/(n//(len(P)-3));p0,p1,p2,p3=P[i-1:i+3];o.append(tuple(.5*(2*p1[j]+(p2[j]-p0[j])*t+(2*p0[j]-5*p1[j]+4*p2[j]-p3[j])*t*t+(3*p1[j]-p0[j]-3*p2[j]+p3[j])*t**3) for j in(0,1)))
    return o+[P[-1]]
_MAD=[['2c1a0e','4a2e18','6b4524','8f6236','b98a52'],['23300f','3a5220','567a2e','7ba445','a8cf6c'],['10331f','1c5a34','2f8a4c','55bd6c','a0eaa0'],['0c3a34','12665a','1e9c84','4fd8b4','c8fff0']]
_MET=[['3a3f48','6a717e','9aa3b0','c9d2dc'],['4a4f5a','8089a0','b4bfd2','eef4ff'],['6b4210','b07a1c','e0b034','fff0a0'],['7a5412','c08a22','f4cc4c','fffbd0']]
_PEN=[['5a6a3c','7f9450','a9bf72','d0e29c'],['3f6b2a','5f9a3a','8cc956','c8f08c'],['2a7a4a','44b066','7ce08e','d4ffd0'],['1f8a86','3cc8b4','8cf4dc','f4fffa']]
_COR=['#d8cfae','#dfe8d0','#c8ffc0','#b8fff0']
def vendaval(n):
    p=FORJA.Peca();m_=n-1;R,M_,Pn=_MAD[m_],_MET[m_],_PEN[m_];esp=lambda q:[(x,98-y) for x,y in q]
    # penas por fora, da mais longe do cabo para a mais perto
    pen=[((-3,61),30,15),((-3,67),44,17),((-1,74),60,16),((4,81),78,14)][:n]
    for (x,y),g,c in pen:
        c+=n;a=math.radians(180-g);ux,uy=math.cos(a),math.sin(a);nx,ny=-uy,ux
        q=[(x+nx*2.6,y+ny*2.6),(x+ux*c*.55+nx*3.4,y+uy*c*.55+ny*3.4),(x+ux*c,y+uy*c),(x+ux*c*.6-nx*1.6,y+uy*c*.6-ny*1.6),(x-nx*2.2,y-ny*2.2)]
        eixo=[(x,y),(x+ux*c*.8,y+uy*c*.8)]
        for f in(lambda z:z,esp):
            FORJA.esculpe(p,FORJA.forma(f(q)),[0,1,1],Pn,textura=lambda u,v,d:-.8 if int(u*1.1+v*.7)%4==0 else 0);FORJA.pinta(p,FORJA.forma(f(_fita([eixo[0],((eixo[0][0]+eixo[1][0])/2,(eixo[0][1]+eixo[1][1])/2),eixo[1]],lambda t:.75))),M_[2])
    # braços do arco
    L=_curva([(0,49),(-2.5,57),(-3,66),(1,76),(9,86),(18,92.5),(20.5,95.5),(17,98)]);larg=lambda t:(4.3-2.6*t)*(1 if t<.9 else .8)
    for f in(lambda z:z,esp):
        FORJA.esculpe(p,FORJA.forma(f(_fita(L,larg))),[1,2,3,3],R,textura=lambda u,v,d:-.9 if int(v*.9+u*.35)%7==0 else .3 if int(u*2+v)%5==0 else 0)
        if n>1:FORJA.pinta(p,FORJA.forma(f(_fita(L[6:-4],lambda t:.8))),M_[2] if n<4 else 'eafff6')
        # ponteiras de metal e anéis
        FORJA.esculpe(p,FORJA.forma(f(_fita(L[-7:],lambda t:2.5-t))),[1,2,3],M_)
        for k in((7,),(7,17),(7,17,24),(7,14,20,26))[m_]:FORJA.esculpe(p,FORJA.forma(f(_fita(L[k:k+3],lambda t:larg(k/40)+1.2))),[3,4,4,4],M_)
    # cabo de couro e a gema no meio
    FORJA.cabo(p,41,58,['3a2212','5e3a20','86582f'],[M_[1],M_[2],M_[3]] if n>2 else ['7a5a3a','a07a50','c49c6c'],2.6,4)
    for y in(39,57):FORJA.anel(p,y,4,M_,3)
    if n>1:
        g=['0e4a2a','1c8a48','3fd070','a8ffb0','f0fff0'] if n<4 else ['0a5a58','14a49a','3cf0d8','b4fff4','ffffff']
        for y in(62,36):FORJA.gema(p,-3,y,3 if n<4 else 4,g,1.3,z=3)
    return p
def _arco_jogo(p):
    """o cabo fica no zero e os braços em pé, como os outros arcos"""
    q,n,pal=FORJA.malha(p);t=.2;v=np.stack([(q[...,0]-FORJA.CX-.5)*t,(q[...,1]-49)*t,(q[...,2]-FORJA.CZ-.5)*t,q[...,3],q[...,4]],-1);return np.concatenate([v.reshape(len(v),20),n],1).tolist(),Image.fromarray(pal)
_cd=json.load(open(AS+'cordas.json'))
VEND=['vendaval','vendaval_2','vendaval_3','vendaval_4']
for _n,_i in enumerate(VEND,1):
    _p=vendaval(_n);_q,_pal=_arco_jogo(_p);compacta('arma/'+_i,_q);png(_pal,f'textures/arma/{_i}.png');_cd[_i]=[4.0,-9.3,9.3,_COR[_n-1]]
    _f=np.asarray(FORJA.frente(_p)).copy();_x=FORJA.CX+20
    for _y in range(4,95):
        if not _f[_y,_x,3]:_f[_y,_x]=[int(_COR[_n-1][k:k+2],16) for k in(1,3,5)]+[255]
    _ys,_xs=np.nonzero(_f[...,3]);_f=Image.fromarray(_f[_ys.min():_ys.max()+1,_xs.min():_xs.max()+1])
    png(FORJA.icone(_f.resize((max(1,round(_f.width*.8)),round(_f.height*.8)),0),64,{3:2,4:4}.get(_n,0),_i),f'textures/item/{_i}.png')
json.dump(_cd,open(AS+'cordas.json','w'),separators=(',',':'))
# ---------- traje: quatro peças em cubos, presas no corpo do jogador ----------
_VD,_V2,_CO,_C2,_OU,_CR=('pano','3f7a34','c8a040'),('pano','2c5a28','2c5a28'),('liso','6e4526'),('liso','4a2c16'),('metal','d8a83c'),('pano','e8dcc0')
_PV=dict(head=(0,24,0),body=(0,24,0),rightArm=(-5,22,0),leftArm=(5,22,0),rightLeg=(-1.9,12,0),leftLeg=(1.9,12,0))
def _nova(n,*ossos):
    b=Peca('traje_'+n);b.ossos.clear();b.ix.clear()
    for o in ossos:b.osso(o,None,_PV[o])
    return b
def _lados(b,p,o,t,mat,rot=None,pv=None,infl=0): # a peça do lado esquerdo e a do direito, espelhada
    b.c('left'+p,o,t,mat,rot=rot,pv=pv,infl=infl)
    b.c('right'+p,(-o[0]-t[0],o[1],o[2]),t,mat,rot=rot and (rot[0],-rot[1],-rot[2]),pv=pv and (-pv[0],pv[1],pv[2]),infl=infl)
def t_elmo():
    b=_nova('elmo','head');c=lambda *a,**k:b.c('head',*a,**k);d=lambda *a,**k:b.dos2('head',*a,**k)
    # capuz aberto na frente
    c((-4.7,32,-4.5),(9.4,1.1,9.3),_VD);c((-4.7,23.8,4.1),(9.4,8.6,1.1),_VD);d((4,23.8,-4.3),(1.1,8.6,8.8),_VD);c((-4.9,30.6,-5.3),(9.8,2.3,1.2),_VD,rot=(8,0,0));d((3.7,24.2,-5),(1.2,7,1.1),_VD)
    c((-3.6,32.9,-3.4),(7.2,.9,7.6),_V2);c((-3.3,29.6,4.9),(6.6,3.8,1.8),_VD);c((-2.4,28.2,6.2),(4.8,3.6,1.6),_V2,rot=(-24,0,0));c((-1.4,26,7.1),(2.8,3.2,1.3),_VD,rot=(-34,0,0))
    # borda dourada e o broche com pedra verde
    c((-4.95,30.3,-5.65),(9.9,.6,.9),_OU,rot=(8,0,0));d((3.55,24,-5.25),(.7,6.6,.7),_OU);b.losango('head',(0,31.6,-5.7),2.2,1.1,_OU,('gema','c8ffb0','2f9a4c'))
    # duas penas de falcão
    for i,(x,y,z,h,g) in enumerate(((4.9,29.6,.6,8.4,-30),(5,29.2,2.6,6.6,-52))):
        r=(-g,0,-12);pv=(x,y,z);c((x,y,z-.9),(.5,h,2),_CR if i==0 else ('pano','a8cf6c'),rot=r,pv=pv);c((x-.1,y,z-.2),(.7,h+.5,.5),_C2,rot=r,pv=pv);c((x-.05,y+h-1.8,z-.95),(.6,1.9,2.1),('pano','3f7a34'),rot=r,pv=pv)
    b.rebites('head',[(5.2,29.8,1)],_OU,1.3)
    # gola que cai nos ombros
    c((-5.2,22.7,-4.6),(10.4,1.5,9.6),_V2);c((-5.35,22.4,-4.75),(10.7,.5,9.9),_OU);return b
def t_peitoral():
    b=_nova('peitoral','body','rightArm','leftArm');c=lambda *a,**k:b.c('body',*a,**k);d=lambda *a,**k:b.dos2('body',*a,**k)
    c((-4,12,-2),(8,12,4),_VD,infl=.75);c((-1.1,12.6,-3),(2.2,10.6,.6),_CR)
    for y in(14.4,16.8,19.2,21.4):c((-1.5,y,-3.25),(3,.5,.5),_C2)
    d((1.7,13,-3.15),(3,10,.7),_CO,rot=(0,4,0));d((1.6,12.7,-3.3),(3.3,.55,.8),_OU,rot=(0,4,0))
    # correia da aljava, cinto e fivela
    c((-1,9.8,-3.75),(2,15.6,.6),_C2,rot=(0,0,-38),pv=(0,17.6,-3.4));c((-1.5,16.9,-4.05),(3,1.9,.7),_OU,rot=(0,0,-38),pv=(0,17.8,-3.7))
    c((-5,11.2,-3),(10,1.9,6),_C2);c((-1.4,10.9,-3.6),(2.8,2.5,.9),_OU);c((-.7,11.5,-3.85),(1.4,1.3,.5),('gema','c8ffb0','2f9a4c'));d((3,9.7,-3.4),(1.9,2.4,1.2),_CO);d((2.9,11.3,-3.5),(2.1,.6,1.3),_OU)
    # aljava nas costas, cheia de flechas
    r=dict(rot=(0,0,26),pv=(0,17,4.4));c((-1.9,11.5,2.9),(3.8,10.5,3.2),_CO,**r);c((-2.15,11.2,2.7),(4.3,1.2,3.6),_OU,**r);c((-2.15,20.8,2.7),(4.3,1.3,3.6),_OU,**r);c((-2.05,16,2.8),(4.1,.8,3.4),_C2,**r);c((-.8,17.6,5.9),(1.6,1.6,.5),('gema','c8ffb0','2f9a4c'),**r)
    for x,z,h,k in((-1.2,3.7,4.2,0),(0,4.9,5.2,1),(1.2,3.8,3.6,0),(.1,3.4,4.8,1),(-1.1,5.2,3.4,1)):
        c((x-.22,21.5,z-.22),(.45,h,.45),('liso','b08a5a'),**r);c((x-.75,21+h,z-.12),(1.5,2,.25),_CR if k else ('pano','7ab84a'),**r);c((x-.12,21+h,z-.75),(.25,2,1.5),_CR if k else ('pano','7ab84a'),**r)
    # meia capa
    c((-4.6,20.4,2.75),(9.2,3.2,.7),_V2)
    _lados(b,'Arm',(4,12,-2),(4,12,4),_VD,infl=.55);_lados(b,'Arm',(3.6,21.4,-3.1),(5.6,3.4,6.2),_V2,rot=(0,0,-6));_lados(b,'Arm',(3.7,21.1,-3.25),(5.8,.6,6.5),_OU,rot=(0,0,-6))
    _lados(b,'Arm',(3.7,12.6,-2.9),(5,4.6,5.8),_CO);_lados(b,'Arm',(3.5,16.6,-3.1),(5.4,.7,6.2),_OU);_lados(b,'Arm',(3.5,12.4,-3.1),(5.4,.7,6.2),_OU)
    for y in(13.8,15.2):_lados(b,'Arm',(5.2,y,-3.3),(2,.45,.6),_C2)
    # só o ombro esquerdo leva a placa
    b.c('leftArm',(4.2,23.4,-3.4),(6,1.4,6.8),_CO,rot=(0,0,-10));b.c('leftArm',(4.4,24.6,-2.6),(5,.8,5.2),_OU,rot=(0,0,-10));b.c('leftArm',(4.6,22,-3.7),(5.4,1.2,7.4),_CO,rot=(0,0,-16));return b
def t_calcas():
    b=_nova('calcas','body','rightLeg','leftLeg');b.c('body',(-4,11.6,-2),(8,4,4),_CO,infl=.5);b.c('body',(-4.8,11.7,-2.8),(9.6,1.4,5.6),_C2)
    # túnica em pontas, na frente, atrás e dos lados
    _lados(b,'Leg',(.1,6.4,-3.1),(3.9,6,.6),_VD,rot=(-5,0,3));_lados(b,'Leg',(.4,5.4,-3.15),(2.6,1.2,.6),_VD,rot=(-5,0,3));_lados(b,'Leg',(.1,6.4,2.5),(3.9,6,.6),_VD,rot=(5,0,3));_lados(b,'Leg',(3.9,7,-2.5),(.6,5.4,5),_V2,rot=(0,0,6))
    _lados(b,'Leg',(-.1,3.2,-2),(4,8.8,4),_CO,infl=.42);_lados(b,'Leg',(.1,4.6,-2.9),(3.6,2.7,.9),_C2);_lados(b,'Leg',(1.2,5.3,-3.2),(1.4,1.4,.5),_OU)
    b.c('leftLeg',(4.2,3.6,-1.2),(1,4.6,2),_C2);b.c('leftLeg',(4.35,7.8,-.7),(.8,2,1),_OU);b.c('leftLeg',(-.4,6.8,-2.6),(4.9,.7,5.2),_C2);return b
def t_botas():
    b=_nova('botas','rightLeg','leftLeg')
    _lados(b,'Leg',(-.1,0,-2),(4,5.2,4),_CO,infl=.8);_lados(b,'Leg',(-.4,-.5,-4.5),(4.6,2.3,2.2),_CO);_lados(b,'Leg',(-.6,-.7,-4.7),(5,.7,7.8),_C2);_lados(b,'Leg',(-1.05,4.8,-3),(5.9,1.9,6),_VD);_lados(b,'Leg',(-1.15,4.6,-3.1),(6.1,.5,6.2),_OU)
    for y in(2.2,3.6):_lados(b,'Leg',(-.3,y,-3.1),(4.4,.5,.5),_C2)
    # asinha no tornozelo
    for i,(h,g) in enumerate(((4.6,-24),(3.8,-46),(2.8,-68))):_lados(b,'Leg',(4.9,3.2,-.4+i*.7),(.4,h,1.3),_CR,rot=(-g,0,-10),pv=(4.9,3.2,.2+i*.7))
    _lados(b,'Leg',(4.7,2.6,-.4),(.9,1.6,1.9),_OU);return b
_NO=dict(elmo=('Capuz da Arqueira','Archer Hood'),peitoral=('Gibão da Arqueira','Archer Jerkin'),calcas=('Calças da Arqueira','Archer Leggings'),botas=('Botas da Arqueira','Archer Boots'))
_AR=dict(elmo=(3,621,['MGM','M M']),peitoral=(8,900,['M M','MGM','MMM']),calcas=(6,846,['MGM','M M','M M']),botas=(3,729,['G G','M M']))
_la=[]
def _icone_traje(g,im,giro,incl):
    f=retrato(g,im,256,giro,incl).convert('RGBA');a=np.asarray(f);ys,xs=np.nonzero(a[...,3]>40);f=f.crop((xs.min(),ys.min(),xs.max()+1,ys.max()+1));k=58/max(f.size);f=f.resize((max(1,round(f.width*k/2)),max(1,round(f.height*k/2))),Image.BOX)
    o=np.zeros((32,32,4),np.uint8);a=np.asarray(f);y,x=(32-a.shape[0])//2,(32-a.shape[1])//2;m=a[...,3]>120;o[y:y+a.shape[0],x:x+a.shape[1]][m]=np.concatenate([a[m][:,:3],np.full((m.sum(),1),255,np.uint8)],1)
    c=o[...,3]>0;P=np.pad(c,1);b=(P[2:,1:-1]|P[:-2,1:-1]|P[1:-1,2:]|P[1:-1,:-2])&~c;o[b]=(26,20,14,255);return Image.fromarray(o).resize((64,64),0)
for _q,_f in dict(elmo=t_elmo,peitoral=t_peitoral,calcas=t_calcas,botas=t_botas).items():
    _g,_im=_f().fecha();_i=f'traje_{_q}_arqueira';_t='sm_'+_i;malha(f'armadura/armadura_{_q}_arqueira',geo(_g));png(_im,f'textures/armadura/{_t}.png');globals().get('TRAJE_',{}).__setitem__(_q,(_g,_im))
    png(_icone_traje(_g,_im,*dict(elmo=(-34,22),peitoral=(-28,14),calcas=(-28,14),botas=(-36,24))[_q]),f'textures/item/{_i}.png')
    acresc('armaduras.txt',f"{_i} {_q} arqueira 1 1 {_AR[_q][0]} {_AR[_q][1]} rare gema_veneno armadura_{_q}_arqueira {_t}")
    item_novo(_i,*_NO[_q]);receita(_i,_AR[_q][2],{'M':IV('leather'),'G':IM('gema_veneno')})
    _tp=f"{R}data/minecraft/tags/item/{dict(elmo='head',peitoral='chest',calcas='leg',botas='foot')[_q]}_armor.json";_tj=json.load(open(_tp));_tj['values'].append(f'{M}:{_i}');json.dump(_tj,open(_tp,'w'),separators=(',',':'))
_b=json.load(open(R+'bonus.json'));_b['trajes']['arqueira']={'p':{'flecha':2},'c':{'critico':3,'desvio':2,'veloz':1}};json.dump(_b,open(R+'bonus.json','w'),separators=(',',':'))
# ---------- textos e números ----------
_pc=lambda s:s.replace('%','%%')
nvs(('classe.arqueira','Arqueira','Archer'),('classe.arqueira.resumo','Vence de longe, antes que cheguem perto','Wins from afar, before they get close'),
 ('classe.arqueira.p0','Mão Firme','Steady Hand'),('classe.arqueira.p0.diz',*map(_pc,('flechas de qualquer arco causam 20% a mais de dano','arrows from any bow deal 20% more damage'))),
 ('classe.arqueira.p1','Pés Leves','Light Feet'),('classe.arqueira.p1.diz','corre mais rápido e sofre metade do dano de queda','runs faster and takes half fall damage'),
 ('classe.arqueira.p2','Tiro Duplo','Double Shot'),('classe.arqueira.p2.diz',*map(_pc,('25% das flechas que acertam trazem outra, com metade do dano','25% of arrows that hit bring another, with half the damage'))),
 ('traje.arqueira','Arqueira','Archer'),('traje.arqueira.p',*map(_pc,('+2% de dano de flecha','+2% arrow damage'))),('traje.arqueira.c',*map(_pc,('+3% de crítico, +2% de desvio, Velocidade','+3% critical, +2% dodge, Speed'))),('bn.flecha','Dano de flecha','Arrow damage'),
 ('combo.alvo_perfeito','Alvo Perfeito','Perfect Target'),('combo.alvo_perfeito.diz','estoura a marca em todos os marcados','bursts the mark on every marked enemy'),('combo.ventania','Ventania','Gale'),('combo.ventania.diz','18 flechas para todos os lados, que empurram','18 arrows in every direction, pushing enemies'))
_HA=[('Tiro Perfurante','Piercing Shot','flecha que atravessa tudo em linha reta por 34 blocos','an arrow that pierces everything in a line for 34 blocks',15,6),('Recuo Ágil','Agile Retreat','salta para trás sem poder ser ferida e solta um leque de flechas','leaps back, untouchable, and fires a fan of arrows',25,13),
 ('Marca da Caçada','Mark of the Hunt','até 6 inimigos brilham por 12 s e recebem 30% a mais de dano seu','up to 6 enemies glow for 12 s and take 30% more damage from you',30,30),('Tempestade de Flechas','Arrow Storm','flechas caem por 4 s onde você mira, em 8 blocos de raio','arrows fall for 4 s where you aim, in an 8-block radius',75,90),
 ('Rajada Certeira','True Volley','8 flechas voam nos inimigos à frente','8 arrows fly at the enemies ahead',25,11),('Armadilhas de Caça','Hunting Traps','arma 4 armadilhas por 15 s, que ferem e prendem quem pisar','sets 4 traps for 15 s that hurt and hold whoever steps on them',45,24)]
for _i,(a,b,c,d,m,s) in enumerate(_HA):nvs((f'hc.arqueira.{_i}',a,b),(f'hc.arqueira.{_i}.diz',_pc(c),_pc(d)));acresc('habilidades.txt',f'arqueira {_i} {m} {s}')
nvs(('hc.vendaval.0','Tiro do Vendaval','Gale Shot'),('hc.vendaval.0.diz','puxe e solte como um arco. Não gasta flecha, só 3 de mana','draw and release like a bow. Uses no arrows, only 3 mana'),('hc.vendaval.1','Flechas Caçadoras','Seeking Arrows'),('hc.vendaval.1.diz','3 flechas de vento perseguem os inimigos','3 wind arrows chase the enemies'))
acresc('habilidades.txt','vendaval 0 3 0.6','vendaval 1 30 12')
for _n,(_i,_d) in enumerate(zip(VEND,(5,7,9,12)),1):
    _s=['',' II',' III',' IV'][_n-1];item_novo(_i,'Arco do Vendaval'+_s,'Gale Bow'+_s);acresc('habilidades.txt',f'item_{_i} {_d} 0 0')
receita('vendaval',[' GS','V S',' GS'],{'G':IM('graveto_divino'),'V':IM('gema_vento'),'S':IV('string')})
receita('vendaval_2',['GDG','DWD','GDG'],{'G':IM('gema_vento'),'D':IV('diamond'),'W':IM('vendaval')})
receita('vendaval_3',['AVA','VWV','AVA'],{'A':IM('gema_astral'),'V':IM('gema_vazio'),'W':IM('vendaval_2')})
receita('vendaval_4',['DED','DWD','DED'],{'D':IM('dragonita'),'E':IM('essencia'),'W':IM('vendaval_3')})
for o in(pt,en):o[f'{M}.guia.classes.texto']=o[f'{M}.guia.classes.texto'].replace('6 class','7 class')
nvs(('guia.classes.texto',pt[f'{M}.guia.classes.texto']+'\nArqueira: luta de longe. As habilidades dela não pedem arco na mão, mas flechas de qualquer arco batem mais forte. O Arco do Vendaval puxa e solta como um arco comum e não gasta flecha.',
 en[f'{M}.guia.classes.texto']+'\nArcher: fights from afar. Her abilities do not need a bow in hand, but arrows from any bow hit harder. The Gale Bow draws and releases like a normal bow and uses no arrows.'))
# ---------- símbolo da classe: a moldura das outras, em verde, com um arco ----------
_k=np.asarray(Image.open(f'{AS}textures/gui/classe_invocador.png').convert('RGBA')).copy()
_f=_k[8,2].copy() if 0 else None;import colorsys as _cs
for y in range(16):
    for x in range(16):
        if _k[y,x,3]:
            h,s,v=_cs.rgb_to_hsv(*(_k[y,x,:3]/255.));_k[y,x,:3]=[int(c*255) for c in _cs.hsv_to_rgb(.28,min(1,s*.95),v)] if s>.25 else _k[y,x,:3]
_fu=[tuple(_k[y,x,:3]) for y in range(3,13) for x in range(3,13)];_fu=max(set(_fu),key=_fu.count);_k[3:13,3:13,:3]=_fu
_d=['..www.....','..ghww....','....hww...','.....hww..','ooooooohwf','.....hww..','....hww...','..ghww....','..www.....']
_d=['.www......','.s.hww....','.s...hw...','.s....hw..','ooooooohff','.s....hw..','.s...hw...','.s.hww....','.www......']
_pl=dict(w=(214,255,170),h=(120,200,80),s=(236,230,206),o=(196,140,84),f=(240,246,250))
for j,l in enumerate(_d):
    for i,c in enumerate(l):
        if c in _pl:_k[3+j,3+i,:3]=_pl[c]
png(Image.fromarray(_k),'textures/gui/classe_arqueira.png')
