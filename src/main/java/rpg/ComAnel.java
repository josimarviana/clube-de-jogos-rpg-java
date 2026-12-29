package rpg;

/** O anel de ouro com veneno: quem leva o golpe e continua de pé fica envenenado. */
class ComAnel extends Equipado {
    ComAnel(Tipo dentro) { super(dentro); }

    @Override String nome() { return "anel"; }

    @Override ComAnel sobre(Tipo outro) { return new ComAnel(outro); }

    @Override boolean deOuro() { return true; }

    @Override void aoAcertar(Alvo alvo, int dano) {
        dentro.aoAcertar(alvo, dano);
        alvo.envenenar(3);
    }
}
