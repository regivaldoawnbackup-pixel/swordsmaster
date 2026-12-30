# 7.5 e 7.6: a Lua Errante, o machado que volta sozinho para a mão, em sete raridades; usado por porta.py com uma cópia dos nomes, depois de eras.py
_FA=(('Nova','New'),('Crescente','Crescent'),('Quarto','Quarter'),('Gibosa','Gibbous'),('Cheia','Full'),('Sangue','Blood'),('Eclipse','Eclipse'))
_ME=('cinzanio','verdanio','azuranio','violanio','douranio','rubranio','celestanio')
_lua=lambda k:'lua_errante'+(f'_{k}' if k<7 else '')
for _k in range(1,8):
    i=_lua(_k);arma_lisa(i,'lua_errante');item_novo(i,f'Lua Errante ({_FA[_k-1][0]})',f'Wandering Moon ({_FA[_k-1][1]})','handheld')
    _q={'B':IM('barra_'+_ME[_k-1]),'J':IM(f'joia_{_k}'),'G':IM('graveto_divino')}
    if _k==1:receita(i,['BBB','BJ ',' G '],_q)
    else:w(f'data/{M}/recipe/{i}.json',{'type':f'{M}:fusao','pattern':['BJB','BLB',' G '],'key':{**_q,'L':IM(_lua(_k-1))},'result':{'id':f'{M}:{i}','count':1}})
nvs(('reliquia.lua_errante.golpe','A lua corta quem está em volta. Até 2 s depois de voltar para a mão, o golpe bate dobrado','The moon cuts everyone around. Within 2 s of returning to your hand, the hit lands twice'),
 ('reliquia.lua_errante.poder','Agachado: %s luas saem em volta e voltam (40 de mana)','Sneaking: %s moons fly out and come back (40 mana)'),
 ('dica.lua','Botão direito lança: atravessa até %s, volta sozinha e fere na volta','Right-click throws it: goes through up to %s, returns by itself and hits on the way back'),
 ('dica.lua.todos','Botão direito lança: atravessa todos, volta sozinha e fere na volta','Right-click throws it: goes through everyone, returns by itself and hits on the way back'),
 ('dica.soma','Duas adagas: %s de dano por golpe, somando as duas','Two daggers: %s damage per hit, both added up'))
for o,x in((pt,'\nMachado: Guerreiro, Guardião e Sanguinário. É a Lua Errante, em sete raridades: Nova, Crescente, Quarto, Gibosa, Cheia, Sangue e Eclipse. A primeira sai na mesa de trabalho, com Cinzânio; as outras, na Bancada de Fusão, e guardam as runas da anterior. O botão direito lança: ela atravessa os inimigos, volta sozinha para a mão e fere de novo na volta. A tecla do poder chama antes da hora. Agachado, ela solta luas em volta, de duas a oito.'),
 (en,'\nAxe: Warrior, Guardian and Sanguinary. It is the Wandering Moon, in seven rarities: New, Crescent, Quarter, Gibbous, Full, Blood and Eclipse. The first is made at the crafting table with Cinzanium; the others, at the Fusion Table, keeping the runes of the previous one. Right-click throws it: it goes through enemies, returns to your hand by itself and hits again on the way back. The power key calls it early. Sneaking, it releases moons around you, from two to eight.')):o[f'{M}.guia.classes.texto']+=x
