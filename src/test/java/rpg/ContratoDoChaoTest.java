package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import damas.Tabuleiro;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** O que todo chão promete ao jogo, guarde as casas como guardar. Os dois mostram o mesmo mapa. */
class ContratoDoChaoTest {

    static Stream<Chao> todos() {
        MapaAntigo antigo = new MapaAntigo(new Tabuleiro(MapaAntigoTest.umaDeCada()));
        return Stream.of(new ChaoDeTexto(antigo.linhas()), antigo);
    }

    @ParameterizedTest @MethodSource("todos")
    void asLinhasDizemOMesmoQueAsCasas(Chao chao) {
        List<String> linhas = chao.linhas();
        for (int y = 0; y < linhas.size(); y++)
            for (int x = 0; x < linhas.get(y).length(); x++) assertEquals(linhas.get(y).charAt(x), chao.em(x, y), x + ", " + y);
    }

    @ParameterizedTest @MethodSource("todos")
    void foraDoMapaEhParede(Chao chao) {
        int altura = chao.linhas().size(), largura = chao.linhas().get(0).length();
        for (int[] fora : new int[][] {{-1, 1}, {1, -1}, {largura, 1}, {1, altura}}) assertTrue(chao.fechado(fora[0], fora[1]));
    }

    @ParameterizedTest @MethodSource("todos")
    void limparMudaUmaCasaSo(Chao chao) {
        List<String> antes = chao.linhas();
        chao.limpar(5, 4);
        assertEquals('.', chao.em(5, 4));
        assertFalse(chao.fechado(5, 4));
        for (int y = 0; y < antes.size(); y++) if (y != 4) assertEquals(antes.get(y), chao.linhas().get(y));
        assertEquals("#.~.....##", chao.linhas().get(4));
    }

    @ParameterizedTest @MethodSource("todos")
    void aCopiaNaoSenteOQueAconteceNoOriginal(Chao chao) {
        Chao copia = chao.copia();
        List<String> antes = copia.linhas();
        assertEquals(chao.linhas(), antes);
        chao.limpar(4, 1);
        assertEquals(antes, copia.linhas());
    }
}
