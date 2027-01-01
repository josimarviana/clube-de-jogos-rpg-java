# 0013. Um servidor de mensagens, num módulo à parte

- **Situação:** aceita
- **Quando:** apêndice do servidor de mensagens
- **Vigiada por:** `FilaNoRabbitTest`

## Contexto

O telão do clube quer ouvir os mesmos avisos que o placar. A fila em arquivo serve a um programa só. Nem todo mundo que usa a Arena tem o Docker, e a Arena compila hoje sem nenhuma biblioteca de fora.

## Alternativas

- **Um arquivo para cada ouvinte.** Não pede nada novo. A mesa passa a conhecer todos os ouvintes, e todos precisam morar neste computador.
- **Trocar a fila da Arena pelo servidor.** Fica uma fila só para manter. Quem não tem o Docker não joga mais.
- **Um módulo à parte, com o mesmo contrato.** A Arena não muda. Passa a haver dois jeitos de fazer a mesma coisa, e os dois precisam de testes.

## Decisão

A pasta `rabbit/` tem o seu próprio `pom.xml` e a única biblioteca de fora. `FilaNoRabbit` cumpre a porta `Fila` e herda o `FilaTest`. A Arena não sabe que ela existe.

## Consequências

- **Ganho:** um ouvinte novo entra sem que a mesa saiba, e os programas podem ir para computadores diferentes.
- **Preço:** é mais um programa para manter de pé. Com ele fora do ar, a mesa não consegue guardar o aviso.

## Rever quando

O clube tiver mais de um computador com a Arena, ou o servidor cair tanto que a mesa precise de uma caixa de saída.
