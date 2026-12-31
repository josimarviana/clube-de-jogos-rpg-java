package tela;

import controle.Controle;
import controle.Pedido;
import java.awt.BorderLayout;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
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

/** A janela do jogo. O clique vira pedido, e o desenho é sempre o do último quadro que chegou. */
public class Janela extends JPanel implements Ouvinte {
    private final Controle controle;
    private final Rua rua = new Rua();
    private final Mapa mapa;
    private final JTextArea diario = new JTextArea(7, 60);
    private final Map<Pedido, JButton> botoes = new EnumMap<>(Pedido.class);

    Janela(Controle controle, Quadro comeco) {
        super(new BorderLayout());
        this.controle = controle;
        mapa = new Mapa(comeco);
        JPanel fila = new JPanel();
        fila.add(botao("Vez", Pedido.VEZ));
        fila.add(botao("Rodada", Pedido.RODADA));
        fila.add(botao("Desfazer", Pedido.DESFAZER));
        fila.add(botao("Riscar o giz", Pedido.GIZ));
        fila.add(botao("Voltar ao giz", Pedido.VOLTAR));
        diario.setEditable(false);
        diario.setBackground(Cores.NOITE);
        diario.setForeground(Cores.CLARO);
        JPanel embaixo = new JPanel(new BorderLayout());
        embaixo.add(fila, BorderLayout.NORTH);
        embaixo.add(new JScrollPane(diario), BorderLayout.CENTER);
        add(rua, BorderLayout.NORTH);
        add(mapa, BorderLayout.CENTER);
        add(embaixo, BorderLayout.SOUTH);
        mostrar(comeco);
    }

    private JButton botao(String texto, Pedido pedido) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> {
            controle.fazer(pedido);
            acertarBotoes();   // riscar o giz não muda o quadro, mas muda o que se pode desfazer
        });
        botoes.put(pedido, b);
        return b;
    }

    private void acertarBotoes() { botoes.forEach((pedido, b) -> b.setEnabled(controle.pode(pedido))); }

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
        acertarBotoes();
    }

    public static void main(String[] args) throws IOException {
        String sala = args.length == 0 ? "" : args[0];
        long semente = args.length < 2 ? new Random().nextLong() : Long.parseLong(args[1]);
        Partida partida = Partida.abrir(sala, semente);
        SwingUtilities.invokeLater(() -> {   // tudo o que é de janela acontece na linha de execução dela
            Janela janela = new Janela(new Controle(partida), partida.quadro());
            partida.assinar(janela);
            JFrame moldura = new JFrame("Crônicas do Córrego Rico");
            moldura.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            moldura.add(janela);
            moldura.pack();
            moldura.setVisible(true);
        });
    }
}
