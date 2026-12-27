package rpg;

/** Só toma dano de magia. */
class Esqueleto extends Guardiao {
    Esqueleto(Ficha ficha) { super(ficha); }

    @Override int sofre(Golpe golpe, int dano) {
        return golpe.arma().equals("magia") ? dano : 0;
    }
}
