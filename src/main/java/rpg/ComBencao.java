package rpg;

/** A bênção dobra o que vier de dentro. O nome da arma não muda: há quem pergunte por ele. */
class ComBencao extends Equipado {
    ComBencao(Tipo dentro) { super(dentro); }

    @Override ComBencao sobre(Tipo outro) { return new ComBencao(outro); }

    @Override Golpe golpe(Dado dado, int distancia) {
        Golpe golpe = dentro.golpe(dado, distancia);
        return new Golpe(golpe.arma(), golpe.dano() * 2);
    }
}
