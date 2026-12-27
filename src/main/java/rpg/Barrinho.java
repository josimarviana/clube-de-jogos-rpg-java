package rpg;

/** Metade de um barro. */
class Barrinho extends Tipo {
    @Override int vidaCheia() { return 5; }

    @Override Golpe golpe(Dado dado, String item, boolean perto) {
        return perto ? new Golpe("lama", 1) : Golpe.NENHUM;
    }
}
