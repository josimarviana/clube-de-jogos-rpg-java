package rpg;

import java.util.Map;

/** Da palavra escrita no caderno para a fonte. Uma fonte nova é uma linha aqui. */
class Fontes {
    private static final Map<String, Fonte> TODAS = Map.of(
            "ouro", noite -> noite.ouro() > 0,   // vem do cofre, que é um só
            "óleo", noite -> true,               // vem da horta de quem o fez
            "água", noite -> true);              // a roda gira enquanto o córrego correr

    private Fontes() {}

    static Fonte de(String palavra) {
        Fonte fonte = TODAS.get(palavra);
        if (fonte == null) throw new IllegalArgumentException("não conheço a palavra \"" + palavra + "\"");
        return fonte;
    }
}
