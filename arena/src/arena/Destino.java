package arena;

/** Quem recebe as mensagens. Pode receber a mesma duas vezes, e tem de saber disso. */
public interface Destino {
    enum Recibo {
        /** Está feito: não "chegou", e sim "anotei". */
        FEITO,
        /** Chegou e não serve. Mandar de novo não adianta. */
        RECUSADA,
        /** Não sei se chegou. Talvez esteja feito. */
        SEM_RESPOSTA
    }

    Recibo entregar(Mensagem mensagem);
}
