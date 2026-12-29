package rpg;

/** A magia escorre, o fogo amolece. Quando cai, o teto em volta se solta. */
class Ferro extends Guardiao {
    Ferro(Ficha ficha) { super(ficha); }

    @Override int sofre(Golpe golpe, int dano) {
        return switch (golpe.arma()) {
            case "magia" -> dano / 2;
            case "espada de fogo", "óleo aceso" -> dano * 2;
            default -> dano;
        };
    }

    @Override void aoCair(Queda queda) {
        super.aoCair(queda);
        queda.tremer();
    }
}
