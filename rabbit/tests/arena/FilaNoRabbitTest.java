package arena;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.rabbitmq.client.AMQP.BasicProperties;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.GetResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import java.util.function.BooleanSupplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Os testes de toda fila, herdados sem mudar uma linha, e os que só fazem sentido com um servidor. Precisa dele ligado. */
class FilaNoRabbitTest extends FilaTest {
    static final ConnectionFactory SERVIDOR = Servidor.com(Path.of(".env"));
    final String assunto = "teste-" + UUID.randomUUID();      // cada teste tem o seu, e um não atrapalha o outro

    @Override Fila nova() { return ouvinte("placar"); }

    FilaNoRabbit ouvinte(String quem) { return new FilaNoRabbit(SERVIDOR, assunto, quem); }

    interface PorFora { void com(Channel canal) throws Exception; }

    /** Fala com o servidor sem passar pela FilaNoRabbit. */
    static void porFora(PorFora que) throws Exception {
        try (Connection ligacao = SERVIDOR.newConnection(); Channel canal = ligacao.createChannel()) { que.com(canal); }
    }

    /** O servidor devolve à fila um instante depois de a ligação cair. */
    static void espere(String que, BooleanSupplier pronto) throws InterruptedException {
        for (int vez = 0; vez < 100 && !pronto.getAsBoolean(); vez++) Thread.sleep(50);
        assertTrue(pronto.getAsBoolean(), que);
    }

    @AfterEach
    void arrumar() throws Exception {
        porFora(canal -> {
            for (String quem : List.of("placar", "telao")) canal.queueDelete(assunto + "." + quem);
            canal.exchangeDelete(assunto);
        });
    }

    // ---- caso normal
    @Test
    void oQueNaoFoiConfirmadoFicaNoServidor() {
        try (Fila fila = nova()) {
            fila.guardar(UM);
            fila.guardar(DOIS);
            fila.confirmar(UM);
        }
        try (Fila fila = nova()) { assertEquals(Optional.of(DOIS), fila.proxima()); }
    }

    @Test
    void oQueViajaENumeroETexto() throws Exception {
        try (Fila fila = nova()) { fila.guardar(DOIS); }
        porFora(canal -> {
            GetResponse veio = canal.basicGet(assunto + ".placar", true);
            assertEquals("sexta/mesa-2/fim", veio.getProps().getMessageId());
            assertEquals("João e Zé", new String(veio.getBody(), UTF_8));
            assertEquals(2, veio.getProps().getDeliveryMode(), "2 é a que vai para o disco");
        });
    }

    @Test
    void cadaOuvinteTemASuaCopia() {
        try (Fila placar = nova(); Fila telao = ouvinte("telao")) {
            placar.guardar(UM);
            placar.confirmar(UM);
            assertEquals(0, placar.tamanho());
            assertEquals(Optional.of(UM), telao.proxima());
        }
    }

    // ---- casos de limite
    @Test
    void quemChegaDepoisNaoOuveOQuePassou() {
        try (Fila placar = nova()) {
            placar.guardar(UM);
            try (Fila telao = ouvinte("telao")) {
                placar.guardar(DOIS);
                assertEquals(1, telao.tamanho());
                assertEquals(Optional.of(DOIS), telao.proxima());
            }
        }
    }

    /** Dois programas na mesma fila dividem o trabalho. A ordem só vale para um. */
    @Test
    void oQueEstaNaMaoDeUmOOutroNaoVe() throws Exception {
        try (Fila outro = nova()) {
            try (Fila um = nova()) {
                um.guardar(UM);
                um.guardar(DOIS);
                assertEquals(Optional.of(UM), um.proxima());
                assertEquals(Optional.of(DOIS), outro.proxima());
                assertEquals(1, um.tamanho(), "o que o outro tem na mão não aparece");
                outro.confirmar(DOIS);
            }
            espere("quem caiu devolve", () -> outro.tamanho() == 1);
            assertEquals(Optional.of(UM), outro.proxima());
        }
    }

    /** O servidor, sozinho, desiste na vigésima. A porta promete que é a mesma até alguém confirmar. */
    @Test
    void trintaQuedasNaoPerdemAMensagem() throws Exception {
        try (Fila fila = nova()) { fila.guardar(UM); }
        for (int queda = 1; queda <= 30; queda++) {
            String qual = "depois da queda " + queda;
            try (Fila fila = nova()) { espere(qual, () -> fila.proxima().equals(Optional.of(UM))); }
        }
    }

