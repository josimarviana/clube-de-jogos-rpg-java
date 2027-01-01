package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ArbitroDeXadrezTest {
    private final Arbitro xadrez = new ArbitroDeXadrez();

    private Parecer conferir(String mesa, String jogada) { return xadrez.conferir(new Pergunta("xadrez", mesa, jogada)); }

    @Test
    void aVezTroca() {
        assertEquals(new Parecer.Vale("pretas"), conferir("", "e2e4"));
        assertEquals(new Parecer.Vale("brancas"), conferir("e2e4", "e7e5"));
    }

    @Test
    void oMateAcabaAPartida() {
        assertEquals(new Parecer.Vale("acabou"), conferir("f2f3 e7e5 g2g4", "d8h4"));
        assertEquals(new Parecer.NaoVale("não vale: a2a3"), conferir("f2f3 e7e5 g2g4 d8h4", "a2a3"));
    }

    @Test
    void oQueNaoVale() {
        assertEquals(new Parecer.NaoVale("não vale: e2e5"), conferir("", "e2e5"));
        assertEquals(new Parecer.NaoVale("não vale: e7e5"), conferir("", "e7e5"));      // a vez é das brancas
    }

    @Test
    void oQueNaoSeEntende() {
        assertEquals(new Parecer.NaoEntendeu("não é um lance: cavalo"), conferir("", "cavalo"));
        assertEquals(new Parecer.NaoEntendeu("a história não fecha: e2e5"), conferir("e2e5", "e7e5"));
    }
}
