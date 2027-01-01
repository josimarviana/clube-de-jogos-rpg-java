package tela;

import arquivos.Cadernos;
import arquivos.CronicaEmArquivo;
import arquivos.Cronicas;
import controle.Campanha;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Random;
import java.util.Scanner;
import java.util.function.LongUnaryOperator;
import rpg.Enredo;

/** A campanha inteira no terminal, sala por sala. Dá para sair no meio e voltar outro dia. */
public class Jornada {
    private final Campanha campanha;
    private final PrintStream saida;
    private String ato = "";

    Jornada(Campanha campanha, PrintStream saida) {
        this.campanha = campanha;
        this.saida = saida;
    }

    public static void main(String[] args) {
        // sem nada, a sorte do dia; com um número, sempre a mesma campanha: java tela.Jornada 7
        LongUnaryOperator sorte = args.length == 0 ? n -> new Random().nextLong() : n -> Long.parseLong(args[0]) + n;
        Campanha campanha = new Campanha(Cadernos.daqui(), new CronicaEmArquivo(Cronicas.ARQUIVO), sorte);
        new Jornada(campanha, System.out).jogar(new Scanner(System.in));
    }

    void jogar(Scanner teclado) {
        while (!campanha.acabou()) {
            abrirPagina(campanha.pagina());
            Painel painel = new Painel(campanha.partida(), saida);
            do {
                if (!painel.jogar(teclado)) return;   // foi embora: o que já acabou está guardado
            } while (!seguir());
        }
        Enredo.Fim fim = campanha.fim();
        abrirAto(fim.ato());
        fim.falas().forEach(saida::println);
        saida.println("arraial " + Painel.rua(fim.rua()));
        saida.println(campanha.salas() + " salas em " + campanha.batalhas() + " batalhas");
    }

    private void abrirPagina(Enredo.Pagina pagina) {
        abrirAto(pagina.ato());
        pagina.falas().forEach(saida::println);
        saida.println("-- " + Cronica.nome(pagina.sala()) + ", " + (campanha.vencidas() + 1) + " de " + campanha.salas()
                + " (no fim da batalha, escreva seguir)");
    }

    private void abrirAto(String nome) {
        if (!nome.equals(ato)) saida.println("\n== " + nome);
        ato = nome;
    }

    private boolean seguir() {
        try {
            campanha.seguir();
            return true;
        } catch (UncheckedIOException e) {
            saida.println(e.getMessage() + "; a batalha continua aqui");
            return false;
        }
    }
}
