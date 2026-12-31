package rpg;

import java.util.List;

/** O que alguém enxerga da mesa na hora de decidir. Só responde: nada aqui muda a batalha nem joga o dado. */
interface Olhar {
    /** Um adversário de pé: o lugar dele na lista, onde está e quanta vida tem. */
    record Visto(int quem, Casa casa, int vida) {}

    /** A casa de quem decide. */
    Casa eu();

    /** Menos de um terço da vida. */
    boolean malFerido();

    /** Os adversários que dá para ver, na ordem da lista. Nunca vem vazia: sem adversário, a batalha acabou. */
    List<Visto> adversarios();

    /** As casas livres aonde dá para chegar nesta vez, começando pela própria. */
    List<Casa> aoAlcance();
}
