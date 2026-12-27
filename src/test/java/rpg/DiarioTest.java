package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** O registro da batalha, sem batalha. */
class DiarioTest {

    @Test
    void dizerImprimeEGuarda() {
        Diario diario = new Diario();
        assertEquals("oi\n", JogoTest.capturar(() -> diario.dizer("oi")).replace("\r\n", "\n"));
        assertEquals(List.of("oi"), diario.linhas);
    }

    @Test
    void oArquivoTerminaComAUltimaFala(@TempDir Path pasta) throws Exception {
        Diario diario = new Diario();
        diario.anotar("a primeira");
        diario.gravar(pasta.resolve("d.txt"), "a última");
        assertEquals("a primeira\na última\n", Files.readString(pasta.resolve("d.txt")));
    }
}
