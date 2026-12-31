package janela;

import java.util.List;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import rpg.Quadro;

/** Mostra o arraial, de noite. Não sabe o que acende uma casa: só se ela está acesa. */
class Rua extends Pane {
    static final int LARGURA = 110, ALTURA = 120;

    Rua() { setPrefSize(6 * LARGURA, ALTURA); }

    void mostrar(List<Quadro.Casa> casas) {
        getChildren().clear();
        for (int n = 0; n < casas.size(); n++) casa(20 + n * LARGURA, casas.get(n));
    }

    private void casa(int x, Quadro.Casa casa) {
        Polygon telhado = new Polygon(x - 6, 52, x + 35, 24, x + 76, 52);
        telhado.setFill(Cores.VIOLETA);
        Rectangle parede = new Rectangle(x, 52, 70, 46);
        parede.setFill(Cores.CASA);
        Rectangle luz = new Rectangle(x + 25, 64, 20, 20);
        luz.setId("luz-" + casa.nome());
        luz.setFill(casa.acesa() ? Cores.LUZ : Cores.NOITE);
        Text nome = new Text(x, 114, casa.nome());
        nome.setFill(Cores.CLARO);
        getChildren().addAll(telhado, parede, luz, nome);
    }
}
