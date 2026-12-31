package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** A lama é do roteiro: vale para quem quer que comece a vez nela. */
class LamaTest {
    static Jogo mesa(String chao, String tipo, int coluna, String outro, int longe) {
        Jogo jogo = RegrasTest.mesa("############", chao, "############");
        jogo.adicionar(tipo, "Um", coluna, 1);
        jogo.adicionar(outro, "Outro", longe, 1);
        return jogo;
    }

    @ParameterizedTest
    @CsvSource({"guerreiro, goblin", "goblin, guerreiro", "bronze, guerreiro", "fidalga, goblin"})
    void quemComecaNaLamaAtolaEDepoisAnda(String tipo, String outro) {
        Jogo jogo = mesa("#..,.......#", tipo, 3, outro, 10);
        String log = JogoTest.capturar(() -> VezNaMesa.de(jogo, 0).agir());
        assertTrue(log.startsWith("Um atola na lama\n"), log);
        assertEquals(new Casa(3, 1), jogo.casa(0));
        assertEquals('.', jogo.chao.em(3, 1));
        VezNaMesa.de(jogo, 0).agir();
        assertTrue(jogo.casa(0).x() > 3, "" + jogo.casa(0));
    }

    @Test
    void quemAtolaAindaBateEmQuemEstaDoLado() {
        Jogo jogo = mesa("#..,.......#", "goblin", 3, "guerreiro", 4);
        VezNaMesa.de(jogo, 0).agir();
        assertTrue(jogo.vida.get(1) < 30);
    }

    @Test
    void quemPassaPelaLamaSemPararNelaNaoAtola() {
        Jogo jogo = mesa("#..,.......#", "guerreiro", 2, "goblin", 10);
        VezNaMesa.de(jogo, 0).agir();
        assertEquals(new Casa(4, 1), jogo.casa(0));
        assertEquals(',', jogo.chao.em(3, 1));
    }

    @Test
    void quemVoaNaoAtola() {
        Jogo jogo = mesa("#..,.......#", "morcego", 3, "guerreiro", 10);
        VezNaMesa.de(jogo, 0).agir();
        assertEquals(new Casa(6, 1), jogo.casa(0));
        assertEquals(',', jogo.chao.em(3, 1));
    }

    @Test
    void quemGastaAVezBebendoContinuaNaLama() {
        Jogo jogo = mesa("#..,.......#", "guerreiro", 3, "goblin", 10);
        jogo.item.set(0, "poção");
        jogo.vida.set(0, 5);
        VezNaMesa.de(jogo, 0).agir();
        assertEquals(',', jogo.chao.em(3, 1));   // cuidar vem antes
    }

    // ---- a Mariana mostra onde pisar

    static List<String> depoisDaVezDela(String... mapa) {
        Jogo jogo = RegrasTest.mesa(mapa);
        jogo.adicionar("fidalga", "Mariana", 2, 2);
        jogo.adicionar("goblin", "G1", 8, 2);
        VezNaMesa.de(jogo, 0).agir();
        return jogo.chao.linhas();
    }

    @Test
    void firmaACasaDelaEAsOitoEmVolta() {
        assertEquals(List.of("##########", "#,...,...#", "#,...,...#", "#,...,...#", "##########"),
                depoisDaVezDela("##########", "#,,,,,...#", "#,.,,,...#", "#,,,,,...#", "##########"));
    }

    @Test
    void soMexeNaLama() {
        List<String> semLama = List.of("##########", "#.~p^!...#", "#..:o....#", "#.f~.....#", "##########");
        assertEquals(semLama, depoisDaVezDela(semLama.toArray(String[]::new)));
    }

    @Test
    void semLamaPorPertoElaNaoDizNada() {
        Jogo jogo = mesa("#..........#", "fidalga", 2, "goblin", 10);
        assertEquals("", JogoTest.capturar(() -> VezNaMesa.de(jogo, 0).agir()));
    }

    @Test
    void desfazerDevolveALama() throws Exception {
        Partida partida = Partida.abrir(Mesas.CADERNO, "sala-13", 3);
        List<String> antes = partida.quadro().mapa();
        partida.vez();
        assertFalse(antes.equals(partida.quadro().mapa()));
        assertTrue(partida.desfazer());
        assertEquals(antes, partida.quadro().mapa());
    }
}
