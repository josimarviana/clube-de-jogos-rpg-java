package rpg;

import damas.Tabuleiro;
import java.util.ArrayList;
import java.util.List;

/** O tabuleiro das damas respondendo como o chão do jogo. Só traduz: quem guarda as casas é o tabuleiro. */
class MapaAntigo implements Chao {
    private final Tabuleiro antigo;

    MapaAntigo(Tabuleiro antigo) { this.antigo = antigo; }

    /** O mapa fica deitado: cada linha do tabuleiro é uma coluna do jogo. A moldura é parede. */
    @Override public char em(int x, int y) {
        if (x < 1 || x > Tabuleiro.LADO || y < 1 || y > Tabuleiro.CASAS_POR_LINHA) return '#';
        return simbolo(antigo.peca(casa(x, y)));
    }

    /** De coluna e linha, a partir de 1, para o número da casa. */
    static int casa(int x, int y) { return (x - 1) * Tabuleiro.CASAS_POR_LINHA + y; }

    /** A legenda escrita na margem do mapa. O p daqui é cerca; o p do jogo é poção. */
    static char simbolo(char peca) {
        return switch (peca) {
            case '.' -> '.';   // estrada
            case 'p' -> '#';   // cerca de curral
            case 'b' -> '~';   // vereda, chão encharcado
            case 'B' -> 'p';   // casa da raizeira: há sempre uma poção
            case 'P' -> 'o';   // paiol: a jarra de óleo
            default -> throw new IllegalArgumentException("a legenda não explica " + peca);
        };
    }

    @Override public List<String> linhas() {
        List<String> linhas = new ArrayList<>();
        for (int y = 0; y <= Tabuleiro.CASAS_POR_LINHA + 1; y++) {
            StringBuilder linha = new StringBuilder();
            for (int x = 0; x <= Tabuleiro.LADO + 1; x++) linha.append(em(x, y));
            linhas.add(linha.toString());
        }
        return linhas;
    }

    @Override public void limpar(int x, int y) { antigo.tirar(casa(x, y)); }

    /** O mapa é de céu aberto: não há teto para soltar. */
    @Override public void soltarTeto(int x, int y) { }

    /** O tabuleiro não sabe se copiar, mas sabe se escrever e se ler. */
    @Override public Chao copia() { return new MapaAntigo(new Tabuleiro(antigo.linhas())); }
}
