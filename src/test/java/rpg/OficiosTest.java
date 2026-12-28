package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Os cinco ofícios da página 6. Cada teste monta só o que a pergunta pede. */
class OficiosTest {
    static final Dado SEMPRE_O_MENOR = (menor, maior) -> menor;

    @BeforeEach
    void enchaOCofre() { Jogo.ouro = 100; }

    static Jogo mesa(String chao) {
        Jogo jogo = new Jogo(SEMPRE_O_MENOR);
        String parede = "#".repeat(chao.length());
        for (String linha : new String[] {parede, chao, parede}) jogo.mapa.add(new StringBuilder(linha));
        return jogo;
    }

    // ---- a raizeira
    @Test
    void aRaizeiraDevolveSeisETiraOVeneno() {
        Jogo jogo = mesa("#.......#");
        jogo.adicionar("raizeira", "Raizeira", 1, 1);
        jogo.adicionar("guerreiro", "Ana", 3, 1);
        jogo.vida.set(1, 9);
        jogo.veneno.set(1, 2);
        assertTrue(JogoTest.capturar(() -> assertTrue(jogo.socorre(0))).contains("Raizeira cuida de Ana: vida 15"));
        assertEquals(0, jogo.veneno.get(1));
    }

    @Test
    void aCuraNaoPassaDaVidaCheiaNemDeDuasCasas() {
        Jogo jogo = mesa("#.......#");
        jogo.adicionar(Oficios.raizeira().cura(50).pronto(), "Raizeira", 1, 1);
        jogo.adicionar("guerreiro", "Ana", 3, 1);
        jogo.adicionar("guerreiro", "Bruno", 4, 1);
        jogo.vida.set(2, 1);                                    // o Bruno está a três casas
        assertFalse(jogo.socorre(0));
        jogo.vida.set(1, 10);                                   // um terço exato ainda não é mal ferido
        assertFalse(jogo.socorre(0));
        jogo.vida.set(1, 9);
        JogoTest.capturar(() -> assertTrue(jogo.socorre(0)));
        assertEquals(30, jogo.vida.get(1));
    }

    // ---- a vaqueira
    /** Com passo zero ela não chega perto antes: dá para ver só o laço. */
    static Jogo laco(String tipo) {
        Jogo jogo = mesa("#.......#");
        jogo.adicionar(Oficios.vaqueira().passo(0).pronto(), "Vaqueira", 1, 1);
        jogo.adicionar(tipo, "G1", 4, 1);
        jogo.tonto.set(1, 1);                                   // o guardião perde a vez
        return jogo;
    }

    @Test
    void oLacoTrazUmaCasaParaPerto() {
        Jogo jogo = laco("goblin");
        String log = RegrasTest.turno(jogo);
        assertTrue(log.startsWith("Vaqueira acerta G1 com laço: 3 de dano, vida 9\no laço puxa G1\n"), log);
        assertEquals(3, jogo.x.get(1));
    }

    @Test
    void oLacoNaoPuxaQuemNaoAndaNemQuemJaEstaDoLado() {
        Jogo jogo = laco("ferro");
        assertFalse(RegrasTest.turno(jogo).contains("puxa"));
        assertEquals(4, jogo.x.get(1));
        jogo = laco("goblin");
        jogo.x.set(1, 2);
        assertFalse(RegrasTest.turno(jogo).contains("puxa"));
        assertEquals(2, jogo.x.get(1));
    }

    // ---- a ferreira, a faiscadora e o tropeiro
    @Test
    void aFerreiraDesmontaAArmadilha() {
        Jogo jogo = mesa("#.^....#");
        jogo.adicionar("ferreira", "Ferreira", 1, 1);
        jogo.adicionar("goblin", "G1", 6, 1);
        assertTrue(RegrasTest.turno(jogo).startsWith("Ferreira desmonta a armadilha\n"));
        assertEquals(30, jogo.vida.get(0));
        assertEquals(2, jogo.x.get(0));                         // o martelo pesa: uma casa por vez
        assertEquals("#......#", jogo.mapa.get(1).toString());
    }

    @Test
    void aCorrentezaAjudaAFaiscadoraSoDentroDaAgua() {
        for (boolean agua : new boolean[] {true, false}) {
            Jogo jogo = mesa(agua ? "#~..#" : "#.~.#");
            jogo.adicionar("faiscadora", "Faiscadora", 1, 1);
            jogo.adicionar("goblin", "G1", 2, 1);
            String log = RegrasTest.turno(jogo);
            assertEquals(agua, log.contains("a correnteza ajuda Faiscadora"));
            assertTrue(log.contains("Faiscadora acerta G1 com bateia: " + (agua ? 7 : 3) + " de dano"), log);
        }
    }

    @Test
    void oTropeiroJaEntraComAPocao() {
        Jogo jogo = mesa("#......#");
        jogo.adicionar("tropeiro", "Tropeiro", 1, 1);
        jogo.adicionar("goblin", "G1", 6, 1);
        jogo.vida.set(0, 5);
        assertTrue(RegrasTest.turno(jogo).startsWith("Tropeiro bebe a poção: vida 13\n"));
    }
}
