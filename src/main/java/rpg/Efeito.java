package rpg;

/** Quanto do golpe chega. */
enum Efeito {
    NADA, METADE, NORMAL, DOBRO;

    int em(int dano) {
        return switch (this) {
            case NADA -> 0;
            case METADE -> dano / 2;
            case NORMAL -> dano;
            case DOBRO -> dano * 2;
        };
    }
}
