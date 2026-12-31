# As construções refeitas na 4.2 com os blocos próprios; usado por porta.py depois de construcao.py
_CN={l.split()[0] for l in CONS}|{'rocha_partida','tijolos_partidos','rocha_entalhada','terra_partida','grama_prata','grama_rubra','cinza_viva','chao_cristal','cristal_partido','brasa_viva','tronco_prata','tabuas_prata','folhas_prata','tronco_rubro','tabuas_rubro','folhas_rubro','capim_prata','flor_lamina','broto_brasa','dente_cristal'}
OP=dict(north='south',south='north',east='west',west='east')
class Casa(Lugar):
    def B(s,b,x,y,z,X=None,Y=None,Z=None):
        n=b.split('[')[0];b=f'{M}:{b}' if n in _CN else b
        if n.endswith('_leaves') and '[' not in b or n.startswith('folhas_') and '[' not in b:b+='[persistent=true]'
        super().B(b,x,y,z,X,Y,Z)
    def E(s,b,f,x,y,z,X=None,Z=None,alto=False):
        """escada: a parte alta fica para o lado f"""
        s.B(('escada_'+b if 'escada_'+b in _CN else b+'_stairs')+f'[facing={f},half={"top" if alto else "bottom"}]',x,y,z,X,y,Z)
    def J(s,b,x,y,z,X=None,Z=None,alto=False):s.B(('laje_'+b if 'laje_'+b in _CN else b+'_slab')+f'[type={"top" if alto else "bottom"}]',x,y,z,X,y,Z)
    def P(s,b,x,y,z,h):s.B('pilar_'+b,x,y,z,x,y+h-1,z)
    def quatro(s,f,x,z):
        for a,b in {(x,z),(-x,z),(x,-z),(-x,-z)}:f(a,b)
    def oito(s,f,r,n=8,fase=0):
        for i in range(n):g=math.pi*2*(i+fase)/n;f(round(math.cos(g)*r),round(math.sin(g)*r),i)
    def dentro(s,dx,dz):return ('west' if dx>0 else 'east') if abs(dx)>abs(dz) else ('north' if dz>0 else 'south')
    def beirada(s,b,x0,y,z0,x1,z1,alto=False,fora=False):
        """moldura retangular de escadas que sobem para dentro"""
        g=(lambda f:OP[f]) if fora else (lambda f:f)
        s.E(b,g('south'),x0,y,z0,x1,z0,alto);s.E(b,g('north'),x0,y,z1,x1,z1,alto);s.E(b,g('east'),x0,y,z0+1,x0,z1-1,alto);s.E(b,g('west'),x1,y,z0+1,x1,z1-1,alto)
    def aro(s,b,y,r,x0=0,z0=0,alto=False,fora=False):
        """círculo de escadas viradas para o centro"""
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                d=x*x+z*z
                if (r-1)*(r-1)+(r-1)*.6<d<=r*r+r*.6:f=s.dentro(x,z);s.E(b,OP[f] if fora else f,x0+x,y,z0+z,alto=alto)
    def telhado(s,b,x0,x1,z0,z1,y,eixo='x',beira=1,empena=None,oco=True):
        """duas águas com beiral; empena fecha os triângulos"""
        cheio='telhas_'+b[6:] if b.startswith('telha_') else 'tabuas_'+b if 'tabuas_'+b in _CN else 'tijolos_'+b if 'tijolos_'+b in _CN else b+'_planks'
        p0,p1=(z0,z1) if eixo=='x' else (x0,x1);q0,q1=(x0,x1) if eixo=='x' else (z0,z1);c=lambda p,q,Y,w,**k:None
        n=(p1-p0)//2+beira;par=(p1-p0)%2
        for k in range(-1 if beira>1 else 0,n+1):
            a,e=p0-beira+k,p1+beira-k;Y=y+k-beira
            if a>e:break
            if empena and a>=p0 and a<e:
                if eixo=='x':
                    for q in(q0,q1):s.B(empena,q,Y,a,q,Y,e)
                    if oco:s.B('air',q0+1,Y,a+1,q1-1,Y,e-1) if a+1<=e-1 else None
                else:
                    for q in(q0,q1):s.B(empena,a,Y,q,e,Y,q)
                    if oco:s.B('air',a+1,Y,q0+1,e-1,Y,q1-1) if a+1<=e-1 else None
            if a==e:
                if eixo=='x':s.B(cheio,q0-beira,Y-0,a,q1+beira,Y,a)
                else:s.B(cheio,a,Y,q0-beira,a,Y,q1+beira)
                if eixo=='x':s.J(b,q0-beira,Y+1,a,q1+beira,a)
                else:s.J(b,a,Y+1,q0-beira,a,q1+beira)
                break
            if eixo=='x':s.E(b,'south',q0-beira,Y,a,q1+beira,a);s.E(b,'north',q0-beira,Y,e,q1+beira,e)
            else:s.E(b,'east',a,Y,q0-beira,a,q1+beira);s.E(b,'west',e,Y,q0-beira,e,q1+beira)
        return y+n
    def pagode(s,b,x0,x1,z0,z1,y,n,viga=None):
        """telhado de quatro águas com as pontas levantadas"""
        for k in range(n):
            a,c,d,e=x0+k,x1-k,z0+k,z1-k
            if a>c or d>e:break
            s.beirada(b,a,y+k,d,c,e) if a<c and d<e else s.B('telhas_'+b[6:],a,y+k,d,c,y+k,e)
        for x,z in((x0,z0),(x1,z0),(x0,z1),(x1,z1)):s.J(b,x,y+1,z)
        if viga:s.beirada(viga,x0+1,y-1,z0+1,x1-1,z1-1,alto=True)
    def cone(s,b,r,y,h,x0=0,z0=0,ponta=None):
        t='telhas_'+b[6:] if b.startswith('telha_') else 'tijolos_'+b
        ant=None
        for i in range(h):
            q=round(r*(1-i/h));
            if q<1:break
            if ant==q:s.anel(t,y+i,q,x0=x0,z0=z0)
            else:s.aro(b,y+i,q,x0,z0);s.anel(t,y+i,q-1,x0=x0,z0=z0) if q>1 else s.B(t,x0,y+i,z0)
            ant=q
        s.B(t,x0,y+h-1,z0);s.B(ponta or 'lightning_rod',x0,y+h,z0);return y+h
    def cilindro(s,b,r,y0,y1,x0=0,z0=0,b2=None,p=.2,oco=True):
        if oco and r>1:s.disco('air',y0,r-1,x0,z0,y1)
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                d=x*x+z*z
                if (r-1)*(r-1)+(r-1)*.6<d<=r*r+r*.6:
                    if b2:
                        for y in range(y0,y1+1):s.B(b2 if s.r_.random()<p else b,x0+x,y,z0+z)
                    else:s.B(b,x0+x,y0,z0+z,x0+x,y1,z0+z)
    def mosaico(s,y,r,L,x0=0,z0=0):
        """piso redondo em anéis: L=[(raio, bloco, bloco alternado)]"""
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                d=(x*x+z*z)**.5
                if d>r+.45:continue
                for q,a,b in L:
                    if d<=q+.45:s.B(b if b and int((math.atan2(z,x)+math.pi)/math.pi*8+.01)%2 else a,x0+x,y,z0+z);break
    def arvore(s,x,z,h,tronco,folha,r=3,y=1,copa=.8):
        s.B(tronco,x,y,z,x,y+h-1,z)
        for a in range(-r,r+1):
            for b in range(-r,r+1):
                for c in range(-r+1,r+1):
                    d=(a*a+b*b+(c/copa)**2)**.5
                    if d<=r-.1 and (d<r-1 or s.r_.random()<.82) and not(a==b==0 and c<0):s.B(folha,x+a,y+h+c,z+b)
        for a,b in((1,0),(0,1),(-1,0),(0,-1)):
            if s.r_.random()<.5:s.B(tronco+f'[axis={"x" if a else "z"}]' ,x+a,y+h-2,z+b)
    def esfera(s,b,x,y,z,a,h,c,b2=None,p=.2,cond=None):
        """elipsoide cheio"""
        for i in range(-math.ceil(a),math.ceil(a)+1):
            for j in range(-math.ceil(h),math.ceil(h)+1):
                for k in range(-math.ceil(c),math.ceil(c)+1):
                    if (i/a)**2+(j/h)**2+(k/c)**2<=1.05 and (not cond or cond(i,j,k)):s.B(b2 if b2 and s.r_.random()<p else b,round(x)+i,round(y)+j,round(z)+k)
    def linha(s,b,p,q,g=0,b2=None):
        n=max(abs(q[i]-p[i]) for i in range(3)) or 1;n=int(math.ceil(n))
        for t in range(n+1):
            c=[round(p[i]+(q[i]-p[i])*t/n) for i in range(3)];w=b2 if b2 and s.r_.random()<.25 else b
            s.B(w,c[0]-g,c[1],c[2]-g,c[0]+g,c[1],c[2]+g) if g else s.B(w,*c)
    def curva(s,b,pts,g=0,b2=None):
        for a,c in zip(pts,pts[1:]):s.linha(b,a,c,g,b2)
    def porta(s,mad,x,y,z,f='south',dupla=False):
        n='porta_'+mad if 'porta_'+mad in _CN else mad+'_door'
        for i,h in enumerate(('lower','upper')):
            s.B(f'{n}[half={h},facing={f},hinge={"right" if dupla else "left"}]',x,y+i,z)
            if dupla:s.B(f'{n}[half={h},facing={f},hinge=left]',x+1,y+i,z)
    def bandeira(s,c,f,x,y,z,h=2):s.B(f'estandarte_{c}[facing={f}]',x,y-h+1,z,x,y,z)
    def pendura(s,b,x,y,z,c=0):
        if c:s.B('chain',x,y-c+1,z,x,y,z)
        s.B(b+'[hanging=true]',x,y-c,z)
    def caminho(s,x0,z0,x1,z1,bs):
        for x in range(min(x0,x1),max(x0,x1)+1):
            for z in range(min(z0,z1),max(z0,z1)+1):s.B(s.r_.choice(bs),x,0,z)
NOVAS21=dict(NOVAS);NOVAS={} # as peças das vilas, de lugares21.py
def casa_(nome,r=None):
    def d(f):
        a=PV[nome];o=Casa({},r or a['raio'],nome+'42');f(o);NOVAS[nome]=len(o.ops)//7;assert len(o.baus)==len(a['baus']),nome
        a.update(raio=r or a['raio'],altura=o.h,baus=o.baus,blocos=o.bl,ops=o.ops);return f
    return d
PV=json.load(open(R+'plantas.json'))
FL=('poppy','dandelion','oxeye_daisy','cornflower','azure_bluet')
def flores(o,n,r,rmin,bs=FL):
    for b in bs:o.mancha(b,1,r,n,rmin=rmin)
# ---------- deserto e savana ----------
@casa_('escorpiao')
def _(o):
    o.limpa(9,10);o.mosaico(0,9,[(3,'tijolos_carmim','placa_carmim'),(4,'red_sandstone',None),(7,'red_sand','smooth_red_sandstone'),(9,'smooth_red_sandstone','cut_red_sandstone')])
    def pil(x,z,i):
        if z<-6 and abs(x)<4:return
        h=(5,3,4,2,5,3,4,2)[i];o.P('farao',x,1,z,h);o.J('farao',x,h+1,z);o.B('braseiro',x,h+1,z) if i%2==0 else None
    o.oito(pil,8,8,.5)
    C,D,V='tijolos_carmim','red_terracotta','entalhado_carmim'
    # escorpião de pedra: corpo, cauda, pinças e patas
    o.esfera(C,0,2,1,2.6,1.7,4.2,D,.2);o.esfera(C,0,2,-3,2,1.3,1.8,D,.2)
    for z in(-1,1,3):o.E('carmim','west',-2,3,z);o.E('carmim','east',2,3,z);o.B(V,0,3,z)
    o.curva(C,[(0,2,5),(0,4,7),(0,7,7),(0,9,5),(0,10,2)],b2=D);o.curva(C,[(1,3,6),(1,6,7),(1,8,6)]);o.curva(C,[(-1,3,6),(-1,6,7),(-1,8,6)]);o.esfera(C,0,9,2,1.2,1,1.2);o.B('shroomlight',0,9,1);o.B('pointed_dripstone[vertical_direction=down,thickness=tip]',0,8,1)
    for s in(-1,1):
        o.curva(C,[(s*2,2,-3),(s*4,2,-5),(s*4,2,-6)],b2=D);o.esfera(D,s*4,2,-7,1.2,1,1.2);o.B(C,s*3,2,-9,s*3,2,-8);o.B(C,s*5,2,-9,s*5,2,-8);o.B('shroomlight',s,2,-5)
        for z,k in((-1,1),(1,2),(3,1)):o.B('red_terracotta',s*3,2,z);o.E('carmim','east' if s<0 else 'west',s*4,2,z);o.B('muro_carmim',s*5,1,z)
    for x,z in((-7,3),(6,-4),(-6,-3)):o.B('dead_bush',x,1,z)
    for x,z in((7,2),(-7,-1)):o.B('urna_farao',x,1,z)
    o.baus=[[-3,1,6],[3,1,6]]
