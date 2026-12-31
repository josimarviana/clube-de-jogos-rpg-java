package rpg;

/** A bênção dobra o que vier de dentro. O nome da arma e o elemento não mudam. */
class ComBencao extends Equipado {
    ComBencao(Tipo dentro) { super(dentro); }

    @Override String nome() { return "bênção"; }

    @Override ComBencao sobre(Tipo outro) { return new ComBencao(outro); }

    @Override Golpe golpe(Dado dado, int distancia) {
        Golpe golpe = dentro.golpe(dado, distancia);
        return new Golpe(golpe.arma(), golpe.dano() * 2, golpe.elemento());
    }
}
