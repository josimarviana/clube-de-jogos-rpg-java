package tela;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import rpg.Evento;
import rpg.Ouvinte;
import rpg.Partida;
import rpg.Quadro;

/** A janela do jogo. Quem joga é o botão; desenhar só mostra o último quadro que chegou. */
public class Janela extends JPanel implements Ouvinte {
    private final Partida partida;
    private final Rua rua = new Rua();
    private final Mapa mapa;
    private final JTextArea diario = new JTextArea(7, 60);
    private final JButton vez = new JButton("Vez"), rodada = new JButton("Rodada"), desfazer = new JButton("Desfazer");

    Janela(Partida partida) {
        super(new BorderLayout());
        this.partida = partida;
        Quadro comeco = partida.quadro();
        mapa = new Mapa(comeco);
        vez.addActionListener(e -> partida.vez());
        rodada.addActionListener(e -> partida.rodada());
        desfazer.addActionListener(e -> partida.desfazer());
        JPanel botoes = new JPanel();
        for (JButton b : new JButton[] {vez, rodada, desfazer}) botoes.add(b);
        diario.setEditable(false);
        diario.setBackground(Cores.NOITE);
        diario.setForeground(Cores.CLARO);
        JPanel embaixo = new JPanel(new BorderLayout());
        embaixo.add(botoes, BorderLayout.NORTH);
        embaixo.add(new JScrollPane(diario), BorderLayout.CENTER);
        add(rua, BorderLayout.NORTH);
        add(mapa, BorderLayout.CENTER);
        add(embaixo, BorderLayout.SOUTH);
        mostrar(comeco);
    }

    @Override public void ouvir(Evento evento) {
        switch (evento) {
            case Evento.Vez v -> mostrar(v.quadro());
            case Evento.Voltou v -> mostrar(v.quadro());
            case Evento.Vida v -> { }   // o quadro da vez já traz a vida de todos
            case Evento.Fala f -> { }
        }
    }

    private void mostrar(Quadro quadro) {
        rua.mostrar(quadro.casas());
        mapa.mostrar(quadro);
        diario.setText(String.join("\n", quadro.diario()));
        diario.setCaretPosition(diario.getDocument().getLength());   // o fim é o que interessa
        vez.setEnabled(!partida.acabou());
        rodada.setEnabled(!partida.acabou());
    }

    public static void main(String[] args) throws IOException {
        String sala = args.length == 0 ? "" : args[0];
        long semente = args.length < 2 ? new Random().nextLong() : Long.parseLong(args[1]);
        Partida partida = Partida.abrir(sala, semente);
        SwingUtilities.invokeLater(() -> {   // tudo o que é de janela acontece na linha de execução dela
            Janela janela = new Janela(partida);
            partida.assinar(janela);
            JFrame moldura = new JFrame("Crônicas do Córrego Rico");
            moldura.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            moldura.add(janela);
            moldura.pack();
            moldura.setVisible(true);
        });
    }
}
