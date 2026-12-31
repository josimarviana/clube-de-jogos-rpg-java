package rpg;

import java.util.function.Predicate;

/** O que um tipo de personagem sabe de si. Quem não diz nada nasce com 10 de vida e não ataca. */
class Tipo {
    boolean heroi() { return false; }

    /** Quem não briga não é alvo, e a batalha não espera por ele para acabar. */
    boolean briga() { return true; }

    int vidaCheia() { return 10; }

    /** Quantas casas anda por vez. */
    int passo() { return 1; }

    /** Quem voa não sente a água nem a armadilha. */
    boolean voa() { return false; }

    /** Desmonta a armadilha em vez de pisar nela. */
    boolean desarma() { return false; }

    /** Quanto a correnteza soma ao golpe de quem está na água. */
    int naAgua() { return 0; }

    /** Quanto o fogo do braseiro soma à arma. */
    int noFogo() { return 0; }

    /** Quanto devolve a um companheiro mal ferido, a até duas casas. */
    int cura() { return 0; }

    /** O que já traz na mão quando entra. */
    String item() { return ""; }

    /** O golpe da vez. Nunca null: quem não alcança devolve Golpe.NENHUM, sem gastar o dado. */
    Golpe golpe(Dado dado, int distancia) { return Golpe.NENHUM; }

    /** Quanto tira deste tipo um golpe que chegaria com esse dano. Nunca menos de zero. */
    int sofre(Golpe golpe, int dano) { return dano; }

    /** Depois de acertar alguém que continua de pé. */
    void aoAcertar(Alvo alvo, int dano) {}

    /** Depois de cair. */
    void aoCair(Queda queda) {}

    /** Há na pilha um item assim? Sem nada por cima, não há. */
    boolean leva(Predicate<Equipado> qual) { return false; }

    /** O mesmo personagem sem os itens escolhidos. */
    Tipo sem(Predicate<Equipado> qual) { return this; }
}
