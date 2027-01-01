package arena;

/** Leva o fim da partida ao serviço do placar, pelo mesmo caminho de uma pergunta. */
public final class PlacarNaRede implements Destino {
    private final Arbitro rede;

    public PlacarNaRede(Arbitro rede) { this.rede = rede; }

    @Override public Recibo entregar(Mensagem mensagem) {
        return switch (rede.conferir(new Pergunta("fim", mensagem.numero(), mensagem.texto()))) {
            case Parecer.Vale v -> Recibo.FEITO;      // anotado ou repetido: dá no mesmo
            case Parecer.NaoVale n -> Recibo.RECUSADA;
            case Parecer.NaoEntendeu e -> Recibo.RECUSADA;
            case Parecer.SemResposta s -> Recibo.SEM_RESPOSTA;
        };
    }
}
