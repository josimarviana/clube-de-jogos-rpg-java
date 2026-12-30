package rpg;

/**
 * Em que pé está a vez de alguém. Cada estado diz o que a vez faz e qual vem depois.
 * São quatro, e o compilador sabe disso: quem quiser um quinto escreve aqui.
 */
sealed interface Estado permits Pronto, DeTocaia, Atordoado, Caido {
    /** Joga a vez e devolve o estado seguinte. */
    Estado vez(Vez vez);

    /** Um adversário a esta distância consegue ver? */
    default boolean vistoDe(int distancia) { return true; }

    /** Levou um golpe que tira o equilíbrio: perde a próxima vez e depois volta ao que era. */
    default Estado desequilibrar() { return new Atordoado(this); }
}
