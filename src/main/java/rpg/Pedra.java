package rpg;

/** Arma comum tira metade; o punho desequilibra. */
class Pedra extends Tipo {
    @Override int vidaCheia() { return 20; }

    @Override Golpe golpe(Dado dado, String item, boolean perto) {
        return perto ? new Golpe("punho", dado.entre(3, 7)) : Golpe.NENHUM;
    }

    @Override int sofre(Golpe golpe, int dano) {
        return golpe.arma().equals("magia") ? dano : dano / 2;
    }

    @Override void aoAcertar(Alvo alvo, int dano) {
        if (dano >= 6) alvo.desequilibrar();
    }

    @Override void aoCair(Jogo mesa, int eu) { Jogo.ouro += 10; }
}
