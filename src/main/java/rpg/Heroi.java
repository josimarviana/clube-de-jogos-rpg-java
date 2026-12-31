package rpg;

import java.util.ArrayList;
import java.util.List;

/** Um herói pronto: nada nele muda. Para fazer um, comece por Heroi.montar(ofício). */
class Heroi extends Tipo {
    static final int O_MAPA_INTEIRO = 99;

    private final String oficio;
    private final int vida;
    private final int passo;
    private final String arma;
    private final Elemento elemento;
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

    private Heroi(Montagem m) {
        oficio = m.oficio;
        vida = m.vida;
        passo = m.passo;
        arma = m.arma;
        elemento = m.elemento;
        menor = m.menor;
        maior = m.maior;
        alcance = m.alcance;
        cura = m.cura;
        emCheio = m.emCheio;
        fogo = m.fogo;
        naAgua = m.naAgua;
        puxa = m.puxa;
        desarma = m.desarma;
        item = m.item;
    }

    static Montagem montar(String oficio) { return new Montagem(oficio); }

    String oficio() { return oficio; }

    @Override boolean heroi() { return true; }

    @Override int vidaCheia() { return vida; }

    @Override int passo() { return passo; }

    @Override int cura() { return cura; }

    @Override int naAgua() { return naAgua; }

    @Override int noFogo() { return fogo; }

    @Override boolean desarma() { return desarma; }

    @Override String item() { return item; }

    @Override Golpe golpe(Dado dado, int distancia) {
        if (distancia > alcance) return Golpe.NENHUM;
        return new Golpe(arma, dado.entre(menor, maior), elemento);
    }

    /** O golpe em cheio empurra; o laço puxa. */
    @Override void aoAcertar(Alvo alvo, int dano) {
        if (emCheio > 0 && dano >= emCheio) alvo.empurrar();
        if (puxa) alvo.puxar();
    }

    /** O herói em construção: cada método diz um traço e devolve a própria montagem. */
    static class Montagem {
        private final String oficio;
        // obrigatórios: não há valor que sirva para todos
        private int vida;
        private String arma = "";
        private int menor;
        private int maior;
        // o resto já nasce com o comum
        private Elemento elemento = Elemento.COMUM;
        private int passo = 2;
        private int alcance = 1;
        private int cura;
        private int emCheio;
        private int fogo;
        private int naAgua;
        private boolean puxa;
        private boolean desarma;
        private String item = "";

        private Montagem(String oficio) { this.oficio = oficio; }

        Montagem vida(int vida) { this.vida = vida; return this; }

        Montagem passo(int passo) { this.passo = passo; return this; }

        Montagem arma(String nome, int menor, int maior) {
            this.arma = nome;
            this.menor = menor;
            this.maior = maior;
            return this;
        }

        /** Do que o golpe é feito. */
        Montagem elemento(Elemento e) { this.elemento = e; return this; }

        /** A quantas casas o golpe chega. */
        Montagem alcance(int casas) { this.alcance = casas; return this; }

        /** Quanto devolve a um companheiro mal ferido, a até duas casas. */
        Montagem cura(int vida) { this.cura = vida; return this; }

        /** Com esse dano ou mais, o golpe empurra. */
        Montagem empurraCom(int dano) { this.emCheio = dano; return this; }

        /** Quanto o fogo do braseiro soma à arma. */
        Montagem comFogo(int aMais) { this.fogo = aMais; return this; }

        /** Quanto a correnteza soma ao golpe de quem está na água. */
        Montagem naAgua(int aMais) { this.naAgua = aMais; return this; }

        Montagem puxa() { this.puxa = true; return this; }

        Montagem desarma() { this.desarma = true; return this; }

        Montagem traz(String item) { this.item = item; return this; }

        /** Confere tudo de uma vez e entrega o herói. */
        Heroi pronto() {
            List<String> defeitos = defeitos();
            if (!defeitos.isEmpty()) throw new IllegalStateException(oficio + ": " + String.join("; ", defeitos));
            return new Heroi(this);
        }

        private List<String> defeitos() {
            List<String> d = new ArrayList<>();
            if (vida <= 0) d.add("falta a vida");
            if (arma.isEmpty()) d.add("falta a arma");
            else if (menor < 1 || menor > maior) d.add("a arma tira de " + menor + " a " + maior);
            if (passo < 0 || cura < 0 || emCheio < 0 || fogo < 0 || naAgua < 0) d.add("número negativo");
            if (alcance < 1) d.add("alcance " + alcance);
            // cada um destes está certo sozinho; juntos, não
            if (puxa && alcance < 2) d.add("puxa, mas só alcança quem já está do lado");
            if (puxa && emCheio > 0) d.add("puxa e empurra no mesmo golpe");
            return d;
        }
    }
}
