package rpg;

/** A arma que a ferreira temperou: no gelo ou na pedra. Não bate mais forte; bate com outra coisa. */
class ComTempera extends Equipado {
    private final String tempera;

    ComTempera(String tempera, Tipo dentro) {
        super(dentro);
        this.tempera = tempera;
    }

    @Override String nome() { return tempera; }

    @Override ComTempera sobre(Tipo outro) { return new ComTempera(tempera, outro); }

    @Override boolean naArma() { return true; }

    @Override Golpe golpe(Dado dado, int distancia) {
        Golpe golpe = dentro.golpe(dado, distancia);
        if (golpe.dano() == 0) return golpe;
        return new Golpe(golpe.arma() + " de " + tempera, golpe.dano());
    }
}
