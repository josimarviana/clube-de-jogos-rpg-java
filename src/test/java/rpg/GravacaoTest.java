package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Aula 15: gravar as jogadas e rever a batalha sem a semente. */
class GravacaoTest {
    static List<String> gravarTudo(String sala, long semente) throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, sala, semente);
        DesfazerTest.ateOFim(partida);
        return partida.jogadas();
    }

    // ---- caso normal
    @Test
    void reverDaAMesmaBatalhaSemASemente() throws Exception {
        Partida jogada = Partida.abrir(Mesas.CADERNO, "sala-11", 9);
        DesfazerTest.ateOFim(jogada);
        Partida revista = Partida.rever(Mesas.CADERNO, "sala-11", gravarTudo("sala-11", 9));
        DesfazerTest.ateOFim(revista);
        assertEquals(jogada.diario(), revista.diario());
        assertEquals(jogada.quadro(), revista.quadro());
    }

    @Test
    void cadaLinhaEhUmaVez() throws Exception {
        List<String> linhas = gravarTudo("", 7);
        assertEquals("Ana;", linhas.get(0));       // a Ana anda e não alcança: não joga o dado
        assertEquals("Carla;8", linhas.get(1));    // a magia de 8 no esqueleto
        assertEquals("E1;", linhas.get(3));        // o esqueleto anda e não ataca
    }

    @Test
    void aJogadaVaiELinhaVolta() {
        Jogada jogada = new Jogada("Vaqueira", List.of(3, 1));
        assertEquals("Vaqueira;3,1", jogada.linha());
        Jogada lida = Jogada.daLinha("Vaqueira;3,1");
        assertEquals("Vaqueira", lida.quem());
        assertEquals(List.of(3, 1), lida.numeros());
        assertEquals(List.of(), Jogada.daLinha("E1;").numeros());
    }

    @Test
    void oOleoTambemVaiNaGravacao() throws Exception {
        Partida jogada = Partida.abrir(Mesas.CADERNO, "sala-8", 7);
        DesfazerTest.ateOFim(jogada);
        assertTrue(jogada.diario().stream().anyMatch(l -> l.contains("joga o óleo aceso")));
        Partida revista = Partida.rever(Mesas.CADERNO, "sala-8", gravarTudo("sala-8", 7));
        DesfazerTest.ateOFim(revista);
        assertEquals(jogada.diario(), revista.diario());
    }

    // ---- casos de limite
    @Test
    void naRevistaDaParaDesfazerERever() throws Exception {
        Partida revista = Partida.rever(Mesas.CADERNO, "sala-11", gravarTudo("sala-11", 9));
        DesfazerTest.ateARodada(revista, 9);
        Quadro nona = revista.quadro();
        revista.vez();
        revista.vez();
        revista.desfazer();
        revista.desfazer();
        assertEquals(nona, revista.quadro());
    }

    @Test
    void aGravacaoQueParaNoMeioParaAli() throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-11", 9);
        DesfazerTest.ateARodada(partida, 5);
        Partida revista = Partida.rever(Mesas.CADERNO, "sala-11", partida.jogadas());
        DesfazerTest.ateOFim(revista);
        assertEquals(partida.quadro(), revista.quadro());
        assertFalse(revista.acabou());
        assertEquals(List.of(), revista.vez());   // sem dado, não inventa a vez seguinte
    }

    @Test
    void oQueFoiDesfeitoNaoSeGrava() throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-11", 9);
        DesfazerTest.ateARodada(partida, 9);
        List<String> antes = partida.jogadas();
        partida.vez();
        partida.desfazer();
        assertEquals(antes, partida.jogadas());
    }

    // ---- casos inválidos
    @Test
    void aGravacaoDeOutraSala() throws Exception {
        List<String> entrada = gravarTudo("", 7);
        var erro = assertThrows(IllegalArgumentException.class, () -> Partida.rever(Mesas.CADERNO, "sala-11", entrada));
        assertTrue(erro.getMessage().startsWith("linha 1: a vez era de "), erro.getMessage());
    }

    @Test
    void umNumeroMexidoNaGravacao() throws Exception {
        List<String> linhas = new ArrayList<>(gravarTudo("", 7));
        linhas.set(1, "Carla;99");
        var erro = assertThrows(IllegalArgumentException.class, () -> Partida.rever(Mesas.CADERNO, "", linhas));
        assertEquals("linha 2: a jogada de Carla tem 99 onde o dado vai de 3 a 10", erro.getMessage());
    }

    @Test
    void linhaQueNaoEhJogada() throws Exception {
        List<String> linhas = List.of("# a entrada da mina", "Ana", "Carla;oito");
        var erro = assertThrows(IllegalArgumentException.class, () -> Partida.rever(Mesas.CADERNO, "", linhas));
        assertEquals("linha 2: a jogada precisa de quem e dos números: Ana", erro.getMessage());
    }
}
