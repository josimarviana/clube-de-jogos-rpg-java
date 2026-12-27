# Clube de Jogos: RPG em Java

Repositório do livro **Arquitetura e Padrões de Projeto em Java**, da série Clube de Jogos do Córrego Rico, de Josimar Viana Silva. O livro e as aulas estão em <https://cursos.corregorico.com.br>.

Aqui você recebe um jogo **pronto e mal arrumado**: o protótipo do Bruno, um RPG tático que roda no terminal. O livro o reforma, uma aula de cada vez, sem quebrar a batalha.

## O que tem aqui

| Pasta | O que é |
|---|---|
| `src/main/java/rpg/` | o jogo: `Jogo`, que faz tudo, e o `Main` |
| `campanha/` | o mapa e os personagens da primeira página das *Crônicas do Córrego Rico* |
| `src/test/java/rpg/` | os testes de cada aula |
| `src/test/resources/aprovados/` | os textos aprovados (aula 2) |

## Como jogar

Você precisa do JDK 21. O Maven vem junto, no `mvnw` (no Windows, `mvnw.cmd`).

```bash
./mvnw -q compile
java -cp target/classes rpg.Main
```

A batalha inteira fica gravada em `batalha.txt`.

## Como rodar os testes

```bash
./mvnw test                              # todos
./mvnw test -Dtest=JogoTest              # aula 1
./mvnw test -Dtest='BatalhaInteiraTest,RegrasTest,AprovacaoTest'   # aula 2
```

Quando um texto aprovado muda, o teste falha e deixa um arquivo `.recebido.txt` ao lado do aprovado. Leia a diferença. Se a mudança foi de propósito, troque o aprovado pelo recebido. Se não foi, desfaça o que mudou.

## Por onde começar

Cada aula tem uma etiqueta (`aula-01`, `aula-02`...), com o código **no fim** daquela aula. Para fazer a aula 2, comece da etiqueta `aula-01` num ramo seu:

```bash
git switch -c minha-aula-02 aula-01
```

O jogo tem defeitos conhecidos, e alguns testes os registram de propósito. Não corrija antes de a aula pedir.

## A CI

A cada push, o GitHub compila tudo e roda todos os testes.

## Licença

O código é MIT (veja `LICENSE`). Textos e imagens são CC BY 4.0.
