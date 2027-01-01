# 0002. O mapa é uma grade

- **Situação:** aceita
- **Quando:** vale desde a aula 1, escrita na aula 23
- **Vigiada por:** ninguém; com o grafo no lugar, as batalhas saem iguais

## Contexto

O Bruno fez o mapa em linhas e colunas porque o caderno da Carla é quadriculado. Foi só isso, e ninguém comparou nada. Os motivos abaixo são os de hoje.

A Carla desenha cada sala à mão, uma letra por casa. Empurrar leva o alvo para a casa do outro lado, puxar o traz uma casa na direção de quem puxa, e o teto cai nas oito casas em volta. Tudo isso é conta com coluna e linha. Procurar caminho só pergunta pelas casas vizinhas.

## Alternativas

- **Grade.** As 15 salas cabem em 104 linhas de texto, e quem lê vê a sala. Ligar duas casas distantes pede uma regra à parte.
- **Grafo.** Liga quaisquer duas casas, perto ou longe. As mesmas salas dão 807 casas e 1.289 ligações, e ainda é preciso guardar coluna e linha para desenhar, empurrar e derrubar o teto.

A busca acha caminhos do mesmo tamanho nas duas: conferimos 45.539 pares de casas. E 15 mil batalhas saíram iguais, letra por letra.

## Decisão

O mapa continua em grade. Quem precisar de vizinhas pergunta ao `Chao` pelas quatro casas em volta.

## Consequências

- **Ganho:** a Carla escreve uma sala sem pedir ajuda.
- **Ganho:** empurrar, puxar e desenhar são somas.
- **Preço:** uma passagem secreta entre duas casas distantes não cabe no desenho.
- **Preço:** casa de seis lados também não cabe.

## Rever quando

Uma página pedir passagem entre casas que não se tocam, ou casa com outro número de vizinhas.
