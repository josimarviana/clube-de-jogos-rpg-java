package rpg;

/** Ágil e fraco. Deixa 5 de ouro. */
class Goblin extends Tipo {
    @Override int vidaCheia() { return 12; }

    @Override Golpe golpe(Sorteio sorteio, String item, boolean perto) {
        return perto ? new Golpe("adaga", sorteio.entre(2, 5)) : Golpe.NENHUM;
    }

    @Override void aoCair(Jogo mesa, int eu) { Jogo.ouro += 5; }
}
