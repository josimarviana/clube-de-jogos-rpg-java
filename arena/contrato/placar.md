# O contrato do placar

Versão 1. A linha é a mesma do [contrato dos motores](README.md): cinco campos na ida, quatro na volta, em UTF-8.

| jogo | mesa | jogada | detalhe do `sim` |
|---|---|---|---|
| `fim` | o número da mensagem, como `2027-01-08/mesa-1/fim` | quem ganhou | `anotado` ou `repetido` |
| `vitorias` | vazia | de quem | quantas |
| `oi` | vazia | vazia | `placar` |

**São dois números.** O segundo campo é o da **pergunta**, e muda a cada tentativa: serve para achar a resposta certa. O da **mensagem** vem do assunto, e é o mesmo em todas as tentativas: serve para reconhecer a repetida.

**`repetido` é um `sim`.** O ponto está anotado, uma vez só, e quem entrega já pode tirar a mensagem da fila. O mesmo número com outro ganhador recebe `não`: duas partidas usaram o mesmo nome, e alguém precisa olhar.

**`sim` quer dizer *está feito***, e não *chegou*. O serviço só responde depois que a linha foi para o disco.

**A fila entrega pelo menos uma vez.** Ninguém aqui promete *exatamente uma*.

Os exemplos estão em [`exemplos-placar.txt`](exemplos-placar.txt).
