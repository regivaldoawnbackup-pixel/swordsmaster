# SwordMasters

Versão Fabric (Minecraft Java 1.21.1) do addon SwordMasters. Requer Fabric API. O JEI é opcional: com ele, missões e fusões aparecem na lista de receitas.

- 15 armas elementais em 5 níveis, 572 espadas de fusão, 160 armas elementais e a Espada do Vazio
- 13 minérios, 80 fusões, 80 núcleos e a Bancada de Fusão
- Poder no botão direito, superpoder agachado, passivas, mana e recargas

`ferramentas/porta.py` converte os dados do addon (itens, receitas, textos e texturas) para o formato do Java.

## Versões
- **2.5.0**: lutas com chefes equilibradas. A vida e o dano deles agora acompanham a força de quem luta, medida dentro do jogo em 8 perfis de jogador: os principais duram de 1 a 4 minutos do nível 10 ao 200, um golpe de chefe tira de 5% a 12% da vida mesmo com a melhor armadura, e quem está mal equipado recebe uma ajuda. Escudo e habilidades de defesa continuam valendo por inteiro. Primeiros passos: um cartão no canto da tela leva da primeira pedra ao primeiro chefe em 9 etapas, com prêmio no fim (desliga nas Opções). Corrigido: 6 ou mais pontos em Agilidade fechavam o jogo.
- **2.4.0**: barra de postura embaixo da vida dos chefes: bater sem parar (ou um bloqueio perfeito) quebra a postura, desfaz o ataque dele e o deixa tonto por 4 segundos, levando 50% a mais de dano. Hidra, Devorador, Carcereiro, Arauto, Profeta da Podridão e o Soberano na forma verdadeira param para se curar, e dá para interromper. Jaula, pisão e explosão de areia atordoam o jogador por 1 segundo; o escudo levantado segura, e depois vêm 10 segundos de proteção. Se todos fogem, o chefe recupera a vida. Capítulo novo no livro.
- **2.3.0**: os ataques de chefes e monstros foram refeitos em 3D. Todo golpe mostra antes onde vai bater, com um desenho no chão que acompanha degraus e neve, e depois vem o efeito: espinhos, colunas de luz, relâmpagos, meteoros, ondas de choque, jaula, enxame de morcegos, buraco negro e eclipse. São 9 movimentos de ataque, vultos na investida, corte, garra ou mordida nos golpes de perto e a câmera treme nos pesados (desliga em Opções > Acessibilidade > Inclinação ao levar dano). 33 monstros comuns ganharam um golpe especial.
- **2.2.0**: os 17 chefes ganharam detalhes em 3D: ombreiras em camadas, placas, espinhos, correntes, caveiras, cristais e capas com pregas, e as bordas e runas que eram pintadas agora têm relevo. As armas deles também: pontas na guarda, gemas e correntes. Olhos, gemas, lava e runas de quase todos os monstros brilham no escuro. O mod tem 26 partículas próprias, uma para cada elemento e as gerais (runa, brasa, pena, pétala, esporo, onda de choque, arco de corte), no lugar da poeira colorida: saem do corpo de cada monstro, da arma na mão, da armadura completa e dos golpes. As armas dos chefes deixam rastro, o chão levanta poeira quando eles andam, a metade final da luta solta faíscas vermelhas e o chefe derrotado se desfaz aos poucos. A quantidade continua sendo escolhida nas Opções do painel.
- **2.1.0**: a classe agora é para sempre (a primeira e a segunda), com a tela de escolha refeita no estilo do inventário do Minecraft: seu personagem vestido com o traje e a arma de cada classe, e o botão Classe aleatória. Os artefatos saíram do painel e ganharam um capítulo no livro-guia. As flechas dos arcos elementais têm cor, rastro e o poder do arco, e soltam o poder mesmo batendo no chão. Espadas, adagas e martelos mais fortes a cada nível, e a habilidade Força vai até 50. Onze monstros novos (cinco no mundo normal, três no Nether e três no End) e quatro chefes: Hidra do Pântano, Titã de Areia, Senhor das Brasas e Devorador Estelar, cada um com arena, selo, artefato e arma própria. Quinze estruturas, quinze materiais, quatro comidas e sete artefatos novos. Todas as vilas do Minecraft viraram vilas do mod, maiores, com taverna, templo, biblioteca, mercado, moinho, curral, torres de vigia e portões, em oito estilos. O Orbe das Lâminas funciona só de estar no inventário: as lâminas flutuam nas costas e viram asas, gastando menos mana a cada nível e nenhuma no IV.
- **2.0.0**: orbe em 3D com lâminas que giram nas costas e voam no inimigo, tridente que se arremessa e volta com Lealdade, golpes que fazem o que o nome diz, telas próprias nas mochilas, armaduras mais fortes por nível, 59 artefatos redesenhados com 15 espaços, guia em livro, missões no JEI, masmorra com chave gasta na entrada, baús e 9 itens novos.
- **1.9.0**: aba com 32 espaços de artefato ao lado da armadura, artefatos mais raros, 8 monstros que andam de dia, Lua de Sangue a cada 1 a 10 dias e teclas próprias para poder, superpoder e cada habilidade.
- **1.8.0**: 30 sons próprios (poderes, chefes, Lua de Sangue, combos), 4 mochilas que aparecem nas costas, tecla B e textos para o CurseForge.
- **1.7.0**: 20 pedidos com história nos quatro ofícios, ataques à vila com ondas e Capitão, Berrante de Guerra, guardas na praça e Medalhão das Lâminas.
- **1.6.0**: 2 habilidades novas para Arcano, Guardião, Sanguinário e Invocador, 12 combos e a União de Classes; títulos compridos encolhem para caber na tela.
- **1.5.0**: chefes que crescem com o nível, a vida e o grupo; chefes do Pesadelo com 3 ataques e a Coroa do Pesadelo; masmorra sem fim com maldições, chefe especial a cada 10 andares e recordes.
- **1.4.1**: habilidade Velocidade de Ataque; vida e mana sem limite.
- **1.4.0**: Vila das Lâminas em 4 estilos, 4 ofícios de aldeão com blocos de trabalho, Quadro de Caça, luta com duas lâminas para Guerreiro e Assassino, armas 3D nos monstros e chefes, nível 200 e habilidades até 25.
- **1.2.0**: clãs com guerra entre rivais, Runas de Saque, Barril de XP, nascimentos de monstros iguais aos da addon e guia completo.
- **1.1.0**: Lua de Sangue, Conde Rubro, Mercador das Almas, 3 dificuldades, nível 150 e habilidades até 15.
- **1.0.8**: 160 armas em 3D com as artes novas (adagas, martelos, arcos, cajados e escudos, versões I e II), Trindade das Lâminas, chefes com fúria e ritual, painel com cara de Minecraft.
- **1.0.7**: 148 símbolos de magia, círculos mágicos, 32 estruturas, 3 arenas com pedestal, Masmorra das Almas, X no painel e janela do mod no criativo.
- **1.0.6**: 15 arcos, 15 escudos em 3D com bloqueio perfeito, 4 companheiros que evoluem até o nível 50 e o dragão que dá para montar.
- **1.0.5**: 6 classes, 6 monarcas, 48 habilidades, segunda classe, armas de classe, 15 cajados e 4 livros de magia; aba Classe no painel.
- **1.0.4**: espadas em 3D com as artes novas, 324 armaduras, 60 ferramentas, 55 artefatos, 23 monstros e 13 chefes.
- **1.0.3**: painel (tecla K, editável) com status, 12 habilidades, missões, guia e opções; níveis 1 a 100; barras de vida e mana.
- **1.0.2**: espadas, minérios, fusões, receitas e poderes do addon original.
- **1.0.1**: espadas de Luz e Sombra, conquistas e testes automáticos.
- **1.0.0**: primeira versão, com 6 espadas.
