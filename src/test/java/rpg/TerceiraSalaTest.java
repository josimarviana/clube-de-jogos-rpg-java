package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A terceira sala: uma porta fechada, com um guardião de ferro de cada lado. */
class TerceiraSalaTest {

    @BeforeEach
    void enchaOCofre() { Jogo.ouro = 100; }

    static Jogo sala(Dado dado) throws Exception {
        Jogo jogo = new Jogo(dado);
        jogo.carregarMapa(Path.of("campanha/sala-3/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/sala-3/campanha.txt"));
        return jogo;
    }

    @Test
    void terceiraSalaComSementeSete() throws Exception {
        Jogo jogo = sala(new Sorteio(new Random(7)));
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-3-semente-7", Aprovacao.semRelogio(texto));
    }

    @Test
    void aPortaFechadaValeComoParede() {
        Jogo jogo = GolpeEmCheioTest.corredor(GolpeEmCheioTest.SEMPRE_O_MAIOR, "#...|..#", "goblin");
        assertTrue(jogo.chao.fechado(4, 1));
        assertFalse(jogo.chao.fechado(3, 1));
        RegrasTest.turno(jogo);
        assertEquals(3, jogo.x.get(1));   // o golpe em cheio não abre a porta
    }

    /** Dez dados diferentes, e os dois terminam onde começaram. */
    @Test
    void osDoisDeFerroNuncaSaemDePertoDaPorta() throws Exception {
        for (int semente = 1; semente <= 10; semente++) {
            Jogo jogo = sala(new Sorteio(new Random(semente)));
            JogoTest.capturar(() -> jogo.batalha(30));
            assertEquals(List.of(12, 12), jogo.x.subList(4, 6), "semente " + semente);
            assertEquals(List.of(2, 4), jogo.y.subList(4, 6), "semente " + semente);
        }
    }
}
