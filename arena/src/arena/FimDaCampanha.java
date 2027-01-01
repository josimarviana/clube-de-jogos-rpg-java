package arena;

import arquivos.Cadernos;
import arquivos.Cronicas;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import rpg.Caderno;
import rpg.Enredo;
import rpg.Fato;
import rpg.Situacao;

/**
 * Leva o fim da campanha ao placar, pela mesma fila do truco. Lê a crônica: o RPG não sabe que o placar existe.
 * Uso: arena.FimDaCampanha guardar MESA QUEM, e depois arena.FimDaCampanha entregar
 */
public final class FimDaCampanha {
    private FimDaCampanha() {}

    public static void main(String[] args) throws IOException {
        PrintStream tela = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        try (Fila fila = new FilaEmArquivo(Path.of("fila.txt"))) {
            if (args.length == 3 && args[0].equals("guardar")) {
                guardar(tela, Cadernos.daqui(), Cronicas.ler(Cronicas.ARQUIVO), fila, args[1], args[2]);
            } else if (args.length == 1 && args[0].equals("entregar")) {
                try (Porteiro placar = Noite.placar(Path.of("")); Fila recusadas = new FilaEmArquivo(Path.of("recusadas.txt"))) {
                    entregar(tela, fila, recusadas, new PlacarNaRede(Noite.acordado(placar, Duration.ofSeconds(2))), Pausa.DE_VERDADE);
                }
            } else {
                tela.println("uso: arena.FimDaCampanha guardar MESA QUEM, ou arena.FimDaCampanha entregar");
            }
        }
    }

    /** O número sai do assunto, como no truco: guardar duas vezes não dá dois pontos. */
    static void guardar(PrintStream tela, Caderno caderno, List<Fato> cronica, Fila fila, String mesa, String quem) {
        Optional<Enredo.Pagina> falta = Enredo.doCaderno(caderno).proxima(Situacao.de(cronica));
        if (falta.isPresent()) {
            String sala = falta.get().sala();
            tela.println("a campanha ainda não acabou: falta vencer " + (sala.isEmpty() ? "a entrada da mina" : sala));
            return;
        }
        fila.guardar(new Mensagem("campanha/" + mesa, quem));
        tela.println("avisos na fila: " + fila.tamanho());
    }

    static void entregar(PrintStream tela, Fila fila, Fila recusadas, Destino placar, Pausa pausa) {
        tela.println("avisos que saíram: " + new Entregador(fila, recusadas, placar, pausa).entregar());
        if (fila.tamanho() > 0) tela.println("o placar não respondeu, e ainda esperam: " + fila.tamanho());
        if (recusadas.tamanho() > 0) tela.println("recusados, para alguém olhar: " + recusadas.tamanho());
    }
}
