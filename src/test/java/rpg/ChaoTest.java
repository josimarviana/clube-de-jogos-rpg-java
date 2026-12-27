package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/** O que casa() respondia dentro do Jogo, agora perguntado ao Chao. */
class ChaoTest {

    static Chao chao(String... linhas) {
        return new Chao(List.of(linhas).stream().map(StringBuilder::new).toList());
    }

    @Test
    void foraDoMapaEhParede() {
        Chao chao = chao("...", "...");
        assertEquals('#', chao.em(-1, 0));
        assertEquals('#', chao.em(0, 2));
        assertEquals('#', chao.em(3, 1));
    }

    @Test
    void semMapaOMundoEhCampoAberto() {
        assertEquals('.', chao().em(50, -3));
    }

    @Test
    void limparDeixaSoOChao() {
        Chao chao = chao(".p.");
        chao.limpar(1, 0);
        assertEquals('.', chao.em(1, 0));
    }
}
