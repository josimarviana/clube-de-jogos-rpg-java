package rpg;

/** Só toma dano de magia. */
class Esqueleto extends Tipo {
    @Override int vidaCheia() { return 15; }

    @Override int sofre(Golpe golpe, int dano) {
        return golpe.arma().equals("magia") ? dano : 0;
    }

    @Override void aoCair(Jogo mesa, int eu) { Jogo.ouro += 3; }
}
