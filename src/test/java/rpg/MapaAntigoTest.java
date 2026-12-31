package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import damas.Tabuleiro;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** O tabuleiro do livro 1 visto pelo jogo: a mesma casa, a legenda e o que ele não sabe fazer. */
class MapaAntigoTest {

    /** Uma peça de cada, em casas que dá para conferir no papel: 1, 8, 13, 20 e 32. */
    static List<String> umaDeCada() {
        return List.of(".p......", "......b.", "........", "B.......", ".......P", "........", "........", "......p.");
    }

    static MapaAntigo mapa() { return new MapaAntigo(new Tabuleiro(umaDeCada())); }

    // ---- casos normais
    @Test
    void oMapaFicaDeitadoComParedeEmVolta() {
        assertEquals(List.of(
                "##########",
                "##..p....#",
                "#........#",
                "#........#",
                "#.~..o..##",
                "##########"), mapa().linhas());
    }

    @Test
    void cadaPecaTemOSeuSimbolo() {
        assertEquals("#~po.", "" + MapaAntigo.simbolo('p') + MapaAntigo.simbolo('b') + MapaAntigo.simbolo('B')
                + MapaAntigo.simbolo('P') + MapaAntigo.simbolo('.'));
    }

    @Test
    void aCercaFechaAPassagem() {
        assertTrue(mapa().fechado(1, 1));
        assertFalse(mapa().fechado(2, 1));
    }

    @Test
    void oQueOHeroiPegaSaiDoTabuleiro() {
        Tabuleiro antigo = new Tabuleiro(umaDeCada());
        Jogo jogo = Mesas.nova(OficiosTest.SEMPRE_O_MENOR);
        jogo.chao = new MapaAntigo(antigo);
        jogo.adicionar("guerreiro", "Ana", 4, 1);
        JogoTest.capturar(() -> jogo.pisar(0));
        assertEquals("poção", jogo.item.get(0));
        assertEquals('.', antigo.peca(13));
        assertEquals("........", antigo.linhas().get(3));
    }

    @Test
    void aVeredaCansaComoAAgua() {
        Jogo jogo = Mesas.nova(OficiosTest.SEMPRE_O_MENOR);
        jogo.chao = mapa();
        jogo.adicionar("guerreiro", "Ana", 1, 4);
        jogo.adicionar("cascalho", "C1", 8, 3);
        jogo.andar(0, 1);
        assertEquals(2, jogo.x.get(0), "a vereda gastou os dois passos");
    }

    // ---- casos de limite
    @Test
    void cadaCasaDoJogoEhUmaCasaDoTabuleiroENenhumaSobra() {
        Set<Integer> casas = new HashSet<>();
        for (int x = 1; x <= 8; x++) for (int y = 1; y <= 4; y++) casas.add(MapaAntigo.casa(x, y));
        assertEquals(32, casas.size());
        assertTrue(casas.stream().allMatch(Tabuleiro::casaExiste));
        assertEquals(List.of(1, 4, 5, 32), List.of(MapaAntigo.casa(1, 1), MapaAntigo.casa(1, 4), MapaAntigo.casa(2, 1), MapaAntigo.casa(8, 4)));
    }

    @Test
    void foraDasTrintaEDuasCasasEhParede() {
        MapaAntigo mapa = new MapaAntigo(new Tabuleiro(new ArrayList<>(java.util.Collections.nCopies(8, "........"))));
        for (int[] fora : new int[][] {{0, 1}, {9, 1}, {1, 0}, {1, 5}, {-1, -1}, {50, 2}}) assertEquals('#', mapa.em(fora[0], fora[1]));
        for (int[] canto : new int[][] {{1, 1}, {8, 1}, {1, 4}, {8, 4}}) assertEquals('.', mapa.em(canto[0], canto[1]));
    }

    @Test
    void aCeuAbertoOMorroTremeENadaCai() {
        Jogo jogo = Mesas.nova(OficiosTest.SEMPRE_O_MENOR);
        jogo.chao = mapa();
        jogo.adicionar("guerreiro", "Ana", 3, 4);
        jogo.adicionar("ferro", "F1", 2, 4);   // em cima da vereda, que também não muda
        List<String> antes = jogo.chao.linhas();
        String log = JogoTest.capturar(() -> new QuedaNaMesa(jogo, 1).tremer());
        assertEquals("o morro treme\n", log);
        assertEquals(antes, jogo.chao.linhas());
    }

    @Test
    void aCopiaTemOutroTabuleiro() {
        MapaAntigo mapa = mapa();
        Chao copia = mapa.copia();
        mapa.limpar(4, 1);
        assertEquals('.', mapa.em(4, 1));
        assertEquals('p', copia.em(4, 1));
    }

    // ---- casos inválidos
    @Test
    void aLegendaNaoInventa() {
        assertThrows(IllegalArgumentException.class, () -> MapaAntigo.simbolo('q'));
    }
}
