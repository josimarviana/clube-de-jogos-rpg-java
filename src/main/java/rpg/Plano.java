package rpg;

/** O que alguém decidiu fazer na vez: em quem bater, se der, e para onde ir. Quem cumpre é a mesa. */
record Plano(int alvo, Casa destino, int perto) {
    static final int NINGUEM = -1;

    /** Ir até ficar do lado do adversário e bater nele. */
    static Plano atacar(Olhar.Visto alvo) { return new Plano(alvo.quem(), alvo.casa(), 1); }

    /** Ir para a casa e, de lá, bater no adversário, se ele estiver do lado. */
    static Plano ir(Casa destino, Olhar.Visto alvo) { return new Plano(alvo.quem(), destino, 0); }

    /** Ir para a casa, sem brigar com ninguém. */
    static Plano ir(Casa destino) { return new Plano(NINGUEM, destino, 0); }

    boolean temAlvo() { return alvo != NINGUEM; }
}
