package rpg;

/** A vez de verdade: mexe nas listas da mesa e conta no diário. */
class VezNaMesa implements Vez {
    private final Jogo mesa;
    private final int quem;
    private final Dado dado;   // o da jogada: o de verdade, ou o que repete os números anotados
    private boolean parou;   // não sobrou adversário: a batalha acabou no meio da rodada

    VezNaMesa(Jogo mesa, int quem) { this(mesa, quem, mesa::jogarDado); }

    VezNaMesa(Jogo mesa, int quem, Dado dado) {
        this.mesa = mesa;
        this.quem = quem;
        this.dado = dado;
    }

    boolean parou() { return parou; }

    @Override public void agir() {
        if (!mesa.tipoDe(quem).briga()) agirAFidalga();
        else if (mesa.heroi(quem)) agirHeroi();
        else agirGuardiao();
    }

    private void agirHeroi() {
        if (mesa.bebePocao(quem) || mesa.socorre(quem)) return;
        if (alvo() == -1) return;                 // ninguém de pé: a batalha acabou
        Plano plano = mesa.plano(quem);           // o jeito decide, e a mesa cumpre
        if (plano.temAlvo() && mesa.jogaOleo(quem, plano.alvo(), dado)) return;
        if (!mesa.atolar(quem)) mesa.andar(quem, plano.destino(), plano.perto());
        if (plano.temAlvo()) mesa.atacar(quem, plano.alvo(), dado);
    }

    // copiei do herói e tirei a poção, o socorro e o óleo -- B.
    private void agirGuardiao() {
        if (alvo() == -1) return;
        Plano plano = mesa.plano(quem);
        mesa.andar(quem, plano.destino(), plano.perto());
        if (plano.temAlvo()) mesa.atacar(quem, plano.alvo(), dado);
    }

    // copiei do guardião; ela não ataca, mostra onde pisar -- B.
    private void agirAFidalga() {
        if (alvo() == -1) return;
        Plano plano = mesa.plano(quem);
        mesa.andar(quem, plano.destino(), plano.perto());
        mesa.firmar(quem);
    }

    @Override public boolean alguemDoLado() {
        int alvo = alvo();
        return alvo != -1 && mesa.distancia(quem, alvo) <= 1;
    }

    @Override public void saltar() {
        int alvo = alvo();
        mesa.diario.dizer(mesa.nome.get(quem) + " sai da tocaia");
        mesa.atacar(quem, alvo, dado);
        if (mesa.vida.get(alvo) > 0) mesa.atacar(quem, alvo, dado);
    }

    @Override public void perder() {
        mesa.diario.dizer(mesa.nome.get(quem) + " está sem equilíbrio e perde a vez");
    }

    private int alvo() {
        int alvo = mesa.alvoMaisPerto(quem);
        if (alvo == -1) parou = true;
        return alvo;
    }
}
