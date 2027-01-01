package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** As regras que a batalha inteira nunca usa, uma por teste. O que elas fazem hoje, certo ou errado. */
class RegrasTest {

    static Jogo mesa(String... mapa) {
        Jogo jogo = Mesas.nova(new Sorteio(new Random(7)));
        jogo.chao = new ChaoDeTexto(List.of(mapa));
        return jogo;
    }

    static String turno(Jogo jogo) { return JogoTest.capturar(jogo::turno); }

    // ---- casos normais
    @Test
    void quemPassaPelaPocaoGuarda() {
        Jogo jogo = mesa("#######", "#.p...#", "#######");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 5, 1);
        assertTrue(turno(jogo).startsWith("Ana pega uma poção\n"));
        assertEquals("poção", jogo.item.get(0));
        assertEquals("#.....#", jogo.chao.linhas().get(1));
    }

    @Test
    void aEspadaDeFogoTiraDoisAMais() {
        Jogo jogo = mesa("######", "#.f..#", "######");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 4, 1);
        String log = turno(jogo);
        assertTrue(log.contains("Ana (guerreiro) acerta G1 com espada de fogo: 10 de dano"), log);   // sem fogo, 8
    }

    @Test
    void aArmadilhaTiraTresESome() {
        Jogo jogo = mesa("#######", "#.^...#", "#######");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 5, 1);
        assertTrue(turno(jogo).startsWith("Ana pisa na armadilha: 3 de dano, vida 27\n"));
        assertEquals("#.....#", jogo.chao.linhas().get(1));
    }

    /** Achado na aula 26, ao plantar o mesmo defeito no protótipo e aqui: nenhum teste olhava para isto. */
    @Test
    void aAguaCansaQuemAndaENaoQuemVoa() {
        Jogo jogo = mesa("##########", "#~~~~~~~.#", "#~~~~~~~.#", "##########");
        jogo.adicionar("guerreiro", "Ana", 8, 1);
        jogo.adicionar("morcego", "M1", 1, 1);
        jogo.adicionar("goblin", "G1", 1, 2);
        turno(jogo);
        assertEquals(7, jogo.x.get(0));   // eram dois passos, e a água comeu o segundo
        assertEquals(4, jogo.x.get(1));   // três passos inteiros
        assertEquals(2, jogo.x.get(2));
    }

    // ---- casos de limite
    @Test
    void umTercoExatoDaVidaAindaNaoEhMalFerido() {
        Jogo jogo = mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.vida.set(0, 10);
        assertFalse(jogo.malFerido(0));
        jogo.vida.set(0, 9);
        assertTrue(jogo.malFerido(0));
    }

    @Test
    void aPocaoEsperaAVidaCairDeUmTerco() {
        Jogo jogo = mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 9, 9);
        jogo.item.set(0, "poção");
        jogo.vida.set(0, 10);
        assertFalse(turno(jogo).contains("bebe"));
        jogo.vida.set(0, 9);
        assertTrue(turno(jogo).contains("Ana bebe a poção: vida 17"));
    }

    @Test
    void oMorcegoVoaPorCimaDaArmadilha() {
        Jogo jogo = mesa("#######", "#...^.#", "#######");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("morcego", "M1", 5, 1);
        jogo.atordoar(0);   // a Ana perde a vez, e o morcego vem
        turno(jogo);
        assertEquals(6, jogo.vida.get(1));
        assertEquals("#...^.#", jogo.chao.linhas().get(1));
    }

    // ---- as contas da campanha, sem mesa e sem dado (aula 4)
    @Test
    void aRaivaSomaAntesDeAPedraDividir() {
        Golpe golpe = new Golpe("espada", 5, Elemento.COMUM);
        assertEquals(2, Regras.dano(Mesas.DANOS, golpe, false, Mesas.TIPOS.de("pedra")));
        assertEquals(3, Regras.dano(Mesas.DANOS, golpe, true, Mesas.TIPOS.de("pedra")));
    }

    @Test
    void quemNaoAcertouNaoGanhaRaiva() {
        assertEquals(0, Regras.dano(Mesas.DANOS, new Golpe("", 0, Elemento.COMUM), true, Mesas.TIPOS.de("goblin")));
    }

    @Test
    void oEsqueletoSoSenteAMagia() {
        assertEquals(0, Regras.dano(Mesas.DANOS, new Golpe("espada", 9, Elemento.COMUM), true, Mesas.TIPOS.de("esqueleto")));
        assertEquals(9, Regras.dano(Mesas.DANOS, new Golpe("magia", 9, Elemento.MAGIA), false, Mesas.TIPOS.de("esqueleto")));
    }

    // ---- casos estranhos: o que o jogo faz hoje, mesmo que pareça errado
    /** Até a aula 13, quem caía pelo veneno ainda atacava. Desde a 14, quem cai fica Caido, e não joga mais. */
    @Test
    void quemCaiPeloVenenoNaoAtacaMais() {
        Jogo jogo = mesa();
        jogo.adicionar("goblin", "G1", 1, 1);
        jogo.adicionar("guerreiro", "Ana", 2, 1);
        jogo.vida.set(0, 1);
        jogo.veneno.set(0, 1);
        String log = turno(jogo);
        assertTrue(log.contains("G1 caiu!"), log);
        assertFalse(log.contains("G1 (goblin) acerta Ana"), log);
        assertEquals(new Caido(), jogo.estado.get(0));
    }

    @Test
    void osBarrinhosNascemNaMesmaCasaEJaJogam() {
        Jogo jogo = mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("barro", "B1", 2, 1);
        jogo.vida.set(1, 1);
        String log = turno(jogo);
        assertEquals(jogo.x.get(2), jogo.x.get(3));
        assertTrue(log.contains("B1a (barrinho) acerta Ana") && log.contains("B1b (barrinho) acerta Ana"), log);
    }

    /** Entrou na aula 3: uma refatoração apressada mudava isto, e nenhum teste via. */
    @Test
    void semAdversarioARodadaParaNaHora() {
        Jogo jogo = mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("maga", "Carla", 1, 2);
        jogo.adicionar("guerreiro", "Bruno", 1, 3);
        jogo.adicionar("goblin", "G1", 2, 1);
        jogo.vida.set(3, 1);        // a Ana derruba o último goblin
        jogo.veneno.set(2, 3);      // o Bruno, que viria depois da Carla, está com veneno
        turno(jogo);
        assertEquals(30, jogo.vida.get(2));
    }

    /** Até a aula 8, o ouro passava de um jogo para o outro. Desde a aula 9, cada mesa tem o seu cofre. */
    @Test
    void oCofreNaoPassaDeUmJogoParaOOutro() {
        Jogo primeiro = mesa();
        primeiro.adicionar("guerreiro", "Ana", 1, 1);
        turno(primeiro);
        assertEquals(99, primeiro.cofre.ouro());
        assertEquals(100, mesa().cofre.ouro());
    }
}
