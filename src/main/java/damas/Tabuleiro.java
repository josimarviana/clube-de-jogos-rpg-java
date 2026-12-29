package damas;

import java.util.ArrayList;
import java.util.List;

/**
 * O tabuleiro do livro 1, passado de C++ para Java: 32 casas escuras, numeradas de 1 a 32.
 * p e b são as peças das pretas e das brancas; P e B, as damas; o ponto é a casa vazia.
 * O programa das damas usa esta classe. Ela não sabe que existe um RPG.
 */
public final class Tabuleiro {
    public static final int LADO = 8;
    public static final int CASAS = 32;
    public static final int CASAS_POR_LINHA = 4;

    private final char[][] casas = new char[LADO][];

    /** Oito linhas de oito letras, como o programa das damas escreve. */
    public Tabuleiro(List<String> linhas) {
        if (linhas.size() != LADO) throw new IllegalArgumentException("o tabuleiro tem 8 linhas, e vieram " + linhas.size());
        for (int l = 0; l < LADO; l++) {
            String linha = linhas.get(l);
            if (linha.length() != LADO) throw new IllegalArgumentException("a linha " + (l + 1) + " não tem 8 colunas: " + linha);
            for (int c = 0; c < LADO; c++) {
                if (".pbPB".indexOf(linha.charAt(c)) == -1) throw new IllegalArgumentException("peça desconhecida: " + linha.charAt(c));
                if (linha.charAt(c) != '.' && (l + c) % 2 == 0) throw new IllegalArgumentException("peça em casa clara, na linha " + (l + 1));
            }
            casas[l] = linha.toCharArray();
        }
    }

    public static boolean casaExiste(int casa) { return casa >= 1 && casa <= CASAS; }

    static int linhaDaCasa(int casa) { return (casa - 1) / CASAS_POR_LINHA; }

    static int colunaDaCasa(int casa) {
        int naLinha = (casa - 1) % CASAS_POR_LINHA;   // 0 a 3
        return linhaDaCasa(casa) % 2 == 0 ? 2 * naLinha + 1 : 2 * naLinha;
    }

    /** A peça da casa, ou um ponto se está vazia. */
    public char peca(int casa) {
        conferir(casa);
        return casas[linhaDaCasa(casa)][colunaDaCasa(casa)];
    }

    /** Tira a peça da casa e a devolve. */
    public char tirar(int casa) {
        char peca = peca(casa);
        casas[linhaDaCasa(casa)][colunaDaCasa(casa)] = '.';
        return peca;
    }

    public List<String> linhas() {
        List<String> linhas = new ArrayList<>();
        for (char[] linha : casas) linhas.add(new String(linha));
        return linhas;
    }

    private static void conferir(int casa) {
        if (!casaExiste(casa)) throw new IllegalArgumentException("a casa " + casa + " não existe");
    }
}
