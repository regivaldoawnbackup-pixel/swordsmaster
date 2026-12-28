# Raridades da 3.1: seis minérios, seis gemas, as pedras em seis raridades e as duas bancadas; usado por porta.py depois de tres.py
RAR=(('Comum','Common','c8ccd4'),('Incomum','Uncommon','5be06a'),('Raro','Rare','4fa3ff'),('Ultra Raro','Ultra Rare','b45cff'),('Lendário','Legendary','ffb92e'),('Mítico','Mythic','ff3d5e'))
FEM=('Comum','Incomum','Rara','Ultra Rara','Lendária','Mítica')
MET=('cinzanio','verdanio','azuranio','violanio','douranio','rubranio')
MNO=(('Cinzânio','Cinderium'),('Verdânio','Verdium'),('Azurânio','Azurium'),('Violânio','Violium'),('Dourânio','Dorium'),('Rubrânio','Rubrium'))
#        contorno, escuro, meio, claro, brilho
PAL=(('2c3038','6a707c','9aa1ae','c8ced8','f2f6fa'),('0c3a1c','1f8a3c','3cc65a','86f08e','e2ffe0'),('0c2460','1e55c4','3c8cf4','86c4ff','e6f6ff'),('2a0a54','6a22bc','a04cf0','d49aff','f6e6ff'),('5a2c04','c07410','f4ac24','ffd96a','fff8d0'),('4a0416','b01034','f4345a','ff8c9c','ffe8ec'))
_h=lambda c:tuple(int(c[i:i+2],16) for i in(0,2,4))+(255,)
for i,(a,b,_) in enumerate(RAR):nv(f'raridade.{i+1}',a,b)
nvs(('raridade.linha','◆ %s','◆ %s'),('aba.pedras','SwordMasters: Pedras e raridades','SwordMasters: Gems and rarities'))
# ---------- pedra de cada mundo, limpa, tirada dos minérios que já existem ----------
_le=lambda n:np.asarray(Image.open(AS+f'textures/block/minerio_{n}.png').convert('RGB')).astype(int)
def _limpa(l):
    p=np.stack([_le(n) for n in l]);o=np.zeros((16,16,3),int)
    for y in range(16):
        for x in range(16):
            c=[tuple(v) for v in p[:,y,x]];o[y,x]=max(set(c),key=c.count)
    return o
_ter=('terra','vento','agua','veneno','gelo','fogo','raio','sangue','luz','sombra')
_ped=_limpa(_ter);_ard=_limpa([n+'_profundo' for n in _ter]);_rr=random.Random(41)
def _troca(a,ruim):
    """Tampa o desenho antigo com pixels da própria pedra."""
    b=[(y,x) for y in range(16) for x in range(16) if not ruim[y,x]];o=a.copy()
    for y in range(16):
        for x in range(16):
            if ruim[y,x]:o[y,x]=a[_rr.choice(b)]
    return o
_fa,_fv=_le('astral'),_le('vazio');_dif=np.abs(_fa-_fv).sum(-1)>0
_fim=np.where((np.abs(_fa-np.array([222,224,166])).sum(-1)<=np.abs(_fv-np.array([222,224,166])).sum(-1))[...,None],_fa,_fv);_fim=_troca(_fim,np.abs(_fim-np.median(_fim.reshape(-1,3),0)).sum(-1)>90)
_ca=_le('caos');_inf=_troca(_ca,(_ca[...,2]>_ca[...,0]*.75)|(_ca.sum(-1)>330)|(_ca[...,0]<_ca[...,2]+25)|(_ca.sum(-1)<70))
PEDRA_LIMPA=dict(pedra=_ped,ardosia=_ard,nether=_inf,fim=_fim) # usado também por minerios.py
# pepitas de cada metal: k contorno, d escuro, m meio, l claro, w brilho
PEP=([['.kk.','kmlk','kdmk','.kk.'],['kkk.','kmlk','.kk.']],[['..k..','.klk.','kmlmk','.kdk.','..k..'],['.k.','klk','kmk','kdk','.k.']],[['.kkk','kwlk','klmk','kdk.','k...'],['.kk','klk','kdk','kk.']],[['..k.','.kwk','kldk','kmdk','.kk.'],['.k..','kwk.','kmdk','.kk.']],[['.k.k.','klklk','kmwmk','.kmk.','..k..'],['.kk.','kwlk','kmdk','.kk.']],[['k...k','kl.lk','kwmwk','.kmk.','..k..'],['.k.','kwk','kmk','kdk','.k.']])
LUG=((1,1),(9,0),(5,6),(11,7),(1,10),(8,11))
def minerio(base,i):
    o=base.copy();r=random.Random(77+i)
    for j,(x,y) in enumerate(LUG):
        f=PEP[i][j%2];x+=r.randint(0,1);y+=r.randint(0,1)
        for a,l in enumerate(f):
            for b,c in enumerate(l):
                if c!='.' and y+a<16 and x+b<16:
                    cor=PAL[i]['kdmlw'.index(c)];o[y+a,x+b]=(np.array(_h(cor)[:3])*.75+base[y+a,x+b]*.25 if c=='k' else _h(cor)[:3])
    return Image.fromarray(np.dstack([np.clip(o,0,255),np.full((16,16),255)]).astype(np.uint8))
