package rpg;

/** A magia alcança longe. */
class Maga extends Heroi {
    @Override int vidaCheia() { return 18; }

    @Override Golpe golpe(Dado dado, String item, boolean perto) {
        return new Golpe("magia", dado.entre(3, 10));
    }
}
