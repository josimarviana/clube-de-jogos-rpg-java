package rpg;

/** O golpe forte de um guardião de pedra desequilibra. */
class Pedra extends Guardiao {
    Pedra(Ficha ficha) { super(ficha, Materia.PEDRA); }

    @Override void aoAcertar(Alvo alvo, int dano) {
        if (dano >= 6) alvo.desequilibrar();
    }
}
