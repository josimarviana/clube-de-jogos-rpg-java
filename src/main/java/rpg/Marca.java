package rpg;

/** A marca de giz na porta: o jogo como estava quando alguém a riscou. */
class Marca {
    private final Jogo guardado;

    Marca(Jogo jogo) { this.guardado = jogo.copia(); }

    /** Volta para o giz. Também entrega uma cópia: a marca serve para a próxima vez. */
    Jogo voltar() { return guardado.copia(); }
}
