package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Aula 15: gravar as jogadas e rever a batalha sem a semente. */
class GravacaoTest {
    @TempDir Path pasta;

    Path gravarTudo(String sala, long semente) throws Exception {
        Partida partida = Partida.abrir(sala, semente);
        DesfazerTest.ateOFim(partida);
        Path arquivo = pasta.resolve(sala + ".jogadas");
        partida.gravar(arquivo);
        return arquivo;
    }

    // ---- caso normal
    @Test
    void reverDaAMesmaBatalhaSemASemente() throws Exception {
        Partida jogada = Partida.abrir("sala-11", 9);
        DesfazerTest.ateOFim(jogada);
        Partida revista = Partida.rever("sala-11", gravarTudo("sala-11", 9));
        DesfazerTest.ateOFim(revista);
        assertEquals(jogada.diario(), revista.diario());
        assertEquals(jogada.quadro(), revista.quadro());
    }

    @Test
    void cadaLinhaEhUmaVez() throws Exception {
        List<String> linhas = Files.readAllLines(gravarTudo("", 7));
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
        Partida jogada = Partida.abrir("sala-8", 7);
        DesfazerTest.ateOFim(jogada);
        assertTrue(jogada.diario().stream().anyMatch(l -> l.contains("joga o óleo aceso")));
        Partida revista = Partida.rever("sala-8", gravarTudo("sala-8", 7));
        DesfazerTest.ateOFim(revista);
        assertEquals(jogada.diario(), revista.diario());
    }

    // ---- casos de limite
    @Test
    void naRevistaDaParaDesfazerERever() throws Exception {
        Partida revista = Partida.rever("sala-11", gravarTudo("sala-11", 9));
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
        Partida partida = Partida.abrir("sala-11", 9);
        DesfazerTest.ateARodada(partida, 5);
        Path metade = pasta.resolve("metade.jogadas");
        partida.gravar(metade);
        Partida revista = Partida.rever("sala-11", metade);
        DesfazerTest.ateOFim(revista);
        assertEquals(partida.quadro(), revista.quadro());
        assertFalse(revista.acabou());
        assertEquals(List.of(), revista.vez());   // sem dado, não inventa a vez seguinte
    }

    @Test
    void oQueFoiDesfeitoNaoSeGrava() throws Exception {
        Partida partida = Partida.abrir("sala-11", 9);
        DesfazerTest.ateARodada(partida, 9);
        Path antes = pasta.resolve("antes.jogadas");
        partida.gravar(antes);
        partida.vez();
        partida.desfazer();
        Path depois = pasta.resolve("depois.jogadas");
        partida.gravar(depois);
        assertEquals(Files.readAllLines(antes), Files.readAllLines(depois));
    }

    // ---- casos inválidos
    @Test
    void aGravacaoDeOutraSala() throws Exception {
        Path entrada = gravarTudo("", 7);
        var erro = assertThrows(IllegalArgumentException.class, () -> Partida.rever("sala-11", entrada));
        assertTrue(erro.getMessage().startsWith(".jogadas, linha 1: a vez era de "), erro.getMessage());
    }

    @Test
    void umNumeroMexidoNaGravacao() throws Exception {
        Path arquivo = gravarTudo("", 7);
        List<String> linhas = Files.readAllLines(arquivo);
        linhas.set(1, "Carla;99");
        Files.write(arquivo, linhas);
        var erro = assertThrows(IllegalArgumentException.class, () -> Partida.rever("", arquivo));
        assertEquals(".jogadas, linha 2: a jogada de Carla tem 99 onde o dado vai de 3 a 10", erro.getMessage());
    }

    @Test
    void linhaQueNaoEhJogada() throws Exception {
        Path arquivo = pasta.resolve("torta.jogadas");
        Files.write(arquivo, List.of("# a entrada da mina", "Ana", "Carla;oito"));
        var erro = assertThrows(IllegalArgumentException.class, () -> Partida.rever("", arquivo));
        assertEquals("torta.jogadas, linha 2: a jogada precisa de quem e dos números: Ana", erro.getMessage());
    }
}
