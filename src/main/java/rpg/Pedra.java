package rpg;

/** Arma comum tira metade; o golpe forte desequilibra. */
class Pedra extends Guardiao {
    Pedra(Ficha ficha) { super(ficha); }

    @Override int sofre(Golpe golpe, int dano) {
        return golpe.arma().equals("magia") ? dano : dano / 2;
    }

    @Override void aoAcertar(Alvo alvo, int dano) {
        if (dano >= 6) alvo.desequilibrar();
    }
}
