package rpg;

/** O que acende uma lamparina. O arraial só pergunta: não sabe de cofre, de horta nem de roda-d'água. */
interface Fonte {
    boolean acende(Noite noite);
}
