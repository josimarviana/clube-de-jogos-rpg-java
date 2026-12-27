package rpg;

/** O que pode acontecer quando alguém cai. Quem cumpre é a mesa. */
interface Queda {
    void deixarOuro(int quanto);

    /** No lugar de quem caiu, dois menores. */
    void dividirEm(String tipo);

    /** O morro treme, e o teto em volta se solta. */
    void tremer();
}
