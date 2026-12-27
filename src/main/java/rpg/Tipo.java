package rpg;

/** O que um tipo de personagem sabe de si. Quem não diz nada nasce com 10 de vida e não ataca. */
class Tipo {
    boolean heroi() { return false; }

    int vidaCheia() { return 10; }

    /** Quantas casas anda por vez. */
    int passo() { return 1; }

    /** Quem voa não sente a água nem a armadilha. */
    boolean voa() { return false; }

    /** O golpe da vez. Nunca null: quem não alcança devolve Golpe.NENHUM, sem gastar o dado. */
    Golpe golpe(Sorteio sorteio, String item, boolean perto) { return Golpe.NENHUM; }

    /** Quanto tira deste tipo um golpe que chegaria com esse dano. Nunca menos de zero. */
    int sofre(Golpe golpe, int dano) { return dano; }

    /** Depois de acertar alguém que continua de pé. */
    void aoAcertar(Jogo mesa, int alvo, int dano) {}

    /** Depois de cair. */
    void aoCair(Jogo mesa, int eu) {}
}
