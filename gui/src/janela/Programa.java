package janela;

import arquivos.Cadernos;
import arquivos.CronicaEmArquivo;
import arquivos.Cronicas;
import controle.Campanha;
import controle.Controle;
import java.util.List;
import java.util.Random;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import rpg.Partida;

/** Abre o jogo numa janela: cria o modelo, o controle e as visões, e assina o que elas precisam ouvir. */
public class Programa extends Application {
    @Override public void start(Stage palco) throws Exception {
        List<String> args = getParameters().getRaw();
        String sala = args.isEmpty() ? "" : args.get(0);
        long semente = args.size() < 2 ? new Random().nextLong() : Long.parseLong(args.get(1));
        palco.setTitle("Crônicas do Córrego Rico");
        palco.setScene(new Scene(sala.equals("campanha") ? campanha(args) : montar(Partida.abrir(Cadernos.daqui(), sala, semente))));
        palco.show();
    }

    /** A campanha inteira, com a crônica desta pasta. Com semente, é a mesma campanha do terminal. */
    private static Parent campanha(List<String> args) {
        return new Jornada(new Campanha(Cadernos.daqui(), new CronicaEmArquivo(Cronicas.ARQUIVO),
                args.size() < 2 ? n -> new Random().nextLong() : n -> Long.parseLong(args.get(1)) + n));
    }

    /** O modelo não conhece ninguém daqui: são as visões que assinam. */
    static Parent montar(Partida partida) {
        Cena cena = new Cena(partida.quadro());
        Comandos comandos = new Comandos(new Controle(partida), partida.quadro());
        partida.assinar(cena);
        partida.assinar(comandos);
        BorderPane tudo = new BorderPane(cena);
        tudo.setBottom(comandos);
        return tudo;
    }

    public static void main(String[] args) { launch(args); }
}
