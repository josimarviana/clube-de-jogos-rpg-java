package rpg;

/** O herói também cuida dos outros, usa o óleo e bate. */
class VezDeHeroi extends VezNaMesa {
    VezDeHeroi(Jogo mesa, int quem, Dado dado) { super(mesa, quem, dado); }

    @Override boolean cuidar() { return super.cuidar() || mesa.socorre(quem); }

    @Override boolean antesDeAndar(Plano plano) { return plano.temAlvo() && mesa.jogaOleo(quem, plano.alvo(), dado); }

    @Override void fazer(Plano plano) { if (plano.temAlvo()) mesa.atacar(quem, plano.alvo(), dado); }
}
