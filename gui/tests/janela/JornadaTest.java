package janela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arquivos.CronicaEmArquivo;
import controle.Campanha;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A campanha na janela, clique por clique. Sem monitor, estes testes são pulados, como os dos botões. */
class JornadaTest {
    @TempDir Path pasta;

    @BeforeAll
    static void precisaDeTela() { ComandosTest.precisaDeTela(); }

    private Campanha campanha(Path cronica) { return new Campanha(Nos.CADERNO, new CronicaEmArquivo(cronica), n -> 7 + n); }

    private static Button botao(Jornada jornada, String nome) {
        return Nos.achar(jornada, Button.class).stream().filter(b -> b.getText().equals(nome)).findFirst().orElse(null);
    }

    private static List<String> textos(Jornada jornada) { return Nos.achar(jornada, Text.class).stream().map(Text::getText).toList(); }

    private static void lutar(Jornada jornada) { while (!botao(jornada, "Rodada").isDisable()) botao(jornada, "Rodada").fire(); }

    // ---- caso normal
    @Test
    void daEntradaAteANoiteDaFeira() {
        Campanha campanha = campanha(pasta.resolve("c.fatos"));
        Jornada jornada = new Jornada(campanha);
        assertTrue(textos(jornada).contains("A bateia vazia, 1 de 15"));
        int batalhas = 0;
        for (; !campanha.acabou(); batalhas++) {
            lutar(jornada);
            botao(jornada, "Seguir").fire();
        }
        assertEquals(17, batalhas);
        assertTrue(textos(jornada).containsAll(List.of("O que acende uma cidade", "Hoje é noite de feira.")));
        for (String casa : List.of("igreja", "venda", "rancho", "sobrado", "forja", "moinho"))
            assertEquals(Cores.LUZ, Nos.no(jornada, "luz-" + casa).getFill());
        assertNull(botao(jornada, "Seguir"));
        assertNull(botao(jornada, "Rodada"));
    }

    // ---- casos de limite
    @Test
    void oSeguirSoAcendeComABatalhaNoFim() {
        Jornada jornada = new Jornada(campanha(pasta.resolve("c.fatos")));
        assertTrue(botao(jornada, "Seguir").isDisable());
        lutar(jornada);
        assertFalse(botao(jornada, "Seguir").isDisable());
        botao(jornada, "Desfazer").fire();
        assertTrue(botao(jornada, "Seguir").isDisable());
        lutar(jornada);
        botao(jornada, "Seguir").fire();
        assertTrue(botao(jornada, "Seguir").isDisable());   // já é a outra sala
    }

    @Test
    void semLugarParaGuardarAJanelaDizENaoAnda() {
        Path semPasta = pasta.resolve("nao-existe").resolve("c.fatos");
        Campanha campanha = campanha(semPasta);
        Jornada jornada = new Jornada(campanha);
        lutar(jornada);
        botao(jornada, "Seguir").fire();
        assertTrue(textos(jornada).contains("não deu para guardar em " + semPasta + "; a batalha continua aqui"));
        assertEquals("", campanha.pagina().sala());
        assertFalse(Files.exists(semPasta));
    }
}
