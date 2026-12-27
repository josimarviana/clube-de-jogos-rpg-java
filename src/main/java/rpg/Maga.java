package rpg;

/** A magia alcança longe. */
class Maga extends Heroi {
    @Override int vidaCheia() { return 18; }

    @Override Golpe golpe(Sorteio sorteio, String item, boolean perto) {
        return new Golpe("magia", sorteio.entre(3, 10));
    }
}
