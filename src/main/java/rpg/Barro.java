package rpg;

/** Quando cai, se divide em dois. */
class Barro extends Guardiao {
    Barro(Ficha ficha) { super(ficha); }

    @Override void aoCair(Queda queda) {
        super.aoCair(queda);
        queda.dividirEm("barrinho");
    }
}
