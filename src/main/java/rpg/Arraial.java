package rpg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** As casas do arraial e o que acende cada uma. Quem sabe se há luz é ele, e não a tela. */
class Arraial {
    /** O que acende uma lamparina. */
    enum Fonte {
        OURO("ouro") { @Override boolean acende(int ouro) { return ouro > 0; } },   // vem do cofre, que é um só
        OLEO("óleo") { @Override boolean acende(int ouro) { return true; } };       // vem da horta de quem o fez

        private final String palavra;

        Fonte(String palavra) { this.palavra = palavra; }

        abstract boolean acende(int ouro);
    }

    private record Morada(String nome, Fonte fonte) {}

    private final List<Morada> moradas;

    private Arraial(List<Morada> moradas) { this.moradas = List.copyOf(moradas); }

    /** A sala pode trazer o arraial daquela noite. Sem ele, vale o de sempre. */
    static Arraial daSala(Path campanha, String sala) throws IOException {
        Path daNoite = campanha.resolve(sala).resolve("arraial.txt");
        return ler(Files.readAllLines(Files.exists(daNoite) ? daNoite : campanha.resolve("arraial.txt")));
    }

    static Arraial ler(List<String> linhas) {
        List<Morada> moradas = new ArrayList<>();
        for (int n = 0; n < linhas.size(); n++) {
            String linha = linhas.get(n);
            if (linha.isBlank() || linha.startsWith("#")) continue;
            String[] c = linha.split(";", -1);
            if (c.length != 2 || c[0].isBlank()) {
                throw new IllegalArgumentException("arraial.txt, linha " + (n + 1) + ": esperava casa;fonte");
            }
            moradas.add(new Morada(c[0].strip(), fonte(c[1].strip(), n + 1)));
        }
        return new Arraial(moradas);
    }

    private static Fonte fonte(String palavra, int linha) {
        for (Fonte f : Fonte.values()) if (f.palavra.equals(palavra)) return f;
        throw new IllegalArgumentException("arraial.txt, linha " + linha + ": não conheço a palavra \"" + palavra + "\"");
    }

    /** Como a rua está com este tanto de ouro no cofre. */
    List<Quadro.Casa> casas(int ouro) {
        return moradas.stream().map(m -> new Quadro.Casa(m.nome(), m.fonte().acende(ouro))).toList();
    }
}
