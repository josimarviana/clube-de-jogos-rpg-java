package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** A sexta sala, a dos esteios: a primeira em que se pode voltar. */
class SextaSalaTest {

    static Jogo sala(long semente) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)));
        jogo.carregarMapa(Path.of("campanha/sala-6/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/sala-6/campanha.txt"));
        return jogo;
    }

    @Test
    void sextaSalaComSementeSete() throws Exception {
        Jogo jogo = sala(7);
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-6-semente-7", Aprovacao.semRelogio(texto));
    }

    /** O grupo cai na semente 2. Quem volta encontra a sala como ela era na porta. */
    @Test
    void quemPerdeEncontraASalaComoEraNaPorta() throws Exception {
        Jogo jogo = sala(2);
        Marca giz = new Marca(jogo);
        JogoTest.capturar(() -> jogo.batalha(30));
        assertFalse(jogo.venceram());
        assertEquals(CopiaTest.retrato(sala(2)), CopiaTest.retrato(giz.voltar()));
        assertEquals(100, giz.voltar().cofre.ouro());
    }
}
