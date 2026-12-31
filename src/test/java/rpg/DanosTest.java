package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** A tabela da página 15: do que é feito o golpe, do que é feito o alvo. */
class DanosTest {
    static final List<String> INTEIRA = List.of(
            "golpe;comum;osso;pedra;ferro;fogo;gelo",
            "comum;normal;nada;metade;normal;normal;normal",
            "magia;normal;normal;normal;metade;normal;normal",
            "fogo;normal;nada;metade;dobro;normal;dobro",
            "gelo;normal;nada;dobro;normal;metade;normal",
            "pedra;normal;nada;metade;normal;dobro;metade");

    /** As linhas inteiras, com uma delas trocada. */
    static List<String> com(int n, String linha) {
        List<String> linhas = new ArrayList<>(INTEIRA);
        linhas.set(n, linha);
        return linhas;
    }

    static String defeito(List<String> linhas) {
        return assertThrows(IllegalArgumentException.class, () -> Danos.ler(linhas)).getMessage();
    }

    // ---- casos normais
    @ParameterizedTest
    @CsvSource({
        "COMUM, NORMAL, NADA, METADE, NORMAL, NORMAL, NORMAL",
        "MAGIA, NORMAL, NORMAL, NORMAL, METADE, NORMAL, NORMAL",
        "FOGO, NORMAL, NADA, METADE, DOBRO, NORMAL, DOBRO",
        "GELO, NORMAL, NADA, DOBRO, NORMAL, METADE, NORMAL",
        "PEDRA, NORMAL, NADA, METADE, NORMAL, DOBRO, METADE"})
    void asTrintaCasasDaPaginaQuinze(Elemento golpe, Efeito comum, Efeito osso, Efeito pedra, Efeito ferro, Efeito fogo, Efeito gelo) {
        List<Efeito> esperados = List.of(comum, osso, pedra, ferro, fogo, gelo);
        for (Materia alvo : Materia.values()) {
            assertSame(esperados.get(alvo.ordinal()), Danos.DA_CAMPANHA.de(golpe, alvo), golpe + " em " + alvo);
        }
    }

    @ParameterizedTest
    @CsvSource({"NADA, 0", "METADE, 4", "NORMAL, 9", "DOBRO, 18"})
    void oEfeitoFazAConta(Efeito efeito, int esperado) { assertEquals(esperado, efeito.em(9)); }

    @ParameterizedTest
    @CsvSource({"labareda, FOGO", "geada, GELO", "granito, PEDRA", "bigorna, FERRO", "tatu, OSSO", "goblin, COMUM",
        "guerreiro, COMUM", "fidalga, COMUM"})
    void cadaTipoTemASuaMateria(String tipo, Materia materia) { assertSame(materia, Tipos.de(tipo).materia()); }

    // ---- casos de limite
    @ParameterizedTest
    @EnumSource(Efeito.class)
    void golpeQueNaoSaiuNaoFere(Efeito efeito) { assertEquals(0, efeito.em(0)); }

    @Test
    void aRaivaEntraAntesDaTabela() {
        assertEquals(12, Regras.dano(new Golpe("laço de gelo", 4, Elemento.GELO), true, Tipos.de("granito")));
        assertEquals(3, Regras.dano(new Golpe("laço de gelo", 4, Elemento.GELO), true, Tipos.de("labareda")));
    }

    @Test
    void aOrdemDasColunasEDasLinhasNaoImporta() {
        Danos danos = Danos.ler(List.of("golpe;gelo;fogo;ferro;pedra;osso;comum", "", "# de trás para a frente",
                "pedra;metade;dobro;normal;metade;nada;normal", "gelo;normal;metade;normal;dobro;nada;normal",
                "fogo;dobro;normal;dobro;metade;nada;normal", "magia;normal;normal;metade;normal;normal;normal",
                "comum;normal;normal;normal;metade;nada;normal"));
        for (Elemento golpe : Elemento.values()) {
            for (Materia alvo : Materia.values()) assertSame(Danos.DA_CAMPANHA.de(golpe, alvo), danos.de(golpe, alvo));
        }
    }

    @Test
    void oArquivoDaCampanhaEAPagina() throws Exception {
        List<String> semComentario = Files.readAllLines(Path.of("campanha", "danos.txt")).stream()
                .filter(l -> !l.startsWith("#")).toList();
        assertEquals(INTEIRA, semComentario);
    }

    // ---- casos inválidos: a tabela com defeito para antes da batalha, e diz onde
    @Test
    void palavraDesconhecidaDizALinha() {
        assertEquals("danos.txt, linha 4: não conheço a palavra \"dobrro\"", defeito(com(3, "fogo;normal;nada;metade;dobrro;normal;dobro")));
        assertEquals("danos.txt, linha 5: não conheço a palavra \"vento\"", defeito(com(4, "vento;normal;nada;dobro;normal;metade;normal")));
        assertEquals("danos.txt, linha 1: não conheço a palavra \"lama\"", defeito(com(0, "golpe;comum;osso;pedra;ferro;fogo;lama")));
    }

    @Test
    void casaQueFaltaNaoPassa() {
        assertEquals("danos.txt, linha 3: esperava 7 colunas, vieram 6", defeito(com(2, "magia;normal;normal;normal;metade;normal")));
        assertEquals("danos.txt, linha 3: não conheço a palavra \"\"", defeito(com(2, "magia;normal;normal;normal;metade;normal;")));
        assertEquals("danos.txt, linha 1: falta a matéria gelo", defeito(com(0, "golpe;comum;osso;pedra;ferro;fogo")));
        assertEquals("danos.txt: falta o golpe pedra", defeito(INTEIRA.subList(0, 5)));
        assertTrue(defeito(List.of()).contains("falta o golpe comum"));
    }

    @Test
    void casaQueSobraNaoPassa() {
        assertEquals("danos.txt, linha 3: esperava 7 colunas, vieram 8", defeito(com(2, INTEIRA.get(2) + ";normal")));
    }

    @Test
    void repetirNaoPassa() {
        assertEquals("danos.txt, linha 6: golpe repetido: gelo", defeito(com(5, INTEIRA.get(4))));
        assertEquals("danos.txt, linha 1: matéria repetida: fogo", defeito(com(0, "golpe;comum;osso;pedra;ferro;fogo;fogo")));
    }
}
