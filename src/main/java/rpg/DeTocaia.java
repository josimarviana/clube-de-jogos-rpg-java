package rpg;

/** Espera parado, e só é visto de perto. Quando um adversário chega do lado, bate duas vezes e fica à vista. */
record DeTocaia() implements Estado {
    @Override public Estado vez(Vez vez) {
        if (!vez.alguemDoLado()) return this;
        vez.saltar();
        return new Pronto();
    }

    @Override public boolean vistoDe(int distancia) { return distancia <= 1; }
}
