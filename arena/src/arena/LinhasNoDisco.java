package arena;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Um arquivo em que só se escreve no fim, uma linha por vez, e que tem um dono só.
 * Quando acrescentar volta, a linha foi entregue ao disco. Linha sem quebra no fim ficou pela metade, e não conta.
 */
final class LinhasNoDisco implements AutoCloseable {
    private final FileChannel canal;
    private final List<String> lidas;

    LinhasNoDisco(Path arquivo) { this(abrir(arquivo), "" + arquivo.getFileName()); }

    /** Os testes entregam um canal que falha quando eles mandam. */
    LinhasNoDisco(FileChannel canal, String nome) {
        this.canal = canal;
        try {
            try {
                if (canal.tryLock() == null) throw new OverlappingFileLockException();
                lidas = ler();
            } catch (OverlappingFileLockException e) {
                canal.close();
                throw new IllegalStateException("outro programa está usando " + nome);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static FileChannel abrir(Path arquivo) {
        try {
            return FileChannel.open(arquivo, StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private List<String> ler() throws IOException {
        ByteBuffer tudo = ByteBuffer.allocate(Math.toIntExact(canal.size()));
        while (tudo.hasRemaining() && canal.read(tudo) >= 0) { /* lê o resto */ }
        int fim = tudo.position();
        while (fim > 0 && tudo.get(fim - 1) != '\n') fim--;
        canal.truncate(fim);      // o programa caiu no meio desta linha, e quem a escrevia não teve resposta
        canal.position(fim);
        return new String(tudo.array(), 0, fim, UTF_8).lines().toList();
    }

    /** As que já estavam no arquivo quando ele foi aberto. */
    List<String> lidas() { return lidas; }

    void acrescentar(String linha) {
        try {
            long antes = canal.position();
            try {
                ByteBuffer bytes = ByteBuffer.wrap((linha + "\n").getBytes(UTF_8));
                while (bytes.hasRemaining()) canal.write(bytes);
                canal.force(false);
            } catch (IOException e) {
                canal.truncate(antes);      // disco cheio: não deixa meia linha no caminho da próxima
                throw e;
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    void esvaziar() {
        try {
            canal.truncate(0);
            canal.force(false);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override public void close() {
        try { canal.close(); } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
