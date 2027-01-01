package tela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import arquivos.CronicaEmArquivo;
import controle.Campanha;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A campanha no terminal, com o teclado combinado e a crônica numa pasta que some. */
class JornadaTest {
    static final String SALA = "\n".repeat(60) + "seguir\n";
    @TempDir Path pasta;

    String jogar(String teclas, long semente, Path cronica) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Campanha campanha = new Campanha(PainelTest.CADERNO, new CronicaEmArquivo(cronica), n -> semente + n);
        new Jornada(campanha, new PrintStream(bytes, true, StandardCharsets.UTF_8)).jogar(new Scanner(teclas));
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    static List<String> aberturas(String saida) { return saida.lines().filter(l -> l.startsWith("== ") || l.contains("escreva seguir")).toList(); }

    // ---- caso normal
    @Test
    void aCampanhaInteiraNoTerminal() {
        String saida = jogar(SALA.repeat(17), 7, pasta.resolve("c.fatos"));
        assertTrue(saida.startsWith("""

                == A bateia vazia
                O ouro do córrego acendia as lamparinas. Um dia, a bateia voltou vazia.
                A Fidalga Mariana mandou chamar os heróis.
                -- a entrada da mina, 1 de 15 (no fim da batalha, escreva seguir)
                Desçam a mina.
                """), saida.substring(0, 400));
        assertTrue(saida.endsWith("""

                == O que acende uma cidade
                Atrás da pedra, pedra. Ninguém levou o ouro. Ele acabou.
                A carta foi lida inteira, em voz alta.
                O arraial votou com milho e feijão. Deu milho: ficar.
                O Zinabre tirou a mão da pedra, e o morro não caiu.
                Hoje é noite de feira.
                arraial [*][*][*][*][*][*]
                15 salas em 17 batalhas
                """), saida.substring(saida.length() - 600));
        assertEquals(List.of("== A bateia vazia", "== Quem levou?", "== O que acende uma cidade"),
                saida.lines().filter(l -> l.startsWith("== ")).toList());
    }

    @Test
    void quemSaiVoltaNaSalaQueFalta() {
        Path cronica = pasta.resolve("c.fatos");
        jogar(SALA.repeat(2) + "sair\n", 7, cronica);
        assertEquals(List.of("== A bateia vazia", "-- sala-2, 3 de 15 (no fim da batalha, escreva seguir)"), aberturas(jogar("sair\n", 7, cronica)));
    }

    // ---- casos de limite
    @Test
    void seguirAntesDoFimNaoLevaALugarNenhum() {
        String saida = jogar("seguir\n\nseguir\n", 7, pasta.resolve("c.fatos"));
        assertEquals(2, saida.split("a batalha ainda não acabou", -1).length - 1);
        assertFalse(Files.exists(pasta.resolve("c.fatos")));
    }

    @Test
    void comACampanhaVencidaSoVemAUltimaCena() {
        Path cronica = pasta.resolve("c.fatos");
        jogar(SALA.repeat(17), 7, cronica);
        assertTrue(jogar("", 7, cronica).startsWith("\n== O que acende uma cidade\n"));
    }

    @Test
    void semLugarParaGuardarOJogoDizENaoAnda() {
        Path semPasta = pasta.resolve("nao-existe").resolve("c.fatos");
        String saida = jogar(SALA + "sair\n", 7, semPasta);
        assertTrue(saida.contains("não deu para guardar em " + semPasta + "; a batalha continua aqui\n"), saida);
        assertEquals(2, aberturas(saida).size());
    }
}
