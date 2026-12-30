package rpg;

/** Perde a vez e volta ao que era. Quem está de tocaia continua escondido. */
record Atordoado(Estado depois) implements Estado {
    @Override public Estado vez(Vez vez) {
        vez.perder();
        return depois;
    }

    @Override public boolean vistoDe(int distancia) { return depois.vistoDe(distancia); }

    /** Não se soma: quem já perdeu o equilíbrio continua como estava. */
    @Override public Estado desequilibrar() { return this; }
}
