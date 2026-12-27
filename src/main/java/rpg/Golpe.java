package rpg;

/** O que saiu do sorteio: a arma e a força. */
record Golpe(String arma, int dano) {
    /** O golpe que não saiu. */
    static final Golpe NENHUM = new Golpe("", 0);
}
