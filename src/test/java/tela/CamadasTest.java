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
    private static final Pattern USO = Pattern.compile("\\b(tela|janela|controle|rpg|damas|javafx)\\.(?:\\w+\\.)*([A-Z]\\w*|\\*)");

    static String codigo(Path arquivo) throws IOException {
        return Files.readString(arquivo).replaceAll("(?s)/\\*.*?\\*/|//[^\n]*", "");
    }

    static List<Path> arquivos(String camada) throws IOException {
        Path pasta = camada.equals("janela") ? Path.of("gui/src/janela") : Path.of("src/main/java", camada);
        try (Stream<Path> todos = Files.walk(pasta)) {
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
        assertEquals(List.of("controle", "javafx", "rpg"), usa("janela"));
        assertEquals(List.of("controle", "rpg"), usa("tela"));
        assertEquals(List.of("rpg"), usa("controle"));
        assertEquals(List.of("damas"), usa("rpg"));
        assertEquals(List.of(), usa("damas"));
    }

    @Test
    void soQuemAbreOJogoConheceAPartida() throws IOException {
        TreeSet<String> conhecem = new TreeSet<>();
        for (String camada : List.of("janela", "tela"))
            for (Path arquivo : arquivos(camada)) if (codigo(arquivo).contains("Partida")) conhecem.add(arquivo.getFileName().toString());
        assertEquals(List.of("Painel.java", "Programa.java"), List.copyOf(conhecem));
    }

    @Test
    void oControleNaoEscreveNemDesenha() throws IOException {
        for (Path arquivo : arquivos("controle")) assertEquals(-1, codigo(arquivo).indexOf("System."), arquivo.toString());
    }
}
