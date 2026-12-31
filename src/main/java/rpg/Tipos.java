package rpg;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Do nome escrito na campanha para o tipo. Os heróis moram no código; os guardiões, no caderno. */
class Tipos {
    private final Map<String, Tipo> todos;

    private Tipos(Map<String, Tipo> todos) { this.todos = Collections.unmodifiableMap(todos); }

    static Tipos doCaderno(Caderno caderno) { return ler(caderno.exigir("", "tipos.txt")); }

    Map<String, Tipo> todos() { return todos; }

    Tipo de(String nome) {
        Tipo tipo = todos.get(nome);
        if (tipo == null) throw new IllegalArgumentException("tipo desconhecido: " + nome);
        return tipo;
    }

    /** Lê todas as linhas antes de o jogo começar: o defeito aparece agora, e com o número da linha. */
    static Tipos ler(List<String> linhas) {
        Map<String, Tipo> tipos = new TreeMap<>();
        for (Heroi heroi : Oficios.todos()) tipos.put(heroi.oficio(), heroi);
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
        return new Tipos(tipos);
    }
}
