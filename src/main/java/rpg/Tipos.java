package rpg;

import java.util.Map;

/** Do nome escrito na campanha para o tipo. É o único lugar que conhece a lista toda. */
class Tipos {
    private static final Tipo DESCONHECIDO = new Tipo();

    static final Map<String, Tipo> TODOS = Map.of(
            "guerreiro", new Guerreiro(),
            "maga", new Maga(),
            "goblin", Fabrica.criar(new Ficha("goblin", "comum", 12, 1, "adaga", 2, 5, 5)),
            "esqueleto", Fabrica.criar(new Ficha("esqueleto", "esqueleto", 15, 1, "-", 0, 0, 3)),
            "morcego", Fabrica.criar(new Ficha("morcego", "morcego", 6, 3, "mordida", 1, 3, 0)),
            "barro", Fabrica.criar(new Ficha("barro", "barro", 14, 1, "lama", 2, 4, 0)),
            "barrinho", Fabrica.criar(new Ficha("barrinho", "comum", 5, 1, "lama", 1, 1, 0)),
            "pedra", Fabrica.criar(new Ficha("pedra", "pedra", 20, 1, "punho", 3, 7, 10)),
            "ferro", Fabrica.criar(new Ficha("ferro", "ferro", 24, 0, "marreta", 4, 8, 0)));

    private Tipos() {}

    static Tipo de(String nome) { return TODOS.getOrDefault(nome, DESCONHECIDO); }
}
