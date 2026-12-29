# Malhas 3D, texturas novas, armaduras, ferramentas, artefatos e monstros; usado por porta.py
import struct,math
from PIL import Image
import numpy as np
NOVO=dict(agua='agua',caos='cosmo',dragao='dragao',fogo='fogo',vazio='foice',gelo='gelo',luz='luz',supremo='oceano',wither='osso',raio='raio',sangue='sangue',terra='terra',astral='unicornio',sombra='vazio',veneno='veneno',vento='vento')
AS=R+'assets/swordmasters/'
def malha(nome,partes):
    """partes: [(osso, pai, pivo, rotacao, [quad])], quad = 4*(x,y,z,u,v) + normal"""
    p=AS+'malhas/'+nome+'.bin';os.makedirs(os.path.dirname(p),exist_ok=True)
    ix={q[0]:i for i,q in enumerate(partes)}
    with open(p,'wb') as f:
        f.write(struct.pack('>i',len(partes)))
        for o,pai,pv,rt,qs in partes:
            b=o.encode();f.write(struct.pack('>h',len(b))+b+struct.pack('>h',ix.get(pai,-1))+struct.pack('>6f',*pv,*rt)+struct.pack('>i',len(qs)))
            for q in qs:f.write(struct.pack('>23f',*q))
def rot(p,o,r):
    x,y,z=(p[i]-o[i] for i in range(3))
    a,b,c=(math.radians(v) for v in r)
    y,z=y*math.cos(a)-z*math.sin(a),y*math.sin(a)+z*math.cos(a)
    x,z=x*math.cos(b)+z*math.sin(b),-x*math.sin(b)+z*math.cos(b)
    x,y=x*math.cos(c)-y*math.sin(c),x*math.sin(c)+y*math.cos(c)
    return x+o[0],y+o[1],z+o[2]
def quad(v,uv,gira):
    v=[gira(p) for p in v]
    a=[v[1][i]-v[0][i] for i in range(3)];b=[v[2][i]-v[0][i] for i in range(3)]
    n=[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]];d=math.sqrt(sum(k*k for k in n)) or 1
    return [k for p,t in zip(v,uv) for k in (*p,*t)]+[k/d for k in n]
def geo(g):
    """Geometria do Bedrock para o espaço do Java: y para baixo, chão em 24."""
    tw,th=g['description']['texture_width'],g['description']['texture_height'];L=[]
    for b in g['bones']:
        pv=b.get('pivot',[0,0,0]);Q=[]
        for c in b.get('cubes',[]):
            i=c.get('inflate',0);x,y,z=c['origin'];sx,sy,sz=c['size']
            x0,x1,z0,z1=x-i,x+sx+i,z-i,z+sz+i;t,bx=24-(y+sy+i),24-(y-i)
            g2=lambda p:p
            if c.get('rotation'):
                o=c.get('pivot',[0,0,0]);o=(o[0],24-o[1],o[2]);g2=lambda p,o=o,r=c['rotation']:rot(p,o,r)
            F={'north':[(x0,t,z0),(x0,bx,z0),(x1,bx,z0),(x1,t,z0)],'south':[(x1,t,z1),(x1,bx,z1),(x0,bx,z1),(x0,t,z1)],'east':[(x0,t,z1),(x0,bx,z1),(x0,bx,z0),(x0,t,z0)],'west':[(x1,t,z0),(x1,bx,z0),(x1,bx,z1),(x1,t,z1)],'up':[(x0,t,z1),(x0,t,z0),(x1,t,z0),(x1,t,z1)],'down':[(x0,bx,z0),(x0,bx,z1),(x1,bx,z1),(x1,bx,z0)]}
            for k,f in c['uv'].items():
                u,v=f['uv'];su,sv=f['uv_size']
                if su==0 or sv==0:continue
                u0,u1,v0,v1=u/tw,(u+su)/tw,v/th,(v+sv)/th
                q=quad(F[k],[(u0,v0),(u0,v1),(u1,v1),(u1,v0)],g2)
                q[20:]=[-n for n in q[20:]];Q.append(q)
        L.append((b['name'],b.get('parent'),(pv[0],24-pv[1],pv[2]),tuple(b.get('rotation',[0,0,0])),Q))
    return L
def png(im,p):
    p=AS+p;os.makedirs(os.path.dirname(p),exist_ok=True);im.save(p)
exec(open(LOC+'armas3d.py',encoding='utf-8').read())
# ---------- geometria do Bedrock ----------
GE={}
for p in glob.glob(RP+'models/entity/*.json'):
    for g in json.load(open(p)).get('minecraft:geometry',[]):GE[g['description']['identifier'].split('.')[-1]]=g
