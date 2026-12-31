package tela;

import java.util.LinkedHashMap;
import java.util.Map;

/** As barras de vida, ao vivo. Uma só para o programa todo, para o motor achar fácil. -- B. */
public class Barras {
    static final Map<String, String> TODAS = new LinkedHashMap<>();

    /** O motor avisa por aqui. */
    public static void mudou(String nome, int vida, int vidaCheia) {
        TODAS.put(nome, String.format("%-10s [%s] %d/%d", nome, desenho(vida, vidaCheia), vida, vidaCheia));
    }

    static String desenho(int vida, int vidaCheia) {
        int cheios = (vida * 10 + vidaCheia - 1) / vidaCheia;   // quem está de pé tem pelo menos um #
        return "#".repeat(cheios) + ".".repeat(10 - cheios);
    }
}
