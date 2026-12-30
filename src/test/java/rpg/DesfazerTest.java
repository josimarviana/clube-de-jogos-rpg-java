package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Aula 15: voltar uma vez e ver de novo, pela porta do motor. A sala da tocaia, com a semente da Carla. */
class DesfazerTest {
    static Partida abrir() throws Exception { return Partida.abrir("sala-11", 9); }

    /** Joga rodadas até chegar lá, até a batalha acabar ou até a gravação parar de andar. */
    static void ateARodada(Partida partida, int rodada) {
        while (!partida.acabou() && partida.quadro().rodada() < rodada) {
            Quadro antes = partida.quadro();
            partida.rodada();
            if (antes.equals(partida.quadro())) return;   // não andou: a gravação acabou
        }
    }

    static void ateOFim(Partida partida) { ateARodada(partida, 30); }

    // ---- caso normal
    @Test
    void umaVezPorVezDaAMesmaBatalha() throws Exception {
        Partida rodadas = abrir();
        ateOFim(rodadas);
        Partida vezes = abrir();
        for (int n = 0; n < 500 && !vezes.acabou(); n++) vezes.vez();
        assertEquals(rodadas.diario(), vezes.diario());
        assertEquals(rodadas.quadro(), vezes.quadro());
    }

    @Test
    void desfazerVoltaUmaVez() throws Exception {
        Partida partida = abrir();
        ateARodada(partida, 8);
        Quadro antes = partida.quadro();
        List<String> diario = partida.diario();
        List<String> daVez = partida.vez();
        assertTrue(partida.desfazer());
        assertEquals(antes, partida.quadro());
        assertEquals(diario, partida.diario());
        assertEquals(daVez, partida.vez());   // e a mesma vez volta igual
    }

    @Test
    void voltarARodadaOitoESeguirDaAMesmaBatalha() throws Exception {
        Partida direto = abrir();
        ateOFim(direto);
        Partida volta = abrir();
        ateARodada(volta, 8);
        assertTrue(volta.diario().contains("Vaqueira perde o equilíbrio"));
        while (volta.quadro().rodada() >= 8) volta.desfazer();
        ateOFim(volta);
        assertEquals(direto.diario(), volta.diario());
        assertFalse(volta.venceram());   // a derrota da Carla, e não outra batalha
    }

    // ---- casos de limite
    @Test
    void desfazerAteAPorta() throws Exception {
        Partida partida = abrir();
        Quadro porta = partida.quadro();
        ateOFim(partida);
        while (partida.desfazer()) { }
        assertEquals(porta, partida.quadro());
        assertFalse(partida.desfazer());
    }

    @Test
    void depoisDoFimDesfazEVoltaAoMesmoFim() throws Exception {
        Partida partida = abrir();
        ateOFim(partida);
        Quadro fim = partida.quadro();
        for (int n = 0; n < 5; n++) partida.desfazer();
        assertFalse(partida.acabou());
        ateOFim(partida);
        assertEquals(fim, partida.quadro());
    }

    @Test
    void oDesfazerParaNoGiz() throws Exception {
        Partida partida = abrir();
        ateARodada(partida, 4);
        partida.riscarGiz();
        Quadro riscado = partida.quadro();
        partida.rodada();
        while (partida.desfazer()) { }
        assertEquals(riscado, partida.quadro());
    }

    @Test
    void voltarAoGizComecaUmaHistoriaNova(@org.junit.jupiter.api.io.TempDir java.nio.file.Path pasta) throws Exception {
        Partida partida = abrir();
        ateARodada(partida, 7);
        partida.riscarGiz();
        partida.rodada();
        partida.desfazer();
        partida.voltarAoGiz();   // a tentativa abandonada sai inteira, feitas e desfeitas
        ateOFim(partida);
        java.nio.file.Path arquivo = pasta.resolve("giz.jogadas");
        partida.gravar(arquivo);
        Partida revista = Partida.rever("sala-11", arquivo);
        ateOFim(revista);
        assertEquals(partida.diario(), revista.diario());
    }

    @Test
    void oGizAindaTentaComOutraSorte() throws Exception {
        Partida partida = abrir();
        ateARodada(partida, 7);
        partida.riscarGiz();
        List<String> primeira = partida.rodada();
        partida.voltarAoGiz();
        assertNotEquals(primeira, partida.rodada());   // na semente 9, a pedra tira 4, e não 7
        assertTrue(partida.desfazer());                 // e a tentativa nova também se desfaz
    }
}
