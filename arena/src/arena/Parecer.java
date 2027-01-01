package arena;

/** O que pode voltar de um árbitro. São quatro casos, e quem pergunta tem de pensar nos quatro. */
public sealed interface Parecer {
    /** Vale. O detalhe é quem joga agora, ou quem levou a vaza. */
    record Vale(String detalhe) implements Parecer {}

    /** Não vale. O motivo é para quem jogou. */
    record NaoVale(String motivo) implements Parecer {}

    /** A pergunta estava errada. O motivo é para quem programou. */
    record NaoEntendeu(String motivo) implements Parecer {}

    /** Ninguém respondeu. Não é um não: a jogada pode valer. */
    record SemResposta(String motivo) implements Parecer {}
}
