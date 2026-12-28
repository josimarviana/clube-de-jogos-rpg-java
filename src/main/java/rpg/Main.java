package rpg;

import java.nio.file.Path;
import java.util.Random;

// RPG do clube, protótipo. Escrito numa madrugada. -- B.
public class Main {
    public static void main(String[] args) throws Exception {
        // sem nada, a entrada da mina; com um nome, a sala; com um número, a semente: java rpg.Main sala-3 7
        // com mais um número, quantas vezes se pode tentar a sala: java rpg.Main sala-6 7 10
        Path pasta = args.length == 0 ? Path.of("campanha") : Path.of("campanha", args[0]);
        Random acaso = args.length < 2 ? new Random() : new Random(Long.parseLong(args[1]));
        int tentativas = args.length < 3 ? 1 : Integer.parseInt(args[2]);
        Jogo jogo = new Jogo(new Sorteio(acaso));
        jogo.carregarMapa(pasta.resolve("mapa.txt"));
        jogo.carregarCampanha(pasta.resolve("campanha.txt"));
        Marca giz = new Marca(jogo);
        jogo.batalha(30);
        for (int t = 2; t <= tentativas && !jogo.venceram(); t++) {
            System.out.println("\n== os heróis voltam para o giz: tentativa " + t);
            jogo = giz.voltar();
            jogo.batalha(30);
        }
        jogo.gravar(Path.of("batalha.txt"));
        System.out.println("(a batalha ficou gravada em batalha.txt)");
    }
}
