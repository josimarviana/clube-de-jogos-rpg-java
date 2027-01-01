# A fila num servidor de mensagens

A mesa, o entregador e o placar são os da `arena/`, sem uma linha a mais. Só a fila mudou de lugar: saiu do arquivo e foi para um servidor de mensagens, o RabbitMQ. O porquê está na [decisão 0013](../decisoes/0013-um-servidor-de-mensagens-num-modulo-a-parte.md).

Você não tem o Docker? Continue com a fila em arquivo da aula 25. Nada no resto do projeto depende desta pasta.

| Arquivo | O que é |
|---|---|
| `compose.yaml` | liga o servidor, só para este computador |
| `src/arena/FilaNoRabbit.java` | cumpre a porta `Fila` |
| `src/arena/Servidor.java` | o endereço e a senha |
| `src/arena/Avisos.java` | os programas: `preparar`, `acabou`, `entregar` e `telao` |
| `tests/arena/FilaNoRabbitTest.java` | herda os testes de toda fila e acrescenta os do servidor |

## Como rodar

Você precisa do JDK 21 e do Docker. Rode da pasta do projeto. Primeiro, crie o arquivo `rabbit/.env`, com uma linha e uma senha só deste computador:

```text
RABBIT_SENHA=uma-senha-so-deste-computador
```

Ele está no `.gitignore` e não vai para o repositório. Depois:

```bash
docker compose -f rabbit/compose.yaml up -d --wait
./mvnw -B -f rabbit/pom.xml package
java -jar rabbit/target/avisos.jar preparar
java -jar rabbit/target/avisos.jar acabou sexta/mesa-1 "Ana e Carla"
java -jar rabbit/target/avisos.jar entregar
java -jar rabbit/target/avisos.jar telao
```

O `preparar` cria as filas, e basta uma vez. Espere uns segundos depois dele: se o servidor for derrubado logo que uma fila nasce (até 0,8 segundo, nas nossas medidas), ela volta vazia, mesmo que ele já tenha confirmado os avisos ([defeito aberto](https://github.com/rabbitmq/ra/issues/714), visto em 1º de janeiro de 2027).

A primeira vez baixa o servidor (perto de 95 MB) e o cliente dele. O `package` também roda os testes, e eles precisam do servidor ligado.

A tela de administração fica em <http://localhost:15672>. O usuário é `clube`, e a senha é a do `.env`.

Para parar, `docker compose -f rabbit/compose.yaml down`. Os avisos ficam guardados. Com `-v` no fim, eles são apagados.

**Trocou a senha do `.env` e ela não entra?** O servidor só lê a senha na primeira vez. Apague tudo com `down -v` e ligue de novo.

Só testamos no Linux, no GitHub. No Windows e no Mac, o caminho é o Docker Desktop, que não testamos.

## As peças de fora

| Peça | Versão | Licença |
|---|---|---|
| [RabbitMQ](https://github.com/rabbitmq/rabbitmq-server), na imagem oficial `rabbitmq:4.4.2-management-alpine` | 4.4.2 | MPL 2.0 |
| [cliente Java](https://github.com/rabbitmq/rabbitmq-java-client) (`amqp-client`) | 5.39.0 | Apache 2.0, GPL 2 ou MPL 2.0, à escolha |
