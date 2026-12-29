package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A sétima sala, a do braseiro: o cofre esvazia no meio da batalha, e o ouro perde a força. */
class SetimaSalaTest {

    static Jogo sala(long semente) throws Exception {
        Jogo jogo = new Jogo(new Sorteio(new Random(semente)));
        jogo.carregarMapa(Path.of("campanha/sala-7/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/sala-7/campanha.txt"));
        return jogo;
    }

    /** Ana com as três camadas, e um cofre com uma peça só: a rodada já começa no escuro. */
    static Jogo quaseSemOuro() {
        Jogo jogo = new Jogo((menor, maior) -> menor, new Cofre(1));
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("quartzo", "Q1", 2, 1);
        jogo.vestir(0, "anel, bênção, fogo");
        return jogo;
    }

    @Test
    void setimaSalaComSementeCinco() throws Exception {
        Jogo jogo = sala(5);
        String texto = JogoTest.capturar(() -> jogo.batalha(30));
        Aprovacao.confere("sala-7-semente-5", Aprovacao.semRelogio(texto));
    }

    // ---- o ouro perde a força
    @Test
    void soOAnelSaiDaPilha() {
        Jogo jogo = quaseSemOuro();
        String log = RegrasTest.turno(jogo);
        assertTrue(log.startsWith(CofreTest.ESCURO + "o ouro de Ana perde a força\n"), log);
        assertFalse(log.contains("veneno"));
        assertTrue(log.contains("Ana (guerreiro) acerta Q1 com espada de fogo: 5 de dano"), log);   // (4 x 2 + 2) / 2
        assertFalse(jogo.tipoDe(0).leva(Equipado::deOuro));
        assertTrue(jogo.tipoDe(0).leva(item -> item instanceof ComBencao));
    }

    @Test
    void quemNaoLevaOuroNaoSente() {
        Jogo jogo = new Jogo((menor, maior) -> menor, new Cofre(1));
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.vestir(0, "bênção");
        Tipo antes = jogo.tipoDe(0);
        assertEquals(CofreTest.ESCURO, RegrasTest.turno(jogo));
        assertEquals(antes, jogo.tipoDe(0));
    }

    @Test
    void enquantoHaOuroOAnelVale() {
        Jogo jogo = new Jogo((menor, maior) -> menor, new Cofre(2));
        jogo.adicionar("guerreiro", "Ana", 1, 1);
        jogo.adicionar("quartzo", "Q1", 2, 1);
        jogo.vestir(0, "anel");
        assertTrue(RegrasTest.turno(jogo).contains("Q1 está com veneno"));
    }

    /** As camadas não mudam: dividi-las entre a mesa e a marca é seguro. */
    @Test
    void quemVoltaParaOGizTemOAnelDeNovo() {
        Jogo jogo = quaseSemOuro();
        Marca giz = new Marca(jogo);
        RegrasTest.turno(jogo);
        assertFalse(jogo.tipoDe(0).leva(Equipado::deOuro));
        assertTrue(giz.voltar().tipoDe(0).leva(Equipado::deOuro));
    }

    // ---- o cofre na página
    @Test
    void aPaginaDizQuantoHaNoCofre() throws Exception {
        assertEquals(4, sala(5).cofre.ouro());
        assertEquals(100, SextaSalaTest.sala(5).cofre.ouro());
    }

    @Test
    void cofreNegativoDizALinha(@TempDir Path pasta) throws Exception {
        Path arquivo = pasta.resolve("campanha.txt");
        Files.writeString(arquivo, "cofre;-4\n");
        var erro = assertThrows(IllegalArgumentException.class, () -> RegrasTest.mesa().carregarCampanha(arquivo));
        assertEquals("campanha.txt, linha 1: cofre com ouro negativo: -4", erro.getMessage());
    }
}
