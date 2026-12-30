package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Cada estado, sozinho: o que a vez faz e qual vem depois. Sem mesa, sem dado. */
class EstadoTest {

    /** Uma vez de mentira: anota o que o estado pediu. */
    static class VezAnotada implements Vez {
        final List<String> pedidos = new ArrayList<>();
        boolean alguemDoLado;

        VezAnotada(boolean alguemDoLado) { this.alguemDoLado = alguemDoLado; }

        @Override public void agir() { pedidos.add("agir"); }
        @Override public boolean alguemDoLado() { return alguemDoLado; }
        @Override public void saltar() { pedidos.add("saltar"); }
        @Override public void perder() { pedidos.add("perder"); }
    }

    @Test
    void prontoAgeEContinuaPronto() {
        VezAnotada vez = new VezAnotada(true);
        assertEquals(new Pronto(), new Pronto().vez(vez));
        assertEquals(List.of("agir"), vez.pedidos);
    }

    @Test
    void deTocaiaSemNinguemDoLadoEsperaParado() {
        VezAnotada vez = new VezAnotada(false);
        assertEquals(new DeTocaia(), new DeTocaia().vez(vez));
        assertEquals(List.of(), vez.pedidos);
    }

    @Test
    void deTocaiaComAlguemDoLadoSaltaEFicaAVista() {
        VezAnotada vez = new VezAnotada(true);
        assertEquals(new Pronto(), new DeTocaia().vez(vez));
        assertEquals(List.of("saltar"), vez.pedidos);
    }

    @Test
    void atordoadoPerdeAVezEVoltaAoQueEra() {
        VezAnotada vez = new VezAnotada(true);
        assertEquals(new Pronto(), new Atordoado(new Pronto()).vez(vez));
        assertEquals(List.of("perder"), vez.pedidos);
    }

    @Test
    void atordoadoDeTocaiaNaoSaltaEContinuaEscondido() {
        assertEquals(new Atordoado(new DeTocaia()), new DeTocaia().desequilibrar());
        VezAnotada vez = new VezAnotada(true);   // tem alguém do lado, e mesmo assim
        assertEquals(new DeTocaia(), new DeTocaia().desequilibrar().vez(vez));
        assertEquals(List.of("perder"), vez.pedidos);
    }

    @Test
    void oAtordoadoNaoSeSoma() {
        Estado uma = new Pronto().desequilibrar();
        assertEquals(uma, uma.desequilibrar());
    }

    @Test
    void caidoNaoJogaENaoLevanta() {
        VezAnotada vez = new VezAnotada(true);
        assertEquals(new Caido(), new Caido().vez(vez));
        assertEquals(new Caido(), new Caido().desequilibrar());
        assertEquals(List.of(), vez.pedidos);
    }

    @Test
    void quemEstaDeTocaiaSoEVistoDePerto() {
        assertTrue(new DeTocaia().vistoDe(1));
        assertFalse(new DeTocaia().vistoDe(2));
        assertFalse(new Atordoado(new DeTocaia()).vistoDe(2));
        assertTrue(new Pronto().vistoDe(9));
        assertTrue(new Atordoado(new Pronto()).vistoDe(9));
    }
}
