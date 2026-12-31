package tela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import controle.Controle;
import controle.Pedido;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JTextArea;
import org.junit.jupiter.api.Test;
import rpg.Partida;
import rpg.Quadro;

/** A janela, pintada numa imagem: estes testes não abrem nada na tela. */
class JanelaTest {
    private final Partida partida = abrir();
    private final Janela janela = new Janela(new Controle(partida), partida.quadro());

    JanelaTest() { partida.assinar(janela); }

    static Partida abrir() {
        try {
            return Partida.abrir("sala-14", 14);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    static BufferedImage pintar(Component oQue, int largura, int altura) {
        oQue.setSize(largura, altura);
        arrumar(oQue);
        BufferedImage imagem = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
        Graphics g = imagem.createGraphics();
        oQue.paint(g);
        g.dispose();
        return imagem;
    }

    private static void arrumar(Component c) {
        if (!(c instanceof Container caixa)) return;
        caixa.doLayout();
        for (Component filho : caixa.getComponents()) arrumar(filho);
    }

    static <T> List<T> achar(Container onde, Class<T> tipo) {
        List<T> achados = new ArrayList<>();
        for (Component c : onde.getComponents()) {
            if (tipo.isInstance(c)) achados.add(tipo.cast(c));
            if (c instanceof Container caixa) achados.addAll(achar(caixa, tipo));
        }
        return achados;
    }

    private JButton botao(String texto) {
        return achar(janela, JButton.class).stream().filter(b -> b.getText().equals(texto)).findFirst().orElseThrow();
    }

    private void clicar(String texto) { botao(texto).doClick(0); }

    private List<Boolean> luzes() {
        BufferedImage rua = pintar(achar(janela, Rua.class).get(0), 6 * Rua.LARGURA, Rua.ALTURA);
        List<Boolean> luzes = new ArrayList<>();
        for (int n = 0; n < 6; n++) luzes.add(new Color(rua.getRGB(20 + n * Rua.LARGURA + 35, 74)).equals(Cores.LUZ));
        return luzes;
    }

    private Color naCasa(int coluna, int linha, int dx) {
        BufferedImage mapa = pintar(achar(janela, Mapa.class).get(0), 15 * Mapa.LADO, 7 * Mapa.LADO);
        return new Color(mapa.getRGB(coluna * Mapa.LADO + dx, linha * Mapa.LADO + 5));
    }

    // ---- caso normal
    @Test
    void pintarNaoJoga() {
        Quadro antes = partida.quadro();
        BufferedImage primeira = pintar(janela, 720, 620);
        for (int n = 0; n < 50; n++) pintar(janela, 400 + 10 * n, 620);
        assertEquals(antes, partida.quadro());
        BufferedImage ultima = pintar(janela, 720, 620);
        for (int y = 0; y < 620; y += 7) for (int x = 0; x < 720; x += 7) assertEquals(primeira.getRGB(x, y), ultima.getRGB(x, y));
    }

    @Test
    void umCliqueUmPedido() {
        Partida outra = abrir();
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
    void quemAndaMudaDeLugarNaTela() {
        Quadro.Pessoa ana = partida.quadro().pessoas().get(0);
        assertEquals(Cores.VIOLETA, naCasa(ana.coluna(), ana.linha(), 5));
        clicar("Vez");
        Quadro.Pessoa depois = partida.quadro().pessoas().get(0);
        assertNotEquals(ana.coluna(), depois.coluna());
        assertEquals(Cores.CHAO, naCasa(ana.coluna(), ana.linha(), 5));
        assertEquals(Cores.VIOLETA, naCasa(depois.coluna(), depois.linha(), 5));
    }

    @Test
    void asLuzesCaemMenosADoSobrado() {
        for (int r = 0; r < 11; r++) clicar("Rodada");
        assertEquals(List.of(true, true, true, true, true, true), luzes());
        clicar("Vez");
        assertEquals(List.of(false, false, false, true, false, false), luzes());
        clicar("Desfazer");
        assertEquals(List.of(true, true, true, true, true, true), luzes());
    }

    @Test
    void oDiarioAcompanhaOQuadro() {
        JTextArea diario = achar(janela, JTextArea.class).get(0);
        for (int r = 0; r < 3; r++) clicar("Rodada");
        String cheio = diario.getText();
        assertEquals(String.join("\n", partida.diario()), cheio);
        for (int n = 0; n < 9; n++) clicar("Desfazer");
        assertEquals(String.join("\n", partida.diario()), diario.getText());
        assertTrue(diario.getText().length() < cheio.length());
        assertEquals(diario.getText().length(), diario.getCaretPosition());
    }

    // ---- casos de limite
    @Test
    void oBotaoSoAcendeQuandoOPedidoCabe() {
        assertFalse(botao("Desfazer").isEnabled());
        clicar("Vez");
        assertTrue(botao("Desfazer").isEnabled());
        clicar("Riscar o giz");
        assertFalse(botao("Desfazer").isEnabled());
        for (int r = 0; r < 14; r++) clicar("Rodada");
        assertTrue(partida.acabou());
        assertFalse(botao("Vez").isEnabled() || botao("Rodada").isEnabled());
        clicar("Voltar ao giz");
        assertTrue(botao("Vez").isEnabled());
    }

    @Test
    void quemDivideACasaApareceLadoALado() {
        for (int r = 0; r < 12; r++) clicar("Rodada");
        List<Quadro.Pessoa> dePe = partida.quadro().pessoas().stream().filter(p -> p.vida() > 0 && p.heroi()).toList();
        assertEquals(3, dePe.size());
        assertEquals(1, dePe.stream().map(p -> p.coluna() + "," + p.linha()).distinct().count());
        BufferedImage mapa = pintar(achar(janela, Mapa.class).get(0), 15 * Mapa.LADO, 7 * Mapa.LADO);
        int barras = dePe.get(0).linha() * Mapa.LADO + Mapa.LADO - 9, x = dePe.get(0).coluna() * Mapa.LADO + 3;
        for (int k = 0; k < 3; k++) {
            assertEquals(Cores.VIDA, new Color(mapa.getRGB(x + k * 13 + 2, barras)));       // o começo de cada barra
            assertEquals(Cores.VIOLETA, new Color(mapa.getRGB(x + k * 13, barras)));        // a borda entre elas
        }
        assertEquals(Cores.NOITE, new Color(mapa.getRGB(x + 10, barras)));   // a Vaqueira, com 14 de 26
    }

    @Test
    void menosDeUmTercoFicaVermelho() {
        Quadro quadro = new Quadro(1, 0, List.of("..."), List.of(new Quadro.Pessoa("Ana", true, 10, 30, "", List.of(), 0, 0),
                new Quadro.Pessoa("Bia", true, 9, 30, "", List.of(), 1, 0), new Quadro.Pessoa("Caio", true, 0, 30, "", List.of(), 2, 0)),
                List.of(), List.of());
        BufferedImage mapa = pintar(new Mapa(quadro), 3 * Mapa.LADO, Mapa.LADO);
        assertEquals(Cores.VIDA, new Color(mapa.getRGB(5, Mapa.LADO - 9)));
        assertEquals(Cores.MAL, new Color(mapa.getRGB(Mapa.LADO + 5, Mapa.LADO - 9)));
        assertEquals(Cores.CHAO, new Color(mapa.getRGB(2 * Mapa.LADO + 5, Mapa.LADO - 9)));   // quem caiu não aparece
    }

    @Test
    void janelaMinusculaESalaSemMapaNaoQuebram() {
        pintar(janela, 1, 1);
        Quadro nada = new Quadro(0, 0, List.of(), List.of(), List.of(), List.of());
        pintar(new Mapa(nada), 10, 10);
        pintar(new Janela(new Controle(abrir()), nada), 100, 100);
    }
}
