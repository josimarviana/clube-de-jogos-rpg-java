package rpg;

/** A vez de verdade: mexe nas listas da mesa e conta no diário. A ordem está aqui; os detalhes, em quem estende. */
abstract class VezNaMesa implements Vez {
    final Jogo mesa;
    final int quem;
    final Dado dado;   // o da jogada: o de verdade, ou o que repete os números anotados
    private boolean parou;   // não sobrou adversário: a batalha acabou no meio da rodada

    static VezNaMesa de(Jogo mesa, int quem) { return de(mesa, quem, mesa::jogarDado); }

    /** É o único lugar que escolhe a vez de cada um. */
    static VezNaMesa de(Jogo mesa, int quem, Dado dado) {
        if (!mesa.tipoDe(quem).briga()) return new VezDaFidalga(mesa, quem, dado);
        return mesa.heroi(quem) ? new VezDeHeroi(mesa, quem, dado) : new VezDeGuardiao(mesa, quem, dado);
    }

    VezNaMesa(Jogo mesa, int quem, Dado dado) {
        this.mesa = mesa;
        this.quem = quem;
        this.dado = dado;
    }

    boolean parou() { return parou; }

    /** O roteiro da vez, um só para todos. Quem quer uma vez diferente preenche as partes; a ordem não muda. */
    @Override public final void agir() {
        if (cuidar()) return;
        if (alvo() == -1) return;                 // ninguém de pé: a batalha acabou
        Plano plano = mesa.plano(quem);           // o jeito decide, e a mesa cumpre
        if (antesDeAndar(plano)) return;
        if (!mesa.atolar(quem)) mesa.andar(quem, plano.destino(), plano.perto());
        fazer(plano);
    }

    /** Quem tem poção e está mal bebe. Quem gasta a vez aqui devolve true. */
    boolean cuidar() { return mesa.bebePocao(quem); }

    /** Gancho: quem gasta a vez antes de andar devolve true. */
    boolean antesDeAndar(Plano plano) { return false; }

    /** Já no lugar, o que cada um faz. Não há resposta que sirva para todos: quem estende tem de dizer. */
    abstract void fazer(Plano plano);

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
