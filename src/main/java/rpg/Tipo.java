package rpg;

/** O que um tipo de personagem sabe de si. Quem não diz nada nasce com 10 de vida e não ataca. */
class Tipo {
    boolean heroi() { return false; }

    int vidaCheia() { return 10; }

    /** Quanto tira deste tipo um golpe que chegaria com esse dano. Nunca menos de zero. */
    int sofre(Golpe golpe, int dano) { return dano; }
}
