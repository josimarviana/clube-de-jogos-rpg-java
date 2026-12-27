package rpg;

import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A quarta sala, que a Carla montou só com arquivos de texto. */
class QuartaSalaTest {

    @BeforeEach
    void enchaOCofre() { Jogo.ouro = 100; }

    @Test
    void quartaSalaComSementeSete() throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(7)));
        jogo.carregarMapa(Path.of("campanha/sala-4/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/sala-4/campanha.txt"));
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-4-semente-7", Aprovacao.semRelogio(texto));
    }
}
