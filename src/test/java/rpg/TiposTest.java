package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** A fábrica: da linha do arquivo para o guardião. */
class TiposTest {

    static Tipo um(String linha) {
        String nome = linha.substring(0, linha.indexOf(';'));
        return Tipos.ler(List.of(linha)).get(nome);
    }

    // ---- casos normais
    @Test
    void osNumerosVemDaLinha() {
        Tipo picareta = um("picareta;comum;12;1;ponta;3;6;3");
        assertEquals(12, picareta.vidaCheia());
        assertEquals(new Golpe("ponta", 6, Elemento.COMUM), picareta.golpe(new DadoCombinado(6), 1));
    }

    @Test
    void oMoldeEscolheAClasse() {
        assertInstanceOf(Pedra.class, um("granito;pedra;28;1;punho;4;8;12"));
        assertInstanceOf(Morcego.class, um("vespa;morcego;5;3;ferrão;1;2;0"));
        assertFalse(um("granito;pedra;28;1;punho;4;8;12").voa());
        assertTrue(um("vespa;morcego;5;3;ferrão;1;2;0").voa());
    }

    @Test
    void quarentaDaPaginaCincoDoisDaQuinzeEAFidalga() {
        long quantos = Tipos.TODOS.values().stream().filter(t -> t instanceof Guardiao).count();
        assertEquals(43, quantos);
    }

    // ---- casos de limite
    @Test
    void quemTiraSempreOMesmoNaoJogaODado() {
        Tipo poeira = um("poeira;comum;4;2;sopro;1;1;0");
        assertEquals(new Golpe("sopro", 1, Elemento.COMUM), poeira.golpe(new DadoCombinado(), 1));
    }

    @Test
    void linhaVaziaEComentarioNaoContam() {
        Map<String, Tipo> tipos = Tipos.ler(List.of("# nada", "", "seixo;comum;7;2;pedrada;1;3;1"));
        assertTrue(tipos.containsKey("seixo"));
        assertEquals(Oficios.todos().size() + 1, tipos.size());   // os heróis e o seixo
    }

    @Test
    void aCampanhaDizALinhaDoDefeito(@TempDir Path pasta) throws Exception {
        Path arquivo = Files.writeString(pasta.resolve("campanha.txt"), "# página 5\ngranito;G1;2;1\nganito;G2;3;1\n");
        Jogo jogo = new Jogo(new DadoCombinado());
        var erro = assertThrows(IllegalArgumentException.class, () -> jogo.carregarCampanha(arquivo));
        assertEquals("campanha.txt, linha 3: tipo desconhecido: ganito", erro.getMessage());
    }

    // ---- linhas com defeito: nenhuma entra calada
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            seixo;comum;7;2;pedrada;1;3       | esperava 8 colunas, vieram 7
            seixo;comum;sete;2;pedrada;1;3;1  | não é um número: sete
            seixo;comum;0;2;pedrada;1;3;1     | seixo nasceria com 0 de vida
            seixo;comum;7;-2;pedrada;1;3;1    | número negativo em seixo
            seixo;comum;7;2;pedrada;3;1;1     | seixo tiraria de 3 a 1
            seixo;comun;7;2;pedrada;1;3;1     | molde desconhecido: comun
            maga;comum;7;2;pedrada;1;3;1      | tipo repetido: maga
            """)
    void linhaComDefeitoDizOndeEQual(String linha, String motivo) {
        var erro = assertThrows(IllegalArgumentException.class, () -> Tipos.ler(List.of("# a linha 1", linha)));
        assertEquals("tipos.txt, linha 2: " + motivo, erro.getMessage());
    }
}
