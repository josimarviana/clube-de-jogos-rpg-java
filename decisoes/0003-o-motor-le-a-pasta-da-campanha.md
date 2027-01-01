# 0003. O motor lê a pasta da campanha

- **Situação:** substituída pela [0006](0006-as-paginas-chegam-por-uma-porta.md)
- **Quando:** valeu da aula 1 à aula 20, escrita na aula 23
- **Vigiada por:** ninguém

## Contexto

O protótipo precisava de um mapa e de personagens que a Carla pudesse mudar sem compilar. Todo mundo rodava o jogo de dentro da pasta do projeto, e a `campanha` estava sempre lá.

## Alternativas

- **Escrever a campanha no código.** Mais simples de rodar, mas a Carla dependeria do Bruno para cada vírgula.
- **Ler os arquivos onde for preciso.** Uma linha em cada lugar, e pronto.

## Decisão

Cada classe do motor abre o arquivo de que precisa.

## Consequências

- **Ganho:** a campanha cresceu até a última parede sem ninguém esperar pelo Bruno.
- **Preço:** o motor só funciona onde existe a pasta. Ninguém viu isso na época.

## Rever quando

O jogo precisar rodar em outro computador.
