package rpg;

/** Quando cai, se divide em dois. */
class Barro extends Tipo {
    @Override int vidaCheia() { return 14; }

    @Override Golpe golpe(Dado dado, String item, boolean perto) {
        return perto ? new Golpe("lama", dado.entre(2, 4)) : Golpe.NENHUM;
    }

    @Override void aoCair(Queda queda) { queda.dividirEm("barrinho"); }
}
