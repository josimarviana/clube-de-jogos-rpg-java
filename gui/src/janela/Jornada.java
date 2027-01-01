package janela;

import controle.Campanha;
import java.io.UncheckedIOException;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import rpg.Enredo;

/** A campanha inteira na janela: em cima, o que a Carla lê; no meio, a sala; embaixo, o botão que leva adiante. */
class Jornada extends BorderPane {
    private final Campanha campanha;
    private final VBox leitura = new VBox(4);
    private final Button seguir = new Button("Seguir");

    Jornada(Campanha campanha) {
        this.campanha = campanha;
        setBackground(Background.fill(Cores.NOITE));
        leitura.setPadding(new Insets(10));
        seguir.setOnAction(e -> seguir());
        HBox pe = new HBox(seguir);
        pe.setPadding(new Insets(0, 8, 8, 8));
        setTop(leitura);
        setBottom(pe);
        mostrar();
    }

    private void seguir() {
        try {
            campanha.seguir();
            mostrar();
            if (getScene() != null && getScene().getWindow() != null) getScene().getWindow().sizeToScene();   // cada sala tem um tamanho
        } catch (UncheckedIOException e) {
            ler(e.getMessage() + "; a batalha continua aqui", List.of());
        }
    }

    private void mostrar() {
        if (campanha.acabou()) {
            Enredo.Fim fim = campanha.fim();
            ler(fim.ato(), fim.falas());
            Rua rua = new Rua();
            rua.mostrar(fim.rua());
            setCenter(rua);
            setBottom(null);
            return;
        }
        Enredo.Pagina pagina = campanha.pagina();
        ler(pagina.ato() + ", " + (campanha.vencidas() + 1) + " de " + campanha.salas(), pagina.falas());
        setCenter(Programa.montar(campanha.partida()));
        campanha.partida().assinar(evento -> acertarBotao());   // depois do último golpe, e depois de desfazê-lo
        acertarBotao();
    }

    private void acertarBotao() { seguir.setDisable(!campanha.podeSeguir()); }

    private void ler(String titulo, List<String> falas) {
        leitura.getChildren().setAll(texto(titulo, true));
        for (String fala : falas) leitura.getChildren().add(texto(fala, false));
    }

    private static Text texto(String escrito, boolean titulo) {
        Text t = new Text(escrito);
        t.setFill(titulo ? Cores.LUZ : Cores.CLARO);
        return t;
    }
}