MIN=[];_ferr=(1,2,2,3,3,3)
for i,m_ in enumerate(MET):
    a,b=MNO[i];base=(_ped,_ped,_ped,_inf,_fim,_fim)[i]
    for suf,t in (('',base),)+((('_profundo',_ard),) if i<3 else ()):
        n=f'minerio_{m_}{suf}';png(minerio(t,i),f'textures/block/{n}.png');MIN.append((n,_ferr[i]))
        pt[f'block.{M}.{n}'],en[f'block.{M}.{n}']=f'Minério de {a}'+(' de Ardósia' if suf else ''),('Deepslate ' if suf else '')+f'{b} Ore'
        w(f'assets/{M}/blockstates/{n}.json',{'variants':{'':{'model':f'{M}:block/{n}'}}});w(f'assets/{M}/models/block/{n}.json',{'parent':'minecraft:block/cube_all','textures':{'all':f'{M}:block/{n}'}});w(f'assets/{M}/models/item/{n}.json',{'parent':f'{M}:block/{n}'})
        silk={'type':'minecraft:item','name':f'{M}:{n}','conditions':[{'condition':'minecraft:match_tool','predicate':{'predicates':{'minecraft:enchantments':[{'enchantments':'minecraft:silk_touch','levels':{'min':1}}]}}}]}
        w(f'data/{M}/loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:alternatives','children':[silk,{'type':'minecraft:item','name':f'{M}:bruto_{m_}','functions':[{'function':'minecraft:apply_bonus','enchantment':'minecraft:fortune','formula':'minecraft:ore_drops'}]}]}]}]})
