package rpg;

/** O que um estado pode pedir à mesa durante a vez de alguém. Quem cumpre é a mesa. */
interface Vez {
    /** A vez de sempre: a poção, o socorro, o óleo, andar e atacar. */
    void agir();

    /** O adversário mais perto está do lado? */
    boolean alguemDoLado();

    /** Sai da tocaia e bate duas vezes no adversário do lado. */
    void saltar();

    /** Perde a vez, e o diário conta. */
    void perder();
}
