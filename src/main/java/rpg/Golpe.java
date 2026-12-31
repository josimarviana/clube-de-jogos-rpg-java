package rpg;

/** O que saiu do sorteio: a arma, a força e do que o golpe é feito. O nome da arma é só para o diário. */
record Golpe(String arma, int dano, Elemento elemento) {
    /** O golpe que não saiu. */
    static final Golpe NENHUM = new Golpe("", 0, Elemento.COMUM);
}
