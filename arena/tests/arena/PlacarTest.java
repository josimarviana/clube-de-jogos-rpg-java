package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlacarTest {
    private static final Mensagem UM = new Mensagem("sexta/mesa-1/fim", "Ana e Carla"), DOIS = new Mensagem("sexta/mesa-2/fim", "Ana e Carla");
    @TempDir Path pasta;

    private Placar abrir() { return new Placar(pasta.resolve("placar.txt")); }

    @Test
    void aRepetidaNaoContaNemDepoisDeCair() throws IOException {
        try (Placar placar = abrir()) {
            assertEquals(Placar.Nota.ANOTADO, placar.anotar(UM));
            assertEquals(Placar.Nota.REPETIDO, placar.anotar(UM));
            assertEquals(1, placar.vitorias("Ana e Carla"));
        }
        try (Placar placar = abrir()) {
            assertEquals(Placar.Nota.REPETIDO, placar.anotar(UM), "o número também sobreviveu");
            assertEquals(Placar.Nota.ANOTADO, placar.anotar(DOIS));
            assertEquals(2, placar.vitorias("Ana e Carla"));
            assertEquals(0, placar.vitorias("Ana"));
        }
        assertEquals("sexta/mesa-1/fim;Ana e Carla\nsexta/mesa-2/fim;Ana e Carla\n", Files.readString(pasta.resolve("placar.txt")));
    }

    @Test
    void oMesmoNumeroComOutroNomeNaoEntra() {
        try (Placar placar = abrir()) {
            placar.anotar(UM);
            assertEquals(Placar.Nota.OUTRO_GANHADOR, placar.anotar(new Mensagem(UM.numero(), "Bruno e Davi")));
            assertEquals(1, placar.vitorias("Ana e Carla"));
            assertEquals(0, placar.vitorias("Bruno e Davi"));
        }
    }

    /** O número e o ponto estão na mesma linha: caiu no meio, não ficou nenhum dos dois. */
    @Test
    void meiaLinhaNaoDaMeioPonto() throws IOException {
        Files.writeString(pasta.resolve("placar.txt"), "sexta/mesa-1/fim;Ana e");
        try (Placar placar = abrir()) {
            assertEquals(Placar.Nota.ANOTADO, placar.anotar(UM));
            assertEquals(1, placar.vitorias("Ana e Carla"));
        }
    }

    @Test
    void umDonoPorVez() {
        try (Placar placar = abrir()) { assertThrows(IllegalStateException.class, this::abrir); }
    }

    /** O contrato, com o programa de verdade: contrato/exemplos-placar.txt. */
    @Test
    void oServicoCumpreOsExemplos() throws Exception {
        List<String> esperadas = new ArrayList<>(), vieram = new ArrayList<>();
        Process servico = new ProcessBuilder(Motores.placar(pasta.resolve("placar.txt"))).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        try (BufferedReader de = servico.inputReader(StandardCharsets.UTF_8); var para = servico.outputWriter(StandardCharsets.UTF_8)) {
            for (String linha : Files.readAllLines(Motores.pasta("contrato/exemplos-placar.txt"))) {
                if (linha.startsWith("< ")) esperadas.add(linha.substring(2));
                if (!linha.startsWith("> ")) continue;
                para.write(linha.substring(2) + "\n");
                para.flush();
                vieram.add(de.readLine());
            }
        }
        assertEquals(0, servico.waitFor());
        assertEquals(13, esperadas.size());
        assertEquals(esperadas, vieram);
    }
}
