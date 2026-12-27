package rpg;

/** As regras da campanha, só com contas: sem lista, sem dado e sem tela. */
class Regras {
    private Regras() {}

    static boolean heroi(String tipo) { return Tipos.de(tipo).heroi(); }

    static int vidaCheia(String tipo) { return Tipos.de(tipo).vidaCheia(); }

    /** Menos de um terço da vida: luta com raiva e bebe a poção. */
    static boolean malFerido(int vida, int cheia) { return vida * 3 < cheia; }

    /** Quanto o golpe tira de quem o recebe. */
    static int dano(Golpe golpe, boolean comRaiva, String tipoDoAlvo) {
        int dano = golpe.dano();
        if (dano > 0 && comRaiva) dano = dano + 2;
        if (golpe.arma().equals("magia")) return dano;
        // esqueleto: só toma dano de magia
        if (tipoDoAlvo.equals("esqueleto")) return 0;
        // pedra: arma comum tira metade
        if (tipoDoAlvo.equals("pedra")) return dano / 2;
        return dano;
    }
}
