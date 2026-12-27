package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A primeira sala da mina, com o teto solto: quem termina a vez embaixo dele leva 2. */
class PrimeiraSalaTest {

    @BeforeEach
    void enchaOCofre() { Jogo.ouro = 100; }

    /** A Ana e um goblin longe dela, num corredor com teto solto. */
    static Jogo corredor(String meio) {
        Jogo jogo = RegrasTest.mesa("###########", meio, "###########");
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("goblin", "G1", 9, 1);
        return jogo;
    }

    // ---- casos normais
    @Test
    void quemTerminaAVezEmbaixoDoTetoLevaDois() {
        Jogo jogo = corredor("#..!......#");
        assertTrue(RegrasTest.turno(jogo).startsWith("Ana leva uma pedra do teto: 2 de dano, vida 28\n"));
    }

    @Test
    void oTetoContinuaSolto() {
        Jogo jogo = corredor("#..!......#");
        RegrasTest.turno(jogo);
        assertEquals("#..!......#", jogo.mapa.get(1).toString());
    }

    @Test
    void primeiraSalaComSementeSete() throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(7)));
        jogo.carregarMapa(Path.of("campanha/sala-1/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/sala-1/campanha.txt"));
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-1-semente-7", Aprovacao.semRelogio(texto));
    }

    // ---- casos de limite: as outras saídas do turno()
    @Test
    void quemSoPassaPorBaixoNaoLeva() {
        assertFalse(RegrasTest.turno(corredor("#.!.......#")).contains("teto"));
    }

    @Test
    void quemPerdeAVezTambemLeva() {
        Jogo jogo = corredor("#!........#");
        jogo.tonto.set(0, 1);
        RegrasTest.turno(jogo);
        assertEquals(28, jogo.vida.get(0));
    }

    @Test
    void quemBebeAPocaoTambemLeva() {
        Jogo jogo = corredor("#!........#");
        jogo.item.set(0, "poção");
        jogo.vida.set(0, 5);
        RegrasTest.turno(jogo);
        assertEquals(5 + 8 - 2, jogo.vida.get(0));
    }

    // ---- caso estranho
    @Test
    void quemJaCaiuNaoCaiDeNovo() {
        Jogo jogo = corredor("#!........#");
        jogo.x.set(1, 2);           // o goblin está do lado: a Ana não sai do lugar
        jogo.vida.set(0, 1);
        jogo.veneno.set(0, 1);
        String log = RegrasTest.turno(jogo);
        assertEquals(1, log.split("Ana caiu!", -1).length - 1, log);
    }
}
