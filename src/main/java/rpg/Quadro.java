package rpg;

import java.util.List;

/** A mesa num instante, para quem vai desenhar. Só dados: mexer aqui não mexe na batalha. */
public record Quadro(int rodada, int ouro, List<String> mapa, List<Pessoa> pessoas) {
    public Quadro {
        mapa = List.copyOf(mapa);
        pessoas = List.copyOf(pessoas);
    }

    /** Quem está no mapa, de pé ou caído. */
    public record Pessoa(String nome, boolean heroi, int vida, int vidaCheia, String naMao, List<String> leva) {
        public Pessoa { leva = List.copyOf(leva); }
    }
}
