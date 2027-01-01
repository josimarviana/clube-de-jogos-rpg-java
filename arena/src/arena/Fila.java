package arena;

import java.util.Optional;

/**
 * A porta da fila. Não diz onde as mensagens ficam: na memória, num arquivo ou num servidor de mensagens.
 * Entrega pelo menos uma vez, e por isso quem recebe precisa saber receber duas.
 * Por que existe: decisoes/0011-o-fim-da-partida-passa-por-uma-fila.md
 */
public interface Fila extends AutoCloseable {
    /** Quando este método volta, a mensagem está guardada. Se ele falhar, guarde de novo. */
    void guardar(Mensagem mensagem);

    /** A mais velha que ainda não foi confirmada. É a mesma, até alguém confirmar. */
    Optional<Mensagem> proxima();

    /** Quem recebeu já fez o que tinha de fazer: agora ela pode sair. */
    void confirmar(Mensagem mensagem);

    int tamanho();

    @Override void close();
}
