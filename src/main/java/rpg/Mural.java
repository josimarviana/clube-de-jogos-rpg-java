package rpg;

import java.util.ArrayList;
import java.util.List;

/** Guarda quem assinou e repassa cada evento a todos, na ordem em que chegaram. Não sabe quem são. */
class Mural implements Ouvinte {
    private static final System.Logger REGISTRO = System.getLogger("rpg");
    private final List<Ouvinte> ouvintes = new ArrayList<>();
    private final List<Evento> sobras = new ArrayList<>();   // o que saiu quando ninguém ouvia

    void assinar(Ouvinte ouvinte) { ouvintes.add(ouvinte); }

    @Override public void ouvir(Evento evento) {
        if (ouvintes.isEmpty()) sobras.add(evento);
        for (Ouvinte ouvinte : ouvintes) {
            try {
                ouvinte.ouvir(evento);
            } catch (RuntimeException e) {   // quem falha não derruba a batalha nem cala os outros
                REGISTRO.log(System.Logger.Level.WARNING, "um ouvinte falhou em " + evento, e);
            }
        }
    }

    List<Evento> sobras() { return List.copyOf(sobras); }
}
