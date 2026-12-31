package rpg;

import java.util.ArrayList;
import java.util.List;

/** As casas do arraial e o que acende cada uma. Quem sabe se há luz é ele, e não a tela. */
class Arraial {
    private record Morada(String nome, Fonte fonte) {}

    private final List<Morada> moradas;

    private Arraial(List<Morada> moradas) { this.moradas = List.copyOf(moradas); }

    /** A sala pode trazer o arraial daquela noite. Sem ele, vale o de sempre. */
    static Arraial daSala(Caderno caderno, String sala) {
        return ler(caderno.pagina(sala, "arraial.txt").orElseGet(() -> caderno.exigir("", "arraial.txt")));
    }

    static Arraial ler(List<String> linhas) {
        List<Morada> moradas = new ArrayList<>();
        for (int n = 0; n < linhas.size(); n++) {
            String linha = linhas.get(n);
            if (linha.isBlank() || linha.startsWith("#")) continue;
            try {
                String[] c = linha.split(";", -1);
                if (c.length != 2 || c[0].isBlank()) throw new IllegalArgumentException("esperava casa;fonte");
                moradas.add(new Morada(c[0].strip(), Fontes.de(c[1].strip())));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("arraial.txt, linha " + (n + 1) + ": " + e.getMessage(), e);
            }
        }
        return new Arraial(moradas);
    }

    /** Como a rua está nesta noite. */
    List<Quadro.Casa> casas(Noite noite) {
        return moradas.stream().map(m -> new Quadro.Casa(m.nome(), m.fonte().acende(noite))).toList();
    }
}
