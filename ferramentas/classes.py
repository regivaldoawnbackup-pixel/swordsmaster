# Textos e números das classes, monarcas, armas de classe, magias e cajados; usado por porta.py
HL=[]
def cv(k,s):
    a,b=tx2(s.encode().decode('unicode_escape') if '\\u' in s else s);pt[f'{M}.{k}'],en[f'{M}.{k}']=a.strip(),b.strip()
def bloco2(src,ini,fim,g,chaves):
    s=js(src);s=s[s.index(ini):];s=s[:s.index(fim)]
    for i,c in enumerate(chaves):
        p=s.index(f'\n  {c}: {{');q=s.index(f'\n  {chaves[i+1]}: {{') if i+1<len(chaves) else len(s);b=s[p:q]
        yield c,b
AT=r'nome: "([^"]+)", mana: (\d+), seg: ([\d.]+), diz: "([^"]+)"'
CL='guerreiro assassino arcano guardiao sanguinario invocador'.split();MO='crepusculo inverno cinzas tempestade podridao lua'.split()
for g,src,ini,fim,ch in(('classe','classes.js','export const CLASSES','// ---------- Estado',CL),('monarca','monarcas.js','export const MONARCAS','// ---------- Quem é o quê',MO)):
    for c,b in bloco2(src,ini,fim,g,ch):
        cv(f'{g}.{c}',re.search(r'nome: "([^"]+)"',b).group(1));cv(f'{g}.{c}.resumo',re.search(r'resumo: "([^"]+)"',b).group(1))
        for i,(n,d) in enumerate(re.findall(r'\["([^"]+)", "([^"]+)"\]',b)[:3]):cv(f'{g}.{c}.p{i}',n);cv(f'{g}.{c}.p{i}.diz',d)
        for i,(n,m,s,d) in enumerate(re.findall(AT,b)):cv(f'hc.{c}.{i}',n);cv(f'hc.{c}.{i}.diz',d);HL.append(f'{c} {i} {m} {s}')
mg=js('magias.js')
ar=mg[mg.index('const ARMAS'):]
for q in 'martelo_guerra kunai_sombria maca_sagrada ceifa_rubra orbe_laminas'.split():
    b=ar[ar.index(f'\n  {q}: {{'):]
    for i,(n,m,s,d) in enumerate(re.findall(AT,b)[:2]):cv(f'hc.{q}.{i}',n);cv(f'hc.{q}.{i}.diz',d);HL.append(f'{q} {i} {m} {s}')
b=mg[mg.index('const MAGIAS'):mg.index('const escolhas')]
for i,(k,n,m,s,d) in enumerate(re.findall(r'id: "(\w+)", '+AT,b)):cv(f'hc.magia.{i}',n);cv(f'hc.magia.{i}.diz',d);HL.append(f'magia {i} {m} {s}')
ARS=dado('armaduras_dados.js','ARSENAL')
for e,a in ARS.items():
    T2(f'cajado.{e}',a['magia']);T2(f'cajado.{e}.diz',a['magiaDiz']);T2(f'cajado.{e}.flecha',a['flecha']);HL.append(f'forca_{e} 0 0 {a["forca"]}')
open(R+'habilidades.txt','w').write('\n'.join(HL)+'\n')
print(len(HL),'linhas de habilidades')
ARMC=[f'{q}{n}' for q in('martelo_guerra','kunai_sombria','maca_sagrada','ceifa_rubra','orbe_laminas') for n in('','_2','_3','_4')]
CJ=[f'cajado_{e}' for e in ARS];LV=[f'livro_magia_{n}' for n in range(1,5)]
for i in ARMC+CJ+LV+['calice_graal','chave_monarca']:
    simples(i,'handheld' if i in ARMC+CJ and not i.startswith('orbe') else 'generated');novos.add(i)
    c=json.load(open(BP+f'items/{i}.json'))['minecraft:item']['components']
    HL.append(f"item_{i} {c.get('minecraft:damage',0)} {c.get('minecraft:durability',{}).get('max_durability',0)} 0")
open(R+'habilidades.txt','w').write('\n'.join(HL)+'\n')
for c in CL:cp(RP+f'textures/items/classe_{c}.png',f'gui/classe_{c}.png')
for c in MO:cp(RP+f'textures/items/monarca_{c}.png',f'gui/monarca_{c}.png')
