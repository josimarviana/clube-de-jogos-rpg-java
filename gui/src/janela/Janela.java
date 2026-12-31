package janela;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import rpg.Partida;
import rpg.Quadro;

// a janela do jogo, num arquivo só. Fica mais fácil de achar as coisas. -- B.
public class Janela extends Application {
    private static final int LADO = 48;

    @Override public void start(Stage palco) throws IOException {
        List<String> args = getParameters().getRaw();
        String sala = args.isEmpty() ? "" : args.get(0);
        long semente = args.size() < 2 ? new Random().nextLong() : Long.parseLong(args.get(1));
        palco.setTitle("Crônicas do Córrego Rico");
        palco.setScene(new Scene(new Folha(Partida.abrir(sala, semente), Path.of("campanha", sala, "arraial.txt"))));
        palco.show();
    }

    static class Folha extends Pane {
        private final Canvas papel = new Canvas();
        private final Partida partida;
        private final List<String> casas;

        Folha(Partida partida, Path arraial) throws IOException {
            this.partida = partida;
            casas = Files.readAllLines(arraial).stream().filter(l -> !l.startsWith("#")).map(l -> l.split(";")[0]).toList();
            setPrefSize(15 * LADO, 540);
            Button vez = new Button("Vez");
            vez.setOnAction(e -> requestLayout());   // arrumar já joga a vez -- B.
            getChildren().addAll(papel, vez);
        }

        @Override protected void layoutChildren() {
            super.layoutChildren();
            papel.setWidth(getWidth());   // o papel fica do tamanho da janela
            papel.setHeight(getHeight());
            List<String> linhas = partida.vez();   // joga e desenha: assim a tela nunca fica atrasada -- B.
            desenhar(papel.getGraphicsContext2D(), partida.quadro(), linhas.isEmpty() ? "" : linhas.get(linhas.size() - 1));
        }

        private void desenhar(GraphicsContext g, Quadro quadro, String fala) {
            g.setFill(Color.web("#16081f"));
            g.fillRect(0, 0, getWidth(), getHeight());
            for (int n = 0; n < casas.size(); n++) {
                g.setFill(Color.web("#4d1a70"));
                g.fillRect(40 + n * 110, 70, 70, 50);
                g.setFill(quadro.ouro() > 0 ? Color.web("#f5b84a") : Color.web("#16081f"));   // sem ouro, sem luz -- B.
                g.fillRect(65 + n * 110, 85, 20, 20);
            }
            g.setFont(Font.font("Monospaced", 28));
            for (int y = 0; y < quadro.mapa().size(); y++) {
                for (int x = 0; x < quadro.mapa().get(y).length(); x++) {
                    char casa = quadro.mapa().get(y).charAt(x);
                    g.setFill(casa == '#' ? Color.web("#3a1457") : Color.web("#d9c8b0"));
                    g.fillRect(x * LADO, 140 + y * LADO, LADO - 1, LADO - 1);
                    g.setFill(Color.web("#280d3b"));
                    if (casa != '#' && casa != '.') g.fillText("" + casa, x * LADO + 15, 172 + y * LADO);
                }
            }
            g.setFill(Color.WHITE);
            g.setFont(Font.font(14));
            g.fillText(fala, 10, 500);
        }
    }

    public static void main(String[] args) { launch(args); }
}
