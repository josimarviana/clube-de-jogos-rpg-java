package arena;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Duration;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.Test;

/** O lado da Arena, com um serviço de mentira do outro lado. */
class ArbitroNaRedeTest {
    private static final Pergunta ABERTURA = new Pergunta("damas", "", "22-18");

    /** Atende uma ligação só. Resposta null: desliga sem dizer nada. */
    private static ServerSocket servico(UnaryOperator<String> responder) throws IOException {
        ServerSocket entrada = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        Thread.ofVirtual().start(() -> {
            try (Socket quem = entrada.accept()) {
                String resposta = responder.apply(new BufferedReader(new InputStreamReader(quem.getInputStream(), UTF_8)).readLine());
                if (resposta != null) quem.getOutputStream().write(resposta.getBytes(UTF_8));
            } catch (IOException e) { /* o teste acabou antes */ }
        });
        return entrada;
    }

    private static Parecer perguntar(ServerSocket servico, Duration prazo) { return new ArbitroNaRede(servico.getLocalPort(), prazo).conferir(ABERTURA); }

    @Test
    void perguntaEOuveAResposta() throws IOException {
        String[] chegou = new String[1];
        try (var s = servico(p -> { chegou[0] = p; return "1;1;não;a captura é obrigatória\n"; })) {
            assertEquals(new Parecer.NaoVale("a captura é obrigatória"), perguntar(s, Motores.FOLGA));
        }
        assertEquals("1;1;damas;;22-18", chegou[0]);
    }

    @Test
    void oPrazoPassaESemRespostaNaoENao() throws IOException {
        long antes = System.nanoTime();
        try (var s = servico(p -> { dormir(3000); return "1;1;sim;pretas\n"; })) {
            assertEquals(new Parecer.SemResposta("passou de 200 ms"), perguntar(s, Duration.ofMillis(200)));
        }
        long levou = (System.nanoTime() - antes) / 1_000_000;
        assertTrue(levou >= 190 && levou < 2500, "levou " + levou + " ms");
    }

    @Test
    void quemDesligaNoMeioNaoRespondeu() throws IOException {
        try (var s = servico(p -> null)) { assertEquals(new Parecer.SemResposta("desligou sem responder"), perguntar(s, Motores.FOLGA)); }
    }

    @Test
    void portaFechada() throws IOException {
        int porta;
        try (ServerSocket s = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) { porta = s.getLocalPort(); }
        assertEquals(new Parecer.SemResposta("a ligação caiu"), new ArbitroNaRede(porta, Motores.FOLGA).conferir(ABERTURA));
    }

    @Test
    void cadaPerguntaTemOSeuNumero() throws IOException {
        try (Porteiro eco = Motores.abrir(Motores.deMentira("demora"))) {
            ArbitroNaRede arbitro = new ArbitroNaRede(eco.porta(), Motores.FOLGA);
            for (int i = 0; i < 3; i++) assertEquals(new Parecer.Vale("lance-" + i), arbitro.conferir(new Pergunta("damas", "", "lance-" + i)));
        }
    }

    @Test
    void semPrazoNaoSeLiga() {
        assertThrows(IllegalArgumentException.class, () -> new ArbitroNaRede(1, Duration.ZERO));
    }

    private static void dormir(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
