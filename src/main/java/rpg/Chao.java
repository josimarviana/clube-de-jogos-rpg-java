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

    /** A poção foi pega, a armadilha disparou: a casa volta a ser chão. */
    void limpar(int x, int y) { mapa.get(y).setCharAt(x, '.'); }
}
