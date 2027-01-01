package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** O que não dá para provocar com um disco de verdade. */
class LinhasNoDiscoTest {
    @TempDir Path pasta;

    private CanalDeMentira canal() throws IOException {
        return new CanalDeMentira(FileChannel.open(pasta.resolve("linhas.txt"), StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE));
    }

    @Test
    void soVoltaDepoisDeEmpurrarParaODisco() throws IOException {
        CanalDeMentira canal = canal();
        try (LinhasNoDisco linhas = new LinhasNoDisco(canal, "linhas.txt")) {
            linhas.acrescentar("dez letras");
            assertEquals("eeF", canal.diario.toString(), "escreve em dois pedaços, e só então empurra");
            linhas.esvaziar();
            assertEquals("eeFF", canal.diario.toString());
        }
    }

    @Test
    void discoCheioNaoDeixaMeiaLinha() throws IOException {
        CanalDeMentira canal = canal();
        try (LinhasNoDisco linhas = new LinhasNoDisco(canal, "linhas.txt")) {
            linhas.acrescentar("a primeira");
            canal.cabem = 9;
            assertThrows(UncheckedIOException.class, () -> linhas.acrescentar("esta não cabe inteira"));
            canal.cabem = 100;      // alguém liberou espaço
            linhas.acrescentar("a terceira");
        }
        assertEquals("a primeira\na terceira\n", Files.readString(pasta.resolve("linhas.txt")));
    }
}
