package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** O roteiro da vez: a ordem é uma só, e cada um preenche a sua parte. */
class RoteiroTest {
    /** Anota em que ordem as partes são chamadas, e em que casa a pessoa estava. */
    static class VezQueAnota extends VezNaMesa {
        final List<String> chamadas = new ArrayList<>();
        final boolean cuida;
        final boolean ficaOndeEsta;

        VezQueAnota(Jogo mesa, boolean cuida, boolean ficaOndeEsta) {
            super(mesa, 0, mesa::jogarDado);
            this.cuida = cuida;
            this.ficaOndeEsta = ficaOndeEsta;
        }

        @Override boolean cuidar() { return anotar("cuidar", cuida); }

        @Override boolean antesDeAndar(Plano plano) { return anotar("antes de andar", ficaOndeEsta); }

        @Override void fazer(Plano plano) { anotar("fazer", true); }

        private boolean anotar(String parte, boolean resposta) {
            chamadas.add(parte + " na coluna " + mesa.x.get(quem));
            return resposta;
        }
    }

    static Jogo doisNaMesa() {
        Jogo jogo = RegrasTest.mesa("##########", "#........#", "##########");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 8, 1);
        return jogo;
    }

    static List<String> joga(boolean cuida, boolean ficaOndeEsta) {
        VezQueAnota vez = new VezQueAnota(doisNaMesa(), cuida, ficaOndeEsta);
        vez.agir();
        return vez.chamadas;
    }

    @Test
    void aOrdemEhCuidarPrepararAndarEFazer() {
        assertEquals(List.of("cuidar na coluna 1", "antes de andar na coluna 1", "fazer na coluna 3"), joga(false, false));
    }

    @Test
    void quemCuidaGastaAVez() { assertEquals(List.of("cuidar na coluna 1"), joga(true, false)); }

    @Test
    void quemAgeAntesDeAndarNaoAnda() {
        assertEquals(List.of("cuidar na coluna 1", "antes de andar na coluna 1"), joga(false, true));
    }

    @Test
    void semAdversarioARodadaPara() {
        Jogo jogo = doisNaMesa();
        jogo.vida.set(1, 0);
        VezQueAnota vez = new VezQueAnota(jogo, false, false);
        vez.agir();
        assertEquals(List.of("cuidar na coluna 1"), vez.chamadas);
        assertTrue(vez.parou());
    }

    /** Sem o final, uma vez podia trocar a ordem inteira, e o compilador não diria nada. */
    @Test
    void ninguemReescreveORoteiro() throws Exception {
        assertTrue(Modifier.isFinal(VezNaMesa.class.getMethod("agir").getModifiers()));
    }

    @Test
    void cadaUmTemASuaVezEUmNivelSo() {
        Jogo jogo = doisNaMesa();
        jogo.adicionar("fidalga", "Mariana", 2, 1);
        List<Class<?>> vezes = List.of(VezDeHeroi.class, VezDeGuardiao.class, VezDaFidalga.class);
        for (int i = 0; i < 3; i++) {
            assertSame(vezes.get(i), VezNaMesa.de(jogo, i).getClass(), jogo.nome.get(i));
            assertSame(VezNaMesa.class, vezes.get(i).getSuperclass());
        }
    }

    @Test
    void oGuardiaoComPocaoBebeEOOleoEhDosHerois() {
        Jogo jogo = doisNaMesa();
        jogo.item.set(1, "poção");
        jogo.vida.set(1, 1);
        VezNaMesa.de(jogo, 1).agir();
        assertEquals("", jogo.item.get(1));   // a cópia do Bruno tinha perdido isto
        assertEquals(9, jogo.vida.get(1));
        jogo.item.set(1, "óleo");
        jogo.x.set(1, 3);
        VezNaMesa.de(jogo, 1).agir();
        assertEquals("óleo", jogo.item.get(1));
    }

    // ---- a Mariana

    @Test
    void ninguemAtacaAMariana() {
        Jogo jogo = RegrasTest.mesa("##########", "#........#", "##########");
        jogo.adicionar("fidalga", "Mariana", 4, 1);
        jogo.adicionar("goblin", "G1", 5, 1);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        assertEquals(List.of(2), jogo.adversarios(1));   // o goblin está do lado dela e só vê a Ana
        assertEquals(List.of(1), jogo.adversarios(0));
    }

    @Test
    void aBatalhaNaoEsperaPorElaNemVenceComEla() {
        Jogo jogo = doisNaMesa();
        jogo.adicionar("fidalga", "Mariana", 2, 1);
        assertFalse(jogo.acabou());
        jogo.vida.set(0, 0);
        assertTrue(jogo.acabou());
        assertFalse(jogo.venceram());
        jogo.vida.set(0, 1);
        jogo.vida.set(1, 0);
        assertTrue(jogo.venceram());
    }

    @Test
    void elaPassaPelaPocaoEDeixaParaOsHerois() {
        Jogo jogo = RegrasTest.mesa("##########", "#.pf.....#", "##########");
        jogo.adicionar("fidalga", "Mariana", 1, 1);
        jogo.adicionar("goblin", "G1", 8, 1);
        for (int k = 0; k < 3; k++) VezNaMesa.de(jogo, 0).agir();
        assertTrue(jogo.casa(0).x() > 3);
        assertEquals("#.pf.....#", jogo.chao.linhas().get(1));
    }

    @Test
    void comUmItemPorCimaElaContinuaSemBrigar() {
        Jogo jogo = doisNaMesa();
        jogo.adicionar("fidalga", "Mariana", 2, 1);
        jogo.vestir(2, "bênção");
        assertSame(VezDaFidalga.class, VezNaMesa.de(jogo, 2).getClass());
    }
}
