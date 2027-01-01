package arena;

import java.util.Map;

/** Leva cada pergunta a quem entende do jogo. Também é um Arbitro, e não sabe quem está longe e quem está perto. */
public final class Arena implements Arbitro {
    private final Map<String, Arbitro> arbitros;

    public Arena(Map<String, Arbitro> arbitros) { this.arbitros = Map.copyOf(arbitros); }

    @Override public Parecer conferir(Pergunta pergunta) {
        Arbitro arbitro = arbitros.get(pergunta.jogo());
        if (arbitro == null) return new Parecer.NaoEntendeu("ninguém aqui entende de " + pergunta.jogo());
        return arbitro.conferir(pergunta);
    }
}
