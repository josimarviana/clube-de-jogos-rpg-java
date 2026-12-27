package rpg;

/** O que o jogo precisa do acaso: um número de menor a maior, com os dois incluídos. */
interface Dado {
    int entre(int menor, int maior);
}
