package arena;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Põe na rede um programa que só sabe ler uma linha e escrever outra. Não entende de jogo nenhum.
 * Só atende este computador (127.0.0.1): não há senha, e qualquer um que alcançasse a porta poderia usá-la.
 */
public final class Porteiro implements AutoCloseable {
    private static final int FILA = 50;      // quantos podem bater na porta ao mesmo tempo

    private final Process motor;
    private final BufferedReader doMotor;
    private final OutputStream paraOMotor;
    private final ServerSocket entrada;
    private final ReentrantLock umPorVez = new ReentrantLock();

    /** Abre o programa e uma porta livre, que o sistema escolhe. */
    public Porteiro(List<String> comando) throws IOException {
        entrada = new ServerSocket(0, FILA, InetAddress.getLoopbackAddress());
        try {
            motor = new ProcessBuilder(comando).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        } catch (IOException e) {
            entrada.close();
            throw e;
        }
        doMotor = leitor(motor.getInputStream());
        paraOMotor = motor.getOutputStream();
        Thread.ofVirtual().start(this::receber);
    }

    public int porta() { return entrada.getLocalPort(); }

    Process motor() { return motor; }

    private void receber() {
        while (!entrada.isClosed()) {
            try {
                Socket quem = entrada.accept();
                Thread.ofVirtual().start(() -> atender(quem));
            } catch (IOException e) {
                return;      // a porta fechou
            }
        }
    }

    private void atender(Socket quem) {
        try (quem; BufferedReader pedidos = leitor(quem.getInputStream())) {
            for (String pedido; (pedido = pedidos.readLine()) != null; ) {
                String resposta = perguntar(pedido);
                if (resposta == null) { close(); return; }      // o motor morreu: fecha a porta também
                quem.getOutputStream().write((resposta + "\n").getBytes(UTF_8));
            }
        } catch (IOException e) {
            // quem perguntou foi embora; o próximo não tem nada com isso
        }
    }

    /** O motor tem uma entrada só: duas perguntas ao mesmo tempo se misturariam. */
    private String perguntar(String pedido) {
        umPorVez.lock();
        try {
            paraOMotor.write((pedido + "\n").getBytes(UTF_8));
            paraOMotor.flush();
            return doMotor.readLine();
        } catch (IOException e) {
            return null;
        } finally {
            umPorVez.unlock();
        }
    }

    private static BufferedReader leitor(InputStream de) { return new BufferedReader(new InputStreamReader(de, UTF_8)); }

    /** Fecha a porta e a entrada do motor, que entende isso como o fim. Se não entender, é encerrado. */
    @Override public void close() {
        try { entrada.close(); } catch (IOException e) { /* já estava fechada */ }
        try { paraOMotor.close(); } catch (IOException e) { /* o motor já tinha ido */ }
        try {
            if (!motor.waitFor(2, TimeUnit.SECONDS)) motor.destroyForcibly().waitFor();
        } catch (InterruptedException e) {
            motor.destroyForcibly();
            Thread.currentThread().interrupt();
        }
    }
}
