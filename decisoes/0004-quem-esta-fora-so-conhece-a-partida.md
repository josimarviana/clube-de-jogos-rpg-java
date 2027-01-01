# 0004. Quem está fora só conhece a Partida

- **Situação:** aceita
- **Quando:** vale desde a aula 13, escrita na aula 23
- **Vigiada por:** `PartidaTest`, `CamadasTest`

## Contexto

O painel precisava de 18 classes do motor para mostrar uma ficha, e olhar a ficha mudava a batalha.

## Alternativas

- **Deixar o painel falar com todas.** Nada a escrever, e cada mudança no motor quebra a tela.
- **Uma porta só.** Uma classe a mais, que cresce a cada pedido da tela.

## Decisão

Fora do pacote `rpg`, a batalha se joga pela `Partida`, e o que sai dela não muda a mesa.

## Consequências

- **Ganho:** o motor foi refeito por dentro nas aulas 14 a 19 sem que o painel precisasse conhecer as classes novas.
- **Preço:** a `Partida` só cresce. Cada tela nova pede mais um método.

## Rever quando

Duas telas pedirem à `Partida` coisas que não têm nada em comum.
