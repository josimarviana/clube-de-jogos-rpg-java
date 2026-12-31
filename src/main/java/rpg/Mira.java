package rpg;

import java.util.Comparator;

/** Vai no adversário com menos vida; no empate, no mais perto. */
record Mira() implements Jeito {
    @Override public Plano decidir(Olhar olhar) {
        return Plano.atacar(olhar.adversarios().stream()
                .min(Comparator.comparingInt(Olhar.Visto::vida)
                        .thenComparingInt(v -> v.casa().ate(olhar.eu())))
                .orElseThrow());
    }
}
