package rpg;

import java.util.List;

/** Tudo o que se vê num instante, para quem vai desenhar. Só dados: mexer aqui não mexe na batalha. */
public record Quadro(int rodada, int ouro, List<String> mapa, List<Pessoa> pessoas, List<Casa> casas, List<String> diario) {
    public Quadro {
        mapa = List.copyOf(mapa);
        pessoas = List.copyOf(pessoas);
        casas = List.copyOf(casas);
        diario = List.copyOf(diario);
    }

    /** Quem está no mapa, de pé ou caído. */
    public record Pessoa(String nome, boolean heroi, int vida, int vidaCheia, String naMao, List<String> leva,
            int coluna, int linha) {
        public Pessoa { leva = List.copyOf(leva); }
    }

    /** Uma casa do arraial, com luz ou sem luz na janela. */
    public record Casa(String nome, boolean acesa) {}
}
