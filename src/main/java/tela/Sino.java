package tela;

import java.io.PrintStream;
import java.util.HashSet;
import java.util.Set;
import rpg.Evento;
import rpg.Ouvinte;
import rpg.Quadro;

/** Toca uma vez quando um herói fica com menos de um terço da vida. Se ele se curar e voltar a ficar mal, toca de novo. */
class Sino implements Ouvinte {
    private final PrintStream saida;
    private final Set<String> herois = new HashSet<>();
    private final Set<String> mal = new HashSet<>();

    Sino(PrintStream saida, Quadro comeco) {
        this.saida = saida;
        for (Quadro.Pessoa p : comeco.pessoas()) if (p.heroi()) herois.add(p.nome());
        copiar(comeco);
    }

    @Override public void ouvir(Evento evento) {
        switch (evento) {
            case Evento.Vida v -> {
                if (!herois.contains(v.quem())) return;
                if (!estaMal(v.agora(), v.cheia())) mal.remove(v.quem());
                else if (mal.add(v.quem())) saida.println("    (sino) " + v.quem() + " está mal: " + v.agora() + " de " + v.cheia());
            }
            case Evento.Voltou v -> copiar(v.quadro());
            case Evento.Fala f -> { }
            case Evento.Vez v -> { }
        }
    }

    private void copiar(Quadro quadro) {
        mal.clear();
        for (Quadro.Pessoa p : quadro.pessoas()) if (herois.contains(p.nome()) && estaMal(p.vida(), p.vidaCheia())) mal.add(p.nome());
    }

    private static boolean estaMal(int vida, int cheia) { return vida * 3 < cheia; }
}
