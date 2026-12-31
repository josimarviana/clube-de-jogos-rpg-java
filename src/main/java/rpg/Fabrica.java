package rpg;

import java.util.Map;
import java.util.function.Function;

/** Da ficha para o guardião. É o único lugar que escolhe a classe e a matéria. */
class Fabrica {
    private static final Map<String, Function<Ficha, Tipo>> MOLDES = Map.of(
            "comum", Guardiao::new,
            "esqueleto", ficha -> new Guardiao(ficha, Materia.OSSO),
            "morcego", Morcego::new,
            "barro", Barro::new,
            "pedra", Pedra::new,
            "ferro", Ferro::new,
            "fogo", ficha -> new Guardiao(ficha, Materia.FOGO),
            "gelo", ficha -> new Guardiao(ficha, Materia.GELO),
            "fidalga", Fidalga::new);

    private Fabrica() {}

    static Tipo criar(Ficha ficha) {
        Function<Ficha, Tipo> molde = MOLDES.get(ficha.molde());
        if (molde == null) throw new IllegalArgumentException("molde desconhecido: " + ficha.molde());
        return molde.apply(ficha);
    }
}
