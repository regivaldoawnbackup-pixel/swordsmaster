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
for c,l in dict(guerreiro=(('Ciclone de Lâminas','Blade Cyclone','gira por 2,5 s puxando e cortando em volta, e termina numa explosão; precisa de duas lâminas','spins for 2.5 s pulling and cutting around, ending in a blast; needs two blades',30,14),('Corte em X','Cross Slash','lança dois cortes de 18 blocos, um de cada elemento; precisa de duas lâminas','launches two 18-block slashes, one of each element; needs two blades',45,22)),
 assassino=(('Dança das Adagas','Dagger Dance','passa por até 7 inimigos cortando duas vezes cada, sem poder ser ferido, e volta; precisa de duas lâminas','dashes through up to 7 enemies, cutting twice each, untouchable, then returns; needs two blades',30,14),('Leque Sombrio','Shadow Fan','lança 10 lâminas que ferem na ida e na volta; precisa de duas lâminas','throws 10 blades that hit on the way out and back; needs two blades',45,22)),
 arcano=(('Corrente Arcana','Arcane Chain','um raio salta entre até 9 inimigos, mais forte a cada salto','a bolt leaps between up to 9 enemies, stronger with each leap',22,10),('Raio Prismático','Prismatic Ray','feixe que segue a sua mira por 2,5 s, com 24 blocos de alcance','a beam that follows your aim for 2.5 s, with a 24-block range',45,20)),
 guardiao=(('Cruz Sagrada','Sacred Cross','pilares de luz ferem e enfraquecem em cruz, e curam 15% da vida dos aliados','pillars of light hit and weaken in a cross, and heal allies for 15% health',25,12),('Santuário','Sanctuary','cúpula de 8 s que barra monstros e flechas e cura quem está dentro','8 s dome that keeps monsters and arrows out and heals those inside',50,28)),
 sanguinario=(('Estacas de Sangue','Blood Spikes','estacas correm 13 blocos à frente, erguem os inimigos e devolvem vida','spikes run 13 blocks ahead, launch enemies and give health back',25,11),('Névoa Rubra','Crimson Mist','por 6 s uma névoa segue você, fere em volta, cura e corta 60% do dano que você leva','for 6 s a mist follows you, hurts around, heals and cuts 60% of damage taken',45,22)),
 invocador=(('Leque de Lâminas','Blade Burst','16 lâminas se armam em volta e disparam para todos os lados','16 blades gather around you and fly in every direction',25,11),('Guerreiros do Vazio','Void Warriors','chama 3 soldados que lutam por você e acerta 6 inimigos na chegada','calls 3 soldiers that fight for you and strikes 6 enemies on arrival',50,28))).items():
    for i,(a,b_,d,e,m,s) in enumerate(l,4):
        for k,q in((f'hc.{c}.{i}',(a,b_)),(f'hc.{c}.{i}.diz',(d.replace('%','%%'),e.replace('%','%%')))):pt[f'{M}.{k}'],en[f'{M}.{k}']=q
        HL.append(f'{c} {i} {m} {s}')
for c,q in dict(guerreiro=('Segure uma lâmina em cada mão: a outra bate junto (70% do dano com duas espadas), você ataca 25% mais rápido e, a cada 5 golpes, solta um corte em X.','Hold a blade in each hand: the other strikes too (70% damage with two swords), you attack 25% faster and every 5 hits release a cross slash.'),assassino=('Segure uma lâmina em cada mão: a outra bate junto (com duas adagas, o dano das duas se soma), você ataca 25% mais rápido e, a cada 5 golpes, solta um corte em X.','Hold a blade in each hand: the other strikes too (with two daggers, both damages add up), you attack 25% faster and every 5 hits release a cross slash.')).items():
    pt[f'{M}.classe.{c}.p3'],en[f'{M}.classe.{c}.p3']='Duas Lâminas','Dual Blades';pt[f'{M}.classe.{c}.p3.diz'],en[f'{M}.classe.{c}.p3.diz']=(x.replace('%','%%') for x in q)
pt[f'{M}.aviso.duas_laminas'],en[f'{M}.aviso.duas_laminas']='Segure uma espada ou adaga em cada mão','Hold a sword or dagger in each hand'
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
