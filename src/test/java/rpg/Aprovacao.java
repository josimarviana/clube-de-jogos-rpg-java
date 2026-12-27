package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Compara um texto com o arquivo aprovado. Quem aprova é uma pessoa, trocando o nome do arquivo. */
final class Aprovacao {
    static final Path PASTA = Path.of("src/test/resources/aprovados");

    private Aprovacao() { }

    static void confere(String nome, String recebido) throws IOException {
        confere(PASTA, nome, recebido);
    }

    static void confere(Path pasta, String nome, String recebido) throws IOException {
        Path aprovado = pasta.resolve(nome + ".txt");
        Path novo = pasta.resolve(nome + ".recebido.txt");
        String esperado = null;
        if (Files.exists(aprovado)) esperado = semWindows(Files.readString(aprovado));
        if (recebido.equals(esperado)) {
            Files.deleteIfExists(novo);
            return;
        }
        Files.createDirectories(pasta);
        Files.writeString(novo, recebido);
        if (esperado == null) fail("ainda não há texto aprovado. Leia " + novo + " e, se concordar, tire o .recebido do nome");
        assertEquals(esperado, recebido, "mudou. Compare com " + novo);
    }

    /** Troca a hora da batalha por um texto fixo: ela muda a cada rodada dos testes. */
    static String semRelogio(String texto) {
        return texto.replaceAll("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}", "<quando>");
    }

    static String semWindows(String texto) { return texto.replace("\r\n", "\n"); }
}
