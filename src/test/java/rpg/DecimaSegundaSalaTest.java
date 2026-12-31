package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A décima segunda sala, a da coluna-mestra, em que cada guardião tem o seu jeito. */
class DecimaSegundaSalaTest {
    static final Path PASTA = Path.of("campanha/sala-12");

    static Jogo sala(long semente) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)), new Cofre(Cofre.CHEIO), new Diario(linha -> { }));
        jogo.chao = Mapas.daSala(PASTA);
        jogo.carregarCampanha(PASTA.resolve("campanha.txt"));
        return jogo;
    }

    @Test
    void decimaSegundaSalaComSementeTres() throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(3)));
        jogo.chao = Mapas.daSala(PASTA);
        jogo.carregarCampanha(PASTA.resolve("campanha.txt"));
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-12-semente-3", Aprovacao.semRelogio(texto));
    }

    @Test
    void osJeitosDaPagina() throws Exception {
        Jogo jogo = sala(3);
        Jeito medroso = new AteFerir(new Caca(), new Foge());
        assertEquals(medroso, jogo.jeito.get(jogo.quem("L1")));
        assertEquals(medroso, jogo.jeito.get(jogo.quem("L2")));
        assertEquals(new Mira(), jogo.jeito.get(jogo.quem("M1")));
        assertEquals(new Caca(), jogo.jeito.get(jogo.quem("G1")));
        assertEquals(new Guarda(new Casa(9, 2)), jogo.jeito.get(jogo.quem("P1")));
        assertEquals(new Guarda(new Casa(10, 3)), jogo.jeito.get(jogo.quem("P2")));
    }

    /** Vitórias dos heróis em duzentas batalhas, com o mesmo jeito para todos os guardiões. */
    static int vitorias(String inteiro, String ferido) throws Exception {
        int n = 0;
        for (int semente = 1; semente <= 200; semente++) {
            Jogo jogo = sala(semente);
            for (int i = 0; i < jogo.nome.size(); i++) if (!jogo.heroi(i)) jogo.mudarJeito(i, inteiro, ferido);
            while (jogo.rodada < 30 && !jogo.acabou()) jogo.turno();
            if (jogo.venceram()) n++;
        }
        return n;
    }

    @Test
    void cacarEhOJeitoMaisDificilDeVencerNestaSala() throws Exception {
        int caca = vitorias("caça", "caça");
        for (List<String> outro : List.of(List.of("mira", "mira"), List.of("caça", "foge"), List.of("guarda", "guarda"))) {
            assertTrue(vitorias(outro.get(0), outro.get(1)) > 2 * caca, outro + " contra " + caca);
        }
    }

    @Test
    void aBatalhaDaSalaSeGravaESeReve(@TempDir Path pasta) throws Exception {
        Partida partida = Partida.abrir("sala-12", 3);
        while (!partida.acabou()) partida.rodada();
        Path gravacao = pasta.resolve("batalha.jogadas");
        partida.gravar(gravacao);
        Partida revista = Partida.rever("sala-12", gravacao);
        while (!revista.vez().isEmpty() || !revista.acabou()) { }
        assertEquals(partida.diario(), revista.diario());
    }

    @Test
    void ninguemComecaNaParede() throws Exception {
        Jogo jogo = sala(3);
        for (int i = 0; i < jogo.nome.size(); i++) {
            assertFalse(jogo.chao.fechado(jogo.x.get(i), jogo.y.get(i)), jogo.nome.get(i));
        }
    }
}
