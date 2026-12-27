package rpg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** O registro da batalha: imprime cada linha, guarda e grava no fim. */
class Diario {
    final List<String> linhas = new ArrayList<>();

    /** Guarda sem imprimir: a batalha ainda não abriu. */
    void anotar(String texto) { linhas.add(texto); }

    void dizer(String texto) {
        System.out.println(texto);
        linhas.add(texto);
    }

    /** Põe a data no alto e imprime o que já estava anotado. */
    void abrir() {
        String quando = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        linhas.add(0, "RPG do clube, batalha de " + quando);
        for (String linha : linhas) System.out.println(linha);
    }

    void gravar(Path arquivo, String ultimaFala) throws IOException {
        Files.writeString(arquivo, String.join("\n", linhas) + "\n" + ultimaFala + "\n");
    }
}
