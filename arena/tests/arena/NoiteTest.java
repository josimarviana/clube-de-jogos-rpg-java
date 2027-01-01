package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A noite inteira, com os programas de verdade: o do truco, em Python, e o do placar. É a saída que está no livro. */
class NoiteTest {
    @Test
    void nenhumPontoSePerdeNemContaDuasVezes(@TempDir Path pasta) throws Exception {
        ByteArrayOutputStream tela = new ByteArrayOutputStream();
        Noite.jogar(new PrintStream(tela, true, StandardCharsets.UTF_8), Motores.python(), Motores.pasta("motores/truco/conversa.py").toString(), pasta, Motores.FOLGA);
        assertEquals("""
                4♣ 7♠ 3♥ K♦: levou 0
                -- o motor do truco cai --
                  esperando o juiz...
                3♠ 5♥ 2♣ 6♦: levou 0
                -- o placar ainda não abriu --
                K♦ A♥ 4♠ 5♣: levou 1
                avisos na fila: 2
                -- o placar abre --
                avisos entregues: 2
                -- a Arena cai depois de entregar e antes de confirmar --
                avisos na fila: 1
                Ana e Carla: 2
                Bruno e Davi: 1
                """, tela.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
        assertEquals(0, Files.size(pasta.resolve("fila.txt")));
        assertEquals("sexta/mesa-1/fim;Ana e Carla\nsexta/mesa-2/fim;Bruno e Davi\nsexta/mesa-3/fim;Ana e Carla\n", Files.readString(pasta.resolve("placar.txt")));
    }
}
