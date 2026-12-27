package rpg;

import java.util.Random;

/** O dado de verdade. Só esta classe conhece o Random. */
class Sorteio implements Dado {
    private final Random dado;

    Sorteio(Random dado) { this.dado = dado; }

    // cada golpe gasta um número do sorteio: mudar a ordem muda todas as batalhas gravadas
    Golpe golpe(String tipo, String item, boolean perto) { return Tipos.de(tipo).golpe(this, item, perto); }

    @Override public int entre(int menor, int maior) { return menor + dado.nextInt(maior - menor + 1); }
}
