package rpg;

/** A Mariana não bate: mostra onde pisar. */
class VezDaFidalga extends VezNaMesa {
    VezDaFidalga(Jogo mesa, int quem, Dado dado) { super(mesa, quem, dado); }

    @Override void fazer(Plano plano) { mesa.firmar(quem); }
}
