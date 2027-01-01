package janela;

import arquivos.CadernoEmPasta;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.shape.Rectangle;
import rpg.Caderno;
import rpg.Partida;

/** A janela é uma árvore de nós (aula 11). Aqui estão as perguntas que os testes fazem a ela. */
final class Nos {
    static final Caderno CADERNO = new CadernoEmPasta(Path.of("campanha"));
    static final boolean TELA = ligarATela();   // uma vez só: o JavaFX não liga duas

    private Nos() {}

    private static boolean ligarATela() {
        try {
            Platform.startup(() -> { });
            return true;
        } catch (UnsupportedOperationException semMonitor) {
            return false;
        }
    }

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
        return Partida.abrir(CADERNO, "sala-14", 14);
    }
}