#          veios por pedaço, tamanho, camada de baixo, de cima
GER=((9,8,-20,110),(5,6,-60,40),(1.8,5,-60,-16),(3,5,10,110),(1.5,4,8,65),(.4,4,8,60))
ONDE=(('Mundo normal, da camada -20 à 110','Overworld, layers -20 to 110'),('Mundo normal, da camada -60 à 40','Overworld, layers -60 to 40'),('Mundo normal, da camada -60 à -16','Overworld, layers -60 to -16'),('Nether, da camada 10 à 110','Nether, layers 10 to 110'),('End, nas ilhas','The End, on the islands'),('End, nas ilhas, e é muito difícil de achar','The End, on the islands, and very hard to find'))
for i,(v,t,a,b) in enumerate(GER):
    m_=MET[i];st=lambda n:{'Name':f'{M}:minerio_{n}'};tg=lambda x:{'predicate_type':'minecraft:tag_match','tag':'minecraft:'+x}
    al=[{'target':tg('stone_ore_replaceables'),'state':st(m_)},{'target':tg('deepslate_ore_replaceables'),'state':st(m_+'_profundo')}] if i<3 else [{'target':tg('base_stone_nether'),'state':st(m_)}] if i==3 else [{'target':{'predicate_type':'minecraft:block_match','block':'minecraft:end_stone'},'state':st(m_)}]
    w(f'data/{M}/worldgen/configured_feature/veio_{m_}.json',{'type':'minecraft:ore','config':{'size':t,'discard_chance_on_air_exposure':0.0,'targets':al}})
    q=int(v);f=round((v-q)*100);cnt=q if not f else {'type':'minecraft:weighted_list','distribution':[{'weight':100-f,'data':q},{'weight':f,'data':q+1}]}
    w(f'data/{M}/worldgen/placed_feature/veio_{m_}.json',{'feature':f'{M}:veio_{m_}','placement':[{'type':'minecraft:count','count':cnt},{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':a},'max_inclusive':{'absolute':b}}},{'type':'minecraft:biome'}]})
def _mais(f,l):
    p=R+f;d=json.load(open(p));d['values']+=[x for x in l if x not in d['values']];json.dump(d,open(p,'w'),separators=(',',':'))
_mais('data/minecraft/tags/block/mineable/pickaxe.json',[f'{M}:{n}' for n,_ in MIN]+[f'{M}:bancada_criacao',f'{M}:bancada_infusao'])
for q,t in((1,'needs_stone_tool'),(2,'needs_iron_tool'),(3,'needs_diamond_tool')):_mais(f'data/minecraft/tags/block/{t}.json',[f'{M}:{n}' for n,k in MIN if k==q])
# ---------- itens ----------
SVG={};P_=ARTE['P']
for i,m_ in enumerate(MET):
    k,d,c,l,b_=('#'+x for x in PAL[i])
    SVG['bruto_'+m_]=P_('M6 11 L12 4 L20 5 L27 10 L29 19 L24 27 L14 29 L5 25 L2 17Z',c)+P_('M12 4 L20 5 L17 12 L10 13 L6 11Z',l)+P_('M17 12 L27 10 L29 19 L21 20Z',d)+P_('M10 13 L17 12 L21 20 L15 25 L8 21Z',c)+P_('M8 21 L15 25 L14 29 L5 25Z',d)+(ARTE['T']('M10 13 L8 21 M21 20 L24 27',b_,1.2) if i>1 else '')+ARTE['C'](14,9,1.6,b_)+(ARTE['C'](22,15,1.3,b_) if i>2 else '')
    # barra em perspectiva, com o entalhe da raridade
    SVG['barra_'+m_]=P_('M2 19 L9 9 H25 L30 16 L24 26 H7Z',d)+P_('M2 19 L9 9 H25 L20 19Z',l)+P_('M2 19 H20 L24 26 H7Z',c)+P_('M20 19 L25 9 L30 16 L24 26Z',d)+''.join(P_(f'M{9.5+j*(9/max(1,i))-1.1:.1f} {15-.0:.1f} l1.4 -3 h1.6 l-1.4 3Z',b_) for j in range(i+1))
_J=ARTE;_P,_C,_T=_J['P'],_J['C'],_J['T']
def joia(i):
    k,d,c,l,b_=('#'+x for x in PAL[i])
    f=lambda pts,fora,mio:''.join(_P(f'M{pts[j][0]:.1f} {pts[j][1]:.1f} L{pts[(j+1)%len(pts)][0]:.1f} {pts[(j+1)%len(pts)][1]:.1f} L{mio[(j+1)%len(mio)][0]:.1f} {mio[(j+1)%len(mio)][1]:.1f} L{mio[j][0]:.1f} {mio[j][1]:.1f}Z',fora[j%len(fora)]) for j in range(len(pts)))
    pol=lambda n,r,g=0,x=16,y=16,s=1:[(x+math.sin(g+j*2*math.pi/n)*r*s,y-math.cos(g+j*2*math.pi/n)*r) for j in range(n)]
    if i==0:p=pol(8,11,.39);q=pol(8,6,.39);return f(p,(l,c,d,d,d,c,l,l),q)+_P('M'+' L'.join(f'{x:.1f} {y:.1f}' for x,y in q)+'Z',l)
    if i==1:p=[(9,4),(23,4),(27,9),(27,23),(23,28),(9,28),(5,23),(5,9)];q=[(12,9),(20,9),(22,11),(22,21),(20,23),(12,23),(10,21),(10,11)];return f(p,(l,l,c,d,d,d,c,l),q)+_P('M'+' L'.join(f'{x} {y}' for x,y in q)+'Z',c)+_P('M12 9 H20 L12 21 L10 21 V11Z',l)
    if i==2:p=[(16,2),(23,10),(27,18),(24,26),(16,30),(8,26),(5,18),(9,10)];q=[(16,10),(19,14),(21,18),(19,22),(16,24),(13,22),(11,18),(13,14)];return f(p,(c,d,d,d,d,c,l,l),q)+_P('M'+' L'.join(f'{x} {y}' for x,y in q)+'Z',l)+_P('M16 10 L19 14 L16 18 L13 14Z',b_)
    if i==3:p=pol(6,14);q=pol(6,7);return f(p,(c,d,d,c,l,l),q)+f(q,(l,c,d,d,c,l),[(16,16)]*6)+_P('M16 9 L19 14 L16 16 L13 14Z',b_)
    if i==4:
        p=[z for j in range(8) for z in(pol(8,15)[j],pol(8,8.5,math.pi/8)[j])];return ''.join(_P(f'M{p[j][0]:.1f} {p[j][1]:.1f} L{p[(j+1)%16][0]:.1f} {p[(j+1)%16][1]:.1f} L16 16Z',(d,l,c,d,d,d,c,c,d,c,c,l,l,c,l,l)[j]) for j in range(16))+_P('M'+' L'.join(f'{x:.1f} {y:.1f}' for x,y in pol(8,6))+'Z',l)+_P('M'+' L'.join(f'{x:.1f} {y:.1f}' for x,y in pol(8,3))+'Z',b_)
    asa=lambda s:_P(f'M{16+s*6} 13 L{16+s*15} 4 L{16+s*13} 11 L{16+s*15.5} 14 L{16+s*12} 17 L{16+s*13} 22 L{16+s*6} 21Z','#ffb92e')+_P(f'M{16+s*6} 14 L{16+s*13} 7 L{16+s*11} 13 L{16+s*6} 18Z','#fff0a8')
    p=[(16,1),(22,9),(24,16),(21,24),(16,31),(11,24),(8,16),(10,9)];q=[(16,8),(18.5,12),(19.5,16),(18,20),(16,24),(14,20),(12.5,16),(13.5,12)];return asa(-1)+asa(1)+f(p,(c,d,d,d,d,c,l,l),q)+_P('M'+' L'.join(f'{x} {y}' for x,y in q)+'Z',l)+_P('M16 11 L17.8 16 L16 21 L14.2 16Z',b_)
for i in range(6):SVG[f'joia_{i+1}']=joia(i)
ARTE['desenha'](SVG)
LISTA=[]
for i,m_ in enumerate(MET):
    a,b=MNO[i];item_novo('bruto_'+m_,a+' Bruto','Raw '+b);nv(f'item.bruto_{m_}.onde',ONDE[i][0]+'. Derreta na fornalha.',ONDE[i][1]+'. Smelt it.')
    item_novo('barra_'+m_,'Barra de '+a,b+' Ingot');nv(f'item.barra_{m_}.onde','Faz gemas na Bancada de Criação e paga a infusão','Makes gems at the Creation Bench and pays for infusions')
    for t,s in(('smelting',200),('blasting',100)):
        for q in('bruto_'+m_,)+tuple(n for n,_ in MIN if n.split('_')[1]==m_):w(f'data/{M}/recipe/barra_{m_}_{q}_{t}.json',{'type':'minecraft:'+t,'category':'misc','ingredient':IM(q),'result':{'id':f'{M}:barra_{m_}'},'experience':round(.4+.35*i,2),'cookingtime':s})
    LISTA+=[f'bruto_{m_} {i+1}',f'barra_{m_} {i+1}']
    item_novo(f'joia_{i+1}','Gema '+FEM[i],RAR[i][1]+' Jewel')
    x,y=(('um fragmento de ametista','an amethyst shard') if i==0 else ('uma Gema '+FEM[i-1],'a '+RAR[i-1][1]+' Jewel'));nv(f'item.joia_{i+1}.onde',f'Bancada de Criação: 2 Barras de {a} e {x}',f'Creation Bench: 2 {b} Ingots and {x}');LISTA.append(f'joia_{i+1} {i+1}')
# ---------- as pedras: a de sempre é a Comum; as outras ganham moldura da raridade ----------
def moldura(im,i):
    """im: a pedra 16x16. Devolve 32x32 com o enfeite da raridade por trás e em volta."""
    k,d,c,l,b_=(_h(x) for x in PAL[i]);g=np.asarray(im.resize((32,32),0)).copy();on=g[...,3]>60;yy,xx=np.mgrid[0:32,0:32];r=np.hypot(xx-15.5,yy-15.5);an=(np.degrees(np.arctan2(xx-15.5,15.5-yy))+360)%360
    # a pedra encolhe um pouco para sobrar moldura
    q=np.asarray(im.resize((24,24),Image.NEAREST));p=np.zeros((32,32,4),np.uint8);p[4:28,4:28]=q;o=np.zeros((32,32,4),np.uint8)
    if i==1: # dois ramos
        m=(np.abs(r-13.5)<1.6)&((an>20)&(an<160)|(an>200)&(an<340));o[m]=c;o[m&(yy<13)]=l;o[m&((an%24)<8)]=d
    elif i==2: # aro com quatro cravos
        m=np.abs(r-13.8)<1.5;o[m]=c;o[m&(xx+yy<27)]=l;o[m&(xx+yy>38)]=d
        for x,y in((15,0),(15,29),(0,15),(29,15)):o[y:y+3,x-1 if x==15 else x:(x+3 if x==15 else x+3)]=b_
    elif i==3: # hexágono de cristal
        h=np.max([np.abs((xx-15.5)*math.cos(a)+(yy-15.5)*math.sin(a)) for a in(0,math.pi/3,2*math.pi/3)],0);m=(h>11.6)&(h<14.4);o[m]=c;o[m&(yy<11)]=l;o[m&(yy>21)]=d
        for a in range(6):x,y=15.5+math.sin(a*math.pi/3)*15.6,15.5-math.cos(a*math.pi/3)*15.6;s=(np.abs(xx-x)+np.abs(yy-y))<2.6;o[s]=b_ if a%2==0 else l
    elif i==4: # sol dourado
        t=np.abs(((an+11.25)%22.5)-11.25)/11.25;m=(r>10.5)&(r<15.9-(t*5));o[m]=c;o[m&(r>13.6)]=l;m2=np.abs(r-11.4)<1.1;o[m2]=b_;o[m2&(yy>18)]=d
    elif i==5: # asas e coroa
        t=np.abs(((an+15)%30)-15)/15;m=(r>10)&(r<16-(t*6.5));o[m]=c;o[m&(r>13)]=l;o[m&(yy>19)]=d;m2=np.abs(r-11.6)<1.2;o[m2]=_h('ffb92e');o[m2&(yy<12)]=_h('fff0a8');o[m2&(yy>22)]=_h('b06a10')
    a=p[...,3]>60;o[a]=p[a];im2=Image.fromarray(o);return ARTE['contorno'](im2,.2) if 'contorno' in ARTE else im2
ELE13=('terra','vento','agua','veneno','gelo','fogo','raio','sangue','luz','sombra','astral','vazio','caos');ENE=('Common','Uncommon','Rare','Ultra Rare','Legendary','Mythic')
for e in ELE13:
    b0=Image.open(AS+f'textures/item/gema_{e}.png').convert('RGBA');a,b=pt[f'item.{M}.gema_{e}'],en[f'item.{M}.gema_{e}'];LISTA.append(f'gema_{e} 1')
    nv(f'item.pedra_{e}.onde','Pode sair do minério dela, com sorte. Ou funda 2 pedras iguais com uma gema.','It can drop from its ore, with luck. Or fuse 2 equal gems with a jewel.')
    for i in range(1,6):
        n=f'pedra_{e}_{i+1}';item_novo(n,f'{a} {FEM[i]}',f'{ENE[i]} {b}');im=moldura(b0,i)
        if i<5:png(im,f'textures/item/{n}.png')
        else: # a mítica pulsa: seis quadros
            f=Image.new('RGBA',(32,192))
            for q in range(6):
                z=np.asarray(im).astype(float).copy();yy,xx=np.mgrid[0:32,0:32];br=np.clip(1-np.abs((xx+yy)-(q*14-6))/6,0,1)[...,None];on=z[...,3:]>0;z[...,:3]=np.where(on,z[...,:3]+(255-z[...,:3])*br*.75,z[...,:3]);f.paste(Image.fromarray(z.clip(0,255).astype(np.uint8)),(0,q*32))
            png(f,f'textures/item/{n}.png');w(f'assets/{M}/textures/item/{n}.png.mcmeta',{'animation':{'frametime':3,'frames':[0,1,2,3,4,5,{'index':5,'time':14}]}})
        LISTA.append(f'{n} {i+1}')
    # a sorte de cada minério: do mais raro ao comum
    for n in(f'minerio_{e}',f'minerio_{e}_profundo'):
        p=R+f'data/{M}/loot_table/blocks/{n}.json'
        if not os.path.exists(p):continue
        t=json.load(open(p));c=t['pools'][0]['entries'][0]['children']
        c[1:1]=[{'type':'minecraft:item','name':f'{M}:pedra_{e}_{k}','conditions':[{'condition':'minecraft:table_bonus','enchantment':'minecraft:fortune','chances':[round(ch*z,5) for z in(1,1.3,1.6,2)]}]} for k,ch in((6,.0004),(5,.002),(4,.008),(3,.03),(2,.1))]
        json.dump(t,open(p,'w'),separators=(',',':'))
open(R+'raridades.txt','w').write('\n'.join(LISTA)+'\n')
# ---------- bancadas em 3D ----------
class Mesa:
    """Bloco feito de cubos, com a textura pintada pelo mesmo pincel dos monstros."""
    def __init__(s,n):s.n=n;s.r=_rd.Random(n);s.e=[];s.p=[]
    def c(s,o,t,mat,rot=None,luz=0):
        F={}
        for f,(a,b) in dict(north=(t[0],t[1]),south=(t[0],t[1]),east=(t[2],t[1]),west=(t[2],t[1]),up=(t[0],t[2]),down=(t[0],t[2])).items():
            W,H=max(1,round(a*2)),max(1,round(b*2));s.p.append((pele(mat,f,W,H,s.r),F,f))
        e={'from':list(o),'to':[o[i]+t[i] for i in range(3)],'faces':F}
        if rot:e['rotation']={'origin':rot[2] if len(rot)>2 else [o[i]+t[i]/2 for i in range(3)],'axis':rot[0],'angle':rot[1]}
        if luz:e['shade']=False
        s.e.append(e)
    def fecha(s,luz):
        W=256;x=y=alt=0;pos=[]
        for im,F,f in sorted(s.p,key=lambda q:-q[0].shape[0]):
            h,w_=im.shape[:2]
            if x+w_>W:x=0;y+=alt;alt=0
            pos.append((im,F,f,x,y));x+=w_;alt=max(alt,h)
        o=np.zeros((W,W,4),np.uint8);assert y+alt<=W,(s.n,y+alt)
        for im,F,f,x,y in pos:h,w_=im.shape[:2];o[y:y+h,x:x+w_]=im;F[f]={'uv':[x*16/W,y*16/W,(x+w_)*16/W,(y+h)*16/W],'texture':'#0'}
        png(Image.fromarray(o),f'textures/block/{s.n}.png');t=f'{M}:block/{s.n}'
        w(f'assets/{M}/models/block/{s.n}.json',{'parent':'minecraft:block/block','textures':{'0':t,'particle':t},'elements':s.e});w(f'assets/{M}/blockstates/{s.n}.json',{'variants':{'':{'model':t}}});w(f'assets/{M}/models/item/{s.n}.json',{'parent':t})
        w(f'data/{M}/loot_table/blocks/{s.n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'{M}:{s.n}'}]}]})
_ma,_pe,_fe,_ou=('madeira','6a4226'),('pedra','4a4e5a'),('metal','3a3f4c'),('metal','d8a040');_cr=lambda i:('cristal',PAL[i][4],PAL[i][2])
m=Mesa('bancada_criacao')
m.c((1,0,1),(14,2,14),_pe);m.c((2,2,2),(12,1,12),_fe)
for x in(2,11):
    for z in(2,11):m.c((x,3,z),(3,7,3),_ma);m.c((x-.3,8,z-.3),(3.6,1,3.6),_ou)
m.c((4.5,3,4.5),(7,6,7),('veias','2a2c36','ff9a2c'))
m.c((0,10,0),(16,2.5,16),_ma);m.c((-.2,11,-.2),(16.4,.8,16.4),_ou);m.c((2,12.5,2),(12,.5,12),_fe)
m.c((5,13,5),(6,1,6),_ou);m.c((6.5,13.6,6.5),(3,2.8,3),_cr(3),('y',45),1)
for i,(x,z) in enumerate(((2.6,2.6),(11.4,2.6),(11.4,11.4),(2.6,11.4))):m.c((x,13,z),(2,1.6,2),_cr((0,1,2,4)[i]),('y',22.5),1)
m.c((3,12.9,7.2),(1.2,.8,3),('metal','8a94a8'),('y',22.5));m.c((12,12.9,6),(.8,.8,4),_ma,('y',-22.5));m.c((11.4,12.9,5),(2,1.6,1.4),('metal','8a94a8'),('y',-22.5));m.fecha(8)
m=Mesa('bancada_infusao')
m.c((1,0,1),(14,2,14),('pedra','2c2838'));m.c((2.5,2,2.5),(11,1.5,11),_ou);m.c((4,3.5,4),(8,5,8),('runa','2a2440','c06cff'))
m.c((3,8.500,3),(10,1.5,10),('pedra','2c2838'));m.c((1.5,10,1.5),(13,2,13),('pedra','3a3450'));m.c((1.2,11,1.2),(13.6,.8,13.6),_ou);m.c((3.5,12,3.5),(9,.4,9),('brilho','f0d8ff','8a3cf0'),None,1)
for x in(0,13):
    for z in(0,13):m.c((x,0,z),(3,10,3),('pedra','3a3450'));m.c((x-.2,9.6,z-.2),(3.4,1,3.4),_ou)
for i,(x,z) in enumerate(((.7,.7),(13.7,.7),(13.7,13.7),(.7,13.7))):m.c((x,10.6,z),(1.6,4+i%2,1.6),_cr((5,2,4,1)[i]),('y',45),1)
# a espada cravada na luz
m.c((7.4,12.4,7.6),(1.2,1.2,.8),('metal','c8d4e8'));m.c((7,13.2,7.5),(2,2.8,1),('metal','c8d4e8'));m.fecha(10)
for n,a,b,c,d in(('bancada_criacao','Bancada de Criação','Creation Bench','Faz gemas e funde pedras iguais em uma mais rara','Makes jewels and fuses equal gems into a rarer one'),('bancada_infusao','Bancada de Infusão','Infusion Bench','Coloca pedras dentro de armas e armaduras','Puts gems inside weapons and armor')):pt[f'block.{M}.{n}'],en[f'block.{M}.{n}']=a,b;nv(f'item.{n}.onde',c,d)
receita('bancada_criacao',['BAB','PTP','PPP'],{'B':IM('barra_cinzanio'),'A':IV('amethyst_shard'),'T':IV('crafting_table'),'P':IV('cobblestone')})
receita('bancada_infusao',['VJV','PTP','OOO'],{'V':IM('barra_verdanio'),'J':IM('joia_1'),'T':IV('lapis_block'),'P':IV('gold_ingot'),'O':IV('obsidian')})
# ---------- telas ----------
def tela(n,cor,fendas,extra):
    r=random.Random(n);W,H=176,166;c0=np.array(_h(cor)[:3]);o=np.zeros((256,256,4),np.uint8);yy,xx=np.mgrid[0:H,0:W]
    ru=np.array([[r.random() for _ in range(W//2)] for _ in range(H//2)]).repeat(2,0).repeat(2,1);k=.9+.16*ru
    k[(yy%16==0)|((xx+(yy//16%2)*12)%24==0)]*=.8;k[(yy%16==1)]*=1.08
    o[:H,:W,:3]=np.clip(c0*k[...,None],0,255);o[:H,:W,3]=255
    ou=('3a2408','8a5a18','d8a040','ffe08a')
    for i,c in enumerate((ou[0],ou[2],ou[3],ou[1],ou[0])):
        for a in((i,slice(i,W-i)),(H-1-i,slice(i,W-i)),(slice(i,H-i),i),(slice(i,H-i),W-1-i)):o[a]=_h(c)
    for x,y in((0,0),(W-7,0),(0,H-7),(W-7,H-7)):o[y:y+7,x:x+7]=_h(ou[0]);o[y+1:y+6,x+1:x+6]=_h(ou[2]);o[y+2:y+5,x+2:x+5]=_h(ou[3])
    def fenda(x,y,q=18,b='8b8b8b',m_='373737',l='ffffff'):
        o[y-1:y+q-1,x-1:x+q-1]=_h(b);o[y-1,x-1:x+q-2]=_h(m_);o[y-1:y+q-2,x-1]=_h(m_);o[y+q-2,x:x+q-1]=_h(l);o[y:y+q-1,x+q-2]=_h(l)
    ins=lambda x,y,w_,h_:(o.__setitem__((slice(y,y+h_),slice(x,x+w_)),_h('17131c')),o.__setitem__((slice(y+1,y+h_-1),slice(x+1,x+w_-1)),_h('262030')),o.__setitem__((slice(y+2,y+h_-1),slice(x+2,x+w_-1)),_h('211b2a')))
    ins(7,16,162,64)
    for j in range(3):
        for i in range(9):fenda(8+i*18,84+j*18)
    for i in range(9):fenda(8+i*18,142)
    for x,y,c in fendas:
        o[y-3:y+19,x-3:x+19]=_h(ou[0]);o[y-2:y+18,x-2:x+18]=_h(c);fenda(x,y,18,'4a4456','1a1620','7a7090')
    extra(o,fenda);png(Image.fromarray(o),f'textures/gui/{n}.png')
def _seta(o,x,y,c,l):
    for i in range(22):
        h=2 if i<14 else 8-(i-14)
        for j in range(-h,h+1):
            if h>=0:o[y+j,x+i]=_h(l if j<0 else c)
def _cria(o,f):
    _seta(o,88,41,'8a5a18','ffd870')
    for x0,y0,x1,y1 in((48,31,58,31),(48,57,58,57),(58,31,58,57)):o[y0:y1+1,x0:x1+1]=_h('d8a040')
    # saída grande
    o[27:57,121:151]=_h('3a2408');o[28:56,122:150]=_h('d8a040');o[29:55,123:149]=_h('4a4456');o[29,123:149]=_h('1a1620');o[29:55,123]=_h('1a1620')
tela('bancada_criacao','6a4a34',((30,23,'c8ccd4'),(30,49,'c8ccd4'),(66,36,'b45cff')),_cria)
def _inf(o,f):
    _seta(o,94,35,'5a2a9a','d49aff');o[23:53,121:151]=_h('3a2408');o[24:52,122:150]=_h('b45cff');o[25:51,123:149]=_h('4a4456');o[25,123:149]=_h('1a1620');o[25:51,123]=_h('1a1620')
tela('bancada_infusao','4a4068',((22,31,'ffb92e'),(50,20,'ff3d5e'),(70,20,'b45cff'),(60,42,'5be06a')),_inf)
# ---------- textos ----------
nvs(('mesa.criar.vazia','2 barras + a gema anterior = gema nova','2 ingots + the previous jewel = new jewel'),('mesa.criar.vazia2','2 pedras iguais + a gema seguinte','2 equal gems + the next jewel'),
 ('mesa.falta.ametista','Falta: Fragmento de Ametista','Needs: Amethyst Shard'),('mesa.falta.gema','Falta: %s','Needs: %s'),('mesa.falta.igual','Coloque outra igual do outro lado','Put an equal one on the other side'),('mesa.topo','Esta já é a raridade máxima','This is already the highest rarity'),('mesa.nada','Isso não se combina','These do not combine'),
 ('mesa.inf.item','Coloque uma arma ou armadura','Place a weapon or armor'),('mesa.inf.pedra','Agora uma pedra elemental','Now an elemental gem'),('mesa.inf.gema','Falta: %s','Needs: %s'),('mesa.inf.barra','Falta: %sx %s','Needs: %sx %s'),('mesa.inf.igual','Já tem essa pedra, igual ou melhor','It already has this gem, equal or better'),('mesa.inf.cheio','Sem espaço: só uma pedra mais rara entra','No room: only a rarer gem fits'),('mesa.inf.troca','Vai trocar: %s','Will replace: %s'),
 ('inf.linha','Infusões %s/%s','Infusions %s/%s'),('inf.pode','Aceita %s infusões','Holds %s infusions'),('inf.arma','Na arma: %s','In a weapon: %s'),('inf.armadura','Na armadura: %s','In armor: %s'),('jei.criacao','Raridade: %s','Rarity: %s'))
for k,a,b in(('dano','+%s%% de dano','+%s%% damage'),('danoChefe','+%s%% de dano em chefes','+%s%% damage to bosses'),('critico','+%s%% de crítico','+%s%% critical'),('mana','+%s de mana','+%s mana'),('recarga','Recarga %s%% menor','%s%% shorter cooldowns'),('defesa','%s%% menos dano recebido','%s%% less damage taken'),('roubo','Cada golpe cura %s','Each hit heals %s'),('danoMorto','+%s%% de dano em mortos-vivos','+%s%% damage to undead'),('danoNoite','+%s%% de dano à noite','+%s%% damage at night'),('magia','+%s%% de dano mágico','+%s%% magic damage'),('custo','Poderes gastam %s%% menos mana','Powers cost %s%% less mana'),
 ('espinhos','Devolve %s%% do dano','Returns %s%% of the damage'),('projetil','%s%% menos dano de flechas','%s%% less projectile damage'),('desvio','%s%% de chance de desviar','%s%% dodge chance'),('queda','%s%% menos dano de queda','%s%% less fall damage'),('vida','+%s de vida','+%s health'),('regen','Cura %s por segundo','Heals %s per second'),('fogo','incendeia por %s s','burns for %s s'),('lento','deixa lento por %s s','slows for %s s'),('veneno','envenena por %s s','poisons for %s s'),('wither','aplica Wither por %s s','applies Wither for %s s'),('semveneno','imune a veneno','immune to poison'),('semfogo','imune a fogo','immune to fire')):nv('inf.b.'+k,a,b)
nvs(('missao.infusao','Pedra na Lâmina','Gem in the Blade'),('missao.infusao.como','Use a Bancada de Infusão para colocar uma pedra em uma arma ou armadura.','Use the Infusion Bench to put a gem in a weapon or armor.'),('missao.mitica','Além do Lendário','Beyond Legendary'),('missao.mitica.como','Consiga uma pedra Mítica: funda duas Lendárias iguais com uma Gema Mítica.','Get a Mythic gem: fuse two equal Legendary ones with a Mythic Jewel.'))
_l=[l for l in open(R+'missoes.txt').read().split('\n') if l]
_k=max(i for i,l in enumerate(_l) if l[0]=='2')+1;_l.insert(_k,'2 infusao 1 joia_2*2 moeda_alma*4');_l.append('5 mitica 1 essencia*5 joia_5*1');open(R+'missoes.txt','w').write('\n'.join(_l)+'\n')
# ---------- onde caem: chefes e baús ----------
CAI=dict(arauto='joia_2*1*2',conde='joia_2*1*3',carcereiro='joia_2*1*3',hidra='joia_3*1*2',mestre='joia_3*1*2',tita_areia='joia_3*1*3',guarda_inverno='joia_3*1*2',guarda_tempestade='joia_3*1*2',guarda_podridao='joia_3*1*2',guarda_cinzas='joia_3*1*2',guarda_lua='joia_3*1*2',guarda_crepusculo='joia_3*1*2',colosso='joia_4*1*1',senhor_brasas='joia_4*1*2',soberano_2='joia_5*1*1',devorador='joia_5*1*1',forjador='joia_6*1*1')
_l=[]
for l in open(R+'monstros.txt').read().split('\n'):
    c=l.split(' ')
    if c[0] in CAI:c[-1]+=(',' if c[-1] not in('','-') else '')+CAI.pop(c[0])
    _l.append(' '.join(c))
assert not CAI,CAI
open(R+'monstros.txt','w').write('\n'.join(_l))
for p in glob.glob(R+f'data/{M}/loot_table/bau/*.json'):
    t=json.load(open(p));fim=os.path.basename(p)[:-5] in('sentinela','arraia','cavaleiro_estelar','vigia','arco');inf=os.path.basename(p)[:-5] in('salamandra','carrasco','brasalume','cao_infernal','fenix','forte')
    for i,a,b,ch in((1,1,3,.35),(2,1,2,.16),(3,1,1,.06 if not(fim or inf) else .15),(4,1,1,.05 if fim or inf else .01),(5,1,1,.02 if fim else .002)):
        e={'type':'minecraft:item','name':f'{M}:joia_{i}'}
        if b>1:e['functions']=[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b}}]
        t['pools'].append({'rolls':1,'entries':[e],'conditions':[{'condition':'minecraft:random_chance','chance':ch}]})
    json.dump(t,open(p,'w'),separators=(',',':'))
print(len(LISTA),'itens de raridade',len(MIN),'minérios')

nv('pet.golem.onde','Cavernas abaixo da camada 25','Caves below layer 25') # como em Monstros.nascer
