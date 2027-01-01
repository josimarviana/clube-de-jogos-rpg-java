# Clube de Jogos: RPG em Java

Repositório do livro **Arquitetura e Padrões de Projeto em Java**, da série Clube de Jogos do Córrego Rico, de Josimar Viana Silva. O livro e as aulas estão em <https://cursos.corregorico.com.br>.

Aqui você recebe um jogo **pronto e mal arrumado**: o protótipo do Bruno, um RPG tático que roda no terminal. O livro o reforma, uma aula de cada vez, sem quebrar a batalha.

## O que tem aqui

| Pasta | O que é |
|---|---|
| `src/main/java/rpg/` | o jogo: `Jogo` conduz a batalha; `Regras` faz as contas, `Tela` desenha, `Diario` registra e `Chao` cuida do mapa (aula 4). Cada tipo de personagem é uma classe que estende `Tipo`, e `Tipos` tem a lista (aula 5). `Dado`, `Alvo` e `Queda` são interfaces pequenas: o jogo só conhece o pedido, e `Sorteio`, `AlvoNaMesa` e `QuedaNaMesa` o cumprem (aula 6). `Ficha` guarda os números de um guardião, e `Fabrica` escolhe a classe dele (aula 7). `Heroi` é um herói pronto, `Heroi.Montagem` o monta, e `Oficios` tem as sete receitas (aula 8). `Marca` guarda uma cópia do jogo, para voltar a ela, e cada mesa tem o seu `Cofre` (aula 9). `Equipado` é uma camada por cima de um personagem, `ComFogo`, `ComAnel` e `ComBencao` são os itens, e `Itens` os empilha pelo nome (aula 10). `Parte` é uma pessoa (`Um`) ou um grupo (`Grupo`), e `Esquadroes` monta as árvores que a página pede (aula 11). `Chao` é o que o jogo pergunta ao mapa: `ChaoDeTexto` responde com o texto das salas, `MapaAntigo` traduz o tabuleiro das damas, e `Mapas` escolhe entre os dois (aula 12). `Partida` é a porta do motor: quem está fora do pacote só enxerga ela e o que sai por ela, `Quadro` e `Previsao` (aula 13). Cada personagem está num `Estado`: `Pronto`, `DeTocaia`, `Atordoado` ou `Caido`. O estado joga a vez e diz qual vem depois; `Vez` é o que ele pode pedir à mesa, e `VezNaMesa` cumpre (aula 14). `Jeito` decide a vez de cada um: olha a mesa pelo `Olhar` e devolve um `Plano`, que a mesa cumpre; `Caca`, `Mira`, `Foge`, `Guarda` e `AteFerir` são os jeitos, e `Jeitos` os acha pelo nome escrito na campanha (aula 16). `Evento` é algo que já aconteceu; quem é `Ouvinte` assina na `Partida`, recebe uma `Assinatura` para fechar, e o `Mural` repassa cada evento a todos (aula 17). `VezNaMesa` tem o roteiro da vez, um só para todos; `VezDeHeroi`, `VezDeGuardiao` e `VezDaFidalga` preenchem as partes que mudam (aula 18). `Golpe` diz do que é feito (`Elemento`), cada tipo diz do que é feito (`Materia`), e `Danos` lê em `campanha/danos.txt` o que um faz no outro (`Efeito`); `ComTempera` é a arma temperada no gelo ou na pedra (aula 19). `Arraial` sabe o que acende cada casa, e o `Quadro` leva a rua, o diário e o lugar de cada um para quem desenha (aula 20). `Caderno` é o que o jogo pede à campanha, e nenhuma classe daqui abre arquivo; `Batalha` joga tudo de uma vez, e `Fonte`, com `Fontes`, é o que acende uma lamparina (aula 21). `Fato` é o que aconteceu na batalha, no passado e com os nomes do jogo; `Frases` escreve a linha do diário para cada um, e `Situacao` soma os fatos e diz como as coisas estão (aula 22). `Enredo` tem a ordem das salas e o que se lê entre uma e outra, e `Memoria` é onde ficam os fatos das batalhas que acabaram (aula 26). |
| `src/main/java/arquivos/` | quem guarda o caderno: `CadernoEmPasta` lê a pasta `campanha/`, `CadernoNoPacote` lê a cópia que viaja com as classes, e `Cadernos` escolhe um dos dois (aula 21). `Cronicas` guarda os fatos em `cronica.fatos`, um por linha, e os lê de volta (aula 22). `CronicaEmArquivo` é a memória da campanha: esse mesmo arquivo (aula 26) |
| `src/main/java/controle/` | `Pedido` é o que se pode pedir, e `Controle` vê se cabe agora e passa ao motor. Não desenha nem escreve: serve ao painel e à janela (aula 20). `Campanha` leva de uma sala à outra (aula 26) |
| `src/main/java/tela/` | `Corrida` joga a batalha de uma vez; até a aula 20, era o `rpg.Main`. O painel joga uma rodada por vez no terminal. Do motor, só conhece a `Partida` (aula 13). Desfaz uma vez, refaz igual e grava as jogadas (aula 15). As `Barras` e o `Sino` não perguntam nada durante a batalha: escutam (aula 17). A `Cronica` conta como história as batalhas guardadas (aula 22). A `Jornada` joga as quinze salas em ordem (aula 26) |
| `gui/` | a janela do jogo, em JavaFX, com `pom.xml` próprio: `Cena` mostra o arraial e a sala, `Comandos` transforma o clique em pedido, e `Programa` abre tudo (aula 20). `Jornada` é a campanha inteira (aula 26). Veja o [README dela](gui/README.md) |
| `arena/` | a Arena pergunta se uma jogada vale: damas ao motor em C++ do livro 1, truco ao motor em Python do livro 3, e xadrez ao motor em Java, que mora com ela. Tem `pom.xml` próprio. Veja o [README dela](arena/README.md) (aula 24) |
| `rabbit/` | a fila da aula 25 num servidor de mensagens, o RabbitMQ. Tem `pom.xml` próprio e pede o Docker. Nada no resto do projeto depende dela. Veja o [README dela](rabbit/README.md) (apêndice) |
| `src/main/java/damas/` | o tabuleiro do livro 1, passado de C++ para Java. Ele não conhece o RPG, e o RPG não mexe nele (aula 12) |
| `campanha/` | o mapa e os personagens da entrada da mina, a primeira página das *Crônicas do Córrego Rico* |
| `campanha/tipos.txt` | os guardiões, uma linha para cada tipo (aula 7) |
| `campanha/sala-1/` | a primeira sala, com o teto solto (aula 3) |
| `campanha/sala-2/` | a segunda sala, com o guardião de ferro (aula 5) |
| `campanha/sala-3/` | a terceira sala, com a porta (aula 6) |
| `campanha/sala-4/` | a quarta sala, a galeria ao lado da porta (aula 7) |
| `campanha/sala-5/` | a quinta sala, a galeria alagada, com os ofícios (aula 8) |
| `campanha/sala-6/` | a sexta sala, a dos esteios, em que se pode voltar para o giz (aula 9) |
| `campanha/sala-7/` | a sétima sala, a do braseiro, com os itens empilhados (aula 10) |
| `campanha/sala-8/` | a oitava sala, a das raízes, com o esquadrão e a jarra de óleo (aula 11) |
| `campanha/sala-9/` | o campo de cima, com o mapa antigo, no formato do tabuleiro das damas (aula 12) |
| `campanha/sala-10/` | a vereda, de noite (aula 13) |
| `campanha/sala-11/` | a boca da mina, antes de clarear, onde o grupo arma a tocaia (aula 14) |
| `campanha/sala-12/` | a sala da coluna-mestra, em que cada guardião tem o seu jeito (aula 16) |
| `campanha/sala-13/` | a galeria da lama, em que a Mariana desce com o grupo (aula 18) |
| `campanha/sala-14/` | a última parede, com guardiões de fogo, de gelo e de pedra (aula 19) |
| `campanha/enredo.txt` | a ordem das salas, o que se lê entre elas e a última cena (aula 26) |
| `campanha/feira/` | o arraial, na noite da feira (aula 26) |
| `campanha/danos.txt` | a tabela da página 15: o que cada golpe faz em cada matéria (aula 19) |
| `campanha/arraial.txt` | as casas do arraial e o que acende cada uma; uma sala pode trazer o arraial daquela noite, como a `sala-14` (aula 20) |
| `decisoes/` | por que o jogo é como é: uma decisão por arquivo, com o que se deixou de lado e o preço. Comece pelo [índice](decisoes/README.md); para escrever outra, copie o `modelo.md` (aula 23) |
| `src/test/java/` | os testes de cada aula |
| `src/test/resources/aprovados/` | os textos aprovados (aula 2) |

