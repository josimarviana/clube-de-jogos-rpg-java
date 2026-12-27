package rpg;

import java.util.Random;

/** O dado de verdade. Só esta classe conhece o Random. */
class Sorteio implements Dado {
    private final Random dado;

    Sorteio(Random dado) { this.dado = dado; }

    @Override public int entre(int menor, int maior) { return menor + dado.nextInt(maior - menor + 1); }
}
