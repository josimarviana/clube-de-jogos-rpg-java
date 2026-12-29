package rpg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** O registro da batalha: mostra cada linha, guarda e grava no fim. */
class Diario {
    final List<String> linhas = new ArrayList<>();
    private final Consumer<String> mostrar;

    Diario() { this(linha -> System.out.println(linha)); }

    /** Quem abre a batalha decide o que fazer com cada linha. */
    Diario(Consumer<String> mostrar) { this.mostrar = mostrar; }

    /** As mesmas linhas, mostradas do mesmo jeito. */
    Diario copia() {
        Diario outro = new Diario(mostrar);
        outro.linhas.addAll(linhas);
        return outro;
    }

    /** Guarda sem imprimir: a batalha ainda não abriu. */
    void anotar(String texto) { linhas.add(texto); }

    void dizer(String texto) {
        mostrar.accept(texto);
        linhas.add(texto);
    }

    /** Põe a data no alto e imprime o que já estava anotado. */
    void abrir() {
        String quando = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        linhas.add(0, "RPG do clube, batalha de " + quando);
        linhas.forEach(mostrar);
    }

    void gravar(Path arquivo, String ultimaFala) throws IOException {
        Files.writeString(arquivo, String.join("\n", linhas) + "\n" + ultimaFala + "\n");
    }
}
