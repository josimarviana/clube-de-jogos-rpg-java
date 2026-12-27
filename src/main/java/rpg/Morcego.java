package rpg;

/** Voa, e a mordida envenena. */
class Morcego extends Guardiao {
    Morcego(Ficha ficha) { super(ficha); }

    @Override boolean voa() { return true; }

    @Override void aoAcertar(Alvo alvo, int dano) { alvo.envenenar(3); }
}
