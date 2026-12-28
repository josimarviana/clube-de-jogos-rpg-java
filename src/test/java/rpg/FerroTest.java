package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** O guardião de ferro, da página 3 do caderno. */
class FerroTest {

    @BeforeEach
    void enchaOCofre() { Jogo.ouro = 100; }

    // ---- casos normais
    @Test
    void oFogoAmoleceEAMagiaEscorre() {
        assertEquals(6, Regras.dano(new Golpe("espada", 6), false, Tipos.de("ferro")));
        assertEquals(12, Regras.dano(new Golpe("espada de fogo", 6), false, Tipos.de("ferro")));
        assertEquals(3, Regras.dano(new Golpe("magia", 6), false, Tipos.de("ferro")));
    }

    @Test
    void quandoCaiOMorroTremeEOTetoSeSolta() {
        Jogo jogo = RegrasTest.mesa("######", "#....#", "#....#", "#....#", "######");
        jogo.adicionar("guerreiro", "Ana", 1, 2);
        jogo.adicionar("ferro", "F1", 2, 2);
        jogo.vida.set(1, 1);
        String log = RegrasTest.turno(jogo);
        assertTrue(log.contains("F1 caiu!\no morro treme\nAna leva uma pedra do teto: 2 de dano"), log);
        assertEquals("#!!!.#", jogo.mapa.get(1).toString());
    }

    @Test
    void segundaSalaComSementeSete() throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(7)));
        jogo.carregarMapa(Path.of("campanha/sala-2/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/sala-2/campanha.txt"));
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-2-semente-7", Aprovacao.semRelogio(texto));
    }

    // ---- casos de limite
    @Test
    void naoSaiDoLugar() {
        Jogo jogo = RegrasTest.mesa("########", "#......#", "########");
        jogo.adicionar("ferro", "F1", 6, 1);
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.tonto.set(1, 1);
        RegrasTest.turno(jogo);
        assertEquals(6, jogo.x.get(0));
    }

    @Test
    void oTetoSoltoNaoEstragaAPocaoNemAParede() {
        Jogo jogo = RegrasTest.mesa("#p.", "#..", "#..");
        jogo.chao.soltarTeto(1, 1);
        assertEquals("#p!", jogo.mapa.get(0).toString());
        assertEquals("#!!", jogo.mapa.get(1).toString());
    }

    // ---- caso estranho
    @Test
    void semMapaOMorroTremeENadaCai() {
        Jogo jogo = RegrasTest.mesa();
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("ferro", "F1", 2, 1);
        jogo.vida.set(1, 1);
        String log = RegrasTest.turno(jogo);
        assertTrue(log.contains("o morro treme"), log);
        assertFalse(log.contains("teto"), log);
    }
}
