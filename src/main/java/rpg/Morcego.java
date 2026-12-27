package rpg;

/** Voa, e a mordida envenena. */
class Morcego extends Tipo {
    @Override int vidaCheia() { return 6; }

    @Override int passo() { return 3; }

    @Override boolean voa() { return true; }

    @Override Golpe golpe(Dado dado, String item, boolean perto) {
        return perto ? new Golpe("mordida", dado.entre(1, 3)) : Golpe.NENHUM;
    }

    @Override void aoAcertar(Alvo alvo, int dano) { alvo.envenenar(3); }
}
