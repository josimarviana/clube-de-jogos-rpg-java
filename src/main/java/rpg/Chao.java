package rpg;

import java.util.List;

/**
 * O que o jogo pergunta ao mapa. Quem responde guarda as casas do jeito que quiser.
 * Por que uma grade: decisoes/0002-o-mapa-e-uma-grade.md
 */
interface Chao {

    /** O que há na casa. Fora do mapa é parede. */
    char em(int x, int y);

    /** O mapa inteiro, linha por linha, para a tela desenhar. */
    List<String> linhas();

    /** A poção foi pega, a armadilha disparou: a casa volta a ser chão. */
    void limpar(int x, int y);

    /** O chão livre em volta da casa fica embaixo de teto solto. */
    void soltarTeto(int x, int y);

    /** Outro chão igual a este. O que mudar num não aparece no outro. */
    Chao copia();

    /** Parede ou porta fechada: ninguém passa. */
    default boolean fechado(int x, int y) { return em(x, y) == '#' || em(x, y) == '|'; }
}
