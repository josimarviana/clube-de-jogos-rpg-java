# 0007. A janela é em JavaFX

- **Situação:** aceita
- **Quando:** vale desde a aula 20, escrita na aula 23
- **Vigiada por:** `CenaTest`, `CamadasTest`

## Contexto

O jogo ganhou uma janela. A turma já tinha feito a tela do xadrez em JavaFX, no livro 2. A maioria das aulas roda só no terminal.

## Alternativas

- **Swing.** Vem com o JDK e não baixa nada. É mais antigo, e a turma passaria a conhecer duas bibliotecas de janela.
- **JavaFX.** A turma já sabe usar. Não vem com o JDK: são cerca de 8 MB a baixar.

## Decisão

A janela usa JavaFX e mora em `gui/`, com um `pom.xml` só dela.

## Consequências

- **Ganho:** quem joga no terminal não baixa nada.
- **Preço:** são dois projetos para compilar e testar.

## Rever quando

O jogo for para o navegador.
