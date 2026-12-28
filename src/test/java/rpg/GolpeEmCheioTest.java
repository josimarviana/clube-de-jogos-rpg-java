package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** O golpe em cheio, da página 4 do caderno: com 9 ou mais, a espada empurra. */
class GolpeEmCheioTest {
    static final Dado SEMPRE_O_MAIOR = (menor, maior) -> maior;
    static final Dado SEMPRE_O_MENOR = (menor, maior) -> menor;

    /** A Ana numa casa e alguém na casa à direita dela. */
    static Jogo corredor(Dado dado, String chao, String tipo) {
        Jogo jogo = new Jogo(dado);
        for (String linha : List.of("########", chao, "########")) jogo.mapa.add(new StringBuilder(linha));
        jogo.adicionar("guerreiro", "Ana", 2, 1);
        jogo.adicionar(tipo, "G1", 3, 1);
        return jogo;
    }

    // ---- casos normais
    @Test
    void noveEmpurraUmaCasa() {
        DadoCombinado dado = new DadoCombinado(9, 2);   // a espada da Ana, a adaga do goblin
        Jogo jogo = corredor(dado, "#......#", "goblin");
        jogo.tonto.set(1, 1);                            // o goblin perde a vez: dá para ver onde parou
        String log = RegrasTest.turno(jogo);
        assertTrue(log.contains("9 de dano, vida 3\no golpe empurra G1"), log);
        assertEquals(4, jogo.x.get(1));
        assertEquals(1, dado.sobraram());                // a adaga nem foi pedida
    }

    @Test
    void oitoNaoEmpurra() {
        Jogo jogo = corredor(new DadoCombinado(8, 2), "#......#", "goblin");
        assertFalse(RegrasTest.turno(jogo).contains("empurra"));
        assertEquals(3, jogo.x.get(1));
    }

    @Test
    void empurradoNaArmadilhaLevaTres() {
        Jogo jogo = corredor(SEMPRE_O_MAIOR, "#...^..#", "barro");
        jogo.tonto.set(1, 1);
        String log = RegrasTest.turno(jogo);
        assertTrue(log.contains("G1 pisa na armadilha: 3 de dano, vida 2"), log);
    }

    @Test
    void empurraParaLongeDeQuemBateu() {
        int[][] lados = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] lado : lados) {
            Jogo jogo = new Jogo(SEMPRE_O_MAIOR);        // sem mapa: campo aberto
            jogo.adicionar("guerreiro", "Ana", 5, 5);
            jogo.adicionar("goblin", "G1", 5 + lado[0], 5 + lado[1]);
            jogo.tonto.set(1, 1);
            RegrasTest.turno(jogo);
            assertEquals(5 + 2 * lado[0], jogo.x.get(1));
            assertEquals(5 + 2 * lado[1], jogo.y.get(1));
        }
    }

    // ---- casos de limite
    @Test
    void contraAParedeFicaOndeEsta() {
        Jogo jogo = corredor(SEMPRE_O_MAIOR, "#...####", "goblin");
        assertFalse(RegrasTest.turno(jogo).contains("empurra"));
        assertEquals(3, jogo.x.get(1));
    }

    @Test
    void casaOcupadaNaoRecebeNinguem() {
        Jogo jogo = corredor(SEMPRE_O_MAIOR, "#......#", "goblin");
        jogo.adicionar("goblin", "G2", 4, 1);
        jogo.tonto.set(1, 1);
        RegrasTest.turno(jogo);
        assertEquals(3, jogo.x.get(1));
    }

    @Test
    void oFerroNaoArredaOPe() {
        Jogo jogo = corredor(SEMPRE_O_MAIOR, "#......#", "ferro");
        assertFalse(RegrasTest.turno(jogo).contains("empurra"));
        assertEquals(3, jogo.x.get(1));
    }

    // ---- a regra, sem mesa nenhuma: quem é o alvo não importa
    @Test
    void aRegraMoraNoGuerreiro() {
        List<String> pedidos = new ArrayList<>();
        Alvo anota = new Alvo() {
            @Override public void envenenar(int rodadas) { pedidos.add("veneno " + rodadas); }
            @Override public void desequilibrar() { pedidos.add("tonto"); }
            @Override public void empurrar() { pedidos.add("empurrão"); }
            @Override public void puxar() { pedidos.add("puxão"); }
        };
        Tipos.de("guerreiro").aoAcertar(anota, 8);
        Tipos.de("guerreiro").aoAcertar(anota, 9);
        Tipos.de("morcego").aoAcertar(anota, 1);
        Tipos.de("pedra").aoAcertar(anota, 6);
        assertEquals(List.of("empurrão", "veneno 3", "tonto"), pedidos);
    }

    // ---- o dublê também tem regra
    @Test
    void oDadoCombinadoNaoAceitaNumeroImpossivel() {
        Dado dado = new DadoCombinado(10);
        assertThrows(AssertionError.class, () -> Tipos.de("guerreiro").golpe(dado, "", 1));
        assertThrows(AssertionError.class, () -> new DadoCombinado().entre(1, 6));
    }

    @Test
    void comOMenorDadoNinguemEmpurra() {
        Jogo jogo = corredor(SEMPRE_O_MENOR, "#......#", "goblin");
        assertFalse(RegrasTest.turno(jogo).contains("empurra"));
    }
}
