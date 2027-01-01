package arena;

/** Esta jogada vale? O que vai em mesa e em jogada depende do jogo: veja arena/contrato/README.md. */
public record Pergunta(String jogo, String mesa, String jogada) {}
