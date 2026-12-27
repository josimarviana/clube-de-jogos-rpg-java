package rpg;

/** Quando cai, se divide em dois. */
class Barro extends Tipo {
    @Override int vidaCheia() { return 14; }

    @Override Golpe golpe(Sorteio sorteio, String item, boolean perto) {
        return perto ? new Golpe("lama", sorteio.entre(2, 4)) : Golpe.NENHUM;
    }

    @Override void aoCair(Jogo mesa, int eu) {
        String nome = mesa.nome.get(eu);
        mesa.adicionar("barrinho", nome + "a", mesa.x.get(eu), mesa.y.get(eu));
        mesa.adicionar("barrinho", nome + "b", mesa.x.get(eu), mesa.y.get(eu));
        mesa.diario.dizer(nome + " se divide em dois");
    }
}
