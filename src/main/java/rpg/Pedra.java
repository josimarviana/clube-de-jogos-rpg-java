package rpg;

/** Arma comum tira metade; o punho desequilibra. */
class Pedra extends Tipo {
    @Override int vidaCheia() { return 20; }

    @Override Golpe golpe(Sorteio sorteio, String item, boolean perto) {
        return perto ? new Golpe("punho", sorteio.entre(3, 7)) : Golpe.NENHUM;
    }

    @Override int sofre(Golpe golpe, int dano) {
        return golpe.arma().equals("magia") ? dano : dano / 2;
    }

    @Override void aoAcertar(Jogo mesa, int alvo, int dano) {
        if (dano < 6) return;
        mesa.tonto.set(alvo, 1);
        mesa.diario.dizer(mesa.nome.get(alvo) + " perde o equilíbrio");
    }

    @Override void aoCair(Jogo mesa, int eu) { Jogo.ouro += 10; }
}
