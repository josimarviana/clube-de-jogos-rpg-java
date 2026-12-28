package rpg;

/** Um guardião comum: tudo o que ele sabe de si está na ficha. */
class Guardiao extends Tipo {
    private final Ficha ficha;

    Guardiao(Ficha ficha) { this.ficha = ficha; }

    @Override int vidaCheia() { return ficha.vida(); }

    @Override int passo() { return ficha.passo(); }

    @Override Golpe golpe(Dado dado, String item, int distancia) {
        if (distancia > 1 || ficha.arma().equals(Ficha.SEM_ARMA)) return Golpe.NENHUM;
        // quem tira sempre o mesmo não joga o dado
        if (ficha.menor() == ficha.maior()) return new Golpe(ficha.arma(), ficha.menor());
        return new Golpe(ficha.arma(), dado.entre(ficha.menor(), ficha.maior()));
    }

    @Override void aoCair(Queda queda) {
        if (ficha.ouro() > 0) queda.deixarOuro(ficha.ouro());
    }
}
