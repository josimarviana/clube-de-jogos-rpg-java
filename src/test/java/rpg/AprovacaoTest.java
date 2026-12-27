package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Quem confere o conferente? */
class AprovacaoTest {

    @Test
    void semTextoAprovadoFalhaEGuardaORecebido(@TempDir Path pasta) throws Exception {
        assertThrows(AssertionError.class, () -> Aprovacao.confere(pasta, "x", "oi\n"));
        assertEquals("oi\n", Files.readString(pasta.resolve("x.recebido.txt")));
    }

    @Test
    void textoIgualPassaEApagaORecebidoAntigo(@TempDir Path pasta) throws Exception {
        Files.writeString(pasta.resolve("x.txt"), "oi\n");
        Files.writeString(pasta.resolve("x.recebido.txt"), "velho\n");
        Aprovacao.confere(pasta, "x", "oi\n");
        assertFalse(Files.exists(pasta.resolve("x.recebido.txt")));
    }

    @Test
    void textoDiferenteFalhaENaoMexeNoAprovado(@TempDir Path pasta) throws Exception {
        Files.writeString(pasta.resolve("x.txt"), "oi\n");
        assertThrows(AssertionError.class, () -> Aprovacao.confere(pasta, "x", "olá\n"));
        assertEquals("oi\n", Files.readString(pasta.resolve("x.txt")));
        assertTrue(Files.exists(pasta.resolve("x.recebido.txt")));
    }
}
