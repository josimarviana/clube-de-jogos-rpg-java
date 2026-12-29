package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Aula 11: uma pessoa e um grupo respondem às mesmas perguntas. */
class ParteTest {
    static final Parte L1 = new Um(0, "L1"), L2 = new Um(1, "L2"), Q1 = new Um(2, "Q1"),
            B1 = new Um(3, "B1"), R1 = new Um(4, "R1"), T1 = new Um(5, "T1");

    /** Três andares, e o T1 solto no de cima. */
    static final Parte ESQUADRAO = new Grupo("Esquadrão", List.of(
            new Grupo("Batedores", List.of(L1, L2)),
            new Grupo("Guarda", List.of(new Grupo("Escoras", List.of(Q1, B1)), R1)),
            T1));

    static List<Integer> pessoas(Parte parte) {
        List<Integer> quem = new ArrayList<>();
        parte.cada(quem::add);
        return quem;
    }

    // ---- casos normais
    @Test
    void passaPorTodosNaOrdemDaPagina() { assertEquals(List.of(0, 1, 2, 3, 4, 5), pessoas(ESQUADRAO)); }

    @Test
    void aSomaNaoDependeDoAndar() {
        assertEquals(6, ESQUADRAO.soma(i -> 1));
        assertEquals(0 + 1 + 2 + 3 + 4 + 5, ESQUADRAO.soma(i -> i));
    }

    @Test
    void cadaAndarGanhaDoisEspacos() {
        assertEquals(List.of("Esquadrão", "  Batedores", "    L1", "    L2", "  Guarda", "    Escoras",
                "      Q1", "      B1", "    R1", "  T1"), ESQUADRAO.linhas(Parte::nome));
    }

    @Test
    void achaPeloNomeEmQualquerAndar() {
        for (String nome : List.of("Esquadrão", "Batedores", "L2", "Guarda", "Escoras", "B1", "R1", "T1")) {
            assertEquals(nome, ESQUADRAO.achar(nome).nome());
        }
        assertNull(ESQUADRAO.achar("C1"));
    }

    // ---- casos de limite
    @Test
    void umaPessoaRespondeComoUmGrupoDeUm() {
        Parte grupo = new Grupo("só ele", List.of(R1));
        assertEquals(R1.soma(i -> 7), grupo.soma(i -> 7));
        assertEquals(pessoas(R1), pessoas(grupo));
        assertTrue(R1.tem(4) && grupo.tem(4));
        assertFalse(R1.tem(5) || grupo.tem(5));
    }

    @Test
    void trocaLaNoFundoENaoMexeNaAntiga() {
        Parte pedacos = new Grupo("pedaços de B1", List.of(new Um(6, "B1a"), new Um(7, "B1b")));
        Parte nova = ESQUADRAO.trocar(3, pedacos);
        assertEquals(List.of(0, 1, 2, 6, 7, 4, 5), pessoas(nova));
        assertEquals(List.of(0, 1, 2, 3, 4, 5), pessoas(ESQUADRAO));
    }

    @Test
    void trocarQuemNaoEstaDevolveAMesmaArvore() { assertSame(ESQUADRAO, ESQUADRAO.trocar(9, L1)); }

    @Test
    void trocarDentroDaVoltaNaoAtrapalhaAVolta() {
        Parte[] atual = {ESQUADRAO};
        List<Integer> quem = new ArrayList<>();
        ESQUADRAO.cada(i -> {
            quem.add(i);
            atual[0] = atual[0].trocar(i, new Grupo("pedaços", List.of(new Um(i + 10, "a"), new Um(i + 20, "b"))));
        });
        assertEquals(List.of(0, 1, 2, 3, 4, 5), quem);
        assertEquals(12, atual[0].soma(i -> 1));
    }

    @Test
    void milAndaresContinuamSendoUmaPessoa() {
        Parte alta = L1;
        for (int k = 0; k < 1000; k++) alta = new Grupo("andar " + k, List.of(alta));
        assertEquals(1, alta.soma(i -> 1));
    }

    // ---- casos inválidos
    @Test
    void grupoVazioNaoNasce() {
        var erro = assertThrows(IllegalArgumentException.class, () -> new Grupo("Ninguém", List.of()));
        assertEquals("grupo vazio: Ninguém", erro.getMessage());
    }

    @Test
    void quemGuardaAListaNaoMudaOGrupo() {
        List<Parte> partes = new ArrayList<>(List.of(L1));
        Parte grupo = new Grupo("G", partes);
        partes.add(L2);
        assertEquals(1, grupo.soma(i -> 1));
    }
}
