package controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rpg.Partida;
import rpg.Quadro;

/** O controle, sem janela e sem teclado. */
class ControleTest {
    private final Partida partida = abrir();
    private final Controle controle = new Controle(partida);

    static Partida abrir() {
        try {
            return Partida.abrir("sala-14", 14);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    // ---- caso normal
    @Test
    void cadaPedidoFazOMesmoQueAPartida() {
        Partida outra = abrir();
        assertEquals(outra.vez(), controle.fazer(Pedido.VEZ));
        assertEquals(outra.rodada(), controle.fazer(Pedido.RODADA));
        assertEquals(outra.quadro(), partida.quadro());
        outra.desfazer();
        controle.fazer(Pedido.DESFAZER);
        assertEquals(outra.quadro(), partida.quadro());
    }

    @Test
    void oGizEAVolta() {
        controle.fazer(Pedido.RODADA);
        Quadro noGiz = partida.quadro();
        controle.fazer(Pedido.GIZ);
        controle.fazer(Pedido.RODADA);
        controle.fazer(Pedido.VOLTAR);
        assertEquals(noGiz, partida.quadro());
    }

    @Test
    void aMesmaListaDePedidosDaAMesmaBatalha() {
        for (int semente = 1; semente <= 20; semente++) {
            List<Pedido> pedidos = new Random(semente).ints(60, 0, Pedido.values().length).mapToObj(n -> Pedido.values()[n]).toList();
            Partida uma = abrir(), outra = abrir();
            pedidos.forEach(new Controle(uma)::fazer);
            pedidos.forEach(new Controle(outra)::fazer);
            assertEquals(uma.quadro(), outra.quadro());
        }
    }

    // ---- casos de limite
    @Test
    void noComecoNaoHaOQueDesfazer() {
        assertFalse(controle.pode(Pedido.DESFAZER));
        controle.fazer(Pedido.VEZ);
        assertTrue(controle.pode(Pedido.DESFAZER));
        controle.fazer(Pedido.GIZ);
        assertFalse(controle.pode(Pedido.DESFAZER));   // antes do giz não se volta mais
    }

    @Test
    void depoisDoFimSoDaParaVoltar() {
        for (int r = 0; r < 14; r++) controle.fazer(Pedido.RODADA);
        assertTrue(partida.acabou());
        assertFalse(controle.pode(Pedido.VEZ) || controle.pode(Pedido.RODADA));
        assertTrue(controle.pode(Pedido.DESFAZER) && controle.pode(Pedido.VOLTAR));
    }

    @Test
    void aGravacaoTambemAcaba(@TempDir Path pasta) throws Exception {
        controle.fazer(Pedido.VEZ);
        controle.fazer(Pedido.VEZ);
        partida.gravar(pasta.resolve("duas.jogadas"));
        Controle revista = new Controle(Partida.rever("sala-14", pasta.resolve("duas.jogadas")));
        assertTrue(revista.pode(Pedido.VEZ));
        revista.fazer(Pedido.VEZ);
        revista.fazer(Pedido.VEZ);
        assertFalse(revista.pode(Pedido.VEZ));   // a batalha não acabou, mas a gravação sim
    }

    // ---- caso inválido
    @Test
    void oPedidoQueNaoCabeNaoFazNada() {
        Quadro antes = partida.quadro();
        assertEquals(List.of(), controle.fazer(Pedido.DESFAZER));
        assertEquals(antes, partida.quadro());
        for (int r = 0; r < 14; r++) controle.fazer(Pedido.RODADA);
        Quadro fim = partida.quadro();
        assertEquals(List.of(), controle.fazer(Pedido.VEZ));
        assertEquals(fim, partida.quadro());
    }
}
