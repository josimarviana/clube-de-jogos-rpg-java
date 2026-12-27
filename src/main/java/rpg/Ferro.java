package rpg;

/** Não sai do lugar. A magia escorre, o fogo amolece. Quando cai, o teto em volta se solta. */
class Ferro extends Tipo {
    @Override int vidaCheia() { return 24; }

    @Override int passo() { return 0; }

    @Override Golpe golpe(Sorteio sorteio, String item, boolean perto) {
        return perto ? new Golpe("marreta", sorteio.entre(4, 8)) : Golpe.NENHUM;
    }

    @Override int sofre(Golpe golpe, int dano) {
        return switch (golpe.arma()) {
            case "magia" -> dano / 2;
            case "espada de fogo" -> dano * 2;
            default -> dano;
        };
    }

    @Override void aoCair(Jogo mesa, int eu) {
        mesa.diario.dizer("o morro treme");
        mesa.chao.soltarTeto(mesa.x.get(eu), mesa.y.get(eu));
    }
}