js=lambda f:open(BP+'scripts/'+f,encoding='utf-8').read()
cp36=lambda s:int(re.search(r'\u000e([0-9a-z]+)',s).group(1),36)
def tx2(s):# texto codificado -> (pt,en), com parâmetros simples
    def um(A,s):
        m=re.fullmatch('\u000e([0-9a-z]+)((?:\u000f[^\u000f\u0010]*)*)\u0010',s,re.S)
        if not m:return re.sub('\u000e([0-9a-z]+)\u0010',lambda q:A[int(q.group(1),36)],s)
        t=A[int(m.group(1),36)]
        for i,v in enumerate(m.group(2).split('\u000f')[1:]):t=t.replace('{%d}'%i,v)
        return t
    f=lambda t:re.sub('§.','',t)
    return f(um(Tp,s)),f(um(Te,s))
tx=js('textos.js');Tp,Te=arr('PT'),arr('EN')
def dado(arq,n):return json.loads(re.search(r'export const '+n+r' = (\{.*?\n?\});?\s*(?=export|$)',js(arq),re.S).group(1))
AD,FE,FU,TJ=(dado('armaduras_dados.js',n) for n in('ARMADURAS','FERRAMENTAS','FUSOES','TRAJES'))
ART=dado('artefatos_dados.js','ARTEFATOS')
# mais raros do que na addon: 40% da chance dela, ou metade quando o dono é um chefe
raro=lambda c,m:round(c*(.5 if any(x.split(':')[-1] in('carcereiro','conde','warden') for x in m) else .4),1)
bonus={'pecas':{},'conjuntos':{},'trajes':{},'artefatos':{},'fusoes':FU}
def T2(k,s):a,b=tx2(s);pt[f'{M}.{k}'],en[f'{M}.{k}']=a,b
for e,a in AD.items():
    T2('armadura.'+e,a['nome'])
    for g,d in(('p','pecas'),('mp','pecas'),('c','conjuntos'),('mc','conjuntos')):
        bonus[d][f'{e}_{g}']=[x['b'] for x in a[g]]
        for i,x in enumerate(a[g]):
            if 'd' in x:T2(f'bonus.{e}.{g}.{i}',x['d'])
for e,a in TJ.items():
    T2('traje.'+e,a['nome']);bonus['trajes'][e]={'p':a['p'],'c':a['c']};T2(f'traje.{e}.p',a['pd']);T2(f'traje.{e}.c',a['cd'])
for e,a in FE.items():
    for q,s in a['d'].items():T2(f'ferramenta.{e}.{q}',s)
for k,a in ART.items():
    T2('art.'+k,a['diz']);T2(f'art.{k}.onde',a['onde']);bonus['artefatos'][k]={'chance':raro(a['chance'],a['mobs']),'mobs':[m.replace('elementais:',M+':') for m in a['mobs']],'b':a['b'],'classe':a.get('classe','')}
json.dump(bonus,open(R+'bonus.json','w'),separators=(',',':'))
json.dump(FE and {e:{k:v for k,v in a.items() if k!='d'} for e,a in FE.items()},open(R+'ferramentas.json','w'),separators=(',',':'))
# ---------- armaduras, ferramentas e artefatos ----------
VAN={'elmo':'head','peitoral':'chest','calcas':'leg','botas':'foot'}
La=[];Lf=[];Lr=[]
def simples(i,pai='generated'):
    pt[f'item.{M}.{i}']=re.sub(r'\t.*','',LP[f'item.elementais:{i}']);en[f'item.{M}.{i}']=re.sub(r'\t.*','',LE[f'item.elementais:{i}'])
    if i not in EM_CUBOS:cp(RP+f'textures/items/{i}.png',f'item/{i}.png') # as armas em cubos já têm o ícone novo
    w(f'assets/{M}/models/item/{i}.json',{'parent':'minecraft:item/'+pai,'textures':{'layer0':f'{M}:item/{i}'}})
