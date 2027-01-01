package janela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import controle.Controle;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import rpg.Partida;

/** Os botões e o diário. Um botão do JavaFX só nasce com a tela ligada: sem monitor, estes testes são pulados. Nenhuma janela se abre. */
class ComandosTest {
    private final Partida partida = Nos.ultimaParede();
    private final Comandos comandos = new Comandos(new Controle(partida), partida.quadro());

    ComandosTest() { partida.assinar(comandos); }

    @BeforeAll
    static void ligarATela() {
        boolean ligou = true;
        try {
            Platform.startup(() -> { });
        } catch (UnsupportedOperationException semMonitor) {
            ligou = false;
        } catch (IllegalStateException jaEstavaLigada) { /* outra classe de teste ligou */ }
        if (Boolean.getBoolean("exige.tela")) assertTrue(ligou, "esta máquina devia ter um monitor");
        assumeTrue(ligou, "sem monitor");
    }

    private Button botao(String texto) {
        return Nos.achar(comandos, Button.class).stream().filter(b -> b.getText().equals(texto)).findFirst().orElseThrow();
    }

    private void clicar(String texto) { botao(texto).fire(); }

    // ---- caso normal
    @Test
    void umCliqueUmPedido() {
        Partida outra = Nos.ultimaParede();
        outra.vez();
        clicar("Vez");
        assertEquals(outra.quadro(), partida.quadro());
        outra.rodada();
        clicar("Rodada");
        assertEquals(outra.quadro(), partida.quadro());
        outra.desfazer();
        clicar("Desfazer");
        assertEquals(outra.quadro(), partida.quadro());
    }

    @Test
    void oDiarioAcompanhaOQuadro() {
        TextArea diario = Nos.achar(comandos, TextArea.class).get(0);
        for (int r = 0; r < 3; r++) clicar("Rodada");
        String cheio = diario.getText();
        assertEquals(String.join("\n", partida.diario()), cheio);
        for (int n = 0; n < 9; n++) clicar("Desfazer");
        assertEquals(String.join("\n", partida.diario()), diario.getText());
        assertTrue(diario.getText().length() < cheio.length());
        assertEquals(diario.getText().length(), diario.getCaretPosition());
    }

    @Test
    void naJanelaInteiraOCliqueMexeNaCena() {
        Partida outra = Nos.ultimaParede();
        Parent tudo = Programa.montar(outra);
        double antes = Nos.no(tudo, "pessoa-Ana").getX();
        Button vez = Nos.achar(tudo, Button.class).stream().filter(b -> b.getText().equals("Vez")).findFirst().orElseThrow();
        vez.fire();
        assertNotEquals(antes, Nos.no(tudo, "pessoa-Ana").getX());
        for (int n = 0; n < 20; n++) vez.fire();   // no começo todos só andam, e o diário está vazio
        assertFalse(outra.diario().isEmpty());
        assertEquals(String.join("\n", outra.diario()), Nos.achar(tudo, TextArea.class).get(0).getText());
        for (int n = 0; n < 50; n++) Nos.arrumar(tudo, 400 + 10 * n, 620);
        assertEquals(outra.quadro().pessoas().get(0).coluna() * Mapa.LADO + 3, Nos.no(tudo, "pessoa-Ana").getX());
    }

    // ---- casos de limite
    @Test
    void oBotaoSoAcendeQuandoOPedidoCabe() {
        assertTrue(botao("Desfazer").isDisable());
        clicar("Vez");
        assertFalse(botao("Desfazer").isDisable());
        clicar("Riscar o giz");
        assertTrue(botao("Desfazer").isDisable());
        for (int r = 0; r < 14; r++) clicar("Rodada");
        assertTrue(partida.acabou());
        assertTrue(botao("Vez").isDisable() && botao("Rodada").isDisable());
        clicar("Voltar ao giz");
        assertFalse(botao("Vez").isDisable());
    }
}
