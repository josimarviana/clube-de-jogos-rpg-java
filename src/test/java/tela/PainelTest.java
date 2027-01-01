package tela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arquivos.CadernoEmPasta;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rpg.Caderno;
import rpg.Partida;

/** O painel, com o teclado combinado. */
class PainelTest {
    static final Caderno CADERNO = new CadernoEmPasta(Path.of("campanha"));
    static final String CINCO_RODADAS = "\n".repeat(5);
    static final String ATE_O_FIM = "\n".repeat(30);

    static String jogar(String teclas) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream saida = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new Painel(Partida.abrir(CADERNO, "sala-10", 12), saida).jogar(new Scanner(teclas));
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    // ---- caso normal
    @Test
    void aFichaDaAnaDepoisDeCincoRodadas() throws Exception {
        String saida = jogar(CINCO_RODADAS + "Ana\nsair\n");
        assertTrue(saida.endsWith("Ana: vida 17 de 30, leva bênção e anel, na mão: poção; espada em C1: de 8 a 18\n"), saida);
    }

    @Test
    void quemOlhaVenceDoMesmoJeito() throws Exception {
        String sem = jogar(CINCO_RODADAS + ATE_O_FIM);
        String com = jogar(CINCO_RODADAS + "Ana\n" + ATE_O_FIM);
        assertTrue(sem.endsWith("A sala é de vocês.\n"), sem);
        assertEquals(sem, com.replaceFirst("Ana: vida .*\n", ""));
    }

    @Test
    void voltarAoGizRepeteODesenho() throws Exception {
        String saida = jogar("\ngiz\n\nvoltar\nsair\n");
        assertEquals(2, saida.split("-- rodada 1,", -1).length - 1);
        assertEquals(1, saida.split("-- rodada 2,", -1).length - 1);
    }

    @Test
    void desfazerUmaVezEVerDeNovo() throws Exception {
        String saida = jogar(CINCO_RODADAS + "vez\ndesfazer\nvez\nsair\n");
        int primeira = saida.indexOf("-- rodada 6,"), segunda = saida.lastIndexOf("-- rodada 6,");
        assertTrue(primeira < segunda, saida);
        String desenho = saida.substring(primeira, saida.indexOf("-- rodada 5,", primeira));   // até o desfazer
        assertEquals(desenho, saida.substring(segunda));
    }

    @Test
    void depoisDoFimAindaDaParaGravar() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream saida = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        Partida partida = Partida.abrir(CADERNO, "sala-10", 12);
        new Painel(partida, saida).jogar(new Scanner(ATE_O_FIM + "desfazer\n\n"));
        String texto = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(2, texto.split("A sala é de vocês.", -1).length - 1, texto);   // o fim, e o fim revisto
        assertTrue(partida.jogadas().size() > 30);
    }

    @Test
    void oTerminalTambemMostraOArraial() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream saida = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new Painel(Partida.abrir(CADERNO, "sala-14", 14), saida).jogar(new Scanner("\n".repeat(12)));
        String texto = bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertTrue(texto.contains("-- rodada 11, ouro 1\narraial [*][*][*][*][*][*]\n"), texto);
        assertTrue(texto.contains("-- rodada 12, ouro 0\narraial [ ][ ][ ][*][ ][ ]\n"), texto);
    }

    // ---- casos de limite
    @Test
    void oTecladoPodeAcabarAntesDaBatalha() throws Exception {
        String saida = jogar("\n");
        assertFalse(saida.contains("A sala é de vocês.") || saida.contains("O grupo caiu."), saida);
    }

    @Test
    void semNadaParaDesfazerOPainelDiz() throws Exception {
        assertTrue(jogar("desfazer\nsair\n").endsWith("não há o que desfazer\n"));
    }

    // ---- a gravação: quem conhece o arquivo é a tela
    @Test
    void aGravacaoComDefeitoDizOArquivoEALinha(@TempDir Path pasta) throws Exception {
        Path arquivo = Files.write(pasta.resolve("torta.jogadas"), java.util.List.of("# a entrada da mina", "Ana"));
        var erro = assertThrows(IllegalArgumentException.class, () -> Painel.rever("", arquivo));
        assertEquals("torta.jogadas, linha 2: a jogada precisa de quem e dos números: Ana", erro.getMessage());
    }

    @Test
    void oArquivoGravadoSeReve(@TempDir Path pasta) throws Exception {
        Partida partida = Partida.abrir(CADERNO, "sala-10", 12);
        partida.rodada();
        Partida revista = Painel.rever("sala-10", Files.write(pasta.resolve("a.jogadas"), partida.jogadas()));
        revista.rodada();
        assertEquals(partida.quadro(), revista.quadro());
    }

    // ---- caso inválido
    @Test
    void nomeQueNaoEstaNaSala() throws Exception {
        assertTrue(jogar("Bruno\nsair\n").endsWith("ninguém aqui se chama Bruno\n"));
    }

    // ---- os testes que leem o código, e não o jogo
    @Test
    void aTelaSoConheceAPorta() throws IOException {
        TreeSet<String> usadas = new TreeSet<>();
        try (Stream<Path> arquivos = Files.walk(Path.of("src/main/java/tela"))) {
            for (Path arquivo : arquivos.filter(a -> a.toString().endsWith(".java")).toList()) {
                Matcher m = Pattern.compile("\\brpg\\.([A-Z]\\w*|\\*)").matcher(Files.readString(arquivo));
                while (m.find()) usadas.add(m.group(1));
            }
        }
        assertEquals(List.of("Assinatura", "Batalha", "Enredo", "Evento", "Fato", "Ouvinte", "Partida", "Previsao", "Quadro", "Situacao"), List.copyOf(usadas));
    }

    @Test
    void soAPortaEhPublica() throws IOException {
        List<String> publicas;
        try (Stream<Path> arquivos = Files.list(Path.of("src/main/java/rpg"))) {
            publicas = arquivos.filter(PainelTest::publica).map(a -> a.getFileName().toString()).sorted().toList();
        }
        assertEquals(List.of("Assinatura.java", "Batalha.java", "Caderno.java", "Enredo.java", "Evento.java", "Fato.java", "Memoria.java", "Ouvinte.java", "Partida.java", "Previsao.java",
                "Quadro.java", "Situacao.java"), publicas);
    }

    @Test
    void oMotorNaoConheceATela() throws IOException {
        try (Stream<Path> arquivos = Files.list(Path.of("src/main/java/rpg"))) {
            for (Path arquivo : arquivos.toList()) {
                assertFalse(Pattern.compile("\\btela\\.[A-Z]").matcher(Files.readString(arquivo)).find(), arquivo.toString());
            }
        }
    }

    static boolean publica(Path arquivo) {
        try {
            return Pattern.compile("(?m)^public ").matcher(Files.readString(arquivo)).find();
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
