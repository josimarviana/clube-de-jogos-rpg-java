package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** A nona página, a do campo de cima, com o mapa que chegou no tabuleiro do livro 1. */
class NonaSalaTest {
    static final Path PASTA = Path.of("campanha/sala-9");

    static Jogo sala(long semente) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)));
        jogo.chao = Mapas.daSala(PASTA);
        jogo.carregarCampanha(PASTA.resolve("campanha.txt"));
        return jogo;
    }

    @Test
    void nonaSalaComSementeSete() throws Exception {
        Jogo jogo = sala(7);
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-9-semente-7", Aprovacao.semRelogio(texto));
    }

    @Test
    void ninguemComecaEmCimaDaCerca() throws Exception {
        Jogo jogo = sala(7);
        for (int i = 0; i < jogo.nome.size(); i++) assertEquals(false, jogo.chao.fechado(jogo.x.get(i), jogo.y.get(i)), jogo.nome.get(i));
    }

    /** O arquivo antigo não muda: quem muda é o tabuleiro na memória, e o giz guarda outro. */
    @Test
    void quemVoltaParaOGizEncontraAJarraNoPaiol() throws Exception {
        List<String> arquivo = Files.readAllLines(PASTA.resolve("mapa-antigo.txt"));
        Jogo jogo = sala(7);
        Marca giz = new Marca(jogo);
        JogoTest.capturar(() -> jogo.batalha(30));
        assertEquals('.', jogo.chao.em(2, 4));
        assertEquals('o', giz.voltar().chao.em(2, 4));
        assertEquals(arquivo, Files.readAllLines(PASTA.resolve("mapa-antigo.txt")));
    }

    @Test
    void asOutrasSalasContinuamNoTexto() throws Exception {
        assertInstanceOf(MapaAntigo.class, Mapas.daSala(PASTA));
        assertInstanceOf(ChaoDeTexto.class, Mapas.daSala(Path.of("campanha/sala-8")));
        assertInstanceOf(ChaoDeTexto.class, Mapas.daSala(Path.of("campanha")));
    }
}
