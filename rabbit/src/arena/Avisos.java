package arena;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.rabbitmq.client.ConnectionFactory;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/**
 * Cada comando é um programa, e eles só se conhecem pelo servidor de mensagens.
 * Uso: preparar | acabou MESA QUEM | entregar | telao
 */
public final class Avisos {
    static final String ASSUNTO = "fim-de-partida";

    private Avisos() {}

    public static void main(String[] args) throws IOException {
        PrintStream tela = new PrintStream(System.out, true, UTF_8);
        String comando = args.length == 0 ? "" : args[0];
        try {
            switch (comando) {
                case "preparar" -> preparar(tela, Servidor.daqui());
                case "acabou" -> acabou(tela, Servidor.daqui(), args[1], args[2]);
                case "entregar" -> entregar(tela, Servidor.daqui());
                case "telao" -> telao(tela, Servidor.daqui());
                default -> tela.println("uso: preparar, ou acabou MESA QUEM, ou entregar, ou telao");
            }
        } catch (IllegalStateException e) {
            tela.println(e.getMessage());
            System.exit(1);
        }
    }

    /** Cria as filas antes da primeira partida: quem chega depois não ouve o que já passou. */
    static void preparar(PrintStream tela, ConnectionFactory servidor) {
        for (String ouvinte : List.of("placar", "telao")) new FilaNoRabbit(servidor, ASSUNTO, ouvinte).close();
        new FilaNoRabbit(servidor, "recusadas", "placar").close();
        tela.println("as filas estão prontas");
    }

    /** A mesa é a da aula 25. Ela não sabe onde a fila mora. */
    static void acabou(PrintStream tela, ConnectionFactory servidor, String mesa, String quem) {
        try (Fila fila = new FilaNoRabbit(servidor, ASSUNTO, "placar")) {
            new MesaDeTruco(mesa, "mineiro", semJuiz -> { throw new IllegalStateException("a partida já acabou"); }, fila).acabou(quem);
            tela.println("avisos na fila: " + fila.tamanho());
        }
    }

    /** O entregador e o placar também são os da aula 25. */
    static void entregar(PrintStream tela, ConnectionFactory servidor) throws IOException {
        try (Fila fila = new FilaNoRabbit(servidor, ASSUNTO, "placar"); Fila recusadas = new FilaNoRabbit(servidor, "recusadas", "placar");
                Porteiro placar = Noite.placar(Path.of(""))) {
            FimDaCampanha.entregar(tela, fila, recusadas, new PlacarNaRede(Noite.acordado(placar, Duration.ofSeconds(2))), Pausa.DE_VERDADE);
        }
    }

    /** Outro ouvinte do mesmo assunto, com a fila dele. Mostrar duas vezes não estraga nada, e por isso ele não guarda números. */
    static void telao(PrintStream tela, ConnectionFactory servidor) {
        try (Fila fila = new FilaNoRabbit(servidor, ASSUNTO, "telao"); Fila recusadas = new FilaNaMemoria()) {
            Destino luz = aviso -> {
                tela.println("no telão: " + aviso.texto() + " (" + aviso.numero() + ")");
                return Destino.Recibo.FEITO;
            };
            tela.println("avisos para o telão: " + new Entregador(fila, recusadas, luz, Pausa.DE_VERDADE).entregar());
        }
    }
}
