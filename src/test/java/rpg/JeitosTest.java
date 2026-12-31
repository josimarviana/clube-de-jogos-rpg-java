package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Os jeitos na mesa: a linha da campanha, a troca no meio da batalha e a vez de cada um. */
class JeitosTest {
    static Jogo daPagina(Path pasta, String linhas) throws Exception {
        Path campanha = pasta.resolve("campanha.txt");
        Files.writeString(campanha, "goblin;G1;5;1\ngoblin;G2;6;1\nguerreiro;Ana;1;1\n" + linhas);
        Jogo jogo = RegrasTest.mesa();
        jogo.carregarCampanha(campanha);
        return jogo;
    }

    @Test
    void quemNaoTemJeitoEscritoCaca(@TempDir Path pasta) throws Exception {
        Jogo jogo = daPagina(pasta, "");
        for (Jeito jeito : jogo.jeito) assertEquals(new Caca(), jeito);
    }

    @Test
    void aLinhaDaCampanhaDaOJeito(@TempDir Path pasta) throws Exception {
        Jogo jogo = daPagina(pasta, "jeito;G1;caça;foge\njeito;G2;guarda\n");
        assertEquals(new AteFerir(new Caca(), new Foge()), jogo.jeito.get(0));
        assertEquals(new Guarda(new Casa(6, 1)), jogo.jeito.get(1));   // o posto é a casa em que ele começa
        assertEquals(new Caca(), jogo.jeito.get(2));
    }

    @Test
    void umaLinhaServeParaVarios(@TempDir Path pasta) throws Exception {
        Jogo jogo = daPagina(pasta, "jeito;G1, G2;mira\n");
        assertEquals(new Mira(), jogo.jeito.get(0));
        assertEquals(new Mira(), jogo.jeito.get(1));
    }

    @Test
    void jeitoDesconhecidoParaComALinha(@TempDir Path pasta) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> daPagina(pasta, "jeito;G1;esperto\n"));
        assertEquals("campanha.txt, linha 4: jeito desconhecido: esperto", e.getMessage());
    }

    @Test
    void jeitoDeQuemNaoExisteParaComALinha(@TempDir Path pasta) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> daPagina(pasta, "jeito;G9;mira\n"));
        assertEquals("campanha.txt, linha 4: ninguém se chama G9", e.getMessage());
    }

    @Test
    void daParaTrocarNoMeioDaBatalha() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("goblin", "G1", 5, 1);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.vezSeguinte(jogo::jogarDado);
        assertEquals(new Casa(4, 1), jogo.casa(0));   // caçava
        jogo.jeito.set(0, new Foge());
        jogo.vezSeguinte(jogo::jogarDado);            // a da Ana, que anda até (2, 1) ou mais
        jogo.vezSeguinte(jogo::jogarDado);
        assertTrue(jogo.casa(0).ate(jogo.casa(1)) > 1, "" + jogo.casa(0));
    }

    @Test
    void aCopiaLevaOJeitoEATrocaNumaNaoApareceNaOutra() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("goblin", "G1", 5, 1);
        jogo.mudarJeito(0, "mira", "mira");
        Jogo copia = jogo.copia();
        jogo.mudarJeito(0, "foge", "foge");
        assertEquals(new Mira(), copia.jeito.get(0));
    }

    @Test
    void quemEstaComMedoNaoTiraAVezDosOutros() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("goblin", "G1", 5, 1);
        jogo.adicionar("goblin", "G2", 8, 1);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.mudarJeito(0, "caça", "foge");
        jogo.vida.set(0, 1);
        assertEquals("G1", jogo.vezSeguinte(jogo::jogarDado));
        assertEquals("G2", jogo.vezSeguinte(jogo::jogarDado));   // com o if do Bruno, a rodada acabava no G1
        assertEquals("Ana", jogo.vezSeguinte(jogo::jogarDado));
        assertEquals(1, jogo.rodada);
    }

    @Test
    void guardaSemNinguemPertoNaoTiraAVezDosOutros() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("pedra", "P1", 9, 1);
        jogo.adicionar("goblin", "G2", 8, 1);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.mudarJeito(0, "guarda", "guarda");
        assertEquals("P1", jogo.vezSeguinte(jogo::jogarDado));   // o plano dele não tem alvo
        assertEquals("G2", jogo.vezSeguinte(jogo::jogarDado));
    }

    @Test
    void oOleoVaiEmQuemOJeitoEscolheu() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("tropeiro", "Tropeiro", 5, 1);
        jogo.adicionar("goblin", "G1", 4, 1);
        jogo.adicionar("goblin", "G2", 7, 1);
        jogo.vida.set(2, 9);                                     // o mais fraco, a duas casas
        jogo.item.set(0, "óleo");
        jogo.mudarJeito(0, "mira", "mira");
        new VezNaMesa(jogo, 0).agir();
        assertEquals(12, jogo.vida.get(1));
        assertTrue(jogo.vida.get(2) < 9);
    }

    @Test
    void oGuardaVoltaParaOPostoENaoBateEmQuemEstaFora() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("pedra", "P1", 9, 1);
        jogo.adicionar("esqueleto", "E1", 12, 1);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.mudarJeito(0, "guarda", "guarda");
        jogo.x.set(0, 6);                                        // alguém o puxou para longe
        jogo.x.set(2, 5);                                        // e a Ana está do lado dele
        int vida = jogo.vida.get(2);
        for (int passo = 1; passo <= 3; passo++) new VezNaMesa(jogo, 0).agir();
        assertEquals(new Casa(9, 1), jogo.casa(0));
        new VezNaMesa(jogo, 0).agir();
        assertEquals(new Casa(9, 1), jogo.casa(0));              // chegou e fica
        assertEquals(vida, jogo.vida.get(2));
    }

    @Test
    void aFichaMostraOAlvoDoJeito() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("goblin", "G1", 5, 1);
        jogo.adicionar("guerreiro", "Ana", 4, 1);
        jogo.adicionar("maga", "Carla", 6, 1);
        jogo.vida.set(2, 3);
        assertEquals("Ana", jogo.prever(0).alvo());
        jogo.mudarJeito(0, "mira", "mira");
        assertEquals("Carla", jogo.prever(0).alvo());
        jogo.jeito.set(0, new Guarda(new Casa(12, 1)));          // ninguém perto do posto
        assertFalse(jogo.prever(0).alcanca());
    }

    @Test
    void quemNasceNoMeioDaBatalhaCaca() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("barro", "B1", 5, 1);
        jogo.adicionar("guerreiro", "Ana", 4, 1);
        jogo.mudarJeito(0, "guarda", "guarda");
        jogo.tipoDe(0).aoCair(new QuedaNaMesa(jogo, 0));
        assertTrue(jogo.jeito.size() > 2);
        assertEquals(new Caca(), jogo.jeito.get(2));
        assertEquals(jogo.tipo.size(), jogo.jeito.size());
    }
}
