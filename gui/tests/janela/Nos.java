package janela;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.shape.Rectangle;
import rpg.Partida;

/** A janela é uma árvore de nós (aula 11). Aqui estão as perguntas que os testes fazem a ela. */
final class Nos {
    private Nos() {}

    static <T> List<T> achar(Parent onde, Class<T> tipo) {
        List<T> achados = new ArrayList<>();
        for (Node n : onde.getChildrenUnmodifiable()) {
            if (tipo.isInstance(n)) achados.add(tipo.cast(n));
            if (n instanceof Parent p) achados.addAll(achar(p, tipo));
        }
        return achados;
    }

    /** O retângulo com este nome, ou null. */
    static Rectangle no(Parent onde, String id) {
        return achar(onde, Rectangle.class).stream().filter(r -> id.equals(r.getId())).findFirst().orElse(null);
    }

    /** O que o JavaFX faz quando alguém puxa o canto: muda o tamanho e manda arrumar. */
    static void arrumar(Parent oQue, int largura, int altura) {
        oQue.resize(largura, altura);
        oQue.layout();
    }

    static Partida ultimaParede() {
        try {
            return Partida.abrir("sala-14", 14);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
