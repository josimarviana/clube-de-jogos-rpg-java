package arena;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/** Rápida e esquecida: se o programa cai, tudo o que estava aqui cai com ele. */
public final class FilaNaMemoria implements Fila {
    private final Deque<Mensagem> mensagens = new ArrayDeque<>();

    @Override public synchronized void guardar(Mensagem mensagem) { mensagens.add(mensagem); }

    @Override public synchronized Optional<Mensagem> proxima() { return Optional.ofNullable(mensagens.peek()); }

    @Override public synchronized void confirmar(Mensagem mensagem) {
        if (!mensagem.equals(mensagens.peek())) throw new IllegalStateException("não é a próxima: " + mensagem);
        mensagens.remove();
    }

    @Override public synchronized int tamanho() { return mensagens.size(); }

    @Override public void close() {}
}
