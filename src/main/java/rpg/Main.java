package rpg;

import java.nio.file.Path;
import java.util.Random;

// RPG do clube, protótipo. Escrito numa madrugada. -- B.
public class Main {
    public static void main(String[] args) throws Exception {
        // sem nada, a entrada da mina; com um nome, a sala: java rpg.Main sala-1
        Path pasta = args.length == 0 ? Path.of("campanha") : Path.of("campanha", args[0]);
        Jogo jogo = new Jogo(new Sorteio(new Random()));
        jogo.carregarMapa(pasta.resolve("mapa.txt"));
        jogo.carregarCampanha(pasta.resolve("campanha.txt"));
        jogo.batalha(30);
        jogo.gravar(Path.of("batalha.txt"));
        System.out.println("(a batalha ficou gravada em batalha.txt)");
    }
}
