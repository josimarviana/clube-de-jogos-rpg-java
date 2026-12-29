package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** A oitava sala, a das raízes: um esquadrão com grupos dentro de grupos, e uma jarra de óleo. */
class OitavaSalaTest {

    static Jogo sala(long semente) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)));
        jogo.carregarMapa(Path.of("campanha/sala-8/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/sala-8/campanha.txt"));
        return jogo;
    }

    @Test
    void oitavaSalaComSementeSete() throws Exception {
        Jogo jogo = sala(7);
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-8-semente-7", Aprovacao.semRelogio(texto));
    }

    @Test
    void aPaginaTemUmEsquadraoDeSeis() throws Exception {
        List<Parte> todos = sala(7).esquadroes.todos();
        assertEquals(1, todos.size());
        assertEquals(6, todos.get(0).soma(i -> 1));
    }

    @Test
    void aJarraAlcancaOsSeis() throws Exception {
        Jogo jogo = sala(7);
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        assertEquals(6, texto.lines().filter(l -> l.startsWith("o fogo queima ")).count());
    }

    /** Uma batalha inteira não muda o que está no giz, nem a árvore. */
    @Test
    void quemVoltaParaOGizEncontraOEsquadraoInteiro() throws Exception {
        Jogo jogo = sala(7);
        Marca giz = new Marca(jogo);
        String antes = giz.voltar().tela.arvore(giz.voltar().esquadroes.todos().get(0));
        JogoTest.capturar(() -> jogo.batalha(30));
        assertTrue(jogo.esquadroes.todos().get(0).soma(i -> 1) == 7, "o barro virou dois");
        assertEquals(antes, giz.voltar().tela.arvore(giz.voltar().esquadroes.todos().get(0)));
    }
}
