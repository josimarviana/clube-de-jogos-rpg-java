package arquivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import rpg.Caderno;
import rpg.Partida;

/** O combinado que todo caderno cumpre, e a escolha de um deles. */
class CadernosTest {
    static final Path PASTA = Path.of("campanha");

    static Stream<Caderno> todos() { return Stream.of(new CadernoEmPasta(PASTA), new CadernoNoPacote()); }

    // ---- o contrato, igual para os dois
    @ParameterizedTest
    @MethodSource("todos")
    void aPaginaVemInteiraENaOrdem(Caderno caderno) {
        List<String> linhas = caderno.exigir("sala-14", "arraial.txt");
        assertEquals("igreja;ouro", linhas.get(2));
        assertEquals("sobrado;óleo", linhas.get(5));   // com o acento
        assertEquals(8, linhas.size());
    }

    @ParameterizedTest
    @MethodSource("todos")
    void aEntradaDaMinaESemNome(Caderno caderno) { assertTrue(caderno.exigir("", "campanha.txt").contains("> Desçam a mina.")); }

    @ParameterizedTest
    @MethodSource("todos")
    void aPaginaQueNaoExisteENada(Caderno caderno) {
        assertEquals(Optional.empty(), caderno.pagina("sala-9", "mapa.txt"));   // a nona só tem o mapa antigo
        assertEquals(Optional.empty(), caderno.pagina("sala-99", "mapa.txt"));
        assertEquals(Optional.empty(), caderno.pagina("", "sala-9"));           // uma sala não é uma página
    }

    @Test
    void oPacoteTemAsMesmasPaginasDaPasta() throws Exception {
        Caderno pasta = new CadernoEmPasta(PASTA), pacote = new CadernoNoPacote();
        int quantas = 0;
        try (Stream<Path> arquivos = Files.walk(PASTA)) {
            for (Path arquivo : arquivos.filter(Files::isRegularFile).toList()) {
                String sala = arquivo.getParent().equals(PASTA) ? "" : arquivo.getParent().getFileName().toString();
                String nome = arquivo.getFileName().toString();
                assertEquals(pasta.pagina(sala, nome), pacote.pagina(sala, nome), arquivo.toString());
                quantas++;
            }
        }
        assertTrue(quantas > 30, quantas + " páginas");
    }

    @Test
    void aMesmaBatalhaNosDoisCadernos() {
        List<List<String>> diarios = todos().map(caderno -> {
            Partida partida = Partida.abrir(caderno, "sala-14", 14);
            while (!partida.acabou()) partida.rodada();
            return partida.diario();
        }).toList();
        assertEquals(diarios.get(0), diarios.get(1));
    }

    // ---- quem escolhe
    @Test
    void comAPastaValeAPasta(@TempDir Path lugar) {
        assertInstanceOf(CadernoEmPasta.class, Cadernos.daqui());   // os testes rodam na pasta do projeto
        assertInstanceOf(CadernoEmPasta.class, Cadernos.de(lugar));
    }

    @Test
    void semAPastaValeOPacote(@TempDir Path lugar) { assertInstanceOf(CadernoNoPacote.class, Cadernos.de(lugar.resolve("campanha"))); }

    // ---- caso inválido
    @Test
    void arquivoQueNaoETextoDizQual(@TempDir Path lugar) throws Exception {
        Files.write(lugar.resolve("mapa.txt"), new byte[] {(byte) 0xff, (byte) 0xfe, 0});
        var erro = assertThrows(java.io.UncheckedIOException.class, () -> new CadernoEmPasta(lugar).pagina("", "mapa.txt"));
        assertTrue(erro.getMessage().endsWith("mapa.txt"), erro.getMessage());
    }
}
