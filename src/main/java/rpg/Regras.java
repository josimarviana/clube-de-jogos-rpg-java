package rpg;

/** As regras da campanha, só com contas: sem lista, sem dado e sem tela. */
class Regras {
    private Regras() {}

    /** Menos de um terço da vida: luta com raiva e bebe a poção. */
    static boolean malFerido(int vida, int cheia) { return vida * 3 < cheia; }

    /** Quanto o golpe tira de quem o recebe. */
    static int dano(Golpe golpe, boolean comRaiva, Tipo alvo) {
        int dano = golpe.dano();
        if (dano > 0 && comRaiva) dano = dano + 2;
        // fogo ganha do gelo, gelo ganha da pedra, pedra ganha do fogo -- B.
        if (golpe.arma().equals("espada de fogo")) {
            if (alvo instanceof DeGelo) return dano * 2;
        } else if (golpe.arma().equals("laço de gelo")) {
            if (alvo instanceof Pedra) return dano * 2;
            else if (alvo instanceof DeFogo) return dano / 2;
        } else if (golpe.arma().equals("martelo de pedra")) {
            if (alvo instanceof DeFogo) return dano * 2;
            else if (alvo instanceof DeGelo) return dano / 2;
        }
        return alvo.sofre(golpe, dano);
    }
}
