package rpg;


import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A quinta sala, a galeria alagada, com quatro dos cinco ofícios. */
class QuintaSalaTest {

    @BeforeEach
    void enchaOCofre() { Jogo.ouro = 100; }

    @Test
    void quintaSalaComSementeSete() throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(7)));
        jogo.carregarMapa(Path.of("campanha/sala-5/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/sala-5/campanha.txt"));
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-5-semente-7", Aprovacao.semRelogio(texto));
    }
}
