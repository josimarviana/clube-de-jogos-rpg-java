package rpg;

/** O que o jogo precisa do acaso: um número de menor a maior, com os dois incluídos.
    Cada golpe gasta um número: mudar a ordem dos pedidos muda todas as batalhas gravadas. */
interface Dado {
    int entre(int menor, int maior);
}
