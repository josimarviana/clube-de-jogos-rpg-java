package rpg;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Do nome escrito na campanha para o tipo. Os heróis moram no código; os guardiões, no arquivo. */
class Tipos {
    static final Map<String, Tipo> TODOS = abrir(Path.of("campanha", "tipos.txt"));

    private Tipos() {}

    static Tipo de(String nome) {
        Tipo tipo = TODOS.get(nome);
        if (tipo == null) throw new IllegalArgumentException("tipo desconhecido: " + nome);
        return tipo;
    }

    private static Map<String, Tipo> abrir(Path arquivo) {
        try {
            return ler(Files.readAllLines(arquivo));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Lê todas as linhas antes de o jogo começar: o defeito aparece agora, e com o número da linha. */
    static Map<String, Tipo> ler(List<String> linhas) {
        Map<String, Tipo> tipos = new TreeMap<>();
        tipos.put("guerreiro", new Guerreiro());
        tipos.put("maga", new Maga());
        for (int n = 0; n < linhas.size(); n++) {
            String linha = linhas.get(n);
            if (linha.isBlank() || linha.startsWith("#")) continue;
            try {
                Ficha ficha = Ficha.de(linha);
                if (tipos.containsKey(ficha.tipo())) throw new IllegalArgumentException("tipo repetido: " + ficha.tipo());
                tipos.put(ficha.tipo(), Fabrica.criar(ficha));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("tipos.txt, linha " + (n + 1) + ": " + e.getMessage(), e);
            }
        }
        return Collections.unmodifiableMap(tipos);
    }
}
