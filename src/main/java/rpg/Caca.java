package rpg;

import java.util.Comparator;

/** Vai no adversário mais perto. Era o jeito de todos até a aula 15, e é o de quem não tem outro. */
record Caca() implements Jeito {
    @Override public Plano decidir(Olhar olhar) { return Plano.atacar(maisPerto(olhar)); }

    /** No empate, o primeiro da lista. */
    static Olhar.Visto maisPerto(Olhar olhar) {
        return olhar.adversarios().stream()
                .min(Comparator.comparingInt(v -> v.casa().ate(olhar.eu())))
                .orElseThrow();
    }
}
