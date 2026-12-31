package tela;

import arquivos.Cadernos;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import rpg.Batalha;

/** Era o Main do protótipo: a batalha inteira de uma vez, com o texto gravado no fim. */
public class Corrida {
    public static void main(String[] args) throws IOException {
        // sem nada, a entrada da mina; com um nome, a sala; com um número, a semente: java tela.Corrida sala-3 7
        // com mais um número, quantas vezes se pode tentar a sala: java tela.Corrida sala-6 7 10
        String sala = args.length == 0 ? "" : args[0];
        long semente = args.length < 2 ? new Random().nextLong() : Long.parseLong(args[1]);
        int tentativas = args.length < 3 ? 1 : Integer.parseInt(args[2]);
        String texto = Batalha.inteira(Cadernos.daqui(), sala, semente, tentativas, System.out::println);
        Files.writeString(Path.of("batalha.txt"), texto);
        System.out.println("(a batalha ficou gravada em batalha.txt)");
    }
}