@casa_('farao')
def _(o):
    o.B('air',-11,1,-13,11,14,11);o.B('smooth_sandstone',-11,0,-11,11,0,11)
    for k in range(11):
        r=11-k;o.B('tijolos_farao' if k%3==0 else 'smooth_sandstone' if k%3==1 else 'sandstone',-r+1,k+1,-r+1,r-1,k+1,r-1) if r>1 else None;o.beirada('farao',-r,k+1,-r,r,r) if k<9 else None
    o.B('gold_block',-1,10,-1,1,11,1);o.B('gold_block',0,12,0);o.B('entalhado_farao',0,10,-1);o.J('telha_dourada',0,13,0)
    for z in(-1,1):
        for x in(-1,1):o.B('air',x,11,z)
    # salão e corredor
    o.B('air',-5,1,-4,5,5,6);o.B('placa_farao',-5,0,-4,5,0,6);o.B('tijolos_farao',-6,1,-5,6,1,-5);o.B('air',-1,1,-13,1,3,-5);o.B('placa_farao',-1,0,-13,1,0,-5);o.B('lapis_block',0,0,-13,0,0,3)
    for x in(-5,5):
        for z in(-4,0,4):o.P('farao',x,1,z,5)
    for x in(-3,3):o.pendura('lampiao_ouro',x,5,1);o.B('urna_farao',x,1,6)
    o.B('gold_block',-1,1,3,1,1,5);o.J('farao',-1,2,3,1,5);o.B('entalhado_farao',-1,1,2,1,1,2);o.B('entalhado_farao',0,3,6,0,4,6);o.bandeira('azul','north',-2,5,6,3);o.bandeira('azul','north',2,5,6,3)
    # portal com colunas e braseiros
    o.B('tijolos_farao',-3,1,-12,3,4,-10);o.B('air',-1,1,-13,1,3,-9);o.P('farao',-3,1,-13,4);o.P('farao',3,1,-13,4);o.B('entalhado_farao',-3,5,-13,3,5,-13);o.B('tijolos_farao',-3,5,-12,3,5,-11);o.J('farao',-4,6,-14,4,-12);o.B('entalhado_farao',0,5,-13);o.B('gold_block',0,6,-13)
    for x in(-6,6):o.B('placa_farao',x,1,-12);o.B('estatua_lamina[facing=north]',x,2,-12);o.B('braseiro',x*.67 and (x//abs(x))*5,1,-14 if False else -13)
    o.baus=[[-4,1,6],[4,1,6]]
@casa_('caranguejo')
def _(o):
    o.limpa(9,10);o.mosaico(0,9,[(3,'water',None),(4,'dark_prismarine',None),(7,'sand','prismarine_bricks'),(9,'sand','gravel')]);o.disco('prismarine',-1,4);o.B('sea_lantern',0,-1,0)
    # concha gigante aberta com a pérola
    for y in range(0,9):
        for x in range(-7,8):
            d=(x*x*.72+(y)**2*1.0)**.5
            if d<=7.2:
                z=6+int(((7.2-d)*.35));b='white_glazed_terracotta' if 0 else ('pink_concrete' if int(math.degrees(math.atan2(y+.5,x))//18)%2 else 'smooth_quartz');o.B(b,x,1+y,z)
                if d>6.2:o.B('pink_terracotta',x,1+y,z-1)
    for x in range(-6,7):
        for z in range(1,7):
            d=(x*x*.8+(z-6)**2*1.2)**.5
            if d<=5.6:o.B('pink_concrete' if int(math.degrees(math.atan2(6.5-z,x))//18)%2 else 'smooth_quartz',x,1,z)
            elif d<=6.3:o.J('prismarine_brick',x,1,z)
    o.esfera('sea_lantern',0,3,4,1.3,1.3,1.3);o.B('pearlescent_froglight',0,3,3)
    # corais de cerâmica e pedras
    for x,z,h,c in((-7,-3,5,'pink'),(7,-2,6,'orange'),(-5,-6,3,'purple'),(6,-6,4,'magenta'),(8,3,4,'purple'),(-8,3,4,'orange')):
        o.B(c+'_wool',x,1,z,x,h,z);o.B(c+'_wool',x-1,h-1,z,x+1,h-1,z);o.B(c+'_wool',x-1,h,z);o.B(c+'_wool',x+1,h+1 if h>4 else h,z);o.B(c+'_wool',x,h-2,z-1,x,h-1,z-1);o.B('sea_lantern',x,h+1,z)
    for x,z in((-3,-7),(3,-8),(-8,0),(8,0)):o.B('prismarine_wall',x,1,z,x,2,z);o.B('lampiao_cristal',x,3,z)
    for x,z in((-3,-4),(4,-4)):o.B('barrel[facing=up]',x,1,z)
    o.B('dark_prismarine_stairs[facing=south]',-2,0,-4,2,0,-4);o.B('lily_pad',1,1,-1);o.B('lily_pad',-2,1,1);o.baus=[[-3,2,5],[3,2,5]]
@casa_('lobo_gelo')
def _(o):
    o.limpa(9,11);o.disco('snow_block',0,9);o.mosaico(0,5,[(1,'entalhado_glacial',None),(3,'placa_glacial','packed_ice'),(5,'tijolos_glacial','snow_block')],0,1)
    o.domo('packed_ice',7,0,b2='tijolos_glacial',p2=.35,alto=.95,corte=lambda x,y,z:abs(x)<=2 and y<=4 and z<-3,z0=1);o.disco('snow_block',7,2,0,1)
    o.r_.seed(5)
    for x in range(-6,7):
        for z in range(-5,8):
            if x*x+(z-1)**2<=30 and o.r_.random()<.18:o.B('pointed_dripstone[vertical_direction=down,thickness=tip]' if 0 else 'ice',x,6 if x*x+(z-1)**2<9 else 5,z)
    # portal com cabeça de lobo
    o.P('glacial',-3,1,-6,5);o.P('glacial',3,1,-6,5);o.B('tijolos_glacial',-3,6,-6,3,6,-6);o.E('glacial','east',-2,5,-6,alto=False);o.E('glacial','west',-2,5,-6,alto=True);o.E('glacial','east',2,5,-6,alto=True);o.beirada('glacial',-4,7,-7,4,-5)
    o.B('snow_block',-2,7,-6,2,9,-6);o.B('snow_block',-1,7,-8,1,8,-7);o.B('black_concrete',0,8,-9);o.B('snow_block',-1,7,-9,1,7,-9);o.B('sea_lantern',-1,9,-7);o.B('sea_lantern',1,9,-7);o.B('snow_block',-2,10,-6);o.B('snow_block',2,10,-6);o.E('glacial','east',-2,11,-6);o.E('glacial','west',2,11,-6)
    for x,z,h in((-8,-3,5),(8,-3,6),(-8,4,7),(8,5,6),(-5,8,8),(4,9,7),(0,9,9)):o.torto('packed_ice',x,z,1,h,-x*.2,-z*.2,'blue_ice');o.B('blue_ice',x-(1 if x>0 else -1),1,z,x-(1 if x>0 else -1),max(1,h-3),z)
    for x in(-4,4):o.B('braseiro_alma',x,1,-3)
    o.B('white_carpet',-2,1,3,2,1,5);o.B('bone_block[axis=x]',-1,1,1,0,1,1);o.pendura('lampiao_cristal',0,6,1,1);o.baus=[[-2,1,6],[2,1,6]]
@casa_('corvo')
def _(o):
    o.limpa(8,18);o.disco('podzol',0,8);o.mancha('coarse_dirt',0,8,40);o.mancha('soul_soil',0,5,16)
    T='dark_oak_wood'
    o.curva('dark_oak_log',[(0,1,0),(0,5,0),(1,9,0),(1,12,1)],1);o.curva(T,[(1,12,1),(0,15,1),(-1,18,0)])
    for p in([(0,8,0),(-3,10,-1),(-5,13,-2),(-7,14,-1)],[(1,10,0),(4,12,2),(6,15,3)],[(1,9,0),(2,11,-4),(3,13,-6),(5,14,-7)],[(1,12,1),(-1,14,4),(-3,15,6)],[(-5,13,-2),(-6,15,-4)],[(4,12,2),(6,12,0),(8,13,-1)]):o.curva(T,p)
    for x,z,a,b in((-3,-2,-6,-3),(3,-1,6,-4),(-2,3,-5,6),(3,3,5,6),(0,-3,1,-7)):o.curva(T,[(x*.5,3,z*.5),(x,2,z),(a,1,b)])
    def ninho(x,y,z):
        o.B('hay_block',x-1,y,z-1,x+1,y,z+1);o.beirada('dark_oak',x-2,y,z-2,x+2,z+2,fora=False);o.B('air',x,y+1,z);o.B('black_wool',x,y+1,z);o.B('coal_block',x,y+2,z);o.B('dead_bush',x+1,y+1,z+1) if 0 else None
    ninho(-7,14,-1);ninho(6,15,3);ninho(4,14,-7)
    for x,y,z,c in((-5,12,-2,2),(3,11,2,3),(3,12,-6,3),(-2,14,5,4),(7,11,-1,2)):o.pendura('lampiao_rubro',x,y,z,c)
    for x,z,h in((-6,3,2),(6,-2,3),(-4,-6,2),(5,5,1),(0,7,2)):o.B('muro_umbra',x,1,z,x,h,z);o.J('umbra',x,h+1,z)
    for x,z in((-3,-5),(3,-4),(-6,0)):o.B('wither_rose',x,1,z)
    o.B('estatua_sombria[facing=north]',0,1,-5);o.baus=[[-2,1,-3],[3,1,1]]
@casa_('planta')
def _(o):
    o.limpa(9,14);o.disco('moss_block',0,9);o.mancha('rooted_dirt',0,8,30);o.mancha('mud',0,6,20)
    # flor carnívora: caule torcido, boca aberta e pétalas em volta
    o.curva('mangrove_roots' if 0 else 'green_concrete',[(0,1,3),(1,3,3),(1,5,1),(0,7,0)],1,'lime_terracotta')
    for i in range(10):
        g=i*math.pi/5;dx,dz=math.cos(g),math.sin(g);c=('magenta_concrete','pink_concrete')[i%2]
        o.curva(c,[(dx*2,8,dz*2),(dx*4,10,dz*4),(dx*6,10 if i%2 else 11,dz*6),(dx*7,8 if i%2 else 9,dz*7)]);o.curva(c,[(dx*2.6-dz*.8,9,dz*2.6+dx*.8),(dx*5-dz*.9,10,dz*5+dx*.9)])
    o.esfera('nether_wart_block',0,8,0,3.2,1.6,3.2,'red_concrete',.2);o.disco('red_concrete',9,3);o.disco('nether_wart_block',9,2);o.disco('shroomlight',9,1);o.B('air',0,10,0,0,11,0)
    o.oito(lambda x,z,i:(o.B('quartz_block',x,10,z),o.B('end_rod[facing=up]',x,11,z)),3,8)
    for p in([(1,3,2),(5,4,0),(8,2,-2)],[(-1,3,2),(-5,5,1),(-8,3,-1)],[(0,2,3),(3,4,6),(5,2,8)],[(0,2,3),(-4,4,6),(-6,2,7)]):
        o.curva('lime_concrete',p);q=p[-1];o.esfera('green_concrete',q[0],q[1],q[2],1.6,.6,1.6)
    for x,z,h in((-6,-5,4),(6,-6,5),(7,4,3),(-7,3,4)):o.B('mossy_stone_brick_wall',x,1,z,x,h-1,z);o.B('entalhado_jade',x,h,z);o.B('verdant_froglight',x,h+1,z)
    o.caminho(-1,-9,1,-3,['tijolos_jade','moss_block','placa_jade']);o.mancha('flowering_azalea',1,8,5,rmin=6);o.mancha('fern',1,8,14,rmin=4);o.mancha('short_grass',1,8,16,rmin=4);o.mancha('spore_blossom',1,1,0);o.baus=[[3,1,-3],[-3,1,-3]]
@casa_('samurai')
def _(o):
    o.limpa(10,17);o.disco('gravel',0,10);o.mancha('moss_block',0,10,18,rmin=7);o.caminho(-1,-10,1,-5,['placa_carmim','tijolos_carmim'])
    # plataforma e dois andares
    o.B('tijolos_carmim',-7,1,-4,7,1,7);o.beirada('carmim',-8,1,-5,8,8);o.B('placa_carmim',-6,1,-3,6,1,6);o.E('carmim','south',-1,1,-5,1,-5)
    def andar(y,x0,x1,z0,z1,h):
        o.B('white_concrete',x0,y,z0,x1,y+h-1,z1);o.B('air',x0+1,y,z0+1,x1-1,y+h-1,z1-1);o.B('stripped_dark_oak_log[axis=x]',x0,y+h-1,z0,x1,y+h-1,z0);o.B('stripped_dark_oak_log[axis=x]',x0,y+h-1,z1,x1,y+h-1,z1);o.B('stripped_dark_oak_log[axis=z]',x0,y+h-1,z0,x0,y+h-1,z1);o.B('stripped_dark_oak_log[axis=z]',x1,y+h-1,z0,x1,y+h-1,z1)
        for x in(x0,x1):
            for z in(z0,z1):o.B('stripped_mangrove_log',x,y,z,x,y+h-1,z)
        for x in range(x0+2,x1-1,2):
            for z in(z0,z1):
                if not(z==z0 and abs(x)<2 and y<4):o.B('vitral_rubro',x,y+1,z)
        for z in range(z0+2,z1-1,2):
            for x in(x0,x1):o.B('vitral_rubro',x,y+1,z)
    andar(2,-5,5,-2,5,4);o.pagode('telha_escura',-8,8,-5,8,5,3,'carmim');o.B('dark_oak_planks',-5,7,-2,5,7,5)
    andar(8,-3,3,0,3,3);o.pagode('telha_escura',-6,6,-3,6,10,4,'carmim');o.B('telhas_escura',-2,14,1,2,14,2);o.J('telha_escura',-3,15,1,3,2);o.B('gold_block',-3,15,1);o.B('gold_block',3,15,1);o.B('gold_block',-3,15,2);o.B('gold_block',3,15,2)
    o.B('air',-1,2,-2,1,4,-2);o.B('stripped_mangrove_log',-2,2,-2,-2,5,-2);o.B('stripped_mangrove_log',2,2,-2,2,5,-2);o.porta('mangrove',0,2,-2);o.B('white_concrete',-1,2,-2,-1,4,-2);o.B('white_concrete',1,2,-2,1,4,-2);o.B('white_concrete',0,4,-2);o.B('dark_oak_planks',-4,1,-1,4,1,4);o.B('red_carpet',-1,2,-1,1,2,3)
    o.B('entalhado_carmim',0,2,4);o.B('estatua_lamina[facing=north]',0,3,4);o.bandeira('rubro','north',-2,5,4,3);o.bandeira('rubro','north',2,5,4,3);o.pendura('lampiao_rubro',-3,5,1);o.pendura('lampiao_rubro',3,5,1);o.pendura('lampiao_rubro',0,9,1)
    for x in(-7,7):o.pendura('lampiao_rubro',x,4,-4)
    # torii
    for x in(-4,4):o.B('stripped_mangrove_log',x,1,-9,x,6,-9);o.B('tijolos_umbra',x,1,-9)
    o.B('stripped_mangrove_log[axis=x]',-5,5,-9,5,5,-9);o.B('tijolos_carmim',-6,7,-9,6,7,-9);o.J('telha_escura',-7,8,-9,7,-9);o.E('telha_escura','west',-7,7,-9,alto=True);o.E('telha_escura','east',7,7,-9,alto=True);o.B('entalhado_carmim',0,6,-9)
    o.arvore(8,-3,4,'cherry_log','cherry_leaves',3);o.arvore(-8,-2,3,'cherry_log','cherry_leaves',2);o.mancha('pink_petals[flower_amount=4]',1,9,14,rmin=8)
    for x in(-3,3):o.B('muro_carmim',x,1,-7);o.B('lampiao_ouro',x,2,-7)
    o.baus=[[-4,2,4],[4,2,4]]
@casa_('necromante')
def _(o):
    o.limpa(10,15);o.disco('podzol',0,10);o.mancha('coarse_dirt',0,10,40);o.mancha('soul_soil',0,9,20);o.caminho(-1,-10,1,-3,['tijolos_umbra','placa_umbra','cobbled_deepslate'])
    # mausoléu gótico
    o.B('placa_umbra',-5,0,-3,5,0,7);o.B('tijolos_umbra',-5,1,-3,5,5,7);o.B('air',-4,1,-2,4,5,6);o.telhado('telha_escura',-5,5,-3,7,6,'z',1,'tijolos_umbra')
    for x in(-5,5):
        for z in(-3,2,7):o.P('umbra',x,1,z,5);s=1 if x>0 else -1;o.B('tijolos_umbra',x+s,1,z,x+s,2,z);o.E('umbra','west' if s>0 else 'east',x+s,3,z)
    for z in(0,5):
        for x in(-5,5):o.B('vitral_roxo',x,2,z,x,4,z)
    o.B('vitral_roxo',-1,3,7,1,5,7);o.B('vitral_roxo',0,7,-3,0,8,-3);o.B('entalhado_umbra',0,9,-3);o.B('vitral_roxo',0,6,7,0,8,7)
    o.P('umbra',-3,1,-5,4);o.P('umbra',3,1,-5,4);o.B('tijolos_umbra',-3,5,-5,3,5,-4);o.telhado('telha_escura',-3,3,-5,-4,6,'z',1,'tijolos_umbra');o.B('entalhado_umbra',0,6,-5);o.porta('dark_oak',-0,1,-3);o.B('iron_bars',-1,1,-3,-1,3,-3);o.B('iron_bars',1,1,-3,1,3,-3);o.B('entalhado_umbra',0,3,-3)
    o.B('entalhado_umbra',-1,1,4,1,1,5);o.J('umbra',-1,2,4,1,5);o.B('skeleton_skull[rotation=8]',0,2,4);o.B('estatua_sombria[facing=north]',0,3,6) if 0 else None;o.B('estatua_sombria[facing=north]',0,1,6)
    for x in(-3,3):o.B('braseiro_alma',x,1,2);o.bandeira('roxo','west' if x>0 else 'east',4 if x>0 else -4,4,3,3)
    o.pendura('lampiao_cristal',0,8,2,2)
    # cemitério
    for x,z in((-8,-4),(-8,-1),(-8,2),(8,-5),(8,-2),(8,1),(-5,-7),(5,-7)):o.B('coarse_dirt',x,0,z-2,x,0,z-1);o.E('umbra','south',x,1,z);o.B('muro_umbra',x,2,z) if (x+z)%2 else o.J('umbra',x,2,z);o.B('wither_rose',x,1,z-1) if z%2 else None
    for g in range(28):
        a=math.pi*2*g/28;x,z=round(math.cos(a)*10),round(math.sin(a)*10)
        if abs(x)>1 or z>0:o.B('iron_bars',x,1,z,x,2,z);o.B('muro_umbra',x,1,z,x,2,z) if g%4==0 else None;o.B('soul_lantern',x,3,z) if g%4==0 else None
    o.curva('dark_oak_wood',[(-7,1,6),(-7,4,6),(-6,7,7)]);o.curva('dark_oak_wood',[(-7,4,6),(-9,6,5)]);o.curva('dark_oak_wood',[(-6,6,7),(-4,8,8)]);o.B('entalhado_umbra',0,10,-5) if 0 else None;o.baus=[[-3,1,6],[3,1,6]]
@casa_('gargula')
def _(o):
    o.limpa(8,22);o.disco('cobbled_deepslate',0,8);o.mancha('tuff',0,8,24);o.caminho(-1,-8,1,-4,['tijolos_aco','deepslate_tiles'])
    W='deepslate_bricks'
    o.B(W,-4,0,-4,4,16,4);
    for y0,y1 in((1,5),(7,10),(12,16)):o.B('air',-3,y0,-3,3,y1,3)
    for y in(6,11):o.B('dark_oak_planks',-3,y,-3,3,y,3)
    # contrafortes e faixas
    for x in(-5,5):
        for z in(-5,5):o.B('tijolos_aco',x,1,z,x,9,z);o.E('aco',o.dentro(0,z),x,10,z);a_=x-(1 if x>0 else -1);b_=z-(1 if z>0 else -1);o.B('tijolos_aco',a_,1,z,a_,7,z);o.E('aco',o.dentro(0,z),a_,8,z);o.B('tijolos_aco',x,1,b_,x,7,b_);o.E('aco',o.dentro(x,0),x,8,b_);o.P('aco',x-(1 if x>0 else -1),1,z-(1 if z>0 else -1),17)
    for z in(-1,1):o.B('tijolos_aco',-5,1,z*3,-5,6,z*3);o.B('tijolos_aco',5,1,z*3,5,6,z*3);o.E('aco','east',-5,7,z*3);o.E('aco','west',5,7,z*3)
    for y in(6,11):o.B('placa_aco',-4,y,-4,4,y,-4);o.B('placa_aco',-4,y,4,4,y,4);o.B('placa_aco',-4,y,-4,-4,y,4);o.B('placa_aco',4,y,-4,4,y,4)
    for y in(8,13):
        for a in(-1,1):o.B('vitral_azul',a*4,y,-0,a*4,y+1,0);o.B('vitral_azul',0,y,a*4,0,y+1,a*4)
    # coroa com ameias, gárgulas e agulha
    o.beirada('aco',-5,17,-5,5,5,alto=True,fora=False);o.B('tijolos_aco',-5,18,-5,5,18,5);o.B('air',-4,18,-4,4,18,4);o.B('placa_aco',-4,17,-4,4,17,4)
    for k in range(-5,6,2):
        for a in(-5,5):o.B('muro_aco',k,19,a);o.B('muro_aco',a,19,k)
    o.quatro(lambda x,z:(o.B('entalhado_aco',x,19,z),o.B(f'estatua_sombria[facing={"north" if z<0 else "south"}]',x,20,z)),5,5);o.pagode('telha_azul',-3,3,-3,3,18,4);o.B('telhas_azul',0,21,0);o.B('lightning_rod',0,22,0)
    o.B('air',-1,1,-4,1,3,-4);o.E('aco','east',-1,3,-4,alto=True) if 0 else None;o.porta('dark_oak',0,1,-4);o.B('tijolos_aco',-1,1,-4,-1,3,-4);o.B('tijolos_aco',1,1,-4,1,3,-4);o.B('entalhado_aco',0,3,-4);o.B('entalhado_aco',0,5,-4);o.B('braseiro',-3,1,-6);o.B('braseiro',3,1,-6);o.bandeira('azul','north',-2,5,-5,3);o.bandeira('azul','north',2,5,-5,3)
    o.B('ladder[facing=west]',3,1,0,3,16,0);o.B('air',2,6,0);o.B('air',2,11,0);o.pendura('lampiao_cristal',0,5,0);o.pendura('lampiao_cristal',0,10,0);o.pendura('lampiao_cristal',0,16,0,2)
    o.B('bookshelf',-3,7,-2,-3,8,2);o.B('entalhado_aco',-2,1,3);o.B('bone_block',2,1,3);o.B('cobweb',-3,16,-3);o.B('cobweb',3,5,3);o.baus=[[-1,12,2],[1,12,2]]
@casa_('ent')
def _(o):
    o.limpa(10,20);o.disco('grass_block',0,10);o.mancha('moss_block',0,10,50);o.mancha('podzol',0,9,18);o.caminho(-1,-10,1,-4,['moss_block','dirt_path','rooted_dirt'])
    W='oak_wood'
    for y,r in((1,4),(2,4),(3,3),(4,3),(5,3),(6,3),(7,3),(8,2),(9,2),(10,2),(11,2)):o.disco(W,y,r,0,1);o.disco('air',y,r-1,0,1) if y<6 else None
    for a,b in(((-3,2,-1),(-7,1,-4)),((3,2,-1),(7,1,-5)),((-3,2,3),(-8,1,5)),((3,2,3),(8,1,4)),((0,2,4),(1,1,9)),((-4,2,1),(-9,1,0))):o.linha(W,a,b);o.linha(W,(a[0],a[1]+1,a[2]),((a[0]+b[0])/2,2,(a[2]+b[2])/2))
    for p in([(1,9,1),(5,11,0),(7,13,-2)],[(-1,9,1),(-5,12,2),(-7,13,4)],[(0,10,2),(2,12,6)],[(0,10,0),(-3,12,-4)],[(0,11,1),(0,14,1)]):o.curva(W,p)
    for x,y,z,a,h,c in((0,15,1,5.6,3,5.6),(6,14,-2,3.6,2.3,3.6),(-6,14,3,3.8,2.4,3.8),(2,13,6,3.2,2.2,3.2),(-3,13,-5,3.4,2.2,3.4)):o.esfera('oak_leaves',x,y,z,a,h,c,'flowering_azalea_leaves',.12,lambda i,j,k:j>-1.4 or o.r_.random()<.5)
    # rosto e casa no tronco
    o.B('air',-1,1,-3,1,3,-1);o.porta('oak',0,1,-2);o.B(W,-1,1,-2,-1,3,-2);o.B(W,1,1,-2,1,3,-2);o.B(W,0,3,-2);o.B('shroomlight',-1,6,-2);o.B('shroomlight',1,6,-2);o.B(W,-2,7,-2,-1,7,-2);o.B(W,1,7,-2,2,7,-2);o.B('stripped_oak_log',0,5,-2);o.J('oak',-1,4,-3,1,-3)
    o.B('oak_planks',-2,0,-1,2,0,3);o.B('verdant_froglight',0,0,1);o.B('bookshelf',-2,1,2,-2,2,2);o.B('green_carpet',-1,1,0,1,1,2);o.pendura('lampiao_ouro',0,5,1)
    for x,y,z,c in((6,12,-2,3),(-6,12,3,4),(2,11,6,2),(-3,11,-5,3),(4,12,2,2)):o.pendura('lampiao_ouro',x,y,z,c)
    o.oito(lambda x,z,i:(o.B('mushroom_stem',x,1,z),o.J('oak',x,1,z)) if 0 else o.B('red_mushroom' if i%2 else 'brown_mushroom',x,1,z),9,14);o.mancha('fern',1,9,12,rmin=6);flores(o,5,9,6);o.baus=[[2,1,2],[-1,1,3]]
@casa_('medusa')
def _(o):
    o.limpa(9,14);o.mosaico(0,9,[(2,'water',None),(3,'placa_marmore',None),(6,'placa_marmore','tijolos_jade'),(9,'tijolos_marmore','smooth_quartz')]);o.disco('prismarine',-1,3);o.B('sea_lantern',0,-1,0)
    o.aro('marmore',1,9);o.disco('placa_marmore',1,8);o.mosaico(1,8,[(2,'water',None),(3,'gold_block' if 0 else 'entalhado_marmore','placa_marmore'),(5,'placa_marmore','tijolos_jade'),(8,'tijolos_marmore','placa_marmore')]);o.B('marmore' if 0 else 'placa_marmore',-1,1,-9,1,1,-9);o.E('marmore','south',-1,1,-9,1,-9)
    def col(x,z,i):
        if i==9:o.P('marmore',x,2,z,3);o.J('marmore',x,5,z);return
        o.P('marmore',x,2,z,7)
    o.oito(col,7,12,.5);o.anel('tijolos_marmore',9,7);o.anel('entalhado_jade',9,6);o.aro('marmore',9,8,alto=True,fora=False);o.aro('telha_verde',10,7);o.anel('telhas_verde',10,6);o.aro('telha_verde',11,6);o.anel('telhas_verde',11,5);o.aro('telha_verde',12,5);o.anel('telhas_verde',12,4);o.aro('telha_dourada',13,4);o.disco('telhas_dourada',13,3);o.aro('telha_dourada',14,2);o.B('telhas_dourada',0,14,0);o.B('lampiao_ouro',0,15,0)
    # estátua no lago: cauda enrolada, tronco e serpentes
    o.anel('tijolos_jade',2,1);o.B('tijolos_jade',0,1,0,0,3,0);o.B('smooth_quartz',0,4,0,0,6,0);o.B('smooth_quartz',-1,5,0,1,5,0);o.E('marmore','east',-2,5,0,alto=True);o.E('marmore','west',2,5,0,alto=True);o.B('entalhado_jade',0,7,0);o.oito(lambda x,z,i:o.B('emerald_block' if i%2 else 'tijolos_jade',x,8,z),1,8);o.B('muro_jade',-1,9,-1);o.B('muro_jade',1,9,-1);o.B('muro_jade',0,9,1);o.B('sea_lantern',0,8,0)
    for x,z in((-5,-2),(5,-1),(3,4)):o.B('smooth_quartz',x,2,z);o.B('smooth_quartz',x,3,z);o.B('andesite_wall',x,4,z)
    for x,z in((-4,3),(4,-4)):o.B('urna_jade',x,2,z)
    o.oito(lambda x,z,i:o.B('braseiro',x,2,z),5,4,.5);o.baus=[[-2,2,5],[2,2,5]]
# ---------- cavernas ----------
def caverna(o,r,h,parede,b2,chao,teto=None):
    """salão escavado na rocha, com casca por dentro"""
    for y in range(0,h+1):
        q=round(r*(1-(max(0,y-1)/(h+1))**2.4)**.5)
        o.cilindro(parede,q+1,y,y,b2=b2,p=.3,oco=False) if y else None;o.disco('air',y,q) if y else o.disco(chao,0,q+1)
    o.disco(teto or parede,h+1,max(2,round(r*.55)))
    for dx,dz in((0,-1),(1,0),(-1,0)): # galerias que saem do salão
        for t in range(r-1,r+6):
            x,z=dx*t,dz*t;a,b=(1,0) if dz else (0,1)
            o.B('air',x-a,1,z-b,x+a,3,z+b);o.B(chao,x-a,0,z-b,x+a,0,z+b)
@casa_('viuva')
def _(o):
    caverna(o,8,8,'cobbled_deepslate','sculk' if 0 else 'tijolos_umbra','deepslate_tiles');o.mosaico(0,6,[(2,'entalhado_umbra','placa_umbra'),(4,'tijolos_umbra','deepslate_tiles'),(6,'deepslate_tiles','cobbled_deepslate')])
    def col(x,z,i):
        o.P('umbra',x,1,z,6);o.B('tijolos_umbra',x,7,z);f=o.dentro(x,z);a,b=(-1 if x>0 else 1,0) if f in('west','east') else (0,-1 if z>0 else 1);o.E('umbra',OP[f],x+a,7,z+b,alto=True);o.B('braseiro_alma' if i%2 else 'cobweb',x+a*(-0),1 if 0 else 1,z) if 0 else None
    o.oito(col,6,8,.5)
    # teia que cobre o teto e casulos pendurados
    for i in range(8):
        g=math.pi/4*i
        for t in range(1,8):o.B('cobweb',round(math.cos(g)*t),8-(t//4),round(math.sin(g)*t))
    for q in(2,4):o.anel('cobweb',8 if q==2 else 7,q)
    for x,z,c in((-3,2,2),(3,1,3),(-1,-4,2),(2,4,2)):o.B('chain',x,9-c,z,x,8,z);o.B('white_wool',x,7-c,z,x,8-c,z);o.B('cobweb',x,6-c,z)
    # ninho de ovos no altar
    o.disco('placa_umbra',1,2,0,3);o.aro('umbra',1,3,0,3);o.esfera('black_concrete',0,3,3,1.6,1.4,1.6,'purple_concrete',.3)
    for x,z in((-1,2),(1,2),(0,4),(-1,4),(1,4)):o.B('shroomlight' if x==0 else 'white_wool',x,2,z)
    for x,z in((-6,0),(6,0),(0,-6)):o.B('braseiro_alma',x,1,z)
    o.mancha('cobweb',1,7,9,rmin=5);o.B('estatua_sombria[facing=north]',-3,1,-3);o.B('estatua_sombria[facing=north]',3,1,-3);o.baus=[[-3,1,5],[3,1,5]]
@casa_('golem_cristal')
def _(o):
    caverna(o,8,9,'calcite','amethyst_block','smooth_basalt');o.mosaico(0,8,[(2,'entalhado_aco',None),(4,'placa_aco','amethyst_block'),(6,'tijolos_aco','calcite'),(8,'smooth_basalt','calcite')])
    for x,z,h,a,b in((-6,-3,6,.5,.3),(6,-4,5,-.5,.3),(-6,4,7,.4,-.3),(6,4,6,-.4,-.3),(0,7,7,0,-.5),(-3,-7,4,.2,.5),(4,-7,4,-.2,.4)):
        for i in range(h):
            q=1 if i<h*.5 else 0
            for u in range(-q,q+1):
                for v in range(-q,q+1):
                    if abs(u)+abs(v)<=1:o.B('cristal_partido' if (u or v) else 'amethyst_block',round(x+a*i)+u,1+i,round(z+b*i)+v)
    # trono do golem com engrenagens de pedra
    o.B('tijolos_aco',-2,1,4,2,2,6);o.E('aco','south',-2,1,3,2,3);o.B('tijolos_aco',-2,3,6,2,6,6);o.B('entalhado_aco',0,4,6);o.B('entalhado_aco',0,6,6);o.B('lampiao_cristal',-2,7,6);o.B('lampiao_cristal',2,7,6);o.E('aco','south',-1,3,5,1,5);o.P('aco',-3,1,5,5);o.P('aco',3,1,5,5)
    for x in(-3,3):o.B('estatua_lamina[facing=north]',x,1,0);o.bandeira('azul','north',x//3*2,6,5,3)
    for x,y,z,c in((-3,9,-2,2),(3,9,-2,2),(0,9,1,3)):o.pendura('lampiao_cristal',x,y,z,c)
    for x,z in((-5,0),(5,1),(-2,-5),(2,-6)):o.B('amethyst_cluster[facing=up]',x,1,z)
    o.baus=[[-1,3,4],[1,3,4]]
@casa_('basilisco')
def _(o):
    caverna(o,9,8,'mossy_cobblestone','tijolos_jade','moss_block');o.mosaico(0,9,[(2,'entalhado_jade',None),(4,'tijolos_jade','placa_jade'),(5,'water',None),(8,'tijolos_jade','moss_block'),(9,'moss_block','mossy_cobblestone')]);o.anel('prismarine',-1,5,2)
    for x,z in((0,-5),(0,5),(5,0),(-5,0)):o.B('placa_jade',x-(z!=0),0,z-(x!=0),x+(z!=0),0,z+(x!=0))
    def col(x,z,i):
        h=(7,7,4,7,7,3,7,7)[i];o.P('jade',x,1,z,h);o.B('tijolos_jade',x,h+1,z) if h==7 else o.B('muro_jade',x,h+1,z)
    o.oito(col,7,8,.5)
    # serpente de pedra que sai da água e olha para a entrada
    S,D='tijolos_jade','emerald_block'
    pts=[(4,1,4),(6,1,1),(5,1,-3),(2,1,-5)];o.curva('green_concrete',[(3,0,3),(5,1,2),(5,1,-2),(3,1,-4),(-1,1,-4),(-4,1,-2),(-4,1,2),(-2,2,3),(0,3,3),(0,5,2),(0,6,0)],0,'lime_terracotta');o.curva('green_terracotta',[(-1,2,4),(1,3,4),(1,5,3),(1,6,1)]);o.curva('green_terracotta',[(-1,3,3),(-1,5,2),(-1,6,0)])
    o.esfera('green_concrete',0,7,-1,2,1.2,2.2,'lime_terracotta',.2);o.B('air',-1,6,-3,1,6,-2);o.B('green_concrete',-1,5,-3,1,5,-2);o.B('shroomlight',-1,7,-3);o.B('shroomlight',1,7,-3);o.B('quartz_block' if 0 else 'end_rod[facing=down]',-1,6,-3);o.B('end_rod[facing=down]',1,6,-3);o.B('red_wool',0,6,-3,0,6,-3)
    for x,z in((-7,-1),(7,1)):o.B('urna_jade',x,1,z)
    for x,z in((-6,-4),(6,-4),(0,8)):o.B('braseiro',x,1,z)
    for x,y,z in((-4,8,4),(4,8,4),(3,8,-3)):o.pendura('lampiao_ouro',x,y,z,2)
    o.mancha('fern',1,8,8,rmin=6);o.mancha('moss_carpet',1,8,10,rmin=6);o.baus=[[-3,1,7],[3,1,7]]
@casa_('mimico')
def _(o):
    o.B('tijolos_aco',-6,0,-6,6,6,6);o.B('air',-5,1,-5,5,5,5);o.B('placa_aco',-5,0,-5,5,0,5)
    for x in range(-5,6):
        for z in range(-5,6):
            if (x+z)%2==0:o.B('polished_deepslate',x,0,z)
    o.B('gold_block',0,0,-5,0,0,5);o.B('red_carpet',-1,1,-5,1,1,2);o.quatro(lambda x,z:o.P('aco',x,1,z,5),4,4);o.quatro(lambda x,z:o.P('aco',x,1,z,5),4,0) if 0 else None
    o.beirada('aco',-5,5,-5,5,5,alto=True,fora=True)
    for z in(-3,0,3):o.B('bookshelf',-5,1,z-1,-5,3,z-1) if 0 else None
    for s in(-1,1):
        o.B('barrel[facing=up]',s*5,1,-3,s*5,1,3);o.B('barrel[facing=up]',s*5,2,-1,s*5,2,1);o.B('gold_block',s*3,1,2);o.B('gold_block',s*2,1,4,s*3,1,4);o.B('raw_gold_block',s*3,2,4);o.B('gold_block',s*4,1,2);o.bandeira('rubro','west' if s>0 else 'east',s*5,4,2,2);o.bandeira('rubro','west' if s>0 else 'east',s*5,4,-2,2);o.B('light_weighted_pressure_plate',s*3,2,2)
    o.B('placa_aco',-1,1,3,1,1,5);o.E('aco','south',-1,1,2,1,2);o.B('estatua_lamina[facing=north]',0,2,5);o.B('entalhado_aco',0,4,6);o.B('entalhado_aco',-3,3,6);o.B('entalhado_aco',3,3,6);o.B('diamond_block',0,1,4)
    for x,z in((-2,-2),(2,-2),(0,2)):o.pendura('lampiao_ouro',x,5,z,1)
    o.B('air',-1,1,-7,1,3,-6);o.P('aco',-2,1,-7,4);o.P('aco',2,1,-7,4);o.E('aco','south',-2,5,-7,2,-7);o.baus=[[-1,2,4],[1,2,4]]
@casa_('cripta')
def _(o):
    o.B('tijolos_umbra',-7,0,-7,7,6,7);o.B('air',-6,1,-6,6,5,6);o.B('placa_umbra',-6,0,-6,6,0,6);o.B('tijolos_carmim',-1,0,-6,1,0,6);o.B('entalhado_umbra',0,0,0)
    for x in(-3,3):
        for z in(-5,-2,2,5):o.P('umbra',x,1,z,5)
        o.E('umbra','west' if x>0 else 'east',x,5,-4,x,-3,alto=True)
    for z in(-5,-2,2,5):o.E('umbra','west',-2,5,z,alto=True);o.E('umbra','east',2,5,z,alto=True);o.E('umbra','east',-4,5,z,alto=True);o.E('umbra','west',4,5,z,alto=True)
    for s in(-1,1):
        for z in(-4,0,4):
            o.B('air',s*7,1,z-1,s*7,3,z+1);o.B('tijolos_umbra',s*8,0,z-1,s*8,4,z+1);o.B('entalhado_umbra',s*6,1,z);o.J('umbra',s*6,2,z-1,s*6,z+1);o.B('placa_umbra',s*6,1,z-1);o.B('placa_umbra',s*6,1,z+1);o.B('skeleton_skull[rotation=4]' if s>0 else 'skeleton_skull[rotation=12]',s*7,1,z);o.B('candle[candles=3,lit=true]',s*7,1,z-1)
    o.B('placa_umbra',-2,1,4,2,1,6);o.E('umbra','south',-2,1,3,2,3);o.B('entalhado_umbra',-1,2,5,1,2,5);o.B('estatua_sombria[facing=north]',0,3,5);o.B('vitral_roxo',-1,2,7,1,5,7);o.B('crying_obsidian',-1,1,8,1,6,8) if 0 else None
    o.B('braseiro_alma',-2,2,4);o.B('braseiro_alma',2,2,4);o.bandeira('roxo','north',-2,5,6,3);o.bandeira('roxo','north',2,5,6,3)
    for z in(-4,0):o.pendura('lampiao_rubro',0,5,z,1)
    o.B('air',-1,1,-9,1,3,-7);o.B('cobweb',-6,5,-6);o.B('cobweb',6,5,6);o.B('cobweb',6,5,-3);o.baus=[[-1,2,6],[1,2,6]]
@casa_('mina')
def _(o):
    caverna(o,7,7,'stone','andesite','gravel');o.disco('cobblestone',0,5);o.caminho(-1,-8,1,8,['gravel','coarse_dirt','cobblestone'])
    for z in(-6,-2,2,6):
        for s in(-1,1):o.B('stripped_spruce_log',s*4,1,z,s*4,5,z);o.E('spruce','east' if s>0 else 'west',s*3,5,z,alto=True)
        o.B('spruce_log[axis=x]',-5,6,z,5,6,z);o.pendura('lampiao_ouro',0,5,z,0)
    o.B('stripped_spruce_log[axis=z]',-4,6,-6,-4,6,6);o.B('stripped_spruce_log[axis=z]',4,6,-6,4,6,6);o.B('rail[shape=north_south]',0,1,-7,0,1,7)
    r=o.r_
    for x,y,z,b in((-6,2,3,'minerio_azuranio'),(-6,1,-2,'minerio_verdanio'),(6,3,1,'minerio_cinzanio'),(5,1,-5,'minerio_azuranio'),(-5,3,5,'iron_ore'),(6,1,4,'gold_ore'),(-6,3,0,'coal_ore')):
        for _ in range(4):o.B(f'{M}:{b}' if b.startswith('minerio') else b,x+(r.randrange(2) if x<0 else -r.randrange(2)),y+r.randrange(2),z+r.randrange(2))
    # oficina e guincho
    o.B('spruce_planks',2,1,3,3,1,4) if 0 else None;o.B('barrel[facing=up]',3,1,5);o.B('barrel[facing=up]',3,2,5);o.B('barrel[facing=up]',2,1,5);o.B('smithing_table',-3,1,4);o.B('blast_furnace[facing=east,lit=true]',-3,1,2);o.B('cobblestone_wall',-3,2,2,-3,3,2);o.B('spruce_fence',3,1,0,3,3,0);o.B('chain[axis=x]',2,3,0) if 0 else None;o.J('spruce',1,3,0,3,0);o.pendura('lampiao_cristal',2,2,0,0)
    for x,z,h in((-3,-4,2),(3,-4,1),(4,0,1)):o.B('cobblestone',x,1,z,x,h,z);o.J('cobblestone',x,h+1,z)
    o.baus=[[-3,1,5],[3,1,3]]
# ---------- Nether ----------
@casa_('cao_infernal')
def _(o):
    o.limpa(9,10);o.mosaico(0,9,[(2,'entalhado_fornalha',None),(4,'placa_fornalha','magma_block'),(5,'lava',None),(7,'tijolos_fornalha','blackstone'),(9,'blackstone','gilded_blackstone')])
    for x,z in((0,-5),(5,0),(-5,0),(0,5)):o.B('placa_fornalha',x-(z!=0),0,z-(x!=0),x+(z!=0),0,z+(x!=0))
    # canil: muralha em ferradura com três cabeças de cão
    for x in range(-8,9):
        for z in range(-2,9):
            d=(x*x+z*z)**.5
            if 6.6<d<=8.4:h=4+(z>4);o.B('tijolos_fornalha',x,1,z,x,h,z);o.B('muro_fornalha',x,h+1,z) if (x+z)%2 and d>7.5 else None
    for x in(-6,0,6):
        z=7 if x==0 else 4;y=6 if x==0 else 5
        o.B('tijolos_fornalha',x-1,y,z-1,x+1,y+2,z+1);o.B('placa_fornalha',x-1,y,z-3,x+1,y+0,z-2);o.B('shroomlight',x-1,y+1,z-2) ;o.B('shroomlight',x+1,y+1,z-2);o.B('placa_fornalha',x,y+1,z-2);o.E('fornalha','south',x,y+1,z-3);o.B('quartz_block',x-1,y-1,z-3) if 0 else None;o.E('fornalha','north',x-1,y+3,z);o.E('fornalha','north',x+1,y+3,z);o.B('magma_block',x,y-1,z-1);o.B('chain',x,y-3,z-2,x,y-1,z-2)
    o.P('fornalha',-4,1,-7,6);o.P('fornalha',4,1,-7,6);o.B('tijolos_fornalha',-5,7,-7,5,7,-7);o.E('fornalha','east',-6,7,-7);o.E('fornalha','west',6,7,-7);o.B('entalhado_fornalha',0,7,-7);o.J('fornalha',-4,8,-7,4,-7);o.B('braseiro',-4,8,-7);o.B('braseiro',4,8,-7);o.pendura('lampiao_rubro',-2,6,-7,1);o.pendura('lampiao_rubro',2,6,-7,1)
    for x,z in((-3,3),(3,3)):o.B('bone_block',x,1,z);o.B('bone_block[axis=x]',x-1,1,z)
    for x,z in((-6,-3),(6,-3)):o.B('braseiro',x,1,z)
    o.baus=[[-2,1,6],[2,1,6]]
@casa_('fenix')
def _(o):
    o.limpa(8,17);o.mosaico(0,8,[(4,'blackstone','basalt'),(6,'tijolos_fornalha','magma_block'),(8,'blackstone','smooth_basalt')])
    for y in range(1,8):o.cilindro('smooth_basalt',max(2,5-y//2),y,y,b2='magma_block',p=.18,oco=False);o.disco('basalt',y,max(1,4-y//2))
    # escada em caracol
    for i in range(22):
        g=i*math.pi/6-math.pi/2;q=6.2-i*.13;x,z=round(math.cos(g)*q),round(math.sin(g)*q);y=1+i//3;o.B('tijolos_fornalha',x,max(1,y-1),z);o.J('fornalha',x,y,z,alto=i%3==2) if i%3 else o.J('fornalha',x,y,z)
    # ninho de ouro com as asas abertas
    o.disco('hay_block',8,3);o.aro('telha_dourada',8,4);o.anel('hay_block',9,3);o.disco('magma_block',8,1);o.esfera('orange_glazed_terracotta' if 0 else 'orange_concrete',0,10,0,1.2,1.6,1.2,'shroomlight',.35);o.B('gold_block',0,12,0);o.B('fire',0,13,0) if 0 else o.B('braseiro',0,13,0)
    for s in(-1,1):
        for i,(L,c) in enumerate(((6,'red_concrete'),(6,'orange_concrete'),(5,'yellow_concrete'),(4,'telhas_dourada'))):
            for t in range(L):o.B(c,s*(3+t),10+t+(0 if t<3 else 1)-i,2+(t//3));
        for t in range(6):o.B('red_concrete',s*(4+t//2),12+t,2+(t//3))
    for x,z,h in((-7,-3,4),(7,-3,5),(-6,5,3),(6,5,4)):o.P('fornalha',x,1,z,h);o.B('braseiro',x,h+1,z)
    o.baus=[[-2,9,2],[2,9,2]]
@casa_('forte')
def _(o):
    o.limpa(9,12);o.B('tijolos_fornalha',-8,0,-8,8,0,8);o.B('placa_fornalha',-6,0,-6,6,0,6);o.mosaico(0,4,[(1,'entalhado_fornalha',None),(4,'placa_fornalha','gilded_blackstone')])
    B_='polished_blackstone_bricks'
    for a in(-8,8):o.B(B_,-8,1,a,8,5,a);o.B(B_,a,1,-8,a,5,8)
    for a in(-8,8):
        o.beirada('fornalha',-8,6,-8,8,8,alto=True,fora=False) if a<0 else None
        for k in range(-7,8,2):o.B('muro_fornalha',k,7,a);o.B('muro_fornalha',a,7,k)
    for x in(-8,8):
        for z in(-8,8):o.B('tijolos_fornalha',x-1,1,z-1,x+1,8,z+1);o.beirada('fornalha',x-2,8,z-2,x+2,z+2,alto=True);o.B('tijolos_fornalha',x-1,9,z-1,x+1,9,z+1);o.B('braseiro',x,10,z);o.quatro(lambda a,b,x=x,z=z:o.B('muro_fornalha',x+a,10,z+b),1,1)
    for z in(-4,0,4):o.B('iron_bars',-8,2,z-1,-8,3,z);o.B('iron_bars',8,2,z-1,8,3,z);o.P('fornalha',-6,1,z,5);o.P('fornalha',6,1,z,5);o.bandeira('rubro','east',-5,4,z,2) if 0 else None
    o.B('air',-2,1,-8,2,4,-8);o.B('tijolos_fornalha',-3,1,-9,-3,5,-9);o.B('tijolos_fornalha',3,1,-9,3,5,-9);o.E('fornalha','west',-2,4,-8,alto=True);o.E('fornalha','east',2,4,-8,alto=True);o.B('entalhado_fornalha',0,5,-8);o.B('chain',-1,4,-8);o.B('chain',1,4,-8);o.bandeira('rubro','north',-5,5,-9,3);o.bandeira('rubro','north',5,5,-9,3)
    o.B('tijolos_fornalha',-3,1,4,3,1,6);o.E('fornalha','south',-3,1,3,3,3);o.B('entalhado_fornalha',0,2,6,0,5,6);o.B('estatua_sombria[facing=north]',0,2,5);o.bandeira('rubro','north',-2,5,7,4);o.bandeira('rubro','north',2,5,7,4);o.B('braseiro',-3,2,5);o.B('braseiro',3,2,5)
    o.B('anvil[facing=east]',-5,1,-3);o.B('smithing_table',-5,1,-5);o.B('blast_furnace[facing=west,lit=true]',5,1,-5);o.B('lava_cauldron',5,1,-3);o.baus=[[-2,2,6],[2,2,6]]
# ---------- End ----------
@casa_('vigia')
def _(o):
    o.limpa(9,18);o.mosaico(0,9,[(2,'entalhado_umbra',None),(4,'placa_umbra','purpur_block'),(6,'tijolos_umbra','end_stone_bricks'),(9,'end_stone_bricks','purpur_block')])
    o.disco('tijolos_umbra',1,3);o.aro('umbra',1,4);o.P('umbra',0,2,0,3);o.oito(lambda x,z,i:o.P('umbra',x,2,z,2),2,4)
    # o olho que tudo vê
    for y in range(-5,6):
        for x in range(-7,8):
            q=(x/7.2)**2+(y/4.6)**2
            if q>1.02:continue
            d=(x*x+y*y)**.5;b='tijolos_umbra' if q>.72 else 'black_concrete' if abs(x)<.6 and d<2.6 else 'magenta_concrete' if d<=1.6 else 'purple_concrete' if d<=2.7 else 'end_stone_bricks'
            o.B(b,x,10+y,0,x,10+y,0 if q>.72 else 0);
            if d<=2.7:o.B('magenta_stained_glass' if d>1 else 'black_concrete',x,10+y,-1)
            elif q<=.72:o.B('white_concrete',x,10+y,-1) if d>3.2 else None
            if q>.72:o.B('purpur_block',x,10+y,-1);o.B('tijolos_umbra',x,10+y,1)
    for i in range(-3,4):h=3-abs(i)//2;o.curva('purpur_pillar',[(i*2,14,0),(round(i*2.4),14+h,1)])
    for x,z,h in((-7,-4,6),(7,-4,6),(-6,6,8),(6,6,8)):o.P('umbra',x,1,z,h-2);o.B('entalhado_umbra',x,h,z);o.B('end_rod[facing=up]',x,h+1,z)
    for x,y,z in((-9,8,3),(9,10,3),(-8,14,-2),(8,5,-2)):o.esfera('crying_obsidian',x,y,z,1.2,1.2,1.2,'purpur_block',.4)
    o.baus=[[-2,2,-2],[2,2,-2]]
@casa_('arco')
def _(o):
    o.limpa(8,18);o.mosaico(0,8,[(3,'placa_umbra','end_stone_bricks'),(6,'end_stone_bricks','purpur_block'),(8,'purpur_block','end_stone_bricks')])
    for s in(-1,1):
        o.B('tijolos_umbra',s*5,1,-1,s*7,2,1);o.B('purpur_block',s*5,3,-1,s*6,10,1);o.P('umbra',s*4,1,-1,9);o.P('umbra',s*4,1,1,9);o.E('umbra','west' if s>0 else 'east',s*7,3,-1,s*7,1);o.B('entalhado_umbra',s*5,6,-1);o.B('entalhado_umbra',s*5,6,1);o.bandeira('roxo','north',s*5,10,-2,3) if 0 else None
    for x in range(-7,8):
        for y in range(9,17):
            d=(x*x+(y-9)**2)**.5
            if 4.4<d<=7.3:b='tijolos_umbra' if d>6.3 or d<5.2 else 'purpur_block';o.B(b,x,y,-1,x,y,1);
    for x in range(-4,5):
        for y in range(1,14):
            if y<=9 and abs(x)<=3 or (x*x+(y-9)**2)**.5<=4.4 and y>9:
                if (x*x*.6+(y-6)**2*.3)**.5>2.3+((x*7+y*3)%5)*.25:o.B('vitral_roxo',x,y,0)
    o.B('entalhado_umbra',0,16,-1);o.B('entalhado_umbra',0,16,1);o.B('sea_lantern',0,17,0);o.B('end_rod[facing=up]',0,18,0);o.E('umbra','east',-1,17,-1,-1,1);o.E('umbra','west',1,17,-1,1,1)
    for x,z in((-6,-5),(6,-5),(-6,5),(6,5)):o.P('umbra',x,1,z,3);o.B('braseiro_alma',x,4,z)
    o.B('estatua_sombria[facing=north]',-3,1,-4);o.B('estatua_sombria[facing=north]',3,1,-4);o.baus=[[-5,3,3] if 0 else [-3,1,4],[3,1,4]]
# ---------- pelo caminho ----------
@casa_('circulo')
def _(o):
    o.limpa(9,9);o.disco('grass_block',0,9);o.mancha('moss_block',0,9,30);o.mosaico(0,6,[(1,'entalhado_aco',None),(2,'placa_aco',None),(3,'tijolos_aco','mossy_stone_bricks'),(5,'grass_block','moss_block'),(6,'mossy_stone_bricks','grass_block')])
    def pedra(x,z,i):
        h=(6,6,5,6,6,3,6,6)[i];o.B('stone_bricks',x,1,z,x,h,z);o.B('mossy_stone_bricks',x,1,z,x,2,z);o.B('entalhado_aco',x,h-1,z) if h>4 else None
        f=o.dentro(x,z);a,b=(0,1) if f in('west','east') else (1,0);o.B('tijolos_aco',x-a,1,z-b,x-a,h,z-b);o.B('tijolos_aco',x+a,1,z+b,x+a,max(2,h-(i%2)),z+b);o.J('aco',x-a,h+1,z-b,x+a,z+b) if h>4 else None
    o.oito(pedra,8,8)
    o.disco('placa_aco',1,1);o.aro('aco',1,2);o.B('estatua_lamina[facing=north]',0,2,0);o.oito(lambda x,z,i:(o.B('muro_aco',x,1,z),o.B('lampiao_cristal',x,2,z)),4,4,.5);flores(o,4,8,5);o.baus=[[0,1,4]]
@casa_('torre_mago')
def _(o):
    o.limpa(8,27);o.disco('grass_block',0,8);o.mancha('moss_block',0,8,16);o.caminho(-1,-8,1,-4,['tijolos_aco','placa_aco','mossy_stone_bricks'])
    o.cilindro('stone_bricks',4,1,4,b2='mossy_stone_bricks',p=.3);o.disco('spruce_planks',0,3);o.aro('aco',1,5) ;o.B('air',-1,1,-6,1,3,-4);o.cilindro('tijolos_aco',4,5,5);o.disco('spruce_planks',5,3)
    o.cilindro('white_terracotta',4,6,9);o.oito(lambda x,z,i:o.B('stripped_dark_oak_log',x,6,z,x,9,z),4,8);o.disco('spruce_planks',10,3);o.cilindro('dark_oak_planks',4,10,10)
    o.aro('dark_oak',11,5,alto=True);o.cilindro('white_terracotta',4,11,15);o.anel('stripped_dark_oak_log',11,5);o.cilindro('white_terracotta',5,12,15);o.oito(lambda x,z,i:o.B('stripped_dark_oak_log',x,12,z,x,15,z),5,8);o.cilindro('dark_oak_planks',5,16,16);o.disco('air',12,4,Y=16);o.disco('spruce_planks',11,4)
    for a,b in((0,-1),(1,0),(0,1),(-1,0)):
        o.B('vitral_roxo',a*4,7,b*4,a*4,8,b*4);o.B('vitral_roxo',a*5+(b!=0),13,b*5+(a!=0),a*5+(b!=0),14,b*5+(a!=0));o.B('vitral_roxo',a*5-(b!=0),13,b*5-(a!=0),a*5-(b!=0),14,b*5-(a!=0))
    y=o.cone('telha_roxa',7,17,9,ponta='end_rod[facing=up]');o.aro('dark_oak',16,6,alto=True)
    # torreão ao lado e varanda
    o.cilindro('stone_bricks',2,1,9,5,3,'mossy_stone_bricks',.25);o.cone('telha_roxa',3,10,5,5,3,ponta='lightning_rod');o.B('vitral_roxo',7,6,3,7,7,3)
    o.J('dark_oak',-2,10,-6,2,-5,alto=True);o.B('dark_oak_fence',-2,11,-6,2,11,-6);o.B('dark_oak_fence',-2,11,-5);o.B('dark_oak_fence',2,11,-5);o.B('air',0,12,-5,0,13,-5);o.E('dark_oak','south',-2,9,-5,-2,-5,alto=True);o.E('dark_oak','south',2,9,-5,2,-5,alto=True)
    o.porta('dark_oak',0,1,-4);o.B('stone_bricks',-1,1,-4,-1,3,-4);o.B('stone_bricks',1,1,-4,1,3,-4);o.B('entalhado_aco',0,3,-4);o.B('lampiao_cristal',-2,1,-6);o.B('lampiao_cristal',2,1,-6)
    for yy in(1,6,12):o.B('ladder[facing=north]',0,yy,3,0,min(yy+4,16),3)
    for yy in(5,10,11):o.B('ladder[facing=north]',0,yy,3)
    o.B('bookshelf',-3,1,0,-3,2,1);o.B('bookshelf',-3,6,-1,-3,8,1);o.B('bookshelf',3,6,-1,3,8,1);o.B('enchanting_table',0,12,0);o.B('bookshelf',-4,12,-1,-4,13,1);o.B('bookshelf',4,12,-1,4,13,1);o.B('brewing_stand',2,6,2) if 0 else o.B('cauldron',2,6,1);o.B('purple_carpet',-1,1,-1,1,1,1);o.pendura('lampiao_cristal',0,4,0);o.pendura('lampiao_cristal',0,9,0);o.pendura('lampiao_cristal',0,16,0,1);o.B('lectern[facing=north]',1,12,2)
    flores(o,5,8,6);o.baus=[[-2,12,2],[2,12,2]]
@casa_('acampamento')
def _(o):
    o.limpa(8,9);o.disco('grass_block',0,8);o.mancha('coarse_dirt',0,8,50);o.mancha('dirt_path',0,4,30)
    def tenda(x0,z0,c,eixo,banner):
        # lona em degraus com vigas
        for k in range(4):
            for s in(-1,1):
                q=3-k
                if eixo=='z':o.B(c+'_wool',x0+s*q,1+k,z0-2,x0+s*q,1+k,z0+2)
                else:o.B(c+'_wool',x0-2,1+k,z0+s*q,x0+2,1+k,z0+s*q)
        a,b=(0,1) if eixo=='z' else (1,0)
        o.B(f'stripped_spruce_log[axis={eixo}]',x0-3*b*0-3*a,5,z0-3*b,x0+3*a,5,z0+3*b);
        for s in(-1,1):o.B('spruce_fence',x0+a*3*s,1,z0+b*3*s,x0+a*3*s,4,z0+b*3*s)
        o.B(c+'_carpet',x0-(1 if eixo=='z' else 2),1,z0-(1 if eixo=='x' else 2),x0+(1 if eixo=='z' else 2),1,z0+(1 if eixo=='x' else 2));o.pendura('lampiao_ouro',x0,4,z0)
    tenda(-4,3,'red','z','rubro');tenda(4,3,'blue','z','azul');tenda(-4 if 0 else 5,-4,'white','x','x') if 0 else None
    for y,q in((0,2),):o.disco('cobblestone',0,2,0,-3)
    o.anel('cobblestone',1,2,0,0-0) if 0 else None;o.oito(lambda x,z,i:o.J('cobblestone',x,1,z-3),2,8);o.B('campfire[lit=true]',0,1,-3);o.B('spruce_fence',-1,1,-3,-1,3,-3);o.B('spruce_fence',1,1,-3,1,3,-3);o.B('chain[axis=x]',-1,4,-3,1,4,-3) if 0 else o.J('spruce',-1,4,-3,1,-3);o.B('cauldron',0,2,-3) if 0 else o.B('chain',0,3,-3)
    for x,z,f in((-4,-3,'east'),(4,-3,'west'),(0,-6,'south')):o.B(f'stripped_oak_log[axis={"x" if z==-6 else "z"}]',x-(z==-6),1,z-(x!=0),x+(z==-6),1,z+(x!=0))
    # carroça
    o.B('spruce_planks',5,2,-7,7,2,-5);o.B('spruce_trapdoor[facing=north,open=true,half=bottom]',5,3,-8,7,3,-8) if 0 else o.B('spruce_fence',5,3,-7,7,3,-7);o.B('spruce_fence',5,3,-5,7,3,-5);o.B('hay_block',6,3,-6);o.B('barrel[facing=up]',7,3,-6);o.quatro(lambda a,b:o.B('grindstone[face=wall,facing=north]' if 0 else 'dark_oak_trapdoor[facing=north,open=true,half=bottom]',6+a,1,-6+b),1,2);o.B('spruce_fence',4,2,-6)
    for x,z in((-7,-4),(7,0),(-7,1),(0,7)):o.B('spruce_log',x,1,z,x,3,z);o.B('lampiao_ouro',x,4,z)
    o.B('spruce_log',0,1,5,0,7,5);o.bandeira('rubro','north',0,7,4,3);o.bandeira('azul','south',0,7,6,3);o.B('crafting_table',-6,1,-1);o.B('target',7,2,3) if 0 else None;o.baus=[[-4,1,4],[4,1,4]]
@casa_('poco')
def _(o):
    o.limpa(5,9);o.disco('grass_block',0,5);o.mosaico(0,4,[(1,'water',None),(2,'stone_bricks','mossy_stone_bricks'),(4,'tijolos_aco','cobblestone')])
    for y in range(-6,1):o.cilindro('stone_bricks',2,y,y,b2='mossy_stone_bricks',p=.4,oco=False);o.disco('water',y,1)
    o.disco('stone_bricks',-7,2);o.cilindro('stone_bricks',2,1,1,b2='mossy_stone_bricks',p=.3,oco=False);o.disco('air',1,1);o.anel('laje_aco[type=bottom]',2,2) if 0 else None
    o.quatro(lambda x,z:o.B('stripped_oak_log',x,1,z,x,4,z),2,2);o.pagode('telha_azul',-3,3,-3,3,5,3,'oak');o.B('telhas_azul',0,8,0);o.B('lightning_rod',0,9,0);o.B('oak_log[axis=x]',-1,4,0,1,4,0) ;o.B('chain',0,2,0,0,3,0);o.B('stripped_oak_log[axis=x]',-2,4,0,2,4,0)
    for x in(-2,2):o.pendura('lampiao_ouro',x,4,-3 if 0 else 0,0) if 0 else None
    o.B('lampiao_ouro',-3,1,-3);o.B('lampiao_ouro',3,1,3);o.B('barrel[facing=up]',3,1,-2);o.B('oak_trapdoor[facing=north,open=false,half=bottom]',0,2,-2);flores(o,4,5,4);o.B('flowering_azalea',-4,1,2);o.B('flowering_azalea',4,1,1);o.baus=[[-4,1,0]]
@casa_('casa')
def _(o):
    o.limpa(8,14);o.disco('grass_block',0,8);o.mancha('coarse_dirt',0,8,20);o.caminho(0,-8,1,-5,['cobblestone','gravel','mossy_cobblestone'])
    def ala(x0,x1,z0,z1,h,eixo):
        o.B('mossy_cobblestone',x0,0,z0,x1,0,z1);o.B('stone_bricks',x0,1,z0,x1,1,z1);o.B('white_terracotta',x0,2,z0,x1,h,z1);o.B('air',x0+1,1,z0+1,x1-1,h,z1-1);o.B('spruce_planks',x0+1,0,z0+1,x1-1,0,z1-1)
        for x in(x0,x1):
            for z in(z0,z1):o.B('stripped_spruce_log',x,1,z,x,h,z)
        o.B('stripped_spruce_log[axis=x]',x0+1,h,z0,x1-1,h,z0);o.B('stripped_spruce_log[axis=x]',x0+1,h,z1,x1-1,h,z1);o.B('stripped_spruce_log[axis=z]',x0,h,z0+1,x0,h,z1-1);o.B('stripped_spruce_log[axis=z]',x1,h,z0+1,x1,h,z1-1)
        return o.telhado('telha_rubra',x0,x1,z0,z1,h+1,eixo,1,'white_terracotta')
    ala(-6,3,-2,4,4,'x');ala(0,5,-5,1,4,'z');o.B('air',1,1,-2,3,4,0);[o.B('air',-5,5+j,-1+j,2,5+j,3-j) for j in range(3)];[o.B('air',1+j,5+j,-4,4-j,5+j,1) for j in range(2)]
    for x,z in((-4,-2),(-4,4),(-1,4),(2,4)):o.B('glass_pane',x,2,z,x,3,z);o.B('spruce_trapdoor[facing=%s,open=true,half=bottom]'%('north' if z<0 else 'south'),x-1,2,z+(-1 if z<0 else 1));o.B('spruce_trapdoor[facing=%s,open=true,half=bottom]'%('north' if z<0 else 'south'),x+1,2,z+(-1 if z<0 else 1))
    for z in(0,2):o.B('glass_pane',-6,2,z,-6,3,z)
    o.B('glass_pane',5,2,-3,5,3,-3);o.B('glass_pane',5,2,-1,5,3,-1);o.porta('spruce',3,1,-5);o.B('stone_bricks',2,1,-5);o.J('spruce',1,4,-6,4,-6) if 0 else None;o.E('cobblestone','south',2,0,-6,4,-6);o.B('glass_pane',1,2,-5,1,3,-5);o.B('air',3,1,-5,3,2,-5);o.porta('spruce',3,1,-5);o.B('vitral_ambar',2,6,-5,3,6,-5)
    # chaminé, varanda e abandono
    o.B('bricks',-7,1,1,-7,9,2);o.B('brick_wall',-7,10,1,-7,10,2);o.B('campfire[lit=true]',-6,1,1) if 0 else None;o.B('bricks',-6,1,1,-6,3,2);o.B('furnace[facing=east]',-5,1,1);o.B('bookshelf',-5,1,3,-4,2,3);o.B('white_bed[part=foot,facing=south]',-2,1,2);o.B('white_bed[part=head,facing=south]',-2,1,3);o.B('crafting_table',4,1,-4);o.B('barrel[facing=up]',4,1,0);o.B('red_carpet',0,1,0,2,1,2);o.pendura('lampiao_ouro',2,5,-2,1);o.pendura('lampiao_ouro',-3,5,1,1)
    for x,y,z in((-3,5,-2),(-3,6,-1),(-2,6,-1),(1,4,5),(0,4,5)):o.B('air',x,y,z)
    for x,y,z in((-5,4,-1),(4,4,0),(-1,4,3)):o.B('cobweb',x,y,z)
    for x,z in((-7,-4),(-7,-6),(-5,-7),(-3,-7)):o.B('spruce_fence',x,1,z)
    o.B('farmland[moisture=0]',-6,0,-6,-3,0,-4);o.mancha('dead_bush',1,2,3,-4,-5);o.mancha('short_grass',1,8,16,rmin=6);flores(o,4,8,6);o.B('hay_block',7,1,2);o.B('hay_block',7,1,3);o.B('hay_block',7,2,2);o.arvore(-6 if 0 else 6,6,3,'oak_log','oak_leaves',2);o.baus=[[-5,1,-1],[4,1,-1]]
@casa_('moinho')
def _(o):
    o.limpa(8,21);o.disco('grass_block',0,8);o.mancha('coarse_dirt',0,8,18);o.caminho(-1,-8,1,-5,['dirt_path','cobblestone','gravel'])
    o.cilindro('stone_bricks',5,1,3,b2='mossy_stone_bricks',p=.25);o.disco('spruce_planks',0,4);o.disco('cobblestone',0,5);o.disco('spruce_planks',0,4);o.aro('spruce',4,6,alto=False);o.disco('spruce_planks',4,4)
    o.cilindro('white_terracotta',4,5,8);o.cilindro('white_terracotta',4,9,9);o.anel('stripped_spruce_log',9,4);o.cilindro('white_terracotta',3,10,13);o.anel('stripped_spruce_log',13,3);o.disco('spruce_planks',9,3)
    o.oito(lambda x,z,i:o.B('stripped_spruce_log',x,5,z,x,8,z),4,8);o.oito(lambda x,z,i:o.B('stripped_spruce_log',x,10,z,x,12,z),3,8) if 0 else None;o.quatro(lambda x,z:o.B('stripped_spruce_log',x,10,z,x,12,z),2,2)
    o.cone('telha_rubra',5,14,7);o.anel('spruce_planks',14,3)
    for y in(6,11):
        q=4 if y==6 else 3
        for a,b in((1,0),(-1,0),(0,1)):o.B('vitral_ambar',a*q,y,b*q,a*q,y+1,b*q)
    # varanda de madeira
    for i in range(24):
        g=math.pi*2*i/24;x,z=round(math.cos(g)*6),round(math.sin(g)*6);o.B('spruce_fence',x,5,z)
    # pás com pano
    o.B('spruce_log[axis=z]',0,12,-6,0,12,-3);o.B('entalhado_aco',0,12,-7);
    for dx,dy in((1,1),(-1,1),(1,-1),(-1,-1)):
        for t in range(1,8):
            o.B('spruce_fence',dx*t,12+dy*t,-7)
            if t>1:o.B('white_wool',dx*t+(0 if dy*dx>0 else 0),12+dy*t-(1 if dx>0 else -1),-7) ;o.B('white_wool',dx*t,12+dy*t-(2 if dx>0 else -2),-7) if t<7 else None
    o.B('air',-1,1,-6,1,3,-5);o.porta('spruce',0,1,-5);o.B('stone_bricks',-1,1,-5,-1,3,-5);o.B('stone_bricks',1,1,-5,1,3,-5);o.B('entalhado_aco',0,3,-5);o.B('lampiao_ouro',-2,1,-6);o.B('lampiao_ouro',2,1,-6)
    o.B('ladder[facing=north]',0,1,4,0,4,4) if 0 else o.B('ladder[facing=east]',-4,1,0,-4,4,0);o.B('grindstone[face=floor,facing=north]',0,1,0);o.B('hay_block',2,1,2,3,2,2);o.B('barrel[facing=up]',2,1,-2);o.B('composter',-2,1,2);o.B('barrel[facing=up]',3,1,0);o.pendura('lampiao_ouro',0,3,1)
    for x,z in((6,3),(6,4),(-6,4)):o.B('hay_block',x,1,z)
    o.B('hay_block',6,2,3);o.B('spruce_fence',-7,1,-3,-5,1,-3) if 0 else None;flores(o,4,8,7);o.baus=[[-2,1,-2]]
@casa_('navio')
def _(o):
    o.limpa(10,19);o.disco('sand',0,10);o.mancha('gravel',0,10,40);o.mancha('water',0,9,10,rmin=6) if 0 else None
    # casco curvo: proa ao norte, popa alta ao sul
    def larg(z,y):
        a=1-abs((z+1)/11)**2.6 if z<0 else 1-(z/14)**4;return max(0,a)*(2.2+1.3*min(y,3)/3+.3*(y>3))
    for z in range(-11,11):
        for y in range(1,6):
            q=larg(z,y);w=round(q)
            if w<1 and not(z<-8 and y>1):continue
            b='stripped_dark_oak_log[axis=z]' if y in(3,) else 'dark_oak_planks' if y>3 else 'spruce_planks';o.B(b,-w,y,z);o.B(b,w,y,z)
            if y==1:o.B('spruce_planks',-w,1,z,w,1,z)
            elif w>1:o.B('air',-w+1,y,z,w-1,y,z)
            if y==4 and w>1:o.B('spruce_planks',-w+1,4,z,w-1,4,z)
    for z in range(-9,10):
        w=round(larg(z,5))
        if w>0:o.B('dark_oak_fence',-w,6,z);o.B('dark_oak_fence',w,6,z);o.B('air',-w+1,5,z,w-1,9,z) if w>1 else None
    o.linha('stripped_dark_oak_log[axis=z]',(0,5,-10),(0,8,-14));o.B('entalhado_marmore',0,5,-12);o.B('dark_oak_planks',0,2,-11,0,5,-11);o.B('air',-1,4,-2,1,4,-1);o.B('ladder[facing=north]',0,2,0,0,4,0);o.B('spruce_planks',0,2,1,0,3,1)
    # castelo de popa
    o.B('dark_oak_planks',-3,5,5,3,8,10);o.B('air',-2,5,6,2,7,9);o.B('dark_oak_planks',-3,8,5,3,8,10);o.B('stripped_dark_oak_log',-3,5,5,-3,8,5);o.B('stripped_dark_oak_log',3,5,5,3,8,5);o.B('dark_oak_fence',-3,9,5,3,9,10);o.B('air',-2,9,6,2,9,9);o.B('air',2,9,5);o.B('vitral_ambar',-2,6,10,2,6,10);o.B('vitral_ambar',-3,6,7,-3,6,8);o.B('vitral_ambar',3,6,7,3,6,8);o.porta('dark_oak',0,5,5);o.E('dark_oak','south',2,5,4);o.E('dark_oak','south',2,6,5) if 0 else None;o.B('ladder[facing=north]',2,5,4,2,8,4);o.B('lampiao_ouro',-3,10,10);o.B('lampiao_ouro',3,10,10);o.E('dark_oak','north',-3,7,11,3,11,alto=True) if 0 else None
    # mastros e velas rasgadas
    for z,h in((-5,14),(2,17)):
        o.B('spruce_log',0,5,z,0,h,z);o.B('stripped_spruce_log[axis=x]',-4,h-2,z,4,h-2,z);o.B('stripped_spruce_log[axis=x]',-3,8,z,3,8,z);o.B('spruce_trapdoor[facing=north,open=false,half=bottom]',0,h+1,z)
        for x in range(-4,5):
            for y in range(9,h-2):
                if (x*5+y*3+z)%7 and not(abs(x)==4 and y<11) and x:o.B('white_wool',x,y,z-1 if y>10 else z-1)
    o.B('red_wool',-1,14,1,1,14,1);o.B('red_wool',0,12,1,0,14,1);o.bandeira('rubro','north',0,18 if 0 else 17,1,2)
    for x,z in((-7,-3),(6,4)):o.B('barrel[facing=up]',x,1,z)
    o.B('barrel[facing=up]',-1,2,3);o.B('barrel[facing=up]',1,2,4);o.B('red_bed[part=foot,facing=south]',-2,5,7);o.B('red_bed[part=head,facing=south]',-2,5,8);o.B('cartography_table',0,5,8);o.pendura('lampiao_ouro',0,7,7);o.B('cobweb',-1,3,-6);o.B('cobweb',1,3,5);o.mancha('sand',1,9,8,rmin=7);o.baus=[[2,5,8],[0,2,-6]]
@casa_('altar')
def _(o):
    o.limpa(9,12);o.mosaico(0,9,[(9,'tijolos_marmore','smooth_quartz')]);o.aro('marmore',1,8);o.disco('placa_marmore',1,7);o.aro('marmore',2,5);o.disco('placa_marmore',2,4);o.mosaico(2,4,[(1,'entalhado_marmore',None),(2,'gold_block','placa_marmore'),(4,'placa_marmore','tijolos_marmore')]);o.E('marmore','south',-1,1,-8,1,-8);o.E('marmore','south',-1,2,-5,1,-5)
    C=(('red','fogo'),('light_blue','gelo'),('yellow','raio'),('blue','agua'),('lime','vento'),('brown','terra'),('white','luz'),('purple','sombra'))
    def col(x,z,i):
        c=C[i][0];o.P('marmore',x,2,z,5);o.B(c+'_glazed_terracotta' if 0 else c+'_concrete',x,7,z);o.B(c+'_stained_glass',x,8,z);o.J('marmore',x,9,z)
    o.oito(col,6,8,.5);o.anel('tijolos_marmore',10,6);o.anel('ouro' if 0 else 'entalhado_marmore',10,5) if 0 else None
    for x,z in((-6,0),(6,0),(0,6)):o.E('marmore',o.dentro(x,z),x,9,z,alto=True) if 0 else None
    o.aro('marmore',11,6);o.oito(lambda x,z,i:o.B('lampiao_ouro',x,11,z),6,8,.5) if 0 else None
    o.B('placa_marmore',0,3,0);o.B('estatua_lamina[facing=north]',0,4,0);o.oito(lambda x,z,i:(o.B('muro_marmore',x,3,z),o.B('lampiao_ouro',x,4,z)),3,4,.5);o.oito(lambda x,z,i:o.B('braseiro',x,2,z),7,4,0) if 0 else None
    o.pendura('lampiao_cristal',-6,9,0,1) if 0 else None;flores(o,3,9,9);o.baus=[[-3,2,3] if 0 else [-2,3,3],[2,3,3]]
@casa_('ruina')
def _(o):
    o.limpa(9,13);o.disco('grass_block',0,9);o.mancha('moss_block',0,9,30);R_=o.r_;S,Q='stone_bricks','mossy_stone_bricks'
    for x in range(-6,7):
        for z in range(-5,8):o.B(R_.choice([S,Q,'cracked_stone_bricks','tijolos_aco','moss_block']),x,0,z)
    def muro(x,z,h):
        for y in range(1,h+1):o.B(R_.choice([S,S,Q,'cracked_stone_bricks']),x,y,z)
    for x in range(-7,8):h=7-abs((x*5)%4)+(1 if abs(x)>5 else 0);muro(x,8,h);muro(x,-6,max(1,(3,5,2,4,1,3)[(x+7)%6]+(3 if abs(x)>5 else 0))) if abs(x)>1 else None
    for z in range(-5,8):muro(-7,z,(6,5,3,2,4,6,5)[(z+5)%7]);muro(7,z,(2,3,5,6,4,3,2)[(z+5)%7])
    # janelas góticas e arcos partidos
    for x in(-4,0,4):o.B('air',x-1,2,8,x+1,4,8);o.B('vitral_azul' if x else 'vitral_rubro',x-1,2,8,x+1,3,8);o.B('air',x+1,3,8);o.E('stone_brick','west',x-1,5,8,alto=True) if 0 else None
    for x in(-4,4):
        for z in(-3,1,5):h=(6,3,7)[(z+3)//4] if x<0 else (2,7,5)[(z+3)//4];o.P('aco',x,1,z,h);o.J('aco',x,h+1,z) if h<6 else o.B('tijolos_aco',x,h+1,z)
    o.B('tijolos_aco',-4,8,5,-1,8,5);o.E('aco','west',-3,7,5,alto=True);o.B('tijolos_aco',2,8,1,4,8,1);o.E('aco','east',3,7,1,alto=True)
    for x in(-7,7):
        for z in(-6,8):o.cilindro('tijolos_aco',1,1,8 if z>0 else 6,x,z,'cracked_stone_bricks',.3,oco=False);o.B('muro_aco',x,9 if z>0 else 7,z)
    o.B('air',-1,1,-6,1,5,-6);o.B('tijolos_aco',-2,1,-6,-2,5,-6);o.B('tijolos_aco',2,1,-6,2,4,-6);o.E('aco','west',-1,5,-6,alto=True);o.B('placa_aco',-2,1,6,2,1,7);o.E('aco','south',-2,1,5,2,5);o.B('estatua_lamina[facing=north]',0,2,7);o.bandeira('azul','north',-2,6,7,3);o.bandeira('azul','north',2,5,7,2)
    for x,z in((-2,-3),(2,-1),(-1,2)):o.B(S,x,1,z);o.J('stone_brick',x+1,1,z)
    for x,y,z in((-6,4,3),(6,3,1),(-6,5,-1)):o.B('vine[%s=true]'%('west' if x<0 else 'east'),x,max(1,y-2),z,x,y,z)
    o.arvore(5,-3,3,'oak_log','oak_leaves',2) if 0 else None;o.mancha('fern',1,9,10,rmin=3);o.mancha('short_grass',1,9,14,rmin=3);o.B('braseiro',-3,1,4);o.B('braseiro',3,1,4);o.baus=[[-1,2,6],[1,2,6]]
@casa_('horta')
def _(o):
    o.limpa(8,8);o.disco('grass_block',0,8);o.B('grass_block',-7,0,-7,7,0,7);o.caminho(-7,-1,7,0,['gravel','dirt_path','cobblestone']);o.caminho(-1,-8,0,7,['gravel','dirt_path','cobblestone'])
    for x in range(-7,8):
        for z in(-7,7):o.B('cobblestone',x,0,z) if 0 else None;o.B('spruce_fence',x,1,z) if not(z<0 and x in(-1,0)) else None
    for z in range(-7,8):o.B('spruce_fence',-7,1,z);o.B('spruce_fence',7,1,z)
    for x,z in((-7,-7),(7,-7),(-7,7),(7,7),(-2,-7),(1,-7)):o.B('stripped_spruce_log',x,1,z,x,2,z);o.B('lampiao_ouro',x,3,z)
    o.B('spruce_fence_gate[facing=north]',-1,1,-7);o.B('spruce_fence_gate[facing=north]',0,1,-7)
    def canteiro(x0,z0,x1,z1,pl):
        o.B('stripped_spruce_log[axis=x]',x0,1,z0,x1,1,z0);o.B('stripped_spruce_log[axis=x]',x0,1,z1,x1,1,z1);o.B('stripped_spruce_log[axis=z]',x0,1,z0,x0,1,z1);o.B('stripped_spruce_log[axis=z]',x1,1,z0,x1,1,z1);o.B('farmland[moisture=7]',x0+1,1,z0+1,x1-1,1,z1-1)
        for i,x in enumerate(range(x0+1,x1)):o.B(pl[i%len(pl)],x,2,z0+1,x,2,z1-1)
        o.B('water',(x0+x1)//2,1,(z0+z1)//2);o.B('spruce_trapdoor[facing=north,half=bottom,open=false]' if 0 else 'lily_pad',(x0+x1)//2,2,(z0+z1)//2)
    canteiro(-6,-6,-2,-2,['wheat[age=7]','carrots[age=7]']);canteiro(1,-6,6,-2,['potatoes[age=7]','beetroots[age=3]'])
    # estufa de vidro
    o.B('placa_aco',1,0,1,6,0,6);o.B('glass',1,1,1,6,3,6);o.B('air',2,1,2,5,3,5);o.quatro(lambda a,b:None,1,1)
    for x in(1,6):
        for z in(1,6):o.B('stripped_spruce_log',x,1,z,x,3,z)
    o.B('glass',1,4,2,6,4,5);o.B('glass',1,5,3,6,5,4);o.B('air',2,4,3,5,4,4);o.B('stripped_spruce_log[axis=x]',1,6,3,6,6,4) if 0 else o.J('spruce',1,6,3,6,4);o.B('air',3,1,1,3,2,1);o.porta('spruce',3,1,1);o.B('moss_block',2,0,5,5,0,5);
    for i,x in enumerate((2,3,4,5)):o.B(('potted_red_tulip','potted_blue_orchid','flowering_azalea','potted_allium')[i],x,1,5)
    o.pendura('lampiao_ouro',3,4,3)
    # espantalho, colmeia e galpão
    o.B('spruce_fence',-4,1,3,-4,2,3);o.B('hay_block[axis=x]',-5,3,3,-3,3,3);o.B('carved_pumpkin[facing=north]',-4,4,3);o.B('beehive[facing=south]',-6,1,6);o.B('beehive[facing=south]',-5,1,6);o.B('composter',-3,1,6);o.B('hay_block',-6,1,1);o.B('barrel[facing=up]',-6,1,2);o.B('pumpkin',-3,1,1);o.B('melon',-5,1,4) if 0 else None;flores(o,3,6,3);o.baus=[[-2,1,6]]
# ---------- arenas ----------
@casa_('mestre')
def _(o):
    o.limpa(17,22);o.disco('grass_block',0,17);o.mosaico(0,16,[(2,'entalhado_aco',None),(4,'placa_aco','tijolos_marmore'),(7,'tijolos_aco','placa_aco'),(8,'gold_block' if 0 else 'placa_marmore',None),(12,'stone_bricks','tijolos_aco'),(13,'placa_marmore',None),(16,'mossy_stone_bricks','stone_bricks')])
    # três espadas gigantes: fogo, vento e sangue
    for (x,z),(a,b,g,r_) in zip(((0,14),(-12,-7),(12,-7)),(('orange_concrete','red_concrete','telhas_dourada','polished_blackstone'),('cyan_terracotta','smooth_quartz','telhas_dourada','telhas_verde'),('red_concrete','tijolos_umbra','tijolos_carmim','tijolos_carmim'))):
        A,Bb=(1,0) if z==14 else (.5,.87) if x<0 else (.5,-.87)
        o.disco('tijolos_aco',1,3,x,z);o.aro('aco',1,4,x,z);o.disco('placa_aco',2,2,x,z)
        for y in range(3,14):
            for t in(-1,0,1):o.B(a if t else b,round(x+A*t),y,round(z+Bb*t))
        for t in range(-4,5):o.B(g,round(x+A*t),14,round(z+Bb*t));o.B(g,round(x+A*t),15,round(z+Bb*t)) if abs(t)<2 or abs(t)==4 else None
        o.B(r_,x,15,z,x,18,z);o.B('gold_block',x,19,z);o.B('sea_lantern',x,14,z)
    # colunata com vigas e estandartes
    def col(x,z,i):
        if i in(2,3) or i in(8,9) or min((x-a)**2+(z-b)**2 for a,b in((0,14),(-12,-7),(12,-7)))<16:return
        o.B('placa_marmore',x,1,z);o.P('marmore',x,2,z,6);o.B('entalhado_marmore',x,8,z);o.B('braseiro',x,9,z);f=o.dentro(-x,-z);d=dict(north=(0,-1),south=(0,1),east=(1,0),west=(-1,0))[OP[f]]
        o.bandeira(('rubro','azul','verde')[i%3],OP[f],x+d[0],7,z+d[1],3)
    o.oito(col,14,16,.5)
    o.E('aco','south',-3,1,-16,3,-16);o.caminho(-2,-17,2,-13,['placa_marmore','tijolos_aco']);o.B('estatua_lamina[facing=north]',-4,1,-15);o.B('estatua_lamina[facing=north]',4,1,-15)
    o.disco('tijolos_aco',1,2);o.aro('aco',1,3);o.disco('placa_marmore',2,1);o.B('entalhado_aco',0,2,0);o.baus=[]
@casa_('colosso')
def _(o):
    o.limpa(19,25);o.disco('blackstone',0,19);o.disco('blackstone',-1,19);o.mosaico(0,18,[(3,'entalhado_fornalha','placa_fornalha'),(6,'tijolos_fornalha','placa_fornalha'),(7,'magma_block',None),(12,'tijolos_fornalha','polished_blackstone_bricks'),(13,'gilded_blackstone','placa_fornalha'),(18,'polished_blackstone_bricks','blackstone')]);o.anel('lava',0,16,2,corte=lambda x,z:abs(x)<=2 or abs(z)<=2);o.anel('tijolos_fornalha',0,17,1);o.disco('blackstone',-2,17) if 0 else None
    # muralha com torres e bocas de fogo
    o.cilindro('tijolos_fornalha',19,1,5,b2='polished_blackstone_bricks',p=.3,oco=False);o.cilindro('polished_blackstone_bricks',18,1,3,oco=False)
    for i in range(48):
        g=math.pi*2*i/48;x,z=round(math.cos(g)*19),round(math.sin(g)*19)
        if i%2:o.B('muro_fornalha',x,6,z)
    def torre(x,z,i):
        o.cilindro('tijolos_fornalha',2,1,9,x,z,'gilded_blackstone',.12,oco=False);o.disco('placa_fornalha',9,1,x,z);o.aro('fornalha',10,3,x,z,alto=True);o.disco('placa_fornalha',10,2,x,z);o.anel('muro_fornalha',11,3,x0=x,z0=z,falha=.45);o.B('braseiro',x,11,z)
        a,b=(round(-x/17*3),round(-z/17*3));o.B('lava' if 0 else 'magma_block',x+a,3,z+b);o.B('entalhado_fornalha',x+a,5,z+b)
    o.oito(torre,17,8,.5)
    # punhos do colosso saindo do chão
    for s in(-1,1):
        x=s*10;o.esfera('tijolos_fornalha',x,3,9,2.6,3,2.2,'magma_block',.15)
        for k in range(-2,3):o.B('polished_blackstone_bricks',x+k,5,7,x+k,7 if k%2==0 else 6,8);o.B('shroomlight',x+k,4,6) if k%2==0 else None
        o.B('blackstone',x-2,1,8,x+2,2,11)
    # portal norte
    o.B('air',-3,1,-19,3,6,-17);o.P('fornalha',-4,1,-18,8);o.P('fornalha',4,1,-18,8);o.B('tijolos_fornalha',-5,9,-19,5,10,-17);o.B('entalhado_fornalha',-1,9,-19,1,9,-19);o.E('fornalha','east',-6,9,-18);o.E('fornalha','west',6,9,-18);o.B('chain',-2,6,-18,-2,8,-18);o.B('chain',2,6,-18,2,8,-18);o.bandeira('rubro','north',-5,8,-19,4);o.bandeira('rubro','north',5,8,-19,4);o.B('braseiro',-4,11,-18);o.B('braseiro',4,11,-18);o.caminho(-2,-19,2,-14,['placa_fornalha','tijolos_fornalha'])
    o.disco('tijolos_fornalha',1,2);o.aro('fornalha',1,3);o.disco('placa_fornalha',2,1);o.baus=[]
@casa_('soberano')
def _(o):
    o.limpa(18,30);
    for k in range(1,7):o.disco('end_stone' if k%2 else 'tijolos_umbra',-k,18-k*k//3)
    o.mosaico(0,18,[(3,'entalhado_umbra','placa_umbra'),(6,'placa_umbra','purpur_block'),(7,'crying_obsidian',None),(11,'tijolos_umbra','placa_umbra'),(12,'amethyst_block',None),(16,'end_stone_bricks','purpur_block'),(18,'tijolos_umbra','end_stone_bricks')])
    o.anel('muro_umbra',1,18,falha=.3)
    # colunata quebrada que flutua
    def col(x,z,i):
        if z<-13 and abs(x)<6:return
        h=(12,9,13,7,12,10,13,8,12,11,13,6)[i];o.B('placa_umbra',x-1,1,z-1,x+1,1,z+1);o.beirada('umbra',x-2,1,z-2,x+2,z+2) if 0 else None;o.P('umbra',x,2,z,h//2);
        if h>8:o.P('umbra',x,h//2+3,z,h-h//2-2);o.B('entalhado_umbra',x,h+1,z);o.B('braseiro_alma',x,h+2,z)
        else:o.B('braseiro_alma',x,h//2+2,z)
    o.oito(col,15,12,.5)
    # trono com o disco do eclipse
    o.B('tijolos_umbra',-5,1,10,5,1,15);o.E('umbra','south',-5,1,9,5,9);o.B('placa_umbra',-4,2,12,4,2,15);o.E('umbra','south',-4,2,11,4,11);o.B('tijolos_umbra',-2,3,14,2,9,15);o.B('purpur_block',-1,3,13,1,3,13);o.B('tijolos_umbra',-2,3,13,-2,4,13);o.B('tijolos_umbra',2,3,13,2,4,13);o.B('entalhado_umbra',0,6,13) if 0 else o.B('entalhado_umbra',0,7,14)
    for y in range(-8,9):
        for x in range(-8,9):
            d=(x*x+y*y)**.5
            if 5.6<d<=8.3 and y>-6:o.B('black_concrete' if d<6.6 else 'purpur_block' if d<7.6 else 'sea_lantern' if (x*3+y*5)%4==0 else 'amethyst_block',x,14+y,15)
    for i in range(12):
        g=math.pi*2*i/12
        if math.sin(g)>-.6:o.curva('purpur_pillar',[(math.cos(g)*8.6,14+math.sin(g)*8.6,15),(math.cos(g)*(12 if i%2 else 10.6),14+math.sin(g)*(12 if i%2 else 10.6),15)])
    for x in(-4,4):o.B('braseiro_alma',x,3,13);o.bandeira('roxo','north',x//2,9 if 0 else 8,13,4) if 0 else None
    o.bandeira('roxo','north',-1,9,13,2);o.bandeira('roxo','north',1,9,13,2)
    for x,y,z,q in((-17,8,4,1.6),(16,12,-3,1.9),(-14,16,10,1.5),(13,5,12,1.4),(-15,13,-8,1.7)):o.esfera('end_stone',x,y,z,q,q*.8,q,'crying_obsidian',.25);o.B('end_rod[facing=up]',x,y+round(q*.8)+1,z)
    o.caminho(-2,-18,2,-13,['placa_umbra','purpur_block']);o.B('estatua_sombria[facing=north]',-4,1,-16);o.B('estatua_sombria[facing=north]',4,1,-16);o.disco('tijolos_umbra',1,2);o.aro('umbra',1,3);o.disco('placa_umbra',2,1);o.baus=[]
# ---------- lugares da 2.1 e do Reino: mesma planta, blocos novos e mais detalhe ----------
def mais_(nome,**troca):
    def d(f):
        a=PV[nome];o=Casa({},a['raio'],nome+'42');T={k:v for k,v in troca.items()}
        def t(b):
            n,_,e=b.replace(f'{M}:','').partition('[');q=T.get(n)
            if not q:return b
            m=q.split('[')[0];return (f'{M}:' if m in _CN else '')+q+('['+e if e and '[' not in q else '')
        o.bl=[t(b) for b in a['blocos']];o.ops=list(a['ops']);o.h=a['altura'];o.baus=a['baus'];f(o);a.update(altura=max(o.h,a['altura']),blocos=o.bl,ops=o.ops);NOVAS[nome]=len(o.ops)//7;return f
    return d
@mais_('javali_runico',mossy_cobblestone='tijolos_jade',chiseled_stone_bricks='entalhado_jade')
def _(o):
    for s in(-1,1):o.P('jade',s*2,1,-5,4);o.B('estatua_lamina[facing=north]',s*3,1,-7) if s>0 else o.B('braseiro',s*3,1,-7)
    o.B('tijolos_jade',-2,5,-5,2,5,-5);o.B('entalhado_jade',0,5,-5);o.J('jade',-3,6,-5,3,-5);o.curva('bone_block',[(-1,5,-6),(-2,4,-7),(-2,6,-8)]);o.curva('bone_block',[(1,5,-6),(2,4,-7),(2,6,-8)]);o.pendura('lampiao_ouro',0,4,1,1)
@mais_('yeti',snow_block='snow_block')
def _(o):
    for s in(-1,1):o.P('glacial',s*3,1,-8,6);o.B('braseiro_alma',s*5,1,-8)
    o.B('tijolos_glacial',-4,7,-8,4,7,-8);o.E('glacial','east',-5,7,-8);o.E('glacial','west',5,7,-8);o.B('entalhado_glacial',-1,8,-8,1,8,-8);o.J('glacial',-1,9,-8,1,-8);o.B('blue_ice',-3,8,-8,-3,9,-8);o.B('blue_ice',3,8,-8,3,9,-8);o.mosaico(0,4,[(1,'entalhado_glacial',None),(4,'placa_glacial','packed_ice')],0,1)
    for x in(-3,3):o.pendura('lampiao_cristal',x,5,1,1)
@mais_('espantalho',dark_oak_stairs='escada_telha_rubra',dark_oak_slab='laje_telha_rubra',red_terracotta='dark_oak_planks',soul_lantern='lampiao_ouro')
def _(o):
    o.B('glass_pane',3,2,-2);o.B('glass_pane',7,2,-2);o.B('lampiao_ouro',4,1,-4);o.B('barrel[facing=up]',9,1,-1);o.B('hay_block',9,1,1);o.B('hay_block',9,1,2);o.B('hay_block',9,2,1);o.caminho(4,-10,5,-3,['dirt_path','gravel'])
@mais_('cogumelao')
def _(o):
    o.caminho(-1,-10,1,-2,['placa_carmim','mycelium','tijolos_carmim'])
    for x,z in((-3,-6),(3,-6),(-8,1),(8,-1)):o.B('muro_carmim',x,1,z);o.B('lampiao_rubro',x,2,z)
    for a,b in((4,0),(-4,0),(0,-1)):o.pendura('lampiao_ouro',a,8,3+b if a else -1,1)
@mais_('mariposa',quartz_pillar='pilar_marmore',quartz_slab='laje_marmore',calcite='placa_marmore',soul_lantern='lampiao_cristal',smooth_quartz='tijolos_marmore')
def _(o):
    o.oito(lambda x,z,i:o.B('muro_marmore',x,1,z) if z>-4 else None,5,12);o.B('estatua_lamina[facing=north]',-3,1,-7);o.B('estatua_lamina[facing=north]',3,1,-7)
@mais_('salamandra',basalt='tijolos_fornalha',polished_basalt='pilar_fornalha')
def _(o):
    for x,z in((-7,-5),(7,-5),(-7,5),(7,5)):o.P('fornalha',x,1,z,4);o.B('braseiro',x,5,z)
    for s in(-1,1):o.B('estatua_sombria[facing=north]',s*3,1,-8)
@mais_('carrasco',polished_blackstone_bricks='tijolos_fornalha')
def _(o):
    for s in(-1,1):o.B('braseiro_alma',s*6,1,-6);o.B('estatua_sombria[facing=north]',s*3,1,-8)
    o.caminho(-1,-10,1,-5,['placa_fornalha','tijolos_fornalha','blackstone'])
@mais_('brasalume')
def _(o):
    o.caminho(-1,-10,1,-2,['tijolos_carmim','placa_carmim','crimson_nylium'])
    for x,z in((-3,-6),(3,-6),(-8,2),(8,2)):o.B('muro_carmim',x,1,z,x,2,z);o.B('lampiao_rubro',x,3,z)
@mais_('sentinela',purpur_pillar='pilar_umbra',end_stone_bricks='end_stone_bricks')
def _(o):
    for s in(-1,1):
        o.B('braseiro_alma',s*3,1,-8);o.B('estatua_sombria[facing=north]',s*5,1,-8)
    o.caminho(-1,-9,1,-6,['placa_umbra','purpur_block'])
@mais_('arraia',crying_obsidian='tijolos_umbra')
def _(o):
    o.oito(lambda x,z,i:(o.B('muro_umbra',x,1,z),o.B('lampiao_cristal',x,2,z)),9,8,.5)
@mais_('cavaleiro_estelar',quartz_pillar='pilar_marmore',smooth_quartz='tijolos_marmore',quartz_block='placa_marmore',quartz_bricks='tijolos_marmore')
def _(o):
    for s in(-1,1):o.B('estatua_lamina[facing=north]',s*4,1,-10);o.B('braseiro_alma',s*2,1,-10)
    o.caminho(-1,-11,1,-8,['placa_marmore','lapis_block','placa_marmore'])
@mais_('hidra',mossy_stone_bricks='tijolos_jade',prismarine_bricks='tijolos_jade',dark_prismarine='tijolos_jade')
def _(o):
    def col(x,z,i):
        if z<-13:return
        o.P('jade',x,1,z,(6,3,7,4)[i%4]);(o.B('braseiro',x,(6,3,7,4)[i%4]+1,z) if i%2==0 else o.J('jade',x,(6,3,7,4)[i%4]+1,z))
    o.oito(col,16,16,.5);o.caminho(-2,-18,2,-14,['placa_jade','tijolos_jade','moss_block'])
    for s in(-1,1):o.B('placa_jade',s*4,1,-16);o.B('estatua_sombria[facing=north]',s*4,2,-16);o.B('urna_jade',s*3,1,-14)
@mais_('tita_areia',cut_sandstone='tijolos_farao',smooth_sandstone='placa_farao',chiseled_sandstone='entalhado_farao',lapis_block='lapis_block')
def _(o):
    def col(x,z,i):
        if abs(x)<4 and z<0:return
        o.P('farao',x,1,z,(5,7,4)[i%3]);o.B('braseiro',x,(5,7,4)[i%3]+1,z) if i%3==1 else o.J('farao',x,(5,7,4)[i%3]+1,z)
    o.oito(col,14,12,.5)
    for s in(-1,1):o.B('placa_farao',s*4,1,-16);o.B('estatua_lamina[facing=north]',s*4,2,-16);o.B('urna_farao',s*5,1,-14);o.B('urna_farao',s*6,1,12)
@mais_('senhor_brasas',polished_blackstone_bricks='tijolos_fornalha',blackstone='blackstone',polished_basalt='polished_basalt')
def _(o):
    for i in range(40):
        g=math.pi*2*i/40;x,z=round(math.cos(g)*19),round(math.sin(g)*19)
        if abs(x)>3 or z>0:o.B('tijolos_fornalha',x,1,z);o.B('muro_fornalha',x,2,z) if i%2 else o.J('fornalha',x,2,z)
    for s in(-1,1):o.P('fornalha',s*4,1,-18,6);o.B('braseiro',s*4,7,-18);o.bandeira('rubro','north',s*4,5,-19,3)
    o.caminho(-2,-19,2,-15,['placa_fornalha','tijolos_fornalha'])
@mais_('devorador',end_stone_bricks='tijolos_umbra',purpur_pillar='pilar_umbra')
def _(o):
    o.oito(lambda x,z,i:(o.B('muro_umbra',x,1,z,x,2,z),o.B('braseiro_alma' if i%2 else 'lampiao_cristal',x,3,z)),13,8,.5)
    for s in(-1,1):o.B('estatua_sombria[facing=north]',s*3,1,-17)
@casa_('mestre_dojo')
def _(o):
    # 9.2: o Dojo das Cerejeiras: portão, pátio de treino aberto no meio e o salão de dois telhados no fundo
    o.limpa(18,24);o.disco('grass_block',0,18);o.mancha('moss_block',0,17,60)
    for s in(-1,1): # muro caiado com telhado, em volta
        o.B('tijolos_aco',s*16,1,-15,s*16,1,15);o.B('white_terracotta',s*16,2,-15,s*16,3,15);o.E('telha_escura','east' if s<0 else 'west',s*17,4,-15,s*17,15);o.E('telha_escura','west' if s<0 else 'east',s*15,4,-15,s*15,15);o.B('telhas_escura',s*16,4,-15,s*16,4,15);o.J('telha_escura',s*16,5,-15,s*16,15)
        for z in range(-15,16,5):o.B('stripped_dark_oak_log',s*16,1,z,s*16,3,z);o.J('telha_dourada',s*16,5,z)
        o.B('tijolos_aco',s*4,1,-16,s*15,1,-16);o.B('white_terracotta',s*4,2,-16,s*15,3,-16);o.B('telhas_escura',s*4,4,-16,s*15,4,-16);o.J('telha_escura',s*4,5,-16,s*15,-16)
        o.B('tijolos_aco',s*10,1,16,s*15,1,16);o.B('white_terracotta',s*10,2,16,s*15,3,16);o.B('telhas_escura',s*10,4,16,s*15,4,16);o.J('telha_escura',s*10,5,16,s*15,16)
        # portão vermelho de duas traves
        o.B('entalhado_aco',s*3,1,-16);o.B('stripped_mangrove_log',s*3,2,-16,s*3,8,-16);o.pendura('lampiao_rubro',s*2,6,-16,1);o.B('estatua_lamina[facing=north]',s*5,1,-17);o.bandeira('rubro','south',s*7,3,-15,2);o.bandeira('rubro','south',s*11,3,-15,2)
    o.B('mangrove_planks',-4,7,-16,4,7,-16);o.B('mangrove_planks',-5,9,-16,5,9,-16);o.B('telhas_escura',-6,10,-16,6,10,-16);o.J('telha_escura',-5,11,-16,5,-16);o.E('telha_escura','west',-7,10,-16) if 0 else None;o.B('placa_aco',0,8,-16);o.J('telha_dourada',-6,11,-16);o.J('telha_dourada',6,11,-16)
    o.caminho(-2,-18,2,-11,['placa_aco','tijolos_aco','polished_andesite'])
    # o pátio: tatames em volta de um círculo de madeira
    for x in range(-11,12):
        for z in range(-11,9):
            d=max(abs(x),abs(z+1));q=(x*x+(z+1)*(z+1))**.5
            if d>10 or abs(x)>11:continue
            b='stripped_dark_oak_log[axis=x]' if d==10 else 'entalhado_carmim' if q<1.5 else 'spruce_planks' if q<4.4 else 'red_terracotta' if q<5.4 else ('stripped_bamboo_block[axis=x]' if ((x+20)//4+(z+20)//3)%2 else 'stripped_bamboo_block[axis=z]')
            o.B(b,x,0,z)
    # bonecos de treino, suportes de lanças, gongo e braseiros
    for x,z in((-13,-8),(-13,-2),(13,-8),(13,-2)):
        s=1 if x>0 else -1;o.B('dark_oak_fence',x,1,z);o.B('hay_block',x,2,z,x,3,z);o.B('dark_oak_fence',x-s,2,z);o.B('carved_pumpkin[facing='+('west' if s>0 else 'east')+']',x,4,z);o.J('spruce',x,5,z)
    for s in(-1,1):
        o.B('dark_oak_fence',s*13,1,2,s*13,2,2);o.B('dark_oak_fence',s*13,1,5,s*13,2,5);o.B('stripped_dark_oak_log[axis=z]',s*13,3,2,s*13,3,5);[o.B('end_rod[facing=up]',s*13,4,z) for z in(3,4)]
        o.B('placa_aco',s*10,1,-11);o.B('braseiro',s*10,2,-11);o.B('placa_aco',s*10,1,8);o.B('braseiro',s*10,2,8)
    # o salão no fundo: degraus, varanda, paredes de papel e dois telhados
    o.B('tijolos_aco',-10,1,9,10,1,16);o.B('spruce_planks',-9,1,9,9,1,15);o.E('aco','south',-3,1,8,3,8)
    for x in(-9,-5,5,9):o.B('stripped_mangrove_log',x,2,10,x,5,10)
    o.B('air',-8,2,11,8,6,14);o.B('white_wool',-9,2,15,9,5,15);o.B('white_wool',-9,2,11,-9,5,14);o.B('white_wool',9,2,11,9,5,14)
    for x in(-9,-6,-3,0,3,6,9):o.B('stripped_dark_oak_log',x,2,15,x,5,15)
    for x in(-9,9):
        for z in(11,15):o.B('stripped_dark_oak_log',x,2,z,x,5,z)
        o.B('vitral_ambar',x,3,12,x,4,14)
    o.B('stripped_dark_oak_log[axis=x]',-9,6,10,9,6,10);o.B('stripped_dark_oak_log[axis=x]',-9,6,15,9,6,15);o.B('stripped_bamboo_block[axis=x]',-8,1,11,8,1,14)
    for x in(-7,-4,4,7):o.pendura('lampiao_rubro',x,5,12)
    o.B('entalhado_carmim',-1,2,15,1,4,15);o.B('estatua_lamina[facing=north]',0,2,14);o.B('braseiro',-3,2,14);o.B('braseiro',3,2,14);o.bandeira('rubro','north',-7,5,14,3);o.bandeira('rubro','north',7,5,14,3);o.B('bell[attachment=floor,facing=north]',6,2,11);o.B('barrel[facing=up]',-7,2,14);o.B('barrel[facing=up]',7,2,14)
    o.pagode('telha_escura',-11,11,8,17,7,3,'dark_oak');o.B('spruce_planks',-7,9,11,7,9,14);o.B('white_wool',-5,10,11,5,12,14);o.B('air',-4,10,12,4,12,13)
    for x in(-5,-2,2,5):
        for z in(11,14):o.B('stripped_dark_oak_log',x,10,z,x,12,z)
    for x in(-3,0,3):o.B('vitral_ambar',x,11,11)
    o.pagode('telha_escura',-7,7,9,16,13,4,'dark_oak');o.B('telhas_escura',-3,16,12,3,17,13);o.J('telha_escura',-2,18,12,2,13);o.J('telha_dourada',-3,18,12);o.J('telha_dourada',3,18,12);o.J('telha_dourada',-3,18,13);o.J('telha_dourada',3,18,13)
    # o altar do desafio
    o.B('placa_aco',-2,1,4,2,1,7);o.B('entalhado_carmim',-1,1,5,1,1,7);o.B('lampiao_rubro',-2,2,4);o.B('lampiao_rubro',2,2,4)
    # jardim: cerejeiras, lago e lanternas de pedra
    for x,z,h in((-13,-13,5),(13,-13,6),(-14,10,5),(14,11,6),(-7,-14,4)):o.arvore(x,z,h,'cherry_log','cherry_leaves',3)
    o.mancha('pink_petals[flower_amount=4]',1,16,46,rmin=12);o.B('water',7,0,-15,10,0,-13);o.B('lily_pad',8,1,-14);o.B('placa_aco',6,0,-14);o.mancha('bamboo[age=1,leaves=small]',1,16,10,rmin=14)
    for x,z in((-5,-13),(5,-13),(-12,9),(12,9)):o.B('muro_aco',x,1,z);o.B('lampiao_ouro',x,2,z);o.J('aco',x,3,z)
@mais_('forjador',deepslate_bricks='tijolos_aco',polished_deepslate='placa_aco',chiseled_deepslate='entalhado_aco',lantern='lampiao_ouro',soul_lantern='lampiao_cristal',deepslate_tiles='telhas_escura')
def _(o):
    for s in(-1,1):
        o.P('aco',s*4,1,-19,7);o.B('braseiro',s*4,8,-19);o.bandeira('rubro','north',s*4,6,-20,3)
    o.caminho(-2,-21,2,-16,['placa_aco','tijolos_aco'])
@mais_('armadura_vazia',lantern='lampiao_cristal')
def _(o):
    for x,z in((-9,-6),(9,-6),(-9,6),(9,6)):o.P('partido',x,1,z,6);o.B('braseiro_alma',x,7,z)
    for s in(-1,1):o.B('estatua_sombria[facing=north]',s*3,1,-9)
@mais_('cervo_lamina')
def _(o):
    o.caminho(-1,-11,1,-4,['placa_partido','grama_rubra','tijolos_partidos'])
    for s in(-1,1):o.P('partido',s*3,1,-9,4);o.B('lampiao_rubro',s*3,5,-9)
@mais_('rastejante_cristal')
def _(o):
    for x,z in((-3,-9),(3,-9)):o.P('partido',x,1,z,4);o.B('lampiao_cristal',x,5,z)
@mais_('forjado',bricks='tijolos_fornalha')
def _(o):
    for s in(-1,1):o.B('braseiro',s*3,1,-9)
    o.caminho(-1,-11,1,-7,['placa_partido','tijolos_partidos','cinza_viva'])
@mais_('lamina_viva')
def _(o):
    for x,z in((-6,-6),(6,-6),(-6,6),(6,6)):o.B('placa_partido',x,1,z);o.B('lampiao_cristal',x,2,z)
@mais_('rei_partido',smooth_quartz='tijolos_marmore',quartz_pillar='pilar_marmore',quartz_block='placa_marmore')
def _(o):
    def col(x,z,i):
        if abs(x)<5 and z<-10:return
        fam='marmore' if x<0 else 'partido';h=(9,7,10,8)[i%4] if x<0 else (6,3,8,4)[i%4];o.B('placa_'+fam,x-1,1,z-1,x+1,1,z+1);o.P(fam,x,2,z,h)
        o.B('braseiro' if x<0 else 'braseiro_alma',x,h+2,z)
    o.oito(col,20,20,.5)
    for s,b,e in((-1,'estatua_lamina','azul'),(1,'estatua_sombria','roxo')):o.B('placa_partido',s*4,1,-20);o.B(b+'[facing=north]',s*4,2,-20);o.P('partido' if s>0 else 'marmore',s*6,1,-20,7);o.bandeira(e,'north',s*6,6,-21,3)
    o.caminho(-2,-22,2,-15,['placa_marmore','placa_partido'])
# ---------- salas da masmorra ----------
# 37 por 37, 12 de altura. O miolo, até 14 blocos do centro, fica livre para a luta: só as quatro colunas entram nele.
LADOS_=((0,-1,'north'),(0,1,'south'),(-1,0,'west'),(1,0,'east'))
class Sala(Casa):
    def na(s,l,u,d):
        """ponto da parede l: u ao longo dela, d para dentro"""
        dx,dz,_=l;return (u,dz*(18-d)) if dz else (dx*(18-d),u)
    def W(s,b,l,u,y,d=0,U=None,Y=None,D=None):
        a,c=s.na(l,u,d),s.na(l,u if U is None else U,d if D is None else D);s.B(b,min(a[0],c[0]),y,min(a[1],c[1]),max(a[0],c[0]),y if Y is None else Y,max(a[1],c[1]))
    def lado(s,l,passo):
        """a direção que anda ao longo da parede"""
        return ('east' if passo>0 else 'west') if l[1] else ('south' if passo>0 else 'north')
    def casco(s,F,teto,nerv,luz,pend,faixa):
        """paredes, arcos, cornija e abóbada com nervuras"""
        s.B('tijolos_'+F,-18,0,-18,18,0,18);s.B(teto,-18,12,-18,18,12,18)
        for l in LADOS_:
            s.W('tijolos_'+F,l,-18,1,0,18,11);s.W('placa_'+F,l,-18,1,0,18,1);s.W(faixa,l,-18,9,0,18,9)
            for u in(-15,-9,-3,3,9,15): # pilastras
                s.W('pilar_'+F,l,u,1,1,u,8)
            for u in(-12,-6,0,6,12): # arcos entre elas
                for k in(-1,1):
                    x,z=s.na(l,u+k*2,1);s.E(F,s.lado(l,k),x,8,z,alto=True)
                s.W('laje_'+F+'[type=top]',l,u-1,8,1,u+1,8)
            for k in(-1,1):s.W('tijolos_'+F,l,k*17,1,1,k*16,8)
            s.W('placa_'+F,l,-17,9,1,17,9)
        # a abóbada desce em três degraus até a cornija
        s.beirada(F,-17,10,-17,17,17,alto=True,fora=True);s.beirada(F,-16,11,-16,16,16,alto=True,fora=True)
        for k in(-17,17):s.B('tijolos_'+F,k,11,-17,k,11,17);s.B('tijolos_'+F,-17,11,k,17,11,k)
        for k in(-9,9): # nervuras que cruzam o teto de coluna a coluna
            s.B(nerv,k,11,-15,k,11,15);s.B(nerv,-15,11,k,15,11,k)
        s.B(nerv,-9,11,0,9,11,0);s.B(nerv,0,11,-9,0,11,9);s.disco('entalhado_'+F,11,2);s.B(luz,-1,11,-1,1,11,1);s.B('entalhado_'+F,0,11,0)
        for x,z in((-4,-4),(4,-4),(-4,4),(4,4)):s.pendura(pend,x,11,z,1)
        for x,z in((-13,-13),(13,-13),(-13,13),(13,13)):s.pendura(pend,x,11,z,2)
    def piso(s,f,r=13):
        """desenho simétrico nas oito direções: f recebe a maior e a menor distância aos eixos, e o raio"""
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                a,b=max(abs(x),abs(z)),min(abs(x),abs(z));q=f(a,b,math.hypot(a,b))
                if q:s.B(q,x,0,z)
    def beirada_(s,b,r):
        for k in(-r,r):s.B(b,-r,0,k,r,0,k);s.B(b,k,0,-r,k,0,r)
    def colunas(s,F,base,fogo):
        for sx in(-1,1):
            for sz in(-1,1):
                x,z=sx*9,sz*9;s.P(F,x,1,z,10)
                for dx,dz,f in((1,0,'west'),(-1,0,'east'),(0,1,'north'),(0,-1,'south')):s.E(F,f,x+dx,1,z+dz);s.E(F,f,x+dx,10,z+dz,alto=True)
                s.B(base,x,0,z)
    def canto(s,F,est,ban,fogo):
        """uma estátua em cada canto, no alto de um pedestal, com dois estandartes"""
        for sx in(-1,1):
            for sz in(-1,1):
                f='north' if sz>0 else 'south'
                x,z=sx*15,sz*15;s.B('entalhado_'+F,x,1,z);s.B(est+f'[facing={f}]',x,2,z);s.E(F,'south' if sz>0 else 'north',x,1,z-sz);s.E(F,'east' if sx>0 else 'west',x-sx,1,z);s.B(fogo,x-sx,1,z-sz)
        for l in LADOS_:
            for u in(-9,-3,3,9):
                x,z=s.na(l,u,2);s.bandeira(ban,OP[l[2]],x,8,z,3)
    def nichos(s,f):
        for l in LADOS_:
            for i,u in enumerate((-12,-6,0,6,12)):f(l,u,i)
@casa_('masmorra_calabouco')
def _(o):
    o.__class__=Sala;F='aco';o.casco(F,'deepslate_tiles','polished_deepslate','verdant_froglight','lampiao_cristal','entalhado_aco')
    # chão: rosácea de placas dentro de um quadrado, com o ralo no meio
    o.B('placa_aco',-15,0,-15,15,0,15);o.beirada_('polished_deepslate',14);o.piso(lambda a,b,d:'entalhado_aco' if d<1.6 else 'placa_aco' if d<4.5 else 'tijolos_jade' if d<5.5 or 11.5<=d<12.5 else ('polished_deepslate' if b<=1 or a-b<=1 else 'tijolos_aco') if d<11.5 else None)
    o.colunas(F,'entalhado_aco',None);o.canto(F,'estatua_sombria','verde','braseiro_alma')
    # celas com grade: em cada uma alguém que não saiu
    R_=o.r_
    def cela(l,u,i):
        o.W('deepslate_tiles',l,u-1,1,0,u+1,7);o.W('iron_bars',l,u-1,2,1,u+1,7);o.W('placa_aco',l,u-1,1,1,u+1,1)
        o.W('chain',l,u+(1 if i%2 else -1),6,2,Y=7);o.W('lampiao_cristal[hanging=true]',l,u+(1 if i%2 else -1),5,2)
        if i%2==0:x,z=o.na(l,u,2);o.B(('skeleton_skull','cobweb','urna_jade')[i//2%3],x,1,z)
    o.nichos(cela)
    for x,z in((-16,-6),(16,6),(-6,16),(6,-16),(16,-12),(-16,12)):o.B('cobweb',x,8,z)
@casa_('masmorra_fornalha')
def _(o):
    o.__class__=Sala;F='fornalha';o.casco(F,'polished_blackstone_bricks','chiseled_polished_blackstone','shroomlight','lampiao_ouro','entalhado_fornalha')
    # chão: a brasa corre em raios do centro até as paredes
    o.B('polished_blackstone_bricks',-15,0,-15,15,0,15);o.beirada_('placa_fornalha',14);o.piso(lambda a,b,d:'entalhado_fornalha' if d<2.5 else 'brasa_viva' if d<3.5 else 'gilded_blackstone' if 7.5<=d<8.5 or 11.5<=d<12.5 else ('placa_fornalha' if a-b<=2 else 'polished_blackstone') if d<11.5 else None)
    for k in range(4,17):
        for x,z in((k,0),(-k,0),(0,k),(0,-k)):o.B('brasa_viva' if k%4 else 'entalhado_fornalha',x,0,z)
    o.colunas(F,'shroomlight',None);o.canto(F,'estatua_lamina','rubro','braseiro')
    # quedas de lava atrás do vidro, e forjas entre elas
    def boca(l,u,i):
        if i%2==0:
            o.W('polished_blackstone_bricks',l,u-1,1,1,u+1,1);o.W('orange_stained_glass',l,u-1,2,1,u+1,7);o.W('lava',l,u-1,2,0,u+1,7)
        else:
            o.W('polished_blackstone_bricks',l,u-1,1,0,u+1,7);o.W('brasa_viva',l,u,2,0,u,6);x,z=o.na(l,u,1);o.B(f'blast_furnace[facing={OP[l[2]]},lit=true]',x,1,z);o.W('chain',l,u,5,1,Y=7);o.W('lampiao_rubro[hanging=true]',l,u,4,1);o.W('anvil[facing='+OP[l[2]]+']',l,u+1,1,1);o.W('barrel[facing=up]',l,u-1,1,1)
    o.nichos(boca)
@casa_('masmorra_gelida')
def _(o):
    o.__class__=Sala;F='glacial';o.casco(F,'packed_ice','blue_ice','sea_lantern','lampiao_cristal','entalhado_glacial')
    # chão: um floco de neve de gelo azul sobre placas claras
    o.B('placa_glacial',-15,0,-15,15,0,15);o.beirada_('chao_cristal',14);o.piso(lambda a,b,d:'entalhado_glacial' if d<1.1 else 'chao_cristal' if d<11.8 and (b==0 or a==b or 5<a<9 and b==a-5 or 8<a<12 and b==a-8) else 'chao_cristal' if 12.4<=d<13.4 else 'tijolos_glacial' if d<4.5 and d>=3.5 else None)
    o.colunas(F,'blue_ice',None);o.canto(F,'estatua_lamina','azul','braseiro_alma')
    # nichos de gelo com alguém preso dentro, e cascatas congeladas
    def gelo(l,u,i):
        o.W('blue_ice',l,u-1,1,0,u+1,7)
        if i%2==0:
            o.W('light_blue_stained_glass',l,u-1,2,1,u+1,6);o.W('placa_glacial',l,u-1,1,1,u+1,1);o.W('placa_glacial',l,u-1,7,1,u+1,7);o.W('sea_lantern',l,u,3,0,u,5)
        else:
            for k,h in((-1,3),(0,5),(1,2)):o.W('packed_ice',l,u+k,8-h,1,u+k,7)
            o.W('snow_block',l,u-1,1,1,u+1,1);o.W('snow[layers=5]',l,u-1,2,1,u+1,2);o.W('snow[layers=3]',l,u-1,1,2,u+1,1)
    o.nichos(gelo)
    # estalactites, só onde não há luta embaixo
    for x,z,h in((-13,-5,2),(-12,6,3),(13,3,3),(12,-7,2),(5,13,3),(-6,12,2),(7,-13,2),(-4,-13,3),(-14,0,2),(14,-1,2)):
        o.B('packed_ice',x,11-h+1,z,x,11,z);o.B('blue_ice',x,11,z)
        for a,b in((1,0),(0,1)):o.B('packed_ice',x+a,11,z+b)
@casa_('masmorra_vazia')
def _(o):
    o.__class__=Sala;F='umbra';o.casco(F,'obsidian','crying_obsidian','pearlescent_froglight','lampiao_cristal','entalhado_umbra')
    # chão: um olho aberto no meio do nada
    o.B('tijolos_umbra',-15,0,-15,15,0,15);o.beirada_('obsidian',14);o.piso(lambda a,b,d:'placa_umbra' if d<13 else None)
    for x in range(-13,14):
        c=round(7*math.cos(x/13*math.pi/2))
        for z in range(-c+1,c):o.B('polished_blackstone',x,0,z)
        for q in(-1,1):
            o.B('amethyst_block',x,0,q*c)
            for k in(1,2,3):o.B('crying_obsidian',x,0,q*(c+k+1)) if x%4==0 and abs(x)<11 and k<3 else None # os cílios
    o.piso(lambda a,b,d:'pearlescent_froglight' if d<1.6 else 'obsidian' if d<3.4 else 'crying_obsidian' if d<4.5 else 'amethyst_block' if d<5.5 else None,6)
    o.colunas(F,'pearlescent_froglight',None);o.canto(F,'estatua_sombria','roxo','braseiro_alma')
    # janelas para o vazio: vitral com luz por trás, e fendas com pedras que flutuam
    def fenda(l,u,i):
        if i%2==0:
            o.W('pearlescent_froglight',l,u-1,2,0,u+1,7);o.W('vitral_roxo',l,u-1,2,1,u+1,7);o.W('placa_umbra',l,u-1,1,1,u+1,1);o.W('crying_obsidian',l,u,4,1,u,5)
        else:
            o.W('black_concrete',l,u-1,1,0,u+1,7);o.W('amethyst_block',l,u,1,1);o.W('amethyst_cluster[facing=up]',l,u,2,1);o.W('end_stone_bricks',l,u-1,5,1);o.W('end_stone',l,u+1,3,1);o.W('end_rod[facing=down]',l,u-1,4,1);o.W('end_rod[facing=up]',l,u+1,4,1)
    o.nichos(fenda)
PV['arena_duelo']=dict(PV['masmorra_calabouco'],bicho='')
@casa_('arena_duelo')
def _(o):
    """arena de duelo (5.1): mármore e ouro, metade azul e metade rubra"""
    o.__class__=Sala;F='marmore';o.casco(F,'smooth_quartz','gold_block','ochre_froglight','lampiao_ouro','entalhado_marmore')
    o.B('placa_marmore',-15,0,-15,15,0,15);o.beirada_('gold_block',14)
    for x in range(-13,14):
        for z in range(-13,14):
            d=math.hypot(x,z);lado='azul' if x<0 else 'rubro'
            cor={'azul':('light_blue_terracotta','lapis_block','tijolos_glacial'),'rubro':('red_terracotta','redstone_block','tijolos_carmim')}[lado]
            if d<1.6:q='ochre_froglight'
            elif d<5.5:q='gold_block' if abs(abs(x)-abs(z))==0 or 4.6<=d else 'entalhado_marmore' if d<2.6 else 'tijolos_marmore'
            elif math.hypot(abs(x)-11,z)<1.6:q=cor[1]
            elif math.hypot(abs(x)-11,z)<2.9:q='gold_block'
            elif 11.5<=d<12.6:q='gold_block'
            elif x==0:q='tijolos_marmore'
            elif d<11.5:q=cor[2] if (x+z)%2 else cor[0]
            else:q=None
            if q:o.B(q,x,0,z)
    o.colunas(F,'gold_block',None);o.canto(F,'estatua_lamina','rubro','braseiro')
    # tribunas: bancos com luz por trás e, no meio de cada parede, um troféu
    def tribuna(l,u,i):
        lado='lapis_block' if l[0]<0 else 'redstone_block' if l[0]>0 else 'gold_block'
        o.W('smooth_quartz',l,u-1,1,0,u+1,7)
        if i%2==0:
            o.W(lado,l,u-1,2,0,u+1,2);o.W('ochre_froglight',l,u,7)
            x,z=o.na(l,u,0);o.B('air',x,3,z,x,6,z);o.B(f'estatua_lamina[facing={OP[l[2]]}]',x,3,z)
        else:
            o.W('vitral_roxo' if l[1] else ('light_blue_stained_glass' if l[0]<0 else 'red_stained_glass'),l,u-1,2,0,u+1,7);o.W('entalhado_marmore',l,u,4,0,u,5)
    o.nichos(tribuna)
# ---------- a campanha (6.0) ----------
for _k in('forja','cidade','espelho','coracao'):PV['historia_'+_k]=dict(PV['masmorra_calabouco'],bicho='')
CORF={(0,-1):('lapis_block','light_blue_stained_glass','vitral_azul'),(1,0):('redstone_block','red_stained_glass','vitral_rubro'),(0,1):('gold_block','yellow_stained_glass','vitral_ambar'),(-1,0):('amethyst_block','purple_stained_glass','vitral_roxo')}
@casa_('historia_forja')
def _(o):
    """a oficina do Forjador: quatro fornalhas de cores diferentes, apagadas"""
    o.__class__=Sala;F='ferrugem';o.casco(F,'exposed_copper','oxidized_cut_copper','shroomlight','lampiao_ouro','entalhado_ferrugem')
    o.B('placa_ferrugem',-15,0,-15,15,0,15);o.beirada_('oxidized_cut_copper',14);o.piso(lambda a,b,d:'entalhado_ferrugem' if d<1.6 else 'exposed_cut_copper' if d<3.6 else 'oxidized_cut_copper' if d<4.6 or 12<=d<13 else ('tijolos_ferrugem' if a-b<=1 else 'polished_blackstone') if d<12 else None)
    o.colunas(F,'oxidized_cut_copper',None);o.canto(F,'estatua_lamina','rubro','braseiro')
    for(dx,dz),(cor,vid,_v) in CORF.items(): # um caminho da cor de cada fornalha, do meio até ela
        for k in range(4,10):o.B(cor if k%2 else 'tijolos_ferrugem',dx*k,0,dz*k)
        x,z=dx*12,dz*12;a,b=(1,0) if dz else (0,1)
        o.B('placa_ferrugem',x-a,0,z-b,x+a,0,z+b);o.B(cor,x,0,z)
        o.B(f'blast_furnace[facing={o.dentro(x,z)},lit=false]',x,1,z);o.B('entalhado_ferrugem',x,2,z);o.B(vid,x,3,z);o.B(cor,x,4,z)
        for k in(-1,1):o.B('muro_ferrugem',x+a*k,1,z+b*k);o.B('lampiao_ouro',x+a*k,2,z+b*k)
    def oficina(l,u,i):
        q=OP[l[2]]
        if u==0:o.W('exposed_copper',l,-1,1,0,1,7);o.W(CORF[(l[0],l[1])][2],l,-1,2,0,1,6);return
        if i%2==0:
            o.W('polished_blackstone_bricks',l,u-1,1,0,u+1,7);x,z=o.na(l,u,1);o.B(f'anvil[facing={o.lado(l,1)}]',x,1,z);o.W('chain',l,u-1,5,1,Y=7);o.W('chain',l,u+1,6,1,Y=7);o.W('lampiao_rubro[hanging=true]',l,u-1,4,1);o.W('barrel[facing=up]',l,u+1,1,1)
        else:
            o.W('tijolos_ferrugem',l,u-1,1,0,u+1,7);x,z=o.na(l,u,0);o.B('air',x,3,z,x,6,z);o.B(f'estatua_lamina[facing={q}]',x,3,z);o.W('oxidized_cut_copper',l,u-1,2,0,u+1,2);o.W('smithing_table',l,u-1,1,1);o.W('lampiao_ouro',l,u+1,1,1)
    o.nichos(oficina)
@casa_('historia_cidade')
def _(o):
    """a praça de uma cidade que está sendo lembrada: fachadas em volta, algumas ainda pela metade"""
    o.__class__=Sala;F='ferrugem';o.casco(F,'blue_terracotta','dark_oak_planks','pearlescent_froglight','lampiao_ouro','dark_oak_planks')
    for x in range(-15,16):
        for z in range(-15,16):
            d=math.hypot(x,z);r=(x*7+z*13)%11
            o.B('entalhado_marmore' if d<1.4 else 'placa_marmore' if d<2.6 else 'tijolos_marmore' if d<3.6 else 'placa_ferrugem' if 8.5<=d<9.5 else 'stone_bricks' if min(abs(x),abs(z))<=1 else ('cobblestone','andesite','mossy_cobblestone')[0 if r<7 else 1 if r<10 else 2],x,0,z)
    o.beirada_('stone_bricks',14);o.colunas(F,'entalhado_ferrugem',None)
    for sx in(-1,1): # canteiros com árvore nos cantos
        for sz in(-1,1):
            x,z=sx*14,sz*14;o.B('stone_brick_wall',x-1,1,z-1,x+1,1,z+1);o.B('coarse_dirt',x,1,z);o.B('oak_log',x,2,z,x,4,z)
            o.B('azalea_leaves',x-1,4,z-1,x+1,5,z+1);o.B('flowering_azalea_leaves',x,6,z);o.B('oak_log',x,2,z,x,4,z)
    PAR=(('white_terracotta','spruce'),('terracotta','dark_oak'),('light_gray_terracotta','oak'),('orange_terracotta','spruce'),('yellow_terracotta','dark_oak'))
    def fachada(l,u,i):
        q=OP[l[2]];p,m=PAR[(i+abs(l[0])*2+max(0,l[1]))%5];some=(i*3+l[0]*5+l[1]*7)%6==0
        o.W(p,l,u-1,1,0,u+1,7);o.W(m+'_planks',l,u-1,4,0,u+1,4)
        if u==0:
            o.W('bell[attachment=ceiling]',l,0,6,1) if l==LADOS_[0] else None;x,z=o.na(l,0,0);o.B(f'{m}_door[facing={l[2]},half=lower]',x,1,z);o.B(f'{m}_door[facing={l[2]},half=upper]',x,2,z);o.W(m+'_slab[type=bottom]',l,-1,4,1,1,4);o.W('lampiao_ouro[hanging=true]',l,1,3,1);o.W('vitral_ambar',l,0,6,0);return
        if some: # esta ainda não voltou: só o contorno, cheio de névoa
            o.W('white_stained_glass',l,u-1,1,0,u+1,7);o.W('light_gray_stained_glass',l,u,2,0,u,6);return
        o.W('glass_pane' if i%2 else 'vitral_ambar',l,u,2,0);o.W('shroomlight',l,u,6,0);o.W('orange_stained_glass',l,u,5,0)
        o.W(('barrel[facing=up]','flowering_azalea','hay_block','composter','smoker[facing=%s]'%q)[(i+l[0]+1)%5],l,u+1,1,1);o.W(m+'_trapdoor[facing=%s,open=true,half=bottom]'%q,l,u-1,2,1);o.W(m+'_trapdoor[facing=%s,open=true,half=bottom]'%q,l,u+1,2,1)
        o.W(m+'_slab[type=top]',l,u-1,3,1,u+1,3);o.W('potted_red_tulip' if i%2 else 'potted_cornflower',l,u,5,1) if False else None
    o.nichos(fachada)
@casa_('historia_espelho')
def _(o):
    """dois lados da mesma sala: um de prata, outro já enferrujado"""
    o.__class__=Sala;F='glacial';o.casco(F,'smooth_quartz','iron_block','sea_lantern','lampiao_cristal','entalhado_glacial')
    for x in range(-15,16):
        for z in range(-15,16):
            d=math.hypot(x,z);f=x<0
            if d<1.6:q='sea_lantern'
            elif abs(x)==0:q='iron_block'
            elif 4.4<=d<5.4 or 10.4<=d<11.4:q='oxidized_cut_copper' if f else 'iron_block'
            elif abs(abs(x)-abs(z))==0 and d<11:q='entalhado_ferrugem' if f else 'entalhado_glacial'
            elif d<11:q='tijolos_ferrugem' if f else 'chao_cristal'
            else:q='placa_ferrugem' if f else 'placa_glacial'
            o.B(q,x,0,z)
    o.colunas(F,'iron_block',None)
    for sz in(-1,1): # as colunas do lado de cá já enferrujaram
        o.P('ferrugem',-9,1,sz*9,10);o.B('entalhado_ferrugem',-9,0,sz*9)
        for dx,dz,f in((1,0,'west'),(-1,0,'east'),(0,1,'north'),(0,-1,'south')):o.E('ferrugem',f,-9+dx,1,sz*9+dz);o.E('ferrugem',f,-9+dx,10,sz*9+dz,alto=True)
    o.canto(F,'estatua_lamina','azul','braseiro_alma')
    def espelho(l,u,i):
        f=l[0]<0 or l[1] and u<0
        o.W('tijolos_ferrugem' if f else 'tijolos_glacial',l,u-1,1,0,u+1,7)
        if i%2==0:
            o.W('oxidized_cut_copper' if f else 'gold_block',l,u-1,1,1,u+1,1);o.W('oxidized_cut_copper' if f else 'gold_block',l,u-1,7,1,u+1,7)
            o.W('orange_terracotta' if f else 'light_blue_concrete_powder',l,u-1,2,0,u+1,6);o.W('light_gray_stained_glass' if f else 'glass',l,u-1,2,1,u+1,6)
            if not f:o.W('sea_lantern',l,u,4,0)
        else:
            x,z=o.na(l,u,0);o.B('air',x,3,z,x,6,z);o.B(f'estatua_lamina[facing={OP[l[2]]}]',x,3,z);o.W('iron_block',l,u-1,2,0,u+1,2)
    o.nichos(espelho)
@casa_('historia_coracao')
def _(o):
    """onde ficam as lâminas que ninguém lembra: um cemitério de espadas com um coração em brasa"""
    o.__class__=Sala;F='ferrugem';o.casco(F,'black_concrete','oxidized_copper','ochre_froglight','lampiao_rubro','brasa_viva')
    for x in range(-15,16):
        for z in range(-15,16):
            d=math.hypot(x,z);g=math.atan2(z,x);v=abs(math.sin(g*4+d*.32))
            q='brasa_viva' if d<1.6 else 'entalhado_ferrugem' if d<2.8 else 'brasa_viva' if v<.13 and d<13.6 else 'oxidized_cut_copper' if 6<=d<7 or 12.6<=d<13.6 else 'weathered_cut_copper' if v<.4 else 'tijolos_ferrugem' if d<12.6 else 'placa_ferrugem'
            o.B(q,x,0,z)
    o.colunas(F,'brasa_viva',None);o.canto(F,'estatua_sombria','rubro','braseiro')
    def tumulo(l,u,i):
        q=OP[l[2]]
        o.W('black_concrete',l,u-1,1,0,u+1,7)
        if i%2==0:
            o.W('oxidized_copper',l,u-1,1,0,u+1,2)
            for k in(-1,0,1):x,z=o.na(l,u+k,0);o.B(f'estatua_lamina[facing={q}]',x,3,z)
            o.W('chain',l,u,7,1,Y=7);o.W('weathered_cut_copper',l,u-1,1,1,u+1,1)
        else:
            o.W('brasa_viva',l,u,1,0,u,7);o.W('tijolos_ferrugem',l,u-1,1,0,Y=7);o.W('tijolos_ferrugem',l,u+1,1,0,Y=7);o.W('oxidized_copper',l,u,4,0);o.W('chain',l,u-1,4,1,Y=7);o.W('chain',l,u+1,5,1,Y=7)
    o.nichos(tumulo)
    for x,z,h in((-13,-5,3),(-12,6,4),(13,3,4),(12,-7,3),(5,13,4),(-6,12,3),(7,-13,3),(-4,-13,4)):o.B('chain',x,12-h,z,x,11,z);o.B('lampiao_rubro[hanging=true]',x,11-h,z)
# ---------- vilas ----------
VE=dict(planicie=('telha_rubra','white_terracotta','ambar','azul','aco'),neve=('telha_azul','white_terracotta','azul','azul','glacial'),deserto=('telha_dourada','smooth_sandstone','ambar','azul','farao'),savana=('telha_rubra','white_terracotta','ambar','verde','aco'),taiga=('telha_escura','stripped_spruce_wood','azul','verde','aco'),pantano=('telha_verde','packed_mud','ambar','verde','jade'),selva=('telha_verde','stripped_jungle_wood','ambar','verde','jade'),cerejeira=('telha_roxa','white_concrete','roxo','roxo','carmim'))
_TV={'lantern':'lampiao_ouro','soul_lantern':'lampiao_cristal','purpur_block':'telhas_{T}','purpur_stairs':'escada_telha_{T}','purpur_pillar':'tijolos_{F}','purple_stained_glass_pane':'vitral_roxo','light_blue_stained_glass_pane':'vitral_azul','yellow_stained_glass_pane':'vitral_ambar'}
class ObraVila(Casa):
    def __init__(s,k,r):Casa.__init__(s,k,r,'vila'+str(r))
    def B(s,b,x,y,z,X=None,Y=None,Z=None):
        n,q,e=b.partition('[')
        if n in _TV:b=_TV[n].format(T=s.k['x'][0][6:],F=s.k['x'][4])+q+e
        Casa.B(s,b,x,y,z,X,Y,Z)
    def casa(s,w,d,alto=3,parede='{t}',canto='{l}',base='{p}',janela='glass_pane'):
        """casa de vila: embasamento, vigas aparentes, reboco, janelas com veneziana e telhado de telha"""
        T,R_,V,Bn,F=s.k['x'];L=s.k['l'];rebo=R_ if parede=='{t}' else parede;j=janela if janela!='glass_pane' else 'glass_pane';log=L.endswith('_log');ax=lambda a:'{l}'+(f'[axis={a}]' if log else '')
        s.B('air',-w-1,1,-d-1,w+1,alto+d+4,d+1);s.B(base,-w,0,-d,w,0,d);s.B('{t}',-w+1,0,-d+1,w-1,0,d-1);s.B(base,-w,1,-d,w,1,d);s.B(rebo,-w,2,-d,w,alto,d);s.B('air',-w+1,1,-d+1,w-1,alto,d-1)
        pedra=canto=='{p}' or parede=='{p}'
        for x in(-w,w):
            for z in(-d,d):s.B('tijolos_'+F if pedra else canto,x,1,z,x,alto,z)
        if not pedra:
            for z in(-d,d):s.B(ax('x'),-w+1,alto,z,w-1,alto,z)
            for x in(-w,w):s.B(ax('z'),x,alto,-d+1,x,alto,d-1)
        else:
            for z in(-d,d):s.B('tijolos_'+F,-w+1,alto,z,w-1,alto,z)
        tr=s.k['d'].replace('_door','_trapdoor')
        for x in(-w+2,w-2):
            for z,f in((-d,'north'),(d,'south')):
                s.B(j,x,2,z);s.B(tr+f'[facing={f},open=true,half=bottom]',x-1,2,z+(-1 if z<0 else 1)) if abs(x-1)>1 or z>0 else None;s.B(tr+f'[facing={f},open=true,half=bottom]',x+1,2,z+(-1 if z<0 else 1)) if abs(x+1)>1 or z>0 else None
                s.B('flowering_azalea' if (x+z)%2 else 'azalea',x,1,z+(-1 if z<0 else 1)) if z<0 and abs(x)>1 else None
        for x,f in((-w,'west'),(w,'east')):s.B(j,x,2,0);s.B(j,x,2,1);s.B(tr+f'[facing={f},open=true,half=bottom]',x+(-1 if x<0 else 1),2,-1);s.B(tr+f'[facing={f},open=true,half=bottom]',x+(-1 if x<0 else 1),2,2)
        y=s.telhado(T,-w,w,-d,d,alto+1,'x',1,rebo)
        for x in(-w,w):s.B('vitral_'+V,x,alto+2,0)
        s.B(ax('x'),-w+1,alto+d,0,w-1,alto+d,0) if d>2 else None
        s.porta(0,-d);s.B('{q}[facing=south]',0,0,-d-1);s.pendura('lampiao_ouro',0,alto+d-1,0,max(0,d-3))
        if w>3 or alto>3:# varandinha com frontão sobre a porta
            for x in(-1,1):s.B('{c}',x,1,-d-1,x,alto,-d-1)
            s.E(T,'east',-2,alto+1,-d-1,-2,-d);s.E(T,'west',2,alto+1,-d-1,2,-d);s.E(T,'east',-1,alto+2,-d-1,-1,-d+1);s.E(T,'west',1,alto+2,-d-1,1,-d+1);s.B('telhas_'+T[6:],0,alto+3,-d-1,0,alto+3,-d+2);s.J(T,0,alto+4,-d-1,0,-d+2)
            for x,q,z in((-2,1,-d),(2,1,-d),(-1,2,-d+1),(1,2,-d+1)):s.B('telhas_'+T[6:],x,alto+q,z)
            s.B(rebo,-1,alto+1,-d,1,alto+1,-d);s.B('vitral_'+V,0,alto+2,-d);s.pendura('lampiao_ouro',0,alto+1,-d-1,0)
        else:
            for x in(-1,1):s.B('muro_'+F,x,1,-d-1);s.B('lampiao_ouro',x,2,-d-1)
        s.B('tijolos_'+F,0,3,-d) if alto>3 else None
        if not pedra or w>4 and parede!='{p}':s.B('bricks',w-1,alto+2,d-2,w-1,alto+d+1,d-2);s.B('brick_wall',w-1,alto+d+2,d-2)
    def porta(s,x,z):Obra_.porta(s,x,z)
    def cama(s,x,z):Obra_.cama(s,x,z)
Obra_=Obra
def _mini(o,T,x0,x1,z0,z1,y,n):o.pagode(T,x0,x1,z0,z1,y,n)
def praca2(k):
    o=ObraVila(k,9);T,Rb,V,Bn,F=k['x'];o.limpa(9,20);o.mosaico(0,9,[(1,'entalhado_'+F,None),(5,'placa_'+F,'{p}'),(6,'tijolos_'+F,None),(8,'{p}','tijolos_'+F),(9,'{p}',None)])
    # fonte em degraus com a grande espada
    o.aro(F,1,4);o.disco('placa_'+F,1,3);o.disco('tijolos_'+F,2,2);o.aro(F,2,3);o.disco('placa_'+F,2,2);o.disco('polished_blackstone',3,1)
    o.B('placa_marmore',-1,4,0,1,11,0);o.B('sea_lantern',0,5,0,0,10,0);o.E('marmore','east',-1,4,0,alto=True);o.E('marmore','west',1,4,0,alto=True);o.B('telhas_dourada',-3,12,0,3,12,0);o.B('gold_block',-3,11,0);o.B('gold_block',3,11,0);o.B('amethyst_block',0,12,0);o.B('tijolos_carmim',0,13,0,0,15,0);o.B('gold_block',0,16,0);o.B('amethyst_cluster[facing=up]',0,17,0)
    for s in(-1,1):
        for z in(-6,6):o.P(F,s*6,1,z,4);o.B('braseiro',s*6,5,z);o.bandeira(Bn,'north' if z<0 else 'south',s*6,4,z+(-1 if z<0 else 1),2)
        o.B('{t}',s*7,1,-1,s*7,1,1) if 0 else o.E(F,'east' if s>0 else 'west',s*7,1,-1,s*7,1)
    for x,z in((-3,-7),(3,-7),(-3,7),(3,7)):o.B('grass_block',x,0,z);o.B('flowering_azalea',x,1,z)
    o.B('bell[attachment=floor,facing=north]',5,1,-3);return o,0
def poste2(k):
    o=ObraVila(k,1);F=k['x'][4];o.B('air',-1,1,-1,1,5,1);o.B('{p}',-1,0,-1,1,0,1);o.B('muro_'+F,0,1,0);o.B('{c}',0,2,0,0,3,0);o.B('{l}',0,4,0);o.B('{c}',-1,4,0);o.B('{c}',1,4,0);o.pendura('lampiao_ouro',-1,3,0);o.pendura('lampiao_ouro',1,3,0);o.J(k['x'][0],0,5,0);return o,0
def poco2(k):
    o=ObraVila(k,3);T,Rb,V,Bn,F=k['x'];o.B('air',-3,1,-3,3,8,3);o.B('{p}',-2,0,-2,2,0,2);o.B('{p}',-1,-6,-1,1,0,1);o.B('tijolos_'+F,-1,1,-1,1,1,1);o.B('water',0,-5,0,0,0,0);o.B('air',0,1,0)
    for x in(-1,1):
        for z in(-1,1):o.B('{c}',x,2,z,x,3,z)
    o.pagode(T,-2,2,-2,2,4,2);o.B('telhas_'+T[6:],0,6,0);o.B('lightning_rod',0,7,0);o.B('chain',0,2,0,0,4,0);o.B('potted_poppy',2,1,2);o.B('flowering_azalea',-2,1,2);return o,0
def portao2(k):
    o=ObraVila(k,4);T,Rb,V,Bn,F=k['x']
    for x in(-3,3):
        o.B('tijolos_'+F,x-1,-3,-1,x+1,5,1);o.B('entalhado_'+F,x,3,-1);o.B('entalhado_'+F,x,3,1);o.pagode(T,x-2,x+2,-2,2,6,3);o.bandeira(Bn,'north',x,5,-2,2);o.bandeira(Bn,'south',x,5,2,2)
    o.B('air',-1,1,-1,1,4,1);o.E(F,'west',-1,4,0,alto=True);o.E(F,'east',1,4,0,alto=True);o.B('tijolos_'+F,-1,5,-1,1,5,1);o.B('entalhado_'+F,0,5,-1);o.B('entalhado_'+F,0,5,1)
    o.J(T,0,6,-1,0,1)
    o.pendura('lampiao_ouro',0,4,0);return o,0
def vigia2(k):
    o,g=NOVAS21['vigia'](k);T,Rb,V,Bn,F=k['x'];H=11;o.B('air',-3,H+4,-3,3,H+6,3);o.pagode(T,-4,4,-4,4,H+4,4);o.B('telhas_'+T[6:],0,H+8,0);o.B('lightning_rod',0,H+9,0);o.bandeira(Bn,'north',0,H-1,-3,3);o.B(Rb,-1,4,-2,1,9,-2);o.B('glass_pane',0,5,-2);return o,g
def torre2(k):
    o,g=torre(k);T,Rb,V,Bn,F=k['x'];o.B('entalhado_'+F,0,3,-3);o.bandeira(Bn,'north',-2,7,-4,2);o.bandeira(Bn,'north',2,7,-4,2);return o,g
def moinho2(k):
    o=ObraVila(k,4);T,Rb,V,Bn,F=k['x'];o.limpa(5,17);o.disco('{p}',0,4);o.disco('{t}',0,2);o.cilindro('tijolos_'+F,3,1,3);o.cilindro(Rb,3,4,9);o.disco('{t}',4,2);o.anel('{l}',4,3);o.anel('{l}',9,3)
    o.oito(lambda x,z,i:o.B('{l}',x,5,z,x,8,z),3,4,.5);o.cone(T,4,10,6)
    for a,b in((1,0),(-1,0)):o.B('vitral_'+V,a*3,6,b,a*3,7,b)
    o.B('{l}'+('[axis=z]' if k['l'].endswith('_log') else ''),0,8,-4);o.B('entalhado_'+F,0,8,-5)
    for a,b in((1,0),(0,1),(-1,0),(0,-1)):# quatro pás retas com pano de um lado só
        for t in range(1,6):o.B('{c}',a*t,8+b*t,-5);o.B('white_wool',a*t-b,8+b*t+a,-5) if t>1 else None
    o.porta(0,-3);o.B('entalhado_'+F,0,3,-3);o.B('{q}[facing=south]',0,0,-4)
    o.B('hay_block',-2,1,1);o.B('hay_block',2,1,1);o.B('composter',2,1,0);o.B('barrel[facing=up]',1,1,2);o.cama(0,2);o.pendura('lampiao_ouro',0,3,0);o.baus=[[-2,1,0]];return o,1
def curral2(k):
    o,g=NOVAS21['curral'](k);T,Rb,V,Bn,F=k['x'];o.B('air',0,4,0,6,6,6)
    for z in(0,6):o.E(T,'south' if z<1 else 'north',0,4,z,6,z) if z else o.E(T,'south',0,4,0,6,0)
    for q,z,f in((5,1,'south'),(5,5,'north'),(6,2,'south'),(6,4,'north')):o.E(T,f,0,q,z,6,z)
    o.B('telhas_'+T[6:],0,7,3,6,7,3);o.J(T,0,8,3,6,3)
    for x in(1,5):o.B(Rb,x,4,1,x,4,5);o.B(Rb,x,5,2,x,5,4);o.B(Rb,x,6,3)
    return o,g
def horta2(k):
    o,g=horta(k);T,Rb,V,Bn,F=k['x']
    for x,z in((-4,-4),(4,-4),(-4,4)):o.B('{l}',x,1,z) if (x,z)!=(-4,-4) else None
    o.B('{c}',-1,1,4,-1,2,4);o.B('hay_block',-1,3,4);o.B('carved_pumpkin[facing=north]',-1,4,4);o.B('lampiao_ouro',4,2,-4);return o,g
def mercado2(k):
    o,g=NOVAS21['mercado'](k);T,Rb,V,Bn,F=k['x'];o.mosaico(0,2,[(1,'entalhado_'+F,None),(2,'placa_'+F,'tijolos_'+F)]);o.P(F,0,1,0,3);o.B('lampiao_ouro',0,4,0)
    return o,g
def vilas_novas(estilos,pecas):
    global Obra
    guarda=Obra;Obra=ObraVila
    try:
        for e,k in estilos.items():
            k=dict(k,x=VE[e],e=f'{M}:escada_{VE[e][0]}',s=f'{M}:laje_{VE[e][0]}')
            for n,f in pecas.items():
                o,g=f(k);a=PV[f'vila_{e}_{n}'];assert len(o.baus)==len(a['baus']),n;a.update(altura=o.h,baus=o.baus,blocos=o.bl,ops=o.ops);NOVAS['vila_'+e+'_'+n]=len(o.ops)//7
    finally:Obra=guarda
vilas_novas(ESTILO,{**_velhas,**NOVAS21,'praca':praca2,'poste':poste2,'poco':poco2,'portao':portao2,'vigia':vigia2,'torre':torre2,'mercado':mercado2,'moinho':moinho2,'curral':curral2,'horta':horta2})
def chao_(nome,b):
    """fecha o piso que as esferas vazadas abriram, senão os baús ficam no ar"""
    a=PV[nome];g={};q=a['ops']
    for i in range(0,len(q),7):
        if q[i+2]<=0<=q[i+5]:
            for x in range(q[i+1],q[i+4]+1):
                for z in range(q[i+3],q[i+6]+1):g[x,z]=q[i]
    if b not in a['blocos']:a['blocos'].append(b)
    ar=a['blocos'].index('air');a['ops']+=[v for (x,z),k in g.items() if k==ar for v in(a['blocos'].index(b),x,0,z,x,0,z)]
chao_('lobo_gelo','packed_ice');chao_('brasalume','crimson_nylium');chao_('rastejante_cristal',f'{M}:chao_cristal')
exec(open(os.path.dirname(os.path.abspath(__file__))+'/fortes.py',encoding='utf-8').read())
json.dump(PV,open(R+'plantas.json','w'),separators=(',',':'))
