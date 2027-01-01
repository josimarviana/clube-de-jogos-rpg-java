package arena;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Três jogos, três linguagens, uma Arena. Uso: arena.Conferencia PROGRAMA-DAS-DAMAS PYTHON */
public final class Conferencia {
    private static final Duration PRAZO = Duration.ofMillis(500);

    private Conferencia() {}

    public static void main(String[] args) throws IOException, InterruptedException {
        PrintStream tela = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        try (Porteiro damas = new Porteiro(List.of(args[0]));
                Porteiro truco = new Porteiro(List.of(args[1], "arena/motores/truco/conversa.py"))) {
            acordar(damas);
            acordar(truco);
            Arena arena = new Arena(Map.of("xadrez", new ArbitroDeXadrez(),
                    "damas", new ArbitroNaRede(damas.porta(), PRAZO), "truco", new ArbitroNaRede(truco.porta(), PRAZO)));
            dizer(tela, arena, new Pergunta("xadrez", "f2f3 e7e5 g2g4", "d8h4"));
            dizer(tela, arena, new Pergunta("damas", "22-18 11-15", "18x11"));
            dizer(tela, arena, new Pergunta("damas", "22-18 11-15", "21-17"));
            dizer(tela, arena, new Pergunta("truco", "mineiro", "4♣ 7♠ 3♥ K♦"));
            tela.println("-- o motor das damas cai --");
            damas.motor().destroyForcibly().waitFor();
            dizer(tela, arena, new Pergunta("damas", "", "22-18"));
            dizer(tela, arena, new Pergunta("truco", "paulista 6♥", "4♣ 7♠ 3♥ K♦"));
            dizer(tela, arena, new Pergunta("xadrez", "", "e2e5"));
        }
    }

    /** Um programa demora a abrir, e isso não é culpa da primeira pergunta. */
    private static void acordar(Porteiro porteiro) {
        new ArbitroNaRede(porteiro.porta(), Duration.ofSeconds(10)).conferir(new Pergunta("oi", "", ""));
    }

    private static void dizer(PrintStream tela, Arbitro arena, Pergunta p) {
        tela.println(p.jogo() + " " + p.jogada() + ": " + switch (arena.conferir(p)) {
            case Parecer.Vale v -> "vale (" + v.detalhe() + ")";
            case Parecer.NaoVale n -> "não vale (" + n.motivo() + ")";
            case Parecer.NaoEntendeu e -> "pergunta errada (" + e.motivo() + ")";
            case Parecer.SemResposta s -> "a mesa espera (" + s.motivo() + ")";
        });
    }
}
