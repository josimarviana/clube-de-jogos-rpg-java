package arena;

import java.io.IOException;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Noite de truco: o juiz cai, o placar demora a abrir, a Arena cai. Nenhum ponto se perde. Uso: arena.Noite PYTHON */
public final class Noite {
    private static final Duration PRAZO = Duration.ofMillis(500);

    private Noite() {}

    public static void main(String[] args) throws IOException, InterruptedException {
        Path pasta = Files.createTempDirectory("noite");
        try {
            jogar(new PrintStream(System.out, true, StandardCharsets.UTF_8), args[0], "arena/motores/truco/conversa.py", pasta, PRAZO);
        } finally {
            try (Stream<Path> tudo = Files.walk(pasta)) { for (Path p : tudo.sorted(Comparator.reverseOrder()).toList()) Files.delete(p); }
        }
    }

    static void jogar(PrintStream tela, String python, String truco, Path pasta, Duration prazo) throws IOException, InterruptedException {
        Path arquivo = pasta.resolve("fila.txt");
        try (Porteiro motor = new Porteiro(List.of(python, truco)); Fila recusadas = new FilaNaMemoria()) {
            Arbitro juiz = new ArbitroQueInsiste(acordado(motor, prazo), Pausa.DE_VERDADE, p -> tela.println("  esperando o juiz..."));
            int portaFechada;
            try (Fila fila = new FilaEmArquivo(arquivo)) {
                MesaDeTruco mesa1 = new MesaDeTruco("sexta/mesa-1", "mineiro", juiz, fila);
                vaza(tela, mesa1, "4♣ 7♠ 3♥ K♦");
                tela.println("-- o motor do truco cai --");
                motor.motor().destroyForcibly().waitFor();
                vaza(tela, mesa1, "3♠ 5♥ 2♣ 6♦");
                mesa1.acabou("Ana e Carla");
                tela.println("-- o placar ainda não abriu --");
                try (ServerSocket ninguem = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) { portaFechada = ninguem.getLocalPort(); }
                new Entregador(fila, recusadas, new PlacarNaRede(new ArbitroNaRede(portaFechada, prazo)), Pausa.DE_VERDADE).entregar();
                MesaDeTruco mesa2 = new MesaDeTruco("sexta/mesa-2", "mineiro", juiz, fila);
                vaza(tela, mesa2, "K♦ A♥ 4♠ 5♣");
                mesa2.acabou("Bruno e Davi");
                tela.println("avisos na fila: " + fila.tamanho());
            }
            try (Porteiro placar = placar(pasta)) {
                Arbitro rede = acordado(placar, prazo);
                Destino destino = new PlacarNaRede(rede);
                try (Fila fila = new FilaEmArquivo(arquivo)) {
                    tela.println("-- o placar abre --");
                    tela.println("avisos entregues: " + new Entregador(fila, recusadas, destino, Pausa.DE_VERDADE).entregar());
                    new MesaDeTruco("sexta/mesa-3", "mineiro", juiz, fila).acabou("Ana e Carla");
                    destino.entregar(fila.proxima().orElseThrow());
                    tela.println("-- a Arena cai depois de entregar e antes de confirmar --");
                }
                try (Fila fila = new FilaEmArquivo(arquivo)) {
                    tela.println("avisos na fila: " + fila.tamanho());
                    new Entregador(fila, recusadas, destino, Pausa.DE_VERDADE).entregar();
                    for (String dupla : List.of("Ana e Carla", "Bruno e Davi"))
                        tela.println(dupla + ": " + (rede.conferir(new Pergunta("vitorias", "", dupla)) instanceof Parecer.Vale v ? v.detalhe() : "?"));
                }
            }
        }
    }

    private static void vaza(PrintStream tela, MesaDeTruco mesa, String cartas) {
        tela.println(cartas + ": " + switch (mesa.jogar(cartas)) {
            case Parecer.Vale v -> v.detalhe().equals("cangou") ? "cangou" : "levou " + v.detalhe();
            case Parecer.NaoVale n -> "não vale (" + n.motivo() + ")";
            case Parecer.NaoEntendeu e -> "pergunta errada (" + e.motivo() + ")";
            case Parecer.SemResposta s -> "a vaza fica guardada (" + s.motivo() + ")";
        });
    }

    static Porteiro placar(Path pasta) throws IOException {
        return new Porteiro(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), "arena.ServicoDePlacar", pasta.resolve("placar.txt").toString()));
    }

    /** Um programa demora a abrir, e isso não é culpa da primeira pergunta. */
    private static Arbitro acordado(Porteiro porteiro, Duration prazo) {
        new ArbitroNaRede(porteiro.porta(), Duration.ofSeconds(10)).conferir(new Pergunta("oi", "", ""));
        return new ArbitroNaRede(porteiro.porta(), prazo);
    }
}
