package rpg;

/** Luta de perto, com a espada; no braseiro, ela pega fogo. */
class Guerreiro extends Heroi {
    @Override int vidaCheia() { return 30; }

    @Override Golpe golpe(Dado dado, String item, int distancia) {
        if (distancia > 1) return Golpe.NENHUM;
        int dano = dado.entre(4, 9);
        return item.equals("fogo") ? new Golpe("espada de fogo", dano + 2) : new Golpe("espada", dano);
    }

    /** Golpe em cheio: com 9 ou mais, empurra. */
    @Override void aoAcertar(Alvo alvo, int dano) {
        if (dano >= 9) alvo.empurrar();
    }
}
