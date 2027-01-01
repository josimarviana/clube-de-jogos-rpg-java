package controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arquivos.CadernoEmPasta;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import rpg.Caderno;
import rpg.Fato;
import rpg.Memoria;
import rpg.Partida;

/** A campanha do começo ao fim, com a memória combinada: sem arquivo, sem terminal e sem janela. */
class CampanhaTest {
    static final Caderno CADERNO = new CadernoEmPasta(Path.of("campanha"));
    final List<Fato> guardados = new ArrayList<>();
    boolean discoCheio;

    final Memoria memoria = new Memoria() {
        @Override public List<Fato> fatos() { return List.copyOf(guardados); }

        @Override public void acrescentar(List<Fato> batalha) {
            if (discoCheio) throw new UncheckedIOException(new IOException("disco cheio"));
            guardados.addAll(batalha);
        }
    };

    Campanha abrir(long semente) { return new Campanha(CADERNO, memoria, n -> semente + n); }

    static void lutar(Campanha campanha) {
        for (int r = 0; !campanha.partida().acabou(); r++) {
            assertTrue(r < 300, "a batalha não acaba: " + campanha.pagina().sala());
            campanha.partida().rodada();
        }
    }

    /** Devolve as salas abertas, na ordem. */
    static List<String> ateOFim(Campanha campanha) {
        List<String> salas = new ArrayList<>();
        while (!campanha.acabou()) {
            salas.add(campanha.pagina().sala());
            lutar(campanha);
            campanha.seguir();
        }
        return salas;
    }

    // ---- caso normal
    @Test
    void daEntradaDaMinaAteAUltimaParede() {
        Campanha campanha = abrir(7);
        List<String> salas = ateOFim(campanha);
        assertEquals("", salas.get(0));
        assertEquals("sala-14", salas.get(salas.size() - 1));
        assertEquals(15, campanha.salas());
        assertEquals(15, campanha.vencidas());
        assertEquals(17, campanha.batalhas());
        assertEquals(17, salas.size());
        assertNull(campanha.partida());
        assertFalse(campanha.podeSeguir());
        assertThrows(IllegalStateException.class, campanha::seguir);
    }

    @Test
    void quemSaiNoMeioEncontraAMesmaCampanha() {
        List<String> semParar = ateOFim(abrir(7));
        guardados.clear();
        List<String> parando = new ArrayList<>();
        for (Campanha hoje = abrir(7); !hoje.acabou(); hoje = abrir(7)) {   // uma batalha por dia
            parando.add(hoje.pagina().sala());
            lutar(hoje);
            hoje.seguir();
        }
        assertEquals(semParar, parando);
    }

    // ---- casos de limite
    @Test
    void quemPerdeEncontraAMesmaSalaComOutraSorte() {
        Campanha campanha = abrir(3);   // a semente 3 perde a entrada
        Partida primeira = campanha.partida();
        lutar(campanha);
        assertFalse(primeira.venceram());
        campanha.seguir();
        assertEquals("", campanha.pagina().sala());
        assertEquals(0, campanha.vencidas());
        assertEquals(1, campanha.batalhas());
        lutar(campanha);
        assertFalse(primeira.diario().equals(campanha.partida().diario()));
    }

    @Test
    void noMeioDaBatalhaNaoSeSegue() {
        Campanha campanha = abrir(7);
        campanha.partida().rodada();
        assertFalse(campanha.podeSeguir());
        assertEquals("a batalha ainda não acabou", assertThrows(IllegalStateException.class, campanha::seguir).getMessage());
        assertTrue(guardados.isEmpty());
    }

    @Test
    void semLugarParaGuardarABatalhaContinuaAqui() {
        Campanha campanha = abrir(7);
        lutar(campanha);
        Partida aqui = campanha.partida();
        discoCheio = true;
        assertThrows(UncheckedIOException.class, campanha::seguir);
        assertSame(aqui, campanha.partida());
        assertEquals("", campanha.pagina().sala());
        discoCheio = false;
        campanha.seguir();
        assertEquals("sala-1", campanha.pagina().sala());
    }

    @Test
    void oQueOPainelJaGuardouNaoEntraDeNovo() {
        Campanha campanha = abrir(7);
        lutar(campanha);
        memoria.acrescentar(campanha.partida().fatos());
        campanha.seguir();
        assertEquals(1, campanha.batalhas());
    }

    @Test
    void oQueSeDesfezDepoisDoFimNaoConta() {
        Campanha campanha = abrir(7);
        lutar(campanha);
        campanha.partida().desfazer();
        assertFalse(campanha.podeSeguir());
        campanha.partida().vez();
        assertTrue(campanha.podeSeguir());
        campanha.seguir();
        assertEquals(1, guardados.stream().filter(Fato.AcabouSala.class::isInstance).count());
    }

    @Test
    void aSalaDeForaDoEnredoNaoEntraNaConta() {
        guardados.add(new Fato.AbriuSala("sala-99", 1));
        guardados.add(new Fato.AcabouSala(true, 1));
        Campanha campanha = abrir(7);
        assertEquals(0, campanha.vencidas());
        assertEquals("", campanha.pagina().sala());
    }
}
