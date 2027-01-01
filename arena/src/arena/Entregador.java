package arena;

import java.time.Duration;
import java.util.Optional;

/**
 * Tira as mensagens da fila, da mais velha para a mais nova, e leva cada uma ao destino.
 * Só confirma depois do recibo. Se o programa cair entre os dois, a mensagem vai de novo.
 */
public final class Entregador {
    static final int TENTATIVAS = 4;
    static final Duration PAUSA = Duration.ofMillis(200);

    private final Fila fila;
    private final Fila recusadas;
    private final Destino destino;
    private final Pausa pausa;

    public Entregador(Fila fila, Fila recusadas, Destino destino, Pausa pausa) {
        this.fila = fila;
        this.recusadas = recusadas;
        this.destino = destino;
        this.pausa = pausa;
    }

    /** Devolve quantas saíram da fila. Para quando ela acaba ou quando o destino não responde. */
    public int entregar() {
        int sairam = 0;
        for (Optional<Mensagem> proxima; (proxima = fila.proxima()).isPresent(); sairam++) {
            Mensagem mensagem = proxima.get();
            Destino.Recibo recibo = tentar(mensagem);
            if (recibo == Destino.Recibo.SEM_RESPOSTA) return sairam;      // fica na fila, para a próxima ronda
            if (recibo == Destino.Recibo.RECUSADA) recusadas.guardar(mensagem);      // alguém precisa olhar
            fila.confirmar(mensagem);
        }
        return sairam;
    }

    private Destino.Recibo tentar(Mensagem mensagem) {
        Destino.Recibo recibo = destino.entregar(mensagem);
        for (int vez = 1; vez < TENTATIVAS && recibo == Destino.Recibo.SEM_RESPOSTA; vez++) {
            pausa.de(PAUSA.multipliedBy(1L << (vez - 1)));      // 200, 400, 800 ms
            recibo = destino.entregar(mensagem);
        }
        return recibo;
    }
}