for i in itens:
    m=re.fullmatch(r'(traje_)?(elmo|peitoral|calcas|botas)_([a-z]+?)(?:_([2-5]))?',i)
    f=re.fullmatch(r'(picareta|machado|pa|enxada)_([a-z]+)',i)
    if not(m or f or i.startswith('art_') or i in('selo_mestre','selo_colosso','selo_soberano')):continue
    c=json.load(open(BP+f'items/{i}.json'))['minecraft:item']['components'];simples(i,'handheld' if f else 'generated');novos.add(i)
    for t in c.get('minecraft:tags',{}).get('tags',[]):
        if t.startswith('elementais:'):tags.setdefault(t[11:],[]).append(f'{M}:{i}')
    rep=(c.get('minecraft:repairable') or {}).get('repair_items',[{'items':['-']}])[0]['items'][0].split(':')[-1];du=c.get('minecraft:durability',{}).get('max_durability',0);ra=c.get('minecraft:rarity','common')
    if m:
        at=json.load(open(RP+f'attachables/{i}.json'))['minecraft:attachable']['description'];tex=at['textures']['default'].split('/')[-1];gm=at['geometry']['default'].split('.')[-1]
        if not os.path.exists(AS+f'malhas/armadura/{gm}.bin'):malha('armadura/'+gm,geo(GE[gm]))
        cp(RP+f'textures/models/armor/{tex}.png',f'armadura/{tex}.png')
        La.append(' '.join(map(str,(i,m.group(2),m.group(3),m.group(4) or 1,1 if m.group(1) else 0,c['minecraft:wearable']['protection'],du,ra,rep,gm,tex))))
        tags_mc.setdefault(VAN[m.group(2)]+'_armor',[]).append(f'{M}:{i}')
    elif f:
        Lf.append(' '.join(map(str,(i,f.group(1),f.group(2),c['minecraft:damage'],du,ra,rep))));tags_mc.setdefault({'picareta':'pickaxes','machado':'axes','pa':'shovels','enxada':'hoes'}[f.group(1)],[]).append(f'{M}:{i}')
    elif i.startswith('art_'):Lr.append(i)
for n,l in(('armaduras',La),('ferramentas',Lf),('artefatos',Lr)):open(R+n+'.txt','w').write('\n'.join(l)+'\n')
# fusões que servem para cada elemento
for i in mats:
    c=json.load(open(BP+f'items/{i}.json'))['minecraft:item']['components']
    for t in c.get('minecraft:tags',{}).get('tags',[]):
        if t.startswith('elementais:'):tags.setdefault(t[11:],[]).append(f'{M}:{i}')
# ---------- monstros ----------
# As armas planas da addon viram as espadas 3D do mod, dentro da malha e da textura do próprio monstro
LAMINA=dict(arauto='luz+astral',cavaleiro_fogo='fogo',cavaleiro_gelo='gelo',cavaleiro_veneno='veneno',conde='sangue',espectro='vazio',farao='luz+agua',gargula='terra+fogo',guarda_crepusculo='vazio+sombra',guarda_inverno='gelo',guarda_podridao='vazio+terra',guarda_tempestade='raio',mestre='caos',necromante='vazio+veneno',samurai='sangue',soberano='vazio',soberano_2='supremo',soldado='sombra')
EMPUNHA={} # o que cada um segura e onde: o tamanho certo para a mão sai em empunha.py, com as armaduras já no lugar
LAMINA2={'lamina0':'fogo','lamina1':'vento','lamina2':'sangue','arma_e':'vazio'}
def monstro3d(n,tex,g):
    g=json.loads(json.dumps(g));A=[]
    for b in g['bones']:
        for c in list(b.get('cubes',[])):
            if min(c['size'])==0 and max(c['size'])>12 and n in LAMINA:
                b['cubes'].remove(c);A.append((b['name'],LAMINA2.get(b['name'],LAMINA[n]),c))
    L=geo(g);im=Image.open(tex).convert('RGBA')
    if not A:cp(tex,f'entity/{n}.png');malha('monstro/'+n,L);return
    T={e:leve(e)[1] for _,e,_ in A}
    W=max(im.width,sum(t.width for t in T.values()));H=im.height+max(t.height for t in T.values())
    o=Image.new('RGBA',(W,H));o.paste(im);px={};x=0
    for e,t in T.items():o.paste(t,(x,im.height));px[e]=x;x+=t.width
    for _,_,_,_,Q in L:
        for q in Q:
            for k in range(0,20,5):q[k+3]*=im.width/W;q[k+4]*=im.height/H
    r=math.sqrt(.5)
    for osso,e,c in A:
        V=[[round(v*(800 if k%5<3 else 8192)) if k<20 else round(v*127) for k,v in enumerate(q)] for q in leve(e)[0]]
        d=[(q[k]+q[k+1])/800*r for q in V for k in range(0,20,5)];d0,d1=min(d),max(d)
        # o cabo fica na mão, a lâmina sobe e a parte curva olha para trás, como na addon
        olha=-1 if e.startswith(('vazio','carrasco','rustica')) else 1;esc=c['size'][1]/(d1-d0);ox,oy,oz=c['origin'][0],c['origin'][1],c['origin'][2]+c['size'][2]/2;Q=[]
        EMPUNHA.setdefault(n,[]).append((osso,e,ox,oy,oz,esc,d0,d1,len(next(l for l in L if l[0]==osso)[4]),len(V)))
        for q in V:
            f=[]
            for k in range(0,20,5):
                X,Y,Z=(v/800 for v in q[k:k+3]);f+=[ox+(Z-8)*esc,24-(oy+((X+Y)*r-d0)*esc),oz-(X-Y)*r*esc*olha,(q[k+3]/8192*T[e].width+px[e])/W,(q[k+4]/8192*T[e].height+im.height)/H]
            a,b2,c2=(v/127 for v in q[20:]);Q.append(f+[c2,-(a+b2)*r,-(a-b2)*r*olha])
        next(l for l in L if l[0]==osso)[4].extend(Q)
    png(o,f'textures/entity/{n}.png');malha('monstro/'+n,L)
