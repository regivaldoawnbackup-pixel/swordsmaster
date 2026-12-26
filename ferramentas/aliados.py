# Arcos, escudos e companheiros; usado por porta3d.py
La2=[]
for e,a in ARS.items():
    T2(f'escudo.{e}',a['reacao']);k={}
    for t in('arco','escudo'):
        i=f'{t}_{e}';simples(i);novos.add(i);k[t]=json.load(open(BP+f'items/{i}.json'))['minecraft:item']['components']
        tags_mc.setdefault('enchantable/durability',[]).append(f'{M}:{i}')
    tags_mc.setdefault('enchantable/bow',[]).append(f'{M}:arco_{e}')
    du=[k[t]['minecraft:durability']['max_durability'] for t in('arco','escudo')]
    La2.append(' '.join(map(str,(e,a['bloqueia'],a['forca'],*du,k['arco']['minecraft:rarity'],k['arco']['minecraft:repairable']['repair_items'][0]['items'][0].split(':')[-1]))))
open(R+'arsenal.txt','w').write('\n'.join(La2)+'\n')
for i in('laco_almas','apito_almas','ovo_dragonita'):simples(i);novos.add(i)
cj=js('companheiros.js');cj=cj[cj.index('const PETS'):cj.index('const LACO')]
PK=['lobo','fenix','golem','dragao']
for n,q in enumerate(PK):
    a=cj.index(f'\n  {q}: {{');b=cj[a:cj.index(f'\n  {PK[n+1]}: {{')] if n<3 else cj[a:]
    cv('pet.'+q,re.search(r'nome: "([^"]+)"',b).group(1));cv(f'pet.{q}.onde',re.search(r'onde: "([^"]+)"',b).group(1))
    for i,(nm,dz) in enumerate(re.findall(r'\{ nome: "([^"]+)",(?: seg: \d+,)? diz: "([^"]+)"',b)):cv(f'pet.{q}.h{i}',nm);cv(f'pet.{q}.h{i}.diz',dz)
for q in PK+['dragao_alado']:cp(RP+f'textures/items/pet_{q}.png',f'gui/pet_{q}.png')
print(len(La2),'elementos no arsenal')
exec(open(LOC+'armas_novas.py',encoding='utf-8').read())
