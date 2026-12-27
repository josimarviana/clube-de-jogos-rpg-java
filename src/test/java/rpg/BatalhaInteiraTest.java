package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A batalha da campanha, do começo ao fim, comparada com o texto aprovado. */
class BatalhaInteiraTest {

    @BeforeEach
    void enchaOCofre() { Jogo.ouro = 100; }   // static: sobra de um teste para o outro

    static Jogo campanha(long semente) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)));
        jogo.carregarMapa(Path.of("campanha/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/campanha.txt"));
        return jogo;
    }

    @Test
    void batalhaComSementeSete(@TempDir Path pasta) throws Exception {
        Jogo jogo = campanha(7);
        JogoTest.capturar(() -> jogo.batalha(30));
        Path arquivo = pasta.resolve("batalha.txt");
        jogo.gravar(arquivo);
        String texto = Aprovacao.semRelogio(Files.readString(arquivo));
        Aprovacao.confere("batalha-semente-7", texto);
    }

    @Test
    void cinquentaBatalhas() throws Exception {
        StringBuilder tudo = new StringBuilder();
        for (int semente = 1; semente <= 50; semente++) {
            Jogo.ouro = 100;
            Jogo jogo = campanha(semente);
            JogoTest.capturar(() -> jogo.batalha(30));
            tudo.append("semente ").append(semente).append(": ").append(jogo.rodada).append(" rodadas, ouro ")
                    .append(Jogo.ouro).append(", ").append(jogo.resumo()).append("\n");
        }
        Aprovacao.confere("cinquenta-batalhas", tudo.toString());
    }

    /** Há sempre um vivo a mais do que o mapa mostra. Ninguém sabe por quê. */
    @Test
    void osVivosSaoUmAMaisDoQueOMapaMostra() throws Exception {
        for (int semente = 1; semente <= 50; semente++) {
            Jogo jogo = campanha(semente);
            JogoTest.capturar(() -> jogo.batalha(30));
            int noMapa = 0;
            for (int i = 0; i < jogo.nome.size(); i++) {
                if (jogo.vida.get(i) > 0 && jogo.x.get(i) >= 0) noMapa++;
            }
            assertEquals(noMapa + 1, jogo.vivos(), "semente " + semente);
        }
    }
}