## Como jogar

Você precisa do JDK 21. O Maven vem junto, no `mvnw` (no Windows, `mvnw.cmd`).

```bash
./mvnw -q compile
java -cp target/classes tela.Corrida           # a entrada da mina
java -cp target/classes tela.Corrida sala-1    # a primeira sala
java -cp target/classes tela.Corrida sala-2    # a segunda
java -cp target/classes tela.Corrida sala-3    # a terceira
java -cp target/classes tela.Corrida sala-4    # a quarta
java -cp target/classes tela.Corrida sala-5    # a quinta
java -cp target/classes tela.Corrida sala-6    # a sexta
java -cp target/classes tela.Corrida sala-7    # a sétima
java -cp target/classes tela.Corrida sala-8    # a oitava
java -cp target/classes tela.Corrida sala-9    # a nona, no mapa antigo
java -cp target/classes tela.Corrida sala-10   # a décima, a vereda de noite
java -cp target/classes tela.Corrida sala-11   # a décima primeira, a tocaia
java -cp target/classes tela.Corrida sala-12   # a décima segunda, a coluna-mestra
java -cp target/classes tela.Corrida sala-13   # a décima terceira, a galeria da lama
java -cp target/classes tela.Corrida sala-14   # a décima quarta, a última parede
java -cp target/classes tela.Corrida sala-3 7  # a terceira, com a semente 7: sempre a mesma batalha
java -cp target/classes tela.Corrida sala-6 14 10  # a sexta, semente 14, com até dez tentativas
```

