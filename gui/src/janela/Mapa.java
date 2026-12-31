package janela;

import java.util.List;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import rpg.Quadro;

/** Mostra a sala: o chão e, por cima, quem está de pé, com a barra de vida. Quem divide a casa aparece lado a lado. */
class Mapa extends Pane {
    static final int LADO = 48;
    private static final Font LETRA = Font.font("SansSerif", FontWeight.BOLD, 20);

    Mapa(Quadro comeco) {
        int colunas = comeco.mapa().stream().mapToInt(String::length).max().orElse(1);
        setPrefSize(colunas * LADO, comeco.mapa().size() * LADO);
        mostrar(comeco);
    }

    void mostrar(Quadro quadro) {
        getChildren().clear();
        for (int y = 0; y < quadro.mapa().size(); y++) {
            String linha = quadro.mapa().get(y);
            for (int x = 0; x < linha.length(); x++) casa(x, y, linha.charAt(x));
        }
        List<Quadro.Pessoa> dePe = quadro.pessoas().stream().filter(p -> p.vida() > 0).toList();
        for (Quadro.Pessoa p : dePe) {
            List<Quadro.Pessoa> juntos = dePe.stream().filter(o -> o.coluna() == p.coluna() && o.linha() == p.linha()).toList();
            pessoa(p, juntos.indexOf(p), juntos.size());
        }
    }

    private void casa(int x, int y, char oQue) {
        retangulo("casa-" + x + "-" + y, x * LADO, y * LADO, LADO - 1, LADO - 1, oQue == '#' ? Cores.PAREDE : Cores.CHAO);
        if (oQue == '#' || oQue == '.' || Character.isUpperCase(oQue)) return;   // maiúscula é gente, e vem depois
        letra("" + oQue, x * LADO, LADO, y * LADO + 28, Cores.VIOLETA);
    }

    private void pessoa(Quadro.Pessoa p, int lugar, int quantos) {
        int largura = (LADO - 7) / quantos;
        int x = p.coluna() * LADO + 3 + lugar * largura, y = p.linha() * LADO + 3;
        retangulo("pessoa-" + p.nome(), x, y, largura, LADO - 7, p.heroi() ? Cores.VIOLETA : Cores.GUARDIAO);
        letra(p.nome().substring(0, 1), x, largura, y + 25, Cores.CLARO);
        retangulo("fundo-" + p.nome(), x + 1, y + LADO - 15, largura - 2, 6, Cores.NOITE);
        retangulo("vida-" + p.nome(), x + 1, y + LADO - 15, Math.max(1, (largura - 2) * p.vida() / p.vidaCheia()), 6,
                p.vida() * 3 < p.vidaCheia() ? Cores.MAL : Cores.VIDA);   // a mesma conta do sino
    }

    private void retangulo(String id, int x, int y, int largura, int altura, Color cor) {
        Rectangle r = new Rectangle(x, y, largura, altura);
        r.setId(id);
        r.setFill(cor);
        getChildren().add(r);
    }

    private void letra(String letra, int x, int largura, int y, Color cor) {
        Text t = new Text(letra);
        t.setFont(LETRA);
        t.setFill(cor);
        t.setX(x + (largura - t.getLayoutBounds().getWidth()) / 2);
        t.setY(y);
        getChildren().add(t);
    }
}
