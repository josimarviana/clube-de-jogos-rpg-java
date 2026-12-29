package rpg;

import damas.Tabuleiro;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Abre o mapa de uma sala. Só aqui se sabe que existem dois formatos. */
class Mapas {
    private Mapas() {}

    static Chao daSala(Path pasta) throws IOException {
        Path antigo = pasta.resolve("mapa-antigo.txt");
        if (Files.exists(antigo)) return new MapaAntigo(new Tabuleiro(Files.readAllLines(antigo)));
        return new ChaoDeTexto(Files.readAllLines(pasta.resolve("mapa.txt")));
    }
}