    /** A Arena cai depois de o placar anotar e antes de confirmar. */
    @Test
    void aRepetidaChegaEOPlacarDescarta(@TempDir Path pasta) throws Exception {
        try (Placar placar = new Placar(pasta.resolve("placar.txt")); Fila recusadas = new FilaNaMemoria()) {
            Destino destino = m -> placar.anotar(m) == Placar.Nota.OUTRO_GANHADOR ? Destino.Recibo.RECUSADA : Destino.Recibo.FEITO;
            try (Fila fila = nova()) {
                new MesaDeTruco("sexta/mesa-1", "mineiro", p -> null, fila).acabou("Ana e Carla");
                destino.entregar(fila.proxima().orElseThrow());
            }
            try (Fila fila = nova()) {
                espere("a mensagem voltou", () -> fila.tamanho() == 1);
                assertEquals(1, new Entregador(fila, recusadas, destino, espera -> { }).entregar());
                assertEquals(0, fila.tamanho());
            }
        }
        assertEquals(List.of("sexta/mesa-1/fim;Ana e Carla"), Files.readAllLines(pasta.resolve("placar.txt")));
    }

    // ---- casos inválidos
    /** Sem nenhuma fila ligada ao assunto, o servidor confirma e joga fora. Quem guarda precisa saber. */
    @Test
    void semFilaQueOucaNaoEstaGuardado() throws Exception {
        try (Fila fila = nova()) {
            porFora(canal -> canal.queueDelete(assunto + ".placar"));
            assertThrows(IllegalStateException.class, () -> fila.guardar(UM));
            fila.guardar(UM);      // a segunda liga de novo e cria a fila
            assertEquals(Optional.of(UM), fila.proxima());
        }
    }

    /** O servidor desliga sem que ninguém tenha pedido nada. O que estava na mão já voltou para a fila dele. */
    @Test
    void aLigacaoCaiEntreDoisPedidos() throws Exception {
        List<Connection> ligacoes = new ArrayList<>();
        ConnectionFactory anota = new ConnectionFactory() {
            @Override public Connection newConnection() throws IOException {
                try { ligacoes.add(SERVIDOR.newConnection()); } catch (TimeoutException e) { throw new IOException(e); }
                return ligacoes.getLast();
            }
        };
        try (Fila fila = new FilaNoRabbit(anota, assunto, "placar")) {
            fila.guardar(UM);
            assertEquals(Optional.of(UM), fila.proxima());
            ligacoes.getLast().close();
            espere("conta uma vez só", () -> fila.tamanho() == 1);
            fila.confirmar(UM);
            assertEquals(0, fila.tamanho());
            assertEquals(2, ligacoes.size());
        }
        for (Connection ligacao : ligacoes) assertFalse(ligacao.isOpen(), "ninguém esqueceu uma ligação aberta");
    }

    @Test
    void semAFilaOPedidoFalhaEOSeguinteLigaDeNovo() throws Exception {
        try (Fila fila = nova()) {
            fila.guardar(UM);
            assertEquals(Optional.of(UM), fila.proxima());
            porFora(canal -> canal.queueDelete(assunto + ".placar"));
            assertThrows(IllegalStateException.class, fila::tamanho);
            fila.guardar(DOIS);
            assertEquals(1, fila.tamanho());
            assertEquals(Optional.of(DOIS), fila.proxima(), "o que estava na mão era da ligação antiga");
        }
    }

    /** Agora qualquer programa com a senha escreve na fila. */
    @Test
    void mensagemQueNaoENossaSeguraAFila() throws Exception {
        try (Fila fila = nova()) {
            porFora(canal -> canal.basicPublish(assunto, "", new BasicProperties(), "oi".getBytes(UTF_8)));
            espere("chegou", () -> fila.tamanho() == 1);
            for (int vez = 0; vez < 2; vez++) assertThrows(IllegalArgumentException.class, fila::proxima);
            assertEquals(1, fila.tamanho(), "ninguém a jogou fora");
        }
    }

    @Test
    void semServidorOuSemSenhaOErroAparece(@TempDir Path pasta) throws IOException {
        ConnectionFactory fechado = SERVIDOR.clone();
        fechado.setPort(1);
        assertEquals("o servidor de mensagens não respondeu",
                assertThrows(IllegalStateException.class, () -> new FilaNoRabbit(fechado, assunto, "placar")).getMessage());
        Path env = pasta.resolve(".env");
        assertTrue(assertThrows(IllegalStateException.class, () -> Servidor.com(env)).getMessage().startsWith("não achei"));
        Files.writeString(env, "RABBIT_SENHA=\n");
        assertTrue(assertThrows(IllegalStateException.class, () -> Servidor.com(env)).getMessage().startsWith("falta a linha RABBIT_SENHA"));
    }
}