A campanha inteira, da entrada da mina até a noite da feira (aula 26):

```bash
java -cp target/classes tela.Jornada      # a sorte do dia
java -cp target/classes tela.Jornada 7    # com semente: sempre a mesma campanha
```

No fim de cada batalha, escreva `seguir`. Quem vence vai para a próxima sala, e quem perde tenta a mesma de novo. Cada batalha entra em `cronica.fatos`, e é por ela que o jogo sabe onde vocês pararam: para recomeçar do zero, guarde esse arquivo em outro lugar.

Estes comandos funcionam de qualquer pasta, com o caminho inteiro até `target/classes`. Se houver uma pasta `campanha` onde você está, vale a dela; senão, vale a que veio com as classes (aula 21).

Para jogar na janela, com o arraial em cima (aula 20):

```bash
./mvnw -f gui/pom.xml javafx:run "-Djavafx.args=sala-14 14"
```

A campanha inteira também se joga na janela, com a mesma crônica:

```bash
./mvnw -f gui/pom.xml javafx:run -Djavafx.args=campanha
```

Na primeira vez, o Maven baixa o JavaFX, cerca de 8 MB. Quem só joga no terminal não precisa dele.

Para jogar uma rodada por vez no terminal, ver a ficha de cada um e voltar para o giz, abra o painel (aula 13):

```bash
java -cp target/classes tela.Painel sala-10 12
```

No painel, `vez` joga só a próxima vez, `desfazer` volta uma, e seguir depois de desfazer mostra a mesma vez de novo. `gravar` guarda as jogadas em `batalha.jogadas`, uma por linha, com os números que o dado deu. Para rever uma batalha gravada, sem a semente (aula 15):

```bash
java -cp target/classes tela.Painel rever sala-11 batalha.jogadas
```

`sobras` mostra os avisos que a mesa deu quando ninguém estava ouvindo (aula 17).

`guardar` põe a batalha que acabou no fim de `cronica.fatos`, e a `Cronica` conta a campanha como história (aula 22):

```bash
java -cp target/classes tela.Cronica
```

Rode sempre da pasta do projeto: o jogo lê os arquivos de `campanha/`.

A batalha inteira fica gravada em `batalha.txt`.

## Como rodar os testes

