package rpg;

/** Voa, e a mordida envenena. */
class Morcego extends Tipo {
    @Override int vidaCheia() { return 6; }

    @Override int passo() { return 3; }

    @Override boolean voa() { return true; }

    @Override Golpe golpe(Sorteio sorteio, String item, boolean perto) {
        return perto ? new Golpe("mordida", sorteio.entre(1, 3)) : Golpe.NENHUM;
    }

    @Override void aoAcertar(Jogo mesa, int alvo, int dano) {
        if (mesa.veneno.get(alvo) > 0) return;
        mesa.veneno.set(alvo, 3);
        mesa.diario.dizer(mesa.nome.get(alvo) + " está com veneno");
    }
}
