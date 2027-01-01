# O contrato entre a Arena e os motores

Versão 1. Quem pergunta e quem responde são programas diferentes, em linguagens diferentes. Isto é tudo o que um sabe do outro.

**Uma linha de ida, uma linha de volta.** O texto vai em UTF-8, e os campos são separados por `;`. Nenhum campo pode ter `;` nem quebra de linha.

| | campos |
|---|---|
| pedido | `versão;número;jogo;mesa;jogada` |
| resposta | `versão;número;resposta;detalhe` |

- **versão**: `1`. Quem não fala a versão pedida responde `erro`.
- **número**: escolhido por quem pergunta. A resposta traz o mesmo.
- **jogo**: `damas` ou `truco`. Com `oi`, mesa e jogada vão vazias, e o motor diz quem é e que regras conhece.

| jogo | mesa | jogada | detalhe do `sim` |
|---|---|---|---|
| `damas` | os lances já jogados, do primeiro ao último, com espaço entre eles | o lance novo, como `22-18` ou `18x11` | quem joga agora, `brancas` ou `pretas`, ou `acabou` |
| `truco` | `mineiro`, ou `paulista` e a vira, como `paulista 6♥` | as quatro cartas da vaza, na ordem em que caíram | o lugar de quem levou, de 0 a 3, ou `cangou` |

| resposta | quer dizer | o detalhe |
|---|---|---|
| `sim` | a jogada vale | o da tabela acima |
| `não` | entendi a pergunta, e a jogada não vale | o motivo, para mostrar a quem jogou |
| `erro` | não entendi a pergunta | o motivo, para quem programou |

**Prazo.** Quem pergunta espera até 500 ms. Passou disso, não há resposta, e ninguém sabe se a jogada vale. Não é um `não`.

**Fim.** Quando a entrada do motor fecha, ele termina.

**O que pode mudar sem trocar a versão:** o texto do detalhe de `não` e de `erro`. Nenhum programa deve decidir nada por esse texto. Mudou um campo, a ordem ou o sentido de uma palavra, a versão é outra.

Os exemplos estão em [`exemplos.txt`](exemplos.txt), e os testes dos dois lados passam por eles.
