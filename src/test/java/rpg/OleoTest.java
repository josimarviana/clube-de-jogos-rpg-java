package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Aula 11: o óleo aceso corre o esquadrão inteiro, em qualquer andar. */
class OleoTest {

    /** A Ana com a jarra, a três casas do L1. */
    static Jogo comOleo(int numero) {
        Jogo jogo = Mesas.nova(new DadoCombinado(numero));
        jogo.adicionar("guerreiro", "Ana", 2, 1);
        jogo.adicionar("maga", "Carla", 1, 2);
        jogo.adicionar("lasca", "L1", 5, 1);
        jogo.adicionar("lasca", "L2", 6, 1);
        jogo.adicionar("barro", "B1", 9, 3);
        jogo.adicionar("cascalho", "C1", 4, 2);
        jogo.formarGrupo("Batedores", "L1, L2");
        jogo.formarGrupo("Esquadrão", "Batedores, B1");
        jogo.item.set(0, "óleo");
        return jogo;
    }

    static String joga(Jogo jogo, int alvo) { return JogoTest.capturar(() -> jogo.jogaOleo(0, alvo)); }

    // ---- casos normais
    @Test
    void queimaTodoOEsquadraoEQuemEstaDeForaNao() {
        Jogo jogo = comOleo(4);
        assertEquals("""
                Ana (guerreiro) joga o óleo aceso, e o fogo corre: Esquadrão
                o fogo queima L1: 4 de dano, vida 1
                o fogo queima L2: 4 de dano, vida 1
                o fogo queima B1: 4 de dano, vida 10
                """, joga(jogo, 2));
        assertEquals(8, jogo.vida.get(5));
        assertEquals("", jogo.item.get(0));
    }

    @Test
    void quemAndaSozinhoQueimaSozinho() {
        Jogo jogo = comOleo(4);
        joga(jogo, 5);
        assertEquals(4, jogo.vida.get(5));
        assertEquals(5, jogo.vida.get(2));
    }

    @Test
    void cadaUmSenteDoSeuJeito() {
        Jogo jogo = Mesas.nova(new DadoCombinado(6));
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("quartzo", "Q1", 3, 1);
        jogo.adicionar("esqueleto", "E1", 4, 1);
        jogo.adicionar("ferro", "F1", 5, 1);
        jogo.formarGrupo("Guarda", "Q1, E1, F1");
        jogo.item.set(0, "óleo");
        String log = joga(jogo, 1);
        assertTrue(log.contains("queima Q1: 3 de dano"), log);
        assertTrue(log.contains("o fogo não pega em E1"), log);
        assertTrue(log.contains("queima F1: 12 de dano"), log);
    }

    // ---- casos de limite
    @Test
    void osPedacosDoBarroNascemDepoisDoFogo() {
        Jogo jogo = comOleo(8);
        jogo.vida.set(4, 5);
        String log = joga(jogo, 2);
        assertTrue(log.endsWith("B1 caiu!\nB1 se divide em dois\n"), log);
        assertEquals(5, jogo.vida.get(6));
        assertEquals(5, jogo.vida.get(7));
    }

    @Test
    void quemJaCaiuNaoQueimaDeNovo() {
        Jogo jogo = comOleo(4);
        jogo.vida.set(3, 0);
        assertFalse(joga(jogo, 2).contains("L2"));
    }

    @Test
    void deLongeAJarraFicaNaMao() {
        Jogo jogo = comOleo(4);
        jogo.x.set(0, 1);
        assertFalse(jogo.jogaOleo(0, 2));
        assertEquals("óleo", jogo.item.get(0));
    }

    @Test
    void semJarraNaoHaFogo() {
        Jogo jogo = comOleo(4);
        jogo.item.set(0, "");
        assertFalse(jogo.jogaOleo(0, 2));
    }

    @Test
    void quemJogaOOleoGastaAVez() {
        Jogo jogo = Mesas.nova(new DadoCombinado(4, 1));   // o fogo, e a resposta de quem ficou
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("cascalho", "C1", 3, 1);
        jogo.item.set(0, "óleo");
        String log = RegrasTest.turno(jogo);
        assertTrue(log.contains("queima C1: 4 de dano, vida 4"), log);
        assertEquals(1, jogo.x.get(0));
    }

    // ---- a jarra no chão
    @Test
    void aJarraOcupaAMao() {
        Jogo jogo = RegrasTest.mesa("######", "#.op.#", "######");
        jogo.adicionar("guerreiro", "Ana", 2, 1);
        JogoTest.capturar(() -> jogo.pisar(0));
        assertEquals("óleo", jogo.item.get(0));
        assertEquals('.', jogo.chao.em(2, 1));
        jogo.x.set(0, 3);
        JogoTest.capturar(() -> jogo.pisar(0));
        assertEquals('p', jogo.chao.em(3, 1));
    }

    @Test
    void quemTemAPocaoNaoLevaAJarra() {
        Jogo jogo = RegrasTest.mesa("######", "#.o..#", "######");
        jogo.adicionar("tropeiro", "Tropeiro", 2, 1);
        JogoTest.capturar(() -> jogo.pisar(0));
        assertEquals("poção", jogo.item.get(0));
        assertEquals('o', jogo.chao.em(2, 1));
    }

    @Test
    void guardiaoNaoPegaAJarra() {
        Jogo jogo = RegrasTest.mesa("######", "#.o..#", "######");
        jogo.adicionar("lasca", "L1", 2, 1);
        JogoTest.capturar(() -> jogo.pisar(0));
        assertEquals('o', jogo.chao.em(2, 1));
    }
}
