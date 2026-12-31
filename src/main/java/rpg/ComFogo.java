package rpg;

/** A arma acesa no braseiro. Só melhora a de quem sabe usar o fogo. */
class ComFogo extends Equipado {
    ComFogo(Tipo dentro) { super(dentro); }

    @Override String nome() { return "fogo"; }

    @Override ComFogo sobre(Tipo outro) { return new ComFogo(outro); }

    @Override boolean naArma() { return true; }

    @Override Golpe golpe(Dado dado, int distancia) {
        Golpe golpe = dentro.golpe(dado, distancia);
        if (golpe.dano() == 0 || noFogo() == 0) return golpe;
        return new Golpe(golpe.arma() + " de fogo", golpe.dano() + noFogo(), Elemento.FOGO);
    }
}
