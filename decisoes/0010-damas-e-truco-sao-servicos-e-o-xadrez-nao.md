# 0010. Damas e truco são serviços, e o xadrez não

- **Situação:** aceita
- **Quando:** aula 24
- **Vigiada por:** `ContratoTest`, `PorteiroTest`

## Contexto

A Arena é em Java. O motor das damas é em C++, do livro 1, e o do truco é em Python, do livro 3. O do xadrez é em Java, do livro 2, e já vem num `.jar`. Um programa em Java não chama uma função em Python como se fosse dele.

Medimos a mesma pergunta de xadrez cinco vezes, com 3 mil repetições em cada. Aqui dentro, metade das respostas saiu em até 0,33 ms. Pela rede do mesmo computador, em até 0,6 ms na melhor vez e 1,5 ms na pior.

## Alternativas

- **Reescrever tudo em Java.** Não há rede nem prazo. As regras das damas e do truco passam a existir duas vezes, e um dia as duas cópias discordam.
- **Três serviços.** Todos os jogos ficam iguais, e um pode cair sem levar os outros. O xadrez ganha um prazo, uma porta e um jeito novo de falhar, sem ganhar nada em troca.
- **Serviço só onde a linguagem muda.** São dois jeitos de chamar um motor, e a Arena precisa esconder a diferença atrás de uma porta.

## Decisão

Damas e truco rodam como programas à parte e respondem pela rede. O xadrez continua dentro da Arena. Os três cumprem a mesma interface, `Arbitro`.

## Consequências

- **Ganho:** cada regra continua escrita uma vez só, na linguagem em que nasceu. Se um motor cai, os outros jogos continuam.
- **Preço:** quem joga precisa do compilador de C++ e do Python. Há um contrato para manter, e uma pergunta pode ficar sem resposta. O que fazer nessa hora ainda não está resolvido.

## Rever quando

O xadrez precisar de outro computador, de outra linguagem ou de mudar sem que a Arena pare.
