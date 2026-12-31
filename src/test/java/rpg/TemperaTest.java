package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** A têmpera muda do que o golpe é feito, em qualquer arma. */
class TemperaTest {
    static int daVaqueira(String itens, String alvo) {
        Golpe golpe = Itens.vestir(Mesas.TIPOS.de("vaqueira"), itens).golpe(new DadoCombinado(5), 1);
        return Regras.dano(Mesas.DANOS, golpe, false, Mesas.TIPOS.de(alvo));
    }

    // ---- casos normais
    @Test
    void mudaONomeEOElementoEDeixaAForca() {
        Tipo vaqueira = Itens.vestir(Mesas.TIPOS.de("vaqueira"), "gelo");
        assertEquals(new Golpe("laço de gelo", 5, Elemento.GELO), vaqueira.golpe(new DadoCombinado(5), 3));
        Tipo ferreira = Itens.vestir(Mesas.TIPOS.de("ferreira"), "pedra");
        assertEquals(new Golpe("martelo de pedra", 8, Elemento.PEDRA), ferreira.golpe(new DadoCombinado(8), 1));
    }

    /** O teste que faltava ao Bruno: não olha a arma, só a têmpera. */
    @ParameterizedTest
    @ValueSource(strings = {"guerreiro", "maga", "vaqueira", "tropeiro", "ferreira", "faiscadora", "raizeira"})
    void aTemperaValeEmQualquerArma(String quem) {
        Dado alto = (menor, maior) -> maior;
        int forca = Mesas.TIPOS.de(quem).golpe(alto, 1).dano();
        Golpe gelo = Itens.vestir(Mesas.TIPOS.de(quem), "gelo").golpe(alto, 1);
        Golpe pedra = Itens.vestir(Mesas.TIPOS.de(quem), "pedra").golpe(alto, 1);
        assertEquals(forca * 2, Regras.dano(Mesas.DANOS, gelo, false, Mesas.TIPOS.de("granito")));
        assertEquals(forca / 2, Regras.dano(Mesas.DANOS, gelo, false, Mesas.TIPOS.de("labareda")));
        assertEquals(forca * 2, Regras.dano(Mesas.DANOS, pedra, false, Mesas.TIPOS.de("labareda")));
        assertEquals(forca / 2, Regras.dano(Mesas.DANOS, pedra, false, Mesas.TIPOS.de("geada")));
    }

    @Test
    void oOleoAcesoTambemEFogo() {
        Jogo jogo = RegrasTest.mesa("########", "#......#", "########");
        jogo.adicionar("raizeira", "Raizeira", 1, 1);
        jogo.adicionar("geada", "G1", 3, 1);
        jogo.adicionar("labareda", "L1", 5, 1);
        jogo.formarGrupo("os dois", "G1, L1");
        jogo.item.set(0, "óleo");
        assertTrue(jogo.jogaOleo(0, 1, new DadoCombinado(6)));
        assertEquals(18 - 12, jogo.vida.get(1));
        assertEquals(18 - 6, jogo.vida.get(2));
    }

    // ---- casos de limite
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"gelo, bênção | 20", "bênção, gelo | 20", "anel, gelo | 10"})
    void aOrdemComABencaoNaoMudaOElemento(String itens, int dano) { assertEquals(dano, daVaqueira(itens, "granito")); }

    @Test
    void golpeQueNaoSaiuContinuaNaoSaindo() {
        assertSame(Golpe.NENHUM, Itens.vestir(Mesas.TIPOS.de("ferreira"), "gelo").golpe(new DadoCombinado(), 2));
    }

    @Test
    void quemTemAArmaTemperadaNaoTemMaoLivre() {
        Jogo jogo = RegrasTest.mesa("######", "#.o..#", "######");
        jogo.adicionar("raizeira", "Raizeira", 1, 1);
        jogo.adicionar("goblin", "G1", 4, 1);
        assertTrue(jogo.maoLivre(0));
        jogo.vestir(0, "pedra");
        assertFalse(jogo.maoLivre(0));
        jogo.andar(0, 1);
        assertEquals("", jogo.item.get(0));
        assertEquals('o', jogo.chao.em(2, 1));
    }

    @Test
    void aAguaApagaOFogoENaoTiraATempera() {
        Jogo jogo = RegrasTest.mesa("######", "#~~..#", "######");
        jogo.adicionar("guerreiro", "Ana", 2, 1);
        jogo.adicionar("granito", "P1", 3, 1);
        jogo.vestir(0, "gelo");
        jogo.atacar(0, 1, new DadoCombinado(5));
        assertEquals(28 - 10, jogo.vida.get(1));
        assertTrue(jogo.tipoDe(0).leva(Equipado::naArma));
        Jogo outro = RegrasTest.mesa("######", "#~~..#", "######");
        outro.adicionar("guerreiro", "Ana", 2, 1);
        outro.adicionar("geada", "G1", 3, 1);
        outro.vestir(0, "fogo");
        outro.atacar(0, 1, new DadoCombinado(4));
        assertEquals(18 - 12, outro.vida.get(1));
        assertFalse(outro.tipoDe(0).leva(Equipado::naArma));
    }

    @Test
    void aCorrentezaAjudaENaoLavaATempera() {
        Jogo jogo = RegrasTest.mesa("######", "#~...#", "######");
        jogo.adicionar("faiscadora", "Faiscadora", 1, 1);
        jogo.adicionar("granito", "P1", 2, 1);
        int seca = jogo.golpeDaVez(0, 1, (menor, maior) -> maior).dano();
        jogo.vestir(0, "gelo");
        Golpe golpe = jogo.golpeDaVez(0, 1, (menor, maior) -> maior);
        assertEquals(Elemento.GELO, golpe.elemento());
        assertEquals(seca, golpe.dano());
        assertTrue(seca > jogo.tipoDe(0).golpe((menor, maior) -> maior, 1).dano());
    }

    /** O fogo do braseiro não pega na arma de quem não sabe usá-lo: o golpe continua comum. */
    @Test
    void fogoEmQuemNaoSabeUsarNaoEElemento() { assertEquals(5, daVaqueira("fogo", "geada")); }

    @Test
    void oOuroSaiEATemperaFica() {
        Tipo vaqueira = Itens.vestir(Mesas.TIPOS.de("vaqueira"), "gelo, anel").sem(Equipado::deOuro);
        assertEquals(Elemento.GELO, vaqueira.golpe(new DadoCombinado(5), 1).elemento());
        Tipo outra = Itens.vestir(Mesas.TIPOS.de("vaqueira"), "anel, pedra").sem(Equipado::deOuro);
        assertEquals(new Golpe("laço de pedra", 5, Elemento.PEDRA), outra.golpe(new DadoCombinado(5), 1));
    }

    // ---- casos inválidos
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"gelo, pedra | pedra", "fogo, gelo | gelo", "pedra, anel, fogo | fogo"})
    void naArmaSoCabeUm(String itens, String recusado) {
        String erro = assertThrows(IllegalArgumentException.class, () -> Itens.vestir(Mesas.TIPOS.de("guerreiro"), itens)).getMessage();
        assertEquals("a arma já tem outro: " + recusado, erro);
    }

    @Test
    void aMesmaTemperaDuasVezesNaoPassa() {
        String erro = assertThrows(IllegalArgumentException.class, () -> Itens.vestir(Mesas.TIPOS.de("guerreiro"), "gelo, gelo")).getMessage();
        assertEquals("item repetido: gelo", erro);
    }
}
