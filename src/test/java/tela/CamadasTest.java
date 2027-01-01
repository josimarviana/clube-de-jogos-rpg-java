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
    private static final Pattern USO = Pattern.compile("\\b(tela|janela|controle|arquivos|rpg|damas|javafx)\\.(?:\\w+\\.)*([A-Z]\\w*|\\*)");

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
        assertEquals(List.of("arquivos", "controle", "javafx", "rpg"), usa("janela"));
        assertEquals(List.of("arquivos", "controle", "rpg"), usa("tela"));
        assertEquals(List.of("rpg"), usa("arquivos"));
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

    /** O motor pede páginas, e entrega texto. Quem abre arquivo, lê teclado e escreve na tela está do lado de fora. */
    @Test
    void oMotorNaoAbreArquivoNemEscreveNaTela() throws IOException {
        for (Path arquivo : arquivos("rpg")) {
            String codigo = codigo(arquivo);
            for (String deFora : List.of("java.io.", "java.nio.", "java.net.", "System.out", "System.in"))
                assertEquals(-1, codigo.indexOf(deFora), arquivo + " usa " + deFora);
        }
    }

    /** O que ainda vaza: o diário olha o relógio do computador. É o exercício 3 da aula 21. */
    @Test
    void soODiarioOlhaORelogio() throws IOException {
        TreeSet<String> olham = new TreeSet<>();
        for (Path arquivo : arquivos("rpg"))
            if (Pattern.compile("\\.now\\(|currentTimeMillis|nanoTime").matcher(codigo(arquivo)).find()) olham.add(arquivo.getFileName().toString());
        assertEquals(List.of("Diario.java"), List.copyOf(olham));
    }

    /** Só quem abre o jogo escolhe o caderno. */
    @Test
    void soQuemAbreOJogoEscolheOCaderno() throws IOException {
        TreeSet<String> escolhem = new TreeSet<>();
        for (String camada : List.of("janela", "tela", "controle"))
            for (Path arquivo : arquivos(camada)) if (codigo(arquivo).contains("Cadernos.")) escolhem.add(arquivo.getFileName().toString());
        assertEquals(List.of("Corrida.java", "Jornada.java", "Painel.java", "Programa.java"), List.copyOf(escolhem));
    }

    @Test
    void oControleNaoEscreveNemDesenha() throws IOException {
        for (Path arquivo : arquivos("controle")) assertEquals(-1, codigo(arquivo).indexOf("System."), arquivo.toString());
    }
}
