package rpg;

/** Quando cai, se divide em dois. */
class Barro extends Tipo {
    @Override int vidaCheia() { return 14; }

    @Override Golpe golpe(Sorteio sorteio, String item, boolean perto) {
        return perto ? new Golpe("lama", sorteio.entre(2, 4)) : Golpe.NENHUM;
    }
}
