package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** O que o jogador vê, sem jogar batalha nenhuma. */
class TelaTest {

    // ---- caso normal
    @Test
    void abaixoDaMetadeABarraFicaVermelha() {
        assertEquals("[####......] vermelha", Tela.barra(14, 30));
    }

    // ---- casos de limite
    @Test
    void metadeExataAindaEhAmarela() {
        assertEquals("amarela", Tela.cor(15, 30));
        assertEquals("verde", Tela.cor(20, 30));
    }

    @Test
    void quemCaiuTemABarraVazia() {
        assertEquals("[..........] vermelha", Tela.barra(-3, 30));
    }

    @Test
    void barraVermelhaNaoEhRaiva() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.vida.set(0, 12);
        assertEquals("vermelha", Tela.cor(12, 30));
        assertFalse(jogo.malFerido(0));
    }

    // ---- caso estranho: o teste lê o código, e não o jogo
    @Test
    void soATelaConheceACor() throws IOException {
        List<String> quem;
        try (Stream<Path> arquivos = Files.list(Path.of("src/main/java/rpg"))) {
            quem = arquivos.filter(TelaTest::falaDeCor).map(a -> a.getFileName().toString()).toList();
        }
        assertEquals(List.of("Tela.java"), quem);
    }

    static boolean falaDeCor(Path arquivo) {
        try {
            return Files.readString(arquivo).contains("vermelha");
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
