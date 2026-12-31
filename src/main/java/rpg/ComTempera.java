package rpg;

/** A arma que a ferreira temperou: no gelo ou na pedra. Não bate mais forte; bate com outra coisa. */
class ComTempera extends Equipado {
    private final String tempera;
    private final Elemento elemento;

    ComTempera(String tempera, Elemento elemento, Tipo dentro) {
        super(dentro);
        this.tempera = tempera;
        this.elemento = elemento;
    }

    @Override String nome() { return tempera; }

    @Override ComTempera sobre(Tipo outro) { return new ComTempera(tempera, elemento, outro); }

    @Override boolean naArma() { return true; }

    @Override Golpe golpe(Dado dado, int distancia) {
        Golpe golpe = dentro.golpe(dado, distancia);
        if (golpe.dano() == 0) return golpe;
        return new Golpe(golpe.arma() + " de " + tempera, golpe.dano(), elemento);
    }
}
