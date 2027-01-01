# 0011. O fim da partida passa por uma fila

- **Situação:** aceita
- **Quando:** aula 25
- **Vigiada por:** `FilaEmArquivoTest`, `EntregadorTest`, `NoiteTest`

## Contexto

O placar é um programa à parte. Quando uma partida acaba, ele precisa saber, mas a mesa não precisa esperar por ele. Uma pergunta sem resposta pode ser feita de novo, porque não muda nada. Um ponto anotado de novo conta duas vezes.

## Alternativas

- **A mesa chama o placar.** É o mais curto. Com o placar fora do ar, a mesa espera por quem não faz falta ao jogo, ou o ponto se perde.
- **Uma fila na memória.** A mesa não espera. Se a Arena cai, os avisos caem com ela.
- **Uma fila num arquivo.** Os avisos sobrevivem à queda da Arena. Serve a um programa só, neste computador.
- **Um servidor de mensagens.** Serve a muitos programas e computadores. É mais um programa para instalar e manter de pé.

## Decisão

A mesa guarda o aviso numa fila em arquivo, e um entregador o leva ao placar. A fila fica atrás de uma porta, `Fila`. Ela entrega pelo menos uma vez, e o placar descarta a repetida pelo número, que vem do assunto.

## Consequências

- **Ganho:** com o placar fora do ar, ninguém para de jogar. Nem a queda da Arena nem a do placar perdem ou repetem um ponto.
- **Preço:** o placar mostra a vitória depois, e não na hora. Uma mensagem sem recibo segura as que vêm atrás. Se o disco quebrar, a fila vai junto: há uma cópia só.

## Rever quando

Outro programa quiser ouvir os mesmos avisos, ou a Arena e o placar forem para computadores diferentes.
