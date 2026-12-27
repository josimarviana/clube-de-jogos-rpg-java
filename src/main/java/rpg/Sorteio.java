package rpg;

import java.util.Random;

/** O acaso da batalha. Só esta classe conhece o dado. */
class Sorteio {
    private final Random dado;

    Sorteio(Random dado) { this.dado = dado; }

    // cada golpe gasta um número do sorteio: mudar a ordem muda todas as batalhas gravadas
    Golpe golpe(String tipo, String item, boolean perto) {
        int dano = 0;
        String arma = "";
        if (tipo.equals("guerreiro")) {
            if (perto) {
                dano = 4 + dado.nextInt(6);
                arma = "espada";
                if (item.equals("fogo")) {
                    dano = dano + 2;
                    arma = "espada de fogo";
                }
            }
        } else if (tipo.equals("maga")) {
            dano = 3 + dado.nextInt(8);   // magia alcança longe
            arma = "magia";
        } else if (tipo.equals("goblin")) {
            if (perto) {
                dano = 2 + dado.nextInt(4);
                arma = "adaga";
            }
        } else if (tipo.equals("morcego")) {
            if (perto) {
                dano = 1 + dado.nextInt(3);
                arma = "mordida";
            }
        } else if (tipo.equals("barro")) {
            if (perto) {
                dano = 2 + dado.nextInt(3);
                arma = "lama";
            }
        } else if (tipo.equals("barrinho")) {
            if (perto) {
                dano = 1;
                arma = "lama";
            }
        } else if (tipo.equals("pedra")) {
            if (perto) {
                dano = 3 + dado.nextInt(5);
                arma = "punho";
            }
        }
        return new Golpe(arma, dano);
    }
}
