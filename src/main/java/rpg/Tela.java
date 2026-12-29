package rpg;

import java.util.ArrayList;
import java.util.List;

/** O que o jogador vê. Lê a mesa e devolve texto; nunca muda a batalha. */
class Tela {
    private final Jogo mesa;

    Tela(Jogo mesa) { this.mesa = mesa; }

    static String cor(int vida, int cheia) {
        if (vida * 2 < cheia) return "vermelha";
        if (vida * 3 < cheia * 2) return "amarela";
        return "verde";
    }

    static String barra(int vida, int cheia) {
        StringBuilder s = new StringBuilder("[");
        int cheios = Math.max(0, vida) * 10 / cheia;
        for (int k = 0; k < 10; k++) s.append(k < cheios ? "#" : ".");
        return s.append("] ").append(cor(vida, cheia)).toString();
    }

    /** O mapa, com a inicial de cada um. */
    List<String> mapa() {
        List<StringBuilder> d = new ArrayList<>();
        for (String linha : mesa.chao.linhas()) d.add(new StringBuilder(linha));
        for (int i = 0; i < mesa.nome.size(); i++) {
            int px = mesa.x.get(i), py = mesa.y.get(i);
            if (mesa.vida.get(i) <= 0 || px < 0) continue;
            if (py < d.size() && px < d.get(py).length()) d.get(py).setCharAt(px, mesa.nome.get(i).charAt(0));
        }
        return d.stream().map(StringBuilder::toString).toList();
    }

    /** O mapa, com as barras ao lado. */
    String desenho() {
        List<StringBuilder> d = new ArrayList<>();
        for (String linha : mapa()) d.add(new StringBuilder(linha));
        for (int i = 0, linha = 0; i < mesa.nome.size(); i++) {
            if (mesa.vida.get(i) <= 0 || mesa.x.get(i) < 0) continue;
            String barra = mesa.nome.get(i) + " " + barra(mesa.vida.get(i), mesa.vidaCheia.get(i));
            if (linha < d.size()) d.get(linha).append("  ").append(barra);
            else d.add(new StringBuilder(barra));
            linha++;
        }
        return String.join("\n", d);
    }

    /** Vale para uma pessoa e para um grupo de qualquer tamanho. */
    String linha(Parte parte) {
        int dePe = parte.soma(i -> mesa.vida.get(i) > 0 ? 1 : 0);
        int vida = parte.soma(i -> Math.max(0, mesa.vida.get(i)));
        return parte.nome() + ": " + dePe + " de pé, vida " + vida;
    }

    /** O esquadrão com os seus andares. */
    String arvore(Parte parte) { return String.join("\n", parte.linhas(this::linha)); }

    String resumo() {
        StringBuilder s = new StringBuilder("== fim:");
        for (int i = 0; i < mesa.nome.size(); i++) {
            if (mesa.x.get(i) < 0) continue;
            s.append(" ").append(mesa.nome.get(i)).append("=").append(Math.max(0, mesa.vida.get(i)));
        }
        return s.toString();
    }
}
