package rpg;

import java.nio.file.Path;
import java.util.Random;

// RPG do clube, protótipo. Escrito numa madrugada. -- B.
public class Main {
    public static void main(String[] args) throws Exception {
        Jogo jogo = new Jogo(new Random());
        jogo.carregarMapa(Path.of("campanha/mapa.txt"));
        jogo.carregarCampanha(Path.of("campanha/campanha.txt"));
        jogo.batalha(30);
        jogo.gravar(Path.of("batalha.txt"));
        System.out.println("(a batalha ficou gravada em batalha.txt)");
    }
}
