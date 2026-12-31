package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** A sexta sala, a dos esteios: a primeira em que se pode voltar. */
class SextaSalaTest {

    static Jogo sala(long semente) throws Exception {
        Jogo jogo = Mesas.nova(new Sorteio(new Random(semente)));
        jogo.abrirSala("sala-6");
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
        var naPorta = CopiaTest.retrato(jogo);
        Marca giz = new Marca(jogo);
        JogoTest.capturar(() -> jogo.batalha(30));
        assertFalse(jogo.venceram());
        assertEquals(naPorta, CopiaTest.retrato(giz.voltar()));
        assertEquals(100, giz.voltar().cofre.ouro());
    }
}
