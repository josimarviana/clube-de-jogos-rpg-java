package rpg;

/** Um herói. O ofício é o que ele sabe fazer. -- B. */
class Heroi extends Tipo {
    private final String oficio;
    private final int vida;
    private final int passo;
    private final String arma;
    private final int menor;
    private final int maior;
    private final int alcance;
    private final int cura;
    private final int emCheio;
    private final int fogo;
    private final int naAgua;
    private final boolean puxa;
    private final boolean desarma;
    private final String item;

    Heroi(String oficio, int vida, int passo, String arma, int menor, int maior, int alcance, int cura,
          int emCheio, int fogo, int naAgua, boolean puxa, boolean desarma, String item) {
        this.oficio = oficio;
        this.vida = vida;
        this.passo = passo;
        this.arma = arma;
        this.menor = menor;
        this.maior = maior;
        this.alcance = alcance;
        this.cura = cura;
        this.emCheio = emCheio;
        this.fogo = fogo;
        this.naAgua = naAgua;
        this.puxa = puxa;
        this.desarma = desarma;
        this.item = item;
    }

    String oficio() { return oficio; }

    @Override boolean heroi() { return true; }

    @Override int vidaCheia() { return vida; }

    @Override int passo() { return passo; }

    @Override int cura() { return cura; }

    @Override int naAgua() { return naAgua; }

    @Override boolean desarma() { return desarma; }

    @Override String item() { return item; }

    @Override Golpe golpe(Dado dado, String naMao, int distancia) {
        if (distancia > alcance) return Golpe.NENHUM;
        int dano = dado.entre(menor, maior);
        if (fogo > 0 && naMao.equals("fogo")) return new Golpe(arma + " de fogo", dano + fogo);
        return new Golpe(arma, dano);
    }

    /** O golpe em cheio empurra; o laço puxa. */
    @Override void aoAcertar(Alvo alvo, int dano) {
        if (emCheio > 0 && dano >= emCheio) alvo.empurrar();
        if (puxa) alvo.puxar();
    }
}
