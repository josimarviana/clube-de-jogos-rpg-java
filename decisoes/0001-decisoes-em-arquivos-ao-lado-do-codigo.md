# 0001. Decisões em arquivos ao lado do código

- **Situação:** aceita
- **Quando:** aula 23
- **Vigiada por:** `DecisoesTest`

## Contexto

Ninguém soube dizer por que o mapa é uma grade. O código mostra o que foi feito, e a mensagem do commit diz o que mudou. Nenhum dos dois diz o que foi deixado de lado. O Bruno gastou um fim de semana refazendo uma conversa que já tinha acontecido.

## Alternativas

- **Conversar.** Não custa nada e some. Quem entra no clube depois não estava lá.
- **Um documento grande.** Cabe tudo, e por isso ninguém o atualiza.
- **Comentário no código.** Fica perto, mas não há onde pôr uma decisão que passa por dez arquivos, nem a que foi recusada.
- **Um arquivo curto por decisão, no repositório.** Muda junto com o código e aparece na mesma revisão. Alguém precisa lembrar de escrever.

## Decisão

Cada decisão que custa caro desfazer ganha um arquivo nesta pasta, com número e no formato do `modelo.md`. Depois de aceita ou recusada, ela não é reescrita: se mudarmos de ideia, escrevemos outra, e na antiga só a situação muda.

## Consequências

- **Ganho:** a próxima pessoa lê o motivo antes de mexer.
- **Ganho:** escrever obriga a turma a discordar na hora, e não depois.
- **Preço:** dá trabalho, e registro velho engana mais do que registro nenhum.

## Rever quando

A pasta passar de umas trinta decisões e ninguém mais achar nada nela.
