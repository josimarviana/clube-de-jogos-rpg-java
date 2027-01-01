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
 * Se o motor cai, abre outro. Não repete a pergunta: quem perguntou é que sabe se pode.
 */
public final class Porteiro implements AutoCloseable {
    private static final int FILA = 50;      // quantos podem bater na porta ao mesmo tempo
    static final int QUEDAS = 5;             // seguidas, sem nenhuma resposta: o defeito não é passageiro

    private final List<String> comando;
    private final ServerSocket entrada;
    private volatile Process motor;
    private BufferedReader doMotor;
    private OutputStream paraOMotor;
    private int quedas;
    private boolean fechado;
    private final ReentrantLock umPorVez = new ReentrantLock();

    /** Abre o programa e uma porta livre, que o sistema escolhe. */
    public Porteiro(List<String> comando) throws IOException {
        this.comando = List.copyOf(comando);
        entrada = new ServerSocket(0, FILA, InetAddress.getLoopbackAddress());
        try {
            abrirMotor();
        } catch (IOException e) {
            entrada.close();
            throw e;
        }
        Thread.ofVirtual().start(this::receber);
    }

    /** Depois de fechado, não abre mais nada: senão sobraria um motor sem dono. */
    private synchronized void abrirMotor() throws IOException {
        if (fechado) throw new IOException("o porteiro já foi embora");
        motor = new ProcessBuilder(comando).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        doMotor = leitor(motor.getInputStream());
        paraOMotor = motor.getOutputStream();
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
                if (resposta == null) return;      // desliga sem responder, e quem perguntou decide o que fazer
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
            String resposta = doMotor.readLine();
            if (resposta != null) quedas = 0;
            else trocarMotor();
            return resposta;
        } catch (IOException e) {
            trocarMotor();
            return null;
        } finally {
            umPorVez.unlock();
        }
    }

    private void trocarMotor() {
        motor.destroyForcibly();
        try {
            if (++quedas < QUEDAS) abrirMotor();
            else close();      // abrir de novo não está adiantando: fecha a porta, e alguém vem olhar
        } catch (IOException e) {
            close();
        }
    }

    private static BufferedReader leitor(InputStream de) { return new BufferedReader(new InputStreamReader(de, UTF_8)); }

    /** Fecha a porta e a entrada do motor, que entende isso como o fim. Se não entender, é encerrado. */
    @Override public void close() {
        Process ultimo;
        synchronized (this) {
            fechado = true;
            ultimo = motor;
        }
        try { entrada.close(); } catch (IOException e) { /* já estava fechada */ }
        try { ultimo.getOutputStream().close(); } catch (IOException e) { /* o motor já tinha ido */ }
        try {
            if (!ultimo.waitFor(2, TimeUnit.SECONDS)) ultimo.destroyForcibly().waitFor();
        } catch (InterruptedException e) {
            ultimo.destroyForcibly();
            Thread.currentThread().interrupt();
        }
    }
}
