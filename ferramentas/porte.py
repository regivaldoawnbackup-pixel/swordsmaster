# 6.9: cada classe usa só as armas dela; usado por porta.py com uma cópia dos nomes. As famílias estão em classe/Porte.java
nvs(('aviso.nao_e_sua','Só %s sabe usar isto','Only %s can use this'),('dica.classes','Classes: %s','Classes: %s'),
 ('missao.magia.como','Faça um cajado na bancada comum, 3 pedras, 1 material e 1 Graveto Divino, e lance uma magia. Se a sua classe não usa cajado, basta usar uma habilidade dela.','Craft a staff at a crafting table, 3 stones, 1 material and 1 Divine Stick, and cast a spell. If your class does not use staffs, using one of its abilities is enough.'),
 ('missao.perfeito.como','Com um escudo elemental, agache bem na hora do golpe: é o bloqueio perfeito. Se a sua classe não usa escudo, vale a esquiva perfeita.','With an elemental shield, sneak right as the hit lands: that is the perfect block. If your class does not use shields, a perfect dodge counts.'))
_T='swordmasters.guia.classes.texto'
def _troca(o,a,b):
    assert a in o[_T],a
    o[_T]=o[_T].replace(a,b)
_troca(pt,'Cajados funcionam para todos: use para lançar','Cajados são do Arcano e do Invocador: use para lançar')
_troca(pt,'só o Arcano lê as magias, mas carregar o livro dá bônus para qualquer um.','são só do Arcano, e carregar o livro já dá bônus.')
_troca(en,'Staffs work for everyone: use to cast','Staffs belong to the Arcanist and the Summoner: use to cast')
_troca(en,'only the Arcanist reads the spells, but carrying the book gives everyone bonuses.','they belong only to the Arcanist, and just carrying the book gives bonuses.')
pt[_T]+='\nCada classe usa só as armas dela. Com duas classes, valem as das duas; a arma errada não bate, não solta poder e não defende. A dica de cada arma mostra de quem ela é.\nEspadas: Guerreiro, Guardião e Invocador.\nKatanas: Guerreiro, Assassino e Sanguinário.\nFoice, tridente e lança: Guardião, Sanguinário, Arcano e Arqueira.\nAdagas: Assassino, Sanguinário e Arqueira.\nMartelos e escudos: Guerreiro e Guardião.\nArcos: Arqueira.\nA Espada do Vazio, a Trindade, as armaduras elementais, as ferramentas e os artefatos são de todos. Quem ainda não escolheu classe experimenta tudo.'
en[_T]+='\nEach class uses only its own weapons. With two classes, both sets count; the wrong weapon does not hit, releases no power and does not block. Each weapon tooltip shows who it belongs to.\nSwords: Warrior, Guardian and Summoner.\nKatanas: Warrior, Assassin and Sanguinary.\nScythe, trident and spear: Guardian, Sanguinary, Arcanist and Archer.\nDaggers: Assassin, Sanguinary and Archer.\nHammers and shields: Warrior and Guardian.\nBows: Archer.\nThe Void Sword, the Trinity, elemental armor, tools and artifacts are for everyone. Those who have not chosen a class yet can try everything.'
