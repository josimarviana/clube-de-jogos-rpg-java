package arquivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rpg.Fato;

class CronicaEmArquivoTest {
    static final List<Fato> UMA = List.of(new Fato.AbriuSala("", 100), new Fato.AcabouSala(true, 9));
    static final List<Fato> OUTRA = List.of(new Fato.AbriuSala("sala-1", 100), new Fato.AcabouSala(false, 5));

    @Test
    void comecaVaziaECresceNoFim(@TempDir Path pasta) {
        CronicaEmArquivo cronica = new CronicaEmArquivo(pasta.resolve("c.fatos"));
        assertTrue(cronica.fatos().isEmpty());
        cronica.acrescentar(UMA);
        cronica.acrescentar(OUTRA);
        assertEquals(List.of(UMA.get(0), UMA.get(1), OUTRA.get(0), OUTRA.get(1)), new CronicaEmArquivo(pasta.resolve("c.fatos")).fatos());
    }

    @Test
    void oQueNaoDaParaGuardarOuLerDizOndeFoi(@TempDir Path pasta) throws Exception {
        Path semPasta = pasta.resolve("nao-existe").resolve("c.fatos");
        assertEquals("não deu para guardar em " + semPasta,
                assertThrows(UncheckedIOException.class, () -> new CronicaEmArquivo(semPasta).acrescentar(UMA)).getMessage());
        Path torta = Files.writeString(pasta.resolve("torta.fatos"), "AbriuSala;;100\nAcabouSala;tr");
        assertEquals("torta.fatos, linha 2: AcabouSala tem 2 campos, e a linha traz 1",
                assertThrows(IllegalArgumentException.class, () -> new CronicaEmArquivo(torta).fatos()).getMessage());
    }
}
