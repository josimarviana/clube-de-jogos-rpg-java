package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/** Acha o Python, compila as damas uma vez só e abre os porteiros dos testes. */
final class Motores {
    static final Duration FOLGA = Duration.ofSeconds(10);      // onde o prazo não é o assunto do teste
    private static List<String> damas;
    private static String python;

    private Motores() {}

    /** A pasta arena/, rode o teste de onde rodar. */
    static Path pasta(String dentro) {
        Path aqui = Files.isDirectory(Path.of("arena")) ? Path.of("arena") : Path.of(".");
        return aqui.resolve(dentro);
    }

    static synchronized List<String> damas() throws IOException, InterruptedException {
        if (damas == null) {
            boolean windows = System.getProperty("os.name").startsWith("Windows");
            Path programa = Files.createDirectories(pasta("target")).resolve(windows ? "damas-teste.exe" : "damas-teste").toAbsolutePath();
            String compilador = System.getenv().getOrDefault("CXX", "g++");
            List<String> comando = new java.util.ArrayList<>(List.of(compilador, "-std=c++20", "-O2", "-Wall", "-Wextra", "-Werror", "-o", programa.toString(),
                    pasta("motores/damas/conversa.cpp").toString(), pasta("motores/damas/juiz-do-caderno.cpp").toString()));
            if (windows) comando.add("-static");      // as bibliotecas do MinGW vão dentro do programa
            assertEquals("", rodar(comando), "o C++ não compilou");
            damas = List.of(programa.toString());
        }
        return damas;
    }

    static synchronized String python() {
        for (String nome : new String[] {"python3", "python"})
            if (python == null)
                try {
                    if (rodar(List.of(nome, "--version")).startsWith("Python 3")) python = nome;
                } catch (IOException | InterruptedException | AssertionError e) { /* tenta o outro */ }
        if (python == null) throw new IllegalStateException("não achei o Python 3, do livro 3");
        return python;
    }

    static List<String> truco() { return List.of(python(), pasta("motores/truco/conversa.py").toString()); }

    /** Um motor de mentira, em tests/motores-de-mentira. */
    static List<String> deMentira(String nome) { return List.of(python(), pasta("tests/motores-de-mentira/" + nome + ".py").toString()); }

    static List<String> placar(Path arquivo) {
        return List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp", pasta("target/classes").toString(), "arena.ServicoDePlacar", arquivo.toString());
    }

    static Porteiro abrir(List<String> comando) throws IOException {
        Porteiro porteiro = new Porteiro(comando);
        new ArbitroNaRede(porteiro.porta(), FOLGA).conferir(new Pergunta("oi", "", ""));      // espera o programa abrir
        return porteiro;
    }

    private static String rodar(List<String> comando) throws IOException, InterruptedException {
        Process p = new ProcessBuilder(comando).redirectErrorStream(true).start();
        p.getOutputStream().close();
        String saida = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, p.waitFor(), saida);
        return saida;
    }
}
