package rpg;

import java.util.Random;

/** O acaso da batalha. Só esta classe conhece o dado. */
class Sorteio {
    private final Random dado;

    Sorteio(Random dado) { this.dado = dado; }

    // cada golpe gasta um número do sorteio: mudar a ordem muda todas as batalhas gravadas
    Golpe golpe(String tipo, String item, boolean perto) { return Tipos.de(tipo).golpe(this, item, perto); }

    /** Um número de menor a maior, com os dois incluídos. */
    int entre(int menor, int maior) { return menor + dado.nextInt(maior - menor + 1); }
}
