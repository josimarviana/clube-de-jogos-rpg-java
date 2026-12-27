package rpg;

/** Arma comum tira metade; o punho desequilibra. */
class Pedra extends Tipo {
    @Override int vidaCheia() { return 20; }

    @Override int sofre(Golpe golpe, int dano) {
        return golpe.arma().equals("magia") ? dano : dano / 2;
    }
}
