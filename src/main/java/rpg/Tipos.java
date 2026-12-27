package rpg;

import java.util.Map;

/** Do nome escrito na campanha para o tipo. É o único lugar que conhece a lista toda. */
class Tipos {
    private static final Tipo DESCONHECIDO = new Tipo();

    static final Map<String, Tipo> TODOS = Map.of(
            "guerreiro", new Guerreiro(),
            "maga", new Maga(),
            "goblin", new Guardiao(new Ficha("goblin", 12, 1, "adaga", 2, 5, 5)),
            "esqueleto", new Esqueleto(new Ficha("esqueleto", 15, 1, "-", 0, 0, 3)),
            "morcego", new Morcego(new Ficha("morcego", 6, 3, "mordida", 1, 3, 0)),
            "barro", new Barro(new Ficha("barro", 14, 1, "lama", 2, 4, 0)),
            "barrinho", new Guardiao(new Ficha("barrinho", 5, 1, "lama", 1, 1, 0)),
            "pedra", new Pedra(new Ficha("pedra", 20, 1, "punho", 3, 7, 10)),
            "ferro", new Ferro(new Ficha("ferro", 24, 0, "marreta", 4, 8, 0)));

    private Tipos() {}

    static Tipo de(String nome) { return TODOS.getOrDefault(nome, DESCONHECIDO); }
}
