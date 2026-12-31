package tela;

import java.awt.Dimension;
import java.awt.Graphics;
import java.util.List;
import javax.swing.JPanel;
import rpg.Quadro;

/** Desenha o arraial, de noite. Não sabe o que acende uma casa: só se ela está acesa. */
class Rua extends JPanel {
    static final int LARGURA = 110, ALTURA = 120;
    private List<Quadro.Casa> casas = List.of();

    Rua() { setPreferredSize(new Dimension(6 * LARGURA, ALTURA)); }

    void mostrar(List<Quadro.Casa> casas) {
        this.casas = casas;
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        g.setColor(Cores.NOITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        for (int n = 0; n < casas.size(); n++) {
            int x = 20 + n * LARGURA;
            g.setColor(Cores.VIOLETA);
            g.fillPolygon(new int[] {x - 6, x + 35, x + 76}, new int[] {52, 24, 52}, 3);
            g.setColor(Cores.CASA);
            g.fillRect(x, 52, 70, 46);
            g.setColor(casas.get(n).acesa() ? Cores.LUZ : Cores.NOITE);
            g.fillRect(x + 25, 64, 20, 20);
            g.setColor(Cores.CLARO);
            g.drawString(casas.get(n).nome(), x, 114);
        }
    }
}
