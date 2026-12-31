package rpg;

import damas.Tabuleiro;

/** Abre o mapa de uma sala. Só aqui se sabe que existem dois formatos. */
class Mapas {
    private Mapas() {}

    static Chao daSala(Caderno caderno, String sala) {
        return caderno.pagina(sala, "mapa-antigo.txt").<Chao>map(linhas -> new MapaAntigo(new Tabuleiro(linhas)))
                .orElseGet(() -> new ChaoDeTexto(caderno.exigir(sala, "mapa.txt")));
    }
}
