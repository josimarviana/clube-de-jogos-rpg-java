# 0008. O diário sai dos fatos

- **Situação:** aceita
- **Quando:** vale desde a aula 22, escrita na aula 23
- **Vigiada por:** `FatosTest`, `SituacaoTest`, `CronicasTest`

## Contexto

A história da campanha era montada lendo as frases do diário. De 98.235 quedas, 4.394 saíram com o culpado errado. Quando uma frase melhorou, as noites escuras sumiram da história, e nada avisou.

## Alternativas

- **Ler o texto com mais cuidado.** Cada frase nova pede um conserto.
- **Anotar o fato, e tirar dele a frase.** São 37 tipos para escrever, um por coisa que acontece.

## Decisão

A mesa anota um `Fato`. O diário, a crônica e a situação são leituras da mesma lista.

## Consequências

- **Ganho:** a frase pode melhorar sem quebrar a história.
- **Preço:** o nome do fato virou parte do arquivo. Trocar um nome estraga a campanha de ontem.

## Rever quando

O arquivo de uma campanha demorar para abrir. Aí se guarda uma foto de vez em quando.
