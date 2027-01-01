# 0005. Os danos ficam numa tabela

- **Situação:** aceita
- **Quando:** vale desde a aula 19, escrita na aula 23
- **Vigiada por:** `DanosTest`

## Contexto

O fogo derrete o gelo, o gelo racha a pedra, a pedra abafa o fogo. O efeito depende de dois lados ao mesmo tempo: do que o golpe é feito e do que o alvo é feito. Quem muda essa regra é a Carla.

## Alternativas

- **Um `if` dentro do outro.** Foi a primeira versão, e errou o granito.
- **Visitor.** O compilador cobra cada par que faltar. Custou trinta métodos de uma linha, e todos devolviam uma de quatro palavras.
- **Uma tabela em texto.** Uma linha por matéria. O compilador não vê o que falta; quem vê é a leitura do arquivo.

## Decisão

A regra mora em `campanha/danos.txt`, e a classe `Danos` a lê inteira antes da batalha.

## Consequências

- **Ganho:** a Carla muda uma palavra e joga.
- **Preço:** o erro de digitação só aparece ao abrir o jogo, e não ao compilar.

## Rever quando

Um efeito precisar de conta, e não de uma palavra da tabela.
