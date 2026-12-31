package rpg;

/** O guardião só bate, e só quando o jeito dele manda. */
class VezDeGuardiao extends VezNaMesa {
    VezDeGuardiao(Jogo mesa, int quem, Dado dado) { super(mesa, quem, dado); }

    @Override void fazer(Plano plano) { if (plano.temAlvo()) mesa.atacar(quem, plano.alvo(), dado); }
}
