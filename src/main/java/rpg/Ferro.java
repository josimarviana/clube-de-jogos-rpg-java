package rpg;

/** Quando um guardião de ferro cai, o teto em volta se solta. */
class Ferro extends Guardiao {
    Ferro(Ficha ficha) { super(ficha, Materia.FERRO); }

    @Override void aoCair(Queda queda) {
        super.aoCair(queda);
        queda.tremer();
    }
}
