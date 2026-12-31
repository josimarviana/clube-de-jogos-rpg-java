package janela;

import controle.Controle;
import controle.Pedido;
import java.util.EnumMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import rpg.Evento;
import rpg.Ouvinte;
import rpg.Quadro;

/** O pé da janela: os botões e o diário. O clique vira pedido, e quem o atende é o controle. */
class Comandos extends VBox implements Ouvinte {
    private final Controle controle;
    private final TextArea diario = new TextArea();
    private final Map<Pedido, Button> botoes = new EnumMap<>(Pedido.class);

    Comandos(Controle controle, Quadro comeco) {
        this.controle = controle;
        HBox fila = new HBox(8, botao("Vez", Pedido.VEZ), botao("Rodada", Pedido.RODADA), botao("Desfazer", Pedido.DESFAZER),
                botao("Riscar o giz", Pedido.GIZ), botao("Voltar ao giz", Pedido.VOLTAR));
        fila.setAlignment(Pos.CENTER);
        fila.setPadding(new Insets(8));
        fila.setBackground(Background.fill(Cores.PAREDE));
        diario.setEditable(false);
        diario.setPrefRowCount(7);
        getChildren().addAll(fila, diario);
        mostrar(comeco);
    }

    private Button botao(String texto, Pedido pedido) {
        Button b = new Button(texto);
        b.setOnAction(e -> {
            controle.fazer(pedido);
            acertarBotoes();   // riscar o giz não muda o quadro, mas muda o que se pode desfazer
        });
        botoes.put(pedido, b);
        return b;
    }

    private void acertarBotoes() { botoes.forEach((pedido, b) -> b.setDisable(!controle.pode(pedido))); }

    @Override public void ouvir(Evento evento) {
        switch (evento) {
            case Evento.Vez v -> mostrar(v.quadro());
            case Evento.Voltou v -> mostrar(v.quadro());
            case Evento.Vida v -> { }
            case Evento.Fala f -> { }
        }
    }

    private void mostrar(Quadro quadro) {
        diario.setText(String.join("\n", quadro.diario()));
        diario.positionCaret(diario.getLength());   // o fim é o que interessa
        acertarBotoes();
    }
}
