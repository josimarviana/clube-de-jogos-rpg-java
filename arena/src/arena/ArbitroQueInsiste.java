package arena;

import java.time.Duration;
import java.util.function.Consumer;

/**
 * Embrulha um árbitro e repete a pergunta que ficou sem resposta. Pode: perguntar uma regra não muda nada do outro lado.
 * Só aqui se repete. Se o porteiro e a mesa também repetissem, três vezes virariam nove, e nove, vinte e sete.
 */
public final class ArbitroQueInsiste implements Arbitro {
    static final int REPETE = 2;
    static final Duration PAUSA = Duration.ofMillis(100);

    private final Arbitro arbitro;
    private final Pausa pausa;
    private final Consumer<Pergunta> esperando;

    /** @param esperando avisado uma vez, quando a primeira resposta não vem */
    public ArbitroQueInsiste(Arbitro arbitro, Pausa pausa, Consumer<Pergunta> esperando) {
        this.arbitro = arbitro;
        this.pausa = pausa;
        this.esperando = esperando;
    }

    @Override public Parecer conferir(Pergunta pergunta) {
        Parecer parecer = arbitro.conferir(pergunta);
        for (int vez = 1; vez <= REPETE && parecer instanceof Parecer.SemResposta; vez++) {
            if (vez == 1) esperando.accept(pergunta);
            pausa.de(PAUSA.multipliedBy(vez));      // 100 ms, depois 200
            parecer = arbitro.conferir(pergunta);
        }
        return parecer;
    }
}