FORA=('mochila','fenda','orbita');Lm=[]
cr=js('criaturas.js');dr=cr[cr.index('const DROPS'):cr.index('// Drop ultra raro')]
hb=js('habilidades.js');XM={a:int(b) for a,b in re.findall(r'(\w+): (\d+)',hb[hb.index('const XP_MOD'):hb.index('const REPARTE')])}
NORM='terra vento agua veneno gelo fogo raio sangue luz sombra'.split()
def drops(n):
    m=re.search(r'\n  '+n+r': \[(.*?)\],?\n(?=  \w+:|  //|\};)',dr,re.S)
    if not m:return '-'
    o=[]
    for x in re.findall(r'\{(.*?)\}',m.group(1)):
        q=re.search(r'n: \[(\d+), (\d+)\]',x);a,b=q.groups() if q else ('1','1')
        if 'sorteio' in x:g=re.findall(r'gema\("(\w+)"\)',x) or NORM;it='/'.join('gema_'+k for k in g)
        elif 'gema(' in x:it='gema_'+re.search(r'gema\("(\w+)"\)',x).group(1)
        else:it=re.search(r'elementais:(\w+)',x).group(1)
        o.append(f'{it}*{a}*{b}')
    return ','.join(o) or '-'
AN=json.load(open(RP+'animations/elementais.animation.json'))['animations'];usa=set()
for p in sorted(glob.glob(BP+'entities/*.json')):
    n=p.split('/')[-1][:-5]
    if n.startswith(FORA):continue
    c=json.load(open(p))['minecraft:entity']['components'];d=json.load(open(sorted(glob.glob(RP+f'entity/{n}*.json'),key=len)[0]))['minecraft:client_entity']['description']
    fam=c['minecraft:type_family']['family'];an=[d['animations'][a].split('.')[-1] for a in d['scripts']['animate'] if isinstance(a,str)];usa|=set(an)
    monstro3d(n,RP+d['textures']['default']+'.png',GE[d['geometry']['default'].split('.')[-1]])
    b=c['minecraft:collision_box'];xp=c.get('minecraft:experience_reward',{}).get('on_death','0');xp=re.findall(r'\d+',str(xp));cor=d.get('spawn_egg',{})
    chefe=int('swordmasters_chefe' in fam);kb=c.get('minecraft:knockback_resistance',{}).get('value',0)
    Lm.append(' '.join(map(str,(n,c['minecraft:health']['max'],c.get('minecraft:attack',{}).get('damage',8),c['minecraft:movement']['value'],b['width'],b['height'],d['scripts'].get('scale',1),int('minecraft:fire_immune' in c),int('undead' in fam),chefe,kb,max(map(int,xp or [0])),XM.get(n,0),cor.get('base_color','#222222'),cor.get('overlay_color','#aa44ff'),','.join(an),drops(n)))))
    pt[f'entity.{M}.{n}']=LP.get(f'entity.elementais:{n}.name',n);en[f'entity.{M}.{n}']=LE.get(f'entity.elementais:{n}.name',n)
    if n.startswith(('soldado','pet_')):continue
    ovo=f'ovo_{n}';pt[f'item.{M}.{ovo}']='Ovo de '+pt[f'entity.{M}.{n}'];en[f'item.{M}.{ovo}']=en[f'entity.{M}.{n}']+' Spawn Egg';w(f'assets/{M}/models/item/{ovo}.json',{'parent':'minecraft:item/template_spawn_egg'})
open(R+'monstros.txt','w').write('\n'.join(Lm)+'\n')
json.dump({k[21:]:v['bones'] for k,v in AN.items() if k[21:] in usa|{'golpe','invocar'}},open(AS+'animacoes.json','w'),separators=(',',':'))
print(len(La),'armaduras',len(Lf),'ferramentas',len(Lr),'artefatos',len(Lm),'monstros')

exec(open(LOC+'classes.py',encoding='utf-8').read())
exec(open(LOC+'aliados.py',encoding='utf-8').read())
exec(open(LOC+'estruturas.py',encoding='utf-8').read())
exec(open(LOC+'vilas.py',encoding='utf-8').read())
