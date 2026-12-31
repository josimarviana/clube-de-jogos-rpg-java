package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/** O registro da batalha, sem batalha. */
class DiarioTest {

    @Test
    void dizerImprimeEGuarda() {
        Diario diario = Mesas.falante();
        assertEquals("oi\n", JogoTest.capturar(() -> diario.dizer("oi")).replace("\r\n", "\n"));
        assertEquals(List.of("oi"), diario.linhas);
    }

    @Test
    void oTextoTerminaComAUltimaFala() {
        Diario diario = Mesas.falante();
        diario.anotar("a primeira");
        assertEquals("a primeira\na última\n", diario.texto("a última"));
    }
}
