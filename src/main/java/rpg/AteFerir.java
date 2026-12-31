package rpg;

/** Um jeito enquanto está inteiro e outro quando está mal ferido. É um jeito feito de dois. */
record AteFerir(Jeito inteiro, Jeito ferido) implements Jeito {
    @Override public Plano decidir(Olhar olhar) {
        return (olhar.malFerido() ? ferido : inteiro).decidir(olhar);
    }
}
