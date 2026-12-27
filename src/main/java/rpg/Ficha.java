package rpg;

/** Os números de um tipo de guardião. */
record Ficha(String tipo, String molde, int vida, int passo,
             String arma, int menor, int maior, int ouro) {
    static final String SEM_ARMA = "-";
}
