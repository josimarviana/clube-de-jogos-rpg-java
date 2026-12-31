package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** A montagem: o que não se diz fica no comum, e o que não combina não sai. */
class MontagemTest {

    /** O mínimo que passa na conferência. */
    static Heroi.Montagem qualquer() { return Heroi.montar("aprendiz").vida(10).arma("vara", 1, 2); }

    // ---- casos normais
    @Test
    void quemNaoDizNadaFicaNoComum() {
        Heroi heroi = qualquer().pronto();
        assertEquals(2, heroi.passo());
        assertEquals("", heroi.item());
        assertEquals(0, heroi.cura() + heroi.naAgua());
        assertFalse(heroi.desarma());
        assertEquals(new Golpe("vara", 2, Elemento.COMUM), new ComFogo(heroi).golpe(new DadoCombinado(2), 1));   // sem traço de fogo
    }

    /** Todos os números diferentes: se dois trocarem de lugar no caminho, alguma linha reclama. */
    @Test
    void cadaTracoChegaNoSeuLugar() {
        Heroi heroi = Heroi.montar("faz-tudo").vida(31).passo(3).arma("enxada", 5, 7).alcance(4).cura(8)
                .comFogo(9).naAgua(6).desarma().traz("poção").pronto();
        assertEquals("faz-tudo", heroi.oficio());
        assertEquals(31, heroi.vidaCheia());
        assertEquals(3, heroi.passo());
        assertEquals(new Golpe("enxada", 7, Elemento.COMUM), heroi.golpe((menor, maior) -> maior, 4));
        assertEquals(new Golpe("enxada", 5, Elemento.COMUM), heroi.golpe((menor, maior) -> menor, 4));
        assertEquals(new Golpe("enxada de fogo", 16, Elemento.FOGO), new ComFogo(heroi).golpe((menor, maior) -> maior, 1));
        assertEquals(8, heroi.cura());
        assertEquals(6, heroi.naAgua());
        assertTrue(heroi.desarma());
        assertEquals("poção", heroi.item());
    }

    // ---- casos de limite
    @Test
    void oGolpeVaiAteOAlcanceENaoPassa() {
        Heroi heroi = qualquer().alcance(3).pronto();
        assertEquals(new Golpe("vara", 1, Elemento.COMUM), heroi.golpe(new DadoCombinado(1), 3));
        assertEquals(Golpe.NENHUM, heroi.golpe(new DadoCombinado(), 4));   // nem joga o dado
    }

    @Test
    void aMesmaMontagemFazHeroisSeparados() {
        Heroi.Montagem montagem = qualquer();
        Heroi primeiro = montagem.pronto();
        Heroi segundo = montagem.vida(25).pronto();
        assertNotSame(primeiro, segundo);
        assertEquals(10, primeiro.vidaCheia());   // quem já está pronto não muda mais
        assertEquals(25, segundo.vidaCheia());
    }

    @Test
    void cadaPedidoComecaUmaMontagemNova() {
        Oficios.raizeira().vida(1);
        assertEquals(20, Oficios.raizeira().pronto().vidaCheia());
    }

    // ---- o que não pode sair pronto
    static Stream<Arguments> defeitos() {
        return Stream.of(
                Arguments.of(Heroi.montar("aprendiz"), "falta a vida; falta a arma"),
                Arguments.of(qualquer().vida(0), "falta a vida"),
                Arguments.of(qualquer().arma("vara", 5, 2), "a arma tira de 5 a 2"),
                Arguments.of(qualquer().cura(-6), "número negativo"),
                Arguments.of(qualquer().alcance(0), "alcance 0"),
                Arguments.of(qualquer().puxa(), "puxa, mas só alcança quem já está do lado"),
                Arguments.of(qualquer().alcance(3).puxa().empurraCom(2), "puxa e empurra no mesmo golpe"));
    }

    @ParameterizedTest
    @MethodSource("defeitos")
    void prontoDizTudoOQueFalta(Heroi.Montagem montagem, String motivo) {
        var erro = assertThrows(IllegalStateException.class, montagem::pronto);
        assertEquals("aprendiz: " + motivo, erro.getMessage());
    }
}
