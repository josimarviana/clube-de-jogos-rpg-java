package arena;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.rabbitmq.client.AMQP.BasicProperties;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.GetResponse;
import com.rabbitmq.client.ShutdownSignalException;
import com.rabbitmq.client.ConnectionFactory;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeoutException;

/**
 * A fila mora num servidor de mensagens. Quem guarda fala com um assunto; cada ouvinte tem a sua fila, com a sua cópia.
 * Se a ligação cai, o pedido falha, e o seguinte liga de novo. O que estava na mão volta para a fila.
 * Por que existe: decisoes/0013-um-servidor-de-mensagens-num-modulo-a-parte.md
 */
public final class FilaNoRabbit implements Fila {
    static final long PRAZO = 5_000;      // ms para o servidor dizer que guardou

    private final ConnectionFactory servidor;
    private final String assunto;
    private final String fila;
    private Channel canal;
    private GetResponse naMao;      // o servidor já nos deu, e ainda não confirmamos
    private volatile boolean ninguemOuve;

    public FilaNoRabbit(ConnectionFactory servidor, String assunto, String ouvinte) {
        this.servidor = servidor;
        this.assunto = assunto;
        this.fila = assunto + "." + ouvinte;
        pedir(aberto -> null);      // se o servidor não está lá, é melhor saber agora
    }

    @Override public synchronized void guardar(Mensagem mensagem) {
        BasicProperties etiqueta = new BasicProperties.Builder().messageId(mensagem.numero()).deliveryMode(2).build();
        pedir(aberto -> {
            ninguemOuve = false;
            aberto.basicPublish(assunto, "", true, etiqueta, mensagem.texto().getBytes(UTF_8));
            aberto.waitForConfirmsOrDie(PRAZO);      // só volta quando está no disco do servidor
            if (ninguemOuve) throw new IOException("nenhuma fila ouve " + assunto);
            return null;
        });
    }

    @Override public synchronized Optional<Mensagem> proxima() {
        if (naMao == null || !canal.isOpen()) naMao = pedir(aberto -> aberto.basicGet(fila, false));
        return Optional.ofNullable(naMao).map(FilaNoRabbit::ler);
    }

    private static Mensagem ler(GetResponse veio) {
        String numero = veio.getProps().getMessageId();
        if (numero == null) throw new IllegalArgumentException("a fila não entende a mensagem: veio sem número");
        return new Mensagem(numero, new String(veio.getBody(), UTF_8));
    }

    @Override public synchronized void confirmar(Mensagem mensagem) {
        if (!Optional.of(mensagem).equals(proxima())) throw new IllegalStateException("não é a próxima: " + mensagem);
        long entrega = naMao.getEnvelope().getDeliveryTag();
        pedir(aberto -> { aberto.basicAck(entrega, false); return null; });
        naMao = null;
    }

    /** As que esperam no servidor e a que está conosco. As que outro programa tem na mão não aparecem. */
    @Override public synchronized int tamanho() {
        int esperam = pedir(aberto -> aberto.queueDeclarePassive(fila).getMessageCount());
        return esperam + (naMao == null ? 0 : 1);
    }

    @Override public synchronized void close() { desligar(); }

    private interface Pedido<T> { T a(Channel aberto) throws IOException, TimeoutException, InterruptedException; }

    private <T> T pedir(Pedido<T> pedido) {
        try {
            if (canal == null || !canal.isOpen()) ligar();
            return pedido.a(canal);
        } catch (IOException | TimeoutException | ShutdownSignalException e) {
            desligar();
            throw new IllegalStateException("o servidor de mensagens não respondeu", e);
        } catch (InterruptedException e) {
            desligar();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrompido, sem saber se o servidor guardou", e);
        }
    }

    private void ligar() throws IOException, TimeoutException {
        naMao = null;
        canal = servidor.newConnection().createChannel();
        canal.exchangeDeclare(assunto, "fanout", true);      // entrega uma cópia a cada fila ligada a ele
        canal.queueDeclare(fila, true, false, false, Map.of(
                "x-queue-type", "quorum",            // vai ao disco antes de confirmar
                "x-delivery-limit", -1));            // sem isto, a vigésima queda jogaria a mensagem fora
        canal.queueBind(fila, assunto, "");
        canal.confirmSelect();
        canal.addReturnListener(devolvida -> ninguemOuve = true);
    }

    /** O servidor percebe que fomos embora e devolve à fila o que estava na mão. */
    private void desligar() {
        naMao = null;
        if (canal == null) return;
        canal.getConnection().abort();
        canal = null;
    }
}
