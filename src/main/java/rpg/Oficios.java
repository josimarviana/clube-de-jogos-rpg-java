package rpg;

import java.util.List;

/** Os heróis das Crônicas, da página 6 do caderno da Carla. -- B. */
class Oficios {
    private Oficios() {}

    static List<Heroi> todos() {
        return List.of(
                new Heroi("guerreiro", 30, 2, "espada", 4, 9, 1, 0, 9, 2, 0, false, false, ""),
                new Heroi("maga", 18, 2, "magia", 3, 10, 99, 0, 0, 0, 0, false, false, ""),
                new Heroi("vaqueira", 26, 3, "laço", 3, 7, 3, 0, 0, 0, 0, true, false, ""),
                new Heroi("tropeiro", 28, 2, "facão", 4, 8, 1, 0, 0, 0, 0, false, false, "poção"),
                new Heroi("ferreira", 30, 1, "martelo", 5, 10, 1, 0, 0, 0, 0, false, true, ""),
                new Heroi("faiscadora", 20, 2, "bateia", 3, 6, 1, 0, 0, 0, 4, false, false, ""),
                new Heroi("raizeira", 20, 2, "cajado", 2, 5, 6, 2, 0, 0, 0, false, false, ""));
    }
}
