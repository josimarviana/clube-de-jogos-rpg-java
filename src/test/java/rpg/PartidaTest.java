package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.NoSuchFileException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** A porta do motor, vista por quem está do lado de fora. */
class PartidaTest {
    static final int VITORIA = 12;   // com esta semente, os heróis vencem a décima sala

    static Partida abrir() throws Exception { return Partida.abrir("sala-10", VITORIA); }

    static List<String> jogarTudo(Partida partida) {
        List<String> linhas = new ArrayList<>();
        for (int r = 0; r < 30 && !partida.acabou(); r++) linhas.addAll(partida.rodada());
        return linhas;
    }

    // ---- caso normal
    @Test
    void umaRodadaPorVezDaAMesmaBatalha() throws Exception {
        Jogo inteiro = DecimaSalaTest.sala(VITORIA);
        while (!inteiro.acabou()) JogoTest.capturar(inteiro::turno);
        Partida partida = abrir();
        jogarTudo(partida);
        assertEquals(inteiro.diario.linhas, partida.diario());
        assertEquals(inteiro.rodada, partida.quadro().rodada());
        assertTrue(partida.venceram());
    }

    @Test
    void aRodadaContaSoONovo() throws Exception {
        Partida partida = abrir();
        List<String> tudo = new ArrayList<>(partida.diario());
        tudo.addAll(partida.rodada());
        tudo.addAll(partida.rodada());
        assertEquals(tudo, partida.diario());
        assertTrue(tudo.contains("M1 caiu!"));
    }

    @Test
    void oQuadroMostraAMesaDaquelaHora() throws Exception {
        Partida partida = abrir();
        Quadro antes = partida.quadro();
        assertEquals("#Ap.~~~..^~GCR#", antes.mapa().get(3));
        assertEquals(new Quadro.Pessoa("Ana", true, 30, 30, "", List.of("bênção", "anel")), antes.pessoas().get(0));
        partida.rodada();
        assertEquals("#Ap.~~~..^~GCR#", antes.mapa().get(3));   // o quadro antigo não muda
        assertEquals(1, partida.quadro().rodada());
        assertEquals(antes.ouro() - 1, partida.quadro().ouro());
        assertEquals("poção", partida.quadro().pessoas().get(0).naMao());
    }

    @Test
    void oMotorNaoEscreveNaTela() throws Exception {
        String saida = JogoTest.capturar(() -> {
            try {
                Partida partida = abrir();
                partida.rodada();
                partida.riscarGiz();
                partida.voltarAoGiz();   // a cópia também fica calada
                jogarTudo(partida);
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });
        assertEquals("", saida);
    }

    // ---- o defeito do painel do Bruno
    @Test
    void olharNaoMudaABatalha() throws Exception {
        Partida sem = abrir();
        Partida com = abrir();
        for (int r = 0; r < 30 && !sem.acabou(); r++) {
            for (Quadro.Pessoa p : com.quadro().pessoas()) com.previsao(p.nome());
            com.diario();
            assertEquals(sem.rodada(), com.rodada());
        }
        assertEquals(sem.quadro(), com.quadro());
    }

    // ---- o giz
    @Test
    void aPortaJaVemRiscada() throws Exception {
        Partida partida = abrir();
        Quadro porta = partida.quadro();
        jogarTudo(partida);
        partida.voltarAoGiz();
        assertEquals(porta, partida.quadro());
        assertFalse(partida.acabou());
    }

    @Test
    void oGizNovoValeNoLugarDoAntigo() throws Exception {
        Partida partida = abrir();
        for (int r = 0; r < 3; r++) partida.rodada();
        partida.riscarGiz();
        Quadro riscado = partida.quadro();
        List<String> diario = partida.diario();
        for (int vez = 0; vez < 2; vez++) {
            partida.rodada();
            partida.voltarAoGiz();
            assertEquals(riscado, partida.quadro());
            assertEquals(diario, partida.diario());
        }
    }

    // ---- desfazer
    @Test
    void desfazerVoltaUmaRodada() throws Exception {
        Partida partida = abrir();
        for (int r = 0; r < 3; r++) partida.rodada();
        Quadro terceira = partida.quadro();
        List<String> diario = partida.diario();
        partida.rodada();
        assertTrue(partida.desfazer());
        assertEquals(terceira, partida.quadro());
        assertEquals(diario, partida.diario());
    }

    @Test
    void naPortaNaoHaOQueDesfazer() throws Exception {
        Partida partida = abrir();
        Quadro porta = partida.quadro();
        assertFalse(partida.desfazer());
        assertEquals(porta, partida.quadro());
    }

    // ---- casos de limite
    @Test
    void depoisDoFimNaoAconteceNada() throws Exception {
        Partida partida = abrir();
        jogarTudo(partida);
        Quadro fim = partida.quadro();
        assertEquals(List.of(), partida.rodada());
        assertEquals(fim, partida.quadro());
    }

    @Test
    void quemNaoEntrouNoMapaNaoApareceNoQuadro() throws Exception {
        Quadro entrada = Partida.abrir("", 7).quadro();
        assertTrue(entrada.pessoas().stream().noneMatch(p -> p.nome().equals("Mariana")));
        assertEquals(7, entrada.pessoas().size());
    }

    @Test
    void aVidaDeQuemCaiuEhZero() throws Exception {
        Partida partida = abrir();
        jogarTudo(partida);
        for (Quadro.Pessoa p : partida.quadro().pessoas()) {
            assertTrue(p.vida() >= 0 && p.vida() <= p.vidaCheia(), p.toString());
        }
        assertEquals(0, partida.quadro().pessoas().get(4).vida());   // M1
    }

    // ---- casos inválidos
    @Test
    void ninguemDeForaMexeNasListas() throws Exception {
        Partida partida = abrir();
        assertThrows(UnsupportedOperationException.class, () -> partida.quadro().pessoas().clear());
        assertThrows(UnsupportedOperationException.class, () -> partida.quadro().mapa().clear());
        assertThrows(UnsupportedOperationException.class, () -> partida.quadro().pessoas().get(0).leva().clear());
        assertThrows(UnsupportedOperationException.class, () -> partida.diario().clear());
        assertThrows(UnsupportedOperationException.class, () -> partida.rodada().clear());
    }

    @Test
    void salaENomeQueNaoExistem() throws Exception {
        assertThrows(NoSuchFileException.class, () -> Partida.abrir("sala-99", 7));
        var erro = assertThrows(IllegalArgumentException.class, () -> abrir().previsao("Bruno"));
        assertEquals("ninguém se chama Bruno", erro.getMessage());
    }
}
