package rpg;

/** Não joga mais. Nenhum golpe tira daqui. */
record Caido() implements Estado {
    @Override public Estado vez(Vez vez) { return this; }

    @Override public Estado desequilibrar() { return this; }
}
