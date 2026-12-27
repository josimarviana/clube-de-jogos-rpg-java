package rpg;

import java.util.Map;

/** Do nome escrito na campanha para o tipo. É o único lugar que conhece a lista toda. */
class Tipos {
    private static final Tipo DESCONHECIDO = new Tipo();

    static final Map<String, Tipo> TODOS = Map.of(
            "guerreiro", new Guerreiro(),
            "maga", new Maga(),
            "goblin", new Guardiao(new Ficha("goblin", 12, 1, "adaga", 2, 5, 5)),
            "esqueleto", new Esqueleto(),
            "morcego", new Morcego(),
            "barro", new Barro(),
            "barrinho", new Guardiao(new Ficha("barrinho", 5, 1, "lama", 1, 1, 0)),
            "pedra", new Pedra(),
            "ferro", new Ferro());

    private Tipos() {}

    static Tipo de(String nome) { return TODOS.getOrDefault(nome, DESCONHECIDO); }
}
