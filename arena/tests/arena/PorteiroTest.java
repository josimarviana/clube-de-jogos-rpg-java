package arena;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

/** Os motores de verdade atrás do porteiro, e os motores de mentira que dão trabalho. */
class PorteiroTest {
    private static Arbitro para(Porteiro p) { return new ArbitroNaRede(p.porta(), Motores.FOLGA); }

    private static Pergunta lance(String jogada) { return new Pergunta("damas", "", jogada); }

    @Test
    void osTresJogosRespondemAMesmaArena() throws Exception {
        try (Porteiro damas = Motores.abrir(Motores.damas()); Porteiro truco = Motores.abrir(Motores.truco())) {
            Arena arena = new Arena(Map.of("damas", para(damas), "truco", para(truco), "xadrez", new ArbitroDeXadrez()));
            assertEquals(new Parecer.Vale("pretas"), arena.conferir(new Pergunta("damas", "22-18 11-15", "18x11")));
            assertEquals(new Parecer.NaoVale("a captura é obrigatória"), arena.conferir(new Pergunta("damas", "22-18 11-15", "21-17")));
            assertEquals(new Parecer.Vale("1"), arena.conferir(new Pergunta("truco", "paulista 6♥", "4♣ 7♠ 3♥ K♦")));
            assertEquals(new Parecer.Vale("pretas"), arena.conferir(new Pergunta("xadrez", "", "e2e4")));
            assertEquals(new Parecer.NaoEntendeu("ninguém aqui entende de peteca"), arena.conferir(new Pergunta("peteca", "", "saque")));
        }
    }

    @Test
    void umMotorCaiEOsOutrosContinuam() throws Exception {
        try (Porteiro damas = Motores.abrir(Motores.damas()); Porteiro truco = Motores.abrir(Motores.truco())) {
            Arena arena = new Arena(Map.of("damas", para(damas), "truco", para(truco), "xadrez", new ArbitroDeXadrez()));
            damas.motor().destroyForcibly().waitFor();
            Parecer parecer = null;
            for (int vez = 0; vez < 100 && !new Parecer.SemResposta("a ligação caiu").equals(parecer); vez++) {      // o sistema leva um instante para fechar a porta
                parecer = assertInstanceOf(Parecer.SemResposta.class, arena.conferir(lance("22-18")));
                Thread.sleep(10);
            }
            assertEquals(new Parecer.SemResposta("a ligação caiu"), parecer, "sem motor, a porta fecha");
            assertEquals(new Parecer.Vale("0"), arena.conferir(new Pergunta("truco", "mineiro", "4♣ 7♠ 3♥ K♦")));
            assertEquals(new Parecer.Vale("pretas"), arena.conferir(new Pergunta("xadrez", "", "e2e4")));
        }
    }

    /** O lance que passou do prazo foi jogado do outro lado. A resposta dele não pode servir para a pergunta seguinte. */
    @Test
    void aRespostaAtrasadaNaoServeParaAProxima() throws Exception {
        try (Porteiro lento = Motores.abrir(Motores.deMentira("demora"))) {
            assertEquals(new Parecer.SemResposta("passou de 100 ms"), new ArbitroNaRede(lento.porta(), Duration.ofMillis(100)).conferir(lance("devagar")));
            assertEquals(new Parecer.Vale("depressa"), para(lento).conferir(lance("depressa")));
        }
    }

    @Test
    void oPrintEsquecidoNaoViraParecer() throws Exception {
        try (Porteiro p = Motores.abrir(Motores.deMentira("fala_demais"))) {
            Arbitro arbitro = para(p);
            assertEquals(new Parecer.Vale("a"), arbitro.conferir(lance("a")));
            for (String jogada : List.of("espia", "b", "c")) assertInstanceOf(Parecer.SemResposta.class, arbitro.conferir(lance(jogada)), jogada);
        }
    }

    @Test
    void muitasPerguntasAoMesmoTempoNaoSeMisturam() throws Exception {
        try (Porteiro truco = Motores.abrir(Motores.truco()); var mesas = Executors.newVirtualThreadPerTaskExecutor()) {
            Arbitro arbitro = para(truco);
            List<Future<Parecer>> pareceres = new ArrayList<>();
            for (int i = 0; i < 40; i++) {      // menos que a FILA do porteiro: no Windows, quem passa dela é recusado
                String vaza = i % 2 == 0 ? "4♣ 7♠ 3♥ K♦" : "3♥ 3♠ K♦ A♥", leva = i % 2 == 0 ? "0" : "cangou";
                pareceres.add(mesas.submit(() -> {
                    Parecer p = null;
                    for (int vez = 0; vez < 5; vez++)
                        if (!(p = arbitro.conferir(new Pergunta("truco", "mineiro", vaza))).equals(new Parecer.Vale(leva))) return p;
                    return p;
                }));
            }
            for (int i = 0; i < 40; i++) assertEquals(new Parecer.Vale(i % 2 == 0 ? "0" : "cangou"), pareceres.get(i).get(), "mesa " + i);
        }
    }

    @Test
    void quemLigaEFicaCaladoNaoSeguraOsOutros() throws Exception {
        try (Porteiro truco = Motores.abrir(Motores.truco()); Socket calado = new Socket(InetAddress.getLoopbackAddress(), truco.porta())) {
            assertTrue(calado.isConnected());
            assertEquals(new Parecer.Vale("0"), para(truco).conferir(new Pergunta("truco", "mineiro", "4♣ 7♠ 3♥ K♦")));
        }
    }

    @Test
    void soEsteComputadorAlcancaAPorta() throws Exception {
        try (Porteiro truco = Motores.abrir(Motores.truco())) {
            for (NetworkInterface rede : NetworkInterface.networkInterfaces().filter(r -> { try { return r.isUp() && !r.isLoopback(); } catch (IOException e) { return false; } }).toList())
                for (InetAddress endereco : rede.inetAddresses().filter(java.net.Inet4Address.class::isInstance).toList())
                    assertThrows(IOException.class, () -> { try (Socket s = new Socket()) { s.connect(new java.net.InetSocketAddress(endereco, truco.porta()), 1000); } }, endereco.toString());
        }
    }

    @Test
    void fecharOPorteiroEncerraOMotor() throws Exception {
        Porteiro truco = Motores.abrir(Motores.truco());
        Process motor = truco.motor();
        assertTrue(motor.isAlive());
        truco.close();
        assertFalse(motor.isAlive());
        assertEquals(0, motor.exitValue(), "saiu por conta própria, quando a entrada fechou");
        assertEquals(new Parecer.SemResposta("a ligação caiu"), para(truco).conferir(lance("22-18")));
        truco.close();      // fechar de novo não faz mal
    }

    @Test
    void oTeimosoTambemSai() throws Exception {
        Porteiro teimoso = Motores.abrir(Motores.deMentira("teimoso"));
        teimoso.close();
        assertFalse(teimoso.motor().isAlive());
    }

    @Test
    void programaQueNaoExiste() {
        assertThrows(IOException.class, () -> new Porteiro(List.of("motor-que-ninguem-escreveu")));
    }
}
