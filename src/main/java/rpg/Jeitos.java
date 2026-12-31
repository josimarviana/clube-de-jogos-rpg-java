package rpg;

import java.util.Map;
import java.util.function.Function;

/** Do nome escrito na campanha para o jeito. Alguns precisam saber de que casa a pessoa saiu. */
class Jeitos {
    private static final Map<String, Function<Casa, Jeito>> TODOS = Map.of(
            "caça", casa -> new Caca(),
            "mira", casa -> new Mira(),
            "foge", casa -> new Foge(),
            "guarda", Guarda::new);

    private Jeitos() {}

    static Jeito de(String nome, Casa casa) {
        Function<Casa, Jeito> molde = TODOS.get(nome.strip());
        if (molde == null) throw new IllegalArgumentException("jeito desconhecido: " + nome.strip());
        return molde.apply(casa);
    }
}
