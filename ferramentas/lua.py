# 7.5: a Lua Errante, o machado que volta sozinho para a mão; usado por porta.py com uma cópia dos nomes, depois de eras.py
arma_lisa('lua_errante','lua_errante')
item_novo('lua_errante','Lua Errante','Wandering Moon','handheld')
nvs(('reliquia.lua_errante.golpe','A lua corta quem está em volta. Até 2 s depois de voltar para a mão, o golpe bate dobrado','The moon cuts everyone around. Within 2 s of returning to your hand, the hit lands twice'),
 ('reliquia.lua_errante.poder','Agachado: oito luas saem em volta e voltam (40 de mana)','Sneaking: eight moons fly out and come back (40 mana)'),
 ('dica.lua','Botão direito lança: atravessa os inimigos, volta sozinha e fere na volta','Right-click throws it: goes through enemies, returns by itself and hits on the way back'),
 ('dica.soma','Duas adagas: %s de dano por golpe, somando as duas','Two daggers: %s damage per hit, both added up'))
receita('lua_errante',['BJB','BEB',' G '],{'B':IM('barra_celestanio'),'J':IM('joia_7'),'E':IM('essencia'),'G':IM('graveto_divino')})
for o,x in((pt,'\nMachado: Guerreiro, Guardião e Sanguinário. A Lua Errante é o único, e é Divina. O botão direito lança: ela atravessa os inimigos, volta sozinha para a mão e fere de novo na volta. A tecla do poder chama de volta antes da hora. Agachado, ela solta oito luas em volta.'),
 (en,'\nAxe: Warrior, Guardian and Sanguinary. The Wandering Moon is the only one, and it is Divine. Right-click throws it: it goes through enemies, returns to your hand by itself and hits again on the way back. The power key calls it back early. Sneaking, it releases eight moons around you.')):o[f'{M}.guia.classes.texto']+=x
