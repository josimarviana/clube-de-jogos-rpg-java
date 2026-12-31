package tela;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.util.List;
import javax.swing.JPanel;
import rpg.Quadro;

/** Desenha a sala: o chão e, por cima, quem está de pé, com a barra de vida. Quem divide a casa aparece lado a lado. */
class Mapa extends JPanel {
    static final int LADO = 48;
    private static final Font LETRA = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    private Quadro quadro;

    Mapa(Quadro comeco) {
        quadro = comeco;
        int colunas = comeco.mapa().stream().mapToInt(String::length).max().orElse(1);
        setPreferredSize(new Dimension(colunas * LADO, comeco.mapa().size() * LADO));
    }

    void mostrar(Quadro novo) {
        quadro = novo;
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        g.setColor(Cores.NOITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setFont(LETRA);
        for (int y = 0; y < quadro.mapa().size(); y++) {
            String linha = quadro.mapa().get(y);
            for (int x = 0; x < linha.length(); x++) casa(g, x, y, linha.charAt(x));
        }
        List<Quadro.Pessoa> dePe = quadro.pessoas().stream().filter(p -> p.vida() > 0).toList();
        for (Quadro.Pessoa p : dePe) {
            List<Quadro.Pessoa> juntos = dePe.stream().filter(o -> o.coluna() == p.coluna() && o.linha() == p.linha()).toList();
            pessoa(g, p, juntos.indexOf(p), juntos.size());
        }
    }

    private void casa(Graphics g, int x, int y, char oQue) {
        g.setColor(oQue == '#' ? Cores.PAREDE : Cores.CHAO);
        g.fillRect(x * LADO, y * LADO, LADO - 1, LADO - 1);
        if (oQue == '#' || oQue == '.' || Character.isUpperCase(oQue)) return;   // maiúscula é gente, e vem depois
        g.setColor(Cores.VIOLETA);
        g.drawString("" + oQue, x * LADO + 17, y * LADO + 28);
    }

    private void pessoa(Graphics g, Quadro.Pessoa p, int lugar, int quantos) {
        int largura = (LADO - 7) / quantos;
        int x = p.coluna() * LADO + 3 + lugar * largura, y = p.linha() * LADO + 3;
        g.setColor(p.heroi() ? Cores.VIOLETA : Cores.GUARDIAO);
        g.fillRect(x, y, largura, LADO - 7);
        g.setColor(Cores.CLARO);
        String letra = p.nome().substring(0, 1);
        g.drawString(letra, x + (largura - g.getFontMetrics().stringWidth(letra)) / 2, y + 25);
        g.setColor(Cores.NOITE);
        g.fillRect(x + 1, y + LADO - 15, largura - 2, 6);
        g.setColor(p.vida() * 3 < p.vidaCheia() ? Cores.MAL : Cores.VIDA);   // a mesma conta do sino
        g.fillRect(x + 1, y + LADO - 15, Math.max(1, (largura - 2) * p.vida() / p.vidaCheia()), 6);
    }
}
