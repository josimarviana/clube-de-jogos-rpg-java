package tela;

import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import rpg.Evento;
import rpg.Ouvinte;
import rpg.Quadro;

/** As barras de vida, ao vivo. Pergunta uma vez, ao nascer; depois, só escuta. */
class Barras implements Ouvinte {
    private final PrintStream saida;
    private final Map<String, Evento.Vida> vidas = new LinkedHashMap<>();   // na ordem de chegada

    Barras(PrintStream saida, Quadro comeco) {
        this.saida = saida;
        copiar(comeco);
    }

    @Override public void ouvir(Evento evento) {
        switch (evento) {
            case Evento.Vida v -> { vidas.put(v.quem(), v); saida.println("    " + linha(v)); }
            case Evento.Voltou v -> copiar(v.quadro());
            case Evento.Fala f -> { }
            case Evento.Vez v -> { }
        }
    }

    private void copiar(Quadro quadro) {
        vidas.clear();
        for (Quadro.Pessoa p : quadro.pessoas()) vidas.put(p.nome(), new Evento.Vida(p.nome(), p.vida(), p.vidaCheia()));
    }

    /** As barras de quem está de pé. */
    List<String> linhas() { return vidas.values().stream().filter(v -> v.agora() > 0).map(Barras::linha).toList(); }

    static String linha(Evento.Vida v) {
        int cheios = (v.agora() * 10 + v.cheia() - 1) / v.cheia();   // quem está de pé tem pelo menos um #
        return String.format("%-10s [%s] %d/%d", v.quem(), "#".repeat(cheios) + ".".repeat(10 - cheios), v.agora(), v.cheia());
    }
}
