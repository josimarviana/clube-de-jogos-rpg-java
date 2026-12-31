package rpg;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Guarda quem assinou e repassa cada evento a todos, na ordem em que chegaram. Não sabe quem são. */
class Mural implements Ouvinte {
    private static final System.Logger REGISTRO = System.getLogger("rpg");
    private final List<Ouvinte> ouvintes = new CopyOnWriteArrayList<>();   // dá para sair no meio de um aviso
    private final List<Evento> sobras = new ArrayList<>();   // o que saiu quando ninguém ouvia

    Assinatura assinar(Ouvinte ouvinte) {
        Ouvinte este = ouvinte::ouvir;   // um por assinatura: quem assina duas vezes ouve duas vezes
        ouvintes.add(este);
        return () -> ouvintes.remove(este);
    }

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
