# 0012. Onde o grupo parou sai dos fatos

- **Situação:** aceita
- **Quando:** aula 26
- **Vigiada por:** `CampanhaTest`, `EnredoTest`, `JornadaTest`

## Contexto

A campanha tem quinze salas e não se joga numa tarde só. Quem volta precisa abrir na sala certa. A crônica da aula 22 já guarda cada batalha que acabou, com o nome da sala e quem venceu.

## Alternativas

- **Um arquivo com o número da próxima sala.** É uma linha para gravar e uma para ler. Passa a haver dois arquivos que dizem a mesma coisa. Se o programa cai entre uma gravação e a outra, eles discordam. Se a Carla põe uma página no meio, o número aponta para a sala errada.
- **Guardar a partida inteira.** Dá para parar no meio de uma batalha. Cada lista nova do `Jogo` muda o formato do arquivo.
- **Perguntar à crônica.** A próxima sala é a primeira do enredo que ninguém venceu. Não há nada novo para gravar. É preciso ler a crônica inteira para saber uma coisa só.

## Decisão

A campanha lê os fatos e procura, no enredo, a primeira sala sem vitória. Não existe outro arquivo de progresso.

## Consequências

- **Ganho:** o jogo e a história contada não têm como discordar, e a Carla pode pôr uma página no meio.
- **Preço:** quem sai no meio de uma batalha recomeça aquela sala. Quem apaga a crônica apaga a campanha.

## Rever quando

Uma sala demorar tanto que recomeçá-la doa, ou a crônica ficar grande a ponto de demorar para abrir.
