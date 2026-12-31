package rpg;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** A quarta sala, que a Carla montou só com arquivos de texto. */
class QuartaSalaTest {

    @Test
    void quartaSalaComSementeSete() throws Exception {
        Jogo jogo = Mesas.nova(new Sorteio(new Random(7)));
        jogo.abrirSala("sala-4");
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-4-semente-7", Aprovacao.semRelogio(texto));
    }
}
