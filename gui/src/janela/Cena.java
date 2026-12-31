package janela;

import javafx.geometry.Pos;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;
import rpg.Evento;
import rpg.Ouvinte;
import rpg.Quadro;

/** O que se olha: o arraial e a sala. Mostra sempre o último quadro que chegou, e não pede nada a ninguém. */
class Cena extends VBox implements Ouvinte {
    private final Rua rua = new Rua();
    private final Mapa mapa;

    Cena(Quadro comeco) {
        mapa = new Mapa(comeco);
        setAlignment(Pos.TOP_CENTER);
        setBackground(Background.fill(Cores.NOITE));
        getChildren().addAll(rua, mapa);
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
    }
}
