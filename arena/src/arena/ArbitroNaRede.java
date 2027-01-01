package arena;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/** Pergunta a um motor que está em outro programa. Liga, pergunta, espera até o prazo e desliga. */
public final class ArbitroNaRede implements Arbitro {
    private final int porta;
    private final int prazo;      // em milissegundos
    private final AtomicInteger numeros = new AtomicInteger();

    public ArbitroNaRede(int porta, Duration prazo) {
        this.porta = porta;
        this.prazo = Math.toIntExact(prazo.toMillis());
        if (this.prazo <= 0) throw new IllegalArgumentException("sem prazo, a Arena espera para sempre");
    }

    @Override public Parecer conferir(Pergunta pergunta) {
        int numero = numeros.incrementAndGet();
        String pedido = Linha.pedido(numero, pergunta);
        try (Socket ligacao = new Socket()) {
            ligacao.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), porta), prazo);
            ligacao.setSoTimeout(prazo);
            ligacao.getOutputStream().write((pedido + "\n").getBytes(UTF_8));
            String linha = new BufferedReader(new InputStreamReader(ligacao.getInputStream(), UTF_8)).readLine();
            if (linha == null) return new Parecer.SemResposta("desligou sem responder");
            return Linha.resposta(numero, linha);
        } catch (SocketTimeoutException e) {
            return new Parecer.SemResposta("passou de " + prazo + " ms");
        } catch (IOException e) {
            return new Parecer.SemResposta("a ligação caiu");
        }
    }
}
