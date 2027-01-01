# 0009. Quem anda procura o caminho

- **Situação:** recusada
- **Quando:** aula 23
- **Vigiada por:** `TerceiraSalaTest`, `OitavaSalaTest`, `DecimaQuartaSalaTest`

## Contexto

Quem anda vai em linha reta. Se bate na parede, tenta pelo outro lado, e às vezes não sai do lugar. Na oitava sala, semente 1, a Raizeira empurra a parede da rodada 4 em diante, com a passagem a duas casas. Em 15 mil batalhas, 10% das vezes em que havia caminho acabam sem chegar mais perto.

## Alternativas

- **Deixar como está.** As salas foram escritas e jogadas assim.
- **Todo mundo procura o caminho mais curto.** Ninguém mais fica preso. Em mil batalhas por sala, as vitórias na oitava vão de 943 a 994, mas na terceira caem de 920 a 327 e na última parede, de 617 a 330. Na terceira, a maga deixa de atirar de trás da parede e anda até os guardiões: ela caía em 80 batalhas e passa a cair em 714.

## Decisão

Não vamos mudar o passo de todo mundo. Procurar o caminho funciona, mas muda a dificuldade de salas prontas, e quem decide a dificuldade é a mestre.

## Consequências

- **Ganho:** as quinze salas continuam como a Carla as jogou.
- **Preço:** alguém ainda vai ficar preso atrás de uma parede, e vai parecer defeito.

## Rever quando

Uma página pedir alguém que dê a volta. Aí será um jeito de agir daquele alguém, e não a regra de todos.
