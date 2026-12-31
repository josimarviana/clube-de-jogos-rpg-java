package janela;

import static janela.Nos.arrumar;
import static janela.Nos.no;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import org.junit.jupiter.api.Test;
import rpg.Partida;
import rpg.Quadro;

/** A cena, perguntada nó por nó. Nada se abre na tela, e não é preciso monitor. */
class CenaTest {
    private final Partida partida = Nos.ultimaParede();
    private final Cena cena = new Cena(partida.quadro());

    CenaTest() { partida.assinar(cena); }

    private List<Boolean> luzes() {
        return List.of("igreja", "venda", "rancho", "sobrado", "forja", "moinho").stream()
                .map(casa -> no(cena, "luz-" + casa).getFill().equals(Cores.LUZ)).toList();
    }

    // ---- caso normal
    @Test
    void puxarOCantoNaoJoga() {
        Quadro antes = partida.quadro();
        for (int n = 0; n < 50; n++) arrumar(cena, 400 + 10 * n, 620);
        assertEquals(antes, partida.quadro());
    }

    @Test
    void quemAndaMudaDeLugarNaTela() {
        double antes = no(cena, "pessoa-Ana").getX();
        partida.vez();
        Quadro.Pessoa ana = partida.quadro().pessoas().get(0);
        Rectangle depois = no(cena, "pessoa-Ana");
        assertNotEquals(antes, depois.getX());
        assertEquals(ana.coluna() * Mapa.LADO + 3, depois.getX());
        assertEquals(ana.linha() * Mapa.LADO + 3, depois.getY());
    }

    @Test
    void asLuzesCaemMenosADoSobrado() {
        for (int r = 0; r < 11; r++) partida.rodada();
        assertEquals(List.of(true, true, true, true, true, true), luzes());
        partida.vez();
        assertEquals(List.of(false, false, false, true, false, false), luzes());
        partida.desfazer();
        assertEquals(List.of(true, true, true, true, true, true), luzes());
    }

    @Test
    void oMapaTemParedeChaoELetra() {
        List<String> linhas = partida.quadro().mapa();
        for (int y = 0; y < linhas.size(); y++)
            for (int x = 0; x < linhas.get(y).length(); x++)
                assertEquals(linhas.get(y).charAt(x) == '#' ? Cores.PAREDE : Cores.CHAO, no(cena, "casa-" + x + "-" + y).getFill());
        assertEquals(Cores.VIOLETA, no(cena, "pessoa-Ana").getFill());
        assertEquals(Cores.GUARDIAO, no(cena, "pessoa-G1").getFill());
        assertTrue(Nos.achar(cena, Text.class).stream().anyMatch(t -> t.getText().equals("sobrado")));
    }

    // ---- casos de limite
    @Test
    void quemDivideACasaApareceLadoALado() {
        for (int r = 0; r < 12; r++) partida.rodada();
        List<Quadro.Pessoa> dePe = partida.quadro().pessoas().stream().filter(p -> p.vida() > 0 && p.heroi()).toList();
        assertEquals(3, dePe.size());
        assertEquals(1, dePe.stream().map(p -> p.coluna() + "," + p.linha()).distinct().count());
        for (int k = 0; k < 3; k++) {
            Rectangle pessoa = no(cena, "pessoa-" + dePe.get(k).nome());
            assertEquals(dePe.get(0).coluna() * Mapa.LADO + 3 + k * 13, pessoa.getX());
            assertEquals(13, pessoa.getWidth());
        }
        assertEquals(5, no(cena, "vida-Vaqueira").getWidth());   // 14 de 26, em 11 pontos
        assertEquals(11, no(cena, "fundo-Vaqueira").getWidth());
    }

    @Test
    void menosDeUmTercoFicaVermelho() {
        Quadro quadro = new Quadro(1, 0, List.of("..."), List.of(new Quadro.Pessoa("Ana", true, 10, 30, "", List.of(), 0, 0),
                new Quadro.Pessoa("Bia", true, 9, 30, "", List.of(), 1, 0), new Quadro.Pessoa("Caio", true, 0, 30, "", List.of(), 2, 0)),
                List.of(), List.of());
        Mapa mapa = new Mapa(quadro);
        assertEquals(Cores.VIDA, no(mapa, "vida-Ana").getFill());
        assertEquals(Cores.MAL, no(mapa, "vida-Bia").getFill());
        assertNull(no(mapa, "pessoa-Caio"));   // quem caiu não aparece
    }

    @Test
    void janelaMinusculaESalaSemMapaNaoQuebram() {
        arrumar(cena, 1, 1);
        arrumar(new Cena(new Quadro(0, 0, List.of(), List.of(), List.of(), List.of())), 100, 100);
    }
}
