package controle;

import java.util.List;
import rpg.Partida;

/** Recebe o pedido, vê se ele cabe agora e o passa ao motor. Não desenha, não escreve e não sabe regra nenhuma. */
public final class Controle {
    private final Partida partida;

    public Controle(Partida partida) { this.partida = partida; }

    /** Este pedido faz alguma coisa agora? */
    public boolean pode(Pedido pedido) {
        return switch (pedido) {
            case VEZ, RODADA -> partida.podeSeguir();
            case DESFAZER -> partida.podeDesfazer();
            case GIZ, VOLTAR -> true;
        };
    }

    /** Atende e devolve o que o diário anotou. O pedido que não cabe agora não faz nada. */
    public List<String> fazer(Pedido pedido) {
        if (!pode(pedido)) return List.of();
        return switch (pedido) {
            case VEZ -> partida.vez();
            case RODADA -> partida.rodada();
            case DESFAZER -> { partida.desfazer(); yield List.of(); }
            case GIZ -> { partida.riscarGiz(); yield List.of(); }
            case VOLTAR -> { partida.voltarAoGiz(); yield List.of(); }
        };
    }
}
