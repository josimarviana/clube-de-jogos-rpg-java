package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/** O mesmo exemplos.txt confere os dois lados: quem responde e quem pergunta. Nenhum teste daqui usa a rede. */
class ContratoTest {
    record Exemplo(String pedido, String resposta) {}

    private static Map<String, List<Exemplo>> exemplos() throws IOException {
        Map<String, List<Exemplo>> todos = new LinkedHashMap<>();
        String motor = "", pedido = "";
        for (String linha : Files.readAllLines(Motores.pasta("contrato/exemplos.txt"))) {
            if (linha.startsWith("## ")) todos.put(motor = linha.substring(3), new ArrayList<>());
            else if (linha.startsWith("> ")) pedido = linha.substring(2);
            else if (linha.startsWith("< ")) todos.get(motor).add(new Exemplo(pedido, linha.substring(2)));
        }
        return todos;
    }

    private static List<String> conversar(List<String> comando, List<String> pedidos) throws Exception {
        Process motor = new ProcessBuilder(comando).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        List<String> respostas = new ArrayList<>();
        try (BufferedReader de = motor.inputReader(StandardCharsets.UTF_8); var para = motor.outputWriter(StandardCharsets.UTF_8)) {
            for (String pedido : pedidos) {      // um de cada vez: a resposta tem de sair sem esperar o próximo
                para.write(pedido + "\n");
                para.flush();
                respostas.add(de.readLine());
            }
        } finally {
            if (!motor.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)) motor.destroyForcibly();
        }
        assertEquals(0, motor.exitValue(), "a entrada fechou, e o motor não terminou bem");
        return respostas;
    }

    @TestFactory
    Stream<DynamicTest> quemResponde() throws Exception {
        Map<String, List<Exemplo>> todos = exemplos();
        assertEquals(List.of("damas", "truco"), List.copyOf(todos.keySet()));
        Map<String, List<String>> comandos = Map.of("damas", Motores.damas(), "truco", Motores.truco());
        List<DynamicTest> testes = new ArrayList<>();
        for (String motor : todos.keySet()) {
            List<Exemplo> exemplos = todos.get(motor);
            List<String> respostas = conversar(comandos.get(motor), exemplos.stream().map(Exemplo::pedido).toList());
            for (int i = 0; i < exemplos.size(); i++) {
                String esperada = exemplos.get(i).resposta(), veio = respostas.get(i);
                testes.add(DynamicTest.dynamicTest(motor + ": " + exemplos.get(i).pedido(), () -> assertEquals(esperada, veio)));
            }
        }
        return testes.stream();
    }

    @TestFactory
    Stream<DynamicTest> quemPergunta() throws Exception {
        return exemplos().values().stream().flatMap(List::stream).map(e -> DynamicTest.dynamicTest(e.pedido(), () -> {
            String[] campos = e.pedido().split(";", -1), volta = e.resposta().split(";", -1);
            int numero = Integer.parseInt(campos[1]);
            assertEquals(e.pedido(), Linha.pedido(numero, new Pergunta(campos[2], campos[3], campos[4])));
            Parecer esperado = switch (volta[2]) {
                case "sim" -> new Parecer.Vale(volta[3]);
                case "não" -> new Parecer.NaoVale(volta[3]);
                default -> new Parecer.NaoEntendeu(volta[3]);
            };
            assertEquals(esperado, Linha.resposta(numero, e.resposta()));
        }));
    }

    /** Cada palavra da resposta aparece nos exemplos de cada motor. Sem isso, o contrato teria um canto sem conferir. */
    @Test
    void osExemplosPassamPelosTresCasos() throws IOException {
        for (var motor : exemplos().entrySet())
            for (String palavra : List.of(";sim;", ";não;", ";erro;"))
                assertTrue(motor.getValue().stream().anyMatch(e -> e.resposta().contains(palavra)), motor.getKey() + " sem " + palavra);
    }

    @Test
    void oMotorDizQuemEEQueRegrasConhece() throws Exception {
        assertEquals(List.of("1;7;sim;damas, regras até a aula 24"), conversar(Motores.damas(), List.of("1;7;oi;;")));
        assertEquals(List.of("1;7;sim;truco, regras da aula 27"), conversar(Motores.truco(), List.of("1;7;oi;;")));
    }

    @Test
    void oPedidoTortoTambemTemResposta() throws Exception {
        for (List<String> motor : List.of(Motores.damas(), Motores.truco()))
            assertEquals(List.of("1;5;erro;só falo a versão 1", "1;0;erro;só falo a versão 1", "1;0;erro;só falo a versão 1", "1;6;erro;o pedido tem 5 campos"),
                    conversar(motor, List.of("2;5;oi;;", "", "bom dia", "1;6;damas")));
    }

    @Test
    void aPartidaInteiraDasDamas() throws Exception {
        // as brancas tomam, as pretas tomam de volta; a vez troca a cada lance
        List<String> lances = List.of("22-18", "11-15", "18x11", "8x15", "21-17");
        String historia = "";
        List<String> pedidos = new ArrayList<>(), esperadas = new ArrayList<>();
        for (int i = 0; i < lances.size(); i++) {
            pedidos.add("1;" + i + ";damas;" + historia + ";" + lances.get(i));
            esperadas.add("1;" + i + ";sim;" + (i % 2 == 0 ? "pretas" : "brancas"));
            historia = (historia + " " + lances.get(i)).strip();
        }
        assertEquals(esperadas, conversar(Motores.damas(), pedidos));
    }

    /** Partida sorteada em que as pretas tomam tudo, no lance 30. */
    @Test
    void aPartidaDasDamasAcaba() throws Exception {
        String antes = "22-17 9-14 26-22 5-9 23-18 14x23 27x18 9-14 18x9 6x13 24-20 10-15 22-18 13x22 20-16 12x19 21-17 22x13"
                + " 25-21 15x22 31-26 22x31 21-17 13x22 32-27 31x24 29-25 22x29 30-25";
        assertEquals(List.of("1;1;sim;acabou", "1;2;não;não vale: 21-17"), conversar(Motores.damas(),
                List.of("1;1;damas;" + antes + ";29x22", "1;2;damas;" + antes + " 29x22;21-17")));
    }
}
