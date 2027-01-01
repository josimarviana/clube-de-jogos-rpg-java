# A janela do RPG

O jogo do clube numa janela, com o arraial em cima e a sala embaixo. A aula que explica esta pasta é a 20, sobre camadas e MVC.

## Rodar

Você precisa do JDK 21 e de um computador com ambiente gráfico. Na raiz do repositório:

```bash
./mvnw -f gui/pom.xml javafx:run "-Djavafx.args=sala-14 14"
```

São a sala e a semente. Para a campanha inteira, da aula 26, use `-Djavafx.args=campanha`. Na primeira vez, o Maven baixa o JavaFX para o seu sistema (Windows, Linux ou Mac), cerca de 8 MB. Você não instala o JavaFX à mão.

**Laboratório sem internet:** rode o comando uma vez com rede em cada computador. Depois, acrescente `-o` logo depois de `./mvnw`.

## O que tem aqui

| Arquivo | O que faz |
|---|---|
| `src/janela/Programa.java` | abre a janela: cria a partida, o controle e as visões, e assina o que elas ouvem |
| `src/janela/Cena.java` | o que se olha: a `Rua`, com o arraial, e o `Mapa`, com a sala |
| `src/janela/Comandos.java` | os botões, que viram pedidos ao `Controle`, e o diário |
| `src/janela/Jornada.java` | a campanha inteira: o que se lê, a sala e o botão que leva adiante (aula 26) |
| `src/janela/Cores.java` | as cores do livro |
| `tests/janela/` | os testes |

As classes do jogo vêm de `src/main/java`: o `pom.xml` daqui compila as duas pastas juntas. O caminho contrário não existe: o jogo não sabe que há uma janela.

## Testar

```bash
./mvnw -f gui/pom.xml test
```

Nenhuma janela se abre. Os testes da `Cena` rodam em qualquer computador. Os dos `Comandos` e os da `Jornada` precisam de um ambiente gráfico, porque um botão do JavaFX só nasce com a tela ligada; sem ela, são pulados.
