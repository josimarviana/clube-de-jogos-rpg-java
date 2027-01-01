package arena;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/** "+;número;texto" entrou, "-;número" foi confirmada. Ao abrir, relê o arquivo e sabe o que ainda falta entregar. */
public final class FilaEmArquivo implements Fila {
    private final Deque<Mensagem> mensagens = new ArrayDeque<>();
    private final LinhasNoDisco linhas;

    public FilaEmArquivo(Path arquivo) {
        linhas = new LinhasNoDisco(arquivo);
        try {
            linhas.lidas().forEach(this::reler);
        } catch (RuntimeException e) {
            linhas.close();
            throw e;
        }
    }

    private void reler(String linha) {
        String[] campos = linha.split(";", -1);
        if (campos[0].equals("+") && campos.length == 3) mensagens.add(new Mensagem(campos[1], campos[2]));
        else if (campos[0].equals("-") && campos.length == 2 && !mensagens.isEmpty() && mensagens.peek().numero().equals(campos[1])) mensagens.remove();
        else throw new IllegalArgumentException("a fila não entende a linha: " + linha);
    }

    @Override public synchronized void guardar(Mensagem mensagem) {
        linhas.acrescentar("+;" + mensagem.numero() + ";" + mensagem.texto());      // primeiro o disco
        mensagens.add(mensagem);
    }

    @Override public synchronized Optional<Mensagem> proxima() { return Optional.ofNullable(mensagens.peek()); }

    @Override public synchronized void confirmar(Mensagem mensagem) {
        if (!mensagem.equals(mensagens.peek())) throw new IllegalStateException("não é a próxima: " + mensagem);
        if (mensagens.size() == 1) linhas.esvaziar();      // não sobrou nada: o arquivo não precisa crescer para sempre
        else linhas.acrescentar("-;" + mensagem.numero());
        mensagens.remove();
    }

    @Override public synchronized int tamanho() { return mensagens.size(); }

    @Override public void close() { linhas.close(); }
}
