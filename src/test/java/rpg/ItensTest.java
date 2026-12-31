package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Aula 10: fogo, anel e bênção, um por cima do outro. */
class ItensTest {
    static final Tipo ANA = Tipos.de("guerreiro");

    /** Um alvo que só anota o que lhe fizeram. */
    static List<String> aoAcertar(Tipo quem, int dano) {
        List<String> feito = new ArrayList<>();
        quem.aoAcertar(new Alvo() {
            @Override public void envenenar(int rodadas) { feito.add("veneno " + rodadas); }
            @Override public void desequilibrar() { feito.add("tonto"); }
            @Override public void empurrar() { feito.add("empurra"); }
            @Override public void puxar() { feito.add("puxa"); }
        }, dano);
        return feito;
    }

    // ---- casos normais
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "bênção | espada | 10",
        "fogo, bênção | espada de fogo | 14",
        "bênção, fogo | espada de fogo | 12",
        "bênção, anel, fogo | espada de fogo | 12",
        "anel | espada | 5"})
    void aOrdemDaPilhaFazAConta(String itens, String arma, int dano) {
        assertEquals(new Golpe(arma, dano, arma.endsWith("de fogo") ? Elemento.FOGO : Elemento.COMUM), Itens.vestir(ANA, itens).golpe(new DadoCombinado(5), 1));
    }

    @Test
    void oAnelEnvenenaDepoisDoQueAArmaFaz() {
        assertEquals(List.of("empurra", "veneno 3"), aoAcertar(Itens.vestir(ANA, "anel, bênção"), 9));
        assertEquals(List.of("puxa", "veneno 3"), aoAcertar(Itens.vestir(Tipos.de("vaqueira"), "anel"), 3));
    }

    @Test
    void umGuardiaoTambemPodeUsarOAnel() {
        assertEquals(List.of("tonto", "veneno 3"), aoAcertar(Itens.vestir(Tipos.de("pedra"), "anel"), 6));
    }

    /** O elemento não muda: a magia abençoada ainda é magia para o esqueleto. */
    @Test
    void oEsqueletoSenteAMagiaAbencoada() {
        Golpe golpe = Itens.vestir(Tipos.de("maga"), "bênção").golpe(new DadoCombinado(6), 3);
        assertEquals(12, Regras.dano(golpe, false, Tipos.de("esqueleto")));
    }

    @Test
    void aRaizeiraComBencaoAindaCura() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("raizeira", "Raizeira", 1, 1);
        jogo.adicionar("guerreiro", "Ana", 2, 1);
        jogo.vestir(0, "bênção");
        jogo.vida.set(1, 5);
        JogoTest.capturar(() -> assertTrue(jogo.socorre(0)));
        assertEquals(11, jogo.vida.get(1));
    }

    // ---- casos de limite
    @Test
    void oEmpurraoQueDerrubaNaoDeixaVeneno() {
        Jogo jogo = RegrasTest.mesa("#####", "#..^#", "#####");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 2, 1);
        jogo.vestir(0, "anel");
        jogo.vida.set(1, 3);
        String log = JogoTest.capturar(() -> jogo.tipoDe(0).aoAcertar(new AlvoNaMesa(jogo, 0, 1), 9));
        assertEquals("o golpe empurra G1\nG1 pisa na armadilha: 3 de dano, vida 0\nG1 caiu!\n", log);
        assertEquals(0, jogo.veneno.get(1));
    }

    @Test
    void golpeQueNaoSaiContinuaNaoSaindo() {
        assertEquals(Golpe.NENHUM, Itens.vestir(ANA, "fogo, anel, bênção").golpe(new DadoCombinado(), 2));
    }

    @Test
    void vestirNaoMudaOTipoDeMaisNinguem() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("guerreiro", "Bruno", 2, 1);
        jogo.vestir(0, "bênção");
        assertFalse(jogo.tipoDe(1).leva(item -> true));
        assertSame(ANA, Tipos.de("guerreiro"));
    }

    // ---- o que não pode entrar
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "anel de lata | item desconhecido: anel de lata",
        "anel, bênção, anel | item repetido: anel",
        "'' | 'item desconhecido: '"})
    void itemErradoParaAntesDaBatalha(String itens, String motivo) {
        var erro = assertThrows(IllegalArgumentException.class, () -> Itens.vestir(ANA, itens));
        assertEquals(motivo, erro.getMessage());
    }

    @Test
    void aCampanhaDizALinhaDoItemErrado(@TempDir Path pasta) throws Exception {
        Path arquivo = pasta.resolve("campanha.txt");
        Files.writeString(arquivo, "# página 8\nguerreiro;Ana;1;1;anel, bêncao\n");
        var erro = assertThrows(IllegalArgumentException.class, () -> RegrasTest.mesa().carregarCampanha(arquivo));
        assertEquals("campanha.txt, linha 2: item desconhecido: bêncao", erro.getMessage());
    }

    @Test
    void osNomesSaemDeForaParaDentro() {
        assertEquals(List.of("bênção", "anel"), Itens.nomes(Itens.vestir(Tipos.de("guerreiro"), "anel, bênção")));
        assertEquals(List.of(), Itens.nomes(Tipos.de("guerreiro")));
    }
}
