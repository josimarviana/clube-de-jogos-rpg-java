package rpg;

import java.util.ArrayList;
import java.util.List;

/** O chão guardado como texto, uma letra por casa: # parede, . chão, ~ água, p poção, f fogo, ^ armadilha, ! teto solto, | porta, o óleo, a vírgula é lama. */
class ChaoDeTexto implements Chao {
    private final List<StringBuilder> mapa = new ArrayList<>();

    ChaoDeTexto(List<String> linhas) { for (String linha : linhas) mapa.add(new StringBuilder(linha)); }

    @Override public char em(int x, int y) {
        if (mapa.isEmpty()) return '.';   // sem mapa, o mundo é um campo aberto
        if (y < 0 || y >= mapa.size() || x < 0 || x >= mapa.get(y).length()) return '#';
        return mapa.get(y).charAt(x);
    }

    @Override public List<String> linhas() { return mapa.stream().map(StringBuilder::toString).toList(); }

    @Override public void limpar(int x, int y) { mapa.get(y).setCharAt(x, '.'); }

    @Override public void soltarTeto(int x, int y) {
        for (int ny = y - 1; ny <= y + 1; ny++) {
            for (int nx = x - 1; nx <= x + 1; nx++) {
                if (!mapa.isEmpty() && em(nx, ny) == '.') mapa.get(ny).setCharAt(nx, '!');
            }
        }
    }

    @Override public Chao copia() { return new ChaoDeTexto(linhas()); }
}
