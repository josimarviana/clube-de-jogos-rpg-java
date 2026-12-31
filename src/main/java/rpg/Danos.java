package rpg;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** A tabela da página 15: o que cada golpe faz em cada matéria. Lida inteira antes de a batalha começar. */
class Danos {
    static final Danos DA_CAMPANHA = abrir(Path.of("campanha", "danos.txt"));

    private final Map<Elemento, Map<Materia, Efeito>> tabela;

    private Danos(Map<Elemento, Map<Materia, Efeito>> tabela) { this.tabela = tabela; }

    Efeito de(Elemento golpe, Materia alvo) { return tabela.get(golpe).get(alvo); }

    private static Danos abrir(Path arquivo) {
        try {
            return ler(Files.readAllLines(arquivo));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A primeira linha diz as matérias; cada uma das outras, um golpe. Casa vazia, repetida ou que falta não passa. */
    static Danos ler(List<String> linhas) {
        Materia[] colunas = null;
        Map<Elemento, Map<Materia, Efeito>> tabela = new EnumMap<>(Elemento.class);
        for (int n = 0; n < linhas.size(); n++) {
            String linha = linhas.get(n);
            if (linha.isBlank() || linha.startsWith("#")) continue;
            try {
                String[] c = linha.split(";", -1);
                if (colunas == null) {
                    colunas = colunas(c);
                    continue;
                }
                if (c.length != colunas.length + 1) {
                    throw new IllegalArgumentException("esperava " + (colunas.length + 1) + " colunas, vieram " + c.length);
                }
                Map<Materia, Efeito> casas = new EnumMap<>(Materia.class);
                for (int k = 0; k < colunas.length; k++) casas.put(colunas[k], achar(Efeito.class, c[k + 1]));
                if (tabela.put(achar(Elemento.class, c[0]), casas) != null) {
                    throw new IllegalArgumentException("golpe repetido: " + c[0].strip());
                }
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("danos.txt, linha " + (n + 1) + ": " + e.getMessage(), e);
            }
        }
        for (Elemento e : Elemento.values()) {
            if (!tabela.containsKey(e)) throw new IllegalArgumentException("danos.txt: falta o golpe " + nome(e));
        }
        return new Danos(tabela);
    }

    private static Materia[] colunas(String[] c) {
        Map<Materia, Boolean> vistas = new EnumMap<>(Materia.class);
        Materia[] colunas = new Materia[c.length - 1];
        for (int k = 1; k < c.length; k++) {
            colunas[k - 1] = achar(Materia.class, c[k]);
            if (vistas.put(colunas[k - 1], true) != null) throw new IllegalArgumentException("matéria repetida: " + c[k].strip());
        }
        for (Materia m : Materia.values()) {
            if (!vistas.containsKey(m)) throw new IllegalArgumentException("falta a matéria " + nome(m));
        }
        return colunas;
    }

    private static <E extends Enum<E>> E achar(Class<E> tipo, String palavra) {
        for (E e : tipo.getEnumConstants()) if (nome(e).equals(palavra.strip())) return e;
        throw new IllegalArgumentException("não conheço a palavra \"" + palavra.strip() + "\"");
    }

    private static String nome(Enum<?> e) { return e.name().toLowerCase(Locale.ROOT); }
}
