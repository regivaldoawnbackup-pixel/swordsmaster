# 7.4: os quatro guardiões novos entram na lista de monstros antes dos troféus e das partículas; usado por porta.py
# ---------- os guardiões: nome, números, animação e saque ----------
_an=json.load(open(AS+'animacoes.json'))
_an['mares_mexe']={f'tent{k}{c}':{'rotation':[f'math.sin(query.anim_time * {62+k*5} + {k*60-j*48}) * {5+j*4}',0,f'math.sin(query.anim_time * {48+k*6} + {k*75-j*52}) * {4+j*4}']} for k in range(6) for j,c in enumerate('abcd')}
_an['abismo_mexe']={**{f'cauda{i}':{'rotation':[f'math.sin(query.anim_time * 70 - {i*46}) * {4+i*3}',0,f'math.sin(query.anim_time * 55 - {i*50}) * {4+i*3}']} for i in range(4)},'halo':{'rotation':['math.sin(query.anim_time * 40) * 8','query.anim_time * 34',0]},
 'garra_d':{'rotation':['math.sin(query.anim_time * 80) * 7 - 10',0,'math.sin(query.anim_time * 60) * 6']},'garra_e':{'rotation':['math.sin(query.anim_time * 80 + 90) * 7 - 10',0,'math.sin(query.anim_time * 60 + 60) * -6']}}
json.dump(_an,open(AS+'animacoes.json','w'),separators=(',',':'))
GUARDAS=(('guarda_aurora','3700 17 0.33 1.3 3.5 1.55 1 0 1 1.0 1200 1800','#f0e8dc','#ffc860','olhar,flutuar,atacar','gema_luz*10*20,essencia*1*2,joia_3*1*2','Guardião da Aurora','Guardian of Dawn'),
 ('guarda_mares','4200 18 0.31 1.5 3.6 1.55 0 0 1 1.0 1200 1800','#124a5e','#30d8f0','olhar,flutuar,atacar,mares_mexe','gema_agua*10*20,essencia*1*2,joia_3*1*2','Guardião das Marés','Guardian of the Tides'),
 ('guarda_montanhas','5000 21 0.22 2.8 4.3 1.5 1 0 1 1.0 1200 1800','#5a5650','#dca03c','olhar,golem_parado,golem_andar,golem_atacar','gema_terra*10*20,essencia*1*2,joia_3*1*2','Guardião das Montanhas','Guardian of the Mountains'),
 ('guarda_abismo','3900 18 0.34 1.8 3.4 1.5 1 0 1 1.0 1200 1800','#141a2c','#60f0dc','flutuar,atacar,abismo_mexe','gema_vazio*10*20,essencia*1*2,joia_3*1*2','Guardião do Abismo','Guardian of the Abyss'))
for n,num,c1,c2,an,sq,a,b in GUARDAS:
    acresc('monstros.txt',f'{n} {num} {c1} {c2} {an} {sq}');pt[f'entity.{M}.{n}'],en[f'entity.{M}.{n}']=a,b;o=f'ovo_{n}';pt[f'item.{M}.{o}'],en[f'item.{M}.{o}']='Ovo de '+a,b+' Spawn Egg';w(f'assets/{M}/models/item/{o}.json',{'parent':'minecraft:item/template_spawn_egg'})
for k,a,b in(('guarda_aurora','Guardião do Monarca da Aurora. Os feixes giram devagar: ande junto com eles.','Guardian of the Monarch of Dawn. The beams turn slowly: walk along with them.'),('guarda_mares','Guardião do Monarca das Marés. A onda sempre deixa uma brecha.','Guardian of the Monarch of the Tides. The wave always leaves a gap.'),
 ('guarda_montanhas','Guardião do Monarca das Montanhas. Lento e muito pesado: não pare embaixo das pedras.','Guardian of the Monarch of the Mountains. Slow and very heavy: do not stop under the rocks.'),('guarda_abismo','Guardião do Monarca do Abismo. Quando o olho carregar, vire de costas.','Guardian of the Monarch of the Abyss. When the eye charges, turn your back.')):nv('bicho.'+k,a,b)
