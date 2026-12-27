package rpg;

import java.util.Map;

/** Do nome escrito na campanha para o tipo. É o único lugar que conhece a lista toda. */
class Tipos {
    private static final Tipo DESCONHECIDO = new Tipo();

    static final Map<String, Tipo> TODOS = Map.of(
            "guerreiro", new Guerreiro(),
            "maga", new Maga(),
            "goblin", new Goblin(),
            "esqueleto", new Esqueleto(),
            "morcego", new Morcego(),
            "barro", new Barro(),
            "barrinho", new Barrinho(),
            "pedra", new Pedra(),
            "ferro", new Ferro());

    private Tipos() {}

    static Tipo de(String nome) { return TODOS.getOrDefault(nome, DESCONHECIDO); }
}
