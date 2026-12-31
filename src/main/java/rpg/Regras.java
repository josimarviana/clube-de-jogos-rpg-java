package rpg;

/** As regras da campanha, só com contas e com a tabela dos danos: sem lista, sem dado e sem tela. */
class Regras {
    private Regras() {}

    /** Menos de um terço da vida: luta com raiva e bebe a poção. */
    static boolean malFerido(int vida, int cheia) { return vida * 3 < cheia; }

    /** Quanto o golpe tira de quem o recebe, pela tabela da campanha. */
    static int dano(Danos tabela, Golpe golpe, boolean comRaiva, Tipo alvo) {
        int dano = golpe.dano();
        if (dano > 0 && comRaiva) dano = dano + 2;
        return tabela.de(golpe.elemento(), alvo.materia()).em(dano);
    }
}
