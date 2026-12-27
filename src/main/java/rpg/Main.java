package rpg;

import java.nio.file.Path;
import java.util.Random;

// RPG do clube, protótipo. Escrito numa madrugada. -- B.
public class Main {
    public static void main(String[] args) throws Exception {
        // sem nada, a entrada da mina; com um nome, a sala; com um número, a semente: java rpg.Main sala-3 7
        Path pasta = args.length == 0 ? Path.of("campanha") : Path.of("campanha", args[0]);
        Random acaso = args.length < 2 ? new Random() : new Random(Long.parseLong(args[1]));
        Jogo jogo = new Jogo(new Sorteio(acaso));
        jogo.carregarMapa(pasta.resolve("mapa.txt"));
        jogo.carregarCampanha(pasta.resolve("campanha.txt"));
        jogo.batalha(30);
        jogo.gravar(Path.of("batalha.txt"));
        System.out.println("(a batalha ficou gravada em batalha.txt)");
    }
}
