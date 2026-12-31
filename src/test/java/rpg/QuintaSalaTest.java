package rpg;


import java.util.Random;
import org.junit.jupiter.api.Test;

/** A quinta sala, a galeria alagada, com quatro dos cinco ofícios. */
class QuintaSalaTest {

    @Test
    void quintaSalaComSementeSete() throws Exception {
        Jogo jogo = Mesas.nova(new Sorteio(new Random(7)));
        jogo.abrirSala("sala-5");
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-5-semente-7", Aprovacao.semRelogio(texto));
    }
}
