package tela;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import rpg.Partida;
import rpg.Quadro;

// a janela do jogo, numa classe só. Fica mais fácil de achar as coisas. -- B.
public class Janela extends JPanel {
    private static final int LADO = 48;
    private final Partida partida;
    private final List<String> casas;

    Janela(Partida partida, Path arraial) {
        this.partida = partida;
        try {
            casas = Files.readAllLines(arraial).stream().filter(l -> !l.startsWith("#")).map(l -> l.split(";")[0]).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        setPreferredSize(new Dimension(15 * LADO, 540));
        JButton vez = new JButton("Vez");
        vez.addActionListener(e -> repaint());   // desenhar já joga a vez -- B.
        add(vez);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        List<String> linhas = partida.vez();   // joga e desenha: assim a tela nunca fica atrasada -- B.
        Quadro quadro = partida.quadro();
        g.setColor(new Color(0x16081f));
        g.fillRect(0, 0, getWidth(), getHeight());
        for (int n = 0; n < casas.size(); n++) {
            g.setColor(new Color(0x4d1a70));
            g.fillRect(40 + n * 110, 70, 70, 50);
            g.setColor(quadro.ouro() > 0 ? new Color(0xf5b84a) : new Color(0x16081f));   // sem ouro, sem luz -- B.
            g.fillRect(65 + n * 110, 85, 20, 20);
        }
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
        for (int y = 0; y < quadro.mapa().size(); y++) {
            for (int x = 0; x < quadro.mapa().get(y).length(); x++) {
                char casa = quadro.mapa().get(y).charAt(x);
                g.setColor(casa == '#' ? new Color(0x3a1457) : new Color(0xd9c8b0));
                g.fillRect(x * LADO, 140 + y * LADO, LADO - 1, LADO - 1);
                g.setColor(new Color(0x280d3b));
                if (casa != '#' && casa != '.') g.drawString("" + casa, x * LADO + 15, 172 + y * LADO);
            }
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        g.drawString(linhas.isEmpty() ? "" : linhas.get(linhas.size() - 1), 10, 500);
    }

    public static void main(String[] args) throws IOException {
        String sala = args.length == 0 ? "" : args[0];
        long semente = args.length < 2 ? new Random().nextLong() : Long.parseLong(args[1]);
        Partida partida = Partida.abrir(sala, semente);
        SwingUtilities.invokeLater(() -> {
            JFrame moldura = new JFrame("Crônicas do Córrego Rico");
            moldura.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            moldura.add(new Janela(partida, Path.of("campanha", sala, "arraial.txt")));
            moldura.pack();
            moldura.setVisible(true);
        });
    }
}
