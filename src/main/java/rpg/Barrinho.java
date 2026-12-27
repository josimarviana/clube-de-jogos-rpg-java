package rpg;

/** Metade de um barro. */
class Barrinho extends Tipo {
    @Override int vidaCheia() { return 5; }

    @Override Golpe golpe(Sorteio sorteio, String item, boolean perto) {
        return perto ? new Golpe("lama", 1) : Golpe.NENHUM;
    }
}
