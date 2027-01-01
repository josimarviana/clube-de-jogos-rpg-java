# 0006. As páginas chegam por uma porta

- **Situação:** aceita
- **Quando:** vale desde a aula 21, escrita na aula 23
- **Substitui:** [0003](0003-o-motor-le-a-pasta-da-campanha.md)
- **Vigiada por:** `HexagonoTest`, `CadernosTest`, `CamadasTest`

## Contexto

O Bruno levou as classes num pendrive para o computador da Arena, e o jogo não abriu: faltava a pasta `campanha`. Sem ela, só 121 dos 773 testes passavam.

## Alternativas

- **Escrever o caminho completo da pasta.** Funciona no computador de uma pessoa.
- **Copiar a pasta junto, sempre.** Funciona até alguém esquecer.
- **O motor pede a página, e quem abre o jogo diz de onde ela vem.** Mais uma interface e mais um pacote.

## Decisão

O motor só conhece o `Caderno`. Quem abre arquivo fica no pacote `arquivos`.

## Consequências

- **Ganho:** o jogo roda longe da pasta do projeto, e os testes escrevem a própria campanha.
- **Preço:** para saber de onde veio uma página, é preciso olhar em dois lugares.

## Rever quando

Alguém quiser mudar a campanha durante a batalha. Hoje a porta só lê.
