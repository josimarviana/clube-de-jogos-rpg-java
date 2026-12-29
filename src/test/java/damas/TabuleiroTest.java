package damas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** O que o tabuleiro do livro 1 já fazia. Estes testes não falam de RPG. */
class TabuleiroTest {
    static final List<String> INICIO = List.of(
            ".p.p.p.p", "p.p.p.p.", ".p.p.p.p", "........",
            "........", "b.b.b.b.", ".b.b.b.b", "b.b.b.b.");

    // ---- casos normais
    @Test
    void asPretasEstaoDe1A12EAsBrancasDe21A32() {
        Tabuleiro t = new Tabuleiro(INICIO);
        for (int casa = 1; casa <= 32; casa++) {
            char esperada = casa <= 12 ? 'p' : casa >= 21 ? 'b' : '.';
            assertEquals(esperada, t.peca(casa), "casa " + casa);
        }
    }

    @Test
    void quemSaiDeixaACasaVazia() {
        Tabuleiro t = new Tabuleiro(INICIO);
        assertEquals('b', t.tirar(21));
        assertEquals('.', t.peca(21));
        assertEquals("..b.b.b.", t.linhas().get(5));
    }

    // ---- casos de limite
    @Test
    void osCantosDaNumeracao() {
        assertEquals(List.of(0, 1), List.of(Tabuleiro.linhaDaCasa(1), Tabuleiro.colunaDaCasa(1)));
        assertEquals(List.of(1, 0), List.of(Tabuleiro.linhaDaCasa(5), Tabuleiro.colunaDaCasa(5)));
        assertEquals(List.of(7, 6), List.of(Tabuleiro.linhaDaCasa(32), Tabuleiro.colunaDaCasa(32)));
    }

    // ---- casos inválidos
    @Test
    void casaQueNaoExiste() {
        Tabuleiro t = new Tabuleiro(INICIO);
        assertThrows(IllegalArgumentException.class, () -> t.peca(0));
        assertThrows(IllegalArgumentException.class, () -> t.tirar(33));
    }

    @Test
    void tabuleiroMalEscrito() {
        assertThrows(IllegalArgumentException.class, () -> new Tabuleiro(INICIO.subList(0, 7)));
        assertThrows(IllegalArgumentException.class, () -> trocando(".p.p.p."));
        assertThrows(IllegalArgumentException.class, () -> trocando(".p.x.p.p"));
        assertThrows(IllegalArgumentException.class, () -> trocando("pp.p.p.p"));
    }

    static Tabuleiro trocando(String primeira) {
        List<String> linhas = new ArrayList<>(Collections.nCopies(8, "........"));
        linhas.set(0, primeira);
        return new Tabuleiro(linhas);
    }
}
