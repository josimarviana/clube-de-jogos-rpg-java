package tela;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Quem pode falar com quem. Lê o código, sem os comentários, e não o jogo. */
class CamadasTest {
    private static final Pattern USO = Pattern.compile("\\b(tela|controle|rpg|damas|java\\.awt|javax\\.swing)\\.(?:\\w+\\.)*([A-Z]\\w*|\\*)");

    static String codigo(Path arquivo) throws IOException {
        return Files.readString(arquivo).replaceAll("(?s)/\\*.*?\\*/|//[^\n]*", "");
    }

    static List<Path> arquivos(String camada) throws IOException {
        try (Stream<Path> todos = Files.walk(Path.of("src/main/java", camada))) {
            return todos.filter(a -> a.toString().endsWith(".java")).toList();
        }
    }

    /** As camadas que esta usa, fora ela mesma. */
    static List<String> usa(String camada) throws IOException {
        TreeSet<String> outras = new TreeSet<>();
        for (Path arquivo : arquivos(camada)) {
            Matcher m = USO.matcher(codigo(arquivo));
            while (m.find()) if (!m.group(1).equals(camada)) outras.add(m.group(1));
        }
        return List.copyOf(outras);
    }

    @Test
    void cadaCamadaSoConheceAsDeBaixo() throws IOException {
        assertEquals(List.of("controle", "java.awt", "javax.swing", "rpg"), usa("tela"));
        assertEquals(List.of("rpg"), usa("controle"));
        assertEquals(List.of("damas"), usa("rpg"));
        assertEquals(List.of(), usa("damas"));
    }

    @Test
    void soQuemAbreOJogoConheceAPartida() throws IOException {
        TreeSet<String> conhecem = new TreeSet<>();
        for (Path arquivo : arquivos("tela")) if (codigo(arquivo).contains("Partida")) conhecem.add(arquivo.getFileName().toString());
        assertEquals(List.of("Janela.java", "Painel.java"), List.copyOf(conhecem));
        String janela = codigo(Path.of("src/main/java/tela/Janela.java"));
        assertEquals(-1, janela.substring(0, janela.indexOf("static void main")).replaceAll("import [^\n]*", "").indexOf("Partida"));
    }

    @Test
    void oControleNaoEscreveNemDesenha() throws IOException {
        for (Path arquivo : arquivos("controle")) assertEquals(-1, codigo(arquivo).indexOf("System."), arquivo.toString());
    }
}
