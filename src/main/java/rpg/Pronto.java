package rpg;

/** A vez de sempre: a poção, o socorro, o óleo, andar e atacar. */
record Pronto() implements Estado {
    @Override public Estado vez(Vez vez) {
        vez.agir();
        return this;
    }
}
