package rpg;

import java.util.List;

/** O que há em cada casa do mapa. Usa as mesmas linhas do Jogo, sem copiar. */
class Chao {
    private final List<StringBuilder> mapa;

    Chao(List<StringBuilder> mapa) { this.mapa = mapa; }

    char em(int x, int y) {
        if (mapa.isEmpty()) return '.';   // sem mapa, o mundo é um campo aberto
        if (y < 0 || y >= mapa.size() || x < 0 || x >= mapa.get(y).length()) return '#';
        return mapa.get(y).charAt(x);
    }

    /** Parede ou porta fechada: ninguém passa. */
    boolean fechado(int x, int y) { return em(x, y) == '#' || em(x, y) == '|'; }

    /** A poção foi pega, a armadilha disparou: a casa volta a ser chão. */
    void limpar(int x, int y) { mapa.get(y).setCharAt(x, '.'); }

    /** O chão livre em volta da casa fica embaixo de teto solto. */
    void soltarTeto(int x, int y) {
        for (int ny = y - 1; ny <= y + 1; ny++) {
            for (int nx = x - 1; nx <= x + 1; nx++) {
                if (!mapa.isEmpty() && em(nx, ny) == '.') mapa.get(ny).setCharAt(nx, '!');
            }
        }
    }
}
