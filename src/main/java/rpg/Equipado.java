package rpg;

import java.util.function.Predicate;

/** Um personagem com um item por cima. Repassa tudo ao de dentro; cada item muda só o que é dele. */
abstract class Equipado extends Tipo {
    final Tipo dentro;

    Equipado(Tipo dentro) { this.dentro = dentro; }

    /** O nome do item, como a campanha o escreve. */
    abstract String nome();

    /** O mesmo item, por cima de outro. */
    abstract Equipado sobre(Tipo outro);

    /** O que é feito de ouro perde a força quando o cofre esvazia. */
    boolean deOuro() { return false; }

    /** O fogo e a têmpera ficam na arma, e nela só cabe um. */
    boolean naArma() { return false; }

    @Override boolean leva(Predicate<Equipado> qual) { return qual.test(this) || dentro.leva(qual); }

    /** Desmonta a pilha até o fim e a refaz sem as camadas escolhidas. */
    @Override Tipo sem(Predicate<Equipado> qual) {
        Tipo resto = dentro.sem(qual);
        if (qual.test(this)) return resto;
        return resto == dentro ? this : sobre(resto);
    }

    @Override boolean heroi() { return dentro.heroi(); }

    @Override boolean briga() { return dentro.briga(); }

    @Override int vidaCheia() { return dentro.vidaCheia(); }

    @Override int passo() { return dentro.passo(); }

    @Override boolean voa() { return dentro.voa(); }

    @Override boolean desarma() { return dentro.desarma(); }

    @Override int naAgua() { return dentro.naAgua(); }

    @Override int noFogo() { return dentro.noFogo(); }

    @Override int cura() { return dentro.cura(); }

    @Override String item() { return dentro.item(); }

    @Override Golpe golpe(Dado dado, int distancia) { return dentro.golpe(dado, distancia); }

    @Override int sofre(Golpe golpe, int dano) { return dentro.sofre(golpe, dano); }

    @Override void aoAcertar(Alvo alvo, int dano) { dentro.aoAcertar(alvo, dano); }

    @Override void aoCair(Queda queda) { dentro.aoCair(queda); }
}
