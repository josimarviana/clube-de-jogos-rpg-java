# A Arena e os motores

Uma jogada vale? A Arena, em Java, pergunta a quem sabe: as damas a um programa em C++, o truco a um programa em Python. O xadrez ela confere sozinha. O porquê está na [decisão 0010](../decisoes/0010-damas-e-truco-sao-servicos-e-o-xadrez-nao.md).

| Pasta | O que é |
|---|---|
| `contrato/` | [o combinado](contrato/README.md) entre quem pergunta e quem responde, com [exemplos](contrato/exemplos.txt) que os testes leem, e [o do placar](contrato/placar.md) |
| `src/arena/` | `Arbitro` é a porta, `ArbitroDeXadrez` e `ArbitroNaRede` a cumprem, `Arena` escolhe, e `Parecer` é o que volta. `Porteiro` põe na rede um programa que só lê e escreve linhas |
| `src/arena/`, desde a aula 25 | `ArbitroQueInsiste` repete a pergunta sem resposta, `MesaDeTruco` espera o juiz, `Fila` guarda os avisos (`FilaNaMemoria` e `FilaEmArquivo`), `Entregador` os leva ao `Destino`, e `ServicoDePlacar` os anota |
| `src/arena/`, desde a aula 26 | `FimDaCampanha` lê a crônica do RPG e põe o resultado na fila. A Arena conhece o RPG, e o RPG não sabe que ela existe |
| `motores/damas/` | o serviço em C++: `conversa.cpp` lê e responde, e um dos dois `juiz-do-*.cpp` decide |
| `motores/truco/` | o serviço em Python: `conversa.py` lê e responde, com o `caderno.py` ou com o `do_motor.py` |
| `tests/` | os testes, quatro motores de mentira e a `Medida`, que compara o xadrez com rede e sem rede |
| `lib/` | `motores-referencia.jar`, o mesmo do [repositório da Arena do livro 4](https://github.com/josimarviana/clube-de-jogos-arena-backend-java), do mesmo autor e com a mesma licença. Daqui só se usa o xadrez |

## Como rodar

Você precisa do JDK 21, do `g++` do livro 1 e do Python 3 do livro 3. Rode da pasta do projeto:

```bash
./mvnw -q -f arena/pom.xml compile
g++ -std=c++20 -O2 -o arena/target/damas arena/motores/damas/conversa.cpp arena/motores/damas/juiz-do-caderno.cpp
java -cp arena/target/classes:arena/lib/motores-referencia.jar arena.Conferencia arena/target/damas python3
```

No Windows, no Git Bash, troque os `:` do `-cp` por `;`, ponha o `-cp` inteiro entre aspas e use `arena/target/damas.exe`. Se o Python se chamar `python`, use esse nome.

Também dá para conversar com um motor sozinho, sem rede:

```bash
echo '1;1;damas;;22-18' | arena/target/damas
echo '1;1;truco;mineiro;4♣ 7♠ 3♥ K♦' | python3 arena/motores/truco/conversa.py
```

O Maven avisa que o `.jar` está dentro do projeto. É de propósito: assim ele viaja junto, como no livro 4.

A noite de truco, em que o juiz cai, o placar demora a abrir e a Arena cai também, só pede o Python:

```bash
java -cp arena/target/classes arena.Noite python3
```

Os arquivos dela ficam numa pasta temporária e são apagados no fim. O porquê da fila está na [decisão 0011](../decisoes/0011-o-fim-da-partida-passa-por-uma-fila.md).

Quando a campanha do RPG acaba, o resultado vai para o placar pela mesma fila. Rode da pasta em que está a `cronica.fatos`:

```bash
java -cp arena/target/classes arena.FimDaCampanha guardar sexta "Ana e Carla"
java -cp arena/target/classes arena.FimDaCampanha entregar
```

O primeiro comando não precisa do placar: o aviso fica em `fila.txt`. O segundo abre o placar e entrega.

## Com os motores que você escreveu

As regras que vêm aqui são as que estão impressas nos livros: as damas até a aula 24 do livro 1, sem captura em cadeia nem dama que voa, e a vaza da aula 27 do livro 3. O seu motor sabe mais. Para ligá-lo, deixe os três repositórios lado a lado e, no das damas, rode `make` antes:

```bash
D=../clube-de-jogos-damas-cpp
g++ -std=c++20 -O2 -I $D/contracts -o arena/target/damas arena/motores/damas/conversa.cpp arena/motores/damas/juiz-do-motor.cpp $D/motor.o $D/avaliar.o $D/partidas.o $D/posicoes.o $D/comandos.o
echo '1;1;oi;;' | arena/target/damas
echo '1;1;oi;;' | python3 arena/motores/truco/conversa.py ../clube-de-jogos-baralho-python
```

Se você dividiu o `motor.cpp` em mais arquivos, na aula 22 do livro 1, ponha todos os `.o`. Nenhuma linha da Arena muda.

## Como rodar os testes

```bash
./mvnw -f arena/pom.xml test
```

Eles compilam as damas sozinhos. Para usar outro compilador, ponha o nome dele na variável `CXX`.
