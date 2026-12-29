package rpg;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** A décima página, a da vereda à noite. */
class DecimaSalaTest {
    static final Path PASTA = Path.of("campanha/sala-10");

    static Jogo sala(long semente) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)));
        jogo.chao = Mapas.daSala(PASTA);
        jogo.carregarCampanha(PASTA.resolve("campanha.txt"));
        return jogo;
    }

    @Test
    void decimaSalaComSementeDoze() throws Exception {
        Jogo jogo = sala(12);
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-10-semente-12", Aprovacao.semRelogio(texto));
    }

    @Test
    void ninguemComecaNaParedeNemNoBuraco() throws Exception {
        Jogo jogo = sala(12);
        for (int i = 0; i < jogo.nome.size(); i++) {
            assertFalse(jogo.chao.fechado(jogo.x.get(i), jogo.y.get(i)), jogo.nome.get(i));
            assertFalse(jogo.chao.em(jogo.x.get(i), jogo.y.get(i)) == '^', jogo.nome.get(i));
        }
    }
}
