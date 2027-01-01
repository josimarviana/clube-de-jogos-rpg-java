package arena;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;

/** Um arquivo de verdade, com um disco que enche quando o teste manda. Anota o que foi feito, na ordem. */
final class CanalDeMentira extends FileChannel {
    private final FileChannel dentro;
    final StringBuilder diario = new StringBuilder();
    int cabem = Integer.MAX_VALUE;      // quantos bytes ainda cabem no disco

    CanalDeMentira(FileChannel dentro) { this.dentro = dentro; }

    /** Escreve no máximo sete bytes por vez: o sistema também pode escrever só um pedaço. */
    @Override public int write(ByteBuffer de) throws IOException {
        if (cabem == 0) throw new IOException("disco cheio");
        int quantos = Math.min(Math.min(7, cabem), de.remaining());
        ByteBuffer pedaco = de.slice(de.position(), quantos);
        de.position(de.position() + quantos);
        cabem -= quantos;
        diario.append('e');
        return dentro.write(pedaco);
    }

    @Override public void force(boolean tudo) throws IOException { diario.append('F'); dentro.force(tudo); }
    @Override public int read(ByteBuffer para) throws IOException { return dentro.read(para); }
    @Override public long position() throws IOException { return dentro.position(); }
    @Override public FileChannel position(long onde) throws IOException { dentro.position(onde); return this; }
    @Override public long size() throws IOException { return dentro.size(); }
    @Override public FileChannel truncate(long ate) throws IOException { dentro.truncate(ate); return this; }
    @Override public FileLock tryLock(long onde, long quanto, boolean dividida) throws IOException { return dentro.tryLock(onde, quanto, dividida); }
    @Override protected void implCloseChannel() throws IOException { dentro.close(); }

    @Override public long read(ByteBuffer[] para, int de, int quantos) { throw new UnsupportedOperationException(); }
    @Override public long write(ByteBuffer[] de, int desde, int quantos) { throw new UnsupportedOperationException(); }
    @Override public int read(ByteBuffer para, long onde) { throw new UnsupportedOperationException(); }
    @Override public int write(ByteBuffer de, long onde) { throw new UnsupportedOperationException(); }
    @Override public long transferTo(long onde, long quanto, WritableByteChannel para) { throw new UnsupportedOperationException(); }
    @Override public long transferFrom(ReadableByteChannel de, long onde, long quanto) { throw new UnsupportedOperationException(); }
    @Override public MappedByteBuffer map(MapMode modo, long onde, long quanto) { throw new UnsupportedOperationException(); }
    @Override public FileLock lock(long onde, long quanto, boolean dividida) { throw new UnsupportedOperationException(); }
}