```bash
./mvnw test                              # todos
./mvnw test -Dtest=JogoTest              # aula 1
./mvnw test -Dtest='BatalhaInteiraTest,RegrasTest,AprovacaoTest'   # aula 2
./mvnw test -Dtest='ChaoTest,PrimeiraSalaTest,RegrasTest'          # aula 3
./mvnw test -Dtest='TelaTest,SorteioTest,DiarioTest,RegrasTest'   # aula 4
./mvnw test -Dtest='ContratoDosTiposTest,FerroTest'               # aula 5
./mvnw test -Dtest='GolpeEmCheioTest,TerceiraSalaTest'           # aula 6
./mvnw test -Dtest='TiposTest,QuartaSalaTest,ContratoDosTiposTest' # aula 7
./mvnw test -Dtest='MontagemTest,OficiosTest,QuintaSalaTest'      # aula 8
./mvnw test -Dtest='CopiaTest,CofreTest,SextaSalaTest'            # aula 9
./mvnw test -Dtest='EquipadoTest,ItensTest,SetimaSalaTest'        # aula 10
./mvnw test -Dtest='ParteTest,EsquadroesTest,OleoTest,OitavaSalaTest' # aula 11
./mvnw test -Dtest='TabuleiroTest,ContratoDoChaoTest,MapaAntigoTest,NonaSalaTest' # aula 12
./mvnw test -Dtest='PartidaTest,PrevisaoTest,PainelTest,DecimaSalaTest' # aula 13
./mvnw test -Dtest='EstadoTest,DecimaPrimeiraSalaTest,RegrasTest'     # aula 14
./mvnw test -Dtest='JogadaTest,DesfazerTest,GravacaoTest,PainelTest'  # aula 15
./mvnw test -Dtest='JeitoTest,OlharNaMesaTest,JeitosTest,DecimaSegundaSalaTest' # aula 16
./mvnw test -Dtest='MuralTest,EventosTest,BarrasTest,PainelTest'      # aula 17
./mvnw test -Dtest='RoteiroTest,LamaTest,DecimaTerceiraSalaTest'      # aula 18
./mvnw test -Dtest='DanosTest,TemperaTest,DecimaQuartaSalaTest'       # aula 19
./mvnw test -Dtest='ArraialTest,ControleTest,CamadasTest,PainelTest'  # aula 20
./mvnw test -Dtest='FatosTest,SituacaoTest,CronicasTest,CronicaTest'  # aula 22
./mvnw test -Dtest=DecisoesTest                                      # aula 23
./mvnw test -Dtest='EnredoTest,CampanhaTest,CronicaEmArquivoTest,JornadaTest' # aula 26
./mvnw -f gui/pom.xml test               # aulas 20 e 26, a janela
./mvnw -f arena/pom.xml test             # aulas 24 a 26, os serviços e a fila (pede o g++ e o Python 3)
./mvnw -f rabbit/pom.xml test            # apêndice, com o servidor de mensagens ligado (pede o Docker)
```

Os testes da janela não abrem janela nenhuma. Sem ambiente gráfico, os dos botões são pulados, e os outros rodam.

Quando um texto aprovado muda, o teste falha e deixa um arquivo `.recebido.txt` ao lado do aprovado. Leia a diferença. Se a mudança foi de propósito, troque o aprovado pelo recebido. Se não foi, desfaça o que mudou.

## Por onde começar

Cada aula tem uma etiqueta (`aula-01`, `aula-02`...), com o código **no fim** daquela aula. Para fazer a aula 2, comece da etiqueta `aula-01` num ramo seu:

```bash
git switch -c minha-aula-02 aula-01
```

Só quer ver ou rodar o código de uma aula? `git switch --detach aula-09` leva você até ele, e `git switch main` traz de volta. Os comandos de cada aula do livro começam assim, porque os nomes mudam: até a aula 20, a batalha inteira era `rpg.Main`; desde a 21, é `tela.Corrida`.

Nas aulas 3 a 26, cada passo da refatoração é um commit. Veja-os em ordem:

```bash
git log --oneline --reverse aula-02..aula-03
git log --oneline --reverse aula-03..aula-04
git log --oneline --reverse aula-04..aula-05
git log --oneline --reverse aula-05..aula-06
git log --oneline --reverse aula-06..aula-07
git log --oneline --reverse aula-07..aula-08
git log --oneline --reverse aula-08..aula-09
git log --oneline --reverse aula-09..aula-10
git log --oneline --reverse aula-10..aula-11
git log --oneline --reverse aula-11..aula-12
git log --oneline --reverse aula-12..aula-13
git log --oneline --reverse aula-13..aula-14
git log --oneline --reverse aula-14..aula-15
git log --oneline --reverse aula-15..aula-16
git log --oneline --reverse aula-16..aula-17
git log --oneline --reverse aula-17..aula-18
git log --oneline --reverse aula-18..aula-19
git log --oneline --reverse aula-19..aula-20
git log --oneline --reverse aula-20..aula-21
git log --oneline --reverse aula-21..aula-22
git log --oneline --reverse aula-22..aula-23
git log --oneline --reverse aula-23..aula-24
git log --oneline --reverse aula-24..aula-25
git log --oneline --reverse aula-25..aula-26
```

Na aula 20, a janela do Bruno que o livro mostra está no passo 4.

O jogo tem defeitos conhecidos, e alguns testes os registram de propósito. Não corrija antes de a aula pedir.

## A CI

A cada push, o GitHub compila tudo e roda todos os testes.

## Licença

O código é MIT (veja `LICENSE`). Textos e imagens são CC BY 4.0.
